#version 330
#extension GL_ARB_separate_shader_objects : require

// Dual Kawase, проход вверх: 8 выборок, тент-фильтр. Убирает блочность и мерцание.
uniform sampler2D Sampler0;

layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

void main() {
    vec2 h = 0.5 / vec2(textureSize(Sampler0, 0));
    vec3 c = texture(Sampler0, texCoord + vec2(-h.x * 2.0, 0.0)).rgb;
    c += texture(Sampler0, texCoord + vec2(0.0, h.y * 2.0)).rgb;
    c += texture(Sampler0, texCoord + vec2(h.x * 2.0, 0.0)).rgb;
    c += texture(Sampler0, texCoord + vec2(0.0, -h.y * 2.0)).rgb;
    c += (texture(Sampler0, texCoord + vec2(-h.x, h.y)).rgb
        + texture(Sampler0, texCoord + vec2(h.x, h.y)).rgb
        + texture(Sampler0, texCoord + vec2(h.x, -h.y)).rgb
        + texture(Sampler0, texCoord + vec2(-h.x, -h.y)).rgb) * 2.0;
    fragColor = vec4(c / 12.0, 1.0);
}
