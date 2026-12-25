package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri

object WhatsAppHelper {

    const val DEFAULT_SALON_PHONE = "01025405462"
    const val SALON_MAPS_URL = "https://maps.app.goo.gl/iTucE1xJeeZxsbDW7?g_st=ac"

    fun normalizeForWhatsApp(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.startsWith("00") -> digits.removePrefix("00")
            // Local Egyptian mobile numbers (e.g. 01025405462 -> 201025405462)
            digits.length == 11 && digits.startsWith("01") -> "2$digits"
            else -> digits
        }
    }

    /**
     * Opens WhatsApp chat with the given phone number (defaults to salon number 01025405462).
     */
    fun openWhatsAppChat(
        context: Context,
        phoneNumber: String,
        message: String,
    ): Boolean {
        val effectiveNumber = phoneNumber.ifBlank { DEFAULT_SALON_PHONE }
        val digits = normalizeForWhatsApp(effectiveNumber)
        if (digits.length < 8) return false
        val encoded = Uri.encode(message)
        val url = "https://wa.me/$digits?text=$encoded"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Opens the phone dialer with the salon number (no runtime CALL_PHONE permission required).
     */
    fun openPhoneDialer(
        context: Context,
        phoneNumber: String = DEFAULT_SALON_PHONE,
    ): Boolean {
        val dialTarget = phoneNumber.ifBlank { DEFAULT_SALON_PHONE }
            .filter { it.isDigit() || it == '+' }
        if (dialTarget.count { it.isDigit() } < 8) return false
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$dialTarget")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Opens the salon Google Maps location pin for navigation and directions.
     */
    fun openSalonLocation(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(SALON_MAPS_URL)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
