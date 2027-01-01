# libmetulas_menu.so, part 5: 0014dab8 to the end

415 functions of ghidra.c. "shim" is the address of the same function in the older loader build (see SHIM.md), without the 0x100000 of Ghidra.

## Where the author's code ends

- The author's own code ends with `0015ed88`.
- `0015efa8`..`00162080` are templates of libc++ that the compiler made for the author's types.
- `00162258` to the end comes from the static libraries of NDK 27.2.12479018: libc++_static.a, libc++abi.a (with the demangler), libunwind.a and the compiler-rt builtins.
- This was measured, not assumed: all functions of these archives were compared with .text, with the relocated instructions masked. 349 places match with 8 or more words; the first is `00162258`, the last `00183100`; none lies before `0015efa8`.
- The unwind table (.eh_frame) has no function in this range that ghidra.c misses, and no code bytes lie between the functions.

## Files

| File | Contents |
|---|---|
| types.h, globals.h | structures and globals in addition to part1/types.h and part1/globals.h |
| mathx.h | vector helpers, inlined everywhere in the binary |
| runtime_load.cpp | loading of the real runtime |
| layout_panels.cpp | places of the menu panels |
| poses_input.cpp | poses, menu toggle, vibration, ray |
| messages_jni.cpp | messages, threads, intents, Android surfaces |
| layers_copy.cpp | scaled layer structures |
| capture_gl.cpp, capture_queue.cpp, capture_worker.cpp, capture_raster.cpp | recording and casting |
| vulkan_shared.h, vulkan_transfer.cpp | Vulkan upload and read-back |
| warp_programs.cpp | programs for the field of view correction, swapchain helper |
| warp_capture_shaders.h | GLSL texts and SPIR-V, byte for byte |
| meshes_walls.cpp | hand tubes, controller matrix, walls, passthrough |
| SHIM.md | comparison with the older loader build |

## The author's functions

