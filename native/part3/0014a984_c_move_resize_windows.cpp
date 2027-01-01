// fn_0014a984, part c: v57 window frame (glow, grab), resizing a window, moving a window, exchanging two windows, and the
// start of a move or a resize from the answer of Java pointer().
// Complete. Compiled, not run.
#include "0014a984_frame.h"

// ---- v57 window frame (drawn by 0017ac08)
struct FrameHit {                          // references for 00168ccc, see part2/0016133c_panel_layout_helpers.cpp
    float *outerW, *outerH, *halfW, *halfH, *nearest, *nearX, *nearY;
    int   *grabbed, *hit;                  // both < 0: the ray is on nothing else
    PointerDraw* pointer;
    Quat  *rot;
};
void fn_00168ccc(float x, float y, Vec3 rayEnd, FrameHit* f, bool mayGrab, Vec3 rayStart, float press);
extern float g_001ce248, g_001ce24c;       // place of the glow
extern float g_001ce250, g_001ce254;       // glow when near, glow when held

// ---- resize
extern int32_t g_001bbc0c;                 // moving side: +1 right, -1 left
extern int32_t g_001ce268, g_001ce26c;     // last size that was sent to Java
extern Vec3    g_001ce270;                 // fixed upper corner
extern double  g_001ce410;                 // time of the last resizeWindow()

// ---- move
extern bool    g_001cdf3c;                 // moved by a tracked hand (pinch), not by a ray
extern float   g_001bbc10;                 // distance of the grab point along the ray
extern float   g_001bbc14;                 // scale per metre of distance from the head
extern float   g_001bbc18;                 // scale at the start
extern int32_t g_001bbc1c;                 // hand that moves it; -2 = ray on the v57 frame
extern int32_t g_001bbc20;                 // panel that g_001ce4f0 belongs to, -1 none
extern Vec3    g_001ce4f0;                 // smoothed grab point
extern Vec3    g_001ce27c;                 // grab point in panel space, divided by the scale

static HomePose target(const Panel& w) { return {w.toPos, w.toRot, w.toScale}; }
static void setTarget(Panel& w, const HomePose& h) { w.toPos = h.pos; w.toRot = h.rot; w.toScale = h.scale; }

// Pointer while a window is held: pressed, no cursor dot (cursorAlpha 0).
static void holdPointer(PointerDraw& p, Vec3 start, Vec3 end, Quat surface) {
    p.active = 1; p.start = start; p.end = end; p.hit = 1; p.pressed = 1; p.surface = surface;
    p.press = 1.0f; p.cursorAlpha = 0.0f; p.direct = 0; p.nearness = 0.0f;
}

