// Part of 00131f08: moving the "movable" windows of the SteamVR style menu, 001357d0 .. 001361f4.
// Runs in every menu version, but g_0018f670 is only filled for version 6.
#include "frame_update.h"
#include "vec_math.h"

// @001357d0  Remembers the pose of each hand at the moment its trigger went down.
static void rememberPinch() {
    for (int h = 0; h < 2; ++h) {
        const ScenePointer& p = g_001a4930[h];
        const bool down = p.valid && p.trigger > 0.6f;
        if (down && !g_0018f728[h]) {
            g_0018f730[h] = g_001a4990;
            g_0018f740[h] = p.pos;
            g_0018f758[h] = p.rot;
        }
        g_0018f728[h] = down;
    }
}

// @001358d0  Takes the request of the app. The app answers late, so the hand pose of the trigger pull is used when it is
// younger than 1.5 s.
static void beginGrab(SceneGrab& g) {
    g.requested = 0;
    g.active = 1;
    g.b03 = 0;
    g.frames = 0;
    g.id = (int)g.reqId;
    g.hand = g.reqHand >= 2.5f ? 1 : 0;
    g.originPos = g.pos = g.reqPos;
    g.minDistance = g.reqMinDistance;
    g.maxDistance = g.reqMaxDistance;
    g.follow = g.reqFollow;
    g.stickSpeed = g.reqStickSpeed;
    g.faceHead = g.reqFaceHead > 0.5f;
    g.originRot = g.rot = {g.reqRotXyz.x, g.reqRotXyz.y, g.reqRotXyz.z, g.reqRotW};
    g.held = g_0018f728[g.hand];

    const double now = g_001a4990;
    Vec3 handPos = g_001a4930[g.hand].pos;
    Quat handRot = g_001a4930[g.hand].rot;
    if (g.held && now - g_0018f730[g.hand] < 1.5) {
        handPos = g_0018f740[g.hand];
        handRot = g_0018f758[g.hand];
    }
    g.lastTime = now;
    g.handOffset = rotate(conj(handRot), g.pos - handPos);
    g.handRot = mul(conj(handRot), g.rot);
}

// @00135adc
static void moveGrab(SceneGrab& g) {
    const ScenePointer& hand = g_001a4930[g.hand];
    const Vec3 head = g_001a4980;
    const double now = g_001a4990;
    const float dt = fminf(fmaxf((float)(now - g.lastTime), 0.0f), 0.05f);
    g.lastTime = now;
    ++g.frames;

    if (g.stickSpeed > 0.0f && fabsf(hand.stickY) > 0.15f)
        g.handOffset = g.handOffset * (g.stickSpeed * (dt * hand.stickY) * 0.25f + 1.0f);

    Vec3 target = hand.pos + rotate(hand.rot, g.handOffset);
    const Vec3 away = target - head;
    const float span = fmaxf(length(away), 0.001f);
    float distance = g.minDistance < span ? span : g.minDistance;
    const float most = g.maxDistance > 0.0f ? g.maxDistance : 1e9f;
    if (!(distance < most)) distance = most;
    target = head + away * (distance / span);

    Quat rot;
    if (g.faceHead) {
        const Vec3 d = head - target;
        rot = mul(aboutY(atan2f(d.x, d.z) * 0.5f), aboutX(atan2f(d.y, hypotf(d.x, d.z)) * -0.5f));
    } else {
        rot = mul(hand.rot, g.handRot);
    }

    // follow is the part of the way in one frame at 72 Hz, after the factor 2.4
    float k = 1.0f;
    if (g.follow < 1.0f) k = 1.0f - powf(1.0f - fminf(fmaxf(g.follow * 2.4f, 0.05f), 0.95f), dt * 72.0f);
    g.pos = lerp(g.pos, target, k);
    g.rot = nlerp(g.rot, rot, k);

    const Mat4 moved = sceneGrabMatrix();
    for (int i = 0; i < g_0019b7a8.count; ++i) {
        SceneQuad& q = g_0019b7a8.quads[i];
        if (q.movable) q.world = mul(moved, q.local);
    }
}

void stageSceneGrab() {
    rememberPinch();
    std::lock_guard<std::mutex> lock(g_0018f648);
    SceneGrab& g = g_0018f670;
    if (g.requested) beginGrab(g);
    else if (!g.active) return;
    if (!g.held) return;
    if (!g_0018f728[g.hand]) g.held = 0;        // let go: the windows stay until the app ends the grab
    else moveGrab(g);
}
