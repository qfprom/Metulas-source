// xrEndFrame, stage f: 0013c0cc..0013c5c8. Changed rows of the six menu panels go to their swapchains.
#include "001396a4_frame.h"

// glTexSubImage2D counts rows from below, the pixels here from the top. Used by stage i as well.
void m1396a4_uploadGles(GLuint texture, int y, int w, int h, const uint8_t* rows, std::vector<uint8_t>& flipped) {
    GLint bound = 0, align = 4, rowLength = 0, skipRows = 0, skipPixels = 0;
    glGetIntegerv(GL_TEXTURE_BINDING_2D, &bound);
    glGetIntegerv(GL_UNPACK_ALIGNMENT, &align);
    glGetIntegerv(GL_UNPACK_ROW_LENGTH, &rowLength);
    glGetIntegerv(GL_UNPACK_SKIP_ROWS, &skipRows);
    glGetIntegerv(GL_UNPACK_SKIP_PIXELS, &skipPixels);
    glBindTexture(GL_TEXTURE_2D, texture);
    glPixelStorei(GL_UNPACK_ALIGNMENT, 4);
    glPixelStorei(GL_UNPACK_ROW_LENGTH, 0);
    glPixelStorei(GL_UNPACK_SKIP_ROWS, 0);
    glPixelStorei(GL_UNPACK_SKIP_PIXELS, 0);
    // A bound GL_PIXEL_UNPACK_BUFFER of the game is not looked at; the pointer would then be taken as an offset.
    const size_t pitch = (size_t)w * 4;
    if (flipped.size() < pitch * h) flipped.resize(pitch * h);
    for (int i = 0; i < h; i++) memcpy(&flipped[pitch * (h - 1 - i)], rows + pitch * i, pitch);
    glTexSubImage2D(GL_TEXTURE_2D, 0, 0, y, w, h, GL_RGBA, GL_UNSIGNED_BYTE, flipped.data());
    glPixelStorei(GL_UNPACK_ALIGNMENT, align);
    glPixelStorei(GL_UNPACK_ROW_LENGTH, rowLength);
    glPixelStorei(GL_UNPACK_SKIP_ROWS, skipRows);
    glPixelStorei(GL_UNPACK_SKIP_PIXELS, skipPixels);
    glBindTexture(GL_TEXTURE_2D, bound);
}

static void uploadVulkan(VkImage image, bool wasFilled, int top, int w, int rows) {
    if (!fn_0015880c_initVulkanUpload()) return;
    const size_t size = (size_t)w * rows * 4;
    if (size > g_0019a3d8.stagingSize) return;                                     // does not fit: the rows are lost
    memcpy(g_0019a3d8.mapped, g_001a44e8.data(), size);
    const VkCommandBuffer cmd = g_0019a3d8.cmd;
    gameVk().ResetCommandBuffer(cmd, 0);
    const VkCommandBufferBeginInfo bi{VK_STRUCTURE_TYPE_COMMAND_BUFFER_BEGIN_INFO, nullptr, VK_COMMAND_BUFFER_USAGE_ONE_TIME_SUBMIT_BIT};
    gameVk().BeginCommandBuffer(cmd, &bi);
    VkImageMemoryBarrier b{VK_STRUCTURE_TYPE_IMAGE_MEMORY_BARRIER, nullptr,
        (VkAccessFlags)(wasFilled ? VK_ACCESS_SHADER_READ_BIT : 0), VK_ACCESS_TRANSFER_WRITE_BIT,
        wasFilled ? VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL : VK_IMAGE_LAYOUT_UNDEFINED, VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL,
        VK_QUEUE_FAMILY_IGNORED, VK_QUEUE_FAMILY_IGNORED, image, {VK_IMAGE_ASPECT_COLOR_BIT, 0, 1, 0, 1}};
    gameVk().CmdPipelineBarrier(cmd, wasFilled ? VK_PIPELINE_STAGE_FRAGMENT_SHADER_BIT : VK_PIPELINE_STAGE_TOP_OF_PIPE_BIT,
               VK_PIPELINE_STAGE_TRANSFER_BIT, 0, 0, nullptr, 0, nullptr, 1, &b);
    const VkBufferImageCopy copy{0, (uint32_t)w, (uint32_t)rows, {VK_IMAGE_ASPECT_COLOR_BIT, 0, 0, 1}, {0, top, 0}, {(uint32_t)w, (uint32_t)rows, 1}};
    gameVk().CmdCopyBufferToImage(cmd, g_0019a3d8.staging, image, VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, 1, &copy);
    b.srcAccessMask = VK_ACCESS_TRANSFER_WRITE_BIT;
    b.dstAccessMask = VK_ACCESS_SHADER_READ_BIT;
    b.oldLayout = VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL;
    b.newLayout = VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL;            // odd: the runtime expects COLOR_ATTACHMENT_OPTIMAL
    gameVk().CmdPipelineBarrier(cmd, VK_PIPELINE_STAGE_TRANSFER_BIT, VK_PIPELINE_STAGE_FRAGMENT_SHADER_BIT, 0, 0, nullptr, 0, nullptr, 1, &b);
    gameVk().EndCommandBuffer(cmd);
    gameVk().ResetFences(g_0019a3d8.device, 1, &g_0019a3d8.fence);
    VkSubmitInfo si{VK_STRUCTURE_TYPE_SUBMIT_INFO};
    si.commandBufferCount = 1;
    si.pCommandBuffers = &g_0019a3d8.cmd;
    if (gameVk().QueueSubmit(g_0019a3d8.queue, 1, &si, g_0019a3d8.fence) == VK_SUCCESS)      // the queue of the game, no lock
        gameVk().WaitForFences(g_0019a3d8.device, 1, &g_0019a3d8.fence, VK_TRUE, 500000000);
}

