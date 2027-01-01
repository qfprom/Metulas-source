// Small functions around the placing of the panels: wide curved window, size of a window while it is being resized,
// recentring, user positions, the v57 window frame.
#include "panels.h"

struct HomePose { Vec3 pos; Quat rot; float scale; };                                     // 0x20
struct UserPose { uint8_t moved, pad[3]; Vec3 pos; Quat rot; float scale; };              // 0x24, relative to the anchor
extern HomePose g_001ceb28[8];
extern UserPose g_001cee38[8];
extern Vec3  g_001ce158;  extern Quat g_001bbccc;  extern float g_001bbba4;               // layout anchor
extern bool  g_001cdf03;                                                                  // anchor is set
extern double g_001c0c58;                                                                 // running time, seconds
extern bool  g_001c0d58;                                                                  // OpenXR headset
extern XrSpace g_001c0460;
void fn_00147744_setAnchor(Vec3 pos, Quat rot, float scale, bool snap);                   // part 1
void fn_00160274_layoutWindows(bool snap);                                                // part 1
void fn_0015fb0c_buildCurvedStrip(float* out);                                            // part 1, 216 vertices of 5 floats
Quat fn_001811a0();
bool fn_0016538c(XrSpace space, XrTime time, Vec3* pos, Quat* rot);

extern float g_001bbba0, g_001bbbac;   // curve radius of the strip mesh in panel widths (default 1.28)
extern float g_001ce0b4;               // 0.5 / radius: half opening angle
extern GLuint g_001ce098;              // VBO of the curved strip

// @0016133c  Wide curved window (frame()[0x34] = distance in metres): the main window lies on a cylinder around the user
// with 26 pixels per degree. Returns true while this layout owns the main window.
bool fn_0016133c() {
    const float dist = g_001c0d30;
    Panel& w = g_001c0830[2];
    const bool on = dist > 0.5f && w.usedW > 0.0f && w.texW > 0;
    const float angle = w.usedW / 26.0f * 0.01745329f;
    const float radius = on ? 1.0f / angle : 1.28f;
    if (radius != g_001bbbac) {
        g_001ce0b4 = 0.5f / radius;
        g_001bbba0 = g_001bbbac = radius;
        float strip[216 * 5];
        fn_0015fb0c_buildCurvedStrip(strip);
        glBindBuffer(GL_ARRAY_BUFFER, g_001ce098);
        glBufferSubData(GL_ARRAY_BUFFER, 0, sizeof strip, strip);                         // 0x10e0
    }
    if (on) {
        w.rot = g_001bbccc;
        w.pos = g_001ce158 + rotate(g_001bbccc, {0, 0, -dist});
        w.width = dist * angle / (w.unitW * w.usedW / (float)w.texW);
        w.curveRadius = dist / w.width;
        w.targetPos = w.pos; w.targetRot = w.rot; w.targetWidth = w.width;
        g_001ceb28[2] = {w.pos, w.rot, w.width};
    }
    return on;
}

// @001641d8  View matrix (column major) of a pose: the inverse of a rigid transform.
void fn_001641d8(Vec3 p, Quat q, float* m) {
    const Quat c = conj(q);
    const Vec3 x = rotate(c, {1, 0, 0}), y = rotate(c, {0, 1, 0}), z = rotate(c, {0, 0, 1}), t = rotate(c, p);
    const float r[16] = {x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, -t.x, -t.y, -t.z, 1};
    memcpy(m, r, sizeof r);
}

// Resizing a window with the ray (0014a984): one corner stays where it is.
extern int    g_001bbc08;              // panel that is or was resized, -1 = none
extern int    g_001bbc0c;              // side of the moving corner: +1 right, -1 left
extern double g_001ce418;              // the fixed corner counts until this time
extern Vec3   g_001ce270;              // position of the fixed corner

static void placeFromCorner(Panel& p) {
    const float k = p.width * (p.unitW / (float)p.texW);                                  // metres per pixel
    p.targetPos = g_001ce270 + rotate(p.rot, {(float)g_001bbc0c * p.usedW * k * 0.5f, -p.usedH * k * 0.5f, 0.0f});
    p.pos = p.targetPos;
}

// @00168e98
void fn_00168e98(Panel* p) { placeFromCorner(*p); }

// @001660bc  Java tells the used size of a panel in pixels (after a redraw).
void fn_001660bc(float w, float h, unsigned panel) {
    if (w <= 0.0f || h <= 0.0f) return;
    Panel& p = g_001c0830[panel];
    const bool changed = fabsf(w - p.usedW) >= 0.5f || fabsf(h - p.usedH) >= 0.5f;
    if ((unsigned)g_001bbc08 == panel && g_001c0c58 < g_001ce418) {
        if (changed) { p.usedW = w; p.usedH = h; placeFromCorner(p); }
        return;
    }
    const bool first = p.usedW <= 0.0f;
    if (!first && !changed) return;
    p.usedW = w; p.usedH = h;
    if (panel == 2 || panel == 4 || panel == 5) fn_00160274_layoutWindows(first);
}

