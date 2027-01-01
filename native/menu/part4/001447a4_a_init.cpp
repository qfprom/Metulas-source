// fn_001447a4, stage a: everything that is made once, and the controller model that another thread has read.
#include <cstring>
#include "hands_layer.h"
#include "hands_layer_shaders.h"

// 00144a40 .. 00144b60 and on: a context of its own when the game draws with Vulkan.
static bool makeContext() {
    g_0018f7e8 = eglGetDisplay(EGL_DEFAULT_DISPLAY);
    if (g_0018f7e8 == EGL_NO_DISPLAY) return false;
    eglInitialize(g_0018f7e8, nullptr, nullptr);
    const EGLint want[] = {EGL_SURFACE_TYPE, EGL_PBUFFER_BIT, EGL_RENDERABLE_TYPE, EGL_OPENGL_ES3_BIT,
                           EGL_RED_SIZE, 8, EGL_GREEN_SIZE, 8, EGL_BLUE_SIZE, 8, EGL_ALPHA_SIZE, 8,
                           EGL_DEPTH_SIZE, 24, EGL_NONE};
    EGLConfig config = nullptr;
    EGLint n = 0;
    if (!eglChooseConfig(g_0018f7e8, want, &config, 1, &n) || n < 1) return false;
    const EGLint size[] = {EGL_WIDTH, kLayerSize, EGL_HEIGHT, kLayerSize, EGL_NONE};
    g_0018f7f8 = eglCreatePbufferSurface(g_0018f7e8, config, size);
    const EGLint version[] = {EGL_CONTEXT_CLIENT_VERSION, 3, EGL_NONE};
    g_0018f7f0 = eglCreateContext(g_0018f7e8, config, EGL_NO_CONTEXT, version);
    if (!g_0018f7f8 || !g_0018f7f0) return false;
    if (!eglMakeCurrent(g_0018f7e8, g_0018f7f8, g_0018f7f8, g_0018f7f0)) return false;
    g_0019a2f0.resize(kLayerBytes);
    return true;
}

// A failure here is not remembered: the next frame tries again and makes new objects without freeing the old ones.
bool stageInit() {
    g_0018f7e1 = g_0019a3c8 == 2;
    SavedEgl egl;
    egl.store();
    if (g_0018f7e1 && !makeContext()) return false;

    g_0018f80c = fn_0015bcf0_linkProgram(kControllerVs, kControllerFs);
    g_0018f814 = fn_0015bcf0_linkProgram(kHandVs, kHandFs);
    g_0018f810 = fn_0015bcf0_linkProgram(kLineVs, kLineFs);
    auto at = [](GLuint p, const char* name) { return glGetUniformLocation(p, name); };
    const GLuint c = g_0018f80c, h = g_0018f814, l = g_0018f810;
    g_0018f818 = {at(c, "uVP"), at(c, "uModel"), at(c, "uPart"), at(c, "uTex"), at(c, "uEye"), at(c, "uTint"),
                  at(c, "uMat"), at(c, "uAlpha")};
    g_0018f848 = {at(h, "uVP"), at(h, "uJ"), at(h, "uEye"), at(h, "uAlpha"), at(h, "uPass"), at(h, "uInflate"),
                  at(h, "uFade"), at(h, "uPinch"), at(h, "uColorTop"), at(h, "uColorBottom"), at(h, "uOpacity"),
                  at(h, "uOutline")};
    g_0018f838 = {at(l, "uVP"), at(l, "uModel"), at(l, "uAlpha"), at(l, "uMode")};

    glGenVertexArrays(1, &g_0018f878);
    glGenBuffers(1, &g_0018f87c);
    glBindVertexArray(g_0018f878);
    glBindBuffer(GL_ARRAY_BUFFER, g_0018f87c);
    glBufferData(GL_ARRAY_BUFFER, 64 * sizeof(LineVertex), nullptr, GL_DYNAMIC_DRAW);    // 0x900, 6 are used
    glEnableVertexAttribArray(0);
    glVertexAttribPointer(0, 3, GL_FLOAT, GL_FALSE, sizeof(LineVertex), (void*)0x00);
    glEnableVertexAttribArray(1);
    glVertexAttribPointer(1, 2, GL_FLOAT, GL_FALSE, sizeof(LineVertex), (void*)0x0c);
    glEnableVertexAttribArray(2);
    glVertexAttribPointer(2, 4, GL_FLOAT, GL_FALSE, sizeof(LineVertex), (void*)0x14);
    glBindVertexArray(0);

    fn_0012bf54_makeHandTrackers();
    fn_0014dab8_loadRuntime();
    PFN_xrGetInstanceProcAddr get = nullptr;
    if (g_001a4480) {
        get = g_001a4470;
        if (!get) get = (PFN_xrGetInstanceProcAddr)dlsym(g_001a4480, "xrGetInstanceProcAddr");
    }
    PFN_xrGetHandMeshFB getMesh = nullptr;
    if (g_0019a4cc && get && g_0019a4cd && g_0019a3b8 && g_0019a3c0)
        get(g_0019a3b8, "xrGetHandMeshFB", (PFN_xrVoidFunction*)&getMesh);
    for (int i = 0; i < 2; ++i)
        if (!g_0018f9d8[i].loaded) stageHandMesh(getMesh, i);

    glGenFramebuffers(1, &g_0018f800);
    glGenRenderbuffers(1, &g_0018f804);
    glBindRenderbuffer(GL_RENDERBUFFER, g_0018f804);
    glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT24, kLayerSize, kLayerSize);
    if (g_0018f7e1) {
        glGenTextures(1, &g_0018f808);
        glBindTexture(GL_TEXTURE_2D, g_0018f808);
        glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, kLayerSize, kLayerSize, 0, GL_RGBA, GL_UNSIGNED_BYTE, nullptr);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glBindFramebuffer(GL_FRAMEBUFFER, g_0018f800);
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, g_0018f808, 0);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, g_0018f804);
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
        egl.restore();
    }
    g_0018f7e0 = g_0018f80c && g_0018f810 && g_0018f814;
    return g_0018f7e0;
}

