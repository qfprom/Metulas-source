// Globals and functions that part 1 uses. Part 1 also DEFINES the globals (globals.cpp), because their constructors
// run in its static initialiser. std::atomic stands for every global the machine code reads with ldar / writes with stlr.
#pragma once
#include <android/log.h>
#include <dlfcn.h>
#include <time.h>
#include "types.h"

#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, "MetulasShim", __VA_ARGS__)    // 4
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, "MetulasShim", __VA_ARGS__)    // 5
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, "MetulasShim", __VA_ARGS__)   // 6

// ---------------------------------------------------------------- the real runtime
extern std::mutex g_001a4538;                               // guards the loading (fn_0014dab8)
extern void* g_001a4480;                                    // dlopen handle
extern PFN_xrGetInstanceProcAddr g_001a4470;                // its xrGetInstanceProcAddr, may be null
extern std::atomic<XrInstance> g_001a4478;                  // instance for lookups
extern JavaVM* g_001a4458;
extern jobject g_001a4460;                                  // activity or context of the game, global reference
extern MenuLinkTable g_001a4518;
extern bool g_001a4414;                                     // linked with libmetulas_xr.so: both callbacks are there
extern std::atomic<bool> g_001a4410;                        // room walls are on (part 5 sets it)

// ---------------------------------------------------------------- session
extern XrInstance g_0019a3b8;
extern XrSession g_0019a3c0;
extern int32_t g_0019a3c8;                                  // graphics API of the game: 0 none, 1 OpenGL ES, 2 Vulkan
extern bool g_0019a3d0;                                     // Vulkan upload objects exist (fn_0015880c)
// Vulkan: g_0019a3d8 .. g_0019a4c7. functions[]: 0 vkGetPhysicalDeviceMemoryProperties, 1 vkGetDeviceQueue,
// 2 vkCreateCommandPool, 3 vkAllocateCommandBuffers, 4 vkCreateFence, 5 vkResetFences, 6 vkWaitForFences,
// 7 vkCreateBuffer, 8 vkGetBufferMemoryRequirements, 9 vkAllocateMemory, 10 vkBindBufferMemory, 11 vkMapMemory,
// 12 vkBeginCommandBuffer, 13 vkEndCommandBuffer, 14 vkResetCommandBuffer, 15 vkCmdPipelineBarrier,
// 16 vkCmdCopyBufferToImage, 17 vkQueueSubmit
extern GameVulkan g_0019a3d8;
extern bool g_0019a4c8;                                     // XR_KHR_composition_layer_cylinder is on
extern bool g_0019a4c9;                                     // XR_KHR_android_surface_swapchain
extern bool g_0019a4ca;                                     // XR_FB_composition_layer_settings
extern bool g_0019a4cb;                                     // XR_KHR_composition_layer_color_scale_bias
extern bool g_0019a4cc;                                     // XR_EXT_hand_tracking
extern bool g_0019a4cd;                                     // XR_FB_hand_tracking_mesh
extern bool g_0019a4ce;                                     // XR_FB_passthrough
extern bool g_0019a4cf;                                     // XR_FB_display_refresh_rate
extern bool g_0019a4d0;                                     // XR_EXT_performance_settings
extern XrSpace g_0019a4d8;                                  // own LOCAL space, base of all menu poses
extern XrSpace g_0019a4e0;                                  // own VIEW space
extern XrActionSet g_0019a4e8;                              // metulas_toggle_set
extern XrActionSet g_0019a4f0;                              // metulas_ui_set
extern ShimActions g_0019a4f8;
extern XrSpace g_0019a5f0[2];                               // aim
extern XrSpace g_0019a600[2];                               // grip
extern ControllerInput g_0019a610[2];
extern bool g_0019a708;                                     // the runtime took our bindings
extern bool g_0019a709;                                     // our action sets are attached
extern int32_t g_0019a70c;                                  // XrSessionState
extern int64_t g_0019a710;                                  // ms, start of FOCUSED
extern int64_t g_0019a718;                                  // ms, last toggle by the Meta button
extern int64_t g_0019a720;                                  // ms, last toggle; the host's open state is ignored for 400 ms
extern std::atomic<int64_t> g_0019a728;                     // ms, last xrSyncActions of the game
extern std::atomic<bool> g_0019a730;                        // the host told the game to close
extern int64_t g_0019a738;                                  // ms, first frame
extern int64_t g_0019a740;                                  // ms, last frame
extern float g_0019a748;                                    // ms of steady frames
extern float g_0019a74c;                                    // seconds until the game was loaded, -1 until then
extern XrTime g_0019b798;                                   // predictedDisplayTime of the last xrWaitFrame
extern XrTime g_0019b7a0;                                   // the one used for the last input update

