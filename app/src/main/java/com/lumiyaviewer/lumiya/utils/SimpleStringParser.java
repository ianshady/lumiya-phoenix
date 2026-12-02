package com.lumiyaviewer.lumiya.utils;

import kotlin.text.KtTextDefaults;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SimpleStringParser.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0002\b\n\n\u0002\u0010\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001:\u0001\u0016B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\u0005J\u0006\u0010\b\u001a\u00020\tJ\u0016\u0010\n\u001a\u00020\u00002\u0006\u0010\u000b\u001a\u00020\u00032\u0006\u0010\f\u001a\u00020\u0003J\u000e\u0010\r\u001a\u00020\u00072\u0006\u0010\f\u001a\u00020\u0003J\u000e\u0010\u000e\u001a\u00020\u00072\u0006\u0010\f\u001a\u00020\u0003J\u000e\u0010\u000f\u001a\u00020\u00032\u0006\u0010\f\u001a\u00020\u0003J\u000e\u0010\u0010\u001a\u00020\u00032\u0006\u0010\u0011\u001a\u00020\u0007J\u000e\u0010\u0012\u001a\u00020\u00032\u0006\u0010\f\u001a\u00020\u0003J\u000e\u0010\u0013\u001a\u00020\u00142\u0006\u0010\f\u001a\u00020\u0003J\u000e\u0010\u0015\u001a\u00020\u00142\u0006\u0010\f\u001a\u00020\u0003R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/SimpleStringParser;", "", TypedValues.Custom.S_STRING, "", "spaceChars", "(Ljava/lang/String;Ljava/lang/String;)V", "curPos", "", "endOfString", "", "expectToken", "expected", "delimiters", "getHexToken", "getIntToken", "getPipeTerminatedString", "getSubstring", "length", "nextToken", "skipAllDelimiters", "", "skipOneDelimiter", "StringParsingException", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SimpleStringParser {
    private int curPos;
    private final String spaceChars;
    private final String string;

    public SimpleStringParser(String string, String spaceChars) {
        Intrinsics.checkNotNullParameter(string, "string");
        Intrinsics.checkNotNullParameter(spaceChars, "spaceChars");
        this.string = string;
        this.spaceChars = spaceChars;
    }

    /* JADX INFO: compiled from: SimpleStringParser.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\u0018\u00002\u00060\u0001j\u0002`\u0002B\r\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/SimpleStringParser$StringParsingException;", "Ljava/lang/Exception;", "Lkotlin/Exception;", "message", "", "(Ljava/lang/String;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class StringParsingException extends Exception {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public StringParsingException(String message) {
            super(message);
            Intrinsics.checkNotNullParameter(message, "message");
        }
    }

    public final boolean endOfString() {
        return this.curPos >= this.string.length();
    }

    public final SimpleStringParser expectToken(String expected, String delimiters) throws StringParsingException {
        Intrinsics.checkNotNullParameter(expected, "expected");
        Intrinsics.checkNotNullParameter(delimiters, "delimiters");
        String token = nextToken(delimiters);
        if (Intrinsics.areEqual(token, expected)) {
            return this;
        }
        throw new StringParsingException("Expected '" + expected + "', got '" + token + '\'');
    }

    public final int getHexToken(String delimiters) throws StringParsingException {
        Intrinsics.checkNotNullParameter(delimiters, "delimiters");
        String token = nextToken(delimiters);
        try {
            return Integer.parseInt(token, 16);
        } catch (NumberFormatException e) {
            StringParsingException ex = new StringParsingException("Cannot parse expected integer: " + token);
            ex.initCause(e);
            throw ex;
        }
    }

    public final int getIntToken(String delimiters) throws StringParsingException {
        Intrinsics.checkNotNullParameter(delimiters, "delimiters");
        String token = nextToken(delimiters);
        try {
            return Integer.parseInt(token);
        } catch (NumberFormatException e) {
            StringParsingException ex = new StringParsingException("Cannot parse expected integer: " + token);
            ex.initCause(e);
            throw ex;
        }
    }

    public final String getPipeTerminatedString(String delimiters) throws StringParsingException {
        Intrinsics.checkNotNullParameter(delimiters, "delimiters");
        String token = nextToken(delimiters);
        int lastIndex = KtTextDefaults.lastIndexOf$default((CharSequence) token, '|', 0, false, 6, (Object) null);
        if (lastIndex < 0) {
            return token;
        }
        String strSubstring = token.substring(0, lastIndex);
        Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
        return strSubstring;
    }

    public final String getSubstring(int length) throws StringParsingException {
        SLMessage.Companion companion = SLMessage.INSTANCE;
        String strSubstring = this.string.substring(this.curPos);
        Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
        byte[] bytes = companion.stringToVariableUTF(strSubstring);
        if (bytes.length < length) {
            throw new StringParsingException("End of string reached: wanted " + length + ", still has " + bytes.length);
        }
        byte[] result = new byte[length];
        System.arraycopy(bytes, 0, result, 0, length);
        String resultStr = SLMessage.INSTANCE.stringFromVariableUTF(result);
        this.curPos += resultStr.length();
        return resultStr;
    }

    public final String nextToken(String delimiters) throws StringParsingException {
        Intrinsics.checkNotNullParameter(delimiters, "delimiters");
        if (this.curPos >= this.string.length()) {
            throw new StringParsingException("End of string reached");
        }
        while (this.curPos < this.string.length() && KtTextDefaults.indexOf$default((CharSequence) this.spaceChars, this.string.charAt(this.curPos), 0, false, 6, (Object) null) >= 0) {
            this.curPos++;
        }
        int count = 0;
        while (this.curPos < this.string.length() && KtTextDefaults.indexOf$default((CharSequence) delimiters, this.string.charAt(this.curPos), 0, false, 6, (Object) null) < 0) {
            count++;
            this.curPos++;
        }
        String strSubstring = this.string.substring(this.curPos - count, this.curPos);
        Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
        return strSubstring;
    }

    public final void skipAllDelimiters(String delimiters) {
        Intrinsics.checkNotNullParameter(delimiters, "delimiters");
        while (this.curPos < this.string.length() && KtTextDefaults.indexOf$default((CharSequence) delimiters, this.string.charAt(this.curPos), 0, false, 6, (Object) null) >= 0) {
            this.curPos++;
        }
    }

    public final void skipOneDelimiter(String delimiters) {
        Intrinsics.checkNotNullParameter(delimiters, "delimiters");
        if (this.curPos < this.string.length() && KtTextDefaults.indexOf$default((CharSequence) delimiters, this.string.charAt(this.curPos), 0, false, 6, (Object) null) >= 0) {
            this.curPos++;
        }
    }
}
