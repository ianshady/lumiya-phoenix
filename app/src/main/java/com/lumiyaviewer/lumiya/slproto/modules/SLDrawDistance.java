package com.lumiyaviewer.lumiya.slproto.modules;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLDrawDistance.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000b\n\u0002\b\b\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\f\b\u0016\u0018\u0000 #2\u00020\u0001:\u0001#B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u0012\u001a\u00020\u0013J\u0006\u0010\u0014\u001a\u00020\u0013J\u0006\u0010\u0015\u001a\u00020\u0013J\u000e\u0010\u0016\u001a\u00020\u00132\u0006\u0010\u0017\u001a\u00020\u0018J\u000e\u0010\u0019\u001a\u00020\u00132\u0006\u0010\u001a\u001a\u00020\u0006J\u0006\u0010\u001b\u001a\u00020\u0013J\u0006\u0010\u001c\u001a\u00020\u0006J\u0006\u0010\u001d\u001a\u00020\u0006J\u0006\u0010\u001e\u001a\u00020\nJ\u0006\u0010\u001f\u001a\u00020\nJ\u0006\u0010 \u001a\u00020\nJ\u000e\u0010!\u001a\u00020\u00132\u0006\u0010\u001a\u001a\u00020\u0006J\b\u0010\"\u001a\u00020\u0013H\u0002R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006$"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLDrawDistance;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "sLAgentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;)V", "activeDrawDistance", "", "defaultDrawDistanceSince", "", "defaultTimerSet", "", "keepDrawDistance", "keepSelectDistance", "objectSelectDistance", "objectSelectionActive", "wantedDrawDistance", "worldDrawDistance", "worldViewActive", "Disable3DView", "", "DisableKeepDistance", "DisableObjectSelect", "Enable3DView", "i", "", "EnableKeepDistance", "f", "EnableObjectSelect", "getDrawDistanceForUpdate", "getObjectSelectRange", "is3DViewEnabled", "isObjectSelectEnabled", "needUpdateDrawDistance", "setObjectSelectRange", "updateWantedDrawDistance", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLDrawDistance extends SLModule {
    public static final float CHAT_RANGE = 20.0f;
    private static final long DRAW_RANGE_TIMEOUT = 10000;
    public static final float MIN_DRAW_RANGE = 10.5f;
    private float activeDrawDistance;
    private long defaultDrawDistanceSince;
    private boolean defaultTimerSet;
    private volatile boolean keepDrawDistance;
    private float keepSelectDistance;
    private float objectSelectDistance;
    private volatile boolean objectSelectionActive;
    private float wantedDrawDistance;
    private float worldDrawDistance;
    private volatile boolean worldViewActive;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLDrawDistance(SLAgentCircuit sLAgentCircuit) {
        super(sLAgentCircuit);
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
        this.keepSelectDistance = 20.0f;
        this.objectSelectDistance = 20.0f;
        this.wantedDrawDistance = 10.5f;
        this.worldDrawDistance = 20.0f;
    }

    private final synchronized void updateWantedDrawDistance() {
        boolean z = true;
        float max = this.worldViewActive ? Math.max(10.5f, this.worldDrawDistance) : 10.5f;
        if (this.objectSelectionActive) {
            max = Math.max(max, this.objectSelectDistance);
        }
        if (this.keepDrawDistance) {
            max = Math.max(max, this.keepSelectDistance);
        }
        if (!this.worldViewActive && !this.objectSelectionActive) {
            z = this.keepDrawDistance;
        }
        if (z) {
            this.defaultTimerSet = false;
        } else {
            if (!this.defaultTimerSet) {
                this.defaultDrawDistanceSince = System.currentTimeMillis();
                this.defaultTimerSet = true;
            }
            if (!(max == this.wantedDrawDistance) && System.currentTimeMillis() < this.defaultDrawDistanceSince + 10000) {
                max = this.wantedDrawDistance;
            }
        }
        this.wantedDrawDistance = max;
    }

    public final synchronized void Disable3DView() {
        Debug.Log("DrawDistance: Disable 3D View.");
        if (this.worldViewActive) {
            this.worldViewActive = false;
            SLModules modules = getAgentCircuit().getModules();
            Intrinsics.checkNotNull(modules);
            modules.getAvatarControl().DisableFastUpdates();
        }
        getAgentCircuit().TryWakeUp();
    }

    public final synchronized void DisableKeepDistance() {
        this.keepDrawDistance = false;
    }

    public final synchronized void DisableObjectSelect() {
        this.objectSelectionActive = false;
        getAgentCircuit().TryWakeUp();
    }

    public final synchronized void Enable3DView(int i) {
        Debug.Log("Enable3DView: Setting drawDistance to " + i);
        this.worldDrawDistance = i;
        if (!this.worldViewActive) {
            this.worldViewActive = true;
            SLModules modules = getAgentCircuit().getModules();
            Intrinsics.checkNotNull(modules);
            modules.getAvatarControl().EnableFastUpdates();
        }
        SLGridConnection gridConn = getGridConn();
        Intrinsics.checkNotNull(gridConn);
        gridConn.parcelInfo.setDrawDistance(i);
        getAgentCircuit().TryWakeUp();
    }

    public final synchronized void EnableKeepDistance(float f) {
        this.keepDrawDistance = true;
        this.keepSelectDistance = f;
    }

    public final synchronized void EnableObjectSelect() {
        this.objectSelectionActive = true;
        getAgentCircuit().TryWakeUp();
    }

    public final synchronized float getDrawDistanceForUpdate() {
        updateWantedDrawDistance();
        this.activeDrawDistance = this.wantedDrawDistance;
        return this.activeDrawDistance;
    }

    public final synchronized float getObjectSelectRange() {
        return this.objectSelectDistance;
    }

    public final synchronized boolean is3DViewEnabled() {
        return this.worldViewActive;
    }

    public final synchronized boolean isObjectSelectEnabled() {
        return this.objectSelectionActive;
    }

    public final synchronized boolean needUpdateDrawDistance() {
        updateWantedDrawDistance();
        return !(this.wantedDrawDistance == this.activeDrawDistance);
    }

    public final synchronized void setObjectSelectRange(float f) {
        this.objectSelectDistance = f;
        getAgentCircuit().TryWakeUp();
    }
}
