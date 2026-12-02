package com.lumiyaviewer.lumiya.slproto.avatar;

import android.content.res.AssetManager;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.LumiyaApp;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLBaseAvatar.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\b\u0016\u0018\u0000 \r2\u00020\u0001:\u0003\r\u000e\u000fB\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0007\u001a\u0004\u0018\u00010\u00062\u0006\u0010\b\u001a\u00020\u0005J\u0012\u0010\t\u001a\u0004\u0018\u00010\n2\u0006\u0010\u000b\u001a\u00020\fH\u0002R\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLBaseAvatar;", "", "()V", "meshes", "", "Lcom/lumiyaviewer/lumiya/slproto/avatar/MeshIndex;", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLBaseAvatar$MeshEntry;", "getMeshEntry", "meshIndex", "loadMesh", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLPolyMesh;", "str", "", "Companion", "InstanceHolder", "MeshEntry", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLBaseAvatar {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final Map<MeshIndex, MeshEntry> meshes;

    public /* synthetic */ SLBaseAvatar(DefaultConstructorMarker defaultConstructorMarker) {
        this();
    }

    @JvmStatic
    public static final SLBaseAvatar getInstance() {
        return INSTANCE.getInstance();
    }

    private SLBaseAvatar() {
        this.meshes = new EnumMap(MeshIndex.class);
        this.meshes.put(MeshIndex.MESH_ID_HAIR, new MeshEntry(BakedTextureIndex.BAKED_HAIR, AvatarTextureFaceIndex.TEX_HAIR_BAKED, "hairMesh", loadMesh("avatar_hair")));
        this.meshes.put(MeshIndex.MESH_ID_HEAD, new MeshEntry(BakedTextureIndex.BAKED_HEAD, AvatarTextureFaceIndex.TEX_HEAD_BAKED, "headMesh", loadMesh("avatar_head")));
        this.meshes.put(MeshIndex.MESH_ID_EYELASH, new MeshEntry(BakedTextureIndex.BAKED_HEAD, AvatarTextureFaceIndex.TEX_HEAD_BAKED, "eyelashMesh", loadMesh("avatar_eyelashes")));
        this.meshes.put(MeshIndex.MESH_ID_UPPER_BODY, new MeshEntry(BakedTextureIndex.BAKED_UPPER, AvatarTextureFaceIndex.TEX_UPPER_BAKED, "upperBodyMesh", loadMesh("avatar_upper_body")));
        this.meshes.put(MeshIndex.MESH_ID_LOWER_BODY, new MeshEntry(BakedTextureIndex.BAKED_LOWER, AvatarTextureFaceIndex.TEX_LOWER_BAKED, "lowerBodyMesh", loadMesh("avatar_lower_body")));
        this.meshes.put(MeshIndex.MESH_ID_EYEBALL_LEFT, new MeshEntry(BakedTextureIndex.BAKED_EYES, AvatarTextureFaceIndex.TEX_EYES_BAKED, "eyeBallLeftMesh", loadMesh("avatar_eye")));
        this.meshes.put(MeshIndex.MESH_ID_EYEBALL_RIGHT, new MeshEntry(BakedTextureIndex.BAKED_EYES, AvatarTextureFaceIndex.TEX_EYES_BAKED, "eyeBallRightMesh", loadMesh("avatar_eye")));
        this.meshes.put(MeshIndex.MESH_ID_SKIRT, new MeshEntry(BakedTextureIndex.BAKED_SKIRT, AvatarTextureFaceIndex.TEX_SKIRT_BAKED, "skirtMesh", loadMesh("avatar_skirt")));
    }

    /* JADX INFO: compiled from: SLBaseAvatar.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B'\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\b\u0010\b\u001a\u0004\u0018\u00010\t¢\u0006\u0002\u0010\nR\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0004\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0002\u001a\u00020\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLBaseAvatar$MeshEntry;", "", "textureIndex", "Lcom/lumiyaviewer/lumiya/slproto/avatar/BakedTextureIndex;", "textureFaceIndex", "Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;", "meshName", "", "polyMesh", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLPolyMesh;", "(Lcom/lumiyaviewer/lumiya/slproto/avatar/BakedTextureIndex;Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;Ljava/lang/String;Lcom/lumiyaviewer/lumiya/slproto/avatar/SLPolyMesh;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class MeshEntry {
        public String meshName;
        public SLPolyMesh polyMesh;
        public AvatarTextureFaceIndex textureFaceIndex;
        public BakedTextureIndex textureIndex;

        public MeshEntry(BakedTextureIndex textureIndex, AvatarTextureFaceIndex textureFaceIndex, String meshName, SLPolyMesh polyMesh) {
            Intrinsics.checkNotNullParameter(textureIndex, "textureIndex");
            Intrinsics.checkNotNullParameter(textureFaceIndex, "textureFaceIndex");
            Intrinsics.checkNotNullParameter(meshName, "meshName");
            this.textureIndex = textureIndex;
            this.textureFaceIndex = textureFaceIndex;
            this.meshName = meshName;
            this.polyMesh = polyMesh;
        }
    }

    private final SLPolyMesh loadMesh(String str) {
        InputStream inputStream = null;
        Debug.Printf("BaseAvatar: loading mesh for " + str, new Object[0]);
        try {
            AssetManager assetManager = LumiyaApp.INSTANCE.getAssetManager();
            Intrinsics.checkNotNull(assetManager);
            InputStream open = assetManager.open("character/" + str + ".lbm");
            Intrinsics.checkNotNullExpressionValue(open, "open(...)");
            DataInputStream dataInputStream = null;
            if (Intrinsics.areEqual(str, "avatar_head")) {
                inputStream = assetManager.open("character/" + str + ".lbm_0");
                dataInputStream = new DataInputStream(inputStream);
            }
            SLPolyMesh sLPolyMesh = new SLPolyMesh(new DataInputStream(open), dataInputStream);
            open.close();
            if (inputStream != null) {
                inputStream.close();
            }
            return sLPolyMesh;
        } catch (Exception e) {
            Debug.Warning(e);
            return null;
        }
    }

    public final MeshEntry getMeshEntry(MeshIndex meshIndex) {
        Intrinsics.checkNotNullParameter(meshIndex, "meshIndex");
        return this.meshes.get(meshIndex);
    }

    /* JADX INFO: compiled from: SLBaseAvatar.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\bÂ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0011\u0010\u0003\u001a\u00020\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLBaseAvatar$InstanceHolder;", "", "()V", "Instance", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLBaseAvatar;", "getInstance", "()Lcom/lumiyaviewer/lumiya/slproto/avatar/SLBaseAvatar;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class InstanceHolder {
        public static final InstanceHolder INSTANCE = new InstanceHolder();
        private static final SLBaseAvatar Instance = new SLBaseAvatar(null);

        private InstanceHolder() {
        }

        public final SLBaseAvatar getInstance() {
            return Instance;
        }
    }

    /* JADX INFO: compiled from: SLBaseAvatar.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0007¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLBaseAvatar$Companion;", "", "()V", "getInstance", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLBaseAvatar;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SLBaseAvatar getInstance() {
            return InstanceHolder.INSTANCE.getInstance();
        }
    }
}
