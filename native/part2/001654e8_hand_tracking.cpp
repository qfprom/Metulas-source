// Per-frame OpenXR helpers: hand joints, pinch animation, poses of spaces, buttons, vibration, refresh rate,
// passthrough look.
#define XR_USE_PLATFORM_ANDROID
#define XR_USE_GRAPHICS_API_OPENGL_ES
#include "hand_state.h"
#include <EGL/egl.h>
#include <openxr/openxr_platform.h>

extern XrSession g_001c0448;
extern XrSpace   g_001c0458, g_001c0460;                 // stage space, view space
extern bool      g_001c0d58;                             // true: OpenXR headset, false: phone or VR box
extern XrAction  g_001c05c8;                             // vibration action
extern PFN_xrLocateHandJointsEXT g_001ce3d8;
extern float g_001ce430[2];                              // click flash per hand, 1 at the start of a pinch, falls by 5.5 per second
extern float g_001ce438[2];                              // smoothed pinch strength per hand, 0 .. 1
extern bool  g_001cdf50, g_001cdf54;                     // pinch state of the last frame, left and right
Quat fn_001811a0();                                      // head orientation of the phone mode

// @0016538c  Pose of a space in the stage. False if position or orientation is not valid.
bool fn_0016538c(XrSpace space, XrTime time, Vec3* pos, Quat* rot) {
    if (!g_001c0d58) {
        if (space != g_001c0460) return false;
        *pos = {0.0f, 1.55f, 0.0f};                      // fixed eye height on the phone
        *rot = fn_001811a0();
        return true;
    }
    XrSpaceLocation l{XR_TYPE_SPACE_LOCATION};
    if (XR_FAILED(xrLocateSpace(space, g_001c0458, time, &l))) return false;
    const XrSpaceLocationFlags need = XR_SPACE_LOCATION_ORIENTATION_VALID_BIT | XR_SPACE_LOCATION_POSITION_VALID_BIT;
    if ((l.locationFlags & need) != need) return false;
    memcpy(pos, &l.pose.position, sizeof *pos);
    memcpy(rot, &l.pose.orientation, sizeof *rot);
    return true;
}

// @00165470  True in the frame in which a button goes down.
bool fn_00165470(XrAction action) {
    XrActionStateGetInfo i{XR_TYPE_ACTION_STATE_GET_INFO};
    i.action = action;
    XrActionStateBoolean s{XR_TYPE_ACTION_STATE_BOOLEAN};
    xrGetActionStateBoolean(g_001c0448, &i, &s);
    return s.isActive && s.changedSinceLastSync && s.currentState;
}

// @00168e28  Vibration. duration in nanoseconds (the frame function uses 10, 12, 18, 22 and 25 ms), amplitude 0 .. 1.
void fn_00168e28(float amplitude, int side, XrDuration duration) {
    XrHapticActionInfo i{XR_TYPE_HAPTIC_ACTION_INFO};
    i.action = g_001c05c8;
    i.subactionPath = *(const XrPath*)g_001c0610[side];
    XrHapticVibration v{XR_TYPE_HAPTIC_VIBRATION};
    v.duration = duration;
    v.frequency = XR_FREQUENCY_UNSPECIFIED;              // 0
    v.amplitude = amplitude;
    xrApplyHapticFeedback(g_001c0448, &i, (const XrHapticBaseHeader*)&v);
}

