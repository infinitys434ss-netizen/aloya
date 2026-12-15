#ifndef ALOYA_LOOK_GLSL
#define ALOYA_LOOK_GLSL

const float ALOYA_TINT_MAX = 0.65;
const float ALOYA_DIM_MAX = 0.75;
const float ALOYA_SHADOW_STEP = 0.05;
const float ALOYA_SATURATION = 1.8;

uint aloya_bits(vec4 color) {
    uvec4 c = uvec4(color * 255.0 + 0.5);
    return (c.a << 24) | (c.r << 16) | (c.g << 8) | c.b;
}

float aloya_radius(uint p) {
    return float(p & 31u);
}

float aloya_hover(uint p) {
    return float((p >> 5) & 31u) / 31.0;
}

vec4 aloya_shade(uint p) {
    return vec4(float((p >> 10) & 127u) / 128.0,
                float((p >> 17) & 63u) / 63.0 * ALOYA_TINT_MAX,
                float((p >> 23) & 63u) / 63.0 * ALOYA_DIM_MAX,
                float((p >> 29) & 7u) * ALOYA_SHADOW_STEP);
}

vec3 aloya_hue(float h) {
    vec3 k = clamp(abs(fract(h + vec3(0.0, 2.0 / 3.0, 1.0 / 3.0)) * 6.0 - 3.0) - 1.0, 0.0, 1.0);
    return mix(vec3(1.0), k, 0.82);
}

vec3 aloya_vibrancy(vec3 c) {
    float l = dot(c, vec3(0.2126, 0.7152, 0.0722));
    return clamp(mix(vec3(l), c, ALOYA_SATURATION), 0.0, 1.0);
}

vec3 aloya_apply(vec3 bg, vec4 shade) {
    return mix(bg, aloya_hue(shade.x), shade.y) * (1.0 - shade.z);
}

#endif
