// Photo, video recording and party live picture, and the bars over the passthrough picture.
#include "panels.h"
#include <EGL/egl.h>
#include <EGL/eglext.h>
#include <ctime>

void fn_00145a18_callVoid(JNIEnv*, jobject, jmethodID, ...);
void fn_0014456c_clearException();
extern jmethodID g_001bc070;                    // MainActivity.onPhoto(byte[] rgba, int w, int h)
extern jmethodID g_001bc078;                    // MainActivity.onShareFrame(byte[] rgba, int w, int h)
extern EGLDisplay g_001c03e8;  extern EGLContext g_001c03f8;  extern EGLSurface g_001c0400;     // normal surface
extern EGLSurface g_001c0d38;                   // input surface of the video encoder, 0 = not recording
extern int    g_001c0d48, g_001c0d4c;           // its size
extern int    g_001c0d50;                       // frames written
extern float  g_001c0ca8;                       // frame()[18]: frames per second, 24 or 36
extern PFNEGLPRESENTATIONTIMEANDROIDPROC g_001c0420;
extern GLuint g_001ce02c;  extern GLint g_001ce030, g_001ce034, g_001ce038;                     // copy program: uScale uTex uSrgb
extern GLuint g_001ce08c;                       // quad
extern int64_t g_001ce4c8;                      // time of the last video frame, ns
extern double g_001ce4d0;                       // time of the last shared frame, ms
extern GLuint g_001ce164, g_001ce168, g_001ce3b8[2];    // framebuffer, texture, two read buffers
extern unsigned g_001ce370;                     // read buffer to fill next
extern bool   g_001cdf04;                       // the other one holds a picture
extern jbyteArray g_001ce4d8;                   // global byte[640 * 360 * 4]

// Draws the texture over the whole target with its sides or its top and bottom cut off ("cover").
static void copyCover(GLuint texture, float target, float source) {
    glUseProgram(g_001ce02c);
    if (source <= target) glUniform2f(g_001ce030, 1.0f, source / target);
    else                  glUniform2f(g_001ce030, target / source, 1.0f);
    glUniform1i(g_001ce034, 0);
    glUniform1i(g_001ce038, g_001c0490);
    glActiveTexture(GL_TEXTURE0);
    glBindTexture(GL_TEXTURE_2D, texture);
    glBindVertexArray(g_001ce08c);
    glDrawArrays(GL_TRIANGLES, 0, 6);
    glBindVertexArray(0);
}

// @00180744  Photo: reads the bound framebuffer. Rows from bottom to top, as OpenGL gives them.
void fn_00180744(int w, int h) {
    std::vector<uint8_t> px((size_t)w * h * 4);
    glPixelStorei(GL_PACK_ALIGNMENT, 4);
    glReadPixels(0, 0, w, h, GL_RGBA, GL_UNSIGNED_BYTE, px.data());
    JNIEnv* e = g_001bc018;
    jbyteArray a = e->NewByteArray((jsize)px.size());
    e->SetByteArrayRegion(a, 0, (jsize)px.size(), (const jbyte*)px.data());
    fn_00145a18_callVoid(e, g_001bc020, g_001bc070, a, w, h);
    fn_0014456c_clearException();
    e->DeleteLocalRef(a);
}

// @001808f0  Video: one frame of the eye texture to the encoder.
void fn_001808f0(GLuint texture, int w, int h, int64_t time) {
    if (!g_001c0d38) return;
    if (g_001ce4c8 != 0) {
        const float fps = g_001c0ca8 > 1.0f ? g_001c0ca8 : 36.0f;
        if (time - g_001ce4c8 < (int64_t)(1e9f / fps) - 3000000) return;
    }
    ++g_001c0d50;
    g_001ce4c8 = time;
    eglMakeCurrent(g_001c03e8, g_001c0d38, g_001c0d38, g_001c03f8);
    glBindFramebuffer(GL_FRAMEBUFFER, 0);
    glViewport(0, 0, g_001c0d48, g_001c0d4c);
    glDisable(GL_DEPTH_TEST);
    glDisable(GL_BLEND);
    copyCover(texture, (float)g_001c0d48 / (float)(g_001c0d4c < 2 ? 1 : g_001c0d4c), (float)w / (float)(h < 2 ? 1 : h));
    if (g_001c0420) g_001c0420(g_001c03e8, g_001c0d38, time);
    eglSwapBuffers(g_001c03e8, g_001c0d38);
    eglMakeCurrent(g_001c03e8, g_001c0400, g_001c0400, g_001c03f8);
    glEnable(GL_DEPTH_TEST);
}

