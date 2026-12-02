package com.lumiyaviewer.lumiya.eventbus;

import android.app.Activity;
import android.os.Handler;
import androidx.core.app.NotificationCompat;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.LinkedList;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: EventBus.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\u0018\u0000 \u00102\u00020\u0001:\u0004\u0010\u0011\u0012\u0013B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u000e\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u0001J\u000e\u0010\t\u001a\u00020\u00072\u0006\u0010\n\u001a\u00020\u000bJ\u000e\u0010\t\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u0001J\u0018\u0010\t\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u00012\b\u0010\n\u001a\u0004\u0018\u00010\u000bJ\"\u0010\t\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u00012\b\u0010\n\u001a\u0004\u0018\u00010\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\rJ\u000e\u0010\u000e\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u0001J\u000e\u0010\u000f\u001a\u00020\u00072\u0006\u0010\n\u001a\u00020\u000bR\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/eventbus/EventBus;", "", "()V", "handlers", "", "Lcom/lumiyaviewer/lumiya/eventbus/EventBus$HandlerInfo;", "publish", "", "obj", "subscribe", "activity", "Landroid/app/Activity;", "handler", "Landroid/os/Handler;", "unsubscribe", "unsubscribeActivity", "Companion", "EventInvocation", "HandlerInfo", "InstanceHolder", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class EventBus {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final List<HandlerInfo> handlers;

    public /* synthetic */ EventBus(DefaultConstructorMarker defaultConstructorMarker) {
        this();
    }

    @JvmStatic
    public static final EventBus getInstance() {
        return INSTANCE.getInstance();
    }

    private EventBus() {
        this.handlers = new LinkedList();
    }

    /* JADX INFO: compiled from: EventBus.kt */
    @Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\b\u0002\u0018\u00002\u00020\u0001B1\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\b\u0010\t\u001a\u0004\u0018\u00010\n¢\u0006\u0002\u0010\u000bJ\b\u0010\f\u001a\u00020\rH\u0016J\u0006\u0010\u000e\u001a\u00020\rR\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/eventbus/EventBus$EventInvocation;", "Ljava/lang/Runnable;", NotificationCompat.CATEGORY_EVENT, "", "activity", "Landroid/app/Activity;", "subscriber", "method", "Ljava/lang/reflect/Method;", "handler", "Landroid/os/Handler;", "(Ljava/lang/Object;Landroid/app/Activity;Ljava/lang/Object;Ljava/lang/reflect/Method;Landroid/os/Handler;)V", "run", "", "runOnUIThread", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class EventInvocation implements Runnable {
        private final Activity activity;
        private final Object event;
        private final Handler handler;
        private final Method method;
        private final Object subscriber;

        public EventInvocation(Object event, Activity activity, Object subscriber, Method method, Handler handler) {
            Intrinsics.checkNotNullParameter(event, "event");
            Intrinsics.checkNotNullParameter(subscriber, "subscriber");
            Intrinsics.checkNotNullParameter(method, "method");
            this.event = event;
            this.activity = activity;
            this.subscriber = subscriber;
            this.method = method;
            this.handler = handler;
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                this.method.invoke(this.subscriber, this.event);
            } catch (Exception e) {
            }
        }

        public final void runOnUIThread() {
            if (this.activity == null) {
                if (this.handler == null) {
                    run();
                    return;
                } else {
                    this.handler.post(this);
                    return;
                }
            }
            this.activity.runOnUiThread(this);
        }
    }

    /* JADX INFO: compiled from: EventBus.kt */
    @Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0002\b\u0002\u0018\u00002\u00020\u0001B5\u0012\n\u0010\u0002\u001a\u0006\u0012\u0002\b\u00030\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0001\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b\u0012\b\u0010\t\u001a\u0004\u0018\u00010\n¢\u0006\u0002\u0010\u000bJ\b\u0010\r\u001a\u0004\u0018\u00010\bJ\b\u0010\u000e\u001a\u0004\u0018\u00010\nJ\u0006\u0010\u000f\u001a\u00020\u0005J\b\u0010\u0010\u001a\u0004\u0018\u00010\u0001J\u0010\u0010\u0011\u001a\u00020\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u0001R\u0016\u0010\u0007\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\b0\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0002\u001a\u0006\u0012\u0002\b\u00030\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\t\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\n0\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00010\fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/eventbus/EventBus$HandlerInfo;", "", "eventClass", "Ljava/lang/Class;", "method", "Ljava/lang/reflect/Method;", "subscriber", "activity", "Landroid/app/Activity;", "handler", "Landroid/os/Handler;", "(Ljava/lang/Class;Ljava/lang/reflect/Method;Ljava/lang/Object;Landroid/app/Activity;Landroid/os/Handler;)V", "Ljava/lang/ref/WeakReference;", "getActivity", "getHandler", "getMethod", "getSubscriber", "matchesEvent", "", "obj", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class HandlerInfo {
        private final WeakReference<Activity> activity;
        private final Class<?> eventClass;
        private final WeakReference<Handler> handler;
        private final Method method;
        private final WeakReference<Object> subscriber;

        public HandlerInfo(Class<?> eventClass, Method method, Object subscriber, Activity activity, Handler handler) {
            Intrinsics.checkNotNullParameter(eventClass, "eventClass");
            Intrinsics.checkNotNullParameter(method, "method");
            Intrinsics.checkNotNullParameter(subscriber, "subscriber");
            this.eventClass = eventClass;
            this.method = method;
            this.subscriber = new WeakReference<>(subscriber);
            this.activity = new WeakReference<>(activity);
            this.handler = new WeakReference<>(handler);
        }

        public final Activity getActivity() {
            return this.activity.get();
        }

        public final Handler getHandler() {
            return this.handler.get();
        }

        public final Method getMethod() {
            return this.method;
        }

        public final Object getSubscriber() {
            return this.subscriber.get();
        }

        public final boolean matchesEvent(Object obj) {
            return obj != null && Intrinsics.areEqual(obj.getClass(), this.eventClass);
        }
    }

    /* JADX INFO: compiled from: EventBus.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\bÂ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0011\u0010\u0003\u001a\u00020\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/eventbus/EventBus$InstanceHolder;", "", "()V", "Instance", "Lcom/lumiyaviewer/lumiya/eventbus/EventBus;", "getInstance", "()Lcom/lumiyaviewer/lumiya/eventbus/EventBus;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class InstanceHolder {
        public static final InstanceHolder INSTANCE = new InstanceHolder();
        private static final EventBus Instance = new EventBus(null);

        private InstanceHolder() {
        }

        public final EventBus getInstance() {
            return Instance;
        }
    }

    public final synchronized void publish(Object obj) {
        Intrinsics.checkNotNullParameter(obj, "obj");
        LinkedList<HandlerInfo> toRemove = new LinkedList();
        for (HandlerInfo handlerInfo : this.handlers) {
            if (handlerInfo.matchesEvent(obj)) {
                Object subscriber = handlerInfo.getSubscriber();
                Activity activity = handlerInfo.getActivity();
                if (subscriber == null) {
                    toRemove.add(handlerInfo);
                } else {
                    new EventInvocation(obj, activity, subscriber, handlerInfo.getMethod(), handlerInfo.getHandler()).runOnUIThread();
                }
            }
        }
        for (HandlerInfo info : toRemove) {
            this.handlers.remove(info);
        }
    }

    public final synchronized void subscribe(Activity activity) {
        Intrinsics.checkNotNullParameter(activity, "activity");
        subscribe(activity, activity);
    }

    public final synchronized void subscribe(Object obj) {
        Intrinsics.checkNotNullParameter(obj, "obj");
        if (obj instanceof Activity) {
            subscribe(obj, (Activity) obj);
        } else {
            subscribe(obj, null);
        }
    }

    public final synchronized void subscribe(Object obj, Activity activity) {
        Intrinsics.checkNotNullParameter(obj, "obj");
        subscribe(obj, activity, null);
    }

    public final synchronized void subscribe(Object obj, Activity activity, Handler handler) {
        Intrinsics.checkNotNullParameter(obj, "obj");
        LinkedList<HandlerInfo> toRemove = new LinkedList();
        for (HandlerInfo handlerInfo : this.handlers) {
            Object subscriber = handlerInfo.getSubscriber();
            if (subscriber == obj) {
                return;
            }
            if (subscriber == null) {
                toRemove.add(handlerInfo);
            }
        }
        for (HandlerInfo info : toRemove) {
            this.handlers.remove(info);
        }
        Method[] methods = obj.getClass().getMethods();
        Intrinsics.checkNotNullExpressionValue(methods, "getMethods(...)");
        int length = methods.length;
        char c = 0;
        int i = 0;
        while (i < length) {
            Method method = methods[i];
            if (method.getAnnotation(EventHandler.class) != null) {
                Class<?>[] parameterTypes = method.getParameterTypes();
                if (parameterTypes.length != 1) {
                    throw new IllegalArgumentException("EventHandler methods must specify a single Object paramter.");
                }
                List<HandlerInfo> list = this.handlers;
                Class<?> cls = parameterTypes[c];
                Intrinsics.checkNotNullExpressionValue(cls, "get(...)");
                Intrinsics.checkNotNull(method);
                list.add(new HandlerInfo(cls, method, obj, activity, handler));
            }
            i++;
            c = 0;
        }
    }

    public final synchronized void unsubscribe(Object obj) {
        Intrinsics.checkNotNullParameter(obj, "obj");
        LinkedList<HandlerInfo> toRemove = new LinkedList();
        for (HandlerInfo handlerInfo : this.handlers) {
            Object subscriber = handlerInfo.getSubscriber();
            if (subscriber == null || subscriber == obj) {
                toRemove.add(handlerInfo);
            }
        }
        for (HandlerInfo info : toRemove) {
            this.handlers.remove(info);
        }
    }

    public final synchronized void unsubscribeActivity(Activity activity) {
        Intrinsics.checkNotNullParameter(activity, "activity");
        LinkedList<HandlerInfo> toRemove = new LinkedList();
        for (HandlerInfo handlerInfo : this.handlers) {
            if (handlerInfo.getActivity() == activity) {
                toRemove.add(handlerInfo);
            }
        }
        for (HandlerInfo info : toRemove) {
            this.handlers.remove(info);
        }
    }

    /* JADX INFO: compiled from: EventBus.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0007¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/eventbus/EventBus$Companion;", "", "()V", "getInstance", "Lcom/lumiyaviewer/lumiya/eventbus/EventBus;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final EventBus getInstance() {
            return InstanceHolder.INSTANCE.getInstance();
        }
    }
}
