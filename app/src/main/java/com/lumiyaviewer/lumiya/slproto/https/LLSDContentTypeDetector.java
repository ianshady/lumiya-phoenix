package com.lumiyaviewer.lumiya.slproto.https;

import kotlin.text.KtTextDefaults;

import com.lumiyaviewer.lumiya.Debug;
import java.io.BufferedInputStream;
import java.io.IOException;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: LLSDContentTypeDetector.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001:\u0001\u000bB\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001a\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/https/LLSDContentTypeDetector;", "", "()V", "UTF8_BOM", "", "DetectContentType", "Lcom/lumiyaviewer/lumiya/slproto/https/LLSDContentTypeDetector$LLSDContentType;", "stream", "Ljava/io/BufferedInputStream;", "contentType", "", "LLSDContentType", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LLSDContentTypeDetector {
    public static final LLSDContentTypeDetector INSTANCE = new LLSDContentTypeDetector();
    private static final byte[] UTF8_BOM = {-17, -69, -65};

    private LLSDContentTypeDetector() {
    }

    /* JADX INFO: compiled from: LLSDContentTypeDetector.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\b\u0005\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0011\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00000\u0004¢\u0006\u0002\u0010\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\b¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/https/LLSDContentTypeDetector$LLSDContentType;", "", "(Ljava/lang/String;I)V", "valuesCustom", "", "()[Lcom/lumiyaviewer/lumiya/slproto/https/LLSDContentTypeDetector$LLSDContentType;", "llsdXML", "llsdBinary", "llsdNotation", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum LLSDContentType {
        llsdXML,
        llsdBinary,
        llsdNotation;

        private static final /* synthetic */ LLSDContentType[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<LLSDContentType> getEntries() {
            return $ENTRIES;
        }

        public final LLSDContentType[] valuesCustom() {
            return values();
        }
    }

    @JvmStatic
    public static final LLSDContentType DetectContentType(BufferedInputStream stream, String contentType) throws IOException {
        boolean isNotation;
        Intrinsics.checkNotNullParameter(stream, "stream");
        stream.mark(64);
        byte[] buf = new byte[32];
        int bytesRead = stream.read(buf, 0, buf.length);
        if (bytesRead < 0) {
            bytesRead = 0;
        }
        int skipBytes = 0;
        if (bytesRead >= UTF8_BOM.length) {
            boolean hasBom = true;
            int length = UTF8_BOM.length;
            for (int i = 0; i < length; i++) {
                if (buf[i] != UTF8_BOM[i]) {
                    hasBom = false;
                    break;
                }
            }
            if (hasBom) {
                skipBytes = UTF8_BOM.length;
            }
        }
        String firstString = new String(buf, skipBytes, bytesRead - skipBytes, Charsets.UTF_8);
        stream.reset();
        stream.skip(skipBytes);
        boolean isXml = false;
        boolean isBinary = false;
        if (KtTextDefaults.startsWith$default(firstString, "<llsd>", false, 2, (Object) null) || KtTextDefaults.startsWith$default(firstString, "<?xml", false, 2, (Object) null)) {
            isXml = true;
            isNotation = false;
        } else if (KtTextDefaults.startsWith$default(firstString, "<?llsd/notation", false, 2, (Object) null) || KtTextDefaults.startsWith$default(firstString, "<? llsd/notation", false, 2, (Object) null) || KtTextDefaults.startsWith$default(firstString, "!", false, 2, (Object) null) || KtTextDefaults.startsWith$default(firstString, "[", false, 2, (Object) null) || KtTextDefaults.startsWith$default(firstString, "{", false, 2, (Object) null)) {
            isNotation = true;
        } else if (KtTextDefaults.startsWith$default(firstString, "<? LLSD/Binary ?>", false, 2, (Object) null) || KtTextDefaults.startsWith$default(firstString, "<?llsd/binary", false, 2, (Object) null)) {
            isBinary = true;
            isNotation = false;
        } else {
            isNotation = false;
        }
        Debug.Printf("LLSD: contentType '%s', detected binary %s, xml %s, notation %s, skipBytes %d, firstString '%s'", contentType, isBinary ? "true" : "false", isXml ? "true" : "false", isNotation ? "true" : "false", Integer.valueOf(skipBytes), firstString);
        if (!isBinary && !isXml && !isNotation && contentType != null) {
            if (StringsKt.equals(contentType, "application/llsd+binary", true)) {
                isBinary = true;
            } else if (StringsKt.equals(contentType, "application/llsd+notation", true)) {
                isNotation = true;
            }
        }
        if (isNotation) {
            Debug.Printf("LLSD: using notation parser", new Object[0]);
            return LLSDContentType.llsdNotation;
        }
        if (isBinary) {
            Debug.Printf("LLSD: using binary parser", new Object[0]);
            return LLSDContentType.llsdBinary;
        }
        Debug.Printf("LLSD: using XML parser", new Object[0]);
        return LLSDContentType.llsdXML;
    }
}
