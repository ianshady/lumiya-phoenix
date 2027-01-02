package com.lumiyaviewer.lumiya.render.avatar;

import android.opengl.Matrix;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.DrawableStore;
import com.lumiyaviewer.lumiya.render.MatrixStack;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.TouchHUDEvent;
import com.lumiyaviewer.lumiya.render.picking.ObjectIntersectInfo;
import com.lumiyaviewer.lumiya.render.spatial.DrawEntryList;
import com.lumiyaviewer.lumiya.render.spatial.DrawListObjectEntry;
import com.lumiyaviewer.lumiya.render.spatial.DrawListPrimEntry;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.types.Vector3Array;
import com.lumiyaviewer.lumiya.utils.LinkedTreeNode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.IdentityHashMap;
import java.util.Set;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawableHUD.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000j\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B-\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\u000b¢\u0006\u0002\u0010\fJ:\u0010\u0015\u001a\u0004\u0018\u00010\u00162\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u001a2\u0006\u0010\u001c\u001a\u00020\u001a2\b\u0010\u001d\u001a\u0004\u0018\u00010\u001e2\u0006\u0010\u001f\u001a\u00020 J(\u0010!\u001a\u00020\"2\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020 H\u0002J \u0010&\u001a\u00020\"2\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020 H\u0002R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00110\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006'"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/DrawableHUD;", "", "attachmentPoint", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAttachmentPoint;", "drawEntryList", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawEntryList;", "objectInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "drawableStore", "Lcom/lumiyaviewer/lumiya/render/DrawableStore;", "attachedTo", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatar;", "(Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAttachmentPoint;Lcom/lumiyaviewer/lumiya/render/spatial/DrawEntryList;Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;Lcom/lumiyaviewer/lumiya/render/DrawableStore;Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatar;)V", "getAttachmentPoint", "()Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAttachmentPoint;", "hudObjects", "", "Lcom/lumiyaviewer/lumiya/render/DrawableObject;", "maxPos", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "minPos", "Draw", "Lcom/lumiyaviewer/lumiya/render/picking/ObjectIntersectInfo;", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "scale", "", "offsetY", "offsetZ", "touchHUDEvent", "Lcom/lumiyaviewer/lumiya/render/TouchHUDEvent;", "drawHoverText", "", "addObject", "", "matrixStack", "Lcom/lumiyaviewer/lumiya/render/MatrixStack;", "isFirst", "processObjectExtents", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawableHUD {
    private final DrawableAvatar attachedTo;
    private final SLAttachmentPoint attachmentPoint;
    private final DrawableStore drawableStore;
    private final Set<DrawableObject> hudObjects;
    /* BUILD 9.176: aligned root-first prim list for
     * live visible-cluster extents (see Perf9176). */
    private final List<SLObjectInfo> hudInfos9176 =
            new ArrayList<>();
    private final List<DrawableObject> hudDrawables9176 =
            new ArrayList<>();
    private long lastDumpMs9176;
    private long lastDumpMs9177;
    private final LLVector3 maxPos;
    private final LLVector3 minPos;

    public DrawableHUD(SLAttachmentPoint attachmentPoint, DrawEntryList drawEntryList, SLObjectInfo objectInfo, DrawableStore drawableStore, DrawableAvatar attachedTo) {
        Intrinsics.checkNotNullParameter(attachmentPoint, "attachmentPoint");
        Intrinsics.checkNotNullParameter(drawEntryList, "drawEntryList");
        Intrinsics.checkNotNullParameter(objectInfo, "objectInfo");
        Intrinsics.checkNotNullParameter(drawableStore, "drawableStore");
        Intrinsics.checkNotNullParameter(attachedTo, "attachedTo");
        this.attachmentPoint = attachmentPoint;
        this.drawableStore = drawableStore;
        this.attachedTo = attachedTo;
        this.minPos = new LLVector3();
        this.maxPos = new LLVector3();
        Set<DrawableObject> setNewSetFromMap = Collections.newSetFromMap(new IdentityHashMap());
        Intrinsics.checkNotNullExpressionValue(setNewSetFromMap, "newSetFromMap(...)");
        this.hudObjects = setNewSetFromMap;
        addObject(drawEntryList, objectInfo, new MatrixStack(0, 1, null), true);
    }

    public final SLAttachmentPoint getAttachmentPoint() {
        return this.attachmentPoint;
    }

    private final void addObject(DrawEntryList drawEntryList, SLObjectInfo objectInfo, MatrixStack matrixStack, boolean isFirst) {
        matrixStack.glPushMatrix();
        processObjectExtents(objectInfo, matrixStack, isFirst);
        DrawListObjectEntry drawListEntry = objectInfo.getDrawListEntry();
        Intrinsics.checkNotNull(drawListEntry);
        drawEntryList.addEntry(drawListEntry);
        DrawableObject drawable9176 = null;
        if (drawListEntry instanceof DrawListPrimEntry) {
            drawable9176 = ((DrawListPrimEntry) drawListEntry).getDrawableAttachment(this.drawableStore, this.attachedTo);
            this.hudObjects.add(drawable9176);
        }
        this.hudInfos9176.add(objectInfo);
        this.hudDrawables9176.add(drawable9176);
        for (LinkedTreeNode<SLObjectInfo> firstChild = objectInfo.getTreeNode().getFirstChild(); firstChild != null; firstChild = firstChild.getNextChild()) {
            SLObjectInfo dataObject = firstChild.getDataObject();
            if (dataObject != null) {
                addObject(drawEntryList, dataObject, matrixStack, false);
            }
        }
        matrixStack.glPopMatrix();
    }

    private final void processObjectExtents(SLObjectInfo objectInfo, MatrixStack matrixStack, boolean isFirst) {
        Vector3Array objectCoords = objectInfo.getObjectCoords();
        int elementOffset = objectCoords.getElementOffset(0);
        int elementOffset2 = objectCoords.getElementOffset(1);
        float[] data = objectCoords.getData();
        matrixStack.glTranslatef(data[elementOffset], data[elementOffset + 1], data[elementOffset + 2]);
        LLQuaternion rotation = objectInfo.getRotation();
        Intrinsics.checkNotNull(rotation);
        matrixStack.glMultMatrixf(rotation.getInverseMatrix(), 0);
        float[] floats = {(-data[elementOffset2]) / 2.0f, (-data[elementOffset2 + 1]) / 2.0f, (-data[elementOffset2 + 2]) / 2.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f};
        Matrix.multiplyMV(floats, 4, matrixStack.getMMatrix(), matrixStack.getMTop(), floats, 0);
        if (isFirst) {
            this.minPos.setX(floats[4]);
            this.minPos.setY(floats[5]);
            this.minPos.setZ(floats[6]);
            this.maxPos.setX(floats[4]);
            this.maxPos.setY(floats[5]);
            this.maxPos.setZ(floats[6]);
        } else {
            this.minPos.setX(Math.min(this.minPos.getX(), floats[4]));
            this.minPos.setY(Math.min(this.minPos.getY(), floats[5]));
            this.minPos.setZ(Math.min(this.minPos.getZ(), floats[6]));
            this.maxPos.setX(Math.max(this.maxPos.getX(), floats[4]));
            this.maxPos.setY(Math.max(this.maxPos.getY(), floats[5]));
            this.maxPos.setZ(Math.max(this.maxPos.getZ(), floats[6]));
        }
        floats[0] = data[elementOffset2] / 2.0f;
        floats[1] = data[elementOffset2 + 1] / 2.0f;
        floats[2] = data[elementOffset2 + 2] / 2.0f;
        floats[3] = 1.0f;
        Matrix.multiplyMV(floats, 4, matrixStack.getMMatrix(), matrixStack.getMTop(), floats, 0);
        this.minPos.setX(Math.min(this.minPos.getX(), floats[4]));
        this.minPos.setY(Math.min(this.minPos.getY(), floats[5]));
        this.minPos.setZ(Math.min(this.minPos.getZ(), floats[6]));
        this.maxPos.setX(Math.max(this.maxPos.getX(), floats[4]));
        this.maxPos.setY(Math.max(this.maxPos.getY(), floats[5]));
        this.maxPos.setZ(Math.max(this.maxPos.getZ(), floats[6]));
    }

    public final ObjectIntersectInfo Draw(RenderContext renderContext, float scale, float offsetY, float offsetZ, TouchHUDEvent touchHUDEvent, boolean drawHoverText) {
        ObjectIntersectInfo intersect;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        long t9166 = com.lumiyaviewer.lumiya.render
                .Perf9166.now9166();
        ObjectIntersectInfo result = null;
        /* BUILD 9.176: live visible-cluster extents.
         * Pre-9.176 extents were the whole linkset
         * (hidden sections included), frozen at
         * construction, normalised to fit: sections
         * hidden by position were shrunk back
         * on-screen stacked. Now: per-prim AABB from
         * the live world matrix + scale, alpha-visible
         * test from live TE, root-cluster selection
         * (Perf9176), extents from cluster prims
         * only, non-cluster prims neither drawn nor
         * picked. Fail-open to the old extents on any
         * degenerate data. */
        int n9176 = this.hudInfos9176.size();
        float[] minY9176 = new float[n9176];
        float[] maxY9176 = new float[n9176];
        float[] minZ9176 = new float[n9176];
        float[] maxZ9176 = new float[n9176];
        float[] minX9176 = new float[n9176];
        boolean[] visible9176 = new boolean[n9176];
        int[] alphaByte9176 = new int[n9176];
        boolean ok9176 = n9176 > 0;
        for (int i = 0; i < n9176 && ok9176; i++) {
            SLObjectInfo info = this.hudInfos9176.get(i);
            float[] wm = info.getWorldMatrix();
            Vector3Array coords = info.getObjectCoords();
            if (wm == null || wm.length < 16
                    || coords == null) {
                ok9176 = false;
                break;
            }
            int so = coords.getElementOffset(1);
            float[] data = coords.getData();
            float hx = Math.abs(data[so]) / 2.0f;
            float hy = Math.abs(data[so + 1]) / 2.0f;
            float hz = Math.abs(data[so + 2]) / 2.0f;
            float loX = Float.MAX_VALUE, loY = Float.MAX_VALUE;
            float loZ = Float.MAX_VALUE;
            float hiY = -Float.MAX_VALUE;
            float hiZ = -Float.MAX_VALUE;
            float[] corner = new float[8];
            for (int c = 0; c < 8; c++) {
                corner[0] = (c & 1) == 0 ? -hx : hx;
                corner[1] = (c & 2) == 0 ? -hy : hy;
                corner[2] = (c & 4) == 0 ? -hz : hz;
                corner[3] = 1.0f;
                Matrix.multiplyMV(corner, 4, wm, 0,
                        corner, 0);
                loX = Math.min(loX, corner[4]);
                loY = Math.min(loY, corner[5]);
                hiY = Math.max(hiY, corner[5]);
                loZ = Math.min(loZ, corner[6]);
                hiZ = Math.max(hiZ, corner[6]);
            }
            minX9176[i] = loX;
            minY9176[i] = loY;
            maxY9176[i] = hiY;
            minZ9176[i] = loZ;
            maxZ9176[i] = hiZ;
            visible9176[i] = true;
            alphaByte9176[i] = -1;
            try {
                com.lumiyaviewer.lumiya.slproto.prims
                        .PrimDrawParams params =
                        info.getPrimDrawParams();
                com.lumiyaviewer.lumiya.slproto.textures
                        .SLTextureEntry te = params == null
                        ? null : params.getTextures();
                if (te != null
                        && te.getDefaultTexture() != null) {
                    com.lumiyaviewer.lumiya.slproto
                            .textures.SLTextureEntryFace def =
                            te.getDefaultTexture();
                    boolean anyVisible = false;
                    int minAlpha = 255;
                    for (int f = 0; f < 9; f++) {
                        com.lumiyaviewer.lumiya.slproto
                                .textures
                                .SLTextureEntryFace face =
                                f == 0 ? def : te.GetFace(f - 1);
                        if (face == null) {
                            continue;
                        }
                        int rgba = face.getRGBA(def);
                        int ab = (rgba >>> 24) & 255;
                        minAlpha = Math.min(minAlpha, ab);
                        if (ab != 255
                                || face.getGlow(def) > 0.0f) {
                            anyVisible = true;
                        }
                    }
                    visible9176[i] = anyVisible;
                    alphaByte9176[i] = minAlpha;
                }
            } catch (Throwable ignored9176) {
                visible9176[i] = true;
            }
        }
        /* BUILD 9.177: select the cluster the script
         * placed in the Firestorm HUD viewport
         * (attachment-point joint offset + local
         * position inside the ortho rect), not the
         * root prim's cluster. 9.176 root-cluster
         * re-centring undid every script move:
         * scan _32 linkset shifted -2 m in Z on a
         * tap while Skin/Base stayed on screen.
         * No viewport overlap: fall back to the
         * 9.176 root cluster unchanged. */
        boolean[] cluster9176 = null;
        boolean viewport9177 = false;
        if (ok9176) {
            com.lumiyaviewer.lumiya.slproto.types
                    .LLVector3 joint9177 =
                    this.attachmentPoint.getPosition();
            cluster9176 = com.lumiyaviewer.lumiya
                    .render.Perf9177
                    .selectViewportCluster9177(
                            minY9176, maxY9176,
                            minZ9176, maxZ9176,
                            visible9176,
                            joint9177 == null ? 0.0f
                                    : joint9177.getY(),
                            joint9177 == null ? 0.0f
                                    : joint9177.getZ(),
                            renderContext.aspectRatio);
            viewport9177 = cluster9176 != null;
            if (cluster9176 == null
                    && com.lumiyaviewer.lumiya.render
                            .Perf9177
                            .lowConfidence9177) {
                /* BUILD 9.180 fail-open: draw and
                 * pick every alpha-visible prim
                 * with whole-visible extents
                 * rather than a low-confidence
                 * cluster that left nothing on
                 * screen. */
                cluster9176 = visible9176.clone();
                if (!drawHoverText) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9180
                            .hudFailOpen9180++;
                }
            }
            if (cluster9176 == null) {
                cluster9176 = com.lumiyaviewer.lumiya
                        .render.Perf9176
                        .selectCluster9176(minY9176,
                                maxY9176, minZ9176,
                                maxZ9176, visible9176, 0);
            }
        }
        float useMinX = this.minPos.getX();
        float useMinY = this.minPos.getY();
        float useMaxY = this.maxPos.getY();
        float useMinZ = this.minPos.getZ();
        float useMaxZ = this.maxPos.getZ();
        if (cluster9176 != null) {
            boolean first = true;
            int clusterCount = 0;
            int excludedVisible = 0;
            int alphaHidden = 0;
            for (int i = 0; i < n9176; i++) {
                if (!visible9176[i]) {
                    alphaHidden++;
                }
                if (cluster9176[i]) {
                    clusterCount++;
                    if (first) {
                        useMinX = minX9176[i];
                        useMinY = minY9176[i];
                        useMaxY = maxY9176[i];
                        useMinZ = minZ9176[i];
                        useMaxZ = maxZ9176[i];
                        first = false;
                    } else {
                        useMinX = Math.min(useMinX,
                                minX9176[i]);
                        useMinY = Math.min(useMinY,
                                minY9176[i]);
                        useMaxY = Math.max(useMaxY,
                                maxY9176[i]);
                        useMinZ = Math.min(useMinZ,
                                minZ9176[i]);
                        useMaxZ = Math.max(useMaxZ,
                                maxZ9176[i]);
                    }
                } else if (visible9176[i]) {
                    excludedVisible++;
                }
            }
            if (first) {
                cluster9176 = null;
            } else if (!drawHoverText) {
                com.lumiyaviewer.lumiya.render.Perf9176
                        .hudDraws9176++;
                com.lumiyaviewer.lumiya.render.Perf9176
                        .hudClusterPrims9176 = clusterCount;
                com.lumiyaviewer.lumiya.render.Perf9176
                        .hudTotalPrims9176 = n9176;
                com.lumiyaviewer.lumiya.render.Perf9176
                        .hudExcludedVisible9176 +=
                        excludedVisible;
                com.lumiyaviewer.lumiya.render.Perf9176
                        .hudAlphaHidden9176 += alphaHidden;
                maybeDump9176(minY9176, maxY9176,
                        minZ9176, maxZ9176, visible9176,
                        cluster9176, alphaByte9176);
                com.lumiyaviewer.lumiya.render.Perf9177
                        .hudDraws9177++;
                if (viewport9177) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9177
                            .viewportChosen9177++;
                } else {
                    com.lumiyaviewer.lumiya.render
                            .Perf9177
                            .fallbackRoot9177++;
                }
                maybeDump9177(viewport9177,
                        clusterCount, n9176);
            }
        }
        renderContext.glModelPushMatrix();
        float centerY = (useMinY + useMaxY) / 2.0f;
        float centerZ = (useMinZ + useMaxZ) / 2.0f;
        float maxExtent = Math.max(useMaxY - useMinY, useMaxZ - useMinZ);
        if (maxExtent > 0.001f) {
            float scaleFactor = (1.0f / maxExtent) * scale;
            renderContext.glModelScalef(1.0f, scaleFactor, scaleFactor);
        }
        renderContext.glModelTranslatef(-useMinX, (-centerY) + offsetY, (-centerZ) + offsetZ);
        boolean prevHud9142 =
                renderContext.hudAttachmentPass9142;
        if (!drawHoverText) {
            renderContext.hudAttachmentPass9142 = true;
        }
        try {
            /* BUILD 9.206: count cluster prims carrying
             * hover text on the hover pass (presence
             * snapshot; drawn count lives in
             * DrawableObject.DrawHoverText). */
            int hoverPresent9206 = 0;
            for (int idx9176 = 0; idx9176 < n9176;
                    idx9176++) {
                if (cluster9176 != null
                        && !cluster9176[idx9176]) {
                    continue;
                }
                DrawableObject drawableObject =
                        this.hudDrawables9176.get(idx9176);
                if (drawableObject == null) {
                    continue;
                }
                if (drawHoverText) {
                    try {
                        com.lumiyaviewer.lumiya.slproto
                                .objects.HoverText ht9206 =
                                this.hudInfos9176
                                        .get(idx9176)
                                        .getHoverText();
                        if (ht9206 != null
                                && com.lumiyaviewer
                                        .lumiya.render
                                        .Perf9206
                                        .hoverPresent9206(
                                                ht9206
                                                .getTextValue())) {
                            hoverPresent9206++;
                        }
                    } catch (Throwable ignored9206) {
                    }
                    drawableObject.DrawHoverText(renderContext, true);
                } else {
                    drawableObject.Draw(renderContext, 3);
                }
            }
            if (drawHoverText) {
                com.lumiyaviewer.lumiya.render.Perf9206
                        .hudHoverPresent9206 =
                        hoverPresent9206;
                com.lumiyaviewer.lumiya.render.Perf9206
                        .hudHoverPasses9206++;
            }
            /* BUILD 9.178: pick candidates are the
             * drawn cluster plus any prim overlapping
             * the chosen section extents, alpha
             * regardless (invisible touch overlays;
             * see Perf9178). Drawing above is
             * unchanged. Frontmost wins. */
            if (!drawHoverText && touchHUDEvent != null) {
                boolean[] cand9178 = com.lumiyaviewer
                        .lumiya.render.Perf9178
                        .pickCandidates9178(cluster9176,
                                minY9176, maxY9176,
                                minZ9176, maxZ9176,
                                useMinY, useMaxY,
                                useMinZ, useMaxZ);
                com.lumiyaviewer.lumiya.render.Perf9178
                        .pickEvents9178++;
                boolean extraHit9178 = false;
                for (int i9178 = 0; i9178 < n9176;
                        i9178++) {
                    if (i9178 >= cand9178.length
                            || !cand9178[i9178]) {
                        continue;
                    }
                    boolean extra9178 = cluster9176 != null
                            && !cluster9176[i9178];
                    if (extra9178) {
                        com.lumiyaviewer.lumiya.render
                                .Perf9178
                                .pickExtraCandidates9178++;
                    }
                    DrawableObject d9178 =
                            this.hudDrawables9176
                                    .get(i9178);
                    if (d9178 == null) {
                        continue;
                    }
                    intersect = d9178.PickObject(
                            renderContext,
                            touchHUDEvent.x,
                            touchHUDEvent.y,
                            Float.NEGATIVE_INFINITY);
                    if (intersect != null
                            && (result == null
                            || intersect.pickDepth
                                    < result.pickDepth)) {
                        result = intersect;
                        extraHit9178 = extra9178;
                    }
                }
                if (result != null) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9178.pickHits9178++;
                    if (extraHit9178) {
                        com.lumiyaviewer.lumiya.render
                                .Perf9178
                                .pickExtraHits9178++;
                    }
                }
            }
        } finally {
            renderContext.hudAttachmentPass9142 =
                    prevHud9142;
        }
        renderContext.glModelPopMatrix();
        if (touchHUDEvent != null && result != null) {
            Debug.Printf("TouchHUD event: pickDepth %f objID %d", Float.valueOf(result.pickDepth), Integer.valueOf(result.objInfo.getLocalID()));
            if (result.intersectInfo != null) {
                Debug.Printf("TouchHUD event: intersect face %d uv (%f, %f) st (%f, %f)", Integer.valueOf(result.intersectInfo.faceID), Float.valueOf(result.intersectInfo.u), Float.valueOf(result.intersectInfo.v), Float.valueOf(result.intersectInfo.s), Float.valueOf(result.intersectInfo.t));
            }
        }
        com.lumiyaviewer.lumiya.render.Perf9166
                .notePass9166(com.lumiyaviewer.lumiya
                        .render.Perf9166.PASS_HUD9166,
                        t9166);
        return result;
    }


    /* BUILD 9.176 dev dump (dumpEnabled9176 set only
     * by the dev Dev-button setup; clean never
     * enables it): per-prim HUD local AABB, TE alpha
     * byte, visible/cluster verdict, throttled 1/s,
     * capped 40 prims. This is the evidence that
     * convicts position- vs alpha-hiding next scan. */
    private final void maybeDump9176(float[] minY,
            float[] maxY, float[] minZ, float[] maxZ,
            boolean[] visible, boolean[] cluster,
            int[] alphaByte) {
        if (!com.lumiyaviewer.lumiya.render.Perf9176
                .dumpEnabled9176) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - this.lastDumpMs9176 < 1000L) {
            return;
        }
        this.lastDumpMs9176 = now;
        StringBuilder sb = new StringBuilder();
        sb.append("prims=").append(minY.length);
        int cap = Math.min(minY.length, 40);
        for (int i = 0; i < cap; i++) {
            SLObjectInfo info = this.hudInfos9176.get(i);
            sb.append(" [").append(i)
                    .append(" id=").append(info.getLocalID())
                    .append(" y=").append(String.format(
                            java.util.Locale.US, "%.2f..%.2f",
                            minY[i], maxY[i]))
                    .append(" z=").append(String.format(
                            java.util.Locale.US, "%.2f..%.2f",
                            minZ[i], maxZ[i]))
                    .append(" a=").append(alphaByte[i])
                    .append(visible[i] ? " vis" : " hid")
                    .append(cluster[i] ? " in" : " OUT")
                    .append(']');
        }
        com.lumiyaviewer.lumiya.render.Perf9176
                .hudDump9176 = sb.toString();
    }

    /* BUILD 9.177 dev dump (dumpEnabled9177 set
     * only by the dev Dev-button setup): which
     * selection path ran, attachment point, and
     * the chosen cluster centre (Perf9177 seam
     * fields). Screenshot logo state + each tab,
     * rescan: chosenCentreZ must move with the
     * script section, viewportChosen must grow. */
    private final void maybeDump9177(
            boolean viewport, int clusterCount,
            int totalPrims) {
        if (!com.lumiyaviewer.lumiya.render.Perf9177
                .dumpEnabled9177) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - this.lastDumpMs9177 < 1000L) {
            return;
        }
        this.lastDumpMs9177 = now;
        com.lumiyaviewer.lumiya.slproto.types
                .LLVector3 joint =
                this.attachmentPoint.getPosition();
        com.lumiyaviewer.lumiya.render.Perf9177
                .hudDump9177 = String.format(
                java.util.Locale.US,
                "attach=%d %s jointY=%.2f jointZ=%.2f"
                + " viewport=%s clusterPrims=%d/%d"
                + " chosenCentreY=%.3f"
                + " chosenCentreZ=%.3f overlap=%.3f",
                this.attachmentPoint.getId(),
                this.attachmentPoint.getName(),
                joint == null ? 0.0f : joint.getY(),
                joint == null ? 0.0f : joint.getZ(),
                viewport, clusterCount, totalPrims,
                com.lumiyaviewer.lumiya.render.Perf9177
                        .chosenCentreYMilli9177
                        / 1000.0f,
                com.lumiyaviewer.lumiya.render.Perf9177
                        .chosenCentreZMilli9177
                        / 1000.0f,
                com.lumiyaviewer.lumiya.render.Perf9177
                        .chosenOverlapMilli9177
                        / 1000.0f);
    }
}
