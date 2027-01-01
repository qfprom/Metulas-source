// fn_0014a984, part f: fading, toast, recentre, layout, home environment, refresh rate, passthrough (0014c4d8..0014d8a0).
// Complete. Compiled, not run.
#include "0014a984_frame.h"

// Exchange of two windows (part c): until Java reports the new visibility, or until g_001ce408, the alpha values are held.
//   g_001bbbbc  window that now has the content, -1 none      g_001bbbc4  window that is now empty
//   g_001bbbc0  alpha of the first one
extern float g_001bbbc8, g_001ce1fc, g_001ce200;          // last frame[24], frame[5], frame[8]
extern int32_t g_001bbbcc;                                // last theme code, -1 before the first frame
extern bool  g_001cdf1c, g_001cdf20, g_001cdf24;          // windows 2, 4, 5 were open
extern float g_001ce204, g_001ce214, g_001ce218;          // two-window layout, frame[52], frame[19]
extern int32_t g_001bbbd0;                                // environment that failed to load, -1 none
extern int32_t g_001bbbd4, g_001ce21c;                    // thumbnail: environment that waits, frames waited
extern int32_t g_001cf690[256];                           // thumbnail: tries per environment
extern double g_001c0828;                                 // time of the last refresh rate request, ms
void fn_00166564(int key);  void fn_0016668c(unsigned env);  void fn_001616d4(bool grey);  void fn_0015d590_recorder(bool on);

static void forgetMoves() { for (int i = 0; i < 8; i++) g_001cee38[i].moved = 0; }
static void anchorAgain() { fn_00147744_setAnchor(g_001ce158, g_001bbccc, g_001bbba4, false); }

static void fade(int panel, float to, float rate, float dt) {
    float& a = g_001c0830[panel].alpha;
    a = fabsf(to - a) < 0.003f ? to : a + (to - a) * ease(rate, dt);
}

static void fadesAndToast(const FrameLocals& f) {
    const float dt = f.dt;
    g_001c0830[0].alpha = FR[F_PANEL0];
    fade(1, FR[F_DOCK], 22.0f, dt);
    fade(2, FR[F_MAIN], 20.0f, dt);
    fade(3, FR[F_KEYBOARD], 24.0f, dt);
    fade(4, FR[F_PANEL4], 20.0f, dt);
    fade(5, FR[F_PANEL5], 20.0f, dt);
    fade(6, FR[F_TOAST], 22.0f, dt);
    fade(7, FR[F_BADGE], 22.0f, dt);

    // Panel 6 (toast) above the first visible window, otherwise above the dock
    const int k = g_001c0830[2].alpha > 0.05f ? 2 : g_001c0830[4].alpha > 0.05f ? 4 : g_001c0830[5].alpha > 0.05f ? 5 : 1;
    const Panel& w = g_001c0830[k];
    const float part = w.visH > 0.0f ? w.visH / (float)w.pxH : 1.0f;
    const float x = 0.0f;                                 // LEFT OUT: F_STEAM and k == 2: 0.114
    const float y = k == 1 ? 0.17f : 0.085f + part * w.heightM * 0.5f;       // LEFT OUT: F_STEAM: 0.095 instead of 0.085
    Panel& t = g_001c0830[6];
    t.scale = t.toScale = w.scale;
    t.rot = t.toRot = w.rot;
    t.pos = t.toPos = w.pos + rotate(w.rot, {x * w.scale, y * w.scale, 0.03f});               // 3 cm, not scaled

    if (g_001bbbbc >= 0) {
        const int slot = g_001bbbbc == 2 ? F_MAIN : g_001bbbbc == 4 ? F_PANEL4 : F_PANEL5;
        if (FR[slot] <= g_001bbbc0 * 0.5f && fn_00144234() <= g_001ce408) {
            g_001c0830[g_001bbbbc].alpha = g_001bbbc0;
            g_001c0830[g_001bbbc4].alpha = 0.0f;
        } else g_001bbbbc = g_001bbbc4 = -1;
    }
}

// Places a window that opens while it is not visible yet.
static void openWindow(int i, float slot, bool& open) {
    const bool now = slot > 0.5f;
    if (!now) { if (open) g_001cee38[i].moved = 0; }
    else if (!open) {
        g_001cee38[i].moved = 0;
        fn_00160274_layoutWindows(false);
        Panel& w = g_001c0830[i];
        if (w.alpha < 0.05f) {
            const Rect& r = g_001c01e0[i].r[2];
            // It starts a little larger and eases to its place: only full-size windows (about 1920 x 1080 and more).
            const float factor = r.x0 < r.x1 ? g_001bbba8 : fabsf(w.visH - 1080.0f) < 4.0f && w.visW >= 1900.0f ? 1.05f : 1.0f;
            const HomePose& home = g_001ceb28[i];
            w.scale = home.scale * factor; w.pos = home.pos; w.rot = home.rot;
        }
    }
    open = now;
}

