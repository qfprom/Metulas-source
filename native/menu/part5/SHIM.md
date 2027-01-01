# libmetulas_menu.so and the older libopenxr_loader.so

Compared: `OldHome-pack/metulas/shim/libopenxr_loader.so` ("shim", 532880 bytes) and `re-libs/menu/libmetulas_menu.so` ("menu"). Shim addresses are file addresses; menu addresses are Ghidra addresses.

## Result

Both are builds of the same source, with the same compiler (Android clang 18.0.3, 12470979) and the same NDK. The shim is the build for the older role: it takes the place of the game's own `libopenxr_loader.so`. The menu library stands beside the game's loader as its OpenXR runtime.

- The unwind tables list 787 functions in the menu library and 780 in the shim.
- 763 of them pair up in the same order. 668 of these are identical when addresses and register numbers are ignored.
- 95 pairs differ. Most differ only in the way the real function is looked up.
- The SONAME differs. The needed libraries (log, dl, GLESv3, EGL, m, c) are the same.
- .text is 0x5c6ac (menu) and 0x5a994 (shim) bytes; .bss is 0x16e40 and 0x16e10.

Method: functions from .eh_frame, disassembled with capstone, paired by order and by similarity. The differences named below were read in the disassembly. Entries marked UNSURE were not.

## Differences in behaviour

1. **Lookup of real functions.** The menu library asks the real runtime first (`g_001a4470`, its xrGetInstanceProcAddr, with the instance `g_001a4478`) and then uses dlsym. The shim only uses `dlsym(handle, name)`. It costs about 60 to 76 bytes at each place. The small wrappers were read and differ in nothing else. In the larger rows marked "lookup" the size and the calls fit this cause, but they were not read line by line.
2. **Loading (0014dab8, shim 5ced0).**
   - If METULAS_GAME_XR is set, the shim opens that file and logs `the game's own loader: %s`. Only then does it read METULAS_GAME_WALLS and start the watch thread. On failure it logs `not %s: %s`.
   - Otherwise it tries in this order: `libopenxr_real19.so`, `libopenxr_realforwarder.oculus.so`, `/vendor/lib64/libopenxr_loader.so`, the same file in `/system/lib64`, `/system_ext/lib64` and `/product/lib64`, `/vendor/lib64/libopenxr_oculus.so`, `libopenxr_oculus.so`.
   - It never reads active_runtime.json and does not know `libmetulas_xr.so`.
3. **METULAS_GAME_ASKS.** xrInitializeLoaderKHR, xrCreateInstance and xrEnumerateInstanceExtensionProperties of the shim set this environment variable to 1, once each. The menu library does not contain the name. The reader was not found in either library; it may be the real loader that the shim opens.
4. **Link to libmetulas_xr.so.** The shim has no `metulasMenuLink`, no flag `g_001a4414` and no callbacks. So the keyboard is never lifted and the menu always opens through 00151594.
5. **Loading screen.** xrEndFrame of the shim paints the 320 x 128 picture at each frame while its fade value is above 0.005: three dots at x = 104, 160 and 216, y = 64, radius 13.5 to 18, pulsing one after the other with a period of 2.2 s. An opaque black 16 x 16 picture belongs to it. The fade goes down in 0.4 s after the game counts as loaded. The menu library still creates both swapchains (`g_0019a308`, `g_0019a340`) but has no other reference to these handles than creating and resetting them.
6. **xrNegotiateLoaderRuntimeInterface** is exported only by the menu library. All other exports are the same.

## Functions only in the menu library

