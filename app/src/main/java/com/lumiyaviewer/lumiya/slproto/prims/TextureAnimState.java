package com.lumiyaviewer.lumiya.slproto.prims;

/* BUILD 9.110: llSetTextureAnim state + animator.
 *
 * Ported from Firestorm Viewer
 * (https://github.com/FirestormViewer/phoenix-firestorm),
 * indra/newview/llviewertextureanim.cpp
 * (LLViewerTextureAnim::animateTextures) and the volume
 * application in indra/newview/llvovolume.cpp
 * (LLVOVolume::animateTextures, full/compressed unpack
 * sites). Firestorm Viewer is based on Second Life
 * (https://github.com/secondlife/viewer).
 * Modified/ported on 2026-12-22.
 * Copyright (C) 2010, Linden Research, Inc.
 * License: GNU Lesser General Public License, version
 * 2.1 only (LGPL-2.1-only), as in the source file
 * headers. See https://github.com/FirestormViewer/
 * phoenix-firestorm/blob/master/LICENSE.
 *
 * Before 9.110 Phoenix dropped the TextureAnim block
 * on both the full and compressed routes, so an
 * animated texture rendered its authored TE repeat/
 * offset/rotation forever (alpha-tail desk: layered
 * alpha tail static for five minutes with no object
 * deliveries -- exactly client-side animation never
 * started). This class is the pure half: wire parse,
 * reset semantics and the frame calculation. The
 * per-face UV matrix override lives in DrawablePrim;
 * storage/delivery in SLObjectInfo.
 *
 * Wire layout (16 bytes, both routes): mode u8,
 * face s8 (-1 = all sides), sizeX u8, sizeY u8, then
 * start/length/rate as little-endian f32 at 4/8/12.
 * BUILD 9.121: on the compressed route the 16-byte
 * block is preceded by a U32 length prefix (16) at
 * teEnd (snow scan _43); SLObjectInfo strips and
 * validates it before parse. The full route's block
 * arrives already length-stripped.
 * BUILD 9.113 (materials desk P2): the floats were
 * read big-endian in 9.110; the scan _21 fake legacy
 * IDs were TextureAnim blocks misread by the TE
 * parser and their start/length decode as round
 * numbers only little-endian (denormals big-endian),
 * so rate was byte-swapped to ~0 and the animation
 * barely advanced. Both routes carry the same
 * 16-byte struct, so both are LE.
 * Mode bits are the llSetTextureAnim constants
 * (verified against the Second Life wiki
 * LlSetTextureAnim mode table 2026-12-22). */
public final class TextureAnimState {
    public static final int MODE_ON = 1;
    public static final int MODE_LOOP = 2;
    public static final int MODE_REVERSE = 4;
    public static final int MODE_PING_PONG = 8;
    public static final int MODE_SMOOTH = 16;
    public static final int MODE_ROTATE = 32;
    public static final int MODE_SCALE = 64;

    /* animateTextures result bits (Firestorm: TRANSLATE
     * is a result-only code; ROTATE/SCALE reuse the
     * mode bits). */
    public static final int RESULT_TRANSLATE = 1;
    public static final int RESULT_ROTATE = MODE_ROTATE;
    public static final int RESULT_SCALE = MODE_SCALE;

    public static final int WIRE_LENGTH = 16;

    public final int mode;
    public final int face;
    public final int sizeX;
    public final int sizeY;
    public final float start;
    public final float length;
    public final float rate;
    /* Raw wire block, for the dev scanner. */
    public final byte[] raw;

    /* Timer state, Firestorm LLFrameTimer + mLastTime
     * folded into an immutable value:
     * - timerStartNanos is the reset() origin; the
     *   non-SMOOTH frame counter is elapsed*rate from
     *   here.
     * - SMOOTH accumulates incrementally in Firestorm
     *   (elapsedSinceLastCall*rate + mLastTime), which
     *   is smoothBaseCounter + elapsedSinceBase*rate
     *   for any call cadence, and carries across a
     *   replacement whose PRIOR mode was SMOOTH (the
     *   no-reset rule), even if the rate changes. */
    public final long timerStartNanos;
    public final double smoothBaseCounter;
    public final long smoothBaseNanos;

    private TextureAnimState(int mode, int face, int sizeX,
            int sizeY, float start, float length, float rate,
            byte[] raw, long timerStartNanos,
            double smoothBaseCounter, long smoothBaseNanos) {
        this.mode = mode;
        this.face = face;
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        this.start = start;
        this.length = length;
        this.rate = rate;
        this.raw = raw;
        this.timerStartNanos = timerStartNanos;
        this.smoothBaseCounter = smoothBaseCounter;
        this.smoothBaseNanos = smoothBaseNanos;
    }

    public boolean isOn() {
        return (mode & MODE_ON) != 0;
    }

    public boolean isSmooth() {
        return (mode & MODE_SMOOTH) != 0;
    }

