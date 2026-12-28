# Lumi 0.5.0 preview 11

Development preview. Production signing and AVG review are pending. This project uses io.github.maginazar.lumi.preview for local development. The original 0.1.2 release remains separate. Signing does not settle the open AVG detection. Keep device safeguards enabled and stop if any scanner flags the preview.

## Try on a test device

Move Lumi near the bottom of a portrait screen and hold. Check that the menu opens above when space allows and her gaze follows it. Repeat near the top and sides. Test Interact → Howl at low media volume, then turn off its sound and repeat. Watch for small eye shifts and brief blinks during breathing. Check that the eyes settle before a larger reaction. Toggle idle expressions off and back on.

Hold at each corner and test the menu in both themes. Try Interact, Back, locking, unlocking and tapping outside. Turn on Sleep, stroke once and lift. Lumi should nuzzle and stay asleep. Tap once to wake her with a stretch. Check that idle expressions pause during movement. Test the hold-to-hide option and the notification Hide action.

Open Lumi Preview and grant the overlay only if comfortable. Hide any other floating Lumi. Tap for a jump, double tap for ChatGPT, drag to reposition, hold to open the menu. Reverse taps in settings. Stroke up and back or sideways and back once, then lift for a smile. Try light strokes starting in each direction. Trace a steady, complete circle for a spinning jump. Test both directions and all three spin settings. Flicks, abrupt corners and partial arcs should not trigger spins. Check that ordinary taps still register.

Switch dark mode on and reopen settings. Open ChatGPT with an existing chat in the background and compare launches with the home preference enabled and disabled. The destination depends on the installed ChatGPT version.

Drag straight up, down and diagonally. Check that Lumi switches direction without flickering. Check the persistent scrollbar in both themes. Try hovering the S Pen directly over Lumi. Dragging and hover only start in her window.

Compare Precise, Playful and Zoomies. Test corners, switching orientation, returning after screen-off and turning off overlay permission. Set fade interval to five seconds for a quick test, then restore 36 seconds. Default opacity steps are 100, 82, 64, 46 and 28 percent. A faded overlay still takes touches. Reduced motion softens gestures. No new permissions. Dedicated spin art, pass-through, adaptive mood and free-flight flicks are outside this preview.

## Local release signing for Windows

Use a trusted private PC with PowerShell 7, JDK 17+ and the Android SDK described in the repository README. Check whether you have an existing release key or want Google Play to manage signing before generating anything. The old prototype used a test key. Switching certificates for the same package normally requires uninstalling that test build and loses local settings.

1. For a new self-managed signing identity run ./Initialize-LumiSigning.ps1 once. Enter a unique password locally at the hidden keytool prompts. Keep the password in a password manager and encrypted backups of the PKCS12 file outside the repository. Record the public SHA-256 certificate fingerprint. Never paste keys or passwords into chat.
2. Use ./build.ps1 for normal preview builds. Only when ready for a production-identity test run ./build.ps1 -Release. That path uses the original package, requires the existing local key and prompts for the password. It retains the preview version string. Review the version and in-app copy before a public release.
3. Confirm the reported signer fingerprint matches your record. Keep this identity for subsequent updates. The script does not publish anything. The Gradle configuration builds the preview package only.

The preview was compiled here with SDK 35, ECJ and D8 and verified with apksigner and zipalign. The Windows scripts have not been run on a Windows machine. Verify the signing setup locally before relying on it.

[Android signing guide](https://developer.android.com/studio/publish/app-signing)
