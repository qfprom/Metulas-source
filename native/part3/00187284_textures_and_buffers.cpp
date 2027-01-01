// Compressed texture loader of the avatar files and the release of the camera / hardware buffers.
//   FUN_00187284  loadMipChain
//   FUN_00184e00  releaseHardwareBuffers

#include <GLES3/gl3.h>
#include <android/hardware_buffer.h>
#include <cstdint>
#include <cstdlib>

extern uint8_t g_001c040a;    // 1 = the GPU can read the compressed formats (start value 1)

// @00187284  Reads one texture from `*cursor` and moves the cursor behind it.
//   Data: uint32 mipCount, then per level: uint32 width, height, byteSize, then the bytes.
//   format: 0x93d4 GL_COMPRESSED_SRGB8_ALPHA8_ASTC_6x6 (base colour), 0x93b4 GL_COMPRESSED_RGBA_ASTC_6x6 (the other two).
// The same code appears once more behind FUN_001870e4; that is only Ghidra running on past a call that never returns.
GLuint FUN_00187284(const uint8_t** cursor, const uint8_t* end, GLenum format) {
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

// 24-byte entry of the vector g_001ce988 (filled by FUN_0016ce70).
struct HardwareFrame {
    AHardwareBuffer* buffer;
    uint64_t f08, f10;          // UNSURE: size or other data of the buffer
};

extern HardwareFrame *g_001ce988, *g_001ce990, *g_001ce998;   // vector begin / end / capacity
extern uint8_t       *g_001ce9a0, *g_001ce9a8, *g_001ce9b0;   // second vector begin / end / capacity (pixel data for g_001ce9d4)
extern int64_t g_001ce9b8;
extern uint8_t g_001ce9c0;      // UNSURE: store width; the surrounding bytes start at 0
extern GLuint  g_001ce9c8[2];   // two textures
extern GLuint  g_001ce9d4;      // one texture
extern int32_t g_001ce9e8;      // start value -1
extern int32_t g_001ce9ec;
extern int32_t g_001ce9f0;

// @00184e00  (only caller: FUN_0016ce70)
void FUN_00184e00() {
    for (HardwareFrame* f = g_001ce988; f != g_001ce990; ++f) AHardwareBuffer_release(f->buffer);
    if (g_001ce988) { g_001ce990 = g_001ce988; free(g_001ce988); }
    g_001ce988 = g_001ce990 = g_001ce998 = nullptr;
    if (g_001ce9a0) { g_001ce9a8 = g_001ce9a0; free(g_001ce9a0); }
    g_001ce9c0 = 0;
    g_001ce9e8 = -1;
    g_001ce9ec = 0;
    g_001ce9a0 = g_001ce9a8 = g_001ce9b0 = nullptr;
    g_001ce9b8 = 0;
    g_001ce9f0 = 0;
    if (g_001ce9c8[0] != 0) {
        glDeleteTextures(2, g_001ce9c8);
        g_001ce9c8[0] = g_001ce9c8[1] = 0;      // one 8-byte store
    }
    if (g_001ce9d4 != 0) {
        glDeleteTextures(1, &g_001ce9d4);
        g_001ce9d4 = 0;
    }
}
