"""Compares a build of libmetulas_menu.so with the original: same random game, same fake headset runtime and same fake home app.
Every call to the runtime, GLES, Vulkan, Java and the home app is compared, then all global variables.
python -I menu_test.py <original.so> <build.so> [first seed] [count] [-v] [-c coverage.txt]
Set PYTHONHASHSEED=0 so that every run plays the same games."""
import math, random, struct, sys, zlib
from pathlib import Path
sys.path.insert(0, str(Path(__file__).parent))
from emu import *

P, U = struct.pack, struct.unpack
ANS = 0x5A3F91C7B2E48D19
EXT = ["XR_KHR_composition_layer_cylinder", "XR_KHR_composition_layer_color_scale_bias", "XR_EXT_hand_tracking", "XR_FB_hand_tracking_mesh", "XR_FB_display_refresh_rate",
       "XR_EXT_performance_settings", "XR_FB_passthrough", "XR_KHR_android_surface_swapchain", "XR_FB_composition_layer_settings", "XR_KHR_opengl_es_enable", "XR_KHR_vulkan_enable"]
VK_NEW = {n: 3 for n in "vkCreateBuffer vkCreateCommandPool vkCreateDescriptorPool vkCreateDescriptorSetLayout vkCreateFence vkCreateFramebuffer vkCreateImage vkCreateImageView "
          "vkCreatePipelineLayout vkCreateRenderPass vkCreateSampler vkCreateShaderModule vkAllocateMemory".split()}
GL = dict(glActiveTexture=1, glAttachShader=2, glBindBuffer=2, glBindFramebuffer=2, glBindRenderbuffer=2, glBindSampler=2, glBindTexture=2, glBindVertexArray=1, glBlendFunc=2, glClear=1,
          glColorMask=4, glCompileShader=1, glCullFace=1, glDeleteShader=1, glDepthFunc=1, glDepthMask=1, glDisable=1, glDrawArrays=3, glDrawElements=4, glEnable=1, glEnableVertexAttribArray=1,
          glFramebufferRenderbuffer=4, glFramebufferTexture2D=5, glLinkProgram=1, glPixelStorei=2, glRenderbufferStorage=4, glSamplerParameteri=3, glTexParameteri=3, glUniform1i=2,
          glUnmapBuffer=1, glUseProgram=1, glVertexAttribPointer=6, glViewport=4, glGenBuffers=1, glGenTextures=1, glGenFramebuffers=1, glGenRenderbuffers=1, glGenSamplers=1, glGenVertexArrays=1)
RT = dict(xrInitializeLoaderKHR=0, xrCreateSession=1, xrDestroySession=1, xrDestroyInstance=1, xrDestroySwapchain=1, xrDestroySpace=1, xrReleaseSwapchainImage=1, xrWaitSwapchainImage=1, xrEndSession=1,
          xrRequestExitSession=1, xrDestroyAction=1, xrDestroyActionSet=1, xrBeginFrame=1, xrPollEvent=1, xrGetSystem=1, xrPassthroughStartFB=1, xrPassthroughPauseFB=1, xrPassthroughLayerPauseFB=1,
          xrPassthroughLayerResumeFB=1, xrDestroyPassthroughFB=1, xrDestroyPassthroughLayerFB=1, xrPerfSettingsSetPerformanceLevelEXT=3, xrStopHapticFeedback=1)


class Wait(Exception): pass


class Thread:
    def __init__(self, e, f, arg, n): self.state, self.f, self.arg, self.n, self.done = None, f, arg, n, False


