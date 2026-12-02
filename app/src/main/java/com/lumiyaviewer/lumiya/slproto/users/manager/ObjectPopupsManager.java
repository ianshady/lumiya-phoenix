package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ObjectPopupsManager.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\\\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010#\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\n\b\u0016\u0018\u0000 .2\u00020\u0001:\u0002./B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u000e\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u0006J\u0010\u0010\u001a\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u0006H\u0002J\u000e\u0010\u001b\u001a\u00020\u00182\u0006\u0010\u001c\u001a\u00020\u0001J\u0010\u0010\u001d\u001a\u00020\u00182\b\u0010\u0019\u001a\u0004\u0018\u00010\u0006J\u0006\u0010\u001e\u001a\u00020\u0018J\u0010\u0010\u001f\u001a\u00020\u00182\b\u0010 \u001a\u0004\u0018\u00010\u0006J\b\u0010!\u001a\u0004\u0018\u00010\u0006J\u000e\u0010\"\u001a\u00020#2\u0006\u0010$\u001a\u00020\u0013J\u0006\u0010%\u001a\u00020&J\f\u0010'\u001a\b\u0012\u0004\u0012\u00020\u00060\u0011J\u000e\u0010(\u001a\u00020\u00132\u0006\u0010\u0019\u001a\u00020\u0006J\b\u0010)\u001a\u00020\u0018H\u0002J\u000e\u0010*\u001a\u00020\u00182\u0006\u0010\u000b\u001a\u00020\rJ\u000e\u0010+\u001a\u00020\u00182\u0006\u0010\u001c\u001a\u00020\u0001J\u0016\u0010,\u001a\u00020\u00182\u0006\u0010\u000b\u001a\u00020\r2\u0006\u0010-\u001a\u00020\u000fR\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0001X\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u000b\u001a\n\u0012\u0004\u0012\u00020\r\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00060\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00010\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000¨\u00060"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/ObjectPopupsManager;", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "displayedPopupEvent", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "freshPopupsCount", "Ljava/util/concurrent/atomic/AtomicInteger;", "lastEvent", "listenerLock", "objectPopupListener", "Ljava/lang/ref/WeakReference;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ObjectPopupsManager$ObjectPopupListener;", "objectPopupListenerExecutor", "Ljava/util/concurrent/Executor;", "objectPopups", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/SubscribableList;", "popupAnimated", "", "popupWatchers", "", "unreadPopupCount", "addObjectPopup", "", "sLChatEvent", "addObjectPopupInternal", "addPopupWatcher", "obj", "cancelObjectPopup", "clearObjectPopups", "dismissDisplayedObjectPopup", "sLChatEventParam", "getDisplayedObjectPopup", "getNotification", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$ObjectPopupNotification;", "z", "getObjectPopupCount", "", "getObjectPopups", "mustAnimatePopup", "notifyCountUpdated", "removeObjectPopupListener", "removePopupWatcher", "setObjectPopupListener", "executor", "Companion", "ObjectPopupListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ObjectPopupsManager {
    private static final int MAX_POPUPS = 99;
    private SLChatEvent displayedPopupEvent;
    private AtomicInteger freshPopupsCount;
    private SLChatEvent lastEvent;
    private Object listenerLock;
    private WeakReference<ObjectPopupListener> objectPopupListener;
    private Executor objectPopupListenerExecutor;
    private SubscribableList<SLChatEvent> objectPopups;
    private boolean popupAnimated;
    private Set<Object> popupWatchers;
    private AtomicInteger unreadPopupCount;
    private UserManager userManager;

    /* JADX INFO: compiled from: ObjectPopupsManager.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\bf\u0018\u00002\u00020\u0001J\u0012\u0010\u0002\u001a\u00020\u00032\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005H&J\u0010\u0010\u0006\u001a\u00020\u00032\u0006\u0010\u0007\u001a\u00020\bH&¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/ObjectPopupsManager$ObjectPopupListener;", "", "onNewObjectPopup", "", "sLChatEvent", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "onObjectPopupCountChanged", "i", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface ObjectPopupListener {
        void onNewObjectPopup(SLChatEvent sLChatEvent);

        void onObjectPopupCountChanged(int i);
    }

    public ObjectPopupsManager(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.objectPopups = new SubscribableList<>();
        this.listenerLock = new Object();
        this.freshPopupsCount = new AtomicInteger(0);
        this.unreadPopupCount = new AtomicInteger(0);
        Set<Object> setNewSetFromMap = Collections.newSetFromMap(new WeakHashMap());
        Intrinsics.checkNotNullExpressionValue(setNewSetFromMap, "newSetFromMap(...)");
        this.popupWatchers = setNewSetFromMap;
        this.userManager = userManager;
    }

    private final void addObjectPopupInternal(SLChatEvent sLChatEvent) {
        this.objectPopups.add(0, sLChatEvent);
        while (this.objectPopups.size() > 99) {
            try {
                this.objectPopups.remove(this.objectPopups.size() - 1);
            } catch (Exception e) {
                Debug.Warning(e);
            }
        }
    }

    private final void notifyCountUpdated() {
        Executor executor;
        Object objectPopupListener = null;
        synchronized (this.listenerLock) {
            if (this.objectPopupListener != null) {
                WeakReference<ObjectPopupListener> weakReference = this.objectPopupListener;
                Intrinsics.checkNotNull(weakReference);
                objectPopupListener = weakReference.get();
                executor = this.objectPopupListenerExecutor;
            } else {
                executor = null;
            }
            Unit unit = Unit.INSTANCE;
        }
        final ObjectPopupListener listener = (ObjectPopupListener) objectPopupListener;
        Executor exec = executor;
        if (listener != null) {
            final int size = this.objectPopups.size();
            if (exec != null) {
                exec.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ObjectPopupsManager$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        listener.onObjectPopupCountChanged(size);
                    }
                });
            } else {
                listener.onObjectPopupCountChanged(size);
            }
        }
    }

    public final void addObjectPopup(final SLChatEvent sLChatEvent) {
        Executor executor;
        Intrinsics.checkNotNullParameter(sLChatEvent, "sLChatEvent");
        boolean z = false;
        Object objectPopupListener = null;
        synchronized (this.listenerLock) {
            if (this.objectPopupListener != null) {
                WeakReference<ObjectPopupListener> weakReference = this.objectPopupListener;
                Intrinsics.checkNotNull(weakReference);
                objectPopupListener = weakReference.get();
                executor = this.objectPopupListenerExecutor;
                if (objectPopupListener != null && this.displayedPopupEvent == null) {
                    this.displayedPopupEvent = sLChatEvent;
                    this.popupAnimated = false;
                    z = true;
                }
            } else {
                executor = null;
            }
            if (this.popupWatchers.isEmpty()) {
                this.freshPopupsCount.incrementAndGet();
                this.unreadPopupCount.incrementAndGet();
                this.lastEvent = sLChatEvent;
            }
            Unit unit = Unit.INSTANCE;
        }
        final ObjectPopupListener listener = (ObjectPopupListener) objectPopupListener;
        Executor exec = executor;
        if (!z) {
            addObjectPopupInternal(sLChatEvent);
            final int size = this.objectPopups.size();
            if (listener != null) {
                if (exec != null) {
                    exec.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ObjectPopupsManager$$ExternalSyntheticLambda2
                        @Override // java.lang.Runnable
                        public final void run() {
                            listener.onObjectPopupCountChanged(size);
                        }
                    });
                } else {
                    listener.onObjectPopupCountChanged(size);
                }
            }
        } else if (exec != null) {
            exec.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ObjectPopupsManager$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    ObjectPopupsManager.addObjectPopup$lambda$4(listener, sLChatEvent);
                }
            });
        } else {
            Intrinsics.checkNotNull(listener);
            listener.onNewObjectPopup(sLChatEvent);
        }
        this.userManager.getNotificationManager().updateUnreadNotifications();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void addObjectPopup$lambda$4(ObjectPopupListener $listener, SLChatEvent sLChatEvent) {
        Intrinsics.checkNotNullParameter(sLChatEvent, "$sLChatEvent");
        Intrinsics.checkNotNull($listener);
        $listener.onNewObjectPopup(sLChatEvent);
    }

    public final void addPopupWatcher(Object obj) {
        Intrinsics.checkNotNullParameter(obj, "obj");
        synchronized (this.listenerLock) {
            this.popupWatchers.add(obj);
            this.freshPopupsCount.set(0);
            this.unreadPopupCount.set(0);
            Unit unit = Unit.INSTANCE;
        }
        this.userManager.getNotificationManager().updateUnreadNotifications();
    }

    public final void cancelObjectPopup(SLChatEvent sLChatEvent) {
        ObjectPopupListener objectPopupListener;
        ObjectPopupListener objectPopupListener2 = null;
        Executor executor = null;
        synchronized (this.listenerLock) {
            if (sLChatEvent != null) {
                if (Intrinsics.areEqual(sLChatEvent, this.displayedPopupEvent)) {
                    this.displayedPopupEvent = null;
                    if (this.objectPopupListener != null) {
                        WeakReference<ObjectPopupListener> weakReference = this.objectPopupListener;
                        Intrinsics.checkNotNull(weakReference);
                        objectPopupListener = weakReference.get();
                    } else {
                        objectPopupListener = null;
                    }
                    objectPopupListener2 = objectPopupListener;
                    executor = this.objectPopupListenerExecutor;
                }
                if (Intrinsics.areEqual(sLChatEvent, this.lastEvent)) {
                    this.lastEvent = null;
                }
            }
            Unit unit = Unit.INSTANCE;
        }
        final ObjectPopupListener objectPopupListener3 = objectPopupListener2;
        Executor exec = executor;
        if (objectPopupListener3 != null) {
            if (exec != null) {
                exec.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ObjectPopupsManager$$ExternalSyntheticLambda4
                    @Override // java.lang.Runnable
                    public final void run() {
                        objectPopupListener3.onNewObjectPopup(null);
                    }
                });
            } else {
                objectPopupListener3.onNewObjectPopup(null);
            }
        }
        if (this.objectPopups.remove(sLChatEvent)) {
            notifyCountUpdated();
        }
        this.userManager.getNotificationManager().updateUnreadNotifications();
    }

    public final void clearObjectPopups() {
        ObjectPopupListener objectPopupListener;
        final ObjectPopupListener objectPopupListener2;
        Executor executor;
        synchronized (this.listenerLock) {
            this.displayedPopupEvent = null;
            if (this.objectPopupListener != null) {
                WeakReference<ObjectPopupListener> weakReference = this.objectPopupListener;
                Intrinsics.checkNotNull(weakReference);
                objectPopupListener = weakReference.get();
            } else {
                objectPopupListener = null;
            }
            objectPopupListener2 = objectPopupListener;
            executor = this.objectPopupListenerExecutor;
            this.unreadPopupCount.set(0);
            this.freshPopupsCount.set(0);
            this.lastEvent = null;
            Unit unit = Unit.INSTANCE;
        }
        this.objectPopups.clear();
        if (objectPopupListener2 != null) {
            if (executor != null) {
                executor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ObjectPopupsManager$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        ObjectPopupsManager.clearObjectPopups$lambda$9(objectPopupListener2);
                    }
                });
            } else {
                objectPopupListener2.onObjectPopupCountChanged(0);
                objectPopupListener2.onNewObjectPopup(null);
            }
        }
        this.userManager.getNotificationManager().updateUnreadNotifications();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void clearObjectPopups$lambda$9(ObjectPopupListener $listener) {
        $listener.onObjectPopupCountChanged(0);
        $listener.onNewObjectPopup(null);
    }

    public final void dismissDisplayedObjectPopup(SLChatEvent sLChatEventParam) {
        SLChatEvent sLChatEvent = sLChatEventParam;
        synchronized (this.listenerLock) {
            if (Intrinsics.areEqual(sLChatEvent, this.displayedPopupEvent)) {
                this.displayedPopupEvent = null;
            } else if (sLChatEvent == null) {
                sLChatEvent = this.displayedPopupEvent;
                this.displayedPopupEvent = null;
            } else {
                sLChatEvent = null;
            }
            this.freshPopupsCount.set(0);
            this.unreadPopupCount.set(0);
            Unit unit = Unit.INSTANCE;
        }
        SLChatEvent event = sLChatEvent;
        if (event != null) {
            addObjectPopupInternal(event);
            notifyCountUpdated();
        }
        this.userManager.getNotificationManager().updateUnreadNotifications();
    }

    public final SLChatEvent getDisplayedObjectPopup() {
        SLChatEvent sLChatEvent;
        synchronized (this.listenerLock) {
            sLChatEvent = this.displayedPopupEvent;
        }
        return sLChatEvent;
    }

    public final UnreadNotificationInfo.ObjectPopupNotification getNotification(boolean z) {
        UnreadNotificationInfo.ObjectPopupMessage objectPopupMessageCreate;
        UnreadNotificationInfo.ObjectPopupNotification objectPopupNotificationCreate;
        synchronized (this.listenerLock) {
            SLChatEvent event = this.lastEvent;
            UnreadNotificationInfo.ObjectPopupNotification.Companion companion = UnreadNotificationInfo.ObjectPopupNotification.INSTANCE;
            int andSet = z ? this.freshPopupsCount.getAndSet(0) : 0;
            int i = this.unreadPopupCount.get();
            if (event instanceof SLChatTextEvent) {
                objectPopupMessageCreate = UnreadNotificationInfo.ObjectPopupMessage.INSTANCE.create(((SLChatTextEvent) event).getSourceField().getSourceName(this.userManager), ((SLChatTextEvent) event).getRawText());
            } else {
                objectPopupMessageCreate = null;
            }
            objectPopupNotificationCreate = companion.create(andSet, i, objectPopupMessageCreate);
        }
        return objectPopupNotificationCreate;
    }

    public final int getObjectPopupCount() {
        return this.objectPopups.size();
    }

    public final SubscribableList<SLChatEvent> getObjectPopups() {
        return this.objectPopups;
    }

    public final boolean mustAnimatePopup(SLChatEvent sLChatEvent) {
        Intrinsics.checkNotNullParameter(sLChatEvent, "sLChatEvent");
        boolean z = false;
        synchronized (this.listenerLock) {
            if (Intrinsics.areEqual(sLChatEvent, this.displayedPopupEvent)) {
                z = !this.popupAnimated;
                this.popupAnimated = true;
            }
            Unit unit = Unit.INSTANCE;
        }
        return z;
    }

    public final void removeObjectPopupListener(ObjectPopupListener objectPopupListener) {
        Intrinsics.checkNotNullParameter(objectPopupListener, "objectPopupListener");
        synchronized (this.listenerLock) {
            if (this.objectPopupListener != null) {
                WeakReference<ObjectPopupListener> weakReference = this.objectPopupListener;
                Intrinsics.checkNotNull(weakReference);
                if (Intrinsics.areEqual(weakReference.get(), objectPopupListener)) {
                    this.objectPopupListener = null;
                    this.objectPopupListenerExecutor = null;
                }
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void removePopupWatcher(Object obj) {
        Intrinsics.checkNotNullParameter(obj, "obj");
        synchronized (this.listenerLock) {
            this.popupWatchers.remove(obj);
        }
    }

    public final void setObjectPopupListener(ObjectPopupListener objectPopupListener, Executor executor) {
        Intrinsics.checkNotNullParameter(objectPopupListener, "objectPopupListener");
        Intrinsics.checkNotNullParameter(executor, "executor");
        synchronized (this.listenerLock) {
            this.objectPopupListener = new WeakReference<>(objectPopupListener);
            this.objectPopupListenerExecutor = executor;
            Unit unit = Unit.INSTANCE;
        }
    }
}
