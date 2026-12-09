const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_1";
const BOB_UID = "bob_uid_2";
const ADMIN_UID = "admin_uid_0";
const ADMIN_EMAIL = "mushahidsaifee@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("prayerTimings").doc("current").get());
  await assertFails(unauthDb.collection("banners").where("active", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("inquiries").where("userId", "==", ALICE_UID).get());
});

test("User profile isolation, self-role escalation prevention, and username reservation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Khan",
      username: "alice_khan",
      email: "alice@example.com",
      notificationsEnabled: true,
      accountStatus: "active",
      favouriteImageIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reserve username
  await assertSucceeds(
    aliceDb.collection("usernames").doc("alice_khan").set({
      userId: ALICE_UID,
      username: "alice_khan",
      createdAt: now,
    })
  );

  // Bob cannot read Alice's profile or list users
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // Alice cannot change accountStatus to suspended or inject ghost fields
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      accountStatus: "suspended",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice can update allowed fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Alice S. Khan",
      favouriteImageIds: ["img1"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Non-admin cannot add themselves to admins
  await assertFails(
    aliceDb.collection("admins").doc(ALICE_UID).set({
      email: "alice@example.com",
      role: "admin",
      createdAt: now,
    })
  );
});

test("Email spoofing with unverified email is rejected for admin operations", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    spoofDb.collection("prayerTimings").doc("current").set({
      timezone: "Asia/Kolkata",
      fajrAdhan: "05:15 AM",
      fajrJamaat: "05:45 AM",
      dhuhrAdhan: "12:30 PM",
      dhuhrJamaat: "01:15 PM",
      asrAdhan: "04:15 PM",
      asrJamaat: "04:45 PM",
      maghribAdhan: "06:10 PM",
      maghribJamaat: "06:15 PM",
      ishaAdhan: "07:45 PM",
      ishaJamaat: "08:15 PM",
      jummahAdhan: "12:45 PM",
      jummahJamaat: "01:30 PM",
      updatedAt: now,
    })
  );
});

test("Verified admin can configure mosque content, users can read active content", async () => {
  const admDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    admDb.collection("banners").doc("banner_1").set({
      title: "Jummah Bayan",
      description: "Every Friday 1:00 PM",
      imageUrl: "https://example.com/banner.jpg",
      actionTarget: "prayer",
      sortOrder: 1,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    admDb.collection("adminRecipientContacts").doc("maulana").set({
      roleName: "Maulana",
      personName: "Maulana Raza",
      phoneNumber: "+919876543210",
      updatedAt: now,
    })
  );

  // Regular user can query active banners, cannot list unfiltered, cannot read private recipient phone numbers
  await assertSucceeds(aliceDb.collection("banners").where("active", "==", true).get());
  await assertFails(aliceDb.collection("banners").get());
  await assertFails(aliceDb.collection("adminRecipientContacts").get());
  await assertFails(aliceDb.collection("adminRecipientContacts").doc("maulana").get());
});

test("Inquiries: user can create pending inquiry and read own, admin can update status", async () => {
  const admDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("inquiries").doc("inq_1").set({
      userId: ALICE_UID,
      fullName: "Alice Khan",
      mobileNumber: "+918999610354",
      email: "alice@example.com",
      subject: "Nikah Guidance",
      message: "Please share available dates.",
      recipientRole: "Maulana",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );

  // User cannot create inquiry already marked resolved or with adminNotes
  await assertFails(
    aliceDb.collection("inquiries").doc("inq_2").set({
      userId: ALICE_UID,
      fullName: "Alice Khan",
      mobileNumber: "+918999610354",
      email: "alice@example.com",
      subject: "Fake",
      message: "Fake",
      recipientRole: "Maulana",
      status: "resolved",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Scoped user query succeeds; Bob cannot read Alice's inquiry
  await assertSucceeds(aliceDb.collection("inquiries").where("userId", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("inquiries").doc("inq_1").get());
  await assertFails(aliceDb.collection("inquiries").get());

  // Admin can resolve inquiry
  await assertSucceeds(
    admDb.collection("inquiries").doc("inq_1").update({
      status: "resolved",
      adminNotes: "Called and confirmed.",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Targeted notifications: users only see broadcast or targeted notifications", async () => {
  const admDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    admDb.collection("notifications").doc("notif_all").set({
      title: "Eid Announcement",
      message: "Eid Salah at 7:30 AM",
      category: "announcement",
      targetType: "all",
      targetUserIds: [],
      deliveryStatus: "sent",
      createdBy: ADMIN_UID,
      createdAt: now,
    })
  );

  await assertSucceeds(
    admDb.collection("notifications").doc("notif_alice").set({
      title: "Committee Update",
      message: "Meeting for Alice",
      category: "general",
      targetType: "selected",
      targetUserIds: [ALICE_UID],
      deliveryStatus: "sent",
      createdBy: ADMIN_UID,
      createdAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("notifications").where("targetType", "==", "all").get());
  await assertSucceeds(aliceDb.collection("notifications").where("targetUserIds", "array-contains", ALICE_UID).get());
  await assertFails(bobDb.collection("notifications").doc("notif_alice").get());
  await assertFails(bobDb.collection("notificationHistory").get());
});
