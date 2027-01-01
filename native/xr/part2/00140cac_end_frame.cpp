// xrEndFrame, 00140cac..00143b3c. One function in the binary; the stages below were inlined:
//   00140cac..00140d08  checks                          here
//   00140d08..00141c5c  layers for each eye             00140d08_collect_layers.cpp
//   00141c5c..00141c90  choice of the graphics API      here
//   00141c90..00142bc8  draw and present with Vulkan    00141c90_vk_show.cpp
//   00142218..001425f8  draw and present with GLES      00142218_gl_show.cpp
//   00142260..001439c4  make the Vulkan swapchain       00142260_vk_chain.cpp
//   001439c4..00143b3c  counters, log, session state    here
#include "types.h"

int64_t g_0017c8b0_rateTime;                 // used by xrEndFrame only, all zero at the start (.bss)
uint64_t g_0017c8b8_rateCount;
std::atomic<bool> g_0017c930_pictureShown;

extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrEndFrame(XrSession, const XrFrameEndInfo* frameEndInfo) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    // No check for a null session: xrEndFrame without a session crashes here. The handle, displayTime and
    // environmentBlendMode are never looked at.
    if (!g_0017c6e0_session->running) return XR_ERROR_SESSION_NOT_RUNNING;
    if (!g_0017c6e0_session->frameBegun) return XR_ERROR_CALL_ORDER_INVALID;
    g_0017c6e0_session->frameBegun = false;

    bool stereo;
    std::vector<EyeLayer> layers = fn_00140d08_collectLayers(frameEndInfo, &stereo);

    // 00141c5c
    if (g_0017c8a0_window) {
        if (g_0017c6e0_session->vulkan) fn_00141c90_vkShow(layers, stereo);
        else fn_00142218_glShow(layers, stereo);
    }

    // 001439c4
    if (g_0017c6e0_session->frameCount++ == 0) LOGI("first frame");
    if (!layers.empty() && !g_0017c930_pictureShown.load()) {      // also when showing the picture failed
        g_0017c930_pictureShown.store(true);
        LOGI("first picture");
        fn_0013d334_callView(g_0017c8a8_onPicture);
    }
    int64_t now = nowNs(), passed = now - g_0017c8b0_rateTime;
    if (passed > 5000000000LL) {
        // The count is frames of the game; "layers" counts a layer once for each eye.
        if (g_0017c8b0_rateTime != 0 && g_0017c6e0_session->frameCount > g_0017c8b8_rateCount)
            LOGI("%.1f pictures a second, %zu layers",
                 (double)(g_0017c6e0_session->frameCount - g_0017c8b8_rateCount) * 1e9 / (double)passed, layers.size());
        g_0017c8b0_rateTime = now;
        g_0017c8b8_rateCount = g_0017c6e0_session->frameCount;
    }
    fn_00135c38_updateSession();
    return XR_SUCCESS;
}
