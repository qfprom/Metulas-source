// xrEndFrame, stage g: 0013c5c8..0013dcf8.
// The "live" picture (a Java surface filled by the home app) and the windows of the SteamVR style menu (style 6).
#include "001396a4_frame.h"

// @0013c5c8..0013cd60. Takes over the newest request and makes a surface for a new source.
void m1396a4_liveSurface() {
    LiveLayer& V = g_0018f508;
    jobject source;
    int32_t w, h;
    {
        std::lock_guard<std::mutex> lock(g_0018f4b8);
        const LiveRequest& r = (const LiveRequest&)g_0018f4e0;
        source = r.source;
        w = r.w;
        h = r.h;
        V.panel = r.panel;
        V.left = r.left; V.top = r.top; V.right = r.right; V.bottom = r.bottom;
    }
    if (V.session != g_0019a3c0) {                                     // swapchains die with their session
        V.session = g_0019a3c0;
        V.swapchain = XR_NULL_HANDLE;
        V.source = nullptr;
    }
    if (!g_0019a3c0 || !g_0019a4c9 || !g_001a4458 || !source || w < 16 || h < 16 || w > 4096 || h > 4096) {
        V.panel = -1;
        return;
    }
    if (V.source != source) {
        V.source = source;                                             // also when the rest fails: only one try per source
        JNIEnv* env = nullptr;
        bool attached = false;
        if (g_001a4458->GetEnv((void**)&env, JNI_VERSION_1_6) != JNI_OK) attached = g_001a4458->AttachCurrentThread(&env, nullptr) == JNI_OK;
        if (!env) return;                                              // the panel number stays set, even without a swapchain
        bool ok = true;
        if (V.swapchain && (V.size.width != w || V.size.height != h)) {
            if (const auto destroy = REAL_XR(xrDestroySwapchain)) destroy(V.swapchain);
            V.swapchain = XR_NULL_HANDLE;                              // UNSURE: V.surface is not released here (leak of a global reference)
        }
        if (!V.swapchain) ok = fn_00156abc_createSurfaceSwapchain(env, w, h, &V.swapchain, &V.surface);
        if (ok) {
            V.size = {w, h};
            LiveThreadArgs* a = new LiveThreadArgs{env->NewGlobalRef(V.surface), source};
            pthread_t t = 0;
            if (pthread_create(&t, nullptr, fn_0015d71c_liveSurfaceThread, a) == 0) {
                pthread_detach(t);
            } else {
                env->DeleteGlobalRef(a->surface);
                delete a;
            }
        }
        if (attached) g_001a4458->DetachCurrentThread();
    }
    if (!V.swapchain) V.panel = -1;
}

// ---------------------------------------------------------------- windows

struct Image { XrSwapchain chain; XrRect2Di rect; };

// Part of a picture that a window shows. false: there is no picture
// @0013d130..0013d2a8
static bool imageOf(const SceneQuadFields& q, Image* out) {
    if (q.surface < 1) {
        const int W = g_001a4900[0], H = g_001a4900[1];
        const int x = std::max(roundI(q.u0 * (float)W), 0), y = std::max(roundI(q.v0 * (float)H), 0);
        out->chain = g_001a4918;                                       // not tested for null
        out->rect = {{x, y}, {std::max(std::min(roundI(q.u1 * (float)W), W) - x, 1), std::max(std::min(roundI(q.v1 * (float)H), H) - y, 1)}};
        return true;
    }
    const Panel& p = g_0019aae8[q.surface - 1];
    if (!p.swapchain) return false;
    // Odd: only the size of the cut-out is used, it always starts in the upper left corner
    const int w = std::max(roundI((q.u1 - q.u0) * (float)p.texW), 1), h = std::max(roundI((q.v1 - q.v0) * (float)p.texH), 1);
    out->chain = p.swapchain;
    out->rect = {{0, g_0019a3c8 == 1 ? p.texH - h : 0}, {w, h}};
    return true;
}

// Colour and sharpness of one layer. Returns what goes into its `next`
// @0013d2ac..0013d3a8
static const void* decorate(const FrameLocals& L, int slot, const SceneQuadFields& q, float fade, float laser) {
    const float a = fminf(fade * q.alpha * (q.flag1 ? laser : 1.0f), 1.0f);
    XrCompositionLayerColorScaleBiasKHR& c = g_001a1c20[slot];
    c = {XR_TYPE_COMPOSITION_LAYER_COLOR_SCALE_BIAS_KHR, nullptr,
         {q.r * L.r * a, q.g * L.g * a, q.b * L.b * a, a}, {L.biasR * a, L.biasG * a, L.biasB * a, 0}};
    const void* next = g_0019a4cb ? &c : nullptr;
    if (g_0019a4ca) {
        g_001a5230[slot] = {XR_TYPE_COMPOSITION_LAYER_SETTINGS_FB, next, XR_COMPOSITION_LAYER_SETTINGS_QUALITY_SUPER_SAMPLING_BIT_FB};
        next = &g_001a5230[slot];
    }
    return next;
}

static Vec3 unitOr010(Vec3 v) {                                        // the fallback (0,1,0) is used for every axis, also for x
    const float l = length(v);
    return l > 1e-6f ? v * (1.0f / l) : Vec3{0, 1, 0};
}

