# Shield Launcher

A simple Czech-first Android TV launcher designed for family use. The home screen contains three large shortcuts for Vodafone TV, Oneplay and YouTube, with D-pad navigation and a hidden service menu.

## Features

- Large TV-friendly shortcuts for Vodafone TV, Oneplay and YouTube.
- Uses the installed applications' own icons; shows a fallback symbol if a shortcut app is missing.
- Remote-friendly navigation with D-pad and OK.
- Hidden service menu opened by pressing **Back four times**.
- Additional installed-app list, including Google Play when available.
- Access to Android settings and a way to return to the device's original Home screen.
- Dark Full HD layout with a subtle gradient background.

## Supported devices

| Device | Android | Startup behavior |
| --- | --- | --- |
| NVIDIA SHIELD TV Pro (2019) | Tested | Set Shield Launcher as the default Home app. On the tested SHIELD, the stock Google TV launcher had to be disabled for Android to select Shield Launcher consistently. |
| Xiaomi Mi Box 4 (MIBOX4) | Android 9 / API 28, tested | A boot receiver starts Shield Launcher after the device finishes booting. The Xiaomi Home app remains installed; the device's Home button may still open Xiaomi Home. |

Other Android TV devices may work, but their Home-app and background-start behavior depends on the device manufacturer and Android version.

## Install

Install the debug APK on the Android TV device:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Open Shield Launcher once after installation. This first launch is important on Android versions that keep newly installed apps in the stopped state until the user opens them.

## Configure automatic startup

### Xiaomi Mi Box 4 (Android 9)

No separate setting is required inside the launcher. Automatic startup is built into the app:

- The manifest requests `RECEIVE_BOOT_COMPLETED`.
- `BootReceiver` listens for `android.intent.action.BOOT_COMPLETED`.
- On Android 9 (API 28), it opens Shield Launcher after the system finishes booting.

After installing or updating, open Shield Launcher once, then restart the Mi Box to test it.

**Important:** Do not use Android's **Force stop** as the normal way to leave the launcher. A force-stopped app can stop receiving boot broadcasts until it is opened manually again. To return to Xiaomi Home, press Back four times, open **Servisní nabídka**, then choose **Zpět na původní Xiaomi obrazovku**. This opens Xiaomi Home without force-stopping Shield Launcher.

The Home button on the Xiaomi remote may still open Xiaomi Home because some Xiaomi firmware versions do not reliably let a third-party launcher become the default Home app. The boot receiver is a compatibility fallback for startup; it does not replace the system Home-button assignment.

### NVIDIA SHIELD TV

Set Shield Launcher as the default Home app in Android TV settings.

On the SHIELD TV Pro 2019 tested with this project, Android continued choosing the stock Google TV launcher until it was disabled. The following ADB commands were used on that device:

```bash
adb shell cmd package set-home-activity --user 0 com.marthinek.shieldlauncher/.MainActivity
adb shell pm disable-user --user 0 com.google.android.tvlauncher
```

To restore the stock Google TV launcher:

```bash
adb shell pm enable --user 0 com.google.android.tvlauncher
```

Disabling the stock launcher is device-specific; do not run these commands on another Android TV model without first checking its launcher package and recovery method.

## Service menu

Press the remote's **Back** button four times in quick succession to open the service menu.

- **Nastavení Androidu** – opens Android settings.
- **Další aplikace** – lists installed apps that expose a launchable Android TV or standard launcher activity.
- **Zpět na původní Xiaomi obrazovku** – opens the device's existing Home activity without force-stopping Shield Launcher.
- **Informace o Shield Launcheru** – opens the app's Android settings page.
- **Výběr výchozí obrazovky** – opens the system Home-app settings when supported by the device.

## Build from source

The project uses Android Gradle Plugin 8.13.2, Kotlin 2.2.20, Gradle 8.13 and JDK 17.

From the repository root:

```bash
export JAVA_HOME=/path/to/jdk-17
export PATH="$JAVA_HOME/bin:$PATH"

gradle --version
gradle clean assembleDebug
```

If using a local Gradle 8.13 distribution:

```bash
./gradle-8.13/bin/gradle clean assembleDebug
```

The APK is produced at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

GitHub Actions also builds the debug APK on pushes and pull requests.

## Download releases

Published versions are available on the GitHub **Releases** page. Each release contains:

- a signed installable APK (`Shield-Launcher-vX.Y.Z.apk`);
- a SHA-256 checksum file for verifying the download.

Normal pushes to `main` create CI build artifacts. A public release is created when a version tag such as `v0.1.1` is pushed.

### One-time release signing setup

Release APKs must always use the same private signing key so Android can install future versions as updates. The keystore must never be committed to this repository.

Create a dedicated release keystore on a trusted computer and keep a secure backup:

```bash
keytool -genkeypair -v \
  -keystore shield-launcher-release.jks \
  -alias shieldlauncher \
  -keyalg RSA -keysize 4096 -validity 10000
```

Create a Base64 copy for the GitHub Actions secret:

```bash
base64 -w 0 shield-launcher-release.jks > shield-launcher-release.jks.base64
```

In the repository, open **Settings → Secrets and variables → Actions → New repository secret** and add these four secrets:

| Secret name | Value |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Contents of `shield-launcher-release.jks.base64` |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | `shieldlauncher` |
| `ANDROID_KEY_PASSWORD` | Key password |

Alternatively, with GitHub CLI:

```bash
gh secret set ANDROID_KEYSTORE_BASE64 < shield-launcher-release.jks.base64
gh secret set ANDROID_KEYSTORE_PASSWORD
gh secret set ANDROID_KEY_ALIAS --body shieldlauncher
gh secret set ANDROID_KEY_PASSWORD
```

Delete the temporary Base64 file after uploading it and keep the original `.jks` file backed up securely. Anyone who loses the release key will not be able to publish compatible updates to existing installations.

### Publish a new version

1. Update `versionCode` (increase it) and `versionName` in `app/build.gradle.kts`.
2. Commit and push the changes to `main`.
3. Create and push a matching version tag. For version 0.1.1:

```bash
git switch main
git pull --ff-only
git tag -a v0.1.1 -m "Shield Launcher v0.1.1"
git push origin v0.1.1
```

The **Android Release** workflow checks that the tag matches `versionName`, builds a signed release APK, calculates its SHA-256 checksum and publishes both files on the GitHub Releases page.

**Note for existing test installations:** If the app was previously installed from a locally built debug APK, the first APK signed with the new release key will not install as an in-place update. Uninstall the debug build once, install the signed release APK, and open the launcher once. After that, subsequent releases signed with the same keystore install as normal updates.

## Project details

- Application ID: `com.marthinek.shieldlauncher`
- Current version: `0.1.1`
- Minimum Android version: Android 8.0 (API 26)
- Target SDK: 35
- Language: Kotlin
