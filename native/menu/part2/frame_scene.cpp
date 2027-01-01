// Part of 00131f08: windows of the SteamVR style menu (menu version 6), 00133440 .. 00134698.
#include "frame_update.h"
#include "vec_math.h"
#include <cstring>

// Movement of the grabbed windows since the grab began. g_0018f648 must be held.
Mat4 sceneGrabMatrix() {
    const SceneGrab& g = g_0018f670;
    const Quat turn = mul(g.rot, conj(g.originRot));
    return poseMatrix(turn, g.pos - rotate(turn, g.originPos));
}

// @00133af4  One window from its 29 floats. Numbers are rounded half away from zero (fcvtas).
static void unpackQuad(SceneQuad& q, const float* v, const Mat4* anchors, const Mat4* aims, const Mat4& moved) {
    const int flags = (int)roundf(v[1]);
    q.id = (int)roundf(v[0]);
    q.anchor = (flags >> 4) & 3;
    q.surface = (flags >> 6) & 15;
    q.interactive = flags & 1;
    q.flag1 = (flags >> 1) & 1;
    q.movable = (flags >> 10) & 1;
    q.aimAnchor = (flags >> 11) & 1;
    memcpy(&q.f10, v + 2, 14 * sizeof(float));          // f10 .. v1, single copies in the binary
    if (q.surface) {                                    // shows a panel: the whole used part of its texture
        q.u0 = q.v0 = 0.0f;
        if (q.surface >= 2 && q.surface <= 7 && g_0019aae8[q.surface - 1].ready) {
            const Panel& p = g_0019aae8[q.surface - 1];
            q.u1 = p.usedW > 0.0f ? p.usedW / (float)p.texW : 1.0f;
            q.v1 = p.usedH > 0.0f ? p.usedH / (float)p.texH : 1.0f;
        } else {
            q.surface = 0;      // falls back to the atlas with u0 = v0 = 0 and the sent u1, v1
        }
    }
    for (int c = 0; c < 4; ++c) {
        q.local.m[c * 4] = v[16 + c * 3];
        q.local.m[c * 4 + 1] = v[17 + c * 3];
        q.local.m[c * 4 + 2] = v[18 + c * 3];
        q.local.m[c * 4 + 3] = c == 3 ? 1.0f : 0.0f;
    }
    q.f48 = v[28];
    if (q.movable) q.world = mul(moved, q.local);
    else if (q.anchor == 0) q.world = q.local;
    else q.world = mul(q.anchor == 1 || !q.aimAnchor ? anchors[q.anchor] : aims[q.anchor - 2], q.local);
}

// Point of a window that may be tilted and curved, in the base space.
static Vec3 quadPoint(const SceneQuad& q, float x, float y) {
    const float s = y * sinf(q.tilt);
    Vec3 p = {x, y * cosf(q.tilt), s};
    if (q.radius > 0.0f) {
        p.x = sinf(x / q.radius) * (q.radius - s);
        p.z = q.radius - cosf(x / q.radius) * (q.radius - s);
    }
    return transformPoint(q.world, p);
}

