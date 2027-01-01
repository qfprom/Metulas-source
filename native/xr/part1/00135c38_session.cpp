// Session: state machine, creation of the own GL context or Vulkan objects, destruction, frame timing.
#include "types.h"

// @00135c38  Called with g_0017c688_lock held from xrPollEvent, xrCreateSession, xrEndSession, xrEndFrame, nSurface and nPause.
void fn_00135c38_updateSession() {
    Session* s = g_0017c6e0_session;
    if (!s || s->exitRequested) return;
    bool noWindow = g_0017c8a0_window == nullptr;
    bool paused = g_0017c90c_paused;
    if (!s->running) {
        if (paused || noWindow) return;
        if (s->state == XR_SESSION_STATE_READY || s->state == XR_SESSION_STATE_STOPPING) return;
        fn_0013cbd8_setState(XR_SESSION_STATE_READY);
        return;
    }
    if (s->state != XR_SESSION_STATE_STOPPING) {
        if (paused || noWindow) {
            if (s->state == XR_SESSION_STATE_FOCUSED) fn_0013cbd8_setState(XR_SESSION_STATE_VISIBLE);
            if (paused && !noWindow) {                               // paused with a surface: stays VISIBLE
                g_0017c6e0_session->changed.notify_all();
                return;
            }
            if (g_0017c6e0_session->state == XR_SESSION_STATE_VISIBLE) fn_0013cbd8_setState(XR_SESSION_STATE_SYNCHRONIZED);
            XrSessionState now = g_0017c6e0_session->state;
            if (now == XR_SESSION_STATE_SYNCHRONIZED || now == XR_SESSION_STATE_READY) fn_0013cbd8_setState(XR_SESSION_STATE_STOPPING);
        } else {
            if (s->frameCount == 0) return;                          // the first xrEndFrame takes it on to FOCUSED
            if (s->state == XR_SESSION_STATE_READY) fn_0013cbd8_setState(XR_SESSION_STATE_SYNCHRONIZED);
            if (g_0017c6e0_session->state == XR_SESSION_STATE_SYNCHRONIZED) fn_0013cbd8_setState(XR_SESSION_STATE_VISIBLE);
            if (g_0017c6e0_session->state == XR_SESSION_STATE_VISIBLE) fn_0013cbd8_setState(XR_SESSION_STATE_FOCUSED);
        }
    }
    g_0017c6e0_session->changed.notify_all();
}

// @0013cbd8
void fn_0013cbd8_setState(XrSessionState state) {
    Session* s = g_0017c6e0_session;
    if (!s || s->state == state) return;
    s->state = state;
    XrEventDataBuffer buffer{};
    auto* e = (XrEventDataSessionStateChanged*)&buffer;
    e->type = XR_TYPE_EVENT_DATA_SESSION_STATE_CHANGED;
    e->session = (XrSession)s;
    e->state = state;
    e->time = nowNs();
    g_0017c6b0_events.push_back(buffer);
    LOGI("session state %d", state);
}

// @0013d334
void fn_0013d334_callView(jmethodID method) {
    JniScope jni;
    if (!method || !jni.env || !g_0017c8c0_gameView) return;
    jni.env->CallVoidMethod(g_0017c8c0_gameView, method);            // variadic call through fn_001472b8
    jni.failed();
}

