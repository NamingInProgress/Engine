#version 450

#include("vke:assets/ui/shaders/ui/ui_sets.gdef")

//136

layout(location=0) out flat int f_clipIdx;
layout(location=1) out flat int f_nStops;
layout(location=2) out flat vec4 f_from;
layout(location=3) out flat vec4 f_to;
layout(location=4) out flat float f_angle;
layout(location=5) out vec2 f_local;
layout(location=6) out flat int f_stopOffset;

struct Gradient {
    vec4 from;
    vec4 to;
    float angle;
    int nStops;
    int stopOffset;
};

layout (set = 3, binding = 0) readonly buffer GradientData {
    #DefaultSize(1024)
    Gradient gradients[];
} u_UiBgGradientData;

void main() {
    Gradient gradientData = u_UiBgGradientData.gradients[gl_InstanceIndex];

    f_clipIdx = gl_InstanceIndex;
    f_nStops = gradientData.nStops;
    f_from = gradientData.from;
    f_to = gradientData.to;
    f_angle = gradientData.angle;
    f_stopOffset = gradientData.stopOffset;

    vec4 pos = pos(f_clipIdx, gl_VertexIndex);

    f_local = pos.xy;

    vec2 ndc = pos.zw / p_UiPush.resolution * 2.0 - 1.0;

    Clip clip = clipInstance(f_clipIdx);
    gl_Position = vec4(ndc, clip.z, 1.0);
}