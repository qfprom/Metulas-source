// Programs and swapchains for drawing the game's picture with another field of view
// ("uRealTan" / "uGameTan" in the shaders). The drawing itself is in other parts.
#include "vulkan_shared.h"
#include "warp_capture_shaders.h"

static GLuint compile(GLenum kind, const char* text) {
    GLuint shader = glCreateShader(kind);
    glShaderSource(shader, 1, &text, nullptr);
    glCompileShader(shader);
    GLint ok = 0;
    glGetShaderiv(shader, GL_COMPILE_STATUS, &ok);
    if (!ok) {
        glDeleteShader(shader);
        return 0;
    }
    return shader;
}

// 0015bcf0
// 0 when a shader does not compile. Whether the program links is not checked, and a good shader is
// left behind when the other one fails.
GLuint fn_0015bcf0_linkProgram(const char* vertex, const char* fragment) {
    GLuint v = compile(GL_VERTEX_SHADER, vertex);
    GLuint f = compile(GL_FRAGMENT_SHADER, fragment);
    if (!v || !f) return 0;
    GLuint program = glCreateProgram();
    glAttachShader(program, v);
    glAttachShader(program, f);
    glLinkProgram(program);
    glDeleteShader(v);
    glDeleteShader(f);
    return program;
}

// 0015be14
// Lambda: creates one swapchain and lists its images. First try: colour, transfer target and sampled;
// second try: colour and sampled when `renderTarget`, else transfer target and sampled.
bool fn_0015be14_makeSwapchain(const SwapchainMaker* maker, uint32_t width, uint32_t height, XrSwapchain* swapchain,
                                 std::vector<GLuint>* textures, std::vector<VkImage>* images, bool renderTarget) {
    XrSwapchainCreateInfo info{XR_TYPE_SWAPCHAIN_CREATE_INFO};
    info.usageFlags = XR_SWAPCHAIN_USAGE_COLOR_ATTACHMENT_BIT | XR_SWAPCHAIN_USAGE_TRANSFER_DST_BIT | XR_SWAPCHAIN_USAGE_SAMPLED_BIT;
    info.format = *maker->format;
    info.sampleCount = 1;
    info.width = width;
    info.height = height;
    info.faceCount = 1;
    info.arraySize = 1;
    info.mipCount = 1;
    if (XR_FAILED(maker->create(g_0019a3c0, &info, swapchain))) {
        info.usageFlags = renderTarget ? 0x21 : 0x30;
        if (XR_FAILED(maker->create(g_0019a3c0, &info, swapchain))) return false;
    }
    uint32_t count = 0;
    maker->images(*swapchain, 0, &count, nullptr);
    if (g_0019a3c8 == 2) {
        std::vector<XrSwapchainImageVulkanKHR> list(count, {XR_TYPE_SWAPCHAIN_IMAGE_VULKAN_KHR});
        maker->images(*swapchain, count, &count, reinterpret_cast<XrSwapchainImageBaseHeader*>(list.data()));
        images->resize(count);
        for (uint32_t i = 0; i < count; ++i) (*images)[i] = list[i].image;
    } else if (g_0019a3c8 == 1) {
        std::vector<XrSwapchainImageOpenGLESKHR> list(count, {XR_TYPE_SWAPCHAIN_IMAGE_OPENGL_ES_KHR});
        maker->images(*swapchain, count, &count, reinterpret_cast<XrSwapchainImageBaseHeader*>(list.data()));
        textures->resize(count);
        for (uint32_t i = 0; i < count; ++i) (*textures)[i] = list[i].image;
    }
    return true;  // also for an unknown graphics API
}

