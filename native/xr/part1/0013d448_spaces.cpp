// Reference and action spaces, head pose, hand poses, views: 0013d448..0013f644
#include "types.h"

struct Motion {                                                      // for the speed of a controller, worked out from positions
    int64_t time = 0;                                                // +00 ns
    Pose pose{{0, 0, 0}, {0, 0, 0, 1}};                              // +08
    Vec3 velocity{0, 0, 0};                                          // +24
};
static_assert(sizeof(Motion) == 0x30, "");

// @0013d448  Runs without the lock.
extern "C" XrResult xrEnumerateReferenceSpaces(XrSession, uint32_t capacity, uint32_t* count, XrReferenceSpaceType* types) {
    static const XrReferenceSpaceType all[4] = {XR_REFERENCE_SPACE_TYPE_VIEW, XR_REFERENCE_SPACE_TYPE_LOCAL,      // 0010edb0
                                                XR_REFERENCE_SPACE_TYPE_STAGE, XR_REFERENCE_SPACE_TYPE_LOCAL_FLOOR};
    // Odd: the second test is ">= 1.1.59", the patch number of the header this library was built with (the constant
    // in the code is 0x000100010000003a with "higher than"). A game for OpenXR 1.1 with an older patch number and
    // without the extension gets only three types, although LOCAL_FLOOR belongs to 1.1.
    bool localFloor = g_0017c680_instance->extensions.count("XR_EXT_local_floor") != 0 ||
                      g_0017c680_instance->apiVersion >= XR_MAKE_VERSION(1, 1, 59);
    uint32_t n = localFloor ? 4 : 3;
    if (!count) return XR_ERROR_VALIDATION_FAILURE;
    *count = n;
    if (capacity == 0) return XR_SUCCESS;
    if (capacity < n) return XR_ERROR_SIZE_INSUFFICIENT;
    memcpy(types, all, n * 4);
    return XR_SUCCESS;
}

// @0013d5b8  LOCAL_FLOOR is always accepted.
extern "C" XrResult xrCreateReferenceSpace(XrSession, const XrReferenceSpaceCreateInfo* info, XrSpace* out) {
    XrReferenceSpaceType t = info->referenceSpaceType;
    if (!(t >= XR_REFERENCE_SPACE_TYPE_VIEW && t <= XR_REFERENCE_SPACE_TYPE_STAGE) && t != XR_REFERENCE_SPACE_TYPE_LOCAL_FLOOR)
        return XR_ERROR_REFERENCE_SPACE_UNSUPPORTED;
    *out = (XrSpace) new Space{t, XR_NULL_PATH, nullptr, fromXr(info->poseInReferenceSpace)};
    return XR_SUCCESS;
}

// @0013d680  STAGE is 2.5 m x 2.5 m.
extern "C" XrResult xrGetReferenceSpaceBoundsRect(XrSession, XrReferenceSpaceType type, XrExtent2Df* bounds) {
    bool stage = type == XR_REFERENCE_SPACE_TYPE_STAGE;
    bounds->width = bounds->height = stage ? 2.5f : 0.0f;
    return stage ? XR_SUCCESS : XR_SPACE_BOUNDS_UNAVAILABLE;
}

// @0013d6a0
extern "C" XrResult xrCreateActionSpace(XrSession, const XrActionSpaceCreateInfo* info, XrSpace* out) {
    Action* action = (Action*)info->action;
    if (action->type != XR_ACTION_TYPE_POSE_INPUT) return XR_ERROR_ACTION_TYPE_MISMATCH;
    *out = (XrSpace) new Space{(XrReferenceSpaceType)0, info->subactionPath, action, fromXr(info->poseInActionSpace)};
    return XR_SUCCESS;
}

// @0013ebb4  A Motion record of this space stays in the map of xrLocateSpace. A new space at the same address takes it over.
extern "C" XrResult xrDestroySpace(XrSpace space) {
    delete (Space*)space;
    return XR_SUCCESS;
}

