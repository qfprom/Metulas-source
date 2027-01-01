// xrCreateInstance and xrDestroyInstance: adds the extensions of the menu to those of the game.
#include "globals.h"
#include <sys/socket.h>

typedef XrResult (*PFN_metulasMenuLink)(MenuLinkTable* table);     // UNSURE: return type, it is not used

// 0012a0b8. A lambda with three captured references: `available`, `wanted` (the finished list) and `names` (the same
// vector as wanted in the binary; once read through a pointer to a pointer). If the runtime offers the extension the
// flag is set, and the name is added unless the game asks for it anyway.
static void fn_0012a0b8_addExtension(const std::vector<XrExtensionProperties>& available, std::vector<const char*>& names,
                                     const char* name, bool* flag) {
    for (const XrExtensionProperties& e : available) {
        if (strcmp(e.extensionName, name) != 0) continue;
        *flag = true;
        for (const char* n : names)
            if (n && strcmp(n, name) == 0) return;
        names.push_back(name);
        return;
    }
}

static bool asksFor(const XrInstanceCreateInfo* info, const char* name) {          // inlined
    bool found = false;
    for (uint32_t i = 0; i < info->enabledExtensionCount; i++)
        if (info->enabledExtensionNames[i] && strcmp(info->enabledExtensionNames[i], name) == 0) found = true;
    return found;
}

