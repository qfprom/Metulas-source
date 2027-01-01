// Shared declarations for the part 1 files (libv40shell.so, 00137700..00160274).
// Addresses are Ghidra addresses (file virtual address + 0x100000).
// Globals keep their address as name: g_00xxxxxx. Functions are fn_<address>_<purpose>.
// Inline vector and quaternion code of the compiler was folded back into the helpers below. They do
// the arithmetic that appears in the binary; "+ 0.0f" and "* 0.0f" leftovers were dropped.
// Library: "Metulas" 44, native activity with android_native_app_glue.
#pragma once
#define XR_USE_PLATFORM_ANDROID
#define XR_USE_GRAPHICS_API_OPENGL_ES
#include <jni.h>
#include <EGL/egl.h>
#include <EGL/eglext.h>
#include <GLES3/gl32.h>
#include <GLES2/gl2ext.h>
#include <android/asset_manager.h>
#include <android/hardware_buffer_jni.h>
#include <android/log.h>
#include <android/looper.h>
#include <android/native_window_jni.h>
#include <android/sensor.h>
#include <android_native_app_glue.h>
#include <openxr/openxr.h>
#include <openxr/openxr_platform.h>
#include <cmath>
#include <cstdarg>
#include <cstdint>
#include <cstring>
#include <ctime>
#include <map>
#include <mutex>
#include <string>
#include <vector>

#define LOGI(...) __android_log_print(ANDROID_LOG_INFO,  "Metulas", __VA_ARGS__)   // 4
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN,  "Metulas", __VA_ARGS__)   // 5
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, "Metulas", __VA_ARGS__)   // 6

// ---------------------------------------------------------------- maths
struct Vec2 { float x, y; };
struct Vec3 { float x, y, z; };
struct Vec4 { float x, y, z, w; };
struct Quat { float x, y, z, w; };                    // same order as XrQuaternionf
struct Mat4 { float m[16]; };                         // column major

inline Vec3 operator+(Vec3 a, Vec3 b) { return {a.x + b.x, a.y + b.y, a.z + b.z}; }
inline Vec3 operator-(Vec3 a, Vec3 b) { return {a.x - b.x, a.y - b.y, a.z - b.z}; }
inline Vec3 operator*(Vec3 a, float s) { return {a.x * s, a.y * s, a.z * s}; }
inline float dot(Vec3 a, Vec3 b) { return a.x * b.x + a.y * b.y + a.z * b.z; }
inline Vec3 cross(Vec3 a, Vec3 b) { return {a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x}; }
inline float length(Vec3 a) { return std::sqrt(dot(a, a)); }
inline Quat conj(Quat q) { return {-q.x, -q.y, -q.z, q.w}; }
// @0013e6a4 (out of line copy): v + 2w(q x v) + 2 q x (q x v)
inline Vec3 rotate(Quat q, Vec3 v) {
    Vec3 u{q.x, q.y, q.z};
    Vec3 t = cross(u, v) * 2.0f;
    return v + t * q.w + cross(u, t);
}
// @0016022c (out of line copy): a * b
inline Quat mul(Quat a, Quat b) {
    return {a.w * b.x + a.x * b.w + a.y * b.z - a.z * b.y,
            a.w * b.y - a.x * b.z + a.y * b.w + a.z * b.x,
            a.w * b.z + a.x * b.y - a.y * b.x + a.z * b.w,
            a.w * b.w - a.x * b.x - a.y * b.y - a.z * b.z};
}
inline float clampf(float v, float lo, float hi) { return v <= lo ? lo : (v > hi ? hi : v); }
inline Quat aboutX(float a) { return {std::sin(a * 0.5f), 0, 0, std::cos(a * 0.5f)}; }
inline Quat aboutY(float a) { return {0, std::sin(a * 0.5f), 0, std::cos(a * 0.5f)}; }
inline double nowMs() { timespec t; clock_gettime(CLOCK_MONOTONIC, &t); return t.tv_nsec / 1e6 + t.tv_sec * 1000.0; }

// ---------------------------------------------------------------- menu version
// Java field J4.r: 0 v44, 1 v57, 2 v17, 3 v1, 4 Oculus Home 1.0, 5 Rift Core 2.0, 6 SteamVR 2.0, 7 v50.
// J4.J3 packs the theme and some switches into frame()[42] = g_001c0d08 (a float that holds an integer).
enum ThemeBits : uint32_t {
    F_SWAP_THUMBSTICKS = 0x1, F_SWAP_MENU_BUTTONS = 0x2, F_DOMINANT_HAND = 0xc,      // two bits
    F_V57 = 0x10, F_DIRECT_TOUCH = 0x20, F_FREE_TELEPORT = 0x40, F_FAST_HANDS = 0x80,
    F_PT_HAND_OUTLINE = 0x800, F_V17 = 0x2000, F_V1 = 0x4000,
    F_HOME10 = 0x8000, F_RIFT = 0x10000, F_STEAM = 0x20000,                          // all three LEFT OUT
    F_V50 = 0x40000, F_BIT19 = 0x80000, F_BIT20 = 0x100000,                          // y5.i(), y5.c
};                                                                                   // v44 sets no bit
extern float g_001c0c60[53];                          // result of Java frame(); see INDEX.md for the slots
#define g_001c0cc0 g_001c0c60[24]                     // > 0.5: far window distance
#define g_001c0cd0 g_001c0c60[28]                     // == 2: two-window layout
#define g_001c0d08 g_001c0c60[42]                     // ThemeBits
inline uint32_t themeBits() { return (uint32_t)(long)g_001c0d08; }

