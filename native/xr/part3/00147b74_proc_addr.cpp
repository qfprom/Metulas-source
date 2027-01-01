// 00147b74: every OpenXR function that a game can ask for.
// (00148af8 .. 00149ba0 are std::pair constructors, one per length of name; 00149c44 is the constructor of the map.)
#include "types.h"

// 0014735c_extensions.cpp
extern "C" XrResult fn_0014735c_xrGetOpenGLESGraphicsRequirementsKHR(XrInstance, XrSystemId, XrGraphicsRequirementsOpenGLESKHR* requirements);
extern "C" XrResult fn_00147370_xrGetVulkanGraphicsRequirementsKHR(XrInstance, XrSystemId, XrGraphicsRequirementsVulkanKHR* requirements);
extern "C" XrResult fn_00147384_xrGetVulkanGraphicsRequirements2KHR(XrInstance, XrSystemId, XrGraphicsRequirementsVulkanKHR* requirements);
extern "C" XrResult fn_00147398_xrGetVulkanInstanceExtensionsKHR(XrInstance, XrSystemId, uint32_t capacity, uint32_t* count, char* buffer);
extern "C" XrResult fn_00147420_xrGetVulkanDeviceExtensionsKHR(XrInstance, XrSystemId, uint32_t capacity, uint32_t* count, char* buffer);
extern "C" XrResult fn_00147460_xrGetVulkanGraphicsDeviceKHR(XrInstance, XrSystemId, VkInstance vkInstance, VkPhysicalDevice* vkPhysicalDevice);
extern "C" XrResult fn_001474a8_xrGetVulkanGraphicsDevice2KHR(XrInstance, const XrVulkanGraphicsDeviceGetInfoKHR* getInfo, VkPhysicalDevice* vkPhysicalDevice);
extern "C" XrResult fn_001474ec_xrCreateVulkanInstanceKHR(XrInstance, const XrVulkanInstanceCreateInfoKHR* createInfo, VkInstance* vulkanInstance, VkResult* vulkanResult);
extern "C" XrResult fn_001477f0_xrCreateVulkanDeviceKHR(XrInstance, const XrVulkanDeviceCreateInfoKHR* createInfo, VkDevice* vulkanDevice, VkResult* vulkanResult);
extern "C" XrResult fn_001478d8_xrSetAndroidApplicationThreadKHR(XrSession, XrAndroidThreadTypeKHR, uint32_t);
extern "C" XrResult fn_001478e0_xrConvertTimespecTimeToTimeKHR(XrInstance, const timespec* timespecTime, XrTime* time);
extern "C" XrResult fn_001478fc_xrConvertTimeToTimespecTimeKHR(XrInstance, XrTime time, timespec* timespecTime);
extern "C" XrResult fn_00147930_xrGetVisibilityMaskKHR(XrSession, XrViewConfigurationType, uint32_t, XrVisibilityMaskTypeKHR, XrVisibilityMaskKHR* visibilityMask);
extern "C" XrResult fn_00147940_xrPerfSettingsSetPerformanceLevelEXT(XrSession, XrPerfSettingsDomainEXT, XrPerfSettingsLevelEXT);
extern "C" XrResult fn_00147948_xrEnumerateDisplayRefreshRatesFB(XrSession, uint32_t capacity, uint32_t* count, float* rates);
extern "C" XrResult fn_001479b8_xrGetDisplayRefreshRateFB(XrSession, float* rate);
extern "C" XrResult fn_001479f8_xrRequestDisplayRefreshRateFB(XrSession, float);
extern "C" XrResult fn_00147a00_xrEnumerateColorSpacesFB(XrSession, uint32_t capacity, uint32_t* count, XrColorSpaceFB* colorSpaces);
extern "C" XrResult fn_00147a40_xrSetColorSpaceFB(XrSession, XrColorSpaceFB);
extern "C" XrResult fn_00147a48_xrUpdateSwapchainFB(XrSwapchain, const XrSwapchainStateBaseHeaderFB*);
extern "C" XrResult fn_00147a50_xrGetSwapchainStateFB(XrSwapchain, XrSwapchainStateBaseHeaderFB*);
extern "C" XrResult fn_00147a58_xrCreateFoveationProfileFB(XrSession, const XrFoveationProfileCreateInfoFB*, XrFoveationProfileFB* profile);
extern "C" XrResult fn_00147a8c_xrDestroyFoveationProfileFB(XrFoveationProfileFB profile);
extern "C" XrResult fn_00147aa8_xrLocateSpaces(XrSession, const XrSpacesLocateInfo* locateInfo, XrSpaceLocations* locations);
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrInitializeLoaderKHR(const XrLoaderInitInfoBaseHeaderKHR* loaderInitInfo);

