# Tishari Desktop for Linux

[All editions](README.md) · [Windows](windows.md) · [Desktop roadmap](../ROADMAP.md#tishari-desktop)

<img src="../docs/zoomies.gif" width="174" alt="Tisha running and pausing to howl">

**Planned after Windows. No Linux package is available yet.**

The goal is a small, independent companion that works offline. Tisha should breathe, glance around, react to a stroke and curl up for a nap while you work. Opening ChatGPT will be optional.

## Linux test lab on Windows

1. **Start with Ubuntu Desktop in VirtualBox.** Install the GNOME desktop guest on a Windows host. Try 4 virtual CPUs, 4–8 GB of RAM and a 40–60 GB dynamically allocated disk, adjusting to the host’s capacity. Save a clean snapshot before installing Tisha.
2. **Run a first desktop check.** Launch Tisha, type in another app, drag her, click through transparent areas, then hide and restore her. Restore the snapshot to repeat the installation with a fresh build.
3. **Use WSL2 for quick checks.** Compile the Linux build and run the shared animation and gesture tests between full VM sessions.
4. **Expand as needed.** Add Linux Mint Cinnamon for X11 and Fedora KDE for Wayland. Consider Arch Linux for configuration differences and Bazzite for gaming desktops. Record the actual session and whether Tisha runs through XWayland or native Wayland.
5. **Confirm hardware behavior.** Use a live USB or a tester’s Linux machine to check GPU rendering, multiple physical monitors, suspend and resume, and idle power use. Label VM results separately.

These are planned test environments. For each run, record the build commit, guest or hardware details, pass or fail, and steps to reproduce any issue.

## What we’ll test

We’ll try the same prototype in X11 and native Wayland sessions. Each test report should identify the distribution, desktop environment, session type and display scaling.

| Check | What should happen |
| --- | --- |
| Window and input | Tisha stays visible without stealing keyboard focus. Clicks outside her interactive area reach the app underneath. |
| Moving between screens | Dragging, position lock and restart leave her reachable, even after a monitor is disconnected. |
| Hide and restore | A visible control brings her back even when a tray icon is unavailable. |
| Everyday use | Check idle CPU and memory, suspend and resume, full-screen apps and reduced motion. |

Where the desktop controls placement, try a normal movable window and document the difference. Publish tested combinations before claiming support. Steam Deck desktop mode is a later test candidate.
