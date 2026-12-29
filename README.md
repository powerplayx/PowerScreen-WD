# PowerScreen WD

PowerScreen WD turns an **Android 14+ device into a wireless second screen for Windows** using standard Miracast / Wi-Fi Display. On Windows, press **Win + K**, choose the Android device, and extend or mirror the desktop. No Windows driver, dongle, or companion program is required.

The Android app owns the receiver: Wi-Fi Direct discovery, WFD advertisement, RTSP negotiation, H.264/LPCM playback, and UIBC touch/stylus input. This repository is the **PowerScreen WD** distribution of the MIT-licensed [Mirax](https://github.com/Morishima-Yoru/Mirax) receiver, rebranded and rebuilt for the PowerScreen project. See [Upstream and license](#upstream-and-license).

GitHub: <https://github.com/powerplayx/PowerScreen-WD> · Latest release: [v1.40](https://github.com/powerplayx/PowerScreen-WD/releases/tag/v1.40)

> **Important:** a stock, unprivileged APK cannot advertise an Android device as a Miracast sink. Android protects `WifiP2pManager.setWfdInfo()` with the signature-level `CONFIGURE_WIFI_DISPLAY` permission. PowerScreen WD therefore needs **Shizuku**, **root**, or (for debug builds) a manual ADB helper. This is a platform restriction, not an app permission the user can grant in Settings.
>
> Receiver compatibility also depends on the device's Wi-Fi firmware and OEM implementation. Windows must have a Wi-Fi adapter/driver that supports Miracast sending.

## Requirements

| Item | Requirement |
|---|---|
| Android device | Android 14 (API 34) or newer, with working Wi-Fi / Wi-Fi Direct |
| Windows PC | Windows 10 or 11 with a Miracast-capable Wi-Fi adapter; **Win + K** opens Cast |
| Privilege path | Shizuku (recommended for release builds), root, or manual ADB helper for debug builds |
| Build host | JDK 17 and Android SDK Platform 36 / Build-Tools 36.0.0 |

Supported media path: H.264 video and LPCM audio over unicast RTP, with optional UIBC HIDC touch and pen input. HDCP, DRM-protected video, HEVC, AAC, and Miracast over Infrastructure are not implemented.

## Install

1. Use the release APK in [`dist/PowerScreen-WD-1.40.apk`](dist/PowerScreen-WD-1.40.apk), or build it yourself as `app/build/outputs/apk/release/app-release.apk`.
2. Install it on the Android device:

   ```powershell
   adb install -r dist\PowerScreen-WD-1.40.apk
   ```

   You can also copy the APK to the device and open it with a file manager. Allow installation from that file manager when Android asks.

## Turn on Windows projection

### Option A — Shizuku (recommended on release builds)

Shizuku gives PowerScreen WD a shell-level helper without granting the app root.

1. Install [Shizuku](https://shizuku.rikka.app/) on the Android device.
2. Start Shizuku using **Wireless debugging** (or ADB from a PC) as described in Shizuku's setup guide.
3. Open **PowerScreen WD**. On first launch, allow Shizuku access when prompted. If the prompt does not appear, tap the broadcast control; when **Broadcast unavailable** appears, choose **Open Shizuku authorization**. The button is only shown when Shizuku is running and the app has not yet been authorized.
4. Tap **Broadcast this display**. The screen should move from *Starting* to *Broadcasting* / *Waiting for Connection*.
5. On Windows, press **Win + K**, select the device name shown in PowerScreen WD, and choose **Extend** (or **Duplicate**).
6. If Windows mirrors instead of extending, press **Win + P** and pick **Extend**.

The first connection may show a Windows permission prompt asking to allow input from the device. Accept it if you want touch/stylus control; the picture works without it.

### Option B — root

If Magisk, KernelSU, or another `su` provider grants UID 0, PowerScreen WD detects it during startup and starts its helper automatically. No extra app is required. Open PowerScreen WD, allow the root prompt, then tap **Broadcast this display** and connect with **Win + K** as above.

### Option C — manual ADB helper (debug builds)

For development or debugging without Shizuku/root, install [`dist/PowerScreen-WD-1.40-debug.apk`](dist/PowerScreen-WD-1.40-debug.apk), then start the embedded helper from a PC with USB debugging enabled:

```powershell
pwsh -File tools/adb-helper/powerscreen-adb-helper.ps1 -Action start -Serial <serial>
pwsh -File tools/adb-helper/powerscreen-adb-helper.ps1 -Action verify -Serial <serial>
pwsh -File tools/adb-helper/powerscreen-adb-helper.ps1 -Action stop -Serial <serial>
```

Stop the helper before reinstalling or replacing the APK.

## Using the receiver

- **Standby home** shows the broadcast name, connection phase, and a one-tap broadcast control. Use **Settings** to change the receiver name, resolution preference, scaling, and theme.
- **Projection** is full-screen. A draggable edge handle (or the configured volume-key gesture) opens the control panel. From there you can stop projection, change picture scaling/orientation, and toggle touch input or the debug overlay.
- **Touch and stylus** require *Touch input* to be enabled in the control panel and input permission to be allowed from Windows Cast. UIBC support varies by source and device.
- **Quick Settings tile** and the **PowerScreen WD** home-screen widget can start or show the receiver state.
- **Optional protection:** "Prevent gesture exit" can stop system back/home gestures from leaving the picture while projecting on supported devices. Leave projection from the control panel instead.

## Compatibility and troubleshooting

| Symptom | What to check |
|---|---|
| Windows never lists the device | Confirm Android 14+, Wi-Fi is on, and the helper was actually granted Shizuku/root. Turn broadcast off and on again after granting access. Some OEM Wi-Fi stacks do not support WFD sink advertising at all. |
| Device is listed but the connection fails | Remove any stale Wi-Fi Direct group in the device's Wi-Fi settings, then retry. Windows and the phone must both have Wi-Fi Direct enabled. |
| No picture after Windows connects | Check that broadcast is on and the app was not force-stopped. Capture logs with `adb logcat` if it still fails. DRM-protected or HDCP-required content is unsupported. |
| Touch does not work | Enable **Touch input** in the projection control panel and allow input in Windows Cast. |
| Helper not detected | Verify Shizuku is running and PowerScreen WD is authorized: `adb shell dumpsys package com.powerscreen.wd` and the Shizuku app's authorized-apps list. |
| "Broadcast unavailable" | Open the permission guide from the dialog, or follow Option A/B above. Try a different privilege path (Shizuku vs root). |

PowerScreen WD is **not** a Google Cast / Chromecast receiver, an AirPlay receiver, or a Windows "projecting to this PC" implementation. Those are different protocols.

Diagnostic logs are under the `Mirax*` log tags retained from upstream (for example `adb logcat -s MiraxWfdBeacon:V MiraxSink:V`). Debug builds additionally expose allowlisted ADB broadcast commands documented in the upstream README.

## Build from source

Requirements: **JDK 17**, **Android SDK Platform 36**, **Android Build-Tools 36.0.0**, and network access for the first Gradle dependency download. Gradle Wrapper 8.13 downloads itself.

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-17'
$env:ANDROID_HOME = 'C:\path\to\android-sdk'
.\gradlew.bat :app:assembleRelease --console=plain
```

Output: `app/build/outputs/apk/release/app-release.apk`. Release builds use the local debug keystore, matching upstream; they are intended for sideloading and testing, not Play Store submission.

Common checks:

```powershell
.\gradlew.bat :app:testDebugUnitTest --console=plain
.\gradlew.bat :app:lintDebug :wfd-helper:lintDebug --console=plain
```

### Version and build number

The release version follows the requested rule:

```text
versionName = 0.4 + build / 100      (build 100 = 1.40, build 101 = 1.41)
versionCode = 40 + build            (build 100 = 140, build 101 = 141)
```

[`build-number.txt`](build-number.txt) stores the current build number (`100`). Override it for a one-off build with `-PbuildNumber=N` or the `BUILD_NUMBER` environment variable:

```powershell
.\gradlew.bat -PbuildNumber=101 :app:assembleRelease
```

Increment `build-number.txt` for each new release. The current release is **PowerScreen WD 1.40** (build 100, versionCode 140), tagged `v1.40`.

## Architecture

```text
Windows PC ── Wi-Fi Direct / WFD ──► PowerScreen WD
                                         │
          ┌──────────────────────────────┼──────────────────────────────┐
          ▼                              ▼                              ▼
 WFD/P2P advertisement          RTSP M1–M7 session             RTP → MPEG-TS → MediaCodec
 (privileged helper)            (RtspSinkSession)              (H.264 picture + LPCM audio)
          │                              │                              │
          └──────────────► SessionHost / MiraxSession ◄─────────────────┘
                                         │
                              UI, control panel, UIBC touch
```

- `app/` — Android application: session state, WFD/P2P, RTSP/RTP/UIBC, media pipeline, UI, widget and tile.
- `wfd-helper/` — privileged Java helper shared by the Shizuku, root, and manual-ADB paths.
- `tools/` — helper scripts and Windows/Android evidence tools retained from upstream.
- `docs/` — upstream design notes, ADRs, and protocol research. Package paths were updated for this fork; product names in historical notes may still say Mirax.

## Upstream and license

PowerScreen WD is derived from **Mirax** by Trinitrix, revision `b4cf113`, used under the MIT License. The original copyright and permission notice are preserved in [LICENSE](LICENSE); provenance is recorded in [NOTICE](NOTICE). The Miracast sink implementation, RTSP state machine, privileged helper, and UI architecture come from that project. PowerScreen WD changes the package identity, branding, app icon, default palette, default receiver identifiers, versioning, and documentation.

The upstream repository and detailed protocol documentation are at <https://github.com/Morishima-Yoru/Mirax>. Upstream issues and CI belong to that project, not to this fork.

## Verification status

The repository's automated JVM tests and Android build are the host-side verification gates.

**Hardware test completed 2026-12-29:** on an HONOR Pad X7 (`JMS-L09`, Android 15) with a Windows 11 PC, the debug build completed a real Windows → Android Miracast session at **1340×800 @ 60 Hz**, including live H.264 playback, UIBC touch-report transmission, control panel, and clean disconnect. The release APK was also installed, accepted the ADB helper, and advertised successfully. See the [device test report](docs/device-tests/2026-12-29-honor-pad-x7/README.md) for screenshots, evidence, and unresolved observations (including a possible UIBC pointer-mapping issue under DPI scaling).

A Xiaomi Pad 5 running unrooted Android 13 is **not supported**: this APK requires Android 14+, and stock Android 13 does not grant the required WFD advertising permission. Device-specific behavior still varies by OEM firmware and Wi-Fi hardware; test on the actual target device before relying on it.
