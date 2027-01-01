// GL programs, shared meshes, panel textures, asset reading. Shader sources: part1_shaders.h.
#include "part1_startup.h"
#include "part1_shaders.h"
#include <android/bitmap.h>

// @0015fc98
static GLuint compile(GLenum type, const char* src) {
    GLuint s = glCreateShader(type);
    glShaderSource(s, 1, &src, nullptr); glCompileShader(s);
    GLint ok; glGetShaderiv(s, GL_COMPILE_STATUS, &ok);
    if (!ok) { char b[2048]; glGetShaderInfoLog(s, 0x800, nullptr, b); LOGE("shader error: %s", b); }
    return s;
}
// @0015f970  Always returns the program, also after an error.
GLuint fn_0015f970_linkProgram(const char* vs, const char* fs) {
    GLuint p = glCreateProgram();
    glAttachShader(p, compile(GL_VERTEX_SHADER, vs));
    glAttachShader(p, compile(GL_FRAGMENT_SHADER, fs));
    glLinkProgram(p);
    GLint ok; glGetProgramiv(p, GL_LINK_STATUS, &ok);
    if (!ok) { char b[2048]; glGetProgramInfoLog(p, 0x800, nullptr, b); LOGE("link error: %s", b); }
    return p;
}

// ---------------------------------------------------------------- programs; every location is an int global
extern GLuint g_001cdf88;  // home environment
extern GLint g_001cdf8c, g_001cdfa4, g_001cdfa8, g_001cdfa0, g_001cdfb0, g_001cdf90, g_001cdf94, g_001cdf98, g_001cdf9c;
extern GLuint g_001cdfac, g_001cdfb4;                 // uniform buffer with 96 identity matrices; white 1 x 1 texture
extern GLuint g_001cdfd0;  // textured panel
extern GLint g_001cdfd4, g_001cdfd8, g_001cdfdc, g_001cdfe0, g_001cdfe4, g_001cdfe8;
extern GLuint g_001cdfec;  // shapes: pointer beam, dots, bars (uMode selects)
extern GLint g_001cdff0, g_001cdff4, g_001cdff8, g_001cdffc, g_001ce000, g_001ce004;
extern GLuint g_001ce008;  // controller model
extern GLint g_001ce00c, g_001ce010, g_001ce014, g_001ce018, g_001ce01c, g_001ce020, g_001ce024, g_001ce028;
extern GLuint g_001ce02c;  // copy of a picture into another target (mirror view, recorder, share view)
extern GLint g_001ce030, g_001ce034, g_001ce038;
extern GLuint g_001ce03c;  // camera or video picture, external texture
extern GLint g_001ce040, g_001ce044, g_001ce048, g_001ce04c, g_001bbb98, g_001bbb9c;
extern GLuint g_001ce3a8, g_001ce3ac;                 // layer drawn into a panel texture: external / 2D source
extern GLuint g_001ce3b0, g_001ce3b4;                 // layer drawn in the room: external / 2D source
extern GLuint g_001ce050;  // VR box lens picture
extern GLint g_001ce054, g_001ce058, g_001ce05c, g_001ce060, g_001ce064;
extern GLuint g_001ce068;  // sky and media backgrounds
extern GLint g_001ce06c, g_001ce070, g_001ce074, g_001ce078, g_001ce07c, g_001ce080, g_001ce084, g_001ce088;
extern GLuint g_001bc150, g_001bc168, g_001bc1c8;     // external textures: onGpuLayer, onSteamLayers (LEFT OUT), WebXR
extern GLuint g_001c0d8c;                             // external texture of the phone camera
extern GLuint g_001bc1d0, g_001bc1cc;                 // 1 x 1 texture and its framebuffer
extern GLuint g_001ce08c, g_001ce090;                 // flat quad
extern GLuint g_001ce094, g_001ce098;                 // curved strip, rebuilt by 0015fb0c
extern GLuint g_001ce09c, g_001ce0a0;                 // stream mesh, 64 vertices of 36 bytes
extern GLuint g_001ce0a4, g_001ce0a8;                 // cube for the sky
extern GLuint g_001ce0ac, g_001ce0b0;                 // stream mesh, 1024 vertices of 36 bytes
extern float g_001bbba0;                              // curve radius of the strip that is in the buffer
extern float g_001ce0b4;                              // angle for the special case below

