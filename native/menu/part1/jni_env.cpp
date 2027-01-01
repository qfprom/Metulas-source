// Java side: JNI_OnLoad, xrInitializeLoaderKHR, the "this call comes from Metulas" mark, starting of apps.
#include "globals.h"
#include <unistd.h>
#include <cstdlib>

// 0014d0dc CallObjectMethod, 00150b58 CallVoidMethod: the varargs wrappers of jni.h.

// 00128134
extern "C" JNIEXPORT jint JNI_OnLoad(JavaVM* vm, void* reserved) {
    if (vm) g_001a4458 = vm;
    // The real library is opened with dlopen and its JNI_OnLoad is passed on by hand.
    auto real = realFunction<jint (*)(JavaVM*, void*)>("JNI_OnLoad");
    if (!real) return JNI_VERSION_1_6;
    return real(vm, reserved);
}

// 00128f50
extern "C" XrResult xrInitializeLoaderKHR(const XrLoaderInitInfoBaseHeaderKHR* info) {
    auto* android = (const XrLoaderInitInfoAndroidKHR*)info;
    if (android && android->type == XR_TYPE_LOADER_INIT_INFO_ANDROID_KHR && android->applicationVM && android->applicationContext) {
        g_001a4458 = (JavaVM*)android->applicationVM;
        JNIEnv* env = nullptr;
        // Only when this thread is attached already; other places attach it.
        if (g_001a4458->GetEnv((void**)&env, JNI_VERSION_1_6) == JNI_OK && env) {
            if (g_001a4460) env->DeleteGlobalRef(g_001a4460);
            g_001a4460 = env->NewGlobalRef((jobject)android->applicationContext);
        }
    }
    auto real = realFunction<PFN_xrInitializeLoaderKHR>("xrInitializeLoaderKHR");
    if (!real) {
        // Second try: ask without an instance. The result code is not looked at.
        fn_0014dab8_loadRuntime();
        if (g_001a4480) {
            PFN_xrGetInstanceProcAddr get = g_001a4470;
            if (!get) get = (PFN_xrGetInstanceProcAddr)dlsym(g_001a4480, "xrGetInstanceProcAddr");
            if (get) get(XR_NULL_HANDLE, "xrInitializeLoaderKHR", (PFN_xrVoidFunction*)&real);
        }
    }
    MetulasCallGuard guard;
    fn_00129148_beginMetulasCall(&guard);
    XrResult r = real ? real(info) : XR_ERROR_FUNCTION_UNSUPPORTED;
    fn_001293f0_endMetulasCall(&guard);
    return r;
}

// 00129148: constructor of the guard. Inside Metulas (environment variable METULAS_GAME_XR is set) the game's context
// is wrapped in a class with a static int "asMetulas". It gets the id of this thread, so that Java code called by the
// runtime on this thread sees Metulas and not the game. Elsewhere the class is not found and the guard does nothing.
void fn_00129148_beginMetulasCall(MetulasCallGuard* g) {
    g->env = nullptr;
    g->owner = nullptr;
    g->field = nullptr;
    g->attached = false;
    if (!g_001a4458 || !g_001a4460 || !getenv("METULAS_GAME_XR")) return;

    if (g_001a4458->GetEnv((void**)&g->env, JNI_VERSION_1_6) != JNI_OK)
        g->attached = g_001a4458->AttachCurrentThread(&g->env, nullptr) == JNI_OK;
    if (!g->env || g->env->PushLocalFrame(16) < 0) {
        g->env = nullptr;                                   // a thread attached just now stays attached
        return;
    }
    jobject context = g_001a4460;
    for (unsigned depth = 0; context && !g->field && depth < 8; depth++) {
        JNIEnv* env = g->env;
        jclass c = env->GetObjectClass(context);
        g->field = env->GetStaticFieldID(c, "asMetulas", "I");
        if (env->ExceptionCheck()) env->ExceptionClear();
        if (g->field) {
            g->owner = c;
            break;
        }
        jclass wrapper = env->FindClass("android/content/ContextWrapper");
        if (wrapper && env->IsInstanceOf(context, wrapper)) {
            jmethodID base = env->GetMethodID(wrapper, "getBaseContext", "()Landroid/content/Context;");
            context = env->CallObjectMethod(context, base);
        } else {
            context = nullptr;
        }
        if (env->ExceptionCheck()) env->ExceptionClear();
    }
    if (g->field) g->env->SetStaticIntField(g->owner, g->field, gettid());
}

