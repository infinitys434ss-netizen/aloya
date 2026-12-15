#ifndef ALOYA_MSDF_GLSL
#define ALOYA_MSDF_GLSL

float aloya_median(float r, float g, float b) {
    return max(min(r, g), min(max(r, g), b));
}
float aloya_msdf_coverage(sampler2D atlas, vec2 uv, float pxRange, float bias) {
    vec3 msd = texture(atlas, uv).rgb;
    float sd = aloya_median(msd.r, msd.g, msd.b);

    vec2 unitRange = vec2(pxRange) / vec2(textureSize(atlas, 0));
    vec2 screenTexSize = vec2(1.0) / max(fwidth(uv), vec2(1e-6));
    float screenPxRange = max(0.5 * dot(unitRange, screenTexSize), 1.0);

    float screenPxDistance = screenPxRange * (sd - 0.5 + bias);
    return clamp(screenPxDistance + 0.5, 0.0, 1.0);
}

#endif
