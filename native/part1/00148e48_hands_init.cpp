// Hand tracking start: shader, trackers, hand meshes, hand poses for held controllers.
#include "part1_startup.h"
#include "part1_shaders.h"
extern GLuint g_001ce16c;                             // hand program
extern GLint g_001ce170, g_001ce174, g_001ce178, g_001ce17c, g_001ce180, g_001ce184, g_001ce188, g_001ce18c, g_001ce190,
    g_001ce194, g_001ce198, g_001ce19c, g_001ce1a0, g_001ce1a4, g_001ce1a8, g_001ce1ac;
void fn_00162064();                                   // part 2: pinch arrow program and mesh (pinch_arrow.bin)
bool fn_00163050(HandModel*, int hand);               // part 2: hand mesh of the app, hand_mesh.bin; false when missing
void fn_00163954(HandModel*, int hand);               // part 2: hand built in code, the last way out

static void createHandProgram() {
    GLuint p = g_001ce16c = fn_0015f970_linkProgram(SH_10eb40, SH_120393);
    auto loc = [&](const char* n) { return glGetUniformLocation(p, n); };
    g_001ce170 = loc("uVP"); g_001ce174 = loc("uJ"); g_001ce178 = loc("uEye"); g_001ce17c = loc("uAlpha"); g_001ce180 = loc("uPass");
    g_001ce184 = loc("uInflate"); g_001ce188 = loc("uFade"); g_001ce18c = loc("uPinch"); g_001ce190 = loc("uColorTop");
    g_001ce194 = loc("uColorBottom"); g_001ce198 = loc("uOpacity"); g_001ce19c = loc("uOutline"); g_001ce1a0 = loc("uHandOfs");
    g_001ce1a4 = loc("uClipPlane"); g_001ce1a8 = loc("uRiftBlue") /* LEFT OUT: Rift hands */; g_001ce1ac = loc("uSrgb");
}
static uint8_t* bytes(HandModel& h) { return (uint8_t*)&h; }                    // +1279 has a mesh, +127f data source in use, +1280 fade

// Hand mesh of the runtime. Returns false when it cannot be used.
static bool loadRuntimeMesh(HandModel& h, int hand) {
    XrHandTrackingMeshFB m{XR_TYPE_HAND_TRACKING_MESH_FB};
    if (g_001ce3e0(h.tracker, &m) < 0) return false;
    uint32_t nv = m.vertexCountOutput, ni = m.indexCountOutput, nj = m.jointCountOutput;
    if (!nv || !ni || nv >= 32768 || ni > 0x20000 || nj > 64) return false;
    std::vector<XrPosef> bind(nj); std::vector<float> radii(nj); std::vector<XrHandJointEXT> parents(nj);
    std::vector<XrVector3f> pos(nv), nrm(nv); std::vector<XrVector2f> uv(nv);
    std::vector<XrVector4sFB> bi(nv); std::vector<XrVector4f> bw(nv); std::vector<int16_t> idx(ni);
    m.jointCapacityInput = nj; m.jointBindPoses = bind.data(); m.jointRadii = radii.data(); m.jointParents = parents.data();
    m.vertexCapacityInput = nv; m.vertexPositions = pos.data(); m.vertexNormals = nrm.data(); m.vertexUVs = uv.data();
    m.vertexBlendIndices = bi.data(); m.vertexBlendWeights = bw.data();
    m.indexCapacityInput = ni; m.indices = idx.data();
    if (g_001ce3e0(h.tracker, &m) < 0) return false;
    for (int16_t& i : idx) if (i < 0 || (uint32_t)i >= nv) i = 0;

    if (nj >= 2) {                                                              // palm (0) minus wrist (1): start of the fade at the forearm
        Vec3 a{bind[0].position.x, bind[0].position.y, bind[0].position.z}, w{bind[1].position.x, bind[1].position.y, bind[1].position.z};
        Vec3 d = a - w; float l = length(d);
        if (l > 0.0001f) {
            d = d * (1.0f / l);
            Vec4 fade{d.x, d.y, d.z, dot(d, w) - 0.04f};
            memcpy(bytes(h) + 0x1280, &fade, 16);
        }
    }
    for (uint32_t j = 0; j < nj && j < 26; j++) {                               // inverse bind matrix: R^T, -R^T p
        Quat q = conj({bind[j].orientation.x, bind[j].orientation.y, bind[j].orientation.z, bind[j].orientation.w});
        Vec3 x = rotate(q, {1, 0, 0}), y = rotate(q, {0, 1, 0}), z = rotate(q, {0, 0, 1});
        Vec3 t = rotate(q, {-bind[j].position.x, -bind[j].position.y, -bind[j].position.z});
        h.invBind[j] = {{x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, t.x, t.y, t.z, 1}};
    }
    struct V { XrVector3f p, n; float j[4], w[4]; };                            // 0x38
    std::vector<V> v(nv);
    for (uint32_t i = 0; i < nv; i++) {
        auto c = [](int16_t s) { return (float)(s < 0 ? 0 : (s > 25 ? 25 : s)); };
        v[i] = {pos[i], nrm[i], {c(bi[i].x), c(bi[i].y), c(bi[i].z), c(bi[i].w)}, {bw[i].x, bw[i].y, bw[i].z, bw[i].w}};
    }
    glGenVertexArrays(1, &h.vao); glBindVertexArray(h.vao);
    glGenBuffers(1, &h.vbo); glBindBuffer(GL_ARRAY_BUFFER, h.vbo);
    glBufferData(GL_ARRAY_BUFFER, nv * sizeof(V), v.data(), GL_STATIC_DRAW);
    const int n[4] = {3, 3, 4, 4}; const size_t o[4] = {0, 12, 24, 40};
    for (int i = 0; i < 4; i++) { glEnableVertexAttribArray(i); glVertexAttribPointer(i, n[i], GL_FLOAT, GL_FALSE, 0x38, (void*)o[i]); }
    glGenBuffers(1, &h.ebo); glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, h.ebo);
    glBufferData(GL_ELEMENT_ARRAY_BUFFER, ni * 2, idx.data(), GL_STATIC_DRAW);
    glBindVertexArray(0);
    h.indexCount = ni; bytes(h)[0x1279] = 1;
    LOGI("hand mesh %d: %u joints, %u verts", hand, nj, nv);
    return true;
}

