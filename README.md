<div align="center">

<img src="assets/mornelo-banner.png" alt="Mornelo Hero Banner" width="100%" />

<br />

<h1>Mornelo</h1>

<p><strong>Gentle mornings. Powered by Rust.</strong><br />
<sub>A sleek, calm, and rock-solid Android alarm clock app — built with a pure Rust core and native Kotlin + Jetpack Compose UI.</sub></p>

<p>
  <a href="https://github.com/iVo1d1ing/Mornelo/releases/latest">
    <img src="https://img.shields.io/github/v/release/iVo1d1ing/Mornelo?include_prereleases&style=for-the-badge&color=ffa980&labelColor=1e1e2e&logo=github" alt="Latest Release" />
  </a>
  <a href="https://github.com/iVo1d1ing/Mornelo/releases">
    <img src="https://img.shields.io/github/downloads/iVo1d1ing/Mornelo/total?style=for-the-badge&color=f8df95&labelColor=1e1e2e&logo=android" alt="Downloads" />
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
  <a href="#architecture">Architecture</a>
  &nbsp;·&nbsp;
  <a href="#build-from-source">Build</a>
  &nbsp;·&nbsp;
  <a href="ROADMAP.md">Roadmap</a>
</p>

</div>

---

## Install

> **Try the alpha build right now** (no Play Store account needed):

1. Open the [**Releases page**](https://github.com/iVo1d1ing/Mornelo/releases/latest) on your Android phone.
2. Download **`Mornelo-v0.6.0-alpha-release.apk`**.
3. Open the file and allow installation from your browser/files app if prompted.
4. Launch **Mornelo**, grant Notification permission, and tap **Settings → Test alarm now** to preview the lock-screen wake-up screen!

*(Or via USB debugging: `adb install -r Mornelo-v0.6.0-alpha-release.apk`)*

---

## Features

| | Feature | What it does |
|---|---|---|
| **Glass UI** | 4 iOS-style glass themes | *Liquid Glass*, *Sunset Glass*, *Aurora Mint*, and *Frost Light* with frosted specular borders & live drifting aurora orbs |
| **Fluid Motion** | Spring & wheel animations | Press-scale squish, floating pill dock, staggered card entrance, rolling time digits, and AM/PM segmented slider |
| **In-App Updates** | Direct GitHub Releases updater | Check for new releases, download with live progress, and launch Android's installer right from **Settings** |
| **Rust Engine** | `mornelo-core` | Exact scheduling, repeat bitmasks, DST/timezone-offset countdowns, mission engine, update checker, and streak tracking |
| **Reliable Alarms** | `AlarmManager.setAlarmClock()` | Rings over the lock screen via foreground service and automatically reschedules after reboot |
| **Gentle Wake-Up** | Gradual fade-in & chimes | 5 built-in harmonic chimes (`Dawn Chime`, `Soft Bell`, `Warm Marimba`, `Morning Bird`, `Lo-Fi Glow`) with `0s–90s` fade-in |
| **Wake Missions** | Beat the snooze habit | `Slide to wake`, `Easy math`, `Medium math`, `Morning phrase` typing, or `15 gentle shakes` |
| **Sleep & Rhythm** | Timer + 7-day streaks | Cozy circular countdown sleep timer with looping chimes and daily on-time wake-up streaks |

---

## Architecture

```mermaid
flowchart LR
    UI["Kotlin + Jetpack Compose UI"] -->|"JNI Bridge (JSON)"| CORE["mornelo-core (Rust)"]
    UI --> SCHED["AlarmManager + BootReceiver"]
    SCHED --> SVC["AlarmRingingService (Fade-in + Vibrate)"]
    SVC --> RING["AlarmRingingActivity (Lock-Screen Missions)"]
    CORE --> MODS["schedule · missions · streak · store"]
```

```text
Mornelo/
├── .github/workflows/ci.yml   # Runs Rust tests/clippy & builds debug APK
├── assets/                    # Hero banner & 1024×1024 app icon masters
├── mornelo-core/              # Pure Rust library (zero Android dependency)
│   └── src/                   # alarm · schedule · missions · streak · store · jni_bridge
└── android/                   # Native Kotlin + Jetpack Compose Android app
    └── app/src/main/java/com/mornelo/app/
        ├── bridge/            # Models & MorneloCoreBridge (JNI)
        ├── alarm/             # Scheduler, receivers, foreground service, audio player
        └── ui/                # Theme, pill components, and 4 screens + editor sheet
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

### Prerequisites
- **Rust** (`stable`) + `cargo-ndk` + Android targets:
  ```powershell
  rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android
  cargo install cargo-ndk
  ```
- **JDK 17** (`JAVA_HOME`)
- **Android SDK** (API 35 & 36, Build Tools 35/36, Platform Tools) & **NDK `28.2.13676358`** (`ANDROID_HOME`, `ANDROID_NDK_HOME`)

### 1. Test the Rust core
```powershell
cd mornelo-core
cargo test
```

### 2. Compile Rust `.so` libraries for Android
```powershell
cd mornelo-core
cargo ndk -t arm64-v8a -t armeabi-v7a -t x86_64 -o ..\android\app\src\main\jniLibs build --release
```

### 3. Build the Android APK
```powershell
cd android
.\gradlew.bat assembleDebug
```

---

## Contributing

Check [**ROADMAP.md**](ROADMAP.md) to pick a task, then:

```powershell
git checkout -b feat/your-feature
# make your changes & run `cargo test` inside mornelo-core/
git push -u origin feat/your-feature
```

Open a Pull Request against `main` — GitHub Actions automatically verifies `mornelo-core` and builds the debug APK.

<div align="center">
  <br />
  <sub>Made for calmer mornings · <a href="LICENSE">MIT License</a></sub>
</div>
