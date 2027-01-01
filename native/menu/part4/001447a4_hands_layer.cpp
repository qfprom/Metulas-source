// @001447a4: draws controllers, hands, the ray and the cursor of the open menu into one projection layer.
// Called by xrEndFrame (part 3) with the opening animation as alpha. Returns false when there is nothing to add.
//
// Notes:
// - Blend, depth, cull, scissor and mask state of an OpenGL ES game are changed and not put back; only framebuffer,
//   viewport, program, vertex array and the 2D texture are. Texture unit 0 stays active.
// - If xrWaitSwapchainImage fails for one eye, its view stays as the caller left it, and the layer is given out anyway.
#include <cmath>
#include "hands_layer.h"

// ---- matrices ----
Mat4 mul(const Mat4& a, const Mat4& b) {
    Mat4 r;
    for (int c = 0; c < 4; ++c)
        for (int i = 0; i < 4; ++i)
            r.m[c * 4 + i] = a.m[i] * b.m[c * 4] + a.m[4 + i] * b.m[c * 4 + 1] + a.m[8 + i] * b.m[c * 4 + 2] +
                             a.m[12 + i] * b.m[c * 4 + 3];
    return r;
}
Mat4 poseMatrix(Quat q, Vec3 t) {
    const Vec3 x = rotate(q, {1, 0, 0}), y = rotate(q, {0, 1, 0}), z = rotate(q, {0, 0, 1});
    return {{x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, t.x, t.y, t.z, 1}};
}
Mat4 inversePose(Quat q, Vec3 t) { return poseMatrix(conj(q), rotate(conj(q), {-t.x, -t.y, -t.z})); }
Mat4 translation(float x, float y, float z) { return {{1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, x, y, z, 1}}; }
static float halfAngle(float degrees) { return degrees * 0.017453292f * 0.5f; }
Quat aboutX(float d) { return {sinf(halfAngle(d)), 0, 0, cosf(halfAngle(d))}; }         // binary: one sincosf each
Quat aboutY(float d) { return {0, sinf(halfAngle(d)), 0, cosf(halfAngle(d))}; }
Quat aboutZ(float d) { return {0, 0, sinf(halfAngle(d)), cosf(halfAngle(d))}; }

// Near 0.02 m, far 20 m.
static Mat4 projection(const XrFovf& f) {
    const float l = tanf(f.angleLeft), r = tanf(f.angleRight), u = tanf(f.angleUp), d = tanf(f.angleDown);
    return {{2.0f / (r - l), 0, 0, 0, 0, 2.0f / (u - d), 0, 0,
             (l + r) / (r - l), (u + d) / (u - d), -1.002002f, -1.0f, 0, 0, -0.04004004f, 0}};
}

// 00144c68 .. 0014502c: both eyes in the space g_0019a4d8, from the runtime or else from the picture of the game.
bool stageEyeViews(const XrFrameEndInfo* info, const XrCompositionLayerProjection* game,
                   PFN_xrLocateSpace locateSpace, EyeView out[2]) {
    PFN_xrLocateViews locateViews = REAL(xrLocateViews);
    if (locateViews && g_0019a3c0 && g_0019a4d8) {
        XrViewLocateInfo li = {XR_TYPE_VIEW_LOCATE_INFO};
        li.viewConfigurationType = XR_VIEW_CONFIGURATION_TYPE_PRIMARY_STEREO;
        li.displayTime = info->displayTime;
        li.space = g_0019a4d8;
        XrViewState state = {XR_TYPE_VIEW_STATE};       // the validity flags are not looked at
        XrView v[2] = {{XR_TYPE_VIEW}, {XR_TYPE_VIEW}};
        uint32_t n = 0;
        if (locateViews(g_0019a3c0, &li, &state, 2, &n, v) >= 0 && n >= 2) {
            for (int e = 0; e < 2; ++e) out[e] = {quat(v[e].pose.orientation), vec(v[e].pose.position), v[e].fov};
            return true;
        }
    }
    if (!game) return false;
    Quat q;
    Vec3 p{};
    if (g_0019a4d8 && locateSpace && game->space != g_0019a4d8) {
        XrSpaceLocation l = {XR_TYPE_SPACE_LOCATION};
        if (locateSpace(game->space, g_0019a4d8, info->displayTime, &l) >= 0 &&
            (l.locationFlags & XR_SPACE_LOCATION_POSITION_VALID_BIT)) {
            q = quat(l.pose.orientation);
            p = vec(l.pose.position);
        }
    }
    for (int e = 0; e < 2; ++e) {
        const XrCompositionLayerProjectionView& v = game->views[e];
        out[e] = {mul(q, quat(v.pose.orientation)), p + rotate(q, vec(v.pose.position)), v.fov};
    }
    return true;
}

