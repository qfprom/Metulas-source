// FUN_0014a984, part a: direct touch (0014e3a0..0014fdxx, 001512e4..00151344).
// Complete. Not compiled, not run.
#include "0014a984_frame.h"

extern Vec3    g_001ce588[2];          // push-back of each drawn hand: normal * depth, 0 = none
extern Vec4    g_001ce5b8[2];          // plane of that push-back: normal, dot(normal, point)
extern int32_t g_001bbbe8;             // panel under the finger, -1 none
extern float   g_001bbbec;             // depth of the finger in the last frame, 0.1 without a panel
extern int32_t g_001bbbf0;             // panel of the last touch or hover, -1 none
extern bool    g_001cdf2a;             // the press has become a drag (moved more than 52 pixels)
extern float   g_001ce230, g_001ce234; // smoothed finger position in pixels
extern float   g_001ce238, g_001ce240; // position that is sent to Java
extern float   g_001ce23c, g_001ce244; // position at the start of the press
// LEFT OUT (Rift 2.0): g_001cdf28 tilted dock

static bool insideRect(const Rect& r, float x, float y) { return r.x0 < r.x1 && x >= r.x0 && x <= r.x1 && y >= r.y0 && y <= r.y1; }

// World position of one joint of the hand on the controller (00182cf0 inlined; same as 001689bc).
static Vec3 controllerJoint(int h, int joint) { return fn_001689bc(h, joint); }

