// fn_0014a984, part e: debug properties, OpenXR input, and the Java calls menuButton, backButton, onSpatial, frame, solidRects
// (0014aea4..0014c4xx). Complete. Compiled, not run.
#include "0014a984_frame.h"

extern bool  g_001cdf08;                   // controller type is Touch Pro
extern double g_001c0480;                  // time of the next battery request
extern int32_t g_001c0474, g_001c0478;     // last battery levels, left and right
extern bool  g_001cdf0c, g_001cdf10;       // X, Y of the left controller were pressed
extern bool  g_001cdf14;                   // the last padSticks call was not zero
extern bool  g_001cdf18;                   // menu gesture of a hand in the last frame
extern uint32_t g_001ce1f8;                // counts frames to the next onSpatial
extern float g_001bbd6c[8];                // height of the bar under a window, pixels
extern uint8_t g_001ce400[8];              // the window uses its extra rectangle r[2]
extern Vec3  g_001ce1e4;  extern float g_001bbbb4;      // general wrist offset of the controllers: rotation x y z, w
extern Vec2  g_001ce1f0;  extern float g_001bbbb8;      // and position x y, z

// ---------------------------------------------------------------------------------------------------------
// Every 36th frame
void a984_debugProperties() {
    if (g_001ce1e0++ % 36 != 0) return;
    char text[PROP_VALUE_MAX];

    static std::string g_001ce570;                                           // last text of the property (guard g_001ce3f8)
    if (__system_property_get("debug.metulas.open", text) > 0 && g_001ce570 != text) {
        const bool had = !g_001ce570.empty();
        g_001ce570 = text;
        if (had || g_001ce1e0 != 1) {                                        // a text that exists at the first frame is ignored
            jstring s = g_001bc018->NewStringUTF(text);
            fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc0c0, s);     // debugOpen(String)V
            fn_0014456c_clearException();
            g_001bc018->DeleteLocalRef(s);
        }
    }

    float a, b, c, x, y, z;                                                  // degrees about X, Y, Z; metres
    if (__system_property_get("debug.v40.ctrl", text) > 0 && sscanf(text, "%f %f %f %f %f %f", &a, &b, &c, &x, &y, &z) == 6) {
        const float half = c * 0.017453292f * 0.5f;
        const Quat q = mul(mul(aboutY(b * 0.017453292f), aboutX(a * 0.017453292f)), {0, 0, sinf(half), cosf(half)});
        g_001ce1e4 = {q.x, q.y, q.z}; g_001bbbb4 = q.w;
        g_001ce1f0 = {x, y}; g_001bbbb8 = z;
    }
}

// ---------------------------------------------------------------------------------------------------------
static float readFloat(XrAction action, XrPath hand) {
    XrActionStateGetInfo info = {XR_TYPE_ACTION_STATE_GET_INFO, nullptr, action, hand};
    XrActionStateFloat s = {XR_TYPE_ACTION_STATE_FLOAT};
    xrGetActionStateFloat(g_001c0448, &info, &s);
    return s.isActive ? s.currentState : 0.0f;
}
static float readButton(XrAction action, XrPath hand) {
    XrActionStateGetInfo info = {XR_TYPE_ACTION_STATE_GET_INFO, nullptr, action, hand};
    XrActionStateBoolean s = {XR_TYPE_ACTION_STATE_BOOLEAN};
    xrGetActionStateBoolean(g_001c0448, &info, &s);
    return s.isActive && s.currentState ? 1.0f : 0.0f;
}

