// Eye render targets and the "field of view" warp of the setting frame()[48] (mode 2 of frame()[50]).
// Used by 0014a984: the picture is drawn wider into g_001bbdcc[eye], then warped into the swapchain image.
#define XR_USE_PLATFORM_ANDROID
#define XR_USE_GRAPHICS_API_OPENGL_ES
#include "panels.h"
#include "part2_shaders.h"
#include <EGL/egl.h>
#include <openxr/openxr_platform.h>
#include <GLES2/gl2ext.h>
#include <map>

GLuint fn_0015f970_linkProgram(const char* vs, const char* fs);
extern PFNGLFRAMEBUFFERTEXTURE2DMULTISAMPLEEXTPROC  g_001c0410;
extern PFNGLRENDERBUFFERSTORAGEMULTISAMPLEEXTPROC   g_001c0418;
extern int g_001c042c;                          // MSAA samples

// g_001c04a0[2], stride 0x48; only the fields used here
struct EyeTarget {
    XrSwapchain swapchain;                      // +00
    int w, h;                                   // +08  g_001c04a8
    std::vector<XrSwapchainImageOpenGLESKHR> images;   // +10
    std::map<uint32_t, GLuint> framebuffers;    // +28  g_001c04c8: colour texture -> framebuffer
    GLuint depth;                               // +40  g_001c04e0
    bool   noMsaa;                              // +44  g_001c04e4: MSAA failed on this eye
};
extern EyeTarget g_001c04a0[2];

// a: half angle of the view, zoom: field of view factor. Both warps keep the picture inside 0.25 .. 1.28 rad.
static float widened(float a, float zoom) { return clampf(atanf(tanf(a) * zoom), 0.25f, 1.28f); }

// @0017529c  Linear part of the warp, the same for both directions.
float fn_0017529c(float a, float zoom) { return (widened(a, zoom) / a - 1.0f) * 0.5f; }

// @001752f4  Edge part: amplitude and exponent. expMax: 1.65 horizontal, 2.0 vertical.
void fn_001752f4(float a, float zoom, float expMax, float base, float* amp, float* exponent) {
    const float k = (widened(a, zoom) / a - 1.0f) - base;
    *amp = k;
    *exponent = fmaxf(k < -0.0001f ? fminf((base + 0.85f) / -k, expMax) : expMax, 1.05f);                // no folding of the picture
}

// @00176cc8  Projection from four angles, OpenGL depth range -1 .. 1.
void fn_00176cc8(float left, float right, float up, float down, float n, float f, float* m) {
    const float l = tanf(left), r = tanf(right), u = tanf(up), d = tanf(down);
    memset(m, 0, 64);
    m[0]  = 2.0f / (r - l);
    m[5]  = 2.0f / (u - d);
    m[8]  = (l + r) / (r - l);
    m[9]  = (u + d) / (u - d);
    m[10] = -(n + f) / (f - n);
    m[11] = -1.0f;
    m[14] = f * -2.0f * n / (f - n);
}

// @00176dac  Angle for the simple field of view mode.
float fn_00176dac(float a, float zoom) { return fmaxf(fminf(atanf(tanf(a) * zoom), 1.32f), -1.32f); }

extern GLuint g_001bbdac;  extern bool g_001bbdb0;                                         // warp program, it failed
extern GLint  g_001bbdb4, g_001bbdb8, g_001bbdbc, g_001bbdc0, g_001bbdc4, g_001bbdc8;      // uTex uRealTan uGameTan uSubRect uWarpX uWarpY
extern GLuint g_001bbdcc[2], g_001bbdd4[2], g_001bbddc[2];                                 // framebuffer, colour, depth per eye
extern int    g_001bbde4[2], g_001bbdec[2];                                                // size
extern bool   g_001bbdf4[2];                                                               // sRGB

