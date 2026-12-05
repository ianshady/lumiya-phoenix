package com.lumiyaviewer.lumiya.render.avatar;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import com.lumiyaviewer.lumiya.render.shaders.RiggedMeshProgram30;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawableAttachments.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u001f\b\u0016\u0012\u0016\b\u0001\u0010\u0003\u001a\u0010\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u0006\u0018\u00010\u0004¢\u0006\u0002\u0010\u0007B\u0011\b\u0016\u0012\b\b\u0001\u0010\b\u001a\u00020\u0000¢\u0006\u0002\u0010\tJ \u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0013H\u0007J\u0014\u0010\u0019\u001a\u00020\u001a2\f\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u00060\u001cR\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\"\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\r8\u0002X\u0083\u0004¢\u0006\b\n\u0000\u0012\u0004\b\u000e\u0010\u0002R\u001c\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00060\u00108\u0002X\u0083\u0004¢\u0006\b\n\u0000\u0012\u0004\b\u0011\u0010\u0002¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAttachments;", "", "()V", "multimap", "Lcom/google/common/collect/Multimap;", "", "Lcom/lumiyaviewer/lumiya/render/DrawableObject;", "(Lcom/google/common/collect/Multimap;)V", "drawableAttachments", "(Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAttachments;)V", "glAnimationDataBuffer", "Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLLoadableBuffer;", "nonRigged", "Lcom/google/common/collect/ImmutableMultimap;", "getNonRigged$annotations", "rigged", "Lcom/google/common/collect/ImmutableList;", "getRigged$annotations", "Draw", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "avatarSkeleton", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton;", "skeletonChanged", "forEachObject", "", "action", "Ljava/util/function/Consumer;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawableAttachments {
    private GLLoadableBuffer glAnimationDataBuffer;
    private final ImmutableMultimap<Integer, DrawableObject> nonRigged;
    private final ImmutableList<DrawableObject> rigged;

    @Nonnull
    private static /* synthetic */ void getNonRigged$annotations() {
    }

    @Nonnull
    private static /* synthetic */ void getRigged$annotations() {
    }

    public DrawableAttachments() {
        this.glAnimationDataBuffer = null;
        ImmutableMultimap<Integer, DrawableObject> immutableMultimapOf = ImmutableMultimap.of();
        Intrinsics.checkNotNullExpressionValue(immutableMultimapOf, "of(...)");
        this.nonRigged = immutableMultimapOf;
        ImmutableList<DrawableObject> immutableListOf = ImmutableList.of();
        Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
        this.rigged = immutableListOf;
    }

    public DrawableAttachments(@Nullable Multimap<Integer, DrawableObject> multimap) {
        this.glAnimationDataBuffer = null;
        ImmutableMultimap.Builder builder = ImmutableMultimap.builder();
        ImmutableList.Builder builder2 = ImmutableList.builder();
        if (multimap != null) {
            for (Integer num : multimap.keySet()) {
                for (DrawableObject drawableObject : multimap.get(num)) {
                    if (drawableObject.isRiggedMesh()) {
                        builder2.add(drawableObject);
                    } else {
                        builder.put(num, drawableObject);
                    }
                }
            }
        }
        ImmutableMultimap<Integer, DrawableObject> immutableMultimapBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableMultimapBuild, "build(...)");
        this.nonRigged = immutableMultimapBuild;
        ImmutableList<DrawableObject> immutableListBuild = builder2.build();
        Intrinsics.checkNotNullExpressionValue(immutableListBuild, "build(...)");
        this.rigged = immutableListBuild;
        Debug.Printf("Created drawableAttachments: %d rigged, %d non-rigged", Integer.valueOf(this.rigged.size()), Integer.valueOf(this.nonRigged.size()));
    }

    public DrawableAttachments(@Nonnull DrawableAttachments drawableAttachments) {
        Intrinsics.checkNotNullParameter(drawableAttachments, "drawableAttachments");
        this.glAnimationDataBuffer = null;
        ImmutableMultimap.Builder builder = ImmutableMultimap.builder();
        ImmutableList.Builder builder2 = ImmutableList.builder();
        builder2.addAll((Iterable) drawableAttachments.rigged);
        UnmodifiableIterator<Integer> it = drawableAttachments.nonRigged.keySet().iterator();
        while (it.hasNext()) {
            Integer num = it.next();
            UnmodifiableIterator<DrawableObject> it2 = drawableAttachments.nonRigged.get(num).iterator();
            while (it2.hasNext()) {
                DrawableObject drawableObject = it2.next();
                if (drawableObject.isRiggedMesh()) {
                    builder2.add(drawableObject);
                } else {
                    builder.put(num, drawableObject);
                }
            }
        }
        ImmutableMultimap<Integer, DrawableObject> immutableMultimapBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableMultimapBuild, "build(...)");
        this.nonRigged = immutableMultimapBuild;
        ImmutableList<DrawableObject> immutableListBuild = builder2.build();
        Intrinsics.checkNotNullExpressionValue(immutableListBuild, "build(...)");
        this.rigged = immutableListBuild;
        this.glAnimationDataBuffer = drawableAttachments.glAnimationDataBuffer;
        Debug.Printf("Updated drawableAttachments: %d rigged, %d non-rigged", Integer.valueOf(this.rigged.size()), Integer.valueOf(this.nonRigged.size()));
    }

    // BUILD 37 (worn animesh, reference-faithful; supersedes build
    // 36's wearer-skeleton routing and the UNIFIED6 skip before it):
    // a worn animesh is SELF-CONTAINED. Its rigged prims are
    // collected into this class's rigged list like any other rigged
    // attachment, but they must NOT draw against the wearer's
    // skeleton: an animesh's skin weights belong to its own
    // character, and resolving them against the wearer's joint
    // palette drags the mesh onto the wearer's pelvis/head/limbs --
    // the merge Nessa reported on build 36, whose routing did
    // exactly that. Firestorm/Linden skin every rigged volume of an
    // animated linkset to the linkset's control avatar
    // (LLVOVolume::rebuildGeom: avatar = isAnimatedObject() ?
    // getControlAvatar() : getAvatar()), worn or not; the wearer
    // contributes only the attachment point's world transform that
    // anchors the control avatar's root (inside
    // ControlAvatar.composeModelMatrix). So the passes below
    // partition the rigged list: ordinary rigged attachments draw
    // against the wearer skeleton exactly as before, and each
    // worn-animesh prim draws through its linkset's control avatar
    // (ControlAvatar.drawPrim, with its own joint buffer, skeleton
    // and model matrix). When the control skeleton is not built yet
    // drawPrim returns -1 and the prim falls back to the normal
    // rigid draw for this frame -- the same documented fallback the
    // standalone path uses. Non-rigged prims of the linkset are
    // unaffected (they draw rigid at the attachment point, as on
    // every build). The animesh's joint translations never enter
    // the wearer's skeleton build either: the doShapeParamsUpdate
    // exclusion in DrawableAvatar stays, and the translations fold
    // into the CONTROL skeleton (ControlAvatar.buildSkeleton).
    static boolean isWornAnimesh(DrawableObject drawableObject) {
        SLObjectInfo objInfo = drawableObject.getObjInfo();
        return objInfo != null
                && (objInfo.isAnimatedObject()
                    || objInfo.getRootPrim().isAnimatedObject());
    }

    /**
     * BUILD 37: the control avatar a rigged prim must draw with, or
     * null when the prim takes the wearer-skeleton path. Resolution
     * is linkset-wide, as in Firestorm's rebuildGeom: the prim
     * belongs to an animesh linkset when its ROOT carries the
     * animated flag (the flag is a linkset property), and the
     * control avatar is resolved from the root — the root always
     * belongs to its control avatar, so a rigged child draws with
     * it whether or not the child carries the flag itself.
     * Package-private as the harness seam for the routing decision.
     */
    static ControlAvatar controlAvatarFor(DrawableObject drawableObject) {
        if (!isWornAnimesh(drawableObject)) {
            return null;
        }
        SLObjectInfo objInfo = drawableObject.getObjInfo();
        SLObjectInfo root = objInfo != null ? objInfo.getRootPrim() : null;
        return root != null ? ControlAvatars.forObject(root) : null;
    }

    public final void forEachObject(Consumer<DrawableObject> action) {
        Intrinsics.checkNotNullParameter(action, "action");
        UnmodifiableIterator<DrawableObject> it = this.rigged.iterator();
        while (it.hasNext()) {
            DrawableObject drawableObject = it.next();
            action.accept(drawableObject);
        }
        UnmodifiableIterator<DrawableObject> it2 = this.nonRigged.values().iterator();
        while (it2.hasNext()) {
            DrawableObject drawableObject2 = it2.next();
            action.accept(drawableObject2);
        }
    }

    public final boolean Draw(RenderContext renderContext, AvatarSkeleton avatarSkeleton, boolean skeletonChanged) {
        boolean z;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(avatarSkeleton, "avatarSkeleton");
        if (!this.rigged.isEmpty()) {
            // BUILD 37: partition the rigged list once per draw.
            // Ordinary rigged attachments take the wearer-skeleton
            // passes below; worn-animesh prims (controlAvatarFor
            // non-null) are held out and drawn through their control
            // avatar afterwards, so the two skeletons' programs and
            // joint buffers never interleave.
            List<DrawableObject> wornAnimesh = new ArrayList<>();
            boolean hasOrdinary = false;
            UnmodifiableIterator<DrawableObject> partition = this.rigged.iterator();
            while (partition.hasNext()) {
                DrawableObject obj = partition.next();
                if (controlAvatarFor(obj) != null) {
                    wornAnimesh.add(obj);
                } else {
                    hasOrdinary = true;
                }
            }
            if (renderContext.getHasGL30()) {
                if (hasOrdinary) {
                    renderContext.setupRiggedMeshProgram(true);
                    if (this.glAnimationDataBuffer == null) {
                        RiggedMeshProgram30 riggedMeshProgram30 = renderContext.currentRiggedMeshProgram;
                        Intrinsics.checkNotNull(riggedMeshProgram30);
                        this.glAnimationDataBuffer = new GLLoadableBuffer(new DirectByteBuffer(riggedMeshProgram30.uAnimationDataBlockSize));
                        z = true;
                    } else {
                        z = false;
                    }
                    boolean needsRecheck = z;
                    if (skeletonChanged || needsRecheck) {
                        GLLoadableBuffer gLLoadableBuffer = this.glAnimationDataBuffer;
                        Intrinsics.checkNotNull(gLLoadableBuffer);
                        gLLoadableBuffer.getRawBuffer().loadFromFloatArray(0, avatarSkeleton.getJointWorldMatrix(), 0, (SLSkeletonBoneID.VALUES.length + 47) * 16);
                    }
                    GLLoadableBuffer buffer = this.glAnimationDataBuffer;
                    Intrinsics.checkNotNull(buffer);
                    if (skeletonChanged) {
                        needsRecheck = true;
                    }
                    buffer.BindUniformDynamic(renderContext, 1, needsRecheck);
                    int drawFlags = 0;
                    UnmodifiableIterator<DrawableObject> it = this.rigged.iterator();
                    while (it.hasNext()) {
                        DrawableObject obj = it.next();
                        // BUILD 37: worn-animesh prims are NOT drawn
                        // here -- they skin to their own control
                        // skeleton, never the wearer's (see the
                        // controlAvatarFor doc).
                        if (controlAvatarFor(obj) == null) {
                            drawFlags |= obj.DrawRigged30(renderContext, 1);
                        }
                    }
                    if ((drawFlags & 2) != 0) {
                        renderContext.setupRiggedMeshProgram(false);
                        UnmodifiableIterator<DrawableObject> it2 = this.rigged.iterator();
                        while (it2.hasNext()) {
                            DrawableObject obj2 = it2.next();
                            if (controlAvatarFor(obj2) == null) {
                                obj2.DrawRigged30(renderContext, 2);
                            }
                        }
                    }
                    renderContext.clearRiggedMeshProgram();
                }
                // BUILD 37: worn-animesh passes, through each prim's
                // control avatar (its own program setup, joint buffer
                // and model matrix; the wearer passes above have fully
                // completed and cleared, so nothing interleaves).
                if (!wornAnimesh.isEmpty()) {
                    int cavFlags = 0;
                    List<DrawableObject> cavDrawn = new ArrayList<>();
                    for (DrawableObject obj : wornAnimesh) {
                        ControlAvatar cav = controlAvatarFor(obj);
                        int flags = cav != null ? cav.drawPrim(renderContext, obj, 1) : -1;
                        if (flags < 0) {
                            // Control skeleton not built yet: rigid
                            // bind-pose fallback for this frame, as
                            // on the standalone path. The prim is NOT
                            // added to cavDrawn, so pass 2 cannot draw
                            // it a second time.
                            obj.Draw(renderContext, 3);
                        } else {
                            cavFlags |= flags;
                            cavDrawn.add(obj);
                        }
                    }
                    if ((cavFlags & 2) != 0) {
                        for (DrawableObject obj : cavDrawn) {
                            ControlAvatar cav = controlAvatarFor(obj);
                            if (cav != null) {
                                cav.drawPrim(renderContext, obj, 2);
                            }
                        }
                    }
                }
            } else {
                UnmodifiableIterator<DrawableObject> it3 = this.rigged.iterator();
                while (it3.hasNext()) {
                    DrawableObject obj3 = it3.next();
                    // BUILD 37: ordinary attachments skin to the
                    // wearer; worn-animesh prims go through their
                    // control avatar (drawPrim handles GL20 itself),
                    // with the rigid fallback while its skeleton is
                    // not built yet.
                    ControlAvatar cav = controlAvatarFor(obj3);
                    if (cav == null) {
                        obj3.DrawRigged(renderContext, avatarSkeleton, 3);
                    } else if (cav.drawPrim(renderContext, obj3, 1) < 0) {
                        obj3.Draw(renderContext, 3);
                    }
                }
            }
        }
        boolean hasNewRigged = false;
        UnmodifiableIterator<Integer> it4 = this.nonRigged.keySet().iterator();
        while (it4.hasNext()) {
            Integer num = it4.next();
            Intrinsics.checkNotNull(num);
            float[] attachmentMatrix = avatarSkeleton.getAttachmentMatrix$app_debug(num.intValue());
            if (attachmentMatrix != null) {
                renderContext.glObjWorldPushAndMultMatrixf(attachmentMatrix, 0);
                UnmodifiableIterator<DrawableObject> it5 = this.nonRigged.get(num).iterator();
                while (it5.hasNext()) {
                    DrawableObject drawableObject = it5.next();
                    if (drawableObject.isRiggedMesh()) {
                        hasNewRigged = true;
                    } else {
                        drawableObject.Draw(renderContext, 3);
                    }
                }
                renderContext.glObjWorldPopMatrix();
            }
        }
        return hasNewRigged;
    }
}
