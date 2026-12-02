package com.lumiyaviewer.lumiya.render;

import kotlin.text.KtTextDefaults;

import com.google.common.base.Optional;
import com.google.common.base.Strings;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: GPUDetection.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\u0018\u0000 \n2\u00020\u0001:\u0001\nB\u000f\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003¢\u0006\u0002\u0010\u0004R\u0016\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00030\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00030\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/GPUDetection;", "", "rendererString", "", "(Ljava/lang/String;)V", "detectedFamily", "Lcom/google/common/base/Optional;", "detectedNumericVersion", "", "detectedVersion", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GPUDetection {
    public static final String GPU_FAMILY_ADRENO = "Adreno";
    public static final String GPU_FAMILY_TEGRA = "Tegra";
    public static final int INVALID_VERSION = -1;
    public final Optional<String> detectedFamily;
    public final int detectedNumericVersion;
    public final Optional<String> detectedVersion;

    public GPUDetection(String rendererString) {
        String renderer = Strings.nullToEmpty(rendererString);
        Intrinsics.checkNotNull(renderer);
        String lowerCase = renderer.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        int i = -1;
        if (KtTextDefaults.contains$default((CharSequence) lowerCase, (CharSequence) "adreno", false, 2, (Object) null)) {
            Optional<String> optionalOf = Optional.of(GPU_FAMILY_ADRENO);
            Intrinsics.checkNotNullExpressionValue(optionalOf, "of(...)");
            this.detectedFamily = optionalOf;
            Matcher matcher = Pattern.compile(".*?Adreno.*?([0-9]+).*?", 2).matcher(renderer);
            if (matcher.matches()) {
                Optional<String> optionalFromNullable = Optional.fromNullable(Strings.emptyToNull(matcher.group(1)));
                Intrinsics.checkNotNullExpressionValue(optionalFromNullable, "fromNullable(...)");
                this.detectedVersion = optionalFromNullable;
                try {
                    String strOr = this.detectedVersion.or("");
                    Intrinsics.checkNotNullExpressionValue(strOr, "or(...)");
                    i = Integer.parseInt(strOr);
                } catch (NumberFormatException e) {
                }
                this.detectedNumericVersion = i;
                return;
            }
            Optional<String> optionalAbsent = Optional.absent();
            Intrinsics.checkNotNullExpressionValue(optionalAbsent, "absent(...)");
            this.detectedVersion = optionalAbsent;
            this.detectedNumericVersion = -1;
            return;
        }
        String lowerCase2 = renderer.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
        if (KtTextDefaults.contains$default((CharSequence) lowerCase2, (CharSequence) "tegra", false, 2, (Object) null)) {
            Optional<String> optionalOf2 = Optional.of(GPU_FAMILY_TEGRA);
            Intrinsics.checkNotNullExpressionValue(optionalOf2, "of(...)");
            this.detectedFamily = optionalOf2;
            Optional<String> optionalAbsent2 = Optional.absent();
            Intrinsics.checkNotNullExpressionValue(optionalAbsent2, "absent(...)");
            this.detectedVersion = optionalAbsent2;
            this.detectedNumericVersion = -1;
            return;
        }
        Optional<String> optionalAbsent3 = Optional.absent();
        Intrinsics.checkNotNullExpressionValue(optionalAbsent3, "absent(...)");
        this.detectedFamily = optionalAbsent3;
        Optional<String> optionalAbsent4 = Optional.absent();
        Intrinsics.checkNotNullExpressionValue(optionalAbsent4, "absent(...)");
        this.detectedVersion = optionalAbsent4;
        this.detectedNumericVersion = -1;
    }
}
