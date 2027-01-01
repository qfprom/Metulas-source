# libmetulas_xr.so, part 3: 001445a0 up to 0014e8ec

Main structures: `../part1/types.h`. Extra ones: `types.h` here. All files pass `-fsyntax-only`.
`*` = Ghidra made no function of it; found and converted from the disassembly.

## Author code

| Address | Name | Purpose | File | State |
|---|---|---|---|---|
| 001445a0 | xrAttachSessionActionSets | attaches the sets, picks the interaction profile, queues its event | 001445a0_actions.cpp | done |
| 00144a2c | xrGetCurrentInteractionProfile | profile of a hand | 001445a0_actions.cpp | done |
| 00144b6c | xrSyncActions | reads all bound inputs into the action states | 001445a0_actions.cpp | done |
| 001465ec | xrGetActionStateBoolean | state above 0.5 | 001445a0_actions.cpp | done |
| 00146690 | fn_00146690_stateFor | action state for a subaction path | 001445a0_actions.cpp | done |
| 0014676c | xrGetActionStateFloat | state | 001445a0_actions.cpp | done |
| 00146808 | xrGetActionStateVector2f | state | 001445a0_actions.cpp | done |
| 001468a8 | xrGetActionStatePose | active or not | 001445a0_actions.cpp | done |
| 001468fc | xrEnumerateBoundSourcesForAction | bound paths of the profile in use | 001445a0_actions.cpp | done |
| 00146ac0 | xrGetInputSourceLocalizedName | "Left trigger" | 001445a0_actions.cpp | done |
| 00147084 | xrApplyHapticFeedback | GameView.buzz | 00147084_haptics_loader.cpp | done |
| 00147328 | xrStopHapticFeedback | does nothing | 00147084_haptics_loader.cpp | done |
| 00147330 | xrInitializeLoaderKHR | keeps the JavaVM | 00147084_haptics_loader.cpp | done |
| 0014735c | fn_0014735c_xrGetOpenGLESGraphicsRequirementsKHR * | 3.0 to 3.2 | 0014735c_extensions.cpp | done |
| 00147370 | fn_00147370_xrGetVulkanGraphicsRequirementsKHR * | 1.0 to 1.3 | 0014735c_extensions.cpp | done |
| 00147384 | fn_00147384_xrGetVulkanGraphicsRequirements2KHR * | 1.0 to 1.3 | 0014735c_extensions.cpp | done |
| 00147398 | fn_00147398_xrGetVulkanInstanceExtensionsKHR * | text | 0014735c_extensions.cpp | done |
| 00147420 | fn_00147420_xrGetVulkanDeviceExtensionsKHR * | text | 0014735c_extensions.cpp | done |
| 00147460 | fn_00147460_xrGetVulkanGraphicsDeviceKHR * | first device | 0014735c_extensions.cpp | done |
| 001474a8 | fn_001474a8_xrGetVulkanGraphicsDevice2KHR * | first device | 0014735c_extensions.cpp | done |
| 001474ec | fn_001474ec_xrCreateVulkanInstanceKHR * | adds the surface extensions | 0014735c_extensions.cpp | done |
| 001475ec | fn_001475ec_mergeExtensions | joins two lists of names without doubles | 0014735c_extensions.cpp | done |
| 001477f0 | fn_001477f0_xrCreateVulkanDeviceKHR * | adds VK_KHR_swapchain | 0014735c_extensions.cpp | done |
| 001478d8 | fn_001478d8_xrSetAndroidApplicationThreadKHR * | does nothing | 0014735c_extensions.cpp | done |
| 001478e0 | fn_001478e0_xrConvertTimespecTimeToTimeKHR * | time | 0014735c_extensions.cpp | done |
| 001478fc | fn_001478fc_xrConvertTimeToTimespecTimeKHR * | time | 0014735c_extensions.cpp | done |
| 00147930 | fn_00147930_xrGetVisibilityMaskKHR * | empty mask | 0014735c_extensions.cpp | done |
| 00147940 | fn_00147940_xrPerfSettingsSetPerformanceLevelEXT * | does nothing | 0014735c_extensions.cpp | done |
| 00147948 | fn_00147948_xrEnumerateDisplayRefreshRatesFB * | rate of the phone | 0014735c_extensions.cpp | done |
| 001479b8 | fn_001479b8_xrGetDisplayRefreshRateFB * | rate of the phone | 0014735c_extensions.cpp | done |
| 001479f8 | fn_001479f8_xrRequestDisplayRefreshRateFB * | does nothing | 0014735c_extensions.cpp | done |
| 00147a00 | fn_00147a00_xrEnumerateColorSpacesFB * | Rec. 709, unmanaged | 0014735c_extensions.cpp | done |
| 00147a40 | fn_00147a40_xrSetColorSpaceFB * | does nothing | 0014735c_extensions.cpp | done |
| 00147a48 | fn_00147a48_xrUpdateSwapchainFB * | does nothing | 0014735c_extensions.cpp | done |
| 00147a50 | fn_00147a50_xrGetSwapchainStateFB * | does nothing | 0014735c_extensions.cpp | done |
| 00147a58 | fn_00147a58_xrCreateFoveationProfileFB * | dummy handle | 0014735c_extensions.cpp | done |
| 00147a8c | fn_00147a8c_xrDestroyFoveationProfileFB * | deletes it | 0014735c_extensions.cpp | done |
| 00147aa8 | fn_00147aa8_xrLocateSpaces * | xrLocateSpace for each space | 0014735c_extensions.cpp | done |
| 00147b74 | xrGetInstanceProcAddr | table of 80 functions | 00147b74_proc_addr.cpp | done |
| 00149cc4 | xrNegotiateLoaderRuntimeInterface | start by the OpenXR loader | 00147084_haptics_loader.cpp | done |
| 00149cf8 | metulasMenuLink | connects the menu library | 00149cf8_menu_link.cpp | done |
| 00149d18 | fn_00149d18_menuShown | GameView.onMenu | 00149cf8_menu_link.cpp | done |
| 00149e34 | fn_00149e34_pointerMode * | how the user points | 00149cf8_menu_link.cpp | done |
| 00149f74 | fn_00149f74_nSurface | new or lost surface | 00149f74_game_view_natives.cpp | done |
| 0014a080 | fn_0014a080_nPause * | activity paused | 00149f74_game_view_natives.cpp | done |
| 0014a0dc | fn_0014a0dc_nScreen * | size, rotation, rate | 00149f74_game_view_natives.cpp | done |
| 0014a158 | fn_0014a158_nLook * | turns the view | 00149f74_game_view_natives.cpp | done |
| 0014a1cc | fn_0014a1cc_nStick * | thumbstick | 00149f74_game_view_natives.cpp | done |
| 0014a234 | fn_0014a234_nAnalog * | trigger and grip | 00149f74_game_view_natives.cpp | done |
| 0014a2ac | fn_0014a2ac_nButtons * | buttons | 00149f74_game_view_natives.cpp | done |
| 0014a2e0 | fn_0014a2e0_nPoint * | pointing finger | 00149f74_game_view_natives.cpp | done |
| 0014a340 | fn_0014a340_nReach * | moves a hand | 00149f74_game_view_natives.cpp | done |
| 0014a454 | fn_0014a454_nMode * | sensor, viewer, lens | 00149f74_game_view_natives.cpp | done |
| 0014a548 | fn_0014a548_nRecenter * | recentre | 00149f74_game_view_natives.cpp | done |
| 0014a70c | fn_0014a70c_nPad * | game pad connected | 00149f74_game_view_natives.cpp | done |
| 0014a748 | fn_0014a748_nMenu * | home button to the menu | 00149cf8_menu_link.cpp | done |
| 0014a768 | fn_0014a768_nHit * | does a touch hit the menu | 00149cf8_menu_link.cpp | done |
| 0014a9b8 | fn_0014a9b8_destroyVkSwapchain | destroys the swapchain and its objects | 0014a9b8_vulkan_gl_helpers.cpp | done |
| 0014ab24 | fn_0014ab24_startSensorThread | starts the sensor thread | 0014ab24_head_sensor.cpp | done |
| 0014abf4 | fn_0014abf4_headSensorThread * | motion sensor loop | 0014ab24_head_sensor.cpp | done |
| 0014bc08 | EglScope::EglScope | own EGL context current | 0014a9b8_vulkan_gl_helpers.cpp | done |
| 0014bcac | fn_0014bcac_makeProgram | GL program for a layer | 0014a9b8_vulkan_gl_helpers.cpp | done |
| 0014c1a8 | EglScope::~EglScope | context of the game back | 0014a9b8_vulkan_gl_helpers.cpp | done |
| 0014e76c | _INIT_2 | global objects | 0014e76c_static_init.cpp | done |

