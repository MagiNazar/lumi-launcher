# Device checks for 0.1.2

Status at publication — APK assembled and signature checked. The desktop test covers gesture thresholds, bounds, direction selection and the 57 standard animation cells. Physical Android testing is pending.

- Check that the setup screen credits MagiNazar and OpenAI Codex, including at large font sizes.
- Tap License and verify the full no-sale terms display offline.
- Deny overlay access. Confirm the setup screen remains usable and Open ChatGPT still works.
- Grant access and choose Show Lumi. Go Home and check for a single floating pup.
- Tap once. Confirm the official ChatGPT app opens without sending text. Test the missing-app store fallback on a separate device.
- Drag left and right. Release without launching anything. Rotate the phone and verify Lumi stays reachable.
- Tap next to Lumi and verify the underlying app gets the touch.
- Hold to hide. Check the service stops. Show again and check the last saved position.
- Check the notification Hide action if Android displays the notification.
- Lock and unlock, then revoke overlay permission and return to setup. Verify the launcher can recover.
- Disable animations in Android and check that the wolf rests. Check battery use during a long idle session.

No USB debugging is required for manual testing.
