// xrEndFrame, stage c: 0013b440..0013b9d8. Makes all swapchains of the menu, once per session.
#include "001396a4_frame.h"

void m1396a4_createSwapchains(bool menu) {
    if (!(menu || g_001a4410) || g_0019b748 || !g_0019a3c0 || !g_0019a3c8) return;
    fn_0012bc84_panelDefaults();
    const auto formats = REAL_XR(xrEnumerateSwapchainFormats);
    const auto create  = REAL_XR(xrCreateSwapchain);
    const auto images  = REAL_XR(xrEnumerateSwapchainImages);
    if (!images || !formats || !create) return;                                // tried again in the next frame

    uint32_t count = 0;
    formats(g_0019a3c0, 0, &count, nullptr);
    std::vector<int64_t> list(count);
    if (count) formats(g_0019a3c0, count, &count, list.data());
    const auto pick = [&](int64_t first, int64_t second) -> int64_t {
        for (int64_t f : list) if (f == first) return f;
        for (int64_t f : list) if (f == second) return f;
        return 0;
    };
    int64_t format = 0;
    if (g_0019a3c8 == 1) format = pick(GL_SRGB8_ALPHA8, GL_RGBA8);
    else if (g_0019a3c8 == 2) format = pick(VK_FORMAT_R8G8B8A8_SRGB, VK_FORMAT_R8G8B8A8_UNORM);
    if (!format && !list.empty()) format = list[0];
    g_0019b750 = format;

    const SwapchainMaker maker{&format, create, images};
    for (int i = 1; i <= 6; i++) {
        Panel& p = g_0019aae8[i];
        fn_0015be14_makeSwapchain(&maker, p.texW, p.texH, &p.swapchain, &p.glImages, &p.vkImages, false);
    }
    const bool left  = fn_0015be14_makeSwapchain(&maker, 640, 640, &g_0019a280, &g_0019a290, &g_0019a2c0, true);
    const bool right = fn_0015be14_makeSwapchain(&maker, 640, 640, &g_0019a288, &g_0019a2a8, &g_0019a2d8, true);
    g_0019a278 = left && right;
    fn_0015be14_makeSwapchain(&maker, 320, 128, &g_0019a308, &g_0019a310, &g_0019a328, false);
    fn_0015be14_makeSwapchain(&maker, 16, 16, &g_0019a340, &g_0019a350, &g_0019a380, false);
    if (g_001a4410) fn_0015be14_makeSwapchain(&maker, 512, 768, &g_0019a348, &g_0019a368, &g_0019a398, false);
    g_0019a3b0 = g_0019a3b1 = false;
    g_0019b748 = true;                                                         // also when some of them failed
}
