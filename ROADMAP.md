# Mornelo Roadmap

A shared checklist for contributors. Pick an item, open a branch (`feat/...`), and send a PR against `main`.

## Completed (`v0.1.0-alpha` → `v0.6.1-alpha`)
- [x] `mornelo-core` Rust engine (scheduling, DST/offset math, 12h/24h helpers, missions, streaks, JSON storage, update checker, JNI bridge)
- [x] 13 unit tests + zero Clippy warnings (`cargo clippy --all-targets -- -D warnings`)
- [x] Multi-ABI `cargo-ndk` build (`arm64-v8a`, `armeabi-v7a`, `x86_64`)
- [x] 4 iOS-style Glass Themes (*Liquid Glass*, *Sunset Glass*, *Aurora Mint*, *Frost Light*)
- [x] 3 clean background styles (*Minimal*, *Starlight*, *Solid*)
- [x] Fluid spring animations, rolling time digits, floating pill nav & AM/PM segmented picker
- [x] Long-press haptic Edit / Delete glass action sheet
- [x] `AlarmManager.setAlarmClock()` scheduling + `BootReceiver` reboot recovery
- [x] Foreground ringing service with gentle volume fade-in + vibration + 5 built-in chimes
- [x] Full-screen lock-screen wake-up activity (Slide, Easy/Medium Math, Typing, Shake)
- [x] Automatic launch update check (`Update now` / `Leave it`) + direct in-app APK download & install
- [x] Private release signing key (`14.51 MB` signed release APK, `isDebuggable = false`)
- [x] Minimal permissions (`USE_EXACT_ALARM` & `LOCKED_BOOT_COMPLETED` removed)
- [x] Public GitHub repo + green GitHub Actions CI (`Rust Core Tests` + `Android Debug APK`)

## Next (`v0.7.0`)
- [ ] Real-device battery/Doze reliability test notes (Samsung, Xiaomi, Pixel, OnePlus)
- [ ] Custom MP3 / system ringtone picker
- [ ] Swipe/slide-to-dismiss gesture handle on `AlarmRingingActivity`
- [ ] Snooze counter & per-alarm quick-disable chip

## Future (`v0.8.0` → `v1.0.0`)
- [ ] QR / barcode wake-up mission
- [ ] Optional wake-up check notification (5 min after dismiss)
- [ ] Home-screen "Next Alarm" Glance widget
- [ ] Reproducible GitHub Actions signed release workflow
