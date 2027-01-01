// Swapchains: 0013f644..001409a0
#include "types.h"

// @0013f644  Needs a session (no null check).
extern "C" XrResult xrEnumerateSwapchainFormats(XrSession, uint32_t capacity, uint32_t* count, int64_t* formats) {
    static const int64_t gl[9] = {                                   // 0011aa48
        GL_SRGB8_ALPHA8, GL_RGBA8, GL_RGBA16F, GL_RGB10_A2, GL_DEPTH24_STENCIL8,
        GL_DEPTH_COMPONENT24, GL_DEPTH_COMPONENT16, GL_DEPTH_COMPONENT32F, GL_DEPTH32F_STENCIL8};
    static const int64_t vk[7] = {                                   // 0011aa90
        VK_FORMAT_R8G8B8A8_SRGB, VK_FORMAT_R8G8B8A8_UNORM, VK_FORMAT_R16G16B16A16_SFLOAT, VK_FORMAT_D24_UNORM_S8_UINT,
        VK_FORMAT_D16_UNORM, VK_FORMAT_D32_SFLOAT, VK_FORMAT_D32_SFLOAT_S8_UINT};
    bool vulkan = g_0017c6e0_session->vulkan;
    uint32_t n = vulkan ? 7 : 9;
    if (!count) return XR_ERROR_VALIDATION_FAILURE;
    *count = n;
    if (capacity == 0) return XR_SUCCESS;
    if (capacity < n) return XR_ERROR_SIZE_INSUFFICIENT;
    memcpy(formats, vulkan ? vk : gl, n * sizeof(int64_t));
    return XR_SUCCESS;
}

