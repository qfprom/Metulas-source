// Poses for the game: world scale, height offset and bare hands in the place of controllers.
#include <cmath>
#include "common.h"

// @0014a4d4: true for a known reference space that is not VIEW. Spaces of actions are not in the map.
bool fn_0014a4d4_isFloorSpace(XrSpace space) {
    std::lock_guard<std::mutex> lock(g_001a45b0);
    auto it = g_001a45d8.find((uint64_t)space);
    return it != g_001a45d8.end() && it->second != XR_REFERENCE_SPACE_TYPE_VIEW;
}

// @00149f90: if `space` is an action space of the game and the hand is a tracked bare hand, its pose replaces the
// answer of the runtime. Flags become "valid and tracked". Otherwise nothing is written.
void fn_00149f90_bareHandPose(XrSpace space, XrSpace base, XrTime time, XrSpaceLocationFlags* flags, XrPosef* pose,
                              void* next) {
    GameSpace g;
    uint8_t role = kRoleNone;
    int hand = -1;
    {
        std::lock_guard<std::mutex> lock(g_0019aa20);
        auto it = g_0019aa70.find(space);
        if (it == g_0019aa70.end()) return;
        g = it->second;
        auto a = g_0019aa48.find(g.action);
        if (a != g_0019aa48.end()) {
            role = a->second.role;
            hand = a->second.hand;
        }
    }
    if (g.detached) {                                   // a controller that lies on the table: hidden with bare hands
        auto seen = [](int h) { std::lock_guard<std::mutex> lock(g_0019a850); return g_0019a878[h].tracked != 0; };
        if (seen(0) || seen(1)) *flags = 0;
        return;
    }
    if (g.hand >= 0) hand = g.hand;
    if ((uint32_t)hand > 1) return;

    Vec3 handPos, velocity;
    Quat handRot;
    {
        std::lock_guard<std::mutex> lock(g_0019a850);
        const BareHand& b = g_0019a878[hand];
        if (!b.tracked) return;
        const bool aim = role == kRoleAimPose;          // every other role gets the grip pose
        handPos = aim ? b.aimPos : b.gripPos;
        handRot = aim ? b.aimRot : b.gripRot;
        velocity = b.velocity;
    }
    Quat own = quat(g.pose.orientation);
    if (own.x * own.x + own.y * own.y + own.z * own.z + own.w * own.w < 0.1f) own = Quat{};
    Vec3 pos = handPos + rotate(handRot, vec(g.pose.position));
    Quat rot = mul(handRot, own);

    // All of this is relative to g_0019a4d8. Without an answer below it is used unchanged.
    if (g_0019a4d8 != base && g_0019a4d8) {
        PFN_xrLocateSpace locate = REAL(xrLocateSpace);
        if (time < 1) time = g_0019b798;
        if (locate && time > 0) {
            XrSpaceLocation l = {XR_TYPE_SPACE_LOCATION};
            if (locate(g_0019a4d8, base, time, &l) >= 0 && (l.locationFlags & XR_SPACE_LOCATION_POSITION_VALID_BIT)) {
                const Quat q = quat(l.pose.orientation);
                pos = vec(l.pose.position) + fn_001446f8_rotate(q, pos);
                rot = fn_0014475c_mul(q, rot);
                velocity = fn_001446f8_rotate(q, velocity);
            }
        }
    }
    pose->position = {pos.x, pos.y, pos.z};
    pose->orientation = {rot.x, rot.y, rot.z, rot.w};
    *flags = XR_SPACE_LOCATION_ORIENTATION_VALID_BIT | XR_SPACE_LOCATION_POSITION_VALID_BIT |
             XR_SPACE_LOCATION_ORIENTATION_TRACKED_BIT | XR_SPACE_LOCATION_POSITION_TRACKED_BIT;
    for (auto* n = (XrBaseOutStructure*)next; n; n = n->next) {
        if (n->type != XR_TYPE_SPACE_VELOCITY) continue;
        auto* v = (XrSpaceVelocity*)n;
        v->linearVelocity = {velocity.x, velocity.y, velocity.z};
        v->angularVelocity = {0.0f, 0.0f, 0.0f};
        v->velocityFlags |= XR_SPACE_VELOCITY_LINEAR_VALID_BIT | XR_SPACE_VELOCITY_ANGULAR_VALID_BIT;
    }
    if (!g_0019aa11[hand]) {
        g_0019aa11[hand] = true;
        LOGI("Synthesizing bare hand %d pose into game xrLocateSpace! (role=%d pos=%.2f,%.2f,%.2f)", hand, role,
             (double)pos.x, (double)pos.y, (double)pos.z);
    }
}

