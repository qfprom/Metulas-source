// xrEndFrame, stage 00140d08..00141c5c: turns the layers of the game into one EyeLayer per layer and eye.
#include "types.h"

namespace {

struct View {                       // 00140d10..00140fa0, the same for all layers
    bool stereo;
    float tanX, tanY;               // half the picture, as tangents
    float halfIpd;                  // metres, 0 on the flat screen
    float lensShift;                // for the left eye; the right eye gets the negative
    float k1, k2, lensScale, lensY, maskShape, aspect;
    Pose head;
};

// 00140d10..00140fa0
View readView() {
    View v;
    std::lock_guard<std::mutex> lock(g_0017c4a8_screen.mutex);
    int32_t width = g_0017c4a8_screen.width, height = g_0017c4a8_screen.height;
    float ipd = g_0017c4a8_screen.ipdMm;
    v.stereo = g_0017c4a8_screen.viewer;
    v.k1 = g_0017c4a8_screen.lens1;
    v.k2 = g_0017c4a8_screen.lens2;
    v.lensScale = g_0017c4a8_screen.lens3;
    v.lensY = g_0017c4a8_screen.lens4;
    v.maskShape = g_0017c4a8_screen.lens5;
    viewTangents(g_0017c4a8_screen, v.tanX, v.tanY);
    v.halfIpd = v.stereo ? clampf(ipd * 0.0005f, 0.025f, 0.038f) : 0.0f;
    // Head pose for one and a half frames from now.
    v.head = fn_0013f174_headPose(nowNs() + (int64_t)(1.5e9 / (double)g_0017c4a8_screen.refreshRate));
    v.lensShift = (ipd - 63.0f) * 0.0045f;
    v.aspect = height != 0 ? (float)width / 2.0f / (float)height : 1.0f;   // real size here, not the clamped one
    return v;
}

// The fields that all four kinds share, in the units of the shader.
struct Source {
    float kind;                     // 0 projection, 1 quad, 2 cylinder, 3 equirect2
    Pose pose;                      // in its space, rotation normalized
    float a[4];
    const XrSwapchainSubImage* image;
};

// 001411b0..0014148c. false: this eye does not get the layer.
bool readSource(const XrCompositionLayerBaseHeader* layer, int eye, bool stereo, Source* s) {
    XrEyeVisibility visibility;
    switch ((int)layer->type) {
    case XR_TYPE_COMPOSITION_LAYER_PROJECTION: {     // 001412ac
        auto* p = (const XrCompositionLayerProjection*)layer;
        if (p->viewCount < 2) return false;
        const XrCompositionLayerProjectionView& view = p->views[stereo ? eye : 0];   // flat screen: the left view
        s->kind = 0.0f;
        s->pose = fromXr(view.pose);
        s->a[0] = tanf(view.fov.angleLeft);
        s->a[1] = tanf(view.fov.angleRight);
        s->a[2] = tanf(view.fov.angleUp);
        s->a[3] = tanf(view.fov.angleDown);
        s->image = &view.subImage;
        return true;
    }
    case XR_TYPE_COMPOSITION_LAYER_QUAD: {           // 001411cc
        auto* q = (const XrCompositionLayerQuad*)layer;
        s->kind = 1.0f;
        s->pose = fromXr(q->pose);
        s->a[0] = q->size.width;
        s->a[1] = q->size.height;
        s->a[2] = 0.0f;
        s->a[3] = 0.0f;
        s->image = &q->subImage;
        visibility = q->eyeVisibility;
        break;
    }
    case XR_TYPE_COMPOSITION_LAYER_CYLINDER_KHR: {   // 00141380
        auto* c = (const XrCompositionLayerCylinderKHR*)layer;
        s->kind = 2.0f;
        s->pose = fromXr(c->pose);
        s->a[0] = c->radius;
        s->a[1] = c->centralAngle;
        s->a[2] = c->radius * c->centralAngle / fmaxf(c->aspectRatio, 0.01f);   // height
        s->a[3] = 0.0f;
        s->image = &c->subImage;
        visibility = c->eyeVisibility;
        break;
    }
    case XR_TYPE_COMPOSITION_LAYER_EQUIRECT2_KHR: {  // 00141268
        auto* e = (const XrCompositionLayerEquirect2KHR*)layer;
        s->kind = 3.0f;
        s->pose = fromXr(e->pose);
        s->a[0] = std::isfinite(e->radius) ? e->radius : 0.0f;                  // 0: endlessly far
        s->a[1] = e->centralHorizontalAngle;
        s->a[2] = e->upperVerticalAngle;
        s->a[3] = e->lowerVerticalAngle;
        s->image = &e->subImage;
        visibility = e->eyeVisibility;
        break;
    }
    default:                                         // other types are dropped without a message
        return false;
    }
    // 00141464. On the flat screen only the left eye exists, so layers for the right eye are not shown.
    if (eye == 1 && visibility == XR_EYE_VISIBILITY_LEFT) return false;
    if (eye == 0 && visibility == XR_EYE_VISIBILITY_RIGHT) return false;
    return true;
}

} // namespace

