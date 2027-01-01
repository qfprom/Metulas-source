// Shader sources of part 1, copied byte for byte from libv40shell.so. SH_<address> is the Ghidra address of the string.
// Which program uses which pair: see 00145a88_programs.cpp, 001445c8_egl_session.cpp and INDEX.md.
// Branches for the LEFT OUT menus (Rift, SteamVR, Home 1.0) inside a shader were kept, so that the text stays exact.
#pragma once

static const char SH_10e9a0[] = R"GLSL(#version 300 es
precision mediump float;
in vec2 vUV; uniform sampler2D uTex; uniform int uSrgb; out vec4 o;
void main() { vec3 c = texture(uTex, vUV).rgb; if (uSrgb == 1) c = pow(c, vec3(1.0 / 2.2)); o = vec4(c, 1.0); })GLSL";

static const char SH_10ea7d[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos;
uniform mat4 uVP; uniform vec3 uEye;
out vec3 vDir;
void main() {
  vDir = aPos;
  gl_Position = uVP * vec4(uEye + aPos * 12.0, 1.0);
})GLSL";

static const char SH_10eb40[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos; layout(location=1) in vec3 aNrm; layout(location=2) in vec4 aJ; layout(location=3) in vec4 aW;
uniform mat4 uVP; uniform mat4 uJ[26];
uniform float uInflate;     // OutlineWidth for the outline pass, 0 for the body
uniform vec4 uFade;         // xyz: wrist-to-hand direction in the mesh's bind space, w: where the fade starts
uniform vec4 uPinch;        // pinch point (world) and strength
uniform vec3 uHandOfs;      // Direct Touch surface push-back offset (prevents hand passing through windows)
uniform vec4 uClipPlane;    // Direct Touch surface stop plane (xyz = panel normal, w = dot(planePt, n))
out vec3 vN; out vec3 vW; out float vFade; out float vPinch;
void main() {
  vec4 pos = vec4(aPos + aNrm * uInflate, 1.0);
  mat4 s = uJ[int(aJ.x)] * aW.x + uJ[int(aJ.y)] * aW.y + uJ[int(aJ.z)] * aW.z + uJ[int(aJ.w)] * aW.w;
  vec4 w = s * pos;
  w.xyz += uHandOfs;
  float pLen = dot(uClipPlane.xyz, uClipPlane.xyz);
  if (pLen > 0.5) {
    float sd = dot(w.xyz, uClipPlane.xyz) - uClipPlane.w;
    if (sd < 0.0) w.xyz -= uClipPlane.xyz * sd;
  }
  gl_Position = uVP * w; vN = mat3(s) * aNrm; vW = w.xyz;
  // "normal alpha gradient": opacity rises from the forearm to the wrist (VrShell: OpacityRange along the bind space)
  vFade = clamp((dot(aPos, uFade.xyz) - uFade.w) * 20.0, 0.0, 1.0);
  // pinch sphere (PinchRange 0.08)
  vec3 m = (w.xyz - uPinch.xyz) / 0.08;
  vPinch = clamp(dot(m, m), 0.0, 1.0);
})GLSL";

static const char SH_10f53c[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos; layout(location=1) in vec3 aNrm; layout(location=2) in vec2 aUV; layout(location=3) in float aBtn;
uniform mat4 uVP; uniform mat4 uModel; uniform mat4 uPart[7]; out vec2 vUV; out vec3 vN; out vec3 vW;
void main() {
  mat4 pm = uModel * uPart[int(aBtn + 0.5)];
  vec4 w = pm * vec4(aPos, 1.0); gl_Position = uVP * w; vUV = aUV; vN = mat3(pm) * aNrm; vW = w.xyz;
})GLSL";

static const char SH_10f6d8[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos; layout(location=1) in vec2 aUV;
uniform mat4 uTexMat; uniform vec4 uUvBox;
out vec2 vUV;
void main() {
  gl_Position = vec4(aPos.xy * 2.0, 0.0, 1.0);
  vec2 st = vec2(uUvBox.x + aUV.x * uUvBox.z, uUvBox.y + (1.0 - aUV.y) * uUvBox.w);
  vUV = (uTexMat * vec4(st, 0.0, 1.0)).xy;
})GLSL";

static const char SH_10f9db[] = R"GLSL(#version 300 es
out vec2 vUV;
void main() {
    vec2 p = vec2((gl_VertexID == 1) ? 3.0 : -1.0, (gl_VertexID == 2) ? 3.0 : -1.0);
    gl_Position = vec4(p, 0.999, 1.0);
    vUV = vec2(p.x * 0.5 + 0.5, 0.5 - p.y * 0.5);
})GLSL";

static const char SH_1102fa[] = R"GLSL(#version 300 es
#extension GL_OES_EGL_image_external_essl3 : require
#define LAYER_SAMPLER samplerExternalOES
#define LAYER_READ vec4(texture(uTex, (uTexMat * vec4(st.x, 1.0 - st.y, 0.0, 1.0)).xy).rgb, 1.0)
)GLSL";

static const char SH_1103d9[] = R"GLSL(#version 300 es
precision highp float;
in vec2 vUV; in vec3 vWorld;
uniform sampler2D uTex; uniform vec4 uColor; uniform float uFade;
uniform vec3 uEnvEye; uniform int uEnvStyle; uniform int uEnvSrgb;
out vec4 o;
void main() {
  vec4 c = texture(uTex, vUV) * uColor;
  if (uEnvStyle == 1) {
    // Official Oculus 1.43 TheVoid.glfx directional lighting + subtle origin axis lines + 100% seamless horizon fog (zero white sky-edge seams!)
    vec3 p = vWorld;
    float rEye = length(p - uEnvEye);
    vec3 fogCol = (uEnvSrgb == 1) ? vec3(0.59, 0.595, 0.605) : vec3(0.79, 0.795, 0.80);
    if (rEye < 120.0) {
      vec3 n = (p.y > 3.0) ? vec3(0.0, -1.0, 0.0) : vec3(0.0, 1.0, 0.0);
      vec3 lightPos = vec3(1.8, 4.24, 6.94);
      float diff = clamp(dot(n, normalize(lightPos - p)), 0.0, 1.0);
      float shade = clamp(0.82 + 0.18 * diff, 0.0, 1.0);
      vec3 baseRgb = c.rgb * shade;
      if (p.y < 1.0) {
        float ax = min(abs(p.x), abs(p.z));
        float axLine = 1.0 - smoothstep(0.006, 0.018, ax);
        baseRgb *= mix(1.0, 0.72, axLine * clamp(1.0 - rEye * 0.04, 0.0, 1.0));
      }
      float fogAmt = 1.0 - clamp(exp2(-0.052 * rEye), 0.0, 1.0);
      fogAmt = clamp(max(fogAmt, smoothstep(58.0, 96.0, rEye)), 0.0, 1.0);
      c.rgb = mix(baseRgb, fogCol, fogAmt);
    } else {
      // Seamless misty light-grey horizon matching floor/ceiling fogCol (eliminates white skybox gap!)
      vec3 dir = normalize(p - uEnvEye);
      float h = abs(dir.y);
      c.rgb = mix(fogCol, fogCol * 0.96, smoothstep(0.0, 0.45, h));
    }
  } else if (uEnvStyle == 2) {
    // Real 3D directional + warm hemisphere lighting for ported Oculus Home 1.0 & Rift Home 2.0 scenes
    float dist = length(vWorld);
    if (dist < 42.0) {
      vec3 n = normalize(cross(dFdx(vWorld), dFdy(vWorld)));
      if (!gl_FrontFacing) n = -n;
      vec3 sunDir = normalize(vec3(0.35, 0.85, 0.42));
      float ndl = max(dot(n, sunDir), 0.0);
      float hemi = 0.5 + 0.5 * n.y;
      vec3 lit = mix(vec3(0.66, 0.64, 0.62), vec3(1.06, 1.03, 0.99), hemi) + vec3(0.24, 0.22, 0.19) * ndl;
      c.rgb *= clamp(lit, vec3(0.58), vec3(1.18));
    }
  } else if (uEnvStyle == 3) {
    // Authentic SteamVR 2.0 Twilight Aurora floor: pitch-dark obsidian/black floor with subtle thin grey-white grid & concentric playspace rings!
    if (vWorld.y < 0.35) {
      vec3 p = vWorld;
      float rXZ = length(p.xz);
      float rEye = length(p - uEnvEye);
      vec3 baseFloor = (uEnvSrgb == 1) ? vec3(0.003, 0.003, 0.004) : vec3(0.025, 0.026, 0.032);
      vec3 horizCol  = (uEnvSrgb == 1) ? vec3(0.009, 0.010, 0.014) : vec3(0.062, 0.065, 0.082);
      vec3 col = baseFloor;
      // Thin crisp 1.0m perspective grid lines
      vec2 g = abs(fract(p.xz - 0.5) - 0.5) / max(fwidth(p.xz) * 1.15, vec2(0.002));
      float grid = 1.0 - min(min(g.x, g.y), 1.0);
      // Thin concentric SteamVR rings every 2.0m
      float ringD = abs(fract(rXZ * 0.5 + 0.5) - 0.5) / max(fwidth(rXZ * 0.5) * 1.2, 0.002);
      float ring = 1.0 - min(ringD, 1.0);
      float fadeG = exp(-0.075 * rXZ);
      vec3 lineCol = (uEnvSrgb == 1) ? vec3(0.055, 0.062, 0.078) : vec3(0.24, 0.26, 0.31);
      vec3 ringCol = (uEnvSrgb == 1) ? vec3(0.085, 0.098, 0.125) : vec3(0.32, 0.36, 0.42);
      col += lineCol * grid * 0.65 * fadeG;
      col += ringCol * ring * 0.72 * exp(-0.10 * rXZ);
      float fogAmt = clamp(1.0 - exp2(-0.045 * rEye), 0.0, 1.0);
      fogAmt = max(fogAmt, smoothstep(24.0, 56.0, rXZ));
      c = vec4(mix(col, horizCol, fogAmt), 1.0);
    }
  } else if (uEnvStyle == 4) {
    // Darkened moody entity_01 shader preserving subtle muted color and pure pitch-black eyes
    float luma = dot(c.rgb, vec3(0.299, 0.587, 0.114));
    vec3 muted = mix(vec3(luma), c.rgb, 0.85);
    c.rgb = clamp(muted * 0.90, vec3(0.0), vec3(1.0));
  }
  o = vec4(c.rgb * uFade, c.a);
})GLSL";

