// xrEndFrame, stage d: 0013b9d8..0013be5c, 0013bfa8..0013c0cc, and the results of stage e at 00142da4..00142f38.
// Copies the layer list, corrects the field of view of the game's picture and attaches the colour filter to it.
//
// When the FOV factor is not 1, xrLocateViews reported changed eye angles, so that the game draws a wider or narrower
// view. Mode 0: the real angles are written into the layer and the picture is shown stretched or compressed (zoom).
// Mode 2: a warp pass redraws the picture, so that the centre keeps its true size (stage e); on any failure as mode 0.
#include "001396a4_frame.h"

// @0013ba20..0013bb94
void m1396a4_collectLayers(FrameLocals& L) {
    L.projIndex = -1;
    L.proj = nullptr;
    L.layers.reserve((size_t)L.info->layerCount + 12);
    for (uint32_t i = 0; i < L.info->layerCount; i++) {
        const XrCompositionLayerBaseHeader* l = L.info->layers[i];
        L.layers.push_back(l);
        if (L.projIndex < 0 && l && l->type == XR_TYPE_COMPOSITION_LAYER_PROJECTION) {
            const auto p = (const XrCompositionLayerProjection*)l;
            if (p->viewCount > 1) { L.proj = p; L.projIndex = (int)i; }
        }
    }
}

static bool differs(const XrFovf& a, const XrFovf& real) {             // only left and right are compared
    return fabsf(a.angleLeft - real.angleLeft) >= 0.001f || fabsf(a.angleRight - real.angleRight) >= 0.001f;
}

void m1396a4_fovAndTint(FrameLocals& L) {
    L.fovReplaced = false;
    L.fovFactor = g_0019a7ac;
    if (L.projIndex >= 0 && L.fovChanged && L.proj) {
        const XrCompositionLayerProjectionView* v = L.proj->views;
        bool spaceWarp = false;
        for (int e = 0; e < 2; e++)
            for (auto n = (const XrBaseInStructure*)v[e].next; n; n = n->next)
                spaceWarp |= n->type == XR_TYPE_COMPOSITION_LAYER_SPACE_WARP_INFO_FB;
        if (differs(v[0].fov, g_0019a7ec.eye[0]) && differs(v[1].fov, g_0019a7ec.eye[1])) {
            // Motion vectors of the game would not fit to a warped picture, so that space warp excludes the warp
            if (L.fovMode != 2 || spaceWarp || !m1396a4_fovWarp(L)) {  // @0013bd00
                L.fovProj = *L.proj;
                L.fovViews[0] = v[0];
                L.fovViews[1] = v[1];
                L.fovViews[0].fov = g_0019a7ec.eye[0];
                L.fovViews[1].fov = g_0019a7ec.eye[1];
                L.fovProj.viewCount = 2;
                L.fovProj.views = L.fovViews;
            }
            L.layers[L.projIndex] = header(&L.fovProj);
            L.fovReplaced = true;
        }
    }

    // @0013bda8..0013be5c
    L.tint = {XR_TYPE_COMPOSITION_LAYER_COLOR_SCALE_BIAS_KHR};
    if (L.colour && L.projIndex >= 0) {
        const XrCompositionLayerProjection* p = L.fovReplaced ? &L.fovProj : L.proj;
        if (p) {
            L.tintedProj = *p;
            L.tint.next = p->next;
            L.tint.colorScale = {L.r, L.g, L.b, 1.0f};
            L.tint.colorBias = {L.biasR, L.biasG, L.biasB, 0.0f};
            L.tintedProj.next = &L.tint;
            L.layers[L.projIndex] = header(&L.tintedProj);
        }
    }
}