std::vector<EyeLayer> fn_00140d08_collectLayers(const XrFrameEndInfo* info, bool* stereo) {
    std::vector<EyeLayer> out;
    View v = readView();
    *stereo = v.stereo;

    for (int eye = 0; eye < (v.stereo ? 2 : 1); eye++) {
        // 00140fc4: the eye sits on the x axis of the head and looks the same way.
        Pose eyePose = mul(v.head, {{eye == 0 ? -v.halfIpd : v.halfIpd, 0, 0}, {0, 0, 0, 1}});
        float lensShift = eye == 0 ? v.lensShift : -v.lensShift;
        float side = eye == 0 ? -1.0f : 1.0f;

        for (uint32_t i = 0; i < info->layerCount; i++) {
            const XrCompositionLayerBaseHeader* layer = info->layers[i];
            if (!layer) continue;
            float bias[4] = {0.0f, 0.0f, 0.0f, 0.0f}, scale[4] = {1.0f, 1.0f, 1.0f, 1.0f};
            // Every layer, for each eye again, takes its own "now". The result "valid" is not looked at.
            bool valid;
            Pose space = fn_0013dcb0_spacePose((const Space*)layer->space, nowNs(), &valid);

            Source s;
            if (!readSource(layer, eye, v.stereo, &s)) continue;
            // 0014148c
            auto* chain = (Swapchain*)s.image->swapchain;
            uint32_t index = s.image->imageArrayIndex;
            if (!chain || chain->lastReleased < 0 || chain->depth || index >= chain->arraySize) continue;

            // 001414b4: pose of the layer in the world
            Pose pose = mul(space, s.pose);
            if (layer->type == XR_TYPE_COMPOSITION_LAYER_PROJECTION) {
                // Only the rotation of the view is used (rotation reprojection); the shader ignores the
                // position for kind 0. The position of the space itself is still put in the matrix.
                pose = {space.pos, normalizeOrIdentity(pose.rot)};
            }

            // 00141630: two passes over the chain of extra structures
            for (auto* n = (const XrBaseInStructure*)layer->next; n; n = n->next) {
                if (n->type == XR_TYPE_COMPOSITION_LAYER_COLOR_SCALE_BIAS_KHR) {
                    auto* c = (const XrCompositionLayerColorScaleBiasKHR*)n;
                    scale[0] = c->colorScale.r; scale[1] = c->colorScale.g; scale[2] = c->colorScale.b; scale[3] = c->colorScale.a;
                    bias[0] = c->colorBias.r; bias[1] = c->colorBias.g; bias[2] = c->colorBias.b; bias[3] = c->colorBias.a;
                    break;
                }
            }
            bool flip = chain->vulkan;               // Vulkan pictures start at the top
            for (auto* n = (const XrBaseInStructure*)layer->next; n; n = n->next) {
                if (n->type == XR_TYPE_COMPOSITION_LAYER_IMAGE_LAYOUT_FB) {
                    if (((const XrCompositionLayerImageLayoutFB*)n)->flags & XR_COMPOSITION_LAYER_IMAGE_LAYOUT_VERTICAL_FLIP_BIT_FB)
                        flip = !flip;
                    break;
                }
            }

            // 00141758: eye space -> layer space = inverse(layer pose) * eye pose
            Pose rel = mul(inverse(pose), eyePose);
            Vec3 x = rotate(rel.rot, {1, 0, 0}), y = rotate(rel.rot, {0, 1, 0}), z = rotate(rel.rot, {0, 0, 1});

            const XrRect2Di& r = s.image->imageRect;
            float w = (float)chain->width, h = (float)chain->height;
            EyeLayer e;
            e.eye = eye;
            e.u = {
                {{x.x, y.x, z.x, rel.pos.x}, {x.y, y.y, z.y, rel.pos.y}, {x.z, y.z, z.z, rel.pos.z}},
                v.tanX, v.tanY, v.stereo ? 1.0f : 0.0f, s.kind,
                0.0f, 0.0f, 0.0f, 0.0f,
                0.0f, 0.0f, 0.0f, 0.0f,
                {s.a[0], s.a[1], s.a[2], s.a[3]},
                {(float)r.offset.x / w, (float)r.offset.y / h, (float)r.extent.width / w, (float)r.extent.height / h},
                {scale[0], scale[1], scale[2], scale[3]},
                {bias[0], bias[1], bias[2], bias[3]},
                layer->layerFlags & XR_COMPOSITION_LAYER_BLEND_TEXTURE_SOURCE_ALPHA_BIT ? 1.0f : 0.0f,
                layer->layerFlags & XR_COMPOSITION_LAYER_UNPREMULTIPLIED_ALPHA_BIT ? 1.0f : 0.0f,
                chain->linear ? 1.0f : 0.0f,
                flip ? 1.0f : 0.0f,
                (float)index, 0.0f, 0.0f, 0.0f,
            };
            if (v.stereo) {                          // all zero on the flat screen
                e.u.lensX = lensShift;
                e.u.lensY = v.lensY;
                e.u.lensZ = v.k1;
                e.u.lensW = v.k2;
                e.u.lens2X = v.lensScale;
                e.u.lens2Y = v.maskShape;
                e.u.lens2Z = v.aspect;
                e.u.lens2W = side;
            }
            e.swapchain = chain;
            e.arrayIndex = index;
            out.push_back(e);
        }
    }
    return out;
}
