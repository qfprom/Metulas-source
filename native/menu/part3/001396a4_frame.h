// Shared declarations for the conversion of xrEndFrame (001396a4..00143314) and fn_00143314_placeMenu.
//
// The binary has ONE function xrEndFrame. Here it is divided into stages, one or two per file; the division and the
// struct FrameLocals (local variables that more than one stage needs) are ours. 001396a4_xrEndFrame.cpp has the order.
//
// Where the machine code uses ldar / stlr on a global, the global is std::atomic (default order). Inlined vector and
// quaternion arithmetic was folded back into the helpers below; "+ 0.0f" and "* 0.0f" leftovers were dropped.
#pragma once
#include <unistd.h>
#include <algorithm>
#include <deque>
#include "../part1/globals.h"

// ---------------------------------------------------------------- maths (names as in decomp/native/part1/part1_common.h)
inline Vec3 operator+(Vec3 a, Vec3 b) { return {a.x + b.x, a.y + b.y, a.z + b.z}; }
inline Vec3 operator-(Vec3 a, Vec3 b) { return {a.x - b.x, a.y - b.y, a.z - b.z}; }
inline Vec3 operator*(Vec3 a, float s) { return {a.x * s, a.y * s, a.z * s}; }
inline float dot(Vec3 a, Vec3 b) { return a.x * b.x + a.y * b.y + a.z * b.z; }
inline Vec3 cross(Vec3 a, Vec3 b) { return {a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x}; }
inline float length(Vec3 a) { return std::sqrt(dot(a, a)); }
inline Vec3 rotate(Quat q, Vec3 v) {
    const Vec3 u{q.x, q.y, q.z}, t = cross(u, v) * 2.0f;
    return v + t * q.w + cross(u, t);
}
inline Quat mul(Quat a, Quat b) {
    return {a.w * b.x + a.x * b.w + a.y * b.z - a.z * b.y, a.w * b.y - a.x * b.z + a.y * b.w + a.z * b.x,
            a.w * b.z + a.x * b.y - a.y * b.x + a.z * b.w, a.w * b.w - a.x * b.x - a.y * b.y - a.z * b.z};
}
inline Quat aboutY(float a) { return {0, sinf(a * 0.5f), 0, cosf(a * 0.5f)}; }
inline float clampf(float v, float lo, float hi) { return fmaxf(fminf(v, hi), lo); }
inline int roundI(float v) { return (int)lroundf(v); }                          // fcvtas: half away from zero
inline Vec3 V(const XrVector3f& v) { return {v.x, v.y, v.z}; }
inline Quat Q(const XrQuaternionf& q) { return {q.x, q.y, q.z, q.w}; }
inline XrPosef pose(Quat q, Vec3 p) { return {{q.x, q.y, q.z, q.w}, {p.x, p.y, p.z}}; }

// ---------------------------------------------------------------- structures
// One window of the 3D menu style, drawn as a quad or cylinder layer from a shared picture.
// part1/types.h has SceneQuad as raw bytes; same layout as SceneQuad in part2/types.h.
struct SceneQuadFields {
    uint8_t pad00[8];                     // +00  id and anchor
    int32_t surface;                      // +08  0: the "steam" surface g_001a4918; n: panel n - 1
    uint8_t pad0c;
    bool    flag1;                        // +0d  multiply alpha by SceneState::laser
    uint8_t pad0e[2];
    float   alpha;                        // +10
    float   r, g, b;                      // +14
    float   radius;                       // +20  curve radius in metres, 0 = flat
    float   tilt;                         // +24  rotation about the local x axis
    float   x0, x1, y0, y1;               // +28
    float   u0, v0, u1, v1;               // +38  v counts from the top
    uint8_t pad48[0x44];                  // +48
    float   world[16];                    // +8c  column major
};
static_assert(sizeof(SceneQuadFields) == sizeof(SceneQuad), "SceneQuad");
inline const SceneQuadFields& fields(const SceneQuad& q) { return (const SceneQuadFields&)q; }

