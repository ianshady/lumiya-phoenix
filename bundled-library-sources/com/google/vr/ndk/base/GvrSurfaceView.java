package com.google.vr.ndk.base;

import android.content.Context;
import android.opengl.EGL14;
import android.opengl.GLDebugHelper;
import android.opengl.GLSurfaceView;
import android.util.AttributeSet;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import java.io.Writer;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLContext;
import javax.microedition.khronos.egl.EGLDisplay;
import javax.microedition.khronos.egl.EGLSurface;
import javax.microedition.khronos.opengles.GL;
import javax.microedition.khronos.opengles.GL10;

/* JADX INFO: loaded from: classes7.dex */
public class GvrSurfaceView extends SurfaceView implements SurfaceHolder.Callback2 {
    public static final int DEBUG_CHECK_GL_ERROR = 1;
    public static final int DEBUG_LOG_GL_CALLS = 2;
    private static final boolean LOG_ATTACH_DETACH = false;
    private static final boolean LOG_EGL = false;
    private static final boolean LOG_PAUSE_RESUME = false;
    private static final boolean LOG_RENDERER = false;
    private static final boolean LOG_RENDERER_DRAW_FRAME = false;
    private static final boolean LOG_SURFACE = false;
    private static final boolean LOG_THREADS = false;
    public static final int RENDERMODE_CONTINUOUSLY = 1;
    public static final int RENDERMODE_WHEN_DIRTY = 0;
    public static final int SWAPMODE_MANUAL = 2;
    public static final int SWAPMODE_QUEUED = 0;
    public static final int SWAPMODE_SINGLE = 1;
    private static final String TAG = "GvrSurfaceView";
    private int mDebugFlags;
    private boolean mDetached;
    private GLSurfaceView.EGLConfigChooser mEGLConfigChooser;
    private int mEGLContextClientVersion;
    private GLSurfaceView.EGLContextFactory mEGLContextFactory;
    private GLSurfaceView.EGLWindowSurfaceFactory mEGLWindowSurfaceFactory;
    private GLThread mGLThread;
    private GLWrapper mGLWrapper;
    private boolean mPreserveEGLContextOnPause;
    private GLSurfaceView.Renderer mRenderer;
    private final WeakReference<GvrSurfaceView> mThisWeakRef;

    public interface GLWrapper {
        GL wrap(GL gl);
    }

    private abstract class BaseConfigChooser implements GLSurfaceView.EGLConfigChooser {
        protected int[] mConfigSpec;

        abstract EGLConfig chooseConfig(EGL10 egL10, EGLDisplay eglDisplay, EGLConfig[] eglConfigs);

        public BaseConfigChooser(int[] ints) {
            this.mConfigSpec = filterConfigSpec(ints);
        }

        private int[] filterConfigSpec(int[] ints2) {
            if (GvrSurfaceView.this.mEGLContextClientVersion != 2 && GvrSurfaceView.this.mEGLContextClientVersion != 3) {
                return ints2;
            }
            int length = ints2.length;
            int[] ints = new int[length + 2];
            System.arraycopy(ints2, 0, ints, 0, length - 1);
            ints[length - 1] = 12352;
            if (GvrSurfaceView.this.mEGLContextClientVersion != 2) {
                ints[length] = 64;
            } else {
                ints[length] = 4;
            }
            ints[length + 1] = 12344;
            return ints;
        }

        @Override // android.opengl.GLSurfaceView.EGLConfigChooser
        public EGLConfig chooseConfig(EGL10 egL10, EGLDisplay eglDisplay) {
            int[] ints = new int[1];
            if (!egL10.eglChooseConfig(eglDisplay, this.mConfigSpec, null, 0, ints)) {
                throw new IllegalArgumentException("eglChooseConfig failed");
            }
            int i = ints[0];
            if (i <= 0) {
                throw new IllegalArgumentException("No configs match configSpec");
            }
            EGLConfig[] eglConfigs = new EGLConfig[i];
            if (!egL10.eglChooseConfig(eglDisplay, this.mConfigSpec, eglConfigs, i, ints)) {
                throw new IllegalArgumentException("eglChooseConfig#2 failed");
            }
            EGLConfig chooseConfig = chooseConfig(egL10, eglDisplay, eglConfigs);
            if (chooseConfig != null) {
                return chooseConfig;
            }
            throw new IllegalArgumentException("No config chosen");
        }
    }

    private class ComponentSizeChooser extends BaseConfigChooser {
        protected int mAlphaSize;
        protected int mBlueSize;
        protected int mDepthSize;
        protected int mGreenSize;
        protected int mRedSize;
        protected int mStencilSize;
        private int[] mValue;

        public ComponentSizeChooser(int mRedSize, int mGreenSize, int mBlueSize, int mAlphaSize, int mDepthSize, int mStencilSize) {
            super(new int[]{12324, mRedSize, 12323, mGreenSize, 12322, mBlueSize, 12321, mAlphaSize, 12325, mDepthSize, 12326, mStencilSize, 12344});
            this.mValue = new int[1];
            this.mRedSize = mRedSize;
            this.mGreenSize = mGreenSize;
            this.mBlueSize = mBlueSize;
            this.mAlphaSize = mAlphaSize;
            this.mDepthSize = mDepthSize;
            this.mStencilSize = mStencilSize;
        }

        private int findConfigAttrib(EGL10 egL10, EGLDisplay eglDisplay, EGLConfig eglConfig, int i, int i2) {
            return !egL10.eglGetConfigAttrib(eglDisplay, eglConfig, i, this.mValue) ? i2 : this.mValue[0];
        }

