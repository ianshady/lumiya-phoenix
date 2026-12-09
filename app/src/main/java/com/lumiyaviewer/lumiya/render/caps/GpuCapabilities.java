package com.lumiyaviewer.lumiya.render.caps;

import kotlin.text.KtTextDefaults;

import kotlin.text.KtTextDefaults;

import android.content.SharedPreferences;
import android.opengl.GLES10;
import android.opengl.GLES20;
import android.os.Build;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.render.GPUDetection;
import java.util.Locale;
import javax.annotation.Nonnull;
import javax.microedition.khronos.egl.EGL;
import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLContext;
import javax.microedition.khronos.egl.EGLDisplay;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: GpuCapabilities.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\t\n\u0002\u0010\b\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u001e\u0018\u0000 82\u00020\u0001:\u000289B¿\u0001\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\t\u0012\u0006\u0010\u000b\u001a\u00020\t\u0012\u0006\u0010\f\u001a\u00020\t\u0012\u0006\u0010\r\u001a\u00020\t\u0012\u0006\u0010\u000e\u001a\u00020\t\u0012\u0006\u0010\u000f\u001a\u00020\t\u0012\u0006\u0010\u0010\u001a\u00020\u0003\u0012\u0006\u0010\u0011\u001a\u00020\t\u0012\u0006\u0010\u0012\u001a\u00020\u0013\u0012\u0006\u0010\u0014\u001a\u00020\u0013\u0012\u0006\u0010\u0015\u001a\u00020\u0013\u0012\u0006\u0010\u0016\u001a\u00020\u0013\u0012\u0006\u0010\u0017\u001a\u00020\u0013\u0012\u0006\u0010\u0018\u001a\u00020\u0013\u0012\u0006\u0010\u0019\u001a\u00020\t\u0012\u0006\u0010\u001a\u001a\u00020\t\u0012\u0006\u0010\u001b\u001a\u00020\u001c¢\u0006\u0002\u0010\u001dR\u0011\u0010\n\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u001fR\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b \u0010!R\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010!R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b#\u0010!R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b$\u0010!R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b%\u0010!R\u0011\u0010\u0011\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u001fR\u0011\u0010\u0018\u001a\u00020\u0013¢\u0006\b\n\u0000\u001a\u0004\b&\u0010'R\u0011\u0010\u0012\u001a\u00020\u0013¢\u0006\b\n\u0000\u001a\u0004\b(\u0010'R\u0011\u0010\u0014\u001a\u00020\u0013¢\u0006\b\n\u0000\u001a\u0004\b)\u0010'R\u0011\u0010\u0016\u001a\u00020\u0013¢\u0006\b\n\u0000\u001a\u0004\b*\u0010'R\u0011\u0010\u0017\u001a\u00020\u0013¢\u0006\b\n\u0000\u001a\u0004\b+\u0010'R\u0011\u0010\u0015\u001a\u00020\u0013¢\u0006\b\n\u0000\u001a\u0004\b,\u0010'R\u0011\u0010\u0010\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b-\u0010!R\u0011\u0010\u001a\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b.\u0010\u001fR\u0011\u0010\u0019\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b/\u0010\u001fR\u0011\u0010\u000b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b0\u0010\u001fR\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b1\u0010\u001fR\u0011\u0010\u001b\u001a\u00020\u001c¢\u0006\b\n\u0000\u001a\u0004\b2\u00103R\u0011\u0010\f\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b4\u0010\u001fR\u0011\u0010\u000f\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b5\u0010\u001fR\u0011\u0010\u000e\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b6\u0010\u001fR\u0011\u0010\r\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b7\u0010\u001f¨\u0006:"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/caps/GpuCapabilities;", "", "glVendor", "", "glRenderer", "glVersion", "glExtensions", "eglVersion", "requestedGl20", "", "contextCreatedEs3", "reportsEs11", "supportsEs3", "supportsVbo", "supportsUbo", "supportsExternalTexture", "missingRequiredExtensions", "isAngleRenderer", "maxTextureSize", "", "maxTextureUnits", "maxVertexUniformVectors", "maxUniformBlockSize", "maxVertexUniformBlocks", "maxFragmentUniformBlocks", "quirkDisableEs3Shaders", "quirkDisableAsyncLoadQueue", "selectedTier", "Lcom/lumiyaviewer/lumiya/render/caps/GpuCapabilities$CompatibilityTier;", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZZZZZZLjava/lang/String;ZIIIIIIZZLcom/lumiyaviewer/lumiya/render/caps/GpuCapabilities$CompatibilityTier;)V", "getContextCreatedEs3", "()Z", "getEglVersion", "()Ljava/lang/String;", "getGlExtensions", "getGlRenderer", "getGlVendor", "getGlVersion", "getMaxFragmentUniformBlocks", "()I", "getMaxTextureSize", "getMaxTextureUnits", "getMaxUniformBlockSize", "getMaxVertexUniformBlocks", "getMaxVertexUniformVectors", "getMissingRequiredExtensions", "getQuirkDisableAsyncLoadQueue", "getQuirkDisableEs3Shaders", "getReportsEs11", "getRequestedGl20", "getSelectedTier", "()Lcom/lumiyaviewer/lumiya/render/caps/GpuCapabilities$CompatibilityTier;", "getSupportsEs3", "getSupportsExternalTexture", "getSupportsUbo", "getSupportsVbo", "Companion", "CompatibilityTier", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GpuCapabilities {
    private static final String PREF_RENDER_TIER_PREFIX = "gpu_tier.gles3.";
    private final boolean contextCreatedEs3;
    private final String eglVersion;
    private final String glExtensions;
    private final String glRenderer;
    private final String glVendor;
    private final String glVersion;
    private final boolean isAngleRenderer;
    private final int maxFragmentUniformBlocks;
    private final int maxTextureSize;
    private final int maxTextureUnits;
    private final int maxUniformBlockSize;
    private final int maxVertexUniformBlocks;
    private final int maxVertexUniformVectors;
    private final String missingRequiredExtensions;
    private final boolean quirkDisableAsyncLoadQueue;
    private final boolean quirkDisableEs3Shaders;
    private final boolean reportsEs11;
    private final boolean requestedGl20;
    private final CompatibilityTier selectedTier;
    private final boolean supportsEs3;
    private final boolean supportsExternalTexture;
    private final boolean supportsUbo;
    private final boolean supportsVbo;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String[] REQUIRED_EXTENSIONS = {"GL_OES_EGL_image_external"};

    /* JADX INFO: compiled from: GpuCapabilities.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/caps/GpuCapabilities$CompatibilityTier;", "", "(Ljava/lang/String;I)V", "TIER_A", "TIER_B", "TIER_C", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum CompatibilityTier {
        TIER_A,
        TIER_B,
        TIER_C;

        private static final /* synthetic */ CompatibilityTier[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<CompatibilityTier> getEntries() {
            return $ENTRIES;
        }
    }

    public /* synthetic */ GpuCapabilities(String str, String str2, String str3, String str4, String str5, boolean z, boolean z2, boolean z3, boolean z4, boolean z5, boolean z6, boolean z7, String str6, boolean z8, int i, int i2, int i3, int i4, int i5, int i6, boolean z9, boolean z10, CompatibilityTier compatibilityTier, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, str3, str4, str5, z, z2, z3, z4, z5, z6, z7, str6, z8, i, i2, i3, i4, i5, i6, z9, z10, compatibilityTier);
    }

    @JvmStatic
    public static final CompatibilityTier chooseTier(boolean z, boolean z2, boolean z3, boolean z4, int i, CompatibilityTier compatibilityTier, boolean z5) {
        return INSTANCE.chooseTier(z, z2, z3, z4, i, compatibilityTier, z5);
    }

    @JvmStatic
    @Nonnull
    public static final GpuCapabilities probe(boolean z, boolean z2) {
        return INSTANCE.probe(z, z2);
    }

    @JvmStatic
    public static final boolean shouldAttemptEs3Context(boolean z) {
        return INSTANCE.shouldAttemptEs3Context(z);
    }

    private GpuCapabilities(String glVendor, String glRenderer, String glVersion, String glExtensions, String eglVersion, boolean requestedGl20, boolean contextCreatedEs3, boolean reportsEs11, boolean supportsEs3, boolean supportsVbo, boolean supportsUbo, boolean supportsExternalTexture, String missingRequiredExtensions, boolean isAngleRenderer, int maxTextureSize, int maxTextureUnits, int maxVertexUniformVectors, int maxUniformBlockSize, int maxVertexUniformBlocks, int maxFragmentUniformBlocks, boolean quirkDisableEs3Shaders, boolean quirkDisableAsyncLoadQueue, CompatibilityTier selectedTier) {
        this.glVendor = glVendor;
        this.glRenderer = glRenderer;
        this.glVersion = glVersion;
        this.glExtensions = glExtensions;
        this.eglVersion = eglVersion;
        this.requestedGl20 = requestedGl20;
        this.contextCreatedEs3 = contextCreatedEs3;
        this.reportsEs11 = reportsEs11;
        this.supportsEs3 = supportsEs3;
        this.supportsVbo = supportsVbo;
        this.supportsUbo = supportsUbo;
        this.supportsExternalTexture = supportsExternalTexture;
        this.missingRequiredExtensions = missingRequiredExtensions;
        this.isAngleRenderer = isAngleRenderer;
        this.maxTextureSize = maxTextureSize;
        this.maxTextureUnits = maxTextureUnits;
        this.maxVertexUniformVectors = maxVertexUniformVectors;
        this.maxUniformBlockSize = maxUniformBlockSize;
        this.maxVertexUniformBlocks = maxVertexUniformBlocks;
        this.maxFragmentUniformBlocks = maxFragmentUniformBlocks;
        this.quirkDisableEs3Shaders = quirkDisableEs3Shaders;
        this.quirkDisableAsyncLoadQueue = quirkDisableAsyncLoadQueue;
        this.selectedTier = selectedTier;
    }

    public final String getGlVendor() {
        return this.glVendor;
    }

    public final String getGlRenderer() {
        return this.glRenderer;
    }

    public final String getGlVersion() {
        return this.glVersion;
    }

    public final String getGlExtensions() {
        return this.glExtensions;
    }

    public final String getEglVersion() {
        return this.eglVersion;
    }

    public final boolean getRequestedGl20() {
        return this.requestedGl20;
    }

    public final boolean getContextCreatedEs3() {
        return this.contextCreatedEs3;
    }

    public final boolean getReportsEs11() {
        return this.reportsEs11;
    }

    public final boolean getSupportsEs3() {
        return this.supportsEs3;
    }

    public final boolean getSupportsVbo() {
        return this.supportsVbo;
    }

    public final boolean getSupportsUbo() {
        return this.supportsUbo;
    }

    public final boolean getSupportsExternalTexture() {
        return this.supportsExternalTexture;
    }

    public final String getMissingRequiredExtensions() {
        return this.missingRequiredExtensions;
    }

    /* JADX INFO: renamed from: isAngleRenderer, reason: from getter */
    public final boolean getIsAngleRenderer() {
        return this.isAngleRenderer;
    }

    public final int getMaxTextureSize() {
        return this.maxTextureSize;
    }

    public final int getMaxTextureUnits() {
        return this.maxTextureUnits;
    }

    public final int getMaxVertexUniformVectors() {
        return this.maxVertexUniformVectors;
    }

    public final int getMaxUniformBlockSize() {
        return this.maxUniformBlockSize;
    }

    public final int getMaxVertexUniformBlocks() {
        return this.maxVertexUniformBlocks;
    }

    public final int getMaxFragmentUniformBlocks() {
        return this.maxFragmentUniformBlocks;
    }

    public final boolean getQuirkDisableEs3Shaders() {
        return this.quirkDisableEs3Shaders;
    }

    public final boolean getQuirkDisableAsyncLoadQueue() {
        return this.quirkDisableAsyncLoadQueue;
    }

    public final CompatibilityTier getSelectedTier() {
        return this.selectedTier;
    }

    /* JADX INFO: compiled from: GpuCapabilities.kt */
    @Metadata(d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0011\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\b\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0015\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002JB\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\u000b2\u0006\u0010\r\u001a\u00020\u000b2\u0006\u0010\u000e\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\t2\u0006\u0010\u0012\u001a\u00020\u000bH\u0007J\u0012\u0010\u0013\u001a\u0004\u0018\u00010\t2\u0006\u0010\u0014\u001a\u00020\u0004H\u0002J\u0010\u0010\u0015\u001a\u00020\u00042\u0006\u0010\u0014\u001a\u00020\u0004H\u0002J\u0010\u0010\u0016\u001a\u00020\u00042\u0006\u0010\u0017\u001a\u00020\u0004H\u0002J\u0018\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u0014\u001a\u00020\u00042\u0006\u0010\u001a\u001a\u00020\tH\u0002J\u0018\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\u001d\u001a\u00020\u000bH\u0007J\b\u0010\u001e\u001a\u00020\u0004H\u0002J\u0018\u0010\u001f\u001a\u00020\u00102\u0006\u0010 \u001a\u00020\u00102\u0006\u0010!\u001a\u00020\"H\u0002J\u0010\u0010#\u001a\u00020\u000b2\u0006\u0010\n\u001a\u00020\u000bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u0016\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00040\u0006X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0007¨\u0006$"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/caps/GpuCapabilities$Companion;", "", "()V", "PREF_RENDER_TIER_PREFIX", "", "REQUIRED_EXTENSIONS", "", "[Ljava/lang/String;", "chooseTier", "Lcom/lumiyaviewer/lumiya/render/caps/GpuCapabilities$CompatibilityTier;", "requestGl20", "", "supportsEs3", "isAngleRenderer", "supportsUbo", "maxTextureSize", "", "persistedTier", "quirkDisableEs3Shaders", "getPersistedTier", "glRenderer", "getTierPreferenceKey", "missingExtensions", "extensions", "persistTier", "", "tier", "probe", "Lcom/lumiyaviewer/lumiya/render/caps/GpuCapabilities;", "contextCreatedEs3", "queryEglVersion", "safeGlInt", "pname", "tmp", "", "shouldAttemptEs3Context", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final boolean shouldAttemptEs3Context(boolean requestGl20) {
            return requestGl20;
        }

        /* JADX WARN: Code duplicated, block: B:18:0x00c7  */
        /* JADX WARN: Code duplicated, block: B:9:0x007e  */
        @JvmStatic
        @Nonnull
        public final GpuCapabilities probe(boolean requestGl20, boolean contextCreatedEs3) {
            boolean supportsVbo;
            boolean isAngleRenderer;
            int majorVersion;
            int maxUniformBlockSize;
            int maxVertexUniformBlocks;
            int maxFragmentUniformBlocks;
            boolean supportsUbo;
            String glVendor = Strings.nullToEmpty(GLES10.glGetString(7936));
            String glRenderer = Strings.nullToEmpty(GLES10.glGetString(7937));
            String glVersion = Strings.nullToEmpty(GLES10.glGetString(7938));
            String glExtensions = Strings.nullToEmpty(GLES10.glGetString(7939));
            String eglVersion = queryEglVersion();
            Intrinsics.checkNotNull(glRenderer);
            Locale US = Locale.US;
            Intrinsics.checkNotNullExpressionValue(US, "US");
            String rendererLower = glRenderer.toLowerCase(US);
            Intrinsics.checkNotNullExpressionValue(rendererLower, "toLowerCase(...)");
            Intrinsics.checkNotNull(glVendor);
            Locale US2 = Locale.US;
            Intrinsics.checkNotNullExpressionValue(US2, "US");
            String vendorLower = glVendor.toLowerCase(US2);
            Intrinsics.checkNotNullExpressionValue(vendorLower, "toLowerCase(...)");
            Intrinsics.checkNotNull(glVersion);
            boolean reportsEs11 = KtTextDefaults.contains$default((CharSequence) glVersion, (CharSequence) "1.1", false, 2, (Object) null);
            if (contextCreatedEs3) {
                supportsVbo = true;
            } else {
                Intrinsics.checkNotNull(glExtensions);
                if (KtTextDefaults.contains$default((CharSequence) glExtensions, (CharSequence) "GL_ARB_vertex_buffer_object", false, 2, (Object) null) || reportsEs11) {
                    supportsVbo = true;
                } else {
                    supportsVbo = false;
                }
            }
            Intrinsics.checkNotNull(glExtensions);
            boolean supportsExternalTexture = KtTextDefaults.contains$default((CharSequence) glExtensions, (CharSequence) "GL_OES_EGL_image_external", false, 2, (Object) null);
            String missingRequiredExtensions = missingExtensions(glExtensions);
            if (KtTextDefaults.contains$default((CharSequence) rendererLower, (CharSequence) "angle", false, 2, (Object) null) || KtTextDefaults.contains$default((CharSequence) vendorLower, (CharSequence) "angle", false, 2, (Object) null)) {
                isAngleRenderer = true;
            } else {
                Locale US3 = Locale.US;
                Intrinsics.checkNotNullExpressionValue(US3, "US");
                String lowerCase = glVersion.toLowerCase(US3);
                Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                if (KtTextDefaults.contains$default((CharSequence) lowerCase, (CharSequence) "angle", false, 2, (Object) null)) {
                    isAngleRenderer = true;
                } else {
                    isAngleRenderer = false;
                }
            }
            int[] value = new int[1];
            int maxTextureSize = safeGlInt(3379, value);
            int maxTextureUnits = safeGlInt(34930, value);
            int maxVertexUniformVectors = safeGlInt(36347, value);
            if (contextCreatedEs3) {
                int majorVersion2 = safeGlInt(33307, value);
                majorVersion = majorVersion2;
            } else {
                majorVersion = 2;
            }
            boolean supportsEs3 = contextCreatedEs3 && majorVersion >= 3;
            if (supportsEs3) {
                int maxUniformBlockSize2 = safeGlInt(35376, value);
                int maxVertexUniformBlocks2 = safeGlInt(35371, value);
                int maxFragmentUniformBlocks2 = safeGlInt(35373, value);
                boolean supportsUbo2 = maxUniformBlockSize2 > 0 && maxVertexUniformBlocks2 > 0;
                maxUniformBlockSize = maxUniformBlockSize2;
                maxVertexUniformBlocks = maxVertexUniformBlocks2;
                maxFragmentUniformBlocks = maxFragmentUniformBlocks2;
                supportsUbo = supportsUbo2;
            } else {
                maxUniformBlockSize = 0;
                maxVertexUniformBlocks = 0;
                maxFragmentUniformBlocks = 0;
                supportsUbo = false;
            }
            GPUDetection detection = new GPUDetection(glRenderer);
            boolean quirkDisableEs3Shaders = Intrinsics.areEqual(detection.detectedFamily.or(""), GPUDetection.GPU_FAMILY_ADRENO) && detection.detectedNumericVersion != -1 && detection.detectedNumericVersion < 330;
            boolean quirkDisableAsyncLoadQueue = KtTextDefaults.contains$default((CharSequence) rendererLower, (CharSequence) "tegra", false, 2, (Object) null);
            CompatibilityTier persistedTier = getPersistedTier(glRenderer);
            CompatibilityTier selectedTier = chooseTier(requestGl20, supportsEs3, isAngleRenderer, supportsUbo, maxTextureSize, persistedTier, quirkDisableEs3Shaders);
            persistTier(glRenderer, selectedTier);
            Debug.AlwaysPrintf("GPU Caps: EGL='%s' GLES='%s' renderer='%s' tier=%s es3=%b angle=%b ubo=%b tex=%d missingExt='%s' quirkEs3=%b quirkAsync=%b", eglVersion, glVersion, glRenderer, selectedTier, Boolean.valueOf(supportsEs3), Boolean.valueOf(isAngleRenderer), Boolean.valueOf(supportsUbo), Integer.valueOf(maxTextureSize), missingRequiredExtensions, Boolean.valueOf(quirkDisableEs3Shaders), Boolean.valueOf(quirkDisableAsyncLoadQueue));
            return new GpuCapabilities(glVendor, glRenderer, glVersion, glExtensions, eglVersion, requestGl20, contextCreatedEs3, reportsEs11, supportsEs3, supportsVbo, supportsUbo, supportsExternalTexture, missingRequiredExtensions, isAngleRenderer, maxTextureSize, maxTextureUnits, maxVertexUniformVectors, maxUniformBlockSize, maxVertexUniformBlocks, maxFragmentUniformBlocks, quirkDisableEs3Shaders, quirkDisableAsyncLoadQueue, selectedTier, null);
        }

        private final String missingExtensions(String extensions) {
            StringBuilder missing = new StringBuilder();
            for (String requiredExtension : GpuCapabilities.REQUIRED_EXTENSIONS) {
                if (!KtTextDefaults.contains$default((CharSequence) extensions, (CharSequence) requiredExtension, false, 2, (Object) null)) {
                    if (missing.length() > 0) {
                        missing.append(' ');
                    }
                    missing.append(requiredExtension);
                }
            }
            String string = missing.toString();
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            return string;
        }

        @JvmStatic
        public final CompatibilityTier chooseTier(boolean requestGl20, boolean supportsEs3, boolean isAngleRenderer, boolean supportsUbo, int maxTextureSize, CompatibilityTier persistedTier, boolean quirkDisableEs3Shaders) {
            // BUILD 7.2: an explicit Advanced-rendering setting beats the
            // persisted probe tier in BOTH directions. requestGl20=false
            // (user turned Advanced off, or the shader-error remedy did)
            // must land on TIER_C even when a capable tier was persisted --
            // before 7.2 the persisted tier was returned first, so the
            // rendererShaderCompileError remedy (advanced_rendering=false)
            // was nullified and the same failing shaders recompiled on
            // every 3D-view entry. Symmetrically, a persisted TIER_C must
            // not short-circuit an explicit ON: it falls through to the
            // capability computation below and re-probes.
            if (!requestGl20) {
                return CompatibilityTier.TIER_C;
            }
            if (persistedTier != null && persistedTier != CompatibilityTier.TIER_C) {
                return persistedTier;
            }
            if (!supportsEs3 || (!isAngleRenderer && (quirkDisableEs3Shaders || !supportsUbo || maxTextureSize < 4096))) {
                return supportsEs3 ? CompatibilityTier.TIER_B : CompatibilityTier.TIER_C;
            }
            return CompatibilityTier.TIER_A;
        }

        private final int safeGlInt(int pname, int[] tmp) {
            try {
                GLES20.glGetIntegerv(pname, tmp, 0);
                return tmp[0];
            } catch (Throwable th) {
                Debug.Warning(th);
                return 0;
            }
        }

        private final String queryEglVersion() {
            EGLDisplay display;
            try {
                EGL egl = EGLContext.getEGL();
                if (!(egl instanceof EGL10) || (display = ((EGL10) egl).eglGetCurrentDisplay()) == null || Intrinsics.areEqual(display, EGL10.EGL_NO_DISPLAY)) {
                    return "";
                }
                String version = ((EGL10) egl).eglQueryString(display, 12372);
                String strNullToEmpty = Strings.nullToEmpty(version);
                Intrinsics.checkNotNullExpressionValue(strNullToEmpty, "nullToEmpty(...)");
                return strNullToEmpty;
            } catch (Throwable th) {
                Debug.Warning(th);
                return "";
            }
        }

        private final String getTierPreferenceKey(String glRenderer) {
            String model = Build.MANUFACTURER + '_' + Build.MODEL;
            return GpuCapabilities.PREF_RENDER_TIER_PREFIX + KtTextDefaults.replace$default(model + '_' + Strings.nullToEmpty(glRenderer), ' ', '_', false, 4, (Object) null);
        }

        private final void persistTier(String glRenderer, CompatibilityTier tier) {
            SharedPreferences preferences = LumiyaApp.INSTANCE.getDefaultSharedPreferences();
            preferences.edit().putString(getTierPreferenceKey(glRenderer), tier.name()).apply();
        }

        private final CompatibilityTier getPersistedTier(String glRenderer) {
            SharedPreferences preferences = LumiyaApp.INSTANCE.getDefaultSharedPreferences();
            String tierName = preferences.getString(getTierPreferenceKey(glRenderer), null);
            if (tierName == null) {
                return null;
            }
            try {
                return CompatibilityTier.valueOf(tierName);
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
    }
}
