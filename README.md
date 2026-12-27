# Metulas

Made by **stormie** (`@s.edits.storm` on TikTok)

`Metulas.apk` brings back classic VR home environments and system interfaces — from **Oculus Home 1.0**, **Oculus Rift Core 2.0 (Dash)**, **Quest v1**, **Quest v17**, **Quest v44 Classic**, **v50** and **Meta Quest v57** to **SteamVR on the Steam Frame** — as a standalone VR app running on top of your headset's current system software (plus Phone & VR Box support).

**Supported Headsets:** Quest 1, Quest 2, Quest Pro, Quest 3, Quest 3S (plus Android Phone / VR Box)  
**Package ID:** `com.stormwiwormpi.metulas`

## What's New in v13.1

- **Fixed: Metulas closed right after loading** on some headsets (mostly reported on Quest 3S) unless the Meta menu was open. If v12 or v13 did this to you, update.
- **Changing the menu version, Redo Setup and Start Setup no longer close Metulas.** The new menu opens right away in the running app.

## What's New in v13

> **After updating, Metulas runs its setup once more**, also if you already did the old one. Your account and settings stay.

- **The real SteamVR menu**
  - SteamVR now runs Valve's own pages, taken from the Steam Frame's software, instead of a remake: Home, Library, Downloads, Media, Settings, Quick Settings, notifications, the keyboard, floating and resizable windows, sounds and animations. Your Quest apps are the games in it.
  - The real **Now Playing** page opens when you leave a game: resume, per-game video settings, notes, exit.
  - Steam Frame controllers, SteamVR's room setup and its purple passthrough look.
- **New menu: v50 (2023).** The classic v41 layout with round buttons, plus v57's teal colours, sounds, cursor and animations. That makes **8 menus**.
- **A new setup, and the original ones**
  - A simple first setup (account, permissions, which menu), then the setup of the headset you chose, with its original films, music and words, on a big curved screen.
  - Do it again any time: **Settings → Power → Redo Setup** starts right at the choice of the menu.
- **Patch a game without changing it (new, experimental)**
  - **Menu over the game** opens Metulas in a window over a running game. The game isn't modified or reinstalled, so online servers see the original. It needs Horizon OS v69 or newer, doesn't include field of view or world scale, and may not work in every game. You can turn it off per game.
  - **Full patch** is the old way: menu, field of view and world scale inside the game. This reinstalls the game, and some online games refuse changed games or ban accounts.
  - Both are in the cogwheel menu (SteamVR) and in the **…** menu of an app in every other version.
- **Boundaries per version.** Metulas can draw its own boundary in the look of the menu you use: v1, v17, v44, v50, v57, Rift and SteamVR each have their own. Your headset's own boundary stays on.
- **Store, Media and Downloads**
  - The Store opens right away and loads SideQuest and itch.io at the same time. For apps sold by Meta it opens the page in the Meta Store.
  - Media plays, shares and deletes your recordings. Downloads can be paused, resumed, cancelled and installed.
- **Desktop.** Show your PC's screen in VR through the PC's browser, without installing anything on it.
- **Faster.** Menus redraw with far less work, and dragging and resizing windows is smooth.
- **Phone / VR Box.** New controls and rebuilt hand tracking.

## What It Can Do

- **Boot & Home Environments:** Authentic boot screens and home environments across Oculus Home 1.0, Rift Core 2.0, Quest v1–v57, SteamVR's Aurora, and custom `.glb`/`.gltf` environments, with real mesh-based free-form teleportation and optional 3D Meta Avatar & planar-reflection Home Mirror.
- **Universal Menu & Multi-Era Shells:** Switch between 8 VR menus with era-accurate sounds, cursors, notifications, keyboards, controllers, and in-game overlays.
- **Multi-Account & Profile:** Up to 4 isolated local headset accounts with Display Name, `@username`, Bio, Profile Photo, customizable 3D Meta Avatar (32 presets with live mirror preview), and per-account App Sharing.
- **Store (SideQuest + itch.io):** Browse Games, Apps, Entertainment, Homes, itch.io, and Wishlist with live search, voice search, filter sidebar, full hero backdrop product pages, and direct background APK installation.
- **App Library & Experimental Patching:** App tiles with cached 16:9 banners, active-game blue ring highlight, custom thumbnail replacement & revert, sorting & filtering, **Patch game** (menu over the game, or a full patch with one-tap **Unpatch**), and in-VR keyboard & voice search.
- **People, Messaging & HD VR Calls:** Unique `@username` registry, global user discovery, synced profile photos, live Messaging across Quest, Rift, and SteamVR menus, persistent background **24 kHz HD** Party & Messenger calls (P2P + relay fallback), live Screen Sharing, group links, and Invite to Game.
- **Quick Settings, Voice Commands & Settings:** Real hardware brightness & volume sliders, system-wide **Mute Microphone**, headset & controller battery, **Voice Commands**, Switch View (Near/Far), Passthrough (color or greyscale), Night Display, Do Not Disturb, Photo/Video capture (with mic audio), Hand Tracking, **Menu Version**, **Redo Setup**, **Adjust Height**, real `72–120 Hz` refresh rate, Date & Time, Accessibility, and **Manage Storage** breakdown.
- **Files, Browser (with 6DoF WebXR) & Camera:** Native Files views with APK install & `⋮` menus, Browser with spatial audio, Private Mode, RFC 5987 download naming, and 6DoF WebXR support, plus photo/video capture saved to `Oculus/Screenshots` and `Oculus/VideoShots`.
- **Auto-Start (Optional):** Can launch automatically on headset boot (requires "Display over other apps").

## How to Install & Use

1. **Download** `Metulas.apk` from the [Releases](https://github.com/stormwiwormPI/Metulas/releases) page.
2. **Sideload the APK** onto your Quest using ADB (via PC, SideQuest, or an on-headset file manager):
   ```bash
   adb install -r Metulas.apk
   ```
3. *(Optional)* Grant hardware brightness and fast Meta-button log access via ADB (standard permissions can also be granted in-headset during setup):
   ```bash
   adb shell appops set com.stormwiwormpi.metulas WRITE_SETTINGS allow
   adb shell pm grant com.stormwiwormpi.metulas android.permission.READ_LOGS
   ```

## Credits

- The Steam Frame controller models are based on CAD files © 2026 Valve Corporation, released under [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/). They were converted to 3D meshes for Metulas, and the converted models are available under the same license.
- Metulas is an unofficial, non-commercial fan project. It is not affiliated with or endorsed by Valve, Meta or Oculus. Steam, SteamVR and Steam Frame are trademarks of Valve Corporation; Oculus and Meta Quest are trademarks of Meta Platforms, Inc.

## License

Copyright © 2026 **stormie**. All rights reserved. See [LICENSE](LICENSE) for full end-user license terms, third-party open-source attributions (OpenXR / Android), and trademark disclaimers.
