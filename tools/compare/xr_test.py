"""Compares a build of libmetulas_xr.so with the original: same random game, same fake phone, every result and call compared.
python -I xr_test.py <original.so> <build.so> [first seed] [count]"""
import random, struct, sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).parent))
from emu import *

P = struct.pack
VK_NEW = "vkCreateAndroidSurfaceKHR vkCreateBuffer vkCreateCommandPool vkCreateDescriptorPool vkCreateDescriptorSetLayout vkCreateFence vkCreateFramebuffer " \
         "vkCreateImage vkCreateImageView vkCreatePipelineLayout vkCreateRenderPass vkCreateSampler vkCreateSemaphore vkCreateShaderModule vkCreateSwapchainKHR " \
         "vkAllocateMemory".split()
PROFILES = ["/interaction_profiles/oculus/touch_controller", "/interaction_profiles/khr/simple_controller", "/interaction_profiles/valve/index_controller",
            "/interaction_profiles/facebook/touch_controller_pro", "/interaction_profiles/htc/vive_controller", "/wrong"]
INPUTS = "input/x/click input/y/click input/a/click input/b/click input/menu/click input/system/click input/select/click input/trigger/value input/trigger/touch input/trigger " \
         "input/squeeze/value input/squeeze input/squeeze/force input/thumbstick input/thumbstick/x input/thumbstick/y input/thumbstick/click input/thumbstick/touch input/thumbrest/touch " \
         "input/grip/pose input/aim/pose input/palm_ext/pose output/haptic input/x/touch input/a/touch input/trackpad input/trackpad/click".split()
NAMES = None