// Inlined in xrCreateSession (0013c2d0..0013c664); the name is in its log lines.
static bool vkStart() {
    VkState& v = g_0017c718_vk;
    VkDevice device = g_0017c6e0_session->vkDevice;
    VkSamplerCreateInfo sampler{VK_STRUCTURE_TYPE_SAMPLER_CREATE_INFO};
    sampler.magFilter = sampler.minFilter = VK_FILTER_LINEAR;
    sampler.addressModeU = sampler.addressModeV = sampler.addressModeW = VK_SAMPLER_ADDRESS_MODE_CLAMP_TO_EDGE;
    VK_CHECK("vkStart", 0x84, vkCreateSampler(device, &sampler, nullptr, &v.sampler));

    VkDescriptorSetLayoutBinding bindings[2] = {                     // 00122100
        {0, VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER, 1, VK_SHADER_STAGE_FRAGMENT_BIT, nullptr},
        {1, VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER, 1, VK_SHADER_STAGE_FRAGMENT_BIT, nullptr},
    };
    VkDescriptorSetLayoutCreateInfo layout{VK_STRUCTURE_TYPE_DESCRIPTOR_SET_LAYOUT_CREATE_INFO};
    layout.bindingCount = 2;
    layout.pBindings = bindings;
    VK_CHECK("vkStart", 0x87, vkCreateDescriptorSetLayout(device, &layout, nullptr, &v.setLayout));

    VkPipelineLayoutCreateInfo pipeline{VK_STRUCTURE_TYPE_PIPELINE_LAYOUT_CREATE_INFO};
    pipeline.setLayoutCount = 1;
    pipeline.pSetLayouts = &v.setLayout;
    VK_CHECK("vkStart", 0x89, vkCreatePipelineLayout(device, &pipeline, nullptr, &v.pipelineLayout));

    VkCommandPoolCreateInfo pool{VK_STRUCTURE_TYPE_COMMAND_POOL_CREATE_INFO};
    pool.flags = VK_COMMAND_POOL_CREATE_RESET_COMMAND_BUFFER_BIT;
    pool.queueFamilyIndex = g_0017c6e0_session->queueFamily;
    VK_CHECK("vkStart", 0x8b, vkCreateCommandPool(device, &pool, nullptr, &v.commandPool));

    for (VkFrame& f : v.frames) {
        VkCommandBufferAllocateInfo commands{VK_STRUCTURE_TYPE_COMMAND_BUFFER_ALLOCATE_INFO};
        commands.commandPool = v.commandPool;
        commands.level = VK_COMMAND_BUFFER_LEVEL_PRIMARY;
        commands.commandBufferCount = 1;
        VK_CHECK("vkStart", 0x8e, vkAllocateCommandBuffers(device, &commands, &f.commands));
        VkFenceCreateInfo fence{VK_STRUCTURE_TYPE_FENCE_CREATE_INFO};
        fence.flags = VK_FENCE_CREATE_SIGNALED_BIT;
        VK_CHECK("vkStart", 0x8f, vkCreateFence(device, &fence, nullptr, &f.fence));
        VkSemaphoreCreateInfo semaphore{VK_STRUCTURE_TYPE_SEMAPHORE_CREATE_INFO};
        VK_CHECK("vkStart", 0x90, vkCreateSemaphore(device, &semaphore, nullptr, &f.semaphore));
        VkDescriptorPoolSize sizes[2] = {{VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER, 48}, {VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER, 48}};   // 0010edc0
        VkDescriptorPoolCreateInfo sets{VK_STRUCTURE_TYPE_DESCRIPTOR_POOL_CREATE_INFO};
        sets.maxSets = 48;
        sets.poolSizeCount = 2;
        sets.pPoolSizes = sizes;
        VK_CHECK("vkStart", 0x92, vkCreateDescriptorPool(device, &sets, nullptr, &f.pool));
        VkBufferCreateInfo buffer{VK_STRUCTURE_TYPE_BUFFER_CREATE_INFO};
        buffer.size = 0x3000;
        buffer.usage = VK_BUFFER_USAGE_UNIFORM_BUFFER_BIT;
        VK_CHECK("vkStart", 0x93, vkCreateBuffer(device, &buffer, nullptr, &f.buffer));
        VkMemoryRequirements need;
        vkGetBufferMemoryRequirements(device, f.buffer, &need);
        VkMemoryAllocateInfo memory{VK_STRUCTURE_TYPE_MEMORY_ALLOCATE_INFO};
        memory.allocationSize = need.size;
        memory.memoryTypeIndex = memoryType(g_0017c6e0_session->vkPhysicalDevice, need.memoryTypeBits,
                                            VK_MEMORY_PROPERTY_HOST_VISIBLE_BIT | VK_MEMORY_PROPERTY_HOST_COHERENT_BIT);
        VkResult r = vkAllocateMemory(device, &memory, nullptr, &f.memory);      // three calls, one log line
        if (r >= 0) r = vkBindBufferMemory(device, f.buffer, f.memory, 0);
        if (r >= 0) r = vkMapMemory(device, f.memory, 0, VK_WHOLE_SIZE, 0, &f.mapped);
        VK_CHECK("vkStart", 0x96, r);
    }
    return true;
}

