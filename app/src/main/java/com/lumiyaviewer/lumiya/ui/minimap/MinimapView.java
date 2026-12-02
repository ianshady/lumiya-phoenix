package com.lumiyaviewer.lumiya.ui.minimap;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Display;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.WindowManager;
import androidx.core.app.NotificationCompat;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.slproto.modules.SLMinimap;
import com.lumiyaviewer.lumiya.slproto.types.ImmutableVector;
import java.util.Map;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MinimapView.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000\u008c\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\b\u0016\u0018\u0000 B2\u00020\u0001:\u0002BCB%\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ@\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020(2\u0006\u0010)\u001a\u00020*2\u0006\u0010+\u001a\u00020\u000f2\u0006\u0010,\u001a\u00020\r2\u0006\u0010-\u001a\u00020.2\u0006\u0010/\u001a\u00020\u000b2\u0006\u00100\u001a\u00020.H\u0002J\u0018\u00101\u001a\u00020&2\u0006\u00102\u001a\u00020\u000b2\u0006\u00103\u001a\u00020\u000bH\u0002J\u0010\u00104\u001a\u00020&2\u0006\u0010)\u001a\u00020*H\u0014J\u0018\u00105\u001a\u00020&2\u0006\u00106\u001a\u00020\u00072\u0006\u00107\u001a\u00020\u0007H\u0014J\u0010\u00108\u001a\u00020.2\u0006\u00109\u001a\u00020:H\u0016J\u0010\u0010;\u001a\u00020&2\b\u0010\u0016\u001a\u0004\u0018\u00010<J\u0010\u0010=\u001a\u00020&2\b\u0010>\u001a\u0004\u0018\u00010\u0019J\u0010\u0010?\u001a\u00020&2\b\u0010@\u001a\u0004\u0018\u00010!J\u0010\u0010A\u001a\u00020&2\b\u0010\"\u001a\u0004\u0018\u00010#R\u000e\u0010\t\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0016\u001a\u0004\u0018\u00010\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u001dX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\u001fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010 \u001a\u0004\u0018\u00010!X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\"\u001a\u0004\u0018\u00010#X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006D"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/minimap/MinimapView;", "Landroid/view/View;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttr", "", "(Landroid/content/Context;Landroid/util/AttributeSet;I)V", "activePointerId", "actualZoomFactor", "", "bitmapDstRect", "Landroid/graphics/Rect;", "bitmapPaint", "Landroid/graphics/Paint;", "bitmapSrcRect", "displaySize", "Landroid/graphics/Point;", "lastDrawRect", "mapOffsetX", "mapOffsetY", "minimapBitmap", "Landroid/graphics/Bitmap;", "onUserClickListener", "Lcom/lumiyaviewer/lumiya/ui/minimap/MinimapView$OnUserClickListener;", "prevTouchX", "prevTouchY", "scaleGestureDetector", "Landroid/view/ScaleGestureDetector;", "scaleGestureListener", "Landroid/view/ScaleGestureDetector$OnScaleGestureListener;", "selectedUser", "Ljava/util/UUID;", "userLocations", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$UserLocations;", "userMarkPaint", "drawUserMark", "", "immutableVector", "Lcom/lumiyaviewer/lumiya/slproto/types/ImmutableVector;", "canvas", "Landroid/graphics/Canvas;", "paint", "rect", "isMe", "", "heading", "isSelected", "handleTouch", "touchX", "touchY", "onDraw", "onMeasure", "widthMeasureSpec", "heightMeasureSpec", "onTouchEvent", NotificationCompat.CATEGORY_EVENT, "Landroid/view/MotionEvent;", "setMinimapBitmap", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$MinimapBitmap;", "setOnUserClickListener", "listener", "setSelectedUser", "uuid", "setUserLocations", "Companion", "OnUserClickListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class MinimapView extends View {
    private static final float USER_MARK_TOUCH_SLACK = 50.0f;
    private int activePointerId;
    private float actualZoomFactor;
    private final Rect bitmapDstRect;
    private final Paint bitmapPaint;
    private final Rect bitmapSrcRect;
    private final Point displaySize;
    private Rect lastDrawRect;
    private float mapOffsetX;
    private float mapOffsetY;
    private Bitmap minimapBitmap;
    private OnUserClickListener onUserClickListener;
    private float prevTouchX;
    private float prevTouchY;
    private final ScaleGestureDetector scaleGestureDetector;
    private final ScaleGestureDetector.OnScaleGestureListener scaleGestureListener;
    private UUID selectedUser;
    private SLMinimap.UserLocations userLocations;
    private final Paint userMarkPaint;

    /* JADX INFO: compiled from: MinimapView.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0012\u0010\u0002\u001a\u00020\u00032\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/minimap/MinimapView$OnUserClickListener;", "", "onUserClick", "", "uuid", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnUserClickListener {
        void onUserClick(UUID uuid);
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public MinimapView(Context context) {
        this(context, null, 0, 6, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public MinimapView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 4, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public /* synthetic */ MinimapView(Context context, AttributeSet attributeSet, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i2 & 2) != 0 ? null : attributeSet, (i2 & 4) != 0 ? 0 : i);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public MinimapView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        Intrinsics.checkNotNullParameter(context, "context");
        this.activePointerId = -1;
        this.actualZoomFactor = 1.0f;
        this.bitmapDstRect = new Rect();
        this.bitmapPaint = new Paint();
        this.bitmapSrcRect = new Rect();
        this.displaySize = new Point();
        this.userMarkPaint = new Paint();
        this.scaleGestureListener = new ScaleGestureDetector.SimpleOnScaleGestureListener() { // from class: com.lumiyaviewer.lumiya.ui.minimap.MinimapView$scaleGestureListener$1
            @Override // android.view.ScaleGestureDetector.SimpleOnScaleGestureListener, android.view.ScaleGestureDetector.OnScaleGestureListener
            public boolean onScale(ScaleGestureDetector detector) {
                Intrinsics.checkNotNullParameter(detector, "detector");
                MinimapView.this.actualZoomFactor = Math.min(Math.max(MinimapView.this.actualZoomFactor * detector.getScaleFactor(), 1.0f), 5.0f);
                MinimapView.this.invalidate();
                return true;
            }
        };
        this.scaleGestureDetector = new ScaleGestureDetector(context, this.scaleGestureListener);
    }

    private final void drawUserMark(ImmutableVector immutableVector, Canvas canvas, Paint paint, Rect rect, boolean isMe, float heading, boolean isSelected) {
        float x = immutableVector.x;
        float markX = rect.left + ((x / 256.0f) * rect.width());
        float markY = rect.top + (((256.0f - immutableVector.y) / 256.0f) * rect.width());
        if (isMe) {
            paint.setARGB(255, 255, 255, 0);
        } else {
            paint.setARGB(255, 0, 255, 0);
        }
        paint.setStrokeWidth(0.0f);
        paint.setStyle(Paint.Style.FILL_AND_STROKE);
        canvas.drawCircle(markX, markY, 5.0f, paint);
        paint.setARGB(255, 128, 255, 128);
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawCircle(markX, markY, 5.0f, paint);
        if (isMe && !Float.isNaN(heading)) {
            double headingDouble = heading;
            float cos = (float) (Math.cos(headingDouble) * 20.0d);
            float sin = (float) (20.0d * Math.sin(headingDouble));
            float cos2 = (float) ((Math.cos(headingDouble) * 15.0d) - (Math.sin(headingDouble) * (-5.0d)));
            float cos3 = (float) ((Math.cos(headingDouble) * (-5.0d)) + (Math.sin(headingDouble) * 15.0d));
            float cos4 = (float) ((Math.cos(headingDouble) * 15.0d) - (Math.sin(headingDouble) * 5.0d));
            float cos5 = (float) ((Math.cos(headingDouble) * 5.0d) + (Math.sin(headingDouble) * 15.0d));
            paint.setStrokeWidth(3.0f);
            canvas.drawLine(markX, markY, markX + cos, markY - sin, paint);
            canvas.drawLine(markX + cos, markY - sin, cos2 + markX, markY - cos3, paint);
            canvas.drawLine(markX + cos, markY - sin, markX + cos4, markY - cos5, paint);
        }
        if (isSelected) {
            paint.setStrokeWidth(2.0f);
            paint.setARGB(255, 255, 255, 0);
            canvas.drawCircle(markX, markY, 10.0f, paint);
        }
    }

    private final void handleTouch(float touchX, float touchY) {
        Rect drawRect;
        SLMinimap.UserLocations locations = this.userLocations;
        if (locations == null || (drawRect = this.lastDrawRect) == null) {
            return;
        }
        float slack = TypedValue.applyDimension(1, 50.0f, getResources().getDisplayMetrics());
        UUID bestUser = null;
        float bestDistance = 0.0f;
        for (Map.Entry<UUID, SLMinimap.UserLocation> entry : locations.getUserPositions().entrySet()) {
            ImmutableVector immutableVector = entry.getValue().getLocation();
            float x = ((immutableVector.x / 256.0f) * drawRect.width()) + drawRect.left;
            float y = (((256.0f - immutableVector.y) / 256.0f) * drawRect.width()) + drawRect.top;
            float abs = Math.abs(x - touchX);
            float abs2 = Math.abs(y - touchY);
            float distance = (float) Math.sqrt((abs2 * abs2) + (abs * abs));
            if (distance < slack) {
                if (bestUser == null) {
                    UUID bestUser2 = entry.getKey();
                    bestUser = bestUser2;
                    bestDistance = distance;
                } else if (distance < bestDistance) {
                    UUID bestUser3 = entry.getKey();
                    bestUser = bestUser3;
                    bestDistance = distance;
                }
            }
        }
        setSelectedUser(bestUser);
        OnUserClickListener onUserClickListener = this.onUserClickListener;
        if (onUserClickListener != null) {
            onUserClickListener.onUserClick(bestUser);
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        int dstLeft;
        int dstTop;
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        Bitmap bitmap = this.minimapBitmap;
        if (bitmap == null) {
            return;
        }
        int width = getWidth();
        int height = getHeight();
        int round = Math.round(Math.min(width, height) * this.actualZoomFactor);
        int centerX = width / 2;
        int centerY = height / 2;
        if (round <= width) {
            this.mapOffsetX = 0.0f;
        }
        if (round <= height) {
            this.mapOffsetY = 0.0f;
        }
        int dstLeft2 = (centerX - (round / 2)) + ((int) this.mapOffsetX);
        if (dstLeft2 > 0 && round > width) {
            this.mapOffsetX = (round / 2) - centerX;
            dstLeft2 = (centerX - (round / 2)) + ((int) this.mapOffsetX);
        }
        if (dstLeft2 + round <= width && round > width) {
            this.mapOffsetX = ((width - round) - centerX) + (round / 2);
            dstLeft = (centerX - (round / 2)) + ((int) this.mapOffsetX);
        } else {
            dstLeft = dstLeft2;
        }
        int dstTop2 = (centerY - (round / 2)) + ((int) this.mapOffsetY);
        if (dstTop2 > 0 && round > height) {
            this.mapOffsetY = (round / 2) - centerY;
            dstTop2 = (centerY - (round / 2)) + ((int) this.mapOffsetY);
        }
        if (dstTop2 + round <= height && round > height) {
            this.mapOffsetY = ((height - round) - centerY) + (round / 2);
            dstTop = (centerY - (round / 2)) + ((int) this.mapOffsetY);
        } else {
            dstTop = dstTop2;
        }
        this.bitmapDstRect.set(dstLeft, dstTop, dstLeft + round, round + dstTop);
        this.bitmapSrcRect.set(0, 0, bitmap.getWidth(), bitmap.getHeight());
        canvas.drawBitmap(bitmap, this.bitmapSrcRect, this.bitmapDstRect, this.bitmapPaint);
        SLMinimap.UserLocations locations = this.userLocations;
        if (locations != null) {
            for (Map.Entry<UUID, SLMinimap.UserLocation> entry : locations.getUserPositions().entrySet()) {
                drawUserMark(entry.getValue().getLocation(), canvas, this.userMarkPaint, this.bitmapDstRect, false, Float.NaN, Objects.equal(this.selectedUser, entry.getKey()));
                dstTop = dstTop;
                dstLeft = dstLeft;
                locations = locations;
            }
            SLMinimap.UserLocations locations2 = locations;
            ImmutableVector myPosition = locations2.getMyAvatarPosition();
            if (myPosition != null) {
                drawUserMark(myPosition, canvas, this.userMarkPaint, this.bitmapDstRect, true, locations2.getMyAvatarHeading(), false);
            }
        }
        Rect existingRect = this.lastDrawRect;
        if (existingRect == null) {
            this.lastDrawRect = new Rect(this.bitmapDstRect);
        } else {
            existingRect.set(this.bitmapDstRect);
        }
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        Object systemService = getContext().getSystemService("window");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.view.WindowManager");
        WindowManager windowManager = (WindowManager) systemService;
        Display defaultDisplay = windowManager.getDefaultDisplay();
        defaultDisplay.getSize(this.displaySize);
        int minSize = Math.min(this.displaySize.x, this.displaySize.y);
        if (View.MeasureSpec.getMode(widthMeasureSpec) != 0) {
            minSize = Math.min(minSize, View.MeasureSpec.getSize(widthMeasureSpec));
        }
        if (View.MeasureSpec.getMode(heightMeasureSpec) != 0) {
            minSize = Math.min(minSize, View.MeasureSpec.getSize(heightMeasureSpec));
        }
        setMeasuredDimension(minSize, minSize);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        Intrinsics.checkNotNullParameter(event, "event");
        this.scaleGestureDetector.onTouchEvent(event);
        switch (event.getActionMasked()) {
            case 0:
                this.activePointerId = event.getPointerId(0);
                this.prevTouchX = event.getX();
                this.prevTouchY = event.getY();
                handleTouch(this.prevTouchX, this.prevTouchY);
                return true;
            case 1:
            case 3:
                this.activePointerId = -1;
                return true;
            case 2:
                int pointerIndex = event.findPointerIndex(this.activePointerId);
                float x = event.getX(pointerIndex);
                float y = event.getY(pointerIndex);
                if (!this.scaleGestureDetector.isInProgress()) {
                    float dx = x - this.prevTouchX;
                    float dy = y - this.prevTouchY;
                    this.mapOffsetX += dx;
                    this.mapOffsetY += dy;
                    invalidate();
                }
                this.prevTouchX = x;
                this.prevTouchY = y;
                return true;
            case 4:
            case 5:
            default:
                return true;
            case 6:
                int actionIndex = event.getActionIndex();
                if (event.getPointerId(actionIndex) == this.activePointerId) {
                    int newPointerIndex = actionIndex == 0 ? 1 : 0;
                    this.prevTouchX = event.getX(newPointerIndex);
                    this.prevTouchY = event.getY(newPointerIndex);
                    this.activePointerId = event.getPointerId(newPointerIndex);
                }
                return true;
        }
    }

    public final void setMinimapBitmap(SLMinimap.MinimapBitmap minimapBitmap) {
        if (minimapBitmap == null) {
            Bitmap existing = this.minimapBitmap;
            if (existing != null) {
                existing.recycle();
                this.minimapBitmap = null;
            }
        } else if (this.minimapBitmap == null) {
            this.minimapBitmap = minimapBitmap.makeBitmap();
        } else {
            Bitmap bitmap = this.minimapBitmap;
            Intrinsics.checkNotNull(bitmap);
            minimapBitmap.updateBitmap(bitmap);
        }
        invalidate();
    }

    public final void setOnUserClickListener(OnUserClickListener listener) {
        this.onUserClickListener = listener;
    }

    public final void setSelectedUser(UUID uuid) {
        if (Objects.equal(uuid, this.selectedUser)) {
            return;
        }
        this.selectedUser = uuid;
        invalidate();
    }

    public final void setUserLocations(SLMinimap.UserLocations userLocations) {
        this.userLocations = userLocations;
        invalidate();
    }
}
