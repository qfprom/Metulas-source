// @00156c3c  One frame of the phone / tablet / VR box renderer (no OpenXR). Called by android_main when g_001c0d58 is false.
// The headset version of this function is 0014a984 (../part3/0014a984_frame_headset.cpp).
// Order, conditions and constants follow the binary. The vector code of the compiler is folded back into rotate(), mul()
// and friends. Parts that exist only for SteamVR or Rift Core 2.0 are marked LEFT OUT. Not compiled, not run.
#include "part1_common.h"
#include "part1_startup.h"

struct PhoneHand {                     // 0x110, see 0013f804_jni_phone.cpp
    uint8_t seen, flag, pad[2];
    Vec3  origin;                      // +04 position in head space (fields a, b, c of 0013f804)
    float pinch;                       // +10 pinch strength (field d of 0013f804)
    Vec3  points[21];                  // +14 landmarks relative to origin, MediaPipe order (0 wrist, 4 thumb tip, 8 index tip, 17..20 little finger)
};
struct WindowHit {                     // 0x2c bytes, filled by 00182620
    int32_t window;                    // +00 -1 = none
    float   distance;                  // +04
    float   u, v;                      // +08 place on the window, 0..0.99805
    Vec3    point;                     // +10
    Quat    rot;                       // +1c orientation of the surface at the hit point, result of 00182bbc; {0, 0, 0, 1} without a hit
};                                     // part3/00189dfc writes the last 16 bytes as f1c[3] and f28: the same quaternion, x y z and w
struct PointerDraw {                   // see part2/0017eff0
    uint8_t active; Vec3 start, end; uint8_t hit, pressed; Quat surface; float press, cursorAlpha; uint8_t direct; float nearness;
};
struct ScreenRayCtx { const float* tanX; const float* tanY; const Quat* head; };
struct EyeCtx;                         // 18 pointers, see part3/0018a3a0_phone_eye_pass.cpp; order repeated at the end

// Phone values, block g_001c0d64.. behind the mutex g_001c1094; declared and described in 0013f804_jni_phone.cpp.
extern std::mutex g_001c1094;
extern bool  g_001c0d64, g_001c0d65, g_001c0d84, g_001c0d85, g_001c0d86, g_001c0d87, g_001c0d90, g_001c0c31;
extern float g_001c0d68, g_001c0d6c, g_001c0d70, g_001c0d74, g_001c0d78, g_001c0d7c, g_001c0d80, g_001c0d88, g_001c0d98, g_001c0d9c;
extern int32_t g_001c0d8c;             // external texture of the phone camera, 0 = none
extern PhoneHand g_001c0df8[2];
extern bool  g_001c1018, g_001c1019, g_001c101a, g_001c101c, g_001c101d, g_001c101e, g_001c101f, g_001c1020, g_001c1021, g_001c1022, g_001c1040[7];
extern float g_001c1024, g_001c1028, g_001c102c, g_001c1030, g_001c1034, g_001c1038, g_001c103c, g_001c104c, g_001c1050, g_001c1070;
// VR box eye targets
extern GLuint g_001c0dd8, g_001c0ddc, g_001c0de0, g_001c0de4, g_001c0de8, g_001c0dec;   // colour L R, framebuffer L R, depth L R
extern int   g_001c0df0, g_001c0df4;   // their size
// Click by looking
extern double  g_001c1078;             // time the look began to rest (ms)
extern int32_t g_001c1080;             // panel it rests on, -1 none
extern float   g_001c1084, g_001c1088; // pixel where it rests
extern float   g_001c108c;             // progress 0..1
extern bool    g_001c1090;             // the click of this rest was sent
extern int     g_001ce37c;             // frames for which the trigger is still held by that click

extern double g_001ce4e0;              // time of the last frame (ms), 0 = first
extern double g_001c0c58;              // application time (s); set to 0 when an environment was loaded
extern bool   g_001cdf84[2];           // aim direction of the hand is smoothed already
extern bool   g_001cdf86[2];           // aim position of the hand is smoothed already
extern Vec3   g_001ce5a0[2], g_001bbd2c[2];     // smoothed aim position, smoothed aim direction
extern bool   g_001cdf7c;              // menu gesture is held
extern bool   g_001cdf60, g_001cdf64;  // left, right hand pinched in the last frame
extern float  g_001ce208, g_001ce20c, g_001ce210;   // place of the user in the environment (walking, teleport)
extern float  g_001bbd8c[8];           // height of the bar below panel i in pixels; only 2, 4 and 5 are used
extern bool   g_001ce4e8[8];           // panel i has its extra part r[2]
extern int    g_001bbc74;              // theme number of the last frame, -1 first
extern float  g_001bbc70;              // frame[24] of the last frame, < 0 first
extern float  g_001ce374, g_001ce378;  // last recentre counter frame[5]; last resize counter frame[19]
extern bool   g_001cdf68, g_001cdf6c, g_001cdf70;   // panel 2, 4, 5 was open
extern int    g_001bbc78;              // environment that failed to load, -1 none
extern int    g_001bbc7c;              // panel that is being dragged, -1 none
extern float  g_001bbc80;              // distance of the grab point from the hand
extern Vec3   g_001ce380;              // grab point in panel axes, divided by the panel scale
extern int    g_001bbc84;              // panel of the press point, -1 none
extern float  g_001ce38c, g_001ce390;  // press point in pixels
extern float  g_001ce224;              // smoothed press 0..1
extern float  g_001ce288;              // black blink after a teleport, 1..0
extern bool   g_001cdf41, g_001cdf44, g_001cdf48;   // arc shown, target valid, arc long enough
extern Vec3   g_001ce4fc, g_001bbcc0;  // target without user offset, floor normal there
extern float  g_001ce28c;              // floor height there
extern Vec3   g_001cf200[28];  extern float g_001ce824[28];   // arc points, arc length at each
extern bool   g_001cdf74;              // finger scrolled in the last frame
extern int    g_001ce394;  extern bool g_001cdf4d, g_001cdf78;   // start scene: last step, "entity01" was loaded, scene was placed
extern float  g_001ce294;              // eased frame[45]
extern float  g_001ce29c, g_001ce2a0, g_001ce2a4;   // place (x, z) and yaw of the start scene
extern Environment g_001cf508;         // model "entity01"
extern uint8_t g_001cea28[];           // MetaAvatar
extern uint8_t g_001c111c[];           // windows of 0016f230, stride 0xcc: [0] panel number + 1 (<1 none), [+0x30] source rectangle
extern float  g_001c1108, g_001c110c;  // size that u, v are multiplied with for windows without a panel; starts as 1, 1
extern Vec3   g_001bbd50;  extern Quat g_001bbd5c;   // eye and head for 00167ca8
extern jmethodID g_001bc030, g_001bc038, g_001bc040, g_001bc098, g_001bc100, g_001bc130;
//               frame       pointer     menuButton  solidRects  onMirrorEvent onPhonePtTick
extern jfloatArray g_001bc1c0;         // float[16]
extern GLuint g_001ce050;  extern GLint g_001ce054, g_001ce058, g_001ce05c, g_001ce060, g_001ce064;
extern GLuint g_001ce08c;              // full quad, 6 vertices

// functions of other parts
Quat fn_001811a0();                                              // head rotation from sensor, yaw and pitch
Quat FUN_00189dfc(float u, float v, const ScreenRayCtx*);        // screen point to rotation
void FUN_00189f9c(Vec3 o, Vec3 d, WindowHit**, int* panel, float* x, float* y, Vec3* hit, float* angle, int controller);
bool fn_0016726c(Vec3 o, Vec3 d, const Panel*, float* dist, float* x, float* y, Vec3* hit, float* angle);
void fn_001660bc(float usedW, float usedH, unsigned panel);                                // visible size and metres from the solid rectangles
bool fn_001662e4(XrTime ns);                                     // recentre, see part2/0016133c
void fn_0016595c(float dt);                                      // hand model and controller hands
void fn_00165bb0(float dt);                                      // smoothed buttons of the controller model
void fn_0016668c(unsigned env);                                  // picture of an environment for the menu
bool fn_001690d4(float dt, float x, float y, float z, uint8_t headValid, int hand, bool uiBusy, bool controllers);   // guardian
void fn_0016c65c();                                              // pixel uploads of the panels
void fn_0016f230();                                              // windows
void fn_00170cdc(float dt); void fn_00171028(); struct MetaAvatar; bool fn_00171634(MetaAvatar* avatar, unsigned id);
void fn_00172070(Vec3 eye, Quat head, float dt, MetaAvatar* avatar, int step, bool first);
void fn_0018a3a0(Vec3 eye, Quat rot, const EyeCtx*);             // draws the scene for one eye

