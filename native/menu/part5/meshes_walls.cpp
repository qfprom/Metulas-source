// Shapes of the drawn hands and controllers, and the "walls" (boundary and view of the room).
#include <cmath>
#include <cstring>
#include <sys/system_properties.h>

#include "globals.h"
#include "mathx.h"

// Inlined: unit vector, or `instead` when v is (nearly) zero.
static Vec3 unitOr(Vec3 v, Vec3 instead, float shortest = 1e-6f) {
    const float length = sqrtf(dot(v, v));
    return length > shortest ? mul(v, 1.0f / length) : instead;
}

// 0015d81c
// Lambda: adds a tube from joint A to joint B, 5 rings of 8 corners, open at both ends. Every ring is bound to both
// joints in proportion. flat < 1 does not make the tube flat: the direction is made a unit vector again after the
// squeeze, so the corners only move closer together on two sides. Kept as it is.
// s0, s1 radii, s2 flat; Ghidra shows them as the last parameters.
void fn_0015d81c_addTube(float radiusA, float radiusB, float flat, HandMeshBuilder* b, int jointA, int jointB) {
    const Vec3 from = b->joints[jointA], to = b->joints[jointB];
    const Vec3 along = sub(to, from);
    const Vec3 dir = unitOr(along, {0.0f, 0.0f, -1.0f}, 1e-4f);
    const Vec3 helper = fabsf(dir.y) < 0.9f ? Vec3{0.0f, 1.0f, 0.0f} : Vec3{1.0f, 0.0f, 0.0f};
    const Vec3 side = unitOr(cross(helper, dir), {0.0f, 1.0f, 0.0f});
    const Vec3 up = unitOr(cross(dir, side), {0.0f, 1.0f, 0.0f});
    const size_t first = b->vertices->size();
    for (int ring = 0; ring < 5; ++ring) {
        const float t = static_cast<float>(ring) * 0.25f;
        const float radius = radiusA + t * (radiusB - radiusA);
        for (int i = 0; i < 8; ++i) {
            const float angle = static_cast<float>(i) * 0.125f * 6.2831855f;
            const Vec3 n = unitOr(add(mul(side, cosf(angle)), mul(up, sinf(angle) * flat)), {0.0f, 1.0f, 0.0f});
            b->vertices->push_back({add(add(from, mul(along, t)), mul(n, radius)), n,
                                    {static_cast<float>(jointA), static_cast<float>(jointB), 0.0f, 0.0f},
                                    {1.0f - t, t, 0.0f, 0.0f}});
        }
    }
    for (int ring = 0; ring < 4; ++ring) {
        const int base = static_cast<uint16_t>(first) + ring * 8;  // the numbers wrap beyond 65535
        for (int i = 0; i < 8; ++i) {
            const int next = (i + 1) & 7;
            for (int corner : {i, i + 8, next + 8, i, next + 8, next}) b->indices->push_back(static_cast<uint16_t>(base + corner));
        }
    }
}

// Place of the controller model relative to the grip pose, for the eight models and both hands. 00114ef0
struct ModelPlace { Vec3 pos; Quat rot; };
static const ModelPlace kModelPlaces_00114ef0[8][2] = {
    {{{0.0028f, -0.0178f, -0.0465f}, {-0.4555f, -0.0294f, 0.0969f, 0.8844f}},
     {{-0.0026f, -0.0174f, -0.0466f}, {-0.4572f, 0.029f, -0.1072f, 0.8824f}}},
    {{{0.0017f, -0.0201f, -0.0433f}, {-0.4901f, 0.0015f, 0.0808f, 0.8679f}},
     {{-0.0016f, -0.0196f, -0.0433f}, {-0.4921f, -0.0014f, -0.091f, 0.8658f}}},
    {{{0.0029f, -0.0203f, -0.0496f}, {-0.4979f, -0.0301f, 0.1127f, 0.8594f}},
     {{-0.0027f, -0.0199f, -0.0496f}, {-0.4994f, 0.0302f, -0.123f, 0.8571f}}},
    {{{0.0018f, -0.0194f, -0.0497f}, {-0.4724f, -0.0319f, 0.1236f, 0.8721f}},
     {{-0.0016f, -0.019f, -0.0497f}, {-0.4739f, 0.0317f, -0.1339f, 0.8698f}}},
    {{{0.0044f, -0.0144f, -0.0422f}, {-0.4568f, -0.0111f, -0.0263f, 0.8891f}},
     {{-0.0042f, -0.0139f, -0.0422f}, {-0.4593f, 0.0111f, 0.0159f, 0.8881f}}},
    {{{0.004f, -0.0216f, -0.05f}, {-0.4327f, -0.0864f, 0.1448f, 0.8856f}},
     {{-0.0038f, -0.0211f, -0.05f}, {-0.4336f, 0.0856f, -0.1552f, 0.8835f}}},
    {{{-0.0112f, -0.0235f, -0.0487f}, {-0.4979f, -0.0301f, 0.1127f, 0.8594f}},
     {{0.0113f, -0.0234f, -0.0486f}, {-0.4994f, 0.0302f, -0.123f, 0.8571f}}},
    {{{0.0106f, -0.0175f, -0.0549f}, {-0.4504f, -0.1277f, 0.1113f, 0.8766f}},
     {{-0.0103f, -0.017f, -0.0549f}, {-0.4511f, 0.1272f, -0.1218f, 0.8749f}}},
};

