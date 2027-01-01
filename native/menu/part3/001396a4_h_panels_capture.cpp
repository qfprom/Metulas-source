// xrEndFrame, stage h: 0013dcf8..0013effc. The menu panels, the layer with hands and pointer, input for the capture.
#include "001396a4_frame.h"

static const float kPanelAngle = 0.78125f;                             // arc of a curved panel, radians
static const float kPanelRadius = 1.313141f;                           // times the width

static bool anyOf(int value, uint32_t bits) { return (uint32_t)value < 32 && (bits >> value & 1); }

// @0013dcfc..0013ec50
void m1396a4_panels(FrameLocals& L) {
    static const int kOrder[6] = {4, 5, 2, 6, 1, 3};                   // from back to front, @00112fd0
    const LiveLayer& V = g_0018f508;
    for (int i : kOrder) {
        const Panel& p = g_0019aae8[i];
        const int style = g_0019a798;
        if (!p.swapchain || !p.ready) continue;
        // Style 6 draws its panels as windows (stage g), except the two side panels and, without window list, the strip
        if (style == 6 && i != 4 && i != 5 && !g_001a4414 && !(i == 6 && !g_0019d7dc.valid)) continue;
        const float a = p.shown * g_0019a764;
        if (!(a > 0.02f)) continue;
        if (i != 6 && a > 0.5f && g_0019a7b0 != 0) {
            __android_log_print(ANDROID_LOG_INFO, "MetulasShim", "The menu is there after %lld ms", (long long)(nowMs() - g_0019a7b0));
            g_0019a7b0 = 0;
        }

        // Opening animation
        const bool slides = style == 7 || style == 1;
        const bool main = anyOf(i, 0x34);                              // 2, 4 and 5
        const float e = 1.0f - (1.0f - a) * (1.0f - a) * (1.0f - a);
        const float colour = slides ? e : a;
        Vec3 pos = p.pos;
        float k;
        if (slides) {
            const Vec2 d = main ? Vec2{-0.048f, -0.052f} : i == 1 ? Vec2{-0.032f, -0.028f} : Vec2{-0.025f, -0.02f};
            pos = pos + rotate(p.rot, {0, d.x * (1.0f - e) * p.scale, d.y * (1.0f - e) * p.scale});
            k = (main ? 0.89f : 0.91f) + e * (main ? 0.11f : 0.09f) + e * sinf(e * 3.1415927f) * (main ? 0.015f : 0.01f);
        } else {
            k = e * 0.07f + 0.93f;
        }

        const float usedW = p.usedW > 0.0f ? p.usedW : (float)p.texW, usedH = p.usedH > 0.0f ? p.usedH : (float)p.texH;
        const float W = p.widthM * (usedW / (float)p.texW) * p.scale * k, H = p.heightM * (usedH / (float)p.texH) * p.scale * k;
        const int w = std::max(std::min(roundI(usedW), p.texW), 1), h = std::max(std::min(roundI(usedH), p.texH), 1);
        const XrRect2Di rect{{0, g_0019a3c8 == 1 ? p.texH - h : 0}, {w, h}};

        L.panelColour[i] = {XR_TYPE_COMPOSITION_LAYER_COLOR_SCALE_BIAS_KHR, nullptr,
            {L.r * colour, L.g * colour, L.b * colour, colour}, {L.biasR * colour, L.biasG * colour, L.biasB * colour, 0}};
        const void* next = g_0019a4cb ? &L.panelColour[i] : nullptr;

        // Hole for the live picture, as part of the used area
        const bool live = i == V.panel && usedW > 1.0f && usedH > 1.0f;
        const float l = V.left * (float)p.texW / usedW, r = V.right * (float)p.texW / usedW;
        const float t = V.top * (float)p.texH / usedH, b = V.bottom * (float)p.texH / usedH;

        const bool curved = g_0019a4c8 && (g_0019a794 || anyOf(style, 0x64))
                         && (main || (i == 1 && anyOf(style, 0x64))) && W > 0.01f && H > 0.01f;
        if (curved) {
            const float R = W * kPanelRadius;
            const Vec3 centre = pos + rotate(p.rot, {0, 0, R});
            XrCompositionLayerCylinderKHR& c = L.panelCylinder[i];
            c = {XR_TYPE_COMPOSITION_LAYER_CYLINDER_KHR, next, XR_COMPOSITION_LAYER_BLEND_TEXTURE_SOURCE_ALPHA_BIT, g_0019a4d8,
                 XR_EYE_VISIBILITY_BOTH, {p.swapchain, rect, 0}, pose(p.rot, centre), R, kPanelAngle, R * kPanelAngle / H};
            if (live) {
                XrCompositionLayerCylinderKHR& v = g_001a4698;
                v = c;
                v.subImage = {V.swapchain, {{0, 0}, V.size}, 0};
                v.centralAngle = (r - l) * kPanelAngle;
                v.aspectRatio = R * v.centralAngle / fmaxf(H * (b - t), 0.01f);
                v.pose = pose(mul(p.rot, aboutY(-((l + r) * 0.5f - 0.5f) * kPanelAngle)),
                              centre + rotate(p.rot, {0, H * (0.5f - (t + b) * 0.5f), 0}));
                L.layers.push_back(header(&v));
            }
            L.layers.push_back(header(&c));
        } else {
            XrCompositionLayerQuad& q = L.panelQuad[i];
            q = {XR_TYPE_COMPOSITION_LAYER_QUAD, next, XR_COMPOSITION_LAYER_BLEND_TEXTURE_SOURCE_ALPHA_BIT, g_0019a4d8,
                 XR_EYE_VISIBILITY_BOTH, {p.swapchain, rect, 0}, pose(p.rot, pos), {W, H}};
            if (live) {
                XrCompositionLayerQuad& v = g_001a4708;
                v = q;
                v.subImage = {V.swapchain, {{0, 0}, V.size}, 0};
                v.pose = pose(p.rot, pos + rotate(p.rot, {W * ((l + r) * 0.5f - 0.5f), H * (0.5f - (t + b) * 0.5f), 0}));
                v.size = {W * (r - l), H * (b - t)};
                L.layers.push_back(header(&v));
            }
            L.layers.push_back(header(&q));
        }
    }
}

