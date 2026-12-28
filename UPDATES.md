# Testing optional updates

This development branch combines Launcher and My Lumi. The published Launcher RC1 has no updater, so the first upgrade is manual. Do not publish test keys or debug builds.

Open **Updates** in either app. No network job runs until you turn on daily checks. **Check now** makes a one-time GitHub request. The changelog opens GitHub in your browser. Notifications default on with daily checks, subject to Android permission. Android controls the schedule. Reminder delivery waits for the next scheduled check after 24 hours. A skipped version can be restored from this screen.

APK downloads default to manual and Wi-Fi only. Automatic downloads run during scheduled checks. Android handles installation after explicit user action. App settings, release metadata and reminder choices stay in private preferences. A verified APK stays in the private cache until replaced or cleared. No journal entries, gesture data or analytics are sent. GitHub and its asset host see request metadata including the IP address.

## Release format

The newest 50 public GitHub releases are checked. Use a unique, increasing Android version code per app and the GitHub prerelease flag for test releases. Attach the signed APK with the exact version name and code from the manifest. Example future asset names are Lumi-1.0.2-vc21.apk and MyLumi-0.1.0-vc3.apk. Launcher preview has a separate LumiPreview prefix. Older assets without codes or GitHub SHA-256 digests are ignored. The maximum size is 64 MiB.

The app checks the length, SHA-256, package, version name, higher version code and exact installed signer before caching and again before installer handoff. Launcher production also pins the RC1 certificate. Key rotation requires a separate migration. The local My Lumi test key is unique to the build directory. Public updates cannot replace those local builds unless signed by the same key. Plan a dedicated My Lumi release identity before distribution.

## Before merging

- Build each APK on Windows with SDK 35. Check permission sets, package names and the private provider authority. Keep RC1 unchanged.
- Verify no requests before consent. Check denial of notification permission, offline mode, Wi-Fi loss, reboot, skipped versions, reminders and changing prerelease settings.
- Exercise on a controlled test feed with matching and mismatched signatures, tampered bytes and stale version codes. Confirm that downloads never start an installer automatically and that cancelling leaves the installed app intact.
- Run the existing companion tests and compile Policy.java with tests/UpdatePolicyTest.java, then run io.github.maginazar.updates.UpdatePolicyTest.
