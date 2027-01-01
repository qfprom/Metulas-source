// Body avatar ("MetaAvatar"): joint helpers, two-bone arm IK, rest pose for the portrait, and destruction.
//   fn_00184ef8  poseAvatarAtRest   (arms hanging, used for the 512x640 portrait in fn_00171028)
//   fn_001854b0  solveAvatarArm     (one arm; used by 00184ef8 and by the live pose fn_00172cc0)
//   fn_00186c3c  setJointAndUpdateChildren
//   fn_00186e00  quatFromTo
//   fn_00187014  destroyAvatar
// The vector code was read from the pseudocode; argument order and the quaternion results that Ghidra dropped
// (registers s0..s3) were checked against the machine code.

#include <algorithm>
#include "../part2/avatar_state.h"

// g_001c0cf0: body width factor from the settings; <= 0.1 means "not set"

// --- small helpers; the original code has all of them inlined -------------------------------------------------
static Vec3  add(Vec3 a, Vec3 b)          { return {a.x + b.x, a.y + b.y, a.z + b.z}; }
static Vec3  sub(Vec3 a, Vec3 b)          { return {a.x - b.x, a.y - b.y, a.z - b.z}; }
static Vec3  mul(Vec3 a, float s)         { return {a.x * s, a.y * s, a.z * s}; }
static float len(Vec3 a)                  { return std::sqrt(dot(a, a)); }
static Vec3  norm(Vec3 a)                 { float l = len(a); return l > 1e-6f ? mul(a, 1.0f / l) : a; }   // short vectors stay as they are
static Quat  norm(Quat q) {
    float l = std::sqrt(q.x * q.x + q.y * q.y + q.z * q.z + q.w * q.w);
    if (l >= 1e-6f) return {q.x / l, q.y / l, q.z / l, q.w / l};
    return {0, 0, 0, 1};
}
static Quat  axisAngle(Vec3 a, float angle) {
    float s, c; sincosf(angle * 0.5f, &s, &c);
    return {a.x * s, a.y * s, a.z * s, c};
}

// @00186e00  Shortest rotation that turns direction a into direction b (both are normalised first).
Quat fn_00186e00(Vec3 a, Vec3 b) {
    a = norm(a);
    b = norm(b);
    float d = dot(a, b);
    if (d > 0.9999f) return {0, 0, 0, 1};
    if (d < -0.9999f) {
        Vec3 ax = cross(Vec3{1, 0, 0}, a);
        if (len(ax) < 0.001f) ax = cross(Vec3{0, 1, 0}, a);
        ax = norm(ax);
        return {ax.x, ax.y, ax.z, -4.371139e-08f};      // half turn; w is cos(pi/2) as the compiler computed it
    }
    Vec3 c = cross(a, b);
    return norm(Quat{c.x, c.y, c.z, d + 1.0f});
}

// @00186c3c  Set the global pose of one joint, then recompute every later joint that descends from it.
void fn_00186c3c(Vec3 p, Quat q, MetaAvatar* av, int joint) {
    if (joint < 0 || joint >= av->jointCount) return;
    av->worldPos[joint] = p;
    av->worldRot[joint] = q;
    for (int j = joint + 1; j < av->jointCount; ++j) {
        const int parent = av->joints[j].parent;
        // Parents always come before their children, so the walk up stops below `joint`.
        for (int a = parent; a >= joint; a = av->joints[a].parent) {
            if (a == joint) {
                const AvatarJoint& b = av->joints[j];
                av->worldPos[j] = add(av->worldPos[parent], rotate(av->worldRot[parent], b.localPos));
                av->worldRot[j] = mul(av->worldRot[parent], b.localRot);
                break;
            }
        }
    }
}

// @00122988  share of the forearm twist for the three roll joints
static const float kTwistShare[3] = {0.33f, 0.67f, 1.0f};

// @00122994 (left) / @00122a2c (right): {avatar joint, OpenXR hand joint}.
// Missing OpenXR joints: 0 palm, 1 wrist (set by the IK), 5/10/15/20/25 finger tips.
static const int32_t kFingerMapLeft[19][2] = {
    {67, 2}, {68, 3}, {69, 4}, {83, 6}, {84, 7}, {85, 8}, {86, 9}, {79, 11}, {80, 12}, {81, 13},
    {82, 14}, {70, 16}, {71, 17}, {72, 18}, {73, 19}, {74, 21}, {75, 22}, {76, 23}, {77, 24}};
