#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <aloya:msdf.glsl>

#ifndef ALOYA_PX_RANGE
#define ALOYA_PX_RANGE 6.0
#endif

uniform sampler2D Sampler0;

layout(location = 0) in vec2 texCoord0;
layout(location = 1) in vec4 vertexColor;

layout(location = 0) out vec4 fragColor;

void main() {
    float a = aloya_msdf_coverage(Sampler0, texCoord0, ALOYA_PX_RANGE, 0.0);
    vec4 color = vec4(vertexColor.rgb, vertexColor.a * a) * ColorModulator;
    if (color.a <= 0.002) {
        discard;
    }
    fragColor = color;
}
