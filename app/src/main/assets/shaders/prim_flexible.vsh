attribute vec4 vPosition;
uniform mat4 uMVPMatrix;
// BUILD 9.95: sun shadow receiver matrix (bias*ortho*
// light view); identity-equivalent when shadows off
// (fragment factor is gated by uShadowEnabled).
uniform highp mat4 uShadowMatrix;
uniform mat4 uObjWorldMatrix;
uniform mat4 uTexMatrix;
uniform vec4 uObjCoordScale;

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

uniform mat4 uSectionMatrices[9];
uniform int uNumSectionMatrices;

void main() {

	int fSection = int (ceil ((vPosition.z + 0.5) * float(uNumSectionMatrices - 1)));
	int section;
	if (fSection < 0)
		section = 0;
	else if (fSection > (uNumSectionMatrices - 1))
		section = uNumSectionMatrices - 1;
	else
		section = fSection;

	mat4 sectionMatrix = uSectionMatrices[section];

    vec4 worldPos = uObjWorldMatrix * ((sectionMatrix * vPosition) * uObjCoordScale);
    gl_Position = uMVPMatrix * worldPos;
    vShadowCoord = uShadowMatrix * worldPos;
    vWorldPosition = worldPos.xyz;
    vBaseColor = vColor;
    vTexCoordRaw = vTexCoord;
    vTexCoordOut = vec2 (uTexMatrix * vec4 (vTexCoord, 0.0, 1.0));

    vec3 worldNormal = normalize (vec3 (uObjWorldMatrix * (sectionMatrix * vec4 (vNormal, 0.0))));
    lowp vec3 sunColor = LightDiffuseColor * max (dot (worldNormal, normalize (-LightDiffuseDir)), 0.0);
    lowp vec3 lightColor = sunColor + LightAmbientColor;
    vSunColor = min (lightColor, 1.0) - min (LightAmbientColor, 1.0);

    vWorldNormal = worldNormal;
    vLightColor = vColor * vec4 (min (lightColor, 1.0), 1.0);
}
