// 0012c0f4: the thread that keeps the connection with the Metulas home app (TCP, 127.0.0.1:44041).
// Ghidra made no function of it, because only pthread_create refers to it. In the binary it is one function of 8 KB;
// the static functions below are inlined there.
//
// Every message is: u8 type, u32 size (little endian), data. From the game: 1 hello, 2 menu open (u8), 14 hello while
// the game is stopping; the other types come from parts 2 to 5. From the home app: see handleMessage.
// The check is weak: the answer to the hello is a fixed hash of the number in it, so it only proves that the other side
// knows the formula. Any app on the headset can listen on that port first.
#include "globals.h"
#include <fcntl.h>
#include <netinet/in.h>
#include <netinet/tcp.h>
#include <poll.h>
#include <sys/socket.h>
#include <unistd.h>
#include <cstdlib>

static const int kPort = 44041;

static uint64_t expectedAnswer(uint64_t nonce) {
    uint64_t x = nonce ^ 0x5a3f91c7b2e48d19ull;
    x = (x ^ (x >> 33)) * 0xff51afd7ed558ccdull;            // the finaliser of MurmurHash3
    x = (x ^ (x >> 33)) * 0xc4ceb9fe1a85ec53ull;
    return x ^ (x >> 33);
}
static uint64_t newNonce() {
    const int64_t ms = nowMs();
    return ((uint64_t)(int64_t)getpid() * 0x9e3779b97f4a7c15ull) ^ ((uint64_t)ms << 20);
}

static bool receive(int fd, void* out, size_t size) {
    auto* p = (uint8_t*)out;
    while (size) {
        ssize_t n = recv(fd, p, size, 0);
        if (n <= 0) return false;
        p += n;
        size -= n;
    }
    return true;
}
template <class T> static T at(const uint8_t* data, size_t offset) {
    T v;
    memcpy(&v, data + offset, sizeof v);
    return v;
}

// Name of the game's package. With the home app's loader the process name is not the one of the game.
static std::string gamePackage() {
    if (const char* name = getenv("METULAS_GAME_PKG")) return name;
    if (g_001a4458) {
        std::string result;
        bool attached;
        JNIEnv* env = threadEnv(g_001a4458, &attached);
        if (env) {
            // The same variable through Java: android.system.Os.getenv
            jstring key = nullptr, value = nullptr;
            jclass os = env->FindClass("android/system/Os");
            if (os) {
                jmethodID get = env->GetStaticMethodID(os, "getenv", "(Ljava/lang/String;)Ljava/lang/String;");
                if (get && (key = env->NewStringUTF("METULAS_GAME_PKG"))) value = (jstring)env->CallStaticObjectMethod(os, get, key);
            }
            if (env->ExceptionCheck()) {
                env->ExceptionClear();
            } else if (value) {
                if (const char* text = env->GetStringUTFChars(value, nullptr)) {
                    result = text;
                    env->ReleaseStringUTFChars(value, text);
                }
                env->DeleteLocalRef(value);
            }
            if (key) env->DeleteLocalRef(key);
            if (os) env->DeleteLocalRef(os);
        }
        if (attached) g_001a4458->DetachCurrentThread();
        if (!result.empty()) return result;
    }
    char line[0x100] = {};
    int fd = open("/proc/self/cmdline", O_RDONLY);
    if (fd >= 0) {
        ssize_t n = read(fd, line, 0xff);
        close(fd);
        if (n > 0) return line;
    }
    return "unknown.openxr.app";
}

// Rows top..bottom of a panel changed: each of the eight swapchain images has to take them over (caller holds the lock).
static void markDirty(Panel& p, int top, int bottom) {
    p.version++;
    p.ready = true;
    p.dirty = true;
    for (int i = 0; i < 8; i++) {
        if (p.dirtyBottom[i] < p.dirtyTop[i]) {
            p.dirtyTop[i] = top;
            p.dirtyBottom[i] = bottom;
        } else {
            if (top < p.dirtyTop[i]) p.dirtyTop[i] = top;
            if (bottom > p.dirtyBottom[i]) p.dirtyBottom[i] = bottom;
        }
    }
}

