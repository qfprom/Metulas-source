// Messages 16, 21 and 22 of the home app, threads that leave the game, and Android surfaces for the home app.
#include <unistd.h>

#include <cstdlib>
#include <cstring>

#include "globals.h"

// 0014ff60
// Message 21: where the "live" picture lies. Only stored; part 3 uses it in xrEndFrame.
void fn_0014ff60_liveRequest(const void* data, uint32_t size) {
    if (size < 0x24) return;
    LiveRequest& live = liveRequest();
    std::lock_guard<std::mutex> lock(live.lock);
    memcpy(&live.source, data, 0x24);  // source .. bottom
}

// 0014ffc4
// Message 22: picture of a window. uint32 slot (0 or 1), int32 width and height (2 .. 4096), then RGBA.
void fn_0014ffc4_externalPicture(const void* data, uint32_t size) {
    if (size < 12) return;
    struct { uint32_t slot; int32_t w, h; } head;
    memcpy(&head, data, sizeof head);
    if (head.slot > 1) return;
    if (head.w < 2 || head.h < 2 || head.w > 4096 || head.h > 4096) return;
    const size_t bytes = static_cast<size_t>(head.w) * head.h * 4;
    if (size < bytes + 12) return;
    const auto* pixels = static_cast<const uint8_t*>(data) + 12;
    ExternalPicture& e = g_001a4808[head.slot];
    std::lock_guard<std::mutex> lock(e.lock);
    e.pixels.assign(pixels, pixels + bytes);
    e.width = head.w;
    e.height = head.h;
    ++e.version;
}

// 001500f4
// Message 16: starts the activity that an intent URI describes, in the name of the game. The URI comes from the home app
// (or from METULAS_GAME_SELF) and is not checked. Problems are only written to the log by the Java side.
void fn_001500f4_startIntentUri(const std::string& uri) {
    JNIEnv* env = nullptr;
    if (!g_001a4458 || !g_001a4460) return;
    const jint state = g_001a4458->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_6);
    if (state != JNI_OK && g_001a4458->AttachCurrentThread(&env, nullptr) != JNI_OK) return;
    if (env->PushLocalFrame(8) == 0) {
        jobject intent = nullptr;
        jclass type = env->FindClass("android/content/Intent");
        jmethodID parse = type ? env->GetStaticMethodID(type, "parseUri", "(Ljava/lang/String;I)Landroid/content/Intent;") : nullptr;
        if (parse) intent = env->CallStaticObjectMethod(type, parse, env->NewStringUTF(uri.c_str()), 1);  // URI_INTENT_SCHEME
        if (!env->ExceptionCheck()) {
            jclass activity = env->GetObjectClass(g_001a4460);
            jmethodID start = env->GetMethodID(activity, "startActivity", "(Landroid/content/Intent;)V");
            if (intent && start) env->CallVoidMethod(g_001a4460, start, intent);
        }
        if (env->ExceptionCheck()) {
            env->ExceptionDescribe();
            env->ExceptionClear();
        }
        env->PopLocalFrame(nullptr);
    }
    if (state != JNI_OK) g_001a4458->DetachCurrentThread();
}

// 00150bc8
// Thread. Goes to the home app and ENDS the process of the game without any clean-up.
static void* fn_00150bc8_finishThread(void*) {
    LOGI("Clean foreground Quit -> returning to Metulas Home");
    fn_0012fe14_launchPackage("com.claude.metaulas", true);
    usleep(180000);
    _exit(0);
}

// 001503cc (message 0c). Returns the result of pthread_create or pthread_detach in the binary; no caller uses it.
void fn_001503cc_startFinishThread() {
    pthread_t thread{};
    if (pthread_create(&thread, nullptr, fn_00150bc8_finishThread, nullptr) == 0) pthread_detach(thread);
}

// 00151330
// Thread. Brings the game back to the front after the menu was somewhere else.
void* fn_00151330_returnToGameThread(void*) {
    usleep(45000);
    if (const char* self = getenv("METULAS_GAME_SELF")) fn_001500f4_startIntentUri(self);
    else fn_0012fe14_launchPackage("@self", false);
    return nullptr;
}

// 0015bb9c
static void* fn_0015bb9c_leaveThread(void*) {
    LOGI("v1 mode -> Pausing game & returning straight to Metulas Home environment");
    fn_0012fe14_launchPackage("com.claude.metaulas", false);
    return nullptr;
}

// 001580dc
int fn_001580dc_leaveGameThread() {
    pthread_t thread{};
    if (int error = pthread_create(&thread, nullptr, fn_0015bb9c_leaveThread, nullptr)) return error;
    return pthread_detach(thread);
}

