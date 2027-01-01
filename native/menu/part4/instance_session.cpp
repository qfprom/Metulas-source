// Function lookup, loader handshake and the calls around instance and session.
#include <cstring>
#include "common.h"

#define HOOK(name) XRAPI_ATTR XrResult XRAPI_CALL name
extern "C" {                                            // exported by parts 1, 2 and 3
HOOK(xrInitializeLoaderKHR)(const XrLoaderInitInfoBaseHeaderKHR*);
HOOK(xrCreateInstance)(const XrInstanceCreateInfo*, XrInstance*);
HOOK(xrDestroyInstance)(XrInstance);
HOOK(xrCreateSession)(XrInstance, const XrSessionCreateInfo*, XrSession*);
HOOK(xrDestroySession)(XrSession);
HOOK(xrCreateSwapchain)(XrSession, const XrSwapchainCreateInfo*, XrSwapchain*);
HOOK(xrDestroySwapchain)(XrSwapchain);
HOOK(xrEnumerateSwapchainImages)(XrSwapchain, uint32_t, uint32_t*, XrSwapchainImageBaseHeader*);
HOOK(xrAcquireSwapchainImage)(XrSwapchain, const XrSwapchainImageAcquireInfo*, uint32_t*);
HOOK(xrReleaseSwapchainImage)(XrSwapchain, const XrSwapchainImageReleaseInfo*);
HOOK(xrPollEvent)(XrInstance, XrEventDataBuffer*);
HOOK(xrCreateAction)(XrActionSet, const XrActionCreateInfo*, XrAction*);
HOOK(xrSuggestInteractionProfileBindings)(XrInstance, const XrInteractionProfileSuggestedBinding*);
HOOK(xrAttachSessionActionSets)(XrSession, const XrSessionActionSetsAttachInfo*);
HOOK(xrCreateActionSpace)(XrSession, const XrActionSpaceCreateInfo*, XrSpace*);
HOOK(xrDestroySpace)(XrSpace);
HOOK(xrSyncActions)(XrSession, const XrActionsSyncInfo*);
HOOK(xrGetActionStateBoolean)(XrSession, const XrActionStateGetInfo*, XrActionStateBoolean*);
HOOK(xrGetActionStateFloat)(XrSession, const XrActionStateGetInfo*, XrActionStateFloat*);
HOOK(xrGetActionStateVector2f)(XrSession, const XrActionStateGetInfo*, XrActionStateVector2f*);
HOOK(xrGetActionStatePose)(XrSession, const XrActionStateGetInfo*, XrActionStatePose*);
HOOK(xrGetCurrentInteractionProfile)(XrSession, XrPath, XrInteractionProfileState*);
HOOK(xrEnumerateBoundSourcesForAction)(XrSession, const XrBoundSourcesForActionEnumerateInfo*, uint32_t, uint32_t*, XrPath*);
HOOK(xrWaitFrame)(XrSession, const XrFrameWaitInfo*, XrFrameState*);
HOOK(xrEndFrame)(XrSession, const XrFrameEndInfo*);
// this part
HOOK(xrEnumerateInstanceExtensionProperties)(const char*, uint32_t, uint32_t*, XrExtensionProperties*);
HOOK(xrCreateReferenceSpace)(XrSession, const XrReferenceSpaceCreateInfo*, XrSpace*);
HOOK(xrEnumerateViewConfigurationViews)(XrInstance, XrSystemId, XrViewConfigurationType, uint32_t, uint32_t*, XrViewConfigurationView*);
HOOK(xrLocateSpace)(XrSpace, XrSpace, XrTime, XrSpaceLocation*);
HOOK(xrLocateSpaces)(XrSession, const XrSpacesLocateInfo*, XrSpaceLocations*);
HOOK(xrLocateViews)(XrSession, const XrViewLocateInfo*, XrViewState*, uint32_t, uint32_t*, XrView*);
HOOK(xrBeginSession)(XrSession, const XrSessionBeginInfo*);
}

// @0014bc68, no function in ghidra.c, reached only through xrGetInstanceProcAddr. Not exported.
// Only the two trackers of the layer reach the runtime. A tracker of the game always reports "not active", so that
// the game stays in controller mode.
static XRAPI_ATTR XrResult XRAPI_CALL fn_0014bc68_xrLocateHandJointsEXT(XrHandTrackerEXT tracker,
        const XrHandJointsLocateInfoEXT* info, XrHandJointLocationsEXT* out) {
    if (g_00190720[0] == tracker || g_00190720[1] == tracker) {
        if (g_00190730) return g_00190730(tracker, info, out);
        return XR_ERROR_FUNCTION_UNSUPPORTED;
    }
    if (out) {
        out->isActive = XR_FALSE;
        if (out->jointLocations)
            for (uint32_t i = 0; i < out->jointCount; ++i) out->jointLocations[i].locationFlags = 0;
        for (auto* n = (XrBaseOutStructure*)out->next; n; n = n->next)
            if (n->type == XR_TYPE_HAND_TRACKING_AIM_STATE_FB) ((XrHandTrackingAimStateFB*)n)->status = 0;
    }
    if (!g_0019aa16) {
        g_0019aa16 = true;
        LOGI("Suppressed game's native xrLocateHandJointsEXT so OVRPlugin stays in Touch Controller mode!");
    }
    return XR_SUCCESS;
}

