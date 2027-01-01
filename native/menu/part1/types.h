// Structures of libmetulas_menu.so that part 1 (start of the file .. 00131f08) creates or fills.
// Addresses are Ghidra addresses (file address + 0x100000). Every offset was read from the code.
// Field names follow parts 2, 3 and 5 where those already had one. The binary has no symbols, so all names are ours.
// Do not include this next to the types.h of another part: some structures are defined in both, with the same layout.
#pragma once
#define XR_USE_PLATFORM_ANDROID
#define XR_USE_GRAPHICS_API_OPENGL_ES
#define XR_USE_GRAPHICS_API_VULKAN
#include <jni.h>
#include <EGL/egl.h>
#include <GLES3/gl32.h>
#include <vulkan/vulkan.h>
#include <openxr/openxr.h>
#include <openxr/openxr_platform.h>
#include <pthread.h>
#include <atomic>
#include <cmath>
#include <condition_variable>
#include <cstddef>
#include <cstdint>
#include <cstring>
#include <mutex>
#include <string>
#include <unordered_map>
#include <unordered_set>
#include <vector>

struct Vec2 { float x, y; };
struct Vec3 { float x, y, z; };
struct Quat { float x = 0, y = 0, z = 0, w = 1; };
struct Mat4 { float m[16]; };                       // column by column

// ---------------------------------------------------------------- input
// One controller. g_0019a610[2], 0 left, 1 right.
struct ControllerInput {
    uint8_t aimValid = 0;       // +00
    uint8_t gripValid = 0;      // +01
    uint8_t isBareHand = 0;     // +02  filled from g_0019a878
    uint8_t pad03 = 0;
    Vec3 aimPos{};              // +04
    Vec3 gripPos{};             // +10
    Quat aimRot;                // +1c
    Quat gripRot;               // +2c
    float trigger = 0;          // +3c
    float squeeze = 0;          // +40
    float stickX = 0;           // +44
    float stickY = 0;           // +48
    float pad4c = 0;            // +4c
    float button1 = 0;          // +50  A or X
    float button2 = 0;          // +54  B or Y
    float menu = 0;             // +58  left only
    float stickClick = 0;       // +5c
    float trigger2 = 0;         // +60
    float squeeze2 = 0;         // +64
    float touch1 = 0;           // +68
    float touch2 = 0;           // +6c
    float touchStick = 0;       // +70
    float touchTrigger = 0;     // +74
    float touchRest = 0;        // +78
};
static_assert(sizeof(ControllerInput) == 0x7c && offsetof(ControllerInput, trigger) == 0x3c, "ControllerInput");

// One tracked bare hand. g_0019a878[2], guarded by g_0019a850, filled by fn_0012e6d8.
struct BareHand {
    uint8_t tracked = 0;        // +00
    int64_t lastSeenMs = 0;     // +08  CLOCK_MONOTONIC
    Vec3 gripPos{};             // +10  the palm
    Vec3 aimPos{};              // +1c  index knuckle plus 1.5 cm along the pointing direction
    Vec3 rawPos{};              // +28  palm of the last frame
    Vec3 velocity{};            // +34  smoothed
    uint8_t hasVelocity = 0;    // +40  rawPos is valid
    Quat rawRot;                // +44  the palm as the runtime gave it
    Quat gripRot;               // +54  rawRot turned by 90 degrees about z
    Quat aimRot;                // +64
    float trigger = 0;          // +74  the larger one of index curl and pinch
    float pinch = 0;            // +78  thumb to index tip
    float squeeze = 0;          // +7c  curl of the other three fingers
    uint8_t button1 = 0;        // +80  thumb touches the middle finger
    uint8_t button2 = 0;        // +81  thumb touches the ring finger
    uint8_t stickClick = 0;     // +82  thumb touches the little finger (also starts the stick)
    uint8_t thumbRest = 0;      // +83
    Vec3 stickOrigin{};         // +84  where the palm was when the stick gesture began
    uint8_t stickActive = 0;    // +90
    float stickX = 0;           // +94
    float stickY = 0;           // +98
    uint8_t pad9c[4]{};
};
static_assert(sizeof(BareHand) == 0xa0 && offsetof(BareHand, rawRot) == 0x44 && offsetof(BareHand, stickX) == 0x94, "BareHand");

