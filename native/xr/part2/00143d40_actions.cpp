// 00143d40..001445a0: action sets, actions and suggested bindings.
#include "types.h"

// @00143d40. Duplicate names are not refused, and names are not checked for allowed characters.
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrCreateActionSet(XrInstance, const XrActionSetCreateInfo* createInfo, XrActionSet* actionSet) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    if (!createInfo->actionSetName[0] || !createInfo->localizedActionSetName[0]) return XR_ERROR_NAME_INVALID;
    *actionSet = (XrActionSet) new ActionSet{createInfo->actionSetName, createInfo->priority, {}, false};
    return XR_SUCCESS;
}

// @00143e6c. Nothing is freed.
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrDestroyActionSet(XrActionSet) { return XR_SUCCESS; }

// @00143e74
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrCreateAction(XrActionSet actionSet, const XrActionCreateInfo* createInfo, XrAction* action) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    auto* set = (ActionSet*)actionSet;
    if (set->attached) return XR_ERROR_ACTIONSETS_ALREADY_ATTACHED;
    auto* a = new Action();
    a->set = set;
    a->name = createInfo->actionName;
    a->type = createInfo->actionType;
    a->subactionPaths.assign(createInfo->subactionPaths, createInfo->subactionPaths + createInfo->countSubactionPaths);
    set->actions.push_back(a);
    *action = (XrAction)a;
    return XR_SUCCESS;
}

// @00144090. Nothing is freed, and the action stays in its set.
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrDestroyAction(XrAction) { return XR_SUCCESS; }

// @00144098
extern "C" XRAPI_ATTR XrResult XRAPI_CALL xrSuggestInteractionProfileBindings(XrInstance, const XrInteractionProfileSuggestedBinding* suggested) {
    std::lock_guard<std::recursive_mutex> lock(g_0017c688_lock);
    // Any path with this start is accepted, known profile or not.
    if (pathString(suggested->interactionProfile).rfind("/interaction_profiles/", 0) != 0) return XR_ERROR_PATH_UNSUPPORTED;
    for (uint32_t i = 0; i < suggested->countSuggestedBindings; i++)
        if (((Action*)suggested->suggestedBindings[i].action)->set->attached) return XR_ERROR_ACTIONSETS_ALREADY_ATTACHED;

    // A new suggestion replaces the old one of this profile, but only for the actions named in it.
    std::set<Action*> cleared;
    for (uint32_t i = 0; i < suggested->countSuggestedBindings; i++) {
        auto* a = (Action*)suggested->suggestedBindings[i].action;
        if (cleared.insert(a).second) a->bindings[suggested->interactionProfile].clear();
        a->bindings[suggested->interactionProfile].push_back(suggested->suggestedBindings[i].binding);
    }
    return XR_SUCCESS;
}
