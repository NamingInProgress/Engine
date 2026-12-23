#version 450

#include("vke:assets/ui/shaders/ui/ui_sets.gdef")

layout(location=0) in flat int clipIdx;
layout(location=1) in flat vec4 color;
layout(location=2) in vec2 local;

layout(location=0) out vec4 outColor;

void main() {
    float clip = clip(clipIdx, local);
    if(clip <= 0.0) {
        discard;
    }
    outColor = vec4(color.rgb, color.a * clip);
}