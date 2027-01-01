// Globals of start-up, EGL, OpenXR session and GL programs (00140540, 001445c8, 00144ac0, 00145a88, 00146984, 00148e48).
#pragma once
#include "part1_common.h"

// ---- OpenXR extensions that the runtime offers and that were enabled
extern bool g_001c0468;   // XR_EXT_local_floor
extern bool g_001c0469;   // XR_FB_passthrough (cleared again when the system does not support it)
extern bool g_001c046a;   // XR_EXT_hand_tracking
extern bool g_001c046b;   // XR_FB_hand_tracking_mesh
extern bool g_001c046c;   // XR_FB_hand_tracking_aim
extern bool g_001c046d;   // XR_EXT_hand_tracking_data_source
extern bool g_001c046e;   // XR_FB_display_refresh_rate
extern bool g_001c046f;   // XR_EXT_performance_settings
extern bool g_001c0470;   // XR_META_touch_controller_plus
extern bool g_001c0471;   // XR_FB_touch_controller_pro
extern bool g_001c0472;   // never set: the only write in the library stores 0, so the battery block of 0014a984 never runs
extern bool g_001c0473;   // XR_BD_controller_interaction (Pico)

// ---- actions
extern XrActionSet g_001c0580;
extern XrAction g_001c0588, g_001c0590;               // aim, grip
extern XrAction g_001c0598, g_001c05a0;               // trigger, squeeze
extern XrAction g_001c05a8, g_001c05b0;               // thumby, thumbx
extern XrAction g_001c05b8, g_001c05c0, g_001c05c8;   // menu, back, haptic
extern XrAction g_001c05d0, g_001c05d8, g_001c05e0;   // button1 (A, X), button2 (B, Y), stick click
extern XrAction g_001c05e8, g_001c05f0, g_001c05f8;   // touch_button1, touch_button2, touch_stick
extern XrAction g_001c0600, g_001c0608;               // touch_trigger, touch_rest

// ---- swapchains
struct EyeTarget {                                    // 0x48, g_001c04a0[2]
    XrSwapchain swapchain;                            // +00
    int32_t w, h;                                     // +08 +0c
    std::vector<XrSwapchainImageOpenGLESKHR> images;  // +10
    std::map<GLuint, GLuint> fbo;                     // +28 texture -> framebuffer
    GLuint depth;                                     // +40
};
extern EyeTarget g_001c04a0[2];
extern int64_t g_001c0488;                            // swapchain format
extern XrSwapchain g_001c0498;                        // 64 x 64 static picture: red recording dot
extern XrViewConfigurationView g_001c0530[2];
extern uint32_t g_001c0c34, g_001c0c38;               // size of the left eye target
extern bool g_001c0c32;                               // swapchains were destroyed, build them again (done in 0014a984)

// ---- passthrough, refresh rate, performance
extern XrPassthroughFB g_001c0788;  extern XrPassthroughLayerFB g_001c0790;
extern bool g_001c0798;                               // passthrough is running
extern PFN_xrCreatePassthroughFB g_001c07a0;          extern PFN_xrDestroyPassthroughFB g_001c07a8;
extern PFN_xrPassthroughStartFB g_001c07b0;           extern PFN_xrPassthroughPauseFB g_001c07b8;
extern PFN_xrCreatePassthroughLayerFB g_001c07c0;     extern PFN_xrDestroyPassthroughLayerFB g_001c07c8;
extern PFN_xrPassthroughLayerResumeFB g_001c07d0;     extern PFN_xrPassthroughLayerPauseFB g_001c07d8;
extern PFN_xrPassthroughLayerSetStyleFB g_001c07e0;
extern int32_t g_001c07e8;                            // last passthrough style, -1 = none
extern PFN_xrRequestDisplayRefreshRateFB g_001c07f0;  extern PFN_xrGetDisplayRefreshRateFB g_001c07f8;
extern PFN_xrPerfSettingsSetPerformanceLevelEXT g_001c0800;
extern std::vector<float> g_001c0808;                 // refresh rates in Hz
extern PFN_xrCreateHandTrackerEXT g_001ce3d0; extern PFN_xrLocateHandJointsEXT g_001ce3d8; extern PFN_xrGetHandMeshFB g_001ce3e0;

// ---- EGL functions, recorder, sensor
extern PFNGLFRAMEBUFFERTEXTURE2DMULTISAMPLEEXTPROC g_001c0410;
extern PFNGLRENDERBUFFERSTORAGEMULTISAMPLEEXTPROC  g_001c0418;
extern PFNEGLPRESENTATIONTIMEANDROIDPROC           g_001c0420;
extern EGLSurface g_001c0d38;  extern ANativeWindow* g_001c0d40;   // video encoder surface
extern int g_001c0d48, g_001c0d4c;                    // its size
extern int g_001c0d50;                                // frames written to the video encoder, counted in 001808f0
extern ASensorManager* g_001c0dc0; extern const ASensor* g_001c0dc8; extern ASensorEventQueue* g_001c0dd0;

// ---- state
extern int32_t g_001bbb94;                            // number of the loaded home environment, -1 = none
extern float g_001bbbb0;                              // fade of the home environment 0..1: falls with 4 per s before a change, rises in 0.35 s (0014a984)
extern uint64_t g_001c0c50;                           // cleared at session start
extern bool g_001cdf04, g_001cdf05, g_001cdf06;       // 05 hand tracking ready, 06 hand poses loaded
extern GLuint g_001ce164, g_001ce168;                 // framebuffer and texture that 0014a984 makes on demand
extern GLuint g_001ce3b8[2];                          // two buffers that 0014a984 makes on demand
struct JointPose { float v[7]; };                     // 0x1c
extern JointPose g_001c5678[2][24][26];               // controllers/hand_poses.bin: [hand][pose][joint]

// ---- Java method ids of MainActivity (static class object is the activity's class)
extern jmethodID g_001bc028, g_001bc030, g_001bc038, g_001bc040, g_001bc048, g_001bc050, g_001bc058, g_001bc060, g_001bc068,
    g_001bc070, g_001bc078, g_001bc080, g_001bc088, g_001bc090, g_001bc098, g_001bc0a0, g_001bc0a8, g_001bc0b0, g_001bc0b8,
    g_001bc0c0, g_001bc0c8, g_001bc0d0, g_001bc0d8, g_001bc0e0, g_001bc0e8, g_001bc0f0, g_001bc0f8, g_001bc100, g_001bc108,
    g_001bc110, g_001bc118, g_001bc120, g_001bc128, g_001bc130, g_001bc138, g_001bc140, g_001bc158;
extern jfloatArray g_001bc148, g_001bc160, g_001bc1b8, g_001bc1c0;   // 32, 1178, 73 and 16 floats
extern jobject g_001bc170[8];                         // int[] of the pixels of panel i (Java frontPixels), or null
extern jintArray g_001bc1b0;                          // 16 ints for takeUploads
