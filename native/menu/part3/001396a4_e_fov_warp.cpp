// xrEndFrame, stage e: 0013bfa8..0013c0c0 (lookup of the first eye) and 00141138..00143024. FOV warp, mode 2.
// Both eyes of the game's picture are drawn through the warp shader into two swapchains of this library.
// The names in the log text are the author's ("Zero-Swim Center-1:1 FOV Warp").
#include "001396a4_frame.h"

struct WarpSource {                       // one eye of the game
    uint32_t layers;                      // array size of its swapchain
    uint32_t w, h;                        // size of the texture
    GLuint texture;
    VkImage image;
};
struct WarpCalls { PFN_xrAcquireSwapchainImage acquire; PFN_xrWaitSwapchainImage wait; PFN_xrReleaseSwapchainImage release; };

// The mutex g_001a4560 must be held
static bool findSource(XrSwapchain chain, WarpSource* out, int64_t* format) {
    const auto it = g_001a4588.find((uint64_t)chain);
    if (it == g_001a4588.end() || it->second.sampleCount >= 2) return false;
    const GameSwapchain& c = it->second;
    const uint32_t index = c.hasReleased ? c.released : c.acquired;
    *out = {c.arraySize, c.w, c.h, 0, VK_NULL_HANDLE};
    if (format) *format = c.format;
    if (g_0019a3c8 == 2) {
        if (index >= c.vkImages.size()) return false;
        out->image = c.vkImages[index];
        return true;
    }
    if (g_0019a3c8 != 1 || index >= c.glImages.size()) return false;
    out->texture = c.glImages[index];
    return true;
}

// @0014165c..001416a8, 00141a94..00142ab0
static bool createEyes(XrExtent2Di size, int64_t gameFormat) {
    FovWarp& X = g_001a4c08;
    fn_0012a2c4_destroyFovWarp(true);
    const auto create = REAL_XR(xrCreateSwapchain);
    const auto images = REAL_XR(xrEnumerateSwapchainImages);
    if (!create || !images || !g_0019a3c0) return false;
    const int64_t format = gameFormat ? gameFormat : g_0019b750;
    const XrSwapchainCreateInfo info{XR_TYPE_SWAPCHAIN_CREATE_INFO, nullptr, 0,
        XR_SWAPCHAIN_USAGE_COLOR_ATTACHMENT_BIT | XR_SWAPCHAIN_USAGE_SAMPLED_BIT, format, 1,
        (uint32_t)size.width, (uint32_t)size.height, 1, 1, 1};
    for (int e = 0; e < 2; e++) {
        if (create(g_0019a3c0, &info, &X.eye[e]) < 0) {
            fn_0012a2c4_destroyFovWarp(true);
            return false;
        }
        uint32_t n = 0;
        images(X.eye[e], 0, &n, nullptr);
        if (g_0019a3c8 == 1) {
            std::vector<XrSwapchainImageOpenGLESKHR> list(n, {XR_TYPE_SWAPCHAIN_IMAGE_OPENGL_ES_KHR});
            images(X.eye[e], n, &n, (XrSwapchainImageBaseHeader*)list.data());
            X.gl[e].resize(n);
            for (uint32_t i = 0; i < n; i++) X.gl[e][i] = list[i].image;
        } else if (g_0019a3c8 == 2) {
            std::vector<XrSwapchainImageVulkanKHR> list(n, {XR_TYPE_SWAPCHAIN_IMAGE_VULKAN_KHR});
            images(X.eye[e], n, &n, (XrSwapchainImageBaseHeader*)list.data());
            X.vk[e].resize(n);
            for (uint32_t i = 0; i < n; i++) X.vk[e][i] = list[i].image;
        }
    }
    X.size = size;
    X.format = format;
    return true;
}

// Tangents left, right, then the edge with texture row 0 first: up for Vulkan, down for GLES
static void tangents(const XrFovf& f, float out[4]) {
    const bool vulkan = g_0019a3c8 == 2;
    out[0] = tanf(f.angleLeft);
    out[1] = tanf(f.angleRight);
    out[2] = tanf(vulkan ? f.angleUp : f.angleDown);
    out[3] = tanf(vulkan ? f.angleDown : f.angleUp);
}