static void attrib(GLuint i, int n, int stride, size_t off) {
    glEnableVertexAttribArray(i); glVertexAttribPointer(i, n, GL_FLOAT, GL_FALSE, stride, (void*)off);
}
static void meshBuffer(GLuint& vao, GLuint& vbo, size_t size, const void* data, GLenum usage) {
    glGenVertexArrays(1, &vao); glBindVertexArray(vao);
    glGenBuffers(1, &vbo); glBindBuffer(GL_ARRAY_BUFFER, vbo); glBufferData(GL_ARRAY_BUFFER, size, data, usage);
}
static void clampLinear(GLenum target) {
    glTexParameteri(target, GL_TEXTURE_MIN_FILTER, GL_LINEAR); glTexParameteri(target, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    glTexParameteri(target, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE); glTexParameteri(target, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
}
static void externalTexture(GLuint& t) { glGenTextures(1, &t); glBindTexture(GL_TEXTURE_EXTERNAL_OES, t); clampLinear(GL_TEXTURE_EXTERNAL_OES); }

// @0015fb0c  Curved strip: 36 segments, 216 vertices {x, y, z, u, v}, 1 unit high, bent towards the viewer.
// x = k sin(a), z = k (1 - cos(a)), a = (u - 0.5) / R. R = g_001bbba0 is the radius in panel widths and k = R.
// Only for R == 1.28: k = 1.28 / (2.56 * sin(g_001ce0b4)), which keeps the strip 1 wide across the chord.
void fn_0015fb0c_buildCurvedStrip(float* out) {
    const float R = g_001bbba0;
    float k = R;
    if (R == 1.28f) k = 1.28f / (sinf(g_001ce0b4) * 2.56f);
    for (int i = 0; i < 36; i++) {
        float u0 = i / 36.0f, u1 = (i + 1) / 36.0f;
        float a0 = (u0 - 0.5f) / R, a1 = (u1 - 0.5f) / R;
        float x0 = k * sinf(a0), z0 = k * (1.0f - cosf(a0)), x1 = k * sinf(a1), z1 = k * (1.0f - cosf(a1));
        const float q[30] = {x0, -0.5f, z0, u0, 1,  x1, -0.5f, z1, u1, 1,  x1, 0.5f, z1, u1, 0,
                             x0, -0.5f, z0, u0, 1,  x1, 0.5f, z1, u1, 0,   x0, 0.5f, z0, u0, 0};
        memcpy(out, q, sizeof q); out += 30;
    }
}

// @0015fa44  Guardian program and buffer.
extern GLuint g_001cf1dc, g_001cf1e0, g_001cf1e4;  extern int g_001cf14c;
static void createGuardianProgram() {
    if (g_001cf1dc) return;
    g_001cf1dc = fn_0015f970_linkProgram(SH_11937b, SH_1161f1);
    glGenVertexArrays(1, &g_001cf1e0); glGenBuffers(1, &g_001cf1e4);
    glBindVertexArray(g_001cf1e0); glBindBuffer(GL_ARRAY_BUFFER, g_001cf1e4);
    attrib(0, 3, 24, 0); attrib(1, 3, 24, 12);
    glBindVertexArray(0);
    g_001cf14c = 0;
}

// @00145a88
void fn_00145a88_createPrograms() {
    auto loc = [](GLuint p, const char* n) { return glGetUniformLocation(p, n); };
    GLuint p = g_001cdf88 = fn_0015f970_linkProgram(SH_11e1f1, SH_1103d9);
    g_001cdf8c = loc(p, "uVP"); g_001cdfa4 = loc(p, "uModel"); g_001cdfa8 = loc(p, "uSkinned"); loc(p, "uJ");
    g_001cdfa0 = loc(p, "uTex"); g_001cdfb0 = loc(p, "uColor"); g_001cdf90 = loc(p, "uFade"); g_001cdf94 = loc(p, "uEnvEye");
    g_001cdf98 = loc(p, "uEnvStyle"); g_001cdf9c = loc(p, "uEnvSrgb");
    GLuint b = glGetUniformBlockIndex(p, "Joints");
    if (b != GL_INVALID_INDEX) glUniformBlockBinding(p, b, 0);
    std::vector<Mat4> id(96, Mat4{{1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1}});                 // 0x1800 bytes
    glGenBuffers(1, &g_001cdfac); glBindBuffer(GL_UNIFORM_BUFFER, g_001cdfac);
    glBufferData(GL_UNIFORM_BUFFER, 0x1800, id.data(), GL_STATIC_DRAW); glBindBuffer(GL_UNIFORM_BUFFER, 0);
    const uint32_t white = 0xffffffff;
    glGenTextures(1, &g_001cdfb4); glBindTexture(GL_TEXTURE_2D, g_001cdfb4);
    glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, 1, 1, 0, GL_RGBA, GL_UNSIGNED_BYTE, &white);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST); glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
    glBindTexture(GL_TEXTURE_2D, 0);

    p = g_001cdfd0 = fn_0015f970_linkProgram(SH_114a81, SH_11d453);
    g_001cdfd4 = loc(p, "uVP"); g_001cdfd8 = loc(p, "uModel"); g_001cdfdc = loc(p, "uTex"); g_001cdfe0 = loc(p, "uAlpha");
    g_001cdfe4 = loc(p, "uUV"); g_001cdfe8 = loc(p, "uProxWhite");
    p = g_001cdfec = fn_0015f970_linkProgram(SH_119e94, SH_11e41d);
    g_001cdff0 = loc(p, "uVP"); g_001cdff4 = loc(p, "uModel"); g_001cdff8 = loc(p, "uMode"); g_001cdffc = loc(p, "uAlpha");
    g_001ce000 = loc(p, "uRect"); g_001ce004 = loc(p, "uHot");
    p = g_001ce008 = fn_0015f970_linkProgram(SH_10f53c, SH_111bf4);
    g_001ce00c = loc(p, "uVP"); g_001ce010 = loc(p, "uModel"); g_001ce014 = loc(p, "uTex"); g_001ce018 = loc(p, "uEye");
    g_001ce01c = loc(p, "uTint"); g_001ce020 = loc(p, "uMat"); g_001ce024 = loc(p, "uAlpha"); g_001ce028 = loc(p, "uPart");
    p = g_001ce02c = fn_0015f970_linkProgram(SH_118b34, SH_10e9a0);
    g_001ce030 = loc(p, "uScale"); g_001ce034 = loc(p, "uTex"); g_001ce038 = loc(p, "uSrgb");
    g_001ce03c = fn_0015f970_linkProgram(SH_10f6d8, SH_118f65);
    createGuardianProgram();

    // layers: one fragment shader body with two headers (LAYER_SAMPLER, LAYER_READ)
    std::string ext = std::string(SH_1102fa) + SH_117cd8, flat = std::string(SH_11617c) + SH_117cd8;
    g_001ce3a8 = fn_0015f970_linkProgram(SH_114a81, ext.c_str());
    g_001ce3ac = fn_0015f970_linkProgram(SH_114a81, flat.c_str());
    g_001ce3b0 = fn_0015f970_linkProgram(SH_1199af, SH_117468);
    g_001ce3b4 = fn_0015f970_linkProgram(SH_1199af, SH_114b68);

    p = g_001ce03c;
    g_001ce040 = loc(p, "uTexMat"); g_001ce044 = loc(p, "uUvBox"); g_001ce048 = loc(p, "uTex"); g_001ce04c = loc(p, "uLinearize");
    g_001bbb98 = loc(p, "uRoom"); g_001bbb9c = loc(p, "uRoomTint");
    p = g_001ce050 = fn_0015f970_linkProgram(SH_11d57a, SH_117f8a);
    g_001ce054 = loc(p, "uTex"); g_001ce058 = loc(p, "uAspect"); g_001ce05c = loc(p, "uLensShift"); g_001ce060 = loc(p, "uDistort");
    g_001ce064 = loc(p, "uLensOpt");
    p = g_001ce068 = fn_0015f970_linkProgram(SH_10ea7d, SH_112194);
    g_001ce06c = loc(p, "uVP"); g_001ce070 = loc(p, "uEye"); g_001ce074 = loc(p, "uMode"); g_001ce078 = loc(p, "uTime");
    g_001ce07c = loc(p, "uFade"); g_001ce080 = loc(p, "uSrgb"); g_001ce084 = loc(p, "uHasTex"); g_001ce088 = loc(p, "uTex");

    externalTexture(g_001bc150); externalTexture(g_001bc168); externalTexture(g_001bc1c8);
    glBindTexture(GL_TEXTURE_EXTERNAL_OES, 0);
    if (!g_001c0d58) {
        externalTexture(g_001c0d8c); glBindTexture(GL_TEXTURE_EXTERNAL_OES, 0);
        if (g_001bc128) { fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc128, g_001c0d8c); fn_0014456c_clearException(); }   // initPhonePtTex
    }
    glGenTextures(1, &g_001bc1d0); glBindTexture(GL_TEXTURE_2D, g_001bc1d0);
    glTexStorage2D(GL_TEXTURE_2D, 1, GL_RGBA8, 1, 1); glBindTexture(GL_TEXTURE_2D, 0);
    glGenFramebuffers(1, &g_001bc1cc); glBindFramebuffer(GL_FRAMEBUFFER, g_001bc1cc);
    glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, g_001bc1d0, 0); glBindFramebuffer(GL_FRAMEBUFFER, 0);
    if (g_001bc0e8) { fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc0e8, g_001bc1c8); fn_0014456c_clearException(); }       // initWebXrTex

    static const float quad[30] = {-0.5f, -0.5f, 0, 0, 1,  0.5f, -0.5f, 0, 1, 1,  0.5f, 0.5f, 0, 1, 0,         // @001222e4
                                   -0.5f, -0.5f, 0, 0, 1,  0.5f, 0.5f, 0, 1, 0,  -0.5f, 0.5f, 0, 0, 0};
    meshBuffer(g_001ce08c, g_001ce090, sizeof quad, quad, GL_STATIC_DRAW); attrib(0, 3, 20, 0); attrib(1, 2, 20, 12);
    float strip[36 * 30]; fn_0015fb0c_buildCurvedStrip(strip);
    meshBuffer(g_001ce094, g_001ce098, sizeof strip, strip, GL_DYNAMIC_DRAW); attrib(0, 3, 20, 0); attrib(1, 2, 20, 12);          // 0x10e0
    meshBuffer(g_001ce09c, g_001ce0a0, 0x900, nullptr, GL_DYNAMIC_DRAW); attrib(0, 3, 36, 0); attrib(1, 2, 36, 12); attrib(2, 4, 36, 20);
    static const float cube[108] = {                                            // @0012235c, 12 triangles, corners at +-1
        -1,-1,-1, 1,-1,-1, 1,1,-1,  -1,-1,-1, 1,1,-1, -1,1,-1,   -1,-1,1, 1,1,1, 1,-1,1,   -1,-1,1, -1,1,1, 1,1,1,
        -1,-1,-1, -1,1,1, -1,-1,1,  -1,-1,-1, -1,1,-1, -1,1,1,   1,-1,-1, 1,-1,1, 1,1,1,   1,-1,-1, 1,1,1, 1,1,-1,
        -1,1,-1, 1,1,-1, 1,1,1,     -1,1,-1, 1,1,1, -1,1,1,      -1,-1,-1, 1,-1,1, 1,-1,-1, -1,-1,-1, -1,-1,1, 1,-1,1};
    meshBuffer(g_001ce0a4, g_001ce0a8, sizeof cube, cube, GL_STATIC_DRAW); attrib(0, 3, 12, 0);
    meshBuffer(g_001ce0ac, g_001ce0b0, 0x9000, nullptr, GL_DYNAMIC_DRAW); attrib(0, 3, 36, 0); attrib(1, 2, 36, 12); attrib(2, 4, 36, 20);
    glBindVertexArray(0);
}

