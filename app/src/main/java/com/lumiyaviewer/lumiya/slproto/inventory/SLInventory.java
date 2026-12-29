package com.lumiyaviewer.lumiya.slproto.inventory;

import kotlin.text.KtTextDefaults;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.google.common.base.Function;
import com.google.common.base.Objects;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.net.HttpHeaders;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.orm.DBObject;
import com.lumiyaviewer.lumiya.orm.InventoryDB;
import com.lumiyaviewer.lumiya.orm.InventoryEntryDBObject;
import com.lumiyaviewer.lumiya.react.AsyncRequestHandler;
import com.lumiyaviewer.lumiya.react.RequestHandler;
import com.lumiyaviewer.lumiya.react.RequestSource;
import com.lumiyaviewer.lumiya.react.ResultHandler;
import com.lumiyaviewer.lumiya.react.SimpleRequestHandler;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.SLMessageEventListener;
import com.lumiyaviewer.lumiya.slproto.caps.SLCapEventQueue;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.events.SLInventoryNewContentsEvent;
import com.lumiyaviewer.lumiya.slproto.events.SLInventoryUpdatedEvent;
import com.lumiyaviewer.lumiya.slproto.handler.SLEventQueueMessageHandler;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.https.GenericHTTPExecutor;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLRequest;
import com.lumiyaviewer.lumiya.slproto.https.SLHTTPSConnection;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUUID;
import com.lumiyaviewer.lumiya.slproto.messages.CopyInventoryItem;
import com.lumiyaviewer.lumiya.slproto.messages.CreateInventoryFolder;
import com.lumiyaviewer.lumiya.slproto.messages.CreateInventoryItem;
import com.lumiyaviewer.lumiya.slproto.messages.InventoryDescendents;
import com.lumiyaviewer.lumiya.slproto.messages.LinkInventoryItem;
import com.lumiyaviewer.lumiya.slproto.messages.MoveInventoryItem;
import com.lumiyaviewer.lumiya.slproto.messages.MoveTaskInventory;
import com.lumiyaviewer.lumiya.slproto.messages.RemoveInventoryFolder;
import com.lumiyaviewer.lumiya.slproto.messages.RemoveInventoryItem;
import com.lumiyaviewer.lumiya.slproto.messages.RemoveInventoryObjects;
import com.lumiyaviewer.lumiya.slproto.messages.UpdateCreateInventoryItem;
import com.lumiyaviewer.lumiya.slproto.messages.UpdateInventoryFolder;
import com.lumiyaviewer.lumiya.slproto.messages.UpdateInventoryItem;
import com.lumiyaviewer.lumiya.slproto.messages.UpdateTaskInventory;
import com.lumiyaviewer.lumiya.slproto.modules.SLModule;
import com.lumiyaviewer.lumiya.slproto.users.manager.InventoryManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.TypeIntrinsics;
import kotlin.text.StringsKt;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

