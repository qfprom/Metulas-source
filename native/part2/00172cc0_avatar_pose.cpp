// Avatar pose, mirror picture and avatar drawing.
#include "avatar_state.h"

// Tracked hand joints, 26 per hand (XR_HAND_JOINT order), written by the hand code of part 1/3.
extern uint8_t g_001c4372[2 * 0x12c0];        // [side*0x12c0]      hand is tracked
extern uint8_t g_001c4376[2 * 0x12c0];        // [side*0x12c0]      set: the tracked joints come from a held controller (fromController in hand_state.h)
extern Vec3 g_001c3e10[];                     // joint positions,    side 1 at 001c50d0
extern Quat g_001c3f48[];                     // joint orientations, side 1 at 001c5208
extern uint8_t g_001cdf80[2];                 // controller hand pose loaded
struct HandPoseJoint { Vec3 p; Quat q; };     // 0x1c bytes
extern HandPoseJoint g_001cffd0[2][26];       // hand pose around a controller, relative to the drawn controller
extern uint8_t g_001c0610[2][0xb8];           // start of the controller record; HandInput = this + 0x18

// @00172cc0
void fn_00172cc0(Vec3 headPos, Quat headRot, float dt, double time, MetaAvatar* a) {
    if (a->jointCount < 0x42) return;

    // Blink: 0.06 s closing, 0.08 s opening, then a pause of 2.8 .. 5.8 s.
    if (time < a->nextBlink) {
        a->blink = 0.0f;
    } else {
        float e = (float)(time - a->nextBlink);
        if (e < 0.06f) a->blink = e / 0.06f;
        else if (e < 0.14f) a->blink = (e - 0.06f) / -0.08f + 1.0f;
        else {
            a->blink = 0.0f;
            a->nextBlink = time + 2.8 + ((double)(((int)(time * 1000.0) * 0x4e6d + 0x3039) & 0x7fff) / 32767.0) * 3.0;
        }
    }

    // Heading: the view direction, or the direction derived from the right axis when looking up or down.
    Vec3 f = rotate(headRot, Vec3{0, 0, -1});
    Vec3 r = rotate(headRot, Vec3{1, 0, 0});
    const float fl = hypotf(f.x, f.z), rl = hypotf(r.z, -r.x);
    Vec3 fromRight{r.z, 0, -r.x};
    if (rl > 0.0001f) fromRight = fromRight * (1.0f / rl);
    Vec3 fromView = fl > 0.0001f ? Vec3{f.x / fl, 0, f.z / fl} : fromRight;
    const float k = clamp01((fl - 0.15f) / 0.35f);
    Vec3 dir = fromRight * (1.0f - k) + fromView * k;
    float yawNow = length(dir) > 0.0001f ? atan2f(dir.x, dir.z) : a->bodyYaw;
    if (!a->bodyYawValid) { a->bodyYawValid = 1; a->bodyYaw = yawNow; }
    float d = yawNow - a->bodyYaw;
    while (d > 3.1415927f) d -= 6.2831855f;
    while (d < -3.1415927f) d += 6.2831855f;
    // The body follows the head: slowly inside 0.34 rad, quickly back to that limit outside.
    float rate = 1.4f, offset = -0.0f;
    if (fabsf(d) > 0.34f) { rate = 7.5f; offset = d > 0.0f ? -0.34f : 0.34f; }
    const float gain = std::max(std::fmin(fl * 1.4f, 1.0f), 0.15f);
    a->bodyYaw += gain * std::fmin(rate * dt, 1.0f) * (d + offset);

    const Quat body{0.0f, sinf(a->bodyYaw * 0.5f), 0.0f, cosf(a->bodyYaw * 0.5f)};
    // The model looks along +Z, the headset along -Z: turn by 180 degrees about Y.
    const Quat head = mul(headRot, Quat{0.0f, 1.0f, 0.0f, -4.371139e-08f});

    // Joints: 42 head, 49 and 55 eyes. The middle of the eyes is put on the headset position.
    const Vec3 headBind = a->joints[42].bindPos;
    const Vec3 eyes = (a->joints[55].bindPos + a->joints[49].bindPos) * 0.5f - headBind;
    const Vec3 headTarget = headPos - rotate(head, eyes);
    const Vec3 root = headTarget - rotate(body, headBind);
    for (int i = 0; i < a->jointCount; ++i) {
        const AvatarJoint& j = a->joints[i];
        a->scale[i] = Vec3{1, 1, 1};
        if (j.parent < 0) {
            a->worldPos[i] = root + rotate(body, j.localPos);
            a->worldRot[i] = mul(body, j.localRot);
        } else {
            a->worldPos[i] = a->worldPos[j.parent] + rotate(a->worldRot[j.parent], j.localPos);
            a->worldRot[i] = mul(a->worldRot[j.parent], j.localRot);
        }
    }

    // Breathing: joint 5 (chest) rocks by 0.014 rad about the body's right axis.
    {
        const float half = sinf((float)time * 1.65f) * 0.014f * 0.5f;
        const Vec3 axis = rotate(body, Vec3{1, 0, 0});
        const Quat q{axis.x * sinf(half), axis.y * sinf(half), axis.z * sinf(half), cosf(half)};
        fn_00186c3c(a->worldPos[5], mul(q, a->worldRot[5]), a, 5);
    }
    // Part of the head turn goes into joint 4 (spine, 14 %) and joint 39 (neck, 36 %).
    Quat rel = mul(conj(body), head);
    if (rel.w < 0.0f) rel = Quat{-rel.x, -rel.y, -rel.z, -rel.w};
    auto share = [&](float t) {                                // nlerp(identity, rel, t) in world space
        Quat n{rel.x * t, rel.y * t, rel.z * t, (rel.w - 1.0f) * t + 1.0f};
        const float l = sqrtf(n.x * n.x + n.y * n.y + n.z * n.z + n.w * n.w);
        n = Quat{n.x / l, n.y / l, n.z / l, n.w / l};
        return mul(mul(body, n), conj(body));
    };
    fn_00186c3c(a->worldPos[4], mul(share(0.14f), a->worldRot[4]), a, 4);
    fn_00186c3c(a->worldPos[39], mul(share(0.36f), a->worldRot[39]), a, 39);
    fn_00186c3c(a->worldPos[42], mul(head, a->joints[42].bindRot), a, 42);
    const Vec3 shift = headTarget - a->worldPos[42];           // the spine moved the head: put it back
    for (int i = 0; i < a->jointCount; ++i) a->worldPos[i] = a->worldPos[i] + shift;

    // Body width.
    float s = g_001c0cf0 <= 0.1f ? 1.0f : g_001c0cf0;
    s = std::max(std::fmin(s, 1.18f), 0.84f);
    const float sy = (s - 1.0f) * 0.25f + 1.0f, sz = (s - 1.0f) * 0.65f + 1.0f;   // @0010e870 = {0.25, 0.65}
    for (int i : {5, 4, 3, 2, 1}) a->scale[i] = Vec3{s, sy, sz};
    for (int i : {6, 59}) a->scale[i] = Vec3{(s - 1.0f) * 0.5f + 1.0f, 1, 1};   // both collar bones

    // Arms: tracked hands first, otherwise the hand pose that belongs to the held controller.
    const Vec3 forward = rotate(body, Vec3{0, 0, 1}), right = rotate(body, Vec3{1, 0, 0});
    for (int side = 0; side < 2; ++side) {
        Vec3 pos[26];
        Quat rot[26];
        bool valid = false;
        const uint8_t* base = (const uint8_t*)g_001c3e10 + side * 0x12c0;
        if (g_001c4372[side * 0x12c0] && !g_001c4376[side * 0x12c0]) {
            memcpy(pos, base, 0x138);
            memcpy(rot, base + 0x138, 0x1a0);
            valid = true;
        } else if (g_001cdf80[side] && g_001c0628[side].gripValid && g_001c0628[side].isController) {
            Vec3 p;
            Quat q;
            fn_00182cf0(g_001c0610[side], side, &p, &q);
            for (int i = 0; i < 26; ++i) {
                pos[i] = p + rotate(q, g_001cffd0[side][i].p);
                rot[i] = mul(q, g_001cffd0[side][i].q);
            }
            valid = true;
        }
        fn_001854b0(forward, right, a, side, valid, pos, rot);
    }

    // Skin matrices: T(pos) * R(rot) * S(scale) * inverseBind, column major.
    for (int i = 0; i < a->jointCount && i < 0x90; ++i) {
        const Vec3 x = rotate(a->worldRot[i], Vec3{1, 0, 0}) * a->scale[i].x;
        const Vec3 y = rotate(a->worldRot[i], Vec3{0, 1, 0}) * a->scale[i].y;
        const Vec3 z = rotate(a->worldRot[i], Vec3{0, 0, 1}) * a->scale[i].z;
        const Vec3 t = a->worldPos[i];
        const float* b = a->joints[i].inverseBind;
        float* m = &a->matrices[i * 16];
        for (int c = 0; c < 4; ++c) {
            const Vec3 v = x * b[c * 4] + y * b[c * 4 + 1] + z * b[c * 4 + 2] + t * b[c * 4 + 3];
            m[c * 4] = v.x; m[c * 4 + 1] = v.y; m[c * 4 + 2] = v.z; m[c * 4 + 3] = b[c * 4 + 3];
        }
    }
    glBindBuffer(GL_UNIFORM_BUFFER, a->ubo);
    glBufferSubData(GL_UNIFORM_BUFFER, 0, (long)a->jointCount << 6, a->matrices.data());
    glBindBuffer(GL_UNIFORM_BUFFER, 0);
}

