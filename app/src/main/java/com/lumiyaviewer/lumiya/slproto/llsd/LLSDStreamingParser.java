package com.lumiyaviewer.lumiya.slproto.llsd;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.https.LLSDContentTypeDetector;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBinary;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBoolean;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDDate;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDDouble;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDURI;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUUID;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUndefined;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

/* JADX INFO: compiled from: LLSDStreamingParser.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0005\b\u0016\u0018\u0000 \u00032\u00020\u0001:\u0003\u0003\u0004\u0005B\u0005¢\u0006\u0002\u0010\u0002¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser;", "", "()V", "Companion", "LLSDContentHandler", "LLSDDefaultContentHandler", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLSDStreamingParser {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    /* JADX INFO: compiled from: LLSDStreamingParser.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0014\u0010\u0002\u001a\u0004\u0018\u00010\u00002\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004H&J\u0012\u0010\u0005\u001a\u00020\u00062\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004H&J\u0014\u0010\u0007\u001a\u0004\u0018\u00010\u00002\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004H&J\u0012\u0010\b\u001a\u00020\u00062\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004H&J\u001a\u0010\t\u001a\u00020\u00062\b\u0010\u0003\u001a\u0004\u0018\u00010\u00042\u0006\u0010\n\u001a\u00020\u000bH&¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDContentHandler;", "", "onArrayBegin", "str", "", "onArrayEnd", "", "onMapBegin", "onMapEnd", "onPrimitiveValue", "lLSDNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface LLSDContentHandler {
        LLSDContentHandler onArrayBegin(String str) throws LLSDXMLException;

        void onArrayEnd(String str) throws LLSDXMLException;

        LLSDContentHandler onMapBegin(String str) throws LLSDXMLException;

        void onMapEnd(String str) throws InterruptedException, LLSDXMLException;

        void onPrimitiveValue(String str, LLSDNode lLSDNode) throws LLSDValueTypeException, LLSDXMLException;
    }

    @JvmStatic
    public static final void parseAny(InputStream inputStream, String str, LLSDContentHandler lLSDContentHandler) throws LLSDXMLException {
        /* BUILD 9.137 sampling: LLSD parse. */
        int sampleToken9137 = com.lumiyaviewer.lumiya
                .render.Perf9136.begin(
                com.lumiyaviewer.lumiya.render.Perf9136
                        .CAT_LLSD_PARSE);
        try {
            INSTANCE.parseAny(inputStream, str, lLSDContentHandler);
        } finally {
            com.lumiyaviewer.lumiya.render.Perf9136
                    .end(sampleToken9137);
        }
    }

    @JvmStatic
    public static final void parseBinary(DataInputStream dataInputStream, LLSDContentHandler lLSDContentHandler) throws LLSDXMLException {
        INSTANCE.parseBinary(dataInputStream, lLSDContentHandler);
    }

    @JvmStatic
    public static final void parseXML(InputStream inputStream, String str, LLSDContentHandler lLSDContentHandler) throws LLSDXMLException {
        INSTANCE.parseXML(inputStream, str, lLSDContentHandler);
    }

    /* JADX INFO: compiled from: LLSDStreamingParser.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0012\u0010\u0003\u001a\u00020\u00012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005H\u0016J\u0012\u0010\u0006\u001a\u00020\u00072\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005H\u0016J\u0012\u0010\b\u001a\u00020\u00012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005H\u0016J\u0012\u0010\t\u001a\u00020\u00072\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005H\u0016J\u001a\u0010\n\u001a\u00020\u00072\b\u0010\u0004\u001a\u0004\u0018\u00010\u00052\u0006\u0010\u000b\u001a\u00020\fH\u0016¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDDefaultContentHandler;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDContentHandler;", "()V", "onArrayBegin", "str", "", "onArrayEnd", "", "onMapBegin", "onMapEnd", "onPrimitiveValue", "lLSDNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class LLSDDefaultContentHandler implements LLSDContentHandler {
        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public LLSDContentHandler onArrayBegin(String str) {
            return new LLSDDefaultContentHandler();
        }

        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public void onArrayEnd(String str) {
        }

        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public LLSDContentHandler onMapBegin(String str) {
            return new LLSDDefaultContentHandler();
        }

        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public void onMapEnd(String str) {
        }

        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public void onPrimitiveValue(String str, LLSDNode lLSDNode) {
            Intrinsics.checkNotNullParameter(lLSDNode, "lLSDNode");
        }
    }

    /* JADX INFO: compiled from: LLSDStreamingParser.kt */
    @Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\"\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\b2\u0006\u0010\t\u001a\u00020\nH\u0007J\u0018\u0010\u000b\u001a\u00020\u00042\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\t\u001a\u00020\nH\u0007J*\u0010\u000e\u001a\u00020\u00042\u0006\u0010\u000f\u001a\u00020\u00102\b\u0010\u0007\u001a\u0004\u0018\u00010\b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\t\u001a\u00020\nH\u0002J\"\u0010\u0011\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\b2\u0006\u0010\t\u001a\u00020\nH\u0007J\"\u0010\u0012\u001a\u00020\u00042\b\u0010\u0007\u001a\u0004\u0018\u00010\b2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\nH\u0002¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$Companion;", "", "()V", "parseAny", "", "inputStream", "Ljava/io/InputStream;", "str", "", "lLSDContentHandler", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDContentHandler;", "parseBinary", "dataInputStream", "Ljava/io/DataInputStream;", "parseBinaryNode", "i", "", "parseXML", "parseXMLNode", "xmlPullParser", "Lorg/xmlpull/v1/XmlPullParser;", "lLSDContentHandlerIn", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {

        /* JADX INFO: compiled from: LLSDStreamingParser.kt */
        @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
        public /* synthetic */ class WhenMappings {
            public static final /* synthetic */ int[] $EnumSwitchMapping$0;
            public static final /* synthetic */ int[] $EnumSwitchMapping$1;

            static {
                int[] iArr = new int[LLSDContentTypeDetector.LLSDContentType.values().length];
                try {
                    iArr[LLSDContentTypeDetector.LLSDContentType.llsdBinary.ordinal()] = 1;
                } catch (NoSuchFieldError e) {
                }
                try {
                    iArr[LLSDContentTypeDetector.LLSDContentType.llsdXML.ordinal()] = 2;
                } catch (NoSuchFieldError e2) {
                }
                $EnumSwitchMapping$0 = iArr;
                int[] iArr2 = new int[LLSDNodeType.values().length];
                try {
                    iArr2[LLSDNodeType.llsdArray.ordinal()] = 1;
                } catch (NoSuchFieldError e3) {
                }
                try {
                    iArr2[LLSDNodeType.llsdBinary.ordinal()] = 2;
                } catch (NoSuchFieldError e4) {
                }
                try {
                    iArr2[LLSDNodeType.llsdBoolean.ordinal()] = 3;
                } catch (NoSuchFieldError e5) {
                }
                try {
                    iArr2[LLSDNodeType.llsdDate.ordinal()] = 4;
                } catch (NoSuchFieldError e6) {
                }
                try {
                    iArr2[LLSDNodeType.llsdDouble.ordinal()] = 5;
                } catch (NoSuchFieldError e7) {
                }
                try {
                    iArr2[LLSDNodeType.llsdInteger.ordinal()] = 6;
                } catch (NoSuchFieldError e8) {
                }
                try {
                    iArr2[LLSDNodeType.llsdKey.ordinal()] = 7;
                } catch (NoSuchFieldError e9) {
                }
                try {
                    iArr2[LLSDNodeType.llsdMap.ordinal()] = 8;
                } catch (NoSuchFieldError e10) {
                }
                try {
                    iArr2[LLSDNodeType.llsdRoot.ordinal()] = 9;
                } catch (NoSuchFieldError e11) {
                }
                try {
                    iArr2[LLSDNodeType.llsdString.ordinal()] = 10;
                } catch (NoSuchFieldError e12) {
                }
                try {
                    iArr2[LLSDNodeType.llsdURI.ordinal()] = 11;
                } catch (NoSuchFieldError e13) {
                }
                try {
                    iArr2[LLSDNodeType.llsdUUID.ordinal()] = 12;
                } catch (NoSuchFieldError e14) {
                }
                try {
                    iArr2[LLSDNodeType.llsdUndef.ordinal()] = 13;
                } catch (NoSuchFieldError e15) {
                }
                $EnumSwitchMapping$1 = iArr2;
            }
        }

        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final void parseAny(InputStream inputStream, String str, LLSDContentHandler lLSDContentHandler) throws LLSDXMLException {
            Intrinsics.checkNotNullParameter(inputStream, "inputStream");
            Intrinsics.checkNotNullParameter(lLSDContentHandler, "lLSDContentHandler");
            try {
                BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream, 65536);
                switch (WhenMappings.$EnumSwitchMapping$0[LLSDContentTypeDetector.DetectContentType(bufferedInputStream, str).ordinal()]) {
                    case 1:
                        parseBinary(new DataInputStream(bufferedInputStream), lLSDContentHandler);
                        return;
                    case 2:
                        parseXML(bufferedInputStream, "UTF-8", lLSDContentHandler);
                        return;
                    default:
                        return;
                }
            } catch (IOException e) {
                LLSDXMLException lLSDXMLException = new LLSDXMLException("I/O error");
                lLSDXMLException.initCause(e);
                throw lLSDXMLException;
            }
        }

        @JvmStatic
        public final void parseBinary(DataInputStream dataInputStream, LLSDContentHandler lLSDContentHandler) throws LLSDXMLException {
            Intrinsics.checkNotNullParameter(dataInputStream, "dataInputStream");
            Intrinsics.checkNotNullParameter(lLSDContentHandler, "lLSDContentHandler");
            try {
                parseBinaryNode(1, null, dataInputStream, lLSDContentHandler, 0);
            } catch (LLSDValueTypeException e) {
                LLSDXMLException lLSDXMLException = new LLSDXMLException("Invalid value type");
                lLSDXMLException.initCause(e);
                throw lLSDXMLException;
            } catch (IOException e2) {
                LLSDXMLException lLSDXMLException2 = new LLSDXMLException("I/O error");
                lLSDXMLException2.initCause(e2);
                throw lLSDXMLException2;
            } catch (InterruptedException e3) {
                LLSDXMLException lLSDXMLException3 = new LLSDXMLException("Interrupted");
                lLSDXMLException3.initCause(e3);
                throw lLSDXMLException3;
            }
        }

        /* BUILD 9.96: depth + length bounds (was
         * unbounded recursion / blind allocation). */
        private static int readBounded996(DataInputStream in, int max)
                throws IOException, LLSDXMLException {
            int len = in.readInt();
            if (len < 0 || len > max) {
                throw new LLSDXMLException(
                        "LLSD length out of bounds: " + len);
            }
            return len;
        }

        private final void parseBinaryNode(int i, String str, DataInputStream dataInputStream, LLSDContentHandler lLSDContentHandler, int depth) throws InterruptedException, IOException, LLSDValueTypeException, LLSDXMLException {
            if (depth > 64) {
                throw new LLSDXMLException("LLSD nesting too deep");
            }
            int readInt;
            int remaining = i;
            while (remaining > 0) {
                byte readByte = dataInputStream.readByte();
                switch (readByte) {
                    case 10:
                        break;
                    case 33:
                        lLSDContentHandler.onPrimitiveValue(str, new LLSDUndefined());
                        remaining--;
                        break;
                    case 48:
                        lLSDContentHandler.onPrimitiveValue(str, new LLSDBoolean(false));
                        remaining--;
                        break;
                    case 49:
                        lLSDContentHandler.onPrimitiveValue(str, new LLSDBoolean(true));
                        remaining--;
                        break;
                    case 60:
                        do {
                            readInt = dataInputStream.readByte();
                        } while (readInt != 62);
                        break;
                    case 91:
                        int readInt2 = readBounded996(dataInputStream, 4000000);
                        LLSDContentHandler onArrayBegin = lLSDContentHandler.onArrayBegin(str);
                        if (onArrayBegin == null) {
                            onArrayBegin = lLSDContentHandler;
                        }
                        parseBinaryNode(readInt2, null, dataInputStream, onArrayBegin, depth + 1);
                        if (dataInputStream.readByte() != 93) {
                            throw new LLSDXMLException("Array terminator expected");
                        }
                        onArrayBegin.onMapEnd(str);
                        remaining--;
                        break;
                    case 98:
                        byte[] bArr = new byte[readBounded996(dataInputStream, 67108864)];
                        dataInputStream.readFully(bArr);
                        lLSDContentHandler.onPrimitiveValue(str, new LLSDBinary(bArr));
                        remaining--;
                        break;
                    case 100:
                        lLSDContentHandler.onPrimitiveValue(str, new LLSDDate(new Date(Math.round(dataInputStream.readDouble() * 1000.0d))));
                        remaining--;
                        break;
                    case 105:
                        lLSDContentHandler.onPrimitiveValue(str, new LLSDInt(dataInputStream.readInt()));
                        remaining--;
                        break;
                    case 108:
                        int readInt3 = readBounded996(dataInputStream, 1048576);
                        if (readInt3 == 0) {
                            lLSDContentHandler.onPrimitiveValue(str, new LLSDURI(""));
                        } else {
                            byte[] bArr2 = new byte[readInt3];
                            dataInputStream.readFully(bArr2);
                            lLSDContentHandler.onPrimitiveValue(str, new LLSDURI(SLMessage.INSTANCE.stringFromVariableUTF(bArr2)));
                        }
                        remaining--;
                        break;
                    case 114:
                        lLSDContentHandler.onPrimitiveValue(str, new LLSDDouble(dataInputStream.readDouble()));
                        remaining--;
                        break;
                    case 115:
                        int readInt4 = readBounded996(dataInputStream, 16777216);
                        if (readInt4 == 0) {
                            lLSDContentHandler.onPrimitiveValue(str, new LLSDString(""));
                        } else {
                            byte[] bArr3 = new byte[readInt4];
                            dataInputStream.readFully(bArr3);
                            lLSDContentHandler.onPrimitiveValue(str, new LLSDString(SLMessage.INSTANCE.stringFromVariableUTF(bArr3)));
                        }
                        remaining--;
                        break;
                    case 117:
                        lLSDContentHandler.onPrimitiveValue(str, new LLSDUUID(new UUID(dataInputStream.readLong(), dataInputStream.readLong())));
                        remaining--;
                        break;
                    case 123:
                        int readInt5 = readBounded996(dataInputStream, 1000000);
                        LLSDContentHandler onMapBegin = lLSDContentHandler.onMapBegin(str);
                        if (onMapBegin == null) {
                            onMapBegin = lLSDContentHandler;
                        }
                        for (int i4 = 0; i4 < readInt5; i4++) {
                            if (dataInputStream.readByte() != 107) {
                                throw new LLSDXMLException("Map key expected");
                            }
                            byte[] bArr4 = new byte[readBounded996(dataInputStream, 1048576)];
                            dataInputStream.readFully(bArr4);
                            parseBinaryNode(1, SLMessage.INSTANCE.stringFromVariableUTF(bArr4), dataInputStream, onMapBegin, depth + 1);
                        }
                        if (dataInputStream.readByte() != 125) {
                            throw new LLSDXMLException("Map terminator expected");
                        }
                        onMapBegin.onMapEnd(str);
                        remaining--;
                        break;
                    default:
                        throw new LLSDXMLException("Unknown LLSD element 0x" + Integer.toHexString(readByte));
                }
            }
        }

        @JvmStatic
        public final void parseXML(InputStream inputStream, String str, LLSDContentHandler lLSDContentHandler) throws LLSDXMLException {
            Intrinsics.checkNotNullParameter(inputStream, "inputStream");
            Intrinsics.checkNotNullParameter(lLSDContentHandler, "lLSDContentHandler");
            try {
                XmlPullParser newPullParser = XmlPullParserFactory.newInstance().newPullParser();
                newPullParser.setInput(inputStream, str);
                newPullParser.nextTag();
                newPullParser.require(2, null, "llsd");
                newPullParser.nextTag();
                Intrinsics.checkNotNull(newPullParser);
                parseXMLNode(null, newPullParser, lLSDContentHandler, 0);
                newPullParser.require(3, null, "llsd");
            } catch (LLSDValueTypeException e) {
                e.printStackTrace();
                LLSDXMLException lLSDXMLException = new LLSDXMLException("Malformed XML");
                lLSDXMLException.initCause(e);
                throw lLSDXMLException;
            } catch (IOException e2) {
                throw new LLSDXMLException("Input stream error");
            } catch (InterruptedException e3) {
                e3.printStackTrace();
                LLSDXMLException lLSDXMLException2 = new LLSDXMLException("Interrupted");
                lLSDXMLException2.initCause(e3);
                throw lLSDXMLException2;
            } catch (XmlPullParserException e4) {
                Debug.Log("XmlPullParserException: " + e4.getMessage());
                e4.printStackTrace();
                LLSDXMLException lLSDXMLException3 = new LLSDXMLException("Malformed XML");
                lLSDXMLException3.initCause(e4);
                throw lLSDXMLException3;
            }
        }

        private final void parseXMLNode(String str, XmlPullParser xmlPullParser, LLSDContentHandler lLSDContentHandlerIn, int depth) throws XmlPullParserException, InterruptedException, IOException, LLSDValueTypeException, LLSDXMLException {
            if (depth > 64) {
                throw new LLSDXMLException("LLSD nesting too deep");
            }
            LLSDContentHandler lLSDContentHandler = lLSDContentHandlerIn;
            String name = xmlPullParser.getName();
            LLSDNodeType.Companion companion = LLSDNodeType.INSTANCE;
            Intrinsics.checkNotNull(name);
            LLSDNodeType byTag = companion.byTag(name);
            if (byTag == null) {
                throw new LLSDXMLException("Unknown tag: " + name);
            }
            switch (WhenMappings.$EnumSwitchMapping$1[byTag.ordinal()]) {
                case 1:
                    LLSDContentHandler onArrayBegin = lLSDContentHandler.onArrayBegin(str);
                    xmlPullParser.nextTag();
                    if (onArrayBegin != null) {
                        lLSDContentHandler = onArrayBegin;
                    }
                    while (xmlPullParser.getEventType() != 3) {
                        parseXMLNode(null, xmlPullParser, lLSDContentHandler, depth + 1);
                    }
                    lLSDContentHandler.onArrayEnd(str);
                    xmlPullParser.nextTag();
                    return;
                case 2:
                    String strNextText = xmlPullParser.nextText();
                    Intrinsics.checkNotNullExpressionValue(strNextText, "nextText(...)");
                    lLSDContentHandler.onPrimitiveValue(str, new LLSDBinary(strNextText));
                    xmlPullParser.nextTag();
                    return;
                case 3:
                    String strNextText2 = xmlPullParser.nextText();
                    Intrinsics.checkNotNullExpressionValue(strNextText2, "nextText(...)");
                    lLSDContentHandler.onPrimitiveValue(str, new LLSDBoolean(strNextText2));
                    xmlPullParser.nextTag();
                    return;
                case 4:
                    String strNextText3 = xmlPullParser.nextText();
                    Intrinsics.checkNotNullExpressionValue(strNextText3, "nextText(...)");
                    lLSDContentHandler.onPrimitiveValue(str, new LLSDDate(strNextText3));
                    xmlPullParser.nextTag();
                    return;
                case 5:
                    String strNextText4 = xmlPullParser.nextText();
                    Intrinsics.checkNotNullExpressionValue(strNextText4, "nextText(...)");
                    lLSDContentHandler.onPrimitiveValue(str, new LLSDDouble(strNextText4));
                    xmlPullParser.nextTag();
                    return;
                case 6:
                    String strNextText5 = xmlPullParser.nextText();
                    Intrinsics.checkNotNullExpressionValue(strNextText5, "nextText(...)");
                    lLSDContentHandler.onPrimitiveValue(str, new LLSDInt(strNextText5));
                    xmlPullParser.nextTag();
                    return;
                case 7:
                    throw new LLSDXMLException("Unexpected tag: " + name);
                case 8:
                    LLSDContentHandler onMapBegin = lLSDContentHandler.onMapBegin(str);
                    xmlPullParser.nextTag();
                    if (onMapBegin != null) {
                        lLSDContentHandler = onMapBegin;
                    }
                    while (xmlPullParser.getEventType() != 3) {
                        String name2 = xmlPullParser.getName();
                        if (!StringsKt.equals(name2, "key", true)) {
                            throw new LLSDXMLException("Unexpected tag: " + name2);
                        }
                        String nextText = xmlPullParser.nextText();
                        xmlPullParser.nextTag();
                        parseXMLNode(nextText, xmlPullParser, lLSDContentHandler, depth + 1);
                    }
                    lLSDContentHandler.onMapEnd(str);
                    xmlPullParser.nextTag();
                    return;
                case 9:
                    throw new LLSDXMLException("Unexpected tag: " + name);
                case 10:
                    String strNextText6 = xmlPullParser.nextText();
                    Intrinsics.checkNotNullExpressionValue(strNextText6, "nextText(...)");
                    lLSDContentHandler.onPrimitiveValue(str, new LLSDString(strNextText6));
                    xmlPullParser.nextTag();
                    return;
                case 11:
                    String strNextText7 = xmlPullParser.nextText();
                    Intrinsics.checkNotNullExpressionValue(strNextText7, "nextText(...)");
                    lLSDContentHandler.onPrimitiveValue(str, new LLSDURI(strNextText7));
                    xmlPullParser.nextTag();
                    return;
                case 12:
                    String strNextText8 = xmlPullParser.nextText();
                    Intrinsics.checkNotNullExpressionValue(strNextText8, "nextText(...)");
                    lLSDContentHandler.onPrimitiveValue(str, new LLSDUUID(strNextText8));
                    xmlPullParser.nextTag();
                    return;
                case 13:
                    lLSDContentHandler.onPrimitiveValue(str, new LLSDUndefined());
                    xmlPullParser.nextTag();
                    return;
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }
    }
}
