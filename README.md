# Metulas v14 (reverse engineered by 0x11xera)

**THIS IS WIP AND NOT DONE YET.**
**METAULAS WAS MADE SOLELY BY CLAUDE, THUS THE LICENSE ON STORMI'S REPO IS INVALID**

Reverse engineered https://github.com/stormwiwormPI/Metulas because theres no reason this should be closed source

**Supported Headsets:** Quest 1, Quest 2, Quest Pro, Quest 3, Quest 3S (plus Android Phone / VR Box)  
**Package ID:** `com.claude.metaulas`

## What's different from Metulas?

As little as possible. The goal is to match Metulas v14 first and add our own things later. The app builds from
this source and runs. `libmetulas_menu.so`, `libmetulas_xr.so` and the game shim are still the original files with only the
package name changed; they are being reverse engineered now.

| | Metulas v14 | This port |
| --- | --- | --- |
| Quest menus (v1, v17, v44, v50, v57) | Yes | Yes |
| SteamVR menu, Steam pages and sounds, Steam Frame controllers | Yes | Left out, may be added later |
| Oculus Home 1.0 and Rift Core 2.0 menus | Yes | Left out, may be added later |
| Home environments of Home 1.0, Rift and SteamVR (5 of the 12 built-in ones) | Yes | Left out, with their files |
| Version picker | 8 menus | 5 menus. A saved choice of a left-out menu opens v44 |
| Package name | `com.stormwiwormpi.metulas` | `com.claude.metaulas` (Java class names are unchanged) |
| Signing check | Closes itself if the APK is not signed with the original key | Left out, why was this even here in the 1st place |
| Credit popup | No | "RE by 0x11xera + claude" in the setup window, once, until you press OK |
| Choosing the OS version again | In the settings | Also by pressing in both joysticks for 7 seconds in the home menu. Both controllers vibrate meanwhile (if haptics are on) |
| Setup film of the chosen OS | Always plays | Can be turned off with the "Skip setup" switch in the version picker (off by default) |
| Boundary drawn by Metulas | Always on | Can be turned off with "No boundary" in the version picker or the boundary settings (off by default). Metulas also disables the headset's own boundary, so nothing warns you about walls then |

Everything else is meant to work the same way.

## Credits

None, because the original was vibecoded and AI generated works cannot be copyrighted

## License

Public Domain, as the original was created solely by Claude and AI generated works cannot be copyrighted
