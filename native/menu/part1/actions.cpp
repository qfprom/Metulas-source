// The actions of the menu itself, their bindings, and how they are slipped in between those of the game.
#include "globals.h"
#include <cstdio>

// 0012ac70: two action sets and 31 actions. In the binary every string copy is unrolled into byte moves.
// metulas_toggle_set has only the menu button and is synchronised always; metulas_ui_set has the rest and is
// synchronised while the menu is open. Both have priority 10000 and so take their inputs away from the game.
void fn_0012ac70_createActions(XrInstance instance) {
    if (!instance) return;
    auto createSet = REAL_XR(xrCreateActionSet);
    auto createAction = REAL_XR(xrCreateAction);
    if (!createSet || !createAction) return;

    XrActionSetCreateInfo toggle{XR_TYPE_ACTION_SET_CREATE_INFO};
    strcpy(toggle.actionSetName, "metulas_toggle_set");
    strcpy(toggle.localizedActionSetName, "Metulas Toggle");
    toggle.priority = 10000;
    if (createSet(instance, &toggle, &g_0019a4e8) < 0) return;
    XrActionSetCreateInfo ui{XR_TYPE_ACTION_SET_CREATE_INFO};
    strcpy(ui.actionSetName, "metulas_ui_set");
    strcpy(ui.localizedActionSetName, "Metulas UI");
    ui.priority = 10000;
    if (createSet(instance, &ui, &g_0019a4f0) < 0) return;

    // The results of xrCreateAction are not looked at; an action that failed stays null.
    auto make = [&](XrActionSet set, const char* name, XrActionType type, XrAction* out) {
        XrActionCreateInfo a{XR_TYPE_ACTION_CREATE_INFO};
        strcpy(a.actionName, name);
        a.actionType = type;
        strcpy(a.localizedActionName, name);
        createAction(set, &a, out);
    };
    make(g_0019a4e8, "met_menu", XR_ACTION_TYPE_BOOLEAN_INPUT, &g_0019a4f8.menu);

    static const char* const kSide[2] = {"l", "r"};         // 00187c98
    for (int h = 0; h < 2; h++) {
        ShimActions& s = g_0019a4f8;
        char name[32];
        auto add = [&](const char* format, XrActionType type, XrAction* out) {
            snprintf(name, sizeof name, format, kSide[h]);
            make(g_0019a4f0, name, type, out);
        };
        add("met_aim_%s", XR_ACTION_TYPE_POSE_INPUT, &s.aimPose[h]);
        add("met_grip_%s", XR_ACTION_TYPE_POSE_INPUT, &s.gripPose[h]);
        add("met_trig_%s", XR_ACTION_TYPE_FLOAT_INPUT, &s.trigger[h]);
        add("met_sqz_%s", XR_ACTION_TYPE_FLOAT_INPUT, &s.squeeze[h]);
        add("met_stx_%s", XR_ACTION_TYPE_FLOAT_INPUT, &s.stickX[h]);
        add("met_sty_%s", XR_ACTION_TYPE_FLOAT_INPUT, &s.stickY[h]);
        add("met_stclk_%s", XR_ACTION_TYPE_BOOLEAN_INPUT, &s.stickClick[h]);
        add("met_b1_%s", XR_ACTION_TYPE_BOOLEAN_INPUT, &s.button1[h]);
        add("met_b2_%s", XR_ACTION_TYPE_BOOLEAN_INPUT, &s.button2[h]);
        add("met_hap_%s", XR_ACTION_TYPE_VIBRATION_OUTPUT, &s.haptic[h]);
        XrAction* touch[5] = {&s.touch[h].button1, &s.touch[h].button2, &s.touch[h].stick, &s.touch[h].trigger, &s.touch[h].rest};
        for (int i = 0; i < 5; i++) {
            snprintf(name, sizeof name, "met_t%d_%s", i, kSide[h]);
            make(g_0019a4f0, name, XR_ACTION_TYPE_BOOLEAN_INPUT, touch[i]);
        }
    }
}

