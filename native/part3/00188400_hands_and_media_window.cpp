// Draw helpers used by the eye passes.
//   FUN_00188400  pivotMatrix           (rotate about a pivot, then move)
//   FUN_00188634  drawMediaQuad         (video or picture that lies in a hole of a panel)
//   FUN_001898c4  beginHandProgram
//   FUN_00189c40  drawHandMesh

#include <GLES3/gl3.h>
#include <GLES2/gl2ext.h>
#include <cstdint>

struct Vec3 { float x, y, z; };
struct Quat { float x, y, z, w; };

extern float    g_001c0d08;   // settings[42] of Java frame(FF)[F: a float whose integer value is a bit field
extern uint8_t  g_001c0d58;   // 1 = OpenXR, 0 = phone / VR box
extern uint8_t  g_001c0490;   // 1 = the eye swapchain is GL_SRGB8_ALPHA8 (0x8c43)

// @00188400  out = T(pivot + move) * R(q) * T(-pivot), column-major.
// The original multiplies out three full 4x4 matrices; the terms with 0 are left out here.
// Used by FUN_0017a184 for the moving parts of the controller model (stick, trigger, buttons).
void FUN_00188400(Vec3 pivot, Quat q, Vec3 move, float* out) {
    const float r[3][3] = {
        {1 - 2 * (q.y * q.y + q.z * q.z), 2 * (q.x * q.y - q.z * q.w),     2 * (q.x * q.z + q.y * q.w)},
        {2 * (q.x * q.y + q.z * q.w),     1 - 2 * (q.x * q.x + q.z * q.z), 2 * (q.y * q.z - q.x * q.w)},
        {2 * (q.x * q.z - q.y * q.w),     2 * (q.y * q.z + q.x * q.w),     1 - 2 * (q.x * q.x + q.y * q.y)}};
    const float p[3] = {pivot.x, pivot.y, pivot.z}, m[3] = {move.x, move.y, move.z};
    for (int c = 0; c < 3; ++c) {
        for (int k = 0; k < 3; ++k) out[c * 4 + k] = r[k][c];
        out[c * 4 + 3] = 0.0f;
    }
    for (int k = 0; k < 3; ++k) out[12 + k] = p[k] + m[k] - (r[k][0] * p[0] + r[k][1] * p[1] + r[k][2] * p[2]);
    out[15] = 1.0f;
}

extern int32_t g_001ce8a4;      // media kind; 2 = still picture sheet (2D texture), other = video (external texture)
extern GLuint  g_001ce3a8[2];   // programs: [0] external texture, [1] = g_001ce3ac 2D texture
extern float   g_001ce8a8[16];  // SurfaceTexture matrix
extern float   g_001ce8ec[4];   // uRect
extern float   g_001ce8fc;      // alpha
extern float   g_001ce900;      // corner radius
extern float   g_001ce904;      // 2D texture id, stored as a float
extern float   g_001ce908[4];   // uCell
extern float   g_001ce918[2];   // uPx
extern GLuint  g_001bc150;      // external texture of the video
extern GLuint  g_001ce08c;      // VAO of the flat quad (6 vertices)
extern GLuint  g_001ce094;      // VAO of the curved quad (0xd8 = 216 vertices)
extern GLuint  g_001cdfd0;      // panel program, made current again at the end

