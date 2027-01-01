// 001380e0 .. 001396a4: what the game reads from its actions. When the user puts the controllers away, the tracked bare
// hands (g_0019a878) play a Touch controller. While the menu is open the game gets no buttons.
#include "menu_state.h"
#include <android/log.h>
#include <cstring>

// 00138340  Copy of one hand. hand < 0: an untracked hand with identity rotations. Larger numbers are not checked.
BareHand fn_00138340_bareHand(int hand) {
    std::lock_guard<std::mutex> lock(g_0019a850);
    if (hand < 0) return BareHand{};
    return g_0019a878[hand];
}

// The next two are inline in every caller.
static bool isDetached(XrPath path) { return path == g_0019a9e8 || path == g_0019a9f0; }

// Hand that an action reads: the path first, then the number of the action, then a tracked hand (right before left).
// -1 = none. g_0019a878 is read here without its mutex.
static int resolveHand(XrPath path, int actionHand) {
    if (path != XR_NULL_PATH) {
        if (path == g_0019a9d0) return 0;
        if (path == g_0019a9d8) return 1;
    }
    if ((unsigned)actionHand < 2) return actionHand;
    if (g_0019a878[1].tracked) return 1;
    return g_0019a878[0].tracked ? 0 : -1;
}

// Role and number of a game action; role 0 and hand -1 when it is unknown.
static void findAction(XrAction action, int* role, int* hand) {
    std::lock_guard<std::mutex> lock(g_0019aa20);
    auto it = g_0019aa48.find(action);
    *role = it == g_0019aa48.end() ? 0 : it->second.role;
    *hand = it == g_0019aa48.end() ? -1 : it->second.hand;
}

