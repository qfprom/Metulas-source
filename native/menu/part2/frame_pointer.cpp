// Part of 00131f08: requests of the app (001346f8 .. 00134a74) and the ray while no panel is moved (00134de0 .. 00136508).
#include "frame_update.h"
#include "vec_math.h"

static const Vec3 kForward = {0.0f, 0.0f, -1.0f};

static bool locateHead(const FrameContext& f, XrSpaceLocation* loc) {
    if (!f.locateSpace || !g_0019a4e0 || !g_0019a4d8) return false;
    *loc = {XR_TYPE_SPACE_LOCATION};
    return f.locateSpace(g_0019a4e0, g_0019a4d8, f.time, loc) >= 0;
}

// @001346f8  Vibration, and the grab of a panel that the app asks for when its title bar is pressed.
void stageRequests(FrameContext& f) {
    const uint32_t request = g_0019b708.exchange(0);
    const int hand = g_0019b70c;
    const ControllerInput& c = g_0019a610[hand];
    if (g_0019a79c > 0.01f) {
        if (request & 4) fn_00151704_vibrate(g_0019a79c * 0.38f, hand, 20000000);
        else if (request & 2) fn_00151704_vibrate(g_0019a79c * 0.32f, hand, 16000000);
        else if (request & 1) fn_00151704_vibrate(g_0019a79c * 0.14f, hand, 10000000);
    }
    const int panel = (request >> 8) & 0xff;
    PanelGrab& g = g_0019b69c;
    if (!(request & 4) || panel < 1 || panel > 6 || g.panel >= 0 || !c.aimValid || !(c.trigger > 0.4f)) return;

    float distance, x, y;
    Vec3 hit;
    if (!fn_0014d500_hitPanel(c.aimPos, rotate(c.aimRot, kForward), panel, &distance, &x, &y, &hit)) return;
    const Panel& p = g_0019aae8[panel];
    g.point = hit;
    g.distance = distance;
    g.panel = panel;
    g.snapPanel = -1;
    g.pointPanel = panel;
    g.origin = {p.pos, p.rot, p.scale};
    g.localPoint = rotate(conj(p.rot), hit - p.pos) * (1.0f / fmaxf(p.scale, 0.05f));

    Vec3 head = g_0019a774.pos;
    XrSpaceLocation loc;
    if (locateHead(f, &loc)) head = {loc.pose.position.x, loc.pose.position.y, loc.pose.position.z};   // flags not tested
    g.scalePerMetre = p.scale / fmaxf(length(p.pos - head), 0.25f);
}

// @001361f8  Ray against the windows of the SteamVR style menu; one that is nearer than `best` takes the pointer.
static void pointAtScene(FrameContext& f, Vec3 pos, Vec3 dir, float best) {
    if (!g_0019b7a8.valid) {
        g_0018f4b0 = -1;
        g_001a442c = f.pressed;
        return;
    }
    SceneHit hit;
    hit.quad = -1;
    // while the trigger is down only the window where it went down gets the pointer
    if (f.pressed && g_0018f4b0 >= 0) hit = fn_00151b88_hitScene(pos, dir, g_0018f4b0);
    if (hit.quad < 0) {
        g_0018f4b0 = -1;
        hit = fn_00151b88_hitScene(pos, dir, -1);
        if (f.pressed && !g_001a442c && hit.quad >= 0) g_0018f4b0 = g_0019b7a8.quads[hit.quad].id;
    }
    g_001a442c = f.pressed;
    if (hit.quad < 0 || !(hit.distance < best)) return;

    const SceneQuad& q = g_0019b7a8.quads[hit.quad];
    Vec2 size = g_0019b7a8.atlasSize;
    f.panel = 0x40;
    if (q.surface >= 1) {
        f.panel = q.surface - 1;
        size = {(float)g_0019aae8[f.panel].texW, (float)g_0019aae8[f.panel].texH};
    }
    f.x = (q.u0 + hit.u * (q.u1 - q.u0)) * size.x;
    f.y = (q.v0 + hit.v * (q.v1 - q.v0)) * size.y;
    g_0019b710.hit = 1;
    g_0019b710.end = hit.pos;
}

void stagePointAtPanels(FrameContext& f) {
    const ControllerInput& c = g_0019a610[g_0019b70c];
    Pointer& ptr = g_0019b710;
    const Vec3 dir = rotate(c.aimRot, kForward);
    ptr.start = c.aimPos;
    ptr.end = c.aimPos + dir * 0.3f;

    // @00134eac .. 001357d0  nearest panel; the keyboard is tested first
    float best = 1e9f;
    static const int kOrder[5] = {3, 1, 2, 4, 5};       // written out five times in the binary
    for (int n : kOrder) {
        if (n <= 3 && sceneMode()) continue;            // these three are windows of the scene there
        if (!(g_0019aae8[n].shown > 0.25f)) continue;
        float distance, x, y;
        Vec3 hit;
        if (!fn_0014d500_hitPanel(c.aimPos, dir, n, &distance, &x, &y, &hit)) continue;
        if (!fn_0014d9a0_insideHitRects(x, y, n) || !(distance < best)) continue;
        best = distance;
        f.panel = n;
        f.x = x;
        f.y = y;
        ptr.hit = 1;
        ptr.end = hit;
    }

    stageSceneGrab();
    pointAtScene(f, c.aimPos, dir, best);

    if (!ptr.hit) {             // @00136388
        ptr.cursorAlpha = fmaxf(ptr.cursorAlpha + f.dt * -16.0f, 0.0f);
        if (ptr.cursorAlpha <= 0.01f) {
            ptr.cursorValid = 0;
            ptr.cursorPanel = -2;
        }
        return;
    }
    // @00136370  the cursor follows smoothly on one panel and jumps to another one
    if (f.panel == ptr.cursorPanel && ptr.cursorAlpha >= 0.05f && ptr.cursorValid) {
        ptr.cursor = lerp(ptr.cursor, ptr.end, 1.0f - expf(f.dt * -48.0f));
    } else {
        ptr.cursor = ptr.end;
        ptr.cursorValid = 1;
    }
    ptr.cursorPanel = f.panel;
    ptr.cursorAlpha = g_0019a7b8 ? 0.0f : fminf(f.dt * 15.0f + ptr.cursorAlpha, 1.0f);
}
