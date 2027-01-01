// @001435d0: takes pictures of the running game for the home app, called at the end of xrEndFrame (part 3).
//
//   photo    request g_0019b760                 1280 x 720           packet kind 4, painted and sent by the capture thread
//   last     request g_0019b761 (leave game)    960 x 540 (OpenGL ES) or 640 x 360 (Vulkan), kind 8, sent here (0x14)
//   stored   every 1.5 s in menu mode 3 and 4   640 x 360            kind 8, kept in g_001a4b78
//   live     g_0019b75c bits 0..1, every 32 ms  640 x 360 or (OpenGL ES, bit 1) 864 x 480, kind = those bits
//
// A packet is: u8 kind, u16 width, u16 height, RGBA. Only the picture of the game is read here. The menu is painted
// in later, from the window list `windows` (fn_00149588) and the picture of the hands layer.
#include <cstring>
#include "common.h"

static void putHeader(std::vector<uint8_t>& p, uint8_t kind, uint16_t w, uint16_t h) {
    p[0] = kind;
    memcpy(&p[1], &w, 2);
    memcpy(&p[3], &h, 2);
}

// The picture of the hands layer that stageKeepForCapture read at once, or null.
static const void* handsPicture() { return g_001a499d ? g_001a49d0.data() : nullptr; }

// Sends the last picture and then, only once, leaves the game: message 2 with the value 2 and a thread that opens Home.
static void sendLastPicture(uint32_t size) {
    fn_00130308_sendMessage(0x14, g_001a4b90.data(), size);
    if (!g_0019b762.exchange(true)) {
        const uint8_t two = 2;
        fn_00130308_sendMessage(2, &two, 1);
        fn_001580dc_leaveGameThread();
    }
}

struct Wanted {
    bool photo, last, stored, live;
    int mode;                                           // g_0019b75c & 3
    int64_t now;
    const CaptureScene* windows;
};

// 00143790 .. 00144210, mixed with the OpenGL ES half. false: no picture, ask again in the next frame.
static bool captureVulkan(const Wanted& q, const XrSwapchainSubImage& sub) {
    VkImage image = VK_NULL_HANDLE;
    int format = VK_FORMAT_R8G8B8A8_SRGB, texW = 0, texH = 0;
    {
        std::lock_guard<std::mutex> lock(g_001a4560);
        auto it = g_001a4588.find((uint64_t)sub.swapchain);
        if (it != g_001a4588.end()) {
            const GameSwapchain& s = it->second;
            const uint32_t i = s.hasReleased ? s.released : s.acquired;
            if (i < s.vkImages.size()) {
                image = s.vkImages[i];
                format = (int)s.format;
                texW = s.w;
                texH = s.h;
            }
        }
    }
    if (!image || !texW || !texH) return false;

    const int x = sub.imageRect.offset.x, y = sub.imageRect.offset.y;
    const int w = sub.imageRect.extent.width < 1 ? texW : sub.imageRect.extent.width;
    const int h = sub.imageRect.extent.height < 1 ? texH : sub.imageRect.extent.height;
    const PixelCropRefs refs = {&w, &h, &x, &y, &texW, &texH};
    int x0, y0, x1, y1;
    auto read = [&](uint32_t outW, uint32_t outH, uint8_t kind) {
        fn_00157284_cropPixels(&refs, outW, outH, &x0, &y0, &x1, &y1);
        return fn_0015734c_readVkImage(image, format, sub.imageArrayIndex, x0, y0, x1, y1, outW, outH, kind);
    };
    auto queue = [&](size_t size, bool photo) {
        const float crop[4] = {(float)(x0 - x) / (float)w, 1.0f - (float)(y1 - y) / (float)h,
                               (float)(x1 - x) / (float)w, 1.0f - (float)(y0 - y) / (float)h};
        CaptureScene scene = fn_00157fa0_cropScene(&q.windows, crop);
        fn_00157a34_queueCapture(size, &scene, handsPicture(), photo);
    };
    if (q.photo && read(1280, 720, 4)) queue(0x384005, true);
    if (q.last) {
        if (read(640, 360, 8)) sendLastPicture(0xe1005);
    } else if (q.stored) {
        g_001a4b48 = q.now;
        if (read(640, 360, 8)) {
            std::lock_guard<std::mutex> lock(g_001a4b50);
            g_001a4b78.assign(g_001a4b90.data(), g_001a4b90.data() + 0xe1005);
        }
    }
    if (q.live) {
        g_001a4b40 = q.now;
        if (read(640, 360, (uint8_t)q.mode)) queue(0xe1005, false);
    }
    return true;
}