extern GLuint g_001ce154;                     // mirror FBO, 720 x 1188
extern Vec3 g_001bbca0;                       // mirror centre
extern Quat g_001bbcec;                       // mirror orientation, +Z = towards the user
extern float g_001bbbfc;                      // mirror height in metres; width = 0.6 x height
extern GLuint g_001ce0e0, g_001ce0d8;         // backdrop picture of the avatar editor, its program
extern GLint  g_001ce0dc;                     // its uTex
extern GLuint g_001ce08c;                     // quad VAO
extern float g_001ce2fc;                      // current turn of the avatar in the editor, degrees
struct Environment; extern Environment g_001cf380;      // the current environment (part1_common.h)
struct Environment; void fn_0013c21c_drawEnvironment(float fade, Vec3 eye, Environment*, const float* viewProj, bool skipSky, int style);   // environment draw

static void mulMat(float* out, const float* a, const float* b);   // out = a * b, column major

// Off-centre projection through the mirror rectangle, seen from the eye behind the mirror.
// The view basis is (right, up, -normal), which is mirror-inverted: that gives the mirror image.
static void mirrorViewProj(float out[16], Vec3 eye, Vec3 right, Vec3 up, Vec3 n,
                           float l, float r, float b, float t, float zn, float zf) {
    const float P[16] = {2 * zn / (r - l), 0, 0, 0,   0, 2 * zn / (t - b), 0, 0,
                         (l + r) / (r - l), (b + t) / (t - b), -(zf + zn) / (zf - zn), -1,
                         0, 0, zf * -2.0f * zn / (zf - zn), 0};
    const float V[16] = {right.x, up.x, -n.x, 0,   right.y, up.y, -n.y, 0,   right.z, up.z, -n.z, 0,
                         -dot(right, eye), -dot(up, eye), dot(n, eye), 1};
    mulMat(out, P, V);
}

