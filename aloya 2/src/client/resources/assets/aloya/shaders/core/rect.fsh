#version 330
#extension GL_ARB_separate_shader_objects : require

layout(location = 0) in vec2 vLocal;
layout(location = 1) in vec4 vColor;
layout(location = 2) flat in vec2 vHalf;

layout(location = 0) out vec4 fragColor;

const float MAX_RADIUS = 7.0;

void main() {
    float r = min(min(vHalf.x, vHalf.y), MAX_RADIUS);
    vec2 q = abs(vLocal) - (vHalf - vec2(r));
    float d = min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
    float cov = clamp(0.5 - d / max(fwidth(d), 1e-4), 0.0, 1.0);
    float a = vColor.a * cov;
    if (a <= 0.002) {
        discard;
    }
    fragColor = vec4(vColor.rgb, a);
}
