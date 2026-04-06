# Fix: Profile+ID Click Listener Missing

## Problem
`lytHost` layout (Profile+ID section) par click listener nahi hai, isliye profile bottom sheet open nahi ho rahi.

## Solution
Add this code in `WatchAudioLiveActivity.java` after binding initialization:

```java
// Profile+ID click listener
binding.lytHost.setOnClickListener(v -> {
    if (host != null) {
        UserProfileBottomSheet bottomSheet = new UserProfileBottomSheet(
            WatchAudioLiveActivity.this,
            host.getId(),
            sessionManager.getUser().getId()
        );
        bottomSheet.show();
    }
});
```

## Where to Add
Find where `binding` is initialized (usually in `onCreate` or similar method) and add this code after that.

## Alternative: If host object is not available
If `host` variable is null or not accessible, use the host ID from intent:

```java
binding.lytHost.setOnClickListener(v -> {
    String hostId = host != null ? host.getId() : liveUser.getId();
    UserProfileBottomSheet bottomSheet = new UserProfileBottomSheet(
        WatchAudioLiveActivity.this,
        hostId,
        sessionManager.getUser().getId()
    );
    bottomSheet.show();
});
```
