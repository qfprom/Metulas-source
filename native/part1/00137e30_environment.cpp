// Environments: loading, animation, drawing, walking collision.
// Files: "env/<name>/scene.bin" plus textures, or an absolute folder path for added environments.
#include "part1_common.h"
#include <fcntl.h>
#include <sys/mman.h>
#include <sys/stat.h>
#include <unistd.h>

bool fn_0015d7f0_readPack(const char* name, std::vector<uint8_t>* out);                                   // 0015d7f0_asset_pack.cpp
bool fn_0015e1e4_unprotect(const char* name, const void* data, size_t size, std::vector<uint8_t>* out);    // same file

extern GLuint g_001cdf88;                             // environment program
extern GLint  g_001cdf8c, g_001cdf90, g_001cdf94, g_001cdf98, g_001cdf9c, g_001cdfa0;   // uVP uFade uEnvEye uEnvStyle uEnvSrgb uTex
extern GLint  g_001cdfa4, g_001cdfa8, g_001cdfb0;     // uModel uSkinned uColor
extern GLuint g_001cdfac;                             // identity joint UBO (0x1800 bytes = 96 matrices)
extern GLuint g_001cdfb4;                             // 1x1 white texture
extern jmethodID g_001bc068;                          // decodeAsset(String): Bitmap

// ---------------------------------------------------------------------------------------------
// A file held open: asset buffer, memory map, or an owned buffer (package entry).
struct FileView {
    AAsset* asset = nullptr;          // +00
    void*   map = nullptr;            // +08
    std::vector<uint8_t> owned;       // +10
    const uint8_t* data = nullptr;    // +28
    size_t  size = 0;                 // +30
};

// @0013a870
bool fn_0013a870_openFile(FileView* f, const char* path) {
    if (path[0] == '/') {
        int fd = open(path, O_CLOEXEC);
        if (fd < 0) { LOGE("missing file %s", path); return false; }
        struct stat st{};
        if (fstat(fd, &st) == 0 && st.st_size > 0) {
            f->map = mmap(nullptr, st.st_size, PROT_READ, MAP_PRIVATE, fd, 0);
            if (f->map == MAP_FAILED) f->map = nullptr;
            else { f->data = (const uint8_t*)f->map; f->size = st.st_size; }
        }
        close(fd);
        return f->data != nullptr;
    }
    // fn_0015d7f0: reads an entry of the bundled asset pack "m.pak", see 0015d7f0_asset_pack.cpp.
    if (fn_0015d7f0_readPack(path, &f->owned)) { f->data = f->owned.data(); f->size = f->owned.size(); return true; }
    f->asset = AAssetManager_open(g_001ce398, path, AASSET_MODE_BUFFER);
    if (!f->asset) { LOGE("missing asset %s", path); return false; }
    const void* buf = AAsset_getBuffer(f->asset);
    size_t len = AAsset_getLength(f->asset);
    // fn_0015e1e4: opens a masked asset into f->owned; false when the asset is plain.
    if (buf && fn_0015e1e4_unprotect(path, buf, len, &f->owned)) {
        AAsset_close(f->asset); f->asset = nullptr;
        f->data = f->owned.data(); f->size = f->owned.size();
    } else { f->data = (const uint8_t*)buf; f->size = len; }
    return f->data != nullptr;
}

// @0013beb4
void closeFile(FileView* f) {
    if (f->asset) AAsset_close(f->asset);
    if (f->map) munmap(f->map, f->size);
    std::vector<uint8_t>().swap(f->owned);
}

