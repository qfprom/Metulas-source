// JNI functions of MainActivity, first half: guardian (play area), window row packing, still picture for the
// store or share view, room view, dimming, sky picture of the home environment.
// Java class: com.stormwiwormpi.metulas.MainActivity, all static native. Exported names are
// Java_com_stormwiwormpi_metulas_MainActivity_<name>.
#include "part1_common.h"
#define JFN(ret, name) extern "C" JNIEXPORT ret JNICALL Java_com_stormwiwormpi_metulas_MainActivity_##name

// ---------------------------------------------------------------- guardian, mutex g_001cf090 (main use in part 2)
extern std::mutex g_001cf090;
extern int   g_001cf0b8;                    // mode (Java guardMode)
extern int   g_001cf0bc;                    // look[0] as an integer: style
extern float g_001cf0c0[16];                // look[1..16]: colours and sizes; [4],[5] = g_001cf0d0, g_001cf0d4
extern std::vector<Vec2> g_001cf108;        // boundary polygon in metres (x, z)
extern std::vector<Vec2> g_001cf120;        // path that is being drawn
extern bool  g_001cf138;                    // polygon is closed and usable
extern bool  g_001cf13a;
extern bool  g_001cf13b;                    // reference space changed (set by 00148310)
extern int   g_001cf13c;
extern float g_001cf144;                    // floor height
extern int   g_001cf148;                    // change counter
extern std::vector<uint8_t> g_001cf150;     // 240 x 240 paint grid (150/158/160), see ../part2/guard_state.h
extern uint16_t g_001cf178;                 // two bytes: 178 tested below, 179 cleared by command 2
extern bool  g_001cf179, g_001cf17a, g_001cf17c;
extern float g_001cf184, g_001cf188;
extern Vec3  g_001cf190;                    // three floats, 9.0 = "no distance yet" = last distances to the boundary: head, left hand, right hand
extern Vec3  g_001cf1a4;                    // floor point in front of the player; x and z are used here
extern int   g_001bbb90;                    // counter value for which the cache below is valid
extern float g_001cdfb8, g_001cdfbc, g_001cdfc0;   // cached: largest inner circle diameter, area, path length
extern Vec3  g_001bbd50;  extern Quat g_001bbd5c;  // head

// @0013d3a4  48 points on a circle
std::vector<Vec2> fn_0013d3a4(float cx, float cz, float r) {
    std::vector<Vec2> v;
    for (int i = 0; i < 48; i++) { float a = i * 6.2831855f / 48.0f; v.push_back({cx + cosf(a) * r, cz + sinf(a) * r}); }
    return v;
}

// @0013d1a8
JFN(void, nativeGuardMode)(JNIEnv*, jclass, jint mode) {
    std::lock_guard<std::mutex> l(g_001cf090);
    if (g_001cf0b8 != mode) { g_001cf178 = 0; g_001cf148++; g_001cf0b8 = mode; }
}

// @0013d204
JFN(void, nativeGuardDo)(JNIEnv*, jclass, jint cmd, jfloat v) {
    std::lock_guard<std::mutex> l(g_001cf090);
    switch (cmd) {
        case 1:                                         // round stationary area, radius v
            g_001cf150.clear();
            g_001cf108 = fn_0013d3a4(g_001cf1a4.x, g_001cf1a4.z, v);
            g_001cf190 = {9.0f, 9.0f, 9.0f}; g_001cf138 = true; g_001cf120.clear();
            break;
        case 2:                                         // forget the boundary
            g_001cf138 = false; g_001cf150.clear(); g_001cf108.clear(); g_001cf120.clear(); g_001cf179 = false;
            break;
        case 3: case 4: g_001cf144 = v; break;          // floor height
        case 5: g_001cf0c0[4] = v; break;
        case 6: g_001cf0c0[5] = v; break;
        case 7: g_001cf13a = v > 0.5f; break;
        case 8: g_001cf13c = (int)v; break;
    }
    g_001cf148++;
}

