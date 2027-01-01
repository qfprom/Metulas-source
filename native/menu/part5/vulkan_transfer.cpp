// Copies pictures to and from Vulkan images with one command buffer and one staging buffer.
#include <dlfcn.h>

#include <cstring>

#include "globals.h"
#include "vulkan_shared.h"

// 0015880c
// Creates the staging buffer, command buffer and fence of g_0019a3d8 once. A failure half way is not cleaned up; the next call starts over
// and creates the earlier objects again.
bool fn_0015880c_initVulkanUpload() {
    if (g_0019a3d0) return true;
    if (!g_0019a3d8.device || !g_0019a3d8.instance || !g_0019a3d8.physicalDevice) return false;
    void* lib = dlopen("libvulkan.so", RTLD_NOW);
    if (!lib) return false;
    auto instanceProc = reinterpret_cast<PFN_vkGetInstanceProcAddr>(dlsym(lib, "vkGetInstanceProcAddr"));
    auto deviceProc = reinterpret_cast<PFN_vkGetDeviceProcAddr>(dlsym(lib, "vkGetDeviceProcAddr"));
    if (!instanceProc || !deviceProc) return false;
    vk().GetPhysicalDeviceMemoryProperties = reinterpret_cast<PFN_vkGetPhysicalDeviceMemoryProperties>(instanceProc(g_0019a3d8.instance, "vkGetPhysicalDeviceMemoryProperties"));
#define LOAD(global, name) global = reinterpret_cast<PFN_##name>(deviceProc(g_0019a3d8.device, #name))
    LOAD(vk().GetDeviceQueue, vkGetDeviceQueue);
    LOAD(vk().CreateCommandPool, vkCreateCommandPool);
    LOAD(vk().AllocateCommandBuffers, vkAllocateCommandBuffers);
    LOAD(vk().CreateFence, vkCreateFence);
    LOAD(vk().ResetFences, vkResetFences);
    LOAD(vk().WaitForFences, vkWaitForFences);
    LOAD(vk().CreateBuffer, vkCreateBuffer);
    LOAD(vk().GetBufferMemoryRequirements, vkGetBufferMemoryRequirements);
    LOAD(vk().AllocateMemory, vkAllocateMemory);
    LOAD(vk().BindBufferMemory, vkBindBufferMemory);
    LOAD(vk().MapMemory, vkMapMemory);
    LOAD(vk().BeginCommandBuffer, vkBeginCommandBuffer);
    LOAD(vk().EndCommandBuffer, vkEndCommandBuffer);
    LOAD(vk().ResetCommandBuffer, vkResetCommandBuffer);
    LOAD(vk().CmdPipelineBarrier, vkCmdPipelineBarrier);
    LOAD(vk().CmdCopyBufferToImage, vkCmdCopyBufferToImage);
    LOAD(vk().QueueSubmit, vkQueueSubmit);
#undef LOAD
    if (!vk().QueueSubmit || !vk().GetDeviceQueue || !vk().CreateCommandPool || !vk().CmdCopyBufferToImage) return false;  // only these are checked

    vk().GetDeviceQueue(g_0019a3d8.device, g_0019a3d8.queueFamily, g_0019a3d8.queueIndex, &g_0019a3d8.queue);
    VkCommandPoolCreateInfo pool{VK_STRUCTURE_TYPE_COMMAND_POOL_CREATE_INFO};
    pool.flags = VK_COMMAND_POOL_CREATE_RESET_COMMAND_BUFFER_BIT;
    pool.queueFamilyIndex = g_0019a3d8.queueFamily;
    if (vk().CreateCommandPool(g_0019a3d8.device, &pool, nullptr, &g_0019a3d8.commandPool)) return false;
    VkCommandBufferAllocateInfo command{VK_STRUCTURE_TYPE_COMMAND_BUFFER_ALLOCATE_INFO};
    command.commandPool = g_0019a3d8.commandPool;
    command.level = VK_COMMAND_BUFFER_LEVEL_PRIMARY;
    command.commandBufferCount = 1;
    if (vk().AllocateCommandBuffers(g_0019a3d8.device, &command, &g_0019a3d8.cmd)) return false;
    VkFenceCreateInfo fence{VK_STRUCTURE_TYPE_FENCE_CREATE_INFO};
    if (vk().CreateFence(g_0019a3d8.device, &fence, nullptr, &g_0019a3d8.fence)) return false;

    VkBufferCreateInfo buffer{VK_STRUCTURE_TYPE_BUFFER_CREATE_INFO};
    buffer.size = 0x960000;
    // Mistake of the original, kept: fn_0015734c also copies INTO this buffer, which needs
    // VK_BUFFER_USAGE_TRANSFER_DST_BIT as well.
    buffer.usage = VK_BUFFER_USAGE_TRANSFER_SRC_BIT;
    buffer.sharingMode = VK_SHARING_MODE_EXCLUSIVE;
    if (vk().CreateBuffer(g_0019a3d8.device, &buffer, nullptr, &g_0019a3d8.staging)) return false;
    VkMemoryRequirements needs{};
    vk().GetBufferMemoryRequirements(g_0019a3d8.device, g_0019a3d8.staging, &needs);
    VkPhysicalDeviceMemoryProperties memory{};
    vk().GetPhysicalDeviceMemoryProperties(g_0019a3d8.physicalDevice, &memory);
    for (uint32_t i = 0; i != memory.memoryTypeCount; ++i) {
        const VkMemoryPropertyFlags wanted = VK_MEMORY_PROPERTY_HOST_VISIBLE_BIT | VK_MEMORY_PROPERTY_HOST_COHERENT_BIT;
        if (!(needs.memoryTypeBits >> i & 1) || (memory.memoryTypes[i].propertyFlags & wanted) != wanted) continue;
        VkMemoryAllocateInfo allocate{VK_STRUCTURE_TYPE_MEMORY_ALLOCATE_INFO};
        allocate.allocationSize = needs.size;
        allocate.memoryTypeIndex = i;
        if (vk().AllocateMemory(g_0019a3d8.device, &allocate, nullptr, &g_0019a3d8.stagingMemory)) return false;
        if (vk().BindBufferMemory(g_0019a3d8.device, g_0019a3d8.staging, g_0019a3d8.stagingMemory, 0)) return false;
        if (vk().MapMemory(g_0019a3d8.device, g_0019a3d8.stagingMemory, 0, 0x960000, 0, &g_0019a3d8.mapped)) return false;
        g_0019a3d8.stagingSize = 0x960000;
        g_0019a3d0 = true;
        return true;
    }
    return false;
}

