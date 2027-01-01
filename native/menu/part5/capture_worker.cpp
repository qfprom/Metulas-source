// Thread that paints the menu into the captured pictures and sends them to the home app.
#include <sys/resource.h>
#include <sys/socket.h>
#include <unistd.h>

#include <algorithm>
#include <cmath>
#include <cstring>

#include "globals.h"
#include "mathx.h"

// All static functions of this file are inlined in 00158cc8 (most of them several times).

static int toMs(const timespec& t) { return static_cast<int>(t.tv_sec * 1000 + t.tv_nsec / 1000000); }

// Half the width and height; each pixel is the rounded mean of four.
static void halve(const uint8_t* in, int inWidth, std::vector<uint8_t>& out, int w, int h) {
    out.resize(static_cast<size_t>(w) * 4 * h);
    uint8_t* to = out.data();
    for (int y = 0; y < h; ++y) {
        const uint8_t* a = in + static_cast<size_t>(inWidth) * 4 * (2 * y);
        const uint8_t* b = a + static_cast<size_t>(inWidth) * 4;
        for (int x = 0; x < w; ++x, a += 8, b += 8, to += 4)
            for (int c = 0; c < 4; ++c) to[c] = static_cast<uint8_t>((a[c] + a[c + 4] + b[c] + b[c + 4] + 2) >> 2);
    }
}

// Brings `mips` up to date with the source while the lock of the source is held. false: no usable picture.
// Level 0 is a copy; for a smaller level the source is halved directly, without that copy.
static bool takeSource(FrameMips& mips, const std::vector<uint8_t>& pixels, int w, int h, int version, int level) {
    if (h < 32 || w < 32) return false;
    const size_t bytes = static_cast<size_t>(w) * h * 4;
    if (pixels.size() < bytes) return false;
    if (mips.version != version) {
        mips.version = version;
        mips.built = 0;
    }
    for (int k = 0; k < 4; ++k) {
        mips.width[k] = w >> k;
        mips.height[k] = h >> k;
    }
    if (level == 0) {
        if (!(mips.built & 1)) {
            mips.level[0].assign(pixels.data(), pixels.data() + bytes);
            mips.built |= 1;
        }
    } else if (!(mips.built & 2)) {
        halve(pixels.data(), w, mips.level[1], mips.width[1], mips.height[1]);
        mips.built |= 2;
    }
    return true;
}

// Width in pixels of the source, for the choice of the level.
// Unsafe, as in the original: a panel without a picture (width 0) and any number that is neither a panel nor 100 or 101
// are looked up in g_001a4808 as well, far outside of that array, and the mutex "found" there is locked.
static int sourceWidth(int source) {
    if (source < 7) {
        if (int width = g_0019aae8[source].texW) return width;
    }
    ExternalPicture& e = g_001a4808[source - 100];
    std::lock_guard<std::mutex> lock(e.lock);
    return e.width;
}