// The actions of the layer itself, g_0019a4f8. Index 0 left, 1 right. Made in fn_0012ac70.
struct ShimActions {
    XrAction menu;              // +00  g_0019a4f8  met_menu
    XrAction aimPose[2];        // +08  g_0019a500  met_aim_l, met_aim_r
    XrAction gripPose[2];       // +18  g_0019a510  met_grip_
    XrAction trigger[2];        // +28  g_0019a520  met_trig_
    XrAction squeeze[2];        // +38  g_0019a530  met_sqz_
    XrAction stickX[2];         // +48  g_0019a540  met_stx_
    XrAction stickY[2];         // +58  g_0019a550  met_sty_
    XrAction stickClick[2];     // +68  g_0019a560  met_stclk_
    XrAction button1[2];        // +78  g_0019a570  met_b1_
    XrAction button2[2];        // +88  g_0019a580  met_b2_
    struct Touch { XrAction button1, button2, stick, trigger, rest; } touch[2];   // +98  g_0019a590  met_t0_ .. met_t4_
    XrAction haptic[2];         // +e8  g_0019a5e0  met_hap_
};
static_assert(sizeof(ShimActions) == 31 * 8 && offsetof(ShimActions, haptic) == 0xe8, "ShimActions");

// What an action of the game stands for; value of g_0019aa48.
struct GameAction {
    uint8_t role = 0;           // +00  ActionRole
    int hand = 0;               // +04  0, 1, 2 = both
    XrPath source[2]{};         // +08  binding of the left and right hand
};
static_assert(sizeof(GameAction) == 0x18, "GameAction");
enum ActionRole : uint8_t {
    kRoleNone = 0, kRoleGripPose = 1, kRoleAimPose = 2, kRoleTriggerValue = 3, kRoleTriggerClick = 4,
    kRoleSqueezeValue = 5, kRoleSqueezeClick = 6, kRoleButton1 = 7, kRoleButton2 = 8, kRoleStick = 9,
    kRoleStickX = 10, kRoleStickY = 11, kRoleStickClick = 12, kRoleMenu = 13, kRoleTriggerTouch = 14, kRoleTouch = 15,
};
// Action space of the game; value of g_0019aa70.
struct GameSpace {
    XrAction action;            // +00
    int hand;                   // +08  0, 1 or -1
    bool detached;              // +0c
    XrPosef pose;               // +10
};
static_assert(sizeof(GameSpace) == 0x30, "GameSpace");

// ---------------------------------------------------------------- swapchains of the game
struct GameSwapchain {                  // value of g_001a4588 (map node + 18)
    uint32_t w = 0, h = 0;              // +00
    uint32_t arraySize = 0;             // +08  at least 1
    uint32_t sampleCount = 0;           // +0c  at least 1
    int64_t format = 0;                 // +10
    std::vector<GLuint> glImages;       // +18
    std::vector<VkImage> vkImages;      // +30
    uint32_t acquired = 0;              // +48  last index from xrAcquireSwapchainImage
    uint32_t released = 0;              // +4c  `acquired` at the last xrReleaseSwapchainImage
    bool hasReleased = false;           // +50
};
static_assert(sizeof(GameSwapchain) == 0x58 && offsetof(GameSwapchain, acquired) == 0x48, "GameSwapchain");

