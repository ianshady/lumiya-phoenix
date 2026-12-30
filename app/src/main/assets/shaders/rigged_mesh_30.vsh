#version 300 es

uniform mat4 uMVPMatrix;
// BUILD 9.95: sun shadow receiver matrix (bias*ortho*
// light view); identity-equivalent when shadows off
// (fragment factor is gated by uShadowEnabled).
uniform highp mat4 uShadowMatrix;
uniform mat4 uObjWorldMatrix;
uniform mat4 uTexMatrix;
uniform vec4 uObjCoordScale;

uniform vec4 vColor;
uniform vec3 LightDiffuseDir;
uniform lowp vec3 LightAmbientColor;
uniform lowp vec3 LightDiffuseColor;

uniform mat4 uBindShapeMatrix;

// BUILD 9.190 Phase 1: CPU skinning palette,
// computed once per joint per pose (Perf9190 /
// MeshRiggingData.SetupBuffers30), replacing the
// per-vertex uJointMatrix[jointMap[vJoint]] *
// jointMatrices[vJoint] products and the
// per-vertex transpose(inverse(finalMatrix)).
// 7 vec4 per used joint: [0..3] columns of
// jointWorld * inverseBind (affine 3x4), [4..6]
// columns of its inverse-transpose 3x3. Only
// used joints are uploaded; vJoint indexes this
// array directly (the old jointMap indirection
// is folded into the CPU palette).
layout(std140) uniform SkinPaletteData {
    vec4 skinPalette[__MAX_RIGGED_MESH_JOINTS__ * 7];
};

uniform mat3 uObjNormalMatrix;
uniform mat3 uBindNormalMatrix;

in vec4 vPosition;
in vec4 vWeight;
in ivec4 vJoint;
in vec2 vTexCoord;
in vec3 vNormal;

// BUILD 9.29: highp transformed UV. A huge TE repeat (the
// convicted face tiles 4x-256) puts |v| past 64, where
// mediump (fp16) interpolation quantizes in whole-tile
// bands. Fragment highp is guaranteed in ES3, so the
// _30 trio takes it unconditionally; the ES2 family
// stays mediump (fragment highp is not guaranteed
// there) -- see build9.29 notes.
out highp vec2 vTexCoordOut;
out lowp vec4 vLightColor;
out lowp vec3 vSunColor;
out highp vec4 vShadowCoord;

out lowp vec4 vBaseColor;
out mediump vec3 vWorldNormal;
out mediump vec3 vWorldPosition;
out mediump vec2 vTexCoordRaw;

void main() {

    // BUILD 9.190: bind-shape first, then blend
    // palette entries. Algebraically the old
    // uObjWorld * (sum w_i * JW_i * IB_i) *
    // uBindShape * vPosition by linearity,
    // zero weights included (palette entries are
    // always finite; identity for unmapped
    // joints, matching the GL20 guard).
    vec4 bindPos = uBindShapeMatrix * vPosition;
    vec3 skinned = vec3 (0.0);
    mat3 normalSum = mat3 (0.0);
    for (int i = 0; i < 4; i++) {
        int base = vJoint[i] * 7;
        float w = vWeight[i];
        skinned += w * (skinPalette[base].xyz * bindPos.x
            + skinPalette[base + 1].xyz * bindPos.y
            + skinPalette[base + 2].xyz * bindPos.z
            + skinPalette[base + 3].xyz * bindPos.w);
        normalSum += w * mat3 (skinPalette[base + 4].xyz,
            skinPalette[base + 5].xyz,
            skinPalette[base + 6].xyz);
    }

    vec4 worldPos = uObjWorldMatrix * vec4 (skinned, 1.0);
    gl_Position = uMVPMatrix * worldPos;
    vShadowCoord = uShadowMatrix * worldPos;
    vWorldPosition = worldPos.xyz;
    vBaseColor = vColor;
    vTexCoordRaw = vTexCoord;

    // BUILD 9.190: blend of per-joint
    // inverse-transposes between the CPU
    // inverse-transposes of bind-shape and
    // object-world. Exact for one influence;
    // the standard approximation for blends
    // (see Perf9190).
    vec3 worldNormal = normalize (uObjNormalMatrix
        * (normalSum * (uBindNormalMatrix * vNormal)));

    vTexCoordOut = vec2 (uTexMatrix * vec4 (vTexCoord, 0.0, 1.0));

  	lowp vec3 sunColor = LightDiffuseColor * max (dot (worldNormal, normalize (-LightDiffuseDir)), 0.0);
    lowp vec3 lightColor = sunColor + LightAmbientColor;
    vSunColor = min (lightColor, 1.0) - min (LightAmbientColor, 1.0);
	vWorldNormal = worldNormal;
	vLightColor = vColor * vec4 (min (lightColor, 1.0), 1.0);

}
