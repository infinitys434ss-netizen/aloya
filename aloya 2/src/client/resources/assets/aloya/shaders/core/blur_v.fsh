#version 330
#extension GL_ARB_separate_shader_objects : require

// Гауссиан (11 тапов через билинейку) на самом маленьком уровне цепочки: почти бесплатно, но даёт чистое macOS-размытие.
uniform sampler2D Sampler0;

layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

const float W0 = 0.12479246;
const float O1 = 1.463444, W1 = 0.22149693;
const float O2 = 3.415373, W2 = 0.13754901;
const float O3 = 5.368860, W3 = 0.05833352;
const float O4 = 7.324663, W4 = 0.01688825;
const float O5 = 9.283385, W5 = 0.00333606;

void main() {
    vec2 s = vec2(0.0, 1.0) / vec2(textureSize(Sampler0, 0));
    vec3 c = texture(Sampler0, texCoord).rgb * W0;
    c += (texture(Sampler0, texCoord + s * O1).rgb + texture(Sampler0, texCoord - s * O1).rgb) * W1;
    c += (texture(Sampler0, texCoord + s * O2).rgb + texture(Sampler0, texCoord - s * O2).rgb) * W2;
    c += (texture(Sampler0, texCoord + s * O3).rgb + texture(Sampler0, texCoord - s * O3).rgb) * W3;
    c += (texture(Sampler0, texCoord + s * O4).rgb + texture(Sampler0, texCoord - s * O4).rgb) * W4;
    c += (texture(Sampler0, texCoord + s * O5).rgb + texture(Sampler0, texCoord - s * O5).rgb) * W5;
    fragColor = vec4(c, 1.0);
}