// A picture from the home app (Java surface) that lies in a hole of a panel ("live" in the log).
struct LiveRequest {                      // g_0018f4e0, guarded by g_0018f4b8
    jobject source;                       // +00
    int32_t w, h;                         // +08
    int32_t panel;                        // +10
    float   left, top, right, bottom;     // +14  part of the panel, 0..1, from the top left
};
static_assert(sizeof(LiveRequest) == 0x28, "LiveRequest");
struct LiveLayer {                        // g_0018f508
    jobject   source;                     // +00  last one seen
    XrExtent2Di size;                     // +08
    XrSession session;                    // +10
    XrSwapchain swapchain;                // +18  Android surface swapchain
    jobject   surface;                    // +20  global reference
    int32_t   panel;                      // +28  -1: nothing to show
    float     left, top, right, bottom;   // +2c
};
struct LiveThreadArgs { jobject surface, source; };              // made with new, freed by fn_0015d71c_liveSurfaceThread

// Pose scale and floor shift that the game was given for one display time (written by xrLocateViews).
struct WorldScale { XrTime time; float scale, floor; };          // 0x10
// Changed copies of the game's layers. deques, so that the addresses stay valid.
struct LayerStore {
    std::deque<XrCompositionLayerProjection> projections;                      // +000
    std::deque<std::vector<XrCompositionLayerProjectionView>> views;           // +030
    std::deque<XrCompositionLayerDepthInfoKHR> depthInfos;                     // +060  filled by fn_00152300_copyLayerChain only
    std::deque<XrCompositionLayerSpaceWarpInfoFB> spaceWarps;                  // +090  filled by fn_00152300_copyLayerChain only
    std::deque<XrCompositionLayerQuad> quads;                                  // +0c0
    std::deque<XrCompositionLayerCylinderKHR> cylinders;                       // +0f0
    std::deque<XrCompositionLayerEquirectKHR> equirects;                       // +120
    std::deque<XrCompositionLayerEquirect2KHR> equirects2;                     // +150
    std::vector<const XrCompositionLayerBaseHeader*> layers;                   // +180
    XrFrameEndInfo info{XR_TYPE_FRAME_END_INFO};                               // +198
};
static_assert(sizeof(LayerStore) == 0x1c0, "LayerStore");

// The functions in GameVulkan::functions of part 1, with their types
struct GameVkFunctions {
    PFN_vkGetPhysicalDeviceMemoryProperties GetPhysicalDeviceMemoryProperties;  // +00  g_0019a438
    PFN_vkGetDeviceQueue GetDeviceQueue;
    PFN_vkCreateCommandPool CreateCommandPool;
    PFN_vkAllocateCommandBuffers AllocateCommandBuffers;
    PFN_vkCreateFence CreateFence;
    PFN_vkResetFences ResetFences;                                              // +28  g_0019a460
    PFN_vkWaitForFences WaitForFences;
    PFN_vkCreateBuffer CreateBuffer;
    PFN_vkGetBufferMemoryRequirements GetBufferMemoryRequirements;
    PFN_vkAllocateMemory AllocateMemory;
    PFN_vkBindBufferMemory BindBufferMemory;
    PFN_vkMapMemory MapMemory;
    PFN_vkBeginCommandBuffer BeginCommandBuffer;                                // +60  g_0019a498
    PFN_vkEndCommandBuffer EndCommandBuffer;
    PFN_vkResetCommandBuffer ResetCommandBuffer;
    PFN_vkCmdPipelineBarrier CmdPipelineBarrier;
    PFN_vkCmdCopyBufferToImage CmdCopyBufferToImage;
    PFN_vkQueueSubmit QueueSubmit;                                              // +88  g_0019a4c0
};
static_assert(sizeof(GameVkFunctions) == sizeof(GameVulkan::functions), "GameVulkan::functions");
inline const GameVkFunctions& gameVk() { return (const GameVkFunctions&)g_0019a3d8.functions; }

// Push constants / uniforms of the warp shader, one per eye. z and w of the tangents are swapped between the two APIs.
struct WarpConstants { float realTan[4], gameTan[4], subRect[4], warpX[4], warpY[4]; };
static_assert(sizeof(WarpConstants) == 0x50, "WarpConstants");

