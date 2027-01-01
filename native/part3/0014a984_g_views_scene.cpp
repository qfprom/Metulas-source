// fn_0014a984, part g: eye views, hands near panels, avatar, intro, world scale, field of view, performance, resolution
// (00152f00..00153470, 00153ac0..00154900). Complete. Not run.
#include "0014a984_frame.h"

extern bool     g_001cdf49;                // g_001bbdf8 is filled
extern bool     g_001cefe0;                // still background: g_001cef88 is filled
extern uint8_t  g_001cf030;  extern bool g_001cf070;       // still background: upload wanted; still is ready
extern int32_t  g_001ce290;                // counts frames to the next update of g_001cef88
extern float    g_001ce294;                // goes to 1 while frame[45] > 0.5
extern int32_t  g_001ce298;                // last step of the intro avatar
extern bool     g_001cdf4c, g_001cdf4d;    // intro scene: started; was loaded
extern float    g_001bbc24;                // smoothed world scale
extern uint32_t g_001c0c48;                // last frame[50]
extern double   g_001ce428;                // time of the last half-rate frame, ms

void fn_0016ce70(float dt, const Quat& head, bool headValid, int64_t time);
void fn_0016f230();
void fn_00170cdc(float dt);  void fn_00171028();
bool fn_00171634(MetaAvatar*, unsigned id);
void fn_00172070(Vec3 head, Quat headRot, float dt, MetaAvatar*, int stage, bool first);
void fn_00172cc0(Vec3 head, Quat headRot, float dt, double time, MetaAvatar*);
void fn_001746a8(Vec3 head, Quat headRot, float dt, float roomAlpha, float farPlane);
float fn_0017529c(float a, float zoom);
void  fn_001752f4(float a, float zoom, float expMax, float base, float* amp, float* exponent);

void a984_views(FrameLocals& f) {
    for (XrView& v : f.view) v = {XR_TYPE_VIEW};
    XrViewLocateInfo info = {XR_TYPE_VIEW_LOCATE_INFO, nullptr, XR_VIEW_CONFIGURATION_TYPE_PRIMARY_STEREO, f.T, g_001c0458};
    XrViewState state = {XR_TYPE_VIEW_STATE};
    uint32_t count = 0;
    const XrResult r = xrLocateViews(g_001c0448, &info, &state, 2, &count, f.view);
    f.viewFlags = state.viewStateFlags;
    if (r >= 0 && count >= 2 && (state.viewStateFlags & XR_VIEW_STATE_ORIENTATION_VALID_BIT)) {
        g_001bbdf8[0] = f.view[0]; g_001bbdf8[1] = f.view[1];
        g_001cdf49 = true;
    } else if (g_001cdf49) { f.view[0] = g_001bbdf8[0]; f.view[1] = g_001bbdf8[1]; }
    else for (int e = 0; e < 2; e++) {
        f.view[e].pose = {{0, 0, 0, 1}, {e ? 0.032f : -0.032f, 1.55f, 0}};
        f.view[e].fov = {-0.78f, 0.78f, 0.78f, -0.78f};
    }
    g_001bbd50 = (V(f.view[0].pose.position) + V(f.view[1].pose.position)) * 0.5f;
    g_001bbd5c = Q(f.view[0].pose.orientation);

    // ---- still background: eye positions and tangents relative to the head, every 24th frame or at once when needed
    {
        std::lock_guard<std::mutex> lock(g_001cef58);
        f.gridWanted = g_001cef80;
        if (g_001cef80 || !g_001cefe0 || (!g_001cf070 && !g_001cf030 && ++g_001ce290 % 24 == 0)) {
            XrView v[2] = {{XR_TYPE_VIEW}, {XR_TYPE_VIEW}};
            XrViewLocateInfo inHead = info; inHead.space = g_001c0460;
            XrViewState s = {XR_TYPE_VIEW_STATE};
            uint32_t n = 0;
            if (xrLocateViews(g_001c0448, &inHead, &s, 2, &n, v) >= 0 && n >= 2 && (s.viewStateFlags & XR_VIEW_STATE_ORIENTATION_VALID_BIT)) {
                for (int e = 0; e < 2; e++) {
                    float* o = g_001cef88 + 11 * e;
                    o[0] = tanf(v[e].fov.angleLeft); o[1] = tanf(v[e].fov.angleRight);
                    o[2] = tanf(v[e].fov.angleUp);   o[3] = tanf(v[e].fov.angleDown);
                    memcpy(o + 4, &v[e].pose, sizeof(XrPosef));              // rotation, position
                }
                g_001cefe0 = true;
            }
        }
    }
    const bool tracked = g_001cefe0 && (state.viewStateFlags & XR_VIEW_STATE_ORIENTATION_TRACKED_BIT);
    const Quat ref = {g_001cef88[4], g_001cef88[5], g_001cef88[6], g_001cef88[7]};
    fn_0016ce70(f.dt, mul(g_001bbd5c, conj(ref)), tracked, f.T);
    fn_0016f230();                                                           // video layers in panels (its SteamVR half is LEFT OUT in part 2)
}

