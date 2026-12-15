#version 330
#extension GL_ARB_separate_shader_objects : require

#include <aloya:look.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in vec2 vLocal;
layout(location = 1) in vec2 vScreenUv;
layout(location = 2) flat in vec2 vUvPerUnit;
layout(location = 3) flat in vec3 vBox;
layout(location = 4) flat in float vState;
layout(location = 5) flat in vec4 vShade;

layout(location = 0) out vec4 fragColor;

const vec3 TINT = vec3(1.0);
const float TINT_A = 0.17;
const float FROST = 0.0;
const float HOVER = 0.05;

void main() {
    vec2 half_ = vBox.xy;
    float r = vBox.z;
    vec2 q = abs(vLocal) - (half_ - vec2(r));
    float d = min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
    float cov = clamp(0.5 - d / max(fwidth(d), 1e-4), 0.0, 1.0);
    if (cov <= 0.0) {
        discard;
    }
    vec3 bg = aloya_apply(aloya_vibrancy(textureLod(Sampler0, vScreenUv, 0.0).rgb), vShade);
    vec3 col = mix(bg, TINT, TINT_A) + FROST + HOVER * vState;
    float ign = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
    col += (ign - 0.5) / 255.0;
    fragColor = vec4(col, cov);
}
