// Session: creation, hand trackers, end, events. Also the small senders that the events use.
#include "globals.h"
#include <sys/socket.h>
#include <cstdlib>

static XrPosef identity() { return {{0, 0, 0, 1}, {0, 0, 0}}; }

// 0012bc04: the game is stopping (true) or runs again (false). While it is stopping, the link thread keeps a connection
// over which the home app can end the process; the started thread ends that state after a while (part 5).
void fn_0012bc04_setStopping(bool stopping) {
    int32_t number = ++g_001a4434;                          // makes an older thread of this kind stop
    if (!stopping) {
        g_001a441c = false;
        return;
    }
    pthread_t t = 0;
    if (pthread_create(&t, nullptr, fn_0014ed8c_graceThread, (void*)(intptr_t)number) == 0) pthread_detach(t);
}

// 0012bc84: sizes of the seven panels. The used size is kept when the host sent one already.
void fn_0012bc84_panelDefaults() {
    static const struct { int32_t texW, texH; float widthM, heightM, usedW, usedH; } defaults[7] = {   // unrolled in the binary
        {1024, 1024, 0.9f, 0.9f, 1024, 1024},
        {1440, 420, 1.2f, 0.35f, 1440, 420},
        {1920, 1280, 1.6f, 1.0666667f, 1536, 1056},
        {1280, 624, 0.92f, 0.4485f, 1280, 624},
        {1920, 1280, 1.6f, 1.0666667f, 1536, 1056},
        {1920, 1280, 1.6f, 1.0666667f, 1536, 1056},
        {960, 176, 0.62f, 0.113666661f, 960, 176},
    };
    for (int k = 0; k < 7; k++) {
        Panel& p = g_0019aae8[k];
        std::lock_guard<std::mutex> lock(p.lock);
        p.texW = defaults[k].texW;
        p.texH = defaults[k].texH;
        p.widthM = defaults[k].widthM;
        p.heightM = defaults[k].heightM;
        if (p.usedW <= 0) p.usedW = defaults[k].usedW;
        if (p.usedH <= 0) p.usedH = defaults[k].usedH;
    }
}

// 0012bf54: hand trackers of our own, so that bare hands can act as controllers in any game.
void fn_0012bf54_makeHandTrackers() {
    fn_0014dab8_loadRuntime();
    PFN_xrGetInstanceProcAddr get = nullptr;
    if (g_001a4480) {
        get = g_001a4470;
        if (!get) get = (PFN_xrGetInstanceProcAddr)dlsym(g_001a4480, "xrGetInstanceProcAddr");
    }
    if (!get || !g_0019a4cc || !g_0019a3b8 || !g_0019a3c0) return;
    PFN_xrCreateHandTrackerEXT create = nullptr;
    get(g_0019a3b8, "xrCreateHandTrackerEXT", (PFN_xrVoidFunction*)&create);
    if (!g_00190730) get(g_0019a3b8, "xrLocateHandJointsEXT", (PFN_xrVoidFunction*)&g_00190730);
    if (!create) return;
    for (int h = 0; h < 2; h++) {
        if (g_00190720[h]) continue;
        XrHandTrackerEXT tracker = XR_NULL_HANDLE;
        XrHandTrackerCreateInfoEXT info{XR_TYPE_HAND_TRACKER_CREATE_INFO_EXT};
        info.hand = h == 0 ? XR_HAND_LEFT_EXT : XR_HAND_RIGHT_EXT;
        info.handJointSet = XR_HAND_JOINT_SET_DEFAULT_EXT;
        if (create(g_0019a3c0, &info, &tracker) >= 0) {
            g_00190720[h] = tracker;
            LOGI("Early bare-hand tracker %d ready (put controllers down to use hands!)", h);
        }
    }
}

