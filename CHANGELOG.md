# Companion development changelog

## First Bonds 0.1 · Unreleased

- Added a standalone [My Lumi Android screen](companion/README.md) with Pet, Play, Feed and Home, five hearts, fullness, vacation mode and a local journal. Care actions now play short portrait reactions using the original artwork. The app supports still responses when system animations are disabled. Android build and device testing are pending.
- Added atomic private saves, restart checks and protection against overwriting unreadable saves.
- Added one reunion per absence after a week away. Saved greetings survive restarts. The model supports quiet and stationary greetings and keeps unlocked reactions during recovery.
- Added the four-step introduction, quarter-heart progress, meals and pauseable care clocks.

## Launcher history

See the [current Launcher changelog on main](https://github.com/MagiNazar/lumi-launcher/blob/main/CHANGELOG.md) for Preview 15 and Launcher 1.0.0. The entries below describe the earlier Launcher source inherited by this branch.

## Preview 14

- Wave goodbye on Hide and greet on 50% of eligible unlocks. Keep the 30-minute greeting cooldown.
- Space out breathing updates between eye movements, pause pending animations and nap callbacks with the screen off, and reuse screen bounds during drags. Skip unchanged window positions and redundant position saves.

## Preview 13

- Tune the main blink distribution to 80% normal, 11% double, 8% slow and 1% wink.

## Preview 12

- Add gentle ear twitches, more varied blinks, a longer petting response, automatic naps and optional unlock greetings.

## 0.5.0 · The Companion Update (source release)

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
