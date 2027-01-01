// EGL context, OpenXR session with swapchains and passthrough, session events, video encoder surface.
#include <unistd.h>
#include "part1_startup.h"
void fn_00161584();                                   // part 2, called when a session begins (resets input state)
void fn_0018bc78_resize(std::vector<float>*, size_t); // library: vector::__append

// @0015f110  Window surface for phone mode. Returns false and keeps the old surface on failure.
bool fn_0015f110_createWindowSurface(ANativeWindow* w) {
    if (!w || !g_001c03e8 || !g_001c03f8) return false;
    EGLint fmt;
    if (eglGetConfigAttrib(g_001c03e8, g_001c03f0, EGL_NATIVE_VISUAL_ID, &fmt) && fmt)
        ANativeWindow_setBuffersGeometry(w, 0, 0, fmt);
    EGLSurface s = eglCreateWindowSurface(g_001c03e8, g_001c03f0, w, nullptr);
    if (!s) { LOGW("eglCreateWindowSurface failed: 0x%x", eglGetError()); return false; }
    if (g_001c0400) { eglMakeCurrent(g_001c03e8, 0, 0, 0); eglDestroySurface(g_001c03e8, g_001c0400); }
    g_001c0408 = false; g_001c0400 = s;
    eglMakeCurrent(g_001c03e8, s, s, g_001c03f8);
    eglSwapInterval(g_001c03e8, 1);
    eglQuerySurface(g_001c03e8, g_001c0400, EGL_WIDTH, &g_001c0d5c);
    eglQuerySurface(g_001c03e8, g_001c0400, EGL_HEIGHT, &g_001c0d60);
    return true;
}