// 001293f0: destructor of the guard (also inlined in the three xr functions that use it)
void fn_001293f0_endMetulasCall(MetulasCallGuard* g) {
    if (!g->env) return;
    if (g->field) g->env->SetStaticIntField(g->owner, g->field, 0);
    g->env->PopLocalFrame(nullptr);
    if (g->attached) g_001a4458->DetachCurrentThread();
}

// 0012b58c: std::unique_ptr<MetulasCallGuard>::reset(), used by xrCreateInstance when it leaves by an exception
void fn_0012b58c_resetGuard(MetulasCallGuard** owner) {
    MetulasCallGuard* g = *owner;
    *owner = nullptr;
    if (!g) return;
    fn_001293f0_endMetulasCall(g);
    operator delete(g);
}

// 0012fe14: starts the launch activity of a package from the game. "@self" is the package of the game's own context.
// finishGame also ends the activity of the game and takes it out of the list of recent apps.
void fn_0012fe14_launchPackage(const char* package, bool finishGame) {
    if (!g_001a4458 || !g_001a4460) return;
    JNIEnv* env = nullptr;
    const bool wasDetached = g_001a4458->GetEnv((void**)&env, JNI_VERSION_1_6) != JNI_OK;
    if (wasDetached && g_001a4458->AttachCurrentThread(&env, nullptr) != JNI_OK) return;
    if (env) {
        if (jclass contextClass = env->GetObjectClass(g_001a4460)) {
            jmethodID getPackageName = env->GetMethodID(contextClass, "getPackageName", "()Ljava/lang/String;");
            jmethodID getPackageManager = env->GetMethodID(contextClass, "getPackageManager", "()Landroid/content/pm/PackageManager;");
            jmethodID startActivity = env->GetMethodID(contextClass, "startActivity", "(Landroid/content/Intent;)V");
            if (package && getPackageManager && startActivity) {
                jobject name = strcmp(package, "@self") == 0 && getPackageName
                                   ? env->CallObjectMethod(g_001a4460, getPackageName)
                                   : env->NewStringUTF(package);
                jobject manager = env->CallObjectMethod(g_001a4460, getPackageManager);
                if (name && manager) {
                    if (jclass managerClass = env->GetObjectClass(manager)) {
                        jmethodID getIntent = env->GetMethodID(managerClass, "getLaunchIntentForPackage",
                                                               "(Ljava/lang/String;)Landroid/content/Intent;");
                        jobject intent = getIntent ? env->CallObjectMethod(manager, getIntent, name) : nullptr;
                        if (intent) {
                            jclass intentClass = env->GetObjectClass(intent);
                            if (intentClass) {
                                // FLAG_ACTIVITY_NEW_TASK | SINGLE_TOP | REORDER_TO_FRONT | NO_ANIMATION
                                if (jmethodID addFlags = env->GetMethodID(intentClass, "addFlags", "(I)Landroid/content/Intent;"))
                                    env->CallObjectMethod(intent, addFlags, 0x30030000);   // the returned reference is not freed
                            }
                            env->CallVoidMethod(g_001a4460, startActivity, intent);
                            if (env->ExceptionCheck()) env->ExceptionClear();
                            if (intentClass) env->DeleteLocalRef(intentClass);
                            env->DeleteLocalRef(intent);
                        }
                        env->DeleteLocalRef(managerClass);
                    }
                }
                if (name) env->DeleteLocalRef(name);
                if (manager) env->DeleteLocalRef(manager);
            }
            if (finishGame) {
                jmethodID finish = env->GetMethodID(contextClass, "finishAndRemoveTask", "()V");
                bool failed = env->ExceptionCheck();
                if (failed) env->ExceptionClear();
                if (failed || !finish) {
                    finish = env->GetMethodID(contextClass, "finish", "()V");
                    if (env->ExceptionCheck()) {
                        env->ExceptionClear();
                        finish = nullptr;
                    }
                }
                if (finish) {
                    env->CallVoidMethod(g_001a4460, finish);
                    if (env->ExceptionCheck()) env->ExceptionClear();
                }
            }
            env->DeleteLocalRef(contextClass);
        }
        if (env->ExceptionCheck()) env->ExceptionClear();
    }
    if (wasDetached) g_001a4458->DetachCurrentThread();
}