template <typename F>
static PFN_xrVoidFunction entry(F function) { return reinterpret_cast<PFN_xrVoidFunction>(function); }

// The instance is not checked, and functions of extensions that were not enabled are given too.
// A name that is not in the table gives null and XR_ERROR_FUNCTION_UNSUPPORTED.
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrGetInstanceProcAddr(XrInstance, const char* name, PFN_xrVoidFunction* function) {
    static const std::map<std::string, PFN_xrVoidFunction> table = {   // 0017c8d0, guard 0017c8e8
        {"xrEnumerateInstanceExtensionProperties", entry(xrEnumerateInstanceExtensionProperties)},
        {"xrEnumerateApiLayerProperties", entry(xrEnumerateApiLayerProperties)},
        {"xrCreateInstance", entry(xrCreateInstance)},
        {"xrDestroyInstance", entry(xrDestroyInstance)},
        {"xrGetInstanceProperties", entry(xrGetInstanceProperties)},
        {"xrPollEvent", entry(xrPollEvent)},
        {"xrResultToString", entry(xrResultToString)},
        {"xrStructureTypeToString", entry(xrStructureTypeToString)},
        {"xrStringToPath", entry(xrStringToPath)},
        {"xrPathToString", entry(xrPathToString)},
        {"xrGetSystem", entry(xrGetSystem)},
        {"xrGetSystemProperties", entry(xrGetSystemProperties)},
        {"xrEnumerateEnvironmentBlendModes", entry(xrEnumerateEnvironmentBlendModes)},
        {"xrEnumerateViewConfigurations", entry(xrEnumerateViewConfigurations)},
        {"xrGetViewConfigurationProperties", entry(xrGetViewConfigurationProperties)},
        {"xrEnumerateViewConfigurationViews", entry(xrEnumerateViewConfigurationViews)},
        {"xrCreateSession", entry(xrCreateSession)},
        {"xrDestroySession", entry(xrDestroySession)},
        {"xrBeginSession", entry(xrBeginSession)},
        {"xrEndSession", entry(xrEndSession)},
        {"xrRequestExitSession", entry(xrRequestExitSession)},
        {"xrEnumerateReferenceSpaces", entry(xrEnumerateReferenceSpaces)},
        {"xrCreateReferenceSpace", entry(xrCreateReferenceSpace)},
        {"xrGetReferenceSpaceBoundsRect", entry(xrGetReferenceSpaceBoundsRect)},
        {"xrCreateActionSpace", entry(xrCreateActionSpace)},
        {"xrLocateSpace", entry(xrLocateSpace)},
        {"xrDestroySpace", entry(xrDestroySpace)},
        {"xrLocateViews", entry(xrLocateViews)},
        {"xrEnumerateSwapchainFormats", entry(xrEnumerateSwapchainFormats)},
        {"xrCreateSwapchain", entry(xrCreateSwapchain)},
        {"xrDestroySwapchain", entry(xrDestroySwapchain)},
        {"xrEnumerateSwapchainImages", entry(xrEnumerateSwapchainImages)},
        {"xrAcquireSwapchainImage", entry(xrAcquireSwapchainImage)},
        {"xrWaitSwapchainImage", entry(xrWaitSwapchainImage)},
        {"xrReleaseSwapchainImage", entry(xrReleaseSwapchainImage)},
        {"xrWaitFrame", entry(xrWaitFrame)},
        {"xrBeginFrame", entry(xrBeginFrame)},
        {"xrEndFrame", entry(xrEndFrame)},
        {"xrCreateActionSet", entry(xrCreateActionSet)},
        {"xrDestroyActionSet", entry(xrDestroyActionSet)},
        {"xrCreateAction", entry(xrCreateAction)},
        {"xrDestroyAction", entry(xrDestroyAction)},
        {"xrSuggestInteractionProfileBindings", entry(xrSuggestInteractionProfileBindings)},
        {"xrAttachSessionActionSets", entry(xrAttachSessionActionSets)},
        {"xrGetCurrentInteractionProfile", entry(xrGetCurrentInteractionProfile)},
        {"xrGetActionStateBoolean", entry(xrGetActionStateBoolean)},
        {"xrGetActionStateFloat", entry(xrGetActionStateFloat)},
        {"xrGetActionStateVector2f", entry(xrGetActionStateVector2f)},
        {"xrGetActionStatePose", entry(xrGetActionStatePose)},
        {"xrSyncActions", entry(xrSyncActions)},
        {"xrEnumerateBoundSourcesForAction", entry(xrEnumerateBoundSourcesForAction)},
        {"xrGetInputSourceLocalizedName", entry(xrGetInputSourceLocalizedName)},
        {"xrApplyHapticFeedback", entry(xrApplyHapticFeedback)},
        {"xrStopHapticFeedback", entry(xrStopHapticFeedback)},
        {"xrGetOpenGLESGraphicsRequirementsKHR", entry(fn_0014735c_xrGetOpenGLESGraphicsRequirementsKHR)},
        {"xrGetVulkanGraphicsRequirementsKHR", entry(fn_00147370_xrGetVulkanGraphicsRequirementsKHR)},
        {"xrGetVulkanGraphicsRequirements2KHR", entry(fn_00147384_xrGetVulkanGraphicsRequirements2KHR)},
        {"xrGetVulkanInstanceExtensionsKHR", entry(fn_00147398_xrGetVulkanInstanceExtensionsKHR)},
        {"xrGetVulkanDeviceExtensionsKHR", entry(fn_00147420_xrGetVulkanDeviceExtensionsKHR)},
        {"xrGetVulkanGraphicsDeviceKHR", entry(fn_00147460_xrGetVulkanGraphicsDeviceKHR)},
        {"xrGetVulkanGraphicsDevice2KHR", entry(fn_001474a8_xrGetVulkanGraphicsDevice2KHR)},
        {"xrCreateVulkanInstanceKHR", entry(fn_001474ec_xrCreateVulkanInstanceKHR)},
        {"xrCreateVulkanDeviceKHR", entry(fn_001477f0_xrCreateVulkanDeviceKHR)},
        {"xrSetAndroidApplicationThreadKHR", entry(fn_001478d8_xrSetAndroidApplicationThreadKHR)},
        {"xrConvertTimespecTimeToTimeKHR", entry(fn_001478e0_xrConvertTimespecTimeToTimeKHR)},
        {"xrConvertTimeToTimespecTimeKHR", entry(fn_001478fc_xrConvertTimeToTimespecTimeKHR)},
        {"xrGetVisibilityMaskKHR", entry(fn_00147930_xrGetVisibilityMaskKHR)},
        {"xrPerfSettingsSetPerformanceLevelEXT", entry(fn_00147940_xrPerfSettingsSetPerformanceLevelEXT)},
        {"xrEnumerateDisplayRefreshRatesFB", entry(fn_00147948_xrEnumerateDisplayRefreshRatesFB)},
        {"xrGetDisplayRefreshRateFB", entry(fn_001479b8_xrGetDisplayRefreshRateFB)},
        {"xrRequestDisplayRefreshRateFB", entry(fn_001479f8_xrRequestDisplayRefreshRateFB)},
        {"xrEnumerateColorSpacesFB", entry(fn_00147a00_xrEnumerateColorSpacesFB)},
        {"xrSetColorSpaceFB", entry(fn_00147a40_xrSetColorSpaceFB)},
        {"xrUpdateSwapchainFB", entry(fn_00147a48_xrUpdateSwapchainFB)},
        {"xrGetSwapchainStateFB", entry(fn_00147a50_xrGetSwapchainStateFB)},
        {"xrCreateFoveationProfileFB", entry(fn_00147a58_xrCreateFoveationProfileFB)},
        {"xrDestroyFoveationProfileFB", entry(fn_00147a8c_xrDestroyFoveationProfileFB)},
        {"xrLocateSpaces", entry(fn_00147aa8_xrLocateSpaces)},
        {"xrGetInstanceProcAddr", entry(xrGetInstanceProcAddr)},
        {"xrInitializeLoaderKHR", entry(xrInitializeLoaderKHR)},
    };
    if (!name || !function) return XR_ERROR_VALIDATION_FAILURE;
    const auto found = table.find(name);
    *function = found == table.end() ? nullptr : found->second;
    return found == table.end() ? XR_ERROR_FUNCTION_UNSUPPORTED : XR_SUCCESS;
}
