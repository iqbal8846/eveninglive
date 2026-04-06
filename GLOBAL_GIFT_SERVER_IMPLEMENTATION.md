# Global Gift Feature - Server-Side Implementation Guide

## Overview
The app now supports **Global Gift Notifications** that appear to ALL users currently using the app, regardless of which screen they're on (home, profile, settings, live rooms, etc.).

## Current Issue
- Gifts are only showing inside live rooms
- Global gifts are NOT showing outside rooms because the server is not emitting the `"globalGift"` event

## Required Server Changes

### 1. Event Name
The server must emit a new socket event called: **`"globalGift"`**

### 2. When to Emit
Emit this event whenever:
- A user sends a gift to another user
- The gift should be visible globally (not just in the current room)

### 3. Event Data Format
The event should send a JSON object with the following structure:

```json
{
  "senderImage": "uploads/users/sender_profile.jpg",
  "senderName": "Ali Khan",
  "receiverImage": "uploads/users/receiver_profile.jpg", 
  "receiverName": "ABU RAIHAN",
  "giftCount": 1,
  "giftImage": "uploads/gifts/gift_animation.svga"
}
```

### 4. Field Descriptions

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `senderImage` | String | Yes | Relative path to sender's profile image |
| `senderName` | String | Yes | Sender's display name |
| `receiverImage` | String | Optional | Relative path to receiver's profile image |
| `receiverName` | String | Yes | Receiver's display name |
| `giftCount` | Number | Yes | Number of gifts sent (e.g., 1, 5, 10) |
| `giftImage` | String | Optional | Path to SVGA animation file for the gift |

### 5. Example Server Code (Node.js)

#### Current Code (Room-specific gift)
```javascript
// This only sends to users in the same room
socket.on('sendGift', (data) => {
  const { roomId, senderId, receiverId, giftId, count } = data;
  
  // Emit to room only
  io.to(roomId).emit('gift', {
    sender: senderData,
    receiver: receiverData,
    gift: giftData,
    count: count
  });
});
```

#### NEW Code (Global gift)
```javascript
socket.on('sendGift', (data) => {
  const { roomId, senderId, receiverId, giftId, count, isGlobal } = data;
  
  // Get sender and receiver details from database
  const sender = await getUserById(senderId);
  const receiver = await getUserById(receiverId);
  
  // Emit to room (existing functionality)
  io.to(roomId).emit('gift', {
    sender: senderData,
    receiver: receiverData,
    gift: giftData,
    count: count
  });
  
  // NEW: Emit globally to ALL connected users
  if (isGlobal || giftValue >= 1000) { // Example: gifts worth 1000+ coins
    io.emit('globalGift', {
      senderImage: sender.image,
      senderName: sender.name,
      receiverImage: receiver.image,
      receiverName: receiver.name,
      giftCount: count,
      giftImage: gift.svgaAnimation // Optional
    });
  }
});
```

### 6. Broadcasting Strategy

You can choose when to broadcast globally:

**Option A: All Gifts**
```javascript
// Every gift is shown globally
io.emit('globalGift', giftData);
```

**Option B: High-Value Gifts Only**
```javascript
// Only gifts worth 1000+ coins
if (gift.value >= 1000) {
  io.emit('globalGift', giftData);
}
```

**Option C: Special Gifts Only**
```javascript
// Only specific gift types
if (gift.isSpecial || gift.category === 'premium') {
  io.emit('globalGift', giftData);
}
```

**Option D: User Choice**
```javascript
// Let sender decide
if (data.sendGlobally === true) {
  io.emit('globalGift', giftData);
}
```

### 7. Testing

After implementing, test by:

1. **Send a gift** from User A to User B in a live room
2. **Check User C** who is on the home screen (not in any room)
3. **User C should see** the gift notification banner at the top

### 8. Logcat Verification

When the event is received correctly, you'll see these logs in Android Logcat:

```
D/SocketManager: globalGift: 222  listner count>> [{"senderName":"Ali Khan",...}]
D/baseactivirty: onGlobalGift: Received global gift event: {"senderName":"Ali Khan",...}
D/baseactivirty: onGlobalGift: Banner set to VISIBLE
D/baseactivirty: onGlobalGift: Ali Khan sent gift to ABU RAIHAN x1
```

If you DON'T see these logs, the server is not emitting the event.

### 9. Important Notes

- **Image URLs**: The app will prepend `https://admin.cutelive.site/` to all image paths
- **Broadcasting**: Use `io.emit()` to send to ALL users, not `io.to(room).emit()`
- **Performance**: Consider rate-limiting if many gifts are sent simultaneously
- **Filtering**: You may want to filter which gifts show globally to avoid spam

### 10. Socket Connection

The global socket connection is already set up in the app:
- **Socket URL**: `https://admin.cutelive.site/`
- **Event Listener**: Registered in `MySocketManager.java` line 151
- **Handler**: Implemented in `BaseActivity.java`

## Summary

✅ **App-side**: Fully implemented and ready
❌ **Server-side**: Needs to emit `"globalGift"` event

Once the server emits this event with the correct data format, global gifts will automatically appear to all users across the entire app.

---

**Contact**: If you need help with the server implementation, please provide the relevant server code files and I can help modify them.