// ---------------------------------------------------------------- avatar editor and mirror
extern GLuint g_001ce0b8;  extern GLint g_001ce0bc, g_001ce0c0, g_001ce0c4, g_001ce0c8, g_001ce0cc, g_001ce0d0, g_001ce0d4;   // mirror glass
extern GLuint g_001ce0d8;  extern GLint g_001ce0dc;                       // full screen background
extern GLuint g_001ce0e0;                                                 // avatars/mirror_bg.ktx
extern GLuint g_001ce0e4;  extern GLint g_001ce0e8, g_001ce0ec, g_001ce0f0, g_001ce0f4, g_001ce0f8;                           // grab bar
extern GLuint g_001ce0fc;                                                 // avatar
extern GLint g_001ce100, g_001ce104, g_001ce108, g_001ce10c, g_001ce110, g_001ce114, g_001ce118, g_001ce11c, g_001ce120, g_001ce124,
    g_001ce128, g_001ce12c, g_001ce130, g_001ce134, g_001ce138, g_001ce13c, g_001ce140, g_001ce144, g_001ce148;
extern GLuint g_001ce14c, g_001ce150, g_001ce154;                         // mirror picture 720 x 1188: texture, depth, framebuffer
// @00146984
void fn_00146984_createAvatarPrograms() {
    auto loc = [](GLuint p, const char* n) { return glGetUniformLocation(p, n); };
    GLuint p = g_001ce0b8 = fn_0015f970_linkProgram(SH_11cde8, SH_1216d3);
    g_001ce0bc = loc(p, "uVP"); g_001ce0c0 = loc(p, "uModel"); g_001ce0c4 = loc(p, "uTex"); g_001ce0c8 = loc(p, "uAlpha");
    g_001ce0cc = loc(p, "uHover"); g_001ce0d0 = loc(p, "uSize"); g_001ce0d4 = loc(p, "uEditorMode");
    p = g_001ce0d8 = fn_0015f970_linkProgram(SH_10f9db, SH_121337);
    g_001ce0dc = loc(p, "uTex");

    std::vector<uint8_t> k = fn_0015fd50_loadAsset("avatars/mirror_bg.ktx");    // KTX 1, one ASTC level
    static const uint8_t ktx[12] = {0xab, 'K', 'T', 'X', ' ', '1', '1', 0xbb, '\r', '\n', 0x1a, '\n'};
    if (k.size() > 0x44 && !memcmp(k.data(), ktx, 12)) {
        auto u32 = [&](size_t o) { uint32_t v; memcpy(&v, &k[o], 4); return v; };
        size_t at = 0x40 + u32(0x3c);                                           // header + key data
        if (at + 4 <= k.size() && g_001c040a && at + 4 + u32(at) <= k.size()) {
            glGenTextures(1, &g_001ce0e0); glBindTexture(GL_TEXTURE_2D, g_001ce0e0); clampLinear(GL_TEXTURE_2D);
            glCompressedTexImage2D(GL_TEXTURE_2D, 0, u32(0x1c), u32(0x24), u32(0x28), 0, u32(at), &k[at + 4]);
            glBindTexture(GL_TEXTURE_2D, 0);
        }
    }

    p = g_001ce0e4 = fn_0015f970_linkProgram(SH_11cde8, SH_12006b);
    g_001ce0e8 = loc(p, "uVP"); g_001ce0ec = loc(p, "uModel"); g_001ce0f0 = loc(p, "uAlpha"); g_001ce0f4 = loc(p, "uHover"); g_001ce0f8 = loc(p, "uSize");
    p = g_001ce0fc = fn_0015f970_linkProgram(SH_114c3f, SH_11a615);
    g_001ce100 = loc(p, "uVP"); g_001ce104 = loc(p, "uPosMin"); g_001ce108 = loc(p, "uPosSpan"); g_001ce10c = loc(p, "uBlink");
    g_001ce110 = loc(p, "uBaseTex"); g_001ce114 = loc(p, "uNormTex"); g_001ce118 = loc(p, "uOrmTex"); g_001ce11c = loc(p, "uEye");
    g_001ce120 = loc(p, "uSkinCol"); g_001ce124 = loc(p, "uHairCol"); g_001ce128 = loc(p, "uOutfitCol"); g_001ce12c = loc(p, "uEyeCol");
    g_001ce130 = loc(p, "uBaseLum"); g_001ce134 = loc(p, "uFaceMorph"); g_001ce138 = loc(p, "uBrowMorph"); g_001ce13c = loc(p, "uFeatMorph");
    g_001ce140 = loc(p, "uEyeMorph"); g_001ce144 = loc(p, "uHeadY"); g_001ce148 = loc(p, "uFaceFx");
    GLuint b = glGetUniformBlockIndex(p, "AvJoints");
    if (b != GL_INVALID_INDEX) glUniformBlockBinding(p, b, 1);

    const int w = 0x2d0, h = 0x4a4;                                             // 720 x 1188
    glGenTextures(1, &g_001ce14c); glBindTexture(GL_TEXTURE_2D, g_001ce14c);
    glTexStorage2D(GL_TEXTURE_2D, 1, g_001c0490 ? GL_SRGB8_ALPHA8 : GL_RGBA8, w, h);
    clampLinear(GL_TEXTURE_2D); glBindTexture(GL_TEXTURE_2D, 0);
    glGenRenderbuffers(1, &g_001ce150); glBindRenderbuffer(GL_RENDERBUFFER, g_001ce150);
    glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT24, w, h); glBindRenderbuffer(GL_RENDERBUFFER, 0);
    glGenFramebuffers(1, &g_001ce154); glBindFramebuffer(GL_FRAMEBUFFER, g_001ce154);
    glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, g_001ce14c, 0);
    glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, g_001ce150);
    if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
        glBindRenderbuffer(GL_RENDERBUFFER, g_001ce150); glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT16, w, h);
        glBindRenderbuffer(GL_RENDERBUFFER, 0);
    }
    glBindFramebuffer(GL_FRAMEBUFFER, 0);
}

