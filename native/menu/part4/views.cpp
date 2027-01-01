// Eye views for the game: render size, field of view, world scale and height.
#include <cmath>
#include "common.h"

// @00149bb8: the resolution setting is a factor for the area, 0.2 .. 2.
EXPORT xrEnumerateViewConfigurationViews(XrInstance instance, XrSystemId system, XrViewConfigurationType type,
                                         uint32_t cap, uint32_t* count, XrViewConfigurationView* views) {
    PFN_xrEnumerateViewConfigurationViews f = REAL(xrEnumerateViewConfigurationViews);
    if (!f) return XR_ERROR_FUNCTION_UNSUPPORTED;
    const XrResult r = f(instance, system, type, cap, count, views);
    if (cap != 0 && count && views && r >= 0 && fabsf(g_0019a7bc - 1.0f) > 0.02f) {
        const uint32_t n = *count < cap ? *count : cap;
        const float side = sqrtf(clampf(g_0019a7bc, 0.2f, 2.0f));
        auto scaled = [&](uint32_t size, uint32_t limit) {
            uint32_t v = ((uint32_t)(int64_t)(side * (float)size) + 3) & ~3u;
            if (limit == 0) limit = 3072;
            if (v >= limit) v = limit;
            return v < 513 ? 512u : v;                  // the minimum wins over the limit
        };
        for (uint32_t i = 0; i < n; ++i) {
            views[i].recommendedImageRectWidth = scaled(views[i].recommendedImageRectWidth, views[i].maxImageRectWidth);
            views[i].recommendedImageRectHeight = scaled(views[i].recommendedImageRectHeight, views[i].maxImageRectHeight);
        }
    }
    return r;
}

// 0014ab80 .. 0014afd0: new field of view from g_0019a7ec into g_0019a82c.
static void changeFov(float scale) {
    const uint32_t mode = (g_0019a7cc >> 6) & 3;
    scale = clampf(scale, 0.5f, mode == 1 ? 1.0f : 1.5f);
    g_0019a84c = scale;
    const XrFovf* in = g_0019a7ec.eye;
    XrFovf* out = g_0019a82c;
    if (mode != 2) {                                    // linear in the picture plane
        auto change = [&](float a) { return clampf(atanf(scale * tanf(a)), -1.32f, 1.32f); };
        for (int e = 0; e < 2; ++e)
            out[e] = {change(in[e].angleLeft), change(in[e].angleRight), change(in[e].angleUp), change(in[e].angleDown)};
        return;
    }
    // Mode 2: the centre changes by half of the amount and the rim by the whole, xrEndFrame bends the picture back.
    WarpSettings& w = g_0019a810;
    auto widest = [](float a, float b, float c, float d) {
        return fmaxf(0.1f, fmaxf(fmaxf(fabsf(a), fabsf(b)), fmaxf(fabsf(c), fabsf(d))));
    };
    w.maxH = widest(in[0].angleLeft, in[0].angleRight, in[1].angleLeft, in[1].angleRight);
    w.maxV = widest(in[0].angleUp, in[0].angleDown, in[1].angleUp, in[1].angleDown);
    const float h = clampf(atanf(scale * tanf(w.maxH)), 0.25f, 1.28f) / w.maxH - 1.0f;
    w.base = h * 0.5f;
    w.gainH = h - w.base;
    w.expH = w.gainH >= -0.0001f ? 1.65f : fminf((w.base + 0.85f) / -w.gainH, 1.65f);
    if (w.expH <= 1.05f) w.expH = 1.05f;
    w.gainV = clampf(atanf(scale * tanf(w.maxV)), 0.25f, 1.28f) / w.maxV - 1.0f - w.base;
    w.expV = 2.0f;                                      // no lower limit here, unlike expH
    if (w.gainV < -0.0001f) w.expV = fminf((w.base + 0.85f) / -w.gainV, 2.0f);
    auto bend = [&](float a, float max, float gain, float exponent) {
        return a * (w.base + 1.0f + powf(fmaxf(fabsf(a) / max, 1e-6f), exponent - 1.0f) * gain);
    };
    for (int e = 0; e < 2; ++e)
        out[e] = {bend(in[e].angleLeft, w.maxH, w.gainH, w.expH), bend(in[e].angleRight, w.maxH, w.gainH, w.expH),
                  bend(in[e].angleUp, w.maxV, w.gainV, w.expV), bend(in[e].angleDown, w.maxV, w.gainV, w.expV)};
}

// @0014a894
EXPORT xrLocateViews(XrSession session, const XrViewLocateInfo* info, XrViewState* state, uint32_t cap,
                     uint32_t* count, XrView* views) {
    PFN_xrLocateViews f = REAL(xrLocateViews);
    if (!f) return XR_ERROR_FUNCTION_UNSUPPORTED;
    const XrResult r = f(session, info, state, cap, count, views);
    const float fovScale = g_0019a7ac, worldScale = g_0019a7a4;
    if (!count || !views || r < 0 || *count == 0) return r;

    const uint32_t n = *count < cap ? *count : cap;
    if (n > 1) {
        g_0019a7ec.eye[0] = views[0].fov;
        g_0019a7ec.eye[1] = views[1].fov;
        g_0019a7ec.known = true;
    }
    float height = 0.0f;
    if (info) {
        const bool world = fn_0014a4d4_isFloorSpace(info->space);
        const float offset = g_0019a7a8;
        if (world) height = offset;
        // Remember what this frame was given; xrEndFrame needs the same numbers. The offset is stored even when
        // it is not used here.
        std::lock_guard<std::mutex> lock(g_001a4600);
        ViewRecord* rec = nullptr;
        for (ViewRecord& e : g_0018f548)
            if (e.time == info->displayTime) { rec = &e; break; }
        if (!rec) {
            rec = &g_0018f548[g_001a444c++ & 15];
            rec->time = info->displayTime;
        }
        rec->worldScale = worldScale;
        rec->heightOffset = offset;
    }
    const bool newFov = fabsf(fovScale - 1.0f) > 0.005f && n > 1;
    if (newFov) changeFov(fovScale);
    if (cap != 0) {
        if (fabsf(worldScale - 1.0f) > 0.0005f || fabsf(height) > 0.0005f) {
            const float inv = 1.0f / worldScale;
            for (uint32_t i = 0; i < n; ++i) {
                XrVector3f& p = views[i].pose.position;
                p = {inv * p.x, height + inv * p.y, inv * p.z};
            }
        }
        if (newFov) {
            views[0].fov = g_0019a82c[0];
            views[1].fov = g_0019a82c[1];
        }
    }
    return r;
}
