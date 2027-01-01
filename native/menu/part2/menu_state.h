// Globals and functions of other parts that part 2 uses.
#pragma once
#include <atomic>
#include <mutex>
#include <unordered_map>
#include <vector>
#include <dlfcn.h>
#include "types.h"

// ---- real OpenXR runtime (part 5) ----
void fn_0014dab8_loadRuntime();                     // opens the real library once
extern void* g_001a4480;                                // its dlopen handle
extern std::atomic<PFN_xrGetInstanceProcAddr> g_001a4470;
extern std::atomic<XrInstance> g_001a4478;

// Inline in every wrapper: first xrGetInstanceProcAddr of the runtime, then dlsym.
template <class F> static inline F realFunction(const char* name) {
    fn_0014dab8_loadRuntime();
    if (!g_001a4480) return nullptr;
    if (PFN_xrGetInstanceProcAddr get = g_001a4470) {
        PFN_xrVoidFunction f = nullptr;
        if (get(g_001a4478, name, &f) >= 0 && f) return (F)f;
    }
    return (F)dlsym(g_001a4480, name);
}

// ---- session ----
extern XrInstance g_0019a3b8;
extern XrSession g_0019a3c0;                            // session of the game
extern XrSpace g_0019a4d8;                              // base space for all menu poses
extern XrSpace g_0019a4e0;                              // head (view) space
extern XrActionSet g_0019a4e8, g_0019a4f0;              // action sets of the layer: menu button, menu input
extern ShimActions g_0019a4f8;
extern XrSpace g_0019a5f0[2], g_0019a600[2];            // aim and grip spaces of the layer
extern bool g_0019a709;                                 // the action sets of the layer are attached
extern XrTime g_0019b798;                               // predictedDisplayTime of the last xrWaitFrame
extern XrPath g_0019a9d0, g_0019a9d8;                   // /user/hand/left, /user/hand/right
extern XrPath g_0019a9e0;                               // /interaction_profiles/oculus/touch_controller
extern XrPath g_0019a9e8, g_0019a9f0;                   // /user/detached_controller_meta/left, .../right
extern XrPath g_0019a9f8[2];                            // last real controller profile of each hand
extern XrPath g_0019aa08;                               // profile suggested by the game (part 1), wins over g_0019a9e0
extern bool g_0019aa13, g_0019aa14[2], g_0019aa17;      // each log text is written once; part 1 clears them as 32 bit words

// ---- actions of the game, all guarded by g_0019aa20 ----
extern std::mutex g_0019aa20;
extern std::unordered_map<XrAction, GameAction> g_0019aa48;
extern std::unordered_map<XrSpace, GameSpace> g_0019aa70;
extern std::unordered_map<uint64_t, float> g_0019aa98;     // last float given to the game, key action * 4 + hand
extern std::unordered_map<uint64_t, uint8_t> g_0019aac0;   // last click: 1 up, 2 down
extern std::mutex g_001a45b0;
extern std::unordered_map<uint64_t, XrReferenceSpaceType> g_001a45d8;   // reference spaces of the game (filled in part 4)

// ---- input ----
extern ControllerInput g_0019a610[2];
extern std::mutex g_0019a850;
extern BareHand g_0019a878[2];
extern int g_0019b70c;                                  // hand that points
extern bool g_0019a770, g_0019a771;                     // menu button and B were down in the last frame

// ---- menu ----
extern std::atomic<bool> g_0019a750;                    // the app is authorised, the menu may open
extern std::atomic<bool> g_0019a760;                    // the menu is open
extern std::atomic<bool> g_0019a7b8;                    // hides ray and cursor (UNSURE: reason, set in another part)
extern std::atomic<bool> g_001a4418;                    // request: open or close the menu
extern std::atomic<bool> g_001a4420;                    // request: place the panels again
extern std::atomic<uint32_t> g_0019b708;                // request: bit 0..2 vibration, bit 2 also grab panel (bits 8..15)
extern float g_0019a764;                                // opening animation 0 .. 1
extern bool g_0019a772;                                 // the panels have a place
extern uint8_t g_0019a794;                              // wide main window
extern int g_0019a798;                                  // menu version, 6 = SteamVR style
extern float g_0019a79c;                                // vibration strength
struct LayoutAnchor { Vec3 pos; Quat rot; float scale; };     // 0x20
extern LayoutAnchor g_0019a774;                               // place of the whole layout
extern bool g_001a4414;                                 // linked with libmetulas_xr.so through "metulasMenuLink"
extern uint8_t g_001a4424;                              // open state last reported to it
extern void (*g_001a4528)(bool open);                  // MenuLinkTable::onMenuOpen
extern int (*g_001a4530)();                             // MenuLinkTable::pointerState: 0 = no hand may point, 1 = only the right one
extern uint8_t g_001a4428;                              // the last PadMessage was not zero
extern uint8_t g_001a442c;                              // trigger was down in the last frame