static const int32_t kFingerMapRight[19][2] = {
    {14, 2}, {15, 3}, {16, 4}, {30, 6}, {31, 7}, {32, 8}, {33, 9}, {26, 11}, {27, 12}, {28, 13},
    {29, 14}, {17, 16}, {18, 17}, {19, 18}, {20, 19}, {21, 21}, {22, 22}, {23, 23}, {24, 24}};

// Offset of a joint from `parent` in the bind pose, in the axes of `parent`.
static Vec3 bindOffset(const MetaAvatar* av, int parent, int joint) {
    const AvatarJoint& p = av->joints[parent];
    return rotate(conj(p.bindRot), sub(av->joints[joint].bindPos, p.bindPos));
}
// Put a helper joint at its bind offset from `parent`, stretched along local x.
static void placeHelper(MetaAvatar* av, int parent, int joint, float stretch) {
    Vec3 o = bindOffset(av, parent, joint);
    o.x *= stretch;
    av->worldPos[joint] = add(av->worldPos[parent], rotate(av->worldRot[parent], o));
    av->scale[joint] = {stretch, 1.0f, 1.0f};
}

// @001854b0  Two-bone IK of one arm.
//   fwd, right : body axes (the caller passes fwd = (0,0,1), right = (1,0,0) for the rest pose).
//                The avatar looks along +z, so side 0 (left) is at +right and side 1 (right) at -right.
//   side       : 0 = left, 1 = right
//   tracked    : jointPos/jointRot hold the 26 OpenXR hand joints
void fn_001854b0(Vec3 fwd, Vec3 right, MetaAvatar* av, int side, bool tracked,
                  const Vec3* jointPos, const Quat* jointRot) {
    const bool L = side == 0;
    const int clavicle = L ? 59 : 6;
    const int upper    = L ? 60 : 7;
    const int lower    = L ? 64 : 11;
    const int hand     = L ? 65 : 12;
    const int upperHelpers[3] = {L ? 63 : 10, L ? 62 : 9, L ? 61 : 8};   // order of the original
    const int roll[3]  = {L ? 90 : 37, L ? 89 : 36, L ? 88 : 35};
    const int lowerHelper = L ? 91 : 38;                                 // only its scale is set here
    if (hand >= av->jointCount) return;

    // OpenXR joint axes -> avatar joint axes.
    const Quat fix = L ? Quat{-0.7071068f, 0.0f, 0.7071068f, 0.0f}
                       : Quat{0.0f, -0.7071068f, 0.0f, 0.7071068f};

    Vec3 target;
    Quat targetRot;
    if (!(tracked)) {
        // No hand: let the arm hang beside the body.
        const AvatarJoint* b = av->joints.data();
        float l1 = len(sub(b[lower].bindPos, b[upper].bindPos));
        float l2 = len(sub(b[hand].bindPos, b[lower].bindPos));
        Vec3 out = L ? right : mul(right, -1.0f);
        target = av->worldPos[upper];
        target.x += fwd.x * 0.025f + out.x * 0.085f;
        target.y += fwd.y * 0.025f + out.y * 0.085f - (l1 + l2) * 0.92f;
        target.z += fwd.z * 0.025f + out.z * 0.085f;
        targetRot = av->worldRot[hand];
    } else {
        target = jointPos[1];                       // wrist
        targetRot = mul(jointRot[1], fix);
    }

    // Lift the clavicle when the hand is high.
    {
        float a = clampf((target.y - av->worldPos[clavicle].y + 0.05f) * 1.4f, 0.0f, 1.0f);
        if (a > 0.01f) {
            Vec3 axis = norm(cross(right, Vec3{0, 1, 0}));
            Quat q = axisAngle(axis, (L ? a : -a) * 0.14f);
            fn_00186c3c(av->worldPos[clavicle], mul(q, av->worldRot[clavicle]), av, clavicle);
        }
    }

    const AvatarJoint* b = av->joints.data();
    const Vec3 shoulder = av->worldPos[upper];
    float l1 = len(sub(b[lower].bindPos, b[upper].bindPos));
    float l2 = len(sub(b[hand].bindPos, b[lower].bindPos));
    Vec3  d = sub(target, shoulder);
    float dist = len(d);

    // The arm may stretch up to 1.75 times.
    float stretch = 1.0f;
    float reach = (l1 + l2) * 0.96f;
    if (reach < dist && reach > 0.0001f) stretch = std::fmin(dist / reach, 1.75f);
    l1 *= stretch;
    l2 *= stretch;
    float dc = (l1 + l2) * 0.996f;
    if (dist < dc) dc = dist;
    if (dc <= 0.06f) dc = 0.06f;
    Vec3 dir = dist > 0.0001f ? mul(d, 1.0f / dist) : Vec3{0, -1, 0};

    // Elbow: law of cosines; the pole points down, outwards and a little back.
    float along = (l1 * l1 - l2 * l2 + dc * dc) / (dc + dc);
    if (along >= l1 * 0.99f)  along = l1 * 0.99f;
    if (along <= l1 * -0.99f) along = l1 * -0.99f;
    Vec3 out = L ? right : mul(right, -1.0f);
    Vec3 pole{out.x * 0.56f + 0.0f   - fwd.x * 0.34f,
              out.y * 0.56f + -0.76f - fwd.y * 0.34f,
              out.z * 0.56f + 0.0f   - fwd.z * 0.34f};
    pole = norm(pole);
    pole = sub(pole, mul(dir, dot(pole, dir)));
    if (len(pole) < 0.001f) pole = cross(dir, Vec3{0, 1, 0});
    pole = norm(pole);
    float h2 = l1 * l1 - along * along;
    float h = std::sqrt(h2 <= 0.0f ? 0.0f : h2);
    const Vec3 elbow = add(add(shoulder, mul(dir, along)), mul(pole, h));

    // Upper arm: aim, then roll so that local +-y stays away from the pole side.
    Vec3 upDir = norm(sub(elbow, shoulder));
    Quat rotU = av->worldRot[upper];
    Vec3 boneDir = rotate(rotU, norm(bindOffset(av, upper, lower)));
    Quat q = mul(fn_00186e00(boneDir, upDir), rotU);
    Vec3 poleP = sub(pole, mul(upDir, dot(pole, upDir)));
    if (len(poleP) > 0.001f) {
        poleP = norm(poleP);
        Vec3 axis = rotate(q, Vec3{0.0f, L ? -1.0f : 1.0f, 0.0f});
        axis = sub(axis, mul(upDir, dot(axis, upDir)));
        if (len(axis) > 0.05f) q = mul(fn_00186e00(norm(axis), poleP), q);
    }
    fn_00186c3c(shoulder, norm(q), av, upper);
    av->scale[upper] = {stretch, 1.0f, 1.0f};
    for (int j : upperHelpers) placeHelper(av, upper, j, stretch);

    // Forearm: aim at the target.
    Vec3 foreDir = norm(sub(target, elbow));
    Quat rotL = av->worldRot[lower];                // already moved with the upper arm
    boneDir = rotate(rotL, norm(bindOffset(av, lower, hand)));
    q = norm(mul(fn_00186e00(boneDir, foreDir), rotL));
    fn_00186c3c(elbow, q, av, lower);
    av->scale[lower]       = {stretch, 1.0f, 1.0f};
    av->scale[lowerHelper] = {stretch, 1.0f, 1.0f};

    // Twist of the wrist about the forearm, spread over the three roll joints.
    Quat handNow = mul(av->worldRot[lower], b[hand].localRot);
    Quat rel = mul(targetRot, conj(handNow));
    Vec3 axis = norm(foreDir);
    Vec3 tw = mul(axis, dot(Vec3{rel.x, rel.y, rel.z}, axis));
    Quat twist = norm(Quat{tw.x, tw.y, tw.z, rel.w});
    if (twist.w < 0.0f) twist = {-twist.x, -twist.y, -twist.z, -twist.w};
    float angle = 2.0f * atan2f(dot(axis, Vec3{twist.x, twist.y, twist.z}), twist.w);
    if (angle > 2.1f)  angle = 2.1f;
    if (angle < -2.1f) angle = -2.1f;
    for (int i = 0; i < 3; ++i) {
        placeHelper(av, lower, roll[i], stretch);
        av->worldRot[roll[i]] = norm(mul(axisAngle(foreDir, angle * kTwistShare[i]), av->worldRot[lower]));
    }

    fn_00186c3c(target, norm(targetRot), av, hand);

    if (tracked) {
        const auto& map = L ? kFingerMapLeft : kFingerMapRight;
        for (int i = 0; i < 19; ++i) {
            av->worldPos[map[i][0]] = jointPos[map[i][1]];
            av->worldRot[map[i][0]] = norm(mul(jointRot[map[i][1]], fix));
        }
    }
}

