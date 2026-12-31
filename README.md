# Vampire Keyboard

An Android keyboard written in Kotlin.

> UI refresh: dark vampire aesthetic with neon violet/pink accents, redesigned home screen, and an upgraded theme gallery.

## Features
- Layouts: English, Hindi, Bengali, Punjabi, Urdu, Arabic, Russian, Spanish, French
- 12 Unicode font styles (English letters only)
- Translator (Google ML Kit, on device; not for Punjabi)
- Text to voice (uses the voices installed on your phone)
- 22 artwork themes, colour and gradient themes, and your own pictures and a custom background picture
- Emoji panel
- Clipboard history (last 5 items, kept in memory)
- Cursor keys, select all, copy, paste

- Tools panel: undo, redo, cut, delete word, home, end, date, time, calculator, UPPER, lower, Title, word count
- Settings: number row, key sound, vibration, auto caps, double-space full stop, key height
- Caps lock (double-tap shift)

- More tools: kaomoji, currency, math and arrow panels, reverse, strikethrough, underline, spaced text, Morse, binary, Base64 encode and decode, sort lines, unique lines, clean spaces, snake_case, hashtags, password, random number, coin flip

- Shortcut grid: up to 16 saved phrases, added in the app

- Look and style: glass UI, press effect, big letters, key shape and gap

- RGB glow, app icon and a restyled app screen
- Refreshed home dashboard with setup cards, keyboard status panel, test field and shortcut manager
- Redesigned theme gallery with labelled two-column artwork cards and clearer selected-theme borders

## Build
1. Open this folder in Android Studio and let it sync.
2. Run it on a device with Android 8.0 or newer.
3. In the app, tap **Enable keyboard**, then **Choose keyboard**.

## How to use
| Button | Action |
|---|---|
| Language name | Next typing layout |
| Aa | Next font style |
| →xx | Translation target language |
| Translate | Translate selected text, or text before the cursor |
| 🔊 | Read the text aloud |
| 🎨 | Theme screen |
| 😀 / 📋 | Emoji / clipboard history |

## Privacy
- The keyboard code does not send what you type to a server.
- The ML Kit library adds internet permission and downloads language models on first use. See Google's ML Kit terms for the data the library itself collects.
- Clipboard items marked sensitive are not saved. Not every app marks them.
