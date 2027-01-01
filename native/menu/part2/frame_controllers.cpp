// Part of 00131f08: controllers of the layer (001325fc .. 00132eac) and the hands drawn on them (.. 00133310).
#include "frame_update.h"
#include "vec_math.h"
#include <cstring>

// The binary repeats these blocks for every action.
static float readFloat(const FrameContext& f, XrAction action) {
    if (!action) return 0.0f;
    XrActionStateFloat state{XR_TYPE_ACTION_STATE_FLOAT};
    XrActionStateGetInfo info{XR_TYPE_ACTION_STATE_GET_INFO, nullptr, action, XR_NULL_PATH};
    return f.getFloat(g_0019a3c0, &info, &state) >= 0 && state.isActive ? state.currentState : 0.0f;
}
static float readBoolean(const FrameContext& f, XrAction action) {
    if (!action) return 0.0f;
    XrActionStateBoolean state{XR_TYPE_ACTION_STATE_BOOLEAN};
    XrActionStateGetInfo info{XR_TYPE_ACTION_STATE_GET_INFO, nullptr, action, XR_NULL_PATH};
    return f.getBoolean(g_0019a3c0, &info, &state) >= 0 && state.isActive && state.currentState == 1 ? 1.0f : 0.0f;
}
// The position must be valid and tracked. Rotation flags are not looked at. Otherwise pos and rot keep their value.
static bool readPose(const FrameContext& f, XrSpace space, Vec3* pos, Quat* rot) {
    if (!space || !g_0019a4d8) return false;
    XrSpaceLocation loc{XR_TYPE_SPACE_LOCATION};
    if (f.locateSpace(space, g_0019a4d8, f.time, &loc) < 0) return false;
    if (!(loc.locationFlags & XR_SPACE_LOCATION_POSITION_VALID_BIT)) return false;
    if (!(loc.locationFlags & XR_SPACE_LOCATION_POSITION_TRACKED_BIT)) return false;
    *pos = {loc.pose.position.x, loc.pose.position.y, loc.pose.position.z};
    *rot = {loc.pose.orientation.x, loc.pose.orientation.y, loc.pose.orientation.z, loc.pose.orientation.w};
    return true;
}

// @00132b40, @00132d3c  A hand without controller plays the controller. g_0019a850 is not taken here.
static void fromBareHand(ControllerInput& c, const BareHand& h) {
    if (c.aimValid || !h.tracked) return;
    c.aimValid = c.gripValid = c.isBareHand = 1;
    c.aimPos = h.aimPos;
    c.aimRot = h.aimRot;
    c.gripPos = h.gripPos;
    c.gripRot = h.gripRot;
    c.trigger = c.trigger2 = h.trigger;
    c.squeeze = c.squeeze2 = h.squeeze;
    c.stickX = h.stickX;
    c.stickY = h.stickY;
    c.button1 = h.button1 ? 1.0f : 0.0f;
    c.button2 = h.button2 ? 1.0f : 0.0f;
}

void stageReadControllers(FrameContext& f) {
    ControllerInput in[2] = {g_0019a610[0], g_0019a610[1]};
    if (f.locateSpace && g_0019a709 && g_0019a3c0 && f.getBoolean && f.getFloat) {
        const ShimActions& a = g_0019a4f8;
        for (int h = 0; h < 2; ++h) {
            ControllerInput& c = in[h];
            c.isBareHand = 0;
            c.aimValid = readPose(f, g_0019a5f0[h], &c.aimPos, &c.aimRot);
            c.gripValid = readPose(f, g_0019a600[h], &c.gripPos, &c.gripRot);
            c.trigger = readFloat(f, a.trigger[h]);
            c.squeeze = readFloat(f, a.squeeze[h]);
            c.stickX = readFloat(f, a.stickX[h]);
            c.stickY = readFloat(f, a.stickY[h]);
            c.button1 = readBoolean(f, a.button1[h]);
            c.button2 = readBoolean(f, a.button2[h]);
            c.stickClick = readBoolean(f, a.stickClick[h]);
            c.trigger2 = c.trigger;
            c.squeeze2 = c.squeeze;
            c.touch1 = readBoolean(f, a.touch[h].button1);
            c.touch2 = readBoolean(f, a.touch[h].button2);
            c.touchStick = readBoolean(f, a.touch[h].stick);
            c.touchTrigger = readBoolean(f, a.touch[h].trigger);
            c.touchRest = readBoolean(f, a.touch[h].rest);
        }
    }
    for (int h = 0; h < 2; ++h) {
        fromBareHand(in[h], g_0019a878[h]);
        g_0019a610[h] = in[h];
    }

    // @00132e64  libmetulas_xr.so decides which hands may point. The function is called twice when it does not return 0.
    if (g_001a4414) {
        if (g_001a4530() == 0) g_0019a610[1].aimValid = g_0019a610[0].aimValid = 0;
        else if (g_001a4414 && g_001a4530() == 1) g_0019a610[0].aimValid = 0;
    }
}

