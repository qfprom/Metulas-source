// Where the panels stand. Two functions: the anchor with dock, keyboard and strip, and the three windows.
// N = near (frame()[24] <= 0.5), F = far. All offsets are metres times the anchor scale, in the anchor's axes.
// LEFT OUT values for Rift (0x10000) and SteamVR (0x20000) are kept as comments next to each condition.
#include "part1_common.h"

static bool nearMode() { return g_001c0cc0 <= 0.5f; }
static float atLeast1(int v) { return (float)(v < 2 ? 1 : v); }

// Extra size of a window: r[2] in use -> g_001bbba8; a picture 1080 px high and at least 1900 px wide -> 1.05.
static float windowFactor(int i) {
    const Rect& x = g_001c01e0[i].r[2];
    if (x.x1 > x.x0) return g_001bbba8;
    const Panel& p = g_001c0830[i];
    return fabsf(p.visH - 1080.0f) < 4.0f && p.visW >= 1900.0f ? 1.05f : 1.0f;
}
// Half height in pixels of the bar under a window. 0 when there is none.
static float halfBar(int i, bool v57) {
    const PanelRects& r = g_001c01e0[i];
    if (!(r.r[1].x1 > r.r[1].x0)) return 0.0f;
    bool small = g_001c0830[i].visH - r.r[0].y1 <= 76.0f;
    return (small ? 64.0f : (v57 ? 96.0f : 160.0f)) * 0.5f;
}

// @0015ffe8  Offset of the dock from the anchor.
Vec3 fn_0015ffe8_dockOffset() {
    uint32_t t = themeBits();
    if ((t & F_V57) && nearMode()) {                       // v57 near: dock hangs under the main window
        const Panel& w = g_001c0830[2];
        float f = windowFactor(2);
        float bar = halfBar(2, true);
        float h = w.visH > 0 && w.pxH > 0 ? w.heightM * (w.visH / w.pxH) * 0.68f : 0.3808f;
        return {0, (f * -0.68f * w.heightM * (bar / atLeast1(w.pxH)) - 0.04f) - (f * h * 0.5f + 0.036f), -1.0716001f};
    }
    if (t & F_RIFT)  return {0, -0.49f, -0.9516f};         // LEFT OUT: Rift Core 2.0
    if (t & F_STEAM) return {0, -0.47f, -1.6592001f};      // LEFT OUT: SteamVR
    if ((t & (F_V1 | F_V57)) == F_V57) return {0, -0.49f, -1.5128001f};   // v57 far (the near values -0.415, -1.0248 are never reached here)
    if (t & F_V1) return {0, -0.46f, -1.3176001f};
    return {0, -0.49f, -1.3664f};                          // v44, v17, v50
}

static Vec3 anchorPoint(Vec3 offset) { return g_001ce158 + rotate(g_001bbccc, offset); }
// Pose that the user gave a panel by dragging, relative to the anchor.
static void userPose(const UserPose& u, Panel& p) {
    p.toPos = anchorPoint(u.pos * g_001bbba4);
    p.toRot = mul(g_001bbccc, u.rot);
    p.toScale = u.scale * g_001bbba4;
}
static void snapPanel(Panel& p) { p.pos = p.toPos; p.rot = p.toRot; p.scale = p.toScale; }

