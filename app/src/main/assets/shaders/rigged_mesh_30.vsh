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

layout(std140) uniform RiggingData {
    int jointMap[__MAX_RIGGED_MESH_JOINTS__];
    mat4 jointMatrices[__MAX_RIGGED_MESH_JOINTS__];
};

layout(std140) uniform AnimationData {
    mat4 uJointMatrix [__MAX_RIGGED_MESH_BONES__];
};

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

#ifdef __ADRENO__

    mat4 matSum = uJointMatrix[jointMap[vJoint[0]]] * jointMatrices[vJoint[0]] * vWeight[0];
    matSum += uJointMatrix[jointMap[vJoint[1]]] * jointMatrices[vJoint[1]] * vWeight[1];
    matSum += uJointMatrix[jointMap[vJoint[2]]] * jointMatrices[vJoint[2]] * vWeight[2];
    matSum += uJointMatrix[jointMap[vJoint[3]]] * jointMatrices[vJoint[3]] * vWeight[3];

#else

    mat4 matSum = mat4 (0.0);
    int i;

    for (i = 0; i < 4 && vWeight[i] != 0.0; i++) {
        matSum += uJointMatrix[jointMap[vJoint[i]]] * jointMatrices[vJoint[i]] * vWeight[i];
    }


#endif

    mat4 finalMatrix = uObjWorldMatrix * matSum * uBindShapeMatrix;

    vec4 worldPos = finalMatrix * vPosition;
    gl_Position = uMVPMatrix * worldPos;
    vShadowCoord = uShadowMatrix * worldPos;
    vWorldPosition = worldPos.xyz;
    vBaseColor = vColor;
    vTexCoordRaw = vTexCoord;

    mat4 normalMatrix = transpose (inverse (finalMatrix));
	vec3 worldNormal = normalize (vec3 (normalMatrix * vec4 (vNormal, 0.0)));

    vTexCoordOut = vec2 (uTexMatrix * vec4 (vTexCoord, 0.0, 1.0));

  	lowp vec3 sunColor = LightDiffuseColor * max (dot (worldNormal, normalize (-LightDiffuseDir)), 0.0);
    lowp vec3 lightColor = sunColor + LightAmbientColor;
    vSunColor = min (lightColor, 1.0) - min (LightAmbientColor, 1.0);
	vWorldNormal = worldNormal;
	vLightColor = vColor * vec4 (min (lightColor, 1.0), 1.0);

}