// @001445c8  recordable: ask for a config that can also draw into the video encoder. Headset only.
void fn_001445c8_initEgl(bool recordable) {
    g_001c03e8 = eglGetDisplay(EGL_DEFAULT_DISPLAY);
    if (!g_001c03e8 || !eglInitialize(g_001c03e8, nullptr, nullptr)) { LOGE("eglInitialize failed"); return; }
    g_001c0409 = false;
    EGLint n = 0;
    auto choose = [&](const EGLint* a) { return eglChooseConfig(g_001c03e8, a, &g_001c03f0, 1, &n) && n >= 1; };
    if (!g_001c0d58) {                                                          // phone: window surface
        static const EGLint p1[] = {EGL_RED_SIZE, 8, EGL_GREEN_SIZE, 8, EGL_BLUE_SIZE, 8, EGL_ALPHA_SIZE, 8, EGL_DEPTH_SIZE, 24,
            EGL_SAMPLE_BUFFERS, 0, EGL_SAMPLES, 0, EGL_RENDERABLE_TYPE, EGL_OPENGL_ES3_BIT, EGL_SURFACE_TYPE, EGL_WINDOW_BIT, EGL_NONE};
        static const EGLint p2[] = {EGL_RED_SIZE, 8, EGL_GREEN_SIZE, 8, EGL_BLUE_SIZE, 8, EGL_ALPHA_SIZE, 8, EGL_DEPTH_SIZE, 16,
            EGL_SAMPLE_BUFFERS, 0, EGL_SAMPLES, 0, EGL_RENDERABLE_TYPE, EGL_OPENGL_ES3_BIT, EGL_SURFACE_TYPE, EGL_WINDOW_BIT, EGL_NONE};
        static const EGLint p3[] = {EGL_RED_SIZE, 8, EGL_GREEN_SIZE, 8, EGL_BLUE_SIZE, 8, EGL_DEPTH_SIZE, 16,
            EGL_SAMPLE_BUFFERS, 0, EGL_SAMPLES, 0, EGL_RENDERABLE_TYPE, EGL_OPENGL_ES2_BIT, EGL_SURFACE_TYPE, EGL_WINDOW_BIT, EGL_NONE};
        if (!choose(p1) && !choose(p2)) choose(p3);
    } else {                                                                    // headset: pbuffer (16 x 16), no depth
        static const EGLint h1[] = {EGL_RED_SIZE, 8, EGL_GREEN_SIZE, 8, EGL_BLUE_SIZE, 8, EGL_ALPHA_SIZE, 8, EGL_DEPTH_SIZE, 0,
            EGL_SAMPLE_BUFFERS, 0, EGL_SAMPLES, 0, EGL_RENDERABLE_TYPE, EGL_OPENGL_ES3_BIT,
            EGL_SURFACE_TYPE, EGL_PBUFFER_BIT | EGL_WINDOW_BIT, EGL_RECORDABLE_ANDROID, 1, EGL_NONE};
        static const EGLint h2[] = {EGL_RED_SIZE, 8, EGL_GREEN_SIZE, 8, EGL_BLUE_SIZE, 8, EGL_ALPHA_SIZE, 8, EGL_DEPTH_SIZE, 0,
            EGL_SAMPLE_BUFFERS, 0, EGL_SAMPLES, 0, EGL_RENDERABLE_TYPE, EGL_OPENGL_ES3_BIT,
            EGL_SURFACE_TYPE, EGL_PBUFFER_BIT | EGL_WINDOW_BIT, EGL_NONE};
        static const EGLint h3[] = {EGL_RED_SIZE, 8, EGL_GREEN_SIZE, 8, EGL_BLUE_SIZE, 8, EGL_ALPHA_SIZE, 8, EGL_DEPTH_SIZE, 0,
            EGL_SAMPLE_BUFFERS, 0, EGL_SAMPLES, 0, EGL_RENDERABLE_TYPE, EGL_OPENGL_ES2_BIT, EGL_SURFACE_TYPE, EGL_PBUFFER_BIT, EGL_NONE};
        if (recordable && choose(h1)) g_001c0409 = true;
        else if (!choose(h2)) choose(h3);
    }
    if (n < 1) { LOGE("eglChooseConfig failed"); return; }
    const EGLint c3[] = {EGL_CONTEXT_CLIENT_VERSION, 3, EGL_NONE}, c2[] = {EGL_CONTEXT_CLIENT_VERSION, 2, EGL_NONE};
    g_001c03f8 = eglCreateContext(g_001c03e8, g_001c03f0, nullptr, c3);
    if (!g_001c03f8) g_001c03f8 = eglCreateContext(g_001c03e8, g_001c03f0, nullptr, c2);
    if (!g_001c03f8) { LOGE("eglCreateContext failed"); return; }
    g_001c0408 = false;
    if (!g_001c0d58 && g_001bc010 && g_001bc010->window) fn_0015f110_createWindowSurface(g_001bc010->window);
    if (!g_001c0400) {
        const EGLint pb[] = {EGL_WIDTH, 16, EGL_HEIGHT, 16, EGL_NONE};
        g_001c0400 = eglCreatePbufferSurface(g_001c03e8, g_001c03f0, pb);
        g_001c0408 = g_001c0400 != 0;
        if (g_001c0400) eglMakeCurrent(g_001c03e8, g_001c0400, g_001c0400, g_001c03f8);
        if (!g_001c0400) { LOGE("EGL surface creation failed"); return; }
    }
    const char* ext = (const char*)glGetString(GL_EXTENSIONS);
    g_001c042c = 0; g_001c0410 = nullptr; g_001c0418 = nullptr;
    g_001c0420 = (PFNEGLPRESENTATIONTIMEANDROIDPROC)eglGetProcAddress("eglPresentationTimeANDROID");
    g_001c040a = false; g_001c0428 = false;
    if (ext) {
        if (strstr(ext, "GL_EXT_multisampled_render_to_texture")) {
            GLint m = 0; glGetIntegerv(GL_MAX_SAMPLES, &m);
            while (glGetError()) {}
            if (m > 1) {
                g_001c0410 = (PFNGLFRAMEBUFFERTEXTURE2DMULTISAMPLEEXTPROC)eglGetProcAddress("glFramebufferTexture2DMultisampleEXT");
                g_001c0418 = (PFNGLRENDERBUFFERSTORAGEMULTISAMPLEEXTPROC)eglGetProcAddress("glRenderbufferStorageMultisampleEXT");
                if (!g_001c0410 || !g_001c0418) { g_001c0410 = nullptr; g_001c0418 = nullptr; }
                else g_001c042c = m > 3 ? 4 : m;
            }
        }
        g_001c0428 = strstr(ext, "GL_EXT_texture_filter_anisotropic") != nullptr;
        g_001c040a = strstr(ext, "GL_KHR_texture_compression_astc_ldr") != nullptr;
    }
    GLint mt = 0x1000; glGetIntegerv(GL_MAX_TEXTURE_SIZE, &mt);
    if (mt > 0x1ff) g_001c040c = mt;
    LOGI("GL: %s, xr=%d, recordable=%d, msaa=%d, astc=%d, maxTex=%d, win=%dx%d", glGetString(GL_RENDERER), g_001c0d58,
         g_001c0409, g_001c042c, g_001c040a, g_001c040c, g_001c0d5c, g_001c0d60);
}

