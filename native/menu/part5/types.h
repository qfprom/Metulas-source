// libmetulas_menu.so, part 5: structures that only the functions from 0014dab8 to the end use, or whose
// fields part1/types.h leaves open. Every offset was read from disassembly.txt. The binary has no symbols, so
// names are ours; names of parts 1 to 4 are used where they had one.
#pragma once
#include <deque>

#include "../part1/types.h"

struct HandAnchor { Vec3 pos; Quat rot; };   // as in part2/menu_state.h
static_assert(sizeof(HandAnchor) == 0x1c, "HandAnchor");

// The fields of SceneQuad, which part1/types.h declares as raw bytes. Same as part2/types.h.
struct SceneQuadFields {
    int id;                      // +00
    int anchor;                  // +04
    int surface;                 // +08
    uint8_t interactive;         // +0c
    uint8_t flag1, movable, aimAnchor;  // +0d
    float f10, f14, f18, f1c;    // +10
    float radius;                // +20  > 0: bent around a cylinder of this radius
    float tilt;                  // +24  rotation about x, radians
    float x0, x1;                // +28  metres, along the arc when bent
    float y0, y1;                // +30  y0 lower edge, y1 upper edge
    float u0, v0, u1, v1;        // +38
    float sortBias;              // +48  added to the distance when choosing the nearest (f48 in part 2)
    Mat4 local;                  // +4c
    Mat4 world;                  // +8c
};
static_assert(sizeof(SceneQuadFields) == sizeof(SceneQuad), "SceneQuad");

// Result of fn_00151b88_hitScene, same as part2/types.h.
struct SceneHit {
    int quad;                    // +00  -1: nothing hit
    float distance;              // +04  1e9 when nothing was hit
    float u, v;                  // +08  0 .. 0.9995
    Vec3 pos;                    // +10
    Quat rot;                    // +1c  of the hit piece of the window
};
static_assert(sizeof(SceneHit) == 0x2c, "SceneHit");

// g_001a4930[2], same as part2/types.h.
struct ScenePointer {
    Vec3 pos;                    // +00  aim pose
    Quat rot;                    // +0c
    uint8_t valid;               // +1c
    float trigger;               // +20
    float stickY;                // +24
};
static_assert(sizeof(ScenePointer) == 0x28, "ScenePointer");

// The fields of SceneGrab that fn_00150d2c reads; part1/types.h leaves them open. Complete in part2/types.h.
struct SceneGrabFields {
    uint8_t requested, active, held, b03;  // +00
    uint8_t faceHead;            // +04
    int id;                      // +08
    int hand;                    // +0c
    int frames;                  // +10
    uint8_t pad14[0x54];         // +14
    Vec3 pos;                    // +68
    uint8_t pad74[0x1c];         // +74
    Quat rot;                    // +90
    uint8_t pada0[0x18];         // +a0
};
static_assert(sizeof(SceneGrabFields) == sizeof(SceneGrab) && offsetof(SceneGrabFields, rot) == 0x90, "SceneGrab");

// Pose as the home app expects it: w in front of x, y, z.
struct WirePose { Vec3 pos; float w, x, y, z; };
static_assert(sizeof(WirePose) == 0x1c, "WirePose");

// Message 1e, sent by fn_00150d2c_sendHeadAndHands.
struct HeadHandsPacket {
    WirePose head;               // +00
    WirePose grip[2];            // +1c
    WirePose aim[2];             // +54
    float pointingHand;          // +8c  g_0019b70c + 2, the anchor number of SceneQuad
    float stickY;                // +90  of the pointing hand
    float zero94;                // +94
    float grabbedId;             // +98  window that is being moved, 0 none
    WirePose grabbedPose;        // +9c
    float grabFrames;            // +b8
};
static_assert(sizeof(HeadHandsPacket) == 0xbc, "HeadHandsPacket");

// Message 21 and what part 3 makes of it, g_0018f4b8. As in part3/001396a4_frame.h.
struct LiveRequest {
    std::mutex lock;             // +00
    jlong source;                // +28  ticket of the home app; a number, part 3 calls it jobject
    int32_t w, h;                // +30
    int32_t panel;               // +38
    float left, top, right, bottom;  // +3c
};
static_assert(sizeof(LiveRequest) == 0x50 && offsetof(LiveRequest, source) == 0x28, "LiveRequest");
struct LiveThreadArgs { jobject surface; jlong source; };   // malloc'ed by part 3, freed by fn_0015d71c

struct WorldScale { XrTime time; float scale, floor; };     // as in part 3; only scale is read here

// Changed copies of the game's layers, a local of xrEndFrame. Same as in part 3 (there 1c0 bytes: an
// XrFrameEndInfo follows). INDEX.md lists the functions of the eight deques.
struct LayerStore {
    std::deque<XrCompositionLayerProjection> projections;              // +000
    std::deque<std::vector<XrCompositionLayerProjectionView>> views;   // +030
    std::deque<XrCompositionLayerDepthInfoKHR> depths;                 // +060
    std::deque<XrCompositionLayerSpaceWarpInfoFB> spaceWarps;          // +090
    std::deque<XrCompositionLayerQuad> quads;                          // +0c0
    std::deque<XrCompositionLayerCylinderKHR> cylinders;               // +0f0
    std::deque<XrCompositionLayerEquirectKHR> equirects;               // +120
    std::deque<XrCompositionLayerEquirect2KHR> equirects2;             // +150
};
static_assert(sizeof(LayerStore) == 0x180, "LayerStore");

