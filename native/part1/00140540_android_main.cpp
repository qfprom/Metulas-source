// Start of the native activity: Java method ids, OpenXR instance and actions, main loop.
// Source line numbers in the LOGE texts come from the binary (XR_TRY style macro of the original).
#include <unistd.h>
#include "part1_startup.h"
void fn_001445c8_initEgl(bool recordable);            // 001445c8_egl_session.cpp
bool fn_00144ac0_initSession();
void fn_00148310_pollXrEvents();
void fn_0015d590_recorder(bool on);
void fn_00145a88_createPrograms();                    // 00145a88_programs.cpp
void fn_00146984_createAvatarPrograms();
void fn_00146fe8_createRecordDot();
void fn_00147350_createPanels();
void fn_00148e48_initHandTracking(bool mesh);         // 00148e48_hands_init.cpp
void fn_0014a1c0_initPhoneHands();
void fn_0014a984_frameHeadset();                      // one headset frame
void fn_00156c3c_framePhone();                        // one phone or VR box frame
void fn_00161ae4(unsigned);                                // part 2, loads the controller models

static void startupLog(const char* what) { LOGW("startup: %s at %.0f", what, nowMs()); }    // @00144234 is the clock

// @00144288  android_app::onAppCmd
static void onAppCmd(android_app* app, int32_t cmd) {
    switch (cmd) {
    case APP_CMD_TERM_WINDOW:                                                   // 2
        if (!g_001c0d58 && g_001c03e8 && g_001c0400) {
            eglMakeCurrent(g_001c03e8, 0, 0, 0);
            eglDestroySurface(g_001c03e8, g_001c0400);
            g_001c0400 = 0; g_001c0408 = false;
        }
        return;
    case APP_CMD_PAUSE: g_001c03e0 = false; return;                             // 13
    case APP_CMD_INIT_WINDOW:                                                   // 1
        g_001c03e0 = true;
        if (!g_001c0d58 && app->window && g_001c03e8 && g_001c03f8) fn_0015f110_createWindowSurface(app->window);
        break;
    case APP_CMD_RESUME:                                                        // 11
        g_001c03e0 = true;
        if (!g_001c0d58 && app->window && g_001c03e8 && g_001c03f8 && (!g_001c0400 || g_001c0408))
            fn_0015f110_createWindowSurface(app->window);
        if (g_001c03e8 && g_001c03f8 && g_001c0400) {
            eglMakeCurrent(g_001c03e8, g_001c0400, g_001c0400, g_001c03f8);
            if (!g_001c0d58) eglSwapInterval(g_001c03e8, 1);
        }
        break;
    default: return;
    }
    if (g_001c0c30) g_001c0c31 = true;                                          // recentre
}

// @00144424  Handles waiting events: one with a timeout, then at most 15 more without waiting.
static void pumpEvents(android_app* app, int timeoutMs) {
    if (!app || app->destroyRequested) return;
    for (int i = 0; i < 16; i++) {
        if (i > 0 && app->destroyRequested) return;
        int events; android_poll_source* src = nullptr;
        int id = ALooper_pollOnce(i == 0 ? timeoutMs : 0, nullptr, &events, (void**)&src);
        if (id == ALOOPER_POLL_CALLBACK) continue;                              // -2
        if (id == LOOPER_ID_USER) { fn_0014a418_readHeadSensor(); continue; }   // 3
        if (id < 0) return;
        if (src) src->process(app, src);
    }
}

