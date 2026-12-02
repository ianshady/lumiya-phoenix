package com.lumiyaviewer.lumiya.slproto.objects;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_HoverText.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0004\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\b\u0010\u0007\u001a\u00020\u0005H\u0016J\u0013\u0010\b\u001a\u00020\t2\b\u0010\n\u001a\u0004\u0018\u00010\u000bH\u0096\u0002J\b\u0010\f\u001a\u00020\u0005H\u0016J\b\u0010\r\u001a\u00020\u0003H\u0016J\b\u0010\u000e\u001a\u00020\u0003H\u0016R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/AutoValue_HoverText;", "Lcom/lumiyaviewer/lumiya/slproto/objects/HoverText;", "textValue", "", "colorValue", "", "(Ljava/lang/String;I)V", TypedValues.Custom.S_COLOR, "equals", "", "other", "", "hashCode", "text", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_HoverText extends HoverText {

    /* JADX INFO: renamed from: colorValue, reason: from kotlin metadata and from toString */
    private final int color;
    private final String textValue;

    public AutoValue_HoverText(String textValue, int colorValue) {
        Intrinsics.checkNotNullParameter(textValue, "textValue");
        this.textValue = textValue;
        this.color = colorValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.HoverText
    /* JADX INFO: renamed from: color, reason: from getter */
    public int getColor() {
        return this.color;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.HoverText
    /* JADX INFO: renamed from: text, reason: from getter */
    public String getTextValue() {
        return this.textValue;
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof HoverText) {
            return Intrinsics.areEqual(this.textValue, ((HoverText) other).getTextValue()) && this.color == ((HoverText) other).getColor();
        }
        return false;
    }

    public int hashCode() {
        return ((this.textValue.hashCode() ^ AutoValue_DrawableTextureParams.HASH_SEED) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.color;
    }

    public String toString() {
        return "HoverText{text=" + this.textValue + ", color=" + this.color + '}';
    }
}