| Menu | Name | In the shim |
|---|---|---|
| 0014bd8c | xrNegotiateLoaderRuntimeInterface | missing |
| 0014d14c | pressMenu (callback for libmetulas_xr.so) | missing |
| 0014d284 | rayHitsMenu (callback for libmetulas_xr.so) | missing |
| 0014e4ac | headsetRuntimePath | missing |
| 0014d9a0 | insideHitRects | no copy of its own; UNSURE: probably inlined |
| 00130e58 | lookup of xrPathToString | 306a4, 48 bytes, dlsym only |
| 00162ef4, 00162f48, 00162ffc | std::string members | missing; 00162ef4 is called by loadRuntime. UNSURE: the callers of the other two were not looked up |

## Functions only in the shim

| Shim | Bytes | What it is |
|---|---|---|
| 5a7dc | 868 | uploads pixels into a swapchain (acquire, wait, glTexSubImage2D or Vulkan, release); called three times by xrEndFrame. The menu library has this code inline at its one remaining place |
| 306a4 | 48 | counterpart of 00130e58 |

## Same function, other place

| Menu | Shim | Name | Similarity |
|---|---|---|---|
| 0014d500 | 4e6e0 | hitPanel | 1.000 |
| 0014ed10 | 5d9f4 | findOtherLoader | 1.000 |
| 0014ea28 | 5d660 | watchForBypass | 0.988, same behaviour |
| 0014e3d8 | 5d920 | std::string substring constructor | library |
| 0014e33c | 4d1e4 | std::string(const char*) | library |
| 0014dab8 | 5ced0 | loadRuntime | rewritten, see above |

## All pairs of the author's code that differ

Every function of the author that is not listed here or above is identical. "Similarity" is the share of equal instructions, without addresses and register numbers.

