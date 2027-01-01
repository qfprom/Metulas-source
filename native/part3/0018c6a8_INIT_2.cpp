// _INIT_2: global initialiser of the library (static constructors of all globals).
// @0018c6a8, size 0xb0c bytes.
// The stores were taken from the machine code itself (every str/stp/strb/strh of the function was followed),
// so widths and values are exact. Only the order inside one object is lost; the order of the atexit calls is kept.
// Memory that this function does not touch keeps the value of the .data/.bss image.
// Names: g_XXXXXXXX = global at Ghidra address 0xXXXXXXXX.

#include <cstdint>
#include <cstring>

extern "C" int __cxa_atexit(void (*)(void*), void*, void*);

static inline void f32(uintptr_t a, float v)    { *reinterpret_cast<float*>(a) = v; }
static inline void i32(uintptr_t a, int32_t v)  { *reinterpret_cast<int32_t*>(a) = v; }
static inline void u8(uintptr_t a, uint8_t v)   { *reinterpret_cast<uint8_t*>(a) = v; }
static inline void ptr(uintptr_t a, uintptr_t v){ *reinterpret_cast<uintptr_t*>(a) = v; }
static inline void zero(uintptr_t a, size_t n)  { std::memset(reinterpret_cast<void*>(a), 0, n); }

// Panel (UI quad) layout. Eight entries, stride 0x80, base g_001c0830.
struct Panel {                 // offsets in hex
    uint32_t glTexture;        // 00 colour texture (0 until created)
    int32_t  widthPx;          // 04
    int32_t  heightPx;         // 08
    int32_t  mipLevels;        // 0c starts at 1 (glTexStorage2D level count in FUN_00147350)
    float    widthM;           // 10 metres, starts at 1.0
    float    heightM;          // 14 metres, starts at 1.0
    float    pos[3];           // 18 starts at (0, 1.5, -1.5)
    float    rot[4];           // 24 quaternion, starts at identity
    float    alpha;            // 34 visibility; > 0.5 means it takes input (FUN_00189f9c). Starts at 0
    float    scale;            // 38 starts at 1.0
    float    f3c;              // 3c starts at 1.5. UNSURE: in FUN_0016133c it is set to distance / scale
    float    usedWidthPx;      // 40 <= 0 means "use widthPx". Starts at -1
    float    usedHeightPx;     // 44 <= 0 means "use heightPx". Starts at -1
    float    f48, f4c;         // 48 start at 0
    float    pos2[3];          // 50 (0, 1.5, -1.5): second copy of the pose (written together with pos in FUN_0016133c)
    float    rot2[4];          // 5c starts at identity (bytes 68 = 1.0 is w)
    float    scale2;           // 6c starts at 1.0
    uint8_t  tail[16];         // 70 bytes 70..79 start at 0, 7a..7f are not written
};

extern void* PTR_FUN_001b71f8[];   // relocated pointer: destructor used for the two mutexes

