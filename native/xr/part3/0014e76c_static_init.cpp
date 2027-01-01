// 0014e76c (_INIT_2): the global objects with a constructor or destructor, defined here with the values they have
// when the library is loaded. Screen's values are in .data (0017c4a8 .. 0017c597); only its mutex needs a destructor.
#include "types.h"

static Screen makeScreen();

// Written as assignments because std::mutex cannot be copied.
Screen g_0017c4a8_screen = makeScreen();                   // destructor 00134cf0

static Screen makeScreen() {
    return Screen{
        .gyro = true,
        .sensorRot = {0, 0, 0, 1},
        .rotation = 1,
        .eyeHeight = 1.6f,
        .ipdMm = 63.0f,
        .lens1 = 0.14f,
        .lens2 = 0.04f,
        .lens3 = 1.0f,
        .lens4 = 0.0f,
        .lens5 = 0.55f,
        .halfFov = 0.82f,
        .refreshRate = 60.0f,
        // width and height stay 0 until nScreen
    };
}

std::recursive_mutex g_0017c688_lock;                      // constructor 0014f968
std::deque<XrEventDataBuffer> g_0017c6b0_events;           // destructor 00134cf4
std::vector<std::string> g_0017c6e8_paths = {""};          // constructor 00134dc4, destructor 00134ed8; [0] is XR_NULL_PATH
std::map<std::string, XrPath> g_0017c700_pathIds;          // destructor 00134f54
VkState g_0017c718_vk{};                                   // all zero but windowGeneration = -1; destructor 00134f5c

// The remaining globals of part 1's types.h have no constructor and are defined in ../globals.cpp.
MenuLink* g_0017c8f0_menuLink = nullptr;
