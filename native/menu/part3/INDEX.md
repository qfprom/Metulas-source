# libmetulas_menu.so, part 3: 001396a4 up to 001435d0

| Address | Name | Purpose | State |
|---|---|---|---|
| 001396a4 | `xrEndFrame` | adds the Metulas menu, the FOV correction, colour filter, hands and room walls to the game's frame | converted, nine files |
| 00143314 | `fn_00143314_placeMenu` | places the menu in front of the head | converted, `00143314_place_menu.cpp` |

The disassembly of the range was searched for code without a `//@@` entry (prologues, `ret`): there is none. Only these
two functions exist here; 00143024..00143314 is exception clean-up of `xrEndFrame` and was not written out.

Shared structures, globals and the lookup of the real functions come from `../part1/types.h` and `../part1/globals.h`.
`001396a4_frame.h` adds the structures and globals that only this part needs (sizes with `static_assert`), helpers and
`FrameLocals`, the local variables that several stages use. The functions `m1396a4_*` are our division; in the binary they are all inside `xrEndFrame`.

| Stage | Addresses | File |
|---|---|---|
| entry, order, layer limit, call of the runtime | 001396a4..001397dc, 0013b3b0..0013b440, 0013be5c..0013c0cc, 00140b24..00141138 | `001396a4_xrEndFrame.cpp` |
| a: world scale and floor shift undone in the game's layers | 001397dc..0013a970 | `001396a4_a_world_scale.cpp` |
| b: time, easing, load detector, input, refresh rate, performance, colours, "steam" surface | 0013a970..0013b3b0 | `001396a4_b_time_settings.cpp` |
| c: swapchains | 0013b440..0013b9d8 | `001396a4_c_swapchains.cpp` |
| d: layer list, FOV, colour filter | 0013b9d8..0013be5c | `001396a4_d_layers_fov.cpp` |
| e: FOV warp, Vulkan and GLES | 0013bfa8..0013c0c0, 00141138..00143024 | `001396a4_e_fov_warp.cpp` |
| f: upload of changed panel rows | 0013c0cc..0013c5c8 | `001396a4_f_upload.cpp` |
| g: "live" picture, windows of menu style 6 | 0013c5c8..0013dcf8 | `001396a4_g_live_items.cpp` |
| h: panels, hands, input for the capture | 0013dcf8..0013effc | `001396a4_h_panels_capture.cpp` |
| i: room walls | 0013effc..00140b24 | `001396a4_i_room_walls.cpp` |

The compiler mixed the blocks of neighbouring stages, so the limits are approximate.

## Library code, not converted

`0017d66c` operator new, `00163950` / `0016397c` mutex lock and unlock, `00163c94` / `00163dc4` guards of static locals,
`0014e960`, `0015d478`, `0015fbac` vector length errors, `0015213c`, `0015f488`, `00149b50` deque, `0015f814`, `001585b0`
vector growth, `001603e8` unordered_map::find.

## Corrections of Ghidra

- `(int)(long)x` is `fcvtas` (round half away from zero), not a cut. `(int)(along / 0.2)` is `frinta`, `roundf`.
- Missing arguments: `fn_00131f08` (dt, time), `fn_0015eb2c` (x, y, z), `fn_00149588` (fourth float 1.0),
  `fn_001447a4` (fade first), `fn_0014ee2c` (position, rotation, scale 0.58, flag), `fn_00151a54` (six floats in, four out).

## Odd behaviour, kept

- Outside the room walls the whole layer list is replaced by the passthrough picture; without it only
  passthrough layers of the game stay, which mostly means an empty list.
- More than 16 layers: layers of the game that are not projections are removed first, without a message.
- Power saving sleeps up to 18 ms inside `xrEndFrame`; each Vulkan upload can wait 500 ms for its fence.
- Vulkan work goes to the game's own queue without a lock. A game that submits from another thread breaks the rule of Vulkan.
- The GLES warp changes the colour mask and the texture filters of the game and does not set them back. A bound
  `GL_PIXEL_UNPACK_BUFFER` is not looked at during uploads.
- The warp descriptor cache may be emptied between the left and the right eye; the left set is then invalid.
- A panel picture with a cut-out is always read from its upper left corner (`imageOf`).
- The layer limit uses positions of the game's list even after the walls replaced the list.

## Open questions

- Use of the swapchains `g_0019a308` (320 x 128) and `g_0019a340` (16 x 16): made here, used in another part.
- Values other than 2 of `g_001a4518.pointerState()` (`g_001a4530`), the callback of libmetulas_xr.so.
- Is the old global reference `LiveLayer::surface` released when the size of the live picture changes? Not in this part.
- Names that differ between parts: part 4 calls `WorldScale` / `LayerStore` of this part `ViewRecord` / `FrameLayers`.
  `SceneQuadFields` and `RoomWallsFields` are the full versions of `SceneQuad` and `RoomWalls`, which part 1 has as raw bytes.
- `001396a4_globals.cpp` defines the globals that `../part1/globals.cpp` lacks. If another part defines one of them too, one
  definition has to go. Part 1 defines `g_0018f4e0` as zero bytes, but the file has -1 in the field `panel` (+10).
