#version 450

#include("vke:assets/global/shaders/vke_sets.gdef")

layout(set = 2, binding = 0) uniform sampler2D u_ColorTex;
layout(set = 2, binding = 1) uniform sampler2D u_NormalTex;
layout(set = 2, binding = 2) uniform sampler2D u_DepthTex;

layout(location = 0) in vec2 fUV;
layout(location = 0) out vec4 outColor;

vec3 reconstructViewSpace(vec2 uv, float depth) {
    vec4 clip = vec4(uv * 2.0 - 1.0, depth, 1.0);
    vec4 view = frameData.camera.inverse_projection * clip;
    return view.xyz / view.w;
}

bool inScreen(vec2 uv) {
    return all(greaterThanEqual(uv, vec2(0.0))) && all(lessThanEqual(uv, vec2(1.0)));
}

float interleavedGradientNoise(vec2 pixelPos) {
    vec3 magic = vec3(0.06711056, 0.00583715, 52.9829189);
    return fract(magic.z * fract(dot(pixelPos, magic.xy)));
}

void main() {
    const int MAX_STEPS = 512;
    const int BINARY_STEPS = 5;
    const float PIXEL_STRIDE = 1.0;
    const float MAX_DISTANCE = 25.0;
    const float THICKNESS = 0.18;
    const float NORMAL_BIAS = 0.005;

    vec4 baseColor = vktexture(u_ColorTex, fUV);
    float originDepth = vktexture(u_DepthTex, fUV).r;

    // Skip sky/background pixels
    if (originDepth >= 1.0 - 1e-6) {
        outColor = baseColor;
        return;
    }

    // Normals are only needed at the reflecting surface to compute R
    vec3 rawNormal = vktexture(u_NormalTex, fUV).xyz;
    if (dot(rawNormal, rawNormal) < 1e-6) {
        outColor = baseColor;
        return;
    }

    vec3 P = reconstructViewSpace(fUV, originDepth);
    vec3 V = normalize(-P);
    vec3 N = normalize(mat3(frameData.camera.view) * rawNormal);
    vec3 R = reflect(-V, N);

    // Fade out rays pointing steeply back toward the camera
    float facingFade = 1.0 - smoothstep(0.4, 0.85, R.z);
    if (facingFade <= 0.0) {
        outColor = baseColor;
        return;
    }

    vec3 rayOrigin = P + N * (NORMAL_BIAS * max(1.0, -P.z * 0.15));

    float maxDist = MAX_DISTANCE;
    if (R.z > 0.0) {
        maxDist = min(maxDist, (-0.05 - rayOrigin.z) / R.z);
    }
    if (maxDist <= 0.0) {
        outColor = baseColor;
        return;
    }

    vec3 rayEnd = rayOrigin + R * maxDist;

    vec4 H0 = frameData.camera.projection * vec4(rayOrigin, 1.0);
    vec4 H1 = frameData.camera.projection * vec4(rayEnd, 1.0);

    float k0 = 1.0 / H0.w;
    float k1 = 1.0 / H1.w;

    float Q0z = rayOrigin.z * k0;
    float Q1z = rayEnd.z * k1;

    vec2 texSize = vec2(textureSize(u_DepthTex, 0));
    vec2 uv0 = (H0.xy * k0) * 0.5 + 0.5;
    vec2 uv1 = (H1.xy * k1) * 0.5 + 0.5;

    vec2 P0 = uv0 * texSize;
    vec2 P1 = uv1 * texSize;

    vec2 delta = P1 - P0;
    if (dot(delta, delta) < 0.0001) {
        delta = vec2(0.0001);
    }

    bool permute = abs(delta.y) > abs(delta.x);
    if (permute) {
        P0 = P0.yx;
        P1 = P1.yx;
        delta = delta.yx;
    }

    float stepDir = sign(delta.x);
    float invDx = stepDir / delta.x;

    vec2 dP = vec2(stepDir, delta.y * invDx) * PIXEL_STRIDE;
    float dQz = (Q1z - Q0z) * invDx * PIXEL_STRIDE;
    float dk = (k1 - k0) * invDx * PIXEL_STRIDE;

    float jitter = interleavedGradientNoise(gl_FragCoord.xy);
    vec2 currP = P0 + dP * jitter;
    float currQz = Q0z + dQz * jitter;
    float currK = k0 + dk * jitter;

    float prevRayZ = -currQz / currK;
    float endX = P1.x * stepDir;

    bool hit = false;
    vec2 hitUV = vec2(0.0);
    int hitStep = 0;

    for (int i = 0; i < MAX_STEPS; i++) {
        vec2 prevP = currP;
        float prevQz = currQz;
        float prevK = currK;

        currP += dP;
        currQz += dQz;
        currK += dk;

        if (currP.x * stepDir > endX) {
            break;
        }

        vec2 uv = (permute ? currP.yx : currP.xy) / texSize;
        if (!inScreen(uv)) {
            break;
        }

        float currRayZ = -currQz / currK;
        float rayZMin = min(prevRayZ, currRayZ);
        float rayZMax = max(prevRayZ, currRayZ);
        float stepStartRayZ = prevRayZ;
        prevRayZ = currRayZ;

        float rawDepth = vktexture(u_DepthTex, uv).r;
        if (rawDepth >= 1.0 - 1e-6) {
            continue;
        }

        float sceneZ = -reconstructViewSpace(uv, rawDepth).z;

        if (rayZMax >= sceneZ && rayZMin <= sceneZ + THICKNESS) {
            bool marchingAway = (stepStartRayZ <= currRayZ);
            float tFront = marchingAway ? 0.0 : 1.0;
            float tBack  = marchingAway ? 1.0 : 0.0;

            // currP (t = 1.0) is already confirmed inside the depth slab;
            // anchor bestT here so binary search never falls off thin silhouettes.
            float bestT = 1.0;

            for (int j = 0; j < BINARY_STEPS; j++) {
                float mid = 0.5 * (tFront + tBack);
                vec2 midP = mix(prevP, currP, mid);
                vec2 midUV = (permute ? midP.yx : midP.xy) / texSize;

                float midDepth = vktexture(u_DepthTex, midUV).r;
                if (midDepth >= 1.0 - 1e-6) {
                    // Empty sky is on the prevP (0.0) side; search toward currP (1.0)
                    if (marchingAway) {
                        tFront = mid;
                    } else {
                        tBack = mid;
                    }
                    continue;
                }

                float midSceneZ = -reconstructViewSpace(midUV, midDepth).z;
                float midRayZ = -mix(prevQz, currQz, mid) / mix(prevK, currK, mid);

                if (abs(midRayZ - midSceneZ) <= THICKNESS) {
                    bestT = mid;
                }

                if (midRayZ >= midSceneZ) {
                    tBack = mid;
                } else {
                    tFront = mid;
                }
            }

            vec2 finalP = mix(prevP, currP, bestT);
            vec2 candidateUV = (permute ? finalP.yx : finalP.xy) / texSize;
            float finalDepth = vktexture(u_DepthTex, candidateUV).r;

            if (finalDepth < 1.0 - 1e-6) {
                float finalSceneZ = -reconstructViewSpace(candidateUV, finalDepth).z;
                float finalRayZ = -mix(prevQz, currQz, bestT) / mix(prevK, currK, bestT);
                float finalDif = finalRayZ - finalSceneZ;

                // Pure depth-slab check: no G-buffer normal required at the hit point
                if (finalDif >= -0.02 && finalDif <= THICKNESS) {
                    hit = true;
                    hitUV = candidateUV;
                    hitStep = i;
                    break;
                }
            }
        }
    }

    vec3 contribution = vec3(0.0);
    if (hit) {
        vec2 edgeNDC = abs(hitUV * 2.0 - 1.0);
        float edgeFade = 1.0 - smoothstep(0.85, 1.0, max(edgeNDC.x, edgeNDC.y));
        float distFade = 1.0 - smoothstep(0.75, 1.0, float(hitStep) / float(MAX_STEPS));

        contribution = vktexture(u_ColorTex, hitUV).rgb * (edgeFade * distFade * facingFade);
    }

    outColor = baseColor + vec4(contribution, 1);
}