static void xrCheck(XrResult r, const char* what, int line) { if (r < 0) LOGE("%s failed: %d (line %d)", what, r, line); }

// @00144ac0  Session, spaces, eye swapchains, action spaces, passthrough, refresh rates.
bool fn_00144ac0_initSession() {
    PFN_xrGetOpenGLESGraphicsRequirementsKHR req = nullptr;
    xrGetInstanceProcAddr(g_001c0438, "xrGetOpenGLESGraphicsRequirementsKHR", (PFN_xrVoidFunction*)&req);
    XrGraphicsRequirementsOpenGLESKHR gr{XR_TYPE_GRAPHICS_REQUIREMENTS_OPENGL_ES_KHR};
    if (req) req(g_001c0438, g_001c0440, &gr);                                  // result is not checked
    XrGraphicsBindingOpenGLESAndroidKHR gb{XR_TYPE_GRAPHICS_BINDING_OPENGL_ES_ANDROID_KHR};
    gb.display = g_001c03e8; gb.config = g_001c03f0; gb.context = g_001c03f8;
    XrSessionCreateInfo sc{XR_TYPE_SESSION_CREATE_INFO}; sc.next = &gb; sc.systemId = g_001c0440;
    XrResult r = XR_ERROR_RUNTIME_FAILURE;
    for (int i = 1; i <= 3; i++) {
        r = xrCreateSession(g_001c0438, &sc, &g_001c0448);
        if (r >= 0) break;
        LOGW("xrCreateSession attempt %d failed (%d); retrying", i, r);
        usleep(120000);
    }
    if (r < 0) { LOGE("xrCreateSession failed (%d)", r); return false; }

    uint32_t n = 0;
    xrEnumerateReferenceSpaces(g_001c0448, 0, &n, nullptr);
    std::vector<XrReferenceSpaceType> spaces(n);
    xrEnumerateReferenceSpaces(g_001c0448, n, &n, spaces.data());
    auto has = [&](XrReferenceSpaceType t) { for (auto s : spaces) if (s == t) return true; return false; };
    XrReferenceSpaceCreateInfo rs{XR_TYPE_REFERENCE_SPACE_CREATE_INFO};
    rs.poseInReferenceSpace.orientation.w = 1.0f;
    if (g_001c0468 && has(XR_REFERENCE_SPACE_TYPE_LOCAL_FLOOR_EXT)) rs.referenceSpaceType = XR_REFERENCE_SPACE_TYPE_LOCAL_FLOOR_EXT;
    else if (has(XR_REFERENCE_SPACE_TYPE_STAGE)) rs.referenceSpaceType = XR_REFERENCE_SPACE_TYPE_STAGE;
    else { rs.referenceSpaceType = XR_REFERENCE_SPACE_TYPE_LOCAL; rs.poseInReferenceSpace.position.y = -1.6f; }
    xrCheck(xrCreateReferenceSpace(g_001c0448, &rs, &g_001c0458), "xrCreateReferenceSpace(G.session, &rs, &G.appSpace)", 0xbc3);
    XrReferenceSpaceCreateInfo vs{XR_TYPE_REFERENCE_SPACE_CREATE_INFO};
    vs.referenceSpaceType = XR_REFERENCE_SPACE_TYPE_VIEW; vs.poseInReferenceSpace.orientation.w = 1.0f;
    xrCheck(xrCreateReferenceSpace(g_001c0448, &vs, &g_001c0460), "xrCreateReferenceSpace(G.session, &vs, &G.viewSpace)", 0xbc7);

    // colour format: GL_SRGB8_ALPHA8, else GL_RGBA8, else the first one of the runtime
    xrEnumerateSwapchainFormats(g_001c0448, 0, &n, nullptr);
    std::vector<int64_t> formats(n);
    xrEnumerateSwapchainFormats(g_001c0448, n, &n, formats.data());
    g_001c0488 = formats.empty() ? GL_RGBA8 : formats[0];
    bool srgb = false, rgba = false;
    for (int64_t f : formats) { srgb |= f == GL_SRGB8_ALPHA8; rgba |= f == GL_RGBA8; }
    if (srgb) g_001c0488 = GL_SRGB8_ALPHA8; else if (rgba) g_001c0488 = GL_RGBA8;
    g_001c0490 = g_001c0488 == GL_SRGB8_ALPHA8;

    for (int i = 0; i < 2; i++) g_001c0530[i] = {XR_TYPE_VIEW_CONFIGURATION_VIEW};
    xrEnumerateViewConfigurationViews(g_001c0438, g_001c0440, XR_VIEW_CONFIGURATION_TYPE_PRIMARY_STEREO, 0, &n, nullptr);
    uint32_t got = 0;
    if (n >= 2) xrEnumerateViewConfigurationViews(g_001c0438, g_001c0440, XR_VIEW_CONFIGURATION_TYPE_PRIMARY_STEREO, 2, &got, g_001c0530);
    if (n < 2 || got < 2 || g_001c0530[0].recommendedImageRectWidth == 0)
        for (auto& v : g_001c0530) { v.recommendedImageRectWidth = 1832; v.maxImageRectWidth = 4096;
                                     v.recommendedImageRectHeight = 1920; v.maxImageRectHeight = 4096; }

    for (int e = 0; e < 2; e++) {
        const XrViewConfigurationView& v = g_001c0530[e];
        EyeTarget& t = g_001c04a0[e];
        // size above the recommended one: 1.3 below 1650 px width, 1.12 below 1900, else 1.05; at most 2240 x 2368,
        // a multiple of 16, at least 640
        float k = v.recommendedImageRectWidth < 1650 ? 1.3f : (v.recommendedImageRectWidth < 1900 ? 1.12f : 1.05f);
        auto fit = [&](uint32_t rec, uint32_t max, uint32_t cap) {
            uint32_t lim = max == 0 ? cap : (max < cap ? max : cap);
            uint32_t s = (uint32_t)(rec * k);
            s = (s < lim ? s : lim) & ~15u;
            return (int)(s > 640 ? s : 640);
        };
        t.w = fit(v.recommendedImageRectWidth, v.maxImageRectWidth, 2240);
        t.h = fit(v.recommendedImageRectHeight, v.maxImageRectHeight, 2368);
        if (e == 0) { g_001c0c34 = t.w; g_001c0c38 = t.h; }
        XrSwapchainCreateInfo ci{XR_TYPE_SWAPCHAIN_CREATE_INFO};
        ci.usageFlags = XR_SWAPCHAIN_USAGE_COLOR_ATTACHMENT_BIT | XR_SWAPCHAIN_USAGE_SAMPLED_BIT;       // 0x21
        ci.format = g_001c0488; ci.sampleCount = 1; ci.width = t.w; ci.height = t.h;
        ci.faceCount = ci.arraySize = ci.mipCount = 1;
        r = xrCreateSwapchain(g_001c0448, &ci, &t.swapchain);
        if (r < 0) {                                                            // once more with the recommended size
            auto plain = [](uint32_t x) { x &= ~15u; return x < 641 ? 640u : x; };
            t.w = ci.width = plain(v.recommendedImageRectWidth); t.h = ci.height = plain(v.recommendedImageRectHeight);
            r = xrCreateSwapchain(g_001c0448, &ci, &t.swapchain);
            if (r < 0) { LOGE("xrCreateSwapchain eye %d failed (%d)", e, r); return false; }
        }
        uint32_t c = 0;
        xrEnumerateSwapchainImages(t.swapchain, 0, &c, nullptr);
        if (!c) { LOGE("xrEnumerateSwapchainImages returned 0 for eye %d", e); return false; }
        t.images.resize(c, {XR_TYPE_SWAPCHAIN_IMAGE_OPENGL_ES_KHR});            // @0015f7b4
        xrEnumerateSwapchainImages(t.swapchain, c, &c, (XrSwapchainImageBaseHeader*)t.images.data());
        glGenRenderbuffers(1, &t.depth);
        glBindRenderbuffer(GL_RENDERBUFFER, t.depth);
        while (glGetError()) {}
        bool done = false;
        if (g_001c0418 && g_001c042c > 1) {
            g_001c0418(GL_RENDERBUFFER, g_001c042c, GL_DEPTH_COMPONENT24, t.w, t.h);
            done = glGetError() == 0;
            if (!done) {
                LOGW("%dx MSAA depth failed for %ux%u; falling back to 1x depth", g_001c042c, t.w, t.h);
                g_001c042c = 0; g_001c0410 = nullptr; g_001c0418 = nullptr;
            }
        }
        if (!done) glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT24, t.w, t.h);
    }

    for (Controller& h : g_001c0610) {
        XrActionSpaceCreateInfo as{XR_TYPE_ACTION_SPACE_CREATE_INFO};
        as.poseInActionSpace.orientation.w = 1.0f; as.subactionPath = h.path;
        as.action = g_001c0588;
        xrCheck(xrCreateActionSpace(g_001c0448, &as, &h.aimSpace), "xrCreateActionSpace(G.session, &as, &h.aimSpace)", 0xc14);
        as.action = g_001c0590;
        xrCheck(xrCreateActionSpace(g_001c0448, &as, &h.gripSpace), "xrCreateActionSpace(G.session, &as, &h.gripSpace)", 0xc16);
    }
    XrSessionActionSetsAttachInfo at{XR_TYPE_SESSION_ACTION_SETS_ATTACH_INFO};
    at.countActionSets = 1; at.actionSets = &g_001c0580;
    xrCheck(xrAttachSessionActionSets(g_001c0448, &at), "xrAttachSessionActionSets(G.session, &at)", 0xc1b);

    if (g_001c0469) {
#define GET(name, var) xrGetInstanceProcAddr(g_001c0438, name, (PFN_xrVoidFunction*)&var)
        GET("xrCreatePassthroughFB", g_001c07a0);       GET("xrDestroyPassthroughFB", g_001c07a8);
        GET("xrPassthroughStartFB", g_001c07b0);        GET("xrPassthroughPauseFB", g_001c07b8);
        GET("xrCreatePassthroughLayerFB", g_001c07c0);  GET("xrDestroyPassthroughLayerFB", g_001c07c8);
        GET("xrPassthroughLayerResumeFB", g_001c07d0);  GET("xrPassthroughLayerPauseFB", g_001c07d8);
        GET("xrPassthroughLayerSetStyleFB", g_001c07e0);
        XrPassthroughCreateInfoFB pc{XR_TYPE_PASSTHROUGH_CREATE_INFO_FB};       // flags 0: not running at creation
        if (!g_001c07a0 || !g_001c07c0 || g_001c07a0(g_001c0448, &pc, &g_001c0788) < 0) g_001c0469 = false;
        else {
            XrPassthroughLayerCreateInfoFB lc{XR_TYPE_PASSTHROUGH_LAYER_CREATE_INFO_FB};
            lc.passthrough = g_001c0788;                                        // flags 0, purpose 0 = reconstruction
            if (g_001c07c0(g_001c0448, &lc, &g_001c0790) < 0) {
                if (g_001c07a8 && g_001c0788) g_001c07a8(g_001c0788);
                g_001c0469 = false; g_001c0790 = 0; g_001c0788 = 0;
            }
        }
    }
    fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc060, g_001c0469);       // setPassthroughAvailable
    fn_0014456c_clearException();

    if (g_001c046e) {
        PFN_xrEnumerateDisplayRefreshRatesFB en = nullptr; PFN_xrRequestDisplayRefreshRateFB rq = nullptr;
        GET("xrEnumerateDisplayRefreshRatesFB", en); GET("xrRequestDisplayRefreshRateFB", rq);
        GET("xrGetDisplayRefreshRateFB", g_001c07f8);
        if (en && rq) {
            g_001c07f0 = rq;
            if (en(g_001c0448, 0, &n, nullptr) >= 0 && n && n < 64) {
                g_001c0808.resize(n);
                en(g_001c0448, n, &n, g_001c0808.data());
            }
            std::string s; char b[16];
            for (float f : g_001c0808) { snprintf(b, 16, "%.0f ", f); s += b; }
            LOGI("available display refresh rates: %sHz", s.c_str());
        }
    }
    if (g_001c046f) GET("xrPerfSettingsSetPerformanceLevelEXT", g_001c0800);
