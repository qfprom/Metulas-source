// 0014735c .. 00147b74: extension functions. They are not exported; the game gets them from xrGetInstanceProcAddr.
// Ghidra made no functions of most of them, they come from the disassembly.
#include "types.h"

// 0014735c
extern "C" XrResult fn_0014735c_xrGetOpenGLESGraphicsRequirementsKHR(XrInstance, XrSystemId, XrGraphicsRequirementsOpenGLESKHR* requirements) {
    requirements->minApiVersionSupported = XR_MAKE_VERSION(3, 0, 0);
    requirements->maxApiVersionSupported = XR_MAKE_VERSION(3, 2, 0);
    return XR_SUCCESS;
}

// 00147370
extern "C" XrResult fn_00147370_xrGetVulkanGraphicsRequirementsKHR(XrInstance, XrSystemId, XrGraphicsRequirementsVulkanKHR* requirements) {
    requirements->minApiVersionSupported = XR_MAKE_VERSION(1, 0, 0);
    requirements->maxApiVersionSupported = XR_MAKE_VERSION(1, 3, 0);
    return XR_SUCCESS;
}

// 00147384: the same code once more
extern "C" XrResult fn_00147384_xrGetVulkanGraphicsRequirements2KHR(XrInstance, XrSystemId, XrGraphicsRequirementsVulkanKHR* requirements) {
    requirements->minApiVersionSupported = XR_MAKE_VERSION(1, 0, 0);
    requirements->maxApiVersionSupported = XR_MAKE_VERSION(1, 3, 0);
    return XR_SUCCESS;
}

// Inlined: the count includes the closing zero. bufferCountOutput is not checked for null.
static XrResult giveText(const std::string& text, uint32_t capacity, uint32_t* count, char* buffer) {
    *count = static_cast<uint32_t>(text.size() + 1);
    if (capacity == 0) return XR_SUCCESS;
    if (capacity < text.size() + 1) return XR_ERROR_SIZE_INSUFFICIENT;
    memcpy(buffer, text.c_str(), text.size() + 1);
    return XR_SUCCESS;
}

// 00147398
extern "C" XrResult fn_00147398_xrGetVulkanInstanceExtensionsKHR(XrInstance, XrSystemId, uint32_t capacity, uint32_t* count, char* buffer) {
    return giveText("VK_KHR_surface VK_KHR_android_surface", capacity, count, buffer);
}

// 00147420
extern "C" XrResult fn_00147420_xrGetVulkanDeviceExtensionsKHR(XrInstance, XrSystemId, uint32_t capacity, uint32_t* count, char* buffer) {
    return giveText("VK_KHR_swapchain", capacity, count, buffer);
}

// Inlined twice: the first physical device. VK_INCOMPLETE counts as success.
static XrResult firstDevice(VkInstance vkInstance, VkPhysicalDevice* vkPhysicalDevice) {
    uint32_t count = 1;
    const VkResult result = vkEnumeratePhysicalDevices(vkInstance, &count, vkPhysicalDevice);
    return count != 0 && result >= 0 ? XR_SUCCESS : XR_ERROR_RUNTIME_FAILURE;
}

// 00147460
extern "C" XrResult fn_00147460_xrGetVulkanGraphicsDeviceKHR(XrInstance, XrSystemId, VkInstance vkInstance, VkPhysicalDevice* vkPhysicalDevice) {
    return firstDevice(vkInstance, vkPhysicalDevice);
}

// 001474a8
extern "C" XrResult fn_001474a8_xrGetVulkanGraphicsDevice2KHR(XrInstance, const XrVulkanGraphicsDeviceGetInfoKHR* getInfo, VkPhysicalDevice* vkPhysicalDevice) {
    return firstDevice(getInfo->vulkanInstance, vkPhysicalDevice);
}

