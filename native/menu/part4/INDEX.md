# Part 4: 001435d0 up to 0014dab8, libmetulas_menu.so

Addresses are Ghidra addresses (file address + 0x100000). The list was compared with the function table of the file
(.eh_frame_hdr): every function in the range is here, also the three for which ghidra.c has no entry.
Every .cpp file passes `clang++ -fsyntax-only` (aarch64, C++17). Nothing was linked or run.

| Address | Name | Purpose | State |
|---|---|---|---|
| 001435d0 | `fn_001435d0_capture` | photo, last picture, stored picture and live picture of the game | converted, `001435d0_capture_frame.cpp` |
| 001446f8 | `fn_001446f8_rotate` | vector turned by a quaternion | converted, `menu_rays.cpp` |
| 0014475c | `fn_0014475c_mul` | quaternion product | converted, `menu_rays.cpp` |
| 001447a4 | `fn_001447a4_handsLayer` | projection layer with controllers, hands, ray and cursor | converted, `001447a4_hands_layer.cpp, _a_init, _b_hand_mesh, _c_draw` |
| 00149588 | `fn_00149588_captureWindows` | list of the menu layers for the recording | converted, `capture_windows.cpp` |
| 00149b50 | `FrameLayers::~FrameLayers` | destructor of the layer copies of xrEndFrame | converted, `capture_windows.cpp` |
| 00149bb8 | `xrEnumerateViewConfigurationViews` | render size times the resolution setting | converted, `views.cpp` |
| 00149d8c | `xrLocateSpace` | bare hand poses, world scale, height | converted, `locate_space.cpp` |
| 00149f90 | `fn_00149f90_bareHandPose` | pose of a bare hand in the place of a controller | converted, `locate_space.cpp` |
| 0014a4d4 | `fn_0014a4d4_isFloorSpace` | known reference space that is not VIEW | converted, `locate_space.cpp` |
| 0014a5f4 | `xrLocateSpaces` | the same for many spaces | converted, `locate_space.cpp` |
| 0014a894 | `xrLocateViews` | world scale, height, field of view | converted, `views.cpp` |
| 0014b200 | `xrGetInstanceProcAddr` | gives the 33 intercepted functions | converted, `instance_session.cpp` |
| 0014b8b4 | `xrEnumerateInstanceExtensionProperties` | forward inside the "asMetulas" scope | converted, `instance_session.cpp` |
| 0014ba00 | `xrCreateReferenceSpace` | forward, remembers the type | converted, `instance_session.cpp` |
| 0014bb38 | `xrBeginSession` | forward inside the "asMetulas" scope | converted, `instance_session.cpp` |
| 0014bc68 | `fn_0014bc68_xrLocateHandJointsEXT` | hides hand tracking from the game; NOT in ghidra.c | converted, `instance_session.cpp` |
| 0014bd8c | `xrNegotiateLoaderRuntimeInterface` | puts our xrGetInstanceProcAddr into the answer | converted, `instance_session.cpp` |
| 0014bee0 | `xrApplyHapticFeedback` | forward only | converted, `forwards.cpp` |
| 0014bf9c | `xrBeginFrame` | forward only | converted, `forwards.cpp` |
| 0014c044 | `xrCreateActionSet` | forward only | converted, `forwards.cpp` |
| 0014c100 | `xrDestroyAction` | forward only | converted, `forwards.cpp` |
| 0014c1a0 | `xrDestroyActionSet` | forward only | converted, `forwards.cpp` |
| 0014c240 | `xrEndSession` | forward only | converted, `forwards.cpp` |
| 0014c2e0 | `xrEnumerateApiLayerProperties` | forward only | converted, `forwards.cpp` |
| 0014c39c | `xrEnumerateEnvironmentBlendModes` | forward only | converted, `forwards.cpp` |
| 0014c47c | `xrEnumerateReferenceSpaces` | forward only | converted, `forwards.cpp` |
| 0014c540 | `xrEnumerateSwapchainFormats` | forward only | converted, `forwards.cpp` |
| 0014c604 | `xrEnumerateViewConfigurations` | forward only | converted, `forwards.cpp` |
| 0014c6dc | `xrGetInputSourceLocalizedName` | forward only | converted, `forwards.cpp` |
| 0014c7b4 | `xrGetInstanceProperties` | forward only | converted, `forwards.cpp` |
| 0014c85c | `xrGetReferenceSpaceBoundsRect` | forward only | converted, `forwards.cpp` |
| 0014c918 | `xrGetSystem` | forward only | converted, `forwards.cpp` |
| 0014c9d4 | `xrGetSystemProperties` | forward only | converted, `forwards.cpp` |
| 0014ca90 | `xrGetViewConfigurationProperties` | forward only | converted, `forwards.cpp` |
| 0014cb54 | `xrPathToString` | forward only | converted, `forwards.cpp` |
| 0014cc2c | `xrRequestExitSession` | forward, sets g_0019a730 | converted, `forwards.cpp` |
| 0014cd18 | `xrResultToString` | forward only | converted, `forwards.cpp` |
| 0014cdd4 | `xrStopHapticFeedback` | forward only | converted, `forwards.cpp` |
| 0014ce7c | `xrStringToPath` | forward only | converted, `forwards.cpp` |
| 0014cf38 | `xrStructureTypeToString` | forward only | converted, `forwards.cpp` |
| 0014cff4 | `xrWaitSwapchainImage` | forward only | converted, `forwards.cpp` |
| 0014d09c | `__clang_call_terminate` | compiler helper | library |
| 0014d0ac | `std::vector destructor` | atexit destructor of a static vector of xrEndFrame (part 3), registered at 0013ca6c; NOT in ghidra.c | library |
| 0014d0c4 | `std::vector destructor` | the same for a static of 00131f08 (part 2), registered at 001375f0; NOT in ghidra.c | library |
| 0014d0dc | `_JNIEnv::CallObjectMethod` | inline wrapper of jni.h | library |
| 0014d14c | `fn_0014d14c_pressMenu` | state of the menu and toggle, for libmetulas_xr.so | converted, `menu_rays.cpp` |
| 0014d284 | `fn_0014d284_rayHitsMenu` | ray against all panels, for libmetulas_xr.so | converted, `menu_rays.cpp` |
| 0014d500 | `fn_0014d500_hitPanel` | ray against one flat or bent panel | converted, `menu_rays.cpp` |
| 0014d9a0 | `fn_0014d9a0_insideHitRects` | point inside the rectangles that react | converted, `menu_rays.cpp` |

