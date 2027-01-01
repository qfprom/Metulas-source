// Instance, events, paths and system: 00134fb0..001350xx, 00135a64..00135c38, 0013bba4..0013c168
#include "types.h"
#include <unistd.h>

// 00174838: name and version, {pointer, uint32} x 22
struct ExtensionEntry { const char* name; uint32_t version; };
extern const ExtensionEntry g_00174838_extensions[22] = {
    {"XR_KHR_android_create_instance", 3},
    {"XR_KHR_opengl_es_enable", 8},
    {"XR_KHR_vulkan_enable", 8},
    {"XR_KHR_vulkan_enable2", 2},
    {"XR_KHR_android_thread_settings", 6},
    {"XR_KHR_convert_timespec_time", 1},
    {"XR_KHR_composition_layer_depth", 6},
    {"XR_KHR_composition_layer_cylinder", 4},
    {"XR_KHR_composition_layer_equirect2", 1},
    {"XR_KHR_composition_layer_color_scale_bias", 5},
    {"XR_KHR_swapchain_usage_input_attachment_bit", 3},
    {"XR_KHR_visibility_mask", 2},
    {"XR_EXT_performance_settings", 4},
    {"XR_EXT_local_floor", 1},
    {"XR_FB_display_refresh_rate", 1},
    {"XR_FB_color_space", 3},
    {"XR_FB_swapchain_update_state", 3},
    {"XR_FB_foveation", 1},
    {"XR_FB_foveation_configuration", 1},
    {"XR_FB_composition_layer_image_layout", 1},
    {"XR_FB_composition_layer_alpha_blend", 3},
    {"XR_OCULUS_android_session_state_enable", 1},
};

// 0011aaf8: the DEX with GameView (gameview/GameView.java); 0x75c0 bytes in the original
extern "C" const uint8_t g_0011aaf8_gameViewDex[], g_0011aaf8_gameViewDexEnd[];
// 00174a00: nSurface, nPause, nScreen, nLook, nStick, nAnalog, nButtons, nPoint, nReach, nMode, nRecenter, nPad, nMenu, nHit
extern const JNINativeMethod g_00174a00_natives[14];   // the functions are in part 3, signatures in INDEX.md

// @00134fb0
extern "C" XrResult xrEnumerateInstanceExtensionProperties(const char* layerName, uint32_t capacity, uint32_t* count,
                                                           XrExtensionProperties* properties) {
    if (layerName) return XR_ERROR_API_LAYER_NOT_PRESENT;            // -36
    if (!count) return XR_ERROR_VALIDATION_FAILURE;
    *count = 22;
    if (capacity == 0) return XR_SUCCESS;
    if (capacity < 22) return XR_ERROR_SIZE_INSUFFICIENT;
    for (int i = 0; i < 22; i++) {                                   // type and next are left as the caller set them
        strcpy(properties[i].extensionName, g_00174838_extensions[i].name);
        properties[i].extensionVersion = g_00174838_extensions[i].version;
    }
    return XR_SUCCESS;
}

// @00135044
extern "C" XrResult xrEnumerateApiLayerProperties(uint32_t, uint32_t* count, XrApiLayerProperties*) {
    *count = 0;
    return XR_SUCCESS;
}

