// Scaled copies of the structures that hang behind a projection view.
#include "globals.h"

// 0015213c: std::deque<std::vector<XrCompositionLayerProjectionView>>::emplace_back(first, last), library template.
// Part 3 calls it as store.views.emplace_back(views, views + count).

// 00152300
// Copies the chain while it consists of depth information and space warp, and multiplies every length with the world
// scale. At the first structure of another kind the rest stays the one of the game, including depth behind it.
const void* fn_00152300_copyLayerChain(const void* next, const WorldScale* scale, LayerStore* store) {
    if (!next) return nullptr;
    const auto* in = static_cast<const XrBaseInStructure*>(next);
    if (in->type == XR_TYPE_COMPOSITION_LAYER_SPACE_WARP_INFO_FB) {
        store->spaceWarps.push_back(*reinterpret_cast<const XrCompositionLayerSpaceWarpInfoFB*>(in));
        XrCompositionLayerSpaceWarpInfoFB& copy = store->spaceWarps.back();
        copy.nearZ *= scale->scale;
        copy.farZ *= scale->scale;
        copy.appSpaceDeltaPose.position.x *= scale->scale;
        copy.appSpaceDeltaPose.position.y *= scale->scale;
        copy.appSpaceDeltaPose.position.z *= scale->scale;
        copy.next = fn_00152300_copyLayerChain(in->next, scale, store);
        return &copy;
    }
    if (in->type == XR_TYPE_COMPOSITION_LAYER_DEPTH_INFO_KHR) {
        store->depths.push_back(*reinterpret_cast<const XrCompositionLayerDepthInfoKHR*>(in));
        XrCompositionLayerDepthInfoKHR& copy = store->depths.back();
        copy.nearZ *= scale->scale;
        copy.farZ *= scale->scale;
        copy.next = fn_00152300_copyLayerChain(in->next, scale, store);
        return &copy;
    }
    return next;
}
