# Part 2: 0016133c to 00182620, libv40shell.so

Addresses are Ghidra addresses (file address + 0x100000). All 87 functions of the range are listed.

- "done": every branch is written out. No file was compiled or run. A script searched the float constants of every function in its file; what is missing belongs only to parts marked LEFT OUT or to folded vector code.
- "LEFT OUT": code that only the SteamVR or Rift Core 2.0 menu uses. The condition is kept at the place of the call.
- No key, no asset decryption and no tamper check was found in this part, so nothing is redacted.
- Shared headers: `part2_common.h` (maths, input), `panels.h` (panels, layout flags, pointer), `hand_state.h` (tracked hands), `avatar_state.h`, `guard_state.h`, `part2_shaders.h` (shader sources copied from the binary).

## Application functions

| Address | Suggested name | Purpose | File | State |
|---|---|---|---|---|
| 0016133c | layoutWideCurvedWindow | main window as a wide cylinder around the user, 26 pixels per degree | `0016133c_panel_layout_helpers.cpp` | done |
| 00161584 | setRefreshRateAndPerformance | once per session: highest rate up to 90.5 Hz, CPU and GPU level 50 | `001654e8_hand_tracking.cpp` | done |
| 001616d4 | setPassthroughStyle | grey or normal passthrough | `001654e8_hand_tracking.cpp` | done; SteamVR tint LEFT OUT |
| 00161ae4 | loadControllerModel | model, textures and pivots of controller type 0 to 7 | `00161ae4_controller_models.cpp` | done (device name of type 0 and the first four pivots UNSURE) |
| 00161f88 | textureFromAsset | picture through Java decodeAsset | `00161ae4_controller_models.cpp` | done |
| 00162064 | initPinchArrow | cone between thumb and index finger: program and mesh, with fallback mesh | `00162064_pinch_arrow.cpp` | done |
| 00163050 | loadHandMesh | hand from hand_mesh.bin ("HM02") | `00163050_hand_mesh.cpp` | done (meaning of two arrays and two header vectors UNSURE) |
| 00163954 | buildFallbackHand | hand made of 22 tubes | `00163050_hand_mesh.cpp` | done |
| 001641d8 | viewMatrix | inverse of a pose | `0016133c_panel_layout_helpers.cpp` | done |
| 001645ec | addTube | one tube of the fallback hand | `00163050_hand_mesh.cpp` | done |
| 0016538c | locateSpace | pose of an OpenXR space in the stage, fixed 1.55 m on the phone | `001654e8_hand_tracking.cpp` | done |
| 00165470 | buttonPressed | boolean action went down in this frame | `001654e8_hand_tracking.cpp` | done |
| 001654e8 | updateHandTracking | joints, aim state, data source, skinning matrices | `001654e8_hand_tracking.cpp` | done |
| 0016595c | updatePinch | smoothed pinch strength and click flash | `001654e8_hand_tracking.cpp` | done |
| 00165bb0 | updateControllerFingers | finger pose on the controller from a library of 24 poses | `00165bb0_controller_finger_poses.cpp` | done (names of the poses follow from their use) |
| 001660bc | setPanelUsedSize | new used size of a panel from Java | `0016133c_panel_layout_helpers.cpp` | done |
| 001662e4 | recentre | layout anchor in front of the head | `0016133c_panel_layout_helpers.cpp` | done |
| 00166564 | loadUserSky | the user's own sky picture | `0016668c_env_thumbnail.cpp` | done |
| 0016668c | renderEnvironmentThumbnail | 480 x 300 preview of an environment | `0016668c_env_thumbnail.cpp` | done |
| 00166c08 | placeAvatarMirror | place and easing of the mirror and of the editor picture | `00166c08_avatar_mirror.cpp` | done |
| 0016726c | hitPanel | ray against a flat or curved panel | `0016726c_panel_ray_test.cpp` | done; Rift belt LEFT OUT |
| 00167ca8 | moveSteamWindow | grab and move SteamVR windows | `0016f230_gpu_layer.cpp` | LEFT OUT |
| 001687ac | hitAvatarMirror | ray against mirror glass and handle | `00166c08_avatar_mirror.cpp` | done |
| 001689bc | controllerHandJoint | world position of a joint of the hand on the controller | `00165bb0_controller_finger_poses.cpp` | done |
| 00168ab4 | v57FrameRect | place and size of the frame around window and dock in v57 | `0016133c_panel_layout_helpers.cpp` | done |
| 00168ccc | hitV57Frame | closure of 0014a984: distance to the frame, grab pointer | `0016133c_panel_layout_helpers.cpp` | done |
| 00168e28 | vibrate | haptic pulse | `001654e8_hand_tracking.cpp` | done |
| 00168e98 | placePanelFromCorner | keep one corner fixed while resizing | `0016133c_panel_layout_helpers.cpp` | done |
| 00168f84 | storeUserPose | remember where the user put a panel | `0016133c_panel_layout_helpers.cpp` | done |
| 001690d4 | updateGuardian | boundary state and drawing of a new boundary | `001690d4_guard_update.cpp` | done, compared completely with the input |
| 0016c65c | uploadPanels | changed rows of the panel bitmaps into textures, glow picture, late mipmaps | `0016c65c_panel_upload.cpp` | done |
| 0016ce70 | updateStill | upload of the paused game picture and its surroundings | `0016ce70_still_update.cpp` | done, compared completely with the input |
| 0016f230 | updateGpuLayer | asks Java for a video or browser texture | `0016f230_gpu_layer.cpp` | done, compared completely with the input; the block under the SteamVR condition LEFT OUT |
| 00170cdc | updateFrameSky | colours, motion and picture upload of the sky of environment 11 | `00176f80_frame_sky.cpp` | done (parameter names follow from the shader) |
| 00171028 | renderAvatarPortrait | 512 x 640 picture of the avatar for the menu | `00171028_avatar_portrait.cpp` | done |
| 00171634 | loadAvatar | .av3 avatar with textures | `00171634_avatar_load.cpp` | done, compared completely with the input |
| 00172070 | poseIntroFigure | twitching figure of the old boot intro | `00171028_avatar_portrait.cpp` | done |
| 00172cc0 | poseAvatar | avatar follows head and hands | `00172cc0_avatar_pose.cpp` | done, compared completely with the input |
| 001746a8 | renderMirrorPicture | picture in the mirror | `00172cc0_avatar_pose.cpp` | done, compared completely with the input |
| 0017529c | fovWarpBase | linear part of the field of view warp | `001753b4_eye_targets.cpp` | done |
| 001752f4 | fovWarpEdge | edge part of the field of view warp | `001753b4_eye_targets.cpp` | done |
| 001753b4 | prepareWarpTarget | program and framebuffer of the warp | `001753b4_eye_targets.cpp` | done |
| 00175810 | eyeFramebuffer | framebuffer per swapchain image, with and without MSAA | `001753b4_eye_targets.cpp` | done |
| 00175b64 | drawGuardian | boundary walls and floor | `00175b64_guard_draw.cpp` | done, compared completely with the input |
| 00176cc8 | projectionMatrix | projection from four angles | `001753b4_eye_targets.cpp` | done |
| 00176dac | scaleFovAngle | field of view without warp | `001753b4_eye_targets.cpp` | done |
| 00176df4 | drawBackground | procedural background and user sky | `0017eff0_pointer_and_overlays.cpp` | done, compared |
| 00176f80 | drawFrameSky | sky of environment 11 | `00176f80_frame_sky.cpp` | done |
| 001784e4 | drawTeleportArc | arc, ring and red cross | `001784e4_teleport_arc.cpp` | done |
| 0017918c | drawAvatar | avatar mesh | `00172cc0_avatar_pose.cpp` | done, compared completely with the input |
| 00179650 | drawAvatarMirror | mirror glass and handle | `00166c08_avatar_mirror.cpp` | done |
| 00179ad0 | drawStill | paused game picture around the menu | `00179ad0_still_draw.cpp` | done |
| 0017a184 | drawControllers | both controllers with moving parts | `00161ae4_controller_models.cpp` | done |
| 0017a928 | drawSnapGhost | dark ghost where a dragged window will snap to | `0016133c_panel_layout_helpers.cpp` | done |
| 0017ac08 | drawV57Frame | glowing frame around window and dock | `0016133c_panel_layout_helpers.cpp` | done (difference of two glow strengths UNSURE) |
| 0017aea8 | drawPanels | all eight panels of one eye | `0017aea8_panels_draw.cpp` | done, compared completely with the input; Rift and SteamVR parts LEFT OUT |
| 0017d724 | drawTrackedHands | hands in the home | `001654e8_hand_tracking.cpp` | done |
| 0017d934 | drawPinchArrows | cone between the fingers | `00162064_pinch_arrow.cpp` | done |
| 0017ddfc | drawPassthroughHands | hand outline over passthrough | `001654e8_hand_tracking.cpp` | done |
| 0017e174 | drawControllerHands | hands that hold the controllers | `0017e174_controller_hands.cpp` | done, compared |
| 0017eff0 | drawPointer | ray and cursor | `0017eff0_pointer_and_overlays.cpp` | done, compared; Rift ray LEFT OUT |
| 001801dc | drawPassthroughEdges | black fades at both eye edges while passthrough is on | `00180744_capture.cpp` | done |
| 00180308 | drawNightDisplay | warm tint over the whole eye | `0017eff0_pointer_and_overlays.cpp` | done, compared |
| 00180448 | drawColourFilter | colour filter 1 to 4 over the whole eye | `0017eff0_pointer_and_overlays.cpp` | done, compared |
| 001805dc | drawBlackCover | fade to black | `0017eff0_pointer_and_overlays.cpp` | done, compared |
| 00180744 | takePhoto | framebuffer to Java onPhoto | `00180744_capture.cpp` | done |
| 001808f0 | recordVideoFrame | eye texture to the encoder surface | `00180744_capture.cpp` | done |
| 00180aec | shareFrame | 640 x 360 picture for a live party | `00180744_capture.cpp` | done |
| 001811a0 | phoneHeadRotation | sensor and swipes to head orientation | `001811a0_phone_head.cpp` | done |
| 001814ac | blendFingerPoses | mix of two hand poses | `00165bb0_controller_finger_poses.cpp` | done |
| 00181874 | loadRiftDock | models and pictures of rift2/ | named in `0016f230_gpu_layer.cpp` | LEFT OUT |
| 00181b40 | hitRiftMesh | ray against triangles | named in `0016f230_gpu_layer.cpp` | LEFT OUT |
| 00181d48 | riftBeltPose | pose of the belt | named in `0016f230_gpu_layer.cpp` | LEFT OUT |
| 00181fac | loadRmsh | .rmsh model file | named in `0016f230_gpu_layer.cpp` | LEFT OUT |
| 00182620 | hitSteamWindows | ray against SteamVR windows | named in `0016f230_gpu_layer.cpp` | LEFT OUT |

## Library and compiler code (not translated)

| Address | What it is |
|---|---|
| 001642d4 | std::vector<0x30-byte vertex> constructor with size |
| 001644a0, 001645d8, 001652dc, 001652f0, 0018260c | throws std::length_error("vector") |
| 001644b4 | std::vector<uint16_t>::assign(range) |
| 00165304 | std::string != const char* |
| 00180f9c | std::vector<8-byte item>::push_back |
| 0018110c, 00181120, 00181170 | std::length_error("basic_string"): throw and constructor |
