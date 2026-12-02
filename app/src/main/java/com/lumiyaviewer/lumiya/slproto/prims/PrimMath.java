package com.lumiyaviewer.lumiya.slproto.prims;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PrimMath.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\b\u0016\u0018\u0000 \u00032\u00020\u0001:\u0001\u0003B\u0005¢\u0006\u0002\u0010\u0002¨\u0006\u0004"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimMath;", "", "()V", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class PrimMath {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final float F_DEG_TO_RAD = 0.017453292f;
    public static final float F_PI = 3.1415927f;

    @JvmStatic
    public static final float lerp(float f, float f2, float f3) {
        return INSTANCE.lerp(f, f2, f3);
    }

    @JvmStatic
    public static final float[] lookAt(LLVector3 lLVector3, LLVector3 lLVector4, LLVector3 lLVector5) {
        return INSTANCE.lookAt(lLVector3, lLVector4, lLVector5);
    }

    /* JADX INFO: compiled from: PrimMath.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0006\n\u0002\u0010\u0014\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J \u0010\u0006\u001a\u00020\u00042\u0006\u0010\u0007\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\u00042\u0006\u0010\t\u001a\u00020\u0004H\u0007J \u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\r2\u0006\u0010\u000f\u001a\u00020\rH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimMath$Companion;", "", "()V", "F_DEG_TO_RAD", "", "F_PI", "lerp", "first", "second", "factor", "lookAt", "", TypedValues.TransitionType.S_FROM, "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", TypedValues.TransitionType.S_TO, "up", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final float lerp(float first, float second, float factor) {
            return ((second - first) * factor) + first;
        }

        @JvmStatic
        public final float[] lookAt(LLVector3 from, LLVector3 to, LLVector3 up) {
            Intrinsics.checkNotNullParameter(from, "from");
            Intrinsics.checkNotNullParameter(to, "to");
            Intrinsics.checkNotNullParameter(up, "up");
            LLVector3 forward = LLVector3.INSTANCE.sub(to, from);
            forward.normVec();
            LLVector3 side = new LLVector3(forward);
            side.setCross(up);
            return new float[]{side.getX(), up.getX(), -forward.getX(), 0.0f, side.getY(), up.getY(), -forward.getY(), 0.0f, side.getZ(), up.getZ(), -forward.getZ(), 0.0f, 0.0f, 0.0f, 0.0f, 1.0f};
        }
    }
}
