#ifdef __DERIVATIVES__
#extension GL_OES_standard_derivatives : enable
#endif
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
// BUILD 9.63: legacy EMISSIVE (alphaMode 3) mask strength,
// staged 0/1 per face (AlphaMaskPolicy.legacyEmissiveEligible).
// Firestorm getEmissive: e = texel.a; mix(lit, unlit diffuse, e).
uniform float uLegacyEmissive;
// BUILD 9.71: TE fullbright (0/1, Settings toggle) and
// TE glow x selector strength. e = max(legacy mask,
// fullbright); glow adds unlit diffuse boost, masked
// by texel.a on legacy EMISSIVE faces (markings only).
uniform float uFullbright;
uniform float uGlow;
uniform float uNormalScale;
uniform bool uUseMRTexture;
uniform bool uUseNormalTexture;
uniform bool uUseEmissiveTexture;
uniform bool uUseSpecTexture;

uniform vec3 LightDiffuseDir;
uniform lowp vec3 LightAmbientColor;
uniform lowp vec3 LightDiffuseColor;
// BUILD 9.95: dynamic local lights (nearest 6 light
// prims, staged by BasicPrimProgram; count 0 = exact
// 9.94) and the sun shadow receiver (unit 5, packed
// depth; enabled 0 = factor 1).
uniform int uLightCount;
uniform vec4 uLightPosRadius[6];
uniform vec4 uLightColorFalloff[6];
uniform sampler2D uShadowMap;
uniform float uShadowEnabled;
uniform float uShadowTexel;

// BUILD 9.30: highp transformed UV where the fragment
// stage supports it (ES3 contexts always do; the 9.29
// _30 trio only reaches rigged mesh, non-rigged prims
// draw through this shader). Mediump fallback keeps
// ES2-only devices compiling exactly as before.
#ifdef GL_FRAGMENT_PRECISION_HIGH
varying highp vec2 vTexCoordOut;
#else
varying mediump vec2 vTexCoordOut;
#endif
varying lowp vec4 vLightColor;
varying lowp vec4 vBaseColor;
varying mediump vec3 vWorldNormal;
varying mediump vec3 vWorldPosition;
varying mediump vec2 vTexCoordRaw;
varying lowp vec3 vSunColor;
#ifdef GL_FRAGMENT_PRECISION_HIGH
varying highp vec4 vShadowCoord;
#else
varying mediump vec4 vShadowCoord;
#endif