// ---- actions
struct Binding { XrAction action; const char* path; };
// @0015f580
static void suggest(const char* profile, const std::vector<Binding>& list) {
    std::vector<XrActionSuggestedBinding> b;
    for (const Binding& x : list) { XrPath p; xrStringToPath(g_001c0438, x.path, &p); b.push_back({x.action, p}); }
    XrInteractionProfileSuggestedBinding s{XR_TYPE_INTERACTION_PROFILE_SUGGESTED_BINDING};
    xrStringToPath(g_001c0438, profile, &s.interactionProfile);
    s.countSuggestedBindings = (uint32_t)b.size(); s.suggestedBindings = b.data();
    if (xrSuggestInteractionProfileBindings(g_001c0438, &s) < 0) LOGE("bindings for %s failed", profile);
}
static void makeAction(XrAction* a, const char* name, XrActionType type, const XrPath* hands) {   // localized name = name
    XrActionCreateInfo ci{XR_TYPE_ACTION_CREATE_INFO};
    strcpy(ci.actionName, name); strcpy(ci.localizedActionName, name);
    ci.actionType = type; ci.countSubactionPaths = hands ? 2 : 0; ci.subactionPaths = hands;
    XrResult r = xrCreateAction(g_001c0580, &ci, a);
    if (r < 0) LOGE("%s failed: %d (line %d)", "xrCreateAction(G.actionSet, &ci, a)", r, 0xb69);
}
static void createActions() {
    XrActionSetCreateInfo asi{XR_TYPE_ACTION_SET_CREATE_INFO};
    strcpy(asi.actionSetName, "shell"); strcpy(asi.localizedActionSetName, "Shell");
    XrResult r = xrCreateActionSet(g_001c0438, &asi, &g_001c0580);
    if (r < 0) LOGE("%s failed: %d (line %d)", "xrCreateActionSet(G.instance, &asi, &G.actionSet)", r, 0xb5f);
    xrStringToPath(g_001c0438, "/user/hand/left",  &g_001c0610[0].path);
    xrStringToPath(g_001c0438, "/user/hand/right", &g_001c0610[1].path);
    XrPath hands[2] = {g_001c0610[0].path, g_001c0610[1].path};
    makeAction(&g_001c0588, "aim",     XR_ACTION_TYPE_POSE_INPUT,       hands);
    makeAction(&g_001c0590, "grip",    XR_ACTION_TYPE_POSE_INPUT,       hands);
    makeAction(&g_001c0598, "trigger", XR_ACTION_TYPE_FLOAT_INPUT,      hands);
    makeAction(&g_001c05a0, "squeeze", XR_ACTION_TYPE_FLOAT_INPUT,      hands);
    makeAction(&g_001c05a8, "thumby",  XR_ACTION_TYPE_FLOAT_INPUT,      hands);
    makeAction(&g_001c05b0, "thumbx",  XR_ACTION_TYPE_FLOAT_INPUT,      hands);
    makeAction(&g_001c05b8, "menu",    XR_ACTION_TYPE_BOOLEAN_INPUT,    nullptr);
    makeAction(&g_001c05c0, "back",    XR_ACTION_TYPE_BOOLEAN_INPUT,    nullptr);
    makeAction(&g_001c05c8, "haptic",  XR_ACTION_TYPE_VIBRATION_OUTPUT, hands);
    makeAction(&g_001c05d0, "button1", XR_ACTION_TYPE_BOOLEAN_INPUT,    hands);
    makeAction(&g_001c05d8, "button2", XR_ACTION_TYPE_BOOLEAN_INPUT,    hands);
    makeAction(&g_001c05e0, "stick",   XR_ACTION_TYPE_BOOLEAN_INPUT,    hands);
    makeAction(&g_001c05e8, "touch_button1", XR_ACTION_TYPE_BOOLEAN_INPUT, hands);
    makeAction(&g_001c05f0, "touch_button2", XR_ACTION_TYPE_BOOLEAN_INPUT, hands);
    makeAction(&g_001c05f8, "touch_stick",   XR_ACTION_TYPE_BOOLEAN_INPUT, hands);
    makeAction(&g_001c0600, "touch_trigger", XR_ACTION_TYPE_BOOLEAN_INPUT, hands);
    makeAction(&g_001c0608, "touch_rest",    XR_ACTION_TYPE_BOOLEAN_INPUT, hands);

    const std::vector<Binding> touch = {
        {g_001c0588, "/user/hand/left/input/aim/pose"},        {g_001c0588, "/user/hand/right/input/aim/pose"},
        {g_001c0590, "/user/hand/left/input/grip/pose"},       {g_001c0590, "/user/hand/right/input/grip/pose"},
        {g_001c0598, "/user/hand/left/input/trigger/value"},   {g_001c0598, "/user/hand/right/input/trigger/value"},
        {g_001c05a0, "/user/hand/left/input/squeeze/value"},   {g_001c05a0, "/user/hand/right/input/squeeze/value"},
        {g_001c05a8, "/user/hand/left/input/thumbstick/y"},    {g_001c05a8, "/user/hand/right/input/thumbstick/y"},
        {g_001c05b0, "/user/hand/left/input/thumbstick/x"},    {g_001c05b0, "/user/hand/right/input/thumbstick/x"},
        {g_001c05b8, "/user/hand/left/input/menu/click"},
        {g_001c05c0, "/user/hand/right/input/b/click"},        {g_001c05c0, "/user/hand/left/input/y/click"},
        {g_001c05d0, "/user/hand/right/input/a/click"},        {g_001c05d0, "/user/hand/left/input/x/click"},
        {g_001c05d8, "/user/hand/right/input/b/click"},        {g_001c05d8, "/user/hand/left/input/y/click"},
        {g_001c05e0, "/user/hand/right/input/thumbstick/click"}, {g_001c05e0, "/user/hand/left/input/thumbstick/click"},
        {g_001c05e8, "/user/hand/right/input/a/touch"},        {g_001c05e8, "/user/hand/left/input/x/touch"},
        {g_001c05f0, "/user/hand/right/input/b/touch"},        {g_001c05f0, "/user/hand/left/input/y/touch"},
        {g_001c05f8, "/user/hand/right/input/thumbstick/touch"}, {g_001c05f8, "/user/hand/left/input/thumbstick/touch"},
        {g_001c0600, "/user/hand/right/input/trigger/touch"},  {g_001c0600, "/user/hand/left/input/trigger/touch"},
        {g_001c0608, "/user/hand/right/input/thumbrest/touch"}, {g_001c0608, "/user/hand/left/input/thumbrest/touch"},
        {g_001c05c8, "/user/hand/left/output/haptic"},         {g_001c05c8, "/user/hand/right/output/haptic"},
    };
    suggest("/interaction_profiles/oculus/touch_controller", touch);
    if (g_001c0470) suggest("/interaction_profiles/meta/touch_controller_plus", touch);
    if (g_001c0471) suggest("/interaction_profiles/facebook/touch_controller_pro", touch);
    if (g_001c0473) {
        suggest("/interaction_profiles/bytedance/pico_neo3_controller", touch);
        suggest("/interaction_profiles/bytedance/pico4_controller", touch);
    }
    suggest("/interaction_profiles/khr/simple_controller", {
        {g_001c0588, "/user/hand/left/input/aim/pose"},    {g_001c0588, "/user/hand/right/input/aim/pose"},
        {g_001c0590, "/user/hand/left/input/grip/pose"},   {g_001c0590, "/user/hand/right/input/grip/pose"},
        {g_001c0598, "/user/hand/left/input/select/click"}, {g_001c0598, "/user/hand/right/input/select/click"},
        {g_001c05b8, "/user/hand/left/input/menu/click"},
        {g_001c05c8, "/user/hand/left/output/haptic"},     {g_001c05c8, "/user/hand/right/output/haptic"}});
}