// @001746a8  renders the home mirror picture (avatar, room, controllers) into g_001ce154.
// roomAlpha and farPlane are the two stack arguments. The avatar clock is g_001c0c58.
extern double g_001c0c58;                     // time of the frame in seconds
void fn_001746a8(Vec3 headPos, Quat headRot, float dt, float roomAlpha, float farPlane) {
    if (g_001ce154 == 0 || g_001ce0fc == 0) return;
    fn_00171634(&g_001cea28, std::max(0, std::min((int)lroundf(g_001c0cd4), 31)));
    fn_00172cc0(headPos, headRot, dt, g_001c0c58, &g_001cea28);
    glBindFramebuffer(GL_FRAMEBUFFER, g_001ce154);
    glViewport(0, 0, 720, 1188);
    glEnable(GL_DEPTH_TEST);
    glDepthFunc(GL_LEQUAL);
    glDepthMask(GL_TRUE);
    glDisable(GL_CULL_FACE);
    glDisable(GL_BLEND);
    glClearColor(0.05f, 0.06f, 0.09f, 1.0f);
    glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

    const Vec3 right = rotate(g_001bbcec, Vec3{1, 0, 0});
    const Vec3 up = rotate(g_001bbcec, Vec3{0, 1, 0});
    const Vec3 n = rotate(g_001bbcec, Vec3{0, 0, 1});
    const Vec3 v = headPos - g_001bbca0;
    const float dist = std::max(dot(v, n), 0.14f);
    const float x = dot(v, right), y = dot(v, up);
    const Vec3 eye = g_001bbca0 + right * x + up * y - n * dist;       // mirrored eye
    const float l = -(g_001bbbfc * 0.3f) - x, r = g_001bbbfc * 0.3f - x;
    const float b = -(g_001bbbfc * 0.5f) - y, t = g_001bbbfc * 0.5f - y;
    const float zn = std::max(dist * 0.94f, 0.05f);                    // room: nothing in front of the glass
    float room[16];
    mirrorViewProj(room, eye, right, up, n, l * zn / dist, r * zn / dist, b * zn / dist, t * zn / dist, zn, farPlane);

    if (lroundf(g_001c0cd0) == 2) {                                       // avatar editor backdrop
        if (g_001ce0e0 == 0 || g_001ce0d8 == 0) {
            glClearColor(0.28f, 0.35f, 0.4f, 1.0f);
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        } else {
            glDisable(GL_DEPTH_TEST);
            glDepthMask(GL_FALSE);
            glUseProgram(g_001ce0d8);
            glActiveTexture(GL_TEXTURE0);
            glBindTexture(GL_TEXTURE_2D, g_001ce0e0);
            glUniform1i(g_001ce0dc, 0);
            glBindVertexArray(g_001ce08c);
            glDrawArrays(GL_TRIANGLES, 0, 3);
            glBindVertexArray(0);
            glEnable(GL_DEPTH_TEST);
            glDepthMask(GL_TRUE);
            glClear(GL_DEPTH_BUFFER_BIT);
        }
    } else if (roomAlpha > 0.001f) {
        fn_0013c21c_drawEnvironment(roomAlpha, {0.0f, 1.5f, 0.0f}, (Environment*)&g_001cf380, room, false, 0);
    }

    // Avatar: near plane at most 4 cm, far 12 m, so that it may reach through the glass.
    const float an = std::min(zn, 0.04f);
    float body[16];
    mirrorViewProj(body, eye, right, up, n, l * an / dist, r * an / dist, b * an / dist, t * an / dist, an, 12.0f);

    float turn = (lroundf(g_001c0cd0) == 2 ? g_001c0cd8 : 0.0f) - g_001ce2fc;
    while (turn > 180.0f) turn -= 360.0f;
    while (turn < -180.0f) turn += 360.0f;
    g_001ce2fc += std::fmin(dt * 10.0f, 1.0f) * turn;
    if (fabsf(g_001ce2fc) > 0.25f && g_001cea28.worldPos.size() > 1) {
        // Turn about the vertical through joint 1 (hips): T(p) * Ry * T(-p)
        const Vec3 p = g_001cea28.worldPos[1];
        const float h = g_001ce2fc * 0.01745329f * 0.5f;
        const Quat q{0, sinf(h), 0, cosf(h)};
        const Vec3 cx = rotate(q, Vec3{1, 0, 0}), cz = rotate(q, Vec3{0, 0, 1});
        const float M[16] = {cx.x, 0, cx.z, 0,  0, 1, 0, 0,  cz.x, 0, cz.z, 0,
                             p.x - (p.x * cx.x + p.z * cz.x), 0, p.z - (p.x * cx.z + p.z * cz.z), 1};
        float tmp[16];
        mulMat(tmp, body, M);
        memcpy(body, tmp, sizeof body);
    }
    glClear(GL_DEPTH_BUFFER_BIT);
    fn_0017918c(eye, body, 0);
    fn_0017a184(eye, 1.0f, body);
    glBindFramebuffer(GL_FRAMEBUFFER, 0);
}

