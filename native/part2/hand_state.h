// Tracked hands and hand models: shared declarations.
#pragma once
#include "panels.h"

// One hand, 0x12c0 bytes, array g_001c30f8[2] (0 left, 1 right).
struct HandModel {
    XrHandTrackerEXT tracker;   // +0x0000
    GLuint vao, vbo, ebo;       // +0x0008
    int    indexCount;          // +0x0014
    float  inverseBind[26][16]; // +0x0018  column major
    float  skin[26][16];        // +0x0698  joint * inverseBind, updated by 001654e8
    Vec3   jointPos[26];        // +0x0d18  tracked joints, stage space (XrHandJointEXT order)
    Quat   jointRot[26];        // +0x0e50
    Vec3   fileVecA[26];        // +0x0ff0  from hand_mesh.bin (UNSURE: bind positions; not read by any function of part 2)
    Vec3   fileVecB[26];        // +0x1128  from hand_mesh.bin (UNSURE: second vector per joint)
    Vec3   headerA;             // +0x1260  copy of cuff.xyz from hand_mesh.bin
    Vec3   headerB;             // +0x126c  from hand_mesh.bin (UNSURE: meaning)
    bool   realMesh;            // +0x1278  hand_mesh.bin was used
    bool   loaded;              // +0x1279
    bool   tracked;             // +0x127a  joints valid in this frame
    bool   aimValid;            // +0x127b  XR_FB_hand_tracking_aim state valid
    bool   indexPinching;       // +0x127c
    bool   menuPressed;         // +0x127d  menu gesture
    bool   fromController;      // +0x127e  the joints come from a held controller (data source CONTROLLER)
    bool   hasDataSource;       // +0x127f  the tracker was created with XR_EXT_hand_tracking_data_source
    Vec4   cuff;                // +0x1280  plane uniform of the hand shader (wrist fade), (0,0,-1,0.03) for the fallback hand
    Vec3   pinchPoint;          // +0x1290  middle between thumb tip and index tip
    float  pinchStrength;       // +0x129c  0 .. 1
    Vec3   aimPos;              // +0x12a0
    Quat   aimRot;              // +0x12ac
    uint8_t pad12bc[4];
};
static_assert(sizeof(HandModel) == 0x12c0, "HandModel");
extern HandModel g_001c30f8[2];

extern bool g_001cdf05;         // hand tracking works (trackers exist)
extern bool g_001cdf06;         // the pose library for hands on controllers is loaded
struct HandPoseJoint { Vec3 p; Quat q; };                    // 0x1c bytes
extern HandPoseJoint g_001c5678[2][24][26];                  // pose library per side, stride 0x4440 / 0x2d8
extern HandPoseJoint g_001cffd0[2][26];                      // current hand pose on the controller, controller space
extern bool g_001cdf80[2];                                   // g_001cffd0 is valid
extern uint8_t g_001c0610[2][0xb8];                          // controllers, see Controller in part1_common.h

struct MappedAsset { uint8_t storage[0x28]; const void* data; size_t size; };   // storage: file mapping or a buffer with the decoded asset
bool fn_0013a870_mapAsset(MappedAsset* out, const char* name);                 // part 1; the callers release it at the end
