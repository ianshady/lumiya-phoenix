package com.lumiyaviewer.lumiya.slproto.handler;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.caps.SLCapEventQueue;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLMessageRouter.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001:\u0002\u0013\u0014B\u0005¢\u0006\u0002\u0010\u0002J\u0016\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\u00052\u0006\u0010\f\u001a\u00020\rJ\u000e\u0010\u000e\u001a\u00020\n2\u0006\u0010\u000f\u001a\u00020\u0001J\u000e\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u000f\u001a\u00020\u0001J\u000e\u0010\u0012\u001a\u00020\u00112\u0006\u0010\u000f\u001a\u00020\u0001R\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u001e\u0010\u0007\u001a\u0012\u0012\b\u0012\u0006\u0012\u0002\b\u00030\b\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/handler/SLMessageRouter;", "", "()V", "eventQueueMessageHandlers", "", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCapEventQueue$CapsEventType;", "Lcom/lumiyaviewer/lumiya/slproto/handler/SLMessageRouter$HandlerList;", "messageHandlers", "Ljava/lang/Class;", "handleEventQueueMessage", "", "capsEventType", "lLSDNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "handleMessage", "obj", "registerHandler", "", "unregisterHandler", "HandlerInfo", "HandlerList", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLMessageRouter {
    private final Map<Class<?>, HandlerList> messageHandlers = new HashMap();
    private final Map<SLCapEventQueue.CapsEventType, HandlerList> eventQueueMessageHandlers = new HashMap();

    /* JADX INFO: compiled from: SLMessageRouter.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\b\u0002\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0001¢\u0006\u0002\u0010\u0005J\u000e\u0010\n\u001a\u00020\u000b2\u0006\u0010\u0004\u001a\u00020\u0001R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0017\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00010\u0007¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\t¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/handler/SLMessageRouter$HandlerInfo;", "", "method", "Ljava/lang/reflect/Method;", "obj", "(Ljava/lang/reflect/Method;Ljava/lang/Object;)V", "subscriber", "Ljava/lang/ref/WeakReference;", "getSubscriber", "()Ljava/lang/ref/WeakReference;", "invoke", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class HandlerInfo {
        private final Method method;
        private final WeakReference<Object> subscriber;

        public HandlerInfo(Method method, Object obj) {
            Intrinsics.checkNotNullParameter(method, "method");
            Intrinsics.checkNotNullParameter(obj, "obj");
            this.method = method;
            this.subscriber = new WeakReference<>(obj);
        }

        public final WeakReference<Object> getSubscriber() {
            return this.subscriber;
        }

        public final void invoke(Object obj) {
            Intrinsics.checkNotNullParameter(obj, "obj");
            try {
                Object obj2 = this.subscriber.get();
                if (obj2 != null) {
                    this.method.invoke(obj2, obj);
                }
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            } catch (IllegalArgumentException e2) {
                e2.printStackTrace();
            } catch (InvocationTargetException e3) {
                Debug.Log("InvocationTargetException in handler for " + obj.getClass().getSimpleName());
                Throwable cause = e3.getCause();
                if (cause != null) {
                    cause.printStackTrace();
                } else {
                    e3.printStackTrace();
                }
            }
        }
    }

    /* JADX INFO: compiled from: SLMessageRouter.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0002\b\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0003J\u000e\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007J\u000e\u0010\b\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/handler/SLMessageRouter$HandlerList;", "Ljava/util/LinkedList;", "Lcom/lumiyaviewer/lumiya/slproto/handler/SLMessageRouter$HandlerInfo;", "()V", "deleteAll", "", "obj", "", "invokeAll", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class HandlerList extends LinkedList<HandlerInfo> {
        public /* bridge */ boolean contains(HandlerInfo element) {
            return super.contains((Object) element);
        }

        @Override // java.util.LinkedList, java.util.AbstractCollection, java.util.Collection, java.util.List, java.util.Deque
        public final /* bridge */ boolean contains(Object element) {
            if (element instanceof HandlerInfo) {
                return contains((HandlerInfo) element);
            }
            return false;
        }

        public /* bridge */ int getSize() {
            return super.size();
        }

        public /* bridge */ int indexOf(HandlerInfo element) {
            return super.indexOf((Object) element);
        }

        @Override // java.util.LinkedList, java.util.AbstractList, java.util.List
        public final /* bridge */ int indexOf(Object element) {
            if (element instanceof HandlerInfo) {
                return indexOf((HandlerInfo) element);
            }
            return -1;
        }

        public /* bridge */ int lastIndexOf(HandlerInfo element) {
            return super.lastIndexOf((Object) element);
        }

        @Override // java.util.LinkedList, java.util.AbstractList, java.util.List
        public final /* bridge */ int lastIndexOf(Object element) {
            if (element instanceof HandlerInfo) {
                return lastIndexOf((HandlerInfo) element);
            }
            return -1;
        }

        @Override // java.util.LinkedList, java.util.AbstractSequentialList, java.util.AbstractList, java.util.List
        public final /* bridge */ HandlerInfo remove(int index) {
            return removeAt(index);
        }

        public /* bridge */ boolean remove(HandlerInfo element) {
            return super.remove((Object) element);
        }

        @Override // java.util.LinkedList, java.util.AbstractCollection, java.util.Collection, java.util.List, java.util.Deque
        public final /* bridge */ boolean remove(Object element) {
            if (element instanceof HandlerInfo) {
                return remove((HandlerInfo) element);
            }
            return false;
        }

        public /* bridge */ HandlerInfo removeAt(int p0) {
            return (HandlerInfo) super.remove(p0);
        }

        @Override // java.util.LinkedList, java.util.AbstractCollection, java.util.Collection, java.util.List, java.util.Deque
        public final /* bridge */ int size() {
            return getSize();
        }

        public final void deleteAll(Object obj) {
            Intrinsics.checkNotNullParameter(obj, "obj");
            LinkedList linkedList = new LinkedList();
            Iterator it = iterator();
            Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
            while (it.hasNext()) {
                Object next = it.next();
                Intrinsics.checkNotNullExpressionValue(next, "next(...)");
                HandlerInfo handlerInfo = (HandlerInfo) next;
                Object obj2 = handlerInfo.getSubscriber().get();
                if (obj2 == null || obj2 == obj) {
                    linkedList.add(handlerInfo);
                }
            }
            removeAll(linkedList);
        }

        public final void invokeAll(Object obj) {
            Intrinsics.checkNotNullParameter(obj, "obj");
            Iterator it = iterator();
            Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
            while (it.hasNext()) {
                ((HandlerInfo) it.next()).invoke(obj);
            }
        }
    }

    public final synchronized boolean handleEventQueueMessage(SLCapEventQueue.CapsEventType capsEventType, LLSDNode lLSDNode) {
        Intrinsics.checkNotNullParameter(capsEventType, "capsEventType");
        Intrinsics.checkNotNullParameter(lLSDNode, "lLSDNode");
        HandlerList handlerList = this.eventQueueMessageHandlers.get(capsEventType);
        if (handlerList == null) {
            return false;
        }
        handlerList.invokeAll(lLSDNode);
        return true;
    }

    public final synchronized boolean handleMessage(Object obj) {
        Intrinsics.checkNotNullParameter(obj, "obj");
        HandlerList handlerList = this.messageHandlers.get(obj.getClass());
        if (handlerList == null) {
            return false;
        }
        handlerList.invokeAll(obj);
        return true;
    }

    public final synchronized void registerHandler(Object obj) {
        Intrinsics.checkNotNullParameter(obj, "obj");
        Method[] methods = obj.getClass().getMethods();
        Intrinsics.checkNotNullExpressionValue(methods, "getMethods(...)");
        for (Method method : methods) {
            if (method.getAnnotation(SLMessageHandler.class) != null) {
                Class<?>[] parameterTypes = method.getParameterTypes();
                if (parameterTypes.length != 1) {
                    throw new IllegalArgumentException("SLMessageHandler methods must specify a single SLMessage paramter.");
                }
                Class<?> cls = parameterTypes[0];
                Intrinsics.checkNotNull(method);
                HandlerInfo handlerInfo = new HandlerInfo(method, obj);
                HandlerList handlerList = this.messageHandlers.get(cls);
                if (handlerList == null) {
                    handlerList = new HandlerList();
                    Map<Class<?>, HandlerList> map = this.messageHandlers;
                    Intrinsics.checkNotNull(cls);
                    map.put(cls, handlerList);
                }
                handlerList.add(handlerInfo);
            }
            SLEventQueueMessageHandler sLEventQueueMessageHandler = (SLEventQueueMessageHandler) method.getAnnotation(SLEventQueueMessageHandler.class);
            if (sLEventQueueMessageHandler != null) {
                if (method.getParameterTypes().length != 1) {
                    throw new IllegalArgumentException("SLMessageHandler methods must specify a single LLSDNode paramter.");
                }
                SLCapEventQueue.CapsEventType eventName = sLEventQueueMessageHandler.eventName();
                Intrinsics.checkNotNull(method);
                HandlerInfo handlerInfo2 = new HandlerInfo(method, obj);
                HandlerList handlerList2 = this.eventQueueMessageHandlers.get(eventName);
                if (handlerList2 == null) {
                    handlerList2 = new HandlerList();
                    this.eventQueueMessageHandlers.put(eventName, handlerList2);
                }
                handlerList2.add(handlerInfo2);
            }
        }
    }

    public final synchronized void unregisterHandler(Object obj) {
        Intrinsics.checkNotNullParameter(obj, "obj");
        Iterator<HandlerList> it = this.messageHandlers.values().iterator();
        while (it.hasNext()) {
            it.next().deleteAll(obj);
        }
        Iterator<HandlerList> it2 = this.eventQueueMessageHandlers.values().iterator();
        while (it2.hasNext()) {
            it2.next().deleteAll(obj);
        }
    }
}
