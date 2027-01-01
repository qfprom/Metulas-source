"""Runs an arm64 Android library in the Unicorn emulator with a fake Android around it (libc, maths, JNI, EGL, GLES, Vulkan).
Two libraries that get the same calls must give the same log. Used by xr_test.py and menu_test.py."""
import math, struct
from unicorn import *
from unicorn.arm64_const import *

X = [UC_ARM64_REG_X0 + i for i in range(29)] + [UC_ARM64_REG_X29, UC_ARM64_REG_X30]
S = [UC_ARM64_REG_S0 + i for i in range(32)]
LIB, STUB, HEAP, STACK, TLS, END = (k << 28 for k in (0x101, 0x102, 0x110, 0x160, 0x168, 0x16F))    # above 4 GB, so that no float or count looks like a pointer
M = (1 << 64) - 1
f32 = lambda v: struct.unpack("<f", struct.pack("<f", v))[0]
JNI = {6: "FindClass", 15: "ExceptionOccurred", 16: "ExceptionDescribe", 17: "ExceptionClear", 19: "PushLocalFrame", 20: "PopLocalFrame",
       21: "NewGlobalRef", 22: "DeleteGlobalRef", 23: "DeleteLocalRef", 24: "IsSameObject", 29: "NewObjectV", 31: "GetObjectClass", 32: "IsInstanceOf",
       33: "GetMethodID", 35: "CallObjectMethodV", 62: "CallVoidMethodV", 113: "GetStaticMethodID", 115: "CallStaticObjectMethodV",
       144: "GetStaticFieldID", 159: "SetStaticIntField", 167: "NewStringUTF", 171: "GetArrayLength", 205: "GetFloatArrayRegion",
       215: "RegisterNatives", 219: "GetJavaVM", 228: "ExceptionCheck", 229: "NewDirectByteBuffer"}
SILENT = set("malloc free realloc posix_memalign memcpy memmove memset memcmp memchr strlen strcmp strncmp strstr strchr strcpy clock_gettime "
             "pthread_mutex_lock pthread_mutex_unlock pthread_mutex_init pthread_mutex_destroy pthread_mutexattr_init pthread_mutexattr_settype "
             "pthread_mutexattr_destroy pthread_self pthread_cond_broadcast pthread_cond_signal pthread_cond_destroy pthread_getspecific pthread_setspecific "
             "pthread_key_create pthread_once __cxa_atexit __cxa_finalize __errno __register_atfork sincosf sinf cosf tanf asinf atanf atan2f expf powf fmodf "
             "hypotf getauxval syscall snprintf vsnprintf __system_property_get getpid gettid atoll strtof __strlen_chk".split())


