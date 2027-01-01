// Part of 00131f08: a panel that is moved with the trigger, 00134aac .. 00135240 and 00136508 .. 00137300.
// Panel 1 (dock) moves the whole layout. The others move alone; 2, 4 and 5 can change places.
#include "frame_update.h"
#include "vec_math.h"
#include <utility>

static PanelPose drawnPose(const Panel& p) { return {p.pos, p.rot, p.scale}; }
static void setDrawn(Panel& p, const PanelPose& q) { p.pos = q.pos; p.rot = q.rot; p.scale = q.scale; }
static void setTarget(Panel& p, const PanelPose& q) { p.targetPos = q.pos; p.targetRot = q.rot; p.targetScale = q.scale; }

// @00134c44  The trigger was let go or the controller is lost.
void stageReleasePanel() {
    PanelGrab& g = g_0019b69c;
    Panel& p = g_0019aae8[g.panel];
    if (g.snapPanel >= 0) {
        // the app keeps the order of the windows
        int pair[2] = {g.panel, g.snapPanel};
        fn_00130308_sendMessage(7, pair, sizeof pair);

        Panel& other = g_0019aae8[g.snapPanel];
        const PanelPose otherPose = drawnPose(other);
        const bool otherShown = other.shown > 0.5f;
        // The drawn poses change places with the contents, so nothing jumps.
        setDrawn(other, drawnPose(p));
        setTarget(other, g.snapPose);
        if (otherShown) {
            setDrawn(p, otherPose);
            setTarget(p, g.origin);
            std::swap(g_0019b3e0[g.panel], g_0019b3e0[g.snapPanel]);
        } else {                    // the place was empty: the moved panel keeps its normal place
            setDrawn(p, g_0019b300[g.panel]);
            setTarget(p, g_0019b300[g.panel]);
            g_0019b3e0[g.panel].active = 0;
            g_0019b3e0[g.snapPanel].active = 0;
        }
    } else {
        const PanelPose& home = g_0019b300[g.panel];
        if (g.panel != 1 && g.panel != 3 && length(p.pos - home.pos) < home.scale * 0.16f) {
            setTarget(p, home);     // near its normal place: back to it
            g_0019b3e0[g.panel].active = 0;
        } else if (g.panel != 1) {
            const LayoutAnchor& a = g_0019a774;
            const float anchorScale = fmaxf(a.scale, 0.1f);
            PanelCustomPose& c = g_0019b3e0[g.panel];
            setTarget(p, drawnPose(p));
            c.active = 1;
            c.local.pos = rotate(conj(a.rot), p.pos - a.pos) * (1.0f / anchorScale);
            c.local.rot = mul(conj(a.rot), p.rot);
            c.local.scale = p.scale / anchorScale;
        }
    }
    g.panel = g.snapPanel = g.pointPanel = -1;
}

// @00135340  Distance and height of the dock in the layout of each menu version, and its scale. The same numbers are in
// 0014f204 (part 5).
struct DockPlace { float scale, z, y; };
static DockPlace dockPlace() {
    switch (g_0019a798) {
        case 6: return {0.94f, -1.6592001f, -0.47f};
        case 5: return {1.0f, -0.9516f, -0.49f};
        case 3: case 4: return {0.78f, -1.3176001f, -0.46f};
        case 1: break;
        default: return {0.78f, -1.3664f, -0.49f};
    }
    if (g_0019a794) return {0.94f, -1.5128001f, -0.49f};

    // @00137470  the dock stands below the main window, whose height depends on its picture
    const Panel& main = g_0019aae8[2];
    const PanelHitRects& rects = g_0019b4dc[2];
    float s = 0.68f;
    if (main.usedW >= 1900.0f && !(rects.r[2][2] > rects.r[2][0]) && fabsf(main.usedH - 1080.0f) < 4.0f) s = 0.714f;
    float height = 0.56f;
    if (main.usedH > 0.0f && main.texH > 0) height = main.usedH / (float)main.texH * main.heightM;
    float bottom = -0.04f;
    if (rects.r[1][2] > rects.r[1][0]) {
        const float rows = main.usedH - rects.r[0][3] > 76.0f ? -48.0f : -32.0f;
        bottom = main.heightM * (rows / (float)(main.texH > 0 ? main.texH : 1)) * s - 0.04f;
    }
    return {0.72f, -1.0716001f, bottom - (s * height * 0.5f + 0.036f)};
}

// @00136e68  The layout turns around the head so that the grabbed point of the dock stays on the ray.
static void moveLayout(const PanelGrab& g, const Panel& p, Vec3 head) {
    const DockPlace dock = dockPlace();
    const Quat tilt = aboutX(fn_00150658_dockTilt() * 0.5f);
    const float normal = fmaxf(-dock.z, 0.1f);
    Vec3 pos = g.point - rotate(p.rot, g.localPoint * p.scale);
    Quat turn;
    float ratio;
    for (int i = 0;; ++i) {
        const float dx = pos.x - head.x, dz = pos.z - head.z;
        const float distance = sqrtf(dx * dx + dz * dz);
        turn = aboutY(distance > 0.0001f ? atan2f(-dx, -dz) * 0.5f : 0.0f);
        ratio = clampf(distance / normal, 0.4f, 1.65f);
        if (i == 2) break;
        pos = g.point - rotate(mul(turn, tilt), g.localPoint * (dock.scale * ratio));
    }
    const float up = clampf(pos.y - head.y - dock.y * ratio, -0.9f, 0.9f);
    fn_0014ee2c_setLayoutAnchor({head.x, head.y + up, head.z}, turn, ratio, true);
}

