// One eye (or the whole screen) of the phone / VR box renderer. Lambda of FUN_00156c3c; the caller sets the
// framebuffer and the viewport.
// @0018a3a0
// The matrix products of the original are written out in vector code; they are folded into helpers here.

#include <GLES3/gl3.h>
#include <GLES2/gl2ext.h>
#include <cmath>
#include <cstdint>

struct Vec3 { float x, y, z; };
struct Quat { float x, y, z, w; };
struct Mat4 { float m[16]; };     // column-major

Mat4 mul(const Mat4& a, const Mat4& b);
Mat4 translate(float x, float y, float z);
Mat4 rotationY(float angle);               // from the quaternion (0, sin(angle/2), 0, cos(angle/2))
Mat4 viewFromPose(Quat q, Vec3 pos);       // inverse of T(pos) * R(q)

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
    const uint8_t *flag13;                 // 13 draw the controllers. UNSURE: exact meaning
    const uint8_t *flag14, *flag15;        // 14, 15: controllers are drawn if 14 && !15. UNSURE: exact meaning
    const char *pointers;                  // 16 data for the rays and cursors (FUN_0017eff0)
};

extern float   g_001c0d08;      // settings[42]: bit field stored as a float
extern double  g_001c0c58;      // time in seconds
extern float   g_001c0c88;      // settings[10] > 0.5: FUN_00180308
extern float   g_001c0d00;      // settings[40], integer > 0: FUN_00180448 (argument in w0)
extern float   g_001c0ce8;      // settings[34]: dark overlay 0..1
extern float   g_001c0d2c;      // settings[51]: >= 0.5 hides the hands
extern int32_t g_001c0d8c;      // external texture of the phone camera, 0 = none
extern float   g_001ce208, g_001ce20c, g_001ce210;   // origin of the environment in the room (recentre)
extern int32_t g_001bbb94;      // number of the loaded environment, -1 = none
extern uint8_t g_001cdf41;      // 1: extra environment layer FUN_001784e4
extern uint8_t g_001cf68c;      // prop mesh is loaded (g_001cf508 + 0x184)
extern float   g_001ce29c, g_001ce2a0, g_001ce2a4;   // prop: x, z, yaw
extern GLuint  g_001cea2c;      // VAO of the avatar, 0 = not loaded
extern float   g_001ce288;      // fade value, used with factor 0.72
extern float   g_001ce2b0;      // second fade value
extern GLuint  g_001ce03c;      // camera background program
extern GLint   g_001ce040, g_001ce044, g_001ce048, g_001ce04c;  // uTexMat, uUvBox, uTex, uLinearize
extern GLint   g_001bbb98, g_001bbb9c;                          // uRoom, uRoomTint
extern GLuint  g_001ce08c;      // full quad VAO, 6 vertices
extern uint8_t g_001ce7d8[];    // mutex of the room light state
extern float   g_001ce804, g_001ce808, g_001ce80c, g_001ce810, g_001ce814, g_001ce818;  // the six floats of FUN_0013f584
extern uint8_t g_001cf380[], g_001cf508[];      // environment mesh, prop mesh

void FUN_0018f1b8(void*);       // std::mutex::lock
void FUN_0018f1e4(void*);       // std::mutex::unlock
void FUN_00166564(int variant);
void FUN_00176df4(Vec3 eye, float alpha, double time, const Mat4* vp, int mode);
bool FUN_00176f80(Vec3 eye, float alpha, const Mat4* vp);
void FUN_001784e4(Vec3 eye, const Mat4* vp);
void FUN_0013c21c(float alpha, Vec3 eye, void* mesh, const Mat4* vp, int overlay, int style);
void FUN_0017918c(Vec3 eye, const Mat4* vp, int mode);
void FUN_00175b64(float a, const Mat4* vp, bool second);
void FUN_0017a184(Vec3 eye, float alpha, const Mat4* vp);
void FUN_0017aea8(Vec3 eye, const Mat4* vp);
void FUN_0017e174(Vec3 eye, float alpha, float light, const Mat4* vp);
void FUN_0017eff0(Vec3 eye, const Mat4* vp, const char* pointers);
void FUN_00180308();
void FUN_00180448(int n);
void FUN_001805dc(float alpha);

void FUN_0018a3a0(Vec3 eye, Quat rot, const EyeCtx* c) {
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
        FUN_0018f1b8(g_001ce7d8);
        float amount = g_001ce804;
        const float r = g_001ce808, g = g_001ce80c, b = g_001ce810, y = g_001ce814, z = g_001ce818;
        FUN_0018f1e4(g_001ce7d8);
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
            if (sky == 7) FUN_00166564((flags >> 12) & 1);
            FUN_00176df4(envEye, *c->environmentAlpha, g_001c0c58, &envVp, (int)sky);
            overlay = 1;
        }

        Mat4 shifted = envVp;
        if (std::sqrt(g_001ce20c * g_001ce20c + g_001ce208 * g_001ce208 + g_001ce210 * g_001ce210) > 0.0001f)
            shifted = mul(envVp, translate(-g_001ce208, -g_001ce20c, -g_001ce210));

        if (g_001bbb94 == 11) {
            // Environment 11 has its own renderer; the mesh is only the fallback.
            if (!FUN_00176f80(envEye, *c->environmentAlpha, &envVp))
                FUN_0013c21c(*c->environmentAlpha, envEye, g_001cf380, &shifted, overlay, 3);
        } else {
            const int style = g_001bbb94 == 8 ? 1 : g_001bbb94 == 7 ? 2 : 0;
            FUN_0013c21c(*c->environmentAlpha, envEye, g_001cf380, &shifted, overlay, style);
        }
        if (g_001cdf41 == 1) FUN_001784e4(envEye, &envVp);

        if (*c->showProp && g_001cf68c != 0) {
            const Mat4 m = mul(mul(envVp, translate(g_001ce29c, 0.0f, g_001ce2a0)), rotationY(g_001ce2a4));
            FUN_0013c21c(*c->environmentAlpha, envEye, g_001cf508, &m, 0, 4);
        } else if (*c->avatar > 0 && g_001cea2c != 0) {
            FUN_0017918c(envEye, &envVp, 0);
        }
        // Everything after this lies in front of the environment.
        glDepthMask(GL_TRUE);
        glClear(GL_DEPTH_BUFFER_BIT);
    }

    const bool controllers = *c->flag13 || (*c->flag14 && !*c->flag15);
    FUN_00175b64(0.0f, &vp, false);                                   // boundary, first part
    if (controllers) FUN_0017a184(eye, 1.0f, &vp);                    // controller models
    FUN_0017aea8(eye, &vp);                                           // panels and windows
    if (controllers && g_001c0d2c < 0.5f)
        FUN_0017e174(eye, 1.0f, *c->passthrough && *c->cameraReady ? 1.0f : 0.0f, &vp);   // hands, lighter over the camera
    FUN_00175b64(0.0f, &vp, true);                                    // boundary, second part
    FUN_0017eff0(eye, &vp, c->pointers);                              // rays and cursors
    if (g_001c0c88 > 0.5f) FUN_00180308();
    if ((int)(long)g_001c0d00 > 0) FUN_00180448((int)(long)g_001c0d00);

    float dark = g_001ce288 * 0.72f;
    if (dark <= g_001c0ce8) dark = g_001c0ce8;
    if (g_001ce2b0 > dark) dark = g_001ce2b0;
    if (dark > 0.003f) FUN_001805dc(dark);
}
