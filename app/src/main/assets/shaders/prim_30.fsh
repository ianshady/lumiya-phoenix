#version 300 es

precision mediump float;

uniform sampler2D sTexture;
uniform bool useTexture;
uniform sampler2D sMRTexture;
uniform sampler2D sNormalTexture;
uniform sampler2D sEmissiveTexture;

uniform mat4 uTexMatrixMR;
uniform mat4 uTexMatrixNormal;
uniform mat4 uTexMatrixEmissive;

uniform int uMatMode;
uniform vec3 uCameraPosition;
uniform float uMetallic;
uniform float uRoughness;
uniform vec3 uEmissiveFactor;
uniform vec3 uSpecColor;
uniform float uSpecExponent;
uniform float uEnvIntensity;
uniform float uAlphaCutoff;
uniform float uNormalScale;
uniform bool uUseMRTexture;
uniform bool uUseNormalTexture;
uniform bool uUseEmissiveTexture;
uniform bool uUseSpecTexture;

uniform highp vec3 LightDiffuseDir;
uniform lowp vec3 LightAmbientColor;
uniform lowp vec3 LightDiffuseColor;

// BUILD 9.29: highp transformed UV. A huge TE repeat (the
// convicted face tiles 4x-256) puts |v| past 64, where
// mediump (fp16) interpolation quantizes in whole-tile
// bands. Fragment highp is guaranteed in ES3, so the
// _30 trio takes it unconditionally; the ES2 family
// stays mediump (fragment highp is not guaranteed
// there) -- see build9.29 notes.
in highp vec2 vTexCoordOut;
in lowp vec4 vLightColor;
in lowp vec4 vBaseColor;
in mediump vec3 vWorldNormal;
in mediump vec3 vWorldPosition;
in mediump vec2 vTexCoordRaw;
out lowp vec4 fragmentColor;

vec3 perturbNormal(vec3 N, vec3 pos, vec2 uv) {
    vec3 q0 = dFdx(pos);
    vec3 q1 = dFdy(pos);
    vec2 st0 = dFdx(uv);
    vec2 st1 = dFdy(uv);
    vec3 S = normalize(q0 * st1.t - q1 * st0.t);
    vec3 T = normalize(-q0 * st1.s + q1 * st0.s);
    vec3 mapN = texture(sNormalTexture, uv).xyz * 2.0 - 1.0;
    mapN.xy = mapN.xy * uNormalScale;
    return normalize(mapN.x * S + mapN.y * T + mapN.z * N);
}