// @00146fe8  Static 64 x 64 swapchain with the red recording dot (shape program, uMode 3).
void fn_00146fe8_createRecordDot() {
    XrSwapchainCreateInfo ci{XR_TYPE_SWAPCHAIN_CREATE_INFO};
    ci.createFlags = XR_SWAPCHAIN_CREATE_STATIC_IMAGE_BIT;                      // 2
    ci.usageFlags = XR_SWAPCHAIN_USAGE_COLOR_ATTACHMENT_BIT | XR_SWAPCHAIN_USAGE_SAMPLED_BIT;
    ci.format = g_001c0488; ci.sampleCount = 1; ci.width = ci.height = 64; ci.faceCount = ci.arraySize = ci.mipCount = 1;
    if (xrCreateSwapchain(g_001c0448, &ci, &g_001c0498) < 0) return;
    uint32_t n = 0;
    xrEnumerateSwapchainImages(g_001c0498, 0, &n, nullptr);
    std::vector<XrSwapchainImageOpenGLESKHR> im(n, {XR_TYPE_SWAPCHAIN_IMAGE_OPENGL_ES_KHR});
    xrEnumerateSwapchainImages(g_001c0498, n, &n, (XrSwapchainImageBaseHeader*)im.data());
    XrSwapchainImageAcquireInfo ac{XR_TYPE_SWAPCHAIN_IMAGE_ACQUIRE_INFO}; uint32_t i;
    XrSwapchainImageWaitInfo wi{XR_TYPE_SWAPCHAIN_IMAGE_WAIT_INFO}; wi.timeout = XR_INFINITE_DURATION;
    if (n == 0 || xrAcquireSwapchainImage(g_001c0498, &ac, &i) < 0 || xrWaitSwapchainImage(g_001c0498, &wi) < 0) return;
    GLuint fb; glGenFramebuffers(1, &fb); glBindFramebuffer(GL_FRAMEBUFFER, fb);
    glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, im[i].image, 0);
    glViewport(0, 0, 64, 64); glDisable(GL_DEPTH_TEST); glClearColor(0, 0, 0, 0); glClear(GL_COLOR_BUFFER_BIT);
    const Mat4 id{{1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1}};
    glUseProgram(g_001cdfec);
    glUniformMatrix4fv(g_001cdff0, 1, GL_FALSE, id.m); glUniformMatrix4fv(g_001cdff4, 1, GL_FALSE, id.m);
    glUniform1f(g_001cdffc, 1.0f); glUniform1i(g_001cdff8, 3);
    static const float v[54] = {                                                // @0012250c  pos, uv, colour (1, 0.03, 0.03, 1)
        -1,-1,0, 0,0, 1,.03f,.03f,1,   1,-1,0, 1,0, 1,.03f,.03f,1,   1,1,0, 1,1, 1,.03f,.03f,1,
        -1,-1,0, 0,0, 1,.03f,.03f,1,   1,1,0, 1,1, 1,.03f,.03f,1,   -1,1,0, 0,1, 1,.03f,.03f,1};
    glBindVertexArray(g_001ce09c); glBindBuffer(GL_ARRAY_BUFFER, g_001ce0a0); glBufferSubData(GL_ARRAY_BUFFER, 0, sizeof v, v);
    glDisable(GL_BLEND); glDrawArrays(GL_TRIANGLES, 0, 6);
    glBindVertexArray(0); glBindFramebuffer(GL_FRAMEBUFFER, 0); glDeleteFramebuffers(1, &fb); glEnable(GL_DEPTH_TEST);
    XrSwapchainImageReleaseInfo re{XR_TYPE_SWAPCHAIN_IMAGE_RELEASE_INFO};
    xrReleaseSwapchainImage(g_001c0498, &re);
}

