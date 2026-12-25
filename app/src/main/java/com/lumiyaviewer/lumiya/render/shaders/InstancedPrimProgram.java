package com.lumiyaviewer.lumiya.render.shaders;

import android.opengl.GLES20;

/* BUILD 9.129: cross-object instancing program --
 * prim_instanced.vsh (prim.vsh with per-instance
 * object world matrix + scale attributes) paired
 * with prim_opaque.fsh, the exact pass-1 fragment
 * stage. Compiled only on the GL30 tier (ES3
 * context: glDrawElementsInstanced +
 * glVertexAttribDivisor); a compile/link failure
 * leaves the program null and every object takes
 * the exact 9.128 submission path. The GL20 tier
 * has no instanced entry points in the GLES20
 * API and the basic ES1 tier is untouched. */
public final class InstancedPrimProgram
        extends PrimProgram {
    public int iObjWorld0;
    public int iObjWorld1;
    public int iObjWorld2;
    public int iObjWorld3;
    public int iObjCoordScale;

    public InstancedPrimProgram() {
        super(Shader.PrimInstancedVertexShader,
                Shader.PrimOpaqueFragmentShader);
    }

    @Override
    protected void bindVariables() {
        super.bindVariables();
        this.iObjWorld0 = GLES20.glGetAttribLocation(
                this.handle, "iObjWorld0");
        this.iObjWorld1 = GLES20.glGetAttribLocation(
                this.handle, "iObjWorld1");
        this.iObjWorld2 = GLES20.glGetAttribLocation(
                this.handle, "iObjWorld2");
        this.iObjWorld3 = GLES20.glGetAttribLocation(
                this.handle, "iObjWorld3");
        this.iObjCoordScale = GLES20.glGetAttribLocation(
                this.handle, "iObjCoordScale");
    }

    /* Every per-instance attribute resolved; a -1
     * anywhere means the driver optimised the
     * instancing inputs away -- never submit. */
    public boolean instanceAttribsValid() {
        return this.iObjWorld0 >= 0
                && this.iObjWorld1 >= 0
                && this.iObjWorld2 >= 0
                && this.iObjWorld3 >= 0
                && this.iObjCoordScale >= 0
                && this.vPosition >= 0
                && this.vNormal >= 0
                && this.vTexCoord >= 0;
    }
}