// ---------------------------------------------------------------------------------------------------------
// Is a joint of this hand, seen from the head, in front of a panel or at most 14 cm behind it?
static bool handNearPanel(int h, Vec3 mid) {
    static const int kJoints[4] = {0, 1, 10, 12}, kPanels[5] = {2, 4, 5, 1, 3};              // @0010e490, @00122974
    for (int j : kJoints) {
        Vec3 d = g_001c30f8[h].jointPos[j] - mid;
        const float dist = length(d);
        if (!(dist >= 0.05f && dist <= 2.2f)) continue;
        d = d * (1.0f / dist);
        for (int i : kPanels) {
            const Panel& w = g_001c0830[i];
            if (!(w.alpha >= 0.25f)) continue;
            const Quat inv = conj(w.rot);
            const Vec3 rd = rotate(inv, d), ro = rotate(inv, mid - w.pos);
            if (!(rd.z < -0.0001f)) continue;
            const float t = -ro.z / rd.z;
            if (!(t > 0.05f && dist <= t + 0.14f)) continue;
            const float vw = w.visW > 0 ? w.visW : (float)w.pxW, vh = w.visH > 0 ? w.visH : (float)w.pxH;
            if (fabsf(ro.x + t * rd.x) <= w.scale * w.widthM * (vw / (float)w.pxW) * 0.5f + 0.055f &&
                fabsf(ro.y + t * rd.y) <= w.scale * w.heightM * (vh / (float)w.pxH) * 0.5f + 0.055f) return true;
        }
    }
    return false;
}

