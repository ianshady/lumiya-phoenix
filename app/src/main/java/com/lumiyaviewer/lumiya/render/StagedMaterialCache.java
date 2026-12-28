package com.lumiyaviewer.lumiya.render;

/* BUILD 9.112 (F1 narrowed): staged-state cache for
 * DrawablePrim.applyFaceMaterial + vColor/uTexMatrix.
 * One slot, keyed by program identity + frameCount:
 * begin() with a different program or frame resets
 * every entry, so no value can leak across programs
 * or frames. Each stage* call records the exact value
 * being uploaded and returns true when the caller must
 * issue the glUniform; false only when the identical
 * value is already staged in this program this frame.
 * Floats compare with ==, so NaN never hits and always
 * restages. Pass 3 (HUD, 9.29 fence) and highlight
 * never consult this cache -- DrawablePrim stages
 * unconditionally there and invalidates, so HUD
 * submission is byte-identical and no bypass write
 * can poison a later hit. External writers to the
 * prim programs (terrain, initAllPrimPrograms'
 * SetupLighting) invalidate explicitly.
 *
 * Material-map binds: one slot per unit (1..3) keyed
 * by holder identity + frame. A hit means that holder
 * already GLDrew on that unit this frame (request /
 * touch / media check already done) and nothing else
 * has bound the unit since (a different holder would
 * have overwritten the slot); the caller may skip the
 * rebind and reuse the recorded bound result. */
public final class StagedMaterialCache {
    // 1f slots
    public static final int F_LEGACY_EMISSIVE = 0;
    public static final int F_ALPHA_FLOOR = 1;
    public static final int F_FULLBRIGHT = 2;
    public static final int F_GLOW = 3;
    public static final int F_ALPHA_CUTOFF = 4;
    public static final int F_METALLIC = 5;
    public static final int F_ROUGHNESS = 6;
    public static final int F_SPEC_EXPONENT = 7;
    public static final int F_ENV_INTENSITY = 8;
    public static final int F_NORMAL_SCALE = 9;
    private static final int F_COUNT = 10;
    // 1i slots
    public static final int I_MAT_MODE = 0;
    public static final int I_S_MR = 1;
    public static final int I_S_NORMAL = 2;
    public static final int I_S_EMISSIVE = 3;
    public static final int I_USE_MR = 4;
    public static final int I_USE_SPEC = 5;
    public static final int I_USE_NORMAL = 6;
    public static final int I_USE_EMISSIVE = 7;
    private static final int I_COUNT = 8;
    // 3f slots
    public static final int V3_CAMERA = 0;
    public static final int V3_EMISSIVE_FACTOR = 1;
    public static final int V3_SPEC_COLOR = 2;
    private static final int V3_COUNT = 3;
    // matrix slots
    public static final int M_TEX = 0;
    public static final int M_MR = 1;
    public static final int M_NORMAL = 2;
    public static final int M_EMISSIVE = 3;
    private static final int M_COUNT = 4;

    private Object program;
    private int frame = Integer.MIN_VALUE;
    private final float[] f1 = new float[F_COUNT];
    private final boolean[] f1Valid = new boolean[F_COUNT];
    private final int[] i1 = new int[I_COUNT];
    private final boolean[] i1Valid = new boolean[I_COUNT];
    private final float[] v3 = new float[V3_COUNT * 3];
    private final boolean[] v3Valid = new boolean[V3_COUNT];
    private final float[] vColor = new float[4];
    private boolean vColorValid;
    private final float[] matrices = new float[M_COUNT * 16];
    private final boolean[] matrixValid = new boolean[M_COUNT];
    private boolean dynamicValid;
    /* BUILD 9.168: exact (count, shadow) pair last
     * staged into this program this frame
     * (Perf9168). Kept coherent by both
     * stageDynamic (9.167 contract) and
     * stageDynamic9168, so a mid-frame toggle
     * flip can never serve a stale pair. */
    private boolean dynamicPairValid9168;
    private int dynamicCount9168;
    private boolean dynamicShadow9168;
    private final Object[] bindHolders = new Object[4];
    private final boolean[] bindResults = new boolean[4];
    private int bindFrame = Integer.MIN_VALUE;

    /* Call before staging into program this frame.
     * A program or frame change drops every entry. */
    public void begin(Object program, int frameCount) {
        if (this.program != program
                || this.frame != frameCount) {
            invalidate();
            this.program = program;
            this.frame = frameCount;
        }
    }

    public void invalidate() {
        this.program = null;
        this.frame = Integer.MIN_VALUE;
        java.util.Arrays.fill(this.f1Valid, false);
        java.util.Arrays.fill(this.i1Valid, false);
        java.util.Arrays.fill(this.v3Valid, false);
        java.util.Arrays.fill(this.matrixValid, false);
        this.vColorValid = false;
        this.dynamicValid = false;
        this.dynamicPairValid9168 = false;
        java.util.Arrays.fill(this.bindHolders, null);
        this.bindFrame = Integer.MIN_VALUE;
    }

