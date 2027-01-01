// Draws the eight menu panels for one eye.
#include "panels.h"
#include <GLES2/gl2ext.h>
#include <algorithm>

// Panel program g_001cdfd0: uVP, uModel, uTex, uAlpha, uUV, uProxWhite
extern GLuint g_001cdfd0;
extern GLint g_001cdfd4, g_001cdfd8, g_001cdfdc, g_001cdfe0, g_001cdfe4, g_001cdfe8;
extern GLuint g_001ce08c;                 // flat unit quad, 6 vertices
extern GLuint g_001ce094;                 // curved unit quad, 0xd8 = 216 vertices (rebuilt by 0016133c)
// GPU layer (Java onGpuLayer / onSteamLayers): a browser or video surface below or above a panel
extern int    g_001ce8a4;                 // 0 none, 1 external texture, 2 2D texture (SteamVR only)
extern float  g_001ce8a8[16];             // texture matrix
extern float  g_001ce8e8;                 // panel it belongs to
extern float  g_001ce8ec, g_001ce8f0, g_001ce8f4, g_001ce8f8;  // rectangle x0, y0, x1, y1 in panel coordinates
extern float  g_001ce920;                 // > 0.5: below the panel, otherwise above
extern GLuint g_001bc150;                 // its external texture
extern GLuint g_001ce2e4;                 // soft glow or shadow picture behind the main window
extern float  g_001ce294;                 // its strength, animated
extern float  g_001bbc68;                 // max. anisotropy, -1 = not asked yet, 0 = not available
void fn_00188634(float u, float v, float alpha, const float* viewProj, const float* model, bool curved);  // layer (part 3)

static void panelMatrix(float m[16], Vec3 p, Quat q, float sx, float sy, float sz) {
    Vec3 x = rotate(q, Vec3{1, 0, 0}) * sx, y = rotate(q, Vec3{0, 1, 0}) * sy, z = rotate(q, Vec3{0, 0, 1}) * sz;
    float r[16] = {x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, p.x, p.y, p.z, 1};
    memcpy(m, r, sizeof r);
}

