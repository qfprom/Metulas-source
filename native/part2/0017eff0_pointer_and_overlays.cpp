// Pointer ray with cursor, procedural background, and full-screen overlays.
#include "panels.h"


// Simple colour program g_001cdfec: uVP, uModel, uMode, uAlpha, uRect, uHot.
// Vertex: position vec3, uv vec2, colour vec4 (0x24 bytes).
// uMode 0 vertex colour, 1 cursor, 2 full-screen multiply; 6 and 7 are the two parts of the Rift 2.0 ray.
extern GLuint g_001cdfec;
extern GLint g_001cdff0, g_001cdff4, g_001cdff8, g_001cdffc, g_001ce000, g_001ce004;
extern GLuint g_001ce09c, g_001ce0a0;       // dynamic VAO and VBO, 6 vertices
extern GLuint g_001ce08c;
struct ColorVertex { Vec3 p; float u, v, r, g, b, a; };

static const float kIdentity[16] = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
static const float kFullScreen[16] = {2, 0, 0, 0, 0, 2, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};

// @0017eff0
void fn_0017eff0(Vec3 eye, const float* viewProj, const PointerDraw* p) {
    if (!p->active) return;
    const unsigned flags = (unsigned)g_001c0d08;
    const bool v57 = flags & kV57;
    // LEFT OUT: kRift20: animated ray length (g_001bbc6c), cursor growth (g_001ce364) and click ring (g_001ce368).
    glUseProgram(g_001cdfec);
    glUniformMatrix4fv(g_001cdff0, 1, 0, viewProj);
    glUniform1f(g_001cdffc, 1.0f);
    glUniform1i(g_001cdff8, 0);
    glEnable(GL_BLEND);
    glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
    glBindVertexArray(g_001ce09c);
    glBindBuffer(GL_ARRAY_BUFFER, g_001ce0a0);
    glDepthMask(GL_FALSE);

    if (!p->direct) {
        Vec3 dir = p->end - p->start;
        const float len = length(dir);
        dir = len > 0.0001f ? dir * (1.0f / len) : Vec3{0, 0, -1};
        Vec3 side = cross(dir, eye - p->start);                // the ribbon faces the eye
        const float sl = length(side);
        if (sl > 1e-06f) side = side * (1.0f / sl);
        // LEFT OUT: kRift20 (own two-part ray), kHome10 (full length, 1.8 / 2.4 mm), kSteamVr (full length, 0.55 / 0.68 mm)

        // Only a short ray: it fades out after 0.28 m (0.36 m on a panel); v57 0.26 m (0.34 m).
        float shown = p->hit ? std::min(len, v57 ? 0.34f : 0.36f) : (v57 ? 0.26f : 0.28f);
        shown = std::max(shown, 0.03f);
        const float w0 = v57 ? 0.002f : 0.00095f, w1 = v57 ? 0.0027f : 0.0015f;   // half widths in metres
        const Vec3 a = p->start + dir * -0.008f, b = p->start + dir * shown;
        float r = 1.0f, g = 1.0f, bl = 1.0f;
        if (p->pressed) { r = v57 ? 0.85f : 0.19f; g = v57 ? 0.93f : 0.49f; bl = v57 ? 1.0f : 0.95f; }
        const float a0 = v57 ? 0.78f : 0.62f;                  // alpha at the hand, 0 at the far end
        const ColorVertex v[6] = {
            {a - side * w0, 0, 0, r, g, bl, a0}, {a + side * w0, 0, 0, r, g, bl, a0}, {b + side * w1, 0, 0, r, g, bl, 0},
            {a - side * w0, 0, 0, r, g, bl, a0}, {b + side * w1, 0, 0, r, g, bl, 0},  {b - side * w1, 0, 0, r, g, bl, 0}};
        glBufferSubData(GL_ARRAY_BUFFER, 0, sizeof v, v);
        glUniformMatrix4fv(g_001cdff4, 1, 0, kIdentity);
        glDrawArrays(GL_TRIANGLES, 0, 6);
    }
    if (p->cursorAlpha > 0.01f) {
        bool idle = !p->pressed;
        float fill, size;                                      // uRect.x, half size in metres
        bool big = v57;                                        // dot of the v57 style, also used for direct touch
        if (p->direct) {
            if (!v57) big = true;
            fill = p->pressed ? 1.0f : std::max((p->nearness - 0.35f) * 0.65f, 0.0f);
            size = clamp01(p->nearness) * -0.0034f + 0.0076f;
        } else {
            fill = p->pressed ? 1.0f : clamp01(p->press);
            const float d = std::max(std::fmin(length(p->end - eye), 4.5f), 0.55f);
            // constant size on the retina: grows with the distance
            size = big ? 0.0078f * d * (fill * -0.16f + 1.0f) : 0.0034f * d * (fill * -0.17f + 1.0f);
            // LEFT OUT: kSteamVr: 0.0036 * d * (fill * -0.14 + 1); kRift20: 0.0078 * d
        }
        (void)idle;                                            // only changes the colour of the SteamVR cursor
        const float s = size;
        const ColorVertex v[6] = {{{-s, -s, 0}, 0, 0, 1, 1, 1, 1}, {{s, -s, 0}, 1, 0, 1, 1, 1, 1}, {{s, s, 0}, 1, 1, 1, 1, 1, 1},
                                  {{-s, -s, 0}, 0, 0, 1, 1, 1, 1}, {{s, s, 0}, 1, 1, 1, 1, 1, 1},  {{-s, s, 0}, 0, 1, 1, 1, 1, 1}};
        glBufferSubData(GL_ARRAY_BUFFER, 0, sizeof v, v);
        const Vec3 x = rotate(p->surface, Vec3{1, 0, 0}), y = rotate(p->surface, Vec3{0, 1, 0}), z = rotate(p->surface, Vec3{0, 0, 1});
        const Vec3 t = p->end + rotate(p->surface, Vec3{0, 0, 0.0025f});   // 2.5 mm in front of the panel
        const float m[16] = {x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, t.x, t.y, t.z, 1};
        glUniformMatrix4fv(g_001cdff4, 1, 0, m);
        glUniform1f(g_001cdffc, p->cursorAlpha);
        // uRect = (fill, style, -, -): style 0 small dot (v44), 1 v57 ring and dot; 2 Rift 2.0, 3 SteamVR (LEFT OUT)
        glUniform4f(g_001ce000, fill, big ? 1.0f : 0.0f, 0.0f, 0.0f);
        glUniform1i(g_001cdff8, 1);
        glDisable(GL_DEPTH_TEST);
        glDrawArrays(GL_TRIANGLES, 0, 6);
        glEnable(GL_DEPTH_TEST);
    }
    glDepthMask(GL_TRUE);
    glBindVertexArray(0);
}

