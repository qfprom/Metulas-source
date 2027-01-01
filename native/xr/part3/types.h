// libmetulas_xr.so, part 3 (001445a0 .. 00152b3c). The main structures, globals and maths are in part 1's types.h;
// this file adds what only part 3 uses. Ghidra address = file address + 0x100000.
#pragma once
#include "../part1/types.h"
#include <openxr/openxr_loader_negotiation.h>
#include <thread>

// Bits of Screen::buttons (nButtons), by the way xrSyncActions reads them.
enum InputButton : uint32_t {
    kButtonA = 0x01,
    kButtonB = 0x02,
    kButtonX = 0x04,
    kButtonY = 0x08,
    kButtonMenu = 0x10,
    kButtonLeftStick = 0x20,
    kButtonRightStick = 0x40,
};

// Connection to libmetulas_menu.so. The menu library owns it (its 001a4518) and fills the first two entries,
// metulasMenuLink fills the other two.
struct MenuLink {
    int32_t (*home)(int32_t toggle);                          // +00 menu: home button, see nMenu
    bool (*hit)(const Vec3* origin, const Vec3* direction);   // +08 menu: does this ray hit an open menu panel
    void (*menuShown)(int32_t shown);                         // +10 this library: tells GameView
    int32_t (*pointerMode)();                                 // +18 this library: 0 none, 1 finger, 2 pad or viewer
};
static_assert(sizeof(MenuLink) == 0x20, "");

extern MenuLink* g_0017c8f0_menuLink;    // null while the menu library is not there

const ActionState& fn_00146690_stateFor(const XrActionStateGetInfo* info);
void fn_001475ec_mergeExtensions(std::vector<const char*>& out, const char* const* names, uint32_t count,
                                 const char* const* extra, size_t extraCount);
void fn_00149d18_menuShown(int32_t shown);
int32_t fn_00149e34_pointerMode();

// Yaw of the way the back of the phone looks, for an attitude from the rotation vector sensor.
// Inlined in nRecenter (0014a548) and in the sensor thread (0014abf4). The attitude is turned for the display rotation,
// then from the sensor's world (z up) to the OpenXR world (y up), as in fn_0013f174. Called with the screen mutex held.
inline float sensorYawOf(Quat phone, int32_t rotation) {
    const float half = rotation == 1 ? -0.7853981f : rotation == 3 ? 0.7853981f : rotation == 2 ? 1.5707964f : 0.0f;
    const Quat turned = mul(phone, aboutHalf({0, 0, 1}, half));
    const Quat head = mul(Quat{-0.70710677f, 0, 0, 0.70710677f}, turned);
    const Vec3 forward = rotate(head, {0, 0, -1});
    return atan2f(-forward.x, -forward.z);
}
