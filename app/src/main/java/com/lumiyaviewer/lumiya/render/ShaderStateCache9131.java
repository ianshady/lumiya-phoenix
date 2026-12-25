package com.lumiyaviewer.lumiya.render;

/* BUILD 9.131 shader cost: single-slot cache for
 * the prim-program bind + the two per-prim uniform
 * uploads that repeat unchanged across consecutive
 * prims (uMVPMatrix -- view/projection, unchanged
 * within a pass -- and uObjCoordScale, very often
 * the same scale prim after prim).
 *
 * DrawFast20 already skipped the bind+MVP when the
 * program was unchanged; DrawablePrim.Draw (worn
 * linksets, shadow pass) re-bound and re-uploaded
 * both for EVERY prim, and both paths re-uploaded
 * the scale vector every prim. This cache extends
 * the DrawFast20 discipline to Draw and to the
 * scale uniform, keyed so a skip is only taken
 * when the GL state is provably already correct:
 *  - bind: same program object as the last prim
 *    bind recorded here, and no invalidation since
 *    (RenderContext.setCurPrimProgram change/null,
 *    terrain/water/sky-adjacent external binds via
 *    invalidateShaderState9131, HUD/highlight
 *    pass, initAllPrimPrograms, rigged setup).
 *  - MVP: same program + same model-matrix
 *    version (RenderContext bumps the version on
 *    every glModel* mutation, so a camera/HUD
 *    matrix change always restages).
 *  - scale: same program + identical xyz (==,
 *    so NaN never hits).
 * HUD pass 3 / highlight never consult this cache
 * (9.29 fence): they submit exactly as 9.130 and
 * invalidate. No shader source changes; visuals
 * identical on GL30/GL20; basic ES1 never reaches
 * it (GL20-only call sites).
 *
 * Pure decision/record split so the rig can prove
 * the matrix without a GL context. Counters live
 * in Perf9131 and count real skips/issues. */
public final class ShaderStateCache9131 {
    private Object boundProgram;
    private Object mvpProgram;
    private long mvpModelVersion = Long.MIN_VALUE;
    private Object scaleProgram;
    private float scaleX;
    private float scaleY;
    private float scaleZ;
    private boolean scaleValid;

    public void invalidate() {
        this.boundProgram = null;
        this.mvpProgram = null;
        this.mvpModelVersion = Long.MIN_VALUE;
        this.scaleProgram = null;
        this.scaleValid = false;
        Perf9131.shaderInvalidations++;
    }

    /* True when the caller must glUseProgram. */
    public boolean bindNeeded(Object program) {
        Perf9131.shaderBindRequests++;
        if (program != null
                && this.boundProgram == program) {
            Perf9131.shaderBindsSaved++;
            return false;
        }
        Perf9131.shaderBindsIssued++;
        return true;
    }

    public void recordBind(Object program) {
        this.boundProgram = program;
    }

    /* True when the caller must upload uMVPMatrix. */
    public boolean mvpNeeded(Object program,
            long modelVersion) {
        Perf9131.shaderMvpRequests++;
        if (program != null
                && this.mvpProgram == program
                && this.mvpModelVersion == modelVersion) {
            Perf9131.shaderMvpSaved++;
            return false;
        }
        Perf9131.shaderMvpIssued++;
        return true;
    }

    public void recordMvp(Object program,
            long modelVersion) {
        this.mvpProgram = program;
        this.mvpModelVersion = modelVersion;
    }

    /* True when the caller must upload
     * uObjCoordScale. */
    public boolean scaleNeeded(Object program,
            float x, float y, float z) {
        Perf9131.shaderScaleRequests++;
        if (program != null && this.scaleValid
                && this.scaleProgram == program
                && this.scaleX == x
                && this.scaleY == y
                && this.scaleZ == z) {
            Perf9131.shaderScaleSaved++;
            return false;
        }
        Perf9131.shaderScaleIssued++;
        return true;
    }

    public void recordScale(Object program,
            float x, float y, float z) {
        this.scaleProgram = program;
        this.scaleX = x;
        this.scaleY = y;
        this.scaleZ = z;
        this.scaleValid = true;
    }
}
