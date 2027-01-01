// Globals and functions used by part 5. Shared ones come from part1/globals.h; here are only the ones that are
// missing there. Addresses are Ghidra addresses.
#pragma once
#include "../part1/globals.h"
#include "types.h"

// ---- poses, all filled by fn_00150d2c_sendHeadAndHands ----
extern float g_001a4438, g_0018f4a8, g_001a443c;                // last head: position x, y (starts at 1.6), z
extern float g_001a4440, g_001a4444, g_001a4448, g_0018f4ac;    // last head: rotation x, y, z, w (starts at 1)
extern HandAnchor g_001a4628[2];                                // grip pose per hand
extern HandAnchor g_001a4660[2];                                // aim pose per hand
extern ScenePointer g_001a4930[2];
extern Vec3 g_001a4980;                                         // head position
extern double g_001a4990;                                       // time of these, seconds

// ---- surfaces that are handed to the home app ----
extern jobject g_001a4920;                                      // "steam" surface
// Layout of part 3; part 1 names the two halves g_0018f4b8 and g_0018f4e0.
inline LiveRequest& liveRequest() { return reinterpret_cast<LiveRequest&>(g_0018f4b8); }

// ---- controllers ----
extern int32_t g_0018f4a0;                                      // 1: Quest 3 family, 0: not, -1: not looked up yet
extern uint32_t g_0018f904;                                     // number of the loaded controller model (in g_0018f900 of part 1)
extern int32_t g_001a4450;                                      // video frames sent so far

// ---- capture ----
extern FrameMips g_001a5608[9];                                 // function-local static of fn_00158cc8 (guard g_001a4498)

// ---- typed views of raw members of part 1 ----
inline GameVulkanFunctions& vk() { return reinterpret_cast<GameVulkanFunctions&>(g_0019a3d8.functions); }
inline CaptureGl& captureGl() { return reinterpret_cast<CaptureGl&>(g_001a4998.i148); }
inline const CaptureWindowFields& fields(const CaptureWindow& w) { return reinterpret_cast<const CaptureWindowFields&>(w); }
inline const SceneQuadFields& fields(const SceneQuad& q) { return reinterpret_cast<const SceneQuadFields&>(q); }

// ---- functions of this part that are not declared in part1/globals.h ----
float fn_00150658_dockTilt();
void fn_00151594_toggleMenu(XrTime time);
void fn_00151704_vibrate(float strength, uint32_t hand, int64_t nanoseconds);
void fn_00151824_blendHandPose(float t, HandPoseJoint* out, const HandPoseJoint* a, const HandPoseJoint* b, int first, int last);
Quat fn_00151a54_quatFromAxes(Vec3 right, Vec3 up);
SceneHit fn_00151b88_hitScene(Vec3 pos, Vec3 dir, int onlyId);
const void* fn_00152300_copyLayerChain(const void* next, const WorldScale* scale, LayerStore* store);
bool fn_00156abc_createSurfaceSwapchain(JNIEnv* env, uint32_t w, uint32_t h, XrSwapchain* swapchain, jobject* surface);
void* fn_00156c94_steamSurfaceThread(void*);
bool fn_00156e20_sendSurface(JNIEnv* env, jobject surface, jlong ticket);
void fn_00157284_cropPixels(const PixelCropRefs* r, uint32_t w, uint32_t h, int* x0, int* y0, int* x1, int* y1);
bool fn_0015734c_readVkImage(VkImage image, int format, uint32_t layer, int x0, int y0, int x1, int y1, uint32_t w, uint32_t h, uint8_t mode);
void fn_00157a34_queueCapture(size_t length, const CaptureScene* scene, const void* controllers, bool photo);
CaptureScene fn_00157fa0_cropScene(const CaptureScene* const* windows, const float uv[4]);
int fn_001580dc_leaveGameThread();
bool fn_00158128_initCaptureGl();
void fn_00158334_drawGamePicture(const GlBlitRefs* r, GLuint target, int w, int h);
bool fn_0015880c_initVulkanUpload();
void fn_00158cc8_captureWorker();                                // body of a std::thread
void fn_0015aef0_drawQuad(Vec3 centre, Vec3 halfX, Vec3 halfY, uint8_t* pixels, int w, int h, const CaptureCamera* camera,
                          const float uv[4], const Picture* picture, const float tint[4]);
GLuint fn_0015bcf0_linkProgram(const char* vertex, const char* fragment);
bool fn_0015be14_makeSwapchain(const SwapchainMaker* maker, uint32_t w, uint32_t h, XrSwapchain* swapchain,
                               std::vector<GLuint>* textures, std::vector<VkImage>* images, bool renderTarget);
bool fn_0015c0fc_initWarpGles();
bool fn_0015c3ac_initWarpVulkan();
void fn_0015d48c_uploadVkImage(VkImage image, uint32_t w, uint32_t h, const void* pixels, bool flip);
void* fn_0015d71c_liveSurfaceThread(void* liveThreadArgs);
void fn_0015d81c_addTube(float radiusA, float radiusB, float flat, HandMeshBuilder* b, int jointA, int jointB);
Mat4 fn_0015e550_controllerMatrix(const ControllerInput* c, uint32_t hand);
Mat4 fn_0015e908_aboutPivot(Vec3 pivot, Quat rotation, Vec3 move);
void fn_0015eb2c_circleAroundHead(Vec3 head);
bool fn_0015ed88_passthrough(bool on);

// ---- function of another part ----
void fn_00143314_placeMenu(XrTime time);                        // part 3
