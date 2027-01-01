// fn_0014a984  one frame on the headset: input, Java frame(), panels, pointer, teleport, drawing, layers.
//
// WHY THIS IS IN PART 3: it is the one function that failed in the library-wide Ghidra run ("// FAILED" in v40shell.c).
// A second run with a longer limit gave pseudocode (about 7300 lines); that and the machine code are the source.
// The address belongs to part 1. It is ONE function in the binary; here it is divided into:
//   0014a984_frame.h                     names of the Java values, local variables, shared globals
//   0014a984_frame_headset.cpp           this file: order of the steps, swapchains, drawing of both eyes, layers
//   0014a984_a_direct_touch.cpp          touching panels with a finger
//   0014a984_b_mirror.cpp                mirror: hover, click, grab, carry
//   0014a984_c_move_resize_windows.cpp   v57 window frame, resize, move, exchange
//   0014a984_d_webxr.cpp                 WebXR / web video
//   0014a984_e_start_input_java.cpp      debug properties, controllers, hands, Java frame() and solidRects()
//   0014a984_f_layout_environment.cpp    fading, toast, recentre, layout, environment, refresh rate, passthrough
//   0014a984_g_views_scene.cpp           eye views, avatar, intro, world scale, field of view, resolution
//   0014a984_h_pointer_teleport.cpp      ray, boundary, Java pointer(), teleport
//
// STATE: complete, apart from the SteamVR and Rift code marked LEFT OUT. Conditions, constants and calls are those of the
// machine code; vector arithmetic is folded into helpers. Not run.
// Called by the main loop 00140540 when g_001c0d58 (OpenXR) is set and the session runs (g_001c0454).
// The phone renderer has its own frame function, fn_00156c3c.
#include "0014a984_frame.h"

extern int32_t g_001bbde4[2];              // size of the warp targets (001753b4); 0 = build them again
extern GLuint  g_001bbdcc[2], g_001bbdd4[2];               // warp targets: framebuffer, texture
extern GLuint  g_001bbdac;  extern GLint g_001bbdb4, g_001bbdb8, g_001bbdbc, g_001bbdc0, g_001bbdc4, g_001bbdc8;
                                           // warp program: uTex uRealTan uGameTan uSubRect uWarpX uWarpY
extern GLuint  g_001cf054;  extern GLint g_001cf064;       // dot grid: program, uTan
extern GLuint  g_001ce36c;                 // empty VAO
extern float   g_001ce2b0[2];              // [0] dimming by the SteamVR menu, always 0 here
extern bool    g_001cdf4e;                 // the first frame was shown

void fn_0016c65c();
void fn_00176cc8(float left, float right, float up, float down, float n, float f, float* m);
void fn_001641d8(Vec3 p, Quat q, float* m);
void fn_0013c044_mulMat(Mat4* out, const Mat4* a, const Mat4* b);
Mat4 fn_0013bf7c_trs(Vec3 t, Quat r, Vec3 s);
void fn_00175b64(float offsetY, const float* viewProj, bool overlay);
bool fn_001753b4(unsigned eye, int w, int h);  GLuint fn_00175810(unsigned eye, GLuint texture);
float fn_00176dac(float a, float zoom);
void fn_00176df4(Vec3 eye, float fade, double time, const float* viewProj, int mode);
bool fn_00176f80(Vec3 eye, float fade, const float* viewProj);
void fn_001784e4(Vec3 eye, const float* viewProj);
void fn_0017918c(Vec3 eye, const float* viewProj, unsigned level0);
void fn_00179650(float alpha, const float* viewProj);
void fn_00179ad0(unsigned eye, const XrView* view);
void fn_0017a184(Vec3 eye, float alpha, const float* viewProj);
void fn_0017a928(float w, float h, const float* viewProj, const HomePose* at);
void fn_0017ac08(const float* viewProj, bool active);
void fn_0017aea8(Vec3 eye, const float* viewProj);
void fn_0017d724(Vec3 eye, float alpha, const float* viewProj, bool handsOn);
void fn_0017d934(Vec3 eye, const float* viewProj, const float* alpha, bool handsOn);
void fn_0017ddfc(Vec3 eye, const float* viewProj, const float* alpha, bool handsOn);
void fn_0017e174(Vec3 eye, float alpha, float light, const float* viewProj);
void fn_0017eff0(Vec3 eye, const float* viewProj, const PointerDraw* p);
void fn_001801dc();  void fn_00180308();  void fn_00180448(int filter);  void fn_001805dc(float alpha);
void fn_00180744(int w, int h);
void fn_001808f0(GLuint texture, int w, int h, int64_t time);
void fn_00180aec(GLuint texture, int w, int h);
const XrView* a984_webXrView(int eye);                     // part d
void a984_drawWebVideo(const FrameLocals&, int eye);       // part d

