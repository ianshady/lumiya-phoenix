package com.lumiyaviewer.lumiya.slproto.llsd;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBinary;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBoolean;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDDate;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDDouble;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDLong;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDURI;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUUID;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUndefined;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/* JADX INFO: compiled from: LLSDNodeFactory.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\f\n\u0002\u0010%\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001:\u0001\u0017B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\u0012\u0012\u0004\u0012\u00020\u00040\u0011X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNodeFactory;", "", "()V", "createArray", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNodeFactory$LLSDNodeConstructor;", "createBinary", "createBoolean", "createDate", "createDouble", "createInt", "createLong", "createMap", "createString", "createURI", "createUUID", "createUndef", "tagMap", "", "", "parseNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "xmlPullParser", "Lorg/xmlpull/v1/XmlPullParser;", "LLSDNodeConstructor", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LLSDNodeFactory {
    public static final LLSDNodeFactory INSTANCE = new LLSDNodeFactory();
    /* BUILD 9.96: recursion depth cap (was unbounded;
     * a deeply nested caps/mesh LLSD stack-overflowed
     * the parsing thread). ThreadLocal because the
     * array/map constructors recurse through parseNode. */
    public static final int MAX_DEPTH = 64;
    private static final ThreadLocal<Integer> DEPTH996 =
            new ThreadLocal<Integer>();
    private static final LLSDNodeConstructor createUndef = new LLSDNodeConstructor() { // from class: com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory$$ExternalSyntheticLambda0
        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory.LLSDNodeConstructor
        public final LLSDNode createNodeFromXML(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException, LLSDXMLException {
            return LLSDNodeFactory.createUndef$lambda$0(xmlPullParser);
        }
    };
    private static final LLSDNodeConstructor createBoolean = new LLSDNodeConstructor() { // from class: com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory$$ExternalSyntheticLambda5
        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory.LLSDNodeConstructor
        public final LLSDNode createNodeFromXML(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException, LLSDXMLException {
            return LLSDNodeFactory.createBoolean$lambda$1(xmlPullParser);
        }
    };
    private static final LLSDNodeConstructor createInt = new LLSDNodeConstructor() { // from class: com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory$$ExternalSyntheticLambda6
        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory.LLSDNodeConstructor
        public final LLSDNode createNodeFromXML(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException, LLSDXMLException {
            return LLSDNodeFactory.createInt$lambda$2(xmlPullParser);
        }
    };
    private static final LLSDNodeConstructor createLong = new LLSDNodeConstructor() { // from class: com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory$$ExternalSyntheticLambda7
        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory.LLSDNodeConstructor
        public final LLSDNode createNodeFromXML(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException, LLSDXMLException {
            return LLSDNodeFactory.createLong$lambda$3(xmlPullParser);
        }
    };
    private static final LLSDNodeConstructor createDouble = new LLSDNodeConstructor() { // from class: com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory$$ExternalSyntheticLambda8
        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory.LLSDNodeConstructor
        public final LLSDNode createNodeFromXML(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException, LLSDXMLException {
            return LLSDNodeFactory.createDouble$lambda$4(xmlPullParser);
        }
    };
    private static final LLSDNodeConstructor createUUID = new LLSDNodeConstructor() { // from class: com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory$$ExternalSyntheticLambda9
        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory.LLSDNodeConstructor
        public final LLSDNode createNodeFromXML(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException, LLSDXMLException {
            return LLSDNodeFactory.createUUID$lambda$5(xmlPullParser);
        }
    };
    private static final LLSDNodeConstructor createString = new LLSDNodeConstructor() { // from class: com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory$$ExternalSyntheticLambda10
        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory.LLSDNodeConstructor
        public final LLSDNode createNodeFromXML(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException, LLSDXMLException {
            return LLSDNodeFactory.createString$lambda$6(xmlPullParser);
        }
    };
    private static final LLSDNodeConstructor createDate = new LLSDNodeConstructor() { // from class: com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory$$ExternalSyntheticLambda11
        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory.LLSDNodeConstructor
        public final LLSDNode createNodeFromXML(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException, LLSDXMLException {
            return LLSDNodeFactory.createDate$lambda$7(xmlPullParser);
        }
    };
    private static final LLSDNodeConstructor createURI = new LLSDNodeConstructor() { // from class: com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory$$ExternalSyntheticLambda1
        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory.LLSDNodeConstructor
        public final LLSDNode createNodeFromXML(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException, LLSDXMLException {
            return LLSDNodeFactory.createURI$lambda$8(xmlPullParser);
        }
    };
    private static final LLSDNodeConstructor createBinary = new LLSDNodeConstructor() { // from class: com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory$$ExternalSyntheticLambda2
        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory.LLSDNodeConstructor
        public final LLSDNode createNodeFromXML(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException, LLSDXMLException {
            return LLSDNodeFactory.createBinary$lambda$9(xmlPullParser);
        }
    };
    private static final LLSDNodeConstructor createArray = new LLSDNodeConstructor() { // from class: com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory$$ExternalSyntheticLambda3
        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory.LLSDNodeConstructor
        public final LLSDNode createNodeFromXML(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException, LLSDXMLException {
            return LLSDNodeFactory.createArray$lambda$10(xmlPullParser);
        }
    };
    private static final LLSDNodeConstructor createMap = new LLSDNodeConstructor() { // from class: com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory$$ExternalSyntheticLambda4
        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory.LLSDNodeConstructor
        public final LLSDNode createNodeFromXML(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException, LLSDXMLException {
            return LLSDNodeFactory.createMap$lambda$11(xmlPullParser);
        }
    };
    private static final Map<String, LLSDNodeConstructor> tagMap = new HashMap(22);

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: LLSDNodeFactory.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bâ\u0080\u0001\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNodeFactory$LLSDNodeConstructor;", "", "createNodeFromXML", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "xmlPullParser", "Lorg/xmlpull/v1/XmlPullParser;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    interface LLSDNodeConstructor {
        LLSDNode createNodeFromXML(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException, LLSDXMLException;
    }

    private LLSDNodeFactory() {
    }

    static {
        tagMap.put("undef", createUndef);
        tagMap.put(TypedValues.Custom.S_BOOLEAN, createBoolean);
        tagMap.put(TypedValues.Custom.S_INT, createInt);
        tagMap.put("integer64", createLong);
        tagMap.put("i64", createLong);
        tagMap.put("real", createDouble);
        tagMap.put("uuid", createUUID);
        tagMap.put(TypedValues.Custom.S_STRING, createString);
        tagMap.put("date", createDate);
        tagMap.put("uri", createURI);
        tagMap.put("binary", createBinary);
        tagMap.put("array", createArray);
        tagMap.put("map", createMap);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final LLSDNode createUndef$lambda$0(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        Intrinsics.checkNotNullParameter(xmlPullParser, "xmlPullParser");
        xmlPullParser.nextTag();
        return new LLSDUndefined();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final LLSDNode createBoolean$lambda$1(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        Intrinsics.checkNotNullParameter(xmlPullParser, "xmlPullParser");
        String strNextText = xmlPullParser.nextText();
        Intrinsics.checkNotNullExpressionValue(strNextText, "nextText(...)");
        return new LLSDBoolean(strNextText);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final LLSDNode createInt$lambda$2(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        Intrinsics.checkNotNullParameter(xmlPullParser, "xmlPullParser");
        String strNextText = xmlPullParser.nextText();
        Intrinsics.checkNotNullExpressionValue(strNextText, "nextText(...)");
        return new LLSDInt(strNextText);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final LLSDNode createLong$lambda$3(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        Intrinsics.checkNotNullParameter(xmlPullParser, "xmlPullParser");
        String strNextText = xmlPullParser.nextText();
        Intrinsics.checkNotNullExpressionValue(strNextText, "nextText(...)");
        return new LLSDLong(strNextText);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final LLSDNode createDouble$lambda$4(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        Intrinsics.checkNotNullParameter(xmlPullParser, "xmlPullParser");
        String strNextText = xmlPullParser.nextText();
        Intrinsics.checkNotNullExpressionValue(strNextText, "nextText(...)");
        return new LLSDDouble(strNextText);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final LLSDNode createUUID$lambda$5(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        Intrinsics.checkNotNullParameter(xmlPullParser, "xmlPullParser");
        String strNextText = xmlPullParser.nextText();
        Intrinsics.checkNotNullExpressionValue(strNextText, "nextText(...)");
        return new LLSDUUID(strNextText);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final LLSDNode createString$lambda$6(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        Intrinsics.checkNotNullParameter(xmlPullParser, "xmlPullParser");
        String strNextText = xmlPullParser.nextText();
        Intrinsics.checkNotNullExpressionValue(strNextText, "nextText(...)");
        return new LLSDString(strNextText);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final LLSDNode createDate$lambda$7(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        Intrinsics.checkNotNullParameter(xmlPullParser, "xmlPullParser");
        String strNextText = xmlPullParser.nextText();
        Intrinsics.checkNotNullExpressionValue(strNextText, "nextText(...)");
        return new LLSDDate(strNextText);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final LLSDNode createURI$lambda$8(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        Intrinsics.checkNotNullParameter(xmlPullParser, "xmlPullParser");
        String strNextText = xmlPullParser.nextText();
        Intrinsics.checkNotNullExpressionValue(strNextText, "nextText(...)");
        return new LLSDURI(strNextText);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final LLSDNode createBinary$lambda$9(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        Intrinsics.checkNotNullParameter(xmlPullParser, "xmlPullParser");
        String strNextText = xmlPullParser.nextText();
        Intrinsics.checkNotNullExpressionValue(strNextText, "nextText(...)");
        return new LLSDBinary(strNextText);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final LLSDNode createArray$lambda$10(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        Intrinsics.checkNotNullParameter(xmlPullParser, "xmlPullParser");
        return new LLSDArray(xmlPullParser);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final LLSDNode createMap$lambda$11(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        Intrinsics.checkNotNullParameter(xmlPullParser, "xmlPullParser");
        return new LLSDMap(xmlPullParser);
    }

    @JvmStatic
    public static final LLSDNode parseNode(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException, LLSDXMLException {
        Intrinsics.checkNotNullParameter(xmlPullParser, "xmlPullParser");
        Integer cur = DEPTH996.get();
        int depth = cur == null ? 1 : cur.intValue() + 1;
        if (depth > MAX_DEPTH) {
            throw new LLSDXMLException("LLSD nesting too deep");
        }
        DEPTH996.set(Integer.valueOf(depth));
        try {
            String name = xmlPullParser.getName();
            Intrinsics.checkNotNullExpressionValue(name, "getName(...)");
            LLSDNodeConstructor lsdNodeConstructor = tagMap.get(name);
            if (lsdNodeConstructor == null) {
                throw new LLSDXMLException("Invalid tag name: " + name);
            }
            return lsdNodeConstructor.createNodeFromXML(xmlPullParser);
        } finally {
            if (depth <= 1) {
                DEPTH996.remove();
            } else {
                DEPTH996.set(Integer.valueOf(depth - 1));
            }
        }
    }
}
