// Body avatar ("MetaAvatar"): joint helpers, two-bone arm IK, rest pose for the portrait, and destruction.
//   FUN_00184ef8  poseAvatarAtRest   (arms hanging, used for the 512x640 portrait in FUN_00171028)
//   FUN_001854b0  solveAvatarArm     (one arm; used by 00184ef8 and by the live pose FUN_00172cc0)
//   FUN_00186c3c  setJointAndUpdateChildren
//   FUN_00186e00  quatFromTo
//   FUN_00187014  destroyAvatar
// The vector code was read from the pseudocode; argument order and the quaternion results that Ghidra dropped
// (registers s0..s3) were checked against the machine code.

#include <GLES3/gl3.h>
#include <algorithm>
#include <cmath>
#include <cstdint>

struct Vec3 { float x, y, z; };
struct Quat { float x, y, z, w; };
struct Mat4 { float m[16]; };                     // column-major

// One joint of an "avatars/av_%02d.av3" file, 0x7c bytes.
struct AvatarJoint {
    int32_t parent;                               // 00, negative = root
    Vec3    localPos;                             // 04
    Quat    localRot;                             // 10
    Vec3    bindPos;                              // 20 model space
    Quat    bindRot;                              // 2c model space
    float   inverseBind[16];                      // 3c column-major
};

template <class T> struct Vec { T* begin; T* end; T* cap; };   // libc++ std::vector layout

// Global g_001cea28.
struct MetaAvatar {
    int32_t loadedIndex;                          // 00 avatar number 0..31, -1 = none
    GLuint  vao, vbo, ibo1, ibo0;                 // 04 08 0c 10 (ibo1: file count "v1", ibo0: file count "v0")
    GLuint  jointUbo;                             // 14 uniform buffer, 0x2400 bytes = 144 mat4
    GLuint  tex0, tex1, tex2;                     // 18 1c 20 compressed textures (formats 0x93d4, 0x93b4, 0x93b4)
    int32_t vertexCount, indexCount1, indexCount0;// 24 28 2c
    int32_t jointCount;                           // 30
    float   f34[6];                               // 34 file header words 6..11. UNSURE: meaning (two vec3, probably bounds)
    int32_t pad4c;
    Vec<AvatarJoint> joints;                      // 50
    Vec<Vec3>  pos;                               // 68 global joint positions
    Vec<Quat>  rot;                               // 80 global joint rotations
    Vec<Vec3>  scale;                             // 98 joint scale
    Vec<Mat4>  skin;                              // b0 skinning matrices (always 144 entries)
    float   bodyYaw;                              // c8
    uint8_t bodyYawValid; uint8_t padcd[3];       // cc
    float   blink;                                // d0
    int32_t padd4;
    double  nextBlinkTime;                        // d8
    float   lumSkin, lumHair, lumOutfit;          // e0 e4 e8
};

extern float g_001c0cf0;   // body width factor from the settings; <= 0.1 means "not set"