// @0013d760
extern "C" XrResult xrLocateSpace(XrSpace spaceHandle, XrSpace baseHandle, XrTime time, XrSpaceLocation* out) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    const Space* space = (const Space*)spaceHandle;
    bool baseActive, active;
    Pose base = fn_0013dcb0_spacePose((const Space*)baseHandle, time, &baseActive);
    Pose pose = fn_0013dcb0_spacePose(space, time, &active);
    Pose relative = mul(inverse(base), pose);
    bool valid = active && baseActive;
    out->locationFlags = valid ? XR_SPACE_LOCATION_ORIENTATION_VALID_BIT | XR_SPACE_LOCATION_POSITION_VALID_BIT |
                                 XR_SPACE_LOCATION_ORIENTATION_TRACKED_BIT | XR_SPACE_LOCATION_POSITION_TRACKED_BIT : 0;
    out->pose.orientation = {relative.rot.x, relative.rot.y, relative.rot.z, relative.rot.w};   // written even when not valid
    out->pose.position = {relative.pos.x, relative.pos.y, relative.pos.z};

    for (auto* n = (XrBaseOutStructure*)out->next; n; n = n->next) {
        if (n->type != XR_TYPE_SPACE_VELOCITY) continue;
        auto* v = (XrSpaceVelocity*)n;
        v->angularVelocity = {0, 0, 0};                              // always 0, but marked valid
        v->velocityFlags = valid ? XR_SPACE_VELOCITY_LINEAR_VALID_BIT | XR_SPACE_VELOCITY_ANGULAR_VALID_BIT : 0;
        v->linearVelocity = {0, 0, 0};
        if (valid && space->type == 0) {                             // only controllers move; the head has speed 0
            static std::map<const Space*, Motion> g_0017c880_motions;   // guard at 0017c898, destructor at 0013ebac
            Motion& m = g_0017c880_motions[space];
            int64_t now = nowNs();                                   // the time asked for is not used here
            Pose p = fn_0013dcb0_spacePose(space, now, &active);
            float dt = (float)(now - m.time) * 1e-9f;
            if (dt > 0.2f) {                                         // first time, or too long ago
                m.time = now;
                m.pose = p;
                m.velocity = {0, 0, 0};
            } else if (dt > 0.004f) {                                // mean of the old and the new speed
                m.velocity = m.velocity * 0.5f + (p.pos - m.pose.pos) * (0.5f / dt);
                m.time = now;
                m.pose = p;
            }
            Vec3 linear = rotate(conj(base.rot), m.velocity);
            v->linearVelocity = {linear.x, linear.y, linear.z};
        }
        break;
    }
    return XR_SUCCESS;
}

// Where a hand is without the finger on the screen: beside the head, turned with its yaw and 0.6 of its pitch.
// "target" is 3 m ahead of the eyes; both hands point at it.
static void restingHand(const Screen& s, const Pose& head, int hand, Vec3& pos, Vec3& target) {
    Vec3 ahead = rotate(head.rot, {0, 0, -1});
    float side = hand == 0 ? -1.0f : 1.0f;
    float yaw = atan2f(-ahead.x, -ahead.z);
    float pitch = asinf(clampf(ahead.y, -1.0f, 1.0f));
    Quat body = mul(aboutY(yaw), aboutX(pitch * 0.6f));
    const Vec3& reach = s.reach[hand];
    pos = head.pos + rotate(body, {reach.x + side * 0.19f, reach.y - 0.27f, -0.36f - reach.z});
    target = head.pos + ahead * 3.0f;
}

// The right hand while the finger points: on the line from the eyes through the finger, 12 cm behind the eyes.
static void pointingHand(const Screen& s, const Pose& head, Vec3& pos, Vec3& target) {
    float x, y;
    viewTangents(s, x, y);
    Vec3 line = normalizeOrKeep(rotate(head.rot, {x * s.pointX, y * s.pointY, -1}));
    pos = head.pos - line * 0.12f;
    target = head.pos + line * 2.2f;
}