| Menu | Shim | Name | Menu bytes | Shim bytes | Similarity | Difference |
|---|---|---|---|---|---|---|
| 0012748c | 2727c | start values of the globals | 2988 | 2988 | 0.969 | state block is 0x30 bytes smaller |
| 00128134 | 27f24 | JNI_OnLoad | 184 | 108 | 0.469 | loads the real library, calls its JNI_OnLoad found with dlsym |
| 001281ec | 27f90 | xrCreateSwapchain | 548 | 476 | 0.888 | lookup |
| 00128410 | 2816c | xrDestroySwapchain | 696 | 632 | 0.953 | lookup |
| 001287a0 | 284bc | xrEnumerateSwapchainImages | 992 | 932 | 0.956 | lookup |
| 00128bac | 2888c | xrAcquireSwapchainImage | 476 | 400 | 0.845 | lookup |
| 00128d88 | 28a1c | xrReleaseSwapchainImage | 456 | 396 | 0.910 | lookup |
| 00128f50 | 28ba8 | xrInitializeLoaderKHR | 504 | 540 | 0.810 | sets METULAS_GAME_ASKS=1 once |
| 00129464 | 290e0 | xrCreateInstance | 3156 | 2864 | 0.757 | sets METULAS_GAME_ASKS=1 once; no metulasMenuLink |
| 0012a2c4 | 29e1c | destroyFovWarp | 1264 | 1192 | 0.959 | lookup |
| 0012ac70 | 2a780 | createActions | 2332 | 2216 | 0.976 | lookup |
| 0012b618 | 2b0b4 | xrDestroyInstance | 364 | 392 | 0.427 | resets inline; looks up xrDestroyInstance the short way |
| 0012b784 | 2b23c | xrCreateSession | 1152 | 996 | 0.873 | lookup |
| 0012bf54 | 2b970 | makeHandTrackers | 416 | 404 | 0.915 | one test less before the lookup, otherwise only the order of the code |
| 0012c0f4 | 2bb04 | linkThread | 8508 | 8508 | 0.999 | only offsets |
| 0012e230 | 2dc40 | xrDestroySession | 240 | 164 | 0.591 | lookup |
| 0012e320 | 2dce4 | xrPollEvent | 952 | 880 | 0.912 | same rules; the compiler made two copies of the METULAS_GAME_OPENS test |
| 0012e6d8 | 2e054 | updateBareHands | 5948 | 5904 | 0.966 | lookup |
| 00130264 | 2fbb4 | sendMenuOpened | 88 | 76 | 0.842 | no lookup through the runtime table |
| 00130440 | 2fd84 | xrSuggestInteractionProfileBindings | 2584 | 2336 | 0.760 | lookup |
| 00131018 | 30818 | addTouchBindings | 1280 | 1220 | 0.979 | lookup |
| 00131518 | 30cdc | xrAttachSessionActionSets | 1460 | 1288 | 0.910 | lookup |
| 00131acc | 311e4 | xrSyncActions | 1084 | 1056 | 0.849 | lookup |
| 00131f08 | 31604 | frameUpdate | 22356 | 21912 | 0.742 | no link to libmetulas_xr.so; hitPanel and insideHitRects laid out differently |
| 0013765c | 36b9c | xrCreateAction | 1288 | 1228 | 0.971 | lookup |
| 00137b64 | 37068 | xrCreateActionSpace | 680 | 620 | 0.953 | lookup |
| 00137f8c | 37454 | xrDestroySpace | 340 | 276 | 0.896 | lookup |
| 001380e0 | 37568 | xrGetActionStatePose | 608 | 548 | 0.947 | lookup |
| 00138418 | 37864 | xrGetCurrentInteractionProfile | 1000 | 884 | 0.935 | lookup |
| 00138800 | 37bd8 | xrEnumerateBoundSourcesForAction | 520 | 460 | 0.939 | lookup |
| 00138a08 | 37da4 | xrGetActionStateBoolean | 1080 | 1020 | 0.971 | lookup |
| 00138e40 | 381a0 | xrGetActionStateFloat | 984 | 924 | 0.968 | lookup |
| 001392f0 | 38614 | xrGetActionStateVector2f | 688 | 628 | 0.953 | lookup |
| 001395a0 | 38888 | xrWaitFrame | 236 | 164 | 0.659 | lookup |
| 001396a4 | 38944 | xrEndFrame | 40048 | 40916 | 0.746 | loading screen; see above |
| 00143314 | 42918 | placeMenu | 700 | 640 | 0.821 | lookup |
| 001435d0 | 42b98 | capture | 4392 | 4392 | 0.997 | only offsets |
| 001447a4 | 43d6c | drawHandsLayer | 19940 | 19632 | 0.993 | lookup |
| 00149bb8 | 4904c | xrEnumerateViewConfigurationViews | 468 | 396 | 0.812 | lookup |
| 00149d8c | 491d8 | xrLocateSpace | 516 | 456 | 0.940 | lookup |
| 00149f90 | 493a0 | bareHandPose | 1348 | 1288 | 0.971 | lookup |
| 0014a5f4 | 499c8 | xrLocateSpaces | 672 | 604 | 0.831 | lookup |
| 0014a894 | 49c24 | xrLocateViews | 2412 | 2360 | 0.884 | lookup |
| 0014b200 | 4a55c | xrGetInstanceProcAddr | 1716 | 1704 | 0.474 | no table of the real runtime, asks the loaded library |
| 0014b8b4 | 4ac04 | xrEnumerateInstanceExtensionProperties | 332 | 376 | 0.753 | sets METULAS_GAME_ASKS=1 once |
| 0014ba00 | 4ad7c | xrCreateReferenceSpace | 312 | 252 | 0.889 | lookup |
| 0014bb38 | 4ae78 | xrBeginSession | 304 | 244 | 0.844 | lookup |
| 0014bee0 | 4b090 | xrApplyHapticFeedback | 188 | 112 | 0.441 | lookup |
| 0014bf9c | 4b100 | xrBeginFrame | 168 | 92 | 0.414 | lookup |
| 0014c044 | 4b15c | xrCreateActionSet | 188 | 112 | 0.441 | lookup |
| 0014c100 | 4b1cc | xrDestroyAction | 160 | 84 | 0.333 | lookup |
| 0014c1a0 | 4b220 | xrDestroyActionSet | 160 | 84 | 0.333 | lookup |
| 0014c240 | 4b274 | xrEndSession | 160 | 84 | 0.333 | lookup |
| 0014c2e0 | 4b2c8 | xrEnumerateApiLayerProperties | 188 | 112 | 0.441 | lookup |
| 0014c39c | 4b338 | xrEnumerateEnvironmentBlendModes | 224 | 148 | 0.628 | lookup |
| 0014c47c | 4b3cc | xrEnumerateReferenceSpaces | 196 | 120 | 0.500 | lookup |
| 0014c540 | 4b444 | xrEnumerateSwapchainFormats | 196 | 120 | 0.500 | lookup |
| 0014c604 | 4b4bc | xrEnumerateViewConfigurations | 216 | 140 | 0.512 | lookup |
| 0014c6dc | 4b548 | xrGetInputSourceLocalizedName | 216 | 140 | 0.512 | lookup |
| 0014c7b4 | 4b5d4 | xrGetInstanceProperties | 168 | 92 | 0.414 | lookup |
| 0014c85c | 4b630 | xrGetReferenceSpaceBoundsRect | 188 | 112 | 0.441 | lookup |
| 0014c918 | 4b6a0 | xrGetSystem | 188 | 112 | 0.441 | lookup |
| 0014c9d4 | 4b710 | xrGetSystemProperties | 188 | 112 | 0.441 | lookup |
| 0014ca90 | 4b780 | xrGetViewConfigurationProperties | 196 | 120 | 0.500 | lookup |
| 0014cb54 | 4b7f8 | xrPathToString | 216 | 140 | 0.512 | lookup |
| 0014cc2c | 4b884 | xrRequestExitSession | 236 | 140 | 0.500 | lookup |
| 0014cd18 | 4b910 | xrResultToString | 188 | 112 | 0.441 | lookup |
| 0014cdd4 | 4b980 | xrStopHapticFeedback | 168 | 92 | 0.414 | lookup |
| 0014ce7c | 4b9dc | xrStringToPath | 188 | 112 | 0.441 | lookup |
| 0014cf38 | 4ba4c | xrStructureTypeToString | 188 | 112 | 0.441 | lookup |
| 0014cff4 | 4babc | xrWaitSwapchainImage | 168 | 92 | 0.414 | lookup |
| 0014ee2c | 4bc68 | setLayoutAnchor | 984 | 952 | 0.977 | no lift of the keyboard for the link |
| 0014f204 | 4c020 | layoutPanels | 2948 | 2868 | 0.959 | no lift of the keyboard for the link |
| 0014ffc4 | 4cd90 | externalPicture | 304 | 304 | 0.945 | only offsets |
| 00150d2c | 4dc70 | sendHeadAndHands | 1540 | 1476 | 0.983 | lookup |
| 00151594 | 4e498 | toggleMenu | 368 | 356 | 0.939 | no test of the link flag |
| 00151704 | 4e5fc | vibrate | 288 | 228 | 0.719 | lookup |
| 00156abc | 53e18 | createSurfaceSwapchain | 472 | 460 | 0.991 | shorter form of the lookup |
| 00156c94 | 53fe4 | steamSurfaceThread | 396 | 396 | 0.989 | only the jump at the end |
| 00158cc8 | 56018 | captureWorker | 8604 | 8604 | 0.997 | only offsets |
| 0015cdc0 | 5a110 | createPipeline | 464 | 464 | 0.972 | only address constants |
| 0015ed88 | 5c43c | passthrough | 544 | 532 | 0.982 | shorter form of the lookup |

In the library part (00162258 to the end) 13 pairs differ. They have the same size and differ only in address constants.

The rows for 00131f08 and 001396a4 are large functions in which the compiler also moved code. They were compared by constants, calls and texts, not instruction by instruction, so a small difference in them may be missing here.