// 0015c0fc
bool fn_0015c0fc_initWarpGles() {
    if (g_001a4c08.program && g_001a4c08.programArray) return true;
    g_001a4c08.program = fn_0015bcf0_linkProgram(kWarpVertex_0010e042, kWarpFragment2D_0010fe1a);
    g_001a4c08.programArray = fn_0015bcf0_linkProgram(kWarpVertex_0010e042, kWarpFragmentArray_00111d3d);
    if (!g_001a4c08.programArray || !g_001a4c08.program) return false;
    const auto find = [](GLuint program, WarpProgram& u) {
        u.uTex = glGetUniformLocation(program, "uTex");
        u.uRealTan = glGetUniformLocation(program, "uRealTan");
        u.uGameTan = glGetUniformLocation(program, "uGameTan");
        u.uSubRect = glGetUniformLocation(program, "uSubRect");
        u.uWarpX = glGetUniformLocation(program, "uWarpX");
        u.uWarpY = glGetUniformLocation(program, "uWarpY");
    };
    find(g_001a4c08.program, g_001a4c08.u);
    find(g_001a4c08.programArray, g_001a4c08.uArray);
    if (!g_001a4c08.fbo) glGenFramebuffers(1, &g_001a4c08.fbo);
    if (!g_001a4c08.vao) {
        GLint oldArray = 0, oldBuffer = 0;
        glGetIntegerv(GL_VERTEX_ARRAY_BINDING, &oldArray);
        glGetIntegerv(GL_ARRAY_BUFFER_BINDING, &oldBuffer);
        glGenVertexArrays(1, &g_001a4c08.vao);
        glGenBuffers(1, &g_001a4c08.vbo);
        glBindVertexArray(g_001a4c08.vao);
        glBindBuffer(GL_ARRAY_BUFFER, g_001a4c08.vbo);
        static const float kTriangle_00113000[6] = {-1, -1, 3, -1, -1, 3};
        glBufferData(GL_ARRAY_BUFFER, sizeof kTriangle_00113000, kTriangle_00113000, GL_STATIC_DRAW);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 2, GL_FLOAT, GL_FALSE, 0, nullptr);
        glBindVertexArray(oldArray);
        glBindBuffer(GL_ARRAY_BUFFER, oldBuffer);
    }
    return g_001a4c08.fbo != 0;
}

// 0015cd64
static VkShaderModule fn_0015cd64_createShaderModule(const uint32_t* code, size_t bytes) {
    VkShaderModuleCreateInfo info{VK_STRUCTURE_TYPE_SHADER_MODULE_CREATE_INFO};
    info.codeSize = bytes;
    info.pCode = code;
    VkShaderModule module = VK_NULL_HANDLE;
    return g_001a4d98.CreateShaderModule(g_0019a3d8.device, &info, nullptr, &module) ? VK_NULL_HANDLE : module;
}

// 0015cdc0
// Full-screen triangle: no vertex input, no depth, no blending, viewport and scissor set while recording.
static VkPipeline fn_0015cdc0_createPipeline(VkShaderModule vertex, VkShaderModule fragment) {
    VkPipelineShaderStageCreateInfo stages[2] = {{VK_STRUCTURE_TYPE_PIPELINE_SHADER_STAGE_CREATE_INFO},
                                                 {VK_STRUCTURE_TYPE_PIPELINE_SHADER_STAGE_CREATE_INFO}};
    stages[0].stage = VK_SHADER_STAGE_VERTEX_BIT;
    stages[0].module = vertex;
    stages[0].pName = "main";
    stages[1].stage = VK_SHADER_STAGE_FRAGMENT_BIT;
    stages[1].module = fragment;
    stages[1].pName = "main";
    VkPipelineVertexInputStateCreateInfo input{VK_STRUCTURE_TYPE_PIPELINE_VERTEX_INPUT_STATE_CREATE_INFO};
    VkPipelineInputAssemblyStateCreateInfo assembly{VK_STRUCTURE_TYPE_PIPELINE_INPUT_ASSEMBLY_STATE_CREATE_INFO};
    assembly.topology = VK_PRIMITIVE_TOPOLOGY_TRIANGLE_LIST;
    VkPipelineViewportStateCreateInfo viewport{VK_STRUCTURE_TYPE_PIPELINE_VIEWPORT_STATE_CREATE_INFO};
    viewport.viewportCount = 1;
    viewport.scissorCount = 1;
    VkPipelineRasterizationStateCreateInfo raster{VK_STRUCTURE_TYPE_PIPELINE_RASTERIZATION_STATE_CREATE_INFO};
    raster.lineWidth = 1.0f;
    VkPipelineMultisampleStateCreateInfo samples{VK_STRUCTURE_TYPE_PIPELINE_MULTISAMPLE_STATE_CREATE_INFO};
    samples.rasterizationSamples = VK_SAMPLE_COUNT_1_BIT;
    VkPipelineColorBlendAttachmentState attachment{};
    attachment.colorWriteMask = 0xf;
    VkPipelineColorBlendStateCreateInfo blend{VK_STRUCTURE_TYPE_PIPELINE_COLOR_BLEND_STATE_CREATE_INFO};
    blend.attachmentCount = 1;
    blend.pAttachments = &attachment;
    const VkDynamicState states[2] = {VK_DYNAMIC_STATE_VIEWPORT, VK_DYNAMIC_STATE_SCISSOR};
    VkPipelineDynamicStateCreateInfo dynamic{VK_STRUCTURE_TYPE_PIPELINE_DYNAMIC_STATE_CREATE_INFO};
    dynamic.dynamicStateCount = 2;
    dynamic.pDynamicStates = states;
    VkGraphicsPipelineCreateInfo info{VK_STRUCTURE_TYPE_GRAPHICS_PIPELINE_CREATE_INFO};
    info.stageCount = 2;
    info.pStages = stages;
    info.pVertexInputState = &input;
    info.pInputAssemblyState = &assembly;
    info.pViewportState = &viewport;
    info.pRasterizationState = &raster;
    info.pMultisampleState = &samples;
    info.pColorBlendState = &blend;
    info.pDynamicState = &dynamic;
    info.layout = g_001a4c08.layout;
    info.renderPass = g_001a4c08.renderPass;
    VkPipeline pipeline = VK_NULL_HANDLE;
    return g_001a4d98.CreateGraphicsPipelines(g_0019a3d8.device, VK_NULL_HANDLE, 1, &info, nullptr, &pipeline) ? VK_NULL_HANDLE : pipeline;
}

