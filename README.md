<div align="center">

# 🦇 VAMPIRE KEYBOARD

### 𝑻𝒚𝒑𝒆 𝒘𝒊𝒕𝒉 𝒂𝒏 𝒆𝒅𝒈𝒆.  𝑮𝒍𝒐𝒘 𝒘𝒊𝒕𝒉 𝒚𝒐𝒖𝒓 𝒐𝒘𝒏 𝒔𝒕𝒚𝒍𝒆.

**A gothic-inspired Android keyboard with expressive text styles, language layouts and a customisable neon toolbar.**

[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](#requirements)
[![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](#tech-stack)
[![Version](https://img.shields.io/badge/version-0.4.0-ff4fa3?style=for-the-badge)](#changelog)
[![License](https://img.shields.io/badge/license-MIT-c65cff?style=for-the-badge)](LICENSE)

**Made by [rohon_x04](https://github.com/rohon-x04) & [vampire_x04](https://github.com/vampire-x04)**

[Features](#-features) · [Languages](#-language--typing) · [Styles](#-text-styles) · [Settings](#-personalisation) · [Install](#-installation) · [Privacy](#-privacy)

</div>

---

## 🦇 About

Vampire Keyboard is a custom Android input method built around a midnight-dark visual identity, neon accents and practical everyday typing tools. Personalise the keyboard with artwork, colour presets, key shapes and toolbar controls. Switch between supported language layouts and choose decorative Unicode text styles from the keyboard itself.

> **Your keyboard. Your colours. Your language. Your style.**

## ✨ Features

### ⌨️ Language & typing
- Dedicated in-keyboard language picker.
- English, Hindi, Bengali, Punjabi, Urdu, Arabic, Russian, Spanish and French layouts.
- Quick language access from the toolbar.
- Shift, caps lock, symbols and optional number row.
- Automatic capitalisation and optional double-space full stop.
- Cursor navigation, select all, copy and paste.
- Emoji panel and clipboard history for ordinary, non-sensitive text.

### 𝑨 Text styles
- Eleven decorative Unicode text styles, plus normal text and small caps.
- Font-style picker with selectable previews.
- Choose a style from the keyboard toolbar.
- Styles are Unicode characters, not installed system fonts. Some apps or devices may render certain characters differently.

### 🎨 Theme universe
- 22 illustrated artwork themes.
- 9 solid-colour presets and 9 gradient presets.
- Add a personal image as the keyboard background.
- Rounded, pill and square key shapes.
- Adjustable key height and spacing.
- Optional glass appearance, RGB glow, larger key labels and press animation.

### 🧰 Quick tools
- Translation powered by Google ML Kit Translation.
- Text-to-speech using voices available on the device.
- Undo, redo, cut, copy, paste and select all (where supported by the target app).
- Uppercase, lowercase, title case, reverse, word count and character count.
- Insert current date and time.
- Calculator for simple expressions.
- Saved phrase shortcuts.

### ⚙️ Customisable toolbar
- Dedicated two-row toolbar.
- Reorder toolbar buttons from Keyboard Settings using the up/down controls.
- Language, text styles, translation, speech, themes, emoji, clipboard, cursor controls, shortcuts, tools and paste.
- Reset toolbar order to the default arrangement.

## 🌍 Supported keyboard layouts

| Language | Layout label |
|---|---|
| English | English |
| Hindi | हिन्दी |
| Bengali | বাংলা |
| Punjabi | ਪੰਜਾਬੀ |
| Urdu | اردو |
| Arabic | العربية |
| Russian | Русский |
| Spanish | Español |
| French | Français |

The language picker changes the keyboard layout. Translation languages are a separate list and depend on Google ML Kit model support.

## 🎨 Personalisation

Open **Keyboard Settings** to adjust:
- Number row
- Automatic capitalisation
- Double-space full stop
- Key sound and vibration
- Press animation
- Glass UI and RGB glow
- Large key labels
- Key shape, height and spacing
- Toolbar button order

Open **Theme Gallery** to browse artwork, solid colours, gradients and personal backgrounds.

## 🚀 Installation

1. Build the project with Android Studio or a local Gradle 8.9 installation.
2. Install the generated debug or release APK on your Android device.
3. Open Vampire Keyboard and tap **Enable keyboard**.
4. Select Vampire Keyboard in Android's input method picker.
5. Open a text field and switch to Vampire Keyboard.
6. Use the toolbar's language and text-style buttons to personalise typing.

### Build from source

```bash
git clone https://github.com/rohon-x04/Vampire-keyboard.git
cd Vampire-keyboard
gradle assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

On Termux, use a compatible Android SDK/Gradle environment or let the repository's GitHub Actions workflow build the APK.

## 🛡️ Privacy

Vampire Keyboard is an input method and can process text entered into other apps. Only enable a keyboard you trust. Avoid entering passwords or sensitive information into untrusted applications. Clipboard capture is kept in memory and skips content marked sensitive by Android; clipboard content is not intended to be uploaded by this app.

Translation uses Google ML Kit. When translation is requested, the selected text is processed by the translation library and may require downloading a language model. Review the library's terms and privacy information before use.

## 🧱 Tech stack

- Kotlin
- Android SDK
- Android InputMethodService
- Google ML Kit Translation
- Gradle Kotlin DSL

## 🗺️ Roadmap

- More keyboard layouts and improved language-specific punctuation.
- Optional toolbar visibility controls.
- More preview artwork and custom colour controls.
- Additional accessibility and layout-size options.

## 🤝 Credits

**Made by [rohon_x04](https://github.com/rohon-x04) & [vampire_x04](https://github.com/vampire-x04)**

Thanks to everyone testing the keyboard and sharing feedback.

## 📄 License

This project is distributed under the license included in [LICENSE](LICENSE).

---

<div align="center">

**🦇 VAMPIRE KEYBOARD · v0.4.0**

*Stay dark. Type bright.*

</div>