void m1396a4_uploadPanels() {
    for (int n = 1; n < 7; n++) {
        Panel& p = g_0019aae8[n];
        if (!p.swapchain) continue;
        const auto acquire = REAL_XR(xrAcquireSwapchainImage);
        const auto wait    = REAL_XR(xrWaitSwapchainImage);
        const auto release = REAL_XR(xrReleaseSwapchainImage);
        if (!acquire || !wait || !release) continue;
        {
            std::lock_guard<std::mutex> lock(p.lock);
            if (!p.dirty || p.pixels.empty()) continue;
        }
        uint32_t index = 0;
        const XrSwapchainImageAcquireInfo ai{XR_TYPE_SWAPCHAIN_IMAGE_ACQUIRE_INFO};
        const XrSwapchainImageWaitInfo wi{XR_TYPE_SWAPCHAIN_IMAGE_WAIT_INFO, nullptr, kImageTimeout};
        if (acquire(p.swapchain, &ai, &index) < 0) continue;
        if (wait(p.swapchain, &wi) >= 0) {
            p.lock.lock();
            if (p.pixels.empty()) {
                p.lock.unlock();
            } else {
                const uint32_t slot = index > 7 ? 0 : index;
                const bool wasFilled = p.imageFilled[slot];
                const int last = p.texH - 1;
                int top = 0, bottom = last;                            // a new image gets everything
                if (wasFilled) {
                    if (p.dirtyBottom[slot] < p.dirtyTop[slot]) {
                        bottom = -1;
                    } else {
                        top = std::max(std::min(p.dirtyTop[slot], last), 0);
                        bottom = std::max(std::min(p.dirtyBottom[slot], last), top);
                    }
                }
                p.dirtyTop[slot] = 0;
                p.dirtyBottom[slot] = -1;
                p.imageFilled[slot] = true;
                // Still dirty while another image of the swapchain lacks rows
                const size_t images = std::min<size_t>(g_0019a3c8 != 1 ? p.vkImages.size() : p.glImages.size(), 8);
                p.dirty = false;
                for (size_t i = 0; i < images; i++) if (p.dirtyTop[i] <= p.dirtyBottom[i]) { p.dirty = true; break; }

                if (top > bottom) {
                    p.lock.unlock();
                } else {
                    const int rows = bottom - top + 1, w = p.texW;
                    const size_t size = (size_t)w * 4 * rows;
                    if (g_001a44e8.size() < size) g_001a44e8.resize(size);
                    memcpy(g_001a44e8.data(), p.pixels.data() + (size_t)w * 4 * top, size);
                    p.lock.unlock();
                    if (size) {
                        if (g_0019a3c8 == 2) {
                            if (index < p.vkImages.size()) uploadVulkan(p.vkImages[index], wasFilled, top, w, rows);
                        } else if (g_0019a3c8 == 1 && index < p.glImages.size()) {
                            m1396a4_uploadGles(p.glImages[index], p.texH - 1 - bottom, w, rows, g_001a44e8.data(), g_001a4500);
                        }
                    }
                }
            }
        }
        const XrSwapchainImageReleaseInfo ri{XR_TYPE_SWAPCHAIN_IMAGE_RELEASE_INFO};
        release(p.swapchain, &ri);                                     // also after a failed wait
    }
}
