// Teleport: curved line from the hand, ring at the target, red cross when the target is not allowed.
#include "panels.h"

extern bool   g_001cdf41;                       // the stick is held, arc visible
extern bool   g_001cdf44;                       // the target is allowed
extern bool   g_001cdf48;                       // the arc below was computed
extern Vec3   g_001cf200[28];                   // points of the arc
extern float  g_001ce824[28];                   // distance along the arc
extern float  g_001ce890;                       // its length
extern Vec3   g_001ce4fc;                       // end point
extern Vec3   g_001bbcc0;                       // normal of the floor there
extern double g_001c0c58;                       // running time, seconds
extern GLuint g_001cdfec;  extern GLint g_001cdff0, g_001cdff4, g_001cdff8, g_001cdffc;   // shape program: uVP uModel uMode uAlpha
extern GLuint g_001ce0ac, g_001ce0b0;           // VAO, VBO: 1024 vertices of 0x24 bytes

struct ColorVertex { Vec3 p; float u, v; Vec4 c; };

// @001784e4
void fn_001784e4(Vec3 eye, const float* viewProj) {
    if (!g_001cdf41 || !g_001cdf48) return;
    const bool ok = g_001cdf44;
    const Vec3 tint = ok ? Vec3{0.22f, 0.72f, 1.0f} : Vec3{0.98f, 0.20f, 0.20f};
    ColorVertex v[1024];
    int n = 0;
    const auto triangle = [&](ColorVertex a, ColorVertex b, ColorVertex c) {
        if (n + 3 > 1024) return;
        v[n++] = a; v[n++] = b; v[n++] = c;
    };
    const auto norm = [](Vec3 a) { const float l = length(a); return l > 1e-6f ? a * (1.0f / l) : a; };

    // 27 pieces that face the eye, 4.5 mm half width at the hand, 9.3 mm from a fifth of the length on.
    const float total = fmaxf(g_001ce890, 0.1f), phase = (float)fmod(g_001c0c58 * 3.8, 1.0) * -6.2831855f;
    for (int i = 0; i < 27; ++i) {
        const Vec3 a = g_001cf200[i], b = g_001cf200[i + 1], d = b - a;
        const float l = length(d);
        if (l < 0.0001f) continue;
        Vec3 s = cross(d * (1.0f / l), eye - (a + b) * 0.5f);
        const float ls = length(s);
        s = ls > 0.0001f ? s * (1.0f / ls) : Vec3{1, 0, 0};
        const auto width = [&](float x) { return fminf(x / total * 5.0f, 1.0f) * 0.0048f + 0.0045f; };
        const auto alpha = [&](float x) { return (x / total * 0.62f + 0.28f) * (sinf(phase + x * 5.5f) * 0.28f + 0.72f); };   // waves run to the target
        const float da = g_001ce824[i], db = g_001ce824[i + 1];
        const Vec4 ca{tint.x, tint.y, tint.z, alpha(da)}, cb{tint.x, tint.y, tint.z, alpha(db)};
        const ColorVertex a0{a - s * width(da), 0, 0, ca}, a1{a + s * width(da), 1, 0, ca},
                          b1{b + s * width(db), 1, 1, cb}, b0{b - s * width(db), 0, 1, cb};
        triangle(a0, a1, b1);
        triangle(a0, b1, b0);
    }

    // Ring, 24 mm above the floor, radius 18.5 to 24 cm.
    Vec3 up = length(g_001bbcc0) > 0.1f ? norm(g_001bbcc0) : Vec3{0, 1, 0};
    const Vec3 u = norm(cross(fabsf(up.y) >= 0.85f ? Vec3{0, 0, 1} : Vec3{0, 1, 0}, up)), w = cross(up, u);
    const Vec3 c = g_001ce4fc + up * 0.024f;
    const Vec4 inner{tint.x, tint.y, tint.z, 0.92f}, outer = ok ? Vec4{0.80f, 0.95f, 1.0f, 0.92f} : Vec4{1.0f, 0.42f, 0.42f, 0.92f};
    for (int i = 0; i < 32; ++i) {
        const float t0 = (float)i * 6.2831855f * 0.03125f, t1 = (float)(i + 1) * 6.2831855f * 0.03125f;
        const Vec3 r0 = u * cosf(t0) + w * sinf(t0), r1 = u * cosf(t1) + w * sinf(t1);
        const ColorVertex i0{c + r0 * 0.185f, 0, 0, inner}, o0{c + r0 * 0.24f, 1, 0, outer},
                          o1{c + r1 * 0.24f, 1, 1, outer}, i1{c + r1 * 0.185f, 0, 1, inner};
        triangle(i0, o0, o1);
        triangle(i0, o1, i1);
    }
    if (!ok) {                                  // cross: two bars of 23 x 4.4 cm
        const Vec3 d1 = norm(u + w), d2 = norm(u - w);
        const Vec4 red{1.0f, 0.24f, 0.24f, 0.92f};
        const auto bar = [&](Vec3 along, Vec3 side) {
            const Vec3 a = along * 0.115f, s = side * 0.022f;
            const ColorVertex p0{c - a - s, 0, 0, red}, p1{c + a - s, 1, 0, red}, p2{c + a + s, 1, 1, red}, p3{c - a + s, 0, 1, red};
            triangle(p0, p1, p2);
            triangle(p0, p2, p3);
        };
        bar(d1, d2);
        bar(d2, d1 * -1.0f);
    }
    if (n < 1) return;
    const float identity[16] = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
    glUseProgram(g_001cdfec);
    glUniformMatrix4fv(g_001cdff0, 1, 0, viewProj);
    glUniformMatrix4fv(g_001cdff4, 1, 0, identity);
    glUniform1i(g_001cdff8, 0);
    glUniform1f(g_001cdffc, 1.0f);
    glEnable(GL_BLEND);
    glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
    glDepthMask(GL_FALSE);
    glBindVertexArray(g_001ce0ac);
    glBindBuffer(GL_ARRAY_BUFFER, g_001ce0b0);
    glBufferSubData(GL_ARRAY_BUFFER, 0, n * (GLsizeiptr)sizeof(ColorVertex), v);
    glDrawArrays(GL_TRIANGLES, 0, n);
    glDepthMask(GL_TRUE);
    glBindVertexArray(0);
}
