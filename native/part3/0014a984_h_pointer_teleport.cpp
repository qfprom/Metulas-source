// fn_0014a984, part h: ray of the pointer hand, boundary, Java pointer(), teleport (0014d8a0..0014e398, 001518c8..00151cd4,
// 00152860..00152e..., 001561xx..001565xx). Complete. Compiled, not run.
#include "0014a984_frame.h"

extern float   g_001ce220;                 // visibility of the cursor 0..1
extern float   g_001ce224;                 // smoothed trigger 0..1
extern int32_t g_001bbbd8;                 // what the cursor was on: panel, -4 mirror, -3 held mirror, 1000+ SteamVR window, -2 nothing
extern Vec3    g_001bbc90;  extern Quat g_001bbcdc;        // smoothed cursor: place and rotation of the surface
extern Quat    g_001bbcec;                 // rotation of the mirror
extern float   g_001bbbdc;                 // distance of the held mirror along the ray
extern int32_t g_001bbbe0;                 // panel of the press anchor, -1 none
extern float   g_001ce228, g_001ce22c;     // press anchor in pixels
extern XrSession g_001ce448;  extern XrSpace g_001ce450;   // stage space and the session it belongs to
extern Vec3    g_001cf1cc;  extern float g_001cf1d8;       // stage origin in the room space: place, yaw
extern bool    g_001cdf40;                 // last value sent with setDirectTouch
extern bool    g_001cdf44, g_001cdf48;     // teleport: target is valid; arc is long enough to draw
extern Vec3    g_001ce4fc;                 // teleport: target, without the offset g_001ce208
extern float   g_001ce28c;                 // teleport: floor height there
extern Vec3    g_001bbcc0;                 // teleport: normal there
extern Vec3    g_001cf200[28];  extern float g_001ce824[28];       // teleport: points of the arc, length up to each point
bool fn_001690d4(float dt, float x, float y, float z, uint8_t headValid, int hand, bool uiBusy, bool controllers);

static bool insideAny(const PanelRects& p, float x, float y) {
    for (const Rect& r : p.r) if (r.x0 < r.x1 && x >= r.x0 && x <= r.x1 && y >= r.y0 && y <= r.y1) return true;
    return false;
}