// ---------------------------------------------------------------------------------------------------------
// Builds the eye swapchains again: after a wake, or after a change of the resolution
void a984_rebuildSwapchains() {
    if (!g_001c0c32 || g_001c0448 == XR_NULL_HANDLE) return;
    g_001c0c32 = false;
    g_001bbde4[0] = g_001bbde4[1] = 0;
    if (g_001c03e8 && g_001c03f8 && g_001c0400) eglMakeCurrent(g_001c03e8, g_001c0400, g_001c0400, g_001c03f8);
    for (int e = 0; e < 2; e++) {
        EyeTarget& t = g_001c04a0[e];
        for (auto& entry : t.fbo) if (entry.second) glDeleteFramebuffers(1, &entry.second);
        t.fbo.clear();
        if (t.depth) { glDeleteRenderbuffers(1, &t.depth); t.depth = 0; }
        if (t.swapchain) { xrDestroySwapchain(t.swapchain); t.swapchain = XR_NULL_HANDLE; }
        *((uint8_t*)&t + 0x44) = 0;                                          // +44: multisampling failed for this eye (00175810)
        t.images.clear();
        if (t.w <= 0 || t.h <= 0) continue;

        XrSwapchainCreateInfo ci = {XR_TYPE_SWAPCHAIN_CREATE_INFO};
        ci.usageFlags = XR_SWAPCHAIN_USAGE_COLOR_ATTACHMENT_BIT | XR_SWAPCHAIN_USAGE_SAMPLED_BIT;
        ci.format = g_001c0488;
        ci.sampleCount = 1; ci.width = t.w; ci.height = t.h; ci.faceCount = 1; ci.arraySize = 1; ci.mipCount = 1;
        const XrResult r = xrCreateSwapchain(g_001c0448, &ci, &t.swapchain);
        if (r < 0) LOGE("recreateEyeSwapchains eye %d failed: %d", e, r);
        else {
            uint32_t n = 0;
            xrEnumerateSwapchainImages(t.swapchain, 0, &n, nullptr);
            t.images.resize(n, {XR_TYPE_SWAPCHAIN_IMAGE_OPENGL_ES_KHR});
            xrEnumerateSwapchainImages(t.swapchain, n, &n, (XrSwapchainImageBaseHeader*)t.images.data());
        }

        glGenRenderbuffers(1, &t.depth);
        glBindRenderbuffer(GL_RENDERBUFFER, t.depth);
        while (glGetError() != GL_NO_ERROR) {}
        if (g_001c0418 && g_001c042c > 1) {
            g_001c0418(GL_RENDERBUFFER, g_001c042c, GL_DEPTH_COMPONENT24, t.w, t.h);
            if (glGetError() == GL_NO_ERROR) continue;
            LOGW("%dx MSAA depth failed for %ux%u; falling back to 1x depth", g_001c042c, t.w, t.h);
            g_001c042c = 0; g_001c0410 = nullptr; g_001c0418 = nullptr;
        }
        glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT24, t.w, t.h);
    }
    LOGI("Eye swapchains recreated cleanly after wake");
}