// @0014150c..001418xx
static void fillConstants(const XrCompositionLayerProjectionView& v, const XrFovf& real, const WarpSource& s, WarpConstants* c) {
    const WarpSettings& w = g_0019a810;
    const XrRect2Di& r = v.subImage.imageRect;
    const float tw = (float)s.w, th = (float)s.h;
    tangents(real, c->realTan);
    tangents(v.fov, c->gameTan);
    c->subRect[0] = (float)r.offset.x / tw;
    c->subRect[1] = (float)r.offset.y / th;
    c->subRect[2] = (r.extent.width > 0 ? (float)r.extent.width : tw) / tw;
    c->subRect[3] = (r.extent.height > 0 ? (float)r.extent.height : th) / th;
    c->warpX[0] = w.x0; c->warpX[1] = w.x1; c->warpX[2] = w.x2; c->warpX[3] = w.x3;
    c->warpY[0] = w.y0; c->warpY[1] = w.y1;
    c->warpY[2] = (float)v.subImage.imageArrayIndex;
    c->warpY[3] = w.y3;
}

// ---------------------------------------------------------------- Vulkan, 00141960..001421e4

// Descriptor set for a texture of the game; kept, because the game uses the same few images again and again
static VkDescriptorSet descriptorFor(VkImage image, uint32_t layers) {
    FovWarp& V = g_001a4c08;
    const FovWarpVkTable& F = g_001a4d98;
    const int32_t format = (int32_t)g_001a4c08.format;
    const bool isArray = layers > 1;
    for (const WarpSet& s : V.sets)
        if (s.image == image && s.format == format && s.isArray == isArray) return s.set;
    if (V.sets.size() >= 48) {                                         // full: start again
        if (F.DeviceWaitIdle) F.DeviceWaitIdle(g_0019a3d8.device);
        for (const WarpSet& s : V.sets) if (s.view) F.DestroyImageView(g_0019a3d8.device, s.view, nullptr);
        V.sets.clear();
        if (F.ResetDescriptorPool) F.ResetDescriptorPool(g_0019a3d8.device, V.pool, 0);
    }
    VkImageView view = VK_NULL_HANDLE;
    const VkImageViewCreateInfo vi{VK_STRUCTURE_TYPE_IMAGE_VIEW_CREATE_INFO, nullptr, 0, image,
        isArray ? VK_IMAGE_VIEW_TYPE_2D_ARRAY : VK_IMAGE_VIEW_TYPE_2D, (VkFormat)format, {},
        {VK_IMAGE_ASPECT_COLOR_BIT, 0, 1, 0, isArray ? layers : 1}};
    if (F.CreateImageView(g_0019a3d8.device, &vi, nullptr, &view) != VK_SUCCESS) return VK_NULL_HANDLE;
    VkDescriptorSet set = VK_NULL_HANDLE;
    const VkDescriptorSetAllocateInfo ai{VK_STRUCTURE_TYPE_DESCRIPTOR_SET_ALLOCATE_INFO, nullptr, V.pool, 1, &V.setLayout};
    if (F.AllocateDescriptorSets(g_0019a3d8.device, &ai, &set) != VK_SUCCESS) {
        F.DestroyImageView(g_0019a3d8.device, view, nullptr);
        return VK_NULL_HANDLE;
    }
    const VkDescriptorImageInfo ii{V.sampler, view, VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL};
    const VkWriteDescriptorSet w{VK_STRUCTURE_TYPE_WRITE_DESCRIPTOR_SET, nullptr, set, 0, 0, 1,
        VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER, &ii, nullptr, nullptr};
    F.UpdateDescriptorSets(g_0019a3d8.device, 1, &w, 0, nullptr);
    V.sets.push_back({image, format, isArray, layers, view, set});
    return set;
}