static void readControllers(XrTime T) {
    XrActiveActionSet set = {g_001c0580, XR_NULL_PATH};
    XrActionsSyncInfo sync = {XR_TYPE_ACTIONS_SYNC_INFO, nullptr, 1, &set};
    xrSyncActions(g_001c0448, &sync);

    for (int h = 0; h < 2; h++) {
        Controller& c = g_001c0610[h];
        c.aimValid = fn_0016538c(c.aimSpace, T, &c.aimPos, &c.aimRot);
        c.active   = fn_0016538c(c.gripSpace, T, &c.pos28, &gripRotation(c));
        c.gripValid = c.aimValid; c.gripPos = c.aimPos; c.gripRot = c.aimRot;        // copy of the controller's own aim
        const float before = c.trigger;
        c.trigger = readFloat(g_001c0598, c.path);
        c.squeeze = readFloat(g_001c05a0, c.path);
        c.stickY  = readFloat(g_001c05a8, c.path);
        c.stickX  = readFloat(g_001c05b0, c.path);
        button(c, 0x68) = readButton(g_001c05d0, c.path);
        button(c, 0x6c) = readButton(g_001c05d8, c.path);
        button(c, 0x74) = readButton(g_001c05e0, c.path);
        button(c, 0x80) = readButton(g_001c05e8, c.path);
        button(c, 0x84) = readButton(g_001c05f0, c.path);
        button(c, 0x88) = readButton(g_001c05f8, c.path);
        button(c, 0x8c) = readButton(g_001c0600, c.path);
        button(c, 0x90) = readButton(g_001c0608, c.path);
        button(c, 0x78) = c.trigger;
        button(c, 0x7c) = c.squeeze;
        if (c.trigger > 0.6f && before <= 0.6f && c.aimValid) g_001c0780 = h;        // a new press takes the pointer
    }
    button(g_001c0610[0], 0x70) = readButton(g_001c05b8, XR_NULL_PATH);             // menu button, left controller only
}

// Never runs: the library never sets g_001c0472 (see part1_startup.h). Translated for completeness.
struct BatteryState { XrStructureType type; void* next; XrFlags64 flags; float level; };
static void readBattery() {
    if (!g_001c0472 || !(g_001c0480 <= g_001c0c58) || !g_001bc0f8) return;
    g_001c0480 = g_001c0c58 + 2.0;
    int level[2];
    for (int h = 0; h < 2; h++) {
        BatteryState b = {(XrStructureType)1000836000, nullptr, 0, 0.0f};    // UNSURE: name of the extension
        XrInteractionProfileState s = {XR_TYPE_INTERACTION_PROFILE_STATE, &b};
        level[h] = -1;
        if (xrGetCurrentInteractionProfile(g_001c0448, g_001c0610[h].path, &s) < 0) continue;
        if (s.interactionProfile) {
            char path[256]; uint32_t n = 0;
            if (xrPathToString(g_001c0438, s.interactionProfile, sizeof path, &n, path) >= 0 && strstr(path, "/touch_"))
                g_001cdf08 = strstr(path, "_pro") != nullptr;
        }
        if ((b.flags & 1) && b.level >= 0.0f && b.level <= 1.0f) level[h] = std::min(std::max((int)(b.level * 100.0f), 0), 100);
    }
    if (level[0] == g_001c0474 && level[1] == g_001c0478) return;
    g_001c0474 = level[0]; g_001c0478 = level[1];
    fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc0f8, level[0], level[1]);    // onControllerBattery(II)V
    fn_0014456c_clearException();
}

static void javaVoid(jmethodID m) { fn_00145a18_callVoid(g_001bc018, g_001bc020, m); fn_0014456c_clearException(); }

// Not in the original: both sticks pressed in for 20 seconds open the choice of the OS version again (padButton 100).
// Both controllers vibrate meanwhile, slowly getting stronger. Must be released before it can start again.
static void versionHold(Controller& left, Controller& right) {
    static double start = -1.0, pulse = 0.0;                                 // seconds, clock g_001c0c58
    static bool done = false;
    const double now = g_001c0c58;
    if (FR[F_WEB_VIDEO] >= 0.5f || !(button(left, 0x74) > 0.5f && button(right, 0x74) > 0.5f)) { start = -1.0; done = false; return; }
    if (done) return;
    if (start < 0.0 || now < start) start = pulse = now;                     // the clock starts again with a new home
    const float held = (float)(now - start), haptics = clamp01(FR[F_HAPTICS]);
    done = held >= 20.0f;
    if (haptics > 0.01f && (done || now >= pulse)) {
        const float strength = done ? 1.0f : 0.15f + 0.55f * held / 20.0f;
        for (int h = 0; h < 2; h++) fn_00168e28(haptics * strength, h, done ? 400000000 : 60000000);
        pulse = now + 0.15;
    }
    if (done) { fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc050, 100); fn_0014456c_clearException(); }
}

