// Still picture of the avatar for the menu (00171028) and the figure of the boot intro (00172070).
#include "avatar_state.h"
#include "panels.h"

extern jmethodID g_001bc138;                    // MainActivity.onAvatarPortrait(int[] argb, int w, int h)
extern GLuint g_001ce2f0, g_001ce2f4, g_001ce2f8;   // framebuffer, colour texture, depth buffer
extern bool   g_001cdf57;                       // a portrait was made ...
extern uint64_t g_001ce4b8;                     // ... for this look
extern float  g_001c0cdc, g_001c0ce0, g_001c0ce4;   // frame()[31..33]: skin, hair, outfit
extern float  g_001c0cf4, g_001c0cf8, g_001c0cfc;   // frame()[37..39]: face colours A, B, C
void fn_00184ef8(MetaAvatar* a);                // part 3: pose with hanging arms
void fn_00145a18_callVoid(JNIEnv*, jobject, jmethodID, ...);
void fn_0014456c_clearException();

// @00171028  Not in v17, v1, Home 1.0 and Rift.
void fn_00171028() {
    const int W = 512, H = 640;
    if (!g_001ce0fc || !g_001bc138 || ((long)g_001c0d08 & 0x1e000) != 0) return;
    int id = (int)(long)g_001c0cd4;
    id = id > 30 ? 31 : id < 0 ? 0 : id;
    const uint64_t key = (uint64_t)id | ((long)g_001c0cdc & 0x3fUL) << 6 | ((long)g_001c0ce0 & 0x3fUL) << 12 |
                         ((long)g_001c0ce4 & 0x3fUL) << 18 | ((long)g_001c0cf4 & 0xffffUL) << 24 |
                         ((long)g_001c0cf8 & 0xffffUL) << 40 |
                         (uint64_t)((uint32_t)(long)(g_001c0cf0 * 100.0f) ^ ((uint32_t)(long)g_001c0cfc & 0xf)) << 56;
    if (g_001cdf57 && key == g_001ce4b8) return;

    if (g_001ce2f0 == 0) {
        glGenFramebuffers(1, &g_001ce2f0);
        glGenTextures(1, &g_001ce2f4);
        glBindTexture(GL_TEXTURE_2D, g_001ce2f4);
        glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, W, H, 0, GL_RGBA, GL_UNSIGNED_BYTE, nullptr);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glGenRenderbuffers(1, &g_001ce2f8);
        glBindRenderbuffer(GL_RENDERBUFFER, g_001ce2f8);
        glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT24, W, H);
        glBindFramebuffer(GL_FRAMEBUFFER, g_001ce2f0);
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, g_001ce2f4, 0);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, g_001ce2f8);
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
    }
    fn_00171634(&g_001cea28, (unsigned)id);
    if (g_001cea28.vao == 0) return;
    fn_00184ef8(&g_001cea28);

    // Camera 1.48 m in front of the avatar, 16 cm below joint 42 (head), looking along -z.
    const float h = g_001cea28.jointCount < 43 ? 1.39f : g_001cea28.joints[42].bindPos.y - 0.16f;
    const Vec3 eye{0.0f, h, 1.48f};
    const float sx = 3.7719975f, sy = 3.0175979f, a = -1.0100503f, b = -0.10050251f;          // near 0.05, far 10
    const float vp[16] = {sx, 0, 0, 0, 0, sy, 0, 0, 0, 0, a, -1, 0, -h * sy, -1.48f * a + b, 1.48f};
    GLint before = 0;
    glGetIntegerv(GL_FRAMEBUFFER_BINDING, &before);
    glBindFramebuffer(GL_FRAMEBUFFER, g_001ce2f0);
    glViewport(0, 0, W, H);
    glEnable(GL_DEPTH_TEST);
    glDepthFunc(GL_LEQUAL);
    glDepthMask(GL_TRUE);
    glDisable(GL_CULL_FACE);
    glDisable(GL_BLEND);
    glClearColor(0, 0, 0, 0);
    glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
    fn_0017918c(eye, vp, 0);
    std::vector<uint8_t> px(W * H * 4);
    glReadPixels(0, 0, W, H, GL_RGBA, GL_UNSIGNED_BYTE, px.data());
    glBindFramebuffer(GL_FRAMEBUFFER, (GLuint)before);

    std::vector<jint> out(W * H);               // ARGB, first row at the top
    for (int y = 0; y < H; ++y) for (int x = 0; x < W; ++x) {
        const uint8_t* p = &px[((H - 1 - y) * W + x) * 4];
        out[y * W + x] = (jint)((uint32_t)p[3] << 24 | p[0] << 16 | p[1] << 8 | p[2]);
    }
    JNIEnv* e = g_001bc018;
    jintArray arr = e->NewIntArray(W * H);
    if (!arr) return;
    e->SetIntArrayRegion(arr, 0, W * H, out.data());
    fn_00145a18_callVoid(e, g_001bc020, g_001bc138, arr, W, H);
    e->DeleteLocalRef(arr);
    fn_0014456c_clearException();
    g_001cdf57 = true;
    g_001ce4b8 = key;
}

