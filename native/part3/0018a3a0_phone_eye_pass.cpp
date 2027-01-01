// One eye (or the whole screen) of the phone / VR box renderer. Lambda of fn_00156c3c; the caller sets the
// framebuffer and the viewport.
// @0018a3a0
// The matrix products of the original are written out in vector code; they are folded into helpers here.

#include "../part1/part1_common.h"

void fn_0013c044_mulMat(Mat4* out, const Mat4* a, const Mat4* b);
Mat4 fn_0013bf7c_trs(Vec3 t, Quat r, Vec3 s);
void fn_001641d8(Vec3 p, Quat q, float* m);            // view matrix: inverse of T(p) * R(q)

static Mat4 mul(const Mat4& a, const Mat4& b) { Mat4 r; fn_0013c044_mulMat(&r, &a, &b); return r; }
static Mat4 translate(float x, float y, float z) { return {{1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, x, y, z, 1}}; }
static Mat4 rotationY(float angle) { return fn_0013bf7c_trs({0, 0, 0}, aboutY(angle), {1, 1, 1}); }
static Mat4 viewFromPose(Quat q, Vec3 pos) { Mat4 m; fn_001641d8(pos, q, m.m); return m; }

// Asymmetric projection from the four tangents, near plane 0.05 m, depth -1..1.
static Mat4 projection(float l, float r, float u, float d, float farZ) {
    Mat4 p{};
    p.m[0] = 2.0f / (r - l);
    p.m[5] = 2.0f / (u - d);
    p.m[8] = (l + r) / (r - l);
    p.m[9] = (u + d) / (u - d);
    p.m[10] = -(farZ + 0.05f) / (farZ - 0.05f);
    p.m[11] = -1.0f;
    p.m[14] = (farZ * -2.0f * 0.05f) / (farZ - 0.05f);
    return p;
}

struct PointerDraw;

struct EyeCtx {                            // captures, all by reference
    const float *angleLeft, *angleRight, *angleUp, *angleDown;   // 0..3 radians
    const float *farZ;                     // 4
    const float *worldScale;               // 5 differs from 1 when the environment is scaled
    const float *positionScale;            // 6 factor on the eye position for the environment only
    const uint8_t *passthrough;            // 7 phone camera wanted as background
    const uint8_t *cameraReady;            // 8 a camera image has arrived
    const float *cameraTexMatrix;          // 9 mat4 of the SurfaceTexture
    const float *environmentAlpha;         // 10
    const uint8_t *showProp;               // 11 draw the prop mesh g_001cf508
    const int32_t *avatar;                 // 12 > 0: draw the body avatar
    const uint8_t *flag13;                 // 13 the hands aim with the phone camera: draw the controllers
    const uint8_t *flag14, *flag15;        // 14 on-screen controllers are shown, 15 the finger is the pointer: drawn if 14 && !15
    const PointerDraw *pointers;           // 16 data for the rays and cursors (fn_0017eff0)
};

extern double  g_001c0c58;      // time in seconds
extern int32_t g_001c0d8c;      // external texture of the phone camera, 0 = none
extern float   g_001ce208, g_001ce20c, g_001ce210;   // origin of the environment in the room (recentre)
extern int32_t g_001bbb94;      // number of the loaded environment, -1 = none
extern bool    g_001cdf41;      // teleport arc is shown
extern Environment g_001cf508;  // model "entity01"
extern float   g_001ce29c, g_001ce2a0, g_001ce2a4;   // its place x, z and yaw
extern GLuint  g_001cea2c;      // VAO of the avatar, 0 = not loaded
extern float   g_001ce288;      // black blink after a teleport, used with factor 0.72
extern float   g_001ce2b0[2];   // [0] dimming by the SteamVR menu, always 0 here
extern GLuint  g_001ce03c;      // camera background program
extern GLint   g_001ce040, g_001ce044, g_001ce048, g_001ce04c;  // uTexMat, uUvBox, uTex, uLinearize
extern GLint   g_001bbb98, g_001bbb9c;                          // uRoom, uRoomTint
extern GLuint  g_001ce08c;      // full quad VAO, 6 vertices
extern std::mutex g_001ce7d8;   // room light state
extern float   g_001ce804[6];   // the six floats of 0013f584

void fn_00166564(int key);
void fn_00176df4(Vec3 eye, float fade, double time, const float* viewProj, int mode);
bool fn_00176f80(Vec3 eye, float fade, const float* viewProj);
void fn_001784e4(Vec3 eye, const float* viewProj);
void fn_0017918c(Vec3 eye, const float* viewProj, unsigned level0);
void fn_00175b64(float offsetY, const float* viewProj, bool overlay);
void fn_0017a184(Vec3 eye, float alpha, const float* viewProj);
void fn_0017aea8(Vec3 eye, const float* viewProj);
void fn_0017e174(Vec3 eye, float alpha, float light, const float* viewProj);
void fn_0017eff0(Vec3 eye, const float* viewProj, const PointerDraw* p);
void fn_00180308();
void fn_00180448(int filter);
void fn_001805dc(float alpha);