// ---------------------------------------------------------------------------------------------------------
// Panels ease to their targets
static void easePanels(FrameLocals& f) {
    f.k12 = ease(12.0f, f.dt);
    for (int i = 0; i < 8; i++) {
        if (i == g_001bbc00 || (i == g_001bbc08 && g_001c0c58 < g_001ce418)) continue;
        Panel& w = g_001c0830[i];
        w.pos = w.pos + (w.toPos - w.pos) * f.k12;
        w.rot = fn_0013bf08(w.rot, w.toRot, f.k12);                          // inlined in the binary
        w.scale += f.k12 * (w.toScale - w.scale);
    }
}

static float widen(float a, float w, float k, float e, float base) { return a * (base + 1.0f + powf(fmaxf(fabsf(a) / w, 1e-6f), e - 1.0f) * k); }
static XrFovf usableFov(XrFovf a) {                                          // a runtime that gives no angles: +-47 degrees
    if (fabsf(a.angleRight - a.angleLeft) < 0.01f || fabsf(a.angleUp - a.angleDown) < 0.01f) return {-0.82f, 0.82f, 0.82f, -0.82f};
    return a;
}
static XrFovf wideFov(const FrameLocals& f, XrFovf a) {
    return {widen(a.angleLeft, f.wx, f.kx, f.ex, f.base), widen(a.angleRight, f.wx, f.kx, f.ex, f.base),
            widen(a.angleUp, f.wy, f.ky, f.ey, f.base), widen(a.angleDown, f.wy, f.ky, f.ey, f.base)};
}
static XrFovf zoomFov(XrFovf a, float zoom) {
    return {fn_00176dac(a.angleLeft, zoom), fn_00176dac(a.angleRight, zoom), fn_00176dac(a.angleUp, zoom), fn_00176dac(a.angleDown, zoom)};
}
static void viewProjection(Mat4* out, XrFovf a, float n, float fa, Vec3 eye, Quat q) {
    Mat4 p, v;
    fn_00176cc8(a.angleLeft, a.angleRight, a.angleUp, a.angleDown, n, fa, p.m);
    fn_001641d8(eye, q, v.m);
    fn_0013c044_mulMat(out, &p, &v);
}

