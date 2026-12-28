const { initializeApp } = require("firebase-admin/app");
const { getMessaging } = require("firebase-admin/messaging");
const { getFirestore } = require("firebase-admin/firestore");
const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const { onSchedule } = require("firebase-functions/v2/scheduler");

initializeApp();

/**
 * Broadcasts active announcements to users who subscribed to the
 * "plenum_all" FCM topic from the User App.
 *
 * The trigger runs in a trusted server environment; no FCM server key
 * or service-account credential is shipped inside either Android APK.
 */
exports.broadcastAnnouncement = onDocumentCreated(
  {
    document: "announcements/{announcementId}",
    region: "asia-southeast1",
  },
  async (event) => {
    const snapshot = event.data;
    if (!snapshot) return;

    const announcement = snapshot.data() || {};
    if (announcement.active !== true) return;

    const title = String(announcement.title || "Plenum Nation").trim();
    const body = String(announcement.body || announcement.message || "").trim();
    if (!body) return;

    await getMessaging().send({
      topic: "plenum_all",
      notification: { title, body },
      data: {
        type: "announcement",
        announcementId: String(event.params.announcementId),
      },
    });
  }
);

/**
 * Broadcasts notifications published from the standalone Admin dashboard.
 */
exports.broadcastAdminNotification = onDocumentCreated(
  {
    document: "notifications/{notificationId}",
    region: "asia-southeast1",
  },
  async (event) => {
    const snapshot = event.data;
    if (!snapshot) return;

    const notification = snapshot.data() || {};
    const title = String(notification.title || "Plenum Nation").trim();
    const body = String(notification.message || "").trim();
    if (!body) return;

    const audience = String(notification.target || "ALL").toUpperCase();
    const topic = audience === "PREMIUM"
      ? "plenum_premium"
      : audience === "FREE"
        ? "plenum_free"
        : "plenum_all";

    await getMessaging().send({
      topic,
      notification: { title, body },
      data: {
        type: "admin_notification",
        notificationId: String(event.params.notificationId),
      },
    });
  }
);

/**
 * Expires premium subscriptions and clears the corresponding User App
 * entitlement. Runs daily in Nepal time; all writes happen server-side.
 */
exports.expirePremiumSubscriptions = onSchedule(
  {
    schedule: "every day 02:15",
    timeZone: "Asia/Kathmandu",
    region: "asia-southeast1",
  },
  async () => {
    const db = getFirestore();
    const now = Date.now();
    const candidates = await db.collection("subscriptions")
      .where("expiresAt", "<=", now)
      .get();
    const expiredDocs = candidates.docs.filter(
      (subscription) => subscription.get("status") === "active"
    );

    for (let offset = 0; offset < expiredDocs.length; offset += 400) {
      const batch = db.batch();
      for (const subscription of expiredDocs.slice(offset, offset + 400)) {
        const uid = String(subscription.get("uid") || subscription.id);
        batch.update(subscription.ref, {
          status: "expired",
          updatedAt: now,
        });
        batch.set(
          db.collection("users").doc(uid),
          {
            isPremium: false,
            premiumPlan: "FREE",
            premiumExpiryMs: 0,
            updatedAt: now,
          },
          { merge: true }
        );
      }
      await batch.commit();
    }
  }
);
