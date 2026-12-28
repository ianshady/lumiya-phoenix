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
import java.util.Collections;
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
        if (drawListEntry instanceof DrawListPrimEntry) {
            this.hudObjects.add(((DrawListPrimEntry) drawListEntry).getDrawableAttachment(this.drawableStore, this.attachedTo));
        }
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
        renderContext.glModelPushMatrix();
        float centerY = (this.minPos.getY() + this.maxPos.getY()) / 2.0f;
        float centerZ = (this.minPos.getZ() + this.maxPos.getZ()) / 2.0f;
        float maxExtent = Math.max(this.maxPos.getY() - this.minPos.getY(), this.maxPos.getZ() - this.minPos.getZ());
        if (maxExtent > 0.001f) {
            float scaleFactor = (1.0f / maxExtent) * scale;
            renderContext.glModelScalef(1.0f, scaleFactor, scaleFactor);
        }
        renderContext.glModelTranslatef(-this.minPos.getX(), (-centerY) + offsetY, (-centerZ) + offsetZ);
        /* BUILD 9.142: mark the genuine HUD
         * attachment draw so DrawablePrim can
         * suppress lit legacy material shading /
         * stage PBR HUD fullbright-to-base
         * (Perf9142, Firestorm parity). Hover text
         * is not a prim draw and stays unmarked;
         * the previous value is restored exactly
         * so no later pass inherits the flag. */
        boolean prevHud9142 =
                renderContext.hudAttachmentPass9142;
        if (!drawHoverText) {
            renderContext.hudAttachmentPass9142 = true;
        }
        try {
            for (DrawableObject drawableObject : this.hudObjects) {
                if (drawHoverText) {
                    drawableObject.DrawHoverText(renderContext, true);
                } else {
                    drawableObject.Draw(renderContext, 3);
                    if (touchHUDEvent != null && (intersect = drawableObject.PickObject(renderContext, touchHUDEvent.x, touchHUDEvent.y, Float.NEGATIVE_INFINITY)) != null && (result == null || intersect.pickDepth < result.pickDepth)) {
                        result = intersect;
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

}
