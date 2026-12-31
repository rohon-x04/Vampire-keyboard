<div align="center">

# 🦇 Vampire Keyboard

### Dark aesthetic. Neon energy. Your style, your rules.

**A custom Android keyboard with 22+ visual themes, expressive tools, language layouts and a dedicated settings studio.**

[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](#requirements)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](#technology)
[![Version](https://img.shields.io/badge/version-0.3.0-ff4fa3?style=for-the-badge)](#changelog)
[![License](https://img.shields.io/badge/license-MIT-c65cff?style=for-the-badge)](LICENSE)

</div>

---

## ✨ The experience

Vampire Keyboard brings a dark, neon-inspired look to everyday typing. The app dashboard, theme gallery and settings screen share a consistent midnight palette, glowing violet accents, rounded panels and clear controls.

- **Midnight dashboard** — quick setup, keyboard status, test field and shortcut manager.
- **Theme studio** — 22 illustrated keyboard backgrounds, colour palettes, gradients and personal pictures.
- **Settings studio** — manage typing behaviour, sound, vibration, animations, key shape, height and spacing.
- **Feature-rich keyboard** — multilingual layouts, translation, clipboard, emoji, text tools and customisation.

## 🎨 Theme collection

| # | Theme | # | Theme |
|---:|---|---:|---|
| 01 | Midnight Purple | 12 | Winter Frost |
| 02 | Electric Blue | 13 | Neon Green |
| 03 | Royal Gold | 14 | Rose Gold |
| 04 | Pink Neon | 15 | Sunset Dream |
| 05 | Blood Red | 16 | Dark Angel |
| 06 | Galaxy Dark | 17 | Horror Red |
| 07 | Sakura Dream | 18 | Cyberpunk |
| 08 | Matrix Hacker | 19 | Sakura Night |
| 09 | Icy Cyan | 20 | Dragon Fire |
| 10 | Dark Crimson | 21 | Starry Night |
| 11 | Anime Black | 22 | Aqua Dream |

Also included: additional solid-colour and gradient presets, plus support for personal background pictures.

## ⚙️ Settings

The dedicated **Keyboard Settings** screen includes:

| Section | Options |
|---|---|
| Typing | Number row, auto capitalisation, double-space full stop |
| Feedback | Key sound, vibration, press animation |
| Appearance | Glass UI, RGB glow, big letters |
| Layout | Rounded / pill / square keys, key height, key spacing |
| Themes | Direct access to the theme gallery |

Settings are stored locally with Android SharedPreferences and use the same preference keys as the keyboard service.

## ⌨️ Keyboard features

- English, Hindi, Bengali, Punjabi, Urdu, Arabic, Russian, Spanish and French layouts.
- Unicode text styles for supported English characters.
- Translation with Google ML Kit.
- Text-to-speech using voices installed on the device.
- Emoji panel and temporary clipboard history.
- Cursor navigation, select all, copy, paste, undo, redo and cut.
- Text tools: upper/lower/title case, word count, date, time and calculator.
- More tools: kaomoji, currency, maths, arrows, reverse text, strikethrough, underline, spaced text, Morse, binary, Base64, line sorting, duplicate removal and text cleanup.
- Up to 16 saved text shortcuts.
- Keyboard appearance controls: glass effect, RGB glow, press animation, key shape, key height and spacing.

## 🚀 Install and build

### Requirements

- Android 8.0 (API 26) or newer.
- Android Studio with a compatible Android SDK, or a Gradle environment configured for Android builds.
- Java 17 for the project toolchain.

### Build in Android Studio

1. Clone this repository.
2. Open the project folder in Android Studio.
3. Allow Gradle sync to finish and install any requested SDK components.
4. Run the `app` configuration on an Android device or emulator.
5. Open **Vampire Keyboard**, tap **Enable keyboard**, then **Choose keyboard**.
6. Open **Keyboard Settings** to customise your layout and **Explore Themes** to choose a look.

### Build an APK from a terminal

If your environment has Gradle and the Android SDK configured:

```bash
gradle assembleDebug
```

The debug APK is normally generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 🛡️ Privacy

- The keyboard's typing and shortcut features are designed to work locally on the device.
- Clipboard history is kept temporarily in memory and is not written to persistent storage. Sensitive clipboard content is skipped when Android or the source app marks it as sensitive; app behaviour may vary.
- The translation feature uses Google ML Kit. Its language models may need to be downloaded before first use. Review Google's current ML Kit privacy and terms information for details about the library.
- Avoid entering passwords or other sensitive information into third-party keyboard fields unless you trust the app and device environment.

## 🧰 Technology

- Kotlin
- Android InputMethodService
- Android native Views
- SharedPreferences
- Google ML Kit Translation

## 🗂️ Project structure

```text
app/src/main/
├── java/com/example/mykeyboard/
│   ├── MainActivity.kt       # Main dashboard and shortcuts
│   ├── SettingsActivity.kt   # Dedicated keyboard settings
│   ├── ThemeActivity.kt      # Theme gallery and personal images
│   ├── Themes.kt             # Colour and gradient presets
│   └── KeyboardService.kt    # Android input method and typing tools
├── res/
│   ├── drawable-nodpi/       # Theme artwork
│   └── xml/                  # Input method metadata
└── AndroidManifest.xml
```

## 📝 Changelog

### v0.3.0 — Settings & UI refresh

- Added a dedicated Keyboard Settings screen.
- Added controls for number row, auto caps, double-space period, sound and vibration.
- Added appearance controls for glass UI, RGB glow, big letters, key shape, key height and spacing.
- Added a direct link from the dashboard to Settings.
- Refreshed project documentation with setup, features and privacy notes.

### v0.2.0 — Vampire UI refresh

- Added the dark vampire dashboard and neon visual style.
- Added the theme gallery with 22 illustrated backgrounds.
- Improved shortcut management and quick setup cards.

---

<div align="center">

**Made for late-night ideas and everyday typing.**

🦇 `VAMPIRE KEYBOARD` · `TYPE IN YOUR OWN STYLE`

</div>
