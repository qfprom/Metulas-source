// xrEndFrame, stage a: 001397dc..0013a970 (and the exception landing pads that belong to it).
// World scale. xrLocateViews gave the game poses that were changed (see WorldScale); here the layers are changed back:
// real = scale * (game - floor shift). The game's own structures are not written to; copies are used.
#include "001396a4_frame.h"

static void moveBack(XrPosef& p, const WorldScale& s, bool floorSpace) {
    p.position.x = s.scale * p.position.x;
    p.position.y = s.scale * (p.position.y - (floorSpace ? s.floor : 0.0f));
    p.position.z = s.scale * p.position.z;
}

void m1396a4_worldScale(FrameLocals& L) {
    const XrFrameEndInfo& in = *L.info;
    WorldScale s{in.displayTime, 0, 0};
    {
        std::lock_guard<std::mutex> lock(g_001a4600);
        const WorldScale* found = nullptr;
        if (s.time) for (const WorldScale& w : g_0018f548) if (w.time == s.time) { found = &w; break; }
        // Unknown time: the newest entry, or the current values when there is none
        if (!found && g_001a444c) found = &g_0018f548[(g_001a444c - 1) & 0xf];
        if (found) s = *found;
        else { s.scale = g_0019a7a4; s.floor = g_0019a7a8; }
    }
    if (!(fabsf(s.scale - 1.0f) > 0.0005f || fabsf(s.floor) > 0.0005f) || !in.layerCount || !in.layers) return;

    LayerStore& c = L.scaled;
    c.layers.reserve(in.layerCount);
    for (uint32_t i = 0; i < in.layerCount; i++) {
        const XrCompositionLayerBaseHeader* l = in.layers[i];
        if (!l) { c.layers.push_back(nullptr); continue; }
        const bool floorSpace = fn_0014a4d4_isFloorSpace(l->space);
        switch ((int)l->type) {
        case XR_TYPE_COMPOSITION_LAYER_PROJECTION: {
            c.projections.push_back(*(const XrCompositionLayerProjection*)l);
            XrCompositionLayerProjection& p = c.projections.back();
            c.views.emplace_back(p.views, p.views + p.viewCount);
            for (XrCompositionLayerProjectionView& v : c.views.back()) {
                moveBack(v.pose, s, floorSpace);
                v.next = fn_00152300_copyLayerChain(v.next, &s, &c);                  // depth range and space warp
            }
            p.views = c.views.back().data();
            l = header(&p);
            break;
        }
        case XR_TYPE_COMPOSITION_LAYER_QUAD: {
            c.quads.push_back(*(const XrCompositionLayerQuad*)l);
            XrCompositionLayerQuad& q = c.quads.back();
            moveBack(q.pose, s, floorSpace);
            q.size.width *= s.scale;
            q.size.height *= s.scale;
            l = header(&q);
            break;
        }
        case XR_TYPE_COMPOSITION_LAYER_CYLINDER_KHR: {
            c.cylinders.push_back(*(const XrCompositionLayerCylinderKHR*)l);
            XrCompositionLayerCylinderKHR& q = c.cylinders.back();
            moveBack(q.pose, s, floorSpace);
            q.radius *= s.scale;
            l = header(&q);
            break;
        }
        case XR_TYPE_COMPOSITION_LAYER_EQUIRECT_KHR: {
            c.equirects.push_back(*(const XrCompositionLayerEquirectKHR*)l);
            XrCompositionLayerEquirectKHR& q = c.equirects.back();
            moveBack(q.pose, s, floorSpace);
            q.radius *= s.scale;
            l = header(&q);
            break;
        }
        case XR_TYPE_COMPOSITION_LAYER_EQUIRECT2_KHR: {
            c.equirects2.push_back(*(const XrCompositionLayerEquirect2KHR*)l);
            XrCompositionLayerEquirect2KHR& q = c.equirects2.back();
            moveBack(q.pose, s, floorSpace);
            q.radius *= s.scale;
            l = header(&q);
            break;
        }
        default: break;                                                // cube and passthrough: as they are
        }
        c.layers.push_back(l);
    }
    c.info = in;
    c.info.layers = c.layers.data();
    L.info = &c.info;
}
