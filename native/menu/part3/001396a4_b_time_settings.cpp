// xrEndFrame, stage b: 0013a970..0013b3b0.
// Frame time, easing of world scale and floor, "the game is loaded" detector, menu input when the game does not sync
// actions, refresh rate, performance levels, power saving, colour factors, surface of the 3D menu style.
#include "001396a4_frame.h"

// @0013a970..0013aba4
float m1396a4_time(FrameLocals& L) {
    L.now = nowMs();
    if (g_0019a738 == 0) g_0019a738 = L.now;
    bool hasProjection = false;
    for (uint32_t i = 0; i < L.info->layerCount; i++)
        if (L.info->layers[i] && L.info->layers[i]->type == XR_TYPE_COMPOSITION_LAYER_PROJECTION) { hasProjection = true; break; }

    const float frameMs = g_0019a740 > 0 ? (float)(L.now - g_0019a740) : 16.0f;
    const float dt = clampf(frameMs * 0.001f, 0.004f, 0.05f);
    g_0019a740 = L.now;

    const float k = 1.0f - expf(dt * -9.0f);
    const float scale = g_0019a7a4, scaleTo = g_0019a7a0;
    g_0019a7a4 = fabsf(scaleTo - scale) < 0.002f ? scaleTo : scale + k * (scaleTo - scale);
    const float floorY = g_0019a7a8, floorTo = g_0019a7d8;
    g_0019a7a8 = fabsf(floorTo - floorY) < 0.001f ? floorTo : floorY + k * (floorTo - floorY);

    // Loaded: 2.2 s of frames under 75 ms with a projection, not before 3 s (4.5 s without own actions) in FOCUSED;
    // or any layer after 14 s.
    const float focused = g_0019a710 > 0 && g_0019a70c == XR_SESSION_STATE_FOCUSED ? (float)(L.now - g_0019a710) * 0.001f : 0.0f;
    if (g_0019a74c < 0.0f) {
        bool loaded = false;
        if (g_0019a70c != XR_SESSION_STATE_FOCUSED) {
            g_0019a748 = 0;
        } else if (hasProjection && frameMs < 75.0f && (g_0019a709 || focused >= 4.5f)) {
            g_0019a748 += fminf(frameMs, 40.0f);
            loaded = focused >= 3.0f && g_0019a748 >= 2200.0f;
        } else if (L.info->layerCount && focused >= 14.0f) {
            loaded = true;
        } else {
            g_0019a748 = 0;
        }
        if (loaded) g_0019a74c = (float)(L.now - g_0019a738) * 0.001f;
    }
    return dt;
}

// @0013aba4..0013aff8
void m1396a4_inputAndPerformance(FrameLocals& L, float dt) {
    const XrTime time = L.info->displayTime;
    fn_0012e6d8_updateBareHands(dt, time);

    // The menu input normally runs inside xrSyncActions. If the game has not called it for 200 ms, it is done here.
    if (g_0019b7a0 != time && L.now - g_0019a728 > 200) {
        if (g_0019a709 && g_0019a4e8) {
            if (const auto sync = REAL_XR(xrSyncActions)) {
                XrActiveActionSet sets[2] = {{g_0019a4e8, XR_NULL_PATH}, {}};
                XrActionsSyncInfo i{XR_TYPE_ACTIONS_SYNC_INFO, nullptr, 1, sets};
                if ((g_0019a760 || g_0019a764 > 0.01f) && g_0019a4f0) {
                    sets[1] = {g_0019a4f0, XR_NULL_PATH};
                    i.countActiveActionSets = 2;
                }
                sync(L.session, &i);
            }
        }
        const float step = g_0019a768 < 1 ? 1.0f / 72.0f : clampf((float)(L.now - g_0019a768) * 0.001f, 0.004f, 0.05f);
        g_0019a768 = L.now;
        g_0019b7a0 = time;
        fn_00131f08_frameUpdate(step, time);
    }

    L.menu = g_0019a750 && (g_0019a760 || g_0019a764 > 0.01f);
    if (!g_0019a750) return;

    const float rate = g_0019a7d0;
    if (g_0019a4cf && rate >= 60.0f && fabsf(rate - g_0019a7e0) > 0.5f) {
        g_0019a7e0 = rate;
        if (const auto f = extensionXr<PFN_xrRequestDisplayRefreshRateFB>("xrRequestDisplayRefreshRateFB")) f(L.session, rate);
    }
    const uint32_t flags = g_0019a7cc;
    if (g_0019a4d0 && flags != g_0019a7e4) {
        g_0019a7e4 = flags;
        if (const auto f = extensionXr<PFN_xrPerfSettingsSetPerformanceLevelEXT>("xrPerfSettingsSetPerformanceLevelEXT")) {
            const auto level = flags & 0x10 ? XR_PERF_SETTINGS_LEVEL_SUSTAINED_LOW_EXT
                             : flags & 8    ? XR_PERF_SETTINGS_LEVEL_BOOST_EXT : XR_PERF_SETTINGS_LEVEL_SUSTAINED_HIGH_EXT;
            f(L.session, XR_PERF_SETTINGS_DOMAIN_GPU_EXT, level);
            f(L.session, XR_PERF_SETTINGS_DOMAIN_CPU_EXT, level);
        }
    }
    // Power saving: half of the refresh rate, by sleeping in the thread of the game (at most 18 ms)
    if (flags & 0x10) {
        const int64_t period = lroundf(g_0019a7e0 >= 60.0f ? 2000.0f / g_0019a7e0 : 27.777779f);
        if (g_001a4468 > 0 && L.now - g_001a4468 < period - 1)
            usleep((useconds_t)std::min<int64_t>((g_001a4468 - L.now + period) * 1000, 18000));
        g_001a4468 = nowMs();
    }
    const int32_t counter = g_0019a7d4;
    if (counter != g_0019a7e8) {
        g_0019a7e8 = counter;
        if (g_0019a760) fn_00143314_placeMenu(time);
    }
}