// @00160274  Main window (2), dock (1), side windows (4 left, 5 right).
void fn_00160274_layoutWindows(bool snap) {
    if (!g_001cdf03) return;
    if (fn_0016133c()) return;
    Panel* P = g_001c0830;
    const float s = g_001bbba4;
    const Quat q = g_001bbccc;
    const bool n = nearMode();

    // Two windows side by side without a main window. These offsets are not multiplied by the anchor scale.
    if ((long)g_001c0cd0 == 2 && P[2].alpha < 0.05f && P[4].alpha > 0.05f) {
        for (int i = 4; i <= 5; i++) {
            float side = i == 4 ? -1.0f : 1.0f;
            P[i].toPos = anchorPoint({side * 0.67f, -0.02f, -1.24f});
            P[i].toRot = mul(q, {0, side * -0.15931821f, 0, 0.98722726f});       // 18.33 degrees inwards
            P[i].toScale = 0.56f;
            g_001ceb28[i] = {P[i].toPos, P[i].toRot, 0.56f};
            if (snap) snapPanel(P[i]);
        }
        return;
    }

    uint32_t t = themeBits();
    float x = 0, y, dist, size;
    if (t & (F_V1 | F_RIFT | F_STEAM)) {
        size = 1.04f; dist = 1.6836001f; y = 0.04f;                              // v1
        if (t & F_RIFT)  { size = 1.02f; dist = 1.8056f; y = -0.01f; }           // LEFT OUT: Rift
        if (t & F_STEAM) { size = 1.04f; dist = 1.8056f; y = 0.11f; x = -0.114f; }   // LEFT OUT: SteamVR
    } else if (t & F_V57) {
        size = n ? 0.68f : 1.14f; dist = n ? 1.0736f : 2.196f; y = n ? -0.04f : 0.06f;
    } else {                                                                     // v44, v17, v50
        size = n ? 0.84f : 0.96f; dist = n ? 1.4396f : 1.83f; y = n ? 0.02f : 0.04f;
    }

    // ---- main window. The window moves down by half the bar, so that window and bar stay centred together.
    const float scale = size * s;
    float f = windowFactor(2);
    HomePose& h2 = g_001ceb28[2];
    h2.pos = anchorPoint({s * x, s * (y - size * f * P[2].heightM * (halfBar(2, t & F_V57) / atLeast1(P[2].pxH))), -(dist * s)});
    h2.rot = q;
    h2.scale = scale;                                                            // without f
    if (!g_001cee38[2].moved) {
        P[2].toPos = h2.pos; P[2].toRot = q; P[2].toScale = scale * f;
        if (snap) snapPanel(P[2]);
    }

    // ---- dock
    HomePose& h1 = g_001ceb28[1];
    float dockSize = (t & (F_V1 | F_V57)) == F_V57 ? (n ? 0.72f : 0.94f) : 0.78f;
    if (t & (F_RIFT | F_STEAM)) dockSize = (t & F_RIFT) ? 1.0f : 0.94f;          // LEFT OUT: Rift, SteamVR
    if ((t & F_V57) && n) {
        float hgt = P[2].visH > 0 && P[2].pxH > 0 ? P[2].heightM * (P[2].visH / P[2].pxH) : 0.56f;
        h1.pos = h2.pos + rotate(q, {0, -(s * 0.036f + scale * f * hgt * 0.5f), 0.002f});
        h1.rot = q;
    } else {
        Vec3 o = fn_0015ffe8_dockOffset();                                       // inline copy in the binary
        float tilt = atan2f(-o.y, fmaxf(-o.z, 0.1f)) * -0.55f;
        if (t & F_RIFT) tilt = -1.22f; else if (t & F_STEAM) tilt = -0.09f;      // LEFT OUT: Rift, SteamVR
        h1.pos = anchorPoint(o * s);
        h1.rot = mul(q, aboutX(tilt));
    }
    h1.scale = s * dockSize;
    P[1].toPos = h1.pos; P[1].toRot = h1.rot; P[1].toScale = h1.scale;           // the dock cannot be dragged
    if (snap) snapPanel(P[1]);

    // ---- side windows, on a circle around the anchor
    float mainW = P[2].visW > 0 && P[2].pxW > 0 ? scale * f * (P[2].visW / P[2].pxW) * P[2].widthM : scale * 1.28f;
    float r = dist * s, gap = (n ? 0.11f : 0.085f) * s;
    for (int i = 4; i <= 5; i++) {
        float g = windowFactor(i);
        float sideW = P[i].visW > 0 && P[i].pxW > 0 ? scale * g * (P[i].visW / P[i].pxW) * P[i].widthM : scale * 1.28f;
        float a = n ? atanf((gap + mainW * 0.5f) / r) + atanf(sideW * 0.5f / r)
                    : (gap + sideW * 0.5f + mainW * 0.5f) / fmaxf(r, 0.4f);
        if (i == 5) a = -a;
        float yy = s * (y - size * g * P[i].heightM * (halfBar(i, t & F_V57) / atLeast1(P[i].pxH)));
        HomePose& h = g_001ceb28[i];
        h.pos = anchorPoint({-(sinf(a) * r), yy, -(cosf(a) * r)});
        h.rot = mul(q, aboutY(a));
        h.scale = scale;
        if (g_001cee38[i].moved) userPose(g_001cee38[i], P[i]);
        else { P[i].toPos = h.pos; P[i].toRot = h.rot; P[i].toScale = scale * g; }
        if (snap) snapPanel(P[i]);
    }
}

