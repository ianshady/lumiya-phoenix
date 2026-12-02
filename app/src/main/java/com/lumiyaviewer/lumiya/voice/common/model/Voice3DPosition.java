package com.lumiyaviewer.lumiya.voice.common.model;

import android.os.Bundle;
import java.util.Arrays;
import javax.annotation.Nonnull;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: Voice3DPosition.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0013\n\u0002\u0010\u000e\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B9\b\u0016\u0012\b\b\u0001\u0010\u0005\u001a\u00020\u0006\u0012\b\b\u0001\u0010\u0007\u001a\u00020\u0006\u0012\b\b\u0001\u0010\b\u001a\u00020\u0006\u0012\b\b\u0001\u0010\t\u001a\u00020\u0006\u0012\b\b\u0001\u0010\n\u001a\u00020\u0006¢\u0006\u0002\u0010\u000bJ\u0006\u0010\u0018\u001a\u00020\u0003J\b\u0010\u0019\u001a\u00020\u001aH\u0016R\u001c\u0010\b\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b\f\u0010\r\u001a\u0004\b\u000e\u0010\u000fR\u001c\u0010\n\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b\u0010\u0010\r\u001a\u0004\b\u0011\u0010\u000fR\u001c\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b\u0012\u0010\r\u001a\u0004\b\u0013\u0010\u000fR\u001c\u0010\t\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b\u0014\u0010\r\u001a\u0004\b\u0015\u0010\u000fR\u001c\u0010\u0007\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b\u0016\u0010\r\u001a\u0004\b\u0017\u0010\u000f¨\u0006\u001b"}, d2 = {"Lcom/lumiyaviewer/lumiya/voice/common/model/Voice3DPosition;", "", "bundle", "Landroid/os/Bundle;", "(Landroid/os/Bundle;)V", "position", "Lcom/lumiyaviewer/lumiya/voice/common/model/Voice3DVector;", "velocity", "atOrientation", "upOrientation", "leftOrientation", "(Lcom/lumiyaviewer/lumiya/voice/common/model/Voice3DVector;Lcom/lumiyaviewer/lumiya/voice/common/model/Voice3DVector;Lcom/lumiyaviewer/lumiya/voice/common/model/Voice3DVector;Lcom/lumiyaviewer/lumiya/voice/common/model/Voice3DVector;Lcom/lumiyaviewer/lumiya/voice/common/model/Voice3DVector;)V", "getAtOrientation$annotations", "()V", "getAtOrientation", "()Lcom/lumiyaviewer/lumiya/voice/common/model/Voice3DVector;", "getLeftOrientation$annotations", "getLeftOrientation", "getPosition$annotations", "getPosition", "getUpOrientation$annotations", "getUpOrientation", "getVelocity$annotations", "getVelocity", "toBundle", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class Voice3DPosition {
    private final Voice3DVector atOrientation;
    private final Voice3DVector leftOrientation;
    private final Voice3DVector position;
    private final Voice3DVector upOrientation;
    private final Voice3DVector velocity;

    @Nonnull
    public static /* synthetic */ void getAtOrientation$annotations() {
    }

    @Nonnull
    public static /* synthetic */ void getLeftOrientation$annotations() {
    }

    @Nonnull
    public static /* synthetic */ void getPosition$annotations() {
    }

    @Nonnull
    public static /* synthetic */ void getUpOrientation$annotations() {
    }

    @Nonnull
    public static /* synthetic */ void getVelocity$annotations() {
    }

    public final Voice3DVector getAtOrientation() {
        return this.atOrientation;
    }

    public final Voice3DVector getLeftOrientation() {
        return this.leftOrientation;
    }

    public final Voice3DVector getPosition() {
        return this.position;
    }

    public final Voice3DVector getUpOrientation() {
        return this.upOrientation;
    }

    public final Voice3DVector getVelocity() {
        return this.velocity;
    }

    public Voice3DPosition(Bundle bundle) {
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        Bundle bundle2 = bundle.getBundle("position");
        Intrinsics.checkNotNull(bundle2);
        this.position = new Voice3DVector(bundle2);
        Bundle bundle3 = bundle.getBundle("velocity");
        Intrinsics.checkNotNull(bundle3);
        this.velocity = new Voice3DVector(bundle3);
        Bundle bundle4 = bundle.getBundle("atOrientation");
        Intrinsics.checkNotNull(bundle4);
        this.atOrientation = new Voice3DVector(bundle4);
        Bundle bundle5 = bundle.getBundle("upOrientation");
        Intrinsics.checkNotNull(bundle5);
        this.upOrientation = new Voice3DVector(bundle5);
        Bundle bundle6 = bundle.getBundle("leftOrientation");
        Intrinsics.checkNotNull(bundle6);
        this.leftOrientation = new Voice3DVector(bundle6);
    }

    public Voice3DPosition(@Nonnull Voice3DVector position, @Nonnull Voice3DVector velocity, @Nonnull Voice3DVector atOrientation, @Nonnull Voice3DVector upOrientation, @Nonnull Voice3DVector leftOrientation) {
        Intrinsics.checkNotNullParameter(position, "position");
        Intrinsics.checkNotNullParameter(velocity, "velocity");
        Intrinsics.checkNotNullParameter(atOrientation, "atOrientation");
        Intrinsics.checkNotNullParameter(upOrientation, "upOrientation");
        Intrinsics.checkNotNullParameter(leftOrientation, "leftOrientation");
        this.position = position;
        this.velocity = velocity;
        this.atOrientation = atOrientation;
        this.upOrientation = upOrientation;
        this.leftOrientation = leftOrientation;
    }

    public final Bundle toBundle() {
        Bundle $this$toBundle_u24lambda_u240 = new Bundle();
        $this$toBundle_u24lambda_u240.putBundle("position", this.position.toBundle());
        $this$toBundle_u24lambda_u240.putBundle("velocity", this.velocity.toBundle());
        $this$toBundle_u24lambda_u240.putBundle("atOrientation", this.atOrientation.toBundle());
        $this$toBundle_u24lambda_u240.putBundle("upOrientation", this.upOrientation.toBundle());
        $this$toBundle_u24lambda_u240.putBundle("leftOrientation", this.leftOrientation.toBundle());
        return $this$toBundle_u24lambda_u240;
    }

    public String toString() {
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("(pos %s vel %s at %s up %s left %s)", Arrays.copyOf(new Object[]{this.position, this.velocity, this.atOrientation, this.upOrientation, this.leftOrientation}, 5));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }
}
