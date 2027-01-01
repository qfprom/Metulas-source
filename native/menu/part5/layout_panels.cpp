// Places the menu panels around the menu anchor.
// Layout (g_0019a798) and the wide flag (g_0019a794) choose between fixed distances in metres; all
// of them are multiplied by the anchor scale.
#include <math.h>

#include "globals.h"
#include "mathx.h"

enum { kDock = 1, kMain = 2, kKeyboard = 3, kLeft = 4, kRight = 5 };

// A point given relative to the anchor.
static Vec3 fromAnchor(Vec3 origin, Vec3 offset) {
    return add(origin, rotate(g_0019a774.rot, offset));
}

// A full-HD picture (content at least 1900 wide, height 1080 +- 4) is shown 5 % larger, unless a
// strip is cut off its side. Inlined five times.
static float fullHdScale(const Panel& p, const PanelHitRects& c) {
    if (c.r[2][2] <= c.r[2][0] && p.usedW >= 1900.0f && fabsf(p.usedH - 1080.0f) < 4.0f) return 1.05f;
    return 1.0f;
}

// Half the height in pixels of the bar under the panel, negative; the panel moves down by it.
static float barShift(const Panel& p, const PanelHitRects& c) {
    float bar = p.usedH - c.r[0][3] <= 76.0f ? 64.0f : (g_0019a798 == 1 ? 96.0f : 160.0f);
    return bar * -0.5f;
}

static float atLeastOne(int32_t v) { return static_cast<float>(v < 2 ? 1 : v); }

// Inlined in 0014f204 and 00150658. Height and depth of the dock relative to the anchor.
static void dockOffset(float* y, float* z) {
    const int mode = g_0019a798;
    if (mode == 1 && !g_0019a794) {
        // directly under the main panel
        const Panel& p = g_0019aae8[kMain];
        const PanelHitRects& c = g_0019b4dc[kMain];
        float width = fullHdScale(p, c) == 1.05f ? 0.714f : 0.68f;
        float aspect = 0.56f;
        if (p.usedH > 0.0f && p.texH > 0) aspect = p.usedH / static_cast<float>(p.texH) * p.heightM;
        float centre = -0.04f;
        if (c.r[1][0] < c.r[1][2]) centre = width * p.heightM * (barShift(p, c) / atLeastOne(p.texH)) + -0.04f;
        *y = centre - (width * aspect * 0.5f + 0.036f);
        *z = -1.0716001f;
        return;
    }
    switch (mode) {
        case 1: *y = -0.49f; *z = -1.5128001f; break;
        case 3:
        case 4: *y = -0.46f; *z = -1.3176001f; break;
        case 5: *y = -0.49f; *z = -0.9516f; break;
        case 6: *y = -0.47f; *z = -1.6592001f; break;
        default: *y = -0.49f; *z = -1.3664f; break;
    }
}

// 00150658
// Tilt of the dock about its x axis, radians. Result in s0.
float fn_00150658_dockTilt() {
    if (g_0019a798 == 1 && !g_0019a794) return 0.0f;
    if (g_0019a798 == 5) return -1.22f;
    if (g_0019a798 == 6) return -0.09f;
    float y, z;
    dockOffset(&y, &z);
    return atan2f(-y, -z <= 0.1f ? 0.1f : -z) * -0.55f;
}

// 0015049c
// Writes the computed place of a panel, or the place the user dragged it to (never for the
// dock). A lambda in the source: it captures `snap` by reference. `width` is s0.
static void fn_0015049c_placePanel(const bool& snap, unsigned index, const PanelPose& place, float width) {
    g_0019b300[index] = place;
    Vec3 position = place.pos;
    Quat orientation = place.rot;
    const PanelCustomPose& custom = g_0019b3e0[index];
    if (index != kDock && custom.active) {
        position = fromAnchor(g_0019a774.pos, mul(custom.local.pos, g_0019a774.scale));
        orientation = mul(g_0019a774.rot, custom.local.rot);
        width = g_0019a774.scale * custom.local.scale;
    }
    Panel& p = g_0019aae8[index];
    p.targetPos = position;
    p.targetRot = orientation;
    p.targetScale = width;
    if (snap) {
        p.pos = position;
        p.rot = orientation;
        p.scale = width;
    }
}

