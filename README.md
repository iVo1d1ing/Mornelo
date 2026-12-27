<div align="center">

<img src="assets/mornelo-banner.png" alt="Mornelo Hero Banner" width="100%" />

<br />

<h1>Mornelo</h1>

<p><strong>Gentle mornings. Powered by Rust.</strong><br />
<sub>A free, open-source Android alarm clock app — built with a pure Rust core and native Kotlin + Jetpack Compose UI. No ads. No trackers.</sub></p>

<p>
  <a href="https://github.com/iVo1d1ing/Mornelo/releases/latest">
    <img src="https://img.shields.io/github/v/release/iVo1d1ing/Mornelo?include_prereleases&style=for-the-badge&color=ffa980&labelColor=1e1e2e&logo=github" alt="Latest Release" />
  </a>
  <a href="https://github.com/iVo1d1ing/Mornelo/releases">
    <img src="https://img.shields.io/github/downloads/iVo1d1ing/Mornelo/total?style=for-the-badge&color=f8df95&labelColor=1e1e2e&logo=android" alt="Downloads" />
  </a>
  <a href="https://github.com/iVo1d1ing/Mornelo/actions/workflows/ci.yml">
    <img src="https://img.shields.io/github/actions/workflow/status/iVo1d1ing/Mornelo/ci.yml?branch=main&style=for-the-badge&color=8cdad1&labelColor=1e1e2e&label=CI" alt="CI Status" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-8cdad1?style=for-the-badge&labelColor=1e1e2e&logo=android&logoColor=8cdad1" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Rust-Core-c5b4fd?style=for-the-badge&labelColor=1e1e2e&logo=rust&logoColor=c5b4fd" alt="Rust Core" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-MIT-f5a6b8?style=for-the-badge&labelColor=1e1e2e" alt="MIT License" />
  </a>
</p>

<p>
  <a href="https://github.com/iVo1d1ing/Mornelo/releases/latest"><strong>⬇ Download Latest APK</strong></a>
  &nbsp;·&nbsp;
  <a href="#features">Features</a>
  &nbsp;·&nbsp;
  <a href="#verify-your-download">Verify</a>
  &nbsp;·&nbsp;
  <a href="#architecture">Architecture</a>
  &nbsp;·&nbsp;
  <a href="#build-from-source">Build</a>
  &nbsp;·&nbsp;
  <a href="ROADMAP.md">Roadmap</a>
</p>

</div>

---

## Install

> **Official releases are published exclusively on GitHub Releases** (Android 8.0+, `arm64-v8a` / `armeabi-v7a` / `x86_64`).

