// Globals and functions of other parts that part 4 uses.
#pragma once
#include <android/log.h>
#include <atomic>
#include <dlfcn.h>

#include "types.h"
#include <openxr/openxr_loader_negotiation.h>

// ---- arithmetic, inlined everywhere in the binary (same formulas as part2/vec_math.h) ----
static inline Vec3 operator+(Vec3 a, Vec3 b) { return {a.x + b.x, a.y + b.y, a.z + b.z}; }
static inline Vec3 operator-(Vec3 a, Vec3 b) { return {a.x - b.x, a.y - b.y, a.z - b.z}; }
static inline Vec3 operator*(Vec3 a, float s) { return {a.x * s, a.y * s, a.z * s}; }
static inline float dot(Vec3 a, Vec3 b) { return a.x * b.x + a.y * b.y + a.z * b.z; }
static inline float length(Vec3 a) { return sqrtf(dot(a, a)); }
static inline Vec3 cross(Vec3 a, Vec3 b) { return {a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x}; }
static inline float clampf(float v, float lo, float hi) { return fmaxf(fminf(v, hi), lo); }
static inline Vec3 vec(const XrVector3f& v) { return {v.x, v.y, v.z}; }
static inline Quat quat(const XrQuaternionf& q) { return {q.x, q.y, q.z, q.w}; }
static inline Quat conj(Quat q) { return {-q.x, -q.y, -q.z, q.w}; }
static inline Vec3 rotate(Quat q, Vec3 v) {
    const Vec3 a = {q.x, q.y, q.z}, t = cross(a, v) * 2.0f;
    return v + t * q.w + cross(a, t);
}
static inline Quat mul(Quat a, Quat b) {
    return {a.w * b.x + a.x * b.w + a.y * b.z - a.z * b.y, a.w * b.y + a.y * b.w + a.z * b.x - a.x * b.z,
            a.w * b.z + a.z * b.w + a.x * b.y - a.y * b.x, a.w * b.w - a.x * b.x - a.y * b.y - a.z * b.z};
}

#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, "MetulasShim", __VA_ARGS__)
#define EXPORT extern "C" __attribute__((visibility("default"))) XRAPI_ATTR XrResult XRAPI_CALL

// ---- real OpenXR runtime ----
void fn_0014dab8_loadRuntime();                         // part 5, opens the real library once
extern void* g_001a4480;                                // its dlopen handle
extern std::atomic<PFN_xrGetInstanceProcAddr> g_001a4470;
extern std::atomic<XrInstance> g_001a4478;

// Inline in every wrapper: first xrGetInstanceProcAddr of the runtime, then dlsym.
template <class F> static inline F realXr(const char* name) {
    fn_0014dab8_loadRuntime();
    if (!g_001a4480) return nullptr;
    if (PFN_xrGetInstanceProcAddr get = g_001a4470) {
        PFN_xrVoidFunction f = nullptr;
        if (get(g_001a4478, name, &f) >= 0 && f) return (F)f;
    }
    return (F)dlsym(g_001a4480, name);
}
#define REAL(name) realXr<PFN_##name>(#name)

// Marks this thread as "Metulas itself" while the runtime works (static int "asMetulas" of a Java class = thread id).
// The constructor is 00129148 (part 1), the destructor is inline in every user.
extern JavaVM* g_001a4458;
void fn_00129148_beginMetulasCall(MetulasCallGuard* out);
struct MetulasCallScope : MetulasCallGuard {
    MetulasCallScope() { fn_00129148_beginMetulasCall(this); }
    ~MetulasCallScope() {
        if (!env) return;
        if (field) env->SetStaticIntField(owner, field, 0);
        env->PopLocalFrame(nullptr);
        if (attached) g_001a4458->DetachCurrentThread();
    }
};

