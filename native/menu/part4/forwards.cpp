// Intercepted OpenXR calls that only go on to the real runtime.
// Without the function they return XR_ERROR_FUNCTION_UNSUPPORTED (-7).
#include "common.h"

#define FORWARD(name, params, args)                      \
    EXPORT name params {                                 \
        if (PFN_##name real = REAL(name)) return real args;    \
        return XR_ERROR_FUNCTION_UNSUPPORTED;            \
    }

// @0014bee0
FORWARD(xrApplyHapticFeedback, (XrSession s, const XrHapticActionInfo* i, const XrHapticBaseHeader* h), (s, i, h))
// @0014bf9c
FORWARD(xrBeginFrame, (XrSession s, const XrFrameBeginInfo* i), (s, i))
// @0014c044
FORWARD(xrCreateActionSet, (XrInstance n, const XrActionSetCreateInfo* i, XrActionSet* out), (n, i, out))
// @0014c100
FORWARD(xrDestroyAction, (XrAction a), (a))
// @0014c1a0
FORWARD(xrDestroyActionSet, (XrActionSet a), (a))
// @0014c240
FORWARD(xrEndSession, (XrSession s), (s))
// @0014c2e0
FORWARD(xrEnumerateApiLayerProperties, (uint32_t cap, uint32_t* n, XrApiLayerProperties* p), (cap, n, p))
// @0014c39c
FORWARD(xrEnumerateEnvironmentBlendModes, (XrInstance n, XrSystemId id, XrViewConfigurationType t, uint32_t cap,
        uint32_t* count, XrEnvironmentBlendMode* m), (n, id, t, cap, count, m))
// @0014c47c
FORWARD(xrEnumerateReferenceSpaces, (XrSession s, uint32_t cap, uint32_t* n, XrReferenceSpaceType* t), (s, cap, n, t))
// @0014c540
FORWARD(xrEnumerateSwapchainFormats, (XrSession s, uint32_t cap, uint32_t* n, int64_t* f), (s, cap, n, f))
// @0014c604
FORWARD(xrEnumerateViewConfigurations, (XrInstance n, XrSystemId id, uint32_t cap, uint32_t* count,
        XrViewConfigurationType* t), (n, id, cap, count, t))
// @0014c6dc
FORWARD(xrGetInputSourceLocalizedName, (XrSession s, const XrInputSourceLocalizedNameGetInfo* i, uint32_t cap,
        uint32_t* n, char* text), (s, i, cap, n, text))
// @0014c7b4
FORWARD(xrGetInstanceProperties, (XrInstance n, XrInstanceProperties* p), (n, p))
// @0014c85c
FORWARD(xrGetReferenceSpaceBoundsRect, (XrSession s, XrReferenceSpaceType t, XrExtent2Df* e), (s, t, e))
// @0014c918
FORWARD(xrGetSystem, (XrInstance n, const XrSystemGetInfo* i, XrSystemId* id), (n, i, id))
// @0014c9d4
FORWARD(xrGetSystemProperties, (XrInstance n, XrSystemId id, XrSystemProperties* p), (n, id, p))
// @0014ca90
FORWARD(xrGetViewConfigurationProperties, (XrInstance n, XrSystemId id, XrViewConfigurationType t,
        XrViewConfigurationProperties* p), (n, id, t, p))
// @0014cb54
FORWARD(xrPathToString, (XrInstance n, XrPath p, uint32_t cap, uint32_t* count, char* text), (n, p, cap, count, text))
// @0014cd18
FORWARD(xrResultToString, (XrInstance n, XrResult r, char* text), (n, r, text))
// @0014cdd4
FORWARD(xrStopHapticFeedback, (XrSession s, const XrHapticActionInfo* i), (s, i))
// @0014ce7c
FORWARD(xrStringToPath, (XrInstance n, const char* text, XrPath* p), (n, text, p))
// @0014cf38
FORWARD(xrStructureTypeToString, (XrInstance n, XrStructureType t, char* text), (n, t, text))
// @0014cff4
FORWARD(xrWaitSwapchainImage, (XrSwapchain s, const XrSwapchainImageWaitInfo* i), (s, i))

// @0014cc2c: also remembers that the game itself wants to stop. The mark is set even when the runtime lacks the call.
EXPORT xrRequestExitSession(XrSession session) {
    PFN_xrRequestExitSession f = REAL(xrRequestExitSession);
    if (g_0019a3c0 == session) g_0019a730 = true;
    if (!f) return XR_ERROR_FUNCTION_UNSUPPORTED;
    return f(session);
}