// --- small helpers; the original code has all of them inlined -------------------------------------------------
static Vec3  add(Vec3 a, Vec3 b)          { return {a.x + b.x, a.y + b.y, a.z + b.z}; }
static Vec3  sub(Vec3 a, Vec3 b)          { return {a.x - b.x, a.y - b.y, a.z - b.z}; }
static Vec3  mul(Vec3 a, float s)         { return {a.x * s, a.y * s, a.z * s}; }
static float dot(Vec3 a, Vec3 b)          { return a.x * b.x + a.y * b.y + a.z * b.z; }
static float len(Vec3 a)                  { return std::sqrt(dot(a, a)); }
static Vec3  cross(Vec3 a, Vec3 b)        { return {a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x}; }
static Vec3  norm(Vec3 a)                 { float l = len(a); return l > 1e-6f ? mul(a, 1.0f / l) : a; }   // short vectors stay as they are
static Quat  conj(Quat q)                 { return {-q.x, -q.y, -q.z, q.w}; }
static Quat  mul(Quat a, Quat b) {        // a * b: apply b first
    return {a.w * b.x + a.x * b.w + a.y * b.z - a.z * b.y,
            a.w * b.y - a.x * b.z + a.y * b.w + a.z * b.x,
            a.w * b.z + a.x * b.y - a.y * b.x + a.z * b.w,
            a.w * b.w - a.x * b.x - a.y * b.y - a.z * b.z};
}
static Vec3  rotate(Quat q, Vec3 v) {     // v + w*t + q x t, t = 2 * (q x v)
    Vec3 u{q.x, q.y, q.z};
    Vec3 t = mul(cross(u, v), 2.0f);
    return add(add(v, mul(t, q.w)), cross(u, t));
}
static Quat  norm(Quat q) {
    float l = std::sqrt(q.x * q.x + q.y * q.y + q.z * q.z + q.w * q.w);
    if (l >= 1e-6f) return {q.x / l, q.y / l, q.z / l, q.w / l};
    return {0, 0, 0, 1};
}
static float clampf(float v, float lo, float hi) { v = std::fmin(v, hi); return v <= lo ? lo : v; }
static Quat  axisAngle(Vec3 a, float angle) {
    float s, c; sincosf(angle * 0.5f, &s, &c);
    return {a.x * s, a.y * s, a.z * s, c};
}