// @00133f18  The right window (panel 5) stands at the right edge of the largest fixed window, turned towards the user,
// unless the user gave it a place.
static void placeRightWindow() {
    Panel& p = g_0019aae8[5];
    if (!(fmaxf(p.targetShown, p.shown) > 0.003f) || !(p.usedW > 0.0f) || !(p.usedH > 0.0f) || p.texW < 1 ||
        g_0019b3e0[5].active)
        return;

    const SceneQuad* best = nullptr;
    float bestArea = 0.12f;
    for (int i = 0; i < g_0019b7a8.count; ++i) {
        const SceneQuad& q = g_0019b7a8.quads[i];
        if (q.flag1 || q.anchor != 0 || q.f10 < 0.3f) continue;
        const float* m = q.world.m;
        const float area = (m[0] * m[0] + m[1] * m[1] + m[2] * m[2]) * ((q.x1 - q.x0) * (q.y1 - q.y0));
        if (area > bestArea) { bestArea = area; best = &q; }
    }
    if (!best) return;

    const float middle = (best->y0 + best->y1) * 0.5f;
    const Vec3 edge = quadPoint(*best, best->x1, middle);
    const Vec3 inner = quadPoint(*best, best->x1 + (best->x1 - best->x0) * -0.02f, middle);
    const Vec3 top = quadPoint(*best, best->x1, best->y1), bottom = quadPoint(*best, best->x1, best->y0);
    const Vec3 outward = edge - inner, side = top - bottom;
    const float height = length(side);
    const Vec3 right = outward * (1.0f / fmaxf(length(outward), 1e-6f));
    const Vec3 up = side * (1.0f / fmaxf(height, 1e-6f));

    // 0.4 rad about the up axis
    const Vec3 x = cross(right, up) * 0.38941833f + right * 0.921061f;
    const float panelW = p.widthM * (p.usedW / (float)p.texW);
    const float aspect = p.heightM * (p.usedH / (float)p.texH) / panelW;
    const float w = fminf(height * 0.92f / fmaxf(aspect, 0.3f), 0.95f);        // width in metres
    PanelPose place;
    place.pos = edge + x * (w * 0.5f + 0.035f) - cross(x, up) * (w * 0.06f);
    place.rot = fn_00151a54_quatFromAxes(x, up);
    place.scale = w / panelW;

    g_0019b300[5] = place;
    p.targetPos = place.pos;
    p.targetRot = place.rot;
    p.targetScale = place.scale;
    if (p.shown < 0.05f) {      // still hidden: no flight from the old place
        p.pos = place.pos;
        p.rot = place.rot;
        p.scale = place.scale;
    }
}

// @00134570  Fades in while the ray is on a window or was during the last 0.6 s.
static void updateLaser(int oldCount) {
    const ScenePointer& h = g_001a4930[g_0019b70c];
    const double now = g_001a4990;
    if (h.valid) {
        SceneHit hit;
        hit = fn_00151b88_hitScene(h.pos, rotate(h.rot, {0.0f, 0.0f, -1.0f}), -1);
        if (hit.quad >= 0) g_001a4490 = now;
    }
    const float target = now - g_001a4490 < 0.6 ? 1.0f : 0.0f;
    const float old = oldCount > 0 ? g_0019b7a8.laser : target;
    g_0019b7a8.laser = old + fmaxf(fminf(target - old, 0.16f), -0.09f);         // per frame, not per second
}

void stageReadScene(FrameContext& f) {
    fn_00150d2c_sendHeadAndHands(f.time);

    static std::vector<float> floats;       // g_001a44d0, guard g_001a4488
    int count;
    {
        std::lock_guard<std::mutex> lock(g_001a48a8);
        floats = g_001a48d0;
        count = g_001a48e8;
        g_0019b7a8.atlasSize = g_001a48ec;
    }
    if (!g_001a4918 || count <= 0) return;
    g_0019b7a8.valid = 1;

    Mat4 anchors[4], aims[2], moved;
    anchors[0] = poseMatrix(kIdentity, {0.0f, 0.0f, 0.0f});
    anchors[1] = poseMatrix({g_001a4440, g_001a4444, g_001a4448, g_0018f4ac}, {g_001a4438, g_0018f4a8, g_001a443c});
    for (int h = 0; h < 2; ++h) {
        anchors[2 + h] = poseMatrix(g_001a4628[h].rot, g_001a4628[h].pos);
        aims[h] = poseMatrix(g_001a4660[h].rot, g_001a4660[h].pos);
    }
    {
        std::lock_guard<std::mutex> lock(g_0018f648);
        moved = g_0018f670.active ? sceneGrabMatrix() : anchors[0];
    }

    // The length of `floats` is not compared with count * 29: a short message is read past its end.
    if (count > 40) count = 40;
    for (int i = 0; i < count; ++i) unpackQuad(g_0019b7a8.quads[i], floats.data() + i * 29, anchors, aims, moved);
    g_0019b7a8.count = count;

    placeRightWindow();
    updateLaser(f.oldSceneCount);
}