// @0013d610  Finds the changed rows of a window picture. Copies them from `now` to `last`.
// Result: first row << 32 | last row, or -1 when equal or invalid.
JFN(jlong, nativeDiff)(JNIEnv* e, jclass, jintArray now, jintArray last, jint w, jint h) {
    if (!now || !last || w < 1 || h < 1) return -1;
    if (e->GetArrayLength(now) / w < h || e->GetArrayLength(last) / w < h) return -1;
    int* a = (int*)e->GetPrimitiveArrayCritical(now, nullptr); if (!a) return -1;
    int* b = (int*)e->GetPrimitiveArrayCritical(last, nullptr);
    jlong r = -1;
    if (b) {
        size_t row = (size_t)w * 4; int y0 = 0;
        while (y0 < h && memcmp(a + (size_t)y0 * w, b + (size_t)y0 * w, row) == 0) y0++;
        if (y0 < h) {
            int y1 = h - 1;
            while (y1 > y0 && memcmp(a + (size_t)y1 * w, b + (size_t)y1 * w, row) == 0) y1--;
            memcpy(b + (size_t)y0 * w, a + (size_t)y0 * w, row * (y1 - y0 + 1));
            r = (jlong)y0 << 32 | y1;
        }
        e->ReleasePrimitiveArrayCritical(last, b, 0);
    }
    e->ReleasePrimitiveArrayCritical(now, a, JNI_ABORT);
    return r;
}

// @0013d83c  Rows y0..y1 of `now` against `last`, packed into out + 9 as 32-bit words:
//   0x80000000 | n, colour    = n equal pixels (n >= 3)
//   n, colour * n             = n different pixels
// If the packed form is larger than 22/25 of the raw size the raw pixels are stored instead.
// all = true skips the comparison. Result: y0 << 48 | y1 << 32 | raw flag 0x80000000 | word count, or -1.
// The first 9 bytes of `out` stay free for the caller's header.
JFN(jlong, nativePack)(JNIEnv* e, jclass, jintArray now, jintArray last, jint w, jint y0, jint y1, jboolean all, jbyteArray out) {
    if (y1 < y0 || y0 < 0 || w < 1 || !now || !last || !out) return -1;
    int rows = std::min(e->GetArrayLength(now), e->GetArrayLength(last)) / w;
    if (y1 > rows - 1) y1 = rows - 1;
    if (rows <= y0) return -1;
    size_t row = (size_t)w * 4;
    if ((jlong)e->GetArrayLength(out) < (jlong)(row * (y1 - y0 + 1) + 9)) return -1;
    int* a = (int*)e->GetPrimitiveArrayCritical(now, nullptr); if (!a) return -1;
    jlong r = -1;
    if (int* b = (int*)e->GetPrimitiveArrayCritical(last, nullptr)) {
        if (uint8_t* o = (uint8_t*)e->GetPrimitiveArrayCritical(out, nullptr)) {
            if (!all) {
                while (y0 <= y1 && memcmp(a + (size_t)y0 * w, b + (size_t)y0 * w, row) == 0) y0++;
                while (y1 > y0 && memcmp(a + (size_t)y1 * w, b + (size_t)y1 * w, row) == 0) y1--;
            }
            if (y0 <= y1) {
                const int* src = a + (size_t)y0 * w;
                uint64_t n = (uint64_t)(y1 - y0 + 1) * w, limit = n * 22 / 25, used = 0, i = 0, flag = 0;
                uint32_t* dst = (uint32_t*)(o + 9);
                memcpy(b + (size_t)y0 * w, src, n * 4);
                while (i < n) {
                    uint64_t k;
                    if (i + 2 < n && src[i + 1] == src[i] && src[i + 2] == src[i + 1]) {
                        k = 3; while (i + k < n && src[i + k] == src[i]) k++;
                        if (used + 2 > limit) { flag = 0x80000000u; break; }
                        dst[used] = (uint32_t)k | 0x80000000u; dst[used + 1] = src[i]; used += 2;
                    } else {
                        k = 1;
                        while (i + k < n && !(i + k + 2 < n && src[i + k + 1] == src[i + k] && src[i + k + 2] == src[i + k + 1])) k++;
                        if (used + k + 1 > limit) { flag = 0x80000000u; break; }
                        dst[used] = (uint32_t)k; memcpy(dst + used + 1, src + i, k * 4); used += k + 1;
                    }
                    i += k;
                }
                if (flag) { memcpy(dst, src, n * 4); used = n; }
                r = (jlong)((uint64_t)y0 << 48 | (uint64_t)y1 << 32 | flag | used);
            }
            e->ReleasePrimitiveArrayCritical(out, o, 0);
        }
        e->ReleasePrimitiveArrayCritical(last, b, 0);
    }
    e->ReleasePrimitiveArrayCritical(now, a, JNI_ABORT);
    return r;
}