void a984_directTouch(FrameLocals& f) {
    g_001bbbe4 = -1;
    g_001ce588[0] = g_001ce588[1] = {0, 0, 0};
    g_001ce5b8[0] = g_001ce5b8[1] = {0, 0, 0, 0};

    f.touching = false;
    if (!(f.pointerOn && (frameFlags() & F_DIRECT_TOUCH)) || (g_001cdf25 & 1)) {
        g_001cdf29 = g_001cdf2a = false;
        g_001bbbf0 = -1; g_001bbbe8 = -1; g_001bbbec = 0.1f;
        return;
    }

    int   bestHand = -1, bestPanel = -1;
    float bestAbs = 1e9f, bestDepth = 0, bx = 0, by = 0;

    for (int h = 0; h < 2; h++) {
        Controller& c = g_001c0610[h];
        // ---- the finger of this hand
        const bool real = usesRealHand(h);
        Vec3 tip; float reach;
        if (real)                            { tip = g_001c30f8[h].jointPos[10]; reach = 0.085f; }      // index tip
        else if (c.active && c.gripValid)    { tip = g_001cdf80[h] ? controllerJoint(h, 10) : c.gripPos; reach = 0.07f; }
        else continue;

        float push = 0; Vec3 pushN = {0, 0, 0}, pushAt = {0, 0, 0};          // deepest finger behind a panel

        static const int kPanels[6] = {7, 3, 1, 2, 4, 5};                    // @00122674
        for (int i : kPanels) {
            const Panel& w = g_001c0830[i];
            if (!(w.alpha > 0.25f)) continue;
            const float vw = w.visW > 0 ? w.visW : (float)w.pxW, vh = w.visH > 0 ? w.visH : (float)w.pxH;
            const float W = vw * w.widthM / (float)w.pxW * w.scale, H = vh * w.heightM / (float)w.pxH * w.scale;
            if (!(W >= 0.0001f && H >= 0.0001f)) continue;

            bool curved = false;
            if (i == 2 && FR[F_52] > 0.5f) curved = true;
            else if (FR[F_FULL_VIEW] > 0.5f || (frameFlags() & (F_RIFT | F_STEAM)))      // Rift, SteamVR: LEFT OUT
                curved = i == 2 || i == 4 || i == 5 || (i == 1 && (frameFlags() & F_STEAM));
            float k = g_001bbba0;
            if (k == 1.28f) k = 1.28f / (sinf(g_001ce0b4) * 2.56f);          // the mesh is scaled to full chord width
            const float R = k * W;                                           // radius in metres
            const Quat inv = conj(w.rot);

            // LEFT OUT: F_RIFT and i == 1 and g_001cdf28: the dock is tilted. Instead of both blocks below a ray of 0.12 m is
            //   sent along the normal (0, 0.26, 0.965) against the belt (0016726c): depth = distance - 0.12 + 0.011.

            // ---- push back: fingers behind the surface move the drawn hand out again
            static const int kFingers[5] = {10, 9, 15, 20, 5};               // @00122660
            const int fingers = real ? 5 : g_001cdf80[h] ? 3 : 1;
            for (int n = 0; n < fingers; n++) {
                const Vec3 q = real ? g_001c30f8[h].jointPos[kFingers[n]]
                                    : g_001cdf80[h] ? controllerJoint(h, kFingers[n]) : c.gripPos;
                const Vec3 l = rotate(inv, q - w.pos);
                float z = l.z, u, sx = l.x, sz = 0, turn = 0;                // (sx, l.y, sz): point of the surface
                if (!curved) u = l.x / W;
                else {
                    const float d = R - l.z, a = atan2f(l.x, fmaxf(d, 0.05f));
                    u = a / (g_001ce0b4 + g_001ce0b4);
                    z = R - hypotf(l.x, d);
                    turn = -a;
                    sx = R * sinf(a); sz = R * (1.0f - cosf(a));
                }
                if (g_001c10c0 && !(i < 8 && (1u << i & 0xb1))) continue;    // LEFT OUT: SteamVR windows: only 0, 4, 5, 7
                const float x = vw * (u + 0.5f), y = vh * (0.5f - l.y / H);
                if (!insideRect(g_001c01e0[i].r[0], x, y) && !insideRect(g_001c01e0[i].r[1], x, y)) continue;   // body and bar only
                if (!(z < 0.0025f && z > -0.22f)) continue;
                const float deep = fminf(0.0025f - z, 0.22f);
                if (!(push < deep)) continue;
                Vec3 nn = rotate(mul(w.rot, aboutY(turn)), kBack);
                const float len = length(nn);
                if (len > 1e-6f) nn = nn * (1.0f / len);
                push = deep; pushN = nn;
                pushAt = w.pos + rotate(w.rot, {sx, l.y, sz}) + nn * 0.002f;
            }

            // ---- touch test of the index tip
            const Vec3 l = rotate(inv, tip - w.pos);
            float depth = l.z, u;                                            // > 0 in front of the surface
            if (!curved) {
                u = l.x / W + 0.5f;
                if (!(u >= 0.0f && u <= 1.0f)) continue;
            } else {
                const float d = R - l.z;
                u = atan2f(l.x, fmaxf(d, 0.05f)) / (g_001ce0b4 + g_001ce0b4) + 0.5f;
                if (!(u >= 0.0f && u <= 1.0f)) continue;
                if (g_001c10c0 && !(i < 8 && (1u << i & 0xb1))) continue;    // LEFT OUT: SteamVR windows
                depth = R - hypotf(l.x, d);
            }
            const float x = vw * u, y = vh * (0.5f - l.y / H);
            if (!(y >= 0.0f && y <= vh)) continue;
            if (g_001c10c0 && !(i < 8 && (1u << i & 0xb1))) continue;        // LEFT OUT: SteamVR windows
            if (depth < -0.18f || depth > reach) continue;
            bool solid = false;
            for (const Rect& r : g_001c01e0[i].r) solid |= insideRect(r, x, y);
            if (solid && fabsf(depth) < bestAbs) {                           // nearest surface of both hands and all panels
                bestAbs = fabsf(depth); bestDepth = depth; bestHand = h; bestPanel = i; bx = x; by = y;
            }
        }

        if (push > 0.0001f) {
            g_001ce588[h] = pushN * push;
            g_001ce5b8[h] = {pushN.x, pushN.y, pushN.z, dot(pushN, pushAt)};
        }
    }

    const bool was = g_001cdf29;
    if (bestPanel < 0) {
        const bool release = g_001bbbf0 >= 0 && was;
        g_001cdf29 = g_001cdf2a = false;
        if (release) {                                   // the finger left the panel while it pressed: one frame "released"
            f.hitPanel = g_001bbbf0; f.px = g_001ce238; f.py = g_001ce240;
            f.touching = true;
        }
        g_001bbbf0 = -1; g_001bbbe8 = -1; g_001bbbec = 0.1f;
        if (!release) return;
    } else {
        g_001bbbe4 = bestHand;
        g_001c0780 = bestHand;                           // this hand gets the pointer from the next frame on (f.pc stays)
        float before;                                    // depth in the last frame
        if (g_001bbbe8 == bestPanel) {                   // smooth: slow movements are damped more
            const float dx = bx - g_001ce230, dy = by - g_001ce234;
            const float k = fmaxf(fminf(hypotf(dx, dy) * 0.018f + 0.18f, 0.75f), 0.18f);
            before = g_001bbbec;
            g_001ce230 += k * dx; g_001ce234 += k * dy;
        } else {
            g_001bbbe8 = bestPanel; g_001bbbec = bestDepth; before = bestDepth;
            g_001ce230 = bx; g_001ce234 = by;
        }
        f.px = g_001ce230; f.py = g_001ce234;
        f.hitPanel = bestPanel;

        // A press starts when the finger is at most 4 mm in front of the surface and was not already 15 mm behind it.
        bool down = was;
        if (!was && bestDepth <= 0.004f && before > -0.015f) { g_001cdf29 = true; down = true; }
        else if (was && bestDepth > 0.014f) {            // and ends 14 mm in front of it
            g_001cdf29 = false; down = false;
            g_001bbbec = bestDepth;
            if (g_001bbbf0 >= 0) {                       // release at the place and on the panel of the press
                g_001cdf2a = false;
                f.hitPanel = g_001bbbf0; f.px = g_001ce238; f.py = g_001ce240;
                goto done;
            }
        }
        g_001bbbec = bestDepth;
        if (!down) {                                     // hover
            g_001cdf2a = false;
            g_001bbbf0 = bestPanel;
            g_001ce240 = g_001ce234;                     // g_001ce238 is set below
        } else if (!(was && g_001bbbf0 == bestPanel)) {  // first frame of the press, or the finger came to another panel
            g_001bbbf0 = bestPanel; g_001cdf2a = false;
            g_001ce23c = g_001ce230; g_001ce244 = g_001ce240 = g_001ce234;
        } else {
            if (!g_001cdf2a && hypotf(bx - g_001ce23c, by - g_001ce244) > 52.0f) g_001cdf2a = true;
            if (!g_001cdf2a) { f.px = g_001ce238; f.py = g_001ce240; }       // a tap stays where it began
            else {                                       // drag: follow the unsmoothed finger
                g_001ce240 += (by - g_001ce240) * 0.45f;
                f.px = g_001ce238 + (bx - g_001ce238) * 0.45f; f.py = g_001ce240;
            }
        }
    done:
        g_001ce238 = f.px;
        f.touching = true;
    }

    // The pointer is cleared, active included: 0017eff0 draws neither ray nor cursor while a finger touches.
    f.mirrorHit = 0;
    f.p = {};
    f.p.surface = {0, 0, 0, 1};
    f.p.direct = 1;
}
