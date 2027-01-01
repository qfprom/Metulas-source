// 00149cf8 .. 00149e34, 0014a748, 0014a768: connection between GameView and the menu of libmetulas_menu.so.
#include "types.h"

// 00149cf8
// The menu library finds this exported function with dlsym in xrCreateInstance. The pointer is kept, not copied.
extern "C" void metulasMenuLink(MenuLink* link) {
    link->menuShown = fn_00149d18_menuShown;
    link->pointerMode = fn_00149e34_pointerMode;
    g_0017c8f0_menuLink = link;
}

// 00149d18: menu library -> GameView.onMenu(boolean)
void fn_00149d18_menuShown(int32_t shown) {
    JniScope jni;
    if (jni.env && g_0017c8c0_gameView && g_0017c900_onMenu) {
        jni.env->CallVoidMethod(g_0017c8c0_gameView, g_0017c900_onMenu, shown & 1);
        jni.failed();
    }
}

// 00149e34: how the user points at the menu. 2 = game pad or viewer, 1 = finger on the screen, 0 = not at all.
int32_t fn_00149e34_pointerMode() {
    std::lock_guard<std::mutex> guard(g_0017c4a8_screen.mutex);
    return g_0017c4a8_screen.viewer || g_0017c4a8_screen.pad ? 2 : g_0017c4a8_screen.pointing;
}

// 0014a748: GameView.nMenu(int) -> int, the home button. nMenu(1) toggles the menu.
// Answer: 0 = no menu, 1 = closed, 2 = open, 3 = the game needs OverlayActivity instead.
extern "C" jint fn_0014a748_nMenu(JNIEnv*, jclass, jint toggle) {
    return g_0017c8f0_menuLink ? g_0017c8f0_menuLink->home(toggle) : 0;
}

// 0014a768: GameView.nHit(float, float) -> boolean. Does a touch at x, y (-1..1, y up) hit the menu?
// The ray starts at the head, in a space whose origin is at eye height.
extern "C" jboolean fn_0014a768_nHit(JNIEnv*, jclass, jfloat x, jfloat y) {
    if (!g_0017c8f0_menuLink) return JNI_FALSE;
    Vec3 origin, direction;
    {
        std::lock_guard<std::mutex> guard(g_0017c4a8_screen.mutex);
        const Pose head = fn_0013f174_headPose(nowNs());
        float tanX, tanY;
        viewTangents(g_0017c4a8_screen, tanX, tanY);
        direction = rotate(head.rot, {tanX * x, tanY * y, -1.0f});
        origin = {head.pos.x, head.pos.y - g_0017c4a8_screen.eyeHeight, head.pos.z};
    }
    return g_0017c8f0_menuLink->hit(&origin, &direction) & 1;
}
