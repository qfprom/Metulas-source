// 0016f230: once per frame, asks Java for a GPU picture (browser, video) that lies on a panel.
// Its large first part builds the SteamVR windows and is left out.
#include "panels.h"

extern uint8_t g_001c10c0;                      // SteamVR windows are shown
extern int     g_001c10c4;                      // their number
extern float   g_001c1110;                      // fade of their pointer
extern float   g_001ce2b0[2];                   // SteamVR only: [0] dimming 0 .. 0.82, [1] eased pitch offset (001811a0 reads it)
extern float   g_001c0d2c;                      // frame()[0x33] floor mode
extern jmethodID g_001bc158;                    // MainActivity.onSteamLayers(int, boolean, float[]) -> int
extern jfloatArray g_001bc160;                  // global float[0x49a]
extern GLuint  g_001bc168;                      // external texture for these layers

extern jmethodID g_001bc140;                    // MainActivity.onGpuLayer(int texture, boolean srgb, float[32]) -> int
extern jfloatArray g_001bc148;                  // global float[32]
extern GLuint g_001bc150;                       // external texture Java attaches its SurfaceTexture to
extern int    g_001ce8a4;                       // 0 = nothing to draw, else kind of texture (see 0017aea8)
extern float  g_001ce8a8[32];                   // 0..15 texture matrix, 16 panel, 17..20 rectangle, 30 order (see 0017aea8)

jint fn_00148c50_callInt(JNIEnv*, jobject, jmethodID, ...);

// @0016f230
void fn_0016f230() {
    g_001c10c0 = 0;
    g_001c10c4 = 0;
    if (((unsigned)(long)g_001c0d08 & kSteamVr) && g_001c0d2c <= 1.5f && g_001bc158 && g_001bc160 && g_001bc168) {
        // LEFT OUT: SteamVR windows, the whole block up to 00170bcc. Nothing in it runs without the condition above.
        //  - Head or ray movement (dot < 0.99985) resets the idle time g_001cdfcc; g_001ce2b0[0] (dimming) goes to at
        //    most 0.82, +0.5 per second when idle, -4 per second when not. The ray stays for 0.35 s after a grip.
        //  - Sends 0x26 floats (head, hands, active hand) to onSteamLayers(g_001bc168, srgb, float[]) and reads back
        //    0x49a floats: header of 0x12, then at most 40 windows of 0x1d floats, into g_001c1114[] (stride 0xcc,
        //    count g_001c10c4). A grabbed window uses the state g_001bbe78.. that 00167ca8 writes.
        //  - Panel 5 is placed in front of the largest window while it is shown (> 0.003) and was not moved.
        //  - On the phone (g_001c0d58 == 0) g_001ce2b4 eases to -0.36 or 0, factor 0.14.
        //  - Ray test 00182620; fade g_001c1110 +0.16 / -0.09 per frame, held for 0.6 s after the last hit.
    } else {
        g_001ce2b0[0] = g_001ce2b0[1] = 0.0f;
        g_001c1110 = 0.0f;
    }

    g_001ce8a4 = 0;
    if (!g_001bc140 || !g_001bc148 || !g_001bc150) return;
    JNIEnv* e = g_001bc018;
    glActiveTexture(GL_TEXTURE0);               // Java calls SurfaceTexture.updateTexImage on this thread
    g_001ce8a4 = fn_00148c50_callInt(e, g_001bc020, g_001bc140, (jint)g_001bc150, (jboolean)g_001c0490, g_001bc148);
    if (e->ExceptionCheck()) {
        e->ExceptionDescribe();
        e->ExceptionClear();
        g_001ce8a4 = 0;
    } else if (g_001ce8a4 != 0) {
        e->GetFloatArrayRegion(g_001bc148, 0, 32, g_001ce8a8);
    }
}

// LEFT OUT: 00167ca8 (grab and move of SteamVR windows, state g_001bbe78..g_001bbfa0), 00182620 (ray against SteamVR
// windows; returns -1 and 1e9 when there are none).
// LEFT OUT, Rift Core 2.0 (flag kRift20): 00181874 loads the models and pictures of rift2/ and program g_001ce2c0,
// 00181b40 ray against a triangle, 00181d48 pose of the belt, 00181fac reads an .rmsh model ("RMSH").
