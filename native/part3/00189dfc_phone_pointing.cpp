// Pointing in the phone / VR box renderer (only FUN_00156c3c calls these two).
//   FUN_00189dfc  screenPointToViewRotation
//   FUN_00189f9c  pickPanelOrWindow

#include <cmath>
#include <cstdint>

struct Vec3 { float x, y, z; };
struct Quat { float x, y, z, w; };
struct Pose { Vec3 pos; Quat rot; };                 // 0x1c bytes
Vec3 rotate(Quat q, Vec3 v);                         // v + w*t + q x t, t = 2 * (q x v); inlined in the original
Quat mul(Quat a, Quat b);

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

// Result of a ray test against the app windows (0x2c bytes).
struct WindowHit {
    int32_t window;      // 00 -1 = none
    float   distance;    // 04
    float   f08, f0c;    // 08 UNSURE: probably the pixel position in the window
    Vec3    point;       // 10
    float   f1c[3];      // 1c UNSURE
    float   f28;         // 28 start value 1.0
};

// Input of FUN_00167ca8 (ray against windows that are being held or moved).
struct GrabContext {
    Pose   left;         // 00 aim pose of g_001c0610 (+1c, +34)
    uint32_t left18;     // 1c (+18 of the controller state)
    uint64_t left54;     // 20 (+54)
    Pose   right;        // 28 aim pose of g_001c06c8
    uint32_t right18;    // 44
    uint64_t right54;    // 48
    uint64_t g50, g58;   // 50 copy of g_001bbd50 / g_001bbd58 (head position, start value 0, 1.55). UNSURE: z and rest
    double time;         // 60 g_001c0c58
};

extern uint8_t g_001c0830[];          // panels, stride 0x80; +0x34 = alpha
extern float   g_001c01e0[8][4][4];   // per panel four hit rectangles {x0, y0, x1, y1} in panel pixels; valid when x1 > x0
extern uint8_t g_001c10c0;            // a dialog is open: only panels 0, 4, 5 and 7 (mask 0xb1) take input
extern Pose    g_001c062c_aimLeft();  // stands for pos at 001c062c and rot at 001c0644
extern Pose    g_001c06e4_aimRight(); // stands for pos at 001c06e4 and rot at 001c06fc
extern uint32_t g_001c0628, g_001c06e0;
extern uint64_t g_001c0664, g_001c071c, g_001bbd50, g_001bbd58;
extern double  g_001c0c58;

bool FUN_0016726c(Vec3 origin, Vec3 dir, const void* panel, float* dist, float* px, float* py, Vec3* point, float* angle);
WindowHit FUN_00182620(Vec3 origin, Vec3 dir, int exclude);
WindowHit FUN_00167ca8(Vec3 origin, Vec3 dir, const Pose* right, const GrabContext* ctx, bool second);

// @001232ec  Order of the test. Panel 0 and panel 6 are never tested here.
static const int32_t kPanelOrder[6] = {2, 1, 3, 4, 5, 7};

// @00189f9c  Nearest panel or window under the ray.
//   windowHit  : the lambda capture, reached through one more pointer
//   panel      : -1 = no panel
//   controller : < 0 plain ray (finger on the screen), else 0 or 1
void FUN_00189f9c(Vec3 origin, Vec3 dir, WindowHit** windowHit, int32_t* panel, float* outX, float* outY,
                  Vec3* outPoint, float* outAngle, int controller) {
    **windowHit = WindowHit{-1, 1e9f, 0, 0, {0, 0, 0}, {0, 0, 0}, 1.0f};
    *panel = -1;
    *outX = 0.0f;
    *outY = 0.0f;
    *outAngle = 0.0f;
    float best = 1e9f;
    for (int id : kPanelOrder) {
        const uint8_t* p = g_001c0830 + id * 0x80;
        if (!(*reinterpret_cast<const float*>(p + 0x34) > 0.5f)) continue;
        if (g_001c10c0 != 0 && !(id < 8 && ((1 << id) & 0xb1))) continue;
        float dist, x, y, angle = 0.0f;
        Vec3 point;
        if (!FUN_0016726c(origin, dir, p, &dist, &x, &y, &point, &angle)) continue;
        bool inside = false;
        for (int r = 0; r < 4 && !inside; ++r) {
            const float* q = g_001c01e0[id][r];
            inside = q[2] > q[0] && x >= q[0] && x <= q[2] && y >= q[1] && y <= q[3];
        }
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

    if (controller < 0) {
        **windowHit = FUN_00182620(origin, dir, -1);
    } else {
        const Pose right = g_001c06e4_aimRight();
        const GrabContext ctx{g_001c062c_aimLeft(), g_001c0628, g_001c0664, right, g_001c06e0, g_001c071c,
                              g_001bbd50, g_001bbd58, g_001c0c58};
        **windowHit = FUN_00167ca8(origin, dir, &right, &ctx, controller != 0);
    }
    WindowHit* w = *windowHit;
    if (w->window < 0 || best <= w->distance) {
        w->window = -1;
    } else {
        *panel = -1;
        *outPoint = w->point;
    }
}
