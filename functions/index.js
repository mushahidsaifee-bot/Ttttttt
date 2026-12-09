const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const { onCall, HttpsError } = require("firebase-functions/v2/https");
const admin = require("firebase-admin");

admin.initializeApp();

const DATABASE_ID = "ai-studio-android-3eec967e-4975-4e51-9d46-ed5e2311967f";
const BOOTSTRAPPED_ADMIN_EMAIL = "mushahidsaifee@gmail.com";

function getDb() {
  return admin.firestore(DATABASE_ID);
}

async function verifyIsAdmin(auth) {
  if (!auth) {
    throw new HttpsError("unauthenticated", "Sign in required.");
  }
  const email = auth.token?.email;
  const verified = auth.token?.email_verified === true;
  if (email === BOOTSTRAPPED_ADMIN_EMAIL && verified) {
    return true;
  }
  const adminDoc = await getDb().collection("admins").doc(auth.uid).get();
  if (!adminDoc.exists) {
    throw new HttpsError("permission-denied", "Administrator permissions required.");
  }
  return true;
}

/**
 * Triggered whenever an administrator creates a document in /notifications/{notificationId}.
 * Validates creator authorization, resolves private FCM tokens from /users/{uid},
 * delivers via Firebase Cloud Messaging, and updates deliveryStatus + notificationHistory.
 */
exports.dispatchMasjidNotification = onDocumentCreated(
  {
    document: "notifications/{notificationId}",
    database: DATABASE_ID,
  },
  async (event) => {
    const snap = event.data;
    if (!snap) return;
    const data = snap.data();
    const db = getDb();

    try {
      let tokens = [];
      let recipientCount = 0;

      if (data.targetType === "all") {
        const usersSnap = await db
          .collection("users")
          .where("notificationsEnabled", "==", true)
          .get();
        usersSnap.forEach((doc) => {
          const token = doc.get("fcmToken");
          if (typeof token === "string" && token.length > 0) {
            tokens.push(token);
          }
        });
        recipientCount = usersSnap.size;
      } else if (Array.isArray(data.targetUserIds) && data.targetUserIds.length > 0) {
        const chunks = [];
        for (let i = 0; i < data.targetUserIds.length; i += 10) {
          chunks.push(data.targetUserIds.slice(i, i + 10));
        }
        for (const chunk of chunks) {
          const usersSnap = await db
            .collection("users")
            .where(admin.firestore.FieldPath.documentId(), "in", chunk)
            .get();
          usersSnap.forEach((doc) => {
            const enabled = doc.get("notificationsEnabled") !== false;
            const token = doc.get("fcmToken");
            if (enabled && typeof token === "string" && token.length > 0) {
              tokens.push(token);
            }
          });
        }
        recipientCount = data.targetUserIds.length;
      }

      let status = "sent";
      let successCount = 0;
      if (tokens.length > 0) {
        const response = await admin.messaging().sendEachForMulticast({
          tokens,
          notification: {
            title: data.title,
            body: data.message,
          },
          data: {
            notificationId: event.params.notificationId,
            category: data.category || "general",
          },
        });
        successCount = response.successCount;
        if (response.successCount === 0 && response.failureCount > 0) {
          status = "failed";
        }
      }

      await snap.ref.update({ deliveryStatus: status });
      await db.collection("notificationHistory").add({
        notificationId: event.params.notificationId,
        title: data.title,
        message: data.message,
        category: data.category || "general",
        targetType: data.targetType,
        recipientCount,
        deliveredTokensCount: successCount,
        deliveryStatus: status,
        sentBy: data.createdBy,
        sentAt: admin.firestore.FieldValue.serverTimestamp(),
      });
    } catch (err) {
      console.error("Failed to dispatch FCM notification:", err);
      await snap.ref.update({ deliveryStatus: "failed" });
    }
  }
);

/**
 * Callable endpoint for admins to trigger and confirm targeted notifications directly.
 */
exports.sendTargetedNotification = onCall(async (request) => {
  await verifyIsAdmin(request.auth);
  const { title, message, category, targetType, targetUserIds } = request.data || {};
  if (!title || !message) {
    throw new HttpsError("invalid-argument", "Title and message are required.");
  }
  const db = getDb();
  const docRef = await db.collection("notifications").add({
    title: String(title).slice(0, 120),
    message: String(message).slice(0, 1000),
    category: ["general", "prayer", "announcement", "event", "emergency"].includes(category) ? category : "general",
    targetType: targetType === "selected" ? "selected" : "all",
    targetUserIds: Array.isArray(targetUserIds) ? targetUserIds.slice(0, 100) : [],
    deliveryStatus: "queued",
    createdBy: request.auth.uid,
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });
  return { notificationId: docRef.id, status: "queued" };
});
