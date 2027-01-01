// Copies the game's picture into a smaller texture for recording (OpenGL ES).
#include <algorithm>
#include <cstring>

#include "globals.h"
#include <GLES2/gl2.h>
#include <GLES2/gl2ext.h>
#include "warp_capture_shaders.h"

// 00158128
// Makes the two programs and their objects. Tried once; true when the framebuffer exists.
bool fn_00158128_initCaptureGl() {
    CaptureGl& g = captureGl();
    if (g.tried) return g.fbo != 0;
    g.tried = true;
    g.program = fn_0015bcf0_linkProgram(kCaptureVertex_00112c65, kCaptureFragment2D_00111c65);
    g.programArray = fn_0015bcf0_linkProgram(kCaptureVertex_00112c65, kCaptureFragmentArray_0010e54c);
    if (!g.programArray || !g.program) return false;
    g.uRect = glGetUniformLocation(g.program, "uRect");
    g.uTex = glGetUniformLocation(g.program, "uTex");
    g.uRectArray = glGetUniformLocation(g.programArray, "uRect");
    g.uTexArray = glGetUniformLocation(g.programArray, "uTex");
    g.uLayer = glGetUniformLocation(g.programArray, "uLay");
    glGenSamplers(1, &g.sampler);
    glSamplerParameteri(g.sampler, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
    glSamplerParameteri(g.sampler, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    glSamplerParameteri(g.sampler, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
    glSamplerParameteri(g.sampler, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
    const char* extensions = reinterpret_cast<const char*>(glGetString(GL_EXTENSIONS));
    g.skipDecode = extensions && strstr(extensions, "GL_EXT_texture_sRGB_decode");
    if (g.skipDecode) glSamplerParameteri(g.sampler, GL_TEXTURE_SRGB_DECODE_EXT, GL_SKIP_DECODE_EXT);
    g.uEncode = glGetUniformLocation(g.program, "uEnc");
    g.uEncodeArray = glGetUniformLocation(g.programArray, "uEnc");
    glGenFramebuffers(1, &g.fbo);
    glGenVertexArrays(1, &g.vao);
    glGenBuffers(2, g.pixelBuffers);
    return g.fbo != 0;
}

// 00158334
// Lambda: draws the view into `target`, cut to the shape w : h around its middle.
// An sRGB picture is either read without decoding (sampler) or encoded again in the shader.
// Framebuffer, viewport, program, vertex array and texture stay changed; the caller restores them.
// Ghidra shows the float arguments of glUniform in the wrong places; the order is from the disassembly.
void fn_00158334_drawGamePicture(const GlBlitRefs* r, GLuint target, int w, int h) {
    const CaptureGl& g = captureGl();
    const float viewW = *r->w, viewH = *r->h;
    const float aspect = viewW * static_cast<float>(*r->texW) / fmaxf(viewH * static_cast<float>(*r->texH), 1.0f);
    const float wanted = static_cast<float>(w) / static_cast<float>(h);
    float x = *r->x, y = *r->y, cutW = viewW, cutH = viewH;
    if (aspect > wanted) {
        cutW = viewW * (wanted / aspect);
        x += (viewW - cutW) * 0.5f;
    } else {
        cutH = viewH * (aspect / wanted);
        y += (viewH - cutH) * 0.5f;
    }
    glBindFramebuffer(GL_FRAMEBUFFER, g.fbo);
    glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, target, 0);
    glViewport(0, 0, w, h);
    glActiveTexture(GL_TEXTURE0);
    GLint encode;
    if (!*r->isArray) {
        glUseProgram(g.program);
        glBindTexture(GL_TEXTURE_2D, *r->texture);
        glUniform1i(g.uTex, 0);
        glUniform4f(g.uRect, x, y, cutW, cutH);
        encode = g.uEncode;
    } else {
        glUseProgram(g.programArray);
        glBindTexture(GL_TEXTURE_2D_ARRAY, *r->texture);
        glUniform1i(g.uTexArray, 0);
        glUniform4f(g.uRectArray, x, y, cutW, cutH);
        glUniform1f(g.uLayer, static_cast<float>(r->subImage->imageArrayIndex));
        encode = g.uEncodeArray;
    }
    glUniform1f(encode, !g.skipDecode && *r->srgb ? 1.0f : 0.0f);
    glBindVertexArray(g.vao);  // no attributes: the corners come from gl_VertexID
    glBindSampler(0, g.sampler);
    glDrawArrays(GL_TRIANGLES, 0, 3);
    glBindSampler(0, *r->sampler);

    const float u = (x - *r->x) / *r->w, v = (y - *r->y) / *r->h;
    r->crop[0] = u;
    r->crop[1] = v;
    r->crop[2] = u + cutW / *r->w;
    r->crop[3] = v + cutH / *r->h;
}

// 00157284
// Lambda: the same cut in whole pixels, for Vulkan.
void fn_00157284_cropPixels(const PixelCropRefs* r, uint32_t w, uint32_t h, int* x0, int* y0, int* x1, int* y1) {
    const float wanted = static_cast<float>(w) / static_cast<float>(h);
    int cutW = *r->w, cutH = *r->h;
    if (static_cast<float>(*r->w) / fmaxf(static_cast<float>(*r->h), 1.0f) > wanted)
        cutW = std::max(static_cast<int>(lroundf(wanted * static_cast<float>(*r->h))), 1);
    else
        cutH = std::max(static_cast<int>(lroundf(static_cast<float>(*r->w) / wanted)), 1);
    *x0 = std::max(*r->x + (*r->w - cutW) / 2, 0);
    *y0 = std::max(*r->y + (*r->h - cutH) / 2, 0);
    *x1 = std::min(*x0 + cutW, *r->texW);
    *y1 = std::min(*y0 + cutH, *r->texH);
}