// Inlined: column by column.
static Mat4 poseMatrix(Quat q, Vec3 p) {
    return {{1 - 2 * (q.y * q.y + q.z * q.z), 2 * (q.x * q.y + q.z * q.w), 2 * (q.x * q.z - q.y * q.w), 0,
             2 * (q.x * q.y - q.z * q.w), 1 - 2 * (q.x * q.x + q.z * q.z), 2 * (q.y * q.z + q.x * q.w), 0,
             2 * (q.x * q.z + q.y * q.w), 2 * (q.y * q.z - q.x * q.w), 1 - 2 * (q.x * q.x + q.y * q.y), 0,
             p.x, p.y, p.z, 1}};
}

// 0015e550
// Where the controller model is drawn. On a headset whose model name contains "Quest 3" and with a valid grip pose the
// place comes from the table (an unknown model number counts as 2). Otherwise 3.5 cm behind the aim pose, or behind the
// grip pose without an aim pose, even when that one is not valid either.
Mat4 fn_0015e550_controllerMatrix(const ControllerInput* c, uint32_t hand) {
    if (c->gripValid) {
        const uint32_t model = g_0018f904;
        if (g_0018f4a0 < 0) {
            char name[PROP_VALUE_MAX] = {};
            __system_property_get("ro.product.model", name);
            g_0018f4a0 = strstr(name, "Quest 3") != nullptr;
        }
        if (g_0018f4a0 == 1) {
            const ModelPlace& place = kModelPlaces_00114ef0[model > 7 ? 2 : model][hand];
            return poseMatrix(mul(c->gripRot, place.rot), add(c->gripPos, rotate(c->gripRot, place.pos)));
        }
    }
    const Vec3 pos = c->aimValid ? c->aimPos : c->gripPos;
    const Quat rot = c->aimValid ? c->aimRot : c->gripRot;
    return poseMatrix(rot, add(pos, rotate(rot, {0.0f, 0.0f, 0.035f})));
}

// 0015e908
// Turns about a point and then moves: T(pivot + move) * R * T(-pivot). Three full matrix products in the binary.
// pivot s0..s2, rotation s3..s6, move on the stack.
Mat4 fn_0015e908_aboutPivot(Vec3 pivot, Quat rotation, Vec3 move) {
    return poseMatrix(rotation, sub(add(pivot, move), rotate(rotation, pivot)));
}

// 0015eb2c
// Walls around a user without a drawn boundary: circle of 1 m with 48 corners around the head (s0 x, s2 z; y is not used).
void fn_0015eb2c_circleAroundHead(Vec3 head) {
    RoomWalls& w = g_001a4e88;
    w.polygon.clear();
    for (int i = 0; i < 48; ++i) {
        const float angle = static_cast<float>(i) * 0.1308997f;
        w.polygon.push_back({head.x + cosf(angle), head.z + sinf(angle)});
    }
    for (float& distance : w.lastDistance) distance = 9.0f;
    reinterpret_cast<float&>(w.rest[0x10]) = 0.0f;  // +64 g_001a4eec, stillSeconds in part 3
    w.b02 = true;                                   // hasPolygon
    w.b03 = false;                                  // outside
}

// 0015ed88
// Switches the view of the room. The first call with `on` creates the objects; that is tried only once.
// Returns whether the view runs now.
bool fn_0015ed88_passthrough(bool on) {
    fn_0014dab8_loadRuntime();
    if (!g_001a4480) return false;
    PFN_xrGetInstanceProcAddr get = g_001a4470;
    if (!get) get = reinterpret_cast<PFN_xrGetInstanceProcAddr>(dlsym(g_001a4480, "xrGetInstanceProcAddr"));
    if (!get || !g_0019a4ce) return false;
    RoomWalls& w = g_001a4e88;
    bool& tried = w.b04;    // passthroughTried in part 3
    bool& running = w.b05;  // passthroughOn in part 3
    const auto find = [get](const char* name) {
        PFN_xrVoidFunction f = nullptr;
        get(g_0019a3b8, name, &f);
        return f;
    };
    if (on && !tried) {
        tried = true;
        auto create = reinterpret_cast<PFN_xrCreatePassthroughFB>(find("xrCreatePassthroughFB"));
        auto createLayer = reinterpret_cast<PFN_xrCreatePassthroughLayerFB>(find("xrCreatePassthroughLayerFB"));
        XrPassthroughCreateInfoFB info{XR_TYPE_PASSTHROUGH_CREATE_INFO_FB};
        info.flags = XR_PASSTHROUGH_IS_RUNNING_AT_CREATION_BIT_FB;
        XrResult result = create ? create(g_0019a3c0, &info, &w.passthrough) : XR_ERROR_FUNCTION_UNSUPPORTED;
        if (XR_SUCCEEDED(result)) {
            XrPassthroughLayerCreateInfoFB layer{XR_TYPE_PASSTHROUGH_LAYER_CREATE_INFO_FB};
            layer.passthrough = w.passthrough;
            layer.flags = XR_PASSTHROUGH_IS_RUNNING_AT_CREATION_BIT_FB;
            layer.purpose = XR_PASSTHROUGH_LAYER_PURPOSE_RECONSTRUCTION_FB;
            result = createLayer ? createLayer(g_0019a3c0, &layer, &w.passthroughLayer) : XR_ERROR_FUNCTION_UNSUPPORTED;
        }
        if (XR_SUCCEEDED(result)) {
            running = w.passthroughLayer != XR_NULL_HANDLE;
        } else {
            running = false;
            w.passthroughLayer = XR_NULL_HANDLE;
        }
        LOGI("walls: room view %d", result);
    }
    if (!w.passthroughLayer) return false;
    if (running != on) {
        auto start = reinterpret_cast<PFN_xrPassthroughStartFB>(find("xrPassthroughStartFB"));
        auto pause = reinterpret_cast<PFN_xrPassthroughPauseFB>(find("xrPassthroughPauseFB"));
        auto call = on ? start : pause;
        if (call && XR_SUCCEEDED(call(w.passthrough))) running = on;
    }
    return running;
}