/* JADX INFO: compiled from: SLInventory.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000\u0090\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u001e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\"\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0013\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u0012\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0010\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\t\n\u0002\b\u0004\n\u0002\u0010\u0003\n\u0002\b\u0011\b\u0016\u0018\u00002\u00020\u0001:\n\u009a\u0001\u009b\u0001\u009c\u0001\u009d\u0001\u009e\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0014\u00104\u001a\b\u0012\u0004\u0012\u00020\u001b052\u0006\u00106\u001a\u00020\u001bJ(\u00107\u001a\u0002082\u0006\u00109\u001a\u00020\u00172\u0006\u0010:\u001a\u00020\u00172\u0006\u0010;\u001a\u00020\u00172\b\u0010<\u001a\u0004\u0018\u00010=J\u0016\u0010>\u001a\u0002082\u0006\u00106\u001a\u00020\u001b2\u0006\u0010?\u001a\u00020\u001bJ8\u0010@\u001a\u0002082\u0006\u0010A\u001a\u00020\u00132\u0006\u0010B\u001a\u00020\t2\f\u0010C\u001a\b\u0012\u0004\u0012\u00020\u00170D2\u0012\u0010E\u001a\u000e\u0012\u0004\u0012\u00020\u0017\u0012\u0004\u0012\u00020G0FJZ\u0010H\u001a\u0002082\u0006\u00106\u001a\u00020\u001b2\f\u0010I\u001a\b\u0012\u0004\u0012\u00020K0J2<\u0010L\u001a8\u0012\u0013\u0012\u00110\t¢\u0006\f\bN\u0012\b\bO\u0012\u0004\b\b(P\u0012\u0019\u0012\u0017\u0012\u0004\u0012\u00020\u00170J¢\u0006\f\bN\u0012\b\bO\u0012\u0004\b\b(Q\u0012\u0004\u0012\u0002080MJ\u000e\u0010R\u001a\u0002082\u0006\u00106\u001a\u00020\u001bJ\u000e\u0010S\u001a\u0002082\u0006\u00109\u001a\u00020\u0017J\u001c\u0010T\u001a\u0002082\u0006\u00106\u001a\u00020\u001b2\f\u0010U\u001a\b\u0012\u0004\u0012\u00020\u00170JJ<\u0010V\u001a\u0002082\u0006\u00109\u001a\u00020\u00172\u0006\u0010B\u001a\u00020\t2\u0006\u0010W\u001a\u00020\t2\b\u0010A\u001a\u0004\u0018\u00010\u00132\b\u0010X\u001a\u0004\u0018\u00010\u00132\u0006\u0010Y\u001a\u00020\nH\u0002J6\u0010Z\u001a\u00020\u00172\u0006\u00106\u001a\u00020\u001b2\b\u0010A\u001a\u0004\u0018\u00010\u00132\u0006\u0010[\u001a\u00020\u001f2\u0014\u0010E\u001a\u0010\u0012\u0004\u0012\u00020\u0017\u0012\u0004\u0012\u00020G\u0018\u00010FJ\"\u0010\\\u001a\u0002082\u0006\u00106\u001a\u00020\u001b2\b\u0010A\u001a\u0004\u0018\u00010\u00132\b\u0010X\u001a\u0004\u0018\u00010\u0013J\u0018\u0010]\u001a\u0002082\u0006\u00106\u001a\u00020\u001b2\u0006\u0010Y\u001a\u00020\nH\u0002J \u0010^\u001a\u0002082\u0006\u00106\u001a\u00020\u001b2\u0006\u0010B\u001a\u00020\t2\u0006\u0010_\u001a\u00020&H\u0002J\u0010\u0010`\u001a\u0002082\u0006\u0010a\u001a\u00020bH\u0007J\b\u0010c\u001a\u000208H\u0016J\b\u0010d\u001a\u000208H\u0016J\u0010\u0010e\u001a\u0002082\u0006\u0010f\u001a\u00020gH\u0007J\u0010\u0010h\u001a\u0002082\u0006\u0010i\u001a\u00020jH\u0007J:\u0010k\u001a\u0002082\u0006\u00106\u001a\u00020\u001b2\u0006\u00109\u001a\u00020\u00172\u0006\u0010B\u001a\u00020\t2\u0006\u0010W\u001a\u00020\t2\b\u0010A\u001a\u0004\u0018\u00010\u00132\b\u0010X\u001a\u0004\u0018\u00010\u0013J\u0016\u0010l\u001a\u0002082\u0006\u00106\u001a\u00020\u001b2\u0006\u0010?\u001a\u00020\u001bJ \u0010m\u001a\u0002082\u0006\u00109\u001a\u00020\u00172\b\u0010A\u001a\u0004\u0018\u00010\u00132\u0006\u0010:\u001a\u00020\u0017J\u001e\u0010n\u001a\u0002082\u0006\u00109\u001a\u00020\u00172\u0006\u0010B\u001a\u00020\t2\u0006\u0010:\u001a\u00020\u0017J\u0018\u0010o\u001a\u0002082\u0006\u00106\u001a\u00020\u001b2\b\u0010A\u001a\u0004\u0018\u00010\u0013J6\u0010p\u001a\u0002082\b\u00106\u001a\u0004\u0018\u00010\u001b2\b\u00109\u001a\u0004\u0018\u00010\u00172\u0006\u0010[\u001a\u00020\u001f2\b\u0010q\u001a\u0004\u0018\u00010r2\b\u0010s\u001a\u0004\u0018\u00010tJ\u000e\u0010u\u001a\u0002082\u0006\u00106\u001a\u00020\u001bJZ\u0010v\u001a\u0002082\b\u00106\u001a\u0004\u0018\u00010\u001b2\u0006\u00109\u001a\u00020\u00172\u0006\u0010[\u001a\u00020\u001f2\b\u0010A\u001a\u0004\u0018\u00010\u00132\b\u0010X\u001a\u0004\u0018\u00010\u00132\b\u0010q\u001a\u0004\u0018\u00010r2\b\u0010:\u001a\u0004\u0018\u00010\u00172\u0006\u0010B\u001a\u00020\t2\b\u0010s\u001a\u0004\u0018\u00010tJ\u000e\u0010w\u001a\u0002082\u0006\u00106\u001a\u00020\u001bJ,\u0010x\u001a\u0004\u0018\u00010\u00132\u0006\u00106\u001a\u00020\u001b2\b\u00109\u001a\u0004\u0018\u00010\u00172\u0006\u0010[\u001a\u00020\u001f2\u0006\u0010q\u001a\u00020rH\u0002J\u000e\u0010y\u001a\u00020\u001f2\u0006\u00106\u001a\u00020\u001bJ\u0006\u0010z\u001a\u000208J\u0010\u0010{\u001a\u0004\u0018\u00010\u00172\u0006\u0010B\u001a\u00020\tJ\b\u0010|\u001a\u0004\u0018\u00010\u0017J\u0006\u0010}\u001a\u00020\u0005J\u0006\u0010~\u001a\u00020\rJ\u0006\u0010\u007f\u001a\u00020\u0011J\t\u0010\u0080\u0001\u001a\u00020\tH\u0002J\u0007\u0010\u0081\u0001\u001a\u00020\u001fJ)\u0010\u0082\u0001\u001a\u0002082\u0006\u00109\u001a\u00020\u00172\u0006\u0010:\u001a\u00020\u00172\u0006\u0010;\u001a\u00020\u00172\b\u0010<\u001a\u0004\u0018\u00010=J;\u0010\u0083\u0001\u001a\u0002082\u0006\u0010A\u001a\u00020\u00132\u000e\u0010\u0084\u0001\u001a\t\u0012\u0004\u0012\u00020\u00170\u0085\u00012\u0006\u0010B\u001a\u00020\t2\u0012\u0010E\u001a\u000e\u0012\u0004\u0012\u00020\u0017\u0012\u0004\u0012\u00020G0FJ3\u0010\u0086\u0001\u001a\u0002082\u0007\u0010\u0087\u0001\u001a\u00020\u00182\u0006\u00109\u001a\u00020\u00172\b\u0010\u0088\u0001\u001a\u00030\u0089\u00012\u0006\u0010[\u001a\u00020\u001f2\u0007\u0010\u008a\u0001\u001a\u00020\u001fJ*\u0010\u008b\u0001\u001a\u0002082\b\u0010\u0088\u0001\u001a\u00030\u0089\u00012\u0006\u00109\u001a\u00020\u00172\u0006\u0010[\u001a\u00020\u001f2\u0007\u0010\u008a\u0001\u001a\u00020\u001fJ\u0011\u0010\u008c\u0001\u001a\u0002082\b\u0010\u008d\u0001\u001a\u00030\u008e\u0001J\u000f\u0010\u008f\u0001\u001a\u0002082\u0006\u00106\u001a\u00020\u001bJ+\u0010\u0090\u0001\u001a\u0002082\u0006\u0010[\u001a\u00020\u001f2\b\u0010q\u001a\u0004\u0018\u00010r2\b\u0010s\u001a\u0004\u0018\u00010t2\u0006\u00106\u001a\u00020\u001bJ+\u0010\u0091\u0001\u001a\u0002082\u0006\u0010[\u001a\u00020\u001f2\b\u0010q\u001a\u0004\u0018\u00010r2\b\u0010s\u001a\u0004\u0018\u00010t2\u0006\u00106\u001a\u00020\u001bJ\u0017\u0010\u0092\u0001\u001a\u0002082\u0006\u00106\u001a\u00020\u001b2\u0006\u0010?\u001a\u00020\u001bJ\u000f\u0010\u0093\u0001\u001a\u0002082\u0006\u00106\u001a\u00020\u001bJ7\u0010\u0094\u0001\u001a\u0002082\b\u00106\u001a\u0004\u0018\u00010\u001b2\b\u0010q\u001a\u0004\u0018\u00010r2\b\u00109\u001a\u0004\u0018\u00010\u00172\u0006\u0010[\u001a\u00020\u001f2\b\u0010s\u001a\u0004\u0018\u00010tJ\u0017\u0010\u0095\u0001\u001a\u0002082\u0006\u00106\u001a\u00020\u001b2\u0006\u0010?\u001a\u00020\u001bJ\u0018\u0010\u0096\u0001\u001a\b\u0012\u0004\u0012\u00020\u00170J2\u0007\u0010\u0097\u0001\u001a\u00020bH\u0002J\u000f\u0010\u0098\u0001\u001a\u0002082\u0006\u00109\u001a\u00020\u0017J\u0007\u0010\u0099\u0001\u001a\u000208R\u001a\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\n0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0016\u001a\u000e\u0012\u0004\u0012\u00020\u0017\u0012\u0004\u0012\u00020\u00180\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u0019\u001a\u0010\u0012\u0004\u0012\u00020\u0017\u0012\u0004\u0012\u00020\u001b\u0018\u00010\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u001c\u001a\b\u0012\u0004\u0012\u00020\u00170\u001dX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u001e\u001a\u0010\u0012\u0004\u0012\u00020\u0017\u0012\u0004\u0012\u00020\u001f\u0018\u00010\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010 \u001a\b\u0012\u0004\u0012\u00020\u00170\u001dX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010!\u001a\u00020\"X\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010#\u001a\u0010\u0012\u0004\u0012\u00020\u0017\u0012\u0004\u0012\u00020\u001b\u0018\u00010$X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010%\u001a\u00020&X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010'\u001a\u0004\u0018\u00010\u001b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020\u001fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010)\u001a\u0010\u0012\u0004\u0012\u00020\u0017\u0012\u0004\u0012\u00020\u001b\u0018\u00010$X\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010*\u001a\u0010\u0012\u0004\u0012\u00020+\u0012\u0004\u0012\u00020\u001f\u0018\u00010\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010,\u001a\u0010\u0012\u0004\u0012\u00020+\u0012\u0004\u0012\u00020\u001f\u0018\u00010\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010-\u001a\b\u0012\u0004\u0012\u00020+0\u001dX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010.\u001a\b\u0012\u0004\u0012\u00020+0\u001dX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010/\u001a\u000e\u0012\u0004\u0012\u00020\u0017\u0012\u0004\u0012\u0002000\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u00101\u001a\u000e\u0012\u0004\u0012\u00020\u0017\u0012\u0004\u0012\u0002000\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u00102\u001a\u0004\u0018\u000103X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u009f\u0001"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "sLAgentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "sLCaps", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;)V", "callbacks", "", "", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory$OnInventoryCallbackListener;", "caps", "db", "Lcom/lumiyaviewer/lumiya/orm/InventoryDB;", "dbExecutor", "Ljava/util/concurrent/Executor;", "executor", "Ljava/util/concurrent/ExecutorService;", "fetchCap", "", "fetchEntireInventoryRequested", "Ljava/util/concurrent/atomic/AtomicBoolean;", "fetchRequests", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryFetchRequest;", "folderEntryResultHandler", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "folderLoadingRequestHandler", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "folderLoadingResultHandler", "", "folderRequestHandler", "nextCallbackID", "Ljava/util/concurrent/atomic/AtomicInteger;", "nextFolderSubscription", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "reloadEvent", "Lcom/lumiyaviewer/lumiya/slproto/SLMessageEventListener;", "rootFolder", "rootFolderFetchNeeded", "rootFolderSubscription", "seachRunningResultHandler", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "searchProcessResultHandler", "searchRequestHandler", "searchRunningRequestHandler", "udpFetchPendingRequests", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryUDPFetchRequest;", "udpFetchRequests", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "CollectGiveableItems", "", "sLInventoryEntry", "CopyInventoryFromNotecard", "", "uuid", "uuid2", "uuid3", "runnable", "Ljava/lang/Runnable;", "CopyInventoryItem", "sLInventoryEntry2", "CopyObjectContents", "str", "i", "set", "", "function", "Lcom/google/common/base/Function;", "Ljava/lang/Void;", "CreateLinksAIS", "links", "", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory$AISLinkSpec;", "onResult", "Lkotlin/Function2;", "Lkotlin/ParameterName;", "name", "httpCode", "createdItemIds", "DeleteInventoryItem", "DeleteInventoryItemRaw", "DeleteMultiInventoryItemRaw", "list", "DoCreateInventoryItem", "i2", "str2", "onInventoryCallbackListener", "DoCreateNewFolder", "z", "DoCreateNewLandmark", "DoUpdateInventoryItem", "DoUpdateTaskInventoryItem", "sLMessageEventListener", "HandleBulkUpdateInventory", "lLSDNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "HandleCircuitReady", "HandleCloseCircuit", "HandleInventoryDescendents", "inventoryDescendents", "Lcom/lumiyaviewer/lumiya/slproto/messages/InventoryDescendents;", "HandleUpdateCreateInventoryItem", "updateCreateInventoryItem", "Lcom/lumiyaviewer/lumiya/slproto/messages/UpdateCreateInventoryItem;", "LinkInventoryItem", "MoveInventoryItem", "MoveInventoryItemRaw", "MoveTaskInventory", "RenameInventoryItem", "StartUploadingNotecardContents", "bArr", "", "onNotecardUpdatedListener", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory$OnNotecardUpdatedListener;", "TrashInventoryItem", "UpdateNotecard", "UpdateStoreInventoryItem", "UploadNotecardContents", "canMoveToTrash", "fetchNextFolder", "findSpecialFolder", "getCallingCardsFolderUUID", "getCaps", "getDatabase", "getExecutor", "getNextCallbackID", "hasAISInventoryCap", "onCopyInventoryFromNotecard", "onCopyObjectContents", "immutableSet", "Lcom/google/common/collect/ImmutableSet;", "onFetchComplete", "sLInventoryFetchRequest", "j", "", "z2", "onFetchCompleteInternal", "onNextFolderError", "th", "", "onNextFolderFetched", "onNotecardCreated", "onNotecardUpdatedExisting", "onRenameInventoryItemCallback", "onRootFolderFetched", "onStartUploadingNotecardContents", "onUpdateStoreInventoryItemCallback", "parseAISCreatedIds", "node", "updateFolderLoadingStatus", "updateSearchRunningStatus", "AISLinkSpec", "InventoryFetchException", "NoInventoryItemException", "OnInventoryCallbackListener", "OnNotecardUpdatedListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLInventory extends SLModule {
    private final Map<Integer, OnInventoryCallbackListener> callbacks;
    private final SLCaps caps;
    private final InventoryDB db;
    private final Executor dbExecutor;
    private ExecutorService executor;
    private final String fetchCap;
    private final AtomicBoolean fetchEntireInventoryRequested;
    private final Map<UUID, SLInventoryFetchRequest> fetchRequests;
    private final ResultHandler<UUID, SLInventoryEntry> folderEntryResultHandler;
    private final RequestHandler<UUID> folderLoadingRequestHandler;
    private final ResultHandler<UUID, Boolean> folderLoadingResultHandler;
    private final RequestHandler<UUID> folderRequestHandler;
    private AtomicInteger nextCallbackID;
    private final SubscriptionData<UUID, SLInventoryEntry> nextFolderSubscription;
    private final SLMessageEventListener reloadEvent;
    public SLInventoryEntry rootFolder;
    private boolean rootFolderFetchNeeded;
    private final SubscriptionData<UUID, SLInventoryEntry> rootFolderSubscription;
    private final ResultHandler<SubscriptionSingleKey, Boolean> seachRunningResultHandler;
    private final ResultHandler<SubscriptionSingleKey, Boolean> searchProcessResultHandler;
    private final RequestHandler<SubscriptionSingleKey> searchRequestHandler;
    private final RequestHandler<SubscriptionSingleKey> searchRunningRequestHandler;
    private final Map<UUID, SLInventoryUDPFetchRequest> udpFetchPendingRequests;
    private final Map<UUID, SLInventoryUDPFetchRequest> udpFetchRequests;
    private final UserManager userManager;

    /* JADX INFO: compiled from: SLInventory.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory$OnInventoryCallbackListener;", "", "onInventoryCallback", "", "sLInventoryEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnInventoryCallbackListener {
        void onInventoryCallback(SLInventoryEntry sLInventoryEntry);
    }

    /* JADX INFO: compiled from: SLInventory.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\bf\u0018\u00002\u00020\u0001J\u001c\u0010\u0002\u001a\u00020\u00032\b\u0010\u0004\u001a\u0004\u0018\u00010\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007H&¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory$OnNotecardUpdatedListener;", "", "onNotecardUpdated", "", "sLInventoryEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "str", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnNotecardUpdatedListener {
        void onNotecardUpdated(SLInventoryEntry sLInventoryEntry, String str);
    }

    /* JADX INFO: compiled from: SLInventory.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory$InventoryFetchException;", "Ljava/io/IOException;", "str", "", "(Ljava/lang/String;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class InventoryFetchException extends IOException {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public InventoryFetchException(String str) {
            super(str);
            Intrinsics.checkNotNullParameter(str, "str");
        }
    }

    /* JADX INFO: compiled from: SLInventory.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u0000 \t2\u00060\u0001j\u0002`\u0002:\u0001\tB\u000f\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005B\u000f\b\u0016\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\b¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory$NoInventoryItemException;", "Ljava/lang/Exception;", "Lkotlin/Exception;", "j", "", "(J)V", "uuid", "Ljava/util/UUID;", "(Ljava/util/UUID;)V", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class NoInventoryItemException extends Exception {
        private static final long serialVersionUID = 1;

        public NoInventoryItemException(long j) {
            super("Inventory item " + j + " not found");
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public NoInventoryItemException(UUID uuid) {
            super("Inventory item " + uuid + " not found");
            Intrinsics.checkNotNullParameter(uuid, "uuid");
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLInventory(SLAgentCircuit sLAgentCircuit, SLCaps sLCaps) {
        super(sLAgentCircuit);
        ResultHandler<UUID, SLInventoryEntry> resultHandlerAttachRequestHandler;
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
        Intrinsics.checkNotNullParameter(sLCaps, "sLCaps");
        Map<Integer, OnInventoryCallbackListener> mapSynchronizedMap = Collections.synchronizedMap(new HashMap());
        Intrinsics.checkNotNullExpressionValue(mapSynchronizedMap, "synchronizedMap(...)");
        this.callbacks = mapSynchronizedMap;
        this.fetchEntireInventoryRequested = new AtomicBoolean(false);
        this.fetchRequests = new ConcurrentHashMap();
        this.nextCallbackID = new AtomicInteger(1);
        Map<UUID, SLInventoryUDPFetchRequest> mapSynchronizedMap2 = Collections.synchronizedMap(new HashMap());
        Intrinsics.checkNotNullExpressionValue(mapSynchronizedMap2, "synchronizedMap(...)");
        this.udpFetchPendingRequests = mapSynchronizedMap2;
        Map<UUID, SLInventoryUDPFetchRequest> mapSynchronizedMap3 = Collections.synchronizedMap(new HashMap());
        Intrinsics.checkNotNullExpressionValue(mapSynchronizedMap3, "synchronizedMap(...)");
        this.udpFetchRequests = mapSynchronizedMap3;
        this.userManager = UserManager.INSTANCE.getUserManager(sLAgentCircuit.getAgentUUID());
        this.db = this.userManager != null ? this.userManager.getInventoryManager().getDatabase() : null;
        this.caps = sLCaps;
        this.fetchCap = sLCaps.getCapability(SLCaps.SLCapability.FetchInventoryDescendents2);
        this.dbExecutor = this.userManager != null ? this.userManager.getInventoryManager().getExecutor() : null;
        this.folderLoadingRequestHandler = new SimpleRequestHandler<UUID>() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(UUID uuid) {
                Intrinsics.checkNotNullParameter(uuid, "uuid");
                SLInventory.this.updateFolderLoadingStatus(uuid);
            }
        };
        this.searchRunningRequestHandler = new SimpleRequestHandler<SubscriptionSingleKey>() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.2
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(SubscriptionSingleKey subscriptionSingleKey) {
                Intrinsics.checkNotNullParameter(subscriptionSingleKey, "subscriptionSingleKey");
                SLInventory.this.updateSearchRunningStatus();
            }
        };
        this.folderRequestHandler = new RequestHandler<UUID>() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.3
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(UUID uuid) {
                SLInventoryFetchRequest fetchRequest;
                Intrinsics.checkNotNullParameter(uuid, "uuid");
                try {
                    Debug.Printf("Inventory: folderRequestHandler: folderId = '%s'", uuid);
                    if (SLInventory.this.fetchCap != null) {
                        fetchRequest = new SLInventoryHTTPFetchRequest(SLInventory.this, uuid, SLInventory.this.fetchCap);
                    } else {
                        fetchRequest = new SLInventoryUDPFetchRequest(SLInventory.this, uuid);
                    }
                    SLInventory.this.fetchRequests.put(uuid, fetchRequest);
                    SLInventory.this.updateFolderLoadingStatus(uuid);
                    fetchRequest.start();
                } catch (NoInventoryItemException e) {
                    Debug.Warning(e);
                }
            }

            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequestCancelled(UUID uuid) {
                Intrinsics.checkNotNullParameter(uuid, "uuid");
                SLInventoryFetchRequest fetchRequest = (SLInventoryFetchRequest) SLInventory.this.fetchRequests.remove(uuid);
                SLInventory.this.updateFolderLoadingStatus(uuid);
                if (fetchRequest != null) {
                    fetchRequest.cancel();
                }
            }
        };
        this.searchRequestHandler = new RequestHandler<SubscriptionSingleKey>() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.4
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(SubscriptionSingleKey subscriptionSingleKey) {
                Intrinsics.checkNotNullParameter(subscriptionSingleKey, "subscriptionSingleKey");
                SLInventory.this.fetchEntireInventoryRequested.set(true);
                SLInventory.this.fetchNextFolder();
            }

            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequestCancelled(SubscriptionSingleKey subscriptionSingleKey) {
                Intrinsics.checkNotNullParameter(subscriptionSingleKey, "subscriptionSingleKey");
                SLInventory.this.fetchEntireInventoryRequested.set(false);
                SLInventory.this.updateSearchRunningStatus();
            }
        };
        this.reloadEvent = new SLMessageEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.5
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                SLInventory.this.getEventBus().publish(new SLInventoryUpdatedEvent(null, null, true));
            }

            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageTimeout(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
            }
        };
        if (this.userManager != null) {
            this.userManager.getInventoryManager().setCurrentSessionID(sLAgentCircuit.getAuthReply().sessionID);
            this.userManager.getInventoryManager().setRootFolder(sLAgentCircuit.getAuthReply().inventoryRoot);
        }
        try {
            if (this.db != null) {
                Debug.Printf("Inventory: creating root folder with folderUUID %s", String.valueOf(sLAgentCircuit.getAuthReply().inventoryRoot));
                InventoryDB inventoryDB = this.db;
                UUID uuid = sLAgentCircuit.getAuthReply().inventoryRoot;
                Intrinsics.checkNotNull(uuid);
                this.rootFolder = inventoryDB.findEntryOrCreate(uuid);
                SLInventoryEntry sLInventoryEntry = this.rootFolder;
                Intrinsics.checkNotNull(sLInventoryEntry);
                if (sLInventoryEntry.get_id() == 0) {
                    SLInventoryEntry sLInventoryEntry2 = this.rootFolder;
                    Intrinsics.checkNotNull(sLInventoryEntry2);
                    sLInventoryEntry2.name = "Inventory";
                    SLInventoryEntry sLInventoryEntry3 = this.rootFolder;
                    Intrinsics.checkNotNull(sLInventoryEntry3);
                    sLInventoryEntry3.isFolder = true;
                    SLInventoryEntry sLInventoryEntry4 = this.rootFolder;
                    Intrinsics.checkNotNull(sLInventoryEntry4);
                    sLInventoryEntry4.parent_id = 0L;
                    SLInventoryEntry sLInventoryEntry5 = this.rootFolder;
                    Intrinsics.checkNotNull(sLInventoryEntry5);
                    sLInventoryEntry5.agentUUID = sLAgentCircuit.getCircuitInfo().agentID;
                    InventoryDB inventoryDB2 = this.db;
                    SLInventoryEntry sLInventoryEntry6 = this.rootFolder;
                    Intrinsics.checkNotNull(sLInventoryEntry6);
                    inventoryDB2.saveEntry(sLInventoryEntry6);
                    this.rootFolderFetchNeeded = true;
                }
            }
            Debug.Printf("Inventory: ready.", new Object[0]);
        } catch (DBObject.DatabaseBindingException e) {
            Debug.Warning(e);
        }
        if (this.userManager != null) {
            resultHandlerAttachRequestHandler = this.userManager.getInventoryManager().getFolderRequestSource().attachRequestHandler(this.folderRequestHandler);
        } else {
            resultHandlerAttachRequestHandler = null;
        }
        this.folderEntryResultHandler = resultHandlerAttachRequestHandler;
        if (this.userManager == null) {
            this.folderLoadingResultHandler = null;
            this.searchProcessResultHandler = null;
            this.nextFolderSubscription = null;
            this.seachRunningResultHandler = null;
            this.rootFolderSubscription = null;
            return;
        }
        RequestSource<UUID, Boolean> folderLoadingRequestSource = this.userManager.getInventoryManager().getFolderLoadingRequestSource();
        Executor executor = this.dbExecutor;
        Intrinsics.checkNotNull(executor);
        this.folderLoadingResultHandler = folderLoadingRequestSource.attachRequestHandler(new AsyncRequestHandler(executor, this.folderLoadingRequestHandler));
        SubscriptionPool<SubscriptionSingleKey, Boolean> searchRunning = this.userManager.getInventoryManager().getSearchRunning();
        Executor executor2 = this.dbExecutor;
        Intrinsics.checkNotNull(executor2);
        this.seachRunningResultHandler = searchRunning.attachRequestHandler(new AsyncRequestHandler(executor2, this.searchRunningRequestHandler));
        RequestSource<SubscriptionSingleKey, Boolean> searchProcessRequestSource = this.userManager.getInventoryManager().getSearchProcessRequestSource();
        Executor executor3 = this.dbExecutor;
        Intrinsics.checkNotNull(executor3);
        this.searchProcessResultHandler = searchProcessRequestSource.attachRequestHandler(new AsyncRequestHandler(executor3, this.searchRequestHandler));
        this.nextFolderSubscription = new SubscriptionData<>(this.dbExecutor, new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory$$ExternalSyntheticLambda3
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                SLInventory._init_$lambda$0(SLInventory.this, (SLInventoryEntry) obj);
            }
        }, new Subscription.OnError() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory$$ExternalSyntheticLambda4
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnError
            public final void onError(Throwable th) {
                SLInventory._init_$lambda$1(SLInventory.this, th);
            }
        });
        this.rootFolderSubscription = this.rootFolderFetchNeeded ? new SubscriptionData<>(this.dbExecutor, new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory$$ExternalSyntheticLambda5
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                SLInventory._init_$lambda$2(SLInventory.this, (SLInventoryEntry) obj);
            }
        }, null, 4, null) : null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$0(SLInventory this$0, SLInventoryEntry entry) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(entry, "entry");
        this$0.onNextFolderFetched(entry);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$1(SLInventory this$0, Throwable th) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(th, "th");
        this$0.onNextFolderError(th);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$2(SLInventory this$0, SLInventoryEntry entry) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(entry, "entry");
        this$0.onRootFolderFetched(entry);
    }

    private final void DoCreateInventoryItem(UUID uuid, int i, int i2, String str, String str2, OnInventoryCallbackListener onInventoryCallbackListener) {
        CreateInventoryItem createInventoryItem = new CreateInventoryItem();
        createInventoryItem.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        createInventoryItem.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        createInventoryItem.InventoryBlock_Field.CallbackID = getNextCallbackID();
        createInventoryItem.InventoryBlock_Field.FolderID = uuid;
        createInventoryItem.InventoryBlock_Field.TransactionID = new UUID(0L, 0L);
        createInventoryItem.InventoryBlock_Field.NextOwnerMask = Integer.MAX_VALUE;
        createInventoryItem.InventoryBlock_Field.Type = i;
        createInventoryItem.InventoryBlock_Field.InvType = i2;
        createInventoryItem.InventoryBlock_Field.Name = SLMessage.INSTANCE.stringToVariableOEM(str);
        createInventoryItem.InventoryBlock_Field.Description = SLMessage.INSTANCE.stringToVariableOEM(str2);
        this.callbacks.put(Integer.valueOf(createInventoryItem.InventoryBlock_Field.CallbackID), onInventoryCallbackListener);
        createInventoryItem.setReliable(true);
        SendMessage(createInventoryItem);
    }

    private final void DoUpdateInventoryItem(final SLInventoryEntry sLInventoryEntry, final OnInventoryCallbackListener onInventoryCallbackListener) {
        UpdateInventoryItem updateInventoryItem = new UpdateInventoryItem();
        updateInventoryItem.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        updateInventoryItem.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        updateInventoryItem.AgentData_Field.TransactionID = UUID.randomUUID();
        UpdateInventoryItem.InventoryData inventoryData = new UpdateInventoryItem.InventoryData();
        inventoryData.ItemID = sLInventoryEntry.uuid;
        inventoryData.FolderID = sLInventoryEntry.parentUUID;
        inventoryData.CallbackID = 0;
        inventoryData.CreatorID = sLInventoryEntry.creatorUUID;
        inventoryData.OwnerID = sLInventoryEntry.ownerUUID;
        inventoryData.GroupID = sLInventoryEntry.groupUUID;
        inventoryData.BaseMask = sLInventoryEntry.baseMask;
        inventoryData.OwnerMask = sLInventoryEntry.ownerMask;
        inventoryData.GroupMask = sLInventoryEntry.groupMask;
        inventoryData.EveryoneMask = sLInventoryEntry.everyoneMask;
        inventoryData.NextOwnerMask = sLInventoryEntry.nextOwnerMask;
        inventoryData.GroupOwned = sLInventoryEntry.isGroupOwned;
        inventoryData.TransactionID = new UUID(0L, 0L);
        inventoryData.Type = sLInventoryEntry.assetType;
        inventoryData.InvType = sLInventoryEntry.invType;
        inventoryData.Flags = sLInventoryEntry.flags;
        inventoryData.SaleType = sLInventoryEntry.saleType;
        inventoryData.SalePrice = sLInventoryEntry.salePrice;
        inventoryData.Name = SLMessage.INSTANCE.stringToVariableOEM(sLInventoryEntry.name);
        inventoryData.Description = SLMessage.INSTANCE.stringToVariableUTF(sLInventoryEntry.description);
        inventoryData.CreationDate = sLInventoryEntry.creationDate;
        inventoryData.CRC = 0;
        updateInventoryItem.InventoryData_Fields.add(inventoryData);
        updateInventoryItem.setReliable(true);
        Debug.Printf("Update inventory callback %d", Integer.valueOf(inventoryData.CallbackID));
        updateInventoryItem.setEventListener(new SLMessageEventListener.SLMessageBaseEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.DoUpdateInventoryItem.1
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener.SLMessageBaseEventListener, com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                super.onMessageAcknowledged(sLMessage);
                onInventoryCallbackListener.onInventoryCallback(sLInventoryEntry);
            }
        });
        SendMessage(updateInventoryItem);
    }

    private final void DoUpdateTaskInventoryItem(SLInventoryEntry sLInventoryEntry, int i, SLMessageEventListener sLMessageEventListener) {
        UpdateTaskInventory updateTaskInventory = new UpdateTaskInventory();
        updateTaskInventory.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        updateTaskInventory.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        updateTaskInventory.UpdateData_Field.LocalID = i;
        updateTaskInventory.UpdateData_Field.Key = 0;
        UpdateTaskInventory.InventoryData inventoryData = updateTaskInventory.InventoryData_Field;
        inventoryData.ItemID = sLInventoryEntry.uuid;
        inventoryData.FolderID = sLInventoryEntry.parentUUID;
        inventoryData.CreatorID = sLInventoryEntry.creatorUUID;
        inventoryData.OwnerID = sLInventoryEntry.ownerUUID;
        inventoryData.GroupID = sLInventoryEntry.groupUUID;
        inventoryData.BaseMask = sLInventoryEntry.baseMask;
        inventoryData.OwnerMask = sLInventoryEntry.ownerMask;
        inventoryData.GroupMask = sLInventoryEntry.groupMask;
        inventoryData.EveryoneMask = sLInventoryEntry.everyoneMask;
        inventoryData.NextOwnerMask = sLInventoryEntry.nextOwnerMask;
        inventoryData.GroupOwned = sLInventoryEntry.isGroupOwned;
        inventoryData.TransactionID = new UUID(0L, 0L);
        inventoryData.Type = sLInventoryEntry.assetType;
        inventoryData.InvType = sLInventoryEntry.invType;
        inventoryData.Flags = sLInventoryEntry.flags;
        inventoryData.SaleType = sLInventoryEntry.saleType;
        inventoryData.SalePrice = sLInventoryEntry.salePrice;
        inventoryData.Name = SLMessage.INSTANCE.stringToVariableOEM(sLInventoryEntry.name);
        inventoryData.Description = SLMessage.INSTANCE.stringToVariableUTF(sLInventoryEntry.description);
        inventoryData.CreationDate = sLInventoryEntry.creationDate;
        inventoryData.CRC = 0;
        updateTaskInventory.setReliable(true);
        updateTaskInventory.setEventListener(sLMessageEventListener);
        SendMessage(updateTaskInventory);
    }

    /* BUILD 9.181 add-to-contents (Firestorm
     * LLViewerObject::updateInventory parity):
     * one reliable UpdateTaskInventory, Key 0
     * (TASK_INVENTORY_ITEM_KEY, the same key the
     * existing contents-save path sends), LocalID
     * = linkset root, InventoryData packed from a
     * clone whose FolderID is the object UUID --
     * Firestorm constructs the task item with
     * parent = object id before packMessage, so
     * the agent entry itself is never mutated.
     * On ack, refresh the object's contents and
     * the source folder (a no-copy item leaves
     * agent inventory sim-side). Nothing is
     * removed locally first: if the sim refuses
     * (no modify/transfer permission), its alert
     * explains and the item stays put. */
    public final void AddToTaskInventory9181(
            final SLInventoryEntry entry, final int localID,
            java.util.UUID objectUUID) {
        Intrinsics.checkNotNullParameter(entry, "entry");
        SLInventoryEntry task = new SLInventoryEntry();
        task.uuid = entry.uuid;
        task.parentUUID = objectUUID;
        task.creatorUUID = entry.creatorUUID;
        task.ownerUUID = entry.ownerUUID;
        task.groupUUID = entry.groupUUID;
        task.baseMask = entry.baseMask;
        task.ownerMask = entry.ownerMask;
        task.groupMask = entry.groupMask;
        task.everyoneMask = entry.everyoneMask;
        task.nextOwnerMask = entry.nextOwnerMask;
        task.isGroupOwned = entry.isGroupOwned;
        task.assetType = entry.assetType;
        task.invType = entry.invType;
        task.flags = entry.flags;
        task.saleType = entry.saleType;
        task.salePrice = entry.salePrice;
        task.name = entry.name;
        task.description = entry.description;
        task.creationDate = entry.creationDate;
        final java.util.UUID sourceFolder = entry.parentUUID;
        DoUpdateTaskInventoryItem(task, localID,
                new SLMessageEventListener
                        .SLMessageBaseEventListener() {
                    @Override
                    public void onMessageAcknowledged(
                            SLMessage sLMessage) {
                        Intrinsics.checkNotNullParameter(
                                sLMessage, "sLMessage");
                        UserManager userManager =
                                SLInventory.this.userManager;
                        if (userManager == null) {
                            return;
                        }
                        userManager.getObjectsManager()
                                .requestTaskInventoryUpdate(
                                        localID);
                        if (sourceFolder != null) {
                            userManager.getInventoryManager()
                                    .requestFolderUpdate(
                                            sourceFolder);
                        }
                    }
                });
        com.lumiyaviewer.lumiya.render.Perf9181
                .contentsAdd9181++;
        if (!entry.isCopyable()) {
            com.lumiyaviewer.lumiya.render.Perf9181
                    .contentsNoCopy9181++;
        }
    }

    public final void MoveTaskInventory(UUID uuid, int i, UUID uuid2) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        MoveTaskInventory moveTaskInventory = new MoveTaskInventory();
        moveTaskInventory.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        moveTaskInventory.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        moveTaskInventory.AgentData_Field.FolderID = uuid;
        moveTaskInventory.InventoryData_Field.LocalID = i;
        moveTaskInventory.InventoryData_Field.ItemID = uuid2;
        moveTaskInventory.setReliable(true);
        SendMessage(moveTaskInventory);
    }

    /* BUILD 9.182 Take one item out of a rezzed
     * object's contents into agent inventory
     * (Firestorm LLViewerObject::moveInventory):
     * one reliable MoveTaskInventory to the
     * item type's special folder (Objects folder
     * fallback). Copyable items stay in the
     * object and a copy lands in inventory;
     * no-copy items move out -- the sim does
     * both, nothing is removed locally first,
     * and a permission refusal surfaces as the
     * sim alert. This is not RemoveTaskInventory
     * (that deletes from the object). Returns
     * false, sending nothing, when no destination
     * folder is known yet. */
    public final boolean TakeFromTaskInventory9182(
            SLInventoryEntry entry, final int localID) {
        if (entry == null || entry.uuid == null) {
            return false;
        }
        java.util.UUID folder = null;
        try {
            int folderType = SLAssetType.INSTANCE
                    .getByType(entry.assetType)
                    .getSpecialFolderType();
            if (folderType >= 0) {
                folder = findSpecialFolder(folderType);
            }
            if (folder == null) {
                folder = findSpecialFolder(6);
            }
        } catch (Exception e9182) {
            Debug.Warning(e9182);
            folder = null;
        }
        if (folder == null) {
            return false;
        }
        MoveTaskInventory(folder, localID, entry.uuid);
        com.lumiyaviewer.lumiya.render.Perf9182
                .contentsTake9182++;
        UserManager userManager = this.userManager;
        if (userManager != null) {
            userManager.getObjectsManager()
                    .requestTaskInventoryUpdate(localID);
            userManager.getInventoryManager()
                    .requestFolderUpdate(folder);
        }
        return true;
    }

    public final void StartUploadingNotecardContents(final SLInventoryEntry sLInventoryEntry, final UUID uuid, final boolean z, final byte[] bArr, final OnNotecardUpdatedListener onNotecardUpdatedListener) {
        GenericHTTPExecutor.INSTANCE.getInstance().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                try {
                    SLInventory.StartUploadingNotecardContents$lambda$3(SLInventory.this, sLInventoryEntry, bArr, uuid, z, onNotecardUpdatedListener);
                } catch (Throwable th) {
                    throw new RuntimeException(th);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void StartUploadingNotecardContents$lambda$3(SLInventory this$0, SLInventoryEntry $sLInventoryEntry, byte[] $bArr, UUID $uuid, boolean $z, OnNotecardUpdatedListener $onNotecardUpdatedListener) throws Throwable {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onStartUploadingNotecardContents($sLInventoryEntry, $bArr, $uuid, $z, $onNotecardUpdatedListener);
    }

    private final String UploadNotecardContents(SLInventoryEntry sLInventoryEntry, UUID uuid, boolean z, byte[] bArr) throws Throwable {
        String capabilityOrThrow;
        boolean isScript;
        Throwable thShared = null;
        Exception eShared = null;
        try {
            LLSDXMLRequest lLSDXMLRequest = new LLSDXMLRequest();
            try {
                if (z) {
                    isScript = true;
                    capabilityOrThrow = getCaps().getCapabilityOrThrow(uuid == null ? SLCaps.SLCapability.UpdateScriptAgent : SLCaps.SLCapability.UpdateScriptTask);
                } else {
                    capabilityOrThrow = getCaps().getCapabilityOrThrow(uuid == null ? SLCaps.SLCapability.UpdateNotecardAgentInventory : SLCaps.SLCapability.UpdateNotecardTaskInventory);
                    isScript = false;
                }
                ImmutableMap.Builder builder = ImmutableMap.builder();
                UUID uuid2 = sLInventoryEntry.uuid;
                Intrinsics.checkNotNull(uuid2);
                builder.put("item_id", new LLSDUUID(uuid2));
                if (uuid != null) {
                    builder.put("task_id", new LLSDUUID(uuid));
                }
                if (isScript) {
                    builder.put(TypedValues.AttributesType.S_TARGET, new LLSDString("mono"));
                    if (uuid != null) {
                        builder.put("is_script_running", new com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBoolean(true)); /* BUILD 9.174: Firestorm sends a boolean; an integer is a type error server-side. */
                    }
                }
                ImmutableMap immutableMapBuild = builder.build();
                Intrinsics.checkNotNullExpressionValue(immutableMapBuild, "build(...)");
                LLSDMap lLSDMap = new LLSDMap(immutableMapBuild);
                Debug.Log("Notecard upload request: Initial uploader request: " + lLSDMap.serializeToXML());
                LLSDNode performRequest = lLSDXMLRequest.PerformRequest(capabilityOrThrow, lLSDMap);
                Debug.Log("Notecard upload request: Initial uploader reply: " + performRequest.serializeToXML());
                String asString = performRequest.byKey("uploader").asString();
                if (asString != null) {
                    asString = SLCaps.INSTANCE.repairURL(capabilityOrThrow, asString);
                }
                /* BUILD 9.174: an error reply carries no
                 * uploader. Posting to "" made OkHttp
                 * throw IllegalArgumentException past
                 * every catch below, killing the upload
                 * thread with the editor stuck saving.
                 * Report the upload failure instead. */
                if (asString == null || asString.isEmpty()) {
                    Debug.Log("Notecard upload request: no uploader in reply");
                    return "Failed to upload inventory asset";
                }
                OkHttpClient okHttpClient = SLHTTPSConnection.INSTANCE.getOkHttpClient();
                Request.Builder builder2 = new Request.Builder();
                String str = null;
                try {
                    String str2 = Strings.nullToEmpty(asString);
                    Intrinsics.checkNotNullExpressionValue(str2, "nullToEmpty(...)");
                    Response execute = okHttpClient.newCall(builder2.url(str2).post(RequestBody.create(bArr, MediaType.parse("application/vnd.ll.notecard"))).header(HttpHeaders.ACCEPT, "application/llsd+xml").build()).execute();
                    try {
                        try {
                            if (!execute.isSuccessful()) {
                                throw new IOException("Response error code " + execute.code());
                            }
                            LLSDNode.Companion companion = LLSDNode.INSTANCE;
                            ResponseBody responseBodyBody = execute.body();
                            Intrinsics.checkNotNull(responseBodyBody);
                            LLSDNode parseXML = companion.parseXML(responseBodyBody.byteStream(), null);
                            Debug.Log("upload reply: " + parseXML.serializeToXML());
                            String asString2 = parseXML.byKey("state").asString();
                            UUID asUUID = parseXML.byKey("new_asset").asUUID();
                            /* BUILD 9.182 save-revert fix:
                             * only state "complete" is a
                             * saved upload (Firestorm
                             * llviewerassetupload.cpp).
                             * Any other state used to fall
                             * through with str == null,
                             * which the editor reads as
                             * success, so a sim-side
                             * refusal looked saved and
                             * reverted on reopen. Report
                             * it as the failure it is. */
                            if (!com.lumiyaviewer.lumiya.render.Perf9182.uploadComplete9182(asString2)) {
                                com.lumiyaviewer.lumiya.render.Perf9182.saveStateFail9182++;
                                Debug.Log("Notecard upload request: upload state not complete: " + asString2);
                                execute.close();
                                return "Failed to save contents (upload state: "
                                        + (asString2 != null ? asString2 : "none") + ")";
                            }
                            {
                                /* BUILD 9.182: adopt the new
                                 * asset id in memory for task
                                 * items too (Firestorm
                                 * finishTaskUpload setAssetId);
                                 * without it, reopening fetched
                                 * the old asset and showed the
                                 * unedited text. */
                                if (asUUID != null) {
                                    sLInventoryEntry.assetUUID = asUUID;
                                }
                                if (uuid == null) {
                                    InventoryDB inventoryDB = this.db;
                                    UUID uuid3 = sLInventoryEntry.uuid;
                                    if (inventoryDB != null && uuid3 != null) {
                                        SLInventoryEntry findEntry = inventoryDB.findEntry(uuid3);
                                        if (findEntry != null) {
                                            findEntry.assetUUID = asUUID;
                                            this.db.saveEntry(findEntry);
                                        }
                                    }
                                    UserManager userManager = this.userManager;
                                    UUID uuid4 = sLInventoryEntry.parentUUID;
                                    if (userManager != null && uuid4 != null) {
                                        userManager.getInventoryManager().requestFolderUpdate(uuid4);
                                    }
                                }
                                if (parseXML.keyExists("compiled") && !parseXML.byKey("compiled").asBoolean()) {
                                    if (parseXML.keyExists("errors")) {
                                        LLSDNode byKey = parseXML.byKey("errors");
                                        String result = "";
                                        for (int i = 0; i < byKey.getCount(); i++) {
                                            if (i != 0) {
                                                result = result + "; ";
                                            }
                                            result = result + byKey.byIndex(i).asString();
                                        }
                                        str = result.isEmpty()
                                                ? "Script failed to compile" : result;
                                    } else {
                                        str = "Script failed to compile";
                                    }
                                }
                            }
                            execute.close();
                            return str;
                        } catch (Throwable th) {
                            th = th;
                        }
                    } catch (Throwable th2) {
                        thShared = th2;
                    }
                    execute.close();
                    throw thShared;
                } catch (DBObject.DatabaseBindingException e) {
                    e = e;
                    Debug.Warning(e);
                    return "Failed to upload inventory asset";
                } catch (SLCaps.NoSuchCapabilityException e2) {
                    eShared = e2;
                    Debug.Warning(eShared);
                    return "Failed to upload inventory asset";
                } catch (LLSDException e3) {
                    eShared = e3;
                    Debug.Warning(eShared);
                    return "Failed to upload inventory asset";
                } catch (IOException e4) {
                    eShared = e4;
                    Debug.Warning(eShared);
                    return "Failed to upload inventory asset";
                }
            } catch (DBObject.DatabaseBindingException e5) {
                eShared = e5;
            } catch (SLCaps.NoSuchCapabilityException e6) {
                eShared = e6;
            } catch (LLSDException e7) {
                eShared = e7;
            } catch (IOException e8) {
                eShared = e8;
            }
        } catch (DBObject.DatabaseBindingException e9) {
            eShared = e9;
        } catch (SLCaps.NoSuchCapabilityException e10) {
            eShared = e10;
        } catch (LLSDException e11) {
            eShared = e11;
        } catch (IOException e12) {
            eShared = e12;
        }
        Debug.Warning(eShared);
        return "Failed to upload inventory asset";
    }

    public final void fetchNextFolder() {
        if (!this.fetchEntireInventoryRequested.get()) {
            updateSearchRunningStatus();
            return;
        }
        UUID uuid = getCircuitInfoField().sessionID;
        try {
            InventoryDB inventoryDB = this.db;
            Intrinsics.checkNotNull(inventoryDB);
            Intrinsics.checkNotNull(uuid);
            Cursor query = inventoryDB.getDb().query(InventoryEntryDBObject.tableName, new String[]{"uuid_high", "uuid_low"}, "isFolder AND (sessionID_high != ? OR sessionID_low != ?)", new String[]{Long.toString(uuid.getMostSignificantBits()), Long.toString(uuid.getLeastSignificantBits())}, null, null, null, "1");
            if (query.moveToFirst()) {
                UUID uuid2 = UUIDPool.INSTANCE.getUUID(query.getLong(0), query.getLong(1));
                Debug.Printf("InventorySearch: fetching next folder: %s", uuid2);
                SubscriptionData<UUID, SLInventoryEntry> subscriptionData = this.nextFolderSubscription;
                Intrinsics.checkNotNull(subscriptionData);
                UserManager userManager = this.userManager;
                Intrinsics.checkNotNull(userManager);
                subscriptionData.subscribe(userManager.getInventoryManager().getFolderEntryPool(), uuid2);
                updateSearchRunningStatus();
            } else {
                Debug.Printf("InventorySearch: no more folders to fetch", new Object[0]);
                ResultHandler<SubscriptionSingleKey, Boolean> resultHandler = this.searchProcessResultHandler;
                Intrinsics.checkNotNull(resultHandler);
                resultHandler.onResultData(SubscriptionSingleKey.Value, true);
                SubscriptionData<UUID, SLInventoryEntry> subscriptionData2 = this.nextFolderSubscription;
                Intrinsics.checkNotNull(subscriptionData2);
                subscriptionData2.unsubscribe();
                updateSearchRunningStatus();
            }
            query.close();
        } catch (Exception e) {
            Debug.Printf("InventorySearch: error while fetching folders", new Object[0]);
            Debug.Warning(e);
            this.fetchEntireInventoryRequested.set(false);
            ResultHandler<SubscriptionSingleKey, Boolean> resultHandler2 = this.searchProcessResultHandler;
            Intrinsics.checkNotNull(resultHandler2);
            resultHandler2.onResultError(SubscriptionSingleKey.Value, e);
            SubscriptionData<UUID, SLInventoryEntry> subscriptionData3 = this.nextFolderSubscription;
            Intrinsics.checkNotNull(subscriptionData3);
            subscriptionData3.unsubscribe();
            updateSearchRunningStatus();
        }
    }

    private final int getNextCallbackID() {
        return this.nextCallbackID.getAndIncrement();
    }

    public final void onNextFolderError(Throwable th) {
        Intrinsics.checkNotNullParameter(th, "th");
        fetchNextFolder();
    }

    public final void onNextFolderFetched(SLInventoryEntry sLInventoryEntry) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        if (Objects.equal(sLInventoryEntry.sessionID, getCircuitInfoField().sessionID)) {
            fetchNextFolder();
        }
    }

    public final void onRootFolderFetched(SLInventoryEntry sLInventoryEntry) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        this.rootFolderFetchNeeded = false;
        SubscriptionData<UUID, SLInventoryEntry> subscriptionData = this.rootFolderSubscription;
        if (subscriptionData != null) {
            subscriptionData.unsubscribe();
        }
        Debug.Printf("Inventory: Fetched root folder.", new Object[0]);
    }

    public final void updateFolderLoadingStatus(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        if (this.folderLoadingResultHandler != null) {
            this.folderLoadingResultHandler.onResultData(uuid, Boolean.valueOf(this.fetchRequests.containsKey(uuid)));
        }
    }

    public final void updateSearchRunningStatus() {
        SubscriptionData<UUID, SLInventoryEntry> subscriptionData;
        if (this.seachRunningResultHandler != null) {
            ResultHandler<SubscriptionSingleKey, Boolean> resultHandler = this.seachRunningResultHandler;
            SubscriptionSingleKey subscriptionSingleKey = SubscriptionSingleKey.Value;
            boolean zIsSubscribed = false;
            if (this.fetchEntireInventoryRequested.get() && (subscriptionData = this.nextFolderSubscription) != null) {
                zIsSubscribed = subscriptionData.isSubscribed();
            }
            resultHandler.onResultData(subscriptionSingleKey, Boolean.valueOf(zIsSubscribed));
        }
    }

    public final Collection<SLInventoryEntry> CollectGiveableItems(SLInventoryEntry sLInventoryEntry) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        ArrayList arrayList = new ArrayList();
        SLInventoryEntry.Companion companion = SLInventoryEntry.INSTANCE;
        InventoryDB inventoryDB = this.db;
        Intrinsics.checkNotNull(inventoryDB);
        SQLiteDatabase db = inventoryDB.getDb();
        String string = Long.toString(sLInventoryEntry.get_id());
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        Cursor query = companion.query(db, "parent_id = ?", new String[]{string}, (String) null);
        if (query != null) {
            while (query.moveToNext()) {
                SLInventoryEntry entry = new SLInventoryEntry(query);
                if (entry.isFolder) {
                    arrayList.add(entry);
                    arrayList.addAll(CollectGiveableItems(entry));
                } else if ((entry.baseMask & entry.ownerMask & 8192) != 0) {
                    arrayList.add(entry);
                }
            }
            query.close();
        }
        return arrayList;
    }

    public final void CopyInventoryFromNotecard(final UUID uuid, final UUID uuid2, final UUID uuid3, final Runnable runnable) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        Intrinsics.checkNotNullParameter(uuid3, "uuid3");
        GenericHTTPExecutor.INSTANCE.getInstance().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                SLInventory.CopyInventoryFromNotecard$lambda$4(SLInventory.this, uuid, uuid2, uuid3, runnable);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void CopyInventoryFromNotecard$lambda$4(SLInventory this$0, UUID uuid, UUID uuid2, UUID uuid3, Runnable $runnable) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(uuid, "$uuid");
        Intrinsics.checkNotNullParameter(uuid2, "$uuid2");
        Intrinsics.checkNotNullParameter(uuid3, "$uuid3");
        this$0.onCopyInventoryFromNotecard(uuid, uuid2, uuid3, $runnable);
    }

    public final void CopyInventoryItem(SLInventoryEntry sLInventoryEntry, SLInventoryEntry sLInventoryEntry2) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        Intrinsics.checkNotNullParameter(sLInventoryEntry2, "sLInventoryEntry2");
        CopyInventoryItem copyInventoryItem = new CopyInventoryItem();
        copyInventoryItem.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        copyInventoryItem.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        CopyInventoryItem.InventoryData inventoryData = new CopyInventoryItem.InventoryData();
        inventoryData.CallbackID = getNextCallbackID();
        inventoryData.OldAgentID = sLInventoryEntry.agentUUID;
        inventoryData.OldItemID = sLInventoryEntry.uuid;
        inventoryData.NewFolderID = sLInventoryEntry2.uuid;
        inventoryData.NewName = SLMessage.INSTANCE.stringToVariableOEM(sLInventoryEntry.name);
        copyInventoryItem.InventoryData_Fields.add(inventoryData);
        copyInventoryItem.setReliable(true);
        SendMessage(copyInventoryItem);
    }

    public final void CopyObjectContents(final String str, final int i, Set<UUID> set, final Function<UUID, Void> function) {
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(set, "set");
        Intrinsics.checkNotNullParameter(function, "function");
        if (this.rootFolder == null) {
            function.apply(null);
            return;
        }
        final ImmutableSet copyOf = ImmutableSet.copyOf((Collection) set);
        Executor executor = this.dbExecutor;
        Intrinsics.checkNotNull(executor);
        executor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                SLInventory.CopyObjectContents$lambda$5(SLInventory.this, str, copyOf, i, function);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void CopyObjectContents$lambda$5(SLInventory this$0, String str, ImmutableSet $copyOf, int $i, Function function) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(str, "$str");
        Intrinsics.checkNotNullParameter(function, "$function");
        Intrinsics.checkNotNull($copyOf);
        this$0.onCopyObjectContents(str, $copyOf, $i, function);
    }

    public final void DeleteInventoryItem(final SLInventoryEntry sLInventoryEntry) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        if (sLInventoryEntry.isFolder) {
            RemoveInventoryFolder removeInventoryFolder = new RemoveInventoryFolder();
            removeInventoryFolder.AgentData_Field.AgentID = getCircuitInfoField().agentID;
            removeInventoryFolder.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
            RemoveInventoryFolder.FolderData folderData = new RemoveInventoryFolder.FolderData();
            folderData.FolderID = sLInventoryEntry.uuid;
            removeInventoryFolder.FolderData_Fields.add(folderData);
            removeInventoryFolder.setReliable(true);
            removeInventoryFolder.setEventListener(new SLMessageEventListener.SLMessageBaseEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.DeleteInventoryItem.1
                @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener.SLMessageBaseEventListener, com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
                public void onMessageAcknowledged(SLMessage sLMessage) {
                    Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                    UserManager userManager = SLInventory.this.userManager;
                    Intrinsics.checkNotNull(userManager);
                    InventoryManager inventoryManager = userManager.getInventoryManager();
                    UUID uuid = sLInventoryEntry.parentUUID;
                    Intrinsics.checkNotNull(uuid);
                    inventoryManager.requestFolderUpdate(uuid);
                }
            });
            SendMessage(removeInventoryFolder);
            return;
        }
        RemoveInventoryItem removeInventoryItem = new RemoveInventoryItem();
        removeInventoryItem.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        removeInventoryItem.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        RemoveInventoryItem.InventoryData inventoryData = new RemoveInventoryItem.InventoryData();
        inventoryData.ItemID = sLInventoryEntry.uuid;
        removeInventoryItem.InventoryData_Fields.add(inventoryData);
        removeInventoryItem.setReliable(true);
        removeInventoryItem.setEventListener(new SLMessageEventListener.SLMessageBaseEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.DeleteInventoryItem.2
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener.SLMessageBaseEventListener, com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                UserManager userManager = SLInventory.this.userManager;
                Intrinsics.checkNotNull(userManager);
                InventoryManager inventoryManager = userManager.getInventoryManager();
                UUID uuid = sLInventoryEntry.parentUUID;
                Intrinsics.checkNotNull(uuid);
                inventoryManager.requestFolderUpdate(uuid);
            }
        });
        SendMessage(removeInventoryItem);
    }

    public final void DeleteInventoryItemRaw(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        RemoveInventoryItem removeInventoryItem = new RemoveInventoryItem();
        removeInventoryItem.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        removeInventoryItem.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        RemoveInventoryItem.InventoryData inventoryData = new RemoveInventoryItem.InventoryData();
        inventoryData.ItemID = uuid;
        removeInventoryItem.InventoryData_Fields.add(inventoryData);
        removeInventoryItem.setReliable(true);
        removeInventoryItem.setEventListener(this.reloadEvent);
        SendMessage(removeInventoryItem);
    }

    public final void DeleteMultiInventoryItemRaw(final SLInventoryEntry sLInventoryEntry, List<UUID> list) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        Intrinsics.checkNotNullParameter(list, "list");
        RemoveInventoryObjects removeInventoryObjects = new RemoveInventoryObjects();
        removeInventoryObjects.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        removeInventoryObjects.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        for (UUID uuid : list) {
            RemoveInventoryObjects.ItemData itemData = new RemoveInventoryObjects.ItemData();
            itemData.ItemID = uuid;
            removeInventoryObjects.ItemData_Fields.add(itemData);
        }
        removeInventoryObjects.setReliable(true);
        removeInventoryObjects.setEventListener(new SLMessageEventListener.SLMessageBaseEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.DeleteMultiInventoryItemRaw.1
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener.SLMessageBaseEventListener, com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                UserManager userManager = SLInventory.this.userManager;
                Intrinsics.checkNotNull(userManager);
                InventoryManager inventoryManager = userManager.getInventoryManager();
                UUID uuid2 = sLInventoryEntry.uuid;
                Intrinsics.checkNotNull(uuid2);
                inventoryManager.requestFolderUpdate(uuid2);
            }
        });
        SendMessage(removeInventoryObjects);
    }

    public final UUID DoCreateNewFolder(final SLInventoryEntry sLInventoryEntry, String str, boolean z, final Function<UUID, Void> function) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        final UUID randomUUID = UUID.randomUUID();
        if (z) {
            try {
                InventoryDB inventoryDB = this.db;
                Intrinsics.checkNotNull(inventoryDB);
                Intrinsics.checkNotNull(randomUUID);
                SLInventoryEntry findEntryOrCreate = inventoryDB.findEntryOrCreate(randomUUID);
                findEntryOrCreate.resetId();
                findEntryOrCreate.uuid = randomUUID;
                findEntryOrCreate.parent_id = sLInventoryEntry.get_id();
                findEntryOrCreate.parentUUID = sLInventoryEntry.uuid;
                findEntryOrCreate.name = str;
                findEntryOrCreate.description = "";
                findEntryOrCreate.agentUUID = getCircuitInfoField().agentID;
                findEntryOrCreate.isFolder = true;
                findEntryOrCreate.typeDefault = -1;
                findEntryOrCreate.version = 0;
                this.db.saveEntry(findEntryOrCreate);
            } catch (DBObject.DatabaseBindingException e) {
                Debug.Warning(e);
            }
        }
        Debug.Printf("Inventory: Creating new folder with uuid = %s, parent %s", randomUUID, sLInventoryEntry.uuid);
        CreateInventoryFolder createInventoryFolder = new CreateInventoryFolder();
        createInventoryFolder.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        createInventoryFolder.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        createInventoryFolder.FolderData_Field.FolderID = randomUUID;
        createInventoryFolder.FolderData_Field.ParentID = sLInventoryEntry.uuid;
        createInventoryFolder.FolderData_Field.Type = -1;
        createInventoryFolder.FolderData_Field.Name = SLMessage.INSTANCE.stringToVariableOEM(str);
        createInventoryFolder.setReliable(true);
        createInventoryFolder.setEventListener(new SLMessageEventListener.SLMessageBaseEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.DoCreateNewFolder.1
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener.SLMessageBaseEventListener, com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                Debug.Printf("Inventory: new folder created with uuid = %s, parent %s", randomUUID, sLInventoryEntry.uuid);
                if (SLInventory.this.userManager != null) {
                    InventoryManager inventoryManager = SLInventory.this.userManager.getInventoryManager();
                    UUID uuid = sLInventoryEntry.uuid;
                    Intrinsics.checkNotNull(uuid);
                    inventoryManager.requestFolderUpdate(uuid);
                }
                Function<UUID, Void> function2 = function;
                if (function2 != null) {
                    function2.apply(randomUUID);
                }
            }
        });
        SendMessage(createInventoryFolder);
        Intrinsics.checkNotNull(randomUUID);
        return randomUUID;
    }

    public final void DoCreateNewLandmark(SLInventoryEntry sLInventoryEntry, String str, String str2) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        CreateInventoryItem createInventoryItem = new CreateInventoryItem();
        createInventoryItem.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        createInventoryItem.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        createInventoryItem.InventoryBlock_Field.CallbackID = getNextCallbackID();
        createInventoryItem.InventoryBlock_Field.FolderID = sLInventoryEntry.uuid;
        createInventoryItem.InventoryBlock_Field.TransactionID = new UUID(0L, 0L);
        createInventoryItem.InventoryBlock_Field.NextOwnerMask = Integer.MAX_VALUE;
        createInventoryItem.InventoryBlock_Field.Type = SLAssetType.AT_LANDMARK.getTypeCode();
        createInventoryItem.InventoryBlock_Field.InvType = SLInventoryType.IT_LANDMARK.getTypeCode();
        createInventoryItem.InventoryBlock_Field.Name = SLMessage.INSTANCE.stringToVariableOEM(str);
        createInventoryItem.InventoryBlock_Field.Description = SLMessage.INSTANCE.stringToVariableOEM(str2);
        createInventoryItem.setReliable(true);
        SendMessage(createInventoryItem);
    }

    /* JADX WARN: Code duplicated, block: B:90:0x0346  */
    /* JADX WARN: Code duplicated, block: B:93:0x0350 A[LOOP:1: B:91:0x034a->B:93:0x0350, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:96:0x0369 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:97:0x036a  */
    @SLEventQueueMessageHandler(eventName = SLCapEventQueue.CapsEventType.BulkUpdateInventory)
    public final void HandleBulkUpdateInventory(LLSDNode lLSDNode) {
        SLInventoryNewContentsEvent newContentsEvent;
        String str = "Inventory: got callback id %d";
        String str2 = "FolderID";
        String str3 = "CallbackID";
        int i;
        String str4;
        String str5;
        String str6;
        String str7;
        String str8;
        String str9;
        int i2;
        Intrinsics.checkNotNullParameter(lLSDNode, "lLSDNode");
        Debug.Printf("BulkUpdateInventory: EventQueue event", new Object[0]);
        SLInventoryNewContentsEvent newContentsEvent2 = new SLInventoryNewContentsEvent();
        HashSet<UUID> hashSet = new HashSet();
        Exception eShared = null;
        try {
            String str10 = "Inventory: got callback id %d";
            String str11 = "FolderID";
            String str12 = "CallbackID";
            long j = 0;
            if (!lLSDNode.keyExists("FolderData")) {
                str = "Inventory: got callback id %d";
                str2 = "FolderID";
                str3 = "CallbackID";
            } else {
                try {
                    LLSDNode byKey = lLSDNode.byKey("FolderData");
                    int i3 = 0;
                    int count = byKey.getCount();
                    while (i3 < count) {
                        LLSDNode byIndex = byKey.byIndex(i3);
                        UUID asUUID = byIndex.byKey(str11).asUUID();
                        if (asUUID.getLeastSignificantBits() == j && asUUID.getMostSignificantBits() == j) {
                            byKey = byKey;
                            str4 = str10;
                            str5 = str11;
                            str6 = str12;
                            i = count;
                        } else {
                            Debug.Printf("Inventory: BulkUpdateInventory got folder %s", asUUID.toString());
                            OnInventoryCallbackListener callbackListener = null;
                            if (byIndex.keyExists(str12)) {
                                Debug.Printf(str10, Integer.valueOf(byIndex.byKey(str12).asInt()));
                                callbackListener = this.callbacks.remove(Integer.valueOf(byIndex.byKey(str12).asInt()));
                            }
                            InventoryDB inventoryDB = this.db;
                            Intrinsics.checkNotNull(inventoryDB);
                            SLInventoryEntry findEntryOrCreate = inventoryDB.findEntryOrCreate(asUUID);
                            i = count;
                            UUID asUUID2 = byIndex.byKey("ParentID").asUUID();
                            str4 = str10;
                            SLInventoryEntry findEntry = this.db.findEntry(asUUID2);
                            if (findEntry != null) {
                                str5 = str11;
                                str6 = str12;
                                findEntryOrCreate.parent_id = findEntry.get_id();
                                findEntryOrCreate.parentUUID = asUUID2;
                                findEntryOrCreate.name = byIndex.byKey("Name").asString();
                                findEntryOrCreate.typeDefault = byIndex.byKey("Type").asInt();
                                findEntryOrCreate.isFolder = true;
                                if (findEntryOrCreate.get_id() == 0 && callbackListener == null) {
                                    String str13 = findEntryOrCreate.name;
                                    Intrinsics.checkNotNull(str13);
                                    newContentsEvent2.AddItem(true, asUUID, str13);
                                }
                                this.db.saveEntry(findEntryOrCreate);
                                hashSet.add(asUUID);
                                hashSet.add(asUUID2);
                            } else {
                                str5 = str11;
                                str6 = str12;
                                hashSet.add(asUUID2);
                                if (findEntryOrCreate.get_id() != 0) {
                                    this.db.deleteEntry(findEntryOrCreate);
                                }
                            }
                            if (callbackListener != null) {
                                callbackListener.onInventoryCallback(findEntryOrCreate);
                            }
                        }
                        i3++;
                        count = i;
                        str10 = str4;
                        byKey = byKey;
                        str11 = str5;
                        str12 = str6;
                        j = 0;
                    }
                    str = str10;
                    str2 = str11;
                    str3 = str12;
                } catch (DBObject.DatabaseBindingException e) {
                    e = e;
                    newContentsEvent = newContentsEvent2;
                    Debug.Warning(e);
                    if (this.userManager != null) {
                        for (UUID uuid : hashSet) {
                            InventoryManager inventoryManager = this.userManager.getInventoryManager();
                            Intrinsics.checkNotNull(uuid);
                            inventoryManager.requestFolderUpdate(uuid);
                        }
                    }
                    if (newContentsEvent.isEmpty()) {
                        return;
                    }
                    getEventBus().publish(newContentsEvent);
                } catch (LLSDException e2) {
                    eShared = e2;
                    newContentsEvent = newContentsEvent2;
                    Debug.Warning(eShared);
                    if (this.userManager != null) {
                        for (UUID uuid : hashSet) {
                            InventoryManager inventoryManager2 = this.userManager.getInventoryManager();
                                Intrinsics.checkNotNull(uuid);
                                inventoryManager2.requestFolderUpdate(uuid);
                            }
                    }
                    if (newContentsEvent.isEmpty()) {
                        return;
                    }
                    getEventBus().publish(newContentsEvent);
                }
            }
            if (!lLSDNode.keyExists("ItemData")) {
                newContentsEvent = newContentsEvent2;
            } else {
                LLSDNode byKey2 = lLSDNode.byKey("ItemData");
                int i4 = 0;
                int count2 = byKey2.getCount();
                while (i4 < count2) {
                    LLSDNode byIndex2 = byKey2.byIndex(i4);
                    UUID asUUID3 = byIndex2.byKey("ItemID").asUUID();
                    if (asUUID3.getLeastSignificantBits() == 0 && asUUID3.getMostSignificantBits() == 0) {
                        byKey2 = byKey2;
                        newContentsEvent = newContentsEvent2;
                        str9 = str;
                        str7 = str2;
                        str8 = str3;
                        i2 = count2;
                    } else {
                        Debug.Printf("Inventory: BulkUpdateInventory got item %s", asUUID3.toString());
                        str7 = str2;
                        UUID asUUID4 = byIndex2.byKey(str7).asUUID();
                        OnInventoryCallbackListener callbackListener2 = null;
                        str8 = str3;
                        if (byIndex2.keyExists(str8)) {
                            String str14 = str;
                            Debug.Printf(str14, Integer.valueOf(byIndex2.byKey(str8).asInt()));
                            str9 = str14;
                            callbackListener2 = this.callbacks.remove(Integer.valueOf(byIndex2.byKey(str8).asInt()));
                        } else {
                            str9 = str;
                        }
                        InventoryDB inventoryDB2 = this.db;
                        Intrinsics.checkNotNull(inventoryDB2);
                        SLInventoryEntry findEntryOrCreate2 = inventoryDB2.findEntryOrCreate(asUUID3);
                        hashSet.add(asUUID4);
                        findEntryOrCreate2.groupMask = byIndex2.byKey("GroupMask").asInt();
                        findEntryOrCreate2.description = byIndex2.byKey("Description").asString();
                        findEntryOrCreate2.isGroupOwned = byIndex2.byKey("GroupOwned").asBoolean();
                        findEntryOrCreate2.everyoneMask = byIndex2.byKey("EveryoneMask").asInt();
                        findEntryOrCreate2.assetType = byIndex2.byKey("Type").asInt();
                        findEntryOrCreate2.invType = byIndex2.byKey("InvType").asInt();
                        findEntryOrCreate2.groupUUID = byIndex2.byKey("GroupID").asUUID();
                        findEntryOrCreate2.name = byIndex2.byKey("Name").asString();
                        findEntryOrCreate2.baseMask = byIndex2.byKey("BaseMask").asInt();
                        findEntryOrCreate2.saleType = byIndex2.byKey("SaleType").asInt();
                        findEntryOrCreate2.salePrice = byIndex2.byKey("SalePrice").asInt();
                        findEntryOrCreate2.ownerUUID = byIndex2.byKey("OwnerID").asUUID();
                        findEntryOrCreate2.flags = byIndex2.byKey("Flags").asInt();
                        findEntryOrCreate2.ownerMask = byIndex2.byKey("OwnerMask").asInt();
                        findEntryOrCreate2.nextOwnerMask = byIndex2.byKey("NextOwnerMask").asInt();
                        findEntryOrCreate2.assetUUID = byIndex2.byKey("AssetID").asUUID();
                        findEntryOrCreate2.creationDate = byIndex2.byKey("CreationDate").asInt();
                        findEntryOrCreate2.parentUUID = asUUID4;
                        SLInventoryEntry findEntry2 = this.db.findEntry(asUUID4);
                        if (findEntry2 != null) {
                            if (findEntryOrCreate2.get_id() != 0 || callbackListener2 != null) {
                                i2 = count2;
                            } else {
                                i2 = count2;
                                if (findEntry2.typeDefault != 14 && findEntry2.typeDefault != 2) {
                                    String str15 = findEntryOrCreate2.name;
                                    Intrinsics.checkNotNull(str15);
                                    newContentsEvent2.AddItem(false, asUUID4, str15);
                                }
                            }
                            newContentsEvent = newContentsEvent2;
                            try {
                                findEntryOrCreate2.parent_id = findEntry2.get_id();
                                this.db.saveEntry(findEntryOrCreate2);
                            } catch (DBObject.DatabaseBindingException e3) {
                                eShared = e3;
                                Debug.Warning(eShared);
                                if (this.userManager != null) {
                                    for (UUID uuid : hashSet) {
                                        InventoryManager inventoryManager3 = this.userManager.getInventoryManager();
                                            Intrinsics.checkNotNull(uuid);
                                            inventoryManager3.requestFolderUpdate(uuid);
                                        }
                                }
                                if (newContentsEvent.isEmpty()) {
                                    return;
                                }
                                getEventBus().publish(newContentsEvent);
                            } catch (LLSDException e4) {
                                eShared = e4;
                                Debug.Warning(eShared);
                                if (this.userManager != null) {
                                    for (UUID uuid : hashSet) {
                                        InventoryManager inventoryManager4 = this.userManager.getInventoryManager();
                                            Intrinsics.checkNotNull(uuid);
                                            inventoryManager4.requestFolderUpdate(uuid);
                                        }
                                }
                                if (newContentsEvent.isEmpty()) {
                                    return;
                                }
                                getEventBus().publish(newContentsEvent);
                            }
                        } else {
                            i2 = count2;
                            newContentsEvent = newContentsEvent2;
                            if (findEntryOrCreate2.get_id() != 0) {
                                this.db.deleteEntry(findEntryOrCreate2);
                            }
                        }
                        if (callbackListener2 != null) {
                            callbackListener2.onInventoryCallback(findEntryOrCreate2);
                        }
                    }
                    i4++;
                    newContentsEvent2 = newContentsEvent;
                    str2 = str7;
                    str3 = str8;
                    byKey2 = byKey2;
                    count2 = i2;
                    str = str9;
                }
                newContentsEvent = newContentsEvent2;
            }
        } catch (DBObject.DatabaseBindingException e5) {
            eShared = e5;
            newContentsEvent = newContentsEvent2;
        } catch (LLSDException e6) {
            eShared = e6;
            newContentsEvent = newContentsEvent2;
        }
        if (this.userManager != null) {
            for (UUID uuid : hashSet) {
                InventoryManager inventoryManager5 = this.userManager.getInventoryManager();
                    Intrinsics.checkNotNull(uuid);
                    inventoryManager5.requestFolderUpdate(uuid);
                }
        }
        if (newContentsEvent.isEmpty()) {
            return;
        }
        getEventBus().publish(newContentsEvent);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCircuitReady() {
        super.HandleCircuitReady();
        if (!this.rootFolderFetchNeeded || this.rootFolderSubscription == null || this.rootFolder == null || this.userManager == null) {
            return;
        }
        SLInventoryEntry sLInventoryEntry = this.rootFolder;
        Intrinsics.checkNotNull(sLInventoryEntry);
        Debug.Printf("Inventory: Fetching root folder: %s", sLInventoryEntry.uuid);
        SubscriptionData<UUID, SLInventoryEntry> subscriptionData = this.rootFolderSubscription;
        Subscribable<UUID, SLInventoryEntry> folderEntryPool = this.userManager.getInventoryManager().getFolderEntryPool();
        SLInventoryEntry sLInventoryEntry2 = this.rootFolder;
        Intrinsics.checkNotNull(sLInventoryEntry2);
        UUID uuid = sLInventoryEntry2.uuid;
        Intrinsics.checkNotNull(uuid);
        subscriptionData.subscribe(folderEntryPool, uuid);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        SubscriptionData<UUID, SLInventoryEntry> subscriptionData = this.rootFolderSubscription;
        if (subscriptionData != null) {
            subscriptionData.unsubscribe();
        }
        SubscriptionData<UUID, SLInventoryEntry> subscriptionData2 = this.nextFolderSubscription;
        if (subscriptionData2 != null) {
            subscriptionData2.unsubscribe();
        }
        if (this.userManager != null) {
            this.userManager.getInventoryManager().getFolderRequestSource().detachRequestHandler(this.folderRequestHandler);
        }
        if (this.executor != null) {
            ExecutorService executorService = this.executor;
            Intrinsics.checkNotNull(executorService);
            executorService.shutdownNow();
            this.executor = null;
        }
    }

    @SLMessageHandler
    public final synchronized void HandleInventoryDescendents(InventoryDescendents inventoryDescendents) {
        Intrinsics.checkNotNullParameter(inventoryDescendents, "inventoryDescendents");
        SLInventoryUDPFetchRequest udpFetchRequest = this.udpFetchRequests.get(inventoryDescendents.AgentData_Field.FolderID);
        boolean descendentsHandled = false;
        if (udpFetchRequest != null) {
            try {
                descendentsHandled = udpFetchRequest.HandleInventoryDescendents(inventoryDescendents);
            } catch (Throwable th) {
                throw new RuntimeException(th);
            }
        }
        if (descendentsHandled) {
            Map<UUID, SLInventoryUDPFetchRequest> map = this.udpFetchRequests;
            TypeIntrinsics.asMutableMap(map).remove(inventoryDescendents.AgentData_Field.FolderID);
            Map<UUID, SLInventoryUDPFetchRequest> map2 = this.udpFetchPendingRequests;
            SLInventoryUDPFetchRequest remove = (SLInventoryUDPFetchRequest) TypeIntrinsics.asMutableMap(map2).remove(inventoryDescendents.AgentData_Field.FolderID);
            if (remove != null) {
                Map<UUID, SLInventoryUDPFetchRequest> map3 = this.udpFetchRequests;
                UUID uuid = inventoryDescendents.AgentData_Field.FolderID;
                Intrinsics.checkNotNull(uuid);
                map3.put(uuid, remove);
                remove.start();
            }
        }
    }

    @SLMessageHandler
    public final void HandleUpdateCreateInventoryItem(UpdateCreateInventoryItem updateCreateInventoryItem) {
        Intrinsics.checkNotNullParameter(updateCreateInventoryItem, "updateCreateInventoryItem");
        SLInventoryNewContentsEvent newContentsEvent = new SLInventoryNewContentsEvent();
        HashSet<UUID> hashSet = new HashSet();
        for (UpdateCreateInventoryItem.InventoryData inventoryData : updateCreateInventoryItem.InventoryData_Fields) {
            UUID uuid = inventoryData.ItemID;
            UUID uuid2 = inventoryData.FolderID;
            Debug.Printf("Inventory: UpdateCreateInventoryItem got folder %s item %s, callback %d", String.valueOf(uuid2), String.valueOf(uuid), Integer.valueOf(inventoryData.CallbackID));
            Intrinsics.checkNotNull(uuid2);
            hashSet.add(uuid2);
            OnInventoryCallbackListener callbackListener = this.callbacks.remove(Integer.valueOf(inventoryData.CallbackID));
            try {
                InventoryDB inventoryDB = this.db;
                Intrinsics.checkNotNull(inventoryDB);
                Intrinsics.checkNotNull(uuid);
                SLInventoryEntry findEntryOrCreate = inventoryDB.findEntryOrCreate(uuid);
                findEntryOrCreate.groupMask = inventoryData.GroupMask;
                SLMessage.Companion companion = SLMessage.INSTANCE;
                byte[] bArr = inventoryData.Description;
                Intrinsics.checkNotNull(bArr);
                findEntryOrCreate.description = companion.stringFromVariableUTF(bArr);
                findEntryOrCreate.isGroupOwned = inventoryData.GroupOwned;
                findEntryOrCreate.everyoneMask = inventoryData.EveryoneMask;
                findEntryOrCreate.assetType = inventoryData.Type;
                findEntryOrCreate.invType = inventoryData.InvType;
                findEntryOrCreate.groupUUID = inventoryData.GroupID;
                SLMessage.Companion companion2 = SLMessage.INSTANCE;
                byte[] bArr2 = inventoryData.Name;
                Intrinsics.checkNotNull(bArr2);
                findEntryOrCreate.name = companion2.stringFromVariableOEM(bArr2);
                findEntryOrCreate.baseMask = inventoryData.BaseMask;
                findEntryOrCreate.saleType = inventoryData.SaleType;
                findEntryOrCreate.salePrice = inventoryData.SalePrice;
                findEntryOrCreate.ownerUUID = inventoryData.OwnerID;
                findEntryOrCreate.flags = inventoryData.Flags;
                findEntryOrCreate.ownerMask = inventoryData.OwnerMask;
                findEntryOrCreate.nextOwnerMask = inventoryData.NextOwnerMask;
                findEntryOrCreate.assetUUID = inventoryData.AssetID;
                findEntryOrCreate.creationDate = inventoryData.CreationDate;
                findEntryOrCreate.creatorUUID = inventoryData.CreatorID;
                findEntryOrCreate.parentUUID = uuid2;
                SLInventoryEntry findEntry = this.db.findEntry(uuid2);
                if (findEntry != null) {
                    if (findEntryOrCreate.get_id() == 0 && callbackListener == null && findEntry.typeDefault != 14 && findEntry.typeDefault != 2) {
                        String str = findEntryOrCreate.name;
                        Intrinsics.checkNotNull(str);
                        newContentsEvent.AddItem(false, uuid2, str);
                    }
                    findEntryOrCreate.parent_id = findEntry.get_id();
                    this.db.saveEntry(findEntryOrCreate);
                } else if (findEntryOrCreate.get_id() != 0) {
                    this.db.deleteEntry(findEntryOrCreate);
                }
                if (callbackListener != null) {
                    callbackListener.onInventoryCallback(findEntryOrCreate);
                }
            } catch (DBObject.DatabaseBindingException e) {
                e.printStackTrace();
            }
        }
        if (this.userManager != null) {
            for (UUID uuid3 : hashSet) {
                InventoryManager inventoryManager = this.userManager.getInventoryManager();
                Intrinsics.checkNotNull(uuid3);
                inventoryManager.requestFolderUpdate(uuid3);
            }
        }
        if (newContentsEvent.isEmpty()) {
            return;
        }
        getEventBus().publish(newContentsEvent);
    }

    public final void LinkInventoryItem(final SLInventoryEntry sLInventoryEntry, UUID uuid, int i, int i2, String str, String str2) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        LinkInventoryItem linkInventoryItem = new LinkInventoryItem();
        linkInventoryItem.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        linkInventoryItem.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        linkInventoryItem.InventoryBlock_Field.FolderID = sLInventoryEntry.uuid;
        linkInventoryItem.InventoryBlock_Field.TransactionID = UUID.randomUUID();
        linkInventoryItem.InventoryBlock_Field.OldItemID = uuid;
        linkInventoryItem.InventoryBlock_Field.Type = i2;
        linkInventoryItem.InventoryBlock_Field.InvType = i;
        linkInventoryItem.InventoryBlock_Field.Name = SLMessage.INSTANCE.stringToVariableOEM(str);
        linkInventoryItem.InventoryBlock_Field.Description = SLMessage.INSTANCE.stringToVariableOEM(str2);
        linkInventoryItem.setReliable(true);
        linkInventoryItem.setEventListener(new SLMessageEventListener.SLMessageBaseEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.LinkInventoryItem.1
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener.SLMessageBaseEventListener, com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                UserManager userManager = SLInventory.this.userManager;
                Intrinsics.checkNotNull(userManager);
                InventoryManager inventoryManager = userManager.getInventoryManager();
                UUID uuid2 = sLInventoryEntry.uuid;
                Intrinsics.checkNotNull(uuid2);
                inventoryManager.requestFolderUpdate(uuid2);
            }
        });
        SendMessage(linkInventoryItem);
    }

    /* JADX INFO: compiled from: SLInventory.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u000b\u0018\u00002\u00020\u0001B1\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b\u0012\b\u0010\t\u001a\u0004\u0018\u00010\b¢\u0006\u0002\u0010\nR\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0013\u0010\t\u001a\u0004\u0018\u00010\b¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\fR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0013\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u000e¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory$AISLinkSpec;", "", "linkedId", "Ljava/util/UUID;", "invType", "", "assetType", "name", "", "description", "(Ljava/util/UUID;IILjava/lang/String;Ljava/lang/String;)V", "getAssetType", "()I", "getDescription", "()Ljava/lang/String;", "getInvType", "getLinkedId", "()Ljava/util/UUID;", "getName", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class AISLinkSpec {
        private final int assetType;
        private final String description;
        private final int invType;
        private final UUID linkedId;
        private final String name;

        public AISLinkSpec(UUID linkedId, int invType, int assetType, String name, String description) {
            Intrinsics.checkNotNullParameter(linkedId, "linkedId");
            this.linkedId = linkedId;
            this.invType = invType;
            this.assetType = assetType;
            this.name = name;
            this.description = description;
        }

        public final UUID getLinkedId() {
            return this.linkedId;
        }

        public final int getInvType() {
            return this.invType;
        }

        public final int getAssetType() {
            return this.assetType;
        }

        public final String getName() {
            return this.name;
        }

        public final String getDescription() {
            return this.description;
        }
    }

    public final boolean hasAISInventoryCap() {
        try {
            return getCaps().getCapability(SLCaps.SLCapability.InventoryAPIv3) != null;
        } catch (Exception e) {
            return false;
        }
    }

    public final void CreateLinksAIS(final SLInventoryEntry sLInventoryEntry, final List<AISLinkSpec> links, final Function2<? super Integer, ? super List<UUID>, Unit> onResult) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        Intrinsics.checkNotNullParameter(links, "links");
        Intrinsics.checkNotNullParameter(onResult, "onResult");
        GenericHTTPExecutor.INSTANCE.getInstance().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                SLInventory.CreateLinksAIS$lambda$7(SLInventory.this, sLInventoryEntry, links, onResult);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 4 */
    public static final void CreateLinksAIS$lambda$7(SLInventory this$0, SLInventoryEntry sLInventoryEntry, List links, Function2 onResult) {
        String str;
        Throwable th;
        int httpCode;
        ResponseBody responseBody;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "$sLInventoryEntry");
        Intrinsics.checkNotNullParameter(links, "$links");
        Intrinsics.checkNotNullParameter(onResult, "$onResult");
        int httpCode2 = -1;
        List<UUID> listEmptyList = CollectionsKt.emptyList();
        th = null;
        Exception eShared = null;
        try {
            String cap = this$0.getCaps().getCapabilityOrThrow(SLCaps.SLCapability.InventoryAPIv3);
            String base = KtTextDefaults.endsWith$default(cap, "/", false, 2, (Object) null) ? StringsKt.dropLast(cap, 1) : cap;
            String url = base + "/category/" + sLInventoryEntry.uuid + "?tid=" + UUID.randomUUID();
            LLSDArray linkNodes = new LLSDArray();
            Iterator it = links.iterator();
            while (true) {
                str = "";
                if (!it.hasNext()) {
                    break;
                }
                AISLinkSpec spec = (AISLinkSpec) it.next();
                ImmutableMap.Builder linkMap = new ImmutableMap.Builder();
                Iterator it2 = it;
                linkMap.put("linked_id", new LLSDUUID(spec.getLinkedId()));
                linkMap.put("type", new LLSDInt(spec.getAssetType()));
                linkMap.put("inv_type", new LLSDInt(spec.getInvType()));
                String name = spec.getName();
                if (name == null) {
                    name = "";
                }
                linkMap.put("name", new LLSDString(name));
                String description = spec.getDescription();
                if (description != null) {
                    str = description;
                }
                linkMap.put("desc", new LLSDString(str));
                ImmutableMap immutableMapBuild = linkMap.build();
                Intrinsics.checkNotNullExpressionValue(immutableMapBuild, "build(...)");
                linkNodes.add(new LLSDMap(immutableMapBuild));
                it = it2;
            }
            ImmutableMap.Builder bodyMap = new ImmutableMap.Builder();
            bodyMap.put("links", linkNodes);
            Request.Builder builderUrl = new Request.Builder().url(url);
            RequestBody.Companion companion = RequestBody.Companion;
            ImmutableMap immutableMapBuild2 = bodyMap.build();
            Intrinsics.checkNotNullExpressionValue(immutableMapBuild2, "build(...)");
            Request request = builderUrl.post(companion.create(new LLSDMap(immutableMapBuild2).serializeToXML(), MediaType.parse("application/llsd+xml"))).header(HttpHeaders.ACCEPT, "application/llsd+binary;q=0.5,application/llsd+xml;q=0.1").build();
            Response responseExecute = SLHTTPSConnection.INSTANCE.getOkHttpClient().newCall(request).execute();
            try {
                Response response = responseExecute;
                httpCode2 = response.code();
                try {
                    if (!response.isSuccessful() || (responseBody = response.body()) == null) {
                        httpCode = httpCode2;
                    } else {
                        httpCode = httpCode2;
                        try {
                            String strHeader$default = response.header(HttpHeaders.CONTENT_TYPE);
                            if (strHeader$default != null) {
                                str = strHeader$default;
                            }
                            String contentType = str;
                            listEmptyList = this$0.parseAISCreatedIds(LLSDNode.INSTANCE.fromAny(responseBody.byteStream(), contentType));
                        } catch (Throwable th2) {
                            th = th2;
                            httpCode2 = httpCode;
                            try {
                                throw th;
                            } catch (Throwable th3) {
                                CloseableKt.closeFinally(responseExecute, th);
                                throw th3;
                            }
                        }
                    }
                    Unit unit = Unit.INSTANCE;
                    try {
                        CloseableKt.closeFinally(responseExecute, null);
                        httpCode2 = httpCode;
                    } catch (Exception e) {
                        e = e;
                        httpCode2 = httpCode;
                        Debug.Warning(e);
                    }
                    try {
                        onResult.invoke(Integer.valueOf(httpCode2), listEmptyList);
                    } catch (Exception e2) {
                        Debug.Warning(e2);
                    }
                } catch (Throwable th4) {
                    th = th4;
                }
            } catch (Throwable th5) {
                th = th5;
            }
        } catch (Exception e3) {
            eShared = e3;
            Debug.Warning(eShared);
            onResult.invoke(Integer.valueOf(httpCode2), listEmptyList);
        }
    }

    private final List<UUID> parseAISCreatedIds(LLSDNode node) {
        ArrayList ids = new ArrayList();
        String[] strArr = {"_created_items", "_created_categories"};
        for (int i = 0; i < 2; i++) {
            String key = strArr[i];
            try {
                if (node.keyExists(key)) {
                    LLSDNode created = node.byKey(key);
                    int count = created.getCount();
                    for (int i2 = 0; i2 < count; i2++) {
                        try {
                            ids.add(created.byIndex(i2).asUUID());
                        } catch (Exception e) {
                        }
                    }
                }
            } catch (Exception e2) {
            }
        }
        return ids;
    }

    public final void MoveInventoryItem(final SLInventoryEntry sLInventoryEntry, final SLInventoryEntry sLInventoryEntry2) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        Intrinsics.checkNotNullParameter(sLInventoryEntry2, "sLInventoryEntry2");
        final UUID uuid = sLInventoryEntry.parentUUID;
        if (sLInventoryEntry.isFolder) {
            UpdateInventoryFolder updateInventoryFolder = new UpdateInventoryFolder();
            updateInventoryFolder.AgentData_Field.AgentID = getCircuitInfoField().agentID;
            updateInventoryFolder.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
            UpdateInventoryFolder.FolderData folderData = new UpdateInventoryFolder.FolderData();
            folderData.FolderID = sLInventoryEntry.uuid;
            folderData.ParentID = sLInventoryEntry2.uuid;
            folderData.Type = sLInventoryEntry.typeDefault;
            folderData.Name = SLMessage.INSTANCE.stringToVariableUTF(sLInventoryEntry.name);
            updateInventoryFolder.FolderData_Fields.add(folderData);
            updateInventoryFolder.setReliable(true);
            updateInventoryFolder.setEventListener(new SLMessageEventListener.SLMessageBaseEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.MoveInventoryItem.1
                @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener.SLMessageBaseEventListener, com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
                public void onMessageAcknowledged(SLMessage sLMessage) {
                    Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                    UserManager userManager = SLInventory.this.userManager;
                    Intrinsics.checkNotNull(userManager);
                    InventoryManager inventoryManager = userManager.getInventoryManager();
                    UUID uuid2 = uuid;
                    Intrinsics.checkNotNull(uuid2);
                    inventoryManager.requestFolderUpdate(uuid2);
                    UserManager userManager2 = SLInventory.this.userManager;
                    Intrinsics.checkNotNull(userManager2);
                    InventoryManager inventoryManager2 = userManager2.getInventoryManager();
                    UUID uuid3 = sLInventoryEntry2.uuid;
                    Intrinsics.checkNotNull(uuid3);
                    inventoryManager2.requestFolderUpdate(uuid3);
                    UserManager userManager3 = SLInventory.this.userManager;
                    Intrinsics.checkNotNull(userManager3);
                    InventoryManager inventoryManager3 = userManager3.getInventoryManager();
                    UUID uuid4 = sLInventoryEntry.uuid;
                    Intrinsics.checkNotNull(uuid4);
                    inventoryManager3.requestFolderUpdate(uuid4);
                }
            });
            SendMessage(updateInventoryFolder);
            return;
        }
        MoveInventoryItem moveInventoryItem = new MoveInventoryItem();
        moveInventoryItem.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        moveInventoryItem.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        moveInventoryItem.AgentData_Field.Stamp = false;
        MoveInventoryItem.InventoryData inventoryData = new MoveInventoryItem.InventoryData();
        inventoryData.FolderID = sLInventoryEntry2.uuid;
        inventoryData.ItemID = sLInventoryEntry.uuid;
        inventoryData.NewName = SLMessage.INSTANCE.stringToVariableUTF(sLInventoryEntry.name);
        moveInventoryItem.InventoryData_Fields.add(inventoryData);
        moveInventoryItem.setReliable(true);
        moveInventoryItem.setEventListener(new SLMessageEventListener.SLMessageBaseEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.MoveInventoryItem.2
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener.SLMessageBaseEventListener, com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                UserManager userManager = SLInventory.this.userManager;
                Intrinsics.checkNotNull(userManager);
                InventoryManager inventoryManager = userManager.getInventoryManager();
                UUID uuid2 = uuid;
                Intrinsics.checkNotNull(uuid2);
                inventoryManager.requestFolderUpdate(uuid2);
                UserManager userManager2 = SLInventory.this.userManager;
                Intrinsics.checkNotNull(userManager2);
                InventoryManager inventoryManager2 = userManager2.getInventoryManager();
                UUID uuid3 = sLInventoryEntry2.uuid;
                Intrinsics.checkNotNull(uuid3);
                inventoryManager2.requestFolderUpdate(uuid3);
            }
        });
        SendMessage(moveInventoryItem);
    }

    public final void MoveInventoryItemRaw(UUID uuid, String str, UUID uuid2) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        MoveInventoryItem moveInventoryItem = new MoveInventoryItem();
        moveInventoryItem.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        moveInventoryItem.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        moveInventoryItem.AgentData_Field.Stamp = false;
        MoveInventoryItem.InventoryData inventoryData = new MoveInventoryItem.InventoryData();
        inventoryData.FolderID = uuid2;
        inventoryData.ItemID = uuid;
        inventoryData.NewName = SLMessage.INSTANCE.stringToVariableUTF(str);
        moveInventoryItem.InventoryData_Fields.add(inventoryData);
        moveInventoryItem.setReliable(true);
        moveInventoryItem.setEventListener(this.reloadEvent);
        SendMessage(moveInventoryItem);
    }

    public final void RenameInventoryItem(final SLInventoryEntry sLInventoryEntry, String str) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        sLInventoryEntry.name = str;
        try {
            InventoryDB inventoryDB = this.db;
            Intrinsics.checkNotNull(inventoryDB);
            inventoryDB.saveEntry(sLInventoryEntry);
        } catch (DBObject.DatabaseBindingException e) {
            Debug.Warning(e);
        }
        if (!sLInventoryEntry.isFolder) {
            DoUpdateInventoryItem(sLInventoryEntry, new OnInventoryCallbackListener() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.RenameInventoryItem.1
                @Override // com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.OnInventoryCallbackListener
                public void onInventoryCallback(SLInventoryEntry entry) {
                    Intrinsics.checkNotNullParameter(entry, "entry");
                    SLInventory.this.onRenameInventoryItemCallback(sLInventoryEntry, entry);
                }
            });
            return;
        }
        UpdateInventoryFolder updateInventoryFolder = new UpdateInventoryFolder();
        updateInventoryFolder.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        updateInventoryFolder.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        UpdateInventoryFolder.FolderData folderData = new UpdateInventoryFolder.FolderData();
        folderData.FolderID = sLInventoryEntry.uuid;
        folderData.ParentID = sLInventoryEntry.parentUUID;
        folderData.Type = sLInventoryEntry.typeDefault;
        folderData.Name = SLMessage.INSTANCE.stringToVariableUTF(str);
        updateInventoryFolder.FolderData_Fields.add(folderData);
        updateInventoryFolder.setReliable(true);
        updateInventoryFolder.setEventListener(new SLMessageEventListener.SLMessageBaseEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.RenameInventoryItem.2
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener.SLMessageBaseEventListener, com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                UserManager userManager = SLInventory.this.userManager;
                Intrinsics.checkNotNull(userManager);
                InventoryManager inventoryManager = userManager.getInventoryManager();
                UUID uuid = sLInventoryEntry.uuid;
                Intrinsics.checkNotNull(uuid);
                inventoryManager.requestFolderUpdate(uuid);
                UserManager userManager2 = SLInventory.this.userManager;
                Intrinsics.checkNotNull(userManager2);
                InventoryManager inventoryManager2 = userManager2.getInventoryManager();
                UUID uuid2 = sLInventoryEntry.parentUUID;
                Intrinsics.checkNotNull(uuid2);
                inventoryManager2.requestFolderUpdate(uuid2);
            }
        });
        SendMessage(updateInventoryFolder);
    }

    public final void TrashInventoryItem(SLInventoryEntry sLInventoryEntry) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        InventoryDB inventoryDB = this.db;
        Intrinsics.checkNotNull(inventoryDB);
        SLInventoryEntry sLInventoryEntry2 = this.rootFolder;
        Intrinsics.checkNotNull(sLInventoryEntry2);
        SLInventoryEntry findSpecialFolder = inventoryDB.findSpecialFolder(sLInventoryEntry2.get_id(), 14);
        if (findSpecialFolder != null) {
            MoveInventoryItem(sLInventoryEntry, findSpecialFolder);
        }
    }

    public final void UpdateNotecard(final SLInventoryEntry sLInventoryEntry, UUID uuid, final boolean z, String str, String str2, final byte[] bArr, final UUID uuid2, final int i, final OnNotecardUpdatedListener onNotecardUpdatedListener) {
        boolean contentsChanged;
        boolean zEqual;
        /* BUILD 9.179: uuid is the parent folder,
         * only read when creating a new inventory
         * item. Object-contents saves pass null
         * (task branch below); the old
         * checkNotNull crashed them. */
        if (sLInventoryEntry != null) {
            if (Objects.equal(sLInventoryEntry.name, str)) {
                zEqual = Objects.equal(sLInventoryEntry.description, str2);
            } else {
                zEqual = false;
            }
            boolean contentsChanged2 = !zEqual;
            contentsChanged = contentsChanged2;
        } else {
            contentsChanged = true;
        }
        if (uuid2 != null) {
            /* BUILD 9.182 save-revert fix: after a
             * completed task upload, refresh the
             * object's contents so the list carries
             * the new assetUUID; reopening the item
             * then fetches the saved text instead of
             * the stale cached asset (Firestorm
             * finishTaskUpload refreshFromInventory).
             * Failures pass straight through to the
             * editor's error line, edits intact. */
            final OnNotecardUpdatedListener taskListener9182 =
                    new OnNotecardUpdatedListener() {
                        @Override
                        public void onNotecardUpdated(
                                SLInventoryEntry entry9182,
                                String error9182) {
                            if (error9182 == null) {
                                com.lumiyaviewer.lumiya.render
                                        .Perf9182.saveRefresh9182++;
                                UserManager userManager =
                                        SLInventory.this.userManager;
                                if (userManager != null && i != 0) {
                                    userManager.getObjectsManager()
                                            .requestTaskInventoryUpdate(i);
                                }
                            }
                            if (onNotecardUpdatedListener != null) {
                                onNotecardUpdatedListener
                                        .onNotecardUpdated(
                                                entry9182, error9182);
                            }
                        }
                    };
            if (!contentsChanged || sLInventoryEntry == null) {
                StartUploadingNotecardContents(sLInventoryEntry, uuid2, z, bArr, taskListener9182);
                return;
            }
            sLInventoryEntry.name = str;
            sLInventoryEntry.description = str2;
            DoUpdateTaskInventoryItem(sLInventoryEntry, i, new SLMessageEventListener.SLMessageBaseEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.UpdateNotecard.1
                @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener.SLMessageBaseEventListener, com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
                public void onMessageAcknowledged(SLMessage sLMessage) {
                    Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                    UserManager userManager = SLInventory.this.userManager;
                    if (userManager != null) {
                        userManager.getObjectsManager().requestTaskInventoryUpdate(i);
                    }
                    SLInventory.this.StartUploadingNotecardContents(sLInventoryEntry, uuid2, z, bArr, taskListener9182);
                }
            });
            return;
        }
        if (sLInventoryEntry == null) {
            if (uuid == null) {
                if (onNotecardUpdatedListener != null) {
                    onNotecardUpdatedListener
                            .onNotecardUpdated(null,
                                    "Failed to upload inventory asset");
                }
                return;
            }
            Debug.Printf("Notecard: Creating new inventory entry.", new Object[0]);
            DoCreateInventoryItem(uuid, (z ? SLAssetType.AT_LSL_TEXT : SLAssetType.AT_NOTECARD).getTypeCode(), (z ? SLInventoryType.IT_LSL : SLInventoryType.IT_NOTECARD).getTypeCode(), str, str2, new OnInventoryCallbackListener() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.UpdateNotecard.2
                @Override // com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.OnInventoryCallbackListener
                public void onInventoryCallback(SLInventoryEntry entry) {
                    Intrinsics.checkNotNullParameter(entry, "entry");
                    SLInventory.this.onNotecardCreated(z, bArr, onNotecardUpdatedListener, entry);
                }
            });
            return;
        }
        if (!contentsChanged) {
            StartUploadingNotecardContents(sLInventoryEntry, null, z, bArr, onNotecardUpdatedListener);
            return;
        }
        sLInventoryEntry.name = str;
        sLInventoryEntry.description = str2;
        try {
            InventoryDB inventoryDB = this.db;
            Intrinsics.checkNotNull(inventoryDB);
            inventoryDB.saveEntry(sLInventoryEntry);
        } catch (DBObject.DatabaseBindingException e) {
            Debug.Warning(e);
        }
        Debug.Printf("Notecard: Updating existing inventory entry %s", sLInventoryEntry.uuid);
        DoUpdateInventoryItem(sLInventoryEntry, new OnInventoryCallbackListener() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.UpdateNotecard.3
            @Override // com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.OnInventoryCallbackListener
            public void onInventoryCallback(SLInventoryEntry entry) {
                Intrinsics.checkNotNullParameter(entry, "entry");
                SLInventory.this.onNotecardUpdatedExisting(z, bArr, onNotecardUpdatedListener, entry);
            }
        });
    }

    public final void UpdateStoreInventoryItem(final SLInventoryEntry sLInventoryEntry) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        try {
            InventoryDB inventoryDB = this.db;
            Intrinsics.checkNotNull(inventoryDB);
            inventoryDB.saveEntry(sLInventoryEntry);
            DoUpdateInventoryItem(sLInventoryEntry, new OnInventoryCallbackListener() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.UpdateStoreInventoryItem.1
                @Override // com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.OnInventoryCallbackListener
                public void onInventoryCallback(SLInventoryEntry entry) {
                    Intrinsics.checkNotNullParameter(entry, "entry");
                    SLInventory.this.onUpdateStoreInventoryItemCallback(sLInventoryEntry, entry);
                }
            });
        } catch (DBObject.DatabaseBindingException e) {
            Debug.Warning(e);
        }
    }

    public final boolean canMoveToTrash(SLInventoryEntry sLInventoryEntry) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        InventoryDB inventoryDB = this.db;
        Intrinsics.checkNotNull(inventoryDB);
        SLInventoryEntry sLInventoryEntry2 = this.rootFolder;
        Intrinsics.checkNotNull(sLInventoryEntry2);
        SLInventoryEntry findSpecialFolder = inventoryDB.findSpecialFolder(sLInventoryEntry2.get_id(), 14);
        if (findSpecialFolder == null || sLInventoryEntry.parent_id == findSpecialFolder.get_id()) {
            return false;
        }
        return true;
    }

    public final UUID findSpecialFolder(int i) {
        InventoryDB inventoryDB = this.db;
        Intrinsics.checkNotNull(inventoryDB);
        SLInventoryEntry sLInventoryEntry = this.rootFolder;
        Intrinsics.checkNotNull(sLInventoryEntry);
        SLInventoryEntry findSpecialFolder = inventoryDB.findSpecialFolder(sLInventoryEntry.get_id(), i);
        if (findSpecialFolder != null) {
            return findSpecialFolder.uuid;
        }
        return null;
    }

    public final UUID getCallingCardsFolderUUID() {
        if (this.rootFolder == null) {
            return null;
        }
        InventoryDB inventoryDB = this.db;
        Intrinsics.checkNotNull(inventoryDB);
        SLInventoryEntry sLInventoryEntry = this.rootFolder;
        Intrinsics.checkNotNull(sLInventoryEntry);
        SLInventoryEntry findSpecialFolder = inventoryDB.findSpecialFolder(sLInventoryEntry.get_id(), 2);
        if (findSpecialFolder == null) {
            return null;
        }
        return findSpecialFolder.uuid;
    }

    public final SLCaps getCaps() {
        return this.caps;
    }

    public final InventoryDB getDatabase() {
        InventoryDB inventoryDB = this.db;
        Intrinsics.checkNotNull(inventoryDB);
        return inventoryDB;
    }

    public final ExecutorService getExecutor() {
        if (this.executor == null) {
            this.executor = Executors.newSingleThreadExecutor();
        }
        ExecutorService executorService = this.executor;
        Intrinsics.checkNotNull(executorService);
        return executorService;
    }

    public final void onFetchCompleteInternal(long j, UUID uuid, boolean z, boolean z2) {
        ResultHandler<UUID, SLInventoryEntry> resultHandler;
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Debug.Printf("Inventory: onFetchComplete: folderId = '%s'", Long.valueOf(j));
        this.fetchRequests.remove(uuid);
        InventoryDB inventoryDB = this.db;
        Intrinsics.checkNotNull(inventoryDB);
        SLInventoryEntry findEntry = inventoryDB.findEntry(uuid);
        if (findEntry != null) {
            findEntry.sessionID = getCircuitInfoField().sessionID;
            findEntry.fetchFailed = !z;
            try {
                this.db.saveEntry(findEntry);
            } catch (DBObject.DatabaseBindingException e) {
                Debug.Warning(e);
            }
        }
        if (z) {
            ResultHandler<UUID, SLInventoryEntry> resultHandler2 = this.folderEntryResultHandler;
            if (resultHandler2 != null) {
                resultHandler2.onResultData(uuid, findEntry);
            }
        } else if (!z2 && (resultHandler = this.folderEntryResultHandler) != null) {
            resultHandler.onResultError(uuid, new InventoryFetchException("Failed to retrieve folder contents"));
        }
        updateFolderLoadingStatus(uuid);
    }

    public final void onRenameInventoryItemCallback(SLInventoryEntry sLInventoryEntry, SLInventoryEntry sLInventoryEntry2) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        Intrinsics.checkNotNullParameter(sLInventoryEntry2, "sLInventoryEntry2");
        UserManager userManager = this.userManager;
        Intrinsics.checkNotNull(userManager);
        InventoryManager inventoryManager = userManager.getInventoryManager();
        UUID uuid = sLInventoryEntry.uuid;
        Intrinsics.checkNotNull(uuid);
        inventoryManager.requestFolderUpdate(uuid);
        UserManager userManager2 = this.userManager;
        Intrinsics.checkNotNull(userManager2);
        InventoryManager inventoryManager2 = userManager2.getInventoryManager();
        UUID uuid2 = sLInventoryEntry.parentUUID;
        Intrinsics.checkNotNull(uuid2);
        inventoryManager2.requestFolderUpdate(uuid2);
    }

    public final void onUpdateStoreInventoryItemCallback(SLInventoryEntry sLInventoryEntry, SLInventoryEntry sLInventoryEntry2) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        Intrinsics.checkNotNullParameter(sLInventoryEntry2, "sLInventoryEntry2");
        UserManager userManager = this.userManager;
        Intrinsics.checkNotNull(userManager);
        InventoryManager inventoryManager = userManager.getInventoryManager();
        UUID uuid = sLInventoryEntry.parentUUID;
        Intrinsics.checkNotNull(uuid);
        inventoryManager.requestFolderUpdate(uuid);
    }

    public final void onStartUploadingNotecardContents(SLInventoryEntry sLInventoryEntry, byte[] bArr, UUID uuid, boolean z, OnNotecardUpdatedListener onNotecardUpdatedListener) throws Throwable {
        String uploadResult;
        Debug.Printf("Notecard: Starting to upload contents for entry %s", sLInventoryEntry != null ? sLInventoryEntry.uuid : null);
        /* BUILD 9.174: a save must always complete
         * through the listener. Any unexpected
         * throwable from the upload (parse, HTTP,
         * DB) previously escaped on the executor
         * thread: no callback, editor stuck in its
         * saving state, and the failure looked like
         * a disconnect. Convert to the same failure
         * result the caught paths return. */
        try {
            if (bArr != null) {
                Intrinsics.checkNotNull(sLInventoryEntry);
                uploadResult = UploadNotecardContents(sLInventoryEntry, uuid, z, bArr);
            } else {
                uploadResult = null;
            }
        } catch (Throwable th9174) {
            Debug.Warning(th9174);
            uploadResult = "Failed to upload inventory asset";
        }
        Debug.Printf("Notecard: Notecard entry %s updated", sLInventoryEntry != null ? sLInventoryEntry.uuid : null);
        if (onNotecardUpdatedListener != null) {
            onNotecardUpdatedListener.onNotecardUpdated(sLInventoryEntry, uploadResult);
        }
    }

    public final void onNotecardCreated(boolean z, byte[] bArr, OnNotecardUpdatedListener onNotecardUpdatedListener, SLInventoryEntry sLInventoryEntry) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        StartUploadingNotecardContents(sLInventoryEntry, null, z, bArr, onNotecardUpdatedListener);
    }

    public final void onNotecardUpdatedExisting(boolean z, byte[] bArr, OnNotecardUpdatedListener onNotecardUpdatedListener, SLInventoryEntry sLInventoryEntry) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        StartUploadingNotecardContents(sLInventoryEntry, null, z, bArr, onNotecardUpdatedListener);
    }

    public final void onCopyInventoryFromNotecard(UUID uuid, UUID uuid2, UUID uuid3, Runnable runnable) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        Intrinsics.checkNotNullParameter(uuid3, "uuid3");
        try {
            new LLSDXMLRequest().PerformRequest(getCaps().getCapabilityOrThrow(SLCaps.SLCapability.CopyInventoryFromNotecard), new LLSDMap(new LLSDMap.LLSDMapEntry("notecard-id", new LLSDUUID(uuid)), new LLSDMap.LLSDMapEntry("object-id", new LLSDUUID()), new LLSDMap.LLSDMapEntry("item-id", new LLSDUUID(uuid2)), new LLSDMap.LLSDMapEntry("folder-id", new LLSDUUID(uuid3)), new LLSDMap.LLSDMapEntry("callback-id", new LLSDInt(0))));
        } catch (SLCaps.NoSuchCapabilityException e) {
            Debug.Warning(e);
        } catch (LLSDException e2) {
            Debug.Warning(e2);
        } catch (IOException e3) {
            Debug.Warning(e3);
        }
        if (runnable != null) {
            runnable.run();
        }
    }

    public final void onCopyObjectContents(String str, final ImmutableSet<UUID> immutableSet, final int i, final Function<UUID, Void> function) {
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(immutableSet, "immutableSet");
        Intrinsics.checkNotNullParameter(function, "function");
        SLInventoryEntry sLInventoryEntry = this.rootFolder;
        Intrinsics.checkNotNull(sLInventoryEntry);
        DoCreateNewFolder(sLInventoryEntry, str, true, new Function<UUID, Void>() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.onCopyObjectContents.1
            @Override // com.google.common.base.Function
            public Void apply(UUID uuid) {
                if (uuid != null) {
                    UnmodifiableIterator<UUID> it = immutableSet.iterator();
                    while (it.hasNext()) {
                        UUID itemUuid = it.next();
                        SLInventory sLInventory = SLInventory.this;
                        int i2 = i;
                        Intrinsics.checkNotNull(itemUuid);
                        sLInventory.MoveTaskInventory(uuid, i2, itemUuid);
                    }
                }
                function.apply(uuid);
                return null;
            }
        });
    }

    public final void onFetchComplete(SLInventoryFetchRequest sLInventoryFetchRequest, final UUID uuid, final long j, final boolean z, final boolean z2) {
        Intrinsics.checkNotNullParameter(sLInventoryFetchRequest, "sLInventoryFetchRequest");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        if (this.dbExecutor != null) {
            this.dbExecutor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventory$$ExternalSyntheticLambda7
                @Override // java.lang.Runnable
                public final void run() {
                    SLInventory.onFetchComplete$lambda$8(SLInventory.this, j, uuid, z, z2);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onFetchComplete$lambda$8(SLInventory this$0, long $j, UUID uuid, boolean $z, boolean $z2) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(uuid, "$uuid");
        this$0.onFetchCompleteInternal($j, uuid, $z, $z2);
    }
    /* BUILD 9.182 PBR material apply (Firestorm
     * LLGLTFMaterialList::queueApply +
     * modifyMaterialCoro): POST the
     * ModifyMaterialParams capability an LLSD
     * array of {object_id, side, asset_id,
     * gltf_json:""} -- empty gltf_json clears any
     * override so the material asset shows as
     * authored. One request per side so a side
     * the prim does not have cannot reject the
     * faces it does; sides -1 means all of
     * 0..8. Blocking: call off the UI thread.
     * Returns how many sides the sim accepted. */
    public final int applyPbrMaterial9182(
            UUID objectID, int side,
            UUID materialAssetID) {
        if (objectID == null
                || materialAssetID == null) {
            return 0;
        }
        String cap;
        try {
            cap = getCaps().getCapabilityOrThrow(
                    SLCaps.SLCapability
                            .ModifyMaterialParams);
        } catch (Exception e) {
            return 0;
        }
        int first = side < 0 ? 0 : side;
        int last = side < 0 ? 8 : side;
        int ok = 0;
        for (int s = first; s <= last; s++) {
            try {
                LLSDArray body = new LLSDArray();
                body.add(new LLSDMap(
                        new LLSDMap.LLSDMapEntry(
                                "object_id",
                                new LLSDUUID(objectID)),
                        new LLSDMap.LLSDMapEntry(
                                "side",
                                new LLSDInt(s)),
                        new LLSDMap.LLSDMapEntry(
                                "asset_id",
                                new LLSDUUID(
                                        materialAssetID)),
                        new LLSDMap.LLSDMapEntry(
                                "gltf_json",
                                new LLSDString(""))));
                /* BUILD 9.183: count only a reply
                 * that says success (Firestorm
                 * modifyMaterialCoro checks
                 * result["success"]); 9.182 counted
                 * any HTTP reply, so a sim refusal
                 * still toasted "applied". A reply
                 * with no success key keeps the old
                 * count (some regions omit it). */
                com.lumiyaviewer.lumiya.slproto.llsd
                        .LLSDNode reply =
                        new LLSDXMLRequest()
                                .PerformRequest(
                                        cap, body);
                boolean accepted = true;
                try {
                    if (reply != null
                            && reply.keyExists(
                                    "success")) {
                        accepted = reply.byKey(
                                "success")
                                .asBoolean();
                    }
                } catch (Exception ignored) {
                }
                if (accepted) {
                    ok++;
                }
            } catch (Exception e) {
                Debug.Warning(e);
            }
        }
        if (ok > 0) {
            com.lumiyaviewer.lumiya.render.Perf9182
                    .pbrApply9182++;
        }
        return ok;
    }

}