// Inlined twice. One view and one framebuffer per swapchain image.
static bool createTargets(const std::vector<VkImage>& images, std::vector<VkImageView>& views, std::vector<VkFramebuffer>& targets) {
    views.resize(images.size(), VK_NULL_HANDLE);
    targets.resize(images.size(), VK_NULL_HANDLE);
    for (size_t i = 0; i < images.size(); ++i) {
        VkImageViewCreateInfo view{VK_STRUCTURE_TYPE_IMAGE_VIEW_CREATE_INFO};
        view.image = images[i];
        view.viewType = VK_IMAGE_VIEW_TYPE_2D;
        view.format = static_cast<VkFormat>(g_001a4c08.format);
        view.subresourceRange = {VK_IMAGE_ASPECT_COLOR_BIT, 0, 1, 0, 1};
        if (g_001a4d98.CreateImageView(g_0019a3d8.device, &view, nullptr, &views[i])) return false;
        VkFramebufferCreateInfo target{VK_STRUCTURE_TYPE_FRAMEBUFFER_CREATE_INFO};
        target.renderPass = g_001a4c08.renderPass;
        target.attachmentCount = 1;
        target.pAttachments = &views[i];
        target.width = g_001a4c08.size.width;
        target.height = g_001a4c08.size.height;
        target.layers = 1;
        if (g_001a4d98.CreateFramebuffer(g_0019a3d8.device, &target, nullptr, &targets[i])) return false;
    }
    return true;
}

