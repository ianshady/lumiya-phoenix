package com.lumiyaviewer.lumiya.ui.render;

import android.app.ActivityManager;
import android.graphics.Bitmap;
import android.opengl.GLSurfaceView;
import android.os.Build;
import android.os.Handler;
import android.os.Message;
import android.util.TypedValue;
import com.lumiyaviewer.lumiya.Debug;
import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLDisplay;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.WorldViewRenderer;
import com.lumiyaviewer.lumiya.render.picking.ObjectIntersectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: WorldSurfaceView.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000L\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0012\b\u0007\u0018\u0000 12\u00020\u0001:\u00011B\u0017\b\u0000\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\b\u0010\u000f\u001a\u00020\nH\u0002J\b\u0010\u0010\u001a\u00020\u0011H\u0016J\b\u0010\u0012\u001a\u00020\u0011H\u0016J\u001d\u0010\u0013\u001a\u00020\u00112\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0015H\u0000¢\u0006\u0002\b\u0017J\u000e\u0010\u0018\u001a\u00020\u00112\u0006\u0010\u0019\u001a\u00020\u001aJ\u0015\u0010\u001b\u001a\u00020\u00112\u0006\u0010\u0019\u001a\u00020\u001aH\u0000¢\u0006\u0002\b\u001cJ\u000e\u0010\u001d\u001a\u00020\u00112\u0006\u0010\u0019\u001a\u00020\u001aJ\u0017\u0010\u001e\u001a\u00020\u00112\b\u0010\u001f\u001a\u0004\u0018\u00010 H\u0000¢\u0006\u0002\b!J\u001d\u0010\"\u001a\u00020\u00112\u0006\u0010#\u001a\u00020\n2\u0006\u0010\u0014\u001a\u00020\u0015H\u0000¢\u0006\u0002\b$J\u001d\u0010%\u001a\u00020\u00112\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0015H\u0000¢\u0006\u0002\b&J\u0015\u0010'\u001a\u00020\u00112\u0006\u0010\u0014\u001a\u00020\u0015H\u0000¢\u0006\u0002\b(J\u0015\u0010)\u001a\u00020\u00112\u0006\u0010#\u001a\u00020\nH\u0000¢\u0006\u0002\b*J\u0015\u0010+\u001a\u00020\u00112\u0006\u0010#\u001a\u00020\nH\u0000¢\u0006\u0002\b,J\r\u0010-\u001a\u00020\u0011H\u0000¢\u0006\u0002\b.J\u001d\u0010/\u001a\u00020\u00112\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0015H\u0000¢\u0006\u0002\b0R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\b8\u0002X\u0083\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u00062"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/WorldSurfaceView;", "Landroid/opengl/GLSurfaceView;", "activity", "Lcom/lumiyaviewer/lumiya/ui/render/WorldViewActivity;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "(Lcom/lumiyaviewer/lumiya/ui/render/WorldViewActivity;Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "mHandler", "Landroid/os/Handler;", "ownAvatarHidden", "", "renderer", "Lcom/lumiyaviewer/lumiya/render/WorldViewRenderer;", "supportsGL20", "wantGL20", "getWantGL20", "onPause", "", "onResume", "pickObjectHover", "f", "", "f2", "pickObjectHover$app_debug", "setAvatarCountLimit", "i", "", "setDisplayedHUDid", "setDisplayedHUDid$app_debug", "setDrawDistance", "setDrawPickedObject", "sLObjectInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "setDrawPickedObject$app_debug", "setForcedTime", "z", "setForcedTime$app_debug", "setHUDOffset", "setHUDOffset$app_debug", "setHUDScaleFactor", "setHUDScaleFactor$app_debug", "setIsInteracting", "setIsInteracting$app_debug", "setOwnAvatarHidden", "setOwnAvatarHidden$app_debug", "takeScreenshot", "takeScreenshot$app_debug", "touchHUD", "touchHUD$app_debug", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class WorldSurfaceView extends GLSurfaceView {
    private static final int DEFAULT_FONT_SIZE_SP = 16;
    private final WorldViewActivity activity;
    private final Handler mHandler;
    private boolean ownAvatarHidden;
    private final WorldViewRenderer renderer;
    private final boolean supportsGL20;
    private boolean wantGL20;
    /* BUILD 62: render scale (key gl_render_scale, pushed by
     * WorldViewActivity.onResume through setRenderScale). The EGL
     * surface is fixed at renderScalePercent of the view size and
     * the compositor presents it at full size; the view itself —
     * and every 2D UI element — keeps its full layout size.
     * fixedSurfaceWidth/Height record the size actually set on the
     * holder (-1 = no fixed size ever applied, the build-61
     * default-surface behaviour). */
    private int renderScalePercent = 100;
    private int fixedSurfaceWidth = -1;
    private int fixedSurfaceHeight = -1;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public WorldSurfaceView(WorldViewActivity activity, UserManager userManager) {
        super(activity);
        Intrinsics.checkNotNullParameter(activity, "activity");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.activity = activity;
        this.mHandler = new Handler() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldSurfaceView$mHandler$1
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                Intrinsics.checkNotNullParameter(message, "message");
                switch (message.what) {
                    case 1:
                        Object obj = message.obj;
                        if (obj != null && (obj instanceof ObjectIntersectInfo)) {
                            Debug.Log("UI!!! PICKED OBJECT isAvatar " + ((ObjectIntersectInfo) obj).objInfo.isAvatar() + " local ID " + Integer.toString(((ObjectIntersectInfo) obj).objInfo.getLocalID()));
                            // Own-avatar picks are delivered too: the object panel
                            // carries an own-avatar action (Inventory -> worn items).
                            // The original viewer discarded self-picks here because
                            // the panel then had no self actions at all.
                            WorldSurfaceView.this.activity.handlePickedObject((ObjectIntersectInfo) obj);
                            break;
                        }
                        break;
                    case 2:
                        Object obj2 = message.obj;
                        if (obj2 != null && (obj2 instanceof SLObjectInfo)) {
                            WorldSurfaceView.this.activity.setTouchedObject((SLObjectInfo) obj2);
                            break;
                        }
                        break;
                    case 3:
                        WorldSurfaceView.this.activity.rendererSurfaceCreated();
                        break;
                    case 4:
                        WorldSurfaceView.this.activity.rendererShaderCompileError();
                        break;
                    case 5:
                        Object obj3 = message.obj;
                        if (obj3 instanceof Bitmap) {
                            WorldSurfaceView.this.activity.processScreenshot((Bitmap) obj3);
                        }
                        break;
                    case 6:
                        // BUILD 9.1-diag (touch model): a
                        // single-tap pick result. Unlike
                        // message 1, a miss IS delivered --
                        // obj is null -- because the tap
                        // routing decides interact vs
                        // deselect from the outcome.
                        Object obj6 = message.obj;
                        WorldSurfaceView.this.activity.handleTapPickResult(
                                obj6 instanceof ObjectIntersectInfo
                                        ? (ObjectIntersectInfo) obj6 : null);
                        break;
                }
            }
        };
        int applyDimension = (int) TypedValue.applyDimension(2, 16.0f, getResources().getDisplayMetrics());
        Object systemService = getContext().getSystemService("activity");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.ActivityManager");
        this.supportsGL20 = ((ActivityManager) systemService).getDeviceConfigurationInfo().reqGlEsVersion >= 131072;
        if (Debug.isDebugBuild()) {
            setDebugFlags(3);
        }
        this.wantGL20 = getWantGL20();
        Debug.Printf("WorldSurfaceView: API level %d, wantGL20 %s", Integer.valueOf(Build.VERSION.SDK_INT), this.wantGL20 ? "yes" : "no");
        if (this.wantGL20) {
            setEGLContextClientVersion(2);
        }
        if (this.wantGL20) {
            setPreserveEGLContextOnPause(true);
        }
        /* BUILD 9.5-diag (Desk A, Marcus launch-fallback):
         * no EGLConfigChooser was ever set, so a basic
         * session's config came from GLSurfaceView's default
         * chooser with no renderable-type constraint (client
         * version never set on this path). The 7.9 ES 1.x
         * context attempt then depends on whether the
         * default-chosen config happens to be ES1-renderable
         * on that driver: where it is not (Mali class),
         * creation fails and the fall-through lands in ES3
         * -- blue/blank, exactly Marcus's published-7.9
         * device report. Basic sessions now choose a config
         * that is ES1-renderable by construction; the
         * Advanced path keeps the default chooser untouched. */
        if (!this.wantGL20) {
            setEGLConfigChooser(new BasicEglConfigChooser());
        }
        this.renderer = new WorldViewRenderer(this.mHandler, this.wantGL20, userManager, applyDimension);
        setEGLContextFactory(this.renderer);
        setRenderer(this.renderer);
    }

    private final boolean getWantGL20() {
        if (GlobalOptions.INSTANCE.getInstance().getAdvancedRendering()) {
            return this.supportsGL20;
        }
        return false;
    }

    @Override // android.opengl.GLSurfaceView
    public void onPause() {
        Debug.Log("GLView: onPause () entered.");
        this.renderer.disableDrawing();
        Debug.Log("GLView: calling super.onPause ().");
        super.onPause();
        Debug.Log("GLView: onPause () exiting");
    }

    @Override // android.opengl.GLSurfaceView
    public void onResume() {
        super.onResume();
        if (this.wantGL20 != getWantGL20()) {
            this.activity.rendererAdvancedRenderingChanged();
        } else {
            final WorldViewRenderer worldViewRenderer = this.renderer;
            queueEvent(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldSurfaceView$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    WorldSurfaceView.onResume$lambda$0(worldViewRenderer);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onResume$lambda$0(WorldViewRenderer worldViewRenderer) {
        Intrinsics.checkNotNullParameter(worldViewRenderer, "$worldViewRenderer");
        worldViewRenderer.enableDrawing();
    }

    public final void pickObjectHover$app_debug(float f, float f2) {
        this.renderer.pickObject(toSurfaceX(f), toSurfaceY(f2), this.mHandler);
    }

    /* BUILD 9.1-diag (touch model): the single-tap pick;
     * the result (hit or miss) returns on handler message
     * 6 -- see WorldViewRenderer.pickObjectForTap. */
    public final void pickObjectForTap$app_debug(float f, float f2) {
        this.renderer.pickObjectForTap(toSurfaceX(f), toSurfaceY(f2), this.mHandler);
    }

    /* BUILD 62: the render-scale control's entry point, called from
     * WorldViewActivity.onResume with the RenderSettings value, so
     * a changed setting takes effect on entering the 3D view. Only
     * stores and (if the view is already sized) re-applies the
     * surface size; the renderer is told the percent for its
     * surface/PIX staging line. */
    public final void setRenderScale(int percent) {
        this.renderScalePercent = percent;
        this.renderer.setRenderScalePercent(percent);
        applyRenderScaleSurfaceSize(getWidth(), getHeight());
    }

    @Override // android.view.View
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        applyRenderScaleSurfaceSize(w, h);
    }

    /* BUILD 62: fix the holder's surface at renderScalePercent of
     * the view size (SurfaceHolder.setFixedSize — the surface is
     * rendered at that size and presented scaled to the view).
     * At 100% with no fixed size ever applied this is a no-op, so
     * the default path is build 61's exactly; returning to 100%
     * after a scaled session re-pins the surface at full size,
     * which is the size the default surface would have anyway.
     * The renderer sees the fixed size in onSurfaceChanged and
     * sizes its viewport and FXAA buffers from it, unchanged. */
    private void applyRenderScaleSurfaceSize(int viewW, int viewH) {
        if (viewW <= 0 || viewH <= 0) {
            return;
        }
        if (this.renderScalePercent >= 100 && this.fixedSurfaceWidth < 0) {
            return;
        }
        int targetW = RenderSettings.scaledSurfaceSize(viewW, this.renderScalePercent);
        int targetH = RenderSettings.scaledSurfaceSize(viewH, this.renderScalePercent);
        if (targetW != this.fixedSurfaceWidth || targetH != this.fixedSurfaceHeight) {
            this.fixedSurfaceWidth = targetW;
            this.fixedSurfaceHeight = targetH;
            getHolder().setFixedSize(targetW, targetH);
        }
    }

    /* BUILD 62: pick and HUD-touch coordinates arrive in view
     * pixels but the renderer unprojects against the (possibly
     * scaled) surface viewport — scale them into surface pixels.
     * Identity when no fixed size is in effect. */
    private float toSurfaceX(float x) {
        int vw = getWidth();
        return (this.fixedSurfaceWidth > 0 && vw > 0) ? x * this.fixedSurfaceWidth / vw : x;
    }

    private float toSurfaceY(float y) {
        int vh = getHeight();
        return (this.fixedSurfaceHeight > 0 && vh > 0) ? y * this.fixedSurfaceHeight / vh : y;
    }

    public final void setAvatarCountLimit(int i) {
        this.renderer.setAvatarCountLimit(i);
    }

    /* BUILD 9.120 restore fix passthrough. */
    public final void forceAvatarTierRefresh() {
        this.renderer.forceAvatarTierRefresh();
    }

    /* BUILD 9.22: the frame-cap control's entry point, called
     * from WorldViewActivity.onResume with the RenderSettings
     * value, so a changed setting takes effect on entering
     * the 3D view. */
    public final void setFrameCap(int cap) {
        this.renderer.setFrameCapFps(cap);
    }

    /* BUILD 9.82 ZeroFG phase 1: presenter gate + sink attach.
     * wantGL20 implies Advanced rendering with an ES3 context in
     * practice (renderer createContext requires ES3 on this path),
     * which the AHB blit copy needs. Sink attach/detach runs on the
     * GL thread via queueEvent like the other renderer pushes. */
    public final boolean isWantGL20() {
        return this.wantGL20;
    }

    public final void setZeroFgFrameSink(
            final com.lumiyaviewer.lumiya.render.ZeroFgFrameSink sink) {
        setZeroFgFrameSink(sink, null);
    }

    /* BUILD 9.83: onDetached runs on the GL thread after the sink is
     * detached and its GL resources/swap interval restored, so the
     * controller can close the native presenter without racing a
     * GL-thread submit into freed native state. */
    public final void setZeroFgFrameSink(
            final com.lumiyaviewer.lumiya.render.ZeroFgFrameSink sink,
            final Runnable onDetached) {
        queueEvent(new Runnable() {
            @Override
            public void run() {
                WorldSurfaceView.this.renderer.setZeroFgFrameSink(sink);
                if (onDetached != null) {
                    onDetached.run();
                }
            }
        });
    }

    /* BUILD 9.46: FPS counter overlay's read of the
     * renderer's 10-frame estimate. */
    public final float getCurrentFps() {
        return this.renderer.getCurrentFps();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setDisplayedHUDid$lambda$1(WorldSurfaceView this$0, int $i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.renderer.setDisplayedHUDid($i);
    }

    public final void setDisplayedHUDid$app_debug(final int i) {
        queueEvent(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldSurfaceView$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                WorldSurfaceView.setDisplayedHUDid$lambda$1(WorldSurfaceView.this, i);
            }
        });
    }

    public final void setDrawDistance(int i) {
        this.renderer.setDrawDistance(i);
    }

    /* BUILD 39 (release line): scene store accessor for texture refresh. */
    public final com.lumiyaviewer.lumiya.render.DrawableStore getDrawableStore() {
        return this.renderer.getDrawableStore();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setDrawPickedObject$lambda$2(WorldSurfaceView this$0, SLObjectInfo $sLObjectInfo) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.renderer.setDrawPickedObject($sLObjectInfo);
    }

    public final void setDrawPickedObject$app_debug(final SLObjectInfo sLObjectInfo) {
        queueEvent(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldSurfaceView$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                WorldSurfaceView.setDrawPickedObject$lambda$2(WorldSurfaceView.this, sLObjectInfo);
            }
        });
    }

    public final void setForcedTime$app_debug(boolean z, float f) {
        this.renderer.setForcedTime(z, f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setHUDOffset$lambda$3(WorldSurfaceView this$0, float $f, float $f2) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.renderer.setHUDOffset($f, $f2);
    }

    public final void setHUDOffset$app_debug(final float f, final float f2) {
        queueEvent(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldSurfaceView$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                WorldSurfaceView.setHUDOffset$lambda$3(WorldSurfaceView.this, f, f2);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setHUDScaleFactor$lambda$4(WorldSurfaceView this$0, float $f) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.renderer.setHUDScaleFactor($f);
    }

    public final void setHUDScaleFactor$app_debug(final float f) {
        queueEvent(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldSurfaceView$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() {
                WorldSurfaceView.setHUDScaleFactor$lambda$4(WorldSurfaceView.this, f);
            }
        });
    }

    public final void setIsInteracting$app_debug(boolean z) {
        this.renderer.setIsInteracting(z);
    }

    public final void setOwnAvatarHidden$app_debug(final boolean z) {
        if (this.ownAvatarHidden != z) {
            this.ownAvatarHidden = z;
            queueEvent(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldSurfaceView$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    WorldSurfaceView.setOwnAvatarHidden$lambda$5(WorldSurfaceView.this, z);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setOwnAvatarHidden$lambda$5(WorldSurfaceView this$0, boolean $z) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.renderer.setOwnAvatarHidden($z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void takeScreenshot$lambda$6(WorldSurfaceView this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.renderer.requestScreenshot(this$0.mHandler);
    }

    public final void takeScreenshot$app_debug() {
        queueEvent(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldSurfaceView$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                WorldSurfaceView.takeScreenshot$lambda$6(WorldSurfaceView.this);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void touchHUD$lambda$7(WorldSurfaceView this$0, float $f, float $f2) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.renderer.touchHUD($f, $f2, this$0.mHandler);
    }

    public final void touchHUD$app_debug(final float f, final float f2) {
        /* BUILD 62: HUD touch coordinates are view pixels; the
         * renderer's HUD unprojection runs in surface pixels (see
         * toSurfaceX). Corrected here, before queueing. */
        final float sx = toSurfaceX(f);
        final float sy = toSurfaceY(f2);
        queueEvent(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldSurfaceView$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                WorldSurfaceView.touchHUD$lambda$7(WorldSurfaceView.this, sx, sy);
            }
        });
    }

    /* BUILD 9.5-diag: basic-session EGL config choice.
     * Seam methods are static for the rig. */
    static boolean isBasicConfig(int renderableType, int surfaceType,
            int depthSize) {
        return (renderableType & 1) != 0          // EGL_OPENGL_ES_BIT
                && (surfaceType & 4) != 0          // EGL_WINDOW_BIT
                && depthSize >= 16;
    }

    static int basicConfigScore(int red, int green, int blue,
            int alpha, int depth, int stencil) {
        int score = 0;
        if (red >= 8 && green >= 8 && blue >= 8) score += 4;
        if (alpha >= 8) score += 2;
        if (depth >= 24) score += 2; else if (depth >= 16) score += 1;
        if (stencil >= 8) score += 1;
        return score;
    }

    private static final class BasicEglConfigChooser
            implements GLSurfaceView.EGLConfigChooser {
        @Override
        public EGLConfig chooseConfig(EGL10 egl, EGLDisplay display) {
            int[] num = new int[1];
            egl.eglGetConfigs(display, null, 0, num);
            EGLConfig[] configs = new EGLConfig[num[0]];
            egl.eglGetConfigs(display, configs, num[0], num);
            int[] v = new int[1];
            EGLConfig best = null;
            int bestScore = -1;
            for (int i = 0; i < num[0]; i++) {
                EGLConfig c = configs[i];
                if (c == null) continue;
                int renderable = attr(egl, display, c, 12352, v);
                int surface = attr(egl, display, c, 12339, v);
                int depth = attr(egl, display, c, EGL10.EGL_DEPTH_SIZE, v);
                if (!isBasicConfig(renderable, surface, depth)) continue;
                int red = attr(egl, display, c, EGL10.EGL_RED_SIZE, v);
                int green = attr(egl, display, c, EGL10.EGL_GREEN_SIZE, v);
                int blue = attr(egl, display, c, EGL10.EGL_BLUE_SIZE, v);
                int alpha = attr(egl, display, c, EGL10.EGL_ALPHA_SIZE, v);
                int stencil = attr(egl, display, c, EGL10.EGL_STENCIL_SIZE, v);
                int score = basicConfigScore(red, green, blue, alpha,
                        depth, stencil);
                if (score > bestScore) {
                    bestScore = score;
                    best = c;
                }
            }
            if (best != null) return best;
            /* No ES1-renderable window config on this driver:
             * fall back to the first config (previous
             * behaviour). */
            return num[0] > 0 ? configs[0] : null;
        }

        private static int attr(EGL10 egl, EGLDisplay display,
                EGLConfig config, int attribute, int[] out) {
            return egl.eglGetConfigAttrib(display, config, attribute, out)
                    ? out[0] : 0;
        }
    }
}
