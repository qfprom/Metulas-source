// "Still": the last frame of a paused VR game, shown around the menu (upload part).
// The Java side hands over the stereo picture with a lens mesh (nativeStill @0013e8b4) and, for the area outside
// it, an older panorama plus recent game frames with their head orientation (nativeAround @0013ebe4,
// nativeAroundFrom @0013eb00). This function uploads them step by step on the render thread.
// Drawing: see the eye loop in 0014a984 (part 1).
#include "part2_common.h"
#include <EGL/egl.h>
#include <EGL/eglext.h>
#include <GLES2/gl2ext.h>
#include <android/hardware_buffer.h>

struct TimedHead { int64_t time; Quat q; };                    // 0x18 bytes
struct AroundFrame { AHardwareBuffer* buffer; Quat q; };       // 0x18 bytes

extern std::mutex g_001cef58;
extern bool g_001cea20;                       // record the head history
extern std::vector<TimedHead> g_001cea08;     // head history, at most 512 entries (1cea08/1cea10/1cea18)

// Still picture, filled by nativeStill
extern uint8_t g_001cf030;                    // upload wanted
extern uint8_t g_001cf031;                    // drop the current still first
extern std::vector<uint8_t> g_001cefe8;       // RGBA pixels (1cefe8/1ceff0/1ceff8)
extern int g_001cf000, g_001cf004;            // picture width, height
extern int g_001cf008;                        // rows already uploaded
extern std::vector<float> g_001cf010;         // 2 eyes x columns x rows x 10 floats
extern int g_001cf028, g_001cf02c;            // mesh columns, rows
extern GLuint g_001cf034, g_001cf038;         // texture in use, texture being filled
extern GLuint g_001cf040[2], g_001cf048[2];   // VAO, VBO per eye
extern GLuint g_001cf050;                     // shared index buffer: left eye first, then right eye
extern int g_001cf068[2];                     // index counts per eye
extern bool g_001cf070;                       // a still is ready
extern Quat g_001cf074;                       // orientation the still is anchored to
extern bool g_001cf084;                       // anchor set
extern float g_001cf088;                      // fade-in 0 .. 1 (0.12 s)
extern float g_001cef88[22];                  // two eyes x 11 floats; floats 4..7 of an eye = its orientation (1cef98)

// Surroundings, hand-over block 1ce930..1ce968 -> working block 1ce988..1ce9c0
extern std::vector<AroundFrame> g_001ce930, g_001ce988;
extern std::vector<uint8_t> g_001ce948, g_001ce9a0;            // RGBA equirectangular panorama
extern int g_001ce960[2], g_001ce9b8[2];                       // its width, height
extern uint8_t g_001ce968, g_001ce9c0;                         // new data / valid
extern Quat g_001ce970; extern bool g_001ce980;                // reference orientation (nativeAroundFrom)
extern GLuint g_001ce9c8[2];                  // cube map per eye, 1024 x 1024
extern GLuint g_001ce9d0, g_001ce9d8;         // FBO, empty VAO
extern GLuint g_001ce9d4;                     // panorama texture
extern GLuint g_001ce9dc, g_001ce9e0;         // programs: panorama -> cube, frame -> cube
extern int  g_001ce9e8;                       // step: -1 nothing, 0 and 1 cube maps, 2 = frames
extern bool g_001ce9ec;                       // surroundings complete
extern float g_001ce9f0;                      // fade-in 0 .. 1 (0.3 s)
extern Quat g_001ce9f4;                       // heading of the surroundings; x, y, z, w (order confirmed by 00179ad0)
extern bool g_001c0490;                       // sRGB swapchain

GLuint fn_0015f970_linkProgram(const char* vs, const char* fs);            // compile and link
void fn_00184e00();                                            // frees all surroundings (GL + buffers)

// 001ce468/478/488/458: lazily resolved with eglGetProcAddress (static locals)
static PFNEGLGETNATIVECLIENTBUFFERANDROIDPROC g_001ce468;
static PFNEGLCREATEIMAGEKHRPROC g_001ce478;
static PFNGLEGLIMAGETARGETTEXTURE2DOESPROC g_001ce488;
static PFNEGLDESTROYIMAGEKHRPROC g_001ce458;

