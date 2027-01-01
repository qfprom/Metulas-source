# Part 3: 00182bbc to 001aee90, libv40shell.so

Addresses are Ghidra addresses (file address + 0x100000). Every function of the range is listed here.

- Application code ends at 0018c6a8. The three large functions above it are not application code: 00191304 is `parseEncoding`, 00191f1c is `parseType` and 00197168 is `parseExpr` of the Itanium name demangler in libc++abi (recognised by the operator table, the type names and the string "ItaniumDemangle.h").
- "checked in an emulator" means that the translation was compared with the machine code in Unicorn during the first session of this work. That comparison was not repeated after the files were adapted to the headers and names of parts 1 and 2.
- No key, no asset decryption and no tamper check was found in this part.
- The function that failed in the library-wide Ghidra run, 0014a984, is added although it lies in the range of part 1.
- All files compile with the files of parts 1 and 2. In the code a function is named `fn_` + address (two keep `FUN_`: 00189dfc and 00189f9c); the names below are suggestions. Nothing was run.
- Left out: the SteamVR calls 00167ca8 and 00182620 in 00189f9c, and the SteamVR and Rift blocks of 0014a984. The conditions are kept in comments.

## Application functions

| Address | Suggested name | Purpose | File | State |
|---|---|---|---|---|
| 0014a984 | frameHeadset | one frame on the OpenXR headset: order of all parts, swapchains, eye drawing, composition layers | `0014a984_frame_headset.cpp` | complete; from a second decompile and the machine code; compiled, not run |
| 0014a984 | part a | direct touch of panels with the finger | `0014a984_a_direct_touch.cpp` | complete; from a second decompile and the machine code; compiled, not run |
| 0014a984 | part b | mirror as an object: hover, click, grab, carry | `0014a984_b_mirror.cpp` | complete; from a second decompile and the machine code; compiled, not run |
| 0014a984 | part c | window frame, resizing, moving and exchanging windows | `0014a984_c_move_resize_windows.cpp` | complete; from a second decompile and the machine code; compiled, not run |
| 0014a984 | part d | WebXR and web video | `0014a984_d_webxr.cpp` | complete; from a second decompile and the machine code; compiled, not run |
| 0014a984 | part e | OpenXR input and the Java calls per frame | `0014a984_e_start_input_java.cpp` | complete; from a second decompile and the machine code; compiled, not run |
| 0014a984 | part f | fading, recentre, layout, environment, refresh rate, passthrough | `0014a984_f_layout_environment.cpp` | complete; from a second decompile and the machine code; compiled, not run |
| 0014a984 | part g | eye views, avatar, intro, world scale, performance, resolution | `0014a984_g_views_scene.cpp` | complete; from a second decompile and the machine code; compiled, not run |
| 0014a984 | part h | pointer ray, boundary, Java pointer(), teleport | `0014a984_h_pointer_teleport.cpp` | complete; from a second decompile and the machine code; compiled, not run |
| 0014a984 | header | shared declarations | `0014a984_frame.h` | complete; from a second decompile and the machine code; compiled, not run |
| 00182bbc | quatFromMatrix | two matrix columns to quaternion | `00182bbc_controller_offset.cpp` | done, checked in an emulator |
| 00182cf0 | controllerWristPose | wrist pose of the hand for a tracked controller; offset table for Quest 3 | `00182bbc_controller_offset.cpp` | done, checked in an emulator |
| 00182fac | cleanBoundaryPolygon | simplify a drawn boundary, cut loops, make the winding positive | `00182fac_boundary_polygon.cpp` | done, checked in an emulator |
| 001843bc | simplifyRange | Douglas-Peucker with 1.5 cm | `00182fac_boundary_polygon.cpp` | done, checked in an emulator |
| 00184e00 | releaseSurroundings | free the surroundings of the paused game picture | `00187284_textures_and_buffers.cpp` | done |
| 00184ef8 | poseAvatarAtRest | avatar with hanging arms, skinning matrices, upload | `001854b0_meta_avatar_pose.cpp` | done, checked in an emulator |
| 001854b0 | solveAvatarArm | two-bone arm IK with stretch, twist and fingers | `001854b0_meta_avatar_pose.cpp` | done, checked in an emulator |
| 00186c3c | setJointAndUpdateChildren | set a joint and move its children | `001854b0_meta_avatar_pose.cpp` | done, checked in an emulator |
| 00186e00 | quatFromTo | shortest rotation between two directions | `001854b0_meta_avatar_pose.cpp` | done, checked in an emulator |
| 00187014 | destroyAvatar | free the GL objects of the avatar | `001854b0_meta_avatar_pose.cpp` | done |
| 00187284 | loadAstcTexture | mip chain of an avatar texture | `00187284_textures_and_buffers.cpp` | done |
| 001879bc | buildBoundaryRibbon | 0.2 m wide band along the boundary line | `00182fac_boundary_polygon.cpp` | done, checked in an emulator |
| 00187d00 | pushQuad | two triangles into the boundary vertex list | `00182fac_boundary_polygon.cpp` | done, checked in an emulator |
| 00188400 | pivotMatrix | rotate about a pivot, then move | `00188400_hands_and_media_window.cpp` | done, checked in an emulator |
| 00188634 | drawMediaQuad | video or picture in a hole of a panel | `00188400_hands_and_media_window.cpp` | done |
| 001898c4 | beginHandProgram | uniforms and colours of the hands | `00188400_hands_and_media_window.cpp` | done |
| 00189c40 | drawHandMesh | depth, colour and outline pass of one hand | `00188400_hands_and_media_window.cpp` | done |
| 00189dfc | screenPointToViewRotation | phone: screen point to yaw and pitch | `00189dfc_phone_pointing.cpp` | done, checked in an emulator |
| 00189f9c | pickPanelOrWindow | phone: nearest panel or window under a ray | `00189dfc_phone_pointing.cpp` | done, SteamVR windows left out |
| 0018a3a0 | renderPhoneEye | phone / VR box: draw one eye | `0018a3a0_phone_eye_pass.cpp` | done |
| 0018c6a8 | globalInit | static constructors of all globals | `0018c6a8_INIT_2.cpp` | done; stores taken from the machine code, destructors only listed |

