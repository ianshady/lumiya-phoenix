package com.lumiyaviewer.lumiya.slproto.prims;

import com.lumiyaviewer.lumiya.utils.InternPool;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PrimParamsPool.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\b\u0016\u0018\u0000 \u00032\u00020\u0001:\u0001\u0003B\u0005¢\u0006\u0002\u0010\u0002¨\u0006\u0004"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimParamsPool;", "", "()V", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class PrimParamsPool {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static InternPool<PrimPathParams> pathParamsPool = new InternPool<>();
    public static InternPool<PrimProfileParams> profileParamsPool = new InternPool<>();
    public static InternPool<PrimVolumeParams> volumeParamsPool = new InternPool<>();
    public static InternPool<PrimDrawParams> drawParamsPool = new InternPool<>();

    @JvmStatic
    public static final PrimDrawParams get(PrimDrawParams primDrawParams) {
        return INSTANCE.get(primDrawParams);
    }

    @JvmStatic
    public static final PrimPathParams get(PrimPathParams primPathParams) {
        return INSTANCE.get(primPathParams);
    }

    @JvmStatic
    public static final PrimProfileParams get(PrimProfileParams primProfileParams) {
        return INSTANCE.get(primProfileParams);
    }

    @JvmStatic
    public static final PrimVolumeParams get(PrimVolumeParams primVolumeParams) {
        return INSTANCE.get(primVolumeParams);
    }

    /* JADX INFO: compiled from: PrimParamsPool.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\f\u001a\u00020\u00052\u0006\u0010\r\u001a\u00020\u0005H\u0007J\u0010\u0010\f\u001a\u00020\u00072\u0006\u0010\u000e\u001a\u00020\u0007H\u0007J\u0010\u0010\f\u001a\u00020\t2\u0006\u0010\u000f\u001a\u00020\tH\u0007J\u0010\u0010\f\u001a\u00020\u000b2\u0006\u0010\u0010\u001a\u00020\u000bH\u0007R\u0018\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0018\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00070\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0018\u0010\b\u001a\b\u0012\u0004\u0012\u00020\t0\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0018\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u000b0\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimParamsPool$Companion;", "", "()V", "drawParamsPool", "Lcom/lumiyaviewer/lumiya/utils/InternPool;", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimDrawParams;", "pathParamsPool", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimPathParams;", "profileParamsPool", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimProfileParams;", "volumeParamsPool", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;", "get", "primDrawParams", "primPathParams", "primProfileParams", "primVolumeParams", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final PrimDrawParams get(PrimDrawParams primDrawParams) {
            Intrinsics.checkNotNullParameter(primDrawParams, "primDrawParams");
            return PrimParamsPool.drawParamsPool.intern(primDrawParams);
        }

        @JvmStatic
        public final PrimPathParams get(PrimPathParams primPathParams) {
            Intrinsics.checkNotNullParameter(primPathParams, "primPathParams");
            return PrimParamsPool.pathParamsPool.intern(primPathParams);
        }

        @JvmStatic
        public final PrimProfileParams get(PrimProfileParams primProfileParams) {
            Intrinsics.checkNotNullParameter(primProfileParams, "primProfileParams");
            return PrimParamsPool.profileParamsPool.intern(primProfileParams);
        }

        @JvmStatic
        public final PrimVolumeParams get(PrimVolumeParams primVolumeParams) {
            Intrinsics.checkNotNullParameter(primVolumeParams, "primVolumeParams");
            return PrimParamsPool.volumeParamsPool.intern(primVolumeParams);
        }
    }
}
