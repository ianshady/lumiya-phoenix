package com.lumiyaviewer.lumiya.slproto.llsd.types;

import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.URI;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.xmlpull.v1.XmlSerializer;

/* JADX INFO: compiled from: LLSDURI.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u000f\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\b\u0010\t\u001a\u00020\u0006H\u0016J\u0010\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016R\u000e\u0010\b\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/types/LLSDURI;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "str", "", "(Ljava/lang/String;)V", "uri", "Ljava/net/URI;", "(Ljava/net/URI;)V", VrSettingsProviderContract.SETTING_VALUE_KEY, "asURI", "toBinary", "", "dataOutputStream", "Ljava/io/DataOutputStream;", "toXML", "xmlSerializer", "Lorg/xmlpull/v1/XmlSerializer;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLSDURI extends LLSDNode {
    private URI value;

    public LLSDURI(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        URI uriCreate = URI.create("");
        Intrinsics.checkNotNullExpressionValue(uriCreate, "create(...)");
        this.value = uriCreate;
    }

    public LLSDURI(URI uri) {
        Intrinsics.checkNotNullParameter(uri, "uri");
        this.value = uri;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    /* JADX INFO: renamed from: asURI, reason: from getter */
    public URI asURI() {
        return this.value;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public void toBinary(DataOutputStream dataOutputStream) throws IOException {
        Intrinsics.checkNotNullParameter(dataOutputStream, "dataOutputStream");
        String uri = this.value.toString();
        Intrinsics.checkNotNullExpressionValue(uri, "toString(...)");
        dataOutputStream.writeByte(108);
        if (uri.length() == 0) {
            dataOutputStream.writeInt(0);
            return;
        }
        byte[] stringToVariableUTF = SLMessage.INSTANCE.stringToVariableUTF(uri);
        dataOutputStream.writeInt(stringToVariableUTF.length);
        dataOutputStream.write(stringToVariableUTF);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public void toXML(XmlSerializer xmlSerializer) throws IOException {
        Intrinsics.checkNotNullParameter(xmlSerializer, "xmlSerializer");
        xmlSerializer.startTag("", "uri");
        xmlSerializer.text(this.value.toString());
        xmlSerializer.endTag("", "uri");
    }
}
