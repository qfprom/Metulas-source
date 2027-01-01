# Part 1: 00137700 to 00160274, libv40shell.so

Addresses are Ghidra addresses (file address + 0x100000). Every function of the range is listed: 141 (101 application, 40 library).

- Nothing here was compiled or run. Only brackets were counted. Constants were read from the binary.
- "written" means a translation by hand with conditions and constants kept. Inline vector code was folded into helpers.
- Shared declarations: `part1_common.h`, `part1_startup.h`. Shader texts: `part1_shaders.h`, named `SH_<address>`.

## Application functions

| Address | Suggested name | Purpose | File | State |
|---|---|---|---|---|
| 001377fc | hitFloor | segment against the walkable triangles, first hit from above | `00137e30_environment.cpp` | written |
| 00137af0 | hitWall | segment against the wall triangles | `00137e30_environment.cpp` | written |
| 00137e30 | loadEnvironment | loads scene.bin of an environment with textures, skins, animations and walk mesh | `00137e30_environment.cpp` | written |
| 0013a870 | openAsset | opens an asset as a file mapping or a buffer | `00137e30_environment.cpp` | written |
| 0013ae54 | updateEnvironment | plays all animations, then world matrices and skin buffers | `00137e30_environment.cpp` | written |
| 0013bc0c | addToGrid | puts a triangle into the 64 x 64 grid | `00137e30_environment.cpp` | written |
| 0013beb4 | closeAsset | closes an opened asset | `00137e30_environment.cpp` | written |
| 0013bf08 | nlerp | quaternion interpolation along the short way | `00137e30_environment.cpp` | written |
| 0013bf7c | trs | matrix from position, rotation, scale | `00137e30_environment.cpp` | written |
| 0013c044 | mulMat | matrix product | `00137e30_environment.cpp` | written |
| 0013c21c | drawEnvironment | draws an environment in two passes | `00137e30_environment.cpp` | written |
| 0013c774 | unloadEnvironment | deletes an environment | `00137e30_environment.cpp` | written |
| 0013d1a8 | nativeGuardMode | JNI: guardian mode | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013d204 | nativeGuardDo | JNI: guardian command | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013d3a4 | circle48 | 48 points on a circle | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013d610 | nativeDiff | JNI: changed rows of a window picture | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013d83c | packRows | JNI or helper: packs changed rows | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013dd64 | nativeGuardLook | JNI: colours and sizes of the guardian | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013de10 | nativeGuardSet | JNI: saved boundary | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013dfd8 | nativeGuardPoints | JNI: boundary points | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013e08c | nativeGuardState | JNI: guardian state, 14 floats | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013e6a4 | rotate | rotates a vector by a quaternion, rotate() in part1_common.h | `part1_common.h` | written |
| 0013e7bc | nativeStillGrid | JNI: still background, dot grid | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013e7fc | nativeStillEyes | JNI: still background, eye poses | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013e8b4 | nativeStill | JNI: still background picture | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013eb00 | nativeAroundFrom | JNI: place of the surround picture | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013ebe4 | nativeAround | JNI: surround picture | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013f070 | nativeHeadPoses | JNI: recorded head poses | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013f1fc | nativeSetStoreHero | JNI: large picture of the store window | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013f314 | nativeSetFrameEnv | JNI: environment picture for a frame | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013f3b8 | nativeSteamGrab | JNI: moves a SteamVR window | `0013d1a8_jni_guardian_still.cpp` | LEFT OUT (SteamVR) |
| 0013f460 | nativeSteamGrabEnd | JNI: ends moving a SteamVR window | `0013d1a8_jni_guardian_still.cpp` | LEFT OUT (SteamVR) |
| 0013f570 | nativeSetDim | JNI: dim value | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013f584 | nativeSetRoomView | JNI: six values of the room light | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013f634 | nativeSetFrameSky | JNI: sky picture for a frame | `0013d1a8_jni_guardian_still.cpp` | written |
| 0013f804 | nativeSetVrBox | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0013f860 | nativeSetPhoneGyro | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0013f8b4 | nativeSetDisplayRotation | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0013f8fc | nativeSetVrBoxGazeClick | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0013f938 | nativeSetVrBoxIpd | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0013f98c | nativeSetVrBoxOptics | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0013fa60 | nativePhoneHwTrigger | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0013fa9c | nativeSetPhoneCtrlUi | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0013fb00 | nativeSetPhoneAimMode | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0013fb64 | nativePhoneScrollBtn | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0013fba0 | nativePhoneMoveStick | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0013fbf4 | nativePhoneLookStick | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0013fc48 | nativePhoneButtons | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0013fcd4 | nativePhoneButtonsEx | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0013fd88 | nativeSetPhoneCamHands | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0013fdc4 | nativePhoneRecenter | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0013fe10 | nativePhoneTouch | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0013fe1c | phoneTouch | finger down, up, move, second finger | `0013f804_jni_phone.cpp` | written |
| 001401d8 | nativePhoneTouchEx | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 001401e4 | nativePhoneHandLandmarks | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 001403a0 | nativeSetVrBoxDistortion | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 001403f4 | nativeSetPhoneGyroSens | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 00140450 | nativeSetPhoneStanding | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 0014048c | nativeSetPhoneLeftHanded | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 001404c8 | nativeSetPhonePassthrough | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 00140504 | nativeSetPhoneInvertDrag | JNI: stores a value of phone mode | `0013f804_jni_phone.cpp` | written |
| 00140540 | android_main | start, tamper check, Java method ids, OpenXR instance, actions, main loop | `00140540_android_main.cpp` | written; signature check named only, REDACTED |
| 00144234 | nowMs | time in ms for the startup log | `00140540_android_main.cpp` | written |
| 00144288 | onAppCmd | activity and window events | `00140540_android_main.cpp` | written |
| 00144424 | pumpEvents | handles waiting looper events | `00140540_android_main.cpp` | written |
| 001444fc | callBool | calls a Java boolean method | `part1_common.h` | declared in part1_common.h; one JNI call, no code of its own |
| 0014456c | clearException | clears a Java exception | `part1_common.h` | declared in part1_common.h; one JNI call, no code of its own |
| 001445c8 | initEgl | EGL display, config, context | `001445c8_egl_session.cpp` | written |
| 00144ac0 | initSession | OpenXR session, spaces, swapchains, passthrough, refresh rates | `001445c8_egl_session.cpp` | written |
| 00145a18 | callVoid | calls a Java void method | `part1_common.h` | declared in part1_common.h; one JNI call, no code of its own |
| 00145a88 | createPrograms | builds the GL programs and static buffers | `00145a88_programs.cpp` | written |
| 00146984 | createAvatarPrograms | avatar programs | `00145a88_programs.cpp` | written |
| 00146fe8 | createRecordDot | swapchain with the red recording dot | `00145a88_programs.cpp` | written |
| 00147350 | createPanels | panel textures from Java panelSpecs() | `00145a88_programs.cpp` | written |
| 00147744 | setAnchor | sets the layout anchor and places all panels | `00147744_layout.cpp` | written |
| 00148310 | pollXrEvents | OpenXR events | `001445c8_egl_session.cpp` | written |
| 00148c50 | callInt | calls a Java int method | `part1_common.h` | declared in part1_common.h; one JNI call, no code of its own |
| 00148cc0 | envName | environment number to asset name | `00145a88_programs.cpp` | written |
| 00148e48 | initHandTracking | hand trackers, hand meshes, hand poses | `00148e48_hands_init.cpp` | written |
| 0014a1c0 | initPhoneHands | hand meshes for the phone camera hands | `00148e48_hands_init.cpp` | written |
| 0014a418 | readHeadSensor | head rotation from the phone sensor | `0013f804_jni_phone.cpp` | written |
| 0014a984 | frameHeadset | one frame on a headset | `../part3/0014a984_frame_headset.cpp` | done by part 3, condensed |
| 00156c3c | framePhone | one frame on phone, tablet or VR box | `00156c3c_frame_phone.cpp` | written |
| 0015d590 | recorder | opens or closes the surface of the video encoder | `001445c8_egl_session.cpp` | written |
| 0015d7f0 | readPack | reads one file of m.pak, opens the pack once | `0015d7f0_asset_pack.cpp` | written |
| 0015e004 | (part of readPack) | block of 0015d7f0 split off by Ghidra; can never run | `0015d7f0_asset_pack.cpp` | explained in a comment |
| 0015e1e4 | unprotect | opens one asset with the head "M4X1" | `0015d7f0_asset_pack.cpp` | written |
| 0015e7ec | unmask | XOR with a splitmix64 stream | `0015d7f0_asset_pack.cpp` | written |
| 0015eed8 | callObject | calls a Java object method | `part1_common.h` | declared in part1_common.h; one JNI call, no code of its own |
| 0015ef48 | bitmapToTexture | Android bitmap to texture | `00145a88_programs.cpp` | written |
| 0015f110 | createWindowSurface | window surface for phone mode | `001445c8_egl_session.cpp` | written |
| 0015f25c | callStaticObject | calls a static Java object method | `00145a88_programs.cpp` | written |
| 0015f580 | suggest | suggests the bindings of one interaction profile | `00140540_android_main.cpp` | written |
| 0015f970 | linkProgram | links a GL program | `00145a88_programs.cpp` | written |
| 0015fa44 | createGuardProgram | guardian program and buffer | `00145a88_programs.cpp` | written |
| 0015fb0c | buildCurvedStrip | mesh of the curved strip | `00145a88_programs.cpp` | written |
| 0015fc98 | compile | compiles a shader | `00145a88_programs.cpp` | written |
| 0015fd50 | loadAsset | reads a whole asset file | `00145a88_programs.cpp` | written |
| 0015ffe8 | dockOffset | offset of the dock | `00147744_layout.cpp` | written |
| 0016022c | mulQuat | quaternion product, mul() in part1_common.h | `part1_common.h` | written |
| 00160274 | layoutWindows | places main window, dock and side windows | `00147744_layout.cpp` | written |