static const char SH_111bf4[] = R"GLSL(#version 300 es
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

static const char SH_112194[] = R"GLSL(#version 300 es
precision highp float;
in vec3 vDir;
uniform int uMode; uniform float uTime; uniform float uFade; uniform int uSrgb; uniform int uHasTex;
uniform sampler2D uTex;
out vec4 o;
float h21(vec2 p) {
  p = fract(p * vec2(234.34, 435.345));
  p += dot(p, p + 34.23);
  return fract(p.x * p.y);
}
float n2(vec2 p) {
  vec2 i = floor(p), f = fract(p);
  f = f * f * (3.0 - 2.0 * f);
  return mix(mix(h21(i), h21(i + vec2(1.0, 0.0)), f.x),
             mix(h21(i + vec2(0.0, 1.0)), h21(i + vec2(1.0, 1.0)), f.x), f.y);
}
float fbm(vec2 p) {
  float v = 0.0, a = 0.5;
  for (int i = 0; i < 4; i++) { v += a * n2(p); p *= 2.05; a *= 0.5; }
  return v;
}
float starField(vec3 d, float density, float tw) {
  vec2 uv = vec2(atan(d.z, d.x), asin(clamp(d.y, -1.0, 1.0))) * density;
  vec2 id = floor(uv), f = fract(uv) - 0.5;
  float r = h21(id);
  if (r < 0.965) return 0.0;
  float dist = length(f);
  float br = smoothstep(0.28, 0.02, dist) * (0.55 + 0.45 * sin(uTime * 1.8 + r * 62.0) * tw);
  return br * smoothstep(-0.05, 0.18, d.y);
}
void main() {
  vec3 d = normalize(vDir);
  if (uMode == 7 && uHasTex == 1) {
    vec2 uv = vec2(atan(d.z, d.x) / 6.2831853 + 0.5, 0.5 - asin(clamp(d.y, -1.0, 1.0)) / 3.14159265);
    vec3 tc = texture(uTex, uv).rgb * uFade;
    o = vec4(tc, 1.0);
    return;
  }
  float y = d.y;
  float hy = clamp(y, 0.0, 1.0);
  float az = atan(d.z, d.x);
  vec3 col = vec3(0.05, 0.08, 0.14);
  if (uMode == 1) {
    // 1: Twilight Aurora
    col = mix(vec3(0.08, 0.14, 0.28), vec3(0.02, 0.04, 0.11), pow(hy, 0.55));
    col = mix(col, vec3(0.18, 0.24, 0.36), exp(-abs(y) * 9.0) * 0.65);
    float band = sin(az * 2.2 + fbm(vec2(az * 1.4, uTime * 0.05)) * 4.5 + uTime * 0.14);
    float cur = exp(-pow((y - 0.26 - 0.10 * band) * 5.2, 2.0)) * smoothstep(0.02, 0.18, y);
    float shimmer = 0.55 + 0.45 * fbm(vec2(az * 4.0 + uTime * 0.08, y * 7.0 - uTime * 0.12));
    vec3 aur = mix(vec3(0.14, 0.92, 0.62), vec3(0.42, 0.35, 0.96), smoothstep(0.22, 0.55, y));
    col += aur * cur * shimmer * 0.85;
    col += vec3(0.85, 0.92, 1.0) * starField(d, 42.0, 1.0) * 0.75;
  } else if (uMode == 2) {
    // 2: Deep Space Nebula
    vec2 sp = vec2(az * 1.6, y * 2.4);
    float f1 = fbm(sp + vec2(0.0, uTime * 0.015));
    float f2 = fbm(sp * 2.1 + vec2(f1 * 1.8, -uTime * 0.01));
    col = vec3(0.02, 0.015, 0.055);
    col += vec3(0.48, 0.12, 0.62) * smoothstep(0.32, 0.82, f1) * 0.62;
    col += vec3(0.10, 0.58, 0.78) * smoothstep(0.40, 0.86, f2) * 0.52;
    col += vec3(0.95, 0.45, 0.65) * pow(max(0.0, f1 * f2), 2.2) * 0.55;
    col += vec3(0.92, 0.95, 1.0) * (starField(d, 48.0, 1.0) + starField(d, 84.0, 0.6) * 0.55);
  } else if (uMode == 3) {
    // 3: Golden Sunset
    vec3 zen = vec3(0.16, 0.13, 0.34);
    vec3 mid = vec3(0.76, 0.30, 0.38);
    vec3 hor = vec3(1.00, 0.62, 0.28);
    col = y < 0.0 ? mix(hor * 0.72, vec3(0.12, 0.09, 0.16), clamp(-y * 3.0, 0.0, 1.0))
                  : mix(mix(hor, mid, smoothstep(0.0, 0.28, y)), zen, smoothstep(0.22, 0.82, y));
    vec3 sunD = normalize(vec3(-0.35, 0.13, -0.92));
    float sd = max(0.0, dot(d, sunD));
    col += vec3(1.0, 0.82, 0.48) * pow(sd, 14.0) * 0.55;
    col += vec3(1.0, 0.96, 0.84) * smoothstep(0.9965, 0.9990, sd) * 1.4;
    float cl = fbm(vec2(az * 3.5 + uTime * 0.012, y * 10.0));
    col = mix(col, vec3(1.0, 0.74, 0.46), smoothstep(0.56, 0.78, cl) * smoothstep(0.02, 0.16, y) * smoothstep(0.45, 0.14, y) * 0.42);
  } else if (uMode == 4) {
    // 4: Alpine Dawn
    vec3 zen = vec3(0.13, 0.36, 0.68);
    vec3 mid = vec3(0.56, 0.66, 0.84);
    vec3 hor = vec3(0.98, 0.75, 0.62);
    col = y < 0.0 ? mix(hor * 0.78, vec3(0.20, 0.25, 0.34), clamp(-y * 3.2, 0.0, 1.0))
                  : mix(mix(hor, mid, smoothstep(0.0, 0.24, y)), zen, smoothstep(0.20, 0.85, y));
    vec3 sunD = normalize(vec3(0.42, 0.10, -0.90));
    col += vec3(1.0, 0.88, 0.72) * pow(max(0.0, dot(d, sunD)), 10.0) * 0.42;
    float cl = fbm(vec2(az * 2.8 - uTime * 0.01, y * 8.0));
    col = mix(col, vec3(1.0, 0.92, 0.88), smoothstep(0.58, 0.82, cl) * smoothstep(0.04, 0.22, y) * smoothstep(0.55, 0.22, y) * 0.38);
  } else if (uMode == 5) {
    // 5: Cyber Horizon
    vec3 zen = vec3(0.05, 0.02, 0.16);
    vec3 mid = vec3(0.24, 0.07, 0.42);
    vec3 hor = vec3(0.06, 0.78, 0.92);
    col = y < 0.0 ? mix(vec3(0.05, 0.42, 0.56), vec3(0.03, 0.02, 0.09), clamp(-y * 3.5, 0.0, 1.0))
                  : mix(mix(hor, mid, smoothstep(0.0, 0.22, y)), zen, smoothstep(0.18, 0.78, y));
    float neon = exp(-abs(y - 0.04) * 26.0);
    col += mix(vec3(0.96, 0.18, 0.66), vec3(0.10, 0.90, 1.0), 0.5 + 0.5 * sin(az * 2.0)) * neon * 0.65;
    col += vec3(0.85, 0.94, 1.0) * starField(d, 46.0, 1.0) * 0.75;
  } else {
    // 6: Starry Night (also fallback for mode 7 if no custom image)
    col = mix(vec3(0.06, 0.11, 0.22), vec3(0.015, 0.03, 0.08), pow(hy, 0.52));
    if (y < 0.0) col = mix(vec3(0.06, 0.11, 0.22), vec3(0.015, 0.02, 0.045), clamp(-y * 3.5, 0.0, 1.0));
    float mwBand = exp(-pow((d.x * 0.65 + d.y * 0.55 - 0.12) * 3.8, 2.0)) * smoothstep(-0.02, 0.20, y);
    float mwTex = fbm(vec2(az * 4.0, y * 5.0));
    col += vec3(0.20, 0.28, 0.46) * mwBand * mwTex * 0.72;
    col += vec3(0.92, 0.96, 1.0) * (starField(d, 46.0, 1.0) + starField(d, 86.0, 0.7) * 0.6);
  }
  if (uSrgb == 1) col = pow(max(col, vec3(0.0)), vec3(2.2));
  o = vec4(col * uFade, 1.0);
})GLSL";

