# libmetulas_xr.so, part 2: 00140cac up to 001445a0

Shared structures, globals and helpers come from `../part1/types.h`; `types.h` here only adds the compositor.

| Address | Name | Purpose | State |
|---|---|---|---|
| 00140cac | xrEndFrame | compositor: collects the layers, draws them with OpenGL ES or Vulkan, counts frames | done, tested |
| 00143d40 | xrCreateActionSet | makes an ActionSet | done, tested |
| 00143e6c | xrDestroyActionSet | returns success, frees nothing | done, tested |
| 00143e74 | xrCreateAction | makes an Action and adds it to its set | done, tested |
| 00144090 | xrDestroyAction | returns success, frees nothing | done, tested |
| 00144098 | xrSuggestInteractionProfileBindings | stores the suggested paths per profile in each Action | done, tested |

FUN_00140c74, just before this range, is library code (std::condition_variable_any::notify_all). There is no library function inside the range.

The disassembly was checked for code that Ghidra missed: the six functions and their exception cleanup fill the range without a gap,
and no pointer, relocation or branch from outside leads to another address in it.

## Stages of xrEndFrame

All of these are inlined in the binary. `fn_<address>` is the address where the stage starts. vkPipe, vkChain and vkShow are original names (from log lines).

| Range | Function | File |
|---|---|---|
| 00140cac..00140d08, 00141c5c..00141c90, 001439c4..00143b3c | xrEndFrame | 00140cac_end_frame.cpp |
| 00140d08..00141c5c | fn_00140d08_collectLayers | 00140d08_collect_layers.cpp |
| 00141c90..00142bc8 | fn_00141c90_vkShow | 00141c90_vk_show.cpp |
| 00142218..001425f8, 001422d0..0014238c, 001426fc..00142720 | fn_00142218_glShow | 00142218_gl_show.cpp |
| 00142260..001439b0 | fn_00142260_vkChain | 00142260_vk_chain.cpp |
| 00142f38..001432f4 | fn_00142f38_vkPipe (static) | 00142260_vk_chain.cpp |
| 00143b3c..00143d40 | exception cleanup, made by the compiler | not written |

Data: 001222fc (fragment) and 001247c4 (vertex) SPIR-V in 001222fc_shaders_spirv.cpp, copied word for word.

## Test

The original library and a build of these files ran side by side in an ARM64 emulator with the same random input and the same fake
Vulkan, EGL and GLES answers (errors included). All calls with their structures, all uniform blocks and the return values were compared:
600 runs of 6 frames (168828 events) for xrEndFrame and 150 runs for the action functions. No difference, the matrices are equal to the bit.
Not covered: continuing with a half made Vulkan chain (see below), action spaces for the hands, real drivers.

## Odd behaviour that was kept

- xrEndFrame does not check for a missing session (null read) and never looks at the session handle, displayTime or environmentBlendMode.
- Unknown layer types, depth swapchains and bad array indexes are dropped without an error.
- On the flat screen only the left view is drawn, and layers for the right eye only are not shown.
- Projection layers: rotation reprojection only, the position of the view is ignored.
- If vkChain fails after vkCreateSwapchainKHR the swapchain handle stays set. The next frame draws with what is there: a null pipeline or too few framebuffers.
- vkPipe stores the format before it starts, so a failed pipeline is not tried again for the same format. A failure of the second shader module leaks the first.
- "this queue cannot show pictures": the surface stays set, so a later try skips the check.
- After a failed vkQueueSubmit the fence of that slot is never signalled: 0.5 s wait and no picture each time that slot comes up (the slot number does not move on).
- Vulkan draws at most 48 entries (both eyes together); OpenGL ES has no limit.
- OpenGL ES: the fence sync is not deleted when eglMakeCurrent fails.
- xrSuggestInteractionProfileBindings accepts every path that starts with "/interaction_profiles/". A new suggestion clears only the actions it names.

## Linking

Names and types are those of `../part1/types.h` (part 3 uses the same file). In a trial link of all parts, all functions this part uses were
found in the other parts and nothing was defined twice. This part defines g_0017c8b0_rateTime, g_0017c8b8_rateCount and g_0017c930_pictureShown.
At that time no part defined these globals that this part also uses: g_0017c598_gl, g_0017c6e0_session, g_0017c8a0_window, g_0017c8a8_onPicture,
g_0017c908_windowGeneration.

## Open questions

None in the code. The names of the lens settings (lens1..lens5) are explained by the shader: distortion r^2, distortion r^4, scale, shift y, mask shape.