// @001753b4  Makes the warp target of one eye. False: draw without warp.
bool fn_001753b4(unsigned eye, int w, int h) {
    if (g_001bbdb0) return false;
    if (g_001bbdac == 0) {
        const GLuint p = fn_0015f970_linkProgram(kFovWarpVS, kFovWarpFS);
        GLint ok = 0;
        if (p) {
            glGetProgramiv(p, GL_LINK_STATUS, &ok);
            if (!ok) glDeleteProgram(p);
        }
        if (!ok) {
            g_001bbdb0 = true;
            __android_log_print(ANDROID_LOG_ERROR, "Metulas", "HomeFovWarp shader program failed to link!");
            return false;
        }
        g_001bbdac = p;
        g_001bbdb4 = glGetUniformLocation(p, "uTex");
        g_001bbdb8 = glGetUniformLocation(p, "uRealTan");
        g_001bbdbc = glGetUniformLocation(p, "uGameTan");
        g_001bbdc0 = glGetUniformLocation(p, "uSubRect");
        g_001bbdc4 = glGetUniformLocation(p, "uWarpX");
        g_001bbdc8 = glGetUniformLocation(p, "uWarpY");
    }
    GLuint &fb = g_001bbdcc[eye], &color = g_001bbdd4[eye], &depth = g_001bbddc[eye];
    if (fb) {
        if (g_001bbde4[eye] == w && g_001bbdec[eye] == h && g_001bbdf4[eye] == g_001c0490) return true;
        glDeleteFramebuffers(1, &fb); fb = 0;
    }
    if (color) { glDeleteTextures(1, &color); color = 0; }
    if (depth) { glDeleteRenderbuffers(1, &depth); depth = 0; }
    glGenTextures(1, &color);
    glBindTexture(GL_TEXTURE_2D, color);
    glTexImage2D(GL_TEXTURE_2D, 0, g_001c0490 ? GL_SRGB8_ALPHA8 : GL_RGBA8, w, h, 0, GL_RGBA, GL_UNSIGNED_BYTE, nullptr);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
    glBindTexture(GL_TEXTURE_2D, 0);
    glGenRenderbuffers(1, &depth);
    glBindRenderbuffer(GL_RENDERBUFFER, depth);
    const bool msaa = !g_001c04a0[eye].noMsaa && g_001c0410 && g_001c0418 && g_001c042c > 1;
    if (msaa) g_001c0418(GL_RENDERBUFFER, g_001c042c, GL_DEPTH_COMPONENT24, w, h);
    else      glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT24, w, h);
    glBindRenderbuffer(GL_RENDERBUFFER, 0);
    glGenFramebuffers(1, &fb);
    glBindFramebuffer(GL_FRAMEBUFFER, fb);
    if (msaa) g_001c0410(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, color, 0, g_001c042c);
    else      glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, color, 0);
    glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, depth);
    const GLenum status = glCheckFramebufferStatus(GL_FRAMEBUFFER);
    glBindFramebuffer(GL_FRAMEBUFFER, 0);
    if (status == GL_FRAMEBUFFER_COMPLETE) {
        g_001bbde4[eye] = w; g_001bbdec[eye] = h; g_001bbdf4[eye] = g_001c0490;
        return true;
    }
    __android_log_print(ANDROID_LOG_ERROR, "Metulas", "HomeFovWarp FBO %d incomplete: 0x%x", eye, status);
    glDeleteFramebuffers(1, &fb); fb = 0;
    glDeleteTextures(1, &color); color = 0;
    glDeleteRenderbuffers(1, &depth); depth = 0;
    return false;
}

// @00175810  Framebuffer for one swapchain image, made once per image.
GLuint fn_00175810(unsigned eye, GLuint texture) {
    EyeTarget& t = g_001c04a0[eye];
    const auto it = t.framebuffers.find(texture);
    if (it != t.framebuffers.end()) return it->second;
    glBindTexture(GL_TEXTURE_2D, texture);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    GLuint fb;
    glGenFramebuffers(1, &fb);
    glBindFramebuffer(GL_FRAMEBUFFER, fb);
    if (!t.noMsaa && g_001c0410 && g_001c042c > 1)
        g_001c0410(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, texture, 0, g_001c042c);
    else
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, texture, 0);
    glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, t.depth);
    if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
        __android_log_print(ANDROID_LOG_WARN, "Metulas", "Eye %d FBO incomplete; falling back to non-MSAA", eye);
        t.noMsaa = true;
        for (auto& f : t.framebuffers) if (f.second) glDeleteFramebuffers(1, &f.second);
        t.framebuffers.clear();
        if (t.depth) { glDeleteRenderbuffers(1, &t.depth); t.depth = 0; }
        glGenRenderbuffers(1, &t.depth);
        glBindRenderbuffer(GL_RENDERBUFFER, t.depth);
        glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT24, t.w, t.h);
        glBindFramebuffer(GL_FRAMEBUFFER, fb);
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, texture, 0);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, t.depth);
    }
    t.framebuffers[texture] = fb;
    return fb;
}
