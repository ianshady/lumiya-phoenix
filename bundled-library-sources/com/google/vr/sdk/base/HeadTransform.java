package com.google.vr.sdk.base;

import android.opengl.Matrix;

/* JADX INFO: loaded from: classes16.dex */
public class HeadTransform {
    private static final float GIMBAL_LOCK_EPSILON = 0.01f;
    private final float[] headView = new float[16];

    public HeadTransform() {
        Matrix.setIdentityM(this.headView, 0);
    }

    public void getEulerAngles(float[] floats, int i) {
        float f;
        float atan2;
        if (i + 3 > floats.length) {
            throw new IllegalArgumentException("Not enough space to write the result");
        }
        float asin = (float) Math.asin(this.headView[6]);
        if (Math.sqrt(1.0f - (this.headView[6] * this.headView[6])) >= 0.009999999776482582d) {
            f = (float) Math.atan2(-this.headView[2], this.headView[10]);
            atan2 = (float) Math.atan2(-this.headView[4], this.headView[5]);
        } else {
            f = 0.0f;
            atan2 = (float) Math.atan2(this.headView[1], this.headView[0]);
        }
        floats[i + 0] = -asin;
        floats[i + 1] = -f;
        floats[i + 2] = -atan2;
    }

    public void getForwardVector(float[] floats, int i) {
        if (i + 3 > floats.length) {
            throw new IllegalArgumentException("Not enough space to write the result");
        }
        for (int j = 0; j < 3; j++) {
            floats[j + i] = -this.headView[(j * 4) + 2];
        }
    }

    public void getHeadView(float[] floats, int i) {
        if (i + 16 > floats.length) {
            throw new IllegalArgumentException("Not enough space to write the result");
        }
        System.arraycopy(this.headView, 0, floats, i, 16);
    }

    public float[] getHeadView() {
        return this.headView;
    }

    public void getQuaternion(float[] floats, int i) {
        float f2;
        float f3;
        float f5;
        float f;
        if (i + 4 > floats.length) {
            throw new IllegalArgumentException("Not enough space to write the result");
        }
        float[] headView = this.headView;
        if (headView[0] + headView[5] + headView[10] < 0.0f) {
            float f4 = headView[0];
            if (f4 <= headView[5] || headView[0] <= headView[10]) {
                float f6 = headView[5];
                if (f6 > headView[10]) {
                    float sqrt3 = (float) Math.sqrt(((headView[5] + 1.0f) - headView[0]) - headView[10]);
                    f3 = sqrt3 * 0.5f;
                    float f7 = 0.5f / sqrt3;
                    f2 = (headView[4] + headView[1]) * f7;
                    float f8 = (headView[9] + headView[6]) * f7;
                    float sqrt4 = f7 * (headView[2] - headView[8]);
                    f5 = f8;
                    f = sqrt4;
                } else {
                    float f9 = headView[10];
                    float sqrt5 = (float) Math.sqrt(((f9 + 1.0f) - headView[0]) - headView[5]);
                    float f10 = sqrt5 * 0.5f;
                    float f11 = 0.5f / sqrt5;
                    f2 = (headView[2] + headView[8]) * f11;
                    f3 = (headView[9] + headView[6]) * f11;
                    float f12 = (headView[4] - headView[1]) * f11;
                    f5 = f10;
                    f = f12;
                }
            } else {
                float sqrt2 = (float) Math.sqrt(((headView[0] + 1.0f) - headView[5]) - headView[10]);
                f2 = sqrt2 * 0.5f;
                float f13 = 0.5f / sqrt2;
                f3 = (headView[4] + headView[1]) * f13;
                float f14 = (headView[2] + headView[8]) * f13;
                float sqrt6 = f13 * (headView[9] - headView[6]);
                f5 = f14;
                f = sqrt6;
            }
        } else {
            float sqrt = (float) Math.sqrt(headView[0] + headView[5] + headView[10] + 1.0f);
            f = sqrt * 0.5f;
            float f15 = 0.5f / sqrt;
            f2 = (headView[9] - headView[6]) * f15;
            f3 = (headView[2] - headView[8]) * f15;
            f5 = f15 * (headView[4] - headView[1]);
        }
        floats[i + 0] = f2;
        floats[i + 1] = f3;
        floats[i + 2] = f5;
        floats[i + 3] = f;
    }

    public void getRightVector(float[] floats, int i) {
        if (i + 3 > floats.length) {
            throw new IllegalArgumentException("Not enough space to write the result");
        }
        for (int j = 0; j < 3; j++) {
            floats[j + i] = this.headView[j * 4];
        }
    }

    public void getTranslation(float[] floats, int i) {
        if (i + 3 > floats.length) {
            throw new IllegalArgumentException("Not enough space to write the result");
        }
        for (int j = 0; j < 3; j++) {
            floats[j + i] = this.headView[j + 12];
        }
    }

    public void getUpVector(float[] floats, int i) {
        if (i + 3 > floats.length) {
            throw new IllegalArgumentException("Not enough space to write the result");
        }
        for (int j = 0; j < 3; j++) {
            floats[j + i] = this.headView[(j * 4) + 1];
        }
    }
}