        @Override // com.google.vr.ndk.base.GvrSurfaceView.BaseConfigChooser
        public EGLConfig chooseConfig(EGL10 egL10, EGLDisplay eglDisplay, EGLConfig[] eglConfigs) {
            for (EGLConfig eglConfig : eglConfigs) {
                int findConfigAttrib = findConfigAttrib(egL10, eglDisplay, eglConfig, 12325, 0);
                int configAttrib = findConfigAttrib(egL10, eglDisplay, eglConfig, 12326, 0);
                if (findConfigAttrib >= this.mDepthSize && configAttrib >= this.mStencilSize) {
                    int configAttrib2 = findConfigAttrib(egL10, eglDisplay, eglConfig, 12324, 0);
                    int configAttrib3 = findConfigAttrib(egL10, eglDisplay, eglConfig, 12323, 0);
                    int configAttrib4 = findConfigAttrib(egL10, eglDisplay, eglConfig, 12322, 0);
                    int configAttrib5 = findConfigAttrib(egL10, eglDisplay, eglConfig, 12321, 0);
                    if (configAttrib2 == this.mRedSize && configAttrib3 == this.mGreenSize && configAttrib4 == this.mBlueSize && configAttrib5 == this.mAlphaSize) {
                        return eglConfig;
                    }
                }
            }
            return null;
        }
    }

    private class DefaultContextFactory implements GLSurfaceView.EGLContextFactory {
        private static final int EGL_CONTEXT_CLIENT_VERSION = 12440;

        private DefaultContextFactory() {
        }

        @Override // android.opengl.GLSurfaceView.EGLContextFactory
        public EGLContext createContext(EGL10 egL10, EGLDisplay eglDisplay, EGLConfig eglConfig) {
            int[] ints = {EGL_CONTEXT_CLIENT_VERSION, GvrSurfaceView.this.mEGLContextClientVersion, 12344};
            EGLContext eglContext = EGL10.EGL_NO_CONTEXT;
            if (GvrSurfaceView.this.mEGLContextClientVersion == 0) {
                ints = null;
            }
            return egL10.eglCreateContext(eglDisplay, eglConfig, eglContext, ints);
        }

        @Override // android.opengl.GLSurfaceView.EGLContextFactory
        public void destroyContext(EGL10 egL10, EGLDisplay eglDisplay, EGLContext eglContext) {
            if (egL10.eglDestroyContext(eglDisplay, eglContext)) {
                return;
            }
            String valueOf = String.valueOf(eglDisplay);
            String valueOf2 = String.valueOf(eglContext);
            Log.e("DefaultContextFactory", new StringBuilder(String.valueOf(valueOf).length() + 18 + String.valueOf(valueOf2).length()).append("display:").append(valueOf).append(" context: ").append(valueOf2).toString());
            EglHelper.throwEglException("eglDestroyContex", egL10.eglGetError());
        }
    }

    private static class DefaultWindowSurfaceFactory implements GLSurfaceView.EGLWindowSurfaceFactory {
        private DefaultWindowSurfaceFactory() {
        }

        @Override // android.opengl.GLSurfaceView.EGLWindowSurfaceFactory
        public EGLSurface createWindowSurface(EGL10 egL10, EGLDisplay eglDisplay, EGLConfig eglConfig, Object obj) {
            try {
                return egL10.eglCreateWindowSurface(eglDisplay, eglConfig, obj, null);
            } catch (IllegalArgumentException e) {
                Log.e(GvrSurfaceView.TAG, "eglCreateWindowSurface", e);
                return null;
            }
        }

        @Override // android.opengl.GLSurfaceView.EGLWindowSurfaceFactory
        public void destroySurface(EGL10 egL10, EGLDisplay eglDisplay, EGLSurface eglSurface) {
            egL10.eglDestroySurface(eglDisplay, eglSurface);
        }
    }

    private static class EglHelper {
        public static final int EGL_FRONT_BUFFER_AUTO_REFRESH = 12620;
        EGL10 mEgl;
        EGLConfig mEglConfig;
        EGLContext mEglContext;
        EGLDisplay mEglDisplay;
        EGLSurface mEglSurface;
        private WeakReference<GvrSurfaceView> mGvrSurfaceViewWeakRef;

        public EglHelper(WeakReference<GvrSurfaceView> weakReference) {
            this.mGvrSurfaceViewWeakRef = weakReference;
        }

        private void destroySurfaceImp() {
            if (this.mEglSurface == null || this.mEglSurface == EGL10.EGL_NO_SURFACE) {
                return;
            }
            this.mEgl.eglMakeCurrent(this.mEglDisplay, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_CONTEXT);
            GvrSurfaceView gvrSurfaceView = this.mGvrSurfaceViewWeakRef.get();
            if (gvrSurfaceView != null) {
                gvrSurfaceView.mEGLWindowSurfaceFactory.destroySurface(this.mEgl, this.mEglDisplay, this.mEglSurface);
            }
            this.mEglSurface = null;
        }

        public static String formatEglError(String str, int i) {
            String valueOf = String.valueOf(getErrorString(i));
            return new StringBuilder(String.valueOf(str).length() + 9 + String.valueOf(valueOf).length()).append(str).append(" failed: ").append(valueOf).toString();
        }