// Messages 0b and 10: u8 panel, u16 width, u16 height, u16 first row, u16 last row, then pixels
static void panelPicture(uint8_t type, const uint8_t* d, uint32_t size) {
    const uint8_t index = d[0];
    if (index < 1 || index > 6) return;
    const uint32_t w = at<uint16_t>(d, 1), h = at<uint16_t>(d, 3), top = at<uint16_t>(d, 5), bottom = at<uint16_t>(d, 7);
    if (bottom < top || h <= bottom) return;
    const size_t pitch = (size_t)w * 4, count = (size_t)w * (bottom - top + 1);
    if (type == 0x0b && size < count * 4 + 9) return;
    Panel& p = g_0019aae8[index];
    std::lock_guard<std::mutex> lock(p.lock);
    if ((uint32_t)p.texW != w || (uint32_t)p.texH != h) return;
    if (p.pixels.size() < pitch * h) p.pixels.resize(pitch * h);
    uint8_t* out = p.pixels.data() + pitch * top;
    if (type == 0x0b) {
        memcpy(out, d + 9, count * 4);
    } else {
        // Packed: a word with the top bit set repeats the next pixel, another one is followed by that many pixels.
        // Broken or short data just ends; the whole range counts as new anyway.
        size_t done = 0, pos = 9;
        while (done < count && pos + 4 <= size) {
            const uint32_t head = at<uint32_t>(d, pos);
            pos += 4;
            size_t n = head & 0x7fffffff;
            if (n > count - done) n = count - done;
            if (head & 0x80000000) {
                if (pos + 4 > size) break;
                for (size_t i = 0; i < n; i++) memcpy(out + (done + i) * 4, d + pos, 4);
                pos += 4;
            } else {
                if (pos + n * 4 > size) break;
                memcpy(out + done * 4, d + pos, n * 4);
                pos += n * 4;
            }
            done += n;
        }
    }
    markDirty(p, (int)top, (int)bottom);
}

static void setIfInside(std::atomic<float>& target, float v, float low, float high) {
    if (std::isfinite(v) && v >= low && v <= high) target = v;
}

// Message 0a: what the home app wants to have shown, sent all the time. Later versions made it longer.
static void menuState(const uint8_t* d, uint32_t size) {
    const bool open = d[0] != 0;                            // d[1] is not read
    g_0019aae8[1].targetShown = at<float>(d, 0x02);         // all without the lock of the panel
    g_0019aae8[2].targetShown = at<float>(d, 0x06);
    g_0019aae8[4].targetShown = at<float>(d, 0x0a);
    g_0019aae8[5].targetShown = at<float>(d, 0x0e);
    g_0019aae8[3].targetShown = at<float>(d, 0x12);
    g_0019aae8[6].targetShown = at<float>(d, 0x16);
    static const struct { int panel, offset; } sizes[3] = {{2, 0x1a}, {4, 0x22}, {5, 0x2a}};
    bool sizesChanged = false;
    for (int i = 0; i < 3; i++) {
        const Vec2 used = at<Vec2>(d, sizes[i].offset);
        if (used.x > 64.0f && used.y > 64.0f) {
            g_0019aae8[sizes[i].panel].usedW = used.x;
            g_0019aae8[sizes[i].panel].usedH = used.y;
        }
        const uint64_t raw = at<uint64_t>(d, sizes[i].offset);
        if (g_001a44b8[i] != raw) sizesChanged = true;
        g_001a44b8[i] = raw;
    }
    if (sizesChanged) g_001a4420 = true;
    g_0019a79c = at<float>(d, 0x32);                        // not checked

    const int style = (d[0x36] >> 1) & 7;
    if (g_0019a798 != style) {
        g_0019a798 = style;
        // Ghidra shows only the last argument; the floats are in s0..s7.
        if (g_0019a772) fn_0014ee2c_setLayoutAnchor(g_0019a774.pos, g_0019a774.rot, g_0019a774.scale, false);
    }
    const uint8_t wide = d[0x36] & 1;
    if (wide != g_0019a794) {
        g_0019a794 = wide;
        fn_0014f204_layoutPanels(false);
    }
    g_0019b75c = d[0x37] & 3;
    g_0019a7b8 = (d[0x37] >> 2) & 1;
    if (size >= 0x1f8) memcpy(g_0019b4dc, d + 0x38, sizeof g_0019b4dc);
    if (size >= 0x23c) setIfInside(g_0019a7a0, at<float>(d, 0x238), 0.09f, 10.5f);
    if (size >= 0x240) setIfInside(g_0019a7ac, at<float>(d, 0x23c), 0.45f, 1.55f);
    if (size >= 0x244) setIfInside(g_0019a7bc, at<float>(d, 0x240), 0.2f, 2.2f);
    if (size >= 0x258) {
        const uint32_t bits = at<uint32_t>(d, 0x244);
        g_0019a7c0 = bits & 1;
        g_0019a7c4 = (bits >> 1) & 7;
        g_0019a7c8 = (bits >> 4) & 1;
        g_0019a7cc = (bits >> 8) & 0xff;
        setIfInside(g_0019a7d0, at<float>(d, 0x248), 60.0f, 144.0f);
        g_0019a7d4 = at<uint32_t>(d, 0x24c);
        setIfInside(g_0019a7d8, at<float>(d, 0x250), -0.6f, 0.8f);
        setIfInside(g_0019a7dc, at<float>(d, 0x254), 0.25f, 1.0f);
    }
    // After a press of the Meta button the home app needs a moment to know of it: its old state does not count.
    if (nowMs() - g_0019a720 >= 400) {
        if (!open) {
            if (g_0019a760) g_0019a760 = false;
        } else if (!g_0019a760 && g_0019a750) {
            g_0019a772 = false;
            g_0019a760 = true;
        }
    }
}