// BUILD 9.95 helpers: packed depth, shadow factor
// (PCF 4 taps, edge fade), local point lights with
// Firestorm-shaped attenuation (linatten =
// 3*(1+2*falloff)/radius, atten = 1/(1+linatten*d),
// smooth zero at radius).
// BUILD 9.96: packed depth in highp where the fragment
// stage supports it -- mediump quantised the pack/
// unpack/coordinate and banded the shadow compare.
#ifdef GL_FRAGMENT_PRECISION_HIGH
#define SHADOW_PREC highp
#else
#define SHADOW_PREC mediump
#endif
SHADOW_PREC vec4 packShadowDepth(SHADOW_PREC float z) {
    SHADOW_PREC vec4 bitShift = vec4(1.0, 255.0, 65025.0, 16581375.0);
    SHADOW_PREC vec4 bitMask = vec4(0.0, 0.0039215686, 0.0039215686, 0.0039215686);
    SHADOW_PREC vec4 res = fract(z * bitShift);
    res -= res.xxyz * bitMask;
    return res;
}
SHADOW_PREC float unpackShadowDepth(SHADOW_PREC vec4 rgba) {
    return dot(rgba, vec4(1.0, 0.0039215686,
        0.0000153787, 0.0000000603));
}
float shadowFactor() {
    if (uShadowEnabled < 0.5)
        return 1.0;
    SHADOW_PREC vec3 coord = vShadowCoord.xyz / vShadowCoord.w;
    if (coord.x < 0.0 || coord.x > 1.0 || coord.y < 0.0
            || coord.y > 1.0 || coord.z < 0.0 || coord.z > 1.0)
        return 1.0;
    SHADOW_PREC float bias = 0.0007;
    float lit = 0.0;
    vec2 o = vec2(uShadowTexel);
    lit += step(coord.z - bias, unpackShadowDepth(
        texture2D(uShadowMap, coord.xy + vec2(-o.x, -o.y))));
    lit += step(coord.z - bias, unpackShadowDepth(
        texture2D(uShadowMap, coord.xy + vec2(o.x, -o.y))));
    lit += step(coord.z - bias, unpackShadowDepth(
        texture2D(uShadowMap, coord.xy + vec2(-o.x, o.y))));
    lit += step(coord.z - bias, unpackShadowDepth(
        texture2D(uShadowMap, coord.xy + vec2(o.x, o.y))));
    lit *= 0.25;
    float edge = min(min(coord.x, 1.0 - coord.x),
                     min(coord.y, 1.0 - coord.y));
    return mix(1.0, lit, smoothstep(0.0, 0.06, edge));
}
vec3 pointLights(vec3 N, vec3 V, vec3 specTint,
        float specExponent, out vec3 specOut) {
    vec3 diffuse = vec3(0.0);
    specOut = vec3(0.0);
    bool wantSpec = specTint.r + specTint.g + specTint.b > 0.0;
    for (int i = 0; i < 6; i++) {
        if (i >= uLightCount)
            break;
        vec3 toLight = uLightPosRadius[i].xyz - vWorldPosition;
        float radius = uLightPosRadius[i].w;
        float d = length(toLight);
        if (d >= radius || d < 0.001)
            continue;
        float falloff = uLightColorFalloff[i].w;
        float linatten = 3.0 * (1.0 + 2.0 * falloff) / radius;
        float atten = 1.0 / (1.0 + linatten * d);
        atten *= 1.0 - smoothstep(radius * 0.75, radius, d);
        vec3 L = toLight / d;
        float ndl = max(dot(N, L), 0.0);
        vec3 col = uLightColorFalloff[i].rgb * atten * ndl;
        diffuse += col;
        if (wantSpec && ndl > 0.0) {
            vec3 H = normalize(L + V);
            float spec = pow(max(dot(N, H), 0.0),
                max(specExponent, 1.0));
            specOut += col * specTint * spec;
        }
    }
    return diffuse;
}

vec3 perturbNormal(vec3 N, vec3 pos, vec2 uv) {
#ifdef __DERIVATIVES__
    vec3 q0 = dFdx(pos);
    vec3 q1 = dFdy(pos);
    vec2 st0 = dFdx(uv);
    vec2 st1 = dFdy(uv);
    // BUILD 9.99 wedge: cotangent frame must carry the
    // sign of the UV determinant. Normalizing the
    // numerators alone flipped both axes on mirrored-UV
    // faces (inverted normal-map relief), and degenerate
    // UVs made normalize(0) undefined per triangle.
    float det = st0.s * st1.t - st1.s * st0.t;
    if (abs(det) < 1e-8)
        return N;
    float sgn = det < 0.0 ? -1.0 : 1.0;
    vec3 S = normalize(q0 * st1.t - q1 * st0.t) * sgn;
    vec3 T = normalize(-q0 * st1.s + q1 * st0.s) * sgn;
    vec3 mapN = texture2D(sNormalTexture, uv).xyz * 2.0 - 1.0;
    mapN.xy = mapN.xy * uNormalScale;
    return normalize(mapN.x * S + mapN.y * T + mapN.z * N);
#else
    return N;
#endif
}

// BUILD 9.50 PBR parity (Firestorm reference; desk
// pbr-desk/). Material modes only -- classic mode 0
// and the selection rim above are untouched, so HUD,
// LaraX sheer layers and Materials-OFF rendering keep
// their exact pre-9.50 bytes of behaviour.
//
// Analytic sky probe (mobile IBL minimum): Firestorm
// samples GGX-prefiltered radiance probes at
// lod = roughness*6 plus irradiance; Phoenix has no
// probe capture, so the probe is the Windlight sky
// itself -- a horizon gradient built from the ambient
// and sun colours, blurred toward ambient as
// roughness rises (the roughness-mip stand-in).
vec3 skyProbeColor(vec3 R, float roughness) {
    vec3 sky = LightAmbientColor * 1.10
        + LightDiffuseColor * 0.25;
    vec3 ground = LightAmbientColor * 0.45;
    float t = smoothstep(-0.35, 0.65, R.y);
    vec3 c = mix(ground, sky, t);
    return mix(c, LightAmbientColor,
        clamp(roughness, 0.0, 1.0) * 0.65);
}

