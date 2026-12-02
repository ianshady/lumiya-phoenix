package com.lumiyaviewer.lumiya.render;

import kotlin.Metadata;

/* JADX INFO: compiled from: HeadTransformCompat.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\t\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0010\u0010\u0003\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0010\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0012\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/HeadTransformCompat;", "", "()V", "eulerAngles", "", "headTransformMatrix", "lastYaw", "", "neutralYaw", "neutralYawValid", "", "pitchDegrees", "rightVector", "rightVectorRaw", "rotationQuat", "translationVector", "useButtonsYaw", "viewExtraYaw", "yawDegrees", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class HeadTransformCompat {
    public float lastYaw;
    public float neutralYaw;
    public boolean neutralYawValid;
    public float pitchDegrees;
    public float useButtonsYaw;
    public float viewExtraYaw;
    public float yawDegrees;
    public final float[] rotationQuat = new float[4];
    public final float[] translationVector = new float[4];
    public final float[] headTransformMatrix = new float[16];
    public final float[] rightVectorRaw = new float[4];
    public final float[] rightVector = new float[4];
    public final float[] eulerAngles = new float[3];
}
