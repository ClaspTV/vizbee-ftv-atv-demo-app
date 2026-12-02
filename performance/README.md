# SDK performance measurement on Fire TV

This folder holds the scripts that measure what the Vizbee receiver SDK costs a Fire TV app: CPU, main-thread CPU, threads and memory while idle, playing, connected and casting, and memory over repeated cast sessions. The method shared by all platforms (the builds, the rules that keep runs comparable, the results format) is in [SDK Performance Measurement](https://github.com/ClaspTV/vizbee-ios-sample-app/blob/performance/tools/performance/performance-measurement.md). This page covers the Fire TV tools, how to run them, and the traps found while setting them up.

## Builds

The measurements compare builds of this demo app that differ only in the SDK they contain:

| Branch | Build |
|---|---|
| `performance/no-sdk` | No SDK (the baseline): the Vizbee integration removed |
| `performance/vizbee-sdk` | Vizbee Fire TV receiver SDK (`firetv-receiver-sdk` 4.3.5, from repo.claspws.tv) |
| `performance/tools` | These scripts and the results summaries |

Build each with Gradle 8.0 and JDK 17 (the repository has no Gradle wrapper jar):

```bash
<gradle 8.0>/bin/gradle :app:assembleFiretvRelease
cp app/build/outputs/apk/firetv/release/app-firetv-release.apk <apk dir>/<build>.apk
```

## Requirements

- The Fire TV stick on the same Wi-Fi as the iPhone, with ADB debugging on, connected with `adb connect <ip>:5555`.
- An iPhone connected by USB that runs the iOS sample app's `CastSessionTests` to connect and cast to the TV. Build its test bundle from the `performance/vizbee-sdk` branch of `ClaspTV/vizbee-ios-sample-app` with `xcodebuild build-for-testing -project VizbeeDemo.xcodeproj -scheme VizbeeDemo -configuration Release -destination 'id=<iphone udid>' -derivedDataPath <dir>`, and pass the `.xctestrun` file it writes under `<dir>/Build/Products/`.
- The TV's name as the phone's cast list shows it.

## Running

```bash
performance/measure_firetv.sh <tv adb serial> <iphone udid> <iphone .xctestrun> "<tv name>" <output dir> 3 \
    no-sdk=<apk dir>/no-sdk.apk vizbee-sdk=<apk dir>/vizbee-sdk.apk
/usr/bin/python3 -I performance/firetv_summary.py summary <output dir>/firetv.csv <output dir>/sessions.csv
```

Each build is installed once and the TV rebooted, then each round restarts the app and measures each scenario:

| Scenario | What runs |
|---|---|
| idle | The app on its home screen, no phone connected |
| playing | A video started on the TV, no phone connected (Vizbee build only; for the build without the SDK this is the casting scenario) |
| connected | The phone connected through Vizbee, the app on its home screen (Vizbee build only) |
| casting | A video playing: cast from the iPhone for the Vizbee build, started on the TV for the build without the SDK |

Settings:
- `SCENARIOS` runs a subset (default `idle playing connected casting`).
- `WINDOW` sets the CPU window (default 120 s).
- `SESSIONS=10` adds memory over 10 cast sessions in a row, read 10–40 s after each disconnect.

The script's header describes every step and check. Results are appended to `firetv.csv` and `sessions.csv` in the output directory. The summary prints the mean of each metric per build and scenario, and the memory growth per session (slope from session 2 on, so a one-time cost in the first session is left out). Only each run's `summary.md` goes into `results/<date>-<device>/`.

## How each metric is measured

| Metric | Tool |
|---|---|
| CPU | CPU time from `/proc/<pid>/stat` (all threads) over the window |
| Main thread | The main thread's CPU time from `/proc/<pid>/task/<pid>/stat` |
| Threads | Thread count from `/proc/<pid>/status` |
| Memory | `dumpsys meminfo` TOTAL PSS plus swapped PSS, median of 3 samples 10 s apart, read after the CPU window |

A window counts only if the app is in the foreground at its start and end.

## Traps that silently break a run

Each of these produced wrong numbers at least once before it was caught.

- After an app is installed, Fire OS links its DIAL name only after a reboot; until then the phone never connects. The script reboots after installing.
- The stick sleeps after 5 minutes without remote input, which sends the app to the background. The script runs `svc power stayon true`; restore the setting after the run.
- With several profiles, "Who's watching?" appears after boot or wake, and the first key press after boot is ignored. Press until it is gone; the stick keeps the last profile used.
- `dumpsys meminfo` makes the app report its heap, which costs CPU. Never run it inside a CPU window.
- With `set -o pipefail`, `adb shell dumpsys … | grep -m 1` fails on a broken pipe; grep on the device instead.
- The demo app's original video URLs return 403. Both build branches play Big Buck Bunny instead.

## Adding a metric

1. Add the scenario or reading to `measure_firetv.sh`, keeping its rules: the builds are taken in turn each round, each window is checked before it counts, and results are appended to a CSV.
2. Add it to `firetv_summary.py` and to the tables above.
3. If the metric is new to every platform, describe it in the shared [SDK Performance Measurement](https://github.com/ClaspTV/vizbee-ios-sample-app/blob/performance/tools/performance/performance-measurement.md) page.
