// Head and hand poses for the home app, menu toggle, vibration, pointer test.
#include <math.h>
#include <time.h>

#include "globals.h"
#include "mathx.h"

static WirePose toWire(const HandAnchor& p) {
    return {p.pos, p.rot.w, p.rot.x, p.rot.y, p.rot.z};
}

// 00150d2c
// Sends message 1e with the head, both hands and the window the home app is moving, and keeps the
// same poses for the menu (part 2). The last known head is used when the runtime gives none. A hand
// without a pose is put 22 cm beside, 35 cm below and 35 cm in front of the head.
// Ghidra shows the packet as single stack variables; the order here is from 001510b0..00151308.
void fn_00150d2c_sendHeadAndHands(XrTime time) {
    HandAnchor head{{g_001a4438, g_0018f4a8, g_001a443c}, {g_001a4440, g_001a4444, g_001a4448, g_0018f4ac}};
    auto locate = REAL_XR(xrLocateSpace);
    XrSpaceLocation location{XR_TYPE_SPACE_LOCATION};
    if (locate && g_0019a4e0 && g_0019a4d8 && XR_SUCCEEDED(locate(g_0019a4e0, g_0019a4d8, time, &location)) &&
        (location.locationFlags & XR_SPACE_LOCATION_POSITION_VALID_BIT)) {  // the orientation bit is not tested
        head.pos = vec3(location.pose.position);
        head.rot = quat(location.pose.orientation);
    }
    g_001a4438 = head.pos.x;
    g_0018f4a8 = head.pos.y;
    g_001a443c = head.pos.z;
    g_001a4440 = head.rot.x;
    g_001a4444 = head.rot.y;
    g_001a4448 = head.rot.z;
    g_0018f4ac = head.rot.w;

    for (int hand = 0; hand < 2; ++hand) {
        const ControllerInput& c = g_0019a610[hand];
        HandAnchor& grip = g_001a4628[hand];
        if (c.gripValid) {
            grip = {c.gripPos, c.gripRot};
        } else if (c.aimValid) {
            grip = {c.aimPos, c.aimRot};
        } else {
            grip.pos = add(head.pos, rotate(head.rot, {hand ? 0.22f : -0.22f, -0.35f, -0.35f}));
            grip.rot = head.rot;
        }
    }
    for (int hand = 0; hand < 2; ++hand) {
        const ControllerInput& c = g_0019a610[hand];
        const HandAnchor aim = c.aimValid ? HandAnchor{c.aimPos, c.aimRot} : g_001a4628[hand];
        g_001a4660[hand] = aim;
        g_001a4930[hand].pos = aim.pos;
        g_001a4930[hand].rot = aim.rot;
        g_001a4930[hand].valid = c.aimValid;
        g_001a4930[hand].trigger = c.trigger;
        g_001a4930[hand].stickY = c.stickY;
    }
    g_001a4980 = head.pos;
    g_001a4990 = static_cast<double>(nowMs()) * 0.001;

    HeadHandsPacket packet;
    packet.head = toWire(head);
    packet.grip[0] = toWire(g_001a4628[0]);
    packet.grip[1] = toWire(g_001a4628[1]);
    packet.aim[0] = toWire(g_001a4660[0]);
    packet.aim[1] = toWire(g_001a4660[1]);
    packet.pointingHand = static_cast<float>(g_0019b70c + 2);
    packet.stickY = g_0019a610[g_0019b70c].stickY;
    packet.zero94 = 0.0f;
    {
        std::lock_guard<std::mutex> lock(g_0018f648);
        const auto& grab = reinterpret_cast<const SceneGrabFields&>(g_0018f670);
        packet.grabbedId = (!grab.requested && grab.active) ? static_cast<float>(grab.id) : 0.0f;
        packet.grabbedPose = toWire({grab.pos, grab.rot});
        packet.grabFrames = static_cast<float>(grab.frames);
    }
    fn_00130308_sendMessage(0x1e, &packet, sizeof packet);
}

