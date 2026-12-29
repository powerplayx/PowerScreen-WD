# PowerScreen WD agent guide

PowerScreen WD turns an Android 14+ device into a Windows Miracast second screen (Windows uses inbox Win+K). The app owns discovery, RTSP negotiation, decode, rendering, and UIBC input. It relies on a privileged helper for Wi-Fi Display advertising; see `README.md` and `docs/design.md`.

The codebase is a rebranded, rebuilt fork of the MIT-licensed Mirax project by Trinitrix. Keep the original copyright notice in `LICENSE` and provenance in `NOTICE`. Internal class and log names beginning with `Mirax` are intentionally retained to keep upstream diffs small; user-facing strings, package names, and identifiers must use PowerScreen WD.

## Where things are

- `app/src/main/java/com/powerscreen/wd/` — app code. Main packages: `session/` (session facade, settings, history), `wfd/` (owner/P2P, decoder, RTSP/RTP, UIBC, audio), `wfd/rtsp/`, `ui/home/` (home + settings), `ui/projection/` (picture, viewport, input, controls), `ui/standby/`, `data/`, `host/`, `gesture/`, `shell/`, `tile/`, `widget/`, `wifi/`, `wm/`.
- `wfd-helper/` — standalone privileged WFD beacon/helper module shared by the Shizuku, root, and manual-ADB paths.
- `docs/` — upstream glossary, ADRs, design, protocol specs, and research. Some historical notes still use the Mirax product name.
- Views/ViewBinding + plain Android/Kotlin/Java. Java 17, minSdk/targetSdk 34, compileSdk 36. There is no Compose, Timber, ViewModel, `domain/`, or `di/` layer; do not add those patterns just to match generic boilerplate.

## Build and checks

Use JDK 17 and Android SDK Platform 36 with Build-Tools 36.0.0. From PowerShell 7 in the repository root:

- JVM unit tests: `.\gradlew.bat :app:testDebugUnitTest --no-daemon --console=plain --stacktrace` (focused: add `--tests com.powerscreen.wd.ClassName[.method]`).
- Lint/static analysis: `.\gradlew.bat :app:lintDebug :wfd-helper:lintDebug :app:detekt --no-daemon --console=plain --stacktrace`. Add `:app:detektDebug` for type-resolved Kotlin rules.
- Debug APK: `.\gradlew.bat :app:assembleDebug --no-daemon --console=plain --stacktrace`.
- Release APK: `.\gradlew.bat :app:assembleRelease --no-daemon --console=plain --stacktrace`.
- Version metadata comes from `build-number.txt` (currently `100`): `versionName = 0.4 + build/100` (1.40 at build 100), `versionCode = 40 + build` (140 at build 100). Override one build with `-PbuildNumber=N`; increment the file only after a successful release.
- Run one Gradle invocation at a time; never parallelize Gradle or leave a daemon running. Add `--stacktrace` on compile failures and check exit status.
- A focused test is the default loop; run the broad suite once at the end of a settled pass. Reuse still-valid evidence.

## Device work

- Before any adb/UiAutomator/device test, inspect the test sources under `app/src/androidTest/` and `tools/windows-e2e/`. They were written for Mirax and may assume its original package name in logs or evidence scripts; the manifest package is now `com.powerscreen.wd`.
- Clean install on a disposable test device: `adb uninstall com.powerscreen.wd` then `adb install -r app/build/outputs/apk/debug/app-debug.apk`.
- Privilege paths, in order: authorized Shizuku → root-started helper → manual ADB helper. A missing or unauthorized Shizuku service is not, by itself, evidence that the app is broken; use the supported helper path when the test does not specifically require Shizuku.
- The manual ADB helper is a long-lived foreground server. Start it in the background with output redirected to a file, keep the handle, and stop it before reinstalling the APK.
- Release builds ask for Shizuku authorization once after app initialization when no privilege path resolves. Debug builds never open the Shizuku permission dialog from app UI; use the manual ADB helper or the debug command interface.
- Device/hardware behavior (Wi-Fi Direct firmware, Wi-Fi Display advertising, MediaCodec, UIBC) cannot be validated on the build host. Report it as not run unless a real device was used.

## Code and documentation conventions

- Match surrounding code and keep comments/docstrings in English.
- Logging uses `android.util.Log`; no Timber dependency. Prefer Kotlin with coroutines/Flow where already used, read-only collections, and sealed state models.
- Avoid `!!`, raw `Any`, and silent exception swallowing. Treat expected domain errors as data (`Result`) and preserve causes when throwing.
- Settings are persisted through `SharedPreferences`/DataStore; avoid adding direct preference writes outside the existing settings/session path.
- Keep user-visible branding as **PowerScreen WD**. `Mirax` names in internal APIs, log tags, preferences, and debug commands are retained for upstream compatibility.
- Do not overwrite the upstream MIT notice. New third-party code must have a compatible license and clear attribution.

## Upstream

Upstream project: <https://github.com/Morishima-Yoru/Mirax>. Public fork and release channel: <https://github.com/powerplayx/PowerScreen-WD>. Do not open upstream issues on the user's behalf without explicit permission.
