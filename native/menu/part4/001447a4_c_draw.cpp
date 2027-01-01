// fn_001447a4, stage c: controllers, hands, ray and cursor of one eye.
#include <cmath>
#include "hands_layer.h"

static bool controllerSeen(const ControllerInput& c) { return !c.isBareHand && (c.aimValid || c.gripValid); }

// 00145c28 .. 0014613c
void stageControllers(float alpha, const Mat4& vp, Vec3 eye) {
    if (!(alpha > 0.01f) || !g_0018f900) return;
    const uint32_t model = g_0018f904;
    const ControllerUniforms& u = g_0018f818;
    glUseProgram(g_0018f80c);
    glUniformMatrix4fv(u.vp, 1, GL_FALSE, vp.m);
    glUniform3f(u.eye, eye.x, eye.y, eye.z);
    if (model == 0 || model == 2) {
        glUniform3f(u.tint, 1.0f, 0.992f, 0.96f);
        glUniform2f(u.mat, 0.16f, 0.12f);
    } else if (model == 3) {
        glUniform3f(u.tint, 1.0f, 1.0f, 1.0f);
        glUniform2f(u.mat, 0.08f, 0.08f);
    } else if (model == 5) {
        glUniform3f(u.tint, 0.96f, 0.96f, 0.98f);
        glUniform2f(u.mat, 0.14f, 0.1f);
    } else {
        glUniform3f(u.tint, 1.0f, 1.0f, 1.0f);
        glUniform2f(u.mat, 0.04f, 0.04f);
    }
    glUniform1i(u.tex, 0);
    glUniform1f(u.alpha, alpha);
    glActiveTexture(GL_TEXTURE0);
    glDisable(GL_BLEND);
    for (int h = 0; h < 2; ++h) {
        const ControllerInput& c = g_0019a610[h];
        if (!controllerSeen(c)) continue;
        const float side = h == 0 ? -1.0f : 1.0f;
        const Mat4 world = fn_0015e550_controllerMatrix(&c, h);
        glUniformMatrix4fv(u.model, 1, GL_FALSE, world.m);
        glBindTexture(GL_TEXTURE_2D, g_0018f9d0[h]);
        const Vec3* pivot = g_0018f928[h];
        const float stick = model == 5 ? -6.0f : -20.0f;
        const Mat4 part[7] = {
            translation(0, 0, 0),                                                       // body
            translation(0, c.button1 * -0.0016f, 0),
            translation(0, c.button2 * -0.0016f, 0),
            translation(0, c.menu * -0.0016f, 0),
            fn_0015e908_aboutPivot(pivot[4], mul(aboutZ(c.stickX * stick), aboutX(c.stickY * stick)),
                                   {0, c.stickClick * -0.001f, 0}),
            fn_0015e908_aboutPivot(pivot[5], aboutX(c.trigger * -26.0f), {0, c.trigger * 0.0014f, c.trigger * 0.0024f}),
            fn_0015e908_aboutPivot(pivot[6], aboutY(side * c.squeeze * 10.0f), {side * 0.0024f * c.squeeze, 0, 0}),
        };
        glUniformMatrix4fv(u.part, 7, GL_FALSE, part[0].m);
        glBindVertexArray(g_0018f908[h].vao);
        glDrawElements(GL_TRIANGLES, g_0018f908[h].indexCount, GL_UNSIGNED_SHORT, nullptr);
    }
}