// Instance with every wanted extension; second try core + passthrough; third try core only. Returns "headset present".
static bool createInstance() {
    PFN_xrInitializeLoaderKHR initLoader = nullptr;
    xrGetInstanceProcAddr(XR_NULL_HANDLE, "xrInitializeLoaderKHR", (PFN_xrVoidFunction*)&initLoader);
    if (initLoader) {
        XrLoaderInitInfoAndroidKHR li{XR_TYPE_LOADER_INIT_INFO_ANDROID_KHR};
        li.applicationVM = g_001bc010->activity->vm; li.applicationContext = g_001bc010->activity->clazz;
        XrResult r = initLoader((XrLoaderInitInfoBaseHeaderKHR*)&li);
        fn_0014456c_clearException();
        if (r < 0) { LOGW("OpenXR: xrInitializeLoaderKHR failed (%d)", r); return false; }
    }
    uint32_t n = 0;
    XrResult r = xrEnumerateInstanceExtensionProperties(nullptr, 0, &n, nullptr);
    fn_0014456c_clearException();
    if (r < 0 || n == 0) { LOGW("OpenXR: no runtime/extensions (%d, n=%u)", r, n); return false; }
    std::vector<XrExtensionProperties> props(n, {XR_TYPE_EXTENSION_PROPERTIES});
    r = xrEnumerateInstanceExtensionProperties(nullptr, n, &n, props.data());
    fn_0014456c_clearException();
    if (r < 0) return false;
    auto has = [&](const char* e) { for (auto& p : props) if (!strcmp(p.extensionName, e)) return true; return false; };
    if (!has("XR_KHR_android_create_instance") || !has("XR_KHR_opengl_es_enable")) {
        LOGW("OpenXR: missing required Android/GLES extensions"); return false;
    }
    std::vector<const char*> ext = {"XR_KHR_android_create_instance", "XR_KHR_opengl_es_enable"};
    auto want = [&](const char* e, bool& flag) { if (has(e)) { ext.push_back(e); flag = true; } };
    want("XR_FB_passthrough", g_001c0469);
    want("XR_EXT_local_floor", g_001c0468);
    want("XR_EXT_hand_tracking", g_001c046a);
    if (g_001c046a) {
        want("XR_FB_hand_tracking_mesh", g_001c046b);
        want("XR_FB_hand_tracking_aim", g_001c046c);
        want("XR_EXT_hand_tracking_data_source", g_001c046d);
        LOGW("hands: mesh %d, aim %d, controller-posed hands %d", g_001c046b, g_001c046c, g_001c046d);
    }
    want("XR_FB_display_refresh_rate", g_001c046e);
    want("XR_EXT_performance_settings", g_001c046f);
    want("XR_META_touch_controller_plus", g_001c0470);
    want("XR_FB_touch_controller_pro", g_001c0471);
    g_001c0472 = false;
    g_001c0473 = false; want("XR_BD_controller_interaction", g_001c0473);

    XrInstanceCreateInfoAndroidKHR ai{XR_TYPE_INSTANCE_CREATE_INFO_ANDROID_KHR};
    ai.applicationVM = g_001bc010->activity->vm; ai.applicationActivity = g_001bc010->activity->clazz;
    XrInstanceCreateInfo ci{XR_TYPE_INSTANCE_CREATE_INFO}; ci.next = &ai;
    strcpy(ci.applicationInfo.applicationName, "Metulas"); ci.applicationInfo.applicationVersion = 44;
    strcpy(ci.applicationInfo.engineName, "Metulas");
    ci.applicationInfo.apiVersion = XR_MAKE_VERSION(1, 0, 34);                  // 0x1000000000022
    auto create = [&] { ci.enabledExtensionCount = (uint32_t)ext.size(); ci.enabledExtensionNames = ext.data();
                        return xrCreateInstance(&ci, &g_001c0438); };
    r = create();
    if (r < 0) {
        LOGW("xrCreateInstance with %zu exts failed (%d); retrying with core extensions", ext.size(), r);
        g_001c0468 = g_001c0469 = g_001c046a = g_001c046b = g_001c046c = g_001c046d = g_001c046e = g_001c046f = false;
        g_001c0470 = g_001c0471 = g_001c0472 = g_001c0473 = false;
        ext = {"XR_KHR_android_create_instance", "XR_KHR_opengl_es_enable"};    // @0015f450 vector assign
        want("XR_FB_passthrough", g_001c0469);                                  // @0015f2cc push_back
        r = create();
        if (r < 0 && g_001c0469) {
            LOGW("xrCreateInstance with passthrough failed (%d); retrying bare core", r);
            g_001c0469 = false;
            ext = {"XR_KHR_android_create_instance", "XR_KHR_opengl_es_enable"};
            r = create();
        }
        if (r < 0) { LOGE("xrCreateInstance failed (%d)", r); return false; }
    }
    XrSystemGetInfo gi{XR_TYPE_SYSTEM_GET_INFO}; gi.formFactor = XR_FORM_FACTOR_HEAD_MOUNTED_DISPLAY;
    for (int i = 0; i < 6; i++) {                                               // six tries, 80 ms apart
        r = xrGetSystem(g_001c0438, &gi, &g_001c0440);
        if (r >= 0) break;
        usleep(80000);
    }
    if (r < 0) { LOGE("xrGetSystem failed (%d)", r); return false; }
    if (g_001c0469) {
        XrSystemPassthroughPropertiesFB pp{XR_TYPE_SYSTEM_PASSTHROUGH_PROPERTIES_FB};
        XrSystemProperties sp{XR_TYPE_SYSTEM_PROPERTIES}; sp.next = &pp;
        xrGetSystemProperties(g_001c0438, g_001c0440, &sp);
        if (!pp.supportsPassthrough) g_001c0469 = false;
    }
    return true;
}

