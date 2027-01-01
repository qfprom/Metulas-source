// Shared types and globals of libmetulas_xr.so, made for part 1 (00134c90..00140cac) and usable by the other parts.
// Names: fn_<Ghidra address>_shortName, g_<Ghidra address>_shortName. Ghidra address = file address + 0x100000.
// Inline vector and quaternion code of the compiler was folded back into the helpers below. They do the arithmetic
// that appears in the binary; the "+ 0.0f" and "* 0.0f" leftovers were dropped (only the sign of a zero can differ).
#pragma once
#define XR_USE_PLATFORM_ANDROID
#define XR_USE_GRAPHICS_API_OPENGL_ES
#define XR_USE_GRAPHICS_API_VULKAN
#define VK_USE_PLATFORM_ANDROID_KHR
#include <jni.h>
#include <EGL/egl.h>
#include <EGL/eglext.h>
#include <GLES3/gl32.h>
#include <GLES2/gl2ext.h>
#include <vulkan/vulkan.h>
#include <android/log.h>
#include <android/native_window_jni.h>
#include <openxr/openxr.h>
#include <openxr/openxr_platform.h>
#include <atomic>
#include <chrono>
#include <cmath>
#include <condition_variable>
#include <cstddef>
#include <cstdint>
#include <cstring>
#include <ctime>
#include <deque>
#include <map>
#include <mutex>
#include <set>
#include <string>
#include <vector>

#define LOGI(...) __android_log_print(ANDROID_LOG_INFO,  "MetulasVR", __VA_ARGS__)   // 4
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, "MetulasVR", __VA_ARGS__)   // 6
// The Vulkan helpers are "bool" functions that log "<function>:<source line> Vulkan <result>" and return false.
// The original source line is a constant in the binary, so it is an argument here.
#define VK_CHECK(func, line, call) \
    do { VkResult vkr_ = (call); if (vkr_ < 0) { LOGE("%s:%d Vulkan %d", func, line, vkr_); return false; } } while (0)

// ---------------------------------------------------------------- maths
struct Vec3 { float x, y, z; };
struct Quat { float x, y, z, w; };                                   // same order as XrQuaternionf
struct Pose { Vec3 pos; Quat rot; };                                 // POSITION FIRST, the reverse of XrPosef
static_assert(sizeof(Pose) == 0x1c, "");

inline Vec3 operator+(Vec3 a, Vec3 b) { return {a.x + b.x, a.y + b.y, a.z + b.z}; }
inline Vec3 operator-(Vec3 a, Vec3 b) { return {a.x - b.x, a.y - b.y, a.z - b.z}; }
inline Vec3 operator*(Vec3 a, float s) { return {a.x * s, a.y * s, a.z * s}; }
inline float length(Vec3 a) { return std::sqrt(a.x * a.x + a.y * a.y + a.z * a.z); }
inline Vec3 cross(Vec3 a, Vec3 b) { return {a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x}; }
inline Vec3 normalizeOrKeep(Vec3 v) { float l = length(v); return l > 1e-6f ? v * (1.0f / l) : v; }
inline Quat conj(Quat q) { return {-q.x, -q.y, -q.z, q.w}; }
inline Quat mul(Quat a, Quat b) {                                    // a * b: first b, then a
    return {a.w * b.x + a.x * b.w + a.y * b.z - a.z * b.y,
            a.w * b.y - a.x * b.z + a.y * b.w + a.z * b.x,
            a.w * b.z + a.x * b.y - a.y * b.x + a.z * b.w,
            a.w * b.w - a.x * b.x - a.y * b.y - a.z * b.z};
}
inline Vec3 rotate(Quat q, Vec3 v) {                                 // v + 2w(q x v) + 2 q x (q x v)
    Vec3 u{q.x, q.y, q.z}, t = cross(u, v) * 2.0f;
    return v + t * q.w + cross(u, t);
}
inline Quat aboutHalf(Vec3 axis, float half) { float s, c; sincosf(half, &s, &c); return {axis.x * s, axis.y * s, axis.z * s, c}; }
inline Quat aboutX(float a) { return aboutHalf({1, 0, 0}, a * 0.5f); }
inline Quat aboutY(float a) { return aboutHalf({0, 1, 0}, a * 0.5f); }
inline Quat normalizeOrIdentity(Quat q) {
    float l = std::sqrt(q.x * q.x + q.y * q.y + q.z * q.z + q.w * q.w);
    return l > 1e-9f ? Quat{q.x / l, q.y / l, q.z / l, q.w / l} : Quat{0, 0, 0, 1};
}
inline Pose mul(const Pose& a, const Pose& b) { return {a.pos + rotate(a.rot, b.pos), mul(a.rot, b.rot)}; }
inline Pose inverse(const Pose& p) { Quat c = conj(p.rot); return {rotate(c, p.pos * -1.0f), c}; }
inline float clampf(float v, float lo, float hi) { return v < lo ? lo : (v > hi ? hi : v); }
inline Pose fromXr(const XrPosef& p) {
    return {{p.position.x, p.position.y, p.position.z},
            normalizeOrIdentity({p.orientation.x, p.orientation.y, p.orientation.z, p.orientation.w})};
}
inline int64_t nowNs() { timespec t; clock_gettime(CLOCK_MONOTONIC, &t); return t.tv_nsec + t.tv_sec * 1000000000L; }