// @00147350  Panel textures. Java panelSpecs() gives 8 x {pixels wide, pixels high, metres wide, metres high}.
void fn_00147350_createPanels() {
    JNIEnv* e = g_001bc018;
    auto a = (jfloatArray)fn_0015eed8_callObject(e, g_001bc020, g_001bc028);
    fn_0014456c_clearException();
    if (!a) return;
    if (e->GetArrayLength(a) < 32) { e->DeleteLocalRef(a); return; }
    float f[32]; e->GetFloatArrayRegion(a, 0, 32, f); e->DeleteLocalRef(a);
    for (int i = 0; i < 8; i++) {
        Panel& p = g_001c0830[i];
        p.pxW = (int)f[i * 4]; p.pxH = (int)f[i * 4 + 1]; p.widthM = f[i * 4 + 2]; p.heightM = f[i * 4 + 3];
        p.mips = 1;
        for (int s = p.pxW > p.pxH ? p.pxW : p.pxH; s > 1; s >>= 1) p.mips++;
        glGenTextures(1, &p.tex); glBindTexture(GL_TEXTURE_2D, p.tex);
        glTexStorage2D(GL_TEXTURE_2D, p.mips, g_001c0490 ? GL_SRGB8_ALPHA8 : GL_RGBA8, p.pxW, p.pxH);
        std::vector<uint8_t> zero((size_t)p.pxW * p.pxH * 4);
        glPixelStorei(GL_UNPACK_ALIGNMENT, 4); glPixelStorei(GL_UNPACK_ROW_LENGTH, 0);
        glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, p.pxW, p.pxH, GL_RGBA, GL_UNSIGNED_BYTE, zero.data());
        glGenerateMipmap(GL_TEXTURE_2D);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR); glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE); glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
        if (g_001c0428) glTexParameterf(GL_TEXTURE_2D, GL_TEXTURE_MAX_ANISOTROPY_EXT, 4.0f);
        jobject px = fn_0015eed8_callObject(e, g_001bc020, g_001bc0a8, i);       // frontPixels(i): int[] kept for the uploads
        fn_0014456c_clearException();
        g_001bc170[i] = px ? e->NewGlobalRef(px) : nullptr;
        if (px) e->DeleteLocalRef(px);
    }
    jintArray r = e->NewIntArray(16);
    g_001bc1b0 = (jintArray)e->NewGlobalRef(r); e->DeleteLocalRef(r);
}

