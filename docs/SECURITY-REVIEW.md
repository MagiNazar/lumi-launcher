# Lumi Launcher 1.0.0 RC1 security review

**28 December 2026** · [Signed prerelease](https://github.com/MagiNazar/tishari-launcher/releases/tag/v1.0.0-rc.1) · [Reviewed source](https://github.com/MagiNazar/tishari-launcher/tree/v1.0.0-rc.1)

The signed RC1 APK passed the project’s packaging and signature checks. We also checked the download against the release record and reran the gesture, menu, sprite and animation tests.

## What RC1 can access

Lumi uses three Android permissions to display the floating wolf and keep her foreground service running. RC1 requests no internet permission. Double tapping Lumi opens the official ChatGPT app. If it’s missing, Lumi can open OpenAI’s ChatGPT listing on Google Play.

The [manifest](https://github.com/MagiNazar/tishari-launcher/blob/v1.0.0-rc.1/app/src/main/AndroidManifest.xml) exposes the launcher activity and keeps the overlay service private. Android app backup and cleartext traffic are disabled. See [permissions and local storage](https://github.com/MagiNazar/tishari-launcher/blob/v1.0.0-rc.1/PRIVACY.md) for details.

The wolf can still respond to touches while faded. A tap outside the menu can also reach the app underneath. Choose **Hide Lumi** from the menu or notification when you want the screen clear.

## Scan results

AVG for Android displayed an initial suspicious app alert during testing. Upon expanding the alert, AVG’s own App Insights reported “No issues found” and “You’re unlikely to be at risk.” This behavior was consistently observed across every tested build, including RC1.

The signed RC1 APK also received zero detections from 66 [VirusTotal](https://www.virustotal.com/gui/file/01ba36e913d144aeb88782e3f4f9aa9c2c1269d1797a69c2e97bf86da193c1bb) engines, including AVG, Avast and Avast Mobile. A suspected false positive has been submitted to AVG for clarification.

[Review status and scanner details](../SECURITY.md#current-status)

## Verify your download

| Item | RC1 |
| --- | --- |
| File | `Lumi-1.0.0.apk` |
| Package | `io.github.maginazar.lumi` |
| Version | `1.0.0` · code 19 |
| Android | Minimum API 26 · target API 35 |
| APK SHA-256 | `01ba36e913d144aeb88782e3f4f9aa9c2c1269d1797a69c2e97bf86da193c1bb` |
| Signing certificate SHA-256 | `02:6E:EF:C7:47:66:7D:5E:52:26:75:9D:E2:93:9C:90:AD:15:A4:74:8B:00:DE:5F:C9:F0:CD:CB:8D:2C:C5:70` |

To check the file in PowerShell, open the download folder and run `Get-FileHash .\Lumi-1.0.0.apk -Algorithm SHA256`. Compare the result with the **APK SHA-256** row. The certificate fingerprint identifies the signing key and stays the same across releases signed with that key.

## What we checked

- **Signing and packaging.** The [release verifier](https://github.com/MagiNazar/tishari-launcher/blob/v1.0.0-rc.1/Verify-Lumi.ps1) checked alignment, the Android signature, a single signer matching the recorded production fingerprint, package identity, permissions and component visibility.
- **Contents.** The archive passed its integrity check. It contains one DEX file and no native libraries. All six bundled assets matched the local release source, including the license, howl and four sprite sheets.
- **Behavior.** The automated tests covered gesture recognition, menu bounds, sprite coverage and animation timing, including 3,600 simulated breathing cycles. [Device testing](TESTING.md) is ongoing.

## Scope and history

This project review covers the signed RC1 APK. The [Preview 11 review](https://github.com/MagiNazar/tishari-launcher/blob/33639d297d481ffbf6e3f8625d12ae8d918eed48/docs/SECURITY-REVIEW.md) records a separate byte-for-byte payload comparison for that test build. We haven’t repeated that comparison for RC1.

[Launcher 1.1 development](https://github.com/MagiNazar/tishari-launcher/blob/feature/shared-updates/UPDATES.md) adds optional network checks and update downloads. Those features and their additional permissions need a separate review before release.