| Address | Name | Bytes | Shim | Purpose | File | State |
|---|---|---|---|---|---|---|
| 0014dab8 | `fn_0014dab8_loadRuntime` | 2180 | 5ced0 | opens the real OpenXR runtime once, reads METULAS_GAME_WALLS | runtime_load.cpp | converted |
| 0014e4ac | `fn_0014e4ac_headsetRuntimePath` | 1056 | - | path of the headset's own runtime from the active_runtime JSON files | runtime_load.cpp | converted |
| 0014ea28 | `fn_0014ea28_watchForBypass` | 704 | 5d660 | thread: ends a game that loaded its own OpenXR loader | runtime_load.cpp | converted |
| 0014ed10 | `fn_0014ed10_findOtherLoader` | 124 | 5d9f4 | dl_iterate_phdr callback of it | runtime_load.cpp | converted |
| 0014ed8c | `fn_0014ed8c_graceThread` | 160 | 4bbc8 | thread: 1.2 s after a stop request close the menu and the link | runtime_load.cpp | converted |
| 0014ee2c | `fn_0014ee2c_setLayoutAnchor` | 984 | 4bc68 | sets the anchor, places the keyboard, then all panels | layout_panels.cpp | converted |
| 0014f204 | `fn_0014f204_layoutPanels` | 2948 | 4c020 | places main window, dock and side windows | layout_panels.cpp | converted |
| 0014ff60 | `fn_0014ff60_liveRequest` | 100 | 4cd2c | message 21: place of the live picture | messages_jni.cpp | converted |
| 0014ffc4 | `fn_0014ffc4_externalPicture` | 304 | 4cd90 | message 22: picture of a window | messages_jni.cpp | converted |
| 001500f4 | `fn_001500f4_startIntentUri` | 580 | 4cec0 | message 16: starts an intent URI | messages_jni.cpp | converted |
| 001503cc | `fn_001503cc_startFinishThread` | 76 | 4d198 | message 0c: starts the next one | messages_jni.cpp | converted |
| 0015049c | `fn_0015049c_placePanel` | 444 | 4d3cc | lambda: writes one panel place, or the place chosen by the user | layout_panels.cpp | converted |
| 00150658 | `fn_00150658_dockTilt` | 548 | 4d588 | tilt of the dock | layout_panels.cpp | converted |
| 00150bc8 | `fn_00150bc8_finishThread` | 68 | 4db0c | thread: back to the home app, _exit | messages_jni.cpp | converted |
| 00150d2c | `fn_00150d2c_sendHeadAndHands` | 1540 | 4dc70 | message 1e: head, hands and moved window | poses_input.cpp | converted |
| 00151330 | `fn_00151330_returnToGameThread` | 268 | 4e234 | thread: brings the game back to the front | messages_jni.cpp | converted |
| 00151450 | `fn_00151450_addBinding` | 324 | 4e354 | lambda: adds one suggested binding | poses_input.cpp | converted |
| 00151594 | `fn_00151594_toggleMenu` | 368 | 4e498 | opens or closes the menu | poses_input.cpp | converted |
| 00151704 | `fn_00151704_vibrate` | 288 | 4e5fc | vibration | poses_input.cpp | converted |
| 00151824 | `fn_00151824_blendHandPose` | 256 | 4eb80 | blends joints of two hand poses | poses_input.cpp | converted |
| 00151a54 | `fn_00151a54_quatFromAxes` | 308 | 4edb0 | rotation from two axes | poses_input.cpp | converted |
| 00151b88 | `fn_00151b88_hitScene` | 1460 | 4eee4 | ray against the SteamVR style windows | poses_input.cpp | converted |
| 00152300 | `fn_00152300_copyLayerChain` | 552 | 4f65c | scaled copy of depth and space warp structures (recursive) | layers_copy.cpp | converted |
| 00156abc | `fn_00156abc_createSurfaceSwapchain` | 472 | 53e18 | swapchain with an Android surface | messages_jni.cpp | converted |
| 00156c94 | `fn_00156c94_steamSurfaceThread` | 396 | 53fe4 | thread: hands over the "steam" surface | messages_jni.cpp | converted |
| 00156e20 | `fn_00156e20_sendSurface` | 1012 | 54170 | sends a surface to the content provider of the home app | messages_jni.cpp | converted |
| 00157284 | `fn_00157284_cropPixels` | 200 | 545d4 | lambda: crop in pixels | capture_gl.cpp | converted |
| 0015734c | `fn_0015734c_readVkImage` | 1768 | 5469c | scales and reads back a Vulkan picture | vulkan_transfer.cpp | converted |
| 00157a34 | `fn_00157a34_queueCapture` | 1388 | 54d84 | gives a picture to the capture thread | capture_queue.cpp | converted |
| 00157fa0 | `fn_00157fa0_cropScene` | 316 | 552f0 | lambda: scene with cut fields of view | capture_queue.cpp | converted |
| 001580dc | `fn_001580dc_leaveGameThread` | 76 | 5542c | starts the next one | messages_jni.cpp | converted |
| 00158128 | `fn_00158128_initCaptureGl` | 524 | 55478 | GL programs for recording | capture_gl.cpp | converted |
| 00158334 | `fn_00158334_drawGamePicture` | 636 | 55684 | lambda: draws the game picture into a texture | capture_gl.cpp | converted |
| 0015880c | `fn_0015880c_initVulkanUpload` | 1212 | 55b5c | staging buffer, command buffer and fence | vulkan_transfer.cpp | converted |
| 00158cc8 | `fn_00158cc8_captureWorker` | 8604 | 56018 | capture thread: paints the menu on the CPU and sends the frame | capture_worker.cpp | converted |
| 0015aef0 | `fn_0015aef0_drawQuad` | 2848 | 58240 | software rasteriser for one textured rectangle | capture_raster.cpp | converted |
| 0015bb9c | `fn_0015bb9c_leaveThread` | 60 | 58eec | thread: back to the home app, game stays | messages_jni.cpp | converted |
| 0015bcf0 | `fn_0015bcf0_linkProgram` | 292 | 59040 | compiles and links a GL program | warp_programs.cpp | converted |
| 0015be14 | `fn_0015be14_makeSwapchain` | 744 | 59164 | lambda: creates one swapchain and lists its images | warp_programs.cpp | converted |
| 0015c0fc | `fn_0015c0fc_initWarpGles` | 688 | 5944c | GL programs for the field of view correction | warp_programs.cpp | converted |
| 0015c3ac | `fn_0015c3ac_initWarpVulkan` | 2488 | 596fc | Vulkan pipelines, views and framebuffers for it | warp_programs.cpp | converted |
| 0015cd64 | `fn_0015cd64_createShaderModule` | 92 | 5a0b4 | shader module | warp_programs.cpp | converted |
| 0015cdc0 | `fn_0015cdc0_createPipeline` | 464 | 5a110 | graphics pipeline | warp_programs.cpp | converted |
| 0015d48c | `fn_0015d48c_uploadVkImage` | 656 | 5ab40 | uploads a picture into a Vulkan image | vulkan_transfer.cpp | converted |
| 0015d71c | `fn_0015d71c_liveSurfaceThread` | 256 | 5add0 | thread: hands over the "live" surface | messages_jni.cpp | converted |
| 0015d81c | `fn_0015d81c_addTube` | 3340 | 5aed0 | lambda: tube between two joints | meshes_walls.cpp | converted |
| 0015e550 | `fn_0015e550_controllerMatrix` | 952 | 5bc04 | matrix of the controller model | meshes_walls.cpp | converted |
| 0015e908 | `fn_0015e908_aboutPivot` | 548 | 5bfbc | matrix: turn about a point | meshes_walls.cpp | converted |
| 0015eb2c | `fn_0015eb2c_circleAroundHead` | 604 | 5c1e0 | circle of walls around the head | meshes_walls.cpp | converted |
| 0015ed88 | `fn_0015ed88_passthrough` | 544 | 5c43c | room view (passthrough) on or off | meshes_walls.cpp | converted |

## One template: std::deque::__add_back_capacity

The functions of nearly the same size between `00152528` and `00156930` are eight instances of one libc++ template, each with two helpers. Their text is identical except for the numbers below. The source only says `deque.push_back(...)`; the deques are the members of `LayerStore`.

| Capacity function | push_back helper | push_front helper | Element | Element size | Per block | Block size | Destructor |
|---|---|---|---|---|---|---|---|
| 00152528 | 00152ac4 | 00152c4c | `XrCompositionLayerProjection` | 0x30 | 85 | 0xff0 | 0015f634 |
| 00152dd8 | 00153374 | 001534fc | `vector<XrCompositionLayerProjectionView>` | 0x18 | 170 | 0xff0 | 0015f488 |
| 0015369c | 00153c38 | 00153dc0 | `XrCompositionLayerDepthInfoKHR` | 0x40 | 64 | 0x1000 | 0015f3b8 |
| 00153f4c | 001544e8 | 00154670 | `XrCompositionLayerSpaceWarpInfoFB` | 0x88 | 30 | 0xff0 | 0015f2e8 |
| 001547fc | 00154d98 | 00154f20 | `XrCompositionLayerQuad` | 0x70 | 36 | 0xfc0 | 0015f218 |
| 001550ac | 00155648 | 001557d0 | `XrCompositionLayerCylinderKHR` | 0x70 | 36 | 0xfc0 | 0015f148 |
| 0015595c | 00155ef8 | 00156080 | `XrCompositionLayerEquirectKHR` | 0x78 | 34 | 0xff0 | 0015f078 |
| 0015620c | 001567a8 | 00156930 | `XrCompositionLayerEquirect2KHR` | 0x78 | 34 | 0xff0 | 0015efa8 |

