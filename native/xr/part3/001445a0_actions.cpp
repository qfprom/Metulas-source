// 001445a0 .. 00146f7c: attached action sets, reading the inputs, action states, names of inputs.
#include "types.h"

// 00174998: the first profile of this list for which the game has suggested bindings is the one in use.
static const char* const kProfiles[13] = {
    "/interaction_profiles/oculus/touch_controller",
    "/interaction_profiles/meta/touch_controller_plus",
    "/interaction_profiles/facebook/touch_controller_pro",
    "/interaction_profiles/bytedance/pico4_controller",
    "/interaction_profiles/bytedance/pico_neo3_controller",
    "/interaction_profiles/valve/index_controller",
    "/interaction_profiles/htc/vive_focus3_controller",
    "/interaction_profiles/htc/vive_cosmos_controller",
    "/interaction_profiles/hp/mixed_reality_controller",
    "/interaction_profiles/microsoft/motion_controller",
    "/interaction_profiles/htc/vive_controller",
    "/interaction_profiles/oculus/go_controller",
    "/interaction_profiles/khr/simple_controller",
};

static inline Action* toAction(XrAction action) { return reinterpret_cast<Action*>(action); }

// 001445a0
// Without any suggested bindings the call still succeeds; the profile then stays XR_NULL_PATH and no event is sent.
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrAttachSessionActionSets(XrSession, const XrSessionActionSetsAttachInfo* attachInfo) {
    std::lock_guard<std::recursive_mutex> guard(g_0017c688_lock);
    if (!g_0017c6e0_session->actionSets.empty()) return XR_ERROR_ACTIONSETS_ALREADY_ATTACHED;

    for (uint32_t i = 0; i < attachInfo->countActionSets; i++) {
        ActionSet* set = reinterpret_cast<ActionSet*>(attachInfo->actionSets[i]);
        set->attached = true;
        g_0017c6e0_session->actionSets.push_back(set);
    }

    for (const char* name : kProfiles) {
        const XrPath profile = fn_0013bcd0_internPath(name);
        size_t count = 0;
        for (ActionSet* set : g_0017c6e0_session->actionSets)
            for (Action* action : set->actions) {
                auto found = action->bindings.find(profile);
                if (found != action->bindings.end()) count += found->second.size();
            }
        if (count == 0) continue;

        g_0017c6e0_session->interactionProfile = profile;
        LOGI("controllers: %s, %zu bindings", name, count);

        XrEventDataBuffer event{};
        auto* changed = reinterpret_cast<XrEventDataInteractionProfileChanged*>(&event);
        changed->type = XR_TYPE_EVENT_DATA_INTERACTION_PROFILE_CHANGED;
        changed->session = reinterpret_cast<XrSession>(g_0017c6e0_session);
        g_0017c6b0_events.push_back(event);
        break;
    }
    return XR_SUCCESS;
}

// 00144a2c
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrGetCurrentInteractionProfile(XrSession, XrPath topLevelUserPath,
                                                                         XrInteractionProfileState* interactionProfile) {
    std::lock_guard<std::recursive_mutex> guard(g_0017c688_lock);
    if (g_0017c6e0_session->actionSets.empty()) return XR_ERROR_ACTIONSET_NOT_ATTACHED;
    const std::string& user = pathString(topLevelUserPath);
    const bool hand = user == "/user/hand/right" || user == "/user/hand/left";
    interactionProfile->interactionProfile = hand ? g_0017c6e0_session->interactionProfile : XR_NULL_PATH;
    return XR_SUCCESS;
}

static bool startsWith(const std::string& text, const char* start) { return text.rfind(start, 0) == 0; }