// 00151594
// Opens or closes the menu. Message 2 tells the home app.
void fn_00151594_toggleMenu(XrTime time) {
    const bool wasOpen = g_0019a760;
    g_0019a720 = nowMs();
    g_0019a760 = !wasOpen;
    if (!wasOpen) {
        fn_00143314_placeMenu(time);
        g_0019b710.cursorValid = 0;
        g_0019b710.cursorAlpha = 0;
        g_0019b69c.panel = -1;
        if (g_0019a798 == 6 && time > 0 && !g_001a4414) fn_00150d2c_sendHeadAndHands(time);
        uint8_t open = 1;
        fn_00130308_sendMessage(2, &open, 1);
        g_0019a7b0 = nowMs();
    } else {
        g_0019b69c.panel = -1;
        uint8_t open = 0;
        fn_00130308_sendMessage(2, &open, 1);
        g_0019a7b0 = 0;
    }
    LOGI("In-game Metulas 3D Menu toggled -> %s", wasOpen ? "CLOSED" : "OPEN");
}

// 00151704
// Short vibration. amplitude in s0, hand in w0, duration in x1.
void fn_00151704_vibrate(float amplitude, unsigned hand, XrDuration duration) {
    if (hand > 1 || !g_0019a3c0 || !g_0019a4f8.haptic[hand] || !g_0019a709) return;
    auto apply = REAL_XR(xrApplyHapticFeedback);
    if (!apply) return;
    XrHapticActionInfo info{XR_TYPE_HAPTIC_ACTION_INFO};
    info.action = g_0019a4f8.haptic[hand];
    XrHapticVibration vibration{XR_TYPE_HAPTIC_VIBRATION};
    vibration.duration = duration;
    vibration.frequency = XR_FREQUENCY_UNSPECIFIED;
    vibration.amplitude = fmaxf(fminf(amplitude, 1.0f), 0.0f);
    apply(g_0019a3c0, &info, reinterpret_cast<const XrHapticBaseHeader*>(&vibration));
}

// 00151824
// out[i] = a[i] blended towards b[i] by t (s0), for i = first .. last. The shorter way around.
void fn_00151824_blendHandPose(float t, HandPoseJoint* out, const HandPoseJoint* a, const HandPoseJoint* b, int first, int last) {
    for (int i = first; i <= last; ++i) {
        out[i].p = add(a[i].p, mul(sub(b[i].p, a[i].p), t));
        Quat p = a[i].q, q = b[i].q;
        if (p.x * q.x + p.y * q.y + p.z * q.z + p.w * q.w < 0.0f) q = {-q.x, -q.y, -q.z, -q.w};
        Quat r{p.x + t * (q.x - p.x), p.y + t * (q.y - p.y), p.z + t * (q.z - p.z), p.w + t * (q.w - p.w)};
        float length = sqrtf(r.x * r.x + r.y * r.y + r.z * r.z + r.w * r.w);
        if (length > 1e-6f) r = {r.x / length, r.y / length, r.z / length, r.w / length};
        else r = {0.0f, 0.0f, 0.0f, 1.0f};
        out[i].q = r;
    }
}

// 00151a54
// Rotation whose x and y axes are the given unit vectors; z is their cross product.
// x in s0..s2, y in s3..s5; returns four floats in s0..s3 (Ghidra shows only the first and glues
// the function to the error path of 00151924).
Quat fn_00151a54_quatFromAxes(Vec3 x, Vec3 y) {
    const Vec3 z{x.y * y.z - x.z * y.y, x.z * y.x - x.x * y.z, x.x * y.y - x.y * y.x};
    const float trace = x.x + y.y + z.z;
    if (trace > 0.0f) {
        float s = sqrtf(trace + 1.0f) * 2.0f;
        return {(y.z - z.y) / s, (z.x - x.z) / s, (x.y - y.x) / s, s * 0.25f};
    }
    if (x.x > y.y && x.x > z.z) {
        float s = sqrtf(x.x + 1.0f - y.y - z.z) * 2.0f;
        return {s * 0.25f, (x.y + y.x) / s, (x.z + z.x) / s, (y.z - z.y) / s};
    }
    if (y.y > z.z) {
        float s = sqrtf(y.y + 1.0f - x.x - z.z) * 2.0f;
        return {(x.y + y.x) / s, s * 0.25f, (y.z + z.y) / s, (z.x - x.z) / s};
    }
    float s = sqrtf(z.z + 1.0f - x.x - y.y) * 2.0f;
    return {(x.z + z.x) / s, (y.z + z.y) / s, s * 0.25f, (x.y - y.x) / s};
}

// Inlined. (0, 1, 0) when the vector is too short; for the x axis as well, which then gives a
// meaningless rotation.
static Vec3 unitOrUp(Vec3 v) {
    float length = sqrtf(dot(v, v));
    return length > 1e-6f ? mul(v, 1.0f / length) : Vec3{0.0f, 1.0f, 0.0f};
}

