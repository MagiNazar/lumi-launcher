# Changelog

## Unreleased · My Tishari planning

- Added [companion levels and affection](ROADMAP.md#companion-levels-and-affection) to the roadmap and opened [issue #4](https://github.com/MagiNazar/tishari-launcher/issues/4) for the first playable prototype. Preview 3 still uses hearts alone.

## 28 December 2026 · Project rename

- Renamed the GitHub project to **Tishari Launcher**. Tisha is the original silver pup. Ari is planned for a future build.
- The next builds will use **Tishari Launcher** and **My Tishari**. RC1, Launcher Preview 16 and My Lumi Preview 3 retain their original names and files. Device testing of both previews is pending.

## Launcher 1.1.0 · Unreleased

- Added optional daily GitHub checks, notifications, release notes, reminders and version skipping. Downloads can be automatic and Wi-Fi only. Installation still requires approval. See [update permissions and verification](UPDATES.md).
- Target production code 20. The first upgrade from RC1 requires a manual download. Preview 16 uses the separate preview package.

## My Lumi 0.1.0 Preview 3 · Unreleased

- Shared Launcher's gesture detection and wolf animations. Stroke to pet, circle to play, tap for a mood reaction, double tap for ChatGPT or hold for activities.
- Added bounded dragging, occasional zoomies, naps, a sound toggle for howling and gesture preferences. The care buttons remain available. My Lumi uses the same optional updater.

## Preview builds · Unreleased

- Aligned Android Studio and PowerShell on Launcher 1.1.0 Preview 16 (code 19).
- Added [Test-Previews.ps1](Test-Previews.ps1) to run the Java checks, build Launcher Preview 16 and My Lumi Preview 3 with separate local test keys, and collect both APKs in one folder.
- Java tests passed for update selection, gestures, care, save files and animation timing. Both preview APKs passed Windows build and verification checks on 28 December 2026, including test signer, package, permission and alignment checks. Phone testing is pending.
- Fixed a PowerShell argument error during signer verification. The script now hashes each public test certificate directly. Use `./Test-Previews.ps1 -VerifyExisting` to recheck the existing Launcher and most recent My Lumi Preview 3 APK without rebuilding.

## [1.0.0 RC1](https://github.com/MagiNazar/tishari-launcher/releases/tag/v1.0.0-rc.1) · 28 December 2026 · Prerelease

- Published the signed Lumi Launcher 1.0.0 APK (code 19), SHA-256 checksum and license. This candidate includes Preview 15’s eight-direction running and continuous petting.
- Updated the [RC1 security review](docs/SECURITY-REVIEW.md) with the signing fingerprint, VirusTotal results and the App Insights messages shown when expanding AVG’s alert across all tested builds. [Review status](SECURITY.md#current-status)
- Marked v0.1.2 as a deprecated historical prototype and retained its downloads.
- The original 0.1.2 prototype used a test certificate. Back up any settings you need before uninstalling it if Android refuses an in-place update.

## Preview 15

- Added four diagonal runs with front and rear three-quarter views. Small changes in drag angle keep the same pose near a direction boundary.
- Clarified that continuous petting works without lifting your finger.

## Preview 14

- Wave goodbye on Hide and greet on 50% of eligible unlocks. Keep the 30-minute greeting cooldown.
- Space out breathing updates between eye movements, pause pending animations and nap callbacks with the screen off, and reuse screen bounds during drags. Skip unchanged window positions and redundant position saves.

## Preview 13

- Tune the main blink distribution to 80% normal, 11% double, 8% slow and 1% wink.

## Preview 12

- Add gentle ear twitches, more varied blinks, a longer petting response, automatic naps and optional unlock greetings.

## 0.5.0 · Preview 11 and source release

Preview 11 added the eye movements below. The rest of this section summarizes the features carried forward into the Companion Update.

- Add subtle glances and brief blinks between larger idle reactions, timed independently of head movements.
- Slow idle expressions and follow the menu with four gaze directions. Add the original optional howl sound to Interact and refresh the icons.
- Hold to open a themed menu with interactions, position lock, sleep, settings, ChatGPT and Hide. Keep direct hold-to-hide as an option.
- Add idle glances, ear and tail movements, scratches and blinking. Pet a sleeping Lumi for a nuzzle and wake her for a stretch.
- Run in four directions with front and rear views for vertical drags. Spin sensitivity defaults to Precise unless a preference is saved. The settings scrollbar stays visible.
- Tap for a reaction or double tap to launch ChatGPT. Swap these actions in settings.
- Pet Lumi with a short horizontal or vertical return stroke. Draw a steady circle for a spin. Three sensitivity levels adjust the size and precision required.
- Drag in Precise, Playful or Zoomies mode. Reactions stop movement at the displayed position.
- Adjust size, idle fading, haptics, stylus hover and reduced motion. Use dark mode for the settings screen.
- Request the ChatGPT home screen by default, with an option to use the normal app launch.
- Test the separate preview package alongside the stable launcher. Keep signing keys and preview binaries outside the repository.

## 0.2.0 development previews

These entries describe intermediate test builds. Some changes were committed together. The preview numbers refer to the builds testers used.

### Preview 10

- Slowed idle movements, aligned Lumi’s gaze with the hold menu and refreshed the interaction icons. Added the original optional howl sound.

### Preview 9

- Added the hold menu, position lock and interaction controls. Introduced ear and tail motion, scratching, sleepy nuzzles and the wake-up stretch.

### Preview 8

- Added front and rear running views for vertical drags. Made Precise the default spin setting and kept the settings scrollbar visible.

### Preview 7

- Made light petting strokes easier to recognize. Checked the timing and shape of circles to reduce accidental spins from fast flicks and partial loops.

### Preview 6

- Added up-and-down petting alongside horizontal strokes. Refined how Lumi distinguishes strokes from spins.

### Preview 5

- Recognized a single return stroke on finger lift. Added dark mode and a preference to request ChatGPT’s home screen.

### Preview 4

- Adjusted short horizontal strokes and allowed some vertical drift while petting. Updated gesture instructions.

### Preview 3

- Added three spin sensitivity settings and allowed a circle to start partway through a longer drag.

### Preview 2

- Checked how a stroke travels around the center of a loop to distinguish spins from ordinary drags. Kept Lumi in place after reactions.

### Preview 1

- Introduced the separate preview app, swappable tap and double-tap actions, petting, spinning and stylus hover reactions.
- Added Precise, Playful and Zoomies movement options alongside adjustable fading and reduced motion.

## [0.1.2 · Android prototype](https://github.com/MagiNazar/tishari-launcher/releases/tag/v0.1.2)

- Tap the floating wolf to open ChatGPT, drag to reposition her and hold to hide her. Preview expressions from the setup screen.
