// The avatar mirror in the home and the large picture of the avatar editor: place, hit test, drawing.
// The picture itself is the texture g_001ce14c (rendered by 00146984, part 1).
#include "avatar_state.h"

extern bool  g_001cdf25;                        // the mirror is held (grip of a controller, 0014a984)
extern bool  g_001cdf55;                        // it has a place
extern Vec3  g_001bbca0;  extern Quat g_001bbcec;  extern float g_001bbbfc;   // drawn pose; scale 1 = 0.6 x 1.0 m
extern Vec3  g_001bbcb0;  extern Quat g_001bbcfc;                             // place in the home
extern GLuint g_001ce14c, g_001ce08c;
extern GLuint g_001ce0b8;  extern GLint g_001ce0bc, g_001ce0c0, g_001ce0c4, g_001ce0c8, g_001ce0cc, g_001ce0d0, g_001ce0d4;
                                                // mirror program: uVP uModel uTex uAlpha uHover uSize uEditorMode
extern GLuint g_001ce0e4;  extern GLint g_001ce0e8, g_001ce0ec, g_001ce0f0, g_001ce0f4, g_001ce0f8;
                                                // handle program: uVP uModel uAlpha uHover uSize
extern float g_001ce258, g_001ce25c;            // hover of the glass and of the handle, 0 .. 1, animated

static Quat faceTo(Vec3 from, Vec3 to) {        // upright, +z towards "to"
    const float a = atan2f(to.x - from.x, to.z - from.z) * 0.5f;
    return {0, sinf(a), 0, cosf(a)};
}

// @00166c08  Each frame while mode = frame()[28] > 0: 1 mirror in the home, 2 avatar editor.
// hasAnchor, anchorPos, anchorRot: layout anchor of the menu (g_001cdf03, g_001ce158, g_001bbccc).
void fn_00166c08(float dt, Vec3 head, Quat headRot, int mode, bool hasAnchor, Vec3 anchorPos, Quat anchorRot) {
    if (g_001cdf25) return;
    const Vec3 f = rotate(headRot, {0, 0, -1});
    const float yaw = atan2f(-f.x, -f.z);
    const Quat look{0, sinf(yaw * 0.5f), 0, cosf(yaw * 0.5f)};
    if (!g_001cdf55) {                          // first place: left in front of the user
        g_001bbcb0 = head + rotate(look, {-1.15f, -0.08f, -1.6f});
        g_001bbcfc = faceTo(g_001bbcb0, head);
        g_001bbca0 = g_001bbcb0;
        g_001bbcec = g_001bbcfc;
        g_001bbbfc = 1.0f;
        g_001cdf55 = true;
    }
    Vec3 to;
    Quat rot;
    float scale;
    if (mode == 2) {                            // editor: straight ahead at the height of the eyes - 0.1 m
        if (hasAnchor) {
            to = anchorPos + rotate(anchorRot, {0.0f, -0.02f, -1.36f});
            to.y = head.y - 0.1f;
        } else {
            to = head + rotate(look, {0.0f, -0.1f, -1.36f});
        }
        rot = faceTo(to, head);
        scale = 0.9f;
    } else {
        to = g_001bbcb0;
        rot = g_001bbcfc;
        scale = 1.0f;
        if (mode == 1) {                        // never nearer than 1.42 m (horizontal)
            float dx = to.x - head.x, dz = to.z - head.z;
            const float l = sqrtf(dz * dz + dx * dx);
            if (l < 1.42f) {
                if (l > 0.0001f) { dx /= l; dz /= l; } else { dx = 0.0f; dz = -1.0f; }
                to.x = head.x + dx * 1.42f;
                to.z = head.z + dz * 1.42f;
                g_001bbcb0 = to;
                g_001bbcfc = rot = faceTo(to, head);
            }
        }
    }
    const float k = 1.0f - expf(dt * -9.0f);
    Quat& q = g_001bbcec;
    if (rot.x * q.x + rot.y * q.y + rot.z * q.z + rot.w * q.w < 0.0f) rot = {-rot.x, -rot.y, -rot.z, -rot.w};
    q = {q.x + k * (rot.x - q.x), q.y + k * (rot.y - q.y), q.z + k * (rot.z - q.z), q.w + k * (rot.w - q.w)};
    const float n = sqrtf(q.x * q.x + q.y * q.y + q.z * q.z + q.w * q.w);
    q = {q.x / n, q.y / n, q.z / n, q.w / n};
    g_001bbca0 = g_001bbca0 + (to - g_001bbca0) * k;
    g_001bbbfc += k * (scale - g_001bbbfc);
}

