// List of the menu pictures of one frame for the recording, and the destructor of the copied layers.
#include <cmath>
#include "common.h"

// @00149588: describes the quad and cylinder layers from `first` on, so that the capture thread (part 5) can paint
// them into a recorded picture. r, g, b are the brightness factors of xrEndFrame; they are divided out of the colour of
// a layer. The caller also passes alpha (1.0), which is not read. Only layers in the space g_0019a4d8 with a known swapchain are taken, flat and bent ones alike.
void fn_00149588_captureWindows(const std::vector<const XrCompositionLayerBaseHeader*>& layers, size_t first,
                                std::vector<CaptureWindow>* windows, float r, float g, float b, float /*a*/) {
    std::vector<CaptureWindow>& out = *windows;
    out.clear();
    r = fmaxf(r, 0.05f);
    g = fmaxf(g, 0.05f);
    b = fmaxf(b, 0.05f);
    for (size_t i = first; i < layers.size(); ++i) {
        CaptureWindowFields w;
        const XrSwapchainSubImage* image;
        const XrPosef* pose;
        if (layers[i]->type == XR_TYPE_COMPOSITION_LAYER_CYLINDER_KHR) {
            auto* c = (const XrCompositionLayerCylinderKHR*)layers[i];
            if (c->space != g_0019a4d8 || !(c->aspectRatio > 0.0f)) continue;
            w.width = 0.0f;
            w.height = c->radius * c->centralAngle / c->aspectRatio;
            w.radius = c->radius;
            w.angle = c->centralAngle;
            image = &c->subImage;
            pose = &c->pose;
        } else if (layers[i]->type == XR_TYPE_COMPOSITION_LAYER_QUAD) {
            auto* q = (const XrCompositionLayerQuad*)layers[i];
            if (q->space != g_0019a4d8) continue;
            w.width = q->size.width;
            w.height = q->size.height;
            w.radius = w.angle = 0.0f;
            image = &q->subImage;
            pose = &q->pose;
        } else {
            continue;
        }

        float texW = 0.0f, texH = 0.0f;
        bool flip = false;                              // pictures of OpenGL ES panels have the first row at the bottom
        const XrSwapchain s = image->swapchain;
        w.source = 0;
        if (s && s == g_001a4918) {
            w.source = 100;
            texW = (float)g_001a4900[0];
            texH = (float)g_001a4900[1];
        } else if (s && s == g_0018f520) {
            w.source = 101;
            texW = (float)g_0018f510[0];
            texH = (float)g_0018f510[1];
        } else {
            for (int p = 1; p <= 6; ++p)                // unrolled, the last match wins
                if (g_0019aae8[p].swapchain && g_0019aae8[p].swapchain == s) {
                    w.source = p;
                    texW = (float)g_0019aae8[p].texW;
                    texH = (float)g_0019aae8[p].texH;
                    flip = g_0019a3c8 == 1;
                }
        }
        if (!(texW >= 1.0f) || !(texH >= 1.0f)) continue;

        const XrRect2Di& c = image->imageRect;
        w.u0 = (float)c.offset.x / texW;
        w.u1 = (float)(c.extent.width + c.offset.x) / texW;
        if (flip) {
            w.v0 = 1.0f - (float)(c.extent.height + c.offset.y) / texH;
            w.v1 = 1.0f - (float)c.offset.y / texH;
        } else {
            w.v0 = (float)c.offset.y / texH;
            w.v1 = (float)(c.extent.height + c.offset.y) / texH;
        }
        w.tint[0] = w.tint[1] = w.tint[2] = w.tint[3] = 1.0f;
        for (auto* n = (const XrBaseInStructure*)layers[i]->next; n; n = n->next)
            if (n->type == XR_TYPE_COMPOSITION_LAYER_COLOR_SCALE_BIAS_KHR) {
                const XrColor4f& k = ((const XrCompositionLayerColorScaleBiasKHR*)n)->colorScale;   // the bias is ignored
                w.tint[0] = k.r / r;
                w.tint[1] = k.g / g;
                w.tint[2] = k.b / b;
                w.tint[3] = k.a;
            }
        w.position = vec(pose->position);
        w.orientation = quat(pose->orientation);
        CaptureWindow raw;
        memcpy(&raw, &w, sizeof(raw));
        out.push_back(raw);
    }
}

// @00149b50: destructor of the layer copies. Ghidra shows no caller, because only the exception landing pads of
// xrEndFrame use it; the normal way out has it inline.
FrameLayers::~FrameLayers() = default;