        private static String getErrorString(int i) {
            switch (i) {
                case 12288:
                    return "EGL_SUCCESS";
                case 12289:
                    return "EGL_NOT_INITIALIZED";
                case 12290:
                    return "EGL_BAD_ACCESS";
                case 12291:
                    return "EGL_BAD_ALLOC";
                case 12292:
                    return "EGL_BAD_ATTRIBUTE";
                case 12293:
                    return "EGL_BAD_CONFIG";
                case 12294:
                    return "EGL_BAD_CONTEXT";
                case 12295:
                    return "EGL_BAD_CURRENT_SURFACE";
                case 12296:
                    return "EGL_BAD_DISPLAY";
                case 12297:
                    return "EGL_BAD_MATCH";
                case 12298:
                    return "EGL_BAD_NATIVE_PIXMAP";
                case 12299:
                    return "EGL_BAD_NATIVE_WINDOW";
                case 12300:
                    return "EGL_BAD_PARAMETER";
                case 12301:
                    return "EGL_BAD_SURFACE";
                case 12302:
                    return "EGL_CONTEXT_LOST";
                default:
                    return getHex(i);
            }
        }

        private static String getHex(int i) {
            String valueOf = String.valueOf(Integer.toHexString(i));
            return valueOf.length() == 0 ? new String("0x") : "0x".concat(valueOf);
        }

        public static void logEglErrorAsWarning(String str, String str2, int i) {
            Log.w(str, formatEglError(str2, i));
        }

        private void throwEglException(String str) {
            throwEglException(str, this.mEgl.eglGetError());
        }

        public static void throwEglException(String str, int i) {
            throw new RuntimeException(formatEglError(str, i));
        }

        GL createGL() {
            GL gl = this.mEglContext.getGL();
            GvrSurfaceView gvrSurfaceView = this.mGvrSurfaceViewWeakRef.get();
            if (gvrSurfaceView != null) {
                if (gvrSurfaceView.mGLWrapper != null) {
                    gl = gvrSurfaceView.mGLWrapper.wrap(gl);
                }
                if ((gvrSurfaceView.mDebugFlags & 3) != 0) {
                    return GLDebugHelper.wrap(gl, (gvrSurfaceView.mDebugFlags & 1) == 0 ? 0 : 1, (gvrSurfaceView.mDebugFlags & 2) == 0 ? null : new LogWriter());
                }
                return gl;
            }
            return gl;
        }

        public boolean createSurface() {
            if (this.mEgl == null) {
                throw new RuntimeException("egl not initialized");
            }
            if (this.mEglDisplay == null) {
                throw new RuntimeException("eglDisplay not initialized");
            }
            if (this.mEglConfig == null) {
                throw new RuntimeException("mEglConfig not initialized");
            }
            destroySurfaceImp();
            GvrSurfaceView gvrSurfaceView = this.mGvrSurfaceViewWeakRef.get();
            if (gvrSurfaceView != null) {
                this.mEglSurface = gvrSurfaceView.mEGLWindowSurfaceFactory.createWindowSurface(this.mEgl, this.mEglDisplay, this.mEglConfig, gvrSurfaceView.getHolder());
            } else {
                this.mEglSurface = null;
            }
            if (this.mEglSurface == null || this.mEglSurface == EGL10.EGL_NO_SURFACE) {
                if (this.mEgl.eglGetError() == 12299) {
                    Log.e("EglHelper", "createWindowSurface returned EGL_BAD_NATIVE_WINDOW.");
                }
                return false;
            }
            if (this.mEgl.eglMakeCurrent(this.mEglDisplay, this.mEglSurface, this.mEglSurface, this.mEglContext)) {
                return true;
            }
            logEglErrorAsWarning("EGLHelper", "eglMakeCurrent", this.mEgl.eglGetError());
            return false;
        }

        public void destroySurface() {
            destroySurfaceImp();
        }

        public void finish() {
            if (this.mEglContext != null) {
                GvrSurfaceView gvrSurfaceView = this.mGvrSurfaceViewWeakRef.get();
                if (gvrSurfaceView != null) {
                    gvrSurfaceView.mEGLContextFactory.destroyContext(this.mEgl, this.mEglDisplay, this.mEglContext);
                }
                this.mEglContext = null;
            }
            if (this.mEglDisplay == null) {
                return;
            }
            this.mEgl.eglTerminate(this.mEglDisplay);
            this.mEglDisplay = null;
        }

        public void setEglSurfaceAttrib(int i, int i2) {
            if (EGL14.eglSurfaceAttrib(EGL14.eglGetCurrentDisplay(), EGL14.eglGetCurrentSurface(12377), i, i2)) {
                return;
            }
            Log.e("EglHelper", new StringBuilder(66).append("eglSurfaceAttrib() failed. attribute=").append(i).append(" value=").append(i2).toString());
        }

        public void start() {
            this.mEgl = (EGL10) EGLContext.getEGL();
            this.mEglDisplay = this.mEgl.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY);
            if (this.mEglDisplay == EGL10.EGL_NO_DISPLAY) {
                throw new RuntimeException("eglGetDisplay failed");
            }
            if (!this.mEgl.eglInitialize(this.mEglDisplay, new int[2])) {
                throw new RuntimeException("eglInitialize failed");
            }
            GvrSurfaceView gvrSurfaceView = this.mGvrSurfaceViewWeakRef.get();
            if (gvrSurfaceView != null) {
                this.mEglConfig = gvrSurfaceView.mEGLConfigChooser.chooseConfig(this.mEgl, this.mEglDisplay);
                this.mEglContext = gvrSurfaceView.mEGLContextFactory.createContext(this.mEgl, this.mEglDisplay, this.mEglConfig);
            } else {
                this.mEglConfig = null;
                this.mEglContext = null;
            }
            if (this.mEglContext == null || this.mEglContext == EGL10.EGL_NO_CONTEXT) {
                this.mEglContext = null;
                throwEglException("createContext");
            }
            this.mEglSurface = null;
        }

