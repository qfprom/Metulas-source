// 0012e6d8: turns tracked bare hands into controllers, for games that only know controllers, and opens the menu with a
// pinch of the left hand. The result is in g_0019a878; part 2 gives it to the game.
// The binary has all vector maths inlined and partly vectorised. The formulas are the same; the order of the additions
// may differ in the last bit.
#include "globals.h"

static Vec3 operator+(Vec3 a, Vec3 b) { return {a.x + b.x, a.y + b.y, a.z + b.z}; }
static Vec3 operator-(Vec3 a, Vec3 b) { return {a.x - b.x, a.y - b.y, a.z - b.z}; }
static Vec3 operator-(Vec3 a) { return {-a.x, -a.y, -a.z}; }
static Vec3 operator*(Vec3 a, float s) { return {a.x * s, a.y * s, a.z * s}; }
static float dot(Vec3 a, Vec3 b) { return a.x * b.x + a.y * b.y + a.z * b.z; }
static Vec3 cross(Vec3 a, Vec3 b) { return {a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x}; }
static float length(Vec3 a) { return sqrtf(dot(a, a)); }
static float clamp01(float v) { return v < 0 ? 0 : v > 1 ? 1 : v; }
static Vec3 normalizeOrUp(Vec3 v) {
    float l = length(v);
    return l > 1e-6f ? v * (1.0f / l) : Vec3{0, 1, 0};
}
static Vec3 rotate(Quat q, Vec3 v) {
    Vec3 u{q.x, q.y, q.z}, t = cross(u, v) * 2.0f;
    return v + t * q.w + cross(u, t);
}
static Quat mul(Quat a, Quat b) {
    return {a.w * b.x + a.x * b.w + a.y * b.z - a.z * b.y, a.w * b.y - a.x * b.z + a.y * b.w + a.z * b.x,
            a.w * b.z + a.x * b.y - a.y * b.x + a.z * b.w, a.w * b.w - a.x * b.x - a.y * b.y - a.z * b.z};
}
static Quat toQuat(const XrQuaternionf& q) { return {q.x, q.y, q.z, q.w}; }
static Vec3 toVec(const XrVector3f& v) { return {v.x, v.y, v.z}; }

// Rotation with the columns r, u, b
static Quat fromAxes(Vec3 r, Vec3 u, Vec3 b) {
    Quat q;
    float trace = r.x + u.y + b.z;
    if (trace > 0) {
        float s = sqrtf(trace + 1.0f) * 2.0f;
        q = {(u.z - b.y) / s, (b.x - r.z) / s, (r.y - u.x) / s, s * 0.25f};
    } else if (r.x > u.y && r.x > b.z) {
        float s = sqrtf(r.x + 1.0f - u.y - b.z) * 2.0f;
        q = {s * 0.25f, (r.y + u.x) / s, (b.x + r.z) / s, (u.z - b.y) / s};
    } else if (u.y > b.z) {
        float s = sqrtf(u.y + 1.0f - r.x - b.z) * 2.0f;
        q = {(r.y + u.x) / s, s * 0.25f, (u.z + b.y) / s, (b.x - r.z) / s};
    } else {
        float s = sqrtf(b.z + 1.0f - r.x - u.y) * 2.0f;
        q = {(b.x + r.z) / s, (u.z + b.y) / s, s * 0.25f, (r.y - u.x) / s};
    }
    float l = sqrtf(q.x * q.x + q.y * q.y + q.z * q.z + q.w * q.w);
    if (l <= 1e-6f) return Quat();
    return {q.x / l, q.y / l, q.z / l, q.w / l};
}