// ---- session ----
extern XrInstance g_0019a3b8;
extern XrSession g_0019a3c0;                            // session of the game
extern int g_0019a3c8;                                  // graphics: 1 OpenGL ES, 2 Vulkan
extern bool g_0019a4cc;                                 // XR_EXT_hand_tracking is on
extern bool g_0019a4cd;                                 // XR_FB_hand_tracking_mesh is on
extern XrSpace g_0019a4d8;                              // base space of all menu poses
extern bool g_0019a709;                                 // the action sets of the layer are attached
extern std::atomic<bool> g_0019a730;                    // the game is being closed: asked by the host (part 1) or by the game itself
extern int64_t g_0019a740;                              // time of the last frame, ms (CLOCK_MONOTONIC)
extern XrTime g_0019b798;                               // predictedDisplayTime of the last xrWaitFrame
extern std::mutex g_001a4560;
extern std::unordered_map<uint64_t, GameSwapchain> g_001a4588;          // key: XrSwapchain
extern std::mutex g_001a45b0;
// Key: XrSpace. The binary hashes the plain number, so the key is uint64_t and not the handle type.
extern std::unordered_map<uint64_t, XrReferenceSpaceType> g_001a45d8;

// ---- settings of the menu for the game ----
extern std::atomic<float> g_0019a7a4;                                // world scale
extern std::atomic<float> g_0019a7a8;                                // height offset in metres
extern std::atomic<float> g_0019a7ac;                                // scale of the field of view
extern std::atomic<float> g_0019a7bc;                                // render resolution, area factor
extern std::atomic<uint32_t> g_0019a7c8;                                  // 1 = captures use the right eye
extern std::atomic<uint32_t> g_0019a7cc;                             // settings, bits 6..7: how the field of view is changed
extern struct RealFov { XrFovf eye[2]; bool known; } g_0019a7ec;            // field of view from the runtime, known = g_0019a80c
extern WarpSettings g_0019a810;                          // values of mode 2
extern XrFovf g_0019a82c[2];                            // field of view given to the game
extern float g_0019a84c;                                // clamped scale used for it
extern std::mutex g_001a4600;
extern ViewRecord g_0018f548[16];
extern uint32_t g_001a444c;                             // next entry of g_0018f548

// ---- input ----
extern ControllerInput g_0019a610[2];
extern std::mutex g_0019a850;
extern BareHand g_0019a878[2];
extern XrTime g_0019a9b8;                               // time of the last bare-hand update
extern bool g_0019aa11[2];                              // one log text per hand
extern bool g_0019aa16;
extern std::mutex g_0019aa20;
extern std::unordered_map<XrAction, GameAction> g_0019aa48;
extern std::unordered_map<XrSpace, GameSpace> g_0019aa70;
extern XrHandTrackerEXT g_00190720[2];                  // hand trackers of the layer
extern PFN_xrLocateHandJointsEXT g_00190730;
extern Mat4 g_00190738[2][26];                          // skinning matrices of the tracked hands
extern bool g_00191438[2];                              // they are valid
extern HandPose g_00199cbc[2];                          // hand on the controller, relative to the controller
extern bool g_0019a26c;                                 // hand_poses.bin is loaded
extern bool g_0019a26d[2];                              // g_00199cbc is valid

// ---- menu ----
extern std::atomic<bool> g_0019a750;                    // the app is authorised, the menu may open
extern std::atomic<bool> g_0019a760;                    // the menu is open
extern bool g_0019a772;                                 // the panels have a place
extern uint8_t g_0019a794;                              // wide main window, bent panels
extern int g_0019a798;                                  // menu version, 5 and 6 draw blue hands and rays
extern Panel g_0019aae8[7];
extern PanelHitRects g_0019b4dc[7];
extern Pointer g_0019b710;
extern std::atomic<bool> g_001a4418;                    // request: open or close the menu

// ---- connection to the home app ----
extern std::atomic<bool> g_0019b759;                    // connected
extern std::atomic<uint32_t> g_0019b75c;                     // bits 0..1: live picture, 1 small, 2 and 3 large; 0 off
extern std::atomic<bool> g_0019b760;                    // request: photo 1280 x 720
extern std::atomic<bool> g_0019b761;                    // request: last picture, then leave the game
extern std::atomic<bool> g_0019b762;                    // the game is being left
extern XrSwapchain g_001a4918;                          // pictures of external windows: atlas
extern int g_001a4900[2];                               // its size
extern XrSwapchain g_0018f520;                          // second external picture
extern int g_0018f510[2];                               // its size
void fn_00130308_sendMessage(uint8_t type, const void* data, uint32_t size);           // part 1