1. Open the [**Releases page**](https://github.com/iVo1d1ing/Mornelo/releases/latest) on your Android phone.
2. Download **`Mornelo-v0.9.0-alpha-release.apk`** (`14.6 MB`).
3. Open the file and allow installation from your browser/files app if prompted.
4. Launch **Mornelo**, grant Notification permission, and tap **Settings → Test alarm now** to preview the wake-up screen!

*(Or install via USB debugging: `adb install -r Mornelo-v0.9.0-alpha-release.apk`)*

*(Tip: you can also track `https://github.com/iVo1d1ing/Mornelo` in **Obtainium**, or use Mornelo's built-in **Settings → App Updates** auto-checker!)*

> **Note about Google Play Protect:** Because **Mornelo** is distributed directly from GitHub (outside Google Play) with a self-signed release key and supports optional direct in-app updates, Android may show a Play Protect warning on first install. You can audit the full source code in this repo, inspect CI builds, and verify the SHA-256 checksum below. See [SECURITY.md](SECURITY.md) for signing details.

---

## Features

| | Feature | What it does |
|---|---|---|
| **Blur & Glass Studio** | Hardware blur & deep theming | 4 themes + custom accent colors, 4 backgrounds (*Minimal*, *Aurora*, *Starlight*, *Solid*), `Off`/`Soft`/`Deep` GPU blur, *Glass*/*Matte*/*Outlined* cards, *Poster*/*Compact*/*Vinyl* rows, card roundness & longer sliding dock (`Long`/`Classic`/`Compact`) |
| **Fast Time Picker** | Wheel, type, or 1-tap nap | Infinite iOS-style drum wheels with haptic snap, **Type** keypad (`630` → `6:30`, `1930` → `7:30 PM`), custom snooze (`1–30m`), plus `+15m`/`+30m`/`+1h`/`+8h` & morning presets |
| **Sleep & Wake Tools** | Vinyl player, cycles & wake check | Spinning vinyl timer with equalizer, **Sleep Cycle Calculator** (4–6 full 90m cycles), liquid-glass **Slide to wake** handle, and optional 5-minute **Wake-up check** |
| **Fluid Motion** | iOS-style glass dock & springs | Tap-and-hold sliding glass bottom nav bar with haptic ticks, press-scale squish, staggered entrance, rolling digits & AM/PM slider |
| **Quick Actions** | Hold to edit or delete & auto-save | Long-press any alarm card for haptic feedback + frosted-glass action sheet; edits to existing alarms save automatically |
| **In-App Updates** | Auto-check & direct install | Checks GitHub Releases on launch with **Update now** / **Leave it** prompt and live download progress |
| **Rust Engine** | `mornelo-core` | Exact scheduling, repeat bitmasks, DST/offset countdowns, mission engine, streak tracking, and update checker |
| **Reliable Alarms** | `AlarmManager.setAlarmClock()` | Rings over the lock screen via foreground service and automatically reschedules after reboot |
| **Gentle Wake-Up** | Gradual fade-in & chimes | 5 built-in harmonic chimes (`Dawn Chime`, `Soft Bell`, `Warm Marimba`, `Morning Bird`, `Lo-Fi Glow`) with `0s–90s` fade-in |
| **Wake Missions** | Beat the snooze habit | `Slide to wake`, `Easy math`, `Medium math`, `Morning phrase` typing, or `15 gentle shakes` |
| **Sleep & Rhythm** | Timer + 7-day streaks | Cozy circular countdown sleep timer with looping chimes and daily on-time wake-up streaks |

---

## Verify Your Download

- **Latest APK (`Mornelo-v0.9.0-alpha-release.apk`) SHA-256:**
  ```text
  a3370825c978e666e96ff95bd7f3c5d104021e22913b6dc5acff928085b6cbcd
  ```
- **Release signing certificate SHA-256:**
  ```text
  6C:D7:C7:B9:25:97:6F:2A:11:0C:BD:90:78:89:A1:B0:7B:47:AC:7E:13:AE:38:77:92:DF:14:B5:6E:FA:4C:76
  ```
- Check on Windows PowerShell: `Get-FileHash .\Mornelo-v0.9.0-alpha-release.apk -Algorithm SHA256`
- Check on Linux / macOS: `sha256sum Mornelo-v0.9.0-alpha-release.apk`

---

## Architecture

```mermaid
flowchart LR
    UI["Kotlin + Jetpack Compose UI"] -->|"JNI Bridge (JSON)"| CORE["mornelo-core (Rust)"]
    UI --> SCHED["AlarmManager + BootReceiver"]
    SCHED --> SVC["AlarmRingingService (Fade-in + Vibrate)"]
    SVC --> RING["AlarmRingingActivity (Lock-Screen Missions)"]
    CORE --> MODS["schedule · missions · streak · updater · store"]
```

```text
Mornelo/
├── .github/workflows/ci.yml   # Runs Rust tests/clippy & builds APK + SHA-256
├── assets/                    # Hero banner & 1024×1024 app icon masters
├── mornelo-core/              # Pure Rust library (zero Android dependency)
│   └── src/                   # alarm · schedule · missions · streak · updater · store · jni_bridge
└── android/                   # Native Kotlin + Jetpack Compose Android app
    └── app/src/main/java/com/mornelo/app/
        ├── bridge/            # Models & MorneloCoreBridge (JNI)
        ├── alarm/             # Scheduler, receivers, foreground service, audio player
        ├── update/            # GitHub Releases checker & safe APK downloader/installer
        └── ui/                # Glass themes, spring components, 4 screens & sheets
```

---

## Brand Icons

<div align="center">
  <img src="assets/mornelo-icon-3d-sunrise.png" alt="Mornelo 3D Sunrise Icon" width="160" />
  &nbsp;&nbsp;&nbsp;&nbsp;
  <img src="assets/mornelo-icon-flat-sky.png" alt="Mornelo Flat Sky Icon" width="160" />
  <br />
  <sub><strong>3D Sunrise</strong> (active launcher icon) &nbsp;·&nbsp; <strong>Flat Morning Sky</strong> (alternate)</sub>
</div>

---

## Build from Source

See [**CONTRIBUTING.md**](CONTRIBUTING.md) for the full setup guide. Quick summary:

```powershell
# 1. Test & lint Rust core
cd mornelo-core
cargo clippy --all-targets -- -D warnings
cargo test

# 2. Build Android native libraries
cargo ndk -t arm64-v8a -t armeabi-v7a -t x86_64 -o ..\android\app\src\main\jniLibs build --release

# 3. Build APK
cd ..\android
.\gradlew.bat assembleDebug
```

---

## Contributing & Security

- [**ROADMAP.md**](ROADMAP.md) — completed milestones & upcoming features
- [**CONTRIBUTING.md**](CONTRIBUTING.md) — build instructions & PR guide
- [**SECURITY.md**](SECURITY.md) — reporting vulnerabilities & release signing details

<div align="center">
  <br />
  <sub>Open source · Zero ads · Zero trackers · <a href="LICENSE">MIT License</a></sub>
</div>
