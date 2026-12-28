# Lumi Launcher privacy and permissions

This describes the Android v0.5.0 source, including the Preview 11 behavior. Lumi is a floating shortcut. It works without a Lumi account or server.

## What stays on your device

| Information | Purpose and lifetime |
| --- | --- |
| Settings and last overlay position | Stored in private Android preferences named `play` and `position`. They survive restarts. Clear app storage or uninstall to remove them. |
| Gesture samples | Touch positions and timing help distinguish a tap, a stroke, a drag and a spin. The service holds a bounded trail in memory, replaces it on a new gesture and writes only the overlay position to storage. |
| Screen state and stylus hover | Screen on/off events pause and resume activity. An Android user-present broadcast after unlock can trigger a silent wave. The service keeps only elapsed timing in memory, with no unlock history. Hover over Lumi can trigger an expression. Neither is logged. |
| Sleep and animation state | Held in memory while the companion service runs. Audio plays from the bundled howl file. |

The app declares no Internet, microphone, camera, location, contacts or shared-storage permission. It contains no analytics or advertising SDK. It has no accessibility service, notification listener, keyboard or screen capture feature. The manifest disables Android app backup. The app does not read conversations, credentials or notification contents.

## Why Android asks for access

| Permission | Why Lumi uses it |
| --- | --- |
| `SYSTEM_ALERT_WINDOW` | Displays Lumi and her menu over other apps after you grant special access. The setup screen can still open ChatGPT without this access. |
| `FOREGROUND_SERVICE` | Keeps the user-started companion running with a foreground notification and Hide action. |
| `FOREGROUND_SERVICE_SPECIAL_USE` | Declares the floating companion as the service's special-use purpose on Android versions that require a service type. |

An overlay can obscure controls, even when faded. Lumi's rectangular touch area includes transparent pixels. A tap outside the open menu sends an outside-touch event to dismiss it and may also activate the underlying app. Lumi does not store that event. Use **Hide Lumi** before entering sensitive information. Locking position stops dragging but leaves touch handling active.

To stop the service, select **Hide Lumi** in the menu, settings or notification. To revoke access, find **Display over other apps** in Android Settings and disable it for Lumi. Clear storage separately if you also want to reset preferences.

## Opening another app

Lumi checks for the package `com.openai.chatgpt`. The home option sends that app the fixed address `https://chatgpt.com/`. If unsupported or disabled, Lumi requests a normal launch. If the app is missing, Android may open the Google Play listing in a store or browser. Lumi adds no message, chat ID or gesture data. The receiving app or browser handles its own network requests and privacy settings.

Reports you submit yourself are separate from the app. See [security reporting](SECURITY.md) before sharing logs or screenshots.