// @0013dd64  look: 17 floats; [0] = style number, [1..16] = colours and sizes of the guardian
JFN(void, nativeGuardLook)(JNIEnv* e, jclass, jfloatArray look) {
    if (!look || e->GetArrayLength(look) < 17) return;
    float v[17]; e->GetFloatArrayRegion(look, 0, 17, v);
    std::lock_guard<std::mutex> l(g_001cf090);
    g_001cf148++; g_001cf0bc = (int)lroundf(v[0]); memcpy(g_001cf0c0, v + 1, 64);
}

// @0013de10  saved boundary: x, z pairs
JFN(void, nativeGuardSet)(JNIEnv* e, jclass, jfloatArray pts, jboolean closed, jfloat floorY) {
    std::vector<Vec2> v;
    if (pts) { int n = e->GetArrayLength(pts) / 2; v.resize(n); if (n) e->GetFloatArrayRegion(pts, 0, n * 2, &v[0].x); }
    std::lock_guard<std::mutex> l(g_001cf090);
    g_001cf190 = {9.0f, 9.0f, 9.0f}; g_001cf138 = closed; g_001cf108.swap(v); g_001cf120.clear(); g_001cf148++; g_001cf144 = floorY;
}

// @0013dfd8
JFN(jfloatArray, nativeGuardPoints)(JNIEnv* e, jclass) {
    std::lock_guard<std::mutex> l(g_001cf090);
    jsize n = (jsize)g_001cf108.size() * 2;
    jfloatArray a = e->NewFloatArray(n);
    if (a && n) e->SetFloatArrayRegion(a, 0, n, &g_001cf108[0].x);
    return a;
}

