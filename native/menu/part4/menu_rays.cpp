// Rays against the menu panels and the two functions libmetulas_xr.so calls through "metulasMenuLink".
#include <cmath>
#include <ctime>
#include "common.h"

// @001446f8: v turned by q. Same formula as rotate() of part 2, here as a real function.
Vec3 fn_001446f8_rotate(Quat q, Vec3 v) { return rotate(q, v); }

// @0014475c: a * b, b is applied first.
Quat fn_0014475c_mul(Quat a, Quat b) { return mul(a, b); }

// @0014d14c, stored at g_001a4518. State of the menu for the other library: 0 no running game, 1 closed, 2 open,
// 3 menu version 6. toggle != 0 asks for a change and gives the state after it.
int fn_0014d14c_pressMenu(int toggle) {
    if (!g_0019a750 || !g_0019b759 || !g_0019a3c0 || !g_0019a709) return 0;
    timespec t = {};
    clock_gettime(CLOCK_MONOTONIC, &t);
    if (t.tv_nsec / 1000000 + t.tv_sec * 1000 - g_0019a740 > 1500) return 0;        // no frame for 1.5 s
    if (g_0019a798 == 6) return 3;
    bool open = g_0019a760;
    if (toggle) {
        open = !open;
        g_001a4418 = true;
    }
    return open ? 2 : 1;
}

// @0014d284, stored at g_001a4520: does a ray hit a visible panel?
bool fn_0014d284_rayHitsMenu(const float* pos, const float* dir) {
    if (!g_0019a760 || !g_0019a772) return false;
    Vec3 d = {dir[0], dir[1], dir[2]};
    const float n = length(d);
    d = n > 1e-6f ? d * (1.0f / n) : Vec3{0.0f, 1.0f, 0.0f};
    const Vec3 p = {pos[0], pos[1], pos[2]};
    for (int i : {3, 1, 2, 4, 5}) {
        float distance, x, y;
        Vec3 hit;
        if (g_0019aae8[i].shown > 0.25f && fn_0014d500_hitPanel(p, d, i, &distance, &x, &y, &hit) &&
            fn_0014d9a0_insideHitRects(x, y, i))
            return true;
    }
    return false;
}

// @0014d500: ray against one panel, at most 6 m away. Out: distance, pixel in the used part, hit point.
bool fn_0014d500_hitPanel(Vec3 pos, Vec3 dir, int panel, float* distance, float* x, float* y, Vec3* hit) {
    const Panel& w = g_0019aae8[panel];
    const float usedW = w.usedW <= 0.0f ? (float)w.texW : w.usedW;
    const float usedH = w.usedH <= 0.0f ? (float)w.texH : w.usedH;
    const float width = w.widthM * (usedW / (float)w.texW) * w.scale;
    const float height = w.heightM * (usedH / (float)w.texH) * w.scale;
    if (width < 0.0001f || height < 0.0001f) return false;
    const Vec3 o = rotate(conj(w.rot), pos - w.pos), d = rotate(conj(w.rot), dir);

    auto give = [&](float t, float px, float py) {
        *distance = t;
        *x = px;
        *y = py;
        *hit = pos + dir * t;
    };
    const bool bentStyle = g_0019a798 == 2 || g_0019a798 == 5 || g_0019a798 == 6;
    const bool bent = (g_0019a794 || bentStyle) &&
                      (panel == 2 || panel == 4 || panel == 5 || (bentStyle && panel == 1));
    if (!bent) {
        if (fabsf(d.z) < 0.0001f) return false;
        const float t = -o.z / d.z;
        if (!(t > 0.02f && t <= 6.0f)) return false;
        const float u = (o.x + d.x * t) / width + 0.5f, v = 0.5f - (o.y + d.y * t) / height;
        if (!(fminf(u, v) >= 0.0f && fmaxf(u, v) <= 1.0f)) return false;
        give(t, usedW * u, usedH * v);
        return true;
    }
    // Cylinder about the y axis of the panel; the axis is `radius` in front of it. The arc is 0.78125 rad wide, so
    // the radius is a little larger than width / 0.78125 = 1.28 * width.
    const float a = d.z * d.z + d.x * d.x;
    if (a < 1e-7f) return false;
    const float radius = width * 1.313141f, c = o.z - radius;
    const float b = 2.0f * (d.z * c + d.x * o.x);
    const float disc = b * b - 4.0f * a * (c * c + o.x * o.x - radius * radius);
    if (disc < 0.0f) return false;
    const float root = sqrtf(disc);
    const float farT = (root - b) / (a + a), nearT = (-b - root) / (a + a);
    auto onPanelSide = [&](float t) { return t > 0.02f && o.z + t * d.z < radius; };    // not the half behind the user
    float t;
    if (onPanelSide(farT) && !(onPanelSide(nearT) && !(farT < nearT))) t = farT;
    else if (onPanelSide(nearT)) t = nearT;
    else return false;
    if (!(t > 0.0f && t <= 6.0f)) return false;
    const float yy = o.y + t * d.y;
    if (!(fabsf(yy) <= height * 0.5f)) return false;
    const float angle = atan2f(o.x + t * d.x, radius - (o.z + t * d.z));
    if (!(fabsf(angle) <= 0.390625f)) return false;
    give(t, usedW * (angle / 0.78125f + 0.5f), usedH * (0.5f - yy / height));
    return true;
}

// @0014d9a0: a panel can name up to four rectangles that react. Without any the whole panel does.
bool fn_0014d9a0_insideHitRects(float x, float y, int panel) {
    bool any = false;
    for (const float* r : g_0019b4dc[panel].r) {
        if (!(r[0] < r[2])) continue;
        any = true;
        if (x >= r[0] && x <= r[2] && y >= r[1] && y <= r[3]) return true;
    }
    return !any;
}