## Library and compiler functions

| Address | What it is |
|---|---|
| 00137700 | finalize at library unload |
| 00137710 | empty function |
| 00137720 | calls a function pointer when it is not null |
| 00137734 | registers a function for the end of the program |
| 00137750 | registers fork handlers |
| 0013aa40 | vector resize (nodes) |
| 0013aa84 | vector resize (meshes) |
| 0013ab20 | vector resize (materials) |
| 0013ab5c | vector resize (skins) |
| 0013ac04 | vector resize (animations) |
| 0013acac | clears the animation vector |
| 0013ad0c | vector resize, 4-byte elements |
| 0013ad38 | vector constructor with fill value |
| 0013adc0 | vector resize, 12-byte elements |
| 0013adfc | vector resize, 16-byte elements |
| 0013ae28 | vector resize, 64-byte elements |
| 0013b644 | string from text |
| 0013b72c | vector assign (grid) |
| 0013ba80 | vector push_back (triangles) |
| 0013c8e0 | move assignment of Environment |
| 0013cdcc | destructor of Environment |
| 0013e708 | destructor, frees vectors |
| 0013e748 | destructor, frees vectors |
| 0015d79c | ends the program after an exception |
| 0015d7ac | deletes a std::map tree |
| 0015eb90 | vector constructor, zero filled |
| 0015ec14 | vector resize, 24-byte elements |
| 0015ec50 | throws length error |
| 0015ec64 | throws length error |
| 0015ecb4 | constructor of length_error |
| 0015ece4 | throws bad_array_new_length |
| 0015eec4 | throws length error ("vector") |
| 0015f0fc | throws length error ("vector") |
| 0015f2cc | vector push_back (extension names) |
| 0015f43c | throws length error ("vector") |
| 0015f450 | vector assign (extension names) |
| 0015f7a0 | throws length error ("vector") |
| 0015f7b4 | vector resize (swapchain images) |
| 0015f95c | throws length error ("vector") |
| 0015fd3c | throws length error ("vector") |

