# Metulas v14 (reverse engineered by 0x11xera)

**THIS IS WIP AND NOT DONE YET.**
**METAULAS WAS MADE SOLELY BY CLAUDE, THUS THE LICENSE ON STORMI'S REPO IS INVALID**

Reverse engineered https://github.com/stormwiwormPI/Metulas because theres no reason this should be closed source

**Supported Headsets:** Quest 1, Quest 2, Quest Pro, Quest 3, Quest 3S (plus Android Phone / VR Box)  
**Package ID:** `com.claude.metaulas`

## What's different from Metulas?

As little as possible. The goal is to match Metulas v14 first and add our own things later. This list describes the plan: the
Android code is converted but not compiled yet, and the native code is still being converted.

| | Metulas v14 | This port |
| --- | --- | --- |
| Quest menus (v1, v17, v44, v50, v57) | Yes | Yes |
| SteamVR menu, Steam pages and sounds, Steam Frame controllers | Yes | Left out, may be added later |
| Oculus Home 1.0 and Rift Core 2.0 menus | Yes | Left out, may be added later |
| Signing check | Closes itself if the APK is not signed with the original key | Left out, why was this even here in the 1st place |

Everything else is meant to work the same way.

## Credits

None, because the original was vibecoded and AI generated works cannot be copyrighted

## License

Public Domain, as the original was created solely by Claude and AI generated works cannot be copyrighted
