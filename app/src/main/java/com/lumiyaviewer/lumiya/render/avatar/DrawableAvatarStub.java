package com.lumiyaviewer.lumiya.render.avatar;

import android.opengl.Matrix;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.DrawableStore;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.ui.render.ScreenshotHud;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawableAvatarStub.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0014\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0010\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0012H\u0016J\u0012\u0010\u0013\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u0011\u001a\u00020\u0012H\u0016J\u0010\u0010\u0015\u001a\u00020\u00102\u0006\u0010\t\u001a\u00020\nH\u0016J\u0012\u0010\u0016\u001a\u00020\u00102\b\u0010\r\u001a\u0004\u0018\u00010\u000eH\u0002R\u0010\u0010\u0006\u001a\u00020\u00078\u0000X\u0081\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\u0004\u0018\u00010\f8\u0004@\u0004X\u0085\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0004X\u0085\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatarStub;", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;", "drawableStore", "Lcom/lumiyaviewer/lumiya/render/DrawableStore;", "uuid", "Ljava/util/UUID;", "avatarObject", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectAvatarInfo;", "(Lcom/lumiyaviewer/lumiya/render/DrawableStore;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectAvatarInfo;)V", "chatterNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "drawableNameTag", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableHoverText;", "nameTag", "", "DrawNameTag", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "getWorldMatrix", "", "onChatterNameUpdated", "setNameTag", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class DrawableAvatarStub implements ChatterNameRetriever.OnChatterNameUpdated {
    public final SLObjectAvatarInfo avatarObject;
    private final ChatterNameRetriever chatterNameRetriever;
    protected volatile DrawableHoverText drawableNameTag;
    protected final DrawableStore drawableStore;
    protected final UUID agentUUID;
    protected VoiceIndicatorState voiceIndicatorState;
    /* BUILD 9.131 GC: voice-anchor scratch, reused
     * per avatar (render-thread only; the caller
     * reads xyz immediately and never retains). */
    protected final float[] voiceAnchorScratch9131 =
            new float[3];
    private volatile String nameTag;

    public DrawableAvatarStub(DrawableStore drawableStore, UUID uuid, SLObjectAvatarInfo avatarObject) {
        Intrinsics.checkNotNullParameter(drawableStore, "drawableStore");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(avatarObject, "avatarObject");
        this.drawableStore = drawableStore;
        this.agentUUID = uuid;
        this.avatarObject = avatarObject;
        this.chatterNameRetriever = new ChatterNameRetriever(ChatterID.INSTANCE.getUserChatterID(uuid, this.avatarObject.getId()), this, null, false, 8, null);
    }

    private final void setNameTag(String nameTag) {
        if (Objects.equal(this.nameTag, nameTag)) {
            return;
        }
        this.nameTag = nameTag;
        Debug.Printf("DrawableAvatar: setting: nameTag = %s", nameTag == null ? "null" : nameTag);
        if (nameTag != null) {
            this.drawableNameTag = new DrawableHoverText(this.drawableStore.textTextureCache, nameTag, Integer.MIN_VALUE);
        }
    }

    /* BUILD 9.108: nametag distance fade/cutoff
     * (AvatarDistancePolicy 48-80 m). Alpha is applied
     * as a cutoff here -- the quad path has no per-tag
     * alpha without a shader change -- so tags draw
     * full inside the fade band and stop past it.
     * Self exempt; voice indicator unaffected. */
    protected boolean nametagWithinRange(
            RenderContext renderContext, float x,
            float y, float z) {
        if (this.avatarObject.getIsMyAvatarField()) {
            return true;
        }
        float dx = x - renderContext.frameCamera.getX();
        float dy = y - renderContext.frameCamera.getY();
        float dz = z - renderContext.frameCamera.getZ();
        float dist = (float) Math.sqrt(dx * dx + dy * dy
                + dz * dz);
        /* BUILD 9.202 @shownametags:<dist>=n:
         * script-set name-tag range cap. */
        float cap9202 = com.lumiyaviewer.lumiya
                .slproto.modules.rlv.Perf9199
                .nameTagDist9202;
        if (cap9202 >= 0.0f && dist > cap9202) {
            return false;
        }
        return AvatarDistancePolicy.nametagAlpha(dist,
                false) > 0.0f;
    }

    public void DrawNameTag(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        // BUILD 9.124: photo-mode name-tag gate.
        if (ScreenshotHud.nameTagsHiddenForPhoto()) {
            return;
        }
        if (!com.lumiyaviewer.lumiya.slproto.modules
                .rlv.Perf9199.showNames9201) {
            return;
        }
        DrawableHoverText drawableHoverText = this.drawableNameTag;
        float[] worldMatrix = getWorldMatrix(renderContext);
        if (drawableHoverText == null || worldMatrix == null) {
            return;
        }
        if (!nametagWithinRange(renderContext,
                worldMatrix[12], worldMatrix[13],
                worldMatrix[14])) {
            return;
        }
        drawableHoverText.DrawAtWorld(renderContext, worldMatrix[12], worldMatrix[13], worldMatrix[14] + 0.75f, 0.5f, renderContext.projectionMatrix, false, 0);
    }

    protected float[] voiceIndicatorAnchor(RenderContext renderContext) {
        float[] worldMatrix = getWorldMatrix(renderContext);
        if (worldMatrix == null) {
            return null;
        }
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            com.lumiyaviewer.lumiya.render.Perf9131
                    .gcScratchReuse++;
            this.voiceAnchorScratch9131[0] =
                    worldMatrix[12];
            this.voiceAnchorScratch9131[1] =
                    worldMatrix[13];
            this.voiceAnchorScratch9131[2] =
                    worldMatrix[14] + 0.75f
                    + VoiceIndicatorState
                            .HEIGHT_ABOVE_HEAD;
            return this.voiceAnchorScratch9131;
        }
        return new float[]{worldMatrix[12], worldMatrix[13], worldMatrix[14] + 0.75f + VoiceIndicatorState.HEIGHT_ABOVE_HEAD};
    }

    public void DrawVoiceIndicator(RenderContext renderContext, SLVoice voice, float dtSeconds) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (!renderContext.getHasGL20() || voice == null || this.avatarObject.getIsMyAvatarField()) {
            return;
        }
        if (!voice.isVoiceParticipant(this.agentUUID)) {
            if (this.voiceIndicatorState != null) {
                this.voiceIndicatorState.reset();
            }
            return;
        }
        if (this.voiceIndicatorState == null) {
            this.voiceIndicatorState = new VoiceIndicatorState();
        }
        this.voiceIndicatorState.update(voice.isParticipantSpeaking(this.agentUUID), voice.participantEnergy(this.agentUUID), dtSeconds);
        float[] anchor = voiceIndicatorAnchor(renderContext);
        if (anchor != null) {
            VoiceIndicatorDraw.draw(renderContext, this.voiceIndicatorState, anchor[0], anchor[1], anchor[2], 0.5f);
        }
    }

    /* BUILD 9.140: own-avatar world-matrix scratch.
     * Every caller consumes the result immediately
     * (push-and-mult copies it, bounding box /
     * physics copy read it inline); a nested compose
     * for a worn linkset recomputes the identical
     * values. GC toggle gated; OFF allocates
     * exactly as 9.139. */
    private final float[] ownWorld9140 = new float[32];

    public float[] getWorldMatrix(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (!this.avatarObject.getIsMyAvatarField() || this.avatarObject.getParentID() != 0) {
            return this.avatarObject.getWorldMatrix();
        }
        float[] matrix;
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            matrix = this.ownWorld9140;
            java.util.Arrays.fill(matrix, 0.0f);
            com.lumiyaviewer.lumiya.render.Perf9140
                    .ownMatrixReuse9140++;
        } else {
            matrix = new float[32];
        }
        LLQuaternion rotation = this.avatarObject.getRotation();
        if (rotation != null) {
            Matrix.setIdentityM(matrix, 16);
            Matrix.translateM(matrix, 16, renderContext.myAviPosition.getX(), renderContext.myAviPosition.getY(), renderContext.myAviPosition.getZ());
            Matrix.multiplyMM(matrix, 0, matrix, 16, rotation.getInverseMatrix(), 0);
        }
        return matrix;
    }

    private final String composeNameTag(String name) {
        if (name == null) {
            return null;
        }
        String title = this.avatarObject.getGroupTitle();
        if (GlobalOptions.INSTANCE.getInstance().getShowGroupTitles() && title != null && !title.isEmpty()) {
            return title + "\n" + name;
        }
        return name;
    }

    public final void refreshNameTag() {
        setNameTag(composeNameTag(this.chatterNameRetriever.getResolvedNameDirect()));
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
    public void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
        Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
        setNameTag(composeNameTag(chatterNameRetriever.getResolvedNameDirect()));
    }
}