static const char SH_114a81[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos; layout(location=1) in vec2 aUV;
uniform mat4 uVP; uniform mat4 uModel; uniform vec2 uUV; out vec2 vUV;
void main() { gl_Position = uVP * uModel * vec4(aPos, 1.0); vUV = aUV * uUV; })GLSL";

static const char SH_114b68[] = R"GLSL(#version 300 es
precision highp float;
in vec2 vSt; uniform sampler2D uTex; uniform vec4 uSrc, uTint; out vec4 o;
void main() { o = texture(uTex, clamp(vSt, uSrc.xy, uSrc.zw), -0.6) * uTint.a; o.rgb *= uTint.rgb; })GLSL";

static const char SH_114c3f[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos01;
layout(location=1) in vec4 aNrmSign;
layout(location=2) in vec3 aTan;
layout(location=3) in vec2 aUV;
layout(location=4) in vec4 aJoints;
layout(location=5) in vec4 aWeights;
layout(location=6) in vec3 aBlink;
layout(location=7) in float aPartId;
uniform mat4 uVP;
uniform vec3 uPosMin;
uniform vec3 uPosSpan;
uniform float uBlink;
uniform vec4 uFaceMorph; // x=jawW, y=cheekW, z=chinLen, w=headAspect
uniform vec4 uBrowMorph; // x=heightY, y=arch, z=thick, w=tilt
uniform vec4 uFeatMorph; // x=noseW, y=noseLen, z=mouthW, w=lipFull
uniform vec4 uEyeMorph;  // x=eyeScale, y=eyeSpacing, z=lashScale, w=smileLift
uniform float uHeadY;
layout(std140) uniform AvJoints { mat4 uJ[144]; };
out vec2 vUV;
out vec3 vW;
out vec3 vN;
out vec3 vT;
out float vTSign;
out vec3 vHeadLoc;
flat out int vPart;
void main() {
    vec3 bp = uPosMin + aPos01 * uPosSpan + aBlink * (0.025 * uBlink);
    int part = int(aPartId + 0.5);
    vec3 hl = vec3(bp.x, bp.y - uHeadY, bp.z);

    // Real-time 3D Facial Feature Sculpting in bind space (animates naturally with head, jaw & eye tracking!)
    if (part == 1) {
        // Face Shape: jaw width, cheek fullness, chin length/taper, overall face width/height
        float jawM = smoothstep(0.06, -0.02, hl.y) * smoothstep(-0.11, -0.04, hl.y) * smoothstep(-0.02, 0.08, hl.z);
        bp.x *= (1.0 + uFaceMorph.x * 0.14 * jawM);
        float cheekM = exp(-pow((hl.y - 0.035) / 0.045, 2.0)) * smoothstep(0.025, 0.085, abs(hl.x)) * smoothstep(-0.02, 0.06, hl.z);
        bp.x *= (1.0 + uFaceMorph.y * 0.13 * cheekM);
        bp.z += uFaceMorph.y * 0.008 * cheekM;
        float chinM = smoothstep(-0.02, -0.085, hl.y) * smoothstep(0.04, 0.12, hl.z) * exp(-pow(hl.x / 0.065, 2.0));
        bp.y -= uFaceMorph.z * 0.015 * chinM;
        bp.z += uFaceMorph.z * 0.007 * chinM;
        float headM = smoothstep(-0.08, 0.02, hl.y);
        bp.x *= (1.0 + uFaceMorph.w * 0.075 * headM);
        bp.y += uFaceMorph.w * (-0.012) * clamp(hl.y / 0.14, -1.0, 1.0) * headM;

        // Nose Shape: width, length/upturn, projection (smooth Gaussian centered at nasal tip)
        vec3 nd = vec3(hl.x / 0.028, (hl.y - 0.045) / 0.032, (hl.z - 0.140) / 0.036);
        float noseM = exp(-dot(nd, nd)) * smoothstep(0.095, 0.125, hl.z);
        bp.x *= (1.0 + uFeatMorph.x * 0.24 * noseM);
        bp.y += uFeatMorph.y * 0.010 * noseM;
        bp.z += (uFeatMorph.x * 0.005 + abs(uFeatMorph.y) * 0.004) * noseM;

        // Mouth Shape: width, lip fullness & smile corner lift
        vec3 md = vec3(hl.x / 0.044, (hl.y + 0.014) / 0.024, (hl.z - 0.135) / 0.035);
        float mouthM = exp(-dot(md, md)) * smoothstep(0.095, 0.120, hl.z);
        bp.x *= (1.0 + uFeatMorph.z * 0.18 * mouthM);
        bp.z += uFeatMorph.w * 0.009 * mouthM;
        bp.y += sign(hl.y + 0.014) * uFeatMorph.w * 0.004 * mouthM;
        float cornerM = smoothstep(0.014, 0.036, abs(hl.x)) * mouthM;
        bp.y += uEyeMorph.w * 0.011 * cornerM;
    } else if (part == 4) {
        // Eyeballs: Eye scale & horizontal spacing around each eyeball's anatomical center
        float side = bp.x >= 0.0 ? 1.0 : -1.0;
        vec3 ec = vec3(side * 0.034, uHeadY + 0.078, 0.105);
        bp = ec + (bp - ec) * (1.0 + uEyeMorph.x * 0.14);
        bp.x += side * uEyeMorph.y * 0.006;
    } else if (part == 5) {
        // Eyebrows: height, arch curve, thickness & inner-to-outer tilt!
        float ax = abs(hl.x);
        float side = bp.x >= 0.0 ? 1.0 : -1.0;
        float t = clamp((ax - 0.018) / 0.058, 0.0, 1.0); // 0=inner brow, 1=outer tail
        float archCurve = sin(t * 3.14159);
        float browCenterY = uHeadY + 0.108;
        bp.y = browCenterY + (bp.y - browCenterY) * (1.0 + uBrowMorph.z * 0.42);
        bp.y += uBrowMorph.x * 0.010 + uBrowMorph.y * 0.011 * archCurve + uBrowMorph.w * 0.009 * (t - 0.45);
        bp.x += side * uEyeMorph.y * 0.004;
    } else if (part == 7) {
        // Eyelashes: fullness / length (or collapse away when lashScale < -0.9 "None")
        float side = bp.x >= 0.0 ? 1.0 : -1.0;
        vec3 ec = vec3(side * 0.036, uHeadY + 0.078, 0.122);
        if (uEyeMorph.z < -0.9) {
            bp = vec3(0.0, uHeadY + 0.05, 0.0); // hide cleanly inside head
        } else {
            bp = ec + (bp - ec) * (1.0 + uEyeMorph.z * 0.25);
            bp.z += uEyeMorph.z * 0.004;
            bp.x += side * uEyeMorph.y * 0.006;
        }
    }

    int j0 = int(aJoints.x + 0.5), j1 = int(aJoints.y + 0.5), j2 = int(aJoints.z + 0.5), j3 = int(aJoints.w + 0.5);
    mat4 sk = uJ[j0] * aWeights.x + uJ[j1] * aWeights.y + uJ[j2] * aWeights.z + uJ[j3] * aWeights.w;
    vec4 wp = sk * vec4(bp, 1.0);
    gl_Position = uVP * wp;
    vW = wp.xyz;
    mat3 nm = mat3(sk);
    vN = normalize(nm * aNrmSign.xyz);
    vT = normalize(nm * aTan);
    vTSign = aNrmSign.w >= 0.0 ? 1.0 : -1.0;
    vUV = aUV;
    vHeadLoc = hl;
    vPart = part;
})GLSL";

static const char SH_11617c[] = R"GLSL(#version 300 es
precision highp float;
#define LAYER_SAMPLER sampler2D
#define LAYER_READ texture(uTex, st)
)GLSL";

static const char SH_1161f1[] = R"GLSL(#version 300 es
precision highp float;
in vec3 vP; in vec3 vT; out vec4 o;
uniform vec4 uA;      // time, strength, cell, thickness
uniform vec4 uB;      // arm of a cross, height of the wall, style, sRGB target
uniform vec4 uC[4];   // finished line x2, line being drawn x2
uniform vec4 uD[3];   // head and hands, w = there
uniform vec4 uE;      // open line, floor height, reach of the floor grid (0 = everywhere)
float gap(vec2 uv){ vec2 d=abs(fract(uv+.5)-.5); return uB.z>.5&&uB.z<1.5?step(.06,max(d.x,d.y)):1.; }        // the Rift's crosses are open in the middle
float wave(float s){ return .5+.3*sin(s*1.9+uA.x*.8)+.2*sin(s*3.7-uA.x*1.25); }
float net(vec2 uv,float arm){ vec2 d=abs(fract(uv+.5)-.5); float a=max(1e-4,.7*length(fwidth(uv)));
  return (1.-smoothstep(uA.w-a,uA.w+a,min(d.x,d.y)))*(1.-smoothstep(arm-a,arm+a,max(d.x,d.y))); }
