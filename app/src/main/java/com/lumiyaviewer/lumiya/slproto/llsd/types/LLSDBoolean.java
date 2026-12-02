package com.lumiyaviewer.lumiya.slproto.llsd.types;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import java.io.DataOutputStream;
import java.io.IOException;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.xmlpull.v1.XmlSerializer;

/* JADX INFO: compiled from: LLSDBoolean.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u000f\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\b\u0010\b\u001a\u00020\u0006H\u0016J\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0016J\u0010\u0010\r\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/types/LLSDBoolean;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "str", "", "(Ljava/lang/String;)V", VrSettingsProviderContract.SETTING_VALUE_KEY, "", "(Z)V", "asBoolean", "toBinary", "", "dataOutputStream", "Ljava/io/DataOutputStream;", "toXML", "xmlSerializer", "Lorg/xmlpull/v1/XmlSerializer;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLSDBoolean extends LLSDNode {
    private boolean value;

    public LLSDBoolean(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        if (StringsKt.equals(str, "true", true)) {
            this.value = true;
        } else if (StringsKt.equals(str, "false", true)) {
            this.value = false;
        } else {
            this.value = Integer.parseInt(str) != 0;
        }
    }

    public LLSDBoolean(boolean value) {
        this.value = value;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    /* JADX INFO: renamed from: asBoolean, reason: from getter */
    public boolean asBoolean() {
        return this.value;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public void toBinary(DataOutputStream dataOutputStream) throws IOException {
        Intrinsics.checkNotNullParameter(dataOutputStream, "dataOutputStream");
        dataOutputStream.writeByte(this.value ? 49 : 48);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public void toXML(XmlSerializer xmlSerializer) throws IOException {
        Intrinsics.checkNotNullParameter(xmlSerializer, "xmlSerializer");
        xmlSerializer.startTag("", TypedValues.Custom.S_BOOLEAN);
        xmlSerializer.text(this.value ? "1" : "0");
        xmlSerializer.endTag("", TypedValues.Custom.S_BOOLEAN);
    }
}
