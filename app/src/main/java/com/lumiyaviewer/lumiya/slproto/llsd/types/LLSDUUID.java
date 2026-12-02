package com.lumiyaviewer.lumiya.slproto.llsd.types;

import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.xmlpull.v1.XmlSerializer;

/* JADX INFO: compiled from: LLSDUUID.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u000f\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005B\u000f\b\u0016\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\b\u0010\n\u001a\u00020\u0004H\u0016J\b\u0010\u000b\u001a\u00020\u0007H\u0016J\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0010\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016R\u0010\u0010\t\u001a\u0004\u0018\u00010\u0007X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/types/LLSDUUID;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "()V", "str", "", "(Ljava/lang/String;)V", "uuid", "Ljava/util/UUID;", "(Ljava/util/UUID;)V", VrSettingsProviderContract.SETTING_VALUE_KEY, "asString", "asUUID", "toBinary", "", "dataOutputStream", "Ljava/io/DataOutputStream;", "toXML", "xmlSerializer", "Lorg/xmlpull/v1/XmlSerializer;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLSDUUID extends LLSDNode {
    private UUID value;

    public LLSDUUID() {
        this.value = null;
    }

    public LLSDUUID(String str) {
        int i;
        Intrinsics.checkNotNullParameter(str, "str");
        int length = str.length();
        long j = 0;
        int i2 = 0;
        int i3 = 0;
        long j2 = 0;
        long j3 = 0;
        for (int i4 = 0; i4 < length; i4++) {
            char charAt = str.charAt(i4);
            if (charAt != '-') {
                long j4 = j << 4;
                if (Intrinsics.compare((int) charAt, 48) < 0 || Intrinsics.compare((int) charAt, 57) > 0) {
                    if (Intrinsics.compare((int) charAt, 97) < 0 || Intrinsics.compare((int) charAt, 102) > 0) {
                        i = (Intrinsics.compare((int) charAt, 65) < 0 || Intrinsics.compare((int) charAt, 70) > 0) ? 0 : (charAt - 'A') + 10;
                    } else {
                        i = (charAt - 'a') + 10;
                    }
                } else {
                    i = charAt - '0';
                }
                j = j4 | ((long) i);
                i2++;
                if (i2 >= 16) {
                    if (i3 == 0) {
                        j3 = j;
                    } else {
                        j2 = j;
                    }
                    i3++;
                }
            }
        }
        this.value = new UUID(j3, j2);
    }

    public LLSDUUID(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.value = uuid;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    /* JADX INFO: renamed from: asString */
    public String asString() {
        return String.valueOf(this.value);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public UUID asUUID() {
        UUID uuid = this.value;
        Intrinsics.checkNotNull(uuid);
        return uuid;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public void toBinary(DataOutputStream dataOutputStream) throws IOException {
        Intrinsics.checkNotNullParameter(dataOutputStream, "dataOutputStream");
        dataOutputStream.writeByte(117);
        UUID uuid = this.value;
        Intrinsics.checkNotNull(uuid);
        dataOutputStream.writeLong(uuid.getMostSignificantBits());
        UUID uuid2 = this.value;
        Intrinsics.checkNotNull(uuid2);
        dataOutputStream.writeLong(uuid2.getLeastSignificantBits());
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public void toXML(XmlSerializer xmlSerializer) throws IOException {
        Intrinsics.checkNotNullParameter(xmlSerializer, "xmlSerializer");
        xmlSerializer.startTag("", "uuid");
        if (this.value != null) {
            xmlSerializer.text(String.valueOf(this.value));
        }
        xmlSerializer.endTag("", "uuid");
    }
}
