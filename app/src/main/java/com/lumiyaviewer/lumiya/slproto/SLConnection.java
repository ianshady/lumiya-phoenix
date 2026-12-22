package com.lumiyaviewer.lumiya.slproto;

import com.lumiyaviewer.lumiya.Debug;
import java.io.IOException;
import java.nio.channels.CancelledKeyException;
import java.nio.channels.ClosedSelectorException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Timer;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLConnection.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u0000 \u00102\u00020\u0001:\u0001\u0010B\u0005¢\u0006\u0002\u0010\u0002J\u000e\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fJ\u0006\u0010\r\u001a\u00020\u0004J\u0006\u0010\u000e\u001a\u00020\u0006J\b\u0010\u000f\u001a\u00020\nH\u0016R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/SLConnection;", "Ljava/lang/Runnable;", "()V", "selector", "Ljava/nio/channels/Selector;", "timer", "Ljava/util/Timer;", "workingThread", "Ljava/lang/Thread;", "AddCircuit", "", "sLCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLCircuit;", "getSelector", "getTimer", "run", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLConnection implements Runnable {
    private static final int DEFAULT_IDLE_INTERVAL = 1000;
    private Selector selector;
    private volatile Timer timer;
    private Thread workingThread;

    public SLConnection() {
        System.setProperty("java.net.preferIPv4Stack", "true");
        System.setProperty("java.net.preferIPv6Addresses", "false");
        try {
            this.selector = Selector.open();
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.workingThread = null;
        this.timer = null;
    }

    public final void AddCircuit(SLCircuit sLCircuit) {
        Intrinsics.checkNotNullParameter(sLCircuit, "sLCircuit");
        synchronized (this) {
            if (this.workingThread == null) {
                this.workingThread = new Thread(this, "SLConnection");
                Thread thread = this.workingThread;
                Intrinsics.checkNotNull(thread);
                thread.start();
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final Selector getSelector() {
        Selector selector = this.selector;
        Intrinsics.checkNotNull(selector);
        return selector;
    }

    public final Timer getTimer() {
        Timer timer;
        synchronized (this) {
            if (this.timer == null) {
                this.timer = new Timer("SLConnectionTimer", true);
            }
            timer = this.timer;
            Intrinsics.checkNotNull(timer);
        }
        return timer;
    }

    @Override // java.lang.Runnable
    public void run() {
        Selector selector = this.selector;
        Intrinsics.checkNotNull(selector);
        Debug.Log("working thread started");
        try {
        while (!selector.keys().isEmpty()) {
            int i2 = 1000;
            try {
                for (SelectionKey selectionKey : selector.keys()) {
                    try {
                        SLCircuit sLCircuit = (SLCircuit) selectionKey.attachment();
                        if (sLCircuit != null && selectionKey.isValid()) {
                            sLCircuit.ProcessWakeup();
                            int i = sLCircuit.getIdleInterval();
                            if (i < i2) {
                                i2 = i;
                            }
                        }
                    } catch (ConcurrentModificationException e) {
                    } catch (NoSuchElementException e2) {
                    } catch (Throwable t) {
                        /* BUILD 9.96: one circuit's wakeup
                         * throw must not kill the selector
                         * thread for every circuit. */
                        Debug.Log("SLConnection: wakeup threw, dropping: " + t);
                    }
                }
                Iterator<SelectionKey> it = selector.selectedKeys().iterator();
                while (it.hasNext()) {
                    try {
                        SelectionKey next = it.next();
                        it.remove();
                        SLCircuit sLCircuit2 = (SLCircuit) next.attachment();
                        if (sLCircuit2 != null) {
                            if (next.isValid() && next.isReadable()) {
                                sLCircuit2.ProcessReceive();
                            }
                            if (next.isValid() && next.isWritable()) {
                                sLCircuit2.ProcessTransmit();
                            }
                            if (next.isValid()) {
                                sLCircuit2.UpdateSelectorOps();
                                sLCircuit2.TryProcessIdle();
                            }
                        }
                    } catch (CancelledKeyException e3) {
                    } catch (ClosedSelectorException e4) {
                    } catch (ConcurrentModificationException e5) {
                    } catch (NoSuchElementException e6) {
                    } catch (Throwable t) {
                        Debug.Log("SLConnection: key handling threw, dropping: " + t);
                    }
                }
                selector.select(i2);
            } catch (IOException e7) {
                e7.printStackTrace();
                for (SelectionKey selectionKey2 : selector.keys()) {
                    try {
                        SLCircuit sLCircuit3 = (SLCircuit) selectionKey2.attachment();
                        if (sLCircuit3 != null && selectionKey2.isValid()) {
                            sLCircuit3.ProcessNetworkError();
                        }
                    } catch (CancelledKeyException e8) {
                    } catch (ClosedSelectorException e9) {
                    } catch (ConcurrentModificationException e10) {
                    } catch (NoSuchElementException e11) {
                    } catch (Throwable t) {
                        Debug.Log("SLConnection: network-error handling threw: " + t);
                    }
                }
            }
        }
        } catch (Throwable t) {
            Debug.Log("SLConnection: selector loop threw, exiting: " + t);
        } finally {
            /* BUILD 9.96: always clear workingThread/timer
             * so a later AddCircuit can restart the thread
             * instead of believing a dead one is running. */
            Debug.Log("working thread exiting");
            synchronized (this) {
                this.workingThread = null;
                if (this.timer != null) {
                    Timer timer = this.timer;
                    Intrinsics.checkNotNull(timer);
                    timer.cancel();
                    this.timer = null;
                }
                Unit unit = Unit.INSTANCE;
            }
        }
    }
}