static void destroyEgl() {
    if (g_001c03e8) {
        eglMakeCurrent(g_001c03e8, 0, 0, 0);
        if (g_001c0400) { eglDestroySurface(g_001c03e8, g_001c0400); g_001c0400 = 0; }
        if (g_001c03f8) { eglDestroyContext(g_001c03e8, g_001c03f8); g_001c03f8 = 0; }
    }
    g_001c03e8 = 0; g_001c03f0 = 0; g_001c0408 = g_001c0409 = false;
    g_001c042c = 0; g_001c0410 = nullptr; g_001c0418 = nullptr;
}

static void getMethods() {
    jclass c = g_001bc018->GetObjectClass(g_001bc020);
    struct { jmethodID* id; const char *name, *sig; } const m[] = {
        {&g_001bc028, "panelSpecs", "()[F"},          {&g_001bc030, "frame", "(FF)[F"},
        {&g_001bc038, "pointer", "(IFFZF)I"},         {&g_001bc040, "menuButton", "()V"},
        {&g_001bc048, "backButton", "()V"},           {&g_001bc050, "padButton", "(I)V"},
        {&g_001bc058, "padSticks", "(FFFFII)V"},      {&g_001bc0a0, "takeUploads", "([I)I"},
        {&g_001bc0a8, "frontPixels", "(I)[I"},        {&g_001bc0b0, "onEnvThumb", "(I[BII)V"},
        {&g_001bc0b8, "initialEnv", "()I"},           {&g_001bc0c0, "debugOpen", "(Ljava/lang/String;)V"},
        {&g_001bc0c8, "resizeWindow", "(III)V"},      {&g_001bc0d0, "focusChanged", "(Z)V"},
        {&g_001bc0d8, "envPath", "(I)Ljava/lang/String;"}, {&g_001bc060, "setPassthroughAvailable", "(Z)V"},
        {&g_001bc068, "decodeAsset", "(Ljava/lang/String;)Landroid/graphics/Bitmap;"},
        {&g_001bc070, "onPhoto", "([BII)V"},          {&g_001bc078, "onShareFrame", "([BII)V"},
        {&g_001bc080, "getRecordSurface", "()Landroid/view/Surface;"}, {&g_001bc088, "onRecordSurfaceReleased", "()V"},
        {&g_001bc090, "swapWindows", "(II)V"},        {&g_001bc098, "solidRects", "()[F"},
        {&g_001bc0e0, "onSpatial", "(FFFFFFFFF)V"},   {&g_001bc0e8, "initWebXrTex", "(I)V"},
        {&g_001bc0f0, "onWebXrTick", "(I[F[F)I"},     {&g_001bc0f8, "onControllerBattery", "(II)V"},
        {&g_001bc100, "onMirrorEvent", "(I)V"},       {&g_001bc108, "onRefreshRate", "(F)V"},
        {&g_001bc110, "setDirectTouch", "(Z)V"},      {&g_001bc118, "hasOpenXrRuntime", "()Z"},
        {&g_001bc120, "setPhoneMode", "(Z)V"},        {&g_001bc138, "onAvatarPortrait", "([III)V"},
        {&g_001bc128, "initPhonePtTex", "(I)V"},      {&g_001bc130, "onPhonePtTick", "([F)Z"},
        {&g_001bc140, "onGpuLayer", "(IZ[F)I"},       {&g_001bc158, "onSteamLayers", "(IZ[F)I"},   // the last one: LEFT OUT, SteamVR
    };
    for (auto& x : m) *x.id = g_001bc018->GetMethodID(c, x.name, x.sig);
    auto floats = [](int n) { jfloatArray a = g_001bc018->NewFloatArray(n);
                              auto g = (jfloatArray)g_001bc018->NewGlobalRef(a); g_001bc018->DeleteLocalRef(a); return g; };
    g_001bc148 = floats(0x20);                                                  // onGpuLayer
    g_001bc160 = floats(0x49a);                                                 // LEFT OUT: onSteamLayers
    g_001bc1b8 = floats(0x49);                                                  // onWebXrTick in
    g_001bc1c0 = floats(0x10);                                                  // matrix that onPhonePtTick fills (read in 00156c3c)
    fn_0014456c_clearException();
}