class Game(Emu):
    COUNT = {n: (4, 0) for n in "eglMakeCurrent eglDestroySurface eglDestroyContext glBindTexture glTexStorage2D glActiveTexture glBindSampler glUseProgram glBindFramebuffer glEnable glBlendFunc glDrawArrays glTexParameteri glDeleteTextures glClear eglSwapInterval glBindVertexArray glViewport glSamplerParameteri glUniformBlockBinding glBindBufferBase".split()}
    COUNT.update(glTexStorage3D=(6, 0), glClearColor=(0, 4), ANativeWindow_setBuffersGeometry=(4, 0), glDrawArrays=(3, 0), glTexParameteri=(3, 0), glSamplerParameteri=(3, 0), glBindTexture=(2, 0), glBindSampler=(2, 0),
                 glBindFramebuffer=(2, 0), glBlendFunc=(2, 0), glUseProgram=(1, 0), glActiveTexture=(1, 0), glEnable=(1, 0), glClear=(1, 0), glDeleteTextures=(1, 0), glBindVertexArray=(1, 0), glTexStorage2D=(5, 0),
                 vkDestroyImage=(2, 0), vkFreeMemory=(2, 0), vkDestroyImageView=(2, 0), vkBindImageMemory=(4, 0), eglSwapInterval=(2, 0), eglDestroySurface=(2, 0), eglDestroyContext=(2, 0), glUniformBlockBinding=(3, 0),
                 glBindBufferBase=(3, 0), ASensorEventQueue_setEventRate=(1, 0))

    def __init__(self, path, seed):
        super().__init__(path); self.fake = random.Random(seed * 7 + 1); self.events = 0; self.arrays = {}
        o = self.over
        for n in VK_NEW: o[n] = lambda a, f, n=n: self.make(n, a)
        for n in "glGenTextures glGenBuffers glGenSamplers glGenVertexArrays".split(): o[n] = lambda a, f, n=n: [self.w32(a[1] + 4 * i, self.handle(n) & 0xFFFF) for i in range(a[0] & 0xFFFF)] and None
        for n in "eglCreateContext eglCreatePbufferSurface eglCreateWindowSurface glCreateProgram glCreateShader glFenceSync".split(): o[n] = lambda a, f, n=n: self.handle(n) & 0xFFFFFFFF
        o["eglGetCurrentDisplay"] = o["eglGetCurrentContext"] = o["eglGetCurrentSurface"] = lambda a, f: 0x1111
        for n in "eglMakeCurrent eglSwapBuffers eglDestroySurface eglSwapInterval eglDestroyContext".split(): o[n] = lambda a, f: 1
        o["eglGetError"] = lambda a, f: 0x3000
        o["eglQuerySurface"] = lambda a, f: self.w32(a[3], {0x3057: 1600, 0x3056: 720}.get(a[2] & 0xFFFF, 3)) or 1
        o["eglGetConfigAttrib"] = lambda a, f: self.w32(a[3], a[2] & 15) or 1
        o["eglChooseConfig"] = lambda a, f: (self.w64(a[2], 0x2222) if a[2] else None, self.w32(a[4], 1)) and 1
        o["glGetShaderiv"] = o["glGetProgramiv"] = lambda a, f: self.w32(a[2], 1)
        o["glGetString"] = lambda a, f: self.text("GL_EXT_texture_sRGB_decode GL_OVR_multiview OpenGL ES 3.2")
        o["glShaderSource"] = lambda a, f: self.log.append(("shader", [self.cstr(self.r64(a[2] + 8 * i)) for i in range(a[1] & 255)]))
        o["glBufferData"] = lambda a, f: self.log.append(("data", a[1], self.r(a[2], a[1]) if a[2] else None))
        o["glGetError"] = lambda a, f: 0
        o["ANativeWindow_fromSurface"] = lambda a, f: 0x3333 if a[1] else 0
        o["ANativeWindow_getWidth"] = lambda a, f: 1600
        o["ANativeWindow_getHeight"] = lambda a, f: 720
        o["ALooper_prepare"] = o["ASensorManager_getInstanceForPackage"] = o["ASensorManager_createEventQueue"] = lambda a, f: 0x4444
        o["ASensorManager_getDefaultSensor"] = lambda a, f: self.log.append(("sensor", a[1] & 0xFF)) or 0x5500 + (a[1] & 0xFF)
        o["ASensor_getMinDelay"] = lambda a, f: 2000
        o["ALooper_pollOnce"] = self.poll; o["ASensorEventQueue_getEvents"] = self.sensor
        o["vkGetBufferMemoryRequirements"] = o["vkGetImageMemoryRequirements"] = lambda a, f: self.w(a[2], P("<QQII", 65536, 256, 7, 0))
        o["vkGetPhysicalDeviceMemoryProperties"] = lambda a, f: self.w(a[1], P("<I", 3) + b"".join(P("<II", x, 0) for x in (1, 7, 15)) + bytes(520 - 28))
        o["vkGetDeviceQueue"] = lambda a, f: self.w64(a[3], 0x6666)
        o["vkAllocateCommandBuffers"] = lambda a, f: [self.w64(a[2] + 8 * i, self.handle("cmd")) for i in range(self.r32(a[1] + 28))] and 0
        o["vkCmdPipelineBarrier"] = lambda a, f: self.log.append(("barrier", a[1] & 0xFFFFFFFF, a[2] & 0xFFFFFFFF))

    def make(self, n, a):
        if n == "vkCreateImage": self.log.append((n, self.r(a[1] + 16, 52 - 16 + 16)))
        if n == "vkCreateImageView": self.log.append((n, self.r(a[1] + 16, 64)))
        if n == "vkAllocateMemory": self.log.append((n, self.r(a[1] + 16, 12)))
        self.w64(a[3], self.handle(n)); return 0
    def poll(self, a, f):
        self.events += 1
        if self.events > 40: self.u.emu_stop()
        return 1
    def sensor(self, a, f):
        if self.events & 1 or not self.fake.random() < .8: self.events += 0
        if getattr(self, "given", 0) >= self.events: return 0
        self.given = self.events; q = [self.fake.gauss(0, 1) for _ in range(4)]; n = sum(x * x for x in q) ** .5
        if self.fake.random() < .7 and self.events > 1: q = [x + y * .05 for x, y in zip(self.q, q)]; n = sum(x * x for x in q) ** .5
        self.q = q = [x / n for x in q]; self.clock += 9 * 10**6
        self.w(a[1], P("<iiiiq", 104, 1, self.fake.choice((15, 11)), 0, self.clock) + P("<5f", *q, 0) + bytes(104 - 44)); return 1


