// JNI functions of MainActivity, second half: phone, tablet and VR box mode. Plus the head sensor reader.
// All values live in one block g_001c0d64..g_001c1070 behind mutex g_001c1094; the frame function copies it once per frame.
#include "part1_common.h"
#define JFN(ret, name) extern "C" JNIEXPORT ret JNICALL Java_com_stormwiwormpi_metulas_MainActivity_##name

struct PhoneHand {                     // 0x110, g_001c0df8[2], written by nativePhoneHandLandmarks
    uint8_t seen;                      // +00
    uint8_t flag;                      // +01 last boolean of the call; Java (o/m2.1, field n): distance was measured, otherwise a fixed 0.44. Written here, never read in this library
    uint8_t pad[2];
    float   a, b, c;                   // +04 the floats p2, p3, p4: position of the hand in head space (x, y, z), see 00156c3c
    float   d;                         // +10 the float p6: pinch strength, see 00156c3c
    Vec3    points[21];                // +14 landmarks of the camera hand tracker
};
extern std::mutex g_001c1094;
extern bool  g_001c0d64;               // VR box mode (two eyes with lens correction)
extern bool  g_001c0d65;               // click by looking
extern float g_001c0d68;               // eye distance in mm, 52..76
extern float g_001c0d6c;               // lens distortion k, 0..0.4 (0..0.35 through nativeSetVrBoxDistortion)
extern float g_001c0d70;               // lens option, 0..0.25
extern float g_001c0d74;               // lens option, 0.55..1.35
extern float g_001c0d78, g_001c0d7c;   // lens shift: -0.22..0.22 and 0..1 (limits from 0010e740 and 0010e7f8)
extern float g_001c0d80;               // half field of view of the VR box in radians, 0.58..1.08
extern bool  g_001c0d84, g_001c0d85, g_001c0d86, g_001c0d87;   // camera hands, camera passthrough, standing, left handed
extern float g_001c0d88;               // look sensitivity 0.4..2.4
extern bool  g_001c0d90, g_001c0d91;   // controller buttons on screen; head sensor on
extern int   g_001c0d94;               // display rotation 0..3
extern float g_001c0d98, g_001c0d9c;   // yaw and pitch from touch or stick
extern float g_001c0da0;  extern bool g_001c0da4;   // yaw of the sensor that counts as forward; it is set
extern Quat  g_001c0da8;  extern bool g_001c0db8;   // raw sensor rotation; valid
extern ASensorEventQueue* g_001c0dd0;
extern PhoneHand g_001c0df8[2];
extern bool  g_001c1018, g_001c1019, g_001c101a, g_001c101b;   // finger down; tap waiting; finger looks around; drag is inverted
extern bool  g_001c101c, g_001c101d, g_001c101e, g_001c101f;   // finger began on a panel; finger scrolls; scroll ended; started with two fingers
extern bool  g_001c1020, g_001c1021, g_001c1022;               // drags a window; volume key trigger; aim mode
extern float g_001c1024, g_001c1028;   // aim offset
extern float g_001c102c, g_001c1030;   // move stick
extern float g_001c1034, g_001c1038;   // look stick
extern float g_001c103c;               // scroll button
extern bool  g_001c1040[7];            // on-screen buttons; order of nativePhoneButtonsEx
extern int   g_001c1048;               // number of fingers
extern float g_001c104c, g_001c1050, g_001c1054, g_001c1058, g_001c105c, g_001c1060;   // finger now, at the start, last (0..1)
extern double g_001c1068;              // time of the touch start in ms
extern float g_001c1070;               // scroll that the frame code takes, -0.85..0.85
#define LOCK std::lock_guard<std::mutex> lock(g_001c1094)

