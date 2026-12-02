package com.lumiyaviewer.lumiya.render.shaders;

import kotlin.text.KtTextDefaults;

import kotlin.text.KtTextDefaults;

import com.google.common.collect.ImmutableMap;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: ShaderPreprocessor.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0019\u0012\u0012\u0010\u0002\u001a\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00040\u0003¢\u0006\u0002\u0010\u0005J\u000e\u0010\u0007\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\tJ\"\u0010\u0007\u001a\u0004\u0018\u00010\u00042\u0006\u0010\b\u001a\u00020\t2\u000e\u0010\n\u001a\n\u0018\u00010\u000bj\u0004\u0018\u0001`\fH\u0002R\u001a\u0010\u0002\u001a\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00040\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/shaders/ShaderPreprocessor;", "", "definedMacros", "", "", "(Ljava/util/Map;)V", "Lcom/google/common/collect/ImmutableMap;", "processCode", "reader", "Ljava/io/BufferedReader;", "out", "Ljava/lang/StringBuilder;", "Lkotlin/text/StringBuilder;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ShaderPreprocessor {
    private final ImmutableMap<String, String> definedMacros;

    public ShaderPreprocessor(Map<String, String> definedMacros) {
        Intrinsics.checkNotNullParameter(definedMacros, "definedMacros");
        ImmutableMap<String, String> immutableMapCopyOf = ImmutableMap.copyOf((Map) definedMacros);
        Intrinsics.checkNotNullExpressionValue(immutableMapCopyOf, "copyOf(...)");
        this.definedMacros = immutableMapCopyOf;
    }

    private final String processCode(BufferedReader reader, StringBuilder out) throws IOException {
        String last = null;
        while (true) {
            String line = reader.readLine();
            if (line == null) {
                return last;
            }
            String trimmed = StringsKt.trim((CharSequence) line).toString();
            if (KtTextDefaults.startsWith$default(trimmed, "#endif", false, 2, (Object) null) || KtTextDefaults.startsWith$default(trimmed, "#else", false, 2, (Object) null)) {
                return trimmed;
            }
            if (KtTextDefaults.startsWith$default(trimmed, "#ifdef", false, 2, (Object) null) || KtTextDefaults.startsWith$default(trimmed, "#ifndef", false, 2, (Object) null)) {
                boolean isIfdef = KtTextDefaults.startsWith$default(trimmed, "#ifdef", false, 2, (Object) null);
                ImmutableMap<String, String> immutableMap = this.definedMacros;
                String strSubstring = trimmed.substring(KtTextDefaults.indexOf$default((CharSequence) trimmed, ' ', 0, false, 6, (Object) null));
                Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                boolean macroDefined = immutableMap.containsKey(StringsKt.trim((CharSequence) strSubstring).toString());
                String branchResult = processCode(reader, isIfdef == macroDefined ? out : null);
                if (Intrinsics.areEqual(branchResult, "#else")) {
                    branchResult = processCode(reader, isIfdef != macroDefined ? out : null);
                }
                if (!Intrinsics.areEqual(branchResult, "#endif")) {
                    throw new IOException("#endif expected");
                }
            } else if (out != null) {
                String substituted = trimmed;
                for (Map.Entry<String, String> entry : this.definedMacros.entrySet()) {
                    String key = entry.getKey();
                    String value = entry.getValue();
                    Intrinsics.checkNotNull(key);
                    Intrinsics.checkNotNull(value);
                    substituted = KtTextDefaults.replace$default(substituted, key, value, false, 4, (Object) null);
                }
                out.append(substituted).append("\r\n");
            }
            last = trimmed;
        }
    }

    public final String processCode(BufferedReader reader) throws IOException {
        Intrinsics.checkNotNullParameter(reader, "reader");
        StringBuilder sb = new StringBuilder();
        processCode(reader, sb);
        String string = sb.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        return string;
    }
}
