package com.lumiyaviewer.lumiya.slproto.llsd.types;

import com.lumiyaviewer.lumiya.slproto.llsd.LLSDInvalidKeyException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDXMLException;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlSerializer;

/* JADX INFO: compiled from: LLSDArray.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u000f\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005B\u001b\b\u0016\u0012\u0012\u0010\u0006\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u00010\u0007\"\u00020\u0001¢\u0006\u0002\u0010\bJ\u000e\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u0001J\u0010\u0010\u000f\u001a\u00020\u00012\u0006\u0010\u0010\u001a\u00020\u0011H\u0016J\b\u0010\u0012\u001a\u00020\u0011H\u0016J\u0010\u0010\u0013\u001a\u00020\r2\u0006\u0010\u0014\u001a\u00020\u0015H\u0016J\u0010\u0010\u0016\u001a\u00020\r2\u0006\u0010\u0017\u001a\u00020\u0018H\u0016R\u001e\u0010\t\u001a\u0012\u0012\u0004\u0012\u00020\u00010\nj\b\u0012\u0004\u0012\u00020\u0001`\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/types/LLSDArray;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "()V", "xmlPullParser", "Lorg/xmlpull/v1/XmlPullParser;", "(Lorg/xmlpull/v1/XmlPullParser;)V", "lsdNodeArr", "", "([Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;)V", "items", "Ljava/util/ArrayList;", "Lkotlin/collections/ArrayList;", "add", "", "lsdNode", "byIndex", "i", "", "getCount", "toBinary", "dataOutputStream", "Ljava/io/DataOutputStream;", "toXML", "xmlSerializer", "Lorg/xmlpull/v1/XmlSerializer;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLSDArray extends LLSDNode {
    private final ArrayList<LLSDNode> items;

    public LLSDArray() {
        this.items = new ArrayList<>();
    }

    public LLSDArray(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException, LLSDXMLException {
        Intrinsics.checkNotNullParameter(xmlPullParser, "xmlPullParser");
        this.items = new ArrayList<>();
        while (xmlPullParser.nextTag() != 3) {
            this.items.add(LLSDNodeFactory.parseNode(xmlPullParser));
        }
    }

    public LLSDArray(LLSDNode... lsdNodeArr) {
        Intrinsics.checkNotNullParameter(lsdNodeArr, "lsdNodeArr");
        this.items = new ArrayList<>();
        for (LLSDNode llsdNode : lsdNodeArr) {
            this.items.add(llsdNode);
        }
    }

    public final void add(LLSDNode lsdNode) {
        Intrinsics.checkNotNullParameter(lsdNode, "lsdNode");
        this.items.add(lsdNode);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public LLSDNode byIndex(int i) throws LLSDInvalidKeyException {
        if (i < 0 || i >= this.items.size()) {
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str = String.format("Array index out of range: req %d, size %d", Arrays.copyOf(new Object[]{Integer.valueOf(i), Integer.valueOf(this.items.size())}, 2));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            throw new LLSDInvalidKeyException(str);
        }
        LLSDNode lLSDNode = this.items.get(i);
        Intrinsics.checkNotNullExpressionValue(lLSDNode, "get(...)");
        return lLSDNode;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public int getCount() {
        return this.items.size();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public void toBinary(DataOutputStream dataOutputStream) throws IOException {
        Intrinsics.checkNotNullParameter(dataOutputStream, "dataOutputStream");
        dataOutputStream.writeByte(91);
        dataOutputStream.writeInt(this.items.size());
        for (LLSDNode item : this.items) {
            item.toBinary(dataOutputStream);
        }
        dataOutputStream.writeByte(93);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public void toXML(XmlSerializer xmlSerializer) throws IOException {
        Intrinsics.checkNotNullParameter(xmlSerializer, "xmlSerializer");
        xmlSerializer.startTag("", "array");
        for (LLSDNode item : this.items) {
            item.toXML(xmlSerializer);
        }
        xmlSerializer.endTag("", "array");
    }
}