void main(){
  vec3 cA=mix(uC[0].rgb,uC[1].rgb,uB.z>.5&&uB.z<1.5?0.:wave(vT.x*1.3)), cB=mix(uC[2].rgb,uC[3].rgb,wave(vT.x*1.3)), c=mix(cA,cB,uE.x); float a=0.;
  if(vT.z<.5){                                    // the line on the floor and its glow
    float d=abs(vT.y); a=1.-smoothstep(.24,.28,d); float g=exp(-max(0.,d-.25)*6.)*(1.-d)*.45; a=max(a,g); c=mix(c,vec3(1.),(1.-smoothstep(.0,.2,d))*.22);
    a*=max(uA.y,uE.w);
  } else if(vT.z<1.5){                            // the wall
    float l=9.; for(int i=0;i<3;i++) if(uD[i].w>.5) l=min(l,distance(vP,uD[i].xyz));
    float h=vP.y-uE.y; vec2 uv=vec2(vT.x,h)/uA.z; int st=int(uB.z+.5);
    if(st==1){                                    // Rift: four stages, crosses that fill out, then red, then holes for the hands
      float lv=clamp(uA.y,0.,1.)*4.; vec2 d=abs(fract(uv+.5)-.5); float m=max(d.x,d.y), aa=1e-4+.7*length(fwidth(uv));
      a=(1.-smoothstep(uA.w-aa,uA.w+aa,min(d.x,d.y)))*step(.04,m)*(1.-smoothstep(clamp(uA.y*.5,.1,.5)-aa,clamp(uA.y*.5,.1,.5)+aa,m));
      vec3 cold=uC[0].rgb, mid=uC[1].rgb, hot=vec3(.98,.035,.035); c=cold;
      if(lv<1.) a*=step(l,mix(.6,4.,lv)); else if(lv>=2.){ float s=mix(.3,4.,clamp(lv-2.,0.,1.)); c=l<s?hot:l<s+.1?mix(hot,mid,(l-s)/.1):mix(mid,cold,clamp((l-s-.1)/.1,0.,1.)); }
      float ring=step(.135,l)*step(l,.1425); a=l<.15?ring:a; c=mix(c,hot,ring);
      a*=step(h,uB.y);
      if(uB.w>.5) c=pow(c,vec3(2.2));
      if(a<.004) discard;
      o=vec4(c*a,a)*smoothstep(0.,.06,uA.y); return;
    }
    if(st>4){                                     // the wall programs of Quest v1 and v17: crosses that grow until they join, a hole of 20 cm with a ring, red from 45 cm on
      vec2 d=abs(fract(uv+.5)-.5), w=.7*fwidth(uv)+1e-4; vec2 ln=1.-smoothstep(vec2(uA.w)-w,vec2(uA.w)+w,d);
      float s=clamp(uA.y,0.,1.), g=min(1.,s*2.), r=length(d); a=max(ln.x,ln.y)*(1.-smoothstep(s/1.5-w.x,s/1.5+w.x,r))*g;
      c=mix(vec3(.23,.898,.827),vec3(1.,0.,0.),1.-smoothstep(.40,.45,l));
      if(l<.22){ a=l>.2?(st==6?g:s):0.; c=vec3(1.,0.,0.); }
      float H=uE.w, F=st==6?mix(10.,.2,H/2.6):.2; a*=h>H?0.:min(1.,(H-h)/F);
      if(uB.w>.5) c=pow(c,vec3(2.2));
      if(a<.004) discard;
      o=vec4(c*a,a); return;
    }
    if(st==0){
      float near=1.-smoothstep(.30,1.05,l), arm=mix(uB.x,.52,near); a=net(uv,arm); c=mix(uC[0].rgb,uC[1].rgb,wave(vT.x+h*.8));
      c=mix(vec3(1.,.02,.02),c,smoothstep(.40,.45,l));
      float ring=smoothstep(.2,.2015,l)*(1.-smoothstep(.2185,.22,l)); a*=smoothstep(.2,.201,l); a=max(a,ring); c=mix(c,vec3(1.,0.,0.),ring);
      a*=1.-smoothstep(uB.y-.7,uB.y,h);
    } else {
      c=uC[0].rgb; vec2 d=abs(fract(uv+.5)-.5), w=.7*fwidth(uv)+1e-4;
      vec2 ln=1.-smoothstep(vec2(uA.w)-w,vec2(uA.w)+w,d);
      if(st==2) a=max(ln.x,ln.y); else { float q=max(d.x,d.y); a=1.-smoothstep(.07-w.x,.07+w.x,q); }
      float edge=max(1.-smoothstep(.012,.02,abs(h-uB.y)),1.-smoothstep(.012,.02,abs(h))); a=max(a,edge); a*=uB.x*step(h,uB.y+.02);
    }
    a*=uA.y;
  } else if(vT.z<2.5){                            // crosses on the floor
    a=net(vP.xz/uA.z,uB.z>1.5&&uB.z<4.5?.52:uB.x)*gap(vP.xz/uA.z)*.85; c=mix(mix(uC[0].rgb,uC[1].rgb,wave(vP.x+vP.z)),mix(uC[2].rgb,uC[3].rgb,wave(vP.x+vP.z)),uE.x);
    if(uE.z>0.){ float r=distance(vP.xz,uD[0].xz); a*=1.-smoothstep(uE.z*.55,uE.z,r); }
    for(int i=1;i<3;i++) if(uD[i].w>.5&&uE.z>0.){ float r=distance(vP.xz,uD[i].xz), k=1.-smoothstep(.15,.6,uD[i].y-uE.y); float q=(1.-smoothstep(.010,.014,abs(r-.13)))*k; a=max(a,q); c=mix(c,vec3(1.),q); }
    a*=max(uA.y,uE.w);
  } else {                                        // where the hand points
    float r=length(vT.xy), dot_=1.-smoothstep(.20,.24,r), ring=(1.-smoothstep(.03,.07,abs(r-.62-.06*sin(uA.x*5.))))*.8; a=max(dot_,ring); c=mix(vec3(1.),cB,ring*.5*(1.-dot_));
  }
  if(a<.004) discard;
  if(uB.w>.5) c=pow(c,vec3(2.2));
  o=vec4(c*a,a);
})GLSL";

static const char SH_117468[] = R"GLSL(#version 300 es
#extension GL_OES_EGL_image_external_essl3 : require
precision highp float;
in vec2 vSt; uniform samplerExternalOES uTex; uniform mat4 uTexMat; uniform vec4 uSrc, uTint; uniform int uLinearize;
out vec4 o;
vec4 rd(vec2 st) {
  st = clamp(st, uSrc.xy, uSrc.zw);
  vec4 c = texture(uTex, (uTexMat * vec4(st.x, 1.0 - st.y, 0.0, 1.0)).xy);
  if (uLinearize == 1) c.rgb = c.a > 0.001 ? pow(clamp(c.rgb / c.a, 0.0, 1.0), vec3(2.2)) * c.a : vec3(0.0);
  return c;
}
void main() {
  vec2 dx = dFdx(vSt), dy = dFdy(vSt);
  // four reads per pixel: small text stays calm when the head moves
  o = (rd(vSt + dx * 0.125 + dy * 0.375) + rd(vSt - dx * 0.125 - dy * 0.375) + rd(vSt + dx * 0.375 - dy * 0.125) + rd(vSt - dx * 0.375 + dy * 0.125)) * 0.25 * uTint.a;
  o.rgb *= uTint.rgb;
})GLSL";

static const char SH_117cd8[] = R"GLSL(
precision highp float;
in vec2 vUV; uniform LAYER_SAMPLER uTex; uniform mat4 uTexMat; uniform vec4 uRect; uniform vec4 uCell; uniform vec2 uPx; uniform float uRadius, uAlpha; uniform int uLinearize;
out vec4 o;
void main() {
  vec2 q = (vUV - uRect.xy) / (uRect.zw - uRect.xy);
  if (q.x < 0.0 || q.y < 0.0 || q.x > 1.0 || q.y > 1.0) discard;
  vec2 st = uCell.xy + q * uCell.zw;
  vec4 c = LAYER_READ;
  if (uLinearize == 1) c.rgb = pow(max(c.rgb, vec3(0.0)), vec3(2.2));
  vec2 d = abs(q - 0.5) * uPx - (uPx * 0.5 - uRadius);
  float edge = uRadius > 0.0 ? clamp(0.5 - (length(max(d, 0.0)) + min(max(d.x, d.y), 0.0) - uRadius), 0.0, 1.0) : 1.0;
  o = vec4(c.rgb, 1.0) * uAlpha * edge;
})GLSL";

static const char SH_117f8a[] = R"GLSL(#version 300 es
precision highp float;
in vec2 vUV;
uniform sampler2D uTex;
uniform float uAspect;
uniform vec3 uLensShift;   // (ipdShiftX, eyeSign [-1=L,+1=R], vertShiftY)
uniform vec2 uDistort;     // (k1, k2)
uniform vec2 uLensOpt;     // (lensScale [0.65..1.30], lensShape [0=round, 0.5=rounded-sq, 1=wide])
out vec4 o;
void main() {
  // Subtle thin center alignment guide along the inner edge between left & right eyes
  float innerDist = uLensShift.y < 0.0 ? (1.0 - vUV.x) : vUV.x;
  if (innerDist < 0.0032 && abs(vUV.y - 0.5) < 0.36) {
    o = vec4(0.18, 0.22, 0.28, 1.0);
    return;
  }
  vec2 p = vUV * 2.0 - 1.0;
  p.x += uLensShift.x;
  p.y += uLensShift.z;
  float sc = max(0.55, uLensOpt.x);
  vec2 ps = p / sc;
  float asp = max(0.75, uAspect);
  vec2 pa = vec2(ps.x * asp, ps.y);
  // Morph smoothly between Circular (Cardboard v1: shape=0), Rounded-Square (VR Box: shape=0.5), and Wide (BoboVR/Destek: shape=1)
  float shape = clamp(uLensOpt.y, 0.0, 1.0);
  float bx = mix(0.86, 0.92 * asp, shape);
  float by = mix(0.86, 0.90, shape);
  float rad = mix(min(bx, by), 0.16, shape);
  vec2 q = abs(pa) - (vec2(bx, by) - vec2(rad));
  float sd = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - rad;
  float mask = 1.0 - smoothstep(-0.018, 0.018, sd);
  if (mask <= 0.002) { o = vec4(0.0, 0.0, 0.0, 1.0); return; }
  // Exact 2-term Brown-Conrady barrel distortion (k1 * r^2 + k2 * r^4)
  float r2 = dot(ps, ps);
  vec2 pd = ps * (1.0 + uDistort.x * r2 + uDistort.y * r2 * r2);
  vec2 uv = pd * 0.5 + 0.5;
  if (uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0) { o = vec4(0.0, 0.0, 0.0, 1.0); return; }
  float vig = 1.0 - smoothstep(0.68, 1.08, length(pa)) * 0.16;
  vec3 c = texture(uTex, uv).rgb * mask * vig;
  o = vec4(c, 1.0);
})GLSL";