class Emu:
    HEAP_SIZE = 0x8000000
    def __init__(self, path):
        d = self.data = open(path, "rb").read(); self.log = []; self.handles = {}; self.clock = 10**12; self.over = {}; self.calls = {}
        self.jni_names = {}; self.natives = {}; self.threads = []; self.files = {}; self.env_vars = {}; self.tls_keys = {}; self.once = set()
        u = self.u = Uc(UC_ARCH_ARM64, UC_MODE_ARM)
        for a, n in ((LIB, 0x400000), (STUB, 0x40000), (HEAP, self.HEAP_SIZE), (STACK, 0x800000), (TLS, 0x10000), (END, 0x1000)): u.mem_map(a, n)
        u.reg_write(UC_ARM64_REG_CPACR_EL1, 3 << 20); u.reg_write(UC_ARM64_REG_TPIDR_EL0, TLS + 0x1000)
        self.heap = HEAP; self.sizes = {}; self.spare = {}; self.stubs = {}; self.stub_at = {}
        u.mem_write(STUB, bytes.fromhex("c0035fd6") * 0x10000)
        po, = struct.unpack_from("<Q", d, 32); pn, = struct.unpack_from("<H", d, 56); dyn = {}
        for i in range(pn):
            t, _, o, v, _, fs, _, _ = struct.unpack_from("<IIQQQQQQ", d, po + 56 * i)
            if t == 1: u.mem_write(LIB + v, d[o:o + fs])
            if t == 2:
                for k in range(0, fs, 16):
                    a, b = struct.unpack_from("<QQ", d, o + k)
                    if a: dyn[a] = b
        rd = lambda a, n: bytes(u.mem_read(LIB + a, n))
        self.exports = {}
        def sym(i):
            n, info, _, sh, v, _ = struct.unpack("<IBBHQQ", rd(dyn[6] + 24 * i, 24)); return self.cstr(LIB + dyn[5] + n), sh, v
        for table, size in ((dyn.get(7), dyn.get(8, 0)), (dyn.get(23), dyn.get(2, 0))):
            for k in range(0, size, 24):
                o, inf, ad = struct.unpack("<QQq", rd(table + k, 24)); t = inf & 0xFFFFFFFF
                if t == 1027: val = LIB + ad
                else:
                    n, sh, v = sym(inf >> 32); val = (LIB + v if sh else self.stub(n)) + ad
                u.mem_write(LIB + o, struct.pack("<Q", val & M))
        # exported functions: nothing gives the count, so read symbols up to the next table
        for i in range((min(dyn[k] for k in (5, 0x6FFFFFF0, 0x6FFFFEF5, 0x6FFFFFFE, 4) if dyn.get(k, 0) > dyn[6]) - dyn[6]) // 24):
            n, sh, v = sym(i)
            if sh and n: self.exports[n] = LIB + v
        self.by_addr = {v: k for k, v in self.exports.items()}
        u.hook_add(UC_HOOK_CODE, self.hook, begin=STUB, end=STUB + 0x3FFFF)
        self.jni_table = self.alloc(8 * 240); self.vm_table = self.alloc(64); self.env = self.alloc(16); self.vm = self.alloc(16)
        for i in range(240): self.w64(self.jni_table + 8 * i, self.stub("jni:" + JNI.get(i, str(i))))
        for i, n in enumerate(["0", "1", "2", "Destroy", "Attach", "Detach", "GetEnv", "AttachDaemon"]): self.w64(self.vm_table + 8 * i, self.stub("vm:" + n))
        self.w64(self.env, self.jni_table); self.w64(self.vm, self.vm_table)
        self.sf = self.alloc(1024)
        for k in range(0, dyn.get(27, 0), 8):
            f = self.r64(LIB + dyn[25] + k)
            if f: self.call(f)
        self.log.clear()

    # memory
    def w(self, a, b): self.u.mem_write(a, bytes(b))
    def r(self, a, n): return bytes(self.u.mem_read(a, n)) if n else b""
    def w64(self, a, v): self.w(a, struct.pack("<Q", v & M))
    def w32(self, a, v): self.w(a, struct.pack("<I", v & 0xFFFFFFFF))
    def r64(self, a): return struct.unpack("<Q", self.r(a, 8))[0]
    def r32(self, a): return struct.unpack("<I", self.r(a, 4))[0]
    def cstr(self, a, n=1 << 16):
        out = b""
        while len(out) < n:
            b = self.r(a, 64 - (a & 63)); i = b.find(0)
            if i >= 0: out += b[:i]; break
            out += b; a += len(b)
        return out[:n].decode("latin1")
    def alloc(self, n, data=None):
        if n >= 1 << 16 and self.spare.get(n): a = self.spare[n].pop(); self.sizes[a] = n; self.w(a, b"\xcd" * n if data is None else data); return a
        a = self.heap = (self.heap + 31) & ~15; self.heap += max(n, 1); self.sizes[a] = n
        assert self.heap < HEAP + self.HEAP_SIZE
        self.w(a, b"\xcd" * n if data is None else data); return a
    def text(self, s): return self.alloc(len(s) + 1, s.encode("latin1") + b"\0")
    def handle(self, kind):
        n = self.handles[kind] = self.handles.get(kind, 0) + 1; return 0x70000000 + (sum(kind.encode()) % 0xFFF << 12) + n
    def stub(self, n):
        if n not in self.stubs: a = STUB + 16 * len(self.stubs); self.stubs[n] = a; self.stub_at[a] = n
        return self.stubs[n]
    def norm(self, v):
        v &= M
        return "P" if LIB <= v < STUB + 0x40000 or HEAP <= v < TLS + 0x10000 else v if v < 1 << 63 else v - (1 << 64)

    # calls
    def call(self, f, *args, floats=(), sp=STACK + 0x7F0000):
        if isinstance(f, str): f = self.exports[f]
        u = self.u; u.reg_write(UC_ARM64_REG_SP, sp); u.reg_write(X[30], END)
        for i, a in enumerate(args): u.reg_write(X[i], a & M)
        for i, a in enumerate(floats): u.reg_write(S[i], struct.unpack("<I", struct.pack("<f", a))[0])
        self.error = None
        try: u.emu_start(f, END)
        except UcError as e:
            if self.error is None: self.error = f"{e}"
        if self.error:
            pc = u.reg_read(UC_ARM64_REG_PC); raise RuntimeError(f"{self.error} at {pc - LIB:x} lr {u.reg_read(X[30]) - LIB:x}")
        r = u.reg_read(X[0]) & 0xFFFFFFFF; return r - (1 << 32) if r >> 31 else r
    def hook(self, u, a, size, _):
        n = self.stub_at.get(a)
        try:
            args = [u.reg_read(X[i]) for i in range(8)]; fl = [f32_of(u.reg_read(S[i])) for i in range(8)]
            g = self.over.get(n) or getattr(self, "f_" + n.replace(":", "_"), None)
            r = g(args, fl) if g else self.default(n, args, fl)
            if n not in SILENT and not n.startswith("vm:"): self.note(n, args, fl, r)
            if isinstance(r, float): u.reg_write(S[0], struct.unpack("<I", struct.pack("<f", r))[0])
            elif r is not None: u.reg_write(X[0], r & M)
        except Exception as e:
            self.error = f"{n}: {type(e).__name__} {e}"; u.emu_stop()
    COUNT = {}
    def note(self, n, args, fl, r):
        if n in self.COUNT: k, q = self.COUNT[n]
        elif n.startswith("jni:"): return
        else: k, q = 0, 0
        self.log.append((n, tuple(self.norm(x & 0xFFFFFFFF if x < 1 << 32 else x) for x in args[:k]), tuple(fl[:q])))
    def default(self, n, args, fl): return 0

    # variable arguments
    def va(self, ap):
        st, gt, vt, go, vo = struct.unpack("<QQQii", self.r(ap, 32)); s = [st, go, vo]
        def i():
            if s[1] < 0: v = self.r64(gt + s[1]); s[1] += 8
            else: v = self.r64(s[0]); s[0] += 8
            return v
        def f():
            if s[2] < 0: v = struct.unpack("<d", self.r(vt + s[2], 8))[0]; s[2] += 16
            else: v = struct.unpack("<d", self.r(s[0], 8))[0]; s[0] += 8
            return v
        return i, f
    def regs_va(self, first):
        s = [first, 0, 0]; sp = self.u.reg_read(UC_ARM64_REG_SP)
        def stack(): s[2] += 8; return self.r(sp + s[2] - 8, 8)
        def i():
            if s[0] < 8: s[0] += 1; return self.u.reg_read(X[s[0] - 1])
            return struct.unpack("<Q", stack())[0]
        def f():
            if s[1] < 8: s[1] += 1; return struct.unpack("<d", struct.pack("<Q", self.u.reg_read(UC_ARM64_REG_D0 + s[1] - 1)))[0]
            return struct.unpack("<d", stack())[0]
        return i, f
    def fmt(self, t, i, f):
        out, k = "", 0
        while k < len(t):
            if t[k] != "%": out += t[k]; k += 1; continue
            j = k + 1
            while t[j] in "0123456789.+- #*lhzjt": j += 1
            spec, c = "".join(x for x in t[k:j] if x not in "lhzjt"), t[j]
            if "*" in spec: spec = spec.replace("*", str(i()))
            big = any(x in t[k:j] for x in "lzj")
            if c == "%": out += "%"
            elif c in "di":
                v = i(); b = 64 if big else 32; v &= (1 << b) - 1; out += (spec + "d") % (v - (1 << b) if v >> (b - 1) else v)
            elif c in "uxX": out += (spec + c.replace("u", "d")) % (i() & (M if big else 0xFFFFFFFF))
            elif c in "fgeF": out += (spec + c) % f()
            elif c == "s": v = i(); out += (spec + "s") % (self.cstr(v) if v else "(null)")
            elif c == "c": out += chr(i() & 255)
            elif c == "p": i(); out += "PTR"
            else: raise ValueError(t)
            k = j + 1
        return out
    def put(self, a, n, s):
        b = s.encode("latin1")
        if n: self.w(a, b[:n - 1] + b"\0")
        return len(b)
    def f_snprintf(self, a, f): return self.put(a[0], a[1], self.fmt(self.cstr(a[2]), *self.regs_va(3)))
    def f_vsnprintf(self, a, f): return self.put(a[0], a[1], self.fmt(self.cstr(a[2]), *self.va(a[3])))
    def f___android_log_print(self, a, f):
        self.log.append(("log", a[0] & 0xFF, self.cstr(a[1]), self.fmt(self.cstr(a[2]), *self.regs_va(3)))); return 1

    # libc
    def f_malloc(self, a, f): return self.alloc(a[0])
    def f_calloc(self, a, f): return self.alloc(a[0] * a[1], bytes(a[0] * a[1]))
    def f_free(self, a, f):
        if a[0]:
            if a[0] not in self.sizes: raise ValueError("bad free")
            n = self.sizes.pop(a[0]); self.w(a[0], b"\xdd" * n)
            if n >= 1 << 16 and a[0] & 15 == 0: self.spare.setdefault(n, []).append(a[0])
    def f_realloc(self, a, f):
        n = self.alloc(a[1])
        if a[0]: self.w(n, self.r(a[0], min(self.sizes[a[0]], a[1])))
        return n
    def f_posix_memalign(self, a, f):
        self.heap = (self.heap + a[1] - 1) & ~(a[1] - 1); self.w64(a[0], self.alloc(a[2] + a[1])); return 0
    def f_memcpy(self, a, f): self.w(a[0], self.r(a[1], a[2])); return a[0]
    f_memmove = f_memcpy
    def f_memset(self, a, f): self.w(a[0], bytes([a[1] & 255]) * a[2]); return a[0]
    def f_memcmp(self, a, f): x, y = self.r(a[0], a[2]), self.r(a[1], a[2]); return (x > y) - (x < y)
    def f_memchr(self, a, f): i = self.r(a[0], a[2]).find(bytes([a[1] & 255])); return a[0] + i if i >= 0 else 0
    def f_strlen(self, a, f): return len(self.cstr(a[0]))
    def f_strcmp(self, a, f): x, y = self.cstr(a[0]), self.cstr(a[1]); return (x > y) - (x < y)
    def f_strncmp(self, a, f): x, y = self.cstr(a[0], a[2]), self.cstr(a[1], a[2]); return (x > y) - (x < y)
    def f_strstr(self, a, f): i = self.cstr(a[0]).find(self.cstr(a[1])); return a[0] + i if i >= 0 else 0
    def f_strchr(self, a, f):
        s = self.cstr(a[0]) + "\0"; i = s.find(chr(a[1] & 255)); return a[0] + i if i >= 0 else 0
    def f_strcpy(self, a, f): self.w(a[0], self.cstr(a[1]).encode("latin1") + b"\0"); return a[0]
    def f_clock_gettime(self, a, f): self.clock += 130000; self.w(a[1], struct.pack("<qq", *divmod(self.clock, 10**9))); return 0
    def f_clock_nanosleep(self, a, f):
        t = struct.unpack("<qq", self.r(a[2], 16)); t = t[0] * 10**9 + t[1]; self.log.append(("sleep", a[0], a[1], t))
        self.clock = max(self.clock, t) if a[1] else self.clock + t; return 0
    def f_usleep(self, a, f): self.clock += a[0] * 1000; self.log.append(("usleep", a[0])); return 0
    def f_pthread_cond_timedwait(self, a, f):
        t = struct.unpack("<qq", self.r(a[2], 16)); self.clock = max(self.clock, t[0] * 10**9 + t[1]); return 110
    def f_pthread_cond_wait(self, a, f): raise RuntimeError("waits for ever")
    def f_pthread_self(self, a, f): return 77
    def f_getpid(self, a, f): return 4242
    f_gettid = f_getpid
    def f_syscall(self, a, f): return 4242
    def f___errno(self, a, f): return TLS + 0x800
    def f_pthread_key_create(self, a, f): self.w32(a[0], 1 + len(self.tls_keys)); self.tls_keys[1 + len(self.tls_keys)] = 0; return 0
    def f_pthread_setspecific(self, a, f): self.tls_keys[a[0] & 0xFFFFFFFF] = a[1]; return 0
    def f_pthread_getspecific(self, a, f): return self.tls_keys.get(a[0] & 0xFFFFFFFF, 0)
    def f_pthread_once(self, a, f):
        if a[0] not in self.once: self.once.add(a[0]); self.u.reg_write(UC_ARM64_REG_PC, a[1])
        return 0
    def f_pthread_create(self, a, f): self.w64(a[0], 5); self.threads.append((a[2], a[3])); self.log.append(("thread",)); return 0
    def f_getenv(self, a, f):
        n = self.cstr(a[0]); v = self.env_vars.get(n); return self.text(v) if v is not None else 0
    def f_atoll(self, a, f): return int(self.cstr(a[0]) or 0)
    def f_strtof(self, a, f):
        import re
        s = self.cstr(a[0]); m = re.match(r"\s*[-+]?(\d+\.?\d*|\.\d+)([eE][-+]?\d+)?", s)
        if a[1]: self.w64(a[1], a[0] + (m.end() if m else 0))
        return f32(float(m[0])) if m else 0.0
    def f_abort(self, a, f): raise RuntimeError("abort")
    def f___assert2(self, a, f): raise RuntimeError("assert")
    def f_sincosf(self, a, f): self.w(a[0], struct.pack("<f", math.sin(f[0]))); self.w(a[1], struct.pack("<f", math.cos(f[0])))
    f_sinf = lambda s, a, f: math.sin(f[0]); f_cosf = lambda s, a, f: math.cos(f[0]); f_tanf = lambda s, a, f: math.tan(f[0])
    f_asinf = lambda s, a, f: math.asin(f[0]) if abs(f[0]) <= 1 else math.nan; f_atanf = lambda s, a, f: math.atan(f[0])
    f_atan2f = lambda s, a, f: math.atan2(f[0], f[1]); f_expf = lambda s, a, f: math.exp(min(f[0], 88.0)); f_hypotf = lambda s, a, f: math.hypot(f[0], f[1])
    f_fmodf = lambda s, a, f: math.fmod(f[0], f[1]) if f[1] else math.nan
    def f_powf(self, a, f):
        try: r = math.pow(f[0], f[1]); return r if abs(r) < 3.4e38 else math.inf
        except (ValueError, OverflowError, ZeroDivisionError): return math.nan

    # Java
    def name(self, kind, text): h = self.handle(kind); self.jni_names[h] = text; return h
    def f_vm_GetEnv(self, a, f): self.w64(a[1], self.env); return 0
    def f_vm_Attach(self, a, f): self.w64(a[1], self.env); return 0
    def f_jni_GetJavaVM(self, a, f): self.w64(a[1], self.vm); return 0
    def jlog(self, *x): self.log.append(("java",) + x)
    def nm(self, h): return self.jni_names.get(h, self.norm(h))
    def f_jni_FindClass(self, a, f): return self.name("class", self.cstr(a[1]))
    def f_jni_GetObjectClass(self, a, f): return self.name("class", f"class of {self.nm(a[1])}")
    def f_jni_GetMethodID(self, a, f): return self.name("method", self.cstr(a[2]) + self.cstr(a[3]))
    f_jni_GetStaticMethodID = f_jni_GetMethodID; f_jni_GetStaticFieldID = f_jni_GetMethodID
    def f_jni_NewStringUTF(self, a, f): return self.name("string", '"' + self.cstr(a[1]) + '"')
    def f_jni_NewGlobalRef(self, a, f): self.jlog("global", self.nm(a[1])); return a[1]
    def f_jni_DeleteGlobalRef(self, a, f): self.jlog("delete", self.nm(a[1]))
    def jargs(self, sig, ap):
        import re
        i, g = self.va(ap); out = []
        for t in re.findall(r"\[*(?:L[^;]*;|[ZBCSIJFD])", sig[sig.index("(") + 1:sig.index(")")]):
            if t in "FD": out.append(g())
            else:
                v = i(); out.append(self.nm(v) if t[0] in "L[" else v & 1 if t == "Z" else v if t == "J" else v & 0xFFFFFFFF)
        return tuple(out)
    def f_jni_CallVoidMethodV(self, a, f): s = self.nm(a[2]); self.jlog("call", s, self.nm(a[1]), self.jargs(s, a[3]))
    def f_jni_CallObjectMethodV(self, a, f): s = self.nm(a[2]); x = self.jargs(s, a[3]); self.jlog("call", s, self.nm(a[1]), x); return self.name("object", f"{s.split('(')[0]}{x}")
    f_jni_CallStaticObjectMethodV = f_jni_CallObjectMethodV; f_jni_NewObjectV = f_jni_CallObjectMethodV
    def f_jni_SetStaticIntField(self, a, f): self.jlog("field", self.nm(a[2]), a[3] & 0xFFFFFFFF)
    def f_jni_IsSameObject(self, a, f): return int(a[1] == a[2])
    def f_jni_IsInstanceOf(self, a, f): return 1
    def f_jni_NewDirectByteBuffer(self, a, f): self.jlog("buffer", self.r(a[1], 4)); return self.name("object", "buffer")
    def f_jni_GetArrayLength(self, a, f): return len(self.arrays[a[1]])
    def f_jni_GetFloatArrayRegion(self, a, f): v = self.arrays[a[1]][a[2]:a[2] + a[3]]; self.w(a[4], struct.pack(f"<{len(v)}f", *v))
    def f_jni_RegisterNatives(self, a, f):
        for k in range(a[3] & 0xFFFFFFFF):
            n, s, p = struct.unpack("<QQQ", self.r(a[2] + 24 * k, 24)); self.natives[self.cstr(n)] = p; self.jlog("native", self.cstr(n), self.cstr(s))
        return 0
    arrays = {}


def f32_of(v): return struct.unpack("<f", struct.pack("<I", v & 0xFFFFFFFF))[0]
