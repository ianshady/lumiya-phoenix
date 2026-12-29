package com.lumiyaviewer.lumiya.res.text;

import kotlin.text.KtTextDefaults;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import java.util.Iterator;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: DrawableTextBitmap.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0017\b\u0000\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u000b\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000e¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/text/DrawableTextBitmap;", "", "params", "Lcom/lumiyaviewer/lumiya/res/text/DrawableTextParams;", "fontSize", "", "(Lcom/lumiyaviewer/lumiya/res/text/DrawableTextParams;I)V", "baselineOffset", "", "getBaselineOffset", "()F", "bitmap", "Landroid/graphics/Bitmap;", "getBitmap", "()Landroid/graphics/Bitmap;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawableTextBitmap {
    private final float baselineOffset;
    private final Bitmap bitmap;

    public DrawableTextBitmap(DrawableTextParams params, int fontSize) {
        Intrinsics.checkNotNullParameter(params, "params");
        Paint paint = new Paint();
        Rect rect = new Rect();
        paint.setTextSize(fontSize);
        paint.setAntiAlias(true);
        paint.setTextAlign(Paint.Align.CENTER);
        /* BUILD 9.180: strip variation selectors
         * (junk/tofu in symbol fonts, base glyph
         * remains), size bitmap to content up to
         * 2048x1024 instead of clipping at
         * 512x256 square, shrink past caps. */
        String text9180 = com.lumiyaviewer.lumiya
                .render.Perf9180.stripVariation9180(
                        params.getText());
        List<String> lines = KtTextDefaults.split$default((CharSequence) text9180, new String[]{"\n"}, false, 0, 6, (Object) null);
        int horizontalPadding = params.getBackgroundColor() != 0 ? fontSize : 0;
        int verticalPadding = params.getBackgroundColor() != 0 ? fontSize / 2 : 0;
        int maxWidth = 1;
        float lineHeight = paint.descent() - paint.ascent();
        int totalTextHeight = 1;
        for (int pass9180 = 0; pass9180 < 2; pass9180++) {
            maxWidth = 1;
            for (String line : lines) {
                paint.getTextBounds(line, 0, line.length(), rect);
                int advance9180 = (int) Math.ceil(
                        paint.measureText(line));
                int w9180 = Math.max(rect.width(),
                        advance9180);
                if (w9180 > maxWidth) {
                    maxWidth = w9180;
                }
            }
            lineHeight = paint.descent() - paint.ascent();
            totalTextHeight = Math.round((lines.size() * lineHeight) + 1.0f);
            float fit9180 = com.lumiyaviewer.lumiya
                    .render.Perf9180.fitScale9180(
                            maxWidth, totalTextHeight,
                            horizontalPadding,
                            verticalPadding);
            if (fit9180 >= 1.0f || pass9180 == 1) {
                break;
            }
            paint.setTextSize(fontSize * fit9180);
            com.lumiyaviewer.lumiya.render.Perf9180
                    .hoverShrunk9180++;
        }
        int[] dims9180 = com.lumiyaviewer.lumiya
                .render.Perf9180.bitmapDims9180(
                        maxWidth, totalTextHeight,
                        horizontalPadding,
                        verticalPadding);
        int texWidth = dims9180[0];
        int texHeight = dims9180[1];
        if (texWidth > 512 || texHeight > 256) {
            com.lumiyaviewer.lumiya.render.Perf9180
                    .hoverWide9180++;
        }
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(texWidth, texHeight, params.getBackgroundColor() == 0 ? Bitmap.Config.ALPHA_8 : Bitmap.Config.ARGB_8888);
        Intrinsics.checkNotNullExpressionValue(bitmapCreateBitmap, "createBitmap(...)");
        this.bitmap = bitmapCreateBitmap;
        Canvas canvas = new Canvas(this.bitmap);
        if (params.getBackgroundColor() != 0) {
            paint.setColor(params.getBackgroundColor());
            int contentWidth = maxWidth + horizontalPadding;
            int contentHeight = totalTextHeight + verticalPadding;
            canvas.drawRect((texWidth - contentWidth) / 2, (texHeight - contentHeight) / 2, texWidth - ((texWidth - contentWidth) / 2), texHeight - ((texHeight - contentHeight) / 2), paint);
        }
        paint.setARGB(255, 255, 255, 255);
        int y = (texHeight - totalTextHeight) / 2;
        Iterator it = lines.iterator();
        while (it.hasNext()) {
            canvas.drawText((String) it.next(), texWidth / 2, y - paint.ascent(), paint);
            y = (int) (y + (paint.descent() - paint.ascent()));
        }
        this.baselineOffset = (totalTextHeight + lineHeight) / texHeight;
    }

    public final float getBaselineOffset() {
        return this.baselineOffset;
    }

    public final Bitmap getBitmap() {
        return this.bitmap;
    }
}
