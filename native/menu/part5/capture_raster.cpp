// Draws a textured rectangle in perspective into a picture, on the CPU.
#include <algorithm>
#include <cmath>

#include "globals.h"
#include "mathx.h"

// Inlined four times per pixel. Both colour pairs are mixed at once.
static uint32_t mixPixels(uint32_t a, uint32_t b, uint32_t weight) {
    const uint32_t even = (a & 0xff00ff) * (256 - weight) + (b & 0xff00ff) * weight;
    const uint32_t odd = (a >> 8 & 0xff00ff) * (256 - weight) + (b >> 8 & 0xff00ff) * weight;
    return (even >> 8 & 0xff00ff) | (odd & 0xff00ff00);
}

// Cuts [lo, hi] to where value + step * x >= 0.
static void cutSpan(float value, float step, float& lo, float& hi) {
    if (step >= 1e-12f) lo = fmaxf(lo, -value / step);
    else if (step <= -1e-12f) hi = fminf(hi, -value / step);
    else if (value < 0.0f) hi = -1.0f;  // nowhere
}

// 0015aef0
// centre s0..s2, halfX s3..s5 (from the centre to the right edge), halfY on the stack (to the upper edge).
// `pixels` is RGBA; its row 0 belongs to tanBottom. uv: u0 v0 u1 v1 with v0 at the upper edge.
// Both sides of the rectangle are visible. The source colours are taken as multiplied with alpha; the result is
// always opaque. Every 16 pixels the exact place in the source is computed, between them it is a straight line.
// Ghidra loses halfY and calls it stack variables; taken from 0015aef0..0015b12c.
void fn_0015aef0_drawQuad(Vec3 centre, Vec3 halfX, Vec3 halfY, uint8_t* pixels, int w, int h, const CaptureCamera* camera,
                          const float uv[4], const Picture* picture, const float tint[4]) {
    if (!picture->pixels || picture->width < 2 || picture->height < 2 || !(tint[3] > 0.004f)) return;
    const Quat toCamera{-camera->rot.x, -camera->rot.y, -camera->rot.z, camera->rot.w};
    const Vec3 c = rotate(toCamera, sub(centre, camera->pos));
    const Vec3 hx = rotate(toCamera, halfX);
    const Vec3 hy = rotate(toCamera, halfY);
    const Vec3 n = cross(hx, hy);
    const float det = dot(n, c);
    const float xx = dot(hx, hx), yy = dot(hy, hy);
    if (xx < 1e-12f || yy < 1e-12f || fabsf(det) < 1e-12f) return;

    // The ray of a pixel is (tanX, tanY, -1).
    const float stepX = (camera->tanRight - camera->tanLeft) / static_cast<float>(w);
    const float stepY = (camera->tanTop - camera->tanBottom) / static_cast<float>(h);
    const float firstX = camera->tanLeft + stepX * 0.5f;
    const float firstY = camera->tanBottom + stepY * 0.5f;

    // Box around the corners, or the whole picture when a corner is behind the camera.
    int left = 0, right = w, top = 0, bottom = h;
    float minX = 1e9f, maxX = -1e9f, minY = 1e9f, maxY = -1e9f;
    int inFront = 0;
    for (int i = 0; i < 4; ++i) {
        const Vec3 p = add(add(c, mul(hx, i & 1 ? 1.0f : -1.0f)), mul(hy, i & 2 ? 1.0f : -1.0f));
        if (p.z > -0.02f) continue;
        ++inFront;
        const float px = (p.x / -p.z - camera->tanLeft) / stepX;
        const float py = (p.y / -p.z - camera->tanBottom) / stepY;
        minX = fminf(minX, px); maxX = fmaxf(maxX, px);
        minY = fminf(minY, py); maxY = fmaxf(maxY, py);
    }
    if (maxX < minX) return;  // no corner in front of the camera
    if (inFront == 4) {
        if (maxX < 0.0f || maxY < 0.0f || minX > static_cast<float>(w) || minY > static_cast<float>(h)) return;
        left = std::max(static_cast<int>(floorf(minX)), 0);
        right = std::min(static_cast<int>(ceilf(maxX)) + 1, w);
        top = std::max(static_cast<int>(floorf(minY)), 0);
        bottom = std::min(static_cast<int>(ceilf(maxY)) + 1, h);
    }
    if (left >= right || top >= bottom) return;

    uint32_t t[4];
    for (int i = 0; i < 4; ++i) t[i] = static_cast<uint32_t>(lroundf(fmaxf(fminf(tint[i], 1.0f), 0.0f) * 256.0f));
    const bool tinted = !(t[0] == 256 && t[1] == 256 && t[2] == 256 && t[3] == 256);

    // Along a ray r the distance is det / (n.r); the place on the rectangle, -1 .. 1, is a / d and b / d.
    const float sign = det < 0.0f ? -1.0f : 1.0f;
    const float hxc = dot(hx, c), hyc = dot(hy, c);
    const Vec3 dv = mul(n, sign);
    const Vec3 av = mul(sub(mul(hx, det), mul(n, hxc)), sign / xx);
    const Vec3 bv = mul(sub(mul(hy, det), mul(n, hyc)), sign / yy);

    const int pw = picture->width, ph = picture->height;
    const float maxU = static_cast<float>(pw - 1), maxV = static_cast<float>(ph - 1);
    const float midU = (uv[0] + uv[2]) * static_cast<float>(pw) * 0.5f - 0.5f;
    const float halfU = (uv[2] - uv[0]) * static_cast<float>(pw) * 0.5f;
    const float midV = (uv[1] + uv[3]) * static_cast<float>(ph) * 0.5f - 0.5f;
    const float halfV = (uv[3] - uv[1]) * static_cast<float>(ph) * 0.5f;
    const auto* source = reinterpret_cast<const uint32_t*>(picture->pixels);

    for (int row = top; row < bottom; ++row) {
        const float ty = firstY + stepY * static_cast<float>(row);
        const float d0 = dv.x * firstX + dv.y * ty - dv.z, dd = dv.x * stepX;
        const float a0 = av.x * firstX + av.y * ty - av.z, da = av.x * stepX;
        const float b0 = bv.x * firstX + bv.y * ty - bv.z, db = bv.x * stepX;
        float lo = static_cast<float>(left), hi = static_cast<float>(right - 1);
        cutSpan(d0 - 1e-9f, dd, lo, hi);
        cutSpan(d0 - a0, dd - da, lo, hi);
        cutSpan(d0 + a0, dd + da, lo, hi);
        cutSpan(d0 - b0, dd - db, lo, hi);
        cutSpan(d0 + b0, dd + db, lo, hi);
        if (!(lo <= hi)) continue;
        int x = static_cast<int>(ceilf(lo));
        const int end = std::min(static_cast<int>(floorf(hi)) + 1, right);

        const auto place = [&](int at, float* u, float* v) {
            const float fx = static_cast<float>(at);
            const float inverse = 1.0f / fmaxf(d0 + dd * fx, 1e-9f);
            *u = fmaxf(fminf(midU + halfU * ((a0 + da * fx) * inverse), maxU), 0.0f);
            *v = fmaxf(fminf(midV - halfV * ((b0 + db * fx) * inverse), maxV), 0.0f);
        };
        while (x < end) {
            const int stop = std::min(x + 16, end);
            float u0, v0, u1, v1;
            place(x, &u0, &v0);
            place(stop - 1, &u1, &v1);
            const float steps = static_cast<float>(std::max(stop - 1 - x, 1));
            int u = static_cast<int>(u0 * 65536.0f), v = static_cast<int>(v0 * 65536.0f);
            const int du = static_cast<int>((u1 - u0) * 65536.0f / steps), dv16 = static_cast<int>((v1 - v0) * 65536.0f / steps);
            auto* out = reinterpret_cast<uint32_t*>(pixels) + static_cast<ptrdiff_t>(w) * row + x;
            for (; x < stop; ++x, ++out, u += du, v += dv16) {
                const int sx = std::min(u >> 16, pw - 1), sy = std::min(v >> 16, ph - 1);
                const int sx1 = std::min(sx + 1, pw - 1), sy1 = std::min(sy + 1, ph - 1);
                const uint32_t* r0 = source + static_cast<ptrdiff_t>(pw) * (picture->flip ? ph - 1 - sy : sy);
                const uint32_t* r1 = source + static_cast<ptrdiff_t>(pw) * (picture->flip ? ph - 1 - sy1 : sy1);
                const uint32_t p00 = r0[sx], p01 = r0[sx1], p10 = r1[sx], p11 = r1[sx1];
                if (!(p00 | p01 | p10 | p11)) continue;
                const uint32_t fu = u >> 8 & 0xff, fv = v >> 8 & 0xff;
                uint32_t colour = mixPixels(mixPixels(p00, p01, fu), mixPixels(p10, p11, fu), fv);
                if (tinted) {
                    colour = ((colour & 0xff) * t[0] >> 8) | ((colour >> 8 & 0xff) * t[1] >> 8) << 8 |
                             ((colour >> 16 & 0xff) * t[2] >> 8) << 16 | ((colour >> 24) * t[3] >> 8) << 24;
                }
                const uint32_t alpha = colour >> 24;
                if (alpha >= 0xfe) {
                    *out = colour | 0xff000000;
                    continue;
                }
                const uint32_t keep = 256 - (alpha + (alpha >> 7));
                const uint32_t old = *out;
                const uint32_t red = std::min((colour & 0xff) + ((old & 0xff) * keep >> 8), 255u);
                const uint32_t green = std::min((colour >> 8 & 0xff) + ((old >> 8 & 0xff) * keep >> 8), 255u);
                const uint32_t blue = std::min((colour >> 16 & 0xff) + ((old >> 16 & 0xff) * keep >> 8), 255u);
                *out = red | green << 8 | blue << 16 | 0xff000000;
            }
        }
    }
}