// Message 0d: controller model: u8 number, u32 size, mesh, u16 width, u16 height, two RGBA pictures
static void controllerModel(const uint8_t* d, uint32_t size) {
    const size_t meshSize = at<uint32_t>(d, 1);
    if (size < meshSize + 9) return;
    const uint8_t* p = d + 5 + meshSize;
    const uint32_t w = at<uint16_t>(p, 0), h = at<uint16_t>(p, 2);
    if (!w || !h) return;
    const size_t picture = (size_t)w * h * 4;
    if (meshSize + 9 + picture * 2 > size) return;
    p += 4;
    std::lock_guard<std::mutex> lock(g_0018f880);
    g_0018f8ac = d[0];
    g_0018f8b0.assign(d + 5, d + 5 + meshSize);
    g_0018f8c8 = (int32_t)w;
    g_0018f8cc = (int32_t)h;
    g_0018f8d0.assign(p, p + picture);
    g_0018f8e8.assign(p + picture, p + picture * 2);
    g_0018f8a8 = true;
}

// Returns false when the connection shall end. 16, 1e, 1f, 20, 21 and 22 need the right answer to the hello, the
// others (also closing the game, 0c) do not. g_0019a750 is not cleared when the connection ends: once one
// peer has answered rightly, every later one counts as verified.
static bool handleMessage(uint8_t type, const uint8_t* d, uint32_t size) {
    switch (type) {
        case 0x09:                                          // answer to the hello
            if (size >= 8 && at<uint64_t>(d, 0) == expectedAnswer(g_0019a758)) {
                g_0019a750 = true;
                LOGI("Metulas host authorization verified!");
                if (g_0019a760) {
                    uint8_t open = 1;
                    fn_00130308_sendMessage(2, &open, 1);
                }
            }
            break;
        case 0x0a:
            if (size >= 0x38) menuState(d, size);
            break;
        case 0x0b:
        case 0x10:
            if (size >= 9) panelPicture(type, d, size);
            break;
        case 0x0c:                                          // close the game
            g_0019a730 = true;
            g_0019a760 = false;
            fn_001503cc_startFinishThread();
            return false;
        case 0x0d:
            if (size >= 0x11) controllerModel(d, size);
            break;
        case 0x0e:                                          // vibrate: request bits, strength
            if (size >= 8) {
                g_0019a79c = at<float>(d, 4);
                g_0019b708.fetch_or(at<uint32_t>(d, 0));
            }
            break;
        case 0x0f:                                          // hand_poses.bin: "V4H2", u32 not read, two libraries
            if (size >= 0x8888 && at<uint32_t>(d, 0) == 0x32483456) {
                memcpy(g_0019143c, d + 8, sizeof g_0019143c);   // no lock; part 4 reads it while drawing
                g_0019a26c = true;
                LOGI("Loaded hand_poses.bin for in-game 3D hands!");
            }
            break;
        case 0x11:                                          // take a photo
            g_0019b760 = true;
            break;
        case 0x16:                                          // start an activity by its intent URI, with the rights of the game
            if (size && g_0019a750) fn_001500f4_startIntentUri(std::string((const char*)d, size));
            break;
        case 0x1e: {                                        // windows of the SteamVR style menu
            if (!g_0019a750 || size < 0xc) break;
            const uint32_t count = at<uint32_t>(d, 0);
            if (count > 40 || size < count * 0x74 + 0xc) break;
            std::lock_guard<std::mutex> lock(g_001a48a8);
            g_001a48ec = at<Vec2>(d, 4);
            g_001a48d0.resize(count * 29);
            if (count) memcpy(g_001a48d0.data(), d + 0xc, count * 0x74);
            g_001a48e8 = (int32_t)count;
            break;
        }
        case 0x1f: {                                        // take hold of a window
            if (!g_0019a750 || size < 0x38) break;
            std::lock_guard<std::mutex> lock(g_0018f648);
            memcpy(g_0018f670.request, d, 0x38);
            g_0018f670.requested = 1;
            break;
        }
        case 0x20: {                                        // "steam" surface: i64 ticket, i32 width, i32 height
            if (!g_0019a750 || size < 0x10) break;
            std::lock_guard<std::mutex> lock(g_001a48a8);
            g_001a48f8 = at<int64_t>(d, 0);
            memcpy(g_001a4900, d + 8, 8);
            ++g_001a4908;
            break;
        }
        case 0x21:
            if (g_0019a750) fn_0014ff60_liveRequest(d, size);
            break;
        case 0x22:
            if (g_0019a750) fn_0014ffc4_externalPicture(d, size);
            break;
    }
    return true;                                            // unknown types and short messages are skipped
}

