// Structures used by part 2 of libmetulas_menu.so (00131f08 .. 001396a4). Offsets were read from the code.
// Names follow the author's main library (decomp/native/part2), which has the same panels and hand poses, and
// ../part1/types.h, which has the structures that part 1 creates. Do not include both: some are defined in each, with
// the same layout.
#pragma once
#include <cmath>
#include <cstddef>
#include <cstdint>

#define XR_NO_PROTOTYPES
#include <openxr/openxr.h>

struct Vec2 { float x, y; };
struct Vec3 { float x, y, z; };
struct Quat { float x = 0, y = 0, z = 0, w = 1; };
struct Mat4 { float m[16]; };                   // column by column

// One controller, stride 0x7c, g_0019a610[2] (0 left, 1 right). Buttons and touches are 0.0 or 1.0.
struct ControllerInput {
    uint8_t aimValid;       // +0x00  position valid and tracked
    uint8_t gripValid;      // +0x01
    uint8_t isBareHand;     // +0x02  filled from g_0019a878 and not from a controller
    uint8_t pad03;
    Vec3 aimPos;            // +0x04
    Vec3 gripPos;           // +0x10
    Quat aimRot;            // +0x1c
    Quat gripRot;           // +0x2c
    float trigger;          // +0x3c
    float squeeze;          // +0x40
    float stickX;           // +0x44
    float stickY;           // +0x48
    float pad4c;            // +0x4c  never written in this part
    float button1;          // +0x50  A or X
    float button2;          // +0x54  B or Y
    float menu;             // +0x58  only the left one is filled
    float stickClick;       // +0x5c
    float trigger2;         // +0x60  copy of trigger
    float squeeze2;         // +0x64  copy of squeeze
    float touch1;           // +0x68
    float touch2;           // +0x6c
    float touchStick;       // +0x70
    float touchTrigger;     // +0x74
    float touchRest;        // +0x78
};
static_assert(sizeof(ControllerInput) == 0x7c, "stride in 00131f08");

// One tracked bare hand, stride 0xa0, g_0019a878[2], guarded by g_0019a850. Filled by 0012e6d8 (part 1).
struct BareHand {
    uint8_t tracked;        // +0x00
    uint8_t pad01[7];
    int64_t lastSeenMs;     // +0x08
    Vec3 gripPos;           // +0x10  the palm
    Vec3 aimPos;            // +0x1c
    Vec3 rawPos;            // +0x28  palm of the last frame
    Vec3 velocity;          // +0x34
    uint8_t hasVelocity;    // +0x40
    uint8_t pad41[3];
    Quat rawRot;            // +0x44
    Quat gripRot;           // +0x54
    Quat aimRot;            // +0x64
    float trigger;          // +0x74
    float pinch;            // +0x78  not used in this part
    float squeeze;          // +0x7c
    uint8_t button1;        // +0x80  thumb touches the middle finger
    uint8_t button2;        // +0x81  thumb touches the ring finger
    uint8_t stickClick;     // +0x82  thumb touches the little finger
    uint8_t thumbRest;      // +0x83
    Vec3 stickOrigin;       // +0x84  not used in this part
    uint8_t stickActive;    // +0x90
    uint8_t pad91[3];
    float stickX;           // +0x94
    float stickY;           // +0x98
    float pad9c;
};
static_assert(sizeof(BareHand) == 0xa0 && offsetof(BareHand, stickX) == 0x94, "stride in 00138340");

// The 31 actions of the layer itself, g_0019a4f8. Array index: 0 left, 1 right. Created in part 1.
struct ShimActions {
    XrAction menu;          // +0x00  g_0019a4f8
    XrAction aimPose[2];    // +0x08
    XrAction gripPose[2];   // +0x18
    XrAction trigger[2];    // +0x28  g_0019a520
    XrAction squeeze[2];    // +0x38
    XrAction stickX[2];     // +0x48
    XrAction stickY[2];     // +0x58
    XrAction stickClick[2]; // +0x68  g_0019a560
    XrAction button1[2];    // +0x78
    XrAction button2[2];    // +0x88
    struct Touch { XrAction button1, button2, stick, trigger, rest; } touch[2];   // +0x98  g_0019a590, stride 0x28
    XrAction haptic[2];     // +0xe8  g_0019a5e0
};
static_assert(sizeof(ShimActions) == 31 * 8, "31 handles are compared in 00137e0c");