// ---------------------------------------------------------------- menu
extern std::atomic<bool> g_0019a750;                        // the host answered the handshake
extern uint64_t g_0019a758;                                 // number sent in the handshake
extern std::atomic<bool> g_0019a760;                        // menu is open
extern float g_0019a764;                                    // opening animation 0 .. 1
extern int64_t g_0019a768;                                  // ms, last input update
extern bool g_0019a770, g_0019a771;                         // menu button and B were down in the last frame
extern bool g_0019a772;                                     // the menu has a place
extern struct LayoutAnchor { Vec3 pos{}; Quat rot; float scale = 0.58f; } g_0019a774;
extern uint8_t g_0019a794;                                  // wide main window
extern int32_t g_0019a798;                                  // menu version, 6 = SteamVR style
extern float g_0019a79c;                                    // vibration strength
extern std::atomic<float> g_0019a7a0;                       // world scale: wanted
extern std::atomic<float> g_0019a7a4;                       // world scale: now
extern std::atomic<float> g_0019a7a8;                       // floor shift: now
extern std::atomic<float> g_0019a7ac;                       // field of view factor
extern int64_t g_0019a7b0;                                  // ms, menu was opened
extern std::atomic<bool> g_0019a7b8;                        // hides ray and cursor
extern std::atomic<float> g_0019a7bc;                       // render resolution factor
extern std::atomic<bool> g_0019a7c0;                        // night colours
extern std::atomic<uint32_t> g_0019a7c4;                    // colour filter 0 .. 7
extern std::atomic<uint32_t> g_0019a7c8;                    // eye for recording, 1 = right
extern std::atomic<uint32_t> g_0019a7cc;                    // render flags, 8 bits
extern std::atomic<float> g_0019a7d0;                       // refresh rate: wanted
extern std::atomic<uint32_t> g_0019a7d4;                    // counter: place the menu again
extern std::atomic<float> g_0019a7d8;                       // floor shift: wanted
extern std::atomic<float> g_0019a7dc;                       // brightness
extern float g_0019a7e0;                                    // refresh rate: requested last
extern uint32_t g_0019a7e4;                                 // render flags: applied
extern int32_t g_0019a7e8;                                  // g_0019a7d4: seen
extern struct RealFov { XrFovf eye[2]; bool known; } g_0019a7ec;                      // known: g_0019a80c
extern struct WarpSettings { float y3 = 0, x0 = 0.85f, x1 = 0, x2 = 3, x3 = 0.85f, y0 = 0, y1 = 3; } g_0019a810;
extern XrFovf g_0019a82c[2];                                // field of view given to the game (part 4)
extern float g_0019a84c;                                    // scale used for it
extern Panel g_0019aae8[7];
extern PanelPose g_0019b300[7];
extern PanelCustomPose g_0019b3e0[7];
extern PanelHitRects g_0019b4dc[7];
extern PanelGrab g_0019b69c;
extern std::atomic<uint32_t> g_0019b708;                    // request of the host: bits 0..2 vibration, bits 8..15 panel
extern int32_t g_0019b70c;                                  // hand that points
extern Pointer g_0019b710;
extern bool g_0019b748;                                     // the menu swapchains exist
extern int64_t g_0019b750;                                  // their format

// ---------------------------------------------------------------- bare hands
extern std::mutex g_0019a850;                               // guards the next five
extern BareHand g_0019a878[2];
extern XrTime g_0019a9b8;                                   // display time of the last update
extern int64_t g_0019a9c0;                                  // ms of the last update
extern float g_0019a9c8;                                    // seconds the left palm pinch has been held
extern bool g_0019a9cc;                                     // it has been used, wait for the release
extern HandMesh g_0018f9d8[2];
extern XrHandTrackerEXT g_00190720[2];
extern PFN_xrLocateHandJointsEXT g_00190730;
extern Mat4 g_00190738[2][26];                              // joint pose * inverse bind
extern bool g_00191438[2];                                  // the hand was seen in this update

