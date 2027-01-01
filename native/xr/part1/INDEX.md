# libmetulas_xr.so, part 1: 00134c90 up to 00140cac

`types.h` holds the shared structures, globals, maths and inline helpers; parts 2 and 3 include it.
State: "done" = read in full and converted. Float code was compared with disassembly.txt, not run against the original.

| Address | Name | Purpose | State |
|---|---|---|---|
| 00134c90 | _FINI_1 | `__cxa_finalize` | library (crt) |
| 00134ca0, 00134ca8 | | empty function; jump to 0016b1d4, in .fini_array | library (crt) |
| 00134cb0, 00134cc4, 00134ce0 | | `atexit` and `pthread_atfork` wrappers | library (crt) |
| 00134cf0 | | destructor of the mutex in g_0017c4a8_screen | made by the compiler from types.h |
| 00134cf4 | | destructor of g_0017c6b0_events (`std::deque<XrEventDataBuffer>`) | made by the compiler |
| 00134dc4 | | `std::vector<std::string>(initializer_list)`, for g_0017c6e8_paths = {""} | library (libc++) |
| 00134ed8 | | destructor of g_0017c6e8_paths | made by the compiler |
| 00134f54 | | destructor of g_0017c700_pathIds | made by the compiler |
| 00134f5c | | destructor of g_0017c718_vk: frees its three vectors, no Vulkan call | made by the compiler |
| 00134fb0 | xrEnumerateInstanceExtensionProperties | 22 extensions | done, 00135050_instance.cpp |
| 00135044 | xrEnumerateApiLayerProperties | none | done, same file |
| 00135050 | xrCreateInstance | checks, instance object, GameView from the DEX, sensor thread | done, same file |
| 00135a64 | xrDestroyInstance | frees the instance, empties the event queue | done, same file |
| 00135b34 | xrGetInstanceProperties | "Metulas" 14.0.0 | done, same file |
| 00135b48 | xrPollEvent | updates the session, gives the oldest event | done, same file |
| 00135c38 | fn_00135c38_updateSession | session state machine | done, 00135c38_session.cpp |
| 00135dcc | xrResultToString | 171 names | done, 00135dcc_strings.cpp |
| 00137038 | xrStructureTypeToString | 645 names | done, same file |
| 0013bba4 | xrStringToPath | | done, 00135050_instance.cpp |
| 0013bcd0 | fn_0013bcd0_internPath | string to number | done, same file |
| 0013bde0 | xrPathToString | | done, same file |
| 0013bec8 | xrGetSystem | head-mounted display only, id 1 | done, same file |
| 0013beec | xrGetSystemProperties | says "Oculus Quest2" | done, same file |
| 0013bf88 | xrEnumerateEnvironmentBlendModes | opaque | done, same file |
| 0013bfac | xrEnumerateViewConfigurations | stereo | done, same file |
| 0013bfd4 | xrGetViewConfigurationProperties | | done, same file |
| 0013bff8 | xrEnumerateViewConfigurationViews | picture size from the screen size | done, same file |
| 0013c168 | xrCreateSession | with inlined glStart and vkStart | done, 00135c38_session.cpp |
| 0013cbd8 | fn_0013cbd8_setState | state and event | done, same file |
| 0013cd04 | xrDestroySession | | done, same file |
| 0013d168 | xrBeginSession | | done, same file |
| 0013d1dc | xrEndSession | | done, same file |
| 0013d280 | xrRequestExitSession | also calls GameView.onEnded | done, same file |
| 0013d334 | fn_0013d334_callView | void method of GameView | done, same file |
| 0013d448 | xrEnumerateReferenceSpaces | | done, 0013d448_spaces.cpp |
| 0013d5b8 | xrCreateReferenceSpace | | done, same file |
| 0013d680 | xrGetReferenceSpaceBoundsRect | 2.5 m x 2.5 m | done, same file |
| 0013d6a0 | xrCreateActionSpace | | done, same file |
| 0013d760 | xrLocateSpace | with speed | done, same file |
| 0013dcb0 | fn_0013dcb0_spacePose | pose of a space in the world; rest place of the hands, finger pointing | done, same file |
| 0013ebac | | destructor of the map g_0017c880_motions | made by the compiler |
| 0013ebb4 | xrDestroySpace | | done, same file |
| 0013ebd0 | xrLocateViews | eyes and field of view | done, same file |
| 0013f174 | fn_0013f174_headPose | head from sensor, finger and neck model | done, same file |
| 0013f644 | xrEnumerateSwapchainFormats | | done, 0013f644_swapchains.cpp |
| 0013f6f8 | xrCreateSwapchain | with inlined glImages and vkImages | done, same file |
| 00140490 | xrDestroySwapchain | | done, same file |
| 00140724 | xrEnumerateSwapchainImages | | done, same file |
| 001407c4 | xrAcquireSwapchainImage | | done, same file |
| 001408f0 | xrWaitSwapchainImage | does nothing | done, same file |
| 001408f8 | xrReleaseSwapchainImage | | done, same file |
| 001409a0 | xrWaitFrame | frame rhythm | done, 00135c38_session.cpp |
| 00140bd8 | xrBeginFrame | | done, same file |
| 00140c74 | | `std::condition_variable_any::notify_all` | library (libc++) |

The range was searched for code without a `//@@` entry (targets of calls, `adr`, branches and relocations, and function
prologues). Only 00134ca8, 00134cf0, 00134cf4, 00134f54, 00134f5c and 0013ebac turned up, all listed above.

## Static initialisers
.init_array has 0016b2d4, 0016b908 (library) and 0014e76c. The last one makes the globals of this library; it lies in part 3's
range and is converted there.

## Embedded DEX
File address 3554c is the instruction that passes the DEX on. The data is at file address 1aaf8 (Ghidra 0011aaf8), 0x75c0 bytes,
"dex\n039", identical to `xr_1aaf8.dex` in the scratchpad, whose smali is in `sm_xr_1aaf8`. It is loaded with
`InMemoryDexClassLoader`, parent = class loader of the game's activity. Nothing is written to storage.
Class: `com.stormwiwormpi.metulas.vr.GameView`.

Natives registered from 00174a00 (functions in part 3):
nSurface `(Landroid/view/Surface;)V` 00149f74, nPause `(Z)V` 0014a080, nScreen `(IIIF)V` 0014a0dc, nLook `(FF)V` 0014a158,
nStick `(IFF)V` 0014a1cc, nAnalog `(IFF)V` 0014a234, nButtons `(I)V` 0014a2ac, nPoint `(ZFF)V` 0014a2e0,
nReach `(IFFFFF)V` 0014a340, nMode `(ZZ[F)V` 0014a454, nRecenter `()V` 0014a548, nPad `(Z)V` 0014a70c,
nMenu `(I)I` 0014a748, nHit `(FF)Z` 0014a768.

## Open questions
- Screen::lens1..lens5 (17c574..17c584): only stored here; xrEndFrame uses them.
- String tables: the numbers and names come from Ghidra's switch. All names that the 1.1.49 headers have match by number.
  20 result names and 127 structure names are newer than those headers, so they have only the binary as source.
- "1.1.59" as the header version of the original is taken from the constant in xrEnumerateReferenceSpaces.