void main() {
    vec4 texel = useTexture ? texture(sTexture, vTexCoordOut) : vec4(1.0);
    // BUILD 9.32: selection outline (Fresnel rim, see
    // SelectionOutline). Texel alpha cut preserved from
    // 9.27 so alpha-cut shells outline their shape.
    if (uMatMode == 3) {
        if (useTexture && texel.a < 0.1)
            discard;
        vec3 Nr = normalize(vWorldNormal);
        vec3 Vr = normalize(uCameraPosition - vWorldPosition);
        float rim = pow(1.0 - min(abs(dot(Nr, Vr)), 1.0), 2.5);
        float rimAlpha = 0.85 * rim;
        if (rimAlpha < 0.03)
            discard;
        fragmentColor = vec4(1.0, 0.0, 0.0, rimAlpha);
        return;
    }
    if (uMatMode == 0) {
        lowp vec4 color = useTexture ? (vLightColor * texel) : vLightColor;
        // BUILD 9.30: a staged auto alpha-mask cutoff
        // (0.33) raises the discard floor; -1 keeps the
        // classic branch exactly.
        // BUILD 9.34: the blended discard floor is
        // Firestorm's MINIMUM_ALPHA 0.004, not 0.1 (that
        // is its impostor value). Sheer rigged layers and
        // tattoo ink live in the 0.004-0.1 band once mip
        // averaging has taken its cut; 0.1 deleted them.
        // This shader is the rigged GL30 transparent
        // program only -- prim.fsh (HUD pass 3, world,
        // GL20) keeps 0.1 byte-for-byte, and the selection
        // outline cut above is unchanged.
        if (color.a < max(0.004, uAlphaCutoff))
            discard;
        else
            fragmentColor = color;
        return;
    }
    vec4 base = vBaseColor * texel;
    if (uAlphaCutoff >= 0.0) {
        if (base.a < uAlphaCutoff)
            discard;
    } else if (base.a < 0.004) {
        discard;
    }
    vec3 N = normalize(vWorldNormal);
    vec3 V = normalize(uCameraPosition - vWorldPosition);
    vec3 L = normalize(-LightDiffuseDir);
    vec3 lit;
    if (uMatMode == 1) {
        float metallic = uMetallic;
        float roughness = uRoughness;
        if (uUseMRTexture) {
            vec4 mr = texture(sMRTexture, vec2(uTexMatrixMR * vec4(vTexCoordRaw, 0.0, 1.0)));
            roughness = roughness * mr.g;
            metallic = metallic * mr.b;
        }
        roughness = clamp(roughness, 0.05, 1.0);
        if (uUseNormalTexture) {
            N = perturbNormal(N, vWorldPosition, vec2(uTexMatrixNormal * vec4(vTexCoordRaw, 0.0, 1.0)));
        }
        float ndl = max(dot(N, L), 0.0);
        vec3 H = normalize(L + V);
        float ndv = max(dot(N, V), 0.001);
        float ndh = max(dot(N, H), 0.0);
        float vdh = max(dot(V, H), 0.0);
        vec3 F0 = mix(vec3(0.04), base.rgb, metallic);
        float a = roughness * roughness;
        float a2 = a * a;
        float denom = ndh * ndh * (a2 - 1.0) + 1.0;
        float D = a2 / (3.14159265 * denom * denom);
        float k = (roughness + 1.0) * (roughness + 1.0) / 8.0;
        float Gv = ndv / (ndv * (1.0 - k) + k);
        float Gl = ndl / (ndl * (1.0 - k) + k);
        vec3 F = F0 + (1.0 - F0) * pow(1.0 - vdh, 5.0);
        vec3 spec = (D * Gv * Gl) * F / (4.0 * ndv * ndl + 0.001);
        vec3 diffuse = base.rgb * (1.0 - metallic);
        lit = diffuse * (LightAmbientColor + LightDiffuseColor * ndl) + spec * LightDiffuseColor * ndl;
        lit = lit + F0 * LightAmbientColor * (1.0 - roughness) * 0.5;
    } else {
        vec3 specTint = uSpecColor;
        float exponent = uSpecExponent;
        if (uUseSpecTexture) {
            vec4 sp = texture(sMRTexture, vec2(uTexMatrixMR * vec4(vTexCoordRaw, 0.0, 1.0)));
            specTint = specTint * sp.rgb;
            exponent = exponent * sp.a;
        }
        if (uUseNormalTexture) {
            N = perturbNormal(N, vWorldPosition, vec2(uTexMatrixNormal * vec4(vTexCoordRaw, 0.0, 1.0)));
        }
        float ndl = max(dot(N, L), 0.0);
        vec3 H = normalize(L + V);
        float spec = pow(max(dot(N, H), 0.0), max(exponent, 1.0)) * ndl;
        lit = base.rgb * (LightAmbientColor + LightDiffuseColor * ndl)
            + specTint * (spec * LightDiffuseColor + uEnvIntensity * LightAmbientColor);
    }
    if (uUseEmissiveTexture) {
        lit = lit + uEmissiveFactor * texture(sEmissiveTexture, vec2(uTexMatrixEmissive * vec4(vTexCoordRaw, 0.0, 1.0))).rgb;
    } else {
        lit = lit + uEmissiveFactor;
    }
    fragmentColor = vec4(lit, base.a);
}