// @0013dcb0  Pose in world space: y = 0 is the floor. *active = false when a controller must not be shown.
Pose fn_0013dcb0_spacePose(const Space* space, XrTime time, bool* active) {
    Screen& s = g_0017c4a8_screen;
    std::lock_guard<std::mutex> lock(s.mutex);
    *active = true;
    Pose head = fn_0013f174_headPose(time);
    if (space->type == XR_REFERENCE_SPACE_TYPE_LOCAL) return mul(Pose{{0, s.eyeHeight, 0}, {0, 0, 0, 1}}, space->offset);
    if (space->type == XR_REFERENCE_SPACE_TYPE_VIEW) return mul(head, space->offset);
    if (space->type != 0) return mul(Pose{{0, 0, 0}, {0, 0, 0, 1}}, space->offset);   // STAGE and LOCAL_FLOOR

    // which hand, and is there a binding for it
    Action* action = space->action;
    XrPath sub = space->subactionPath;
    if (sub == XR_NULL_PATH && action->subactionPaths.size() == 1) sub = action->subactionPaths[0];
    int hand = handOf(sub);
    bool found = false, grip = false;
    XrPath profile = g_0017c6e0_session ? g_0017c6e0_session->interactionProfile : XR_NULL_PATH;
    for (XrPath p : action->bindings[profile]) {                     // operator[]: adds an empty entry for an unknown profile
        const std::string& path = pathString(p);
        int pathHand = path.find("/left/") == std::string::npos ? 1 : 0;
        if (sub != XR_NULL_PATH && pathHand != hand) continue;
        if (sub == XR_NULL_PATH && !found) hand = pathHand;          // no hand asked for: the first binding decides
        grip = path.find("/grip") != std::string::npos || path.find("/palm") != std::string::npos;   // the last binding wins
        found = true;
    }
    *active = found && g_0017c6e0_session && g_0017c6e0_session->state == XR_SESSION_STATE_FOCUSED;

    bool pointing = hand == 1 && s.pointing;
    Vec3 pos, target;
    if (pointing) pointingHand(s, head, pos, target);
    else restingHand(s, head, hand, pos, target);
    Vec3 aim = normalizeOrKeep(target - pos);
    Quat rot = mul(aboutY(atan2f(-aim.x, -aim.z)), aboutX(asinf(clampf(aim.y, -1.0f, 1.0f))));
    if (!pointing) rot = mul(mul(aboutY(s.turn[hand][0]), rot), aboutX(s.turn[hand][1]));

    // after pointing, the hand goes back to its rest place in 0.2 s
    int64_t now = nowNs();
    int64_t last = g_0017c918_handTime[hand];
    g_0017c918_handTime[hand] = now;
    Pose& pointed = g_0017c5d8_pointedPose[hand];
    if (pointing) {
        g_0017c928_pointedBlend[hand] = 1.0f;
        pointed = {pos, rot};
    } else {
        float dt = clampf((float)(now - last) * 1e-9f, 0.0f, 0.1f);
        float b = g_0017c928_pointedBlend[hand] + dt * -5.0f;
        g_0017c928_pointedBlend[hand] = b > 0.0f ? b : 0.0f;
        if (b > 0.0f) {
            float t = b * b * (b * -2.0f + 3.0f);
            Quat q = pointed.rot;
            if (rot.x * q.x + rot.y * q.y + rot.z * q.z + rot.w * q.w < 0.0f) q = {-q.x, -q.y, -q.z, -q.w};
            pos = pos * (1.0f - t) + pointed.pos * t;
            rot = {rot.x + t * (q.x - rot.x), rot.y + t * (q.y - rot.y), rot.z + t * (q.z - rot.z), rot.w + t * (q.w - rot.w)};
            float l = std::sqrt(rot.x * rot.x + rot.y * rot.y + rot.z * rot.z + rot.w * rot.w);   // not tested for 0
            rot = {rot.x / l, rot.y / l, rot.z / l, rot.w / l};
        }
    }
    if (grip) {                                                      // from the aim pose to the grip (or palm) pose
        pos = pos + rotate(rot, {hand == 0 ? 0.0097f : -0.0097f, -0.031f, 0.0746f});
        rot = mul(rot, Quat{0.5f, 0, 0, 0.8660254f});                // 60 degrees about X
    }
    return mul(Pose{pos, rot}, space->offset);
}

