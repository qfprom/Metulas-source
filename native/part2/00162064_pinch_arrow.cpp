// The small cone between thumb and index finger of a tracked hand ("pinch arrow").
// 00162064 builds it once, 0017d934 draws it, 0016595c (001654e8_hand_tracking.cpp) animates it.
#include "hand_state.h"
#include "part2_shaders.h"

GLuint fn_0015f970_linkProgram(const char* vs, const char* fs);
extern GLuint g_001ce1b0;                       // program, 0 = not built yet
extern GLint  g_001ce1b4, g_001ce1b8, g_001ce1bc, g_001ce1c0, g_001ce1c4, g_001ce1c8;   // uVP uModel uEye uAlpha uPinch uMorph
extern int    g_001ce1cc;                       // index count
extern GLuint g_001ce1d0, g_001ce1d4, g_001ce1d8;   // VAO, VBO, EBO
extern float  g_001ce430[2], g_001ce438[2];     // click flash, pinch strength (see 0016595c)

struct ArrowVertex { Vec3 pos, nrm, dClose, dPop; };                                      // 0x30 bytes

// @00162064
void fn_00162064() {
    if (g_001ce1b0 != 0) return;
    g_001ce1b0 = fn_0015f970_linkProgram(kPinchArrowVS, kPinchArrowFS);
    g_001ce1b4 = glGetUniformLocation(g_001ce1b0, "uVP");
    g_001ce1b8 = glGetUniformLocation(g_001ce1b0, "uModel");
    g_001ce1bc = glGetUniformLocation(g_001ce1b0, "uEye");
    g_001ce1c0 = glGetUniformLocation(g_001ce1b0, "uAlpha");
    g_001ce1c4 = glGetUniformLocation(g_001ce1b0, "uPinch");
    g_001ce1c8 = glGetUniformLocation(g_001ce1b0, "uMorph");

    std::vector<ArrowVertex> v;
    std::vector<uint16_t> idx;

    // File: "PA01", vertex count n, index count, then n Vec3 each of position, normal, dClose, dPop, then u16 indices.
    MappedAsset a{};
    const bool open = fn_0013a870_mapAsset(&a, "pinch_arrow.bin");
    const uint32_t* w = (const uint32_t*)a.data;
    if (open && a.size > 11 && w[0] == 0x31304150 && w[1] && w[2] && a.size >= (size_t)w[1] * 0x30 + (size_t)w[2] * 2 + 12) {
        const uint32_t n = w[1];
        const Vec3* f = (const Vec3*)(w + 3);
        v.resize(n);                                                                    // @001642d4
        for (uint32_t i = 0; i < n; ++i) v[i] = {f[i], f[n + i], f[2 * n + i], f[3 * n + i]};
        const uint16_t* q = (const uint16_t*)(f + 4 * (size_t)n);
        idx.assign(q, q + w[2]);                                                        // @001644b4
    }
    if (v.empty()) {
        // Fallback cone: 17 rings of 21 points, tip at z = -0.0425 m, base at z = -0.0085 m, largest radius 10.2 mm.
        for (int i = 0; i < 17; ++i) {
            const float s = i / 16.0f;
            float r;
            if (s >= 0.78f) { const float k = (s - 0.78f) / 0.22f; r = sqrtf(fmaxf(1.0f - k * k, 0.0f)); }
            else r = powf(s / 0.78f, 1.05f);
            r *= 0.0102f;
            for (int j = 0; j < 21; ++j) {
                const float t = (j / 20.0f) * 2.0f * 3.1415927f, c = cosf(t), n = sinf(t);
                v.push_back({{r * c, r * n, s * 0.034f - 0.0425f},
                             {c * 0.92f, n * 0.92f, -0.39f},
                             {r * -0.35f * c, r * -0.35f * n, (1.0f - s) * -0.004f},    // thinner when pinched
                             {0.0f, 0.0f, -0.008f}});                                   // jump forward on a click
            }
        }
        for (int i = 0; i < 16; ++i) for (int j = 0; j < 20; ++j) {
            const uint16_t p = (uint16_t)(i * 21 + j), q = (uint16_t)(p + 21);
            for (uint16_t k : {p, q, (uint16_t)(q + 1), p, (uint16_t)(q + 1), (uint16_t)(p + 1)}) idx.push_back(k);
        }
    }
    glGenVertexArrays(1, &g_001ce1d0);
    glBindVertexArray(g_001ce1d0);
    glGenBuffers(1, &g_001ce1d4);
    glBindBuffer(GL_ARRAY_BUFFER, g_001ce1d4);
    glBufferData(GL_ARRAY_BUFFER, v.size() * sizeof(ArrowVertex), v.data(), GL_STATIC_DRAW);
    for (int k = 0; k < 4; ++k) {
        glEnableVertexAttribArray(k);
        glVertexAttribPointer(k, 3, GL_FLOAT, GL_FALSE, sizeof(ArrowVertex), (void*)(intptr_t)(k * 12));
    }
    glGenBuffers(1, &g_001ce1d8);
    glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, g_001ce1d8);
    glBufferData(GL_ELEMENT_ARRAY_BUFFER, idx.size() * 2, idx.data(), GL_STATIC_DRAW);
    glBindVertexArray(0);
    g_001ce1cc = (int)idx.size();
}