// @00188634  (caller: FUN_0017aea8, twice)
void FUN_00188634(float uvX, float uvY, float alpha, const float* vp, const float* model, bool curved) {
    const int kind = g_001ce8a4;
    const GLuint prog = g_001ce3a8[kind == 2];
    glUseProgram(prog);
    glUniformMatrix4fv(glGetUniformLocation(prog, "uVP"), 1, GL_FALSE, vp);
    glUniformMatrix4fv(glGetUniformLocation(prog, "uModel"), 1, GL_FALSE, model);
    glUniform2f(glGetUniformLocation(prog, "uUV"), uvX, uvY);
    glUniform1i(glGetUniformLocation(prog, "uTex"), 0);
    GLenum target;
    if (kind == 2) {
        glUniform4f(glGetUniformLocation(prog, "uRect"), g_001ce8ec[0], g_001ce8ec[1], g_001ce8ec[2], g_001ce8ec[3]);
        glUniform4f(glGetUniformLocation(prog, "uCell"), g_001ce908[0], g_001ce908[1], g_001ce908[2], g_001ce908[3]);
        target = GL_TEXTURE_2D;
    } else {
        glUniformMatrix4fv(glGetUniformLocation(prog, "uTexMat"), 1, GL_FALSE, g_001ce8a8);
        glUniform4f(glGetUniformLocation(prog, "uRect"), g_001ce8ec[0], g_001ce8ec[1], g_001ce8ec[2], g_001ce8ec[3]);
        glUniform4f(glGetUniformLocation(prog, "uCell"), 0.0f, 0.0f, 1.0f, 1.0f);
        target = GL_TEXTURE_EXTERNAL_OES;
    }
    glUniform2f(glGetUniformLocation(prog, "uPx"), g_001ce918[0], g_001ce918[1]);
    glUniform1f(glGetUniformLocation(prog, "uRadius"), g_001ce900);
    glUniform1f(glGetUniformLocation(prog, "uAlpha"), g_001ce8fc * alpha);
    glUniform1i(glGetUniformLocation(prog, "uLinearize"), g_001c0490 != 0 && kind != 2);
    glBindTexture(target, kind == 2 ? (GLuint)(int)(long)g_001ce904 : g_001bc150);
    glBindVertexArray(curved ? g_001ce094 : g_001ce08c);
    glDrawArrays(GL_TRIANGLES, 0, curved ? 216 : 6);
    if (kind != 2) glBindTexture(GL_TEXTURE_EXTERNAL_OES, 0);
    glUseProgram(g_001cdfd0);
}

// Hand program g_001ce16c; the locations are read in FUN_00148e48.
extern GLuint g_001ce16c;
extern GLint g_001ce170;  // uVP
extern GLint g_001ce174;  // uJ  (26 joint matrices)
extern GLint g_001ce178;  // uEye
extern GLint g_001ce17c;  // uAlpha
extern GLint g_001ce180;  // uPass
extern GLint g_001ce184;  // uInflate
extern GLint g_001ce188;  // uFade
extern GLint g_001ce18c;  // uPinch
extern GLint g_001ce190;  // uColorTop
extern GLint g_001ce194;  // uColorBottom
extern GLint g_001ce198;  // uOpacity
extern GLint g_001ce19c;  // uOutline
extern GLint g_001ce1a0;  // uHandOfs
extern GLint g_001ce1a4;  // uClipPlane
extern GLint g_001ce1a8;  // uRiftBlue
extern GLint g_001ce1ac;  // uSrgb
extern float g_001ce588[2][3];  // offset per hand
extern float g_001ce5b8[2][4];  // clip plane per hand