// @0013aff8..0013b1fc
void m1396a4_colours(FrameLocals& L) {
    const bool night = g_0019a7c0;
    const int filter = g_0019a7c4;
    const float brightness = clampf(g_0019a7dc, 0.25f, 1.0f);
    L.colour = g_0019a4cb && (night || filter > 0 || brightness < 0.99f);
    L.r = brightness;
    L.g = night ? brightness * 0.78f : brightness;
    L.b = night ? brightness * 0.54f : brightness;
    L.biasR = L.biasG = L.biasB = 0;
    switch (filter) {
    case 1: L.g *= 0.86f; L.b *= 1.06f; L.biasR = 0.03f; L.biasB = 0.02f; break;
    case 2: L.r *= 0.88f; L.b *= 1.06f; L.biasG = 0.03f; L.biasB = 0.02f; break;
    case 3: L.r *= 1.06f; L.g *= 0.96f; L.b *= 0.8f; L.biasR = L.biasG = 0.02f; break;
    case 4: L.r *= 0.92f; L.g *= 0.9f; L.b *= 0.86f; break;
    default: break;
    }
}

// Style 6 is drawn by the home app into an Android surface ("steam: Metulas draws into it" in the log).
// @0013b1fc..0013b3b0
void m1396a4_steamSurface() {
    const int32_t wanted = g_001a4908;
    if (g_0019a798 != 6 || g_001a4414 || !(g_0019a74c >= 0.0f) || !wanted || !g_0019a4c9 || !g_0019a3c0 || !g_001a4458) return;
    const bool failed = g_001a4928, newSession = g_001a4910 != g_0019a3c0;
    if (newSession) {
        g_001a4910 = g_0019a3c0;
        g_001a4918 = XR_NULL_HANDLE;
        g_001a4928 = false;
        g_001a490c = 0;
    }
    if ((!newSession && failed) || g_001a490c == wanted) return;
    JNIEnv* env = nullptr;
    bool attached = false;
    if (g_001a4458->GetEnv((void**)&env, JNI_VERSION_1_6) != JNI_OK) attached = g_001a4458->AttachCurrentThread(&env, nullptr) == JNI_OK;
    if (!env) return;
    if (!g_001a4918) g_001a4928 = !fn_00156abc_createSurfaceSwapchain(env, g_001a4900[0], g_001a4900[1], &g_001a4918, &g_001a4920);
    if (g_001a4918 && g_001a4920) {
        g_001a490c = wanted;
        pthread_t t = 0;
        if (pthread_create(&t, nullptr, fn_00156c94_steamSurfaceThread, nullptr) == 0) pthread_detach(t);
    }
    if (attached) g_001a4458->DetachCurrentThread();
}