static const char SH_118b34[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos; layout(location=1) in vec2 aUV; uniform vec2 uScale; out vec2 vUV;
void main() { gl_Position = vec4(aPos.xy * 2.0, 0.0, 1.0); vUV = vec2(0.5 + (aUV.x - 0.5) * uScale.x, 0.5 + (0.5 - aUV.y) * uScale.y); })GLSL";

static const char SH_118f65[] = R"GLSL(#version 300 es
#extension GL_OES_EGL_image_external_essl3 : require
precision highp float;
in vec2 vUV; uniform samplerExternalOES uTex; uniform int uLinearize;
uniform vec4 uRoom, uRoomTint;       // the Frame's Room View: on (1 tinted, 2 own colours), picture strength, edges
out vec4 o;
float lum(vec2 d) { return dot(texture(uTex, vUV + d).rgb, vec3(0.299, 0.587, 0.114)); }
void main() {
  vec3 c = texture(uTex, vUV).rgb;
  if (uRoom.x > 0.5) {
    vec2 p = vec2(1.0 / 640.0, 1.0 / 480.0);
    vec3 t = uRoomTint.rgb;
    float l = dot(c, vec3(0.299, 0.587, 0.114));
    if (uRoom.x < 1.5) c = pow(min(pow(l, 2.2) * t, vec3(1.0)), vec3(1.0 / 2.2));      // the tint counts in linear light
    t /= max(1.0, max(t.r, max(t.g, t.b)));
    c *= uRoom.y;
    if (uRoom.z > 0.0) {
      vec2 g = vec2(lum(vec2(p.x, 0.0)) - lum(vec2(-p.x, 0.0)), lum(vec2(0.0, p.y)) - lum(vec2(0.0, -p.y)));
      c += t * smoothstep(0.05, 0.28, length(g)) * uRoom.z;
    }
  }
  if (uLinearize == 1) c = pow(max(c, vec3(0.0)), vec3(2.2));
  o = vec4(c, 1.0);
})GLSL";

static const char SH_11937b[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aP; layout(location=1) in vec3 aT;
uniform mat4 uVP, uM; out vec3 vP; out vec3 vT;
void main(){ vP=aP; vT=aT; gl_Position=uVP*uM*vec4(aP,1.); })GLSL";

static const char SH_1199af[] = R"GLSL(#version 300 es
uniform mat4 uVP, uModel; uniform vec4 uBox, uSrc; uniform vec2 uCurve;   // uBox: left, right, bottom, top in metres; uCurve: radius, tilt
out vec2 vSt;
void main() {
  float k = float(gl_VertexID / 2) / 24.0, r = float(gl_VertexID & 1);
  float x = mix(uBox.x, uBox.y, k), y = mix(uBox.w, uBox.z, r), up = y * cos(uCurve.y), dp = y * sin(uCurve.y);
  vec3 p = vec3(x, up, dp);
  if (uCurve.x > 0.0) { float a = x / uCurve.x, q = uCurve.x - dp; p = vec3(q * sin(a), up, uCurve.x - q * cos(a)); }
  vSt = vec2(mix(uSrc.x, uSrc.z, k), mix(uSrc.y, uSrc.w, r));
  gl_Position = uVP * uModel * vec4(p, 1.0);
})GLSL";

static const char SH_119e94[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos; layout(location=1) in vec2 aUV; layout(location=2) in vec4 aCol;
uniform mat4 uVP; uniform mat4 uModel; out vec2 vUV; out vec4 vCol;
void main() { gl_Position = uVP * uModel * vec4(aPos, 1.0); vUV = aUV; vCol = aCol; })GLSL";

static const char SH_11a1b4[] = R"GLSL(#version 300 es
out vec2 vUV;
void main() {
    vec2 p = vec2((gl_VertexID == 1) ? 3.0 : -1.0, (gl_VertexID == 2) ? 3.0 : -1.0);
    gl_Position = vec4(p, 0.0, 1.0);
    vUV = p * 0.5 + 0.5;
})GLSL";

