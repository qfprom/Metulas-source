// 00149f74 .. 0014a748: native methods of com.stormwiwormpi.metulas.vr.GameView. Part 1 registers them in
// xrCreateInstance from the table at 00174a00 (14 entries):
//   nSurface (Landroid/view/Surface;)V   nPause (Z)V        nScreen (IIIF)V   nLook (FF)V     nStick (IFF)V
//   nAnalog (IFF)V                       nButtons (I)V      nPoint (ZFF)V     nReach (IFFFFF)V
//   nMode (ZZ[F)V                        nRecenter ()V      nPad (Z)V         nMenu (I)I      nHit (FF)Z
// nMenu and nHit are in 00149cf8_menu_link.cpp. Ghidra made no functions of these, except nSurface.
// The arguments come from the game's own process and are not checked beyond what is shown here.
#include "types.h"

// 00149f74: a new drawing surface, or null when it is gone. What was made for the old surface goes first.
extern "C" void fn_00149f74_nSurface(JNIEnv* env, jclass, jobject surface) {
    std::lock_guard<std::recursive_mutex> guard(g_0017c688_lock);
    if (Session* session = g_0017c6e0_session) {
        if (session->vulkan) {
            fn_0014a9b8_destroyVkSwapchain();
            if (g_0017c718_vk.surface) vkDestroySurfaceKHR(session->vkInstance, g_0017c718_vk.surface, nullptr);
            g_0017c718_vk.surface = VK_NULL_HANDLE;
        } else if (g_0017c598_gl.window) {
            eglDestroySurface(session->eglDisplay, g_0017c598_gl.window);
            g_0017c598_gl.window = EGL_NO_SURFACE;
        }
    }
    g_0017c718_vk.windowGeneration = -1;
    g_0017c598_gl.windowGeneration = -1;
    if (g_0017c8a0_window) ANativeWindow_release(g_0017c8a0_window);
    g_0017c8a0_window = surface ? ANativeWindow_fromSurface(env, surface) : nullptr;
    g_0017c908_windowGeneration.fetch_add(1);   // 0016b9a0, acquire and release
    fn_00135c38_updateSession();
}

// 0014a080
extern "C" void fn_0014a080_nPause(JNIEnv*, jclass, jboolean paused) {
    std::lock_guard<std::recursive_mutex> guard(g_0017c688_lock);
    g_0017c90c_paused = paused != 0;
    fn_00135c38_updateSession();
}

// 0014a0dc: the sides may come in any order. A rate of 20 Hz or less is ignored.
extern "C" void fn_0014a0dc_nScreen(JNIEnv*, jclass, jint a, jint b, jint rotation, jfloat refreshRate) {
    Screen& s = g_0017c4a8_screen;
    std::lock_guard<std::mutex> guard(s.mutex);
    s.rotation = rotation;
    s.width = a > b ? a : b;
    s.height = b < a ? b : a;
    if (refreshRate > 20.0f) s.refreshRate = refreshRate;
}

// 0014a158: turns the view, in radians.
extern "C" void fn_0014a158_nLook(JNIEnv*, jclass, jfloat yaw, jfloat pitch) {
    Screen& s = g_0017c4a8_screen;
    std::lock_guard<std::mutex> guard(s.mutex);
    s.yaw += yaw;
    s.pitch = clampf(s.pitch + pitch, -1.45f, 1.45f);
}

// 0014a1cc: hand 0 left, 1 right (only bit 0 counts, also in nAnalog and nReach).
extern "C" void fn_0014a1cc_nStick(JNIEnv*, jclass, jint hand, jfloat x, jfloat y) {
    Screen& s = g_0017c4a8_screen;
    std::lock_guard<std::mutex> guard(s.mutex);
    s.stick[hand & 1][0] = clampf(x, -1.0f, 1.0f);
    s.stick[hand & 1][1] = clampf(y, -1.0f, 1.0f);
}

