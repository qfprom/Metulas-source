// Shared declarations for the translation of fn_0014a984 (one frame on the OpenXR headset).
//
// The binary has ONE function. Here it is divided into several files; the division and the struct FrameLocals
// (local variables that more than one file needs) are ours. The order of the calls is in 0014a984_frame_headset.cpp.
#pragma once
#include <algorithm>
#include <cstdlib>
#include <unistd.h>
#include <sys/system_properties.h>
#include "../part1/part1_common.h"
#include "../part1/part1_startup.h"

// ---------------------------------------------------------------------------------------------------------
// Result of Java frame(dt, yaw): up to 53 floats, copied to g_001c0c60; missing ones are 0.
// The names come from the Java side (J3.java).
enum FrameSlot {
    F_SCENE = 0, F_BACKGROUND = 1 /*0 home, 1 paused picture, 2 passthrough*/, F_PANEL0 = 2, F_DOCK = 3, F_MAIN = 4,
    F_RECENTRE = 5 /*counter*/, F_POINTER = 6, F_KEYBOARD = 7, F_PHOTO = 8 /*counter*/, F_RECORD = 9, F_NIGHT = 10,
    F_PANEL4 = 11, F_PANEL5 = 12, F_ENV = 13, F_ENV_THUMB = 14, F_HAPTICS = 15, F_HANDS = 16, F_CAPTURE_EYE = 17,
    F_CAPTURE_FPS = 18, F_SCALE_CMD = 19 /*19 counter, 20 panel, 21 scale*/, F_INDICATOR = 22, F_CONTROLLER_MODEL = 23,
    F_FULL_VIEW = 24, F_TOAST = 25, F_WEB_VIDEO = 26, F_HEIGHT = 27, F_MIRROR = 28, F_AVATAR = 29, F_AVATAR_TURN = 30,
    F_BLACK = 34, F_PARTY = 35, F_AVATAR_SCALE = 36, F_FACE_BITS = 39 /*16 own body, 32 glass hidden*/,
    F_COLOUR_FILTER = 40, F_REFRESH = 41, F_FLAGS = 42, F_GREY_PASSTHROUGH = 43, F_INTRO = 44, F_BADGE = 46,
    F_WORLD_SCALE = 47, F_FOV = 48, F_RESOLUTION = 49, F_RENDER_FLAGS = 50,
    F_51 = 51 /*g_001c0d2c, Java name "floor mode"; here it selects how hands are drawn*/,
    F_52 = 52 /*g_001c0d30, Java name "hand mode"; here > 0.5 = distance of the wide curved main window in metres*/
};
// UNSURE: the Java names of slots 51 and 52 do not fit their use here. The use is certain, the names are not.
#define FR g_001c0c60

// Integer slots are converted in two ways: fcvtas (round to nearest, half away from zero) and fcvtzs (cut off).
inline int roundI(float v) { return (int)lroundf(v); }
inline uint32_t frameFlags() { return (uint32_t)roundI(FR[F_FLAGS]); }        // ThemeBits of part1_common.h

inline float ease(float rate, float dt) { return 1.0f - expf(-rate * dt); }
inline float clamp01(float v) { return fmaxf(fminf(v, 1.0f), 0.0f); }
inline Vec3 V(const XrVector3f& v) { return {v.x, v.y, v.z}; }
inline Quat Q(const XrQuaternionf& q) { return {q.x, q.y, q.z, q.w}; }
inline float wrapPi(float a) { while (a > 3.1415927f) a -= 6.2831855f; while (a < -3.1415927f) a += 6.2831855f; return a; }
const Vec3 kForward = {0, 0, -1}, kBack = {0, 0, 1};

// ---------------------------------------------------------------------------------------------------------
// Controller (part1_common.h). What the fields mean in this function:
//   aimValid, aimPos, aimRot     aim pose; while a tracked hand is used, the pose of that hand
//   active, pos28, +44           grip pose: valid, position, rotation (aimSpace is at +08, gripSpace at +10)
//   gripValid, gripPos, gripRot  copy of the AIM pose of the controller, made before a tracked hand replaces it.
//                                The name "grip..." in part1_common.h does not fit; kept because the header is shared.
inline Quat&  gripRotation(Controller& c) { return *(Quat*)c.pad44; }
inline float& button(Controller& c, int offset) { return *(float*)((uint8_t*)&c + offset); }
// offsets: +68 button1 (A, X), +6c button2 (B, Y), +70 menu (left only), +74 stick click, +78 trigger, +7c squeeze,
//          +80 touch_button1, +84 touch_button2, +88 touch_stick, +8c touch_trigger, +90 touch_rest