// @0017d934  alpha[side]: fade of the hand (pointer fade), handsOn: frame()[16], hand tracking setting
void fn_0017d934(Vec3 eye, const float* viewProj, const float* alpha, bool handsOn) {
    // Not in the Rift and SteamVR menus (the condition is kept, those menus are LEFT OUT).
    if (((unsigned)(long)g_001c0d08 & (kRift20 | kSteamVr)) != 0 || !g_001cdf05 || !handsOn || g_001ce1b0 == 0 || g_001ce1cc < 1) return;
    const auto wanted = [&](int s) { return alpha[s] > 0.01f && g_001c30f8[s].tracked && !g_001c30f8[s].fromController; };
    if (!wanted(0) && !wanted(1)) return;

    glUseProgram(g_001ce1b0);
    glUniformMatrix4fv(g_001ce1b4, 1, 0, viewProj);
    glUniform3f(g_001ce1bc, eye.x, eye.y, eye.z);
    glEnable(GL_BLEND);
    glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
    glDisable(GL_CULL_FACE);
    glEnable(GL_DEPTH_TEST);
    glDepthMask(GL_FALSE);
    glBindVertexArray(g_001ce1d0);
    for (int s = 0; s < 2; ++s) {
        if (!wanted(s)) continue;
        const HandModel& h = g_001c30f8[s];
        const Vec3 thumb = h.jointPos[5], index = h.jointPos[10];                       // finger tips
        Vec3 d = h.aimValid ? rotate(h.aimRot, {0, 0, -1}) : index - thumb;
        const float l = length(d);
        if (l > 1e-6f) d = d * (1.0f / l);
        Vec3 x = cross(d, fabsf(d.y) >= 0.9f ? Vec3{1, 0, 0} : Vec3{0, 1, 0});
        const float lx = length(x);
        if (lx > 1e-6f) x = x * (1.0f / lx);
        const Vec3 y = cross(x, d), p = thumb * 0.5f + index * 0.5f;
        const float k = 0.56f;                                                          // model scale
        const float m[16] = {x.x * k, x.y * k, x.z * k, 0, y.x * k, y.y * k, y.z * k, 0,
                             -d.x * k, -d.y * k, -d.z * k, 0, p.x, p.y, p.z, 1};
        const float pinch = clamp01(g_001ce438[s]), flash = g_001ce430[s];
        glUniformMatrix4fv(g_001ce1b8, 1, 0, m);
        glUniform1f(g_001ce1c0, alpha[s]);
        glUniform1f(g_001ce1c4, pinch);
        glUniform2f(g_001ce1c8, pinch, flash * flash * (3.0f - 2.0f * flash) * 0.65f);
        glDrawElements(GL_TRIANGLES, g_001ce1cc, GL_UNSIGNED_SHORT, nullptr);
    }
    glBindVertexArray(0);
    glDepthMask(GL_TRUE);
}