// @0015ef48  Android bitmap -> mipmapped texture. Returns 0 on failure.
GLuint fn_0015ef48_bitmapToTexture(jobject bitmap, bool repeat) {
    AndroidBitmapInfo in; void* px;
    if (!bitmap || AndroidBitmap_getInfo(g_001bc018, bitmap, &in) != 0) return 0;
    if (AndroidBitmap_lockPixels(g_001bc018, bitmap, &px) != 0) return 0;
    GLuint t; glGenTextures(1, &t); glBindTexture(GL_TEXTURE_2D, t);
    int mips = 1;
    for (uint32_t s = in.width > in.height ? in.width : in.height; s > 1; s >>= 1) mips++;
    glTexStorage2D(GL_TEXTURE_2D, mips, g_001c0490 ? GL_SRGB8_ALPHA8 : GL_RGBA8, in.width, in.height);
    glPixelStorei(GL_UNPACK_ALIGNMENT, 4); glPixelStorei(GL_UNPACK_ROW_LENGTH, in.stride >> 2);
    glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, in.width, in.height, GL_RGBA, GL_UNSIGNED_BYTE, px);
    glPixelStorei(GL_UNPACK_ROW_LENGTH, 0);
    AndroidBitmap_unlockPixels(g_001bc018, bitmap);
    glGenerateMipmap(GL_TEXTURE_2D);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR); glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    GLint w = repeat ? GL_REPEAT : GL_CLAMP_TO_EDGE;
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, w); glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, w);
    if (repeat && g_001c0428) glTexParameterf(GL_TEXTURE_2D, GL_TEXTURE_MAX_ANISOTROPY_EXT, 4.0f);
    return t;
}

