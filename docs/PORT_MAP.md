# Port map (local version, not clean room)

This folder is a private 1:1 port of Metulas v14. Its code is ported from the disassembled app, so it is **not** clean room
work. Do not publish it and do not copy code from here into the public OldHome repository. The clean remake starts from
OldHome, by someone who has not read this folder.

- Assets: the same Meta files that Metulas uses, taken from its asset pack (owner's decision, private use only). They belong to
  Meta. Never publish them, and never add them to the public OldHome repository.
- The project owner says that Metulas' code was written by AI.
- **Quest menus only** (owner's decision): v1, v17, v44, v50 and v57.
- **No Valve parts:** no SteamVR menu, Steam pages, Steam sounds or Steam Frame controllers.
- **No Rift parts:** no Oculus Home 1.0 and no Rift Core 2.0.

## Behaviour is 1:1

- **Package name of the finished APK:** `com.claude.metaulas` (chosen by the user). Java class names stay as in the original, because native code finds them by name.
Owner's decision: everything in scope works as in Metulas, with no changes of our own. Improvements come later, after the 1:1
version works. This includes:

- Friends, chat, calls and parties: the same servers, topics and messages, switched on as in Metulas. Known weakness, kept on
  purpose: no encryption and no check of the sender.
- The browser gives web pages the permissions they ask for, as in Metulas.
- The in-game menu uses the same `shim/libopenxr_loader.so` and the same handshake.

The one necessary difference: the check for the original signing certificate is left out, because this app has its own key and
would close itself.

Places are `class.method` in the disassembled app. Purposes were read from the text in each method and are not all checked.
"Converted" means: compiled and compared with the original code on a PC.

## Menus in scope

Menu number: field `J4.r`, saved as `menu_ver`. 0 = v44, 1 = v57, 2 = v17, 3 = v1, 7 = v50. (4 = Home 1.0, 5 = Rift, 6 = Steam.)
The setting `theme` is 1 for light. Only v44, v50 and v57 have light colours.

| Menu | Dock | Library | Other screens | State |
| --- | --- | --- | --- | --- |
| v57 | J4.A1 | J4.Z1 | Settings J4.d7, files J4.J1, People J4.o2, chat J4.j2, avatars J4.k1, date and time J4.v1, updates J4.J2 | Converted in part |
| v50, v44 | J4.w1 | J4.T1 | Settings J4.D2, People J4.i2, chat J4.e2 | Converted in part |
| v17 | J4.z1 | J4.Y1 | Settings J4.H2, People J4.i2, chat J4.e2, sharing J4.I2, browser J4.r1 | Converted in part |
| v1 | J4.y1 | J4.X1 | Home J4.D1, social J4.n2, browser J4.q1 | Converted in part |

J4.u1 picks the page for the centre panel. J4.T1 picks the library.

## Shared parts

| Part | Place | State |
| --- | --- | --- |
| Pointer, clicks, dragging | J4.O5, J4.J3 | Converted, not tested in a headset |
| Keyboard | J4.S1, J4.Q1, J4.R1, J4.E4 | Converted, not tested in a headset |
| App list, icons, start of apps | class t, J4.F4, J4.a3 | Converted, not tested in a headset |
| Sounds per menu | class V4 | Converted, not tested in a headset |
| Windows and title bars | J4.a2 | Converted, not tested in a headset |
| Notifications | J4.b3, NotifListener | Converted, not tested in a headset |
| Voice commands | J4.x3 | Converted, not tested in a headset |
| Store (SideQuest and itch.io) | J4.S2, J4.Y2, J4.U2, class I5 | Converted, not tested in a headset |
| People, chat, calls | J4.i2, J4.e2, J4.j2, J4.h2, class T4, PartyService | Converted, not tested in a headset |
| First setup | class P2 | Converted, not tested in a headset |
| Boundary | class s1 and native code | Converted, not tested in a headset |
| Environments and glTF | class z5 | Converted, not tested in a headset |
| Browser | class f0 | Converted, not tested in a headset |
| Photo and video capture | CaptureService | Converted, not tested in a headset |
| Games inside the app | class f1, games32.apk, native code | Converted, not tested in a headset |
| PC desktop | classes T0, K5 | Converted, not tested in a headset |
| Phone mode | class J2 | Converted, not tested in a headset |

## Left out

- Whole methods, Steam: J4.X2, J4.m2, J4.G2, J4.M2, J4.c2, class l5, class v5.
- Whole methods, Rift Core 2.0: J4.x1, J4.W1, J4.L1, J4.l2, J4.F2, J4.W2.
- Whole methods, Oculus Home 1.0: J4.K1, J4.E2, J4.V2.
- Only the Steam, Rift and Home 1.0 branches: J4.w1, J4.T1, J4.u2, J4.s2, J4.g2, J4.m1, J4.r2 and other shared methods.