// @0012289c: main direction, s and t of the faces +X -X +Y -Y +Z -Z
static const float kFaces[6][3][3] = {
    {{ 1, 0, 0}, { 0, 0, -1}, {0, -1, 0}},
    {{-1, 0, 0}, { 0, 0,  1}, {0, -1, 0}},
    {{ 0, 1, 0}, { 1, 0,  0}, {0,  0, 1}},
    {{ 0,-1, 0}, { 1, 0,  0}, {0,  0,-1}},
    {{ 0, 0, 1}, { 1, 0,  0}, {0, -1, 0}},
    {{ 0, 0,-1}, {-1, 0,  0}, {0, -1, 0}},
};

static const char* kPanoVS = R"(#version 300 es
uniform vec3 uM, uS, uT; out vec3 vD;
void main() { vec2 p = vec2(float((gl_VertexID << 1) & 2), float(gl_VertexID & 2)) * 2.0 - 1.0; gl_Position = vec4(p, 0.0, 1.0); vD = uM + uS * p.x + uT * p.y; })";
static const char* kPanoFS = R"(#version 300 es
precision highp float;
in vec3 vD; uniform sampler2D uTex; uniform vec2 uTexel; out vec4 o;
void main() {
  vec3 d = normalize(vD); vec2 p = vec2(atan(d.x, -d.z) / 6.2831853, asin(clamp(d.y, -1.0, 1.0)) / 3.1415927 + 0.5);
  vec3 c = vec3(0.0); for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++) c += textureLod(uTex, p + vec2(float(x), float(y)) * uTexel * 0.8, 0.0).rgb * float((2 - abs(x)) * (2 - abs(y))) / 16.0;
  o = vec4(c, 1.0); })";
static const char* kFrameVS = R"(#version 300 es
layout(location=0) in vec3 aDir; layout(location=1) in vec2 aR; layout(location=2) in vec2 aG; layout(location=3) in vec2 aB; layout(location=4) in float aFade;
uniform vec3 uM, uS, uT; uniform vec4 uQ; out vec2 vR; out vec2 vG; out vec2 vB; out float vFade;
void main() { vec3 d = aDir + 2.0 * cross(uQ.xyz, cross(uQ.xyz, aDir) + uQ.w * aDir); gl_Position = vec4(dot(uS, d), dot(uT, d), 0.0, dot(uM, d)); vR = aR; vG = aG; vB = aB; vFade = aFade; })";
static const char* kFrameFS = R"(#version 300 es
precision highp float;
in vec2 vR; in vec2 vG; in vec2 vB; in float vFade; uniform sampler2D uTex; uniform float uLin; out vec4 o;
void main() { vec3 c = vec3(texture(uTex, vR).r, texture(uTex, vG).g, texture(uTex, vB).b); if (uLin > 0.5) c = mix(c / 12.92, pow((c + 0.055) / 1.055, vec3(2.4)), step(0.04045, c)); o = vec4(c, smoothstep(0.0, 1.0, vFade)); })";

static void setFace(GLuint program, GLuint cube, int face) {
    glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_CUBE_MAP_POSITIVE_X + face, cube, 0);
    glUniform3fv(glGetUniformLocation(program, "uM"), 1, kFaces[face][0]);
    glUniform3fv(glGetUniformLocation(program, "uS"), 1, kFaces[face][1]);
    glUniform3fv(glGetUniformLocation(program, "uT"), 1, kFaces[face][2]);
}

