PowerScreen WD 1.40 (build 100, versionCode 140, package com.powerscreen.wd)

PowerScreen-WD-1.40.apk
  Release build for normal sideloading. Use Shizuku or root. It asks for
  Shizuku access once when no privilege path is available.

PowerScreen-WD-1.40-debug.apk
  Debug build for development and for the manual ADB helper path. Debug
  builds do not show the Shizuku permission request dialog; use Shizuku's
  ADB command/debug flow or tools/adb-helper/powerscreen-adb-helper.ps1.

Both APKs are signed with the local Android debug certificate and are meant
for sideloading/testing, not Play Store submission. Install with:

  adb install -r dist\PowerScreen-WD-1.40.apk

Verify checksums from the repository root:

  Get-FileHash dist\PowerScreen-WD-1.40.apk -Algorithm SHA256
  Get-Content dist\SHA256SUMS.txt

Device requirements: Android 14+ (API 34), Wi-Fi/Wi-Fi Direct, and a Windows
PC with a Miracast-capable Wi-Fi adapter. A real Windows 11 -> Android 15
projection was verified on an HONOR Pad X7; see
docs/device-tests/2026-12-29-honor-pad-x7/README.md for setup, evidence, and
remaining device-specific caveats.