class Game(Emu):
    HEAP_SIZE = 0x2C000000
    seen = None
    COUNT = {**{k: (v, 0) for k, v in GL.items()}, **{"rt:" + k: (v, 0) for k, v in RT.items()}, "glUniform1f": (1, 1), "glUniform2f": (1, 2), "glUniform3f": (1, 3), "glUniform4f": (1, 4),
             "glClearColor": (0, 4), "rt:xrRequestDisplayRefreshRateFB": (1, 1), "eglMakeCurrent": (4, 0), "shutdown": (2, 0), "close": (1, 0), "socket": (3, 0), "setpriority": (3, 0),
             "vkBindBufferMemory": (4, 0), "vkBindImageMemory": (4, 0), "vkCmdBindPipeline": (3, 0), "vkCmdDraw": (5, 0), "vkEndCommandBuffer": (1, 0), "vkBeginCommandBuffer": (1, 0),
             "vkResetCommandBuffer": (2, 0), "vkDestroyImageView": (2, 0), "vkDestroyFramebuffer": (2, 0), "vkDestroyPipeline": (2, 0), "vkDestroyImage": (2, 0), "vkFreeMemory": (2, 0),
             "vkDestroyRenderPass": (2, 0), "vkDestroyPipelineLayout": (2, 0), "vkDestroyDescriptorPool": (2, 0), "vkDestroyDescriptorSetLayout": (2, 0), "vkDestroySampler": (2, 0),
             "vkDestroyShaderModule": (2, 0), "vkResetDescriptorPool": (3, 0), "vkDeviceWaitIdle": (1, 0), "vkResetFences": (2, 0), "vkWaitForFences": (2, 0), "vkQueueSubmit": (2, 0)}

    def __init__(self, path, seed):
        super().__init__(path); self.seed = seed; self.inbox = b""; self.coros = []; self.current = None; self.waiting = False; self.paths = {}; self.chains = {}; self.now = 10**9; self.nonce = None
        self.pbo = 0; self.queue = []; self.frame = 0; self.reset = False; self.sent = b""; self.menu_link = False; self.yaw = random.Random(seed).uniform(-3, 3); self.fails = 0
        self.broken = set(); self.exit = False; self.mesh_ok = True; self.steady = 1; self.mapped = {}; self.exts = EXT; self.head = (0.0, 1.6, 0.0)
        o = self.over
        for n, k in VK_NEW.items(): o[n] = lambda a, f, n=n: self.vk_make(n, a)
        for n in "glGenTextures glGenBuffers glGenSamplers glGenVertexArrays glGenFramebuffers glGenRenderbuffers".split():
            o[n] = lambda a, f, n=n: [self.w32(a[1] + 4 * i, self.handle(n) & 0xFFFF) for i in range(a[0] & 0xFFFF)] and None
        for n in "glCreateProgram glCreateShader".split(): o[n] = lambda a, f, n=n: self.handle(n) & 0xFFFF
        for n in "eglCreateContext eglCreatePbufferSurface".split(): o[n] = lambda a, f, n=n: self.handle(n)
        o["eglGetCurrentDisplay"] = o["eglGetDisplay"] = lambda a, f: 0x1111
        o["eglGetCurrentContext"] = lambda a, f: 0x1112 if self.gles else 0
        o["eglGetCurrentSurface"] = lambda a, f: 0x1113 + (a[0] & 1) if self.gles else 0
        o["eglMakeCurrent"] = o["eglInitialize"] = lambda a, f: 1
        o["eglChooseConfig"] = lambda a, f: (self.w64(a[2], 0x2222) if a[2] else None, self.w32(a[4], 1)) and 1
        o["glGetShaderiv"] = lambda a, f: self.w32(a[2], 1)
        o["glIsEnabled"] = lambda a, f: (a[0] >> 1 ^ seed) & 1
        o["dlopen"] = lambda a, f: self.log.append(("dlopen", self.cstr(a[0]))) or (0 if "dlopen" in self.broken else 0x7777)
        o["dlerror"] = lambda a, f: self.text("no such file")
        o["dladdr"] = lambda a, f: self.w(a[1], P("<QQQQ", self.lib_name, LIB, 0, 0)) or 1
        o["vkGetDeviceProcAddr"] = o["vkGetInstanceProcAddr"] = lambda a, f: self.stub(self.cstr(a[1]))
        o["vkGetBufferMemoryRequirements"] = o["vkGetImageMemoryRequirements"] = lambda a, f: self.w(a[2], P("<QQII", 65536, 256, 7, 0))
        o["vkGetPhysicalDeviceMemoryProperties"] = lambda a, f: self.w(a[1], P("<I", 3) + b"".join(P("<II", x, 0) for x in (1, 7, 15)) + bytes(520 - 28))
        o["vkGetDeviceQueue"] = lambda a, f: self.w64(a[3], 0x6666)
        o["pthread_detach"] = o["usleep_"] = lambda a, f: 0
        self.lib_name = self.text("/data/app/game/lib/arm64/libmetulas_menu.so")
        self.table = None; self.gles = True; self.log.clear()
        if self.seen is not None: self.u.hook_add(UC_HOOK_BLOCK, lambda u, at, n, x: self.seen.add(at), begin=LIB, end=LIB + 0x80000)

    # threads: each runs until it has to wait, and goes on between two calls of the game
    def f_pthread_create(self, a, f):
        self.w64(a[0], 5); self.coros.append(Thread(self, a[2], a[3], len(self.coros))); self.log.append(("thread", a[3] if a[3] < 1 << 20 else "P")); return 0
    def hook(self, u, a, size, x):
        self.stop = False; super().hook(u, a, size, x)
        if self.error and "Wait" in self.error: self.error = None; self.stop = True
    def step(self):
        for t in [t for t in self.coros if not t.done]:
            self.current = t; u = self.u; self.stop = False; self.error = None; self.wake = True
            for _ in range(200):
                if t.state is None:
                    u.reg_write(UC_ARM64_REG_SP, STACK + 0x50000 * (t.n % 20 + 1)); u.reg_write(X[30], END); u.reg_write(X[0], t.arg); pc = t.f
                else: u.context_restore(t.state); pc = u.reg_read(UC_ARM64_REG_PC)
                try: u.emu_start(pc, END)
                except UcError as e: self.error = self.error or str(e)
                if self.exit: return
                if self.error: raise RuntimeError(f"thread {t.n}: {self.error} at {u.reg_read(UC_ARM64_REG_PC) - LIB:x} lr {u.reg_read(X[30]) - LIB:x}")
                if self.stop: t.state = u.context_save(); break
                t.done = True; break
            self.current = None
    def sleeper(self, kind):  # waits once, then goes on with the next step
        if self.current is None: return False
        if self.wake: self.wake = False; return False
        raise Wait(kind)
    def f_usleep(self, a, f):
        if self.current is None: self.clock += a[0] * 1000
        self.sleeper("sleep"); self.log.append(("usleep", a[0])); return 0
    def f_pthread_cond_wait(self, a, f): self.sleeper("cond"); return 0
    def f_clock_gettime(self, a, f): self.w(a[1], P("<qq", *divmod(self.clock, 10**9))); return 0

    # connection with the home app
    def f_socket(self, a, f): return 9
    def f_connect(self, a, f): self.log.append(("connect", self.r(a[1], a[2] & 255))); return -1 & 0xFFFFFFFF if "connect" in self.broken else 0
    def f_setsockopt(self, a, f): self.log.append(("setsockopt", a[1], a[2], self.r32(a[3]))); return 0
    def f_poll(self, a, f):
        if not self.inbox and not self.reset: raise Wait("poll")
        return 1
    def f_recv(self, a, f):
        if not self.inbox:
            if self.reset: self.reset = False; return 0
            raise Wait("recv")
        b, self.inbox = self.inbox[:a[2]], self.inbox[a[2]:]; self.w(a[1], b); return len(b)
    def f_send(self, a, f):
        b = self.r(a[1], a[2]); self.log.append(("send", b)); self.sent += b
        while len(self.sent) >= 5 and len(self.sent) >= 5 + U("<I", self.sent[1:5])[0]:
            n = U("<I", self.sent[1:5])[0]
            if self.sent[0] in (1, 0x14) and n < 300: self.nonce = U("<Q", self.sent[5:13])[0]
            self.sent = self.sent[5 + n:]
        return a[2]
    def f__exit(self, a, f): self.log.append(("_exit", a[0] & 255)); self.exit = True; self.u.emu_stop(); return None
    def f_fopen(self, a, f):
        n = self.cstr(a[0]); self.log.append(("fopen", n)); return 0x8888 if n in self.files else 0
    def f_fread(self, a, f): b = next(iter(self.files.values()))[:a[1] * a[2]]; self.w(a[0], b); return len(b)
    def f_open(self, a, f): return 0xFFFFFFFF
    def f___system_property_get(self, a, f): v = self.props.get(self.cstr(a[0]), ""); self.w(a[1], v.encode() + b"\0"); return len(v)
    props = {}

    # Java
    def f_jni_GetStringUTFChars(self, a, f): return self.text(self.env_vars.get("METULAS_GAME_PKG", "com.java.game"))
    def f_jni_NewLocalRef(self, a, f): return a[1]
    def f_jni_GetObjectRefType(self, a, f): return 1
    def f_vm_GetEnv(self, a, f):
        if "attach" in self.broken: return 0xFFFFFFFE
        self.w64(a[1], self.env); return 0
    def f_vm_Detach(self, a, f): self.log.append(("detach",)); return 0

    # graphics
    def f_glGetString(self, a, f): return self.text("GL_EXT_texture_sRGB_decode OpenGL ES 3.2" if self.seed & 2 else "OpenGL ES 3.2")
    def f_glGetIntegerv(self, a, f):
        k = a[0] & 0xFFFF; self.w(a[1], P("<4i", 0, 0, 1440, 1584)) if k == 0xBA2 else self.w32(a[1], 0x84C1 if k == 0x84E0 else 4 if k in (0xCF5, 0xD05) else k & 7)
    def f_glGetUniformLocation(self, a, f): n = self.cstr(a[1]); self.log.append(("uniform", a[0] & 0xFFFF, n)); return zlib.crc32(n.encode()) & 0xFF
    def f_glShaderSource(self, a, f): self.log.append(("shader", a[0] & 0xFFFF, [self.cstr(self.r64(a[2] + 8 * i)) for i in range(a[1] & 255)]))
    def f_glBindBuffer(self, a, f):
        if a[0] & 0xFFFF == 0x88EB: self.pbo = a[1]
    def f_glBufferData(self, a, f): self.log.append(("bufferdata", a[0] & 0xFFFF, a[1], self.r(a[2], a[1]) if a[2] else None, a[3] & 0xFFFF))
    def f_glBufferSubData(self, a, f): self.log.append(("buffersub", a[0] & 0xFFFF, a[1], a[2], self.r(a[3], a[2])))
    def pixels(self, n, salt): return random.Random(salt).randbytes(4096) * (n // 4096) + random.Random(salt).randbytes(n % 4096)
    def stack(self, i): return self.r64(self.u.reg_read(UC_ARM64_REG_SP) + 8 * i)
    def f_glTexImage2D(self, a, f): p = self.stack(0); n = (a[3] & 0xFFFF) * (a[4] & 0xFFFF) * 4; self.log.append(("teximage", *[x & 0xFFFFFFFF for x in a[:8]], self.r(p, n) if p else None))
    def f_glTexSubImage2D(self, a, f): p = self.stack(0); n = (a[4] & 0xFFFF) * (a[5] & 0xFFFF) * 4; self.log.append(("texsub", *[x & 0xFFFFFFFF for x in a[:8]], self.r(p, n)))
    def f_glReadPixels(self, a, f):
        n = (a[2] & 0xFFFF) * (a[3] & 0xFFFF) * 4; self.log.append(("readpixels", *[x & 0xFFFFFFFF for x in a[:6]], self.pbo))
        if not self.pbo: self.w(a[6], self.pixels(n, self.frame))
    def f_glMapBufferRange(self, a, f):
        self.log.append(("map", a[1], a[2], a[3] & 255, self.pbo)); b = self.mapped.get(a[2]) or self.mapped.setdefault(a[2], self.alloc(a[2])); self.w(b, self.pixels(a[2], self.frame + 7)); return b
    def f_glUniformMatrix4fv(self, a, f): self.log.append(("matrix", a[0] & 0xFFFF, a[1] & 255, a[2] & 1, self.r(a[3], 64 * (a[1] & 255))))
    def f_glUniform4fv(self, a, f): self.log.append(("vec4", a[0] & 0xFFFF, a[1] & 255, self.r(a[2], 16 * (a[1] & 255))))

    SIZES = dict(vkCreateBuffer=(16, 32), vkCreateCommandPool=(16, 8), vkCreateFence=(16, 4), vkCreateImage=(16, 52), vkCreateSampler=(16, 64), vkAllocateMemory=(16, 12), vkCreateFramebuffer=(16, 12))
    def vk_make(self, n, a):
        x = self.r(a[1] + self.SIZES[n][0], self.SIZES[n][1]) if n in self.SIZES else b""
        if n == "vkCreateImageView": x = self.fmt_at(a[1] + 16, "<IxxxxQII4I5I")
        if n == "vkCreateShaderModule": x = self.r(self.r64(a[1] + 32), self.r64(a[1] + 24))
        if n == "vkCreateFramebuffer": x = self.fmt_at(a[1] + 16, "<IxxxxQIxxxxQIII")[:3] + self.fmt_at(a[1] + 48, "<III") + self.fmt_at(self.r64(a[1] + 40), "<Q")
        if n == "vkCreateRenderPass": c = self.raw(a[1] + 20, "<IQIxxxxQIxxxxQ"); x = self.r(c[1], 36 * c[0]), self.fmt_at(c[3], "<IIIxxxxQI"), self.r(c[5], 28 * c[4])
        if n == "vkCreateDescriptorSetLayout": c = self.raw(a[1] + 20, "<IQ"); x = [self.fmt_at(c[1] + 24 * i, "<IIIIQ") for i in range(c[0])]
        if n == "vkCreateDescriptorPool": c = self.raw(a[1] + 16, "<IIIxxxxQ"); x = c[:3], self.r(c[3], 8 * c[2])
        if n == "vkCreatePipelineLayout": c = self.raw(a[1] + 20, "<IQIxxxxQ"); x = c[0], c[2], self.r(c[3], 12 * c[2])
        self.log.append((n, x)); self.w64(a[3], self.handle(n)); return 0
    def raw(self, a, f): return U(f, self.r(a, struct.calcsize(f)))
    def fmt_at(self, a, f): return tuple(self.norm(v) if isinstance(v, int) and c_is_q(f, i) else v for i, v in enumerate(U(f, self.r(a, struct.calcsize(f)))))
    def f_vkCreateGraphicsPipelines(self, a, f):
        for k in range(a[2] & 255):
            i = a[3] + 144 * k; q = lambda o: self.r64(i + o); att = self.r64(q(88) + 32)
            self.log.append(("pipeline", self.r32(i + 20), [(self.r32(q(24) + 48 * s + 20), self.r64(q(24) + 48 * s + 24), self.cstr(self.r64(q(24) + 48 * s + 32))) for s in range(self.r32(i + 20))],
                             self.fmt_at(q(40) + 20, "<II"), self.fmt_at(q(56) + 20, "<I4xQIxxxxQ"[:5] + "QI")[:1], self.fmt_at(q(64) + 20, "<IIIIII f".replace(" ", "")), self.r32(q(72) + 20), self.r(att, 32), self.fmt_at(i + 104, "<QQI")))
            self.w64(a[5] + 8 * k, self.handle("pipeline"))
        return 0
    def f_vkAllocateCommandBuffers(self, a, f): [self.w64(a[2] + 8 * i, self.handle("cmd")) for i in range(self.r32(a[1] + 28))]; return 0
    def f_vkAllocateDescriptorSets(self, a, f): self.log.append(("sets", self.r64(a[1] + 16))); [self.w64(a[2] + 8 * i, self.handle("set")) for i in range(self.r32(a[1] + 24))]; return 0
    def f_vkMapMemory(self, a, f):
        self.log.append(("vkmap", a[1], a[2], self.norm(a[3]))); b = self.alloc(0x1000000 if a[3] > 1 << 40 else a[3], self.pixels(0x1000000 if a[3] > 1 << 40 else a[3], 5)); self.staging = b; self.w64(a[5], b); return 0
    def f_vkCmdPipelineBarrier(self, a, f): n, p = self.stack(0) & 255, self.stack(1); self.log.append(("barrier", a[1] & 0xFFFFFFFF, a[2] & 0xFFFFFFFF, [(self.fmt_at(p + 72 * i + 16, "<IIIIIIQ5I")) for i in range(n)]))
    def f_vkCmdCopyBufferToImage(self, a, f):
        r = self.fmt_at(a[5], "<QII4I3i3I"); self.log.append(("toimage", a[1], a[2], a[3] & 0xFFFF, r, self.r(self.staging, r[10] * r[11] * 4)))
    def f_vkCmdCopyImageToBuffer(self, a, f): self.log.append(("frombuffer", a[1], a[2] & 0xFFFF, a[3], self.fmt_at(a[5], "<QII4I3i3I")))
    def f_vkCmdBlitImage(self, a, f): self.log.append(("blit", a[1], a[2] & 0xFFFF, a[3], a[4] & 0xFFFF, self.fmt_at(a[6], "<4I6i4I6i"), a[7] & 7))
    def f_vkCmdPushConstants(self, a, f): self.log.append(("push", a[2] & 0xFFFF, a[3] & 0xFFFF, self.r(a[5], a[4] & 0xFFFF)))
    def f_vkCmdSetViewport(self, a, f): self.log.append(("viewport", self.r(a[3], 24)))
    def f_vkCmdSetScissor(self, a, f): self.log.append(("scissor", self.r(a[3], 16)))
    def f_vkCmdBeginRenderPass(self, a, f): self.log.append(("pass", self.fmt_at(a[1] + 16, "<QQ4i")))
    def f_vkCmdBindDescriptorSets(self, a, f): self.log.append(("bindset", a[2], self.r64(a[5])))
    def f_vkUpdateDescriptorSets(self, a, f): self.log.append(("update", self.fmt_at(a[2] + 16, "<QIIII"), self.fmt_at(self.r64(a[2] + 40), "<QQI")))

    # the headset's runtime
    def f_dlsym(self, a, f):
        n = self.cstr(a[1]); self.log.append(("dlsym", n))
        if n.startswith("vk"): return self.stub(n)
        if n == "metulasMenuLink" and not self.menu_link or n == "JNI_OnLoad" or n in self.broken: return 0
        return self.stub("rt:" + n)
    def rt(self, *x): self.log.append(("rt",) + x)
    def rng(self, *k): return random.Random(hash((self.seed,) + tuple(int(v) & M for v in k)))
    def f_rt_metulasMenuLink(self, a, f): self.table = a[0]; self.w64(a[0] + 16, self.stub("link:open")); self.w64(a[0] + 24, self.stub("link:state")); return 0
    def f_link_open(self, a, f): self.rt("menu open", a[0] & 1)
    def f_link_state(self, a, f): return self.rng(1, self.frame // 4).choice((0, 1, 2, 2, 2))
    def f_rt_xrGetInstanceProcAddr(self, a, f):
        n = self.cstr(a[1]); self.rt("proc", n, a[0])
        if n in self.broken: self.w64(a[2], 0); return -7
        self.w64(a[2], self.stub("rt:" + n)); return 0
    def f_rt_xrNegotiateLoaderRuntimeInterface(self, a, f): self.w64(a[1] + 32, self.stub("rt:xrGetInstanceProcAddr")); return 0
    def f_rt_xrEnumerateInstanceExtensionProperties(self, a, f):
        self.w32(a[2], len(self.exts))
        if a[1] & 0xFFFF:
            for i, n in enumerate(self.exts): self.w(a[3] + 152 * i + 16, n.encode().ljust(128, b"\0") + P("<I", 1))
        return 0
    def f_rt_xrCreateInstance(self, a, f):
        i = a[0]; self.rt("instance", i and (self.cstr(i + 24), [self.cstr(self.r64(self.r64(i + 320) + 8 * k)) for k in range(self.r32(i + 312))], self.r32(i + 296)))
        self.fails -= 1
        if self.fails >= 0: return -9
        self.w64(a[1], self.handle("instance")); return 0
    def new(self, kind, out): h = self.handle(kind); self.w64(out, h); return 0
    def f_rt_xrCreateSession(self, a, f): return self.new("session", a[2])
    def f_rt_xrStringToPath(self, a, f): s = self.cstr(a[1]); self.w64(a[2], self.paths.setdefault(s, len(self.paths) + 100)); self.rt("path", s); return 0
    def f_rt_xrPathToString(self, a, f):
        s = next((k for k, v in self.paths.items() if v == a[1]), None)
        if s is None: return -19
        self.w32(a[3], len(s) + 1); a[2] & 0xFFFF and self.w(a[4], s.encode() + b"\0"); return 0
    def f_rt_xrCreateActionSet(self, a, f): self.rt("set", self.cstr(a[1] + 16), self.cstr(a[1] + 80), self.r32(a[1] + 208)); return self.new("set", a[2])
    def f_rt_xrCreateAction(self, a, f):
        t, n, p = self.fmt_at(a[1] + 80, "<IIQ"); self.rt("action", a[0], self.cstr(a[1] + 16), t, [self.r64(self.r64(a[1] + 88) + 8 * i) for i in range(n)], self.cstr(a[1] + 96)); return self.new("action", a[2])
    def f_rt_xrSuggestInteractionProfileBindings(self, a, f):
        pr, n, p = self.fmt_at(a[1] + 16, "<QIxxxxQ"); p = self.r64(a[1] + 32); self.rt("suggest", pr, [self.fmt_at(p + 16 * i, "<QQ") for i in range(n)]); return 0 if self.rng(2, n).random() < .9 else -51
    def f_rt_xrAttachSessionActionSets(self, a, f): n = self.r32(a[1] + 16); self.rt("attach", [self.r64(self.r64(a[1] + 24) + 8 * i) for i in range(n)]); return 0
    def f_rt_xrSyncActions(self, a, f): n = self.r32(a[1] + 16); self.rt("sync", [self.fmt_at(self.r64(a[1] + 24) + 16 * i, "<QQ") for i in range(n)]); return self.rng(3, self.frame).choice((0, 0, 0, 0, 8))
    def f_rt_xrCreateReferenceSpace(self, a, f): self.rt("refspace", self.r32(a[1] + 16), self.r(a[1] + 20, 28)); return self.new("space", a[2])
    def f_rt_xrCreateActionSpace(self, a, f): self.rt("actspace", self.r64(a[1] + 16), self.r64(a[1] + 24), self.r(a[1] + 32, 28)); return self.new("space", a[2])
    def f_rt_xrEnumerateSwapchainFormats(self, a, f):
        v = [0x8C43, 0x8058, 43, 37][(0 if self.gles else 2) + (self.seed >> 2 & 1):][:2]; self.w32(a[2], len(v)); a[1] & 0xFF and self.w(a[3], P("<2q", *(v + v)[:2])[:8 * len(v)]); return 0
    def f_rt_xrCreateSwapchain(self, a, f):
        self.rt("swapchain", self.fmt_at(a[1] + 16, "<QQq6I"))
        if self.rng(4, *self.fmt_at(a[1] + 16, "<QQ")).random() < .1: return -8
        self.new("swapchain", a[2]); self.chains[self.r64(a[2])] = 0; return 0
    def f_rt_xrCreateSwapchainAndroidSurfaceKHR(self, a, f): self.rt("surface chain", self.fmt_at(a[1] + 16, "<QQq6I")); self.w64(a[3], self.name("object", "surface")); return self.new("swapchain", a[2])
    def f_rt_xrEnumerateSwapchainImages(self, a, f):
        self.w32(a[2], 3)
        if a[1] & 0xFF:
            for i in range(3):
                v = (a[0] & 0xFFF) * 16 + i + 1
                self.w32(a[3] + 24 * i + 16, v) if self.gles else self.w64(a[3] + 24 * i + 16, v + 0x1000000)
        return 0
    def f_rt_xrAcquireSwapchainImage(self, a, f): self.chains[a[0]] = i = (self.chains.get(a[0], 0) + 1) % 3; self.w32(a[2], i); self.rt("acquire", a[0]); return 0 if self.rng(5, a[0], self.frame).random() < .97 else -1
    def quat(self, r, spread, yaw=0.0):
        y, p, o = yaw + r.gauss(0, spread), r.gauss(0, spread), r.gauss(0, spread * .3); a, b = (0, math.sin(y / 2), 0, math.cos(y / 2)), (math.sin(p / 2), 0, 0, math.cos(p / 2))
        q = (a[3] * b[0], a[1] * b[3], -a[1] * b[0], a[3] * b[3]); z = (0, 0, math.sin(o / 2), math.cos(o / 2))
        return (q[0] * z[3] + q[1] * z[2], q[1] * z[3] - q[0] * z[2], q[2] * z[3] + q[3] * z[2], q[3] * z[3] - q[2] * z[2])
    def pose(self, *k):
        r = self.rng(9, self.frame // self.steady, *k); return P("<7f", *self.quat(r, .18, self.yaw), *[c + r.gauss(0, .12) for c in self.head])
    def f_rt_xrLocateSpace(self, a, f):
        r = self.rng(6, self.frame // self.steady, a[0], a[1]); self.rt("locate", a[0], a[1], a[2]); self.w(a[3] + 16, P("<Q", r.choice((15,) * 9 + (3, 0))) + self.pose(a[0], a[1]))
        n = self.r64(a[3] + 8)
        if n and self.r32(n) == 43: self.w(n + 16, P("<Q6f", 3, *[r.gauss(0, 1) for _ in range(6)]))
        return 0 if r.random() < .97 else -1
    def f_rt_xrLocateSpaces(self, a, f):
        n, p = self.r32(a[2] + 16), self.r64(a[2] + 24); s = self.r64(a[1] + 40); self.rt("locates", n)
        for i in range(n): self.w(p + 40 * i, P("<Q", 15) + self.pose(self.r64(s + 8 * i), 1))
        return 0
    def f_rt_xrLocateViews(self, a, f):
        self.rt("views", self.fmt_at(a[1] + 16, "<IxxxxqQ")); self.w64(a[2] + 16, 15); self.w32(a[4], 2)
        r = self.rng(7)
        for i in range(min(a[3] & 255, 2)): self.w(a[5] + 64 * i + 16, self.pose(7) + P("<4f", -.9 + i * .1, .8 + i * .1, .8 + r.random() * .1, -.95))
        return 0
    def f_rt_xrEnumerateViewConfigurationViews(self, a, f):
        self.w32(a[4], 2)
        for i in range(min(a[3] & 255, 2)): self.w(a[5] + 40 * i + 16, P("<6I", 1440, 4128, 1584, 4096 if self.seed & 1 else 0, 1, 4))
        return 0
    def act(self, kind, a): return self.rng(8, kind, self.r64(a[1] + 16), self.r64(a[1] + 24), self.frame // self.steady)
    def f_rt_xrGetActionStateBoolean(self, a, f): r = self.act(1, a); self.rt("bool", *self.fmt_at(a[1] + 16, "<QQ")); self.w(a[2] + 16, P("<IIqI", r.random() < .3, r.random() < .3, 5, r.random() < .95)); return 0
    def f_rt_xrGetActionStateFloat(self, a, f): r = self.act(2, a); self.rt("float", *self.fmt_at(a[1] + 16, "<QQ")); self.w(a[2] + 16, P("<fIqI", r.choice((0, 0, 1, r.random())), r.random() < .3, 5, r.random() < .95)); return 0
    def f_rt_xrGetActionStateVector2f(self, a, f): r = self.act(3, a); self.rt("vec2", *self.fmt_at(a[1] + 16, "<QQ")); self.w(a[2] + 16, P("<ffIxxxxqI", *(r.choice((0, 0, r.uniform(-1, 1))) for _ in "ab"), r.random() < .3, 5, 1)); return 0
    def f_rt_xrGetActionStatePose(self, a, f): self.w32(a[2] + 16, self.act(4, a).random() < .8); return 0
    def f_rt_xrApplyHapticFeedback(self, a, f): self.rt("haptic", self.fmt_at(a[1] + 16, "<QQ"), self.r(a[2] + 16, 8), self.r(a[2] + 24, 8)); return 0
    def f_rt_xrGetCurrentInteractionProfile(self, a, f): self.w64(a[2] + 16, self.rng(10, a[1], self.frame // 5).choice((0, 105, 104))); return 0
    def f_rt_xrEnumerateBoundSourcesForAction(self, a, f):
        n = self.rng(11, self.r64(a[1] + 16)).randrange(3); self.w32(a[3], n)
        if a[2] & 255: [self.w64(a[4] + 8 * i, 101 + i) for i in range(n)]
        return 0
    def f_rt_xrPollEvent(self, a, f):
        if not self.queue: return 4
        self.w(a[1], self.queue.pop(0)); return 0
    def f_rt_xrWaitFrame(self, a, f): self.w(a[2] + 16, P("<qqI", self.now, 11111111, 1)); return 0
    def f_rt_xrCreateHandTrackerEXT(self, a, f): self.rt("tracker", self.r(a[1] + 16, 8)); return self.new("tracker", a[2])
    def f_rt_xrLocateHandJointsEXT(self, a, f):
        r = self.rng(12, a[0], self.frame // self.steady); self.rt("joints", a[0], self.fmt_at(a[1] + 16, "<Qq")); self.w32(a[2] + 16, self.rng(13, a[0], self.frame // 12).random() < .5); p = self.r64(a[2] + 24)
        base = U("<7f", self.pose(a[0]))
        for i in range(26): self.w(p + 40 * i, P("<Q", 15 if r.random() < .999 else 0) + P("<7f", *self.quat(r, .3, self.yaw), base[4] + r.gauss(0, .05), base[5] - .2 + r.gauss(0, .05), base[6] + r.gauss(0, .05)) + P("<f", .01))
        n = self.r64(a[2] + 8)
        while n:
            if self.r32(n) == 1000111001: self.w(n + 16, P("<Q", r.choice((0, 1, 3, 7, 15, 31, 2, 255))) + self.pose(a[0], 2) + P("<4f", *(r.choice((0, 1, r.random())) for _ in range(4))))
            n = self.r64(n + 8)
        return 0
    def f_rt_xrGetHandMeshFB(self, a, f):
        m = a[1]; r = self.rng(14, a[0]); nj, nv, ni = 26, 60, 180
        if not self.mesh_ok: return -1
        if self.r32(m + 16): self.w(self.r64(m + 24), b"".join(P("<7f", *self.quat(r, .5), *[r.gauss(0, .1) for _ in range(3)]) for _ in range(nj))); self.w(self.r64(m + 32), P("<26f", *[.01] * 26)); self.w(self.r64(m + 40), P("<26I", *[1] * 26))
        if self.r32(m + 48):
            for o, k in ((56, 3), (64, 3), (72, 2)): self.w(self.r64(m + o), P(f"<{nv * k}f", *[r.gauss(0, .1) for _ in range(nv * k)]))
            self.w(self.r64(m + 80), P(f"<{nv * 4}h", *[r.randrange(26) for _ in range(nv * 4)])); self.w(self.r64(m + 88), P(f"<{nv * 4}f", *[r.random() for _ in range(nv * 4)]))
        if self.r32(m + 96): self.w(self.r64(m + 104), P(f"<{ni}h", *[r.randrange(nv) for _ in range(ni)]))
        self.w32(m + 20, nj); self.w32(m + 52, nv); self.w32(m + 100, ni); return 0
    def f_rt_xrCreatePassthroughFB(self, a, f): self.rt("passthrough", self.fmt_at(a[1] + 16, "<Q")); return self.new("passthrough", a[2])
    def f_rt_xrCreatePassthroughLayerFB(self, a, f): self.rt("passlayer", self.fmt_at(a[1] + 16, "<QQI")); return self.new("passlayer", a[2])
    def layer(self, p, depth=0):
        if not p or depth > 4: return None
        t = self.r32(p); nx = self.layer(self.r64(p + 8), depth + 1); g = lambda o, f: self.fmt_at(p + o, f)
        if t == 35:
            n, v = self.r32(p + 32), self.r64(p + 40); return (t, g(16, "<QQ"), [(self.r(v + 96 * i + 16, 44), self.fmt_at(v + 96 * i + 64, "<Q4iI"), self.layer(self.r64(v + 96 * i + 8), depth + 1)) for i in range(n)], nx)
        if t == 36: return (t, g(16, "<QQIxxxxQ4iI"), self.r(p + 72, 36), nx)
        if t == 1000017000: return (t, g(16, "<QQIxxxxQ4iI"), self.r(p + 72, 40), nx)
        if t in (1000018000, 1000091000): return (t, g(16, "<QQIxxxxQ4iI"), self.r(p + 72, 48), nx)
        if t == 1000034000: return (t, self.r(p + 16, 32), nx)
        if t == 1000010000: return (t, g(16, "<Q4iI"), self.r(p + 48, 16), nx)
        if t == 1000171000: return (t, g(16, "<QQ4iI"), self.r(p + 56, 28), g(88, "<Q4iI"), self.r(p + 120, 16), nx)
        return (t, g(16, "<Q"), nx)
    def f_rt_xrEndFrame(self, a, f):
        t, b, n, p = self.fmt_at(a[1] + 16, "<qIIQ"); p = self.r64(a[1] + 32); self.rt("endframe", a[0], t, b, [self.layer(self.r64(p + 8 * i)) for i in range(n)]); return self.rng(15, self.frame).choice((0,) * 12 + (-1,))


HANDLED = set("xrCreateInstance xrDestroyInstance xrCreateSession xrDestroySession xrBeginSession xrEndSession xrPollEvent xrEndFrame xrNegotiateLoaderRuntimeInterface xrInitializeLoaderKHR xrGetInstanceProcAddr xrCreateSwapchain xrDestroySwapchain "
              "xrSyncActions xrAttachSessionActionSets xrSuggestInteractionProfileBindings xrCreateAction xrCreateActionSet xrCreateActionSpace xrCreateReferenceSpace xrLocateSpace xrLocateSpaces xrLocateViews xrEnumerateSwapchainImages "
              "xrAcquireSwapchainImage xrReleaseSwapchainImage xrWaitSwapchainImage xrEnumerateViewConfigurationViews xrGetActionStateBoolean xrGetActionStateFloat xrGetActionStateVector2f xrGetActionStatePose xrApplyHapticFeedback "
              "xrEnumerateBoundSourcesForAction xrGetCurrentInteractionProfile xrRequestExitSession xrStringToPath xrPathToString xrWaitFrame xrBeginFrame xrDestroySpace".split())


def c_is_q(f, i):
    import re
    k = [c for n, c in re.findall(r"(\d*)([a-zA-Z])", f) if c != "x" for _ in range(int(n or 1))]; return k[i] in "qQ"


def play(path, seed):
    focus = seed % 6                                            # 1 windows of menu version 6, 2 warped field of view, 3 walls and leaving them, 4 every simple call, 5 controllers and pictures
    r = random.Random(seed); e = Game(path, seed); log = e.log; fl = lambda a=-1, b=1: f32(r.uniform(a, b)); now = lambda: e.clock // 10**6
    def x(name, *args, out=(), floats=()):
        res = e.call(name, *args, floats=floats); log.append((name, res, tuple(out and [e.r(a, n) for a, n in out]))); return res
    buf = lambda n: e.alloc(n, bytes(n)); small = buf(64); e.gles = r.random() < .6; e.steady = r.choice((1, 3, 6, 12)); e.mesh_ok = r.random() < .5
    e.exts = [n for n in EXT if r.random() < .93]; e.menu_link = r.random() < .2; e.exts = EXT if focus and r.random() < .8 else e.exts; e.fails = r.choice((0, 0, 0, 0, 0, 0, 1, 2, 3))
    for n in ("attach", "connect", "xrGetHandMeshFB", "xrPathToString", "xrCreateHandTrackerEXT", "xrLocateHandJointsEXT"):
        if r.random() < (.02 if focus else .05): e.broken.add(n)
    if r.random() < .7 or focus == 3:
        e.env_vars.update(METULAS_GAME_XR="/games/a/libopenxr.so", METULAS_GAME_PKG="com.some.game"); e.files[r.choice(("/vendor/etc/openxr/1/active_runtime.json", "/odm/etc/openxr/1/active_runtime.aarch64.json"))] = b'{"runtime": {"library_path": "libruntime.so"}}'
        if r.random() < .6 or focus == 3:
            pts = [(c * math.cos(i), s * math.sin(i)) for i in [k * 6.28 / 9 for k in range(r.choice((9, 9, 2)) if focus != 3 else 9)] for c, s in [(r.uniform(.3, 2), r.uniform(.3, 2))]]
            e.env_vars["METULAS_GAME_WALLS"] = " ".join("%g" % v for v in (r.choice((0, 0, 1)), fl(0, 4), 0, fl(0), fl(0), fl(0), *[c for p in pts for c in p]))
    if r.random() < .2: e.env_vars["METULAS_GAME_OPENS"] = str(now())
    e.props["ro.product.model"] = r.choice(("Quest 2", "Quest 3", "Quest 3S", "Quest Pro"))
    e.clock += r.randrange(10**9)
    act = e.name("activity", "the activity")
    if r.random() < .3:
        q = e.alloc(40, bytes(40)); x("xrNegotiateLoaderRuntimeInterface", buf(64), q); p = buf(8); log.append(e.call(e.r64(q + 32), 0, e.text("xrCreateInstance"), p))
    elif r.random() < .3: x("JNI_OnLoad", e.vm, 0)
    andr = e.alloc(32, P("<IIQQQ", 1000008000, 0, 0, e.vm, act)); exts = r.sample(EXT, r.randrange(4)); names = e.alloc(8 * len(exts) + 8, b"".join(P("<Q", e.text(n)) for n in exts) + bytes(8))
    if r.random() < .5: x("xrInitializeLoaderKHR", e.alloc(32, P("<IIQQQ", 1000089000, 0, 0, e.vm, act)))
    info = e.alloc(328, P("<IIQQ", 3, 0, andr if r.random() < .95 else 0, 0) + b"Test game".ljust(128, b"\0") + P("<I", 1) + b"Unity".ljust(128, b"\0") + P("<I", 2) + P("<QIIQIIQ", 1 << 48, 0, 0, 0, len(exts), 0, names))
    h = buf(8)
    if x("xrCreateInstance", info, h) != 0: return e
    inst = e.r64(h)
    for n in NAMES: p = buf(8); res = e.call("xrGetInstanceProcAddr", inst, e.text(n), p); v = e.r64(p); log.append((n, res, e.by_addr.get(v) or e.stub_at.get(v) or "own"))
    def proc(n): p = buf(8); e.call("xrGetInstanceProcAddr", inst, e.text(n), p); return e.r64(p)
    path_ = lambda s: (e.call("xrStringToPath", inst, e.text(s), small), e.r64(small))[1]
    b = buf(80); x("xrEnumerateViewConfigurationViews", inst, 1, 2, 2, small, b, out=[(b, 80)])
    left, right = path_("/user/hand/left"), path_("/user/hand/right"); det = path_("/user/detached_controller_meta/left"); other = path_("/user/foo/right")
    h = buf(8); x("xrCreateActionSet", inst, e.alloc(216, bytes(16) + b"game".ljust(64, b"\0") + b"Game".ljust(128, b"\0") + P("<II", 1, 0)), h); aset = e.r64(h); actions = []
    for k in range(r.randrange(3, 14)):
        t = r.choice((1, 1, 2, 2, 3, 4, 4, 100)); sub = r.choice(([], [left], [right], [left, right], [left, right], [other]))
        n = r.choice(("trigger", "Grip", "squeeze", "primary", "secondary", "stick", "move", "aim", "pointer", "pose", "thumb", "select", "btn_a", "foo", "haptic", "index")) + r.choice(("", "_left", "Right", "_l"))
        arr = e.alloc(16, b"".join(P("<Q", v) for v in sub).ljust(16, b"\0")); h = buf(8)
        ci = e.alloc(232, P("<IIQ", 29, 0, 0) + n.encode().ljust(64, b"\0") + P("<II", t, len(sub)) + P("<Q", arr) + b"Act".ljust(128, b"\0")); x("xrCreateAction", aset, ci, h); actions.append((e.r64(h), t, sub))
    INP = ["input/x/click", "input/a/click", "input/b/click", "input/y/click", "input/menu/click", "input/trigger/value", "input/trigger", "input/trigger/click", "input/squeeze/value", "input/squeeze", "input/thumbstick", "input/thumbstick/x",
           "input/thumbstick/click", "input/thumbstick/touch", "input/trigger/touch", "input/thumbrest/touch", "input/a/touch", "input/x/touch", "input/grip/pose", "input/aim/pose", "output/haptic", "input/select/click", "input/squeeze/click"]
    for prof in r.sample(["/interaction_profiles/oculus/touch_controller", "/interaction_profiles/khr/simple_controller", "/interaction_profiles/meta/touch_controller_plus", "/interaction_profiles/valve/index_controller", "/interaction_profiles/facebook/touch_controller_pro"], r.randrange(0, 4)):
        rows = [P("<QQ", a, path_(r.choice(("/user/hand/left/", "/user/hand/right/")) + r.choice(INP))) for a, t, s in actions for _ in range(r.randrange(1, 3))]
        x("xrSuggestInteractionProfileBindings", inst, e.alloc(40, P("<IIQQIIQ", 51, 0, 0, path_(prof), len(rows), 0, e.alloc(16 * len(rows) + 8, b"".join(rows) + bytes(8)))))
    gb = e.alloc(48, P("<IIQQQQQ", 1000024001, 0, 0, 0x1111, 0x2222, 0x1112, 0) if e.gles else P("<IIQQQQII", 1000025000, 0, 0, 0x101, 0x102, 0x103, 0, 0)); h = buf(8)
    if x("xrCreateSession", inst, e.alloc(32, P("<IIQQQ", 8, 0, gb, 0, 1)), h) != 0: return e
    ses = e.r64(h); e.step()
    def state(s): e.queue.append(P("<IIQQIxxxxq", 18, 0, 0, ses, s, e.now).ljust(4016, b"\0"))
    def poll():
        while e.queue: b = buf(4016); x("xrPollEvent", inst, b, out=[(b, 64)])
        b = buf(4016); x("xrPollEvent", inst, b, out=[(b, 64)])
    state(2); poll()
    if focus == 4:
        for n in sorted(e.exports):                             # calls that only go on to the runtime
            if n.startswith("xr") and n not in HANDLED: b = [e.alloc(256, P("<IIQ", 7, 0, 0) + bytes(240)) for _ in range(4)]; x(n, inst if "Instance" in n or "System" in n else ses, *b)
    if r.random() < .93: x("xrAttachSessionActionSets", ses, e.alloc(32, P("<IIQIIQ", 60, 0, 0, 1, 0, e.alloc(8, P("<Q", aset)))))
    x("xrBeginSession", ses, e.alloc(24, P("<IIQI", 10, 0, 0, 2))); spaces = []
    ps = lambda: r.choice((P("<7f", 0, 0, 0, 1, 0, 0, 0), P("<7f", *e.quat(r, 1.0), fl(), fl(), fl()), bytes(28)))
    for t in (1, 2, 3): h = buf(8); x("xrCreateReferenceSpace", ses, e.alloc(56, P("<IIQI", 37, 0, 0, t) + ps() + bytes(8)), h); spaces.append(e.r64(h))
    for a, t, sub in actions:
        if t == 4 or r.random() < .1: h = buf(8); x("xrCreateActionSpace", ses, e.alloc(64, P("<IIQQQ", 38, 0, 0, a, r.choice(sub + [0, det, other])) + ps() + bytes(4)), h); spaces.append(e.r64(h))
    chains = []
    for _ in range(r.randrange(1, 4)):
        fmts = (0x8C43, 0x8058, 0x881A) if e.gles else (43, 37, 50); w, hh = r.choice((256, 1440)), r.choice((256, 1584)); ar = r.choice((1, 1, 2)); h = buf(8)
        if x("xrCreateSwapchain", ses, e.alloc(64, P("<IIQQQqIIIIII", 9, 0, 0, 0, r.choice((1, 1, 0x21)), r.choice(fmts), r.choice((1, 1, 1, 4)), w, hh, 1, ar, 1)), h) == 0:
            c = e.r64(h); x("xrEnumerateSwapchainImages", c, 0, small, 0); b = e.alloc(72, P("<IIQQ", 1000024002 if e.gles else 1000025001, 0, 0, 0) * 3); x("xrEnumerateSwapchainImages", c, 3, small, b, out=[(b, 72)]); chains.append((c, w, hh, ar))
    if not chains: return e
    msg = lambda t, d: P("<BI", t, len(d)) + d
    def answer(good=True):
        v = (e.nonce or 0) ^ ANS
        for k in (0xFF51AFD7ED558CCD, 0xC4CEB9FE1A85EC53): v = (v ^ v >> 33) * k & M
        return msg(9, P("<Q", (v ^ v >> 33) ^ (not good)))
    rgba = lambda n: r.randbytes(4096) * (n // 4096) + r.randbytes(n % 4096)
    TEX = {1: (1440, 420), 2: (1920, 1280), 3: (1280, 624), 4: (1920, 1280), 5: (1920, 1280), 6: (960, 176)}
    style, wide, mode = 6 if focus == 1 else r.randrange(7), r.randrange(2), r.choice((0, 0, 0, 1, 2)); shown = [r.choice((0, 1, 1)) for _ in range(6)]; counter = 0; calm = r.random() < .6
    extra = [1.0, 1.0, 1.0, 0, 72.0, 0, 0.0, 1.0]
    def menu(open_):
        nonlocal style, wide, counter, mode
        if r.random() < .03 and focus != 1: style = r.randrange(7)
        if r.random() < .03: wide ^= 1
        if r.random() < .1: shown[r.randrange(6)] = r.choice((0, 1, .5))
        if r.random() < .05: counter += 1
        if r.random() < (.02 if calm else .15): extra[:] = [fl(.1, 3), r.choice((1, fl(.5, 1.5))), r.choice((1, fl(.2, 2.2))), r.getrandbits(1) | r.randrange(6) << 1 | r.randrange(2) << 4 | r.randrange(256) << 8, r.choice((72, 90, 120)), 0, fl(-.5, .7), r.choice((1, fl(.25, 1)))]
        if focus == 2 and counter % 7 == 0: extra[1:4] = [fl(.5, 1.5), r.choice((1, fl(.2, 2.2))), r.choice((1, 2, 2, 2)) << 14 | r.randrange(64) << 8 | r.getrandbits(1)]; counter += 1
        rect = [v for p in range(7) for _ in range(4) for c, s in [(fl(0, 1200), fl(0, 900))] for v in r.choice(((0, 0, 0, 0), (c, s, c + fl(0, 800), s + fl(0, 600))))]
        d = P("<BB6f6ffBB", open_, 0, *shown, 1536, 1056, 1536, 1056, r.choice((1536, 1500)), 1056, fl(0, 1), style << 1 | wide, mode | (r.random() < .05) << 2) + P("<112f", *rect) + bytes(0x238 - 0x1F8) + P("<3fIfIff", *extra[:5], counter, *extra[6:])
        return msg(10, d[:r.choice((len(d),) * 9 + (0x38, 0x1F8, 0x23C, 0x244))])
    def picture(p):
        w, h = TEX[p]; t = r.randrange(h - 8); b = t + r.randrange(8); n = w * (b - t + 1); head = P("<BHHHH", p, w, h, t, b)
        if r.random() < .5: return msg(11, head + rgba(n * 4))
        d, k = b"", 0
        while k < n:
            c = r.randrange(1, n + 1); k += c; d += P("<II", c | 1 << 31, r.getrandbits(32)) if r.random() < .7 else P("<I", c) + rgba(c * 4)
        return msg(16, head + d)
    def windows():
        n = r.randrange(6); d = P("<Iff", n, 2048, 2048)
        for i in range(n):
            y = e.yaw + fl(-.5, .5); c, s = math.cos(y), math.sin(y); m = (c, 0, -s, 0, 1, 0, s, 0, c, fl(-.6, .6) - s * 1.5, fl(1, 2), -c * 1.5)
            flags = r.randrange(2) | (r.random() < .9) | r.randrange(2) << 1 | r.choice((0, 0, 0, 1, 2, 3)) << 4 | r.choice((0, 0, 2, 3, 5)) << 6 | r.randrange(2) << 10 | r.randrange(2) << 11
            d += P("<29f", i + 1, flags, 1, fl(0), fl(0), fl(0), r.choice((0, 0, 2)), fl(-.3, .3), -.5, .5, -.3, .3, 0, 0, fl(.2, 1), fl(.2, 1), *m, fl(-.1, .1))
        return msg(0x1E, d)
    if r.random() < .8: e.inbox += msg(15, b"V4H2" + P("<I", 1) + b"".join(P("<7f", *[fl(-.05, .05) for _ in range(3)], *e.quat(r, 1.0)) for _ in range(2 * 24 * 26)))
    if r.random() < .7:
        m = MODEL(r, fl); e.inbox += msg(13, P("<BI", r.randrange(8), len(m)) + m + P("<HH", 8, 8) + rgba(256) + rgba(256))
    e.inbox += answer(r.random() < .95) + (msg(0x20, P("<qii", 7, 2048, 1024)) + windows() if focus == 1 else b""); e.step(); state(5); poll(); opened = r.random() < .9 or focus == 1; total = r.randrange(14, 40)
    for frame in range(total):
        e.frame = frame; e.head = (4.0, 1.6, 0.0) if focus == 3 and frame // 6 % 3 == 1 else (0.0, 1.6, 0.0); dt = r.choice((11, 11, 11, 14, 40, 300 if r.random() < .3 else 11)) * 10**6 + (r.random() < .04) * 4 * 10**9 + (frame == 3 and (focus > 0 or seed % 4 == 0)) * 15 * 10**9; e.clock += dt; e.now += dt
        if r.random() < (.02 if focus in (1, 5) else .05): opened = not opened
        if r.random() < .8: e.inbox += menu(opened)
        if r.random() < .15: e.inbox += picture(r.choice((1, 3, 6, 6, 1, r.randrange(1, 7)) if frame < 30 else (1, 6)))
        k = r.random()
        if k < .05: e.inbox += msg(14, P("<If", r.choice((1, 2, 4 | r.randrange(1, 7) << 8, 7)), fl(0, 1)))
        elif k < .08: e.inbox += msg(17, b"")
        elif k < .1: e.inbox += msg(22, b"intent:#Intent;end")
        elif k < (.4 if focus == 1 else .22): e.inbox += windows()
        elif k < (.6 if focus == 1 else .28): e.inbox += msg(0x1F, P("<14f", r.randrange(1, 6), r.randrange(2, 4), fl(), fl(1, 2), fl(-2, 0), 1, 0, 0, 0, fl(.2, 1), fl(1, 4), r.randrange(2), fl(0, 1.2), fl(0, 3)))
        elif k < .33: e.inbox += msg(0x20, P("<qii", 77 + frame, 2048, 1024))
        elif k < .38: e.inbox += msg(0x21, P("<qiii4f", 88 + frame, 1280, 720, r.choice((2, 2, 0, 4)), 100, 100, 900, 600))
        elif k < .42: w, hh = r.choice((40, 64)), r.choice((33, 50)); e.inbox += msg(0x22, P("<Iii", r.randrange(2), w, hh) + rgba(w * hh * 4))
        elif k < .43: e.reset = True
        elif k < .44: e.inbox += r.choice((msg(0x0C, b""), msg(0x33, b"abc"), msg(0x0A, b"12")))
        e.step()
        if e.exit: break
        if r.random() < .07: state(r.choice((4, 5, 5, 4, 6, 3)))
        if r.random() < .03: e.queue.append(P("<IIQQ", 52, 0, 0, ses).ljust(4016, b"\0"))
        poll(); e.step()
        if e.exit: break
        fs = buf(40); x("xrWaitFrame", ses, 0, fs, out=[(fs + 16, 20)]); x("xrBeginFrame", ses, 0)
        if r.random() < .85: x("xrSyncActions", ses, e.alloc(32, P("<IIQIIQ", 61, 0, 0, 1, 0, e.alloc(16, P("<QQ", aset, 0)))))
        for a, t, sub in actions:
            g = e.alloc(32, P("<IIQQQ", 58, 0, 0, a, r.choice(sub + [0]))); n = {1: "Boolean", 2: "Float", 3: "Vector2f", 4: "Pose"}.get(t)
            if n and r.random() < .6: b = buf(64); x("xrGetActionState" + n, ses, g, b, out=[(b + 16, 40)])
            elif t == 100 and r.random() < .3: x("xrApplyHapticFeedback", ses, g, e.alloc(40, P("<IIQqff", 1000, 0, 0, 10**8, 100, .5)))
            if r.random() < .05: b = buf(64); x("xrEnumerateBoundSourcesForAction", ses, e.alloc(24, P("<IIQQ", 62, 0, 0, a)), r.choice((0, 4)), small, b, out=[(small, 4), (b, 32)])
        for hnd in (left, right):
            if r.random() < .3: b = buf(24); x("xrGetCurrentInteractionProfile", ses, hnd, b, out=[(b + 16, 8)])
        for s in spaces:
            if r.random() < .5: vel = e.alloc(48, P("<IIQ", 43, 0, 0) + bytes(32)); b = e.alloc(56, P("<IIQ", 42, 0, r.choice((0, vel))) + bytes(40)); x("xrLocateSpace", s, r.choice(spaces[:3]), e.now, b, out=[(b + 16, 36), (vel + 16, 32)])
        if r.random() < .2: n = len(spaces); loc = buf(40 * n); x("xrLocateSpaces", ses, e.alloc(48, P("<IIQQqIIQ", 1000471000, 0, 0, spaces[1], e.now, n, 0, e.alloc(8 * n, P(f"<{n}Q", *spaces)))), e.alloc(32, P("<IIQIIQ", 1000471001, 0, 0, n, 0, loc)), out=[(loc + 40 * i, 36) for i in range(n)])
        vs, v = buf(24), buf(128); x("xrLocateViews", ses, e.alloc(40, P("<IIQIIqQ", 6, 0, 0, 2, 0, e.now, r.choice(spaces[:3]))), vs, 2, small, v, out=[(v + 16, 44), (v + 80, 44)])
        if r.random() < .1:
            f, tr = proc("xrLocateHandJointsEXT"), r.choice((0x123, 0x456)); j = buf(40 * 26); aim = e.alloc(64, P("<IIQ", 1000111001, 0, 0) + b"\1" * 48); b = e.alloc(32, P("<IIQIIQ", 1000051003, 0, aim, 1, 26, j)); log.append(("joints", e.call(f, tr, 0, b), e.r(b + 16, 4), e.r(aim, 64)))
        if e.table and r.random() < .4:
            log.append(("press", e.call(e.r64(e.table), r.random() < .2))); y = e.yaw + fl(-.4, .4); q = e.alloc(24, P("<6f", 0, 1.6, 0, -math.sin(y), fl(-.4, .2), -math.cos(y))); log.append(("hit", e.call(e.r64(e.table + 8), q, q + 12) & 1))
        for c, *_ in chains: x("xrAcquireSwapchainImage", c, 0, small, out=[(small, 4)]); x("xrWaitSwapchainImage", c, 0); x("xrReleaseSwapchainImage", c, 0)
        lays = []; c, w, hh, ar = chains[0]; c2 = chains[-1]
        for _ in range(r.choice((1, 1, 1, 1, 0, 2))):
            views = b""
            for i in range(2):
                dep = e.alloc(64, P("<IIQQ4iI", 1000010000, 0, 0, c, 0, 0, w, hh, 0) + P("<xxxx4f", 0, 1, .1, 100)) if r.random() < .3 else 0
                views += P("<IIQ", 48, 0, dep) + e.r(v + 64 * i + 16, 44) + P("<xxxxQ4iIxxxx", *r.choice(((c, 0, 0, w, hh, i % ar), (c, w // 2 * i, 0, w // 2, hh, 0), (c2[0], 0, 0, 0, 0, 0)))) if True else b""
            lays.append(e.alloc(48, P("<IIQQQIIQ", 35, 0, 0, r.choice((0, 1)), r.choice(spaces[1:3]), 2, 0, e.alloc(192, views))))
        for _ in range(r.choice((0, 0, 0, 1, 2, 15 if r.random() < .1 else 0))):
            k = r.randrange(3); head = P("<QQIxxxxQ4iIxxxx", 1, r.choice(spaces[:3]), 0, c, 0, 0, 64, 64, 0) + P("<7f", *e.quat(r, .3), fl(), fl(0, 2), fl(-2, 0))
            lays.append(e.alloc(128, ((P("<IIQ", 36, 0, 0) + head + P("<2f", 1, .5)) if k == 0 else (P("<IIQ", 1000017000, 0, 0) + head + P("<3f", 2, .5, 1.5)) if k == 1 else (P("<IIQ", 1000091000, 0, 0) + head + P("<6f", 3, 6, 1, -1, 0, 0))).ljust(128, b"\0")))
        x("xrEndFrame", ses, e.alloc(40, P("<IIQqIIQ", 12, 0, 0, e.now, 1, len(lays), e.alloc(8 * len(lays) + 8, b"".join(P("<Q", l) for l in lays) + bytes(8))))); e.step()
        if e.exit: break
    if not e.exit:
        if r.random() < .3: x("xrDestroySpace", spaces.pop())
        if r.random() < .3: x("xrDestroySwapchain", chains.pop()[0])
        if r.random() < .5: x("xrRequestExitSession", ses)
        if r.random() < .6: x("xrDestroySession", ses); e.step()
        if r.random() < .6: x("xrDestroyInstance", inst); e.step()
    return e


def MODEL(r, fl):
    part = lambda: (lambda n, m: P("<II", n, m) + b"".join(P("<9f", *[fl(-.1, .1) for _ in range(3)], *[fl() for _ in range(3)], fl(0, 1), fl(0, 1), r.randrange(7)) for _ in range(n)) + P(f"<{m}H", *[r.randrange(n) for _ in range(m)]))(r.randrange(3, 30), 3 * r.randrange(1, 20))
    m = b"V40E" + part() + part() + P("<42f", *[fl(-.1, .1) for _ in range(42)]); return m if r.random() < .9 else m[:r.randrange(len(m))]


START, SIZE = 0x18F4A0, 0x17180
SKIP = [(0x18F778, 0x18F7E0), (0x1A4488, 0x1A448C), (0x1A4498, 0x1A44B8), (0x1A44D0, 0x1A44E8), (0x1A5608, 0x1A5AD0), (0x1A5AD8, 0x1A5B50)] + [(0x1A4FB8, 0x1A4FC0), (0x1A5028, 0x1A5030), (0x1A5098, 0x1A50A0), (0x1A5108, 0x1A5110)]
# C++ runtime, guards of local statics, the vector of floats of frame_scene.cpp and the picture cache of the capture thread (local statics elsewhere in the build), padding of the wall layers
def near(a, b): return a == b or (math.isfinite(a) and math.isfinite(b) and abs(a - b) <= 3e-5 * max(1.0, abs(a), abs(b)))
def nearbits(c, d):                                             # four bytes that may be a float; whole numbers look like tiny floats and must be equal
    x, y = U("<f", c)[0], U("<f", d)[0]; return c == d or (not any(0 < abs(t) < 1e-30 for t in (x, y)) and near(x, y))
SOFT = [0]
def same(a, b):
    if a == b: return True
    if type(a) is not type(b):
        return isinstance(a, (int, float)) and isinstance(b, (int, float)) and near(float(a), float(b))
    if isinstance(a, float): return near(a, b) or (a != a and b != b)
    if isinstance(a, (tuple, list)): return len(a) == len(b) and all(map(same, a, b))
    if isinstance(a, str):
        import re
        p, q = [re.sub(r"com\.claude\.metaulas", "com.stormwiwormpi.metulas", t) for t in (a, b)]
        if p == q: return True
        n = r"-?\d+\.\d+"; return re.sub(n, "#", p) == re.sub(n, "#", q) and all(abs(float(c) - float(d)) < .011 for c, d in zip(re.findall(n, p), re.findall(n, q)))
    if isinstance(a, bytes):
        if len(a) != len(b): return False
        SOFT[0] += 1
        if len(a) < 64 and all(any(nearbits(a[o:o + 4], b[o:o + 4]) for o in range(max(0, i - 3), min(i, len(a) - 4) + 1)) for i in range(len(a)) if a[i] != b[i]): return True    # packed messages
        if len(a) % 4 == 0 and len(a) < 1 << 17 and all(nearbits(a[o:o + 4], b[o:o + 4]) for o in range(0, len(a), 4) if a[o:o + 4] != b[o:o + 4]): return True
        d = [(c, k) for c, k in zip(a, b) if c != k]; return len(a) > 5000 and (len(d) < len(a) * .005 or len(d) < len(a) * .01 and all(abs(c - k) < 3 for c, k in d))    # painted pictures: the panels are noise, so a rounded position changes single pixels
    return False
def globals_differ(p, q, shift):
    a, b = p.r(LIB + START - 0x100000, SIZE), q.r(shift, SIZE); out = []
    for i in range(0, SIZE - 7, 8):
        at = START + i
        if a[i:i + 8] == b[i:i + 8] or any(s <= at < t for s, t in SKIP): continue
        v, w = U("<Q", a[i:i + 8])[0], U("<Q", b[i:i + 8])[0]
        if p.norm(v) == "P" and q.norm(w) == "P": continue
        for o in (0, 4):
            if at + o == 0x1A4488: continue
            c, d = a[i + o:i + o + 4], b[i + o:i + o + 4]
            if not nearbits(c, d): out.append((f"{at + o:08x}", c.hex(), d.hex(), U("<f", c)[0], U("<f", d)[0]))
    return out


if __name__ == "__main__":
    a, b = sys.argv[1:3]; first, count = int(sys.argv[3]) if len(sys.argv) > 3 else 0, int(sys.argv[4]) if len(sys.argv) > 4 else 20
    import re, traceback
    NAMES = sorted(set(m.decode() for m in re.findall(rb"(?<=\0)xr[A-Z][A-Za-z0-9]+(?=\0)", open(a, "rb").read())) | {"xrNope"}); bad = events = 0; seen = {}; blocks = set()
    start = None
    for seed in range(first, first + count):
        out, games = [], []
        for p in (a, b):
            g = None
            Game.seen = blocks if p == a and "-c" in sys.argv else None
            try: g = play(p, seed); out.append(g.log)
            except Exception as x:
                tb = traceback.extract_tb(x.__traceback__); out.append([("STOP", str(x), [t.lineno for t in tb][:4])])
            games.append(g)
        events += len(out[0])
        for l in out[0]:
            if l and isinstance(l, tuple): k = l[:2] if l[0] == "rt" else ("log", l[3].split(":")[0][:40]) if l[0] == "log" else l[0]; seen[k] = seen.get(k, 0) + 1
        i = next((i for i, (p, q) in enumerate(zip(*out)) if not same(p, q)), None if len(out[0]) == len(out[1]) else min(map(len, out)))
        if i is not None or out[0][0][0] == "STOP":
            bad += 1
            if bad < 4: print("seed", seed, "event", i, "of", *map(len, out)); [print("  ", *[str(l)[:700] for l in o[max(0, (i or 0) - 3):(i or 0) + 2]], sep="\n   ") for o in out]
        else:
            if start is None:                                                        # the block starts with the same bytes in both
                f = Emu(b); pat = open(b, "rb").read(); key = Emu(a).r(LIB + START - 0x100000, 64); mem = f.r(LIB, 0x100000); start = LIB + mem.index(key)
            d = globals_differ(*games, start)
            if d: bad += 1; print("seed", seed, "globals:", len(d), d[:8])
    print(f"{count} games, {events} events, {bad} different, {SOFT[0]} equal only within rounding")
    if "-c" in sys.argv: open(sys.argv[sys.argv.index("-c") + 1], "w").write("\n".join(f"{v - LIB + 0x100000:08x}" for v in sorted(blocks)))    # blocks of the original that ran
    if "-v" in sys.argv: print(sorted(seen.items(), key=lambda k: str(k[0])))
