// Structures of part 4 of libmetulas_menu.so (001435d0 .. 0014dab8). Offsets were read from disassembly.txt.
// Everything that other parts share comes from part1/types.h; here are only the structures this part adds.
#pragma once
#include <deque>

#include "../part1/types.h"

// ---- capture ----
// The fields of CaptureWindow, which part1/types.h only declares as 0x50 raw bytes. Same layout as in part5/types.h.
struct CaptureWindowFields {
    int source;             // +0x00  0..6 panel, 100/101 external picture
    float u0, v0, u1, v1;   // +0x04
    Vec3 position;          // +0x14
    Quat orientation;       // +0x20
    float width;            // +0x30  0 for a cylinder
    float height;           // +0x34
    float radius;           // +0x38  > 0: bent
    float angle;            // +0x3c
    float tint[4];          // +0x40  RGBA
};
static_assert(sizeof(CaptureWindowFields) == sizeof(CaptureWindow), "CaptureWindow");

// Captured by reference by the lambda 00157284 (crop of the game picture with the shape of the target).
struct PixelCropRefs {
    const int *w, *h;       // +0x00  rectangle of the view in the swapchain
    const int *x, *y;       // +0x10
    const int *texW, *texH; // +0x20
};

// Captured by reference by the lambda 00158334 (draws the game picture into a texture).
struct GlBlitRefs {
    const float* w;         // +0x00  rectangle of the view, 0 .. 1 of the swapchain
    const int* texW;        // +0x08
    const float* h;         // +0x10
    const int* texH;        // +0x18
    const float *x, *y;     // +0x20
    const bool* isArray;    // +0x30
    const GLuint* texture;  // +0x38
    const XrSwapchainSubImage* subImage;    // +0x40
    const bool* srgb;       // +0x48
    const GLint* sampler;   // +0x50  sampler of the game on unit 0, bound again afterwards
    float* crop;            // +0x58  out: part of the view that was drawn, u0 v0 u1 v1
};
static_assert(sizeof(GlBlitRefs) == 0x60, "GlBlitRefs");

// ---- layer with the controllers, hands and the ray ----

struct ModelPart { GLuint vao, vbo, ibo; int indexCount; };     // stride 0x10, g_0018f908[2]

// Controller model read by another thread, g_0018f880.
struct PendingModel {
    std::mutex lock;                // +0x00
    bool ready;                     // +0x28
    uint32_t model;                 // +0x2c
    std::vector<uint8_t> mesh;      // +0x30
    int texW, texH;                 // +0x48
    std::vector<uint8_t> pixels[2]; // +0x50  RGBA
};
static_assert(sizeof(PendingModel) == 0x80, "0018f880 .. 0018f900");

struct ControllerUniforms { GLint vp, model, part, tex, eye, tint, mat, alpha; };
struct LineUniforms { GLint vp, model, alpha, mode; };
struct HandUniforms {
    GLint vp, joints, eye, alpha, pass, inflate, fade, pinch, colorTop, colorBottom, opacity, outline;
};

struct WarpSettings {               // g_0019a810, see xrLocateViews; part 3 calls the fields y3 x0 x1 x2 x3 y0 y1
    float base;                     // +0x00
    float maxH, gainH, expH;        // +0x04
    float maxV, gainV, expV;        // +0x10
};
static_assert(sizeof(WarpSettings) == 0x1c, "0019a810 .. 0019a82c");

// Given and wanted for one game frame, ring of 16 at g_0018f548.
struct ViewRecord { XrTime time; float worldScale; float heightOffset; };
static_assert(sizeof(ViewRecord) == 0x10, "stride in xrLocateViews");

// Copies of the layers of the game for one xrEndFrame, a local of xrEndFrame. Destructor: 00149b50.
// The same as LayerStore in part3/001396a4_frame.h (there with an XrFrameEndInfo behind it, which needs no destructor).
struct FrameLayers {
    std::deque<XrCompositionLayerProjection> projections;                   // +0x00
    std::deque<std::vector<XrCompositionLayerProjectionView>> views;        // +0x30
    std::deque<XrCompositionLayerDepthInfoKHR> depthInfos;                  // +0x60
    std::deque<XrCompositionLayerSpaceWarpInfoFB> spaceWarps;               // +0x90
    std::deque<XrCompositionLayerQuad> quads;                               // +0xc0
    std::deque<XrCompositionLayerCylinderKHR> cylinders;                    // +0xf0
    std::deque<XrCompositionLayerEquirectKHR> equirects;                    // +0x120
    std::deque<XrCompositionLayerEquirect2KHR> equirects2;                  // +0x150
    std::vector<const XrCompositionLayerBaseHeader*> order;                 // +0x180
    ~FrameLayers();
};
static_assert(sizeof(FrameLayers) == 0x198, "offsets in 00149b50");
