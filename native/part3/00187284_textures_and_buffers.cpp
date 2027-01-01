// Compressed texture loader of the avatar files and the release of the camera / hardware buffers.
//   fn_00187284  loadMipChain
//   fn_00184e00  releaseHardwareBuffers

#include <android/hardware_buffer.h>
#include "../part2/part2_common.h"

extern bool g_001c040a;       // the GPU can read the compressed formats (start value true)

// @00187284  Reads one texture from `*cursor` and moves the cursor behind it.
//   Data: uint32 mipCount, then per level: uint32 width, height, byteSize, then the bytes.
//   format: 0x93d4 GL_COMPRESSED_SRGB8_ALPHA8_ASTC_6x6 (base colour), 0x93b4 GL_COMPRESSED_RGBA_ASTC_6x6 (the other two).
// The same code appears once more behind fn_001870e4; that is only Ghidra running on past a call that never returns.
GLuint fn_00187284(const uint8_t** cursor, const uint8_t* end, GLenum format) {
    if (*cursor + 4 > end) return 0;
    const uint32_t mips = *reinterpret_cast<const uint32_t*>(*cursor);
    *cursor += 4;

    GLuint tex = 0;
    glGenTextures(1, &tex);
    glBindTexture(GL_TEXTURE_2D, tex);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, mips < 2 ? GL_LINEAR : GL_LINEAR_MIPMAP_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);

    for (uint32_t level = 0; level != mips; ++level) {
        if (*cursor + 12 > end) break;
        const uint32_t* h = reinterpret_cast<const uint32_t*>(*cursor);
        const uint32_t w = h[0], hgt = h[1], size = h[2];
        *cursor += 12;
        if (*cursor + size > end) break;
        if (g_001c040a != 0) {
            glCompressedTexImage2D(GL_TEXTURE_2D, (GLint)level, format, w, hgt, 0, size, *cursor);
        } else if (level == 0) {
            // No support: one plain grey texel, bytes b4 af aa ff. The data is still skipped.
            const uint32_t grey = 0xffaaafb4;
            glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, 1, 1, 0, GL_RGBA, GL_UNSIGNED_BYTE, &grey);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        }
        *cursor += size;
    }
    glBindTexture(GL_TEXTURE_2D, 0);
    return tex;
}

struct AroundFrame { AHardwareBuffer* buffer; Quat q; };       // 0x18 bytes, as in part2/0016ce70

extern std::vector<AroundFrame> g_001ce988;    // working block of the surroundings, described in part2/0016ce70
extern std::vector<uint8_t> g_001ce9a0;
extern int     g_001ce9b8[2];
extern uint8_t g_001ce9c0;
extern GLuint  g_001ce9c8[2], g_001ce9d4;
extern int     g_001ce9e8;
extern bool    g_001ce9ec;
extern float   g_001ce9f0;

// @00184e00  Frees the surroundings (only caller: fn_0016ce70)
void fn_00184e00() {
    for (const AroundFrame& f : g_001ce988) AHardwareBuffer_release(f.buffer);
    std::vector<AroundFrame>().swap(g_001ce988);           // frees the memory too
    std::vector<uint8_t>().swap(g_001ce9a0);
    g_001ce9b8[0] = g_001ce9b8[1] = 0;
    g_001ce9c0 = 0;
    g_001ce9e8 = -1;
    g_001ce9ec = false;
    g_001ce9f0 = 0.0f;
    if (g_001ce9c8[0]) { glDeleteTextures(2, g_001ce9c8); g_001ce9c8[0] = g_001ce9c8[1] = 0; }
    if (g_001ce9d4) { glDeleteTextures(1, &g_001ce9d4); g_001ce9d4 = 0; }
}