// 00156abc
// Swapchain whose pictures come from an Android surface. *surface keeps a global reference (an older one is deleted).
// Does not use g_001a4478 but the instance of the session. The first try leaves format and all counts at 0, as the
// extension asks; the second one is for runtimes that want real values.
bool fn_00156abc_createSurfaceSwapchain(JNIEnv* env, uint32_t w, uint32_t h, XrSwapchain* swapchain, jobject* surface) {
    PFN_xrCreateSwapchainAndroidSurfaceKHR create = nullptr;
    fn_0014dab8_loadRuntime();
    if (g_001a4480) {
        PFN_xrGetInstanceProcAddr get = g_001a4470;
        if (!get) get = reinterpret_cast<PFN_xrGetInstanceProcAddr>(dlsym(g_001a4480, "xrGetInstanceProcAddr"));
        if (get) get(g_0019a3b8, "xrCreateSwapchainAndroidSurfaceKHR", reinterpret_cast<PFN_xrVoidFunction*>(&create));
    }
    jobject made = nullptr;
    XrSwapchainCreateInfo info{XR_TYPE_SWAPCHAIN_CREATE_INFO};
    info.usageFlags = XR_SWAPCHAIN_USAGE_COLOR_ATTACHMENT_BIT | XR_SWAPCHAIN_USAGE_SAMPLED_BIT;
    info.width = w;
    info.height = h;
    XrResult result = XR_ERROR_FUNCTION_UNSUPPORTED;
    if (create) {
        result = create(g_0019a3c0, &info, swapchain, &made);
        if (XR_FAILED(result)) {
            info.format = GL_SRGB8_ALPHA8;  // also with Vulkan
            info.sampleCount = 1;
            info.faceCount = 1;
            info.arraySize = 1;
            info.mipCount = 1;
            result = create(g_0019a3c0, &info, swapchain, &made);
        }
    }
    LOGI("surface %d x %d -> %d", w, h, result);
    if (XR_FAILED(result) || !made) {
        *swapchain = XR_NULL_HANDLE;  // not destroyed when only the surface is missing
        return false;
    }
    if (*surface) env->DeleteGlobalRef(*surface);
    *surface = env->NewGlobalRef(made);
    if (env->GetObjectRefType(made) == JNILocalRefType) env->DeleteLocalRef(made);
    return true;
}

// 00156e20
// Gives a surface to the content provider of the home app, with the number the home app asked for it with.
bool fn_00156e20_sendSurface(JNIEnv* env, jobject surface, jlong ticket) {
    env->PushLocalFrame(0x18);  // result not checked
    bool taken = false;
    const char* failed = nullptr;
    jclass uriClass = env->FindClass("android/net/Uri");
    jclass bundleClass = env->FindClass("android/os/Bundle");
    jclass resolverClass = env->FindClass("android/content/ContentResolver");
    if (env->ExceptionCheck()) {
        failed = "classes";
    } else if (g_001a4460) {
        jmethodID parse = env->GetStaticMethodID(uriClass, "parse", "(Ljava/lang/String;)Landroid/net/Uri;");
        jobject uri = env->CallStaticObjectMethod(uriClass, parse, env->NewStringUTF("content://com.claude.metaulas.windows/steam"));
        jobject bundle = env->NewObject(bundleClass, env->GetMethodID(bundleClass, "<init>", "()V"));
        jmethodID putParcelable = env->GetMethodID(bundleClass, "putParcelable", "(Ljava/lang/String;Landroid/os/Parcelable;)V");
        env->CallVoidMethod(bundle, putParcelable, env->NewStringUTF("surface"), surface);
        jmethodID putLong = env->GetMethodID(bundleClass, "putLong", "(Ljava/lang/String;J)V");
        env->CallVoidMethod(bundle, putLong, env->NewStringUTF("ticket"), ticket);
        if (env->ExceptionCheck()) {
            failed = "bundle";
        } else {
            jclass activity = env->GetObjectClass(g_001a4460);
            jmethodID getResolver = env->GetMethodID(activity, "getContentResolver", "()Landroid/content/ContentResolver;");
            jobject resolver = env->CallObjectMethod(g_001a4460, getResolver);
            if (env->ExceptionCheck()) {
                failed = "resolver";
            } else if (resolver) {
                jmethodID call = env->GetMethodID(resolverClass, "call",
                    "(Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;");
                jobject answer = env->CallObjectMethod(resolver, call, uri, env->NewStringUTF("steam"), nullptr, bundle);
                if (env->ExceptionCheck()) failed = "call";
                else taken = answer != nullptr;
            }
        }
    }
    if (failed) {
        LOGW("steam: %s failed", failed);
        env->ExceptionDescribe();
        env->ExceptionClear();
    }
    env->PopLocalFrame(nullptr);
    return taken;
}

// 00156c94
// Thread. Offers the "steam" surface g_001a4920 up to four times, always with the newest ticket.
void* fn_00156c94_steamSurfaceThread(void*) {
    JNIEnv* env = nullptr;
    if (g_001a4458->AttachCurrentThread(&env, nullptr) != JNI_OK) return nullptr;
    if (jobject surface = env->NewLocalRef(g_001a4920)) {
        for (int i = 0; i < 4; ++i) {
            jlong ticket;
            {
                std::lock_guard<std::mutex> lock(g_001a48a8);
                ticket = g_001a48f8;
            }
            if (fn_00156e20_sendSurface(env, surface, ticket)) {
                LOGI("steam: Metulas draws into it");
                break;
            }
            usleep(500000);
        }
    }
    g_001a4458->DetachCurrentThread();
    return nullptr;
}

// 0015d71c
// Thread. The same for the "live" surface, three times and always with the same ticket. Frees its argument; when the
// thread cannot be attached, the argument and the global reference are lost.
void* fn_0015d71c_liveSurfaceThread(void* liveThreadArgs) {
    auto* args = static_cast<LiveThreadArgs*>(liveThreadArgs);
    JNIEnv* env = nullptr;
    if (g_001a4458->AttachCurrentThread(&env, nullptr) != JNI_OK) return nullptr;
    for (int i = 0; i < 3; ++i) {
        if (fn_00156e20_sendSurface(env, args->surface, args->source)) {
            LOGI("live: Metulas draws into it");
            break;
        }
        usleep(300000);
    }
    env->DeleteGlobalRef(args->surface);
    free(args);
    g_001a4458->DetachCurrentThread();
    return nullptr;
}
