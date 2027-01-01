// Finds and opens the real OpenXR runtime, and watches games that go around this library.
#include <dlfcn.h>
#include <link.h>
#include <sys/socket.h>
#include <unistd.h>

#include <cstdio>
#include <cstdlib>
#include <cstring>

#include "globals.h"

// 0014e4ac
// Path of the headset's own runtime from the standard OpenXR files. Only for games started by
// Metulas (METULAS_GAME_XR); otherwise, and when nothing is found, an empty string.
// The JSON is not parsed: the first quoted text after "library_path" is taken.
std::string fn_0014e4ac_headsetRuntimePath() {
    if (!getenv("METULAS_GAME_XR")) return {};
    static const char* const kFiles[] = {  // six copies of the same code in the binary
        "/odm/etc/openxr/1/active_runtime.aarch64.json",
        "/vendor/etc/openxr/1/active_runtime.aarch64.json",
        "/system/etc/openxr/1/active_runtime.aarch64.json",
        "/odm/etc/openxr/1/active_runtime.json",
        "/vendor/etc/openxr/1/active_runtime.json",
        "/system/etc/openxr/1/active_runtime.json",
    };
    for (const char* file : kFiles) {
        FILE* f = fopen(file, "r");
        if (!f) continue;
        char text[0x800];
        size_t n = fread(text, 1, 0x7ff, f);
        fclose(f);
        text[n] = '\0';
        const char* p = strstr(text, "\"library_path\"");
        if (!p) continue;
        p = strchr(p + 0xe, '"');
        if (!p) continue;
        const char* end = strchr(p + 1, '"');
        if (!end) continue;
        return std::string(p + 1, end);
    }
    return {};
}

// Argument of the dl_iterate_phdr callback. 0x28 bytes.
struct BypassSearch {
    const char* ownPath;   // 0x00  filled, never read by the callback
    const char* realName;  // 0x08  "libopenxr_real19.so", never read either
    std::string found;     // 0x10
};

// 0014ed10
// A loaded libopenxr_loader that does not lie in a "/games/" folder is the game's own one.
static int fn_0014ed10_findOtherLoader(dl_phdr_info* info, size_t, void* data) {
    const char* name = info->dlpi_name;
    if (!name) return 0;
    if (!strstr(name, "libopenxr_loader") || strstr(name, "/games/")) return 0;
    static_cast<BypassSearch*>(data)->found = name;
    return 1;
}

// 0014ea28
// Thread. Looks up to 60 times whether the game loaded its own OpenXR loader: every 0.5 s for the
// first 20 rounds, then every 3 s. If so, leaves the empty file "around" next to METULAS_GAME_XR,
// goes back to Metulas and ENDS the game process.
static void* fn_0014ea28_watchForBypass(void*) {
    BypassSearch search{};
    Dl_info self{};
    if (!dladdr(reinterpret_cast<void*>(fn_0014ea28_watchForBypass), &self) || !self.dli_fname) return nullptr;
    search.ownPath = self.dli_fname;
    search.realName = "libopenxr_real19.so";
    for (unsigned round = 0; round != 60; ++round) {
        if (!search.found.empty()) break;
        usleep(round > 19 ? 3000000 : 500000);
        dl_iterate_phdr(fn_0014ed10_findOtherLoader, &search);
    }
    if (search.found.empty()) return nullptr;

    LOGI("the game goes around the menu library: %s", search.found.c_str());
    if (const char* xr = getenv("METULAS_GAME_XR")) {
        std::string path = xr;
        path = path.substr(0, path.rfind('/')) + "/around";
        if (FILE* f = fopen(path.c_str(), "w")) fclose(f);
    }
    fn_0012fe14_launchPackage("com.claude.metaulas", false);
    usleep(180000);
    _exit(0);
}

// Inlined in 0014dab8. METULAS_GAME_WALLS is a list of numbers: stationary (> 0.5 = a circle around the user),
// sensitivity (0.5 .. 3), height of the floor, colour r g b, then x and z of every corner of the drawn boundary.
static void readWalls(const char* text) {
    std::vector<float> v;
    do {
        char* end = nullptr;
        float value = strtof(text, &end);
        if (end == text) break;
        text = end;
        v.push_back(value);
    } while (*text);

    g_001a4410 = true;
    g_001a4e88.enabled = true;
    if (v.size() >= 6) {
        g_001a4e88.stationary = v[0] > 0.5f;
        g_001a4e88.sensitivity = fmaxf(fminf(v[1], 3.0f), 0.5f);
        g_001a4e88.floorY = v[2];
        g_001a4e88.r = v[3];
        g_001a4e88.g = v[4];
        g_001a4e88.b = v[5];
        if (v[0] <= 0.5f) {
            // The old corners are not removed first. Harmless: this runs once, on an empty list.
            for (size_t i = 6; (i | 1) < v.size(); i += 2) g_001a4e88.polygon.push_back({v[i], v[i + 1]});
        }
    }
    const char* kind;
    unsigned corners;
    if (g_001a4e88.polygon.size() < 3) {
        g_001a4e88.polygon.clear();
        g_001a4e88.b02 = false;  // hasPolygon in part 3
        g_001a4e88.stationary = true;
        kind = "circle";
        corners = 0;
    } else {
        corners = static_cast<unsigned>(g_001a4e88.polygon.size());
        g_001a4e88.b02 = !g_001a4e88.stationary;
        kind = g_001a4e88.stationary ? "circle" : "room";
    }
    LOGI("walls: %s, %d corners", kind, corners);
}

// 0014dab8
// Opens the real runtime once: libmetulas_xr.so next to this library, or the headset's own runtime
// for a game that Metulas started. Called in front of every runtime call.
void fn_0014dab8_loadRuntime() {
    if (g_001a4480) return;  // read without the lock, then again with it
    std::lock_guard<std::mutex> lock(g_001a4538);
    if (g_001a4480) return;
    Dl_info self{};
    if (!dladdr(reinterpret_cast<void*>(fn_0014dab8_loadRuntime), &self) || !self.dli_fname) return;

    std::string path = self.dli_fname;
    path = path.substr(0, path.rfind('/') + 1) + "libmetulas_xr.so";
    std::string headset = fn_0014e4ac_headsetRuntimePath();
    if (!headset.empty()) path = headset;

    g_001a4480 = dlopen(path.c_str(), RTLD_NOW);
    if (!g_001a4480) {
        LOGE("%s", dlerror());
        return;
    }
    if (headset.empty()) return;
    LOGI("the headset's VR system: %s", path.c_str());
    if (!getenv("METULAS_GAME_XR")) return;
    const char* walls = getenv("METULAS_GAME_WALLS");
    if (walls && *walls) readWalls(walls);

    pthread_t thread{};
    if (pthread_create(&thread, nullptr, fn_0014ea28_watchForBypass, nullptr) == 0) pthread_detach(thread);
}

// 0014ed8c
// Thread, started with the number of a "game is stopping" request. If after 1.2 s no newer request came and
// nobody else acted yet, closes the menu and shuts the socket to the home app.
void* fn_0014ed8c_graceThread(void* arg) {
    int number = static_cast<int>(reinterpret_cast<intptr_t>(arg));
    usleep(1200000);
    if (g_001a4434 == number && !(g_001a441c.exchange(true))) {
        g_0019a760 = false;
        std::lock_guard<std::mutex> lock(g_0019b768);
        if (g_0019b764 >= 0) shutdown(g_0019b764, SHUT_RDWR);
    }
    return nullptr;
}
