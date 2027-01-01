// Stages of fn_001447a4_handsLayer. In the binary they are all ONE function (001447a4 .. 00149588, landing pads
// of exceptions from 00149460 on); the split and the names of the stages are ours.
#pragma once
#include "common.h"

const int kLayerSize = 640;                             // width and height of both swapchains, set in part 3
const size_t kLayerBytes = 0x190000;                    // 640 * 640 * 4

// ---- made once by stageInit ----
extern bool g_0018f7e0;                                 // everything below exists
extern bool g_0018f7e1;                                 // the game uses Vulkan: own EGL context, pixels are copied
extern EGLDisplay g_0018f7e8;
extern EGLContext g_0018f7f0;
extern EGLSurface g_0018f7f8;                           // 640 x 640 pbuffer
extern GLuint g_0018f800;                               // framebuffer
extern GLuint g_0018f804;                               // depth, GL_DEPTH_COMPONENT24
extern GLuint g_0018f808;                               // colour, only with Vulkan
extern GLuint g_0018f80c, g_0018f810, g_0018f814;       // programs: controller, line, hand
extern ControllerUniforms g_0018f818;
extern LineUniforms g_0018f838;
extern HandUniforms g_0018f848;
extern GLuint g_0018f878, g_0018f87c;                   // vertex array and buffer of ray and cursor
extern HandMesh g_0018f9d8[2];

// ---- controller models ----
extern PendingModel g_0018f880;
extern bool g_0018f900;                                 // a model is loaded
extern uint32_t g_0018f904;                             // its number, selects tint and stick angle
extern ModelPart g_0018f908[2];
extern Vec3 g_0018f928[2][7];                           // turning points of the seven parts
extern GLuint g_0018f9d0[2];                            // textures

// ---- swapchains of the layer (part 3) ----
extern bool g_0019a278;                                 // they exist
extern XrSwapchain g_0019a280[2];
extern std::vector<GLuint> g_0019a290[2];
extern std::vector<VkImage> g_0019a2c0[2];
extern std::vector<uint8_t> g_0019a2f0;                 // pixels on the way to Vulkan

struct EyeView { Quat rot; Vec3 pos; XrFovf fov; };

struct SavedEgl {
    EGLDisplay display; EGLSurface draw, read; EGLContext context;
    void store() {
        display = eglGetCurrentDisplay();
        draw = eglGetCurrentSurface(EGL_DRAW);
        read = eglGetCurrentSurface(EGL_READ);
        context = eglGetCurrentContext();
    }
    void restore() const {
        if (context == EGL_NO_CONTEXT || display == EGL_NO_DISPLAY)
            eglMakeCurrent(g_0018f7e8, EGL_NO_SURFACE, EGL_NO_SURFACE, EGL_NO_CONTEXT);
        else
            eglMakeCurrent(display, draw, read, context);
    }
};

struct LineVertex { Vec3 pos; float u, v; float r, g, b, a; };
static_assert(sizeof(LineVertex) == 0x24, "stride of g_0018f878");
struct HandVertex { Vec3 pos, normal; float joint[4], weight[4]; };
static_assert(sizeof(HandVertex) == 0x38, "stride of HandMesh");

bool stageInit();                                                                       // 00144a10 .. 00144b60, 00147ed0 .. 0014945c
void stageHandMesh(PFN_xrGetHandMeshFB getMesh, int hand);                              // 0014841c .. 001492e0
bool stageEyeViews(const XrFrameEndInfo* info, const XrCompositionLayerProjection* game,
                   PFN_xrLocateSpace locateSpace, EyeView out[2]);                      // 00144c68 .. 0014502c
void stageUploadModel();                                                                // 001450d8 .. 001456cc
void stageControllers(float alpha, const Mat4& vp, Vec3 eye);                           // 00145c28 .. 0014613c
void stageHands(float alpha, const Mat4& vp, Vec3 eye);                                 // 00146140 .. 00146fe4
void stagePointer(float alpha, const Mat4& vp, Vec3 eye);                               // 00146ff4 .. 001478d4
void stageKeepForCapture(const EyeView& view);                                          // 0014796c .. 00147de8

// Matrices, inlined everywhere in the binary.
Mat4 mul(const Mat4& a, const Mat4& b);
Mat4 poseMatrix(Quat q, Vec3 t);
Mat4 inversePose(Quat q, Vec3 t);                                                       // R^T, -R^T t
Mat4 translation(float x, float y, float z);
Quat aboutX(float degrees);
Quat aboutY(float degrees);
Quat aboutZ(float degrees);