void a984_ray(FrameLocals& f) {
    // ---- mirror
    f.mirrorRaw = FR[F_WEB_VIDEO] < 0.5f && f.scene > 0.5f && f.background == 0 ? roundI(FR[F_MIRROR]) : 0;
    f.mirror = f.mirrorRaw;
    if (f.mirror == 1 && (roundI(FR[F_FACE_BITS]) & 0x20)) f.mirror = 0;
    // The binary reads the head pose again here (phone: 001811a0, a branch that this function never takes).
    f.head = {0, 1.55f, 0}; f.headRot = {0, 0, 0, 1};
    f.headValid = fn_0016538c(g_001c0460, f.T, &f.head, &f.headRot);
    if (f.mirror > 0 && f.headValid) fn_00166c08(f.dt, f.head, f.headRot, f.mirror, g_001cdf03, g_001ce158, g_001bbccc);
    else if (f.mirror == 0) g_001cdf25 = 0;

    // ---- ray
    const int side = (int)g_001c0780;
    Controller& c = g_001c0610[side];
    f.pc = &c;
    f.hitPanel = -1; f.px = f.py = 0.0f; f.mirrorHit = 0; f.mirrorDist = 1.5f;
    f.p = {}; f.p.surface = {0, 0, 0, 1};
    f.rayDir = rotate(c.aimRot, kForward);
    const bool quickHand = (frameFlags() & F_FAST_HANDS) && freeHand(side);

    if (!(f.focused && (f.pointerOn || f.mirror > 0)) || !c.aimValid) {
        g_001ce220 = 0.0f; g_001bbbd8 = -2; g_001bbbe0 = -1;
        return;
    }
    const Vec3 o = c.aimPos, d = f.rayDir;
    float nearest = 1e9f, angle = 0.0f; Vec3 at = {0, 0, 0};
    const bool held = g_001cdf25 & 1;

    if (f.pointerOn && !held) {
        static const int kOrder[6] = {7, 2, 1, 3, 4, 5};                     // @00122648
        for (int i : kOrder) {
            if (!(g_001c0830[i].alpha > 0.25f)) continue;
            if (g_001c10c0 && !(i < 8 && (1u << i & 0xb1))) continue;        // LEFT OUT: SteamVR windows are shown: only 0, 4, 5, 7
            float t, x, y, a = 0; Vec3 p;
            if (!fn_0016726c(o, d, &g_001c0830[i], &t, &x, &y, &p, &a)) continue;
            if (!insideAny(g_001c01e0[i], x, y)) continue;                   // transparent parts let the ray through
            if (t < nearest) { nearest = t; f.hitPanel = i; f.px = x; f.py = y; at = p; angle = a; }
        }
        // LEFT OUT: 00167ca8 (SteamVR windows, both controllers, app time, trigger > 0.6). A window that is nearer than
        //   the panels replaces them; its index, u, v and rotation (last 16 bytes of WindowHit) are then used below.
        //   Without g_001c10c0 it returns no hit.
    }
    if (f.focused && f.mirror > 0) {
        float t = 0; Vec3 p = {0, 0, 0};
        f.mirrorHit = fn_001687ac(o, d, &t, &p);
        if (f.mirrorHit && !held && nearest <= t) f.mirrorHit = 0;
        else if (f.mirrorHit) { f.mirrorDist = t; at = p; f.hitPanel = -1; }
    }

    if (f.pointerOn || f.mirrorHit || held) {
        PointerDraw& p = f.p;
        const float trigger = freeHand(side) ? fmaxf(hand(side).pinch, c.trigger) : c.trigger;
        const float want = fmaxf(fminf((trigger - 0.03f) / 0.57f, 1.0f), 0.0f);
        g_001ce224 += ease(want > g_001ce224 ? 28.0f : 22.0f, f.dt) * (want - g_001ce224);
        p.active = 1;
        p.start = o;
        p.hit = held || f.hitPanel >= 0 || f.mirrorHit;
        p.pressed = c.trigger > 0.6f;
        p.press = g_001ce224;
        if (held) at = o + d * g_001bbbdc;
        else if (!p.hit) at = o + d * 0.3f;

        if (p.hit) {
            const Quat surface = f.hitPanel >= 0 ? mul(g_001c0830[f.hitPanel].rot, aboutY(angle)) : g_001bbcec;
            const int what = held ? -3 : f.mirrorHit ? -4 : f.hitPanel;
            if (what != g_001bbbd8 || g_001ce220 < 0.05f) { g_001bbc90 = at; g_001bbcdc = surface; }
            else {                                                           // same surface: smooth
                const float k = ease(quickHand ? 92.0f : 48.0f, f.dt);
                g_001bbc90 = g_001bbc90 + (at - g_001bbc90) * k;
                g_001bbcdc = fn_0013bf08(g_001bbcdc, surface, k);
            }
            g_001ce220 = fminf(g_001ce220 + f.dt * 15.0f, 1.0f);
            g_001bbbd8 = what;
            p.end = g_001bbc90;
        } else {                                                             // the cursor fades out where it was
            g_001ce220 = fmaxf(g_001ce220 - f.dt * 16.0f, 0.0f);
            p.end = g_001ce220 > 0.01f ? g_001bbc90 : at;
            if (g_001ce220 <= 0.01f) g_001bbbd8 = -2;
        }
        p.surface = g_001bbcdc;
        p.cursorAlpha = g_001ce220;
    }

    // ---- press anchor: a click stays at its first pixel until the ray has moved more than 36 pixels
    if (f.hitPanel >= 0 && c.trigger > 0.25f) {
        if (g_001bbbe0 == f.hitPanel && hypotf(f.px - g_001ce228, f.py - g_001ce22c) <= 36.0f) { f.px = g_001ce228; f.py = g_001ce22c; }
        else { g_001ce228 = f.px; g_001ce22c = f.py; g_001bbbe0 = f.hitPanel; }
    } else g_001bbbe0 = -1;
}

