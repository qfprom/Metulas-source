// State block of the room boundary, 001cf090..001cf1f8. Guarded by g_001cf090.
#pragma once
#include "part2_common.h"

enum GuardMode {            // g_001cf0b8, set by nativeGuardMode(int) @0013d1a8
    GUARD_OFF = 0,
    GUARD_ACTIVE = 1,       // normal use: walls appear near the boundary
    GUARD_FLOOR = 2,        // confirm the floor level (6 x 6 m floor grid)
    GUARD_DRAW = 3,         // draw the first boundary
    GUARD_CONFIRM = 4,      // change / confirm the boundary
    GUARD_PAINT = 5,        // v57 style: paint area with a brush, change the floor with the stick
};

extern std::mutex g_001cf090;
extern int   g_001cf0b8;             // GuardMode
// nativeGuardLook(float[17]) @0013dd64 fills the next block: [0] style, [1..4], [5..16]
extern int   g_001cf0bc;             // style: 1 = Rift (LEFT OUT in the port), 4 = no wall, > 4 = wall wave
extern float g_001cf0c0;             // cell size of the wall grid
extern float g_001cf0c4;             // line thickness
extern float g_001cf0c8;             // arm length of a cross
extern float g_001cf0cc;             // wall height
extern float g_001cf0d0;             // sensitivity factor, nativeGuardDo(5, v)
extern float g_001cf0d4;             // fixed warning distance, nativeGuardDo(6, v); <= 0 = automatic
extern float g_001cf0d8[12];         // 4 RGB colours: finished line x2, line being drawn x2
extern std::vector<Vec2> g_001cf108; // boundary polygon (x, z), boundary space  (108/110/118)
extern std::vector<Vec2> g_001cf120; // stroke being drawn                       (120/128/130)
extern bool  g_001cf138;             // stationary boundary (circle)
extern uint8_t g_001cf139;           // cleared when the stick moves the floor; no reader found (UNSURE)
extern bool  g_001cf13a;             // always show the wall, nativeGuardDo(7, v)
extern bool  g_001cf13b;             // recentered: move the stationary circle (set by 00148310, part 1)
extern int   g_001cf13c;             // show the line at the feet: 0 off, 1 when looking down, 2 always; nativeGuardDo(8, v)
extern float g_001cf140;             // smoothed strength of that line (0 .. 0.7)
extern float g_001cf144;             // floor height in boundary space
extern int   g_001cf148;             // revision, raised on every change
extern int   g_001cf14c;             // revision of the uploaded mesh
extern std::vector<uint8_t> g_001cf150; // 240 x 240 paint grid                  (150/158/160)
extern float g_001cf168, g_001cf16c; // grid origin x, z
extern Vec2  g_001cf170;             // last brush point
extern bool  g_001cf178;             // head is outside the boundary
extern bool  g_001cf179;             // a stroke is active
extern bool  g_001cf17a;             // copy of it for nativeGuardState
extern bool  g_001cf17b;             // the pointer hits the floor
extern uint8_t g_001cf17c;           // head pose valid
extern float g_001cf180;             // wave radius / reveal, 0 .. 2.6
extern float g_001cf184;             // smoothed wall strength 0 .. 1
extern float g_001cf188;             // head distance to the boundary (9 = unknown, negative = outside)
extern float g_001cf18c;             // smallest hand distance
extern float g_001cf190[3];          // last distances: head, left, right (9 = invalid)
extern Vec2  g_001cf19c;             // pointer position on the floor (x, z)
extern Vec3  g_001cf1a4[3];          // head, left hand, right hand in boundary space
extern bool  g_001cf1c8[3];          // valid flags of them
extern Vec3  g_001cf1cc;             // boundary origin in stage space
extern float g_001cf1d8;             // boundary yaw
extern GLuint g_001cf1dc;            // program   (built in 0015fa44, part 1)
extern GLuint g_001cf1e0, g_001cf1e4;// VAO, VBO: vec3 position, vec3 (along, across, kind), stride 0x18
extern int   g_001cf1e8, g_001cf1ec, g_001cf1f0; // vertex counts: line, wall, floor + cursor
extern int   g_001cf1f4;             // VBO capacity in vertices
extern double g_001cf1f8;            // time in seconds

// Functions of other parts
std::vector<Vec2> fn_00182fac(const std::vector<Vec2>& p); // simplify: Douglas-Peucker 0.015 m, drops points
                                                           // closer than 0.02 m, removes self-crossings; < 3 points -> empty
std::vector<Vec2> fn_0013d3a4(float x, float z, float r);  // circle with 48 points
