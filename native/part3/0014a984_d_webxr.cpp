// fn_0014a984, part d: WebXR / web video: frame[26] = 1..8 and the external texture g_001bc1c8 exists (00153474..00153ac0
// and 00154cxx..00154ff0). Complete. Compiled, not run.
//
// The page draws one picture with both eyes side by side. Every headset frame gets a number and its eye views are kept. The page
// writes the number of the frame it has drawn into the corner pixel, so that the picture is shown with the pose it was drawn for.
#include "0014a984_frame.h"

// Layout of the float[73] for Java onWebXrTick. All y values contain the camera height frame[27].
struct WebXrInput {
    struct Eye { float pos[3], rot[4], left, right, up, down; } eye[2];       //  0..21  angles in radians
    float headPos[3], headRot[4];                                            // 22..28  middle of the eyes, rotation of the left eye
    struct Hand {
        float valid;                                                         // 1 or 0
        float aimPos[3], aimRot[4];
        float gripPos[3], gripRot[4];
        float trigger, squeeze, stickX, stickY;
        float button1, button2, stickClick;
    } hand[2];                                                               // 29..50, 51..72
};
static_assert(sizeof(WebXrInput) == 73 * 4, "WebXrInput");

static void put(float* o, Vec3 p, float lift) { o[0] = p.x; o[1] = lift + p.y; o[2] = p.z; }
static void put(float* o, Quat q) { o[0] = q.x; o[1] = q.y; o[2] = q.z; o[3] = q.w; }

static void fillHand(WebXrInput::Hand& o, Controller& c, float lift) {
    // The controller's own aim pose (gripValid, see 0014a984_frame.h), otherwise the present aim pose (tracked hand).
    const bool own = c.gripValid;
    const Vec3 p = own ? c.gripPos : c.aimPos;
    const Quat q = own ? c.gripRot : c.aimRot;
    o.valid = own || c.aimValid || c.active ? 1.0f : 0.0f;
    put(o.aimPos, p, lift);   put(o.aimRot, q);
    put(o.gripPos, c.active ? c.pos28 : p, lift);
    put(o.gripRot, c.active ? gripRotation(c) : q);
    o.trigger = c.trigger; o.squeeze = c.squeeze; o.stickX = c.stickX; o.stickY = c.stickY;
    o.button1 = button(c, 0x68); o.button2 = button(c, 0x6c); o.stickClick = button(c, 0x74);
}

// The corner pixel of the page: blue is 200 (+-12) as a mark, red and green hold 7 bits each of the frame number.
static void readFrameNumber(uint32_t sent, const float* texMat) {
    glBindFramebuffer(GL_FRAMEBUFFER, g_001bc1cc);
    glViewport(0, 0, 1, 1);
    glDisable(GL_DEPTH_TEST);
    glDisable(GL_BLEND);
    glUseProgram(g_001ce03c);
    glUniformMatrix4fv(g_001ce040, 1, GL_FALSE, texMat);
    glUniform4f(g_001ce044, 0.0009765625f, 0.001953125f, 0.0f, 0.0f);         // uUvBox: one point (1 / 1024, 1 / 512)
    glUniform1i(g_001ce048, 0);
    glUniform1i(g_001ce04c, 0);
    glActiveTexture(GL_TEXTURE0);
    glBindTexture(GL_TEXTURE_EXTERNAL_OES, g_001bc1c8);
    glBindVertexArray(g_001ce08c);
    glDrawArrays(GL_TRIANGLES, 0, 6);
    glBindVertexArray(0);
    uint8_t px[4] = {0, 0, 0, 0};
    glReadPixels(0, 0, 1, 1, GL_RGBA, GL_UNSIGNED_BYTE, px);
    glBindFramebuffer(GL_FRAMEBUFFER, 0);
    const int before = (int)sent - 1;
    if (abs((int)px[2] - 200) >= 13 || before < 0) return;
    const uint32_t code = (uint32_t)(px[0] >> 1) | (uint32_t)(px[1] >> 1) << 7;              // low 14 bits of the number
    // Newest frame with these bits, at most 120 frames back. (The binary first skips blocks of 8 that cannot match.)
    for (int back = 0; back <= std::min(before, 0x77); back++)
        if (((sent - back) & 0x3fff) == code) { g_001c01dc = sent - back; break; }
}

