package com.lumiyaviewer.lumiya.slproto.modules;

import com.google.common.base.Strings;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Table;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.orm.InventoryDB;
import com.lumiyaviewer.lumiya.orm.InventoryEntryList;
import com.lumiyaviewer.lumiya.orm.InventoryQuery;
import com.lumiyaviewer.lumiya.react.AsyncRequestHandler;
import com.lumiyaviewer.lumiya.react.RequestHandler;
import com.lumiyaviewer.lumiya.react.ResultHandler;
import com.lumiyaviewer.lumiya.react.SimpleRequestHandler;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.SLParcelInfo;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearable;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearableData;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearableType;
import com.lumiyaviewer.lumiya.slproto.avatar.AvatarPhysics;
import com.lumiyaviewer.lumiya.slproto.avatar.HoverHeight;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAvatarParams;
import com.lumiyaviewer.lumiya.slproto.baker.BakeProcess;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.events.SLBakingProgressEvent;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.https.GenericHTTPExecutor;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLRequest;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventory;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryType;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.messages.AgentIsNowWearing;
import com.lumiyaviewer.lumiya.slproto.messages.AgentSetAppearance;
import com.lumiyaviewer.lumiya.slproto.messages.AgentWearablesRequest;
import com.lumiyaviewer.lumiya.slproto.messages.AgentWearablesUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.messages.DetachAttachmentIntoInv;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectDetach;
import com.lumiyaviewer.lumiya.slproto.messages.RezMultipleAttachmentsFromInv;
import com.lumiyaviewer.lumiya.slproto.messages.RezSingleAttachmentFromInv;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.Perf9199;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.users.manager.InventoryManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.TypeIntrinsics;

