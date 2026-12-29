# PowerScreen WD 1.40

**Build 100 · versionCode 140 · package `com.powerscreen.wd`**

PowerScreen WD turns an Android 14+ tablet or phone into a Miracast receiver for Windows Wireless Display. On Windows, press **Win + K**, choose the Android device, and extend or mirror the desktop. No Windows driver, dongle, or companion program is required.

## Highlights

- Full Miracast / Wi-Fi Display primary-sink receiver in Kotlin: Wi-Fi Direct discovery, WFD advertising, RTSP M1–M7 negotiation, RTP/H.264 + LPCM playback, and UIBC HIDC touch reports.
- Three privilege paths for WFD advertising: **Shizuku** (recommended for release builds), **root**, or a manual ADB helper for debug builds. A stock unprivileged APK cannot call `WifiP2pManager.setWfdInfo()` because of Android's signature-level `CONFIGURE_WIFI_DISPLAY` permission.
- Full-screen projection with picture scaling, orientation lock, debug overlay, touch-input toggle, draggable edge control handle, and clean **End connection** flow.
- Companion controls: standby home, Quick Settings tile, and home-screen widget.
- New PowerScreen WD identity: package `com.powerscreen.wd`, app name, teal palette, and display-and-wireless launcher icon.

## Hardware verification

On **2026-12-29**, build 100 completed a real projection from a Windows 11 PC (`LEGION-GO-W11`, build `10.00.26100.10248`) to an **HONOR Pad X7** (`JMS-L09`, Android 15) over Miracast:

- Stream negotiated at **1340×800 @ 60 Hz**; live desktop frames advanced at roughly 24–35 fps in captured statistics.
- Windows reported its Wi-Fi Direct virtual adapter connected at 74 Mbps.
- Manual ADB helper ran as shell UID 2000; `setWfdInfo` and `startListening` succeeded.
- Control panel, UIBC touch-report transmission, and clean disconnect were exercised.
- The release APK was installed on the tablet and shown to accept the helper and advertise successfully.

See [`docs/device-tests/2026-12-29-honor-pad-x7/README.md`](device-tests/2026-12-29-honor-pad-x7/README.md) for screenshots, logs, and unresolved observations.

## Requirements and limitations

- **Android 14 (API 34) or newer** with Wi-Fi / Wi-Fi Direct.
- **Shizuku or root** for the release APK. The debug APK can use the manual ADB helper.
- Windows 10/11 PC with a Miracast-capable Wi-Fi adapter and driver.
- Supported media: H.264 video and LPCM audio over unicast RTP; optional UIBC HIDC touch/pen input. HDCP, DRM-protected video, HEVC, AAC, and Miracast over Infrastructure are not implemented.
- Device compatibility varies by Wi-Fi firmware and OEM policy. A Xiaomi Pad 5 on unrooted Android 13 is not supported by this build.
- Possible UIBC pointer-coordinate mismatch under Windows DPI scaling was observed once and needs a dedicated accuracy test.
- Builds are signed with the local Android debug certificate for sideloading/testing, not Play Store submission.

## Install

```powershell
adb install -r PowerScreen-WD-1.40.apk
```

Then start Shizuku (or grant root), open PowerScreen WD, allow the helper, tap **Broadcast this display**, and on Windows use **Win + K** to select the device.

## Assets and checksums

| Asset | SHA-256 |
|---|---|
| `PowerScreen-WD-1.40.apk` | `6b4758e4658e5424199d4bfef9a52097baab593344b973dc8da095f203a6ea4a` |
| `PowerScreen-WD-1.40-debug.apk` | `afb224d267d1054b411d9e33f285a0bb7b3a5e77ed78966dcac08a12fb63e600` |

Both APKs report `versionName=1.40`, `versionCode=140` and pass APK signature verification. The JVM unit suite passed 1,889 tests (3 skipped).

## Version scheme

```text
versionName = 0.4 + build / 100     (build 100 = 1.40)
versionCode = 40 + build            (build 100 = 140)
```

`build-number.txt` holds the current build number, 100. Increment it for each new release.

## Upstream and license

PowerScreen WD is derived from the MIT-licensed [Mirax](https://github.com/Morishima-Yoru/Mirax) project by Trinitrix. The upstream copyright and permission notice are preserved in [`LICENSE`](../LICENSE); modifications are recorded in [`NOTICE`](../NOTICE).
