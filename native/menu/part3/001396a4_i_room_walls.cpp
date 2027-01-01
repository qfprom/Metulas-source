// xrEndFrame, stage i: 0013effc..00140b24. Walls around the play area ("METULAS_GAME_WALLS").
// Up to four glowing wall pieces appear near the head and the hands. When the head leaves the area, the game is
// replaced by the camera picture of the room. All of this works in STAGE space.
#include "001396a4_frame.h"

const int kWallW = 512, kWallH = 768;                                  // pixels of 1.6 m x 2.4 m

// @0013f1b8..0013f880. Grid of 64 pixels (0.2 m) that fades out at the sides and at the upper edge.
static void fillWallImage() {
    const RoomWallsFields& R = (RoomWallsFields&)g_001a4e88;
    std::vector<uint8_t> px(kWallW * kWallH * 4);
    for (int row = 0; row < kWallH; row++) {
        const float y = (float)row + 0.5f, dy = fabsf(fmodf(y, 64.0f) - 32.0f);
        const float lineY = 1.0f - clampf(dy - 2.6f, 0, 1), glowY = expf(dy * -0.13f);
        const float fade = fminf(y / 215.04001f, 1.0f);
        for (int col = 0; col < kWallW; col++) {
            const float x = (float)col + 0.5f, dx = fabsf(fmodf(x, 64.0f) - 32.0f);
            const float line = fmaxf(1.0f - clampf(dx - 2.6f, 0, 1), lineY), glow = fmaxf(expf(dx * -0.13f), glowY);
            const float side = fabsf(x * 0.001953125f * 2.0f - 1.0f), middle = 1.0f - side * side;
            const float v = fade * middle * middle * fmaxf(glow * 0.16f, line) * 255.0f;
            uint8_t* o = &px[(row * kWallW + col) * 4];
            if (g_0019a4cb) {                                          // the colour comes from the layer
                o[0] = o[1] = o[2] = o[3] = (uint8_t)roundI(v);
            } else {
                o[0] = (uint8_t)roundI(R.r * v);
                o[1] = (uint8_t)roundI(R.g * v);
                o[2] = (uint8_t)roundI(R.b * v);
                o[3] = (uint8_t)roundI(v);
            }
        }
    }
    if (const XrSwapchain chain = g_0019a348) {
        const auto acquire = REAL_XR(xrAcquireSwapchainImage);
        const auto wait    = REAL_XR(xrWaitSwapchainImage);
        const auto release = REAL_XR(xrReleaseSwapchainImage);
        uint32_t index = 0;
        const XrSwapchainImageAcquireInfo ai{XR_TYPE_SWAPCHAIN_IMAGE_ACQUIRE_INFO};
        const XrSwapchainImageWaitInfo wi{XR_TYPE_SWAPCHAIN_IMAGE_WAIT_INFO, nullptr, kImageTimeout};
        const XrSwapchainImageReleaseInfo ri{XR_TYPE_SWAPCHAIN_IMAGE_RELEASE_INFO};
        if (acquire && wait && release && acquire(chain, &ai, &index) >= 0) {
            if (wait(chain, &wi) >= 0) {
                if (g_0019a3c8 == 2) {
                    if (index < g_0019a398.size()) fn_0015d48c_uploadVkImage(g_0019a398[index], kWallW, kWallH, px.data(), false);
                } else if (g_0019a3c8 == 1 && index < g_0019a368.size()) {
                    std::vector<uint8_t> flipped;
                    m1396a4_uploadGles(g_0019a368[index], 0, kWallW, kWallH, px.data(), flipped);
                }
            }
            release(chain, &ri);
        }
    }
    g_0019a3b1 = true;                                                 // only one try, and only one image of the swapchain
}

struct Nearest {                          // place on the boundary next to a point
    float distance = 1e9f;
    float along = 0;                      // metres from the first corner
    Vec2 at{0, 0};                        // x and z
    Vec2 dir{0, 0};                       // of the edge, length 1
};

// awayFrom: only edges that stand at an angle of more than 53 degrees to this direction (|cos| < 0.6)
static Nearest nearestEdge(const std::vector<Vec2>& poly, float x, float z, const Vec2* awayFrom) {
    Nearest n;
    float start = 0;
    for (size_t i = 0; i < poly.size(); i++) {
        const Vec2 a = poly[i], b = poly[i + 1 < poly.size() ? i + 1 : 0];
        const float len = hypotf(b.x - a.x, b.y - a.y);
        if (!(len >= 0.0001f)) continue;
        const Vec2 d{(b.x - a.x) / len, (b.y - a.y) / len};
        if (!awayFrom || fabsf(awayFrom->x * d.x + awayFrom->y * d.y) < 0.6f) {
            const float s = fmaxf(fminf((z - a.y) * d.y + d.x * (x - a.x), len), 0.0f);
            const float dist = hypotf((x - a.x) - d.x * s, (z - a.y) - s * d.y);
            if (dist < n.distance) n = {dist, start + s, {a.x + d.x * s, a.y + d.y * s}, d};
        }
        start += len;
    }
    return n;
}