// @00186e00  Shortest rotation that turns direction a into direction b (both are normalised first).
Quat FUN_00186e00(Vec3 a, Vec3 b) {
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
void FUN_00186c3c(Vec3 p, Quat q, MetaAvatar* av, int joint) {
    if (joint < 0 || joint >= av->jointCount) return;
    av->pos.begin[joint] = p;
    av->rot.begin[joint] = q;
    for (int j = joint + 1; j < av->jointCount; ++j) {
        const int parent = av->joints.begin[j].parent;
        // Parents always come before their children, so the walk up stops below `joint`.
        for (int a = parent; a >= joint; a = av->joints.begin[a].parent) {
            if (a == joint) {
                const AvatarJoint& b = av->joints.begin[j];
                av->pos.begin[j] = add(av->pos.begin[parent], rotate(av->rot.begin[parent], b.localPos));
                av->rot.begin[j] = mul(av->rot.begin[parent], b.localRot);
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
    const AvatarJoint& p = av->joints.begin[parent];
    return rotate(conj(p.bindRot), sub(av->joints.begin[joint].bindPos, p.bindPos));
}
// Put a helper joint at its bind offset from `parent`, stretched along local x.
static void placeHelper(MetaAvatar* av, int parent, int joint, float stretch) {
    Vec3 o = bindOffset(av, parent, joint);
    o.x *= stretch;
    av->pos.begin[joint] = add(av->pos.begin[parent], rotate(av->rot.begin[parent], o));
    av->scale.begin[joint] = {stretch, 1.0f, 1.0f};
}

// @001854b0  Two-bone IK of one arm.
//   fwd, right : body axes (the caller passes fwd = (0,0,1), right = (1,0,0) for the rest pose).
//                The avatar looks along +z, so side 0 (left) is at +right and side 1 (right) at -right.
//   side       : 0 = left, 1 = right
//   tracked    : bit 0 set = jointPos/jointRot hold the 26 OpenXR hand joints
void FUN_001854b0(Vec3 fwd, Vec3 right, MetaAvatar* av, int side, uint32_t tracked,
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
    if (!(tracked & 1)) {
        // No hand: let the arm hang beside the body.
        const AvatarJoint* b = av->joints.begin;
        float l1 = len(sub(b[lower].bindPos, b[upper].bindPos));
        float l2 = len(sub(b[hand].bindPos, b[lower].bindPos));
        Vec3 out = L ? right : mul(right, -1.0f);
        target = av->pos.begin[upper];
        target.x += fwd.x * 0.025f + out.x * 0.085f;
        target.y += fwd.y * 0.025f + out.y * 0.085f - (l1 + l2) * 0.92f;
        target.z += fwd.z * 0.025f + out.z * 0.085f;
        targetRot = av->rot.begin[hand];
    } else {
        target = jointPos[1];                       // wrist
        targetRot = mul(jointRot[1], fix);
    }

    // Lift the clavicle when the hand is high.
    {
        float a = clampf((target.y - av->pos.begin[clavicle].y + 0.05f) * 1.4f, 0.0f, 1.0f);
        if (a > 0.01f) {
            Vec3 axis = norm(cross(right, Vec3{0, 1, 0}));
            Quat q = axisAngle(axis, (L ? a : -a) * 0.14f);
            FUN_00186c3c(av->pos.begin[clavicle], mul(q, av->rot.begin[clavicle]), av, clavicle);
        }
    }

    const AvatarJoint* b = av->joints.begin;
    const Vec3 shoulder = av->pos.begin[upper];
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
    Quat rotU = av->rot.begin[upper];
    Vec3 boneDir = rotate(rotU, norm(bindOffset(av, upper, lower)));
    Quat q = mul(FUN_00186e00(boneDir, upDir), rotU);
    Vec3 poleP = sub(pole, mul(upDir, dot(pole, upDir)));
    if (len(poleP) > 0.001f) {
        poleP = norm(poleP);
        Vec3 axis = rotate(q, Vec3{0.0f, L ? -1.0f : 1.0f, 0.0f});
        axis = sub(axis, mul(upDir, dot(axis, upDir)));
        if (len(axis) > 0.05f) q = mul(FUN_00186e00(norm(axis), poleP), q);
    }
    FUN_00186c3c(shoulder, norm(q), av, upper);
    av->scale.begin[upper] = {stretch, 1.0f, 1.0f};
    for (int j : upperHelpers) placeHelper(av, upper, j, stretch);

    // Forearm: aim at the target.
    Vec3 foreDir = norm(sub(target, elbow));
    Quat rotL = av->rot.begin[lower];                // already moved with the upper arm
    boneDir = rotate(rotL, norm(bindOffset(av, lower, hand)));
    q = norm(mul(FUN_00186e00(boneDir, foreDir), rotL));
    FUN_00186c3c(elbow, q, av, lower);
    av->scale.begin[lower]       = {stretch, 1.0f, 1.0f};
    av->scale.begin[lowerHelper] = {stretch, 1.0f, 1.0f};

    // Twist of the wrist about the forearm, spread over the three roll joints.
    Quat handNow = mul(av->rot.begin[lower], b[hand].localRot);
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
        av->rot.begin[roll[i]] = norm(mul(axisAngle(foreDir, angle * kTwistShare[i]), av->rot.begin[lower]));
    }

    FUN_00186c3c(target, norm(targetRot), av, hand);

    if (tracked & 1) {
        const auto& map = L ? kFingerMapLeft : kFingerMapRight;
        for (int i = 0; i < 19; ++i) {
            av->pos.begin[map[i][0]] = jointPos[map[i][1]];
            av->rot.begin[map[i][0]] = norm(mul(jointRot[map[i][1]], fix));
        }
    }
}

// @00184ef8  Bind pose, body width from the settings, both arms hanging, then upload of the skinning matrices.
void FUN_00184ef8(MetaAvatar* av) {
    if (av->jointCount <= 65) return;
    av->blink = 0.0f;
    for (int j = 0; j < av->jointCount; ++j) {
        av->scale.begin[j] = {1.0f, 1.0f, 1.0f};
        const AvatarJoint& b = av->joints.begin[j];
        if (b.parent < 0) {
            av->pos.begin[j] = b.localPos;
            av->rot.begin[j] = b.localRot;
        } else {
            av->pos.begin[j] = add(av->pos.begin[b.parent], rotate(av->rot.begin[b.parent], b.localPos));
            av->rot.begin[j] = mul(av->rot.begin[b.parent], b.localRot);
        }
    }

    // Body width. Joints 1..5 get the same scale, the clavicles (6 and 59) half of it along x.
    float w = g_001c0cf0;
    if (w <= 0.1f) w = 1.0f;
    w = clampf(w, 0.84f, 1.18f);
    const float e = w - 1.0f;
    const Vec3 s{w, 1.0f + 0.25f * e, 1.0f + 0.65f * e};        // @0010e870
    for (int j = 5; j >= 1; --j) av->scale.begin[j] = s;
    av->scale.begin[6]  = {e * 0.5f + 1.0f, 1.0f, 1.0f};
    av->scale.begin[59] = av->scale.begin[6];

    FUN_001854b0({0, 0, 1}, {1, 0, 0}, av, 0, 0, nullptr, nullptr);   // the original passes uninitialised stack arrays
    FUN_001854b0({0, 0, 1}, {1, 0, 0}, av, 1, 0, nullptr, nullptr);

    // skin = translate(pos) * rotate(rot) * scale(scale) * inverseBind, at most 144 joints
    for (int j = 0; j < av->jointCount && j < 144; ++j) {
        const Quat r = av->rot.begin[j];
        const Vec3 sc = av->scale.begin[j], p = av->pos.begin[j];
        const float c0[3] = {sc.x * (1 - 2 * (r.y * r.y + r.z * r.z)), sc.x * 2 * (r.x * r.y + r.z * r.w), sc.x * 2 * (r.x * r.z - r.y * r.w)};
        const float c1[3] = {sc.y * 2 * (r.x * r.y - r.z * r.w), sc.y * (1 - 2 * (r.x * r.x + r.z * r.z)), sc.y * 2 * (r.y * r.z + r.x * r.w)};
        const float c2[3] = {sc.z * 2 * (r.x * r.z + r.y * r.w), sc.z * 2 * (r.y * r.z - r.x * r.w), sc.z * (1 - 2 * (r.x * r.x + r.y * r.y))};
        const float c3[3] = {p.x, p.y, p.z};
        const float* ib = av->joints.begin[j].inverseBind;
        float* o = av->skin.begin[j].m;
        for (int c = 0; c < 4; ++c) {
            for (int k = 0; k < 3; ++k)
                o[c * 4 + k] = ib[c * 4] * c0[k] + ib[c * 4 + 1] * c1[k] + ib[c * 4 + 2] * c2[k] + ib[c * 4 + 3] * c3[k];
            o[c * 4 + 3] = ib[c * 4 + 3];
        }
    }
    glBindBuffer(GL_UNIFORM_BUFFER, av->jointUbo);
    glBufferSubData(GL_UNIFORM_BUFFER, 0, (GLsizeiptr)av->jointCount * 64, av->skin.begin);
    glBindBuffer(GL_UNIFORM_BUFFER, 0);
}

// @00187014  Free the GL objects of the avatar and mark it as not loaded.
void FUN_00187014(MetaAvatar* av) {
    if (av->vao)  glDeleteVertexArrays(1, &av->vao);
    if (av->vbo)  glDeleteBuffers(1, &av->vbo);
    if (av->ibo1) glDeleteBuffers(1, &av->ibo1);
    if (av->ibo0) glDeleteBuffers(1, &av->ibo0);
    if (av->tex0) glDeleteTextures(1, &av->tex0);
    if (av->tex1) glDeleteTextures(1, &av->tex1);
    if (av->tex2) glDeleteTextures(1, &av->tex2);
    av->vao = av->vbo = av->ibo1 = av->ibo0 = 0;     // jointUbo (+14) is kept
    av->tex0 = av->tex1 = av->tex2 = 0;
    av->vertexCount = av->indexCount1 = av->indexCount0 = av->jointCount = 0;
    av->loadedIndex = -1;
}