static Mat4 poseMatrix(const XrPosef& p) {
    float x = p.orientation.x, y = p.orientation.y, z = p.orientation.z, w = p.orientation.w;
    return {{1 - 2 * (y * y + z * z), 2 * (x * y + z * w), 2 * (x * z - y * w), 0,
             2 * (x * y - z * w), 1 - 2 * (x * x + z * z), 2 * (y * z + x * w), 0,
             2 * (x * z + y * w), 2 * (y * z - x * w), 1 - 2 * (x * x + y * y), 0,
             p.position.x, p.position.y, p.position.z, 1}};
}
static Mat4 mul(const Mat4& a, const Mat4& b) {
    Mat4 r;
    for (int c = 0; c < 4; c++)
        for (int i = 0; i < 4; i++) {
            r.m[c * 4 + i] = 0;
            for (int k = 0; k < 4; k++) r.m[c * 4 + i] += a.m[k * 4 + i] * b.m[c * 4 + k];
        }
    return r;
}

void fn_0012e6d8_updateBareHands(float dt, XrTime time) {
    if (time == 0 || !g_00190730 || !g_0019a4d8) return;
    std::lock_guard<std::mutex> lock(g_0019a850);           // held during the runtime calls and the message below
    if (g_0019a9b8 == time) return;
    g_0019a9b8 = time;
    const int64_t now = nowMs();
    // The argument counts only for the first call; later the real time between two calls is used.
    if (g_0019a9c0 > 0) dt = std::fmax(std::fmin((now - g_0019a9c0) * 0.001f, 0.05f), 0.004f);
    g_0019a9c0 = now;

    auto locate = REAL_XR(xrLocateSpace);
    bool headValid = false;
    Vec3 head{0, 1.5f, 0};
    Quat headRot;
    if (locate && g_0019a4e0) {
        XrSpaceLocation l{XR_TYPE_SPACE_LOCATION};
        if (locate(g_0019a4e0, g_0019a4d8, time, &l) >= 0 && (l.locationFlags & XR_SPACE_LOCATION_POSITION_VALID_BIT)) {
            headValid = true;
            head = toVec(l.pose.position);
            headRot = toQuat(l.pose.orientation);           // its valid bit is not checked
        }
    }
    Vec3 look = rotate(headRot, {0, 0, -1});
    const Vec3 forward = normalizeOrUp({look.x, 0, look.z});
    const Vec3 right = normalizeOrUp(cross(forward, {0, 1, 0}));

    bool changed = false;
    for (int h = 0; h < 2; h++) {
        BareHand& hand = g_0019a878[h];
        if (!g_00190720[h]) {
            hand.tracked = 0;
            g_00191438[h] = false;
            continue;
        }
        const bool wasTracked = hand.tracked;

        XrHandJointLocationEXT joint[XR_HAND_JOINT_COUNT_EXT] = {};
        XrHandJointLocationsEXT locations{XR_TYPE_HAND_JOINT_LOCATIONS_EXT};
        locations.jointCount = XR_HAND_JOINT_COUNT_EXT;
        locations.jointLocations = joint;
        XrHandJointsLocateInfoEXT info{XR_TYPE_HAND_JOINTS_LOCATE_INFO_EXT};
        info.baseSpace = g_0019a4d8;
        info.time = time;
        bool active = g_00190730(g_00190720[h], &info, &locations) >= 0 && locations.isActive;
        if (!active && g_0019b798 > 0 && g_0019b798 != time) {
            info.time = g_0019b798;
            active = g_00190730(g_00190720[h], &info, &locations) >= 0 && locations.isActive;
        }
        const XrSpaceLocationFlags valid = XR_SPACE_LOCATION_ORIENTATION_VALID_BIT | XR_SPACE_LOCATION_POSITION_VALID_BIT;
        const bool palmValid = (joint[XR_HAND_JOINT_PALM_EXT].locationFlags & valid) == valid;
        const bool wristValid = (joint[XR_HAND_JOINT_WRIST_EXT].locationFlags & valid) == valid;
        const bool usable = active && (palmValid || wristValid);

        // A controller that is really tracked wins over the hand.
        bool controllerHeld = false;
        if (locate && g_0019a600[h] && g_0019a4d8) {
            XrSpaceLocation l{XR_TYPE_SPACE_LOCATION};
            const XrSpaceLocationFlags tracked = XR_SPACE_LOCATION_ORIENTATION_TRACKED_BIT | XR_SPACE_LOCATION_POSITION_TRACKED_BIT;
            controllerHeld = locate(g_0019a600[h], g_0019a4d8, time, &l) >= 0 && (l.locationFlags & tracked) == tracked;
        }

        if (controllerHeld || !usable) {
            if (wasTracked && !controllerHeld && now - hand.lastSeenMs <= 2499) {
                // Lost for a moment: keep everything, and let the hand glide on for 0.11 seconds.
                if (now - hand.lastSeenMs < 110) {
                    Vec3 step = hand.velocity * (dt * 0.65f);
                    hand.gripPos = hand.gripPos + step;
                    hand.aimPos = hand.aimPos + step;
                }
                hand.velocity = hand.velocity * 0.78f;
            } else {
                hand.tracked = 0;
                g_00191438[h] = false;
                hand.stickActive = 0;
                hand.hasVelocity = 0;
                if (wasTracked) {
                    LOGI("Bare hand %d INACTIVE (%s) -> returning control to Touch controllers", h,
                         controllerHeld ? "Touch controller picked up" : "hand out of view >2.5s");
                    changed = true;
                }
            }
            continue;
        }

        g_00191438[h] = true;
        if (g_0018f9d8[h].loaded)
            for (int j = 0; j < 26; j++) g_00190738[h][j] = mul(poseMatrix(joint[j].pose), g_0018f9d8[h].inverseBind[j]);

        Vec3 palm;
        Quat palmRot;
        if (active && palmValid) {
            palm = toVec(joint[XR_HAND_JOINT_PALM_EXT].pose.position);
            palmRot = toQuat(joint[XR_HAND_JOINT_PALM_EXT].pose.orientation);
        } else {
            palmRot = toQuat(joint[XR_HAND_JOINT_WRIST_EXT].pose.orientation);
            palm = toVec(joint[XR_HAND_JOINT_WRIST_EXT].pose.position) + rotate(palmRot, {0, 0, -0.06f});
        }
        Vec3 velocity{};
        if (hand.hasVelocity && dt > 0.002f) velocity = (palm - hand.rawPos) * (1.0f / dt) * 0.55f + hand.velocity * 0.45f;

        // Grip: the palm turned by 90 degrees about its z axis, to the other side for each hand.
        float s, c;
        sincosf(h == 0 ? -0.7853981f : 0.7853981f, &s, &c);
        const Quat gripRot = mul(palmRot, {0, 0, s, c});

        // Aim: between where the hand points and the line from the shoulder through the palm.
        Vec3 aim = rotate(palmRot, {0, 0, -1});
        if (headValid) {
            Vec3 shoulder = head + right * (h == 0 ? -0.17f : 0.17f) + Vec3{0, -0.18f, 0};
            aim = normalizeOrUp(aim * 0.45f + normalizeOrUp(palm - shoulder) * 0.55f);
        }
        const float aimLength = length(aim);
        const Vec3 back = aimLength > 1e-6f ? -(aim * (1.0f / aimLength)) : Vec3{0, 1, 0};
        Vec3 r = cross(rotate(palmRot, {0, 1, 0}), back);
        if (length(r) < 1e-4f) r = cross({0, 1, 0}, back);
        if (length(r) < 1e-4f) r = {1, 0, 0};
        r = normalizeOrUp(r);
        const Vec3 up = normalizeOrUp(cross(back, r));
        const Quat aimRot = fromAxes(r, up, back);

        const Vec3 thumb = toVec(joint[XR_HAND_JOINT_THUMB_TIP_EXT].pose.position);
        const Vec3 knuckle = toVec(joint[XR_HAND_JOINT_INDEX_PROXIMAL_EXT].pose.position);
        const Vec3 index = toVec(joint[XR_HAND_JOINT_INDEX_TIP_EXT].pose.position);
        const Vec3 middle = toVec(joint[XR_HAND_JOINT_MIDDLE_TIP_EXT].pose.position);
        const Vec3 ring = toVec(joint[XR_HAND_JOINT_RING_TIP_EXT].pose.position);
        const Vec3 little = toVec(joint[XR_HAND_JOINT_LITTLE_TIP_EXT].pose.position);
        // Distances in metres. The valid bits of the finger joints are not checked.
        const float indexCurl = clamp01((0.084f - length(index - palm)) / 0.03f);
        const float pinch = clamp01((0.044f - length(thumb - index)) / 0.022f);
        const float gripCurl =
            clamp01((0.095f - (length(middle - palm) + length(ring - palm) + length(little - palm)) / 3.0f) / 0.036f);

        const bool free = pinch < 0.65f;
        const bool stick = free && length(thumb - little) < 0.026f;
        float stickX = 0, stickY = 0;
        if (stick) {
            // Thumb on the little finger: from now on moving the hand moves the stick, 9.5 cm to the edge.
            if (!hand.stickActive) hand.stickOrigin = palm;
            Vec3 d = palm - hand.stickOrigin;
            stickX = std::fmax(std::fmin(dot(d, right) / 0.095f, 1.0f), -1.0f);
            stickY = std::fmax(std::fmin(dot(d, forward) / 0.095f, 1.0f), -1.0f);
        }

        hand.tracked = 1;
        hand.lastSeenMs = now;
        hand.gripPos = palm;
        hand.aimPos = knuckle + aim * 0.015f;
        hand.rawPos = palm;
        hand.velocity = velocity;
        hand.hasVelocity = 1;
        hand.rawRot = palmRot;
        hand.gripRot = gripRot;
        hand.aimRot = aimRot;
        hand.trigger = indexCurl > pinch ? indexCurl : pinch;
        hand.pinch = pinch;
        hand.squeeze = gripCurl;
        hand.button1 = free && length(thumb - middle) < 0.024f;
        hand.button2 = free && length(thumb - ring) < 0.024f;
        hand.stickClick = stick;
        hand.thumbRest = gripCurl > 0.55f || length(thumb - knuckle) < 0.046f;
        hand.stickActive = stick;
        hand.stickX = stickX;
        hand.stickY = stickY;
        if (!wasTracked) {
            LOGI("Bare hand %d ACTIVE -> driving game hands directly! (gameActs=%zu gameSpaces=%zu pos=%.2f,%.2f,%.2f)", h,
                 g_0019aa48.size(), g_0019aa70.size(), palm.x, palm.y, palm.z);     // sizes read without g_0019aa20
            changed = true;
        }
    }
    if (changed) g_0019aa10 = true;                         // xrPollEvent makes an event of it

    // Left palm towards the face and pinching for 0.35 seconds: open or close the menu.
    const BareHand& left = g_0019a878[0];
    if (!headValid || !left.tracked || !g_0019a750 || !g_0019b759) {
        g_0019a9c8 = 0;
        g_0019a9cc = false;
        return;
    }
    const float facing = dot(rotate(left.rawRot, {0, -1, 0}), normalizeOrUp(head - left.gripPos));
    const bool pinching = left.pinch > 0.78f && left.squeeze < 0.35f;
    if (facing > 0.62f && pinching) {
        g_0019a9c8 += dt;
        if (g_0019a9c8 >= 0.35f && !g_0019a9cc) {
            g_0019a9cc = true;
            const bool wasOpen = g_0019a760;
            g_0019b69c.panel = -1;
            if (!wasOpen) {
                g_0019a772 = false;
                g_0019b710.cursorValid = 0;
                g_0019b710.cursorAlpha = 0;
            }
            uint8_t open = !wasOpen;
            g_0019a760 = open;
            fn_00130308_sendMessage(2, &open, 1);           // g_0019a720 is not set here, unlike at the Meta button
            LOGI("Left palm-pinch gesture -> %s Metulas 3D Menu", wasOpen ? "Closed" : "Opened");
        }
    } else {
        g_0019a9c8 = 0;
        if (!pinching) g_0019a9cc = false;                  // turning the palm away alone does not arm it again
    }
}