// Texture part of 00137e30 (inline there). KTX 1.1 with ASTC or plain data, else Java decodeAsset().
static GLuint loadEnvTexture(const std::string& path, int maxTex) {
    FileView f; GLuint tex = 0;
    if (fn_0013a870_openFile(&f, path.c_str()) && f.size >= 12) {
        const int32_t* h = (const int32_t*)f.data;
        if (memcmp(f.data, "\xABKTX 11", 7) != 0) {
            jstring s = g_001bc018->NewStringUTF(path.c_str());
            jobject bmp = fn_0015eed8_callObject(g_001bc018, g_001bc020, g_001bc068, s);
            fn_0014456c_clearException();
            g_001bc018->DeleteLocalRef(s);
            if (bmp) { tex = fn_0015ef48_bitmapToTexture(bmp, true); g_001bc018->DeleteLocalRef(bmp); }
        } else if (f.size >= 64) {
            uint32_t glType = h[4], glFormat = h[6], internal = h[7], w = h[9], ht = h[10];
            uint32_t mips = h[14], kv = h[15], levels = mips < 2 ? 1 : mips;
            if (glType == 0 && internal - 0x93b0 < 0x2e && !g_001c040a) {        // ASTC file, no ASTC support
                glGenTextures(1, &tex); glBindTexture(GL_TEXTURE_2D, tex);
                uint32_t c = 0xff3a302a;
                glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, 1, 1, 0, GL_RGBA, GL_UNSIGNED_BYTE, &c);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
            } else {
                // linear ASTC (93b0..93bd) becomes its sRGB twin when the swapchain is sRGB
                uint32_t ifmt = (internal >= 0x93b0 && internal <= 0x93bd && g_001c0490) ? internal + 0x20 : internal;
                int limit = maxTex < 1 ? g_001c040c : maxTex;
                if (g_001c040c > 0 && limit > g_001c040c) limit = g_001c040c;
                glGenTextures(1, &tex); glBindTexture(GL_TEXTURE_2D, tex);
                glPixelStorei(GL_UNPACK_ALIGNMENT, 4);
                size_t off = kv + 64; int out = 0;
                for (uint32_t lv = 0; lv < levels && off + 4 <= f.size; lv++) {
                    uint32_t n = *(const uint32_t*)(f.data + off);
                    if (off + 4 + n > f.size) break;
                    uint32_t lw = w >> lv, lh = ht >> lv;
                    // levels above the limit are skipped, except when it is the last one
                    if (limit < 1 || ((int)lw <= limit && (int)lh <= limit) || lv + 1 == levels) {
                        lw = lw < 2 ? 1 : lw; lh = lh < 2 ? 1 : lh;
                        if (glType == 0) glCompressedTexImage2D(GL_TEXTURE_2D, out, ifmt, lw, lh, 0, n, f.data + off + 4);
                        else glTexImage2D(GL_TEXTURE_2D, out, ifmt, lw, lh, 0, glFormat, glType, f.data + off + 4);
                        out++;
                    }
                    off += 4 + ((n + 3) & ~3u);
                }
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAX_LEVEL, (out < 2 ? 1 : out) - 1);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, out < 2 ? GL_LINEAR : GL_LINEAR_MIPMAP_LINEAR);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_REPEAT);
                if (g_001c0428) glTexParameterf(GL_TEXTURE_2D, GL_TEXTURE_MAX_ANISOTROPY_EXT, 4.0f);   // @00139040
            }
        }
    }
    closeFile(&f);
    return tex;                       // 0 when loading failed; the slot is kept
}

// @0013bc0c  Puts triangle `index` into every grid cell its bounds touch. Skips triangles over 400 cells or more.
static void addToGrid(float minX, float maxX, float minZ, float maxZ, std::vector<std::vector<int32_t>>* grid, int index) {
    auto cell = [](float v) { int c = (int)floorf(v + 32.0f); return c > 63 ? 63 : (c < 0 ? 0 : c); };
    int x0 = cell(minX), x1 = cell(maxX), z0 = cell(minZ), z1 = cell(maxZ);
    if ((z1 - z0 + 1) * (x1 - x0 + 1) >= 0x191) return;
    for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) (*grid)[z * 64 + x].push_back(index);
}

