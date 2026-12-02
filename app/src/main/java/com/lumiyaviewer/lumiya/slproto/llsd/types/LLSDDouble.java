package com.lumiyaviewer.lumiya.slproto.llsd.types;

import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import java.io.DataOutputStream;
import java.io.IOException;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.xmlpull.v1.XmlSerializer;

/* JADX INFO: compiled from: LLSDDouble.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u000f\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\b\u0010\b\u001a\u00020\u0003H\u0016J\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0016J\u0010\u0010\r\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/types/LLSDDouble;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", VrSettingsProviderContract.SETTING_VALUE_KEY, "", "(D)V", "str", "", "(Ljava/lang/String;)V", "asDouble", "toBinary", "", "dataOutputStream", "Ljava/io/DataOutputStream;", "toXML", "xmlSerializer", "Lorg/xmlpull/v1/XmlSerializer;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLSDDouble extends LLSDNode {
    private double value;

    public LLSDDouble(double value) {
        this.value = value;
    }

    public LLSDDouble(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        this.value = Double.parseDouble(str);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    /* JADX INFO: renamed from: asDouble, reason: from getter */
    public double asDouble() {
        return this.value;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public void toBinary(DataOutputStream dataOutputStream) throws IOException {
        Intrinsics.checkNotNullParameter(dataOutputStream, "dataOutputStream");
        dataOutputStream.writeByte(114);
        dataOutputStream.writeDouble(this.value);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public void toXML(XmlSerializer xmlSerializer) throws IOException {
        Intrinsics.checkNotNullParameter(xmlSerializer, "xmlSerializer");
        xmlSerializer.startTag("", "real");
        xmlSerializer.text(String.valueOf(this.value));
        xmlSerializer.endTag("", "real");
    }
}