// ---------------------------------------------------------------------------------------------------------
// @0014f5xx, 0014fcc0..0014ff38, 001514c4..00151658  After direct touch, before the mirror.
void a984_frameHover(FrameLocals& f) {
    // LEFT OUT: F_RIFT: g_001ce2bc (rate 1 / 0.1 s) and g_001ce2e0 (rate 1 / 0.05 s) go to 1 while r[1] or r[2] of the dock is
    //   used, g_001bbc64 = clamp(r[2].x0 / 1440, 0.06, 0.94). Without the bit both are set to 0 here.
    g_001cdf2b = false;
    const float held = g_001cdf2c ? 1.0f : 0.0f;
    float glow = 0.0f;

    const bool sideWindow = (unsigned)f.hitPanel < 8 && (1u << f.hitPanel & 0xb0);        // on 4, 5 or 7: no frame
    Vec3 centre; Quat rot; float outerW, outerH, halfW, halfH;
    if (f.pointerOn && !(g_001cdf25 & 1) && !sideWindow && fn_00168ab4(&centre, &rot, &outerW, &outerH, &halfW, &halfH)) {
        float nearest = 1e9f, nearX = g_001ce248, nearY = g_001ce24c;
        int steamWindow = -1;                                                 // LEFT OUT: hit window of 00167ca8
        FrameHit hit = {&outerW, &outerH, &halfW, &halfH, &nearest, &nearX, &nearY, &f.hitPanel, &steamWindow, &f.p, &rot};
        const Quat inv = conj(rot);
        const Controller& c = *f.pc;
        if (c.aimValid) {
            const Vec3 d = rotate(c.aimRot, kForward), n = rotate(rot, kBack);
            const float dn = dot(d, n);
            if (fabsf(dn) > 0.0001f) {
                const float t = dot(n, centre - c.aimPos) / dn;
                if (t > 0.05f && t < 2.2f) {
                    const Vec3 e = c.aimPos + d * t, l = rotate(inv, e - centre);
                    fn_00168ccc(l.x, l.y, e, &hit, true, c.aimPos, fmaxf(c.trigger, c.squeeze));
                }
            }
        }
        for (int h = 0; h < 2; h++) {                                         // a finger near the frame only makes it glow
            Vec3 tip;
            if (usesRealHand(h)) tip = g_001c30f8[h].jointPos[10];
            else if (g_001c0610[h].active && g_001cdf80[h]) tip = fn_001689bc(h, 10);
            else continue;
            const Vec3 l = rotate(inv, tip - centre);
            if (fabsf(l.z) < 0.14f) fn_00168ccc(l.x, l.y, tip, &hit, false, tip, 0.0f);
        }
        if (g_001c0830[4].alpha <= 0.08f && g_001c0830[5].alpha <= 0.08f && nearest < 0.095f) {
            const float k = fminf(f.dt * 22.0f, 1.0f);
            g_001ce248 += k * (nearX - g_001ce248);
            g_001ce24c += k * (nearY - g_001ce24c);
            glow = fmaxf(fminf(1.0f - nearest / 0.095f, 1.0f), 0.0f);
        }
    }
    g_001ce250 += fminf(f.dt * (glow > g_001ce250 ? 12.0f : 9.0f), 1.0f) * (glow - g_001ce250);
    g_001ce254 += fminf(f.dt * 10.0f, 1.0f) * (held - g_001ce254);
}

// ---------------------------------------------------------------------------------------------------------
// @00150364..00150640
void a984_resizeWindow(FrameLocals& f) {
    if (!g_001cdf39) return;
    Panel& w = g_001c0830[g_001bbc08];
    const Controller& c = *f.pc;
    if (c.trigger < 0.4f || !c.aimValid) {                                    // let go
        g_001cdf39 = false;
        g_001ce418 = g_001c0c58 + 0.8;
        w.toScale = w.scale;
        return;
    }
    // ray against the plane of the window through the fixed corner
    const Vec3 d = rotate(c.aimRot, kForward), n = rotate(w.rot, kBack);
    const float dn = dot(d, n);
    if (!(fabsf(dn) > 0.0001f)) return;
    const float t = dot(n, g_001ce270 - c.aimPos) / dn;
    if (!(t > 0.0f)) return;
    const Vec3 e = c.aimPos + d * t;
    const Vec3 q = rotate(conj(w.rot), e - g_001ce270);
    const float metresPerPixel = w.scale * (w.widthM / (float)w.pxW);
    const int width  = (int)fmaxf(fminf(q.x * (float)g_001bbc0c / metresPerPixel, (float)w.pxW), 900.0f);
    const int height = (int)fmaxf(fminf(-q.y / metresPerPixel, (float)w.pxH), 720.0f);
    if ((abs(width - g_001ce268) > 5 || abs(height - g_001ce26c) > 5) && g_001c0c58 - g_001ce410 > 0.05) {
        g_001ce410 = g_001c0c58;
        g_001ce268 = width; g_001ce26c = height;
        fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc0c8, g_001bbc08, width, height);      // resizeWindow(III)V
        fn_0014456c_clearException();                                        // the new size comes back through solidRects()
    }
    g_001ce418 = g_001c0c58 + 0.8;
    fn_00168e98(&w);                                                         // keep the corner in its place
    holdPointer(f.p, c.aimPos, e, w.rot);
}

