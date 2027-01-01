// Controller helpers.
//   FUN_00182bbc  quatFromMatrix
//   FUN_00182cf0  controllerModelPose: pose of the hand wrist for a tracked controller

#include <cmath>
#include <cstdint>
#include <cstring>
#include <sys/system_properties.h>

struct Vec3 { float x, y, z; };
struct Quat { float x, y, z, w; };
static inline Vec3 rotate(Quat q, Vec3 v) {     // v + w*t + q x t, t = 2 * (q x v); inlined in the original
    Vec3 t{2 * (q.y * v.z - q.z * v.y), 2 * (q.z * v.x - q.x * v.z), 2 * (q.x * v.y - q.y * v.x)};
    return {v.x + q.w * t.x + q.y * t.z - q.z * t.y,
            v.y + q.w * t.y + q.z * t.x - q.x * t.z,
            v.z + q.w * t.z + q.x * t.y - q.y * t.x};
}
static inline Quat mul(Quat a, Quat b) {
    return {a.w * b.x + a.x * b.w + a.y * b.z - a.z * b.y,
            a.w * b.y - a.x * b.z + a.y * b.w + a.z * b.x,
            a.w * b.z + a.x * b.y - a.y * b.x + a.z * b.w,
            a.w * b.w - a.x * b.x - a.y * b.y - a.z * b.z};
}

// @00182bbc  Rotation matrix -> quaternion. The matrix is given by its first two columns;
// the third is their cross product. a = column 0, b = column 1. Result in s0..s3 (x, y, z, w).
Quat FUN_00182bbc(Vec3 a, Vec3 b) {
    const float m22 = a.x * b.y - a.y * b.x;
    const float m02 = a.y * b.z - a.z * b.y;
    const float m12 = a.z * b.x - a.x * b.z;
    const float trace = a.x + b.y + m22;
    if (trace > 0.0f) {
        float s = std::sqrt(trace + 1.0f) * 2.0f;
        return {(b.z - m12) / s, (m02 - a.z) / s, (a.y - b.x) / s, s * 0.25f};
    }
    if (a.x > b.y && a.x > m22) {
        float s = std::sqrt(a.x + 1.0f - b.y - m22) * 2.0f;
        return {s * 0.25f, (a.y + b.x) / s, (a.z + m02) / s, (b.z - m12) / s};
    }
    if (b.y > m22) {
        float s = std::sqrt(b.y + 1.0f - a.x - m22) * 2.0f;
        return {(a.y + b.x) / s, s * 0.25f, (b.z + m12) / s, (m02 - a.z) / s};
    }
    float s = std::sqrt(m22 + 1.0f - a.x - b.y) * 2.0f;
    return {(a.z + m02) / s, (b.z + m12) / s, s * 0.25f, (a.y - b.x) / s};
}

// Controller state, stride 0xb8: left g_001c0610, right g_001c06c8.
struct ControllerState {
    uint8_t pad00[0x18];
    uint8_t f18;            // 18 UNSURE
    uint8_t active;         // 19 pose valid
    uint8_t pad1a[2];
    Vec3 aimPos;            // 1c
    Vec3 gripPos;           // 28
    Quat aimRot;            // 34
    Quat gripRot;           // 44
    uint8_t pad54[0x40];    // 54 inputs. UNSURE: 54 and 58 are two floats passed to FUN_00167ca8
    uint8_t handPoseValid;  // 94
    uint8_t pad95[3];
    Vec3 handPos;           // 98 second pose, used when the controller offset table does not apply
    Quat handRot;           // a4 starts at identity
    float fb4;              // b4
};
static_assert(sizeof(ControllerState) == 0xb8, "stride");