// End of HandModel, from +0x1278 (names as in part2/hand_state.h).
struct HandTail {
    bool realMesh, loaded;
    bool tracked;               // +127a
    bool aimValid;              // +127b
    bool pinching;              // +127c
    bool menuGesture;           // +127d
    bool holdsController;       // +127e
    bool hasDataSource;         // +127f
    Vec4 cuff;                  // +1280
    Vec3 pinchPoint;            // +1290
    float pinch;                // +129c
    Vec3 aimPos;                // +12a0
    Quat aimRot;                // +12ac
    uint8_t pad12bc[4];
};
static_assert(sizeof(HandTail) == 0x48, "HandTail");
inline HandTail& hand(int h) { return *(HandTail*)(g_001c30f8[h].rest + 0x288); }
inline bool freeHand(int h) { return hand(h).tracked && !hand(h).holdsController; }
// Free hand and the setting "hands" is on: then the finger of the tracked hand counts, otherwise the controller.
inline bool usesRealHand(int h) { return freeHand(h) && FR[F_HANDS] > 0.5f; }

struct HandPoseJoint { Vec3 p; Quat q; };                    // 0x1c
extern HandPoseJoint g_001cffd0[2][26];                      // hand on the controller, controller space
extern bool g_001cdf80[2];                                   // g_001cffd0 is valid

// Pointer drawn by 0017eff0 (same as in part2/panels.h)
struct PointerDraw {
    uint8_t active; Vec3 start, end;                         // +00 +04 +10
    uint8_t hit, pressed;                                    // +1c +1d
    Quat surface;                                            // +20
    float press, cursorAlpha;                                // +30 +34
    uint8_t direct; float nearness;                          // +38 +3c
};
static_assert(sizeof(PointerDraw) == 0x40, "PointerDraw");

// ---------------------------------------------------------------------------------------------------------
// Local variables of the function that several files use
struct FrameLocals {
    XrTime   T;                 // predicted display time
    float    dt;
    bool     focused;           // session state FOCUSED (5)
    bool     pointerOn;         // focused and frame[6] > 0.5
    int      background;        // frame[1]; 2 while the head is outside the boundary
    float    scene;             // frame[0]
    float    photoBefore;       // g_001ce200 before this frame
    int      sky;               // v57 sky style (flag bits 8..10), 0 without v57
    int      mirrorRaw;         // frame[28], 0 when the home is not visible
    int      mirror;            // the same, but 0 when the glass is hidden
    Vec3     head; Quat headRot; bool headValid;      // without a valid pose: (0, 1.55, 0), identity

    Controller* pc;             // pointer hand. Chosen before direct touch; direct touch changes g_001c0780 only
    Vec3     rayDir;
    int      hitPanel;          // -1 none
    float    px, py;            // pixels on hitPanel
    int      mirrorHit;         // 0 none, 1 glass, 2 bar
    float    mirrorDist;        // distance of that hit, 1.5 without one
    PointerDraw p;
    bool     touching;          // direct touch owns the pointer in this frame
    bool     pressed;           // pointer is pressed (before the boundary takes the trigger)
    uint32_t answer;            // result of Java pointer()
    float    k12;               // 1 - exp(-12 dt)

    XrView   view[2];
    XrViewStateFlags viewFlags;
    float    lift;              // frame[27]: added to y of every camera
    bool     webVideo;
    float    texMat[16];        // matrix of the web video texture
    bool     passthroughOn;     // background 2 and the layer runs
    float    handAlpha;
    float    env;               // strength of the home environment
    float    farPlane;
    bool     introScene; int introStep;
    float    worldScale;
    bool     gridWanted;        // g_001cef80, read under the lock

    float    fov; int fovMode; bool warp;
    float    wx, wy, kx, ex, ky, ey, base;            // warp constants; base without the 1
    float    side;              // square root of the resolution factor
};