// ---------------------------------------------------------------------------------------------------------
// Everything in one eye, without the web video (00154ff0..001557f0)
static void drawScene(FrameLocals& f, int e, bool warped) {
    const XrView& v = f.view[e];
    const Quat q = Q(v.pose.orientation);
    const float inverse = 1.0f / f.worldScale;
    Vec3 eye = V(v.pose.position); eye.y += f.lift;
    Vec3 wEye = eye;                                                         // the eye in the scaled world
    if (fabsf(f.worldScale - 1.0f) > 0.0005f)
        wEye = {g_001ce2a8[0] + inverse * v.pose.position.x, f.lift + inverse * v.pose.position.y, g_001ce2a8[1] + inverse * v.pose.position.z};

    XrFovf a = usableFov(v.fov);
    if (warped) a = wideFov(f, a);
    else if (fabsf(f.fov - 1.0f) > 0.005f) a = zoomFov(a, f.fov);
    Mat4 vpM, worldM;
    viewProjection(&vpM, a, 0.05f, f.farPlane, eye, q);                      // hands, panels, pointer
    viewProjection(&worldM, a, fmaxf(inverse * 0.1f, 0.04f), f.farPlane * fmaxf(inverse, 1.0f), wEye, q);     // home
    const float *vp = vpM.m, *vpWorld = worldM.m;

    if (f.env > 0.001f) {
        if (f.sky) fn_00176df4(wEye, f.env, g_001c0c58, vpWorld, f.sky);
        Mat4 envM = worldM;                                                  // moved by the teleport
        if (length(g_001ce208) > 0.0001f) {
            const Mat4 move = {{1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, -g_001ce208.x, -g_001ce208.y, -g_001ce208.z, 1}};
            fn_0013c044_mulMat(&envM, &worldM, &move);
        }
        int style = g_001bbb94 == 8 ? 1 : g_001bbb94 == 7 ? 2 : 0;
        bool drawn = false;
        if (g_001bbb94 == 11) { drawn = fn_00176f80(wEye, f.env, vpWorld); style = 3; }
        if (!drawn) fn_0013c21c_drawEnvironment(f.env, wEye, &g_001cf380, envM.m, f.sky != 0, style);
        if (g_001cdf41) fn_001784e4(wEye, vpWorld);                          // teleport arc
        if (f.introScene && g_001cf508.ready) {
            const Mat4 model = fn_0013bf7c_trs({g_001ce29c[0], 0.0f, g_001ce29c[1]}, aboutY(g_001ce2a4), {1, 1, 1});
            Mat4 m;
            fn_0013c044_mulMat(&m, &worldM, &model);
            fn_0013c21c_drawEnvironment(f.env, wEye, &g_001cf508, m.m, false, 4);
        } else if (f.introStep > 0 && g_001cea2c) fn_0017918c(wEye, vpWorld, 0);
        if (f.mirror > 0) fn_00179650(f.env, vpWorld);
        glDepthMask(GL_TRUE);
        glClear(GL_DEPTH_BUFFER_BIT);                                        // menus lie in front of the home
    } else if (f.mirror == 2) {
        fn_00179650(1.0f, vpWorld);
        glDepthMask(GL_TRUE);
        glClear(GL_DEPTH_BUFFER_BIT);
    }

    if (f.background == 1) fn_00179ad0(e, &v);                               // paused picture
    fn_00175b64(f.lift, vp, false);                                          // boundary below the menus
    if (f.handAlpha > 0.01f) fn_0017a184(eye, f.handAlpha, vp);              // controllers

    // ---- outline of the place where a moved window will land
    const int i = g_001bbc00;
    if (i == 2 || i == 4 || i == 5) {
        const Panel& w = g_001c0830[i];
        const float vw = w.visW > 0 ? w.visW : (float)w.pxW, vh = w.visH > 0 ? w.visH : (float)w.pxH;
        const HomePose* at = nullptr;
        if (g_001bbc04 >= 0) at = &g_001ce5f8;
        else if (length(w.pos - g_001ceb28[i].pos) < g_001ceb28[i].scale * 0.16f) at = &g_001ceb28[i];       // the release snaps from 0.28 on
        if (at) { const float m = w.widthM / (float)w.pxW; fn_0017a928(m * vw * at->scale, m * vh * at->scale, vp, at); }
    }
    fn_0017ac08(vp, g_001cdf2b || g_001cdf2c);                               // v57 window frame
    fn_0017aea8(eye, vp);                                                    // panels

    const int handMode = roundI(FR[F_51]);
    if (f.handAlpha > 0.01f && handMode < 2) {
        if (f.mirrorRaw > 0 && (roundI(FR[F_FACE_BITS]) & 0x10) && g_001cea2c) fn_0017918c(eye, vp, 1);      // own avatar
        else {
            const bool hands = FR[F_HANDS] > 0.5f;
            float a[2] = {f.handAlpha, f.handAlpha};                         // in passthrough only near a panel
            if (f.passthroughOn) {
                a[0] *= g_001ce420[0]; a[1] *= g_001ce420[1];
                if (frameFlags() & F_PT_HAND_OUTLINE) fn_0017ddfc(eye, vp, a, hands);
            } else fn_0017d724(eye, f.handAlpha, vp, hands);
            if (g_001bbbe4 == 0 || g_001bbbe4 == 1) a[g_001bbbe4] = 0.0f;    // not the hand that touches a panel
            fn_0017d934(eye, vp, a, hands);
            if (handMode == 0 && !(frameFlags() & (F_RIFT | F_STEAM)))
                fn_0017e174(eye, f.handAlpha, f.passthroughOn ? 1.0f : 0.0f, vp);            // hands on the controllers
        }
    }
    fn_00175b64(f.lift, vp, true);                                           // boundary over the menus
    fn_0017eff0(eye, vp, &f.p);                                              // pointer
    if (f.passthroughOn) fn_001801dc();
}

