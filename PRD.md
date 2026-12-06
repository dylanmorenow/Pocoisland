# Product requirements
Goal: native-feeling Dynamic Island for personal use on POCO X8 Pro Max. As of 2026-12-06, the user has this phone and is testing directly on it; realme 9 Pro+ is an optional additional test device. Actual device results and remaining checks are recorded in TESTING.md.

## P0
- Standard overlay, adjustable camera alignment, event-only and always-visible modes.
- Smooth compact/expanded transitions, tap/long press/swipe, bounded touch region.
- Charging animation and battery percentage.
- Media metadata, artwork, playback controls and seek when supported.
- Notification previews for explicitly selected apps; default off, redact sensitive content, never persist notification payloads.
- Quick Settings pause, visible permission status, reliable cleanup.
- Optional Enhanced build with minimal accessibility events for foreground package changes; app blacklist for hiding island, not bypassing security checks.
- Compatibility testing with BCA Mobile, Bank Jago and GoPay.

## P1
Bluetooth connection, internal timer/stopwatch, haptics, album accent, synthetic waveform, animation tuning, multiple activities.
## P2
Navigation/download/delivery updates only when supported by exposed notifications; quick reply only via supported RemoteInput and explicit user action.

## Non-negotiable
Free, offline, no ads, no analytics, no root/Shizuku, no network permission, no screen capture, no automated clicks, no OTP handling. Respect protected windows. No automatic re-enabling accessibility. Standard APK must contain no accessibility service declaration. Enhanced opt-in only.

## Performance targets (not measured)
Release APK <15 MB, idle PSS <50 MB, incremental battery drain <2 percentage points/day under matched conditions, smooth 60 Hz and higher where supported. No continuous polling or idle animation. Validate before claiming.