// @001687ac  Ray against the mirror from its front side: 0 nothing, 1 glass, 2 handle below it.
int fn_001687ac(Vec3 o, Vec3 d, float* dist, Vec3* hit) {
    const Vec3 n = rotate(g_001bbcec, {0, 0, 1});
    const float dn = dot(d, n);
    if (dn >= -0.0001f) return 0;
    const float t = dot(n, g_001bbca0 - o) / dn;
    if (!(t >= 0.08f && t <= 8.0f)) return 0;
    const Vec3 p = o + d * t, l = rotate(conj(g_001bbcec), p - g_001bbca0);
    const float s = g_001bbbfc, x = fabsf(l.x);
    int r = 0;
    if (x <= s * 0.145f && fabsf(l.y + s * 0.5f + s * 0.038f) <= s * 0.042f) r = 2;
    else if (x <= s * 0.3f && fabsf(l.y) <= s * 0.5f) r = 1;
    if (r) { *dist = t; *hit = p; }
    return r;
}

static void matrix(float* m, Vec3 p, Quat q, float w, float h) {
    const Vec3 x = rotate(q, {1, 0, 0}) * w, y = rotate(q, {0, 1, 0}) * h, z = rotate(q, {0, 0, 1});
    const float r[16] = {x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, p.x, p.y, p.z, 1};
    memcpy(m, r, sizeof r);
}

// @00179650
void fn_00179650(float alpha, const float* viewProj) {
    if (alpha < 0.01f || g_001ce0b8 == 0 || g_001ce14c == 0) return;
    glEnable(GL_BLEND);
    glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
    const float s = g_001bbbfc;
    const bool editor = (long)g_001c0cd0 == 2;
    float m[16];
    matrix(m, g_001bbca0, g_001bbcec, s * 0.6f, s);
    glUseProgram(g_001ce0b8);
    glUniformMatrix4fv(g_001ce0bc, 1, 0, viewProj);
    glUniformMatrix4fv(g_001ce0c0, 1, 0, m);
    glUniform1i(g_001ce0c4, 0);
    glUniform1f(g_001ce0c8, alpha);
    glUniform1f(g_001ce0cc, editor ? 0.0f : g_001ce258);
    glUniform2f(g_001ce0d0, s * 0.6f, s);
    glUniform1f(g_001ce0d4, editor ? 1.0f : 0.0f);
    glActiveTexture(GL_TEXTURE0);
    glBindTexture(GL_TEXTURE_2D, g_001ce14c);
    glBindVertexArray(g_001ce08c);
    glDrawArrays(GL_TRIANGLES, 0, 6);
    if (!editor) {                              // handle, grows by 22 % when hovered (ease out)
        const float r = 1.0f - g_001ce25c, k = 1.0f - r * r * r;
        const float w = s * 0.2f * (k * 0.222f + 1.0f), h = s * 0.013f;
        matrix(m, g_001bbca0 + rotate(g_001bbcec, {0.0f, -(s * 0.5f) - s * 0.038f, 0.002f}), g_001bbcec, w, h);
        glUseProgram(g_001ce0e4);
        glUniformMatrix4fv(g_001ce0e8, 1, 0, viewProj);
        glUniformMatrix4fv(g_001ce0ec, 1, 0, m);
        glUniform1f(g_001ce0f0, alpha);
        glUniform1f(g_001ce0f4, k);
        glUniform2f(g_001ce0f8, w, h);
        glDrawArrays(GL_TRIANGLES, 0, 6);
    }
    glBindVertexArray(0);
}