Headers: `types.h` (only structures that part1/types.h lacks), `common.h` (globals and functions of other parts),
`hands_layer.h` (stages of 001447a4), `hands_layer_shaders.h` (six shader texts, copied from the binary).

## Corrections to ghidra.c

- 0014bc68 is a function of its own. xrGetInstanceProcAddr gives it out for "xrLocateHandJointsEXT".
- Float arguments were missing for glUniform*, 0015d81c, 0015e908, 001446f8 and 0014475c (the last two also lost results);
  they were read from disassembly.txt. 0012e6d8 gets (1/72, time).
- The code from 00149460 to 00149588 belongs to 001447a4 (landing pads).
- The shader texts are complete in ghidra.c; they were compared with the bytes of the library.

## Behaviour that is easy to miss

- xrLocateHandJointsEXT of the game always answers "not active". Only the two trackers of the layer reach the runtime.
- xrRequestExitSession is exported, but it is not in the list of xrGetInstanceProcAddr. A game that asks there gets the
  function of the runtime, and g_0019a730 is not set.
- xrLocateSpaces neither scales nor replaces velocities, unlike xrLocateSpace.
- xrLocateViews stores the height offset for the frame even for spaces where it does not apply it.
- 001447a4 does not put back blend, depth, cull, scissor and mask state of an OpenGL ES game. When the start fails, the
  next frame tries again and leaks the objects made before. A failed xrWaitSwapchainImage leaves one view unfilled, but the
  layer is still used.
- The controller model ("V40E") is checked against the length of its data with 32 bit sizes that can wrap; the pixel
  buffers are not checked against width * height * 4.
- 001435d0 loses photo requests when its OpenGL ES programs cannot be made. The live picture is one picture late there.
- xrNegotiateLoaderRuntimeInterface uses `request` without a null check.

## For the other parts

- g_0018f9d8[2] is `HandMesh` (types.h); HandBind g_0018f9e8 is the same from +0x10 on. `tail` is the plane at which the
  hand fades out behind the wrist.
- g_0019a82c are the eight angles of the changed field of view (XrFovf[2], not tangents), g_0019a84c is the clamped scale.
- The value in g_001a45d8 is the XrReferenceSpaceType.
- g_0019b760 asks for a photo, g_0019b761 for the last picture before the game is left, g_0019b762 is set once that began.
- g_0019aa11 holds one "logged" flag per hand, g_0019aa16 is the flag of 0014bc68.
- CaptureState g_001a4998: +4 b04 = read the hands picture at once, +5 b05 = `controllers` is filled, +6 [2] = pixel
  buffer filled, +50 pixel buffers [2], +180 textures of the live picture and the photo, +188 size, +190 pixel buffers [2],
  +198 buffer in use, +19c other buffer filled, +1a0 kind, +1b0 ms of the last stored picture, +1e0 stored picture.

## Open questions

- Two element types in FrameLayers (+0x60 depth info, +0x90 space warp info) follow from their sizes and from part 5.
- The layouts of PixelCropRefs and GlBlitRefs are the captures of lambdas; only the order of the pointers is certain.
- Where the same formula was written out in NEON (matrices, quaternions), the order of additions can differ in the last bit.
