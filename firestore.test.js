const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_123";
const BOB_UID = "bob_user_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function makeValidProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "سارة أحمد",
    phoneNumber: "+966501234567",
    email: "sara@example.com",
    loyaltyPoints: 120,
    totalBookings: 2,
    preferredVolume: 0.7,
    createdAt: ts,
    updatedAt: ts,
  };
}

function makeValidBooking(uid, ts) {
  return {
    userId: uid,
    serviceIds: ["hair_balayage", "skin_hydra", "nails_pedicure"],
    serviceSummary: "صبغة بالياج + تنظيف بشرة هيدرافيشل + باديكير",
    categoryName: "الشعر",
    specialistId: "rania",
    specialistName: "أ. رانيا",
    appointmentDate: "2026-12-27",
    dateDisplay: "الأحد ٢٧ ديسمبر",
    startTimeLabel: "04:30 م",
    endTimeLabel: "07:30 م",
    totalDurationMinutes: 180,
    originalPrice: 700,
    discountAmount: 0,
    totalPrice: 700,
    bestiesIncluded: false,
    loyaltyPointsEarned: 70,
    status: "CONFIRMED",
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(makeValidProfile(ALICE_UID, ts)));
  await assertFails(db.collection("users").doc(ALICE_UID).collection("bookings").get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("bookings").doc("b1").set(makeValidBooking(ALICE_UID, ts))
  );
});

test("User profile: create, partial update, cross-user denial, and ghost field denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(makeValidProfile(ALICE_UID, ts)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "سارة الشامي",
      phoneNumber: "+966559876543",
      loyaltyPoints: 190,
      totalBookings: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject oversized phoneNumber
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      phoneNumber: "123456789012345678901234567890",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      loyaltyPoints: 9999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field & future timestamp denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      loyaltyPoints: 200,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
  // Cannot list root users collection
  await assertFails(aliceDb.collection("users").get());
});

test("Bookings: create, list own, Besties optional field, terminal state lock, and @DocumentId rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Empty subcollection list succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookings").get());

  // Valid create with optional Besties fields
  const bestiesBooking = {
    ...makeValidBooking(ALICE_UID, ts),
    bestiesIncluded: true,
    friendName: "ليان",
    discountAmount: 105,
    totalPrice: 595,
    notes: "جلسة متواصلة من فضلك",
  };
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("book_1").set(bestiesBooking)
  );

  // Reject extra `id` field (conflicts with @DocumentId)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("book_2").set({
      id: "book_2",
      ...makeValidBooking(ALICE_UID, ts),
    })
  );

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookings").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("bookings").doc("book_1").get()
  );

  // Partial update to notes succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("book_1").update({
      notes: "تفضيل إضاءة هادئة",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Complete booking (terminal state)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("book_1").update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: cannot modify after COMPLETED
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("book_1").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Delete allowed for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("book_1").delete()
  );
});

test("Notifications and music tracks: owner CRUD and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").set({
      userId: ALICE_UID,
      title: "تم تأكيد حجزك بنجاح",
      body: "موعدك مع أ. رانيا يوم الأحد ٢٧ ديسمبر الساعة 04:30 م",
      type: "BOOKING_CONFIRMED",
      bookingId: "book_1",
      scheduledLabel: "الأحد ٢٧ ديسمبر • 04:30 م",
      readFlag: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").update({
      readFlag: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notifications").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("music_tracks").doc("track_1").set({
      userId: ALICE_UID,
      title: "موسيقى سبا هادئة",
      artist: "مكتبتي",
      contentUri: "content://com.android.providers.media.documents/document/audio%3A123",
      durationSec: 215,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("music_tracks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("music_tracks").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("music_tracks").doc("track_2").set({
      userId: BOB_UID,
      title: "Spoofed",
      contentUri: "content://test",
      durationSec: 100,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});