// Inlined in xrCreateSwapchain (0013fff8..0014026c).
static bool glImages(Swapchain* c, uint32_t count) {
    EglScope scope(g_0017c598_gl.pbuffer);
    if (!scope.ok) return false;
    while (glGetError() != 0) {}
    GLenum f = (GLenum)c->format;
    c->depth = f == GL_DEPTH_COMPONENT16 || f == GL_DEPTH_COMPONENT24 || f == GL_DEPTH_COMPONENT32F || f == GL_DEPTH32F_STENCIL8 ||
               f == GL_DEPTH24_STENCIL8;
    c->linear = f == GL_RGBA16F || (f == GL_SRGB8_ALPHA8 && !g_0017c598_gl.srgbDecode);
    c->textures.resize(count);
    glGenTextures(count, c->textures.data());
    GLenum target = c->arraySize > 1 ? GL_TEXTURE_2D_ARRAY : GL_TEXTURE_2D;
    for (GLuint t : c->textures) {
        glBindTexture(target, t);
        if (c->arraySize > 1) glTexStorage3D(target, c->mipCount, f, c->width, c->height, c->arraySize);
        else glTexStorage2D(target, c->mipCount, f, c->width, c->height);
        glTexParameteri(target, GL_TEXTURE_MIN_FILTER, c->depth ? GL_NEAREST : GL_LINEAR);
        glTexParameteri(target, GL_TEXTURE_MAG_FILTER, c->depth ? GL_NEAREST : GL_LINEAR);
        glTexParameteri(target, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexParameteri(target, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
    }
    glBindTexture(target, 0);
    GLenum error = glGetError();
    glFinish();                                                      // the game's context must see finished textures
    if (error == 0) return true;
    LOGE("texture 0x%x: 0x%x", f, error);
    glDeleteTextures(count, c->textures.data());
    return false;
}

// Inlined in xrCreateSwapchain (0013f7d0..0014000c); the name is in its log lines.
// On failure the Vulkan objects made so far and the command buffer are not freed.
static bool vkImages(Swapchain* c, uint32_t count, XrSwapchainUsageFlags xrUsage) {
    VkDevice device = g_0017c6e0_session->vkDevice;
    VkFormat f = (VkFormat)c->format;
    VkFormat viewFormat = f == VK_FORMAT_R8G8B8A8_SRGB ? VK_FORMAT_R8G8B8A8_UNORM : f;   // the compositor reads the coded values
    c->depth = f == VK_FORMAT_D16_UNORM || f == VK_FORMAT_D32_SFLOAT || f == VK_FORMAT_D24_UNORM_S8_UINT || f == VK_FORMAT_D32_SFLOAT_S8_UINT;
    c->linear = f == VK_FORMAT_R16G16B16A16_SFLOAT;
    VkImageAspectFlags aspect = VK_IMAGE_ASPECT_COLOR_BIT;
    VkImageUsageFlags usage = VK_IMAGE_USAGE_SAMPLED_BIT | VK_IMAGE_USAGE_COLOR_ATTACHMENT_BIT;
    if (c->depth) {
        aspect = f == VK_FORMAT_D16_UNORM || f == VK_FORMAT_D32_SFLOAT ? VK_IMAGE_ASPECT_DEPTH_BIT
                                                                       : VK_IMAGE_ASPECT_DEPTH_BIT | VK_IMAGE_ASPECT_STENCIL_BIT;
        usage = VK_IMAGE_USAGE_SAMPLED_BIT | VK_IMAGE_USAGE_DEPTH_STENCIL_ATTACHMENT_BIT;
    }
    if (xrUsage & XR_SWAPCHAIN_USAGE_TRANSFER_SRC_BIT) usage |= VK_IMAGE_USAGE_TRANSFER_SRC_BIT;
    if (xrUsage & XR_SWAPCHAIN_USAGE_TRANSFER_DST_BIT) usage |= VK_IMAGE_USAGE_TRANSFER_DST_BIT;
    if (xrUsage & XR_SWAPCHAIN_USAGE_UNORDERED_ACCESS_BIT) usage |= VK_IMAGE_USAGE_STORAGE_BIT;
    if (xrUsage & XR_SWAPCHAIN_USAGE_INPUT_ATTACHMENT_BIT_KHR) usage |= VK_IMAGE_USAGE_INPUT_ATTACHMENT_BIT;

    VkCommandBuffer commands;
    VkCommandBufferAllocateInfo allocate{VK_STRUCTURE_TYPE_COMMAND_BUFFER_ALLOCATE_INFO};
    allocate.commandPool = g_0017c718_vk.commandPool;
    allocate.commandBufferCount = 1;
    VK_CHECK("vkImages", 0x102, vkAllocateCommandBuffers(device, &allocate, &commands));
    VkCommandBufferBeginInfo begin{VK_STRUCTURE_TYPE_COMMAND_BUFFER_BEGIN_INFO};
    begin.flags = VK_COMMAND_BUFFER_USAGE_ONE_TIME_SUBMIT_BIT;
    vkBeginCommandBuffer(commands, &begin);

    for (uint32_t i = 0; i < count; i++) {
        VkImageCreateInfo ii{VK_STRUCTURE_TYPE_IMAGE_CREATE_INFO};
        ii.flags = c->depth ? 0 : VK_IMAGE_CREATE_MUTABLE_FORMAT_BIT;
        ii.imageType = VK_IMAGE_TYPE_2D;
        ii.format = f;
        ii.extent = {c->width, c->height, 1};
        ii.mipLevels = c->mipCount;
        ii.arrayLayers = c->arraySize;
        ii.samples = VK_SAMPLE_COUNT_1_BIT;                          // createInfo->sampleCount is ignored
        ii.usage = usage;
        VkImage image;
        VK_CHECK("vkImages", 0x106, vkCreateImage(device, &ii, nullptr, &image));
        c->images.push_back(image);
        VkMemoryRequirements need;
        vkGetImageMemoryRequirements(device, image, &need);
        VkMemoryAllocateInfo mi{VK_STRUCTURE_TYPE_MEMORY_ALLOCATE_INFO};
        mi.allocationSize = need.size;
        mi.memoryTypeIndex = memoryType(g_0017c6e0_session->vkPhysicalDevice, need.memoryTypeBits, VK_MEMORY_PROPERTY_DEVICE_LOCAL_BIT);
        VkDeviceMemory memory;
        VK_CHECK("vkImages", 0x109, vkAllocateMemory(device, &mi, nullptr, &memory));
        c->memory.push_back(memory);
        VK_CHECK("vkImages", 0x109, vkBindImageMemory(device, image, memory, 0));   // same line number as the allocation
        c->views.emplace_back();
        for (uint32_t layer = 0; !c->depth && layer < c->arraySize; layer++) {
            VkImageViewUsageCreateInfo vu{VK_STRUCTURE_TYPE_IMAGE_VIEW_USAGE_CREATE_INFO};
            vu.usage = VK_IMAGE_USAGE_SAMPLED_BIT;
            VkImageViewCreateInfo vi{VK_STRUCTURE_TYPE_IMAGE_VIEW_CREATE_INFO, &vu};
            vi.image = image;
            vi.viewType = VK_IMAGE_VIEW_TYPE_2D;
            vi.format = viewFormat;
            vi.subresourceRange = {VK_IMAGE_ASPECT_COLOR_BIT, 0, 1, layer, 1};
            VkImageView view;
            VK_CHECK("vkImages", 0x10e, vkCreateImageView(device, &vi, nullptr, &view));
            c->views.back().push_back(view);
        }
        VkImageMemoryBarrier b{VK_STRUCTURE_TYPE_IMAGE_MEMORY_BARRIER};
        b.oldLayout = VK_IMAGE_LAYOUT_UNDEFINED;
        b.newLayout = c->depth ? VK_IMAGE_LAYOUT_DEPTH_STENCIL_ATTACHMENT_OPTIMAL : VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL;
        b.srcQueueFamilyIndex = b.dstQueueFamilyIndex = VK_QUEUE_FAMILY_IGNORED;
        b.image = image;
        b.subresourceRange = {aspect, 0, c->mipCount, 0, c->arraySize};
        vkCmdPipelineBarrier(commands, VK_PIPELINE_STAGE_TOP_OF_PIPE_BIT, VK_PIPELINE_STAGE_ALL_COMMANDS_BIT, 0,
                             0, nullptr, 0, nullptr, 1, &b);
    }
    vkEndCommandBuffer(commands);
    VkFence fence;
    VkFenceCreateInfo fi{VK_STRUCTURE_TYPE_FENCE_CREATE_INFO};
    VK_CHECK("vkImages", 0x114, vkCreateFence(device, &fi, nullptr, &fence));
    VkSubmitInfo submit{VK_STRUCTURE_TYPE_SUBMIT_INFO};
    submit.commandBufferCount = 1;
    submit.pCommandBuffers = &commands;
    VK_CHECK("vkImages", 0x115, vkQueueSubmit(g_0017c6e0_session->vkQueue, 1, &submit, fence));
    vkWaitForFences(device, 1, &fence, VK_TRUE, 1000000000);         // result ignored, also a timeout
    vkDestroyFence(device, fence, nullptr);
    vkFreeCommandBuffers(device, g_0017c718_vk.commandPool, 1, &commands);
    return true;
}

// @0013f6f8
extern "C" XrResult xrCreateSwapchain(XrSession, const XrSwapchainCreateInfo* info, XrSwapchain* out) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    if (info->faceCount != 1) return XR_ERROR_FEATURE_UNSUPPORTED;   // no cube maps
    Swapchain* c = new Swapchain{};
    c->lastReleased = -1;
    c->vulkan = g_0017c6e0_session->vulkan;
    c->format = info->format;                                        // not compared with the list of formats
    c->width = info->width;
    c->height = info->height;
    c->arraySize = info->arraySize;
    c->mipCount = info->mipCount > 1 ? info->mipCount : 1;
    uint32_t count = info->createFlags & XR_SWAPCHAIN_CREATE_STATIC_IMAGE_BIT ? 1 : 3;
    if (!(c->vulkan ? vkImages(c, count, info->usageFlags) : glImages(c, count))) {
        delete c;
        LOGE("no pictures of format %lld", (long long)info->format);
        return XR_ERROR_SWAPCHAIN_FORMAT_UNSUPPORTED;
    }
    LOGI("swapchain %ux%u x%u format 0x%llx", c->width, c->height, c->arraySize, (long long)c->format);
    *out = (XrSwapchain)c;
    return XR_SUCCESS;
}

// @00140490  After xrDestroySession only the C++ object is freed.
extern "C" XrResult xrDestroySwapchain(XrSwapchain handle) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    Swapchain* c = (Swapchain*)handle;
    if (g_0017c6e0_session) {
        if (!c->vulkan) {
            EglScope scope(g_0017c598_gl.pbuffer);
            if (scope.ok) glDeleteTextures((GLsizei)c->textures.size(), c->textures.data());
        } else {
            VkDevice device = g_0017c6e0_session->vkDevice;
            VkFence fences[3];
            uint32_t n = 0;
            for (const VkFrame& f : g_0017c718_vk.frames) if (f.fence) fences[n++] = f.fence;
            if (n) vkWaitForFences(device, n, fences, VK_TRUE, 1000000000);
            for (auto& layers : c->views) for (VkImageView v : layers) vkDestroyImageView(device, v, nullptr);
            for (VkImage i : c->images) vkDestroyImage(device, i, nullptr);
            for (VkDeviceMemory m : c->memory) vkFreeMemory(device, m, nullptr);
        }
    }
    delete c;
    return XR_SUCCESS;
}