// What a binding path of the game means. Inlined as one long if-chain; the order matters. 0xff = nothing known.
static uint8_t roleOfPath(const char* p) {
    auto has = [p](const char* part) { return strstr(p, part) != nullptr; };
    if (has("/input/aim/pose") || has("/input/pointer/pose")) return kRoleAimPose;
    if (has("/input/grip/pose") || has("/input/palm_ext/pose") || has("/pose")) return kRoleGripPose;
    if (has("/input/trigger/value") || has("/input/trigger/curl_") || has("/input/pinch_ext/value")) return kRoleTriggerValue;
    if (has("/input/trigger/click") || has("/input/select/click") || has("/input/pinch_ext/ready")) return kRoleTriggerClick;
    if (has("/input/squeeze/value") || has("/input/grasp_ext/value")) return kRoleSqueezeValue;
    if (has("/input/squeeze/click") || has("/input/squeeze/force")) return kRoleSqueezeClick;
    if (has("/input/a/click") || has("/input/x/click")) return kRoleButton1;
    if (has("/input/b/click") || has("/input/y/click")) return kRoleButton2;
    if (has("/input/thumbstick/x")) return kRoleStickX;
    if (has("/input/thumbstick/y")) return kRoleStickY;
    if (has("/input/thumbstick/click")) return kRoleStickClick;
    if (has("/input/thumbstick") && !has("/touch")) return kRoleStick;
    if (has("/input/menu/click")) return kRoleMenu;
    if (has("/input/trigger/touch") || has("/input/trigger/proximity_")) return kRoleTriggerTouch;
    if (has("/touch") || has("/proximity_")) return kRoleTouch;
    return 0xff;
}

// Remembers what every action of the game stands for, so that part 2 can feed it from bare hands. Inlined in the next one.
static void recordGameBindings(XrInstance instance, const XrInteractionProfileSuggestedBinding* suggested) {
    auto toString = REAL_XR(xrPathToString);
    if (!toString || !suggested->suggestedBindings) return;

    uint32_t length = 0;
    char profile[0xc0] = {};
    bool touchController = false;
    if (toString(instance, suggested->interactionProfile, sizeof profile, &length, profile) >= 0) {
        if (strstr(profile, "oculus/touch_controller")) {
            touchController = true;
            g_0019aa08 = suggested->interactionProfile;      // the best one: always taken
        } else if (strstr(profile, "meta/touch_") || strstr(profile, "facebook/touch_")) {
            touchController = true;
            if (!g_0019aa08) g_0019aa08 = suggested->interactionProfile;
        } else if (strstr(profile, "khr/simple_controller")) {
            if (!g_0019aa08) g_0019aa08 = suggested->interactionProfile;
        }
    }

    std::lock_guard<std::mutex> lock(g_0019aa20);
    uint32_t recorded = 0;
    for (uint32_t i = 0; i < suggested->countSuggestedBindings; i++) {
        const XrActionSuggestedBinding& b = suggested->suggestedBindings[i];
        if (!b.action || fn_00137e0c_isShimAction(b.action)) continue;
        uint32_t n = 0;
        char path[0x100] = {};
        if (toString(instance, b.binding, sizeof path, &n, path) < 0) continue;
        if (strstr(path, "/detached_controller_meta/")) continue;
        int hand;
        if (strstr(path, "/user/hand/left")) hand = 0;
        else if (strstr(path, "/user/hand/right")) hand = 1;
        else continue;
        const uint8_t role = roleOfPath(path);
        if (role == 0xff) continue;
        recorded++;
        auto it = g_0019aa48.find(b.action);
        if (it == g_0019aa48.end()) {
            GameAction a;
            a.role = role;
            a.hand = hand;
            a.source[hand] = b.binding;
            g_0019aa48[b.action] = a;
        } else {
            // The role of the first binding stays, also when another profile uses the action for something else.
            if (it->second.hand != hand) it->second.hand = 2;
            if (touchController || !it->second.source[hand]) it->second.source[hand] = b.binding;
        }
    }
    if (recorded) LOGI("Recorded %u game action bindings for %s (total acts=%zu)", recorded, profile, g_0019aa48.size());
}

// 00130e58: lookup of xrPathToString. Ghidra shows it as void, but its result comes back in x0. Used by parts 2 and 4.
PFN_xrPathToString fn_00130e58_pathToString() { return REAL_XR(xrPathToString); }

// 00130ed4: lambda of the next function. Same body as fn_00151450 (the lambda of fn_00131018).
static void fn_00130ed4_addBinding(const BindingAdder* self, XrAction action, const char* path) {
    XrPath p = XR_NULL_PATH;
    if (action && (*self->toPath)(*self->instance, path, &p) >= 0) self->out->push_back({action, p});
}

