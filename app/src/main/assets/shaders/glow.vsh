// BUILD 9.77: glow halo postprocess (Firestorm RenderGlow
// parity). Fullscreen triangle, no flip anywhere: the
// glow-source FBO, blur ping-pong and additive composite
// all share this orientation, so the halo lands exactly
// over the glow face that produced it.
attribute vec2 vPosition;
attribute vec2 vTexCoord;
varying vec2 vUv;

void main() {
    vUv = vTexCoord;
    gl_Position = vec4(vPosition, 0.0, 1.0);
}
