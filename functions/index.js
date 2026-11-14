const { onDocumentCreated, onDocumentUpdated } = require("firebase-functions/v2/firestore");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");

initializeApp();

const db = getFirestore();

async function sendPushToUser(userId, title, body, data) {
  const userDoc = await db.collection("users").doc(userId).get();
  const token = userDoc.data()?.fcmToken;
  if (!token) return;

  try {
    await getMessaging().send({
      token,
      notification: { title, body },
      // Stamp the intended recipient so the client can drop pushes that land on
      // the wrong device (e.g. a stale token shared across accounts).
      data: { ...(data || {}), recipientId: userId },
      android: { priority: "high" },
    });
  } catch (err) {
    if (err.code === "messaging/registration-token-not-registered") {
      await db.collection("users").doc(userId).update({ fcmToken: null });
    }
  }
}

exports.onTradeCreated = onDocumentCreated("trades/{tradeId}", async (event) => {
  const trade = event.data?.data();
  if (!trade) return;

  const recipientId = trade.recipientId;
  const targetTitle = trade.targetListingTitle || "your item";

  // Names stay hidden until a trade is accepted, so the offer
  // notification never identifies the proposer.
  await sendPushToUser(
    recipientId,
    "New Trade Offer",
    `Someone wants to trade for ${targetTitle}`,
    { type: "trade", targetId: event.params.tradeId }
  );
});

exports.onTradeUpdated = onDocumentUpdated("trades/{tradeId}", async (event) => {
  const before = event.data?.before?.data();
  const after = event.data?.after?.data();
  if (!before || !after) return;
  if (before.status === after.status) return;

  const tradeId = event.params.tradeId;
  const newStatus = after.status;

  let recipientUserId;
  let title;
  let body;

  // Keep each trader's completed-trade count (shown on their listings) in
  // step. Clients can't write another user's doc, so it is done here.
  if (newStatus === "Completed") {
    await Promise.all(
      [after.proposerId, after.recipientId].filter(Boolean).map((uid) =>
        db.collection("users").doc(uid).set(
          { tradeCount: FieldValue.increment(1) },
          { merge: true }
        )
      )
    );
  }

  // Names stay hidden until the recipient opens a chat (status Accepted): only
  // that notification and the Completed one may identify the other party.
  if (newStatus === "Accepted") {
    recipientUserId = after.proposerId;
    title = "New Message Thread";
    body = `${after.recipientName} wants to talk about your offer for ${after.targetListingTitle}`;
  } else if (newStatus === "Declined") {
    recipientUserId = after.proposerId;
    title = "Trade Declined";
    body = `Your trade offer for ${after.targetListingTitle} was declined`;
  } else if (newStatus === "Cancelled") {
    recipientUserId = after.recipientId;
    title = "Trade Cancelled";
    body = `A trade offer for ${after.targetListingTitle} was cancelled`;
  } else if (newStatus === "Completed") {
    const otherUserId = after.proposerId;
    const otherName = after.proposerName;
    recipientUserId = after.recipientId;
    title = "Trade Completed";
    body = `Your trade with ${otherName} for ${after.targetListingTitle} is complete`;
  } else {
    return;
  }

  await sendPushToUser(
    recipientUserId,
    title,
    body,
    { type: "trade", targetId: tradeId }
  );
});

function messagePreview(message) {
  switch (message.type) {
    case "Photo":
      return "Sent a photo";
    case "Video":
      return "Sent a video";
    case "Contact":
      return "Shared their contact info";
    default:
      return message.text || "New message";
  }
}

exports.onMessageCreated = onDocumentCreated(
  "trades/{tradeId}/messages/{messageId}",
  async (event) => {
    const message = event.data?.data();
    if (!message) return;

    const tradeId = event.params.tradeId;
    const tradeDoc = await db.collection("trades").doc(tradeId).get();
    const trade = tradeDoc.data();
    if (!trade) return;

    const senderId = message.senderId;
    const recipientId =
      senderId === trade.proposerId ? trade.recipientId : trade.proposerId;
    const senderName = message.senderName || "Someone";

    await sendPushToUser(
      recipientId,
      `Message from ${senderName}`,
      messagePreview(message),
      { type: "chat", targetId: tradeId }
    );
  }
);