// ---------------------------------------------------------------- hands drawn in the game
extern bool g_0018f7e0, g_0018f7e1;                         // the GL objects exist; the game uses Vulkan
extern uint8_t g_0018f7e2[0x36];                            // EGL and GL objects, see part4/hands_layer.h
extern GLint g_0018f818[24];                                // uniform locations
extern uint8_t g_0018f878[8];                               // vertex array and buffer of ray and cursor
extern std::mutex g_0018f880;                               // guards the next seven
extern bool g_0018f8a8;                                     // new controller model, not uploaded yet
extern int32_t g_0018f8ac;                                  // its number
extern std::vector<uint8_t> g_0018f8b0;                     // mesh file
extern int32_t g_0018f8c8, g_0018f8cc;                      // width and height of both textures
extern std::vector<uint8_t> g_0018f8d0, g_0018f8e8;         // RGBA
extern uint8_t g_0018f900[0xd8];                            // uploaded model, see part4/hands_layer.h
extern HandPoseLibrary g_0019143c[2];
extern HandPose g_00199cbc[2];
extern bool g_0019a26c;                                     // g_0019143c is filled
extern bool g_0019a26d[2];
extern float g_0019a270[2];
extern bool g_0019a278;                                     // the next six exist
extern XrSwapchain g_0019a280, g_0019a288;                  // 640 x 640, left and right eye
extern std::vector<GLuint> g_0019a290, g_0019a2a8;
extern std::vector<VkImage> g_0019a2c0, g_0019a2d8;
extern std::vector<uint8_t> g_0019a2f0;                     // 640 x 640 RGBA
extern XrSwapchain g_0019a308;                              // 320 x 128
extern std::vector<GLuint> g_0019a310;
extern std::vector<VkImage> g_0019a328;
extern XrSwapchain g_0019a340, g_0019a348;                  // 16 x 16, 512 x 768
extern std::vector<GLuint> g_0019a350, g_0019a368;
extern std::vector<VkImage> g_0019a380, g_0019a398;
extern bool g_0019a3b0, g_0019a3b1;                         // g_0019a340 and g_0019a348 were filled

// ---------------------------------------------------------------- actions of the game
extern XrPath g_0019a9d0, g_0019a9d8;                       // /user/hand/left, /user/hand/right
extern XrPath g_0019a9e0;                                   // /interaction_profiles/oculus/touch_controller
extern XrPath g_0019a9e8, g_0019a9f0;                       // /user/detached_controller_meta/left and right
extern XrPath g_0019a9f8[2];                                // last real controller profile of each hand
extern XrPath g_0019aa08;                                   // controller profile the game suggested bindings for
extern std::atomic<bool> g_0019aa10;                        // tell the game that the interaction profile changed
extern uint8_t g_0019aa11[7];                               // "log only once" flags: [0..1] per hand (part 4), [2] aa13 and
                                                            // [3..4] aa14 per hand and [6] aa17 (part 2), [5] aa16 (part 4)
extern uint64_t g_0019aa18;                                 // only ever set to 0
extern std::mutex g_0019aa20;                               // guards the four maps
extern std::unordered_map<XrAction, GameAction> g_0019aa48;
extern std::unordered_map<XrSpace, GameSpace> g_0019aa70;
extern std::unordered_map<uint64_t, float> g_0019aa98;      // last float given to the game
extern std::unordered_map<uint64_t, uint8_t> g_0019aac0;    // last click given to the game

// ---------------------------------------------------------------- link with the home app
extern std::atomic<bool> g_0019b758;                        // the link thread shall run
extern std::atomic<bool> g_0019b759;                        // connected
extern std::atomic<uint32_t> g_0019b75c;                    // bits 0 and 1: who wants pictures
extern std::atomic<bool> g_0019b760, g_0019b761, g_0019b762;   // photo wanted (message 11); last picture wanted, then leave the game; the game is being left
extern int g_0019b764;                                      // socket, -1 when closed
extern std::mutex g_0019b768;                               // guards the socket
extern pthread_t g_0019b790;
extern std::atomic<int32_t> g_001a4430;                     // number of the link thread that may run
extern std::atomic<int32_t> g_001a4434;                     // number of the newest "game is stopping" request
extern std::atomic<bool> g_001a441c;                        // the game is stopping
extern std::atomic<bool> g_001a4420;                        // request: place the panels again
extern uint64_t g_001a44b8[3];                              // used sizes of panels 2, 4, 5 in the last message 0a