// Inlined in xrCreateSession (0013c674..0013c964).
static bool glStart() {
    GlState& g = g_0017c598_gl;
    const EGLint want[] = {EGL_RENDERABLE_TYPE, EGL_OPENGL_ES3_BIT, EGL_SURFACE_TYPE, EGL_PBUFFER_BIT | EGL_WINDOW_BIT,   // 00122248
                           EGL_RED_SIZE, 8, EGL_GREEN_SIZE, 8, EGL_BLUE_SIZE, 8, EGL_ALPHA_SIZE, 8, EGL_DEPTH_SIZE, 0, EGL_NONE};
    EGLConfig configs[64];
    EGLint n = 0;
    eglChooseConfig(g_0017c6e0_session->eglDisplay, want, configs, 64, &n);
    if (n < 1) {
        LOGE("no EGL config");
        return false;
    }
    g.config = configs[0];
    for (int i = 0; i < n; i++) {                                    // the first with exactly 8 bits of red and alpha
        EGLint red, alpha;
        eglGetConfigAttrib(g_0017c6e0_session->eglDisplay, configs[i], EGL_RED_SIZE, &red);
        eglGetConfigAttrib(g_0017c6e0_session->eglDisplay, configs[i], EGL_ALPHA_SIZE, &alpha);
        if (red == 8 && alpha == 8) { g.config = configs[i]; break; }
    }
    const EGLint contextAttributes[] = {EGL_CONTEXT_CLIENT_VERSION, 3, EGL_NONE};
    const EGLint surfaceAttributes[] = {EGL_WIDTH, 16, EGL_HEIGHT, 16, EGL_NONE};
    g.context = eglCreateContext(g_0017c6e0_session->eglDisplay, g.config, g_0017c6e0_session->eglContext, contextAttributes);
    if (!g.context) {
        LOGE("eglCreateContext: 0x%x", eglGetError());
        return false;
    }
    g.pbuffer = eglCreatePbufferSurface(g_0017c6e0_session->eglDisplay, g.config, surfaceAttributes);   // result not checked
    EglScope scope(g.pbuffer);
    if (!scope.ok) return false;
    const char* extensions = (const char*)glGetString(GL_EXTENSIONS);
    g.srgbDecode = extensions && strstr(extensions, "GL_EXT_texture_sRGB_decode");
    g.program[0] = fn_0014bcac_makeProgram(false);
    g.program[1] = fn_0014bcac_makeProgram(true);
    glGenVertexArrays(1, &g.vao);
    glGenBuffers(1, &g.ubo);
    glGenSamplers(1, &g.sampler);
    glSamplerParameteri(g.sampler, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
    glSamplerParameteri(g.sampler, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    glSamplerParameteri(g.sampler, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
    glSamplerParameteri(g.sampler, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
    if (g.srgbDecode) glSamplerParameteri(g.sampler, GL_TEXTURE_SRGB_DECODE_EXT, GL_SKIP_DECODE_EXT);
    return g.program[0] != 0 && g.program[1] != 0;
}

// @0013c168
extern "C" XrResult xrCreateSession(XrInstance, const XrSessionCreateInfo* info, XrSession* out) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    if (g_0017c6e0_session) return XR_ERROR_LIMIT_REACHED;
    const XrGraphicsBindingOpenGLESAndroidKHR* gl = nullptr;
    const XrGraphicsBindingVulkanKHR* vk = nullptr;
    for (auto* n = (const XrBaseInStructure*)info->next; n; n = n->next)
        if (n->type == XR_TYPE_GRAPHICS_BINDING_OPENGL_ES_ANDROID_KHR) { gl = (const XrGraphicsBindingOpenGLESAndroidKHR*)n; break; }
    for (auto* n = (const XrBaseInStructure*)info->next; n; n = n->next)
        if (n->type == XR_TYPE_GRAPHICS_BINDING_VULKAN_KHR) { vk = (const XrGraphicsBindingVulkanKHR*)n; break; }
    if (!gl && !vk) return XR_ERROR_GRAPHICS_DEVICE_INVALID;

    Session* s = new Session{};
    if (gl) {                                                        // OpenGL ES wins when both are given
        s->eglDisplay = gl->display;
        s->eglContext = gl->context;
    } else {
        s->vulkan = true;
        s->vkInstance = vk->instance;
        s->vkPhysicalDevice = vk->physicalDevice;
        s->vkDevice = vk->device;
        s->queueFamily = vk->queueFamilyIndex;
        s->queueIndex = vk->queueIndex;
        vkGetDeviceQueue(s->vkDevice, s->queueFamily, s->queueIndex, &s->vkQueue);
    }
    g_0017c6e0_session = s;
    if (!(s->vulkan ? vkStart() : glStart())) {                      // what was made before the failure is not freed
        g_0017c6e0_session = nullptr;
        delete s;
        return XR_ERROR_RUNTIME_FAILURE;
    }
    LOGI("session with %s", s->vulkan ? "Vulkan" : "OpenGL ES");
    fn_0013cbd8_setState(XR_SESSION_STATE_IDLE);
    fn_00135c38_updateSession();
    *out = (XrSession)s;
    return XR_SUCCESS;
}

// @0013cd04  The handle is not looked at.
extern "C" XrResult xrDestroySession(XrSession) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    Session* s = g_0017c6e0_session;
    if (!s) return XR_ERROR_HANDLE_INVALID;
    if (!s->vulkan) {
        GlState& g = g_0017c598_gl;
        if (g.window) { eglDestroySurface(s->eglDisplay, g.window); g.window = nullptr; }
        if (g.pbuffer) eglDestroySurface(s->eglDisplay, g.pbuffer);
        if (g.context) eglDestroyContext(s->eglDisplay, g.context);
        g = GlState{};
    } else {
        VkState& v = g_0017c718_vk;
        VkDevice d = s->vkDevice;
        fn_0014a9b8_destroyVkSwapchain();
        if (v.surface) vkDestroySurfaceKHR(s->vkInstance, v.surface, nullptr);
        v.surface = VK_NULL_HANDLE;
        for (VkFrame& f : v.frames) {
            if (f.fence) vkDestroyFence(d, f.fence, nullptr);
            if (f.semaphore) vkDestroySemaphore(d, f.semaphore, nullptr);
            if (f.pool) vkDestroyDescriptorPool(d, f.pool, nullptr);
            if (f.buffer) vkDestroyBuffer(d, f.buffer, nullptr);
            if (f.memory) vkFreeMemory(d, f.memory, nullptr);        // also unmaps
        }
        if (v.pipeline) vkDestroyPipeline(d, v.pipeline, nullptr);
        if (v.renderPass) vkDestroyRenderPass(d, v.renderPass, nullptr);
        if (v.pipelineLayout) vkDestroyPipelineLayout(d, v.pipelineLayout, nullptr);
        if (v.setLayout) vkDestroyDescriptorSetLayout(d, v.setLayout, nullptr);
        if (v.sampler) vkDestroySampler(d, v.sampler, nullptr);
        if (v.commandPool) vkDestroyCommandPool(d, v.commandPool, nullptr);
        v = VkState{};
    }
    for (ActionSet* set : s->actionSets) set->attached = false;      // the sets can be attached to a new session
    delete s;
    g_0017c6e0_session = nullptr;
    return XR_SUCCESS;
}

// The next functions use g_0017c6e0_session without a null check: a call without a session crashes.

// @0013d168
extern "C" XrResult xrBeginSession(XrSession, const XrSessionBeginInfo*) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    Session* s = g_0017c6e0_session;
    if (s->running) return XR_ERROR_SESSION_RUNNING;
    if (s->state != XR_SESSION_STATE_READY) return XR_ERROR_SESSION_NOT_READY;
    s->frameWaited = s->frameBegun = false;
    s->running = true;
    s->frameCount = 0;
    return XR_SUCCESS;
}

// @0013d1dc
extern "C" XrResult xrEndSession(XrSession) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    if (!g_0017c6e0_session->running) return XR_ERROR_SESSION_NOT_RUNNING;
    if (g_0017c6e0_session->state != XR_SESSION_STATE_STOPPING) return XR_ERROR_SESSION_NOT_STOPPING;
    g_0017c6e0_session->running = false;
    fn_0013cbd8_setState(XR_SESSION_STATE_IDLE);
    if (g_0017c6e0_session->exitRequested) fn_0013cbd8_setState(XR_SESSION_STATE_EXITING);
    else fn_00135c38_updateSession();
    return XR_SUCCESS;
}

