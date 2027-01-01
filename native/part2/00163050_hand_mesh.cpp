// Mesh of a tracked hand: the real one from "hand_mesh.bin" or a hand built from tubes.
#include "hand_state.h"

struct HandVertex { Vec3 pos, nrm; float joints[4], weights[4]; };                        // 0x38 bytes

static void uploadHand(HandModel* h, const void* v, size_t vBytes, const void* idx, size_t n) {
    glGenVertexArrays(1, &h->vao);
    glBindVertexArray(h->vao);
    glGenBuffers(1, &h->vbo);
    glBindBuffer(GL_ARRAY_BUFFER, h->vbo);
    glBufferData(GL_ARRAY_BUFFER, vBytes, v, GL_STATIC_DRAW);
    const int size[4] = {3, 3, 4, 4}, offset[4] = {0x00, 0x0c, 0x18, 0x28};
    for (int k = 0; k < 4; ++k) {
        glEnableVertexAttribArray(k);
        glVertexAttribPointer(k, size[k], GL_FLOAT, GL_FALSE, sizeof(HandVertex), (void*)(intptr_t)offset[k]);
    }
    glGenBuffers(1, &h->ebo);
    glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, h->ebo);
    glBufferData(GL_ELEMENT_ARRAY_BUFFER, n * 2, idx, GL_STATIC_DRAW);
    glBindVertexArray(0);
    h->indexCount = (int)n;
}

// @00163050  index: number of the hand in the file (0 left, 1 right). Returns true if the mesh is usable.
// File: "HM02", then per hand: 12 words header, 26 inverse bind matrices, 26 Vec3, 26 quaternions, 26 Vec3,
// vertices (0x38 bytes), u16 indices.
bool fn_00163050(HandModel* h, int index) {
    if (h->loaded) return true;
    MappedAsset a{};
    const bool open = fn_0013a870_mapAsset(&a, "hand_mesh.bin");
    if (!open || a.size <= 7 || *(const uint32_t*)a.data != 0x32304d48) return false;
    if (index < 0) return false;            // UNSURE: the binary returns an undefined register here; never called so
    const uint8_t* end = (const uint8_t*)a.data + a.size;
    const uint8_t* p = (const uint8_t*)a.data + 4;
    for (int k = 0;; ++k) {
        if (end - p < 0x30) return false;
        const uint32_t* w = (const uint32_t*)p;
        const uint32_t vc = w[0], ic = w[1];
        if (vc == 0 || ic == 0) return false;
        const size_t vBytes = (size_t)vc * sizeof(HandVertex), iBytes = (size_t)ic * 2;
        const uint8_t* body = p + 0x30;
        const size_t fixed = 26 * 64 + 26 * 12 + 26 * 16 + 26 * 12;                     // 0xa90
        if (body + fixed + vBytes + iBytes > end) return false;
        if (k < index) { p = body + fixed + vBytes + iBytes; continue; }

        const float* f = (const float*)p;
        h->cuff    = {f[2], f[3], f[4], f[5]};
        h->headerA = {f[2], f[3], f[4]};
        // UNSURE: words 6..8 are not read; words 9..11 are stored without a visible meaning
        h->headerB = {f[9], f[10], f[11]};
        memcpy(h->inverseBind, body, sizeof h->inverseBind);
        memcpy(h->fileVecA, body + 26 * 64, sizeof h->fileVecA);
        // the 26 quaternions behind it are skipped
        memcpy(h->fileVecB, body + 26 * 64 + 26 * 12 + 26 * 16, sizeof h->fileVecB);
        const uint8_t* verts = body + fixed;
        uploadHand(h, verts, vBytes, verts + vBytes, ic);
        h->realMesh = true;
        h->loaded = true;
        __android_log_print(ANDROID_LOG_INFO, "Metulas", "Loaded real sculpted hand mesh %d: %u verts, %u tris", index, vc, ic / 3);
        return true;
    }
}

struct TubeContext { const Vec3* joints; std::vector<HandVertex>* v; std::vector<uint16_t>* idx; };

