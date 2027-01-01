// Controller models: loading (00161ae4) and drawing of both controllers (0017a184).
#include "hand_state.h"

extern jmethodID g_001bc068;                    // MainActivity.decodeAsset(String) -> Bitmap
jobject fn_0015eed8_callObject(JNIEnv*, jobject, jmethodID, ...);
GLuint  fn_0015ef48_bitmapToTexture(jobject bitmap, bool repeat);
std::vector<uint8_t> fn_0015fd50_loadAsset(const char* name);
void    fn_0014456c_clearException();           // ExceptionCheck, ExceptionDescribe, ExceptionClear (inline copies here)

// @00161f88  Texture from a picture in the assets, clamped. 0 on any error.
GLuint fn_00161f88(const char* name) {
    jstring s = g_001bc018->NewStringUTF(name);
    jobject bitmap = fn_0015eed8_callObject(g_001bc018, g_001bc020, g_001bc068, s);
    fn_0014456c_clearException();
    const GLuint t = fn_0015ef48_bitmapToTexture(bitmap, false);
    if (bitmap) g_001bc018->DeleteLocalRef(bitmap);
    g_001bc018->DeleteLocalRef(s);
    return t;
}

struct ControllerFiles { const char *model, *left, *right; };
static const ControllerFiles kControllers[8] = {                                          // @001b4028
    {"controllers/controllers.bin",       "controllers/controller_l.png",       "controllers/controller_r.png"},       // 0 Quest 2
    {"controllers/controllers_q1.bin",    "controllers/controller_q1.png",      nullptr},                              // 1 Quest 1
    {"controllers/controllers_q3.bin",    "controllers/controller_q3_l.png",    "controllers/controller_q3_r.png"},    // 2 Quest 3
    {"controllers/controllers_qpro.bin",  "controllers/controller_qpro_l.png",  "controllers/controller_qpro_r.png"},  // 3 Quest Pro
    {"controllers/controllers_cv1.bin",   "controllers/controller_cv1_l.png",   "controllers/controller_cv1_r.png"},   // 4 Rift CV1
    {"controllers/controllers_go.bin",    "controllers/controller_go.png",      nullptr},                              // 5 Go
    {"controllers/controllers_steam.bin", "controllers/controller_steam_l.png", "controllers/controller_steam_r.png"}, // 6 Steam
    {"controllers/controllers_frame.bin", "controllers/controller_frame_l.png", "controllers/controller_frame_r.png"}, // 7 Steam Frame
};
// Device names of the types: from the file names; "0 = Quest 2" is UNSURE.

struct ControllerMesh { GLuint vao, vbo, ebo; int indexCount; };
extern ControllerMesh g_001cec28[8][2];         // [type][side]
extern bool   g_001ce3c0[8], g_001ce3c8[8];     // tried to load, usable
extern GLuint g_001ce758[8][2];                 // textures
struct ControllerPivots { Vec3 unused[4], stick, trigger, grip; };                        // 0x54 bytes
extern ControllerPivots g_001cfa90[8][2];       // turning points of the moving parts. UNSURE: meaning of the first four

// @00161ae4
// File: "V40E", vertex count, index count, vertices (pos 3f, nrm 3f, uv 2f, part 1f = 0x24 bytes), u16 indices for the
// left controller; the same without magic for the right one; then 2 x 7 Vec3 pivots.
void fn_00161ae4(unsigned type) {
    if (type >= 8 || g_001ce3c0[type]) return;
    g_001ce3c0[type] = true;
    const ControllerFiles& f = kControllers[type];
    const std::vector<uint8_t> data = fn_0015fd50_loadAsset(f.model);
    bool ok = false;
    if (data.size() < 12 || *(const uint32_t*)data.data() != 0x45303456) {
        __android_log_print(ANDROID_LOG_ERROR, "Metulas", "no controller model %s", f.model);
    } else {
        const uint8_t* p = data.data() + 4;
        for (int side = 0; side < 2; ++side) {
            const uint32_t vc = ((const uint32_t*)p)[0], ic = ((const uint32_t*)p)[1];
            ControllerMesh& m = g_001cec28[type][side];
            m.indexCount = (int)ic;
            glGenVertexArrays(1, &m.vao);
            glBindVertexArray(m.vao);
            glGenBuffers(1, &m.vbo);
            glBindBuffer(GL_ARRAY_BUFFER, m.vbo);
            glBufferData(GL_ARRAY_BUFFER, vc * 0x24, p + 8, GL_STATIC_DRAW);
            const int size[4] = {3, 3, 2, 1}, offset[4] = {0x00, 0x0c, 0x18, 0x20};
            for (int k = 0; k < 4; ++k) {
                glEnableVertexAttribArray(k);
                glVertexAttribPointer(k, size[k], GL_FLOAT, GL_FALSE, 0x24, (void*)(intptr_t)offset[k]);
            }
            glGenBuffers(1, &m.ebo);
            glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, m.ebo);
            glBufferData(GL_ELEMENT_ARRAY_BUFFER, (size_t)ic * 2, p + 8 + vc * 0x24, GL_STATIC_DRAW);
            glBindVertexArray(0);
            p += 8 + vc * 0x24 + (size_t)ic * 2;
        }
        memcpy(g_001cfa90[type], p, 0xa8);
        ok = true;
    }
    g_001ce758[type][0] = fn_00161f88(f.left);
    g_001ce758[type][1] = (type & 3) != 1 ? fn_00161f88(f.right) : g_001ce758[type][0];   // types 1 and 5 share one picture
    g_001ce3c8[type] = ok && g_001ce758[type][0] && g_001ce758[type][1];
}

