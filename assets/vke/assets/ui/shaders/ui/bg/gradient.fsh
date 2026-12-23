//full credit goes to chatgpt for this one :pray: :wilted_rose:

#version 450

#include("vke:assets/ui/shaders/ui/ui_sets.gdef")
//137

layout(location=0) in flat int clipIdx;
layout(location=1) in flat int nStops;
layout(location=2) in flat vec4 from;
layout(location=3) in flat vec4 to;
layout(location=4) in flat float angle;
layout(location=5) in vec2 local;
layout(location=6) in flat int stopOffset;

layout(location=0) out vec4 outColor;

struct ColorStop {
    vec4 color;
    float pos;
    float _p0;
    float _p1;
    float _p2;
};

layout(set = 2, binding = 2, std430) readonly buffer GradientBuffer {
    #DefaultSize(8)
    ColorStop stops[];
} u_GradientBuffer;

float getGradientT(vec2 pos, vec2 size, float rad) {
    vec2 dir = vec2(cos(rad), sin(rad));
    vec2 center = size * 0.5;
    vec2 rel = pos - center;

    float halfSpan = max(dot(abs(dir), center), 1e-5);
    return clamp(0.5 + dot(rel, dir) / (2.0 * halfSpan), 0.0, 1.0);
}

vec4 evalSegment(float posA, vec4 colA, float posB, vec4 colB, float t) {
    float span = posB - posA;
    if (span <= 1e-6) {
        return colB;
    }
    return mix(colA, colB, clamp((t - posA) / span, 0.0, 1.0));
}

vec4 sampleGradient(float t) {
    t = clamp(t, 0.0, 1.0);

    if (nStops <= 0) {
        return mix(from, to, t);
    }

    ColorStop first = u_GradientBuffer.stops[stopOffset];
    if (t <= first.pos) {
        return evalSegment(0.0, from, first.pos, first.color, t);
    }

    for (int i = 1; i < nStops; i++) {
        ColorStop a = u_GradientBuffer.stops[stopOffset + i - 1];
        ColorStop b = u_GradientBuffer.stops[stopOffset + i];
        if (t <= b.pos) {
            return evalSegment(a.pos, a.color, b.pos, b.color, t);
        }
    }

    ColorStop last = u_GradientBuffer.stops[stopOffset + nStops - 1];
    return evalSegment(last.pos, last.color, 1.0, to, t);
}

void main() {
    float clip = clip(clipIdx, local);
    if (clip <= 0.0) {
        discard;
    }

    Clip ci = clipInstance(clipIdx);
    vec2 size = max(ci.area.zw, vec2(1e-5));
    float t = getGradientT(local, size, angle);
    vec4 color = sampleGradient(t);

    outColor = vec4(color.rgb, color.a * clip);
}