package com.lumiyaviewer.lumiya.slproto.llsd.types;

import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import java.io.DataOutputStream;
import java.io.IOException;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.xmlpull.v1.XmlSerializer;

/* JADX INFO: compiled from: LLSDUndefined.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0016J\u0010\u0010\u0007\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\tH\u0016¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/types/LLSDUndefined;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "()V", "toBinary", "", "output", "Ljava/io/DataOutputStream;", "toXML", "serializer", "Lorg/xmlpull/v1/XmlSerializer;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLSDUndefined extends LLSDNode {
    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public void toBinary(DataOutputStream output) throws IOException {
        Intrinsics.checkNotNullParameter(output, "output");
        output.writeByte(33);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public void toXML(XmlSerializer serializer) throws IOException {
        Intrinsics.checkNotNullParameter(serializer, "serializer");
        serializer.startTag("", "undef");
        serializer.endTag("", "undef");
    }
}
