// xrEndFrame, stage 00142218..001425f8 (plus 001422d0..0014238c and 001426fc..00142720): OpenGL ES output.
#include "types.h"

void fn_00142218_glShow(const std::vector<EyeLayer>& layers, bool stereo) {
    Session*& session = g_0017c6e0_session;

    // 001422d0: window surface, tried once per window
    if (!g_0017c598_gl.window) {
        if (g_0017c598_gl.windowGeneration == g_0017c908_windowGeneration.load()) return;
        g_0017c598_gl.windowGeneration = g_0017c908_windowGeneration.load();
        EGLint visual = 0;
        eglGetConfigAttrib(session->eglDisplay, g_0017c598_gl.config, EGL_NATIVE_VISUAL_ID, &visual);
        ANativeWindow_setBuffersGeometry(g_0017c8a0_window, 0, 0, visual);
        g_0017c598_gl.window = eglCreateWindowSurface(session->eglDisplay, g_0017c598_gl.config, g_0017c8a0_window, nullptr);
        if (!g_0017c598_gl.window) {
            LOGE("eglCreateWindowSurface: 0x%x", eglGetError());
            return;
        }
        EglScope scope(g_0017c598_gl.window);
        eglSwapInterval(session->eglDisplay, 0);        // xrWaitFrame keeps the pace
        g_0017c598_gl.windowGeneration = -1;
    }

    // 00142224: let the game's commands finish before its textures are read
    GLsync fence = nullptr;
    if (eglGetCurrentContext()) {
        fence = glFenceSync(GL_SYNC_GPU_COMMANDS_COMPLETE, 0);
        glFlush();
    }

    EglScope scope(g_0017c598_gl.window);
    if (!scope.ok) {                                 // 001425b0. The fence is not deleted on this path.
        if (g_0017c598_gl.window) {
            eglDestroySurface(session->eglDisplay, g_0017c598_gl.window);
            g_0017c598_gl.window = nullptr;
        }
        return;
    }
    if (fence) {
        glWaitSync(fence, 0, GL_TIMEOUT_IGNORED);
        glDeleteSync(fence);
    }
    EGLint width = 0, height = 0;
    eglQuerySurface(session->eglDisplay, g_0017c598_gl.window, EGL_WIDTH, &width);
    eglQuerySurface(session->eglDisplay, g_0017c598_gl.window, EGL_HEIGHT, &height);
    glBindFramebuffer(GL_FRAMEBUFFER, 0);
    glViewport(0, 0, width, height);
    glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
    glClear(GL_COLOR_BUFFER_BIT);
    glBindVertexArray(g_0017c598_gl.vao);
    glBindSampler(0, g_0017c598_gl.sampler);
    glActiveTexture(GL_TEXTURE0);
    glEnable(GL_BLEND);
    glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);

    // 00142490
    for (const EyeLayer& l : layers) {
        bool array = l.swapchain->arraySize > 1;
        if (stereo) glViewport(width / 2 * l.eye, 0, width / 2, height);
        glUseProgram(g_0017c598_gl.program[array]);
        glBindTexture(array ? GL_TEXTURE_2D_ARRAY : GL_TEXTURE_2D, l.swapchain->textures[l.swapchain->lastReleased]);
        glBindBuffer(GL_UNIFORM_BUFFER, g_0017c598_gl.ubo);
        glBufferData(GL_UNIFORM_BUFFER, sizeof(LayerUniforms), &l.u, GL_STREAM_DRAW);
        glBindBufferBase(GL_UNIFORM_BUFFER, 0, g_0017c598_gl.ubo);
        glDrawArrays(GL_TRIANGLES, 0, 3);
    }

    // 00142540. After a failure g_0017c598_gl.windowGeneration is still -1, so the next frame makes a new surface.
    if (!eglSwapBuffers(session->eglDisplay, g_0017c598_gl.window)) {
        LOGE("eglSwapBuffers: 0x%x", eglGetError());
        eglMakeCurrent(session->eglDisplay, g_0017c598_gl.pbuffer, g_0017c598_gl.pbuffer, g_0017c598_gl.context);
        if (g_0017c598_gl.window) {
            eglDestroySurface(session->eglDisplay, g_0017c598_gl.window);
            g_0017c598_gl.window = nullptr;
        }
    }
}   // 001425c8: ~EglScope gives the game its context back