// @00140540
void android_main(android_app* app) {
    startupLog("native");
    g_001ce398 = app->activity->assetManager;
    g_001bc010 = app;
    app->onAppCmd = onAppCmd;
    app->activity->vm->AttachCurrentThread(&g_001bc018, nullptr);
    g_001bc020 = app->activity->clazz;
    getMethods();

    // @00140e00..001416f8  Tamper check, only named: SHA-256 of the APK signing certificate (PackageManager.getPackageInfo
    // with GET_SIGNING_CERTIFICATES, first getApkContentsSigners, then getSigningCertificateHistory) against a
    // fixed value, "REDACTED". No match: ANativeActivity_finish and _exit(1).

    // up to 1.5 s until the activity is resumed and has a window
    if (app->destroyRequested) return;
    const double t0 = nowMs();
    while (!g_001c03e0 || !app->window) {
        if (nowMs() - t0 >= 1500.0) { if (app->destroyRequested) return; break; }
        pumpEvents(app, 10);
        if (app->destroyRequested) return;
    }

    bool runtime = true;
    if (g_001bc118) { runtime = fn_001444fc_callBool(g_001bc018, g_001bc020, g_001bc118) == 1; fn_0014456c_clearException(); }
    g_001c0d58 = runtime && createInstance();
    pumpEvents(app, 0);

    if (g_001c0d58) {
        startupLog("xr instance");
        fn_001445c8_initEgl(true);
        createActions();
        bool ok = g_001c03e8 && g_001c03f8 && fn_00144ac0_initSession();
        if (!ok && g_001c0409) {
            LOGW("xrCreateSession failed with EGL_RECORDABLE_ANDROID config; retrying standard EGL config");
            if (g_001c0448) { xrDestroySession(g_001c0448); g_001c0448 = 0; }
            destroyEgl();
            pumpEvents(app, 0);
            fn_001445c8_initEgl(false);
            ok = g_001c03e8 && g_001c03f8 && fn_00144ac0_initSession();
        }
        if (ok) startupLog("xr session");
        else {
            LOGW("OpenXR session init failed; falling back to Phone / 2D display mode");
            if (g_001c0448) { xrDestroySession(g_001c0448); g_001c0448 = 0; }
            if (g_001c0438) { xrDestroyInstance(g_001c0438); g_001c0438 = 0; }
            destroyEgl();
            g_001c0d58 = false;
        }
    }

    pumpEvents(app, 0);
    if (!g_001c0d58) {                                                          // phone or VR box
        LOGW("No OpenXR HMD runtime; starting Phone / Tablet / VR-Box mode");
        for (;;) {                                                              // wait for the window
            if (app->destroyRequested) return;
            if (app->window) break;
            pumpEvents(app, 10);
        }
        fn_001445c8_initEgl(false);
        if (app->window) g_001c03e0 = true;
        if (!g_001c0dc0) g_001c0dc0 = ASensorManager_getInstanceForPackage("com.claude.metaulas");
        if (g_001c0dc0) {
            g_001c0dc8 = ASensorManager_getDefaultSensor(g_001c0dc0, 15);       // game rotation vector
            if (!g_001c0dc8) g_001c0dc8 = ASensorManager_getDefaultSensor(g_001c0dc0, 11);   // rotation vector
            if (g_001c0dc8) {
                ALooper* l = ALooper_forThread();
                if (!l) l = ALooper_prepare(1);
                if (l && (g_001c0dd0 = ASensorManager_createEventQueue(g_001c0dc0, l, 3, nullptr, nullptr)) &&
                    ASensorEventQueue_enableSensor(g_001c0dd0, g_001c0dc8) >= 0)
                    ASensorEventQueue_setEventRate(g_001c0dd0, g_001c0dc8, 11000);      // microseconds
            }
        }
        if (g_001bc120) { fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc120, 1); fn_0014456c_clearException(); }
        g_001c0454 = true;
    }
    if (!g_001c03e8 || !g_001c03f8 || !g_001c0400) {
        LOGE("EGL initialization failed; finishing");
        ANativeActivity_finish(app->activity);
        return;
    }

    fn_00145a88_createPrograms();
    pumpEvents(app, 0);
    fn_00146984_createAvatarPrograms();
    if (g_001c0d58) fn_00146fe8_createRecordDot();
    fn_00147350_createPanels();
    pumpEvents(app, 0);
    Panel& start = g_001c0830[0];                                               // picture in front of the head
    start.pos = start.toPos = {0, 1.55f, -2.0f};
    start.rot = start.toRot = {0, 0, 0, 1};
    start.scale = start.toScale = 1.0f;
    fn_00147744_setAnchor({0, 1.5f, 0}, {0, 0, 0, 1}, 0.58f, true);             // until the first head pose is known
    startupLog("gl+panels");

    if (g_001c0d58) fn_00148310_pollXrEvents();
    g_001bbb94 = fn_00148c50_callInt(g_001bc018, g_001bc020, g_001bc0b8);       // initialEnv()
    fn_0014456c_clearException();
    if ((uint32_t)g_001bbb94 > 0xff) g_001bbb94 = 1;
    int maxTex = g_001c0d58 ? 0 : (g_001c040c < 0x800 ? g_001c040c : 0x800);    // 0 = no limit, load walk data
    if (!fn_00137e30_loadEnvironment(&g_001cf380, fn_00148cc0_envName(g_001bbb94).c_str(), maxTex)) {
        LOGE("environment %d failed to load", g_001bbb94);
        if (g_001bbb94 != 1) { g_001bbb94 = 1; fn_00137e30_loadEnvironment(&g_001cf380, "desert", maxTex); }
    }
    pumpEvents(app, 0);
    startupLog("environment");
    fn_00161ae4(0);
    pumpEvents(app, 0);
    if (!g_001c0d58) fn_0014a1c0_initPhoneHands();
    else if (g_001c046a) fn_00148e48_initHandTracking(g_001c046b);
    pumpEvents(app, 0);
    startupLog("controllers+hands");

    while (!app->destroyRequested) {
        for (int i = 0; i < 32; i++) {                                          // at most 32 events per frame
            int events; android_poll_source* src = nullptr;
            bool idle = !g_001c0454 || (!g_001c0d58 && !g_001c03e0);
            int id = ALooper_pollOnce(idle && !app->destroyRequested ? 10 : 0, nullptr, &events, (void**)&src);
            if (id == ALOOPER_POLL_CALLBACK) continue;
            if (id == LOOPER_ID_USER) { fn_0014a418_readHeadSensor(); break; }  // then a frame at once
            if (id < 0) break;
            if (src) src->process(app, src);
            if (app->destroyRequested) break;
        }
        if (!g_001c0d58) { if (g_001c03e0 && g_001c0400) fn_00156c3c_framePhone(); }
        else { fn_00148310_pollXrEvents(); if (g_001c0454) fn_0014a984_frameHeadset(); }
    }
    fn_0015d590_recorder(false);
    LOGW("closing");
    _exit(0);
}
