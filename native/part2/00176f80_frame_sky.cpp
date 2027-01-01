// The moving sky of environment 11 (Java branch for "Steam Frame", but an environment of its own that any menu can show).
// Java: nativeSetFrameEnv fills g_001ced50[24], nativeSetFrameSky fills the picture (both in part 1).
#include "panels.h"
#include "part2_shaders.h"

extern std::mutex g_001ced28;                   // guards everything below
extern float  g_001ced50[24];
// g_001ced50: [0] 0 off, 1 colours, 2 picture   [1..12] four RGB colours   [13] turn in degrees  [14] speed
// [15] scale  [16] brightness of the colours  [17] > 0.5: second look  [18] hue turns per second  [19] brightness of the
// result  [20] uK.z  [21..23] uDome.  Names follow from the use in the shader, the Java side has no names. UNSURE: [20].
extern float  g_001cedb0[12];                   // colours, animated
extern bool   g_001cede0;                       // they have a value
extern double g_001cede8, g_001cedf0;           // running noise position, running hue
extern float  g_001cedf8;                       // [17], animated
extern GLuint g_001cedfc, g_001cee00;           // program, noise texture
extern GLuint g_001cee04, g_001cee08;           // picture in use, picture being uploaded
extern float  g_001cee0c;                       // noise gain: 85 / mean value
extern std::vector<uint8_t> g_001cee10;         // new picture, RGBA
extern int    g_001cee28, g_001cee2c, g_001cee30;   // width, height, next row
extern bool   g_001cee34;                       // upload in progress
extern GLuint g_001ce0a4;                       // unit cube, 36 vertices
extern GLuint g_001ce328;                       // program the locations belong to
extern GLint  g_001ce32c, g_001ce330, g_001ce334, g_001ce338, g_001ce33c, g_001ce340, g_001ce344, g_001ce348, g_001ce34c,
              g_001ce350, g_001ce354;
GLuint fn_0015f970_linkProgram(const char* vs, const char* fs);

// @00170cdc
void fn_00170cdc(float dt) {
    std::lock_guard<std::mutex> lock(g_001ced28);
    const float* p = g_001ced50;
    if (!(p[0] >= 0.5f)) return;
    const float k = g_001cede0 ? 1.0f - expf(dt * -2.8f) : 1.0f;
    for (int i = 0; i < 12; ++i) g_001cedb0[i] += (p[1 + i] * p[16] - g_001cedb0[i]) * k;
    const float k2 = g_001cede0 ? 1.0f - expf(dt * -1.8f) : 1.0f;
    g_001cedf8 += k2 * ((p[17] > 0.5f ? 1.0f : 0.0f) - g_001cedf8);
    g_001cede0 = true;
    g_001cede8 += (double)p[14] * (double)dt * 0.001;
    g_001cedf0 += (double)(p[18] * dt);

    if (!g_001cee34 || g_001cee10.empty()) return;
    if (g_001cee30 == 0) {                      // start of a new picture
        if (g_001cee08) glDeleteTextures(1, &g_001cee08);
        glGenTextures(1, &g_001cee08);
        glBindTexture(GL_TEXTURE_2D, g_001cee08);
        glTexStorage2D(GL_TEXTURE_2D, 1, g_001c0490 ? GL_SRGB8_ALPHA8 : GL_RGBA8, g_001cee28, g_001cee2c);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
    }
    int rows = g_001cee2c - g_001cee30;         // 96 rows per frame
    if (rows > 95) rows = 96;
    glBindTexture(GL_TEXTURE_2D, g_001cee08);
    glPixelStorei(GL_UNPACK_ALIGNMENT, 4);
    glTexSubImage2D(GL_TEXTURE_2D, 0, 0, g_001cee30, g_001cee28, rows, GL_RGBA, GL_UNSIGNED_BYTE,
                    g_001cee10.data() + (size_t)g_001cee28 * g_001cee30 * 4);
    g_001cee30 += rows;
    if (g_001cee30 >= g_001cee2c) {             // complete: use it
        if (g_001cee04) glDeleteTextures(1, &g_001cee04);
        g_001cee04 = g_001cee08;
        g_001cee08 = 0;
        g_001cee30 = 0;
        g_001cee34 = false;
        std::vector<uint8_t>().swap(g_001cee10);
    }
    glBindTexture(GL_TEXTURE_2D, 0);
}

static void buildNoise() {                      // 64 x 1, seven levels made by averaging pairs
    uint8_t n[64] = {110, 151, 153,  99, 141, 186, 156, 160, 158, 141, 141, 126, 142, 152,  69,  78,
                     114, 147, 186, 183, 174, 194, 180, 152, 154, 169, 163, 157, 161, 148, 127, 143,
                      67,  62,  64,  92, 124,  76, 122,  90, 119, 155, 183, 175, 143,  99, 137, 186,
                     153, 134, 149, 183, 140, 141, 126, 110, 107,  67, 131, 151, 150, 120, 116, 116};   // @00122ac4
    glGenTextures(1, &g_001cee00);
    glBindTexture(GL_TEXTURE_2D, g_001cee00);
    glPixelStorei(GL_UNPACK_ALIGNMENT, 1);
    glTexStorage2D(GL_TEXTURE_2D, 7, GL_R8, 64, 1);
    for (int level = 0, w = 64;; ++level) {
        glTexSubImage2D(GL_TEXTURE_2D, level, 0, 0, w, 1, GL_RED, GL_UNSIGNED_BYTE, n);
        if (w == 1) break;
        w >>= 1;
        for (int i = 0; i < w; ++i) n[i] = (uint8_t)((n[2 * i] + n[2 * i + 1] + 1) >> 1);
    }
    g_001cee0c = 85.0f / (float)(n[0] < 2 ? 1 : n[0]);
    glPixelStorei(GL_UNPACK_ALIGNMENT, 4);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
}

