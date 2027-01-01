// Back to the start state for a new instance, and release of the field of view correction.
#include "globals.h"

// 0012a2c4. deviceAlive = false only forgets the objects: the instance or its device is gone or about to go.
void fn_0012a2c4_destroyFovWarp(bool deviceAlive) {
    FovWarp& w = g_001a4c08;
    const FovWarpVkTable& vk = g_001a4d98;
    CaptureVk& cap = g_001a4ba8;
    VkDevice device = g_0019a3d8.device;
    if (deviceAlive && device && w.vkLoaded) {
        if (vk.DeviceWaitIdle) vk.DeviceWaitIdle(device);   // Ghidra shows the call without its argument
        for (int eye = 0; eye < 2; eye++) {
            for (VkFramebuffer f : w.framebuffers[eye])
                if (f && vk.DestroyFramebuffer) vk.DestroyFramebuffer(device, f, nullptr);
            for (VkImageView v : w.views[eye])
                if (v && vk.DestroyImageView) vk.DestroyImageView(device, v, nullptr);
            w.framebuffers[eye].clear();
            w.views[eye].clear();
        }
        for (WarpSet& s : w.sets)
            if (s.view && vk.DestroyImageView) vk.DestroyImageView(device, s.view, nullptr);
        w.sets.clear();
        // An object whose destroy function is missing keeps its handle.
#define DESTROY(object, function) if ((object) && (function)) { (function)(device, (object), nullptr); (object) = 0; }
        DESTROY(w.pipeline, vk.DestroyPipeline)
        DESTROY(w.pipelineArray, vk.DestroyPipeline)
        DESTROY(w.renderPass, vk.DestroyRenderPass)
        DESTROY(w.layout, vk.DestroyPipelineLayout)
        DESTROY(w.pool, vk.DestroyDescriptorPool)
        DESTROY(w.setLayout, vk.DestroyDescriptorSetLayout)
        DESTROY(w.sampler, vk.DestroySampler)
        DESTROY(cap.image, cap.DestroyImage)
        DESTROY(cap.memory, cap.FreeMemory)
#undef DESTROY
        cap.w = cap.h = 0;
        w.vkReady = false;
        // w.cmd, w.fence and w.vkLoaded stay. The command buffer belongs to the pool of g_0019a3d8, the fence leaks.
    } else {
        w.vkLoaded = false;
        w.pipelineArray = 0;
        for (int eye = 0; eye < 2; eye++) {
            w.framebuffers[eye].clear();
            w.views[eye].clear();
        }
        w.sets.clear();
        w.cmd = 0;
        w.fence = 0;
        w.sampler = 0;
        w.setLayout = 0;
        w.pool = 0;
        w.layout = 0;
        w.renderPass = 0;
        w.pipeline = 0;
        cap.loaded = false;
        cap.image = 0;
        cap.memory = 0;
        cap.w = cap.h = 0;
        w.vkReady = false;
    }
    auto destroySwapchain = REAL_XR(xrDestroySwapchain);
    for (int eye = 0; eye < 2; eye++) {
        // Ghidra shows this call without its argument too.
        if (deviceAlive && destroySwapchain && w.eye[eye]) destroySwapchain(w.eye[eye]);
        w.eye[eye] = XR_NULL_HANDLE;
        w.gl[eye].clear();
        w.vk[eye].clear();
    }
    w.size = {0, 0};
    w.format = 0;
    w.logged = false;
}

// 0012a7b4. Everything that belongs to an instance or session. Not touched: what the host sent (sizes, style, factors,
// window places), g_0019a720, the link with the host, and the hand pose library.
void fn_0012a7b4_resetState() {
    g_0019a3b8 = XR_NULL_HANDLE;
    g_0019a3c0 = XR_NULL_HANDLE;
    g_0019a3c8 = 0;
    g_0019a3d0 = false;
    memset(&g_0019a3d8, 0, sizeof g_0019a3d8);
    g_0019a4c8 = g_0019a4c9 = g_0019a4ca = g_0019a4cb = false;
    g_0019a4cc = g_0019a4cd = g_0019a4ce = false;             // g_0019a4cf and g_0019a4d0 keep their value, as in the original
    g_0019a4d8 = g_0019a4e0 = XR_NULL_HANDLE;
    g_0019a4e8 = g_0019a4f0 = XR_NULL_HANDLE;
    memset(&g_0019a4f8, 0, sizeof g_0019a4f8);
    for (int i = 0; i < 2; i++) {
        g_0019a5f0[i] = g_0019a600[i] = XR_NULL_HANDLE;
        g_0019a610[i] = ControllerInput();
    }
    g_0019a708 = g_0019a709 = false;
    g_0019a70c = 0;
    g_0019a710 = g_0019a718 = 0;
    g_0019a728 = 0;
    g_0019a730 = false;
    g_0019a738 = g_0019a740 = 0;
    g_0019a748 = 0;
    g_0019a74c = -1.0f;
    g_00191438[0] = g_00191438[1] = false;
    g_00190720[0] = g_00190720[1] = XR_NULL_HANDLE;         // not destroyed
    g_00190730 = nullptr;
    {
        std::lock_guard<std::mutex> lock(g_0019a850);
        g_0019a878[0] = BareHand();
        g_0019a878[1] = BareHand();
        g_0019a9b8 = 0;
        g_0019a9c0 = 0;
        g_0019a9c8 = 0;
        g_0019a9cc = false;
    }
    g_0019a7ec.known = false;
    g_0019a9d0 = g_0019a9d8 = g_0019a9e0 = g_0019a9e8 = g_0019a9f0 = XR_NULL_PATH;
    g_0019a9f8[0] = g_0019a9f8[1] = XR_NULL_PATH;
    g_0019aa08 = XR_NULL_PATH;
    g_0019aa10 = false;
    g_0019a7e0 = 0;
    memset(g_0019aa11, 0, sizeof g_0019aa11);
    g_0019aa18 = 0;
    g_0019a7e4 = 0xffffffff;
    g_0019a7e8 = 0;
    {
        std::lock_guard<std::mutex> lock(g_0019aa20);
        g_0019aa48.clear();
        g_0019aa70.clear();
        g_0019aa98.clear();
        g_0019aac0.clear();
    }
    g_0019a760 = false;
    g_0019a764 = 0;
    g_0019a770 = g_0019a771 = false;
    g_0019a772 = false;
    g_0019b69c.panel = g_0019b69c.snapPanel = g_0019b69c.pointPanel = -1;
    g_0019b748 = false;
    g_0019a278 = false;
    g_0019a280 = g_0019a288 = g_0019a308 = g_0019a340 = g_0019a348 = XR_NULL_HANDLE;    // not destroyed
    g_0019a3b0 = g_0019a3b1 = false;
    for (int k = 0; k < 7; k++) {
        Panel& p = g_0019aae8[k];
        std::lock_guard<std::mutex> lock(p.lock);
        p.dirty = false;
        p.glImages.clear();
        p.vkImages.clear();
        for (int i = 0; i < 8; i++) {
            p.imageFilled[i] = false;
            p.dirtyTop[i] = 0;
            p.dirtyBottom[i] = -1;
        }
        p.swapchain = XR_NULL_HANDLE;
        p.shown = p.targetShown = 0;
        g_0019b3e0[k].active = 0;
    }
}
