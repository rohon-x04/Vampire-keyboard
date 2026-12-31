# Vampire Keyboard UI Refresh — v0.3.0

## Reference direction
The supplied screen recording demonstrates a keyboard-first experience: a compact theme showcase, a visible typing surface, quick-access toolbar tools and a familiar settings destination. This refresh keeps that practical structure while retaining Vampire Keyboard's midnight/neon identity.

## Included changes
- Added `SettingsActivity.kt` as a dedicated, scrollable settings screen.
- Added dashboard navigation to Keyboard Settings.
- Exposed existing keyboard-service preferences in one place: number row, auto caps, double-space period, key sound, vibration, press animation, glass UI, RGB glow, big letters, key shape, key height and key spacing.
- Settings write to the existing `kb` SharedPreferences store, using keys already read by `KeyboardService`.
- Updated README with an aesthetic project overview, feature catalogue, theme list, build steps, privacy notes, project structure and changelog.
- Bumped app version to `0.3.0` / version code `3`.

## Build note
The source was updated and packaged. A Gradle build could not be run in this environment because the `gradle` executable / Android SDK build environment is not installed. Please sync and build in Android Studio to validate against your local SDK.