// Draws the warp target of an eye into the swapchain (001557f8..00155b14)
static void drawWarp(const FrameLocals& f, int e, GLuint texture, int w, int h) {
    const EyeTarget& t = g_001c04a0[e];
    const GLenum depth = GL_DEPTH_ATTACHMENT;
    glInvalidateFramebuffer(GL_FRAMEBUFFER, 1, &depth);
    glBindFramebuffer(GL_FRAMEBUFFER, fn_00175810(e, texture));
    glViewport(0, 0, w, h);
    glDisable(GL_DEPTH_TEST); glDepthMask(GL_FALSE);
    glDisable(GL_CULL_FACE); glDisable(GL_BLEND); glDisable(GL_SCISSOR_TEST);
    glUseProgram(g_001bbdac);
    glActiveTexture(GL_TEXTURE0);
    glBindTexture(GL_TEXTURE_2D, g_001bbdd4[e]);
    glUniform1i(g_001bbdb4, 0);
    const XrFovf a = usableFov(f.view[e].fov), b = wideFov(f, a);
    glUniform4f(g_001bbdb8, tanf(a.angleLeft), tanf(a.angleRight), tanf(a.angleDown), tanf(a.angleUp));
    glUniform4f(g_001bbdbc, tanf(b.angleLeft), tanf(b.angleRight), tanf(b.angleDown), tanf(b.angleUp));
    glUniform4f(g_001bbdc0, 0.0f, 0.0f, (float)w / (float)t.w, (float)h / (float)t.h);
    glUniform4f(g_001bbdc4, f.wx, f.kx, f.ex, f.wy);
    glUniform4f(g_001bbdc8, f.ky, f.ey, 0.0f, f.base);
    glBindVertexArray(g_001ce08c);
    glDrawArrays(GL_TRIANGLES, 0, 6);
    glBindVertexArray(0);
    glBindTexture(GL_TEXTURE_2D, 0);
    glUseProgram(0);
    glEnable(GL_DEPTH_TEST); glDepthMask(GL_TRUE);
}

// Still background: white dots on a grid of tangents. Java takes a screenshot of it to measure the picture.
static void drawDotGrid(const XrFovf& a) {
    if (!g_001cf054) {
        g_001cf054 = fn_0015f970_linkProgram(
            "#version 300 es\nout vec2 vUV; void main() { vUV=vec2(float((gl_VertexID<<1)&2), float(gl_VertexID&2)); gl_Position=vec4(vUV*2.0-1.0, 0.0, 1.0); }",
            "#version 300 es\nprecision highp float;\nin vec2 vUV; uniform vec4 uTan; uniform float uStep; out vec4 o;\nvoid main() {\n  vec2 t=vec2(mix(uTan.x, uTan.y, vUV.x), mix(uTan.w, uTan.z, vUV.y));\n  vec2 n=round(t/uStep); float d=length(t-n*uStep);\n  bool big=(n.x==0.0&&n.y==0.0)||(n.x==3.0&&n.y==0.0)||(n.x==0.0&&n.y==2.0);\n  float r=uStep*(big?0.26:0.12), px=fwidth(t.x);\n  o=vec4(vec3(1.0-smoothstep(r-px, r+px, d)), 1.0);\n}");
        g_001cf064 = glGetUniformLocation(g_001cf054, "uTan");
    }
    if (!g_001ce36c) glGenVertexArrays(1, &g_001ce36c);
    glDisable(GL_DEPTH_TEST); glDisable(GL_BLEND); glDisable(GL_CULL_FACE); glDisable(GL_SCISSOR_TEST);
    glDepthMask(GL_FALSE);
    glColorMask(1, 1, 1, 1);
    glUseProgram(g_001cf054);
    glUniform4f(g_001cf064, tanf(a.angleLeft), tanf(a.angleRight), tanf(a.angleUp), tanf(a.angleDown));
    glUniform1f(glGetUniformLocation(g_001cf054, "uStep"), 0.1f);
    glBindVertexArray(g_001ce36c);
    glDrawArrays(GL_TRIANGLES, 0, 3);
    glBindVertexArray(0);
    glEnable(GL_DEPTH_TEST);
    glDepthMask(GL_TRUE);
}