// @0013e08c  out: 14 floats
JFN(void, nativeGuardState)(JNIEnv* e, jclass, jfloatArray out) {
    std::lock_guard<std::mutex> l(g_001cf090);
    const std::vector<Vec2>& p = g_001cf108; size_t n = p.size();
    if (g_001bbb90 != g_001cf148) {
        g_001bbb90 = g_001cf148;
        float best = 0;
        if (n > 2) {                                             // 23 x 23 test points over the bounds
            float x0 = 1e9f, x1 = -1e9f, z0 = 1e9f, z1 = -1e9f;
            for (Vec2 q : p) { x0 = fminf(x0, q.x); x1 = fmaxf(x1, q.x); z0 = fminf(z0, q.y); z1 = fmaxf(z1, q.y); }
            for (int i = 1; i < 24; i++) for (int j = 1; j < 24; j++) {
                float x = x0 + (x1 - x0) * i / 24.0f, z = z0 + (z1 - z0) * j / 24.0f; bool in = false;
                for (size_t k = 0, m = n - 1; k < n; m = k++)
                    if ((p[k].y > z) != (p[m].y > z) && x < p[k].x + (z - p[k].y) * (p[m].x - p[k].x) / (p[m].y - p[k].y)) in = !in;
                if (!in) continue;
                float d = 1e9f;
                for (size_t k = 0; k < n; k++) {
                    Vec2 a = p[k], b = p[k + 1 == n ? 0 : k + 1]; float ex = b.x - a.x, ez = b.y - a.y, l2 = ex*ex + ez*ez;
                    float t = l2 > 1e-9f ? clampf(((z - a.y) * ez + (x - a.x) * ex) / l2, 0.0f, 1.0f) : 0.0f;
                    d = fminf(d, hypotf(x - a.x - t * ex, z - a.y - t * ez));
                }
                best = fmaxf(best, d);
            }
            best *= 2;
        }
        float area = 0;
        for (size_t k = 0; k < n; k++) { Vec2 a = p[k], b = p[k + 1 == n ? 0 : k + 1]; area += a.x * b.y - b.x * a.y; }
        g_001cdfb8 = best; g_001cdfbc = fabsf(area * 0.5f); g_001cdfc0 = 0;
        for (size_t k = 0; k + 1 < g_001cf120.size(); k++)
            g_001cdfc0 += hypotf(g_001cf120[k].x - g_001cf120[k+1].x, g_001cf120[k].y - g_001cf120[k+1].y);
    }
    // cosine between the head's flat forward and the direction head -> main window target (g_001c0948 = panel 2 position)
    Vec3 to = g_001c0830[2].pos - g_001bbd50; to.y = 0;
    Vec3 fw = rotate(g_001bbd5c, {0, 0, -1}); fw.y = 0;
    float lt = length(to), lf = length(fw);
    if (lt > 1e-6f) to = to * (1 / lt);
    fw = lf > 1e-6f ? fw * (1 / lf) : Vec3{0, 0, 0};
    float s[14];
    s[0] = (float)g_001cf0b8;                         // mode
    s[1] = (float)n;                                  // number of points
    s[2] = g_001cdfb8;                                // diameter of the largest inner circle
    s[3] = g_001cdfbc;                                // area in square metres
    s[4] = g_001cf144;                                // floor height
    s[5] = (uint8_t)g_001cf178 ? 1.0f : 0.0f;         // the head is outside the boundary
    memcpy(&s[6], &g_001cf188, 8);                    // [6], [7]: the words at 001cf188 and 001cf18c
    s[8] = g_001cf17a ? 1.0f : 0.0f;                  // a line is being drawn
    s[9] = g_001cdfc0;                                // length of the path being drawn
    s[10] = g_001cf17c ? 1.0f : 0.0f;                 // the head pose is valid
    s[11] = g_001cf184;                               // smoothed strength of the wall, 0..1
    s[12] = dot(to, fw);                              // 1 = the player looks at the main window
    s[13] = g_001cf138 ? 1.0f : 0.0f;                 // boundary is closed
    if (out && e->GetArrayLength(out) >= 14) e->SetFloatArrayRegion(out, 0, 14, s);
}

// ---------------------------------------------------------------- still picture, mutex g_001cef58
// The Java side hands over a finished picture of the scene (used while the real view is slow or paused).
struct AroundLayer { AHardwareBuffer* buffer; float rect[4]; };      // 0x18
struct HeadPose { int64_t time; Quat rot; };                         // 0x18, filled in part 2 (the function that handles g_001cf030), at most 512
extern std::mutex g_001cef58;
extern bool  g_001cef80;  extern int g_001cef84;      // grid wanted; eye sample counter
extern float g_001cef88[22];  extern bool g_001cefe0; // eye poses and FOVs for Java; valid
extern std::vector<uint8_t> g_001cefe8;               // still picture, RGBA
extern int   g_001cf000, g_001cf004, g_001cf008;      // its width, height, state (0 = new)
extern std::vector<float> g_001cf010;                 // warp grid, 5 floats per point
extern int   g_001cf028, g_001cf02c;                  // grid columns, rows
extern bool  g_001cf030, g_001cf031, g_001cf038;      // new picture waiting; drop the old one; one is on screen
extern std::vector<AroundLayer> g_001ce930;
extern std::vector<uint8_t> g_001ce948;               // surround picture, RGBA
extern int   g_001ce960, g_001ce964;  extern bool g_001ce968;   // its size; new
extern Quat  g_001ce970;  extern bool g_001ce980;     // rotation for which the surround was made; given
extern std::vector<HeadPose> g_001cea08;  extern bool g_001cea20;   // recorded head poses; recording