// @00140724  No lock, no test of count.
extern "C" XrResult xrEnumerateSwapchainImages(XrSwapchain handle, uint32_t capacity, uint32_t* count,
                                               XrSwapchainImageBaseHeader* images) {
    Swapchain* c = (Swapchain*)handle;
    uint32_t n = (uint32_t)(c->vulkan ? c->images.size() : c->textures.size());
    *count = n;
    if (capacity == 0) return XR_SUCCESS;
    if (capacity < n) return XR_ERROR_SIZE_INSUFFICIENT;
    for (uint32_t i = 0; i < n; i++) {
        if (c->vulkan) ((XrSwapchainImageVulkanKHR*)images)[i].image = c->images[i];
        else ((XrSwapchainImageOpenGLESKHR*)images)[i].image = c->textures[i];
    }
    return XR_SUCCESS;
}

// @001407c4
extern "C" XrResult xrAcquireSwapchainImage(XrSwapchain handle, const XrSwapchainImageAcquireInfo*, uint32_t* index) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    Swapchain* c = (Swapchain*)handle;
    uint32_t n = (uint32_t)(c->vulkan ? c->images.size() : c->textures.size());
    if (c->acquired.size() >= n) return XR_ERROR_CALL_ORDER_INVALID;
    *index = c->next;
    c->acquired.push_back(c->next);
    c->next = (c->next + 1) % n;
    return XR_SUCCESS;
}

// @001408f0  Does nothing: an image is always called ready.
extern "C" XrResult xrWaitSwapchainImage(XrSwapchain, const XrSwapchainImageWaitInfo*) { return XR_SUCCESS; }

// @001408f8
extern "C" XrResult xrReleaseSwapchainImage(XrSwapchain handle, const XrSwapchainImageReleaseInfo*) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    Swapchain* c = (Swapchain*)handle;
    if (c->acquired.empty()) return XR_ERROR_CALL_ORDER_INVALID;
    c->lastReleased = (int32_t)c->acquired.front();
    c->acquired.pop_front();
    return XR_SUCCESS;
}
