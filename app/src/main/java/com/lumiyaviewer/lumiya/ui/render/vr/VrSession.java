package com.lumiyaviewer.lumiya.ui.render.vr;

import android.view.View;
import androidx.core.app.NotificationCompat;
import javax.microedition.khronos.egl.EGLConfig;
import kotlin.Metadata;

/* JADX INFO: compiled from: VrSession.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\bf\u0018\u00002\u00020\u0001:\u0003\u001a\u001b\u001cJ\b\u0010\u0002\u001a\u00020\u0003H&J\b\u0010\u0004\u001a\u00020\u0005H&J\b\u0010\u0006\u001a\u00020\u0007H&J\b\u0010\b\u001a\u00020\tH&J\b\u0010\n\u001a\u00020\tH&J\b\u0010\u000b\u001a\u00020\tH&J\b\u0010\f\u001a\u00020\tH&J\b\u0010\r\u001a\u00020\tH&J\b\u0010\u000e\u001a\u00020\tH&J\u0010\u0010\u000f\u001a\u00020\t2\u0006\u0010\u0010\u001a\u00020\u0011H&J\u0010\u0010\u0012\u001a\u00020\t2\u0006\u0010\u0010\u001a\u00020\u0013H&J\u0010\u0010\u0014\u001a\u00020\t2\u0006\u0010\u0015\u001a\u00020\u0016H&J\u0010\u0010\u0017\u001a\u00020\t2\u0006\u0010\u0018\u001a\u00020\u0019H&¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession;", "", "getInterpupillaryDistance", "", "getView", "Landroid/view/View;", "hasMagnet", "", "onDestroy", "", "onPause", "onResume", "onStart", "onStop", "recenterHeadTracker", "setInputListener", "listener", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession$InputListener;", "setOnTouchListener", "Landroid/view/View$OnTouchListener;", "setOnTriggerListener", "runnable", "Ljava/lang/Runnable;", "setRenderer", "renderer", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession$Renderer;", "InputListener", "Listener", "Renderer", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface VrSession {

    /* JADX INFO: compiled from: VrSession.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J\u0010\u0010\u0006\u001a\u00020\u00032\u0006\u0010\u0007\u001a\u00020\bH&¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession$InputListener;", "", "onConnectionStateChanged", "", "state", "", "onInputUpdated", "inputState", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrInputState;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface InputListener {
        void onConnectionStateChanged(int state);

        void onInputUpdated(VrInputState inputState);
    }

    /* JADX INFO: compiled from: VrSession.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J\b\u0010\u0006\u001a\u00020\u0003H&¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession$Listener;", "", "onApiStatusChanged", "", NotificationCompat.CATEGORY_STATUS, "", "onRecentered", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface Listener {
        void onApiStatusChanged(int status);

        void onRecentered();
    }

    /* JADX INFO: compiled from: VrSession.kt */
    @Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J\b\u0010\u0006\u001a\u00020\u0003H&J\u0010\u0010\u0007\u001a\u00020\u00032\u0006\u0010\b\u001a\u00020\tH&J\b\u0010\n\u001a\u00020\u0003H&J\u0018\u0010\u000b\u001a\u00020\u00032\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\rH&J\u0010\u0010\u000f\u001a\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u0011H&¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession$Renderer;", "", "onDrawEye", "", "eye", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrEye;", "onFinishFrame", "onNewFrame", "pose", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrPose;", "onRendererShutdown", "onSurfaceChanged", "width", "", "height", "onSurfaceCreated", "config", "Ljavax/microedition/khronos/egl/EGLConfig;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface Renderer {
        void onDrawEye(VrEye eye);

        void onFinishFrame();

        void onNewFrame(VrPose pose);

        void onRendererShutdown();

        void onSurfaceChanged(int width, int height);

        void onSurfaceCreated(EGLConfig config);
    }

    float getInterpupillaryDistance();

    View getView();

    boolean hasMagnet();

    void onDestroy();

    void onPause();

    void onResume();

    void onStart();

    void onStop();

    void recenterHeadTracker();

    void setInputListener(InputListener listener);

    void setOnTouchListener(View.OnTouchListener listener);

    void setOnTriggerListener(Runnable runnable);

    void setRenderer(Renderer renderer);
}