// Poses of the library: 0 open hand, 1 index finger on the trigger, 2 trigger pulled, 3 index finger away, 4 grip open,
// 5 grip closed, 6 thumb on the rest, 7 thumb up, 8/9 button 1 up/down, 10/11 button 2, 12/13 both buttons,
// 14 menu button (left hand), 15 stick in the middle, 16..23 stick pushed, clockwise from up.
// Joints: 2..5 thumb, 6..10 index finger, 11..25 the others. Same code as 00165bb0 of the main library.
void stageControllerHands(float dt) {
    if (!g_0019a26c) return;
    const float menu = g_0019a610[0].menu;
    const float kIndex = fminf(dt * 14.0f, 1.0f), kPose = fminf(dt * 22.0f, 1.0f);
    for (int s = 0; s < 2; ++s) {
        const ControllerInput& c = g_0019a610[s];
        if (!c.aimValid && !c.gripValid) { g_0019a26d[s] = false; continue; }
        const HandPose* P = g_0019143c[s].pose;
        HandPose pose, tmp;
        memcpy(pose, P[0], sizeof pose);

        const float onTrigger = c.touchTrigger > 0.5f || c.trigger > 0.02f ? 1.0f : 0.0f;
        g_0019a270[s] += kIndex * (onTrigger - g_0019a270[s]);
        fn_00151824_blendHandPose(c.trigger, tmp, P[1], P[2], 6, 10);
        fn_00151824_blendHandPose(g_0019a270[s], pose, P[3], tmp, 6, 10);
        fn_00151824_blendHandPose(c.squeeze, pose, P[4], P[5], 11, 25);

        const bool on1 = c.touch1 > 0.5f || c.button1 > 0.5f, on2 = c.touch2 > 0.5f || c.button2 > 0.5f;
        const float push = fminf(sqrtf(c.stickX * c.stickX + c.stickY * c.stickY), 1.0f);
        const bool onStick = c.touchStick > 0.5f || c.stickClick > 0.5f || push > 0.1f;
        if (on1 && on2) {
            const int n = c.button1 > 0.5f || c.button2 > 0.5f ? 13 : 12;
            fn_00151824_blendHandPose(0.0f, pose, P[n], P[n], 2, 5);
        } else if (on1) {
            fn_00151824_blendHandPose(c.button1, pose, P[8], P[9], 2, 5);
        } else if (on2) {
            fn_00151824_blendHandPose(c.button2, pose, P[10], P[11], 2, 5);
        } else if (onStick) {
            float deg = atan2f(c.stickX, c.stickY) * 180.0f / 3.1415927f;
            if (deg < 0.0f) deg += 360.0f;
            const float sector = deg / 45.0f;
            const int i = (int)sector & 7;
            fn_00151824_blendHandPose(sector - floorf(sector), tmp, P[16 + i], P[16 + (i + 1) % 8], 2, 5);
            fn_00151824_blendHandPose(push, pose, P[15], tmp, 2, 5);
        } else {
            const int n = s == 0 && menu > 0.5f ? 14 : c.touchRest > 0.5f ? 6 : 7;
            fn_00151824_blendHandPose(0.0f, pose, P[n], P[n], 2, 5);
        }

        if (!g_0019a26d[s]) { memcpy(g_00199cbc[s], pose, sizeof pose); g_0019a26d[s] = true; }
        else fn_00151824_blendHandPose(kPose, g_00199cbc[s], g_00199cbc[s], pose, 0, 25);
    }
}
