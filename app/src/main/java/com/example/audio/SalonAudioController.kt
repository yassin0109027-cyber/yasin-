package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.sin

data class AudioPlaybackState(
    val playing: Boolean = false,
    val activeTrackId: String? = null,
    val activeTitle: String = "أجواء الصالون الهادئة",
    val activeArtist: String = "نغمات استرخاء شام المجد",
    val volume: Float = 0.65f,
    val ambientMode: Boolean = true,
    val statusMessage: String? = null,
)

/**
 * Handles real playback for both:
 * 1. User-selected local audio tracks picked via zero-permission OpenDocument (MediaPlayer).
 * 2. Built-in calming warm spa chord ambience (AudioTrack PCM synthesizer) so music plays right away.
 */
class SalonAudioController(context: Context) {
    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    private var ambientTrack: AudioTrack? = null
    @Volatile
    private var ambientRunning = false
    private var ambientThread: Thread? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _state.value = _state.value.copy(volume = clamped)
        mediaPlayer?.setVolume(clamped, clamped)
        ambientTrack?.setVolume(clamped)
    }

    fun toggleAmbient() {
        val current = _state.value
        if (current.playing && current.ambientMode) {
            stopAll()
        } else {
            startAmbient()
        }
    }

    fun playUserTrack(trackId: String, title: String, artist: String, uriString: String) {
        val current = _state.value
        if (current.playing && current.activeTrackId == trackId) {
            stopAll()
            return
        }
        stopAll()
        try {
            val uri = Uri.parse(uriString)
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(appContext, uri)
                setVolume(current.volume, current.volume)
                isLooping = true
                setOnPreparedListener { mp ->
                    mp.start()
                    _state.value = _state.value.copy(
                        playing = true,
                        activeTrackId = trackId,
                        activeTitle = title,
                        activeArtist = artist.ifBlank { "مكتبتي الموسيقية" },
                        ambientMode = false,
                        statusMessage = null,
                    )
                }
                setOnErrorListener { _, _, _ ->
                    stopAll()
                    _state.value = _state.value.copy(
                        statusMessage = "تعذّر تشغيل الملف الصوتي، تأكدي من توفره على الجهاز."
                    )
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            Log.w("SalonAudio", "Unable to play URI $uriString: ${e.message}")
            stopAll()
            _state.value = _state.value.copy(
                statusMessage = "الملف الصوتي غير متاح حالياً، جربي اختياره مجدداً."
            )
        }
    }

    private fun startAmbient() {
        stopAll()
        ambientRunning = true
        val sampleRate = 22050
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(sampleRate)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        val vol = _state.value.volume
        track.setVolume(vol)
        track.play()
        ambientTrack = track

        _state.value = _state.value.copy(
            playing = true,
            activeTrackId = null,
            activeTitle = "أجواء الصالون الهادئة",
            activeArtist = "نغمات استرخاء شام المجد",
            ambientMode = true,
            statusMessage = null,
        )

        ambientThread = thread(start = true, isDaemon = true, name = "SalonAmbientAudio") {
            val buffer = ShortArray(1024)
            var phase = 0L
            // Soft warm spa chords (Fmaj7 -> Dm7 -> Am7 -> Cmaj7) cycling slowly every ~6s
            val chords = arrayOf(
                doubleArrayOf(174.61, 220.00, 261.63, 329.63),
                doubleArrayOf(146.83, 220.00, 261.63, 349.23),
                doubleArrayOf(164.81, 220.00, 261.63, 329.63),
                doubleArrayOf(130.81, 196.00, 246.94, 329.63),
            )
            val samplesPerChord = sampleRate * 6
            while (ambientRunning) {
                for (i in buffer.indices) {
                    val chordIdx = ((phase / samplesPerChord) % chords.size).toInt()
                    val posInChord = (phase % samplesPerChord).toDouble() / samplesPerChord.toDouble()
                    val env = sin(PI * posInChord).coerceAtLeast(0.0)
                    val freqs = chords[chordIdx]
                    val t = phase.toDouble() / sampleRate.toDouble()
                    var sample = 0.0
                    for (f in freqs) {
                        sample += sin(2.0 * PI * f * t)
                    }
                    sample /= freqs.size.toDouble()
                    val gentleBreath = 0.6 + 0.4 * sin(2.0 * PI * 0.18 * t)
                    val value = (sample * env * gentleBreath * 6500.0).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    buffer[i] = value.toShort()
                    phase++
                }
                try {
                    track.write(buffer, 0, buffer.size)
                } catch (_: Exception) {
                    break
                }
            }
        }
    }

    fun stopAll() {
        ambientRunning = false
        try {
            ambientThread?.interrupt()
        } catch (_: Exception) {}
        ambientThread = null

        try {
            ambientTrack?.stop()
            ambientTrack?.release()
        } catch (_: Exception) {}
        ambientTrack = null

        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null

        _state.value = _state.value.copy(playing = false)
    }

    fun release() {
        stopAll()
    }
}