// @0013f804
JFN(void, nativeSetVrBox)(JNIEnv*, jclass, jboolean on) {
    LOCK; g_001c0d64 = on; if (on) { g_001c0da4 = false; g_001c0d91 = true; g_001c0d98 = g_001c0d9c = 0; }
}
// @0013f860
JFN(void, nativeSetPhoneGyro)(JNIEnv*, jclass, jboolean on) { LOCK; g_001c0d91 = on; if (on) { g_001c0da4 = false; g_001c0d9c = 0; } }
// @0013f8b4
JFN(void, nativeSetDisplayRotation)(JNIEnv*, jclass, jint r) { LOCK; if (g_001c0d94 != r) { g_001c0da4 = false; g_001c0d94 = r; } }
// @0013f8fc
JFN(void, nativeSetVrBoxGazeClick)(JNIEnv*, jclass, jboolean on) { LOCK; g_001c0d65 = on; }
// @0013f938  not declared in Java any more
JFN(void, nativeSetVrBoxIpd)(JNIEnv*, jclass, jfloat mm) { LOCK; g_001c0d68 = clampf(mm, 52, 76); }
// @0013f98c
JFN(void, nativeSetVrBoxOptics)(JNIEnv*, jclass, jfloat ipd, jfloat k, jfloat c, jfloat d, jfloat x, jfloat y, jfloat fov) {
    LOCK; g_001c0d68 = clampf(ipd, 52, 76); g_001c0d6c = clampf(k, 0, 0.4f); g_001c0d70 = clampf(c, 0, 0.25f); g_001c0d74 = clampf(d, 0.55f, 1.35f);
    g_001c0d78 = clampf(x, -0.22f, 0.22f); g_001c0d7c = clampf(y, 0, 1); g_001c0d80 = clampf(fov, 0.58f, 1.08f);
}
// @001403a0  not declared in Java any more
JFN(void, nativeSetVrBoxDistortion)(JNIEnv*, jclass, jfloat k) { LOCK; g_001c0d6c = clampf(k, 0, 0.35f); }
// @0013fa60
JFN(void, nativePhoneHwTrigger)(JNIEnv*, jclass, jboolean down) { LOCK; g_001c1021 = down; }
// @0013fa9c
JFN(void, nativeSetPhoneCtrlUi)(JNIEnv*, jclass, jboolean on) { LOCK; g_001c0d90 = on; if (!on) g_001c1024 = g_001c1028 = 0; }
// @0013fb00
JFN(void, nativeSetPhoneAimMode)(JNIEnv*, jclass, jboolean on) { LOCK; g_001c1022 = on; if (!on) g_001c1024 = g_001c1028 = 0; }
// @0013fb64  not declared in Java any more
JFN(void, nativePhoneScrollBtn)(JNIEnv*, jclass, jfloat v) { LOCK; g_001c103c = v; }
// @0013fba0
JFN(void, nativePhoneMoveStick)(JNIEnv*, jclass, jfloat x, jfloat y) { LOCK; g_001c102c = clampf(x, -1, 1); g_001c1030 = clampf(y, -1, 1); }
// @0013fbf4
JFN(void, nativePhoneLookStick)(JNIEnv*, jclass, jfloat x, jfloat y) { LOCK; g_001c1034 = clampf(x, -1, 1); g_001c1038 = clampf(y, -1, 1); }
// @0013fc48  old form with five buttons, not declared in Java any more
JFN(void, nativePhoneButtons)(JNIEnv*, jclass, jboolean a, jboolean b, jboolean c, jboolean d, jboolean e) {
    LOCK; g_001c1040[0] = a; g_001c1040[2] = b; g_001c1040[4] = c; g_001c1040[5] = d; g_001c1040[6] = e;
}
// @0013fcd4
JFN(void, nativePhoneButtonsEx)(JNIEnv*, jclass, jboolean a, jboolean b, jboolean c, jboolean d, jboolean e, jboolean f, jboolean g) {
    LOCK; bool v[7] = {a != 0, b != 0, c != 0, d != 0, e != 0, f != 0, g != 0}; memcpy(g_001c1040, v, 7);
}
// @0013fd88
JFN(void, nativeSetPhoneCamHands)(JNIEnv*, jclass, jboolean on) { LOCK; g_001c0d84 = on; }
// @001404c8
JFN(void, nativeSetPhonePassthrough)(JNIEnv*, jclass, jboolean on) { LOCK; g_001c0d85 = on; }
// @00140450
JFN(void, nativeSetPhoneStanding)(JNIEnv*, jclass, jboolean on) { LOCK; g_001c0d86 = on; }
// @0014048c
JFN(void, nativeSetPhoneLeftHanded)(JNIEnv*, jclass, jboolean on) { LOCK; g_001c0d87 = on; }
// @001403f4
JFN(void, nativeSetPhoneGyroSens)(JNIEnv*, jclass, jfloat v) { LOCK; g_001c0d88 = clampf(v, 0.4f, 2.4f); }
// @00140504
JFN(void, nativeSetPhoneInvertDrag)(JNIEnv*, jclass, jboolean on) { LOCK; g_001c101b = on; }
// @0013fdc4
JFN(void, nativePhoneRecenter)(JNIEnv*, jclass) {
    LOCK; g_001c0da4 = false; g_001c0d98 = g_001c0d9c = 0; g_001c1024 = g_001c1028 = 0; g_001c0c31 = true;
}

