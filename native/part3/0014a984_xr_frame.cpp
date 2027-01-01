// FUN_0014a984  one frame on the headset: input, Java frame(), panels, pointer, teleport, drawing, layers.
//
// WHY THIS FILE IS IN PART 3: this is the one function that failed in the library-wide Ghidra run
// ("// FAILED" in v40shell.c). A second run with a longer limit gave pseudocode (about 8300 lines), and that
// pseudocode together with the machine code is the source of this file. The address belongs to part 1.
//
// STATE: CONDENSED TRANSLATION, not a line-by-line one.
//   - The order of the steps, the conditions and the constants are those of the machine code.
//   - Vector and quaternion arithmetic is written with helpers (rot, mul, dist ...). Repeated blocks are collapsed.
//   - Ghidra loses float arguments. They were read from the machine code at the call sites where needed.
//   - "..." in an argument list or a comment "condensed" marks a place where detail was left out.
//   - It has not been compiled and it has not been run.
// No code for the asset pack, for keys or against tampering was seen in this function.
//
// Called by the main loop 00140540 when g_001c0d58 (OpenXR) is set and the session runs (g_001c0454).
// The phone renderer has its own frame function, FUN_00156c3c.

#include "../part1/part1_common.h"
#include "../part1/part1_startup.h"

// ---------------------------------------------------------------------------------------------------------
// Result of Java frame(dt, yaw): up to 53 floats, copied to g_001c0c60; missing ones are 0.
// The names come from the Java side (J3.java).
extern float g_001c0c60[53];
enum FrameSlot {
    F_SCENE = 0, F_BACKGROUND = 1 /*0 home, 1 paused picture, 2 passthrough*/, F_PANEL0 = 2, F_DOCK = 3, F_MAIN = 4,
    F_RECENTRE = 5 /*counter*/, F_POINTER = 6, F_KEYBOARD = 7, F_PHOTO = 8 /*counter*/, F_RECORD = 9, F_NIGHT = 10,
    F_PANEL4 = 11, F_PANEL5 = 12, F_ENV = 13, F_ENV_THUMB = 14, F_HAPTICS = 15, F_HANDS = 16, F_CAPTURE_EYE = 17,
    F_CAPTURE_FPS = 18, F_SCALE_CMD = 19 /*19 counter, 20 panel, 21 scale*/, F_INDICATOR = 22, F_CONTROLLER_MODEL = 23,
    F_FULL_VIEW = 24, F_TOAST = 25, F_WEB_VIDEO = 26, F_HEIGHT = 27, F_MIRROR = 28, F_AVATAR = 29, F_AVATAR_TURN = 30,
    F_BLACK = 34, F_PARTY = 35, F_AVATAR_SCALE = 36, F_FACE_BITS = 39 /*16 home mirror, 32 glass hidden*/,
    F_COLOUR_FILTER = 40, F_REFRESH = 41, F_FLAGS = 42, F_GREY_PASSTHROUGH = 43, F_INTRO = 44, F_BADGE = 46,
    F_WORLD_SCALE = 47, F_FOV = 48, F_RESOLUTION = 49, F_RENDER_FLAGS = 50,
    F_51 = 51 /*g_001c0d2c, Java name "floor mode"; here it selects how hands are drawn*/,
    F_52 = 52 /*g_001c0d30, Java name "hand mode"; here > 0.5 makes panel 2 a wide curved screen*/
};
// UNSURE: the Java names of slots 51 and 52 do not fit their use here. Either the Java names are wrong
// or the array is filled one place further. The use below is certain, the names are not.

// Bits of (int)g_001c0d08 = frame[42]:
//   1 swap the sticks of both hands        2 swap menu and back          0xc dominant hand (1 right, 2 left, 0 automatic)
//   0x10 v57                               0x20 direct touch             0x40 teleport
//   0x700 sky style of v57 (bits 8..10)    0x800 hands in passthrough are drawn with an outline
//   0x1000 passed to 00166564              0x10000 Rift, 0x20000 SteamVR
//   0x80000 sticks and buttons go to Java (padSticks)                    0x100000 no pointer, hands are free

// More globals of this function (the others are in part1_common.h and part1_startup.h)
extern uint64_t g_001c0c50;     // predicted time of the last frame (ns), 0 = first frame
extern double   g_001c0c58;     // app time in seconds
extern uint32_t g_001ce1e0;     // frame counter
extern bool     g_001c0c30;     // panel 0 has been placed
extern uint8_t  g_001cdf25;     // the mirror is held by its bar: set by a grab (trigger > 0.6 on the bar), cleared on release
extern float    g_001ce220;     // visibility of the pointer 0..1
extern float    g_001ce224;     // smoothed trigger 0..1
extern int32_t  g_001bbbd8;     // what the cursor was on last: panel, -4 mirror, -3 held mirror, 1000+ SteamVR window, -2 nothing
extern Vec3     g_001bbc90;     // smoothed cursor position
extern Quat     g_001bbcdc;     // smoothed cursor orientation
extern int32_t  g_001bbbe0;     // panel of the press anchor, -1 none
extern float    g_001ce228, g_001ce22c;       // press anchor in pixels
extern int32_t  g_001bbbe4, g_001bbbe8, g_001bbbf0;   // direct touch: hand, hovered panel, pressed panel (-1 none)
extern bool     g_001cdf29;     // direct touch: pressed
extern int32_t  g_001bbc00;     // panel that is being moved, -1 none
extern int32_t  g_001bbc04;     // panel it would change places with, -1 none
extern float    g_001bbc10;     // distance of the grab point from the hand
extern float    g_001bbc14;     // panel scale per metre of distance
extern float    g_001bbc18;     // panel scale at the start of the move
extern int32_t  g_001bbc1c;     // hand that moves by pinch, -2 = controller ray
extern Vec3     g_001ce4f0;     // smoothed grab point
extern Vec3     g_001ce27c;     // grab point in panel space, divided by the scale
extern bool     g_001cdf2b, g_001cdf2c;       // v57 grip bar: hovered, held
extern bool     g_001cdf39;     // a window is being resized
extern int32_t  g_001bbc08, g_001bbc0c;       // resized panel, side (+1 right, -1 left)
extern int32_t  g_001ce268, g_001ce26c;       // last size sent to Java
extern Vec3     g_001ce270;     // fixed corner during the resize
extern double   g_001ce418;     // until this time the resized panel does not ease
extern Vec3     g_001ce208;     // teleport offset of the home environment
extern float    g_001ce288;     // black blink after a teleport, 1 to 0
extern bool     g_001cdf41, g_001cdf44, g_001cdf48;   // arc shown, target valid, arc long enough to draw
extern Vec3     g_001ce4fc;     // teleport target (without the offset)
extern float    g_001ce28c;     // floor height at the target
extern Vec3     g_001bbcc0;     // floor normal at the target
extern Vec3     g_001cf200[28]; // arc points for 001784e4
extern float    g_001ce824[28]; // arc length at each point
extern XrView   g_001bbdf8[2];  // last good eye views
extern bool     g_001cdf49;     // g_001bbdf8 is filled
extern float    g_001bbc24;     // smoothed world scale
extern float    g_001ce2a8[2];  // x and z shift that keeps the user in place while the scale changes
extern float    g_001ce420[2];  // per hand 0..1: a hand is near a panel in passthrough
extern float    g_001ce294;     // eased value, goes to 0 or 1 with frame[45] > 0.5
extern double   g_001ce428;     // time of the last half-rate frame (ms)
extern uint32_t g_001c01d8, g_001c01dc;       // WebXR: last frame sent, frame that the video shows
extern XrView   g_001bc1d8[128][2];           // WebXR: ring of eye views
extern bool     g_001cef80;     // still background: the dot grid is wanted (set through JNI, see part 1)
extern std::mutex g_001cef58, g_001cf090;     // still background, boundary state

