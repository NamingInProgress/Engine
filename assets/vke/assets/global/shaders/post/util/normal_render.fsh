#version 450

layout (location = 0) in vec2 uv;

layout (location = 0) out vec4 FragColor;

#include("vke:assets/global/shaders/vke_sets.gdef")

layout (set = 2, binding = 0) uniform sampler2D u_NormalTex;

void main() {
    vec3 normal = vktexture(u_NormalTex, uv).rgb;

    // Remap [-1, 1] to [0, 1]
    vec3 color = normal * 0.5 + 0.5;

    FragColor = vec4(color, 1.0);
}