// 001474ec: vkCreateInstance with the two surface extensions added. A Vulkan error is only in *vulkanResult.
extern "C" XrResult fn_001474ec_xrCreateVulkanInstanceKHR(XrInstance, const XrVulkanInstanceCreateInfoKHR* createInfo,
                                                          VkInstance* vulkanInstance, VkResult* vulkanResult) {
    static const char* const kExtra[] = {"VK_KHR_surface", "VK_KHR_android_surface"};
    VkInstanceCreateInfo info = *createInfo->vulkanCreateInfo;
    std::vector<const char*> names;
    fn_001475ec_mergeExtensions(names, info.ppEnabledExtensionNames, info.enabledExtensionCount, kExtra, 2);
    info.ppEnabledExtensionNames = names.data();
    info.enabledExtensionCount = static_cast<uint32_t>(names.size());
    auto create = reinterpret_cast<PFN_vkCreateInstance>(createInfo->pfnGetInstanceProcAddr(VK_NULL_HANDLE, "vkCreateInstance"));
    *vulkanResult = create ? create(&info, createInfo->vulkanAllocator, vulkanInstance) : VK_ERROR_INITIALIZATION_FAILED;
    return XR_SUCCESS;
}

// 001475ec: out = names, then every extra name that is not there yet.
void fn_001475ec_mergeExtensions(std::vector<const char*>& out, const char* const* names, uint32_t count,
                                 const char* const* extra, size_t extraCount) {
    out.assign(names, names + count);
    for (size_t i = 0; i < extraCount; i++) {
        bool found = false;
        for (const char* name : out) found |= strcmp(name, extra[i]) == 0;
        if (!found) out.push_back(extra[i]);
    }
}

// 001477f0: calls the linked vkCreateDevice, not createInfo->pfnGetInstanceProcAddr.
extern "C" XrResult fn_001477f0_xrCreateVulkanDeviceKHR(XrInstance, const XrVulkanDeviceCreateInfoKHR* createInfo,
                                                        VkDevice* vulkanDevice, VkResult* vulkanResult) {
    static const char* const kExtra[] = {"VK_KHR_swapchain"};
    VkDeviceCreateInfo info = *createInfo->vulkanCreateInfo;
    std::vector<const char*> names;
    fn_001475ec_mergeExtensions(names, info.ppEnabledExtensionNames, info.enabledExtensionCount, kExtra, 1);
    info.ppEnabledExtensionNames = names.data();
    info.enabledExtensionCount = static_cast<uint32_t>(names.size());
    *vulkanResult = vkCreateDevice(createInfo->vulkanPhysicalDevice, &info, createInfo->vulkanAllocator, vulkanDevice);
    return XR_SUCCESS;
}

// 001478d8
extern "C" XrResult fn_001478d8_xrSetAndroidApplicationThreadKHR(XrSession, XrAndroidThreadTypeKHR, uint32_t) { return XR_SUCCESS; }

// 001478e0: XrTime is CLOCK_MONOTONIC in nanoseconds.
extern "C" XrResult fn_001478e0_xrConvertTimespecTimeToTimeKHR(XrInstance, const timespec* timespecTime, XrTime* time) {
    *time = timespecTime->tv_sec * 1000000000LL + timespecTime->tv_nsec;
    return XR_SUCCESS;
}

// 001478fc
extern "C" XrResult fn_001478fc_xrConvertTimeToTimespecTimeKHR(XrInstance, XrTime time, timespec* timespecTime) {
    timespecTime->tv_sec = time / 1000000000;
    timespecTime->tv_nsec = time % 1000000000;
    return XR_SUCCESS;
}

// 00147930: no part of the picture is hidden.
extern "C" XrResult fn_00147930_xrGetVisibilityMaskKHR(XrSession, XrViewConfigurationType, uint32_t, XrVisibilityMaskTypeKHR,
                                                       XrVisibilityMaskKHR* visibilityMask) {
    visibilityMask->indexCountOutput = 0;
    visibilityMask->vertexCountOutput = 0;
    return XR_SUCCESS;
}

