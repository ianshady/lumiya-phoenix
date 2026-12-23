package com.lumiyaviewer.lumiya.slproto.modules.texfetcher;

import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.render.tex.TexturePriority;
import com.lumiyaviewer.lumiya.slproto.avatar.AvatarTextureFaceIndex;
import com.lumiyaviewer.lumiya.utils.HasPriority;
import java.io.File;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: SLTextureFetchRequest.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000 \u00182\u00020\u0001:\u0002\u0018\u0019B?\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u0012\b\u0010\b\u001a\u0004\u0018\u00010\t\u0012\b\u0010\n\u001a\u0004\u0018\u00010\u0003\u0012\b\u0010\u000b\u001a\u0004\u0018\u00010\f¢\u0006\u0002\u0010\rJ\u0010\u0010\u0015\u001a\u00020\u00162\b\u0010\u0017\u001a\u0004\u0018\u00010\u000fR\u0014\u0010\b\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\u0004\u0018\u00010\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u0004\u0018\u00010\f8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\u0004\u0018\u00010\u000f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\u00020\u00058VX\u0096\u0004¢\u0006\u0006\u001a\u0004\b\u0012\u0010\u0013R\u0014\u0010\u0006\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0002\u001a\u0004\u0018\u00010\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0004\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetchRequest;", "Lcom/lumiyaviewer/lumiya/utils/HasPriority;", "textureID", "Ljava/util/UUID;", "textureLayer", "", "textureClass", "Lcom/lumiyaviewer/lumiya/render/tex/TextureClass;", "avatarFaceIndex", "Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;", "avatarUUID", "destFile", "Ljava/io/File;", "(Ljava/util/UUID;ILcom/lumiyaviewer/lumiya/render/tex/TextureClass;Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;Ljava/util/UUID;Ljava/io/File;)V", "onFetchComplete", "Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetchRequest$TextureFetchCompleteListener;", "outputFile", "priority", "getPriority", "()I", "visibleRangeCategory", "setOnFetchComplete", "", "textureFetchCompleteListener", "Companion", "TextureFetchCompleteListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLTextureFetchRequest implements HasPriority {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public AvatarTextureFaceIndex avatarFaceIndex;
    public UUID avatarUUID;
    public final File destFile;
    public TextureFetchCompleteListener onFetchComplete;
    public File outputFile;
    public TextureClass textureClass;
    public UUID textureID;
    public int textureLayer;
    private int visibleRangeCategory = -1;

    /* JADX INFO: compiled from: SLTextureFetchRequest.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetchRequest$TextureFetchCompleteListener;", "", "OnTextureFetchComplete", "", "sLTextureFetchRequest", "Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetchRequest;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface TextureFetchCompleteListener {
        void OnTextureFetchComplete(SLTextureFetchRequest sLTextureFetchRequest);
    }

    @JvmStatic
    public static final int getPriorityForClass(TextureClass textureClass, int i) {
        return INSTANCE.getPriorityForClass(textureClass, i);
    }

    public SLTextureFetchRequest(UUID textureID, int textureLayer, TextureClass textureClass, AvatarTextureFaceIndex avatarFaceIndex, UUID avatarUUID, File destFile) {
        this.textureID = textureID;
        this.textureLayer = textureLayer;
        this.textureClass = textureClass;
        this.avatarFaceIndex = avatarFaceIndex;
        this.avatarUUID = avatarUUID;
        this.destFile = destFile;
    }

    @Override // com.lumiyaviewer.lumiya.utils.HasPriority
    public int getPriority() {
        return INSTANCE.getPriorityForClass(this.textureClass, this.visibleRangeCategory);
    }

    /* BUILD 9.106: visible-range category finally wired
     * (was initialised -1 and never set, so every Prim
     * texture queued as PrimInvisible on the UDP path). */
    public final void setVisibleRangeCategory(int category) {
        this.visibleRangeCategory = category;
    }
    public final int getVisibleRangeCategory() {
        return this.visibleRangeCategory;
    }

    public final void setOnFetchComplete(TextureFetchCompleteListener textureFetchCompleteListener) {
        this.onFetchComplete = textureFetchCompleteListener;
    }

    /* JADX INFO: compiled from: SLTextureFetchRequest.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001a\u0010\u0003\u001a\u00020\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u00062\u0006\u0010\u0007\u001a\u00020\u0004H\u0007¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetchRequest$Companion;", "", "()V", "getPriorityForClass", "", "textureClass", "Lcom/lumiyaviewer/lumiya/render/tex/TextureClass;", "i", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {

        /* JADX INFO: compiled from: SLTextureFetchRequest.kt */
        @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
        public /* synthetic */ class WhenMappings {
            public static final /* synthetic */ int[] $EnumSwitchMapping$0;

            static {
                int[] iArr = new int[TextureClass.values().length];
                try {
                    iArr[TextureClass.Asset.ordinal()] = 1;
                } catch (NoSuchFieldError e) {
                }
                try {
                    iArr[TextureClass.Baked.ordinal()] = 2;
                } catch (NoSuchFieldError e2) {
                }
                try {
                    iArr[TextureClass.Prim.ordinal()] = 3;
                } catch (NoSuchFieldError e3) {
                }
                try {
                    iArr[TextureClass.Sculpt.ordinal()] = 4;
                } catch (NoSuchFieldError e4) {
                }
                try {
                    iArr[TextureClass.Terrain.ordinal()] = 5;
                } catch (NoSuchFieldError e5) {
                }
                $EnumSwitchMapping$0 = iArr;
            }
        }

        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final int getPriorityForClass(TextureClass textureClass, int i) {
            switch (textureClass == null ? -1 : WhenMappings.$EnumSwitchMapping$0[textureClass.ordinal()]) {
                case 1:
                    return TexturePriority.Asset.ordinal();
                case 2:
                    return TexturePriority.PrimVisibleClose.ordinal();
                case 3:
                    switch (i) {
                        case -1:
                            return TexturePriority.PrimInvisible.ordinal();
                        case 0:
                            return TexturePriority.PrimVisibleClose.ordinal();
                        case 1:
                            return TexturePriority.PrimVisibleMedium.ordinal();
                        default:
                            return TexturePriority.PrimVisibleFar.ordinal();
                    }
                case 4:
                    return TexturePriority.Sculpt.ordinal();
                case 5:
                    return TexturePriority.Terrain.ordinal();
                default:
                    return TexturePriority.Lowest.ordinal();
            }
        }
    }
}
