// Pointing in the phone / VR box renderer (only FUN_00156c3c calls these two).
//   FUN_00189dfc  screenPointToViewRotation
//   FUN_00189f9c  pickPanelOrWindow

#include "../part1/part1_common.h"

// Captures of the lambda in FUN_00156c3c.
struct ScreenRayCtx {
    const float* tanX;   // half width of the view at distance 1
    const float* tanY;   // half height of the view at distance 1
    const Quat*  head;   // head rotation
};

// @00189dfc  Screen point (u, v), each 0..1 with v downwards, to the rotation that looks along the ray without roll.
// Result in s0..s3 (Ghidra shows only s0).
Quat FUN_00189dfc(float u, float v, const ScreenRayCtx* c) {
    float x = (u * 2.0f - 1.0f) * *c->tanX;
    float y = (1.0f - v * 2.0f) * *c->tanY;
    float l = std::sqrt(y * y + x * x + 1.0f);
    float z = -1.0f;
    if (l > 1e-6f) { l = 1.0f / l; x *= l; y *= l; z = -l; }
    const Vec3 d = rotate(*c->head, {x, y, z});
    const float yaw = atan2f(-d.x, -d.z);
    float sy = std::fmin(d.y, 1.0f);
    if (sy <= -1.0f) sy = -1.0f;
    const float pitch = asinf(sy);
    float sY, cY, sP, cP;
    sincosf(yaw * 0.5f, &sY, &cY);
    sincosf(pitch * 0.5f, &sP, &cP);
    return mul(Quat{0, sY, 0, cY}, Quat{sP, 0, 0, cP});
}

struct WindowHit {                     // 0x2c bytes, as in part1/00156c3c
    int32_t window;                    // +00 -1 = none
    float   distance;                  // +04
    float   u, v;                      // +08 place on the window
    Vec3    point;                     // +10
    Quat    rot;                       // +1c orientation of the surface at the hit point
};

extern uint8_t g_001c10c0;             // SteamVR windows are shown: only panels 0, 4, 5 and 7 (mask 0xb1) take input. Never set here
bool fn_0016726c(Vec3 origin, Vec3 dir, const Panel* panel, float* dist, float* px, float* py, Vec3* point, float* angle);

// @001232ec  Order of the test. Panel 0 and panel 6 are never tested here.
static const int32_t kPanelOrder[6] = {2, 1, 3, 4, 5, 7};

// @00189f9c  Nearest panel or window under the ray.
//   windowHit  : the lambda capture, reached through one more pointer
//   panel      : -1 = no panel
//   controller : < 0 plain ray (finger on the screen), else 0 or 1 (trigger pressed)
void FUN_00189f9c(Vec3 origin, Vec3 dir, WindowHit** windowHit, int32_t* panel, float* outX, float* outY,
                  Vec3* outPoint, float* outAngle, int controller) {
    **windowHit = WindowHit{-1, 1e9f, 0, 0, {0, 0, 0}, {0, 0, 0, 1}};
    *panel = -1;
    *outX = 0.0f;
    *outY = 0.0f;
    *outAngle = 0.0f;
    float best = 1e9f;
    for (int id : kPanelOrder) {
        const Panel& p = g_001c0830[id];
        if (!(p.alpha > 0.5f)) continue;
        if (g_001c10c0 != 0 && !((1 << id) & 0xb1)) continue;
        float dist, x, y, angle = 0.0f;
        Vec3 point;
        if (!fn_0016726c(origin, dir, &p, &dist, &x, &y, &point, &angle)) continue;
        bool inside = false;
        for (const Rect& q : g_001c01e0[id].r) inside |= q.x1 > q.x0 && x >= q.x0 && x <= q.x1 && y >= q.y0 && y <= q.y1;
        if (!inside) continue;
        if (dist < best) {
            *panel = id;
            *outX = x;
            *outY = y;
            *outPoint = point;
            *outAngle = angle;
            best = dist;
        }
    }
    // LEFT OUT: SteamVR windows. controller < 0: 00182620(origin, dir, -1); otherwise 00167ca8(origin, dir, both controllers,
    //   g_001bbd50, app time, controller != 0). A window that is nearer than the panel sets *panel = -1 and *outPoint.
    //   Without such windows both give window = -1, the value that is set above.
}