## Panel layout (00147744, 00160274, 0015ffe8)

Metres, multiplied by the anchor scale, in the axes of the anchor. near = frame[24] <= 0.5. The anchor starts at (0, 1.5, 0) with scale 0.58.

| Item | v44, v17, v50 | v57 | v1 |
|---|---|---|---|
| Main window near: scale, distance, y | 0.84, 1.4396, 0.02 | 0.68, 1.0736, -0.04 | 1.04, 1.6836, 0.04 |
| Main window far | 0.96, 1.83, 0.04 | 1.14, 2.196, 0.06 | 1.04, 1.6836, 0.04 |
| Dock offset, scale | (0, -0.49, -1.3664), 0.78 | far (0, -0.49, -1.5128), 0.94; near below the main window, z -1.0716, 0.72 | (0, -0.46, -1.3176), 0.78 |
| Keyboard offset, scale | (0, -0.39, -1.0004), 0.78 | near (0, -0.35, -0.9028), 0.64; far as the others | (0, -0.39, -1.0004), 0.78 |
| Curve radius of windows, near / far | 1.7138 / 1.9063 | 1.5788 / 1.9263 | 1.6188 |
| Curve radius of the dock | 1.4516 | far 1.5902 | 1.3956 |

- Dock tilt: atan2(-y, -z) * -0.55. Strip 7: (0, -0.115, 0.045) in dock axes, scale 0.72 near, 0.86 far.
- Side windows 4 and 5 stand on a circle with the distance as radius; gap 0.11 near, 0.085 far.
- Two-window layout (frame[28] == 2): x +-0.67, y -0.02, z -1.24, turned 18.33 degrees inwards, scale 0.56.
- Strip 6 (00156c3c): upper edge of the active panel + 0.085 (dock 0.17), 0.03 m in front, scale of that panel.
- Panel 0: 2 m in front of the head, scale 1. Panels move to their target with rate 12 per second.
- Pixel and metre sizes of the panels are not in this library. They come from Java `panelSpecs()` (8 x 4 floats: J4.I9, J4.J9, J4.K9, height in proportion):