void a984_webXr(FrameLocals& f) {
    static const float kIdentity[16] = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
    memcpy(f.texMat, kIdentity, sizeof kIdentity);
    f.lift = FR[F_HEIGHT];
    f.webVideo = (uint32_t)((int)FR[F_WEB_VIDEO] - 1) < 8 && g_001bc1c8 != 0;
    if (!f.webVideo) { g_001c01dc = 0; return; }
    if (!g_001bc0f0 || !g_001bc1b8 || !g_001bc1c0) return;

    const uint32_t n = ++g_001c01d8;
    g_001bc1d8[n & 0x7f][0] = f.view[0];
    g_001bc1d8[n & 0x7f][1] = f.view[1];

    WebXrInput in;
    for (int e = 0; e < 2; e++) {
        put(in.eye[e].pos, V(f.view[e].pose.position), f.lift);
        put(in.eye[e].rot, Q(f.view[e].pose.orientation));
        in.eye[e].left = f.view[e].fov.angleLeft;  in.eye[e].right = f.view[e].fov.angleRight;
        in.eye[e].up   = f.view[e].fov.angleUp;    in.eye[e].down  = f.view[e].fov.angleDown;
    }
    put(in.headPos, (V(f.view[0].pose.position) + V(f.view[1].pose.position)) * 0.5f, f.lift);
    put(in.headRot, Q(f.view[0].pose.orientation));
    fillHand(in.hand[0], g_001c0610[0], f.lift);
    fillHand(in.hand[1], g_001c0610[1], f.lift);

    g_001bc018->SetFloatArrayRegion(g_001bc1b8, 0, 73, (const float*)&in);
    const int ready = fn_00148c50_callInt(g_001bc018, g_001bc020, g_001bc0f0, (jint)n, g_001bc1b8, g_001bc1c0);   // onWebXrTick(I[F[F)I
    fn_0014456c_clearException();
    g_001bc018->GetFloatArrayRegion(g_001bc1c0, 0, 16, f.texMat);            // matrix of the SurfaceTexture
    if (ready > 0 && g_001bc1cc) readFrameNumber(n, f.texMat);
}

// ---------------------------------------------------------------------------------------------------------
// Eye views of the frame that the picture was drawn for, or null: not known, or 120 or more frames old.
const XrView* a984_webXrView(int eye) {
    if ((int)g_001c01dc < 1 || g_001c01d8 - g_001c01dc > 0x77) return nullptr;
    return &g_001bc1d8[g_001c01dc & 0x7f][eye];
}

void fn_00176cc8(float left, float right, float up, float down, float n, float f, float* m);
void fn_001641d8(Vec3 p, Quat q, float* m);
void fn_0013c044_mulMat(Mat4* out, const Mat4* a, const Mat4* b);
void fn_00175b64(float offsetY, const float* viewProj, bool overlay);

// Everything that is drawn into one eye while a web video runs: the picture and the boundary, no menus and no hands.
void a984_drawWebVideo(const FrameLocals& f, int eye) {
    const XrView* v = &f.view[eye];
    if (!f.passthroughOn) {
        glDisable(GL_DEPTH_TEST);
        glDisable(GL_BLEND);
        glUseProgram(g_001ce03c);
        glUniformMatrix4fv(g_001ce040, 1, GL_FALSE, f.texMat);
        glUniform4f(g_001ce044, eye == 0 ? 0.0f : 0.5f, 0.0f, 0.5f, 1.0f);    // left or right half
        glUniform1i(g_001ce048, 0);
        glUniform1i(g_001ce04c, g_001c0490);
        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_EXTERNAL_OES, g_001bc1c8);
        glBindVertexArray(g_001ce08c);
        glDrawArrays(GL_TRIANGLES, 0, 6);
        glBindVertexArray(0);
        glBindTexture(GL_TEXTURE_EXTERNAL_OES, 0);
        if (const XrView* drawn = a984_webXrView(eye)) v = drawn;            // the boundary must fit the shown pose
    }
    // With passthrough on, the picture is not drawn: only the boundary over the camera picture.
    Mat4 proj, look, vp;
    fn_00176cc8(v->fov.angleLeft, v->fov.angleRight, v->fov.angleUp, v->fov.angleDown, 0.05f, f.farPlane, proj.m);
    Vec3 p = V(v->pose.position); p.y += f.lift;
    fn_001641d8(p, Q(v->pose.orientation), look.m);
    fn_0013c044_mulMat(&vp, &proj, &look);
    fn_00175b64(f.lift, vp.m, true);
    if (!f.passthroughOn) glEnable(GL_DEPTH_TEST);
}
