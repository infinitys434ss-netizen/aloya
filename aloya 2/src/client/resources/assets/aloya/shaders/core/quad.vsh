#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>
#include <aloya:look.glsl>

layout(location = 0) in vec3 Position;
layout(location = 1) in vec2 UV0;
layout(location = 2) in vec4 Color;

layout(location = 0) out vec2 vLocal;
layout(location = 1) out vec2 vScreenUv;
layout(location = 2) flat out vec2 vUvPerUnit;
layout(location = 3) flat out vec3 vBox;
layout(location = 4) flat out float vState;
layout(location = 5) flat out vec4 vShade;

const float PAD = 1.0;

void main() {
    vec4 clip = ProjMat * ModelViewMat * vec4(Position, 1.0);
    gl_Position = clip;
    vec2 ndc = clip.xy / clip.w;
    vScreenUv = ndc * 0.5 + 0.5;
    vUvPerUnit = 0.5 * vec2(ProjMat[0][0], ProjMat[1][1]);
    vLocal = UV0;
    uint bits = aloya_bits(Color);

    vBox = vec3(abs(UV0) - vec2(PAD), aloya_radius(bits));
    vState = aloya_hover(bits);
    vShade = aloya_shade(bits);
}