// @0013fe1c  phase 0 down, 1 up, 2 move, 3 another finger. Positions are 0..1 of the view.
static void phoneTouch(float x, float y, int phase, int fingers) {
    LOCK;
    double now = nowMs();
    float lastX = g_001c105c, lastY = g_001c1060;
    g_001c1048 = fingers; g_001c104c = x; g_001c1050 = y;
    if (phase == 3) {
        g_001c105c = x; g_001c1060 = y;
        if (fingers > 1 && !g_001c101a) { g_001c101d = false; g_001c101a = true; }
        return;
    }
    if (phase == 0) {
        g_001c1018 = true; g_001c101a = g_001c101f = fingers > 1; g_001c101e = false; g_001c101c = g_001c101d = false; g_001c1020 = false;
        g_001c1054 = g_001c105c = x; g_001c1058 = g_001c1060 = y; g_001c1068 = now;
        return;
    }
    if (phase != 2) {                                              // up or cancel
        if (!g_001c101c || g_001c101a || g_001c101d) {
            bool quick = now - g_001c1068 < 420.0;                 // a short touch is a click
            if (quick && !g_001c101a && (!g_001c101f || g_001c0d64)) g_001c1019 = true;
        } else g_001c101e = true;
        g_001c1018 = false; g_001c101a = false; g_001c101d = false;
        return;
    }
    bool scrolling;
    if (fingers < 2 || g_001c101a) scrolling = g_001c101d;
    else { g_001c101d = false; g_001c101a = true; scrolling = false; }
    float dy = y - lastY;
    g_001c105c = x; g_001c1060 = y;
    if (!g_001c0d64 && !g_001c101a && !scrolling && !g_001c1020) {  // not decided yet
        float mx = x - g_001c1054, my = y - g_001c1058;
        // NOTE: the binary tests 101f here (not its opposite); kept as it is
        if (!g_001c101f || hypotf(mx, my) <= 0.022f) return;
        if (!g_001c101c || fabsf(my) < fabsf(mx) * 0.7f) { g_001c101a = true; }
        else { g_001c101d = true; scrolling = true; }
    }
    if (!scrolling) {
        if (!g_001c101a) return;
        float s = g_001c101b ? -1.0f : 1.0f;
        g_001c0d9c = clampf(g_001c0d9c + s * dy * 1.55f * g_001c0d88, -1.2f, 1.2f);
        g_001c0d98 += s * (x - lastX) * 2.15f * g_001c0d88;
        return;
    }
    g_001c1070 = clampf(g_001c1070 + dy * 11.0f, -0.85f, 0.85f);
}
// @0013fe10  not declared in Java any more
JFN(void, nativePhoneTouch)(JNIEnv*, jclass, jint phase, jfloat x, jfloat y) { phoneTouch(x, y, phase, 1); }
// @001401d8
JFN(void, nativePhoneTouchEx)(JNIEnv*, jclass, jint phase, jfloat x, jfloat y, jint fingers) { phoneTouch(x, y, phase, fingers); }

