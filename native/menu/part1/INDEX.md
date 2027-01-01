# libmetulas_menu.so, part 1: start of the file up to 00131f08

Ghidra address = file address + 0x100000. State "done" = read completely, doubtful places compared with disassembly.txt, syntax checked with NDK clang. Nothing was run, except `_INIT_2` in an emulator for the start values of the globals.

| Address | Name | Purpose | File | State |
|---|---|---|---|---|
| _FINI_1, 00126bc0, 00126bc8, 00126bd0, 00126be4, 00126c00 | C runtime stubs | start and exit glue of the compiler | - | library |
| 00126c10 | destructor | hands object, base g_0018f7e0 | globals.cpp (comment) | compiler-made |
| 00126d24 | destructor | menu object, base g_0019a3b8 | globals.cpp (comment) | compiler-made |
| 00126f80 | destructor | g_001a4588 | globals.cpp (comment) | compiler-made |
| 00127000 | destructor | g_001a4998 | globals.cpp (comment) | compiler-made |
| 0012707c | destructor | g_0018f648 | globals.cpp (comment) | compiler-made |
| 00127080 | destructor | g_001a48a8, g_001a48d0 | globals.cpp (comment) | compiler-made |
| 001270b4 | destructor | g_0019d7dc | globals.cpp (comment) | compiler-made |
| 001270b8 | destructor | g_0018f4b8 | globals.cpp (comment) | compiler-made |
| 001270bc | destructor | g_001a4808[2] | globals.cpp (comment) | compiler-made |
| 00127118 | fn_00127118_destroyFrameMips | destructor of the array g_001a5608[9] (part 5) | globals.cpp | done |
| 0012748c | _INIT_2 | static initialiser of all globals | globals.cpp | done |
| 00128038 | destructor | g_001a4778 | globals.cpp (comment) | compiler-made |
| 00128080 | destructor | g_001a4c08 | globals.cpp (comment) | compiler-made |
| 00128134 | JNI_OnLoad | keeps the JavaVM, calls the one of the real library | jni_env.cpp | done |
| 001281ec | xrCreateSwapchain | makes colour images readable, remembers size and format | swapchains.cpp | done |
| 00128410 | xrDestroySwapchain | forgets them | swapchains.cpp | done |
| 001286c8 | std::unordered_map::find | library (libc++) | - | library |
| 001287a0 | xrEnumerateSwapchainImages | remembers the images | swapchains.cpp | done |
| 00128b80 | std::vector<VkImage>::resize | library (libc++) | - | library |
| 00128bac | xrAcquireSwapchainImage | remembers the index | swapchains.cpp | done |
| 00128d88 | xrReleaseSwapchainImage | remembers the finished image | swapchains.cpp | done |
| 00128f50 | xrInitializeLoaderKHR | keeps JavaVM and context | jni_env.cpp | done |
| 00129148 | fn_00129148_beginMetulasCall | marks this thread as Metulas during a runtime call | jni_env.cpp | done |
| 001293f0 | fn_001293f0_endMetulasCall | takes the mark away | jni_env.cpp | done |
| 00129464 | xrCreateInstance | adds extensions, up to four tries, sets everything up | instance.cpp | done |
| 0012a0b8 | fn_0012a0b8_addExtension | adds one extension if the runtime has it | instance.cpp | done |
| 0012a2c4 | fn_0012a2c4_destroyFovWarp | frees or forgets the field of view correction | reset.cpp | done |
| 0012a7b4 | fn_0012a7b4_resetState | start state for a new instance | reset.cpp | done |
| 0012ac70 | fn_0012ac70_createActions | the two action sets and 31 actions of the menu | actions.cpp | done |
| 0012b58c | fn_0012b58c_resetGuard | unique_ptr of the thread mark | jni_env.cpp | done |
| 0012b618 | xrDestroyInstance | stops the link, resets | instance.cpp | done |
| 0012b784 | xrCreateSession | graphics binding, spaces, hand trackers, link thread | session.cpp | done |
| 0012bc04 | fn_0012bc04_setStopping | starts or ends "the game is stopping" | session.cpp | done |
| 0012bc84 | fn_0012bc84_panelDefaults | sizes of the seven panels | session.cpp | done |
| 0012bf54 | fn_0012bf54_makeHandTrackers | own hand trackers | session.cpp | done |
| 0012c0f4 | fn_0012c0f4_linkThread | connection with the home app, all messages from it. Missing in ghidra.c | link.cpp | done |
| 0012e230 | xrDestroySession | frees, closes the menu | session.cpp | done |
| 0012e320 | xrPollEvent | session state, Meta button, made-up profile event | session.cpp | done |
| 0012e6d8 | fn_0012e6d8_updateBareHands | bare hands as controllers, left pinch opens the menu | bare_hands.cpp | done |
| 0012fe14 | fn_0012fe14_launchPackage | starts an app by package name | jni_env.cpp | done |
| 00130264 | fn_00130264_sendMenuOpened | message 2, "open" | session.cpp | done |
| 001302bc | fn_001302bc_startReturnThread | thread that brings the game back | session.cpp | done |
| 00130308 | fn_00130308_sendMessage | sends one message | session.cpp | done |
| 00130440 | xrSuggestInteractionProfileBindings | remembers the bindings of the game, adds ours | actions.cpp | done |
| 00130e58 | fn_00130e58_pathToString | lookup of xrPathToString | actions.cpp | done |
| 00130ed4 | fn_00130ed4_addBinding | lambda: one binding | actions.cpp | done |
| 00131018 | fn_00131018_addTouchBindings | bindings for a Touch controller | actions.cpp | done |
| 00131518 | xrAttachSessionActionSets | attaches our action sets too | actions.cpp | done |
| 00131acc | xrSyncActions | synchronises ours, runs the menu input | actions.cpp | done |

