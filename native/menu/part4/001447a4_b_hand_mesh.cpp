// fn_001447a4, stage b: the mesh of one hand, from the runtime or made of tubes.
#include <cmath>
#include "hands_layer.h"

static void uploadMesh(HandMesh& m, const void* vertices, size_t vertexBytes, const void* indices, size_t indexBytes) {
    glGenVertexArrays(1, &m.vao);
    glBindVertexArray(m.vao);
    glGenBuffers(1, &m.vbo);
    glBindBuffer(GL_ARRAY_BUFFER, m.vbo);
    glBufferData(GL_ARRAY_BUFFER, vertexBytes, vertices, GL_STATIC_DRAW);
    glEnableVertexAttribArray(0);
    glVertexAttribPointer(0, 3, GL_FLOAT, GL_FALSE, sizeof(HandVertex), (void*)0x00);
    glEnableVertexAttribArray(1);
    glVertexAttribPointer(1, 3, GL_FLOAT, GL_FALSE, sizeof(HandVertex), (void*)0x0c);
    glEnableVertexAttribArray(2);
    glVertexAttribPointer(2, 4, GL_FLOAT, GL_FALSE, sizeof(HandVertex), (void*)0x18);
    glEnableVertexAttribArray(3);
    glVertexAttribPointer(3, 4, GL_FLOAT, GL_FALSE, sizeof(HandVertex), (void*)0x28);
    glGenBuffers(1, &m.ibo);
    glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, m.ibo);
    glBufferData(GL_ELEMENT_ARRAY_BUFFER, indexBytes, indices, GL_STATIC_DRAW);
    glBindVertexArray(0);
    m.indexCount = (int)(indexBytes / 2);
    m.loaded = true;
}

// 0014845c .. 00148b10
static void runtimeMesh(PFN_xrGetHandMeshFB getMesh, int hand) {
    HandMesh& m = g_0018f9d8[hand];
    XrHandTrackingMeshFB f = {XR_TYPE_HAND_TRACKING_MESH_FB};
    if (getMesh(g_00190720[hand], &f) < 0 || f.vertexCountOutput == 0 || f.indexCountOutput == 0) return;
    const uint32_t joints = f.jointCountOutput, count = f.vertexCountOutput, indexCount = f.indexCountOutput;
    std::vector<XrPosef> bind(joints);
    std::vector<float> radii(joints);
    std::vector<XrHandJointEXT> parents(joints);
    std::vector<XrVector3f> positions(count), normals(count);
    std::vector<XrVector2f> uvs(count);
    std::vector<XrVector4sFB> blendIndices(count);
    std::vector<XrVector4f> blendWeights(count);
    std::vector<int16_t> indices(indexCount);
    f.jointCapacityInput = joints;
    f.jointBindPoses = bind.data();
    f.jointRadii = radii.data();
    f.jointParents = parents.data();
    f.vertexCapacityInput = count;
    f.vertexPositions = positions.data();
    f.vertexNormals = normals.data();
    f.vertexUVs = uvs.data();
    f.vertexBlendIndices = blendIndices.data();
    f.vertexBlendWeights = blendWeights.data();
    f.indexCapacityInput = indexCount;
    f.indices = indices.data();
    if (getMesh(g_00190720[hand], &f) < 0) return;

    if (joints >= 2) {                                  // fade out 4 cm behind the wrist, seen from the palm
        const Vec3 wrist = vec(bind[1].position), d = vec(bind[0].position) - wrist;
        const float n = length(d);
        if (n > 0.0001f) {
            const Vec3 a = d * (1.0f / n);
            m.fade[0] = a.x;
            m.fade[1] = a.y;
            m.fade[2] = a.z;
            m.fade[3] = dot(a, wrist) - 0.04f;
        }
    }
    for (uint32_t j = 0; j < joints && j < 26; ++j)
        m.inverseBind[j] = inversePose(quat(bind[j].orientation), vec(bind[j].position));

    std::vector<HandVertex> out(count);
    for (uint32_t i = 0; i < count; ++i) {
        const XrVector4sFB& b = blendIndices[i];
        const XrVector4f& w = blendWeights[i];
        out[i] = {vec(positions[i]), vec(normals[i]), {(float)b.x, (float)b.y, (float)b.z, (float)b.w},
                  {w.x, w.y, w.z, w.w}};
    }
    uploadMesh(m, out.data(), out.size() * sizeof(HandVertex), indices.data(), indexCount * 2);
    LOGI("Loaded real Quest hand mesh %d (%u verts)", hand, count);
}

