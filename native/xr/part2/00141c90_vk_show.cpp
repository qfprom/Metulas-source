// xrEndFrame, stage 00141c90..00142bc8: draw the layers and present, with Vulkan.
// "vkShow" is the name of the original function (from its log line).
#include "types.h"

void fn_00141c90_vkShow(const std::vector<EyeLayer>& layers, bool stereo) {
    VkDevice device = g_0017c6e0_session->vkDevice;
    if (g_0017c718_vk.swapchain && g_0017c718_vk.stale) fn_0014a9b8_destroyVkSwapchain();
    if (!g_0017c718_vk.swapchain) {
        if (g_0017c718_vk.windowGeneration == g_0017c908_windowGeneration.load()) return;     // already failed for this window
        if (!fn_00142260_vkChain()) {
            g_0017c718_vk.windowGeneration = g_0017c908_windowGeneration.load();              // 001439b0
            return;
        }
    }

    // 00141cb8
    VkFrame& frame = g_0017c718_vk.frames[g_0017c718_vk.frameIndex];
    if (vkWaitForFences(device, 1, &frame.fence, VK_TRUE, 500000000) != VK_SUCCESS) return;    // 0.5 s
    uint32_t picture;
    VkResult result = vkAcquireNextImageKHR(device, g_0017c718_vk.swapchain, 200000000, frame.semaphore, VK_NULL_HANDLE, &picture);   // 0.2 s
    if (result < 0) { g_0017c718_vk.stale = true; return; }
    if (result != VK_SUBOPTIMAL_KHR && result != VK_SUCCESS) return;                          // timeout, not ready
    g_0017c718_vk.frameIndex = (g_0017c718_vk.frameIndex + 1) % 3;
    vkResetFences(device, 1, &frame.fence);
    vkResetDescriptorPool(device, frame.pool, 0);
    vkResetCommandBuffer(frame.commands, 0);
    VkCommandBufferBeginInfo begin{VK_STRUCTURE_TYPE_COMMAND_BUFFER_BEGIN_INFO};
    begin.flags = VK_COMMAND_BUFFER_USAGE_ONE_TIME_SUBMIT_BIT;
    vkBeginCommandBuffer(frame.commands, &begin);

    // 00141dc8: each picture of the game once, to shader reading and back
    std::set<VkImage> seen;
    std::vector<VkImageMemoryBarrier> before, after;
    for (const EyeLayer& l : layers) {
        VkImage image = l.swapchain->images[l.swapchain->lastReleased];
        if (!seen.insert(image).second) continue;
        VkImageSubresourceRange all{VK_IMAGE_ASPECT_COLOR_BIT, 0, l.swapchain->mipCount, 0, l.swapchain->arraySize};
        before.push_back({VK_STRUCTURE_TYPE_IMAGE_MEMORY_BARRIER, nullptr,
                          VK_ACCESS_COLOR_ATTACHMENT_WRITE_BIT, VK_ACCESS_SHADER_READ_BIT,
                          VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL, VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL,
                          VK_QUEUE_FAMILY_IGNORED, VK_QUEUE_FAMILY_IGNORED, image, all});
        after.push_back({VK_STRUCTURE_TYPE_IMAGE_MEMORY_BARRIER, nullptr,
                         0, VK_ACCESS_COLOR_ATTACHMENT_WRITE_BIT,
                         VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL, VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL,
                         VK_QUEUE_FAMILY_IGNORED, VK_QUEUE_FAMILY_IGNORED, image, all});
    }
    if (!before.empty())
        vkCmdPipelineBarrier(frame.commands, VK_PIPELINE_STAGE_ALL_COMMANDS_BIT, VK_PIPELINE_STAGE_FRAGMENT_SHADER_BIT,
                             0, 0, nullptr, 0, nullptr, (uint32_t)before.size(), before.data());

    // 00142728
    VkClearValue clear{{{0.0f, 0.0f, 0.0f, 1.0f}}};
    VkRenderPassBeginInfo pass{VK_STRUCTURE_TYPE_RENDER_PASS_BEGIN_INFO};
    pass.renderPass = g_0017c718_vk.renderPass;
    pass.framebuffer = g_0017c718_vk.framebuffers[picture];
    pass.renderArea = {{0, 0}, g_0017c718_vk.extent};
    pass.clearValueCount = 1;
    pass.pClearValues = &clear;
    vkCmdBeginRenderPass(frame.commands, &pass, VK_SUBPASS_CONTENTS_INLINE);
    vkCmdBindPipeline(frame.commands, VK_PIPELINE_BIND_POINT_GRAPHICS, g_0017c718_vk.pipeline);

    // 001427f4: at most 48 entries, both eyes together. Later ones are dropped.
    for (size_t i = 0; i < layers.size() && i < 48; i++) {
        const EyeLayer& l = layers[i];
        uint32_t width = g_0017c718_vk.extent.width >> (stereo ? 1 : 0), height = g_0017c718_vk.extent.height, left = (uint32_t)l.eye * width;
        VkViewport viewport{(float)left, 0.0f, (float)width, (float)height, 0.0f, 1.0f};
        VkRect2D scissor{{(int32_t)left, 0}, {width, height}};
        vkCmdSetViewport(frame.commands, 0, 1, &viewport);
        vkCmdSetScissor(frame.commands, 0, 1, &scissor);

        VkDescriptorSetAllocateInfo allocate{VK_STRUCTURE_TYPE_DESCRIPTOR_SET_ALLOCATE_INFO};
        allocate.descriptorPool = frame.pool;
        allocate.descriptorSetCount = 1;
        allocate.pSetLayouts = &g_0017c718_vk.setLayout;
        VkDescriptorSet set;
        if (vkAllocateDescriptorSets(device, &allocate, &set) != VK_SUCCESS) break;
        memcpy((uint8_t*)frame.mapped + i * 0x100, &l.u, sizeof(LayerUniforms));
        VkDescriptorBufferInfo buffer{frame.buffer, i * 0x100, sizeof(LayerUniforms)};
        VkDescriptorImageInfo image{g_0017c718_vk.sampler, l.swapchain->views[l.swapchain->lastReleased][l.arrayIndex],
                                    VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL};
        VkWriteDescriptorSet writes[2]{};
        writes[0].sType = VK_STRUCTURE_TYPE_WRITE_DESCRIPTOR_SET;
        writes[0].dstSet = set;
        writes[0].dstBinding = 0;
        writes[0].descriptorCount = 1;
        writes[0].descriptorType = VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER;
        writes[0].pBufferInfo = &buffer;
        writes[1].sType = VK_STRUCTURE_TYPE_WRITE_DESCRIPTOR_SET;
        writes[1].dstSet = set;
        writes[1].dstBinding = 1;
        writes[1].descriptorCount = 1;
        writes[1].descriptorType = VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER;
        writes[1].pImageInfo = &image;
        vkUpdateDescriptorSets(device, 2, writes, 0, nullptr);
        vkCmdBindDescriptorSets(frame.commands, VK_PIPELINE_BIND_POINT_GRAPHICS, g_0017c718_vk.pipelineLayout, 0, 1, &set, 0, nullptr);
        vkCmdDraw(frame.commands, 3, 1, 0, 0);
    }

    // 00142a14
    vkCmdEndRenderPass(frame.commands);
    if (!after.empty())
        vkCmdPipelineBarrier(frame.commands, VK_PIPELINE_STAGE_FRAGMENT_SHADER_BIT, VK_PIPELINE_STAGE_ALL_COMMANDS_BIT,
                             0, 0, nullptr, 0, nullptr, (uint32_t)after.size(), after.data());
    vkEndCommandBuffer(frame.commands);
    VkPipelineStageFlags stage = VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT;
    VkSubmitInfo submit{VK_STRUCTURE_TYPE_SUBMIT_INFO};
    submit.waitSemaphoreCount = 1;
    submit.pWaitSemaphores = &frame.semaphore;
    submit.pWaitDstStageMask = &stage;
    submit.commandBufferCount = 1;
    submit.pCommandBuffers = &frame.commands;
    submit.signalSemaphoreCount = 1;
    submit.pSignalSemaphores = &g_0017c718_vk.rendered[picture];
    // After a failed submit the fence stays unsignalled: this slot then costs 0.5 s and no picture each time.
    result = vkQueueSubmit(g_0017c6e0_session->vkQueue, 1, &submit, frame.fence);
    if (result < 0) {
        LOGE("%s:%d Vulkan %d", "vkShow", 330, result);
        return;
    }

    // 00142b14
    VkPresentInfoKHR present{VK_STRUCTURE_TYPE_PRESENT_INFO_KHR};
    present.waitSemaphoreCount = 1;
    present.pWaitSemaphores = &g_0017c718_vk.rendered[picture];
    present.swapchainCount = 1;
    present.pSwapchains = &g_0017c718_vk.swapchain;
    present.pImageIndices = &picture;
    if (vkQueuePresentKHR(g_0017c6e0_session->vkQueue, &present) < 0) g_0017c718_vk.stale = true;
}