static void makePhotoTexture() {
    if (g_001a4b1c) return;
    glGenTextures(1, &g_001a4b1c);
    glBindTexture(GL_TEXTURE_2D, g_001a4b1c);
    glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, 1280, 720, 0, GL_RGBA, GL_UNSIGNED_BYTE, nullptr);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
}

// 001442bc .. 001445c8: two pixel buffers in turn. This frame is read into one while the other, filled in the last
// call, goes to the capture thread. The live picture is therefore one picture late.
static void liveOpenGl(const Wanted& q, const GlBlitRefs& refs, const float crop[4]) {
    const bool large = (q.mode & 2) != 0;
    const int w = large ? 864 : 640, h = large ? 480 : 360;
    const size_t bytes = large ? 0x195000 : 0xe1000;
    g_001a4b40 = q.now;
    if (!g_001a4b18 || g_001a4b20 != w || g_001a4b24 != h) {
        if (!g_001a4b18) glGenTextures(1, &g_001a4b18);
        glBindTexture(GL_TEXTURE_2D, g_001a4b18);
        glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, w, h, 0, GL_RGBA, GL_UNSIGNED_BYTE, nullptr);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        for (GLuint buffer : g_001a4b28) {
            glBindBuffer(GL_PIXEL_PACK_BUFFER, buffer);
            glBufferData(GL_PIXEL_PACK_BUFFER, bytes, nullptr, GL_STREAM_READ);
        }
        glBindBuffer(GL_PIXEL_PACK_BUFFER, 0);
        g_001a4b34 = false;
        g_001a4b30 = 0;
        g_001a4b20 = w;
        g_001a4b24 = h;
    }
    fn_00158334_drawGamePicture(&refs, g_001a4b18, w, h);
    const int now = g_001a4b30, old = 1 - now;
    glBindBuffer(GL_PIXEL_PACK_BUFFER, g_001a4b28[now]);
    glReadPixels(0, 0, w, h, GL_RGBA, GL_UNSIGNED_BYTE, nullptr);
    g_001a49f0[now] = fn_00157fa0_cropScene(&q.windows, crop);
    if (g_001a4b34) {
        glBindBuffer(GL_PIXEL_PACK_BUFFER, g_001a4b28[old]);
        if (void* pixels = glMapBufferRange(GL_PIXEL_PACK_BUFFER, 0, bytes, GL_MAP_READ_BIT)) {
            if (g_001a4b90.size() < bytes + 5) g_001a4b90.resize(bytes + 5);
            putHeader(g_001a4b90, g_001a4b38 & 3, w, h);
            memcpy(&g_001a4b90[5], pixels, bytes);
            glUnmapBuffer(GL_PIXEL_PACK_BUFFER);
            if (g_001a499e[old] && g_001a49f0[old].valid) {
                glBindBuffer(GL_PIXEL_PACK_BUFFER, g_001a49e8[old]);
                void* hands = glMapBufferRange(GL_PIXEL_PACK_BUFFER, 0, 0x190000, GL_MAP_READ_BIT);
                fn_00157a34_queueCapture(bytes + 5, &g_001a49f0[old], hands, false);
                if (hands) glUnmapBuffer(GL_PIXEL_PACK_BUFFER);
            } else {
                fn_00157a34_queueCapture(bytes + 5, &g_001a49f0[old], nullptr, false);
            }
        }
    }
    g_001a4b38 = q.mode;
    g_001a499e[old] = false;
    g_001a4b34 = true;
    g_001a4b30 = old;
}