// @0013ebd0
extern "C" XrResult xrLocateViews(XrSession, const XrViewLocateInfo* info, XrViewState* state, uint32_t capacity,
                                  uint32_t* count, XrView* views) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    if (info->viewConfigurationType != XR_VIEW_CONFIGURATION_TYPE_PRIMARY_STEREO) return XR_ERROR_VIEW_CONFIGURATION_TYPE_UNSUPPORTED;
    bool active;
    Pose base = fn_0013dcb0_spacePose((const Space*)info->space, info->displayTime, &active);
    state->viewStateFlags = active ? XR_VIEW_STATE_ORIENTATION_VALID_BIT | XR_VIEW_STATE_POSITION_VALID_BIT |
                                     XR_VIEW_STATE_ORIENTATION_TRACKED_BIT | XR_VIEW_STATE_POSITION_TRACKED_BIT : 0;
    const Screen& s = g_0017c4a8_screen;
    std::lock_guard<std::mutex> l(g_0017c4a8_screen.mutex);
    Pose head = fn_0013f174_headPose(info->displayTime);
    float x, y;
    viewTangents(s, x, y);
    float half = s.viewer ? clampf(s.ipdMm * 0.0005f, 0.025f, 0.038f) : 0.0f;   // without a viewer both eyes are in one place
    if (!count) return XR_ERROR_VALIDATION_FAILURE;
    *count = 2;
    if (capacity == 0) return XR_SUCCESS;
    if (capacity == 1) return XR_ERROR_SIZE_INSUFFICIENT;
    Pose toBase = inverse(base);
    float across = atanf(x), up = atanf(y);
    for (int eye = 0; eye < 2; eye++) {
        Pose p = mul(toBase, mul(head, Pose{{eye == 0 ? -half : half, 0, 0}, {0, 0, 0, 1}}));
        views[eye].pose.orientation = {p.rot.x, p.rot.y, p.rot.z, p.rot.w};
        views[eye].pose.position = {p.pos.x, p.pos.y, p.pos.z};
        views[eye].fov = {-across, across, up, -up};
    }
    return XR_SUCCESS;
}

// @0013f174  Head pose in world space. Screen mutex held.
Pose fn_0013f174_headPose(XrTime time) {
    const Screen& s = g_0017c4a8_screen;
    Quat look = aboutX(s.pitch), rot;
    if ((!s.gyro && !s.viewer) || !s.sensorValid) {
        rot = mul(aboutY(s.yaw), look);                              // finger or stick only
    } else {
        Quat q = s.sensorRot;
        float rate = length(s.sensorRate);
        if (rate > 0.02f) {                                          // predict, at most 50 ms ahead
            float dt = clampf((float)(time - s.sensorTime) * 1e-9f, 0.0f, 0.05f);
            q = mul(q, aboutHalf(s.sensorRate * (1.0f / rate), rate * dt * 0.5f));
        }
        float half = s.rotation == 1 ? -0.7853981f : s.rotation == 3 ? 0.7853981f : s.rotation == 2 ? 1.5707964f : 0.0f;
        // sensor space has Z up, and the picture is turned with the display
        q = mul(Quat{-0.70710677f, 0, 0, 0.70710677f}, mul(q, aboutHalf({0, 0, 1}, half)));
        rot = mul(aboutY(s.yaw - s.sensorYaw), q);
        if (fabsf(s.pitch) > 0.0001f) rot = mul(rot, look);
    }
    rot = normalizeOrIdentity(rot);
    const Vec3 neck{0, 0.075f, -0.08f};                              // from the neck to the eyes
    return {rotate(rot, neck) + Vec3{0, s.eyeHeight - 0.075f, 0.08f}, rot};
}
