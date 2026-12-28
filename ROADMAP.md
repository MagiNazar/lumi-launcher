# Tishari roadmap

[Explore the editions](editions/README.md)

## Tishari Desktop

Tishari Desktop will be an independent, offline companion. [Lumi for ChatGPT](editions/chatgpt.md) remains the lightweight edition you can adopt inside ChatGPT.

| Order | Platform | First milestone |
| --- | --- | --- |
| 1 | [Windows](editions/windows.md) | Drag Tisha between displays, pet her, lock her position and hide or restore her from the tray. |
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

Preview 15 adds diagonal running. The signed 1.0.0 candidate is undergoing review. Continue source checks and release preparation while investigating the device warning. Track the evidence and remaining phone tests in the [release checklist](docs/RELEASE.md).

## My Tishari

Test Launcher 1.1 Preview 16 and My Lumi Preview 3 before changing the app labels. Keep the existing Android package IDs and signing identities. Check update links against the renamed repository.

Tisha is the original silver pup. Ari, her sun-themed counterpart, is planned for a later build.

Develop companion features separately so they can evolve without delaying Launcher 1.0. Start by exploring how Tisha responds to familiar interactions over time. Keep the launcher usable on its own and check the battery impact of new behaviors against Preview 14.

### Companion levels and affection

**Planned after Preview 3 device feedback** · [Track the prototype in issue #4](https://github.com/MagiNazar/tishari-launcher/issues/4)

Hearts show how close you are. Levels show what your companion has learned. For example, Tisha could learn to offer a paw through play. As your bond grows, she might start offering it on her own. You can always ask for a trick she already knows.

1. **First prototype.** Keep the five affection hearts and first-heart tutorial. Show a separate level, XP progress and the next reward. Try one completed play activity and one early trick before choosing XP thresholds or a level cap.
2. **Progress that lasts.** Save XP locally. Keep existing hearts and journal entries on upgrade. Vacation pauses earning, and time away never costs XP, levels or learned tricks. No daily streak required.
3. **Later possibilities.** Try training, exploration, new animations and cosmetics. Give Tisha and Ari individual levels when Ari arrives, with shared achievements to explore together.

Progression belongs in My Tishari. Launcher stays independent.

## iPhone and iPad

Start with a feasibility prototype for iPhone and iPad. Explore a Home Screen widget and a shortcut for opening ChatGPT. Use an in-app companion view to test petting, naps, stretching and eye movements with the existing artwork. Verify current platform rules for overlays and background activity before deciding which Android behaviors to carry over.

See [Tishari for Apple](editions/apple.md) for the separate mobile and Mac plans.