#undef GET
    return true;
}

// Passthrough objects again, when they are missing at the start of a session (they are destroyed in STOPPING).
static void recreatePassthrough() {
    if (!g_001c0469 || !g_001c07a0 || !g_001c07c0) return;
    if (!g_001c0788) {
        XrPassthroughCreateInfoFB pc{XR_TYPE_PASSTHROUGH_CREATE_INFO_FB};
        if (g_001c07a0(g_001c0448, &pc, &g_001c0788) < 0) { g_001c0788 = 0; return; }
    }
    if (!g_001c0790) {
        XrPassthroughLayerCreateInfoFB lc{XR_TYPE_PASSTHROUGH_LAYER_CREATE_INFO_FB}; lc.passthrough = g_001c0788;
        if (g_001c07c0(g_001c0448, &lc, &g_001c0790) < 0) g_001c0790 = 0;
    }
}
static XrResult beginSession() {
    XrSessionBeginInfo bi{XR_TYPE_SESSION_BEGIN_INFO};
    bi.primaryViewConfigurationType = XR_VIEW_CONFIGURATION_TYPE_PRIMARY_STEREO;
    return xrBeginSession(g_001c0448, &bi);
}
static void pausePassthrough() {
    if (g_001c0469 && g_001c0788 && g_001c0790 && g_001c0798) {
        g_001c07d8(g_001c0790); g_001c07b8(g_001c0788);
        g_001c0798 = false; g_001c07e8 = -1;
    }
}
static void destroyEye(EyeTarget& t) {
    for (auto& f : t.fbo) if (f.second) glDeleteFramebuffers(1, &f.second);
    t.fbo.clear();                                                              // @0015d7ac map tree delete
    if (t.depth) { glDeleteRenderbuffers(1, &t.depth); t.depth = 0; }
    if (t.swapchain) { xrDestroySwapchain(t.swapchain); t.swapchain = 0; }
    t.images.clear();
}