// 0014a234
extern "C" void fn_0014a234_nAnalog(JNIEnv*, jclass, jint hand, jfloat trigger, jfloat grip) {
    Screen& s = g_0017c4a8_screen;
    std::lock_guard<std::mutex> guard(s.mutex);
    s.analog1[hand & 1] = clampf(trigger, 0.0f, 1.0f);
    s.analog2[hand & 1] = clampf(grip, 0.0f, 1.0f);
}

// 0014a2ac: all buttons at once, see InputButton.
extern "C" void fn_0014a2ac_nButtons(JNIEnv*, jclass, jint buttons) {
    std::lock_guard<std::mutex> guard(g_0017c4a8_screen.mutex);
    g_0017c4a8_screen.buttons = static_cast<uint32_t>(buttons);
}

// 0014a2e0: the finger that points; the last place stays when it is lifted.
extern "C" void fn_0014a2e0_nPoint(JNIEnv*, jclass, jboolean pointing, jfloat x, jfloat y) {
    Screen& s = g_0017c4a8_screen;
    std::lock_guard<std::mutex> guard(s.mutex);
    s.pointing = pointing != 0;
    if (pointing) {
        s.pointX = x;
        s.pointY = y;
    }
}

// 0014a340: moves (metres) and turns (radians) a hand, relative to where it is.
extern "C" void fn_0014a340_nReach(JNIEnv*, jclass, jint hand, jfloat x, jfloat y, jfloat z, jfloat turnA, jfloat turnB) {
    Screen& s = g_0017c4a8_screen;
    std::lock_guard<std::mutex> guard(s.mutex);
    Vec3& reach = s.reach[hand & 1];
    float* turn = s.turn[hand & 1];
    reach.x = clampf(reach.x + x, -0.6f, 0.6f);
    reach.y = clampf(reach.y + y, -0.6f, 0.7f);
    reach.z = clampf(reach.z + z, -0.3f, 0.6f);
    turn[0] = clampf(turn[0] + turnA, -1.4f, 1.4f);
    turn[1] = clampf(turn[1] + turnB, -1.4f, 1.4f);
}

// 0014a454: gyro = the head follows the motion sensor, viewer = two pictures for a VR viewer.
// An array that is null or shorter than 7 leaves the lens values as they are.
extern "C" void fn_0014a454_nMode(JNIEnv* env, jclass, jboolean gyro, jboolean viewer, jfloatArray lens) {
    Screen& s = g_0017c4a8_screen;
    float v[7];
    bool haveLens = false;
    if (lens && env->GetArrayLength(lens) >= 7) {
        env->GetFloatArrayRegion(lens, 0, 7, v);
        haveLens = true;
    }
    std::lock_guard<std::mutex> guard(s.mutex);
    if (haveLens) {
        s.ipdMm = v[0];
        s.lens1 = v[1];
        s.lens2 = v[2];
        s.lens3 = v[3];
        s.lens4 = v[4];
        s.lens5 = v[5];
        s.halfFov = v[6];
    }
    s.pitch = 0.0f;
    s.gyro = gyro != 0;
    s.viewer = viewer != 0;
}

// 0014a548: the way the phone looks now becomes forward, and both hands go back to their rest place.
extern "C" void fn_0014a548_nRecenter(JNIEnv*, jclass) {
    Screen& s = g_0017c4a8_screen;
    std::lock_guard<std::mutex> guard(s.mutex);
    s.yaw = 0.0f;
    s.pitch = 0.0f;
    if (s.sensorValid) s.sensorYaw = sensorYawOf(s.sensorRot, s.rotation);
    for (int hand = 0; hand < 2; hand++) {
        s.reach[hand] = {0, 0, 0};
        s.turn[hand][0] = s.turn[hand][1] = 0.0f;
    }
}

// 0014a70c: a game pad is connected.
extern "C" void fn_0014a70c_nPad(JNIEnv*, jclass, jboolean connected) {
    std::lock_guard<std::mutex> guard(g_0017c4a8_screen.mutex);
    g_0017c4a8_screen.pad = connected != 0;
}
