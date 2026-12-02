package com.lumiyaviewer.lumiya.voice.common.model;

import android.os.Bundle;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: Voice3DVector.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\t\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0007\u0018\u0000 \u00112\u00020\u0001:\u0001\u0011B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u001d\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\u0006¢\u0006\u0002\u0010\tJ\u0006\u0010\u000e\u001a\u00020\u0003J\b\u0010\u000f\u001a\u00020\u0010H\u0017R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0007\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\u000bR\u0011\u0010\b\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000b¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/voice/common/model/Voice3DVector;", "", "bundle", "Landroid/os/Bundle;", "(Landroid/os/Bundle;)V", "x", "", "y", "z", "(FFF)V", "getX", "()F", "getY", "getZ", "toBundle", "toString", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class Voice3DVector {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final float x;
    private final float y;
    private final float z;

    @JvmStatic
    public static final Voice3DVector fromLLCoords(float f, float f2, float f3) {
        return INSTANCE.fromLLCoords(f, f2, f3);
    }

    public Voice3DVector(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public final float getX() {
        return this.x;
    }

    public final float getY() {
        return this.y;
    }

    public final float getZ() {
        return this.z;
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public Voice3DVector(Bundle bundle) {
        this(bundle.getFloat("x"), bundle.getFloat("y"), bundle.getFloat("z"));
        Intrinsics.checkNotNullParameter(bundle, "bundle");
    }

    public final Bundle toBundle() {
        Bundle $this$toBundle_u24lambda_u240 = new Bundle();
        $this$toBundle_u24lambda_u240.putFloat("x", this.x);
        $this$toBundle_u24lambda_u240.putFloat("y", this.y);
        $this$toBundle_u24lambda_u240.putFloat("z", this.z);
        return $this$toBundle_u24lambda_u240;
    }

    public String toString() {
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("(%.2f, %.2f, %.2f)", Arrays.copyOf(new Object[]{Float.valueOf(this.x), Float.valueOf(this.y), Float.valueOf(this.z)}, 3));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }

    /* JADX INFO: compiled from: Voice3DVector.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J \u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\u0006H\u0007¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/voice/common/model/Voice3DVector$Companion;", "", "()V", "fromLLCoords", "Lcom/lumiyaviewer/lumiya/voice/common/model/Voice3DVector;", "f", "", "f2", "f3", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Voice3DVector fromLLCoords(float f, float f2, float f3) {
            return new Voice3DVector(f, f3, -f2);
        }
    }
}