static void barriers(const WarpSource src[2], bool toShader) {
    VkImageMemoryBarrier b[2] = {};
    const uint32_t n = src[0].image != src[1].image ? 2 : 1;
    const VkImageLayout game = VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL, read = VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL;
    for (uint32_t i = 0; i < n; i++)
        b[i] = {VK_STRUCTURE_TYPE_IMAGE_MEMORY_BARRIER, nullptr,
            (VkAccessFlags)(toShader ? VK_ACCESS_COLOR_ATTACHMENT_WRITE_BIT : VK_ACCESS_SHADER_READ_BIT),
            (VkAccessFlags)(toShader ? VK_ACCESS_SHADER_READ_BIT : VK_ACCESS_COLOR_ATTACHMENT_WRITE_BIT),
            toShader ? game : read, toShader ? read : game, VK_QUEUE_FAMILY_IGNORED, VK_QUEUE_FAMILY_IGNORED,
            src[i].image, {VK_IMAGE_ASPECT_COLOR_BIT, 0, 1, 0, src[i].layers}};
    gameVk().CmdPipelineBarrier(g_001a4c08.cmd, toShader ? VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT : VK_PIPELINE_STAGE_FRAGMENT_SHADER_BIT,
               toShader ? VK_PIPELINE_STAGE_FRAGMENT_SHADER_BIT : VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT,
               0, 0, nullptr, 0, nullptr, n, b);
}

static bool drawVulkan(const WarpSource src[2], XrExtent2Di size, const WarpConstants c[2], const WarpCalls& x) {
    FovWarp& X = g_001a4c08;
    FovWarp& V = g_001a4c08;
    const FovWarpVkTable& F = g_001a4d98;
    if (!fn_0015c3ac_initWarpVulkan()) return false;
    uint32_t index[2] = {0, 0};
    bool ok = true;
    for (int e = 0; e < 2; e++) {                                      // the second one is acquired even if the first failed
        const XrSwapchainImageAcquireInfo ai{XR_TYPE_SWAPCHAIN_IMAGE_ACQUIRE_INFO};
        const XrSwapchainImageWaitInfo wi{XR_TYPE_SWAPCHAIN_IMAGE_WAIT_INFO, nullptr, kImageTimeout};
        if (x.acquire(X.eye[e], &ai, &index[e]) < 0 || x.wait(X.eye[e], &wi) < 0 || index[e] >= V.framebuffers[e].size()) ok = false;
    }
    VkDescriptorSet set[2] = {};
    if (ok) for (int e = 0; e < 2; e++) {
        set[e] = descriptorFor(src[e].image, src[e].layers);
        // Odd: if the cache is emptied for the second eye, the set of the first one is no longer valid
        ok = ok && set[e];
    }
    if (ok) {
        gameVk().ResetCommandBuffer(V.cmd, 0);
        const VkCommandBufferBeginInfo bi{VK_STRUCTURE_TYPE_COMMAND_BUFFER_BEGIN_INFO, nullptr, VK_COMMAND_BUFFER_USAGE_ONE_TIME_SUBMIT_BIT};
        gameVk().BeginCommandBuffer(V.cmd, &bi);
        barriers(src, true);
        const VkViewport vp{0, 0, (float)size.width, (float)size.height, 0, 1};
        const VkRect2D area{{0, 0}, {(uint32_t)size.width, (uint32_t)size.height}};
        for (int e = 0; e < 2; e++) {
            const VkRenderPassBeginInfo ri{VK_STRUCTURE_TYPE_RENDER_PASS_BEGIN_INFO, nullptr, V.renderPass, V.framebuffers[e][index[e]], area, 0, nullptr};
            F.CmdBeginRenderPass(V.cmd, &ri, VK_SUBPASS_CONTENTS_INLINE);
            F.CmdBindPipeline(V.cmd, VK_PIPELINE_BIND_POINT_GRAPHICS, src[e].layers > 1 ? V.pipelineArray : V.pipeline);
            F.CmdSetViewport(V.cmd, 0, 1, &vp);
            F.CmdSetScissor(V.cmd, 0, 1, &area);
            F.CmdBindDescriptorSets(V.cmd, VK_PIPELINE_BIND_POINT_GRAPHICS, V.layout, 0, 1, &set[e], 0, nullptr);
            F.CmdPushConstants(V.cmd, V.layout, VK_SHADER_STAGE_FRAGMENT_BIT, 0, sizeof(WarpConstants), &c[e]);
            F.CmdDraw(V.cmd, 3, 1, 0, 0);
            F.CmdEndRenderPass(V.cmd);
        }
        barriers(src, false);
        gameVk().EndCommandBuffer(V.cmd);
        gameVk().ResetFences(g_0019a3d8.device, 1, &V.fence);
        VkSubmitInfo si{VK_STRUCTURE_TYPE_SUBMIT_INFO};
        si.commandBufferCount = 1;
        si.pCommandBuffers = &V.cmd;
        ok = gameVk().QueueSubmit(g_0019a3d8.queue, 1, &si, V.fence) == VK_SUCCESS;    // the queue of the game, no lock
        if (ok) gameVk().WaitForFences(g_0019a3d8.device, 1, &V.fence, VK_TRUE, 500000000);   // result not checked
    }
    const XrSwapchainImageReleaseInfo ri{XR_TYPE_SWAPCHAIN_IMAGE_RELEASE_INFO};
    for (XrSwapchain s : X.eye) if (s) x.release(s, &ri);
    return ok;
}