// 00146140 .. 00146fe4
void stageHands(float alpha, const Mat4& vp, Vec3 eye) {
    const bool anyHand = g_00191438[0] || g_00191438[1] || g_0019a610[0].isBareHand || g_0019a610[1].isBareHand;
    if (!(alpha > 0.01f)) return;
    const bool blue = blueStyle();
    if (blue && !anyHand) return;
    const HandUniforms& u = g_0018f848;
    glUseProgram(g_0018f814);
    glUniformMatrix4fv(u.vp, 1, GL_FALSE, vp.m);
    glUniform3f(u.eye, eye.x, eye.y, eye.z);
    glUniform1f(u.alpha, alpha);
    if (blue) {
        glUniform3f(u.colorTop, 0.14f, 0.56f, 0.96f);
        glUniform3f(u.colorBottom, 0.04f, 0.22f, 0.55f);
        glUniform1f(u.opacity, 0.42f);
        glUniform4f(u.outline, 0.45f, 0.85f, 1.0f, 0.65f);
    } else {
        glUniform3f(u.colorTop, 0.16f, 0.18f, 0.22f);
        glUniform3f(u.colorBottom, 0.07f, 0.08f, 0.1f);
        glUniform1f(u.opacity, 0.34f);
        glUniform4f(u.outline, 0.78f, 0.85f, 0.96f, 0.46f);
    }
    glEnable(GL_BLEND);
    glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
    glEnable(GL_CULL_FACE);
    for (int h = 0; h < 2; ++h) {
        const HandMesh& m = g_0018f9d8[h];
        if (!m.loaded) continue;
        const ControllerInput& c = g_0019a610[h];
        const bool tracked = !controllerSeen(c) && g_00191438[h];
        const bool onController = !blue && !tracked && g_0019a26c && g_0019a26d[h] && (c.aimValid || c.gripValid);
        Mat4 joints[26];
        if (onController) {                             // a hand around the drawn controller
            const Mat4 world = fn_0015e550_controllerMatrix(&c, h);
            for (int j = 0; j < 26; ++j)
                joints[j] = mul(mul(world, poseMatrix(g_00199cbc[h][j].q, g_00199cbc[h][j].p)), m.inverseBind[j]);
        } else if (tracked) {
            memcpy(joints, g_00190738[h], sizeof(joints));
        } else {
            continue;
        }
        glUniformMatrix4fv(u.joints, 26, GL_FALSE, joints[0].m);
        glUniform4f(u.fade, m.fade[0], m.fade[1], m.fade[2], m.fade[3]);
        glUniform4f(u.pinch, 0, 0, 0, 0);               // the shader does not use it
        glBindVertexArray(m.vao);
        auto draw = [&] { glDrawElements(GL_TRIANGLES, m.indexCount, GL_UNSIGNED_SHORT, nullptr); };
        glUniform1f(u.inflate, 0.0f);                   // depth only, so that the hand does not shine through itself
        glCullFace(GL_BACK);
        glColorMask(0, 0, 0, 0);
        glDepthMask(1);
        draw();
        glColorMask(1, 1, 1, 1);                        // the hand
        glDepthMask(0);
        glUniform1i(u.pass, 0);
        draw();
        glUniform1i(u.pass, 1);                         // outline: the inside of a hand that is 2.2 mm thicker
        glUniform1f(u.inflate, 0.0022f);
        glCullFace(GL_FRONT);
        draw();
        glCullFace(GL_BACK);
    }
    glDisable(GL_CULL_FACE);
    glDepthMask(1);
}

static Vec3 unit(Vec3 v, float least, Vec3 otherwise) {
    const float n = length(v);
    return n > least ? v * (1.0f / n) : otherwise;
}

