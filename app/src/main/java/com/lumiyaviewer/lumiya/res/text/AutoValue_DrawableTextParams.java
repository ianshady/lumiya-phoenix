package com.lumiyaviewer.lumiya.res.text;

import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_DrawableTextParams.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0003\b\u0000\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\b\u0010\u0004\u001a\u00020\u0005H\u0016J\u0013\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\nH\u0096\u0002J\b\u0010\u000b\u001a\u00020\u0005H\u0016J\b\u0010\u0002\u001a\u00020\u0003H\u0016J\b\u0010\f\u001a\u00020\u0003H\u0016R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/text/AutoValue_DrawableTextParams;", "Lcom/lumiyaviewer/lumiya/res/text/DrawableTextParams;", "text", "", "backgroundColor", "", "(Ljava/lang/String;I)V", "equals", "", "other", "", "hashCode", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_DrawableTextParams extends DrawableTextParams {
    private final int backgroundColor;
    private final String text;

    public AutoValue_DrawableTextParams(String text, int backgroundColor) {
        Intrinsics.checkNotNullParameter(text, "text");
        this.text = text;
        this.backgroundColor = backgroundColor;
        if (this.text != null) {
        } else {
            throw new NullPointerException("Null text");
        }
    }

    @Override // com.lumiyaviewer.lumiya.res.text.DrawableTextParams
    /* JADX INFO: renamed from: backgroundColor, reason: from getter */
    public int getBackgroundColor() {
        return this.backgroundColor;
    }

    @Override // com.lumiyaviewer.lumiya.res.text.DrawableTextParams
    /* JADX INFO: renamed from: text, reason: from getter */
    public String getText() {
        return this.text;
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof DrawableTextParams) {
            return Intrinsics.areEqual(this.text, ((DrawableTextParams) other).getText()) && this.backgroundColor == ((DrawableTextParams) other).getBackgroundColor();
        }
        return false;
    }

    public int hashCode() {
        return ((this.text.hashCode() ^ AutoValue_DrawableTextureParams.HASH_SEED) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.backgroundColor;
    }

    public String toString() {
        return "DrawableTextParams{text=" + this.text + ", backgroundColor=" + this.backgroundColor + '}';
    }
}