// Inlined in both functions below.
static void beginCommands() {
    vk().ResetCommandBuffer(g_0019a3d8.cmd, 0);
    VkCommandBufferBeginInfo begin{VK_STRUCTURE_TYPE_COMMAND_BUFFER_BEGIN_INFO};
    begin.flags = VK_COMMAND_BUFFER_USAGE_ONE_TIME_SUBMIT_BIT;
    vk().BeginCommandBuffer(g_0019a3d8.cmd, &begin);
}

// Ends, submits to the game's queue and waits at most 0.5 s.
static bool submitAndWait() {
    vk().EndCommandBuffer(g_0019a3d8.cmd);
    vk().ResetFences(g_0019a3d8.device, 1, &g_0019a3d8.fence);
    VkSubmitInfo submit{VK_STRUCTURE_TYPE_SUBMIT_INFO};
    submit.commandBufferCount = 1;
    submit.pCommandBuffers = &g_0019a3d8.cmd;
    if (vk().QueueSubmit(g_0019a3d8.queue, 1, &submit, g_0019a3d8.fence)) return false;
    return vk().WaitForFences(g_0019a3d8.device, 1, &g_0019a3d8.fence, VK_TRUE, 500000000) == VK_SUCCESS;
}

// 0015d48c
// Puts an RGBA picture into a Vulkan image that fragment shaders read afterwards. flip: last row first.
void fn_0015d48c_uploadVkImage(VkImage image, uint32_t width, uint32_t height, const void* pixels, bool flip) {
    const bool ready = fn_0015880c_initVulkanUpload();
    if (!pixels || !image || !ready) return;
    const size_t row = static_cast<size_t>(width) * 4;
    if (row * height > g_0019a3d8.stagingSize) return;
    if (!flip) {
        memcpy(g_0019a3d8.mapped, pixels, row * height);
    } else {
        auto* out = static_cast<uint8_t*>(g_0019a3d8.mapped);
        for (int y = static_cast<int>(height) - 1; y >= 0; --y, out += row)
            memcpy(out, static_cast<const uint8_t*>(pixels) + row * y, row);
    }
    beginCommands();
    VkImageMemoryBarrier in = imageBarrier(image, 0, VK_ACCESS_TRANSFER_WRITE_BIT, VK_IMAGE_LAYOUT_UNDEFINED,
                                           VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, 0);
    vk().CmdPipelineBarrier(g_0019a3d8.cmd, VK_PIPELINE_STAGE_TOP_OF_PIPE_BIT, VK_PIPELINE_STAGE_TRANSFER_BIT, 0, 0, nullptr, 0, nullptr, 1, &in);
    VkBufferImageCopy copy{};
    copy.bufferRowLength = width;
    copy.bufferImageHeight = height;
    copy.imageSubresource = {VK_IMAGE_ASPECT_COLOR_BIT, 0, 0, 1};
    copy.imageExtent = {width, height, 1};
    vk().CmdCopyBufferToImage(g_0019a3d8.cmd, g_0019a3d8.staging, image, VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, 1, &copy);
    VkImageMemoryBarrier out = imageBarrier(image, VK_ACCESS_TRANSFER_WRITE_BIT, VK_ACCESS_SHADER_READ_BIT,
                                            VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL, 0);
    vk().CmdPipelineBarrier(g_0019a3d8.cmd, VK_PIPELINE_STAGE_TRANSFER_BIT, VK_PIPELINE_STAGE_FRAGMENT_SHADER_BIT, 0, 0, nullptr, 0, nullptr, 1, &out);
    submitAndWait();  // the result is not looked at
}