// Multiplies the whole picture with a colour.
static void multiplyScreen(float r, float g, float b) {
    glUseProgram(g_001cdfec);
    glUniformMatrix4fv(g_001cdff0, 1, 0, kIdentity);
    glUniformMatrix4fv(g_001cdff4, 1, 0, kFullScreen);
    glUniform1f(g_001cdffc, 1.0f);
    glUniform1i(g_001cdff8, 2);
    glBindVertexArray(g_001ce08c);
    glVertexAttrib4f(2, r, g, b, 1.0f);
    glDisable(GL_DEPTH_TEST);
    glDepthMask(GL_FALSE);
    glEnable(GL_BLEND);
    glBlendFuncSeparate(GL_DST_COLOR, GL_ZERO, GL_ZERO, GL_ONE);
    glDrawArrays(GL_TRIANGLES, 0, 6);
    glEnable(GL_DEPTH_TEST);
    glDepthMask(GL_TRUE);
    glBindVertexArray(0);
}

// @00180308  night shift: warm tint. Called when g_001c0c88 (frame()[0xa]) > 0.5.
void fn_00180308() { multiplyScreen(1.0f, 0.84f, 0.64f); }

// @00180448  colour filter, frame()[0x28] = g_001c0d00, 1..4. Values read from 0x123338 (b), 0x123344 (g), 0x123350 (r).
void fn_00180448(int filter) {
    static const float kR[3] = {1.0f, 0.92f, 1.0f}, kG[3] = {0.88f, 1.0f, 0.96f}, kB[3] = {0.96f, 0.96f, 0.8f};
    if (filter >= 5) return;
    if (filter >= 1 && filter <= 3) multiplyScreen(kR[filter - 1], kG[filter - 1], kB[filter - 1]);
    else multiplyScreen(0.86f, 0.86f, 0.86f);
}