// x0, x1: along the arc; y0 below, y1 above
// @0013d3a8..0013dbf8
static const XrCompositionLayerBaseHeader* shape(int slot, const SceneQuadFields& q, float x0, float x1, float y0, float y1,
                                                 const Image& image, const void* next) {
    const Vec3 right{q.world[0], q.world[1], q.world[2]}, up{q.world[4], q.world[5], q.world[6]};
    const Vec3 forward{q.world[8], q.world[9], q.world[10]}, origin{q.world[12], q.world[13], q.world[14]};
    const float R = q.radius, cx = (x0 + x1) * 0.5f, cy = (y0 + y1) * 0.5f;

    if (R > 0.0f && q.tilt == 0.0f && g_0019a4c8 && (x1 - x0) / R < 3.0f) {
        const float scale = length(right);
        const Quat rot = mul(fn_00151a54_quatFromAxes(unitOr010(right), unitOr010(up)), aboutY(-(cx / R)));
        XrCompositionLayerCylinderKHR& l = g_0019f840[slot];
        l = {XR_TYPE_COMPOSITION_LAYER_CYLINDER_KHR, next, XR_COMPOSITION_LAYER_BLEND_TEXTURE_SOURCE_ALPHA_BIT, g_0019a4d8,
             XR_EYE_VISIBILITY_BOTH, {image.chain, image.rect, 0}, pose(rot, origin + forward * R + up * cy),
             R * scale, (x1 - x0) / R, (x1 - x0) / (y1 - y0)};
        return header(&l);
    }

    // A flat rectangle in place of a tilted, strongly bent or unsupported cylinder
    const float s = sinf(q.tilt), c = cosf(q.tilt);
    const auto at = [&](float x, float y) {
        float X = x, Z = s * y;
        if (R > 0.0f) {
            const float r = R - s * y;
            X = r * sinf(x / R);
            Z = R - r * cosf(x / R);
        }
        return origin + right * X + up * (c * y) + forward * Z;
    };
    const Vec3 left = at(x0, cy), rightSide = at(x1, cy), middle = at(cx, cy);
    const Vec3 across = rightSide - left;
    const Vec3 xAxis = unitOr010(across);
    Vec3 high = at(cx, y1) - at(cx, y0);
    high = high - xAxis * dot(high, xAxis);
    const Quat rot = fn_00151a54_quatFromAxes(xAxis, unitOr010(high));
    XrCompositionLayerQuad& l = g_001a0a30[slot];
    l = {XR_TYPE_COMPOSITION_LAYER_QUAD, next, XR_COMPOSITION_LAYER_BLEND_TEXTURE_SOURCE_ALPHA_BIT, g_0019a4d8,
         XR_EYE_VISIBILITY_BOTH, {image.chain, image.rect, 0},
         pose(rot, (left + rightSide) * 0.16666667f + middle * 0.6666667f),    // mean depth of the arc
         {length(across), length(high)}};
    return header(&l);
}

// @0013cd60..0013dcf8
void m1396a4_menuItems(FrameLocals& L) {
    const float fade = g_0019a760 ? 1.0f : g_0019a764;
    const LiveLayer& V = g_0018f508;
    {
        std::lock_guard<std::mutex> lock(g_0019d7dc.lock);
        g_001a23d0 = g_0019d7dc.state;
    }
    const SceneState& S = g_001a23d0;
    // Keep one layer for the hands, four for the walls and one for the live picture: 16 is the limit
    const int room = (g_001a4410 ? 11 : 15) - (int)L.layers.size() - (V.panel >= 0 ? 1 : 0);
    if (!S.valid || room <= 0) return;

    int index[40];                                                     // windows to draw, in their order
    float area[40];
    int n = 0;
    for (int i = 0; i < (int)S.count; i++) {
        const SceneQuadFields& q = fields(S.quads[i]);
        if (!(fade * q.alpha * (q.flag1 ? S.laser : 1.0f) > 0.004f) || !(q.x1 - q.x0 >= 0.0001f) || !(q.y1 - q.y0 >= 0.0001f)) continue;
        const float scale = length({q.world[0], q.world[1], q.world[2]});
        index[n] = i;
        area[n++] = scale * (q.x1 - q.x0) * (q.y1 - q.y0) * scale;
    }
    while (n > room) {                                                 // too many: the smallest windows are left out
        int least = 0;
        for (int i = 1; i < n; i++) if (area[i] < area[least]) least = i;
        for (int i = least; i + 1 < n; i++) { index[i] = index[i + 1]; area[i] = area[i + 1]; }
        n--;
    }

    bool liveDone = false;
    for (int i = 0; i < n; i++) {
        const SceneQuadFields& q = fields(S.quads[index[i]]);
        // The live picture lies under the first window that shows its panel
        if (!liveDone && q.surface > 0 && q.surface - 1 == V.panel) {
            const float du = q.u1 - q.u0, dv = q.v1 - q.v0;
            if (du > 0.0001f && dv > 0.0001f) {
                liveDone = true;
                const float dx = q.x1 - q.x0, dy = q.y1 - q.y0;
                const float x0 = q.x0 + dx * (V.left - q.u0) / du, x1 = q.x0 + dx * (V.right - q.u0) / du;
                const float y1 = q.y0 + (1.0f - (V.top - q.v0) / dv) * dy, y0 = q.y0 + (1.0f - (V.bottom - q.v0) / dv) * dy;
                const void* next = decorate(L, 40, q, fade, S.laser);
                L.layers.push_back(shape(40, q, x0, x1, y0, y1, {V.swapchain, {{0, 0}, V.size}}, next));
            }
        }
        Image image;
        if (!imageOf(q, &image)) continue;
        const void* next = decorate(L, i, q, fade, S.laser);
        L.layers.push_back(shape(i, q, q.x0, q.x1, q.y0, q.y1, image, next));
    }
}
