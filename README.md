# Shield Launcher

A simple, remote-friendly Android TV home screen for NVIDIA SHIELD TV Pro (2019), designed around a small number of large app shortcuts.

## Project status

Initial project scaffold is being prepared. The first milestone is a buildable Android TV launcher shell; app package IDs and device-specific behavior will be verified on the SHIELD before being enabled.

## Planned features

- Three large shortcuts: Vodafone TV, Oneplay and YouTube.
- D-pad and OK navigation with clear focus indication.
- Hidden service menu opened by pressing Back four times.
- A safe route to Android settings and the system home/launcher selection.
- Czech-first interface.

## Build

The project uses Gradle and the Android Gradle Plugin. CI builds a debug APK on pushes and pull requests.

```bash
gradle assembleDebug
```

The APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.

## Notes

The app shortcuts are deliberately not hard-coded to guessed package names. Confirm the installed package IDs on the target SHIELD and add them to `AppTargets.kt` before release.