// "walls": a boundary with walls and a view of the real room
// part1/types.h has the same structure with fewer fields.
struct RoomWallsFields {                  // g_001a4e88
    bool  enabled;                        // +00
    bool  stationary;                     // +01  circle of 1 m around the user, not a drawn boundary
    bool  hasPolygon;                     // +02
    bool  outside;                        // +03  the head is outside
    bool  passthroughTried;               // +04
    bool  passthroughOn;                  // +05
    float sensitivity;                    // +08
    float floorY;                         // +0c
    float r, g, b;                        // +10
    std::vector<Vec2> polygon;            // +20  x and z in stage space
    XrSession session;                    // +38
    XrSpace stage;                        // +40
    float lastDistance[3];                // +48  head, left hand, right hand; positive inside
    float alpha[4];                       // +54  the fourth wall belongs to the head too (corner)
    float stillSeconds;                   // +64
    Vec3  lastHead;                       // +68
    XrPosef wall[4];                      // +74
    XrTime lastTime;                      // +e8
    XrCompositionLayerQuad quad[4];       // +f0
    XrCompositionLayerColorScaleBiasKHR colour[4];                             // +2b0
    XrPassthroughFB passthrough;          // +370
    XrPassthroughLayerFB passthroughLayer;                                     // +378
    XrCompositionLayerPassthroughFB passthroughInfo;                           // +380
};
static_assert(sizeof(RoomWallsFields) == sizeof(RoomWalls) && offsetof(RoomWallsFields, lastTime) == offsetof(RoomWalls, lastTime), "RoomWalls");

// ---------------------------------------------------------------- globals that part1/globals.h does not have; defined in 001396a4_globals.cpp
extern LiveLayer  g_0018f508;
extern WorldScale g_0018f548[16];         // ring, guarded by g_001a4600
extern uint32_t    g_001a444c;            // entries written to g_0018f548
extern int64_t     g_001a4468;            // ms, last frame with power saving
extern int32_t     g_001a490c;            // version of the "steam" surface that was handed over
extern XrSession   g_001a4910;            // its session
extern XrSwapchain g_001a4918;            // its swapchain
extern jobject     g_001a4920;            // its Java object
extern bool        g_001a4928;            // making it failed
// Static layer structures: they stay valid after xrEndFrame. The last array element, 40, is the "live" picture.
extern SceneState g_001a23d0;             // function-local static copy of g_0019d7dc.state
extern XrCompositionLayerCylinderKHR g_0019f840[41];
extern XrCompositionLayerQuad g_001a0a30[41];
extern XrCompositionLayerColorScaleBiasKHR g_001a1c20[41];
extern XrCompositionLayerSettingsFB g_001a5230[41];
extern XrCompositionLayerCylinderKHR g_001a4698;                 // "live" picture in a curved panel
extern XrCompositionLayerQuad g_001a4708;                        // "live" picture in a flat panel
extern std::vector<uint8_t> g_001a44e8, g_001a4500;              // function-local statics: rows to upload, flipped rows

// ---------------------------------------------------------------- functions of other parts
void  fn_001435d0_capture(const XrFrameEndInfo*, int64_t nowMs, const CaptureScene*);  // recording / casting
bool  fn_001447a4_handsLayer(float fade, const XrFrameEndInfo*, XrCompositionLayerProjection*, XrCompositionLayerProjectionView*);  // hands, controllers, pointer
void  fn_00149588_captureWindows(const std::vector<const XrCompositionLayerBaseHeader*>&, size_t first, std::vector<CaptureWindow>*,
                  float r, float g, float b, float a);
bool  fn_0014a4d4_isFloorSpace(XrSpace);  // floor shift applies to this space
Quat  fn_00151a54_quatFromAxes(Vec3 xAxis, Vec3 yAxis);  // rotation from two unit axes
const void* fn_00152300_copyLayerChain(const void* next, const WorldScale*, LayerStore*);  // scaled copy of depth and space warp
bool  fn_00156abc_createSurfaceSwapchain(JNIEnv*, uint32_t w, uint32_t h, XrSwapchain*, jobject* surface);  // xrCreateSwapchainAndroidSurfaceKHR
void* fn_00156c94_steamSurfaceThread(void*);  // thread: hand the "steam" surface over
struct SwapchainMaker { const int64_t* format; PFN_xrCreateSwapchain create; PFN_xrEnumerateSwapchainImages images; };
bool  fn_0015be14_makeSwapchain(const SwapchainMaker*, uint32_t w, uint32_t h, XrSwapchain*, std::vector<GLuint>*, std::vector<VkImage>*, bool renderTarget);
bool  fn_0015c0fc_initWarpGles();  // FOV warp: programs, GLES
bool  fn_0015c3ac_initWarpVulkan();  // FOV warp: pipelines, Vulkan
void  fn_0015d48c_uploadVkImage(VkImage, uint32_t w, uint32_t h, const void* rgba, bool flip);  // upload one picture
void* fn_0015d71c_liveSurfaceThread(void* liveThreadArgs);  // thread: hand the "live" surface over
bool  fn_0015880c_initVulkanUpload();  // Vulkan upload objects are ready
void  fn_0015eb2c_circleAroundHead(Vec3 head);  // walls: new circle around the head
bool  fn_0015ed88_passthrough(bool on);  // walls: switch the room view; true while it runs