## Library and compiler code (not translated)

| Address | What it is |
|---|---|
| 00183e70 | std::vector destructor (not called by name) |
| 00183ebc | std::unordered_map<int,int>::operator[] |
| 001841e4 | hash table rehash |
| 001845d0 | std::vector<Vec2>::insert(range) |
| 00184948 | std::vector<Vec2>::insert(reverse range) |
| 00184ee4 | throws std::length_error ("vector" or "basic_string") |
| 00187000 | throws std::length_error ("vector" or "basic_string") |
| 001870e4 | std::vector<Vec3>::assign(n, value); Ghidra shows 00187284 once more behind it |
| 0018748c | std::vector<AvatarJoint (0x7c)>::append |
| 0018768c to 001876a0 (2 functions) | throws std::length_error ("vector" or "basic_string") |
| 001876b4 | std::vector<Mat4>::append(n, value) |
| 0018780c | std::map tree balance after insert |
| 001883ec | throws std::length_error ("vector" or "basic_string") |
| 001888cc | std::sort of ints by a float key, far to near (panel order in FUN_0017aea8) |
| 0018937c | std::sort helper |
| 00189544 | std::sort helper (partial insertion sort) |
| 00189de8 | throws std::length_error ("vector" or "basic_string") |
| 0018aec4 | throws std::length_error ("vector" or "basic_string") |
| 0018aed8 | std::vector growth, 0x34-byte items |
| 0018b09c | throws std::length_error ("vector" or "basic_string") |
| 0018b0b0 | std::vector growth, 0x18-byte items |
| 0018b2b8 to 0018b2e0 (3 functions) | throws std::length_error ("vector" or "basic_string") |
| 0018b2f4 | std::vector growth, 0x18-byte items |
| 0018b4a0 | throws std::length_error ("vector" or "basic_string") |
| 0018b4b4 | std::vector<std::string> growth |
| 0018b684 | std::vector<std::string> helper |
| 0018b6ec | throws std::length_error ("vector" or "basic_string") |
| 0018b700 | std::string constructor; a vector growth function (0x38-byte items) is merged behind it |
| 0018b9e4 | throws std::length_error ("vector" or "basic_string") |
| 0018b9f8 | std::vector growth, 0x48-byte items |
| 0018bc64 | throws std::length_error ("vector" or "basic_string") |
| 0018bc78 | std::vector growth, 4-byte items |
| 0018be34 | throws std::length_error ("vector" or "basic_string") |
| 0018be48 | std::vector growth, 12-byte items |
| 0018bfec | std::vector growth, 16-byte items |
| 0018c11c | throws std::length_error ("vector" or "basic_string") |
| 0018c130 | std::vector growth, 64-byte items |
| 0018c260 | std::vector<float/int> from range |
| 0018c390 to 0018c3a4 (2 functions) | throws std::length_error ("vector" or "basic_string") |
| 0018c3b8 | std::vector<char> from range |
| 0018c4d8 | throws std::length_error ("vector" or "basic_string") |
| 0018c4ec | std::vector growth, 4-byte items |
| 0018d1b4 to 0018d5d8 (4 functions) | android_native_app_glue |
| 0018d6c4 | android_native_app_glue app_dummy |
| 0018d6c8 | ANativeActivity_onCreate (android_native_app_glue; the only exported entry in part 3) |
| 0018d8b4 to 0018d9fc (3 functions) | android_native_app_glue |
| 0018e4f8 to 0018f198 (10 functions) | libc++ (hash prime, string, mutex) |
| 0018f1b8 | std::mutex::lock |
| 0018f1e4 | std::mutex::unlock |
| 0018f4f4 to 0018f91c (12 functions) | libc++ (hash prime, string, mutex) |
| 0018f938 to 0018fc8c (9 functions) | libc++abi static guard |
| 0018fca0 to 00190bac (25 functions) | libc++abi / terminate |
| 00190bb4 to 001a9164 (127 functions) | libc++abi name demangler |
| 001a9310 | operator new |
| 001a9388 to 001aa62c (17 functions) | libc++abi exceptions and RTTI |
| 001aa6b4 | _INIT_0: runtime start-up |
| 001aa74c | compiler runtime |
| 001aace8 | _INIT_1: CPU feature detection |
| 001aad80 to 001aadb0 (2 functions) | compiler runtime |
| 001aade0 to 001aee90 (37 functions) | libunwind |