## Library code (not converted)

The names of templates follow from their callers and element sizes.

| Address | What | State |
|---|---|---|
| 00146f7c | std::operator+(string, string) | library |
| 001472b8 | JNIEnv::CallVoidMethod (jni.h) | library |
| 00148af8 | pair<const string, function> constructor | library |
| 00148b9c | pair<const string, function> constructor | library |
| 00148c40 | pair<const string, function> constructor | library |
| 00148ce4 | pair<const string, function> constructor | library |
| 00148d88 | pair<const string, function> constructor | library |
| 00148e2c | pair<const string, function> constructor | library |
| 00148ed0 | pair<const string, function> constructor | library |
| 00148f74 | pair<const string, function> constructor | library |
| 00149018 | pair<const string, function> constructor | library |
| 001490bc | pair<const string, function> constructor | library |
| 00149160 | pair<const string, function> constructor | library |
| 00149204 | pair<const string, function> constructor | library |
| 001492a8 | pair<const string, function> constructor | library |
| 0014934c | pair<const string, function> constructor | library |
| 001493f0 | pair<const string, function> constructor | library |
| 00149494 | pair<const string, function> constructor | library |
| 00149538 | pair<const string, function> constructor | library |
| 001495dc | pair<const string, function> constructor | library |
| 00149680 | pair<const string, function> constructor | library |
| 00149724 | pair<const string, function> constructor | library |
| 001497c8 | pair<const string, function> constructor | library |
| 0014986c | pair<const string, function> constructor | library |
| 00149910 | pair<const string, function> constructor | library |
| 001499b4 | pair<const string, function> constructor | library |
| 00149a58 | pair<const string, function> constructor | library |
| 00149afc | pair<const string, function> constructor | library |
| 00149ba0 | pair<const string, function> constructor | library |
| 00149c44 | std::map constructor from a list | library |
| 00149cbc | std::map destructor (exit handler) * | library |
| 00149e84 | __clang_call_terminate | library |
| 00149e94 | JNIEnv::NewObject (jni.h) | library |
| 00149f04 | JNIEnv::CallObjectMethod (jni.h) | library |
| 0014a948 | JNIEnv::CallStaticObjectMethod (jni.h) | library |
| 0014b228 | unique_ptr of the std::thread start tuple: destructor | library |
| 0014b278 | unique_ptr<__thread_struct>: destructor | library |
| 0014b2b4 | map or set with string key: destroy tree | library |
| 0014b304 | map<string, XrPath>::find | library |
| 0014b400 | vector<string>::push_back, growing | library |
| 0014b5c4 | string copy constructor, long text | library |
| 0014b634 | basic_string::__throw_length_error | library |
| 0014b648 | std::__throw_length_error | library |
| 0014b698 | length_error constructor | library |
| 0014b6c8 | __throw_bad_array_new_length (Ghidra runs on into the next function) | library |
| 0014b6fc | __split_buffer<string>: destructor | library |
| 0014b764 | vector::__throw_length_error | library |
| 0014b778 | map<string, XrPath>::operator[], insert | library |
| 0014b874 | map<string, XrPath>: find place | library |
| 0014b978 | map node holder: destructor | library |
| 0014b9c8 | __tree_balance_after_insert | library |
| 0014bbac | __shared_ptr_emplace<mutex>::__on_zero_shared | library |
| 0014bbb8 | shared_ptr: destructor | library |
| 0014c1f0 | deque<XrEventDataBuffer>::__add_back_capacity | library |
| 0014c674 | __split_buffer<pointer>::push_front | library |
| 0014c7fc | __split_buffer<pointer>::push_back | library |
| 0014c988 | __split_buffer<pointer>::push_back | library |
| 0014cb14 | vector::__throw_length_error | library |
| 0014cb28 | vector::__throw_length_error | library |
| 0014cb3c | vector<vector<VkImageView>>::emplace_back, growing | library |
| 0014cc94 | vector::__throw_length_error | library |
| 0014cca8 | vector::__throw_length_error | library |
| 0014ccbc | vector<4 bytes>::__append | library |
| 0014ce70 | vector::__throw_length_error | library |
| 0014ce84 | deque<uint32_t>: destructor | library |
| 0014cf54 | vector::__throw_length_error | library |
| 0014cf68 | vector::__throw_length_error | library |
| 0014cf7c | vector::__throw_length_error | library |
| 0014cf90 | map: destroy tree | library |
| 0014cfd4 | vector<const char*>::assign | library |
| 0014d104 | vector::__throw_length_error | library |
| 0014d118 | vector<string>: exception guard | library |
| 0014d1a4 | vector<string>: exception guard | library |
| 0014d204 | set or map with string key: destroy tree | library |
| 0014d254 | tree with string key: find place | library |
| 0014d358 | map: destroy tree | library |
| 0014d39c | deque<uint32_t>::__add_back_capacity | library |
| 0014d820 | __split_buffer<pointer>::push_front | library |
| 0014d9a8 | __split_buffer<pointer>::push_back | library |
| 0014db34 | __split_buffer<pointer>::push_back | library |
| 0014dcc0 | condition_variable_any::wait_until<unique_lock<recursive_mutex>> | library |
| 0014dedc | vector::__throw_length_error | library |
| 0014def0 | vector<XrPath>::assign | library |
| 0014e020 | vector::__throw_length_error | library |
| 0014e034 | vector::__throw_length_error | library |
| 0014e048 | map: destroy tree | library |
| 0014e08c | vector::__throw_length_error | library |
| 0014e0a0 | basic_string::__throw_out_of_range | library |
| 0014e0b4 | std::__throw_out_of_range | library |
| 0014e104 | out_of_range constructor | library |
| 0014e134 | map<string, function>: insert with hint | library |
| 0014e230 | the same: find place with hint | library |
| 0014e4cc | map node holder: destructor | library |
| 0014e51c | map<string, function>: find place | library |
| 0014e620 | map<string, function>: destroy tree | library |
| 0014e670 | map<string, function>::find | library |

## 0014e8ec up to 00152b3c

All library code (libc++, libc++abi): see `../part4/INDEX.md`, which names every function.

## Open questions

- `Screen` +56 (0017c4fe, "first sensor attitude has set sensorYaw") is not named in part 1's `types.h`. Here it is `g_0017c4fe_sensorYawTaken`; for a build it must become that field.
- Part 1 says that `EglScope` is converted with part 4. It is here, in `0014a9b8_vulkan_gl_helpers.cpp`.
- Part 2 declares the same globals one by one with shorter names; the parts do not link together until those names are made equal.
- The maths helpers leave out terms that are multiplied by 0. Only the sign of a zero can differ.
