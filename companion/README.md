# First Bonds development notes

This directory is separate from the Launcher build. Building the Android project on this branch still produces Launcher. The prototype runs as plain Java and has no timers, network calls or Android dependencies.

## Run the checks

From the repository root with a JDK installed, run

```sh
mkdir -p build/bond
javac -d build/bond companion/src/io/github/maginazar/companion/Bond.java companion/tests/BondTest.java
java -cp build/bond BondTest
```

## Integration plan

1. Give Companion its own app identity before device testing. Show the tutorial, heart row, fullness, vacation switch and journal in My Lumi. Keep everyday Launcher controls available.
2. Load one Bond instance and serialize changes on a single owner thread. Supply UTC epoch milliseconds. Call advance for passive refreshes and interact for deliberate actions. Choose a separate welcome trigger for an eligible unlock so a background refresh never consumes a reunion.
3. Save the versioned snapshot atomically in private app storage after changes. Handle damaged or unknown saves without overwriting them. The prototype supports byte round trips only. It has no disk adapter or sync transport yet.
4. Reuse Preview 14’s wave for paw requests, stretch for play bows, smile and nuzzle for affection and directional running for zoomies. Interrupt movement immediately on touch. Honor reduced motion, position lock and screen boundaries.
5. Test a basic den and compare idle battery use against Launcher on the same phone. Evaluate moods, energy and time of day on existing events. Avoid periodic polling.
6. Before cross-device tests, define a portable identity, event IDs and conflict rules so replaying a meal or milestone cannot duplicate it. Keep device settings local.

## Tuning under test

Petting, playing or feeding can earn one quarter heart per six hours, or two during recovery up to the previous high. Going home counts as contact without adding credit. Vacation freezes the clocks and suppresses care actions until resumed. These are provisional choices. Test with short and long play sessions before settling the pacing.