// ---------------------------------------------------------------------------------------------------------
// moving, resizing: state at the start of this step
void a984_boundaryAndPointer(FrameLocals& f, bool moving, bool resizing) {
    // ---- origin of the stage in the room space
    if (g_001ce448 != g_001c0448) {
        g_001ce448 = g_001c0448;
        g_001ce450 = XR_NULL_HANDLE;
        XrReferenceSpaceCreateInfo ci = {XR_TYPE_REFERENCE_SPACE_CREATE_INFO, nullptr, XR_REFERENCE_SPACE_TYPE_STAGE, {{0, 0, 0, 1}, {0, 0, 0}}};
        if (g_001c0448 == XR_NULL_HANDLE || xrCreateReferenceSpace(g_001c0448, &ci, &g_001ce450) < 0) g_001ce450 = XR_NULL_HANDLE;
    }
    Vec3 origin; Quat turn;
    if (g_001ce450 != XR_NULL_HANDLE && fn_0016538c(g_001ce450, f.T, &origin, &turn)) {
        const Vec3 d = rotate(turn, kForward);
        std::lock_guard<std::mutex> lock(g_001cf090);
        g_001cf1cc = origin;
        g_001cf1d8 = atan2f(-d.x, -d.z);
    }

    // ---- boundary; true: it has used the trigger
    Vec3 head; Quat headRot;
    const bool valid = fn_0016538c(g_001c0460, f.T, &head, &headRot);
    if (!valid) head = g_001bbd50;
    const bool busy = f.hitPanel >= 0 || g_001bbc00 >= 0 || f.touching || g_001cdf39 || FR[F_WEB_VIDEO] > 0.5f;
    const bool used = fn_001690d4(f.dt, head.x, head.y, head.z, valid, (int)g_001c0780, busy, true);

    if (g_001bc110 && g_001cdf40 != f.touching) {
        g_001cdf40 = f.touching;
        fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc110, (int)f.touching);           // setDirectTouch(Z)V
        fn_0014456c_clearException();
    }
    if ((frameFlags() & F_BIT20) && !moving && !resizing) { f.p.active = 0; f.p.cursorAlpha = 0.0f; }        // no pointer, no cursor

    // ---- pointer(IFFZF)I
    const int panel = moving || resizing ? -1 : f.hitPanel;                  // LEFT OUT: a SteamVR window gives its own panel and pixel
    f.answer = 0;
    if (FR[F_WEB_VIDEO] <= 0.5f) {
        const float stick = f.touching || moving || resizing ? 0.0f : f.pc->stickY;
        f.answer = (uint32_t)fn_00148c50_callInt(g_001bc018, g_001bc020, g_001bc038, panel, (double)f.px, (double)f.py,
                                                 (int)(f.pressed && !used), (double)stick);
    }
    fn_0014456c_clearException();
}

