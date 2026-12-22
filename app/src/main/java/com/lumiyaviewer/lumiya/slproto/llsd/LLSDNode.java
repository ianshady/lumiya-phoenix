package com.lumiyaviewer.lumiya.slproto.llsd;

import kotlin.text.KtTextDefaults;

import kotlin.text.KtTextDefaults;

import android.util.Base64;
import android.util.Xml;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.exifinterface.media.ExifInterface;
import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.https.LLSDContentTypeDetector;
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
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.io.StringWriter;
import java.net.URI;
import java.util.Date;
import java.util.HashMap;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.CharsKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;
import org.xmlpull.v1.XmlSerializer;

/* JADX INFO: compiled from: LLSDNode.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000j\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0010\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\b&\u0018\u0000 32\u00020\u0001:\u00013B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0016J\b\u0010\u0005\u001a\u00020\u0006H\u0016J\b\u0010\u0007\u001a\u00020\bH\u0016J\b\u0010\t\u001a\u00020\nH\u0016J\b\u0010\u000b\u001a\u00020\fH\u0016J\b\u0010\r\u001a\u00020\u000eH\u0016J\b\u0010\u000f\u001a\u00020\u0010H\u0016J\b\u0010\u0011\u001a\u00020\u0012H\u0016J\b\u0010\u0013\u001a\u00020\u0014H\u0016J\u0010\u0010\u0015\u001a\u00020\u00002\u0006\u0010\u0016\u001a\u00020\fH\u0016J\u0010\u0010\u0017\u001a\u00020\u00002\u0006\u0010\u0018\u001a\u00020\u0010H\u0016J\b\u0010\u0019\u001a\u00020\fH\u0016J\u0006\u0010\u001a\u001a\u00020\u0006J\u0006\u0010\u001b\u001a\u00020\u0006J\u0006\u0010\u001c\u001a\u00020\u0006J\u0006\u0010\u001d\u001a\u00020\u0006J\u0006\u0010\u001e\u001a\u00020\u0006J\u0006\u0010\u001f\u001a\u00020\u0006J\u0006\u0010 \u001a\u00020\u0006J\u0006\u0010!\u001a\u00020\u0006J\u0006\u0010\"\u001a\u00020\u0006J\u0010\u0010#\u001a\u00020\u00062\u0006\u0010\u0018\u001a\u00020\u0010H\u0016J\u0006\u0010$\u001a\u00020\u0010J\u0016\u0010$\u001a\u00020%2\u0006\u0010&\u001a\u00020'2\u0006\u0010\u0018\u001a\u00020\u0010J\u0010\u0010(\u001a\u00020%2\u0006\u0010)\u001a\u00020*H&J#\u0010+\u001a\u0002H,\"\u0004\b\u0000\u0010,2\u000e\u0010-\u001a\n\u0012\u0006\b\u0001\u0012\u0002H,0.H\u0016¢\u0006\u0002\u0010/J\u0010\u00100\u001a\u00020%2\u0006\u00101\u001a\u000202H&¨\u00064"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "", "()V", "asBinary", "", "asBoolean", "", "asDate", "Ljava/util/Date;", "asDouble", "", "asInt", "", "asLong", "", "asString", "", "asURI", "Ljava/net/URI;", "asUUID", "Ljava/util/UUID;", "byIndex", "i", "byKey", "str", "getCount", "isBinary", "isBoolean", "isDate", "isDouble", "isInt", "isLong", "isString", "isURI", "isUUID", "keyExists", "serializeToXML", "", "outputStream", "Ljava/io/OutputStream;", "toBinary", "dataOutputStream", "Ljava/io/DataOutputStream;", "toObject", ExifInterface.GPS_DIRECTION_TRUE, "cls", "Ljava/lang/Class;", "(Ljava/lang/Class;)Ljava/lang/Object;", "toXML", "xmlSerializer", "Lorg/xmlpull/v1/XmlSerializer;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class LLSDNode {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final LLSDNode fromAny(InputStream inputStream, String str) {
        return INSTANCE.fromAny(inputStream, str);
    }

    @JvmStatic
    public static final LLSDNode fromBinary(DataInputStream dataInputStream) {
        return INSTANCE.fromBinary(dataInputStream);
    }

    @JvmStatic
    public static final LLSDNode fromBinaryFile(File file) {
        return INSTANCE.fromBinaryFile(file);
    }

    @JvmStatic
    public static final LLSDNode fromNotation(InputStream inputStream) {
        return INSTANCE.fromNotation(inputStream);
    }

    @JvmStatic
    public static final LLSDNode fromNotation(String str) {
        return INSTANCE.fromNotation(str);
    }

    @JvmStatic
    public static final LLSDNode parseXML(InputStream inputStream, String str) {
        return INSTANCE.parseXML(inputStream, str);
    }

    public abstract void toBinary(DataOutputStream dataOutputStream) throws IOException;

    public abstract void toXML(XmlSerializer xmlSerializer) throws IOException;

    /* JADX INFO: renamed from: asBinary */
    public byte[] asBinary() throws LLSDValueTypeException {
        throw new LLSDValueTypeException("binary", this);
    }

    /* JADX INFO: renamed from: asBoolean */
    public boolean asBoolean() throws LLSDValueTypeException {
        throw new LLSDValueTypeException(TypedValues.Custom.S_BOOLEAN, this);
    }

    /* JADX INFO: renamed from: asDate */
    public Date asDate() throws LLSDValueTypeException {
        throw new LLSDValueTypeException("date", this);
    }

    /* JADX INFO: renamed from: asDouble */
    public double asDouble() throws LLSDValueTypeException {
        throw new LLSDValueTypeException("real", this);
    }

    /* JADX INFO: renamed from: asInt */
    public int asInt() throws LLSDValueTypeException {
        throw new LLSDValueTypeException(TypedValues.Custom.S_INT, this);
    }

    /* JADX INFO: renamed from: asLong */
    public long asLong() throws LLSDValueTypeException {
        throw new LLSDValueTypeException("long", this);
    }

    /* JADX INFO: renamed from: asString */
    public String asString() throws LLSDValueTypeException {
        throw new LLSDValueTypeException(TypedValues.Custom.S_STRING, this);
    }

    /* JADX INFO: renamed from: asURI */
    public URI asURI() throws LLSDValueTypeException {
        throw new LLSDValueTypeException("uri", this);
    }

    public UUID asUUID() throws LLSDValueTypeException {
        throw new LLSDValueTypeException("uuid", this);
    }

    public LLSDNode byIndex(int i) throws LLSDValueTypeException {
        throw new LLSDValueTypeException("array", this);
    }

    public LLSDNode byKey(String str) throws LLSDValueTypeException {
        Intrinsics.checkNotNullParameter(str, "str");
        throw new LLSDValueTypeException("map", this);
    }

    public int getCount() throws LLSDValueTypeException {
        throw new LLSDValueTypeException("array", this);
    }

    public final boolean isBinary() {
        return this instanceof LLSDBinary;
    }

    public final boolean isBoolean() {
        return this instanceof LLSDBoolean;
    }

    public final boolean isDate() {
        return this instanceof LLSDDate;
    }

    public final boolean isDouble() {
        return this instanceof LLSDDouble;
    }

    public final boolean isInt() {
        return this instanceof LLSDInt;
    }

    public final boolean isLong() {
        return (this instanceof LLSDInt) || (this instanceof LLSDLong);
    }

    public final boolean isString() {
        return this instanceof LLSDString;
    }

    public final boolean isURI() {
        return this instanceof LLSDURI;
    }

    public final boolean isUUID() {
        return this instanceof LLSDUUID;
    }

    public boolean keyExists(String str) throws LLSDValueTypeException {
        Intrinsics.checkNotNullParameter(str, "str");
        throw new LLSDValueTypeException("map", this);
    }

    public final String serializeToXML() throws IOException {
        XmlSerializer newSerializer = Xml.newSerializer();
        Intrinsics.checkNotNullExpressionValue(newSerializer, "newSerializer(...)");
        StringWriter stringWriter = new StringWriter();
        newSerializer.setOutput(stringWriter);
        newSerializer.startTag("", "llsd");
        toXML(newSerializer);
        newSerializer.endTag("", "llsd");
        newSerializer.endDocument();
        String string = stringWriter.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        return string;
    }

    public final void serializeToXML(OutputStream outputStream, String str) throws IOException {
        Intrinsics.checkNotNullParameter(outputStream, "outputStream");
        Intrinsics.checkNotNullParameter(str, "str");
        XmlSerializer newSerializer = Xml.newSerializer();
        Intrinsics.checkNotNullExpressionValue(newSerializer, "newSerializer(...)");
        newSerializer.setOutput(outputStream, str);
        newSerializer.startTag("", "llsd");
        toXML(newSerializer);
        newSerializer.endTag("", "llsd");
        newSerializer.endDocument();
    }

    public <T> T toObject(Class<? extends T> cls) throws LLSDException {
        Intrinsics.checkNotNullParameter(cls, "cls");
        throw new LLSDException("Cannot deserialize " + getClass().getName());
    }

    /* JADX INFO: compiled from: LLSDNode.kt */
    @Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0086\u0003\u0018\u00002\u00020\u0001:\u0001\u0013B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0007J\u0010\u0010\t\u001a\u00020\u00042\u0006\u0010\n\u001a\u00020\u000bH\u0007J\u0010\u0010\f\u001a\u00020\u00042\u0006\u0010\r\u001a\u00020\u000eH\u0007J\u0010\u0010\u000f\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007J\u0010\u0010\u000f\u001a\u00020\u00042\u0006\u0010\u0010\u001a\u00020\bH\u0007J\u0010\u0010\u0011\u001a\u00020\u00042\u0006\u0010\n\u001a\u00020\u000bH\u0002J\u001a\u0010\u0012\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\bH\u0007¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode$Companion;", "", "()V", "fromAny", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "inputStream", "Ljava/io/InputStream;", "str", "", "fromBinary", "dataInputStream", "Ljava/io/DataInputStream;", "fromBinaryFile", "file", "Ljava/io/File;", "fromNotation", "rawText", "parseArrayBody", "parseXML", "NotationParser", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {

        /* JADX INFO: compiled from: LLSDNode.kt */
        @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
        public /* synthetic */ class WhenMappings {
            public static final /* synthetic */ int[] $EnumSwitchMapping$0;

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
                try {
                    iArr[LLSDContentTypeDetector.LLSDContentType.llsdNotation.ordinal()] = 3;
                } catch (NoSuchFieldError e3) {
                }
                $EnumSwitchMapping$0 = iArr;
            }
        }

        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final LLSDNode fromAny(InputStream inputStream, String str) throws LLSDXMLException {
            Intrinsics.checkNotNullParameter(inputStream, "inputStream");
            Intrinsics.checkNotNullParameter(str, "str");
            try {
                BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream, 65536);
                switch (WhenMappings.$EnumSwitchMapping$0[LLSDContentTypeDetector.DetectContentType(bufferedInputStream, str).ordinal()]) {
                    case 1:
                        return fromBinary(new DataInputStream(bufferedInputStream));
                    case 2:
                        return parseXML(bufferedInputStream, "UTF-8");
                    case 3:
                        return fromNotation(bufferedInputStream);
                    default:
                        throw new NoWhenBranchMatchedException();
                }
            } catch (IOException e) {
                LLSDXMLException lLSDXMLException = new LLSDXMLException("I/O error");
                lLSDXMLException.initCause(e);
                throw lLSDXMLException;
            }
        }

        @JvmStatic
        public final LLSDNode fromNotation(InputStream inputStream) {
            Intrinsics.checkNotNullParameter(inputStream, "inputStream");
            Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
            String text = TextStreamsKt.readText(inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192));
            return fromNotation(text);
        }

        @JvmStatic
        public final LLSDNode fromNotation(String rawText) {
            int nl;
            Intrinsics.checkNotNullParameter(rawText, "rawText");
            String text = rawText;
            if ((KtTextDefaults.startsWith$default(text, "<?llsd/notation?>", false, 2, (Object) null) || KtTextDefaults.startsWith$default(text, "<? llsd/notation ?>", false, 2, (Object) null)) && (nl = KtTextDefaults.indexOf$default((CharSequence) text, '\n', 0, false, 6, (Object) null)) >= 0) {
                String strSubstring = text.substring(nl + 1);
                Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                text = strSubstring;
            }
            return new NotationParser(text).parse();
        }

        /* JADX INFO: compiled from: LLSDNode.kt */
        @Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\f\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\n\n\u0002\u0010\u0002\n\u0000\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\u0007\u001a\u00020\bH\u0002J\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\u0003H\u0002J\u0006\u0010\f\u001a\u00020\rJ\b\u0010\u000e\u001a\u00020\rH\u0002J\b\u0010\u000f\u001a\u00020\rH\u0002J\u0010\u0010\u0010\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0002J\b\u0010\u0013\u001a\u00020\u0003H\u0002J\b\u0010\u0014\u001a\u00020\rH\u0002J\b\u0010\u0015\u001a\u00020\u0003H\u0002J\b\u0010\u0016\u001a\u00020\u0003H\u0002J\b\u0010\u0017\u001a\u00020\u0003H\u0002J\b\u0010\u0018\u001a\u00020\rH\u0002J\b\u0010\u0019\u001a\u00020\u0003H\u0002J\u0006\u0010\u001a\u001a\u00020\rJ\b\u0010\u001b\u001a\u00020\bH\u0002J\b\u0010\u001c\u001a\u00020\u001dH\u0002R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode$Companion$NotationParser;", "", "text", "", "(Ljava/lang/String;)V", "pos", "", "consume", "", "hexDecode", "", "hex", "parse", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "parseArray", "parseBinaryNotation", "parseBoolWord", VrSettingsProviderContract.SETTING_VALUE_KEY, "", "parseDoubleQuoted", "parseMap", "parseNumberWord", "parseQuotedAfterTag", "parseSingleQuoted", "parseSizedString", "parseUuidLiteral", "parseValue", "peek", "skipWs", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        private static final class NotationParser {
            private int pos;
            private int depth996;
            private final String text;

            public NotationParser(String text) {
                Intrinsics.checkNotNullParameter(text, "text");
                this.text = text;
            }

            public final LLSDNode parse() {
                skipWs();
                return parseValue();
            }

            private final void skipWs() {
                while (this.pos < this.text.length() && CharsKt.isWhitespace(this.text.charAt(this.pos))) {
                    this.pos++;
                }
            }

            private final char peek() {
                if (this.pos < this.text.length()) {
                    return this.text.charAt(this.pos);
                }
                return (char) 0;
            }

            private final char consume() {
                String str = this.text;
                int i = this.pos;
                this.pos = i + 1;
                return str.charAt(i);
            }

            public final LLSDNode parseValue() {
                skipWs();
                char c = peek();
                if (c == '!') {
                    consume();
                    return new LLSDUndefined();
                }
                if (c == 'T' || c == 't') {
                    return parseBoolWord(true);
                }
                if (c == 'F' || c == 'f') {
                    return parseBoolWord(false);
                }
                if (c == '1') {
                    consume();
                    return new LLSDBoolean(true);
                }
                if (c == '0') {
                    consume();
                    return new LLSDBoolean(false);
                }
                if (c == 'i') {
                    if (KtTextDefaults.startsWith$default(this.text, "i64", this.pos, false, 4, (Object) null)) {
                        this.pos += 3;
                        Long longOrNull = StringsKt.toLongOrNull(parseNumberWord());
                        return new LLSDLong(longOrNull != null ? longOrNull.longValue() : 0L);
                    }
                    consume();
                    Integer intOrNull = StringsKt.toIntOrNull(parseNumberWord());
                    return new LLSDInt(intOrNull != null ? intOrNull.intValue() : 0);
                }
                if (c == 'r') {
                    consume();
                    Double doubleOrNull = StringsKt.toDoubleOrNull(parseNumberWord());
                    return new LLSDDouble(doubleOrNull != null ? doubleOrNull.doubleValue() : 0.0d);
                }
                if (c == 'u') {
                    consume();
                    return new LLSDUUID(parseUuidLiteral());
                }
                if (c == 'd') {
                    consume();
                    return new LLSDDate(parseQuotedAfterTag());
                }
                if (c == 'l') {
                    consume();
                    return new LLSDURI(parseQuotedAfterTag());
                }
                if (c == 'b') {
                    return parseBinaryNotation();
                }
                if (c == 's') {
                    return parseSizedString();
                }
                if (c == '\'') {
                    return new LLSDString(parseSingleQuoted());
                }
                if (c == '\"') {
                    return new LLSDString(parseDoubleQuoted());
                }
                if (c == '{') {
                    return parseMap();
                }
                if (c == '[') {
                    return parseArray();
                }
                if (c != 0) {
                    consume();
                }
                return new LLSDUndefined();
            }

            private final LLSDNode parseBoolWord(boolean value) {
                String word = value ? "true" : "false";
                if (StringsKt.regionMatches(this.text, this.pos, word, 0, word.length(), true)) {
                    this.pos += word.length();
                } else {
                    consume();
                }
                return new LLSDBoolean(value);
            }

            private final String parseNumberWord() {
                int start = this.pos;
                while (this.pos < this.text.length()) {
                    char c = this.text.charAt(this.pos);
                    if (CharsKt.isWhitespace(c) || KtTextDefaults.contains$default((CharSequence) ",}]", c, false, 2, (Object) null)) {
                        break;
                    }
                    this.pos++;
                }
                String strSubstring = this.text.substring(start, this.pos);
                Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                return strSubstring;
            }

            private final String parseUuidLiteral() {
                int start = this.pos;
                int end = RangesKt.coerceAtMost(start + 36, this.text.length());
                this.pos = end;
                String strSubstring = this.text.substring(start, end);
                Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                return strSubstring;
            }

            private final String parseQuotedAfterTag() {
                skipWs();
                char cPeek = peek();
                if (cPeek == '\"') {
                    return parseDoubleQuoted();
                }
                return cPeek == '\'' ? parseSingleQuoted() : "";
            }

            private final String parseDoubleQuoted() {
                char c;
                consume();
                StringBuilder sb = new StringBuilder();
                while (this.pos < this.text.length() && (c = consume()) != '\"') {
                    if (c == '\\' && this.pos < this.text.length()) {
                        char esc = consume();
                        if (esc == 'a') {
                            sb.append((char) 7);
                        } else if (esc == 'b') {
                            sb.append('\b');
                        } else if (esc == 'f') {
                            sb.append('\f');
                        } else if (esc == 'n') {
                            sb.append('\n');
                        } else if (esc == 'r') {
                            sb.append('\r');
                        } else if (esc == 't') {
                            sb.append('\t');
                        } else if (esc == 'v') {
                            sb.append((char) 11);
                        } else {
                            sb.append(esc);
                        }
                    } else {
                        sb.append(c);
                    }
                }
                String string = sb.toString();
                Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
                return string;
            }

            private final String parseSingleQuoted() {
                char c;
                consume();
                StringBuilder sb = new StringBuilder();
                while (this.pos < this.text.length() && (c = consume()) != '\'') {
                    if (c == '\\' && this.pos < this.text.length()) {
                        char esc = consume();
                        if (esc == 'a') {
                            sb.append((char) 7);
                        } else if (esc == 'b') {
                            sb.append('\b');
                        } else if (esc == 'f') {
                            sb.append('\f');
                        } else if (esc == 'n') {
                            sb.append('\n');
                        } else if (esc == 'r') {
                            sb.append('\r');
                        } else if (esc == 't') {
                            sb.append('\t');
                        } else if (esc == 'v') {
                            sb.append((char) 11);
                        } else {
                            sb.append(esc);
                        }
                    } else {
                        sb.append(c);
                    }
                }
                String string = sb.toString();
                Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
                return string;
            }

            private final LLSDNode parseSizedString() {
                consume();
                skipWs();
                if (peek() == '(') {
                    consume();
                    StringBuilder lenStr = new StringBuilder();
                    while (this.pos < this.text.length() && Character.isDigit(peek())) {
                        lenStr.append(consume());
                    }
                    if (peek() == ')') {
                        consume();
                    }
                    String string = lenStr.toString();
                    Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
                    Integer intOrNull = StringsKt.toIntOrNull(string);
                    int len = intOrNull != null ? intOrNull.intValue() : 0;
                    skipWs();
                    char quote = consume();
                    int start = this.pos;
                    this.pos = RangesKt.coerceAtMost(start + len, this.text.length());
                    String str = this.text.substring(start, this.pos);
                    Intrinsics.checkNotNullExpressionValue(str, "substring(...)");
                    if (this.pos < this.text.length() && peek() == quote) {
                        consume();
                    }
                    return new LLSDString(str);
                }
                return new LLSDString(parseQuotedAfterTag());
            }

            private final LLSDNode parseBinaryNotation() {
                char c;
                byte[] bytes;
                consume();
                if (KtTextDefaults.startsWith$default(this.text, "64", this.pos, false, 4, (Object) null)) {
                    this.pos += 2;
                    String str = parseQuotedAfterTag();
                    try {
                        bytes = Base64.decode(str, 0);
                    } catch (Exception e) {
                        bytes = new byte[0];
                    }
                    Intrinsics.checkNotNull(bytes);
                    return new LLSDBinary(bytes);
                }
                if (KtTextDefaults.startsWith$default(this.text, "16", this.pos, false, 4, (Object) null)) {
                    this.pos += 2;
                    String str2 = parseQuotedAfterTag();
                    return new LLSDBinary(hexDecode(str2));
                }
                skipWs();
                if (peek() == '(') {
                    consume();
                    StringBuilder lenStr = new StringBuilder();
                    while (this.pos < this.text.length() && Character.isDigit(peek())) {
                        lenStr.append(consume());
                    }
                    if (peek() == ')') {
                        consume();
                    }
                    String string = lenStr.toString();
                    Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
                    Integer intOrNull = StringsKt.toIntOrNull(string);
                    int len = intOrNull != null ? intOrNull.intValue() : 0;
                    skipWs();
                    char quote = consume();
                    byte[] bytes2 = new byte[len];
                    for (int count = 0; this.pos < this.text.length() && count < len && (c = consume()) != quote; count++) {
                        bytes2[count] = (byte) c;
                    }
                    return new LLSDBinary(bytes2);
                }
                return new LLSDBinary(new byte[0]);
            }

            private final byte[] hexDecode(String hex) {
                String clean = KtTextDefaults.replace$default(hex, " ", "", false, 4, (Object) null);
                int len = clean.length() / 2;
                byte[] bytes = new byte[len];
                for (int i = 0; i < len; i++) {
                    String strSubstring = clean.substring(i * 2, (i * 2) + 2);
                    Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                    bytes[i] = (byte) Integer.parseInt(strSubstring, CharsKt.checkRadix(16));
                }
                return bytes;
            }

            private final LLSDNode parseMap() {
                if (++this.depth996 > 64) {
                    throw new IllegalStateException(
                            "LLSD notation nesting too deep");
                }
                try {
                consume();
                HashMap map = new HashMap();
                skipWs();
                while (this.pos < this.text.length() && peek() != '}') {
                    String quotedAfterTag = parseQuotedAfterTag();
                    if (quotedAfterTag.length() == 0) {
                        quotedAfterTag = parseNumberWord();
                    }
                    String key = quotedAfterTag;
                    skipWs();
                    if (peek() == ':' || peek() == '=') {
                        consume();
                    }
                    skipWs();
                    map.put(key, parseValue());
                    skipWs();
                    if (peek() == ',') {
                        consume();
                    }
                    skipWs();
                }
                if (this.pos < this.text.length() && peek() == '}') {
                    consume();
                }
                return new LLSDMap(map);
                } finally {
                    this.depth996--;
                }
            }

            private final LLSDNode parseArray() {
                if (++this.depth996 > 64) {
                    throw new IllegalStateException(
                            "LLSD notation nesting too deep");
                }
                try {
                consume();
                LLSDArray arr = new LLSDArray();
                skipWs();
                while (this.pos < this.text.length() && peek() != ']') {
                    arr.add(parseValue());
                    skipWs();
                    if (peek() == ',') {
                        consume();
                    }
                    skipWs();
                }
                if (this.pos < this.text.length() && peek() == ']') {
                    consume();
                }
                return arr;
                } finally {
                    this.depth996--;
                }
            }
        }

        /* BUILD 9.96: binary LLSD bounds -- depth cap,
         * length/count validation (negative or huge
         * lengths allocated blindly before). */
        private static int readBoundedLength996(
                DataInputStream in, int max)
                throws IOException, LLSDXMLException {
            int len = in.readInt();
            if (len < 0 || len > max) {
                throw new LLSDXMLException(
                        "LLSD length out of bounds: " + len);
            }
            return len;
        }

        private final LLSDNode parseArrayBody(DataInputStream dataInputStream, int depth) throws IOException, LLSDXMLException {
            int readInt = readBoundedLength996(dataInputStream, 4000000);
            LLSDArray llsdArray = new LLSDArray();
            for (int i = 0; i < readInt; i++) {
                llsdArray.add(fromBinaryDepth996(dataInputStream, depth + 1));
            }
            if (dataInputStream.readByte() != 93) {
                throw new LLSDXMLException("Array terminator expected");
            }
            return llsdArray;
        }

        @JvmStatic
        public final LLSDNode fromBinary(DataInputStream dataInputStream) throws LLSDXMLException {
            return fromBinaryDepth996(dataInputStream, 0);
        }

        private final LLSDNode fromBinaryDepth996(DataInputStream dataInputStream, int depth) throws LLSDXMLException {
            Intrinsics.checkNotNullParameter(dataInputStream, "dataInputStream");
            if (depth > 64) {
                throw new LLSDXMLException("LLSD nesting too deep");
            }
            while (true) {
                try {
                    byte readByte = dataInputStream.readByte();
                    switch (readByte) {
                        case 10:
                            break;
                        case 33:
                            return new LLSDUndefined();
                        case 48:
                            return new LLSDBoolean(false);
                        case 49:
                            return new LLSDBoolean(true);
                        case 60:
                            while (dataInputStream.readByte() != 62) {
                            }
                            break;
                        case 73:
                            return new LLSDLong(dataInputStream.readLong());
                        case 91:
                            return parseArrayBody(dataInputStream, depth);
                        case 98:
                            byte[] bytes = new byte[readBoundedLength996(dataInputStream, 67108864)];
                            dataInputStream.readFully(bytes);
                            return new LLSDBinary(bytes);
                        case 100:
                            return new LLSDDate(new Date(Math.round(dataInputStream.readDouble() * 1000.0d)));
                        case 105:
                            return new LLSDInt(dataInputStream.readInt());
                        case 108:
                            int readInt2 = readBoundedLength996(dataInputStream, 1048576);
                            if (readInt2 == 0) {
                                return new LLSDURI("");
                            }
                            byte[] bytes2 = new byte[readInt2];
                            dataInputStream.readFully(bytes2);
                            return new LLSDURI(SLMessage.INSTANCE.stringFromVariableUTF(bytes2));
                        case 114:
                            return new LLSDDouble(dataInputStream.readDouble());
                        case 115:
                            int readInt3 = readBoundedLength996(dataInputStream, 16777216);
                            if (readInt3 == 0) {
                                return new LLSDString("");
                            }
                            byte[] bytes3 = new byte[readInt3];
                            dataInputStream.readFully(bytes3);
                            return new LLSDString(SLMessage.INSTANCE.stringFromVariableUTF(bytes3));
                        case 117:
                            return new LLSDUUID(new UUID(dataInputStream.readLong(), dataInputStream.readLong()));
                        case 123:
                            int readInt4 = readBoundedLength996(dataInputStream, 1000000);
                            HashMap hashMap = new HashMap();
                            for (int i = 0; i < readInt4; i++) {
                                int keyTag = dataInputStream.readByte();
                                if (keyTag != 107 && keyTag != 115) {
                                    throw new LLSDXMLException("Map key expected");
                                }
                                byte[] bytes4 = new byte[readBoundedLength996(dataInputStream, 1048576)];
                                dataInputStream.readFully(bytes4);
                                hashMap.put(SLMessage.INSTANCE.stringFromVariableUTF(bytes4), fromBinaryDepth996(dataInputStream, depth + 1));
                            }
                            LLSDMap llsdMap = new LLSDMap(hashMap);
                            if (dataInputStream.readByte() != 125) {
                                throw new LLSDXMLException("Map terminator expected");
                            }
                            return llsdMap;
                        default:
                            throw new LLSDXMLException("Unknown LLSD element 0x" + Integer.toHexString(readByte));
                    }
                } catch (IOException e) {
                    String message = e.getMessage();
                    LLSDXMLException llsdxmlException = new LLSDXMLException(message != null ? message : "");
                    llsdxmlException.initCause(e);
                    throw llsdxmlException;
                }
            }
        }

        @JvmStatic
        public final LLSDNode fromBinaryFile(File file) throws LLSDXMLException {
            Intrinsics.checkNotNullParameter(file, "file");
            try {
                DataInputStream dataInputStream = new DataInputStream(new BufferedInputStream(new FileInputStream(file)));
                try {
                    DataInputStream dataInputStream2 = dataInputStream;
                    LLSDNode lLSDNodeFromBinary = LLSDNode.INSTANCE.fromBinary(dataInputStream2);
                    CloseableKt.closeFinally(dataInputStream, null);
                    return lLSDNodeFromBinary;
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(dataInputStream, th);
                        throw th2;
                    }
                }
            } catch (IOException e) {
                String message = e.getMessage();
                if (message == null) {
                    message = "";
                }
                LLSDXMLException llsdxmlException = new LLSDXMLException(message);
                llsdxmlException.initCause(e);
                throw llsdxmlException;
            }
        }

        @JvmStatic
        public final LLSDNode parseXML(InputStream inputStream, String str) throws LLSDXMLException {
            Intrinsics.checkNotNullParameter(inputStream, "inputStream");
            try {
                XmlPullParser newPullParser = XmlPullParserFactory.newInstance().newPullParser();
                Intrinsics.checkNotNullExpressionValue(newPullParser, "newPullParser(...)");
                newPullParser.setInput(inputStream, str);
                newPullParser.nextTag();
                newPullParser.require(2, null, "llsd");
                newPullParser.nextTag();
                LLSDNode parseNode = LLSDNodeFactory.parseNode(newPullParser);
                newPullParser.nextTag();
                newPullParser.require(3, null, "llsd");
                return parseNode;
            } catch (IOException e) {
                throw new LLSDXMLException("Input stream error");
            } catch (XmlPullParserException e2) {
                Debug.Log("XmlPullParserException: " + e2.getMessage());
                e2.printStackTrace();
                LLSDXMLException llsdxmlException = new LLSDXMLException("Malformed XML");
                llsdxmlException.initCause(e2);
                throw llsdxmlException;
            }
        }
    }
}
