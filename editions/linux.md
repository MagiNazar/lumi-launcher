# Lumi Desktop for Linux

[All editions](README.md) · [Windows](windows.md) · [Desktop roadmap](../ROADMAP.md#lumi-desktop)

<img src="../docs/zoomies.gif" width="174" alt="Lumi running and pausing to howl">

**Planned after Windows. No Linux package is available yet.**

The goal is a small, independent companion that works offline. Lumi should breathe, glance around, react to a stroke and curl up for a nap while you work. Opening ChatGPT will be optional.

## What we’ll test

We’ll try the same prototype in X11 and native Wayland sessions. Each test report should identify the distribution, desktop environment, session type and display scaling.

| Check | What should happen |
| --- | --- |
| Window and input | Lumi stays visible without stealing keyboard focus. Clicks outside her interactive area reach the app underneath. |
| Moving between screens | Dragging, position lock and restart leave her reachable, even after a monitor is disconnected. |
| Hide and restore | A visible control brings her back even when a tray icon is unavailable. |
| Everyday use | Check idle CPU and memory, suspend and resume, full-screen apps and reduced motion. |

Where the desktop controls placement, try a normal movable window and document the difference. Publish tested combinations before claiming support. Steam Deck desktop mode is a later test candidate.