static bool insidePolygon(const std::vector<Vec2>& poly, float x, float z) {       // even-odd rule
    bool in = false;
    for (size_t i = 0, k = poly.size() - 1; i < poly.size(); k = i++) {
        const Vec2 a = poly[i], b = poly[k];
        if ((b.y <= z) == (z < a.y) && x < a.x + (z - a.y) * (b.x - a.x) / (b.y - a.y)) in = !in;
    }
    return in;
}

// Pose spaces that the game made for its own hands: [0] grip, [1] aim
// @0013f9b8..0013fa5c
static void gameHandSpaces(XrSpace out[2][2]) {
    std::lock_guard<std::mutex> lock(g_0019aa20);
    for (const auto& s : g_0019aa70) {
        if (s.second.detached) continue;
        const auto action = g_0019aa48.find(s.second.action);
        if (action == g_0019aa48.end()) continue;
        const uint32_t hand = (uint32_t)(s.second.hand < 0 ? action->second.hand : s.second.hand);
        if (hand >= 2) continue;
        if (action->second.role == 1) out[0][hand] = s.first;
        else if (action->second.role == 2) out[1][hand] = s.first;
    }
}

// @0013effc..00140b24
void m1396a4_roomWalls(FrameLocals& L) {
    RoomWallsFields& R = (RoomWallsFields&)g_001a4e88;
    const XrTime time = L.info->displayTime;
    const auto locate = REAL_XR(xrLocateSpace);
    if (!locate || !R.enabled || !g_0019a4e0 || !g_0019a348) return;

    if (R.session != g_0019a3c0) {                                     // handles of the old session are gone with it
        R.session = g_0019a3c0;
        R.stage = XR_NULL_HANDLE;
        R.passthroughTried = R.passthroughOn = false;
        R.lastTime = 0;
        R.passthrough = XR_NULL_HANDLE;
        R.passthroughLayer = XR_NULL_HANDLE;
        const auto create = REAL_XR(xrCreateReferenceSpace);
        const XrReferenceSpaceCreateInfo ci{XR_TYPE_REFERENCE_SPACE_CREATE_INFO, nullptr, XR_REFERENCE_SPACE_TYPE_STAGE, {{0, 0, 0, 1}, {0, 0, 0}}};
        if (!create || create(g_0019a3c0, &ci, &R.stage) < 0) R.stage = XR_NULL_HANDLE;
    }
    if (!R.stage) return;
    if (!g_0019a3b1) fillWallImage();

    const float dt = R.lastTime ? fmaxf(fminf((float)(time - R.lastTime) * 1e-9f, 0.05f), 0.004f) : 0.014f;
    R.lastTime = time;

    // Head and hands in stage space. @0013f8d8..0013fe08
    const auto find = [&](XrSpace space, XrPosef* out) {
        XrSpaceLocation l{XR_TYPE_SPACE_LOCATION};
        if (!space || locate(space, R.stage, time, &l) < 0 || !(l.locationFlags & XR_SPACE_LOCATION_POSITION_VALID_BIT)) return false;
        *out = l.pose;
        return true;
    };
    Vec3 point[3] = {};                                                // head, left, right
    bool valid[3] = {};
    XrPosef found{};
    if ((valid[0] = find(g_0019a4e0, &found))) point[0] = V(found.position);
    XrPosef local{{0, 0, 0, 1}, {0, 0, 0}};
    const bool localValid = find(g_0019a4d8, &local);
    XrSpace game[2][2] = {};
    gameHandSpaces(game);
    for (int h = 0; h < 2; h++) {
        bool tracked;
        Vec3 bare;
        {
            std::lock_guard<std::mutex> lock(g_0019a850);
            tracked = g_0019a878[h].tracked;
            bare = g_0019a878[h].gripPos;
        }
        if (tracked && localValid) {
            point[h + 1] = V(local.position) + rotate(Q(local.orientation), bare);
            valid[h + 1] = true;
        } else if (find(g_0019a600[h], &found) || find(game[0][h], &found) || find(game[1][h], &found)) {
            point[h + 1] = V(found.position);
            valid[h + 1] = true;
        }
    }
    const Vec3 head = point[0];
    if (valid[0] && !R.hasPolygon) fn_0015eb2c_circleAroundHead(head);

    // How close is each point, and how strongly does its wall show? @0013fe40..001403a4
    Nearest near[4];
    float strength[4] = {};
    bool outside = R.outside;
    const bool stationary = R.stationary;
    if (R.hasPolygon) for (int i = 0; i < 3; i++) {
        if (!valid[i]) { R.lastDistance[i] = 9.0f; continue; }
        const float x = point[i].x, z = point[i].z;
        near[i] = nearestEdge(R.polygon, x, z, nullptr);
        float d = near[i].distance;
        if (R.polygon.empty() || !insidePolygon(R.polygon, x, z)) d = -d;
        const float speed = R.lastDistance[i] < 8.0f ? fmaxf(fminf((R.lastDistance[i] - d) / dt, 2.5f), 0.0f) : 0.0f;
        R.lastDistance[i] = d;
        // The wall appears at this distance, earlier when the point moves towards it
        const float reach = R.sensitivity * (i == 0 ? (stationary ? 0.38f : 0.55f) : (stationary ? 0.2f : 0.32f)) + speed * 0.22f;
        strength[i] = clampf((reach - d) / 0.2f, 0, 1);
        if (i != 0) continue;
        outside = d < (outside ? 0.06f : -0.04f);                      // hysteresis
        R.outside = outside;
        if (stationary) continue;
        near[3] = nearestEdge(R.polygon, x, z, &near[0].dir);          // second wall in a corner
        if (near[3].distance < 8.0f) strength[3] = clampf((reach - (d >= 0.0f ? near[3].distance : -near[3].distance)) / 0.2f, 0, 1);
    }

    // The user has moved out of the circle and stands still: a new circle after 2.5 s. @001403a4..0014040c
    const Vec3 last = R.lastHead;
    R.lastHead = head;
    if (valid[0] && outside && stationary && length(head - last) / dt < 0.35f) {
        R.stillSeconds += dt;
        if (R.stillSeconds > 2.5f) {
            fn_0015eb2c_circleAroundHead(head);
            outside = R.outside;
        }
    } else {
        R.stillSeconds = 0;
    }

    // @0014040c..001406e0
    if (outside) {
        if (fn_0015ed88_passthrough(true)) {                           // ONLY the room is left: no game and no menu
            R.passthroughInfo = {XR_TYPE_COMPOSITION_LAYER_PASSTHROUGH_FB, nullptr, XR_COMPOSITION_LAYER_BLEND_TEXTURE_SOURCE_ALPHA_BIT,
                                 XR_NULL_HANDLE, R.passthroughLayer};
            L.layers.assign(1, header(&R.passthroughInfo));
        } else {                                                       // no passthrough here: what the game has of it, else black
            std::vector<const XrCompositionLayerBaseHeader*> keep;
            for (const auto* l : L.layers) if (l && l->type == XR_TYPE_COMPOSITION_LAYER_PASSTHROUGH_FB) keep.push_back(l);
            L.layers.swap(keep);
        }
    } else if (R.passthroughOn) {
        fn_0015ed88_passthrough(false);
    }

    // @001406e0..00140b24
    for (int i = 0; i < 4; i++) {
        float& alpha = R.alpha[i];
        alpha += (1.0f - expf((strength[i] > alpha ? 14.0f : 4.0f) * -dt)) * (strength[i] - alpha);
        if (!(alpha >= (g_0019a4cb ? 0.015f : 0.5f))) continue;        // without colour scale a wall is on or off
        const Nearest& n = near[i];
        if (strength[i] > 0.0f && n.distance < 8.0f) {                 // otherwise it fades where it stood last
            const float shift = roundf(n.along / 0.2f) * 0.2f - n.along;   // the grid stays in place while the wall follows
            const bool side = n.dir.x * (head.z - n.at.y) - n.dir.y * (head.x - n.at.x) >= 0.0f;
            const float yaw = side ? atan2f(-n.dir.y, n.dir.x) : atan2f(n.dir.y, -n.dir.x);        // face the head
            R.wall[i] = pose(aboutY(yaw), {n.at.x + shift * n.dir.x, R.floorY + 1.2f, n.at.y + shift * n.dir.y});
        }
        // Closer than 16 cm: towards red. Odd: for the corner wall the distance has no sign
        const float danger = clampf((0.16f - (i == 3 ? near[3].distance : R.lastDistance[i])) / 0.1f, 0, 1);
        const float dim = danger * -0.9f + 1.0f;
        R.colour[i] = {XR_TYPE_COMPOSITION_LAYER_COLOR_SCALE_BIAS_KHR, nullptr,
            {alpha * (R.r + danger * (1.0f - R.r)), R.g * alpha * dim, R.b * alpha * dim, alpha}, {0, 0, 0, 0}};
        R.quad[i] = {XR_TYPE_COMPOSITION_LAYER_QUAD, g_0019a4cb ? &R.colour[i] : nullptr, XR_COMPOSITION_LAYER_BLEND_TEXTURE_SOURCE_ALPHA_BIT,
            R.stage, XR_EYE_VISIBILITY_BOTH, {g_0019a348, {{0, 0}, {kWallW, kWallH}}, 0}, R.wall[i], {1.6f, 2.4f}};
        L.layers.push_back(header(&R.quad[i]));
    }
}
