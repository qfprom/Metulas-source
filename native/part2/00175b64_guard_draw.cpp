// Room boundary: mesh and drawing.
#include "part2_common.h"
#include "guard_state.h"

struct GuardVertex { Vec3 p; Vec3 t; };     // t = (along, across, kind): kind 0 line, 1 wall, 2 floor, 3 cursor

void fn_0015fa44();                         // creates program, VAO and VBO once
void fn_00187d00(std::vector<GuardVertex>&, const GuardVertex& a, const GuardVertex& b,
                 const GuardVertex& c, const GuardVertex& d);              // pushes a quad as two triangles
void fn_001879bc(float y, std::vector<GuardVertex>&, const std::vector<Vec2>&, bool closed);  // ribbon, +-0.1 m wide

static Vec2 g_001ce4c0;                     // pointer position of the uploaded mesh
static float g_001ce300, g_001ce304;        // head x, z of the uploaded mesh
static GLuint g_001ce308;                   // program of the cached uniform locations
static GLint g_001ce30c, g_001ce310, g_001ce314, g_001ce318, g_001ce31c, g_001ce320, g_001ce324;
extern bool g_001c0490;                     // the swapchain is sRGB

static bool edgeTest(float x, float z, Vec2 from, Vec2 to) {
    return (from.y <= z) == (z < to.y) &&
           x < to.x + ((from.x - to.x) * (z - to.y)) / (from.y - to.y);
}