// 00147940
extern "C" XrResult fn_00147940_xrPerfSettingsSetPerformanceLevelEXT(XrSession, XrPerfSettingsDomainEXT, XrPerfSettingsLevelEXT) { return XR_SUCCESS; }

// 00147948: one rate, that of the phone's screen
extern "C" XrResult fn_00147948_xrEnumerateDisplayRefreshRatesFB(XrSession, uint32_t capacity, uint32_t* count, float* rates) {
    std::lock_guard<std::mutex> guard(g_0017c4a8_screen.mutex);
    if (!count) return XR_ERROR_VALIDATION_FAILURE;
    *count = 1;
    if (capacity != 0) rates[0] = g_0017c4a8_screen.refreshRate;
    return XR_SUCCESS;
}

// 001479b8
extern "C" XrResult fn_001479b8_xrGetDisplayRefreshRateFB(XrSession, float* rate) {
    std::lock_guard<std::mutex> guard(g_0017c4a8_screen.mutex);
    *rate = g_0017c4a8_screen.refreshRate;
    return XR_SUCCESS;
}

// 001479f8: accepted and ignored
extern "C" XrResult fn_001479f8_xrRequestDisplayRefreshRateFB(XrSession, float) { return XR_SUCCESS; }

// 00147a00
extern "C" XrResult fn_00147a00_xrEnumerateColorSpacesFB(XrSession, uint32_t capacity, uint32_t* count, XrColorSpaceFB* colorSpaces) {
    if (!count) return XR_ERROR_VALIDATION_FAILURE;
    *count = 2;
    if (capacity == 0) return XR_SUCCESS;
    if (capacity == 1) return XR_ERROR_SIZE_INSUFFICIENT;
    colorSpaces[0] = XR_COLOR_SPACE_REC709_FB;      // 2
    colorSpaces[1] = XR_COLOR_SPACE_UNMANAGED_FB;   // 0
    return XR_SUCCESS;
}

// 00147a40, 00147a48: accepted and ignored
extern "C" XrResult fn_00147a40_xrSetColorSpaceFB(XrSession, XrColorSpaceFB) { return XR_SUCCESS; }
extern "C" XrResult fn_00147a48_xrUpdateSwapchainFB(XrSwapchain, const XrSwapchainStateBaseHeaderFB*) { return XR_SUCCESS; }

// 00147a50: answers success but leaves *state as it was.
extern "C" XrResult fn_00147a50_xrGetSwapchainStateFB(XrSwapchain, XrSwapchainStateBaseHeaderFB*) { return XR_SUCCESS; }

// 00147a58: a foveation profile is an int with 0 that nothing reads.
extern "C" XrResult fn_00147a58_xrCreateFoveationProfileFB(XrSession, const XrFoveationProfileCreateInfoFB*, XrFoveationProfileFB* profile) {
    *profile = reinterpret_cast<XrFoveationProfileFB>(new int(0));
    return XR_SUCCESS;
}

// 00147a8c
extern "C" XrResult fn_00147a8c_xrDestroyFoveationProfileFB(XrFoveationProfileFB profile) {
    delete reinterpret_cast<int*>(profile);
    return XR_SUCCESS;
}

// 00147aa8: one xrLocateSpace after the other. Their results are dropped and velocities in locations->next are not filled.
extern "C" XrResult fn_00147aa8_xrLocateSpaces(XrSession, const XrSpacesLocateInfo* locateInfo, XrSpaceLocations* locations) {
    if (locations->locationCount != locateInfo->spaceCount) return XR_ERROR_VALIDATION_FAILURE;
    for (uint32_t i = 0; i < locateInfo->spaceCount; i++) {
        XrSpaceLocation location{XR_TYPE_SPACE_LOCATION};
        xrLocateSpace(locateInfo->spaces[i], locateInfo->baseSpace, locateInfo->time, &location);
        locations->locations[i].locationFlags = location.locationFlags;
        locations->locations[i].pose = location.pose;
    }
    return XR_SUCCESS;
}