static void linearClamp(GLenum target, GLenum wrapS) {
    glTexParameteri(target, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
    glTexParameteri(target, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    glTexParameteri(target, GL_TEXTURE_WRAP_S, wrapS);
    glTexParameteri(target, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
}

// @0016ce70  dt: seconds, head: head orientation, headValid, time: XrTime of the frame
void fn_0016ce70(float dt, const Quat& head, bool headValid, int64_t time) {
    std::lock_guard<std::mutex> lock(g_001cef58);
    if (g_001cea20 && headValid && g_001cea08.size() < 0x200) g_001cea08.push_back({time, head});

    if (g_001cf031) {                                          // drop the old still
        g_001cf031 = 0;
        g_001cf070 = false;
        g_001cf084 = false;
        g_001cf088 = 0.0f;
        fn_00184e00();
        if (g_001cf034) { glDeleteTextures(1, &g_001cf034); g_001cf034 = 0; }
        if (g_001cf038) { glDeleteTextures(1, &g_001cf038); g_001cf038 = 0; }
        g_001cf008 = 0;
        if (!g_001cf030) std::vector<uint8_t>().swap(g_001cefe8);
    }

    if (g_001cf030) {
        if (g_001cf038 == 0) {
            glGenTextures(1, &g_001cf038);
            glBindTexture(GL_TEXTURE_2D, g_001cf038);
            glTexStorage2D(GL_TEXTURE_2D, 1, g_001c0490 ? GL_SRGB8_ALPHA8 : GL_RGBA8, g_001cf000, g_001cf004);
            linearClamp(GL_TEXTURE_2D, GL_CLAMP_TO_EDGE);
            g_001cf008 = 0;
        }
        glBindTexture(GL_TEXTURE_2D, g_001cf038);
        glPixelStorei(GL_UNPACK_ALIGNMENT, 4);
        int rows = std::min(g_001cf004 - g_001cf008, 0x2e0);   // at most 736 rows per frame
        glTexSubImage2D(GL_TEXTURE_2D, 0, 0, g_001cf008, g_001cf000, rows, GL_RGBA, GL_UNSIGNED_BYTE,
                        g_001cefe8.data() + (long)g_001cf008 * (long)g_001cf000 * 4);
        const int cols = g_001cf028, meshRows = g_001cf02c;
        g_001cf008 += rows;
        if (g_001cf004 <= g_001cf008) {                        // picture complete: build the meshes
            if (g_001cf050 == 0) glGenBuffers(1, &g_001cf050);
            std::vector<int> index;
            for (int eye = 0; eye < 2; ++eye) {
                const size_t first = index.size();
                // vertex: direction xyz, uv red, uv green, uv blue, fade (< 0 = not visible)
                const float* v = g_001cf010.data() + (long)meshRows * (long)cols * 10 * eye;
                for (int y = 0; y + 1 < meshRows; ++y)
                    for (int x = 0; x + 1 < cols; ++x) {
                        int a = y * cols + x, b = a + 1, c = a + cols, d = b + cols;
                        if (v[a * 10 + 9] >= 0.0f && v[b * 10 + 9] >= 0.0f &&
                            v[c * 10 + 9] >= 0.0f && v[d * 10 + 9] >= 0.0f)
                            for (int i : {a, b, c, c, b, d}) index.push_back(i);
                    }
                g_001cf068[eye] = (int)(index.size() - first);
                if (g_001cf040[eye] == 0) {
                    glGenVertexArrays(1, &g_001cf040[eye]);
                    glGenBuffers(1, &g_001cf048[eye]);
                }
                glBindVertexArray(g_001cf040[eye]);
                glBindBuffer(GL_ARRAY_BUFFER, g_001cf048[eye]);
                glBufferData(GL_ARRAY_BUFFER, (long)meshRows * (long)cols * 0x28, v, GL_STATIC_DRAW);
                const int size[5] = {3, 2, 2, 2, 1}, offset[5] = {0, 0xc, 0x14, 0x1c, 0x24};
                for (int i = 0; i < 5; ++i) {
                    glEnableVertexAttribArray(i);
                    glVertexAttribPointer(i, size[i], GL_FLOAT, GL_FALSE, 0x28, (void*)(intptr_t)offset[i]);
                }
                glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, g_001cf050);
            }
            glBufferData(GL_ELEMENT_ARRAY_BUFFER, index.size() * 4, index.data(), GL_STATIC_DRAW);
            glBindVertexArray(0);
            if (g_001cf034) glDeleteTextures(1, &g_001cf034);
            g_001cf030 = 0;
            g_001cf084 = false;
            g_001cf034 = g_001cf038;
            g_001cf038 = 0;
            g_001cf070 = true;
            g_001cf088 = 0.0f;
            std::vector<uint8_t>().swap(g_001cefe8);
        }
        glBindTexture(GL_TEXTURE_2D, 0);
    }

    if (g_001cf070 && !g_001cf084 && headValid) {              // anchor to the current head orientation
        g_001cf074 = head;
        g_001cf084 = true;
        g_001ce9f4 = head;
        if (g_001ce980) {
            // Keep only the heading (twist about Y) between the reference and the head.
            const Quat r = g_001ce970;
            Quat d = mul(head, conj(r));
            float n = sqrtf(d.w * d.w + d.y * d.y);
            if (n > 0.1f) {
                Quat yaw{0.0f, d.y / n, 0.0f, d.w / n};
                g_001ce9f4 = yaw;
                g_001cf074 = mul(yaw, r);
            }
        }
    }
    if (!g_001cf070 || !g_001cf084) return;
    g_001cf088 = std::fmin(dt / 0.12f + g_001cf088, 1.0f);

    if (g_001ce968) {                                          // take over new surroundings
        fn_00184e00();
        g_001ce988 = std::move(g_001ce930); g_001ce930.clear();
        g_001ce9a0 = std::move(g_001ce948); g_001ce948.clear();
        g_001ce9b8[0] = g_001ce960[0]; g_001ce9b8[1] = g_001ce960[1];
        g_001ce9c0 = g_001ce968;
        g_001ce968 = 0;
        g_001ce960[0] = g_001ce960[1] = 0;
    }
    if (!g_001ce9c0) return;
    if (g_001ce9ec) { g_001ce9f0 = std::fmin(dt / 0.3f + g_001ce9f0, 1.0f); return; }

    // One step per frame: cube map 0, cube map 1, then one game frame after the other, then clean up.
    GLint oldFbo = 0, oldViewport[4];
    glGetIntegerv(GL_FRAMEBUFFER_BINDING, &oldFbo);
    glGetIntegerv(GL_VIEWPORT, oldViewport);
    if (g_001ce9d0 == 0) { glGenFramebuffers(1, &g_001ce9d0); glGenVertexArrays(1, &g_001ce9d8); }
    glBindFramebuffer(GL_FRAMEBUFFER, g_001ce9d0);
    glViewport(0, 0, 1024, 1024);
    glDisable(GL_DEPTH_TEST);
    glDisable(GL_CULL_FACE);
    glDisable(GL_SCISSOR_TEST);
    glDisable(GL_BLEND);
    glDepthMask(GL_FALSE);
    glColorMask(1, 1, 1, 1);
    glActiveTexture(GL_TEXTURE0);

    if (g_001ce9e8 < 2) {
        if (g_001ce9e8 < 0) {
            g_001ce9e8 = 0;
            glGenTextures(2, g_001ce9c8);
            glGenTextures(1, &g_001ce9d4);
            glBindTexture(GL_TEXTURE_2D, g_001ce9d4);
            glPixelStorei(GL_UNPACK_ALIGNMENT, 4);
            glTexImage2D(GL_TEXTURE_2D, 0, g_001c0490 ? GL_SRGB8_ALPHA8 : GL_RGBA8, g_001ce9b8[0], g_001ce9b8[1], 0,
                         GL_RGBA, GL_UNSIGNED_BYTE, g_001ce9a0.data());
            linearClamp(GL_TEXTURE_2D, GL_REPEAT);
        }
        GLuint cube = g_001ce9c8[g_001ce9e8++];
        glBindTexture(GL_TEXTURE_CUBE_MAP, cube);
        glTexStorage2D(GL_TEXTURE_CUBE_MAP, 1, g_001c0490 ? GL_SRGB8_ALPHA8 : GL_RGBA8, 1024, 1024);
        linearClamp(GL_TEXTURE_CUBE_MAP, GL_CLAMP_TO_EDGE);
        glBindTexture(GL_TEXTURE_CUBE_MAP, 0);
        if (g_001ce9dc == 0) g_001ce9dc = fn_0015f970_linkProgram(kPanoVS, kPanoFS);
        glUseProgram(g_001ce9dc);
        glUniform1i(glGetUniformLocation(g_001ce9dc, "uTex"), 0);
        glUniform2f(glGetUniformLocation(g_001ce9dc, "uTexel"), 1.0f / (float)g_001ce9b8[0], 1.0f / (float)g_001ce9b8[1]);
        glBindTexture(GL_TEXTURE_2D, g_001ce9d4);
        glBindVertexArray(g_001ce9d8);
        for (int face = 0; face < 6; ++face) {
            setFace(g_001ce9dc, cube, face);
            glDrawArrays(GL_TRIANGLES, 0, 3);
        }
    } else if (g_001ce988.empty()) {
        g_001ce9ec = true;
        glDeleteTextures(1, &g_001ce9d4);
        g_001ce9d4 = 0;
        std::vector<uint8_t>().swap(g_001ce9a0);
    } else {
        AroundFrame frame = g_001ce988.front();
        g_001ce988.erase(g_001ce988.begin());
        if (!g_001ce468) g_001ce468 = (PFNEGLGETNATIVECLIENTBUFFERANDROIDPROC)eglGetProcAddress("eglGetNativeClientBufferANDROID");
        if (!g_001ce478) g_001ce478 = (PFNEGLCREATEIMAGEKHRPROC)eglGetProcAddress("eglCreateImageKHR");
        if (!g_001ce488) g_001ce488 = (PFNGLEGLIMAGETARGETTEXTURE2DOESPROC)eglGetProcAddress("glEGLImageTargetTexture2DOES");
        if (g_001ce468 && g_001ce478 && g_001ce488) {
            const EGLint attribs[] = {EGL_IMAGE_PRESERVED_KHR, EGL_TRUE, EGL_NONE};
            EGLImageKHR image = g_001ce478(eglGetCurrentDisplay(), EGL_NO_CONTEXT, EGL_NATIVE_BUFFER_ANDROID,
                                           g_001ce468(frame.buffer), attribs);
            if (image) {
                GLuint tex = 0;
                glGenTextures(1, &tex);
                glBindTexture(GL_TEXTURE_2D, tex);
                g_001ce488(GL_TEXTURE_2D, image);
                linearClamp(GL_TEXTURE_2D, GL_CLAMP_TO_EDGE);
                if (tex) {
                    if (g_001ce9e0 == 0) g_001ce9e0 = fn_0015f970_linkProgram(kFrameVS, kFrameFS);
                    glUseProgram(g_001ce9e0);
                    glUniform1i(glGetUniformLocation(g_001ce9e0, "uTex"), 0);
                    glUniform1f(glGetUniformLocation(g_001ce9e0, "uLin"), g_001c0490 ? 1.0f : 0.0f);
                    glEnable(GL_BLEND);
                    glBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
                    for (int eye = 0; eye < 2; ++eye) {
                        const float* e = &g_001cef88[eye * 11 + 4];
                        Quat q = mul(frame.q, Quat{e[0], e[1], e[2], e[3]});
                        glUniform4f(glGetUniformLocation(g_001ce9e0, "uQ"), q.x, q.y, q.z, q.w);
                        glBindVertexArray(g_001cf040[eye]);
                        for (int face = 0; face < 6; ++face) {
                            setFace(g_001ce9e0, g_001ce9c8[eye], face);
                            glDrawElements(GL_TRIANGLES, g_001cf068[eye], GL_UNSIGNED_INT,
                                           (void*)(eye ? (long)g_001cf068[0] << 2 : 0L));
                        }
                    }
                    glDisable(GL_BLEND);
                    glBindTexture(GL_TEXTURE_2D, 0);
                    glDeleteTextures(1, &tex);
                }
                if (!g_001ce458) g_001ce458 = (PFNEGLDESTROYIMAGEKHRPROC)eglGetProcAddress("eglDestroyImageKHR");
                if (g_001ce458) g_001ce458(eglGetCurrentDisplay(), image);
            }
        }
        AHardwareBuffer_release(frame.buffer);
    }
    glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, 0, 0);
    glBindVertexArray(0);
    glBindTexture(GL_TEXTURE_2D, 0);
    glBindFramebuffer(GL_FRAMEBUFFER, oldFbo);
    glViewport(oldViewport[0], oldViewport[1], oldViewport[2], oldViewport[3]);
    glEnable(GL_DEPTH_TEST);
    glDepthMask(GL_TRUE);
}
