// Declarations of part 2 (00140cac..001445a0). The shared structures, globals and helpers come from part 1.
#pragma once
#include "../part1/types.h"

// ---------------------------------------------------------------- compositor
// Uniform block "B" of the shader, std140. The names of the fields are those of the shader.
struct LayerUniforms {
    float row[3][4];                                 // 00 eye space to layer space: rotation rows, w = eye position
    float dispX, dispY, dispStereo, dispKind;        // 30 tan half width, tan half height, 1 = lenses, 0..3 projection, quad, cylinder, equirect
    float lensX, lensY, lensZ, lensW;                // 40 lens shift x, lens shift y, distortion r^2, distortion r^4
    float lens2X, lens2Y, lens2Z, lens2W;            // 50 lens scale, mask shape, width/height of one eye, -1 left or 1 right
    float a[4];                                      // 60 tangents or sizes, by kind
    float rect[4];                                   // 70 imageRect / swapchain size
    float scale[4];                                  // 80
    float bias[4];                                   // 90
    float howAlpha, howUnpremultiplied, howLinear, howFlip;  // a0
    float moreIndex, more1, more2, more3;            // b0 array index
};
static_assert(sizeof(LayerUniforms) == 0xc0, "LayerUniforms");

struct EyeLayer {                                    // one layer for one eye, 0xd8 bytes
    int32_t eye;                                     // 00
    LayerUniforms u;                                 // 04
    Swapchain* swapchain;                            // c8
    uint32_t arrayIndex;                             // d0
};
static_assert(sizeof(EyeLayer) == 0xd8 && offsetof(EyeLayer, swapchain) == 0xc8, "EyeLayer");

// ---------------------------------------------------------------- globals used only here
extern int64_t g_0017c8b0_rateTime;                  // time of the last "pictures a second" line, 0 before the first
extern uint64_t g_0017c8b8_rateCount;                // Session::frameCount at that time
extern std::atomic<bool> g_0017c930_pictureShown;    // "first picture" was reported

// ---------------------------------------------------------------- stages of xrEndFrame (all inlined there)
std::vector<EyeLayer> fn_00140d08_collectLayers(const XrFrameEndInfo* info, bool* stereo);
void fn_00142218_glShow(const std::vector<EyeLayer>& layers, bool stereo);
bool fn_00142260_vkChain();
void fn_00141c90_vkShow(const std::vector<EyeLayer>& layers, bool stereo);
extern const uint32_t g_001222fc_fragment[0x24c8 / 4];   // SPIR-V
extern const uint32_t g_001247c4_vertex[0x3bc / 4];      // SPIR-V