// @0013d280
extern "C" XrResult xrRequestExitSession(XrSession) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    if (!g_0017c6e0_session->running) return XR_ERROR_SESSION_NOT_RUNNING;
    if (g_0017c6e0_session->state == XR_SESSION_STATE_FOCUSED) fn_0013cbd8_setState(XR_SESSION_STATE_VISIBLE);
    if (g_0017c6e0_session->state == XR_SESSION_STATE_VISIBLE) fn_0013cbd8_setState(XR_SESSION_STATE_SYNCHRONIZED);
    fn_0013cbd8_setState(XR_SESSION_STATE_STOPPING);
    g_0017c6e0_session->exitRequested = true;
    fn_0013d334_callView(g_0017c878_onEnded);                        // called with the lock held
    return XR_SUCCESS;
}

// @001409a0
extern "C" XrResult xrWaitFrame(XrSession, const XrFrameWaitInfo*, XrFrameState* out) {
    std::unique_lock<std::recursive_mutex> lock(g_0017c688_lock);
    Session* s = g_0017c6e0_session;
    if (!s || !s->running) return XR_ERROR_SESSION_NOT_RUNNING;
    // Waits at most 500 ms for the xrBeginFrame of the frame before, then goes on anyway.
    // "s" is kept over the wait: if another thread destroys the session, its condition variable is used after delete.
    auto end = std::chrono::steady_clock::now() + std::chrono::milliseconds(500);
    while (g_0017c6e0_session && g_0017c6e0_session->frameWaited)
        if (s->changed.wait_until(lock, end) == std::cv_status::timeout) break;
    if (!g_0017c6e0_session) return XR_ERROR_SESSION_LOST;
    float rate;
    {
        std::lock_guard<std::mutex> l(g_0017c4a8_screen.mutex);
        rate = clampf(g_0017c4a8_screen.refreshRate, 30.0f, 144.0f);
    }
    s = g_0017c6e0_session;
    int64_t now = nowNs();
    int64_t period = (int64_t)(1e9 / (double)rate);
    int64_t wake = s->frameTime + period;
    if (wake < now) wake = now;                                      // late: start at once
    else if (wake > now + period * 2) wake = now + period;           // far ahead: start the rhythm again
    s->frameTime = wake;
    s->frameWaited = true;
    bool visible = s->state == XR_SESSION_STATE_VISIBLE || s->state == XR_SESSION_STATE_FOCUSED;
    lock.unlock();
    if (wake > now) {
        timespec t{(time_t)(wake / 1000000000), (long)(wake % 1000000000)};
        clock_nanosleep(CLOCK_MONOTONIC, TIMER_ABSTIME, &t, nullptr);
    }
    out->shouldRender = visible;
    out->predictedDisplayTime = wake + period * 2;
    out->predictedDisplayPeriod = period;
    return XR_SUCCESS;
}

// @00140bd8
extern "C" XrResult xrBeginFrame(XrSession, const XrFrameBeginInfo*) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    Session* s = g_0017c6e0_session;
    if (!s->running) return XR_ERROR_SESSION_NOT_RUNNING;
    if (!s->frameWaited) return XR_ERROR_CALL_ORDER_INVALID;
    bool discarded = s->frameBegun;
    s->frameWaited = false;
    s->frameBegun = true;
    s->changed.notify_all();
    return discarded ? XR_FRAME_DISCARDED : XR_SUCCESS;
}