// ---------------------------------------------------------------- objects behind the OpenXR handles
struct Instance {                                                    // XrInstance, new'd in xrCreateInstance
    uint64_t apiVersion;                                             // +00 applicationInfo.apiVersion
    std::set<std::string> extensions;                                // +08 enabled extensions
    std::string appName;                                             // +20
};
static_assert(sizeof(Instance) == 0x38, "");

struct Action;
struct ActionSet {                                                   // XrActionSet, made in part 2
    std::string name;                                                // +00
    uint32_t priority;                                               // +18
    std::vector<Action*> actions;                                    // +20
    bool attached;                                                   // +38 set by xrAttachSessionActionSets
};
static_assert(sizeof(ActionSet) == 0x40, "");

struct ActionState {                                                 // index 0 left, 1 right, 2 no subaction path
    float x, y;                                                      // +00 bool/float in x, stick in x and y
    bool active;                                                     // +08
    bool changed;                                                    // +09
    XrTime lastChange;                                               // +10
};
static_assert(sizeof(ActionState) == 0x18, "");

struct Action {                                                      // XrAction, made in part 2
    ActionSet* set;                                                  // +00
    std::string name;                                                // +08
    XrActionType type;                                               // +20
    std::vector<XrPath> subactionPaths;                              // +28
    std::map<XrPath, std::vector<XrPath>> bindings;                  // +40 interaction profile -> suggested binding paths
    ActionState state[3];                                            // +58
};
static_assert(sizeof(Action) == 0xa0, "");

struct Space {                                                       // XrSpace
    XrReferenceSpaceType type;                                       // +00 0 = action space
    XrPath subactionPath;                                            // +08
    Action* action;                                                  // +10 null for a reference space
    Pose offset;                                                     // +18 poseInReferenceSpace / poseInActionSpace
};
static_assert(sizeof(Space) == 0x38, "");
static_assert(offsetof(Space, offset) == 0x18, "");

struct Session {                                                     // XrSession, new'd in xrCreateSession
    bool vulkan;                                                     // +00 false = OpenGL ES
    bool running;                                                    // +01 between xrBeginSession and xrEndSession
    bool exitRequested;                                              // +02
    XrSessionState state;                                            // +04
    EGLDisplay eglDisplay;                                           // +08 from XrGraphicsBindingOpenGLESAndroidKHR
    EGLContext eglContext;                                           // +10 the game's context; ours shares with it
    VkInstance vkInstance;                                           // +18 from XrGraphicsBindingVulkanKHR
    VkPhysicalDevice vkPhysicalDevice;                               // +20
    VkDevice vkDevice;                                               // +28
    uint32_t queueFamily;                                            // +30
    uint32_t queueIndex;                                             // +34
    VkQueue vkQueue;                                                 // +38
    std::vector<ActionSet*> actionSets;                              // +40 attached sets
    XrPath interactionProfile;                                       // +58 chosen in xrAttachSessionActionSets, 0 = none
    int64_t frameTime;                                               // +60 CLOCK_MONOTONIC ns, when the last xrWaitFrame woke up
    bool frameWaited;                                                // +68 xrWaitFrame done, xrBeginFrame not yet
    bool frameBegun;                                                 // +69 xrBeginFrame done, xrEndFrame not yet
    uint64_t frameCount;                                             // +70 xrEndFrame calls
    std::condition_variable_any changed;                             // +78 waited on in xrWaitFrame
};
static_assert(sizeof(Session) == 0xb8, "");
static_assert(offsetof(Session, changed) == 0x78, "");

