package com.lumiyaviewer.lumiya.render.tex;

import com.lumiyaviewer.lumiya.render.TextureMemoryTracker;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MobileTextureManager.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u0000 \u001b2\u00020\u0001:\u0002\u001b\u001cB\u0005¢\u0006\u0002\u0010\u0002J\u0006\u0010\t\u001a\u00020\nJ\u0006\u0010\u000b\u001a\u00020\nJ\u0006\u0010\f\u001a\u00020\rJ\u0006\u0010\u000e\u001a\u00020\u000fJ6\u0010\u0010\u001a\u00020\n2\u0006\u0010\u0011\u001a\u00020\u00072\u0006\u0010\u0012\u001a\u00020\u000f2\u0006\u0010\u0013\u001a\u00020\u000f2\u0006\u0010\u0014\u001a\u00020\r2\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0018J\u000e\u0010\u0019\u001a\u00020\n2\u0006\u0010\u0011\u001a\u00020\u0007J\u0016\u0010\u001a\u001a\u00020\n2\u0006\u0010\u0011\u001a\u00020\u00072\u0006\u0010\u0015\u001a\u00020\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\b0\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/tex/MobileTextureManager;", "", "()V", "activeVramBytes", "Ljava/util/concurrent/atomic/AtomicLong;", "trackedTextures", "Ljava/util/concurrent/ConcurrentHashMap;", "", "Lcom/lumiyaviewer/lumiya/render/tex/MobileTextureManager$TextureMetadata;", "clearAll", "", "evictLruTextures", "getActiveVramUsageBytes", "", "getTrackedTextureCount", "", "registerTexture", "textureId", "width", "height", "sizeBytes", "cameraDistanceMeters", "", "astcFormat", "Lcom/lumiyaviewer/lumiya/render/tex/AstcTranscoder$TargetAstcFormat;", "unregisterTexture", "updateTextureDistance", "Companion", "TextureMetadata", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class MobileTextureManager {
    public static final float DISTANCE_LOD0_THRESHOLD_METERS = 10.0f;
    public static final float DISTANCE_LOD1_THRESHOLD_METERS = 35.0f;
    public static final long VRAM_HARD_CEILING_BYTES = 2147483648L;
    public static final long VRAM_TARGET_LIMIT_BYTES = 2147483648L;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final MobileTextureManager instance = new MobileTextureManager();
    private final ConcurrentHashMap<String, TextureMetadata> trackedTextures = new ConcurrentHashMap<>();
    private final AtomicLong activeVramBytes = new AtomicLong(0);

    public static final MobileTextureManager getInstance() {
        return INSTANCE.getInstance();
    }

    public MobileTextureManager() {
        TextureMemoryTracker.setMemoryLimit(2147483648L);
    }

    /* JADX INFO: compiled from: MobileTextureManager.kt */
    @Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u001a\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B?\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\n\u0012\b\b\u0002\u0010\u000b\u001a\u00020\b\u0012\u0006\u0010\f\u001a\u00020\r¢\u0006\u0002\u0010\u000eJ\t\u0010\u001f\u001a\u00020\u0003HÆ\u0003J\t\u0010 \u001a\u00020\u0005HÆ\u0003J\t\u0010!\u001a\u00020\u0005HÆ\u0003J\t\u0010\"\u001a\u00020\bHÆ\u0003J\t\u0010#\u001a\u00020\nHÆ\u0003J\t\u0010$\u001a\u00020\bHÆ\u0003J\t\u0010%\u001a\u00020\rHÆ\u0003JO\u0010&\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00052\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\n2\b\b\u0002\u0010\u000b\u001a\u00020\b2\b\b\u0002\u0010\f\u001a\u00020\rHÆ\u0001J\u0013\u0010'\u001a\u00020(2\b\u0010)\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010*\u001a\u00020\u0005HÖ\u0001J\t\u0010+\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\f\u001a\u00020\r¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u001a\u0010\t\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0011\u0010\u0012\"\u0004\b\u0013\u0010\u0014R\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016R\u001a\u0010\u000b\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0017\u0010\u0018\"\u0004\b\u0019\u0010\u001aR\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0018R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001dR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u0016¨\u0006,"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/tex/MobileTextureManager$TextureMetadata;", "", "textureId", "", "width", "", "height", "sizeBytes", "", "cameraDistanceMeters", "", "lastAccessedTimestamp", "astcFormat", "Lcom/lumiyaviewer/lumiya/render/tex/AstcTranscoder$TargetAstcFormat;", "(Ljava/lang/String;IIJFJLcom/lumiyaviewer/lumiya/render/tex/AstcTranscoder$TargetAstcFormat;)V", "getAstcFormat", "()Lcom/lumiyaviewer/lumiya/render/tex/AstcTranscoder$TargetAstcFormat;", "getCameraDistanceMeters", "()F", "setCameraDistanceMeters", "(F)V", "getHeight", "()I", "getLastAccessedTimestamp", "()J", "setLastAccessedTimestamp", "(J)V", "getSizeBytes", "getTextureId", "()Ljava/lang/String;", "getWidth", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "copy", "equals", "", "other", "hashCode", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class TextureMetadata {
        private final AstcTranscoder.TargetAstcFormat astcFormat;
        private float cameraDistanceMeters;
        private final int height;
        private long lastAccessedTimestamp;
        private final long sizeBytes;
        private final String textureId;
        private final int width;

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String component1() {
            return this.textureId;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final int component2() {
            return this.width;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final int component3() {
            return this.height;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final long component4() {
            return this.sizeBytes;
        }

        /* JADX INFO: renamed from: component5, reason: from getter */
        public final float component5() {
            return this.cameraDistanceMeters;
        }

        /* JADX INFO: renamed from: component6, reason: from getter */
        public final long component6() {
            return this.lastAccessedTimestamp;
        }

        /* JADX INFO: renamed from: component7, reason: from getter */
        public final AstcTranscoder.TargetAstcFormat getAstcFormat() {
            return this.astcFormat;
        }

        public final TextureMetadata copy(String textureId, int width, int height, long sizeBytes, float cameraDistanceMeters, long lastAccessedTimestamp, AstcTranscoder.TargetAstcFormat astcFormat) {
            Intrinsics.checkNotNullParameter(textureId, "textureId");
            Intrinsics.checkNotNullParameter(astcFormat, "astcFormat");
            return new TextureMetadata(textureId, width, height, sizeBytes, cameraDistanceMeters, lastAccessedTimestamp, astcFormat);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof TextureMetadata)) {
                return false;
            }
            TextureMetadata textureMetadata = (TextureMetadata) other;
            return Intrinsics.areEqual(this.textureId, textureMetadata.textureId) && this.width == textureMetadata.width && this.height == textureMetadata.height && this.sizeBytes == textureMetadata.sizeBytes && Float.compare(this.cameraDistanceMeters, textureMetadata.cameraDistanceMeters) == 0 && this.lastAccessedTimestamp == textureMetadata.lastAccessedTimestamp && this.astcFormat == textureMetadata.astcFormat;
        }

        public int hashCode() {
            return (((((((((((this.textureId.hashCode() * 31) + Integer.hashCode(this.width)) * 31) + Integer.hashCode(this.height)) * 31) + Long.hashCode(this.sizeBytes)) * 31) + Float.hashCode(this.cameraDistanceMeters)) * 31) + Long.hashCode(this.lastAccessedTimestamp)) * 31) + this.astcFormat.hashCode();
        }

        public String toString() {
            return "TextureMetadata(textureId=" + this.textureId + ", width=" + this.width + ", height=" + this.height + ", sizeBytes=" + this.sizeBytes + ", cameraDistanceMeters=" + this.cameraDistanceMeters + ", lastAccessedTimestamp=" + this.lastAccessedTimestamp + ", astcFormat=" + this.astcFormat + ')';
        }

        public TextureMetadata(String textureId, int width, int height, long sizeBytes, float cameraDistanceMeters, long lastAccessedTimestamp, AstcTranscoder.TargetAstcFormat astcFormat) {
            Intrinsics.checkNotNullParameter(textureId, "textureId");
            Intrinsics.checkNotNullParameter(astcFormat, "astcFormat");
            this.textureId = textureId;
            this.width = width;
            this.height = height;
            this.sizeBytes = sizeBytes;
            this.cameraDistanceMeters = cameraDistanceMeters;
            this.lastAccessedTimestamp = lastAccessedTimestamp;
            this.astcFormat = astcFormat;
        }

        /* JADX WARN: Illegal instructions before constructor call */
        public /* synthetic */ TextureMetadata(String str, int i, int i2, long j, float f, long j2, AstcTranscoder.TargetAstcFormat targetAstcFormat, int i3, DefaultConstructorMarker defaultConstructorMarker) {
            this(str, i, i2, j, f, (i3 & 32) == 0 ? j2 : System.currentTimeMillis(), targetAstcFormat);
        }

        public final String getTextureId() {
            return this.textureId;
        }

        public final int getWidth() {
            return this.width;
        }

        public final int getHeight() {
            return this.height;
        }

        public final long getSizeBytes() {
            return this.sizeBytes;
        }

        public final float getCameraDistanceMeters() {
            return this.cameraDistanceMeters;
        }

        public final void setCameraDistanceMeters(float f) {
            this.cameraDistanceMeters = f;
        }

        public final long getLastAccessedTimestamp() {
            return this.lastAccessedTimestamp;
        }

        public final void setLastAccessedTimestamp(long j) {
            this.lastAccessedTimestamp = j;
        }

    }

    /* JADX INFO: compiled from: MobileTextureManager.kt */
    @Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u000e\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0004J\u000e\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0010\u001a\u00020\u0004R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000R\u001c\u0010\t\u001a\u00020\n8\u0006X\u0087\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b\u000b\u0010\u0002\u001a\u0004\b\f\u0010\r¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/tex/MobileTextureManager$Companion;", "", "()V", "DISTANCE_LOD0_THRESHOLD_METERS", "", "DISTANCE_LOD1_THRESHOLD_METERS", "VRAM_HARD_CEILING_BYTES", "", "VRAM_TARGET_LIMIT_BYTES", "instance", "Lcom/lumiyaviewer/lumiya/render/tex/MobileTextureManager;", "getInstance$annotations", "getInstance", "()Lcom/lumiyaviewer/lumiya/render/tex/MobileTextureManager;", "getAstcFormatForDistance", "Lcom/lumiyaviewer/lumiya/render/tex/AstcTranscoder$TargetAstcFormat;", "distanceMeters", "getLodForDistance", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        @JvmStatic
        public static /* synthetic */ void getInstance$annotations() {
        }

        private Companion() {
        }

        public final MobileTextureManager getInstance() {
            return MobileTextureManager.instance;
        }

        public final int getLodForDistance(float distanceMeters) {
            if (distanceMeters < 10.0f) {
                return 0;
            }
            return distanceMeters <= 35.0f ? 1 : 2;
        }

        public final AstcTranscoder.TargetAstcFormat getAstcFormatForDistance(float distanceMeters) {
            if (distanceMeters > 35.0f) {
                return AstcTranscoder.TargetAstcFormat.ASTC_6x6;
            }
            return AstcTranscoder.TargetAstcFormat.ASTC_4x4;
        }
    }

    public final void registerTexture(String textureId, int width, int height, long sizeBytes, float cameraDistanceMeters, AstcTranscoder.TargetAstcFormat astcFormat) {
        Intrinsics.checkNotNullParameter(textureId, "textureId");
        Intrinsics.checkNotNullParameter(astcFormat, "astcFormat");
        TextureMetadata meta = new TextureMetadata(textureId, width, height, sizeBytes, cameraDistanceMeters, System.currentTimeMillis(), astcFormat);
        TextureMetadata old = this.trackedTextures.put(textureId, meta);
        if (old != null) {
            this.activeVramBytes.addAndGet(-old.getSizeBytes());
            TextureMemoryTracker.releaseTextureMemory((int) old.getSizeBytes());
        }
        this.activeVramBytes.addAndGet(sizeBytes);
        TextureMemoryTracker.allocTextureMemory((int) sizeBytes);
        if (this.activeVramBytes.get() > 2147483648L) {
            evictLruTextures();
        }
    }

    public final void updateTextureDistance(String textureId, float cameraDistanceMeters) {
        Intrinsics.checkNotNullParameter(textureId, "textureId");
        TextureMetadata it = this.trackedTextures.get(textureId);
        if (it != null) {
            it.setCameraDistanceMeters(cameraDistanceMeters);
            it.setLastAccessedTimestamp(System.currentTimeMillis());
        }
    }

    public final void unregisterTexture(String textureId) {
        Intrinsics.checkNotNullParameter(textureId, "textureId");
        TextureMetadata old = this.trackedTextures.remove(textureId);
        if (old != null) {
            this.activeVramBytes.addAndGet(-old.getSizeBytes());
            TextureMemoryTracker.releaseTextureMemory((int) old.getSizeBytes());
        }
    }

    public final void evictLruTextures() {
        if (this.activeVramBytes.get() <= 2147483648L) {
            return;
        }
        Collection<TextureMetadata> collectionValues = this.trackedTextures.values();
        Intrinsics.checkNotNullExpressionValue(collectionValues, "<get-values>(...)");
        final Comparator comparator = new Comparator() { // from class: com.lumiyaviewer.lumiya.render.tex.MobileTextureManager$evictLruTextures$$inlined$compareByDescending$1
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.Comparator
            public final int compare(Object t, Object t2) {
                MobileTextureManager.TextureMetadata it = (MobileTextureManager.TextureMetadata) t2;
                Float fValueOf = Float.valueOf(it.getCameraDistanceMeters());
                MobileTextureManager.TextureMetadata it2 = (MobileTextureManager.TextureMetadata) t;
                return ComparisonsKt.compareValues(fValueOf, Float.valueOf(it2.getCameraDistanceMeters()));
            }
        };
        List<TextureMetadata> candidateList = CollectionsKt.sortedWith(collectionValues, new Comparator() { // from class: com.lumiyaviewer.lumiya.render.tex.MobileTextureManager$evictLruTextures$$inlined$thenBy$1
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.Comparator
            public final int compare(Object t, Object t2) {
                int previousCompare = comparator.compare(t, t2);
                if (previousCompare != 0) {
                    return previousCompare;
                }
                MobileTextureManager.TextureMetadata it = (MobileTextureManager.TextureMetadata) t;
                Long lValueOf = Long.valueOf(it.getLastAccessedTimestamp());
                MobileTextureManager.TextureMetadata it2 = (MobileTextureManager.TextureMetadata) t2;
                return ComparisonsKt.compareValues(lValueOf, Long.valueOf(it2.getLastAccessedTimestamp()));
            }
        });
        for (TextureMetadata meta : candidateList) {
            if (this.activeVramBytes.get() > 2147483648L) {
                unregisterTexture(meta.getTextureId());
            } else {
                return;
            }
        }
    }

    public final long getActiveVramUsageBytes() {
        return this.activeVramBytes.get();
    }

    public final int getTrackedTextureCount() {
        return this.trackedTextures.size();
    }

    public final void clearAll() {
        this.trackedTextures.clear();
        this.activeVramBytes.set(0L);
        TextureMemoryTracker.releaseAllGLMemory();
    }
}