void fn_0018a3a0(Vec3 eye, Quat rot, const EyeCtx* c) {
    const Mat4 proj = projection(tanf(*c->angleLeft), tanf(*c->angleRight), tanf(*c->angleUp), tanf(*c->angleDown), *c->farZ);
    const Mat4 vp = mul(proj, viewFromPose(rot, eye));

    // The environment may use a scaled eye position; panels and hands never do.
    Vec3 envEye = eye;
    Mat4 envVp = vp;
    if (!(std::fabs(*c->worldScale - 1.0f) <= 0.005f)) {
        const float s = *c->positionScale;
        envEye = {eye.x * s, eye.y * s, eye.z * s};
        envVp = mul(proj, viewFromPose(rot, envEye));
    }

    if (*c->passthrough && *c->cameraReady && g_001c0d8c != 0) {
        // Phone camera picture behind everything.
        glDisable(GL_DEPTH_TEST);
        glDepthMask(GL_FALSE);
        glDisable(GL_BLEND);
        glUseProgram(g_001ce03c);
        glUniformMatrix4fv(g_001ce040, 1, GL_FALSE, c->cameraTexMatrix);
        glUniform4f(g_001ce044, 0.0f, 0.0f, 1.0f, 1.0f);
        glUniform1i(g_001ce048, 0);
        glUniform1i(g_001ce04c, 0);
        g_001ce7d8.lock();
        float amount = g_001ce804[0];
        const float r = g_001ce804[1], g = g_001ce804[2], b = g_001ce804[3], y = g_001ce804[4], z = g_001ce804[5];
        g_001ce7d8.unlock();
        // LEFT OUT: room view effect of the Rift menu (flag bit 17); without it the amount is 0.
        if (!(amount > 0.5f && (((uint32_t)(long)g_001c0d08 >> 17) & 1))) amount = 0.0f;
        glUniform4f(g_001bbb98, amount, y, z, 0.0f);
        glUniform4f(g_001bbb9c, r, g, b, 1.0f);
        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_EXTERNAL_OES, g_001c0d8c);
        glBindVertexArray(g_001ce08c);
        glDrawArrays(GL_TRIANGLES, 0, 6);
        glUniform4f(g_001bbb98, 0.0f, 0.0f, 0.0f, 0.0f);
        glBindVertexArray(0);
        glBindTexture(GL_TEXTURE_EXTERNAL_OES, 0);
        glEnable(GL_DEPTH_TEST);
        glDepthMask(GL_TRUE);
    } else if (*c->environmentAlpha > 0.001f) {
        // Bits 4 and 8..10 choose a sky that is drawn first.
        const uint32_t flags = (uint32_t)(long)g_001c0d08;
        int overlay = 0;
        const uint32_t sky = (flags >> 8) & 7;
        if (((flags >> 4) & 1) && sky != 0) {
            if (sky == 7) fn_00166564((flags >> 12) & 1);
            fn_00176df4(envEye, *c->environmentAlpha, g_001c0c58, envVp.m, (int)sky);
            overlay = 1;
        }

        Mat4 shifted = envVp;
        if (std::sqrt(g_001ce20c * g_001ce20c + g_001ce208 * g_001ce208 + g_001ce210 * g_001ce210) > 0.0001f)
            shifted = mul(envVp, translate(-g_001ce208, -g_001ce20c, -g_001ce210));

        if (g_001bbb94 == 11) {
            // Environment 11 has its own renderer; the mesh is only the fallback.
            if (!fn_00176f80(envEye, *c->environmentAlpha, envVp.m))
                fn_0013c21c_drawEnvironment(*c->environmentAlpha, envEye, &g_001cf380, shifted.m, overlay, 3);
        } else {
            const int style = g_001bbb94 == 8 ? 1 : g_001bbb94 == 7 ? 2 : 0;
            fn_0013c21c_drawEnvironment(*c->environmentAlpha, envEye, &g_001cf380, shifted.m, overlay, style);
        }
        if (g_001cdf41 == 1) fn_001784e4(envEye, envVp.m);

        if (*c->showProp && g_001cf508.ready) {
            const Mat4 m = mul(mul(envVp, translate(g_001ce29c, 0.0f, g_001ce2a0)), rotationY(g_001ce2a4));
            fn_0013c21c_drawEnvironment(*c->environmentAlpha, envEye, &g_001cf508, m.m, 0, 4);
        } else if (*c->avatar > 0 && g_001cea2c != 0) {
            fn_0017918c(envEye, envVp.m, 0);
        }
        // Everything after this lies in front of the environment.
        glDepthMask(GL_TRUE);
        glClear(GL_DEPTH_BUFFER_BIT);
    }

    const bool controllers = *c->flag13 || (*c->flag14 && !*c->flag15);
    fn_00175b64(0.0f, vp.m, false);                                   // boundary, first part
    if (controllers) fn_0017a184(eye, 1.0f, vp.m);                    // controller models
    fn_0017aea8(eye, vp.m);                                           // panels and windows
    if (controllers && g_001c0c60[51] < 0.5f)
        fn_0017e174(eye, 1.0f, *c->passthrough && *c->cameraReady ? 1.0f : 0.0f, vp.m);   // hands, lighter over the camera
    fn_00175b64(0.0f, vp.m, true);                                    // boundary, second part
    fn_0017eff0(eye, vp.m, c->pointers);                              // rays and cursors
    if (g_001c0c60[10] > 0.5f) fn_00180308();
    if ((int)(long)g_001c0c60[40] > 0) fn_00180448((int)(long)g_001c0c60[40]);

    float dark = g_001ce288 * 0.72f;
    if (dark <= g_001c0c60[34]) dark = g_001c0c60[34];
    if (g_001ce2b0[0] > dark) dark = g_001ce2b0[0];
    if (dark > 0.003f) fn_001805dc(dark);
}