## Templates and small library pieces among the author's code (not converted)

| Address | Library function | State |
|---|---|---|
| 0014e33c | `std::string(const char*)` | library |
| 0014e3d8 | `std::string(const string&, pos, n)` | library |
| 0014e8cc | `string::__throw_length_error` | library |
| 0014e8e0 | `std::__throw_length_error` | library |
| 0014e930 | `std::length_error(const char*)` | library |
| 0014e960 | `std::__throw_bad_array_new_length` | library |
| 0014e994 | `string::__throw_out_of_range` | library |
| 0014e9a8 | `std::__throw_out_of_range` | library |
| 0014e9f8 | `std::out_of_range(const char*)` | library |
| 0014ece8 | `vector::__throw_length_error` | library |
| 0014ecfc | `vector::__throw_length_error` | library |
| 0014fd88 | `vector<uint8_t>::resize(n, value)` | library |
| 00150338 | `string::__init(const char*, size_t)` | library |
| 00150418 | `JNIEnv::CallStaticObjectMethod` | library |
| 00150488 | `vector::__throw_length_error` | library |
| 0015087c | `vector<4 bytes>::__append` | library |
| 00150a38 | `vector<uint8_t>::__assign_with_size` | library |
| 00150b58 | `JNIEnv::CallVoidMethod` | library |
| 00150c0c | `vector<uint8_t>::__assign_with_size` | library |
| 0015143c | `vector::__throw_length_error` | library |
| 00151924 | `vector<4 bytes>::__assign_with_size; Ghidra glues 00151a54 to its error path` | library |
| 0015213c | `deque<vector<ProjectionView>>::emplace_back(first, last)` | library |
| 00152528 | `deque<XrCompositionLayerProjection>::__add_back_capacity` | library |
| 00152ac4 | `__split_buffer::push_back of it` | library |
| 00152c4c | `__split_buffer::push_front of it` | library |
| 00152dd8 | `deque<vector<XrCompositionLayerProjectionView>>::__add_back_capacity` | library |
| 00153374 | `__split_buffer::push_back of it` | library |
| 001534fc | `__split_buffer::push_front of it` | library |
| 00153688 | `vector::__throw_length_error` | library |
| 0015369c | `deque<XrCompositionLayerDepthInfoKHR>::__add_back_capacity` | library |
| 00153c38 | `__split_buffer::push_back of it` | library |
| 00153dc0 | `__split_buffer::push_front of it` | library |
| 00153f4c | `deque<XrCompositionLayerSpaceWarpInfoFB>::__add_back_capacity` | library |
| 001544e8 | `__split_buffer::push_back of it` | library |
| 00154670 | `__split_buffer::push_front of it` | library |
| 001547fc | `deque<XrCompositionLayerQuad>::__add_back_capacity` | library |
| 00154d98 | `__split_buffer::push_back of it` | library |
| 00154f20 | `__split_buffer::push_front of it` | library |
| 001550ac | `deque<XrCompositionLayerCylinderKHR>::__add_back_capacity` | library |
| 00155648 | `__split_buffer::push_back of it` | library |
| 001557d0 | `__split_buffer::push_front of it` | library |
| 0015595c | `deque<XrCompositionLayerEquirectKHR>::__add_back_capacity` | library |
| 00155ef8 | `__split_buffer::push_back of it` | library |
| 00156080 | `__split_buffer::push_front of it` | library |
| 0015620c | `deque<XrCompositionLayerEquirect2KHR>::__add_back_capacity` | library |
| 001567a8 | `__split_buffer::push_back of it` | library |
| 00156930 | `__split_buffer::push_front of it` | library |
| 00157214 | `JNIEnv::NewObject` | library |
| 001585b0 | `vector<uint8_t>::resize(n)` | library |
| 00158784 | `CaptureScene::operator=(CaptureScene&&), made by the compiler` | library |
| 0015ae64 | `unique_ptr destructor (std::thread argument tuple)` | library |
| 0015aeb4 | `unique_ptr<__thread_struct> destructor` | library |
| 0015ba10 | `vector<CaptureWindow>::__assign_with_size` | library |
| 0015bb74 | `vector::__throw_length_error` | library |
| 0015bb88 | `vector::__throw_length_error` | library |
| 0015bbd8 | `vector<uint8_t>::__assign_with_size` | library |
| 0015cf90 | `vector<VkImageView or VkFramebuffer>::resize` | library |
| 0015cfbc | `vector<VkImageView or VkFramebuffer>::resize` | library |
| 0015cfe8 | `vector<8 bytes>::__append` | library |
| 0015d21c | `vector::__throw_length_error` | library |
| 0015d230 | `vector<8 bytes>::__append` | library |
| 0015d464 | `vector::__throw_length_error` | library |
| 0015d478 | `vector::__throw_length_error` | library |
| 0015e528 | `vector::__throw_length_error` | library |
| 0015e53c | `vector::__throw_length_error` | library |
| 0015efa8 | `deque<XrCompositionLayerEquirect2KHR> destructor` | library |
| 0015f078 | `deque<XrCompositionLayerEquirectKHR> destructor` | library |
| 0015f148 | `deque<XrCompositionLayerCylinderKHR> destructor` | library |
| 0015f218 | `deque<XrCompositionLayerQuad> destructor` | library |
| 0015f2e8 | `deque<XrCompositionLayerSpaceWarpInfoFB> destructor` | library |
| 0015f3b8 | `deque<XrCompositionLayerDepthInfoKHR> destructor` | library |
| 0015f488 | `deque<vector<XrCompositionLayerProjectionView>> destructor` | library |
| 0015f634 | `deque<XrCompositionLayerProjection> destructor` | library |
| 0015f704 | `unordered_map<XrSpace, GameSpace>::find` | library |
| 0015f814 | `vector<4 bytes>::__append` | library |
| 0015f9d0 | `vector::__throw_length_error` | library |
| 0015f9e4 | `vector<8 bytes>::__append` | library |
| 0015fb98 | `vector::__throw_length_error` | library |
| 0015fbac | `vector::__throw_length_error` | library |
| 0015fbc0 | `unordered_map<XrSwapchain, GameSwapchain>: insert` | library |
| 0015ff18 | `its node holder destructor` | library |
| 0015ff74 | `its rehash` | library |
| 0016014c | `unordered_map<XrSwapchain, GameSwapchain>::erase(key)` | library |
| 001602a0 | `its remove(node)` | library |
| 001603d4 | `vector::__throw_length_error` | library |
| 001603e8 | `unordered_map<XrAction, GameAction>::find` | library |
| 001604f8 | `unordered_map<XrAction, GameAction>: insert` | library |
| 00160864 | `its rehash` | library |
| 00160a3c | `vector::__throw_length_error` | library |
| 00160a50 | `vector::__throw_length_error` | library |
| 00160a64 | `unordered_map<XrSpace, GameSpace>: insert` | library |
| 00160de4 | `its rehash` | library |
| 00160fbc | `its remove(node)` | library |
| 001610f0 | `g_001a45d8 (key XrSpace)::erase(key)` | library |
| 0016120c | `its remove(node)` | library |
| 00161340 | `unordered_map<uint64_t, uint8_t> g_0019aac0: insert` | library |
| 00161670 | `its rehash` | library |
| 00161848 | `unordered_map<uint64_t, float> g_0019aa98: insert` | library |
| 00161b78 | `its rehash` | library |
| 00161d50 | `g_001a45d8 (key XrSpace): insert` | library |
| 00162080 | `its rehash` | library |

