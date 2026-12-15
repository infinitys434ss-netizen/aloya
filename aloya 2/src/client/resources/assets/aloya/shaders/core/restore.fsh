#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D Sampler0;

layout(location = 1) in vec2 vScreenUv;
layout(location = 0) out vec4 fragColor;

void main() {
    fragColor = vec4(textureLod(Sampler0, vScreenUv, 0.0).rgb, 1.0);
}
