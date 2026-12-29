# Device test — 2026-12-29 — HONOR Pad X7 → Windows 11 Miracast

## Outcome

**End-to-end projection passed on the HONOR Pad X7 (`JMS-L09`), Android 15.** The tablet installed and launched PowerScreen WD, started the WFD primary-sink beacon, was selected as a Windows wireless display, displayed live Windows desktop frames, and returned cleanly to standby after **End connection**.

> **Version note:** This test was run on build 100, which was `versionName 1.0.0` / `versionCode 100` at test time. The first public GitHub release uses the same build 100 with version metadata changed to `versionName 1.40` / `versionCode 140`; no application behavior code changed.

The requested “mi5” target could not be tested. The only device initially visible to ADB was a Xiaomi Pad 5 (`nabu`, `21051182G`), and it was offline. Local test records identify that tablet as Android 13 and unrooted; PowerScreen WD requires Android 14+ and Shizuku or root. If “mi5” meant a separate Mi 5 phone, it never appeared in ADB.

## Devices

| Role | Device | Details |
|---|---|---|
| Projection sink (tested) | HONOR Pad X7 | Model `JMS-L09`, Android 15 / API 35, build `JMS-L09.AS.G.00.15.62-20261124WEUG`, `arm64-v8a`, `ro.build.type=user`, bootloader green, no `su`, no Shizuku installed |
| Projection source (tested) | Windows 11 PC `LEGION-GO-W11` | Build `10.00.26100.10248`; RZ616 Wi-Fi 6E; `netsh wlan show drivers` reports `Wireless Display Supported: Yes (Graphics Driver: Yes, Wi-Fi Driver: Yes)` |
| Requested target (not tested) | Xiaomi Pad 5 | `192.168.1.140:37183` was offline; port closed and only an MTP/WPD USB interface was present, with no ADB interface |

The HONOR device connected to ADB as `192.168.1.138:37363`.

## Results

| Test | Result | Evidence |
|---|---|---|
| Install APK | **PASS** | Debug APK (build 100, then versionName 1.0.0): `adb install -r` reported `Success`. Release APK later installed with `Success` too. |
| Launch UI | **PASS** | `MainActivity` resumed; standby UI showed **PowerScreen**, v1.0.0, and the device name “Honor Pad X7”. |
| Manual ADB helper | **PASS** | Helper process ran as `shell` UID 2000 from the installed APK; log: `starting uid=2000`, `listening on 127.0.0.1:24638`. App accepted it: `owner=HELPER phase=READY`. |
| WFD sink advertising | **PASS** | Debug and release logs both show `setWfdInfo success` and `startListening success; Primary Sink on port 7236`; name `Honor Pad X7`; modes included `1340x800@60`. |
| Windows discovery + connection | **PASS** | Tablet moved to `phase=CONNECTED picture=true`; Windows logcat peer sent `Server: MSMiracastSource/10.00.26100.10248` from `192.168.137.1`; Windows Wi-Fi Direct Virtual Adapter #4 was `Up / Connected`, link speed 74 Mbps. |
| Live picture | **PASS** | [Screenshot 02](02-windows-desktop-projected.png) shows the Windows 11 desktop on the tablet. Two screenshots taken later had different SHA-256 hashes. Logs show H.264 frames advancing, about 24–35 fps in the captured statistics, at 1340×800@60. |
| Negotiated capabilities | **PASS** | Control panel showed source **LEGION-GO-W11**, resolution **1340×800**, refresh rate **60 Hz** ([screenshot 03](03-projection-control-panel.png)). |
| Control panel | **PASS** | Tapping the right-edge handle opened “Projection active” with End connection, picture scale, orientation lock, and Other settings. |
| End connection | **PASS** | End connection + Confirm returned the tablet to standby. Windows logs at 23:01:45–46 show `Wireless security stopped` and WLAN AutoConfig disconnected the `Microsoft Wi-Fi Direct Virtual Adapter #4` from SSID `DIRECT-gHLEGION-GO-W11WLWM` (profile `WFD_GROUP_OWNER_PROFILE`), reason `disconnected by the user`. |
| Broadcast off | **PASS** | Tapping the standby control changed `advertising=true` to `advertising=false`, `phase=READY`; UI returned to “Broadcast is off”. |
| UIBC touch | **PARTIAL** | The app sent HIDC reports: `writeContacts: 1 contacts`, `wrote 200 bytes (usage=0)`. A tap changed Windows pointer/UI state. Full accuracy, multi-touch, and pen were not validated; see follow-up below. |
| Release APK smoke test | **PASS (limited)** | With Shizuku/root absent, the release APK first showed **UNAVAILABLE**. After starting the ADB helper it showed ready/off, and after the broadcast tap logs showed `setWfdInfo success` and `startListening success`; [screenshot 06](06-release-standby-advertising.png) shows the advertising standby UI. The Windows end-to-end session was not repeated on the release build. |
| Published 1.40 release smoke test | **PASS (limited)** | After publishing v1.40, the release APK was installed as `versionName=1.40`, `versionCode=140`. The ADB helper was accepted as shell UID 2000 (`starting uid=2000`, `Helper state: absent -> running uid=2000`), and the broadcast tap logged `setWfdInfo success` and `startListening success; Primary Sink on port 7236`. The UI showed **v1.40** and **STANDBY** ([screenshot 07](07-release-1.40-advertising.png)). This was an Android-side smoke test; the Windows connection was not repeated. |