static int connectHome(int fd) {
    sockaddr_in a{};
    a.sin_family = AF_INET;
    a.sin_port = htons(kPort);
    a.sin_addr.s_addr = htonl(INADDR_LOOPBACK);
    return connect(fd, (sockaddr*)&a, sizeof a);
}

// The game is stopping. The home app may now only end the process for good, so that no stopped game stays in memory.
static void stoppingConnection(int32_t number, const std::string& package) {
    int fd = socket(AF_INET, SOCK_STREAM, 0);
    if (fd < 0) {
        usleep(300000);
        return;
    }
    if (connectHome(fd) == 0) {
        const uint64_t nonce = newNonce();
        std::vector<uint8_t> hello(package.size() + 13);
        const uint32_t length = (uint32_t)package.size() + 8;
        hello[0] = 0x14;
        memcpy(&hello[1], &length, 4);
        memcpy(&hello[5], &nonce, 8);
        memcpy(hello.data() + 13, package.data(), package.size());
        if (send(fd, hello.data(), hello.size(), MSG_NOSIGNAL) == (ssize_t)hello.size()) {
            bool verified = false;
            while (g_001a441c && g_0019b758 && g_001a4430 == number) {
                pollfd p{fd, POLLIN, 0};
                if (poll(&p, 1, 150) <= 0) continue;
                uint8_t head[5];
                if (!receive(fd, head, 5)) break;
                const uint32_t size = at<uint32_t>(head, 1);
                if (head[0] == 0x09 && size == 8) {
                    uint64_t answer = 0;
                    if (!receive(fd, &answer, 8)) break;
                    verified = answer == expectedAnswer(nonce);
                } else if (head[0] == 0x0c && size == 0) {
                    if (verified) {
                        LOGI("closed in Metulas");
                        _exit(0);
                    }
                } else {
                    break;
                }
            }
        }
    }
    close(fd);
    for (int i = 0; i < 12 && g_001a441c; i++) usleep(50000);
}

// Returns false when the thread shall end.
static bool menuConnection(int32_t number, const std::string& package) {
    int fd = socket(AF_INET, SOCK_STREAM, 0);
    if (fd < 0) {
        usleep(250000);
        return true;
    }
    int on = 1, buffer = 0x200000;
    setsockopt(fd, IPPROTO_TCP, TCP_NODELAY, &on, sizeof on);
    setsockopt(fd, SOL_SOCKET, SO_RCVBUF, &buffer, sizeof buffer);
    setsockopt(fd, SOL_SOCKET, SO_SNDBUF, &buffer, sizeof buffer);
    if (connectHome(fd) != 0) {
        close(fd);
        usleep(150000);
        return true;
    }
    {
        std::lock_guard<std::mutex> lock(g_0019b768);
        if (!g_0019b758 || g_001a4430 != number) {
            close(fd);
            return false;
        }
        g_0019b764 = fd;
    }
    g_0019b759 = true;
    const uint64_t nonce = newNonce();
    g_0019a758 = nonce;
    std::vector<uint8_t> hello(package.size() + 8);
    memcpy(hello.data(), &nonce, 8);
    memcpy(hello.data() + 8, package.data(), package.size());
    fn_00130308_sendMessage(1, hello.data(), (uint32_t)hello.size());

    while (g_0019b758 && g_001a4430 == number) {
        uint8_t head[5];
        if (!receive(fd, head, 5)) break;
        const uint32_t size = at<uint32_t>(head, 1);
        if (size > 0x1000000) break;                        // 16 MB
        std::vector<uint8_t> data(size);
        if (!receive(fd, data.data(), size)) break;
        if (!handleMessage(head[0], data.data(), size)) break;
    }
    {
        std::lock_guard<std::mutex> lock(g_0019b768);
        if (g_0019b764 == fd) g_0019b764 = -1;
        close(fd);
        if (g_001a4430 == number) g_0019b759 = false;
    }
    usleep(300000);
    return true;
}

// 0012c0f4. The argument is the number of this thread; as soon as g_001a4430 is another one, it ends.
void* fn_0012c0f4_linkThread(void* argument) {
    const int32_t number = (int32_t)(intptr_t)argument;
    const std::string package = gamePackage();
    LOGI("To the menu this game is %s", package.c_str());
    while (g_0019b758 && g_001a4430 == number) {
        if (g_001a441c) stoppingConnection(number, package);
        else if (!menuConnection(number, package)) break;
    }
    return nullptr;
}