static inline float ease(float rate, float dt) { return 1.0f - expf(-rate * dt); }
static inline Vec3 normalizeOr0(Vec3 v) { float l = length(v); return l > 1e-6f ? v * (1.0f / l) : v; }
static inline Quat lookRotation(float yaw, float pitch) { return mul(aboutY(yaw), aboutX(pitch)); }
static inline bool used(const Rect& r) { return r.x0 < r.x1; }
static inline int  menuNumber() {                                // theme as one number, to notice a change
    uint32_t b = themeBits(); return ((b >> 12) & 0x1e) | ((b >> 4) & 1) | ((b & F_STEAM) >> 12);
}
static const int8_t kBoneParent[26] = {1, -1, 1, 2, 3, 4, 1, 6, 7, 8, 9, 1, 11, 12, 13, 14, 1, 16, 17, 18, 19, 1, 21, 22, 23, 24};      // @00123284
static const int8_t kBoneChild[26]  = {12, 12, 3, 4, 5, -1, 7, 8, 9, 10, -1, 12, 13, 14, 15, -1, 17, 18, 19, 20, -1, 22, 23, 24, 25, -1};   // @0012321c

// ------------------------------------------------------------------------------------------------ camera hands
// Columns of the rotation matrix of q (inlined everywhere in the original).
static void axes(Quat q, Vec3& x, Vec3& y, Vec3& z) {
    x = {1 - 2 * (q.y * q.y + q.z * q.z), 2 * (q.x * q.y + q.z * q.w), 2 * (q.x * q.z - q.y * q.w)};
    y = {2 * (q.x * q.y - q.z * q.w), 1 - 2 * (q.x * q.x + q.z * q.z), 2 * (q.y * q.z + q.x * q.w)};
    z = {2 * (q.x * q.z + q.y * q.w), 2 * (q.y * q.z - q.x * q.w), 1 - 2 * (q.x * q.x + q.y * q.y)};
}

// Simple hand: T(p) * R(q) * invBind, column major.
static Mat4 jointTimesInvBind(Quat q, Vec3 p, const Mat4& b) {
    Vec3 x, y, z; axes(q, x, y, z);
    Mat4 r;
    for (int c = 0; c < 4; c++) {
        const float* v = b.m + c * 4;
        r.m[c * 4 + 0] = x.x * v[0] + y.x * v[1] + z.x * v[2] + p.x * v[3];
        r.m[c * 4 + 1] = x.y * v[0] + y.y * v[1] + z.y * v[2] + p.y * v[3];
        r.m[c * 4 + 2] = x.z * v[0] + y.z * v[1] + z.z * v[2] + p.z * v[3];
        r.m[c * 4 + 3] = v[3];
    }
    return r;
}

// Hand of the file: T(p) * R(q) * S(s) * T(-rest). The rest pose of this mesh has no joint rotations, so invBind is not used.
static Mat4 boneSkin(Quat q, Vec3 p, Vec3 rest, float s) {
    Vec3 x, y, z; axes(q, x, y, z);
    const Vec3 t = p - rotate(q, rest * s);
    return {{x.x * s, x.y * s, x.z * s, 0,
             y.x * s, y.y * s, y.z * s, 0,
             z.x * s, z.y * s, z.z * s, 0,
             t.x, t.y, t.z, 1}};
}

// Rotation that turns the axes ra, rb, rc into a, b, c: matrix a * ra^T + b * rb^T + c * rc^T, then to a quaternion.
static Quat rotationBetween(Vec3 a, Vec3 b, Vec3 c, Vec3 ra, Vec3 rb, Vec3 rc) {
    const float m00 = a.x * ra.x + b.x * rb.x + c.x * rc.x, m01 = a.x * ra.y + b.x * rb.y + c.x * rc.y, m02 = a.x * ra.z + b.x * rb.z + c.x * rc.z;
    const float m10 = a.y * ra.x + b.y * rb.x + c.y * rc.x, m11 = a.y * ra.y + b.y * rb.y + c.y * rc.y, m12 = a.y * ra.z + b.y * rb.z + c.y * rc.z;
    const float m20 = a.z * ra.x + b.z * rb.x + c.z * rc.x, m21 = a.z * ra.y + b.z * rb.y + c.z * rc.y, m22 = a.z * ra.z + b.z * rb.z + c.z * rc.z;
    const float trace = m00 + m11 + m22;
    Quat q;
    if (trace > 0.0f) {
        const float s = 2.0f * std::sqrt(trace + 1.0f);
        q = {(m21 - m12) / s, (m02 - m20) / s, (m10 - m01) / s, s * 0.25f};
    } else if (m00 > m11 && m00 > m22) {
        const float s = 2.0f * std::sqrt(std::fmax(m00 + 1.0f - m11 - m22, 1e-6f));
        q = {s * 0.25f, (m10 + m01) / s, (m20 + m02) / s, (m21 - m12) / s};
    } else if (m11 > m22) {
        const float s = 2.0f * std::sqrt(std::fmax(m11 + 1.0f - m00 - m22, 1e-6f));
        q = {(m10 + m01) / s, s * 0.25f, (m21 + m12) / s, (m02 - m20) / s};
    } else {
        const float s = 2.0f * std::sqrt(std::fmax(m22 + 1.0f - m00 - m11, 1e-6f));
        q = {(m20 + m02) / s, (m21 + m12) / s, s * 0.25f, (m10 - m01) / s};
    }
    const float l = std::sqrt(q.x * q.x + q.y * q.y + q.z * q.z + q.w * q.w);
    if (l <= 1e-6f) return {0, 0, 0, 1};
    return {q.x / l, q.y / l, q.z / l, q.w / l};
}