// What the pointer looks like in this frame; struct PointerDraw is in part2/0017eff0_pointer_and_overlays.cpp.

static inline float ease(float rate, float dt) { return 1.0f - expf(-rate * dt); }

// @0014a984
void fn_0014a984_frameHeadset() {
    eglMakeCurrent(g_001c03e8, g_001c0400, g_001c0400, g_001c03f8);

    // =====================================================================================================
    // 1. Build the eye swapchains again (after a wake, or after a change of the resolution in step 13)
    if (g_001c0c32 && g_001c0448) {
        // g_001bbde4[] = 0, so that the warp targets (001753b4) are rebuilt too
        for (int e = 0; e < 2; e++) {
            EyeTarget& t = g_001c04a0[e];
            // delete the framebuffers, the depth buffer and the old swapchain
            XrSwapchainCreateInfo ci = {XR_TYPE_SWAPCHAIN_CREATE_INFO};
            ci.usageFlags = 0x21;            // color attachment | sampled
            ci.format = g_001c0488;
            ci.sampleCount = ci.faceCount = ci.arraySize = ci.mipCount = 1;
            // xrCreateSwapchain; on failure log "recreateEyeSwapchains eye %d failed: %d"
            // xrEnumerateSwapchainImages (XrSwapchainImageOpenGLESKHR, 0x18 bytes each)
            // depth: GL_DEPTH_COMPONENT24; with g_001c0418 and g_001c042c > 1 multisampled. If that fails:
            //   log "%dx MSAA depth failed for %ux%u; falling back to 1x depth" and plain glRenderbufferStorage
        }
        g_001c0c32 = false;                  // log "Eye swapchains recreated cleanly after wake"
    }

    // =====================================================================================================
    // 2. Frame timing
    XrFrameState fs = {XR_TYPE_FRAME_STATE};
    XrResult r = xrWaitFrame(g_001c0448, nullptr, &fs);
    if (r >= 0) r = xrBeginFrame(g_001c0448, nullptr);
    if (r == XR_ERROR_INSTANCE_LOST || r == XR_ERROR_SESSION_LOST) {    // -13, -17
        g_001c0454 = false;
        // ANativeActivity_finish(activity)
        return;
    }
    if (r == XR_ERROR_SESSION_NOT_RUNNING) { g_001c0454 = false; return; }   // -16
    if (r < 0) return;
    const XrTime T = fs.predictedDisplayTime;

    float dt = g_001c0c50 ? (float)((double)(T - (int64_t)g_001c0c50) * 1e-9) : 0.011f;
    if (!(dt <= 0.1f) || dt < 0.0f) dt = 0.011f;       // too long, negative or NaN: one normal frame, not a clamp
    g_001c0c50 = T;
    g_001c0c58 += dt;

    // Every 36th frame: two debug properties
    if (g_001ce1e0++ % 36 == 0) {
        // "debug.metulas.open": a new text (not the first one that is seen) goes to Java, method g_001bc0c0 (String)V.
        //   UNSURE: the Java name of that method was not resolved.
        // "debug.v40.ctrl": "%f %f %f %f %f %f" = Euler angles in degrees and a position; replaces the general
        //   wrist offset of the controllers (g_001ce1e4.., g_001bbbb4, g_001ce1f0.., g_001bbbb8).
    }

    const bool focused = g_001c0450 == XR_SESSION_STATE_FOCUSED;             // 5
    const unsigned flags = (unsigned)g_001c0d08;       // the flags of the PREVIOUS frame are used for the input
    bool sticksToJava = false;

    // =====================================================================================================
    // 3. Input
    if (focused) {
        // xrSyncActions(g_001c0580)
        for (int h = 0; h < 2; h++) {
            Controller& c = g_001c0610[h];
            // aim space  -> aimValid, aimPos, aimRot   (valid = orientation and position both valid)
            // grip space -> gripValid, gripPos, gripRot, in the stage space g_001c0458
            // floats: trigger 598, squeeze 5a0, thumby 5a8, thumbx 5b0
            // booleans, stored as 1.0 or 0.0: button1 5d0 (+68), button2 5d8 (+6c), stick click 5e0 (+74),
            //   touch_button1 5e8 (+80), touch_button2 5f0 (+84), touch_stick 5f8 (+88), touch_trigger 600 (+8c),
            //   touch_rest 608 (+90); +78 = trigger, +7c = squeeze. These feed the controller model.
            // Trigger goes above 0.6 with a valid aim: this hand gets the pointer (g_001c0780 = h).
        }

        // Battery, every 2 s, only when g_001c0472 is set and only for the pointer hand:
        //   xrGetCurrentInteractionProfile with a chained battery structure, level * 100, -1 = unknown;
        //   the profile path tells the controller type: contains "/touch_" -> g_001cdf08 = contains "_pro".
        //   A change calls Java onControllerBattery(hand, percent). g_001c0474 and g_001c0478 keep the last values.
        // UNSURE: part 1 found g_001c0472 always cleared; then this block never runs.

        if (flags & 1) { /* swap stickX and stickY of both hands */ }

        bool menu = fn_00165470(g_001c05b8);            // action changed to pressed
        bool back = fn_00165470(g_001c05c0);
        if (g_001c0c60[F_WEB_VIDEO] < 0.5f) {
            // rising edges of the left controller: X -> padButton(3), Y -> padButton(4).
            // Y clears "back"; it is skipped when "back" was pressed in the same frame.
            // (previous states: g_001cdf0c, g_001cdf10)
        }
        // flag 0x80000 and no web video: as long as a stick is beyond 0.1 or A or X is pressed:
        //   padSticks(leftX, leftY, rightX, rightY, A | X << 1, pointerHand); one call with zeros when it ends (g_001cdf14)
        sticksToJava = g_001cdf14;
        if (flags & 2) std::swap(menu, back);

        if (g_001c0c60[F_WEB_VIDEO] < 0.5f) {
            fn_001654e8(T, g_001c046c);                 // hand joints and aim
            fn_0016595c(dt);                            // hand model
            bool gesture = false;
            for (int h = 0; h < 2; h++) {
                // tracked and not "hand that holds a controller", and frame[16] >= 0.5:
                //   aim = hand aim; trigger = pinching ? 1 : 0; stickY = 0;
                //   a new pinch with a valid aim gives this hand the pointer; gesture |= menu gesture flag
            }
            // A new gesture (g_001cdf18) counts as menu, or as back when flag 2 is set.
        }
        // Dominant hand: 1 right, 2 left, when its aim is valid. Otherwise: the pointer hand lost its aim and the
        // other hand has one: change the hand.
        if (menu) { /* Java menuButton() */ }
        if (back) { /* Java backButton() */ }
    } else {
        // aim, grip, trigger and "tracked" of both hands are cleared
    }
    fn_00165bb0(dt);                                    // controller model: smoothed buttons

    // =====================================================================================================
    // 4. Head, Java frame()
    Vec3 head; Quat headRot; bool headValid = fn_0016538c(g_001c0460, T, &head, &headRot);
    const float yaw = atan2f(-rot(headRot, {0, 0, -1}).x, -rot(headRot, {0, 0, -1}).z);
    // Every 3rd frame, when the method exists: onSpatial(9 floats) for the positional sound.
    // All three vectors are turned by the INVERSE of headRot: a = R^-1 * (fixed point - head), three times,
    // with the points at g_001c4818 + 0x118, + 0x218 and + 0x298 of the block in x26.
    // UNSURE: these look like positions of three panels (1, 3 and 4 or 2, 4, 5) in head space. The Java side decides.
    // frame(dt, yaw) -> g_001c0c60[]
    // solidRects()   -> 8 * 4 rectangles in g_001c01e0 and the sizes of the 8 panels; 001660bc(w, h, i) sets each size.

    // Height of the bar under windows 2, 4 and 5: 64 pixels, or, when more than 76 pixels are free below the body,
    // 160 (v57: 96). A change, or a change of the extra rectangle r[2], runs the layout 00160274(0).
    const float scene = g_001c0c60[F_SCENE];
    const int background = g_001cf178 ? 2 : (int)g_001c0c60[F_BACKGROUND];   // outside the boundary: passthrough
    const bool passthroughOn = background == 2 && g_001c0798;

    // =====================================================================================================
    // 5. Fading of the panels, toast, panel 0
    //   alpha += (target - alpha) * ease(rate); differences below 0.003 are set at once.
    static const struct { int panel, slot; float rate; } kFade[] = {
        {1, F_DOCK, 22}, {2, F_MAIN, 20}, {3, F_KEYBOARD, 24}, {4, F_PANEL4, 20}, {5, F_PANEL5, 20}, {6, F_TOAST, 22}, {7, F_BADGE, 22}};
    for (auto& f : kFade) {
        float& a = g_001c0830[f.panel].alpha;
        const float d = g_001c0c60[f.slot] - a;
        a = fabsf(d) < 0.003f ? g_001c0c60[f.slot] : a + d * ease(f.rate, dt);
    }
    g_001c0830[0].alpha = g_001c0c60[F_PANEL0];
    // Toast (6): above the first visible window (alpha > 0.05) of 2, 4, 5, otherwise above the dock. Same rotation and
    //   scale as its parent. Local offset * scale: x 0, y = half of both heights + 0.085 (dock 0.17), z 0.03.
    //   LEFT OUT: SteamVR (0x20000): y 0.095 and, over panel 2, x 0.114.
    // After two windows changed places, g_001bbbbc and g_001bbbc4 keep the alpha g_001bbbc0 until g_001ce408.
    // Panel 0: placed on the head (plus frame[27] in height), scale 1, when it is visible (> 0.001) or was never placed.

    // =====================================================================================================
    // 6. Theme change, recentre, new windows
    const unsigned theme = (flags >> 12 & 0x3e) | (flags >> 4 & 1);
    if (g_001bbbcc >= 0 && theme != g_001bbbcc && g_001cdf03) fn_00147744(g_001ce158, g_001bbccc, g_001bbba4, false);
    g_001bbbcc = theme;
    bool clearPoses = false;
    // A change of frame[24] (full view) lays out again in the same way and forgets where windows 2 and 4 were moved to.
    if (g_001c0c60[F_RECENTRE] != g_001ce1fc || !g_001cdf03) {
        clearPoses = true;                             // g_001cee38[2], [4]
        g_001ce208 = {0, 0, 0};                        // back to the start of the home environment
        g_001c0c31 = !fn_001662e4(T);                  // recentre in front of the head; try again next frame when it fails
        // 001662e4: head yaw, pitch limited to -0.52 .. 0.42 and lowered by 0.08, scale 0.58, no easing
    }
    // A window, the keyboard or the full view opens while none was open, and the head is more than 0.75 m from the
    // place of the last layout or looks away (dot product of the level directions < 0.45): recentre as well.
    // A newly opened window 2, 4 or 5 forgets its moved pose, is laid out, and when its alpha is < 0.05 starts at its
    // home pose with scale * 1.05 (window 2 with about 1920 x 1080 pixels: * 1.0; with an extra rectangle: g_001bbba8).
    // frame[28] == 2 and frame[52] also change the layout; frame[19..21] sets the scale of one panel.

    // =====================================================================================================
    // 7. Environment, refresh rate, passthrough, recorder
    //   frame[13] differs from g_001bbb94: g_001bbbb0 falls with 4 / s, then 0013c774 (free), 00148cc0 (name),
    //     00137e30 (load); failure: "desert", log "environment %d failed to load; falling back to default".
    //     Afterwards g_001bbbb0 rises in 0.35 s.
    //   frame[14] >= 0: 14 frames later 0016668c(index) makes the picture for the menu; at most two tries each.
    const int sky = (flags & 0x10) ? (flags >> 8 & 7) : 0;       // 7: 00166564(flags >> 12 & 1)
    //   frame[41] > 30 and changed by more than 1, at most every 500 ms: nearest rate of g_001c0808,
    //     xrRequestDisplayRefreshRateFB, performance level 75 (boost) from 100 Hz on, otherwise 50 (CPU and GPU),
    //     Java onRefreshRate(hz). Logs: "switched display refresh rate to %.0f Hz (live=%.0f Hz, requested=%.0f Hz)",
    //     "xrRequestDisplayRefreshRateFB(%.0f) returned %d, will retry".
    //   background 2: xrPassthroughStartFB and xrPassthroughLayerResumeFB, otherwise LayerPause and Pause.
    //     Log: "setPassthrough(true) deferred: r1=%d r2=%d". 001616d4(frame[43] > 0.5) sets the grey style.
    //   0015d590(frame[9] > 0.5) starts and stops the recorder.

    // =====================================================================================================
    // 8. Mirror
    const bool noVideo = g_001c0c60[F_WEB_VIDEO] < 0.5f;
    const int mirrorRaw = (noVideo && scene > 0.5f && background == 0) ? (int)g_001c0c60[F_MIRROR] : 0;
    int mirror = mirrorRaw;
    if (mirror == 1 && ((int)g_001c0c60[F_FACE_BITS] & 32)) mirror = 0;      // glass hidden
    fn_00166c08(dt, head, mirror, g_001cdf03, g_001ce158, g_001bbccc);      // places the glass

    // =====================================================================================================
    // 9. Ray from the pointer hand
    Controller& pc = g_001c0610[g_001c0780];
    const bool pointerOn = g_001c0c60[F_POINTER] > 0.5f;
    const Vec3 dir = rot(pc.aimRot, {0, 0, -1});
    int hitPanel = -1, mirrorHit = 0;                   // mirrorHit: 1 glass, 2 bar below it
    float px = 0, py = 0, nearest = 1e9f, surfaceAngle = 0; Vec3 hitPos{}; 
    PointerDraw p = {};
    g_001bbbe4 = -1;                                    // direct touch is found again below
    if (mirror == 0) g_001cdf25 = 0;
    if (focused && (pointerOn || mirror > 0) && pc.aimValid) {
        if (pointerOn && !g_001cdf25) {
            static const int kOrder[6] = {7, 2, 1, 3, 4, 5};                 // table 00122648
            for (int i : kOrder) {
                if (g_001c0830[i].alpha <= 0.25f) continue;
                float d, x, y, a; Vec3 w;
                if (!fn_0016726c(pc.aimPos, dir, &g_001c0830[i], &d, &x, &y, &w, &a)) continue;
                if (!insideAnyRect(g_001c01e0[i], x, y)) continue;           // transparent parts let the ray through
                if (d < nearest) { nearest = d; hitPanel = i; px = x; py = y; hitPos = w; surfaceAngle = a; }
            }
            // LEFT OUT: SteamVR (g_001c10c0): only panels 0, 4, 5, 7 are tested above, and 00167ca8 tests the free
            //   windows, which can be grabbed. A window hit wins when it is nearer.
        }
        if (mirror > 0) {
            float d; Vec3 w;
            mirrorHit = fn_001687ac(pc.aimPos, dir, &d, &w);
            if (mirrorHit && !g_001cdf25 && nearest <= d) mirrorHit = 0;
            if (mirrorHit) { hitPanel = -1; hitPos = w; }
        }
        if (pointerOn || mirrorHit || g_001cdf25) {
            float t = pc.trigger;
            if (realHand(g_001c0780)) t = fmaxf(t, g_001c30f8[g_001c0780].pinch);
            const float want = clamp01((t - 0.03f) / 0.57f);
            g_001ce224 += (want - g_001ce224) * ease(want > g_001ce224 ? 28.0f : 22.0f, dt);
            p.active = 1;
            p.start = pc.aimPos;
            p.hit = g_001cdf25 || hitPanel >= 0 || mirrorHit;
            p.pressed = pc.trigger > 0.6f;
            p.press = g_001ce224;
            if (p.hit) {
                // Mirror held (g_001cdf25): the point lies g_001bbbdc metres ahead, the distance at the grab.
                // Orientation: the panel turned by surfaceAngle about its own Y axis, or that of the glass.
                const int what = g_001cdf25 ? -3 : mirrorHit ? -4 : hitPanel;
                if (what != g_001bbbd8 || g_001ce220 < 0.05f) { g_001bbc90 = hitPos; /* and orientation */ }
                else {                                   // same surface: smooth
                    const float k = ease(realHand(g_001c0780) ? 92.0f : 48.0f, dt);
                    g_001bbc90 += (hitPos - g_001bbc90) * k;                 // orientation: nlerp 0013bf08
                    // UNSURE: which of 92 and 48 belongs to a real hand (the flag says 92)
                }
                g_001bbbd8 = what;
                g_001ce220 = fminf(g_001ce220 + 15.0f * dt, 1.0f);
                p.end = g_001bbc90;
            } else {                                     // no hit: fade out; then the ray ends 0.3 m ahead
                g_001ce220 = fmaxf(g_001ce220 - 16.0f * dt, 0.0f);
                p.end = g_001ce220 > 0.01f ? g_001bbc90 : pc.aimPos + dir * 0.3f;
                if (g_001ce220 <= 0.01f) g_001bbbd8 = -2;
            }
            p.surface = g_001bbcdc;
            p.cursorAlpha = g_001ce220;
        }
        // Press anchor: with trigger > 0.25 the pixel position stays at the start of the press until the ray has moved
        // more than 36 pixels. A shaking hand does not turn a click into a drag.
        if (hitPanel >= 0 && pc.trigger > 0.25f) {
            if (g_001bbbe0 != hitPanel || hypotf(px - g_001ce228, py - g_001ce22c) > 36.0f) { g_001ce228 = px; g_001ce22c = py; g_001bbbe0 = hitPanel; }
            else { px = g_001ce228; py = g_001ce22c; }
        } else g_001bbbe0 = -1;
    } else { g_001ce220 = 0; g_001bbbd8 = -2; g_001bbbe0 = -1; }

    // =====================================================================================================
    // 10. Direct touch (condensed): flag 0x20, pointer on, not g_001cdf25
    bool touching = false;
    if ((flags & 0x20) && pointerOn && !g_001cdf25) {
        // Probe per hand: tip of the index finger of a tracked hand (joint 10), reach 0.085 m; or, with a controller,
        //   the finger of the controller hand (tables g_001cfa90, wrist from 00182cf0) or the grip, reach 0.07 m.
        // Panels {7, 3, 1, 2, 4, 5} (table 00122674) with alpha > 0.25; curved ones (full view: 2, 4, 5; frame[52]: 2)
        //   are unrolled with radius 1.28 * width (half angle g_001ce0b4).
        // The nearest probe inside a solid rectangle and not deeper than 0.18 m wins.
        // Push back: fingers {10, 9, 15, 20, 5} that are up to 0.22 m behind the surface (front margin 0.0025) move
        //   the drawn hand out again; offsets in g_001ce588 and g_001ce5b8.
        // Press starts at depth <= -0.015 and ends above 0.014; hover until 0.004.
        // Cursor: factor distance * 0.018 + 0.18, at most 0.75. While pressed it stays until it has moved 52 pixels
        //   and then follows with factor 0.45.
        // Results: g_001bbbe4 hand, g_001bbbe8 hover, g_001bbbf0 pressed panel, g_001cdf29 pressed, pointer with
        //   direct = 1. They replace hitPanel, px and py. Java setDirectTouch(Z) is called after a change (g_001cdf40).
        // LEFT OUT: kRift20: tilted dock and the ray animation (g_001cdf28, g_001ce2bc, g_001ce2e0, g_001bbc64).
        touching = g_001bbbe4 >= 0;
    }

    // =====================================================================================================
    // 11. v57 grip bar, mirror as an object (condensed)
    // 00168ab4 gives the place of the bar under the dock, 00168ccc tests the ray against it -> g_001cdf2b; glow g_001ce248.
    // Mirror: haptics are frame[15] * value: hover 0.14 for 10 ms, grab 0.35 for 20 ms, close 0.42 for 22 ms.
    //   Java onMirrorEvent: 0 click on the glass, 1 hover, 2 grab, 3 release, 4 teleport (step 13).
    //   While it is held: 1.42 .. 4.2 m away, start value 1.65, stick * 0.032 per frame, released below trigger 0.4.
    const float haptics = clamp01(g_001c0c60[F_HAPTICS]);

    // =====================================================================================================
    // 12. Resize and move windows (started by bits of Java pointer(), see below)
    if (g_001cdf39) {
        Panel& w = g_001c0830[g_001bbc08];
        if (pc.trigger < 0.4f || !pc.aimValid) {
            g_001cdf39 = false; g_001ce418 = g_001c0c58 + 0.8; w.toScale = w.scale;
        } else {
            // Ray against the plane of the window through the fixed corner g_001ce270
            const Vec3 q = rotInv(w.rot, rayPlane(pc.aimPos, dir, g_001ce270, rot(w.rot, {0, 0, 1})) - g_001ce270);
            const float metresPerPixel = w.scale * w.widthM / w.pxW;
            const int width  = (int)clampf(q.x * g_001bbc0c / metresPerPixel, 900.0f, (float)w.pxW);
            const int height = (int)clampf(-q.y / metresPerPixel, 720.0f, (float)w.pxH);
            if ((abs(width - g_001ce268) > 5 || abs(height - g_001ce26c) > 5) && g_001c0c58 - g_001ce410 > 0.05) {
                g_001ce410 = g_001c0c58; g_001ce268 = width; g_001ce26c = height;
                // Java resizeWindow(panel, width, height)
            }
            g_001ce418 = g_001c0c58 + 0.8;
            fn_00168e98(&w);                            // keeps the corner in place
            p.active = p.hit = p.pressed = 1; p.press = 1; p.direct = 0;     // pointer on the plane
        }
    }
    if (g_001bbc00 >= 0) {
        const int i = g_001bbc00;
        Panel& w = g_001c0830[i];
        // held: trigger >= 0.4 with a valid aim (grip bar: trigger or squeeze); by hand: still pinching or touching
        const bool held = moveStillHeld();
        if (!held) {
            if (g_001bbc04 >= 0) {
                // Java swapWindows(i, other). Texture and visible size are exchanged, the other window takes over the
                // place. When the other window was not visible (alpha <= 0.5), the moved one goes to its home pose with
                // alpha 0, and both keep their alpha for 700 ms (g_001ce408).
            } else if (i != 1) {
                if (i != 3 && i != 7 && dist(w.pos, g_001ceb28[i].pos) < 0.28f * g_001ceb28[i].scale) {
                    w.toPos = g_001ceb28[i].pos; w.toRot = g_001ceb28[i].rot; w.toScale = g_001ceb28[i].scale;
                    g_001cee38[i].moved = 0;             // near home: snap back
                } else fn_00168f84(i, {w.pos, w.rot, w.scale});              // remember, relative to the anchor
            }
            g_001bbc00 = g_001bbc04 = -1; g_001bbc1c = -1;
        } else {
            // Distance: + stick * 0.025 per frame (stick beyond 0.12), 0.14 .. 2.9 m (dock 2.4, keyboard 2.1).
            // Grab point: aimPos + dir * distance, or the hand itself. Smoothed with rate 12 (ray) or 18 (hand).
            // Panel centre = grab point - rotated offset g_001ce27c * scale; the panel turns to the head.
            // Dock (1): the whole layout moves: 00147744(anchor, no easing); distance from the head at least
            //   max(0.5, 0.54 * layout distance), at most 1.65 * layout distance, pitch change within +-0.55.
            // Others: distance from the head 0.52 .. 2.9 m (keyboard and badge from 0.38, keyboard to 2.1);
            //   scale = distance * g_001bbc14, limited to 0.36 .. 1.85 (keyboard 0.34 .. 1.12, badge 0.34 .. 1.25).
            // Window over another visible window: inside 0.92 / 0.72 of half its size (panel 2: 1.0856 / 0.8496) and
            //   less than 0.95 m apart in depth: g_001bbc04 = that window. 0017a928 draws the outline.
        }
    }

    // ---- boundary
    // The head in the LOCAL or LOCAL_FLOOR space g_001ce450 gives origin and yaw of the boundary
    // (g_001cf1cc, g_001cf1d8, under the mutex g_001cf090).
    const bool busy = hitPanel >= 0 || g_001bbc00 >= 0 || touching || g_001cdf39 || !noVideo;
    const bool guardUsedTrigger = fn_001690d4(dt, head, headValid, g_001c0780, busy, true);

    // ---- Java pointer()
    if (flags & 0x100000) { /* and no scene pointer or mirror in use: */ p.active = 0; p.press = 0; }
    unsigned answer = 0;
    if (g_001c0c60[F_WEB_VIDEO] <= 0.5f) {
        const bool pressed = (touching ? g_001cdf29 : pc.trigger > 0.6f) && !guardUsedTrigger;
        answer = java_pointer(hitPanel, px, py, pressed, touching ? 0.0f : pc.stickY);     // (IFFZF)I
    }
    // Answer: bit 0 hover tick, bit 1 click tick, bit 2 start a move, bit 3 start a resize, bit 4 resize on the right side,
    //         bits 8..15 panel.
    const int target = answer >> 8 & 0xff;
    if ((answer & 8) && target < 8 && !touching && !g_001cdf39 && g_001bbc00 < 0 && pc.aimValid && pc.trigger > 0.4f) {
        // g_001cdf39 = true; g_001bbc08 = target; g_001bbc0c = (answer & 16) ? 1 : -1; fixed corner = the opposite top
        // corner of the visible part; g_001ce268 and g_001ce26c = its present size
    }
    if ((answer & 4) && target < 8 && g_001bbc00 < 0) {
        // g_001bbc00 = target. Grab point: where the ray meets the panel, or the finger.
        // g_001bbc18 = scale; g_001bbc14 = scale / max(0.36, distance of the panel from the head)
    }
    // v57 only, full view off: the grip bar under the dock starts a move of the dock: by ray with trigger or squeeze
    //   > 0.6, or by pinching within 0.035 m of the bar (depth 0.14 m). Then g_001cdf2c = true.
    if (focused && (answer & 1) && haptics > 0.01f) fn_00168e28(haptics * 0.15f, g_001c0780, 12000000);
    if (focused && (answer & 2) && haptics > 0.01f) fn_00168e28(haptics * 0.45f, g_001c0780, 25000000);

    // =====================================================================================================
    // 13. Teleport in the home environment
    g_001ce288 = fmaxf(g_001ce288 - dt / 0.18f, 0.0f);
    const bool mayTeleport = background == 0 && (flags & 0x40) && scene > 0.5f && noVideo && focused &&
                             g_001bbc00 < 0 && !g_001cdf39 && !touching && !g_001cdf25 && g_001cf0b8 <= 1;
    int th = -1; bool released = false;
    if (mayTeleport) {
        released = true;                                // the arc ended by itself, not by a condition above
        const bool overPanel = hitPanel >= 0;
        for (int h = 0; h < 2 && th < 0; h++) {
            const Controller& c = g_001c0610[h];
            if (!c.aimValid) continue;
            // The pointer hand may not aim at a panel; the other hand may always teleport, except with flag 0x100000.
            const bool blocked = (h == (int)g_001c0780 && overPanel) || (flags & 0x100000);
            const bool stick = c.stickY > 0.65f && fabsf(c.stickX) < 0.65f && !blocked &&
                               (!(flags & 0x80000) || h == (int)g_001c0780);
            const bool pinch = realHand(h) && pinching(h) && rot(c.aimRot, {0, 0, -1}).y < -0.22f && !overPanel && !mirrorHit;
            if (stick || pinch) th = h;
        }
    }
    if (th >= 0) {
        const Controller& c = g_001c0610[th];
        const Vec3 d = rot(c.aimRot, {0, 0, -1});
        const float speed = 8.8f + 4.8f * fmaxf(d.y, 0.0f);
        Vec3 a = c.aimPos, points[52]; int n = 1; points[0] = a;
        float vy = d.y * speed;
        g_001cdf41 = true; g_001cdf44 = false; g_001bbcc0 = {0, 1, 0};
        for (; n < 50; n++) {
            Vec3 b = {a.x + d.x * speed * 0.042f, a.y + vy * 0.042f - 0.0086436f, a.z + d.z * speed * 0.042f};
            const Vec3 wa = a + g_001ce208, wb = b + g_001ce208;             // environment space
            float tWall = 2.0f, tFloor = 2.0f; Vec3 wallHit, wallN, floorHit, floorN = {0, 1, 0};
            const bool wall = fn_00137af0(wa, wb, &g_001cf380, &tWall, &wallHit, &wallN);
            bool floor = false;
            if (g_001cf4a0 == g_001cf4a8) {              // no collision mesh: plane y = 0, radius min(18, 0.4 * size)
                if (wb.y <= 0 && wa.y > 0) {
                    tFloor = wa.y / fmaxf(wa.y - wb.y, 0.0001f);
                    floorHit = lerp(wa, wb, tFloor); floorHit.y = 0;
                    floor = hypotf(floorHit.x, floorHit.z) <= fminf(18.0f, g_001cf500 * 0.4f);
                }
            } else if (wb.y <= wa.y + 0.02f) floor = fn_001377fc(wa, wb, &g_001cf380, &tFloor, &floorHit, &floorN);
            if (wall && !(floor && tFloor <= tWall)) {   // wall first: no target
                g_001bbcc0 = wallN; g_001ce4fc = wallHit - g_001ce208; points[n++] = g_001ce4fc; break;
            }
            if (floor) {
                g_001bbcc0 = floorN; g_001ce28c = floorHit.y; g_001ce4fc = floorHit - g_001ce208;
                g_001cdf44 = hypotf(floorHit.x, floorHit.z) <= 28.0f && fabsf(floorHit.y - g_001ce208.y) <= 2.2f;
                points[n++] = g_001ce4fc; break;
            }
            if (wb.y < -2.2f) { g_001ce4fc = b; points[n++] = b; break; }
            points[n] = b; a = b; vy -= 0.4116f;         // 9.8 m/s2 * 0.042 s
        }
        // The polyline is divided into 28 points at equal distances: g_001cf200[], g_001ce824[] (length so far).
        // It is drawn only when it is longer than 0.05 m: g_001cdf48.
    } else if (g_001cdf41) {
        if (released && g_001cdf44) {                   // let go over a valid place
            g_001ce288 = 1.0f;
            g_001ce208.x += g_001ce4fc.x - head.x;
            g_001ce208.z += g_001ce4fc.z - head.z;
            g_001ce208.y = clampf(g_001ce28c, -2.0f, 3.5f);
            // Java onMirrorEvent(4)
            if (haptics > 0.01f) fn_00168e28(haptics * 0.28f, g_001c0780, 18000000);
        }
        g_001cdf41 = g_001cdf44 = false; g_001cdf48 = false;
    }

    // ---- panels move to their targets
    const float k12 = ease(12.0f, dt);
    for (int i = 0; i < 8; i++) {
        if (i == g_001bbc00 || (i == g_001bbc08 && g_001c0c58 < g_001ce418)) continue;
        Panel& w = g_001c0830[i];
        w.pos += (w.toPos - w.pos) * k12;
        w.rot = nlerpShortest(w.rot, w.toRot, k12);
        w.scale += (w.toScale - w.scale) * k12;
    }
    if (noVideo) fn_0016c65c();                          // new pixels from Java into the panel textures

    // =====================================================================================================
    // 14. Eye views
    std::vector<XrCompositionLayerBaseHeader*> layers;
    if (!fs.shouldRender) goto endFrame;                 // UNSURE: L100 is read as shouldRender (from its place and use)
    {
    XrView view[2];
    // xrLocateViews(PRIMARY_STEREO, T, stage). Orientation must be valid and both views present; then they are saved in
    // g_001bbdf8. Otherwise the last good ones, or at the very start: x = -0.032 / +0.032, y 1.55, all angles 0.78.
    const float lift = g_001c0c60[F_HEIGHT];             // added to y of every camera
    // g_001bbd50 = middle of both eyes, g_001bbd5c = orientation.
    // Still background (mutex g_001cef58): the two camera views of the picture are followed here. Then
    //   0016ce70(dt, head rotation relative to the picture, valid, T).  0016f230(): SteamVR windows, LEFT OUT.

    // ---- WebXR / web video: frame[26] = 1 .. 8 and the external texture g_001bc1c8 exists
    const bool webVideo = (unsigned)((int)g_001c0c60[F_WEB_VIDEO] - 1) < 8 && g_001bc1c8;
    if (webVideo) {
        // The eye views go into the ring g_001bc1d8[frame & 127]. Java onWebXrTick(frame, float[73], float[16]) gets
        // head, eyes, hands and buttons and updates the SurfaceTexture. One pixel of the picture is read through a
        // 1 x 1 framebuffer: when G is about 200 (+-12), R and B hold the number of the frame that the page has drawn:
        // g_001c01dc. So the picture can be shown with the pose it was drawn for.
        // UNSURE: exact bits of the number: R >> 1 | (B >> 1) << 7.
    }

    // =====================================================================================================
    // 15. Scene state
    float handAlpha = 1.0f;
    const int handMode = (int)g_001c0c60[F_51];
    if (handMode == 0) handAlpha = fminf(fmaxf(scene, passthroughOn ? 1.0f : 0.0f) * 1.5f, 1.0f);
    // Passthrough with real hands (frame[16] > 0.5): g_001ce420[h] goes to 1 while one of the joints 0, 1, 10, 12 (table
    //   0010e490), seen from the head, lies in front of a panel (2, 4, 5, 1, 3; table 00122974) with alpha >= 0.25
    //   (margin 0.055 m, up to 0.14 m behind it). Otherwise 0; rate 12.
    float env = scene * g_001bbbb0;
    if (background != 0 || webVideo) env = 0.0f;
    if (env > 0.001f) fn_0013ae54((float)g_001c0c58, &g_001cf380);           // animation of the environment
    if (g_001bbb94 == 11) fn_00170cdc(dt);
    g_001ce294 += ((g_001c0c60[45] > 0.5f ? 1.0f : 0.0f) - g_001ce294) * ease(10.0f, dt);
    const float farPlane = clampf(g_001cf500 * 1.2f, 600.0f, 80000.0f);

    // ---- avatar, intro
    const float intro = g_001c0c60[F_INTRO];
    const bool introScene = intro >= 9.5f;
    const int introStep = introScene ? 0 : (int)intro;
    if (!introScene && introStep < 1) fn_00171028();     // portrait for the menu
    const Vec3 mid = (V(view[0].pose.position) + V(view[1].pose.position)) * 0.5f;
    if (introScene) {
        // "entity01" is loaded once (00137e30, largest texture 0x100) into g_001cf508, placed under the head with the
        // yaw of the head when it starts (g_001ce29c, g_001ce2a4), and animated at clamp(intro - 10, 0, 18.44) s.
    } else if (introStep >= 1) {
        fn_00171634(&g_001cea28, 0x1d);                  // avatar 29
        fn_00172070(mid, headRot, dt, &g_001cea28, introStep, g_001ce298 == 0);
    } else if (focused) {
        const bool ownBody = mirrorRaw > 0 && ((int)g_001c0c60[F_FACE_BITS] & 16);
        if ((mirror > 0 || ownBody) && (env > 0.001f || mirror == 2)) {
            fn_00171634(&g_001cea28, clampi((int)g_001c0c60[F_AVATAR], 0, 31));
            fn_00172cc0(mid, headRot, dt, T, &g_001cea28);
            if (mirror > 0) fn_001746a8(mid, headRot, dt, scene, lift);      // picture in the glass
        }
    }
    g_001ce298 = introStep;
    // Panel 0, when visible, is set to the middle of both eyes (+ lift) again, without easing, scale 1.

    // ---- world scale: frame[47], 0.1 .. 10 (<= 0.05 means 1), rate 9. g_001ce2a8 is changed by
    //   (1/old - 1/new) * eye middle so that the user does not slide. Exactly 1: shift 0.

    // ---- field of view: frame[48]; frame[50] bits 6 and 7: 1 = only the angles of the projection layer,
    //   2 = warp pass. Range 0.5 .. 1.0 (mode 1) or 1.5; <= 0.1 means 1.
    const int rf = (int)g_001c0c60[F_RENDER_FLAGS], fovMode = rf >> 6 & 3;
    const float fov = g_001c0c60[F_FOV] > 0.1f ? clampf(g_001c0c60[F_FOV], 0.5f, fovMode == 1 ? 1.0f : 1.5f) : 1.0f;
    const bool warp = fovMode == 2 && !webVideo && fabsf(fov - 1.0f) > 0.005f;
    float wx = 0.85f, wy = 0.85f, kx = 0, ex = 1.65f, ky = 0, ey = 2.0f, base = 0;
    if (warp) {
        // wx, wy = largest horizontal and vertical half angle of both eyes, at least 0.1
        base = fn_0017529c(wx /*, fov*/); fn_001752f4(wx, &kx, &ex); fn_001752f4(wy, &ky, &ey);
    }
    base += 1.0f;

    // ---- performance: when frame[50] changes: GPU level 75 with bit 3, 25 with bit 4, otherwise 50; CPU 25 or 50.
    //   Bit 4 also halves the frame rate: usleep until 2000 / max(60, Hz) - 1.5 ms after the last frame, at most 18 ms.

    // ---- resolution: frame[49] is a factor for the number of pixels, 0.2 .. 2 (<= 0.1 means 1).
    const float res = g_001c0c60[F_RESOLUTION] > 0.1f ? clampf(g_001c0c60[F_RESOLUTION], 0.2f, 2.0f) : 1.0f;
    const float side = sqrtf(res);
    // side > 1.03: larger swapchains, factor at most 1.42, built 350 ms after the last change (g_001c0c40):
    //   size & 0xff0, 0x280 .. recommended size from the runtime but at most 0xa00 x 0xa80, then g_001c0c32 = true.
    //   Log: "SteamVR Res Multiplier %.0f%% -> eye swapchain %ux%u".
    // side < 0.99: same swapchain, smaller viewport (size & ~3, at least 0x101 or 0x100. UNSURE: lower limit).

    // =====================================================================================================
    // 16. Both eyes
    XrCompositionLayerProjectionView pv[2];
    for (int e = 0; e < 2; e++) {
        EyeTarget& t = g_001c04a0[e];
        uint32_t idx; const XrSwapchainImageWaitInfo wait = {XR_TYPE_SWAPCHAIN_IMAGE_WAIT_INFO, nullptr, 100000000};
        if (!t.swapchain || xrAcquireSwapchainImage(t.swapchain, nullptr, &idx) < 0 || idx >= t.images.size()) { g_001c0c32 = true; goto quadLayers; }
        if (xrWaitSwapchainImage(t.swapchain, &wait) < 0) { xrReleaseSwapchainImage(t.swapchain, nullptr); goto quadLayers; }
        const GLuint tex = t.images[idx].image;
        int vw = t.w, vh = t.h;                         // or the smaller viewport
        const bool warped = warp && fn_001753b4(e, t.w, t.h);                // draws into g_001bbdcc[e] first
        glBindFramebuffer(GL_FRAMEBUFFER, warped ? g_001bbdcc[e] : fn_00175810(e, tex));
        glViewport(0, 0, vw, vh);
        glDisable(GL_SCISSOR_TEST); glColorMask(1, 1, 1, 1);
        glEnable(GL_DEPTH_TEST); glDepthFunc(GL_LEQUAL); glDepthMask(GL_TRUE);
        glDisable(GL_CULL_FACE); glDisable(GL_BLEND);
        if (passthroughOn) glClearColor(0, 0, 0, 0);
        else if ((env > 0.001f || g_001c0c60[F_PANEL0] <= 0.001f) && (background == 1 || background == 2))
            glClearColor(scene * 0.025f, scene * 0.028f, scene * 0.034f, 1);
        else glClearColor(0, 0, 0, 1);
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        const XrView& v = view[e];
        Vec3 eye = V(v.pose.position); eye.y += lift;
        if (webVideo) {
            // Without passthrough: the OES texture fills the eye (program g_001ce03c: uTexMat, uUvBox = this eye's half,
            //   uLinearize = g_001c0490), and the view for the boundary comes from the ring (frame g_001c01dc) when it
            //   is at most 119 frames old. In both cases only the boundary is drawn: 00175b64(lift, vp, overlay = true).
        } else {
            // Angles: |right - left| or |up - down| < 0.01 is replaced by +-0.82.
            // warp:  angle *= base + kx * (|angle| / wx)^(ex - 1)   (vertical: ky, wy, ey)
            // other mode with fov != 1: angle = 00176dac(angle, fov)
            float vp[16], vpWorld[16], vpEnv[16];
            // vp       = projection(near 0.05, farPlane) * view(eye)                           hands, panels, pointer
            // vpWorld  = projection(near max(0.1 / worldScale, 0.04), far farPlane * max(1 / worldScale, 1)) * view(eye with x and z / worldScale + g_001ce2a8)
            // vpEnv    = vpWorld * translate(-g_001ce208)                                      the home environment
            const Vec3 wEye = worldEye(eye);             // eye as the world with its scale sees it
            if (env > 0.001f) {
                if (sky) fn_00176df4(wEye, env, (float)g_001c0c58, vpWorld, sky);
                int style = g_001bbb94 == 8 ? 1 : g_001bbb94 == 7 ? 2 : 0;
                bool drawEnv = true;
                if (g_001bbb94 == 11) { drawEnv = !fn_00176f80(wEye, env, vpWorld); style = 3; }
                if (drawEnv) fn_0013c21c(env, wEye, &g_001cf380, vpEnv, sky != 0, style);
                if (g_001cdf41) fn_001784e4(wEye, vpWorld);                   // teleport arc
                if (introScene && g_001cf68c) { /* entity01: 0013c21c(env, wEye, &g_001cf508, vpWorld * model, false, 4) */ }
                else if (introStep > 0 && g_001cea2c) fn_0017918c(wEye, vpWorld, 0);
                if (mirror > 0) fn_00179650(env, vpWorld);
                glDepthMask(GL_TRUE); glClear(GL_DEPTH_BUFFER_BIT);           // menus always lie in front of the home
            } else if (mirror == 2) {
                fn_00179650(1.0f, vpWorld);
                glDepthMask(GL_TRUE); glClear(GL_DEPTH_BUFFER_BIT);
            }
            if (background == 1) fn_00179ad0(e, &v);                          // paused picture
            fn_00175b64(lift, vp, false);                                      // boundary, set-up modes
            if (handAlpha > 0.01f) fn_0017a184(eye, handAlpha, vp);            // controllers
            if (g_001bbc00 == 2 || g_001bbc00 == 4 || g_001bbc00 == 5) {
                // Outline where the window will land: place of g_001bbc04 (pose g_001ce5f8), or its home pose when it is
                // nearer than 0.16 * scale (the release itself snaps at 0.28). 0017a928(width in metres, vp, pose)
            }
            fn_0017ac08(vp, g_001cdf2b || g_001cdf2c);                         // v57 grip bar
            fn_0017aea8(eye, vp);                                              // panels
            if (handAlpha > 0.01f && handMode < 2) {
                const bool useHands = g_001c0c60[F_HANDS] > 0.5f;
                if (mirrorRaw > 0 && ((int)g_001c0c60[F_FACE_BITS] & 16) && g_001cea2c) {
                    fn_0017918c(eye, vp, 1);                                   // own avatar instead of the hands
                } else {
                    float touchLess[2];                  // strength of each hand, 0 for the hand that touches a panel
                    if (passthroughOn) {
                        const float a[2] = {g_001ce420[0] * handAlpha, g_001ce420[1] * handAlpha};
                        if (flags & 0x800) fn_0017ddfc(eye, vp, a, useHands);  // outline of both hands
                        for (int h = 0; h < 2; h++) touchLess[h] = h == g_001bbbe4 ? 0 : a[h];
                    } else {
                        fn_0017d724(eye, handAlpha, vp, useHands);             // hands
                        for (int h = 0; h < 2; h++) touchLess[h] = h == g_001bbbe4 ? 0 : handAlpha;
                    }
                    fn_0017d934(eye, vp, touchLess, useHands);
                    if (!(flags & 0x10000) && !(flags & 0x20000) && handMode == 0)
                        fn_0017e174(eye, handAlpha, vp);                       // hands that hold the controllers
                }
            }
            fn_00175b64(lift, vp, true);                                       // boundary over the menus
            fn_0017eff0(eye, vp, &p);                                          // pointer
            if (passthroughOn) fn_001801dc();
        }
        if (!passthroughOn && g_001c0c60[F_NIGHT] > 0.5f) fn_00180308();
        if (!passthroughOn && (int)g_001c0c60[F_COLOUR_FILTER] > 0) fn_00180448((int)g_001c0c60[F_COLOUR_FILTER]);
        const float dark = fmaxf(fmaxf(g_001ce288 * 0.72f, g_001c0c60[F_BLACK]), g_001ce2b0);
        if (dark > 0.003f) fn_001805dc(dark);

        if (warped) {
            // depth is invalidated; the picture g_001bbdd4[e] is drawn into the swapchain with program g_001bbdac:
            //   uRealTan = tangents of the real angles, uGameTan = tangents of the widened ones,
            //   uSubRect = (0, 0, vw / t.w, vh / t.h), uWarpX = (wx, kx, ex, wy), uWarpY = (ky, ey, 0, base - 1)
            // shader source: 001753b4
        }
        const int captureEye = g_001c0c60[F_CAPTURE_EYE] > 0.5f ? 1 : 0;
        if (e == captureEye && g_001c0c60[F_PHOTO] != previousPhotoCounter /*g_001ce200 before this frame*/) fn_00180744(t.w, t.h);    // photo
        if (g_001cef80) {
            // Test picture for the still background: white dots on a grid of tangents, black ground.
            //   uTan = tangents of left, right, up, down; uStep = 0.1. Program g_001cf054. Source:
            //   vec2 n = round(t / uStep); float d = length(t - n * uStep);
            //   big = n is (0,0), (3,0) or (0,2); r = uStep * (big ? 0.26 : 0.12);
            //   o = vec4(vec3(1.0 - smoothstep(r - px, r + px, d)), 1.0);
        }
        // depth is invalidated
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
        if (e == captureEye) {
            fn_001808f0(tex, t.w, t.h, T);                                     // recorder
            if (g_001c0c60[F_PARTY] > 0.5f) fn_00180aec(tex, t.w, t.h);        // live picture for the party
        }
        xrReleaseSwapchainImage(t.swapchain, nullptr);

        // Pose and angles of this eye, or for the web video those of the frame that it shows (ring).
        // fovMode 1 and fov < 0.995: every angle goes through 00176dac(angle, fov), so the picture itself is shrunk.
        pv[e] = projectionView(v, t.swapchain, 0, 0, vw, vh);
    }

    // =====================================================================================================
    // 17. Layers
    if (passthroughOn) layers.push_back(passthroughLayer(g_001c0790, XR_COMPOSITION_LAYER_BLEND_TEXTURE_SOURCE_ALPHA_BIT));
    layers.push_back(projectionLayer(g_001c0458, pv, passthroughOn ? XR_COMPOSITION_LAYER_BLEND_TEXTURE_SOURCE_ALPHA_BIT : 0));

quadLayers:
    // Red recording dot: frame[22] == 1, or == 2 and fmod(app time, 0.8) < 0.4. Swapchain g_001c0498, 64 x 64,
    // fixed to the view: position (0.3, 0.24, -1), size 0.021 x 0.021 m, both eyes, blended with alpha.
    if (g_001c0498 && ((int)g_001c0c60[F_INDICATOR] == 1 || ((int)g_001c0c60[F_INDICATOR] == 2 && fmod(g_001c0c58, 0.8) < 0.4)))
        layers.push_back(quadLayer(g_001c0498, g_001c0460, {0.3f, 0.24f, -1.0f}, 0.021f, 0.021f));

    // Still background test (g_001cef80): only ONE layer stays: the projection, but in VIEW space and with the
    // camera poses and tangents g_001cef88 .. g_001cefdc. Counter g_001cef84. Mutex g_001cef58.
    if (g_001cef80 && !layers.empty()) { /* see above */ g_001cef84++; }
    }
endFrame:
    XrFrameEndInfo end = {XR_TYPE_FRAME_END_INFO, nullptr, T, XR_ENVIRONMENT_BLEND_MODE_OPAQUE, (uint32_t)layers.size(), layers.data()};
    r = xrEndFrame(g_001c0448, &end);
    if (r < 0) __android_log_print(5, "Metulas", "xrEndFrame failed: %d (layers=%u)", r, end.layerCount);
    if (!g_001cdf4e) { g_001cdf4e = true; __android_log_print(5, "Metulas", "startup: %s at %.0f", "first frame", fn_00144234() /*ms*/); }
}

// Open points
// UNSURE: names of frame[51] and frame[52]; the three vectors of onSpatial; bits of the WebXR
//   frame number; whether the battery block can ever run.
// UNSURE: vpWorld: the lower limit 1 of the factor for the far plane.
// Java methods used here without a resolved name: g_001bc0c0 (String)V.