// 00148b14 .. 001492e0: a hand of 22 tubes. Joint numbers are those of XR_EXT_hand_tracking.
static void tubeMesh(int hand) {
    HandMesh& m = g_0018f9d8[hand];
    const float s = hand == 0 ? -1.0f : 1.0f;
    const float ix = s * -0.024f, mx = s * -0.006f, rx = s * 0.012f, lx = s * 0.029f;
    const Vec3 joints[26] = {
        {0, 0, -0.045f}, {0, 0, 0},                                                     // palm, wrist
        {s * -0.022f, -0.008f, -0.015f}, {s * -0.036f, -0.012f, -0.042f},               // thumb
        {s * -0.046f, -0.014f, -0.068f}, {s * -0.054f, -0.015f, -0.09f},
        {ix * 0.72f, 0.002f, -0.032f}, {ix, 0, -0.078f}, {ix, 0, -0.11848f}, {ix, 0, -0.14608f}, {ix, 0, -0.17f},
        {mx * 0.72f, 0.002f, -0.032f}, {mx, 0, -0.078f}, {mx, 0, -0.122f}, {mx, 0, -0.152f}, {mx, 0, -0.178f},
        {rx * 0.72f, 0.002f, -0.032f}, {rx, 0, -0.078f}, {rx, 0, -0.11848f}, {rx, 0, -0.14608f}, {rx, 0, -0.17f},
        {lx * 0.72f, 0.002f, -0.032f}, {lx, 0, -0.078f}, {lx, 0, -0.111f}, {lx, 0, -0.1335f}, {lx, 0, -0.153f},
    };
    for (int j = 0; j < 26; ++j) m.inverseBind[j] = translation(-joints[j].x, -joints[j].y, -joints[j].z);
    m.fade[0] = 0;
    m.fade[1] = 0;
    m.fade[2] = -1.0f;
    m.fade[3] = 0.03f;

    std::vector<float> vertices;
    std::vector<uint16_t> indices;
    HandMeshBuilder b = {joints, &vertices, &indices};
    fn_0015d81c_addTube(0.028f, 0.036f, 0.42f, &b, 1, 0);                               // palm
    fn_0015d81c_addTube(0.034f, 0.032f, 0.38f, &b, 0, 11);
    fn_0015d81c_addTube(0.015f, 0.014f, 1.0f, &b, 1, 2);                                // thumb
    fn_0015d81c_addTube(0.013f, 0.011f, 1.0f, &b, 2, 3);
    fn_0015d81c_addTube(0.011f, 0.0095f, 1.0f, &b, 3, 4);
    fn_0015d81c_addTube(0.0095f, 0.0075f, 1.0f, &b, 4, 5);
    for (int finger = 0; finger < 4; ++finger) {                                        // 16 calls in the binary
        static const float wide[5] = {0.01265f, 0.011f, 0.00946f, 0.00814f, 0.00682f};
        static const float little[5] = {0.010925f, 0.0095f, 0.00817f, 0.00703f, 0.00589f};
        const float* r = finger == 3 ? little : wide;
        for (int k = 0; k < 4; ++k)
            fn_0015d81c_addTube(r[k], r[k + 1], 1.0f, &b, 6 + finger * 5 + k, 7 + finger * 5 + k);
    }
    uploadMesh(m, vertices.data(), vertices.size() * 4, indices.data(), indices.size() * 2);
}

void stageHandMesh(PFN_xrGetHandMeshFB getMesh, int hand) {
    if (g_00190720[hand] && getMesh) {
        runtimeMesh(getMesh, hand);
        if (g_0018f9d8[hand].loaded) return;
    }
    tubeMesh(hand);
}