// ---------------------------------------------------------------------------------------------
// @00137e30  scene.bin, little endian, all fields 4 bytes:
//   "V40S", version 2, float radius, node count (at most 200000)
//   node:      parent, T[3], R[4], S[3], mesh, skin
//   mesh count; mesh: primitive count; primitive: material, vertex count, index count, skinned,
//              vertices (pos3 uv2 [joints4 weights4], all float), indices (u32)
//   material count; material: texture, blend, rgba
//   texture count;  texture: name length, name bytes (no padding)
//   skin count;     skin: joint count; joint: node, inverse bind matrix[16]
//   animation count; animation: node, path, interpolation, duration, key count, times[], values[] (4 for R, else 3)
bool fn_00137e30_loadEnvironment(Environment* env, const char* name, int maxTex) {
    if (!name || !*name) return false;
    std::string dir = name[0] == '/' ? std::string(name) : std::string("env/") + name;   // @00137ebc
    FileView f;
    bool opened = fn_0013a870_openFile(&f, (dir + "/scene.bin").c_str());
    const int32_t* p = (const int32_t*)f.data;
    if (!opened || f.size < 16 || p[0] != 0x53303456) { LOGE("bad scene %s", name); closeFile(&f); return false; }
    if (p[1] != 2) { LOGE("scene %s: unsupported version", name); closeFile(&f); return false; }
    const uint8_t* end = f.data + f.size;
    env->radius = *(const float*)&p[2];
    uint32_t nodeCount = p[3];
    if (nodeCount >= 0x30d41) { closeFile(&f); return false; }                            // no log here
    p += 4;
    if ((const uint8_t*)(p + (size_t)nodeCount * 14) > end) { closeFile(&f); return false; }   // 14, although a node has 13 words

    env->nodes.resize(nodeCount);                                                        // @0013aa40
    for (EnvNode& n : env->nodes) {
        n.parent = p[0]; memcpy(&n.t, p + 1, 12); memcpy(&n.r, p + 4, 16); memcpy(&n.s, p + 8, 12);
        n.mesh = p[11]; n.skin = p[12]; p += 13;
    }

    struct CpuPrim { uint32_t mesh, prim; const float* v; uint32_t nv; const uint32_t* idx; uint32_t ni; };
    std::vector<CpuPrim> cpu;                                     // unskinned triangles, used for the walk data
    uint32_t meshCount = *p++;
    env->meshes.resize(meshCount);                                                       // @0013aa84
    for (uint32_t m = 0; m < meshCount; m++) {
        uint32_t primCount = *p++;
        for (uint32_t k = 0; k < primCount; k++) {
            if ((const uint8_t*)(p + 4) > end) { LOGE("scene %s truncated", name); closeFile(&f); return false; }
            EnvPrim pr{};
            pr.material = p[0]; uint32_t nv = p[1], ni = p[2]; pr.indexCount = ni; pr.skinned = p[3] != 0; p += 4;
            uint32_t stride = pr.skinned ? 0x34 : 0x14;
            const float* v = (const float*)p;
            const uint32_t* idx = (const uint32_t*)((const uint8_t*)v + (size_t)stride * nv);
            if ((const uint8_t*)(idx + ni) > end) { LOGE("scene %s truncated", name); closeFile(&f); return false; }
            p = (const int32_t*)(idx + ni);
            if (nv) {
                pr.minR = 1e30f; pr.maxR = 0; pr.minY = 1e30f; pr.maxY = -1e30f;
                for (uint32_t i = 0; i < nv; i++) {
                    const float* q = (const float*)((const uint8_t*)v + (size_t)stride * i);
                    float r = sqrtf(q[0] * q[0] + q[1] * q[1] + q[2] * q[2]);
                    if (r < pr.minR) pr.minR = r;   if (r > pr.maxR) pr.maxR = r;
                    if (q[1] < pr.minY) pr.minY = q[1]; if (q[1] > pr.maxY) pr.maxY = q[1];
                }
            }
            glGenVertexArrays(1, &pr.vao); glBindVertexArray(pr.vao);
            glGenBuffers(1, &pr.vbo); glBindBuffer(GL_ARRAY_BUFFER, pr.vbo);
            glBufferData(GL_ARRAY_BUFFER, (size_t)stride * nv, v, GL_STATIC_DRAW);
            glEnableVertexAttribArray(0); glVertexAttribPointer(0, 3, GL_FLOAT, GL_FALSE, stride, (void*)0);
            glEnableVertexAttribArray(1); glVertexAttribPointer(1, 2, GL_FLOAT, GL_FALSE, stride, (void*)0xc);
            if (pr.skinned) {
                glEnableVertexAttribArray(2); glVertexAttribPointer(2, 4, GL_FLOAT, GL_FALSE, stride, (void*)0x14);
                glEnableVertexAttribArray(3); glVertexAttribPointer(3, 4, GL_FLOAT, GL_FALSE, stride, (void*)0x24);
            }
            glGenBuffers(1, &pr.ebo); glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, pr.ebo);
            glBufferData(GL_ELEMENT_ARRAY_BUFFER, (size_t)ni * 4, idx, GL_STATIC_DRAW);
            if (nv != 0 && ni >= 3 && !pr.skinned) cpu.push_back({m, k, v, nv, idx, ni});
            env->meshes[m].push_back(pr);
        }
    }
    glBindVertexArray(0);

    env->materials.resize(*p++);                                                         // @0013ab20
    for (EnvMaterial& m : env->materials) { memcpy(&m, p, 24); p += 6; }

    uint32_t texCount = *p++;
    const uint8_t* b = (const uint8_t*)p;
    for (uint32_t i = 0; i < texCount && b < end; i++) {
        uint32_t len = *(const uint32_t*)b; b += 4;
        if (b + len > end) { closeFile(&f); return false; }
        std::string tn((const char*)b, len); b += len;
        env->textureNames.push_back(tn);
        env->textures.push_back(loadEnvTexture(dir + "/" + tn, maxTex));
    }
    p = (const int32_t*)b;

    env->skins.resize(*p++);                                                             // @0013ab5c
    for (EnvSkin& s : env->skins) {
        uint32_t n = *p++;
        if ((const uint8_t*)(p + (size_t)n * 17) > end) { closeFile(&f); return false; }
        for (uint32_t i = 0; i < n; i++, p += 17) {
            int j = p[0]; if (j < 0 || j >= (int)env->nodes.size()) j = -1;
            s.joints.push_back(j);
            Mat4 mtx; memcpy(&mtx, p + 1, 64); s.inverseBind.push_back(mtx);
        }
        glGenBuffers(1, &s.ubo); glBindBuffer(GL_UNIFORM_BUFFER, s.ubo);
        glBufferData(GL_UNIFORM_BUFFER, 0x1800, nullptr, GL_DYNAMIC_DRAW);
    }
    glBindBuffer(GL_UNIFORM_BUFFER, 0);

    env->anims.resize(*p++);                                                             // @0013ac04
    for (EnvAnim& a : env->anims) {
        if ((const uint8_t*)(p + 5) > end) { env->anims.clear(); break; }
        a.node = p[0]; a.path = p[1]; a.interp = p[2]; a.duration = *(const float*)&p[3]; a.keys = p[4]; a.cursor = 0;
        p += 5;
        size_t comp = a.path == 1 ? 4 : 3;
        if (a.keys < 0 || (const uint8_t*)(p + (comp + 1) * (size_t)a.keys) > end) {
            LOGE("scene %s: bad animation", name); env->anims.clear(); break;            // @0013acac
        }
        const float* t = (const float*)p;
        a.times.assign(t, t + a.keys); a.values.assign(t + a.keys, t + a.keys * (comp + 1));
        p += a.keys * (comp + 1);
        if (a.node < 0 || a.node >= (int)env->nodes.size()) a.keys = 0;
    }

    // @00139538  repair indices, then order the nodes so that parents come first (cycles are cut)
    int nn = (int)env->nodes.size();
    for (EnvNode& n : env->nodes) {
        if (n.parent >= nn) n.parent = -1;
        if (n.mesh >= (int)env->meshes.size()) n.mesh = -1;
        if (n.skin >= (int)env->skins.size()) n.skin = -1;
    }
    std::vector<uint8_t> done(nn, 0); std::vector<int> chain;
    env->order.clear();
    for (int i = 0; i < nn; i++) {
        chain.clear();
        for (int j = i; j >= 0 && !done[j]; j = env->nodes[j].parent) { chain.push_back(j); done[j] = 1; }
        for (int k = (int)chain.size() - 1; k >= 0; k--) env->order.push_back(chain[k]);
    }
    env->curT.resize(nn); env->curS.resize(nn); env->curR.resize(nn); env->world.resize(nn);
    env->ready = true;
    fn_0013ae54_updateEnvironment(0.0, env);

    // @00139a00  mark the sky: primitives that are only hidden when the caller asks for it (passthrough, own sky)
    for (size_t i = 0; i < env->nodes.size(); i++) {
        int mi = env->nodes[i].mesh;
        if (mi < 0 || mi >= (int)env->meshes.size()) continue;
        const float* w = env->world[i].m;
        float s = fmaxf(sqrtf(w[0]*w[0] + w[1]*w[1] + w[2]*w[2]),
                  fmaxf(sqrtf(w[4]*w[4] + w[5]*w[5] + w[6]*w[6]), sqrtf(w[8]*w[8] + w[9]*w[9] + w[10]*w[10])));
        for (EnvPrim& pr : env->meshes[mi]) {
            bool named = false;
            if (pr.material >= 0 && pr.material < (int)env->materials.size()) {
                int ti = env->materials[pr.material].texture;
                if (ti >= 0 && ti < (int)env->textureNames.size()) {
                    std::string low = env->textureNames[ti];
                    for (char& c : low) if (c >= 'A' && c <= 'Z') c |= 0x20;
                    named = low.find("sky") != std::string::npos || low.find("aurora") != std::string::npos ||
                            low.find("stars") != std::string::npos;                      // @0013b644 = string find
                }
            }
            float nearest = s * pr.minR, farthest = s * pr.maxR;
            float top = w[13] + s * pr.maxY, height = s * (pr.maxY - pr.minY);
            if (!(nearest > 22.0f && top > 25.0f && height > 40.0f && farthest > 0.001f)) continue;
            if (!named) {
                bool dome = nearest / farthest > 0.7f && height > farthest * 0.65f;
                if (!dome && (farthest < env->radius * 0.48f || height <= farthest * 0.8f)) continue;
            }
            pr.sky = 1;
        }
    }

    // @0013a000  walk data, only when maxTex is 0 (that is the headset call)
    if (maxTex == 0) {
        env->floorGrid.assign(0x1000, {}); env->wallGrid.assign(0x1000, {});             // @0013b72c
        for (size_t i = 0; i < env->nodes.size() && env->floors.size() + env->walls.size() < 200000; i++) {
            const EnvNode& n = env->nodes[i];
            if (n.mesh < 0 || n.mesh >= (int)env->meshes.size() || n.skin >= 0) continue;
            const float* w = env->world[i].m;
            auto xf = [w](const float* q) { return Vec3{w[12] + q[1]*w[4] + q[0]*w[0] + q[2]*w[8],
                                                        w[13] + q[1]*w[5] + q[0]*w[1] + q[2]*w[9],
                                                        w[14] + q[1]*w[6] + q[0]*w[2] + q[2]*w[10]}; };
            for (const CpuPrim& c : cpu) {
                if (c.mesh != (uint32_t)n.mesh) continue;
                const EnvPrim& pr = env->meshes[n.mesh][c.prim];
                if (pr.sky) continue;
                if (pr.material >= 0 && pr.material < (int)env->materials.size() && env->materials[pr.material].blend == 1) continue;
                for (uint32_t t = 0; t < c.ni / 3; t++) {
                    if (env->floors.size() + env->walls.size() >= 200000) break;
                    const uint32_t* ix = c.idx + t * 3;
                    if (ix[0] >= c.nv || ix[1] >= c.nv || ix[2] >= c.nv) continue;
                    NavTri tri; tri.a = xf(c.v + ix[0]*5); tri.b = xf(c.v + ix[1]*5); tri.c = xf(c.v + ix[2]*5);
                    float minX = fminf(tri.a.x, fminf(tri.b.x, tri.c.x)), maxX = fmaxf(tri.a.x, fmaxf(tri.b.x, tri.c.x));
                    float minZ = fminf(tri.a.z, fminf(tri.b.z, tri.c.z)), maxZ = fmaxf(tri.a.z, fmaxf(tri.b.z, tri.c.z));
                    if (!(maxX >= -32.0f && minX <= 32.0f && maxZ >= -32.0f && minZ <= 32.0f)) continue;
                    tri.minY = fminf(tri.a.y, fminf(tri.b.y, tri.c.y)); tri.maxY = fmaxf(tri.a.y, fmaxf(tri.b.y, tri.c.y));
                    Vec3 cr = cross(tri.b - tri.a, tri.c - tri.a);
                    float len = length(cr);
                    if (len < 0.0001f) continue;
                    tri.n = cr * (1.0f / len);
                    if (fabsf(tri.n.y) > 0.62f) {                                         // floor or ceiling
                        if (tri.minY >= -2.5f && tri.maxY <= 3.6f) {
                            if (tri.n.y < 0) tri.n = tri.n * -1.0f;
                            env->floors.push_back(tri);                                  // @0013ba80
                            addToGrid(minX, maxX, minZ, maxZ, &env->floorGrid, (int)env->floors.size() - 1);
                        }
                    } else if (tri.maxY >= 0.28f && tri.maxY - tri.minY >= 0.14f && tri.minY <= 2.4f) {   // wall
                        env->walls.push_back(tri);
                        addToGrid(minX, maxX, minZ, maxZ, &env->wallGrid, (int)env->walls.size() - 1);
                    }
                }
            }
        }
        LOGI("nav %s: %zu floor tris, %zu wall tris", name, env->floors.size(), env->walls.size());
    }
    LOGI("environment %s: %zu nodes, %zu meshes, %zu textures, %zu skins, radius %.0f m", name, (size_t)nn,
         env->meshes.size(), env->textures.size(), env->skins.size(), (double)env->radius);
    closeFile(&f);
    return true;
}