// Inlined in xrSyncActions: the value of one bound input, for example "/user/hand/left/input/thumbstick/x".
// Needs the input lock.
static XrVector2f readInput(const std::string& path) {
    const Screen& in = g_0017c4a8_screen;
    const int side = startsWith(path, "/user/hand/left") ? 0 : startsWith(path, "/user/hand/right") ? 1 : -1;
    const size_t at = path.find("/input/");
    if (side < 0 || at == std::string::npos) return {0, 0};

    const std::string input = path.substr(at + 7);
    const uint32_t buttons = in.buttons;
    auto pressed = [buttons](uint32_t mask) { return XrVector2f{buttons & mask ? 1.0f : 0.0f, 0.0f}; };

    if (startsWith(input, "trigger")) return {in.analog1[side], 0};
    if (startsWith(input, "squeeze")) return {in.analog2[side], 0};
    if (startsWith(input, "select")) return {in.analog1[side], 0};

    if (startsWith(input, "thumbstick") || startsWith(input, "trackpad") || startsWith(input, "joystick")) {
        const XrVector2f stick = {in.stick[side][0], in.stick[side][1]};
        const uint32_t click = side ? kButtonRightStick : kButtonLeftStick;
        if (input.find("/click") != std::string::npos) return pressed(click);
        if (input.find("/touch") != std::string::npos || input.find("/force") != std::string::npos) {
            if (std::fabs(stick.x) + std::fabs(stick.y) > 0.02f) return {1, 0};
            return pressed(click);
        }
        if (input.size() > 2 && input.compare(input.size() - 2, 2, "/x") == 0) return {stick.x, 0};
        if (input.size() > 2 && input.compare(input.size() - 2, 2, "/y") == 0) return {stick.y, 0};
        if (input.find("/dpad") != std::string::npos) {
            // Without "dpad_" the index is npos + 5 = 4, as in the original.
            switch (input[input.find("dpad_") + 5]) {
                case 'u': return {stick.y > 0.5f ? 1.0f : 0.0f, 0};
                case 'd': return {stick.y < -0.5f ? 1.0f : 0.0f, 0};
                case 'l': return {stick.x < -0.5f ? 1.0f : 0.0f, 0};
                case 'r': return {stick.x > 0.5f ? 1.0f : 0.0f, 0};
                default: return {0, 0};
            }
        }
        return stick;
    }

    if (startsWith(input, "thumbrest")) return {0, 0};
    if (startsWith(input, "a/")) return pressed(side ? kButtonA : kButtonX);   // one-button profiles: left "a" is X
    if (startsWith(input, "b/")) return pressed(side ? kButtonB : kButtonY);
    if (startsWith(input, "x/")) return pressed(kButtonX);
    if (startsWith(input, "y/")) return pressed(kButtonY);
    if (startsWith(input, "menu")) return pressed(kButtonMenu);
    return {0, 0};
}

// 00144b6c
// Actions of a set that is attached but not in syncInfo, and all actions while the session is not focused, become inactive.
// The subaction path and the priority of a set are not used. Inputs of both hands bound to one action: the longest vector wins.
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrSyncActions(XrSession, const XrActionsSyncInfo* syncInfo) {
    std::lock_guard<std::recursive_mutex> guard(g_0017c688_lock);
    if (!g_0017c6e0_session->running) return XR_ERROR_SESSION_NOT_RUNNING;
    const bool focused = g_0017c6e0_session->state == XR_SESSION_STATE_FOCUSED;

    std::lock_guard<std::mutex> inputGuard(g_0017c4a8_screen.mutex);
    const XrTime now = nowNs();

    for (ActionSet* set : g_0017c6e0_session->actionSets) {
        bool listed = false;
        for (uint32_t i = 0; i < syncInfo->countActiveActionSets; i++)
            listed |= reinterpret_cast<ActionSet*>(syncInfo->activeActionSets[i].actionSet) == set;

        for (Action* action : set->actions) {
            ActionState next[3] = {};   // left, right, any
            if (focused && listed) {
                // operator[] adds an empty entry when the action has no binding for the profile.
                for (XrPath path : action->bindings[g_0017c6e0_session->interactionProfile]) {
                    const std::string& text = pathString(path);
                    const XrVector2f value = readInput(text);
                    const float length = value.x * value.x + value.y * value.y;
                    // A path of neither hand lands on the left hand here.
                    ActionState& hand = next[startsWith(text, "/user/hand/right") ? 1 : 0];
                    hand.active = true;
                    if (hand.x * hand.x + hand.y * hand.y < length) { hand.x = value.x; hand.y = value.y; }
                    ActionState& any = next[2];
                    any.active = true;
                    if (any.x * any.x + any.y * any.y < length) { any.x = value.x; any.y = value.y; }
                }
            }
            for (int i = 0; i < 3; i++) {
                ActionState& old = action->state[i];
                const bool different = action->type == XR_ACTION_TYPE_BOOLEAN_INPUT
                                           ? (old.x > 0.5f) != (next[i].x > 0.5f)
                                           : old.x != next[i].x || old.y != next[i].y;
                next[i].changed = old.active && next[i].active && different;
                next[i].lastChange = old.active && !next[i].changed ? old.lastChange : now;
                old = next[i];
            }
        }
    }
    return focused ? XR_SUCCESS : XR_SESSION_NOT_FOCUSED;
}

// 001465ec
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrGetActionStateBoolean(XrSession, const XrActionStateGetInfo* getInfo,
                                                                  XrActionStateBoolean* state) {
    std::lock_guard<std::recursive_mutex> guard(g_0017c688_lock);
    const Action* action = toAction(getInfo->action);
    if (action->type != XR_ACTION_TYPE_BOOLEAN_INPUT) return XR_ERROR_ACTION_TYPE_MISMATCH;
    if (!action->set->attached) return XR_ERROR_ACTIONSET_NOT_ATTACHED;
    const ActionState& v = fn_00146690_stateFor(getInfo);
    state->isActive = v.active;
    state->currentState = v.x > 0.5f;
    state->changedSinceLastSync = v.changed;
    state->lastChangeTime = v.active ? v.lastChange : 0;
    return XR_SUCCESS;
}