## Evidence images

1. [Debug build advertising — standby](01-debug-standby-advertising.png)
2. [Windows 11 desktop projected on the tablet](02-windows-desktop-projected.png)
3. [Projection control panel with source, resolution, and refresh rate](03-projection-control-panel.png)
4. [End-connection confirmation](04-end-connection-confirmation.png)
5. [Standby after the connection ended](05-returned-to-standby.png)
6. [Release build advertising — standby](06-release-standby-advertising.png)
7. [Published 1.40 release advertising — standby](07-release-1.40-advertising.png)

Additional captured files: [release logcat](release-logcat.txt), [selected Windows-session logcat lines](windows-session-excerpt.txt), and [Windows environment/WLAN events](windows-environment.txt).

## Observations and follow-ups

- **Possible UIBC coordinate mismatch (unresolved).** A tap sent at tablet pixel `(188,770)`, visually the Windows Start button, produced UIBC reports, but the Windows pointer/UI response was observed around the Settings profile tile instead. Windows reported this wireless display as a 1072×640 logical primary display for a 1340×800 stream (125% scaling). This might be an input mapping issue under DPI scaling, or an inaccurate single-observation cursor reading; it needs a dedicated UIBC accuracy test. Video and connection setup were unaffected.
- **RTP gap / IDR refresh messages.** Warning-level `RTP gap_ms` messages (roughly 85–377 ms in captured samples) and several `IDR refresh` requests appeared during playback. The picture continued advancing and the app did not crash. Radio-level performance was not tuned or benchmarked.
- **In-app brand mark.** The standby particle mark and the small mark beside “POWERSCREEN” are still derived from the upstream X motif, while the launcher icon uses the new display-and-wireless icon. This is cosmetic only.
- **Release-build Shizuku prompt.** The release build showed UNAVAILABLE when neither Shizuku nor root was available, as expected. Shizuku is not installed on this test tablet, so the GUI Shizuku authorization path itself was not exercised.
- **Transient unrelated Android source.** After the Windows session ended, the tablet briefly received a session from an Android 17 source (`Server: stagefright/1.2 (Linux;Android 17)`), which was already gone by the next status check. It was not initiated by this test and is not counted as a result.

## Follow-up after publishing v1.40

On 2026-12-29 the published release APK (`PowerScreen-WD-1.40.apk`) was installed on the HONOR Pad X7 and verified as `versionName=1.40` / `versionCode=140`. The ADB helper started as shell UID 2000 from the installed APK and was accepted by the app. Enabling broadcast produced `setWfdInfo success` and `startListening success; Primary Sink on port 7236`; the tablet UI showed **v1.40** and **STANDBY — Windows · Press Win + K**. Broadcasting was then turned off, the helper was stopped (no helper processes remained), and the tablet was returned to its launcher.

A second check of the Xiaomi Pad 5 the same day again found it only as an MTP/WPD device: ADB had no interface, the previous network endpoint `192.168.1.140` refused connections on 37183/5555, no `_adb-tls-connect` mDNS service existed for it, and ports 30000–50000 were closed. The requested “mi5” test therefore remains blocked; it is not substituted by the HONOR results above.

## Cleanup state

- Final installed build after the follow-up: **release 1.40** (build 100, versionCode 140) on the HONOR Pad X7.
- Broadcasting turned off; helper process stopped; no helper processes remained.
- Windows Wi-Fi Direct virtual adapters are disconnected.
- Tablet left at its launcher.

## Reproduce the core run

1. Install the matching APK and start the helper from the installed APK as shell UID 2000:

   ```powershell
   adb -s <serial> install -r dist\PowerScreen-WD-1.40-debug.apk
   $apk = (adb -s <serial> shell pm path com.powerscreen.wd) -replace 'package:',''
   adb -s <serial> shell "CLASSPATH=$apk app_process /system/bin com.powerscreen.wd.helper.Helper"
   ```

2. Launch the app, tap **Broadcast this display**, and accept the root/helper availability if prompted.
3. On Windows, use **Win + K** (the Cast flyout) and choose **Honor Pad X7**.
4. When finished, open the tablet's edge control panel and use **End connection**, then turn broadcasting off and stop the helper.