// One menu panel, stride 0x128, g_0019aae8[7]. Numbers: 1 dock, 2 main window, 3 keyboard, 4 left window,
// 5 right window, 6 strip above the active panel; 0 is not used in this part.
struct Panel {
    int texW, texH;         // +0x00
    float widthM, heightM;  // +0x08  metres at scale 1
    float usedW, usedH;     // +0x10  used part of the texture in pixels, <= 0 = all
    Vec3 pos;               // +0x18  drawn pose
    Vec3 targetPos;         // +0x24
    Quat rot;               // +0x30
    Quat targetRot;         // +0x40
    float scale;            // +0x50
    float targetScale;      // +0x54
    float shown;            // +0x58  0 hidden .. 1 shown, animated
    float targetShown;      // +0x5c
    uint8_t pad60[0x50];
    uint8_t ready;          // +0xb0  a picture arrived
    uint8_t padb1[0x77];
};
static_assert(sizeof(Panel) == 0x128 && offsetof(Panel, ready) == 0xb0, "stride in 00131f08");

struct PanelPose { Vec3 pos; Quat rot; float scale; };                          // 0x20
struct PanelCustomPose { uint8_t active; uint8_t pad[3]; PanelPose local; };    // 0x24, relative to the layout anchor
struct PanelHitRects { float r[4][4]; };                                        // 0x40, x0 y0 x1 y1 in pixels
static_assert(sizeof(PanelPose) == 0x20 && sizeof(PanelCustomPose) == 0x24, "strides in 00131f08");

// Panel that is being moved with the trigger, g_0019b69c.
struct PanelGrab {
    int panel;              // +0x00  -1 = none
    int snapPanel;          // +0x04  panel whose place is taken when the trigger is let go, -1 = none
    int pointPanel;         // +0x08  panel that `point` belongs to
    float distance;         // +0x0c  along the ray
    float scalePerMetre;    // +0x10  scale divided by the distance to the head, keeps the apparent size
    Vec3 point;             // +0x14  smoothed end of the ray
    Vec3 localPoint;        // +0x20  the grabbed point in the panel, divided by its scale
    PanelPose origin;       // +0x2c  pose of the panel when the grab began
    PanelPose snapPose;     // +0x4c  place of snapPanel
};
static_assert(sizeof(PanelGrab) == 0x6c, "0019b69c .. 0019b708");

// Drawn ray and cursor, g_0019b710.
struct Pointer {
    uint8_t visible;        // +0x00
    uint8_t hit;            // +0x01
    uint8_t pressed;        // +0x02
    uint8_t pad03;
    float trigger;          // +0x04
    Vec3 start;             // +0x08
    Vec3 end;               // +0x14
    Vec3 cursor;            // +0x20  smoothed end
    uint8_t cursorValid;    // +0x2c
    uint8_t pad2d[3];
    float cursorAlpha;      // +0x30
    int cursorPanel;        // +0x34
};
static_assert(sizeof(Pointer) == 0x38, "0019b710 .. 0019b748");

// One window of the SteamVR style menu (mode 6), stride 0xcc.
struct SceneQuad {
    int id;                 // +0x00
    int anchor;             // +0x04  0 world, 1 head, 2 left hand, 3 right hand
    int surface;            // +0x08  0 atlas, else panel number + 1
    uint8_t interactive;    // +0x0c  flag bit 0, tested by the ray 00151b88
    uint8_t flag1;          // +0x0d  flag bit 1, not used as place for the right window
    uint8_t movable;        // +0x0e  flag bit 10, follows g_0018f670
    uint8_t aimAnchor;      // +0x0f  flag bit 11, hand anchors use the aim pose
    float f10;              // +0x10  at least 0.3 for the right window (UNSURE: opacity)
    float f14, f18, f1c;    // +0x14
    float radius;           // +0x20  curve radius, <= 0 = flat
    float tilt;             // +0x24  rotation about the x axis, radians
    float x0, x1;           // +0x28
    float y0, y1;           // +0x30
    float u0, v0, u1, v1;   // +0x38
    float f48;              // +0x48
    Mat4 local;             // +0x4c
    Mat4 world;             // +0x8c
};
static_assert(sizeof(SceneQuad) == 0xcc && offsetof(SceneQuad, world) == 0x8c, "stride in 00131f08");

// Windows of one frame, g_0019b7a8. A copy for the render side is in g_0019d804.
struct SceneState {
    uint8_t valid;          // +0x00
    uint8_t pad01[3];
    int count;              // +0x04
    uint8_t pad08[0x40];    // +0x08  not used in this part
    Vec2 atlasSize;         // +0x48  pixels
    float laser;            // +0x50  0 .. 1, a window was under the ray during the last 0.6 s (UNSURE: what it fades)
    SceneQuad quads[40];    // +0x54
};
static_assert(sizeof(SceneState) == 0x2034, "memcpy size in 00131f08");