static const char SH_11a615[] = R"GLSL(#version 300 es
precision highp float;
in vec2 vUV;
in vec3 vW;
in vec3 vN;
in vec3 vT;
in float vTSign;
in vec3 vHeadLoc;
flat in int vPart;
uniform sampler2D uBaseTex;
uniform sampler2D uNormTex;
uniform sampler2D uOrmTex;
uniform vec3 uEye;
uniform vec4 uSkinCol;
uniform vec4 uHairCol;
uniform vec4 uOutfitCol;
uniform vec4 uEyeCol;
uniform vec3 uBaseLum;
uniform vec4 uFaceFx; // x=faceMark(0..5), y=faceLines(0..4), z=stubble(0..4), w=eeMode(1=bald+corrupted dark B&W)
out vec4 o;
float hash21(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}
void main() {
    if (uFaceFx.w > 0.5 && vPart == 2) discard; // Bald entity
    vec2 sampleUV = vUV;
    if (uFaceFx.w > 0.5) {
        // Scrambled / corrupted UV across entire body
        vec2 blk = floor(vUV * 18.0);
        float h = hash21(blk + vec2(3.7, 9.1));
        vec2 off = vec2(fract(h * 17.3) - 0.5, fract(h * 31.7) - 0.5) * 0.24;
        sampleUV = fract(vUV * vec2(1.18, 0.91) + off);
    }
    vec3 albedo = texture(uBaseTex, sampleUV).rgb;
    vec3 orm = texture(uOrmTex, sampleUV).rgb;
    float ao = mix(0.58, 1.0, orm.r);
    float rough = clamp(orm.g, 0.50, 0.98);
    float metal = clamp(orm.b, 0.0, 0.35);

    // Exact 8-part customization (0=Protected, 1=HeadSkin, 2=Hair/Beard, 3=Outfit, 4=Eyeballs, 5=Eyebrows, 6=BodySkin, 7=Eyelashes)
    if ((vPart == 1 || vPart == 6) && uSkinCol.a > 0.5) {
        vec3 srgb = pow(max(albedo, vec3(0.0001)), vec3(1.0 / 2.2));
        float y = dot(srgb, vec3(0.299, 0.587, 0.114));
        float rel = clamp(y / max(uBaseLum.x, 0.12), 0.55, 1.28);
        float blush = clamp((srgb.r - srgb.g * 1.18) * 1.35, 0.0, 0.22);
        vec3 dst = uSkinCol.rgb * mix(1.0, rel, 0.65);
        dst.r = min(1.0, dst.r + blush * 0.20);
        dst.gb *= (1.0 - blush * 0.16);
        albedo = pow(clamp(dst, 0.0, 1.0), vec3(2.2));
    } else if ((vPart == 2 || vPart == 5) && uHairCol.a > 0.5) {
        vec3 srgb = pow(max(albedo, vec3(0.0001)), vec3(1.0 / 2.2));
        float y = dot(srgb, vec3(0.299, 0.587, 0.114));
        float rel = clamp(y / max(uBaseLum.y, 0.08), 0.45, 1.45);
        vec3 dst = uHairCol.rgb * mix(1.0, rel, 0.55);
        albedo = pow(clamp(dst, 0.0, 1.0), vec3(2.2));
    } else if (vPart == 3 && uOutfitCol.a > 0.5) {
        vec3 srgb = pow(max(albedo, vec3(0.0001)), vec3(1.0 / 2.2));
        float y = dot(srgb, vec3(0.299, 0.587, 0.114));
        float rel = clamp(y / max(uBaseLum.z, 0.10), 0.42, 1.42);
        vec3 dst = uOutfitCol.rgb * mix(1.0, rel, 0.65);
        albedo = pow(clamp(dst, 0.0, 1.0), vec3(2.2));
    } else if (vPart == 4 && uEyeCol.a > 0.5) {
        // Recolor ONLY the colored iris ring (keeps pure white sclera & deep black pupil crisp!)
        vec3 srgb = pow(max(albedo, vec3(0.0001)), vec3(1.0 / 2.2));
        float maxC = max(srgb.r, max(srgb.g, srgb.b));
        float minC = min(srgb.r, min(srgb.g, srgb.b));
        float sat = (maxC - minC) / max(maxC, 0.001);
        float y = dot(srgb, vec3(0.299, 0.587, 0.114));
        bool isSclera = (minC > 0.54 && sat < 0.22);
        if (!isSclera && y > 0.08 && y < 0.78) {
            float irisMask = smoothstep(0.08, 0.16, y) * (1.0 - smoothstep(0.62, 0.78, y));
            vec3 dst = uEyeCol.rgb * clamp(0.65 + y * 0.9, 0.45, 1.35);
            albedo = mix(albedo, pow(clamp(dst, 0.0, 1.0), vec3(2.2)), irisMask * 0.92);
        }
    }

    // Head Skin overlays: Face Markings, Face Lines, and Facial Hair Stubble (strictly vPart == 1!)
    if (vPart == 1 && vHeadLoc.z > 0.04) {
        int fMark = int(uFaceFx.x + 0.5);
        int fLine = int(uFaceFx.y + 0.5);
        int fStub = int(uFaceFx.z + 0.5);
        vec3 hl = vHeadLoc;
        if (fMark == 1 || fMark == 2) {
            // Natural freckles across nose bridge & upper cheeks
            float zone = exp(-pow((hl.y - 0.048) / 0.022, 2.0)) * exp(-pow(hl.x / 0.068, 2.0)) * smoothstep(0.075, 0.115, hl.z);
            vec2 gp = hl.xy * (fMark == 2 ? 210.0 : 175.0);
            vec2 cell = floor(gp), fr = fract(gp) - 0.5;
            float rnd = hash21(cell);
            float dotM = (rnd > (fMark == 2 ? 0.58 : 0.72)) ? smoothstep(0.30, 0.10, length(fr)) : 0.0;
            albedo = mix(albedo, albedo * vec3(0.54, 0.40, 0.30), dotM * zone * (fMark == 2 ? 0.62 : 0.45));
        } else if (fMark == 3 || fMark == 4) {
            // Classic beauty mark (left or right upper cheek / near lip)
            vec2 bm = vec2(fMark == 3 ? 0.036 : -0.036, 0.022);
            float d = length(hl.xy - bm);
            float spot = smoothstep(0.0042, 0.0018, d) * smoothstep(0.09, 0.12, hl.z);
            albedo = mix(albedo, vec3(0.025, 0.015, 0.010), spot * 0.85);
        } else if (fMark == 5) {
            // Soft rosy cheek blush
            float cL = exp(-dot((hl.xy - vec2(0.048, 0.034)) / vec2(0.026, 0.019), (hl.xy - vec2(0.048, 0.034)) / vec2(0.026, 0.019)));
            float cR = exp(-dot((hl.xy - vec2(-0.048, 0.034)) / vec2(0.026, 0.019), (hl.xy - vec2(-0.048, 0.034)) / vec2(0.026, 0.019)));
            float bl = clamp(cL + cR, 0.0, 1.0) * smoothstep(0.06, 0.11, hl.z);
            albedo = mix(albedo, albedo * vec3(1.18, 0.76, 0.76) + vec3(0.05, 0.0, 0.0), bl * 0.42);
        }
        if (fLine > 0) {
            float lineM = 0.0;
            if (fLine == 1 || fLine == 4) {
                // Soft nasolabial smile lines
                float sCurve = abs(abs(hl.x) - (0.024 + clamp(0.03 - hl.y, 0.0, 0.06) * 0.42));
                float sm = smoothstep(0.0045, 0.001, sCurve) * smoothstep(0.035, 0.015, hl.y) * smoothstep(-0.045, -0.022, hl.y) * smoothstep(0.09, 0.125, hl.z);
                lineM = max(lineM, sm * 0.34);
            }
            if (fLine == 2 || fLine == 4) {
                // Subtle forehead expression lines
                float fh = (smoothstep(0.003, 0.0008, abs(hl.y - 0.132)) + smoothstep(0.003, 0.0008, abs(hl.y - 0.146))) * exp(-pow(hl.x / 0.046, 2.0)) * smoothstep(0.08, 0.11, hl.z);
                lineM = max(lineM, fh * 0.28);
            }
            if (fLine == 3 || fLine == 4) {
                // Under-eye crow's feet / soft crease
                float ue = smoothstep(0.0035, 0.0008, abs(hl.y - 0.058)) * smoothstep(0.022, 0.032, abs(hl.x)) * smoothstep(0.058, 0.046, abs(hl.x)) * smoothstep(0.09, 0.12, hl.z);
                lineM = max(lineM, ue * 0.30);
            }
            albedo *= (1.0 - lineM);
        }
        if (fStub > 0) {
            float stubZone = 0.0;
            float zFront = smoothstep(0.03, 0.085, hl.z);
            float lipCut = 1.0 - smoothstep(0.018, 0.010, length(vec2(hl.x * 0.65, hl.y + 0.016)));
            if (fStub == 1 || fStub == 2) {
                // Light / Medium full jaw & chin stubble
                stubZone = smoothstep(0.025, -0.005, hl.y) * smoothstep(-0.105, -0.065, hl.y) * zFront * lipCut;
            } else if (fStub == 3) {
                // Goatee & mustache stubble
                stubZone = smoothstep(0.015, -0.002, hl.y) * smoothstep(-0.095, -0.060, hl.y) * exp(-pow(hl.x / 0.038, 2.0)) * smoothstep(0.09, 0.125, hl.z) * lipCut;
            } else if (fStub == 4) {
                // Upper-lip mustache stubble
                stubZone = exp(-pow((hl.y - 0.002) / 0.010, 2.0)) * exp(-pow(hl.x / 0.034, 2.0)) * smoothstep(0.105, 0.132, hl.z);
            }
            float grain = 0.65 + 0.35 * hash21(floor(hl.xy * 420.0));
            vec3 hairTint = (uHairCol.a > 0.5) ? pow(uHairCol.rgb, vec3(2.2)) : vec3(0.03, 0.024, 0.020);
            float strength = (fStub == 1) ? 0.34 : (fStub == 2 ? 0.56 : 0.64);
            albedo = mix(albedo, mix(albedo * 0.35, hairTint, 0.65), stubZone * grain * strength);
        }
    }

    // Tangent-space normal map perturbation
    vec3 N = normalize(vN);
    vec3 T = normalize(vT - N * dot(N, vT));
    vec3 B = cross(N, T) * vTSign;
    vec3 tn = texture(uNormTex, sampleUV).xyz * 2.0 - 1.0;
    tn.xy *= 0.72;
    vec3 n = normalize(T * tn.x + B * tn.y + N * max(0.2, tn.z));

    vec3 V = normalize(uEye - vW);
    vec3 L1 = normalize(vec3(0.32, 0.80, 0.50));
    vec3 L2 = normalize(vec3(-0.55, 0.30, -0.45));

    // Soft wrap-diffuse + warm/cool hemisphere fill matching Quest 2 Home lighting
    float ndl1 = max(0.0, (dot(n, L1) + 0.52) / 1.52);
    float ndl2 = max(0.0, (dot(n, L2) + 0.35) / 1.35) * 0.24;
    vec3 hemi = mix(vec3(0.30, 0.28, 0.27), vec3(0.42, 0.44, 0.48), n.y * 0.5 + 0.5);
    vec3 diffuse = albedo * (1.0 - metal * 0.6) * (hemi + vec3(0.68, 0.66, 0.63) * ndl1 + vec3(0.55, 0.60, 0.70) * ndl2) * ao;

    // Restrained roughness-attenuated specular (matte on skin/cloth, subtle soft glint only on smooth eyes/glasses)
    vec3 H = normalize(L1 + V);
    float ndh = max(0.0, dot(n, H));
    float gloss = 1.0 - rough;
    float spec = pow(ndh, mix(8.0, 48.0, gloss)) * gloss * gloss * 0.16 * max(0.0, dot(n, L1));
    vec3 specCol = mix(vec3(0.04), albedo, metal) * spec * 4.0 + vec3(spec * 0.45);

    vec3 colOut = diffuse + specCol;
    if (uFaceFx.w > 0.5) {
        // Very dark high-contrast black-and-white across entire body
        float l = dot(colOut, vec3(0.299, 0.587, 0.114));
        float g = pow(clamp(l * 1.45, 0.0, 1.0), 1.95) * 0.52;
        float grain = 0.80 + 0.35 * hash21(floor(vUV * 260.0));
        colOut = vec3(clamp(g * grain, 0.0, 0.62));
    }
    o = vec4(colOut, 1.0);
})GLSL";

static const char SH_11cde8[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos;
layout(location=1) in vec2 aUV;
uniform mat4 uVP;
uniform mat4 uModel;
out vec2 vUV;
void main() {
    gl_Position = uVP * uModel * vec4(aPos, 1.0);
    vUV = aUV;
})GLSL";

static const char SH_11d453[] = R"GLSL(#version 300 es
precision highp float;
in vec2 vUV; uniform sampler2D uTex; uniform float uAlpha; uniform float uProxWhite; out vec4 o;
void main() {
  vec4 c = texture(uTex, vUV, -0.6);
  if (c.a < 0.01) discard;
  vec3 rgb = mix(c.rgb, vec3(c.a), uProxWhite);
  o = vec4(rgb, c.a) * uAlpha;
})GLSL";

static const char SH_11d57a[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos; layout(location=1) in vec2 aUV;
out vec2 vUV;
void main() { gl_Position = vec4(aPos.xy * 2.0, 0.0, 1.0); vUV = vec2(aUV.x, 1.0 - aUV.y); })GLSL";

static const char SH_11d875[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos;
uniform mat4 uVP; uniform vec3 uEye;
out vec3 vDir;
void main() { vDir = aPos; gl_Position = uVP * vec4(uEye + aPos * 12.0, 1.0); })GLSL";

