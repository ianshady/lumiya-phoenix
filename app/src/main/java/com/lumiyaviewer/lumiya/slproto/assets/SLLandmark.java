package com.lumiyaviewer.lumiya.slproto.assets;

import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLLandmark.kt */
/* JADX INFO: loaded from: classes15.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001:\u0001\tB\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLLandmark;", "", "bArr", "", "([B)V", "localPos", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "regionUUID", "Ljava/util/UUID;", "LandmarkFormatException", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLLandmark {
    public LLVector3 localPos;
    public UUID regionUUID;

    /* JADX INFO: compiled from: SLLandmark.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u0000 \u00032\u00020\u0001:\u0001\u0003B\u0007\b\u0016¢\u0006\u0002\u0010\u0002¨\u0006\u0004"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLLandmark$LandmarkFormatException;", "Lcom/lumiyaviewer/lumiya/slproto/assets/AssetFormatException;", "()V", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class LandmarkFormatException extends AssetFormatException {
        private static final long serialVersionUID = -1927623876075592027L;

        public LandmarkFormatException() {
            super("Unsupported landmark format");
        }
    }

    public SLLandmark(byte[] bArr) throws LandmarkFormatException {
        Intrinsics.checkNotNullParameter(bArr, "bArr");
        {
            List<String> listSplit = new Regex("\n+").split(StringsKt.trim((CharSequence) new String(bArr, Charsets.ISO_8859_1)).toString(), 0);
            if (listSplit.size() < 1) {
                throw new LandmarkFormatException();
            }
            if (!StringsKt.equals(StringsKt.trim((CharSequence) listSplit.get(0)).toString(), "Landmark version 2", true)) {
                throw new LandmarkFormatException();
            }
            int size = listSplit.size();
            for (int i = 1; i < size; i++) {
                List<String> listSplit2 = new Regex("\\s+").split(StringsKt.trim((CharSequence) listSplit.get(i)).toString(), 0);
                if (listSplit2.size() >= 1) {
                    if (StringsKt.equals(listSplit2.get(0), "region_id", true)) {
                        this.regionUUID = UUID.fromString(listSplit2.get(1));
                    } else if (StringsKt.equals(listSplit2.get(0), "local_pos", true)) {
                        this.localPos = new LLVector3();
                        LLVector3 lLVector3 = this.localPos;
                        Intrinsics.checkNotNull(lLVector3);
                        lLVector3.setX(Float.parseFloat(listSplit2.get(1)));
                        LLVector3 lLVector4 = this.localPos;
                        Intrinsics.checkNotNull(lLVector4);
                        lLVector4.setY(Float.parseFloat(listSplit2.get(2)));
                        LLVector3 lLVector5 = this.localPos;
                        Intrinsics.checkNotNull(lLVector5);
                        lLVector5.setZ(Float.parseFloat(listSplit2.get(3)));
                    }
                }
            }
        }
    }
}
