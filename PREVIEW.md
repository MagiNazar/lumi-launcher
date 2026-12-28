# Lumi 0.5.0 preview 15

Development preview. Production signing and AVG review are pending. This project uses io.github.maginazar.lumi.preview for local development. The original 0.1.2 release remains separate. Signing does not settle the open AVG detection. Keep device safeguards enabled and stop if any scanner flags the preview.

## Try on a test device

Move Lumi near the bottom of a portrait screen and hold. Check that the menu opens above when space allows and her gaze follows it. Repeat near the top and sides. Test Interact → Howl at low media volume, then turn off its sound and repeat. Watch for small eye shifts and brief blinks during breathing. Check that the eyes settle before a larger reaction. Toggle idle expressions off and back on.

Hold at each corner and test the menu in both themes. Try Interact, Back, locking, unlocking and tapping outside. Turn on Sleep, stroke once and lift. Lumi should nuzzle and stay asleep. Tap once to wake her with a stretch. Check that idle expressions pause during movement. Test the hold-to-hide option and the notification Hide action.

Open Lumi Preview and grant the overlay only if comfortable. Hide any other floating Lumi. Tap for a jump, double tap for ChatGPT, drag to reposition, hold to open the menu. Reverse taps in settings. Stroke continuously side to side or up and down. Check that Lumi reacts before you lift your finger. Lift for a clearer view. Try light strokes starting in each direction. Trace a steady, complete circle for a spinning jump. Test both directions and all three spin settings. Flicks, abrupt corners and partial arcs should not trigger spins. Check that ordinary taps still register.

Switch dark mode on and reopen settings. Open ChatGPT with an existing chat in the background and compare launches with the home preference enabled and disabled. The destination depends on the installed ChatGPT version.

Drag straight up, down and diagonally. Check that Lumi switches direction without flickering. Check the persistent scrollbar in both themes. Try hovering the S Pen directly over Lumi. Dragging and hover only start in her window.

Compare Precise, Playful and Zoomies. Test corners, switching orientation, returning after screen-off and turning off overlay permission. Set fade interval to five seconds for a quick test, then restore 36 seconds. Default opacity steps are 100, 82, 64, 46 and 28 percent. A faded overlay still takes touches. Reduced motion softens gestures. No new permissions. Dedicated spin art, pass-through, adaptive mood and free-flight flicks are outside this preview.

## Production builds

See the [release checklist](docs/RELEASE.md) for unsigned rehearsal, local signing and independent fingerprint verification. The preview package remains separate.

## Preview 14 · quiet interactions

- During ordinary idle choices, blinks account for 40%, each ear for 20% and each head glance for 10%. Scratches use a separate counter. Most ear events move only the tip. Occasional full ear flops remain.
- The primary breathing blink has an 80% normal, 11% double, 8% slow and 1% wink distribution. These are per opportunity. A longer cycle can contain another normal blink.
- Stroke Lumi for a longer closed-eye smile and gentle wag. Sleeping strokes still use the nuzzle.
- With idle motion and automatic naps enabled, leave Lumi untouched on screen for three minutes to see drowsiness. After six minutes she starts a 15-minute nap. Tap to wake. Screen-off pauses the idle routine and screen-on restarts the countdown.
- After 30 seconds or more of screen-off time, an eligible unlock has a 50% chance of a wave. The cooldown is 30 minutes per service session. No sound plays. Sleeping, busy and reduced-motion states suppress greetings.
- Turn off automatic naps or greetings separately in settings. Check Android's Reduce motion setting and Lumi's idle toggle too.

This build has separate tests from the earlier Preview 11 review. The AVG detection remains unresolved.
- Hide from the menu, hold shortcut, notification or settings. Expect one silent 700 ms wave before the overlay closes. The notification shade may cover the wave. Screen-off and reduced motion skip it.
- Quiet breathing updates less often, especially below 50% opacity. Check that brief eye movements remain clear and that dragging still settles smoothly at the screen edges.