void _INIT_2() {

    zero(0x001bc148, 0xc);
    zero(0x001bc158, 0x14);
    zero(0x001bc170, 0x64);
    zero(0x001bc1d8, 0x4209);
    zero(0x001c03e8, 0x8);
    zero(0x001c03f8, 0x13);
    u8(0x001c040a, 1);   // canUploadAstc/compressed textures allowed (see FUN_00187284: 0 means a 1x1 grey stand-in)
    zero(0x001c040c, 0x1d);
    i32(0x001c040c, 4096);
    zero(0x001c042c, 0x5);
    zero(0x001c0438, 0x1d);
    zero(0x001c0458, 0x24);
    i32(0x001c0474, -1);
    i32(0x001c0478, -1);
    zero(0x001c0480, 0x11);
    zero(0x001c0498, 0x8);
    zero(0x001c04b0, 0x35);
    ptr(0x001c04c8, 0x001c04d0);   // std::map/std::set header: begin pointer = &g_001c04d0 (empty tree)
    zero(0x001c04f8, 0x35);
    ptr(0x001c0510, 0x001c0518);   // std::map/std::set header: begin pointer = &g_001c0518 (empty tree)
    zero(0x001c0618, 0x12);
    zero(0x001c0664, 0x41);
    zero(0x001c06a8, 0x1c);
    f32(0x001c06c0, 1.0f);   // end of controller state left (base g_001c0610, 0xb8 bytes): aim quaternion w
    zero(0x001c06d0, 0x12);
    zero(0x001c071c, 0x41);
    zero(0x001c0760, 0x1c);
    f32(0x001c0778, 1.0f);   // end of controller state right (base g_001c06c8): aim quaternion w
    zero(0x001c0780, 0x4);
    i32(0x001c0780, 1);
    zero(0x001c0788, 0x11);
    zero(0x001c07a0, 0x4c);
    i32(0x001c07e8, -1);
    zero(0x001c07f0, 0x40);
    f32(0x001c0824, 90.0f);

    // --- eight panels, g_001c0830 + k * 0x80 (all eight get the same values; checked store by store) ---
    for (int k = 0; k < 8; ++k) {
        const uintptr_t p = 0x001c0830 + k * 0x80;
        zero(p, 0x7a);   // the last 6 bytes of each entry are not written
        i32(p + 0x0c, 1);
        f32(p + 0x10, 1.0f);
        f32(p + 0x14, 1.0f);
        f32(p + 0x1c, 1.5f);
        f32(p + 0x20, -1.5f);
        f32(p + 0x30, 1.0f);
        f32(p + 0x38, 1.0f);
        f32(p + 0x3c, 1.5f);
        f32(p + 0x40, -1.0f);
        f32(p + 0x44, -1.0f);
        f32(p + 0x54, 1.5f);
        f32(p + 0x58, -1.5f);
        f32(p + 0x68, 1.0f);
        f32(p + 0x6c, 1.0f);
    }

    zero(0x001c0c30, 0x3);
    zero(0x001c0c34, 0x18);
    f32(0x001c0c3c, 1.0f);
    i32(0x001c0c48, -1);
    zero(0x001c0c50, 0xe4);
    zero(0x001c0d38, 0x21);
    u8(0x001c0d58, 1);   // byte: 1 = running on OpenXR, 0 = phone / VR box renderer (main loop picks FUN_0014a984 or FUN_00156c3c)
    zero(0x001c0d5c, 0xa);
    i32(0x001c0d5c, 1920);   // int 1920: phone surface width
    i32(0x001c0d60, 1080);   // int 1080: phone surface height
    u8(0x001c0d65, 1);
    zero(0x001c0d68, 0x2a);
    f32(0x001c0d68, 63.0f);   // VR box eye distance in mm (nativeSetVrBoxIpd limits it to 52..76)
    f32(0x001c0d6c, 0.16f);
    f32(0x001c0d70, 0.04f);
    f32(0x001c0d74, 1.0f);
    f32(0x001c0d7c, 0.5f);
    f32(0x001c0d80, 0.82f);   // VR box optics value (nativeSetVrBoxOptics limits it to 0.58..1.08)
    u8(0x001c0d86, 1);
    f32(0x001c0d88, 1.0f);
    u8(0x001c0d90, 1);
    u8(0x001c0d91, 1);
    zero(0x001c0d94, 0x11);
    i32(0x001c0d94, 1);   // display rotation (nativeSetDisplayRotation)
    zero(0x001c0da8, 0x11);
    f32(0x001c0db4, 1.0f);
    zero(0x001c0dc0, 0x3a);
    u8(0x001c0df9, 1);
    zero(0x001c0dfc, 0x10e);
    f32(0x001c0e04, 0.42f);
    u8(0x001c0f09, 1);
    zero(0x001c0f0c, 0x117);
    f32(0x001c0f14, 0.42f);
    u8(0x001c1022, 1);
    zero(0x001c1024, 0x23);
    zero(0x001c1048, 0x1c);
    f32(0x001c104c, 0.5f);
    f32(0x001c1050, 0.5f);
    zero(0x001c1068, 0xc);
    zero(0x001c1078, 0x19);
    i32(0x001c1080, -1);
    zero(0x001c1094, 0x28);
    zero(0x001c10c0, 0x1);
    zero(0x001c10c4, 0x4);
    zero(0x001c1108, 0xc);
    f32(0x001c1108, 1.0f);   // vec2 (1,1)
    f32(0x001c110c, 1.0f);
    zero(0x001c30f8, 0x18);
    zero(0x001c4358, 0x5c);
    f32(0x001c435c, -1.0f);
    f32(0x001c436c, -1.0f);
    f32(0x001c4378, 1.0f);
    f32(0x001c4384, -1.0f);
    f32(0x001c43b0, 1.0f);
    zero(0x001c43b8, 0x18);
    zero(0x001c5618, 0x5c);
    f32(0x001c561c, -1.0f);
    f32(0x001c562c, -1.0f);
    f32(0x001c5638, 1.0f);
    f32(0x001c5644, -1.0f);
    f32(0x001c5670, 1.0f);
    zero(0x001ce0b4, 0x4);
    f32(0x001ce0b4, 0.390625f);   // half angle of a curved panel in radians = 0.5 / g_001bbba0 (1.28) = 0.390625
    zero(0x001ce540, 0x30);
    zero(0x001ce668, 0xf0);
    zero(0x001ce8a4, 0x4);
    zero(0x001ce930, 0x39);
    zero(0x001ce970, 0x11);
    f32(0x001ce97c, 1.0f);
    zero(0x001ce988, 0x39);
    zero(0x001ce9c8, 0x25);
    i32(0x001ce9e8, -1);
    zero(0x001ce9f0, 0x14);
    f32(0x001cea00, 1.0f);
    zero(0x001cea08, 0x19);
    zero(0x001cea28, 0x4c);
    i32(0x001cea28, -1);   // MetaAvatar g_001cea28: loaded avatar index = -1
    zero(0x001cea78, 0x7d);
    zero(0x001ceaf8, 0x4);
    zero(0x001ceb00, 0x28);
    f32(0x001ceb04, 2.0f);   // MetaAvatar +0xdc: high word of double nextBlinkTime = 2.0
    f32(0x001ceb08, 0.62f);   // MetaAvatar +0xe0: skin base luminance
    f32(0x001ceb0c, 0.26f);   // MetaAvatar +0xe4: hair base luminance
    f32(0x001ceb10, 0.42f);   // MetaAvatar +0xe8: outfit base luminance
    zero(0x001ced28, 0xb9);
    zero(0x001cede8, 0x4d);
    f32(0x001cedf8, 1.0f);
    f32(0x001cee0c, 1.0f);
    zero(0x001cef58, 0x29);
    zero(0x001cef84, 0x5d);
    zero(0x001cefe8, 0x24);
    zero(0x001cf010, 0x22);
    zero(0x001cf034, 0x3d);
    i32(0x001cf058, -1);
    i32(0x001cf05c, -1);
    i32(0x001cf060, -1);
    i32(0x001cf064, -1);
    zero(0x001cf074, 0x11);
    f32(0x001cf080, 1.0f);
    zero(0x001cf088, 0x4);
    zero(0x001cf090, 0xed);
    f32(0x001cf0c0, 0.2f);
    f32(0x001cf0c4, 0.022f);
    f32(0x001cf0c8, 0.16f);
    f32(0x001cf0cc, 2.4f);
    f32(0x001cf0d0, 1.0f);
    f32(0x001cf0d8, 0.11f);   // boundary colours: vec4[3], first (0.11,0.45,1.0,0.05) blue
    f32(0x001cf0dc, 0.45f);
    f32(0x001cf0e0, 1.0f);
    f32(0x001cf0e4, 0.05f);
    f32(0x001cf0e8, 0.93f);   // second (0.93,0.98,0.93,0.07) white-green
    f32(0x001cf0ec, 0.98f);
    f32(0x001cf0f0, 0.93f);
    f32(0x001cf0f4, 0.07f);
    f32(0x001cf0f8, 0.9f);   // third (0.90,0.41,0.16,1.0) orange
    f32(0x001cf0fc, 0.41f);
    f32(0x001cf100, 0.16f);
    f32(0x001cf104, 1.0f);
    i32(0x001cf148, 1);
    zero(0x001cf180, 0x24);
    f32(0x001cf188, 9.0f);
    f32(0x001cf18c, 9.0f);
    f32(0x001cf190, 9.0f);
    f32(0x001cf194, 9.0f);
    f32(0x001cf198, 9.0f);
    zero(0x001cf1c8, 0x3);
    zero(0x001cf1cc, 0x34);
    zero(0x001cf380, 0x185);
    f32(0x001cf500, 100.0f);   // environment mesh g_001cf380: +0x180 float
    zero(0x001cf508, 0x185);
    f32(0x001cf688, 100.0f);   // prop mesh g_001cf508: +0x180 float

    // g_001ce0b4 above is computed at run time here: 0.5f / g_001bbba0, with g_001bbba0 = 1.28f from .data.

    __cxa_atexit((void(*)(void*))0x00137760, (void*)0x001bc010, (void*)0x001b3fc0);   // @0018cc5c application globals block
    __cxa_atexit((void(*)(void*))0x001377e0, (void*)0x001bbe78, (void*)0x001b3fc0);   // @0018cca4 mutex used by nativeSteamGrab / nativeSteamGrabEnd
    __cxa_atexit((void(*)(void*))*(void**)PTR_FUN_001b71f8, (void*)0x001ce618, (void*)0x001b3fc0);   // @0018cccc std::mutex (destructor through the pointer PTR_FUN_001b71f8)
    __cxa_atexit((void(*)(void*))0x001377e4, (void*)0x001ce540, (void*)0x001b3fc0);   // @0018ccec vector
    __cxa_atexit((void(*)(void*))0x0013cdcc, (void*)0x001cf380, (void*)0x001b3fc0);   // @0018cd4c environment mesh
    __cxa_atexit((void(*)(void*))0x0013cdcc, (void*)0x001cf508, (void*)0x001b3fc0);   // @0018cdc8 prop mesh
    __cxa_atexit((void(*)(void*))*(void**)PTR_FUN_001b71f8, (void*)0x001ce640, (void*)0x001b3fc0);   // @0018cdd8 std::mutex (same destructor)
    __cxa_atexit((void(*)(void*))0x0013d07c, (void*)0x001ce558, (void*)0x001b3fc0);   // @0018cdf8 store hero vector (FUN_0013f1fc = nativeSetStoreHero appends)
    __cxa_atexit((void(*)(void*))0x0013d094, (void*)0x001ce668, (void*)0x001b3fc0);   // @0018ce1c mesh buffers
    __cxa_atexit((void(*)(void*))0x0013d094, (void*)0x001ce690, (void*)0x001b3fc0);   // @0018ce3c mesh buffers
    __cxa_atexit((void(*)(void*))0x0013d094, (void*)0x001ce6b8, (void*)0x001b3fc0);   // @0018ce58 mesh buffers
    __cxa_atexit((void(*)(void*))0x0013d094, (void*)0x001ce6e0, (void*)0x001b3fc0);   // @0018ce78 mesh buffers
    __cxa_atexit((void(*)(void*))0x0013d094, (void*)0x001ce708, (void*)0x001b3fc0);   // @0018ce94 mesh buffers
    __cxa_atexit((void(*)(void*))0x0013d094, (void*)0x001ce730, (void*)0x001b3fc0);   // @0018ceb4 mesh buffers
    __cxa_atexit((void(*)(void*))0x0013d0ac, (void*)0x001cea28, (void*)0x001b3fc0);   // @0018cf98 MetaAvatar
    __cxa_atexit((void(*)(void*))0x0013d120, (void*)0x001ce7d8, (void*)0x001b3fc0);   // @0018cfac room light / dim state with a mutex at +0
    __cxa_atexit((void(*)(void*))0x0013d124, (void*)0x001ced28, (void*)0x001b3fc0);   // @0018d008 sky state with a mutex at +0
    __cxa_atexit((void(*)(void*))0x0013d158, (void*)0x001cf090, (void*)0x001b3fc0);   // @0018d0a4 boundary (guardian) state with a mutex at +0
    __cxa_atexit((void(*)(void*))0x0013e708, (void*)0x001cef58, (void*)0x001b3fc0);   // @0018d120 still-picture capture state with a mutex
    __cxa_atexit((void(*)(void*))0x0013e748, (void*)0x001ce930, (void*)0x001b3fc0);   // @0018d1b0 camera / AHardwareBuffer state
}
