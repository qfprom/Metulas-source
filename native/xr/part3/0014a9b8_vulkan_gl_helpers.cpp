// 0014a9b8, 0014bc08, 0014bcac, 0014c1a8: end of the Vulkan swapchain, own EGL context, the GL program that draws a layer.
#include "types.h"

// 0014a9b8: waits up to one second for the three frames, then destroys what hangs on the swapchain. Needs the runtime lock.
// The result of the wait is not looked at. surface, renderPass, pipeline and the frames stay.
void fn_0014a9b8_destroyVkSwapchain() {
    VkState& vk = g_0017c718_vk;
    const VkDevice device = g_0017c6e0_session->vkDevice;
    VkFence fences[3];
    uint32_t count = 0;
    for (const VkFrame& frame : vk.frames)
        if (frame.fence) fences[count++] = frame.fence;
    if (count) vkWaitForFences(device, count, fences, VK_TRUE, 1000000000);

    for (VkFramebuffer framebuffer : vk.framebuffers) vkDestroyFramebuffer(device, framebuffer, nullptr);
    for (VkImageView view : vk.views) vkDestroyImageView(device, view, nullptr);
    for (VkSemaphore semaphore : vk.rendered) vkDestroySemaphore(device, semaphore, nullptr);
    vk.framebuffers.clear();
    vk.views.clear();
    vk.rendered.clear();
    if (vk.swapchain) vkDestroySwapchainKHR(device, vk.swapchain, nullptr);
    vk.swapchain = VK_NULL_HANDLE;
}

// 0014bc08: remembers what the game has current and makes the library's own context current.
EglScope::EglScope(EGLSurface surface) {
    display = eglGetCurrentDisplay();
    context = eglGetCurrentContext();
    draw = eglGetCurrentSurface(EGL_DRAW);
    read = eglGetCurrentSurface(EGL_READ);
    ok = eglMakeCurrent(g_0017c6e0_session->eglDisplay, surface, surface, g_0017c598_gl.context) != EGL_FALSE;
    if (!ok) LOGE("eglMakeCurrent: 0x%x", eglGetError());
}

// 0014c1a8: back to the game's context, or to none.
EglScope::~EglScope() {
    if (context == EGL_NO_CONTEXT)
        eglMakeCurrent(g_0017c6e0_session->eglDisplay, EGL_NO_SURFACE, EGL_NO_SURFACE, EGL_NO_CONTEXT);
    else
        eglMakeCurrent(display, draw, read, context);
}

static const char kShaderHead[] =   // 00113fe1
    "#version 300 es\nprecision highp float;\nprecision highp int;\nprecision highp sampler2D;\nprecision highp sampler2DArray;\n";

static const char kVertexBody[] =   // 00113595
    "out vec2 vUV;\nvoid main() { vec2 p = vec2(float((gl_VertexID << 1) & 2), float(gl_VertexID & 2)); vUV = p; gl_Position = vec4(p * 2.0 - 1.0, 0.0, 1.0); }\n";

static const char kFragmentBlock[] =
    " tex;\nlayout(std140) uniform B { vec4 row[3]; vec4 disp; vec4 lens; vec4 lens2; vec4 a; vec4 rect; vec4 scale; vec4 bias; vec4 how; vec4 more; } u;\n";

