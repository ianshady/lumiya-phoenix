package com.lumiyaviewer.lumiya.ui.render.vr;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import kotlin.Metadata;

/* JADX INFO: compiled from: VrPose.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\bf\u0018\u00002\u00020\u0001J\u0018\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H&J\u0018\u0010\b\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H&J\u0018\u0010\t\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H&J\u0018\u0010\n\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H&J\u0018\u0010\u000b\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H&¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/vr/VrPose;", "", "getEulerAngles", "", "out", "", TypedValues.CycleType.S_WAVE_OFFSET, "", "getHeadView", "getQuaternion", "getRightVector", "getTranslation", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface VrPose {
    void getEulerAngles(float[] out, int offset);

    void getHeadView(float[] out, int offset);

    void getQuaternion(float[] out, int offset);

    void getRightVector(float[] out, int offset);

    void getTranslation(float[] out, int offset);
}