// @001662e4  Recentre the menu: in front of the head, following the look up or down only a little.
bool fn_001662e4(XrTime time) {
    Vec3 p;
    Quat q;
    if (!fn_0016538c(g_001c0460, time, &p, &q)) return false;                             // inline in the binary
    const Vec3 f = rotate(q, {0, 0, -1});
    const float pitch = asinf(clampf(f.y, -0.9f, 0.9f));
    const float l = sqrtf(f.x * f.x + f.z * f.z);
    float fx = 0.0f, fz = -1.0f;
    if (l >= 0.001f) { fx = f.x / l; fz = f.z / l; }
    const float yaw = atan2f(-fx, -fz), tilt = clampf(pitch, -0.52f, 0.42f) - 0.08f;
    const Quat rot = mul({0, sinf(yaw * 0.5f), 0, cosf(yaw * 0.5f)}, {sinf(tilt * 0.5f), 0, 0, cosf(tilt * 0.5f)});
    fn_00147744_setAnchor(p, rot, 0.58f, true);
    return true;
}

// @00168f84  Remember where the user put a panel, relative to the anchor.
void fn_00168f84(int panel, const HomePose* at) {
    if (panel < 0 || !g_001cdf03) return;
    const float k = 1.0f / fmaxf(g_001bbba4, 0.05f);
    const Quat inv = conj(g_001bbccc);
    UserPose& u = g_001cee38[panel];
    u.moved = 1;
    u.pos = rotate(inv, at->pos - g_001ce158) * k;
    u.rot = mul(inv, at->rot);
    u.scale = k * at->scale;
}

// ---------------------------------------------------------------- v57 window frame
// @00168ab4  Frame around main window and its bar. Only v57, not in the far view, window and dock visible, window not moved.
bool fn_00168ab4(Vec3* centre, Quat* rot, float* outerW, float* outerH, float* halfW, float* halfH) {
    const Panel& w = g_001c0830[2];
    if (!((unsigned)(long)g_001c0d08 & kV57) || g_001c0cc0 > 0.5f || w.shown <= 0.08f ||
        g_001c0830[1].shown <= 0.08f || g_001cee38[2].moved) return false;
    const float fx = w.usedW > 0.0f ? w.usedW / (float)w.texW : 1.0f, fy = w.usedH > 0.0f ? w.usedH / (float)w.texH : 1.0f;
    const float h0 = w.width * fy * w.unitH;
    const float h = h0 + g_001bbba4 * 0.068f + g_001bbba4 * 0.014f;                       // plus gap and bar below
    *rot = w.rot;
    *centre = w.pos + rotate(w.rot, {0.0f, (h - h0) * -0.5f, -0.004f});
    *halfW = fx * w.unitW * w.width * 0.5f + 0.004f;
    *halfH = h * 0.5f + 0.004f;
    *outerW = 2.0f * (*halfW + 0.026f);
    *outerH = 2.0f * (*halfH + 0.026f);
    return true;
}

// Captures of the closure in 0014a984 (references)
struct FrameHit {
    float *outerW, *outerH, *halfW, *halfH;   // from 00168ab4
    float *nearest, *nearX, *nearY;           // closest distance to the frame so far and where
    int   *grabbed, *hit;                     // both < 0: the ray is on nothing else
    PointerDraw* pointer;
    Quat  *rot;                               // orientation of the frame
};
extern uint8_t g_001cdf2b;                    // the ray is on the frame: 0017ac08 draws it blue

// @00168ccc  x, y: hit point in the plane of the frame. Keeps the nearest place for the glow (uHot of 0017ac08) and, with
// "mayGrab", starts the grab pointer when the point lies inside the 26 mm border.
// rayEnd comes in s3..s5, rayStart and press on the stack.
void fn_00168ccc(float x, float y, Vec3 rayEnd, FrameHit* f, bool mayGrab, Vec3 rayStart, float press) {
    const float outX = fabsf(x) - *f->outerW * 0.5f, outY = fabsf(y) - *f->outerH * 0.5f;
    const float inX = *f->halfW - fabsf(x), inY = *f->halfH - fabsf(y);
    const float d = fmaxf(fmaxf(outX, outY), 0.0f) + fmaxf(fminf(inX, inY), 0.0f);
    if (d < *f->nearest) { *f->nearest = d; *f->nearX = x; *f->nearY = y; }
    const bool inside = inY > 0.004f && inX > 0.004f;
    if (!mayGrab || *f->grabbed >= 0 || inside || *f->hit >= 0 || outY > 0.01f || outX > 0.01f) return;
    g_001cdf2b = 1;
    *f->pointer = {1, rayStart, rayEnd, 1, press > 0.6f, *f->rot, press, 1.0f, 0, 0.0f};
}

