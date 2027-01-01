// Rendered hands that hold the controllers.
#include "hand_state.h"

void fn_00182cf0(const void* controller, int side, Vec3* pos, Quat* rot);                     // drawn controller pose
void fn_001898c4(Vec3 eye, float alpha, float light, const float* viewProj);                  // program and colours
void fn_00189c40(float outline, const HandModel* hand, const float (*joints)[16], int side);  // depth, body, outline

// @0017e174  light: 0 normal, 1 passthrough look (brighter colours and a thicker outline)
void fn_0017e174(Vec3 eye, float alpha, float light, const float* viewProj) {
    if (alpha <= 0.01f || !g_001cdf06) return;
    fn_001898c4(eye, alpha, light, viewProj);
    const float outline = light >= 0.5f ? 0.0025f : 0.0015f;   // metres
    for (int side = 0; side < 2; ++side) {
        if (!g_001cdf80[side] || !g_001c0628[side].gripValid || !g_001c0628[side].isController ||
            !g_001c30f8[side].loaded) continue;
        Vec3 p;
        Quat q;
        fn_00182cf0(g_001c0610[side], side, &p, &q);
        // matrix = controller * jointPose * inverseBind for the 26 joints
        float m[26][16];
        for (int j = 0; j < 26; ++j) {
            const HandPoseJoint& b = g_001cffd0[side][j];
            const Quat r = mul(q, b.q);
            const Vec3 t = p + rotate(q, b.p);
            const Vec3 x = rotate(r, Vec3{1, 0, 0}), y = rotate(r, Vec3{0, 1, 0}), z = rotate(r, Vec3{0, 0, 1});
            const float* ib = g_001c30f8[side].inverseBind[j];
            for (int c = 0; c < 4; ++c) {
                const Vec3 v = x * ib[c * 4] + y * ib[c * 4 + 1] + z * ib[c * 4 + 2] + t * ib[c * 4 + 3];
                m[j][c * 4] = v.x; m[j][c * 4 + 1] = v.y; m[j][c * 4 + 2] = v.z; m[j][c * 4 + 3] = ib[c * 4 + 3];
            }
        }
        HandModel copy;
        memcpy(&copy, &g_001c30f8[side], sizeof copy);
        // The binary clears one 32-bit field of the copy (local_76c, offset 0x129c = pinchStrength).
        copy.pinchStrength = 0.0f;
        fn_00189c40(outline, &copy, m, side);
    }
    glColorMask(1, 1, 1, 1);
    glDisable(GL_CULL_FACE);
    glCullFace(GL_BACK);
    glDepthMask(GL_TRUE);
    glBindVertexArray(0);
}
