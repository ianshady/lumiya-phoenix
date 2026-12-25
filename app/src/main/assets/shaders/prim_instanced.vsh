attribute vec4 vPosition;
uniform mat4 uMVPMatrix;
// BUILD 9.95: sun shadow receiver matrix (bias*ortho*
// light view); identity-equivalent when shadows off
// (fragment factor is gated by uShadowEnabled).
uniform highp mat4 uShadowMatrix;
// BUILD 9.129 cross-object instancing: per-instance
// object world matrix (columns) + object scale,
// replacing the uObjWorldMatrix / uObjCoordScale
// uniforms of prim.vsh. Everything else -- varyings,
// precisions, lighting math -- is prim.vsh verbatim,
// so prim_opaque.fsh links unchanged and the
// cross-stage precision fence holds.
attribute vec4 iObjWorld0;
attribute vec4 iObjWorld1;
attribute vec4 iObjWorld2;
attribute vec4 iObjWorld3;
attribute vec4 iObjCoordScale;
uniform mat4 uTexMatrix;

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
    mat4 objWorldMatrix = mat4(iObjWorld0, iObjWorld1,
            iObjWorld2, iObjWorld3);
    vec4 worldPos = objWorldMatrix * (vPosition * iObjCoordScale);
    gl_Position = uMVPMatrix * worldPos;
    vShadowCoord = uShadowMatrix * worldPos;
    vWorldPosition = worldPos.xyz;
    vBaseColor = vColor;
    vTexCoordRaw = vTexCoord;
    vTexCoordOut = vec2 (uTexMatrix * vec4 (vTexCoord, 0.0, 1.0));

    // BUILD 9.99 wedge: uObjWorldMatrix is rotation +
    // translation only; object scale rides uObjCoordScale
    // (position above). The normal transform must be the
    // inverse-transpose (Firestorm normal_matrix), i.e.
    // divide by scale before rotating -- rotation-only
    // skewed diagonal/corner normals toward the long axis
    // on non-uniformly scaled furniture, splitting quad
    // shading along the triangulation diagonal.
    vec3 worldNormal = normalize (vec3 (objWorldMatrix * vec4 (vNormal / max(iObjCoordScale.xyz, vec3(0.0001)), 0.0)));
    lowp vec3 sunColor = LightDiffuseColor * max (dot (worldNormal, normalize (-LightDiffuseDir)), 0.0);
    lowp vec3 lightColor = sunColor + LightAmbientColor;
    vSunColor = min (lightColor, 1.0) - min (LightAmbientColor, 1.0);

    vWorldNormal = worldNormal;
    vLightColor = vColor * vec4 (min (lightColor, 1.0), 1.0);
}