// ---------------------------------------------------------------------------------------------------------
// Release of a moved window, @00150710..001509f0
static void releaseWindow() {
    const int i = g_001bbc00, j = g_001bbc04;
    Panel& w = g_001c0830[i];
    if (j < 0) {
        if (i != 1) {                                                        // the dock moved the whole layout: nothing to store
            const HomePose& home = g_001ceb28[i];
            if (i == 3 || i == 7 || home.scale * 0.28f <= length(w.pos - home.pos)) {
                const HomePose at = {w.pos, w.rot, w.scale};
                setTarget(w, at);
                fn_00168f84(i, &at);                                         // remember it relative to the anchor
            } else {                                                         // near its home place: snap back
                setTarget(w, home);
                g_001cee38[i].moved = 0;
            }
        }
    } else {                                                                 // exchange with window j
        Panel& o = g_001c0830[j];
        const HomePose a = {w.pos, w.rot, w.scale}, b = {o.pos, o.rot, o.scale};
        const float otherAlpha = o.alpha;
        fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc090, i, j);      // swapWindows(II)V
        fn_0014456c_clearException();
        std::swap(w.visW, o.visW);
        std::swap(w.visH, o.visH);
        std::swap(w.tex, o.tex);
        o.pos = a.pos; o.rot = a.rot; o.scale = a.scale;                     // the content in the hand now belongs to j
        setTarget(o, g_001ce5f8);
        if (otherAlpha <= 0.5f) {                                            // j was not visible: i is empty afterwards
            g_001bbbbc = j; g_001bbbc4 = i;
            const HomePose& home = g_001ceb28[i];
            w.pos = home.pos; w.rot = home.rot; w.scale = home.scale;
            setTarget(w, home);
            g_001cee38[i].moved = 0;
            g_001cee38[j].moved = 0;
            g_001bbbc0 = fmaxf(w.alpha, 0.01f);
            g_001ce408 = fn_00144234() + 700.0;                              // until Java reports the new visibility
            o.alpha = g_001bbbc0;
            w.alpha = 0.0f;
        } else {
            w.pos = b.pos; w.rot = b.rot; w.scale = b.scale;
            setTarget(w, g_001ce5d8);
            std::swap(g_001cee38[i], g_001cee38[j]);
        }
    }
    g_001cdf3c = false;
    g_001bbc00 = g_001bbc04 = -1;
    g_001bbc1c = g_001bbc20 = -1;
}

// Which window lies under the moved one (2, 4, 5 only)? @001564xx..00156c3c
static void findPartner(int i, Vec3 centre, Vec3 head) {
    Vec3 look = centre - head;
    const float dist = length(look);
    if (dist > 1e-6f) look = look * (1.0f / dist);
    int best = -1; float bestD = 1e9f; HomePose bestPose = {};
    static const int kWindows[3] = {2, 4, 5};
    for (int j : kWindows) {
        if (j == i) continue;
        const Panel& o = g_001c0830[j];
        // the partner of the last frame has already moved away: use the place it had
        const HomePose at = g_001bbc04 == j ? g_001ce5f8 : o.alpha > 0.5f ? target(o) : g_001ceb28[j];
        const float part = o.visW > 0.0f ? o.visW / (float)o.pxW : 1.0f;
        const float reach = j == 2 ? (g_001bbc04 == 2 ? 1.0856f : 0.8496f) : (g_001bbc04 == j ? 0.92f : 0.72f);    // hysteresis
        Vec3 v = at.pos - head;
        const float along = dot(look, v);
        float off = 1e9f;                                                    // distance from the line of sight
        if (along > 0.0f && fabsf(dist - length(v)) < 0.95f) off = length(v - look * along);
        off = fminf(off, length(centre - at.pos));
        if (off < at.scale * part * reach * o.widthM && off < bestD) { best = j; bestD = off; bestPose = at; }
    }
    if (best == g_001bbc04) return;
    if (g_001bbc04 >= 0 && g_001c0830[g_001bbc04].alpha > 0.5f) setTarget(g_001c0830[g_001bbc04], g_001ce5f8);     // back to its place
    g_001bbc04 = best;
    if (best >= 0) {
        g_001ce5f8 = bestPose;
        if (g_001c0830[best].alpha > 0.5f) setTarget(g_001c0830[best], g_001ce5d8);      // moves to the start place of i
    }
}