// One window: chooses the size level, updates it and draws the window flat or as strips of a cylinder.
static void paintWindow(const CaptureWindowFields& w, const CaptureCamera& camera, uint8_t* pixels, int width, int height) {
    const int texW = sourceWidth(w.source);
    const bool bent = w.radius > 0.0f;
    Vec3 centre = w.position;
    if (bent) centre = add(centre, rotate(w.orientation, {0.0f, 0.0f, -w.radius}));
    const Vec3 d = sub(centre, camera.pos);
    const float distance = fmaxf(sqrtf(dot(d, d)), 0.1f);
    const float size = bent ? w.radius * w.angle : w.width;
    // width in pixels if the window stood in the middle of the picture
    const float shown = size / distance / (camera.tanRight - camera.tanLeft) * static_cast<float>(width);
    const float ratio = shown > 1.0f ? (w.u1 - w.u0) * static_cast<float>(texW) / shown : 1.0f;

    static FrameMips cache[9];  // g_001a5608, guard g_001a4498: seven panels, two external pictures
    if (!(w.source < 7 || w.source == 100 || w.source == 101)) return;
    FrameMips& mips = cache[w.source < 7 ? w.source : w.source - 93];
    const int level = ratio >= 5.6f ? 3 : ratio >= 2.8f ? 2 : ratio >= 1.4f ? 1 : 0;
    if (w.source < 7) {
        Panel& p = g_0019aae8[w.source];
        std::lock_guard<std::mutex> lock(p.lock);
        if (!takeSource(mips, p.pixels, p.texW, p.texH, p.version, level)) return;
    } else {
        ExternalPicture& e = g_001a4808[w.source - 100];
        std::lock_guard<std::mutex> lock(e.lock);
        if (!takeSource(mips, e.pixels, e.width, e.height, e.version, level)) return;
    }
    for (int k = 2; k <= level; ++k) {
        if (mips.built >> k & 1) continue;
        halve(mips.level[k - 1].data(), mips.width[k - 1], mips.level[k], mips.width[k], mips.height[k]);
        mips.built |= 1u << k;
    }

    const Picture picture{mips.level[level].data(), mips.width[level], mips.height[level], false};
    const Vec3 halfY = rotate(w.orientation, {0.0f, w.height * 0.5f, 0.0f});
    if (!bent) {
        const float uv[4] = {w.u0, w.v0, w.u1, w.v1};
        fn_0015aef0_drawQuad(w.position, rotate(w.orientation, {w.width * 0.5f, 0.0f, 0.0f}), halfY, pixels, width, height,
                             &camera, uv, &picture, w.tint);
        return;
    }
    const int strips = std::min(std::max(static_cast<int>(ceilf(w.angle / 0.07f)), 1), 48);
    const float count = static_cast<float>(strips);
    for (int i = 0; i < strips; ++i) {
        const float a0 = w.angle * (static_cast<float>(i) / count - 0.5f), a1 = w.angle * (static_cast<float>(i + 1) / count - 0.5f);
        const float x0 = w.radius * sinf(a0), z0 = -(w.radius * cosf(a0)), x1 = w.radius * sinf(a1), z1 = -(w.radius * cosf(a1));
        // w.position is the axis of the cylinder. Middle and half width are found before the position is added, which keeps them exact.
        const Vec3 middle = add(w.position, rotate(w.orientation, {(x0 + x1) * 0.5f, 0.0f, (z0 + z1) * 0.5f}));
        const Vec3 halfX = rotate(w.orientation, {(x1 - x0) * 0.5f, 0.0f, (z1 - z0) * 0.5f});
        const float uv[4] = {w.u0 + (w.u1 - w.u0) * static_cast<float>(i) / count, w.v0, w.u0 + (w.u1 - w.u0) * static_cast<float>(i + 1) / count, w.v1};
        fn_0015aef0_drawQuad(middle, halfX, halfY, pixels, width, height, &camera, uv, &picture, w.tint);
    }
}

