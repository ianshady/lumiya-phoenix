package com.lumiyaviewer.lumiya.slproto.prims;

import com.lumiyaviewer.lumiya.slproto.types.LLVector2;
import com.lumiyaviewer.lumiya.slproto.types.LLVector4;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VertexData.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u0000 \b2\u00020\u0001:\u0001\bB\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0006\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/VertexData;", "", "()V", "Normal", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector4;", "Position", "TexCoord", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector2;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class VertexData {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public LLVector4 Normal;
    public LLVector4 Position;
    public LLVector2 TexCoord;

    @JvmStatic
    public static final VertexData LerpPlanarVertex(VertexData vertexData, VertexData vertexData2, VertexData vertexData3, float f, float f2) {
        return INSTANCE.LerpPlanarVertex(vertexData, vertexData2, vertexData3, f, f2);
    }

    /* JADX INFO: compiled from: VertexData.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0007\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J0\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u00042\u0006\u0010\u0007\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\tH\u0007¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/VertexData$Companion;", "", "()V", "LerpPlanarVertex", "Lcom/lumiyaviewer/lumiya/slproto/prims/VertexData;", "vertexData", "vertexData2", "vertexData3", "f", "", "f2", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final VertexData LerpPlanarVertex(VertexData vertexData, VertexData vertexData2, VertexData vertexData3, float f, float f2) {
            Intrinsics.checkNotNullParameter(vertexData, "vertexData");
            Intrinsics.checkNotNullParameter(vertexData2, "vertexData2");
            Intrinsics.checkNotNullParameter(vertexData3, "vertexData3");
            LLVector4.Companion companion = LLVector4.INSTANCE;
            LLVector4 lLVector4 = vertexData2.Position;
            Intrinsics.checkNotNull(lLVector4);
            LLVector4 lLVector5 = vertexData.Position;
            Intrinsics.checkNotNull(lLVector5);
            LLVector4 sub = companion.sub(lLVector4, lLVector5);
            sub.mul(f);
            LLVector4.Companion companion2 = LLVector4.INSTANCE;
            LLVector4 lLVector6 = vertexData3.Position;
            Intrinsics.checkNotNull(lLVector6);
            LLVector4 lLVector7 = vertexData.Position;
            Intrinsics.checkNotNull(lLVector7);
            LLVector4 sub2 = companion2.sub(lLVector6, lLVector7);
            sub2.mul(f2);
            sub2.add(sub);
            LLVector4 lLVector8 = vertexData.Position;
            Intrinsics.checkNotNull(lLVector8);
            sub2.add(lLVector8);
            VertexData vertexData4 = new VertexData();
            vertexData4.Position = sub2;
            if (vertexData.Normal != null) {
                LLVector4 lLVector9 = vertexData.Normal;
                Intrinsics.checkNotNull(lLVector9);
                vertexData4.Normal = new LLVector4(lLVector9);
            }
            LLVector2.Companion companion3 = LLVector2.INSTANCE;
            LLVector2 lLVector2 = vertexData2.TexCoord;
            Intrinsics.checkNotNull(lLVector2);
            LLVector2 lLVector3 = vertexData.TexCoord;
            Intrinsics.checkNotNull(lLVector3);
            LLVector2 sub3 = companion3.sub(lLVector2, lLVector3);
            sub3.mul(f);
            LLVector2.Companion companion4 = LLVector2.INSTANCE;
            LLVector2 lLVector10 = vertexData3.TexCoord;
            Intrinsics.checkNotNull(lLVector10);
            LLVector2 lLVector11 = vertexData.TexCoord;
            Intrinsics.checkNotNull(lLVector11);
            LLVector2 sub4 = companion4.sub(lLVector10, lLVector11);
            sub4.mul(f2);
            LLVector2 lLVector12 = vertexData.TexCoord;
            Intrinsics.checkNotNull(lLVector12);
            LLVector2 lLVector13 = new LLVector2(lLVector12);
            lLVector13.add(sub3);
            lLVector13.add(sub4);
            vertexData4.TexCoord = lLVector13;
            return vertexData4;
        }
    }
}
