package com.lumiyaviewer.lumiya.ui.render.vr;

import android.app.Activity;
import com.lumiyaviewer.lumiya.Debug;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: OpenXrRuntime.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\u0018\u0000 \u000b2\u00020\u0001:\u0001\u000bB\u0005¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0016J\b\u0010\t\u001a\u00020\nH\u0016¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/vr/OpenXrRuntime;", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrRuntime;", "()V", "createSession", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession;", "activity", "Landroid/app/Activity;", "listener", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession$Listener;", "getRuntimeId", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class OpenXrRuntime implements VrRuntime {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final String ID = "openxr";
    public static final String SESSION_FACTORY_CLASS = "com.lumiyaviewer.lumiya.xr.OpenXrSessionFactoryImpl";

    @JvmStatic
    public static final boolean isBackendInstalled() {
        return INSTANCE.isBackendInstalled();
    }

    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrRuntime
    public String getRuntimeId() {
        return "openxr";
    }

    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrRuntime
    public VrSession createSession(Activity activity, VrSession.Listener listener) {
        Intrinsics.checkNotNullParameter(activity, "activity");
        Intrinsics.checkNotNullParameter(listener, "listener");
        try {
            Object objNewInstance = Class.forName(SESSION_FACTORY_CLASS, true, activity.getClassLoader()).getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
            Intrinsics.checkNotNull(objNewInstance, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.ui.render.vr.OpenXrSessionFactory");
            OpenXrSessionFactory factory = (OpenXrSessionFactory) objNewInstance;
            Debug.Printf("VR runtime: native OpenXR session active", new Object[0]);
            return factory.createSession(activity, listener);
        } catch (ClassCastException error) {
            throw new IllegalStateException("OpenXR was selected without an installed native session backend", error);
        } catch (LinkageError error2) {
            throw new IllegalStateException("OpenXR was selected without an installed native session backend", error2);
        } catch (ReflectiveOperationException error3) {
            throw new IllegalStateException("OpenXR was selected without an installed native session backend", error3);
        }
    }

    /* JADX INFO: compiled from: OpenXrRuntime.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0006\u001a\u00020\u0007H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/vr/OpenXrRuntime$Companion;", "", "()V", "ID", "", "SESSION_FACTORY_CLASS", "isBackendInstalled", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final boolean isBackendInstalled() {
            try {
                return OpenXrSessionFactory.class.isAssignableFrom(Class.forName(OpenXrRuntime.SESSION_FACTORY_CLASS, false, OpenXrRuntime.class.getClassLoader()));
            } catch (ClassNotFoundException e) {
                return false;
            } catch (LinkageError e2) {
                return false;
            }
        }
    }
}
