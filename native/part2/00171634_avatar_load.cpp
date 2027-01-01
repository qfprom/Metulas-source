// Avatar loader. File: assets "avatars/av_%02d.av3".
#include "avatar_state.h"

std::vector<uint8_t> fn_0015fd50_loadAsset(const char* asset);           // read a bundled asset (part 1)
GLuint fn_0015f970_linkProgram(const char* vs, const char* fs);
void fn_00187014(MetaAvatar* a);                               // delete its GL objects
GLuint fn_00187284(const uint8_t** cursor, const uint8_t* end, GLenum format);   // texture with mip chain

static GLuint g_001cdefc; static GLint g_001bbb8c;             // small program that renders the base texture

// Header, little endian, 0x30 bytes:
//  +0 "AVA3" (0x4d335641)  +4 vertices  +8 indices 1  +0xc indices 0  +0x10 joints  +0x14 (not read)
//  +0x18 posMin vec3  +0x24 posSpan vec3
// then vertices (0x20 each), indices 1 (u16), indices 0 (u16), joints (0x7c each), 3 textures.
// @00171634  returns true when the avatar is loaded
bool fn_00171634(MetaAvatar* a, unsigned idIn) {
    int id = std::max(0, std::min((int)idIn, 31));
    if (id == a->id && a->vao != 0) return true;
    fn_00187014(a);
    char name[64];
    snprintf(name, sizeof name, "avatars/av_%02d.av3", id);
    std::vector<uint8_t> file = fn_0015fd50_loadAsset(name);
    const int* h = (const int*)file.data();
    if (file.size() < 0x30 || h[0] != 0x4d335641) {
        __android_log_print(6, "Metulas", "MetaAvatar: failed to load %s (%zu bytes)", name, file.size());
        return false;
    }
    a->vertexCount = h[1];
    a->indexCount1 = h[2];
    a->indexCount0 = h[3];
    a->jointCount = h[4];
    memcpy(&a->posMin, h + 6, 12);
    memcpy(&a->posSpan, h + 9, 12);
    const uint8_t* p = file.data() + 0x30;
    const uint8_t* end = file.data() + file.size();
    const long vbytes = (long)h[1] * 0x20, i1 = (long)h[2] * 2, i0 = (long)h[3] * 2;
    if (p + (long)h[4] * 0x7c + i1 + i0 + vbytes > end) return false;

    glGenVertexArrays(1, &a->vao);
    glBindVertexArray(a->vao);
    glGenBuffers(1, &a->vbo);
    glBindBuffer(GL_ARRAY_BUFFER, a->vbo);
    glBufferData(GL_ARRAY_BUFFER, vbytes, p, GL_STATIC_DRAW);
    p += vbytes;
    struct { GLint n; GLenum t; GLboolean norm; int off; } at[8] = {
        {3, GL_UNSIGNED_SHORT, 1, 0x00},   // position, 0..1 inside posMin/posSpan
        {4, GL_BYTE,           1, 0x08},   // normal (w: UNSURE, unused pad or sign)
        {3, GL_BYTE,           1, 0x0c},   // byte 0x0f of the vertex is the material number, see below
        {2, GL_UNSIGNED_SHORT, 1, 0x10},   // uv
        {4, GL_UNSIGNED_BYTE,  0, 0x14},   // joint numbers
        {4, GL_UNSIGNED_BYTE,  1, 0x18},   // joint weights
        {3, GL_BYTE,           1, 0x1c},   // UNSURE: meaning is in the avatar shader (part 1)
        {1, GL_UNSIGNED_BYTE,  0, 0x1f},
    };
    for (int i = 0; i < 8; ++i) {
        glEnableVertexAttribArray(i);
        glVertexAttribPointer(i, at[i].n, at[i].t, at[i].norm, 0x20, (void*)(intptr_t)at[i].off);
    }
    glGenBuffers(1, &a->ibo1);
    glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, a->ibo1);
    glBufferData(GL_ELEMENT_ARRAY_BUFFER, i1, p, GL_STATIC_DRAW);
    p += i1;
    glGenBuffers(1, &a->ibo0);
    glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, a->ibo0);
    glBufferData(GL_ELEMENT_ARRAY_BUFFER, i0, p, GL_STATIC_DRAW);
    p += i0;
    glBindVertexArray(0);

    a->joints.resize(a->jointCount);
    a->worldPos.resize(a->jointCount);
    a->worldRot.resize(a->jointCount);
    a->scale.assign(a->jointCount, Vec3{1, 1, 1});
    a->matrices.resize(0x90 * 16);                             // new entries are identity matrices
    for (int i = 0; i < a->jointCount; ++i, p += 0x7c) memcpy(&a->joints[i], p, 0x7c);

    a->baseTex = fn_00187284(&p, end, 0x93d4);   // GL_COMPRESSED_SRGB8_ALPHA8_ASTC_6x6
    a->normTex = fn_00187284(&p, end, 0x93b4);   // GL_COMPRESSED_RGBA_ASTC_6x6
    a->ormTex  = fn_00187284(&p, end, 0x93b4);
    a->skinLum = 0.62f;                          // @0010e6b8
    a->hairLum = 0.26f;
    a->outfitLum = 0.42f;

    if (a->baseTex) {
        // Mean brightness of skin, hair and outfit, so that the colour picker can recolour them.
        // The base texture is drawn into a 128x128 RGBA8 target (gamma 2.2) and read back.
        if (g_001cdefc == 0) {
            g_001cdefc = fn_0015f970_linkProgram(
R"(#version 300 es
out vec2 vUV;
void main() {
  vec2 p = vec2((gl_VertexID == 1) ? 3.0 : -1.0, (gl_VertexID == 2) ? 3.0 : -1.0);
  gl_Position = vec4(p, 0.0, 1.0);
  vUV = p * 0.5 + 0.5;
})",
R"(#version 300 es
precision mediump float;
in vec2 vUV;
uniform sampler2D uT;
out vec4 o;
void main() {
  vec3 c = max(texture(uT, vUV).rgb, vec3(0.0));
  o = vec4(pow(c, vec3(1.0 / 2.2)), 1.0);
})");
            g_001bbb8c = glGetUniformLocation(g_001cdefc, "uT");
        }
        GLint oldFbo = 0, vp[4] = {};
        glGetIntegerv(GL_FRAMEBUFFER_BINDING, &oldFbo);
        glGetIntegerv(GL_VIEWPORT, vp);
        GLuint tex = 0, fbo = 0;
        glGenTextures(1, &tex);
        glBindTexture(GL_TEXTURE_2D, tex);
        glTexStorage2D(GL_TEXTURE_2D, 1, GL_RGBA8, 128, 128);
        glGenFramebuffers(1, &fbo);
        glBindFramebuffer(GL_FRAMEBUFFER, fbo);
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, tex, 0);
        glViewport(0, 0, 128, 128);
        glDisable(GL_DEPTH_TEST);
        glDisable(GL_BLEND);
        glDisable(GL_CULL_FACE);
        glUseProgram(g_001cdefc);
        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, a->baseTex);
        glUniform1i(g_001bbb8c, 0);
        glBindVertexArray(a->vao);
        glDrawArrays(GL_TRIANGLES, 0, 3);
        glBindVertexArray(0);
        std::vector<uint8_t> px(0x10000);
        glReadPixels(0, 0, 128, 128, GL_RGBA, GL_UNSIGNED_BYTE, px.data());
        glBindFramebuffer(GL_FRAMEBUFFER, oldFbo);
        glViewport(vp[0], vp[1], vp[2], vp[3]);
        glDeleteFramebuffers(1, &fbo);
        glDeleteTextures(1, &tex);

        // Vertex byte 0x1f is the material number; materials 1,2,3,5,6 count, 4 does not (mask 0x37).
        // @00123308: group per material number minus 1; groups 1 skin, 2 hair, 3 outfit.
        static const int kGroup[6] = {1, 2, 3, 1, 2, 1};
        int count[4] = {};
        double sum[4] = {};
        const uint8_t* v = file.data() + 0x30;
        for (int i = 0; i < a->vertexCount; ++i, v += 0x20) {
            unsigned m = (unsigned)v[0x1f] - 1;
            if (m >= 6 || !((0x37u >> m) & 1)) continue;
            const uint16_t* uv = (const uint16_t*)(v + 0x10);
            int x = std::min(std::max((int)(uv[0] / 65535.0f * 127.5f), 0), 127);
            int y = std::min(std::max((int)(uv[1] / 65535.0f * 127.5f), 0), 127);
            const uint8_t* c = &px[(x + y * 128) * 4];
            int g = kGroup[m];
            sum[g] += (c[1] * 0.587 + 0.299 * c[0] + 0.114 * c[2]) / 255.0;
            ++count[g];
        }
        if (count[1] > 10) a->skinLum   = clampf((float)(sum[1] / count[1]), 0.16f, 0.92f);
        if (count[2] > 10) a->hairLum   = clampf((float)(sum[2] / count[2]), 0.08f, 0.92f);
        if (count[3] > 10) a->outfitLum = clampf((float)(sum[3] / count[3]), 0.10f, 0.92f);
        __android_log_print(4, "Metulas", "MetaAvatar %d baseLum: skin=%.3f hair=%.3f outfit=%.3f", id,
                            a->skinLum, a->hairLum, a->outfitLum);
    }
    if (a->ubo == 0) {
        glGenBuffers(1, &a->ubo);
        glBindBuffer(GL_UNIFORM_BUFFER, a->ubo);
        glBufferData(GL_UNIFORM_BUFFER, 0x2400, nullptr, GL_DYNAMIC_DRAW);
        glBindBuffer(GL_UNIFORM_BUFFER, 0);
    }
    a->id = id;
    __android_log_print(4, "Metulas", "MetaAvatar: loaded LOD0 %s (v=%d, v1=%d, v0=%d, j=%d)", name,
                        a->vertexCount, a->indexCount1 / 3, a->indexCount0 / 3, a->jointCount);
    return true;
}