// @001654e8  aimExt: XR_FB_hand_tracking_aim is enabled
void fn_001654e8(XrTime time, bool aimExt) {
    if (!g_001cdf05) return;
    for (int s = 0; s < 2; ++s) {
        HandModel& h = g_001c30f8[s];
        h.pinchStrength = 0;
        h.tracked = h.aimValid = h.indexPinching = h.menuPressed = h.fromController = false;
        if (!h.tracker) continue;

        XrHandTrackingDataSourceStateEXT source{XR_TYPE_HAND_TRACKING_DATA_SOURCE_STATE_EXT};      // 1000428001
        XrHandTrackingAimStateFB aim{XR_TYPE_HAND_TRACKING_AIM_STATE_FB};                          // 1000111001
        void* chain = h.hasDataSource ? &source : nullptr;
        if (aimExt) { aim.next = chain; chain = &aim; }
        XrHandJointLocationEXT joints[XR_HAND_JOINT_COUNT_EXT];
        XrHandJointLocationsEXT out{XR_TYPE_HAND_JOINT_LOCATIONS_EXT};
        out.next = chain;
        out.jointCount = XR_HAND_JOINT_COUNT_EXT;
        out.jointLocations = joints;
        XrHandJointsLocateInfoEXT in{XR_TYPE_HAND_JOINTS_LOCATE_INFO_EXT};
        in.baseSpace = g_001c0458;
        in.time = time;
        if (XR_FAILED(g_001ce3d8(h.tracker, &in, &out)) || !out.isActive) continue;

        h.tracked = true;
        h.fromController = h.hasDataSource && source.isActive &&
                           source.dataSource == XR_HAND_TRACKING_DATA_SOURCE_CONTROLLER_EXT;       // 2
        const XrVector3f& t = joints[XR_HAND_JOINT_THUMB_TIP_EXT].pose.position;                   // 5
        const XrVector3f& i = joints[XR_HAND_JOINT_INDEX_TIP_EXT].pose.position;                   // 10
        h.pinchPoint = {(t.x + i.x) * 0.5f, (t.y + i.y) * 0.5f, (t.z + i.z) * 0.5f};
        for (int j = 0; j < 26; ++j) {
            memcpy(&h.jointPos[j], &joints[j].pose.position, 12);
            memcpy(&h.jointRot[j], &joints[j].pose.orientation, 16);
            const Vec3 x = rotate(h.jointRot[j], {1, 0, 0}), y = rotate(h.jointRot[j], {0, 1, 0}),
                       z = rotate(h.jointRot[j], {0, 0, 1}), p = h.jointPos[j];
            for (int c = 0; c < 4; ++c) {                // skin = joint * inverseBind
                const float* b = h.inverseBind[j] + c * 4;
                const Vec3 v = x * b[0] + y * b[1] + z * b[2] + p * b[3];
                float* m = h.skin[j] + c * 4;
                m[0] = v.x; m[1] = v.y; m[2] = v.z; m[3] = b[3];
            }
        }
        if (aimExt && !h.fromController && (aim.status & XR_HAND_TRACKING_AIM_VALID_BIT_FB)) {
            h.aimValid = true;
            h.indexPinching = (aim.status & XR_HAND_TRACKING_AIM_INDEX_PINCHING_BIT_FB) != 0;
            h.menuPressed = (aim.status & XR_HAND_TRACKING_AIM_MENU_PRESSED_BIT_FB) != 0;          // bit 8
            h.pinchStrength = aim.pinchStrengthIndex;
            memcpy(&h.aimPos, &aim.aimPose.position, 12);
            memcpy(&h.aimRot, &aim.aimPose.orientation, 16);
        }
    }
}

// @0016595c  Pinch strength and click flash of both hands (pinch arrow and pointer dot).
void fn_0016595c(float dt) {
    const float k = fminf(dt * 22.0f, 1.0f);
    bool* before[2] = {&g_001cdf50, &g_001cdf54};
    for (int s = 0; s < 2; ++s) {
        const HandModel& h = g_001c30f8[s];
        if (!h.tracked || h.fromController) {
            *before[s] = false;
            g_001ce430[s] = 0.0f;
            g_001ce438[s] = 0.0f;
            continue;
        }
        float target = 1.0f;
        if (!h.indexPinching) {                          // 62 mm apart = open, 18 mm = closed
            target = clamp01((0.062f - length(h.jointPos[10] - h.jointPos[5])) / 0.044f);
            target = fmaxf(target, h.pinchStrength);
        } else if (!*before[s]) {
            g_001ce430[s] = 1.0f;
        }
        g_001ce438[s] += k * (target - g_001ce438[s]);
        g_001ce430[s] = fmaxf(g_001ce430[s] - dt * 5.5f, 0.0f);
        *before[s] = h.indexPinching;
    }
}

// ---------------------------------------------------------------- display refresh rate and performance level
extern bool g_001c0430;                                                 // done once per session
extern bool g_001c046e, g_001c046f;                                     // XR_FB_display_refresh_rate, XR_EXT_performance_settings
extern PFN_xrRequestDisplayRefreshRateFB g_001c07f0;
extern PFN_xrGetDisplayRefreshRateFB     g_001c07f8;
extern PFN_xrPerfSettingsSetPerformanceLevelEXT g_001c0800;
extern std::vector<float> g_001c0808;                                   // rates of the headset
extern float g_001c0820, g_001c0824;                                    // requested rate, current rate

// @00161584
void fn_00161584() {
    if (g_001c0430 || !g_001c0448) return;
    g_001c0430 = true;
    if (g_001c046e && g_001c07f0 && !g_001c0808.empty()) {
        float best = 0.0f;
        for (float r : g_001c0808) if (r > best && r <= 90.5f) best = r;
        if (best > 0.0f && XR_SUCCEEDED(g_001c07f0(g_001c0448, best))) {
            g_001c0820 = g_001c0824 = best;
            __android_log_print(ANDROID_LOG_INFO, "Metulas", "initial display refresh rate %.0f Hz", (double)best);
        }
        float now = 0.0f;
        if (g_001c07f8 && XR_SUCCEEDED(g_001c07f8(g_001c0448, &now)) && now > 30.0f) g_001c0824 = now;
    }
    if (g_001c046f && g_001c0800) {
        g_001c0800(g_001c0448, XR_PERF_SETTINGS_DOMAIN_CPU_EXT, XR_PERF_SETTINGS_LEVEL_SUSTAINED_HIGH_EXT);
        g_001c0800(g_001c0448, XR_PERF_SETTINGS_DOMAIN_GPU_EXT, XR_PERF_SETTINGS_LEVEL_SUSTAINED_HIGH_EXT);
    }
}