// Reads g_001c0c60 of the PREVIOUS frame: Java frame() comes later.
void a984_input(FrameLocals& f) {
    const uint32_t flags = frameFlags();
    Controller &L = g_001c0610[0], &R = g_001c0610[1];
    if (f.focused) {
        readControllers(f.T);
        readBattery();
        versionHold(L, R);
        if (flags & F_SWAP_THUMBSTICKS) { std::swap(L.stickX, R.stickX); std::swap(L.stickY, R.stickY); }

        bool menu = fn_00165470(g_001c05b8), back = fn_00165470(g_001c05c0);         // changed to pressed in this frame
        const bool x = button(L, 0x68) > 0.5f, y = button(L, 0x6c) > 0.5f;
        if (FR[F_WEB_VIDEO] < 0.5f) {
            if (x && !g_001cdf0c) { fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc050, 3); fn_0014456c_clearException(); }
            if (y && !g_001cdf10 && back) {                                  // Y of the left hand is not "back"
                fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc050, 4); // padButton(I)V
                fn_0014456c_clearException();
                back = false;
            }
        }
        g_001cdf0c = x; g_001cdf10 = y;

        if ((flags & F_BIT19) && FR[F_WEB_VIDEO] < 0.5f) {                   // sticks and buttons go to Java
            const int buttons = (button(R, 0x68) > 0.5f ? 1 : 0) | (button(L, 0x68) > 0.5f ? 2 : 0);
            const bool used = buttons || fabsf(L.stickX) > 0.1f || fabsf(L.stickY) > 0.1f || fabsf(R.stickX) > 0.1f || fabsf(R.stickY) > 0.1f;
            if (used)
                fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc058, (double)L.stickX, (double)L.stickY,
                                     (double)R.stickX, (double)R.stickY, buttons, (int)g_001c0780);          // padSticks(FFFFII)V
            else if (g_001cdf14)                                             // once more with zeros
                fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc058, 0.0, 0.0, 0.0, 0.0, 0, (int)g_001c0780);
            if (used || g_001cdf14) fn_0014456c_clearException();
            g_001cdf14 = used;
        }

        if (flags & F_SWAP_MENU_BUTTONS) std::swap(menu, back);

        if (FR[F_WEB_VIDEO] < 0.5f) {
            fn_001654e8(f.T, g_001c046c);                                    // hand joints and aim
            fn_0016595c(f.dt);                                               // hand model and controller hands
            bool gesture = false;
            for (int h = 0; h < 2; h++) {
                if (!freeHand(h) || !(FR[F_HANDS] >= 0.5f)) continue;
                Controller& c = g_001c0610[h];
                const HandTail& t = hand(h);
                c.active = 0;
                c.aimValid = t.aimValid; c.aimPos = t.aimPos; c.aimRot = t.aimRot;
                c.stickY = 0.0f;
                if (t.aimValid && t.pinching && c.trigger <= 0.6f) g_001c0780 = h;
                c.trigger = t.pinching ? 1.0f : 0.0f;
                gesture |= t.menuGesture;
            }
            if (gesture && !g_001cdf18) { if (flags & F_SWAP_MENU_BUTTONS) back = true; else menu = true; }
            g_001cdf18 = gesture;
        }

        // Dominant hand of the settings while its aim is valid; otherwise change only when the present hand lost its aim.
        const int dominant = flags >> 2 & 3;
        if (dominant == 1 && R.aimValid) g_001c0780 = 1;
        else if (dominant == 2 && L.aimValid) g_001c0780 = 0;
        else if (!g_001c0610[g_001c0780].aimValid && g_001c0610[1 - g_001c0780].aimValid) g_001c0780 = 1 - g_001c0780;

        if (menu) javaVoid(g_001bc040);                                      // menuButton()V
        if (back) javaVoid(g_001bc048);                                      // backButton()V
    } else {
        button(L, 0x74) = button(R, 0x74) = 0.0f; versionHold(L, R);
        for (int h = 0; h < 2; h++) {
            Controller& c = g_001c0610[h];
            c.aimValid = 0; c.active = 0; c.squeeze = 0.0f; c.trigger = 0.0f;
            hand(h).tracked = false;
        }
    }
    fn_00165bb0(f.dt);                                                       // smoothed buttons of the controller model
}