// ---------------------------------------------------------------- lookup of the real functions (inlined at every use)
// The normal one is realFunction / REAL_XR of part 1.
template <class F> F extensionXr(const char* name) {             // extension functions: no dlsym for the name itself
    fn_0014dab8_loadRuntime();
    if (!g_001a4480) return nullptr;
    PFN_xrGetInstanceProcAddr get = g_001a4470;
    if (!get) get = (PFN_xrGetInstanceProcAddr)dlsym(g_001a4480, "xrGetInstanceProcAddr");
    PFN_xrVoidFunction f = nullptr;
    if (get && g_0019a3b8) get(g_0019a3b8, name, &f);
    return (F)f;
}
// Shared by stages f and i: rows top first in, flipped for GLES. "rows" has w * h RGBA pixels
void m1396a4_uploadGles(GLuint texture, int y, int w, int h, const uint8_t* rows, std::vector<uint8_t>& flipped);

const XrDuration kImageTimeout = 50000000;                       // 50 ms

// ---------------------------------------------------------------- local variables that several stages use
struct FrameLocals {
    XrSession session;
    const XrFrameEndInfo* info;           // of the game, or the scaled copy
    LayerStore scaled;
    int64_t now;                          // ms
    bool  menu;                           // the menu is open or fades
    float r, g, b;                        // colour factors (brightness, night, filter)
    float biasR, biasG, biasB;
    bool  colour;                         // the game picture needs them

    std::vector<const XrCompositionLayerBaseHeader*> layers;     // what the real xrEndFrame gets
    int   projIndex;                      // first stereo projection layer, -1 none
    const XrCompositionLayerProjection* proj;
    uint32_t fovMode;                     // 0 and 2: see stage d
    bool  fovChanged;                     // the field of view of the game is not the real one and is corrected
    float fovFactor;
    bool  fovReplaced;
    XrCompositionLayerProjectionView fovViews[2];
    XrCompositionLayerProjection fovProj;
    XrCompositionLayerProjection tintedProj;
    XrCompositionLayerColorScaleBiasKHR tint;

    bool   captureWanted;
    uint32_t captureEye;
    size_t gameLayers;                    // layers before the menu was added
    XrCompositionLayerProjectionView handViews[2];
    XrCompositionLayerProjection handProj;
    XrCompositionLayerQuad panelQuad[7];
    XrCompositionLayerCylinderKHR panelCylinder[7];
    XrCompositionLayerColorScaleBiasKHR panelColour[7];
    CaptureScene capture;
};
template <class T> const XrCompositionLayerBaseHeader* header(const T* l) { return (const XrCompositionLayerBaseHeader*)l; }

// The stages in the order of their use
void m1396a4_worldScale(FrameLocals&);          // a
float m1396a4_time(FrameLocals&);               // b, returns dt
void m1396a4_inputAndPerformance(FrameLocals&, float dt);        // b
void m1396a4_colours(FrameLocals&);             // b
void m1396a4_steamSurface();                    // b
void m1396a4_createSwapchains(bool menu);                // c
void m1396a4_collectLayers(FrameLocals&);       // d
void m1396a4_fovAndTint(FrameLocals&);          // d
bool m1396a4_fovWarp(FrameLocals&);             // e
void m1396a4_uploadPanels();                    // f
void m1396a4_liveSurface();                     // g
void m1396a4_menuItems(FrameLocals&);           // g
void m1396a4_panels(FrameLocals&);              // h
void m1396a4_handsAndCapture(FrameLocals&);        // h
void m1396a4_roomWalls(FrameLocals&);           // i
void fn_00143314_placeMenu(XrTime);                       // place the menu in front of the head