struct Swapchain {                                                   // XrSwapchain
    bool vulkan;                                                     // +00
    int64_t format;                                                  // +08 GL internal format or VkFormat
    uint32_t width;                                                  // +10
    uint32_t height;                                                 // +14
    uint32_t arraySize;                                              // +18
    uint32_t mipCount;                                               // +1c at least 1
    bool depth;                                                      // +20 depth format
    bool linear;                                                     // +21 a shader reads linear light from it (half float; GL sRGB without decode switch)
    std::vector<GLuint> textures;                                    // +28 OpenGL ES
    std::vector<VkImage> images;                                     // +40 Vulkan
    std::vector<VkDeviceMemory> memory;                              // +58
    std::vector<std::vector<VkImageView>> views;                     // +70 [image][layer], empty for depth
    std::deque<uint32_t> acquired;                                   // +88 acquired, not released
    uint32_t next;                                                   // +b8 next index to hand out
    int32_t lastReleased;                                            // +bc -1 = none yet
};
static_assert(sizeof(Swapchain) == 0xc0, "");
static_assert(offsetof(Swapchain, acquired) == 0x88, "");

// ---------------------------------------------------------------- state
struct Screen {                                                      // written by the Java natives and the sensor thread
    std::mutex mutex;                                                // +00 (17c4a8) guards this structure and g_0017c5d8
    float analog1[2];                                                // +28 (17c4d0) nAnalog 2nd argument, 0..1, [hand]
    float analog2[2];                                                // +30 (17c4d8) nAnalog 3rd argument, 0..1, [hand]
    float stick[2][2];                                               // +38 (17c4e0) nStick, -1..1, [hand]
    uint32_t buttons;                                                // +48 (17c4f0) nButtons
    float yaw;                                                       // +4c (17c4f4) nLook adds to it
    float pitch;                                                     // +50 (17c4f8) nLook, kept in +-1.45
    bool gyro;                                                       // +54 (17c4fc) nMode 1st argument
    bool sensorValid;                                                // +55 (17c4fd) the sensor thread has an attitude
    bool sensorYawTaken;                                             // +56 (17c4fe) the sensor thread has set sensorYaw for the first time
    Quat sensorRot;                                                  // +58 (17c500) attitude of the phone
    Vec3 sensorRate;                                                 // +68 (17c510) rad/s
    int64_t sensorTime;                                              // +78 (17c520) ns
    float sensorYaw;                                                 // +80 (17c528) sensor yaw that counts as forward (nRecenter)
    int32_t rotation;                                                // +84 (17c52c) display rotation 0..3; starts as 1
    bool pointing;                                                   // +88 (17c530) nPoint: the right hand follows the finger
    float pointX, pointY;                                            // +8c (17c534), +90 (17c538) position on the screen, -1..1
    bool pad;                                                        // +94 (17c53c) nPad
    Vec3 reach[2];                                                   // +98 (17c540) nReach: hand moved from its rest place
    float turn[2][2];                                                // +b0 (17c558) nReach: hand turned, {about Y, about X}
    float eyeHeight;                                                 // +c0 (17c568) starts as 1.6 m
    bool viewer;                                                     // +c4 (17c56c) nMode 2nd argument: phone in a VR viewer, two pictures
    // nMode float[7] ("lens" in GameView)
    float ipdMm;                                                     // +c8 (17c570) 63
    float lens1, lens2, lens3, lens4, lens5;                         // +cc (17c574) 0.14, 0.04, 1, 0, 0.55: used by xrEndFrame
    float halfFov;                                                   // +e0 (17c588) 0.82 rad, half of the vertical field of view
    float refreshRate;                                               // +e4 (17c58c) 60
    int32_t width, height;                                           // +e8 (17c590), +ec (17c594) long and short side in pixels
};
static_assert(sizeof(Screen) == 0xf0, "");
static_assert(offsetof(Screen, sensorRot) == 0x58 && offsetof(Screen, reach) == 0x98 && offsetof(Screen, width) == 0xe8, "");