// 00129464
extern "C" XrResult xrCreateInstance(const XrInstanceCreateInfo* info, XrInstance* instance) {
    if (info) {
        for (auto* n = (const XrBaseInStructure*)info->next; n; n = n->next) {
            if (n->type != XR_TYPE_INSTANCE_CREATE_INFO_ANDROID_KHR) continue;
            auto* android = (const XrInstanceCreateInfoAndroidKHR*)n;
            g_001a4458 = (JavaVM*)android->applicationVM;
            if (!g_001a4458 || !android->applicationActivity) break;
            bool attached;
            JNIEnv* env = threadEnv(g_001a4458, &attached);
            if (env) {
                if (g_001a4460) env->DeleteGlobalRef(g_001a4460);
                g_001a4460 = env->NewGlobalRef((jobject)android->applicationActivity);
            }
            if (attached) g_001a4458->DetachCurrentThread();
        }
    }
    auto real = REAL_XR(xrCreateInstance);
    if (!real) return XR_ERROR_RUNTIME_FAILURE;

    auto* guard = new MetulasCallGuard;                     // std::unique_ptr, see fn_0012b58c
    fn_00129148_beginMetulasCall(guard);

    bool cylinder = false, colorScaleBias = false, handTracking = false, handMesh = false, refreshRate = false,
         performance = false, passthrough = false, surfaceSwapchain = false, layerSettings = false;
    std::vector<const char*> names;
    XrResult r;
    if (!info) {
        r = real(nullptr, instance);
    } else {
        XrInstanceCreateInfo more = *info;
        for (uint32_t i = 0; i < info->enabledExtensionCount; i++) names.push_back(info->enabledExtensionNames[i]);

        if (auto enumerate = REAL_XR(xrEnumerateInstanceExtensionProperties)) {
            uint32_t count = 0;
            if (enumerate(nullptr, 0, &count, nullptr) >= 0 && count) {
                std::vector<XrExtensionProperties> available(count, XrExtensionProperties{XR_TYPE_EXTENSION_PROPERTIES});
                if (enumerate(nullptr, count, &count, available.data()) >= 0) {
                    fn_0012a0b8_addExtension(available, names, "XR_KHR_composition_layer_cylinder", &cylinder);
                    fn_0012a0b8_addExtension(available, names, "XR_KHR_composition_layer_color_scale_bias", &colorScaleBias);
                    fn_0012a0b8_addExtension(available, names, "XR_EXT_hand_tracking", &handTracking);
                    if (handTracking) fn_0012a0b8_addExtension(available, names, "XR_FB_hand_tracking_mesh", &handMesh);
                    fn_0012a0b8_addExtension(available, names, "XR_FB_display_refresh_rate", &refreshRate);
                    fn_0012a0b8_addExtension(available, names, "XR_EXT_performance_settings", &performance);
                    if (g_001a4410) fn_0012a0b8_addExtension(available, names, "XR_FB_passthrough", &passthrough);
                    fn_0012a0b8_addExtension(available, names, "XR_KHR_android_surface_swapchain", &surfaceSwapchain);
                    fn_0012a0b8_addExtension(available, names, "XR_FB_composition_layer_settings", &layerSettings);
                }
            }
        }
        more.enabledExtensionCount = (uint32_t)names.size();
        more.enabledExtensionNames = names.data();
        r = real(&more, instance);

        if (r < 0) {
            // Second try: what the game wants, plus hand tracking.
            if (handTracking) {
                std::vector<const char*> few(info->enabledExtensionNames, info->enabledExtensionNames + info->enabledExtensionCount);
                if (!asksFor(info, "XR_EXT_hand_tracking")) few.push_back("XR_EXT_hand_tracking");
                XrInstanceCreateInfo second = *info;
                second.enabledExtensionCount = (uint32_t)few.size();
                second.enabledExtensionNames = few.data();
                r = real(&second, instance);
                if (r >= 0) {
                    // Odd: refreshRate and performance stay set here and below, though they were not asked for now.
                    layerSettings = surfaceSwapchain = passthrough = handMesh = colorScaleBias = cylinder = false;
                    handTracking = true;
                }
            }
            if (r < 0) {
                // Third try: exactly what the game wants.
                layerSettings = surfaceSwapchain = passthrough = handMesh = colorScaleBias = cylinder = false;
                handTracking = asksFor(info, "XR_EXT_hand_tracking");
                r = real(info, instance);
                if (r < 0 && guard->field) {
                    // Fourth: the same without pretending to be Metulas.
                    fn_001293f0_endMetulasCall(guard);
                    operator delete(guard);
                    guard = nullptr;
                    r = real(info, instance);
                }
            }
        }
    }

    if (instance && r >= 0 && *instance) {
        fn_0012a2c4_destroyFovWarp(false);
        fn_0012a7b4_resetState();
        g_0019a3b8 = *instance;
        g_0019a4c8 = cylinder;
        g_0019a4cb = colorScaleBias;
        g_0019a4cc = handTracking;
        g_0019a4cd = handMesh;
        g_0019a4cf = refreshRate;
        g_0019a4d0 = performance;
        g_0019a4ce = passthrough;
        g_0019a4c9 = surfaceSwapchain;
        g_0019a4ca = layerSettings;
        g_001a4478 = g_0019a3b8;

        if (auto toPath = REAL_XR(xrStringToPath)) {
            toPath(g_0019a3b8, "/user/hand/left", &g_0019a9d0);
            toPath(g_0019a3b8, "/user/hand/right", &g_0019a9d8);
            toPath(g_0019a3b8, "/user/detached_controller_meta/left", &g_0019a9e8);
            toPath(g_0019a3b8, "/user/detached_controller_meta/right", &g_0019a9f0);
            toPath(g_0019a3b8, "/interaction_profiles/oculus/touch_controller", &g_0019a9e0);
        }
        fn_0012ac70_createActions(g_0019a3b8);

        g_001a4518.pressMenu = fn_0014d14c_pressMenu;
        g_001a4518.rayHitsMenu = fn_0014d284_rayHitsMenu;
        // Only libmetulas_xr.so has this export. It copies our two functions and writes its own two into the table.
        if (auto link = realFunction<PFN_metulasMenuLink>("metulasMenuLink")) {
            link(&g_001a4518);
            g_001a4414 = g_001a4518.onMenuOpen && g_001a4518.pointerState;
        }
        LOGI("Hooked xrCreateInstance -> %p (cyl=%d csb=%d hm=%d)", (void*)g_0019a3b8, cylinder, colorScaleBias, handMesh);
    }
    if (guard) {
        fn_001293f0_endMetulasCall(guard);
        operator delete(guard);
    }
    return r;
}

// 0012b618
extern "C" XrResult xrDestroyInstance(XrInstance instance) {
    if (g_0019a3b8 == instance) {
        {
            std::lock_guard<std::mutex> lock(g_0019b768);
            g_0019b758 = false;
            ++g_001a4430;
            if (g_0019b764 >= 0) {
                shutdown(g_0019b764, SHUT_RDWR);            // the link thread closes it
                g_0019b764 = -1;
            }
        }
        fn_0012a2c4_destroyFovWarp(false);                  // the GPU objects are forgotten, not freed
        fn_0012a7b4_resetState();
    }
    auto real = REAL_XR(xrDestroyInstance);                 // looked up before the instance is forgotten
    if (g_001a4478 == instance) g_001a4478 = XR_NULL_HANDLE;
    return real ? real(instance) : XR_ERROR_RUNTIME_FAILURE;
}