    private static float leFloat(byte[] d, int off) {
        int bits = (d[off] & 255)
                | ((d[off + 1] & 255) << 8)
                | ((d[off + 2] & 255) << 16)
                | ((d[off + 3] & 255) << 24);
        return Float.intBitsToFloat(bits);
    }

    /* Parse a wire block, or null when absent/short
     * (the caller clears held state on absence,
     * Firestorm parity). Reset semantics: a fresh
     * state resets the timer unless the PRIOR mode
     * had SMOOTH, in which case timer origin and the
     * accumulated smooth counter carry over
     * (llvovolume.cpp full/compressed unpack sites). */
    public static TextureAnimState parse(byte[] data,
            TextureAnimState prior, long nowNanos) {
        if (data == null || data.length < WIRE_LENGTH) {
            return null;
        }
        byte[] raw = new byte[WIRE_LENGTH];
        System.arraycopy(data, 0, raw, 0, WIRE_LENGTH);
        long timerStart = nowNanos;
        double smoothBase = 0.0;
        if (prior != null && prior.isSmooth()) {
            timerStart = prior.timerStartNanos;
            smoothBase = prior.smoothCounterAt(nowNanos);
        }
        return new TextureAnimState(
                raw[0] & 255,
                raw[1],
                raw[2] & 255,
                raw[3] & 255,
                leFloat(raw, 4),
                leFloat(raw, 8),
                leFloat(raw, 12),
                raw, timerStart, smoothBase, nowNanos);
    }

    /* The SMOOTH frame counter (pre loop/clamp) at an
     * instant, for carry-over into a replacement. */
    public double smoothCounterAt(long nowNanos) {
        return smoothBaseCounter
                + (nowNanos - smoothBaseNanos) / 1.0e9 * rate;
    }

    /* One evaluated frame: result bits plus the
     * animated components. Components the result does
     * not cover fall back to the face's TE values at
     * matrix build (llvovolume.cpp). */
    public static final class Frame {
        /* BUILD 9.139: fields non-final so a
         * per-thread scratch Frame can be refilled
         * by evaluateInto; evaluate() still returns
         * a fresh Frame with identical values. */
        public int result;
        public float offS;
        public float offT;
        public float scaleS;
        public float scaleT;
        public float rot;
        public float frameCounter;

        public Frame() {
        }

        Frame set9139(int result, float offS, float offT,
                float scaleS, float scaleT, float rot,
                float frameCounter) {
            this.result = result;
            this.offS = offS;
            this.offT = offT;
            this.scaleS = scaleS;
            this.scaleT = scaleT;
            this.rot = rot;
            this.frameCounter = frameCounter;
            return this;
        }

        Frame(int result, float offS, float offT,
                float scaleS, float scaleT, float rot,
                float frameCounter) {
            this.result = result;
            this.offS = offS;
            this.offT = offT;
            this.scaleS = scaleS;
            this.scaleT = scaleT;
            this.rot = rot;
            this.frameCounter = frameCounter;
        }
    }

    /* LLViewerTextureAnim::animateTextures, pure in
     * (state, now). Firestorm only recomputes when
     * the frame counter changes and writes the TE
     * back on rate 0; evaluating every draw and
     * overriding the UV matrix is visually identical
     * and never mutates pooled TE state. Mode without
     * ON evaluates to result 0 (authored TE draws). */
    public Frame evaluate(long nowNanos) {
        return evaluateInto(nowNanos, new Frame());
    }