// ---------------------------------------------------------------------------------------------------------
void a984_javaFrame(FrameLocals& f) {
    f.head = {0, 1.55f, 0}; f.headRot = {0, 0, 0, 1};
    f.headValid = fn_0016538c(g_001c0460, f.T, &f.head, &f.headRot);
    float yaw = 0.0f;
    if (f.headValid) {
        const Vec3 d = rotate(f.headRot, kForward);
        yaw = atan2f(-d.x, -d.z);
        // Positional sound: places of the windows 2, 4 and 5 relative to the head, every third frame.
        if (g_001ce1f8++ > 1 && g_001bc0e0) {
            g_001ce1f8 = 0;
            const Quat inv = conj(f.headRot);
            const Vec3 a = rotate(inv, g_001c0830[2].pos - f.head), b = rotate(inv, g_001c0830[4].pos - f.head),
                       c = rotate(inv, g_001c0830[5].pos - f.head);
            fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc0e0, (double)a.x, (double)a.y, (double)a.z, (double)b.x, (double)b.y,
                                 (double)b.z, (double)c.x, (double)c.y, (double)c.z);        // onSpatial(FFFFFFFFF)V
            fn_0014456c_clearException();
        }
    }

    // ---- frame(FF)[F
    JNIEnv* env = g_001bc018;
    auto values = (jfloatArray)fn_0015eed8_callObject(env, g_001bc020, g_001bc030, (double)f.dt, (double)yaw);
    fn_0014456c_clearException();
    if (values) {
        const int n = std::min<int>(env->GetArrayLength(values), 53);
        env->GetFloatArrayRegion(values, 0, n, FR);
        for (int i = n; i < 53; i++) FR[i] = 0.0f;
        env->DeleteLocalRef(values);
    }

    // ---- solidRects()[F: 8 x 4 rectangles, then 8 pairs of visible width and height
    auto rects = (jfloatArray)fn_0015eed8_callObject(env, g_001bc020, g_001bc098);
    fn_0014456c_clearException();
    if (rects) {
        if (env->GetArrayLength(rects) >= 144) {
            float a[144];
            env->GetFloatArrayRegion(rects, 0, 144, a);
            memcpy(g_001c01e0, a, 128 * sizeof(float));
            for (int i = 0; i < 8; i++) fn_001660bc(a[128 + 2 * i], a[129 + 2 * i], i);
        }
        env->DeleteLocalRef(rects);
    }

    // ---- height of the bar below the windows; a change lays them out again
    bool changed = false;
    static const int kWindows[3] = {2, 4, 5};
    for (int i : kWindows) {
        const PanelRects& r = g_001c01e0[i];
        float bar = 0.0f;
        if (r.r[1].x0 < r.r[1].x1)
            bar = g_001c0830[i].visH - r.r[0].y1 <= 76.0f ? 64.0f : (frameFlags() & F_V57) ? 96.0f : 160.0f;
        const bool extra = r.r[2].x0 < r.r[2].x1;
        if (bar != g_001bbd6c[i] || extra != (bool)g_001ce400[i]) { g_001bbd6c[i] = bar; g_001ce400[i] = extra; changed = true; }
    }
    if (changed) fn_00160274_layoutWindows(false);

    f.scene = FR[F_SCENE];
    f.background = g_001cf178 ? 2 : (int)FR[F_BACKGROUND];                   // outside the boundary: passthrough
}
