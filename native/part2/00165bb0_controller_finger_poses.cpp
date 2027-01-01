// Fingers of the hands that hold the controllers: mixes stored poses by the state of the buttons.
// Drawn by 0017e174.
#include "hand_state.h"

extern float g_001ce440[2];          // smoothed "index finger on the trigger" 0 .. 1

// @001814ac  out[j] = mix of a[j] and b[j] for the joints first..last. Positions linear, rotations by the
// shorter way, linear and normalised. (The binary has the same loop twice, once for four joints at a time.)
void fn_001814ac(float t, HandPoseJoint* out, const HandPoseJoint* a, const HandPoseJoint* b, int first, int last) {
    for (int j = first; j <= last; ++j) {
        const Vec3 p = a[j].p + (b[j].p - a[j].p) * t;
        const Quat p0 = a[j].q;
        Quat q = b[j].q;
        if (p0.x * q.x + p0.y * q.y + p0.z * q.z + p0.w * q.w < 0.0f) q = {-q.x, -q.y, -q.z, -q.w};
        q = {p0.x + t * (q.x - p0.x), p0.y + t * (q.y - p0.y), p0.z + t * (q.z - p0.z), p0.w + t * (q.w - p0.w)};
        const float n = sqrtf(q.x * q.x + q.y * q.y + q.z * q.z + q.w * q.w);
        out[j] = {p, {q.x / n, q.y / n, q.z / n, q.w / n}};
    }
}

// Poses of the library (number = index in g_001c5678[side]). Names from their use here, UNSURE beyond that:
// 0 open hand, 1 index finger on the trigger, 2 trigger pulled, 3 index finger away, 4 grip open, 5 grip closed,
// 6 thumb touches the rest, 7 thumb up, 8/9 thumb on button 1 up/down, 10/11 button 2, 12/13 both buttons,
// 14 menu button (left hand), 15 stick in the middle, 16..23 stick pushed in eight directions, clockwise from up.
//
// Field offsets in HandInput (g_001c0628 + n); the smoothed touch states from +0x5c on are filled by 0014a984.
static float in(int side, int offset) { return *(const float*)((const uint8_t*)&g_001c0628[side] + offset); }

// @00165bb0
void fn_00165bb0(float dt) {
    if (!g_001cdf06) return;
    const float kIndex = fminf(dt * 14.0f, 1.0f), kPose = fminf(dt * 22.0f, 1.0f);
    const float menuButton = g_001c0628[0].button[2];                                    // g_001c0680
    for (int s = 0; s < 2; ++s) {
        if (!g_001c0628[s].gripValid || !g_001c0628[s].isController) { g_001cdf80[s] = false; continue; }
        const auto& P = g_001c5678[s];
        HandPoseJoint pose[26], tmp[26];
        memcpy(pose, P[0], sizeof pose);

        // index finger, joints 6..10
        const float trigger = g_001c0628[s].trigger;
        const float onTrigger = in(s, 0x74) > 0.5f || trigger > 0.02f ? 1.0f : 0.0f;
        g_001ce440[s] += kIndex * (onTrigger - g_001ce440[s]);
        fn_001814ac(trigger, tmp, P[1], P[2], 6, 10);
        fn_001814ac(g_001ce440[s], pose, P[3], tmp, 6, 10);
        // middle, ring and little finger, joints 11..25
        fn_001814ac(g_001c0628[s].squeeze, pose, P[4], P[5], 11, 25);

        // thumb, joints 2..5
        const float b1 = g_001c0628[s].button[0], b2 = g_001c0628[s].button[1];
        const float sy = g_001c0628[s].stickY, sx = g_001c0628[s].stickX;
        const bool on1 = in(s, 0x68) > 0.5f || b1 > 0.5f, on2 = in(s, 0x6c) > 0.5f || b2 > 0.5f;
        const float push = fminf(sqrtf(sy * sy + sx * sx), 1.0f);
        const bool onStick = in(s, 0x70) > 0.5f || in(s, 0x5c) > 0.5f || push > 0.1f;
        if (on1 && on2) {
            const int n = b1 > 0.5f || b2 > 0.5f ? 13 : 12;
            fn_001814ac(0.0f, pose, P[n], P[n], 2, 5);
        } else if (on1) {
            fn_001814ac(b1, pose, P[8], P[9], 2, 5);
        } else if (on2) {
            fn_001814ac(b2, pose, P[10], P[11], 2, 5);
        } else if (onStick) {
            float deg = atan2f(sx, sy) * 180.0f / 3.1415927f;
            if (deg < 0.0f) deg += 360.0f;
            const float sector = deg / 45.0f;
            const int i = (int)sector & 7;
            fn_001814ac(sector - (float)(int)sector, tmp, P[16 + i], P[16 + (i + 1) % 8], 2, 5);
            fn_001814ac(push, pose, P[15], tmp, 2, 5);
        } else {
            const int n = s == 0 && menuButton > 0.5f ? 14 : in(s, 0x78) > 0.5f ? 6 : 7;
            fn_001814ac(0.0f, pose, P[n], P[n], 2, 5);
        }

        if (!g_001cdf80[s]) { memcpy(g_001cffd0[s], pose, sizeof pose); g_001cdf80[s] = true; }
        else fn_001814ac(kPose, g_001cffd0[s], g_001cffd0[s], pose, 0, 25);
    }
}

// @001689bc  World position of one joint of that hand.
Vec3 fn_001689bc(unsigned side, int joint) {
    void fn_00182cf0(const void* controller, int side, Vec3* pos, Quat* rot);
    Vec3 p;
    Quat q;
    fn_00182cf0(g_001c0610[side], (int)side, &p, &q);
    return p + rotate(q, g_001cffd0[side][joint].p);
}
