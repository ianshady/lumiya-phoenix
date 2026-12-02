package com.lumiyaviewer.lumiya.ui.chat;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import androidx.core.content.ContextCompat;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import java.util.Locale;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatterPicView.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0002\u0018\u00002\u00020\u0001B/\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\u0007¢\u0006\u0002\u0010\tJ\b\u0010\u001b\u001a\u0004\u0018\u00010\u000bJ\b\u0010\u001c\u001a\u00020\u001dH\u0014J\b\u0010\u001e\u001a\u00020\u001dH\u0014J\u0010\u0010\u001f\u001a\u00020\u001d2\u0006\u0010 \u001a\u00020!H\u0014J\u0010\u0010\"\u001a\u00020\u001d2\b\u0010#\u001a\u0004\u0018\u00010\u000bJ\u001a\u0010$\u001a\u00020\u001d2\b\u0010\u0011\u001a\u0004\u0018\u00010\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014J\u0016\u0010%\u001a\u00020\u001d2\u0006\u0010\u001a\u001a\u00020\u00072\u0006\u0010&\u001a\u00020'J\u000e\u0010(\u001a\u00020\u001d2\u0006\u0010\u0017\u001a\u00020\u0007R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u0004\u0018\u00010\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0015\u001a\u0004\u0018\u00010\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0017\u001a\u0004\u0018\u00010\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006)"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ChatterPicView;", "Landroid/view/View;", "context", "Landroid/content/Context;", "attributeSet", "Landroid/util/AttributeSet;", "defStyleAttr", "", "defStyleRes", "(Landroid/content/Context;Landroid/util/AttributeSet;II)V", "attachedMessageSource", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;", "bitmapDestRect", "Landroid/graphics/Rect;", "bitmapPaint", "Landroid/graphics/Paint;", "bitmapSrcRect", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "chatterName", "", "defaultIconDrawable", "Landroid/graphics/drawable/Drawable;", "forceIcon", "thumbnailData", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatterThumbnailData;", "thumbnailDefaultIcon", "getAttachedMessageSource", "onAttachedToWindow", "", "onDetachedFromWindow", "onDraw", "canvas", "Landroid/graphics/Canvas;", "setAttachedMessageSource", "chatMessageSource", "setChatterID", "setDefaultIcon", "z", "", "setForceIcon", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ChatterPicView extends View {
    private ChatMessageSource attachedMessageSource;
    private final Rect bitmapDestRect;
    private final Paint bitmapPaint;
    private final Rect bitmapSrcRect;
    private ChatterID chatterID;
    private String chatterName;
    private Drawable defaultIconDrawable;
    private Drawable forceIcon;
    private ChatterThumbnailData thumbnailData;
    private int thumbnailDefaultIcon;

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public ChatterPicView(Context context) {
        this(context, null, 0, 0, 14, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public ChatterPicView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 0, 12, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public ChatterPicView(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0, 8, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public /* synthetic */ ChatterPicView(Context context, AttributeSet attributeSet, int i, int i2, int i3, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i3 & 2) != 0 ? null : attributeSet, (i3 & 4) != 0 ? 0 : i, (i3 & 8) != 0 ? 0 : i2);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ChatterPicView(Context context, AttributeSet attributeSet, int defStyleAttr, int defStyleRes) {
        super(context, attributeSet, defStyleAttr, defStyleRes);
        Intrinsics.checkNotNullParameter(context, "context");
        this.bitmapDestRect = new Rect();
        this.bitmapPaint = new Paint();
        this.bitmapSrcRect = new Rect();
        this.thumbnailDefaultIcon = -1;
    }

    public final ChatMessageSource getAttachedMessageSource() {
        return this.attachedMessageSource;
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ChatterID chatterID = this.chatterID;
        if (this.thumbnailData != null || chatterID == null) {
            return;
        }
        this.thumbnailData = new ChatterThumbnailData(chatterID, this);
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (this.thumbnailData != null) {
            ChatterThumbnailData chatterThumbnailData = this.thumbnailData;
            Intrinsics.checkNotNull(chatterThumbnailData);
            chatterThumbnailData.dispose();
            this.thumbnailData = null;
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        int i6;
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        int i2 = 192;
        int i3 = 64;
        int width = getWidth();
        int height = getHeight();
        this.bitmapPaint.setStyle(Paint.Style.STROKE);
        this.bitmapPaint.setARGB(255, 255, 255, 255);
        this.bitmapPaint.setTextAlign(Paint.Align.CENTER);
        this.bitmapPaint.setTextSize(height / 2.0f);
        this.bitmapPaint.setAntiAlias(true);
        Drawable forceIcon = this.forceIcon;
        if (forceIcon != null) {
            forceIcon.setBounds(0, 0, width, height);
            forceIcon.draw(canvas);
            return;
        }
        ChatterThumbnailData thumbnailData = this.thumbnailData;
        if (thumbnailData == null) {
            canvas.drawRGB(64, 64, 64);
            return;
        }
        Bitmap bitmapData = thumbnailData.getBitmapData();
        if (bitmapData != null) {
            this.bitmapSrcRect.left = 0;
            this.bitmapSrcRect.top = 0;
            this.bitmapSrcRect.right = bitmapData.getWidth();
            this.bitmapSrcRect.bottom = bitmapData.getHeight();
            this.bitmapDestRect.left = 0;
            this.bitmapDestRect.top = 0;
            this.bitmapDestRect.right = width;
            this.bitmapDestRect.bottom = height;
            canvas.drawBitmap(bitmapData, this.bitmapSrcRect, this.bitmapDestRect, this.bitmapPaint);
            return;
        }
        Drawable defaultIconDrawable = this.defaultIconDrawable;
        if (defaultIconDrawable != null) {
            defaultIconDrawable.setBounds(0, 0, width, height);
            defaultIconDrawable.draw(canvas);
            return;
        }
        ChatterID chatterID = this.chatterID;
        UUID optionalChatterUUID = chatterID != null ? chatterID.getOptionalChatterUUID() : null;
        if (optionalChatterUUID != null) {
            int abs = Math.abs(optionalChatterUUID.hashCode()) % 6;
            if (abs >= 3) {
                int i7 = abs != 3 ? 192 : 32;
                int i8 = abs == 4 ? 32 : 192;
                if (abs != 5) {
                    i3 = i7;
                    i6 = i8;
                } else {
                    i2 = 32;
                    i3 = i7;
                    i6 = i8;
                }
            } else {
                int i4 = abs == 0 ? 192 : 32;
                int i5 = abs != 1 ? 32 : 192;
                if (abs == 2) {
                    i6 = i5;
                    i3 = i4;
                } else {
                    i2 = 32;
                    i6 = i5;
                    i3 = i4;
                }
            }
            Debug.Printf("colorize: uuid %s, hash %x, comp %d, rgb %d, %d, %d", optionalChatterUUID.toString(), Integer.valueOf(optionalChatterUUID.hashCode()), Integer.valueOf(abs), Integer.valueOf(i3), Integer.valueOf(i6), Integer.valueOf(i2));
        } else {
            i2 = 64;
            i6 = 64;
        }
        canvas.drawRGB(i3, i6, i2);
        String chatterName = this.chatterName;
        if (chatterName != null) {
            String str = null;
            int length = chatterName.length();
            for (int i9 = 0; i9 < length; i9++) {
                char charAt = chatterName.charAt(i9);
                if (Character.isLetter(charAt)) {
                    str = String.valueOf(charAt);
                    break;
                }
            }
            if (str != null) {
                String upperCase = str.toUpperCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
                canvas.drawText(upperCase, width / 2.0f, (height / 2.0f) - ((this.bitmapPaint.descent() + this.bitmapPaint.ascent()) / 2.0f), this.bitmapPaint);
            }
        }
    }

    public final void setAttachedMessageSource(ChatMessageSource chatMessageSource) {
        this.attachedMessageSource = chatMessageSource;
    }

    public final void setChatterID(ChatterID chatterID, String chatterName) {
        boolean z = true;
        boolean z2 = false;
        if (this.forceIcon != null && chatterID != null) {
            this.forceIcon = null;
            z2 = true;
        }
        if (!Objects.equal(this.chatterID, chatterID)) {
            this.chatterID = chatterID;
            if (chatterID != null) {
                this.thumbnailData = new ChatterThumbnailData(chatterID, this);
            } else {
                if (this.thumbnailData != null) {
                    ChatterThumbnailData chatterThumbnailData = this.thumbnailData;
                    Intrinsics.checkNotNull(chatterThumbnailData);
                    chatterThumbnailData.dispose();
                }
                this.thumbnailData = null;
            }
            z2 = true;
        }
        if (Objects.equal(this.chatterName, chatterName)) {
            z = z2;
        } else {
            this.chatterName = chatterName;
        }
        if (z) {
            postInvalidate();
        }
    }

    public final void setDefaultIcon(int thumbnailDefaultIcon, boolean z) {
        if (this.thumbnailDefaultIcon != thumbnailDefaultIcon) {
            this.thumbnailDefaultIcon = thumbnailDefaultIcon;
            if (this.thumbnailDefaultIcon == -1) {
                this.defaultIconDrawable = null;
            } else if (z) {
                this.defaultIconDrawable = ContextCompat.getDrawable(getContext(), thumbnailDefaultIcon);
            } else {
                TypedValue typedValue = new TypedValue();
                getContext().getTheme().resolveAttribute(thumbnailDefaultIcon, typedValue, true);
                this.defaultIconDrawable = ContextCompat.getDrawable(getContext(), typedValue.resourceId);
            }
            postInvalidate();
        }
    }

    public final void setForceIcon(int forceIcon) {
        if (forceIcon == -1) {
            this.forceIcon = null;
            postInvalidate();
        } else {
            this.forceIcon = ContextCompat.getDrawable(getContext(), forceIcon);
            setChatterID(null, null);
            postInvalidate();
        }
    }
}
