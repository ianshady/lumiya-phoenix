package com.lumiyaviewer.lumiya.ui.render.vr;

import kotlin.Metadata;

/* JADX INFO: compiled from: VrInputState.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\b\u0018\u0000 \u00102\u00020\u0001:\u0001\u0010B-\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ\u0006\u0010\u000b\u001a\u00020\tJ\u0006\u0010\f\u001a\u00020\u0006J\u0006\u0010\r\u001a\u00020\u0006J\u0006\u0010\u000e\u001a\u00020\u0003J\u0006\u0010\u000f\u001a\u00020\u0003R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/vr/VrInputState;", "", "appButtonPressed", "", "touching", "touchX", "", "touchY", "connectionState", "", "(ZZFFI)V", "getConnectionState", "getTouchX", "getTouchY", "isAppButtonPressed", "isTouching", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class VrInputState {
    public static final VrInputState EMPTY = new VrInputState(false, false, 0.0f, 0.0f, 0);
    private final boolean appButtonPressed;
    private final int connectionState;
    private final float touchX;
    private final float touchY;
    private final boolean touching;

    public VrInputState(boolean appButtonPressed, boolean touching, float touchX, float touchY, int connectionState) {
        this.appButtonPressed = appButtonPressed;
        this.touching = touching;
        this.touchX = touchX;
        this.touchY = touchY;
        this.connectionState = connectionState;
    }

    /* JADX INFO: renamed from: isAppButtonPressed, reason: from getter */
    public final boolean getAppButtonPressed() {
        return this.appButtonPressed;
    }

    /* JADX INFO: renamed from: isTouching, reason: from getter */
    public final boolean getTouching() {
        return this.touching;
    }

    public final float getTouchX() {
        return this.touchX;
    }

    public final float getTouchY() {
        return this.touchY;
    }

    public final int getConnectionState() {
        return this.connectionState;
    }
}