// @00136b20  Looks for a place to change with. While a panel hovers over another one, that one already flies to the old
// place of the moved panel.
static void findSnap(PanelGrab& g, Vec3 pos) {
    int best = -1;
    float bestDistance = 1e9f;
    PanelPose bestPose;
    for (int n : {2, 4, 5}) {       // written out three times in the binary
        if (n == g.panel) continue;
        const Panel& q = g_0019aae8[n];
        PanelPose place = g_0019b300[n];
        if (n == g.snapPanel) place = g.snapPose;
        else if (q.shown > 0.5f) place = {q.targetPos, q.targetRot, q.targetScale};
        const float used = q.usedW > 0.0f ? q.usedW / (float)q.texW : 1.0f;
        const float radius = place.scale * (used * ((n == g.snapPanel ? 0.85f : 0.65f) * q.widthM));
        const float d = length(pos - place.pos);
        if (d < radius && d < bestDistance) { best = n; bestDistance = d; bestPose = place; }
    }
    if (best == g.snapPanel) return;
    if (g.snapPanel >= 0 && g_0019aae8[g.snapPanel].shown > 0.5f) setTarget(g_0019aae8[g.snapPanel], g.snapPose);
    g.snapPanel = best;
    if (best < 0) return;
    g.snapPose = bestPose;
    if (g_0019aae8[best].shown > 0.5f) setTarget(g_0019aae8[best], g.origin);
}

// @00136508  One panel: it faces the head and keeps the size it seemed to have.
static void moveOnePanel(PanelGrab& g, Panel& p, Vec3 head) {
    const bool keyboard = g.panel == 3;
    const float maxScale = keyboard ? 0.9f : 1.85f, minScale = keyboard ? 0.28f : 0.32f;
    const float minDistance = keyboard ? 0.36f : 0.48f;
    const float maxDistance = fminf(maxScale / fmaxf(g.scalePerMetre, 0.05f), keyboard ? 1.8f : 2.6f);

    PanelPose out;
    out.pos = g.point - rotate(p.rot, g.localPoint * p.scale);
    for (int i = 0; i < 3; ++i) {
        const Vec3 away = out.pos - head;
        float d = length(away);
        if (d < minDistance && d > 0.0001f) {
            out.pos = head + away * (minDistance / d);
            d = minDistance;
        } else if (d > maxDistance && d > 0.0001f) {
            out.pos = head + away * (maxDistance / d);
            d = maxDistance;
        }
        Vec3 n = head - out.pos;
        const float len = length(n);
        n = len > 1e-6f ? n * (1.0f / len) : Vec3{0.0f, 1.0f, 0.0f};
        out.rot = mul(aboutY(atan2f(n.x, n.z) * 0.5f), aboutX(asinf(fmaxf(fminf(n.y, 1.0f), -1.0f)) * -0.5f));
        out.scale = fmaxf(fminf(g.scalePerMetre * d, maxScale), minScale);
        out.pos = g.point - rotate(out.rot, g.localPoint * out.scale);
    }
    setDrawn(p, out);
    setTarget(p, out);
    if (g.panel == 2 || g.panel == 4 || g.panel == 5) findSnap(g, out.pos);
}

void stageMovePanel(FrameContext& f) {
    PanelGrab& g = g_0019b69c;
    Panel& p = g_0019aae8[g.panel];
    Pointer& ptr = g_0019b710;
    const ControllerInput& c = g_0019a610[g_0019b70c];
    const Vec3 dir = rotate(c.aimRot, {0.0f, 0.0f, -1.0f});

    // @00134b9c  the stick pulls and pushes; its value is used without dead zone, and per frame
    const float nearest = g.panel == 1 ? 0.32f : g.panel == 3 ? 0.3f : 0.38f;
    const float farthest = g.panel == 1 ? 2.15f : g.panel == 3 ? 1.85f : 2.65f;
    g.distance = clampf(g.distance + c.stickY * 0.022f, nearest, farthest);
    const Vec3 end = c.aimPos + dir * g.distance;
    if (g.pointPanel != g.panel) {
        g.pointPanel = g.panel;
        g.point = end;
    }
    g.point = lerp(g.point, end, 1.0f - expf(f.dt * -12.0f));

    if (f.locateSpace && g_0019a4e0 && g_0019a4d8) {
        XrSpaceLocation loc{XR_TYPE_SPACE_LOCATION};
        if (f.locateSpace(g_0019a4e0, g_0019a4d8, f.time, &loc) >= 0 &&
            (loc.locationFlags & XR_SPACE_LOCATION_POSITION_VALID_BIT)) {
            const Vec3 head = {loc.pose.position.x, loc.pose.position.y, loc.pose.position.z};
            if (g.panel == 1) moveLayout(g, p, head);
            else moveOnePanel(g, p, head);
        }
    }

    // @00137200  the cursor sticks to the grabbed point
    ptr.start = c.aimPos;
    ptr.end = ptr.cursor = p.pos + rotate(p.rot, g.localPoint * p.scale);
    ptr.hit = 1;
    ptr.cursorValid = 1;
    ptr.cursorAlpha = 1.0f;
}
