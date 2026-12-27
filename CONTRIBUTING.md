# Contributing to Mornelo

Thanks for helping make mornings calmer!

## Development Setup
1. Install **Rust** (`stable`), **JDK 17**, **Android SDK** (API 36), **NDK `28.2.13676358`**, and `cargo-ndk`.
2. Add Rust Android targets:
   ```powershell
   rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android
   cargo install cargo-ndk
   ```
3. Run tests and Clippy in `mornelo-core/`:
   ```powershell
   cd mornelo-core
   cargo clippy --all-targets -- -D warnings
   cargo test
   ```
4. Build the native libraries and debug APK:
   ```powershell
   cargo ndk -t arm64-v8a -t armeabi-v7a -t x86_64 -o ..\android\app\src\main\jniLibs build --release
   cd ..\android
   .\gradlew.bat assembleDebug
   ```

## Workflow
- Pick an open item from [ROADMAP.md](ROADMAP.md) or [Issues](https://github.com/iVo1d1ing/Mornelo/issues).
- Branch off `main` (`feat/...` or `fix/...`) and open a Pull Request.
- GitHub Actions automatically verifies `mornelo-core` (tests + Clippy) and compiles the Android APK.
- Never commit signing keystores (`*.jks`, `*.keystore`) or `keystore.properties`.
