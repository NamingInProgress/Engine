#version 450

#include("vke:assets/ui/shaders/ui/ui_sets.gdef")

layout(location=0) out flat int f_clipIdx;
layout(location=1) out flat vec4 f_color;
layout(location=2) out vec2 f_local;

struct Solid {
    vec4 color;
    int transformIdx;
};

layout (set = 3, binding = 0) readonly buffer SolidData {
    #DefaultSize(1024)
    Solid solids[];
} u_UiBgSolidData;

void main() {
    f_clipIdx = gl_InstanceIndex;

    vec4 pos = pos(f_clipIdx, gl_VertexIndex);

    Solid solid = u_UiBgSolidData.solids[gl_InstanceIndex];
    f_color = solid.color;
    f_local = pos.xy;

    vec2 ndc = pos.zw / p_UiPush.resolution * 2.0 - 1.0;

    Clip clip = clipInstance(f_clipIdx);
    gl_Position = vec4(ndc, clip.z, 1.0);
}