// ---------------------------------------------------------------- menu panels
// g_0019aae8[7]: 1 dock, 2 main window, 3 keyboard, 4 left window, 5 right window, 6 strip above the active panel.
struct Panel {
    int32_t texW = 0, texH = 0;         // +00
    float widthM = 1, heightM = 1;      // +08  metres at scale 1
    float usedW = 0, usedH = 0;         // +10  used part of the texture in pixels, <= 0 = all
    Vec3 pos{};                         // +18  drawn pose
    Vec3 targetPos{};                   // +24
    Quat rot;                           // +30
    Quat targetRot;                     // +40
    float scale = 0.58f;                // +50
    float targetScale = 0.58f;          // +54
    float shown = 0;                    // +58  0 hidden .. 1 shown, animated
    float targetShown = 0;              // +5c  from the host (message 10)
    XrSwapchain swapchain = 0;          // +60
    std::vector<GLuint> glImages;       // +68
    std::vector<VkImage> vkImages;      // +80
    std::vector<uint8_t> pixels;        // +98  RGBA, top row first
    bool ready = false;                 // +b0  a picture arrived
    bool dirty = false;                 // +b1  it still has to be uploaded
    int32_t version = 0;                // +b4  counts the pictures
    bool imageFilled[8]{};              // +b8  per swapchain image: written once
    int32_t dirtyTop[8]{};              // +c0  per swapchain image: rows still to be written, inclusive
    int32_t dirtyBottom[8] = {-1, -1, -1, -1, -1, -1, -1, -1};   // +e0  below dirtyTop = nothing
    std::mutex lock;                    // +100
};
static_assert(sizeof(Panel) == 0x128 && offsetof(Panel, swapchain) == 0x60 && offsetof(Panel, pixels) == 0x98 &&
              offsetof(Panel, dirtyTop) == 0xc0 && offsetof(Panel, lock) == 0x100, "Panel");

struct PanelPose { Vec3 pos{}; Quat rot{0, 0, 0, 0}; float scale = 0; };                // 20
struct PanelCustomPose { uint8_t active = 0; uint8_t pad[3]{}; PanelPose local{{}, {0, 0, 0, 1}, 1}; };   // 24
struct PanelHitRects { float r[4][4]; };                                               // 40, pixels, straight from the host
static_assert(sizeof(PanelPose) == 0x20 && sizeof(PanelCustomPose) == 0x24, "PanelPose");

// Panel that is being moved with the trigger, g_0019b69c.
struct PanelGrab {
    int panel = -1;                     // +00
    int snapPanel = -1;                 // +04
    int pointPanel = -1;                // +08
    float distance = 1;                 // +0c
    float scalePerMetre = 1;            // +10
    Vec3 point{};                       // +14
    Vec3 localPoint{};                  // +20
    PanelPose origin;                   // +2c
    PanelPose snapPose;                 // +4c
};
static_assert(sizeof(PanelGrab) == 0x6c, "PanelGrab");

// Drawn ray and cursor, g_0019b710.
struct Pointer {
    uint8_t visible = 0;                // +00
    uint8_t hit = 0;                    // +01
    uint8_t pressed = 0;                // +02
    float trigger = 0;                  // +04
    Vec3 start{};                       // +08
    Vec3 end{};                         // +14
    Vec3 cursor{};                      // +20
    uint8_t cursorValid = 0;            // +2c  g_0019b73c
    float cursorAlpha = 0;              // +30  g_0019b740
    int cursorPanel = -2;               // +34  g_0019b744
};
static_assert(sizeof(Pointer) == 0x38 && offsetof(Pointer, cursorValid) == 0x2c, "Pointer");

// ---------------------------------------------------------------- SteamVR style menu (mode 6)
struct SceneQuad { uint8_t raw[0xcc]; };                     // fields: see part2/types.h
struct SceneState {                                          // g_0019b7a8 and, for the render side, g_0019d804
    uint8_t valid = 0;                                       // +00
    int count = 0;                                           // +04
    uint8_t pad08[0x40]{};                                   // +08
    Vec2 atlasSize{1, 1};                                    // +48
    float laser = 0;                                         // +50
    SceneQuad quads[40]{};                                   // +54
};
static_assert(sizeof(SceneState) == 0x2034, "SceneState");

