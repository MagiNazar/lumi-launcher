# Lumi roadmap

[Explore the editions](editions/README.md)

## Lumi Desktop

Lumi Desktop will be an independent, offline companion. [Lumi for ChatGPT](editions/chatgpt.md) remains the lightweight edition you can adopt inside ChatGPT.

| Order | Platform | First milestone |
| --- | --- | --- |
| 1 | [Windows](editions/windows.md) | Drag Lumi between displays, pet her, lock her position and hide or restore her from the tray. |
| 2 | [Linux](editions/linux.md) | Test X11 and native Wayland separately, including focus, transparent input regions and a fallback when tray controls are unavailable. |
| 3 | [macOS](editions/apple.md#macos) | Test menu bar controls, keyboard access and window behavior across displays and Spaces. |

### Shared code from the first prototype

Evaluate Tauri and Rust with a small Windows prototype before choosing a framework. Test transparent rendering, pointer input, idle resource use and reliable hide and restore. Repeat the window tests on Linux early enough to inform the choice.

- **Shared behavior** covers animation timing, gesture recognition, naps, sound cues, settings and future progression. Keep the artwork and sound assets consistent across editions.
- **Platform integration** handles window placement, input regions, display scaling, tray or menu bar controls and startup.
- **First portability test** replays the same pointer strokes and idle sequence without a desktop window. Confirm that the same inputs produce the same reactions on each platform.

FreeBSD and other Unix-like systems remain open to exploration. No support commitment or release date has been made.

### Desktop testing

Start a [Linux test lab on Windows](editions/linux.md#linux-test-lab-on-windows) with one Ubuntu Desktop VM in VirtualBox. Run the first window and input checks while evaluating the Windows prototype. Use WSL2 for quick Linux builds and automated tests.

Once the shared code builds locally, add GitHub Actions jobs for Windows, Linux and macOS. Replay the same gestures with a fixed random seed on each platform. Keep interactive desktop checks and physical hardware results separate from automated build results.

## Android Launcher

Preview 15 adds diagonal running to the Launcher feature set. Keep this version focused on fixes and release testing. Before 1.0, resolve the AVG report, verify the production signing identity and test the exact signed APK on a phone. Follow the [release checklist](docs/RELEASE.md).

## Companion features

Develop companion features separately so they can evolve without delaying Launcher 1.0. Start by exploring how Lumi responds to familiar interactions over time. Keep the launcher usable on its own and check the battery impact of new behaviors against Preview 14.

## iPhone and iPad

Start with a feasibility prototype for iPhone and iPad. Explore a Home Screen widget and a shortcut for opening ChatGPT. Use an in-app companion view to test petting, naps, stretching and eye movements with the existing artwork. Verify current platform rules for overlays and background activity before deciding which Android behaviors to carry over.

See [Lumi for Apple](editions/apple.md) for the separate mobile and Mac plans.