extern std::mutex g_001cf090;  extern bool g_001cf13b;   // guardian, see 0013d1a8
// @00148310  Handles all waiting OpenXR events.
void fn_00148310_pollXrEvents() {
    XrEventDataBuffer ev{XR_TYPE_EVENT_DATA_BUFFER};
    for (; xrPollEvent(g_001c0438, &ev) == XR_SUCCESS; ev = {XR_TYPE_EVENT_DATA_BUFFER}) {
        if (ev.type == XR_TYPE_EVENT_DATA_INSTANCE_LOSS_PENDING) ANativeActivity_finish(g_001bc010->activity);
        else if (ev.type == XR_TYPE_EVENT_DATA_REFERENCE_SPACE_CHANGE_PENDING) {
            g_001c0c31 = true;                                                  // recentre
            std::lock_guard<std::mutex> l(g_001cf090); g_001cf13b = true;
        } else if (ev.type == XR_TYPE_EVENT_DATA_SESSION_STATE_CHANGED) {
            int old = g_001c0450;
            g_001c0450 = ((XrEventDataSessionStateChanged*)&ev)->state;
            LOGI("XR state -> %d", g_001c0450);
            if ((old == XR_SESSION_STATE_FOCUSED) != (g_001c0450 == XR_SESSION_STATE_FOCUSED)) {
                fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc0d0, g_001c0450 == XR_SESSION_STATE_FOCUSED);   // focusChanged
                fn_0014456c_clearException();
            }
            switch (g_001c0450) {
            case XR_SESSION_STATE_READY:                                        // 2
                if (g_001c0454) break;
                if (g_001c03e8 && g_001c03f8 && g_001c0400) eglMakeCurrent(g_001c03e8, g_001c0400, g_001c0400, g_001c03f8);
                recreatePassthrough();
                { XrResult r = beginSession();
                  if (r < 0 && r != -14 /* XR_ERROR_SESSION_RUNNING */) { LOGW("xrBeginSession(READY) failed: %d", r); break; } }
                g_001c0454 = true; g_001c0c50 = 0; g_001bbbb0 = 1.0f; g_001c0798 = false;
                fn_00161584();
                if (g_001c0c30) g_001c0c31 = true;
                break;
            case XR_SESSION_STATE_SYNCHRONIZED: case XR_SESSION_STATE_VISIBLE: case XR_SESSION_STATE_FOCUSED:   // 3, 4, 5
                if (g_001c03e8 && g_001c03f8 && g_001c0400) eglMakeCurrent(g_001c03e8, g_001c0400, g_001c0400, g_001c03f8);
                g_001bbbb0 = 1.0f;
                if (g_001c0454) break;
                recreatePassthrough();
                { XrResult r = beginSession();
                  if (r < 0 && r != -14 /* XR_ERROR_SESSION_RUNNING */) { LOGW("xrBeginSession(VIS/FOC) failed: %d", r); break; } }
                g_001c0454 = true; g_001c0c50 = 0; g_001c0798 = false;
                fn_00161584();
                if (g_001c0c30) g_001c0c31 = true;
                break;
            case XR_SESSION_STATE_STOPPING:                                     // 6: frees the large objects
                pausePassthrough();
                if (g_001c0790 && g_001c07c8) { g_001c07c8(g_001c0790); g_001c0790 = 0; }
                if (g_001c0788 && g_001c07a8) { g_001c07a8(g_001c0788); g_001c0788 = 0; }
                if (g_001c0454) xrEndSession(g_001c0448);
                g_001c0454 = false; g_001c0798 = false; g_001c0c50 = 0;
                fn_0013c774_unloadEnvironment(&g_001cf380);
                g_001bbb94 = -1;                                                // the frame function loads it again
                if (g_001ce164) { glDeleteFramebuffers(1, &g_001ce164); g_001ce164 = 0; }
                if (g_001ce168) { glDeleteTextures(1, &g_001ce168); g_001ce168 = 0; }
                if (g_001ce3b8[0] || g_001ce3b8[1]) { glDeleteBuffers(2, g_001ce3b8); g_001ce3b8[0] = g_001ce3b8[1] = 0; }
                g_001cdf04 = false;
                destroyEye(g_001c04a0[0]); destroyEye(g_001c04a0[1]);
                g_001c0c32 = true;
                if (g_001c03e8 && eglGetCurrentContext() == g_001c03f8) { glFinish(); eglMakeCurrent(g_001c03e8, 0, 0, 0); }
                break;
            case XR_SESSION_STATE_LOSS_PENDING: case XR_SESSION_STATE_EXITING:  // 7, 8
                pausePassthrough();
                if (g_001c0454) xrEndSession(g_001c0448);
                g_001c0454 = false; g_001c0798 = false;
                ANativeActivity_finish(g_001bc010->activity);
                break;
            }
        }
    }
}