        public int swap() {
            if (this.mEgl.eglSwapBuffers(this.mEglDisplay, this.mEglSurface)) {
                return 12288;
            }
            return this.mEgl.eglGetError();
        }
    }

    static class GLThread extends Thread {
        private EglHelper mEglHelper;
        private boolean mExited;
        private boolean mFinishedCreatingEglSurface;
        private WeakReference<GvrSurfaceView> mGvrSurfaceViewWeakRef;
        private boolean mHasSurface;
        private boolean mHaveEglContext;
        private boolean mHaveEglSurface;
        private boolean mPaused;
        private boolean mRenderComplete;
        private boolean mRequestPaused;
        private boolean mShouldExit;
        private boolean mShouldReleaseEglContext;
        private boolean mSurfaceIsBad;
        private boolean mWaitingForSurface;
        private ArrayList<Runnable> mEventQueue = new ArrayList<>();
        private boolean mSizeChanged = true;
        private final GLThreadManager mGLThreadManager = new GLThreadManager();
        private int mWidth = 0;
        private int mHeight = 0;
        private boolean mRequestRender = true;
        private int mRenderMode = 1;
        private int mRequestedSwapMode = 0;
        private boolean mWantRenderNotification = false;

        private static class GLThreadManager {
            private static final String TAG = "GLThreadManager";

            private GLThreadManager() {
            }

            public void releaseEglContextLocked(GLThread glThread) {
                notifyAll();
            }

            public synchronized void threadExiting(GLThread glThread) {
                glThread.mExited = true;
                notifyAll();
            }
        }

        GLThread(WeakReference<GvrSurfaceView> weakReference) {
            this.mGvrSurfaceViewWeakRef = weakReference;
        }

        /* JADX WARN: Code duplicated, block: B:216:0x02af  */
        /* JADX WARN: Code duplicated, block: B:254:0x00f5 A[EXC_TOP_SPLITTER, SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:258:0x02cc A[EXC_TOP_SPLITTER, SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:288:0x0121 A[SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:290:0x02b1 A[SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:66:0x00eb A[Catch: all -> 0x02b9, TRY_LEAVE, TryCatch #17 {all -> 0x02b9, blocks: (B:20:0x0042, B:21:0x0050, B:23:0x0059, B:24:0x0066, B:26:0x006a, B:28:0x0076, B:30:0x0080, B:32:0x0084, B:34:0x0089, B:36:0x008d, B:38:0x0097, B:43:0x00a2, B:44:0x00a5, B:46:0x00a9, B:48:0x00ad, B:50:0x00b1, B:51:0x00b4, B:52:0x00bf, B:54:0x00c3, B:56:0x00c7, B:58:0x00d1, B:64:0x00e5, B:66:0x00eb, B:70:0x00f5, B:72:0x00fc, B:77:0x0106, B:78:0x010c), top: B:268:0x0042, inners: #10 }] */
        /* JADX WARN: Code duplicated, block: B:68:0x00ef A[DONT_INVERT] */
        /* JADX WARN: Code duplicated, block: B:69:0x00f1  */
        /* JADX WARN: Code duplicated, block: B:79:0x010d  */
        /* JADX WARN: Code duplicated, block: B:89:0x0125 A[Catch: all -> 0x02c2, TryCatch #2 {all -> 0x02c2, blocks: (B:8:0x0029, B:222:0x02c0, B:80:0x010f, B:82:0x0113, B:84:0x0117, B:85:0x011d, B:87:0x0121, B:89:0x0125, B:90:0x0133, B:93:0x0140, B:97:0x0147, B:217:0x02b1, B:74:0x00ff), top: B:240:0x010f }] */
        /* JADX WARN: Code duplicated, block: B:92:0x013f  */
        /* JADX WARN: Code duplicated, block: B:95:0x0144  */
        /* JADX WARN: Code duplicated, block: B:96:0x0146  */
        private void guardedRun() throws Throwable {
            GL10 gl;
            boolean createEglContext = false;
            boolean createEglContext2 = false;
            boolean createEglSurface = false;
            GL10 gl2;
            boolean z;
            this.mEglHelper = new EglHelper(this.mGvrSurfaceViewWeakRef);
            this.mHaveEglContext = false;
            this.mHaveEglSurface = false;
            this.mWantRenderNotification = false;
            GL10 gl3 = null;
            boolean createEglContext3 = false;
            boolean createEglSurface2 = false;
            boolean createGlInterface = false;
            boolean lostEglContext = false;
            boolean sizeChanged = false;
            boolean wantRenderNotification = false;
            boolean doRenderNotification = false;
            boolean askedToReleaseEglContext = false;
            int width = 0;
            int height = 0;
            int swapMode = 0;
            boolean swapModeChanged = false;
            Runnable event = null;
            Throwable thPending = null;
            while (true) {
                GL10 gl4 = gl3;
                try {
                    synchronized (this.mGLThreadManager) {
                        while (true) {
                            try {
                                if (this.mShouldExit) {
                                    synchronized (this.mGLThreadManager) {
                                        stopEglSurfaceLocked();
                                        stopEglContextLocked();
                                    }
                                    return;
                                }
                                boolean createEglContext4 = createEglContext3;
                                if (this.mEventQueue.isEmpty()) {
                                    boolean z2 = this.mPaused;
                                    boolean pausing = false;
                                    boolean pausing2 = this.mRequestPaused;
                                    if (z2 != pausing2) {
                                        boolean pausing3 = this.mRequestPaused;
                                        this.mPaused = this.mRequestPaused;
                                        this.mGLThreadManager.notifyAll();
                                        pausing = pausing3;
                                    }
                                    boolean pausing4 = this.mShouldReleaseEglContext;
                                    if (pausing4) {
                                        stopEglSurfaceLocked();
                                        stopEglContextLocked();
                                        this.mShouldReleaseEglContext = false;
                                        askedToReleaseEglContext = true;
                                    }
                                    if (lostEglContext) {
                                        stopEglSurfaceLocked();
                                        stopEglContextLocked();
                                        lostEglContext = false;
                                    }
                                    if (pausing && this.mHaveEglSurface) {
                                        stopEglSurfaceLocked();
                                    }
                                    if (pausing && this.mHaveEglContext) {
                                        GvrSurfaceView view = this.mGvrSurfaceViewWeakRef.get();
                                        boolean preserveEglContext = view != null && view.mPreserveEGLContextOnPause;
                                        if (!preserveEglContext) {
                                            stopEglContextLocked();
                                        }
                                    }
                                    if (!this.mHasSurface && !this.mWaitingForSurface) {
                                        if (this.mHaveEglSurface) {
                                            stopEglSurfaceLocked();
                                        }
                                        this.mWaitingForSurface = true;
                                        this.mSurfaceIsBad = false;
                                        this.mGLThreadManager.notifyAll();
                                    }
                                    if (this.mHasSurface && this.mWaitingForSurface) {
                                        this.mWaitingForSurface = false;
                                        this.mGLThreadManager.notifyAll();
                                    }
                                    if (doRenderNotification) {
                                        this.mWantRenderNotification = false;
                                        try {
                                            this.mRenderComplete = true;
                                            this.mGLThreadManager.notifyAll();
                                            doRenderNotification = false;
                                            if (readyToDraw()) {
                                                if (!this.mHaveEglContext) {
                                                    createEglContext3 = createEglContext4;
                                                } else if (askedToReleaseEglContext) {
                                                    askedToReleaseEglContext = false;
                                                    createEglContext3 = createEglContext4;
                                                } else {
                                                    try {
                                                        this.mEglHelper.start();
                                                        this.mHaveEglContext = true;
                                                        createEglContext3 = true;
                                                        this.mGLThreadManager.notifyAll();
                                                    } catch (RuntimeException e) {
                                                        this.mGLThreadManager.releaseEglContextLocked(this);
                                                        throw e;
                                                    }
                                                }
                                                try {
                                                    if (this.mHaveEglContext && !this.mHaveEglSurface) {
                                                        this.mHaveEglSurface = true;
                                                        createEglSurface2 = true;
                                                        createGlInterface = true;
                                                        sizeChanged = true;
                                                    }
                                                    if (this.mHaveEglSurface) {
                                                        if (this.mSizeChanged) {
                                                            sizeChanged = true;
                                                            width = this.mWidth;
                                                            height = this.mHeight;
                                                            this.mWantRenderNotification = true;
                                                            createEglSurface2 = true;
                                                            this.mSizeChanged = false;
                                                        }
                                                        this.mRequestRender = false;
                                                        this.mGLThreadManager.notifyAll();
                                                        if (this.mWantRenderNotification) {
                                                            wantRenderNotification = true;
                                                        }
                                                        if (this.mRequestedSwapMode != swapMode) {
                                                            z = true;
                                                        } else {
                                                            z = false;
                                                        }
                                                        swapModeChanged = z;
                                                        int swapMode2 = this.mRequestedSwapMode;
                                                        swapMode = swapMode2;
                                                    }
                                                } catch (Throwable th) {
                                                    th = th;
                                                }
                                            } else {
                                                createEglContext3 = createEglContext4;
                                            }
                                            this.mGLThreadManager.wait();
                                        } catch (Throwable th2) {
                                            thPending = th2;
                                        }
                                    } else {
                                        if (readyToDraw()) {
                                            if (!this.mHaveEglContext) {
                                                createEglContext3 = createEglContext4;
                                            } else if (askedToReleaseEglContext) {
                                                askedToReleaseEglContext = false;
                                                createEglContext3 = createEglContext4;
                                            } else {
                                                this.mEglHelper.start();
                                                this.mHaveEglContext = true;
                                                createEglContext3 = true;
                                                this.mGLThreadManager.notifyAll();
                                            }
                                            if (this.mHaveEglContext) {
                                                this.mHaveEglSurface = true;
                                                createEglSurface2 = true;
                                                createGlInterface = true;
                                                sizeChanged = true;
                                            }
                                            if (this.mHaveEglSurface) {
                                                if (this.mSizeChanged) {
                                                    sizeChanged = true;
                                                    width = this.mWidth;
                                                    height = this.mHeight;
                                                    this.mWantRenderNotification = true;
                                                    createEglSurface2 = true;
                                                    this.mSizeChanged = false;
                                                }
                                                this.mRequestRender = false;
                                                this.mGLThreadManager.notifyAll();
                                                if (this.mWantRenderNotification) {
                                                    wantRenderNotification = true;
                                                }
                                                if (this.mRequestedSwapMode != swapMode) {
                                                    z = true;
                                                } else {
                                                    z = false;
                                                }
                                                swapModeChanged = z;
                                                int swapMode3 = this.mRequestedSwapMode;
                                                swapMode = swapMode3;
                                            }
                                        } else {
                                            createEglContext3 = createEglContext4;
                                        }
                                        this.mGLThreadManager.wait();
                                    }
                                    synchronized (this.mGLThreadManager) {
                                        stopEglSurfaceLocked();
                                        stopEglContextLocked();
                                    }
                                }
                                try {
                                    Runnable event2 = this.mEventQueue.remove(0);
                                    event = event2;
                                    createEglContext3 = createEglContext4;
                                } catch (Throwable th3) {
                                    thPending = th3;
                                }
                            } catch (Throwable th4) {
                                thPending = th4;
                            }
                            if (thPending != null) {
                                throw thPending;
                            }
                    break;
                        }
                    }
                    if (event != null) {
                        event.run();
                        event = null;
                        gl3 = gl4;
                    } else {
                        if (createEglSurface2) {
                            if (this.mEglHelper.createSurface()) {
                                synchronized (this.mGLThreadManager) {
                                    this.mFinishedCreatingEglSurface = true;
                                    this.mGLThreadManager.notifyAll();
                                }
                                createEglSurface2 = false;
                                swapMode = 0;
                            } else {
                                synchronized (this.mGLThreadManager) {
                                    this.mFinishedCreatingEglSurface = true;
                                    this.mSurfaceIsBad = true;
                                    this.mGLThreadManager.notifyAll();
                                }
                                gl3 = gl4;
                            }
                            thPending = thPending;
                            gl = gl4;
                            synchronized (this.mGLThreadManager) {
                                stopEglSurfaceLocked();
                                stopEglContextLocked();
                                throw thPending;
                            }
                        }
                        if (createGlInterface) {
                            GL10 gl5 = (GL10) this.mEglHelper.createGL();
                            createGlInterface = false;
                            gl = gl5;
                        } else {
                            gl = gl4;
                        }
                        if (createEglContext3) {
                            try {
                                GvrSurfaceView view2 = this.mGvrSurfaceViewWeakRef.get();
                                if (view2 != null) {
                                    TraceCompat.beginSection("onSurfaceCreated");
                                    try {
                                        createEglContext = createEglContext3;
                                        try {
                                            view2.mRenderer.onSurfaceCreated(gl, this.mEglHelper.mEglConfig);
                                            try {
                                                TraceCompat.endSection();
                                            } catch (Throwable th5) {
                                                thPending = th5;
                                            }
                                        } catch (Throwable th6) {
                                            thPending = th6;
                                            TraceCompat.endSection();
                                            throw thPending;
                                        }
                                    } catch (Throwable th7) {
                                        thPending = th7;
                                        createEglContext = createEglContext3;
                                    }
                                }
                                createEglContext3 = false;
                            } catch (Throwable th8) {
                                thPending = th8;
                            }
                        }
                        if (sizeChanged) {
                            try {
                                GvrSurfaceView view3 = this.mGvrSurfaceViewWeakRef.get();
                                if (view3 != null) {
                                    TraceCompat.beginSection("onSurfaceChanged");
                                    try {
                                        view3.mRenderer.onSurfaceChanged(gl, width, height);
                                        TraceCompat.endSection();
                                    } catch (Throwable th9) {
                                        TraceCompat.endSection();
                                        throw th9;
                                    }
                                }
                                sizeChanged = false;
                            } catch (Throwable th10) {
                                thPending = th10;
                            }
                        }
                        if (swapModeChanged) {
                            try {
                                createEglContext2 = createEglContext3;
                                createEglSurface = createEglSurface2;
                                try {
                                    this.mEglHelper.setEglSurfaceAttrib(12422, swapMode == 1 ? 12421 : 12420);
                                    this.mEglHelper.setEglSurfaceAttrib(EglHelper.EGL_FRONT_BUFFER_AUTO_REFRESH, swapMode == 1 ? 1 : 0);
                                } catch (Throwable th11) {
                                    thPending = th11;
                                }
                            } catch (Throwable th12) {
                                thPending = th12;
                            }
                        } else {
                            createEglContext2 = createEglContext3;
                            createEglSurface = createEglSurface2;
                        }
                        try {
                            GvrSurfaceView view4 = this.mGvrSurfaceViewWeakRef.get();
                            if (view4 != null) {
                                TraceCompat.beginSection("onDrawFrame");
                                try {
                                    view4.mRenderer.onDrawFrame(gl);
                                    TraceCompat.endSection();
                                } catch (Throwable th13) {
                                    TraceCompat.endSection();
                                    throw th13;
                                }
                            }
                            if (swapModeChanged || swapMode == 0) {
                                int swapError = this.mEglHelper.swap();
                                switch (swapError) {
                                    case 12288:
                                        gl2 = gl;
                                        break;
                                    case 12302:
                                        lostEglContext = true;
                                        gl2 = gl;
                                        break;
                                    default:
                                        gl2 = gl;
                                        try {
                                            EglHelper.logEglErrorAsWarning("GLThread", "eglSwapBuffers", swapError);
                                            if (swapMode == 0) {
                                                synchronized (this.mGLThreadManager) {
                                                    this.mSurfaceIsBad = true;
                                                    this.mGLThreadManager.notifyAll();
                                                    break;
                                                }
                                            }
                                        } catch (Throwable th14) {
                                            thPending = th14;
                                            gl = gl2;
                                        }
                                        break;
                                }
                            } else {
                                gl2 = gl;
                            }
                            if (wantRenderNotification) {
                                doRenderNotification = true;
                                wantRenderNotification = false;
                            }
                            createEglContext3 = createEglContext2;
                            createEglSurface2 = createEglSurface;
                            gl3 = gl2;
                        } catch (Throwable th15) {
                            thPending = th15;
                        }
                    }
                } catch (Throwable th16) {
                    thPending = th16;
                    gl = gl4;
                }
            }
        }

        private boolean readyToDraw() {
            return !this.mPaused && this.mHasSurface && !this.mSurfaceIsBad && this.mWidth > 0 && this.mHeight > 0 && (this.mRequestRender || this.mRenderMode == 1);
        }

        private void stopEglContextLocked() {
            if (this.mHaveEglContext) {
                this.mEglHelper.finish();
                this.mHaveEglContext = false;
                this.mGLThreadManager.releaseEglContextLocked(this);
            }
        }

        private void stopEglSurfaceLocked() {
            if (this.mHaveEglSurface) {
                this.mHaveEglSurface = false;
                this.mEglHelper.destroySurface();
            }
        }

        public boolean ableToDraw() {
            return this.mHaveEglContext && this.mHaveEglSurface && readyToDraw();
        }

        public int getRenderMode() {
            int mRenderMode;
            synchronized (this.mGLThreadManager) {
                mRenderMode = this.mRenderMode;
            }
            return mRenderMode;
        }

        public int getSwapMode() {
            int mRequestedSwapMode;
            synchronized (this.mGLThreadManager) {
                mRequestedSwapMode = this.mRequestedSwapMode;
            }
            return mRequestedSwapMode;
        }

        public void onPause() {
            synchronized (this.mGLThreadManager) {
                this.mRequestPaused = true;
                this.mGLThreadManager.notifyAll();
                while (!this.mExited && !this.mPaused) {
                    try {
                        this.mGLThreadManager.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }

        public void onResume() {
            synchronized (this.mGLThreadManager) {
                this.mRequestPaused = false;
                this.mRequestRender = true;
                this.mRenderComplete = false;
                this.mGLThreadManager.notifyAll();
                while (!this.mExited && this.mPaused && !this.mRenderComplete) {
                    try {
                        this.mGLThreadManager.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }

        public void onWindowResize(int mWidth, int mHeight) {
            synchronized (this.mGLThreadManager) {
                this.mWidth = mWidth;
                this.mHeight = mHeight;
                this.mSizeChanged = true;
                this.mRequestRender = true;
                this.mRenderComplete = false;
                if (Thread.currentThread() != this) {
                    this.mGLThreadManager.notifyAll();
                    while (!this.mExited && !this.mPaused && !this.mRenderComplete && ableToDraw()) {
                        try {
                            this.mGLThreadManager.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
            }
        }

        public void queueEvent(Runnable runnable) {
            if (runnable == null) {
                throw new IllegalArgumentException("r must not be null");
            }
            synchronized (this.mGLThreadManager) {
                this.mEventQueue.add(runnable);
                this.mGLThreadManager.notifyAll();
            }
        }

        public void requestExitAndWait() {
            synchronized (this.mGLThreadManager) {
                this.mShouldExit = true;
                this.mGLThreadManager.notifyAll();
                while (!this.mExited) {
                    try {
                        this.mGLThreadManager.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }

        public void requestReleaseEglContextLocked() {
            this.mShouldReleaseEglContext = true;
            this.mGLThreadManager.notifyAll();
        }

        public void requestRender() {
            synchronized (this.mGLThreadManager) {
                this.mRequestRender = true;
                this.mGLThreadManager.notifyAll();
            }
        }

        public void requestRenderAndWait() {
            synchronized (this.mGLThreadManager) {
                if (Thread.currentThread() != this) {
                    this.mWantRenderNotification = true;
                    this.mRequestRender = true;
                    this.mRenderComplete = false;
                    this.mGLThreadManager.notifyAll();
                    while (!this.mExited && !this.mPaused && !this.mRenderComplete && ableToDraw()) {
                        try {
                            this.mGLThreadManager.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
            }
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            setName(new StringBuilder(29).append("GLThread ").append(getId()).toString());
            try {
                guardedRun();
            } catch (InterruptedException e) {
            } catch (RuntimeException | Error e2) {
                throw e2;
            } catch (Throwable th) {
                throw new RuntimeException(th);
            } finally {
                this.mGLThreadManager.threadExiting(this);
            }
        }

        public void setRenderMode(int mRenderMode) {
            if (mRenderMode < 0 || mRenderMode > 1) {
                throw new IllegalArgumentException("renderMode");
            }
            synchronized (this.mGLThreadManager) {
                this.mRenderMode = mRenderMode;
                this.mGLThreadManager.notifyAll();
            }
        }

        public void setSwapMode(int mRequestedSwapMode) {
            if (mRequestedSwapMode < 0 || mRequestedSwapMode > 2) {
                throw new IllegalArgumentException("swapMode");
            }
            synchronized (this.mGLThreadManager) {
                this.mRequestedSwapMode = mRequestedSwapMode;
                this.mGLThreadManager.notifyAll();
            }
        }

        public void surfaceCreated() {
            synchronized (this.mGLThreadManager) {
                this.mHasSurface = true;
                this.mFinishedCreatingEglSurface = false;
                this.mGLThreadManager.notifyAll();
                while (this.mWaitingForSurface && !this.mFinishedCreatingEglSurface && !this.mExited) {
                    try {
                        this.mGLThreadManager.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }

        public void surfaceDestroyed() {
            synchronized (this.mGLThreadManager) {
                this.mHasSurface = false;
                this.mGLThreadManager.notifyAll();
                while (!this.mWaitingForSurface && !this.mExited) {
                    try {
                        this.mGLThreadManager.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
    }

    static class LogWriter extends Writer {
        private StringBuilder mBuilder = new StringBuilder();

        LogWriter() {
        }

        private void flushBuilder() {
            if (this.mBuilder.length() <= 0) {
                return;
            }
            Log.v(GvrSurfaceView.TAG, this.mBuilder.toString());
            this.mBuilder.delete(0, this.mBuilder.length());
        }

        @Override // java.io.Writer, java.io.Closeable, java.lang.AutoCloseable
        public void close() {
            flushBuilder();
        }

        @Override // java.io.Writer, java.io.Flushable
        public void flush() {
            flushBuilder();
        }

        @Override // java.io.Writer
        public void write(char[] chars, int i, int i2) {
            for (int j = 0; j < i2; j++) {
                char c = chars[i + j];
                if (c != '\n') {
                    this.mBuilder.append(c);
                } else {
                    flushBuilder();
                }
            }
        }
    }

    private class SimpleEGLConfigChooser extends ComponentSizeChooser {
        public SimpleEGLConfigChooser(boolean z) {
            super(8, 8, 8, 0, !z ? 0 : 16, 0);
        }
    }

    public GvrSurfaceView(Context context) {
        super(context);
        this.mThisWeakRef = new WeakReference<>(this);
        init();
    }

    public GvrSurfaceView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mThisWeakRef = new WeakReference<>(this);
        init();
    }

    private void checkRenderThreadState() {
        if (this.mGLThread != null) {
            throw new IllegalStateException("setRenderer has already been called for this instance.");
        }
    }

    private void init() {
        getHolder().addCallback(this);
    }

    protected void finalize() throws Throwable {
        try {
            if (this.mGLThread != null) {
                this.mGLThread.requestExitAndWait();
            }
        } finally {
            super.finalize();
        }
    }

    public int getDebugFlags() {
        return this.mDebugFlags;
    }

    public boolean getPreserveEGLContextOnPause() {
        return this.mPreserveEGLContextOnPause;
    }

    public int getRenderMode() {
        return this.mGLThread.getRenderMode();
    }

    @Override // android.view.SurfaceView, android.view.View
    protected void onAttachedToWindow() {
        int renderMode;
        int swapMode;
        super.onAttachedToWindow();
        if (this.mDetached && this.mRenderer != null) {
            if (this.mGLThread == null) {
                swapMode = 0;
                renderMode = 1;
            } else {
                renderMode = this.mGLThread.getRenderMode();
                swapMode = this.mGLThread.getSwapMode();
            }
            this.mGLThread = new GLThread(this.mThisWeakRef);
            if (renderMode != 1) {
                this.mGLThread.setRenderMode(renderMode);
            }
            if (swapMode != 0) {
                this.mGLThread.setSwapMode(swapMode);
            }
            this.mGLThread.start();
        }
        this.mDetached = false;
    }

    @Override // android.view.SurfaceView, android.view.View
    protected void onDetachedFromWindow() {
        if (this.mGLThread != null) {
            this.mGLThread.requestExitAndWait();
        }
        this.mDetached = true;
        super.onDetachedFromWindow();
    }

    public void onPause() {
        this.mGLThread.onPause();
    }

    public void onResume() {
        this.mGLThread.onResume();
    }

    public void queueEvent(Runnable runnable) {
        this.mGLThread.queueEvent(runnable);
    }

    public void requestRender() {
        this.mGLThread.requestRender();
    }

    public void setDebugFlags(int mDebugFlags) {
        this.mDebugFlags = mDebugFlags;
    }

    public void setEGLConfigChooser(int i, int i2, int i3, int i4, int i5, int i6) {
        setEGLConfigChooser(new ComponentSizeChooser(i, i2, i3, i4, i5, i6));
    }

    public void setEGLConfigChooser(GLSurfaceView.EGLConfigChooser eglConfigChooser) {
        checkRenderThreadState();
        this.mEGLConfigChooser = eglConfigChooser;
    }

    public void setEGLConfigChooser(boolean eglConfigChooser) {
        setEGLConfigChooser(new SimpleEGLConfigChooser(eglConfigChooser));
    }

    public void setEGLContextClientVersion(int mEGLContextClientVersion) {
        checkRenderThreadState();
        this.mEGLContextClientVersion = mEGLContextClientVersion;
    }

    public void setEGLContextFactory(GLSurfaceView.EGLContextFactory eglContextFactory) {
        checkRenderThreadState();
        this.mEGLContextFactory = eglContextFactory;
    }

    public void setEGLWindowSurfaceFactory(GLSurfaceView.EGLWindowSurfaceFactory eglWindowSurfaceFactory) {
        checkRenderThreadState();
        this.mEGLWindowSurfaceFactory = eglWindowSurfaceFactory;
    }

    public void setGLWrapper(GLWrapper glWrapper) {
        this.mGLWrapper = glWrapper;
    }

    public void setPreserveEGLContextOnPause(boolean mPreserveEGLContextOnPause) {
        this.mPreserveEGLContextOnPause = mPreserveEGLContextOnPause;
    }

    public void setRenderMode(int renderMode) {
        this.mGLThread.setRenderMode(renderMode);
    }

    public void setRenderer(GLSurfaceView.Renderer renderer) {
        checkRenderThreadState();
        if (this.mEGLConfigChooser == null) {
            this.mEGLConfigChooser = new SimpleEGLConfigChooser(true);
        }
        if (this.mEGLContextFactory == null) {
            this.mEGLContextFactory = new DefaultContextFactory();
        }
        if (this.mEGLWindowSurfaceFactory == null) {
            this.mEGLWindowSurfaceFactory = new DefaultWindowSurfaceFactory();
        }
        this.mRenderer = renderer;
        this.mGLThread = new GLThread(this.mThisWeakRef);
        this.mGLThread.start();
    }

    public void setSwapMode(int swapMode) {
        this.mGLThread.setSwapMode(swapMode);
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceChanged(SurfaceHolder surfaceHolder, int i, int i2, int i3) {
        this.mGLThread.onWindowResize(i2, i3);
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceCreated(SurfaceHolder surfaceHolder) {
        this.mGLThread.surfaceCreated();
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
        this.mGLThread.surfaceDestroyed();
    }

    @Override // android.view.SurfaceHolder.Callback2
    public void surfaceRedrawNeeded(SurfaceHolder surfaceHolder) {
        this.mGLThread.requestRenderAndWait();
    }
}