// @001898c4  (callers: FUN_0017d724, FUN_0017ddfc, FUN_0017e174)
//   light >= 0.5 picks the lighter set of colours. FUN_0018a3a0 passes 1.0 when the phone camera is the background.
void FUN_001898c4(Vec3 eye, float alpha, float light, const float* vp) {
    glUseProgram(g_001ce16c);
    glUniformMatrix4fv(g_001ce170, 1, GL_FALSE, vp);
    glUniform3f(g_001ce178, eye.x, eye.y, eye.z);
    glUniform1f(g_001ce17c, alpha);
    glUniform1i(g_001ce1a8, ((long)g_001c0d08 & 0x30000) != 0);   // LEFT OUT in the port: blue Rift hands; keep the condition
    glUniform1i(g_001ce1ac, g_001c0d58);
    const bool xr = g_001c0d58 != 0;
    if (light >= 0.5f) {
        if (!xr) {
            glUniform3f(g_001ce190, 0.24f, 0.26f, 0.29f);
            glUniform3f(g_001ce194, 0.14f, 0.15f, 0.17f);
            glUniform1f(g_001ce198, 0.42f);
            glUniform4f(g_001ce19c, 0.86f, 0.92f, 1.0f, 0.45f);
        } else {
            glUniform3f(g_001ce190, 0.12f, 0.13f, 0.14f);
            glUniform3f(g_001ce194, 0.07f, 0.08f, 0.09f);
            glUniform1f(g_001ce198, 0.26f);
            glUniform4f(g_001ce19c, 0.48f, 0.5f, 0.54f, 0.3f);
        }
    } else {
        if (!xr) {
            glUniform3f(g_001ce190, 0.175f, 0.186f, 0.202f);
            glUniform3f(g_001ce194, 0.105f, 0.114f, 0.128f);
            glUniform1f(g_001ce198, 0.8f);
            glUniform4f(g_001ce19c, 0.86f, 0.9f, 0.96f, 0.34f);
        } else {
            glUniform3f(g_001ce190, 0.02192f, 0.0231f, 0.02434f);
            glUniform3f(g_001ce194, 0.0137f, 0.01444f, 0.01521f);
            glUniform1f(g_001ce198, 0.8f);
            glUniform4f(g_001ce19c, 0.7f, 0.72f, 0.76f, 0.22f);
        }
    }
    glEnable(GL_BLEND);
    glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
    glEnable(GL_CULL_FACE);
}

// Hand mesh: left g_001c30f8, right g_001c43b8 (stride 0x12c0).
struct HandMesh {
    uint64_t handTracker;       // 0000 XrHandTrackerEXT
    GLuint   vao;               // 0008
    GLuint   vbo, ibo;          // 000c UNSURE
    int32_t  indexCount;        // 0014
    uint8_t  pad[0x1268];       // 0018
    float    fade[4];           // 1280
    float    pinch[4];          // 1290
};

// @00189c40  `inflate` is 0.0015 (live hands, FUN_0017d724) or 0.0025 (FUN_0017ddfc): width of the outline in metres.
void FUN_00189c40(float inflate, const HandMesh* h, const float* jointMatrices, uint32_t hand) {
    glUniformMatrix4fv(g_001ce174, 26, GL_FALSE, jointMatrices);
    glUniform4f(g_001ce188, h->fade[0], h->fade[1], h->fade[2], h->fade[3]);
    glUniform4f(g_001ce18c, h->pinch[0], h->pinch[1], h->pinch[2], h->pinch[3]);
    glUniform3f(g_001ce1a0, g_001ce588[hand][0], g_001ce588[hand][1], g_001ce588[hand][2]);
    glUniform4fv(g_001ce1a4, 1, g_001ce5b8[hand]);
    glBindVertexArray(h->vao);

    // 1: depth only, 2: hand colour, 3: outline from the inflated back faces.
    glUniform1f(g_001ce184, 0.0f);
    glCullFace(GL_BACK);
    glColorMask(GL_FALSE, GL_FALSE, GL_FALSE, GL_FALSE);
    glDepthMask(GL_TRUE);
    glDrawElements(GL_TRIANGLES, h->indexCount, GL_UNSIGNED_SHORT, nullptr);

    glColorMask(GL_TRUE, GL_TRUE, GL_TRUE, GL_TRUE);
    glDepthMask(GL_FALSE);
    glUniform1i(g_001ce180, 0);
    glDrawElements(GL_TRIANGLES, h->indexCount, GL_UNSIGNED_SHORT, nullptr);

    if (((long)g_001c0d08 & 0x30000) == 0) {      // no outline in the Rift menus
        glUniform1i(g_001ce180, 1);
        glUniform1f(g_001ce184, inflate);
        glCullFace(GL_FRONT);
        glDrawElements(GL_TRIANGLES, h->indexCount, GL_UNSIGNED_SHORT, nullptr);
        glCullFace(GL_BACK);
    }
}