// 0014796c .. 00147de8: this eye is also recorded, so its picture is kept for fn_001435d0.
void stageKeepForCapture(const EyeView& view) {
    g_001a49a0.tanLeft = tanf(view.fov.angleLeft);
    g_001a49a0.tanRight = tanf(view.fov.angleRight);
    g_001a49a0.tanBottom = tanf(view.fov.angleDown);
    g_001a49a0.tanTop = tanf(view.fov.angleUp);
    g_001a49a0.pos = view.pos;
    g_001a49a0.rot = view.rot;
    if (g_0018f7e1) {
        g_001a49d0.assign(g_0019a2f0.begin(), g_0019a2f0.end());
        g_001a499d = true;
        return;
    }
    GLint alignment = 4, buffer = 0;
    glGetIntegerv(GL_PACK_ALIGNMENT, &alignment);
    glGetIntegerv(GL_PIXEL_PACK_BUFFER_BINDING, &buffer);
    glPixelStorei(GL_PACK_ALIGNMENT, 4);
    if (g_001a499c) {                                   // photo: wait for the pixels
        g_001a49d0.resize(kLayerBytes);
        glBindBuffer(GL_PIXEL_PACK_BUFFER, 0);
        glReadPixels(0, 0, kLayerSize, kLayerSize, GL_RGBA, GL_UNSIGNED_BYTE, g_001a49d0.data());
        g_001a499d = true;
    } else {                                            // live picture: collected one frame later
        const int i = g_001a4b30;
        if (g_001a49e8[i] == 0) {
            glGenBuffers(1, &g_001a49e8[i]);
            glBindBuffer(GL_PIXEL_PACK_BUFFER, g_001a49e8[i]);
            glBufferData(GL_PIXEL_PACK_BUFFER, kLayerBytes, nullptr, GL_STREAM_READ);
        } else {
            glBindBuffer(GL_PIXEL_PACK_BUFFER, g_001a49e8[i]);
        }
        glReadPixels(0, 0, kLayerSize, kLayerSize, GL_RGBA, GL_UNSIGNED_BYTE, nullptr);
        g_001a499e[i] = true;
    }
    glBindBuffer(GL_PIXEL_PACK_BUFFER, buffer);
    glPixelStorei(GL_PACK_ALIGNMENT, alignment);
}

// One eye, 00145870 .. 0014797c.
static void drawEye(int e, uint32_t image, const EyeView& view, float alpha) {
    const Mat4 vp = mul(projection(view.fov), inversePose(view.rot, view.pos));
    glBindFramebuffer(GL_FRAMEBUFFER, g_0018f800);
    if (!g_0018f7e1 && image < g_0019a290[e].size()) {
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, g_0019a290[e][image], 0);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, g_0018f804);
    }
    glViewport(0, 0, kLayerSize, kLayerSize);
    glDisable(GL_SCISSOR_TEST);
    glColorMask(1, 1, 1, 1);
    glDepthMask(1);
    glClearColor(0, 0, 0, 0);
    glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
    glEnable(GL_DEPTH_TEST);
    glDepthFunc(GL_LEQUAL);
    glDisable(GL_CULL_FACE);

    stageControllers(alpha, vp, view.pos);
    stageHands(alpha, vp, view.pos);
    stagePointer(alpha, vp, view.pos);

    glBindVertexArray(0);
    if (g_0018f7e1 && image < g_0019a2c0[e].size()) {
        glPixelStorei(GL_PACK_ALIGNMENT, 4);
        glReadPixels(0, 0, kLayerSize, kLayerSize, GL_RGBA, GL_UNSIGNED_BYTE, g_0019a2f0.data());
        fn_0015d48c_uploadVkImage(g_0019a2c0[e][image], kLayerSize, kLayerSize, g_0019a2f0.data(), true);
    }
    if (e == g_001a4998) stageKeepForCapture(view);
}