// Asset pack: see 0015d7f0_asset_pack.cpp. Both return false when the asset is not in the pack or not masked.
bool fn_0015d7f0_readPack(const char* name, std::vector<uint8_t>* out);
bool fn_0015e1e4_unprotect(const char* name, const void* data, size_t size, std::vector<uint8_t>* out);
// @0015f25c  Calls a static Java method that returns an object (JNI table +398, CallStaticObjectMethodV).
// Only caller: the signature check in 00140540.
jobject fn_0015f25c_callStaticObject(JNIEnv* env, jclass cls, jmethodID method, ...) {
    va_list args;
    va_start(args, method);
    jobject r = env->CallStaticObjectMethodV(cls, method, args);
    va_end(args);
    return r;
}

// @0015fd50  Whole asset file, empty when it is missing.
std::vector<uint8_t> fn_0015fd50_loadAsset(const char* name) {
    std::vector<uint8_t> v;
    if (fn_0015d7f0_readPack(name, &v)) return v;
    AAsset* a = AAssetManager_open(g_001ce398, name, AASSET_MODE_BUFFER);
    if (!a) { LOGE("missing asset %s", name); return v; }
    const void* p = AAsset_getBuffer(a); size_t n = AAsset_getLength(a);
    if (!fn_0015e1e4_unprotect(name, p, n, &v)) { v.resize(n); memcpy(v.data(), p, n); }
    AAsset_close(a);
    return v;
}

// @00148cc0  0..11 are built in, the rest comes from Java envPath(id) (empty when null).
extern const char* const g_001b3fc8[12];              // names: see 00137e30_environment.cpp or INDEX.md
std::string fn_00148cc0_envName(unsigned id) {
    if (id < 12) return g_001b3fc8[id];
    auto s = (jstring)fn_0015eed8_callObject(g_001bc018, g_001bc020, g_001bc0d8, (jint)id);
    fn_0014456c_clearException();
    std::string r;
    if (s) {
        if (const char* c = g_001bc018->GetStringUTFChars(s, nullptr)) { r = c; g_001bc018->ReleaseStringUTFChars(s, c); }
        g_001bc018->DeleteLocalRef(s);
    }
    return r;
}
