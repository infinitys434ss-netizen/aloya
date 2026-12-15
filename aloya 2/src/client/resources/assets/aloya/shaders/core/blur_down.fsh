#version 330
#extension GL_ARB_separate_shader_objects : require

// Dual Kawase, проход вниз: 5 билинейных выборок на половинном разрешении.
uniform sampler2D Sampler0;

layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

void main() {
    vec2 h = 1.0 / vec2(textureSize(Sampler0, 0));
    vec3 c = texture(Sampler0, texCoord).rgb * 4.0;
    c += texture(Sampler0, texCoord + vec2(-h.x, -h.y)).rgb;
    c += texture(Sampler0, texCoord + vec2(h.x, -h.y)).rgb;
    c += texture(Sampler0, texCoord + vec2(-h.x, h.y)).rgb;
    c += texture(Sampler0, texCoord + vec2(h.x, h.y)).rgb;
    fragColor = vec4(c * 0.125, 1.0);
}