// ---- capture. g_001a4998 .. g_001a4b90 are the fields of CaptureState g_001a4998 (part 1) ----
extern int g_001a4998;                                  // eye whose controllers picture is wanted, -1 none
extern bool g_001a499c;                                 // read it back at once (photo)
extern bool g_001a499d;                                 // g_001a49d0 holds the picture
extern bool g_001a499e[2];                              // the buffer g_001a49e8[i] holds one
extern CaptureCamera g_001a49a0;                        // camera of the controllers picture
extern std::vector<uint8_t> g_001a49d0;                 // 640 x 640 RGBA
extern GLuint g_001a49e8[2];
extern CaptureScene g_001a49f0[2];
extern GLuint g_001a4b18, g_001a4b1c;                   // textures: live picture, photo (always 1280 x 720)
extern int g_001a4b20, g_001a4b24;                      // size of g_001a4b18
extern GLuint g_001a4b28[2];                            // pixel buffers of the live picture (made in 00158128)
extern int g_001a4b30;                                  // buffer of this frame
extern bool g_001a4b34;                                 // the other buffer is filled
extern int g_001a4b38;                                  // mode of the picture in it
extern int64_t g_001a4b40, g_001a4b48;                  // ms of the last live picture and of the last stored one
extern std::mutex g_001a4b50;
extern std::vector<uint8_t> g_001a4b78;                 // last stored picture, 640 x 360 with 5 bytes in front
extern std::vector<uint8_t> g_001a4b90;                 // packet: mode, u16 width, u16 height, RGBA

// ---- functions of other parts ----
void fn_0012bf54_makeHandTrackers();                                                  // part 1
void fn_0012e6d8_updateBareHands(float dt, XrTime time);                                // part 1
void fn_00157284_cropPixels(const PixelCropRefs* r, uint32_t w, uint32_t h, int* x0, int* y0, int* x1, int* y1);
// Copies a piece of a Vulkan image, scaled, into g_001a4b90. `mode` is its first byte.
bool fn_0015734c_readVkImage(VkImage image, int format, uint32_t layer, int x0, int y0, int x1, int y1,
                             uint32_t w, uint32_t h, uint8_t mode);
// Gives g_001a4b90 to the capture thread. `controllers`: 640 x 640 RGBA or null.
void fn_00157a34_queueCapture(size_t length, const CaptureScene* scene, const void* controllers, bool photo);
CaptureScene fn_00157fa0_cropScene(const CaptureScene* const* windows, const float uv[4]);
int fn_001580dc_leaveGameThread();                                                      // thread 0015bb9c
bool fn_00158128_initCaptureGl();
void fn_00158334_drawGamePicture(const GlBlitRefs* r, GLuint target, int w, int h);
GLuint fn_0015bcf0_linkProgram(const char* vertex, const char* fragment);
// Copies pixels into a Vulkan image of the layer.
void fn_0015d48c_uploadVkImage(VkImage image, uint32_t w, uint32_t h, const void* pixels, bool flip);
struct HandMeshBuilder {
    const Vec3* joints;
    std::vector<float>* vertices;       // 14 floats each
    std::vector<uint16_t>* indices;
};
// Tube between two joints. flat < 1 squeezes it along one axis.
void fn_0015d81c_addTube(float radiusA, float radiusB, float flat, HandMeshBuilder* b, int jointA, int jointB);
Mat4 fn_0015e550_controllerMatrix(const ControllerInput* c, uint32_t hand);
Mat4 fn_0015e908_aboutPivot(Vec3 pivot, Quat rotation, Vec3 move);

// ---- functions of this part ----
Vec3 fn_001446f8_rotate(Quat q, Vec3 v);
Quat fn_0014475c_mul(Quat a, Quat b);
bool fn_001447a4_handsLayer(float alpha, const XrFrameEndInfo* info, XrCompositionLayerProjection* layer,
                                XrCompositionLayerProjectionView* views);
void fn_00149f90_bareHandPose(XrSpace space, XrSpace base, XrTime time, XrSpaceLocationFlags* flags, XrPosef* pose,
                              void* next);
bool fn_0014a4d4_isFloorSpace(XrSpace space);
bool fn_0014d500_hitPanel(Vec3 pos, Vec3 dir, int panel, float* distance, float* x, float* y, Vec3* hit);
bool fn_0014d9a0_insideHitRects(float x, float y, int panel);

static inline bool blueStyle() { return g_0019a798 == 5 || g_0019a798 == 6; }