// @0017aea8
void fn_0017aea8(Vec3 eye, const float* viewProj) {
    // Painter's order: farthest panel first.
    float dist[8];
    int order[8] = {0, 1, 2, 3, 4, 5, 6, 7};
    for (int i = 0; i < 8; ++i) dist[i] = length(g_001c0830[i].pos - eye);
    std::sort(order, order + 8, [&](int a, int b) { return dist[b] < dist[a]; });

    glUseProgram(g_001cdfd0);
    glUniformMatrix4fv(g_001cdfd4, 1, 0, viewProj);
    glUniform1i(g_001cdfdc, 0);
    glActiveTexture(GL_TEXTURE0);
    glEnable(GL_BLEND);
    glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);               // premultiplied
    glBindVertexArray(g_001ce08c);

    // LEFT OUT: if (g_001c10c4 != 0): window quads of the SteamVR menu (programs g_001ce3b0, g_001ce3b4,
    // external texture g_001bc168), drawn before the panels without depth test.

    for (int n = 0; n < 8; ++n) {
        const int p = order[n];
        const Panel& w = g_001c0830[p];
        if (w.shown <= 0.003f) continue;
        // "window" panels use the large opening animation.
        bool window;
        if (!g_001c10c0) window = p < 6 && ((0x34u >> p) & 1);              // 2, 4, 5
        else {
            if (!((0xb1u >> p) & 1)) continue;                              // SteamVR only: 0, 4, 5, 7 stay visible
            window = (0x7eu >> p) & 1;                                      // 4, 5
        }
        const unsigned flags = (unsigned)g_001c0d08;
        const bool rift = flags & kRift20, steam = flags & kSteamVr, home10 = flags & kHome10;
        const float inv = 1.0f - w.shown;
        const float e3 = 1.0f - inv * inv * inv;
        const float e4 = 1.0f - inv * inv * inv * inv;
        const bool spring = (flags & kV57) || (flags & kV50);
        const float bump = spring ? sinf(e3 * 3.1415927f) : 0.0f;

        // Opening animation: scale, and an offset (y, z) in panel axes that runs to zero.
        float scale, oy = 0.0f, oz = 0.0f, rest = 1.0f - e3;
        if (window) {
            if (spring) { scale = e3 * 0.11f + 0.89f + e3 * bump * 0.015f; oy = -0.048f; oz = -0.052f; }
            else        { scale = e4 * 0.08f + 0.92f;                      oy = -0.14f;  oz = -0.065f; }
            // LEFT OUT: Rift Core 2.0 (rift): scale e3*0.06+0.94, oy -0.03, oz -0.18
            // LEFT OUT: SteamVR (steam): scale e3*0.06+0.94, oy -0.024, oz -0.09
        } else if (p == 3) {                                                // keyboard
            scale = spring ? e3 * 0.09f + 0.91f + e3 * bump * 0.01f : e4 * 0.07f + 0.93f;
            oy = -0.05f; oz = -0.042f;
            rest = 1.0f - e4;
        } else if (p == 1) {                                                // dock
            scale = spring ? e3 * 0.09f + 0.91f + e3 * bump * 0.01f : e3 * 0.06f + 0.94f;
            oy = -0.032f; oz = spring ? -0.028f : -0.02f;
            // LEFT OUT: rift or steam: scale e3*0.07+0.93; rift oy -0.085, oz -0.14; steam oy -0.042, oz -0.065
        } else if (p == 6 || p == 7) {                                      // pop-ups
            scale = e3 * 0.06f + 0.94f;
            oy = -0.025f;
            // LEFT OUT: home10: scale e3*0.1+0.9, oy 0; rift: scale 1, oy 0; steam: oy -0.034, oz -0.022
        } else {
            scale = e3 * 0.05f + 0.95f;
        }
        const Vec3 pos = w.pos + rotate(w.rot, Vec3{0.0f, oy * rest * w.width, oz * rest * w.width});

        const float u = w.usedW > 0.0f ? w.usedW / (float)w.texW : 1.0f;
        const float v = w.usedH > 0.0f ? w.usedH / (float)w.texH : 1.0f;

        // Close to the face the panel becomes translucent and whiter.
        float prox = 0.0f, alpha = 1.0f;
        if (p != 0 && !steam) {
            const Vec3 l = rotate(conj(w.rot), eye - pos);
            const float hx = u * w.unitW * scale * w.width * 0.5f, hy = v * w.unitH * scale * w.width * 0.5f;
            const float dx = l.x - clampf(l.x, -hx, hx), dy = l.y - clampf(l.y, -hy, hy);
            const float d = sqrtf(dy * dy + dx * dx + l.z * l.z);
            const bool nearLayout = rift || (g_001c0cc0 <= 0.5f && (flags & kV57));
            const float t = clamp01(nearLayout ? (d - 0.06f) / 0.14f : (d - 0.14f) / 0.28f);
            const float s = 1.0f - t * t * (t * -2.0f + 3.0f);
            alpha = s * -0.48f + 1.0f;
            prox = s * 0.62f;
        }
        if (window || p == 3) alpha *= e4;
        else if (p == 1 || p == 6 || p == 7) alpha *= e3;
        else alpha *= w.shown;
        if (alpha <= 0.003f) continue;

        // Flat or curved mesh.
        bool curved;
        if (p == 2 && g_001c0d30 > 0.5f) {
            curved = true;                                                  // wide curved screen
        } else {
            curved = window && (steam || home10 || g_001c0cc0 > 0.5f || (flags & (kV17 | kV1)));
            if (!curved && p == 2) curved = rift;
            if (!curved && p == 1) curved = steam || (flags & (kV17 | kV1));
            if (p == 1 && rift) {
                // LEFT OUT: Rift Core 2.0 belt with its meshes, info panel, strip, fly-out and the
                // reflected dock picture (0017c018..0017cae8). It replaces the dock panel. Only when the rift2
                // models did not load (g_001cdf28 == 0 after 00181874) the original goes on and draws the
                // ordinary dock panel below, curved only if kSteamVr, kV17 or kV1 is set.
                continue;
            }
            if (p == 3 && rift) {
                // LEFT OUT: Rift Core 2.0 keyboard tray mesh below the keyboard (0017cb10..0017ced8).
            }
        }
        const GLuint vao = curved ? g_001ce094 : g_001ce08c;
        const int vertices = curved ? 216 : 6;
        const float sx = w.width * scale * u * w.unitW, sy = w.width * scale * v * w.unitH;
        float m[16];
        if (p == 2 && g_001ce2e4 != 0 && g_001ce294 > 0.005f) {
            // Glow behind the main window: 1.48 x 1.38 times as large, a little higher and behind it.
            const Vec3 back = pos + rotate(w.rot, Vec3{0.0f, scale * 0.075f * w.width, w.width * -0.145f});
            panelMatrix(m, back, w.rot, sx * 1.48f, sy * 1.38f, curved ? sx * 1.48f : 1.0f);
            glUniformMatrix4fv(g_001cdfd8, 1, 0, m);
            glUniform2f(g_001cdfe4, 1.0f, 1.0f);
            glUniform1f(g_001cdfe0, alpha * g_001ce294);
            glUniform1f(g_001cdfe8, prox * 0.5f);
            glBindTexture(GL_TEXTURE_2D, g_001ce2e4);
            glBindVertexArray(vao);
            glDrawArrays(GL_TRIANGLES, 0, vertices);
        }
        panelMatrix(m, pos, w.rot, sx, sy, curved ? sx : 1.0f);
        glUniformMatrix4fv(g_001cdfd8, 1, 0, m);
        glUniform2f(g_001cdfe4, u, v);
        glUniform1f(g_001cdfe0, alpha);
        glUniform1f(g_001cdfe8, prox);
        const bool hasLayer = g_001ce8a4 != 0 && p == (int)lroundf(g_001ce8e8);
        if (hasLayer && g_001ce920 > 0.5f) fn_00188634(u, v, alpha, viewProj, m, curved);   // below the panel

        glBindTexture(GL_TEXTURE_2D, w.texture);
        // Quality value q: 0 = default. Bit 0: trilinear + anisotropic, bits 1..2: 2 = linear only,
        // 3 = nearest mip, starting at level 1.
        const unsigned q = (unsigned)lroundf(g_001c0d28);
        const unsigned mode = q >> 1 & 3;
        const bool smooth = q == 0 || (q & 1);
        GLint filter = mode != 2 && smooth ? GL_LINEAR_MIPMAP_LINEAR : GL_LINEAR;
        if (mode == 3) filter = GL_NEAREST_MIPMAP_NEAREST;
        if (w.noMips) filter = GL_LINEAR;
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, filter);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_BASE_LEVEL, mode == 3 && !w.noMips);
        if (g_001bbc68 < 0.0f) {
            const char* ext = (const char*)glGetString(GL_EXTENSIONS);
            if (ext && strstr(ext, "GL_EXT_texture_filter_anisotropic")) glGetFloatv(GL_MAX_TEXTURE_MAX_ANISOTROPY_EXT, &g_001bbc68);
            else g_001bbc68 = 0.0f;
        }
        if (g_001bbc68 >= 2.0f)
            glTexParameterf(GL_TEXTURE_2D, GL_TEXTURE_MAX_ANISOTROPY_EXT,
                            smooth && mode < 2 ? std::fmin(g_001bbc68, 8.0f) : 1.0f);
        glBindVertexArray(vao);
        glDrawArrays(GL_TRIANGLES, 0, vertices);
        if (hasLayer && g_001ce920 <= 0.5f) fn_00188634(u, v, alpha, viewProj, m, curved);  // above the panel
    }
    glBindVertexArray(0);
}
// LEFT OUT (Rift Core 2.0 only), called from here: 00181874 (loads rift2/meshes/*.rmsh and rift2/tex/*.png),
// 00181fac (mesh loader), 00181d48 (pose of the belt fly-out). Program g_001ce2c0.