// @00150668..001518c0
void a984_moveWindow(FrameLocals& f) {
    if (g_001bbc00 < 0) return;
    const int i = g_001bbc00;
    Panel& w = g_001c0830[i];
    Controller& c = *f.pc;
    const bool handIndex = g_001bbc1c >= 0 && g_001bbc1c <= 1;
    const bool byHand = g_001cdf3c && handIndex;

    bool held;
    if (byHand) held = freeHand(g_001bbc1c) && (hand(g_001bbc1c).pinching || g_001cdf29);
    else if (g_001cdf3c) held = false;
    else {
        held = !(c.trigger < 0.4f);
        if (!held && g_001cdf2c) held = !(c.squeeze < 0.4f);                 // the v57 frame can also be held with the grip
        held = held && c.aimValid;
    }
    if (!held) { releaseWindow(); return; }

    const Vec3 from = byHand ? hand(g_001bbc1c).pinchPoint : c.aimPos;
    const Vec3 d = rotate(c.aimRot, kForward);
    const float stick = !byHand && fabsf(c.stickY) > 0.12f ? c.stickY : 0.0f;
    const float farthest = i == 3 ? 2.1f : i == 1 ? 2.4f : 2.9f;
    g_001bbc10 = fmaxf(fminf(g_001bbc10 + stick * 0.025f, farthest), 0.14f); // per frame, not per second
    const Vec3 point = byHand ? from : from + d * g_001bbc10;
    if (g_001bbc20 != i) { g_001bbc20 = i; g_001ce4f0 = point; }
    g_001ce4f0 = g_001ce4f0 + (point - g_001ce4f0) * (1.0f - expf(-(f.dt * (byHand ? 18.0f : 12.0f))));
    const Vec3 grab = g_001ce4f0;

    bool tooNear = false, tooFar = false;
    Vec3 head; Quat headRot;
    if (fn_0016538c(g_001c0460, f.T, &head, &headRot)) {
        if (i == 1) {
            // ---- the dock carries the whole layout: new anchor in the head, turned to the grab point
            const Vec3 o = fn_0015ffe8_dockOffset();
            const float L = fmaxf(length(o), 0.15f);                         // distance of the dock at scale 1
            const float dockPitch = asinf(fmaxf(fminf(o.y / L, 0.92f), -0.92f));
            Vec3 v = grab - rotate(w.rot, g_001ce27c * w.scale) - head;
            float dist = length(v);
            if (dist < 0.0001f) { v = {0, 0, -1}; dist = 1.0f; }
            const float lo = fmaxf(L * 0.54f, 0.5f), hi = L * 1.65f;
            float use = dist;
            if (dist < lo) { use = lo; tooNear = true; }
            else if (dist > hi) { use = hi; tooFar = true; }
            const float s = fmaxf(fminf(use / L, 1.65f), 0.54f);
            v = v * (1.0f / dist);
            const float yaw = atan2f(-v.x, -v.z);
            const float pitch = fmaxf(fminf(asinf(fmaxf(fminf(v.y, 0.92f), -0.92f)) - dockPitch, 0.55f), -0.55f);
            fn_00147744_setAnchor(head, mul(aboutY(yaw), aboutX(pitch)), s, true);
        } else {
            // ---- one window: it faces the head; its size grows with the distance
            const bool small = i == 3 || i == 7;
            const float minScale = fminf(g_001bbc18 * 0.88f, small ? 0.34f : 0.36f);
            const float maxScale = fmaxf(g_001bbc18, i == 3 ? 0.96f : i == 7 ? 1.25f : 1.85f);
            const float nearD = small ? 0.38f : 0.52f;
            const float farD = fminf(maxScale / fmaxf(g_001bbc14, 0.05f), i == 3 ? 2.1f : 2.9f);
            const auto limit = [&](Vec3& p) {                                // returns the distance from the head
                const Vec3 v = p - head;
                const float l = length(v);
                if (l < nearD && l > 0.0001f) { p = head + v * (nearD / l); tooNear = true; return nearD; }
                if (l > farD && l > 0.0001f)  { p = head + v * (farD / l);  tooFar = true;  return farD; }
                return l;
            };
            Vec3 centre = grab - rotate(w.rot, g_001ce27c * w.scale);
            Quat rot; float s;
            for (int pass = 0; pass < 3; pass++) {                           // rotation, size and centre depend on each other
                const float dist = limit(centre);
                Vec3 n = head - centre;
                const float l = length(n);
                if (l > 1e-6f) n = n * (1.0f / l);
                rot = mul(aboutY(atan2f(n.x, n.z)), aboutX(-asinf(fmaxf(fminf(n.y, 1.0f), -1.0f))));
                s = dist * g_001bbc14;
                if (tooNear && g_001bbc18 < s) s = g_001bbc18;
                s = fmaxf(fminf(s, maxScale), minScale);
                centre = grab - rotate(rot, g_001ce27c * s);
            }
            limit(centre);
            w.pos = w.toPos = centre; w.rot = w.toRot = rot; w.scale = w.toScale = s;
            if (i == 2 || i == 4 || i == 5) findPartner(i, centre, head);
        }
    }

    // Where the held point of the window really is. When a limit stopped the window, the stored distance and the smoothed
    // point follow it, so that it reacts at once when the stick or the hand goes back.
    const Vec3 end = w.pos + rotate(w.rot, g_001ce27c * w.scale);
    if ((tooFar && stick > 0.0f) || (tooNear && stick < 0.0f)) { g_001bbc10 = length(end - from); g_001ce4f0 = end; }
    else if (tooNear) g_001ce4f0 = end;
    holdPointer(f.p, from, end, w.rot);
}