def play(path, seed):
    r = random.Random(seed); e = Game(path, seed); log = e.log; fl = lambda a=-1, b=1: f32(r.uniform(a, b))
    def x(name, *args, out=(), floats=()):
        res = e.call(name, *args, floats=floats); log.append((name, res, tuple(out and [e.r(a, n) for a, n in out]))); return res
    def buf(n): return e.alloc(n, bytes(n))
    def quat():
        q = [r.gauss(0, 1) for _ in range(4)]; n = sum(v * v for v in q) ** .5; return P("<4f", *[v / n for v in q])
    pose = lambda: r.choice((P("<7f", 0, 0, 0, 1, 0, 0, 0), quat() + P("<3f", fl(), fl(), fl())))
    small, big = buf(64), buf(8192)
    def ver(): return r.choice((1 << 48, 1 << 48 | 34, 1 << 48 | 1 << 32 | 59, 1 << 48 | 1 << 32, 1 << 48 | 1 << 32 | 41))
    for n in ("xrEnumerateInstanceExtensionProperties",):
        x(n, 0, 0, small, 0, out=[(small, 4)]); k = e.r32(small); x(n, 0, r.choice((k, k, 5)), small, big := buf(k * 152), out=[(small, 4), (big, k * 152)])
    for v in [0, -1, -2, -51, 5, 9999] + [r.randrange(-200, 10) for _ in range(6)] + [-1000000000 - r.randrange(200000) for _ in range(3)]:
        b = buf(64); x("xrResultToString", 1, v, b, out=[(b, 64)])
    for v in [0, 1, 58, 1000000000] + [r.randrange(0, 110) for _ in range(5)] + [1000000000 + 1000 * r.randrange(400) + r.randrange(10) for _ in range(20)]:
        b = buf(64); x("xrStructureTypeToString", 1, v, b, out=[(b, 64)])
    # instance
    exts = r.sample(["XR_KHR_opengl_es_enable", "XR_KHR_vulkan_enable", "XR_KHR_vulkan_enable2", "XR_KHR_android_create_instance", "XR_KHR_loader_init", "XR_EXT_local_floor",
                     "XR_FB_display_refresh_rate", "XR_FB_color_space", "XR_KHR_composition_layer_depth", "XR_FB_swapchain_update_state"], r.randrange(1, 8)) + (["XR_EXT_wrong"] if r.random() < .1 else [])
    names = e.alloc(8 * len(exts), b"".join(P("<Q", e.text(n)) for n in exts)); act = e.name("activity", "the activity")
    andr = e.alloc(32, P("<IIQQQ", 1000008000, 0, 0, e.vm, act)); loader = e.alloc(32, P("<IIQQQ", 1000089000, 0, 0, e.vm, act))
    if r.random() < .5: x("xrInitializeLoaderKHR", loader)
    version = ver()
    info = e.alloc(400, P("<IIQQ", 3, 0, andr if r.random() < .9 else 0, 0) + b"Test game".ljust(128, b"\0") + P("<I", 1) + b"Unity".ljust(128, b"\0") + P("<I", 2) + P("<QIIQIIQ", version, 0, 0, 0, len(exts), 0, names))
    inst = buf(8)
    if x("xrCreateInstance", info, inst) != 0: return e
    for n in NAMES:                                                             # which functions are offered
        p = buf(8); res = e.call("xrGetInstanceProcAddr", e.r64(inst), e.text(n), p); v = e.r64(p); log.append((n, res, e.by_addr.get(v, "own" if v else None)))
    def proc(n): p = buf(8); e.call("xrGetInstanceProcAddr", e.r64(inst), e.text(n), p); return e.r64(p)
    N = lambda n, *a, floats=(): log.append((n, e.call(e.natives[n], e.env, 1, *a, floats=floats) if n in ("nMenu", "nHit") else e.call(e.natives[n], e.env, 1, *a, floats=floats) and 0))
    if not e.natives: return e
    N("nScreen", *r.choice(((1600, 720), (720, 1600), (2400, 1080))), r.randrange(4), floats=(r.choice((60.0, 90.0, 120.0, 20.0, 200.0)),))
    lens = e.handle("array"); e.arrays[lens] = [fl(55, 72), fl(0, .3), fl(0, .1), fl(.8, 1.2), fl(-.1, .1), fl(.3, .9), fl(.5, 1.2)]
    N("nMode", r.randrange(2), r.randrange(2), lens)
    N("nSurface", 0x999)
    sysinfo = e.alloc(24, P("<IIQII", 4, 0, 0, r.choice((1, 1, 1, 2)), 0)); x("xrGetSystem", 1, sysinfo, small, out=[(small, 8)])
    b = buf(304 + 32); hand = e.alloc(24, P("<IIQI", 1000051001, 0, 0, 7)); e.w(b, P("<IIQ", 5, 0, hand)); x("xrGetSystemProperties", 1, 1, b, out=[(b, 8), (b + 16, 288), (hand, 24)])
    for cap in (0, 2): b = buf(2 * 40); e.w(b, P("<IIQ", 41, 0, 0)); x("xrEnumerateViewConfigurationViews", 1, 1, r.choice((2, 2, 1)), cap, small, b, out=[(small, 4), (b, 80)])
    for n in ("xrEnumerateViewConfigurations",): x(n, 1, 1, 4, small, b := buf(64), out=[(small, 4), (b, 64)])
    x("xrEnumerateEnvironmentBlendModes", 1, 1, 2, 4, small, b := buf(64), out=[(small, 4), (b, 64)])
    x("xrGetInstanceProperties", 1, b := buf(160), out=[(b, 160)])
    # paths and actions
    paths = {}
    def path(s):
        p = buf(8); res = x("xrStringToPath", 1, e.text(s), p, out=[(p, 8)])
        if res == 0:
            paths[s] = e.r64(p); x("xrPathToString", 1, paths[s], r.choice((256, 256, 0, 3)), small, b := buf(256), out=[(small, 4), (b, 256)])
        return e.r64(p)
    left, right = path("/user/hand/left"), path("/user/hand/right"); path("no slash"); head = path("/user/head")
    sets, actions = [], []
    for s in range(r.randrange(1, 3)):
        h = buf(8); ci = e.alloc(216, P("<IIQ", 28, 0, 0) + b"set%d".ljust(64, b"\0") % s + b"Set".ljust(128, b"\0") + P("<I", r.randrange(3))); x("xrCreateActionSet", 1, ci, h); sets.append(e.r64(h))
        for k in range(r.randrange(2, 7)):
            sub = r.choice(([], [left], [right], [left, right], [left, right])); t = r.choice((1, 2, 3, 4, 4, 4, 100))
            arr = e.alloc(16, b"".join(P("<Q", v) for v in sub).ljust(16, b"\0")); h = buf(8)
            ci = e.alloc(232, P("<IIQ", 29, 0, 0) + (b"act%d_%d" % (s, k)).ljust(64, b"\0") + P("<II", t, len(sub)) + P("<Q", arr) + b"Act".ljust(128, b"\0")); res = x("xrCreateAction", sets[-1], ci, h)
            if res == 0: actions.append((e.r64(h), t, sub))
    for prof in r.sample(PROFILES, r.randrange(1, 4)):
        rows = []
        for a, t, sub in actions:
            for _ in range(r.randrange(1, 4)):
                good = {4: [i for i in INPUTS if "pose" in i], 100: ["output/haptic"]}.get(t, [i for i in INPUTS if "pose" not in i and "haptic" not in i])
                rows.append(P("<QQ", a, path(r.choice(("/user/hand/left/", "/user/hand/right/")) + r.choice(good if r.random() < .9 else INPUTS))))
        arr = e.alloc(16 * len(rows) + 1, b"".join(rows)); s = e.alloc(40, P("<IIQQIIQ", 51, 0, 0, path(prof), len(rows), 0, arr)); x("xrSuggestInteractionProfileBindings", 1, s)
    # session
    vulkan = r.random() < .4; h = buf(8)
    if vulkan: g = e.alloc(48, P("<IIQQQQII", 1000025000, 0, 0, 0x101, 0x102, 0x103, 0, 0)); proc("xrGetVulkanGraphicsRequirementsKHR")
    else: g = e.alloc(40, P("<IIQQQQ", 1000024001, 0, 0, 0x1111, 0x2222, 0x1111))
    ci = e.alloc(32, P("<IIQQQ", 8, 0, g if r.random() < .95 else 0, 0, 1))
    if x("xrCreateSession", 1, ci, h) != 0: return e
    ses = e.r64(h); x("xrCreateSession", 1, ci, h)
    def poll():
        for _ in range(6):
            b = buf(4016); res = x("xrPollEvent", 1, b)
            if res: break
            t = e.r32(b); log.append((t, e.r(b + 24, 24) if t == 18 else e.r(b + 32 if t == 40 else b + 24, 16)))
    poll(); arr = e.alloc(16, P("<QQ", sets[0], sets[-1])); ai = e.alloc(32, P("<IIQIIQ", 60, 0, 0, len(sets), 0, arr)); x("xrAttachSessionActionSets", ses, ai)
    bi = e.alloc(24, P("<IIQI", 10, 0, 0, 2)); x("xrBeginSession", ses, bi); poll()
    for cap in (0, 9, 1): x("xrEnumerateReferenceSpaces", ses, cap, small, b := buf(64), out=[(small, 4), (b, 64)])
    for cap in (0, 32): x("xrEnumerateSwapchainFormats", ses, cap, small, b := buf(256), out=[(small, 4), (b, 256)])
    spaces = []
    for t in (1, 2, 3, r.choice((1000426000, 1, 99))):
        h = buf(8); s = e.alloc(56, P("<IIQII", 37, 0, 0, t, 0)[:20] + pose() + bytes(8))
        if x("xrCreateReferenceSpace", ses, s, h) == 0: spaces.append(e.r64(h))
        x("xrGetReferenceSpaceBoundsRect", ses, t, b := buf(8), out=[(b, 8)])
    for a, t, sub in actions:
        h = buf(8); s = e.alloc(64, P("<IIQQQ", 38, 0, 0, a, r.choice(sub + [0])) + pose())
        if x("xrCreateActionSpace", ses, s, h) == 0: spaces.append(e.r64(h))
    chains = []
    for _ in range(r.randrange(1, 4)):
        fmts = (43, 37, 97, 126, 999) if vulkan else (0x8C43, 0x8058, 0x881A, 0x81A6, 0x88F0, 0x999)
        h = buf(8); c = e.alloc(64, P("<IIQQQqIIIIII", 9, 0, 0, r.choice((0, 2)), 0x21, r.choice(fmts), 1, r.choice((64, 1440)), r.choice((64, 1584)), 1, r.choice((1, 2)), r.choice((1, 1, 3))))
        if x("xrCreateSwapchain", ses, c, h) == 0:
            chains.append(e.r64(h)); x("xrEnumerateSwapchainImages", chains[-1], 0, small, 0, out=[(small, 4)]); k = e.r32(small)
            x("xrEnumerateSwapchainImages", chains[-1], k, small, b := buf(24 * k), out=[(b, 24 * k)])
    if e.threads and r.random() < .6:
        f, a = e.threads[0]; e.call(f, a, sp=STACK + 0x300000); e.events = -10**6; log.append("sensor end")
        if r.random() < .5: N("nRecenter")
    # frames
    for frame in range(r.randrange(3, 7)):
        for _ in range(r.randrange(0, 7)):
            k = r.randrange(11)
            if k == 0: N("nLook", floats=(fl(-2, 2), fl()))
            elif k == 1: N("nStick", r.randrange(2), floats=(fl(-1.3, 1.3), fl()))
            elif k == 2: N("nAnalog", r.randrange(2), floats=(fl(-.2, 1.2), fl(0, 1)))
            elif k in (3, 4): N("nButtons", r.randrange(128))
            elif k == 5: N("nPoint", r.randrange(2), floats=(fl(), fl()))
            elif k == 6: N("nReach", r.randrange(2), floats=(fl(), fl(), fl(), fl(-2, 2), fl()))
            elif k == 7: N("nRecenter")
            elif k == 8: N("nPad", r.randrange(2))
            elif k == 9: N("nHit", floats=(fl(), fl()))
            else: N("nScreen", 1600, 720, r.randrange(4), floats=(60.0,))
        if r.random() < .15: N("nPause", r.randrange(2)); poll()
        if r.random() < .3: N("nMenu", r.randrange(2))
        act_set = e.alloc(32, b"".join(P("<QQ", s, r.choice((0, 0, left))) for s in sets)); s = e.alloc(32, P("<IIQIIQ", 61, 0, 0, len(sets), 0, act_set)); x("xrSyncActions", ses, s)
        for a, t, sub in actions:
            gi = e.alloc(32, P("<IIQQQ", 58, 0, 0, a, r.choice(sub + [0, head]))); b = buf(64)
            e.w(b, P("<IIQ", 23, 0, 0))
            n = {1: "Boolean", 2: "Float", 3: "Vector2f", 4: "Pose"}.get(t if r.random() < .9 else r.randrange(1, 5))
            if n: x("xrGetActionState" + n, ses, gi, b, out=[(b, 64)])
            else:
                v = e.alloc(40, P("<IIQqff", 1000, 0, 0, r.choice((-1, 10**8)), fl(0, 300), fl(0, 1))); x("xrApplyHapticFeedback", ses, gi, v); x("xrStopHapticFeedback", ses, gi)
            bi2 = e.alloc(24, P("<IIQQ", 62, 0, 0, a)); x("xrEnumerateBoundSourcesForAction", ses, bi2, r.choice((0, 8, 1)), small, b := buf(64), out=[(small, 4), (b, 64)])
            for q in range(min(e.r32(small), 2)):
                if e.r64(b + 8 * q):
                    li = e.alloc(32, P("<IIQQQ", 63, 0, 0, e.r64(b + 8 * q), r.randrange(1, 8))); x("xrGetInputSourceLocalizedName", ses, li, r.choice((0, 200)), small + 8, c := buf(200), out=[(small + 8, 4), (c, 200)])
        for hnd in (left, right, head): b = buf(24); x("xrGetCurrentInteractionProfile", ses, hnd, b, out=[(b + 16, 8)])
        fs = buf(40); res = x("xrWaitFrame", ses, 0, fs, out=[(fs + 16, 20)]); t = e.r64(fs + 16)
        x("xrBeginFrame", ses, 0)
        for s in spaces:
            base = r.choice(spaces); vel = e.alloc(48, P("<IIQ", 43, 0, 0) + bytes(32)); b = buf(56); e.w(b, P("<IIQ", 42, 0, r.choice((0, vel)))); x("xrLocateSpace", s, base, t + r.choice((0, 10**7, 10**8)), b, out=[(b + 16, 40), (vel + 16, 32)])
        li = e.alloc(40, P("<IIQIIQQ", 6, 0, 0, r.choice((2, 2, 2, 1)), 0, t, r.choice(spaces)))
        vs, v = buf(24), buf(128); e.w(vs, P("<IIQ", 11, 0, 0)); x("xrLocateViews", ses, li, vs, r.choice((2, 2, 1, 0)), small, v, out=[(vs + 16, 8), (small, 4), (v + 16, 44), (v + 80, 44)])
        for c in chains:
            if x("xrAcquireSwapchainImage", c, 0, small, out=[(small, 4)]) == 0 and r.random() < .95: x("xrWaitSwapchainImage", c, 0); x("xrReleaseSwapchainImage", c, 0)
        if not vulkan and chains:
            view = lambda c: P("<IIQ", 48, 0, 0) + pose() + P("<4f", -.8, .8, .8, -.8) + b"\0\0\0\0" + P("<QiiiiI", c, 0, 0, 64, 64, 0) + b"\0\0\0\0"
            va = e.alloc(192, (view(chains[0]) + view(chains[-1])).ljust(192, b"\0")); lay = e.alloc(48, P("<IIQQQIIQ", 35, 0, 0, r.choice((0, 1, 3)), spaces[0], 2, 0, va))
            la = e.alloc(8, P("<Q", lay)); fe = e.alloc(40, P("<IIQQIIQ", 12, 0, 0, t, 1, r.choice((0, 1, 1)), la)); x("xrEndFrame", ses, fe)
        elif not vulkan: fe = e.alloc(40, P("<IIQQIIQ", 12, 0, 0, t, 1, 0, 0)); x("xrEndFrame", ses, fe)
        poll()
    for n, mk in (("xrGetDisplayRefreshRateFB", 0), ("xrEnumerateDisplayRefreshRatesFB", 0), ("xrEnumerateColorSpacesFB", 0)):
        p = proc(n)
        if p:
            b = buf(64); res = e.call(p, ses, *((b,) if "Get" in n else (8, small, b))); log.append((n, res, e.r(b, 64)))
    for s in r.sample(spaces, 2): x("xrDestroySpace", s)
    for c in chains: x("xrDestroySwapchain", c)
    if r.random() < .7: x("xrRequestExitSession", ses); poll(); x("xrEndSession", ses); poll()
    x("xrDestroySession", ses); x("xrDestroyInstance", e.r64(inst)); return e


