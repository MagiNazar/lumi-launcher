# First Bonds development notes

This directory is separate from the Launcher build. Building the Android project on this branch still produces Launcher. The prototype runs as plain Java and has no timers, network calls or Android dependencies.

## Run the checks

From the repository root with a JDK installed, run

```sh
mkdir -p build/bond
javac -d build/bond companion/src/io/github/maginazar/companion/*.java companion/tests/*.java
java -cp build/bond BondTest
java -cp build/bond WelcomeTest
```

## Welcome and care events

Create one `Reactions` instance around the active `Bond`. Use `eligibleUnlock(now, locked, reduced)` only when an awake, visible Lumi can greet the user. Pass deliberate actions to `care(action, now, locked, reduced)` once. Both calls update the model. Use `advance` alone for background refreshes.

After a week of active time away, the first eligible unlock or care action records one reunion. An unlock leaves hunger, affection credit and absence timing alone. Further unlocks stay quiet until deliberate contact starts a new absence. Home takes priority over movement. Feeding still refills the bowl when the reunion cue takes priority. Vacation pauses care. Reduced motion takes priority over position lock.

The host must map cues to visuals, keep runs inside the screen, return to the starting spot and stop on touch. Show a static response for reduced motion. These controls do not schedule background work.

Snapshots now use LumiBond/2 to remember the welcome across restarts. The reader accepts LumiBond/1. Older builds cannot read v2. Keep an original copy before migration.

## Integration plan

1. Give Companion its own app identity before device testing. Show the tutorial, heart row, fullness, vacation switch and journal in My Lumi. Keep everyday Launcher controls available.
2. Load one Bond instance and serialize changes on a single owner thread. Supply UTC epoch milliseconds. Connect the events above and save after changes, including an unlock welcome.
3. Save the versioned snapshot atomically in private app storage after changes. Handle damaged or unknown saves without overwriting them. The prototype supports byte round trips only. It has no disk adapter or sync transport yet.
4. Reuse Preview 14’s wave for paw requests, stretch for play bows, smile and nuzzle for affection and directional running for zoomies. Interrupt movement immediately on touch. Honor reduced motion, position lock and screen boundaries.
5. Test a basic den and compare idle battery use against Launcher on the same phone. Evaluate moods, energy and time of day on existing events. Avoid periodic polling.
6. Before cross-device tests, define a portable identity, event IDs and conflict rules so replaying a meal or milestone cannot duplicate it. Keep device settings local.

## Tuning under test

Petting, playing or feeding can earn one quarter heart per six hours, or two during recovery up to the previous high. Going home counts as contact without adding credit. Vacation freezes the clocks and suppresses care actions until resumed. These are provisional choices. Test with short and long play sessions before settling the pacing.