// 0014f204
// Places the main panel, the dock and the two side panels. snap: jump there at once instead
// of gliding.
void fn_0014f204_layoutPanels(bool snap) {
    if (!g_0019a772) return;
    const bool wide = g_0019a794;
    const float scale = g_0019a774.scale;
    const int mode = g_0019a798;

    Vec3 origin = g_0019a774.pos;
    float width, y, distance;  // of the main panel
    if (g_001a4414 && mode == 5) origin.y += scale * 0.11f;
    if (mode == 6) {
        width = 1.04f; y = 0.11f; distance = 1.48f;
    } else if (mode == 5) {
        width = 1.02f; y = -0.01f; distance = 1.48f;
    } else if (mode == 3 || mode == 4) {
        width = 1.04f; y = 0.04f; distance = 1.38f;
    } else if (mode == 1) {
        width = wide ? 1.14f : 0.68f; y = wide ? 0.06f : -0.04f; distance = wide ? 1.8f : 0.88f;
    } else {
        width = wide ? 0.96f : 0.84f; y = wide ? 0.04f : 0.02f; distance = wide ? 1.5f : 1.18f;
    }
    const float gap = (wide ? 0.085f : 0.11f) * scale;

    // main panel
    const Panel& main = g_0019aae8[kMain];
    const PanelHitRects& mainCrop = g_0019b4dc[kMain];
    const float mainScale = fullHdScale(main, mainCrop);
    const float baseWidth = width * scale;
    float mainY = y;
    if (mainCrop.r[1][0] < mainCrop.r[1][2])
        mainY = y + width * mainScale * main.heightM * (barShift(main, mainCrop) / atLeastOne(main.texH));
    const float mainX = mode == 6 ? -0.114f : 0.0f;
    PanelPose place;
    place.pos = fromAnchor(origin, {mainX * scale, mainY * scale, -(distance * 1.22f * scale)});
    place.rot = g_0019a774.rot;
    place.scale = baseWidth;
    fn_0015049c_placePanel(snap, kMain, place, baseWidth * mainScale);

    // dock: written directly, the user cannot drag it
    float dockWidth;
    if (mode == 1) dockWidth = scale * (wide ? 0.94f : 0.72f);
    else if (mode == 6) dockWidth = scale * 0.94f;
    else if (mode == 5) dockWidth = scale;
    else dockWidth = scale * 0.78f;
    float ky, kz;
    dockOffset(&ky, &kz);
    Panel& dock = g_0019aae8[kDock];
    Vec3 kp = fromAnchor(origin, {0.0f, scale * ky, scale * kz});
    float s, c;
    sincosf(fn_00150658_dockTilt() * 0.5f, &s, &c);
    Quat kq = mul(g_0019a774.rot, {s, 0.0f, 0.0f, c});
    dock.targetPos = kp;
    dock.targetRot = kq;
    dock.targetScale = dockWidth;
    if (snap) {
        dock.pos = kp;
        dock.rot = kq;
        dock.scale = dockWidth;
    }
    g_0019b300[kDock] = {kp, kq, dockWidth};

    // side panels: on a circle around the anchor, next to the main panel
    const float radius = distance * 1.22f * scale;
    float mainShown;
    if (main.usedW <= 0.0f || main.texW < 1) mainShown = baseWidth * 1.28f;
    else mainShown = mainScale * baseWidth * (main.usedW / static_cast<float>(main.texW)) * main.widthM;
    for (unsigned index : {kLeft, kRight}) {
        const Panel& p = g_0019aae8[index];
        const PanelHitRects& crop = g_0019b4dc[index];
        const float panelScale = fullHdScale(p, crop);
        float shown = baseWidth * 1.28f;
        if (p.usedW > 0.0f && p.texW > 0)
            shown = panelScale * baseWidth * (p.usedW / static_cast<float>(p.texW)) * p.widthM;
        float angle;
        if (!wide) angle = atanf((gap + mainShown * 0.5f) / radius) + atanf(shown * 0.5f / radius);
        else angle = (gap + shown * 0.5f + mainShown * 0.5f) / fmaxf(radius, 0.4f);
        if (index == kRight) angle = -angle;  // 4 to the left, 5 to the right

        float py = y;
        if (crop.r[1][0] < crop.r[1][2])
            py = y + width * panelScale * p.heightM * (barShift(p, crop) / atLeastOne(p.texH));
        PanelPose side;
        side.pos = fromAnchor(origin, {-(sinf(angle) * radius), py * scale, -(cosf(angle) * radius)});
        sincosf(angle * 0.5f, &s, &c);
        side.rot = mul(g_0019a774.rot, {0.0f, s, 0.0f, c});
        side.scale = baseWidth;
        fn_0015049c_placePanel(snap, index, side, baseWidth * panelScale);
    }
}

// 0014ee2c
// Sets the anchor, places the keyboard and then all other panels.
// Arguments in s0..s7 (position, rotation, scale) and w0.
void fn_0014ee2c_setLayoutAnchor(Vec3 position, Quat orientation, float scale, bool snap) {
    g_0019a772 = true;
    float width, y, z, halfTilt;
    if (g_0019a798 == 5) {
        width = 0.74f; y = -0.27f; z = -0.85400003f; halfTilt = -0.12889838f;
    } else if (g_0019a798 == 6) {
        width = 0.72f; y = -0.38f; z = -1.2688f; halfTilt = -0.12547363f;
    } else if (g_0019a798 == 1 && !g_0019a794) {
        width = 0.64f; y = -0.35f; z = -0.9028f; halfTilt = -0.1432147f;
    } else {
        width = 0.78f; y = -0.39f; z = -1.0004001f; halfTilt = -0.14363715f;
    }
    if (g_001a4414) y += 0.022f;  // the tilt is not adapted to this

    g_0019a774.pos = position;
    g_0019a774.rot = orientation;
    g_0019a774.scale = scale;

    PanelPose place;
    place.pos = fromAnchor(position, {0.0f * scale, y * scale, z * scale});
    float s, c;
    sincosf(halfTilt, &s, &c);
    place.rot = mul(orientation, {s, 0.0f, 0.0f, c});
    place.scale = width * scale;
    g_0019b300[kKeyboard] = place;

    const PanelCustomPose& custom = g_0019b3e0[kKeyboard];
    if (custom.active) {
        place.pos = fromAnchor(position, mul(custom.local.pos, scale));
        place.rot = mul(orientation, custom.local.rot);
        place.scale = custom.local.scale * scale;
    }
    Panel& keyboard = g_0019aae8[kKeyboard];
    keyboard.targetPos = place.pos;
    keyboard.targetRot = place.rot;
    keyboard.targetScale = place.scale;
    if (snap) {
        keyboard.pos = place.pos;
        keyboard.rot = place.rot;
        keyboard.scale = place.scale;
    }
    fn_0014f204_layoutPanels(snap);
}
