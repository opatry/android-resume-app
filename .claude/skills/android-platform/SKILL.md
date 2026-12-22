---
name: android-platform
description: Use when a change touches intents, sharing, browser links, notifications, clipboard, files, system bars or window size in this app.
---

# Android platform

Checklist for platform integration. Platform APIs go through one wrapper; screens never call Android APIs directly.

- **Browser links:** open in a Custom Tab.
- **Sharing:** `ShareCompat` with a title, built in one helper.
- **Files:** FileProvider, `ClipData`, and a read grant on the intent.
- **Notifications:** the channel is created at startup; PendingIntents are immutable with an explicit component.
- **Feedback:** Snackbar, not Toast.
- **Clipboard:** one wrapper is the only user of `LocalClipboard`. Screens get a callback.
- **Window size:** size from the window, not the configuration. Check landscape on a phone, with a cutout on the side.
- **System bars:** one owner (the main navigation or activity) sets the status bar icon color. Screens never set it.