// Movement of the "movable" windows, g_0018f670, guarded by g_0018f648. Here only what the host sends (message 1f).
struct SceneGrab {
    uint8_t requested = 0;                                   // +00
    uint8_t active = 0;                                      // +01
    uint8_t pad02[0x12]{};                                   // +02  fields: see part2/types.h
    float request[14]{};                                     // +14  id, hand, pos xyz, rot wxyz, min and max distance, face head, follow, stick speed
    uint8_t rest[0x6c]{};                                    // +4c
};
static_assert(sizeof(SceneGrab) == 0xb8 && offsetof(SceneGrab, request) == 0x14, "SceneGrab");

// ---------------------------------------------------------------- hands drawn in the game
struct HandPoseJoint { Vec3 p{}; Quat q{0, 0, 0, 0}; };      // 1c, starts as zero bytes
typedef HandPoseJoint HandPose[26];                          // 2d8
struct HandPoseLibrary { HandPose pose[24]; };               // 4440
static_assert(sizeof(HandPoseLibrary) == 0x4440, "HandPoseLibrary");

// Hand mesh of the runtime, one hand: g_0018f9d8[2].
struct HandMesh {
    GLuint vao = 0, vbo = 0, ibo = 0;                        // +000
    int indexCount = 0;                                      // +00c
    Mat4 inverseBind[26]{};                                  // +010
    float fade[4] = {0, 0, -1.0f, 0.03f};                    // +690  plane at the wrist: normal and distance (part 4)
    bool loaded = false;                                     // +6a0  g_00190078
};
static_assert(sizeof(HandMesh) == 0x6a4 && offsetof(HandMesh, loaded) == 0x6a0, "HandMesh");

// ---------------------------------------------------------------- pictures from the home app, capture
struct ExternalPicture {                                     // g_001a4808[2]
    std::mutex lock;                                         // +00
    std::vector<uint8_t> pixels;                             // +28  RGBA
    int32_t width = 0, height = 0;                           // +40
    int32_t version = 0;                                     // +48
};
static_assert(sizeof(ExternalPicture) == 0x50, "ExternalPicture");

struct CaptureWindow { uint8_t raw[0x50]; };                 // fields: see part5/types.h
struct CaptureCamera { Vec3 pos{}; Quat rot; float tanLeft = -1, tanRight = 1, tanBottom = -1, tanTop = 1; };
struct CaptureScene {
    CaptureCamera camera;                                    // +00
    std::vector<CaptureWindow> windows;                      // +30
    CaptureCamera controllersCamera;                         // +48
    bool valid = false;                                      // +74
};
static_assert(sizeof(CaptureCamera) == 0x2c && sizeof(CaptureScene) == 0x78, "CaptureScene");

struct CaptureState {                                        // g_001a4998
    int32_t eye = -1;                                        // +00  eye to record in this frame
    bool b04 = false, b05 = false;                           // +04  a photo is wanted; g_001a49d0 holds the controllers picture (part 4)
    bool buffered[2]{};                                      // +06  the pixel buffer holds a picture
    CaptureCamera controllersCamera;                         // +08
    std::vector<uint8_t> controllers;                        // +38  640 x 640 RGBA
    GLuint buffers[2]{};                                     // +50  pixel buffers of the controllers picture
    CaptureScene scene[2];                                   // +58, +d0
    int32_t i148 = 0, i14c = -1;                             // +148  from here on GL objects, see CaptureGl in part5/types.h
    uint8_t pad150[0x18]{};                                  // +150
    int32_t uniforms[6] = {-1, -1, -1, -1, -1, -1};          // +168  GL uniform locations
    uint8_t pad180[0x28]{};                                  // +180  textures, size, pixel buffers, see part4/common.h
    int64_t lastPictureMs = 0;                               // +1a8  g_001a4b40
    int64_t lastStoredMs = 0;                                // +1b0  g_001a4b48
    std::mutex lock;                                         // +1b8
    std::vector<uint8_t> stored;                             // +1e0  last stored picture, 640 x 360, 5 bytes in front
    std::vector<uint8_t> frame;                              // +1f8  packet: mode, u16 width, u16 height, RGBA
};
static_assert(sizeof(CaptureState) == 0x210 && offsetof(CaptureState, lock) == 0x1b8 &&
              offsetof(CaptureState, scene) == 0x58, "CaptureState");