// The picture with the controllers and the ray, 640 x 640 from the eye, rows bottom-up. Only the part that is not empty is
// drawn, one pixel larger on each side, on a plane 1 m in front of the camera.
// It is turned like controllersCamera but stands at the position of the other camera, as in the original.
static void paintControllers(const CaptureScene& scene, const std::vector<uint8_t>& controllers, uint8_t* pixels, int width, int height) {
    const auto* p = reinterpret_cast<const uint32_t*>(controllers.data());
    int minX = 640, maxX = -1, minY = 640, maxY = -1;
    for (int y = 0; y < 640; ++y)
        for (int x = 0; x < 640; ++x)
            if (p[y * 640 + x]) {
                minX = std::min(minX, x); maxX = std::max(maxX, x);
                minY = std::min(minY, y); maxY = std::max(maxY, y);
            }
    if (maxX < 0) return;
    const float x0 = static_cast<float>(std::max(minX, 1) - 1) / 640.0f, x1 = static_cast<float>(std::min(maxX, 638) + 2) / 640.0f;
    const float y0 = static_cast<float>(std::max(minY, 1) - 1) / 640.0f, y1 = static_cast<float>(std::min(maxY, 638) + 2) / 640.0f;
    const CaptureCamera& c = scene.controllersCamera;
    const float w = c.tanRight - c.tanLeft, h = c.tanTop - c.tanBottom;
    const float left = c.tanLeft + w * x0, right = c.tanLeft + w * x1;
    const float low = c.tanBottom + h * y0, high = c.tanBottom + h * y1;
    const Vec3 centre = add(scene.camera.pos, rotate(c.rot, {(left + right) * 0.5f, (low + high) * 0.5f, -1.0f}));
    const Picture picture{controllers.data(), 640, 640, true};
    const float uv[4] = {x0, 1.0f - y1, x1, 1.0f - y0};
    const float white[4] = {1.0f, 1.0f, 1.0f, 1.0f};
    fn_0015aef0_drawQuad(centre, rotate(c.rot, {(right - left) * 0.5f, 0.0f, 0.0f}), rotate(c.rot, {0.0f, (high - low) * 0.5f, 0.0f}),
                         pixels, width, height, &scene.camera, uv, &picture, white);
}

// 00158cc8
// Endless loop; the thread runs with nice value 4. Message 14: byte 14, int32 length, then the frame.
// The frame is sent without the size check that fn_00130308_sendMessage may have; a broken connection is shut down.
void fn_00158cc8_captureWorker() {
    setpriority(PRIO_PROCESS, gettid(), 4);
    CaptureQueue& q = g_001a4778;
    for (;;) {
        CaptureJob* job;
        {
            std::unique_lock<std::mutex> lock(q.lock);
            while (q.pending.empty()) q.wake.wait(lock);
            job = q.pending.front();  // stays in the queue until it is sent, so it still counts there
        }
        timespec start{}, painted{};
        clock_gettime(CLOCK_MONOTONIC, &start);
        if (job->scene.valid) {
            uint8_t* frame = job->frame.data();
            uint16_t size[2];
            memcpy(size, frame + 1, 4);
            for (const CaptureWindow& w : job->scene.windows) paintWindow(fields(w), job->scene.camera, frame + 5, size[0], size[1]);
            if (job->hasControllers) paintControllers(job->scene, job->controllers, frame + 5, size[0], size[1]);
        }
        clock_gettime(CLOCK_MONOTONIC, &painted);
        {
            std::lock_guard<std::mutex> lock(g_0019b768);
            if (g_0019b764 >= 0) {
                uint8_t header[5] = {0x14};
                const uint32_t length = static_cast<uint32_t>(job->length);
                memcpy(header + 1, &length, 4);
                const auto sendAll = [](const uint8_t* data, size_t left) {
                    while (left) {
                        const ssize_t n = send(g_0019b764, data, left, MSG_NOSIGNAL);
                        if (n <= 0) return false;
                        data += n;
                        left -= n;
                    }
                    return true;
                };
                if (!sendAll(header, sizeof header) || !sendAll(job->frame.data(), length)) {
                    shutdown(g_0019b764, SHUT_RDWR);
                    g_0019b764 = -1;  // not closed here
                    g_0019b759 = false;
                }
            }
        }
        if (job->photo || g_001a4450++ % 150 == 0) {
            LOGI("capture: %s, %zu windows, controllers %d, painted in %d ms", job->photo ? "photo" : "video",
                 job->scene.valid ? job->scene.windows.size() : static_cast<size_t>(0), job->hasControllers ? 1 : 0,
                 toMs(painted) - toMs(start));
        }
        std::lock_guard<std::mutex> lock(q.lock);
        q.pending.erase(q.pending.begin());
        q.spare.push_back(job);
    }
}