// Inlined in the original. Fills g_001c30f8[h] from the 21 landmarks. Returns false when the hand is not seen.
static bool updateCameraHand(int h, const PhoneHand& in, Quat head, Vec3 eye, float dt) {
    HandModel& hm = g_001c30f8[h];
    uint8_t* raw = reinterpret_cast<uint8_t*>(&hm);
    bool&  realMesh = (bool&)raw[0x1278];  bool& tracked = (bool&)raw[0x127a];  bool& aimValid = (bool&)raw[0x127b];
    bool&  pinching = (bool&)raw[0x127c];  bool& menu = (bool&)raw[0x127d];     // +127e fromController is cleared too
    Vec3&  pinchPoint = (Vec3&)raw[0x1290]; float& pinch = (float&)raw[0x129c];
    Vec3&  aimPos = (Vec3&)raw[0x12a0];     Quat& aimRot = (Quat&)raw[0x12ac];
    const Vec3* restPos = (const Vec3*)(raw + 0xff0);            // joint positions of the model at rest
    const Vec3* restDir = (const Vec3*)(raw + 0x1128);           // bone direction of each joint at rest
    const Vec3  restFwd = (Vec3&)raw[0x1260], restSide = (Vec3&)raw[0x126c];

    pinch = 0; tracked = aimValid = pinching = menu = false; raw[0x127e] = 0;
    if (!in.seen) { if (h == 0) g_001cdf7c = false; g_001cdf84[h] = false; return false; }
    tracked = true;

    // Landmarks to room space, then to the 26 OpenXR joints.
    const Vec3 base = eye + rotate(head, in.origin);
    Vec3 p[21]; for (int i = 0; i < 21; i++) p[i] = base + rotate(head, in.points[i]);
    auto mix = [](Vec3 a, Vec3 b, float t) { return a + (b - a) * t; };
    Vec3 j[26];
    j[0] = (p[0] + p[9]) * 0.5f;                                 // palm
    j[1] = p[0];                                                 // wrist
    for (int i = 0; i < 4; i++) j[2 + i] = p[1 + i];             // thumb
    for (int f = 0; f < 4; f++) {                                // index, middle, ring, little finger
        const int lm = 5 + f * 4, jt = 6 + f * 5;
        j[jt] = mix(p[0], p[lm], 0.42f);                         // metacarpal: not in the landmarks
        for (int i = 0; i < 4; i++) j[jt + 1 + i] = p[lm + i];
    }
    pinch = clampf(in.pinch, 0, 1);
    pinching = pinch > 0.62f;

    // Axes of the palm: along the hand, across it (little finger to index finger), and the normal.
    const Vec3 along = p[9] - p[0];  const float palmLen = length(along);
    const Vec3 fwd = normalizeOr0(along);
    Vec3 side = p[5] - p[17];  side = normalizeOr0(side - fwd * dot(side, fwd));
    const Vec3 normal = normalizeOr0(cross(fwd, side));

    if (!realMesh) {
        // Simple built-in hand: every joint gets the head rotation.
        for (int i = 0; i < 26; i++) {
            hm.jointPos[i] = j[i]; hm.jointRot[i] = head;
            hm.skin[i] = jointTimesInvBind(head, j[i], hm.invBind[i]);
        }
    } else {
        // Mesh of the file: turn the bones of the rest pose along the measured directions, keep the bone lengths.
        Quat palm = head;
        if (length(fwd) > 0.5f && length(side) > 0.5f) {
            const Vec3 rf = normalizeOr0(restFwd), rs = normalizeOr0(restSide - rf * dot(restSide, rf)), rn = normalizeOr0(cross(rf, rs));
            palm = rotationBetween(side, fwd, normal, rs, rf, rn);
        }
        float scale = 1.0f;
        const float restLen = length(restPos[12] - restPos[1]);
        if (palmLen > 0.03f && restLen > 0.02f) scale = clampf(palmLen / restLen, 0.8f, 1.18f);

        Vec3 pos[26]; Quat* rot = hm.jointRot;
        rot[0] = rot[1] = palm;
        pos[1] = j[1];
        pos[0] = j[1] + rotate(palm, (restPos[0] - restPos[1]) * scale);
        for (int i = 2; i < 26; i++) {
            const int par = kBoneParent[i];
            const Quat pr = rot[par];
            pos[i] = pos[par] + rotate(pr, (restPos[i] - restPos[par]) * scale);
            rot[i] = pr;
            if ((0x1ef7bdfu >> i) & 1) {                         // not a finger tip
                const Vec3 d = j[kBoneChild[i]] - j[i];
                const Vec3 r0 = rotate(pr, restDir[i]);
                if (length(d) > 1e-4f) {
                    // shortest rotation from r0 to d: none for cos > 0.9999; half a turn about an axis at right angles
                    // for cos < -0.9999 (taken from x, or from y when |r0.x| >= 0.8)
                    const Vec3 a = normalizeOr0(r0), b = normalizeOr0(d);
                    Quat q{0, 0, 0, 1};
                    const float c = dot(a, b);
                    if (c < -0.9999f) { Vec3 ax = normalizeOr0(cross(a, std::fabs(a.x) < 0.8f ? Vec3{1, 0, 0} : Vec3{0, 1, 0})); q = {ax.x, ax.y, ax.z, 0}; }
                    else if (c <= 0.9999f) { float s = std::sqrt(2.0f * (c + 1.0f)); Vec3 v = cross(a, b) * (1.0f / s); q = {v.x, v.y, v.z, s * 0.5f}; }
                    rot[i] = mul(q, pr);
                }
            }
        }
        for (int i = 0; i < 26; i++) { hm.jointPos[i] = pos[i]; hm.skin[i] = boneSkin(rot[i], pos[i], restPos[i], scale); }
    }

    // Menu gesture, left hand only: palm to the face and pinch. One call per gesture.
    if (h == 0) {
        bool now = false;
        if (dot(normal, normalizeOr0(eye - hm.jointPos[0])) > 0.56f && pinching) {
            now = true;
            if (!g_001cdf7c && g_001bc040) fn_00145a18_callVoid(g_001bc018, g_001bc020, g_001bc040);   // menuButton()
        }
        g_001cdf7c = menu = now;
    }

    // Aim: from the palm, direction from the shoulder through the palm. Both are smoothed, slower during a pinch.
    Vec3& sp = g_001ce5a0[h];
    const Vec3 palmPos = hm.jointPos[0];
    if (!g_001cdf86[h] || !g_001cdf84[h]) { g_001cdf86[h] = true; sp = palmPos; }
    else sp = sp + (palmPos - sp) * ease(pinching ? 8.0f : 16.0f, dt);
    aimValid = true;
    aimPos = sp;
    pinchPoint = (hm.jointPos[5] + hm.jointPos[10]) * 0.5f;      // thumb tip, index tip
    const Vec3 shoulder = eye + rotate(head, Vec3{h == 0 ? -0.16f : 0.16f, -0.18f, 0.16f});
    Vec3 dir = sp - shoulder;
    if (length(dir) > 1e-6f) dir = normalizeOr0(dir);
    Vec3& sd = g_001bbd2c[h];
    if (!g_001cdf84[h]) { g_001cdf84[h] = true; sd = dir; }
    else { dir = normalizeOr0(sd + (dir - sd) * ease(pinching ? 7.0f : 15.0f, dt)); sd = dir; }
    const float yaw = atan2f(-dir.x, -dir.z);
    const float pitch = clampf(asinf(clampf(dir.y, -0.98f, 0.98f)), -0.85f, 0.85f);
    aimRot = lookRotation(yaw, pitch);
    return true;
}

// Hand to controller. Inlined twice in the original (left and right).
static bool handToController(int h, bool& pinchedBefore) {
    Controller& c = g_001c0610[h];
    uint8_t* hr = reinterpret_cast<uint8_t*>(&g_001c30f8[h]);  uint8_t* cr = reinterpret_cast<uint8_t*>(&c);
    // cleared first: aimValid, active, trigger, sticks, squeeze, +64..+93, gripValid
    if (!hr[0x127a]) { pinchedBefore = false; return false; }
    if (!hr[0x127b]) return false;
    const bool pinching = hr[0x127c] != 0;
    c.aimValid = c.active = 1; c.gripValid = 1;
    c.aimPos = c.gripPos = (Vec3&)hr[0x12a0];
    c.aimRot = c.gripRot = (Quat&)hr[0x12ac];
    c.trigger = pinching ? 1.0f : std::fmin((float&)hr[0x129c], 0.55f);
    // closed middle, ring and little finger = squeeze
    const Vec3* jp = g_001c30f8[h].jointPos;
    const float mean = (length(jp[15] - jp[0]) + length(jp[20] - jp[0]) + length(jp[25] - jp[0])) / 3.0f;
    c.squeeze = clampf((0.095f - mean) / 0.036f, 0, 1);
    (float&)cr[0x78] = c.trigger; (float&)cr[0x7c] = c.squeeze;  // values for the controller model
    (float&)cr[0x8c] = c.trigger > 0.08f ? 1.0f : 0.0f;          // finger rests on the trigger
    pinchedBefore = pinching;
    return true;
}

// ------------------------------------------------------------------------------------------------ dragging
static void startDrag(int panel, Vec3 from, Vec3 hit) {          // inlined twice
    const Panel& p = g_001c0830[panel];
    g_001bbc7c = panel;
    g_001bbc80 = std::fmax(length(hit - from), 0.65f);
    g_001ce380 = rotate(conj(p.rot), hit - p.pos) * (1.0f / std::fmax(p.scale, 0.01f));
}