// Point of a window in world space; x along the arc, y along the tilted height.
static Vec3 windowPoint(const SceneQuadFields& w, float x, float y) {
    const float sinTilt = sinf(w.tilt), cosTilt = cosf(w.tilt);
    Vec3 p{x, y * cosTilt, y * sinTilt};
    if (w.radius > 0.0f) {
        const float r = w.radius - y * sinTilt;
        p.x = r * sinf(x / w.radius);
        p.z = w.radius - r * cosf(x / w.radius);
    }
    const float* m = w.world.m;
    return {m[12] + m[4] * p.y + m[0] * p.x + m[8] * p.z,
            m[13] + m[5] * p.y + m[1] * p.x + m[9] * p.z,
            m[14] + m[6] * p.y + m[2] * p.x + m[10] * p.z};
}

// 00151b88
// Meets a ray (origin s0..s2, direction s3..s5) with the menu windows. A bent window is tested as
// 24 flat pieces. Only hits from the front at 2 cm or more count.
//   onlyId <  0: windows that take the pointer; the nearest one (distance + sortBias) wins.
//   onlyId >= 0: windows of that onlyId without regard to their edges; the piece whose edge is the
//              least far away wins. Used while dragging.
SceneHit fn_00151b88_hitScene(Vec3 origin, Vec3 direction, int onlyId) {
    SceneHit hit{-1, 1e9f, 0.0f, 0.0f, {0, 0, 0}, {0, 0, 0, 1.0f}};
    float nearest = 1e9f;
    const int count = g_0019b7a8.count;
    for (int i = 0; i < count; ++i) {
        const SceneQuadFields& w = fields(g_0019b7a8.quads[i]);
        if (onlyId < 0 ? !w.interactive : w.id != onlyId) continue;
        const int pieces = w.radius > 0.0f ? 24 : 1;
        float leastOutside = 1e9f;
        Vec3 corner = windowPoint(w, w.x0, w.y1);
        for (int k = 0; k < pieces; ++k) {
            const float xa = w.x0 + (w.x1 - w.x0) * static_cast<float>(k) / static_cast<float>(pieces);
            const float xb = w.x0 + (w.x1 - w.x0) * static_cast<float>(k + 1) / static_cast<float>(pieces);
            const Vec3 next = windowPoint(w, xb, w.y1);
            const Vec3 right = sub(next, corner);
            const Vec3 down = sub(windowPoint(w, xa, w.y0), corner);
            const Vec3 start = corner;
            corner = next;

            const Vec3 normal = cross(down, right);
            const float slope = dot(direction, normal);
            if (!(slope < 0.0f)) continue;
            const float t = dot(sub(start, origin), normal) / slope;
            if (!(t >= 0.02f)) continue;
            const Vec3 point = add(origin, mul(direction, t));
            const Vec3 d = sub(point, start);
            const float a = dot(right, d) / dot(right, right);
            const float b = dot(down, d) / dot(down, down);
            if (onlyId < 0) {
                // neighbouring pieces overlap a little so that no gap opens between them
                const float low = k != 0 ? -0.004f : 0.0f;
                const float high = k < pieces - 1 ? 1.004f : 1.0f;
                if (!(a >= low && a <= high && b >= 0.0f && b <= 1.0f)) continue;
            }
            const float outside = fmaxf(-a, 0.0f) + fmaxf(a - 1.0f, 0.0f);
            const float order = t + w.sortBias;
            if (onlyId < 0 ? !(order < nearest) : !(outside < leastOutside)) continue;
            nearest = order;
            leastOutside = outside;
            hit.quad = i;
            hit.distance = t;
            hit.u = fmaxf(fminf((a + static_cast<float>(k)) / static_cast<float>(pieces), 0.9995f), 0.0f);
            hit.v = fmaxf(fminf(b, 0.9995f), 0.0f);
            hit.pos = point;
            hit.rot = fn_00151a54_quatFromAxes(unitOrUp(right), unitOrUp(mul(down, -1.0f)));
        }
    }
    return hit;
}

// 00151450
// Lambda of xrSuggestInteractionProfileBindings: adds one binding of our own when the path exists.
// Called from 00131018; the same body is inlined as 00130ed4 in part 1.
void fn_00151450_addBinding(const BindingAdder* self, XrAction action, const char* path) {
    if (!action) return;
    XrPath out = XR_NULL_PATH;
    if (XR_SUCCEEDED((*self->toPath)(*self->instance, path, &out))) self->out->push_back({action, out});
}