// @00180aec  Party live (frame()[35] > 0.5): 640 x 360, at most one picture per 23 ms, one picture late.
void fn_00180aec(GLuint texture, int w, int h) {
    const int W = 640, H = 360, N = W * H * 4;
    timespec ts;
    clock_gettime(CLOCK_MONOTONIC, &ts);
    if (h < 1 || w < 1 || texture == 0) return;
    const double now = ts.tv_nsec / 1e6 + ts.tv_sec * 1000.0;
    if (now - g_001ce4d0 < 23.0 || !g_001bc078) return;
    g_001ce4d0 = now;
    if (g_001ce164 == 0) {
        glGenTextures(1, &g_001ce168);
        glBindTexture(GL_TEXTURE_2D, g_001ce168);
        glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, W, H, 0, GL_RGBA, GL_UNSIGNED_BYTE, nullptr);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glGenFramebuffers(1, &g_001ce164);
        glBindFramebuffer(GL_FRAMEBUFFER, g_001ce164);
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, g_001ce168, 0);
        if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
            glBindFramebuffer(GL_FRAMEBUFFER, 0);
            glDeleteFramebuffers(1, &g_001ce164); g_001ce164 = 0;
            glDeleteTextures(1, &g_001ce168); g_001ce168 = 0;
            return;
        }
        glGenBuffers(2, g_001ce3b8);
        for (GLuint b : g_001ce3b8) {
            glBindBuffer(GL_PIXEL_PACK_BUFFER, b);
            glBufferData(GL_PIXEL_PACK_BUFFER, N, nullptr, GL_STREAM_READ);
        }
        glBindBuffer(GL_PIXEL_PACK_BUFFER, 0);
        g_001cdf04 = false;
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
    }
    glBindFramebuffer(GL_FRAMEBUFFER, g_001ce164);
    glViewport(0, 0, W, H);
    glDisable(GL_SCISSOR_TEST);
    glDisable(GL_DEPTH_TEST);
    glDisable(GL_BLEND);
    copyCover(texture, 1.7777778f, (float)w / (float)h);
    glBindTexture(GL_TEXTURE_2D, 0);
    glPixelStorei(GL_PACK_ALIGNMENT, 4);
    const unsigned other = g_001ce370 ^ 1;
    glBindBuffer(GL_PIXEL_PACK_BUFFER, g_001ce3b8[g_001ce370]);
    glReadPixels(0, 0, W, H, GL_RGBA, GL_UNSIGNED_BYTE, nullptr);
    if (g_001cdf04) {                           // read the picture of the call before
        JNIEnv* e = g_001bc018;
        glBindBuffer(GL_PIXEL_PACK_BUFFER, g_001ce3b8[other]);
        if (const void* p = glMapBufferRange(GL_PIXEL_PACK_BUFFER, 0, N, GL_MAP_READ_BIT)) {
            if (!g_001ce4d8) {
                if (jbyteArray a = e->NewByteArray(N)) {
                    g_001ce4d8 = (jbyteArray)e->NewGlobalRef(a);
                    e->DeleteLocalRef(a);
                }
            }
            if (g_001ce4d8) e->SetByteArrayRegion(g_001ce4d8, 0, N, (const jbyte*)p);
            glUnmapBuffer(GL_PIXEL_PACK_BUFFER);
            if (g_001ce4d8) {
                fn_00145a18_callVoid(e, g_001bc020, g_001bc078, g_001ce4d8, W, H);
                fn_0014456c_clearException();
            }
        }
    }
    g_001cdf04 = true;
    g_001ce370 = other;
    glBindBuffer(GL_PIXEL_PACK_BUFFER, 0);
    glBindFramebuffer(GL_FRAMEBUFFER, 0);
    glEnable(GL_DEPTH_TEST);
}

extern GLuint g_001cdfec;  extern GLint g_001cdff0, g_001cdff4, g_001cdff8, g_001cdffc;         // shape program
extern GLuint g_001ce09c, g_001ce0a0;           // VAO, VBO: 9 floats per vertex (pos, uv, rgba)

// @001801dc  Black fades at the left and right edge of each eye while passthrough is on (they cover the edge of the camera
// picture). 2.6 % of the width on each side, black outside, clear inside.
void fn_001801dc() {
    const float identity[16] = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
    glUseProgram(g_001cdfec);
    glUniformMatrix4fv(g_001cdff0, 1, 0, identity);
    glUniformMatrix4fv(g_001cdff4, 1, 0, identity);
    glUniform1i(g_001cdff8, 0);
    glUniform1f(g_001cdffc, 1.0f);
    glDisable(GL_DEPTH_TEST);
    glDepthMask(GL_FALSE);
    glEnable(GL_BLEND);
    glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
    static const float v[12][9] = {                // @0012306c
        {-1, -1, 0, 0, 0, 0, 0, 0, 1},
        {-0.948f, -1, 0, 0, 0, 0, 0, 0, 0},
        {-0.948f, 1, 0, 0, 0, 0, 0, 0, 0},
        {-1, -1, 0, 0, 0, 0, 0, 0, 1},
        {-0.948f, 1, 0, 0, 0, 0, 0, 0, 0},
        {-1, 1, 0, 0, 0, 0, 0, 0, 1},
        {0.948f, -1, 0, 0, 0, 0, 0, 0, 0},
        {1, -1, 0, 0, 0, 0, 0, 0, 1},
        {1, 1, 0, 0, 0, 0, 0, 0, 1},
        {0.948f, -1, 0, 0, 0, 0, 0, 0, 0},
        {1, 1, 0, 0, 0, 0, 0, 0, 1},
        {0.948f, 1, 0, 0, 0, 0, 0, 0, 0}
    };
    glBindVertexArray(g_001ce09c);
    glBindBuffer(GL_ARRAY_BUFFER, g_001ce0a0);
    glBufferSubData(GL_ARRAY_BUFFER, 0, sizeof v, v);
    glDrawArrays(GL_TRIANGLES, 0, 12);
    glEnable(GL_DEPTH_TEST);
    glDepthMask(GL_TRUE);
    glBindVertexArray(0);
}