// ---------------------------------------------------------------------------------------------
// Shared body of 001377fc and 00137af0. Segment a..b against the triangles of the grid cells under it.
// The smallest t wins; t, hit and normal are only written on a hit (t starts at 2.0).
static bool hitGrid(Vec3 a, Vec3 b, const std::vector<NavTri>& tris, const std::vector<std::vector<int32_t>>& grid,
                    float slack, float tMax, bool faceRay, float* t, Vec3* hit, Vec3* normal) {
    if (tris.empty() || grid.empty()) return false;
    *t = 2.0f;
    auto cell = [](float v) { int c = (int)floorf(v + 32.0f); return c > 63 ? 63 : (c < 0 ? 0 : c); };
    int x0 = cell(fminf(a.x, b.x)), x1 = cell(fmaxf(a.x, b.x)), z0 = cell(fminf(a.z, b.z)), z1 = cell(fmaxf(a.z, b.z));
    float lo = fminf(a.y, b.y) - slack, hi = fmaxf(a.y, b.y) + slack;
    Vec3 d = b - a; bool found = false;
    for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) for (int i : grid[z * 64 + x]) {
        const NavTri& tr = tris[i];
        if (!(tr.maxY >= lo && tr.minY <= hi)) continue;
        Vec3 e1 = tr.b - tr.a, e2 = tr.c - tr.a, h = cross(d, e2);
        float det = dot(e1, h);
        if (fabsf(det) < 1e-07f) continue;
        float inv = 1.0f / det; Vec3 s = a - tr.a;
        float u = dot(s, h) * inv; if (!(u >= -0.0001f && u <= 1.0001f)) continue;
        Vec3 q = cross(s, e1);
        float v = dot(d, q) * inv; if (!(v >= -0.0001f && u + v <= 1.0001f)) continue;
        float k = dot(e2, q) * inv; if (!(k >= 0.0f && k <= tMax && k < *t)) continue;
        *t = k; *hit = a + d * k; *normal = tr.n; found = true;
        if (faceRay && dot(a - b, tr.n) < 0) *normal = tr.n * -1.0f;      // turn the wall normal towards a
    }
    return found;
}
// @001377fc
bool fn_001377fc_hitFloor(Vec3 a, Vec3 b, const Environment* e, float* t, Vec3* hit, Vec3* n) {
    return hitGrid(a, b, e->floors, e->floorGrid, 0.05f, 1.0f, false, t, hit, n);
}
// @00137af0
bool fn_00137af0_hitWall(Vec3 a, Vec3 b, const Environment* e, float* t, Vec3* hit, Vec3* n) {
    return hitGrid(a, b, e->walls, e->wallGrid, 0.02f, 1.0f, true, t, hit, n);
}

