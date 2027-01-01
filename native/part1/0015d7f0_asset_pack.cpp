// Asset pack m.pak and single masked assets. Java has the same reader: o/z5.1 (m, K, p, s, V) and o/d2.1 (d).
//
// m.pak, little endian:  "M4P1", uint32 count, uint32 seed, 4 bytes not read; then count entries of 24 bytes (masked); then the data.
// Masked asset:          "M4X1", uint32 seed, then the data (masked).
// Masking: XOR with the splitmix64 stream. Start state = seed * kGolden ^ fixed key, for data also ^ FNV-1a hash of the name.
// Not compiled, not run.
#include "part1_common.h"
#include <unistd.h>

static constexpr uint64_t kGolden   = 0x9e3779b97f4a7c15ull;
static constexpr uint64_t kTableKey = 0x51a7f3c9d2e8b401ull;     // table of m.pak
static constexpr uint64_t kDataKey  = 0xa54ff53a5f1d36f1ull;     // data of m.pak and of "M4X1" assets

struct PackEntry {                                     // 0x18
    uint64_t nameHash;                                 // +00 the table is sorted by it
    uint64_t offset;                                   // +08 from the start of m.pak
    uint32_t size;                                     // +10
    uint32_t seed;                                     // +14
};
static_assert(sizeof(PackEntry) == 0x18, "PackEntry");

extern std::mutex g_001ce618;
extern bool    g_001cdf02;                             // opening was tried
extern bool    g_001cdf01;                             // the pack is in use
extern int     g_001bbb80;                             // file descriptor, stays open; -1 = none
extern int64_t g_001ce3a0;                             // start of m.pak in that file (the APK)
extern std::vector<PackEntry> g_001ce540;

// Inlined in 0015d7f0 and 0015e1e4. 64-bit FNV-1a.
static uint64_t hashName(const char* name) {
    uint64_t h = 0xcbf29ce484222325ull;
    for (; *name; name++) h = (h ^ (uint8_t)*name) * 0x100000001b3ull;
    return h;
}

// @0015e7ec  XOR with the splitmix64 stream, 8 bytes per step, low byte first. Inlined again in 0015d7f0 and 0015e1e4.
// The original has loops for 16 bytes, 8 bytes and single bytes; the result is the same.
void fn_0015e7ec_unmask(uint8_t* data, size_t size, uint64_t state) {
    for (size_t at = 0; at < size; at += 8) {
        state += kGolden;
        uint64_t x = (state ^ (state >> 30)) * 0xbf58476d1ce4e5b9ull;
        x = (x ^ (x >> 27)) * 0x94d049bb133111ebull;
        x ^= x >> 31;
        for (size_t i = 0; i < 8 && at + i < size; i++) data[at + i] ^= (uint8_t)(x >> (i * 8));
    }
}

// @0015e004  Not a function of its own: a block inside 0015d7f0 that Ghidra split off. It is the vector loop for the
// last bytes of fn_0015e7ec_unmask (16 and then 8 bytes of one 64-bit value, then single bytes). It can only run for a
// rest of 16 bytes or more, and the rest is at most 7. So it never runs, and nothing is missing above.

// Inlined. False when the file ends early or cannot be read.
static bool readAt(int fd, void* out, size_t size, int64_t offset) {
    size_t at = 0;
    while (at < size) {
        ssize_t n = pread(fd, (uint8_t*)out + at, size - at, offset + (int64_t)at);
        if (n <= 0) return false;
        at += (size_t)n;
    }
    return true;
}

// Inlined at the start of 0015d7f0.
static void openPackOnce() {
    if (g_001cdf02) return;
    std::lock_guard<std::mutex> lock(g_001ce618);
    if (g_001cdf02) return;
    g_001cdf02 = true;
    if (!g_001ce398) return;
    AAsset* asset = AAssetManager_open(g_001ce398, "m.pak", AASSET_MODE_UNKNOWN);
    if (!asset) return;
    off_t start = 0, length = 0;
    const int fd = AAsset_openFileDescriptor(asset, &start, &length);
    AAsset_close(asset);
    if (fd < 0) return;
    struct { uint32_t magic, count, seed, unused; } head;
    if (length < 0x10 || !readAt(fd, &head, sizeof head, start) || head.magic != 0x3150344d               // "M4P1"
        || head.count < 1 || head.count > 0x10000 || length < (off_t)(head.count * (int64_t)sizeof(PackEntry) + 0x10)) { close(fd); return; }
    std::vector<uint8_t> table(head.count * sizeof(PackEntry));
    if (!readAt(fd, table.data(), table.size(), (int64_t)start + 0x10)) { close(fd); return; }
    fn_0015e7ec_unmask(table.data(), table.size(), head.seed * kGolden ^ kTableKey);
    g_001ce540.resize(head.count);                                                     // @0015ec14
    memcpy(g_001ce540.data(), table.data(), table.size());                             // field by field in the original
    g_001ce3a0 = start;
    g_001cdf01 = true;
    g_001bbb80 = fd;
}

// @0015d7f0  Reads one file of m.pak. False: no pack, name not in it, or read error (out is then empty).
bool fn_0015d7f0_readPack(const char* name, std::vector<uint8_t>* out) {
    openPackOnce();
    if (!name || !g_001cdf01 || g_001bbb80 < 0) return false;
    const uint64_t hash = hashName(name);
    size_t lo = 0, hi = g_001ce540.size();
    while (lo < hi) {                                                                  // lower bound, unsigned order
        const size_t mid = lo + ((hi - lo) >> 1);
        if (g_001ce540[mid].nameHash < hash) lo = mid + 1; else hi = mid;
    }
    if (lo >= g_001ce540.size() || g_001ce540[lo].nameHash != hash) return false;
    const PackEntry& e = g_001ce540[lo];
    out->resize(e.size);
    if (e.size == 0) return true;
    if (!readAt(g_001bbb80, out->data(), e.size, g_001ce3a0 + (int64_t)e.offset)) { out->clear(); return false; }
    fn_0015e7ec_unmask(out->data(), e.size, hash ^ kDataKey ^ e.seed * kGolden);
    return true;
}

// @0015e1e4  Opens one asset with the head "M4X1". False: the asset is not masked, out stays as it is.
bool fn_0015e1e4_unprotect(const char* name, const void* data, size_t size, std::vector<uint8_t>* out) {
    const uint32_t* head = (const uint32_t*)data;
    if (size < 8 || head[0] != 0x3158344d) return false;                               // "M4X1"
    const uint64_t state = head[1] * kGolden ^ hashName(name) ^ kDataKey;
    out->resize(size - 8);
    memcpy(out->data(), head + 2, size - 8);
    fn_0015e7ec_unmask(out->data(), size - 8, state);
    return true;
}