// Inlined in xrCreateInstance (0013552c..0013583c, file address 3552c..3583c): loads GameView from the DEX in memory.
// The class loader of the game's activity is the parent.
static void loadGameViewClass(JniScope& jni, jobject activity) {
    JNIEnv* env = jni.env;
    jclass loaderClass = env->FindClass("dalvik/system/InMemoryDexClassLoader");
    jobject dex = env->NewDirectByteBuffer((void*)g_0011aaf8_gameViewDex, g_0011aaf8_gameViewDexEnd - g_0011aaf8_gameViewDex);           // @0013554c
    jmethodID init = env->GetMethodID(loaderClass, "<init>", "(Ljava/nio/ByteBuffer;Ljava/lang/ClassLoader;)V");
    jclass activityClass = env->GetObjectClass(activity);
    jmethodID getClassLoader = env->GetMethodID(env->FindClass("java/lang/Class"), "getClassLoader", "()Ljava/lang/ClassLoader;");
    jobject parent = env->CallObjectMethod(activityClass, getClassLoader);
    jobject loader = env->NewObject(loaderClass, init, dex, parent);
    if (!jni.failed()) {
        jmethodID loadClass = env->GetMethodID(env->FindClass("java/lang/ClassLoader"), "loadClass",
                                               "(Ljava/lang/String;)Ljava/lang/Class;");
        jobject gameView = env->CallObjectMethod(loader, loadClass, env->NewStringUTF("com.stormwiwormpi.metulas.vr.GameView"));
        if (!jni.failed() && gameView) g_0017c8f8_gameViewClass = (jclass)env->NewGlobalRef(gameView);
    }
    if (g_0017c8f8_gameViewClass) {
        env->RegisterNatives(g_0017c8f8_gameViewClass, g_00174a00_natives, 14);
        jni.failed();
        g_0017c8a8_onPicture = env->GetMethodID(g_0017c8f8_gameViewClass, "onPicture", "()V");
        g_0017c900_onMenu = env->GetMethodID(g_0017c8f8_gameViewClass, "onMenu", "(Z)V");
        g_0017c878_onEnded = env->GetMethodID(g_0017c8f8_gameViewClass, "onEnded", "()V");
        g_0017c8c8_buzz = env->GetMethodID(g_0017c8f8_gameViewClass, "buzz", "(IFJ)V");
        jni.failed();
    }
}

// Inlined in xrCreateInstance (00135460..00135934): opens the GameView over the activity of the game.
static void openGameView(jobject activity) {
    JniScope jni;
    JNIEnv* env = jni.env;
    if (!activity || !env) return;
    if (g_0017c870_activity && g_0017c8c0_gameView && env->IsSameObject(g_0017c870_activity, activity)) return;
    if (g_0017c870_activity) env->DeleteGlobalRef(g_0017c870_activity);
    g_0017c870_activity = env->NewGlobalRef(activity);
    env->PushLocalFrame(24);
    if (!g_0017c8f8_gameViewClass) loadGameViewClass(jni, activity);
    if (g_0017c8f8_gameViewClass) {
        jclass c = g_0017c8f8_gameViewClass;
        jmethodID open = env->GetStaticMethodID(c, "open", "(Landroid/app/Activity;)Lcom/stormwiwormpi/metulas/vr/GameView;");
        jobject view = env->CallStaticObjectMethod(c, open, activity);
        if (!jni.failed() && view) {
            if (g_0017c8c0_gameView) env->DeleteGlobalRef(g_0017c8c0_gameView);
            g_0017c8c0_gameView = env->NewGlobalRef(view);
        }
    } else {
        LOGE("GameView could not be loaded");                        // not an error for the caller: there is just no picture
    }
    env->PopLocalFrame(nullptr);
}

// @00135050
extern "C" XrResult xrCreateInstance(const XrInstanceCreateInfo* info, XrInstance* out) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    if (g_0017c680_instance) return XR_ERROR_LIMIT_REACHED;
    uint64_t version = info->applicationInfo.apiVersion;
    if (version >> 48 != 1) return XR_ERROR_API_VERSION_UNSUPPORTED;
    for (uint32_t i = 0; i < info->enabledExtensionCount; i++) {
        const char* name = info->enabledExtensionNames[i];
        bool known = false;
        for (const ExtensionEntry& e : g_00174838_extensions) known |= strcmp(e.name, name) == 0;
        // the two loader extensions are accepted but not listed
        if (strcmp("XR_KHR_loader_init", name) != 0 && strcmp("XR_KHR_loader_init_android", name) != 0 && !known) {
            LOGE("the game needs %s", name);
            return XR_ERROR_EXTENSION_NOT_PRESENT;
        }
    }
    const XrInstanceCreateInfoAndroidKHR* android = nullptr;
    for (auto* n = (const XrBaseInStructure*)info->next; n; n = n->next)
        if (n->type == XR_TYPE_INSTANCE_CREATE_INFO_ANDROID_KHR) {
            android = (const XrInstanceCreateInfoAndroidKHR*)n;
            g_0017c868_vm = (JavaVM*)android->applicationVM;
            break;
        }
    // without the Android structure, the VM and activity of xrInitializeLoaderKHR are used
    if (!g_0017c868_vm || (!android && !g_0017c870_activity)) {
        LOGE("no activity in xrCreateInstance");
        return XR_ERROR_INITIALIZATION_FAILED;
    }
    g_0017c680_instance = new Instance{};
    g_0017c680_instance->apiVersion = version;
    g_0017c680_instance->appName = info->applicationInfo.applicationName;
    for (uint32_t i = 0; i < info->enabledExtensionCount; i++)
        g_0017c680_instance->extensions.insert(info->enabledExtensionNames[i]);
    LOGI("game \"%s\", engine \"%s\", OpenXR %d.%d", info->applicationInfo.applicationName, info->applicationInfo.engineName,
         (int)(g_0017c680_instance->apiVersion >> 48), (int)(g_0017c680_instance->apiVersion >> 32 & 0xffff));
    for (const std::string& e : g_0017c680_instance->extensions) LOGI("  %s", e.c_str());
    openGameView(android ? (jobject)android->applicationActivity : g_0017c870_activity);
    std::call_once(g_0017c910_sensorOnce, fn_0014ab24_startSensorThread);
    *out = (XrInstance)g_0017c680_instance;
    return XR_SUCCESS;
}

