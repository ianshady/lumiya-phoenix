package com.lumiyaviewer.lumiya.slproto.llsd.types;

import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import java.io.DataOutputStream;
import java.io.IOException;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.xmlpull.v1.XmlSerializer;

/* JADX INFO: compiled from: LLSDLong.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u000f\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\b\u0010\b\u001a\u00020\tH\u0016J\b\u0010\n\u001a\u00020\u000bH\u0016J\b\u0010\f\u001a\u00020\u0003H\u0016J\u0010\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\u0010\u0010\u0011\u001a\u00020\u000e2\u0006\u0010\u0012\u001a\u00020\u0013H\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/types/LLSDLong;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", VrSettingsProviderContract.SETTING_VALUE_KEY, "", "(J)V", "str", "", "(Ljava/lang/String;)V", "asBoolean", "", "asInt", "", "asLong", "toBinary", "", "dataOutputStream", "Ljava/io/DataOutputStream;", "toXML", "xmlSerializer", "Lorg/xmlpull/v1/XmlSerializer;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLSDLong extends LLSDNode {
    private long value;

    public LLSDLong(long value) {
        this.value = value;
    }

    public LLSDLong(String str) {
        long j;
        Intrinsics.checkNotNullParameter(str, "str");
        try {
            j = Long.parseLong(str);
        } catch (Exception e) {
            j = 0;
        }
        this.value = j;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    /* JADX INFO: renamed from: asBoolean */
    public boolean asBoolean() {
        return this.value != 0;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    /* JADX INFO: renamed from: asInt */
    public int asInt() {
        return (int) this.value;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    /* JADX INFO: renamed from: asLong, reason: from getter */
    public long asLong() {
        return this.value;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public void toBinary(DataOutputStream dataOutputStream) throws IOException {
        Intrinsics.checkNotNullParameter(dataOutputStream, "dataOutputStream");
        dataOutputStream.writeByte(73);
        dataOutputStream.writeLong(this.value);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public void toXML(XmlSerializer xmlSerializer) throws IOException {
        Intrinsics.checkNotNullParameter(xmlSerializer, "xmlSerializer");
        xmlSerializer.startTag("", "integer64");
        xmlSerializer.text(String.valueOf(this.value));
        xmlSerializer.endTag("", "integer64");
    }
}