// @00184ef8  Bind pose, body width from the settings, both arms hanging, then upload of the skinning matrices.
void fn_00184ef8(MetaAvatar* av) {
    if (av->jointCount <= 65) return;
    av->blink = 0.0f;
    for (int j = 0; j < av->jointCount; ++j) {
        av->scale[j] = {1.0f, 1.0f, 1.0f};
        const AvatarJoint& b = av->joints[j];
        if (b.parent < 0) {
            av->worldPos[j] = b.localPos;
            av->worldRot[j] = b.localRot;
        } else {
            av->worldPos[j] = add(av->worldPos[b.parent], rotate(av->worldRot[b.parent], b.localPos));
            av->worldRot[j] = mul(av->worldRot[b.parent], b.localRot);
        }
    }

    // Body width. Joints 1..5 get the same scale, the clavicles (6 and 59) half of it along x.
    float w = g_001c0cf0;
    if (w <= 0.1f) w = 1.0f;
    w = clampf(w, 0.84f, 1.18f);
    const float e = w - 1.0f;
    const Vec3 s{w, 1.0f + 0.25f * e, 1.0f + 0.65f * e};        // @0010e870
    for (int j = 5; j >= 1; --j) av->scale[j] = s;
    av->scale[6]  = {e * 0.5f + 1.0f, 1.0f, 1.0f};
    av->scale[59] = av->scale[6];

    fn_001854b0({0, 0, 1}, {1, 0, 0}, av, 0, false, nullptr, nullptr);   // the original passes uninitialised stack arrays
    fn_001854b0({0, 0, 1}, {1, 0, 0}, av, 1, false, nullptr, nullptr);

    // skin = translate(pos) * rotate(rot) * scale(scale) * inverseBind, at most 144 joints
    for (int j = 0; j < av->jointCount && j < 144; ++j) {
        const Quat r = av->worldRot[j];
        const Vec3 sc = av->scale[j], p = av->worldPos[j];
        const float c0[3] = {sc.x * (1 - 2 * (r.y * r.y + r.z * r.z)), sc.x * 2 * (r.x * r.y + r.z * r.w), sc.x * 2 * (r.x * r.z - r.y * r.w)};
        const float c1[3] = {sc.y * 2 * (r.x * r.y - r.z * r.w), sc.y * (1 - 2 * (r.x * r.x + r.z * r.z)), sc.y * 2 * (r.y * r.z + r.x * r.w)};
        const float c2[3] = {sc.z * 2 * (r.x * r.z + r.y * r.w), sc.z * 2 * (r.y * r.z - r.x * r.w), sc.z * (1 - 2 * (r.x * r.x + r.y * r.y))};
        const float c3[3] = {p.x, p.y, p.z};
        const float* ib = av->joints[j].inverseBind;
        float* o = &av->matrices[j * 16];
        for (int c = 0; c < 4; ++c) {
            for (int k = 0; k < 3; ++k)
                o[c * 4 + k] = ib[c * 4] * c0[k] + ib[c * 4 + 1] * c1[k] + ib[c * 4 + 2] * c2[k] + ib[c * 4 + 3] * c3[k];
            o[c * 4 + 3] = ib[c * 4 + 3];
        }
    }
    glBindBuffer(GL_UNIFORM_BUFFER, av->ubo);
    glBufferSubData(GL_UNIFORM_BUFFER, 0, (GLsizeiptr)av->jointCount * 64, av->matrices.data());
    glBindBuffer(GL_UNIFORM_BUFFER, 0);
}

// @00187014  Free the GL objects of the avatar and mark it as not loaded.
void fn_00187014(MetaAvatar* av) {
    if (av->vao)  glDeleteVertexArrays(1, &av->vao);
    if (av->vbo)  glDeleteBuffers(1, &av->vbo);
    if (av->ibo1) glDeleteBuffers(1, &av->ibo1);
    if (av->ibo0) glDeleteBuffers(1, &av->ibo0);
    if (av->baseTex) glDeleteTextures(1, &av->baseTex);
    if (av->normTex) glDeleteTextures(1, &av->normTex);
    if (av->ormTex) glDeleteTextures(1, &av->ormTex);
    av->vao = av->vbo = av->ibo1 = av->ibo0 = 0;     // jointUbo (+14) is kept
    av->baseTex = av->normTex = av->ormTex = 0;
    av->vertexCount = av->indexCount1 = av->indexCount0 = av->jointCount = 0;
    av->id = -1;
}