// ---------------------------------------------------------------- SteamVR style menu and pictures of the home app
extern SceneState g_0019b7a8;
extern struct ScenePublished { std::mutex lock; SceneState state; std::atomic<bool> valid{false}; } g_0019d7dc;
extern std::mutex g_0018f648;                               // guards g_0018f670
extern SceneGrab g_0018f670;
extern std::mutex g_0018f4b8;                               // part 3: LiveRequest
extern uint8_t g_0018f4e0[0x28];                            // rest of it
extern std::mutex g_001a48a8;                               // guards the next seven
extern std::vector<float> g_001a48d0;                       // 29 floats per window
extern int32_t g_001a48e8;                                  // number of windows
extern Vec2 g_001a48ec;                                     // size of the atlas
extern int64_t g_001a48f8;                                  // "steam" surface: ticket
extern int32_t g_001a4900[2];                               //                  size
extern std::atomic<int32_t> g_001a4908;                     //                  version
extern ExternalPicture g_001a4808[2];
extern CaptureQueue g_001a4778;
extern CaptureState g_001a4998;
extern CaptureVk g_001a4ba8;
extern std::mutex g_001a4560;                               // guards g_001a4588
extern std::unordered_map<uint64_t, GameSwapchain> g_001a4588;    // key: XrSwapchain as a plain number
extern FovWarp g_001a4c08;
extern FovWarpVkTable g_001a4d98;
extern std::mutex g_001a45b0;                               // guards g_001a45d8
extern std::unordered_map<uint64_t, XrReferenceSpaceType> g_001a45d8;    // reference spaces of the game (filled in part 4)
extern std::mutex g_001a4600;                               // guards the ring g_0018f548 of part 3
extern RoomWalls g_001a4e88;

// ---------------------------------------------------------------- functions of other parts
bool fn_00137e0c_isShimAction(XrAction action);                                                // part 2
void fn_00131f08_frameUpdate(float dt, XrTime time);                                           // part 2
int fn_0014d14c_pressMenu(int press);                                                          // part 4
bool fn_0014d284_rayHitsMenu(const float* pos, const float* dir);                              // part 4
void fn_0014dab8_loadRuntime();                                                                // part 5
void* fn_0014ed8c_graceThread(void* number);                                                   // part 5
void fn_0014ee2c_setLayoutAnchor(Vec3 pos, Quat rot, float scale, bool atOnce);                // part 5
void fn_0014f204_layoutPanels(bool atOnce);                                                    // part 5
void fn_0014ff60_liveRequest(const void* data, uint32_t size);                                 // part 5, message 21
void fn_0014ffc4_externalPicture(const void* data, uint32_t size);                             // part 5, message 22
void fn_001500f4_startIntentUri(const std::string& uri);                                       // part 5, message 16
void fn_001503cc_startFinishThread();                                                          // part 5, message 0c
void fn_00150d2c_sendHeadAndHands(XrTime time);                                                // part 5
void* fn_00151330_returnToGameThread(void*);                                                   // part 5
// Captures of the "add one binding" lambda. Its body exists twice: fn_00130ed4 here and fn_00151450 in part 5.
struct BindingAdder { const PFN_xrStringToPath* toPath; const XrInstance* instance; std::vector<XrActionSuggestedBinding>* out; };
void fn_00151450_addBinding(const BindingAdder* self, XrAction action, const char* path);      // part 5

// ---------------------------------------------------------------- functions of this part used in several files
void fn_00129148_beginMetulasCall(MetulasCallGuard* guard);
void fn_001293f0_endMetulasCall(MetulasCallGuard* guard);
void fn_0012a2c4_destroyFovWarp(bool deviceAlive);
void fn_0012a7b4_resetState();
void fn_0012ac70_createActions(XrInstance instance);
void fn_0012bc84_panelDefaults();
void* fn_0012c0f4_linkThread(void* number);
void fn_0012e6d8_updateBareHands(float dt, XrTime time);
void fn_0012fe14_launchPackage(const char* package, bool finishGame);
void fn_00130264_sendMenuOpened(XrTime time);
int fn_001302bc_startReturnThread();
void fn_00130308_sendMessage(uint8_t type, const void* data, uint32_t size);

// Inlined at every use in the binary: first xrGetInstanceProcAddr of the real runtime, then dlsym.
template <class F> F realFunction(const char* name) {
    fn_0014dab8_loadRuntime();
    if (!g_001a4480) return nullptr;
    if (g_001a4470) {
        PFN_xrVoidFunction f = nullptr;
        if (g_001a4470(g_001a4478, name, &f) >= 0 && f) return (F)f;
    }
    return (F)dlsym(g_001a4480, name);
}
#define REAL_XR(name) realFunction<PFN_##name>(#name)

inline int64_t nowMs() {
    timespec t{};
    clock_gettime(CLOCK_MONOTONIC, &t);
    return t.tv_nsec / 1000000 + t.tv_sec * 1000;
}
// Inlined: JNIEnv of this thread; *attached tells if it has to be detached again.
inline JNIEnv* threadEnv(JavaVM* vm, bool* attached) {
    JNIEnv* env = nullptr;
    *attached = false;
    if (vm->GetEnv((void**)&env, JNI_VERSION_1_6) != JNI_OK) *attached = vm->AttachCurrentThread(&env, nullptr) == JNI_OK;
    return env;
}
