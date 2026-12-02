package com.google.vr.cardboard;

import android.os.Handler;
import android.view.View;
import android.view.Window;

/* JADX INFO: loaded from: classes19.dex */
public class FullscreenMode {
    private static final int NAVIGATION_BAR_TIMEOUT_MS = 2000;
    private final Window window;

    public FullscreenMode(Window window) {
        this.window = window;
    }

    public void setFullscreenModeFlags() {
        this.window.getDecorView().setSystemUiVisibility(5894);
    }

    private void setImmersiveStickyModeCompat() {
    }

    /* JADX INFO: renamed from: com.google.vr.cardboard.FullscreenMode$1, reason: invalid class name */
    class AnonymousClass1 implements View.OnSystemUiVisibilityChangeListener {
        final /* synthetic */ Handler val$handler;

        AnonymousClass1(final Handler val$handler) {
            this.val$handler = val$handler;
        }

        @Override // android.view.View.OnSystemUiVisibilityChangeListener
        public void onSystemUiVisibilityChange(int i) {
            if ((i & 2) != 0) {
                return;
            }
            this.val$handler.postDelayed(new Runnable() { // from class: com.google.vr.cardboard.FullscreenMode.1.1
                @Override // java.lang.Runnable
                public void run() {
                    FullscreenMode.this.setFullscreenModeFlags();
                }
            }, 2000L);
        }
    }

    public void goFullscreen() {
        setFullscreenModeFlags();
        setImmersiveStickyModeCompat();
    }

    public void onWindowFocusChanged(boolean z) {
        if (z) {
            setFullscreenModeFlags();
        }
    }
}
