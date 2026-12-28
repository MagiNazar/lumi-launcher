> Launcher 1.1.0 and My Lumi Preview 3 are in development. See [optional updates](UPDATES.md) for the new permissions and manual first upgrade. Both builds need Android testing.

# Lumi Launcher <img src="docs/zoomies-hd.gif" width="155" align="middle" alt="Lumi gets the zoomies">

**[Lumi by MagiNazar](editions/README.md)** · [Android](editions/android.md) · [ChatGPT](editions/chatgpt.md) · [Windows](editions/windows.md) · [Linux](editions/linux.md) · [Apple](editions/apple.md)

<img src="docs/howl.png" width="144" alt="Lumi the silver wolf pup lifting her nose for a silent howl">

A small floating shortcut for Android 8 and newer. Double tap Lumi to open the official [ChatGPT app](https://play.google.com/store/apps/details?id=com.openai.chatgpt). Drag her to a convenient spot and hold her for 650 ms to open her menu.

**[1.0.0 RC1 · Prerelease](https://github.com/MagiNazar/lumi-launcher/releases/tag/v1.0.0-rc.1)** · Java · Android SDK 35 · [Source available · No sales](LICENSE)

[Privacy and permissions](PRIVACY.md) · [Security and reporting](SECURITY.md) · [Pre-release review](docs/SECURITY-REVIEW.md)

**[Adopt Lumi in ChatGPT ↗](https://chatgpt.com/s/sharepet_6b32017926788191b72457cbf9eb1ea7)** · [How the custom pet works](editions/chatgpt.md)

## Get Lumi

[Download the current source](https://github.com/MagiNazar/lumi-launcher/archive/refs/heads/feature/shared-updates.zip) · [What changed](CHANGELOG.md) · [Build instructions](#build-and-test)

[Lumi Launcher 1.0.0 RC1](https://github.com/MagiNazar/lumi-launcher/releases/tag/v1.0.0-rc.1) is available for testing. It uses the production signing key. The default source build still produces Preview 16. The [roadmap](ROADMAP.md#android-launcher) tracks the remaining steps for 1.0. The APK under [v0.1.2](https://github.com/MagiNazar/lumi-launcher/releases/tag/v0.1.2) is a deprecated historical prototype. Local test builds use the separate Lumi Preview app identity.

**Testing Lumi?** AVG for Android flagged the signed 1.0.0 candidate on a phone. A review request has been submitted. If you see an alert, stop testing, keep protection enabled and [record the warning](SECURITY.md#report-a-scanner-alert). See the [scan results](SECURITY.md#current-status).

**Samsung Galaxy devices.** [Auto Blocker](https://www.samsung.com/us/support/answer/ANS10003636/) can block APK installation and updates from outside authorized stores. This source restriction is separate from an antivirus alert. Keep device protections enabled.

### Building Preview 16 locally

1. Build the preview from source below. Install only builds you trust.
2. Open **Lumi Preview**. Tap the large wolf on the setup screen to preview her expressions.
3. Choose **Open overlay settings**. Select Lumi Preview in Android's list if prompted and allow **Display over other apps**.
4. Return and choose **Show Lumi**. Switch to your home screen. Double tap the floating pup to open ChatGPT. If ChatGPT is missing, Lumi tries to open its Google Play listing.
5. Hold Lumi and select **Hide Lumi**, or use **Hide Lumi** in the launcher to stop the service. You can revoke overlay access at any time in Android Settings.

The app stores the last position on your phone. It starts only on request. Android may hide overlays on sensitive screens or stop the service. Some devices restrict opening other apps from overlays. Use **Open ChatGPT** in the setup screen as a fallback.

## Playing with Lumi

Hold Lumi for **Open ChatGPT**, **Interact**, **Sleep**, **Lock position**, **Settings** and **Hide Lumi**. Tap outside to dismiss the menu. Outside touches can also reach the app underneath. Turn off **Hold to open menu** to hide her directly on a long press.

Choose **Interact** for Pet, Wave, Howl, Jump or Spin. Only **Howl** plays the original Lumi-Awooo.mp3. It uses media volume and can be muted in settings. Position lock keeps Lumi in place while you pet her. During a 15-minute nap, a stroke gives her a sleepy nuzzle. Tap to wake her with a stretch and yawn. Disable idle expressions separately or use Reduce motion.

See the [roadmap](ROADMAP.md) for the Windows, Linux, macOS and mobile plans.

Tap for a reaction. To pet Lumi, stroke side to side or up and down. You can keep stroking without lifting your finger. Lift it for a clearer view of her smile. For a spin, trace a steady circle in either direction, ending near your starting point. Spin sensitivity defaults to Precise. Choose Balanced or Easy for smaller loops.

Drag Lumi to move her. She runs in eight directions, including all four diagonals. You can swap single and double taps, change movement and fading, or switch on dark mode.

Lumi requests the ChatGPT home screen by default. If the installed app cannot handle the link, Lumi tries a normal launch. Turn off the home screen option to use normal launch every time.

## Battery use

We want Lumi to keep her little blinks, glances and gentle breathing while using as little battery as possible. We focus on the quiet moments when she spends the most time on screen. You can turn off idle expressions in settings or choose **Hide Lumi** to stop the overlay service.

In a development test across 3,600 simulated breathing cycles, Preview 14 scheduled 37% fewer animation updates than Preview 13 at normal opacity and 55% fewer below half opacity. These figures describe how often Lumi updates while breathing. We still need to measure power use on phones before we can report battery savings.

## What stays private

Lumi draws a small, movable window over other apps. Its rectangular touch area includes some transparent space. Move or hide it if it covers a button. A user-started foreground service keeps it visible and supplies a low-importance notification with a Hide action where notifications are enabled. The app checks for the ChatGPT package by name.

Optional [update checks](UPDATES.md) use GitHub. No accounts, API keys, notification reading, accessibility service, microphone, screen capture, analytics or boot receiver. Lumi cannot see chat activity or automatically change another app's alerts. The animation preview is local. The floating pup idles, waves and runs during dragging.

## Build and test

Open the folder in Android Studio with JDK 17, SDK 35 and Gradle 8.11.1. Use the app run configuration or run `gradle :app:assembleDebug` with Gradle installed. The standalone build below works without Gradle.

On Windows with PowerShell 7, a JDK (tested with 25), Android SDK Platform 35 and Build Tools 35.0.0, set ANDROID_HOME to the SDK directory. From the repository root run

```powershell
./build.ps1
javac -d build/test app/src/main/java/io/github/maginazar/lumi/Motion.java tests/Check.java
java -ea -cp build/test io.github.maginazar.lumi.Check build/Lumi.apk
```

The script creates a local test key in the ignored build folder and verifies the signed APK. Never use this test key for production. Different signing keys require uninstalling the previous test build first, which clears saved position. For the Gradle build, pass the path to its debug APK to Check.

For production packaging and signer verification, follow the [release checklist](docs/RELEASE.md).

## Help test

Please try [the device checklist](docs/TESTING.md) when testing a local build. Report your Android version, phone model and the smallest set of steps that reproduces an issue. Keep personal chats and notifications out of screenshots.

## Development and AI assistance

**MagiNazar** created Lumi Launcher, chose Lumi’s appearance and guided how the floating companion should work.

**OpenAI Codex (ChatGPT)** helped design and implement the Android app, integrate Lumi’s animations, write and run build and package tests, document the project and prepare GitHub releases.

Lumi’s portrait and animation frames were made with OpenAI image generation. The optional wolf-pup howl was generated with OpenAI Sound.

## License

This project uses the [Lumi Launcher No-Sale License 1.0](LICENSE) for the code, documentation and included assets to the extent rights are held.

- Use Lumi at home or at work, including in a commercial business.
- Modify and share Lumi for free. Include the license and copyright notices and identify your changes.
- You may not charge for Lumi, a modified version or the covered artwork, including through a paid download, bundle, subscription or feature unlock.

The [0.1.2 APK and optional wolf-pup sound](https://github.com/MagiNazar/lumi-launcher/releases/tag/v0.1.2) are distributed under the same no-sale terms. Tap **License** in the app to read them offline. You can use the MP3 without installing the app.

This independent project is unaffiliated with OpenAI. ChatGPT is a trademark of OpenAI. Lumi uses Android intents and has no connection to private ChatGPT services.

## Related projects

[Ephemera](https://github.com/MagiNazar/ephemera) is a Windows client for temporary Codex conversations. Work through an idea without adding the exchange to your saved chat history. (It even comes with a [burning quill cursor](https://github.com/MagiNazar/ephemera#optional-windows-cursors) for Windows!)
