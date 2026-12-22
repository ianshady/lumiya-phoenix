attribute vec4 vPosition;
uniform mat4 uMVPMatrix;
// BUILD 9.95: sun shadow receiver matrix (bias*ortho*
// light view); identity-equivalent when shadows off
// (fragment factor is gated by uShadowEnabled).
uniform highp mat4 uShadowMatrix;
uniform mat4 uObjWorldMatrix;
uniform vec4 uObjCoordScale;

uniform mat4 uJointMatrix[__NUM_BASE_JOINTS__];
uniform int uJointMap[__NUM_BASE_JOINTS__];
uniform int uJointMapLength;
attribute float vWeight;
uniform bool uUseWeight;

attribute vec2 vTexCoord;
// BUILD 9.30: highp transformed UV (vertex highp is
// guaranteed). Repeat (4,-256) puts |v| past 64, where
// mediump interpolation quantizes in whole-tile bands.
varying highp vec2 vTexCoordOut;

attribute vec3 vNormal;
uniform vec4 vColor;

uniform vec3 LightDiffuseDir;
uniform lowp vec3 LightAmbientColor;
uniform lowp vec3 LightDiffuseColor;

varying lowp vec4 vLightColor;
// BUILD 9.95: separable direct-sun diffuse component
// (post-clamp) so the fragment shadow factor can
// attenuate sun only, never ambient/fullbright.
varying lowp vec3 vSunColor;
varying highp vec4 vShadowCoord;

varying lowp vec4 vBaseColor;
varying mediump vec3 vWorldNormal;
varying mediump vec3 vWorldPosition;
varying mediump vec2 vTexCoordRaw;

void main() {

    float fIndex = floor (vWeight);
    float vertexWeight = vWeight - fIndex;
    int vIndex = int (fIndex) - 1;

    int bone1_id = uJointMap [vIndex];
    int bone2_id = uJointMap [vIndex + 1];

    mat4 blendMatrix = uUseWeight ? (uJointMatrix[bone1_id] * (1.0 - vertexWeight) + uJointMatrix[bone2_id] * vertexWeight) : mat4 (1.0);

	vec4 worldPos = uObjWorldMatrix * blendMatrix * vPosition;
	gl_Position = uMVPMatrix * worldPos;
    vShadowCoord = uShadowMatrix * worldPos;
	vWorldPosition = worldPos.xyz;
	vBaseColor = vColor;
	vTexCoordRaw = vTexCoord;
    vTexCoordOut = vTexCoord;

    vec3 worldNormal = normalize (vec3 (uObjWorldMatrix * blendMatrix * vec4 (vNormal, 0.0)));
    vWorldNormal = worldNormal;
    lowp vec3 sunColor = LightDiffuseColor * max (dot (worldNormal, normalize (-LightDiffuseDir)), 0.0);
    lowp vec3 lightColor = sunColor + LightAmbientColor;
    vSunColor = min (lightColor, 1.0) - min (LightAmbientColor, 1.0);

    vLightColor = vColor * vec4 (min (lightColor, 1.0), 1.0);
}