struct CaptureJob;                                           // part5/types.h
struct CaptureQueue {                                        // g_001a4778
    std::mutex lock;                                         // +00
    std::condition_variable wake;                            // +28
    std::vector<CaptureJob*> pending;                        // +58
    std::vector<CaptureJob*> spare;                          // +70
    bool threadRunning = false;                              // +88
};
static_assert(offsetof(CaptureQueue, pending) == 0x58 && offsetof(CaptureQueue, threadRunning) == 0x88, "CaptureQueue");

struct FrameMips {                                           // g_001a5608[9], destroyed by fn_00127118
    std::vector<uint8_t> level[4];                           // +00
    int32_t width[4];                                        // +60
    int32_t height[4];                                       // +70
    int32_t version = -1;                                    // +80
    uint32_t built = 0;                                      // +84
};
static_assert(sizeof(FrameMips) == 0x88, "FrameMips");

// ---------------------------------------------------------------- correction of the field of view ("FOV warp")
struct WarpSet { VkImage image; int32_t format; bool isArray; uint32_t layers; VkImageView view; VkDescriptorSet set; };
static_assert(sizeof(WarpSet) == 0x28 && offsetof(WarpSet, view) == 0x18, "WarpSet");
struct WarpProgram { GLint uTex = -1, uRealTan = -1, uGameTan = -1, uSubRect = -1, uWarpX = -1, uWarpY = -1; };
// One object in the binary: its destructor 00128080 gets g_001a4c08 and frees all nine vectors.
// Part 3 calls the pieces g_001a4c08, g_001a4c8c and g_001a4cd8.
struct FovWarp {
    XrSwapchain eye[2]{};                                    // +00  g_001a4c08
    std::vector<GLuint> gl[2];                               // +10
    std::vector<VkImage> vk[2];                              // +40
    XrExtent2Di size{};                                      // +70
    int64_t format = 0;                                      // +78
    bool logged = false;                                     // +80
    GLuint fbo = 0, vao = 0, vbo = 0;                        // +84  g_001a4c8c
    GLuint program = 0, programArray = 0;                    // +90
    WarpProgram u, uArray;                                   // +98, +b0
    bool vkLoaded = false;                                   // +c8  g_001a4cd0, the function table is filled
    bool vkReady = false;                                    // +c9  g_001a4cd1, pipelines and views exist
    VkCommandBuffer cmd = 0;                                 // +d0  g_001a4cd8
    VkFence fence = 0;                                       // +d8
    VkSampler sampler = 0;                                   // +e0
    VkDescriptorSetLayout setLayout = 0;                     // +e8
    VkDescriptorPool pool = 0;                               // +f0
    VkPipelineLayout layout = 0;                             // +f8
    VkRenderPass renderPass = 0;                             // +100
    VkPipeline pipeline = 0, pipelineArray = 0;              // +108
    std::vector<VkImageView> views[2];                       // +118, +130
    std::vector<VkFramebuffer> framebuffers[2];              // +148, +160
    std::vector<WarpSet> sets;                               // +178
};
static_assert(offsetof(FovWarp, vk) == 0x40 && offsetof(FovWarp, fbo) == 0x84 && offsetof(FovWarp, vkLoaded) == 0xc8 &&
              offsetof(FovWarp, cmd) == 0xd0 && offsetof(FovWarp, views) == 0x118 && offsetof(FovWarp, sets) == 0x178, "FovWarp");
