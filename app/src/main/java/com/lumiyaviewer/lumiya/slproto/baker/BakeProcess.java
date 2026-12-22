package com.lumiyaviewer.lumiya.slproto.baker;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Table;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarPart;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearable;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearableData;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearableType;
import com.lumiyaviewer.lumiya.slproto.avatar.AvatarTextureFaceIndex;
import com.lumiyaviewer.lumiya.slproto.avatar.BakedTextureIndex;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAvatarParams;
import com.lumiyaviewer.lumiya.slproto.events.SLBakingProgressEvent;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.modules.texuploader.SLTextureUploadRequest;
import com.lumiyaviewer.lumiya.slproto.modules.texuploader.SLTextureUploader;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: BakeProcess.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000\u0094\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0010\b\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001:\u0003789B7\u0012\u0018\u0010\u0002\u001a\u0014\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0003\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\n\u0012\u0006\u0010\u000b\u001a\u00020\f¢\u0006\u0002\u0010\rJ\u0010\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020 H\u0016J\b\u0010!\u001a\u00020\"H\u0002J\b\u0010#\u001a\u00020\u001eH\u0002J.\u0010$\u001a\u000e\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020\u00170\u00152\u0018\u0010%\u001a\u0014\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0003H\u0002J\u0006\u0010&\u001a\u00020\u001eJ\u0012\u0010'\u001a\u00020\u001e2\b\u0010(\u001a\u0004\u0018\u00010\"H\u0002J\u001d\u0010)\u001a\n\u0012\u0004\u0012\u00020*\u0018\u00010\u001b2\u0006\u0010+\u001a\u00020,H\u0000¢\u0006\u0002\b-J\u001d\u0010.\u001a\u00020\u00172\u0006\u0010/\u001a\u00020\u00162\u0006\u00100\u001a\u000201H\u0000¢\u0006\u0002\b2J\b\u00103\u001a\u000204H\u0002J\b\u00105\u001a\u000204H\u0002J\u0006\u00106\u001a\u00020\u001eR\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00110\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u0014\u001a\u0010\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020\u0017\u0018\u00010\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0019X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R$\u0010\u001a\u001a\u0018\u0012\u0004\u0012\u00020\u0006\u0012\u000e\u0012\f\u0012\b\u0012\u00060\u001cR\u00020\u00000\u001b0\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\u0002\u001a\u0014\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006:"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/baker/BakeProcess;", "Lcom/lumiyaviewer/lumiya/slproto/modules/texuploader/SLTextureUploadRequest$TextureUploadCompleteListener;", "wornWearables", "Lcom/google/common/collect/Table;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableType;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearable;", "avatarAppearance", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarAppearance;", "uploader", "Lcom/lumiyaviewer/lumiya/slproto/modules/texuploader/SLTextureUploader;", "eventBus", "Lcom/lumiyaviewer/lumiya/eventbus/EventBus;", "(Lcom/google/common/collect/Table;Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarAppearance;Lcom/lumiyaviewer/lumiya/slproto/modules/texuploader/SLTextureUploader;Lcom/lumiyaviewer/lumiya/eventbus/EventBus;)V", "bakedImages", "", "Lcom/lumiyaviewer/lumiya/slproto/avatar/BakedTextureIndex;", "Lcom/lumiyaviewer/lumiya/slproto/baker/BakedImage;", "bakingThread", "Ljava/lang/Thread;", "paramValues", "", "", "", "textureReadyLock", "", "wearables", "", "Lcom/lumiyaviewer/lumiya/slproto/baker/BakeProcess$WearableTextureData;", "OnTextureUploadComplete", "", "sLTextureUploadRequest", "Lcom/lumiyaviewer/lumiya/slproto/modules/texuploader/SLTextureUploadRequest;", "PrepareAvatarTextureEntry", "Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntry;", "bakeAppearance", "calcAllParamValues", "table", "cancel", "finishBaking", "sLTextureEntry", "getLocalTexture", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "avatarTextureFaceIndex", "Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;", "getLocalTexture$app_debug", "getParamWeight", "i", "avatarParam", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParams$AvatarParam;", "getParamWeight$app_debug", "isTexturesReady", "", "isWearingSkirt", "notifyTextureReady", "BakedImageUploadRequest", "DefaultTextureException", "WearableTextureData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class BakeProcess implements SLTextureUploadRequest.TextureUploadCompleteListener {
    private final SLAvatarAppearance avatarAppearance;
    private final Map<BakedTextureIndex, BakedImage> bakedImages;
    private final Thread bakingThread;
    private final EventBus eventBus;
    private Map<Integer, Float> paramValues;
    private final Object textureReadyLock;
    private final SLTextureUploader uploader;
    private final Map<SLWearable, List<WearableTextureData>> wearables;
    private final Table<SLWearableType, UUID, SLWearable> wornWearables;

    /* JADX INFO: compiled from: BakeProcess.kt */
    @Metadata(d1 = {"\u0000\u0010\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00060\u0001j\u0002`\u0002B\u0005¢\u0006\u0002\u0010\u0003¨\u0006\u0004"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/baker/BakeProcess$DefaultTextureException;", "Ljava/lang/Exception;", "Lkotlin/Exception;", "()V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class DefaultTextureException extends Exception {
    }

    public BakeProcess(Table<SLWearableType, UUID, SLWearable> wornWearables, SLAvatarAppearance avatarAppearance, SLTextureUploader uploader, EventBus eventBus) {
        Intrinsics.checkNotNullParameter(wornWearables, "wornWearables");
        Intrinsics.checkNotNullParameter(avatarAppearance, "avatarAppearance");
        Intrinsics.checkNotNullParameter(uploader, "uploader");
        Intrinsics.checkNotNullParameter(eventBus, "eventBus");
        this.wornWearables = wornWearables;
        this.avatarAppearance = avatarAppearance;
        this.uploader = uploader;
        this.eventBus = eventBus;
        this.wearables = new IdentityHashMap();
        this.textureReadyLock = new Object();
        this.bakedImages = new EnumMap(BakedTextureIndex.class);
        Debug.Printf("Baking: new BakeProcess created", new Object[0]);
        for (SLWearable sLWearable : this.wornWearables.values()) {
            SLWearableData wearableData = sLWearable.getWearableData();
            ArrayList arrayList = new ArrayList(wearableData.textures.size());
            UnmodifiableIterator<SLWearableData.WearableTexture> it = wearableData.textures.iterator();
            while (it.hasNext()) {
                SLWearableData.WearableTexture wearableTexture = it.next();
                Intrinsics.checkNotNull(wearableTexture);
                arrayList.add(new WearableTextureData(this, wearableTexture));
            }
            Map<SLWearable, List<WearableTextureData>> map = this.wearables;
            Intrinsics.checkNotNull(sLWearable);
            map.put(sLWearable, arrayList);
        }
        this.bakingThread = new Thread(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.baker.BakeProcess$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                BakeProcess._init_$lambda$0(BakeProcess.this);
            }
        }, "Baker");
        this.bakingThread.start();
    }

    /* JADX INFO: compiled from: BakeProcess.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0002\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bR\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/baker/BakeProcess$BakedImageUploadRequest;", "Lcom/lumiyaviewer/lumiya/slproto/modules/texuploader/SLTextureUploadRequest;", "bakedImage", "Lcom/lumiyaviewer/lumiya/slproto/baker/BakedImage;", "bakedIndex", "Lcom/lumiyaviewer/lumiya/slproto/avatar/BakedTextureIndex;", "file", "Ljava/io/File;", "(Lcom/lumiyaviewer/lumiya/slproto/baker/BakedImage;Lcom/lumiyaviewer/lumiya/slproto/avatar/BakedTextureIndex;Ljava/io/File;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class BakedImageUploadRequest extends SLTextureUploadRequest {
        public final BakedImage bakedImage;
        public final BakedTextureIndex bakedIndex;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public BakedImageUploadRequest(BakedImage bakedImage, BakedTextureIndex bakedIndex, File file) {
            super(file, bakedIndex.ordinal());
            Intrinsics.checkNotNullParameter(bakedImage, "bakedImage");
            Intrinsics.checkNotNullParameter(bakedIndex, "bakedIndex");
            Intrinsics.checkNotNullParameter(file, "file");
            this.bakedImage = bakedImage;
            this.bakedIndex = bakedIndex;
        }
    }

    /* JADX INFO: compiled from: BakeProcess.kt */
    @Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0006\b\u0082\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u001a\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\f2\u0006\u0010\r\u001a\u00020\bH\u0016J\u0006\u0010\u000e\u001a\u00020\u0003J\b\u0010\u000f\u001a\u0004\u0018\u00010\u0006J\u0006\u0010\u0010\u001a\u00020\bJ\u0006\u0010\u0011\u001a\u00020\nR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/baker/BakeProcess$WearableTextureData;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "texture", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableData$WearableTexture;", "(Lcom/lumiyaviewer/lumiya/slproto/baker/BakeProcess;Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableData$WearableTexture;)V", "textureData", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "textureReady", "", "OnResourceReady", "", "obj", "", "z", "getTexture", "getTextureData", "getTextureReady", "requestData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class WearableTextureData implements ResourceConsumer {
        private final SLWearableData.WearableTexture texture;
        public volatile OpenJPEG textureData;
        public volatile boolean textureReady;
        final /* synthetic */ BakeProcess this$0;

        public WearableTextureData(BakeProcess this$0, SLWearableData.WearableTexture texture) {
            Intrinsics.checkNotNullParameter(texture, "texture");
            this.this$0 = this$0;
            this.texture = texture;
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
        public void OnResourceReady(Object obj, boolean z) {
            if (obj instanceof OpenJPEG) {
                this.textureData = (OpenJPEG) obj;
            }
            this.textureReady = true;
            this.this$0.notifyTextureReady();
        }

        public final SLWearableData.WearableTexture getTexture() {
            return this.texture;
        }

        public final OpenJPEG getTextureData() {
            return this.textureData;
        }

        public final boolean getTextureReady() {
            return this.textureReady;
        }

        public final void requestData() {
            TextureCache.INSTANCE.getInstance().RequestResource(DrawableTextureParams.INSTANCE.create(this.texture.textureID, TextureClass.Asset), this);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$0(BakeProcess this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.bakeAppearance();
    }

    // Build 9.18: BoM-only channels (left arm/leg, aux1-3) bake
    // only when a worn tattoo supplies that channel -- the skirt
    // precedent. Without this gate an absent aux tattoo would
    // bake and upload a blank and set face 42 to it instead of
    // leaving it absent. On SSB grids the server bakes aux and
    // this local path never runs.
    private final boolean shouldBake(BakedTextureIndex bakedTextureIndex, boolean isWearingSkirt) {
        if (bakedTextureIndex == BakedTextureIndex.BAKED_SKIRT) {
            return isWearingSkirt;
        }
        AvatarTextureFaceIndex tattooFace;
        switch (bakedTextureIndex) {
            case BAKED_LEFT_ARM: tattooFace = AvatarTextureFaceIndex.TEX_LEFT_ARM_TATTOO; break;
            case BAKED_LEFT_LEG: tattooFace = AvatarTextureFaceIndex.TEX_LEFT_LEG_TATTOO; break;
            case BAKED_AUX1: tattooFace = AvatarTextureFaceIndex.TEX_AUX1_TATTOO; break;
            case BAKED_AUX2: tattooFace = AvatarTextureFaceIndex.TEX_AUX2_TATTOO; break;
            case BAKED_AUX3: tattooFace = AvatarTextureFaceIndex.TEX_AUX3_TATTOO; break;
            default: return true;
        }
        for (List<WearableTextureData> list : this.wearables.values()) {
            for (WearableTextureData wearableTextureData : list) {
                SLWearableData.WearableTexture texture = wearableTextureData.getTexture();
                if (texture.layer == tattooFace.ordinal() && texture.textureID != null
                        && !Intrinsics.areEqual(texture.textureID, DrawableAvatarPart.DEFAULT_AVATAR_TEXTURE)) {
                    return true;
                }
            }
        }
        return false;
    }

    private final SLTextureEntry PrepareAvatarTextureEntry() {
        UUID uploadedID;
        SLTextureEntryFace create = SLTextureEntryFace.INSTANCE.create(new MutableSLTextureEntryFace(-1));
        SLTextureEntryFace[] sLTextureEntryFaceArr = new SLTextureEntryFace[45]; // Build 9.18: aux bakes live at faces 40-44
        for (BakedTextureIndex bakedTextureIndex : BakedTextureIndex.INSTANCE.valuesCustom()) {
            int ordinal = bakedTextureIndex.getFaceIndex().ordinal();
            BakedImage bakedImage = this.bakedImages.get(bakedTextureIndex);
            if (bakedImage != null && (uploadedID = bakedImage.getUploadedID()) != null) {
                MutableSLTextureEntryFace mutableSLTextureEntryFace = new MutableSLTextureEntryFace(0);
                mutableSLTextureEntryFace.setTextureID(uploadedID);
                sLTextureEntryFaceArr[ordinal] = SLTextureEntryFace.INSTANCE.create(mutableSLTextureEntryFace);
            }
        }
        SLTextureEntry.Companion companion = SLTextureEntry.INSTANCE;
        Intrinsics.checkNotNull(create);
        return companion.create(create, sLTextureEntryFaceArr);
    }

    private final void bakeAppearance() {
        Debug.Printf("Baking: Requesting texture data.", new Object[0]);
        Iterator<List<WearableTextureData>> it = this.wearables.values().iterator();
        while (it.hasNext()) {
            for (WearableTextureData wearableTextureData : it.next()) {
                wearableTextureData.requestData();
            }
        }
        synchronized (this.textureReadyLock) {
            while (!isTexturesReady()) {
                try {
                    Object obj = this.textureReadyLock;
                    Intrinsics.checkNotNull(obj, "null cannot be cast to non-null type java.lang.Object");
                    obj.wait();
                } catch (InterruptedException e) {
                    finishBaking(null);
                    Debug.Printf("Baking: Interrupted before textures were ready.", new Object[0]);
                    return;
                }
            }
            Unit unit = Unit.INSTANCE;
        }
        Debug.Log("Baking: calculating param values...");
        this.paramValues = calcAllParamValues(this.wornWearables);
        Debug.Log("Baking: baking...");
        boolean isWearingSkirt = isWearingSkirt();
        File cacheDir = GlobalOptions.INSTANCE.getInstance().getCacheDir("baker");
        cacheDir.mkdirs();
        for (BakedTextureIndex bakedTextureIndex : BakedTextureIndex.INSTANCE.valuesCustom()) {
            if (Thread.interrupted()) {
                Debug.Log("Baking: interrupted.");
                this.eventBus.publish(new SLBakingProgressEvent(false, true, 0));
                finishBaking(null);
                return;
            }
            if (shouldBake(bakedTextureIndex, isWearingSkirt)) {
                Debug.Log("Baking: Baking layer " + bakedTextureIndex);
                BakeLayerSet bakeLayerSet = BakeLayers.layerSets.get(bakedTextureIndex);
                Intrinsics.checkNotNull(bakeLayerSet);
                BakedImage bakedImage = new BakedImage(bakeLayerSet);
                this.bakedImages.put(bakedTextureIndex, bakedImage);
                bakedImage.Bake(this);
                if (Thread.interrupted()) {
                    Debug.Log("Baking: interrupted.");
                    this.eventBus.publish(new SLBakingProgressEvent(false, true, 0));
                    finishBaking(null);
                    return;
                }
                try {
                    File file = new File(cacheDir, bakedTextureIndex + ".j2k");
                    /* BUILD 9.99: write to a unique tmp and
                     * rename, so a partial/interleaved bake
                     * file is never the one uploaded. */
                    File tmpFile = new File(cacheDir,
                            bakedTextureIndex + ".j2k.tmp-"
                                    + System.nanoTime());
                    bakedImage.SaveToJPEG2K(tmpFile);
                    if (!tmpFile.renameTo(file)) {
                        tmpFile.delete();
                        throw new IOException(
                                "Cannot commit baked texture " + file);
                    }
                    BakedImageUploadRequest bakedImageUploadRequest = new BakedImageUploadRequest(bakedImage, bakedTextureIndex, file);
                    bakedImageUploadRequest.setOnUploadComplete(this);
                    this.uploader.BeginUpload(bakedImageUploadRequest);
                } catch (IOException e2) {
                    e2.printStackTrace();
                }
                Debug.Log("Baking: Done layer " + bakedTextureIndex);
            }
        }
        Debug.Log("Baking: Baked all layers.");
    }

    private final Map<Integer, Float> calcAllParamValues(Table<SLWearableType, UUID, SLWearable> table) {
        int i;
        HashMap hashMap = new HashMap();
        UnmodifiableIterator it = ((ImmutableSet) SLAvatarParams.paramByIDs.entrySet()).iterator();
        while (true) {
            i = 0;
            if (!it.hasNext()) {
                break;
            }
            Map.Entry entry = (Map.Entry) it.next();
            Object key = entry.getKey();
            Intrinsics.checkNotNullExpressionValue(key, "<get-key>(...)");
            hashMap.put(key, Float.valueOf(((SLAvatarParams.ParamSet) entry.getValue()).params.get(0).defValue));
        }
        Iterator<SLWearable> it2 = table.values().iterator();
        while (it2.hasNext()) {
            SLWearable sLWearable = it2.next();
            SLWearableData wearableData = sLWearable.getWearableData();
            UnmodifiableIterator<SLWearableData.WearableParam> it3 = wearableData.params.iterator();
            while (it3.hasNext()) {
                SLWearableData.WearableParam wearableParam = it3.next();
                hashMap.put(Integer.valueOf(wearableParam.paramIndex), Float.valueOf(wearableParam.paramValue));
                SLAvatarParams.ParamSet paramSet = SLAvatarParams.paramByIDs.get(Integer.valueOf(wearableParam.paramIndex));
                if (paramSet != null) {
                    SLAvatarParams.AvatarParam avatarParam = paramSet.params.get(i);
                    if (avatarParam.drivenParams != null) {
                        UnmodifiableIterator<SLAvatarParams.DrivenParam> it4 = avatarParam.drivenParams.iterator();
                        while (it4.hasNext()) {
                            SLAvatarParams.DrivenParam drivenParam = it4.next();
                            SLAvatarParams.ParamSet paramSet2 = SLAvatarParams.paramByIDs.get(Integer.valueOf(drivenParam.drivenID));
                            if (paramSet2 != null) {
                                UnmodifiableIterator<SLAvatarParams.AvatarParam> it5 = paramSet2.params.iterator();
                                while (it5.hasNext()) {
                                    SLAvatarParams.AvatarParam avatarParam2 = it5.next();
                                    Integer numValueOf = Integer.valueOf(drivenParam.drivenID);
                                    AvatarSkeleton.Companion companion = AvatarSkeleton.INSTANCE;
                                    Iterator<SLWearable> it6 = it2;
                                    float f = wearableParam.paramValue;
                                    Intrinsics.checkNotNull(avatarParam);
                                    Intrinsics.checkNotNull(drivenParam);
                                    Intrinsics.checkNotNull(avatarParam2);
                                    hashMap.put(numValueOf, Float.valueOf(companion.getDrivenWeight(f, avatarParam, drivenParam, avatarParam2)));
                                    it2 = it6;
                                }
                            }
                        }
                        i = 0;
                    } else {
                        i = 0;
                    }
                } else {
                    i = 0;
                }
            }
            i = 0;
        }
        return hashMap;
    }

    private final void finishBaking(SLTextureEntry sLTextureEntry) {
        this.avatarAppearance.finishBaking(this, sLTextureEntry);
    }

    private final boolean isTexturesReady() {
        boolean z = true;
        Iterator<List<WearableTextureData>> it = this.wearables.values().iterator();
        while (it.hasNext()) {
            for (WearableTextureData wearableTextureData : it.next()) {
                if (!wearableTextureData.getTextureReady()) {
                    z = false;
                }
            }
        }
        return z;
    }

    private final boolean isWearingSkirt() {
        return !this.wornWearables.row(SLWearableType.WT_SKIRT).isEmpty();
    }

    public final void notifyTextureReady() {
        synchronized (this.textureReadyLock) {
            Object obj = this.textureReadyLock;
            Intrinsics.checkNotNull(obj, "null cannot be cast to non-null type java.lang.Object");
            obj.notifyAll();
            Unit unit = Unit.INSTANCE;
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.texuploader.SLTextureUploadRequest.TextureUploadCompleteListener
    public void OnTextureUploadComplete(SLTextureUploadRequest sLTextureUploadRequest) {
        Intrinsics.checkNotNullParameter(sLTextureUploadRequest, "sLTextureUploadRequest");
        if (sLTextureUploadRequest instanceof BakedImageUploadRequest) {
            Debug.Log("Baking: texture " + ((BakedImageUploadRequest) sLTextureUploadRequest).bakedIndex + " uploaded, UUID = " + sLTextureUploadRequest.getTextureID());
            ((BakedImageUploadRequest) sLTextureUploadRequest).bakedImage.setUploadedID(sLTextureUploadRequest.getTextureID());
            this.bakedImages.put(((BakedImageUploadRequest) sLTextureUploadRequest).bakedIndex, ((BakedImageUploadRequest) sLTextureUploadRequest).bakedImage);
            boolean isWearingSkirt = isWearingSkirt();
            BakedTextureIndex[] valuesCustom = BakedTextureIndex.INSTANCE.valuesCustom();
            boolean allUploaded = true;
            int pending = 0;
            int total = 0;
            for (BakedTextureIndex bakedTextureIndex : valuesCustom) {
                if (shouldBake(bakedTextureIndex, isWearingSkirt)) {
                    total++;
                    if (!this.bakedImages.containsKey(bakedTextureIndex)) {
                        pending++;
                        allUploaded = false;
                    } else {
                        BakedImage bakedImage = this.bakedImages.get(bakedTextureIndex);
                        Intrinsics.checkNotNull(bakedImage);
                        if (bakedImage.getUploadedID() == null) {
                            pending++;
                            allUploaded = false;
                        }
                    }
                }
            }
            if (allUploaded) {
                this.eventBus.publish(new SLBakingProgressEvent(false, true, 100));
                Debug.Log("Baking: all textures uploaded.");
                finishBaking(PrepareAvatarTextureEntry());
                return;
            }
            this.eventBus.publish(new SLBakingProgressEvent(false, false, ((total - pending) * 100) / total));
        }
    }

    public final void cancel() {
        this.bakingThread.interrupt();
    }

    public final List<OpenJPEG> getLocalTexture$app_debug(AvatarTextureFaceIndex avatarTextureFaceIndex) throws DefaultTextureException {
        OpenJPEG textureData;
        Intrinsics.checkNotNullParameter(avatarTextureFaceIndex, "avatarTextureFaceIndex");
        boolean z = false;
        LinkedList linkedList = null;
        Iterator<List<WearableTextureData>> it = this.wearables.values().iterator();
        while (it.hasNext()) {
            for (WearableTextureData wearableTextureData : it.next()) {
                if (wearableTextureData.getTexture().layer == avatarTextureFaceIndex.ordinal()) {
                    SLWearableData.WearableTexture texture = wearableTextureData.getTexture();
                    if (texture.textureID != null && Intrinsics.areEqual(texture.textureID, DrawableAvatarPart.DEFAULT_AVATAR_TEXTURE)) {
                        z = true;
                    } else if (wearableTextureData.textureData != null && (textureData = wearableTextureData.getTextureData()) != null) {
                        if (linkedList == null) {
                            linkedList = new LinkedList();
                        }
                        linkedList.add(textureData);
                    }
                }
            }
        }
        if (linkedList == null && z) {
            throw new DefaultTextureException();
        }
        return linkedList;
    }

    public final float getParamWeight$app_debug(int i, SLAvatarParams.AvatarParam avatarParam) {
        Intrinsics.checkNotNullParameter(avatarParam, "avatarParam");
        Map<Integer, Float> map = this.paramValues;
        Float f = map != null ? map.get(Integer.valueOf(i)) : null;
        return f != null ? f.floatValue() : avatarParam.defValue;
    }
}