// @001805dc  fade to black. Called with max(g_001ce2b0, max(g_001ce288 * 0.72, g_001c0ce8)).
void fn_001805dc(float alpha) {
    if (alpha <= 0.003f) return;
    glUseProgram(g_001cdfec);
    glUniformMatrix4fv(g_001cdff0, 1, 0, kIdentity);
    glUniformMatrix4fv(g_001cdff4, 1, 0, kFullScreen);
    glUniform1f(g_001cdffc, std::fmin(alpha, 1.0f));
    glUniform1i(g_001cdff8, 0);
    glBindVertexArray(g_001ce08c);
    glVertexAttrib4f(2, 0.0f, 0.0f, 0.0f, 1.0f);
    glDisable(GL_DEPTH_TEST);
    glDepthMask(GL_FALSE);
    if (alpha >= 0.995f) glDisable(GL_BLEND);
    else { glEnable(GL_BLEND); glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA); }
    glDrawArrays(GL_TRIANGLES, 0, 6);
    glEnable(GL_DEPTH_TEST);
    glDepthMask(GL_TRUE);
    glBindVertexArray(0);
}

// Procedural backgrounds of the v57 menu, program g_001ce068: uVP, uEye, uMode, uTime, uFade, uSrgb, uHasTex, uTex
extern GLuint g_001ce068;
extern GLint g_001ce06c, g_001ce070, g_001ce074, g_001ce078, g_001ce07c, g_001ce080, g_001ce084, g_001ce088;
extern GLuint g_001ce2b8;       // picture for mode 7 (loaded by 00166564)
extern GLuint g_001ce0a4;       // cube, 36 vertices

// @00176df4  mode = flags >> 8 & 7 of g_001c0d08, only with kV57
void fn_00176df4(Vec3 eye, float fade, double time, const float* viewProj, int mode) {
    if (fade <= 0.002f) return;
    glDisable(GL_DEPTH_TEST);
    glDepthMask(GL_FALSE);
    glDisable(GL_BLEND);
    glDisable(GL_CULL_FACE);
    glUseProgram(g_001ce068);
    glUniformMatrix4fv(g_001ce06c, 1, 0, viewProj);
    glUniform3f(g_001ce070, eye.x, eye.y, eye.z);
    glUniform1i(g_001ce074, mode);
    glUniform1f(g_001ce078, (float)time);
    glUniform1f(g_001ce07c, fade);
    glUniform1i(g_001ce080, g_001c0490);
    const bool picture = mode == 7 && g_001ce2b8 != 0;
    glUniform1i(g_001ce084, picture);
    if (picture) {
        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, g_001ce2b8);
        glUniform1i(g_001ce088, 0);
    }
    glBindVertexArray(g_001ce0a4);
    glDrawArrays(GL_TRIANGLES, 0, 36);
    glBindVertexArray(0);
    glEnable(GL_DEPTH_TEST);
    glDepthMask(GL_TRUE);
}
// The sky of environment 11 (00176f80) and its animation (00170cdc) are in 00176f80_frame_sky.cpp.
