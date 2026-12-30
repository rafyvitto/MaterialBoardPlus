<p align="center">
  <img src="docs/icon.png" width="128" alt="MaterialBoard+ icon" />
</p>

<h1 align="center">MaterialBoard+</h1>

<p align="center">
  A private Android keyboard built with Jetpack Compose and Material 3 Expressive,<br/>
  with simultaneous <b>English + Spanish</b> prediction, curated theme presets, and<br/>
  <b>Aurora Expressive</b>, <b>Material 3 Frosted</b>, and <b>Liquid Glass</b> design systems.
</p>

<p align="center">
  <a href="https://github.com/rafyvitto/MaterialBoardPlus/releases"><img src="https://img.shields.io/github/v/release/rafyvitto/MaterialBoardPlus?include_prereleases&label=release&color=0a7bbb" alt="Latest release" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/rafyvitto/MaterialBoardPlus?color=0a7bbb" alt="License: GPL-3.0" /></a>
  <a href="https://github.com/rafyvitto/MaterialBoardPlus/stargazers"><img src="https://img.shields.io/github/stars/rafyvitto/MaterialBoardPlus?style=social" alt="GitHub stars" /></a>
</p>

> [!WARNING]
> **MaterialBoard+ is in active early development (alpha).**
> Expect rough edges and breaking changes between builds. Keep another keyboard installed as a
> backup while testing.

---

## Design Systems

<p align="center">
  <img src="docs/screenshots/render-design-systems.jpg" width="820" alt="MaterialBoard+ design systems render: Aurora Expressive, Material 3 Frosted, and Liquid Glass" />
</p>

> Rendered showcase of the three signature design systems (plus solid **Material 3 Expressive**).

## Theme Presets

<p align="center">
  <img src="docs/screenshots/render-themes.jpg" width="820" alt="MaterialBoard+ theme presets render: Neon, Nothing, Minecraft, and Neumorphism" />
</p>