    /* BUILD 9.139: identical evaluation, written
     * into the caller's Frame (no allocation). */
    public Frame evaluateInto(long nowNanos, Frame out) {
        if (!isOn()) {
            return out.set9139(0, 0f, 0f, 1f, 1f, 0f, 0f);
        }
        float numFrames;
        float fullLength;
        if (length != 0f) {
            numFrames = length;
        } else {
            numFrames = Math.max(1f, (float) (sizeX * sizeY));
        }
        if ((mode & MODE_PING_PONG) != 0) {
            if ((mode & MODE_SMOOTH) != 0) {
                fullLength = 2f * numFrames;
            } else if ((mode & MODE_LOOP) != 0) {
                fullLength = Math.max(1f,
                        2f * numFrames - 2f);
            } else {
                fullLength = Math.max(1f,
                        2f * numFrames - 1f);
            }
        } else {
            fullLength = numFrames;
        }

        float frameCounter;
        if ((mode & MODE_SMOOTH) != 0) {
            frameCounter = (float) smoothCounterAt(nowNanos);
        } else {
            frameCounter = (float) ((nowNanos
                    - timerStartNanos) / 1.0e9 * rate);
        }
        if (!Float.isFinite(frameCounter)
                || !Float.isFinite(numFrames)
                || !Float.isFinite(fullLength)
                || fullLength <= 0f) {
            return out.set9139(0, 0f, 0f, 1f, 1f, 0f, 0f);
        }

        if ((mode & MODE_LOOP) != 0) {
            frameCounter = frameCounter % fullLength;
        } else {
            frameCounter = Math.min(fullLength - 1f,
                    frameCounter);
        }
        if ((mode & MODE_SMOOTH) == 0) {
            frameCounter = (float) Math.floor(
                    frameCounter + 0.01f);
            frameCounter = Math.min(fullLength - 1f,
                    frameCounter);
        }
        if ((mode & MODE_PING_PONG) != 0
                && frameCounter >= numFrames) {
            if ((mode & MODE_SMOOTH) != 0) {
                frameCounter = numFrames
                        - (frameCounter - numFrames);
            } else {
                frameCounter = (numFrames - 1.99f)
                        - (frameCounter - numFrames);
            }
        }
        if ((mode & MODE_REVERSE) != 0) {
            if ((mode & MODE_SMOOTH) != 0) {
                frameCounter = numFrames - frameCounter;
            } else {
                frameCounter = (numFrames - 0.99f)
                        - frameCounter;
            }
        }
        frameCounter += start;
        if ((mode & MODE_SMOOTH) == 0) {
            frameCounter = Math.round(frameCounter);
        }

        int result = 0;
        float offS = 0f, offT = 0f;
        float scaleS = 1f, scaleT = 1f, rot = 0f;
        if ((mode & MODE_ROTATE) != 0) {
            result |= RESULT_ROTATE;
            rot = frameCounter;
        } else if ((mode & MODE_SCALE) != 0) {
            result |= RESULT_SCALE;
            scaleS = frameCounter;
            scaleT = frameCounter;
        } else {
            result |= RESULT_TRANSLATE;
            if (sizeX != 0 && sizeY != 0) {
                result |= RESULT_SCALE;
                scaleS = 1f / sizeX;
                scaleT = 1f / sizeY;
                float xFrame = frameCounter % sizeX;
                int yFrame = (int) (frameCounter / sizeX);
                float xPos = xFrame * scaleS;
                float yPos = yFrame * scaleT;
                offS = (-0.5f + 0.5f * scaleS) + xPos;
                offT = (0.5f - 0.5f * scaleT) - yPos;
            } else {
                scaleS = 1f;
                scaleT = 1f;
                float xPos = frameCounter * scaleS;
                offS = (-0.5f + 0.5f * scaleS) + xPos;
                offT = 0f;
            }
        }
        return out.set9139(result, offS, offT, scaleS,
                scaleT, rot, frameCounter);
    }

    /* Does this anim apply to TE face teFaceId of a
     * prim with faceCount geometry faces? Firestorm:
     * a face in [0, numFaces-1] restricts to it;
     * anything else (-1 ALL_SIDES, or out of range)
     * animates every face. */
    public boolean appliesToFace(int teFaceId,
            int faceCount) {
        if (face >= 0 && face < Math.max(1, faceCount)) {
            return teFaceId == face;
        }
        return true;
    }

    /* Column-major UV matrix for one face, the same
     * T(off+0.5) * S(repeat) * R(-rot) * T(-0.5,-0.5)
     * DrawablePrim.initFaceUVMatrix builds from TE,
     * with animated components substituted and TE
     * fallback for the rest. Pure (no android Matrix)
     * so the seam test can pin it. */
    public static void buildUvMatrix(Frame frame,
            float teOffsetU, float teOffsetV,
            float teRepeatU, float teRepeatV,
            float teRotation, float[] out, int outOff) {
        float offS = (frame.result & RESULT_TRANSLATE) != 0
                ? frame.offS : teOffsetU;
        float offT = (frame.result & RESULT_TRANSLATE) != 0
                ? frame.offT : teOffsetV;
        float scaleS = (frame.result & RESULT_SCALE) != 0
                ? frame.scaleS : teRepeatU;
        float scaleT = (frame.result & RESULT_SCALE) != 0
                ? frame.scaleT : teRepeatV;
        float rot = (frame.result & RESULT_ROTATE) != 0
                ? frame.rot : teRotation;
        double a = -rot;
        double cos = Math.cos(a);
        double sin = Math.sin(a);
        for (int k = 0; k < 16; k++) {
            out[outOff + k] = 0f;
        }
        out[outOff] = (float) (scaleS * cos);
        out[outOff + 1] = (float) (scaleT * sin);
        out[outOff + 4] = (float) (-scaleS * sin);
        out[outOff + 5] = (float) (scaleT * cos);
        out[outOff + 10] = 1f;
        out[outOff + 12] = (float) (offS + 0.5
                + 0.5 * scaleS * (sin - cos));
        out[outOff + 13] = (float) (offT + 0.5
                - 0.5 * scaleT * (sin + cos));
        out[outOff + 15] = 1f;
    }

    public String describe() {
        StringBuilder sb = new StringBuilder();
        sb.append("mode=").append(mode)
          .append(" face=").append(face)
          .append(" size=").append(sizeX).append('x')
          .append(sizeY)
          .append(" start=").append(start)
          .append(" length=").append(length)
          .append(" rate=").append(rate)
          .append(" raw=");
        for (byte b : raw) {
            sb.append(String.format("%02x", b & 255));
        }
        return sb.toString();
    }
}
