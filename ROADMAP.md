# Mornelo Roadmap

A shared checklist for collaborators. Pick an item, open a branch (`feat/...`), and send a PR against `main`.

## v0.1.0-alpha (Done)
- [x] `mornelo-core` Rust engine (scheduling, DST/offset math, missions, streaks, JSON storage, JNI bridge)
- [x] 8 unit tests covering scheduling, timezone offsets, missions, and streaks
- [x] `cargo-ndk` build for `arm64-v8a`, `armeabi-v7a`, and `x86_64`
- [x] Twilight Dark + Sunrise Light Jetpack Compose UI
- [x] Floating pill bottom navigation (Alarms / Sleep / Rhythm / Settings)
- [x] Bottom-sheet alarm editor with live chime preview
- [x] `AlarmManager.setAlarmClock()` exact scheduling + `BootReceiver` reboot recovery
- [x] Foreground ringing service with gentle volume fade-in + vibration
- [x] Full-screen lock-screen wake-up activity (Slide, Easy/Medium Math, Typing, Shake)
- [x] 5 synthesized gentle chime WAVs + custom 1024×1024 app icon

## v0.2.0 (Next)
- [ ] Real Android phone testing checklist (Doze mode, OEM battery killers, reboot recovery)
- [ ] Smooth gesture slide-to-dismiss handle on `AlarmRingingActivity`
- [ ] Custom user MP3 / system ringtone picker
- [ ] Per-alarm volume cap & snooze limit badge
- [ ] Adaptive monochrome Android 13+ themed icon

## v0.3.0
- [ ] QR / barcode wake-up mission
- [ ] Optional wake-up check notification (5 min after dismiss)
- [ ] Home-screen "Next Alarm" Glance widget
- [ ] Signed Play Store `.aab` release pipeline via GitHub Actions

## v1.0.0
- [ ] Polish animations & haptic feedback across all screens
- [ ] Public launch, website (`mornelo.app` / `mornelo.com`), and store listing