extern Panel g_0019aae8[7];
extern PanelPose g_0019b300[7];                         // normal place of each panel
extern PanelCustomPose g_0019b3e0[7];                   // place chosen by the user
extern PanelHitRects g_0019b4dc[7];
extern PanelGrab g_0019b69c;
extern Pointer g_0019b710;

// ---- hands on the controllers ----
extern bool g_0019a26c;                                 // hand_poses.bin is loaded
extern bool g_0019a26d[2];                              // g_00199cbc is valid
extern float g_0019a270[2];                             // smoothed "finger on the trigger"
extern HandPoseLibrary g_0019143c[2];
extern HandPose g_00199cbc[2];                          // drawn pose

// ---- SteamVR style menu ----
extern SceneState g_0019b7a8;
extern struct ScenePublished {
    std::mutex lock;                                    // +0x00
    SceneState state;                                   // +0x28
    std::atomic<bool> valid;                            // +0x205c
} g_0019d7dc;
extern std::mutex g_0018f648;
extern SceneGrab g_0018f670;
extern bool g_0018f728[2];                              // trigger of the hand is down
extern double g_0018f730[2];                            // when it went down
extern Vec3 g_0018f740[2];                              // pose of the hand at that moment
extern Quat g_0018f758[2];
extern int g_0018f4b0;                                  // id of the window that holds the pointer, starts at -1
extern std::mutex g_001a48a8;                           // guards the next three
extern std::vector<float> g_001a48d0;                   // 29 floats for each window, from the app
extern int g_001a48e8;
extern Vec2 g_001a48ec;
extern XrSwapchain g_001a4918;                          // atlas of the windows
extern ScenePointer g_001a4930[2];
extern Vec3 g_001a4980;                                 // head
extern double g_001a4990;                               // time of the poses in seconds
extern double g_001a4490;                               // last time a window was under the ray
extern float g_001a4438, g_0018f4a8, g_001a443c;        // head position x, y (starts at 1.6), z
extern float g_001a4440, g_001a4444, g_001a4448, g_0018f4ac;   // head rotation x, y, z, w (starts at 1)
struct HandAnchor { Vec3 pos; Quat rot; };              // 0x1c
extern HandAnchor g_001a4628[2];                        // grip poses
extern HandAnchor g_001a4660[2];                        // aim poses

// ---- functions of other parts ----
void fn_0012e6d8_updateBareHands(float dt, XrTime time);                                  // part 1
void fn_00130308_sendMessage(uint8_t type, const void* data, uint32_t size);              // part 1
PFN_xrPathToString fn_00130e58_pathToString();                                             // part 1, like realFunction
void fn_00143314_placeMenu(XrTime time);                                                  // part 3
// Ray against a panel, flat or curved. Out: distance, pixel x, pixel y, hit point.
bool fn_0014d500_hitPanel(Vec3 pos, Vec3 dir, int panel, float* distance, float* x, float* y, Vec3* hit);   // part 4
bool fn_0014d9a0_insideHitRects(float x, float y, int panel);                             // part 4
void fn_0014ee2c_setLayoutAnchor(Vec3 pos, Quat rot, float scale, bool atOnce);           // part 5
void fn_0014f204_layoutPanels(bool atOnce);                                               // part 5
float fn_00150658_dockTilt();                                                        // part 5, tilt of panel 1
void fn_00150d2c_sendHeadAndHands(XrTime time);                                             // part 5
void fn_00151594_toggleMenu(XrTime time);                                                 // part 5
void fn_00151704_vibrate(float strength, uint32_t hand, int64_t nanoseconds);             // part 5
void fn_00151824_blendHandPose(float t, HandPoseJoint* out, const HandPoseJoint* a, const HandPoseJoint* b, int first, int last);
Quat fn_00151a54_quatFromAxes(Vec3 right, Vec3 up);                                       // part 5
SceneHit fn_00151b88_hitScene(Vec3 pos, Vec3 dir, int onlyId);                 // part 5, onlyId < 0 = all interactive

// ---- functions of this part used in several files ----
bool fn_00137e0c_isShimAction(XrAction action);
BareHand fn_00138340_bareHand(int hand);

static inline bool sceneMode() { return g_0019a798 == 6 && !g_001a4414; }