static const char SH_11e1f1[] = R"GLSL(#version 300 es
layout(location=0) in vec3 aPos; layout(location=1) in vec2 aUV;
layout(location=2) in vec4 aJ; layout(location=3) in vec4 aW;
uniform mat4 uVP; uniform mat4 uModel; uniform int uSkinned;
layout(std140) uniform Joints { mat4 uJ[96]; };
out vec2 vUV; out vec3 vWorld;
void main() {
  vec4 p = vec4(aPos, 1.0);
  vec4 w;
  if (uSkinned == 1) {
    mat4 s = uJ[int(aJ.x)] * aW.x + uJ[int(aJ.y)] * aW.y + uJ[int(aJ.z)] * aW.z + uJ[int(aJ.w)] * aW.w;
    w = s * p;
  } else w = uModel * p;
  gl_Position = uVP * w; vUV = aUV; vWorld = w.xyz;
})GLSL";

static const char SH_11e41d[] = R"GLSL(#version 300 es
precision mediump float;
in vec2 vUV; in vec4 vCol; uniform int uMode; uniform float uAlpha; uniform vec4 uRect; uniform vec4 uHot; out vec4 o;
void main() {
  vec4 c = vCol;
  if (uMode == 1) {
    float r = length(vUV * 2.0 - 1.0);
    if (uRect.y > 2.5) {
      // Exact SteamVR 2.x sky-blue glowing cursor dot (#47B6E6 -> #8CE2FF bright core + soft cyan halo)
      float press = clamp(uRect.x, 0.0, 1.0);
      float core  = 1.0 - smoothstep(0.56, 0.72, r);
      float halo  = (1.0 - smoothstep(0.45, 1.00, r)) * (0.34 + 0.18 * press);
      vec3 col    = mix(vec3(0.24, 0.72, 0.94), vec3(0.76, 0.95, 1.00), clamp((1.0 - r * 1.15) * 0.52 + press * 0.48, 0.0, 1.0));
      c = vec4(col, clamp(max(core, halo), 0.0, 1.0));
    } else if (uRect.y > 1.5) {
      // Exact Oculus 1.43 Rift Core 2.0 cursor.glfx (UIDrawCursor):
      // Crisp white-cyan inner cursor dot (u_cursorRadius) + Oculus Blue outer ring (u_ringInnerRadius..u_ringOutterRadius) + click ripple animation!
      vec2 dUV = vUV - vec2(0.5);
      float rc = length(dUV);
      float press = clamp(uRect.x, 0.0, 1.0);
      float hov   = clamp(uRect.z, 0.0, 1.0);
      float pulse = clamp(uRect.w, 0.0, 1.0);
      float curR  = mix(0.20, 0.125, press) * mix(0.75, 1.0, hov);
      float ringOut = mix(0.21, mix(0.385, 0.285, press), hov);
      float ringIn  = max(0.0, ringOut - mix(0.052, 0.068, press));
      float coreA = 1.0 - smoothstep(curR - 0.022, curR + 0.018, rc);
      float ringA = (smoothstep(ringIn - 0.018, ringIn + 0.016, rc) * (1.0 - smoothstep(ringOut - 0.018, ringOut + 0.018, rc))) * hov * (0.82 + 0.18 * press);
      // Click-release expanding Oculus Blue ripple ring
      float ripR  = mix(0.23, 0.48, pulse);
      float ripA  = (pulse > 0.002 && pulse < 0.995)
          ? (smoothstep(ripR - 0.045, ripR - 0.012, rc) * (1.0 - smoothstep(ripR, ripR + 0.028, rc)) * pow(1.0 - pulse, 1.5) * 0.85)
          : 0.0;
      // Soft luminous outer halo matching Oculus Dash bloom
      float haloA = (1.0 - smoothstep(ringOut * 0.65, ringOut + 0.12, rc)) * (0.20 + 0.24 * press) * hov;
      vec3 oculusBlue = mix(vec3(0.05, 0.56, 1.00), vec3(0.30, 0.84, 1.00), press);
      vec3 coreCol    = mix(vec3(0.84, 0.97, 1.00), vec3(1.00, 1.00, 1.00), 0.35 + 0.65 * press);
      float finalA    = clamp(max(max(coreA, ringA), max(ripA, haloA)), 0.0, 1.0);
      vec3 col        = mix(oculusBlue, coreCol, clamp(coreA / max(finalA, 0.001), 0.0, 1.0));
      c = vec4(col, finalA);
    } else if (uRect.y > 0.5) {
      // Exact Meta Quest v57 cursor: thin sleek hollow white ring when idle, smooth white inner disc grows from center to fill it on trigger/pinch!
      float ringIn  = smoothstep(0.76, 0.82, r);
      float ringOut = 1.0 - smoothstep(0.90, 0.96, r);
      float ringA   = ringIn * ringOut;
      float haloA   = smoothstep(0.88, 0.94, r) * (1.0 - smoothstep(0.94, 1.0, r)) * 0.36;
      float fill    = clamp(uRect.x, 0.0, 1.0);
      float ef      = 1.0 - (1.0 - fill) * (1.0 - fill);
      float dotRad  = ef * 0.84;
      float dotA    = smoothstep(0.01, 0.10, fill) * (1.0 - smoothstep(max(0.0, dotRad - 0.07), dotRad + 0.03, r));
      float whiteA  = clamp(max(ringA, dotA), 0.0, 1.0);
      float finalA  = clamp(max(whiteA, haloA), 0.0, 1.0);
      vec3 col      = mix(vec3(0.05), vec3(1.0), clamp(whiteA / max(finalA, 0.001), 0.0, 1.0));
      c = vec4(col, finalA);
    } else {
      c = vec4(mix(vec3(1.0), vec3(0.12), smoothstep(0.68, 0.82, r)), 1.0 - smoothstep(0.88, 1.0, r));
    }
  }
  if (uMode == 3) { float r = length(vUV * 2.0 - 1.0); c = vec4(vCol.rgb, vCol.a * (1.0 - smoothstep(0.82, 1.0, r))); }
  if (uMode == 4) {   // soft rounded rectangle: quad size uRect.xy, window half size uRect.zw (metres) — clearly visible dark faded outline for BOTH v41 & v57
    vec2 p = (vUV - 0.5) * uRect.xy;
    vec2 q = abs(p) - (uRect.zw - vec2(0.04));
    float d = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - 0.04;
    float a = 1.0 - smoothstep(-0.06, 0.06, d);
    float rim = (1.0 - smoothstep(0.0, 0.028, abs(d + 0.01))) * 0.42;
    c = vec4(vCol.rgb, clamp(vCol.a * a + rim, 0.0, 0.72));
  }
  if (uMode == 5) {   // Authentic Meta Quest v57 Near/Tablet Mode frosted glass grab bezel: soft inner fade + hand-proximity spotlight!
    vec2 p = vec2(vUV.x - 0.5, 0.5 - vUV.y) * uRect.xy;
    vec2 oh = uRect.xy * 0.5;
    float rOut = 0.036;
    vec2 qo = abs(p) - (oh - vec2(rOut));
    float dOut = length(max(qo, 0.0)) + min(max(qo.x, qo.y), 0.0) - rOut;
    float rIn = 0.018;
    vec2 qi = abs(p) - (uRect.zw - vec2(rIn));
    float dIn = length(max(qi, 0.0)) + min(max(qi.x, qi.y), 0.0) - rIn;
    // Soft feathered inner fade + crisp softly antialiased outer edge (never a harsh cutout ring!)
    float outerMask = 1.0 - smoothstep(-0.005, 0.002, dOut);
    float innerFade = smoothstep(-0.003, 0.018, dIn);
    float inBezel = outerMask * innerFade;
    float outerRim = (1.0 - smoothstep(0.0, 0.0045, abs(dOut + 0.002))) * inBezel;
    // Local radial spotlight around the user's hand / pointer (uHot.xy = local coords, uHot.z = spot strength, uHot.w = full-ring drag glow)
    float distH = length(p - uHot.xy);
    float spot = (1.0 - smoothstep(0.04, 0.24, distH)) * uHot.z;
    float localMask = max(spot, uHot.w * 0.72);
    // Subtle stippled micro-dot grip pattern only near hand/drag on left & right bezel edges
    float sideMask = smoothstep(uRect.zw.x - 0.002, uRect.zw.x + 0.012, abs(p.x)) * (1.0 - smoothstep(uRect.zw.y - 0.03, uRect.zw.y + 0.01, abs(p.y)));
    vec2 cell = fract(p * 185.0) - 0.5;
    float dotG = (1.0 - smoothstep(0.18, 0.30, length(cell))) * sideMask * 0.34;
    float a = inBezel * localMask * (vCol.a + outerRim * 0.36 + dotG);
    vec3 col = mix(vCol.rgb, vec3(1.0), outerRim * 0.45 + dotG * 0.5);
    c = vec4(col, clamp(a, 0.0, 0.90));
  }
  if (uMode == 6) {   // Exact Oculus 1.43 laser.glfx UIDrawLaserHead: parabolic glowing laser origin tip
    float parab = 4.0 * (vUV.y - 0.5) * (vUV.y - 0.5);
    float headMask = smoothstep(parab - 0.14, parab + 0.06, vUV.x);
    float dy = abs(vUV.y - 0.5) * 2.0;
    float core = 1.0 - smoothstep(0.18, 0.55, dy);
    float glow = (1.0 - smoothstep(0.25, 1.0, dy)) * 0.45;
    vec3 col = mix(vCol.rgb, vec3(1.0), core * 0.55);
    c = vec4(col, vCol.a * headMask * clamp(core + glow, 0.0, 1.0));
  }
  if (uMode == 7) {   // Exact Oculus 1.43 laser.glfx UIDrawLaserTail: 3-stop u_tipColor -> u_midColor -> u_endColor gradient + silky core & glow
    float t = clamp(vUV.x, 0.0, 1.0);
    vec4 ramp = (t < 0.5) ? mix(vCol, uRect, t * 2.0) : mix(uRect, uHot, (t - 0.5) * 2.0);
    float dy = abs(vUV.y - 0.5) * 2.0;
    float core = 1.0 - smoothstep(0.16, 0.46, dy);
    float glow = (1.0 - smoothstep(0.22, 1.0, dy)) * 0.44;
    vec3 col = mix(ramp.rgb, vec3(0.95, 0.99, 1.0), core * 0.48);
    c = vec4(col, ramp.a * clamp(core + glow, 0.0, 1.0));
  }
  if (uMode == 8) {   // Real zero-distortion circular peripheral FOV aperture mask (uRect.x = inner radius, uRect.y = outer radius)
    float r = length(vUV * 2.0 - 1.0);
    float fa = smoothstep(uRect.x, uRect.y, r);
    c = vec4(0.0, 0.0, 0.0, fa);
  }
  c.a *= uAlpha;
  if (uMode == 2) o = vec4(c.rgb, 1.0); else o = vec4(c.rgb * c.a, c.a);
})GLSL";

