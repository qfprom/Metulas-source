// 00147084 .. 00147330 and 00149cc4: vibration, start by the OpenXR loader.
#include "types.h"

// 00147084
// Sends GameView.buzz(side, amplitude, milliseconds). Frequency and the action itself are not used.
// A negative duration (XR_MIN_HAPTIC_DURATION) becomes 20 ms. Always succeeds, also without a GameView.
// (001472b8 is JNIEnv::CallVoidMethod.)
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrApplyHapticFeedback(XrSession, const XrHapticActionInfo* hapticActionInfo,
                                                                const XrHapticBaseHeader* hapticFeedback) {
    if (hapticFeedback->type != XR_TYPE_HAPTIC_VIBRATION || !g_0017c8c0_gameView || !g_0017c8c8_buzz) return XR_SUCCESS;
    const auto* vibration = reinterpret_cast<const XrHapticVibration*>(hapticFeedback);

    jint side;   // 0 left, 1 right; no subaction path means right
    {
        std::lock_guard<std::recursive_mutex> guard(g_0017c688_lock);
        side = handOf(hapticActionInfo->subactionPath);
    }
    JniScope jni;
    if (jni.env) {
        const jlong ms = vibration->duration < 0 ? 20 : vibration->duration / 1000000;
        jni.env->CallVoidMethod(g_0017c8c0_gameView, g_0017c8c8_buzz, side, static_cast<jdouble>(vibration->amplitude), ms);
        jni.failed();
    }
    return XR_SUCCESS;
}

// 00147328: a running vibration is not stopped.
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrStopHapticFeedback(XrSession, const XrHapticActionInfo*) { return XR_SUCCESS; }

// 00147330
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrInitializeLoaderKHR(const XrLoaderInitInfoBaseHeaderKHR* loaderInitInfo) {
    if (loaderInitInfo && loaderInitInfo->type == XR_TYPE_LOADER_INIT_INFO_ANDROID_KHR)
        g_0017c868_vm = static_cast<JavaVM*>(reinterpret_cast<const XrLoaderInitInfoAndroidKHR*>(loaderInitInfo)->applicationVM);
    return XR_SUCCESS;
}

// 00149cc4: loaderInfo is not looked at; the versions are those of OpenXR 1.1.59.
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrNegotiateLoaderRuntimeInterface(const XrNegotiateLoaderInfo*,
                                                                            XrNegotiateRuntimeRequest* runtimeRequest) {
    if (!runtimeRequest) return XR_ERROR_INITIALIZATION_FAILED;
    runtimeRequest->runtimeInterfaceVersion = 1;
    runtimeRequest->runtimeApiVersion = XR_MAKE_VERSION(1, 1, 59);
    runtimeRequest->getInstanceProcAddr = xrGetInstanceProcAddr;
    return XR_SUCCESS;
}
