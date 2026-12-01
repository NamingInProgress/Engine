#version 450

#include("vke:assets/global/shaders/vke_sets.gdef")
#include("vke:assets/global/shaders/util/pbr/cubemap_util.gdef")

layout(set = 2, binding = 0) uniform samplerCube u_Skybox;

layout(push_constant) uniform FaceData {
    int face;
} pc;

layout(location = 0) in vec2 uv;
layout(location = 0) out vec4 outColor;

vec3 importanceSampleCosine(vec2 xi) {
    float phi = 2.0 * PI * xi.x;

    float cosTheta = sqrt(1.0 - xi.y);
    float sinTheta = sqrt(xi.y);

    return vec3(
        cos(phi) * sinTheta,
        sin(phi) * sinTheta,
        cosTheta
    );
}

void main() {
    vec3 normal = getDirection(uv, pc.face);

    vec3 irradiance = vec3(0.0);

    vec3 up = abs(normal.z) < 0.999 ? vec3(0, 0, 1) : vec3(1.0, 0.0, 0.0);
    vec3 right = normalize(cross(normal, up));
    up = normalize(cross(normal, right));

//    float sampleDelta = 0.025;
//    float nr_samples = 0.0;
//
//    for (float phi = 0; phi < 2 * PI; phi += sampleDelta) {
//        for (float theta = 0; theta < 0.5 * PI; theta += sampleDelta) {
//            vec3 tangentSample = vec3(sin(theta) * cos(phi),  sin(theta) * sin(phi), cos(theta));
//
//            vec3 sampleVec = tangentSample.x * right + tangentSample.y * up + tangentSample.z * normal;
//
//            irradiance += handleInvalidValues(texture(u_Skybox, sampleVec).rgb) * cos(theta) * sin(theta);
//            nr_samples++;
//        }
//    }
//
//    irradiance = PI * irradiance * (1.0 / float(nr_samples));

    const uint SAMPLE_COUNT = 8192u;

    for (uint i = 0; i < SAMPLE_COUNT; ++i) {
        vec2 xi = Hammersley(i, SAMPLE_COUNT);

        vec3 localDir = importanceSampleCosine(xi);

        vec3 sampleDir = right * localDir.x + up * localDir.y + normal * localDir.z;

        vec3 radiance = handleInvalidValues(texture(u_Skybox, sampleDir).rgb);
        irradiance += radiance;
    }

    irradiance *= PI / float(SAMPLE_COUNT);

    outColor = vec4(irradiance, 1);
}