// @001645ec  Tube from joint a to joint b: 5 rings of 8 points, radius r0 to r1, squashed by "flat" in its second axis.
static void fn_001645ec(float r0, float r1, float flat, const TubeContext* c, int a, int b) {
    const Vec3 pa = c->joints[a], d = c->joints[b] - pa;
    const float l = length(d);
    const Vec3 dir = l <= 1e-4f ? Vec3{0, 0, -1} : d * (1.0f / l);
    const Vec3 up = fabsf(dir.y) >= 0.9f ? Vec3{1, 0, 0} : Vec3{0, 1, 0};
    const auto norm = [](Vec3 q) { const float n = length(q); return n > 1e-6f ? q * (1.0f / n) : q; };
    const Vec3 u = norm(cross(up, dir)), v = norm(cross(dir, u));
    const int base = (int)c->v->size();
    for (int i = 0; i < 5; ++i) {
        const float t = i / 4.0f, r = r0 + (r1 - r0) * t;
        for (int j = 0; j < 8; ++j) {
            const float ang = j / 8.0f * 6.2831855f;
            const Vec3 n = norm(u * cosf(ang) + v * (sinf(ang) * flat));
            c->v->push_back({pa + d * t + n * r, n, {(float)a, (float)b, 0, 0}, {1.0f - t, t, 0, 0}});
        }
    }
    for (int i = 0; i < 4; ++i) for (int j = 0; j < 8; ++j) {
        const uint16_t p = (uint16_t)(base + i * 8 + j), q = (uint16_t)(p + 8),
                       s = (uint16_t)(base + i * 8 + 8 + ((j + 1) & 7)), e = (uint16_t)(base + i * 8 + ((j + 1) & 7));
        for (uint16_t k : {p, q, s, p, s, e}) c->idx->push_back(k);
    }
}

// @00163954  Fallback hand. side: 0 left, 1 right (mirrors x)
void fn_00163954(HandModel* h, int side) {
    if (h->loaded) return;
    const float s = side ? 1.0f : -1.0f;
    const Vec3 J[26] = {                                          // XrHandJointEXT order, metres
        {0, 0, -0.045f}, {0, 0, 0},                               // palm, wrist
        {-0.022f * s, -0.008f, -0.015f}, {-0.036f * s, -0.012f, -0.042f},                             // thumb
        {-0.046f * s, -0.014f, -0.068f}, {-0.054f * s, -0.015f, -0.090f},
        {-0.01728f * s, 0.002f, -0.032f}, {-0.024f * s, 0, -0.078f}, {-0.024f * s, 0, -0.11848f},     // index
        {-0.024f * s, 0, -0.14608f}, {-0.024f * s, 0, -0.170f},
        {-0.00432f * s, 0.002f, -0.032f}, {-0.006f * s, 0, -0.078f}, {-0.006f * s, 0, -0.122f},       // middle
        {-0.006f * s, 0, -0.152f}, {-0.006f * s, 0, -0.178f},
        {0.00864f * s, 0.002f, -0.032f}, {0.012f * s, 0, -0.078f}, {0.012f * s, 0, -0.11848f},        // ring
        {0.012f * s, 0, -0.14608f}, {0.012f * s, 0, -0.170f},
        {0.02088f * s, 0.002f, -0.032f}, {0.029f * s, 0, -0.078f}, {0.029f * s, 0, -0.111f},          // little
        {0.029f * s, 0, -0.1335f}, {0.029f * s, 0, -0.153f}};
    for (int j = 0; j < 26; ++j) {                                // inverse of a pure translation
        const float m[16] = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, -J[j].x, -J[j].y, -J[j].z, 1};
        memcpy(h->inverseBind[j], m, sizeof m);
    }
    h->cuff = {0, 0, -1, 0.03f};
    std::vector<HandVertex> v;
    std::vector<uint16_t> idx;
    const TubeContext c{J, &v, &idx};
    struct T { float r0, r1, flat; int a, b; };
    static const T kTubes[] = {
        {0.028f, 0.036f, 0.42f, 1, 0}, {0.034f, 0.032f, 0.38f, 0, 11},                                // palm
        {0.015f, 0.014f, 1, 1, 2}, {0.013f, 0.011f, 1, 2, 3}, {0.011f, 0.0095f, 1, 3, 4}, {0.0095f, 0.0075f, 1, 4, 5},
        {0.01265f, 0.011f, 1, 6, 7}, {0.011f, 0.00946f, 1, 7, 8}, {0.00946f, 0.00814f, 1, 8, 9}, {0.00814f, 0.00682f, 1, 9, 10},
        {0.01265f, 0.011f, 1, 11, 12}, {0.011f, 0.00946f, 1, 12, 13}, {0.00946f, 0.00814f, 1, 13, 14}, {0.00814f, 0.00682f, 1, 14, 15},
        {0.01265f, 0.011f, 1, 16, 17}, {0.011f, 0.00946f, 1, 17, 18}, {0.00946f, 0.00814f, 1, 18, 19}, {0.00814f, 0.00682f, 1, 19, 20},
        {0.010925f, 0.0095f, 1, 21, 22}, {0.0095f, 0.00817f, 1, 22, 23}, {0.00817f, 0.00703f, 1, 23, 24}, {0.00703f, 0.00589f, 1, 24, 25}};
    for (const T& t : kTubes) fn_001645ec(t.r0, t.r1, t.flat, &c, t.a, t.b);
    uploadHand(h, v.data(), v.size() * sizeof(HandVertex), idx.data(), idx.size());
    h->loaded = true;
}