static void mulMat(float* out, const float* a, const float* b) {
    for (int c = 0; c < 4; ++c)
        for (int r = 0; r < 4; ++r)
            out[c * 4 + r] = a[r] * b[c * 4] + a[4 + r] * b[c * 4 + 1] + a[8 + r] * b[c * 4 + 2] + a[12 + r] * b[c * 4 + 3];
}

// Uniform locations of the avatar program
extern GLint g_001ce100, g_001ce104, g_001ce108, g_001ce10c, g_001ce110, g_001ce114, g_001ce118, g_001ce11c,
             g_001ce120, g_001ce124, g_001ce128, g_001ce12c, g_001ce130, g_001ce134, g_001ce138, g_001ce13c,
             g_001ce140, g_001ce144, g_001ce148;
extern float g_001c0cdc, g_001c0ce0, g_001c0ce4;   // frame()[0x1f..0x21]: skin, hair, outfit colour (0 = original)
extern float g_001c0cf4, g_001c0cf8, g_001c0cfc;   // frame()[0x25..0x27]: face options, see below
extern float g_001c0d10;                           // frame()[0x2c] > 0.5: plain avatar. Old boot intro: time + 10 or 0, see 00172070

static const float kSkin[16][3] = {   // @00122b04
    {0.0f, 0.0f, 0.0f},
    {0.96f, 0.84f, 0.76f},
    {0.93f, 0.77f, 0.65f},
    {0.89f, 0.7f, 0.55f},
    {0.84f, 0.63f, 0.47f},
    {0.78f, 0.56f, 0.4f},
    {0.72f, 0.49f, 0.34f},
    {0.64f, 0.42f, 0.28f},
    {0.56f, 0.35f, 0.23f},
    {0.48f, 0.29f, 0.19f},
    {0.39f, 0.23f, 0.15f},
    {0.31f, 0.18f, 0.12f},
    {0.24f, 0.14f, 0.09f},
    {0.87f, 0.73f, 0.62f},
    {0.75f, 0.58f, 0.44f},
    {0.58f, 0.42f, 0.31f},
};
static const float kHair[13][3] = {   // @00122bc4
    {0.0f, 0.0f, 0.0f},
    {0.07f, 0.07f, 0.08f},
    {0.16f, 0.1f, 0.07f},
    {0.3f, 0.17f, 0.1f},
    {0.48f, 0.24f, 0.12f},
    {0.74f, 0.56f, 0.32f},
    {0.86f, 0.81f, 0.68f},
    {0.68f, 0.24f, 0.12f},
    {0.62f, 0.1f, 0.16f},
    {0.14f, 0.34f, 0.78f},
    {0.44f, 0.2f, 0.68f},
    {0.8f, 0.34f, 0.58f},
    {0.72f, 0.74f, 0.78f},
};
static const float kOutfit[13][3] = {   // @00122c60
    {0.0f, 0.0f, 0.0f},
    {0.12f, 0.13f, 0.15f},
    {0.11f, 0.18f, 0.34f},
    {0.1f, 0.38f, 0.82f},
    {0.14f, 0.4f, 0.22f},
    {0.34f, 0.38f, 0.18f},
    {0.68f, 0.14f, 0.16f},
    {0.76f, 0.36f, 0.12f},
    {0.78f, 0.62f, 0.18f},
    {0.68f, 0.62f, 0.52f},
    {0.42f, 0.18f, 0.48f},
    {0.8f, 0.34f, 0.38f},
    {0.86f, 0.87f, 0.9f},
};
static const float kEyeColor[10][3] = {   // @00122cfc
    {0.0f, 0.0f, 0.0f},
    {0.2f, 0.11f, 0.06f},
    {0.42f, 0.24f, 0.11f},
    {0.46f, 0.38f, 0.16f},
    {0.66f, 0.44f, 0.14f},
    {0.18f, 0.46f, 0.78f},
    {0.46f, 0.7f, 0.88f},
    {0.2f, 0.56f, 0.34f},
    {0.48f, 0.54f, 0.6f},
    {0.44f, 0.28f, 0.68f},
};
static const float kFace[9][4] = {   // @00122d74
    {0.0f, 0.0f, 0.0f, 0.0f},
    {-0.25f, -0.1f, 0.35f, -0.25f},
    {0.55f, 0.8f, -0.35f, 0.55f},
    {0.9f, 0.2f, -0.2f, 0.3f},
    {-0.75f, 0.55f, 0.55f, -0.15f},
    {-0.2f, -0.25f, 0.85f, -0.65f},
    {-0.65f, 0.85f, 0.4f, 0.0f},
    {-0.6f, -0.55f, 0.25f, -0.55f},
    {0.75f, 0.65f, -0.1f, 0.65f},
};
static const float kBrow[9][4] = {   // @00122e04
    {0.0f, 0.0f, 0.0f, 0.0f},
    {0.35f, 1.0f, 0.05f, 0.25f},
    {0.0f, -0.8f, 0.1f, -0.1f},
    {-0.1f, 0.1f, 0.95f, 0.0f},
    {0.15f, 0.35f, -0.75f, 0.1f},
    {0.85f, 0.4f, 0.0f, 0.2f},
    {-0.25f, -0.2f, 0.35f, 0.95f},
    {0.2f, 0.65f, -0.1f, -0.3f},
    {0.4f, 0.8f, 0.55f, 0.45f},
};
static const float kNose[8][2] = {   // @00122e94
    {0.0f, 0.0f},
    {-0.75f, 0.1f},
    {0.85f, -0.1f},
    {-0.45f, 0.55f},
    {-0.2f, -0.8f},
    {0.0f, 0.85f},
    {0.55f, -0.45f},
    {0.65f, 0.25f},
};
static const float kMouth[8][3] = {   // @00122ed4
    {0.0f, 0.0f, 0.0f},
    {0.1f, 0.9f, 0.1f},
    {0.05f, -0.75f, 0.0f},
    {0.85f, 0.15f, 0.8f},
    {-0.65f, 0.25f, 0.1f},
    {0.25f, 0.2f, 1.0f},
    {-0.2f, 0.85f, -0.25f},
    {0.35f, -0.25f, 0.45f},
};
static const float kEyeShape[9][2] = {   // @00122f34
    {0.0f, 0.0f},
    {0.85f, 0.0f},
    {0.3f, 0.35f},
    {-0.55f, 0.1f},
    {0.1f, 0.9f},
    {0.1f, -0.85f},
    {0.65f, -0.2f},
    {0.45f, 0.55f},
    {-0.35f, -0.4f},
};
static const float kLash[6][1] = {   // @00122f7c
    {0.0f},
    {-0.35f},
    {0.35f},
    {0.65f},
    {1.0f},
    {-1.0f},
};