// 0012b784
extern "C" XrResult xrCreateSession(XrInstance instance, const XrSessionCreateInfo* info, XrSession* session) {
    auto real = REAL_XR(xrCreateSession);
    if (!real) return XR_ERROR_RUNTIME_FAILURE;
    MetulasCallGuard guard;
    fn_00129148_beginMetulasCall(&guard);
    XrResult r = real(instance, info, session);
    fn_001293f0_endMetulasCall(&guard);
    if (!session || r < 0 || !*session) return r;

    ++g_001a4434;
    g_001a441c = false;
    if (g_0019a3b8 != instance) {                           // the instance was not made through this library
        fn_0012a7b4_resetState();
        g_0019a3b8 = instance;
        fn_0012ac70_createActions(instance);
    }
    g_0019a3c0 = *session;
    g_0019a3c8 = 0;
    g_0019a3d0 = false;
    memset(&g_0019a3d8, 0, sizeof g_0019a3d8);
    g_0019b748 = false;
    g_0019a709 = false;
    g_0019a738 = 0;
    fn_0012bc84_panelDefaults();

    for (auto* n = (const XrBaseInStructure*)info->next; n; n = n->next) {
        if (n->type == XR_TYPE_GRAPHICS_BINDING_VULKAN_KHR) {
            auto* b = (const XrGraphicsBindingVulkanKHR*)n;
            g_0019a3c8 = 2;
            g_0019a3d8.instance = b->instance;
            g_0019a3d8.physicalDevice = b->physicalDevice;
            g_0019a3d8.device = b->device;
            g_0019a3d8.queueFamily = b->queueFamilyIndex;
            g_0019a3d8.queueIndex = b->queueIndex;
        } else if (n->type == XR_TYPE_GRAPHICS_BINDING_OPENGL_ES_ANDROID_KHR) {
            g_0019a3c8 = 1;
        }
    }

    if (auto createSpace = REAL_XR(xrCreateReferenceSpace)) {
        XrReferenceSpaceCreateInfo s{XR_TYPE_REFERENCE_SPACE_CREATE_INFO};
        s.poseInReferenceSpace = identity();
        s.referenceSpaceType = XR_REFERENCE_SPACE_TYPE_LOCAL;
        createSpace(g_0019a3c0, &s, &g_0019a4d8);
        s.referenceSpaceType = XR_REFERENCE_SPACE_TYPE_VIEW;
        createSpace(g_0019a3c0, &s, &g_0019a4e0);
    }
    if (auto createSpace = REAL_XR(xrCreateActionSpace)) {
        for (int h = 0; h < 2; h++) {
            XrActionSpaceCreateInfo s{XR_TYPE_ACTION_SPACE_CREATE_INFO};
            s.poseInActionSpace = identity();
            if (g_0019a4f8.aimPose[h]) {
                s.action = g_0019a4f8.aimPose[h];
                createSpace(g_0019a3c0, &s, &g_0019a5f0[h]);
            }
            if (g_0019a4f8.gripPose[h]) {
                s.action = g_0019a4f8.gripPose[h];
                createSpace(g_0019a3c0, &s, &g_0019a600[h]);
            }
        }
    }
    fn_0012bf54_makeHandTrackers();

    if (!g_0019b758.exchange(true)) {
        int32_t number = ++g_001a4430;
        pthread_create(&g_0019b790, nullptr, fn_0012c0f4_linkThread, (void*)(uintptr_t)(uint32_t)number);
        pthread_detach(g_0019b790);                         // the result of pthread_create is not looked at
    }
    LOGI("Hooked xrCreateSession -> %p (gfx=%d)", (void*)g_0019a3c0, g_0019a3c8);
    return r;
}

// 0012e230
extern "C" XrResult xrDestroySession(XrSession session) {
    if (g_0019a3c0 == session) {
        fn_0012a2c4_destroyFovWarp(true);
        g_0019b748 = false;
        g_0019a3c0 = XR_NULL_HANDLE;
        g_0019a709 = false;
        g_0019a760 = false;
        g_0019a764 = 0;
        // The hand trackers are not cleared. In a second session of the same instance they are stale, and
        // fn_0012bf54 makes no new ones, because they are not null.
    }
    auto real = REAL_XR(xrDestroySession);
    return real ? real(session) : XR_ERROR_RUNTIME_FAILURE;
}

