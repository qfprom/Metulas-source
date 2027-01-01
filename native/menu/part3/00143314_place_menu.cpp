// fn_00143314_placeMenu, 00143314..001435d0: puts the menu in front of the head.
// Called by xrEndFrame (first opening, recentre counter) and by the input code of parts 2 and 5.
#include "001396a4_frame.h"

void fn_00143314_placeMenu(XrTime time) {
    const auto locate = REAL_XR(xrLocateSpace);
    if (!locate || !g_0019a4e0 || !g_0019a4d8) return;
    XrSpaceLocation l{XR_TYPE_SPACE_LOCATION};
    if (locate(g_0019a4e0, g_0019a4d8, time, &l) < 0 || !(l.locationFlags & XR_SPACE_LOCATION_POSITION_VALID_BIT)) return;

    const Vec3 pos = V(l.pose.position);
    const Vec3 f = rotate(Q(l.pose.orientation), {0, 0, -1});
    const float pitch = asinf(clampf(f.y, -0.9f, 0.9f));
    const float flat = sqrtf(f.x * f.x + f.z * f.z);
    // Almost straight up or down: the menu goes to -z. (The binary also tests 1e-6, which cannot matter here.)
    const float x = flat < 0.001f ? 0.0f : f.x / flat, z = flat < 0.001f ? -1.0f : f.z / flat;
    const Quat rot = aboutY(atan2f(-x, -z));

    // The menu follows the pitch only within limits; distance 1.18 * 1.22 at the layout scale 0.58
    const float y = pos.y + sinf(clampf(pitch, -0.55f, 0.45f) - 0.1f) * 1.18f * 1.22f * 0.58f;
    for (PanelCustomPose& p : g_0019b3e0) p.active = false;            // forget the places that the user chose
    fn_0014ee2c_setLayoutAnchor({pos.x, y, pos.z}, rot, 0.58f, true);
}