// 0015c3ac
// Prepares everything for the Vulkan version. After a failure the next call makes the sampler and all
// later objects again without destroying the first ones.
bool fn_0015c3ac_initWarpVulkan() {
    if (g_001a4c08.vkReady) return true;
    if (!fn_0015880c_initVulkanUpload()) return false;
    const VkDevice device = g_0019a3d8.device;
    if (!device) return false;
    if (!g_001a4c08.vkLoaded) {
        void* lib = dlopen("libvulkan.so", RTLD_NOW);
        if (!lib) return false;
        auto deviceProc = reinterpret_cast<PFN_vkGetDeviceProcAddr>(dlsym(lib, "vkGetDeviceProcAddr"));
        if (!deviceProc) return false;
#define LOAD(global, name) global = reinterpret_cast<PFN_##name>(deviceProc(device, #name))
        LOAD(g_001a4d98.CreateShaderModule, vkCreateShaderModule);
        LOAD(g_001a4d98.DestroyShaderModule, vkDestroyShaderModule);
        LOAD(g_001a4d98.CreateSampler, vkCreateSampler);
        LOAD(g_001a4d98.DestroySampler, vkDestroySampler);
        LOAD(g_001a4d98.CreateDescriptorSetLayout, vkCreateDescriptorSetLayout);
        LOAD(g_001a4d98.DestroyDescriptorSetLayout, vkDestroyDescriptorSetLayout);
        LOAD(g_001a4d98.CreateDescriptorPool, vkCreateDescriptorPool);
        LOAD(g_001a4d98.DestroyDescriptorPool, vkDestroyDescriptorPool);
        LOAD(g_001a4d98.ResetDescriptorPool, vkResetDescriptorPool);
        LOAD(g_001a4d98.AllocateDescriptorSets, vkAllocateDescriptorSets);
        LOAD(g_001a4d98.UpdateDescriptorSets, vkUpdateDescriptorSets);
        LOAD(g_001a4d98.CreatePipelineLayout, vkCreatePipelineLayout);
        LOAD(g_001a4d98.DestroyPipelineLayout, vkDestroyPipelineLayout);
        LOAD(g_001a4d98.CreateRenderPass, vkCreateRenderPass);
        LOAD(g_001a4d98.DestroyRenderPass, vkDestroyRenderPass);
        LOAD(g_001a4d98.CreateGraphicsPipelines, vkCreateGraphicsPipelines);
        LOAD(g_001a4d98.DestroyPipeline, vkDestroyPipeline);
        LOAD(g_001a4d98.CreateImageView, vkCreateImageView);
        LOAD(g_001a4d98.DestroyImageView, vkDestroyImageView);
        LOAD(g_001a4d98.CreateFramebuffer, vkCreateFramebuffer);
        LOAD(g_001a4d98.DestroyFramebuffer, vkDestroyFramebuffer);
        LOAD(g_001a4d98.CmdBeginRenderPass, vkCmdBeginRenderPass);
        LOAD(g_001a4d98.CmdEndRenderPass, vkCmdEndRenderPass);
        LOAD(g_001a4d98.CmdBindPipeline, vkCmdBindPipeline);
        LOAD(g_001a4d98.CmdBindDescriptorSets, vkCmdBindDescriptorSets);
        LOAD(g_001a4d98.CmdPushConstants, vkCmdPushConstants);
        LOAD(g_001a4d98.CmdSetViewport, vkCmdSetViewport);
        LOAD(g_001a4d98.CmdSetScissor, vkCmdSetScissor);
        LOAD(g_001a4d98.CmdDraw, vkCmdDraw);
        LOAD(g_001a4d98.DeviceWaitIdle, vkDeviceWaitIdle);
#undef LOAD
        if (!g_001a4d98.CreateShaderModule || !g_001a4d98.CreateGraphicsPipelines || !g_001a4d98.CmdDraw) return false;
        g_001a4c08.vkLoaded = true;
    }
    if (!g_001a4c08.cmd) {
        VkCommandBufferAllocateInfo command{VK_STRUCTURE_TYPE_COMMAND_BUFFER_ALLOCATE_INFO};
        command.commandPool = g_0019a3d8.commandPool;
        command.commandBufferCount = 1;
        if (vk().AllocateCommandBuffers(device, &command, &g_001a4c08.cmd)) return false;
    }
    if (!g_001a4c08.fence) {
        VkFenceCreateInfo fence{VK_STRUCTURE_TYPE_FENCE_CREATE_INFO};
        if (vk().CreateFence(device, &fence, nullptr, &g_001a4c08.fence)) return false;
    }
    VkSamplerCreateInfo sampler{VK_STRUCTURE_TYPE_SAMPLER_CREATE_INFO};
    sampler.magFilter = VK_FILTER_LINEAR;
    sampler.minFilter = VK_FILTER_LINEAR;
    sampler.addressModeU = sampler.addressModeV = sampler.addressModeW = VK_SAMPLER_ADDRESS_MODE_CLAMP_TO_EDGE;
    if (g_001a4d98.CreateSampler(device, &sampler, nullptr, &g_001a4c08.sampler)) return false;
    VkDescriptorSetLayoutBinding binding{0, VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER, 1, VK_SHADER_STAGE_FRAGMENT_BIT, nullptr};
    VkDescriptorSetLayoutCreateInfo setLayout{VK_STRUCTURE_TYPE_DESCRIPTOR_SET_LAYOUT_CREATE_INFO};
    setLayout.bindingCount = 1;
    setLayout.pBindings = &binding;
    if (g_001a4d98.CreateDescriptorSetLayout(device, &setLayout, nullptr, &g_001a4c08.setLayout)) return false;
    VkDescriptorPoolSize poolSize{VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER, 64};
    VkDescriptorPoolCreateInfo pool{VK_STRUCTURE_TYPE_DESCRIPTOR_POOL_CREATE_INFO};
    pool.maxSets = 64;
    pool.poolSizeCount = 1;
    pool.pPoolSizes = &poolSize;
    if (g_001a4d98.CreateDescriptorPool(device, &pool, nullptr, &g_001a4c08.pool)) return false;
    VkPushConstantRange constants{VK_SHADER_STAGE_FRAGMENT_BIT, 0, 0x50};  // the five vec4 of the shader
    VkPipelineLayoutCreateInfo layout{VK_STRUCTURE_TYPE_PIPELINE_LAYOUT_CREATE_INFO};
    layout.setLayoutCount = 1;
    layout.pSetLayouts = &g_001a4c08.setLayout;
    layout.pushConstantRangeCount = 1;
    layout.pPushConstantRanges = &constants;
    if (g_001a4d98.CreatePipelineLayout(device, &layout, nullptr, &g_001a4c08.layout)) return false;

    VkAttachmentDescription colour{};
    colour.format = static_cast<VkFormat>(g_001a4c08.format);
    colour.samples = VK_SAMPLE_COUNT_1_BIT;
    colour.loadOp = VK_ATTACHMENT_LOAD_OP_DONT_CARE;
    colour.storeOp = VK_ATTACHMENT_STORE_OP_STORE;
    colour.stencilLoadOp = VK_ATTACHMENT_LOAD_OP_DONT_CARE;
    colour.stencilStoreOp = VK_ATTACHMENT_STORE_OP_DONT_CARE;
    colour.finalLayout = VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL;
    VkAttachmentReference reference{0, VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL};
    VkSubpassDescription subpass{};
    subpass.colorAttachmentCount = 1;
    subpass.pColorAttachments = &reference;
    VkRenderPassCreateInfo pass{VK_STRUCTURE_TYPE_RENDER_PASS_CREATE_INFO};
    pass.attachmentCount = 1;
    pass.pAttachments = &colour;
    pass.subpassCount = 1;
    pass.pSubpasses = &subpass;
    if (g_001a4d98.CreateRenderPass(device, &pass, nullptr, &g_001a4c08.renderPass)) return false;

    VkShaderModule vertex = fn_0015cd64_createShaderModule(kWarpVertexSpirv_00113030, sizeof kWarpVertexSpirv_00113030);
    VkShaderModule flat = fn_0015cd64_createShaderModule(kWarpFragment2DSpirv_001133c8, sizeof kWarpFragment2DSpirv_001133c8);
    VkShaderModule array = fn_0015cd64_createShaderModule(kWarpFragmentArraySpirv_001140e0, sizeof kWarpFragmentArraySpirv_001140e0);
    const bool modules = vertex && flat && array;
    if (modules) {
        g_001a4c08.pipeline = fn_0015cdc0_createPipeline(vertex, flat);
        g_001a4c08.pipelineArray = fn_0015cdc0_createPipeline(vertex, array);
    }
    if (vertex) g_001a4d98.DestroyShaderModule(device, vertex, nullptr);
    if (flat) g_001a4d98.DestroyShaderModule(device, flat, nullptr);
    if (array) g_001a4d98.DestroyShaderModule(device, array, nullptr);
    if (!modules || !g_001a4c08.pipeline || !g_001a4c08.pipelineArray) return false;
    if (!createTargets(g_001a4c08.vk[0], g_001a4c08.views[0], g_001a4c08.framebuffers[0])) return false;
    if (!createTargets(g_001a4c08.vk[1], g_001a4c08.views[1], g_001a4c08.framebuffers[1])) return false;
    g_001a4c08.vkReady = true;
    return true;
}
