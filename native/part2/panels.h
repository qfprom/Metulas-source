// Menu panels and layout flags shared by the part 2 files.
#pragma once
#include "part2_common.h"

// One menu panel, stride 0x80, array g_001c0830[8]. Default values from the initialiser.
struct Panel {
    GLuint texture;         // +0x00  g_001c0830
    int texW, texH;         // +0x04, +0x08
    int pad0c;
    float unitW, unitH;     // +0x10, +0x14  size of the panel relative to its width (1, 1 by default)
    Vec3 pos;               // +0x18  drawn pose
    Quat rot;               // +0x24
    float shown;            // +0x34  0 hidden .. 1 shown, animated
    float width;            // +0x38  metres
    float curveRadius;      // +0x3c  in panel widths (default 1.5)
    float usedW, usedH;     // +0x40, +0x44  used part of the texture in pixels, <= 0 = all
    float pad48[2];
    Vec3 targetPos;         // +0x50
    Quat targetRot;         // +0x5c
    float targetWidth;      // +0x6c
    double uploadedAt;      // +0x70  ms, last pixel upload (0016c65c)
    bool mipsPending;       // +0x78  mipmaps still to be built
    bool noMips;            // +0x79  filter is plain GL_LINEAR until they are
    uint8_t pad7a[6];
};
extern Panel g_001c0830[8];
// Panel numbers (from the layout function 00147744, part 1): 0 picture in front of the head (start, loading), 1 dock,
// 2 main window, 3 keyboard, 4 left window, 5 right window, 6 strip above the active panel, 7 strip below the dock.

// One drawn ray with its cursor (drawn by 0017eff0).
struct PointerDraw {            // filled by the frame function
    uint8_t active;             // +0x00
    Vec3 start;                 // +0x04
    Vec3 end;                   // +0x10  hit point
    uint8_t hit;                // +0x1c  the ray ends on a panel
    uint8_t pressed;            // +0x1d
    Quat surface;               // +0x20  orientation of the panel at the hit point
    float press;                // +0x30  trigger or pinch, 0 .. 1
    float cursorAlpha;          // +0x34
    uint8_t direct;             // +0x38  direct touch: no ray, the cursor sits below the finger
    float nearness;             // +0x3c  direct touch: 1 = the finger touches
};

extern float g_001c0d08;    // frame()[0x2a]: layout flags as a float, cast to an integer
enum LayoutFlag : unsigned {
    kSwapSticks = 1, kSwapMenuButtons = 2, kDominantHand = 0xc, kV57 = 0x10, kDirectTouch = 0x20,
    kFreeTeleport = 0x40, kFastHands = 0x80, kHandOutline = 0x800, kV17 = 0x2000, kV1 = 0x4000,
    kHome10 = 0x8000, kRift20 = 0x10000, kSteamVr = 0x20000, kV50 = 0x40000,     // none of them: v44
};
extern float g_001c0cc0;    // frame()[0x18]: full_view
extern float g_001c0d28;    // frame()[0x32]: panel texture quality
extern float g_001c0d30;    // frame()[0x34]: distance of the wide curved screen in metres, > 0.5 = on
extern bool  g_001c0490;    // sRGB swapchain
extern uint8_t g_001c10c0;  // SteamVR windows (0016f230) are shown instead of the main window; never set otherwise

// LEFT OUT: window quads of the SteamVR menu (g_001c1114, stride 0xcc, count g_001c10c4). Only 0016f230
// creates them, and only when flag kSteamVr is set.
