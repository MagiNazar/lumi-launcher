# My Tishari

The current build is **My Lumi Preview 3 · First Bonds**. It still uses the original name and awaits device testing.

My Lumi is a standalone Android experiment in this branch. Its package is `io.github.maginazar.companion`. The root project still builds Launcher. Care stays local. The [optional updater](../UPDATES.md) adds network, scheduling, notification and installer permissions.

## Planned progression

Preview 3 uses five affection hearts. The [leveling plan](../ROADMAP.md#companion-levels-and-affection) adds separate XP for learning tricks in a future build. For this preview, focus on the first heart, gesture recognition and saved progress.

## Build the Android preview

From the repository root in PowerShell 7 with a JDK, Android SDK Platform 35, Build Tools 35.0.0 and ANDROID_HOME configured, run

```powershell
./companion/build-preview.ps1
```

The script creates a local test key under companion/build, verifies the APK signature, alignment, package name and permission list, and prints its path. Preserve that debug key for local upgrades. Never distribute a debug build as a production release. Windows packaging and UI checks are pending.

## First phone checks

1. Verify the package and scan the file before testing. Keep protections enabled. Stop if a scanner flags it.
2. Try Pet and Play, close the app, then reopen it. Check that two steps are complete. Feed Lumi and tap Home. The first heart should appear with a dated journal entry.
3. Enable vacation mode, rotate the phone and reopen the app. Check that care stays disabled. Resume care and check the text feedback.
4. Check large fonts, screen insets and scrolling. Progress and journal data live in private app storage. Uninstalling clears them.

5. Start a stroke on the pup and reverse direction. Draw a circle in each direction. The first should count as Pet and the circles as Play. A continuous stroke counts once. Drag in eight directions inside the portrait. Scroll outside the wolf.
6. Tap for a mood reaction, double tap to open the official ChatGPT app, or hold for 650 ms for activities. Check the menu button with TalkBack. Test a nap, sleepy pet, wake, interrupted howl and rotation. Check Reduce motion, position lock, idle expressions, sound and each spin sensitivity.

The activity shares Launcher’s Wolf and Motion classes. A tap can trigger a jump, ear twitch, glance at the bowl, wave, nuzzle or short run. Taps and passive animations grant no care credit. Deliberate petting and play follow the existing pacing rules. The portrait responds once per action. Pet shows a smile, paw or nuzzle as the bond grows. Play uses a jump or stretch. Feed looks down and smiles. Home shows a brief doze and counts toward the tutorial. The den is still planned. Disabling system animations selects a still response. A simple mood label reflects vacation, hunger and introduction status. The screen refreshes on resume and interaction. It does not run an overlay, listen for unlocks or animate the den yet.

## Run the checks

From the repository root with a JDK installed, run

```sh
mkdir -p build/bond
javac -d build/bond app/src/main/java/io/github/maginazar/lumi/Motion.java companion/src/io/github/maginazar/lumi/TouchPath.java companion/src/io/github/maginazar/companion/*.java companion/tests/*.java
java -cp build/bond BondTest
java -cp build/bond WelcomeTest
java -cp build/bond StoreTest
java -cp build/bond PortraitTest
java -cp build/bond io.github.maginazar.lumi.TouchPathTest
```

## Welcome and care events

Create one `Reactions` instance around the active `Bond`. Use `eligibleUnlock(now, locked, reduced)` only when an awake, visible Lumi can greet the user. Pass deliberate actions to `care(action, now, locked, reduced)` once. Both calls update the model. Use `advance` alone for background refreshes.

After a week of active time away, the first eligible unlock or care action records one reunion. An unlock leaves hunger, affection credit and absence timing alone. Further unlocks stay quiet until deliberate contact starts a new absence. Home takes priority over movement. Feeding still refills the bowl when the reunion cue takes priority. Vacation pauses care. Reduced motion takes priority over position lock.

A future overlay should keep runs inside the screen, return to the starting spot and stop on touch. Show a static response for reduced motion. These controls do not schedule background work.

Snapshots now use LumiBond/2 to remember the welcome across restarts. The reader accepts LumiBond/1. Older builds cannot read v2. Keep an original copy before migration.

## Integration plan

1. Test the Android activity, journal, vacation switch and private file replacement on a device.
2. Keep mutations on one owner thread. If save latency warrants it, serialize disk operations on a worker.
3. Use eligibleUnlock only when a visible companion can greet the user. The activity uses deliberate actions for now.
4. Check that rapid taps replace the current clip, switching apps stops playback and the portrait rests after each reaction. Confirm the static response with system animations disabled.
5. Test a basic den and compare idle battery use against Launcher on the same phone. Evaluate moods, energy and time of day on existing events. Avoid periodic polling.
6. Before cross-device tests, define a portable identity, event IDs and conflict rules so replaying a meal or milestone cannot duplicate it. Keep device settings local.

## Tuning under test

Petting, playing or feeding can earn one quarter heart per six hours, or two during recovery up to the previous high. Going home counts as contact without adding credit. Vacation freezes the clocks and suppresses care actions until resumed. These are provisional choices. Test with short and long play sessions before settling the pacing.
