// Meta style avatar of the home mirror and the avatar editor: shared declarations.
#pragma once
#include "part2_common.h"

struct AvatarJoint {            // 0x7c bytes, straight from the .av3 file
    int parent;                 // +0x00  -1 = root
    Vec3 localPos;              // +0x04
    Quat localRot;              // +0x10
    Vec3 bindPos;               // +0x20  model space
    Quat bindRot;               // +0x2c  model space
    float inverseBind[16];      // +0x3c  column major
};

struct MetaAvatar {             // g_001cea28, 0x100 bytes
    int id;                     // +0x00  g_001cea28, -1 = none
    GLuint vao, vbo;            // +0x04, +0x08
    GLuint ibo1, ibo0;          // +0x0c, +0x10  g_001cea34, g_001cea38
    GLuint ubo;                 // +0x14  g_001cea3c, 0x2400 bytes = 144 matrices
    GLuint baseTex, normTex, ormTex;   // +0x18..+0x20  g_001cea40..48
    int vertexCount;            // +0x24
    int indexCount1, indexCount0;      // +0x28, +0x2c  g_001cea50, g_001cea54 (log: v1, v0)
    int jointCount;             // +0x30  g_001cea58
    Vec3 posMin, posSpan;       // +0x34, +0x40  g_001cea5c, g_001cea68 (unpack of the 16-bit positions)
    std::vector<AvatarJoint> joints;   // +0x50  g_001cea78
    std::vector<Vec3> worldPos;        // +0x68  g_001cea90
    std::vector<Quat> worldRot;        // +0x80
    std::vector<Vec3> scale;           // +0x98
    std::vector<float> matrices;       // +0xb0  144 x 16 floats
    float bodyYaw;              // +0xc8
    uint8_t bodyYawValid;       // +0xcc
    float blink;                // +0xd0  g_001ceaf8, 0 .. 1
    double nextBlink;           // +0xd8
    float skinLum, hairLum, outfitLum; // +0xe0  g_001ceb08..
    Vec3 introPos;              // +0xec  g_001ceb14, only 00172070
    float introYaw, introTime;  // +0xf8, +0xfc
};
extern MetaAvatar g_001cea28;

extern GLuint g_001ce0fc;       // avatar program
extern float g_001c0cd4;        // frame()[0x1d] avatar id 0..31
extern float g_001c0cf0;        // frame()[0x24] avatar width factor
extern float g_001c0cd0;        // frame()[0x1c] mirror picture mode, 2 = avatar editor with its own backdrop
extern float g_001c0cd8;        // frame()[0x1e] turn of the avatar in the editor, degrees

bool fn_00171634(MetaAvatar* a, unsigned id);                                            // load
void fn_00172cc0(Vec3 headPos, Quat headRot, float dt, double time, MetaAvatar* a);      // pose
void fn_0017918c(Vec3 eye, const float* viewProj, unsigned level0);                      // draw
void fn_00161ae4(unsigned type);                                                         // load controller model
void fn_0017a184(Vec3 eye, float alpha, const float* viewProj);                          // draw both controllers

// Part 3
void fn_00186c3c(Vec3 p, Quat q, MetaAvatar* a, int joint);    // set a joint and recompute its descendants
void fn_001854b0(Vec3 forward, Vec3 right, MetaAvatar* a, int side, bool handValid, const Vec3* pos26, const Quat* rot26);
void fn_00182cf0(const void* hand, int side, Vec3* pos, Quat* rot);   // drawn pose of a controller
