package com.google.vrtoolkit.cardboard;

import java.lang.reflect.Array;

/* JADX INFO: loaded from: classes21.dex */
class SensorReadingStats {
    private static final String TAG = SensorReadingStats.class.getSimpleName();
    private int numAxes;
    private float[][] sampleBuf;
    private int sampleBufSize;
    private int samplesAdded;
    private int writePos;

    SensorReadingStats(int sampleBufSize, int numAxes) {
        this.sampleBufSize = sampleBufSize;
        this.numAxes = numAxes;
        if (sampleBufSize > 0) {
            if (numAxes <= 0) {
                throw new IllegalArgumentException("numAxes is invalid.");
            }
            this.sampleBuf = (float[][]) Array.newInstance((Class<?>) Float.TYPE, sampleBufSize, numAxes);
            return;
        }
        throw new IllegalArgumentException("sampleBufSize is invalid.");
    }

    void addSample(float[] floats) {
        if (floats.length < this.numAxes) {
            throw new IllegalArgumentException("values.length is less than # of axes.");
        }
        this.writePos = (this.writePos + 1) % this.sampleBufSize;
        for (int var2 = 0; var2 < this.numAxes; var2++) {
            this.sampleBuf[this.writePos][var2] = floats[var2];
        }
        int var3 = this.samplesAdded;
        this.samplesAdded = var3 + 1;
    }

    float getAverage(int var1) {
        if (!statsAvailable()) {
            throw new IllegalStateException("Average not available. Not enough samples.");
        }
        if (var1 >= 0 && var1 < this.numAxes) {
            float var2 = 0.0f;
            for (int var3 = 0; var3 < this.sampleBufSize; var3++) {
                var2 += this.sampleBuf[var3][var1];
            }
            return var2 / this.sampleBufSize;
        }
        throw new IllegalStateException(new StringBuilder(38).append("axis must be between 0 and ").append(this.numAxes - 1).toString());
    }

    float getMaxAbsoluteDeviation() {
        float var1 = 0.0f;
        for (int var2 = 0; var2 < this.numAxes; var2++) {
            var1 = Math.max(var1, getMaxAbsoluteDeviation(var2));
        }
        return var1;
    }

    float getMaxAbsoluteDeviation(int var1) {
        if (var1 >= 0 && var1 < this.numAxes) {
            float average = getAverage(var1);
            float var2 = 0.0f;
            for (int var4 = 0; var4 < this.sampleBufSize; var4++) {
                var2 = Math.max(Math.abs(this.sampleBuf[var4][var1] - average), var2);
            }
            return var2;
        }
        throw new IllegalStateException(new StringBuilder(38).append("axis must be between 0 and ").append(this.numAxes - 1).toString());
    }

    void reset() {
        this.samplesAdded = 0;
        this.writePos = 0;
    }

    boolean statsAvailable() {
        return this.samplesAdded >= this.sampleBufSize;
    }
}
