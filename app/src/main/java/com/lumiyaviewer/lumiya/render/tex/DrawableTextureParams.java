package com.lumiyaviewer.lumiya.render.tex;

import com.lumiyaviewer.lumiya.slproto.avatar.AvatarTextureFaceIndex;
import java.io.File;
import java.util.Arrays;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: DrawableTextureParams.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\b&\u0018\u0000 \u000f2\u00020\u0001:\u0001\u000fB\u0005¢\u0006\u0002\u0010\u0002J\n\u0010\u0003\u001a\u0004\u0018\u00010\u0004H&J\n\u0010\u0005\u001a\u0004\u0018\u00010\u0006H&J\u0016\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\b2\u0006\u0010\n\u001a\u00020\u000bJ\b\u0010\f\u001a\u00020\rH&J\b\u0010\u000e\u001a\u00020\u0006H&¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;", "", "()V", "avatarFaceIndex", "Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;", "avatarUUID", "Ljava/util/UUID;", "getTextureRawPath", "Ljava/io/File;", "directory", "highQuality", "", "textureClass", "Lcom/lumiyaviewer/lumiya/render/tex/TextureClass;", "uuid", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class DrawableTextureParams {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final DrawableTextureParams create(UUID uuid, TextureClass textureClass) {
        return INSTANCE.create(uuid, textureClass);
    }

    @JvmStatic
    public static final DrawableTextureParams create(UUID uuid, AvatarTextureFaceIndex avatarTextureFaceIndex, UUID uuid2) {
        return INSTANCE.create(uuid, avatarTextureFaceIndex, uuid2);
    }

    /* JADX INFO: renamed from: avatarFaceIndex */
    public abstract AvatarTextureFaceIndex getAvatarFaceIndex();

    /* JADX INFO: renamed from: avatarUUID */
    public abstract UUID getAvatarUUID();

    /* JADX INFO: renamed from: textureClass */
    public abstract TextureClass getTextureClass();

    /* JADX INFO: renamed from: uuid */
    public abstract UUID getUuid();

    public final File getTextureRawPath(File directory, boolean highQuality) {
        Intrinsics.checkNotNullParameter(directory, "directory");
        int hash = getUuid().hashCode();
        int bucket = ((((hash >> 8) ^ hash) ^ (hash >> 16)) ^ (hash >> 24)) & 255;
        String storePath = getTextureClass().getStorePath() + ((getTextureClass() == TextureClass.Prim && highQuality) ? "-hq" : "");
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("%s-raw/%02x/%s.raw", Arrays.copyOf(new Object[]{storePath, Integer.valueOf(bucket), getUuid()}, 3));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return new File(directory, str);
    }

    /* JADX INFO: compiled from: DrawableTextureParams.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0007J$\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\b\u0010\t\u001a\u0004\u0018\u00010\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\u0006H\u0007¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;", "uuid", "Ljava/util/UUID;", "textureClass", "Lcom/lumiyaviewer/lumiya/render/tex/TextureClass;", "avatarTextureFaceIndex", "Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;", "avatarUUID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final DrawableTextureParams create(UUID uuid, TextureClass textureClass) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(textureClass, "textureClass");
            return new AutoValue_DrawableTextureParams(uuid, textureClass, null, null);
        }

        @JvmStatic
        public final DrawableTextureParams create(UUID uuid, AvatarTextureFaceIndex avatarTextureFaceIndex, UUID avatarUUID) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            return new AutoValue_DrawableTextureParams(uuid, TextureClass.Baked, avatarTextureFaceIndex, avatarUUID);
        }
    }
}