// ---------------------------------------------------------------- passthrough look
extern bool g_001c0469;                                                 // XR_FB_passthrough is available
extern XrPassthroughLayerFB g_001c0790;
extern PFN_xrPassthroughLayerSetStyleFB g_001c07e0;
extern int g_001c07e8;                                                  // style in use; -1 = must be set again
extern std::mutex g_001ce7d8;                                           // guards the SteamVR tint
extern float g_001ce804;                                                // its mode, 0 = no tint

// @001616d4  grey: frame()[43]
void fn_001616d4(bool grey) {
    if (!g_001c0469 || !g_001c0790 || !g_001c07e0) return;
    g_001ce7d8.lock();
    const float tintMode = g_001ce804;
    g_001ce7d8.unlock();
    if (tintMode > 0.5f && ((unsigned)(long)g_001c0d08 & kSteamVr)) {
        // LEFT OUT: SteamVR tint. Colours from g_001ce808..818 as a 256 entry mono-to-RGBA map (sRGB curve) plus
        // edge colour and opacity; style key = g_001ce800 + 0x10.
        return;
    }
    if (g_001c07e8 == (int)grey) return;
    XrPassthroughBrightnessContrastSaturationFB c{XR_TYPE_PASSTHROUGH_BRIGHTNESS_CONTRAST_SATURATION_FB};
    c.brightness = 0.0f;
    c.contrast   = grey ? 1.08f : 1.0f;
    c.saturation = grey ? 0.0f : 1.0f;
    XrPassthroughStyleFB s{XR_TYPE_PASSTHROUGH_STYLE_FB};
    s.next = &c;
    s.textureOpacityFactor = 1.0f;
    s.edgeColor = {0, 0, 0, 0};
    if (XR_SUCCEEDED(g_001c07e0(g_001c0790, &s))) g_001c07e8 = grey;
}

// ---------------------------------------------------------------- drawing of the tracked hands
void fn_001898c4(Vec3 eye, float alpha, float mode, const float* viewProj);               // part 3: hand program; mode 0 home, 1 passthrough
void fn_00189c40(float outline, const HandModel* h, const float* skin, int side);          // part 3: depth, colour and outline pass
extern GLint g_001ce17c;                                                // uAlpha of the hand program

static void endHands() {
    glColorMask(1, 1, 1, 1);
    glDisable(GL_CULL_FACE);
    glCullFace(GL_BACK);
    glDepthMask(GL_TRUE);
    glBindVertexArray(0);
}

// @0017d724  Hands in the home. handsOn: hand tracking setting, frame()[16].
// Without it, hands appear only while the joints come from a held controller.
void fn_0017d724(Vec3 eye, float alpha, const float* viewProj, bool handsOn) {
    if (alpha <= 0.01f || !g_001cdf05) return;
    const bool desktop = ((unsigned)(long)g_001c0d08 & (kRift20 | kSteamVr)) != 0;         // LEFT OUT menus, condition kept
    const HandModel* h = g_001c30f8;
    const auto ready = [&](int s) { return h[s].tracked && h[s].loaded; };
    bool any = false;
    for (int s = 0; s < 2; ++s)
        any |= desktop ? handsOn && ready(s) && !h[s].fromController
                       : ready(s) && (handsOn || h[s].fromController);
    if (!any) return;
    fn_001898c4(eye, alpha, 0.0f, viewProj);
    for (int s = 0; s < 2; ++s)
        if (ready(s) && (!desktop || (!h[s].fromController && handsOn)))                   // one wanted hand also shows the other
            fn_00189c40(0.0015f, &h[s], h[s].skin[0], s);
    endHands();
}

// @0017ddfc  Hands over the passthrough picture (flag kHandOutline), each with its own alpha.
void fn_0017ddfc(Vec3 eye, const float* viewProj, const float* alpha, bool handsOn) {
    if (!g_001cdf05) return;
    const bool desktop = ((unsigned)(long)g_001c0d08 & (kRift20 | kSteamVr)) != 0;
    const auto wanted = [&](int s) {
        const HandModel& h = g_001c30f8[s];
        return alpha[s] > 0.01f && h.tracked && h.loaded && (desktop ? handsOn && !h.fromController : handsOn || h.fromController);
    };
    if (!wanted(0) && !wanted(1)) return;
    fn_001898c4(eye, 1.0f, 1.0f, viewProj);
    for (int s = 0; s < 2; ++s) {
        if (!wanted(s)) continue;
        glUniform1f(g_001ce17c, alpha[s]);
        fn_00189c40(0.0025f, &g_001c30f8[s], g_001c30f8[s].skin[0], s);
    }
    endHands();
}