| Panel | Pixels | Width in metres at scale 1 |
|---|---|---|
| 0 picture in front of the head | 1024 x 1024 | 0.9 |
| 1 dock | 1440 x 420 | 1.2 |
| 2 main window, 4 left, 5 right | 1920 x 1280 | 1.6 |
| 3 keyboard | 1280 x 624 | 0.92 |
| 6 strip above the active panel | 960 x 176 | 0.62 |
| 7 strip below the dock | 680 x 188 | 0.56 |

## Environment names (g_001b3fc8)

0 winterlodge, 1 desert, 2 bubbles, 3 ryokan, 4 dome, 5 spacestation, 6 cybercity, 7 home1, 8 rift_void, 9 rift_home, 10 rift_theater, 11 steamvr_aurora. Other numbers come from Java `envPath(id)`.

## Slots of Java frame(dt, yaw) used in this part

0 home visible, 2 panel 0, 3 dock, 4 main window, 5 recentre counter, 6 pointer on, 7 keyboard, 11 and 12 side windows, 13 environment, 14 environment picture, 19 to 21 window size command (counter, panel, scale), 24 far distance, 25 strip 6, 27 extra eye height, 28 two-window layout, 42 theme bits, 44 start scene, 45 eased value of the start scene, 46 strip 7, 47 world scale, 48 field of view factor. The full table is in `../part3/0014a984_frame_headset.cpp`.

## Redacted places

- 00140540, about 00140e00 to 001416f8: compares the signing certificate of the APK. The expected hash is not copied.