// One half of the model file: u32 vertices, u32 indices, vertices of 0x24 bytes, u16 indices.
// Returns the position behind it, or null when the data is too short.
static const uint8_t* uploadModelPart(ModelPart& p, const uint8_t* at, const uint8_t* end) {
    if (at + 8 > end) return nullptr;
    uint32_t counts[2];
    memcpy(counts, at, 8);
    const uint32_t vertexBytes = counts[0] * 0x24, indexBytes = counts[1] * 2;      // 32 bit, can wrap
    const uint8_t *vertices = at + 8, *indices = vertices + vertexBytes;
    if (indices + indexBytes > end) return nullptr;
    if (!p.vao) glGenVertexArrays(1, &p.vao);
    if (!p.vbo) glGenBuffers(1, &p.vbo);
    if (!p.ibo) glGenBuffers(1, &p.ibo);
    p.indexCount = counts[1];
    glBindVertexArray(p.vao);
    glBindBuffer(GL_ARRAY_BUFFER, p.vbo);
    glBufferData(GL_ARRAY_BUFFER, vertexBytes, vertices, GL_STATIC_DRAW);
    glEnableVertexAttribArray(0);
    glVertexAttribPointer(0, 3, GL_FLOAT, GL_FALSE, 0x24, (void*)0x00);     // position
    glEnableVertexAttribArray(1);
    glVertexAttribPointer(1, 3, GL_FLOAT, GL_FALSE, 0x24, (void*)0x0c);     // normal
    glEnableVertexAttribArray(2);
    glVertexAttribPointer(2, 2, GL_FLOAT, GL_FALSE, 0x24, (void*)0x18);     // texture position
    glEnableVertexAttribArray(3);
    glVertexAttribPointer(3, 1, GL_FLOAT, GL_FALSE, 0x24, (void*)0x20);     // part 0 .. 6
    glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, p.ibo);
    glBufferData(GL_ELEMENT_ARRAY_BUFFER, indexBytes, indices, GL_STATIC_DRAW);
    return indices + indexBytes;
}

// 001450d8 .. 001456cc. The size of the pixel buffers is not compared with texW * texH * 4.
void stageUploadModel() {
    std::vector<uint8_t> mesh, pixels[2];
    uint32_t model;
    int w, h;
    {
        std::lock_guard<std::mutex> lock(g_0018f880.lock);
        if (!g_0018f880.ready) return;
        g_0018f880.ready = false;
        mesh = std::move(g_0018f880.mesh);
        pixels[0] = std::move(g_0018f880.pixels[0]);
        pixels[1] = std::move(g_0018f880.pixels[1]);
        model = g_0018f880.model;
        w = g_0018f880.texW;
        h = g_0018f880.texH;
    }
    if (mesh.size() < 16 || memcmp(mesh.data(), "V40E", 4) != 0) return;
    const uint8_t* end = mesh.data() + mesh.size();
    const uint8_t* at = uploadModelPart(g_0018f908[0], mesh.data() + 4, end);
    if (!at) return;
    at = uploadModelPart(g_0018f908[1], at, end);
    if (!at) return;                                    // the left half is already replaced
    glBindVertexArray(0);
    if (at + sizeof(g_0018f928) <= end) memcpy(g_0018f928, at, sizeof(g_0018f928));
    for (int i = 0; i < 2; ++i) {
        if (!g_0018f9d0[i]) glGenTextures(1, &g_0018f9d0[i]);
        glBindTexture(GL_TEXTURE_2D, g_0018f9d0[i]);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
        glPixelStorei(GL_UNPACK_ALIGNMENT, 4);
        glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, w, h, 0, GL_RGBA, GL_UNSIGNED_BYTE, pixels[i].data());
    }
    glBindTexture(GL_TEXTURE_2D, 0);
    g_0018f904 = model;
    g_0018f900 = true;
}
