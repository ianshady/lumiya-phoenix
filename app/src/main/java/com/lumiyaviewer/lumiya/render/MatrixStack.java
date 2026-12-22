package com.lumiyaviewer.lumiya.render;

import android.opengl.GLES20;
import android.opengl.Matrix;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MatrixStack.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0002\b\t\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0010\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0015\n\u0002\b\u0016\u0018\u0000 >2\u00020\u0001:\u0001>B\u0011\b\u0007\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0003H\u0002J\u0010\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0011\u001a\u00020\u0003H\u0002J\u0016\u0010\u0014\u001a\u00020\u00102\u0006\u0010\u0015\u001a\u00020\u00062\u0006\u0010\u0016\u001a\u00020\u0003J\u000e\u0010\u0017\u001a\u00020\u00102\u0006\u0010\u0018\u001a\u00020\u0003J6\u0010\u0019\u001a\u00020\u00102\u0006\u0010\u001a\u001a\u00020\u00132\u0006\u0010\u001b\u001a\u00020\u00132\u0006\u0010\u001c\u001a\u00020\u00132\u0006\u0010\u001d\u001a\u00020\u00132\u0006\u0010\u001e\u001a\u00020\u00132\u0006\u0010\u001f\u001a\u00020\u0013J6\u0010 \u001a\u00020\u00102\u0006\u0010\u001a\u001a\u00020\u00032\u0006\u0010\u001b\u001a\u00020\u00032\u0006\u0010\u001c\u001a\u00020\u00032\u0006\u0010\u001d\u001a\u00020\u00032\u0006\u0010\u001e\u001a\u00020\u00032\u0006\u0010\u001f\u001a\u00020\u0003J\u0006\u0010!\u001a\u00020\u0010J\u000e\u0010\"\u001a\u00020\u00102\u0006\u0010#\u001a\u00020$J\u0016\u0010\"\u001a\u00020\u00102\u0006\u0010\u0015\u001a\u00020\u00062\u0006\u0010\u0016\u001a\u00020\u0003J\u000e\u0010%\u001a\u00020\u00102\u0006\u0010&\u001a\u00020'J\u0016\u0010%\u001a\u00020\u00102\u0006\u0010(\u001a\u00020)2\u0006\u0010\u0016\u001a\u00020\u0003J\u000e\u0010*\u001a\u00020\u00102\u0006\u0010#\u001a\u00020$J\u0016\u0010*\u001a\u00020\u00102\u0006\u0010\u0015\u001a\u00020\u00062\u0006\u0010\u0016\u001a\u00020\u0003J\u000e\u0010+\u001a\u00020\u00102\u0006\u0010&\u001a\u00020'J\u0016\u0010+\u001a\u00020\u00102\u0006\u0010(\u001a\u00020)2\u0006\u0010\u0016\u001a\u00020\u0003J6\u0010,\u001a\u00020\u00102\u0006\u0010\u001a\u001a\u00020\u00132\u0006\u0010\u001b\u001a\u00020\u00132\u0006\u0010\u001c\u001a\u00020\u00132\u0006\u0010\u001d\u001a\u00020\u00132\u0006\u0010\u001e\u001a\u00020\u00132\u0006\u0010\u001f\u001a\u00020\u0013J6\u0010-\u001a\u00020\u00102\u0006\u0010\u001a\u001a\u00020\u00032\u0006\u0010\u001b\u001a\u00020\u00032\u0006\u0010\u001c\u001a\u00020\u00032\u0006\u0010\u001d\u001a\u00020\u00032\u0006\u0010\u001e\u001a\u00020\u00032\u0006\u0010\u001f\u001a\u00020\u0003J\u0006\u0010.\u001a\u00020\u0010J\u0016\u0010/\u001a\u00020\u00102\u0006\u0010\u0015\u001a\u00020\u00062\u0006\u0010\u0016\u001a\u00020\u0003J\u0016\u00100\u001a\u00020\u00102\u0006\u0010\u0015\u001a\u00020\u00062\u0006\u0010\u0016\u001a\u00020\u0003J\u0006\u00101\u001a\u00020\u0010J&\u00102\u001a\u00020\u00102\u0006\u00103\u001a\u00020\u00132\u0006\u00104\u001a\u00020\u00132\u0006\u00105\u001a\u00020\u00132\u0006\u00106\u001a\u00020\u0013J&\u00107\u001a\u00020\u00102\u0006\u00103\u001a\u00020\u00032\u0006\u00104\u001a\u00020\u00032\u0006\u00105\u001a\u00020\u00032\u0006\u00106\u001a\u00020\u0003J\u001e\u00108\u001a\u00020\u00102\u0006\u00104\u001a\u00020\u00132\u0006\u00105\u001a\u00020\u00132\u0006\u00106\u001a\u00020\u0013J\u001e\u00109\u001a\u00020\u00102\u0006\u00104\u001a\u00020\u00032\u0006\u00105\u001a\u00020\u00032\u0006\u00106\u001a\u00020\u0003J\u001e\u0010:\u001a\u00020\u00102\u0006\u00104\u001a\u00020\u00132\u0006\u00105\u001a\u00020\u00132\u0006\u00106\u001a\u00020\u0013J\u001e\u0010;\u001a\u00020\u00102\u0006\u00104\u001a\u00020\u00032\u0006\u00105\u001a\u00020\u00032\u0006\u00106\u001a\u00020\u0003J\u0010\u0010<\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0003H\u0002J\u0006\u0010=\u001a\u00020\u0010R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u0011\u0010\t\u001a\u00020\u00068F¢\u0006\u0006\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\f\u001a\u00020\u00038F¢\u0006\u0006\u001a\u0004\b\r\u0010\u000e¨\u0006?"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/MatrixStack;", "", "maxDepth", "", "(I)V", "mMatrix", "", "mTemp", "mTop", "matrixData", "getMatrixData", "()[F", "matrixDataOffset", "getMatrixDataOffset", "()I", "adjust", "", "i", "fixedToFloat", "", "getMatrix", "floats", TypedValues.CycleType.S_WAVE_OFFSET, "glApplyUniformMatrix", "location", "glFrustumf", "left", "right", "bottom", "top", "near", "far", "glFrustumx", "glLoadIdentity", "glLoadMatrixf", "floatBuffer", "Ljava/nio/FloatBuffer;", "glLoadMatrixx", "intBuffer", "Ljava/nio/IntBuffer;", "ints", "", "glMultMatrixf", "glMultMatrixx", "glOrthof", "glOrthox", "glPopMatrix", "glPushAndLoadMatrixf", "glPushAndMultMatrixf", "glPushMatrix", "glRotatef", "angle", "x", "y", "z", "glRotatex", "glScalef", "glScalex", "glTranslatef", "glTranslatex", "preflightAdjust", "reset", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class MatrixStack {
    private static final int DEFAULT_MAX_DEPTH = 32;
    private static final int MATRIX_SIZE = 16;
    private float[] mMatrix;
    private float[] mTemp;
    private int mTop;

    public MatrixStack() {
        this(0, 1, null);
    }

    public MatrixStack(int maxDepth) {
        this.mMatrix = new float[maxDepth * 16];
        this.mTemp = new float[32];
        glLoadIdentity();
    }

    public /* synthetic */ MatrixStack(int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this((i2 & 1) != 0 ? 32 : i);
    }

    private final void adjust(int i) {
        this.mTop += i * 16;
    }

    private final float fixedToFloat(int i) {
        return i * 1.5258789E-5f;
    }

    private final void preflightAdjust(int i) {
        int newTop = this.mTop + (i * 16);
        if (newTop < 0) {
            throw new IllegalArgumentException("stack underflow");
        }
        if (newTop + 16 > this.mMatrix.length) {
            throw new IllegalArgumentException("stack overflow");
        }
    }

    public final void getMatrix(float[] floats, int offset) {
        Intrinsics.checkNotNullParameter(floats, "floats");
        System.arraycopy(this.mMatrix, this.mTop, floats, offset, 16);
    }

    /* JADX INFO: renamed from: getMatrixData, reason: from getter */
    public final float[] getMMatrix() {
        return this.mMatrix;
    }

    /* JADX INFO: renamed from: getMatrixDataOffset, reason: from getter */
    public final int getMTop() {
        return this.mTop;
    }

    public final void glApplyUniformMatrix(int location) {
        GLES20.glUniformMatrix4fv(location, 1, false, this.mMatrix, this.mTop);
    }

    public final void glFrustumf(float left, float right, float bottom, float top, float near, float far) {
        Matrix.frustumM(this.mMatrix, this.mTop, left, right, bottom, top, near, far);
    }

    public final void glFrustumx(int left, int right, int bottom, int top, int near, int far) {
        glFrustumf(fixedToFloat(left), fixedToFloat(right), fixedToFloat(bottom), fixedToFloat(top), fixedToFloat(near), fixedToFloat(far));
    }

    public final void glLoadIdentity() {
        Matrix.setIdentityM(this.mMatrix, this.mTop);
    }

    public final void glLoadMatrixf(FloatBuffer floatBuffer) {
        Intrinsics.checkNotNullParameter(floatBuffer, "floatBuffer");
        floatBuffer.get(this.mMatrix, this.mTop, 16);
    }

    public final void glLoadMatrixf(float[] floats, int offset) {
        Intrinsics.checkNotNullParameter(floats, "floats");
        System.arraycopy(floats, offset, this.mMatrix, this.mTop, 16);
    }

    public final void glLoadMatrixx(IntBuffer intBuffer) {
        Intrinsics.checkNotNullParameter(intBuffer, "intBuffer");
        for (int i = 0; i < 16; i++) {
            this.mMatrix[this.mTop + i] = fixedToFloat(intBuffer.get());
        }
    }

    public final void glLoadMatrixx(int[] ints, int offset) {
        Intrinsics.checkNotNullParameter(ints, "ints");
        for (int j = 0; j < 16; j++) {
            this.mMatrix[this.mTop + j] = fixedToFloat(ints[offset + j]);
        }
    }

    public final void glMultMatrixf(FloatBuffer floatBuffer) {
        Intrinsics.checkNotNullParameter(floatBuffer, "floatBuffer");
        floatBuffer.get(this.mTemp, 16, 16);
        glMultMatrixf(this.mTemp, 16);
    }

    public final void glMultMatrixf(float[] floats, int offset) {
        Intrinsics.checkNotNullParameter(floats, "floats");
        System.arraycopy(this.mMatrix, this.mTop, this.mTemp, 0, 16);
        Matrix.multiplyMM(this.mMatrix, this.mTop, this.mTemp, 0, floats, offset);
    }

    public final void glMultMatrixx(IntBuffer intBuffer) {
        Intrinsics.checkNotNullParameter(intBuffer, "intBuffer");
        for (int i = 0; i < 16; i++) {
            this.mTemp[i + 16] = fixedToFloat(intBuffer.get());
        }
        glMultMatrixf(this.mTemp, 16);
    }

    public final void glMultMatrixx(int[] ints, int offset) {
        Intrinsics.checkNotNullParameter(ints, "ints");
        for (int j = 0; j < 16; j++) {
            this.mTemp[j + 16] = fixedToFloat(ints[offset + j]);
        }
        glMultMatrixf(this.mTemp, 16);
    }

    public final void glOrthof(float left, float right, float bottom, float top, float near, float far) {
        Matrix.orthoM(this.mMatrix, this.mTop, left, right, bottom, top, near, far);
    }

    public final void glOrthox(int left, int right, int bottom, int top, int near, int far) {
        glOrthof(fixedToFloat(left), fixedToFloat(right), fixedToFloat(bottom), fixedToFloat(top), fixedToFloat(near), fixedToFloat(far));
    }

    public final void glPopMatrix() {
        preflightAdjust(-1);
        adjust(-1);
    }

    public final void glPushAndLoadMatrixf(float[] floats, int offset) {
        Intrinsics.checkNotNullParameter(floats, "floats");
        preflightAdjust(1); // BUILD 9.96: was bypassed
        System.arraycopy(floats, offset, this.mMatrix, this.mTop + 16, 16);
        this.mTop += 16;
    }

    public final void glPushAndMultMatrixf(float[] floats, int offset) {
        Intrinsics.checkNotNullParameter(floats, "floats");
        preflightAdjust(1); // BUILD 9.96: was bypassed
        Matrix.multiplyMM(this.mMatrix, this.mTop + 16, this.mMatrix, this.mTop, floats, offset);
        this.mTop += 16;
    }

    public final void glPushMatrix() {
        preflightAdjust(1);
        System.arraycopy(this.mMatrix, this.mTop, this.mMatrix, this.mTop + 16, 16);
        adjust(1);
    }

    public final void glRotatef(float angle, float x, float y, float z) {
        Matrix.setRotateM(this.mTemp, 0, angle, x, y, z);
        System.arraycopy(this.mMatrix, this.mTop, this.mTemp, 16, 16);
        Matrix.multiplyMM(this.mMatrix, this.mTop, this.mTemp, 16, this.mTemp, 0);
    }

    public final void glRotatex(int angle, int x, int y, int z) {
        glRotatef(angle, fixedToFloat(x), fixedToFloat(y), fixedToFloat(z));
    }

    public final void glScalef(float x, float y, float z) {
        Matrix.scaleM(this.mMatrix, this.mTop, x, y, z);
    }

    public final void glScalex(int x, int y, int z) {
        glScalef(fixedToFloat(x), fixedToFloat(y), fixedToFloat(z));
    }

    public final void glTranslatef(float x, float y, float z) {
        Matrix.translateM(this.mMatrix, this.mTop, x, y, z);
    }

    public final void glTranslatex(int x, int y, int z) {
        glTranslatef(fixedToFloat(x), fixedToFloat(y), fixedToFloat(z));
    }

    public final void reset() {
        this.mTop = 0;
    }
}