// ---------------------------------------------------------------------------------------------------------
// One eye; false: no image, this frame gets no projection layer
static bool drawEye(FrameLocals& f, int e, XrCompositionLayerProjectionView& out) {
    EyeTarget& t = g_001c04a0[e];
    const XrSwapchainImageAcquireInfo acquire = {XR_TYPE_SWAPCHAIN_IMAGE_ACQUIRE_INFO};
    const XrSwapchainImageReleaseInfo release = {XR_TYPE_SWAPCHAIN_IMAGE_RELEASE_INFO};
    uint32_t index = 0;
    if (!t.swapchain || xrAcquireSwapchainImage(t.swapchain, &acquire, &index) < 0 || index >= t.images.size()) {
        g_001c0c32 = true;                                                   // build the swapchains again
        return false;
    }
    const XrSwapchainImageWaitInfo wait = {XR_TYPE_SWAPCHAIN_IMAGE_WAIT_INFO, nullptr, 100000000};
    if (xrWaitSwapchainImage(t.swapchain, &wait) < 0) { xrReleaseSwapchainImage(t.swapchain, &release); return false; }
    const GLuint texture = t.images[index].image;

    int w = t.w, h = t.h;
    if (f.side < 0.99f) {                                                    // smaller part of the same swapchain
        w = std::max(std::min((int)lroundf(f.side * (float)(g_001c0c34 ? g_001c0c34 : t.w)) & ~3, t.w), 0x100);
        h = std::max(std::min((int)lroundf(f.side * (float)(g_001c0c38 ? g_001c0c38 : t.h)) & ~3, t.h), 0x100);
    }
    const bool warped = f.warp && fn_001753b4(e, t.w, t.h);                  // draw into the warp target first
    glBindFramebuffer(GL_FRAMEBUFFER, warped ? g_001bbdcc[e] : fn_00175810(e, texture));
    glViewport(0, 0, w, h);
    glDisable(GL_SCISSOR_TEST);
    glColorMask(1, 1, 1, 1);
    glEnable(GL_DEPTH_TEST); glDepthFunc(GL_LEQUAL); glDepthMask(GL_TRUE);
    glDisable(GL_CULL_FACE); glDisable(GL_BLEND);
    if (f.passthroughOn) glClearColor(0, 0, 0, 0);
    else if ((f.env > 0.001f || FR[F_PANEL0] <= 0.001f) && (f.background == 1 || f.background == 2))
        glClearColor(f.scene * 0.025f, f.scene * 0.028f, f.scene * 0.034f, 1.0f);
    else glClearColor(0, 0, 0, 1);
    glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

    if (f.webVideo) a984_drawWebVideo(f, e);
    else drawScene(f, e, warped);

    if (!f.passthroughOn && FR[F_NIGHT] > 0.5f) fn_00180308();
    if (!f.passthroughOn && roundI(FR[F_COLOUR_FILTER]) > 0) fn_00180448(roundI(FR[F_COLOUR_FILTER]));
    const float dark = fmaxf(fmaxf(g_001ce288 * 0.72f, FR[F_BLACK]), g_001ce2b0[0]);
    if (dark > 0.003f) fn_001805dc(dark);
    if (warped) drawWarp(f, e, texture, w, h);

    const bool capture = e == (FR[F_CAPTURE_EYE] > 0.5f ? 1 : 0);
    if (capture && FR[F_PHOTO] != f.photoBefore) fn_00180744(t.w, t.h);      // photo
    if (f.gridWanted) drawDotGrid(f.view[e].fov);
    const GLenum depth = GL_DEPTH_ATTACHMENT;
    glInvalidateFramebuffer(GL_FRAMEBUFFER, 1, &depth);
    glBindFramebuffer(GL_FRAMEBUFFER, 0);
    if (capture) {
        fn_001808f0(texture, t.w, t.h, f.T);                                 // recorder
        if (FR[F_PARTY] > 0.5f) fn_00180aec(texture, t.w, t.h);              // live picture for the party
    }
    xrReleaseSwapchainImage(t.swapchain, &release);

    const XrView* v = &f.view[e];                                            // pose the picture was drawn for
    if (f.webVideo && !f.passthroughOn) if (const XrView* drawn = a984_webXrView(e)) v = drawn;
    out = {XR_TYPE_COMPOSITION_LAYER_PROJECTION_VIEW};
    out.pose = v->pose;
    out.fov = f.fov < 0.995f && f.fovMode == 1 && !f.webVideo ? zoomFov(v->fov, f.fov) : v->fov;
    out.subImage.swapchain = t.swapchain;
    out.subImage.imageRect = {{0, 0}, {w, h}};
    return true;
}

