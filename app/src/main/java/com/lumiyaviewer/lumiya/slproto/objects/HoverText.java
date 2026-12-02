package com.lumiyaviewer.lumiya.slproto.objects;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.google.common.base.Objects;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: HoverText.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\b&\u0018\u0000 \n2\u00020\u0001:\u0001\nB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\u0010\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\u0000J\b\u0010\b\u001a\u00020\tH&¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/HoverText;", "", "()V", TypedValues.Custom.S_COLOR, "", "sameText", "", "hoverText", "text", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class HoverText {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final HoverText create(String str, int i) {
        return INSTANCE.create(str, i);
    }

    /* JADX INFO: renamed from: color */
    public abstract int getColor();

    /* JADX INFO: renamed from: text */
    public abstract String getTextValue();

    public final boolean sameText(HoverText hoverText) {
        return Objects.equal(getTextValue(), hoverText != null ? hoverText.getTextValue() : null);
    }

    /* JADX INFO: compiled from: HoverText.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0007¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/HoverText$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/slproto/objects/HoverText;", "str", "", "i", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final HoverText create(String str, int i) {
            Intrinsics.checkNotNullParameter(str, "str");
            return new AutoValue_HoverText(str, i);
        }
    }
}