// Result of the ray against the windows (00151b88).
struct SceneHit {
    int quad;               // +0x00  index, -1 = nothing
    float distance;         // +0x04
    float u, v;             // +0x08
    Vec3 pos;               // +0x10
    Quat rot;               // +0x1c
};
static_assert(sizeof(SceneHit) == 0x2c, "initialised in 00151b88");

// Hand pose for the SteamVR style menu, stride 0x28, g_001a4930[2]. Filled by 00150d2c from the aim pose.
struct ScenePointer {
    Vec3 pos;               // +0x00
    Quat rot;               // +0x0c
    uint8_t valid;          // +0x1c
    uint8_t pad1d[3];
    float trigger;          // +0x20
    float stickY;           // +0x24
};
static_assert(sizeof(ScenePointer) == 0x28, "stride in 00131f08");

// Movement of the "movable" windows, g_0018f670, guarded by g_0018f648. The request part is filled by part 5.
struct SceneGrab {
    uint8_t requested;      // +0x00
    uint8_t active;         // +0x01
    uint8_t held;           // +0x02
    uint8_t b03;            // +0x03  cleared with a new request
    uint8_t faceHead;       // +0x04
    uint8_t pad05[3];
    int id;                 // +0x08
    int hand;               // +0x0c
    int frames;             // +0x10
    // request, all floats
    float reqId;            // +0x14
    float reqHand;          // +0x18  >= 2.5 = right
    Vec3 reqPos;            // +0x1c
    float reqRotW;          // +0x28  order w x y z
    Vec3 reqRotXyz;         // +0x2c
    float reqMinDistance;   // +0x38
    float reqMaxDistance;   // +0x3c
    float reqFaceHead;      // +0x40
    float reqFollow;        // +0x44
    float reqStickSpeed;    // +0x48
    // running state
    float minDistance;      // +0x4c
    float maxDistance;      // +0x50  <= 0 = no limit
    float follow;           // +0x54  >= 1 = at once
    float stickSpeed;       // +0x58
    Vec3 originPos;         // +0x5c
    Vec3 pos;               // +0x68
    Vec3 handOffset;        // +0x74  in the space of the hand
    Quat originRot;         // +0x80
    Quat rot;               // +0x90
    Quat handRot;           // +0xa0
    double lastTime;        // +0xb0  seconds
};
static_assert(sizeof(SceneGrab) == 0xb8 && offsetof(SceneGrab, lastTime) == 0xb0, "0018f670 .. 0018f728");

struct HandPoseJoint { Vec3 p; Quat q; };                   // 0x1c
typedef HandPoseJoint HandPose[26];                         // 0x2d8
struct HandPoseLibrary {                                    // stride 0x4440
    HandPose pose[24];
};
static_assert(sizeof(HandPoseLibrary) == 0x4440, "24 poses of 26 joints");

// What an action of the game stands for, value of g_0019aa48.
struct GameAction {
    uint8_t role;           // +0x00  see ActionRole
    int hand;               // +0x04  0, 1, 2 = both; never < 0 when written by xrCreateAction
    XrPath source[2];       // +0x08  binding of the left and right hand (written in part 1)
};
enum ActionRole : uint8_t {
    kRoleNone = 0, kRoleGripPose = 1, kRoleAimPose = 2, kRoleTriggerValue = 3, kRoleTriggerClick = 4,
    kRoleSqueezeValue = 5, kRoleSqueezeClick = 6, kRoleButton1 = 7, kRoleButton2 = 8, kRoleStick = 9,
    kRoleStickX = 10, kRoleStickY = 11, kRoleStickClick = 12, kRoleMenu = 13, kRoleTriggerTouch = 14, kRoleTouch = 15,
};

// Action space of the game, value of g_0019aa70.
struct GameSpace {
    XrAction action;        // +0x00
    int hand;               // +0x08  0, 1 or -1
    bool detached;          // +0x0c  "/user/detached_controller_meta/..."
    XrPosef pose;           // +0x10
};
static_assert(sizeof(GameSpace) == 0x30, "value of g_0019aa70");

// Messages to the app (00130308), sent without padding.
#pragma pack(push, 1)
struct PointerMessage {     // type 3, 0x15 bytes
    int panel;              // +0x00  0x40 = atlas of the scene windows, -1 = none
    float x, y;             // +0x04  pixels
    uint8_t pressed;        // +0x0c
    float stickY;           // +0x0d
    float dt;               // +0x11
};
struct PadMessage {         // type 0x12, 0x12 bytes
    float leftX, leftY, rightX, rightY;
    uint8_t buttons;        // +0x10  bit 0 A, bit 1 X
    uint8_t hand;           // +0x11
};
#pragma pack(pop)
static_assert(sizeof(PointerMessage) == 0x15 && sizeof(PadMessage) == 0x12, "sizes passed to 00130308");