// 00131018: adds the bindings of the menu for a Touch controller (also used for the Meta Touch profiles)
void fn_00131018_addTouchBindings(XrInstance instance, std::vector<XrActionSuggestedBinding>* out) {
    PFN_xrStringToPath toPath = REAL_XR(xrStringToPath);
    if (!toPath || !g_0019a4e8) return;
    const ShimActions& s = g_0019a4f8;
    const BindingAdder adder{&toPath, &instance, out};
    fn_00151450_addBinding(&adder, s.menu, "/user/hand/left/input/menu/click");
    static const char* const kHand[2] = {"/user/hand/left", "/user/hand/right"};
    for (int h = 0; h < 2; h++) {                           // unrolled in the binary
        char path[0x60];
        auto add = [&](XrAction action, const char* format) {
            snprintf(path, sizeof path, format, kHand[h]);
            fn_00151450_addBinding(&adder, action, path);
        };
        add(s.aimPose[h], "%s/input/aim/pose");
        add(s.gripPose[h], "%s/input/grip/pose");
        add(s.trigger[h], "%s/input/trigger/value");
        add(s.squeeze[h], "%s/input/squeeze/value");
        add(s.stickX[h], "%s/input/thumbstick/x");
        add(s.stickY[h], "%s/input/thumbstick/y");
        add(s.stickClick[h], "%s/input/thumbstick/click");
        add(s.touch[h].stick, "%s/input/thumbstick/touch");
        add(s.touch[h].trigger, "%s/input/trigger/touch");
        add(s.touch[h].rest, "%s/input/thumbrest/touch");
        add(s.haptic[h], "%s/output/haptic");
    }
    fn_00151450_addBinding(&adder, s.button1[0], "/user/hand/left/input/x/click");
    fn_00151450_addBinding(&adder, s.button2[0], "/user/hand/left/input/y/click");
    fn_00151450_addBinding(&adder, s.touch[0].button1, "/user/hand/left/input/x/touch");
    fn_00151450_addBinding(&adder, s.touch[0].button2, "/user/hand/left/input/y/touch");
    fn_00151450_addBinding(&adder, s.button1[1], "/user/hand/right/input/a/click");
    fn_00151450_addBinding(&adder, s.button2[1], "/user/hand/right/input/b/click");
    fn_00151450_addBinding(&adder, s.touch[1].button1, "/user/hand/right/input/a/touch");
    fn_00151450_addBinding(&adder, s.touch[1].button2, "/user/hand/right/input/b/touch");
}

// 00130440
extern "C" XrResult xrSuggestInteractionProfileBindings(XrInstance instance, const XrInteractionProfileSuggestedBinding* suggested) {
    auto real = REAL_XR(xrSuggestInteractionProfileBindings);
    if (!real) return XR_ERROR_RUNTIME_FAILURE;
    auto toString = REAL_XR(xrPathToString);
    if (!toString || !suggested || instance != g_0019a3b8 || !g_0019a4e8) return real(instance, suggested);

    recordGameBindings(instance, suggested);

    uint32_t length = 0;
    char profile[0xc0] = {};
    if (toString(instance, suggested->interactionProfile, sizeof profile, &length, profile) < 0 ||
        !(strstr(profile, "oculus/touch_controller") || strstr(profile, "meta/touch_") ||
          strstr(profile, "facebook/touch_") || strstr(profile, "khr/simple_controller")))
        return real(instance, suggested);

    std::vector<XrActionSuggestedBinding> all(suggested->suggestedBindings,
                                              suggested->suggestedBindings + suggested->countSuggestedBindings);
    if (strstr(profile, "khr/simple_controller")) {
        PFN_xrStringToPath toPath = REAL_XR(xrStringToPath);
        if (toPath) {
            const ShimActions& s = g_0019a4f8;
            const BindingAdder adder{&toPath, &instance, &all};
            fn_00130ed4_addBinding(&adder, s.menu, "/user/hand/left/input/menu/click");
            fn_00130ed4_addBinding(&adder, s.aimPose[0], "/user/hand/left/input/aim/pose");
            fn_00130ed4_addBinding(&adder, s.aimPose[1], "/user/hand/right/input/aim/pose");
            fn_00130ed4_addBinding(&adder, s.gripPose[0], "/user/hand/left/input/grip/pose");
            fn_00130ed4_addBinding(&adder, s.gripPose[1], "/user/hand/right/input/grip/pose");
            fn_00130ed4_addBinding(&adder, s.trigger[0], "/user/hand/left/input/select/click");
            fn_00130ed4_addBinding(&adder, s.trigger[1], "/user/hand/right/input/select/click");
        }
    } else {
        fn_00131018_addTouchBindings(instance, &all);
    }
    XrInteractionProfileSuggestedBinding merged = *suggested;
    merged.countSuggestedBindings = (uint32_t)all.size();
    merged.suggestedBindings = all.data();
    XrResult r = real(instance, &merged);
    if (r >= 0) {
        g_0019a708 = true;
        return r;
    }
    LOGW("Merged bindings for %s failed (%d); using original", profile, r);
    return real(instance, suggested);
}

