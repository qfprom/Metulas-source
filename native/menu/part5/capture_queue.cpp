// Hands pictures of the game to the capture thread.
#include <cstring>
#include <thread>

#include "globals.h"

// 00157a34
// Takes g_001a4998.frame (swapped, not copied) and the description of the menu windows. A video frame is dropped
// while two jobs wait; a photo never is. The thread is started with the first job and never ends.
// The queue lock is held while the thread is created, but not while the picture of the controllers is copied.
void fn_00157a34_queueCapture(size_t length, const CaptureScene* scene, const void* controllers, bool photo) {
    CaptureQueue& q = g_001a4778;
    CaptureJob* job = nullptr;
    {
        std::lock_guard<std::mutex> lock(q.lock);
        if (!photo && q.pending.size() > 1) return;
        if (!q.spare.empty()) {
            job = q.spare.back();
            q.spare.pop_back();
        }
        if (!q.threadRunning) {
            q.threadRunning = true;
            std::thread(fn_00158cc8_captureWorker).detach();
        }
    }
    if (!job) job = new CaptureJob{};
    job->length = length;
    std::swap(job->frame, g_001a4998.frame);
    job->scene = *scene;
    job->photo = photo;
    job->hasControllers = controllers && scene->valid;
    if (job->hasControllers) {
        auto* p = static_cast<const uint8_t*>(controllers);
        job->controllers.assign(p, p + 640 * 640 * 4);
    }
    std::lock_guard<std::mutex> lock(q.lock);
    q.pending.push_back(job);
    q.wake.notify_one();
}

// 00157fa0
// Lambda: the scene of one picture with the fields of view cut to the part uv = u0 v0 u1 v1 of it.
// The camera of the controllers is taken from g_001a4998, not from the given scene.
CaptureScene fn_00157fa0_cropScene(const CaptureScene* const* windows, const float uv[4]) {
    CaptureScene out;
    const CaptureScene* in = *windows;
    if (!in) return out;
    out = *in;
    out.controllersCamera = g_001a4998.controllersCamera;
    const CaptureCamera& c = in->camera;
    const float w = c.tanRight - c.tanLeft, h = c.tanTop - c.tanBottom;
    out.camera.tanLeft = c.tanLeft + w * uv[0];
    out.camera.tanRight = c.tanLeft + w * uv[2];
    out.camera.tanBottom = c.tanBottom + h * uv[1];
    out.camera.tanTop = c.tanBottom + h * uv[3];
    return out;
}

// 00158784: CaptureScene& CaptureScene::operator=(CaptureScene&&), made by the compiler.
