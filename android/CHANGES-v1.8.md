# BulaoJi Android apps: changes after v1.7 (not yet built into APKs)

Source of v1.7 was copied here from `BulaoJi-android-source-v1.7.zip` so the apps can be changed in the same repo.

## 1. Incoming calls keep ringing in the background
- `CallRinger.java` (new): the phone ringtone repeats and the phone keeps vibrating until the call is answered,
  declined, or the caller gives up. Stops by itself after 2 minutes.
- Before, the ring was a single notification sound (it stopped after a few seconds) and the notification had a 45 s timeout.
- Call notifications use a new channel `calls_v2` with no sound (the ringer rings instead). The old `calls` channel is deleted.
- `LiveService` checks for calls every 4 s (was 8 s) and starts/stops the ringer.
- Website: `api/poll.php` keeps an incoming call for 2 minutes (was 45 seconds), so it stays until answered or declined.
- Native call dialog (`NativeApp.incomingCall`) rings the same way while the app is open.

## 2. Accepted orders and messages are read aloud automatically
- Speech now happens in `Notifier.showServer` and `Notifier.showFromPage` before the notification permission check,
  so messages are read aloud even when notifications are switched off for the app.
- The speech still respects the phone's ringer mode (not read in silent or vibrate mode) and the "Bolna on / off" setting.
- Each notification is read once: the same claim check that prevents duplicate alerts is used.

## 3. Admin live location (website, `admin/booking.php`)
- Order page map updates every 5 seconds: technician, customer (live location when available), road route and ETA.
- Technician icon: bike (motorcycle) or person-tool, switchable with the "Icon" button. The choice is remembered.
- `admin/live-map.php` shows the customer's live position for live orders.

## Needs testing on a real phone
- Ringing with the screen off and the app in the background (Android 12, 13, 14 and 15 differ on full-screen intents).
- Ringer in silent and vibrate mode.
- Speech of an accepted order while the app is in the background, with notifications turned off.
- Admin map on a phone browser: bike icon and 5-second updates.
