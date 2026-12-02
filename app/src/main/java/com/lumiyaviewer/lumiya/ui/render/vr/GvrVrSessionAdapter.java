package com.lumiyaviewer.lumiya.ui.render.vr;

import android.app.Activity;
import android.view.View;
import com.google.vr.sdk.base.Eye;
import com.google.vr.sdk.base.GvrView;
import com.google.vr.sdk.base.HeadTransform;
import com.google.vr.sdk.base.Viewport;
import com.google.vr.sdk.controller.Controller;
import com.google.vr.sdk.controller.ControllerManager;
import com.lumiyaviewer.lumiya.Debug;
import javax.microedition.khronos.egl.EGLConfig;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GvrVrSessionAdapter.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000n\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0000\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ\b\u0010\u0015\u001a\u00020\u0016H\u0016J\b\u0010\u0017\u001a\u00020\u0018H\u0016J\b\u0010\u0019\u001a\u00020\tH\u0016J\b\u0010\u001a\u001a\u00020\u001bH\u0016J\b\u0010\u001c\u001a\u00020\u001bH\u0016J\b\u0010\u001d\u001a\u00020\u001bH\u0016J\b\u0010\u001e\u001a\u00020\u001bH\u0016J\b\u0010\u001f\u001a\u00020\u001bH\u0016J\b\u0010 \u001a\u00020\u001bH\u0016J\u0010\u0010!\u001a\u00020\u001b2\u0006\u0010\u0006\u001a\u00020\u0014H\u0016J\u0010\u0010\"\u001a\u00020\u001b2\u0006\u0010\u0006\u001a\u00020#H\u0016J\u0010\u0010$\u001a\u00020\u001b2\u0006\u0010%\u001a\u00020&H\u0016J\u0010\u0010'\u001a\u00020\u001b2\u0006\u0010(\u001a\u00020)H\u0016R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006*"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/vr/GvrVrSessionAdapter;", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession;", "activity", "Landroid/app/Activity;", "runtimeId", "", "listener", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession$Listener;", "asyncReprojectionEnabled", "", "(Landroid/app/Activity;Ljava/lang/String;Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession$Listener;Z)V", "controller", "Lcom/google/vr/sdk/controller/Controller;", "controllerConnectionState", "", "controllerManager", "Lcom/google/vr/sdk/controller/ControllerManager;", "gvrView", "Lcom/google/vr/sdk/base/GvrView;", "inputListener", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession$InputListener;", "getInterpupillaryDistance", "", "getView", "Landroid/view/View;", "hasMagnet", "onDestroy", "", "onPause", "onResume", "onStart", "onStop", "recenterHeadTracker", "setInputListener", "setOnTouchListener", "Landroid/view/View$OnTouchListener;", "setOnTriggerListener", "runnable", "Ljava/lang/Runnable;", "setRenderer", "renderer", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession$Renderer;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GvrVrSessionAdapter implements VrSession {
    private final Controller controller;
    private volatile int controllerConnectionState;
    private final ControllerManager controllerManager;
    private final GvrView gvrView;
    private VrSession.InputListener inputListener;
    private final String runtimeId;

    public GvrVrSessionAdapter(Activity activity, String runtimeId, final VrSession.Listener listener, boolean asyncReprojectionEnabled) {
        Intrinsics.checkNotNullParameter(activity, "activity");
        Intrinsics.checkNotNullParameter(runtimeId, "runtimeId");
        Intrinsics.checkNotNullParameter(listener, "listener");
        this.runtimeId = runtimeId;
        this.gvrView = new GvrView(activity);
        this.gvrView.setDistortionCorrectionEnabled(true);
        this.gvrView.setAsyncReprojectionEnabled(asyncReprojectionEnabled);
        this.controllerManager = new ControllerManager(activity, new ControllerManager.EventListener() { // from class: com.lumiyaviewer.lumiya.ui.render.vr.GvrVrSessionAdapter.1
            @Override // com.google.vr.sdk.controller.ControllerManager.EventListener
            public void onApiStatusChanged(int status) {
                listener.onApiStatusChanged(status);
            }

            @Override // com.google.vr.sdk.controller.ControllerManager.EventListener
            public void onRecentered() {
                listener.onRecentered();
            }
        });
        this.controller = this.controllerManager.getController();
        if (this.controller != null) {
            this.controller.setEventListener(new Controller.EventListener() { // from class: com.lumiyaviewer.lumiya.ui.render.vr.GvrVrSessionAdapter.2
                @Override // com.google.vr.sdk.controller.Controller.EventListener
                public void onConnectionStateChanged(int state) {
                    super.onConnectionStateChanged(state);
                    GvrVrSessionAdapter.this.controllerConnectionState = state;
                    VrSession.InputListener inputListener = GvrVrSessionAdapter.this.inputListener;
                    if (inputListener != null) {
                        inputListener.onConnectionStateChanged(state);
                    }
                }

                @Override // com.google.vr.sdk.controller.Controller.EventListener
                public void onUpdate() {
                    super.onUpdate();
                    Controller ctrl = GvrVrSessionAdapter.this.controller;
                    if (ctrl == null) {
                        return;
                    }
                    ctrl.update();
                    VrSession.InputListener inputListener = GvrVrSessionAdapter.this.inputListener;
                    if (inputListener != null) {
                        inputListener.onInputUpdated(new VrInputState(ctrl.appButtonState, ctrl.isTouching, ctrl.touch.x, ctrl.touch.y, GvrVrSessionAdapter.this.controllerConnectionState));
                    }
                }
            });
        } else {
            Debug.Printf("VR runtime: %s controller manager returned null controller", this.runtimeId);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession
    public View getView() {
        return this.gvrView;
    }

    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession
    public void setRenderer(final VrSession.Renderer renderer) {
        Intrinsics.checkNotNullParameter(renderer, "renderer");
        this.gvrView.setRenderer(new GvrView.StereoRenderer() { // from class: com.lumiyaviewer.lumiya.ui.render.vr.GvrVrSessionAdapter.setRenderer.1
            @Override // com.google.vr.sdk.base.GvrView.StereoRenderer
            public void onNewFrame(final HeadTransform headTransform) {
                Intrinsics.checkNotNullParameter(headTransform, "headTransform");
                renderer.onNewFrame(new VrPose() { // from class: com.lumiyaviewer.lumiya.ui.render.vr.GvrVrSessionAdapter$setRenderer$1$onNewFrame$1
                    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrPose
                    public void getQuaternion(float[] out, int offset) {
                        Intrinsics.checkNotNullParameter(out, "out");
                        headTransform.getQuaternion(out, offset);
                    }

                    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrPose
                    public void getTranslation(float[] out, int offset) {
                        Intrinsics.checkNotNullParameter(out, "out");
                        headTransform.getTranslation(out, offset);
                    }

                    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrPose
                    public void getHeadView(float[] out, int offset) {
                        Intrinsics.checkNotNullParameter(out, "out");
                        headTransform.getHeadView(out, offset);
                    }

                    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrPose
                    public void getEulerAngles(float[] out, int offset) {
                        Intrinsics.checkNotNullParameter(out, "out");
                        headTransform.getEulerAngles(out, offset);
                    }

                    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrPose
                    public void getRightVector(float[] out, int offset) {
                        Intrinsics.checkNotNullParameter(out, "out");
                        headTransform.getRightVector(out, offset);
                    }
                });
            }

            @Override // com.google.vr.sdk.base.GvrView.StereoRenderer
            public void onDrawEye(final Eye eye) {
                Intrinsics.checkNotNullParameter(eye, "eye");
                renderer.onDrawEye(new VrEye() { // from class: com.lumiyaviewer.lumiya.ui.render.vr.GvrVrSessionAdapter$setRenderer$1$onDrawEye$1
                    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrEye
                    public int getType() {
                        return eye.getType() == 1 ? 0 : 1;
                    }

                    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrEye
                    public void getViewport(int[] out, int offset) {
                        Intrinsics.checkNotNullParameter(out, "out");
                        eye.getViewport().getAsArray(out, offset);
                    }

                    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrEye
                    public float[] getPerspective(float near, float far) {
                        float[] perspective = eye.getPerspective(near, far);
                        Intrinsics.checkNotNullExpressionValue(perspective, "getPerspective(...)");
                        return perspective;
                    }

                    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrEye
                    public boolean isProjectionChanged() {
                        return eye.getProjectionChanged();
                    }
                });
            }

            @Override // com.google.vr.sdk.base.GvrView.StereoRenderer
            public void onFinishFrame(Viewport viewport) {
                Intrinsics.checkNotNullParameter(viewport, "viewport");
                renderer.onFinishFrame();
            }

            @Override // com.google.vr.sdk.base.GvrView.StereoRenderer
            public void onSurfaceChanged(int width, int height) {
                renderer.onSurfaceChanged(width, height);
            }

            @Override // com.google.vr.sdk.base.GvrView.StereoRenderer
            public void onSurfaceCreated(EGLConfig config) {
                Intrinsics.checkNotNullParameter(config, "config");
                renderer.onSurfaceCreated(config);
            }

            @Override // com.google.vr.sdk.base.GvrView.StereoRenderer
            public void onRendererShutdown() {
                renderer.onRendererShutdown();
            }
        });
    }

    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession
    public void setOnTriggerListener(Runnable runnable) {
        Intrinsics.checkNotNullParameter(runnable, "runnable");
        this.gvrView.setOnCardboardTriggerListener(runnable);
    }

    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession
    public void setOnTouchListener(View.OnTouchListener listener) {
        Intrinsics.checkNotNullParameter(listener, "listener");
        this.gvrView.setOnTouchListener(listener);
    }

    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession
    public void setInputListener(VrSession.InputListener listener) {
        Intrinsics.checkNotNullParameter(listener, "listener");
        this.inputListener = listener;
    }

    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession
    public void onStart() {
        this.controllerManager.start();
    }

    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession
    public void onStop() {
        this.controllerManager.stop();
    }

    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession
    public void onResume() {
        this.gvrView.onResume();
    }

    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession
    public void onPause() {
        this.gvrView.onPause();
    }

    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession
    public void onDestroy() {
        this.gvrView.setOnCardboardTriggerListener(null);
        this.gvrView.shutdown();
    }

    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession
    public void recenterHeadTracker() {
        this.gvrView.recenterHeadTracker();
    }

    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession
    public float getInterpupillaryDistance() {
        return this.gvrView.getInterpupillaryDistance();
    }

    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession
    public boolean hasMagnet() {
        return this.gvrView.getGvrViewerParams().getHasMagnet();
    }
}