// 00146ff4 .. 001478d4
void stagePointer(float alpha, const Mat4& vp, Vec3 eye) {
    const Pointer& p = g_0019b710;
    if (!(alpha > 0.01f) || !p.visible) return;
    const int mode = g_0019a798;
    const bool blue = blueStyle(), pressed = p.pressed;
    glUseProgram(g_0018f810);
    glUniformMatrix4fv(g_0018f838.vp, 1, GL_FALSE, vp.m);
    glUniformMatrix4fv(g_0018f838.model, 1, GL_FALSE, translation(0, 0, 0).m);
    glUniform1f(g_0018f838.alpha, alpha);
    glEnable(GL_BLEND);
    glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
    glDepthMask(0);

    // The ray: a flat strip that turns its side to the eye. It ends long before a far target.
    const float distance = length(p.end - p.start);
    const Vec3 dir = unit(p.end - p.start, 0.0001f, {0, 0, -1.0f});
    const Vec3 side = unit(cross(dir, eye - p.start), 1e-6f, {0, 1.0f, 0});
    float reach = mode == 6 ? (p.hit ? 2.2f : 0.72f) : mode == 5 ? (p.hit ? 1.8f : 0.6f) : (p.hit ? 0.36f : 0.28f);
    if (p.hit && distance <= reach) reach = distance;
    reach = fmaxf(reach, 0.03f);
    const float farAlpha = p.hit && blue ? 0.52f : 0.0f;
    const float nearAlpha = mode == 6 ? 0.78f : 0.62f;
    const float nearHalf = mode == 6 ? 0.00055f : mode == 5 ? 0.00072f : 0.00095f;
    const float farHalf = mode == 6 ? 0.00068f : mode == 5 ? 0.00088f : 0.0015f;
    const float r = mode == 6 ? (pressed ? 0.55f : 0.22f) : mode == 5 ? (pressed ? 0.35f : 0.55f) : (pressed ? 0.19f : 1.0f);
    const float g = mode == 6 ? (pressed ? 0.9f : 0.74f) : mode == 5 ? (pressed ? 0.78f : 0.85f) : (pressed ? 0.49f : 1.0f);
    const float b = pressed && !blue ? 0.95f : 1.0f;
    const Vec3 from = p.start - dir * 0.008f, to = p.start + dir * reach;
    auto vertex = [&](Vec3 at, float a) { return LineVertex{at, 0, 0, r, g, b, a}; };
    const LineVertex v0 = vertex(from - side * nearHalf, nearAlpha), v1 = vertex(from + side * nearHalf, nearAlpha),
                     v2 = vertex(to + side * farHalf, farAlpha), v5 = vertex(to - side * farHalf, farAlpha);
    const LineVertex ray[6] = {v0, v1, v2, v0, v2, v5};
    static_assert(sizeof(ray) == 0xd8, "size passed to glBufferSubData");
    glUniform1i(g_0018f838.mode, 0);
    glBindVertexArray(g_0018f878);
    glBindBuffer(GL_ARRAY_BUFFER, g_0018f87c);
    glBufferSubData(GL_ARRAY_BUFFER, 0, sizeof(ray), ray);
    glDrawArrays(GL_TRIANGLES, 0, 6);

    // The cursor: a disc (mode 1: a ring that fills) in front of the panel, always about as large to the eye.
    if (p.cursorAlpha > 0.01f) {
        const bool ring = mode == 1;
        const Vec3 n = unit(eye - p.cursor, 1e-6f, {0, 1.0f, 0});
        const Vec3 right = unit({n.z, 0, -n.x}, 1e-6f, {0, 1.0f, 0}), up = cross(n, right);
        const float pull = fmaxf(fminf((p.trigger - 0.03f) / 0.55f, 1.0f), 0.0f);
        const float base = ring ? 0.0076f : mode == 6 ? 0.0036f : mode == 5 ? 0.0046f : 0.0034f;
        const float radius = (pull * (ring ? -0.1f : -0.17f) + 1.0f) * base * clampf(length(p.cursor - eye), 0.55f, 4.5f);
        const Vec3 centre = p.cursor + n * 0.006f;
        const float cr = ring ? pull : mode == 6 ? 0.36f : 1.0f;                        // the ring shader reads `pull` here
        const float cg = mode == 6 ? 0.84f : 1.0f;
        const float ca = p.cursorAlpha * (pull * -0.1f + 0.95f);
        auto corner = [&](float x, float y) {
            return LineVertex{centre + right * (x * radius) + up * (y * radius), x, y, cr, cg, 1.0f, ca};
        };
        const LineVertex disc[6] = {corner(-1, -1), corner(1, -1), corner(1, 1), corner(-1, -1), corner(1, 1), corner(-1, 1)};
        glUniform1i(g_0018f838.mode, ring ? 2 : 1);
        glBufferSubData(GL_ARRAY_BUFFER, 0, sizeof(disc), disc);
        glDrawArrays(GL_TRIANGLES, 0, 6);
    }
    glDepthMask(1);
}