// ---------------------------------------------------------------------------------------------
// @0013bf08 nlerp along the short way (out of line copy returns x only in the pseudocode)
static Quat nlerp(Quat a, Quat b, float k) {
    if (a.x*b.x + a.y*b.y + a.z*b.z + a.w*b.w < 0) b = {-b.x, -b.y, -b.z, -b.w};
    Quat r{a.x + k*(b.x - a.x), a.y + k*(b.y - a.y), a.z + k*(b.z - a.z), a.w + k*(b.w - a.w)};
    float l = sqrtf(r.x*r.x + r.y*r.y + r.z*r.z + r.w*r.w);
    return {r.x/l, r.y/l, r.z/l, r.w/l};
}
// @0013bf7c
Mat4 fn_0013bf7c_trs(Vec3 t, Quat q, Vec3 s) {
    return {{s.x * (1 - 2*(q.z*q.z + q.y*q.y)), s.x * 2*(q.z*q.w + q.y*q.x), s.x * 2*(q.x*q.z - q.y*q.w), 0,
             s.y * 2*(q.x*q.y - q.z*q.w), s.y * (1 - 2*(q.z*q.z + q.x*q.x)), s.y * 2*(q.x*q.w + q.z*q.y), 0,
             s.z * 2*(q.y*q.w + q.z*q.x), s.z * 2*(q.y*q.z - q.x*q.w), s.z * (1 - 2*(q.y*q.y + q.x*q.x)), 0,
             t.x, t.y, t.z, 1}};
}
// @0013c044  out = a * b, column major
void fn_0013c044_mulMat(Mat4* out, const Mat4* a, const Mat4* b) {
    Mat4 r;
    for (int c = 0; c < 4; c++) for (int i = 0; i < 4; i++)
        r.m[c*4+i] = b->m[c*4]*a->m[i] + b->m[c*4+1]*a->m[4+i] + b->m[c*4+2]*a->m[8+i] + b->m[c*4+3]*a->m[12+i];
    *out = r;
}

