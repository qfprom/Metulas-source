// The layer watches the swapchains of the game: size, format, images and the image that is in use. Part 3 reads the
// game picture through this (field of view correction), part 4 for recording.
#include "globals.h"

// 001281ec
extern "C" XrResult xrCreateSwapchain(XrSession session, const XrSwapchainCreateInfo* info, XrSwapchain* swapchain) {
    auto real = REAL_XR(xrCreateSwapchain);
    if (!real) return XR_ERROR_FUNCTION_UNSUPPORTED;

    XrResult r = XR_ERROR_RUNTIME_FAILURE;
    bool made = false;
    if (info && (info->usageFlags & XR_SWAPCHAIN_USAGE_COLOR_ATTACHMENT_BIT)) {
        const int64_t f = info->format;
        const bool depth = (f >= 0x81a5 && f <= 0x81a7)             // GL_DEPTH_COMPONENT16, 24, 32
                           || f == 0x8cac || f == 0x8cad            // GL_DEPTH_COMPONENT32F, GL_DEPTH32F_STENCIL8
                           || f == 0x88f0                           // GL_DEPTH24_STENCIL8
                           || (f >= 0x7c && f <= 0x82);             // VK_FORMAT_D16_UNORM .. D32_SFLOAT_S8_UINT
        if (!depth) {
            // The menu wants to read the picture of the game: first with TRANSFER_SRC and SAMPLED, then only SAMPLED.
            XrSwapchainCreateInfo more = *info;
            more.usageFlags = info->usageFlags | XR_SWAPCHAIN_USAGE_TRANSFER_SRC_BIT | XR_SWAPCHAIN_USAGE_SAMPLED_BIT;   // | 28
            r = real(session, &more, swapchain);
            made = r >= 0;
            if (!made) {
                more.usageFlags = info->usageFlags | XR_SWAPCHAIN_USAGE_SAMPLED_BIT;                                     // | 20
                r = real(session, &more, swapchain);
                made = r >= 0;
            }
        }
    }
    if (!made) r = real(session, info, swapchain);

    if (swapchain && r >= 0 && info && *swapchain) {
        std::lock_guard<std::mutex> lock(g_001a4560);
        GameSwapchain& s = g_001a4588[(uint64_t)*swapchain];
        s.w = info->width;
        s.h = info->height;
        s.arraySize = info->arraySize < 2 ? 1 : info->arraySize;
        s.sampleCount = info->sampleCount < 2 ? 1 : info->sampleCount;
        s.glImages.clear();
        s.vkImages.clear();
        s.format = info->format;
        s.hasReleased = false;
    }
    return r;
}

// 00128410
extern "C" XrResult xrDestroySwapchain(XrSwapchain swapchain) {
    {
        std::lock_guard<std::mutex> lock(g_001a4560);
        auto it = g_001a4588.find((uint64_t)swapchain);
        // The views and descriptor sets of ALL swapchains are thrown away, part 3 makes the needed ones again.
        if (it != g_001a4588.end() && !it->second.vkImages.empty() && !g_001a4c08.sets.empty() && g_0019a3d8.device &&
            g_001a4c08.vkLoaded) {
            // Ghidra shows this call without an argument.
            if (g_001a4d98.DeviceWaitIdle) g_001a4d98.DeviceWaitIdle(g_0019a3d8.device);
            for (WarpSet& s : g_001a4c08.sets)
                if (s.view && g_001a4d98.DestroyImageView) g_001a4d98.DestroyImageView(g_0019a3d8.device, s.view, nullptr);
            g_001a4c08.sets.clear();
            if (g_001a4c08.pool && g_001a4d98.ResetDescriptorPool)
                g_001a4d98.ResetDescriptorPool(g_0019a3d8.device, g_001a4c08.pool, 0);
        }
        g_001a4588.erase((uint64_t)swapchain);
    }
    auto real = REAL_XR(xrDestroySwapchain);
    return real ? real(swapchain) : XR_ERROR_FUNCTION_UNSUPPORTED;
}

// 001286c8 is std::unordered_map::find for g_001a4588, 00128b80 is std::vector<VkImage>::resize: library templates.

// 001287a0
extern "C" XrResult xrEnumerateSwapchainImages(XrSwapchain swapchain, uint32_t capacity, uint32_t* count,
                                               XrSwapchainImageBaseHeader* images) {
    auto real = REAL_XR(xrEnumerateSwapchainImages);
    if (!real) return XR_ERROR_FUNCTION_UNSUPPORTED;
    XrResult r = real(swapchain, capacity, count, images);
    if (!count || !images || r < 0 || !*count) return r;

    if (g_0019a3c8 == 2) {
        if (images->type != XR_TYPE_SWAPCHAIN_IMAGE_VULKAN_KHR) return r;
        auto* list = (const XrSwapchainImageVulkanKHR*)images;
        std::lock_guard<std::mutex> lock(g_001a4560);
        auto it = g_001a4588.find((uint64_t)swapchain);
        if (it != g_001a4588.end()) {
            it->second.vkImages.resize(*count);
            for (uint32_t i = 0; i < *count; i++) it->second.vkImages[i] = list[i].image;
        }
    } else if (g_0019a3c8 == 1) {
        if (images->type != XR_TYPE_SWAPCHAIN_IMAGE_OPENGL_ES_KHR) return r;
        auto* list = (const XrSwapchainImageOpenGLESKHR*)images;
        std::lock_guard<std::mutex> lock(g_001a4560);
        auto it = g_001a4588.find((uint64_t)swapchain);
        if (it != g_001a4588.end()) {
            it->second.glImages.resize(*count);
            for (uint32_t i = 0; i < *count; i++) it->second.glImages[i] = list[i].image;
        }
    }
    return r;
}

// 00128bac
extern "C" XrResult xrAcquireSwapchainImage(XrSwapchain swapchain, const XrSwapchainImageAcquireInfo* info, uint32_t* index) {
    auto real = REAL_XR(xrAcquireSwapchainImage);
    if (!real) return XR_ERROR_FUNCTION_UNSUPPORTED;
    XrResult r = real(swapchain, info, index);
    if (!index || r < 0) return r;
    std::lock_guard<std::mutex> lock(g_001a4560);
    auto it = g_001a4588.find((uint64_t)swapchain);
    if (it != g_001a4588.end()) it->second.acquired = *index;
    return r;
}

// 00128d88
extern "C" XrResult xrReleaseSwapchainImage(XrSwapchain swapchain, const XrSwapchainImageReleaseInfo* info) {
    auto real = REAL_XR(xrReleaseSwapchainImage);
    if (!real) return XR_ERROR_FUNCTION_UNSUPPORTED;
    XrResult r = real(swapchain, info);
    if (r < 0) return r;
    std::lock_guard<std::mutex> lock(g_001a4560);
    auto it = g_001a4588.find((uint64_t)swapchain);
    if (it != g_001a4588.end()) {
        // The last acquired one. With several images acquired at a time this is the newest, not the released one.
        it->second.released = it->second.acquired;
        it->second.hasReleased = true;
    }
    return r;
}
