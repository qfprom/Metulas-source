// 00131f08: work of the menu for one frame. Called by xrSyncActions (part 1) with the time since the last call.
// The stages are in frame_*.cpp; the addresses in the comments are Ghidra addresses.
#include "frame_update.h"
#include "vec_math.h"
#include <cstring>

// @001320c4  Button that opens the menu.
static void menuButton(const FrameContext& f) {
    if (!g_0019a709 || !g_0019a3c0 || !f.getBoolean || !g_0019a4f8.menu) return;
    XrActionStateBoolean state{XR_TYPE_ACTION_STATE_BOOLEAN};
    XrActionStateGetInfo info{XR_TYPE_ACTION_STATE_GET_INFO, nullptr, g_0019a4f8.menu, XR_NULL_PATH};
    if (f.getBoolean(g_0019a3c0, &info, &state) < 0 || !state.isActive) return;
    const bool down = state.currentState == 1;
    g_0019a610[0].menu = down ? 1.0f : 0.0f;
    if (down && !g_0019a770 && !g_001a4414 && g_0019a750) fn_00151594_toggleMenu(f.time);
    g_0019a770 = down;
}

// @001321b8  Opening animation and the way of the panels to their targets.
static void animate(FrameContext& f) {
    float target = 0.0f, rate = 22.0f;
    f.open = false;
    if (g_0019a760) {
        f.open = g_0019a750;
        if (f.open) { target = 1.0f; rate = 18.0f; }
    }
    const float shown = g_0019a764 + (1.0f - expf(-f.dt * rate)) * (target - g_0019a764);
    g_0019a764 = fabsf(target - shown) < 0.004f ? target : shown;

    const float kPose = 1.0f - expf(f.dt * -16.0f), kShown = 1.0f - expf(f.dt * -20.0f);
    for (int i = 1; i <= 6; ++i) {
        Panel& p = g_0019aae8[i];
        const float want = f.open ? p.targetShown : 0.0f;
        p.pos = lerp(p.pos, p.targetPos, kPose);
        p.rot = nlerp(p.rot, p.targetRot, kPose);
        p.shown = fabsf(want - p.shown) < 0.003f ? want : p.shown + kShown * (want - p.shown);
        p.scale += kPose * (p.targetScale - p.scale);
    }
}

// @001323ec  Panel 6, the strip, sits above the first shown panel of: main window, left, right, dock.
static void placeStrip() {
    int n = 1;
    if (g_0019aae8[2].shown > 0.05f) n = 2;
    else if (g_0019aae8[4].shown > 0.05f) n = 4;
    else if (g_0019aae8[5].shown > 0.05f) n = 5;
    const Panel& p = g_0019aae8[n];
    Panel& strip = g_0019aae8[6];
    const float used = p.usedH > 0.0f ? p.usedH / (float)p.texH : 1.0f;
    const float up = n == 1 ? 0.17f : used * p.heightM * 0.5f + 0.085f;
    strip.scale = strip.targetScale = p.scale;
    strip.rot = strip.targetRot = p.rot;
    strip.pos = strip.targetPos = p.pos + rotate(p.rot, {0.0f, up * p.scale, 0.02f});     // the 0.02 m are not scaled
}

// @00132c84, @00137344  Copy of the scene windows for the thread that draws.
static void publishScene() {
    {
        std::lock_guard<std::mutex> lock(g_0019d7dc.lock);
        memcpy(&g_0019d7dc.state, &g_0019b7a8, sizeof(SceneState));
    }
    g_0019d7dc.valid.store(g_0019b7a8.valid != 0, std::memory_order_release);
}

// @00133310  B on the right controller = "back" in the app, message type 4 without data.
static void backButton(const FrameContext& f) {
    const bool down = g_0019a610[1].button2 > 0.5f;
    if (down && f.open && !g_0019a771) fn_00130308_sendMessage(4, nullptr, 0);      // inline in the binary
    g_0019a771 = down;
}

// @001333c4  The hand whose trigger was pulled points; otherwise the other hand takes over when this one is lost.
static void choosePointingHand() {
    const ControllerInput& l = g_0019a610[0];
    const ControllerInput& r = g_0019a610[1];
    if (r.trigger > 0.55f) g_0019b70c = 1;
    else if (l.trigger > 0.55f) g_0019b70c = 0;
    else if (!g_0019a610[g_0019b70c].aimValid && g_0019a610[1 - g_0019b70c].aimValid) g_0019b70c = 1 - g_0019b70c;
}