/* JADX INFO: compiled from: SLAvatarAppearance.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\u008a\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0007\n\u0002\u0010\u0015\n\u0000\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0010 \n\u0002\b\u000e\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0015\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0014\n\u0002\u0018\u0002\n\u0002\b\r\b\u0016\u0018\u0000 ¤\u00012\u00020\u00012\u00020\u0002:\u0004¤\u0001¥\u0001B\u001d\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\u001e\u0010M\u001a\u00020N2\u0006\u0010O\u001a\u00020?2\u0006\u0010P\u001a\u00020%2\u0006\u0010Q\u001a\u00020\rJ&\u0010R\u001a\u00020N2\f\u0010S\u001a\b\u0012\u0004\u0012\u00020?0T2\u0006\u0010U\u001a\u00020\r2\b\u0010V\u001a\u0004\u0018\u00010?J\u000e\u0010W\u001a\u00020N2\u0006\u0010O\u001a\u00020?J\u000e\u0010X\u001a\u00020N2\u0006\u0010Y\u001a\u00020HJ\u0010\u0010X\u001a\u00020N2\u0006\u0010Z\u001a\u00020%H\u0002J\u000e\u0010[\u001a\u00020N2\u0006\u0010P\u001a\u00020%J\u000e\u0010\\\u001a\u00020N2\u0006\u0010]\u001a\u00020KJ\u0015\u0010^\u001a\u00020N2\u0006\u0010_\u001a\u00020\rH\u0000¢\u0006\u0002\b`J\u0010\u0010a\u001a\u00020N2\u0006\u0010b\u001a\u00020cH\u0007J\u000e\u0010d\u001a\u00020N2\u0006\u0010e\u001a\u00020fJ\b\u0010g\u001a\u00020NH\u0016J\b\u0010h\u001a\u00020NH\u0016J\u000e\u0010i\u001a\u00020N2\u0006\u0010j\u001a\u00020kJ\b\u0010l\u001a\u00020NH\u0002J\b\u0010m\u001a\u00020NH\u0002J\b\u0010n\u001a\u00020NH\u0002J\u0006\u0010o\u001a\u00020NJ\b\u0010p\u001a\u00020NH\u0002J\b\u0010q\u001a\u00020NH\u0002J\u000e\u0010r\u001a\u00020N2\u0006\u0010O\u001a\u00020?J\u0010\u0010r\u001a\u00020N2\b\u0010s\u001a\u0004\u0018\u00010\u001aJ\b\u0010t\u001a\u00020NH\u0002J\u0010\u0010u\u001a\u00020N2\u0006\u0010v\u001a\u00020*H\u0002J\b\u0010w\u001a\u00020NH\u0002J\u0006\u0010x\u001a\u00020NJ\u0018\u0010y\u001a\u00020N2\u0006\u0010z\u001a\u00020=2\u0006\u0010{\u001a\u00020%H\u0002J\b\u0010|\u001a\u00020NH\u0002J\u0016\u0010}\u001a\u00020N2\u0006\u0010O\u001a\u00020?2\u0006\u0010~\u001a\u00020\rJ(\u0010\u007f\u001a\u00020\r2\b\u0010\u0080\u0001\u001a\u00030\u0081\u00012\f\u0010S\u001a\b\u0012\u0004\u0012\u00020?0T2\u0006\u0010~\u001a\u00020\rH\u0002JI\u0010\u0082\u0001\u001a\u00020L2\u001a\u0010\u0083\u0001\u001a\u0015\u0012\u0004\u0012\u00020K\u0012\u0004\u0012\u00020\u001a\u0012\u0004\u0012\u00020L0\u0084\u00012\u0006\u0010]\u001a\u00020K2\u0006\u0010s\u001a\u00020\u001a2\u0007\u0010\u0085\u0001\u001a\u00020\u001a2\t\u0010\u0086\u0001\u001a\u0004\u0018\u00010=H\u0002J\t\u0010\u0087\u0001\u001a\u00020\rH\u0002J\u000f\u0010\u0088\u0001\u001a\u00020\r2\u0006\u0010O\u001a\u00020?J\u000f\u0010\u0088\u0001\u001a\u00020\r2\u0006\u0010Y\u001a\u00020HJ\u0012\u0010\u0088\u0001\u001a\u00020\r2\u0007\u0010\u0089\u0001\u001a\u00020\u001aH\u0002J\u000f\u0010\u008a\u0001\u001a\u00020\r2\u0006\u0010]\u001a\u00020KJ\u000f\u0010\u008a\u0001\u001a\u00020\r2\u0006\u0010O\u001a\u00020?J\u0011\u0010\u008b\u0001\u001a\u00020\r2\u0006\u0010]\u001a\u00020KH\u0002J\u000f\u0010\u008b\u0001\u001a\u00020\r2\u0006\u0010O\u001a\u00020?J\u0011\u0010\u008c\u0001\u001a\u00020N2\u0006\u0010O\u001a\u00020?H\u0002J\u001a\u0010\u008d\u0001\u001a\u00020N2\u0006\u0010\u001c\u001a\u00020\u001d2\t\u0010\u008e\u0001\u001a\u0004\u0018\u00010\u000bJ\t\u0010\u008f\u0001\u001a\u00020\u000fH\u0002J\t\u0010\u0090\u0001\u001a\u00020\u0017H\u0002J\u0011\u0010\u0091\u0001\u001a\u0004\u0018\u00010\u001a2\u0006\u0010P\u001a\u00020%J\r\u0010\u0092\u0001\u001a\b\u0012\u0004\u0012\u00020H0GJ\u000f\u0010\u0093\u0001\u001a\u00020\r2\u0006\u0010]\u001a\u00020KJ\u000f\u0010\u0094\u0001\u001a\u00020\r2\u0006\u0010O\u001a\u00020?J\u001a\u0010\u0094\u0001\u001a\u00020\r2\u0006\u0010O\u001a\u00020?2\u0007\u0010\u0095\u0001\u001a\u00020\rH\u0002JC\u0010\u0096\u0001\u001a\u00020N2\u0007\u0010\u0097\u0001\u001a\u00020?2\u000e\u0010\u0098\u0001\u001a\t\u0012\u0005\u0012\u00030\u0099\u00010T2\u0007\u0010\u009a\u0001\u001a\u00020%2\r\u0010\u009b\u0001\u001a\b\u0012\u0004\u0012\u00020\u001a0T2\u0007\u0010\u009c\u0001\u001a\u00020\rH\u0002J\u0013\u0010\u009d\u0001\u001a\u00020N2\b\u0010v\u001a\u0004\u0018\u00010*H\u0002J\u0013\u0010\u009e\u0001\u001a\u00020N2\b\u0010v\u001a\u0004\u0018\u00010*H\u0002J\u0012\u0010\u009f\u0001\u001a\u00020N2\u0007\u0010 \u0001\u001a\u00020LH\u0016J\u0019\u0010¡\u0001\u001a\u00020N2\u0006\u0010{\u001a\u00020%2\u0006\u0010z\u001a\u00020=H\u0002J\t\u0010¢\u0001\u001a\u00020NH\u0002J\t\u0010£\u0001\u001a\u00020NH\u0002R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0016\u001a\u0004\u0018\u00010\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u001a0\u0019X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u001a0\u0019X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001c\u001a\u0004\u0018\u00010\u001dX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001e\u001a\u0004\u0018\u00010\u001fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010 \u001a\b\u0012\u0004\u0012\u00020\u001a0!X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020%X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010&\u001a\u00020%X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010'\u001a\u000e\u0012\u0004\u0012\u00020)\u0012\u0004\u0012\u00020*0(X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010+\u001a\b\u0012\u0004\u0012\u00020\u001a0\u0019X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010,\u001a\u000e\u0012\u0004\u0012\u00020)\u0012\u0004\u0012\u00020*0(X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010-\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010.\u001a\u00020%X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010/\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00100\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00101\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00102\u001a\u000203X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u00104\u001a\u0004\u0018\u000105X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u00106\u001a\b\u0012\u0002\b\u0003\u0018\u000107X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00108\u001a\u00020%X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u00109\u001a\u0004\u0018\u00010:X\u0082\u0004¢\u0006\u0002\n\u0000R \u0010;\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u001a\u0012\u0004\u0012\u00020=0<0!X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010>\u001a\u0004\u0018\u00010?X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010@\u001a\u000e\u0012\u0004\u0012\u00020\u001a\u0012\u0004\u0012\u00020=0AX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010B\u001a\b\u0012\u0004\u0012\u00020D0CX\u0082\u0004¢\u0006\u0002\n\u0000R\"\u0010E\u001a\u0016\u0012\u0004\u0012\u00020D\u0012\n\u0012\b\u0012\u0004\u0012\u00020H0G\u0018\u00010FX\u0082\u000e¢\u0006\u0002\n\u0000R \u0010I\u001a\u0014\u0012\u0004\u0012\u00020K\u0012\u0004\u0012\u00020\u001a\u0012\u0004\u0012\u00020L0JX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006¦\u0001"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarAppearance;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearable$OnWearableStatusChangeListener;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "inventory", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory;", "caps", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory;Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;)V", "agentBakedTextures", "Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntry;", "agentSizeKnown", "", "agentSizeVPHeadSize", "", "agentSizeVPHeelHeight", "agentSizeVPHeight", "agentSizeVPHipLength", "agentSizeVPLegLength", "agentSizeVPNeckLength", "agentSizeVPPlatformHeight", "agentVisualParams", "", "aisLinksConfirmed", "", "Ljava/util/UUID;", "aisLinksPending", "bakeProcess", "Lcom/lumiyaviewer/lumiya/slproto/baker/BakeProcess;", "bakingThread", "Ljava/lang/Thread;", "cofFolderUUID", "Ljava/util/concurrent/atomic/AtomicReference;", "cofReady", "cofRebakePending", "currentCofAppearanceVersion", "", "currentCofInventoryVersion", "currentOutfitFolder", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/orm/InventoryQuery;", "Lcom/lumiyaviewer/lumiya/orm/InventoryEntryList;", "detachIntentItems", "findCofFolder", "lastCofUpdateError", "lastCofUpdatedVersion", "legacyAppearanceReady", "multiLayerDone", "needUpdateAppearance", "needUpdateCOF", "Ljava/util/concurrent/atomic/AtomicBoolean;", "parcelInfo", "Lcom/lumiyaviewer/lumiya/slproto/SLParcelInfo;", "serverSideAppearanceUpdateTask", "Ljava/util/concurrent/Future;", "setAppearanceSerialNum", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "wantedAttachments", "", "", "wantedOutfitFolder", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "wornAttachments", "Lcom/google/common/collect/ImmutableMap;", "wornItemsRequestHandler", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "wornItemsResultHandler", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarAppearance$WornItem;", "wornWearables", "Lcom/google/common/collect/ImmutableTable;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableType;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearable;", "AttachInventoryItem", "", "entry", "attachmentPoint", "append", "ChangeOutfit", "list", "", "replaceAll", "outfitFolder", "DetachInventoryItem", "DetachItem", "wornItem", "localID", "DetachItemFromPoint", "ForceTakeItemOff", "wearableType", "ForceUpdateAppearance", "forceRebake", "ForceUpdateAppearance$app_debug", "HandleAgentWearablesUpdate", "agentWearablesUpdate", "Lcom/lumiyaviewer/lumiya/slproto/messages/AgentWearablesUpdate;", "HandleAvatarAppearance", "avatarAppearance", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAppearance;", "HandleCircuitReady", "HandleCloseCircuit", "OnMyAvatarCreated", "avatarInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectAvatarInfo;", "ProcessMultiLayer", "RequestServerRebake", "SendAgentIsNowWearing", "SendAgentWearablesRequest", "SendAvatarSetAppearance", "StartUpdatingAppearance", "TakeItemOff", "itemUUID", "UpdateCOFContents", "UpdateCurrentOutfitLink", "inventoryEntryList", "UpdateMultiLayer", "UpdateMyAttachments", "UpdateServerSideAppearance", "capability", "cofVersion", "UpdateWearableNames", "WearItem", "replaceBodyParts", "WearItemList", "inventoryDB", "Lcom/lumiyaviewer/lumiya/orm/InventoryDB;", "addWearable", "table", "Lcom/google/common/collect/Table;", "assetUUID", "inventoryName", "areWearablesReady", "canDetachItem", "attachmentUUID", "canTakeItemOff", "canWearItem", "ensureCofLink", "finishBaking", "textureEntry", "getAgentHeight", "getAppearanceParams", "getAttachmentUUID", "getWornItems", "hasWornWearable", "isItemWorn", "bodyPartsOnly", "onAISLinkResult", "folder", "specs", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory$AISLinkSpec;", "httpCode", "createdIds", "rebakeOnSuccess", "onCofFolderEntry", "onCurrentOutfitFolder", "onWearableStatusChanged", "wearable", "performServerSideAppearanceUpdate", "startBaking", "updateIfWearablesReady", "Companion", "WornItem", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLAvatarAppearance extends SLModule implements SLWearable.OnWearableStatusChangeListener {
    private static final int Param_agentSizeVPHeadSize = 682;
    private static final int Param_agentSizeVPHeelHeight = 198;
    private static final int Param_agentSizeVPHeight = 33;
    private static final int Param_agentSizeVPHipLength = 842;
    private static final int Param_agentSizeVPLegLength = 692;
    private static final int Param_agentSizeVPNeckLength = 756;
    private static final int Param_agentSizeVPPlatformHeight = 503;
    private SLTextureEntry agentBakedTextures;
    private boolean agentSizeKnown;
    private float agentSizeVPHeadSize;
    private float agentSizeVPHeelHeight;
    private float agentSizeVPHeight;
    private float agentSizeVPHipLength;
    private float agentSizeVPLegLength;
    private float agentSizeVPNeckLength;
    private float agentSizeVPPlatformHeight;
    private int[] agentVisualParams;
    private final Set<UUID> aisLinksConfirmed;
    private final Set<UUID> aisLinksPending;
    private volatile BakeProcess bakeProcess;
    private Thread bakingThread;
    private final SLCaps caps;
    private final AtomicReference<UUID> cofFolderUUID;
    private volatile boolean cofReady;
    private volatile boolean cofRebakePending;
    private volatile int currentCofAppearanceVersion;
    private volatile int currentCofInventoryVersion;
    private final SubscriptionData<InventoryQuery, InventoryEntryList> currentOutfitFolder;
    private final Set<UUID> detachIntentItems;
    private final Set<UUID> takeOffIntentItems;
    private volatile boolean circuitClosed;
    private volatile boolean cofRefetchRequested;
    private volatile boolean wantedOutfitFolderExplicit;
    private final SubscriptionData<InventoryQuery, InventoryEntryList> findCofFolder;
    private final SLInventory inventory;
    private volatile boolean lastCofUpdateError;
    private volatile int lastCofUpdatedVersion;
    private volatile boolean legacyAppearanceReady;
    private volatile boolean multiLayerDone;
    private volatile boolean needUpdateAppearance;
    private final AtomicBoolean needUpdateCOF;
    private final SLParcelInfo parcelInfo;
    private Future<?> serverSideAppearanceUpdateTask;
    private int setAppearanceSerialNum;
    private final UserManager userManager;
    private final AtomicReference<Map<UUID, String>> wantedAttachments;
    private SLInventoryEntry wantedOutfitFolder;
    private volatile ImmutableMap<UUID, String> wornAttachments;
    private final RequestHandler<SubscriptionSingleKey> wornItemsRequestHandler;
    private ResultHandler<SubscriptionSingleKey, ImmutableList<WornItem>> wornItemsResultHandler;
    private volatile ImmutableTable<SLWearableType, UUID, SLWearable> wornWearables;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLAvatarAppearance(SLAgentCircuit agentCircuit, SLInventory inventory, SLCaps caps) {
        super(agentCircuit);
        SubscriptionPool<SubscriptionSingleKey, ImmutableList<WornItem>> subscriptionPoolWornItems;
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        Intrinsics.checkNotNullParameter(inventory, "inventory");
        Intrinsics.checkNotNullParameter(caps, "caps");
        this.cofFolderUUID = new AtomicReference<>();
        Set<UUID> setSynchronizedSet = Collections.synchronizedSet(new HashSet());
        Intrinsics.checkNotNullExpressionValue(setSynchronizedSet, "synchronizedSet(...)");
        this.aisLinksPending = setSynchronizedSet;
        Set<UUID> setSynchronizedSet2 = Collections.synchronizedSet(new HashSet());
        Intrinsics.checkNotNullExpressionValue(setSynchronizedSet2, "synchronizedSet(...)");
        this.aisLinksConfirmed = setSynchronizedSet2;
        this.needUpdateCOF = new AtomicBoolean(false);
        this.setAppearanceSerialNum = 1;
        this.wantedAttachments = new AtomicReference<>(ImmutableMap.of());
        Set<UUID> setSynchronizedSet3 = Collections.synchronizedSet(new HashSet());
        Intrinsics.checkNotNullExpressionValue(setSynchronizedSet3, "synchronizedSet(...)");
        this.detachIntentItems = setSynchronizedSet3;
        this.takeOffIntentItems = Collections.synchronizedSet(new HashSet());
        ImmutableMap<UUID, String> immutableMapOf = ImmutableMap.of();
        Intrinsics.checkNotNullExpressionValue(immutableMapOf, "of(...)");
        this.wornAttachments = immutableMapOf;
        ImmutableTable<SLWearableType, UUID, SLWearable> immutableTableOf = ImmutableTable.of();
        Intrinsics.checkNotNullExpressionValue(immutableTableOf, "of(...)");
        this.wornWearables = immutableTableOf;
        this.wornItemsRequestHandler = new AsyncRequestHandler(agentCircuit, new SimpleRequestHandler<SubscriptionSingleKey>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance.1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(SubscriptionSingleKey key) {
                Intrinsics.checkNotNullParameter(key, "key");
                ResultHandler resultHandler = SLAvatarAppearance.this.wornItemsResultHandler;
                if (resultHandler != null) {
                    resultHandler.onResultData(key, SLAvatarAppearance.this.getWornItems());
                }
            }
        });
        this.caps = caps;
        this.inventory = inventory;
        SLGridConnection gridConnection = agentCircuit.getGridConnection();
        ResultHandler<SubscriptionSingleKey, ImmutableList<WornItem>> resultHandlerAttachRequestHandler = null;
        this.parcelInfo = gridConnection != null ? gridConnection.parcelInfo : null;
        this.userManager = UserManager.INSTANCE.getUserManager(agentCircuit.getAgentUUID());
        this.currentOutfitFolder = new SubscriptionData<>(agentCircuit, new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance$$ExternalSyntheticLambda1
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                SLAvatarAppearance._init_$lambda$0(SLAvatarAppearance.this, (InventoryEntryList) obj);
            }
        }, null, 4, null);
        this.findCofFolder = new SubscriptionData<>(agentCircuit, new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance$$ExternalSyntheticLambda2
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                SLAvatarAppearance._init_$lambda$1(SLAvatarAppearance.this, (InventoryEntryList) obj);
            }
        }, null, 4, null);
        UserManager userManager = this.userManager;
        if (userManager != null && (subscriptionPoolWornItems = userManager.wornItems()) != null) {
            resultHandlerAttachRequestHandler = subscriptionPoolWornItems.attachRequestHandler(this.wornItemsRequestHandler);
        }
        this.wornItemsResultHandler = resultHandlerAttachRequestHandler;
    }

    /* JADX INFO: compiled from: SLAvatarAppearance.kt */
    @Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\r\b\u0016\u0018\u00002\u00020\u0001B;\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u0012\b\u0010\b\u001a\u0004\u0018\u00010\t\u0012\u0006\u0010\n\u001a\u00020\u0005\u0012\u0006\u0010\u000b\u001a\u00020\f¢\u0006\u0002\u0010\rJ\u0006\u0010\u0014\u001a\u00020\u0005J\u0006\u0010\u0015\u001a\u00020\fJ\b\u0010\u0016\u001a\u0004\u0018\u00010\tJ\u0006\u0010\u0017\u001a\u00020\u0005J\b\u0010\u0018\u001a\u0004\u0018\u00010\u0003J\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007R\u000e\u0010\u000e\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u0004\u0018\u00010\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarAppearance$WornItem;", "", "wornOn", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableType;", "attachedTo", "", "itemID", "Ljava/util/UUID;", "name", "", "objectLocalID", "isTouchable", "", "(Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableType;ILjava/util/UUID;Ljava/lang/String;IZ)V", "attachedToValue", "isTouchableValue", "itemIDValue", "nameValue", "objectLocalIDValue", "wornOnValue", "getAttachedTo", "getIsTouchable", "getName", "getObjectLocalID", "getWornOn", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class WornItem {
        private final int attachedToValue;
        private final boolean isTouchableValue;
        private final UUID itemIDValue;
        private final String nameValue;
        private final int objectLocalIDValue;
        private final SLWearableType wornOnValue;

        public WornItem(SLWearableType wornOn, int attachedTo, UUID itemID, String name, int objectLocalID, boolean isTouchable) {
            this.wornOnValue = wornOn;
            this.attachedToValue = attachedTo;
            this.itemIDValue = itemID;
            this.nameValue = name;
            this.objectLocalIDValue = objectLocalID;
            this.isTouchableValue = isTouchable;
        }

        /* JADX INFO: renamed from: getAttachedTo, reason: from getter */
        public final int getAttachedToValue() {
            return this.attachedToValue;
        }

        /* JADX INFO: renamed from: getIsTouchable, reason: from getter */
        public final boolean getIsTouchableValue() {
            return this.isTouchableValue;
        }

        /* JADX INFO: renamed from: getName, reason: from getter */
        public final String getNameValue() {
            return this.nameValue;
        }

        /* JADX INFO: renamed from: getObjectLocalID, reason: from getter */
        public final int getObjectLocalIDValue() {
            return this.objectLocalIDValue;
        }

        /* JADX INFO: renamed from: getWornOn, reason: from getter */
        public final SLWearableType getWornOnValue() {
            return this.wornOnValue;
        }

        /* JADX INFO: renamed from: itemID, reason: from getter */
        public final UUID getItemIDValue() {
            return this.itemIDValue;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$0(SLAvatarAppearance this$0, InventoryEntryList data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onCurrentOutfitFolder(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$1(SLAvatarAppearance this$0, InventoryEntryList data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onCofFolderEntry(data);
    }

    private final void DetachItem(int localID) {
        Debug.Log("Outfits: detaching item " + localID);
        boolean detachedFromWanted = false;
        UUID intentItemID = null;
        Map<UUID, String> map = this.wantedAttachments.get();
        Intrinsics.checkNotNullExpressionValue(map, "get(...)");
        HashMap hashMap = new HashMap(map);
        SLParcelInfo sLParcelInfo = this.parcelInfo;
        SLObjectAvatarInfo agentAvatar = sLParcelInfo != null ? sLParcelInfo.getAgentAvatar() : null;
        if (agentAvatar != null) {
            try {
                Iterator<SLObjectInfo> it = agentAvatar.getTreeNode().iterator();
                while (it.hasNext() && !detachedFromWanted) {
                    SLObjectInfo next = it.next();
                    if (!next.getIsDead() && next.getLocalID() == localID) {
                        UUID attachedToUUID = next.getAttachedToUUID();
                        if (attachedToUUID == null) {
                            attachedToUUID = next.getId();
                        }
                        intentItemID = attachedToUUID;
                    }
                    if (next.getAttachedToUUID() != null && !next.getIsDead() && next.getLocalID() == localID) {
                        UUID objectID = next.getId();
                        if (objectID != null && hashMap.remove(objectID) != null) {
                            detachedFromWanted = true;
                        } else {
                            UUID attachedToUUID2 = next.getAttachedToUUID();
                            if (attachedToUUID2 != null && hashMap.remove(attachedToUUID2) != null) {
                                detachedFromWanted = true;
                            }
                        }
                    }
                }
            } catch (NoSuchElementException e) {
                Debug.Warning(e);
            }
        }
        if (detachedFromWanted) {
            this.wantedAttachments.set(ImmutableMap.copyOf((Map) hashMap));
        }
        if (intentItemID != null) {
            this.detachIntentItems.add(intentItemID);
        }
        ObjectDetach objectDetach = new ObjectDetach();
        objectDetach.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        objectDetach.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        ObjectDetach.ObjectData objectData = new ObjectDetach.ObjectData();
        objectData.ObjectLocalID = localID;
        objectDetach.ObjectData_Fields.add(objectData);
        objectDetach.setReliable(true);
        SendMessage(objectDetach);
        if (detachedFromWanted || intentItemID != null) {
            this.needUpdateCOF.set(true);
            UpdateCOFContents();
        }
    }

    public final void ForceUpdateAppearance$app_debug(boolean forceRebake) {
        this.needUpdateAppearance = true;
        if (this.caps.getCapability(SLCaps.SLCapability.UpdateAvatarAppearance) == null) {
            getEventBus().publish(new SLBakingProgressEvent(true, false, 0));
        } else if (forceRebake) {
            this.lastCofUpdatedVersion = 0;
            this.currentCofAppearanceVersion = 0;
            RequestServerRebake();
        }
        StartUpdatingAppearance();
    }

    private final void ProcessMultiLayer() {
        if (!this.multiLayerDone && this.cofReady && this.legacyAppearanceReady) {
            UpdateMultiLayer();
        }
    }

    private final void RequestServerRebake() {
        SLInventoryEntry folder;
        String capability = this.caps.getCapability(SLCaps.SLCapability.UpdateAvatarAppearance);
        InventoryEntryList data = this.currentOutfitFolder.getData();
        if (capability == null || data == null || (folder = data.getFolderField()) == null) {
            return;
        }
        this.currentCofInventoryVersion = folder.version;
        if ((this.currentCofInventoryVersion == this.lastCofUpdatedVersion || this.currentCofInventoryVersion == this.currentCofAppearanceVersion) && !this.lastCofUpdateError && !this.cofRebakePending) {
            return;
        }
        if (this.cofRebakePending) {
            Debug.Printf("AvatarAppearance: rebake after COF contents change, cofVersion %d", Integer.valueOf(this.currentCofInventoryVersion));
            this.cofRebakePending = false;
        }
        this.lastCofUpdatedVersion = this.currentCofInventoryVersion;
        this.lastCofUpdateError = false;
        UpdateServerSideAppearance(capability, folder.version);
    }

    /* JADX WARN: Multi-variable type inference failed */
    private final void SendAgentIsNowWearing() {
        AgentIsNowWearing agentIsNowWearing = new AgentIsNowWearing();
        agentIsNowWearing.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        agentIsNowWearing.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        for (SLWearableType wearableType : SLWearableType.INSTANCE.valuesCustom()) {
            ImmutableMap<UUID, SLWearable> immutableMapRow = this.wornWearables.row(wearableType);
            boolean needEmptyEntry = true;
            if (immutableMapRow != null) {
                UnmodifiableIterator it = ((ImmutableCollection) immutableMapRow.values()).iterator();
                while (it.hasNext()) {
                    SLWearable wearable = (SLWearable) it.next();
                    AgentIsNowWearing.WearableData wearableData = new AgentIsNowWearing.WearableData();
                    wearableData.ItemID = wearable.getItemID();
                    wearableData.WearableType = wearableType.getTypeCode();
                    agentIsNowWearing.WearableData_Fields.add(wearableData);
                    needEmptyEntry = false;
                }
            }
            if (needEmptyEntry) {
                AgentIsNowWearing.WearableData wearableData2 = new AgentIsNowWearing.WearableData();
                wearableData2.ItemID = new UUID(0L, 0L);
                wearableData2.WearableType = wearableType.getTypeCode();
                agentIsNowWearing.WearableData_Fields.add(wearableData2);
            }
        }
        Debug.Log("AvatarAppearance: Sending AgentIsNowWearing, " + agentIsNowWearing.WearableData_Fields.size() + " wearables.");
        agentIsNowWearing.setReliable(true);
        SendMessage(agentIsNowWearing);
        this.needUpdateCOF.set(true);
        UpdateCOFContents();
    }

    private final void SendAvatarSetAppearance() {
        UpdateCOFContents();
        if (this.caps.getCapability(SLCaps.SLCapability.UpdateAvatarAppearance) == null) {
            SLParcelInfo sLParcelInfo = this.parcelInfo;
            SLObjectAvatarInfo agentAvatar = sLParcelInfo != null ? sLParcelInfo.getAgentAvatar() : null;
            SLTextureEntry bakedTextures = this.agentBakedTextures;
            if (bakedTextures != null && agentAvatar != null) {
                agentAvatar.ApplyAvatarTextures(bakedTextures, true);
            }
            AgentSetAppearance agentSetAppearance = new AgentSetAppearance();
            agentSetAppearance.AgentData_Field.AgentID = getCircuitInfoField().agentID;
            agentSetAppearance.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
            agentSetAppearance.AgentData_Field.SerialNum = this.setAppearanceSerialNum;
            LLVector3 size = new LLVector3();
            size.setX(1.0f);
            size.setY(1.0f);
            size.setZ(1.0f);
            agentSetAppearance.AgentData_Field.Size = size;
            if (bakedTextures != null) {
                agentSetAppearance.ObjectData_Field.TextureEntry = bakedTextures.packByteArray();
            } else {
                agentSetAppearance.ObjectData_Field.TextureEntry = new byte[0];
            }
            int[] visualParams = getAppearanceParams();
            this.agentVisualParams = visualParams;
            if (agentAvatar != null) {
                agentAvatar.ApplyAvatarVisualParams(visualParams);
            }
            for (int paramValue : visualParams) {
                AgentSetAppearance.VisualParam visualParam = new AgentSetAppearance.VisualParam();
                visualParam.ParamValue = paramValue;
                agentSetAppearance.VisualParam_Fields.add(visualParam);
            }
            if (this.agentSizeKnown && areWearablesReady()) {
                size.setX(0.45f);
                size.setY(0.6f);
                size.setZ(getAgentHeight());
                Debug.Log("set agent height to " + size.getZ());
            }
            agentSetAppearance.setReliable(true);
            Debug.Log("AvatarAppearance: Sending agentSetAppearance: " + agentSetAppearance.VisualParam_Fields.size() + " params, hasTextures = " + (bakedTextures != null ? "yes" : "no"));
            SendMessage(agentSetAppearance);
            this.setAppearanceSerialNum++;
        }
    }

    private final void StartUpdatingAppearance() {
        updateIfWearablesReady();
    }

    private final void UpdateCOFContents() {
        if (this.circuitClosed) {
            return;
        }
        final SLInventoryEntry folder;
        Map<UUID, String> immutableMap;
        Collection destination$iv$iv;
        Iterator it;
        boolean hadChanges;
        SLInventoryEntry wantedFolder;
        int i;
        boolean z;
        boolean wearablesReady = areWearablesReady();
        Debug.Printf("Wearables ready %b, cofReady %b", Boolean.valueOf(wearablesReady), Boolean.valueOf(this.cofReady));
        if (wearablesReady && this.cofReady) {
            InventoryEntryList data = this.currentOutfitFolder.getData();
            if (data != null && (folder = data.getFolderField()) != null && CofLinkPolicy.cofDataUsable(folder.sessionID, getAgentCircuit().getCircuitInfo().sessionID, folder.fetchFailed) && this.needUpdateCOF.getAndSet(false)) {
                this.currentCofInventoryVersion = folder.version;
                LinkedList killList = new LinkedList();
                HashMap<UUID, SLWearable> addWearables = new HashMap<>();
                HashMap<UUID, String> addAttachments = new HashMap<>();
                HashSet wornItemIDs = new HashSet();
                UnmodifiableIterator<SLWearable> it2 = this.wornWearables.values().iterator();
                while (it2.hasNext()) {
                    SLWearable wearable = it2.next();
                    wornItemIDs.add(wearable.getItemID());
                    if (!wearable.getIsFailed()) {
                        addWearables.put(wearable.getItemID(), wearable);
                    }
                }
                SLAvatarAppearance $this$UpdateCOFContents_u24lambda_u243 = this;
                int i2 = 0;
                HashSet attachedNow = new HashSet();
                attachedNow.addAll($this$UpdateCOFContents_u24lambda_u243.wornAttachments.keySet());
                immutableMap = $this$UpdateCOFContents_u24lambda_u243.wantedAttachments.get();
                destination$iv$iv = new ArrayList();
                try {
                    SLParcelInfo sLParcelInfo = $this$UpdateCOFContents_u24lambda_u243.parcelInfo;
                    SLObjectAvatarInfo agentAvatar = sLParcelInfo != null ? sLParcelInfo.getAgentAvatar() : null;
                    if (agentAvatar != null) {
                        for (SLObjectInfo objectInfo : agentAvatar.getTreeNode()) {
                            UUID attachedItemID = objectInfo.getAttachedToUUID();
                            if (attachedItemID != null && !objectInfo.getIsDead()) {
                                attachedNow.add(attachedItemID);
                            }
                        }
                    }
                    it = new ArrayList(attachedNow).iterator();
                    while (true) {
                        boolean wearablesReady2 = wearablesReady;
                        if (!it.hasNext()) {
                            break;
                        }
                        Object element$iv$iv = it.next();
                        UUID itemID = (UUID) element$iv$iv;
                        if (immutableMap.containsKey(itemID)) {
                            i = i2;
                            z = false;
                        } else {
                            i = i2;
                            if ($this$UpdateCOFContents_u24lambda_u243.detachIntentItems.contains(itemID)) {
                                z = false;
                            } else {
                                z = true;
                            }
                        }
                        if (z) {
                            destination$iv$iv.add(element$iv$iv);
                        }
                        wearablesReady = wearablesReady2;
                        i2 = i;
                    }
                } catch (Exception e) {
                    Debug.Warning(e);
                }
                List<UUID> unbookkept = (List) destination$iv$iv;
                if (!unbookkept.isEmpty()) {
                    HashMap merged = new HashMap(immutableMap);
                    for (UUID itemID2 : unbookkept) {
                        String itemName = $this$UpdateCOFContents_u24lambda_u243.wornAttachments.get(itemID2);
                        if (itemName == null) {
                            itemName = "";
                        }
                        Intrinsics.checkNotNull(itemName);
                        merged.put(itemID2, itemName);
                        immutableMap = immutableMap;
                    }
                    ImmutableMap mergedImmutable = ImmutableMap.copyOf((Map) merged);
                    $this$UpdateCOFContents_u24lambda_u243.wantedAttachments.set(mergedImmutable);
                    immutableMap = mergedImmutable;
                }
                Intrinsics.checkNotNullExpressionValue(immutableMap, "run(...)");
                addAttachments.putAll(immutableMap);
                boolean outfitLinkMissing = true;
                for (SLInventoryEntry rawEntry : data) {
                    Intrinsics.checkNotNull(rawEntry);
                    if (rawEntry.assetType == SLAssetType.AT_LINK.getTypeCode()) {
                        if (rawEntry.invType == SLInventoryType.IT_WEARABLE.getTypeCode()) {
                            if (CofLinkPolicy.shouldKillWearableLink(rawEntry.assetUUID, this.takeOffIntentItems)) {
                                UUID uuid = rawEntry.uuid;
                                Intrinsics.checkNotNull(uuid);
                                killList.add(uuid);
                            }
                        } else if (CofLinkPolicy.isAttachmentInvType(rawEntry.invType)) {
                            if (CofLinkPolicy.shouldKillAttachmentLink(rawEntry.assetUUID, this.detachIntentItems)) {
                                UUID uuid3 = rawEntry.uuid;
                                Intrinsics.checkNotNull(uuid3);
                                killList.add(uuid3);
                            }
                        }
                        addWearables.remove(rawEntry.assetUUID);
                        addAttachments.remove(rawEntry.assetUUID);
                        TypeIntrinsics.asMutableCollection(this.aisLinksConfirmed).remove(rawEntry.assetUUID);
                    } else if (rawEntry.assetType == SLAssetType.AT_LINK_FOLDER.getTypeCode() && (wantedFolder = this.wantedOutfitFolder) != null) {
                        if (Intrinsics.areEqual(wantedFolder.uuid, rawEntry.assetUUID)) {
                            outfitLinkMissing = false;
                            TypeIntrinsics.asMutableCollection(this.aisLinksConfirmed).remove(rawEntry.assetUUID);
                        } else if (this.wantedOutfitFolderExplicit) {
                            UUID uuid4 = rawEntry.uuid;
                            Intrinsics.checkNotNull(uuid4);
                            killList.add(uuid4);
                        }
                    }
                }
                addWearables.keySet().removeAll(this.aisLinksPending);
                addWearables.keySet().removeAll(this.aisLinksConfirmed);
                addAttachments.keySet().removeAll(this.aisLinksPending);
                addAttachments.keySet().removeAll(this.aisLinksConfirmed);
                addAttachments.keySet().removeAll(this.detachIntentItems);
                addWearables.keySet().removeAll(this.takeOffIntentItems);
                SLInventoryEntry pendingWantedFolder = this.wantedOutfitFolder;
                if (outfitLinkMissing && pendingWantedFolder != null && (CollectionsKt.contains(this.aisLinksPending, pendingWantedFolder.uuid) || CollectionsKt.contains(this.aisLinksConfirmed, pendingWantedFolder.uuid))) {
                    outfitLinkMissing = false;
                }
                Debug.Printf("Update COF: addWearablesList %d, killList %d", Integer.valueOf(addWearables.size()), Integer.valueOf(killList.size()));
                if (killList.isEmpty()) {
                    hadChanges = false;
                } else {
                    this.inventory.DeleteMultiInventoryItemRaw(folder, killList);
                    hadChanges = true;
                }
                final ArrayList<SLInventory.AISLinkSpec> linkSpecs = new ArrayList();
                for (SLWearable wearable2 : addWearables.values()) {
                    Debug.Printf("Update COF: adding %s, name = '%s'", wearable2.getItemID(), wearable2.getName());
                    UUID itemID3 = wearable2.getItemID();
                    Intrinsics.checkNotNull(itemID3);
                    linkSpecs.add(new SLInventory.AISLinkSpec(itemID3, SLInventoryType.IT_WEARABLE.getTypeCode(), SLAssetType.AT_LINK.getTypeCode(), wearable2.getName(), ""));
                }
                for (Map.Entry entry : addAttachments.entrySet()) {
                    UUID itemUUID = (UUID) entry.getKey();
                    String itemName2 = (String) entry.getValue();
                    Debug.Printf("Update COF: adding attachment %s, name = '%s'", itemUUID, itemName2);
                    Intrinsics.checkNotNull(itemUUID);
                    linkSpecs.add(new SLInventory.AISLinkSpec(itemUUID, SLInventoryType.IT_OBJECT.getTypeCode(), SLAssetType.AT_LINK.getTypeCode(), itemName2, ""));
                }
                SLInventoryEntry wantedFolder2 = this.wantedOutfitFolder;
                if (outfitLinkMissing && wantedFolder2 != null) {
                    Debug.Printf("Update COF: adding outfit link for outfit folder %s", wantedFolder2.uuid);
                    UUID uuid5 = wantedFolder2.uuid;
                    Intrinsics.checkNotNull(uuid5);
                    linkSpecs.add(new SLInventory.AISLinkSpec(uuid5, SLInventoryType.IT_CATEGORY.getTypeCode(), SLAssetType.AT_LINK_FOLDER.getTypeCode(), wantedFolder2.name, ""));
                }
                if (!linkSpecs.isEmpty()) {
                    if (this.inventory.hasAISInventoryCap()) {
                        Iterator it3 = linkSpecs.iterator();
                        while (it3.hasNext()) {
                            this.aisLinksPending.add(((SLInventory.AISLinkSpec) it3.next()).getLinkedId());
                        }
                        this.inventory.CreateLinksAIS(folder, linkSpecs, new Function2<Integer, List<? extends UUID>, Unit>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance.UpdateCOFContents.1

                            @Override // kotlin.jvm.functions.Function2
                            public /* bridge */ /* synthetic */ Unit invoke(Integer num, List<? extends UUID> list) {
                                invoke(num.intValue(), (List<UUID>) list);
                                return Unit.INSTANCE;
                            }

                            public final void invoke(int httpCode, List<UUID> createdIds) {
                                Intrinsics.checkNotNullParameter(createdIds, "createdIds");
                                SLAvatarAppearance.this.onAISLinkResult(folder, linkSpecs, httpCode, createdIds, true);
                            }
                        });
                    } else {
                        for (SLInventory.AISLinkSpec spec : linkSpecs) {
                            this.inventory.LinkInventoryItem(folder, spec.getLinkedId(), spec.getInvType(), spec.getAssetType(), spec.getName(), spec.getDescription());
                        }
                        hadChanges = true;
                    }
                }
                Debug.Printf("Update COF: COF updated (had changes: %b).", Boolean.valueOf(hadChanges));
                if (hadChanges) {
                    this.cofRebakePending = true;
                    UserManager manager = this.userManager;
                    if (manager != null) {
                        InventoryManager inventoryManager = manager.getInventoryManager();
                        UUID uuid6 = folder.uuid;
                        Intrinsics.checkNotNull(uuid6);
                        inventoryManager.requestFolderUpdate(uuid6);
                    }
                }
                RequestServerRebake();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onAISLinkResult(SLInventoryEntry folder, List<SLInventory.AISLinkSpec> specs, int httpCode, List<UUID> createdIds, boolean rebakeOnSuccess) {
        for (SLInventory.AISLinkSpec spec : specs) {
            this.aisLinksPending.remove(spec.getLinkedId());
        }
        boolean z = false;
        if (200 <= httpCode && httpCode < 300) {
            z = true;
        }
        if (z && !createdIds.isEmpty()) {
            for (SLInventory.AISLinkSpec spec2 : specs) {
                this.aisLinksConfirmed.add(spec2.getLinkedId());
            }
            Debug.Printf("Update COF: AIS3 link creation confirmed (code %d, %d created).", Integer.valueOf(httpCode), Integer.valueOf(createdIds.size()));
            if (createdIds.size() < specs.size()) {
                this.needUpdateCOF.set(true);
            }
            UserManager manager = this.userManager;
            if (manager != null) {
                InventoryManager inventoryManager = manager.getInventoryManager();
                UUID uuid = folder.uuid;
                Intrinsics.checkNotNull(uuid);
                inventoryManager.requestFolderUpdate(uuid);
            }
            if (rebakeOnSuccess) {
                this.cofRebakePending = true;
                RequestServerRebake();
                return;
            }
            return;
        }
        Debug.Printf("Update COF: AIS3 link creation not confirmed (code %d); needUpdateCOF stays armed for a later pass.", Integer.valueOf(httpCode));
        this.needUpdateCOF.set(true);
    }

    private final void UpdateCurrentOutfitLink(InventoryEntryList inventoryEntryList) {
        InventoryManager inventoryManager;
        for (SLInventoryEntry rawEntry : inventoryEntryList) {
            Intrinsics.checkNotNull(rawEntry);
            if (rawEntry.assetType == SLAssetType.AT_LINK_FOLDER.getTypeCode()) {
                UserManager userManager = this.userManager;
                Intrinsics.checkNotNull(userManager);
                userManager.wornOutfitLink().setData(SubscriptionSingleKey.Value, rawEntry.assetUUID);
                if (!this.wantedOutfitFolderExplicit) {
                    UserManager userManager2 = this.userManager;
                    InventoryDB database = (userManager2 == null || (inventoryManager = userManager2.getInventoryManager()) == null) ? null : inventoryManager.getDatabase();
                    UUID outfitFolderUUID = rawEntry.assetUUID;
                    if (database != null && outfitFolderUUID != null) {
                        SLInventoryEntry found = database.findEntry(outfitFolderUUID);
                        if (found != null) {
                            this.wantedOutfitFolder = found;
                        }
                    }
                }
                return;
            }
        }
    }

    private final synchronized void UpdateMultiLayer() {
        RezMultipleAttachmentsFromInv rezMultipleAttachmentsFromInv;
        InventoryManager inventoryManager;
        Debug.Printf("AvatarAppearance: MultiLayer: Updating multi layer appearance.", new Object[0]);
        InventoryEntryList data = this.currentOutfitFolder.getData();
        UserManager manager = this.userManager;
        InventoryDB database = (manager == null || (inventoryManager = manager.getInventoryManager()) == null) ? null : inventoryManager.getDatabase();
        if (data == null || database == null || this.circuitClosed) {
            return;
        }
        if (data != null && database != null) {
            LinkedList wearableEntries = new LinkedList();
            LinkedList<SLInventoryEntry> attachmentEntries = new LinkedList();
            for (SLInventoryEntry rawEntry : data) {
                Intrinsics.checkNotNull(rawEntry);
                if (rawEntry.invType == SLInventoryType.IT_WEARABLE.getTypeCode()) {
                    wearableEntries.add(rawEntry);
                } else if (rawEntry.assetType == SLAssetType.AT_OBJECT.getTypeCode() || (rawEntry.isLink() && CofLinkPolicy.isAttachmentInvType(rawEntry.invType))) {
                    attachmentEntries.add(rawEntry);
                }
            }
            if (WearItemList(database, wearableEntries, false)) {
                Debug.Printf("AvatarAppearance: MultiLayer: had some extra layers.", new Object[0]);
                SendAgentIsNowWearing();
                StartUpdatingAppearance();
            } else {
                Debug.Printf("AvatarAppearance: MultiLayer: no extra layers.", new Object[0]);
            }
            if (attachmentEntries.size() != 0) {
                Debug.Printf("AvatarAppearance: Re-attaching %d attachments from COF.", Integer.valueOf(attachmentEntries.size()));
                HashMap attachedNames = new HashMap();
                for (Map.Entry<UUID, String> prior : this.wantedAttachments.get().entrySet()) {
                    if (!this.detachIntentItems.contains(prior.getKey())) {
                        attachedNames.put(prior.getKey(), prior.getValue());
                    }
                }
                ArrayList<SLInventoryEntry> resolvedEntries = new ArrayList();
                ArrayList<SLInventoryEntry> resolvedLinks = new ArrayList();
                for (SLInventoryEntry entry : attachmentEntries) {
                    UUID linkedID = entry.isLink() ? entry.assetUUID : entry.uuid;
                    if (linkedID != null && this.detachIntentItems.contains(linkedID)) {
                        continue;
                    }
                    SLInventoryEntry resolved = database.resolveLink(entry);
                    if (resolved == null && entry.isLink() && entry.assetUUID != null) {
                        String str = entry.name;
                        attachedNames.put(entry.assetUUID, str == null ? "" : str);
                    }
                    if (resolved != null) {
                        resolvedEntries.add(resolved);
                        resolvedLinks.add(entry);
                        String str2 = entry.name;
                        attachedNames.put(resolved.uuid, str2 == null ? "" : str2);
                    }
                }
                UUID compoundMsgID = UUID.randomUUID();
                Intrinsics.checkNotNullExpressionValue(compoundMsgID, "randomUUID(...)");
                RezMultipleAttachmentsFromInv rezMultipleAttachmentsFromInv2 = null;
                for (int resolvedIndex = 0; resolvedIndex < resolvedEntries.size(); resolvedIndex++) {
                    SLInventoryEntry entry = resolvedLinks.get(resolvedIndex);
                    SLInventoryEntry resolveLink = resolvedEntries.get(resolvedIndex);
                    if (resolveLink == null && entry.isLink() && entry.assetUUID != null) {
                        UUID uuid = entry.assetUUID;
                        Intrinsics.checkNotNull(uuid);
                        String str = entry.name;
                        if (str == null) {
                            str = "";
                        }
                        attachedNames.put(uuid, str);
                    }
                    if (resolveLink != null) {
                        if (rezMultipleAttachmentsFromInv2 != null) {
                            rezMultipleAttachmentsFromInv = rezMultipleAttachmentsFromInv2;
                        } else {
                            RezMultipleAttachmentsFromInv newMessage = new RezMultipleAttachmentsFromInv();
                            newMessage.AgentData_Field.AgentID = getCircuitInfoField().agentID;
                            newMessage.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
                            newMessage.HeaderData_Field.CompoundMsgID = compoundMsgID;
                            newMessage.HeaderData_Field.TotalObjects = resolvedEntries.size();
                            newMessage.HeaderData_Field.FirstDetachAll = false;
                            rezMultipleAttachmentsFromInv = newMessage;
                            rezMultipleAttachmentsFromInv2 = newMessage;
                        }
                        RezMultipleAttachmentsFromInv message = rezMultipleAttachmentsFromInv2;
                        RezMultipleAttachmentsFromInv.ObjectData objectData = new RezMultipleAttachmentsFromInv.ObjectData();
                        InventoryEntryList data2 = data;
                        Debug.Printf("Re-attaching attachment: entry %s (%s)", resolveLink.uuid, entry.name);
                        UUID uuid2 = resolveLink.uuid;
                        Intrinsics.checkNotNull(uuid2);
                        String str2 = entry.name;
                        Intrinsics.checkNotNull(str2);
                        attachedNames.put(uuid2, str2);
                        objectData.ItemID = resolveLink.uuid;
                        objectData.OwnerID = resolveLink.ownerUUID;
                        objectData.AttachmentPt = 128;
                        objectData.ItemFlags = resolveLink.flags;
                        objectData.GroupMask = resolveLink.groupMask;
                        objectData.EveryoneMask = resolveLink.everyoneMask;
                        objectData.NextOwnerMask = resolveLink.nextOwnerMask;
                        objectData.Name = SLMessage.INSTANCE.stringToVariableOEM(entry.name);
                        objectData.Description = SLMessage.INSTANCE.stringToVariableOEM(entry.description);
                        message.ObjectData_Fields.add(objectData);
                        if (message.ObjectData_Fields.size() < 4) {
                            rezMultipleAttachmentsFromInv2 = rezMultipleAttachmentsFromInv;
                            data = data2;
                        } else {
                            message.setReliable(true);
                            SendMessage(message);
                            rezMultipleAttachmentsFromInv2 = null;
                            data = data2;
                        }
                    }
                }
                this.wantedAttachments.set(ImmutableMap.copyOf((Map) attachedNames));
                RezMultipleAttachmentsFromInv pendingMessage = rezMultipleAttachmentsFromInv2;
                if (pendingMessage != null) {
                    pendingMessage.setReliable(true);
                    SendMessage(pendingMessage);
                }
            } else {
                Debug.Printf("AvatarAppearance: No attachments in COF.", new Object[0]);
            }
        }
        this.multiLayerDone = true;
    }

    private final synchronized void UpdateServerSideAppearance(final String capability, final int cofVersion) {
        Debug.Printf("AvatarAppearance: capURL '%s', cofVersion %d", capability, Integer.valueOf(cofVersion));
        Future<?> future = this.serverSideAppearanceUpdateTask;
        if (future != null) {
            future.cancel(true);
        }
        this.serverSideAppearanceUpdateTask = GenericHTTPExecutor.INSTANCE.getInstance().submit(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                SLAvatarAppearance.UpdateServerSideAppearance$lambda$5(SLAvatarAppearance.this, cofVersion, capability);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void UpdateServerSideAppearance$lambda$5(SLAvatarAppearance this$0, int $cofVersion, String capability) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(capability, "$capability");
        this$0.performServerSideAppearanceUpdate($cofVersion, capability);
    }

    /* BUILD 9.141: Firestorm parity for the server
     * bake reply (llappearancemgr.cpp
     * serverAppearanceUpdateCoro). The pre-9.141
     * code sent the cached COF folder version --
     * stale right after an AIS link create/delete
     * for a worn skin/tattoo layer -- and swallowed
     * the sim's error reply (logged it, cleared
     * lastCofUpdateError, returned), so no rebake
     * was ever requested for the new layer set and
     * the old bake stayed on the avatar. Now: an
     * error carrying "expected" retries with that
     * cof_version (bounded, backoff, exactly
     * Firestorm's shape); a bare error leaves
     * lastCofUpdateError armed so
     * RequestServerRebake's guard allows a later
     * re-request; success only on a non-error
     * reply. Transport exceptions keep the old
     * bounded retry. */
    private final void performServerSideAppearanceUpdate(int cofVersion, String capability) {
        LLSDXMLRequest request = new LLSDXMLRequest();
        int sentVersion = cofVersion;
        int expectedRetries = 0;
        int retries = 3;
        while (retries > 0) {
            try {
                LLSDMap requestBody = new LLSDMap(new LLSDMap.LLSDMapEntry("cof_version", new LLSDInt(sentVersion)));
                com.lumiyaviewer.lumiya.render.Perf9141.rebakeRequests9141++;
                com.lumiyaviewer.lumiya.render.Perf9141.lastSentCof9141 = sentVersion;
                LLSDNode result = request.PerformRequest(capability, requestBody);
                boolean hasError = result.keyExists("error");
                if (com.lumiyaviewer.lumiya.render.Perf9141.replyIsSuccess9141(hasError)) {
                    Debug.Printf("AvatarAppearance: server-side update ok.", new Object[0]);
                    com.lumiyaviewer.lumiya.render.Perf9141.rebakeOk9141++;
                    this.lastCofUpdateError = false;
                    return;
                }
                LLSDNode errorNode = result.byKey("error");
                if (errorNode.isString()) {
                    Debug.Printf("AvatarAppearance: server-side error: %s", errorNode.asString());
                }
                com.lumiyaviewer.lumiya.render.Perf9141.rebakeError9141++;
                boolean hasExpected = result.keyExists("expected")
                        && result.byKey("expected").isInt();
                int expected = hasExpected
                        ? result.byKey("expected").asInt() : -1;
                if (hasExpected) {
                    com.lumiyaviewer.lumiya.render.Perf9141.lastExpectedCof9141 = expected;
                }
                int retryVersion = com.lumiyaviewer.lumiya.render.Perf9141
                        .retryVersion9141(hasError, hasExpected,
                                expected, sentVersion,
                                expectedRetries);
                if (retryVersion < 0) {
                    /* Bare error / budget spent: stay
                     * armed so a later pass re-requests
                     * instead of the guard refusing. */
                    this.lastCofUpdateError = true;
                    return;
                }
                expectedRetries++;
                com.lumiyaviewer.lumiya.render.Perf9141.rebakeExpectedRetry9141++;
                Debug.Printf("AvatarAppearance: rebake retry with expected cof_version %d (sent %d)", Integer.valueOf(retryVersion), Integer.valueOf(sentVersion));
                sentVersion = retryVersion;
                this.currentCofInventoryVersion = retryVersion;
                this.lastCofUpdatedVersion = retryVersion;
                try {
                    Thread.sleep(500L * expectedRetries);
                } catch (InterruptedException e2) {
                    return;
                }
            } catch (Exception e) {
                Debug.Printf("AvatarAppearance: server-side update error: [exception %s]", e.toString());
                this.lastCofUpdateError = true;
                int remaining = retries - 1;
                try {
                    Thread.sleep(1000L);
                    retries = remaining;
                } catch (InterruptedException e2) {
                    return;
                }
            }
        }
    }

    private final void UpdateWearableNames() {
        UserManager manager;
        InventoryManager inventoryManager;
        InventoryDB database;
        SLInventoryEntry resolveLink;
        SLWearableType wearableType;
        SLWearable wearable;
        InventoryEntryList data = this.currentOutfitFolder.getData();
        if (data == null || (manager = this.userManager) == null || (inventoryManager = manager.getInventoryManager()) == null || (database = inventoryManager.getDatabase()) == null) {
            return;
        }
        for (SLInventoryEntry rawEntry : data) {
            Intrinsics.checkNotNull(rawEntry);
            if (!rawEntry.isFolderOrFolderLink() && (resolveLink = database.resolveLink(rawEntry)) != null && resolveLink.invType == SLInventoryType.IT_WEARABLE.getTypeCode() && (wearableType = SLWearableType.INSTANCE.getByCode(resolveLink.flags & 255)) != null && (wearable = (SLWearable) this.wornWearables.get(wearableType, resolveLink.assetUUID)) != null) {
                String str = resolveLink.name;
                Intrinsics.checkNotNull(str);
                wearable.setInventoryName(str);
            }
        }
    }

    private final boolean WearItemList(InventoryDB inventoryDB, List<? extends SLInventoryEntry> list, boolean replaceBodyParts) {
        SLWearableType wearableType;
        boolean canWear;
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        RLVController rlvController = modules.getRlvController();
        HashBasedTable<SLWearableType, UUID, SLWearable> create = HashBasedTable.create(this.wornWearables);
        Iterator<? extends SLInventoryEntry> it = list.iterator();
        boolean hadChanges = false;
        while (it.hasNext()) {
            SLInventoryEntry listEntry = it.next();
            SLInventoryEntry resolveLink = inventoryDB.resolveLink(listEntry);
            if (resolveLink != null && resolveLink.uuid != null && this.takeOffIntentItems.contains(resolveLink.uuid)) {
                continue;
            }
            if (resolveLink != null && (wearableType = SLWearableType.INSTANCE.getByCode(resolveLink.flags & 255)) != null) {
                boolean isBodyPart = !replaceBodyParts ? wearableType.isBodyPart() : true;
                if (!rlvController.canWearItem(wearableType)) {
                    canWear = false;
                } else {
                    if (isBodyPart && !rlvController.canTakeItemOff(wearableType)) {
                        boolean hasOtherWearable = false;
                        for (UUID existingUUID : create.row(wearableType).keySet()) {
                            if (!Intrinsics.areEqual(existingUUID, resolveLink.assetUUID)) {
                                hasOtherWearable = true;
                            }
                        }
                        if (hasOtherWearable) {
                        }
                    }
                    canWear = true;
                }
                if (canWear && !create.contains(wearableType, resolveLink.assetUUID)) {
                    if (isBodyPart) {
                        HashSet<UUID> toRemove = new HashSet(create.row(wearableType).keySet());
                        TypeIntrinsics.asMutableCollection(toRemove).remove(resolveLink.assetUUID);
                        for (UUID removeUUID : toRemove) {
                            SLWearable removed = (SLWearable) create.remove(wearableType, removeUUID);
                            if (removed != null) {
                                if (removed.getItemID() != null) {
                                    this.takeOffIntentItems.add(removed.getItemID());
                                }
                                removed.dispose();
                            }
                        }
                    }
                    Intrinsics.checkNotNull(create);
                    UUID uuid = resolveLink.uuid;
                    Intrinsics.checkNotNull(uuid);
                    UUID uuid2 = resolveLink.assetUUID;
                    Intrinsics.checkNotNull(uuid2);
                    addWearable(create, wearableType, uuid, uuid2, resolveLink.name);
                    hadChanges = true;
                }
            }
        }
        if (hadChanges) {
            ImmutableTable<SLWearableType, UUID, SLWearable> immutableTableCopyOf = ImmutableTable.copyOf(create);
            Intrinsics.checkNotNullExpressionValue(immutableTableCopyOf, "copyOf(...)");
            this.wornWearables = immutableTableCopyOf;
            publishOwnPhysicsParams();
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            userManager.getWornWearablesPool().setData(SubscriptionSingleKey.Value, this.wornWearables);
            UserManager userManager2 = this.userManager;
            Intrinsics.checkNotNull(userManager2);
            userManager2.wornItems().requestUpdate(SubscriptionSingleKey.Value);
        }
        return hadChanges;
    }

    private final SLWearable addWearable(Table<SLWearableType, UUID, SLWearable> table, SLWearableType wearableType, UUID itemUUID, UUID assetUUID, String inventoryName) {
        UserManager userManager = this.userManager;
        Intrinsics.checkNotNull(userManager);
        SLWearable wearable = new SLWearable(userManager, getAgentCircuit(), itemUUID, assetUUID, wearableType, this);
        if (inventoryName != null) {
            wearable.setInventoryName(inventoryName);
        }
        table.put(wearableType, assetUUID, wearable);
        return wearable;
    }

    /* JADX WARN: Multi-variable type inference failed */
    private final boolean areWearablesReady() {
        boolean hasNotDownloaded = false;
        boolean hasCriticalMissing = false;
        for (SLWearableType wearableType : SLWearableType.INSTANCE.valuesCustom()) {
            boolean isCritical = wearableType.getIsCritical();
            ImmutableMap<UUID, SLWearable> immutableMapRow = this.wornWearables.row(wearableType);
            boolean hasValid = false;
            if (immutableMapRow != null) {
                UnmodifiableIterator it = ((ImmutableCollection) immutableMapRow.values()).iterator();
                while (it.hasNext()) {
                    SLWearable wearable = (SLWearable) it.next();
                    if (wearable.getIsValid()) {
                        hasValid = true;
                    } else if (!wearable.getIsFailed()) {
                        hasNotDownloaded = true;
                    }
                }
            }
            if (isCritical && !hasValid) {
                Debug.Printf("missing wearables on critical layer %s (worn: %d entries)", wearableType, Integer.valueOf(immutableMapRow != null ? immutableMapRow.size() : 0));
                hasCriticalMissing = true;
            }
        }
        Debug.Printf("hasNotDownloaded %b, hasCriticalMissing %b", Boolean.valueOf(hasNotDownloaded), Boolean.valueOf(hasCriticalMissing));
        if (hasNotDownloaded) {
            return false;
        }
        return !hasCriticalMissing;
    }

    /* BUILD 9.201: returns TRUE/FALSE when the worn
     * object is resolved in the avatar tree, null
     * when it is not (stale tree / no avatar yet).
     * Callers that know the item is worn must fail
     * closed on null via canDetachUnknown9201 --
     * the old fail-open here is why inventory could
     * remove RLV-locked items the 3D panel refused. */
    private final Boolean canDetachResolved9201(
            UUID attachmentUUID) {
        SLObjectAvatarInfo agentAvatar;
        SLParcelInfo info = this.parcelInfo;
        if (info == null
                || (agentAvatar = info.getAgentAvatar())
                        == null) {
            return null;
        }
        try {
            boolean found = false;
            for (SLObjectInfo objectInfo
                    : agentAvatar.getTreeNode()) {
                if (objectInfo.getAttachedToUUID() != null
                        && !objectInfo.getIsDead()
                        && Intrinsics.areEqual(
                                objectInfo
                                        .getAttachedToUUID(),
                                attachmentUUID)) {
                    found = true;
                    SLModules modules =
                            getAgentCircuit().getModules();
                    Intrinsics.checkNotNull(modules);
                    if (!modules.getRlvController()
                            .canDetachItem(
                                    objectInfo
                                            .getAttachmentID(),
                                    objectInfo.getId())) {
                        return Boolean.FALSE;
                    }
                }
            }
            return found ? Boolean.TRUE : null;
        } catch (NoSuchElementException e) {
            Debug.Warning(e);
            return null;
        }
    }

    private final boolean canDetachItem(UUID attachmentUUID) {
        Boolean resolved =
                canDetachResolved9201(attachmentUUID);
        if (resolved != null) {
            return resolved.booleanValue();
        }
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        return modules.getRlvController()
                .canDetachUnknown9201();
    }

    private final boolean canWearItem(SLWearableType wearableType) {
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        return modules.getRlvController().canWearItem(wearableType);
    }

    private final float getAgentHeight() {
        return (this.agentSizeVPLegLength * 0.1918f) + 1.706f + (this.agentSizeVPHipLength * 0.0375f) + (this.agentSizeVPHeight * 0.12022f) + (this.agentSizeVPHeadSize * 0.01117f) + (this.agentSizeVPNeckLength * 0.038f) + (this.agentSizeVPHeelHeight * 0.08f) + (this.agentSizeVPPlatformHeight * 0.07f);
    }

    private final int[] getAppearanceParams() {
        int[] result = new int[218];
        for (int i = 0; i < 218; i++) {
            result[i] = 0;
            SLAvatarParams.ParamSet paramSet = SLAvatarParams.paramDefs[i];
            if (paramSet != null && paramSet.params.size() > 0) {
                SLAvatarParams.AvatarParam avatarParam = paramSet.params.get(0);
                Intrinsics.checkNotNullExpressionValue(avatarParam, "get(...)");
                SLAvatarParams.AvatarParam avatarParam2 = avatarParam;
                int round = Math.round(((avatarParam2.defValue - avatarParam2.minValue) * 255.0f) / (avatarParam2.maxValue - avatarParam2.minValue));
                if (round < 0) {
                    round = 0;
                } else if (round > 255) {
                    round = 255;
                }
                result[i] = round;
            }
        }
        /* BUILD 9.99: own shape Hover (param 11001,
         * appearanceIndex -1, dropped from the 218 like
         * the physics params) -- captured for the local
         * compose; Firestorm reads the same wearable
         * weight for self. */
        float shapeHoverWeight = 0.0f;
        UnmodifiableIterator<SLWearable> it = this.wornWearables.values().iterator();
        while (it.hasNext()) {
            SLWearable wearable = it.next();
            SLWearableData wearableData = wearable.getWearableData();
            UnmodifiableIterator<SLWearableData.WearableParam> it2 = wearableData.params.iterator();
            while (it2.hasNext()) {
                SLWearableData.WearableParam wearableParam = it2.next();
                if (wearableParam.paramIndex
                        == HoverHeight.SHAPE_HOVER_PARAM_ID) {
                    shapeHoverWeight = wearableParam.paramValue;
                }
                SLAvatarParams.ParamSet paramSet2 = SLAvatarParams.paramByIDs.get(Integer.valueOf(wearableParam.paramIndex));
                if (paramSet2 != null && paramSet2.params.size() > 0 && paramSet2.appearanceIndex >= 0) {
                    SLAvatarParams.AvatarParam avatarParam3 = paramSet2.params.get(0);
                    Intrinsics.checkNotNullExpressionValue(avatarParam3, "get(...)");
                    SLAvatarParams.AvatarParam avatarParam4 = avatarParam3;
                    int round2 = Math.round(((wearableParam.paramValue - avatarParam4.minValue) * 255.0f) / (avatarParam4.maxValue - avatarParam4.minValue));
                    if (round2 < 0) {
                        round2 = 0;
                    } else if (round2 > 255) {
                        round2 = 255;
                    }
                    result[paramSet2.appearanceIndex] = round2;
                    switch (paramSet2.id) {
                        case 33:
                            this.agentSizeVPHeight = wearableParam.paramValue;
                            break;
                        case Param_agentSizeVPHeelHeight /* 198 */:
                            this.agentSizeVPHeelHeight = wearableParam.paramValue;
                            break;
                        case 503:
                            this.agentSizeVPPlatformHeight = wearableParam.paramValue;
                            break;
                        case Param_agentSizeVPHeadSize /* 682 */:
                            this.agentSizeVPHeadSize = wearableParam.paramValue;
                            break;
                        case Param_agentSizeVPLegLength /* 692 */:
                            this.agentSizeVPLegLength = wearableParam.paramValue;
                            break;
                        case Param_agentSizeVPNeckLength /* 756 */:
                            this.agentSizeVPNeckLength = wearableParam.paramValue;
                            break;
                        case Param_agentSizeVPHipLength /* 842 */:
                            this.agentSizeVPHipLength = wearableParam.paramValue;
                            break;
                    }
                }
            }
        }
        this.agentSizeKnown = true;
        HoverHeight.setShapeHover(
                getCircuitInfoField().agentID,
                shapeHoverWeight);
        return result;
    }

    /* BUILD 9.201: @getoutfitnames basis. */
    public final boolean isWearing9201(
            com.lumiyaviewer.lumiya.slproto.assets
                    .SLWearableType type) {
        try {
            return this.wornWearables.row(type)
                    .size() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public final ImmutableList<WornItem> getWornItems() {
        ImmutableList.Builder builder = ImmutableList.builder();
        UnmodifiableIterator<Table.Cell<SLWearableType, UUID, SLWearable>> it = this.wornWearables.cellSet().iterator();
        while (it.hasNext()) {
            Table.Cell<SLWearableType, UUID, SLWearable> next = it.next();
            SLWearable wearable = next.getValue();
            if (wearable != null) {
                builder.add(new WornItem(next.getRowKey(), 0, wearable.getItemID() != null ? wearable.getItemID() : next.getColumnKey(), wearable.getName(), 0, false));
            }
        }
        SLParcelInfo sLParcelInfo = this.parcelInfo;
        SLObjectAvatarInfo agentAvatar = sLParcelInfo != null ? sLParcelInfo.getAgentAvatar() : null;
        if (agentAvatar != null) {
            try {
                for (SLObjectInfo objectInfo : agentAvatar.getTreeNode()) {
                    builder.add(new WornItem(null, objectInfo.getAttachmentID(), objectInfo.getAttachedToUUID() != null ? objectInfo.getAttachedToUUID() : objectInfo.getId(), objectInfo.getName(), objectInfo.getLocalID(), objectInfo.isTouchable()));
                }
            } catch (NoSuchElementException e) {
                Debug.Warning(e);
            }
        }
        ImmutableList<WornItem> immutableListBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableListBuild, "build(...)");
        return immutableListBuild;
    }

    private final boolean isItemWorn(SLInventoryEntry entry, boolean bodyPartsOnly) {
        return entry.whatIsItemWornOn(this.wornAttachments, this.wornWearables, bodyPartsOnly) != null;
    }

    private final void onCofFolderEntry(InventoryEntryList inventoryEntryList) {
        if (inventoryEntryList != null) {
            for (SLInventoryEntry rawEntry : inventoryEntryList) {
                if (rawEntry != null && rawEntry.isFolder && rawEntry.typeDefault == 46) {
                    AtomicReference<UUID> atomicReference = this.cofFolderUUID;
                    UUID uuid = rawEntry.uuid;
                    Intrinsics.checkNotNull(uuid);
                    atomicReference.set(uuid);
                    this.findCofFolder.unsubscribe();
                    SubscriptionData<InventoryQuery, InventoryEntryList> subscriptionData = this.currentOutfitFolder;
                    UserManager userManager = this.userManager;
                    Intrinsics.checkNotNull(userManager);
                    subscriptionData.subscribe(userManager.getInventoryManager().getInventoryEntries(), InventoryQuery.INSTANCE.create(rawEntry.uuid, (String) null, true, true, false, (SLAssetType) null));
                    return;
                }
            }
        }
    }

    private final void onCurrentOutfitFolder(InventoryEntryList inventoryEntryList) {
        SLInventoryEntry folder;
        if (inventoryEntryList == null || (folder = inventoryEntryList.getFolderField()) == null || !Intrinsics.areEqual(folder.sessionID, getAgentCircuit().getCircuitInfo().sessionID)) {
            return;
        }
        if (!CofLinkPolicy.cofDataUsable(folder.sessionID, getAgentCircuit().getCircuitInfo().sessionID, folder.fetchFailed)) {
            if (!this.cofRefetchRequested && folder.uuid != null && this.userManager != null) {
                this.cofRefetchRequested = true;
                this.userManager.getInventoryManager().requestFolderUpdate(folder.uuid);
            }
            return;
        }
        this.cofRefetchRequested = false;
        Debug.Log("AvatarAppearance: COF has been fetched from inventory.");
        UpdateWearableNames();
        this.cofReady = true;
        UpdateCurrentOutfitLink(inventoryEntryList);
        ProcessMultiLayer();
        UpdateCOFContents();
        RequestServerRebake();
    }

    private final void startBaking() {
        BakeProcess currentBakeProcess = this.bakeProcess;
        if (currentBakeProcess != null) {
            currentBakeProcess.cancel();
        }
        ImmutableTable<SLWearableType, UUID, SLWearable> immutableTable = this.wornWearables;
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        this.bakeProcess = new BakeProcess(immutableTable, this, modules.getTextureUploader(), getEventBus());
    }

    private final void updateIfWearablesReady() {
        if (areWearablesReady()) {
            SendAvatarSetAppearance();
            if (!this.needUpdateAppearance) {
                UpdateCOFContents();
            } else if (this.caps.getCapability(SLCaps.SLCapability.UpdateAvatarAppearance) == null) {
                startBaking();
            }
        }
    }

    public final void AttachInventoryItem(SLInventoryEntry entry, int attachmentPoint, boolean append) {
        InventoryManager inventoryManager;
        Intrinsics.checkNotNullParameter(entry, "entry");
        int attachmentPt = attachmentPoint;
        SLInventoryEntry resolvedEntry = entry;
        UserManager manager = this.userManager;
        InventoryDB database = (manager == null || (inventoryManager = manager.getInventoryManager()) == null) ? null : inventoryManager.getDatabase();
        if (database != null) {
            resolvedEntry = database.resolveLink(resolvedEntry);
        }
        if (resolvedEntry == null) {
            return;
        }
        SLInventoryEntry inventoryEntry = resolvedEntry;
        /* BUILD 9.202: #RLV folder locks
         * (sharedwear/unsharedwear/attachthis)
         * refuse wearing a locked-folder item. */
        {
            SLModules modules9202 =
                    getAgentCircuit().getModules();
            if (modules9202 != null
                    && !modules9202.getRlvController()
                            .canWearEntry9202(entry)) {
                Debug.Printf("RLV: folder lock "
                        + "refused wear");
                return;
            }
        }
        if (inventoryEntry.assetType == SLAssetType.AT_CLOTHING.getTypeCode() || inventoryEntry.assetType == SLAssetType.AT_BODYPART.getTypeCode()) {
            WearItem(inventoryEntry, append);
            return;
        }
        /* BUILD 9.200: @addattach lock (all points
         * or this point) refuses the attach.
         * Clothing/bodyparts above are addoutfit's
         * domain, untouched. */
        {
            SLModules modules9200 =
                    getAgentCircuit().getModules();
            if (modules9200 != null
                    && !modules9200.getRlvController()
                            .canAttachItem(
                                    attachmentPoint)) {
                Debug.Printf("RLV: addattach lock "
                        + "refused attach at point %d",
                        Integer.valueOf(
                                attachmentPoint));
                return;
            }
        }
        UUID uuid = inventoryEntry.uuid;
        Intrinsics.checkNotNull(uuid);
        Debug.Printf("Outfits: Attaching inventory item %s", uuid.toString());
        Map<UUID, String> map = this.wantedAttachments.get();
        Intrinsics.checkNotNullExpressionValue(map, "get(...)");
        Map<UUID, String> map2 = map;
        UUID itemUUID = inventoryEntry.uuid;
        if (itemUUID != null) {
            this.detachIntentItems.remove(itemUUID);
        }
        boolean attachmentsChanged = false;
        if (itemUUID == null || !map2.containsKey(itemUUID)) {
            HashMap hashMap = new HashMap(map2);
            UUID uuid2 = inventoryEntry.uuid;
            Intrinsics.checkNotNull(uuid2);
            String str = inventoryEntry.name;
            Intrinsics.checkNotNull(str);
            hashMap.put(uuid2, str);
            this.wantedAttachments.set(ImmutableMap.copyOf((Map) hashMap));
            attachmentsChanged = true;
        }
        RezSingleAttachmentFromInv rezSingleAttachmentFromInv = new RezSingleAttachmentFromInv();
        rezSingleAttachmentFromInv.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        rezSingleAttachmentFromInv.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        if (!append) {
            attachmentPt |= 128;
        }
        rezSingleAttachmentFromInv.ObjectData_Field.ItemID = inventoryEntry.uuid;
        rezSingleAttachmentFromInv.ObjectData_Field.OwnerID = inventoryEntry.ownerUUID;
        rezSingleAttachmentFromInv.ObjectData_Field.AttachmentPt = attachmentPt;
        rezSingleAttachmentFromInv.ObjectData_Field.ItemFlags = inventoryEntry.flags;
        rezSingleAttachmentFromInv.ObjectData_Field.GroupMask = inventoryEntry.groupMask;
        rezSingleAttachmentFromInv.ObjectData_Field.EveryoneMask = inventoryEntry.everyoneMask;
        rezSingleAttachmentFromInv.ObjectData_Field.NextOwnerMask = inventoryEntry.nextOwnerMask;
        rezSingleAttachmentFromInv.ObjectData_Field.Name = SLMessage.INSTANCE.stringToVariableOEM(inventoryEntry.name);
        rezSingleAttachmentFromInv.ObjectData_Field.Description = SLMessage.INSTANCE.stringToVariableOEM(inventoryEntry.description);
        rezSingleAttachmentFromInv.setReliable(true);
        SendMessage(rezSingleAttachmentFromInv);
        if (attachmentsChanged) {
            this.needUpdateCOF.set(true);
            UpdateCOFContents();
            ensureCofLink(inventoryEntry);
        }
    }

    public final void ChangeOutfit(List<? extends SLInventoryEntry> list, boolean replaceAll, SLInventoryEntry outfitFolder) {
        boolean z;
        RezMultipleAttachmentsFromInv pendingMessage;
        UserManager manager;
        InventoryDB database;
        UUID compoundMsgID;
        ArrayList attachmentEntries;
        HashBasedTable<SLWearableType, UUID, SLWearable> create;
        HashSet keptAssetUUIDs;
        RLVController rlvController;
        boolean z2;
        boolean canWear;
        RLVController rlvController2;
        boolean canWear2;
        SLWearable removed;
        SLInventoryEntry currentOutfitFolderEntry;
        InventoryManager inventoryManager;
        Intrinsics.checkNotNullParameter(list, "list");
        if (replaceAll && (!this.cofReady || !CofLinkPolicy.replaceAllAllowed(outfitFolder != null, outfitFolder != null ? outfitFolder.sessionID : null, getAgentCircuit().getCircuitInfo().sessionID, outfitFolder != null && outfitFolder.fetchFailed))) {
            Debug.Log("Outfits: replace-all refused on incomplete inventory state.");
            return;
        }
        UserManager manager2 = this.userManager;
        InventoryDB database2 = (manager2 == null || (inventoryManager = manager2.getInventoryManager()) == null) ? null : inventoryManager.getDatabase();
        Map<UUID, String> map = this.wantedAttachments.get();
        Intrinsics.checkNotNullExpressionValue(map, "get(...)");
        Map<UUID, String> map2 = map;
        HashMap<UUID, String> wantedMap = new HashMap<>(map2);
        boolean attachmentsChanged = false;
        /* BUILD 9.201: outfit replace-all used
         * FirstDetachAll, detaching RLV-locked
         * attachments from the inventory/outfit
         * panels even though single detach refused.
         * Collect locked worn attachments up front;
         * in locked mode they stay wanted, detach-all
         * is off, and unlocked worn items not in the
         * new outfit are detached individually. */
        HashMap<UUID, Integer> wornLocal9201 =
                new HashMap<>();
        HashSet<UUID> lockedWorn9201 = new HashSet<>();
        SLModules modules9201 =
                getAgentCircuit().getModules();
        RLVController rlv9201 = modules9201 != null
                ? modules9201.getRlvController() : null;
        SLParcelInfo parcel9201 = this.parcelInfo;
        SLObjectAvatarInfo avatar9201 = parcel9201 != null
                ? parcel9201.getAgentAvatar() : null;
        if (avatar9201 != null && rlv9201 != null) {
            try {
                for (SLObjectInfo objectInfo
                        : avatar9201.getTreeNode()) {
                    UUID attached9201 =
                            objectInfo.getAttachedToUUID();
                    if (attached9201 != null
                            && !objectInfo.getIsDead()) {
                        wornLocal9201.put(attached9201,
                                Integer.valueOf(objectInfo
                                        .getLocalID()));
                        if (!rlv9201.canDetachItem(
                                objectInfo
                                        .getAttachmentID(),
                                objectInfo.getId())) {
                            lockedWorn9201.add(attached9201);
                        }
                    }
                }
            } catch (NoSuchElementException e) {
                Debug.Warning(e);
            }
        }
        boolean lockedMode9201 = replaceAll
                && !lockedWorn9201.isEmpty();
        if (lockedMode9201) {
            Perf9199.outfitLockedKept9201 +=
                    lockedWorn9201.size();
        }
        if (replaceAll) {
            wantedMap.clear();
            for (UUID locked9201 : lockedWorn9201) {
                String lockedName9201 = map2.get(locked9201);
                wantedMap.put(locked9201,
                        lockedName9201 != null
                                ? lockedName9201 : "");
            }
            attachmentsChanged = true;
        }
        if (outfitFolder != null && replaceAll && ((currentOutfitFolderEntry = this.wantedOutfitFolder) == null || !Intrinsics.areEqual(currentOutfitFolderEntry.uuid, outfitFolder.uuid))) {
            this.wantedOutfitFolder = outfitFolder;
            this.wantedOutfitFolderExplicit = true;
        }
        UUID uuidRandomUUID = UUID.randomUUID();
        Intrinsics.checkNotNullExpressionValue(uuidRandomUUID, "randomUUID(...)");
        UUID compoundMsgID2 = uuidRandomUUID;
        ArrayList attachmentEntries2 = new ArrayList();
        for (SLInventoryEntry listEntry : list) {
            SLInventoryEntry resolvedEntry = database2 != null ? database2.resolveLink(listEntry) : listEntry;
            if (resolvedEntry == null) {
                resolvedEntry = listEntry;
            }
            SLInventoryEntry candidate = resolvedEntry;
            attachmentsChanged = attachmentsChanged;
            if (candidate.assetType == SLAssetType.AT_OBJECT.getTypeCode() || (candidate.isLink() && CofLinkPolicy.isAttachmentInvType(candidate.invType))) {
                attachmentEntries2.add(candidate);
            }
        }
        boolean attachmentsChanged2 = attachmentsChanged;
        /* BUILD 9.201 (cont.): new-outfit item set,
         * drop already-worn entries in locked mode
         * (no duplicate rez of the locked item),
         * honour a global @addattach=n for genuinely
         * new attachments, and detach unlocked worn
         * items the new outfit does not keep. */
        HashSet<UUID> newItemUUIDs9201 = new HashSet<>();
        for (Object entryObj9201 : attachmentEntries2) {
            SLInventoryEntry entry9201 =
                    (SLInventoryEntry) entryObj9201;
            UUID item9201 = entry9201.isLink()
                    && entry9201.assetUUID != null
                    ? entry9201.assetUUID : entry9201.uuid;
            if (item9201 != null) {
                newItemUUIDs9201.add(item9201);
            }
        }
        Iterator filterIt9201 =
                attachmentEntries2.iterator();
        while (filterIt9201.hasNext()) {
            SLInventoryEntry entry9201 =
                    (SLInventoryEntry) filterIt9201.next();
            UUID item9201 = entry9201.isLink()
                    && entry9201.assetUUID != null
                    ? entry9201.assetUUID : entry9201.uuid;
            boolean alreadyWorn9201 = item9201 != null
                    && wornLocal9201.containsKey(item9201);
            if (lockedMode9201 && alreadyWorn9201) {
                wantedMap.put(item9201,
                        entry9201.name != null
                                ? entry9201.name : "");
                filterIt9201.remove();
            } else if (!alreadyWorn9201 && rlv9201 != null
                    && !rlv9201.canAttachItem(0)) {
                filterIt9201.remove();
            }
        }
        boolean firstDetachAll9201 =
                replaceAll && !lockedMode9201;
        if (lockedMode9201) {
            for (Map.Entry<UUID, Integer> worn9201
                    : wornLocal9201.entrySet()) {
                if (!lockedWorn9201.contains(
                                worn9201.getKey())
                        && !newItemUUIDs9201.contains(
                                worn9201.getKey())) {
                    DetachItem(worn9201.getValue()
                            .intValue());
                }
            }
        }
        RezMultipleAttachmentsFromInv currentMessage = new RezMultipleAttachmentsFromInv();
        currentMessage.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        currentMessage.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        currentMessage.HeaderData_Field.CompoundMsgID = compoundMsgID2;
        currentMessage.HeaderData_Field.TotalObjects = attachmentEntries2.size();
        currentMessage.HeaderData_Field.FirstDetachAll = firstDetachAll9201;
        Debug.Printf("Wearing: totalAttachments %d", Integer.valueOf(attachmentEntries2.size()));
        Iterator it = attachmentEntries2.iterator();
        RezMultipleAttachmentsFromInv currentMessage2 = currentMessage;
        while (it.hasNext()) {
            SLInventoryEntry attachmentEntry = (SLInventoryEntry) it.next();
            if (currentMessage2 == null) {
                RezMultipleAttachmentsFromInv newMessage = new RezMultipleAttachmentsFromInv();
                newMessage.AgentData_Field.AgentID = getCircuitInfoField().agentID;
                newMessage.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
                newMessage.HeaderData_Field.CompoundMsgID = compoundMsgID2;
                newMessage.HeaderData_Field.TotalObjects = attachmentEntries2.size();
                newMessage.HeaderData_Field.FirstDetachAll = firstDetachAll9201;
                currentMessage2 = newMessage;
            }
            RezMultipleAttachmentsFromInv newMessage2 = currentMessage2;
            RezMultipleAttachmentsFromInv.ObjectData objectData = new RezMultipleAttachmentsFromInv.ObjectData();
            UUID itemUUID = attachmentEntry.isLink() && attachmentEntry.assetUUID != null ? attachmentEntry.assetUUID : attachmentEntry.uuid;
            it = it;
            Debug.Printf("Wearing: entry '%s' actualUUID %s", attachmentEntry.name, itemUUID);
            Intrinsics.checkNotNull(itemUUID);
            String str = attachmentEntry.name;
            Intrinsics.checkNotNull(str);
            wantedMap.put(itemUUID, str);
            attachmentsChanged2 = true;
            objectData.ItemID = itemUUID;
            objectData.OwnerID = attachmentEntry.ownerUUID;
            objectData.AttachmentPt = 128;
            objectData.ItemFlags = attachmentEntry.flags;
            objectData.GroupMask = attachmentEntry.groupMask;
            objectData.EveryoneMask = attachmentEntry.everyoneMask;
            objectData.NextOwnerMask = attachmentEntry.nextOwnerMask;
            objectData.Name = SLMessage.INSTANCE.stringToVariableOEM(attachmentEntry.name);
            objectData.Description = SLMessage.INSTANCE.stringToVariableOEM(attachmentEntry.description);
            newMessage2.ObjectData_Fields.add(objectData);
            if (newMessage2.ObjectData_Fields.size() >= 4) {
                newMessage2.setReliable(true);
                SendMessage(newMessage2);
                currentMessage2 = null;
            }
        }
        RezMultipleAttachmentsFromInv pendingMessage2 = currentMessage2;
        if (pendingMessage2 == null) {
            z = true;
        } else {
            z = true;
            pendingMessage2.setReliable(true);
            SendMessage(pendingMessage2);
        }
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        RLVController rlvController3 = modules.getRlvController();
        HashSet keptAssetUUIDs2 = new HashSet();
        HashBasedTable<SLWearableType, UUID, SLWearable> create2 = HashBasedTable.create(this.wornWearables);
        Iterator<? extends SLInventoryEntry> it2 = list.iterator();
        boolean wearablesChanged = false;
        while (it2.hasNext()) {
            SLInventoryEntry listEntry2 = it2.next();
            SLInventoryEntry resolveLink = database2 != null ? database2.resolveLink(listEntry2) : listEntry2;
            if (resolveLink == null) {
                pendingMessage = pendingMessage2;
                manager = manager2;
                database = database2;
                compoundMsgID = compoundMsgID2;
                attachmentEntries = attachmentEntries2;
                create = create2;
                keptAssetUUIDs = keptAssetUUIDs2;
                rlvController = rlvController3;
                z2 = z;
            } else if (resolveLink.assetType == SLAssetType.AT_BODYPART.getTypeCode() || resolveLink.assetType == SLAssetType.AT_CLOTHING.getTypeCode()) {
                SLWearableType wearableType = SLWearableType.INSTANCE.getByCode(resolveLink.flags & 255);
                if (wearableType == null) {
                    pendingMessage = pendingMessage2;
                    manager = manager2;
                    database = database2;
                    compoundMsgID = compoundMsgID2;
                    attachmentEntries = attachmentEntries2;
                    z2 = true;
                    create = create2;
                    keptAssetUUIDs = keptAssetUUIDs2;
                    rlvController = rlvController3;
                } else {
                    boolean canWear3 = true;
                    if (!rlvController3.canWearItem(wearableType)) {
                        canWear = false;
                        rlvController2 = rlvController3;
                    } else if (!wearableType.isBodyPart()) {
                        canWear = true;
                        rlvController2 = rlvController3;
                    } else {
                        if (rlvController3.canTakeItemOff(wearableType)) {
                            canWear2 = true;
                            rlvController2 = rlvController3;
                        } else {
                            boolean hasOtherWearable = false;
                            Iterator it3 = create2.row(wearableType).keySet().iterator();
                            while (it3.hasNext()) {
                                canWear3 = canWear3;
                                rlvController3 = rlvController3;
                                if (!Intrinsics.areEqual((UUID) it3.next(), resolveLink.assetUUID)) {
                                    hasOtherWearable = true;
                                }
                            }
                            canWear2 = canWear3;
                            rlvController2 = rlvController3;
                            if (hasOtherWearable) {
                            }
                            canWear = true;
                        }
                        canWear = true;
                    }
                    if (!canWear) {
                        pendingMessage = pendingMessage2;
                        manager = manager2;
                        database = database2;
                        attachmentEntries = attachmentEntries2;
                        rlvController = rlvController2;
                        z2 = true;
                        create = create2;
                        compoundMsgID = compoundMsgID2;
                        keptAssetUUIDs = keptAssetUUIDs2;
                    } else {
                        if (resolveLink.uuid != null) {
                            this.takeOffIntentItems.remove(resolveLink.uuid);
                        }
                        keptAssetUUIDs2.add(resolveLink.assetUUID);
                        if (create2.contains(wearableType, resolveLink.assetUUID)) {
                            pendingMessage = pendingMessage2;
                            manager = manager2;
                            database = database2;
                            attachmentEntries = attachmentEntries2;
                            rlvController = rlvController2;
                            z2 = true;
                            create = create2;
                            compoundMsgID = compoundMsgID2;
                            keptAssetUUIDs = keptAssetUUIDs2;
                        } else {
                            Intrinsics.checkNotNull(create2);
                            UUID uuid = resolveLink.uuid;
                            Intrinsics.checkNotNull(uuid);
                            RezMultipleAttachmentsFromInv pendingMessage3 = pendingMessage2;
                            UUID uuid2 = resolveLink.assetUUID;
                            Intrinsics.checkNotNull(uuid2);
                            String str2 = resolveLink.name;
                            manager = manager2;
                            create = create2;
                            database = database2;
                            rlvController = rlvController2;
                            compoundMsgID = compoundMsgID2;
                            keptAssetUUIDs = keptAssetUUIDs2;
                            attachmentEntries = attachmentEntries2;
                            z2 = true;
                            pendingMessage = pendingMessage3;
                            addWearable(create2, wearableType, uuid, uuid2, str2);
                            wearablesChanged = true;
                            if (wearableType.isBodyPart()) {
                                HashSet<UUID> toRemove = new HashSet();
                                for (UUID existingUUID : create.row(wearableType).keySet()) {
                                    if (!Intrinsics.areEqual(existingUUID, resolveLink.assetUUID)) {
                                        toRemove.add(existingUUID);
                                    }
                                }
                                for (UUID removeUUID : toRemove) {
                                    if (create.row(wearableType).size() > 1 && (removed = (SLWearable) create.remove(wearableType, removeUUID)) != null) {
                                        if (removed.getItemID() != null) {
                                            this.takeOffIntentItems.add(removed.getItemID());
                                        }
                                        removed.dispose();
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                pendingMessage = pendingMessage2;
                manager = manager2;
                database = database2;
                compoundMsgID = compoundMsgID2;
                attachmentEntries = attachmentEntries2;
                z2 = true;
                create = create2;
                keptAssetUUIDs = keptAssetUUIDs2;
                rlvController = rlvController3;
            }
            create2 = create;
            rlvController3 = rlvController;
            keptAssetUUIDs2 = keptAssetUUIDs;
            z = z2;
            pendingMessage2 = pendingMessage;
            attachmentEntries2 = attachmentEntries;
            compoundMsgID2 = compoundMsgID;
            manager2 = manager;
            database2 = database;
        }
        HashBasedTable<SLWearableType, UUID, SLWearable> create3 = create2;
        HashSet keptAssetUUIDs3 = keptAssetUUIDs2;
        RLVController rlvController4 = rlvController3;
        if (replaceAll) {
            for (SLWearableType wearableType2 : SLWearableType.INSTANCE.valuesCustom()) {
                if (!wearableType2.isBodyPart() && rlvController4.canTakeItemOff(wearableType2)) {
                    Map<UUID, SLWearable> row = create3.row(wearableType2);
                    HashSet<UUID> toRemove2 = new HashSet();
                    for (UUID existingUUID2 : row.keySet()) {
                        if (!keptAssetUUIDs3.contains(existingUUID2)) {
                            toRemove2.add(existingUUID2);
                        }
                    }
                    for (UUID removeUUID2 : toRemove2) {
                        SLWearable removed2 = (SLWearable) row.remove(removeUUID2);
                        if (removed2 != null) {
                            if (removed2.getItemID() != null) {
                                this.takeOffIntentItems.add(removed2.getItemID());
                            }
                            removed2.dispose();
                        }
                        wearablesChanged = true;
                    }
                }
            }
        }
        if (wearablesChanged) {
            ImmutableTable<SLWearableType, UUID, SLWearable> immutableTableCopyOf = ImmutableTable.copyOf(create3);
            Intrinsics.checkNotNullExpressionValue(immutableTableCopyOf, "copyOf(...)");
            this.wornWearables = immutableTableCopyOf;
            publishOwnPhysicsParams();
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            userManager.getWornWearablesPool().setData(SubscriptionSingleKey.Value, this.wornWearables);
            UserManager userManager2 = this.userManager;
            Intrinsics.checkNotNull(userManager2);
            userManager2.wornItems().requestUpdate(SubscriptionSingleKey.Value);
        }
        for (UUID wornItemID : wantedMap.keySet()) {
            this.detachIntentItems.remove(wornItemID);
        }
        if (replaceAll) {
            for (UUID droppedItemID : map2.keySet()) {
                if (!wantedMap.containsKey(droppedItemID)) {
                    this.detachIntentItems.add(droppedItemID);
                }
            }
        }
        if (attachmentsChanged2) {
            this.wantedAttachments.set(ImmutableMap.copyOf((Map) wantedMap));
        }
        if (wearablesChanged) {
            SendAgentIsNowWearing();
            ForceUpdateAppearance$app_debug(false);
            attachmentsChanged2 = false;
        }
        if (attachmentsChanged2) {
            this.needUpdateCOF.set(true);
            UpdateCOFContents();
        }
    }

    public final void DetachInventoryItem(SLInventoryEntry entry) {
        Intrinsics.checkNotNullParameter(entry, "entry");
        if (canDetachItem(entry)) {
            UUID itemUUID = entry.isLink() ? entry.assetUUID : entry.uuid;
            Debug.Log("Outfits: Detaching inventory item " + itemUUID);
            Map<UUID, String> map = this.wantedAttachments.get();
            Intrinsics.checkNotNullExpressionValue(map, "get(...)");
            Map<UUID, String> map2 = map;
            boolean attachmentsChanged = false;
            if (itemUUID != null && map2.containsKey(itemUUID)) {
                HashMap hashMap = new HashMap(map2);
                hashMap.remove(itemUUID);
                this.wantedAttachments.set(ImmutableMap.copyOf((Map) hashMap));
                attachmentsChanged = true;
            }
            boolean intentRecorded = false;
            if (itemUUID != null) {
                this.detachIntentItems.add(itemUUID);
                intentRecorded = true;
            }
            DetachAttachmentIntoInv detachAttachmentIntoInv = new DetachAttachmentIntoInv();
            detachAttachmentIntoInv.ObjectData_Field.AgentID = getCircuitInfoField().agentID;
            detachAttachmentIntoInv.ObjectData_Field.ItemID = itemUUID;
            detachAttachmentIntoInv.setReliable(true);
            SendMessage(detachAttachmentIntoInv);
            if (attachmentsChanged || intentRecorded) {
                this.needUpdateCOF.set(true);
                UpdateCOFContents();
            }
        }
    }

    public final void DetachItem(WornItem wornItem) {
        Intrinsics.checkNotNullParameter(wornItem, "wornItem");
        if (canDetachItem(wornItem)) {
            DetachItem(wornItem.getObjectLocalIDValue());
        }
    }

    public final void DetachItemFromPoint(int attachmentPoint) {
        HashSet<Integer> localIDs = new HashSet();
        SLParcelInfo sLParcelInfo = this.parcelInfo;
        SLObjectAvatarInfo agentAvatar = sLParcelInfo != null ? sLParcelInfo.getAgentAvatar() : null;
        if (agentAvatar != null) {
            try {
                for (SLObjectInfo objectInfo : agentAvatar.getTreeNode()) {
                    if (objectInfo.getAttachedToUUID() != null && !objectInfo.getIsDead() && objectInfo.getAttachmentID() == attachmentPoint) {
                        SLModules modules = getAgentCircuit().getModules();
                        Intrinsics.checkNotNull(modules);
                        if (modules.getRlvController().canDetachItem(attachmentPoint, objectInfo.getId())) {
                            localIDs.add(Integer.valueOf(objectInfo.getLocalID()));
                        } else {
                            continue;
                        }
                    }
                }
            } catch (NoSuchElementException e) {
                Debug.Warning(e);
            }
        }
        for (Integer localID : localIDs) {
            Intrinsics.checkNotNull(localID);
            DetachItem(localID.intValue());
        }
    }

    public final void ForceTakeItemOff(SLWearableType wearableType) {
        Intrinsics.checkNotNullParameter(wearableType, "wearableType");
        boolean hadChanges = false;
        if (!this.wornWearables.row(wearableType).isEmpty()) {
            hadChanges = true;
            for (SLWearable worn : this.wornWearables.row(wearableType).values()) {
                if (worn != null && worn.getItemID() != null) {
                    this.takeOffIntentItems.add(worn.getItemID());
                }
            }
            HashBasedTable<SLWearableType, UUID, SLWearable> create = HashBasedTable.create(this.wornWearables);
            create.rowKeySet().remove(wearableType);
            ImmutableTable<SLWearableType, UUID, SLWearable> immutableTableCopyOf = ImmutableTable.copyOf(create);
            Intrinsics.checkNotNullExpressionValue(immutableTableCopyOf, "copyOf(...)");
            this.wornWearables = immutableTableCopyOf;
            publishOwnPhysicsParams();
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            userManager.getWornWearablesPool().setData(SubscriptionSingleKey.Value, this.wornWearables);
            UserManager userManager2 = this.userManager;
            Intrinsics.checkNotNull(userManager2);
            userManager2.wornItems().requestUpdate(SubscriptionSingleKey.Value);
        }
        if (hadChanges) {
            SendAgentIsNowWearing();
            ForceUpdateAppearance$app_debug(false);
        }
    }

    @SLMessageHandler
    public final void HandleAgentWearablesUpdate(AgentWearablesUpdate agentWearablesUpdate) {
        Intrinsics.checkNotNullParameter(agentWearablesUpdate, "agentWearablesUpdate");
        Debug.Log("AvatarAppearance: Got AgentWearablesUpdate, " + agentWearablesUpdate.WearableData_Fields.size() + " wearables.");
        HashSet assetIDs = new HashSet();
        HashBasedTable<SLWearableType, UUID, SLWearable> create = HashBasedTable.create(this.wornWearables);
        for (AgentWearablesUpdate.WearableData wearableData : agentWearablesUpdate.WearableData_Fields) {
            Debug.Log("Wearable: type = " + wearableData.WearableType + ", itemID = " + wearableData.ItemID + ", assetID = " + wearableData.AssetID);
            UUID assetID = wearableData.AssetID;
            Intrinsics.checkNotNull(assetID);
            if (assetID.getLeastSignificantBits() != 0 || assetID.getMostSignificantBits() != 0) {
                assetIDs.add(assetID);
                SLWearableType wearableType = SLWearableType.INSTANCE.getByCode(wearableData.WearableType);
                if (wearableData.ItemID != null) {
                    this.takeOffIntentItems.remove(wearableData.ItemID);
                }
                if (wearableType != null && create.get(wearableType, assetID) == null) {
                    Intrinsics.checkNotNull(create);
                    UUID uuid = wearableData.ItemID;
                    Intrinsics.checkNotNull(uuid);
                    addWearable(create, wearableType, uuid, assetID, null);
                }
            }
        }
        Debug.Log("AvatarAppearance: AgentWearablesUpdate: wearing now: " + assetIDs.size() + " ids");
        HashSet<UUID> removedUUIDs = new HashSet();
        if (!this.multiLayerDone) {
            for (UUID columnUUID : create.columnKeySet()) {
                if (!assetIDs.contains(columnUUID)) {
                    removedUUIDs.add(columnUUID);
                }
            }
        }
        for (UUID removedUUID : removedUUIDs) {
            Map<SLWearableType, SLWearable> column = create.column(removedUUID);
            for (SLWearable wearable : column.values()) {
                wearable.dispose();
            }
            column.clear();
        }
        ImmutableTable<SLWearableType, UUID, SLWearable> immutableTableCopyOf = ImmutableTable.copyOf(create);
        Intrinsics.checkNotNullExpressionValue(immutableTableCopyOf, "copyOf(...)");
        this.wornWearables = immutableTableCopyOf;
        publishOwnPhysicsParams();
        UserManager userManager = this.userManager;
        Intrinsics.checkNotNull(userManager);
        userManager.getWornWearablesPool().setData(SubscriptionSingleKey.Value, this.wornWearables);
        UserManager userManager2 = this.userManager;
        Intrinsics.checkNotNull(userManager2);
        userManager2.wornItems().requestUpdate(SubscriptionSingleKey.Value);
        UpdateWearableNames();
        this.legacyAppearanceReady = true;
        ProcessMultiLayer();
        SendAgentIsNowWearing();
        StartUpdatingAppearance();
    }

    public final void HandleAvatarAppearance(AvatarAppearance avatarAppearance) {
        Intrinsics.checkNotNullParameter(avatarAppearance, "avatarAppearance");
        if (avatarAppearance.AppearanceData_Fields.size() > 0) {
            this.currentCofAppearanceVersion = avatarAppearance.AppearanceData_Fields.get(0).CofVersion;
            com.lumiyaviewer.lumiya.render.Perf9141.lastAppearanceCof9141 = this.currentCofAppearanceVersion;
            Debug.Printf("AvatarAppearance: inventory COF %d, last updated COF %d, appearance COF %d", Integer.valueOf(this.currentCofInventoryVersion), Integer.valueOf(this.lastCofUpdatedVersion), Integer.valueOf(this.currentCofAppearanceVersion));
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCircuitReady() {
        SLInventoryEntry cofFolder;
        super.HandleCircuitReady();
        UserManager manager = this.userManager;
        if (manager != null) {
            UUID rootFolder = manager.getInventoryManager().getRootFolder();
            if (rootFolder != null) {
                cofFolder = manager.getInventoryManager().getDatabase().findSpecialFolder(rootFolder, 46);
            } else {
                cofFolder = null;
            }
            if (cofFolder != null) {
                Debug.Printf("Found existing COF folder: %s", cofFolder.uuid);
                AtomicReference<UUID> atomicReference = this.cofFolderUUID;
                UUID uuid = cofFolder.uuid;
                Intrinsics.checkNotNull(uuid);
                atomicReference.set(uuid);
                this.currentOutfitFolder.subscribe(manager.getInventoryManager().getInventoryEntries(), InventoryQuery.INSTANCE.create(cofFolder.uuid, (String) null, true, true, false, (SLAssetType) null));
                return;
            }
            Debug.Printf("Existing COF folder not found, requesting.", new Object[0]);
            this.findCofFolder.subscribe(manager.getInventoryManager().getInventoryEntries(), InventoryQuery.INSTANCE.findFolderWithType(null, 46));
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        this.circuitClosed = true;
        this.findCofFolder.unsubscribe();
        this.currentOutfitFolder.unsubscribe();
        UserManager manager = this.userManager;
        if (manager != null) {
            manager.getWornAttachmentsPool().setData(SubscriptionSingleKey.Value, null);
            manager.getWornWearablesPool().setData(SubscriptionSingleKey.Value, null);
            manager.wornItems().detachRequestHandler(this.wornItemsRequestHandler);
        }
        Thread thread = this.bakingThread;
        if (thread != null) {
            thread.interrupt();
            this.bakingThread = null;
        }
        Future<?> future = this.serverSideAppearanceUpdateTask;
        if (future != null) {
            future.cancel(true);
        }
        super.HandleCloseCircuit();
    }

    public final void OnMyAvatarCreated(SLObjectAvatarInfo avatarInfo) {
        Intrinsics.checkNotNullParameter(avatarInfo, "avatarInfo");
        int[] visualParams = this.agentVisualParams;
        if (visualParams != null) {
            avatarInfo.ApplyAvatarVisualParams(visualParams);
        }
    }

    public final void SendAgentWearablesRequest() {
        AgentWearablesRequest agentWearablesRequest = new AgentWearablesRequest();
        agentWearablesRequest.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        agentWearablesRequest.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        agentWearablesRequest.setReliable(true);
        SendMessage(agentWearablesRequest);
    }

    public final void TakeItemOff(SLInventoryEntry entry) {
        InventoryManager inventoryManager;
        Intrinsics.checkNotNullParameter(entry, "entry");
        SLInventoryEntry resolvedEntry = entry;
        UserManager manager = this.userManager;
        InventoryDB database = (manager == null || (inventoryManager = manager.getInventoryManager()) == null) ? null : inventoryManager.getDatabase();
        if (database != null) {
            resolvedEntry = database.resolveLink(resolvedEntry);
        }
        if (resolvedEntry != null && canTakeItemOff(resolvedEntry)) {
            if (resolvedEntry.uuid != null) {
                this.takeOffIntentItems.add(resolvedEntry.uuid);
            }
            TakeItemOff(resolvedEntry.assetUUID);
            this.needUpdateCOF.set(true);
            UpdateCOFContents();
        }
    }

    public final void TakeItemOff(UUID itemUUID) {
        SLWearable removed;
        boolean hadChanges = false;
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        RLVController rlvController = modules.getRlvController();
        HashBasedTable<SLWearableType, UUID, SLWearable> create = HashBasedTable.create(this.wornWearables);
        for (SLWearableType wearableType : SLWearableType.INSTANCE.valuesCustom()) {
            if (!rlvController.canTakeItemOff(wearableType)) {
                continue;
            }
            UUID columnKey = null;
            for (Map.Entry<UUID, SLWearable> cell : create.row(wearableType).entrySet()) {
                if (Intrinsics.areEqual(cell.getKey(), itemUUID)
                        || (cell.getValue() != null && Intrinsics.areEqual(cell.getValue().getItemID(), itemUUID))) {
                    columnKey = cell.getKey();
                    break;
                }
            }
            if (columnKey != null && (removed = (SLWearable) create.remove(wearableType, columnKey)) != null) {
                if (itemUUID != null) {
                    this.takeOffIntentItems.add(itemUUID);
                }
                if (removed.getItemID() != null) {
                    this.takeOffIntentItems.add(removed.getItemID());
                }
                removed.dispose();
                create.columnKeySet().remove(columnKey);
                hadChanges = true;
            }
        }
        if (hadChanges) {
            ImmutableTable<SLWearableType, UUID, SLWearable> immutableTableCopyOf = ImmutableTable.copyOf(create);
            Intrinsics.checkNotNullExpressionValue(immutableTableCopyOf, "copyOf(...)");
            this.wornWearables = immutableTableCopyOf;
            publishOwnPhysicsParams();
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            userManager.getWornWearablesPool().setData(SubscriptionSingleKey.Value, this.wornWearables);
            UserManager userManager2 = this.userManager;
            Intrinsics.checkNotNull(userManager2);
            userManager2.wornItems().requestUpdate(SubscriptionSingleKey.Value);
            SendAgentIsNowWearing();
            ForceUpdateAppearance$app_debug(false);
        }
    }

    public final void UpdateMyAttachments() {
        HashMap hashMap = new HashMap();
        SLParcelInfo sLParcelInfo = this.parcelInfo;
        SLObjectAvatarInfo agentAvatar = sLParcelInfo != null ? sLParcelInfo.getAgentAvatar() : null;
        if (agentAvatar != null) {
            try {
                for (SLObjectInfo objectInfo : agentAvatar.getTreeNode()) {
                    UUID attachedToUUID = objectInfo.getAttachedToUUID();
                    if (attachedToUUID != null && !objectInfo.getIsDead()) {
                        hashMap.put(attachedToUUID, Strings.nullToEmpty(objectInfo.getName()));
                    }
                }
            } catch (NoSuchElementException e) {
                e.printStackTrace();
            }
        }
        ImmutableMap<UUID, String> immutableMapCopyOf = ImmutableMap.copyOf((Map) hashMap);
        Intrinsics.checkNotNullExpressionValue(immutableMapCopyOf, "copyOf(...)");
        if (Intrinsics.areEqual(this.wornAttachments, immutableMapCopyOf)) {
            return;
        }
        Debug.Log("AvatarAppearance: attachments changed.");
        this.wornAttachments = immutableMapCopyOf;
        UserManager userManager = this.userManager;
        Intrinsics.checkNotNull(userManager);
        userManager.getWornAttachmentsPool().setData(SubscriptionSingleKey.Value, this.wornAttachments);
        UserManager userManager2 = this.userManager;
        Intrinsics.checkNotNull(userManager2);
        userManager2.getObjectsManager().myAvatarState().requestUpdate(SubscriptionSingleKey.Value);
        UserManager userManager3 = this.userManager;
        Intrinsics.checkNotNull(userManager3);
        userManager3.wornItems().requestUpdate(SubscriptionSingleKey.Value);
    }

    public final void WearItem(SLInventoryEntry entry, boolean replaceBodyParts) {
        InventoryManager inventoryManager;
        Intrinsics.checkNotNullParameter(entry, "entry");
        /* BUILD 9.202 folder-lock wear gate. */
        {
            SLModules modules9202 =
                    getAgentCircuit().getModules();
            if (modules9202 != null
                    && !modules9202.getRlvController()
                            .canWearEntry9202(entry)) {
                return;
            }
        }
        UserManager manager = this.userManager;
        InventoryDB database = (manager == null || (inventoryManager = manager.getInventoryManager()) == null) ? null : inventoryManager.getDatabase();
        if (database != null) {
            SLInventoryEntry resolvedWear = database.resolveLink(entry);
            if (resolvedWear != null && resolvedWear.uuid != null) {
                this.takeOffIntentItems.remove(resolvedWear.uuid);
            }
            ImmutableList immutableListOf = ImmutableList.of(entry);
            Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
            WearItemList(database, immutableListOf, replaceBodyParts);
            SendAgentIsNowWearing();
            ForceUpdateAppearance$app_debug(false);
            ensureCofLink(entry);
        }
    }

    private final void ensureCofLink(SLInventoryEntry entry) {
        UUID itemID;
        int invType;
        final SLInventoryEntry folder;
        InventoryManager inventoryManager;
        Exception eShared = null;
        try {
            UserManager manager = this.userManager;
            InventoryDB database = (manager == null || (inventoryManager = manager.getInventoryManager()) == null) ? null : inventoryManager.getDatabase();
            if (database == null) {
                return;
            }
            try {
                SLInventoryEntry resolved = database.resolveLink(entry);
                if (resolved == null || (itemID = resolved.uuid) == null) {
                    return;
                }
                if (CofLinkPolicy.isAttachmentInvType(resolved.invType)) {
                    invType = resolved.invType;
                } else if (resolved.assetType == SLAssetType.AT_OBJECT.getTypeCode()) {
                    invType = SLInventoryType.IT_OBJECT.getTypeCode();
                } else {
                    invType = SLInventoryType.IT_WEARABLE.getTypeCode();
                }
                InventoryEntryList data = this.currentOutfitFolder.getData();
                if (data == null || (folder = data.getFolderField()) == null) {
                    return;
                }
                for (SLInventoryEntry rawEntry : data) {
                    if (rawEntry != null && rawEntry.assetType == SLAssetType.AT_LINK.getTypeCode() && Intrinsics.areEqual(rawEntry.assetUUID, itemID)) {
                        return;
                    }
                }
                if (this.inventory.hasAISInventoryCap()) {
                    if (!this.aisLinksPending.contains(itemID) && !this.aisLinksConfirmed.contains(itemID)) {
                        SLInventory.AISLinkSpec spec = new SLInventory.AISLinkSpec(itemID, invType, SLAssetType.AT_LINK.getTypeCode(), resolved.name, "");
                        final List<SLInventory.AISLinkSpec> listListOf = CollectionsKt.listOf(spec);
                        this.aisLinksPending.add(itemID);
                        this.inventory.CreateLinksAIS(folder, listListOf, new Function2<Integer, List<? extends UUID>, Unit>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance.ensureCofLink.1

                            @Override // kotlin.jvm.functions.Function2
                            public /* bridge */ /* synthetic */ Unit invoke(Integer num, List<? extends UUID> list) {
                                invoke(num.intValue(), (List<UUID>) list);
                                return Unit.INSTANCE;
                            }

                            public final void invoke(int httpCode, List<UUID> createdIds) {
                                Intrinsics.checkNotNullParameter(createdIds, "createdIds");
                                SLAvatarAppearance.this.onAISLinkResult(folder, listListOf, httpCode, createdIds, false);
                            }
                        });
                        return;
                    }
                    return;
                }
                this.inventory.LinkInventoryItem(folder, itemID, invType, SLAssetType.AT_LINK.getTypeCode(), resolved.name, "");
            } catch (Exception e) {
                e = e;
                Debug.Warning(e);
            }
        } catch (Exception e2) {
            eShared = e2;
        }
    }

    /* BUILD 9.201: one inventory detach gate, same
     * answer as the 3D worn panel. Attachments are
     * resolved in the avatar tree by item UUID
     * (entry uuid and assetUUID both tried, whether
     * or not the worn-attachments map has caught
     * up); known-worn but unresolvable fails closed
     * while any detach/remattach lock is active.
     * Clothing/bodypart entries answer through the
     * remoutfit gate instead of unconditional true.
     * Not-worn objects keep prior behaviour. */
    public final boolean canDetachItem(SLInventoryEntry entry) {
        Intrinsics.checkNotNullParameter(entry, "entry");
        boolean allowed = canDetachItem9201(entry);
        /* BUILD 9.202: sharedunwear/unsharedunwear/
         * detachthis folder locks. */
        if (allowed) {
            SLModules modules9202 =
                    getAgentCircuit().getModules();
            if (modules9202 != null
                    && !modules9202.getRlvController()
                            .canRemoveEntry9202(entry)) {
                allowed = false;
            }
        }
        if (!allowed) {
            Perf9199.invDetachBlocked9201++;
        }
        return allowed;
    }

    private final boolean canDetachItem9201(
            SLInventoryEntry entry) {
        if (entry.assetType
                == SLAssetType.AT_LINK.getTypeCode()) {
            if (entry.invType
                    == SLInventoryType.IT_WEARABLE
                            .getTypeCode()) {
                return canTakeItemOff(entry);
            }
            if (CofLinkPolicy.isAttachmentInvType(
                    entry.invType)) {
                UUID uuid = entry.assetUUID;
                if (uuid == null) {
                    return false;
                }
                Boolean resolved =
                        canDetachResolved9201(uuid);
                if (resolved != null) {
                    return resolved.booleanValue();
                }
                if (this.wornAttachments.containsKey(uuid)) {
                    return canDetachItem(uuid);
                }
            }
            return false;
        }
        if (entry.assetType
                        == SLAssetType.AT_BODYPART
                                .getTypeCode()
                || entry.assetType
                        == SLAssetType.AT_CLOTHING
                                .getTypeCode()) {
            return canTakeItemOff(entry);
        }
        if (entry.assetType
                == SLAssetType.AT_OBJECT.getTypeCode()) {
            UUID[] candidates = new UUID[] {
                    entry.uuid, entry.assetUUID };
            boolean knownWorn = false;
            boolean resolvedAllowed = false;
            for (UUID candidate : candidates) {
                if (candidate == null) {
                    continue;
                }
                if (this.wornAttachments
                        .containsKey(candidate)) {
                    knownWorn = true;
                }
                Boolean resolved =
                        canDetachResolved9201(candidate);
                if (resolved != null
                        && !resolved.booleanValue()) {
                    return false;
                }
                if (resolved != null) {
                    knownWorn = true;
                    resolvedAllowed = true;
                }
            }
            if (knownWorn) {
                /* Resolved-and-allowed above, or known
                 * worn but unresolvable: fail closed
                 * under an active lock. */
                if (resolvedAllowed) {
                    return true;
                }
                SLModules modules =
                        getAgentCircuit().getModules();
                Intrinsics.checkNotNull(modules);
                return modules.getRlvController()
                        .canDetachUnknown9201();
            }
            return true;
        }
        return false;
    }

    public final boolean canDetachItem(WornItem wornItem) {
        Intrinsics.checkNotNullParameter(wornItem, "wornItem");
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        UUID objectID = wornItem.getItemIDValue();
        SLParcelInfo info = this.parcelInfo;
        SLObjectAvatarInfo agentAvatar = info != null ? info.getAgentAvatar() : null;
        if (agentAvatar != null) {
            try {
                for (SLObjectInfo objectInfo : agentAvatar.getTreeNode()) {
                    if (!objectInfo.getIsDead() && objectInfo.getLocalID() == wornItem.getObjectLocalIDValue()) {
                        objectID = objectInfo.getId();
                        break;
                    }
                }
            } catch (NoSuchElementException e) {
                Debug.Warning(e);
            }
        }
        return modules.getRlvController().canDetachItem(wornItem.getAttachedToValue(), objectID);
    }

    public final boolean canTakeItemOff(SLWearableType wearableType) {
        Intrinsics.checkNotNullParameter(wearableType, "wearableType");
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        return modules.getRlvController().canTakeItemOff(wearableType);
    }

    public final boolean canTakeItemOff(SLInventoryEntry entry) {
        Intrinsics.checkNotNullParameter(entry, "entry");
        Object wornOn = entry.whatIsItemWornOn(this.wornAttachments, this.wornWearables, false);
        if (wornOn == null) {
            return true;
        }
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        RLVController rlvController = modules.getRlvController();
        if (!(wornOn instanceof SLWearableType)) {
            return rlvController
                    .canRemoveEntry9202(entry);
        }
        return rlvController.canTakeItemOff((SLWearableType) wornOn)
                && rlvController.canRemoveEntry9202(entry);
    }

    public final boolean canWearItem(SLInventoryEntry entry) {
        InventoryManager inventoryManager;
        Intrinsics.checkNotNullParameter(entry, "entry");
        SLInventoryEntry resolvedEntry = entry;
        UserManager manager = this.userManager;
        InventoryDB database = (manager == null || (inventoryManager = manager.getInventoryManager()) == null) ? null : inventoryManager.getDatabase();
        if (database != null) {
            resolvedEntry = database.resolveLink(resolvedEntry);
        }
        if (resolvedEntry == null) {
            return false;
        }
        SLInventoryEntry inventoryEntry = resolvedEntry;
        SLWearableType wearableType = SLWearableType.INSTANCE.getByCode(inventoryEntry.flags & 255);
        if (wearableType != null
                && !canWearItem(wearableType)) {
            return false;
        }
        SLModules modules9202 =
                getAgentCircuit().getModules();
        return modules9202 == null
                || modules9202.getRlvController()
                        .canWearEntry9202(entry);
    }

    public final void finishBaking(BakeProcess bakeProcess, SLTextureEntry textureEntry) {
        Intrinsics.checkNotNullParameter(bakeProcess, "bakeProcess");
        if (textureEntry != null) {
            this.agentBakedTextures = textureEntry;
            SendAvatarSetAppearance();
        }
        if (Intrinsics.areEqual(this.bakeProcess, bakeProcess)) {
            this.bakeProcess = null;
        }
    }

    public final UUID getAttachmentUUID(int attachmentPoint) {
        SLParcelInfo sLParcelInfo = this.parcelInfo;
        SLObjectAvatarInfo agentAvatar = sLParcelInfo != null ? sLParcelInfo.getAgentAvatar() : null;
        if (agentAvatar != null) {
            try {
                for (SLObjectInfo objectInfo : agentAvatar.getTreeNode()) {
                    if (objectInfo.getAttachedToUUID() != null && !objectInfo.getIsDead() && objectInfo.getAttachmentID() == attachmentPoint) {
                        return objectInfo.getId();
                    }
                }
            } catch (NoSuchElementException e) {
                Debug.Warning(e);
            }
        }
        return null;
    }

    public final boolean hasWornWearable(SLWearableType wearableType) {
        Intrinsics.checkNotNullParameter(wearableType, "wearableType");
        return this.wornWearables.containsRow(wearableType);
    }

    public final boolean isItemWorn(SLInventoryEntry entry) {
        Intrinsics.checkNotNullParameter(entry, "entry");
        return isItemWorn(entry, false);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.assets.SLWearable.OnWearableStatusChangeListener
    public void onWearableStatusChanged(SLWearable wearable) {
        Intrinsics.checkNotNullParameter(wearable, "wearable");
        /* BUILD 9.77: a physics wearable's data may have
         * just downloaded; republish its params. */
        publishOwnPhysicsParams();
        updateIfWearablesReady();
    }

    /* BUILD 9.77: own avatar physics side channel. The
     * worn WT_PHYSICS wearable's params (ids 10000-10032)
     * have appearanceIndex -1 and are dropped from the 218
     * appearance array; publish them to AvatarPhysics for
     * the own-avatar integrator instead. Null when no
     * physics wearable is worn/loaded (defaults +
     * synthesized MaxEffect then apply). */
    private void publishOwnPhysicsParams() {
        try {
            float[] values = null;
            ImmutableMap<UUID, SLWearable> row =
                    this.wornWearables.row(SLWearableType.WT_PHYSICS);
            if (row != null) {
                for (SLWearable wearable : row.values()) {
                    if (wearable == null || !wearable.getIsValid()) {
                        continue;
                    }
                    SLWearableData data = wearable.getWearableData();
                    if (data == null || data.params == null) {
                        continue;
                    }
                    if (values == null) {
                        values = new float[33];
                        java.util.Arrays.fill(values, Float.NaN);
                    }
                    for (SLWearableData.WearableParam param
                            : data.params) {
                        if (param.paramIndex >= 10000
                                && param.paramIndex <= 10032) {
                            values[param.paramIndex - 10000] =
                                    param.paramValue;
                        }
                    }
                }
            }
            AvatarPhysics.setOwnWearableParams(values);
        } catch (Exception e) {
            Debug.Warning(e);
        }
    }
}