// Vulkan functions for it, g_001a4d98, filled by fn_0015c3ac.
struct FovWarpVkTable {
    PFN_vkCreateShaderModule CreateShaderModule;                     // +00
    PFN_vkDestroyShaderModule DestroyShaderModule;                   // +08
    PFN_vkCreateSampler CreateSampler;                               // +10
    PFN_vkDestroySampler DestroySampler;                             // +18  g_001a4db0
    PFN_vkCreateDescriptorSetLayout CreateDescriptorSetLayout;       // +20
    PFN_vkDestroyDescriptorSetLayout DestroyDescriptorSetLayout;     // +28  g_001a4dc0
    PFN_vkCreateDescriptorPool CreateDescriptorPool;                 // +30
    PFN_vkDestroyDescriptorPool DestroyDescriptorPool;               // +38  g_001a4dd0
    PFN_vkResetDescriptorPool ResetDescriptorPool;                   // +40  g_001a4dd8
    PFN_vkAllocateDescriptorSets AllocateDescriptorSets;             // +48
    PFN_vkUpdateDescriptorSets UpdateDescriptorSets;                 // +50
    PFN_vkCreatePipelineLayout CreatePipelineLayout;                 // +58
    PFN_vkDestroyPipelineLayout DestroyPipelineLayout;               // +60  g_001a4df8
    PFN_vkCreateRenderPass CreateRenderPass;                         // +68
    PFN_vkDestroyRenderPass DestroyRenderPass;                       // +70  g_001a4e08
    PFN_vkCreateGraphicsPipelines CreateGraphicsPipelines;           // +78
    PFN_vkDestroyPipeline DestroyPipeline;                           // +80  g_001a4e18
    PFN_vkCreateImageView CreateImageView;                           // +88
    PFN_vkDestroyImageView DestroyImageView;                         // +90  g_001a4e28
    PFN_vkCreateFramebuffer CreateFramebuffer;                       // +98
    PFN_vkDestroyFramebuffer DestroyFramebuffer;                     // +a0  g_001a4e38
    PFN_vkCmdBeginRenderPass CmdBeginRenderPass;                     // +a8
    PFN_vkCmdEndRenderPass CmdEndRenderPass;                         // +b0
    PFN_vkCmdBindPipeline CmdBindPipeline;                           // +b8
    PFN_vkCmdBindDescriptorSets CmdBindDescriptorSets;               // +c0
    PFN_vkCmdPushConstants CmdPushConstants;                         // +c8
    PFN_vkCmdSetViewport CmdSetViewport;                             // +d0
    PFN_vkCmdSetScissor CmdSetScissor;                               // +d8
    PFN_vkCmdDraw CmdDraw;                                           // +e0
    PFN_vkDeviceWaitIdle DeviceWaitIdle;                             // +e8  g_001a4e80
};
static_assert(sizeof(FovWarpVkTable) == 0xf0 && offsetof(FovWarpVkTable, DestroyFramebuffer) == 0xa0, "FovWarpVkTable");
// Image in which a game picture is made smaller for recording, g_001a4ba8, filled by fn_0015734c.
struct CaptureVk {
    bool loaded = false;                                     // +00
    VkImage image = 0;                                       // +08  g_001a4bb0
    VkDeviceMemory memory = 0;                               // +10
    int32_t w = 0, h = 0;                                    // +18
    int64_t format = 0;                                      // +20  UNSURE: 64 bit, compared with an argument of fn_0015734c
    PFN_vkCreateImage CreateImage = nullptr;                 // +28
    PFN_vkDestroyImage DestroyImage = nullptr;               // +30  g_001a4bd8
    PFN_vkGetImageMemoryRequirements GetImageMemoryRequirements = nullptr;   // +38
    PFN_vkBindImageMemory BindImageMemory = nullptr;         // +40
    PFN_vkFreeMemory FreeMemory = nullptr;                   // +48  g_001a4bf0
    PFN_vkCmdBlitImage CmdBlitImage = nullptr;               // +50
    PFN_vkCmdCopyImageToBuffer CmdCopyImageToBuffer = nullptr;               // +58
};
static_assert(sizeof(CaptureVk) == 0x60 && offsetof(CaptureVk, FreeMemory) == 0x48, "CaptureVk");