// ---------------------------------------------------------------- capture
// The fields of CaptureWindow, which part1/types.h declares as raw bytes. Same as part4/types.h.
struct CaptureWindowFields {
    int32_t source;              // +00  0..6 panel, 100/101 external picture
    float u0, v0, u1, v1;        // +04
    Vec3 position;               // +14
    Quat orientation;            // +20
    float width;                 // +30
    float height;                // +34
    float radius;                // +38  > 0: bent
    float angle;                 // +3c  whole arc, radians
    float tint[4];               // +40  RGBA
};
static_assert(sizeof(CaptureWindowFields) == sizeof(CaptureWindow), "CaptureWindow");

// Work for the capture thread.
struct CaptureJob {
    std::vector<uint8_t> frame;        // +00  tag, u16 width, u16 height, RGBA
    std::vector<uint8_t> controllers;  // +18  640 x 640 RGBA
    uint64_t length;                   // +30  bytes of `frame` to send
    CaptureScene scene;                // +38
    bool hasControllers;               // +b0
    bool photo;                        // +b1  false: a video frame
};
static_assert(sizeof(CaptureJob) == 0xb8, "CaptureJob");

// The GL part of CaptureState (g_001a4998), from +148 = g_001a4ae0 on. Filled by fn_00158128.
struct CaptureGl {
    GLuint sampler;                    // +00  g_001a4ae0
    GLint uLayer;                      // +04  g_001a4ae4
    bool tried;                        // +08  g_001a4ae8
    GLuint fbo, vao;                   // +0c  g_001a4aec
    GLuint program, programArray;      // +14  g_001a4af4  sampler2D, sampler2DArray
    bool skipDecode;                   // +1c  g_001a4afc  GL_EXT_texture_sRGB_decode is used
    GLint uEncode, uEncodeArray;       // +20  g_001a4b00
    GLint uRect, uTex, uRectArray, uTexArray;   // +28  g_001a4b08
    uint8_t pad38[0x10];               // +38  textures of part 4
    GLuint pixelBuffers[2];            // +48  g_001a4b28
};
static_assert(offsetof(CaptureGl, pixelBuffers) == 0x48 && offsetof(CaptureState, i148) == 0x148, "CaptureGl");

// Captured by reference by the lambda 00157284. Same as part4/types.h.
struct PixelCropRefs {
    const int *w, *h;                  // +00  rectangle of the view in the swapchain
    const int *x, *y;                  // +10
    const int *texW, *texH;            // +20
};
// Captured by reference by the lambda 00158334. Same as part4/types.h.
struct GlBlitRefs {
    const float* w;                    // +00  rectangle of the view, 0 .. 1 of the swapchain
    const uint32_t* texW;              // +08
    const float* h;                    // +10
    const uint32_t* texH;              // +18
    const float *x, *y;                // +20
    const bool* isArray;               // +30
    const GLuint* texture;             // +38
    const XrSwapchainSubImage* subImage;    // +40
    const bool* srgb;                  // +48
    const GLint* sampler;              // +50  sampler of the game on unit 0, bound again afterwards
    float* crop;                       // +58  out: part of the view that was drawn, u0 v0 u1 v1
};
static_assert(sizeof(GlBlitRefs) == 0x60, "GlBlitRefs");

// A picture for fn_0015aef0_drawQuad.
struct Picture {
    const uint8_t* pixels;             // +00
    int32_t width, height;             // +08
    bool flip;                         // +10  the rows are stored bottom-up
};

// ---------------------------------------------------------------- other lambdas
struct SwapchainMaker {                // 0015be14, as in part 3
    const int64_t* format;
    PFN_xrCreateSwapchain create;
    PFN_xrEnumerateSwapchainImages images;
};
struct HandVertex {                    // 38 bytes, 14 floats
    Vec3 pos, normal;
    float joint[4];
    float weight[4];
};
static_assert(sizeof(HandVertex) == 0x38, "HandVertex");
struct HandMeshBuilder {               // 0015d81c, as in part4/common.h (there the vertices are plain floats)
    const Vec3* joints;
    std::vector<HandVertex>* vertices;
    std::vector<uint16_t>* indices;
};

// g_0019a3d8.functions with their types.
struct GameVulkanFunctions {
    PFN_vkGetPhysicalDeviceMemoryProperties GetPhysicalDeviceMemoryProperties;  // g_0019a438
    PFN_vkGetDeviceQueue GetDeviceQueue;                                        // g_0019a440
    PFN_vkCreateCommandPool CreateCommandPool;                                  // g_0019a448
    PFN_vkAllocateCommandBuffers AllocateCommandBuffers;                        // g_0019a450
    PFN_vkCreateFence CreateFence;                                              // g_0019a458
    PFN_vkResetFences ResetFences;                                              // g_0019a460
    PFN_vkWaitForFences WaitForFences;                                          // g_0019a468
    PFN_vkCreateBuffer CreateBuffer;                                            // g_0019a470
    PFN_vkGetBufferMemoryRequirements GetBufferMemoryRequirements;              // g_0019a478
    PFN_vkAllocateMemory AllocateMemory;                                        // g_0019a480
    PFN_vkBindBufferMemory BindBufferMemory;                                    // g_0019a488
    PFN_vkMapMemory MapMemory;                                                  // g_0019a490
    PFN_vkBeginCommandBuffer BeginCommandBuffer;                                // g_0019a498
    PFN_vkEndCommandBuffer EndCommandBuffer;                                    // g_0019a4a0
    PFN_vkResetCommandBuffer ResetCommandBuffer;                                // g_0019a4a8
    PFN_vkCmdPipelineBarrier CmdPipelineBarrier;                                // g_0019a4b0
    PFN_vkCmdCopyBufferToImage CmdCopyBufferToImage;                            // g_0019a4b8
    PFN_vkQueueSubmit QueueSubmit;                                              // g_0019a4c0
};
static_assert(sizeof(GameVulkanFunctions) == sizeof(GameVulkan::functions), "GameVulkan");