// @0013e7bc
JFN(void, nativeStillGrid)(JNIEnv*, jclass, jboolean on) {
    std::lock_guard<std::mutex> l(g_001cef58); g_001cef80 = on; g_001cef84 = 0;
}
// @0013e7fc  returns the sample counter or -1
JFN(jint, nativeStillEyes)(JNIEnv* e, jclass, jfloatArray out) {
    std::lock_guard<std::mutex> l(g_001cef58);
    if (!g_001cefe0 || e->GetArrayLength(out) < 22) return -1;
    e->SetFloatArrayRegion(out, 0, 22, g_001cef88); return g_001cef84;
}
static void dropAround() {
    for (AroundLayer& a : g_001ce930) AHardwareBuffer_release(a.buffer);
    std::vector<AroundLayer>().swap(g_001ce930); std::vector<uint8_t>().swap(g_001ce948);
    g_001ce960 = g_001ce964 = 0; g_001ce968 = false;
}
// @0013e8b4  buffer null = end of the still picture
JFN(void, nativeStill)(JNIEnv* e, jclass, jobject buffer, jint w, jint h, jfloatArray grid, jint cols, jint rows) {
    std::lock_guard<std::mutex> l(g_001cef58);
    uint8_t* src = buffer ? (uint8_t*)e->GetDirectBufferAddress(buffer) : nullptr;
    if (!src) { g_001cf030 = false; g_001cf031 = true; dropAround(); return; }
    int64_t size = (int64_t)w * h * 4; int gn = cols * rows * 20;
    if (e->GetDirectBufferCapacity(buffer) < size || e->GetArrayLength(grid) < gn) return;
    if (g_001cf038) g_001cf031 = true;
    g_001cefe8.assign(src, src + size);
    g_001cf000 = w; g_001cf004 = h; g_001cf028 = cols; g_001cf02c = rows;
    g_001cf010.resize((size_t)cols * rows * 20);          // 20 floats per cell = 4 corners of 5 floats
    e->GetFloatArrayRegion(grid, 0, gn, g_001cf010.data());
    g_001cf008 = 0; g_001cf030 = true;
}
// @0013eb00
JFN(void, nativeAroundFrom)(JNIEnv* e, jclass, jfloatArray q) {
    std::lock_guard<std::mutex> l(g_001cef58);
    g_001ce970 = {0, 0, 0, 1};
    g_001ce980 = q && e->GetArrayLength(q) > 3;
    if (g_001ce980) e->GetFloatArrayRegion(q, 0, 4, &g_001ce970.x);
}
// @0013ebe4  surround picture plus hardware buffers, four floats each
JFN(void, nativeAround)(JNIEnv* e, jclass, jbyteArray rgba, jint w, jint h, jobjectArray buffers, jfloatArray rects) {
    std::lock_guard<std::mutex> l(g_001cef58);
    if (e->GetArrayLength(rgba) < w * h * 4) return;
    dropAround();
    g_001ce948.resize((size_t)w * h * 4);
    e->GetByteArrayRegion(rgba, 0, w * h * 4, (jbyte*)g_001ce948.data());
    g_001ce960 = w; g_001ce964 = h;
    int n = buffers ? e->GetArrayLength(buffers) : 0;
    for (int i = 0; i < n; i++) {
        jobject o = e->GetObjectArrayElement(buffers, i); if (!o) continue;
        AHardwareBuffer* hb = AHardwareBuffer_fromHardwareBuffer(e, o); e->DeleteLocalRef(o);
        if (!hb) continue;
        AroundLayer a; a.buffer = hb; e->GetFloatArrayRegion(rects, i * 4, 4, a.rect);
        AHardwareBuffer_acquire(hb); g_001ce930.push_back(a);
    }
    g_001ce968 = true;
}
// @0013f070  null stops the recording; else copies and clears the recorded poses, 5 doubles each
JFN(jint, nativeHeadPoses)(JNIEnv* e, jclass, jdoubleArray out) {
    std::lock_guard<std::mutex> l(g_001cef58);
    if (!out) { g_001cea20 = false; std::vector<HeadPose>().swap(g_001cea08); return 0; }
    g_001cea20 = true;
    int n = std::min((int)g_001cea08.size(), e->GetArrayLength(out) / 5);
    for (int i = 0; i < n; i++) {
        const HeadPose& p = g_001cea08[i]; double d[5] = {(double)p.time, p.rot.x, p.rot.y, p.rot.z, p.rot.w};
        e->SetDoubleArrayRegion(out, i * 5, 5, d);
    }
    g_001cea08.clear(); return n;
}