// @00147744  New anchor (position, rotation, scale). Places keyboard (3) and strip (7) itself, the rest through
// 00160274, then sets the curve radii.
void fn_00147744_setAnchor(Vec3 pos, Quat rot, float s, bool snap) {
    Panel* P = g_001c0830;
    const uint32_t t = themeBits();
    const bool n = nearMode();
    g_001cdf03 = true;

    float size, curve;                                     // window scale, curve constant
    if (t & (F_V1 | F_RIFT | F_STEAM)) {
        size = 1.04f; curve = 1.38f;                       // v1
        if (t & (F_RIFT | F_STEAM)) { size = (t & F_STEAM) ? 1.04f : 1.02f; curve = 1.48f; }   // LEFT OUT: Rift, SteamVR
    } else if (t & F_V57) { size = n ? 0.68f : 1.14f; curve = n ? 0.88f : 1.8f; }
    else                  { size = n ? 0.84f : 0.96f; curve = n ? 1.18f : 1.5f; }
    Vec3 dock = fn_0015ffe8_dockOffset();                  // inline copy; used for the radii only

    Vec3 quick = (t & F_V57) && n ? Vec3{0, -0.35f, -0.9028f} : Vec3{0, -0.39f, -1.0004001f};
    float quickSize = (t & F_V57) && n ? 0.64f : 0.78f;
    if (t & F_RIFT)       { quick = {0, -0.27f, -0.85400003f}; quickSize = 0.74f; }            // LEFT OUT: Rift
    else if (t & F_STEAM) { quick = {0, -0.38f, -1.2688f};     quickSize = 0.72f; }            // LEFT OUT: SteamVR

    // windows that the user did not move keep their size relative to the home size
    for (int i : {2, 4, 5}) if (!g_001cee38[i].moved) {
        float k = P[i].toScale > 0.01f && g_001ceb28[i].scale > 0.01f ? P[i].toScale / g_001ceb28[i].scale : 1.0f;
        P[i].toScale = size * s * k;
    }

    g_001bbba4 = s; g_001bbccc = rot; g_001ce158 = pos;

    float tilt = atan2f(-quick.y, -quick.z) * -0.45f - 0.12f;
    g_001ceb28[3] = {anchorPoint(quick * s), mul(rot, aboutX(tilt)), quickSize * s};
    P[3].toPos = g_001ceb28[3].pos; P[3].toRot = g_001ceb28[3].rot; P[3].toScale = g_001ceb28[3].scale;
    if (g_001cee38[3].moved) userPose(g_001cee38[3], P[3]);
    if (snap) snapPanel(P[3]);

    fn_00160274_layoutWindows(snap);

    const HomePose& h1 = g_001ceb28[1];                    // strip below the dock, in the dock's axes
    g_001ceb28[7] = {h1.pos + rotate(h1.rot, {0, s * -0.115f, s * 0.045f}), h1.rot, (n ? 0.72f : 0.86f) * s};
    if (!g_001cee38[7].moved) { P[7].toPos = g_001ceb28[7].pos; P[7].toRot = g_001ceb28[7].rot; P[7].toScale = g_001ceb28[7].scale; }
    else userPose(g_001cee38[7], P[7]);
    if (snap) snapPanel(P[7]);

    P[2].curve = P[4].curve = P[5].curve = curve * 1.22f / size;
    fn_0016133c();
    P[1].curve = P[7].curve = sqrtf(dock.y * dock.y + dock.z * dock.z);
    P[3].curve = sqrtf(quick.y * quick.y + quick.z * quick.z) / quickSize;
}
// Resulting radii (times the panel's own width unit, see the strip mesh 0015fb0c):
//   windows: v44/v17/v50 1.7138 near, 1.9063 far; v57 1.5788 near, 1.9263 far; v1 1.6188
//   dock:    v44/v17/v50 1.4516; v1 1.3956; v57 far 1.5902; v57 near depends on the window height
