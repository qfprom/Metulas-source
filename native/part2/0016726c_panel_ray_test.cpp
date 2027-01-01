// Ray against one menu panel, flat or curved.
#include "panels.h"

extern float g_001bbba0;    // curve of the mesh as radius / width; 1.28 = the normal curve (set by 0016133c)
extern float g_001ce0b4;    // half opening angle of the curved mesh in radians (0.5 / curve)

// @0016726c  o, d: ray. Returns true on a hit and fills:
//   dist: ray parameter, px/py: position in texture pixels, hit: world position,
//   angle (may be null): turn of the surface at the hit point about the panel's Y axis.
bool fn_0016726c(Vec3 o, Vec3 d, const Panel* w, float* dist, float* px, float* py, Vec3* hit, float* angle) {
    const unsigned flags = (unsigned)g_001c0d08;
    const int p = (int)(w - g_001c0830);
    // LEFT OUT: if (flags & kRift20) and p == 1 (dock): ray against the triangles of the Rift 2.0 belt
    // (00181b40, meshes g_001ce6a0, g_001ce6c8, g_001ce6f0), result in the pixel layout of the belt.

    const float usedW = w->usedW > 0.0f ? w->usedW : (float)w->texW;
    const float usedH = w->usedH > 0.0f ? w->usedH : (float)w->texH;
    const Vec3 l = rotate(conj(w->rot), o - w->pos);           // ray in panel space
    const Vec3 r = rotate(conj(w->rot), d);
    const float width = w->width * (usedW * w->unitW / (float)w->texW);
    const float height = w->width * (usedH * w->unitH / (float)w->texH);

    bool curved;
    if (g_001c0d30 > 0.5f && p == 2) curved = true;
    else if ((flags & (kV17 | kV1 | kHome10 | kSteamVr)) || g_001c0cc0 > 0.5f)
        curved = p == 2 || p == 4 || p == 5 || (p == 1 && (flags & (kV17 | kV1 | kSteamVr)));
    else
        curved = p == 2 && (flags & kRift20);
    if (!curved || width <= 0.0001f) {
        if (r.z > -0.0001f) return false;                      // from behind or parallel
        const float t = -l.z / r.z;
        if (angle) *angle = 0.0f;
        if (t <= 0.0f) return false;
        const float x = l.x + t * r.x, y = l.y + t * r.y;
        if (fabsf(x) > width * 0.5f || fabsf(y) > height * 0.5f) return false;
        *dist = t;
        *px = usedW * (x / width + 0.5f);
        *py = usedH * (0.5f - y / height);
        *hit = o + d * t;
        return true;
    }
    // Vertical cylinder with its axis at z = +R in front of the panel; the panel touches z = 0 in its middle.
    float k = g_001bbba0;
    if (k == 1.28f) k = 1.28f / (sinf(g_001ce0b4) * 2.56f);    // the mesh is scaled to full chord width
    const float a = r.z * r.z + r.x * r.x;
    if (a < 1e-07f) return false;
    const float R = width * k, cz = l.z - R;
    const float b = 2.0f * (r.z * cz + r.x * l.x);
    float disc = a * -4.0f * (cz * cz + l.x * l.x - R * R) + b * b;
    if (disc < 0.0f) return false;
    disc = sqrtf(disc);
    const float t1 = (disc - b) / (a + a), t2 = (-b - disc) / (a + a);
    const bool ok1 = t1 > 0.02f && l.z + t1 * r.z < R;         // only the half behind the axis
    const bool ok2 = t2 > 0.02f && l.z + t2 * r.z < R;
    float t;
    if (ok1 && !(ok2 && t2 <= t1)) t = t1;
    else if (ok2) t = t2;
    else return false;
    const float y = l.y + t * r.y;
    if (t <= 0.0f || fabsf(y) > height * 0.5f) return false;
    const float phi = atan2f(l.x + t * r.x, R - (l.z + t * r.z));
    if (fabsf(phi) > g_001ce0b4) return false;
    if (angle) *angle = -phi;
    *dist = t;
    *px = usedW * (phi / (g_001ce0b4 + g_001ce0b4) + 0.5f);
    *py = usedH * (0.5f - y / height);
    *hit = o + d * t;
    return true;
}

// LEFT OUT (SteamVR windows only), no code kept:
//   00167ca8  moving a window with the grip (request from nativeSteamGrab, state g_001bbe78..g_001bbf98),
//             then 00182620; without windows (g_001c10c0 == 0) it only reports "no hit" (-1, 1e9).
//   00182620  ray against the curved window quads.