Curated keyboard presets ported from [Expressive-Keyboard](https://github.com/kotlalipopus/Expressive-Keyboard) live under **Settings → Appearance → Themes**:
**Material You**, **Material 3**, **Classic**, **One UI**, **Nothing**, **Neumorphism**, **Neon**, and **Minecraft**.

## Features

<p align="center">
  <img src="docs/screenshots/render-features.jpg" width="820" alt="MaterialBoard+ features render: EN + ES Together, One-Handed Mode, and Incognito & Privacy" />
</p>

### On-Device Screenshots

| Aurora Expressive Keyboard | Incognito Mode Active | Settings Hub | Themes Submenu |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/keyboard-aurora.png" width="200" alt="Aurora Expressive keyboard on device" /> | <img src="docs/screenshots/keyboard-aurora-incognito.png" width="200" alt="Incognito mode active on Aurora Expressive keyboard" /> | <img src="docs/screenshots/settings-aurora.jpg" width="200" alt="MaterialBoard+ Settings hub in Aurora Expressive" /> | <img src="docs/screenshots/themes-menu.png" width="200" alt="Themes submenu with live swatches" /> |

### Typing & Correction
- **Dual-language autocorrect (EN + ES together):** Words valid in either language are never "corrected". Typos are fixed toward whichever language you are currently writing in, detected automatically from recent words.
- **Typing-aware matching:** Neighboring-key slips, swapped letters, doubled/missing letters, missing accents (`manana` → `mañana`, `corazon` → `corazón`), and apostrophes (`dont` → `don't`, `im` → `I'm`).
- **Gboard-style suggestion strip:** Best match highlighted in the center when autocorrect will trigger; long-press any suggestion to stop suggesting it.
- **Quick undo:** Pressing backspace right after an autocorrection restores what you typed and remembers it.
- **Next-word & emoji suggestions:** On-device prediction plus EN + ES keyword emoji suggestions.
- **Personal dictionary:** Review, add, remove, or unblock learned words on-device.
- **Smart typing extras:** Auto-capitalization, double-space period, smart punctuation spacing.

### Keyboard & Gestures
- **Layouts:** QWERTY, QWERTY Español (`Ñ`), QWERTZ, AZERTY, and Colemak; two symbol pages; number and phone pads.
- **Clean modern layout:** Circular `?123` / `ABC` and `Enter` pills, tonal punctuation keys, white/elevated emoji key, crisp top-right number hints, optional number row, and key previews.
- **Gestures:** Rolling multi-touch, slide on the space bar to move the cursor, slide left from backspace to select & delete whole words, backspace repeat.
- **Toolbar & panels:** Compact evenly spaced toolbar (Emoji, Clipboard, Text editing, Incognito, Settings) that expands to reveal One-handed mode, Undo, and Redo.
- **One-handed mode:** Shifts the keyboard cleanly for thumb reach with expand and flip-side controls.
- **Field-aware:** Adapts Enter icon and bottom-row keys for email, URL, number, and phone fields; disables learning and suggestions in password/private fields.

### Privacy & Customization
- **On-device typing & clipboard:** Everything you type, copy, and learn stays strictly on your device. Internet access is used solely by the GitHub updater to check for and optionally download new releases.
- **In-app GitHub updater:** Proactive 12-hour update checks with release notes, live APK download progress, package verification, **Skip version** / **Later**, and Android `PackageInstaller` installation (also accessible in **Settings → About**).
- **Incognito mode:** One-tap toggle in the toolbar with a brief confirmation pill, high-contrast active eye icon, and persistent spacebar indicator. Also activates automatically in incognito/private fields.
- **Clipboard history:** Pin or delete items; unpinned clips expire after 1 hour; sensitive clipboard content is never saved.
- **Modernized Settings hub:** Foldate-inspired grouped cards (**Appearance**, **Typing & Input**, **System**) with live value labels, a pill search bar, adaptive two-pane layout on wide/unfolded screens, and an interactive Welcome & setup guide (replayable from **About**).
- **Appearance:** Dynamic wallpaper colors or fixed accents, 6 palette styles, light/dark/system, Aurora rim glow slider, scalloped M3E badges, key styles (**Tonal**, **Borderless**, **Expressive pills**), and key height scaling.

## Requirements

- Android 8.0 (API 26) or newer. AGSL glass shaders run on Android 13+ with graceful Canvas fallbacks on older versions.

## Install

Download the signed APK from the [Releases](https://github.com/rafyvitto/MaterialBoardPlus/releases) page, install it, then open **MaterialBoard+** and follow the two quick setup steps:
1. **Enable MaterialBoard+** in your system keyboard list.
2. **Switch to MaterialBoard+** as your active input method.

## Build from source

1. Clone the repository and open it in a recent Android Studio.
2. Build with Gradle:
   ```sh
   ./gradlew :app:assembleDebug
   ```
   For a signed release build (`./gradlew :app:assembleRelease`), create a git-ignored `keystore.properties` in the project root with `storeFile`, `storePassword`, `keyAlias`, and `keyPassword`.
3. Run unit tests:
   ```sh
   ./gradlew :app:testDebugUnitTest
   ```

**Tech stack:** Kotlin, Jetpack Compose, Material 3 (Expressive), `InputMethodService`, DataStore, `graphics-shapes`, Haze 2.

## Roadmap

- Glide (swipe) typing and bundled n-gram language model.
- Offline voice input and on-device neural prediction.
- Emoji search and skin-tone picker, additional languages, settings import/export.

## Credits

MaterialBoard+ stands on the shoulders of these projects:

- **[PhoneMaterial+](https://github.com/rafyvitto/PhoneMaterialPlus)** (by rafyvitto) — Theme engine, Aurora Expressive design system, Material 3 Expressive components, glass chrome, and app aesthetic (GPL-3.0).
- **[LauncherMaterialPlus](https://github.com/rafyvitto/LauncherMaterialPlus)** (by rafyvitto) — Seed color generator, motion curves, Frosted / Liquid Glass engine foundations, and in-app GitHub updater (GPL-3.0).
- **[Expressive-Keyboard](https://github.com/kotlalipopus/Expressive-Keyboard)** (by kotlalipopus) — Color palettes and styling inspiration for the built-in theme presets.
- **[Chris Banes / Haze](https://github.com/chrisbanes/haze)** — Real-time backdrop blur (`hazeBlur`) and refractive glass (`hazeGlass`) (Apache-2.0).
- **[QWEA0 / Liquid-Glass-Android](https://github.com/QWEA0/Liquid-Glass-Android)** — AGSL lens-rim refraction shader and gravity-sensor specular light (MIT).
- **[marodriguezd / material-3-frosted](https://github.com/marodriguezd/material-3-frosted)** — Material 3 Frosted design guidelines (MIT).
- **[FrequencyWords](https://github.com/hermitdave/FrequencyWords)** (by Hermit Dave) — English and Spanish word lists from OpenSubtitles 2018 (CC BY-SA 4.0).
- Feature set inspired by Gboard and FUTO Keyboard. No FUTO Keyboard code is included.

## Support

If you enjoy MaterialBoard+, you can support its development on **[Ko-fi](https://ko-fi.com/rafyvitto)**.

## License

MaterialBoard+ is released under the [GNU General Public License v3.0](LICENSE). Code and resources from credited projects keep their original licenses.
