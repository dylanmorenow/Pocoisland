# Architecture
Use Kotlin, Compose settings UI, native custom View for overlay, StateFlow for state, DataStore for preferences, Gradle Kotlin DSL. Start with one app module and packages, avoid unnecessary dependencies.

## Proposed packages
- core/model: immutable IslandState, IslandEvent, preferences
- core/controller: pure reducer, event priority, expiry, pause state
- overlay: OverlayHost interface, StandardOverlayHost (WindowManager TYPE_APPLICATION_OVERLAY), IslandView, geometry and animation
- integrations: battery receiver, NotificationListenerService, MediaSessionManager callbacks, optional Bluetooth receiver
- service: user-started foreground service when required; validate current Android foreground service type and start restrictions; persistent notification with stop action
- settings: Compose onboarding, permissions, calibration, whitelist, mode
- tile: TileService for pause/resume; respect foreground start restrictions
- enhanced source set: AccessibilityService and optional accessibility overlay host

Use Gradle product flavors standard/enhanced with separate application IDs for testing. Only enhanced manifest declares accessibility service. Enhanced listens to minimal window state events and package names, canRetrieveWindowContent=false, no gestures or screenshot capability. Do not log package histories. Respect secure screens and overlay suppression; do not use accessibility overlay to defeat banking protections. Banking pause removes all windows and can call disableSelf() in enhanced mode; resuming accessibility requires user action in Settings.

## State machine
Idle/Hidden -> Compact(activity) -> Expanded(activity); Paused overrides all. Priority: explicit pause/protected state > transient charging/notification > ongoing media/timer > idle. Expire transient events, resume previous ongoing state, deduplicate bursts. Screen off cancels animation; teardown unregisters callbacks and removes windows. Use monotonic time for timers.

## Geometry
Read WindowInsets/DisplayCutout where available; overlay coordinates may differ from activity coordinates. Support manual x/y/width/height calibration in dp, rotation, density, insets. If cutout cannot be reached, offer below-status-bar fallback. Never use a full-screen touch-intercepting overlay. Test Android obscured-touch restrictions.

## Privacy
Notification access is optional and broad at OS level; filter immediately by explicit allowlist, exclude financial apps, do not store payloads, do not log sensitive text, hide previews when locked. Media controls only supported session actions. No INTERNET permission, no external SDKs. Accessibility does not read view trees. Bluetooth permission only when feature enabled and OS requires it.

## Platform risks
HyperOS autostart and battery settings vary; guide user manually, never bypass restrictions. Boot recovery best effort, force stop requires user relaunch. Check Android 15/16 foreground service and overlay rules against official docs before implementing. Accessibility cannot guarantee status-bar placement or banking compatibility.