The names of the instances come from the callers and the element sizes.

## Library functions from 00162258 to the end (not converted)

A `?` means that several functions of the archives have exactly the same code, so the name may be the one of a sibling.

| Address | Library function | Archive |
|---|---|---|
| 00162258 | `std::__ndk1::__next_prime(unsigned long)` ? | libc++_static.a |
| 00162978 | std::__throw_overflow_error or a sibling ? | libc++_static.a |
| 001629cc | constructor of that exception ? | libc++_static.a |
| 00162a04 | std::logic_error(const char*) or a sibling ? | libc++_static.a |
| 00162a8c | `std::runtime_error::runtime_error(std::__ndk1::basic_string<char, std::__ndk1::char_traits<char>, std::__ndk1::allocator<char>> const&)` ? | libc++_static.a |
| 00162b20 | `std::runtime_error::runtime_error(char const*)` ? | libc++_static.a |
| 00162ba8 | `std::__ndk1::basic_string<char, std::__ndk1::char_traits<char>, std::__ndk1::allocator<char>>::__assign_external(char const*, unsigned long)` | libc++_static.a |
| 00162cd8 | `std::__ndk1::basic_string<char, std::__ndk1::char_traits<char>, std::__ndk1::allocator<char>>::append(char const*, unsigned long)` | libc++_static.a |
| 00162e60 | `std::__ndk1::basic_string<char, std::__ndk1::char_traits<char>, std::__ndk1::allocator<char>>::rfind(char, unsigned long) const` | libc++_static.a |
| 00162eb8 | `std::__ndk1::basic_string<wchar_t, std::__ndk1::char_traits<wchar_t>, std::__ndk1::allocator<wchar_t>>::__assign_external(wchar_t const*)` ? | libc++_static.a |
| 00162ef4 | `std::__ndk1::basic_string<char, std::__ndk1::char_traits<char>, std::__ndk1::allocator<char>>::operator=(std::__ndk1::basic_string<char, std::__ndk...` | libc++_static.a |
| 00163114 | `std::__ndk1::basic_string<wchar_t, std::__ndk1::char_traits<wchar_t>, std::__ndk1::allocator<wchar_t>>::__assign_external(wchar_t const*)` ? | libc++_static.a |
| 00163150 | `std::__ndk1::__do_message::message(int) const` | libc++_static.a |
| 00163440 | `std::__ndk1::iostream_category()` ? | libc++_static.a |
| 001634a0 | `std::__ndk1::(anonymous namespace)::make_error_str(std::__ndk1::error_code const&, std::__ndk1::basic_string<char, std::__ndk1::char_traits<char>, ...` | libc++_static.a |
| 00163594 | `std::__ndk1::system_error::system_error(std::__ndk1::error_code, char const*)` ? | libc++_static.a |
| 001636ec | `std::type_info::~type_info()` ? | libc++abi.a |
| 00163718 | `std::__ndk1::__throw_system_error(int, char const*)` | libc++_static.a |
| 00163748 | `std::__ndk1::__throw_system_error[abi:ne180000](std::__ndk1::error_code, char const*)` | libc++_static.a |
| 001637b0 | `std::type_info::~type_info()` ? | libc++abi.a |
| 001637dc | `std::type_info::~type_info()` ? | libc++abi.a |
| 00163808 | `demangle(char const*)::$_1::__invoke(char const*)` ? | libc++abi.a |
| 00163810 | `std::__ndk1::error_category::default_error_condition(int) const` | libc++_static.a |
| 00163824 | `std::__ndk1::error_category::equivalent(int, std::__ndk1::error_condition const&) const` | libc++_static.a |
| 00163868 | `std::__ndk1::error_category::equivalent(std::__ndk1::error_code const&, int) const` | libc++_static.a |
| 00163884 | `std::__ndk1::mutex::~mutex()` ? | libc++_static.a |
| 001638a4 | `std::__ndk1::mutex::~mutex()` ? | libc++_static.a |
| 001638c4 | `std::__ndk1::mutex::~mutex()` ? | libc++_static.a |
| 001638e4 | `std::__ndk1::condition_variable::wait(std::__ndk1::unique_lock<std::__ndk1::mutex>&)` ? | libc++_static.a |
| 00163930 | `std::__ndk1::mutex::~mutex()` ? | libc++_static.a |
| 00163950 | `std::__ndk1::mutex::lock()` ? | libc++_static.a |
| 0016397c | `std::__ndk1::mutex::~mutex()` ? | libc++_static.a |
| 0016399c | `std::__ndk1::thread::~thread()` ? | libc++_static.a |
| 001639bc | `std::__ndk1::thread::detach()` | libc++_static.a |
| 00163a04 | `std::__ndk1::__thread_local_data()` | libc++_static.a |
| 00163a98 | `std::__ndk1::__thread_specific_ptr<std::__ndk1::__thread_struct>::__thread_specific_ptr()` ? | libc++_static.a |
| 00163acc | `std::__ndk1::__thread_struct_imp::~__thread_struct_imp()` ? | libc++_static.a |
| 00163b98 | `std::__ndk1::__thread_struct::__thread_struct()` ? | libc++_static.a |
| 00163bd4 | `std::__ndk1::__thread_struct::~__thread_struct()` ? | libc++_static.a |
| 00163c18 | `std::__ndk1::__thread_specific_ptr<std::__ndk1::__thread_struct>::__at_thread_exit(void*)` | libc++_static.a |
| 00163c50 | `std::__ndk1::__assoc_sub_state::__make_ready()` | libc++_static.a |
| 00163c94 | `__cxa_guard_acquire` | libc++abi.a |
| 00163dc4 | `__cxa_guard_release` | libc++abi.a |
| 00163e6c | `__cxa_guard_abort` | libc++abi.a |
| 00163f08 | `__cxxabiv1::(anonymous namespace)::InitByteGlobalMutex<__cxxabiv1::(anonymous namespace)::LibcppMutex, __cxxabiv1::(anonymous namespace)::LibcppCon...` | libc++abi.a |
| 00163f50 | `std::get_new_handler()` ? | libc++abi.a |
| 00163f64 | `std::terminate()` | libc++abi.a |
| 00163fa4 | `std::get_new_handler()` ? | libc++abi.a |
| 00163fb8 | `std::__unexpected(void (*)())` ? | libc++abi.a |
| 00163fe8 | `std::get_new_handler()` ? | libc++abi.a |
| 00163ffc | `demangling_terminate_handler()` | libc++abi.a |
| 00164170 | `demangle(char const*)::$_1::__invoke(char const*)` ? | libc++abi.a |
| 00164178 | `__cxa_get_globals_fast` ? | libc++abi.a |
| 0016419c | `__cxa_get_globals_fast` ? | libc++abi.a |
| 001641c0 | `demangle(char const*)::$_1::__invoke(char const*)` ? | libc++abi.a |
| 001641c8 | `std::bad_alloc::bad_alloc()` ? | libc++abi.a |
| 001641e0 | `std::type_info::~type_info()` ? | libc++abi.a |
| 0016420c | UNSURE: short library piece, no match | not in the archives under this form |
| 0016421c | `std::bad_alloc::bad_alloc()` ? | libc++abi.a |
| 00164234 | `std::type_info::~type_info()` ? | libc++abi.a |
| 00164260 | UNSURE: short library piece, no match | not in the archives under this form |
| 00164270 | `std::invalid_argument::~invalid_argument()` ? | libc++abi.a |
| 001642dc | `std::type_info::~type_info()` ? | libc++abi.a |
| 00164308 | `std::runtime_error::what() const` ? | libc++abi.a |
| 00164314 | `std::invalid_argument::~invalid_argument()` ? | libc++abi.a |
| 00164380 | `std::type_info::~type_info()` ? | libc++abi.a |
| 001643ac | `std::runtime_error::what() const` ? | libc++abi.a |
| 001643b8 | `std::type_info::~type_info()` ? | libc++abi.a |
| 0016443c | `abort_message` | libc++abi.a |
| 001645b0 | `__cxxabiv1::__class_type_info::can_catch(__cxxabiv1::__shim_type_info const*, void*&) const` | libc++abi.a |
| 00164670 | `__dynamic_cast` | libc++abi.a |
| 00164858 | `__cxxabiv1::__class_type_info::has_unambiguous_public_base(__cxxabiv1::__dynamic_cast_info*, void*, int) const` | libc++abi.a |
| 001648cc | `__cxxabiv1::__si_class_type_info::has_unambiguous_public_base(__cxxabiv1::__dynamic_cast_info*, void*, int) const` | libc++abi.a |
| 0016494c | `__cxxabiv1::__si_class_type_info::search_below_dst(__cxxabiv1::__dynamic_cast_info*, void const*, int, bool) const` | libc++abi.a |
| 00164f08 | `demangle(char const*)::$_1::__invoke(char const*)` ? | libc++abi.a |
| 00164f10 | `__cxa_demangle` | libc++abi.a |
| 00165508 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 001655d8 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 00165660 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 00166138 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 001661c4 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00166278 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 001675fc | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 001677b0 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 00167ef4 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 00168268 | `(anonymous namespace)::itanium_demangle::PODSmallVector<(anonymous namespace)::itanium_demangle::PODSmallVector<(anonymous namespace)::itanium_dema...` ? | libc++abi.a |
| 00168340 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 001683e0 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0016853c | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00168630 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 00168814 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 001688c4 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00168974 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00168a24 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00168ad4 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00168b84 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 00168d34 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00168de4 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00168e8c | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00168f3c | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00168fec | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00169098 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00169148 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 001695d0 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0016978c | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` ? | libc++abi.a |
| 0016982c | `(anonymous namespace)::itanium_demangle::NameType::printLeft((anonymous namespace)::itanium_demangle::OutputBuffer&) const` | libc++abi.a |
| 00169a04 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 00169b84 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0016a120 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016a1c8 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0016a598 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0016a6dc | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0016a9b8 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0016af98 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` ? | libc++abi.a |
| 0016b038 | `(anonymous namespace)::itanium_demangle::PODSmallVector<(anonymous namespace)::itanium_demangle::PODSmallVector<(anonymous namespace)::itanium_dema...` ? | libc++abi.a |
| 0016b110 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` ? | libc++abi.a |
| 0016b1b8 | `(anonymous namespace)::itanium_demangle::ForwardTemplateReference::hasRHSComponentSlow((anonymous namespace)::itanium_demangle::OutputBuffer&) const` | libc++abi.a |
| 0016b4c4 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0016c8d4 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016c994 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016ca50 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016cb1c | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016cc10 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016ccd0 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016cd90 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016ce58 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016cf20 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0016de08 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0016e1c4 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0016e458 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016e4fc | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0016e678 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016e738 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0016ec40 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0016efb0 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016f050 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016f0f0 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016f1a4 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016f240 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016f2ec | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` ? | libc++abi.a |
| 0016f394 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016f434 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0016f9e0 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016faac | `(anonymous namespace)::itanium_demangle::BinaryExpr::printLeft((anonymous namespace)::itanium_demangle::OutputBuffer&) const` | libc++abi.a |
| 0016fd84 | `(anonymous namespace)::itanium_demangle::Node::printAsOperand((anonymous namespace)::itanium_demangle::OutputBuffer&, (anonymous namespace)::itaniu...` | libc++abi.a |
| 0016fef0 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0016ffb0 | `(anonymous namespace)::itanium_demangle::PrefixExpr::printLeft((anonymous namespace)::itanium_demangle::OutputBuffer&) const` | libc++abi.a |
| 00171374 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 001714c0 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00171564 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00171604 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` ? | libc++abi.a |
| 001716ac | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 00171e08 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00171ea8 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00171f54 | `(anonymous namespace)::itanium_demangle::IntegerLiteral::printLeft((anonymous namespace)::itanium_demangle::OutputBuffer&) const` | libc++abi.a |
| 00172a9c | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 00172bc4 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 001730c4 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 001731a4 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` ? | libc++abi.a |
| 00173220 | `(anonymous namespace)::itanium_demangle::UnnamedTypeName::printLeft((anonymous namespace)::itanium_demangle::OutputBuffer&) const` | libc++abi.a |
| 00173370 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 001734c0 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00174010 | `(anonymous namespace)::itanium_demangle::ClosureTypeName::printDeclarator((anonymous namespace)::itanium_demangle::OutputBuffer&) const` | libc++abi.a |
| 00174840 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 001748e0 | `(anonymous namespace)::itanium_demangle::FunctionParam::printLeft((anonymous namespace)::itanium_demangle::OutputBuffer&) const` | libc++abi.a |
| 00174dbc | `(anonymous namespace)::itanium_demangle::FoldExpr::printLeft((anonymous namespace)::itanium_demangle::OutputBuffer&) const::'lambda'()::operator()(...` | libc++abi.a |
| 00174edc | `(anonymous namespace)::itanium_demangle::ParameterPackExpansion::printLeft((anonymous namespace)::itanium_demangle::OutputBuffer&) const` | libc++abi.a |
| 0017692c | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 00176ab0 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 00176b88 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 00176dbc | `(anonymous namespace)::itanium_demangle::LocalName::printLeft((anonymous namespace)::itanium_demangle::OutputBuffer&) const` ? | libc++abi.a |
| 00176edc | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 001775e0 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 00177760 | `(anonymous namespace)::itanium_demangle::SpecialSubstitution::printLeft((anonymous namespace)::itanium_demangle::OutputBuffer&) const` | libc++abi.a |
| 00177fc0 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 00178080 | `(anonymous namespace)::itanium_demangle::CtorDtorName::printLeft((anonymous namespace)::itanium_demangle::OutputBuffer&) const` | libc++abi.a |
| 001784fc | `(anonymous namespace)::itanium_demangle::parse_discriminator(char const*, char const*)` | libc++abi.a |
| 001785ac | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` ? | libc++abi.a |
| 00178654 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 001786fc | `(anonymous namespace)::itanium_demangle::LocalName::printLeft((anonymous namespace)::itanium_demangle::OutputBuffer&) const` ? | libc++abi.a |
| 00179868 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 00179e58 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0017a2b4 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` ? | libc++abi.a |
| 0017a35c | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` ? | libc++abi.a |
| 0017a404 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` ? | libc++abi.a |
| 0017a4ac | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0017a558 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0017a5f8 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0017a6a8 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0017a754 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0017aa64 | `(anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_demangle::ManglingParser<(anonymous namespace)::Defa...` | libc++abi.a |
| 0017abf8 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0017aca4 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0017ad60 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0017ae10 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0017aec0 | `(anonymous namespace)::itanium_demangle::NoexceptSpec::printLeft((anonymous namespace)::itanium_demangle::OutputBuffer&) const` | libc++abi.a |
| 0017c134 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0017c1d4 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0017c27c | `(anonymous namespace)::itanium_demangle::PixelVectorType::printLeft((anonymous namespace)::itanium_demangle::OutputBuffer&) const` | libc++abi.a |
| 0017c500 | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0017c77c | `(anonymous namespace)::itanium_demangle::Node* (anonymous namespace)::itanium_demangle::AbstractManglingParser<(anonymous namespace)::itanium_deman...` | libc++abi.a |
| 0017d4c0 | `(anonymous namespace)::itanium_demangle::ReferenceType::collapse((anonymous namespace)::itanium_demangle::OutputBuffer&) const` | libc++abi.a |
| 0017d66c | `operator new(unsigned long)` | libc++abi.a |
| 0017d6e4 | `__cxxabiv1::__getExceptionClass(_Unwind_Exception const*)` ? | libc++abi.a |
| 0017d6f0 | `__cxxabiv1::__isOurExceptionClass(_Unwind_Exception const*)` | libc++abi.a |
| 0017d714 | `__cxa_allocate_exception` | libc++abi.a |
| 0017d764 | `__cxa_begin_catch` | libc++abi.a |
| 0017d810 | `__cxa_free_exception` ? | libc++abi.a |
| 0017d834 | `__cxa_throw` | libc++abi.a |
| 0017d920 | `__cxxabiv1::failed_throw(__cxxabiv1::__cxa_exception*)` | libc++abi.a |
| 0017d944 | `__cxxabiv1::__aligned_malloc_with_fallback(unsigned long)` | libc++abi.a |
| 0017d9a0 | `(anonymous namespace)::fallback_malloc(unsigned long)` | libc++abi.a |
| 0017db28 | `__cxxabiv1::__aligned_free_with_fallback(void*)` ? | libc++abi.a |
| 0017de8c | `__cxxabiv1::scan_eh_tab(__cxxabiv1::(anonymous namespace)::scan_results&, _Unwind_Action, bool, _Unwind_Exception*, _Unwind_Context*)` | libc++abi.a |
| 0017e418 | `__cxxabiv1::readEncodedPointer(unsigned char const**, unsigned char, unsigned long)` ? | libc++abi.a |
| 0017e604 | `__cxxabiv1::exception_spec_can_catch(long, unsigned char const*, unsigned char, __cxxabiv1::__shim_type_info const*, void*, _Unwind_Exception*, uns...` | libc++abi.a |
| 0017e724 | `__emutls_get_address` | libclang_rt.builtins-aarch64-android.a |
| 0017e910 | `__emutls_unregister_key` | libclang_rt.builtins-aarch64-android.a |
| 0017e94c | `emutls_init` ? | libclang_rt.builtins-aarch64-android.a |
| 0017e988 | `emutls_key_destructor` | libclang_rt.builtins-aarch64-android.a |
| 0017ea10 | `init_have_lse_atomics` | libclang_rt.builtins-aarch64-android.a |
| 0017eaa8 | `__init_cpu_features_constructor` | libclang_rt.builtins-aarch64-android.a |
| 0017f044 | `__init_cpu_features` | libclang_rt.builtins-aarch64-android.a |
| 0017f0d0 | `__aarch64_swp1_acq_rel` | libclang_rt.builtins-aarch64-android.a |
| 0017f100 | `__aarch64_swp4_acq_rel` | libclang_rt.builtins-aarch64-android.a |
| 0017f130 | `__aarch64_ldadd4_acq_rel` | libclang_rt.builtins-aarch64-android.a |
| 0017f160 | `__aarch64_ldadd8_acq_rel` | libclang_rt.builtins-aarch64-android.a |
| 0017f190 | `__aarch64_ldset4_acq_rel` | libclang_rt.builtins-aarch64-android.a |
| 0017f1c0 | `_Unwind_RaiseException` | libunwind.a |
| 0017f2b8 | `unwind_phase2` | libunwind.a |
| 0017f3ec | `_Unwind_Resume` | libunwind.a |
| 0017f470 | `unwind_phase2_forced` | libunwind.a |
| 0017f564 | `_Unwind_GetLanguageSpecificData` | libunwind.a |
| 0017f598 | `_Unwind_GetRegionStart` | libunwind.a |
| 0017f5d4 | `_Unwind_GetIP` | libunwind.a |
| 0017f604 | `_Unwind_SetIP` | libunwind.a |
| 0017f614 | `unw_init_local` ? | libunwind.a |
| 0017f6bc | `unw_get_reg` ? | libunwind.a |
| 0017f738 | `unw_set_reg` ? | libunwind.a |
| 0017f824 | `unw_step` ? | libunwind.a |
| 0017f838 | `__unw_step_stage2` | libunwind.a |
| 0017f84c | `unw_get_proc_info` ? | libunwind.a |
| 0017f88c | `unw_resume` ? | libunwind.a |
| 0017f8b4 | `libunwind::CFI_Parser<libunwind::LocalAddressSpace>::decodeFDE(libunwind::LocalAddressSpace&, unsigned long, libunwind::CFI_Parser<libunwind::Local...` | libunwind.a |
| 0017fa44 | `libunwind::CFI_Parser<libunwind::LocalAddressSpace>::parseCIE(libunwind::LocalAddressSpace&, unsigned long, libunwind::CFI_Parser<libunwind::LocalA...` | libunwind.a |
| 001800dc | `libunwind::UnwindCursor<libunwind::LocalAddressSpace, libunwind::Registers_arm64>::setInfoBasedOnIPRegister(bool)` | libunwind.a |
| 0018035c | `libunwind::UnwindCursor<libunwind::LocalAddressSpace, libunwind::Registers_arm64>::getRegisterName(int)` | libunwind.a |
| 00180368 | `libunwind::UnwindCursor<libunwind::LocalAddressSpace, libunwind::Registers_arm64>::stepThroughSigReturn(libunwind::Registers_arm64&)` | libunwind.a |
| 00180488 | `libunwind::DwarfInstructions<libunwind::LocalAddressSpace, libunwind::Registers_arm64>::stepWithDwarf(libunwind::LocalAddressSpace&, unsigned long,...` | libunwind.a |
| 00180910 | `libunwind::CFI_Parser<libunwind::LocalAddressSpace>::parseFDEInstructions(libunwind::LocalAddressSpace&, libunwind::CFI_Parser<libunwind::LocalAddr...` | libunwind.a |
| 00181558 | `libunwind::DwarfInstructions<libunwind::LocalAddressSpace, libunwind::Registers_arm64>::getCFA(libunwind::LocalAddressSpace&, libunwind::CFI_Parser...` | libunwind.a |
| 0018168c | `libunwind::DwarfInstructions<libunwind::LocalAddressSpace, libunwind::Registers_arm64>::getSavedRegister(libunwind::LocalAddressSpace&, libunwind::...` | libunwind.a |
| 0018189c | `libunwind::LocalAddressSpace::getEncodedP(unsigned long&, unsigned long, unsigned char, unsigned long)` | libunwind.a |
| 00181c28 | `libunwind::LocalAddressSpace::getULEB128(unsigned long&, unsigned long)` | libunwind.a |
| 00181df0 | `libunwind::DwarfInstructions<libunwind::LocalAddressSpace, libunwind::Registers_arm64>::evaluateExpression(unsigned long, libunwind::LocalAddressSp...` | libunwind.a |
| 001827ac | `libunwind::UnwindCursor<libunwind::LocalAddressSpace, libunwind::Registers_arm64>::getInfoFromDwarfSection(unsigned long, libunwind::UnwindInfoSect...` | libunwind.a |
| 00182bb4 | `libunwind::EHHeaderParser<libunwind::LocalAddressSpace>::decodeEHHdr(libunwind::LocalAddressSpace&, unsigned long, unsigned long, libunwind::EHHead...` | libunwind.a |
| 00182cd4 | `libunwind::CFI_Parser<libunwind::LocalAddressSpace>::findFDE(libunwind::LocalAddressSpace&, unsigned long, unsigned long, unsigned long, unsigned l...` | libunwind.a |
| 00182e9c | `libunwind::EHHeaderParser<libunwind::LocalAddressSpace>::findFDE(libunwind::LocalAddressSpace&, unsigned long, unsigned long, unsigned int, libunwi...` | libunwind.a |
| 00183004 | `libunwind::EHHeaderParser<libunwind::LocalAddressSpace>::getTableEntrySize(unsigned char)` | libunwind.a |
| 00183100 | `libunwind::Registers_arm64::getRegisterName(int)` | libunwind.a |
| 00183130 | UNSURE: short library piece, no match | not in the archives under this form |
| 001831c0 | UNSURE: short library piece, no match | not in the archives under this form |
| 00183260 | UNSURE: start of the .plt table, not a function | not in the archives under this form |

