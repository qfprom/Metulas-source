// Vector helpers. The compiler wrote all of them inline, partly in NEON; here each formula stands once.
// The order of the additions can differ from the binary in the last bit.
#pragma once
#include "types.h"

static inline Vec3 operator+(Vec3 a, Vec3 b) { return {a.x + b.x, a.y + b.y, a.z + b.z}; }
static inline Vec3 operator-(Vec3 a, Vec3 b) { return {a.x - b.x, a.y - b.y, a.z - b.z}; }
static inline Vec3 operator*(Vec3 a, float s) { return {a.x * s, a.y * s, a.z * s}; }
static inline float length(Vec3 a) { return sqrtf(a.x * a.x + a.y * a.y + a.z * a.z); }
static inline Vec3 cross(Vec3 a, Vec3 b) { return {a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x}; }
static inline Vec3 lerp(Vec3 a, Vec3 b, float t) { return a + (b - a) * t; }
static inline float clampf(float v, float lo, float hi) { return fmaxf(fminf(v, hi), lo); }

static const Quat kIdentity = {0.0f, 0.0f, 0.0f, 1.0f};     // constant 0010da40
static inline Quat conj(Quat q) { return {-q.x, -q.y, -q.z, q.w}; }

// v + w * t + xyz x t with t = 2 * (xyz x v)
static inline Vec3 rotate(Quat q, Vec3 v) {
    const Vec3 a = {q.x, q.y, q.z}, t = cross(a, v) * 2.0f;
    return v + t * q.w + cross(a, t);
}
static inline Quat mul(Quat a, Quat b) {
    return {a.w * b.x + a.x * b.w + a.y * b.z - a.z * b.y, a.w * b.y + a.y * b.w + a.z * b.x - a.x * b.z,
            a.w * b.z + a.z * b.w + a.x * b.y - a.y * b.x, a.w * b.w - a.x * b.x - a.y * b.y - a.z * b.z};
}
static inline Quat aboutX(float half) { return {sinf(half), 0.0f, 0.0f, cosf(half)}; }    // binary: one sincosf
static inline Quat aboutY(float half) { return {0.0f, sinf(half), 0.0f, cosf(half)}; }

// Linear mix by the shorter way, then normalised; identity when the sum is shorter than 1e-6.
static inline Quat nlerp(Quat a, Quat b, float t) {
    if (a.x * b.x + a.y * b.y + a.z * b.z + a.w * b.w < 0.0f) b = {-b.x, -b.y, -b.z, -b.w};
    const Quat q = {a.x + t * (b.x - a.x), a.y + t * (b.y - a.y), a.z + t * (b.z - a.z), a.w + t * (b.w - a.w)};
    const float n = sqrtf(q.x * q.x + q.y * q.y + q.z * q.z + q.w * q.w);
    return n > 1e-6f ? Quat{q.x / n, q.y / n, q.z / n, q.w / n} : kIdentity;
}

static inline Mat4 poseMatrix(Quat q, Vec3 t) {
    return {{(q.z * q.z + q.y * q.y) * -2.0f + 1.0f, 2.0f * (q.z * q.w + q.y * q.x), 2.0f * (q.x * q.z - q.y * q.w), 0.0f,
             2.0f * (q.x * q.y - q.z * q.w), (q.z * q.z + q.x * q.x) * -2.0f + 1.0f, 2.0f * (q.x * q.w + q.z * q.y), 0.0f,
             2.0f * (q.y * q.w + q.z * q.x), 2.0f * (q.y * q.z - q.x * q.w), (q.y * q.y + q.x * q.x) * -2.0f + 1.0f, 0.0f,
             t.x, t.y, t.z, 1.0f}};
}
static inline Mat4 mul(const Mat4& a, const Mat4& b) {
    Mat4 r;
    for (int c = 0; c < 4; ++c)
        for (int i = 0; i < 4; ++i)
            r.m[c * 4 + i] = a.m[i] * b.m[c * 4] + a.m[4 + i] * b.m[c * 4 + 1] + a.m[8 + i] * b.m[c * 4 + 2] +
                             a.m[12 + i] * b.m[c * 4 + 3];
    return r;
}
static inline Vec3 transformPoint(const Mat4& a, Vec3 p) {
    return {a.m[12] + p.z * a.m[8] + p.x * a.m[0] + p.y * a.m[4], a.m[13] + p.z * a.m[9] + p.x * a.m[1] + p.y * a.m[5],
            a.m[14] + p.z * a.m[10] + p.x * a.m[2] + p.y * a.m[6]};
}
