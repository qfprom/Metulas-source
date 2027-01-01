# libmetulas_menu.so, part 2: 00131f08 up to 001396a4

Ghidra address = file address + 0x100000. State "done" = read completely, doubtful places compared with disassembly.txt, syntax checked with NDK clang. Nothing was run.

| Address | Name | Purpose | File | State |
|---|---|---|---|---|
| 00131f08 | fn_00131f08_frameUpdate | menu work of one frame: input, animation, pointer, moving panels, messages to the app | 00131f08_frame_update.cpp and frame_*.cpp | done |
| 0013765c | xrCreateAction | guesses role and hand of a game action from its name | 0013765c_actions.cpp | done |
| 00137b64 | xrCreateActionSpace | remembers action, hand and offset of a game space | 0013765c_actions.cpp | done |
| 00137e0c | fn_00137e0c_isShimAction | is it one of the 31 actions of the layer | 0013765c_actions.cpp | done |
| 00137f40 | std::unordered_map destructor | library (libc++) | - | library |
| 00137f8c | xrDestroySpace | forgets the space, then the real call | 0013765c_actions.cpp | done |
| 001380e0 | xrGetActionStatePose | pose is active for a tracked bare hand, inactive for the detached controller | 001380e0_action_state.cpp | done |
| 00138340 | fn_00138340_bareHand | locked copy of one bare hand | 001380e0_action_state.cpp | done |
| 00138418 | xrGetCurrentInteractionProfile | reports a Touch controller for bare hands | 001380e0_action_state.cpp | done |
| 00138800 | xrEnumerateBoundSourcesForAction | reports the suggested bindings for bare hands | 001380e0_action_state.cpp | done |
| 00138a08 | xrGetActionStateBoolean | clicks from bare hands, nothing while the menu is open | 001380e0_action_state.cpp | done |
| 00138e40 | xrGetActionStateFloat | the same for float | 001380e0_action_state.cpp | done |
| 00139218 | std::unordered_map<uint64_t, float>::find | library (libc++) | - | library |
| 001392f0 | xrGetActionStateVector2f | the same for the stick | 001380e0_action_state.cpp | done |
| 001395a0 | xrWaitFrame | keeps the display time, updates the bare hands | 001380e0_action_state.cpp | done |

No hidden functions: the code from 00131f08 to 001396a4 has no gap. Every block that follows a return or jump and is not a branch target is the start of a function of this table or the unlock code of an exception.

## Stages of 00131f08

| Address | Stage | File |
|---|---|---|
| 00131f3c | requests, link with libmetulas_xr.so | 00131f08_frame_update.cpp |
| 001320c4 | menu button | 00131f08_frame_update.cpp |
| 001321b8 | animation of the panels | 00131f08_frame_update.cpp |
| 001323ec | strip above the active panel | 00131f08_frame_update.cpp |
| 00132c4c | menu closed: end | 00131f08_frame_update.cpp |
| 001325fc | controllers, bare hands | frame_controllers.cpp |
| 00132eac | hands drawn on the controllers | frame_controllers.cpp |
| 00133310 | B = back, hand that points | 00131f08_frame_update.cpp |
| 00133440 | windows of the SteamVR style menu, place of the right window | frame_scene.cpp |
| 001346f8 | vibration and start of a panel grab | frame_pointer.cpp |
| 00134c44 | panel let go | frame_panel_grab.cpp |
| 00134b00, 00135268, 00136508 | panel moves | frame_panel_grab.cpp |
| 00134de0 | ray against panels and windows, cursor | frame_pointer.cpp |
| 001357d0 | moving windows of the SteamVR style menu | frame_scene_grab.cpp |
| 00137300 | messages 3 and 0x12, copy for the render side | 00131f08_frame_update.cpp |

## Ghidra mistakes that were corrected

- 00151a54 gets two vectors and returns four floats; Ghidra shows no arguments and one result.
- 00151b88 gets the number of a single window in w1; lost at every call. Its result goes through a normal pointer in x0.
- The first call of 00151824 lost its factor (the trigger), g_001a4528 lost its argument (menu open).
- `fmaxf(aspect, 0.3f)` was missing at the right window (00134444).
- The offset of GameSpace and the packed fields of the two messages were shown at shifted addresses.

## Odd behaviour, kept

- Message with the windows: `count * 29` floats are read without comparing with the length of the vector.
- g_0019a878 is read without its mutex in stageReadControllers and resolveHand.
- xrGetCurrentInteractionProfile returns XR_SUCCESS for a bare hand even when the real call failed.
- "changed" of float and boolean compares with the last call, not with the last xrSyncActions; for the stick it means "not in the middle".
- xrWaitFrame moves the bare hands on by 1/72 s, whatever the frame rate is; 00131f08 calls the same update again.
- xrCreateAction reads up to 127 characters although actionName has 64.
- isActive keeps the value of the runtime while the menu is open; only values and "changed" become 0.
- The stick moves a grabbed panel by 2.2 cm per frame, and the fade of SceneState::laser is per frame too.
- stageRequests takes the head pose without testing its flags.

## Open questions

- SceneQuad f10 (at least 0.3 for the right window, probably opacity), f14 .. f1c, f48: only copied here.
- SceneState::laser: name from the calculation, use is in the render code. SceneState +0x08 is not used here.
- g_0019a7b8: hides ray and cursor; the reason is in another part.
- SceneGrab +0x03 is only cleared here.
- Names still different in other parts: part 5 calls fn_0014ee2c `setMenuAnchor` (parts 1, 2, 3: `setLayoutAnchor`), swaps aim and grip in ControllerState, g_001a4628 and g_001a4660 (g_0019a5f0 is made from met_aim, so +0x00, +0x04 and +0x1c are aim), and calls panel 1 keyboard (parts 1, 2: dock, 3 = keyboard).