bool fn_001447a4_handsLayer(float alpha, const XrFrameEndInfo* info, XrCompositionLayerProjection* layer,
                                XrCompositionLayerProjectionView* views) {
    if (!(alpha > 0.01f) || !info || !g_0019a278) return false;
    const XrCompositionLayerProjection* game = nullptr; // first stereo picture of the game
    for (uint32_t i = 0; i < info->layerCount; ++i) {
        auto* l = (const XrCompositionLayerProjection*)info->layers[i];
        if (l && l->type == XR_TYPE_COMPOSITION_LAYER_PROJECTION && l->viewCount > 1) { game = l; break; }
    }
    if (!g_0018f7e0 && !stageInit()) return false;

    PFN_xrAcquireSwapchainImage acquire = REAL(xrAcquireSwapchainImage);
    PFN_xrWaitSwapchainImage wait = REAL(xrWaitSwapchainImage);
    PFN_xrReleaseSwapchainImage release = REAL(xrReleaseSwapchainImage);
    PFN_xrLocateSpace locateSpace = REAL(xrLocateSpace);
    if (!acquire || !wait || !release) return false;
    EyeView eye[2];
    if (!stageEyeViews(info, game, locateSpace, eye)) return false;

    // 0014502c: make the own context current, or remember what the game has bound
    SavedEgl egl;
    egl.store();
    GLint framebuffer = 0, viewport[4] = {}, program = 0, vertexArray = 0, texture = 0;
    if (g_0018f7e1) {
        if (!eglMakeCurrent(g_0018f7e8, g_0018f7f8, g_0018f7f8, g_0018f7f0)) return false;
    } else {
        glGetIntegerv(GL_DRAW_FRAMEBUFFER_BINDING, &framebuffer);
        glGetIntegerv(GL_VIEWPORT, viewport);
        glGetIntegerv(GL_CURRENT_PROGRAM, &program);
        glGetIntegerv(GL_VERTEX_ARRAY_BINDING, &vertexArray);
        glGetIntegerv(GL_TEXTURE_BINDING_2D, &texture);
    }
    stageUploadModel();

    XrResult acquired = XR_SUCCESS;
    for (int e = 0; e < 2; ++e) {
        uint32_t image = 0;
        XrSwapchainImageAcquireInfo ai = {XR_TYPE_SWAPCHAIN_IMAGE_ACQUIRE_INFO};
        acquired = acquire(g_0019a280[e], &ai, &image);
        if (acquired < 0) break;
        XrSwapchainImageWaitInfo wi = {XR_TYPE_SWAPCHAIN_IMAGE_WAIT_INFO};
        wi.timeout = 100000000;                         // 0.1 s
        if (wait(g_0019a280[e], &wi) >= 0) {
            drawEye(e, image, eye[e], alpha);
            XrCompositionLayerProjectionView& v = views[e];
            v = {XR_TYPE_COMPOSITION_LAYER_PROJECTION_VIEW};
            v.pose.orientation = {eye[e].rot.x, eye[e].rot.y, eye[e].rot.z, eye[e].rot.w};
            v.pose.position = {eye[e].pos.x, eye[e].pos.y, eye[e].pos.z};
            v.fov = eye[e].fov;
            v.subImage.swapchain = g_0019a280[e];
            v.subImage.imageRect = {{0, 0}, {kLayerSize, kLayerSize}};
            v.subImage.imageArrayIndex = 0;
        }
        XrSwapchainImageReleaseInfo ri = {XR_TYPE_SWAPCHAIN_IMAGE_RELEASE_INFO};
        release(g_0019a280[e], &ri);
    }

    if (g_0018f7e1) {
        egl.restore();
    } else {
        glBindFramebuffer(GL_FRAMEBUFFER, framebuffer);
        glViewport(viewport[0], viewport[1], viewport[2], viewport[3]);
        glUseProgram(program);
        glBindVertexArray(vertexArray);
        glBindTexture(GL_TEXTURE_2D, texture);
    }
    if (acquired < 0) return false;
    *layer = {XR_TYPE_COMPOSITION_LAYER_PROJECTION};
    layer->layerFlags = XR_COMPOSITION_LAYER_BLEND_TEXTURE_SOURCE_ALPHA_BIT;
    layer->space = g_0019a4d8;
    layer->viewCount = 2;
    layer->views = views;
    return true;
}