// @0013ae54  Plays all animations at `seconds`, then world matrices and skin buffers.
void fn_0013ae54_updateEnvironment(double seconds, Environment* env) {
    if (!env->ready) return;
    for (size_t i = 0; i < env->nodes.size(); i++) {
        env->curT[i] = env->nodes[i].t; env->curR[i] = env->nodes[i].r; env->curS[i] = env->nodes[i].s;
    }
    for (EnvAnim& a : env->anims) {
        if (a.keys <= 0) continue;
        float t = a.duration > 0.0f ? (float)fmod(seconds, (double)a.duration) : 0.0f;
        int k = a.cursor;
        if (k >= a.keys || t < a.times[k]) k = 0;                  // the cursor restarts after a loop
        while (k + 1 < a.keys && a.times[k + 1] <= t) k++;
        a.cursor = k;
        int k1 = k + 1 < a.keys ? k + 1 : a.keys - 1;
        float f = 0.0f;
        if (a.interp != 1) {
            float span = a.times[k1] - a.times[k];
            if (span > 0.0f) f = clampf((t - a.times[k]) / span, 0.0f, 1.0f);
        }
        if (a.path == 1) {
            const Quat* v = (const Quat*)a.values.data(); env->curR[a.node] = nlerp(v[k], v[k1], f);
        } else {
            const Vec3* v = (const Vec3*)a.values.data();
            (a.path == 0 ? env->curT : env->curS)[a.node] = v[k] + (v[k1] - v[k]) * f;
        }
    }
    for (int i : env->order) {
        Mat4 local = fn_0013bf7c_trs(env->curT[i], env->curR[i], env->curS[i]);
        int p = env->nodes[i].parent;
        if (p < 0) env->world[i] = local; else fn_0013c044_mulMat(&env->world[i], &env->world[p], &local);
    }
    static const Mat4 I{{1,0,0,0, 0,1,0,0, 0,0,1,0, 0,0,0,1}};
    Mat4 buf[96];
    for (EnvSkin& s : env->skins) {
        size_t n = s.joints.size() > 95 ? 96 : s.joints.size();
        for (size_t j = 0; j < n; j++)
            if (s.joints[j] < 0) buf[j] = I; else fn_0013c044_mulMat(&buf[j], &env->world[s.joints[j]], &s.inverseBind[j]);
        glBindBuffer(GL_UNIFORM_BUFFER, s.ubo);
        if (n) glBufferSubData(GL_UNIFORM_BUFFER, 0, n << 6, buf);
    }
    glBindBuffer(GL_UNIFORM_BUFFER, 0);
}