// 00143808 .. 00144698, mixed with the Vulkan half. false: no picture, ask again in the next frame.
static bool captureOpenGl(const Wanted& q, const XrSwapchainSubImage& sub) {
    if (!eglGetCurrentContext()) return false;
    GLuint texture = 0;
    int texW = 0, texH = 0;
    uint32_t layers = 1;
    bool srgb = false;
    {
        std::lock_guard<std::mutex> lock(g_001a4560);
        auto it = g_001a4588.find((uint64_t)sub.swapchain);
        if (it != g_001a4588.end() && !it->second.glImages.empty()) {
            const GameSwapchain& s = it->second;
            srgb = (s.format & ~2ll) == GL_SRGB8;       // 0x8c41 or GL_SRGB8_ALPHA8 0x8c43
            const uint32_t i = s.hasReleased ? s.released : s.acquired;
            if (i < s.glImages.size()) {
                texture = s.glImages[i];
                layers = s.arraySize;
                texW = s.w;
                texH = s.h;
            }
        }
    }
    if (!texture || !texW || !texH) return false;
    if (!fn_00158128_initCaptureGl()) return true;      // the requests of this frame are lost

    const GLboolean blend = glIsEnabled(GL_BLEND), depth = glIsEnabled(GL_DEPTH_TEST), cull = glIsEnabled(GL_CULL_FACE),
                    scissor = glIsEnabled(GL_SCISSOR_TEST);
    GLint framebuffer = 0, viewport[4] = {}, program = 0, vertexArray = 0, unit = 0, tex2d = 0, texArray = 0,
          sampler = 0, packBuffer = 0, alignment = 4;
    glGetIntegerv(GL_DRAW_FRAMEBUFFER_BINDING, &framebuffer);
    glGetIntegerv(GL_VIEWPORT, viewport);
    glGetIntegerv(GL_CURRENT_PROGRAM, &program);
    glGetIntegerv(GL_VERTEX_ARRAY_BINDING, &vertexArray);
    glGetIntegerv(GL_ACTIVE_TEXTURE, &unit);
    glActiveTexture(GL_TEXTURE0);
    glGetIntegerv(GL_TEXTURE_BINDING_2D, &tex2d);
    glGetIntegerv(GL_TEXTURE_BINDING_2D_ARRAY, &texArray);
    glGetIntegerv(GL_SAMPLER_BINDING, &sampler);
    glGetIntegerv(GL_PIXEL_PACK_BUFFER_BINDING, &packBuffer);
    glGetIntegerv(GL_PACK_ALIGNMENT, &alignment);
    glDisable(GL_BLEND);
    glDisable(GL_DEPTH_TEST);
    glDisable(GL_CULL_FACE);
    glDisable(GL_SCISSOR_TEST);
    glPixelStorei(GL_PACK_ALIGNMENT, 4);

    const XrRect2Di& rect = sub.imageRect;
    const float fw = (float)(uint32_t)texW, fh = (float)(uint32_t)texH;
    const float x = (float)rect.offset.x / fw, y = (float)rect.offset.y / fh;
    const float w = (rect.extent.width < 1 ? fw : (float)rect.extent.width) / fw;
    const float h = (rect.extent.height < 1 ? fh : (float)rect.extent.height) / fh;
    const bool isArray = layers > 1;
    float crop[4] = {0, 0, 1, 1};
    const GlBlitRefs refs = {&w, &texW, &h, &texH, &x, &y, &isArray, &texture, &sub, &srgb, &sampler, crop};

    if (q.photo) {
        makePhotoTexture();
        fn_00158334_drawGamePicture(&refs, g_001a4b1c, 1280, 720);
        glBindBuffer(GL_PIXEL_PACK_BUFFER, 0);
        if (g_001a4b90.size() < 0x384005) g_001a4b90.resize(0x384005);
        putHeader(g_001a4b90, 4, 1280, 720);
        glReadPixels(0, 0, 1280, 720, GL_RGBA, GL_UNSIGNED_BYTE, &g_001a4b90[5]);
        CaptureScene scene = fn_00157fa0_cropScene(&q.windows, crop);
        fn_00157a34_queueCapture(0x384005, &scene, handsPicture(), true);
    }
    if (q.last || q.stored) {
        const int pw = q.last ? 960 : 640, ph = q.last ? 540 : 360;
        makePhotoTexture();
        fn_00158334_drawGamePicture(&refs, g_001a4b1c, pw, ph);
        glBindBuffer(GL_PIXEL_PACK_BUFFER, 0);
        if (q.last) {
            if (g_001a4b90.size() < 0x1fa405) g_001a4b90.resize(0x1fa405);
            putHeader(g_001a4b90, 8, 960, 540);
            glReadPixels(0, 0, 960, 540, GL_RGBA, GL_UNSIGNED_BYTE, &g_001a4b90[5]);
            sendLastPicture(0x1fa405);
        } else {
            g_001a4b48 = q.now;
            std::lock_guard<std::mutex> lock(g_001a4b50);
            if (g_001a4b78.size() < 0xe1005) g_001a4b78.resize(0xe1005);
            putHeader(g_001a4b78, 8, 640, 360);
            glReadPixels(0, 0, 640, 360, GL_RGBA, GL_UNSIGNED_BYTE, &g_001a4b78[5]);
        }
    }
    if (q.live) liveOpenGl(q, refs, crop);

    glBindBuffer(GL_PIXEL_PACK_BUFFER, packBuffer);
    glPixelStorei(GL_PACK_ALIGNMENT, alignment);
    glActiveTexture(GL_TEXTURE0);
    glBindTexture(GL_TEXTURE_2D, tex2d);
    glBindTexture(GL_TEXTURE_2D_ARRAY, texArray);
    glActiveTexture(unit);
    glBindVertexArray(vertexArray);
    glUseProgram(program);
    glBindFramebuffer(GL_FRAMEBUFFER, framebuffer);
    glViewport(viewport[0], viewport[1], viewport[2], viewport[3]);
    auto put = [](GLenum what, GLboolean on) { on ? glEnable(what) : glDisable(what); };
    put(GL_BLEND, blend);
    put(GL_DEPTH_TEST, depth);
    put(GL_CULL_FACE, cull);
    put(GL_SCISSOR_TEST, scissor);
    return true;
}

