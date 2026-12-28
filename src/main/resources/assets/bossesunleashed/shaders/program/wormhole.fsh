#version 330

//https://github.com/Godlander/raytracing

uniform sampler2D DiffuseSampler;
uniform sampler2D DepthSampler;

uniform mat4 ProjectionMatrix;
uniform mat4 ViewMatrix;

uniform ivec2 iResolution;
uniform vec2 OutSize;

in vec2 texCoord;
in vec4 near_4;
in vec4 far_4;

out vec4 fragColor;

const float inf = uintBitsToFloat(0x7F800000u);

#define OUTER_RADIUS 10.0
#define INNER_RADIUS 2.0

#define near 0.05
#define far 1000.0
float linearizeDepth(float depth) {
    float z = depth * 2.0 - 1.0;
    return (2.0 * near * far) / (far + near - z * (far - near));
}

#define iterations 17
#define formuparam 0.53

#define volsteps 20
#define stepsize 0.1

#define brightness 0.0015
#define darkmatter 0.300
#define distfading 0.730
#define saturation 0.850

float sphereHit(vec3 ro, vec3 rd, float r) {
    float b = dot(rd, ro);
    float c = dot(ro, ro) - r * r;
    float d = b * b - c;
    if (d < 0.0) return inf;
    float sd = sqrt(d);
    float t0 = -b - sd;
    float t1 = -b + sd;
    if (t0 > 0.0) return t0;
    if (t1 > 0.0) return t1;
    return inf;
}

vec2 wormholeCenterUV() {
    vec4 clip = ProjectionMatrix * ViewMatrix * vec4(0.0, 0.0, 0.0, 1.0);
    if (clip.w <= 0.0) return vec2(0.5);
    return clip.xy / clip.w * 0.5 + 0.5;
}

vec3 sampleRefracted(vec2 centerUV, float tOuter, vec3 ro, vec3 rd) {
    vec2 centered = texCoord - centerUV;
    centered.x *= float(iResolution.x) / float(iResolution.y);
    float screenDist = length(centered);
    vec2 dir = screenDist > 0.001 ? normalize(centered) * 0.5 : vec2(0.5, 0.0);

    vec3 planeNormal = length(ro) > 0.001 ? normalize(ro) : normalize(-rd);
    float denom = dot(rd, planeNormal);
    float planeDist = abs(denom) > 0.001 ? dot(-ro, planeNormal) / denom : 0.0;
    vec3 pos = ro + rd * planeDist;
    float planeIntensity = max(dot(pos, pos), 0.001);
    float lensStrength = (1.0 / planeIntensity) * clamp(1.0 / (tOuter * 0.1 + 0.05), 0.05, 1.0);

    return texture(DiffuseSampler, texCoord - dir * lensStrength).rgb;
}

//same one with starfield.fsh
vec3 sampleVolumetric(vec3 rd, float maindepth) {
    float s = 0.1, fade = 1.0;
    vec3 v = vec3(0.0);
    vec3 from = vec3(1.0, 0.5, 0.5);
    for (int r = 0; r < volsteps; r++) {
        if (s > maindepth) break;
        vec3 p = from + s * rd * 0.5;
        p = abs(p) / max(dot(p, p), 0.0016) - formuparam;
        float pa, a = pa = 0.0;
        for (int i = 0; i < iterations; i++) {
            p = abs(p) / dot(p, p) - formuparam;
            a += abs(length(p) - pa);
            pa = length(p);
        }
        float dm = max(0.0, darkmatter - a * a * 0.001);
        a *= a * a;
        if (r > 6) fade *= 1.0 - dm;
        v += fade;
        v += vec3(s, s * s, s * s * s * s) * a * brightness * fade;
        fade *= distfading;
        s += stepsize;
    }
    v = mix(vec3(length(v)), v, saturation);
    return v * 0.01;
}

vec3 render(vec2 uv, float maindepth, vec3 col, vec3 ro, vec3 rd, vec2 centerUV) {
    float tOuter = sphereHit(ro, rd, OUTER_RADIUS);
    float tInner = sphereHit(ro, rd, INNER_RADIUS);

    if (tOuter >= inf) {
        return col;
    }
    if (tInner < inf) {
        return sampleVolumetric(rd, maindepth);
    }
    return sampleRefracted(centerUV, tOuter, ro, rd);
}

void main() {
    vec3 ro = near_4.xyz / near_4.w;
    vec3 far3 = far_4.xyz / far_4.w;
    vec3 rd = normalize(far3 - ro);

    vec2 uv = texCoord;
    uv.y = clamp(uv.y, 2.0 / OutSize.y, 1.0);
    vec4 image = texture(DiffuseSampler, uv);
    float depth = linearizeDepth(texture(DepthSampler, texCoord).r);

    vec2 centerUV = wormholeCenterUV();
    vec3 color = render(uv, depth, image.rgb, ro, rd, centerUV);
    fragColor = vec4(color, 1.0);
}
