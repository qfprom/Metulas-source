// xrEndFrame, 001396a4..00143314: adds the Metulas menu to the frame that the game submits.
// This file: entry 001396a4..001397dc, order of the stages, end 00140b24..00141138.
// 00143000..00143314 is exception clean-up (destructors of the locals), not written out.
#include "001396a4_frame.h"

// The runtime accepts 16 layers (XR_MIN_COMPOSITION_LAYERS_SUPPORTED). Too many: layers of the game go first, from its
// last one back, except projections. Then the list is cut off.
// @00140b28..00140bec
static void limitLayers(FrameLocals& L) {
    if (L.layers.size() <= 16 || L.info->layerCount == 0) return;     // odd: without game layers nothing is cut
    size_t excess = L.layers.size() - 16;
    // Odd: stage i may have replaced the list; the indices of the game's layers are used all the same.
    for (int i = (int)L.info->layerCount; i >= 1 && excess; i--) {
        const XrCompositionLayerBaseHeader* l = L.layers[i - 1];
        if (!l || l->type == XR_TYPE_COMPOSITION_LAYER_PROJECTION) continue;
        L.layers.erase(L.layers.begin() + (i - 1));
        excess--;
    }
    if (L.layers.size() > 16) L.layers.resize(16);
}

extern "C" XrResult xrEndFrame(XrSession session, const XrFrameEndInfo* info) {
    const auto next = REAL_XR(xrEndFrame);
    if (!next) return XR_ERROR_RUNTIME_FAILURE;                        // -2
    if (!info || g_0019a3c0 != session) return next(session, info);

    FrameLocals L{};
    L.session = session;
    L.info = info;
    m1396a4_worldScale(L);
    const float dt = m1396a4_time(L);
    m1396a4_inputAndPerformance(L, dt);
    m1396a4_colours(L);
    m1396a4_steamSurface();

    // @0013b3b0..0013b500. Modes 0 and 2 (bits 6 and 7 of the render flags) correct the picture; 1 and 3 leave it alone.
    L.fovMode = (g_0019a7cc >> 6) & 3;
    L.fovChanged = (L.fovMode == 0 || L.fovMode == 2) && fabsf(g_0019a7ac - 1.0f) > 0.005f && g_0019a7ec.known;
    if (!L.menu && !L.fovChanged && !L.colour && !g_001a4410) {        // nothing to add
        fn_001435d0_capture(L.info, L.now, nullptr);
        return next(session, L.info);
    }

    m1396a4_createSwapchains(L.menu);
    m1396a4_collectLayers(L);
    m1396a4_fovAndTint(L);

    // @0013be60..0013c0cc
    g_001a4998.eye = -1;
    g_001a4998.b05 = false;
    if (L.menu && g_0019a4d8) {
        if (!g_0019a772) fn_00143314_placeMenu(L.info->displayTime);
        L.captureEye = g_0019a7c8 == 1;
        L.gameLayers = L.layers.size();
        L.captureWanted = g_0019b759 && (g_0019b760 || ((g_0019b75c & 3) && L.now - g_001a4998.lastPictureMs >= 32));
        if (L.captureWanted) {
            g_001a4998.eye = (int32_t)L.captureEye;
            g_001a4998.b04 = g_0019b760;
        }
        m1396a4_uploadPanels();
        m1396a4_liveSurface();
        m1396a4_menuItems(L);
        m1396a4_panels(L);
        m1396a4_handsAndCapture(L);
    }
    fn_001435d0_capture(L.info, L.now, L.capture.valid ? &L.capture : nullptr);      // @0013efe0
    if (g_001a4410) m1396a4_roomWalls(L);

    limitLayers(L);
    XrFrameEndInfo out = *L.info;                                      // type, next, time and blend mode stay
    out.layerCount = (uint32_t)L.layers.size();
    out.layers = L.layers.data();
    return next(session, &out);
}