// @0013c21c  Two passes: opaque, then materials with blend == 1. style = uEnvStyle (0 normal; 1 and 2 are LEFT OUT themes).
void fn_0013c21c_drawEnvironment(float fade, Vec3 eye, Environment* env, const float* vp, bool skipSky, int style) {
    if (!env->ready) return;
    glUseProgram(g_001cdf88);
    glUniformMatrix4fv(g_001cdf8c, 1, GL_FALSE, vp);
    glUniform1f(g_001cdf90, fade);
    glUniform3f(g_001cdf94, eye.x, eye.y, eye.z);
    glUniform1i(g_001cdf98, style);
    glUniform1i(g_001cdf9c, g_001c0490);
    glUniform1i(g_001cdfa0, 0);
    glActiveTexture(GL_TEXTURE0);
    for (int pass = 0; pass < 2; pass++) {
        if (pass == 0) { glDisable(GL_BLEND); glDepthMask(GL_TRUE); }
        else { glEnable(GL_BLEND); glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA); glDepthMask(GL_FALSE); }
        for (size_t i = 0; i < env->nodes.size(); i++) {
            const EnvNode& n = env->nodes[i];
            if (n.mesh < 0) continue;
            for (const EnvPrim& pr : env->meshes[n.mesh]) {
                if (skipSky && pr.sky) continue;
                if (pr.material < 0 || pr.material >= (int)env->materials.size()) continue;
                const EnvMaterial& m = env->materials[pr.material];
                if (m.color[3] < 0.01f || (m.blend == 1) != (pass == 1)) continue;
                bool skinned = pr.skinned && n.skin >= 0;
                glUniformMatrix4fv(g_001cdfa4, 1, GL_FALSE, env->world[i].m);
                glUniform1i(g_001cdfa8, skinned);
                glBindBufferBase(GL_UNIFORM_BUFFER, 0, skinned ? env->skins[n.skin].ubo : g_001cdfac);
                glUniform4fv(g_001cdfb0, 1, m.color);
                GLuint tex = (m.texture >= 0 && m.texture < (int)env->textures.size()) ? env->textures[m.texture] : g_001cdfb4;
                glBindTexture(GL_TEXTURE_2D, tex);
                glBindVertexArray(pr.vao);
                if (!pr.skinned) { glVertexAttrib4f(2, 0, 0, 0, 0); glVertexAttrib4f(3, 0, 0, 0, 0); }
                glDrawElements(GL_TRIANGLES, pr.indexCount, GL_UNSIGNED_INT, nullptr);
            }
        }
    }
    glDepthMask(GL_TRUE);
    glBindVertexArray(0);
}

// @0013c774  Deletes all GL objects and resets the struct (0013c8e0 = move assign, 0013cdcc = destructor).
void fn_0013c774_unloadEnvironment(Environment* env) {
    for (auto& mesh : env->meshes) for (EnvPrim& p : mesh) {
        if (p.vao) glDeleteVertexArrays(1, &p.vao);
        if (p.vbo) glDeleteBuffers(1, &p.vbo);
        if (p.ebo) glDeleteBuffers(1, &p.ebo);
    }
    for (GLuint t : env->textures) if (t) glDeleteTextures(1, &t);
    for (EnvSkin& s : env->skins) if (s.ubo) glDeleteBuffers(1, &s.ubo);
    Environment empty{}; empty.radius = 100.0f;
    *env = std::move(empty);
}

// Same function as seen from part 2: MappedAsset has the layout of FileView.
struct MappedAsset { uint8_t storage[0x28]; const void* data; size_t size; };
static_assert(sizeof(MappedAsset) == sizeof(FileView), "MappedAsset");
bool fn_0013a870_mapAsset(MappedAsset* out, const char* name) { return fn_0013a870_openFile((FileView*)out, name); }