// 00146690: the value for the subaction path of a request: none = any hand, text with "left" = left, all else = right.
const ActionState& fn_00146690_stateFor(const XrActionStateGetInfo* info) {
    const Action* action = toAction(info->action);
    if (info->subactionPath == XR_NULL_PATH) return action->state[2];
    return action->state[handOf(info->subactionPath)];
}

// 0014676c
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrGetActionStateFloat(XrSession, const XrActionStateGetInfo* getInfo,
                                                                XrActionStateFloat* state) {
    std::lock_guard<std::recursive_mutex> guard(g_0017c688_lock);
    const Action* action = toAction(getInfo->action);
    if (action->type != XR_ACTION_TYPE_FLOAT_INPUT) return XR_ERROR_ACTION_TYPE_MISMATCH;
    if (!action->set->attached) return XR_ERROR_ACTIONSET_NOT_ATTACHED;
    const ActionState& v = fn_00146690_stateFor(getInfo);
    state->isActive = v.active;
    state->currentState = v.x;
    state->changedSinceLastSync = v.changed;
    state->lastChangeTime = v.active ? v.lastChange : 0;
    return XR_SUCCESS;
}

// 00146808
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrGetActionStateVector2f(XrSession, const XrActionStateGetInfo* getInfo,
                                                                   XrActionStateVector2f* state) {
    std::lock_guard<std::recursive_mutex> guard(g_0017c688_lock);
    const Action* action = toAction(getInfo->action);
    if (action->type != XR_ACTION_TYPE_VECTOR2F_INPUT) return XR_ERROR_ACTION_TYPE_MISMATCH;
    if (!action->set->attached) return XR_ERROR_ACTIONSET_NOT_ATTACHED;
    const ActionState& v = fn_00146690_stateFor(getInfo);
    state->currentState = {v.x, v.y};
    state->isActive = v.active;
    state->changedSinceLastSync = v.changed;
    state->lastChangeTime = v.active ? v.lastChange : 0;
    return XR_SUCCESS;
}

// 001468a8: unlike the others, checks neither the type nor whether the set is attached.
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrGetActionStatePose(XrSession, const XrActionStateGetInfo* getInfo,
                                                               XrActionStatePose* state) {
    std::lock_guard<std::recursive_mutex> guard(g_0017c688_lock);
    state->isActive = fn_00146690_stateFor(getInfo).active;
    return XR_SUCCESS;
}

// 001468fc
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrEnumerateBoundSourcesForAction(XrSession,
                                                                           const XrBoundSourcesForActionEnumerateInfo* enumerateInfo,
                                                                           uint32_t sourceCapacityInput,
                                                                           uint32_t* sourceCountOutput, XrPath* sources) {
    std::lock_guard<std::recursive_mutex> guard(g_0017c688_lock);
    const std::vector<XrPath>& bound = toAction(enumerateInfo->action)->bindings[g_0017c6e0_session->interactionProfile];
    if (!sourceCountOutput) return XR_ERROR_VALIDATION_FAILURE;
    const uint32_t count = static_cast<uint32_t>(bound.size());
    *sourceCountOutput = count;
    if (sourceCapacityInput == 0) return XR_SUCCESS;
    if (sourceCapacityInput < count) return XR_ERROR_SIZE_INSUFFICIENT;
    for (uint32_t i = 0; i < count; i++) sources[i] = bound[i];
    return XR_SUCCESS;
}

// 00146ac0
// "Left trigger", "Right A", "Left controller". whichComponents is not used: always hand and input, never the profile.
// (00146f7c is std::operator+ for two strings.)
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrGetInputSourceLocalizedName(XrSession,
                                                                        const XrInputSourceLocalizedNameGetInfo* getInfo,
                                                                        uint32_t bufferCapacityInput,
                                                                        uint32_t* bufferCountOutput, char* buffer) {
    std::lock_guard<std::recursive_mutex> guard(g_0017c688_lock);
    const std::string& path = pathString(getInfo->sourcePath);
    const std::string hand = path.find("/left") != std::string::npos ? "Left " : "Right ";
    const size_t at = path.find("/input/");
    std::string input = at != std::string::npos ? path.substr(at + 7) : std::string("controller");
    input = input.substr(0, input.find('/'));
    if (input.size() == 1 && input[0] >= 'a' && input[0] <= 'z') input[0] ^= 0x20;   // toupper

    const std::string name = hand + input;
    *bufferCountOutput = static_cast<uint32_t>(name.size() + 1);
    if (bufferCapacityInput == 0) return XR_SUCCESS;
    if (bufferCapacityInput < name.size() + 1) return XR_ERROR_SIZE_INSUFFICIENT;
    memcpy(buffer, name.c_str(), name.size() + 1);
    return XR_SUCCESS;
}