// ---------------------------------------------------------------- GLES, 00141860..0014195c and 001421e8..00142da0

static bool drawEyeGles(int e, const WarpSource& src, XrExtent2Di size, const WarpConstants& c, const WarpCalls& x) {
    FovWarp& X = g_001a4c08;
    const FovWarp& G = g_001a4c08;
    uint32_t index = 0;
    const XrSwapchainImageAcquireInfo ai{XR_TYPE_SWAPCHAIN_IMAGE_ACQUIRE_INFO};
    const XrSwapchainImageWaitInfo wi{XR_TYPE_SWAPCHAIN_IMAGE_WAIT_INFO, nullptr, kImageTimeout};
    const XrSwapchainImageReleaseInfo ri{XR_TYPE_SWAPCHAIN_IMAGE_RELEASE_INFO};
    if (x.acquire(X.eye[e], &ai, &index) < 0) return false;
    if (x.wait(X.eye[e], &wi) < 0 || index >= X.gl[e].size()) {
        x.release(X.eye[e], &ri);
        return false;
    }
    glBindFramebuffer(GL_FRAMEBUFFER, G.fbo);
    glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, X.gl[e][index], 0);
    glViewport(0, 0, size.width, size.height);
    glActiveTexture(GL_TEXTURE0);
    const bool isArray = src.layers > 1;
    const WarpProgram& u = isArray ? G.uArray : G.u;
    const GLenum target = isArray ? GL_TEXTURE_2D_ARRAY : GL_TEXTURE_2D;
    glUseProgram(isArray ? G.programArray : G.program);
    glBindTexture(target, src.texture);
    glTexParameteri(target, GL_TEXTURE_MIN_FILTER, GL_LINEAR);         // texture of the game, not set back
    glTexParameteri(target, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    glUniform1i(u.uTex, 0);
    glUniform4fv(u.uRealTan, 1, c.realTan);
    glUniform4fv(u.uGameTan, 1, c.gameTan);
    glUniform4fv(u.uSubRect, 1, c.subRect);
    glUniform4fv(u.uWarpX, 1, c.warpX);
    glUniform4fv(u.uWarpY, 1, c.warpY);
    glBindVertexArray(G.vao);
    glDrawArrays(GL_TRIANGLES, 0, 3);
    x.release(X.eye[e], &ri);
    return true;
}

static bool drawGles(const WarpSource src[2], XrExtent2Di size, const WarpConstants c[2], const WarpCalls& x) {
    if (eglGetCurrentContext() == EGL_NO_CONTEXT || !fn_0015c0fc_initWarpGles()) return false;
    const GLenum caps[4] = {GL_BLEND, GL_DEPTH_TEST, GL_CULL_FACE, GL_SCISSOR_TEST};
    GLboolean was[4];
    for (int i = 0; i < 4; i++) was[i] = glIsEnabled(caps[i]);
    GLint fbo = 0, viewport[4] = {}, program = 0, vao = 0, unit = 0, tex2D = 0, texArray = 0;
    glGetIntegerv(GL_DRAW_FRAMEBUFFER_BINDING, &fbo);                  // the read framebuffer gets this one too at the end
    glGetIntegerv(GL_VIEWPORT, viewport);
    glGetIntegerv(GL_CURRENT_PROGRAM, &program);
    glGetIntegerv(GL_VERTEX_ARRAY_BINDING, &vao);
    glGetIntegerv(GL_ACTIVE_TEXTURE, &unit);
    glActiveTexture(GL_TEXTURE0);
    glGetIntegerv(GL_TEXTURE_BINDING_2D, &tex2D);
    glGetIntegerv(GL_TEXTURE_BINDING_2D_ARRAY, &texArray);
    for (GLenum k : caps) glDisable(k);
    glColorMask(GL_TRUE, GL_TRUE, GL_TRUE, GL_TRUE);                   // odd: the mask of the game is not set back

    const bool ok = drawEyeGles(0, src[0], size, c[0], x) && drawEyeGles(1, src[1], size, c[1], x);

    glActiveTexture(GL_TEXTURE0);
    glBindTexture(GL_TEXTURE_2D, tex2D);
    glBindTexture(GL_TEXTURE_2D_ARRAY, texArray);
    glActiveTexture(unit);
    glBindVertexArray(vao);
    glUseProgram(program);
    glBindFramebuffer(GL_FRAMEBUFFER, fbo);
    glViewport(viewport[0], viewport[1], viewport[2], viewport[3]);
    for (int i = 0; i < 4; i++) was[i] ? glEnable(caps[i]) : glDisable(caps[i]);
    return ok;
}

