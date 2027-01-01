// FUN_0014a984, part b: the mirror as an object: hover, click, grab, carry, release (0014f620..0014f808, 0014f80c..0014fae0,
// 00150168..00150364). Complete. Not compiled, not run.
// Placing of the glass and the ray test: 00166c08 and 001687ac in part 2.
#include "0014a984_frame.h"

extern Vec3  g_001bbca0; extern Quat g_001bbcec; extern float g_001bbbfc;    // drawn pose and scale
extern Vec3  g_001bbcb0; extern Quat g_001bbcfc;                             // place in the home
extern float g_001ce258, g_001ce25c;   // hover of the glass and of the bar, 0..1
extern bool  g_001cdf30, g_001cdf34;   // glass, bar hovered in the last frame
extern bool  g_001cdf38;               // trigger above 0.6 in the last frame
extern bool  g_001cdf35;               // g_001ce264 is valid
extern float g_001bbbdc;               // distance along the ray at the grab (the pointer of the next frame ends there)
extern float g_001bbbf4;               // distance from the head while it is held
extern float g_001bbbf8;               // height while it is held
extern float g_001ce260, g_001ce264;   // yaw from the aim point to the mirror; smoothed yaw of the mirror

enum { kMirrorClick = 0, kMirrorHover = 1, kMirrorGrab = 2, kMirrorRelease = 3 };      // 4: teleport, see part h
static void mirrorEvent(int e) {       // Java onMirrorEvent(I)V
    if (!g_001bc100) return;
    fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc100, e);
    fn_0014456c_clearException();
}

void a984_mirrorEvents(FrameLocals& f) {
    Controller& c = *f.pc;
    const float haptics = FR[F_HAPTICS];                                     // not limited to 0..1 here
    const bool held0 = g_001cdf25 & 1;
    const bool glass = f.mirrorHit == 1 && !held0, bar = f.mirrorHit == 2 || held0;
    const float k = 1.0f - expf(f.dt * -14.0f);
    g_001ce258 += k * ((glass ? 1.0f : 0.0f) - g_001ce258);
    g_001ce25c += k * ((bar ? 1.0f : 0.0f) - g_001ce25c);
    const bool down = c.trigger > 0.6f;

    if ((glass && !g_001cdf30) || (bar && !g_001cdf34)) {
        if (haptics > 0.01f) fn_00168e28(haptics * 0.14f, g_001c0780, 10000000);
        mirrorEvent(kMirrorHover);
    }

    if (g_001cdf25 == 1) {
        if (c.trigger < 0.4f || f.mirror == 0 || !c.aimValid) {              // let go
            g_001cdf25 = 0;
            g_001bbcb0 = g_001bbca0;
            g_001bbcfc = g_001bbcec;
            g_001cdf35 = false;
            mirrorEvent(kMirrorRelease);
        } else if (f.headValid) {                                            // carry it around the head
            const Vec3 d = rotate(c.aimRot, kForward);
            g_001bbbf4 = fmaxf(fminf(g_001bbbf4 + c.stickY * 0.032f, 4.2f), 1.42f);        // stick: nearer or farther
            const float dist = g_001bbbf4;
            const float yaw = g_001ce260 + atan2f(c.aimPos.x + d.x * dist - f.head.x, c.aimPos.z + d.z * dist - f.head.z);
            const float last = g_001cdf35 ? g_001ce264 : yaw;
            g_001cdf35 = true;
            g_001ce264 = last + k * wrapPi(yaw - last);

            g_001bbca0 = {f.head.x + dist * sinf(g_001ce264), g_001bbbf8, f.head.z + dist * cosf(g_001ce264)};
            const float face = atan2f(f.head.x - g_001bbca0.x, f.head.z - g_001bbca0.z);   // upright, towards the head
            g_001bbcec = aboutY(face);
            g_001bbcb0 = g_001bbca0;
            g_001bbcfc = g_001bbcec;
            // the pointer ends on the bar, 2 mm in front of it
            f.p.end = g_001bbca0 + rotate(g_001bbcec, {0.0f, -(g_001bbbfc * 0.5f) - g_001bbbfc * 0.038f, 0.002f});
            f.p.surface = g_001bbcec;
        }
    } else if (down && !g_001cdf38) {
        if (f.mirrorHit == 2) {
            if (c.aimValid) {                                                // grab the bar
                g_001cdf25 = 1;
                g_001bbbf8 = g_001bbca0.y;
                g_001bbbdc = f.mirrorDist;
                if (f.headValid) {
                    const float dx = g_001bbca0.x - f.head.x, dz = g_001bbca0.z - f.head.z;
                    g_001bbbf4 = fmaxf(sqrtf(dx * dx + dz * dz), 1.42f);
                    const float at = atan2f(dx, dz);
                    const Vec3 d = rotate(c.aimRot, kForward);
                    g_001ce260 = wrapPi(at - atan2f(c.aimPos.x + g_001bbbf4 * d.x - f.head.x, c.aimPos.z + g_001bbbf4 * d.z - f.head.z));
                    g_001ce264 = at;
                } else {
                    g_001ce260 = 0.0f;
                    g_001bbbf4 = 1.65f;
                }
                g_001cdf35 = true;
                if (haptics > 0.01f) fn_00168e28(haptics * 0.35f, g_001c0780, 20000000);
                mirrorEvent(kMirrorGrab);
            }
        } else if (f.mirrorHit == 1) {                                       // click on the glass
            if (haptics > 0.01f) fn_00168e28(haptics * 0.42f, g_001c0780, 22000000);
            mirrorEvent(kMirrorClick);
        }
    }
    g_001cdf30 = glass;
    g_001cdf34 = bar;
    g_001cdf38 = down;
}