struct GlState {                                                     // own context that draws the picture (17c598)
    EGLConfig config;                                                // +00
    EGLContext context;                                              // +08
    EGLSurface window;                                               // +10 on g_0017c8a0, made by xrEndFrame
    EGLSurface pbuffer;                                              // +18 16 x 16
    GLuint program[2];                                               // +20 0 = sampler2D, 1 = sampler2DArray
    GLuint vao;                                                      // +28
    GLuint ubo;                                                      // +2c
    GLuint sampler;                                                  // +30
    int32_t windowGeneration = -1;                                   // +34 value of g_0017c908 when a window surface was tried
    bool srgbDecode;                                                 // +38 GL_EXT_texture_sRGB_decode is there
};
static_assert(sizeof(GlState) == 0x40, "");

struct VkFrame {
    VkCommandBuffer commands;                                        // +00
    VkFence fence;                                                   // +08 made signalled
    VkSemaphore semaphore;                                           // +10 picture of the screen is ready
    VkDescriptorPool pool;                                           // +18
    VkBuffer buffer;                                                 // +20 0x3000 bytes uniform buffer
    VkDeviceMemory memory;                                           // +28
    void* mapped;                                                    // +30
};
static_assert(sizeof(VkFrame) == 0x38, "");

struct VkState {                                                     // (17c718)
    VkSurfaceKHR surface;                                            // +00
    VkSwapchainKHR swapchain;                                        // +08
    VkExtent2D extent;                                               // +10
    VkFormat format;                                                 // +18
    int32_t windowGeneration = -1;                                   // +1c value of g_0017c908 when a swapchain was tried
    bool stale;                                                      // +20 swapchain has to be made again
    std::vector<VkImageView> views;                                  // +28
    std::vector<VkFramebuffer> framebuffers;                         // +40
    std::vector<VkSemaphore> rendered;                               // +58 one per screen picture
    VkRenderPass renderPass;                                         // +70
    VkPipeline pipeline;                                             // +78
    VkPipelineLayout pipelineLayout;                                 // +80
    VkDescriptorSetLayout setLayout;                                 // +88
    VkSampler sampler;                                               // +90
    VkCommandPool commandPool;                                       // +98
    VkFrame frames[3];                                               // +a0
    int32_t frameIndex;                                              // +148
};
static_assert(sizeof(VkState) == 0x150, "");

extern Screen g_0017c4a8_screen;
extern GlState g_0017c598_gl;
extern Pose g_0017c5d8_pointedPose[2];                               // last hand pose made by pointing; rotation starts as identity
extern Instance* g_0017c680_instance;                                // the only instance
extern std::recursive_mutex g_0017c688_lock;                         // held by nearly every xr function
extern std::deque<XrEventDataBuffer> g_0017c6b0_events;
extern Session* g_0017c6e0_session;                                  // the only session
extern std::vector<std::string> g_0017c6e8_paths;                    // XrPath is an index; [0] is "" (XR_NULL_PATH)
extern std::map<std::string, XrPath> g_0017c700_pathIds;
extern VkState g_0017c718_vk;
extern JavaVM* g_0017c868_vm;                                        // also set by xrInitializeLoaderKHR (part 3)
extern jobject g_0017c870_activity;                                  // global reference
extern jmethodID g_0017c878_onEnded;                                 // ()V
extern ANativeWindow* g_0017c8a0_window;                             // set by nSurface
extern jmethodID g_0017c8a8_onPicture;                               // ()V, called at the first picture
extern jobject g_0017c8c0_gameView;                                  // global reference, result of GameView.open(Activity)
extern jmethodID g_0017c8c8_buzz;                                    // (IFJ)V
extern jclass g_0017c8f8_gameViewClass;                              // global reference
extern jmethodID g_0017c900_onMenu;                                  // (Z)V
extern std::atomic<int32_t> g_0017c908_windowGeneration;             // +1 for every nSurface
extern bool g_0017c90c_paused;                                       // nPause
extern std::once_flag g_0017c910_sensorOnce;
extern int64_t g_0017c918_handTime[2];                               // CLOCK_MONOTONIC ns of the last locate of this hand
extern float g_0017c928_pointedBlend[2];                             // 1 while pointing, then down to 0 at 5 per second