void a984_sceneState(FrameLocals& f) {
    f.passthroughOn = f.background == 2 && g_001c0798;
    const int handMode = roundI(FR[F_51]);
    f.handAlpha = handMode == 0 ? fminf(fmaxf(f.scene, f.passthroughOn ? 1.0f : 0.0f) * 1.5f, 1.0f) : 1.0f;

    const Vec3 mid = g_001bbd50;
    Vec3 midUp = mid; midUp.y += f.lift;
    if (FR[F_HANDS] <= 0.5f || !f.passthroughOn) g_001ce420[0] = g_001ce420[1] = 0.0f;
    else for (int h = 0; h < 2; h++) g_001ce420[h] += f.k12 * ((freeHand(h) && handNearPanel(h, midUp) ? 1.0f : 0.0f) - g_001ce420[h]);

    f.env = f.background != 0 || f.webVideo ? 0.0f : f.scene * g_001bbbb0;
    if (f.env > 0.001f) fn_0013ae54_updateEnvironment(g_001c0c58, &g_001cf380);
    if (g_001bbb94 == 11) fn_00170cdc(f.dt);
    g_001ce294 += ease(10.0f, f.dt) * ((FR[45] > 0.5f ? 1.0f : 0.0f) - g_001ce294);
    f.farPlane = fmaxf(fminf(g_001cf380.radius * 1.2f, 80000.0f), 600.0f);

    // ---- avatar and intro
    const float intro = FR[F_INTRO];
    f.introScene = intro >= 9.5f;
    f.introStep = f.introScene ? 0 : (int)intro;
    if (!f.introScene && f.introStep < 1) fn_00171028();                     // portrait for the menu
    const Quat headRot = g_001bbd5c;
    if (f.introScene) {
        if (!g_001cdf4d) { g_001cdf4d = true; fn_00137e30_loadEnvironment(&g_001cf508, "entity01", 0x100); }
        if (!g_001cdf4c) {                                                   // placed under the head, in its direction
            Vec3 d = rotate(headRot, kForward); d.y = 0;
            const float l = length(d);
            if (l < 0.001f) d = {0, 0, -1}; else d = d * (1.0f / l);
            g_001ce29c[0] = mid.x; g_001ce29c[1] = mid.z;
            g_001ce2a4 = atan2f(-d.x, -d.z);
        }
        if (g_001cf508.ready) fn_0013ae54_updateEnvironment(fmax(fmin((double)(intro - 10.0f), 18.44), 0.0), &g_001cf508);
    } else if (f.introStep >= 1) {
        fn_00171634(&g_001cea28, 29);
        fn_00172070(midUp, headRot, f.dt, &g_001cea28, f.introStep, g_001ce298 == 0);
    } else if (f.focused) {
        const bool ownBody = f.mirrorRaw > 0 && (roundI(FR[F_FACE_BITS]) & 0x10);
        if ((f.env > 0.001f || f.mirror == 2) && (f.mirror > 0 || ownBody)) {
            fn_00171634(&g_001cea28, std::max(std::min(roundI(FR[F_AVATAR]), 31), 0));
            fn_00172cc0(mid, headRot, f.dt, g_001c0c58, &g_001cea28);
            if (f.mirror > 0) fn_001746a8(mid, headRot, f.dt, f.env, f.farPlane);            // picture in the glass
        }
    }
    g_001cdf4c = f.introScene;
    g_001ce298 = f.introStep;

    // ---- panel 0 stays fixed to the head
    if (FR[F_PANEL0] > 0.001f) {
        Panel& w = g_001c0830[0];
        w.pos = w.toPos = midUp + rotate(headRot, {0, 0, -2});
        w.rot = w.toRot = headRot;
        w.scale = w.toScale = 1.0f;
        g_001c0c30 = true;
    }

    // ---- world scale; the shift keeps the user at the same place in the world
    const float want = FR[F_WORLD_SCALE] <= 0.05f ? 1.0f : fmaxf(fminf(FR[F_WORLD_SCALE], 10.0f), 0.1f);
    if (g_001bbc24 != want) {
        const float old = g_001bbc24;
        g_001bbc24 = fabsf(want - old) < 0.002f ? want : old + ease(9.0f, f.dt) * (want - old);
        const float d = 1.0f / old - 1.0f / g_001bbc24;
        g_001ce2a8[0] += d * mid.x; g_001ce2a8[1] += d * mid.z;
        if (g_001bbc24 == 1.0f) g_001ce2a8[0] = g_001ce2a8[1] = 0.0f;
    }
    f.worldScale = g_001bbc24;
}

