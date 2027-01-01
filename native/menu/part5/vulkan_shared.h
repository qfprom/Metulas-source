// Helper for the Vulkan files of part 5. The objects are g_0019a3d8 (GameVulkan), g_001a4ba8 (CaptureVk) and
// g_001a4c08 (FovWarp) of part1/types.h.
#pragma once
#include "globals.h"

inline VkImageMemoryBarrier imageBarrier(VkImage image, VkAccessFlags from, VkAccessFlags to, VkImageLayout before,
                                         VkImageLayout after, uint32_t layer) {
    VkImageMemoryBarrier b{VK_STRUCTURE_TYPE_IMAGE_MEMORY_BARRIER};
    b.srcAccessMask = from;
    b.dstAccessMask = to;
    b.oldLayout = before;
    b.newLayout = after;
    b.srcQueueFamilyIndex = VK_QUEUE_FAMILY_IGNORED;
    b.dstQueueFamilyIndex = VK_QUEUE_FAMILY_IGNORED;
    b.image = image;
    b.subresourceRange = {VK_IMAGE_ASPECT_COLOR_BIT, 0, 1, layer, 1};
    return b;
}