// 00131518
extern "C" XrResult xrAttachSessionActionSets(XrSession session, const XrSessionActionSetsAttachInfo* info) {
    auto real = REAL_XR(xrAttachSessionActionSets);
    if (!real) return XR_ERROR_RUNTIME_FAILURE;
    if (!info || g_0019a3c0 != session || !g_0019a4e8 || !g_0019a4f0) return real(session, info);

    if (!g_0019a708 && g_0019a3b8) {
        // The game suggested nothing we could join (hands only, for example). This is the last chance for our own bindings.
        auto toPath = REAL_XR(xrStringToPath);
        auto suggest = REAL_XR(xrSuggestInteractionProfileBindings);
        XrPath profile = XR_NULL_PATH;
        if (toPath && suggest && toPath(g_0019a3b8, "/interaction_profiles/oculus/touch_controller", &profile) >= 0) {
            std::vector<XrActionSuggestedBinding> own;
            fn_00131018_addTouchBindings(g_0019a3b8, &own);
            XrInteractionProfileSuggestedBinding s{XR_TYPE_INTERACTION_PROFILE_SUGGESTED_BINDING};
            s.interactionProfile = profile;
            s.countSuggestedBindings = (uint32_t)own.size();
            s.suggestedBindings = own.data();
            if (suggest(g_0019a3b8, &s) >= 0) g_0019a708 = true;
        }
    }
    std::vector<XrActionSet> sets(info->actionSets, info->actionSets + info->countActionSets);
    sets.push_back(g_0019a4e8);
    sets.push_back(g_0019a4f0);
    XrSessionActionSetsAttachInfo more = *info;
    more.countActionSets = (uint32_t)sets.size();
    more.actionSets = sets.data();
    XrResult r = real(session, &more);
    if (r >= 0) {
        g_0019a709 = true;
        LOGI("Attached metulas_toggle_set + metulas_ui_set (priority=10000)!");
        return r;
    }
    LOGE("xrAttachSessionActionSets with shim failed (%d); falling back", r);
    return real(session, info);
}

// 00131acc: once per frame of the game. This is the clock of the menu input (fn_00131f08, part 2).
extern "C" XrResult xrSyncActions(XrSession session, const XrActionsSyncInfo* info) {
    auto real = REAL_XR(xrSyncActions);
    if (!real) return XR_ERROR_RUNTIME_FAILURE;
    if (g_0019a3c0 != session || !info || !g_0019a709 || !g_0019a4e8) return real(session, info);

    std::vector<XrActiveActionSet> sets(info->activeActionSets, info->activeActionSets + info->countActiveActionSets);
    sets.push_back({g_0019a4e8, XR_NULL_PATH});
    if ((g_0019a760 || g_0019a764 > 0.01f) && g_0019a4f0) sets.push_back({g_0019a4f0, XR_NULL_PATH});
    XrActionsSyncInfo more = *info;
    more.countActiveActionSets = (uint32_t)sets.size();
    more.activeActionSets = sets.data();
    XrResult r = real(session, &more);
    if (r >= 0 && g_0019b798 != 0) {
        const int64_t now = nowMs();
        g_0019a728 = now;
        float dt = 1.0f / 72.0f;
        if (g_0019a768 > 0) dt = std::fmax(std::fmin((now - g_0019a768) * 0.001f, 0.05f), 0.004f);
        g_0019b7a0 = g_0019b798;
        g_0019a768 = now;
        fn_00131f08_frameUpdate(dt, g_0019b798);            // Ghidra drops the second argument
    }
    return r;
}