// @0017918c  level0 & 1: use the index buffer that the loader calls "v0", otherwise "v1"
void fn_0017918c(Vec3 eye, const float* viewProj, unsigned level0) {
    const MetaAvatar& a = g_001cea28;
    if (a.vao == 0 || g_001ce0fc == 0) return;
    const GLuint ibo = (level0 & 1) ? a.ibo0 : a.ibo1;
    const int count = (level0 & 1) ? a.indexCount0 : a.indexCount1;
    if (ibo == 0 || count < 1) return;
    glEnable(GL_DEPTH_TEST);
    glDepthFunc(GL_LEQUAL);
    glDepthMask(GL_TRUE);
    glDisable(GL_BLEND);
    glDisable(GL_CULL_FACE);
    glUseProgram(g_001ce0fc);
    glUniformMatrix4fv(g_001ce100, 1, 0, viewProj);            // uVP
    glUniform3fv(g_001ce104, 1, &a.posMin.x);                  // uPosMin
    glUniform3fv(g_001ce108, 1, &a.posSpan.x);                 // uPosSpan
    glUniform1f(g_001ce10c, a.blink);                          // uBlink
    glUniform3fv(g_001ce11c, 1, &eye.x);                       // uEye
    glUniform1i(g_001ce110, 0);                                // uBaseTex
    glUniform1i(g_001ce114, 1);                                // uNormTex
    glUniform1i(g_001ce118, 2);                                // uOrmTex

    // 1c0cf4: face | brow << 4 | eye shape << 8 | eye colour << 12
    // 1c0cf8: nose | mouth << 4 | lashes << 8 | mark << 12 | lines << 16;  1c0cfc & 15: stubble
    const unsigned A = (unsigned)lroundf(g_001c0cf4), B = (unsigned)lroundf(g_001c0cf8), C = (unsigned)lroundf(g_001c0cfc);
    const unsigned face = std::min(A & 15, 8u), brow = std::min(A >> 4 & 15, 8u), eyeShape = std::min(A >> 8 & 15, 8u);
    const unsigned eyeColor = std::min(A >> 12 & 15, 9u);
    const unsigned nose = std::min(B & 15, 7u), mouth = std::min(B >> 4 & 15, 7u), lash = std::min(B >> 8 & 15, 5u);
    float mark = (float)std::min(B >> 12 & 15, 5u), lines = (float)std::min(B >> 16 & 15, 4u);
    float stubble = (float)std::min(C & 15, 4u);
    const bool plain = g_001c0d10 > 0.5f;
    if (plain) mark = lines = stubble = 0.0f;
    const int skin = (int)lroundf(g_001c0cdc), hair = (int)lroundf(g_001c0ce0), outfit = (int)lroundf(g_001c0ce4);
    const float* c = kSkin[std::max(0, std::min(skin, 15))];
    glUniform4f(g_001ce120, c[0], c[1], c[2], plain || skin < 1 ? 0.0f : 1.0f);      // uSkinCol
    c = kHair[std::max(0, std::min(hair, 12))];
    glUniform4f(g_001ce124, c[0], c[1], c[2], plain || hair < 1 ? 0.0f : 1.0f);      // uHairCol
    c = kOutfit[std::max(0, std::min(outfit, 12))];
    glUniform4f(g_001ce128, c[0], c[1], c[2], plain || outfit < 1 ? 0.0f : 1.0f);    // uOutfitCol
    c = kEyeColor[eyeColor];
    glUniform4f(g_001ce12c, c[0], c[1], c[2], plain || eyeColor == 0 ? 0.0f : 1.0f); // uEyeCol
    c = kFace[face];
    glUniform4f(g_001ce134, c[0], c[1], c[2], c[3]);                                 // uFaceMorph
    c = kBrow[brow];
    glUniform4f(g_001ce138, c[0], c[1], c[2], c[3]);                                 // uBrowMorph
    glUniform4f(g_001ce13c, kNose[nose][0], kNose[nose][1], kMouth[mouth][0], kMouth[mouth][1]);   // uFeatMorph
    glUniform4f(g_001ce140, kEyeShape[eyeShape][0], kEyeShape[eyeShape][1], kLash[lash][0],
                kMouth[mouth][2] + 0.42f);                                           // uEyeMorph
    glUniform4f(g_001ce148, mark, lines, stubble, plain ? 1.0f : 0.0f);              // uFaceFx
    glUniform3f(g_001ce130, a.skinLum, a.hairLum, a.outfitLum);                      // uBaseLum
    glUniform1f(g_001ce144, a.jointCount < 0x2b ? 1.55f : a.joints[42].bindPos.y);   // uHeadY
    glBindBufferBase(GL_UNIFORM_BUFFER, 1, a.ubo);
    glActiveTexture(GL_TEXTURE0);
    glBindTexture(GL_TEXTURE_2D, a.baseTex);
    glActiveTexture(GL_TEXTURE1);
    glBindTexture(GL_TEXTURE_2D, a.normTex);
    glActiveTexture(GL_TEXTURE2);
    glBindTexture(GL_TEXTURE_2D, a.ormTex);
    glBindVertexArray(a.vao);
    glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ibo);
    glDrawElements(GL_TRIANGLES, count, GL_UNSIGNED_SHORT, nullptr);
    glBindVertexArray(0);
    glActiveTexture(GL_TEXTURE0);
}