// ---------------------------------------------------------------- helpers
struct JniScope {                                                    // inlined everywhere; attaches the thread when needed
    JNIEnv* env = nullptr;                                           // +00
    bool attached = false;                                           // +08
    JniScope() {
        if (g_0017c868_vm && g_0017c868_vm->GetEnv((void**)&env, JNI_VERSION_1_6) != JNI_OK)
            attached = g_0017c868_vm->AttachCurrentThread(&env, nullptr) == JNI_OK;
    }
    ~JniScope() { if (attached) g_0017c868_vm->DetachCurrentThread(); }
    bool failed() {                                                  // a Java exception is logged and dropped
        if (!env->ExceptionCheck()) return false;
        env->ExceptionDescribe();
        env->ExceptionClear();
        return true;
    }
};

struct EglScope {                                                    // constructor fn_0014bc08, destructor fn_0014c1a8 (part 3)
    EGLDisplay display;                                              // +00 what was current before
    EGLContext context;                                              // +08
    EGLSurface draw;                                                 // +10
    EGLSurface read;                                                 // +18
    bool ok;                                                         // +20
    explicit EglScope(EGLSurface surface);                           // makes g_0017c598_gl.context current
    ~EglScope();                                                     // puts back what was current, or nothing
};
static_assert(sizeof(EglScope) == 0x28, "");

inline const std::string& pathString(XrPath p) { return g_0017c6e8_paths[p < g_0017c6e8_paths.size() ? p : 0]; }
inline int handOf(XrPath p) { return pathString(p).find("left") == std::string::npos ? 1 : 0; }   // anything without "left" is right

// Tangents of half the field of view of one picture: x across, y up. Inlined in 0013dcb0, 0013ebd0 and nHit (0014a768).
inline void viewTangents(const Screen& s, float& x, float& y) {
    float w = (float)(s.width > 16 ? s.width : 16), h = (float)(s.height > 9 ? s.height : 9);
    if (s.viewer) {
        y = tanf(s.halfFov);
        x = w * 0.5f / h * y;
        return;
    }
    y = 0.64f;
    x = w / h * 0.64f;
    if (x > 1.45f) { y = 1.45f / x * 0.64f; x = 1.45f; }
}
// First type that fits and has all wanted flags, else the first that fits, else 0. Inlined.
inline uint32_t memoryType(VkPhysicalDevice device, uint32_t bits, VkMemoryPropertyFlags want) {
    VkPhysicalDeviceMemoryProperties p;
    vkGetPhysicalDeviceMemoryProperties(device, &p);
    for (uint32_t i = 0; i < p.memoryTypeCount; i++)
        if ((bits >> i & 1) && (p.memoryTypes[i].propertyFlags & want) == want) return i;
    for (uint32_t i = 0; i < p.memoryTypeCount; i++)
        if (bits >> i & 1) return i;
    return 0;
}

// ---------------------------------------------------------------- part 1 functions used elsewhere
void fn_00135c38_updateSession();                                    // moves the session state along; lock held
XrPath fn_0013bcd0_internPath(const std::string& s);
void fn_0013cbd8_setState(XrSessionState state);                     // stores the state and queues the event
void fn_0013d334_callView(jmethodID method);                         // void method without arguments on the GameView
Pose fn_0013dcb0_spacePose(const Space* space, XrTime time, bool* active);   // in world space; takes the screen mutex
Pose fn_0013f174_headPose(XrTime time);                              // screen mutex must be held
// ---------------------------------------------------------------- functions of other parts used in part 1
GLuint fn_0014bcac_makeProgram(bool array);                          // 0 = failed
void fn_0014a9b8_destroyVkSwapchain();                               // waits for the frames, destroys views, framebuffers, semaphores, swapchain
void fn_0014ab24_startSensorThread();                                // std::thread(0014abf4).detach()