static const char SH_12006b[] = R"GLSL(#version 300 es
precision highp float;
in vec2 vUV;
uniform float uAlpha;
uniform float uHover;
uniform vec2 uSize;
out vec4 o;
float sdRoundBox(vec2 p, vec2 b, float r) {
    vec2 q = abs(p) - b + vec2(r);
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}
void main() {
    vec2 halfS = uSize * 0.5;
    vec2 p = (vUV - 0.5) * uSize;
    float rad = halfS.y * 0.96;
    float d = sdRoundBox(p, halfS - vec2(0.001), rad);
    float aa = 1.0 - smoothstep(-0.0015, 0.0015, d);
    if (aa < 0.002) discard;
    // Exact VrShell window grab bar look: 0xCCF0F0F0 idle -> crisp pure 0xFFFFFFFF hovered/grabbed
    float opa = mix(0.80, 1.0, uHover) * uAlpha * aa;
    vec3 col = mix(vec3(0.941, 0.941, 0.941), vec3(1.0, 1.0, 1.0), uHover);
    o = vec4(col * opa, opa);
})GLSL";

static const char SH_120393[] = R"GLSL(#version 300 es
precision highp float;
in vec3 vN; in vec3 vW; in float vFade; in float vPinch;
uniform vec3 uEye; uniform float uAlpha; uniform int uPass;
uniform vec3 uColorTop; uniform vec3 uColorBottom; uniform float uOpacity;
uniform vec4 uOutline;      // OutlineColor
uniform vec4 uPinch;
uniform int uRiftBlue;      // 1 = Oculus Rift Core 2.0 luminous translucent blue hand shader
uniform int uSrgb;
out vec4 o;
void main() {
  if (uRiftBlue == 1) {
    // Authentic Oculus Rift Core 2.0 AvatarShader.glfx glossy luminous blue hand:
    // Deep rich sapphire-navy shaded core + RSRM studio sky reflection + dual overhead glossy specular + bright white-cyan Fresnel rim
    vec3 N = normalize(vN);
    vec3 V = normalize(uEye - vW);
    float ndv = clamp(abs(dot(V, N)), 0.0, 1.0);
    vec3 L1 = normalize(vec3(0.30, 0.90, 0.42));
    vec3 L2 = normalize(vec3(-0.55, 0.48, 0.68));
    float wrap1 = clamp((dot(N, L1) + 0.28) / 1.28, 0.0, 1.0);
    float wrap2 = clamp((dot(N, L2) + 0.22) / 1.22, 0.0, 1.0);
    // Deep rich navy-cobalt shadow -> vivid Oculus sapphire midtone
    vec3 shadowBlue = vec3(0.012, 0.095, 0.30);
    vec3 midBlue    = vec3(0.035, 0.35, 0.84);
    vec3 litBlue    = vec3(0.09, 0.56, 0.98);
    vec3 body = mix(shadowBlue, midBlue, pow(wrap1, 0.85) * 0.86 + wrap2 * 0.24);
    body = mix(body, litBlue, pow(wrap1, 2.1) * 0.52);
    // AvatarShader.glfx SAMPLE_MODE_RSRM studio hemisphere reflection
    vec3 R = reflect(-V, N);
    float skyRefl = smoothstep(0.10, 0.92, R.y * 0.5 + 0.5);
    body += vec3(0.14, 0.48, 0.82) * skyRefl * (0.34 + 0.44 * (1.0 - ndv));
    // Glossy ceramic/glass Blinn-Phong shine on knuckles, fingers, and palm
    vec3 H1 = normalize(L1 + V);
    vec3 H2 = normalize(L2 + V);
    float specTight = pow(max(dot(N, H1), 0.0), 42.0) * 0.95 + pow(max(dot(N, H2), 0.0), 26.0) * 0.42;
    float specBroad = pow(max(dot(N, H1), 0.0), 10.0) * 0.26;
    body += vec3(0.86, 0.97, 1.00) * specTight + vec3(0.30, 0.78, 1.00) * specBroad;
    // AvatarShader.glfx MASK_TYPE_FRESNEL luminous sky-white-cyan rim glow
    float fres      = pow(1.0 - ndv, 2.05);
    float fresSharp = pow(1.0 - ndv, 4.0);
    vec3 c = mix(body, vec3(0.44, 0.88, 1.00), fres * 0.78);
    c = mix(c, vec3(0.94, 0.99, 1.00), fresSharp * 0.88);
    // Subtle luminous boost near fingertips on pinch/click
    float pinchGlow = clamp(1.0 - vPinch, 0.0, 1.0) * uPinch.w;
    c += vec3(0.36, 0.84, 1.00) * pinchGlow * 0.42;
    if (uSrgb == 1) c = pow(max(c, vec3(0.0)), vec3(2.2));
    float a = mix(0.93, 1.00, fres) * vFade * uAlpha;
    o = vec4(c * a, a);
    return;
  }
  if (uPass == 0) {
    vec3 normal = normalize(vN), view = normalize(uEye - vW);
    float fresnel = pow(max(1.0 - dot(view, normal), 0.0), 0.32);
    vec3 c = mix(uColorTop, uColorBottom, fresnel);
    float a = uOpacity * vFade * uAlpha;
    o = vec4(c * a, a);
  } else {
    float pinchGlow = clamp(1.0 - vPinch, 0.0, 1.0) * uPinch.w;
    float a = uOutline.a + 0.2 * uPinch.w;   // global opacity shift
    a += (1.0 - a) * pinchGlow;              // pinch opacity gradient
    a *= vFade * uAlpha;
    o = vec4(uOutline.rgb * a, a);
  }
})GLSL";

static const char SH_121337[] = R"GLSL(#version 300 es
precision mediump float;
in vec2 vUV;
uniform sampler2D uTex;
out vec4 o;
void main() { o = vec4(texture(uTex, vUV).rgb, 1.0); })GLSL";

static const char SH_1216d3[] = R"GLSL(#version 300 es
precision highp float;
in vec2 vUV;
uniform sampler2D uTex;
uniform float uAlpha;
uniform float uHover;
uniform vec2 uSize;
uniform float uEditorMode;
out vec4 o;
float sdRoundBox(vec2 p, vec2 b, float r) {
    vec2 q = abs(p) - b + vec2(r);
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}
void main() {
    vec2 halfS = uSize * 0.5;
    vec2 p = (vUV - 0.5) * uSize;
    float rOut = mix(0.036, 0.022, uEditorMode);
    float dOuter = sdRoundBox(p, halfS, rOut);
    if (dOuter > 0.002) discard;
    // Home Mirror: crisp 18mm anodized bezel; Avatar Editor: clean frameless rounded studio mirror matching official Quest UI!
    float bezel = mix(0.018, 0.002, uEditorMode);
    float dGlass = sdRoundBox(p, halfS - vec2(bezel), max(0.004, rOut - bezel * 0.75));
    vec2 sampleUV = vec2(vUV.x, 1.0 - vUV.y);
    vec3 refl = texture(uTex, sampleUV).rgb;
    float edgeVign = smoothstep(-0.025, 0.0, dGlass) * mix(0.10, 0.03, uEditorMode);
    float sheen = smoothstep(0.22, 0.0, abs((vUV.x * 0.7 + vUV.y * 0.45) - 0.48)) * mix(0.025, 0.008, uEditorMode);
    vec3 glass = refl * (1.0 - edgeVign) + vec3(0.85, 0.92, 1.0) * sheen;
    vec3 rimBase = mix(vec3(0.11, 0.12, 0.145), vec3(0.22, 0.52, 0.96), uHover * 0.88);
    float innerEdge = (1.0 - smoothstep(0.0, 0.005, abs(dGlass))) * (0.36 + 0.46 * uHover);
    float outerEdge = (1.0 - smoothstep(-0.006, 0.0, dOuter)) * 0.18;
    vec3 rimCol = mix(rimBase + vec3(0.75, 0.86, 1.0) * (innerEdge + outerEdge), vec3(0.24, 0.28, 0.31), uEditorMode);
    float rimMask = smoothstep(-0.0020, 0.0020, dGlass);
    vec3 col = mix(glass, rimCol, rimMask);
    float aa = 1.0 - smoothstep(-0.0025, 0.002, dOuter);
    float a = aa * uAlpha;
    o = vec4(col * a, a);
})GLSL";