void fn_001435d0_capture(const XrFrameEndInfo* info, int64_t nowMs, const CaptureScene* windows) {
    const int mode = g_0019b75c & 3;
    if ((g_0019a3c8 != 1 && g_0019a3c8 != 2) || !g_0019b759 || !g_0019a750) return;
    Wanted q;
    q.mode = mode;
    q.now = nowMs;
    q.windows = windows;
    q.photo = g_0019b760.exchange(false);
    q.last = g_0019b761.exchange(false);
    q.stored = (g_0019a798 == 3 || g_0019a798 == 4) && !q.photo && !q.last && nowMs - g_001a4b48 > 1499;
    q.live = nowMs - g_001a4b40 > 31 && mode != 0;
    if (!q.photo && !q.last && !q.stored && !q.live) return;

    bool done = false;
    for (uint32_t i = 0; i < info->layerCount; ++i) {
        auto* l = (const XrCompositionLayerProjection*)info->layers[i];
        if (!l || l->type != XR_TYPE_COMPOSITION_LAYER_PROJECTION) continue;
        if (l->viewCount != 0) {                        // only the first projection layer is looked at
            const int eye = g_0019a7c8 == 1 && l->viewCount > 1 ? 1 : 0;
            const XrSwapchainSubImage& sub = l->views[eye].subImage;
            done = g_0019a3c8 == 2 ? captureVulkan(q, sub) : captureOpenGl(q, sub);
        }
        break;
    }
    if (!done) {
        if (q.photo) g_0019b760 = true;
        if (q.last) g_0019b761 = true;
    }
}