// ---------------------------------------------------------------------------------------------------------
// @0014a984
void fn_0014a984_frameHeadset() {
    if (g_001c03e8 && g_001c03f8 && g_001c0400 && eglGetCurrentContext() != g_001c03f8)
        eglMakeCurrent(g_001c03e8, g_001c0400, g_001c0400, g_001c03f8);
    a984_rebuildSwapchains();

    // ---- frame timing
    const auto lost = [] { g_001c0454 = false; ANativeActivity_finish(g_001bc010->activity); };
    XrFrameState fs = {XR_TYPE_FRAME_STATE};
    const XrFrameWaitInfo waitInfo = {XR_TYPE_FRAME_WAIT_INFO};
    XrResult r = xrWaitFrame(g_001c0448, &waitInfo, &fs);
    if (r == XR_ERROR_INSTANCE_LOST || r == XR_ERROR_SESSION_LOST) { lost(); return; }
    if (r == XR_ERROR_SESSION_NOT_RUNNING) { g_001c0454 = false; return; }
    if (r < 0) return;
    const XrFrameBeginInfo beginInfo = {XR_TYPE_FRAME_BEGIN_INFO};
    r = xrBeginFrame(g_001c0448, &beginInfo);
    if (r == XR_ERROR_INSTANCE_LOST || r == XR_ERROR_SESSION_LOST) { lost(); return; }
    if (r < 0) return;

    FrameLocals f = {};
    f.T = fs.predictedDisplayTime;
    f.dt = g_001c0c50 ? (float)((double)(f.T - (int64_t)g_001c0c50) * 1e-9) : 0.011f;
    if (!(f.dt <= 0.1f) || f.dt < 0.0f) f.dt = 0.011f;                       // too long, negative or NaN: one normal frame
    g_001c0c50 = (uint64_t)f.T;
    g_001c0c58 += (double)f.dt;
    a984_debugProperties();

    f.focused = g_001c0450 == XR_SESSION_STATE_FOCUSED;
    a984_input(f);
    a984_javaFrame(f);
    a984_fadesAndLayout(f);
    a984_environmentAndPassthrough(f);
    a984_ray(f);
    a984_directTouch(f);
    a984_frameHover(f);
    a984_mirrorEvents(f);
    a984_resizeWindow(f);
    a984_moveWindow(f);
    f.pressed = f.touching ? g_001cdf29 : f.pc->trigger > 0.6f;
    a984_boundaryAndPointer(f, g_001bbc00 >= 0, g_001cdf39);
    a984_startResizeOrMove(f);
    const float haptics = clamp01(FR[F_HAPTICS]);
    if (f.focused && (f.answer & 1) && haptics > 0.01f) fn_00168e28(haptics * 0.15f, g_001c0780, 12000000);  // hover tick
    if (f.focused && (f.answer & 2) && haptics > 0.01f) fn_00168e28(haptics * 0.45f, g_001c0780, 25000000);  // click tick
    a984_teleport(f);
    easePanels(f);
    if (FR[F_WEB_VIDEO] < 0.5f) fn_0016c65c();                               // new pixels from Java into the panel textures

    // ---- drawing
    std::vector<const XrCompositionLayerBaseHeader*> layers;
    XrCompositionLayerPassthroughFB camera = {XR_TYPE_COMPOSITION_LAYER_PASSTHROUGH_FB};
    XrCompositionLayerProjectionView eyes[2] = {{XR_TYPE_COMPOSITION_LAYER_PROJECTION_VIEW}, {XR_TYPE_COMPOSITION_LAYER_PROJECTION_VIEW}};
    XrCompositionLayerProjection projection = {XR_TYPE_COMPOSITION_LAYER_PROJECTION};
    XrCompositionLayerQuad dot = {XR_TYPE_COMPOSITION_LAYER_QUAD};
    if (fs.shouldRender) {
        a984_views(f);
        a984_webXr(f);
        a984_sceneState(f);
        a984_renderSettings(f);
        if (drawEye(f, 0, eyes[0]) && drawEye(f, 1, eyes[1])) {
            projection.space = g_001c0458;
            projection.viewCount = 2;
            projection.views = eyes;
            if (f.passthroughOn) {
                camera.flags = XR_COMPOSITION_LAYER_BLEND_TEXTURE_SOURCE_ALPHA_BIT;
                camera.layerHandle = g_001c0790;
                layers.push_back((const XrCompositionLayerBaseHeader*)&camera);
                projection.layerFlags = XR_COMPOSITION_LAYER_BLEND_TEXTURE_SOURCE_ALPHA_BIT;
            }
            layers.push_back((const XrCompositionLayerBaseHeader*)&projection);
        }

        // ---- red recording dot, fixed to the view; frame[22]: 1 steady, 2 blinking
        const int indicator = (int)FR[F_INDICATOR];
        if (g_001c0498 && (indicator == 1 || (indicator == 2 && fmod(g_001c0c58, 0.8) < 0.4))) {
            dot.layerFlags = XR_COMPOSITION_LAYER_BLEND_TEXTURE_SOURCE_ALPHA_BIT;
            dot.space = g_001c0460;
            dot.eyeVisibility = XR_EYE_VISIBILITY_BOTH;
            dot.subImage.swapchain = g_001c0498;
            dot.subImage.imageRect = {{0, 0}, {64, 64}};
            dot.pose = {{0, 0, 0, 1}, {0.3f, 0.24f, -1.0f}};
            dot.size = {0.021f, 0.021f};
            layers.push_back((const XrCompositionLayerBaseHeader*)&dot);
        }
    }
    // ---- still background: the dot grid is shown alone and fixed to the head
    if (g_001cef80 && !layers.empty() && projection.views) {
        std::lock_guard<std::mutex> lock(g_001cef58);
        for (int e = 0; e < 2; e++) {
            const float* o = g_001cef88 + 11 * e;
            memcpy(&eyes[e].pose, o + 4, sizeof(XrPosef));
            eyes[e].fov = {atanf(o[0]), atanf(o[1]), atanf(o[2]), atanf(o[3])};
        }
        projection.space = g_001c0460;
        projection.layerFlags = 0;
        layers.clear();
        layers.push_back((const XrCompositionLayerBaseHeader*)&projection);
        g_001cef84++;
    }

    XrFrameEndInfo end = {XR_TYPE_FRAME_END_INFO, nullptr, f.T, XR_ENVIRONMENT_BLEND_MODE_OPAQUE, (uint32_t)layers.size(), layers.data()};
    r = xrEndFrame(g_001c0448, &end);
    if (r < 0) LOGW("xrEndFrame failed: %d (layers=%u)", r, end.layerCount);
    if (!g_001cdf4e) { g_001cdf4e = true; LOGW("startup: %s at %.0f", "first frame", fn_00144234()); }
}