// ----------------------------------------------------------------
// Fills L.fovProj and L.fovViews. false: nothing changed in L
bool m1396a4_fovWarp(FrameLocals& L) {
    const XrCompositionLayerProjectionView* v = L.proj->views;
    if (L.proj->viewCount < 2 || !g_0019a7ec.known || fabsf(g_0019a7ac - 1.0f) <= 0.005f) return false;
    if (fabsf(v[0].fov.angleLeft - g_0019a7ec.eye[0].angleLeft) < 0.001f
        && fabsf(v[0].fov.angleRight - g_0019a7ec.eye[0].angleRight) < 0.001f) return false;

    WarpSource src[2] = {};
    int64_t format = 0;
    {
        std::lock_guard<std::mutex> lock(g_001a4560);
        if (!findSource(v[0].subImage.swapchain, &src[0], &format)) return false;
        if (!findSource(v[1].subImage.swapchain, &src[1], nullptr)) return false;
    }
    // Size and format of both targets come from the left eye
    const XrExtent2Di want = v[0].subImage.imageRect.extent;
    const XrExtent2Di size{want.width > 0 ? want.width : (int32_t)src[0].w, want.height > 0 ? want.height : (int32_t)src[0].h};
    if (size.width == 0 || size.height == 0) return false;

    const WarpCalls x{REAL_XR(xrAcquireSwapchainImage), REAL_XR(xrWaitSwapchainImage), REAL_XR(xrReleaseSwapchainImage)};
    if (!x.acquire || !x.wait || !x.release) return false;
    FovWarp& X = g_001a4c08;
    // Odd: a game format of 0 is stored as g_0019b750, so that in this case the swapchains are made again in every frame
    if (!X.eye[0] || !X.eye[1] || X.size.width != size.width || X.size.height != size.height || X.format != format)
        if (!createEyes(size, format)) return false;

    WarpConstants c[2];
    fillConstants(v[0], g_0019a7ec.eye[0], src[0], &c[0]);
    fillConstants(v[1], g_0019a7ec.eye[1], src[1], &c[1]);
    if (!(g_0019a3c8 == 2 ? drawVulkan(src, size, c, x) : g_0019a3c8 == 1 && drawGles(src, size, c, x))) return false;

    // @00142da4. No next pointers: depth of the game is lost
    for (int e = 0; e < 2; e++)
        L.fovViews[e] = {XR_TYPE_COMPOSITION_LAYER_PROJECTION_VIEW, nullptr, v[e].pose, g_0019a7ec.eye[e], {X.eye[e], {{0, 0}, size}, 0}};
    L.fovProj = {XR_TYPE_COMPOSITION_LAYER_PROJECTION, nullptr, L.proj->layerFlags, L.proj->space, 2, L.fovViews};
    if (!X.logged) {
        X.logged = true;
        __android_log_print(ANDROID_LOG_INFO, "MetulasShim", "Zero-Swim Center-1:1 FOV Warp ACTIVE (%s %ux%u fmt=%lld scale=%.0f%%)",
                            g_0019a3c8 == 2 ? "Vulkan" : "GLES", size.width, size.height, (long long)X.format, L.fovFactor * 100.0f);
    }
    return true;
}