// @00149d8c
EXPORT xrLocateSpace(XrSpace space, XrSpace base, XrTime time, XrSpaceLocation* out) {
    PFN_xrLocateSpace f = REAL(xrLocateSpace);
    if (!f) return XR_ERROR_FUNCTION_UNSUPPORTED;
    const XrResult r = f(space, base, time, out);
    if (!out || r < 0) return r;
    if (time > 0) fn_0012e6d8_updateBareHands(1.0f / 72.0f, time);
    fn_00149f90_bareHandPose(space, base, time, &out->locationFlags, &out->pose, out->next);

    const float scale = g_0019a7a4;
    float height = 0.0f;
    if (fn_0014a4d4_isFloorSpace(base) && !fn_0014a4d4_isFloorSpace(space)) height = g_0019a7a8;
    const bool scaled = fabsf(scale - 1.0f) > 0.0005f;
    if (scaled || fabsf(height) > 0.0005f) {
        const float inv = 1.0f / scale;
        if (out->locationFlags & XR_SPACE_LOCATION_POSITION_VALID_BIT) {
            XrVector3f& p = out->pose.position;
            p = {inv * p.x, height + inv * p.y, inv * p.z};
        }
        if (scaled)
            for (auto* n = (XrBaseOutStructure*)out->next; n; n = n->next) {
                auto* v = (XrSpaceVelocity*)n;
                if (n->type == XR_TYPE_SPACE_VELOCITY && (v->velocityFlags & XR_SPACE_VELOCITY_LINEAR_VALID_BIT))
                    v->linearVelocity = {v->linearVelocity.x * inv, v->linearVelocity.y * inv, v->linearVelocity.z * inv};
            }
    }
    return r;
}

// @0014a5f4. Differences to xrLocateSpace: the hands are only updated when they never were before
// (g_0019a9b8 == 0), and velocities in the chain are neither replaced nor scaled.
EXPORT xrLocateSpaces(XrSession session, const XrSpacesLocateInfo* info, XrSpaceLocations* out) {
    PFN_xrLocateSpaces f = REAL(xrLocateSpaces);
    if (!f) return XR_ERROR_FUNCTION_UNSUPPORTED;
    const XrResult r = f(session, info, out);
    if (!out || !info || r < 0 || !out->locations) return r;
    if (g_0019a9b8 == 0 && info->time > 0) fn_0012e6d8_updateBareHands(1.0f / 72.0f, info->time);
    for (uint32_t i = 0; i < out->locationCount && i < info->spaceCount; ++i)
        fn_00149f90_bareHandPose(info->spaces[i], info->baseSpace, info->time, &out->locations[i].locationFlags,
                                 &out->locations[i].pose, nullptr);

    const float scale = g_0019a7a4, offset = g_0019a7a8;
    if (fabsf(scale - 1.0f) > 0.0005f || fabsf(offset) > 0.0005f) {
        const bool world = fn_0014a4d4_isFloorSpace(info->baseSpace);
        const float inv = 1.0f / scale;
        for (uint32_t i = 0; i < out->locationCount && i < info->spaceCount; ++i) {
            XrSpaceLocationData& l = out->locations[i];
            if (!(l.locationFlags & XR_SPACE_LOCATION_POSITION_VALID_BIT)) continue;
            const float height = world && !fn_0014a4d4_isFloorSpace(info->spaces[i]) ? offset : 0.0f;
            XrVector3f& p = l.pose.position;
            p = {inv * p.x, height + inv * p.y, inv * p.z};
        }
    }
    return r;
}
