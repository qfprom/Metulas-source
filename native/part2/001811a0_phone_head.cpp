// Head orientation without a headset runtime (phone or VR box).
#include "part2_common.h"

extern bool  g_001c0d91;                        // use the rotation sensor
extern int   g_001c0d94;                        // display rotation: 0, 1 = 90, 2 = 180, 3 = 270 degrees
extern float g_001c0d98, g_001c0d9c;            // yaw and pitch from swipes, radians
extern float g_001c0da0;                        // sensor yaw at the last recentre
extern Quat  g_001c0da8;                        // rotation sensor (read by 0014a418, part 1)
extern bool  g_001c0db8;                        // it has a value
extern float g_001ce2b4;                        // extra pitch of the SteamVR windows, 0 in all other menus

// @001811a0
Quat fn_001811a0() {
    const float yaw = g_001c0d98, pitch = g_001c0d9c + g_001ce2b4;
    const Quat tilt{sinf(pitch * 0.5f), 0, 0, cosf(pitch * 0.5f)};
    if (!g_001c0d91 || !g_001c0db8) return mul({0, sinf(yaw * 0.5f), 0, cosf(yaw * 0.5f)}, tilt);

    static const Quat kSensorToWorld{-0.70710677f, 0, 0, 0.70710683f};                     // g_001ce520: z up -> y up
    Quat screen{0, 0, 0, 1};
    if (g_001c0d94 == 1) screen = {0, 0, -0.70710677f, 0.70710683f};
    if (g_001c0d94 == 2) screen = {0, 0, 1, 0};
    if (g_001c0d94 == 3) screen = {0, 0, 0.70710677f, 0.70710683f};
    Quat q = mul(kSensorToWorld, mul(g_001c0da8, screen));
    const float turn = (yaw - g_001c0da0) * 0.5f;
    q = mul({0, sinf(turn), 0, cosf(turn)}, q);
    return fabsf(pitch) > 0.0001f ? mul(q, tilt) : q;
}