// @00172070  The dark figure of the old boot intro (avatar 29). stage = (int)frame()[44] while that is 1 .. 9.5:
// 1 stands still, 2 twitches, 3 twitches and runs to the user. first: the figure was not shown in the last frame.
// (frame()[44] >= 9.5 is the separate scene "entity01", see the callers in 0014a984 and 00156c3c.)
void fn_00172070(Vec3 head, Quat headRot, float dt, MetaAvatar* a, int stage, bool first) {
    if (a->vao == 0 || a->jointCount < 10) return;
    a->blink = 0.0f;
    if (first) {
        const Vec3 f = rotate(headRot, {0, 0, -1});
        const float yaw = atan2f(-f.x, -f.z);
        const Quat q{0, sinf(yaw * 0.5f), 0, cosf(yaw * 0.5f)};
        a->introPos = head + rotate(q, {-2.65f, 0.0f, -3.95f});                            // ahead and to the left
        a->introPos.y = head.y - a->joints[42].bindPos.y;                                  // its eyes at the height of the user's
        a->introYaw = yaw - 1.5707963f;                                                    // seen from the side
        a->introTime = dt;
    } else {
        a->introTime += dt;
    }
    if (stage == 3) {                           // 15.5 m/s, stops 18 cm away
        const float dx = head.x - a->introPos.x, dz = head.z - a->introPos.z, l = sqrtf(dz * dz + dx * dx);
        if (l > 0.2f) {
            const float s = fminf(dt * 15.5f, l - 0.18f);
            a->introPos.x += s * (dx / l);
            a->introPos.z += s * (dz / l);
        }
    }
    const Quat body{0, sinf(a->introYaw * 0.5f), 0, cosf(a->introYaw * 0.5f)};
    const auto noise = [&](int k) {             // new value 28 times per second
        const float v = sinf((float)(int)(a->introTime * 28.0f) * 78.233f + (float)k * 12.9898f) * 43758.547f;
        return (v - (float)(int)v) * 2.0f - 1.0f;                                          // the cast cuts towards 0
    };
    const auto about = [](int axis, float angle) {
        Quat q{0, 0, 0, cosf(angle * 0.5f)};
        (&q.x)[axis] = sinf(angle * 0.5f);
        return q;
    };
    for (int j = 0; j < a->jointCount; ++j) {
        const AvatarJoint& b = a->joints[j];
        Quat q = b.localRot;
        if (stage > 1) {
            if (j == 6 || j == 7 || j == 11 || j == 59 || j == 60 || j == 64) {
                const Quat x = about(0, noise(5 * j + 1) * 1.35f), y = about(1, noise(5 * j + 2) * 1.15f),
                           z = about(2, noise(5 * j + 3) * 1.25f);
                q = mul(q, mul(x, mul(y, z)));
            } else if (j == 39 || j == 42) {
                const Quat y = about(1, noise(3 * j + 1) * 1.15f), x = about(0, noise(3 * j + 2) * 0.95f),
                           z = about(2, noise(3 * j + 3) * 0.95f);
                q = mul(q, mul(y, mul(x, z)));
            }
        }
        if (b.parent < 0) {
            a->worldPos[j] = a->introPos + rotate(body, b.localPos);
            a->worldRot[j] = mul(body, q);
        } else {
            a->worldPos[j] = a->worldPos[b.parent] + rotate(a->worldRot[b.parent], b.localPos);
            a->worldRot[j] = mul(a->worldRot[b.parent], q);
        }
        a->scale[j] = {1.0f, 1.0f, 1.0f};
    }
    for (int j = 0; j < a->jointCount && j < 144; ++j) {                                   // world * inverseBind
        const Quat q = a->worldRot[j];
        const Vec3 x = rotate(q, {1, 0, 0}) * a->scale[j].x, y = rotate(q, {0, 1, 0}) * a->scale[j].y,
                   z = rotate(q, {0, 0, 1}) * a->scale[j].z, p = a->worldPos[j];
        for (int c = 0; c < 4; ++c) {
            const float* b = a->joints[j].inverseBind + c * 4;
            const Vec3 v = x * b[0] + y * b[1] + z * b[2] + p * b[3];
            float* m = &a->matrices[(size_t)j * 16 + c * 4];
            m[0] = v.x; m[1] = v.y; m[2] = v.z; m[3] = b[3];
        }
    }
    glBindBuffer(GL_UNIFORM_BUFFER, a->ubo);
    glBufferSubData(GL_UNIFORM_BUFFER, 0, (GLsizeiptr)a->jointCount * 64, a->matrices.data());
    glBindBuffer(GL_UNIFORM_BUFFER, 0);
}
