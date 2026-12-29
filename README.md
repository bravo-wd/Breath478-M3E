# 息眠 · Breath478 M3E

[![Latest Release](https://img.shields.io/github/v/release/bravo-wd/Breath478-M3E)](https://github.com/bravo-wd/Breath478-M3E/releases)
[![Downloads](https://img.shields.io/github/downloads/bravo-wd/Breath478-M3E/total?logo=github&color=4C4ECD)](https://github.com/bravo-wd/Breath478-M3E/releases)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-3DDC84?logo=android&logoColor=white)](https://developer.android.com)

**息眠 (Breath478-M3E)** is a Material 3 Expressive Android 4-7-8 sleep breathing app crafted for **eyes-closed & screen-off** guidance using flagship wideband X-axis linear-motor (LRA) haptics.

## Features

- **4-7-8 Breathing Protocol**:
  - Configurable cycles (`4 / 6 / 8 / 10`) and paces (`Fast 0.75x`, `Standard 1.0x`, `Slow 1.25x`) with optional 3-second countdown and dark-mode-only screen dimming.
  - `1.5s` quiet inter-cycle rest separation plus a crisp new-cycle double-tap lead-in so transitions between Exhale (`8s`) and the next Inhale (`4s`) are unmistakable without looking at the screen.
  - Solid morphing M3E `BreathOrb` in Light mode paired with serene wide-wavelength `CircularWavyProgressIndicator` (`60dp` wavelength), keeping daytime screen brightness untouched.
  - Nocturnal ultra-low-luminance Dark mode on the breathing page: hollow wireframe morphing `BreathOrb` (zero solid fill), outlined whisper buttons, muted phase contours (no harsh neon or bright fills), dimmed header crest, near-black canvas & cards, dimmed idle navigation dock, and optional hardware screen dimming to prevent glare at night.
- **Flagship X-Axis LRA Haptics Engine**:
  - Two distinct choreographies tuned for linear actuators: **Tidal Wave (潮汐连续)** — unbroken smooth inhale swell + receding bell-ripple exhale, and **Taptic Pulse (律动微脉)** — sculpted decelerating micro-pulses.
  - Multi-tier capability engine supporting Android 16 `BasicEnvelopeBuilder` hardware envelopes (`ENVELOPE`), 255-level high-resolution continuous waveforms (`HD_WAVE`), and `BASIC` fallback, plus optional soft `7s` Hold micro-pulses and `USAGE_ALARM` bypass for Silent mode.
  - Built-in **Feel Test** (`Inhale / Hold / Exhale` previews) and live **Motor Info** diagnostics card (`hasAmplitudeControl`, hardware preset effects, primitives, envelope support, frequency band, and resonant frequency / Q factor when exposed by the HAL).
- **Screen-Off Foreground Continuation**:
  - Optional `BreathSessionService` (`foregroundServiceType="specialUse"` + bounded `PARTIAL_WAKE_LOCK`) keeps timing and LRA haptic guidance running smoothly after locking the screen or switching apps, with ongoing notification Pause/Resume & Stop actions.
- **Records & Insights**:
  - Tracks total sessions, minutes, current daily streak, 7-day cycle bar chart, date-grouped history, swipe-to-delete and one-tap delete with **Undo**.
- **Material 3 Expressive UI**:
  - Orion-inspired palettes (`ORION`, `OCEAN`, `FOREST`, Material You dynamic wallpaper), Auto / Dark theme mode, independent AMOLED pure-black mode, fixed-width 120Hz sliding pill dock, 120Hz display refresh preference, and bilingual CN/EN/Follow-System switching.

## Build

### Prerequisites

- JDK 17+
- Android SDK Platform 36.1 (`compileSdk = 36` minor 1, `minSdk = 26`, `targetSdk = 36`)

Set `ANDROID_HOME` or configure `sdk.dir` in `local.properties` to point to your Android SDK.

### Build from source

Clone the repository:

```bash
git clone https://github.com/bravo-wd/Breath478-M3E.git
cd Breath478-M3E
```

Run unit tests:

```bash
./gradlew testDebugUnitTest
```

Build the Release APK:

```bash
./gradlew assembleRelease
```

To install a debug build on a connected Android device:

```bash
./gradlew installDebug
```

## Download

Pre-built signed APKs are available on the [Releases](https://github.com/bravo-wd/Breath478-M3E/releases) page.

> **Consistent Release Signing**: Official GitHub Releases from `v1.3.2` onward are signed with a persistent production signing certificate stored in GitHub Actions Secrets, so future versions install directly as in-place upgrades. Local clones without `signing.properties` or signing environment variables fall back to debug signing.

## License

Licensed under the GNU General Public License v3.0. See [LICENSE](LICENSE) for details.
