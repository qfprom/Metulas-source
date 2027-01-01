// Shader sources that functions of part 2 compile themselves (00162064, 00176f80, 00179ad0, 001753b4).
// Text copied from the binary; only characters outside ASCII in comments were replaced by "-".
// Programs compiled by part 1 are in ../part1/part1_shaders.h.
#pragma once

// @00162064 program g_001ce1b0
static const char kPinchArrowVS[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos;
layout(location=1) in vec3 aNrm;
layout(location=2) in vec3 aDClose;
layout(location=3) in vec3 aDPop;
uniform mat4 uVP; uniform mat4 uModel; uniform vec2 uMorph;
out vec3 vN; out vec3 vW;
void main() {
  vec3 morphed = aPos + aDClose * uMorph.x + aDPop * uMorph.y;
  vec4 w = uModel * vec4(morphed, 1.0);
  gl_Position = uVP * w;
  vN = normalize(mat3(uModel) * aNrm);
  vW = w.xyz;
})GLSL";

static const char kPinchArrowFS[] = R"GLSL(#version 300 es
precision highp float;
in vec3 vN; in vec3 vW;
uniform vec3 uEye; uniform float uAlpha; uniform float uPinch;
out vec4 o;
void main() {
  // Authentic VrShell pinchArrowBlend look (linear space -> sRGB swapchain):
  // frosted cool-grey cone when open (~#8C949E sRGB), brightening cleanly with soft rim on pinch - never blinding solid white!
  float p = clamp(uPinch, 0.0, 1.0);
  vec3 N = normalize(vN);
  vec3 V = normalize(uEye - vW);
  float ndv = clamp(abs(dot(N, V)), 0.0, 1.0);
  float fresnel = pow(1.0 - ndv, 2.2);
  float shade = 0.72 + 0.28 * ndv;
  vec3 baseCol = mix(vec3(0.20, 0.22, 0.25), vec3(0.50, 0.56, 0.64), p);
  vec3 rimCol  = mix(vec3(0.42, 0.46, 0.52), vec3(0.84, 0.90, 0.98), p);
  vec3 col = baseCol * shade + rimCol * fresnel * 0.45;
  float a = mix(0.60, 0.84, p) * uAlpha;
  o = vec4(col * a, a);
})GLSL";

// @00176f80 program g_001cedfc
static const char kFrameSkyVS[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos;
uniform mat4 uVP; uniform vec3 uEye;
out vec3 vDir;
void main() { vDir = aPos; gl_Position = uVP * vec4(uEye + aPos * 12.0, 1.0); })GLSL";

static const char kFrameSkyFS[] = R"GLSL(#version 300 es
precision highp float;
in vec3 vDir;
uniform vec3 uEye, uC[4]; uniform vec4 uK, uT, uRot; uniform vec3 uDome; uniform int uMode, uSrgb; uniform sampler2D uNoise, uImg;
out vec4 o;
void main() {
  vec3 d = normalize(vDir), c;
  if (uMode == 2) {
    vec3 q = d;
    if (uDome.y > 0.0) {                       // the picture stands around you as a dome with a floor
      vec3 e = uEye - vec3(0.0, uDome.x, 0.0);
      float b = dot(e, d), t = -b + sqrt(max(b * b - dot(e, e) + uDome.y * uDome.y, 0.0));
      if (d.y < -0.0005 && uDome.z < 0.5) t = min(t, uEye.y / -d.y);
      q = normalize(e + d * t);
    }
    float fx = atan(q.x, -q.z) / 6.2831853;
    vec2 uv = vec2(fx + 0.5, 0.5 - asin(clamp(q.y, -1.0, 1.0)) / 3.14159265);
    c = textureLod(uImg, uv, 0.0).rgb;
    if (uSrgb == 0) c = pow(c, vec3(2.2));
  } else {
    float s = smoothstep(-0.005, 0.0, d.y);
    float k = clamp(1.0 - abs(d.y) * (d.y > 0.0 ? uK.x : uK.y), 0.0, 1.0);
    vec2 r = vec2(d.x * uRot.x + d.z * uRot.y, d.x * uRot.z + d.z * uRot.w);
    vec4 w = clamp(vec4(-r.y, r.x, -r.x, r.y), 0.0, 1.0); w *= w;
    vec3 col = (uC[0] * w.x + uC[1] * w.y + uC[2] * w.z + uC[3] * w.w) * k * k;
    float u = atan(d.x, -d.z) / 6.2831853 + 0.5;
    vec3 p = vec3(5.0, 3.0, 2.0) * (vec3(4.0 * u) + vec3(0.345821, 0.76211, 0.164) + vec3(-1.41421354, 1.73205078, -2.23606801) * uT.x);
    float lod = mix(uK.w, 6.0, 0.15 * (1.0 - s));
    float n = (textureLod(uNoise, p.xx, lod).r + textureLod(uNoise, p.yy, lod).r + textureLod(uNoise, p.zz, lod).r) * uT.y;
    vec3 sky = col * n; sky *= sky;
    vec3 flo = col * uK.z; flo *= flo;
    vec2 g = uEye.xz + d.xz / max(abs(d.y), 1e-4) * abs(uEye.y);
    vec2 a = 0.5 - abs(mod(abs(g) + 0.5, 1.0) - 0.5), fw = max(fwidth(g), vec2(1e-5)), hf = fw * 0.5, iw = 1.0 / fw;
    vec2 ln = 1.0 - (1.0 - clamp((a - max(vec2(0.005), hf) + hf) * iw, 0.0, 1.0)) * (vec2(0.005) * min(vec2(200.0), iw));
    flo *= mix(0.3, 1.0, ln.x * ln.y);
    c = mix(flo, sky, s);
    float h = clamp(1.0 - 3.5 * abs(d.y), 0.0, 1.0); h *= h; h *= h;
    vec3 gl = mix(col, vec3(dot(col, vec3(0.2126, 0.7152, 0.0722))), 0.15) * mix(n, 1.0, 0.25) * h;
    c += gl * gl;
  }
  c *= uT.z;
  c = uSrgb == 1 ? c : pow(max(c, vec3(0.0)), vec3(1.0 / 2.2));
  // dark skies show steps in 8 bits: a grain below what can be seen hides them
  float gr = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715)))) - 0.5;
  o = vec4(c * (1.0 + gr * 0.02) + gr * (uSrgb == 1 ? 0.0003 : 0.0039), 1.0);
})GLSL";

