// xrEndFrame, stage 00142260..001439b0: Vulkan surface, swapchain, render pass and pipeline.
// "vkChain" and "vkPipe" are the names of the original functions (from their log lines, with source line numbers).
#include "types.h"

// @00142f38..001432f4: render pass and pipeline for the format g_0017c718_vk.format
static bool fn_00142f38_vkPipe() {
    VkDevice device = g_0017c6e0_session->vkDevice;
    if (g_0017c718_vk.pipeline) vkDestroyPipeline(device, g_0017c718_vk.pipeline, nullptr);
    if (g_0017c718_vk.renderPass) vkDestroyRenderPass(device, g_0017c718_vk.renderPass, nullptr);
    g_0017c718_vk.pipeline = VK_NULL_HANDLE;
    g_0017c718_vk.renderPass = VK_NULL_HANDLE;

    VkAttachmentDescription attachment{};
    attachment.format = g_0017c718_vk.format;
    attachment.samples = VK_SAMPLE_COUNT_1_BIT;
    attachment.loadOp = VK_ATTACHMENT_LOAD_OP_CLEAR;
    attachment.storeOp = VK_ATTACHMENT_STORE_OP_STORE;
    attachment.stencilLoadOp = VK_ATTACHMENT_LOAD_OP_DONT_CARE;
    attachment.stencilStoreOp = VK_ATTACHMENT_STORE_OP_DONT_CARE;
    attachment.initialLayout = VK_IMAGE_LAYOUT_UNDEFINED;
    attachment.finalLayout = VK_IMAGE_LAYOUT_PRESENT_SRC_KHR;
    VkAttachmentReference color{0, VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL};
    VkSubpassDescription subpass{};
    subpass.pipelineBindPoint = VK_PIPELINE_BIND_POINT_GRAPHICS;
    subpass.colorAttachmentCount = 1;
    subpass.pColorAttachments = &color;
    VkSubpassDependency dependency{VK_SUBPASS_EXTERNAL, 0,
                                   VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT, VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT,
                                   0, VK_ACCESS_COLOR_ATTACHMENT_WRITE_BIT, 0};
    VkRenderPassCreateInfo pass{VK_STRUCTURE_TYPE_RENDER_PASS_CREATE_INFO};
    pass.attachmentCount = 1;
    pass.pAttachments = &attachment;
    pass.subpassCount = 1;
    pass.pSubpasses = &subpass;
    pass.dependencyCount = 1;
    pass.pDependencies = &dependency;
    VK_CHECK("vkPipe", 184, vkCreateRenderPass(device, &pass, nullptr, &g_0017c718_vk.renderPass));

    // 00143044
    VkShaderModule modules[2];
    VkPipelineShaderStageCreateInfo stages[2]{};
    VkShaderModuleCreateInfo code{VK_STRUCTURE_TYPE_SHADER_MODULE_CREATE_INFO};
    code.codeSize = sizeof(g_001247c4_vertex);
    code.pCode = g_001247c4_vertex;
    VK_CHECK("vkPipe", 188, vkCreateShaderModule(device, &code, nullptr, &modules[0]));
    stages[0].sType = VK_STRUCTURE_TYPE_PIPELINE_SHADER_STAGE_CREATE_INFO;
    stages[0].stage = VK_SHADER_STAGE_VERTEX_BIT;
    stages[0].module = modules[0];
    stages[0].pName = "main";
    code.codeSize = sizeof(g_001222fc_fragment);
    code.pCode = g_001222fc_fragment;
    VK_CHECK("vkPipe", 188, vkCreateShaderModule(device, &code, nullptr, &modules[1]));   // leaks modules[0]
    stages[1].sType = VK_STRUCTURE_TYPE_PIPELINE_SHADER_STAGE_CREATE_INFO;
    stages[1].stage = VK_SHADER_STAGE_FRAGMENT_BIT;
    stages[1].module = modules[1];
    stages[1].pName = "main";

    // 00143108
    VkPipelineVertexInputStateCreateInfo vertex{VK_STRUCTURE_TYPE_PIPELINE_VERTEX_INPUT_STATE_CREATE_INFO};
    VkPipelineInputAssemblyStateCreateInfo assembly{VK_STRUCTURE_TYPE_PIPELINE_INPUT_ASSEMBLY_STATE_CREATE_INFO};
    assembly.topology = VK_PRIMITIVE_TOPOLOGY_TRIANGLE_LIST;
    VkPipelineViewportStateCreateInfo viewport{VK_STRUCTURE_TYPE_PIPELINE_VIEWPORT_STATE_CREATE_INFO};
    viewport.viewportCount = 1;
    viewport.scissorCount = 1;
    VkPipelineRasterizationStateCreateInfo raster{VK_STRUCTURE_TYPE_PIPELINE_RASTERIZATION_STATE_CREATE_INFO};
    raster.lineWidth = 1.0f;                         // fill, no culling
    VkPipelineMultisampleStateCreateInfo samples{VK_STRUCTURE_TYPE_PIPELINE_MULTISAMPLE_STATE_CREATE_INFO};
    samples.rasterizationSamples = VK_SAMPLE_COUNT_1_BIT;
    VkPipelineColorBlendAttachmentState blend{VK_TRUE,
        VK_BLEND_FACTOR_ONE, VK_BLEND_FACTOR_ONE_MINUS_SRC_ALPHA, VK_BLEND_OP_ADD,
        VK_BLEND_FACTOR_ONE, VK_BLEND_FACTOR_ONE_MINUS_SRC_ALPHA, VK_BLEND_OP_ADD, 15};
    VkPipelineColorBlendStateCreateInfo blending{VK_STRUCTURE_TYPE_PIPELINE_COLOR_BLEND_STATE_CREATE_INFO};
    blending.attachmentCount = 1;
    blending.pAttachments = &blend;
    VkDynamicState dynamicStates[2] = {VK_DYNAMIC_STATE_VIEWPORT, VK_DYNAMIC_STATE_SCISSOR};
    VkPipelineDynamicStateCreateInfo dynamic{VK_STRUCTURE_TYPE_PIPELINE_DYNAMIC_STATE_CREATE_INFO};
    dynamic.dynamicStateCount = 2;
    dynamic.pDynamicStates = dynamicStates;
    VkGraphicsPipelineCreateInfo pipeline{VK_STRUCTURE_TYPE_GRAPHICS_PIPELINE_CREATE_INFO};
    pipeline.stageCount = 2;
    pipeline.pStages = stages;
    pipeline.pVertexInputState = &vertex;
    pipeline.pInputAssemblyState = &assembly;
    pipeline.pViewportState = &viewport;
    pipeline.pRasterizationState = &raster;
    pipeline.pMultisampleState = &samples;
    pipeline.pColorBlendState = &blending;
    pipeline.pDynamicState = &dynamic;
    pipeline.layout = g_0017c718_vk.pipelineLayout;
    pipeline.renderPass = g_0017c718_vk.renderPass;
    VkResult result = vkCreateGraphicsPipelines(device, VK_NULL_HANDLE, 1, &pipeline, nullptr, &g_0017c718_vk.pipeline);
    vkDestroyShaderModule(device, modules[0], nullptr);
    vkDestroyShaderModule(device, modules[1], nullptr);
    VK_CHECK("vkPipe", 203, result);
    return true;
}