extern float  g_001c0cbc;                       // frame()[23]: controller model number
extern GLuint g_001ce008;                       // controller program
extern GLint  g_001ce00c, g_001ce010, g_001ce014, g_001ce018, g_001ce01c, g_001ce020, g_001ce024, g_001ce028;
                                                // uVP uModel uTex uEye uTint uMat uAlpha uPart[7]
extern Vec3   g_001ce588[2];                    // offset added to the drawn controller position (direct touch keeps the
                                                // controller out of the panel; UNSURE: written by 0014a984)
void fn_00182cf0(const void* controller, int side, Vec3* pos, Quat* rot);                 // part 3, drawn pose
void fn_00188400(Vec3 pivot, Quat q, Vec3 move, float* out);                              // part 3, turn around a point, then move

// @0017a184
void fn_0017a184(Vec3 eye, float alpha, const float* viewProj) {
    unsigned type = (unsigned)(long)g_001c0cbc < 8 ? (unsigned)(long)g_001c0cbc : 0;
    fn_00161ae4(type);
    if (!g_001ce3c8[type]) type = 0;
    if (alpha <= 0.01f || !g_001ce3c8[type]) return;

    glUseProgram(g_001ce008);
    glUniformMatrix4fv(g_001ce00c, 1, 0, viewProj);
    glUniform3f(g_001ce018, eye.x, eye.y, eye.z);
    struct Look { Vec3 tint; float mat[2]; };
    static const Look kLook[8] = {
        {{1, 0.992f, 0.96f}, {0.16f, 0.12f}}, {{1, 1, 1}, {0.04f, 0.04f}}, {{1, 0.992f, 0.96f}, {0.16f, 0.12f}},
        {{1, 1, 1}, {0.08f, 0.08f}},          {{1, 1, 1}, {0.04f, 0.04f}}, {{0.96f, 0.96f, 0.98f}, {0.14f, 0.10f}},
        {{0.88f, 0.90f, 0.94f}, {0.05f, 0.05f}}, {{1, 1, 1}, {0.10f, 0.05f}}};
    const Look& l = kLook[type];
    glUniform3f(g_001ce01c, l.tint.x, l.tint.y, l.tint.z);
    glUniform2f(g_001ce020, l.mat[0], l.mat[1]);
    glUniform1i(g_001ce014, 0);
    glUniform1f(g_001ce024, alpha);
    glActiveTexture(GL_TEXTURE0);
    if (alpha >= 0.99f) glDisable(GL_BLEND);
    else { glEnable(GL_BLEND); glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA); }

    const float rad = 0.017453292f;
    const float stickDeg = type == 5 ? 6.0f : 20.0f, triggerDeg = type == 7 ? 17.0f : 26.0f;
    for (int s = 0; s < 2; ++s) {
        const HandInput& in = g_001c0628[s];
        if (!in.gripValid || !in.isController) continue;
        Vec3 p;
        Quat q;
        fn_00182cf0(g_001c0610[s], s, &p, &q);
        p = p + g_001ce588[s];
        const Vec3 x = rotate(q, {1, 0, 0}), y = rotate(q, {0, 1, 0}), z = rotate(q, {0, 0, 1});
        const float model[16] = {x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, p.x, p.y, p.z, 1};
        glUniformMatrix4fv(g_001ce010, 1, 0, model);
        glBindTexture(GL_TEXTURE_2D, g_001ce758[type][s]);

        float part[7][16];                      // 0 body, 1..3 buttons, 4 stick, 5 trigger, 6 grip
        for (int k = 0; k < 4; ++k) {
            const float down = k ? in.button[k - 1] * -0.0016f : 0.0f;                    // 1.6 mm travel
            const float m[16] = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, down, 0, 1};
            memcpy(part[k], m, sizeof m);
        }
        const auto half = [&](float deg) { return deg * rad * 0.5f; };
        const float az = half(in.stickX * -stickDeg), ax = half(in.stickY * -stickDeg);
        const Quat stick = mul({0, 0, sinf(az), cosf(az)}, {sinf(ax), 0, 0, cosf(ax)});
        const ControllerPivots& v = g_001cfa90[type][s];
        float click;
        memcpy(&click, g_001c0610[s] + 0x74, 4);                                             // stick pressed in, 0 .. 1
        fn_00188400(v.stick, stick, {0, click * -0.001f, 0}, part[4]);
        const float at = half(-in.trigger * triggerDeg);
        const Vec3 pull = type == 7 ? Vec3{0, 0, 0} : Vec3{0, in.trigger * 0.0014f, in.trigger * 0.0024f};
        fn_00188400(v.trigger, {sinf(at), 0, 0, cosf(at)}, pull, part[5]);
        const float ag = half((s ? 1.0f : -1.0f) * in.squeeze * 10.0f);
        fn_00188400(v.grip, {0, sinf(ag), 0, cosf(ag)}, {(s ? 1.0f : -1.0f) * 0.0024f * in.squeeze, 0, 0}, part[6]);
        glUniformMatrix4fv(g_001ce028, 7, 0, part[0]);
        glBindVertexArray(g_001cec28[type][s].vao);
        glDrawElements(GL_TRIANGLES, g_001cec28[type][s].indexCount, GL_UNSIGNED_SHORT, nullptr);
    }
    glBindVertexArray(0);
}