// @00135a64  The handle is not looked at. GameView, VM, session and sensor thread stay as they are.
extern "C" XrResult xrDestroyInstance(XrInstance) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    delete g_0017c680_instance;
    g_0017c680_instance = nullptr;
    g_0017c6b0_events.clear();
    return XR_SUCCESS;
}

// @00135b34
extern "C" XrResult xrGetInstanceProperties(XrInstance, XrInstanceProperties* p) {
    p->runtimeVersion = XR_MAKE_VERSION(14, 0, 0);                   // 0010ed60
    memcpy(p->runtimeName, "Metulas", 8);
    return XR_SUCCESS;
}

// @00135b48
extern "C" XrResult xrPollEvent(XrInstance, XrEventDataBuffer* out) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    fn_00135c38_updateSession();
    if (g_0017c6b0_events.empty()) return XR_EVENT_UNAVAILABLE;
    *out = g_0017c6b0_events.front();                                // all 0xfb0 bytes
    g_0017c6b0_events.pop_front();
    return XR_SUCCESS;
}

// @0013bcd0  Index of the string in g_0017c6e8_paths; new strings are added.
XrPath fn_0013bcd0_internPath(const std::string& s) {
    auto it = g_0017c700_pathIds.find(s);
    if (it != g_0017c700_pathIds.end()) return it->second;
    g_0017c6e8_paths.push_back(s);
    XrPath id = g_0017c6e8_paths.size() - 1;
    g_0017c700_pathIds[s] = id;
    return id;
}

// @0013bba4  Only the leading '/' is checked.
extern "C" XrResult xrStringToPath(XrInstance, const char* s, XrPath* path) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    if (!s || *s != '/') return XR_ERROR_PATH_FORMAT_INVALID;
    *path = fn_0013bcd0_internPath(s);
    return XR_SUCCESS;
}

// @0013bde0
extern "C" XrResult xrPathToString(XrInstance, XrPath path, uint32_t capacity, uint32_t* count, char* buffer) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    if (path == XR_NULL_PATH || path >= g_0017c6e8_paths.size()) return XR_ERROR_PATH_INVALID;
    const std::string& s = g_0017c6e8_paths[path];
    *count = (uint32_t)s.size() + 1;
    if (capacity == 0) return XR_SUCCESS;
    if (capacity < s.size() + 1) return XR_ERROR_SIZE_INSUFFICIENT;
    memcpy(buffer, s.c_str(), s.size() + 1);
    return XR_SUCCESS;
}

// @0013bec8
extern "C" XrResult xrGetSystem(XrInstance, const XrSystemGetInfo* info, XrSystemId* id) {
    if (info->formFactor != XR_FORM_FACTOR_HEAD_MOUNTED_DISPLAY) return XR_ERROR_FORM_FACTOR_UNSUPPORTED;
    *id = 1;
    return XR_SUCCESS;
}