// @001401e4  21 landmarks as 63 floats
JFN(void, nativePhoneHandLandmarks)(JNIEnv* e, jclass, jint hand, jboolean seen, jfloat a, jfloat b, jfloat c,
                                    jfloatArray points, jfloat d, jboolean flag) {
    if ((unsigned)hand > 1) return;
    float v[63] = {};
    if (seen && points && e->GetArrayLength(points) >= 63) e->GetFloatArrayRegion(points, 0, 63, v);
    LOCK;
    PhoneHand& h = g_001c0df8[hand];
    h.seen = seen != 0; h.flag = flag != 0; h.a = a; h.b = b; h.c = c; h.d = d;
    if (seen) memcpy(h.points, v, sizeof v);
}

// ---------------------------------------------------------------- head sensor
extern float   g_001ce1dc;             // last sensor yaw
extern int64_t g_001ce3e8;             // its time stamp
extern int     g_001bbb84;             // display rotation at that time
// @0014a418  Reads rotation vector (type 11) and game rotation vector (type 15) events.
void fn_0014a418_readHeadSensor() {
    if (!g_001c0dd0) return;
    static const Quat base = {-0.70710677f, 0, 0, 0.70710683f};             // g_001ce520: sensor z up -> y up
    // rotation about z for display rotation 1, 2, 3: -90, 180, +90 degrees (tables 0012335c, 00123368, 00123374)
    static const Quat turn[3] = {{0, 0, -0.70710677f, 0.7071068f}, {0, 0, 1, -4.3711388e-08f}, {0, 0, 0.70710677f, 0.7071068f}};
    ASensorEvent ev[16]; int n;
    while ((n = ASensorEventQueue_getEvents(g_001c0dd0, ev, 16)) > 0) {
        for (int i = 0; i < n; i++) {
            if ((ev[i].type | 4) != 0xf) continue;
            float x = ev[i].data[0], y = ev[i].data[1], z = ev[i].data[2], w = ev[i].data[3];
            float l2 = y*y + x*x + z*z;
            if (l2 > 1e-06f && w == 0.0f && l2 <= 1.01f) w = sqrtf(fmaxf(1.0f - l2, 0.0f));   // old sensors do not give w
            float l = sqrtf(l2 + w*w);
            if (l < 1e-05f) continue;
            Quat q{x / l, y / l, z / l, w / l};
            g_001c0da8 = q;
            auto toView = [&](Quat s) { return mul(base, mul(s, (unsigned)(g_001c0d94 - 1) < 3 ? turn[g_001c0d94 - 1] : Quat{0, 0, 0, 1})); };
            Vec3 f = rotate(toView(q), {0, 0, -1});
            float yaw = atan2f(-f.x, -f.z);
            int64_t prevTime = g_001ce3e8;
            float step = remainderf(yaw - g_001ce1dc, 6.2831855f);
            g_001ce1dc = yaw; g_001ce3e8 = ev[i].timestamp;
            if (!g_001c0da4) {                                     // this direction becomes forward
                g_001bbb84 = g_001c0d94; g_001c0da0 = yaw; g_001c0da4 = true;
            } else {
                // A yaw jump of more than 0.25 rad that is also faster than 30 rad/s is a compass correction: hide it.
                if (g_001bbb84 == g_001c0d94 && fabsf(f.y) < 0.9f &&
                    fabsf(step) > 0.25f && fabsf(step) > (ev[i].timestamp - prevTime) * 1e-09f * 30.0f) g_001c0da0 += step;
                g_001bbb84 = g_001c0d94;
            }
            g_001c0db8 = true;
        }
    }
}