// ---------------------------------------------------------------------------------------------------------
void a984_renderSettings(FrameLocals& f) {
    const uint32_t bits = (uint32_t)(int)FR[F_RENDER_FLAGS];

    // ---- field of view: bits 6 and 7: 1 only the angles of the projection layer, 2 warp pass
    f.fovMode = bits >> 6 & 3;
    f.fov = FR[F_FOV] > 0.1f ? fmaxf(fminf(FR[F_FOV], f.fovMode == 1 ? 1.0f : 1.5f), 0.5f) : 1.0f;
    f.warp = f.fovMode == 2 && !f.webVideo && fabsf(f.fov - 1.0f) > 0.005f;
    f.wx = f.wy = 0.85f; f.kx = 0.0f; f.ex = 1.65f; f.ky = 0.0f; f.ey = 2.0f; f.base = 0.0f;
    if (f.warp) {
        const XrFovf &a = f.view[0].fov, &b = f.view[1].fov;                 // largest half angles of both eyes
        f.wx = fmaxf(fmaxf(fmaxf(fabsf(a.angleLeft), fabsf(a.angleRight)), fmaxf(fabsf(b.angleLeft), fabsf(b.angleRight))), 0.1f);
        f.wy = fmaxf(fmaxf(fmaxf(fabsf(a.angleUp), fabsf(a.angleDown)), fmaxf(fabsf(b.angleUp), fabsf(b.angleDown))), 0.1f);
        f.base = fn_0017529c(f.wx, f.fov);
        fn_001752f4(f.wx, f.fov, 1.65f, f.base, &f.kx, &f.ex);
        fn_001752f4(f.wy, f.fov, 2.0f, f.base, &f.ky, &f.ey);
    }

    // ---- performance level: bit 3 fast, bit 4 saving
    if (g_001c0c48 != bits && g_001c0800 && g_001c0448) {
        g_001c0c48 = bits;
        g_001c0800(g_001c0448, XR_PERF_SETTINGS_DOMAIN_GPU_EXT, (XrPerfSettingsLevelEXT)(bits & 0x10 ? 25 : bits & 8 ? 75 : 50));
        g_001c0800(g_001c0448, XR_PERF_SETTINGS_DOMAIN_CPU_EXT, (XrPerfSettingsLevelEXT)(bits & 0x10 ? 25 : 50));
    }
    if (bits & 0x10) {                                                       // half the frame rate
        const double now = fn_00144234();
        if (g_001ce428 > 0.0) {
            const double budget = 2000.0 / (double)fmaxf(g_001c0824, 60.0f), spent = now - g_001ce428;
            if (spent < budget - 1.5) usleep((useconds_t)(int)fmin((budget - spent) * 1000.0, 18000.0));
        }
        g_001ce428 = fn_00144234();
    }

    // ---- resolution: frame[49] is a factor for the number of pixels
    const float res = FR[F_RESOLUTION] <= 0.1f ? 1.0f : fmaxf(fminf(FR[F_RESOLUTION], 2.0f), 0.2f);
    f.side = sqrtf(res);
    if (g_001c0c34 > 0x27f && g_001c0c38 > 0x27f) {
        const float want = f.side <= 1.03f ? 1.0f : fminf(f.side, 1.42f);    // larger swapchains only above 1
        if (fabsf(want - g_001c0c3c) > 0.04f) { g_001c0c3c = want; g_001c0c40 = fn_00144234() + 350.0; }
        if (g_001c0c40 > 0.0 && g_001c0c40 <= fn_00144234()) {
            g_001c0c40 = 0.0;
            const uint32_t limitW = g_001c0530[0].maxImageRectWidth, limitH = g_001c0530[0].maxImageRectHeight;
            const auto size = [](float wanted, uint32_t limit, uint32_t most) {
                const uint32_t m = limit ? std::min(limit, most) : most;
                return std::max(std::min((uint32_t)lroundf(wanted), m) & 0xff0u, 0x280u);
            };
            const int w = (int)size(g_001c0c3c * (float)g_001c0c34, limitW, 0xa00);
            const int h = (int)size(g_001c0c3c * (float)g_001c0c38, limitH, 0xa80);
            if (w != g_001c04a0[0].w || h != g_001c04a0[0].h) {
                g_001c0c32 = true;                                           // built at the start of the next frame
                for (int e = 0; e < 2; e++) { g_001c04a0[e].w = w; g_001c04a0[e].h = h; }
                LOGI("SteamVR Res Multiplier %.0f%% -> eye swapchain %ux%u", (double)(res * 100.0f), w, h);
            }
        }
    }
}