extern GLuint g_001cdfec;  extern GLint g_001cdff0, g_001cdff4, g_001cdff8, g_001cdffc, g_001ce000, g_001ce004;
                                              // shape program: uVP uModel uMode uAlpha uRect uHot
extern GLuint g_001ce08c;                     // unit quad
extern float  g_001ce248, g_001ce24c, g_001ce250, g_001ce254;   // uHot: x, y of the nearest point, glow, glow when grabbed
                                              // (UNSURE: difference of the two strengths)

static void frameMatrix(float* m, Vec3 p, Quat q, float w, float h) {
    const Vec3 x = rotate(q, {1, 0, 0}) * w, y = rotate(q, {0, 1, 0}) * h, z = rotate(q, {0, 0, 1});
    const float r[16] = {x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, p.x, p.y, p.z, 1};
    memcpy(m, r, sizeof r);
}

// @0017ac08  Draws that frame. active: g_001cdf2b or g_001cdf2c (hovered or grabbed)
void fn_0017ac08(const float* viewProj, bool active) {
    if (g_001ce250 <= 0.01f && g_001ce254 <= 0.01f) return;
    Vec3 c; Quat q; float ow, oh, hw, hh;
    if (!fn_00168ab4(&c, &q, &ow, &oh, &hw, &hh)) return;
    const float a = fminf(g_001c0830[1].shown, g_001c0830[2].shown);
    if (a <= 0.01f) return;
    float m[16];
    frameMatrix(m, c, q, ow, oh);
    glUseProgram(g_001cdfec);
    glUniformMatrix4fv(g_001cdff0, 1, 0, viewProj);
    glUniformMatrix4fv(g_001cdff4, 1, 0, m);
    glUniform1i(g_001cdff8, 5);                                                           // mode 5: frame with glow
    glUniform1f(g_001cdffc, a);
    glUniform4f(g_001ce000, ow, oh, hw, hh);
    glUniform4f(g_001ce004, g_001ce248, g_001ce24c, g_001ce250, g_001ce254);
    glBindVertexArray(g_001ce08c);
    if (active) glVertexAttrib4f(2, 0.25f, 0.62f, 1.00f, 0.44f);
    else        glVertexAttrib4f(2, 0.86f, 0.89f, 0.94f, 0.28f);
    glEnable(GL_BLEND);
    glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
    glDepthMask(GL_FALSE);
    glDrawArrays(GL_TRIANGLES, 0, 6);
    glDepthMask(GL_TRUE);
    glBindVertexArray(0);
}

extern GLuint g_001ce09c, g_001ce0a0;         // VAO and VBO for small coloured shapes, 9 floats per vertex: pos, uv, rgba

// @0017a928  Dark ghost where a dragged window will snap to: w x h metres, 30 mm behind "at". The caller draws it for
// window g_001bbc00 (2, 4 or 5) at its home pose g_001ceb28 while it is nearer than 0.16 * scale, or at g_001ce5f8 when
// g_001bbc04 >= 0 (place of another window, to swap).
void fn_0017a928(float w, float h, const float* viewProj, const HomePose* at) {
    const float W = w + 0.16f, H = h + 0.16f;
    float m[16];
    frameMatrix(m, at->pos + rotate(at->rot, {0, 0, -0.03f}), at->rot, W, H);
    glUseProgram(g_001cdfec);
    glUniformMatrix4fv(g_001cdff0, 1, 0, viewProj);
    glUniformMatrix4fv(g_001cdff4, 1, 0, m);
    glUniform1i(g_001cdff8, 4);                                                           // mode 4: soft rounded shadow
    glUniform1f(g_001cdffc, 1.0f);
    glUniform4f(g_001ce000, W, H, w * 0.5f, h * 0.5f);
    const float c[4] = {0.01f, 0.01f, 0.015f, 0.56f};
    const float q[6][4] = {{-0.5f, -0.5f, 0, 0}, {0.5f, -0.5f, 1, 0}, {0.5f, 0.5f, 1, 1},
                           {-0.5f, -0.5f, 0, 0}, {0.5f, 0.5f, 1, 1}, {-0.5f, 0.5f, 0, 1}};
    float v[6][9];                                                                        // @00122f94
    for (int i = 0; i < 6; ++i) {
        const float r[9] = {q[i][0], q[i][1], 0, q[i][2], q[i][3], c[0], c[1], c[2], c[3]};
        memcpy(v[i], r, sizeof r);
    }
    glBindVertexArray(g_001ce09c);
    glBindBuffer(GL_ARRAY_BUFFER, g_001ce0a0);
    glBufferSubData(GL_ARRAY_BUFFER, 0, sizeof v, v);
    glEnable(GL_BLEND);
    glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
    glDepthMask(GL_FALSE);
    glDrawArrays(GL_TRIANGLES, 0, 6);
    glDepthMask(GL_TRUE);
    glBindVertexArray(0);
}