static void turnHue(float* c, float turn) {
    const float hi = fmaxf(fmaxf(c[0], c[1]), c[2]), lo = fminf(fminf(c[0], c[1]), c[2]), d = hi - lo;
    if (!(d >= 0.0001f)) return;
    float h;
    if (hi == c[0])      h = (c[1] - c[2]) / d;
    else if (hi == c[1]) h = (c[2] - c[0]) / d + 2.0f;
    else                 h = (c[0] - c[1]) / d + 4.0f;
    h = fmodf(h / 6.0f + turn + 2.0f, 1.0f) * 6.0f;
    const float x = d * (1.0f - fabsf(fmodf(h, 2.0f) - 1.0f));
    const float t[6][3] = {{d, x, 0}, {x, d, 0}, {0, d, x}, {0, x, d}, {x, 0, d}, {d, 0, x}};
    int s = (int)h;
    s = s < 0 ? 0 : s > 4 ? 5 : s;
    for (int i = 0; i < 3; ++i) c[i] = lo + t[s][i];
}

// @00176f80  fade: brightness of the home. Returns true if it has drawn the sky.
bool fn_00176f80(Vec3 eye, float fade, const float* viewProj) {
    std::lock_guard<std::mutex> lock(g_001ced28);
    const float* p = g_001ced50;
    if (p[0] < 0.5f || !g_001cede0) return false;
    const bool picture = g_001cee04 != 0 && p[0] > 1.5f;
    if (g_001cedfc == 0) {
        g_001cedfc = fn_0015f970_linkProgram(kFrameSkyVS, kFrameSkyFS);
        buildNoise();
    }
    glDisable(GL_DEPTH_TEST);
    glDepthMask(GL_FALSE);
    glDisable(GL_BLEND);
    glDisable(GL_CULL_FACE);
    glUseProgram(g_001cedfc);
    if (g_001ce328 != g_001cedfc) {
        g_001ce328 = g_001cedfc;
        g_001ce32c = glGetUniformLocation(g_001cedfc, "uVP");
        g_001ce330 = glGetUniformLocation(g_001cedfc, "uEye");
        g_001ce334 = glGetUniformLocation(g_001cedfc, "uC");
        g_001ce338 = glGetUniformLocation(g_001cedfc, "uK");
        g_001ce33c = glGetUniformLocation(g_001cedfc, "uT");
        g_001ce340 = glGetUniformLocation(g_001cedfc, "uRot");
        g_001ce344 = glGetUniformLocation(g_001cedfc, "uDome");
        g_001ce348 = glGetUniformLocation(g_001cedfc, "uMode");
        g_001ce34c = glGetUniformLocation(g_001cedfc, "uSrgb");
        g_001ce350 = glGetUniformLocation(g_001cedfc, "uNoise");
        g_001ce354 = glGetUniformLocation(g_001cedfc, "uImg");
    }
    float c[12];
    memcpy(c, g_001cedb0, sizeof c);
    const float turn = (float)fmod(g_001cedf0, 1.0);
    if (p[18] > 0.0001f) for (int i = 0; i < 12; i += 3) turnHue(c + i, turn);
    for (float& v : c) {                        // sRGB to linear, then square root (the shader squares it)
        const float s = fminf(v, 1.0f);
        v = sqrtf(s <= 0.0f ? 0.0f : s <= 0.04045f ? s / 12.92f : powf((s + 0.055f) / 1.055f, 2.4f));
    }
    glUniformMatrix4fv(g_001ce32c, 1, 0, viewProj);
    glUniform3f(g_001ce330, eye.x, eye.y, eye.z);
    glUniform3fv(g_001ce334, 4, c);
    const float w = fmaxf(fminf(fmaxf(p[15], 0.01f) * 0.67f, 100.0f), 0.0025f);
    glUniform4f(g_001ce338, 1.0f / w, 1.0f / w * 0.25f, p[20], (1.0f - g_001cedf8) * 6.0f);
    glUniform4f(g_001ce33c, (float)g_001cede8, g_001cee0c, p[19] * fade, 0.0f);
    const float a = p[13] * 0.01745329f;
    glUniform4f(g_001ce340, cosf(a), -sinf(a), sinf(a), cosf(a));
    glUniform3f(g_001ce344, p[21], p[22], p[23]);
    glUniform1i(g_001ce348, picture ? 2 : 1);
    glUniform1i(g_001ce34c, g_001c0490);
    glUniform1i(g_001ce350, 0);
    glUniform1i(g_001ce354, 1);
    glActiveTexture(GL_TEXTURE1);
    glBindTexture(GL_TEXTURE_2D, picture ? g_001cee04 : g_001cee00);
    glActiveTexture(GL_TEXTURE0);
    glBindTexture(GL_TEXTURE_2D, g_001cee00);
    glBindVertexArray(g_001ce0a4);
    glDrawArrays(GL_TRIANGLES, 0, 36);
    glBindVertexArray(0);
    glEnable(GL_DEPTH_TEST);
    glDepthMask(GL_TRUE);
    return true;
}