// ------------------------------------------------------------------------------------------------ teleport arc
// Steps of 0.042 s, gravity 9.8, start speed 8.8 .. 13.6 m/s. Everything in user space; the environment lies g_001ce208.. away.
static void updateTeleportArc(Vec3 p, Vec3 dir) {
    const Vec3 off{g_001ce208, g_001ce20c, g_001ce210};
    const float v = std::fmax(dir.y, 0.0f) * 4.8f + 8.8f;
    float vy = dir.y * v;
    Vec3 pts[50]; pts[0] = p; int n = 1;
    for (; n != 50; n++) {
        const Vec3 q = p + Vec3{dir.x * v * 0.042f, vy * 0.042f - 0.0086436f, dir.z * v * 0.042f};
        const Vec3 a = p + off, b = q + off;
        float tw = 2.0f, tf = 2.0f; Vec3 hw{}, nw{0, 1, 0}, hf{}, nf{0, 1, 0};
        const bool wall = fn_00137af0_hitWall(a, b, &g_001cf380, &tw, &hw, &nw);
        bool floor = false;
        if (g_001cf380.floors.empty()) {                         // no walk mesh: plane y = 0, up to 18 m from the centre
            if (b.y <= 0.0f && a.y > 0.0f) {
                tf = a.y / std::fmax(a.y - b.y, 1e-4f);
                hf = {a.x + tf * (b.x - a.x), 0, a.z + tf * (b.z - a.z)};
                floor = hypotf(hf.x, hf.z) <= 18.0f;
            }
        } else if (b.y <= a.y + 0.02f) floor = fn_001377fc_hitFloor(a, b, &g_001cf380, &tf, &hf, &nf);

        if (floor && (!wall || tf <= tw)) {
            g_001ce4fc = hf - off; g_001ce28c = hf.y; g_001bbcc0 = nf;
            g_001cdf44 = std::fabs(hf.y - off.y) <= 2.4f && hypotf(hf.x, hf.z) <= 28.0f;   // not too high, not too far out
            pts[n++] = g_001ce4fc; goto done;
        }
        if (wall)        { g_001ce4fc = hw - off; g_001bbcc0 = nw; g_001cdf44 = false; pts[n++] = g_001ce4fc; goto done; }
        if (b.y < -2.2f) { g_001ce4fc = q; g_001cdf44 = false; pts[n++] = q; goto done; }
        pts[n] = q; vy -= 0.4116f; p = q;
    }
    g_001ce4fc = pts[49]; g_001cdf44 = false;
done:
    // 28 points at equal distances along the line
    float len[50] = {0};
    for (int i = 1; i < n; i++) len[i] = len[i - 1] + length(pts[i] - pts[i - 1]);
    const float total = len[n - 1];
    g_001cdf48 = total > 0.05f;
    if (!g_001cdf48) return;
    for (int k = 0, i = 0; k < 28; k++) {
        const float s = total * k / 27.0f;
        while (i + 1 < n - 1 && len[i + 1] < s) i++;
        const float t = clampf((s - len[i]) / std::fmax(len[i + 1] - len[i], 1e-5f), 0, 1);
        g_001cf200[k] = pts[i] + (pts[i + 1] - pts[i]) * t;
        g_001ce824[k] = s;
    }
}

// ------------------------------------------------------------------------------------------------ VR box targets
static void makeBoxTarget(GLuint& tex, GLuint& fbo, GLuint& depth, int w, int h) {
    if (fbo) glDeleteFramebuffers(1, &fbo);
    if (tex) glDeleteTextures(1, &tex);
    if (depth) glDeleteRenderbuffers(1, &depth);
    glGenTextures(1, &tex); glBindTexture(GL_TEXTURE_2D, tex);
    glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, w, h, 0, GL_RGBA, GL_UNSIGNED_BYTE, nullptr);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR); glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE); glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
    glGenRenderbuffers(1, &depth); glBindRenderbuffer(GL_RENDERBUFFER, depth);
    glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT24, w, h);
    glGenFramebuffers(1, &fbo); glBindFramebuffer(GL_FRAMEBUFFER, fbo);
    glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, tex, 0);
    glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, depth);
    if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {   // second try with 16 bit depth
        glBindRenderbuffer(GL_RENDERBUFFER, depth); glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT16, w, h);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, depth);
    }
}

static void clearUserMoves() { for (UserPose& u : g_001cee38) u.moved = 0; }

static void easeAlpha(int panel, float target, float rate, float dt) {
    float& a = g_001c0830[panel].alpha;
    a = std::fabs(target - a) < 0.003f ? target : a + ease(rate, dt) * (target - a);
}

// Panel 0 hangs 2 m in front of the head.
static void placePanel0(Vec3 eye, Quat head) {
    Panel& p = g_001c0830[0];
    p.pos = p.toPos = eye + rotate(head, Vec3{0, 0, -2.0f});
    p.rot = p.toRot = head;
    p.scale = p.toScale = 1.0f;
    g_001c0c30 = true;
}