// @0013ec50..0013efe0
void m1396a4_handsAndCapture(FrameLocals& L) {
    // 2: the other library (libmetulas_xr.so) leaves the hands to this one. UNSURE: meaning of the other values
    if (!g_001a4414 || g_001a4518.pointerState() == 2)
        if (fn_001447a4_handsLayer(g_0019a764, L.info, &L.handProj, L.handViews)) L.layers.push_back(header(&L.handProj));

    // The capture paints the menu into the picture of one eye of the game: camera and list of windows
    if (!L.proj || !L.captureWanted) return;
    const auto locate = REAL_XR(xrLocateViews);
    const XrViewLocateInfo li{XR_TYPE_VIEW_LOCATE_INFO, nullptr, XR_VIEW_CONFIGURATION_TYPE_PRIMARY_STEREO, L.info->displayTime, g_0019a4d8};
    XrViewState state{XR_TYPE_VIEW_STATE};
    XrView views[2] = {{XR_TYPE_VIEW}, {XR_TYPE_VIEW}};
    uint32_t count = 0;
    if (!locate || locate(L.session, &li, &state, 2, &count, views) < 0 || count < 2) return;      // state flags are not checked
    const uint32_t e = L.captureEye;
    const XrFovf& fov = L.fovReplaced ? g_0019a7ec.eye[e] : L.proj->views[e].fov;
    CaptureCamera& c = L.capture.camera;
    c.pos = V(views[e].pose.position);
    c.rot = Q(views[e].pose.orientation);
    c.tanLeft = tanf(fov.angleLeft);
    c.tanRight = tanf(fov.angleRight);
    c.tanTop = tanf(fov.angleUp);
    c.tanBottom = tanf(fov.angleDown);
    fn_00149588_captureWindows(L.layers, L.gameLayers, &L.capture.windows, L.r, L.g, L.b, 1.0f);
    L.capture.valid = true;
}