// ---------------------------------------------------------------------------------------------------------
// After Java pointer(): answer bit 2 = move, bit 3 = resize, bit 4 = at the right corner, bits 8..15 = panel. @00151cd8..0015251c,
// v57 frame @001525c8..00152860
void a984_startResizeOrMove(FrameLocals& f) {
    Controller& c = *f.pc;
    const int t = f.answer >> 8 & 0xff;

    // ---- start a resize
    if ((f.answer & 8) && t < 8 && !f.touching && !g_001cdf39 && g_001bbc00 < 0 && c.aimValid && c.trigger > 0.4f) {
        const Panel& w = g_001c0830[t];
        float dist, x, y; Vec3 at;
        if (fn_0016726c(c.aimPos, rotate(c.aimRot, kForward), &w, &dist, &x, &y, &at, nullptr)) {
            const bool right = f.answer & 0x10;                              // the lower right corner moves, the upper left one stays
            const float m = w.scale * (w.widthM / (float)w.pxW);
            g_001cdf39 = true;
            g_001bbc08 = t;
            g_001bbc0c = right ? 1 : -1;
            if (right) g_001ce270 = w.pos + rotate(w.rot, {-(w.visW * m * 0.5f), w.visH * m * 0.5f, 0.0f});
            else       g_001ce270 = w.pos + rotate(w.rot, {  w.visW * m * 0.5f,  w.visH * m * 0.5f, 0.0f});
            g_001ce268 = (int)w.visW; g_001ce26c = (int)w.visH;
            g_001ce418 = g_001c0c58 + 0.8;
        }
    }

    // ---- start a move
    if ((f.answer & 4) && t < 8 && g_001bbc00 < 0 && (f.touching || (c.aimValid && c.trigger > 0.4f))) {
        const Panel& w = g_001c0830[t];
        Vec3 at = {0, 0, 0}; float dist = 0, x, y; bool ok = true, byHand = false; int h = (int)g_001c0780;
        if (f.touching && g_001bbbe4 >= 0) {
            at = f.p.end;
            dist = fmaxf(length(at - f.head), 0.25f);
            if (freeHand(g_001bbbe4)) { byHand = true; h = g_001bbbe4; }
            // UNSURE: direct touch has just cleared f.p, so "at" is (0, 0, 0) here. The machine code really reads that
            //   memory (sp+0x8d0). It looks like a mistake in the app, or Java never answers bit 2 to a touch.
        } else ok = fn_0016726c(c.aimPos, rotate(c.aimRot, kForward), &w, &dist, &x, &y, &at, nullptr);
        if (ok) {
            g_001cdf3c = byHand;
            g_001bbc1c = h; g_001bbc20 = t;
            g_001ce4f0 = byHand ? hand(h).pinchPoint : at;
            g_001bbc00 = t; g_001bbc04 = -1;
            g_001ce5d8 = target(w);
            g_001bbc10 = dist;
            g_001ce27c = rotate(conj(w.rot), at - w.pos) * (1.0f / fmaxf(w.scale, 0.01f));
            g_001bbc18 = t == 1 ? g_001bbba4 : w.scale;                      // the dock uses the scale of the layout
            Vec3 head; Quat headRot;
            g_001bbc14 = fn_0016538c(g_001c0460, f.T, &head, &headRot)
                ? g_001bbc18 / fmaxf(length(w.pos - head), 0.36f) : 1.0f / fmaxf(w.curve, 0.2f);
        }
    }

    // ---- v57: the frame around the main window moves the whole layout (same as the dock)
    if (g_001bbc00 >= 0 || g_001cdf39) return;                               // g_001cdf2c keeps its value
    int h; Vec3 at;
    if (g_001cdf2b && c.aimValid && (c.trigger > 0.6f || c.squeeze > 0.6f)) {
        h = -2; at = f.p.end;                                                // ray: 00168ccc has set the pointer
    } else {
        h = -1;
        Vec3 centre; Quat rot; float outerW, outerH, halfW, halfH;
        if ((frameFlags() & F_V57) && !(FR[F_FULL_VIEW] > 0.5f) &&
            fn_00168ab4(&centre, &rot, &outerW, &outerH, &halfW, &halfH)) {
            for (int s = 0; s < 2 && h < 0; s++) {                           // pinch at the frame
                if (!freeHand(s) || !hand(s).pinching) continue;
                const Vec3 p = hand(s).pinchPoint, l = rotate(conj(rot), p - centre);
                if (!(fabsf(l.z) < 0.14f)) continue;
                if (fabsf(l.x) - outerW * 0.5f > 0.035f || fabsf(l.y) - outerH * 0.5f > 0.035f) continue;
                if (halfH - fabsf(l.y) > 0.008f && halfW - fabsf(l.x) > 0.008f) continue;          // inside the window itself
                h = s; at = p;
            }
        }
        if (h < 0) { g_001cdf2c = false; return; }
    }
    const Panel& dock = g_001c0830[1];
    g_001cdf2c = true;
    g_001cdf3c = h >= 0;
    g_001bbc00 = 1; g_001bbc04 = -1;
    g_001bbc1c = h; g_001bbc20 = 1;
    g_001ce4f0 = at;
    g_001ce5d8 = target(dock);
    g_001bbc10 = fmaxf(length(at - c.aimPos), 0.32f);
    g_001ce27c = rotate(conj(dock.rot), at - dock.pos) * (1.0f / fmaxf(dock.scale, 0.01f));
    g_001bbc18 = g_001bbba4;
    g_001bbc14 = g_001bbba4 / fmaxf(length(dock.pos - f.head), 0.36f);
}
