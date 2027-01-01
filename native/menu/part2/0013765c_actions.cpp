// 0013765c .. 001380e0: actions and action spaces of the game.
// The layer guesses from the name of an action what it is for. xrSuggestInteractionProfileBindings (part 1) writes the
// real bindings into the same table; the guess stays for actions without one.
#include "menu_state.h"
#include <cstring>

extern "C" {

// 0013765c
XrResult xrCreateAction(XrActionSet set, const XrActionCreateInfo* info, XrAction* out) {
    auto real = realFunction<PFN_xrCreateAction>("xrCreateAction");
    if (!real) return XR_ERROR_FUNCTION_UNSUPPORTED;
    const XrResult result = real(set, info, out);
    if (!out || !info || result < 0 || !*out || set == g_0019a4e8 || set == g_0019a4f0) return result;

    int hand;
    bool fromName;
    if (info->countSubactionPaths == 1 && info->subactionPaths) {
        const XrPath path = info->subactionPaths[0];
        hand = path == g_0019a9d0 ? 0 : path == g_0019a9d8 ? 1 : -1;
        fromName = hand < 0;
    } else {
        fromName = info->countSubactionPaths < 2;
        hand = fromName ? -1 : 2;
    }

    // Lower case. The limit is 127 although actionName has 64 characters: a name without end runs on into actionType
    // and the fields behind it.
    char name[0x80] = {};
    for (int i = 0; i < 0x7f; ++i) {
        const char c = ((const char*)info)[offsetof(XrActionCreateInfo, actionName) + i];
        if (!c) break;
        name[i] = (unsigned char)(c - 'A') < 26 ? c | 0x20 : c;
    }
    auto has = [&](const char* word) { return strstr(name, word) != nullptr; };
    if (fromName) hand = has("left") ? 0 : has("right") ? 1 : -1;

    ActionRole role;
    switch (info->actionType) {
        case XR_ACTION_TYPE_BOOLEAN_INPUT:
            if (has("trig") || has("select")) role = kRoleTriggerClick;
            else if (has("grip") || has("squeeze") || has("grab")) role = kRoleSqueezeClick;
            else if (has("primary") || has("btn_a") || has("btn_x")) role = kRoleButton1;
            else if (has("secondary") || has("btn_b") || has("btn_y")) role = kRoleButton2;
            else return result;
            break;
        case XR_ACTION_TYPE_FLOAT_INPUT:
            if (has("trig") || has("select") || has("index")) role = kRoleTriggerValue;
            else if (has("grip") || has("squeeze") || has("grab")) role = kRoleSqueezeValue;
            else return result;
            break;
        case XR_ACTION_TYPE_VECTOR2F_INPUT:
            if (has("stick") || has("thumb") || has("joy") || has("move") || has("turn")) role = kRoleStick;
            else return result;
            break;
        case XR_ACTION_TYPE_POSE_INPUT:
            role = has("aim") || has("pointer") ? kRoleAimPose : kRoleGripPose;
            break;
        default:
            return result;
    }
    if (hand < 0) return result;

    std::lock_guard<std::mutex> lock(g_0019aa20);
    if (g_0019aa48.find(*out) == g_0019aa48.end()) {
        GameAction& a = g_0019aa48[*out];
        a.role = role;
        a.hand = hand;
        a.source[0] = a.source[1] = XR_NULL_PATH;
    }
    return result;
}

// 00137b64  Remembers what the space is for; xrLocateSpace answers for bare hands with it.
XrResult xrCreateActionSpace(XrSession session, const XrActionSpaceCreateInfo* info, XrSpace* out) {
    auto real = realFunction<PFN_xrCreateActionSpace>("xrCreateActionSpace");
    if (!real) return XR_ERROR_FUNCTION_UNSUPPORTED;
    const XrResult result = real(session, info, out);
    if (result < 0 || !out || !info || session != g_0019a3c0 || !*out) return result;
    if (fn_00137e0c_isShimAction(info->action)) return result;

    const XrPath path = info->subactionPath;
    bool detached = path == g_0019a9e8 || path == g_0019a9f0;
    int hand = -1;
    if (path == g_0019a9d0) {
        hand = 0;
    } else if (path == g_0019a9d8) {
        hand = 1;
    } else if (!detached && path != XR_NULL_PATH && g_0019a3b8) {
        auto toString = fn_00130e58_pathToString();
        uint32_t length = 0;
        char text[0x80] = {};
        if (toString && toString(g_0019a3b8, path, sizeof text, &length, text) >= 0) {
            if (strstr(text, "detached")) detached = true;
            else if (strstr(text, "left")) hand = 0;
            else if (strstr(text, "right")) hand = 1;
        }
    }
    std::lock_guard<std::mutex> lock(g_0019aa20);
    g_0019aa70[*out] = GameSpace{info->action, hand, detached, info->poseInActionSpace};
    return result;
}

}  // extern "C"

// 00137e0c  One of the 31 actions of the layer. The binary compares all of them, partly with NEON.
bool fn_00137e0c_isShimAction(XrAction action) {
    if (!action) return false;
    const XrAction* own = (const XrAction*)&g_0019a4f8;
    for (int i = 0; i < 31; ++i)
        if (own[i] == action) return true;
    return false;
}

// 00137f8c
extern "C" XrResult xrDestroySpace(XrSpace space) {
    {
        std::lock_guard<std::mutex> lock(g_0019aa20);
        auto it = g_0019aa70.find(space);
        if (it != g_0019aa70.end()) g_0019aa70.erase(it);
    }
    {
        std::lock_guard<std::mutex> lock(g_001a45b0);
        g_001a45d8.erase((uint64_t)space);
    }
    auto real = realFunction<PFN_xrDestroySpace>("xrDestroySpace");
    return real ? real(space) : XR_ERROR_FUNCTION_UNSUPPORTED;
}
