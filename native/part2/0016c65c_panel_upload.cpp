// Moves the panel pictures that Java has drawn into their textures.
#include "panels.h"
#include <GLES2/gl2ext.h>
#include <ctime>

extern jmethodID g_001bc0a0;                    // MainActivity.takeUploads(int[16]) -> mask of changed panels
extern jintArray g_001bc1b0;                    // global int[16]: first and last changed row per panel
extern jintArray g_001bc170[8];                 // global references to the pixel arrays (frontPixels, ARGB swapped to RGBA)
jint fn_00148c50_callInt(JNIEnv*, jobject, jmethodID, ...);
void fn_0014456c_clearException();

// Glow behind the main window: picture handed over by nativeGlow (part 1)
extern std::mutex g_001ce640;
extern bool g_001cdf00;                         // a new picture is waiting
extern std::vector<uint8_t> g_001ce558;         // RGBA
extern int  g_001cdfc4, g_001cdfc8;             // width, height
extern GLuint g_001ce2e4;  extern int g_001ce2e8, g_001ce2ec;      // its texture and size
extern bool g_001c0428;                         // anisotropic filter available

// @0016c65c
void fn_0016c65c() {
    g_001ce640.lock();
    if (g_001cdf00) {
        g_001cdf00 = false;
        std::vector<uint8_t> px;
        px.swap(g_001ce558);
        const int w = g_001cdfc4, h = g_001cdfc8;
        g_001ce640.unlock();
        if (!px.empty() && w > 0 && h > 0) {
            if (g_001ce2e4 == 0 || w != g_001ce2e8 || h != g_001ce2ec) {
                if (g_001ce2e4) glDeleteTextures(1, &g_001ce2e4);
                glGenTextures(1, &g_001ce2e4);
                glBindTexture(GL_TEXTURE_2D, g_001ce2e4);
                int levels = 1;
                for (unsigned n = w > h ? w : h; n > 1; n >>= 1) ++levels;
                glTexStorage2D(GL_TEXTURE_2D, levels, g_001c0490 ? GL_SRGB8_ALPHA8 : GL_RGBA8, w, h);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
                if (g_001c0428) glTexParameterf(GL_TEXTURE_2D, GL_TEXTURE_MAX_ANISOTROPY_EXT, 4.0f);
                g_001ce2e8 = w; g_001ce2ec = h;
            } else {
                glBindTexture(GL_TEXTURE_2D, g_001ce2e4);
            }
            glPixelStorei(GL_UNPACK_ALIGNMENT, 4);
            glPixelStorei(GL_UNPACK_ROW_LENGTH, 0);
            glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, w, h, GL_RGBA, GL_UNSIGNED_BYTE, px.data());
            glGenerateMipmap(GL_TEXTURE_2D);
            glBindTexture(GL_TEXTURE_2D, 0);
        }
    } else {
        g_001ce640.unlock();
    }

    JNIEnv* e = g_001bc018;
    timespec ts;
    clock_gettime(CLOCK_MONOTONIC, &ts);
    const unsigned mask = (unsigned)fn_00148c50_callInt(e, g_001bc020, g_001bc0a0, g_001bc1b0);
    fn_0014456c_clearException();
    const double now = ts.tv_nsec / 1e6 + ts.tv_sec * 1000.0;
    if (mask != 0) {
        jint rows[16];
        e->GetIntArrayRegion(g_001bc1b0, 0, 16, rows);
        for (int i = 0; i < 8; ++i) {
            if (!(mask >> i & 1) || !g_001bc170[i]) continue;
            Panel& p = g_001c0830[i];
            const int y0 = rows[i * 2] < 0 ? 0 : rows[i * 2];
            const int y1 = rows[i * 2 + 1] < p.texH - 1 ? rows[i * 2 + 1] : p.texH - 1;
            if (y0 > y1) continue;
            e->MonitorEnter(g_001bc170[i]);     // Java paints into the array under the same lock
            void* px = e->GetPrimitiveArrayCritical(g_001bc170[i], nullptr);
            if (!px) { e->MonitorExit(g_001bc170[i]); continue; }
            glBindTexture(GL_TEXTURE_2D, p.texture);
            glPixelStorei(GL_UNPACK_ALIGNMENT, 4);
            glPixelStorei(GL_UNPACK_ROW_LENGTH, 0);
            glTexSubImage2D(GL_TEXTURE_2D, 0, 0, y0, p.texW, y1 - y0 + 1, GL_RGBA, GL_UNSIGNED_BYTE,
                            (const uint8_t*)px + (size_t)y0 * p.texW * 4);
            e->ReleasePrimitiveArrayCritical(g_001bc170[i], px, JNI_ABORT);
            e->MonitorExit(g_001bc170[i]);
            p.uploadedAt = now;
            if (p.texH * p.texW < 0x40000) {    // small panel: mipmaps at once
                if (p.noMips) { glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR); p.noMips = false; }
                glGenerateMipmap(GL_TEXTURE_2D);
                p.mipsPending = false;
            } else {                            // large panel: later, when it has been quiet for a while
                if (!p.noMips) { glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR); p.noMips = true; }
                p.mipsPending = true;
            }
        }
    }
    // One set of late mipmaps per frame, not while a panel fades (0 and 6 do not count).
    for (int i : {2, 4, 5, 3, 1, 7}) if (g_001c0830[i].shown > 0.01f && g_001c0830[i].shown < 0.99f) return;
    for (int i = 0; i < 8; ++i) {
        Panel& p = g_001c0830[i];
        if (!p.mipsPending || now - p.uploadedAt < 180.0) continue;
        glBindTexture(GL_TEXTURE_2D, p.texture);
        glGenerateMipmap(GL_TEXTURE_2D);
        if (p.noMips) { glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR); p.noMips = false; }
        p.mipsPending = false;
        return;
    }
}