static Vec3 level(Vec3 d) { d.y = 0; const float l = length(d); return l > 1e-6f ? d * (1.0f / l) : d; }

void a984_fadesAndLayout(FrameLocals& f) {
    fadesAndToast(f);
    f.pointerOn = FR[F_POINTER] > 0.5f && f.focused;

    Vec3 head; Quat headRot;
    // ---- panel 0 (start, loading) two metres in front of the head
    if ((FR[F_PANEL0] > 0.001f || !g_001c0c30) && fn_0016538c(g_001c0460, f.T, &head, &headRot)) {
        head.y += FR[F_HEIGHT];
        Panel& w = g_001c0830[0];
        w.pos = w.toPos = head + rotate(headRot, {0, 0, -2});
        w.rot = w.toRot = headRot;
        w.scale = w.toScale = 1.0f;
        g_001c0c30 = true;
    }

    // ---- theme change: same anchor, other layout
    const int theme = (int)((frameFlags() >> 12 & 0x3e) | (frameFlags() >> 4 & 1));
    if (g_001bbbcc >= 0 && theme != g_001bbbcc && g_001cdf03) anchorAgain();
    g_001bbbcc = theme;

    // ---- full view on or off; recentre
    bool hasAnchor = true;
    if (g_001bbbc8 >= 0.0f && FR[F_FULL_VIEW] != g_001bbbc8) {
        forgetMoves();
        hasAnchor = g_001cdf03;
        if (g_001cdf03) { anchorAgain(); hasAnchor = g_001cdf03; }
    }
    const bool recentre = FR[F_RECENTRE] != g_001ce1fc || !hasAnchor;
    if (recentre) { forgetMoves(); g_001ce208 = {0, 0, 0}; }                 // also back to the start of the home
    f.photoBefore = g_001ce200;
    g_001bbbc8 = FR[F_FULL_VIEW]; g_001ce1fc = FR[F_RECENTRE]; g_001ce200 = FR[F_PHOTO];
    if (recentre || g_001c0c31) g_001c0c31 = !fn_001662e4(f.T);              // no head pose: try again in the next frame

    // ---- the first window opens, but the user has walked or turned away from the last layout: recentre as well
    if ((FR[F_MAIN] > 0.5f || FR[F_PANEL4] > 0.5f || FR[F_PANEL5] > 0.5f) && !(g_001cdf1c || g_001cdf20 || g_001cdf24) &&
        g_001cdf03 && fn_0016538c(g_001c0460, f.T, &head, &headRot)) {
        const Vec3 a = level(rotate(headRot, kForward)), b = level(rotate(g_001bbccc, kForward));
        if (length(head - g_001ce158) > 0.75f || dot(a, b) < 0.45f) { forgetMoves(); fn_001662e4(f.T); }
    }
    openWindow(2, FR[F_MAIN], g_001cdf1c);
    openWindow(4, FR[F_PANEL4], g_001cdf20);
    openWindow(5, FR[F_PANEL5], g_001cdf24);

    // ---- other reasons to lay out again
    const float two = roundI(FR[F_MIRROR]) == 2 && g_001c0830[2].alpha < 0.05f ? (g_001c0830[4].alpha > 0.05f ? 1.0f : 0.0f) : 0.0f;
    if (g_001ce204 != two) { g_001ce204 = two; fn_00160274_layoutWindows(false); }
    if (FR[F_52] != g_001ce214) { g_001ce214 = FR[F_52]; g_001cee38[2].moved = 0; fn_00160274_layoutWindows(true); }
    if (FR[F_SCALE_CMD] != g_001ce218) {                                     // command from Java: scale of one panel
        g_001ce218 = FR[F_SCALE_CMD];
        const uint32_t i = (uint32_t)(int)FR[F_SCALE_CMD + 1];
        const float s = FR[F_SCALE_CMD + 2];
        if (i < 8 && s > 0.1f) {
            if (g_001c01e0[i].r[2].x0 < g_001c01e0[i].r[2].x1) g_001bbba8 = s;
            if (i == 2 || i == 4 || i == 5) fn_00160274_layoutWindows(false);
            else g_001c0830[i].toScale = s * g_001ceb28[i].scale;
        }
    }
}

