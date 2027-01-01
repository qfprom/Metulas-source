// Preview picture of a home environment (0016668c) and the user's own sky picture (00166564).
#include "../part1/part1_common.h"

extern jmethodID g_001bc068;                    // MainActivity.decodeAsset(String) -> Bitmap
extern jmethodID g_001bc0b0;                    // MainActivity.onEnvThumb(int env, byte[] rgba or null, int w, int h)
extern GLuint g_001ce2b8;                       // texture of the user's sky picture (sky mode 7 of v57, see 00176df4)
extern int    g_001bbb88;                       // version bit it was loaded with

// @00166564  key: bit 12 of the layout flags; it flips when the user picks another picture
void fn_00166564(int key) {
    if (g_001ce2b8 != 0 && g_001bbb88 == key) return;
    g_001bbb88 = key;
    if (g_001ce2b8) { glDeleteTextures(1, &g_001ce2b8); g_001ce2b8 = 0; }
    JNIEnv* e = g_001bc018;
    jstring s = e->NewStringUTF("@skybox");     // Java opens files/skybox_custom.jpg for this name
    jobject b = fn_0015eed8_callObject(e, g_001bc020, g_001bc068, s);
    fn_0014456c_clearException();
    e->DeleteLocalRef(s);
    if (b) { g_001ce2b8 = fn_0015ef48_bitmapToTexture(b, false); e->DeleteLocalRef(b); }
}

// @0016668c  Draws environment "env" (frame()[14]) once into a 480 x 300 picture and gives it to Java.
void fn_0016668c(unsigned env) {
    const int W = 480, H = 300;
    Environment scene{};
    scene.radius = 100.0f;
    const bool ok = fn_00137e30_loadEnvironment(&scene, fn_00148cc0_envName(env).c_str(), 256);
    std::vector<uint8_t> px(W * H * 4);
    if (ok) {
        GLuint rb[2], fb;
        glGenRenderbuffers(2, rb);
        glBindRenderbuffer(GL_RENDERBUFFER, rb[0]);
        glRenderbufferStorage(GL_RENDERBUFFER, g_001c0490 ? GL_SRGB8_ALPHA8 : GL_RGBA8, W, H);
        glBindRenderbuffer(GL_RENDERBUFFER, rb[1]);
        glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT24, W, H);
        glGenFramebuffers(1, &fb);
        glBindFramebuffer(GL_FRAMEBUFFER, fb);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_RENDERBUFFER, rb[0]);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, rb[1]);
        if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
            glBindRenderbuffer(GL_RENDERBUFFER, rb[1]);
            glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT16, W, H);
            glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, rb[1]);
        }
        glViewport(0, 0, W, H);
        glEnable(GL_DEPTH_TEST);
        glDepthFunc(GL_LEQUAL);
        glDepthMask(GL_TRUE);
        glDisable(GL_CULL_FACE);
        glClearColor(0, 0, 0, 1);
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        // Camera at (0, 1.5, 0), looking along -z and 3.4 degrees down. Constant projection times view, written out.
        const float n = 0.05f, f = clampf(scene.radius * 1.2f, 600.0f, 80000.0f);
        const float a = -(f + n) / (f - n), b = -2.0f * f * n / (f - n);
        const float vp[16] = {
            0.83909959f, 0.0f,          0.0f,                0.0f,
            0.0f,        1.3401434f,    a * 0.059964005f,   -0.059964005f,
            0.0f,       -0.080505237f,  a * 0.99820054f,    -0.99820054f,
            0.0f,       -2.1442297f,    b + a * -0.09594241f, 0.095942408f};
        fn_0013c21c_drawEnvironment(1.0f, {0.0f, 1.5f, 0.0f}, &scene, vp, false, 0);
        glPixelStorei(GL_PACK_ALIGNMENT, 4);
        glReadPixels(0, 0, W, H, GL_RGBA, GL_UNSIGNED_BYTE, px.data());
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
        glDeleteFramebuffers(1, &fb);
        glDeleteRenderbuffers(2, rb);
        std::vector<uint8_t> row(W * 4);
        for (int y = 0; y < H / 2; ++y) {       // upside down for Java
            uint8_t *p = &px[y * W * 4], *q = &px[(H - 1 - y) * W * 4];
            memcpy(row.data(), p, W * 4); memcpy(p, q, W * 4); memcpy(q, row.data(), W * 4);
        }
        for (int i = 0; i < W * H; ++i) px[i * 4 + 3] = 255;
    }
    fn_0013c774_unloadEnvironment(&scene);
    JNIEnv* e = g_001bc018;
    jbyteArray out = nullptr;
    if (ok) {
        out = e->NewByteArray(W * H * 4);
        e->SetByteArrayRegion(out, 0, W * H * 4, (const jbyte*)px.data());
    }
    fn_00145a18_callVoid(e, g_001bc020, g_001bc0b0, (jint)env, out, W, H);
    fn_0014456c_clearException();
    if (out) e->DeleteLocalRef(out);
    // @0013cdcc: destructor of "scene"
}
