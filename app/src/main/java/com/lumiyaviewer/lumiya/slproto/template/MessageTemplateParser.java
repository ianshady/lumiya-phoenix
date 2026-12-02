package com.lumiyaviewer.lumiya.slproto.template;

import kotlin.text.KtTextDefaults;

import androidx.core.internal.view.SupportMenu;
import androidx.core.view.MotionEventCompat;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.CharsKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: MessageTemplateParser.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u0006H\u0007J\u0010\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u0006H\u0002J\u0010\u0010\u000b\u001a\u00020\u00042\u0006\u0010\f\u001a\u00020\u0006H\u0002J\u0016\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000f0\u000e2\u0006\u0010\u0010\u001a\u00020\u0011H\u0007J\u0016\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u000f0\u000e2\u0006\u0010\u0013\u001a\u00020\u0006H\u0007J\u0016\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00060\u000e2\u0006\u0010\u0013\u001a\u00020\u0006H\u0002¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/template/MessageTemplateParser;", "", "()V", "calculateMessageID", "", "freq", "", "numStr", "parseFieldType", "Lcom/lumiyaviewer/lumiya/slproto/template/FieldType;", "typeStr", "parseNumber", "str", "parseStream", "", "Lcom/lumiyaviewer/lumiya/slproto/template/MessageTemplateSchema;", "inputStream", "Ljava/io/InputStream;", "parseText", "text", "tokenize", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class MessageTemplateParser {
    public static final MessageTemplateParser INSTANCE = new MessageTemplateParser();

    private MessageTemplateParser() {
    }

    @JvmStatic
    public static final List<MessageTemplateSchema> parseStream(InputStream inputStream) {
        Intrinsics.checkNotNullParameter(inputStream, "inputStream");
        InputStreamReader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
        try {
            InputStreamReader it = inputStreamReader;
            String text = TextStreamsKt.readText(it);
            CloseableKt.closeFinally(inputStreamReader, null);
            return parseText(text);
        } catch (Throwable th) {
            try {
                throw th;
            } catch (Throwable th2) {
                CloseableKt.closeFinally(inputStreamReader, th);
                throw th2;
            }
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:49:0x010b  */
    @JvmStatic
    public static final List<MessageTemplateSchema> parseText(String text) {
        BlockRepeatType repeatType;
        String str;
        Integer possibleSize;
        int fieldSize;
        String trust;
        Intrinsics.checkNotNullParameter(text, "text");
        List<String> list = INSTANCE.tokenize(text);
        List schemas = new ArrayList();
        int idx = 0;
        while (idx < list.size()) {
            String token = list.get(idx);
            String str2 = "{";
            if (Intrinsics.areEqual(token, "{")) {
                int idx2 = idx + 1;
                if (idx2 < list.size()) {
                    int idx3 = idx2 + 1;
                    String msgName = list.get(idx2);
                    if (idx3 < list.size()) {
                        int idx4 = idx3 + 1;
                        String freq = list.get(idx3);
                        if (idx4 < list.size()) {
                            int idx5 = idx4 + 1;
                            String numStr = list.get(idx4);
                            if (idx5 < list.size()) {
                                int idx6 = idx5 + 1;
                                String trust2 = list.get(idx5);
                                if (idx6 < list.size()) {
                                    int idx7 = idx6 + 1;
                                    String encoding = list.get(idx6);
                                    boolean isZeroCoded = StringsKt.equals(encoding, "Zerocoded", true);
                                    int msgID = calculateMessageID(freq, numStr);
                                    while (idx7 < list.size() && !Intrinsics.areEqual(list.get(idx7), "{") && !Intrinsics.areEqual(list.get(idx7), "}")) {
                                        idx7++;
                                    }
                                    List blocks = new ArrayList();
                                    while (true) {
                                        if (idx7 < list.size() && Intrinsics.areEqual(list.get(idx7), str2)) {
                                            idx7++;
                                            if (idx7 < list.size()) {
                                                int idx8 = idx7 + 1;
                                                String blockName = list.get(idx7);
                                                if (idx8 < list.size()) {
                                                    int idx9 = idx8 + 1;
                                                    String repeatStr = list.get(idx8);
                                                    String upperCase = repeatStr.toUpperCase(Locale.ROOT);
                                                    Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
                                                    switch (upperCase) {
                                                        case "SINGLE":
                                                            repeatType = BlockRepeatType.SINGLE;
                                                            break;
                                                        case "VARIABLE":
                                                            repeatType = BlockRepeatType.VARIABLE;
                                                            break;
                                                        case "MULTIPLE":
                                                            repeatType = BlockRepeatType.MULTIPLE;
                                                            break;
                                                        default:
                                                            repeatType = BlockRepeatType.SINGLE;
                                                            break;
                                                    }
                                                    int count = 1;
                                                    String token2 = token;
                                                    if (repeatType == BlockRepeatType.MULTIPLE && idx9 < list.size() && !Intrinsics.areEqual(list.get(idx9), str2) && !Intrinsics.areEqual(list.get(idx9), "}")) {
                                                        int idx10 = idx9 + 1;
                                                        Integer intOrNull = StringsKt.toIntOrNull(list.get(idx9));
                                                        count = intOrNull != null ? intOrNull.intValue() : 1;
                                                        idx9 = idx10;
                                                    }
                                                    List fields = new ArrayList();
                                                    while (true) {
                                                        String repeatStr2 = repeatStr;
                                                        if (idx9 >= list.size() || !Intrinsics.areEqual(list.get(idx9), str2)) {
                                                            str = str2;
                                                            break;
                                                        } else {
                                                            idx9++;
                                                            if (idx9 < list.size()) {
                                                                int idx11 = idx9 + 1;
                                                                String fieldName = list.get(idx9);
                                                                str = str2;
                                                                if (idx11 < list.size()) {
                                                                    int idx12 = idx11 + 1;
                                                                    String fieldTypeStr = list.get(idx11);
                                                                    String encoding2 = encoding;
                                                                    FieldType type = INSTANCE.parseFieldType(fieldTypeStr);
                                                                    if ((type == FieldType.VARIABLE || type == FieldType.FIXED) && idx12 < list.size() && !Intrinsics.areEqual(list.get(idx12), "}") && (possibleSize = StringsKt.toIntOrNull(list.get(idx12))) != null) {
                                                                        int fieldSize2 = possibleSize.intValue();
                                                                        idx12++;
                                                                        fieldSize = fieldSize2;
                                                                    } else {
                                                                        fieldSize = 1;
                                                                    }
                                                                    trust = trust2;
                                                                    while (idx12 < list.size() && !Intrinsics.areEqual(list.get(idx12), "}")) {
                                                                        idx12++;
                                                                    }
                                                                    if (idx12 < list.size() && Intrinsics.areEqual(list.get(idx12), "}")) {
                                                                        idx12++;
                                                                    }
                                                                    fields.add(new TemplateFieldSchema(fieldName, type, fieldSize));
                                                                    idx9 = idx12;
                                                                    repeatStr = repeatStr2;
                                                                    str2 = str;
                                                                    encoding = encoding2;
                                                                    trust2 = trust;
                                                                } else {
                                                                    idx9 = idx11;
                                                                }
                                                            } else {
                                                                str = str2;
                                                            }
                                                        }
                                                    }
                                                    if (idx9 < list.size() && Intrinsics.areEqual(list.get(idx9), "}")) {
                                                        idx9++;
                                                    }
                                                    blocks.add(new TemplateBlockSchema(blockName, repeatType, count, fields));
                                                    idx7 = idx9;
                                                    token = token2;
                                                    str2 = str;
                                                    encoding = encoding;
                                                    trust2 = trust2;
                                                } else {
                                                    idx7 = idx8;
                                                }
                                            }
                                        } else {
                                            break;
                                        }
                                    }
                                    if (idx7 < list.size() && Intrinsics.areEqual(list.get(idx7), "}")) {
                                        idx7++;
                                    }
                                    schemas.add(new MessageTemplateSchema(msgName, freq, numStr, msgID, isZeroCoded, blocks));
                                    idx = idx7;
                                }
                            }
                        }
                    }
                }
                return schemas;
            }
            idx++;
        }
        return schemas;
    }

    private final List<String> tokenize(String text) {
        String cleanLine;
        List tokens = new ArrayList();
        for (String line : StringsKt.lines(text)) {
            int commentIdx = KtTextDefaults.indexOf$default((CharSequence) line, "//", 0, false, 6, (Object) null);
            if (commentIdx >= 0) {
                cleanLine = line.substring(0, commentIdx);
                Intrinsics.checkNotNullExpressionValue(cleanLine, "substring(...)");
            } else {
                cleanLine = line;
            }
            int i = 0;
            while (i < cleanLine.length()) {
                char c = cleanLine.charAt(i);
                if (c == '{' || c == '}') {
                    tokens.add(String.valueOf(c));
                    i++;
                } else if (CharsKt.isWhitespace(c)) {
                    i++;
                } else {
                    int start = i;
                    while (i < cleanLine.length() && !CharsKt.isWhitespace(cleanLine.charAt(i)) && cleanLine.charAt(i) != '{' && cleanLine.charAt(i) != '}') {
                        i++;
                    }
                    String strSubstring = cleanLine.substring(start, i);
                    Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                    tokens.add(strSubstring);
                }
            }
        }
        return tokens;
    }

    @JvmStatic
    public static final int calculateMessageID(String freq, String numStr) {
        Intrinsics.checkNotNullParameter(freq, "freq");
        Intrinsics.checkNotNullParameter(numStr, "numStr");
        int parsedNum = INSTANCE.parseNumber(numStr);
        String upperCase = freq.toUpperCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
        switch (upperCase.hashCode()) {
            case -2024701067:
                return !upperCase.equals("MEDIUM") ? parsedNum : (parsedNum & 255) | MotionEventCompat.ACTION_POINTER_INDEX_MASK;
            case 75572:
                return !upperCase.equals("LOW") ? parsedNum : (65535 & parsedNum) | SupportMenu.CATEGORY_MASK;
            case 2217378:
                if (!upperCase.equals("HIGH")) {
                }
                return parsedNum;
            case 66907988:
                if (!upperCase.equals("FIXED")) {
                }
                return parsedNum;
            default:
                return parsedNum;
        }
    }

    private final int parseNumber(String str) {
        String s = StringsKt.trim((CharSequence) str).toString();
        if (StringsKt.startsWith(s, "0x", true)) {
            String strSubstring = s.substring(2);
            Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
            return (int) Long.parseLong(strSubstring, CharsKt.checkRadix(16));
        }
        Long longOrNull = StringsKt.toLongOrNull(s);
        if (longOrNull != null) {
            return (int) longOrNull.longValue();
        }
        Integer intOrNull = StringsKt.toIntOrNull(s);
        if (intOrNull != null) {
            return intOrNull.intValue();
        }
        return 0;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code restructure failed: missing block: B:70:0x00ee, code lost:
    
        if (r0.equals("VARIABLE") == false) goto L91;
     */
    /* JADX WARN: Code restructure failed: missing block: B:73:0x00f8, code lost:
    
        if (r0.equals("VARIABLE2") == false) goto L91;
     */
    /* JADX WARN: Code restructure failed: missing block: B:76:0x0102, code lost:
    
        if (r0.equals("VARIABLE1") == false) goto L91;
     */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final FieldType parseFieldType(String typeStr) {
        String upperCase = typeStr.toUpperCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
        switch (upperCase.hashCode()) {
            case -2129153640:
                if (upperCase.equals("IPADDR")) {
                    return FieldType.IPADDR;
                }
                return FieldType.VARIABLE;
            case -2128695768:
                if (upperCase.equals("IPPORT")) {
                    return FieldType.IPPORT;
                }
                return FieldType.VARIABLE;
            case -2046347973:
                if (upperCase.equals("LLUUID")) {
                    return FieldType.LLUUID;
                }
                return FieldType.VARIABLE;
            case -1590850251:
                break;
            case -1590850250:
                break;
            case -466959748:
                break;
            case 2629:
                if (upperCase.equals("S8")) {
                    return FieldType.S8;
                }
                return FieldType.VARIABLE;
            case 2691:
                if (upperCase.equals("U8")) {
                    return FieldType.U8;
                }
                return FieldType.VARIABLE;
            case 68901:
                if (upperCase.equals("F32")) {
                    return FieldType.F32;
                }
                return FieldType.VARIABLE;
            case 68996:
                if (upperCase.equals("F64")) {
                    return FieldType.F64;
                }
                return FieldType.VARIABLE;
            case 81336:
                if (upperCase.equals("S16")) {
                    return FieldType.S16;
                }
                return FieldType.VARIABLE;
            case 81394:
                if (upperCase.equals("S32")) {
                    return FieldType.S32;
                }
                return FieldType.VARIABLE;
            case 81489:
                if (upperCase.equals("S64")) {
                    return FieldType.S64;
                }
                return FieldType.VARIABLE;
            case 83258:
                if (upperCase.equals("U16")) {
                    return FieldType.U16;
                }
                return FieldType.VARIABLE;
            case 83316:
                if (upperCase.equals("U32")) {
                    return FieldType.U32;
                }
                return FieldType.VARIABLE;
            case 83411:
                if (upperCase.equals("U64")) {
                    return FieldType.U64;
                }
                return FieldType.VARIABLE;
            case 2044650:
                if (upperCase.equals("BOOL")) {
                    return FieldType.BOOL;
                }
                return FieldType.VARIABLE;
            case 66907988:
                if (upperCase.equals("FIXED")) {
                    return FieldType.FIXED;
                }
                return FieldType.VARIABLE;
            case 437787088:
                if (upperCase.equals("LLVECTOR3")) {
                    return FieldType.LLVECTOR3;
                }
                return FieldType.VARIABLE;
            case 437787089:
                if (upperCase.equals("LLVECTOR4")) {
                    return FieldType.LLVECTOR4;
                }
                return FieldType.VARIABLE;
            case 686497908:
                if (upperCase.equals("LLVECTOR3D")) {
                    return FieldType.LLVECTOR3D;
                }
                return FieldType.VARIABLE;
            case 951459998:
                if (upperCase.equals("LLQUATERNION")) {
                    return FieldType.LLQUATERNION;
                }
                return FieldType.VARIABLE;
            default:
                return FieldType.VARIABLE;
        }
        return FieldType.VARIABLE;
    }
}
