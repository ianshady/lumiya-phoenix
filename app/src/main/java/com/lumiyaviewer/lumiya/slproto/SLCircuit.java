package com.lumiyaviewer.lumiya.slproto;

import android.os.SystemClock;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.slproto.auth.SLAuthReply;
import com.lumiyaviewer.lumiya.slproto.caps.SLCapEventQueue;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageRouter;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.messages.CompletePingCheck;
import com.lumiyaviewer.lumiya.slproto.messages.PacketAck;
import com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.messages.StartPingCheck;
import com.lumiyaviewer.lumiya.slproto.modules.SLIdleHandler;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.CancelledKeyException;
import java.nio.channels.DatagramChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLCircuit.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000Â\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0005\n\u0000\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0010\u0000\n\u0002\b\u000b\n\u0002\u0010\u0015\n\u0002\b\u0005\b\u0016\u0018\u0000 n2\u00020\u0001:\u0001nB)\b\u0000\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\b\u0010\b\u001a\u0004\u0018\u00010\u0000¢\u0006\u0002\u0010\tJ\b\u0010?\u001a\u00020@H\u0016J\u0016\u0010A\u001a\u00020@2\u0006\u0010B\u001a\u00020C2\u0006\u0010D\u001a\u00020EJ\u0010\u0010F\u001a\u00020@2\u0006\u0010G\u001a\u00020-H\u0016J\u0018\u0010H\u001a\u00020@2\u0006\u0010I\u001a\u00020J2\u0006\u0010K\u001a\u000202H\u0002J\u0010\u0010L\u001a\u00020@2\u0006\u0010G\u001a\u00020-H\u0016J\u0010\u0010M\u001a\u00020@2\u0006\u0010N\u001a\u00020OH\u0016J\u0010\u0010P\u001a\u00020@2\u0006\u0010Q\u001a\u00020RH\u0016J\b\u0010S\u001a\u00020@H\u0004J\b\u0010T\u001a\u00020@H\u0016J\b\u0010U\u001a\u00020@H\u0016J\b\u0010V\u001a\u00020@H\u0016J\u0006\u0010W\u001a\u00020\u000bJ\u000e\u0010X\u001a\u00020@2\u0006\u0010I\u001a\u00020\u001bJ\b\u0010Y\u001a\u00020@H\u0002J\b\u0010Z\u001a\u00020@H\u0016J\u0006\u0010[\u001a\u00020\u000bJ\b\u0010\\\u001a\u00020@H\u0016J\u000e\u0010]\u001a\u00020@2\u0006\u0010I\u001a\u00020^J\u000e\u0010_\u001a\u00020@2\u0006\u0010G\u001a\u00020-J\u0006\u0010`\u001a\u00020@J\u000e\u0010a\u001a\u00020@2\u0006\u0010I\u001a\u00020^J\u0006\u0010b\u001a\u00020@J\u0006\u0010c\u001a\u00020\u0007J\u0006\u0010d\u001a\u00020\u0013J\u0006\u0010e\u001a\u00020\u0003J\b\u0010f\u001a\u00020\u001bH\u0016J)\u0010g\u001a\u00020\u001b2\u0006\u00101\u001a\u0002022\u0006\u0010h\u001a\u00020\u001b2\u0006\u0010i\u001a\u00020j2\u0006\u0010k\u001a\u00020jH\u0082 J\u0010\u0010l\u001a\u00020@2\u0006\u0010m\u001a\u00020\u000bH\u0016R\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0004\u001a\u00020\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\f\u0010\r\"\u0004\b\u000e\u0010\u000fR\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u00020\u00138\u0004X\u0085\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0014\u001a\u00020\u0003X\u0084\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0015\u0010\u0016\"\u0004\b\u0017\u0010\u0018R\u0014\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\u001b0\u001aX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001c\u001a\b\u0012\u0004\u0012\u00020\u001e0\u001dX\u0082\u000e¢\u0006\u0002\n\u0000R\u0011\u0010\u001f\u001a\u00020\u000b8F¢\u0006\u0006\u001a\u0004\b\u001f\u0010 R\u000e\u0010!\u001a\u00020\"X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020$X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010%\u001a\u00020$X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010&\u001a\u00020\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010'\u001a\u00020(X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010)\u001a\u00020*X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010+\u001a\b\u0012\u0004\u0012\u00020-0,X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010.\u001a\b\u0012\u0004\u0012\u00020\u001b0\u001dX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010/\u001a\u00020\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u00100\u001a\b\u0012\u0004\u0012\u00020\u001b0\u001dX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00101\u001a\u000202X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00103\u001a\u000204X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u00105\u001a\u000206X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b7\u00108\"\u0004\b9\u0010:R\u000e\u0010;\u001a\u000202X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010<\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010=\u001a\u000202X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010>\u001a\b\u0012\u0004\u0012\u00020-0,X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006o"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/SLCircuit;", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "gridConnection", "Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;", "circuitInfo", "Lcom/lumiyaviewer/lumiya/slproto/SLCircuitInfo;", "authReply", "Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthReply;", "circuit", "(Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;Lcom/lumiyaviewer/lumiya/slproto/SLCircuitInfo;Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthReply;Lcom/lumiyaviewer/lumiya/slproto/SLCircuit;)V", "backgroundStateField", "", "getCircuitInfo", "()Lcom/lumiyaviewer/lumiya/slproto/SLCircuitInfo;", "setCircuitInfo", "(Lcom/lumiyaviewer/lumiya/slproto/SLCircuitInfo;)V", "datagramChannel", "Ljava/nio/channels/DatagramChannel;", "eventBus", "Lcom/lumiyaviewer/lumiya/eventbus/EventBus;", "gridConn", "getGridConn", "()Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;", "setGridConn", "(Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;)V", "handledPackets", "Ljava/util/Queue;", "", "idleHandlers", "", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLIdleHandler;", "isBackgroundState", "()Z", "lastPingID", "", "lastPingSent", "", "lastReceivedPacketMillis", "lastReceivedSeqnum", "lastSeqNum", "Ljava/util/concurrent/atomic/AtomicInteger;", "messageRouter", "Lcom/lumiyaviewer/lumiya/slproto/handler/SLMessageRouter;", "outgoingQueue", "Ljava/util/concurrent/ConcurrentLinkedQueue;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "pendingAcks", "pingSentCount", "receivedAcks", "rxBuffer", "Ljava/nio/ByteBuffer;", "selectionKey", "Ljava/nio/channels/SelectionKey;", "selector", "Ljava/nio/channels/Selector;", "getSelector", "()Ljava/nio/channels/Selector;", "setSelector", "(Ljava/nio/channels/Selector;)V", "tempBuffer", "timedOut", "txBuffer", "unackedQueue", "CloseCircuit", "", "DefaultEventQueueHandler", "capsEventType", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCapEventQueue$CapsEventType;", "llsdNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "DefaultMessageHandler", "message", "DumpDebugBuffer", "var1", "", "byteBuffer", "HandleMessage", "HandlePacketAck", "packetAck", "Lcom/lumiyaviewer/lumiya/slproto/messages/PacketAck;", "HandleStartPingCheck", "startPingCheck", "Lcom/lumiyaviewer/lumiya/slproto/messages/StartPingCheck;", "InvokeProcessIdle", "ProcessCloseCircuit", "ProcessIdle", "ProcessNetworkError", "ProcessReceive", "ProcessReceivedAck", "ProcessResends", "ProcessTimeout", "ProcessTransmit", "ProcessWakeup", "RegisterMessageHandler", "", "SendMessage", "TryProcessIdle", "UnregisterMessageHandler", "UpdateSelectorOps", "getAuthReply", "getEventBus", "getGridConnection", "getIdleInterval", "nativeProcessReceive", "length", "outMeta", "", "outAcks", "setBackgroundState", "inBackground", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLCircuit extends SLMessageHandler {
    private static final int BACKGROUND_IDLE_INTERVAL = 10000;
    private static final long BACKGROUND_NEED_PING_TIMEOUT = 120000;
    private static final long BACKGROUND_PING_INTERVAL = 120000;
    private static final int DEFAULT_IDLE_INTERVAL = 1000;
    private static final int FAST_IDLE_INTERVAL = 100;
    private static final int MESSAGE_MAX_RETRIES = 3;
    private static final int MESSAGE_TIMEOUT_MILLIS = 5000;
    private static final long NEED_PING_TIMEOUT = 10000;
    private static final long PING_INTERVAL = 5000;
    private static final int TRACK_HANDLED_PACKETS = 1024;
    private static final int UNANSWERED_PINGS = 3;
    private static boolean isNativeLoaded;
    public SLAuthReply authReply;
    private volatile boolean backgroundStateField;
    private SLCircuitInfo circuitInfo;
    private DatagramChannel datagramChannel;
    protected final EventBus eventBus;
    private SLGridConnection gridConn;
    private Queue<Integer> handledPackets;
    /* BUILD 9.96: CopyOnWrite -- register/unregister
     * synchronize on the circuit but iteration did not. */
    private List<SLIdleHandler> idleHandlers;
    private volatile boolean closed996;
    private byte lastPingID;
    private long lastPingSent;
    private long lastReceivedPacketMillis;
    private int lastReceivedSeqnum;
    private AtomicInteger lastSeqNum;
    private SLMessageRouter messageRouter;
    private ConcurrentLinkedQueue<SLMessage> outgoingQueue;
    /* BUILD 9.150: priority lane for keepalive
     * replies (CompletePingCheck / StartPingCheck
     * / PacketAck) so they never wait behind a
     * flooded outgoing queue; ProcessTransmit
     * drains this lane first, one message per
     * writable event exactly as before. */
    private ConcurrentLinkedQueue<SLMessage>
            outgoingPriorityQueue9150 =
            new ConcurrentLinkedQueue<>();
    private List<Integer> pendingAcks;
    private int pingSentCount;
    private List<Integer> receivedAcks;
    private ByteBuffer rxBuffer;
    /* BUILD 9.137: native receive scratch. */
    private int[] rxMeta9137;
    private int[] rxAcks9137;
    private SelectionKey selectionKey;
    private Selector selector;
    private ByteBuffer tempBuffer;
    private boolean timedOut;
    private ByteBuffer txBuffer;
    private ConcurrentLinkedQueue<SLMessage> unackedQueue;

    private final native int nativeProcessReceive(ByteBuffer rxBuffer, int length, int[] outMeta, int[] outAcks);

    public SLCircuit(SLGridConnection gridConnection, SLCircuitInfo circuitInfo, SLAuthReply authReply, SLCircuit circuit) throws IOException {
        Intrinsics.checkNotNullParameter(gridConnection, "gridConnection");
        Intrinsics.checkNotNullParameter(circuitInfo, "circuitInfo");
        Intrinsics.checkNotNullParameter(authReply, "authReply");
        this.eventBus = EventBus.INSTANCE.getInstance();
        this.idleHandlers = new CopyOnWriteArrayList();
        this.messageRouter = new SLMessageRouter();
        this.lastPingSent = 0L;
        this.pingSentCount = 0;
        this.lastPingID = (byte) 0;
        this.timedOut = false;
        this.messageRouter = new SLMessageRouter();
        this.idleHandlers = new CopyOnWriteArrayList();
        this.gridConn = gridConnection;
        this.circuitInfo = circuitInfo;
        this.authReply = authReply;
        this.selector = gridConnection.getSelector();
        if (circuit != null) {
            this.lastReceivedPacketMillis = circuit.lastReceivedPacketMillis;
            this.lastSeqNum = circuit.lastSeqNum;
            this.outgoingQueue = circuit.outgoingQueue;
            this.outgoingPriorityQueue9150 =
                    circuit.outgoingPriorityQueue9150;
            this.unackedQueue = circuit.unackedQueue;
            this.pendingAcks = circuit.pendingAcks;
            this.handledPackets = circuit.handledPackets;
            this.lastReceivedSeqnum = circuit.lastReceivedSeqnum;
            this.receivedAcks = circuit.receivedAcks;
            this.txBuffer = circuit.txBuffer;
            this.tempBuffer = circuit.tempBuffer;
            this.rxBuffer = circuit.rxBuffer;
            this.datagramChannel = circuit.datagramChannel;
            this.selectionKey = circuit.selectionKey;
            this.selectionKey.attach(this);
            return;
        }
        this.lastReceivedPacketMillis = SystemClock.elapsedRealtime();
        this.lastSeqNum = new AtomicInteger(0);
        this.outgoingQueue = new ConcurrentLinkedQueue<>();
        this.unackedQueue = new ConcurrentLinkedQueue<>();
        List<Integer> listSynchronizedList = Collections.synchronizedList(new LinkedList());
        Intrinsics.checkNotNullExpressionValue(listSynchronizedList, "synchronizedList(...)");
        this.pendingAcks = listSynchronizedList;
        this.handledPackets = new LinkedList();
        this.lastReceivedSeqnum = 0;
        this.receivedAcks = new ArrayList();
        ByteBuffer byteBufferAllocateDirect = ByteBuffer.allocateDirect(65536);
        Intrinsics.checkNotNullExpressionValue(byteBufferAllocateDirect, "allocateDirect(...)");
        this.txBuffer = byteBufferAllocateDirect;
        ByteBuffer byteBufferAllocateDirect2 = ByteBuffer.allocateDirect(65536);
        Intrinsics.checkNotNullExpressionValue(byteBufferAllocateDirect2, "allocateDirect(...)");
        this.tempBuffer = byteBufferAllocateDirect2;
        ByteBuffer byteBufferAllocateDirect3 = ByteBuffer.allocateDirect(65536);
        Intrinsics.checkNotNullExpressionValue(byteBufferAllocateDirect3, "allocateDirect(...)");
        this.rxBuffer = byteBufferAllocateDirect3;
        DatagramChannel datagramChannelOpen = DatagramChannel.open();
        Intrinsics.checkNotNullExpressionValue(datagramChannelOpen, "open(...)");
        this.datagramChannel = datagramChannelOpen;
        this.datagramChannel.configureBlocking(false);
        this.datagramChannel.connect(circuitInfo.socketAddress);
        SelectionKey selectionKeyRegister = this.datagramChannel.register(this.selector, 1);
        Intrinsics.checkNotNullExpressionValue(selectionKeyRegister, "register(...)");
        this.selectionKey = selectionKeyRegister;
        this.selectionKey.attach(this);
    }

    public final SLCircuitInfo getCircuitInfo() {
        return this.circuitInfo;
    }

    public final void setCircuitInfo(SLCircuitInfo sLCircuitInfo) {
        Intrinsics.checkNotNullParameter(sLCircuitInfo, "<set-?>");
        this.circuitInfo = sLCircuitInfo;
    }

    protected final SLGridConnection getGridConn() {
        return this.gridConn;
    }

    protected final void setGridConn(SLGridConnection sLGridConnection) {
        Intrinsics.checkNotNullParameter(sLGridConnection, "<set-?>");
        this.gridConn = sLGridConnection;
    }

    public final Selector getSelector() {
        return this.selector;
    }

    public final void setSelector(Selector selector) {
        Intrinsics.checkNotNullParameter(selector, "<set-?>");
        this.selector = selector;
    }

    /* JADX INFO: renamed from: isBackgroundState, reason: from getter */
    public final boolean getBackgroundStateField() {
        return this.backgroundStateField;
    }

    static {
        try {
            System.loadLibrary("rust_mirror");
            isNativeLoaded = true;
        } catch (Throwable th) {
            Debug.Log("SLCircuit: librust_mirror.so not loaded, using JVM fallback");
            isNativeLoaded = false;
        }
    }

    private final void DumpDebugBuffer(String var1, ByteBuffer byteBuffer) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(var1).append(": ");
        int iLimit = byteBuffer.limit();
        for (int var3 = 0; var3 < iLimit; var3++) {
            stringBuilder.append(Integer.toHexString(byteBuffer.get(var3) & 255));
        }
        String string = stringBuilder.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        Debug.Log(string);
    }

    private final void ProcessResends() {
        Iterator<SLMessage> it = this.unackedQueue.iterator();
        Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
        boolean var1 = false;
        while (it.hasNext()) {
            SLMessage next = it.next();
            Intrinsics.checkNotNullExpressionValue(next, "next(...)");
            SLMessage message = next;
            if (System.currentTimeMillis() >= message.getSentTimeMillis() + PING_INTERVAL) {
                it.remove();
                message.setRetries(message.getRetries() + 1);
                if (message.getRetries() > 3) {
                    message.handleMessageTimeout();
                } else {
                    message.setResent(true);
                    message.setSentTimeMillis(System.currentTimeMillis());
                    this.outgoingQueue.add(message);
                    var1 = true;
                }
            }
        }
        if (var1) {
            UpdateSelectorOps();
            this.selector.wakeup();
        }
        TryProcessIdle();
    }

    public void CloseCircuit() {
        this.closed996 = true;
        this.selectionKey.cancel();
        try {
            this.datagramChannel.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.selector.wakeup();
        ProcessCloseCircuit();
    }

    public final void DefaultEventQueueHandler(SLCapEventQueue.CapsEventType capsEventType, LLSDNode llsdNode) {
        Intrinsics.checkNotNullParameter(capsEventType, "capsEventType");
        Intrinsics.checkNotNullParameter(llsdNode, "llsdNode");
        if (!this.messageRouter.handleEventQueueMessage(capsEventType, llsdNode)) {
            Debug.Log("Unhandled event queue msg: type = " + capsEventType);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void DefaultMessageHandler(SLMessage message) {
        Intrinsics.checkNotNullParameter(message, "message");
        this.messageRouter.handleMessage(message);
    }

    public void HandleMessage(SLMessage message) {
        Intrinsics.checkNotNullParameter(message, "message");
        message.Handle(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandlePacketAck(PacketAck packetAck) {
        Intrinsics.checkNotNullParameter(packetAck, "packetAck");
        Iterator<PacketAck.Packets> it = packetAck.Packets_Fields.iterator();
        Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
        while (it.hasNext()) {
            ProcessReceivedAck(it.next().ID);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleStartPingCheck(StartPingCheck startPingCheck) {
        Intrinsics.checkNotNullParameter(startPingCheck, "startPingCheck");
        CompletePingCheck completePingCheck = new CompletePingCheck();
        completePingCheck.PingID_Field.PingID = startPingCheck.PingID_Field.PingID;
        SendMessage(completePingCheck);
    }

    protected final void InvokeProcessIdle() {
        /* BUILD 9.96: per-handler guard -- one throwing
         * idle handler must not kill the circuit thread
         * or starve the remaining handlers. */
        try {
            ProcessIdle();
        } catch (Throwable t) {
            Debug.Log("SLCircuit: ProcessIdle threw: " + t);
        }
        for (SLIdleHandler handler : this.idleHandlers) {
            try {
                handler.ProcessIdle();
            } catch (Throwable t) {
                Debug.Log("SLCircuit: idle handler threw: " + t);
            }
        }
    }

    public void ProcessCloseCircuit() {
    }

    public void ProcessIdle() {
    }

    public void ProcessNetworkError() {
    }

    /* JADX WARN: Code duplicated, block: B:65:0x015b  */
    /* JADX WARN: Code duplicated, block: B:94:0x01e2  */
    public final boolean ProcessReceive() throws IOException {
        SLMessage message2;
        boolean var1;
        this.rxBuffer.clear();
        this.rxBuffer.order(ByteOrder.BIG_ENDIAN);
        int bytesRead = this.datagramChannel.read(this.rxBuffer);
        if (bytesRead <= 0) {
            return false;
        }
        this.rxBuffer.flip();
        this.receivedAcks.clear();
        if (isNativeLoaded) {
            /* BUILD 9.137 allocation: reuse per-circuit
             * native scratch (was int[7]+int[256] per
             * packet). Zero-filled before the native
             * call so ack termination is identical to
             * a fresh array whatever the native side
             * writes. OFF = exact 9.136 allocation. */
            int[] outMeta;
            int[] outAcks;
            if (com.lumiyaviewer.lumiya.render.Perf9131
                    .gcEnabled()) {
                if (this.rxMeta9137 == null) {
                    this.rxMeta9137 = new int[7];
                    this.rxAcks9137 = new int[256];
                }
                outMeta = this.rxMeta9137;
                outAcks = this.rxAcks9137;
                java.util.Arrays.fill(outMeta, 0);
                java.util.Arrays.fill(outAcks, 0);
                com.lumiyaviewer.lumiya.render.Perf9137
                        .rxScratchReuse9137++;
            } else {
                outMeta = new int[7];
                outAcks = new int[256];
            }
            int result = nativeProcessReceive(this.rxBuffer, bytesRead, outMeta, outAcks);
            switch (result) {
                case 0:
                    return true;
                case 1:
                    int seqNum = outMeta[0];
                    boolean isReliable = outMeta[1] != 0;
                    boolean isResent = outMeta[2] != 0;
                    boolean zeroCoded = outMeta[3] != 0;
                    boolean hasAcks = outMeta[4] != 0;
                    int bodyOffset = outMeta[5];
                    int bodyLen = outMeta[6];
                    if (hasAcks) {
                        for (int i = 0; i < outAcks.length && outAcks[i] != 0; i++) {
                            int ackSeq = outAcks[i];
                            this.receivedAcks.add(Integer.valueOf(ackSeq));
                            ProcessReceivedAck(ackSeq);
                        }
                    }
                    this.lastReceivedPacketMillis = SystemClock.elapsedRealtime();
                    this.pingSentCount = 0;
                    this.lastReceivedSeqnum = seqNum;
                    while (this.handledPackets.size() >= 1024 && this.handledPackets.poll() != null) {
                    }
                    this.handledPackets.add(Integer.valueOf(seqNum));
                    ByteBuffer msgBuffer = this.rxBuffer.duplicate().order(ByteOrder.BIG_ENDIAN);
                    msgBuffer.position(bodyOffset);
                    msgBuffer.limit(bodyOffset + bodyLen);
                    SLMessage.Companion companion = SLMessage.INSTANCE;
                    Intrinsics.checkNotNull(msgBuffer);
                    SLMessage message = companion.Unpack(msgBuffer, this.tempBuffer, this.receivedAcks);
                    if (message != null) {
                        message.setSeqNum(seqNum);
                        message.setReliable(isReliable);
                        message.setResent(isResent);
                        message.setZeroCoded(zeroCoded);
                        if (isReliable && !this.pendingAcks.contains(Integer.valueOf(seqNum))) {
                            this.pendingAcks.add(Integer.valueOf(seqNum));
                        }
                        HandleMessage(message);
                        return true;
                    }
                    return true;
            }
        }
        SLMessage message3 = SLMessage.INSTANCE.Unpack(this.rxBuffer, this.tempBuffer, this.receivedAcks);
        if (message3 != null) {
            SLCircuit $this$ProcessReceive_u24lambda_u240 = this;
            $this$ProcessReceive_u24lambda_u240.lastReceivedPacketMillis = SystemClock.elapsedRealtime();
            $this$ProcessReceive_u24lambda_u240.pingSentCount = 0;
            if (message3.getSeqNum() - $this$ProcessReceive_u24lambda_u240.lastReceivedSeqnum <= 0) {
                Debug.Printf("Detected incoming out of order: seqNum = %d", Integer.valueOf(message3.getSeqNum()));
                if (!(message3 instanceof PacketAck) && !(message3 instanceof StartPingCheck) && !(message3 instanceof CompletePingCheck) && $this$ProcessReceive_u24lambda_u240.handledPackets.contains(Integer.valueOf(message3.getSeqNum()))) {
                    Debug.Printf("Detected incoming duplicate: seqNum = %d", Integer.valueOf(message3.getSeqNum()));
                    var1 = true;
                } else {
                    var1 = false;
                }
            } else {
                var1 = false;
            }
            if (var1) {
                message2 = null;
            } else {
                while (this.handledPackets.size() >= 1024 && this.handledPackets.poll() != null) {
                }
                this.handledPackets.add(Integer.valueOf(message3.getSeqNum()));
                this.lastReceivedSeqnum = message3.getSeqNum();
                if (!(message3 instanceof PacketAck) && !(message3 instanceof StartPingCheck)) {
                    message2 = message3;
                } else {
                    message3.Handle(this);
                    message2 = null;
                }
            }
        } else {
            Debug.Log("message discarded!");
            message2 = null;
        }
        Iterator<Integer> it = this.receivedAcks.iterator();
        while (it.hasNext()) {
            ProcessReceivedAck(it.next().intValue());
        }
        if (message3 != null && message3.getIsReliable()) {
            Iterator<Integer> it2 = this.pendingAcks.iterator();
            boolean var5 = false;
            while (it2.hasNext()) {
                if (it2.next().intValue() == message3.getSeqNum()) {
                    var5 = true;
                    if (!var5) {
                        this.pendingAcks.add(Integer.valueOf(message3.getSeqNum()));
                    }
                }
            }
            if (!var5) {
                this.pendingAcks.add(Integer.valueOf(message3.getSeqNum()));
            }
        }
        if (message2 != null) {
            HandleMessage(message2);
            return true;
        }
        return true;
    }

    public final void ProcessReceivedAck(int var1) {
        Iterator<SLMessage> it = this.unackedQueue.iterator();
        Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
        while (it.hasNext()) {
            SLMessage next = it.next();
            Intrinsics.checkNotNullExpressionValue(next, "next(...)");
            SLMessage message = next;
            if (message.getSeqNum() == var1) {
                it.remove();
                message.handleMessageAcknowledged();
            }
        }
        Iterator<SLMessage> it2 = this.outgoingQueue.iterator();
        Intrinsics.checkNotNullExpressionValue(it2, "iterator(...)");
        while (it2.hasNext()) {
            SLMessage next2 = it2.next();
            Intrinsics.checkNotNullExpressionValue(next2, "next(...)");
            SLMessage message2 = next2;
            if (message2.getSeqNum() == var1) {
                it2.remove();
                message2.handleMessageAcknowledged();
            }
        }
        Iterator<SLMessage> it3 =
                this.outgoingPriorityQueue9150
                        .iterator();
        while (it3.hasNext()) {
            SLMessage message3 = it3.next();
            if (message3.getSeqNum() == var1) {
                it3.remove();
                message3.handleMessageAcknowledged();
            }
        }
    }

    public void ProcessTimeout() {
    }

    public final boolean ProcessTransmit() throws IOException {
        SLMessage message =
                this.outgoingPriorityQueue9150.peek();
        if (message == null) {
            message = this.outgoingQueue.peek();
        }
        if (message != null) {
            int var2;
            try {
                message.Pack(this.txBuffer, this.tempBuffer);
                var2 = message.AppendPendingAcks(this.txBuffer, this.pendingAcks);
            } catch (Throwable t) {
                /* BUILD 9.96: poison head -- a message whose
                 * pack throws stayed at the queue head and
                 * blocked every later send forever. Drop it. */
                Debug.Log("SLCircuit: dropping poison outgoing message "
                        + message.getClass().getSimpleName() + ": " + t);
                this.outgoingQueue.remove(message);
                this.outgoingPriorityQueue9150
                        .remove(message);
                return false;
            }
            this.txBuffer.flip();
            if (this.datagramChannel.write(this.txBuffer) != 0) {
                this.outgoingQueue.remove(message);
                this.outgoingPriorityQueue9150
                        .remove(message);
                if (var2 >= this.pendingAcks.size()) {
                    this.pendingAcks.clear();
                } else {
                    for (int var1 = 0; var1 < var2; var1++) {
                        this.pendingAcks.remove(0);
                    }
                }
                if (message.getIsReliable()) {
                    this.unackedQueue.add(message);
                }
                return true;
            }
        } else if (!this.pendingAcks.isEmpty()) {
            PacketAck packetAck = new PacketAck();
            packetAck.setSeqNum(this.lastSeqNum.incrementAndGet());
            Iterator<Integer> it = this.pendingAcks.iterator();
            int var6 = 0;
            while (it.hasNext() && packetAck.CalcPayloadSize() < 1018) {
                PacketAck.Packets packets = new PacketAck.Packets();
                packets.ID = it.next().intValue();
                packetAck.Packets_Fields.add(packets);
                var6++;
            }
            try {
                packetAck.Pack(this.txBuffer, this.tempBuffer);
            } catch (Throwable t) {
                Debug.Log("SLCircuit: PacketAck pack threw: " + t);
                return false;
            }
            this.txBuffer.flip();
            if (this.datagramChannel.write(this.txBuffer) != 0) {
                if (var6 >= this.pendingAcks.size()) {
                    this.pendingAcks.clear();
                } else {
                    for (int var7 = 0; var7 < var6; var7++) {
                        this.pendingAcks.remove(0);
                    }
                }
                return true;
            }
        }
        return false;
    }

    public void ProcessWakeup() {
        ProcessResends();
        TryProcessIdle();
    }

    public final void RegisterMessageHandler(Object var1) {
        Intrinsics.checkNotNullParameter(var1, "var1");
        synchronized (this) {
            this.messageRouter.registerHandler(var1);
            if (var1 instanceof SLIdleHandler) {
                this.idleHandlers.add((SLIdleHandler) var1);
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void SendMessage(SLMessage message) {
        Intrinsics.checkNotNullParameter(message, "message");
        if (this.closed996) {
            /* BUILD 9.96: drop sends on a closed circuit
             * instead of queueing into a dead selector. */
            Debug.Log("SLCircuit: SendMessage on closed circuit dropped");
            return;
        }
        message.setSeqNum(this.lastSeqNum.incrementAndGet());
        message.setSentTimeMillis(System.currentTimeMillis());
        message.setRetries(0);
        if (message instanceof CompletePingCheck
                || message instanceof StartPingCheck
                || message instanceof PacketAck) {
            this.outgoingPriorityQueue9150.add(message);
        } else {
            this.outgoingQueue.add(message);
        }
        UpdateSelectorOps();
        this.selector.wakeup();
    }

    public void setBackgroundState(boolean inBackground) {
        if (this.backgroundStateField != inBackground) {
            this.backgroundStateField = inBackground;
            Debug.Printf("SLCircuit: background state changed to %b", Boolean.valueOf(inBackground));
            if (!inBackground) {
                this.lastPingSent = SystemClock.elapsedRealtime();
                this.selector.wakeup();
            }
        }
    }

    public final void TryProcessIdle() {
        long nowMillis = SystemClock.elapsedRealtime();
        long needPingTimeout = getBackgroundStateField() ? 120000L : 10000L;
        long pingInterval = getBackgroundStateField() ? 120000L : PING_INTERVAL;
        if (nowMillis >= this.lastReceivedPacketMillis + needPingTimeout && nowMillis >= this.lastPingSent + pingInterval) {
            if (this.pingSentCount >= 3) {
                if (!this.timedOut) {
                    this.timedOut = true;
                    Debug.Log("SLCircuit: Total timeout.");
                    ProcessTimeout();
                    return;
                }
                return;
            }
            Debug.Log("SLCircuit: Sending ping ID " + ((int) this.lastPingID));
            StartPingCheck startPingCheck = new StartPingCheck();
            int var1 = this.lastSeqNum.get();
            SLMessage message = this.unackedQueue.peek();
            if (message != null) {
                var1 = message.getSeqNum();
            }
            StartPingCheck.PingID pingID = startPingCheck.PingID_Field;
            byte lastPingID = this.lastPingID;
            this.lastPingID = (byte) (lastPingID + 1);
            pingID.PingID = lastPingID;
            startPingCheck.PingID_Field.OldestUnacked = var1;
            SendMessage(startPingCheck);
            this.pingSentCount++;
            this.lastPingSent = nowMillis;
        }
    }

    public final void UnregisterMessageHandler(Object var1) {
        Intrinsics.checkNotNullParameter(var1, "var1");
        synchronized (this) {
            this.messageRouter.unregisterHandler(var1);
            if (var1 instanceof SLIdleHandler) {
                this.idleHandlers.remove(var1);
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void UpdateSelectorOps() {
        if (this.selectionKey.isValid()) {
            try {
                if (this.outgoingQueue.isEmpty() && this.outgoingPriorityQueue9150.isEmpty() && this.pendingAcks.isEmpty()) {
                    this.selectionKey.interestOps(1);
                } else {
                    this.selectionKey.interestOps(5);
                }
            } catch (CancelledKeyException e) {
                Debug.Warning(e);
            }
        }
    }

    public final SLAuthReply getAuthReply() {
        return this.authReply;
    }

    public final EventBus getEventBus() {
        return this.eventBus;
    }

    public final SLGridConnection getGridConnection() {
        return this.gridConn;
    }

    public int getIdleInterval() {
        synchronized (this) {
            Unit unit = Unit.INSTANCE;
        }
        return getBackgroundStateField() ? 10000 : 1000;
    }
}