def names(path):
    import re
    return sorted(set(m.decode() for m in re.findall(rb"(?<=\0)xr[A-Z][A-Za-z0-9]+(?=\0)", open(path, "rb").read())) | {"xrNope", "xrCreateHandTrackerEXT"})


if __name__ == "__main__":
    a, b = sys.argv[1:3]; first, count = int(sys.argv[3]) if len(sys.argv) > 3 else 0, int(sys.argv[4]) if len(sys.argv) > 4 else 20
    NAMES = names(a); bad = events = 0; seen = {}
    for seed in range(first, first + count):
        out = []
        for p in (a, b):
            try: out.append(play(p, seed).log)
            except Exception as x: out.append([("STOP", str(x))]); import traceback; tb = traceback.extract_tb(x.__traceback__); out[-1].append([t.lineno for t in tb][:3])
        events += len(out[0])
        for l in out[0]:
            if l and isinstance(l[0], str) and l[0].startswith("xr") and len(l) > 1: seen.setdefault(l[0], set()).add(l[1])
        if out[0] != out[1]:
            bad += 1; i = next((i for i, (p, q) in enumerate(zip(*out)) if p != q), min(map(len, out)))
            if bad < 4: print("seed", seed, "event", i, "of", *map(len, out)); [print("  ", *o[max(0, i - 2):i + 2], sep="\n   ") for o in out]
        elif out[0][0][0] == "STOP": bad += 1; print("seed", seed, "both stop:", out[0])
    print(f"{count} games, {events} events, {bad} different"); print({k: sorted(v) for k, v in seen.items() if k in Path(a).read_bytes().decode("latin1")} if "-v" in sys.argv else "")