// ---------------------------------------------------------------- panels
// g_001c0830[8], stride 0x80. 0 picture in front of the head (start, loading), 1 dock, 2 main window,
// 3 keyboard, 4 left window, 5 right window, 6 strip above the active panel,
// 7 strip below the dock.
struct Panel {
    GLuint  tex;            // +00
    int32_t pxW, pxH;       // +04 +08
    int32_t mips;           // +0c
    float   widthM, heightM;// +10 +14
    Vec3    pos;            // +18
    Quat    rot;            // +24
    float   alpha;          // +34
    float   scale;          // +38
    float   curve;          // +3c  radius in panel widths; the strip mesh uses it
    float   visW, visH;     // +40 +44  visible part in pixels
    float   pad48[2];
    Vec3    toPos;          // +50
    Quat    toRot;          // +5c
    float   toScale;        // +6c
    float   pad70[4];
};
static_assert(sizeof(Panel) == 0x80, "Panel");
extern Panel g_001c0830[8];

struct Rect { float x0, y0, x1, y1; };
struct PanelRects { Rect r[4]; };                     // r[0] body, r[1] bar below, r[2] extra part; x1 > x0 = used
extern PanelRects g_001c01e0[8];                      // solidRects()

struct HomePose { Vec3 pos; Quat rot; float scale; };                                  // 0x20
struct UserPose { uint8_t moved; uint8_t pad[3]; Vec3 pos; Quat rot; float scale; };   // 0x24, relative to the anchor
extern HomePose g_001ceb28[8];
extern UserPose g_001cee38[8];

extern Vec3  g_001ce158;                              // layout anchor: position
extern Quat  g_001bbccc;                              // layout anchor: rotation
extern float g_001bbba4;                              // layout anchor: scale
extern float g_001bbba8;                              // extra window factor when r[2] of the window is used (1.0)
extern bool  g_001cdf03;                              // anchor was set

// ---------------------------------------------------------------- input
struct Controller {                                   // 0xb8, g_001c0610[2]: 0 left, 1 right
    XrPath  path;           // +00
    XrSpace aimSpace;       // +08
    XrSpace gripSpace;      // +10
    uint8_t aimValid;       // +18
    uint8_t active;         // +19
    uint8_t pad1a[2];
    Vec3    aimPos;         // +1c
    Vec3    pos28;          // +28
    Quat    aimRot;         // +34
    uint8_t pad44[0x10];
    float   trigger;        // +54
    float   stickY;         // +58
    float   stickX;         // +5c
    float   squeeze;        // +60
    uint8_t pad64[0x30];    // +64..+93 button states and their smoothed copies for the controller model
    uint8_t gripValid;      // +94
    uint8_t pad95[3];
    Vec3    gripPos;        // +98
    Quat    gripRot;        // +a4
    uint8_t padb4[4];
};
static_assert(sizeof(Controller) == 0xb8, "Controller");
extern Controller g_001c0610[2];
extern uint32_t g_001c0780;                           // hand that owns the pointer

struct HandModel {                                    // 0x12c0, g_001c30f8[2]
    XrHandTrackerEXT tracker;      // +000
    GLuint  vao, vbo, ebo;         // +008
    int32_t indexCount;            // +014
    Mat4    invBind[26];           // +018  written by 00148e48
    Mat4    skin[26];              // +698
    Vec3    jointPos[26];          // +d18
    Quat    jointRot[26];          // +e50
    uint8_t rest[0x2d0];           // +ff0 bind pose; +1278 flags; +1290 palm, +129c pinch, +12a0 aim pos, +12ac aim quat
};
static_assert(sizeof(HandModel) == 0x12c0, "HandModel");
extern HandModel g_001c30f8[2];

// ---------------------------------------------------------------- environment (see 00137e30)
struct EnvNode { int32_t parent, mesh, skin; Vec3 t; Quat r; Vec3 s; };                 // 0x34
struct EnvPrim { GLuint vao, vbo, ebo; int32_t indexCount; int32_t material;            // 0x28
                 uint8_t skinned, sky, pad[2]; float minR, maxR, minY, maxY; };
