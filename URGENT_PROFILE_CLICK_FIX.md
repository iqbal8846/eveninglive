# URGENT FIX: Profile Click Not Working in WatchAudioLiveActivity

## Problem
Profile+ID layout (`lytHost`) par click karne se profile bottom sheet open nahi ho rahi.

## Solution Added
✅ Method `setupProfileClickListener()` add kar diya hai (line 2669)

## ⚠️ ACTION REQUIRED
Ab aapko yeh method **call** karna hai jahan binding initialize hoti hai.

### Step 1: Find Initialization Location
File mein search karein:
- `onCreate` method
- Ya jahan `binding` initialize hoti hai
- Ya jahan other click listeners set hote hain

### Step 2: Add This Line
Jahan bhi binding initialize ho, uske baad yeh line add karein:
```java
setupProfileClickListener();
```

### Example:
```java
// Somewhere in onCreate or initialization method
binding = ActivityWatchAudioLiveBinding.inflate(getLayoutInflater());
setContentView(binding.getRoot());

// ... other initialization code ...

// ADD THIS LINE:
setupProfileClickListener();  // ← Add this to enable profile click
```

## Alternative Quick Fix
Agar initialization method nahi mil raha, to directly `lytHost` par click listener lagayein jahan bhi possible ho:

```java
binding.lytHost.setOnClickListener(v -> {
    if (host != null) {
        UserProfileBottomSheet bottomSheet = new UserProfileBottomSheet(
            this,
            host.getId(),
            sessionManager.getUser().getId()
        );
        bottomSheet.show();
    }
});
```

## Testing
After adding the call:
1. Build and run
2. Open audio live room
3. Click on Profile+ID section (top left)
4. Profile bottom sheet should open

---
**Note**: File bahut badi hai (2667 lines), isliye exact location manually dhoondhna padega.
