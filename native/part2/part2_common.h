// Shared declarations for the part 2 files (libv40shell.so, 0016133c..00182620).
// All addresses are Ghidra addresses (file virtual address + 0x100000).
// Globals keep their address as their name: g_00xxxxxx. Names of functions outside part 2 are fn_<address>.
// Inline vector/quaternion code of the compiler was folded back into the helpers below; they
// reproduce exactly the arithmetic that appears in the binary.
#pragma once
#include <cmath>
#include <cstdint>
#include <cstring>
#include <string>
#include <mutex>
#include <unordered_map>
#include <vector>
#include <jni.h>
#include <android/log.h>
#include <GLES3/gl32.h>
#include <openxr/openxr.h>

struct Vec2 { float x, y; };
struct Vec3 { float x, y, z; };
struct Vec4 { float x, y, z, w; };
struct Quat { float x, y, z, w; };                 // same order as XrQuaternionf
struct Pose { Quat q; Vec3 p; };                   // same order as XrPosef (0x1c bytes)

inline Vec3 operator+(Vec3 a, Vec3 b) { return {a.x + b.x, a.y + b.y, a.z + b.z}; }
inline Vec3 operator-(Vec3 a, Vec3 b) { return {a.x - b.x, a.y - b.y, a.z - b.z}; }
inline Vec3 operator*(Vec3 a, float s) { return {a.x * s, a.y * s, a.z * s}; }
inline float dot(Vec3 a, Vec3 b) { return a.x * b.x + a.y * b.y + a.z * b.z; }
inline Vec3 cross(Vec3 a, Vec3 b) { return {a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x}; }
inline float length(Vec3 a) { return std::sqrt(dot(a, a)); }
inline Quat conj(Quat q) { return {-q.x, -q.y, -q.z, q.w}; }
inline Vec3 rotate(Quat q, Vec3 v) {               // v + 2w(q x v) + 2 q x (q x v)
    Vec3 u{q.x, q.y, q.z};
    Vec3 t = cross(u, v) * 2.0f;
    return v + t * q.w + cross(u, t);
}
inline Quat mul(Quat a, Quat b) {
    return {a.w * b.x + a.x * b.w + a.y * b.z - a.z * b.y,
            a.w * b.y - a.x * b.z + a.y * b.w + a.z * b.x,
            a.w * b.z + a.x * b.y - a.y * b.x + a.z * b.w,
            a.w * b.w - a.x * b.x - a.y * b.y - a.z * b.z};
}
inline float clampf(float v, float lo, float hi) { return v < lo ? lo : (v > hi ? hi : v); }
inline float clamp01(float v) { return clampf(v, 0.0f, 1.0f); }

// Input state of one controller or hand, stride 0xb8, array g_001c0628[2] (0 = left, 1 = right).
// Filled by the frame functions of part 1. Offsets that part 2 reads:
struct HandInput {
    uint8_t aimValid;      // +0x00  g_001c0628
    uint8_t gripValid;     // +0x01  g_001c0629
    uint8_t pad02[2];
    Vec3 aimPos;           // +0x04  g_001c062c
    Vec3 gripPos;          // +0x10  g_001c0638
    Quat aimQuat;          // +0x1c  g_001c0644
    uint8_t pad2c[0x10];
    float trigger;         // +0x3c  g_001c0664
    float stickY;          // +0x40  g_001c0668
    float stickX;          // +0x44  g_001c066c
    float squeeze;         // +0x48  g_001c0670
    float pad4c;
    float button[3];       // +0x50  g_001c0678/67c/680: press of controller parts 1, 2, 3 (0 .. 1)
    uint8_t pad5c[0x20];
    uint8_t isController;  // +0x7c  g_001c06a4: a held controller, not a tracked hand
    uint8_t rest[0x3b];
};
extern HandInput g_001c0628[2];

extern JNIEnv* g_001bc018;        // JNIEnv of the render thread
extern jobject g_001bc020;        // MainActivity
extern Vec3 g_001bbd50;           // head position (stage space)
extern Quat g_001bbd5c;           // head orientation
extern uint32_t g_001c0780;       // index of the hand that owns the pointer (0 left, 1 right)
