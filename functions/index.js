const { initializeApp } = require("firebase-admin/app");
const { getMessaging } = require("firebase-admin/messaging");
const { onDocumentCreated } = require("firebase-functions/v2/firestore");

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