// ---------------------------------------------------------------------------------------------------------
static void refreshRate(bool focused) {
    const float want = FR[F_REFRESH];
    if (!g_001c046e || !g_001c07f0 || !focused || !(want > 30.0f)) return;
    const double now = fn_00144234();
    if (!(fabsf(want - g_001c0820) > 1.0f) || !(now - g_001c0828 > 500.0)) return;
    float best = 0.0f, bestD = 1e9f;
    for (float hz : g_001c0808) if (fabsf(hz - want) < bestD) { bestD = fabsf(hz - want); best = hz; }
    if (best <= 0.0f) best = want;
    g_001c0828 = now;
    const XrResult r = g_001c07f0(g_001c0448, best);
    if (r < 0) { LOGW("xrRequestDisplayRefreshRateFB(%.0f) returned %d, will retry", best, r); return; }
    g_001c0820 = want;
    if (g_001c0800) {
        const auto level = (XrPerfSettingsLevelEXT)(best < 100.0f ? 50 : 75);            // SUSTAINED_HIGH, BOOST
        g_001c0800(g_001c0448, XR_PERF_SETTINGS_DOMAIN_CPU_EXT, level);
        g_001c0800(g_001c0448, XR_PERF_SETTINGS_DOMAIN_GPU_EXT, level);
    }
    float live = best;
    g_001c0824 = g_001c07f8 && g_001c07f8(g_001c0448, &live) >= 0 && live > 30.0f ? live : best;
    if (g_001bc108) {
        fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc108, (double)g_001c0824);    // onRefreshRate(F)V
        fn_0014456c_clearException();
    }
    LOGI("switched display refresh rate to %.0f Hz (live=%.0f Hz, requested=%.0f Hz)", best, g_001c0824, want);
}

void a984_environmentAndPassthrough(FrameLocals& f) {
    const bool home = f.background == 0;
    const int e = (int)FR[F_ENV];
    const auto rise = [&] { g_001bbbb0 = fminf(f.dt / 0.35f + g_001bbbb0, 1.0f); };
    if (!home || e < 0 || e > 255) rise();
    else if (g_001bbb94 == e && (g_001cf380.ready || g_001bbbd0 == e)) rise();
    else if (g_001bbb94 < 0 || !g_001cf380.ready || g_001bbbb0 <= 0.001f || f.scene <= 0.01f) {      // invisible: change it
        fn_0013c774_unloadEnvironment(&g_001cf380);
        g_001bbbd0 = -1;
        g_001bbb94 = e;
        if (!fn_00137e30_loadEnvironment(&g_001cf380, fn_00148cc0_envName(e).c_str(), 0)) {
            LOGE("environment %d failed to load; falling back to default", e);
            g_001bbbd0 = e != 1 && fn_00137e30_loadEnvironment(&g_001cf380, "desert", 0) ? -1 : e;
        }
        g_001c0c58 = 0.0;                                                    // the app time starts again
        g_001bbbb0 = 0.0f;
        g_001ce208 = {0, 0, 0};
    } else g_001bbbb0 = fmaxf(g_001bbbb0 + f.dt * -4.0f, 0.0f);              // fade the old one out first

    f.sky = 0;
    if (home) {
        const uint32_t flags = frameFlags();
        if (!(flags & F_FREE_TELEPORT)) g_001ce208 = {0, 0, 0};
        if (flags & F_V57) {
            f.sky = flags >> 8 & 7;
            if (f.sky == 7) fn_00166564(flags >> 12 & 1);
        }
    } else g_001ce208 = {0, 0, 0};

    // ---- picture of an environment for the menu, 14 frames after the request; at most two tries each
    const uint32_t t = (uint32_t)(int)FR[F_ENV_THUMB];
    if (t < 256 && g_001cf690[t] < 2) {
        if (g_001bbbd4 == (int)t) {
            if (g_001ce21c++ > 13) { g_001ce21c = 0; g_001cf690[t]++; fn_0016668c(t); }
        } else { g_001ce21c = 1; g_001bbbd4 = (int)t; }
    } else { g_001bbbd4 = -1; g_001ce21c = 0; }

    refreshRate(f.focused);

    // ---- passthrough
    if (g_001c0469 && g_001c0788 && g_001c0790) {
        const bool want = f.background == 2, grey = FR[F_GREY_PASSTHROUGH] > 0.5f;
        if (g_001c0798 == want) { if (want) fn_001616d4(grey); }
        else if (want) {
            const XrResult r1 = g_001c07b0(g_001c0788), r2 = g_001c07d0(g_001c0790);     // Start, LayerResume
            if (r1 >= 0 && r2 >= 0) { g_001c0798 = true; g_001c07e8 = -1; fn_001616d4(grey); }
            else { LOGW("setPassthrough(true) deferred: r1=%d r2=%d", r1, r2); g_001c0798 = false; }
        } else {
            g_001c07d8(g_001c0790);                                          // LayerPause
            g_001c07b8(g_001c0788);                                          // Pause
            g_001c0798 = false; g_001c07e8 = -1;
        }
    }
    fn_0015d590_recorder(FR[F_RECORD] > 0.5f);
}