// kind 0 projection, 1 quad, 2 cylinder, 3 equirect
static const char kFragmentBody[] = R"(
void main() {
  vec2 p = vUV * 2.0 - 1.0;
  float mask = 1.0;
  if (u.disp.z > 0.5) {
    p += u.lens.xy;
    vec2 ps = p / max(0.55, u.lens2.x);
    float asp = max(0.75, u.lens2.z), shape = clamp(u.lens2.y, 0.0, 1.0);
    vec2 pa = vec2(ps.x * asp, ps.y);
    vec2 b = vec2(mix(0.86, 0.92 * asp, shape), mix(0.86, 0.90, shape));
    float rad = mix(min(b.x, b.y), 0.16, shape);
    vec2 q = abs(pa) - (b - vec2(rad));
    float sd = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - rad;
    mask = 1.0 - smoothstep(-0.018, 0.018, sd);
    if (mask <= 0.002) { o = vec4(0.0, 0.0, 0.0, 1.0); return; }
    float r2 = dot(ps, ps);
    p = ps * (1.0 + u.lens.z * r2 + u.lens.w * r2 * r2);
  }
  vec3 d = vec3(p * u.disp.xy, -1.0);
  vec3 r = vec3(dot(u.row[0].xyz, d), dot(u.row[1].xyz, d), dot(u.row[2].xyz, d));
  vec3 e = vec3(u.row[0].w, u.row[1].w, u.row[2].w);
  vec2 uv = vec2(-1.0);
  int kind = int(u.disp.w + 0.5);
  if (kind == 0) {
    if (r.z < 0.0) { vec2 t = r.xy / -r.z; uv = (t - vec2(u.a.x, u.a.w)) / vec2(u.a.y - u.a.x, u.a.z - u.a.w); }
  } else if (kind == 1) {
    float t = -e.z / r.z;
    if (t > 0.0) uv = (e.xy + t * r.xy) / u.a.xy + 0.5;
  } else if (kind == 2) {
    float A = dot(r.xz, r.xz), B = dot(e.xz, r.xz), C = dot(e.xz, e.xz) - u.a.x * u.a.x, D = B * B - A * C;
    if (D > 0.0) { float t = (-B + sqrt(D)) / A; vec3 h = e + t * r; if (t > 0.0) uv = vec2(atan(h.x, -h.z) / u.a.y, h.y / u.a.z) + 0.5; }
  } else {
    vec3 h = r;
    if (u.a.x > 0.0) { float A = dot(r, r), B = dot(e, r), C = dot(e, e) - u.a.x * u.a.x, D = B * B - A * C; if (D > 0.0) h = e + (-B + sqrt(D)) / A * r; }
    uv = vec2(atan(h.x, -h.z) / u.a.y + 0.5, (asin(clamp(h.y / length(h), -1.0, 1.0)) - u.a.w) / (u.a.z - u.a.w));
  }
  bool out_ = uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0;
  if (out_) { o = kind == 0 && u.how.x < 0.5 ? vec4(0.0, 0.0, 0.0, 1.0) : vec4(0.0); return; }
  if (u.how.w > 0.5) uv.y = 1.0 - uv.y;
  uv = u.rect.xy + uv * u.rect.zw;
  vec4 c = FETCH;
  c = c * u.scale + u.bias;
  if (u.how.z > 0.5) c.rgb = mix(c.rgb * 12.92, 1.055 * pow(max(c.rgb, vec3(0.0)), vec3(1.0 / 2.4)) - 0.055, step(0.0031308, c.rgb));
  if (u.how.x < 0.5) c.a = 1.0;
  else if (u.how.y > 0.5) c.rgb *= c.a;
  if (u.disp.z > 0.5) c.rgb *= mask * (1.0 - smoothstep(0.68, 1.08, length(p * vec2(u.lens2.z, 1.0))) * 0.16);
  o = c;
}
)";

// 0014bcac: textureArray chooses sampler2DArray (layer in u.more.x) or sampler2D. Uniform block B gets binding 0.
// On an error the log is written and 0 comes back; the shader and the program are then not deleted.
GLuint fn_0014bcac_makeProgram(bool textureArray) {
    const std::string vertex = std::string(kShaderHead) + kVertexBody;
    const std::string fragment = std::string(kShaderHead) + "in vec2 vUV;\nout vec4 o;\nuniform " +
                                 (textureArray ? "sampler2DArray" : "sampler2D") + kFragmentBlock +
                                 (textureArray ? "#define FETCH textureLod(tex, vec3(uv, u.more.x), 0.0)\n"
                                               : "#define FETCH textureLod(tex, uv, 0.0)\n") +
                                 kFragmentBody;
    const GLuint program = glCreateProgram();
    GLint ok = 0;
    char log[600] = {};
    for (int i = 0; i < 2; i++) {
        const GLuint shader = glCreateShader(i == 0 ? GL_VERTEX_SHADER : GL_FRAGMENT_SHADER);
        const char* text = i == 0 ? vertex.c_str() : fragment.c_str();
        glShaderSource(shader, 1, &text, nullptr);
        glCompileShader(shader);
        glGetShaderiv(shader, GL_COMPILE_STATUS, &ok);
        if (!ok) {
            glGetShaderInfoLog(shader, sizeof(log), nullptr, log);
            LOGE("shader %d: %s", i, log);
            return 0;
        }
        glAttachShader(program, shader);
        glDeleteShader(shader);
    }
    glLinkProgram(program);
    glGetProgramiv(program, GL_LINK_STATUS, &ok);
    if (!ok) {
        glGetProgramInfoLog(program, sizeof(log), nullptr, log);
        LOGE("program: %s", log);
        return 0;
    }
    glUniformBlockBinding(program, glGetUniformBlockIndex(program, "B"), 0);
    return program;
}