// Hemisphere irradiance stand-in: undersides get
// ground bounce, tops get sky -- replaces the flat
// ambient that lit chin and crown identically.
vec3 hemisphereAmbient(vec3 N) {
    return mix(LightAmbientColor * 0.55,
        LightAmbientColor * 1.08, N.y * 0.5 + 0.5);
}

// ACES filmic (Narkowicz fit of the Hill curve
// Firestorm defaults to) at Firestorm's default
// tonemap mix 0.7, then clamp. The 0.8 light scale
// calibrates Phoenix's gamma-lifted light rig
// (ambient+sun ~1.46 facing the sun, previously
// unclamped flat white) into the ACES shoulder.
// Full linear pipeline (sRGB decode/HDR/encode) is
// NOT in this build: it would re-light the classic
// path and HUD with it. This is the material-mode
// rolloff only, stated honestly in the notes.
vec3 toneMapMaterial(vec3 lit) {
    vec3 y = max(lit, vec3(0.0)) * 0.8;
    vec3 a = clamp((y * (2.51 * y + 0.03))
        / (y * (2.43 * y + 0.59) + 0.14), 0.0, 1.0);
    return clamp(mix(y, a, 0.7), 0.0, 1.0);
}

void main() {
    // BUILD 9.167 shadow caster, depth-only
    // (uMatMode 6, staged only for cutoff -1
    // casters with Shadow culling on): packed
    // depth with no diffuse sample. Mode 5
    // below is the exact 9.166 masked caster.
    if (uMatMode == 6) {
        gl_FragColor = packShadowDepth(gl_FragCoord.z);
        return;
    }
    vec4 texel = useTexture ? texture2D(sTexture, vTexCoordOut) : vec4(1.0);
    // BUILD 9.32: selection outline (Fresnel rim, see
    // SelectionOutline). Texel alpha cut preserved from
    // 9.27 so alpha-cut shells outline their shape.
    // BUILD 9.77: glow halo source (uMatMode 4, staged
    // only by GlowPass). Firestorm glow pass: diffuse x
    // texel.a x TE glow, additive into the source FBO.
    // texel.a is the mask for legacy EMISSIVE markings
    // and the diffuse alpha otherwise (Firestorm
    // getEmissive shape); untextured texel.a is 1.
    if (uMatMode == 5) {
        // BUILD 9.95 shadow caster: packed depth only,
        // diffuse-alpha cutoff discard.
        if (uAlphaCutoff >= 0.0 && vLightColor.a * texel.a < uAlphaCutoff)
            discard;
        gl_FragColor = packShadowDepth(gl_FragCoord.z);
        return;
    }
    if (uMatMode == 4) {
        if (uAlphaCutoff >= 0.0 && vLightColor.a * texel.a < uAlphaCutoff)
            discard;
        gl_FragColor = vec4(vBaseColor.rgb * texel.rgb * uGlow * texel.a, 1.0);
        return;
    }
    if (uMatMode == 3) {
        if (useTexture && texel.a < 0.1)
            discard;
        vec3 Nr = normalize(vWorldNormal);
        vec3 Vr = normalize(uCameraPosition - vWorldPosition);
        float rim = pow(1.0 - min(abs(dot(Nr, Vr)), 1.0), 2.5);
        float rimAlpha = 0.85 * rim;
        if (rimAlpha < 0.03)
            discard;
        gl_FragColor = vec4(1.0, 0.0, 0.0, rimAlpha);
        return;
    }
    if (uMatMode == 0) {
        // BUILD 9.30: auto alpha-mask faces draw here in
        // the opaque pass with uAlphaCutoff staged to
        // Firestorm's 0.33; -1 (every other face) keeps
        // the classic opaque branch discard-free.
        if (uAlphaCutoff >= 0.0 && vLightColor.a * texel.a < uAlphaCutoff)
            discard;
        // BUILD 9.52: opaque pass, alpha 1.0. Avatars
        // draw with GL_BLEND re-enabled, so emitting
        // texel alpha here blended opaque-classified
        // faces away: a legacy EMISSIVE (alphaMode 3)
        // or NONE face's diffuse alpha is an emissive
        // mask / ignored in Firestorm (getPoolTypeFromTE
        // never alpha-pools it; getEmissive reads it as
        // emissive strength), never opacity. The
        // Solarian body (alpha ~0 over skin, 255 on
        // markings) rendered as floating markings.
        vec4 classic = useTexture ? (vLightColor * texel) : vLightColor;
        vec3 pointSpecClassic;
        vec3 classicLit = classic.rgb
            - vBaseColor.rgb * texel.rgb * vSunColor
                * (1.0 - shadowFactor())
            + vBaseColor.rgb * texel.rgb * pointLights(
                normalize(vWorldNormal), vec3(0.0, 0.0, 1.0),
                vec3(0.0), 1.0, pointSpecClassic);
        float glowMask = uLegacyEmissive > 0.5 ? texel.a : 1.0;
        float e = max(max(uLegacyEmissive * texel.a, uFullbright),
                      clamp(uGlow * glowMask, 0.0, 1.0));
        vec3 rgb = mix(classicLit, vBaseColor.rgb * texel.rgb, e)
            + vBaseColor.rgb * texel.rgb * uGlow * glowMask;
        gl_FragColor = vec4(rgb, 1.0);
        return;
    }
    vec4 base = vBaseColor * texel;
    if (uAlphaCutoff >= 0.0 && base.a < uAlphaCutoff)
        discard;
    vec3 N = normalize(vWorldNormal);
    // BUILD 9.50: back faces shade with flipped normal
    // (Firestorm pbropaqueF norm *= gl_FrontFacing?1:-1).
    // Hair-shell interiors previously kept outward
    // normals: ndv clamped to 0.001, Fresnel saturated,
    // spurious sheen inside the hair mass.
    if (!gl_FrontFacing)
        N = -N;
    vec3 V = normalize(uCameraPosition - vWorldPosition);
    vec3 L = normalize(-LightDiffuseDir);
    float shadowF = shadowFactor();
    vec3 ambient = hemisphereAmbient(N);
    vec3 lit;
    if (uMatMode == 1) {
        float metallic = clamp(uMetallic, 0.0, 1.0);
        float roughness = uRoughness;
        float ao = 1.0;
        if (uUseMRTexture) {
            vec4 mr = texture2D(sMRTexture, vec2(uTexMatrixMR * vec4(vTexCoordRaw, 0.0, 1.0)));
            roughness = roughness * mr.g;
            metallic = metallic * mr.b;
            // BUILD 9.50: ORM red is occlusion (Firestorm
            // pbrIbl multiplies IBL diffuse+specular by
            // ao, never direct light). Was unread.
            ao = mr.r;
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
        // Firestorm F90 = clamp(max(F0)*25, 0, 1).
        vec3 F90 = vec3(clamp(max(max(F0.r, F0.g), F0.b) * 25.0, 0.0, 1.0));
        vec3 F = F0 + (F90 - F0) * pow(1.0 - vdh, 5.0);
        // Point-sun spike clamp: at the roughness floor
        // the raw lobe peaks in the hundreds (one aliased
        // white cluster). Firestorm clamps punctual sums
        // and spreads the lobe through probe IBL; the
        // clamp + tonemap shoulder is the mobile form.
        vec3 spec = min((D * Gv * Gl) * F / (4.0 * ndv * ndl + 0.001), vec3(1.5));
        // Firestorm calcDiffuseSpecular: diffuseColor =
        // base*(1-0.04)*(1-metallic), punctual diffuse
        // scaled by (1-F) (energy conservation -- no
        // plastic-wrap rim) and Lambert/pi compensated
        // by the x3 sun scale (3/pi = 0.95492966).
        vec3 diffuseColor = base.rgb * (1.0 - 0.04) * (1.0 - metallic);
        // Sky-probe IBL: irradiance diffuse + split-sum
        // env specular with roughness-aware Fresnel
        // (F90 falls as roughness rises), AO on IBL only.
        // Replaces the constant F0*ambient*(1-rough)*0.5.
        vec3 R = reflect(-V, N);
        vec3 envColor = skyProbeColor(R, roughness);
        vec3 Fenv = F0 + (vec3(clamp(1.0 - roughness, 0.04, 1.0)) - F0)
            * pow(1.0 - ndv, 5.0);
        vec3 ibl = ambient * diffuseColor * ao
            + envColor * Fenv * (0.85 - 0.55 * roughness) * ao;
        vec3 pointSpecPbr;
        vec3 pointDiffusePbr = pointLights(N, V, F0,
            clamp(2.0 / (roughness * roughness) - 2.0, 1.0, 512.0),
            pointSpecPbr);
        lit = ibl
            + diffuseColor * (vec3(1.0) - F) * LightDiffuseColor * ndl * 0.95492966 * shadowF
            + spec * LightDiffuseColor * ndl * shadowF
            + diffuseColor * (vec3(1.0) - F) * pointDiffusePbr * 0.95492966
            + pointSpecPbr;
    } else {
        vec3 specTint = uSpecColor;
        float exponent = uSpecExponent;
        // BUILD 9.100 Firestorm legacy alpha semantics:
        // specular-map alpha scales env, normal-map
        // alpha scales glossiness/exponent.
        float envScale = 1.0;
        if (uUseSpecTexture) {
            vec4 sp = texture2D(sMRTexture, vec2(uTexMatrixMR * vec4(vTexCoordRaw, 0.0, 1.0)));
            specTint = specTint * sp.rgb;
            envScale = sp.a;
        }
        if (uUseNormalTexture) {
            vec2 nUv = vec2(uTexMatrixNormal * vec4(vTexCoordRaw, 0.0, 1.0));
            exponent = exponent * texture2D(sNormalTexture, nUv).a;
            N = perturbNormal(N, vWorldPosition, nUv);
        }
        float ndl = max(dot(N, L), 0.0);
        float ndv = max(dot(N, V), 0.001);
        vec3 H = normalize(L + V);
        float spec = pow(max(dot(N, H), 0.0), max(exponent, 1.0)) * ndl;
        // BUILD 9.50: legacy env is a directional Fresnel
        // sky reflection (Firestorm legacy gloss env),
        // not specTint*uEnvIntensity*ambient -- the
        // constant grey wash (+0.44 on shiny-3 hair,
        // shadow side included) that read as milky
        // plastic. Head-on it now adds ~0.02; the
        // reflection lives at grazing angles.
        float fres = 0.04 + 0.96 * pow(1.0 - ndv, 5.0);
        vec3 R = reflect(-V, N);
        vec3 envColor = skyProbeColor(R,
            1.0 - clamp(exponent / 255.0, 0.0, 1.0));
        vec3 pointSpecLegacy;
        vec3 pointDiffuseLegacy = pointLights(N, V, specTint,
            exponent, pointSpecLegacy);
        lit = base.rgb * (ambient + LightDiffuseColor * ndl * shadowF)
            + base.rgb * pointDiffuseLegacy
            + specTint * (spec * LightDiffuseColor * shadowF
                + uEnvIntensity * envScale * fres * envColor)
            + pointSpecLegacy;
    }
    if (uUseEmissiveTexture) {
        lit = lit + uEmissiveFactor * texture2D(sEmissiveTexture, vec2(uTexMatrixEmissive * vec4(vTexCoordRaw, 0.0, 1.0))).rgb;
    } else {
        lit = lit + uEmissiveFactor;
    }
    // BUILD 9.52: alpha 1.0, as classic mode 0 above
    // (cutoff discard already applied; base.a of an
    // EMISSIVE/NONE/MASK-surviving face is not opacity).
    float glowMask = uLegacyEmissive > 0.5 ? texel.a : 1.0;
    float e = max(max(uLegacyEmissive * texel.a, uFullbright),
                  clamp(uGlow * glowMask, 0.0, 1.0));
    gl_FragColor = vec4(mix(toneMapMaterial(lit), base.rgb, e)
                        + base.rgb * uGlow * glowMask, 1.0);
}