## Open questions

- `RoomWalls`, `SceneQuad`, `SceneGrab`, `CaptureWindow` and `GameVulkan::functions` are only partly open in part1/types.h. Part 5 reads them through the typed views in its types.h and globals.h. These can be merged into part1/types.h.
- `g_0018f4e0` is 28 (hex) bytes of raw data in part 1 and the tail of `LiveRequest` here and in part 3. Its first field is a number of the home app (a jlong), not a jobject.
- The order of float additions inside inlined vector code differs from place to place in the binary. The results can differ from ours in the last bit.
- `fn_00150658`: the panel it belongs to (1) is called dock because parts 1 and 2 do so; the function itself does not tell.
- The five functions marked UNSURE in the last table are library pieces without a match; none of them is called by the author's code in this range.

## Odd behaviour that was kept

- `0014ea28` ends the game process when the game has loaded an OpenXR loader of its own, after it left the file `around` next to METULAS_GAME_XR.
- `00150bc8` ends the game process with `_exit`, without giving the game time to save.
- `001500f4` starts any intent URI that the home app sends, in the name of the game.
- `00158cc8` looks up the size of a panel without a picture, or of an unknown source number, outside of `g_001a4808` and locks the mutex it expects there.
- `0015880c` creates the staging buffer only as a copy source, but `0015734c` also copies into it. Drivers accept it, validation layers would complain.
- `0015734c` waits up to 0.5 s for the GPU on the thread of the game and uses the queue of the game without a lock.
- `0015bcf0` does not check whether a program links.
- `0015c3ac` and `0015880c` leave objects behind after a failure and create them again at the next call.
- `0015d81c`: the factor that should make a tube flat only moves the corners closer together.
- `0014ee2c` moves the keyboard up when libmetulas_xr.so is linked, but keeps its tilt.

## Corrections of ghidra.c

- Float arguments were missing or misplaced in `0014ee2c`, `0015049c`, `00151704`, `00151a54`, `0015aef0` (halfY on the stack), `0015d81c`, `0015e908`, and in all glUniform calls of `00158334`.
- `0015734c` has ten arguments; two of them are on the stack.
- `00151a54` is an own function with four float results, not the end of `00151924`.
- `00158cc8` stops in the middle of several loops in the decompiled text; the loops were taken from the disassembly.
- Shader texts were taken from the library file, not from ghidra.c.
- `0015e550` has a table for eight controller models, not three.
