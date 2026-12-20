// BUILD 9.77: glow halo blur/composite. One fragment
// serves every step: uTexelStep != 0 is one separable
// 9-tap gaussian direction (Firestorm glowExtract /
// blur pass shape); uTexelStep == 0 is the plain
// additive composite sample. uGain carries the
// strength selector (Firestorm RenderGlowStrength
// 0.325 at Default) into the composite.
precision mediump float;
uniform sampler2D sTexture;
uniform vec2 uTexelStep;
uniform float uGain;
varying vec2 vUv;

void main() {
    vec3 c = texture2D(sTexture, vUv).rgb * 0.227027;
    c += texture2D(sTexture, vUv + uTexelStep * 1.384615).rgb * 0.316216;
    c += texture2D(sTexture, vUv - uTexelStep * 1.384615).rgb * 0.316216;
    c += texture2D(sTexture, vUv + uTexelStep * 3.230769).rgb * 0.070270;
    c += texture2D(sTexture, vUv - uTexelStep * 3.230769).rgb * 0.070270;
    gl_FragColor = vec4(c * uGain, 1.0);
}
