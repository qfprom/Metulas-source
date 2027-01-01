// Objects of libmetulas_xr.so that no other file defines: plain variables (types.h in part1 says what they are for)
// and the table of native methods of GameView. Objects with a constructor are in part3/0014e76c_static_init.cpp.
#include "part3/types.h"

GlState g_0017c598_gl{};
Pose g_0017c5d8_pointedPose[2];
Instance* g_0017c680_instance;
Session* g_0017c6e0_session;
JavaVM* g_0017c868_vm;
jobject g_0017c870_activity;
jmethodID g_0017c878_onEnded;
ANativeWindow* g_0017c8a0_window;
jmethodID g_0017c8a8_onPicture;
jobject g_0017c8c0_gameView;
jmethodID g_0017c8c8_buzz;
jclass g_0017c8f8_gameViewClass;
jmethodID g_0017c900_onMenu;
std::atomic<int32_t> g_0017c908_windowGeneration{0};
bool g_0017c90c_paused;
std::once_flag g_0017c910_sensorOnce;
int64_t g_0017c918_handTime[2];
float g_0017c928_pointedBlend[2];

extern "C" {
void fn_00149f74_nSurface(JNIEnv*, jclass, jobject);
void fn_0014a080_nPause(JNIEnv*, jclass, jboolean);
void fn_0014a0dc_nScreen(JNIEnv*, jclass, jint, jint, jint, jfloat);
void fn_0014a158_nLook(JNIEnv*, jclass, jfloat, jfloat);
void fn_0014a1cc_nStick(JNIEnv*, jclass, jint, jfloat, jfloat);
void fn_0014a234_nAnalog(JNIEnv*, jclass, jint, jfloat, jfloat);
void fn_0014a2ac_nButtons(JNIEnv*, jclass, jint);
void fn_0014a2e0_nPoint(JNIEnv*, jclass, jboolean, jfloat, jfloat);
void fn_0014a340_nReach(JNIEnv*, jclass, jint, jfloat, jfloat, jfloat, jfloat, jfloat);
void fn_0014a454_nMode(JNIEnv*, jclass, jboolean, jboolean, jfloatArray);
void fn_0014a548_nRecenter(JNIEnv*, jclass);
void fn_0014a70c_nPad(JNIEnv*, jclass, jboolean);
jint fn_0014a748_nMenu(JNIEnv*, jclass, jint);
jboolean fn_0014a768_nHit(JNIEnv*, jclass, jfloat, jfloat);
}

extern const JNINativeMethod g_00174a00_natives[14] = {
    {"nSurface", "(Landroid/view/Surface;)V", (void*)fn_00149f74_nSurface},
    {"nPause", "(Z)V", (void*)fn_0014a080_nPause},
    {"nScreen", "(IIIF)V", (void*)fn_0014a0dc_nScreen},
    {"nLook", "(FF)V", (void*)fn_0014a158_nLook},
    {"nStick", "(IFF)V", (void*)fn_0014a1cc_nStick},
    {"nAnalog", "(IFF)V", (void*)fn_0014a234_nAnalog},
    {"nButtons", "(I)V", (void*)fn_0014a2ac_nButtons},
    {"nPoint", "(ZFF)V", (void*)fn_0014a2e0_nPoint},
    {"nReach", "(IFFFFF)V", (void*)fn_0014a340_nReach},
    {"nMode", "(ZZ[F)V", (void*)fn_0014a454_nMode},
    {"nRecenter", "()V", (void*)fn_0014a548_nRecenter},
    {"nPad", "(Z)V", (void*)fn_0014a70c_nPad},
    {"nMenu", "(I)I", (void*)fn_0014a748_nMenu},
    {"nHit", "(FF)Z", (void*)fn_0014a768_nHit},
};