// @00156c3c
void fn_00156c3c_framePhone() {
    const float* F = g_001c0c60;                                 // result of Java frame(), slots in INDEX.md
    // ---------------------------------------------------------------- 1. surface
    if (!g_001c03e8 || !g_001c03f8) return;
    if (!g_001c0400 || (g_001c0408 && g_001bc010)) {             // no surface yet, or only the pbuffer
        if (!g_001bc010 || !g_001bc010->window) return;
        if (!fn_0015f110_createWindowSurface(g_001bc010->window) || !g_001c0400) return;
    }
    if (g_001c0408) return;
    if (eglGetCurrentContext() != g_001c03f8 || eglGetCurrentSurface(EGL_DRAW) != g_001c0400)
        if (!eglMakeCurrent(g_001c03e8, g_001c0400, g_001c0400, g_001c03f8)) return;
    eglQuerySurface(g_001c03e8, g_001c0400, EGL_WIDTH, &g_001c0d5c);
    eglQuerySurface(g_001c03e8, g_001c0400, EGL_HEIGHT, &g_001c0d60);
    if (g_001bc010 && g_001bc010->window) {
        const int w = ANativeWindow_getWidth(g_001bc010->window), h = ANativeWindow_getHeight(g_001bc010->window);
        if (w > 0 && h > 0 && (w != g_001c0d5c || h != g_001c0d60)) fn_0015f110_createWindowSurface(g_001bc010->window);
    }
    if (g_001c0d5c < 1 || g_001c0d60 < 1) return;

    // ---------------------------------------------------------------- 2. time and phone input
    fn_0014a418_readHeadSensor();
    const double ms = nowMs();
    float dt = g_001ce4e0 <= 0.0 ? 0.016f : (float)((ms - g_001ce4e0) * 0.001);
    if (!(dt >= 0.001f && dt <= 0.1f)) dt = 0.016f;
    g_001c0c58 += dt;
    g_001ce4e0 = ms;

    g_001c1094.lock();
    float scroll = g_001c1070;                                   // -0.85..0.85
    const float touchX = g_001c104c, touchY = g_001c1050;
    const bool btnTriggerR = g_001c1040[0], btnTriggerL = g_001c1040[1], btnGripR = g_001c1040[2], btnGripL = g_001c1040[3],
               btnA = g_001c1040[4], btnB = g_001c1040[5], btnTeleport = g_001c1040[6];     // names from the use below
    float scrollButton = g_001c103c, lookX = g_001c1034, lookY = g_001c1038, moveX = g_001c102c, moveY = g_001c1030;
    const bool aimMode = g_001c1022, volumeKey = g_001c1021, touchKnown = g_001c101f, scrollEnded = g_001c101e, scrolling = g_001c101d;
    bool touchLooks = g_001c101a;
    const bool tap = g_001c1019, finger = g_001c1018, onScreenPad = g_001c0d90, standing = g_001c0d86, leftHanded = g_001c0d87;
    const bool box = g_001c0d64, gazeClick = g_001c0d65, cameraWanted = g_001c0d85;
    const float sens = g_001c0d88, ipd = g_001c0d68, distK = g_001c0d6c, distC = g_001c0d70, opt1 = g_001c0d74, shiftX = g_001c0d78, opt2 = g_001c0d7c;
    bool touchOnPanel = g_001c101c;
    g_001c1019 = false; g_001c101e = false; g_001c1070 = 0;      // taken
    g_001c1094.unlock();

    const float eyeY = (standing ? 1.55f : 1.18f) + F[27];
    const Vec3 eye{0, eyeY, 0};                                  // the user stands at x = z = 0; walking moves the environment
    Quat head = fn_001811a0();

    // ---------------------------------------------------------------- 3. hands seen by the phone camera
    PhoneHand hands[2];
    g_001c1094.lock(); const bool cameraHands = g_001c0d84; memcpy(hands, g_001c0df8, sizeof hands); g_001c1094.unlock();
    if (!cameraHands) {
        g_001cdf84[0] = g_001cdf84[1] = false; g_001cdf7c = false;
        // both hands: pinch = 0; tracked, aimValid, pinching, menuPressed, fromController = false
    } else for (int h = 0; h < 2; h++) updateCameraHand(h, hands[h], head, eye, dt);
    fn_0016595c(dt);
    const bool before[2] = {g_001cdf60, g_001cdf64};             // pinched in the last frame
    bool handsAim = handToController(0, g_001cdf60);
    handsAim |= handToController(1, g_001cdf64);

    // Hand that owns the pointer (g_001c0780: 0 left, 1 right, above = not chosen yet)
    if (handsAim) {
        const unsigned cur = g_001c0780 > 1 ? (leftHanded ? 0u : 1u) : g_001c0780, other = 1 - cur;
        auto st = [](unsigned h, int o) { return reinterpret_cast<uint8_t*>(&g_001c30f8[h])[o] != 0; };
        if (st(other, 0x127a) && ((st(other, 0x127c) && !before[other]) || !st(cur, 0x127a))) g_001c0780 = other;
    } else if (!btnTriggerR && btnTriggerL) g_001c0780 = 0;
    else if (btnTriggerR && !btnTriggerL)   g_001c0780 = 1;
    else if (g_001c0780 > 1)                g_001c0780 = leftHanded ? 0 : 1;

    // ---------------------------------------------------------------- 4. look stick and walking
    if (std::fabs(lookX) > 0.06f || std::fabs(lookY) > 0.06f) {
        if (!onScreenPad || box || !aimMode || handsAim) {       // turns the head
            g_001c0d9c = clampf(g_001c0d9c + sens * dt * lookY * 1.55f, -1.2f, 1.2f);
            g_001c0d98 += sens * dt * lookX * -2.15f;
        } else {                                                 // aims the controller; what goes past the edge turns the head
            const float a = g_001c1024 + dt * lookX * -1.45f;
            g_001c1024 = clampf(a, -0.58f, 0.58f);
            g_001c0d98 += (a - g_001c1024) * 0.85f;
            g_001c1028 = clampf(g_001c1028 + dt * lookY * 1.15f, -0.52f, 0.48f);
        }
        head = fn_001811a0();
    }
    if (std::fabs(moveX) > 0.08f || std::fabs(moveY) > 0.08f) {
        Vec3 f = rotate(head, Vec3{0, 0, -1}); f.y = 0; f = normalizeOr0(f);
        if (length(f) < 0.01f) f = {0, 0, -1};
        const float fw = dt * moveY * 2.4f, sd = dt * moveX * 2.1f;                          // m/s
        const float nx = g_001ce208 + fw * f.x - sd * f.z, nz = g_001ce210 + fw * f.z + sd * f.x;
        if (hypotf(nx, nz) <= 26.0f) {
            float t = 2.0f; Vec3 hit{}, n{};
            if (!fn_00137af0_hitWall({g_001ce208, g_001ce20c + 0.85f, g_001ce210}, {nx, g_001ce20c + 0.85f, nz}, &g_001cf380, &t, &hit, &n)) {
                g_001ce208 = nx; g_001ce210 = nz; t = 2.0f;
                if (fn_001377fc_hitFloor({nx, g_001ce20c + 1.6f, nz}, {nx, g_001ce20c - 1.8f, nz}, &g_001cf380, &t, &hit, &n))
                    g_001ce20c += std::fmin(dt * 10.0f, 1.0f) * (hit.y - g_001ce20c);
            }
        }
    }

    // ---------------------------------------------------------------- 5. field of view
    const float w = box ? std::fmax((float)(g_001c0d5c / 2), 1.0f) : (float)g_001c0d5c, h = std::fmax((float)g_001c0d60, 1.0f);
    float tanY = tanf(box ? g_001c0d80 : 0.64f);                 // half angle; g_001c0d80 is read under the lock above
    if (!box && F[48] > 0.1f) tanY *= clampf(F[48], 0.5f, 1.5f);
    const float tanX = w / h * tanY;
    const float angR = atanf(tanX), angL = -angR, angU = atanf(tanY), angD = -angU;

    // ---------------------------------------------------------------- 6. where did the finger start?
    WindowHit win{-1, 1e9f, 0, 0, {0, 0, 0}, {0, 0, 0, 1}};
    WindowHit* winP = &win;
    const ScreenRayCtx ray{&tanX, &tanY, &head};
    if (!box && !handsAim && (tap || finger) && !touchKnown) {
        int panel = -1; float x, y, angle; Vec3 hit;
        FUN_00189f9c(eye, rotate(FUN_00189dfc(touchX, touchY, &ray), Vec3{0, 0, -1}), &winP, &panel, &x, &y, &hit, &angle, -1);
        std::lock_guard<std::mutex> l(g_001c1094);
        g_001c101f = true;
        touchOnPanel = g_001c101c = win.window >= 0 || panel >= 0;
        g_001c1020 = win.window >= 0 && *(int32_t*)(g_001c111c + win.window * 0xcc) == 0;    // moves the window itself
        if (!touchOnPanel) g_001c101a = finger;                  // empty space: the finger looks around
        else if (!finger && tap) g_001c101e = true;
        touchLooks = g_001c101a;
    }

    // ---------------------------------------------------------------- 7. Java: frame() and solidRects()
    JNIEnv* env = g_001bc018;
    const Vec3 d = rotate(head, Vec3{0, 0, -1});
    if (auto a = (jfloatArray)fn_0015eed8_callObject(env, g_001bc020, g_001bc030, (double)dt, (double)atan2f(-d.x, -d.z))) {
        const int n = env->GetArrayLength(a), c = n > 52 ? 53 : n;
        if (n > 0) env->GetFloatArrayRegion(a, 0, c, g_001c0c60);
        if (n < 53) memset(g_001c0c60 + (n < 0 ? 0 : n), 0, (53 - c) * sizeof(float));
        env->DeleteLocalRef(a);
    }
    if (auto a = (jfloatArray)fn_0015eed8_callObject(env, g_001bc020, g_001bc098)) {
        if (env->GetArrayLength(a) >= 0x90) {
            float r[0x90]; env->GetFloatArrayRegion(a, 0, 0x90, r);
            memcpy(g_001c01e0, r, 0x200);                        // 8 panels x 4 rectangles; the last 16 floats are the used width and height of each panel
            bool relayout = false;
            for (int i = 0; i < 8; i++) {
                fn_001660bc(r[0x80 + 2 * i], r[0x81 + 2 * i], i);
                if (i != 2 && i != 4 && i != 5) continue;
                float bar = 0;                                   // height of the bar below the window in pixels
                if (used(g_001c01e0[i].r[1])) {
                    const bool tall = g_001c0830[i].visH - g_001c01e0[i].r[0].y1 > 76.0f;
                    bar = (themeBits() & F_V57) ? (tall ? 96.0f : 64.0f) : (tall ? 160.0f : 64.0f);
                }
                const bool extra = used(g_001c01e0[i].r[2]);
                if (bar != g_001bbd8c[i] || extra != g_001ce4e8[i]) { g_001bbd8c[i] = bar; g_001ce4e8[i] = extra; relayout = true; }
            }
            if (relayout) fn_00160274_layoutWindows(false);
        }
        env->DeleteLocalRef(a);
    }

    // ---------------------------------------------------------------- 8. panels: visibility and the two that follow others
    Panel* P = g_001c0830;
    P[0].alpha = F[2];
    easeAlpha(1, F[3], 22, dt);  easeAlpha(2, F[4], 20, dt);  easeAlpha(3, F[7], 24, dt);  easeAlpha(4, F[11], 20, dt);
    easeAlpha(5, F[12], 20, dt); easeAlpha(6, F[25], 22, dt); easeAlpha(7, F[46], 22, dt);
    {   // strip 6 sits on the upper edge of the active panel
        const int a = P[2].alpha > 0.05f ? 2 : P[4].alpha > 0.05f ? 4 : P[5].alpha > 0.05f ? 5 : 1;
        const Panel& p = P[a];
        const float part = p.visH > 0 ? p.visH / p.pxH : 1.0f;
        // LEFT OUT: SteamVR, panel 2: x 0.114, gap 0.095
        const float gap = a == 1 ? 0.17f : 0.085f;
        P[6].scale = P[6].toScale = p.scale;
        P[6].rot = P[6].toRot = p.rot;
        P[6].pos = P[6].toPos = p.pos + rotate(p.rot, Vec3{0, (gap + part * p.heightM * 0.5f) * p.scale, 0.03f});
    }
    if (F[2] > 0.001f || !g_001c0c30) placePanel0(eye, head);

    // ---------------------------------------------------------------- 9. events that change the layout
    const int menu = menuNumber();
    if (g_001bbc74 >= 0 && menu != g_001bbc74 && g_001cdf03) fn_00147744_setAnchor(g_001ce158, g_001bbccc, g_001bbba4, false);
    g_001bbc74 = menu;
    // LEFT OUT: Rift (0x10000): fades g_001ce2bc (0.1 s) and g_001ce2e0 (0.05 s) from solid rectangles of panel 1, and
    //   g_001bbc64 = clamp(rect.x0 / 1440, 0.06, 0.94). Otherwise both fades are set to 0.
    const bool farChanged = g_001bbc70 >= 0.0f && F[24] != g_001bbc70;
    if (farChanged) { clearUserMoves(); if (g_001cdf03) fn_00147744_setAnchor(g_001ce158, g_001bbccc, g_001bbba4, false); }
    g_001bbc70 = F[24];
    if (F[5] != g_001ce374 || (farChanged && !g_001cdf03) || g_001c0c31) {                   // recentre
        g_001ce374 = F[5];
        clearUserMoves();
        g_001ce208 = g_001ce20c = g_001ce210 = 0;
        g_001c0c31 = !fn_001662e4((XrTime)(ms * 1e6));                            // tried again in the next frame when it fails
    }
    if (F[19] != g_001ce378) {                                   // window size command: [20] panel, [21] scale
        g_001ce378 = F[19];
        const unsigned i = (unsigned)F[20];
        if (i < 8 && F[21] > 0.1f) {
            if (used(g_001c01e0[i].r[2])) g_001bbba8 = F[21];
            if (i == 2 || i == 4 || i == 5) fn_00160274_layoutWindows(false);
            else P[i].toScale = F[21] * g_001ceb28[i].scale;
        }
    }
    const bool open[3] = {F[4] > 0.5f, F[11] > 0.5f, F[12] > 0.5f};
    if (!(g_001cdf68 || g_001cdf6c || g_001cdf70) && (open[0] || open[1] || open[2]) && g_001cdf03) {
        // first window while the user looks away from the menu: bring the menu to the front
        Vec3 a = rotate(head, Vec3{0, 0, -1}), b = rotate(g_001bbccc, Vec3{0, 0, -1}); a.y = b.y = 0;
        if (dot(normalizeOr0(a), normalizeOr0(b)) < 0.45f) { clearUserMoves(); fn_001662e4((XrTime)(ms * 1e6)); }
    }
    static const int kWin[3] = {2, 4, 5};  bool* was[3] = {&g_001cdf68, &g_001cdf6c, &g_001cdf70};
    for (int k = 0; k < 3; k++) {                                // written out three times in the original
        const int i = kWin[k];
        if (!open[k]) { if (*was[k]) g_001cee38[i].moved = 0; }
        else if (!*was[k]) {
            g_001cee38[i].moved = 0;
            fn_00160274_layoutWindows(false);
            if (P[i].alpha < 0.05f) {                            // not visible yet: start at the home place
                const float f = used(g_001c01e0[i].r[2]) ? g_001bbba8
                              : (std::fabs(P[i].visH - 1080.0f) < 4.0f && P[i].visW >= 1900.0f) ? 1.05f : 1.0f;
                P[i].pos = g_001ceb28[i].pos; P[i].rot = g_001ceb28[i].rot; P[i].scale = g_001ceb28[i].scale * f;
            }
        }
        *was[k] = open[k];
    }
    const unsigned home = (unsigned)F[13];
    if (home < 256 && ((unsigned)g_001bbb94 != home || (!g_001cf380.ready && (unsigned)g_001bbc78 != home))) {
        fn_0013c774_unloadEnvironment(&g_001cf380);
        g_001bbb94 = home;
        if (fn_00137e30_loadEnvironment(&g_001cf380, fn_00148cc0_envName(home).c_str(), g_001c040c > 2047 ? 2048 : g_001c040c)) {
            g_001c0c58 = 0; g_001bbbb0 = 1.0f; g_001bbc78 = -1;
        } else { LOGE("env %d load failed", home); g_001bbc78 = home; }
    }
    if ((unsigned)F[14] < 256) fn_0016668c((unsigned)F[14]);

    // ---------------------------------------------------------------- 10. controllers without a headset
    const unsigned hand = g_001c0780;
    Controller& C = g_001c0610[hand];
    const bool padShown = !box && !handsAim && onScreenPad;
    const bool touchAims = touchOnPanel && !box && !handsAim && (std::fabs(scroll) > 0.001f || scrollEnded || finger || tap) && !touchLooks;
    const bool anyButton = btnA || volumeKey || btnTriggerL || btnTriggerR;
    const float stickScroll = lookY;
    bool updateModel = handsAim;
    if (!handsAim) {
        C.aimValid = 1;
        if (!box && touchAims) {                                 // the finger is the pointer
            C.aimPos = eye; C.aimRot = FUN_00189dfc(touchX, touchY, &ray);
            C.trigger = (!scrolling && !scrollEnded && (tap || finger)) ? 1.0f : 0.0f;
            C.stickY = (!scrolling && scrollEnded) ? 0.0f : scroll;
        } else if (!box && onScreenPad) {                        // two controllers in the lower part of the screen
            const Quat aim = mul(head, aimMode ? lookRotation(g_001c1024, g_001c1028) : Quat{0, 0, 0, 1});
            for (int s = 0; s < 2; s++) {
                Controller& c = g_001c0610[s];
                const float side = s ? 1.0f : -1.0f;
                const Vec3 pos = eye + rotate(head, Vec3{0.23f * side, -0.22f, -0.4f});
                // the pointer hand aims at the middle of the view, the other hand a little outwards
                const Vec3 to = eye + ((unsigned)s == hand ? rotate(aim, Vec3{0, 0, -1.65f}) : rotate(head, Vec3{0.1955f * side, -0.1f, -1.55f}));
                const Vec3 v = normalizeOr0(to - pos);
                c.aimValid = c.active = 1; c.gripValid = 1;
                c.aimPos = c.gripPos = pos;
                c.aimRot = c.gripRot = lookRotation(atan2f(-v.x, -v.z), asinf(clampf(v.y, -1, 1)));
            }
            Controller &L = g_001c0610[0], &R = g_001c0610[1];
            uint8_t *l = reinterpret_cast<uint8_t*>(&L), *r = reinterpret_cast<uint8_t*>(&R);
            L.trigger = btnTriggerL; L.stickY = moveY; L.stickX = moveX; L.squeeze = btnGripL;
            (float&)l[0x68] = (float&)l[0x6c] = 0;
            (float&)l[0x78] = L.trigger; (float&)l[0x7c] = L.squeeze; (float&)l[0x8c] = L.trigger;
            R.trigger = (btnA || volumeKey || btnTriggerR) ? 1.0f : 0.0f;
            float s = (std::fabs(lookY) <= 0.12f || aimMode) ? 0.0f : stickScroll;           // the look stick scrolls too
            if (std::fabs(scrollButton) > 0.01f) s = scrollButton;
            if (std::fabs(scroll) > 0.001f) s = scroll;
            R.stickY = s; R.stickX = lookX; R.squeeze = btnGripR;
            (float&)r[0x68] = btnA; (float&)r[0x6c] = btnB;      // button 1 and 2 of the model
            (float&)r[0x78] = R.trigger; (float&)r[0x7c] = R.squeeze; (float&)r[0x8c] = R.trigger > 0.05f ? 1.0f : 0.0f;
            updateModel = true;
        } else if (!box) {                                       // phone without controllers: middle of the view
            C.aimPos = eye; C.aimRot = head; C.trigger = anyButton ? 1.0f : 0.0f; C.stickY = 0;
        } else {                                                 // VR box: the head is the pointer
            C.aimPos = eye; C.aimRot = head;
            C.trigger = (tap || finger || g_001ce37c > 0 || anyButton) ? 1.0f : 0.0f;
            C.stickY = std::fabs(scroll) > 0.001f ? scroll : stickScroll;
        }
    }
    if (updateModel) fn_00165bb0(dt);

    // ---------------------------------------------------------------- 11. pointer
    int panel = -1; float px = 0, py = 0, angle = 0; Vec3 hit{};
    PointerDraw draw{}; draw.surface = {0, 0, 0, 1};
    if (F[6] > 0.5f && C.aimValid) {
        const Vec3 from = C.aimPos, dir = rotate(C.aimRot, Vec3{0, 0, -1});
        FUN_00189f9c(from, dir, &winP, &panel, &px, &py, &hit, &angle, C.trigger > 0.6f);

        // Dragging a window: grip button, or squeeze of a camera hand
        if (g_001bbc7c < 0) {
            const bool grab = btnGripL || btnGripR || (handsAim && C.squeeze > 0.72f);
            if (grab && panel >= 0 && panel != 0 && panel != 6) startDrag(panel, from, hit);
        } else if (btnGripL || btnGripR || C.squeeze > 0.55f || C.trigger > 0.4f) {
            const Vec3 g = from + dir * g_001bbc80, v = eye - g;
            const float yaw = atan2f(v.x, v.z), pitch = clampf(-atan2f(v.y, hypotf(v.x, v.z)), -0.45f, 0.45f);
            const Quat q = lookRotation(yaw, pitch);             // the window faces the eye
            if (g_001bbc7c == 1) fn_00147744_setAnchor(eye, q, g_001bbba4, false);            // the dock turns the whole menu
            else {
                Panel& p = P[g_001bbc7c];
                p.toRot = q; p.toPos = g - rotate(q, g_001ce380 * p.scale);
            }
        } else g_001bbc7c = -1;

        // Click by looking (VR box only): rest 160 ms, then a ring fills for 900 ms; 54 pixels of movement start it again
        const bool gaze = box && !handsAim && !finger && gazeClick && panel >= 0 && !anyButton;
        if (!gaze) { g_001c1080 = -1; g_001c1090 = false; g_001c108c = 0; }
        else if (panel != g_001c1080 || hypotf(px - g_001c1084, py - g_001c1088) > 54.0f) {
            g_001c1080 = panel; g_001c1084 = px; g_001c1088 = py; g_001c1078 = ms; g_001c1090 = false; g_001c108c = 0;
        } else if (!g_001c1090) {
            g_001c108c = clampf((float)((ms - g_001c1078 - 160.0) / 900.0), 0, 1);
            if (ms - g_001c1078 >= 1060.0) { g_001ce37c = 2; g_001c1090 = true; }
        }
        if (g_001ce37c > 0) { g_001ce37c--; C.trigger = 1.0f; }

        // Look of the pointer
        const bool onPanel = panel >= 0, onSomething = onPanel || win.window >= 0;
        auto surface = [&]() { return win.window >= 0 ? win.rot : onPanel ? mul(P[panel].rot, aboutY(angle)) : Quat{0, 0, 0, 1}; };
        if (!handsAim && !(padShown && !touchAims)) {
            g_001bbc84 = -1;
            if (box) {                                           // dot without a ray
                draw.active = 1; draw.direct = 1;
                draw.start = from; draw.hit = onSomething; draw.pressed = C.trigger > 0.6f;
                draw.nearness = std::fmax(g_001c108c * 0.65f + 0.35f, 0.35f);
                draw.press = std::fmax(g_001c108c, C.trigger);
                draw.cursorAlpha = onSomething ? 0.96f : 0.38f;
                draw.end = onSomething ? hit : from + dir * 1.55f;
                draw.surface = onSomething ? surface() : head;
            }                                                    // plain touch: nothing is drawn
        } else {                                                 // ray of a hand or of an on-screen controller
            float press = C.trigger;
            if (!handsAim) g_001bbc84 = -1;
            else {
                press = std::fmax(press, *(float*)(reinterpret_cast<uint8_t*>(&g_001c30f8[g_001c0780]) + 0x129c));
                if (!onPanel || press <= 0.3f) g_001bbc84 = -1;
                else if (g_001bbc84 != panel) { g_001bbc84 = panel; g_001ce38c = px; g_001ce390 = py; }
                else if (hypotf(px - g_001ce38c, py - g_001ce390) <= 44.0f) { px = g_001ce38c; py = g_001ce390; }   // hold still while pinching
                else { g_001ce38c = px; g_001ce390 = py; }
            }
            const float target = clampf((press - 0.03f) / 0.57f, 0, 1);
            g_001ce224 += ease(target > g_001ce224 ? 28.0f : 22.0f, dt) * (target - g_001ce224);
            draw.active = 1;
            draw.start = from; draw.hit = onSomething; draw.pressed = C.trigger > 0.6f || btnGripR;
            draw.press = g_001ce224; draw.cursorAlpha = onSomething ? 1.0f : 0.0f;
            draw.end = onSomething ? hit : from + dir * 0.36f;   // short ray in empty space
            draw.surface = surface();
        }
    }

    // ---------------------------------------------------------------- 12. teleport
    g_001ce288 = std::fmax(g_001ce288 - dt / 0.18f, 0.0f);
    if (!btnTeleport || F[0] <= 0.5f || g_001bbc7c >= 0) {       // released: go to the target
        if (g_001cdf41) {
            if (g_001cdf44) {
                g_001ce288 = 1.0f;
                g_001ce208 += g_001ce4fc.x; g_001ce210 += g_001ce4fc.z;
                g_001ce20c = clampf(g_001ce28c, -2.0f, 3.5f);
                if (g_001bc100) fn_00145a18_callVoid(env, g_001bc020, g_001bc100, 4);         // onMirrorEvent(4)
            }
            g_001cdf41 = g_001cdf44 = g_001cdf48 = false;
        }
    } else {
        g_001cdf44 = false; g_001cdf41 = true; g_001bbcc0 = {0, 1, 0};
        if (!padShown) updateTeleportArc(eye + rotate(head, Vec3{0, -0.18f, -0.2f}), rotate(head, Vec3{0, 0, -1}));
        else           updateTeleportArc(C.aimPos, rotate(C.aimRot, Vec3{0, 0, -1}));
    }

    // ---------------------------------------------------------------- 13. guardian, then the pointer to Java
    const bool scrollBegan = scrolling && !g_001cdf74;
    g_001cdf74 = scrolling;
    const bool busy = fn_001690d4(dt, 0, eyeY, 0, 1, g_001c0780, panel >= 0 || g_001bbc7c >= 0 || scrolling, handsAim || (padShown && !touchAims));
    const bool block = g_001bbc7c >= 0 || scrollBegan;
    int sent = block ? -1 : panel; float sx = px, sy = py;
    if (win.window >= 0) {
        // The ray hit a window of 0016f230: position in its source rectangle, in pixels of the panel it shows.
        const uint8_t* wn = g_001c111c + win.window * 0xcc;
        const int id = *(const int32_t*)wn;                      // panel number + 1
        const float* rc = reinterpret_cast<const float*>(wn + 0x30);                          // u0, v0, u1, v1
        const float W = id < 1 ? g_001c1108 : (float)P[id - 1].pxW, H = id < 1 ? g_001c110c : (float)P[id - 1].pxH;
        sent = id < 1 ? 0x40 : id - 1;
        sx = (rc[0] + win.u * (rc[2] - rc[0])) * W;
        sy = (rc[1] + win.v * (rc[3] - rc[1])) * H;
    }
    const bool pressed = !busy && !block && C.trigger > 0.6f;
    const int res = fn_00148c50_callInt(env, g_001bc020, g_001bc038, sent, (double)sx, (double)sy, (int)pressed, (double)C.stickY);   // pointer()
    fn_0014456c_clearException();
    // Java may ask for a drag (finger or trigger on the title bar): bit 2, panel in bits 8..15
    if ((res & 4) && g_001bbc7c < 0 && C.aimValid && C.trigger > 0.4f) {
        const unsigned i = (res >> 8) & 0xff; float dist, x, y; Vec3 at;
        if (i < 8 && fn_0016726c(C.aimPos, rotate(C.aimRot, Vec3{0, 0, -1}), &P[i], &dist, &x, &y, &at, nullptr)) startDrag(i, C.aimPos, at);
    }

    // ---------------------------------------------------------------- 14. move the panels, upload, animate
    const float k = ease(12.0f, dt);
    for (int i = 0; i < 8; i++) {
        Panel& p = P[i];
        p.pos = p.pos + (p.toPos - p.pos) * k;
        Quat t = p.toRot;
        if (p.rot.x * t.x + p.rot.y * t.y + p.rot.z * t.z + p.rot.w * t.w < 0) t = {-t.x, -t.y, -t.z, -t.w};
        Quat q{p.rot.x + k * (t.x - p.rot.x), p.rot.y + k * (t.y - p.rot.y), p.rot.z + k * (t.z - p.rot.z), p.rot.w + k * (t.w - p.rot.w)};
        const float l = std::sqrt(q.x * q.x + q.y * q.y + q.z * q.z + q.w * q.w);
        p.rot = {q.x / l, q.y / l, q.z / l, q.w / l};
        p.scale += k * (p.toScale - p.scale);
    }
    fn_0016c65c();

    float envAlpha = F[0] * g_001bbbb0;
    if (envAlpha > 0.001f) {
        fn_0013ae54_updateEnvironment(g_001c0c58, &g_001cf380);
        if (g_001bbb94 == 11) fn_00170cdc(dt);                   // LEFT OUT: 11 = "steamvr_aurora"
    }
    // Start scene: frame[44] = 0 nothing, 1..9 an avatar step, from 10 on a film of 18.44 s with the model "entity01"
    bool scene = F[44] >= 9.5f;
    int step = scene ? 0 : (int)F[44];
    if (!scene && step < 1) fn_00171028();
    if (!scene) {
        if (step > 0) { fn_00171634((MetaAvatar*)g_001cea28, 0x1d); fn_00172070(eye, head, dt, (MetaAvatar*)g_001cea28, step, g_001ce394 == 0); }
    } else {
        if (!g_001cdf4d) { g_001cdf4d = true; fn_00137e30_loadEnvironment(&g_001cf508, "entity01", 256); }
        if (!g_001cdf78) {                                       // in front of the user at the start
            Vec3 f = rotate(head, Vec3{0, 0, -1}); f.y = 0;
            const float l = length(f);
            if (l < 0.001f) f = {0, 0, -1}; else f = normalizeOr0(f);
            g_001ce29c = 0; g_001ce2a0 = 0;
            g_001ce2a4 = atan2f(-f.x, -f.z);
        }
        if (g_001cf508.ready) fn_0013ae54_updateEnvironment(std::fmin(std::fmax(F[44] - 10.0, 0.0), 18.44), &g_001cf508);
    }
    g_001ce394 = step;
    g_001cdf78 = scene;
    g_001ce294 += ease(10.0f, dt) * ((F[45] > 0.5f ? 1.0f : 0.0f) - g_001ce294);

    float farZ = clampf(g_001cf380.radius * 1.2f, 600.0f, 80000.0f);
    g_001bbd50 = eye; g_001bbd5c = head;
    fn_0016f230();

    // ---------------------------------------------------------------- 15. drawing
    float camMatrix[16] = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
    uint8_t cameraReady = 0, passthrough = cameraWanted;
    if (passthrough && g_001c0d8c && g_001bc130 && g_001bc1c0) {
        cameraReady = fn_001444fc_callBool(env, g_001bc020, g_001bc130, g_001bc1c0) == 1;     // onPhonePtTick(float[16])
        if (cameraReady) env->GetFloatArrayRegion(g_001bc1c0, 0, 16, camMatrix);
    }
    if (F[2] > 0.001f) placePanel0(eye, head);
    float worldScale = F[47] <= 0.05f ? 1.0f : clampf(F[47], 0.1f, 10.0f), invScale = 1.0f / worldScale;

    const void* ctx[18] = {&angL, &angR, &angU, &angD, &farZ, &worldScale, &invScale, &passthrough, &cameraReady, camMatrix,
                           &envAlpha, &scene, &step, &handsAim, &padShown, &touchAims, &draw, nullptr};
    // Order of EyeCtx in part3/0018a3a0. Entry 13 "flag13" = camera hands aim, 14 = on-screen controllers are shown,
    // 15 = the finger is the pointer. The original has 17 entries; the 18th is only here to end the list.
    auto begin = [&](GLuint fbo, int vw, int vh) {
        glBindFramebuffer(GL_FRAMEBUFFER, fbo); glViewport(0, 0, vw, vh);
        glEnable(GL_DEPTH_TEST); glDepthFunc(GL_LEQUAL); glDepthMask(GL_TRUE); glDisable(GL_CULL_FACE); glDisable(GL_BLEND);
        if (F[2] > 0.001f && envAlpha <= 0.001f) glClearColor(0, 0, 0, 1);                    // start picture on black
        else glClearColor(0.02f, 0.025f, 0.03f, 1);
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
    };
    if (!box) {
        begin(0, g_001c0d5c, g_001c0d60);
        fn_0018a3a0(eye, head, reinterpret_cast<const EyeCtx*>(ctx));
    } else {
        const int ew = std::max(g_001c0d5c / 2, 256), eh = std::max(g_001c0d60, 256);
        if (g_001c0df0 != ew || g_001c0df4 != eh || !g_001c0de0) {
            makeBoxTarget(g_001c0dd8, g_001c0de0, g_001c0de8, ew, eh);
            makeBoxTarget(g_001c0ddc, g_001c0de4, g_001c0dec, ew, eh);
            glBindFramebuffer(GL_FRAMEBUFFER, 0);
            g_001c0df0 = ew; g_001c0df4 = eh;
        }
        const float half = std::fmax(std::fmin(ipd * 0.0005f, 0.038f), 0.025f);               // half eye distance in m
        begin(g_001c0de0, ew, eh); fn_0018a3a0(eye + rotate(head, Vec3{-half, 0, 0}), head, reinterpret_cast<const EyeCtx*>(ctx));
        begin(g_001c0de4, ew, eh); fn_0018a3a0(eye + rotate(head, Vec3{half, 0, 0}), head, reinterpret_cast<const EyeCtx*>(ctx));
        // Lens picture. Program g_001ce050, shaders SH_11d57a and SH_117f8a.
        glBindFramebuffer(GL_FRAMEBUFFER, 0); glViewport(0, 0, g_001c0d5c, g_001c0d60);
        glDisable(GL_DEPTH_TEST); glDisable(GL_BLEND); glClearColor(0, 0, 0, 1); glClear(GL_COLOR_BUFFER_BIT);
        glUseProgram(g_001ce050);
        glUniform1i(g_001ce054, 0);                              // uTex
        glUniform1f(g_001ce058, (float)ew / eh);                 // uAspect
        glUniform2f(g_001ce060, distK, distC);                   // uDistort
        glUniform2f(g_001ce064, opt1, opt2);                     // uLensOpt
        glActiveTexture(GL_TEXTURE0); glBindVertexArray(g_001ce08c);
        const float s = (ipd - 63.0f) * 0.0045f;                 // lens centres move with the eye distance; 63 mm is the middle
        glViewport(0, 0, ew, eh);  glUniform3f(g_001ce05c, s, -1.0f, shiftX);                 // uLensShift
        glBindTexture(GL_TEXTURE_2D, g_001c0dd8); glDrawArrays(GL_TRIANGLES, 0, 6);
        glViewport(ew, 0, ew, eh); glUniform3f(g_001ce05c, -s, 1.0f, shiftX);
        glBindTexture(GL_TEXTURE_2D, g_001c0ddc); glDrawArrays(GL_TRIANGLES, 0, 6);
        glBindVertexArray(0); glEnable(GL_DEPTH_TEST);
    }
    if (!eglSwapBuffers(g_001c03e8, g_001c0400) && eglGetError() == EGL_BAD_SURFACE && g_001bc010 && g_001bc010->window)
        fn_0015f110_createWindowSurface(g_001bc010->window);
}
