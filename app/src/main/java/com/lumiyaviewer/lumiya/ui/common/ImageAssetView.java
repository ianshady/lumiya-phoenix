package com.lumiyaviewer.lumiya.ui.common;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.AsyncTask;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ImageAssetView.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\u0018\u00002\u00020\u0001:\u0001#B%\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\b\u0010\u0018\u001a\u00020\u0019H\u0014J\u0010\u0010\u001a\u001a\u00020\u00192\u0006\u0010\u001b\u001a\u00020\u001cH\u0014J\u0018\u0010\u001d\u001a\u00020\u00192\u0006\u0010\u001e\u001a\u00020\u00072\u0006\u0010\u001f\u001a\u00020\u0007H\u0014J\u000e\u0010 \u001a\u00020\u00192\u0006\u0010\t\u001a\u00020\nJ\u0010\u0010!\u001a\u00020\u00192\b\u0010\u000b\u001a\u0004\u0018\u00010\fJ\u000e\u0010\"\u001a\u00020\u00192\u0006\u0010\u0017\u001a\u00020\nR\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0014\u001a\b\u0018\u00010\u0015R\u00020\u0000X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006$"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/ImageAssetView;", "Landroid/view/View;", "context", "Landroid/content/Context;", "attributeSet", "Landroid/util/AttributeSet;", "defStyleAttr", "", "(Landroid/content/Context;Landroid/util/AttributeSet;I)V", "alignTop", "", "assetID", "Ljava/util/UUID;", "bitmapDestRect", "Landroid/graphics/Rect;", "bitmapPaint", "Landroid/graphics/Paint;", "bitmapSrcRect", "imageBitmap", "Landroid/graphics/Bitmap;", "loadTask", "Lcom/lumiyaviewer/lumiya/ui/common/ImageAssetView$LoadAssetImageTask;", "textPaint", "verticalFit", "onAttachedToWindow", "", "onDraw", "canvas", "Landroid/graphics/Canvas;", "onMeasure", "i", "i2", "setAlignTop", "setAssetID", "setVerticalFit", "LoadAssetImageTask", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ImageAssetView extends View {
    private boolean alignTop;
    private UUID assetID;
    private final Rect bitmapDestRect;
    private final Paint bitmapPaint;
    private final Rect bitmapSrcRect;
    private Bitmap imageBitmap;
    private LoadAssetImageTask loadTask;
    private final Paint textPaint;
    private boolean verticalFit;
    /* BUILD 9.69: thumbnail rows suppress the
     * placeholder text (crowds a 56dp box). */
    private boolean showPlaceholderText = true;

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public ImageAssetView(Context context) {
        this(context, null, 0, 6, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public ImageAssetView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 4, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public /* synthetic */ ImageAssetView(Context context, AttributeSet attributeSet, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i2 & 2) != 0 ? null : attributeSet, (i2 & 4) != 0 ? 0 : i);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ImageAssetView(Context context, AttributeSet attributeSet, int defStyleAttr) {
        super(context, attributeSet, defStyleAttr);
        Intrinsics.checkNotNullParameter(context, "context");
        this.bitmapDestRect = new Rect();
        this.bitmapPaint = new Paint();
        this.bitmapSrcRect = new Rect();
        this.textPaint = new Paint();
    }

    /* JADX INFO: compiled from: ImageAssetView.kt */
    @Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\b\u0004\b\u0082\u0004\u0018\u00002\u0016\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u0003\u0012\u0006\u0012\u0004\u0018\u00010\u00040\u00012\u00020\u0005B\u0005¢\u0006\u0002\u0010\u0006J\u001a\u0010\u000b\u001a\u00020\f2\b\u0010\r\u001a\u0004\u0018\u00010\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J#\u0010\u0011\u001a\u0004\u0018\u00010\u00042\u0012\u0010\u0012\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u00020\u0013\"\u00020\u0002H\u0014¢\u0006\u0002\u0010\u0014J\u0012\u0010\u0015\u001a\u00020\f2\b\u0010\u0016\u001a\u0004\u0018\u00010\u0004H\u0014R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/ImageAssetView$LoadAssetImageTask;", "Landroid/os/AsyncTask;", "Ljava/util/UUID;", "Ljava/lang/Void;", "Landroid/graphics/Bitmap;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "(Lcom/lumiyaviewer/lumiya/ui/common/ImageAssetView;)V", "texture", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "textureReady", "Ljava/lang/Object;", "OnResourceReady", "", "obj", "", "z", "", "doInBackground", "uuidArr", "", "([Ljava/util/UUID;)Landroid/graphics/Bitmap;", "onPostExecute", "bitmap", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class LoadAssetImageTask extends AsyncTask<UUID, Void, Bitmap> implements ResourceConsumer {
        /* BUILD 9.69: identity guard - a task finishing
         * as its row rebinds must not paint the old
         * bitmap over the new binding. */
        UUID requestedID;
        private volatile OpenJPEG texture;
        private final Object textureReady = new Object();

        public LoadAssetImageTask() {
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
        public void OnResourceReady(Object obj, boolean z) {
            if (obj instanceof OpenJPEG) {
                this.texture = (OpenJPEG) obj;
            }
            synchronized (this.textureReady) {
                Object obj2 = this.textureReady;
                Intrinsics.checkNotNull(obj2, "null cannot be cast to non-null type java.lang.Object");
                obj2.notify();
                Unit unit = Unit.INSTANCE;
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Bitmap doInBackground(UUID... uuidArr) {
            Intrinsics.checkNotNullParameter(uuidArr, "uuidArr");
            Debug.Printf("loading asset ID %s", uuidArr[0].toString());
            TextureCache.INSTANCE.getInstance().RequestResource(DrawableTextureParams.INSTANCE.create(uuidArr[0], TextureClass.Asset), this);
            synchronized (this.textureReady) {
                if (this.texture == null) {
                    Debug.Printf("asset ID %s is not available, waiting", uuidArr[0].toString());
                    try {
                        Object obj = this.textureReady;
                        Intrinsics.checkNotNull(obj, "null cannot be cast to non-null type java.lang.Object");
                        obj.wait();
                        Debug.Printf("done waiting for asset ID %s", uuidArr[0].toString());
                    } catch (InterruptedException e) {
                        Debug.Printf("interrupted while waiting for asset ID %s", uuidArr[0].toString());
                        return null;
                    }
                } else {
                    Debug.Printf("asset ID %s is already available", uuidArr[0].toString());
                }
                Unit unit = Unit.INSTANCE;
            }
            OpenJPEG texture = this.texture;
            if (texture != null) {
                return texture.getAsBitmap();
            }
            return null;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Bitmap bitmap) {
            if (ImageAssetView.this.loadTask != this
                    || !Objects.equal(
                            ImageAssetView.this.assetID,
                            this.requestedID)) {
                return;
            }
            ImageAssetView.this.imageBitmap = bitmap;
            if (ImageAssetView.this.verticalFit) {
                ImageAssetView.this.requestLayout();
            }
            ImageAssetView.this.invalidate();
            ImageAssetView.this.loadTask = null;
        }
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        TypedValue typedValue = new TypedValue();
        getContext().getTheme().resolveAttribute(R.attr.chatBubbleText, typedValue, true);
        int data = typedValue.data;
        this.textPaint.setStyle(Paint.Style.STROKE);
        this.textPaint.setColor(data);
        this.textPaint.setTextAlign(Paint.Align.CENTER);
        this.textPaint.setAntiAlias(true);
        this.textPaint.setTextSize(TypedValue.applyDimension(2, 14.0f, displayMetrics));
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        String str;
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        int width = getWidth();
        int height = getHeight();
        this.bitmapPaint.setStyle(Paint.Style.STROKE);
        this.bitmapPaint.setARGB(255, 192, 192, 192);
        this.bitmapPaint.setTextAlign(Paint.Align.CENTER);
        Bitmap imageBitmap = this.imageBitmap;
        if (imageBitmap == null || width == 0 || height == 0) {
            canvas.drawARGB(50, 0, 0, 0);
            if (this.assetID == null || Intrinsics.areEqual(UUIDPool.ZeroUUID, this.assetID)) {
                str = "No image";
            } else {
                str = "Failed to load";
                if (this.loadTask != null) {
                    LoadAssetImageTask loadAssetImageTask = this.loadTask;
                    Intrinsics.checkNotNull(loadAssetImageTask);
                    if (loadAssetImageTask.getStatus() != AsyncTask.Status.FINISHED) {
                        str = "Loading...";
                    }
                }
            }
            if (showPlaceholderText(
                    this.showPlaceholderText, width, height)) {
                String str2 = str;
                this.textPaint.getTextBounds(str2, 0, str2.length(), this.bitmapSrcRect);
                canvas.drawText(str2, width / 2.0f, (height / 2.0f) + (this.bitmapSrcRect.height() / 2.0f), this.textPaint);
            }
            return;
        }
        int width2 = imageBitmap.getWidth();
        int height2 = imageBitmap.getHeight();
        /* BUILD 9.61: aspect-preserving fit. The old code did
         * integer division (bitmapW / viewW): a 512px square
         * profile image in a 1080x2400 full-screen view gave
         * scale 0, the dest rect clamped to the whole view and
         * the image stretched to fill. Fit with float math and
         * letterbox instead, in the viewer and in profile. */
        Rect fit = fitRect(width2, height2, width, height, this.alignTop);
        this.bitmapDestRect.set(fit);
        this.bitmapSrcRect.left = 0;
        this.bitmapSrcRect.top = 0;
        this.bitmapSrcRect.right = width2;
        this.bitmapSrcRect.bottom = height2;
        canvas.drawBitmap(imageBitmap, this.bitmapSrcRect, this.bitmapDestRect, this.bitmapPaint);
        if (this.bitmapDestRect.left > 0) this.bitmapDestRect.left--;
        if (this.bitmapDestRect.top > 0) this.bitmapDestRect.top--;
        canvas.drawRect(this.bitmapDestRect, this.bitmapPaint);
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        /* BUILD 9.61: honour exact width/height independently
         * (hero header is full-width x 300dp); the old measure
         * collapsed both to the smaller spec, squaring it. */
        int widthMode = View.MeasureSpec.getMode(i);
        int heightMode = View.MeasureSpec.getMode(i2);
        int widthSize = View.MeasureSpec.getSize(i);
        int heightSize = View.MeasureSpec.getSize(i2);
        if (widthMode == 0 && heightMode == 0) {
            super.onMeasure(i, i2);
            return;
        }
        int width = widthMode != 0 ? widthSize
                : (heightMode != 0 ? heightSize : 0);
        int height;
        Bitmap imageBitmap = this.imageBitmap;
        if (heightMode == 1073741824) {
            height = heightSize;
        } else if (this.verticalFit && width > 0) {
            /* BUILD 9.62: hero height follows the image aspect
             * (layouts now wrap_content instead of fixed 320dp,
             * which left blank letterbox space around wide and
             * square images). Cap tall images at 420dp; before
             * the bitmap arrives reserve a 320dp placeholder. */
            float density = getResources().getDisplayMetrics().density;
            int cap = Math.round(420.0f * density);
            if (imageBitmap != null && imageBitmap.getWidth() > 0) {
                height = Math.round((float) imageBitmap.getHeight()
                        * width / imageBitmap.getWidth());
                height = Math.min(height, cap);
            } else {
                height = Math.min(width, Math.round(320.0f * density));
            }
            if (heightMode != 0) {
                height = Math.min(height, heightSize);
            }
        } else if (heightMode != 0) {
            height = Math.min(heightSize, width > 0 ? width : heightSize);
        } else {
            height = width;
        }
        setMeasuredDimension(width, height);
    }


    /* BUILD 9.61: largest rect of bitmap aspect that fits the
     * view, centred (or top-aligned). Pure, seam-tested. */
    public static Rect fitRect(int bitmapW, int bitmapH,
            int viewW, int viewH, boolean alignTop) {
        if (bitmapW <= 0 || bitmapH <= 0 || viewW <= 0 || viewH <= 0) {
            return new Rect(0, 0, Math.max(0, viewW), Math.max(0, viewH));
        }
        float scale = Math.min((float) viewW / bitmapW,
                (float) viewH / bitmapH);
        int w = Math.max(1, Math.round(bitmapW * scale));
        int h = Math.max(1, Math.round(bitmapH * scale));
        int left = (viewW - w) / 2;
        int top = alignTop ? 0 : (viewH - h) / 2;
        return new Rect(left, top, left + w, top + h);
    }

    /* BUILD 9.60: current asset, read at tap time by the
     * full-screen profile image viewer. */
    public final UUID getAssetID() {
        return this.assetID;
    }

    public final void setAlignTop(boolean alignTop) {
        this.alignTop = alignTop;
        invalidate();
    }

    public final void setAssetID(UUID assetID) {
        UUID uuid = assetID;
        Debug.Printf("new asset ID: %s", uuid != null ? uuid.toString() : null);
        if (uuid != null && Intrinsics.areEqual(uuid, UUIDPool.ZeroUUID)) {
            uuid = null;
        }
        if (Objects.equal(this.assetID, uuid)) {
            return;
        }
        if (this.loadTask != null) {
            LoadAssetImageTask loadAssetImageTask = this.loadTask;
            Intrinsics.checkNotNull(loadAssetImageTask);
            loadAssetImageTask.cancel(true);
            this.loadTask = null;
        }
        this.assetID = uuid;
        if (this.imageBitmap != null) {
            Bitmap bitmap = this.imageBitmap;
            Intrinsics.checkNotNull(bitmap);
            bitmap.recycle();
        }
        this.imageBitmap = null;
        if (this.assetID != null) {
            Debug.Printf("requested to view asset ID %s", uuid);
            LoadAssetImageTask loadTask = new LoadAssetImageTask();
            loadTask.requestedID = uuid;
            this.loadTask = loadTask;
            /* BUILD 9.69: thread pool, not the serial
             * executor - picks-list rows load in
             * parallel and one stuck texture no longer
             * blocks every later ImageAssetView. */
            loadTask.executeOnExecutor(
                    AsyncTask.THREAD_POOL_EXECUTOR, uuid);
        }
        if (this.verticalFit) {
            /* Aspect height depends on the bitmap; drop the old
             * image's height instead of keeping its blank. */
            requestLayout();
        }
        invalidate();
    }

    public final void setShowPlaceholderText(
            boolean show) {
        this.showPlaceholderText = show;
        invalidate();
    }

    /* BUILD 9.69 pure seam: placeholder text only
     * when enabled and the box can hold it. */
    public static boolean showPlaceholderText(
            boolean enabled, int widthPx, int heightPx) {
        return enabled && widthPx >= 240 && heightPx >= 120;
    }

    public final void setVerticalFit(boolean verticalFit) {
        this.verticalFit = verticalFit;
        requestLayout();
    }
}