"Compiler-made" destructors contain only the destruction of std:: members. They come back when globals.cpp is compiled.

## Code that ghidra.c does not have

A search over all instructions from 00126bc0 to 00131f08 found: the link thread 0012c0f4 (8 KB), the destructors of the table, and 00127118. The rest without an entry is the clean-up code of exceptions (1283f8, 128680, 128b50, 129130, 129460, 12a028, 12a06c, 12b614, 12b76c, 12bbec, 12e088, 12e13c, 12e1c8, 12fd54, 1303f8, 130e0c, 131aa8, 131ee0). There is no shader text in this range.
Outside this range the same search reports blocks at 00143024 (752 bytes), 00149460 (296), 0014bc50 (316) and 0015ad94 (208). They were not looked at here; they may be clean-up code too.

## Ghidra mistakes that were corrected

- fn_0012e6d8 and fn_00131f08 have a second argument, the display time g_0019b798; lost at the calls in xrPollEvent and xrSyncActions.
- fn_0014ee2c gets position, rotation and scale in s0..s7; all lost in the link thread.
- vkDeviceWaitIdle and xrDestroySwapchain are shown without arguments (00128410, 0012a2c4).
- fn_00130e58 is shown as void but returns the function pointer.
- "asMetulas" is a static int (signature "I", SetStaticIntField).
- The names of the actions are shown as strings assigned to themselves.

## Odd behaviour, kept

- g_0019a750 (home app verified) is never cleared. After one right answer every later connection counts as verified.
- Messages 0a to 0f, 10 and 11 need no verification. One of them (0c) closes the game.
- After a second or third try in xrCreateInstance the flags for refresh rate and performance stay set although those extensions were not asked for.
- xrDestroySession keeps the hand trackers, so a second session of the same instance gets no new ones.
- The left pinch does not set g_0019a720, the Meta button does. A late state message of the home app can therefore undo the pinch.
- xrReleaseSwapchainImage takes the newest acquired image as the released one.
- g_0019aa18 is only ever set to 0.
- fn_0012e6d8 holds g_0019a850 during the calls of the runtime and while sending.

## Names

The other parts had published their headers before types.h of this part was there, so the names here follow theirs, not the other way round. types.h repeats structures of theirs with the same layout: do not include two of them in one file. Parts 3 and 4 use members of g_001a4c08, g_001a4998 and g_0019a810 as single globals.

## Open questions

- CaptureVk +20: taken as 64 bit format.
- g_001a45d8: element type taken from part 2.
- Return type of metulasMenuLink: not used by the caller.
- bare_hands.cpp: same formulas, but the order of the float additions is not guaranteed to the last bit.