// @0013beec  The game is told that the phone is a Quest 2.
extern "C" XrResult xrGetSystemProperties(XrInstance, XrSystemId id, XrSystemProperties* p) {
    if (id != 1) return XR_ERROR_SYSTEM_INVALID;
    p->systemId = 1;
    p->vendorId = 0x2833;
    memcpy(p->systemName, "Oculus Quest2", 14);
    p->graphicsProperties = {4096, 4096, 16};                        // height, width, layers (0010ed90)
    p->trackingProperties.orientationTracking = XR_TRUE;
    p->trackingProperties.positionTracking = XR_TRUE;
    for (auto* n = (XrBaseOutStructure*)p->next; n; n = n->next) {
        if (n->type == XR_TYPE_SYSTEM_HAND_TRACKING_PROPERTIES_EXT)
            ((XrSystemHandTrackingPropertiesEXT*)n)->supportsHandTracking = XR_FALSE;
        else if (n->type == XR_TYPE_SYSTEM_COLOR_SPACE_PROPERTIES_FB)
            ((XrSystemColorSpacePropertiesFB*)n)->colorSpace = XR_COLOR_SPACE_REC709_FB;
    }
    return XR_SUCCESS;
}

// @0013bf88
extern "C" XrResult xrEnumerateEnvironmentBlendModes(XrInstance, XrSystemId, XrViewConfigurationType, uint32_t capacity,
                                                     uint32_t* count, XrEnvironmentBlendMode* modes) {
    if (!count) return XR_ERROR_VALIDATION_FAILURE;
    *count = 1;
    if (capacity != 0) modes[0] = XR_ENVIRONMENT_BLEND_MODE_OPAQUE;
    return XR_SUCCESS;
}

// @0013bfac
extern "C" XrResult xrEnumerateViewConfigurations(XrInstance, XrSystemId, uint32_t capacity, uint32_t* count,
                                                  XrViewConfigurationType* types) {
    if (!count) return XR_ERROR_VALIDATION_FAILURE;
    *count = 1;
    if (capacity != 0) types[0] = XR_VIEW_CONFIGURATION_TYPE_PRIMARY_STEREO;
    return XR_SUCCESS;
}

// @0013bfd4
extern "C" XrResult xrGetViewConfigurationProperties(XrInstance, XrSystemId, XrViewConfigurationType type,
                                                     XrViewConfigurationProperties* p) {
    if (type != XR_VIEW_CONFIGURATION_TYPE_PRIMARY_STEREO) return XR_ERROR_VIEW_CONFIGURATION_TYPE_UNSUPPORTED;
    p->viewConfigurationType = XR_VIEW_CONFIGURATION_TYPE_PRIMARY_STEREO;
    p->fovMutable = XR_TRUE;
    return XR_SUCCESS;
}

// @0013bff8  Waits up to one second (40 x 25 ms) for the first nScreen. 1600 x 720 is used when it does not come.
extern "C" XrResult xrEnumerateViewConfigurationViews(XrInstance, XrSystemId, XrViewConfigurationType type, uint32_t capacity,
                                                      uint32_t* count, XrViewConfigurationView* views) {
    if (type != XR_VIEW_CONFIGURATION_TYPE_PRIMARY_STEREO) return XR_ERROR_VIEW_CONFIGURATION_TYPE_UNSUPPORTED;
    for (int i = 0; i < 40; i++) {
        int32_t width;
        { std::lock_guard<std::mutex> l(g_0017c4a8_screen.mutex); width = g_0017c4a8_screen.width; }
        if (width != 0) break;
        usleep(25000);
    }
    std::lock_guard<std::mutex> l(g_0017c4a8_screen.mutex);
    const Screen& s = g_0017c4a8_screen;
    float w = (float)(s.width ? s.width : 1600), h = (float)(s.height ? s.height : 720);
    float pixels = 910000.0f;                                        // at most this many per eye
    if (s.viewer) { w = w / 2; pixels = 1210000.0f; }                // viewer: half of the screen per eye
    if (!count) return XR_ERROR_VALIDATION_FAILURE;
    *count = 2;
    if (capacity == 0) return XR_SUCCESS;
    if (capacity == 1) return XR_ERROR_SIZE_INSUFFICIENT;
    float scale = fminf(std::sqrt(pixels / (w * h)), 1.0f);
    uint32_t vw = ((uint32_t)(w * scale) + 7) & ~7u, vh = ((uint32_t)(h * scale) + 7) & ~7u;
    for (int i = 0; i < 2; i++) {
        views[i].recommendedImageRectWidth = vw;
        views[i].maxImageRectWidth = 4096;
        views[i].recommendedImageRectHeight = vh;
        views[i].maxImageRectHeight = 4096;
        views[i].recommendedSwapchainSampleCount = 1;
        views[i].maxSwapchainSampleCount = 1;
    }
    return XR_SUCCESS;
}