// @0014b200. Every name that is not in the list goes to the runtime, so a game that asks here gets for example the
// real xrRequestExitSession and not the exported wrapper.
EXPORT xrGetInstanceProcAddr(XrInstance instance, const char* name, PFN_xrVoidFunction* function) {
    if (name && function) {
#define GIVE(f) if (strcmp(name, #f) == 0) { *function = (PFN_xrVoidFunction)f; return XR_SUCCESS; }
        GIVE(xrEnumerateInstanceExtensionProperties)
        GIVE(xrInitializeLoaderKHR)
        GIVE(xrCreateInstance)
        GIVE(xrDestroyInstance)
        GIVE(xrCreateSession)
        GIVE(xrDestroySession)
        GIVE(xrCreateSwapchain)
        GIVE(xrDestroySwapchain)
        GIVE(xrEnumerateSwapchainImages)
        GIVE(xrAcquireSwapchainImage)
        GIVE(xrReleaseSwapchainImage)
        GIVE(xrPollEvent)
        GIVE(xrCreateAction)
        GIVE(xrSuggestInteractionProfileBindings)
        GIVE(xrAttachSessionActionSets)
        GIVE(xrCreateActionSpace)
        GIVE(xrCreateReferenceSpace)
        GIVE(xrDestroySpace)
        GIVE(xrSyncActions)
        GIVE(xrGetActionStateBoolean)
        GIVE(xrGetActionStateFloat)
        GIVE(xrGetActionStateVector2f)
        GIVE(xrGetActionStatePose)
        GIVE(xrGetCurrentInteractionProfile)
        GIVE(xrEnumerateBoundSourcesForAction)
        GIVE(xrEnumerateViewConfigurationViews)
        GIVE(xrLocateSpace)
        GIVE(xrLocateSpaces)
        GIVE(xrLocateViews)
        GIVE(xrBeginSession)
        GIVE(xrWaitFrame)
        GIVE(xrEndFrame)
#undef GIVE
        if (strcmp(name, "xrLocateHandJointsEXT") == 0) {
            *function = (PFN_xrVoidFunction)fn_0014bc68_xrLocateHandJointsEXT;
            return XR_SUCCESS;
        }
    }
    fn_0014dab8_loadRuntime();
    if (!g_001a4480) return XR_ERROR_FUNCTION_UNSUPPORTED;
    PFN_xrGetInstanceProcAddr get = g_001a4470;
    if (!get) get = (PFN_xrGetInstanceProcAddr)dlsym(g_001a4480, "xrGetInstanceProcAddr");
    if (!get) return XR_ERROR_FUNCTION_UNSUPPORTED;
    return get(instance, name, function);
}

// @0014b8b4
EXPORT xrEnumerateInstanceExtensionProperties(const char* layer, uint32_t cap, uint32_t* count, XrExtensionProperties* p) {
    PFN_xrEnumerateInstanceExtensionProperties f = REAL(xrEnumerateInstanceExtensionProperties);
    if (!f) return XR_ERROR_RUNTIME_FAILURE;
    MetulasCallScope scope;
    return f(layer, cap, count, p);
}

// @0014ba00: remembers the type of each reference space for fn_0014a4d4.
EXPORT xrCreateReferenceSpace(XrSession session, const XrReferenceSpaceCreateInfo* info, XrSpace* space) {
    PFN_xrCreateReferenceSpace f = REAL(xrCreateReferenceSpace);
    if (!f) return XR_ERROR_FUNCTION_UNSUPPORTED;
    const XrResult r = f(session, info, space);
    if (space && info && r >= 0) {
        std::lock_guard<std::mutex> lock(g_001a45b0);
        g_001a45d8[(uint64_t)*space] = info->referenceSpaceType;
    }
    return r;
}

// @0014bb38
EXPORT xrBeginSession(XrSession session, const XrSessionBeginInfo* info) {
    PFN_xrBeginSession f = REAL(xrBeginSession);
    if (!f) return XR_ERROR_FUNCTION_UNSUPPORTED;
    MetulasCallScope scope;
    return f(session, info);
}

// @0014bd8c: lets the loader talk to this library instead of the runtime. `request` is not checked against null.
EXPORT xrNegotiateLoaderRuntimeInterface(const XrNegotiateLoaderInfo* info, XrNegotiateRuntimeRequest* request) {
    PFN_xrNegotiateLoaderRuntimeInterface f = REAL(xrNegotiateLoaderRuntimeInterface);
    if (!f) return XR_ERROR_INITIALIZATION_FAILED;
    MetulasCallScope scope;
    const XrResult r = f(info, request);
    if (r >= 0) {
        g_001a4470 = request->getInstanceProcAddr;
        request->getInstanceProcAddr = xrGetInstanceProcAddr;
    }
    return r;
}