// @00179ad0 program g_001cf03c
static const char kStillVS[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aDir; layout(location=1) in vec2 aR; layout(location=2) in vec2 aG; layout(location=3) in vec2 aB; layout(location=4) in float aFade;
uniform mat4 uVP; out vec2 vR; out vec2 vG; out vec2 vB; out float vFade;
void main() { gl_Position = uVP * vec4(aDir * 50.0, 1.0); vR = aR; vG = aG; vB = aB; vFade = aFade; })GLSL";

static const char kStillFS[] = R"GLSL(#version 300 es
precision highp float;
in vec2 vR; in vec2 vG; in vec2 vB; in float vFade; uniform sampler2D uTex; uniform float uDim; out vec4 o;
void main() { o = vec4(vec3(texture(uTex, vR).r, texture(uTex, vG).g, texture(uTex, vB).b) * uDim, smoothstep(0.0, 1.0, vFade)); })GLSL";

// @00179ad0 program g_001ce9e4
static const char kAroundVS[] = R"GLSL(#version 300 es
uniform vec4 uTan; uniform vec4 uQ; out vec3 vD;
void main() { vec2 p = vec2(float((gl_VertexID << 1) & 2), float(gl_VertexID & 2)); gl_Position = vec4(p * 2.0 - 1.0, 0.0, 1.0); vec3 a = vec3(mix(uTan.x, uTan.y, p.x), mix(uTan.w, uTan.z, p.y), -1.0); vD = a + 2.0 * cross(uQ.xyz, cross(uQ.xyz, a) + uQ.w * a); })GLSL";

static const char kAroundFS[] = R"GLSL(#version 300 es
precision highp float;
in vec3 vD; uniform samplerCube uTex; uniform float uDim; out vec4 o; void main() { o = vec4(textureLod(uTex, vD, 0.0).rgb * uDim, 1.0); })GLSL";

// @001753b4 program g_001bbdac
static const char kFovWarpVS[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos;
layout(location=1) in vec2 aUV;
out vec2 vUV;
void main() {
    gl_Position = vec4(aPos.xy * 2.0, 0.0, 1.0);
    vUV = vec2(aUV.x, 1.0 - aUV.y);
})GLSL";

static const char kFovWarpFS[] = R"GLSL(#version 300 es
precision highp float;
in vec2 vUV;
uniform sampler2D uTex;
uniform vec4 uRealTan;
uniform vec4 uGameTan;
uniform vec4 uSubRect;
uniform vec4 uWarpX;
uniform vec4 uWarpY;
out vec4 o;
void main() {
    float tx = mix(uRealTan.x, uRealTan.y, vUV.x);
    float ty = mix(uRealTan.z, uRealTan.w, vUV.y);
    float ax = atan(tx);
    float ay = atan(ty);
    float ux = max(abs(ax) / uWarpX.x, 1e-6);
    float uy = max(abs(ay) / uWarpX.w, 1e-6);
    float bx = ax * (1.0 + uWarpY.w + uWarpX.y * pow(ux, uWarpX.z - 1.0));
    float by = ay * (1.0 + uWarpY.w + uWarpY.x * pow(uy, uWarpY.y - 1.0));
    float su = (tan(bx) - uGameTan.x) / (uGameTan.y - uGameTan.x);
    float sv = (tan(by) - uGameTan.z) / (uGameTan.w - uGameTan.z);
    vec2 suv = uSubRect.xy + clamp(vec2(su, sv), 0.0, 1.0) * uSubRect.zw;
    o = texture(uTex, suv);
})GLSL";