// Vulkan objects and functions of the game's device, g_0019a3d8, cleared for every session.
struct GameVulkan {
    VkInstance instance;                                     // +00  g_0019a3d8
    VkPhysicalDevice physicalDevice;                         // +08
    VkDevice device;                                         // +10  g_0019a3e8
    uint32_t queueFamily, queueIndex;                        // +18
    VkQueue queue;                                           // +20  g_0019a3f8
    VkCommandPool commandPool;                               // +28  g_0019a400
    VkCommandBuffer cmd;                                     // +30
    VkFence fence;                                           // +38
    VkBuffer staging;                                        // +40
    VkDeviceMemory stagingMemory;                            // +48
    VkDeviceSize stagingSize;                                // +50  960000 (hex) once made
    void* mapped;                                            // +58
    void* functions[18];                                     // +60  g_0019a438 .. g_0019a4c0, listed in globals.h
};
static_assert(sizeof(GameVulkan) == 0xf0, "GameVulkan");

// ---------------------------------------------------------------- "walls" (part 5), only what the static initialiser sets
struct RoomWalls {                                           // g_001a4e88
    bool enabled = false;                                    // +00
    bool stationary = true;                                  // +01
    bool b02 = false, b03 = false, b04 = false, b05 = false; // +02
    float sensitivity = 1.0f;                                // +08
    float floorY = 0;                                        // +0c
    float r = 0.11f, g = 0.45f, b = 1.0f;                    // +10
    std::vector<Vec2> polygon;                               // +20
    XrSession session = 0;                                   // +38
    XrSpace stage = 0;                                       // +40
    float lastDistance[3] = {9, 9, 9};                       // +48
    uint8_t rest[0x94]{};                                    // +54
    XrTime lastTime = 0;                                     // +e8
    uint8_t quads[0x280]{};                                  // +f0  fields: see part3/001396a4_frame.h
    XrPassthroughFB passthrough = 0;                         // +370
    XrPassthroughLayerFB passthroughLayer = 0;               // +378
    uint8_t passthroughInfo[0x28]{};                         // +380
};
static_assert(sizeof(RoomWalls) == 0x3a8 && offsetof(RoomWalls, lastDistance) == 0x48 && offsetof(RoomWalls, passthrough) == 0x370, "RoomWalls");

// ---------------------------------------------------------------- helpers of this part
// Marks the calling thread as "Metulas itself" while the real runtime works. See fn_00129148. 20 bytes, sometimes new'd.
struct MetulasCallGuard {
    JNIEnv* env;                                             // +00  null = nothing to undo
    bool attached;                                           // +08
    jclass owner;                                            // +10  class that has the static int "asMetulas"
    jfieldID field;                                          // +18
};
static_assert(sizeof(MetulasCallGuard) == 0x20, "MetulasCallGuard");

// Exchanged with libmetulas_xr.so through its export "metulasMenuLink", g_001a4518.
struct MenuLinkTable {
    int (*pressMenu)(int press);                             // +00  fn_0014d14c (part 4)
    bool (*rayHitsMenu)(const float* pos, const float* dir); // +08  fn_0014d284 (part 4)
    void (*onMenuOpen)(bool open);                           // +10  g_001a4528, filled by the other library
    int (*pointerState)();                                   // +18  g_001a4530, filled by the other library
};