// @00175b64
// offsetY: extra height of the boundary origin. viewProj: 4x4 matrix of the eye.
// overlay: true = pass after the menus (only GUARD_ACTIVE), false = pass before them (setup modes only).
void fn_00175b64(float offsetY, const float* viewProj, bool overlay) {
    std::lock_guard<std::mutex> lock(g_001cf090);
    const int mode = g_001cf0b8;
    if (mode == GUARD_OFF || (mode == GUARD_ACTIVE) != overlay) return;
    if (overlay && g_001cf184 < 0.004f && g_001cf140 < 0.004f) return;
    fn_0015fa44();

    const float headX = g_001cf1a4[0].x, headZ = g_001cf1a4[0].z;
    bool rebuild = g_001cf14c != g_001cf148;
    if (!rebuild && !overlay)
        rebuild = hypotf(g_001ce4c0.x - g_001cf19c.x, g_001ce4c0.y - g_001cf19c.y) > 0.001f ||
                  hypotf(g_001ce300 - headX, g_001ce304 - headZ) > 0.05f;
    if (rebuild) {
        g_001ce4c0 = g_001cf19c;
        g_001cf14c = g_001cf148;
        g_001ce300 = headX;
        g_001ce304 = headZ;
        std::vector<GuardVertex> v;
        const float y = g_001cf144 + 0.006f;

        if (mode == GUARD_FLOOR) {                              // floor grid of 6 x 6 m around the head
            g_001cf1e8 = 0;
            g_001cf1ec = 0;
            fn_00187d00(v, {{headX - 3.0f, y, headZ - 3.0f}, {0, 0, 2.0f}},
                           {{headX + 3.0f, y, headZ - 3.0f}, {0, 0, 2.0f}},
                           {{headX + 3.0f, y, headZ + 3.0f}, {0, 0, 2.0f}},
                           {{headX - 3.0f, y, headZ + 3.0f}, {0, 0, 2.0f}});
        } else {
            const std::vector<Vec2>& poly = g_001cf108;
            fn_001879bc(y, v, poly, true);
            fn_001879bc(y + 0.002f, v, g_001cf120, false);
            g_001cf1e8 = (int)v.size();
            g_001cf1ec = 0;
            if (g_001cf0bc != 4) {                              // wall
                float s0 = 0.0f;
                const float low = g_001cf144, high = g_001cf144 + g_001cf0cc + 0.02f;
                for (size_t i = 0; i < poly.size(); ++i) {
                    Vec2 a = poly[i], b = poly[i == poly.size() - 1 ? 0 : i + 1];
                    float s1 = s0 + hypotf(a.x - b.x, a.y - b.y);
                    fn_00187d00(v, {{a.x, low, a.y}, {s0, 0.0f, 1.0f}}, {{b.x, low, b.y}, {s1, 0.0f, 1.0f}},
                                   {{b.x, high, b.y}, {s1, 1.0f, 1.0f}}, {{a.x, high, a.y}, {s0, 1.0f, 1.0f}});
                    s0 = s1;
                }
                g_001cf1ec = (int)v.size() - g_001cf1e8;
            }
            if (!overlay) {
                // Fill of the floor: ear clipping, at most 4000 ears.
                std::vector<Vec2> p = poly;
                for (int guard = 4000; p.size() >= 3 && guard != 0; --guard) {
                    bool cut = false;
                    size_t n = p.size();
                    for (size_t i = 0; i < n; ++i) {
                        size_t in = i + 1 == n ? 0 : i + 1, ip = (i + n - 1) % n;
                        Vec2 a = p[ip], b = p[i], c = p[in];
                        if (n != 3 && -(c.x - a.x) * (b.y - a.y) + (c.y - a.y) * (b.x - a.x) <= 0.0f) continue;
                        bool inside = false;
                        for (size_t k = 0; k < n && !inside; ++k) {
                            if (k == in || k == i || k == ip) continue;
                            bool t = false;                     // even-odd test against the triangle
                            if (edgeTest(p[k].x, p[k].y, c, a)) t = !t;
                            if (edgeTest(p[k].x, p[k].y, a, b)) t = !t;
                            if (edgeTest(p[k].x, p[k].y, b, c)) t = !t;
                            inside = t;
                        }
                        if (inside) continue;
                        for (Vec2 q : {a, b, c}) v.push_back({{q.x, y - 0.002f, q.y}, {0.0f, 0.0f, 2.0f}});
                        p.erase(p.begin() + i);
                        cut = true;
                        break;
                    }
                    if (!cut) break;
                }
                if (g_001cf17b) {                               // pointer ring, 0.2 x 0.2 m
                    float x = g_001cf19c.x, z = g_001cf19c.y, h = y + 0.004f;
                    fn_00187d00(v, {{x - 0.1f, h, z - 0.1f}, {-1, -1, 3}}, {{x + 0.1f, h, z - 0.1f}, {1, -1, 3}},
                                   {{x + 0.1f, h, z + 0.1f}, {1, 1, 3}}, {{x - 0.1f, h, z + 0.1f}, {-1, 1, 3}});
                }
            }
        }
        g_001cf1f0 = (int)v.size() - (g_001cf1ec + g_001cf1e8);
        glBindBuffer(GL_ARRAY_BUFFER, g_001cf1e4);
        if (g_001cf1f4 < (int)v.size()) {
            g_001cf1f4 = (int)v.size() + 0x200;
            glBufferData(GL_ARRAY_BUFFER, (GLsizeiptr)g_001cf1f4 * 0x18, nullptr, GL_DYNAMIC_DRAW);
        }
        if (!v.empty()) glBufferSubData(GL_ARRAY_BUFFER, 0, v.size() * 0x18, v.data());
        glBindBuffer(GL_ARRAY_BUFFER, 0);
    }

    if (g_001cf1ec + g_001cf1e8 + g_001cf1f0 == 0) return;
    glUseProgram(g_001cf1dc);
    if (g_001ce308 != g_001cf1dc) {
        g_001ce308 = g_001cf1dc;
        g_001ce30c = glGetUniformLocation(g_001cf1dc, "uVP");
        g_001ce310 = glGetUniformLocation(g_001cf1dc, "uM");
        g_001ce314 = glGetUniformLocation(g_001cf1dc, "uA");
        g_001ce318 = glGetUniformLocation(g_001cf1dc, "uB");
        g_001ce31c = glGetUniformLocation(g_001cf1dc, "uC");
        g_001ce320 = glGetUniformLocation(g_001cf1dc, "uD");
        g_001ce324 = glGetUniformLocation(g_001cf1dc, "uE");
    }
    float s, c;
    sincosf(g_001cf1d8 * 0.5f, &s, &c);                         // rotation about Y, column-major
    const float model[16] = {1.0f - 2.0f * s * s, 0, -2.0f * s * c, 0,
                             0, 1, 0, 0,
                             2.0f * s * c, 0, 1.0f - 2.0f * s * s, 0,
                             g_001cf1cc.x, g_001cf1cc.y + offsetY, g_001cf1cc.z, 1};
    glUniformMatrix4fv(g_001ce30c, 1, GL_FALSE, viewProj);
    glUniformMatrix4fv(g_001ce310, 1, GL_FALSE, model);
    glUniform4f(g_001ce314, (float)fmod(g_001cf1f8, 600.0), g_001cf184, g_001cf0c0, g_001cf0c4);
    glUniform4f(g_001ce318, g_001cf0c8, g_001cf0cc, (float)g_001cf0bc, g_001c0490 ? 1.0f : 0.0f);
    Vec4 colours[4], people[3];
    for (int i = 0; i < 4; ++i)
        colours[i] = {g_001cf0d8[i * 3], g_001cf0d8[i * 3 + 1], g_001cf0d8[i * 3 + 2], 1.0f};
    for (int i = 0; i < 3; ++i)
        people[i] = {g_001cf1a4[i].x, g_001cf1a4[i].y, g_001cf1a4[i].z, g_001cf1c8[i] ? 1.0f : 0.0f};
    glUniform4fv(g_001ce31c, 4, &colours[0].x);
    glUniform4fv(g_001ce320, 3, &people[0].x);
    const float open = g_001cf108.empty() ? 1.0f : 0.0f;
    const float reach = mode == GUARD_FLOOR ? 2.6f : 0.0f;
    const float line = overlay ? g_001cf140 : 1.0f;
    glUniform4f(g_001ce324, open, g_001cf144, reach, line);

    glDisable(GL_DEPTH_TEST);
    glDepthMask(GL_FALSE);
    glDisable(GL_CULL_FACE);
    glEnable(GL_BLEND);
    glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
    glBindVertexArray(g_001cf1e0);
    const int style = g_001cf0bc;
    if (g_001cf1ec != 0) {
        if (style > 4) glUniform4f(g_001ce324, open, g_001cf144, 0.0f, g_001cf180);
        glDrawArrays(GL_TRIANGLES, g_001cf1e8, g_001cf1ec);     // wall
        if (style > 4) glUniform4f(g_001ce324, open, g_001cf144, reach, line);
    }
    if (g_001cf1f0 != 0) glDrawArrays(GL_TRIANGLES, g_001cf1ec + g_001cf1e8, g_001cf1f0);   // floor, pointer
    if (g_001cf1e8 != 0) glDrawArrays(GL_TRIANGLES, 0, g_001cf1e8);                         // line
    glBindVertexArray(0);
    glDepthMask(GL_TRUE);
    glEnable(GL_DEPTH_TEST);
}
