precision mediump float;

uniform samplerCube textureSampler;

uniform vec3 cloudColor;
uniform vec3 skyColor;
uniform float hazeHorizon;
uniform vec3 hazeColor;
uniform float cloudGamma;
uniform float cloudAdd;

/* BUILD 9.69: see sky_no_clouds.fsh for the disc /
 * bloom block. Custom cloud texture (planar
 * projected, R channel, scrolled) replaces the
 * bundled cubemap noise when cloudParams.x is set;
 * default path is byte-for-byte the old shaping. */
uniform vec3 sunDir;
uniform vec3 moonDir;
uniform vec4 sunColor;
uniform vec4 moonColor;
uniform vec2 discRadius;
uniform sampler2D sunTexture;
uniform sampler2D moonTexture;
uniform sampler2D bloomTexture;
uniform vec4 texFlags;
uniform sampler2D cloudTexture;
uniform vec4 cloudParams;

varying vec3 planarCoord;

vec4 disc(vec3 dir, vec3 bodyDir, float radius,
        vec4 color, sampler2D tex, float useTex,
        float moon) {
    vec3 up = abs(bodyDir.z) > 0.95
            ? vec3(0.0, 1.0, 0.0) : vec3(0.0, 0.0, 1.0);
    vec3 tangent = normalize(cross(up, bodyDir));
    vec3 bitangent = cross(bodyDir, tangent);
    float sinR = max(sin(radius), 0.001);
    vec2 p = vec2(dot(dir, tangent),
            dot(dir, bitangent)) / sinR;
    float d = length(p);
    if (d > 2.5 || color.a <= 0.0) {
        return vec4(0.0);
    }
    float alpha;
    vec3 rgb = color.rgb;
    if (useTex > 0.5 && d <= 1.0) {
        vec2 uv = clamp(0.5 + 0.5 * p, 0.001, 0.999);
        vec4 sampled = texture2D(tex, uv);
        if (moon > 0.5 && sampled.a <= 0.008) {
            return vec4(0.0);
        }
        rgb = sampled.rgb * color.rgb;
        alpha = sampled.a;
    } else {
        float core = smoothstep(1.0, 0.85, d);
        float halo = smoothstep(2.5, 1.0, d) * 0.22;
        alpha = max(core * 0.95, halo);
        rgb = color.rgb * (0.75 + 0.45 * core);
    }
    return vec4(rgb, alpha * color.a);
}

void main() {

	float hazeIntensity = clamp ((hazeHorizon - planarCoord.z) * 2.0, 0.0, 1.0);

	vec3 dir = normalize (planarCoord);
	vec3 rgb = skyColor + hazeColor * hazeIntensity;

	if (texFlags.z > 0.5 && texFlags.w > 0.0) {
		vec2 buv = vec2(
			atan (dir.y, dir.x) / 6.2831853 + 0.5,
			asin (clamp (dir.z, -1.0, 1.0))
				/ 3.1415927 + 0.5);
		vec4 bloom = texture2D (bloomTexture, buv);
		rgb += bloom.rgb * bloom.a * texFlags.w;
	}

	vec4 sun = disc (dir, sunDir, discRadius.x,
			sunColor, sunTexture, texFlags.x, 0.0);
	rgb = mix (rgb, sun.rgb, clamp (sun.a, 0.0, 1.0));
	vec4 moon = disc (dir, moonDir, discRadius.y,
			moonColor, moonTexture, texFlags.y, 1.0);
	rgb = mix (rgb, moon.rgb, clamp (moon.a, 0.0, 1.0));

	float cloudNoise;
	if (cloudParams.x > 0.5) {
		vec2 cuv = dir.xy / (abs (dir.z) + 0.4)
				* cloudParams.y + cloudParams.zw;
		float noise = texture2D (cloudTexture, cuv).r;
		cloudNoise = pow (noise + cloudAdd,
				1.0 / cloudGamma);
	} else {
		cloudNoise = pow (textureCube (textureSampler, planarCoord).a + cloudAdd, 1.0 / cloudGamma);
	}

	gl_FragColor.rgb = cloudColor *  clamp (cloudNoise, 0.0, 1.0)
					+ rgb;

	gl_FragColor.a = 1.0;

}