struct EnvMaterial { int32_t texture, blend; float color[4]; };                         // 0x18, blend 1 = transparent
struct EnvSkin { std::vector<int32_t> joints; std::vector<Mat4> inverseBind; GLuint ubo; uint32_t pad; };   // 0x38
struct EnvAnim { int32_t node, path, interp, keys, cursor; float duration;              // 0x48
                 std::vector<float> times, values; };                                   // path 0 T, 1 R, 2 S; interp 1 = step
struct NavTri { Vec3 a, b, c, n; float minY, maxY; };                                   // 0x38
struct Environment {                                  // 0x188
    std::vector<EnvNode>               nodes;         // +000
    std::vector<int32_t>               order;         // +018 parents before children
    std::vector<std::vector<EnvPrim>>  meshes;        // +030
    std::vector<EnvMaterial>           materials;     // +048
    std::vector<GLuint>                textures;      // +060
    std::vector<std::string>           textureNames;  // +078
    std::vector<EnvSkin>               skins;         // +090
    std::vector<EnvAnim>               anims;         // +0a8
    std::vector<Vec3>                  curT, curS;    // +0c0 +0d8
    std::vector<Quat>                  curR;          // +0f0
    std::vector<Mat4>                  world;         // +108
    std::vector<NavTri>                floors, walls; // +120 +138
    std::vector<std::vector<int32_t>>  floorGrid, wallGrid;   // +150 +168, 64 x 64 cells of 1 m, cell = z * 64 + x
    float radius;                                     // +180
    bool  ready;                                      // +184
};
extern Environment g_001cf380;                        // the current environment

// ---------------------------------------------------------------- app, JNI, EGL, OpenXR
extern android_app*   g_001bc010;
extern JNIEnv*        g_001bc018;
extern jobject        g_001bc020;                     // MainActivity
extern AAssetManager* g_001ce398;
extern bool g_001c0d58;                               // true: OpenXR headset, false: phone or VR box
extern bool g_001c03e0;                               // activity is resumed
extern bool g_001c0454;                               // frames may run (XR session running, or phone ready)
extern bool g_001c0c30, g_001c0c31;                   // start pose was set; recentre requested

extern EGLDisplay g_001c03e8;  extern EGLConfig g_001c03f0;
extern EGLContext g_001c03f8;  extern EGLSurface g_001c0400;
extern bool g_001c0408, g_001c0409, g_001c040a;       // surface is a pbuffer; config is recordable; ASTC textures work
extern int  g_001c040c;                               // largest texture size
extern bool g_001c0428;                               // anisotropic filter extension
extern int  g_001c042c;                               // MSAA samples of the eye targets
extern int  g_001c0d5c, g_001c0d60;                   // window size
extern bool g_001c0490;                               // swapchain is sRGB

extern XrInstance g_001c0438; extern XrSystemId g_001c0440; extern XrSession g_001c0448;
extern int   g_001c0450;                              // XrSessionState
extern XrSpace g_001c0458, g_001c0460;                // room space (local floor, stage or local), view space

// helper functions of this part
void    fn_00145a18_callVoid(JNIEnv*, jobject, jmethodID, ...);
jint    fn_00148c50_callInt(JNIEnv*, jobject, jmethodID, ...);
jboolean fn_001444fc_callBool(JNIEnv*, jobject, jmethodID, ...);
jobject fn_0015eed8_callObject(JNIEnv*, jobject, jmethodID, ...);
void    fn_0014456c_clearException();
GLuint  fn_0015ef48_bitmapToTexture(jobject bitmap, bool repeat);
bool    fn_0015f110_createWindowSurface(ANativeWindow*);
void    fn_0015fb0c_buildCurvedStrip(float* out);
GLuint  fn_0015f970_linkProgram(const char* vs, const char* fs);
std::vector<uint8_t> fn_0015fd50_loadAsset(const char* name);
std::string fn_00148cc0_envName(unsigned id);
bool    fn_00137e30_loadEnvironment(Environment*, const char* name, int maxTex);
void    fn_0013ae54_updateEnvironment(double seconds, Environment*);
void    fn_0013c21c_drawEnvironment(float fade, Vec3 eye, Environment*, const float* vp, bool skipSky, int style);
void    fn_0013c774_unloadEnvironment(Environment*);
bool    fn_001377fc_hitFloor(Vec3 a, Vec3 b, const Environment*, float* t, Vec3* hit, Vec3* normal);
bool    fn_00137af0_hitWall(Vec3 a, Vec3 b, const Environment*, float* t, Vec3* hit, Vec3* normal);
void    fn_00147744_setAnchor(Vec3 pos, Quat rot, float scale, bool snap);
void    fn_00160274_layoutWindows(bool snap);
Vec3    fn_0015ffe8_dockOffset();
void    fn_0014a418_readHeadSensor();
// other parts
bool    fn_0016133c();                                // part 2: true when another layout (grab or snap) owns the windows