// ---------------------------------------------------------------------------------------------------------
// Globals of this function (others: part1_common.h, part1_startup.h)
extern double   g_001c0c58;     // app time in seconds; set to 0 when a new home environment is loaded
extern uint32_t g_001ce1e0;     // frame counter
extern uint8_t  g_001cdf25;     // the mirror is held by its bar
extern int32_t  g_001bbbe4;     // direct touch: hand, -1 none
extern bool     g_001cdf29;     // direct touch: pressed
extern int32_t  g_001bbc00;     // panel that is being moved, -1 none
extern int32_t  g_001bbc04;     // panel it would change places with, -1 none
extern int32_t  g_001bbc08;     // panel that is or was resized
extern bool     g_001cdf39;     // a window is being resized
extern bool     g_001cdf2b, g_001cdf2c;               // v57 window frame: hovered, held
extern double   g_001ce418;     // until this time the resized panel does not ease
extern HomePose g_001ce5d8, g_001ce5f8;               // start place of the moved panel; place of the other one
extern int32_t  g_001bbbbc, g_001bbbc4;  extern float g_001bbbc0;  extern double g_001ce408;   // see 0014a984_f
extern Vec3     g_001ce208;     // teleport offset of the home environment
extern float    g_001ce288;     // black blink after a teleport, 1 to 0
extern bool     g_001cdf41;     // teleport arc is shown
extern Vec3     g_001bbd50;  extern Quat g_001bbd5c;  // middle of both eyes, head rotation
extern int32_t  g_001cf0b8;     // state of the boundary (guard_state.h)
extern uint8_t  g_001cf178;     // the head is outside the boundary
extern uint8_t  g_001c10c0;     // SteamVR windows are shown: LEFT OUT, never set otherwise
extern std::mutex g_001cef58, g_001cf090;             // still background, boundary
extern bool     g_001cef80;     // still background: the dot grid is wanted (set through JNI)
extern float    g_001cef88[22]; // still background: two eyes x (4 tangents l r u d, rotation, position)
extern uint32_t g_001cef84;     // frames with the dot grid
extern XrView   g_001bbdf8[2];  // last good eye views
extern float    g_001ce420[2];  // per hand 0..1: a hand is near a panel in passthrough
extern float    g_001ce2a8[2];  // x and z shift that keeps the user in place while the world scale changes
extern uint32_t g_001c01d8, g_001c01dc;               // WebXR: last frame sent, frame that the video shows
extern XrView   g_001bc1d8[128][2];                   // WebXR: ring of eye views
extern GLuint   g_001bc1c8, g_001bc1cc;               // WebXR: external texture; 1 x 1 framebuffer
extern GLuint   g_001ce03c;  extern GLint g_001ce040, g_001ce044, g_001ce048, g_001ce04c;     // program: uTexMat uUvBox uTex uLinearize
extern GLuint   g_001ce08c;     // VAO of the quad, 6 vertices
extern float    g_001bbba0, g_001ce0b4;               // curve radius in widths, half opening angle
extern Environment g_001cf508;  // intro scene "entity01"
extern float    g_001ce29c[2], g_001ce2a4;            // intro scene: x, z, yaw
extern float    g_001c0c3c; extern double g_001c0c40; // resolution: factor in use, time of the rebuild (0 none)
extern float    g_001c0820, g_001c0824;               // refresh rate: requested, live
struct MetaAvatar;  extern MetaAvatar g_001cea28;  extern GLuint g_001cea2c;       // avatar; its VAO (0 = not loaded)

// ---------------------------------------------------------------------------------------------------------
// Functions of part 2 and part 3
bool  fn_0016538c(XrSpace, XrTime, Vec3*, Quat*);  bool fn_00165470(XrAction);
void  fn_00168e28(float amplitude, int side, XrDuration ns);
void  fn_001654e8(XrTime, bool aimExt);  void fn_0016595c(float dt);  void fn_00165bb0(float dt);
bool  fn_0016726c(Vec3 o, Vec3 d, const Panel*, float* dist, float* px, float* py, Vec3* hit, float* angle);
void  fn_00166c08(float dt, Vec3 head, Quat headRot, int mode, bool hasAnchor, Vec3 anchorPos, Quat anchorRot);
int   fn_001687ac(Vec3 o, Vec3 d, float* dist, Vec3* hit);
bool  fn_00168ab4(Vec3* centre, Quat* rot, float* outerW, float* outerH, float* halfW, float* halfH);
void  fn_00168e98(Panel*);  void fn_00168f84(int panel, const HomePose*);
Vec3  fn_001689bc(unsigned side, int joint);
void  fn_001660bc(float w, float h, unsigned panel);  bool fn_001662e4(XrTime);
// @0013bf08 nlerp on the short way (also static in part1/00137e30_environment.cpp)
inline Quat fn_0013bf08(Quat a, Quat b, float k) {
    if (a.x * b.x + a.y * b.y + a.z * b.z + a.w * b.w < 0) b = {-b.x, -b.y, -b.z, -b.w};
    const Quat r = {a.x + k * (b.x - a.x), a.y + k * (b.y - a.y), a.z + k * (b.z - a.z), a.w + k * (b.w - a.w)};
    const float l = sqrtf(r.x * r.x + r.y * r.y + r.z * r.z + r.w * r.w);
    return {r.x / l, r.y / l, r.z / l, r.w / l};
}
inline double fn_00144234() { return nowMs(); }                               // @00144234 ms, monotonic

// ---------------------------------------------------------------------------------------------------------
// The pieces of 0014a984, in the order of their use
void a984_rebuildSwapchains();                       // frame_headset
void a984_debugProperties();                         // e
void a984_input(FrameLocals&);                       // e
void a984_javaFrame(FrameLocals&);                   // e
void a984_fadesAndLayout(FrameLocals&);              // f
void a984_environmentAndPassthrough(FrameLocals&);   // f
void a984_ray(FrameLocals&);                         // h
void a984_directTouch(FrameLocals&);                 // a
void a984_frameHover(FrameLocals&);                  // c
void a984_mirrorEvents(FrameLocals&);                // b
void a984_resizeWindow(FrameLocals&);                // c
void a984_moveWindow(FrameLocals&);                  // c
void a984_boundaryAndPointer(FrameLocals&, bool moving, bool resizing);     // h
void a984_startResizeOrMove(FrameLocals&);           // c
void a984_teleport(FrameLocals&);                    // h
void a984_views(FrameLocals&);                       // g
void a984_webXr(FrameLocals&);                       // d
void a984_sceneState(FrameLocals&);                  // g
void a984_renderSettings(FrameLocals&);              // g