// 0015734c
// Scales the rectangle x0,y0..x1,y1 of one layer of a game picture to width x height, reads it back
// and writes it to g_001a4998.frame (g_001a4b90) as: tag, u16 width, u16 height, RGBA rows with the last row first.
// `swapchainFormat` is the format of the swapchain: an sRGB copy is used only for VK_FORMAT_R8G8B8A8_SRGB.
// Blocks the calling (render) thread until the GPU is done, at most 0.5 s.
// Ghidra shows ten arguments; height and tag come from the stack ([x29+0x60], [x29+0x68]).
bool fn_0015734c_readVkImage(VkImage image, int swapchainFormat, uint32_t layer, int x0, int y0, int x1, int y1,
                             uint32_t width, uint32_t height, uint8_t tag) {
    const size_t row = static_cast<size_t>(width) * 4;
    if (row * height > g_0019a3d8.stagingSize) return false;  // also false before the first successful init
    if (!fn_0015880c_initVulkanUpload()) return false;
    if (!g_0019a3d8.device) return false;
    if (!g_001a4ba8.loaded) {
        void* lib = dlopen("libvulkan.so", RTLD_NOW);
        if (!lib) return false;
        auto deviceProc = reinterpret_cast<PFN_vkGetDeviceProcAddr>(dlsym(lib, "vkGetDeviceProcAddr"));
        if (!deviceProc) return false;
#define LOAD(global, name) global = reinterpret_cast<PFN_##name>(deviceProc(g_0019a3d8.device, #name))
        LOAD(g_001a4ba8.CreateImage, vkCreateImage);
        LOAD(g_001a4ba8.DestroyImage, vkDestroyImage);
        LOAD(g_001a4ba8.GetImageMemoryRequirements, vkGetImageMemoryRequirements);
        LOAD(g_001a4ba8.BindImageMemory, vkBindImageMemory);
        LOAD(g_001a4ba8.FreeMemory, vkFreeMemory);
        LOAD(g_001a4ba8.CmdBlitImage, vkCmdBlitImage);
        LOAD(g_001a4ba8.CmdCopyImageToBuffer, vkCmdCopyImageToBuffer);
#undef LOAD
        if (!g_001a4ba8.CmdCopyImageToBuffer || !g_001a4ba8.CreateImage || !g_001a4ba8.CmdBlitImage) return false;
        g_001a4ba8.loaded = true;
    }
    const VkFormat format = swapchainFormat == VK_FORMAT_R8G8B8A8_SRGB ? VK_FORMAT_R8G8B8A8_SRGB : VK_FORMAT_R8G8B8A8_UNORM;
    if (!g_001a4ba8.image || g_001a4ba8.w != width || g_001a4ba8.h != height || g_001a4ba8.format != format) {
        if (g_001a4ba8.image && g_001a4ba8.DestroyImage) {
            g_001a4ba8.DestroyImage(g_0019a3d8.device, g_001a4ba8.image, nullptr);
            g_001a4ba8.image = VK_NULL_HANDLE;
        }
        if (g_001a4ba8.memory && g_001a4ba8.FreeMemory) {
            g_001a4ba8.FreeMemory(g_0019a3d8.device, g_001a4ba8.memory, nullptr);
            g_001a4ba8.memory = VK_NULL_HANDLE;
        }
        VkImageCreateInfo create{VK_STRUCTURE_TYPE_IMAGE_CREATE_INFO};
        create.imageType = VK_IMAGE_TYPE_2D;
        create.format = format;
        create.extent = {width, height, 1};
        create.mipLevels = 1;
        create.arrayLayers = 1;
        create.samples = VK_SAMPLE_COUNT_1_BIT;
        create.usage = VK_IMAGE_USAGE_TRANSFER_SRC_BIT | VK_IMAGE_USAGE_TRANSFER_DST_BIT;
        if (g_001a4ba8.CreateImage(g_0019a3d8.device, &create, nullptr, &g_001a4ba8.image)) return false;
        VkMemoryRequirements needs{};
        g_001a4ba8.GetImageMemoryRequirements(g_0019a3d8.device, g_001a4ba8.image, &needs);
        VkPhysicalDeviceMemoryProperties memory{};
        vk().GetPhysicalDeviceMemoryProperties(g_0019a3d8.physicalDevice, &memory);
        const uint32_t count = memory.memoryTypeCount;
        if (count == 0) return false;
        uint32_t type = 0;  // first choice: device local; otherwise the first allowed type
        while (type != count && !((needs.memoryTypeBits >> type & 1) &&
                                  (memory.memoryTypes[type].propertyFlags & VK_MEMORY_PROPERTY_DEVICE_LOCAL_BIT))) ++type;
        if (type == count) {
            type = 0;
            while (!(needs.memoryTypeBits >> type & 1))
                if (++type == count) return false;
        }
        VkMemoryAllocateInfo allocate{VK_STRUCTURE_TYPE_MEMORY_ALLOCATE_INFO};
        allocate.allocationSize = needs.size;
        allocate.memoryTypeIndex = type;
        if (vk().AllocateMemory(g_0019a3d8.device, &allocate, nullptr, &g_001a4ba8.memory)) return false;
        if (g_001a4ba8.BindImageMemory(g_0019a3d8.device, g_001a4ba8.image, g_001a4ba8.memory, 0)) return false;
        g_001a4ba8.w = width;
        g_001a4ba8.h = height;
        g_001a4ba8.format = format;
    }

    beginCommands();
    VkImageMemoryBarrier before[2] = {
        imageBarrier(image, VK_ACCESS_COLOR_ATTACHMENT_WRITE_BIT, VK_ACCESS_TRANSFER_READ_BIT,
                     VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL, VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL, layer),
        imageBarrier(g_001a4ba8.image, 0, VK_ACCESS_TRANSFER_WRITE_BIT, VK_IMAGE_LAYOUT_UNDEFINED,
                     VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, 0)};
    vk().CmdPipelineBarrier(g_0019a3d8.cmd, VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT, VK_PIPELINE_STAGE_TRANSFER_BIT, 0, 0, nullptr, 0,
               nullptr, 2, before);
    VkImageBlit blit{};
    blit.srcSubresource = {VK_IMAGE_ASPECT_COLOR_BIT, 0, layer, 1};
    blit.srcOffsets[0] = {x0, y0, 0};
    blit.srcOffsets[1] = {x1, y1, 1};
    blit.dstSubresource = {VK_IMAGE_ASPECT_COLOR_BIT, 0, 0, 1};
    blit.dstOffsets[1] = {static_cast<int32_t>(width), static_cast<int32_t>(height), 1};
    g_001a4ba8.CmdBlitImage(g_0019a3d8.cmd, image, VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL, g_001a4ba8.image, VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, 1,
               &blit, VK_FILTER_LINEAR);
    VkImageMemoryBarrier after[2] = {
        imageBarrier(image, VK_ACCESS_TRANSFER_READ_BIT, VK_ACCESS_COLOR_ATTACHMENT_WRITE_BIT,
                     VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL, VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL, layer),
        imageBarrier(g_001a4ba8.image, VK_ACCESS_TRANSFER_WRITE_BIT, VK_ACCESS_TRANSFER_READ_BIT,
                     VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL, 0)};
    vk().CmdPipelineBarrier(g_0019a3d8.cmd, VK_PIPELINE_STAGE_TRANSFER_BIT,
               VK_PIPELINE_STAGE_TRANSFER_BIT | VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT, 0, 0, nullptr, 0, nullptr, 2, after);
    VkBufferImageCopy copy{};
    copy.bufferRowLength = width;
    copy.bufferImageHeight = height;
    copy.imageSubresource = {VK_IMAGE_ASPECT_COLOR_BIT, 0, 0, 1};
    copy.imageExtent = {width, height, 1};
    g_001a4ba8.CmdCopyImageToBuffer(g_0019a3d8.cmd, g_001a4ba8.image, VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL, g_0019a3d8.staging, 1, &copy);
    if (!submitAndWait()) return false;

    if (g_001a4998.frame.size() < row * height + 5) g_001a4998.frame.resize(row * height + 5);  // never made smaller
    uint8_t* out = g_001a4998.frame.data();
    const uint16_t size[2] = {static_cast<uint16_t>(width), static_cast<uint16_t>(height)};
    out[0] = tag;
    memcpy(out + 1, size, 4);
    for (uint32_t y = 0; y < height; ++y) memcpy(out + 5 + row * (height - 1 - y), static_cast<uint8_t*>(g_0019a3d8.mapped) + row * y, row);
    return true;
}
