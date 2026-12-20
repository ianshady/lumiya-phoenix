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
    // BUILD 9.81: step 0 (extract/composite) is one
    // tap; the 5 identical taps were pure waste.
    if (uTexelStep.x == 0.0 && uTexelStep.y == 0.0) {
        gl_FragColor = vec4(
            texture2D(sTexture, vUv).rgb * uGain, 1.0);
        return;
    }
    vec3 c = texture2D(sTexture, vUv).rgb * 0.227027;
    c += texture2D(sTexture, vUv + uTexelStep * 1.384615).rgb * 0.316216;
    c += texture2D(sTexture, vUv - uTexelStep * 1.384615).rgb * 0.316216;
    c += texture2D(sTexture, vUv + uTexelStep * 3.230769).rgb * 0.070270;
    c += texture2D(sTexture, vUv - uTexelStep * 3.230769).rgb * 0.070270;
    gl_FragColor = vec4(c * uGain, 1.0);
}
