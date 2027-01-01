// "Still" of a paused VR game, drawing for one eye: surroundings from the cube map, then the sharp picture on top.
// The uploads are in 0016ce70_still_update.cpp.
#include "part2_common.h"
#include "part2_shaders.h"

extern bool   g_001cf070;                       // a still is ready
extern bool   g_001cf084;                       // it is anchored
extern Quat   g_001cf074;                       // heading it is anchored to
extern float  g_001cf088;                       // fade-in 0 .. 1
extern float  g_001cef88[22];                   // two eyes x 11 floats; floats 4..7 of an eye = its orientation in the game
extern int    g_001cf068[2];                    // index counts
extern GLuint g_001cf034, g_001cf040[2];        // picture, VAO per eye (shared index buffer, left eye first)
extern GLuint g_001cf03c;                       // picture program
extern GLint  g_001cf058, g_001cf05c, g_001cf060;   // uVP uTex uDim
extern GLuint g_001ce9e4, g_001ce9d8;           // surroundings program, empty VAO
extern GLuint g_001ce9c8[2];                    // cube map per eye
extern bool   g_001ce9ec;                       // surroundings are complete
extern float  g_001ce9f0;                       // their fade-in
extern Quat   g_001ce9f4;                       // their heading
GLuint fn_0015f970_linkProgram(const char* vs, const char* fs);

// @00179ad0  Brightness is 80 % of the game picture. Both parts turn with the head but do not move with it.
void fn_00179ad0(unsigned eye, const XrView* view) {
    if (!g_001cf070 || !g_001cf084 || g_001cf068[eye] == 0) return;
    if (g_001cf03c == 0) {
        g_001cf03c = fn_0015f970_linkProgram(kStillVS, kStillFS);
        g_001cf058 = glGetUniformLocation(g_001cf03c, "uVP");
        g_001cf05c = glGetUniformLocation(g_001cf03c, "uTex");
        g_001cf060 = glGetUniformLocation(g_001cf03c, "uDim");
    }
    Quat look, inGame;
    memcpy(&look, &view->pose.orientation, sizeof look);
    memcpy(&inGame, &g_001cef88[eye * 11 + 4], sizeof inGame);
    const float l = tanf(view->fov.angleLeft), r = tanf(view->fov.angleRight), u = tanf(view->fov.angleUp), d = tanf(view->fov.angleDown);

    // vp = projection (near 0.1, far 200) * inverse of the head turn since the picture was taken
    const Quat q = conj(mul(conj(mul(g_001cf074, inGame)), look));
    const Vec3 c[3] = {rotate(q, {1, 0, 0}), rotate(q, {0, 1, 0}), rotate(q, {0, 0, 1})};
    const float px = 2.0f / (r - l), py = 2.0f / (u - d), ox = (l + r) / (r - l), oy = (u + d) / (u - d);
    float vp[16];
    for (int i = 0; i < 3; ++i) {
        vp[i * 4 + 0] = c[i].x * px + c[i].z * ox;
        vp[i * 4 + 1] = c[i].y * py + c[i].z * oy;
        vp[i * 4 + 2] = c[i].z * -1.0010005f;
        vp[i * 4 + 3] = -c[i].z;
    }
    vp[12] = vp[13] = vp[15] = 0.0f;
    vp[14] = -0.20010005f;

    glDisable(GL_DEPTH_TEST);
    glDepthMask(GL_FALSE);
    glDisable(GL_BLEND);
    glDisable(GL_CULL_FACE);
    glActiveTexture(GL_TEXTURE0);
    if (g_001ce9d8 == 0) glGenVertexArrays(1, &g_001ce9d8);
    if (g_001ce9e4 == 0) g_001ce9e4 = fn_0015f970_linkProgram(kAroundVS, kAroundFS);

    // Surroundings: one triangle over the whole eye; black while they are not complete
    const Quat a = mul(conj(g_001ce9f4), look);
    glUseProgram(g_001ce9e4);
    glUniform1i(glGetUniformLocation(g_001ce9e4, "uTex"), 0);
    glUniform1f(glGetUniformLocation(g_001ce9e4, "uDim"), g_001ce9ec ? g_001ce9f0 * 0.8f * g_001cf088 : 0.0f);
    glUniform4f(glGetUniformLocation(g_001ce9e4, "uTan"), l, r, u, d);
    glUniform4f(glGetUniformLocation(g_001ce9e4, "uQ"), a.x, a.y, a.z, a.w);
    glBindTexture(GL_TEXTURE_CUBE_MAP, g_001ce9ec ? g_001ce9c8[eye] : 0);
    glBindVertexArray(g_001ce9d8);
    glDrawArrays(GL_TRIANGLES, 0, 3);
    glBindTexture(GL_TEXTURE_CUBE_MAP, 0);

    // Picture with separate lens meshes for red, green and blue; soft edge
    glEnable(GL_BLEND);
    glBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
    glUseProgram(g_001cf03c);
    glUniformMatrix4fv(g_001cf058, 1, 0, vp);
    glUniform1i(g_001cf05c, 0);
    glUniform1f(g_001cf060, g_001cf088 * 0.8f);
    glActiveTexture(GL_TEXTURE0);
    glBindTexture(GL_TEXTURE_2D, g_001cf034);
    glBindVertexArray(g_001cf040[eye]);
    glDrawElements(GL_TRIANGLES, g_001cf068[eye], GL_UNSIGNED_INT, (void*)(intptr_t)(eye ? (long)g_001cf068[0] * 4 : 0));
    glBindVertexArray(0);
    glBindTexture(GL_TEXTURE_2D, 0);
    glEnable(GL_DEPTH_TEST);
    glDepthMask(GL_TRUE);
}
