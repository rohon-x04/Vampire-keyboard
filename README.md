<div align="center">

# 🦇 VAMPIRE KEYBOARD

### 𝑻𝒚𝒑𝒆 𝒘𝒊𝒕𝒉 𝒂𝒏 𝒆𝒅𝒈𝒆. 𝑮𝒍𝒐𝒘 𝒘𝒊𝒕𝒉 𝒚𝒐𝒖𝒓 𝒐𝒘𝒏 𝒔𝒕𝒚𝒍𝒆.

**A dark, neon-inspired Android keyboard built for personalisation, expressive text and everyday typing.**

[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](#requirements)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](#tech-stack)
[![Version](https://img.shields.io/badge/version-0.3.1-ff4fa3?style=for-the-badge)](#changelog)
[![License](https://img.shields.io/badge/license-MIT-c65cff?style=for-the-badge)](LICENSE)

**Created by [@rohon_x04](https://github.com/rohon-x04) & [@vampire_x04](https://github.com/vampire-x04)**

[Features](#-features) · [Themes](#-theme-universe) · [Fonts](#-text-styles--fonts) · [Install](#-installation) · [Privacy](#-privacy)

</div>

---

## 🦇 About

Vampire Keyboard is a custom Android input method with a gothic-dark visual identity, neon accents and a collection of tools designed to make typing more expressive. Choose an illustrated theme, adjust the keyboard layout, switch text styles, use quick editing tools or save phrases you type often.

> **Your keyboard. Your colours. Your way of typing.**

## ✨ Features

### 🎨 Personalisation
- **22 illustrated artwork themes** inspired by neon, gothic, fantasy and cyberpunk aesthetics.
- **9 solid-colour presets** and **9 gradient presets** — 40 built-in looks in total.
- Add a personal image as the keyboard background and remove it whenever you want.
- Customisable key shape: rounded, pill or square.
- Adjustable key height and spacing.
- Optional glass-style toolbar, RGB glow, press animation and larger key labels.

### ⌨️ Everyday typing
- English, Hindi, Bengali, Punjabi, Urdu, Arabic, Russian, Spanish and French layouts.
- Optional number row and automatic capitalisation.
- Optional double-space full stop, key sound and vibration.
- Shift and caps-lock controls, backspace and symbol access.
- Emoji panel and quick clipboard access.
- Up to **16 saved shortcuts** for reusable phrases.

### 𝑻𝒆𝒙𝒕 𝒔𝒕𝒚𝒍𝒆𝒔 & fonts
Cycle through **11 Unicode decorative text styles** from the keyboard toolbar:

| Style | Preview |
|---|---|
| Bold | 𝐕𝐚𝐦𝐩𝐢𝐫𝐞 |
| Bold italic | 𝑽𝒂𝒎𝒑𝒊𝒓𝒆 |
| Script | 𝓥𝓪𝓶𝓹𝓲𝓻𝓮 |
| Fraktur | 𝖁𝖆𝖒𝖕𝖎𝖗𝖊 |
| Sans | 𝖵𝖺𝗆𝗉𝗂𝗋𝖾 |
| Sans bold | 𝗩𝗮𝗺𝗽𝗶𝗿𝗲 |
| Sans italic | 𝘝𝘢𝘮𝘱𝘪𝘳𝘦 |
| Sans bold italic | 𝙑𝙖𝙢𝙥𝙞𝙧𝙚 |
| Monospace | 𝚅𝚊𝚖𝚙𝚒𝚛𝚎 |
| Fullwidth | Ｖａｍｐｉｒｅ |
| Circled | Ⓥⓐⓜⓟⓘⓡⓔ |

*These are Unicode character styles, not installable system fonts. Appearance depends on the app and device font support; some characters may not be available everywhere.*

### 🧰 Smart tools
- Translate text with Google ML Kit Translation.
- Text-to-speech using voices available on the device.
- Undo, redo, cut, copy, paste, select all and cursor navigation.
- Uppercase, lowercase, title case, word count and character count.
- Insert current date and time.
- Calculator for simple arithmetic expressions.
- Kaomoji, currency symbols, mathematical symbols and arrows.
- Reverse text, strikethrough, underline and spaced text.
- Morse code, binary, Base64 encode/decode, sort lines, remove duplicate lines and clean spacing.
- Create hashtags, generate a random number or password, and insert a coin-flip result.

## 🌌 Theme universe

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

Plus 9 solid palettes, 9 gradients and personal background images.

## ⚙️ Settings studio

| Category | Available controls |
|---|---|
| Typing | Number row, auto capitalisation, double-space full stop |
| Feedback | Key sound, vibration, press animation |
| Appearance | Glass UI, RGB glow, larger key labels |
| Key layout | Rounded / pill / square, key height, key spacing |
| Themes | Open the theme gallery and choose artwork or colour presets |

Preferences are stored locally with Android SharedPreferences and read by the keyboard service.

## 📲 Installation

### Requirements
- Android **8.0 (API 26) or newer**.
- Java **17**.
- Android Studio and Android SDK for a local build, or the included GitHub Actions workflow.

### Build with Android Studio
1. Clone this repository.
2. Open the project folder in Android Studio.
3. Allow Gradle sync and install any requested SDK components.
4. Build and run the `app` configuration on a device or emulator.
5. Open Vampire Keyboard, select **Enable keyboard**, then **Choose keyboard** in Android settings.
6. Visit **Keyboard Settings** and **Explore Themes** to customise your setup.

### Build a debug APK from a terminal

With Java, Gradle and Android SDK configured:

```bash
gradle assembleDebug
```

APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### GitHub Actions

The workflow in `.github/workflows/build.yml` runs `gradle assembleDebug` on pushes and manual workflow dispatch. Check the **Actions** tab for build logs. A successful build publishes a GitHub Release containing the debug APK.

## 🛡️ Privacy notes

- The keyboard's main typing, theme and shortcut features are designed to work locally on the device.
- Clipboard items are held temporarily in memory; sensitive clipboard content is skipped when Android or the source app marks it as sensitive. Behaviour can vary by app and Android version.
- Translation uses Google ML Kit. Translation models may be downloaded to the device; review Google's current ML Kit documentation and terms for details.
- Text-to-speech uses services and voices installed on the device.
- As with any third-party keyboard, avoid typing passwords or other sensitive information unless you trust the keyboard and device environment.

## 🧱 Tech stack

- **Language:** Kotlin
- **Platform:** Android / `InputMethodService`
- **UI:** Android native Views
- **Preferences:** SharedPreferences
- **Translation:** Google ML Kit Translation
- **Build:** Gradle, GitHub Actions

## 🗂️ Project structure

```text
.
├── .github/workflows/build.yml
├── app/src/main/
│   ├── java/com/example/mykeyboard/
│   │   ├── MainActivity.kt       # Dashboard and shortcut manager
│   │   ├── SettingsActivity.kt   # Keyboard settings
│   │   ├── ThemeActivity.kt      # Theme gallery and custom images
│   │   ├── Themes.kt             # Colour and gradient presets
│   │   └── KeyboardService.kt    # Keyboard and typing tools
│   ├── res/drawable-nodpi/       # Theme artwork and app icon art
│   ├── res/mipmap-anydpi-v26/    # Launcher icon
│   └── res/xml/                  # Input method metadata
├── LICENSE
└── README.md
```

## 🧭 Roadmap ideas

Potential future improvements (not advertised as implemented yet):
- User-selectable font packs using bundled, properly licensed font files.
- Per-language keyboard layout preferences and a layout preview.
- Export/import of theme and shortcut settings.
- More accessibility options, including contrast and key-label sizing presets.
- Optional sound packs and additional haptic patterns.

## 📝 Changelog

### v0.3.1 — Documentation & build-fix patch
- Expanded the README with the complete feature list, 11 Unicode text styles, theme catalogue, privacy notes and contributor credits.
- Corrected the `TextView` single-line API call in `MainActivity.kt` to use `setSingleLine(false)`.

### v0.3.0 — Settings & UI refresh
- Added a dedicated Keyboard Settings screen.
- Added controls for number row, auto caps, double-space period, sound and vibration.
- Added appearance controls for glass UI, RGB glow, big letters, key shape, key height and spacing.
- Added dashboard navigation to Settings.

### v0.2.0 — Vampire UI refresh
- Added a dark vampire dashboard and neon visual style.
- Added the illustrated theme gallery and shortcut management improvements.

---

<div align="center">

### 🦇 MADE WITH PASSION BY ROHON_X04 & VAMPIRE_X04

**VAMPIRE KEYBOARD · OWN YOUR STYLE · TYPE YOUR WAY**

</div>