// ---------------------------------------------------------------- pictures and numbers for the scene
extern std::mutex g_001ce640; extern std::vector<int32_t> g_001ce558; extern bool g_001cdf00; extern int g_001cdfc4, g_001cdfc8;
// @0013f1fc  large picture of the store window (ARGB), uploaded by the frame code when g_001cdf00 is set
JFN(void, nativeSetStoreHero)(JNIEnv* e, jclass, jintArray px, jint w, jint h) {
    if (!px || w < 1 || h < 1 || e->GetArrayLength(px) < w * h) return;
    std::lock_guard<std::mutex> l(g_001ce640);
    g_001ce558.resize((size_t)w * h); e->GetIntArrayRegion(px, 0, w * h, g_001ce558.data());
    g_001cdf00 = true; g_001cdfc4 = w; g_001cdfc8 = h;
}
extern std::mutex g_001ced28; extern float g_001ced50[24];          // parameters of the "entity01" scene, see part 2
extern std::vector<uint32_t> g_001cee10; extern int g_001cee28, g_001cee2c, g_001cee30; extern bool g_001cee34;
// @0013f314
JFN(void, nativeSetFrameEnv)(JNIEnv* e, jclass, jfloatArray v) {
    if (!v || e->GetArrayLength(v) < 24) return;
    std::lock_guard<std::mutex> l(g_001ced28); e->GetFloatArrayRegion(v, 0, 24, g_001ced50);
}
// LEFT OUT: @0013f3b8 nativeSteamGrab([F)V and @0013f460 nativeSteamGrabEnd(I)[F, window moving of the SteamVR menu.

extern float g_001cdfcc;                              // dimming of the environment, 0 = none
// @0013f570
JFN(void, nativeSetDim)(JNIEnv*, jclass, jfloat v) { g_001cdfcc = v; }

extern std::mutex g_001ce7d8; extern int g_001ce800; extern float g_001ce804[6];     // room view of passthrough windows
// @0013f584
JFN(void, nativeSetRoomView)(JNIEnv* e, jclass, jfloatArray v) {
    if (!v || e->GetArrayLength(v) < 6) return;
    std::lock_guard<std::mutex> l(g_001ce7d8); e->GetFloatArrayRegion(v, 0, 6, g_001ce804); g_001ce800 = (g_001ce800 + 1) & 0xffff;
}
// @0013f634  sky picture: ARGB ints become RGBA bytes (red and blue change places)
JFN(void, nativeSetFrameSky)(JNIEnv* e, jclass, jintArray px, jint w, jint h) {
    if (!px || w < 1 || h < 1 || e->GetArrayLength(px) < w * h) return;
    std::vector<uint32_t> v((size_t)w * h); e->GetIntArrayRegion(px, 0, w * h, (jint*)v.data());
    for (uint32_t& c : v) c = (c & 0xff00ff00) | (c >> 16 & 0xff) | (c & 0xff) << 16;
    std::lock_guard<std::mutex> l(g_001ced28);
    g_001cee30 = 0; g_001cee34 = true; g_001cee10.swap(v); g_001cee28 = w; g_001cee2c = h;
}
