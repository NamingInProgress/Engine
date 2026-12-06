#version 450

layout (location = 0) in vec2 uv;

layout (location = 0) out vec4 FragColor;

#include("vke:assets/global/shaders/vke_sets.gdef")

layout (set = 2, binding = 0) uniform sampler2D u_DepthTex;

float linearizeDepth(float depth) {
    float near = 0.1;
    float far = 1000.0;

    return (near * far) /
    (far - depth * (far - near));
}

void main() {
    float depth = vktexture(u_DepthTex, uv).r;

    float linearDepth = linearizeDepth(depth);

    float normalizedDepth =
    log(linearDepth / 0.1) /
    log(1000 / 0.1);

    FragColor = vec4(vec3(normalizedDepth), 1.0);
}