// 0012e320
extern "C" XrResult xrPollEvent(XrInstance instance, XrEventDataBuffer* event) {
    auto real = REAL_XR(xrPollEvent);
    if (!real) return XR_ERROR_RUNTIME_FAILURE;
    XrResult r = real(instance, event);

    if (event && r == XR_EVENT_UNAVAILABLE && g_0019a3c0) {
        // Nothing waits: say that the controllers changed when bare hands took over or let go.
        if (!g_0019aa10.exchange(false)) return XR_EVENT_UNAVAILABLE;
        auto* e = (XrEventDataInteractionProfileChanged*)event;
        e->type = XR_TYPE_EVENT_DATA_INTERACTION_PROFILE_CHANGED;
        e->next = nullptr;
        e->session = g_0019a3c0;
        LOGI("Emitted synthetic XR_TYPE_EVENT_DATA_INTERACTION_PROFILE_CHANGED for bare-hand controller emulation");
        return XR_SUCCESS;
    }
    if (!event || r != XR_SUCCESS) return r;

    if (event->type == XR_TYPE_EVENT_DATA_INTERACTION_PROFILE_CHANGED && g_0019b798 > 0)
        fn_0012e6d8_updateBareHands(1.0f / 72.0f, g_0019b798);       // Ghidra drops the second argument
    if (event->type != XR_TYPE_EVENT_DATA_SESSION_STATE_CHANGED) return r;
    auto* e = (const XrEventDataSessionStateChanged*)event;
    if (e->session != g_0019a3c0) return r;

    const int32_t before = g_0019a70c, state = e->state;
    g_0019a70c = state;
    if (state >= XR_SESSION_STATE_READY && state <= XR_SESSION_STATE_FOCUSED) {
        ++g_001a4434;                                       // fn_0012bc04(false), inlined
        g_001a441c = false;
    } else if (state == XR_SESSION_STATE_STOPPING) {
        fn_0012bc04_setStopping(true);
    }
    const int64_t now = nowMs();
    if (state == XR_SESSION_STATE_FOCUSED) {
        g_0019a710 = now;
        return r;
    }
    if (before != XR_SESSION_STATE_FOCUSED || state != XR_SESSION_STATE_VISIBLE) return r;

    // FOCUSED -> VISIBLE is how the press of the Meta button shows itself: the system menu takes the focus.
    bool pressed = g_0019a710 > 0 && now - g_0019a710 > 349 && !g_0019a730;
    if (const char* opens = getenv("METULAS_GAME_OPENS"))             // ms, set by the home app: start of the game
        if (now - atoll(opens) < 3000) pressed = false;
    if (pressed && !g_001a4414 && !g_0019b759) fn_0012fe14_launchPackage("com.claude.metaulas", false);
    if (!(pressed && !g_001a4414) || !g_0019b759 || !g_0019a750) return r;

    if (!g_0019a760) {
        if (now - g_0019a718 < 1000) return r;
        g_0019b710.cursorValid = 0;
        g_0019a772 = false;
        g_0019b710.cursorAlpha = 0;
        g_0019b69c.panel = -1;
        g_0019a760 = true;
        g_0019a718 = now;
        g_0019a720 = now;
        fn_00130264_sendMenuOpened(g_0019b798);
        fn_001302bc_startReturnThread();
        LOGI("Meta button -> Opening Metulas 3D Menu in-game!");
    } else {
        if (now - g_0019a718 < 2000) return r;
        g_0019b69c.panel = -1;
        g_0019a760 = false;
        uint8_t closed = 0;
        g_0019a718 = now;
        g_0019a720 = now;
        fn_00130308_sendMessage(2, &closed, 1);
        fn_001302bc_startReturnThread();
        LOGI("Meta button -> Closing Metulas 3D Menu");
    }
    return r;
}

// 00130264: tells the home app that the menu is open. The SteamVR style menu needs the poses first.
void fn_00130264_sendMenuOpened(XrTime time) {
    if (g_0019a798 == 6 && time > 0 && !g_001a4414) fn_00150d2c_sendHeadAndHands(time);
    uint8_t open = 1;
    fn_00130308_sendMessage(2, &open, 1);
}

// 001302bc: the thread brings the game back in front of the system menu
int fn_001302bc_startReturnThread() {
    pthread_t t = 0;
    int r = pthread_create(&t, nullptr, fn_00151330_returnToGameThread, nullptr);
    return r == 0 ? pthread_detach(t) : r;
}

static bool sendAll(int fd, const void* data, size_t size) {                       // inlined
    auto* p = (const uint8_t*)data;
    while (size) {
        ssize_t n = send(fd, p, size, MSG_NOSIGNAL);
        if (n <= 0) return false;
        p += n;
        size -= n;
    }
    return true;
}

// 00130308: one message to the home app: u8 type, u32 size, data. Blocks while the other side does not read.
void fn_00130308_sendMessage(uint8_t type, const void* data, uint32_t size) {
    std::lock_guard<std::mutex> lock(g_0019b768);
    if (g_0019b764 < 0) return;
    uint8_t head[5] = {type};
    memcpy(head + 1, &size, 4);
    if (sendAll(g_0019b764, head, 5) && sendAll(g_0019b764, data, size)) return;
    shutdown(g_0019b764, SHUT_RDWR);                        // the link thread closes it and connects again
    g_0019b764 = -1;
    g_0019b759 = false;
}
