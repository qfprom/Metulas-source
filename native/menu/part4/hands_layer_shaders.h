// Shader texts of fn_001447a4, copied byte by byte from libmetulas_menu.so.
#pragma once

// controller models: vertex
static const char kControllerVs[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos; layout(location=1) in vec3 aNrm; layout(location=2) in vec2 aUV; layout(location=3) in float aBtn;
uniform mat4 uVP; uniform mat4 uModel; uniform mat4 uPart[7]; out vec2 vUV; out vec3 vN; out vec3 vW;
void main() {
  mat4 pm = uModel * uPart[int(aBtn + 0.5)];
  vec4 w = pm * vec4(aPos, 1.0); gl_Position = uVP * w; vUV = aUV; vN = mat3(pm) * aNrm; vW = w.xyz;
})GLSL";

// controller models: fragment
static const char kControllerFs[] = R"GLSL(#version 300 es
precision mediump float;
in vec2 vUV; in vec3 vN; in vec3 vW; uniform sampler2D uTex; uniform vec3 uEye; uniform vec3 uTint; uniform vec2 uMat; uniform float uAlpha;
out vec4 o;
void main() {
  vec3 n = normalize(vN);
  vec3 L = normalize(vec3(0.3, 0.9, 0.35));
  vec3 V = normalize(uEye - vW);
  vec3 base = texture(uTex, vUV).rgb * uTint;
  float diff = 0.42 + 0.58 * max(dot(n, L), 0.0);
  float spec = pow(max(dot(reflect(-L, n), V), 0.0), 24.0) * uMat.x;
  float rim = pow(1.0 - max(dot(n, V), 0.0), 3.0) * uMat.y;
  vec3 c = base * diff + vec3(spec + rim);
  o = vec4(c * uAlpha, uAlpha);
})GLSL";

// hands: vertex
static const char kHandVs[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos; layout(location=1) in vec3 aNrm; layout(location=2) in vec4 aJ; layout(location=3) in vec4 aW;
uniform mat4 uVP; uniform mat4 uJ[26];
uniform float uInflate; uniform vec4 uFade; uniform vec4 uPinch;
out vec3 vN; out vec3 vW; out float vFade; out float vPinch;
void main() {
  vec4 pos = vec4(aPos + aNrm * uInflate, 1.0);
  mat4 s = uJ[int(aJ.x)] * aW.x + uJ[int(aJ.y)] * aW.y + uJ[int(aJ.z)] * aW.z + uJ[int(aJ.w)] * aW.w;
  vec4 w = s * pos;
  gl_Position = uVP * w; vN = mat3(s) * aNrm; vW = w.xyz;
  vFade = clamp((dot(aPos, uFade.xyz) - uFade.w) * 20.0, 0.0, 1.0);
  vPinch = 1.0;
})GLSL";

// hands: fragment
static const char kHandFs[] = R"GLSL(#version 300 es
precision highp float;
in vec3 vN; in vec3 vW; in float vFade; in float vPinch;
uniform vec3 uEye; uniform float uAlpha; uniform int uPass;
uniform vec3 uColorTop; uniform vec3 uColorBottom; uniform float uOpacity; uniform vec4 uOutline; uniform vec4 uPinch;
out vec4 o;
void main() {
  if (uPass == 0) {
    vec3 normal = normalize(vN), view = normalize(uEye - vW);
    float fresnel = pow(max(1.0 - dot(view, normal), 0.0), 0.32);
    vec3 c = mix(uColorTop, uColorBottom, fresnel);
    float a = uOpacity * vFade * uAlpha;
    o = vec4(c * a, a);
  } else {
    float a = uOutline.a * vFade * uAlpha;
    o = vec4(uOutline.rgb * a, a);
  }
})GLSL";

// ray and cursor: vertex
static const char kLineVs[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos; layout(location=1) in vec2 aUV; layout(location=2) in vec4 aCol;
uniform mat4 uVP; uniform mat4 uModel; out vec2 vUV; out vec4 vCol;
void main() { gl_Position = uVP * uModel * vec4(aPos, 1.0); vUV = aUV; vCol = aCol; })GLSL";

// ray and cursor: fragment
static const char kLineFs[] = R"GLSL(#version 300 es
precision mediump float;
in vec2 vUV; in vec4 vCol; uniform float uAlpha; uniform int uMode; out vec4 o;
void main() {
  float a = vCol.a * uAlpha;
  if (uMode == 1) { float r = length(vUV); a *= 1.0 - smoothstep(0.76, 1.0, r); }
  if (uMode == 2) {
    float r = length(vUV);
    float outerA = 1.0 - smoothstep(0.86, 1.0, r);
    float ringA = smoothstep(0.58, 0.72, r) * outerA;
    float tf = clamp(vCol.r, 0.0, 1.0);
    float dotRad = tf * 0.74;
    float dotA = (tf > 0.02) ? (1.0 - smoothstep(max(0.0, dotRad - 0.10), dotRad + 0.03, r)) : 0.0;
    float fa = max(ringA, dotA) * vCol.a * uAlpha;
    o = vec4(vec3(fa), fa);
    return;
  }
  if (uMode == 3) {
    float r = length(vUV);
    float fa = smoothstep(vCol.r, vCol.g, r) * uAlpha;
    o = vec4(0.0, 0.0, 0.0, fa);
    return;
  }
  o = vec4(vCol.rgb * a, a);
})GLSL";