// @00148e48  mesh: XR_FB_hand_tracking_mesh is there
void fn_00148e48_initHandTracking(bool mesh) {
    createHandProgram();
    fn_00162064();
    xrGetInstanceProcAddr(g_001c0438, "xrCreateHandTrackerEXT", (PFN_xrVoidFunction*)&g_001ce3d0);
    xrGetInstanceProcAddr(g_001c0438, "xrLocateHandJointsEXT", (PFN_xrVoidFunction*)&g_001ce3d8);
    if (mesh) xrGetInstanceProcAddr(g_001c0438, "xrGetHandMeshFB", (PFN_xrVoidFunction*)&g_001ce3e0);
    if (g_001ce3d0 && g_001ce3d8)
        for (int i = 0; i < 2; i++) {
            HandModel& h = g_001c30f8[i];
            XrHandTrackingDataSourceEXT source = XR_HAND_TRACKING_DATA_SOURCE_UNOBSTRUCTED_EXT;        // 1: real hands only
            XrHandTrackingDataSourceInfoEXT si{XR_TYPE_HAND_TRACKING_DATA_SOURCE_INFO_EXT};
            si.requestedDataSourceCount = 1; si.requestedDataSources = &source;
            XrHandTrackerCreateInfoEXT ci{XR_TYPE_HAND_TRACKER_CREATE_INFO_EXT};
            ci.hand = i == 0 ? XR_HAND_LEFT_EXT : XR_HAND_RIGHT_EXT;
            if (g_001c046d) ci.next = &si;
            bytes(h)[0x127f] = g_001c046d;
            XrResult r = g_001ce3d0(g_001c0448, &ci, &h.tracker);
            if (r < 0) {                                                        // again without the data source
                bytes(h)[0x127f] = 0; ci.next = nullptr;
                r = g_001ce3d0(g_001c0448, &ci, &h.tracker);
                if (r < 0) continue;
            }
            g_001cdf05 = true;
            if (g_001ce3e0 && loadRuntimeMesh(h, i)) continue;
            if (!fn_00163050(&h, i)) fn_00163954(&h, i);
        }
    for (int i = 0; i < 2; i++) {
        HandModel& h = g_001c30f8[i];
        if (h.tracker && !bytes(h)[0x1279] && !fn_00163050(&h, i)) fn_00163954(&h, i);
    }

    // controllers/hand_poses.bin: "V4H2", 24, then 2 hands x 24 poses x 26 joints x 7 floats
    std::vector<uint8_t> f = fn_0015fd50_loadAsset("controllers/hand_poses.bin");
    uint32_t head[2] = {0, 0};
    if (f.size() >= 8) memcpy(head, f.data(), 8);
    if (f.size() < 0x8888 || head[0] != 0x32483456 || head[1] != 24) { LOGE("hand_poses.bin: wrong version"); return; }
    memcpy(g_001c5678, f.data() + 8, 0x8880);
    g_001cdf06 = true;
}

// @0014a1c0  Phone mode: the app's own hand meshes, poses come from nativePhoneHandLandmarks.
void fn_0014a1c0_initPhoneHands() {
    if (!g_001ce16c) createHandProgram();
    fn_00162064();
    for (int i = 0; i < 2; i++) if (!fn_00163050(&g_001c30f8[i], i)) fn_00163954(&g_001c30f8[i], i);
    g_001cdf05 = true;
}
