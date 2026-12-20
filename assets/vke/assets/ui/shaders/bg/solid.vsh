#version 450

#include("vke:assets/ui/shaders/bg/bg.gdef")

layout(location=0) out flat int f_clipIdx;
layout(location=1) out flat vec4 f_color;
layout(location=2) out vec2 f_local;

layout (push_constant) uniform SolidData {
    vec4 color;
    vec2 resolution;
} solidData;

void main() {
    f_clipIdx = gl_InstanceIndex;

    vec4 pos = pos(f_clipIdx, gl_VertexIndex);

    f_color = solidData.color;
    f_local = pos.xy;

    vec2 ndc = pos.zw / solidData.resolution - 1.0;

    Clip clip = clipInstance(f_clipIdx);
    gl_Position = vec4(ndc, clip.z, 1.0);
}