// @0015d590  Opens or closes the surface of the Java video encoder.
void fn_0015d590_recorder(bool on) {
    if (on && !g_001c0d38 && g_001c0409) {
        jobject s = fn_0015eed8_callObject(g_001bc018, g_001bc020, g_001bc080);  // getRecordSurface
        fn_0014456c_clearException();
        if (!s) return;
        g_001c0d40 = ANativeWindow_fromSurface(g_001bc018, s);
        g_001bc018->DeleteLocalRef(s);
        g_001c0d38 = eglCreateWindowSurface(g_001c03e8, g_001c03f0, g_001c0d40, nullptr);
        if (g_001c0d38) {
            eglQuerySurface(g_001c03e8, g_001c0d38, EGL_WIDTH, &g_001c0d48);
            eglQuerySurface(g_001c03e8, g_001c0d38, EGL_HEIGHT, &g_001c0d4c);
            g_001c0d50 = 0;
            LOGI("recording %dx%d", g_001c0d48, g_001c0d4c);
            return;
        }
        LOGE("encoder surface failed 0x%x", eglGetError());
    } else {
        if (on || !g_001c0d38) return;
        eglDestroySurface(g_001c03e8, g_001c0d38); g_001c0d38 = 0;
    }
    ANativeWindow_release(g_001c0d40); g_001c0d40 = nullptr;
    fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc088);                   // onRecordSurfaceReleased
    fn_0014456c_clearException();
}