// @00137374  Sticks and A / X for the app. Nothing is sent while a panel is moved; one message with zeros ends it.
static void sendPad() {
    const ControllerInput& l = g_0019a610[0];
    const ControllerInput& r = g_0019a610[1];
    PadMessage m{};
    m.buttons = (r.button1 > 0.5f ? 1 : 0) | (l.button1 > 0.5f ? 2 : 0);
    m.hand = (uint8_t)g_0019b70c;
    const bool active = g_0019b69c.panel < 0 &&
                        (m.buttons || fabsf(l.stickX) > 0.1f || fabsf(l.stickY) > 0.1f || fabsf(r.stickX) > 0.1f ||
                         fabsf(r.stickY) > 0.1f);
    if (active) {
        m.leftX = l.stickX; m.leftY = l.stickY; m.rightX = r.stickX; m.rightY = r.stickY;
    } else {
        m.buttons = 0;
    }
    if (active || g_001a4428) fn_00130308_sendMessage(0x12, &m, sizeof m);
    g_001a4428 = active;
}

void fn_00131f08_frameUpdate(float dt, XrTime time) {
    FrameContext f{};
    f.dt = dt;
    f.time = time;
    f.panel = -1;

    // @00131f3c  requests from libmetulas_xr.so
    if (g_001a4418.exchange(false) && g_0019a750) fn_00151594_toggleMenu(time);
    if (g_001a4414) {
        const bool open = g_0019a760;
        if (g_001a4424 != open) { g_001a4424 = open; g_001a4528(open); }
    }
    fn_0012e6d8_updateBareHands(dt, time);

    f.getBoolean = realFunction<PFN_xrGetActionStateBoolean>("xrGetActionStateBoolean");
    f.getFloat = realFunction<PFN_xrGetActionStateFloat>("xrGetActionStateFloat");
    f.locateSpace = realFunction<PFN_xrLocateSpace>("xrLocateSpace");

    menuButton(f);
    animate(f);
    if (g_0019b69c.panel < 0 && g_001a4420.exchange(false)) fn_0014f204_layoutPanels(false);    // @001323b4
    placeStrip();

    if (!f.open && !(g_0019a764 > 0.01f)) {     // @00132c4c  closed
        g_0019b710.visible = 0;
        g_0019a772 = false;
        g_0019b710.cursorAlpha = 0.0f;
        g_0019b69c.panel = -1;
        g_0019b7a8.valid = 0;
        g_0019b7a8.count = 0;
        publishScene();
        return;
    }
    if (!g_0019a772) fn_00143314_placeMenu(time);

    stageReadControllers(f);
    stageControllerHands(dt);
    backButton(f);
    choosePointingHand();

    f.oldSceneCount = g_0019b7a8.count;
    g_0019b7a8.valid = 0;
    g_0019b7a8.count = 0;
    if (sceneMode()) stageReadScene(f);

    // @00134698
    const ControllerInput& c = g_0019a610[g_0019b70c];
    f.stickY = fabsf(c.stickY) > 0.12f ? c.stickY : 0.0f;
    f.pressed = c.trigger > 0.6f;
    stageRequests(f);
    g_0019b710.visible = c.aimValid && !g_0019a7b8;
    g_0019b710.trigger = c.trigger;
    g_0019b710.hit = 0;
    g_0019b710.pressed = f.pressed;

    if (g_0019b69c.panel < 0) {
        if (c.aimValid) stagePointAtPanels(f);      // without a pose the cursor keeps its alpha, and g_001a442c its value
    } else if (g_0019b710.trigger < 0.4f || !c.aimValid) {
        stageReleasePanel();
    } else {
        stageMovePanel(f);
    }

    // @00137300
    const bool grabbed = g_0019b69c.panel >= 0;
    PointerMessage m{grabbed ? -1 : f.panel, f.x, f.y, (uint8_t)f.pressed, grabbed ? 0.0f : f.stickY, dt};
    publishScene();
    sendPad();
    fn_00130308_sendMessage(3, &m, sizeof m);
}