// 00142260..001439b0
bool fn_00142260_vkChain() {
    Session*& session = g_0017c6e0_session;
    VkDevice device = session->vkDevice;

    // 0014260c. When "cannot show" is logged g_0017c718_vk.surface stays set, so a later call skips this check.
    if (!g_0017c718_vk.surface) {
        VkAndroidSurfaceCreateInfoKHR info{VK_STRUCTURE_TYPE_ANDROID_SURFACE_CREATE_INFO_KHR};
        info.window = g_0017c8a0_window;
        VK_CHECK("vkChain", 210, vkCreateAndroidSurfaceKHR(session->vkInstance, &info, nullptr, &g_0017c718_vk.surface));
        VkBool32 supported = VK_FALSE;
        vkGetPhysicalDeviceSurfaceSupportKHR(session->vkPhysicalDevice, session->queueFamily, g_0017c718_vk.surface, &supported);
        if (!supported) {
            LOGE("this queue cannot show pictures");
            return false;
        }
    }

    // 00142274
    VkSurfaceCapabilitiesKHR caps;
    VK_CHECK("vkChain", 214, vkGetPhysicalDeviceSurfaceCapabilitiesKHR(session->vkPhysicalDevice, g_0017c718_vk.surface, &caps));
    uint32_t count = 0;
    vkGetPhysicalDeviceSurfaceFormatsKHR(session->vkPhysicalDevice, g_0017c718_vk.surface, &count, nullptr);
    std::vector<VkSurfaceFormatKHR> formats(count);
    vkGetPhysicalDeviceSurfaceFormatsKHR(session->vkPhysicalDevice, g_0017c718_vk.surface, &count, formats.data());
    if (!count) return false;                        // without a message
    VkSurfaceFormatKHR format = formats[0];
    for (const VkSurfaceFormatKHR& f : formats)
        if (f.format == VK_FORMAT_B8G8R8A8_UNORM || f.format == VK_FORMAT_R8G8B8A8_UNORM) { format = f; break; }

    // 00142c40
    vkGetPhysicalDeviceSurfacePresentModesKHR(session->vkPhysicalDevice, g_0017c718_vk.surface, &count, nullptr);
    std::vector<VkPresentModeKHR> modes(count);
    vkGetPhysicalDeviceSurfacePresentModesKHR(session->vkPhysicalDevice, g_0017c718_vk.surface, &count, modes.data());
    VkPresentModeKHR mode = VK_PRESENT_MODE_FIFO_KHR;
    for (VkPresentModeKHR m : modes)
        if (m == VK_PRESENT_MODE_MAILBOX_KHR) mode = m;

    // 00142db0
    VkSwapchainCreateInfoKHR info{VK_STRUCTURE_TYPE_SWAPCHAIN_CREATE_INFO_KHR};
    info.surface = g_0017c718_vk.surface;
    info.minImageCount = caps.minImageCount + 1 <= 3 ? 3 : caps.minImageCount + 1;
    if (caps.maxImageCount && caps.maxImageCount < info.minImageCount) info.minImageCount = caps.maxImageCount;
    info.imageFormat = format.format;
    info.imageColorSpace = format.colorSpace;
    info.imageExtent = caps.currentExtent;
    if (caps.currentExtent.width == 0xffffffffu)
        info.imageExtent = {(uint32_t)ANativeWindow_getWidth(g_0017c8a0_window), (uint32_t)ANativeWindow_getHeight(g_0017c8a0_window)};
    info.imageArrayLayers = 1;
    info.imageUsage = VK_IMAGE_USAGE_COLOR_ATTACHMENT_BIT;
    info.preTransform = caps.supportedTransforms & VK_SURFACE_TRANSFORM_IDENTITY_BIT_KHR ? VK_SURFACE_TRANSFORM_IDENTITY_BIT_KHR
                                                                                         : caps.currentTransform;
    info.compositeAlpha = caps.supportedCompositeAlpha & VK_COMPOSITE_ALPHA_OPAQUE_BIT_KHR ? VK_COMPOSITE_ALPHA_OPAQUE_BIT_KHR
                                                                                            : VK_COMPOSITE_ALPHA_INHERIT_BIT_KHR;
    info.presentMode = mode;
    info.clipped = VK_TRUE;
    VK_CHECK("vkChain", 228, vkCreateSwapchainKHR(device, &info, nullptr, &g_0017c718_vk.swapchain));

    // From here on a failure leaves g_0017c718_vk.swapchain set. xrEndFrame then goes on with the half made chain in the next
    // frame: no pipeline, or too few framebuffers (it reads past the end of the vector).
    g_0017c718_vk.extent = info.imageExtent;
    if (g_0017c718_vk.format != format.format) {
        g_0017c718_vk.format = format.format;                  // stored before vkPipe: after a failure the same format is not tried again
        if (!fn_00142f38_vkPipe()) return false;
    }

    // 00142ec0
    vkGetSwapchainImagesKHR(device, g_0017c718_vk.swapchain, &count, nullptr);
    std::vector<VkImage> images(count);
    vkGetSwapchainImagesKHR(device, g_0017c718_vk.swapchain, &count, images.data());
    for (VkImage image : images) {
        VkImageViewCreateInfo view{VK_STRUCTURE_TYPE_IMAGE_VIEW_CREATE_INFO};
        view.image = image;
        view.viewType = VK_IMAGE_VIEW_TYPE_2D;
        view.format = g_0017c718_vk.format;
        view.subresourceRange = {VK_IMAGE_ASPECT_COLOR_BIT, 0, 1, 0, 1};
        VkImageView newView;
        VK_CHECK("vkChain", 234, vkCreateImageView(device, &view, nullptr, &newView));
        g_0017c718_vk.views.push_back(newView);

        VkFramebufferCreateInfo frame{VK_STRUCTURE_TYPE_FRAMEBUFFER_CREATE_INFO};
        frame.renderPass = g_0017c718_vk.renderPass;
        frame.attachmentCount = 1;
        frame.pAttachments = &g_0017c718_vk.views.back();
        frame.width = g_0017c718_vk.extent.width;
        frame.height = g_0017c718_vk.extent.height;
        frame.layers = 1;
        VkFramebuffer newFrame;
        VK_CHECK("vkChain", 236, vkCreateFramebuffer(device, &frame, nullptr, &newFrame));
        g_0017c718_vk.framebuffers.push_back(newFrame);

        VkSemaphoreCreateInfo semaphore{VK_STRUCTURE_TYPE_SEMAPHORE_CREATE_INFO};
        VkSemaphore newSemaphore;
        VK_CHECK("vkChain", 237, vkCreateSemaphore(device, &semaphore, nullptr, &newSemaphore));
        g_0017c718_vk.rendered.push_back(newSemaphore);
    }
    g_0017c718_vk.stale = false;
    LOGI("screen %ux%u, %u pictures, mode %d", g_0017c718_vk.extent.width, g_0017c718_vk.extent.height, count, mode);
    return true;
}
