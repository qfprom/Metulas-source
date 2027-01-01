// 0014ab24, 0014abf4: the thread that reads the motion sensor of the phone.
#include "types.h"
#include <android/looper.h>
#include <android/sensor.h>
#include <pthread.h>

// 0014abf4: thread "metulas-head". It never ends once it has a sensor, also not after xrDestroyInstance.
// Ghidra made no function of it; this comes from the disassembly.
static void fn_0014abf4_headSensorThread() {
    pthread_setname_np(pthread_self(), "metulas-head");
    // The fixed name of the Metulas app, although the code runs in the process of the game.
    ASensorManager* manager = ASensorManager_getInstanceForPackage("com.claude.metaulas");
    if (!manager) return;
    const ASensor* sensor = ASensorManager_getDefaultSensor(manager, ASENSOR_TYPE_GAME_ROTATION_VECTOR);      // 15
    if (!sensor) sensor = ASensorManager_getDefaultSensor(manager, ASENSOR_TYPE_ROTATION_VECTOR);             // 11
    if (!sensor) {
        LOGI("no motion sensor: looking around works with a finger");
        return;
    }
    ALooper* looper = ALooper_prepare(ALOOPER_PREPARE_ALLOW_NON_CALLBACKS);
    ASensorEventQueue* queue = ASensorManager_createEventQueue(manager, looper, 1, nullptr, nullptr);

    Screen& s = g_0017c4a8_screen;
    Quat last{0, 0, 0, 1};
    int64_t lastTime = 0;
    bool enabled = false;
    for (;;) {
        // The sensor is on only while GameView has a surface.
        bool wanted;
        {
            std::lock_guard<std::recursive_mutex> guard(g_0017c688_lock);
            wanted = g_0017c8a0_window != nullptr;
        }
        if (enabled != wanted) {
            if (wanted) {
                ASensorEventQueue_enableSensor(queue, sensor);
                const int32_t fastest = ASensor_getMinDelay(sensor);
                ASensorEventQueue_setEventRate(queue, sensor, fastest > 5000 ? fastest : 5000);   // microseconds
            } else {
                ASensorEventQueue_disableSensor(queue, sensor);
            }
            enabled = wanted;
        }
        ALooper_pollOnce(enabled ? 100 : 250, nullptr, nullptr, nullptr);

        ASensorEvent events[8];
        ssize_t count;
        while ((count = ASensorEventQueue_getEvents(queue, events, 8)) > 0) {
            for (ssize_t i = 0; i < count; i++) {
                const ASensorEvent& e = events[i];
                const float x = e.data[0], y = e.data[1], z = e.data[2];
                float w = e.data[3];
                if (w == 0.0f) {   // old phones leave the fourth value out
                    const float rest = 1.0f - x * x - y * y - z * z;
                    w = rest > 0.0f ? std::sqrt(rest) : 0.0f;
                }
                const Quat now = normalizeOrIdentity({x, y, z, w});

                std::lock_guard<std::mutex> guard(s.mutex);
                const float seconds = static_cast<float>(e.timestamp - lastTime) * 1e-9f;
                if (seconds > 0.002f) {
                    if (seconds < 0.1f) {
                        // Turn since the last event, in the axes of the phone, as an angular velocity; 40 % new, 60 % old.
                        Quat d = mul(conj(last), now);
                        if (d.w < 0.0f) d = {-d.x, -d.y, -d.z, -d.w};
                        const float sine = std::sqrt(d.x * d.x + d.y * d.y + d.z * d.z);
                        Vec3 rate{0, 0, 0};
                        if (sine > 1e-7f) {
                            const float angle = atan2f(sine, d.w);
                            rate = Vec3{d.x, d.y, d.z} * ((angle + angle) / (seconds * sine));
                        }
                        s.sensorRate = s.sensorRate * 0.6f + rate * 0.4f;
                    } else {
                        s.sensorRate = {0, 0, 0};   // first event, or a gap
                    }
                    last = now;
                    lastTime = e.timestamp;
                }
                s.sensorRot = now;
                s.sensorTime = nowNs();   // the time of handling, not e.timestamp
                s.sensorValid = true;
                if (!g_0017c4a8_screen.sensorYawTaken) {
                    g_0017c4a8_screen.sensorYawTaken = true;
                    s.sensorYaw = sensorYawOf(now, s.rotation);
                }
            }
        }
    }
}

// 0014ab24: body of std::call_once(g_0017c910_sensorOnce) in xrCreateInstance.
void fn_0014ab24_startSensorThread() { std::thread(fn_0014abf4_headSensorThread).detach(); }