// @001226d8  Wrist position and rotation in the grip frame: [controller kind 0..7][0 = left, 1 = right].
struct Offset { Vec3 pos; Quat rot; };
static const Offset kWristInGrip[8][2] = {
    {{{ 0.0028f, -0.0178f, -0.0465f}, {-0.4555f, -0.0294f,  0.0969f, 0.8844f}}, {{-0.0026f, -0.0174f, -0.0466f}, {-0.4572f,  0.0290f, -0.1072f, 0.8824f}}},
    {{{ 0.0017f, -0.0201f, -0.0433f}, {-0.4901f,  0.0015f,  0.0808f, 0.8679f}}, {{-0.0016f, -0.0196f, -0.0433f}, {-0.4921f, -0.0014f, -0.0910f, 0.8658f}}},
    {{{ 0.0029f, -0.0203f, -0.0496f}, {-0.4979f, -0.0301f,  0.1127f, 0.8594f}}, {{-0.0027f, -0.0199f, -0.0496f}, {-0.4994f,  0.0302f, -0.1230f, 0.8571f}}},
    {{{ 0.0018f, -0.0194f, -0.0497f}, {-0.4724f, -0.0319f,  0.1236f, 0.8721f}}, {{-0.0016f, -0.0190f, -0.0497f}, {-0.4739f,  0.0317f, -0.1339f, 0.8698f}}},
    {{{ 0.0044f, -0.0144f, -0.0422f}, {-0.4568f, -0.0111f, -0.0263f, 0.8891f}}, {{-0.0042f, -0.0139f, -0.0422f}, {-0.4593f,  0.0111f,  0.0159f, 0.8881f}}},
    {{{ 0.0040f, -0.0216f, -0.0500f}, {-0.4327f, -0.0864f,  0.1448f, 0.8856f}}, {{-0.0038f, -0.0211f, -0.0500f}, {-0.4336f,  0.0856f, -0.1552f, 0.8835f}}},
    {{{-0.0112f, -0.0235f, -0.0487f}, {-0.4979f, -0.0301f,  0.1127f, 0.8594f}}, {{ 0.0113f, -0.0234f, -0.0486f}, {-0.4994f,  0.0302f, -0.1230f, 0.8571f}}},
    {{{ 0.0106f, -0.0175f, -0.0549f}, {-0.4504f, -0.1277f,  0.1113f, 0.8766f}}, {{-0.0103f, -0.0170f, -0.0549f}, {-0.4511f,  0.1272f, -0.1218f, 0.8749f}}},
};

extern int32_t g_001bbc60;  // cached "is Quest 3": -1 not asked yet, 0 no, 1 yes
extern uint8_t g_001cdf08;  // UNSURE: when set, the table is not used (never written by plain name in the library)
extern float   g_001c0cbc;  // settings[23] of Java frame(FF)[F (block starts at g_001c0c60): controller model kind 0..7
extern float   g_001ce1f0, g_001ce1f4, g_001bbbb8;              // general offset position x, y, z
extern float   g_001ce1e4, g_001ce1e8, g_001ce1ec, g_001bbbb4;  // general offset rotation x, y, z, w

// @00182cf0
void FUN_00182cf0(const ControllerState* c, uint32_t hand, Vec3* outPos, Quat* outRot) {
    if (c->active) {
        if (g_001bbc60 < 0) {
            char model[92] = {0};                       // PROP_VALUE_MAX
            __system_property_get("ro.product.model", model);
            g_001bbc60 = strstr(model, "Quest 3") != nullptr;
        }
        if (g_001bbc60 == 1 && g_001cdf08 == 0) {
            uint32_t kind = (uint32_t)lroundf(g_001c0cbc);   // fcvtas: round to nearest
            if (kind >= 8) kind = 2;
            const Offset& o = kWristInGrip[kind][hand];
            Vec3 r = rotate(c->gripRot, o.pos);
            *outPos = {c->gripPos.x + r.x, c->gripPos.y + r.y, c->gripPos.z + r.z};
            *outRot = mul(c->gripRot, o.rot);
            return;
        }
    }
    Vec3 r = rotate(c->handRot, Vec3{g_001ce1f0, g_001ce1f4, g_001bbbb8});
    *outPos = {c->handPos.x + r.x, c->handPos.y + r.y, c->handPos.z + r.z};
    *outRot = mul(c->handRot, Quat{g_001ce1e4, g_001ce1e8, g_001ce1ec, g_001bbbb4});
}
