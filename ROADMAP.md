# Mornelo Roadmap

A shared checklist for contributors. Pick an item, open a branch (`feat/...`), and send a PR against `main`.

## Completed (`v0.1.0-alpha` → `v0.9.0-alpha`)
- [x] `mornelo-core` Rust engine (scheduling, DST/offset math, 12h/24h helpers, missions, streaks, JSON storage, update checker, JNI bridge)
- [x] 13 unit tests + zero Clippy warnings (`cargo clippy --all-targets -- -D warnings`)
- [x] Multi-ABI `cargo-ndk` build (`arm64-v8a`, `armeabi-v7a`, `x86_64`)
- [x] 4 Mochy/iOS-style Glass Themes (*Liquid Glass*, *Sunset Glass*, *Aurora Mint*, *Frost Light*) + custom **Accent Color** picker
- [x] Collapsible **Blur & Glass Studio** (*Minimal*, *Aurora*, *Starlight*, *Solid*; `Off`/`Soft`/`Deep` GPU blur; *Glass*/*Matte*/*Outlined*; *Poster*/*Compact*/*Vinyl* cards; *Crisp*/*Soft*/*Pill* corners; *Long*/*Classic*/*Compact* bottom dock)
- [x] Tap-and-hold sliding glass bottom navigation dock (wider travel with haptic ticks)
- [x] Fast infinite drum-wheel alarm picker + quick-type keypad (`630` → `6:30`) + `+15m`/`+30m`/`+1h`/`+8h` nap chips
- [x] Auto-save when editing pre-made alarms + long-press Edit / Delete glass action sheet
- [x] Reliable Android 12–16 alarms (`USE_EXACT_ALARM`, `FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK`, DND-bypassing channel, `PARTIAL_WAKE_LOCK`, `cancelAlarm` matching intent action)
- [x] Back-lock & automatic active-alarm recovery on `AlarmRingingActivity` + liquid-glass **Slide to wake** handle
- [x] Anti-oversleep **Wake-up check** (5 min after dismiss, `I'm awake!` notification action, 2 min re-ring fallback)
- [x] Vinyl/chronograph **Sleep Timer** with equalizer + **Sleep Cycle Calculator** (4–6 full 90m cycles)
- [x] Custom snooze duration (`1–30 min`) per alarm and in Alarm Defaults
- [x] Automatic launch update check (`Update now` / `Leave it`) + direct in-app APK download & install
- [x] Mochy-style **About Mornelo** poster card with links & mascot Easter egg
- [x] Private release signing key (`14.57 MB` signed release APK, `isDebuggable = false`)
- [x] Public GitHub repo + green GitHub Actions CI (`Rust Core Tests` + `Android Debug APK`)

## Next (`v0.9.x` → `v1.0.0`)
- [ ] Real-device battery/Doze reliability test notes (Samsung, Xiaomi, Pixel, OnePlus)
- [ ] Custom MP3 / system ringtone picker (no storage permission needed)
- [ ] Skip next occurrence ("Skip tomorrow only")
- [ ] Home-screen "Next Alarm" Glance widget
- [ ] Backup & restore alarms (JSON export / import)
- [ ] Quick Settings tile (`+30m` nap / next alarm)
- [ ] Submit one-time Google Play Protect false-positive appeal for `v1.0.0`