extern "C" {

// 001380e0
XrResult xrGetActionStatePose(XrSession session, const XrActionStateGetInfo* info, XrActionStatePose* state) {
    auto real = realFunction<PFN_xrGetActionStatePose>("xrGetActionStatePose");
    if (!real) return XR_ERROR_FUNCTION_UNSUPPORTED;
    const XrResult result = real(session, info, state);
    if (!state || !info || result < 0 || fn_00137e0c_isShimAction(info->action)) return result;

    if (isDetached(info->subactionPath)) {      // a tracked bare hand hides the controller that lies on the table
        if (fn_00138340_bareHand(info->subactionPath == g_0019a9e8 ? 0 : 1).tracked) state->isActive = XR_FALSE;
        return result;
    }
    int role, hand;
    findAction(info->action, &role, &hand);
    if (role != kRoleGripPose && role != kRoleAimPose) return result;
    hand = resolveHand(info->subactionPath, hand);
    if (hand < 0) return result;
    if (fn_00138340_bareHand(hand).tracked) state->isActive = XR_TRUE;
    return result;
}

// 00138418
XrResult xrGetCurrentInteractionProfile(XrSession session, XrPath user, XrInteractionProfileState* state) {
    auto real = realFunction<PFN_xrGetCurrentInteractionProfile>("xrGetCurrentInteractionProfile");
    if (!real) return XR_ERROR_FUNCTION_UNSUPPORTED;
    const XrResult result = real(session, user, state);

    const bool left = user == g_0019a9d0 || user == g_0019a9e8, right = user == g_0019a9d8 || user == g_0019a9f0;
    const int hand = left ? 0 : right ? 1 : -1;
    auto toString = realFunction<PFN_xrPathToString>("xrPathToString");

    if (toString && !g_0019aa13 && g_0019a3b8) {
        g_0019aa13 = true;
        uint32_t profileLength = 0, userLength = 0;
        char userText[0x80] = {}, profile[0xc0] = {};
        toString(g_0019a3b8, user, sizeof userText, &userLength, userText);
        if (state && state->interactionProfile)
            toString(g_0019a3b8, state->interactionProfile, sizeof profile, &profileLength, profile);
        __android_log_print(ANDROID_LOG_INFO, "MetulasShim",
                            "xrGetCurrentInteractionProfile called: user='%s' h=%d real='%s' r=%d", userText, hand, profile,
                            result);
    }

    // Keeps the last real controller, so that the game sees the same one when the hands take over.
    if (state && result >= 0 && state->interactionProfile && hand >= 0 && toString && !isDetached(user) && g_0019a3b8) {
        uint32_t length = 0;
        char profile[0xc0] = {};
        if (toString(g_0019a3b8, state->interactionProfile, sizeof profile, &length, profile) >= 0 &&
            (strstr(profile, "touch_controller") || strstr(profile, "simple_controller")))
            g_0019a9f8[hand] = state->interactionProfile;
    }

    const bool leftTracked = fn_00138340_bareHand(0).tracked, rightTracked = fn_00138340_bareHand(1).tracked;
    const bool bare = hand == 0 ? leftTracked : hand == 1 ? rightTracked : leftTracked || rightTracked;
    if (!bare || !state) return result;

    if (isDetached(user)) {
        state->interactionProfile = XR_NULL_PATH;
        return XR_SUCCESS;
    }
    XrPath profile = hand >= 0 ? g_0019a9f8[hand] : XR_NULL_PATH;
    if (!profile) profile = g_0019aa08 ? g_0019aa08 : g_0019a9e0;
    if (!profile) return result;
    state->interactionProfile = profile;
    if (hand >= 0 && !g_0019aa14[hand]) {
        g_0019aa14[hand] = true;
        __android_log_print(ANDROID_LOG_INFO, "MetulasShim",
                            "Overrode xrGetCurrentInteractionProfile(hand=%d) -> Touch controller for bare hands!", hand);
    }
    return XR_SUCCESS;      // also when the real call failed
}

// 00138800  The runtime has no sources while the controllers are away; the game gets the ones it suggested itself.
XrResult xrEnumerateBoundSourcesForAction(XrSession session, const XrBoundSourcesForActionEnumerateInfo* info,
                                          uint32_t capacity, uint32_t* count, XrPath* sources) {
    auto real = realFunction<PFN_xrEnumerateBoundSourcesForAction>("xrEnumerateBoundSourcesForAction");
    if (!real) return XR_ERROR_FUNCTION_UNSUPPORTED;
    const XrResult result = real(session, info, capacity, count, sources);
    const bool leftTracked = fn_00138340_bareHand(0).tracked, rightTracked = fn_00138340_bareHand(1).tracked;
    if (!count || result < 0 || !info || *count != 0 || !(leftTracked || rightTracked)) return result;
    if (fn_00137e0c_isShimAction(info->action)) return result;

    XrPath own[2] = {};
    {
        std::lock_guard<std::mutex> lock(g_0019aa20);
        auto it = g_0019aa48.find(info->action);
        if (it != g_0019aa48.end()) { own[0] = it->second.source[0]; own[1] = it->second.source[1]; }
    }
    XrPath found[2];
    uint32_t n = 0;
    if (leftTracked && own[0]) found[n++] = own[0];
    if (rightTracked && own[1]) found[n++] = own[1];
    if (n == 0) return result;
    *count = n;
    if (capacity == 0 || !sources) return result;
    if (capacity < n) return XR_ERROR_SIZE_INSUFFICIENT;
    memcpy(sources, found, n * sizeof(XrPath));
    return result;
}

// 00138a08
XrResult xrGetActionStateBoolean(XrSession session, const XrActionStateGetInfo* info, XrActionStateBoolean* state) {
    auto real = realFunction<PFN_xrGetActionStateBoolean>("xrGetActionStateBoolean");
    if (!real) return XR_ERROR_RUNTIME_FAILURE;
    const XrResult result = real(session, info, state);
    if (!state || !info || result < 0 || fn_00137e0c_isShimAction(info->action)) return result;
    if (g_0019a760) {
        state->currentState = state->changedSinceLastSync = XR_FALSE;       // isActive stays
        return result;
    }
    const BareHand hands[2] = {fn_00138340_bareHand(0), fn_00138340_bareHand(1)};
    if (!hands[0].tracked && !hands[1].tracked) return result;
    int role, hand;
    findAction(info->action, &role, &hand);
    if (isDetached(info->subactionPath)) return result;
    hand = resolveHand(info->subactionPath, hand);
    if (hand < 0 || !hands[hand].tracked) return result;

    const BareHand& h = hands[hand];
    bool down;
    switch (role) {
        case kRoleTriggerValue: case kRoleTriggerClick: down = h.trigger > 0.55f; break;
        case kRoleSqueezeValue: case kRoleSqueezeClick: down = h.squeeze > 0.55f; break;
        case kRoleButton1: down = h.button1 != 0; break;
        case kRoleButton2: down = h.button2 != 0; break;
        case kRoleStickClick: down = h.stickClick != 0; break;
        case kRoleTriggerTouch: down = h.trigger > 0.15f; break;
        case kRoleTouch: down = h.squeeze > 0.5f || h.thumbRest != 0; break;
        default: return result;                                             // also kRoleMenu (13)
    }
    bool changed;
    {
        const uint64_t key = (uint64_t)info->action * 4 + hand;
        std::lock_guard<std::mutex> lock(g_0019aa20);
        const uint8_t before = g_0019aac0[key], now = down ? 2 : 1;
        g_0019aac0[key] = now;
        changed = before != 0 && before != now;     // since the last call, not since the last xrSyncActions
    }
    state->isActive = XR_TRUE;
    state->currentState = down;
    state->changedSinceLastSync = changed;
    if (changed && g_0019b798 > 0) state->lastChangeTime = g_0019b798;
    return result;
}

// 00138e40
XrResult xrGetActionStateFloat(XrSession session, const XrActionStateGetInfo* info, XrActionStateFloat* state) {
    auto real = realFunction<PFN_xrGetActionStateFloat>("xrGetActionStateFloat");
    if (!real) return XR_ERROR_RUNTIME_FAILURE;
    const XrResult result = real(session, info, state);
    if (!state || !info || result < 0 || fn_00137e0c_isShimAction(info->action)) return result;
    if (g_0019a760) {
        state->currentState = 0.0f;
        state->changedSinceLastSync = XR_FALSE;
        return result;
    }
    const BareHand hands[2] = {fn_00138340_bareHand(0), fn_00138340_bareHand(1)};
    if (!hands[0].tracked && !hands[1].tracked) return result;
    int role, hand;
    findAction(info->action, &role, &hand);
    if (isDetached(info->subactionPath)) return result;
    hand = resolveHand(info->subactionPath, hand);
    if (hand < 0 || !hands[hand].tracked) return result;

    float value;
    switch (role) {
        case kRoleTriggerValue: case kRoleTriggerClick: value = hands[hand].trigger; break;
        case kRoleSqueezeValue: case kRoleSqueezeClick: value = hands[hand].squeeze; break;
        case kRoleStickX: value = hands[hand].stickX; break;
        case kRoleStickY: value = hands[hand].stickY; break;
        default: return result;
    }
    bool changed;
    {
        const uint64_t key = (uint64_t)info->action * 4 + hand;
        std::lock_guard<std::mutex> lock(g_0019aa20);
        auto it = g_0019aa98.find(key);
        changed = it == g_0019aa98.end() || fabsf(it->second - value) > 0.005f;
        g_0019aa98[key] = value;
    }
    state->currentState = value;
    state->isActive = XR_TRUE;
    state->changedSinceLastSync = changed;
    if (changed && g_0019b798 > 0) state->lastChangeTime = g_0019b798;
    if (!g_0019aa17 && value > 0.2f) {
        g_0019aa17 = true;
        __android_log_print(ANDROID_LOG_INFO, "MetulasShim", "Bare-hand action float active! hand=%d role=%d val=%.2f", hand,
                            role, value);
    }
    return result;
}

// 001392f0  Unlike the other two, "changed" only says that the stick is not in the middle.
XrResult xrGetActionStateVector2f(XrSession session, const XrActionStateGetInfo* info, XrActionStateVector2f* state) {
    auto real = realFunction<PFN_xrGetActionStateVector2f>("xrGetActionStateVector2f");
    if (!real) return XR_ERROR_RUNTIME_FAILURE;
    const XrResult result = real(session, info, state);
    if (!state || !info || result < 0 || fn_00137e0c_isShimAction(info->action)) return result;
    if (g_0019a760) {
        state->currentState = {0.0f, 0.0f};
        state->changedSinceLastSync = XR_FALSE;
        return result;
    }
    const BareHand hands[2] = {fn_00138340_bareHand(0), fn_00138340_bareHand(1)};
    if (!hands[0].tracked && !hands[1].tracked) return result;
    int role, hand;
    findAction(info->action, &role, &hand);
    if (isDetached(info->subactionPath)) return result;
    hand = resolveHand(info->subactionPath, hand);
    if (hand < 0 || !hands[hand].tracked || role != kRoleStick) return result;

    const float x = hands[hand].stickX, y = hands[hand].stickY;
    const bool moved = fmaxf(fabsf(x), fabsf(y)) > 0.01f;
    state->currentState = {x, y};
    state->isActive = XR_TRUE;
    state->changedSinceLastSync = moved;
    if (moved && g_0019b798 > 0) state->lastChangeTime = g_0019b798;
    return result;
}

// 001395a0  Keeps the display time for the other functions and moves the bare hands on by 1/72 s, whatever the real
// frame rate is. 00131f08 calls the same function too.
XrResult xrWaitFrame(XrSession session, const XrFrameWaitInfo* info, XrFrameState* state) {
    auto real = realFunction<PFN_xrWaitFrame>("xrWaitFrame");
    if (!real) return XR_ERROR_RUNTIME_FAILURE;
    const XrResult result = real(session, info, state);
    if (state && result >= 0) {
        g_0019b798 = state->predictedDisplayTime;
        fn_0012e6d8_updateBareHands(1.0f / 72.0f, state->predictedDisplayTime);
    }
    return result;
}

}  // extern "C"