// ---------------------------------------------------------------------------------------------------------
// Curve of the teleport: 8.8 .. 13.6 m/s, gravity 9.8, steps of 0.042 s
static void throwArc(const Controller& c) {
    const Vec3 d = rotate(c.aimRot, kForward);
    const float speed = 8.8f + 4.8f * fmaxf(d.y, 0.0f);
    Vec3 a = c.aimPos, points[50];
    points[0] = a;
    int n = 1;
    bool stopped = false;
    float vy = d.y * speed;
    g_001cdf44 = false; g_001cdf41 = true;
    g_001bbcc0 = {0, 1, 0};
    for (; n < 50; n++) {
        const Vec3 b = {a.x + d.x * speed * 0.042f, a.y + vy * 0.042f - 0.0086436f, a.z + d.z * speed * 0.042f};
        const Vec3 wa = a + g_001ce208, wb = b + g_001ce208;                 // space of the environment
        float tWall = 2.0f, tFloor = 2.0f;
        Vec3 wallHit = {0, 0, 0}, wallN = {0, 1, 0}, floorHit = {0, 0, 0}, floorN = {0, 1, 0};
        const bool wall = fn_00137af0_hitWall(wa, wb, &g_001cf380, &tWall, &wallHit, &wallN);
        bool floor = false;
        if (g_001cf380.floors.empty()) {                                     // no floor mesh: the plane y = 0 inside a circle
            if (wb.y <= 0.0f && wa.y > 0.0f) {
                tFloor = wa.y / fmaxf(wa.y - wb.y, 0.0001f);
                floorHit = {wa.x + tFloor * (wb.x - wa.x), 0.0f, wa.z + tFloor * (wb.z - wa.z)};
                floor = hypotf(floorHit.x, floorHit.z) <= fminf(g_001cf380.radius * 0.4f, 18.0f);
            }
        } else if (wb.y <= wa.y + 0.02f) floor = fn_001377fc_hitFloor(wa, wb, &g_001cf380, &tFloor, &floorHit, &floorN);

        if (wall && !(floor && tFloor <= tWall)) {                           // the wall comes first: no target
            g_001bbcc0 = wallN; g_001ce4fc = wallHit - g_001ce208; g_001cdf44 = false; stopped = true;
        } else if (floor) {
            g_001bbcc0 = floorN; g_001ce28c = floorHit.y; g_001ce4fc = floorHit - g_001ce208;
            g_001cdf44 = hypotf(floorHit.x, floorHit.z) <= 28.0f && fabsf(floorHit.y - g_001ce208.y) <= 2.2f;
            stopped = true;
        } else if (wb.y < -2.2f) {                                           // fell out of the home
            g_001bbcc0 = {0, 1, 0}; g_001ce4fc = b; g_001cdf44 = false; stopped = true;
        }
        if (stopped) { points[n++] = g_001ce4fc; break; }
        points[n] = b; a = b; vy += -0.4116f;
    }
    if (!stopped) { g_001bbcc0 = {0, 1, 0}; g_001ce4fc = points[49]; g_001cdf44 = false; }

    // ---- 28 points at equal distances for 001784e4
    float sum[50] = {0};
    for (int i = 1; i < n; i++) sum[i] = sum[i - 1] + length(points[i] - points[i - 1]);
    const int last = n - 1;
    const float total = sum[last];
    g_001cdf48 = total > 0.05f;
    if (!g_001cdf48) return;
    int i = 0;
    for (int s = 0; s < 28; s++) {
        const float want = total * (float)s / 27.0f;
        while (i + 1 < last && sum[i + 1] < want) i++;
        const int j = std::min(i + 1, last);
        const float t = fmaxf(fminf((want - sum[i]) / fmaxf(sum[j] - sum[i], 1e-5f), 1.0f), 0.0f);
        g_001ce824[s] = want;
        g_001cf200[s] = points[i] + (points[j] - points[i]) * t;
    }
}

void a984_teleport(FrameLocals& f) {
    const uint32_t flags = frameFlags();
    const float haptics = clamp01(FR[F_HAPTICS]);
    g_001ce288 = fmaxf(g_001ce288 + f.dt / -0.18f, 0.0f);

    const bool allowed = f.background == 0 && (flags & F_FREE_TELEPORT) && f.scene > 0.5f && FR[F_WEB_VIDEO] < 0.5f && f.focused &&
                         g_001bbc00 < 0 && !g_001cdf39 && !f.touching && !(g_001cdf25 & 1) && g_001cf0b8 <= 1;
    if (allowed) {
        const bool overPanel = f.hitPanel >= 0;
        for (int h = 0; h < 2; h++) {
            const Controller& c = g_001c0610[h];
            if (!c.aimValid) continue;
            const bool owner = h == (int)g_001c0780;
            const bool blocked = (flags & F_BIT20) || (owner && overPanel);  // over a panel the stick scrolls
            const bool stick = c.stickY > 0.65f && fabsf(c.stickX) < 0.65f && !blocked && (!(flags & F_BIT19) || owner);
            const bool pinch = freeHand(h) && rotate(c.aimRot, kForward).y < -0.22f && !overPanel && hand(h).pinching && f.mirrorHit == 0;
            if (stick || pinch) { throwArc(c); return; }
        }
    }
    if (!g_001cdf41) return;
    if (allowed && g_001cdf44) {                                             // let go over a valid place
        g_001ce288 = 1.0f;
        g_001ce208.x += g_001ce4fc.x - f.head.x;
        g_001ce208.y  = fmaxf(fminf(g_001ce28c, 3.5f), -2.0f);
        g_001ce208.z += g_001ce4fc.z - f.head.z;
        if (g_001bc100) {
            fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc100, 4);     // onMirrorEvent(4): teleport sound
            fn_0014456c_clearException();
        }
        if (haptics > 0.01f) fn_00168e28(haptics * 0.28f, g_001c0780, 18000000);
    }
    g_001cdf41 = g_001cdf44 = g_001cdf48 = false;
}