    public boolean stage1f(int slot, float value) {
        if (this.f1Valid[slot] && this.f1[slot] == value) {
            return false;
        }
        this.f1[slot] = value;
        this.f1Valid[slot] = true;
        return true;
    }

    public boolean stage1i(int slot, int value) {
        if (this.i1Valid[slot] && this.i1[slot] == value) {
            return false;
        }
        this.i1[slot] = value;
        this.i1Valid[slot] = true;
        return true;
    }

    public boolean stage3f(int slot, float x, float y,
            float z) {
        int o = slot * 3;
        if (this.v3Valid[slot] && this.v3[o] == x
                && this.v3[o + 1] == y
                && this.v3[o + 2] == z) {
            return false;
        }
        this.v3[o] = x;
        this.v3[o + 1] = y;
        this.v3[o + 2] = z;
        this.v3Valid[slot] = true;
        return true;
    }

    /* begin() + stageVColor for callers whose first
     * staged value of a face is vColor. */
    public boolean beginVColor(Object program, int frameCount,
            float r, float g, float b, float a) {
        begin(program, frameCount);
        return stageVColor(r, g, b, a);
    }

    public boolean stageVColor(float r, float g, float b,
            float a) {
        if (this.vColorValid && this.vColor[0] == r
                && this.vColor[1] == g
                && this.vColor[2] == b
                && this.vColor[3] == a) {
            return false;
        }
        this.vColor[0] = r;
        this.vColor[1] = g;
        this.vColor[2] = b;
        this.vColor[3] = a;
        this.vColorValid = true;
        return true;
    }

    public boolean stageMatrix(int slot, float[] values,
            int offset) {
        int o = slot * 16;
        if (this.matrixValid[slot]) {
            boolean equal = true;
            for (int k = 0; k < 16; k++) {
                if (values[offset + k]
                        != this.matrices[o + k]) {
                    equal = false;
                    break;
                }
            }
            if (equal) return false;
        }
        System.arraycopy(values, offset, this.matrices, o, 16);
        this.matrixValid[slot] = true;
        return true;
    }

    /* Dynamic lighting: only the count-0 / shadow-off
     * state is cached (two ints). Any count>0 or shadow
     * staging goes through in full and clears the entry,
     * so a later count-0 face restages. Returns true
     * when the caller must stage. */
    public boolean stageDynamic(int count, boolean shadow) {
        if (count == 0 && !shadow) {
            if (this.dynamicValid) return false;
            this.dynamicValid = true;
            this.dynamicPairValid9168 = true;
            this.dynamicCount9168 = 0;
            this.dynamicShadow9168 = false;
            return true;
        }
        this.dynamicValid = false;
        this.dynamicPairValid9168 = true;
        this.dynamicCount9168 = count;
        this.dynamicShadow9168 = shadow;
        return true;
    }

    /* BUILD 9.168: with Fast avatar draw on, the
     * exact (count, shadow) pair is cacheable at
     * any count/shadow: LightingPass.prepare sets
     * the light arrays / shadow matrix / texel
     * once per frame and initAllPrimPrograms
     * invalidates this cache before the scene
     * passes in both branches, so a repeat pair
     * in the same program+frame is the identical
     * staging. OFF delegates to the exact 9.167
     * stageDynamic above. Returns true when the
     * caller must stage. */
    public boolean stageDynamic9168(int count,
            boolean shadow, boolean enabled) {
        if (!enabled) {
            return stageDynamic(count, shadow);
        }
        if (this.dynamicPairValid9168
                && this.dynamicCount9168 == count
                && this.dynamicShadow9168 == shadow) {
            return false;
        }
        this.dynamicPairValid9168 = true;
        this.dynamicCount9168 = count;
        this.dynamicShadow9168 = shadow;
        this.dynamicValid = count == 0 && !shadow;
        return true;
    }

    /* Material-map bind slot: -1 = miss (bind now),
     * 0/1 = recorded bound result for this holder on
     * this unit this frame (skip the rebind). */
    public int bindLookup(int unit, Object holder,
            int frameCount) {
        if (unit < 1 || unit > 3 || holder == null
                || this.bindFrame != frameCount
                || this.bindHolders[unit] != holder) {
            return -1;
        }
        return this.bindResults[unit] ? 1 : 0;
    }

    public void bindRecord(int unit, Object holder,
            int frameCount, boolean bound) {
        if (unit < 1 || unit > 3 || holder == null) return;
        if (this.bindFrame != frameCount) {
            java.util.Arrays.fill(this.bindHolders, null);
            this.bindFrame = frameCount;
        }
        this.bindHolders[unit] = holder;
        this.bindResults[unit] = bound;
    }
}
