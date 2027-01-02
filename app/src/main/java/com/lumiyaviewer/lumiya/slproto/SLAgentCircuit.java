package com.lumiyaviewer.lumiya.slproto;

import kotlin.text.KtTextDefaults;

import com.google.common.base.Objects;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.common.logging.nano.Vr;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.dao.Friend;
import com.lumiyaviewer.lumiya.GridConnectionService;
import com.lumiyaviewer.lumiya.dao.UserName;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.eventbus.EventRateLimiter;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.slproto.auth.SLAuthReply;
import com.lumiyaviewer.lumiya.slproto.caps.SLCapEventQueue;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatBalanceChangedEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatConferenceInvitationEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatFriendshipOfferedEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatFriendshipResultEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatGroupInvitationEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatInventoryItemOfferedByGroupNoticeEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatInventoryItemOfferedByYouEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatInventoryItemOfferedEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatLureEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatLureRequestEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatLureRequestedEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatOnlineOfflineEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatScriptDialog;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatSystemMessageEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatTextBoxDialog;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.events.SLObjectPayInfoEvent;
import com.lumiyaviewer.lumiya.slproto.events.SLRegionInfoChangedEvent;
import com.lumiyaviewer.lumiya.slproto.events.SLTeleportResultEvent;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLAsyncRequest;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.messages.AcceptFriendship;
import com.lumiyaviewer.lumiya.slproto.messages.MultipleObjectUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.AgentFOV;
import com.lumiyaviewer.lumiya.slproto.messages.AgentMovementComplete;
import com.lumiyaviewer.lumiya.slproto.messages.AgentPause;
import com.lumiyaviewer.lumiya.slproto.messages.AgentResume;
import com.lumiyaviewer.lumiya.slproto.messages.AlertMessage;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarAnimation;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectAnimation;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarInterestsReply;
import com.lumiyaviewer.lumiya.slproto.messages.ChangeUserRights;
import com.lumiyaviewer.lumiya.slproto.messages.ChatFromSimulator;
import com.lumiyaviewer.lumiya.slproto.messages.ChatFromViewer;
import com.lumiyaviewer.lumiya.slproto.messages.CompleteAgentMovement;
import com.lumiyaviewer.lumiya.slproto.messages.DeRezObject;
import com.lumiyaviewer.lumiya.slproto.messages.EstateOwnerMessage;
import com.lumiyaviewer.lumiya.slproto.messages.GenericMessage;
import com.lumiyaviewer.lumiya.slproto.messages.GrantUserRights;
import com.lumiyaviewer.lumiya.slproto.messages.ImprovedInstantMessage;
import com.lumiyaviewer.lumiya.ui.settings.PrivacyAlarm;
import com.lumiyaviewer.lumiya.slproto.messages.ImprovedTerseObjectUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.KillObject;
import com.lumiyaviewer.lumiya.slproto.messages.LargeGenericMessage;
import com.lumiyaviewer.lumiya.slproto.messages.LayerData;
import com.lumiyaviewer.lumiya.slproto.messages.LoadURL;
import com.lumiyaviewer.lumiya.slproto.messages.LogoutRequest;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectBuy;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectDeGrab;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectGrab;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectProperties;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectDeselect;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectSelect;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectPosition;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectRotation;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdateCached;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdateCompressed;
import com.lumiyaviewer.lumiya.slproto.messages.OfflineNotification;
import com.lumiyaviewer.lumiya.slproto.messages.OnlineNotification;
import com.lumiyaviewer.lumiya.slproto.messages.PayPriceReply;
import com.lumiyaviewer.lumiya.slproto.messages.RegionHandshake;
import com.lumiyaviewer.lumiya.slproto.messages.RegionHandshakeReply;
import com.lumiyaviewer.lumiya.slproto.messages.RequestMultipleObjects;
import com.lumiyaviewer.lumiya.slproto.messages.RequestPayPrice;
import com.lumiyaviewer.lumiya.slproto.messages.RetrieveInstantMessages;
import com.lumiyaviewer.lumiya.slproto.messages.RezObject;
import com.lumiyaviewer.lumiya.slproto.messages.ScriptDialog;
import com.lumiyaviewer.lumiya.slproto.messages.ScriptDialogReply;
import com.lumiyaviewer.lumiya.slproto.messages.SimulatorViewerTimeMessage;
import com.lumiyaviewer.lumiya.slproto.messages.StartLure;
import com.lumiyaviewer.lumiya.slproto.messages.TeleportFailed;
import com.lumiyaviewer.lumiya.slproto.messages.TeleportLandmarkRequest;
import com.lumiyaviewer.lumiya.slproto.messages.TeleportLocal;
import com.lumiyaviewer.lumiya.slproto.messages.TeleportLocationRequest;
import com.lumiyaviewer.lumiya.slproto.messages.TeleportLureRequest;
import com.lumiyaviewer.lumiya.slproto.messages.TeleportProgress;
import com.lumiyaviewer.lumiya.slproto.messages.TeleportStart;
import com.lumiyaviewer.lumiya.slproto.messages.TerminateFriendship;
import com.lumiyaviewer.lumiya.slproto.messages.UseCircuitCode;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarControl;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.SLParticleSim;
import com.lumiyaviewer.lumiya.slproto.modules.SLSoundPlayer;
import com.lumiyaviewer.lumiya.slproto.modules.finance.SLFinancialInfo;
import com.lumiyaviewer.lumiya.slproto.modules.groups.AvatarGroupList;
import com.lumiyaviewer.lumiya.slproto.modules.mutelist.MuteType;
import com.lumiyaviewer.lumiya.slproto.modules.mutelist.SLMuteList;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice;
import com.lumiyaviewer.lumiya.slproto.objects.PayInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.spatial.SpatialIndex;
import com.lumiyaviewer.lumiya.slproto.messages.ViewerEffect;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData;
import com.lumiyaviewer.lumiya.slproto.objects.UnsupportedObjectTypeException;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.media.MediaSurfaceManager;
import com.lumiyaviewer.lumiya.media.ParcelMediaState;
import com.lumiyaviewer.lumiya.slproto.messages.ParcelMediaUpdate;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaDataClient;
import com.lumiyaviewer.lumiya.slproto.prims.SLMaterialStore;
import com.lumiyaviewer.lumiya.slproto.terrain.TerrainData;
import com.lumiyaviewer.lumiya.slproto.types.EDeRezDestination;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3d;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ConferenceSessions;
import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSourceConference;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSourceObject;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSourceUnknown;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSourceUser;
import com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterList;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.FriendManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.InventoryManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.MyAvatarState;
import com.lumiyaviewer.lumiya.slproto.users.manager.ObjectsManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.Charsets;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLAgentCircuit.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000ê\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010#\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\n\n\u0002\u0010\u0005\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0013\n\u0002\u0010\u0011\n\u0002\b\u0010\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0010\u0007\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\u0010\u0012\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u00012\u00020\u0002B1\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\b\u0010\t\u001a\u0004\u0018\u00010\n\u0012\b\u0010\u000b\u001a\u0004\u0018\u00010\f¢\u0006\u0002\u0010\rJ\u0016\u00109\u001a\u00020:2\u0006\u0010;\u001a\u00020\u00132\u0006\u0010<\u001a\u00020\u0013J0\u0010=\u001a\u00020:2\u0006\u0010>\u001a\u00020#2\u0006\u0010?\u001a\u00020\u00112\u0006\u0010;\u001a\u00020\u00132\u0006\u0010<\u001a\u00020\u00132\b\u0010@\u001a\u0004\u0018\u00010\u0013J\u0016\u0010A\u001a\u00020:2\u0006\u0010;\u001a\u00020\u00132\u0006\u0010B\u001a\u000202J\u001e\u0010C\u001a\u00020:2\u0006\u0010>\u001a\u00020#2\u0006\u0010D\u001a\u00020E2\u0006\u0010F\u001a\u00020#J\b\u0010G\u001a\u00020:H\u0016J\u0016\u0010H\u001a\u00020:2\u0006\u0010>\u001a\u00020#2\u0006\u0010I\u001a\u00020JJ\b\u0010K\u001a\u00020:H\u0002J\b\u0010L\u001a\u00020:H\u0002J\u000e\u0010M\u001a\u00020:2\u0006\u0010;\u001a\u00020\u0013J \u0010N\u001a\u00020:2\b\u0010;\u001a\u0004\u0018\u00010\u00132\u0006\u0010>\u001a\u00020#2\u0006\u0010F\u001a\u00020#J\u0010\u0010O\u001a\u00020:2\u0006\u0010P\u001a\u00020QH\u0016J\u0010\u0010R\u001a\u00020:2\u0006\u0010S\u001a\u00020TH\u0016J\u0010\u0010U\u001a\u00020:2\u0006\u0010V\u001a\u00020WH\u0016J\u0010\u0010X\u001a\u00020:2\u0006\u0010Y\u001a\u00020ZH\u0016J\u0010\u0010[\u001a\u00020:2\u0006\u0010\\\u001a\u00020]H\u0016J\u0010\u0010^\u001a\u00020:2\u0006\u0010_\u001a\u00020\u001aH\u0002J\u001e\u0010`\u001a\u00020:2\u0006\u0010a\u001a\u00020&2\u0006\u0010b\u001a\u00020c2\u0006\u0010?\u001a\u00020\u0011J\u0010\u0010d\u001a\u00020:2\u0006\u0010e\u001a\u00020fH\u0016J\u0010\u0010g\u001a\u00020:2\u0006\u0010h\u001a\u00020iH\u0002J\u0010\u0010j\u001a\u00020:2\u0006\u0010h\u001a\u00020iH\u0002J\u0018\u0010k\u001a\u00020:2\u0006\u0010a\u001a\u00020&2\u0006\u0010?\u001a\u00020\u0011H\u0002J\u0010\u0010l\u001a\u00020:2\u0006\u0010h\u001a\u00020iH\u0002J\u0010\u0010m\u001a\u00020:2\u0006\u0010n\u001a\u00020oH\u0016J\u0018\u0010p\u001a\u00020:2\u0006\u0010q\u001a\u00020.2\u0006\u0010r\u001a\u00020sH\u0002J\u0018\u0010t\u001a\u00020:2\u0006\u0010q\u001a\u00020.2\u0006\u0010r\u001a\u00020sH\u0002J\u0010\u0010u\u001a\u00020:2\u0006\u0010q\u001a\u00020.H\u0016J\u0010\u0010v\u001a\u00020:2\u0006\u0010w\u001a\u00020xH\u0016J\u0010\u0010y\u001a\u00020:2\u0006\u0010z\u001a\u00020{H\u0016J\u0010\u0010|\u001a\u00020:2\u0006\u0010}\u001a\u00020~H\u0016J\u0012\u0010\u007f\u001a\u00020:2\b\u0010\u0080\u0001\u001a\u00030\u0081\u0001H\u0016J\u0013\u0010\u0082\u0001\u001a\u00020:2\b\u0010\u0083\u0001\u001a\u00030\u0084\u0001H\u0016J\u0013\u0010\u0085\u0001\u001a\u00020:2\b\u0010\u0086\u0001\u001a\u00030\u0087\u0001H\u0016J\u0013\u0010\u0088\u0001\u001a\u00020:2\b\u0010\u0089\u0001\u001a\u00030\u008a\u0001H\u0016J\u0013\u0010\u008b\u0001\u001a\u00020:2\b\u0010\u008c\u0001\u001a\u00030\u008d\u0001H\u0016J\u0013\u0010\u008e\u0001\u001a\u00020:2\b\u0010\u008f\u0001\u001a\u00030\u0090\u0001H\u0016J\u0013\u0010\u0091\u0001\u001a\u00020:2\b\u0010\u0092\u0001\u001a\u00030\u0093\u0001H\u0016J\u0013\u0010\u0094\u0001\u001a\u00020:2\b\u0010\u0095\u0001\u001a\u00030\u0096\u0001H\u0016J\u0013\u0010\u0097\u0001\u001a\u00020:2\b\u0010\u0098\u0001\u001a\u00030\u0099\u0001H\u0016J\u0013\u0010\u009a\u0001\u001a\u00020:2\b\u0010\u009b\u0001\u001a\u00030\u009c\u0001H\u0016J\u0013\u0010\u009d\u0001\u001a\u00020:2\b\u0010\u009e\u0001\u001a\u00030\u009f\u0001H\u0016J\u0019\u0010 \u0001\u001a\u00020:2\u0006\u0010q\u001a\u00020.2\u0006\u0010r\u001a\u00020sH\u0002J\u0013\u0010¡\u0001\u001a\u00020:2\b\u0010¢\u0001\u001a\u00030£\u0001H\u0016J\u0011\u0010¤\u0001\u001a\u00020:2\u0006\u0010h\u001a\u00020iH\u0002J\u0013\u0010¤\u0001\u001a\u00020:2\b\u0010¥\u0001\u001a\u00030¦\u0001H\u0016J\u0011\u0010§\u0001\u001a\u00020:2\u0006\u0010h\u001a\u00020iH\u0002J\u0013\u0010¨\u0001\u001a\u00020:2\b\u0010©\u0001\u001a\u00030ª\u0001H\u0016J\u0013\u0010«\u0001\u001a\u00020:2\b\u0010¬\u0001\u001a\u00030\u00ad\u0001H\u0016J\u0013\u0010®\u0001\u001a\u00020:2\b\u0010¯\u0001\u001a\u00030°\u0001H\u0016J\u0019\u0010±\u0001\u001a\u00020:2\u0006\u0010r\u001a\u00020s2\u0006\u0010?\u001a\u00020\u0011H\u0002J\u0019\u0010²\u0001\u001a\u00020:2\u0006\u0010;\u001a\u00020\u00132\b\u0010³\u0001\u001a\u00030´\u0001J\u0017\u0010µ\u0001\u001a\u00020:2\u0006\u0010;\u001a\u00020\u00132\u0006\u0010B\u001a\u000202J\u0011\u0010¶\u0001\u001a\u00020:2\u0006\u0010_\u001a\u00020\u001aH\u0016J\t\u0010·\u0001\u001a\u00020:H\u0016J\t\u0010¸\u0001\u001a\u00020:H\u0016J\t\u0010¹\u0001\u001a\u00020:H\u0002J\t\u0010º\u0001\u001a\u00020:H\u0002J\t\u0010»\u0001\u001a\u00020:H\u0016J\t\u0010¼\u0001\u001a\u00020:H\u0016J\u000f\u0010½\u0001\u001a\u00020:2\u0006\u0010;\u001a\u00020\u0013J\u0010\u0010¾\u0001\u001a\u00020:2\u0007\u0010¿\u0001\u001a\u00020\u001eJ\u0017\u0010À\u0001\u001a\u00020:2\u0006\u0010;\u001a\u00020\u00132\u0006\u0010B\u001a\u000202J\u000f\u0010Á\u0001\u001a\u00020\u00112\u0006\u0010>\u001a\u00020#J\u0011\u0010Â\u0001\u001a\u00020:2\b\u0010³\u0001\u001a\u00030´\u0001J\t\u0010Ã\u0001\u001a\u00020:H\u0002J\u0017\u0010Ä\u0001\u001a\u00020:2\u0006\u0010a\u001a\u00020&2\u0006\u0010B\u001a\u000202J\u0007\u0010Å\u0001\u001a\u00020:J'\u0010Æ\u0001\u001a\u00020:2\u0006\u0010B\u001a\u0002022\u000e\u0010Ç\u0001\u001a\t\u0012\u0004\u0012\u0002020È\u0001H\u0002¢\u0006\u0003\u0010É\u0001J%\u0010Ê\u0001\u001a\u00020:2\u0006\u0010B\u001a\u0002022\u000e\u0010Ç\u0001\u001a\t\u0012\u0004\u0012\u0002020È\u0001¢\u0006\u0003\u0010É\u0001J\u0017\u0010Ë\u0001\u001a\u00020:2\u0006\u0010;\u001a\u00020\u00132\u0006\u0010B\u001a\u000202J\u0011\u0010Ì\u0001\u001a\u00020:2\u0006\u0010;\u001a\u00020\u0013H\u0002J\u0017\u0010Í\u0001\u001a\u00020\u00112\u0006\u0010;\u001a\u00020\u00132\u0006\u0010B\u001a\u000202J!\u0010Í\u0001\u001a\u00020\u00112\u0006\u0010;\u001a\u00020\u00132\u0006\u0010B\u001a\u0002022\u0006\u0010>\u001a\u00020#H\u0002J\u0010\u0010Î\u0001\u001a\u00020:2\u0007\u0010Ï\u0001\u001a\u000202J\u0019\u0010Î\u0001\u001a\u00020:2\u0007\u0010Ï\u0001\u001a\u0002022\u0007\u0010Ð\u0001\u001a\u00020\u0011J\u0007\u0010Ñ\u0001\u001a\u00020:J\t\u0010Ò\u0001\u001a\u00020:H\u0002J'\u0010Ó\u0001\u001a\u00020:2\u0006\u0010;\u001a\u00020\u00132\u0006\u0010>\u001a\u00020#2\u0006\u0010F\u001a\u00020#2\u0006\u0010B\u001a\u000202J\u0007\u0010Ô\u0001\u001a\u00020:J\u000f\u0010Õ\u0001\u001a\u00020:2\u0006\u0010;\u001a\u00020\u0013J\u0007\u0010Ö\u0001\u001a\u00020:J\u0011\u0010×\u0001\u001a\u00020:2\b\u0010Ø\u0001\u001a\u00030Ù\u0001J\u000f\u0010Ú\u0001\u001a\u00020:2\u0006\u0010;\u001a\u00020\u0013J\u0011\u0010Û\u0001\u001a\u00020\u00112\b\u0010Ø\u0001\u001a\u00030Ù\u0001J\u000f\u0010Ü\u0001\u001a\u00020:2\u0006\u0010;\u001a\u00020\u0013J)\u0010Ý\u0001\u001a\u00020:2\u0007\u0010Þ\u0001\u001a\u00020!2\u0006\u0010>\u001a\u00020#2\u0006\u0010F\u001a\u00020#2\u0007\u0010ß\u0001\u001a\u00020#J\u000f\u0010à\u0001\u001a\u00020:2\u0006\u0010>\u001a\u00020#J^\u0010á\u0001\u001a\u00020:2\u0007\u0010¿\u0001\u001a\u00020\u001e2\u0006\u0010>\u001a\u00020#2\b\u0010â\u0001\u001a\u00030ã\u00012\b\u0010ä\u0001\u001a\u00030ã\u00012\b\u0010å\u0001\u001a\u00030ã\u00012\b\u0010æ\u0001\u001a\u00030ã\u00012\b\u0010ç\u0001\u001a\u00030ã\u00012\b\u0010è\u0001\u001a\u00030ã\u00012\b\u0010é\u0001\u001a\u00030ã\u0001J\u0007\u0010ê\u0001\u001a\u00020:J\u0007\u0010ë\u0001\u001a\u00020:J\u000b\u0010ì\u0001\u001a\u0004\u0018\u00010\u0013H\u0002J\n\u0010í\u0001\u001a\u0005\u0018\u00010î\u0001J\u000b\u0010ï\u0001\u001a\u0004\u0018\u000102H\u0007J\u0007\u0010ð\u0001\u001a\u00020\u0013J\t\u0010ñ\u0001\u001a\u0004\u0018\u00010\nJ\u0007\u0010ò\u0001\u001a\u00020\u0011J\u0007\u0010ó\u0001\u001a\u00020&J\t\u0010ô\u0001\u001a\u0004\u0018\u00010(J\t\u0010õ\u0001\u001a\u00020\u0011H\u0002J\u0012\u0010ö\u0001\u001a\u0005\u0018\u00010÷\u00012\u0006\u0010>\u001a\u00020#J\u0007\u0010ø\u0001\u001a\u00020!J\t\u0010ù\u0001\u001a\u0004\u0018\u000102J\u0007\u0010ú\u0001\u001a\u00020\u0013J\u0019\u0010û\u0001\u001a\u00020\u00112\u0006\u0010a\u001a\u00020&2\u0006\u0010b\u001a\u00020cH\u0002J\u000f\u0010ü\u0001\u001a\u00020\u00112\u0006\u0010;\u001a\u00020\u0013J\u0007\u0010ý\u0001\u001a\u00020:J\u001b\u0010þ\u0001\u001a\u00020:2\b\u0010³\u0001\u001a\u00030´\u00012\u0006\u0010;\u001a\u00020\u0013H\u0002J\u0007\u0010ÿ\u0001\u001a\u00020:J\u0012\u0010\u0080\u0002\u001a\u00020:2\t\u0010¿\u0001\u001a\u0004\u0018\u00010\u001eJ\u0013\u0010\u0081\u0002\u001a\u00020:2\b\u0010\u0082\u0002\u001a\u00030\u0083\u0002H\u0002J'\u0010\u0084\u0002\u001a\u00020:2\t\u0010\u0085\u0002\u001a\u0004\u0018\u0001022\u0011\u0010\u0086\u0002\u001a\f\u0012\u0007\u0012\u0005\u0018\u00010\u0088\u00020\u0087\u0002H\u0002J\u0017\u0010\u0089\u0002\u001a\u00020:2\u0006\u0010;\u001a\u00020\u00132\u0006\u0010?\u001a\u00020\u0011J\u0012\u0010\u008a\u0002\u001a\u00020:2\u0007\u0010\u008b\u0002\u001a\u00020\u0011H\u0016R\u0018\u0010\u000e\u001a\f\u0012\u0002\b\u0003\u0012\u0002\b\u0003\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0014\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00160\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0017\u001a\u0004\u0018\u00010\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u001a0\u0019X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u001c\u001a\u000e\u0012\u0004\u0012\u00020\u0013\u0012\u0004\u0012\u00020\u001e0\u001dX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020!X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020#X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020!X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010%\u001a\u00020&X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010'\u001a\u0004\u0018\u00010(X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010)\u001a\u000e\u0012\u0004\u0012\u00020\u0013\u0012\u0004\u0012\u00020\u001e0\u001dX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010*\u001a\u00020+X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010,\u001a\b\u0012\u0004\u0012\u00020.0-X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010/\u001a\u00020!X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u00100\u001a\u0004\u0018\u00010\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u00101\u001a\u0004\u0018\u000102X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u00103\u001a\b\u0012\u0004\u0012\u00020\u001304X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u00105\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u00106\u001a\b\u0012\u0004\u0012\u00020\u001304X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u00107\u001a\u0004\u0018\u000108X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u008c\u0002"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "Lcom/lumiyaviewer/lumiya/slproto/SLThreadingCircuit;", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCapEventQueue$ICapsEventHandler;", "sLGridConnection", "Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;", "sLCircuitInfo", "Lcom/lumiyaviewer/lumiya/slproto/SLCircuitInfo;", "sLAuthReply", "Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthReply;", "sLCaps", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;", "sLTempCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLTempCircuit;", "(Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;Lcom/lumiyaviewer/lumiya/slproto/SLCircuitInfo;Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthReply;Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;Lcom/lumiyaviewer/lumiya/slproto/SLTempCircuit;)V", "agentNameSubscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "agentPaused", "", "agentUUID", "Ljava/util/UUID;", "agentUserName", "Ljava/util/concurrent/atomic/AtomicReference;", "Lcom/lumiyaviewer/lumiya/dao/UserName;", "caps", "capsEventQueue", "Ljava/util/concurrent/ConcurrentLinkedQueue;", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCapEventQueue$CapsEvent;", "doingObjectSelection", "forceNeedObjectNames", "", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "isEstateManager", "lastObjectSelection", "", "lastPauseId", "", "lastVisibleActivities", "localChatterID", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "modules", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModules;", "objectNamesRequested", "objectPropertiesRateLimiter", "Lcom/lumiyaviewer/lumiya/eventbus/EventRateLimiter;", "pendingGroupMessages", "", "Lcom/lumiyaviewer/lumiya/slproto/messages/ImprovedInstantMessage;", "regionHandle", "regionID", "regionName", "", "startedGroupSessions", "", "teleportRequestSent", "typingUsers", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "AcceptFriendship", "", "uuid", "uuid2", "AcceptInventoryOffer", "i", "z", "uuid3", "AddFriend", "str", "BuyObject", "b", "", "i2", "CloseCircuit", "DerezObject", "eDeRezDestination", "Lcom/lumiyaviewer/lumiya/slproto/types/EDeRezDestination;", "DoAgentPause", "DoAgentResume", "DoRequestPayPrice", "GenerateChatMoneyEvent", "HandleAgentMovementComplete", "agentMovementComplete", "Lcom/lumiyaviewer/lumiya/slproto/messages/AgentMovementComplete;", "HandleAlertMessage", "alertMessage", "Lcom/lumiyaviewer/lumiya/slproto/messages/AlertMessage;", "HandleAvatarAnimation", "avatarAnimation", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAnimation;", "HandleAvatarAppearance", "avatarAppearance", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAppearance;", "HandleAvatarInterestsReply", "avatarInterestsReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarInterestsReply;", "HandleCapsEvent", "capsEvent", "HandleChatEvent", ChatterFragment.CHATTER_ID_KEY, "sLChatEvent", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "HandleChatFromSimulator", "chatFromSimulator", "Lcom/lumiyaviewer/lumiya/slproto/messages/ChatFromSimulator;", "HandleChatterBoxInvitation", "lLSDNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "HandleChatterBoxSessionStartReply", "HandleChatterOnlineStatus", "HandleEstablishAgentCommunication", "HandleGenericMessage", "genericMessage", "Lcom/lumiyaviewer/lumiya/slproto/messages/GenericMessage;", "HandleGroupNotice", "improvedInstantMessage", "chatMessageSource", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;", "HandleIM", "HandleImprovedInstantMessage", "HandleImprovedTerseObjectUpdate", "improvedTerseObjectUpdate", "Lcom/lumiyaviewer/lumiya/slproto/messages/ImprovedTerseObjectUpdate;", "HandleKillObject", "killObject", "Lcom/lumiyaviewer/lumiya/slproto/messages/KillObject;", "HandleLargeGenericMessage", "largeGenericMessage", "Lcom/lumiyaviewer/lumiya/slproto/messages/LargeGenericMessage;", "HandleLayerData", "layerData", "Lcom/lumiyaviewer/lumiya/slproto/messages/LayerData;", "HandleLoadURL", "loadURL", "Lcom/lumiyaviewer/lumiya/slproto/messages/LoadURL;", "HandleObjectProperties", "objectProperties", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectProperties;", "HandleObjectUpdate", "objectUpdate", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectUpdate;", "HandleObjectUpdateCached", "objectUpdateCached", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectUpdateCached;", "HandleObjectUpdateCompressed", "objectUpdateCompressed", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectUpdateCompressed;", "HandleOfflineNotification", "offlineNotification", "Lcom/lumiyaviewer/lumiya/slproto/messages/OfflineNotification;", "HandleOnlineNotification", "onlineNotification", "Lcom/lumiyaviewer/lumiya/slproto/messages/OnlineNotification;", "HandlePayPriceReply", "payPriceReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/PayPriceReply;", "HandleRegionHandshake", "regionHandshake", "Lcom/lumiyaviewer/lumiya/slproto/messages/RegionHandshake;", "HandleScriptDialog", "scriptDialog", "Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptDialog;", "HandleSessionIM", "HandleSimulatorViewerTimeMessage", "simulatorViewerTimeMessage", "Lcom/lumiyaviewer/lumiya/slproto/messages/SimulatorViewerTimeMessage;", "HandleTeleportFailed", "teleportFailed", "Lcom/lumiyaviewer/lumiya/slproto/messages/TeleportFailed;", "HandleTeleportFinish", "HandleTeleportLocal", "teleportLocal", "Lcom/lumiyaviewer/lumiya/slproto/messages/TeleportLocal;", "HandleTeleportProgress", "teleportProgress", "Lcom/lumiyaviewer/lumiya/slproto/messages/TeleportProgress;", "HandleTeleportStart", "teleportStart", "Lcom/lumiyaviewer/lumiya/slproto/messages/TeleportStart;", "HandleTypingNotification", "OfferInventoryItem", "sLInventoryEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "OfferTeleport", "OnCapsEvent", "ProcessIdle", "ProcessNetworkError", "ProcessObjectSelection", "ProcessObjectSelectionTimeout", "ProcessTimeout", "ProcessWakeup", "RemoveFriend", "RequestObjectName", "sLObjectInfo", "RequestTeleport", "RestartRegion", "RezObject", "SendAgentFOV", "SendChatMessage", "SendCompleteAgentMovement", "SendEstateOwnerMessage", "strArr", "", "(Ljava/lang/String;[Ljava/lang/String;)V", "SendGenericMessage", "SendGroupInstantMessage", "SendGroupSessionStart", "SendInstantMessage", "SendLocalChatMessage", "strIn", "checkTriggers", "SendLogoutRequest", "SendRetrieveInstantMessages", "SendScriptDialogReply", "SendUseCode", "StartGroupSessionForVoice", "SynchronizeChatHistory", "TeleportToGlobalPosition", "lLVector3", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "TeleportToLandmarkAsset", "TeleportToLocalPosition", "TeleportToLure", "TeleportToRegion", "j", "i3", "TouchObject", "TouchObjectFace", "f", "", "f2", "f3", "f4", "f5", "f6", "f7", "TryWakeUp", "UnpauseAgent", "getActiveGroupID", "getAgentGlobalPosition", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3d;", "getAgentSLURL", "getAgentUUID", "getCaps", "getIsEstateManager", "getLocalChatterID", "getModules", "getNeedObjectNames", "getObjectProfile", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectProfileData;", "getRegionHandle", "getRegionName", "getSessionID", "isEventMuted", "isUserTyping", "notifyObjectPropertiesChange", "offerInventoryItemInternal", "onNetworkRebound", "processMyAttachmentUpdate", "processMyAvatarUpdate", "sLObjectAvatarInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectAvatarInfo;", "routeGLTFOverride", "method", "params", "", "", "sendTypingNotify", "setBackgroundState", "inBackground", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLAgentCircuit extends SLThreadingCircuit implements SLCapEventQueue.ICapsEventHandler {
    private Subscription<?, ?> agentNameSubscription;
    private boolean agentPaused;
    private final UUID agentUUID;
    private final AtomicReference<UserName> agentUserName;
    private final SLCaps caps;
    private final ConcurrentLinkedQueue<SLCapEventQueue.CapsEvent> capsEventQueue;
    private boolean doingObjectSelection;
    private final Map<UUID, SLObjectInfo> forceNeedObjectNames;
    private boolean isEstateManager;
    private long lastObjectSelection;
    private int lastPauseId;
    private long lastVisibleActivities;
    private final ChatterID localChatterID;
    private final SLModules modules;
    private final Map<UUID, SLObjectInfo> objectNamesRequested;
    /* BUILD 9.106: name-batch unblock. One unanswered ID
     * stalled all name resolution for 15 s (batch stayed
     * in the queues, doingObjectSelection cleared only on
     * empty/timeout). Sent IDs now leave the queues at
     * send time, the batch unblocks on first reply or a
     * 2.5 s timeout, unanswered IDs re-queue at the tail
     * with an attempt cap, and force entries keep their
     * priority in their own batch head. Firestorm never
     * bulk-selects for names; this is the small tier. */
    static final long NAME_BATCH_TIMEOUT_MS = 2500L;
    private static final int NAME_MAX_ATTEMPTS = 4;
    private final Map<UUID, Long> objectNamesSentAt =
            new java.util.concurrent.ConcurrentHashMap<>();
    private final Map<UUID, Integer> objectNameAttempts =
            new java.util.concurrent.ConcurrentHashMap<>();
    private final EventRateLimiter objectPropertiesRateLimiter;
    private final List<ImprovedInstantMessage> pendingGroupMessages;
    private long regionHandle;
    private UUID regionID;
    private String regionName;
    private final Set<UUID> startedGroupSessions;
    private boolean teleportRequestSent;
    /* BUILD 9.204 (scan144): experience/script teleports
     * are started by the sim, not by this viewer, so
     * teleportRequestSent was false and the caps
     * TeleportFinish / EstablishAgentCommunication
     * events were dropped as "stale". The viewer never
     * switched to the destination sim: the old sim
     * removed the agent and its objects, no new object
     * updates arrived, and only sky/terrain remained.
     * Firestorm treats a remote TeleportStart as a
     * teleport in flight and never ignores a
     * TeleportFinish ("teleport is complete at server
     * side"). Counters prove the remote path on device
     * via the dev scan teleport9204 check. */
    public static volatile long remoteTpStart9204;
    public static volatile long remoteTpFinish9204;
    public static volatile long remoteTpEac9204;
    public static volatile long tpFinishDup9204;
    public static volatile long tpLocal9204;
    private String lastTeleportFinishKey9204;

    public static String summary9204() {
        return "remoteStart=" + remoteTpStart9204
                + " remoteFinish=" + remoteTpFinish9204
                + " remoteEac=" + remoteTpEac9204
                + " finishDup=" + tpFinishDup9204
                + " tpLocal=" + tpLocal9204;
    }

    /* BUILD 9.204 pure decision, rig-tested: a caps
     * TeleportFinish is accepted whether or not this
     * viewer requested the teleport (experience/script
     * teleports are sim-initiated); only an exact
     * duplicate of the finish already processed on
     * this circuit is refused, so a replayed event
     * cannot tear down the new circuit. */
    public static boolean teleportFinishAccepted9204(
            boolean requestSent, boolean duplicate) {
        return !duplicate;
    }

    private final Set<UUID> typingUsers;
    private final UserManager userManager;
    /* BUILD 9.183: identical sim alert dedupe
     * (a refused Create repeated the same
     * FailedToPlaceObject line). */
    private String lastAlertText9183;
    private long lastAlertMs9183;
    /* BUILD 9.51 (item 3): friends already shown the
     * "X is offline." line in this offline episode. Seeded
     * when item 2's logout line lands in their IM, cleared
     * when they come online, so the next episode warns
     * again -- once per episode, not per message. */
    private final Set<UUID> offlineWarned =
            Collections.synchronizedSet(new HashSet<UUID>());
    /* BUILD 9.108: cabinet PBR recovery state.
     * BUILD 9.109: reply-aware state machine +
     * counters (cabinet desk: 9.108 flooded hundreds
     * of prims at once, attempt 2 was unreachable for
     * static prims, and no counter could separate
     * never-sent / sent-ignored / answered-no-128). */
    private final Map<Integer, Integer>
            pbrRecoveryAttempts =
            new java.util.concurrent.ConcurrentHashMap<>();
    private final Map<Integer, Long> pbrRecoverySentAt =
            new java.util.concurrent.ConcurrentHashMap<>();
    private final Map<Integer, Integer> pbrRecoveryState =
            new java.util.concurrent.ConcurrentHashMap<>();
    private final Map<Integer, Long> pbrRecoveryRetryAt =
            new java.util.concurrent.ConcurrentHashMap<>();
    private volatile java.util.concurrent
            .ScheduledExecutorService pbrRecoveryTimer;
    private final java.util.concurrent.atomic.AtomicLong
            pbrRecoveryCandidates =
            new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong
            pbrRecoverySentIDs =
            new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong
            pbrRecoverySentMessages =
            new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong
            pbrRecoveryReplies128 =
            new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong
            pbrRecoveryRepliesNo128 =
            new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong
            pbrRecoveryNoReplyTimeouts =
            new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong
            pbrRecoverySelectionRequests =
            new java.util.concurrent.atomic.AtomicLong();
    /* BUILD 9.112: selection-probe counters separable
     * from background totals (sent IDs / replies by
     * outcome), so a cabinet probe reads directly in
     * the scan. pbrSelectionAwaiting attributes a reply
     * to the probe only while that ID's awaited send
     * was the selection send. */
    private final java.util.concurrent.atomic.AtomicLong
            pbrSelectionSent =
            new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong
            pbrSelectionReplies128 =
            new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong
            pbrSelectionRepliesNo128 =
            new java.util.concurrent.atomic.AtomicLong();
    private final Set<Integer> pbrSelectionAwaiting =
            java.util.concurrent.ConcurrentHashMap.newKeySet();
    /* BUILD 9.114: first compressed-route reply time
     * per awaited probe ID, plus the two counters that
     * make the compressed route readable in scans
     * (compressed replies seen, ObjectSelect parity
     * sends). See the classification note at
     * pbrCompressedReplySettles. */
    private final Map<Integer, Long> pbrCompressedReplyAt =
            new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.concurrent.atomic.AtomicLong
            pbrSelectionCompressedReplies =
            new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong
            pbrSelectionObjectSelects =
            new java.util.concurrent.atomic.AtomicLong();
    /* BUILD 9.115: sim-side selection bookkeeping.
     * Phoenix sent ObjectSelect (name batches, 9.114
     * probe) and never ObjectDeselect, so the sim's
     * selection set only grew (Firestorm LLSelectMgr
     * deselects on selection change/clear; FSAreaSearch
     * deselects its transient property selects).
     * simSelectedLocalIDs = every localID we have told
     * the sim is selected and not yet deselected;
     * pickedLocalID = the user's current pick, held
     * selected until the pick changes/clears and exempt
     * from transient deselects. */
    private final java.util.Set<Integer>
            simSelectedLocalIDs =
            java.util.concurrent.ConcurrentHashMap.newKeySet();
    private volatile int pickedLocalID;
    /* BUILD 9.186: edit-selection hold. Firestorm
     * holds the edit selection for the whole
     * Texture session; Phoenix let name-batch
     * transient deselects, renderer pick changes
     * and Done deselect the edit prim between
     * colour/texture applies, and the sim's
     * authoritative TE stayed plywood/white
     * while local prediction showed the change
     * (scan 49). Held prims cannot be deselected
     * by any Phoenix path until the hold is
     * released (Done + re-send window). */
    private final java.util.Set<Integer>
            heldSelection9186 =
            java.util.concurrent.ConcurrentHashMap.newKeySet();
    /* BUILD 9.186: Firestorm
     * mLastSpecialChatChannel for "//text"
     * repeat sends, negative channels
     * included. */
    private volatile int lastSpecialChatChannel9186;
    private final java.util.concurrent.atomic.AtomicLong
            objectDeselects =
            new java.util.concurrent.atomic.AtomicLong();
    /* BUILD 9.110 zero-yield circuit breaker counters,
     * kept for scan continuity. BUILD 9.113 (P3): the
     * background sweep they bounded is deleted, so
     * nothing is gated by the breaker any more and the
     * suppressed counters no longer climb;
     * answeredSinceLanded still counts full-route
     * answered-no-128 replies and resets on a landed
     * 128. */
    private final java.util.concurrent.atomic.AtomicInteger
            pbrAnsweredSinceLanded =
            new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicLong
            pbrSuppressedByBreaker =
            new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong
            pbrSuppressedQueueCap =
            new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong
            pbrPrunedTerminal =
            new java.util.concurrent.atomic.AtomicLong();
    private volatile boolean pbrBreakerOpen;
    private volatile long pbrLastSelectionProbeMs;

    /* JADX INFO: compiled from: SLAgentCircuit.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;
        public static final /* synthetic */ int[] $EnumSwitchMapping$1;

        static {
            int[] iArr = new int[SLCapEventQueue.CapsEventType.values().length];
            try {
                iArr[SLCapEventQueue.CapsEventType.ChatterBoxInvitation.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[SLCapEventQueue.CapsEventType.ChatterBoxSessionStartReply.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[SLCapEventQueue.CapsEventType.EstablishAgentCommunication.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                iArr[SLCapEventQueue.CapsEventType.TeleportFailed.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            try {
                iArr[SLCapEventQueue.CapsEventType.TeleportFinish.ordinal()] = 5;
            } catch (NoSuchFieldError e5) {
            }
            try {
                iArr[SLCapEventQueue.CapsEventType.ChatterBoxSessionAgentListUpdates.ordinal()] = 6;
            } catch (NoSuchFieldError e6) {
            }
            $EnumSwitchMapping$0 = iArr;
            int[] iArr2 = new int[ChatterID.ChatterType.values().length];
            try {
                iArr2[ChatterID.ChatterType.Group.ordinal()] = 1;
            } catch (NoSuchFieldError e6) {
            }
            try {
                iArr2[ChatterID.ChatterType.Local.ordinal()] = 2;
            } catch (NoSuchFieldError e7) {
            }
            try {
                iArr2[ChatterID.ChatterType.User.ordinal()] = 3;
            } catch (NoSuchFieldError e8) {
            }
            try {
                iArr2[ChatterID.ChatterType.Conference.ordinal()] = 4;
            } catch (NoSuchFieldError e9) {
            }
            $EnumSwitchMapping$1 = iArr2;
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLAgentCircuit(SLGridConnection sLGridConnection, SLCircuitInfo sLCircuitInfo, SLAuthReply sLAuthReply, SLCaps sLCaps, SLTempCircuit sLTempCircuit) throws IOException {
        super(sLGridConnection, sLCircuitInfo, sLAuthReply, sLTempCircuit);
        Intrinsics.checkNotNullParameter(sLGridConnection, "sLGridConnection");
        Intrinsics.checkNotNullParameter(sLCircuitInfo, "sLCircuitInfo");
        Intrinsics.checkNotNullParameter(sLAuthReply, "sLAuthReply");
        this.capsEventQueue = new ConcurrentLinkedQueue<>();
        this.startedGroupSessions = new HashSet();
        this.pendingGroupMessages = new LinkedList();
        this.teleportRequestSent = false;
        this.regionID = null;
        this.regionName = null;
        this.regionHandle = 0L;
        this.isEstateManager = false;
        this.lastObjectSelection = 0L;
        this.doingObjectSelection = false;
        this.objectPropertiesRateLimiter = new EventRateLimiter(this.eventBus, 500L) { // from class: com.lumiyaviewer.lumiya.slproto.SLAgentCircuit.1
            @Override // com.lumiyaviewer.lumiya.eventbus.EventRateLimiter
            protected Object getEventToFire() {
                return null;
            }

            @Override // com.lumiyaviewer.lumiya.eventbus.EventRateLimiter
            protected void onActualFire() {
                SLAgentCircuit.this.notifyObjectPropertiesChange();
            }
        };
        this.objectNamesRequested = new ConcurrentHashMap();
        this.forceNeedObjectNames = new ConcurrentHashMap();
        this.agentPaused = false;
        this.lastVisibleActivities = 0L;
        this.lastPauseId = 0;
        this.agentUserName = new AtomicReference<>(null);
        Set<UUID> setSynchronizedSet = Collections.synchronizedSet(new HashSet());
        Intrinsics.checkNotNullExpressionValue(setSynchronizedSet, "synchronizedSet(...)");
        this.typingUsers = setSynchronizedSet;
        this.caps = sLCaps;
        this.agentUUID = sLCircuitInfo.agentID;
        this.localChatterID = ChatterID.INSTANCE.getLocalChatterID(this.agentUUID);
        this.lastVisibleActivities = System.currentTimeMillis();
        this.userManager = UserManager.INSTANCE.getUserManager(sLCircuitInfo.agentID);
        if (sLCaps == null || sLAuthReply.isTemporary) {
            this.modules = null;
        } else {
            this.modules = new SLModules(this, sLCaps, sLGridConnection);
        }
        if (!sLAuthReply.isTemporary && this.userManager != null) {
            this.userManager.setActiveAgentCircuit(this);
            GLTFMaterialStore.INSTANCE.install(this.userManager);
            // BUILD 7.1: the legacy-material store installs
            // beside the glTF one.
            SLMaterialStore.INSTANCE.install(this.userManager);
            /* BUILD 9.110: breaker/counters reset with the
             * material stores on circuit install (login /
             * region change). */
            resetPbrRecovery();
            // BUILD 8.0-diag (web media): the ObjectMedia
            // data client and the surface manager install
            // beside the material stores.
            SLMediaDataClient.INSTANCE.install(this.userManager);
            MediaSurfaceManager.INSTANCE.install(
                    LumiyaApp.INSTANCE.getContext(), this.userManager);
        }
        if (sLTempCircuit == null) {
            return;
        }
        for (SLMessage message : sLTempCircuit.getPendingMessages()) {
            message.Handle(this);
        }
    }

    private final void DoAgentPause() {
        this.agentPaused = true;
        Debug.Log("AgentPause: Sending agentPause with ID = " + this.lastPauseId);
        AgentPause agentPause = new AgentPause();
        agentPause.AgentData_Field.AgentID = getCircuitInfo().agentID;
        agentPause.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        agentPause.AgentData_Field.SerialNum = this.lastPauseId;
        agentPause.setReliable(true);
        SendMessage(agentPause);
        this.lastPauseId++;
    }

    private final void DoAgentResume() {
        this.agentPaused = false;
        Debug.Log("AgentPause: Sending agentResume with ID = " + this.lastPauseId);
        AgentResume agentResume = new AgentResume();
        agentResume.AgentData_Field.AgentID = getCircuitInfo().agentID;
        agentResume.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        agentResume.AgentData_Field.SerialNum = this.lastPauseId;
        agentResume.setReliable(true);
        SendMessage(agentResume);
        this.lastPauseId++;
    }

    private final void HandleCapsEvent(SLCapEventQueue.CapsEvent capsEvent) {
        /* BUILD 9.137 sampling: caps event handling. */
        int sampleToken9137 = com.lumiyaviewer.lumiya
                .render.Perf9136.begin(
                com.lumiyaviewer.lumiya.render.Perf9136
                        .CAT_CAPS_EVENT);
        try {
            handleCapsEvent9137(capsEvent);
        } finally {
            com.lumiyaviewer.lumiya.render.Perf9136
                    .end(sampleToken9137);
        }
    }

    private final void handleCapsEvent9137(SLCapEventQueue.CapsEvent capsEvent) {
        switch (WhenMappings.$EnumSwitchMapping$0[capsEvent.eventType.ordinal()]) {
            case 1:
                HandleChatterBoxInvitation(capsEvent.eventBody);
                break;
            case 2:
                HandleChatterBoxSessionStartReply(capsEvent.eventBody);
                break;
            case 3:
                HandleEstablishAgentCommunication(capsEvent.eventBody);
                break;
            case 4:
                HandleTeleportFailed(capsEvent.eventBody);
                break;
            case 5:
                HandleTeleportFinish(capsEvent.eventBody);
                break;
            case 6:
                HandleChatterBoxSessionAgentListUpdates(capsEvent.eventBody);
                break;
            default:
                DefaultEventQueueHandler(capsEvent.eventType, capsEvent.eventBody);
                break;
        }
    }

    private final void HandleChatterBoxInvitation(LLSDNode lLSDNode) {
        try {
            Debug.Log("ChatterBoxInvitation: event = " + lLSDNode.serializeToXML());
        } catch (IOException e) {
            e.printStackTrace();
        }
        try {
            UUID sessionID = UUID.fromString(lLSDNode.byKey("session_id").asString());
            // BUILD 9.8-diag: three invitation shapes (Firestorm
            // LLViewerChatterBoxInvitation::post): "instantmessage"
            // (text invite, message_params), "immediate" and
            // "voice" (session_name/from_id/from_name at top level).
            UUID fromID = null;
            String fromName = null;
            String sessionName = null;
            String message = null;
            if (lLSDNode.keyExists("instantmessage")) {
                LLSDNode byKey = lLSDNode.byKey("instantmessage").byKey("message_params");
                fromID = byKey.keyExists("from_id") ? byKey.byKey("from_id").asUUID() : null;
                if (byKey.keyExists("from_name")) {
                    fromName = byKey.byKey("from_name").asString();
                }
                if (byKey.keyExists("message")) {
                    message = byKey.byKey("message").asString();
                }
                if (byKey.keyExists("id")) {
                    sessionID = byKey.byKey("id").asUUID();
                }
            } else {
                if (lLSDNode.keyExists("from_id")) {
                    fromID = lLSDNode.byKey("from_id").asUUID();
                }
                if (lLSDNode.keyExists("from_name")) {
                    fromName = lLSDNode.byKey("from_name").asString();
                }
                if (lLSDNode.keyExists("session_name")) {
                    sessionName = lLSDNode.byKey("session_name").asString();
                }
            }
            if (fromID != null && Intrinsics.areEqual(fromID, this.agentUUID)) {
                return;
            }
            /* BUILD 9.162: voice invitation. Firestorm
               LLViewerChatterBoxInvitation: a "voice" node
               (channel_uri/channel_credentials inside) is an
               incoming call, not a conference text invite.
               Pre-9.162 it fell through to the conference
               card and the credentials were dropped, so an
               IM call could never be answered. Ring in the
               caller's IM with an Answer/Reject card. */
            if (lLSDNode.keyExists("voice") && fromID != null) {
                String[] voiceCreds = com.lumiyaviewer.lumiya
                        .slproto.modules.voice.SLVoice
                        .parseVoiceCredentials9162(
                                lLSDNode.byKey("voice"));
                SLModules voiceModules = this.modules;
                if (voiceCreds != null && voiceModules != null
                        && voiceModules.getVoice() != null) {
                    voiceModules.getVoice()
                            .onIncomingVoiceCall9162(sessionID,
                                    fromID, voiceCreds[0],
                                    voiceCreds[1]);
                    String caller = fromName != null
                            && fromName.length() > 0
                            ? fromName : "Someone";
                    HandleChatEvent(
                            ChatterID.INSTANCE.getUserChatterID(
                                    this.agentUUID, fromID),
                            new com.lumiyaviewer.lumiya.slproto
                                    .chat.SLVoiceCallInvitationEvent(
                                    new ChatMessageSourceUser(fromID),
                                    this.agentUUID, sessionID,
                                    caller + " is calling you."),
                            true);
                    return;
                }
                Debug.Log("ChatterBoxInvitation 9.162: voice "
                        + "invitation without usable credentials");
                return;
            }
            AvatarGroupList.AvatarGroupEntry groupEntry = knownGroupEntry(sessionID);
            boolean persistedGroup = groupEntry == null
                    && persistedChatterExists(ChatterID.INSTANCE.getGroupChatterID(this.agentUUID, sessionID));
            ConferenceSessions.Route route = ConferenceSessions.classify(
                    groupEntry != null, persistedGroup,
                    ConferenceSessions.isKnown(this.agentUUID, sessionID),
                    persistedChatterExists(ChatterID.INSTANCE.getConferenceChatterID(this.agentUUID, sessionID)));
            if (route == ConferenceSessions.Route.GROUP) {
                // Existing group behaviour, unchanged: the invite
                // text lands in the group chat.
                UUID groupID = groupEntry != null ? groupEntry.GroupID : sessionID;
                if (fromID != null) {
                    HandleChatEvent(ChatterID.INSTANCE.getGroupChatterID(this.agentUUID, groupID),
                            new SLChatTextEvent(new ChatMessageSourceUser(fromID), this.agentUUID,
                                    message != null ? message : ""), true);
                }
                return;
            }
            // Ad-hoc conference invite: register the session and
            // surface an accept/decline card in its chat. Joining
            // is the user's tap (Firestorm auto-accepts text
            // invites; Nessa's commission asks for accept/decline).
            ConferenceSessions.noteInvite(this.agentUUID, sessionID, fromID, sessionName);
            ChatterID.ChatterIDConference conferenceID =
                    ChatterID.INSTANCE.getConferenceChatterID(this.agentUUID, sessionID);
            ChatMessageSource source = fromID != null
                    ? new ChatMessageSourceUser(fromID)
                    : new ChatMessageSourceConference(sessionID, sessionName);
            String text = message;
            if (text == null || text.length() == 0) {
                text = (fromName != null && fromName.length() > 0 ? fromName : "Someone")
                        + " invited you to a group chat.";
            }
            HandleChatEvent(conferenceID,
                    new SLChatConferenceInvitationEvent(source, this.agentUUID, sessionID, text),
                    true);
        } catch (LLSDException e2) {
            Debug.Log("ChatterBoxInvitation: LLSDException " + e2.getMessage());
            e2.printStackTrace();
        }
    }

    private final AvatarGroupList.AvatarGroupEntry knownGroupEntry(UUID sessionID) {
        UserManager userManager = this.userManager;
        if (userManager == null || userManager.getChatterList() == null
                || userManager.getChatterList().getGroupManager() == null) {
            return null;
        }
        AvatarGroupList avatarGroupList =
                userManager.getChatterList().getGroupManager().getAvatarGroupList();
        if (avatarGroupList == null || avatarGroupList.Groups == null) {
            return null;
        }
        return avatarGroupList.Groups.get(sessionID);
    }

    private final boolean persistedChatterExists(ChatterID chatterID) {
        UserManager userManager = this.userManager;
        if (userManager == null || userManager.getChatterList() == null) {
            return false;
        }
        try {
            return userManager.getChatterList().getActiveChattersManager()
                    .getChatter(chatterID) != null;
        } catch (Exception e) {
            return false;
        }
    }

    private final void HandleChatterBoxSessionAgentListUpdates(LLSDNode lLSDNode) {
        try {
            Debug.Log("ChatterBoxSessionAgentListUpdates: event = " + lLSDNode.serializeToXML());
        } catch (IOException e) {
            e.printStackTrace();
        }
        try {
            UUID sessionID = lLSDNode.byKey("session_id").asUUID();
            // Roster updates also arrive for group sessions; only
            // conference sessions are tracked here.
            if (knownGroupEntry(sessionID) != null) {
                return;
            }
            ConferenceSessions.applyRosterUpdate(this.agentUUID, sessionID, lLSDNode);
        } catch (LLSDException e2) {
            Debug.Log("ChatterBoxSessionAgentListUpdates: LLSDException " + e2.getMessage());
            e2.printStackTrace();
        }
    }

    private final void HandleChatterBoxSessionStartReply(LLSDNode lLSDNode) {
        SLVoice voice;
        try {
            Debug.Log("ChatterBoxSessionStartReply: event = " + lLSDNode.serializeToXML());
        } catch (IOException e) {
            e.printStackTrace();
        }
        try {
            UUID asUUID = lLSDNode.byKey("session_id").asUUID();
            // BUILD 9.8-diag: conference start replies carry the
            // temp id we generated and a success flag (Firestorm
            // LLViewerChatterBoxSessionStartReply). Group replies
            // have neither a known temp session nor this shape;
            // the group path below runs exactly as before.
            UUID tempSessionID = lLSDNode.keyExists("temp_session_id")
                    ? lLSDNode.byKey("temp_session_id").asUUID() : null;
            boolean success = !lLSDNode.keyExists("success")
                    || lLSDNode.byKey("success").asBoolean();
            ConferenceSessions.Session conference = ConferenceSessions.noteStartReply(
                    this.agentUUID, tempSessionID, asUUID, success);
            if (conference != null && success) {
                ConferenceSessions.applyRosterBase(this.agentUUID, asUUID, lLSDNode);
                HandleChatEvent(
                        ChatterID.INSTANCE.getConferenceChatterID(this.agentUUID, asUUID),
                        new SLChatSystemMessageEvent(
                                new ChatMessageSourceConference(asUUID,
                                        ConferenceSessions.sessionName(this.agentUUID, asUUID)),
                                this.agentUUID, "Group chat started."),
                        false);
            }
            SLModules sLModules = this.modules;
            if (sLModules != null && (voice = sLModules.getVoice()) != null) {
                voice.onGroupSessionReady(asUUID);
            }
            synchronized (this.startedGroupSessions) {
                this.startedGroupSessions.add(asUUID);
                Iterator<ImprovedInstantMessage> it = this.pendingGroupMessages.iterator();
                while (it.hasNext()) {
                    ImprovedInstantMessage next = it.next();
                    if (Intrinsics.areEqual(next.MessageBlock_Field.ID, asUUID)) {
                        it.remove();
                        SendMessage(next);
                    } else if (conference != null && tempSessionID != null
                            && Intrinsics.areEqual(next.MessageBlock_Field.ID, tempSessionID)) {
                        // Queued under the temp conference id:
                        // re-key to the real session and send.
                        it.remove();
                        if (success) {
                            next.MessageBlock_Field.ID = asUUID;
                            next.MessageBlock_Field.ToAgentID = asUUID;
                            SendMessage(next);
                        }
                    }
                }
                Unit unit = Unit.INSTANCE;
            }
        } catch (LLSDException e2) {
            Debug.Log("ChatterBoxSessionStartReply: LLSDException " + e2.getMessage());
            e2.printStackTrace();
        }
    }

    /* BUILD 9.51 (item 3) pure seams, rig-proven in
     * Build951SeamsTest. Known-offline means: a friend row
     * exists, presence says offline, AND the friend grants
     * online-status rights (rightsHas bit
     * GRANT_ONLINE_STATUS=1; direction corroborated by the
     * existing teleport-to map check on rightsHas bit 2).
     * Without that grant isOnline is permanently false and
     * warning would be a false positive. Non-friends are
     * unknown, never warned (Firestorm parity). */
    public static boolean knownOfflineIm(boolean friendKnown,
            boolean isOnline, int rightsHas, int dialog) {
        return dialog == 0 && friendKnown && !isOnline
                && (rightsHas & Friend.GRANT_ONLINE_STATUS) != 0;
    }

    public static boolean offlineWarningDue(Set<UUID> warned,
            UUID uuid, boolean knownOffline) {
        return knownOffline && warned != null && uuid != null
                && warned.add(uuid);
    }

    /* BUILD 9.51 (item 2): announce real presence transitions
     * (FriendManager already filtered repeats, unknown UUIDs
     * and the initial login sync). User-only: a line in local
     * chat, plus the same line in that friend's IM only if it
     * is already active (HandleChatterOnlineStatus). Nothing
     * is sent over the wire. Blocked friends are dropped by
     * the existing isEventMuted gate in HandleChatEvent. */
    private final void announcePresenceTransitions(
            List<UUID> transitions, boolean online) {
        for (UUID uuid : transitions) {
            if (online) {
                this.offlineWarned.remove(uuid);
            }
            if (!GlobalOptions.INSTANCE.getInstance()
                    .getOnlineNotificationsInChat()) {
                continue;
            }
            HandleChatEvent(this.localChatterID,
                    new SLChatOnlineOfflineEvent(
                            new ChatMessageSourceUser(uuid),
                            this.agentUUID, online),
                    false);
            ChatterID userChatter = ChatterID.INSTANCE
                    .getUserChatterID(this.agentUUID, uuid);
            boolean imActive = this.userManager != null
                    && this.userManager.isChatterActive(userChatter);
            HandleChatterOnlineStatus(userChatter, online);
            if (!online && imActive) {
                // the IM just showed "is offline"; do not
                // repeat it at the next send this episode
                this.offlineWarned.add(uuid);
            }
        }
    }

    private final void HandleChatterOnlineStatus(ChatterID chatterID, boolean z) {
        if (this.userManager != null && this.userManager.isChatterActive(chatterID) && (chatterID instanceof ChatterID.ChatterIDUser)) {
            HandleChatEvent(chatterID, new SLChatOnlineOfflineEvent(new ChatMessageSourceUser(((ChatterID.ChatterIDUser) chatterID).getUuid()), this.agentUUID, z), false);
        }
    }

    private final void HandleEstablishAgentCommunication(LLSDNode lLSDNode) {
        /* BUILD 9.204: sim-initiated (experience/script)
         * teleports never set teleportRequestSent, but
         * the destination temp circuit is still needed. */
        if (!this.teleportRequestSent) {
            remoteTpEac9204++;
            this.teleportRequestSent = true;
        }
        {
            try {
                Debug.Log("EstablishAgentCommunication: event = " + lLSDNode.serializeToXML());
            } catch (IOException e) {
                e.printStackTrace();
            }
            try {
                String asString = lLSDNode.byKey("sim-ip-and-port").asString();
                String asString2 = lLSDNode.byKey("seed-capability").asString();
                UUID asUUID = lLSDNode.byKey("agent-id").asUUID();
                List split = KtTextDefaults.split$default((CharSequence) asString, new String[]{":"}, false, 0, 6, (Object) null);
                getGridConn().addTempCircuit(new SLAuthReply(this.authReply, true, true, asUUID, (String) split.get(0), Integer.parseInt((String) split.get(1)), asString2));
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
    }

    private final void HandleGroupNotice(ImprovedInstantMessage improvedInstantMessage, ChatMessageSource chatMessageSource) {
        String str;
        String stringFromVariableUTF;
        byte[] bArr = improvedInstantMessage.MessageBlock_Field.BinaryBucket;
        Intrinsics.checkNotNull(bArr);
        ByteBuffer wrap = ByteBuffer.wrap(bArr);
        if (wrap.limit() < 18) {
            return;
        }
        wrap.order(ByteOrder.BIG_ENDIAN);
        byte b = wrap.get();
        byte b2 = wrap.get();
        UUID uuid = new UUID(wrap.getLong(), wrap.getLong());
        if (b == 0) {
            str = "";
        } else {
            byte[] bArr2 = new byte[wrap.remaining()];
            wrap.get(bArr2);
            String str2 = SLMessage.INSTANCE.stringFromVariableOEM(bArr2);
            str = str2;
        }
        Debug.Log("HandleGroupNotice: group UUID = " + uuid);
        ChatterID.ChatterIDGroup groupChatterID = ChatterID.INSTANCE.getGroupChatterID(this.agentUUID, uuid);
        boolean equal = Objects.equal(chatMessageSource.getUuid(), getCircuitInfo().agentID);
        SLMessage.Companion companion = SLMessage.INSTANCE;
        byte[] bArr3 = improvedInstantMessage.MessageBlock_Field.Message;
        Intrinsics.checkNotNull(bArr3);
        String stringFromVariableUTF2 = companion.stringFromVariableUTF(bArr3);
        int indexOf = KtTextDefaults.indexOf$default((CharSequence) stringFromVariableUTF2, '|', 0, false, 6, (Object) null);
        if (indexOf >= 0) {
            StringBuilder sb = new StringBuilder();
            String strSubstring = stringFromVariableUTF2.substring(0, indexOf);
            Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
            StringBuilder sbAppend = sb.append(strSubstring).append('\n');
            String strSubstring2 = stringFromVariableUTF2.substring(indexOf + 1);
            Intrinsics.checkNotNullExpressionValue(strSubstring2, "substring(...)");
            stringFromVariableUTF2 = sbAppend.append(strSubstring2).toString();
        }
        if (equal && b != 0) {
            stringFromVariableUTF = stringFromVariableUTF2 + "\n(This notice contains attached item '" + str + "')";
        } else {
            stringFromVariableUTF = stringFromVariableUTF2;
        }
        HandleChatEvent(groupChatterID, new SLChatTextEvent(chatMessageSource, this.agentUUID, improvedInstantMessage, stringFromVariableUTF), true);
        if (b != 0 && !equal) {
            HandleChatEvent(groupChatterID, new SLChatInventoryItemOfferedByGroupNoticeEvent(chatMessageSource, this.agentUUID, improvedInstantMessage, str, SLAssetType.INSTANCE.getByType(b2)), false);
        }
    }

    private final void HandleIM(ImprovedInstantMessage improvedInstantMessage, ChatMessageSource chatMessageSource) {
        SLSoundPlayer soundPlayer;
        UUID sourceUUID;
        ChatterList chatterList;
        FriendManager friendManager;
        SLModules modules = getModules();
        if (modules == null || !modules.getRlvController().onIncomingIM(improvedInstantMessage)) {
            int i = improvedInstantMessage.MessageBlock_Field.Dialog;
            boolean isChatterActive = false;
            switch (i) {
                case 0:
                case 20:
                    /* BUILD 9.171: IM arrival clears
                     * that sender's typing label/icon. */
                    try {
                        UUID typingClearUUID =
                                chatMessageSource == null
                                        ? null
                                        : chatMessageSource
                                                .getUuid();
                        if (typingClearUUID != null) {
                            com.lumiyaviewer.lumiya
                                    .slproto.chat
                                    .Typing9171
                                    .clearIm9171(
                                            typingClearUUID);
                            this.typingUsers.remove(
                                    typingClearUUID);
                            UserManager typingUM =
                                    this.userManager;
                            if (typingUM != null
                                    && typingUM
                                            .getChatterList()
                                            != null) {
                                typingUM.getChatterList()
                                        .updateUserTypingStatus(
                                                typingClearUUID);
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                    UUID uuid = this.agentUUID;
                    SLMessage.Companion companion = SLMessage.INSTANCE;
                    byte[] bArr = improvedInstantMessage.MessageBlock_Field.Message;
                    Intrinsics.checkNotNull(bArr);
                    SLChatTextEvent sLChatTextEvent = new SLChatTextEvent(chatMessageSource, uuid, improvedInstantMessage, companion.stringFromVariableUTF(bArr));
                    ChatterID defaultChatter = chatMessageSource.getDefaultChatter(this.agentUUID);
                    UserManager userManager = this.userManager;
                    if (userManager != null && userManager.isChatterActive(defaultChatter)) {
                        isChatterActive = true;
                    }
                    HandleChatEvent(defaultChatter, sLChatTextEvent, true);
                    /* BUILD 9.73: Privacy higher alert --
                     * a listed sender gets the standard
                     * offline reply to every IM (dialog
                     * 20, so it cannot loop), instead of
                     * any generic autoresponse. */
                    boolean higherReplied = false;
                    if (defaultChatter instanceof ChatterID.ChatterIDUser) {
                        UUID senderUUID = ((ChatterID.ChatterIDUser) defaultChatter).getUuid();
                        byte[] msgBytes = improvedInstantMessage.MessageBlock_Field.Message;
                        if (senderUUID != null && msgBytes != null
                                && PrivacyAlarm.tryAcquireOfflineReply(
                                        this.agentUUID,
                                        senderUUID, i,
                                        improvedInstantMessage.MessageBlock_Field.Offline,
                                        msgBytes.length,
                                        senderUUID.equals(this.agentUUID))) {
                            SendInstantMessage(senderUUID,
                                    PrivacyAlarm.OFFLINE_REPLY_TEXT, 20);
                            higherReplied = true;
                        }
                    }
                    if (!higherReplied && this.userManager != null && !this.userManager.isChatterMuted(defaultChatter) && i != 20 && improvedInstantMessage.MessageBlock_Field.Offline == 0) {
                        byte[] bArr2 = improvedInstantMessage.MessageBlock_Field.Message;
                        Intrinsics.checkNotNull(bArr2);
                        if (bArr2.length != 0 && !isChatterActive && (defaultChatter instanceof ChatterID.ChatterIDUser)) {
                            String autoresponse = SLGridConnection.INSTANCE.getAutoresponse();
                            if (!Strings.isNullOrEmpty(autoresponse)) {
                                UUID chatterUUID = ((ChatterID.ChatterIDUser) defaultChatter).getUuid();
                                Intrinsics.checkNotNull(autoresponse);
                                SendInstantMessage(chatterUUID, autoresponse, 20);
                            }
                        }
                    }
                    if (i == 0 && !isChatterActive && (defaultChatter instanceof ChatterID.ChatterIDUser) && this.userManager != null && !this.userManager.isChatterMuted(defaultChatter) && improvedInstantMessage.MessageBlock_Field.Offline == 0) {
                        byte[] bArr3 = improvedInstantMessage.MessageBlock_Field.Message;
                        Intrinsics.checkNotNull(bArr3);
                        if (bArr3.length != 0 && !Intrinsics.areEqual(((ChatterID.ChatterIDUser) defaultChatter).getUuid(), this.agentUUID) && modules != null && (soundPlayer = modules.getSoundPlayer()) != null) {
                            soundPlayer.playIMSessionSound();
                            break;
                        }
                    }
                    break;
                case 1:
                case 2:
                    ChatterID chatterID = this.localChatterID;
                    ChatMessageSourceUnknown companion2 = ChatMessageSourceUnknown.INSTANCE.getInstance();
                    UUID uuid2 = this.agentUUID;
                    SLMessage.Companion companion3 = SLMessage.INSTANCE;
                    byte[] bArr4 = improvedInstantMessage.MessageBlock_Field.Message;
                    Intrinsics.checkNotNull(bArr4);
                    HandleChatEvent(chatterID, new SLChatSystemMessageEvent(companion2, uuid2, companion3.stringFromVariableUTF(bArr4)), true);
                    break;
                case 3:
                    HandleChatEvent(chatMessageSource.getDefaultChatter(this.agentUUID), new SLChatGroupInvitationEvent(chatMessageSource, this.agentUUID, improvedInstantMessage), true);
                    break;
                case 4:
                    HandleChatEvent(chatMessageSource.getDefaultChatter(this.agentUUID), new SLChatInventoryItemOfferedEvent(chatMessageSource, this.agentUUID, improvedInstantMessage), true);
                    break;
                case 9:
                    ChatterID chatterID2 = this.localChatterID;
                    UUID uuid3 = improvedInstantMessage.AgentData_Field.AgentID;
                    Intrinsics.checkNotNull(uuid3);
                    SLMessage.Companion companion4 = SLMessage.INSTANCE;
                    byte[] bArr5 = improvedInstantMessage.MessageBlock_Field.FromAgentName;
                    Intrinsics.checkNotNull(bArr5);
                    HandleChatEvent(chatterID2, new SLChatInventoryItemOfferedEvent(new ChatMessageSourceObject(uuid3, companion4.stringFromVariableOEM(bArr5)), this.agentUUID, improvedInstantMessage), true);
                    break;
                case 17:
                    HandleSessionIM(improvedInstantMessage, chatMessageSource);
                    break;
                case 19:
                case 31:
                    ChatterID defaultChatter2 = chatMessageSource.getDefaultChatter(this.agentUUID);
                    UUID uuid4 = this.agentUUID;
                    SLMessage.Companion companion5 = SLMessage.INSTANCE;
                    byte[] bArr6 = improvedInstantMessage.MessageBlock_Field.Message;
                    Intrinsics.checkNotNull(bArr6);
                    HandleChatEvent(defaultChatter2, new SLChatTextEvent(chatMessageSource, uuid4, improvedInstantMessage, companion5.stringFromVariableUTF(bArr6)), true);
                    break;
                case 22:
                    boolean lureHandled = false;
                    if (chatMessageSource.getSourceType() == ChatMessageSource.ChatMessageSourceType.User) {
                        UUID sourceUUID2 = chatMessageSource.getUuid();
                        if (modules != null && sourceUUID2 != null && modules.getRlvController().autoAcceptTeleport(sourceUUID2)) {
                            UUID uuid5 = improvedInstantMessage.MessageBlock_Field.ID;
                            Intrinsics.checkNotNull(uuid5);
                            TeleportToLure(uuid5);
                            lureHandled = true;
                        }
                    }
                    if (!lureHandled) {
                        HandleChatEvent(chatMessageSource.getDefaultChatter(this.agentUUID), new SLChatLureEvent(chatMessageSource, this.agentUUID, improvedInstantMessage), true);
                    }
                    break;
                case 26:
                    if (chatMessageSource.getSourceType() == ChatMessageSource.ChatMessageSourceType.User && modules != null) {
                        RLVController rlvController = modules.getRlvController();
                        UUID sourceUUID3 = chatMessageSource.getUuid();
                        Intrinsics.checkNotNull(sourceUUID3);
                        if (!rlvController.canTeleportToLure(sourceUUID3)) {
                            HandleGroupNotice(improvedInstantMessage, chatMessageSource);
                        }
                    }
                    HandleChatEvent(chatMessageSource.getDefaultChatter(this.agentUUID), new SLChatLureRequestEvent(chatMessageSource, this.agentUUID, improvedInstantMessage), true);
                    break;
                case 32:
                case 37:
                    HandleGroupNotice(improvedInstantMessage, chatMessageSource);
                    break;
                case 38:
                    HandleChatEvent(chatMessageSource.getDefaultChatter(this.agentUUID), new SLChatFriendshipOfferedEvent(chatMessageSource, this.agentUUID, improvedInstantMessage), true);
                    break;
                case 39:
                case 40:
                    HandleChatEvent(chatMessageSource.getDefaultChatter(this.agentUUID), new SLChatFriendshipResultEvent(chatMessageSource, this.agentUUID, improvedInstantMessage), true);
                    if (i == 39 && chatMessageSource.getSourceType() == ChatMessageSource.ChatMessageSourceType.User && (sourceUUID = chatMessageSource.getUuid()) != null) {
                        UserManager userManager2 = this.userManager;
                        if (userManager2 != null && (chatterList = userManager2.getChatterList()) != null && (friendManager = chatterList.getFriendManager()) != null) {
                            friendManager.addFriend(sourceUUID);
                        }
                        String string = sourceUUID.toString();
                        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
                        SendGenericMessage("requestonlinenotification", new String[]{string});
                        break;
                    }
                    break;
                case 41:
                    HandleTypingNotification(chatMessageSource, true);
                    /* BUILD 9.171: remember the name
                     * for the clear IM typing label. */
                    try {
                        UUID typingNameUUID =
                                chatMessageSource == null
                                        ? null
                                        : chatMessageSource
                                                .getUuid();
                        byte[] typingNameBytes =
                                improvedInstantMessage
                                        .MessageBlock_Field
                                        .FromAgentName;
                        if (typingNameUUID != null
                                && typingNameBytes != null) {
                            com.lumiyaviewer.lumiya
                                    .slproto.chat
                                    .Typing9171
                                    .noteIm9171(
                                            typingNameUUID,
                                            SLMessage.INSTANCE
                                                    .stringFromVariableOEM(
                                                            typingNameBytes),
                                            true,
                                            System.currentTimeMillis());
                        }
                    } catch (Throwable ignored) {
                    }
                    break;
                case 42:
                    HandleTypingNotification(chatMessageSource, false);
                    break;
                default:
                    StringBuilder sbAppend = new StringBuilder().append("HandleIM: unknown type = ").append(i).append(", sessionId = ").append(improvedInstantMessage.AgentData_Field.SessionID).append(", toAgentID = ").append(improvedInstantMessage.MessageBlock_Field.ToAgentID).append(", fromGroup = ").append(improvedInstantMessage.MessageBlock_Field.FromGroup).append(", message = '");
                    SLMessage.Companion companion6 = SLMessage.INSTANCE;
                    byte[] bArr7 = improvedInstantMessage.MessageBlock_Field.Message;
                    Intrinsics.checkNotNull(bArr7);
                    Debug.Log(sbAppend.append(companion6.stringFromVariableUTF(bArr7)).append('\'').toString());
                    break;
            }
        }
    }

    private final void HandleSessionIM(ImprovedInstantMessage improvedInstantMessage, ChatMessageSource chatMessageSource) {
        // BUILD 9.8-diag: dialog 17 carries both group and
        // conference sessions, keyed by session id. A known or
        // persisted group always wins (group IM cannot regress);
        // a known/persisted conference routes to the conference
        // chatter; an unknown session keeps the legacy group
        // keying exactly as before this build.
        UUID sessionID = improvedInstantMessage.MessageBlock_Field.ID;
        ConferenceSessions.Route route = ConferenceSessions.classify(
                knownGroupEntry(sessionID) != null,
                persistedChatterExists(ChatterID.INSTANCE.getGroupChatterID(this.agentUUID, sessionID)),
                ConferenceSessions.isKnown(this.agentUUID, sessionID),
                persistedChatterExists(ChatterID.INSTANCE.getConferenceChatterID(this.agentUUID, sessionID)));
        ChatterID chatterID = route == ConferenceSessions.Route.CONFERENCE
                ? ChatterID.INSTANCE.getConferenceChatterID(this.agentUUID, sessionID)
                : ChatterID.INSTANCE.getGroupChatterID(this.agentUUID, sessionID);
        UUID uuid = this.agentUUID;
        SLMessage.Companion companion = SLMessage.INSTANCE;
        byte[] bArr = improvedInstantMessage.MessageBlock_Field.Message;
        Intrinsics.checkNotNull(bArr);
        HandleChatEvent(chatterID, new SLChatTextEvent(chatMessageSource, uuid, improvedInstantMessage, companion.stringFromVariableUTF(bArr)), true);
    }

    private final void HandleTeleportFailed(LLSDNode lLSDNode) {
        try {
            Debug.Log("TeleportFailed: event = " + lLSDNode.serializeToXML());
        } catch (IOException e) {
            e.printStackTrace();
        }
        if (this.teleportRequestSent) {
            this.teleportRequestSent = false;
            this.eventBus.publish(new SLTeleportResultEvent(false, "Teleport has failed."));
        }
    }

    private final void HandleTeleportFinish(LLSDNode lLSDNode) {
        SLAvatarControl avatarControl;
        try {
            Debug.Log("TeleportFinish: event = " + lLSDNode.serializeToXML());
        } catch (IOException e) {
            e.printStackTrace();
        }
        /* BUILD 9.204: never drop a TeleportFinish as
         * stale. An experience/script teleport is
         * complete at the server whether or not this
         * viewer requested it; dropping it left the
         * viewer on the old sim with an empty world
         * (scan144 sky-only). */
        boolean remoteFinish9204 = !this.teleportRequestSent;
        if (remoteFinish9204) {
            remoteTpFinish9204++;
            Debug.Log("TeleportFinish: remote-initiated"
                    + " (experience/script) teleport");
        }
        this.teleportRequestSent = false;
        try {
            LLSDNode byIndex = lLSDNode.byKey("Info").byIndex(0);
            String asString = byIndex.byKey("SeedCapability").asString();
            byte[] asBinary = byIndex.byKey("SimIP").asBinary();
            String finishKey9204 = (asBinary[0] & 255) + "."
                    + (asBinary[1] & 255) + "."
                    + (asBinary[2] & 255) + "."
                    + (asBinary[3] & 255) + ":"
                    + byIndex.byKey("SimPort").asInt()
                    + ":" + asString;
            if (!teleportFinishAccepted9204(!remoteFinish9204,
                    finishKey9204.equals(
                            this.lastTeleportFinishKey9204))) {
                tpFinishDup9204++;
                Debug.Log("TeleportFinish: duplicate finish"
                        + " ignored");
                return;
            }
            this.lastTeleportFinishKey9204 = finishKey9204;
            SLAuthReply sLAuthReply = this.authReply;
            UUID uuid = this.authReply.agentID;
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str = String.format("%d.%d.%d.%d", Arrays.copyOf(new Object[]{Integer.valueOf(asBinary[0] & 255), Integer.valueOf(asBinary[1] & 255), Integer.valueOf(asBinary[2] & 255), Integer.valueOf(asBinary[3] & 255)}, 4));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            SLAuthReply sLAuthReply2 = new SLAuthReply(sLAuthReply, true, false, uuid, str, byIndex.byKey("SimPort").asInt(), asString);
            Debug.Printf("new sim address: %s", sLAuthReply2.simAddress);
            SLModules sLModules = this.modules;
            if (sLModules != null && (avatarControl = sLModules.getAvatarControl()) != null) {
                avatarControl.setEnableAgentUpdates(false);
            }
            getGridConn().HandleTeleportFinish(sLAuthReply2);
        } catch (LLSDException e2) {
            Debug.Log("TeleportFinish: LLSDException, teleport apparently failed");
            e2.printStackTrace();
        }
    }

    private final void HandleTypingNotification(ChatMessageSource chatMessageSource, boolean z) {
        /* BUILD 9.171: named, expiring IM typing
         * state for the clear label (the icon pool
         * below is unchanged). */
        try {
            UUID typingUUID = chatMessageSource == null
                    ? null : chatMessageSource.getUuid();
            if (typingUUID != null
                    && !typingUUID.equals(
                            this.agentUUID)) {
                com.lumiyaviewer.lumiya.slproto.chat
                        .Typing9171.noteIm9171(
                                typingUUID, "", z,
                                System.currentTimeMillis());
            }
        } catch (Throwable ignored) {
        }
        UUID sourceUUID;
        UserManager userManager;
        ChatterList chatterList;
        UserManager userManager2;
        ChatterList chatterList2;
        if ((chatMessageSource instanceof ChatMessageSourceUser) && (sourceUUID = chatMessageSource.getUuid()) != null) {
            if (z) {
                if (!this.typingUsers.add(sourceUUID) || (userManager2 = this.userManager) == null || (chatterList2 = userManager2.getChatterList()) == null) {
                    return;
                }
                chatterList2.updateUserTypingStatus(sourceUUID);
                return;
            }
            if (!this.typingUsers.remove(sourceUUID) || (userManager = this.userManager) == null || (chatterList = userManager.getChatterList()) == null) {
                return;
            }
            chatterList.updateUserTypingStatus(sourceUUID);
        }
    }

    private final void ProcessObjectSelection() {
        if (!getNeedObjectNames() || this.doingObjectSelection) {
            return;
        }
        ObjectSelect objectSelect = null;
        long now = System.currentTimeMillis();
        /* Force queue first (selected/touchable/HUD), then
         * the parcel queue; sent IDs leave both queues. */
        for (SLObjectInfo sLObjectInfo
                : new java.util.ArrayList<>(
                        this.forceNeedObjectNames.values())) {
            if (objectSelect != null
                    && objectSelect.ObjectData_Fields.size() > 16) {
                break;
            }
            UUID id = sLObjectInfo.getId();
            if (id == null) {
                continue;
            }
            if (objectSelect == null) {
                objectSelect = new ObjectSelect();
                objectSelect.AgentData_Field.AgentID = getCircuitInfo().agentID;
                objectSelect.AgentData_Field.SessionID = getCircuitInfo().sessionID;
            }
            ObjectSelect.ObjectData objectData = new ObjectSelect.ObjectData();
            objectData.ObjectLocalID = sLObjectInfo.getLocalID();
            objectSelect.ObjectData_Fields.add(objectData);
            sLObjectInfo.setNameRequested(true);
            sLObjectInfo.setNameRequestedAt(now);
            this.forceNeedObjectNames.remove(id);
            this.objectNamesRequested.put(id, sLObjectInfo);
            this.objectNamesSentAt.put(id, now);
        }
        synchronized (getGridConn().parcelInfo.objectNamesQueue) {
            for (SLObjectInfo sLObjectInfo2
                    : new java.util.ArrayList<>(
                            getGridConn().parcelInfo
                                    .objectNamesQueue.values())) {
                if (objectSelect != null
                        && objectSelect.ObjectData_Fields.size() > 16) {
                    break;
                }
                UUID id2 = sLObjectInfo2.getId();
                if (id2 == null
                        || this.objectNamesRequested.containsKey(id2)) {
                    continue;
                }
                if (objectSelect == null) {
                    objectSelect = new ObjectSelect();
                    objectSelect.AgentData_Field.AgentID = getCircuitInfo().agentID;
                    objectSelect.AgentData_Field.SessionID = getCircuitInfo().sessionID;
                }
                ObjectSelect.ObjectData objectData2 = new ObjectSelect.ObjectData();
                objectData2.ObjectLocalID = sLObjectInfo2.getLocalID();
                objectSelect.ObjectData_Fields.add(objectData2);
                sLObjectInfo2.setNameRequested(true);
                sLObjectInfo2.setNameRequestedAt(now);
                getGridConn().parcelInfo.objectNamesQueue.remove(id2);
                this.objectNamesRequested.put(id2, sLObjectInfo2);
                this.objectNamesSentAt.put(id2, now);
            }
        }
        if (objectSelect != null) {
            Debug.Log("ObjectSelect: Sending ObjectSelect for " + objectSelect.ObjectData_Fields.size() + " objects, " + getGridConn().parcelInfo.objectNamesQueue.size() + " remains.");
            objectSelect.setReliable(true);
            SendMessage(objectSelect);
            for (ObjectSelect.ObjectData sent
                    : objectSelect.ObjectData_Fields) {
                if (sent.ObjectLocalID != 0) {
                    this.simSelectedLocalIDs.add(
                            Integer.valueOf(
                                    sent.ObjectLocalID));
                }
            }
            this.lastObjectSelection = now;
            this.doingObjectSelection = true;
        }
    }

    /* BUILD 9.106: expire unanswered name requests.
     * Entries older than the batch timeout re-queue at
     * the tail (force entries back to the force queue,
     * 9.103) until the attempt cap, then drop -- a dead
     * child can no longer stall or head-of-line block
     * every later name. Answered IDs were already
     * removed by HandleObjectProperties. */
    private final void ProcessObjectSelectionTimeout() {
        long now = System.currentTimeMillis();
        for (Map.Entry<UUID, SLObjectInfo> entry
                : new java.util.ArrayList<>(
                        this.objectNamesRequested.entrySet())) {
            UUID id = entry.getKey();
            Long sentAt = this.objectNamesSentAt.get(id);
            if (sentAt != null
                    && now - sentAt <= NAME_BATCH_TIMEOUT_MS) {
                continue;
            }
            SLObjectInfo obj = this.objectNamesRequested.remove(id);
            this.objectNamesSentAt.remove(id);
            /* BUILD 9.115: the transient name select ends
             * here (answered, dropped or re-queued -- a
             * re-queue re-selects in its next batch). */
            if (obj != null) {
                deselectTransient(java.util.Collections
                        .singletonList(Integer.valueOf(
                                obj.getLocalID())));
            }
            if (obj == null || obj.getNameKnown()
                    || obj.getIsDead()) {
                this.objectNameAttempts.remove(id);
                if (obj != null) {
                    obj.setNameRequested(false);
                }
                continue;
            }
            int attempts = this.objectNameAttempts
                    .getOrDefault(id, 0) + 1;
            if (attempts >= NAME_MAX_ATTEMPTS) {
                this.objectNameAttempts.remove(id);
                obj.setNameRequested(false);
                continue;
            }
            this.objectNameAttempts.put(id, attempts);
            obj.setNameRequested(false);
            /* Force-origin entries are indistinguishable
             * here; re-queue to force so selected/worn
             * names keep priority (parcel entries also
             * resolve through force, bounded by the cap). */
            UUID id3 = id;
            this.forceNeedObjectNames.put(id3,
                    obj);
        }
    }

    private final void SendAgentFOV() {
        AgentFOV agentFOV = new AgentFOV();
        agentFOV.AgentData_Field.AgentID = getCircuitInfo().agentID;
        agentFOV.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        agentFOV.AgentData_Field.CircuitCode = getCircuitInfo().circuitCode;
        agentFOV.FOVBlock_Field.GenCounter = 0;
        agentFOV.FOVBlock_Field.VerticalAngle = 3.0543263f;
        agentFOV.setReliable(true);
        SendMessage(agentFOV);
    }

    public final void SendCompleteAgentMovement() {
        CompleteAgentMovement completeAgentMovement = new CompleteAgentMovement();
        completeAgentMovement.AgentData_Field.CircuitCode = getCircuitInfo().circuitCode;
        completeAgentMovement.AgentData_Field.AgentID = getCircuitInfo().agentID;
        completeAgentMovement.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        completeAgentMovement.setReliable(true);
        SendMessage(completeAgentMovement);
    }

    private final void SendEstateOwnerMessage(String str, String[] strArr) {
        EstateOwnerMessage estateOwnerMessage = new EstateOwnerMessage();
        estateOwnerMessage.AgentData_Field.AgentID = getCircuitInfo().agentID;
        estateOwnerMessage.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        estateOwnerMessage.AgentData_Field.TransactionID = new UUID(0L, 0L);
        estateOwnerMessage.MethodData_Field.Method = SLMessage.INSTANCE.stringToVariableOEM(str);
        estateOwnerMessage.MethodData_Field.Invoice = new UUID(0L, 0L);
        for (String str2 : strArr) {
            EstateOwnerMessage.ParamList paramList = new EstateOwnerMessage.ParamList();
            paramList.Parameter = SLMessage.INSTANCE.stringToVariableOEM(str2);
            estateOwnerMessage.ParamList_Fields.add(paramList);
        }
        estateOwnerMessage.setReliable(true);
        SendMessage(estateOwnerMessage);
    }

    private final void SendGroupSessionStart(UUID uuid) {
        ImprovedInstantMessage improvedInstantMessage = new ImprovedInstantMessage();
        improvedInstantMessage.AgentData_Field.AgentID = getCircuitInfo().agentID;
        improvedInstantMessage.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        improvedInstantMessage.MessageBlock_Field.FromGroup = false;
        improvedInstantMessage.MessageBlock_Field.ToAgentID = uuid;
        improvedInstantMessage.MessageBlock_Field.ParentEstateID = 0;
        improvedInstantMessage.MessageBlock_Field.RegionID = new UUID(0L, 0L);
        ImprovedInstantMessage.MessageBlock messageBlock = improvedInstantMessage.MessageBlock_Field;
        SLModules sLModules = this.modules;
        Intrinsics.checkNotNull(sLModules);
        messageBlock.Position = sLModules.getAvatarControl().getAgentPosition().getPosition();
        improvedInstantMessage.MessageBlock_Field.Offline = 0;
        improvedInstantMessage.MessageBlock_Field.Dialog = 15;
        improvedInstantMessage.MessageBlock_Field.ID = uuid;
        improvedInstantMessage.MessageBlock_Field.Timestamp = 0;
        improvedInstantMessage.MessageBlock_Field.FromAgentName = SLMessage.INSTANCE.stringToVariableOEM("todo");
        improvedInstantMessage.MessageBlock_Field.Message = SLMessage.INSTANCE.stringToVariableUTF("");
        improvedInstantMessage.MessageBlock_Field.BinaryBucket = new byte[1];
        improvedInstantMessage.setReliable(true);
        SendMessage(improvedInstantMessage);
    }

    private final boolean SendInstantMessage(UUID uuid, String str, int i) {
        SLModules modules = getModules();
        Intrinsics.checkNotNull(modules);
        if (!modules.getRlvController().canSendIM(uuid)) {
            return false;
        }
        ImprovedInstantMessage improvedInstantMessage = new ImprovedInstantMessage();
        improvedInstantMessage.AgentData_Field.AgentID = getCircuitInfo().agentID;
        improvedInstantMessage.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        improvedInstantMessage.MessageBlock_Field.FromGroup = false;
        improvedInstantMessage.MessageBlock_Field.ToAgentID = uuid;
        improvedInstantMessage.MessageBlock_Field.ParentEstateID = 0;
        improvedInstantMessage.MessageBlock_Field.RegionID = new UUID(0L, 0L);
        improvedInstantMessage.MessageBlock_Field.Position = new LLVector3();
        // BUILD 9.51 (item 3): known-offline friend (rights
        // bit verified, see knownOfflineIm) -- store-and-
        // forward hint on the wire, Firestorm parity, and one
        // "X is offline." system line in the IM per episode,
        // inserted before the local echo below so it reads
        // warning first, then the message. RLV canSendIM was
        // already checked above, so this fires only on a real
        // send.
        Friend friend951 = (i == 0 && this.userManager != null
                && this.userManager.getChatterList() != null
                && this.userManager.getChatterList()
                        .getFriendManager() != null)
                ? this.userManager.getChatterList()
                        .getFriendManager().getFriend(uuid)
                : null;
        boolean knownOffline = knownOfflineIm(friend951 != null,
                friend951 != null && friend951.isOnline,
                friend951 != null ? friend951.getRightsHas() : 0, i);
        improvedInstantMessage.MessageBlock_Field.Offline =
                knownOffline ? 1 : 0;
        if (offlineWarningDue(this.offlineWarned, uuid,
                knownOffline)) {
            HandleChatEvent(ChatterID.INSTANCE
                    .getUserChatterID(this.agentUUID, uuid),
                    new SLChatOnlineOfflineEvent(
                            new ChatMessageSourceUser(uuid),
                            this.agentUUID, false, true),
                    false);
        }
        improvedInstantMessage.MessageBlock_Field.Dialog = i;
        improvedInstantMessage.MessageBlock_Field.ID = new UUID(uuid.getMostSignificantBits() ^ getCircuitInfo().agentID.getMostSignificantBits(), uuid.getLeastSignificantBits() ^ getCircuitInfo().agentID.getLeastSignificantBits());
        improvedInstantMessage.MessageBlock_Field.Timestamp = 0;
        improvedInstantMessage.MessageBlock_Field.FromAgentName = SLMessage.INSTANCE.stringToVariableOEM("todo");
        improvedInstantMessage.MessageBlock_Field.Message = SLMessage.INSTANCE.stringToVariableUTF(str);
        improvedInstantMessage.MessageBlock_Field.BinaryBucket = new byte[0];
        improvedInstantMessage.setReliable(true);
        SendMessage(improvedInstantMessage);
        if (i != 20 && i != 41 && i != 42) {
            if (i == 26) {
                HandleChatEvent(ChatterID.INSTANCE.getUserChatterID(this.agentUUID, uuid), new SLChatLureRequestedEvent(str, this.agentUUID), false);
            } else {
                HandleChatEvent(ChatterID.INSTANCE.getUserChatterID(this.agentUUID, uuid), new SLChatTextEvent(new ChatMessageSourceUser(getCircuitInfo().agentID), this.agentUUID, str), false);
            }
        }
        return true;
    }

    private final void SendRetrieveInstantMessages() {
        RetrieveInstantMessages retrieveInstantMessages = new RetrieveInstantMessages();
        retrieveInstantMessages.AgentData_Field.AgentID = getCircuitInfo().agentID;
        retrieveInstantMessages.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        retrieveInstantMessages.setReliable(true);
        SendMessage(retrieveInstantMessages);
    }

    private final UUID getActiveGroupID() {
        if (this.modules != null) {
            return this.modules.getGroupManager().getActiveGroupID();
        }
        return null;
    }

    private final boolean getNeedObjectNames() {
        if (!this.forceNeedObjectNames.isEmpty()) {
            return true;
        }
        if (this.modules != null) {
            return this.modules.getDrawDistance().isObjectSelectEnabled();
        }
        return false;
    }

    private final boolean isEventMuted(ChatterID chatterID, SLChatEvent sLChatEvent) {
        if (this.modules == null) {
            return false;
        }
        SLMuteList sLMuteList = this.modules.getMuteList();
        ChatMessageSource source = sLChatEvent.getSourceField();
        if (source.getSourceType() == ChatMessageSource.ChatMessageSourceType.User) {
            UUID sourceUUID = source.getUuid();
            Intrinsics.checkNotNull(sourceUUID);
            if (sLMuteList.isMuted(sourceUUID, MuteType.AGENT)) {
                return true;
            }
        } else if (source.getSourceType() == ChatMessageSource.ChatMessageSourceType.Object) {
            UUID sourceUUID2 = source.getUuid();
            if (sourceUUID2 != null && !Intrinsics.areEqual(sourceUUID2, UUIDPool.ZeroUUID) && sLMuteList.isMuted(sourceUUID2, MuteType.OBJECT)) {
                return true;
            }
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            String sourceName = source.getSourceName(userManager);
            if (sourceName != null && sLMuteList.isMutedByName(sourceName)) {
                return true;
            }
        }
        if (!(chatterID instanceof ChatterID.ChatterIDGroup)) {
            return false;
        }
        UUID chatterUUID = ((ChatterID.ChatterIDGroup) chatterID).getUuid();
        return !Intrinsics.areEqual(chatterUUID, UUIDPool.ZeroUUID) && sLMuteList.isMuted(chatterUUID, MuteType.GROUP);
    }

    public final void notifyObjectPropertiesChange() {
        if (this.userManager != null) {
            this.userManager.getObjectsManager().requestObjectListUpdate();
        }
    }

    private final void processMyAvatarUpdate(SLObjectAvatarInfo sLObjectAvatarInfo) {
        if (this.modules != null) {
            if (sLObjectAvatarInfo.getParentObject() != null) {
                // Build 9.25 (riding camera): seated on an object, the
                // anchor is the avatar's maintained world position
                // (objectCoords[3], rotation-correct via world matrix)
                // with the vehicle root's velocity for interpolation.
                // getAbsolutePosition() sums local offsets without
                // parent rotation and the avatar's own velocity is ~0
                // while seated, so neither can carry the camera.
                this.modules.getAvatarControl().setAgentPosition(
                        sLObjectAvatarInfo.getObjectCoords().get(3),
                        sLObjectAvatarInfo.getRootPrim().getObjectCoords().get(2));
            } else {
                this.modules.getAvatarControl().setAgentPosition(sLObjectAvatarInfo.getAbsolutePosition(), sLObjectAvatarInfo.getObjectCoords().get(2));
            }
        }
    }

    // Build 9.25 (riding camera): while seated, the sim sends
    // movement updates for the vehicle, not for the parented
    // avatar, so the camera anchor was only ever refreshed at
    // sit time and stayed frozen there while the ride moved
    // away (inherited original-Phoenix behaviour; Firestorm
    // re-derives agent position from the object tree per frame).
    // When an updated object is an ancestor of my avatar,
    // refresh the anchor from the avatar's world position.
    // Gated on parented avatar: standing/walking/flying and
    // ground-sit paths are unchanged.
    private final void refreshAgentAnchorIfAncestor(SLObjectInfo updated) {
        if (updated == null || this.modules == null) {
            return;
        }
        SLObjectAvatarInfo agentAvatar = getGridConn().parcelInfo.getAgentAvatar();
        if (agentAvatar == null || agentAvatar.getParentObject() == null) {
            return;
        }
        SLObjectInfo ancestor = agentAvatar.getParentObject();
        while (ancestor != null) {
            if (ancestor == updated) {
                processMyAvatarUpdate(agentAvatar);
                return;
            }
            ancestor = ancestor.getParentObject();
        }
    }

    public final void AcceptFriendship(UUID uuid, UUID uuid2) {
        ChatterList chatterList;
        FriendManager friendManager;
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        UserManager userManager = this.userManager;
        if (userManager != null && (chatterList = userManager.getChatterList()) != null && (friendManager = chatterList.getFriendManager()) != null) {
            friendManager.addFriend(uuid);
        }
        AcceptFriendship acceptFriendship = new AcceptFriendship();
        acceptFriendship.AgentData_Field.AgentID = getCircuitInfo().agentID;
        acceptFriendship.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        UUID callingCardsFolderUUID = this.modules != null ? this.modules.getInventory().getCallingCardsFolderUUID() : null;
        AcceptFriendship.FolderData folderData = new AcceptFriendship.FolderData();
        if (callingCardsFolderUUID == null) {
            callingCardsFolderUUID = UUIDPool.ZeroUUID;
        }
        folderData.FolderID = callingCardsFolderUUID;
        acceptFriendship.FolderData_Fields.add(folderData);
        acceptFriendship.TransactionBlock_Field.TransactionID = uuid2;
        acceptFriendship.setReliable(true);
        SendMessage(acceptFriendship);
    }

    public final void AcceptInventoryOffer(int i, boolean z, UUID uuid, UUID uuid2, UUID uuid3) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        ImprovedInstantMessage improvedInstantMessage = new ImprovedInstantMessage();
        improvedInstantMessage.AgentData_Field.AgentID = getCircuitInfo().agentID;
        improvedInstantMessage.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        improvedInstantMessage.MessageBlock_Field.FromGroup = false;
        improvedInstantMessage.MessageBlock_Field.ToAgentID = uuid;
        improvedInstantMessage.MessageBlock_Field.ParentEstateID = 0;
        improvedInstantMessage.MessageBlock_Field.RegionID = new UUID(0L, 0L);
        improvedInstantMessage.MessageBlock_Field.Position = new LLVector3();
        improvedInstantMessage.MessageBlock_Field.Offline = 0;
        if (z) {
            improvedInstantMessage.MessageBlock_Field.Dialog = i + 1;
        } else {
            improvedInstantMessage.MessageBlock_Field.Dialog = i + 2;
        }
        improvedInstantMessage.MessageBlock_Field.ID = uuid2;
        improvedInstantMessage.MessageBlock_Field.Timestamp = 0;
        improvedInstantMessage.MessageBlock_Field.FromAgentName = SLMessage.INSTANCE.stringToVariableOEM("todo");
        improvedInstantMessage.MessageBlock_Field.Message = SLMessage.INSTANCE.stringToVariableUTF("");
        if (uuid3 != null) {
            ByteBuffer wrap = ByteBuffer.wrap(new byte[16]);
            wrap.order(ByteOrder.BIG_ENDIAN);
            wrap.putLong(uuid3.getMostSignificantBits());
            wrap.putLong(uuid3.getLeastSignificantBits());
            wrap.position(0);
            improvedInstantMessage.MessageBlock_Field.BinaryBucket = wrap.array();
        } else {
            improvedInstantMessage.MessageBlock_Field.BinaryBucket = new byte[0];
        }
        improvedInstantMessage.setReliable(true);
        SendMessage(improvedInstantMessage);
    }

    public final void AddFriend(UUID uuid, String str) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(str, "str");
        ImprovedInstantMessage improvedInstantMessage = new ImprovedInstantMessage();
        improvedInstantMessage.AgentData_Field.AgentID = getCircuitInfo().agentID;
        improvedInstantMessage.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        improvedInstantMessage.MessageBlock_Field.FromGroup = false;
        improvedInstantMessage.MessageBlock_Field.ToAgentID = uuid;
        improvedInstantMessage.MessageBlock_Field.ParentEstateID = 0;
        improvedInstantMessage.MessageBlock_Field.RegionID = new UUID(0L, 0L);
        improvedInstantMessage.MessageBlock_Field.Position = new LLVector3();
        improvedInstantMessage.MessageBlock_Field.Offline = 0;
        improvedInstantMessage.MessageBlock_Field.Dialog = 38;
        improvedInstantMessage.MessageBlock_Field.ID = new UUID(uuid.getMostSignificantBits() ^ getCircuitInfo().agentID.getMostSignificantBits(), uuid.getLeastSignificantBits() ^ getCircuitInfo().agentID.getLeastSignificantBits());
        improvedInstantMessage.MessageBlock_Field.Timestamp = 0;
        improvedInstantMessage.MessageBlock_Field.FromAgentName = SLMessage.INSTANCE.stringToVariableOEM("todo");
        improvedInstantMessage.MessageBlock_Field.Message = SLMessage.INSTANCE.stringToVariableUTF(str);
        improvedInstantMessage.MessageBlock_Field.BinaryBucket = new byte[0];
        improvedInstantMessage.setReliable(true);
        SendMessage(improvedInstantMessage);
    }

    public final void BuyObject(int i, byte b, int i2) {
        /* BUILD 9.201: @buy=n. */
        try {
            if (this.modules != null && !this.modules
                    .getRlvController().canBuy9201()) {
                return;
            }
        } catch (Exception ignored) {
        }
        UUID activeGroupID = getActiveGroupID();
        ObjectBuy objectBuy = new ObjectBuy();
        objectBuy.AgentData_Field.AgentID = getCircuitInfo().agentID;
        objectBuy.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        ObjectBuy.AgentData agentData = objectBuy.AgentData_Field;
        if (activeGroupID == null) {
            activeGroupID = UUIDPool.ZeroUUID;
        }
        agentData.GroupID = activeGroupID;
        ObjectBuy.AgentData agentData2 = objectBuy.AgentData_Field;
        SLModules modules = getModules();
        Intrinsics.checkNotNull(modules);
        SLInventoryEntry sLInventoryEntry = modules.getInventory().rootFolder;
        Intrinsics.checkNotNull(sLInventoryEntry);
        agentData2.CategoryID = sLInventoryEntry.uuid;
        ObjectBuy.ObjectData objectData = new ObjectBuy.ObjectData();
        objectData.ObjectLocalID = i;
        objectData.SaleType = b;
        objectData.SalePrice = i2;
        objectBuy.ObjectData_Fields.add(objectData);
        objectBuy.setReliable(true);
        SendMessage(objectBuy);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLCircuit
    public void CloseCircuit() {
        Debug.Printf("AgentCircuit: closing circuit.", new Object[0]);
        if (this.modules != null) {
            this.modules.HandleCloseCircuit();
        }
        if (this.userManager != null) {
            this.userManager.clearActiveAgentCircuit(this);
        }
        if (this.agentNameSubscription != null) {
            Subscription<?, ?> subscription = this.agentNameSubscription;
            Intrinsics.checkNotNull(subscription);
            subscription.unsubscribe();
            this.agentNameSubscription = null;
        }
        super.CloseCircuit();
    }

    public final void DerezObject(int i, EDeRezDestination eDeRezDestination) {
        Intrinsics.checkNotNullParameter(eDeRezDestination, "eDeRezDestination");
        UUID activeGroupID = getActiveGroupID();
        DeRezObject deRezObject = new DeRezObject();
        deRezObject.AgentData_Field.AgentID = getCircuitInfo().agentID;
        deRezObject.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        DeRezObject.AgentBlock agentBlock = deRezObject.AgentBlock_Field;
        if (activeGroupID == null) {
            activeGroupID = new UUID(0L, 0L);
        }
        agentBlock.GroupID = activeGroupID;
        deRezObject.AgentBlock_Field.Destination = eDeRezDestination.getCode();
        deRezObject.AgentBlock_Field.DestinationID = new UUID(0L, 0L);
        deRezObject.AgentBlock_Field.PacketCount = 1;
        deRezObject.AgentBlock_Field.PacketNumber = 0;
        deRezObject.AgentBlock_Field.TransactionID = UUID.randomUUID();
        DeRezObject.ObjectData objectData = new DeRezObject.ObjectData();
        objectData.ObjectLocalID = i;
        deRezObject.ObjectData_Fields.add(objectData);
        deRezObject.setReliable(true);
        SendMessage(deRezObject);
    }

    public final void DoRequestPayPrice(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        SLObjectInfo sLObjectInfo = getGridConn().parcelInfo.allObjectsNearby.get(uuid);
        if (sLObjectInfo != null) {
            if (sLObjectInfo.getPayInfo() != null) {
                this.eventBus.publish(new SLObjectPayInfoEvent(sLObjectInfo));
                return;
            }
            RequestPayPrice requestPayPrice = new RequestPayPrice();
            requestPayPrice.ObjectData_Field.ObjectID = uuid;
            requestPayPrice.setReliable(true);
            SendMessage(requestPayPrice);
        }
    }

    public final void GenerateChatMoneyEvent(UUID uuid, int i, int i2) {
        HandleChatEvent(uuid != null ? ChatterID.INSTANCE.getUserChatterID(this.agentUUID, uuid) : this.localChatterID, new SLChatBalanceChangedEvent(uuid != null ? new ChatMessageSourceUser(uuid) : ChatMessageSourceUnknown.INSTANCE.getInstance(), this.agentUUID, true, i, i2), true);
        if (this.modules != null) {
            SLFinancialInfo financialInfo = this.modules.getFinancialInfo();
            Intrinsics.checkNotNull(uuid);
            financialInfo.RecordChatEvent(uuid, i, i2);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleAgentMovementComplete(AgentMovementComplete agentMovementComplete) {
        Intrinsics.checkNotNullParameter(agentMovementComplete, "agentMovementComplete");
        this.regionHandle = agentMovementComplete.Data_Field.RegionHandle;
        SLModules sLModules = this.modules;
        Intrinsics.checkNotNull(sLModules);
        SLAvatarControl avatarControl = sLModules.getAvatarControl();
        LLVector3 lLVector3 = agentMovementComplete.Data_Field.Position;
        Intrinsics.checkNotNull(lLVector3);
        avatarControl.setAgentPosition(lLVector3, null);
        Debug.Printf("Got agentPosition: %s", this.modules.getAvatarControl().getAgentPosition().getImmutablePosition());
        SendAgentFOV();
        this.modules.getAvatarAppearance().SendAgentWearablesRequest();
        SendRetrieveInstantMessages();
        this.modules.getAvatarControl().setEnableAgentUpdates(true);
        /* BUILD 9.73: Privacy higher alert -- a listed
         * friend must not see me online (GrantUserRights
         * online+map off). Idempotent, so running it on
         * login and every region change sends nothing
         * once already off. BUILD 9.76: only this
         * account's own list is enforced, and this first
         * touch claims any pre-9.76 global privacy
         * settings for this account. */
        PrivacyAlarm.enforceHigherAlertRights(this,
                this.userManager);
    }

    // BUILD 8.0-diag (web media, Phase 0): the base handler
    // dropped ParcelMediaUpdate on the floor; the parcel's
    // web media now lands in the parcel media state, which
    // binds the parcel surface by its MediaID.
    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleParcelMediaUpdate(ParcelMediaUpdate parcelMediaUpdate) {
        Intrinsics.checkNotNullParameter(parcelMediaUpdate, "parcelMediaUpdate");
        ParcelMediaState.applyUpdate(parcelMediaUpdate);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleAlertMessage(AlertMessage alertMessage) {
        Intrinsics.checkNotNullParameter(alertMessage, "alertMessage");
        ChatterID chatterID = this.localChatterID;
        ChatMessageSourceUnknown companion = ChatMessageSourceUnknown.INSTANCE.getInstance();
        UUID uuid = this.agentUUID;
        SLMessage.Companion companion2 = SLMessage.INSTANCE;
        byte[] bArr = alertMessage.AlertData_Field.Message;
        Intrinsics.checkNotNull(bArr);
        String alertText9183 =
                companion2.stringFromVariableOEM(bArr);
        /* BUILD 9.185: record every sim alert
         * (text + time) before display dedupe,
         * so the Create watcher can end/retry
         * an attempt the sim refused and the
         * dev scan can print the actual text
         * instead of a redacted length. */
        com.lumiyaviewer.lumiya.render.Perf9185
                .lastAlertText9185 = alertText9183;
        com.lumiyaviewer.lumiya.render.Perf9185
                .lastAlertMs9185 =
                System.currentTimeMillis();
        /* BUILD 9.183: the same refusal repeated
         * (9.182 Create: "failed to place" over
         * and over) shows once; a different alert
         * or the same after the window shows
         * normally. */
        long now9183 = System.currentTimeMillis();
        if (com.lumiyaviewer.lumiya.render.Perf9183
                .alertIsRepeat9183(
                        this.lastAlertText9183,
                        this.lastAlertMs9183,
                        alertText9183, now9183)) {
            com.lumiyaviewer.lumiya.render.Perf9183
                    .alertDeduped9183++;
            return;
        }
        this.lastAlertText9183 = alertText9183;
        this.lastAlertMs9183 = now9183;
        HandleChatEvent(chatterID, new SLChatSystemMessageEvent(companion, uuid, alertText9183), true);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleAvatarAnimation(AvatarAnimation avatarAnimation) {
        /* BUILD 9.137 sampling: avatar animation. */
        int sampleToken9137 = com.lumiyaviewer.lumiya
                .render.Perf9136.begin(
                com.lumiyaviewer.lumiya.render.Perf9136
                        .CAT_AVATAR_ANIM);
        try {
            handleAvatarAnimation9137(avatarAnimation);
        } finally {
            com.lumiyaviewer.lumiya.render.Perf9136
                    .end(sampleToken9137);
        }
    }

    private final void handleAvatarAnimation9137(AvatarAnimation avatarAnimation) {
        Intrinsics.checkNotNullParameter(avatarAnimation, "avatarAnimation");
        SLParcelInfo sLParcelInfo = getGridConn().parcelInfo;
        if (this.modules == null) {
            return;
        }
        sLParcelInfo.ApplyAvatarAnimation$app_debug(avatarAnimation, this.modules.getAvatarControl());
    }

    // ANIMESH (unified4): route ObjectAnimation into the object layer,
    // mirroring HandleAvatarAnimation. Firestorm's
    // process_object_animation stores the signaled list per object and
    // pokes the object's control avatar; here the list lands on the
    // SLObjectInfo and the render-side ControlAvatar picks it up.
    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleObjectAnimation(ObjectAnimation objectAnimation) {
        /* BUILD 9.137 sampling: object animation
         * (same category as avatar animation). */
        int sampleToken9137 = com.lumiyaviewer.lumiya
                .render.Perf9136.begin(
                com.lumiyaviewer.lumiya.render.Perf9136
                        .CAT_AVATAR_ANIM);
        try {
            handleObjectAnimation9137(objectAnimation);
        } finally {
            com.lumiyaviewer.lumiya.render.Perf9136
                    .end(sampleToken9137);
        }
    }

    private final void handleObjectAnimation9137(ObjectAnimation objectAnimation) {
        Intrinsics.checkNotNullParameter(objectAnimation, "objectAnimation");
        SLParcelInfo sLParcelInfo = getGridConn().parcelInfo;
        if (this.modules == null) {
            return;
        }
        sLParcelInfo.ApplyObjectAnimation$app_debug(objectAnimation);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleAvatarAppearance(AvatarAppearance avatarAppearance) {
        Intrinsics.checkNotNullParameter(avatarAppearance, "avatarAppearance");
        Debug.Log("Got AvatarAppearance, ID = " + avatarAppearance.Sender_Field.ID + " isTrial = " + avatarAppearance.Sender_Field.IsTrial + ", our ID = " + getCircuitInfo().agentID);
        if (Intrinsics.areEqual(avatarAppearance.Sender_Field.ID, getCircuitInfo().agentID) && this.modules != null) {
            this.modules.getAvatarAppearance().HandleAvatarAppearance(avatarAppearance);
        }
        SLParcelInfo sLParcelInfo = getGridConn().parcelInfo;
        sLParcelInfo.ApplyAvatarAppearance$app_debug(avatarAppearance);
    }

    // BUILD 9.15: Reset Skeleton HUD effect (Firestorm
    // llhudeffectresetskeleton.cpp). Type 19, TypeData is
    // 17 bytes: target avatar UUID (big-endian, the
    // packUUID order) + one reset-animations byte.
    // Firestorm broadcasts this for the OWN avatar so other
    // viewers reset her skeleton too, and applies an
    // incoming effect only when source == target
    // (owner-only; a null target means the source).
    // Phoenix previously neither sent nor handled it.
    public static final int HUD_EFFECT_RESET_SKELETON = 19;

    /** Decision seam for the rig: the avatar an incoming
     *  effect resets, or null if it is not a well-formed
     *  owner-issued reset-skeleton effect. */
    public static java.util.UUID resetSkeletonTarget(
            ViewerEffect.Effect effect) {
        if (effect == null
                || effect.Type != HUD_EFFECT_RESET_SKELETON
                || effect.TypeData == null
                || effect.TypeData.length != 17
                || effect.AgentID == null) {
            return null;
        }
        java.nio.ByteBuffer buf =
                java.nio.ByteBuffer.wrap(effect.TypeData);
        java.util.UUID target =
                new java.util.UUID(buf.getLong(), buf.getLong());
        if (target.getMostSignificantBits() == 0L
                && target.getLeastSignificantBits() == 0L) {
            target = effect.AgentID;
        }
        return target.equals(effect.AgentID) ? target : null;
    }

    public static boolean resetSkeletonAnimationsFlag(
            ViewerEffect.Effect effect) {
        return effect != null && effect.TypeData != null
                && effect.TypeData.length == 17
                && effect.TypeData[16] != 0;
    }

    /** Broadcast own-avatar Reset Skeleton to other viewers
     *  (Firestorm self-reset path). Local reset is done by
     *  the caller directly; the sim echo coalesces through
     *  the reset latch. */
    public final void sendResetSkeletonEffect(
            boolean resetAnimations) {
        ViewerEffect msg = new ViewerEffect();
        msg.AgentData_Field.AgentID = getCircuitInfo().agentID;
        msg.AgentData_Field.SessionID =
                getCircuitInfo().sessionID;
        ViewerEffect.Effect effect = new ViewerEffect.Effect();
        effect.ID = java.util.UUID.randomUUID();
        effect.AgentID = getCircuitInfo().agentID;
        effect.Type = HUD_EFFECT_RESET_SKELETON;
        effect.Duration = 1.0f;
        effect.Color = new byte[4];
        java.nio.ByteBuffer buf =
                java.nio.ByteBuffer.allocate(17);
        buf.putLong(getCircuitInfo().agentID
                .getMostSignificantBits());
        buf.putLong(getCircuitInfo().agentID
                .getLeastSignificantBits());
        buf.put((byte) (resetAnimations ? 1 : 0));
        effect.TypeData = buf.array();
        msg.Effect_Fields.add(effect);
        msg.setReliable(true);
        SendMessage(msg);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleViewerEffect(ViewerEffect viewerEffect) {
        Intrinsics.checkNotNullParameter(viewerEffect,
                "viewerEffect");
        for (ViewerEffect.Effect effect
                : viewerEffect.Effect_Fields) {
            java.util.UUID target = resetSkeletonTarget(effect);
            if (target == null) {
                continue;
            }
            SLObjectInfo info = getGridConn().parcelInfo
                    .allObjectsNearby.get(target);
            if (info == null || !info.isAvatar()) {
                continue;
            }
            DrawableAvatar avatar = SpatialIndex.INSTANCE
                    .getInstance().getDrawableAvatar(info);
            if (avatar != null) {
                avatar.resetSkeleton();
            }
            if (resetSkeletonAnimationsFlag(effect)
                    && target.equals(getCircuitInfo().agentID)
                    && this.modules != null) {
                this.modules.getAvatarControl()
                        .StopAvatarAnimations();
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleAvatarInterestsReply(AvatarInterestsReply avatarInterestsReply) {
        Intrinsics.checkNotNullParameter(avatarInterestsReply, "avatarInterestsReply");
        StringBuilder sbAppend = new StringBuilder().append("got AvatarInterestsReply: wantToText = ");
        SLMessage.Companion companion = SLMessage.INSTANCE;
        byte[] bArr = avatarInterestsReply.PropertiesData_Field.WantToText;
        Intrinsics.checkNotNull(bArr);
        Debug.Log(sbAppend.append(companion.stringFromVariableOEM(bArr)).toString());
        StringBuilder sbAppend2 = new StringBuilder().append("got AvatarInterestsReply: skillText = ");
        SLMessage.Companion companion2 = SLMessage.INSTANCE;
        byte[] bArr2 = avatarInterestsReply.PropertiesData_Field.SkillsText;
        Intrinsics.checkNotNull(bArr2);
        Debug.Log(sbAppend2.append(companion2.stringFromVariableOEM(bArr2)).toString());
    }

    public final void HandleChatEvent(ChatterID chatterID, SLChatEvent sLChatEvent, boolean z) {
        UserManager userManager;
        ChatterList chatterList;
        ActiveChattersManager activeChattersManager;
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        Intrinsics.checkNotNullParameter(sLChatEvent, "sLChatEvent");
        if (!isEventMuted(chatterID, sLChatEvent) && (userManager = this.userManager) != null && (chatterList = userManager.getChatterList()) != null && (activeChattersManager = chatterList.getActiveChattersManager()) != null) {
            activeChattersManager.HandleChatEvent(chatterID, sLChatEvent, z);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleChatFromSimulator(ChatFromSimulator chatFromSimulator) {
        /* BUILD 9.137 sampling: chat handling/UI. */
        int sampleToken9137 = com.lumiyaviewer.lumiya
                .render.Perf9136.begin(
                com.lumiyaviewer.lumiya.render.Perf9136
                        .CAT_CHAT);
        try {
            handleChatFromSimulator9137(chatFromSimulator);
        } finally {
            com.lumiyaviewer.lumiya.render.Perf9136
                    .end(sampleToken9137);
        }
    }

    private final void handleChatFromSimulator9137(ChatFromSimulator chatFromSimulator) {
        Intrinsics.checkNotNullParameter(chatFromSimulator, "chatFromSimulator");
        SLModules modules = getModules();
        if (modules == null || !modules.getRlvController().onIncomingChat(chatFromSimulator)) {
            UUID uuid = chatFromSimulator.ChatData_Field.SourceID;
            SLMessage.Companion companion = SLMessage.INSTANCE;
            byte[] bArr = chatFromSimulator.ChatData_Field.FromName;
            Intrinsics.checkNotNull(bArr);
            String stringFromVariableOEM = companion.stringFromVariableOEM(bArr);
            SLMessage.Companion companion2 = SLMessage.INSTANCE;
            byte[] bArr2 = chatFromSimulator.ChatData_Field.Message;
            Intrinsics.checkNotNull(bArr2);
            String stringFromVariableUTF = companion2.stringFromVariableUTF(bArr2);
            UUID uuidFromString = null;
            if (chatFromSimulator.ChatData_Field.ChatType == 8 && chatFromSimulator.ChatData_Field.SourceType == 2 && KtTextDefaults.startsWith$default(stringFromVariableOEM, "#Firestorm LSL Bridge", false, 2, (Object) null) && KtTextDefaults.startsWith$default(stringFromVariableUTF, "<bridgeURL>", false, 2, (Object) null)) {
                return;
            }
            if (chatFromSimulator.ChatData_Field.SourceType == 1 && modules != null) {
                RLVController rlvController = modules.getRlvController();
                Intrinsics.checkNotNull(uuid);
                if (!rlvController.canRecvChat(stringFromVariableUTF, uuid)) {
                    return;
                }
            }
            /* BUILD 9.171: nearby typing start/stop
             * (ChatType 4/5) was dropped here, so no
             * typing state/sound/label could happen.
             * Record it (Firestorm llviewermessage)
             * and return; never a chat line. Own
             * typing is not shown to self. */
            if (chatFromSimulator.ChatData_Field.ChatType == 4
                    || chatFromSimulator.ChatData_Field.ChatType == 5) {
                try {
                    if (chatFromSimulator.ChatData_Field.SourceType == 1
                            && uuid != null
                            && !uuid.equals(this.agentUUID)) {
                        boolean start = chatFromSimulator
                                .ChatData_Field.ChatType == 4;
                        com.lumiyaviewer.lumiya.slproto
                                .chat.Typing9171.Transition t =
                                com.lumiyaviewer.lumiya
                                        .slproto.chat
                                        .Typing9171
                                        .noteLocal9171(uuid,
                                                stringFromVariableOEM,
                                                start,
                                                System.currentTimeMillis());
                        if (t == com.lumiyaviewer.lumiya
                                        .slproto.chat
                                        .Typing9171.Transition
                                        .STARTED
                                && modules != null
                                && modules.getSoundPlayer()
                                        != null) {
                            modules.getSoundPlayer()
                                    .playTypingSound9171(
                                            chatFromSimulator
                                                    .ChatData_Field
                                                    .Position);
                        }
                    }
                } catch (Throwable ignored) {
                }
                return;
            }
            if (chatFromSimulator.ChatData_Field.Audible != 1 || chatFromSimulator.ChatData_Field.ChatType == 6) {
                return;
            }
            switch (chatFromSimulator.ChatData_Field.SourceType) {
                case 1:
                    ChatterID chatterID = this.localChatterID;
                    Intrinsics.checkNotNull(uuid);
                    /* BUILD 9.171: message arrival
                     * clears that avatar's typing. */
                    try {
                        com.lumiyaviewer.lumiya.slproto
                                .chat.Typing9171
                                .clearLocal9171(uuid);
                    } catch (Throwable ignored) {
                    }
                    HandleChatEvent(chatterID, new SLChatTextEvent(new ChatMessageSourceUser(uuid), this.agentUUID, stringFromVariableUTF), true);
                    break;
                case 2:
                    MatchResult relayMatch = StringsKt.isBlank(stringFromVariableOEM) ? SLAgentCircuitKt.RELAY_CHAT_REGEX.find(stringFromVariableUTF, 0) : null;
                    if (relayMatch != null) {
                        try {
                            uuidFromString = UUID.fromString(relayMatch.getGroupValues().get(1));
                        } catch (Exception e) {
                        }
                        UUID speakerUUID = uuidFromString;
                        String strippedText = relayMatch.getGroupValues().get(3);
                        if (speakerUUID != null) {
                            HandleChatEvent(this.localChatterID, new SLChatTextEvent(new ChatMessageSourceUser(speakerUUID), this.agentUUID, strippedText), true);
                        } else {
                            ChatterID chatterID2 = this.localChatterID;
                            Intrinsics.checkNotNull(uuid);
                            HandleChatEvent(chatterID2, new SLChatTextEvent(new ChatMessageSourceObject(uuid, relayMatch.getGroupValues().get(2)), this.agentUUID, strippedText), true);
                        }
                    } else {
                        ChatterID chatterID3 = this.localChatterID;
                        Intrinsics.checkNotNull(uuid);
                        HandleChatEvent(chatterID3, new SLChatTextEvent(new ChatMessageSourceObject(uuid, stringFromVariableOEM), this.agentUUID, stringFromVariableUTF), true);
                    }
                    break;
                default:
                    HandleChatEvent(this.localChatterID, new SLChatTextEvent(ChatMessageSourceUnknown.INSTANCE.getInstance(), this.agentUUID, stringFromVariableUTF), true);
                    break;
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleImprovedInstantMessage(ImprovedInstantMessage improvedInstantMessage) {
        ChatMessageSource chatMessageSourceObject;
        Intrinsics.checkNotNullParameter(improvedInstantMessage, "improvedInstantMessage");
        int i = improvedInstantMessage.MessageBlock_Field.Dialog;
        if (i == 19 || i == 31) {
            UUID uuid = improvedInstantMessage.AgentData_Field.AgentID;
            Intrinsics.checkNotNull(uuid);
            SLMessage.Companion companion = SLMessage.INSTANCE;
            byte[] bArr = improvedInstantMessage.MessageBlock_Field.FromAgentName;
            Intrinsics.checkNotNull(bArr);
            ChatMessageSource chatMessageSourceObject2 = new ChatMessageSourceObject(uuid, companion.stringFromVariableOEM(bArr));
            chatMessageSourceObject = chatMessageSourceObject2;
        } else if (i == 3) {
            ChatMessageSource chatMessageSourceObject3 = ChatMessageSourceUnknown.INSTANCE.getInstance();
            chatMessageSourceObject = chatMessageSourceObject3;
        } else if (Intrinsics.areEqual(UUIDPool.ZeroUUID, improvedInstantMessage.AgentData_Field.AgentID)) {
            ChatMessageSource chatMessageSourceObject4 = ChatMessageSourceUnknown.INSTANCE.getInstance();
            chatMessageSourceObject = chatMessageSourceObject4;
        } else {
            UUID uuid2 = improvedInstantMessage.AgentData_Field.AgentID;
            Intrinsics.checkNotNull(uuid2);
            ChatMessageSource chatMessageSourceObject5 = new ChatMessageSourceUser(uuid2);
            chatMessageSourceObject = chatMessageSourceObject5;
            SLModules modules = getModules();
            Intrinsics.checkNotNull(modules);
            RLVController rlvController = modules.getRlvController();
            UUID sourceUUID = chatMessageSourceObject.getUuid();
            Intrinsics.checkNotNull(sourceUUID);
            if (!rlvController.canRecvIM(sourceUUID)) {
                return;
            }
        }
        HandleIM(improvedInstantMessage, chatMessageSourceObject);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleImprovedTerseObjectUpdate(ImprovedTerseObjectUpdate improvedTerseObjectUpdate) {
        Intrinsics.checkNotNullParameter(improvedTerseObjectUpdate, "improvedTerseObjectUpdate");
        SLParcelInfo sLParcelInfo = getGridConn().parcelInfo;
        RequestMultipleObjects requestMultipleObjects = null;
        for (ImprovedTerseObjectUpdate.ObjectData objectData : improvedTerseObjectUpdate.ObjectData_Fields) {
          // BUILD 9.97: per-object guard + parcel lock (see
          // HandleObjectUpdate).
          try { synchronized (sLParcelInfo) {
            SLObjectInfo.Companion companion = SLObjectInfo.INSTANCE;
            Intrinsics.checkNotNull(objectData);
            int localID = companion.getLocalID(objectData);
            UUID uuid = sLParcelInfo.uuidsNearby.get(Integer.valueOf(localID));
            SLObjectInfo sLObjectInfo = null;
            if (uuid != null) {
                SLObjectInfo sLObjectInfo2 = sLParcelInfo.allObjectsNearby.get(uuid);
                sLObjectInfo = sLObjectInfo2;
                if (sLObjectInfo != null) {
                    sLObjectInfo.ApplyTerseObjectUpdate(objectData);
                    if ((sLObjectInfo instanceof SLObjectAvatarInfo) && ((SLObjectAvatarInfo) sLObjectInfo).getIsMyAvatarField()) {
                        processMyAvatarUpdate((SLObjectAvatarInfo) sLObjectInfo);
                    } else if (sLObjectInfo.isMyAttachment()) {
                        processMyAttachmentUpdate(sLObjectInfo);
                    } else {
                        refreshAgentAnchorIfAncestor(sLObjectInfo);
                    }
                }
            }
            if (sLObjectInfo == null) {
                if (requestMultipleObjects == null) {
                    requestMultipleObjects = new RequestMultipleObjects();
                    requestMultipleObjects.AgentData_Field.AgentID = getCircuitInfo().agentID;
                    requestMultipleObjects.AgentData_Field.SessionID = getCircuitInfo().sessionID;
                }
                RequestMultipleObjects.ObjectData objectData2 = new RequestMultipleObjects.ObjectData();
                objectData2.CacheMissType = 0;
                objectData2.ID = localID;
                requestMultipleObjects.ObjectData_Fields.add(objectData2);
            }
          } } catch (Throwable t) { Debug.Warning(t); }
        }
        if (requestMultipleObjects != null) {
            Debug.Log("Handing cache miss for terse update: " + requestMultipleObjects.ObjectData_Fields.size() + " objects.");
            requestMultipleObjects.setReliable(true);
            SendMessage(requestMultipleObjects);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleKillObject(KillObject killObject) {
        SLParticleSim particleSim;
        Intrinsics.checkNotNullParameter(killObject, "killObject");
        SLParcelInfo sLParcelInfo = getGridConn().parcelInfo;
        boolean z = false;
        for (KillObject.ObjectData objectData : killObject.ObjectData_Fields) {
            SLModules sLModules = this.modules;
            if (sLModules != null && (particleSim = sLModules.getParticleSim()) != null) {
                particleSim.onObjectKilled(objectData.ID);
            }
            if (sLParcelInfo.killObject$app_debug(this, objectData.ID)) {
                z = true;
            }
        }
        if (z) {
            this.objectPropertiesRateLimiter.fire();
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleLayerData(LayerData layerData) {
        Intrinsics.checkNotNullParameter(layerData, "layerData");
        if (layerData.LayerID_Field.Type != 76) {
            return;
        }
        SLParcelInfo sLParcelInfo = getGridConn().parcelInfo;
        TerrainData terrainData = sLParcelInfo.terrainData;
        byte[] bArr = layerData.LayerDataData_Field.Data;
        Intrinsics.checkNotNull(bArr);
        terrainData.ProcessLayerData(bArr);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleLoadURL(LoadURL loadURL) {
        Intrinsics.checkNotNullParameter(loadURL, "loadURL");
        ChatterID chatterID = this.localChatterID;
        UUID uuid = loadURL.Data_Field.ObjectID;
        Intrinsics.checkNotNull(uuid);
        SLMessage.Companion companion = SLMessage.INSTANCE;
        byte[] bArr = loadURL.Data_Field.ObjectName;
        Intrinsics.checkNotNull(bArr);
        HandleChatEvent(chatterID, new SLChatTextEvent(new ChatMessageSourceObject(uuid, companion.stringFromVariableOEM(bArr)), this.agentUUID, loadURL), true);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleObjectProperties(ObjectProperties objectProperties) {
        UUID id;
        UserManager userManager;
        ObjectsManager objectsManager;
        ObjectsManager objectsManager2;
        ObjectsManager objectsManager3;
        Intrinsics.checkNotNullParameter(objectProperties, "objectProperties");
        Debug.Log("ObjectProperties: " + objectProperties.ObjectData_Fields.size() + " ObjectSelect replies. Reqd " + this.objectNamesRequested.size() + " obj, remains " + getGridConn().parcelInfo.objectNamesQueue.size() + " objects.");
        for (ObjectProperties.ObjectData objectData : objectProperties.ObjectData_Fields) {
            UUID objectID = objectData.ObjectID;
            Intrinsics.checkNotNull(objectID);
            SLObjectInfo remove = getGridConn().parcelInfo.objectNamesQueue.remove(objectID);
            if (remove != null) {
                Intrinsics.checkNotNull(objectData);
                remove.ApplyObjectProperties(objectData);
                UserManager userManager2 = this.userManager;
                if (userManager2 != null && (objectsManager3 = userManager2.getObjectsManager()) != null) {
                    objectsManager3.requestObjectProfileUpdate(remove.getLocalID());
                }
            }
            SLObjectInfo remove2 = this.forceNeedObjectNames.remove(objectID);
            if (remove2 != null) {
                Intrinsics.checkNotNull(objectData);
                remove2.ApplyObjectProperties(objectData);
                UserManager userManager3 = this.userManager;
                if (userManager3 != null && (objectsManager2 = userManager3.getObjectsManager()) != null) {
                    objectsManager2.requestObjectProfileUpdate(remove2.getLocalID());
                }
                SLObjectInfo parentObject = remove2.getParentObject();
                if (parentObject != null && (id = parentObject.getId()) != null && (userManager = this.userManager) != null && (objectsManager = userManager.getObjectsManager()) != null) {
                    objectsManager.requestTouchableChildrenUpdate(id);
                }
            }
            /* BUILD 9.103: never drop a name reply --
             * if the object left both queues (timeout/
             * clear) but was requested, apply to the
             * requested instance directly. */
            SLObjectInfo requested =
                    this.objectNamesRequested.remove(objectID);
            this.objectNamesSentAt.remove(objectID);
            this.objectNameAttempts.remove(objectID);
            if (remove == null && remove2 == null
                    && requested != null) {
                requested.ApplyObjectProperties(objectData);
                UserManager userManager4 = this.userManager;
                if (userManager4 != null
                        && userManager4.getObjectsManager()
                                != null) {
                    userManager4.getObjectsManager()
                            .requestObjectProfileUpdate(
                                    requested.getLocalID());
                    SLObjectInfo parent2 =
                            requested.getParentObject();
                    if (parent2 != null
                            && parent2.getId() != null) {
                        userManager4.getObjectsManager()
                                .requestTouchableChildrenUpdate(
                                        parent2.getId());
                    }
                }
            }
        }
        /* BUILD 9.115: answered transient selects end
         * (the held pick is exempt). */
        {
            java.util.List<Integer> answered =
                    new java.util.ArrayList<>();
            for (ObjectProperties.ObjectData answeredData
                    : objectProperties.ObjectData_Fields) {
                SLObjectInfo known =
                        answeredData.ObjectID == null ? null
                        : getGridConn()
                        .parcelInfo.allObjectsNearby
                        .get(answeredData.ObjectID);
                if (known != null) {
                    answered.add(Integer.valueOf(
                            known.getLocalID()));
                }
            }
            deselectTransient(answered);
        }
        /* BUILD 9.106: first reply unblocks the next
         * batch; unanswered IDs expire/re-queue via the
         * timeout instead of stalling everyone. */
        this.doingObjectSelection = false;
        if (System.currentTimeMillis()
                >= this.lastObjectSelection + 500L) {
            ProcessObjectSelection();
        }
        this.objectPropertiesRateLimiter.fire();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleObjectUpdate(ObjectUpdate objectUpdate) {
        UserManager userManager;
        ObjectsManager objectsManager;
        SubscriptionPool<SubscriptionSingleKey, MyAvatarState> subscriptionPoolMyAvatarState;
        SLAvatarAppearance avatarAppearance;
        Intrinsics.checkNotNullParameter(objectUpdate, "objectUpdate");
        SLParcelInfo sLParcelInfo = getGridConn().parcelInfo;
        boolean z = false;
        boolean z2 = false;
        for (ObjectUpdate.ObjectData objectData : objectUpdate.ObjectData_Fields) {
          // BUILD 9.97: per-object guard + parcel lock. A throw
          // on one object must not lose the rest of the message
          // (reliable packets are acked before handling, so the
          // sim never resends), and Apply must not race the
          // PrimCompute initSpatialIndex walk recomputing the
          // same worldMatrix fields from another snapshot.
          try { synchronized (sLParcelInfo) {
            if (objectData.PCode == 47 || objectData.PCode == 9) {
                UUID fullID = objectData.FullID;
                SLObjectInfo sLObjectInfo = fullID != null ? sLParcelInfo.allObjectsNearby.get(fullID) : null;
                if (sLObjectInfo != null) {
                    int i = sLObjectInfo.getParentID();
                    Intrinsics.checkNotNull(objectData);
                    sLObjectInfo.ApplyObjectUpdate(objectData);
                    sLParcelInfo.updateObjectParent$app_debug(i, sLObjectInfo);
                    if (sLObjectInfo.getParentID() != i && (sLObjectInfo instanceof SLObjectAvatarInfo) && ((SLObjectAvatarInfo) sLObjectInfo).getIsMyAvatarField()) {
                        z = true;
                    }
                    z2 = true;
                } else {
                    SLObjectInfo.Companion companion = SLObjectInfo.INSTANCE;
                    UUID uuid = this.agentUUID;
                    Intrinsics.checkNotNull(objectData);
                    sLObjectInfo = companion.create(uuid, objectData, getCircuitInfo().agentID);
                    if (sLParcelInfo.addObject$app_debug(sLObjectInfo)) {
                        z2 = true;
                    }
                    if ((sLObjectInfo instanceof SLObjectAvatarInfo) && ((SLObjectAvatarInfo) sLObjectInfo).getIsMyAvatarField()) {
                        Debug.Log("ObjectUpdate: got my avatar (normal)");
                        sLParcelInfo.setAgentAvatar((SLObjectAvatarInfo) sLObjectInfo);
                        SLModules sLModules = this.modules;
                        if (sLModules != null && (avatarAppearance = sLModules.getAvatarAppearance()) != null) {
                            avatarAppearance.OnMyAvatarCreated((SLObjectAvatarInfo) sLObjectInfo);
                        }
                        z = true;
                    }
                }
                if ((sLObjectInfo instanceof SLObjectAvatarInfo) && ((SLObjectAvatarInfo) sLObjectInfo).getIsMyAvatarField()) {
                    processMyAvatarUpdate((SLObjectAvatarInfo) sLObjectInfo);
                } else if (sLObjectInfo.isMyAttachment()) {
                    processMyAttachmentUpdate(sLObjectInfo);
                } else {
                    refreshAgentAnchorIfAncestor(sLObjectInfo);
                }
                noteRenderMaterialRecoveryCandidate(sLObjectInfo, true);
            }
          } } catch (Throwable t) { Debug.Warning(t); }
        }
        flushRenderMaterialRecovery();
        if (z && (userManager = this.userManager) != null && (objectsManager = userManager.getObjectsManager()) != null && (subscriptionPoolMyAvatarState = objectsManager.myAvatarState()) != null) {
            subscriptionPoolMyAvatarState.requestUpdate(SubscriptionSingleKey.Value);
        }
        if (z2) {
            ProcessObjectSelection();
            this.objectPropertiesRateLimiter.fire();
        }
    }

    private final void routeGLTFOverride(String method, List<byte[]> params) {
        LLSDNode node;
        for (byte[] param : params) {
            if (param != null) {
                if (!(param.length == 0)) {
                    try {
                        node = LLSDNode.INSTANCE.fromNotation(new String(param, Charsets.UTF_8));
                    } catch (Exception e) {
                        node = null;
                    }
                    if (node != null && (node instanceof LLSDMap) && node.keyExists("id") && node.keyExists("te")) {
                        Debug.Printf("GLTF: override message via method=%s", method);
                        GLTFMaterialStore.INSTANCE.applyOverrideLLSD(node, new Function1<UUID, GLTFMaterialStore.MaterialListener>() { // from class: com.lumiyaviewer.lumiya.slproto.SLAgentCircuit.routeGLTFOverride.1
                            @Override // kotlin.jvm.functions.Function1
                            public final GLTFMaterialStore.MaterialListener invoke(UUID objectUUID) {
                                Intrinsics.checkNotNullParameter(objectUUID, "objectUUID");
                                return SLAgentCircuit.this.getGridConn().parcelInfo.allObjectsNearby.get(objectUUID);
                            }
                        });
                    }
                }
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleGenericMessage(GenericMessage genericMessage) {
        Intrinsics.checkNotNullParameter(genericMessage, "genericMessage");
        byte[] it = genericMessage.MethodData_Field.Method;
        String str = it != null ? new String(it, Charsets.UTF_8) : null;
        Iterable $this$map$iv = genericMessage.ParamList_Fields;
        Collection destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
        for (Object item$iv$iv : $this$map$iv) {
            destination$iv$iv.add(((GenericMessage.ParamList) item$iv$iv).Parameter);
        }
        routeGLTFOverride(str, (List) destination$iv$iv);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleLargeGenericMessage(LargeGenericMessage largeGenericMessage) {
        Intrinsics.checkNotNullParameter(largeGenericMessage, "largeGenericMessage");
        byte[] it = largeGenericMessage.MethodData_Field.Method;
        String str = it != null ? new String(it, Charsets.UTF_8) : null;
        Iterable $this$map$iv = largeGenericMessage.ParamList_Fields;
        Collection destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
        for (Object item$iv$iv : $this$map$iv) {
            destination$iv$iv.add(((LargeGenericMessage.ParamList) item$iv$iv).Parameter);
        }
        routeGLTFOverride(str, (List) destination$iv$iv);
    }

    /* BUILD 9.108: cabinet PBR recovery. Nessa confirms
     * the cabinets are authored PBR, but no 128 block is
     * held for any cabinet prim; preservation (in
     * SLObjectInfo) stops a no-128 delivery clobbering a
     * held map, and this path re-asks the sim in full
     * via RequestMultipleObjects CacheMissType 0
     * (Firestorm requestObjectUpdate shape).
     * BUILD 9.113 (materials desk P3-P5): the background
     * sweep is DELETED. Two scans convicted every
     * background predicate built from legacy/shiny state
     * (scan _20: 322 sent, 0 landed; scan _21 narrowed
     * signature: 700 sent, 695 answered-no-128, 0
     * landed, breaker opened only after the burst) --
     * there is no wire evidence distinguishing authored
     * legacy from authored PBR with a missing block, and
     * Firestorm has no equivalent sweep. What remains:
     * (P4) the selection probe as the one targeted
     * instrument -- picked prim first, cap 32, terminal/
     * attempt state never blocks, 60 s cooldown the only
     * bound, re-pick refires; (P5) reply classification
     * for awaited IDs, full route only for
     * answered-no-128 (a compressed redelivery without
     * 128 stays awaiting; the full reply or the 30 s
     * timeout decides). BUILD 9.114: P5 as shipped made
     * every 9.113 probe read as unanswered (39/39
     * timeouts, zero replies either way) while the same
     * RequestMultipleObjects send had drawn replies in
     * the sweeps -- the sim answers a cache-miss request
     * on the compressed route, whose extra-params block
     * is the same wire shape Firestorm unpacks there
     * (llviewerobject processUpdateMessage compressed
     * branch), and no full-route reply follows. A
     * compressed no-128 delivery is therefore an answer,
     * settled after a short grace so a full/128 reply
     * racing behind it still wins; only a probe with no
     * delivery at all times out. The request shape
     * itself was already Firestorm parity
     * (LLViewerObject::requestObjectUpdate /
     * LLViewerRegion::requestCacheMisses: AgentID,
     * SessionID, CacheMissType 0, local ID, reliable;
     * Firestorm has no extra-params/render-material
     * request message -- 128 arrives unsolicited in
     * ObjectUpdate/ObjectUpdateCompressed ExtraParams
     * or as an ObjectExtraParams push, and
     * RequestObjectPropertiesFamily carries no extra
     * params). 9.114 adds the one Firestorm selection
     * element Phoenix lacked: a single-prim ObjectSelect
     * for the picked prim (LLSelectMgr::selectObject
     * shape), sent with the probe. Counters/summary
     * fields are kept
     * so scans stay comparable: background candidates/
     * queued/suppressed now stay 0. Whether the sim
     * serialises 128 for a cabinet prim is still NOT
     * claimed -- selectionSent/selectionReplies128/
     * selectionRepliesNo128 on a cabinet pick decide. */
    static final long PBR_RECOVERY_COOLDOWN_MS = 60000L;
    /* Selection probe cap: picked prim first, then tree
     * order (P4). */
    public static final int PBR_SELECTION_MAX_PRIMS = 32;
    static final long PBR_RECOVERY_REPLY_TIMEOUT_MS =
            30000L;
    public static final int PBR_BREAKER_THRESHOLD = 128;
    public static final long PBR_SELECTION_PROBE_COOLDOWN_MS =
            60000L;
    /* State codes. QUEUED/ANSWERED_NO128 are no longer
     * produced (background queue deleted, answered-no-128
     * is terminal); kept so state names stay stable. */
    static final int PBR_STATE_QUEUED = 0;
    static final int PBR_STATE_AWAITING = 1;
    static final int PBR_STATE_ANSWERED_NO128 = 2;
    static final int PBR_STATE_LANDED = 3;
    static final int PBR_STATE_TERMINAL = 4;

    /* Pure reply classification for the rig (P5): a
     * delivery carrying block 128 lands on either route;
     * a compressed delivery without 128 stays AWAITING
     * (it may be an unrelated redelivery ahead of the
     * full reply, and must not consume the selection
     * probe's verdict); a full delivery without 128 is
     * authoritative answered-no-128, terminal at once. */
    public static int pbrRecoveryStateAfterReply(
            boolean replyHas128, boolean fullRoute) {
        if (replyHas128) return PBR_STATE_LANDED;
        return fullRoute ? PBR_STATE_TERMINAL
                : PBR_STATE_AWAITING;
    }

    /* BUILD 9.114: compressed-reply grace. A compressed
     * delivery without 128 settles the probe as
     * answered-no-128 once this long has passed with no
     * full/128 reply -- long enough for a racing full
     * reply to land, short enough that the scan reads
     * answered instead of timing out at 30 s. */
    public static final long PBR_COMPRESSED_REPLY_GRACE_MS =
            4000L;
    public static boolean pbrCompressedReplySettles(
            long compressedReplyAtMs, long nowMs) {
        return compressedReplyAtMs > 0L
                && nowMs - compressedReplyAtMs
                        >= PBR_COMPRESSED_REPLY_GRACE_MS;
    }

    public static boolean pbrBreakerShouldOpen(
            int answeredSinceLanded) {
        return answeredSinceLanded
                >= PBR_BREAKER_THRESHOLD;
    }

    /* Selection probe gate (P4): the 60 s cooldown is
     * the only bound -- breaker state, terminal state
     * and attempt count never block a pick. */
    public static boolean pbrSelectionProbeAllowed(
            long lastProbeMs, long nowMs) {
        return lastProbeMs <= 0L
                || nowMs - lastProbeMs
                        >= PBR_SELECTION_PROBE_COOLDOWN_MS;
    }

    /* Selection state gate (P4): terminal/attempt-
     * exhausted prims are re-asked; only a prim already
     * awaiting its reply or already landed is skipped.
     * state < 0 means untracked. */
    public static boolean pbrSelectionStateAllows(int state) {
        return state != PBR_STATE_AWAITING
                && state != PBR_STATE_LANDED;
    }

    /* Picked prim first, then tree order, duplicates
     * removed (P4: a large linkset's cabinet prim must
     * not fall past the cap behind its siblings). */
    public static <T> java.util.List<T> pbrPickedFirst(
            T picked, java.util.List<T> tree) {
        java.util.List<T> ordered =
                new java.util.ArrayList<>();
        if (picked != null) {
            ordered.add(picked);
        }
        if (tree != null) {
            for (T item : tree) {
                if (item != null && item != picked
                        && !ordered.contains(item)) {
                    ordered.add(item);
                }
            }
        }
        return ordered;
    }

    private void onPbrLanded() {
        this.pbrAnsweredSinceLanded.set(0);
        this.pbrBreakerOpen = false;
    }

    private void onPbrAnsweredNo128() {
        int answered = this.pbrAnsweredSinceLanded
                .incrementAndGet();
        if (pbrBreakerShouldOpen(answered)) {
            this.pbrBreakerOpen = true;
        }
    }

    /* Circuit install / region change: fresh breaker,
     * tracked state and counters. */
    private void resetPbrRecovery() {
        this.pbrRecoveryAttempts.clear();
        this.pbrRecoverySentAt.clear();
        this.pbrRecoveryState.clear();
        this.pbrRecoveryRetryAt.clear();
        this.pbrRecoveryCandidates.set(0L);
        this.pbrRecoverySentIDs.set(0L);
        this.pbrRecoverySentMessages.set(0L);
        this.pbrRecoveryReplies128.set(0L);
        this.pbrRecoveryRepliesNo128.set(0L);
        this.pbrRecoveryNoReplyTimeouts.set(0L);
        this.pbrRecoverySelectionRequests.set(0L);
        this.pbrSelectionSent.set(0L);
        this.pbrSelectionReplies128.set(0L);
        this.pbrSelectionRepliesNo128.set(0L);
        this.pbrSelectionAwaiting.clear();
        this.pbrCompressedReplyAt.clear();
        this.pbrSelectionCompressedReplies.set(0L);
        this.pbrSelectionObjectSelects.set(0L);
        this.pbrAnsweredSinceLanded.set(0);
        this.pbrSuppressedByBreaker.set(0L);
        this.pbrSuppressedQueueCap.set(0L);
        this.pbrPrunedTerminal.set(0L);
        this.pbrBreakerOpen = false;
        this.pbrLastSelectionProbeMs = 0L;
        /* BUILD 9.115: new circuit/region -- the old
         * sim-side selection is gone with it; forget
         * locally without sending. */
        this.simSelectedLocalIDs.clear();
        this.heldSelection9186.clear();
        com.lumiyaviewer.lumiya.render.Perf9186
                .heldNow9186 = 0;
        this.pickedLocalID = 0;
        this.objectDeselects.set(0L);
    }

    /* BUILD 9.115: RegionHandshakeReply flags,
     * Firestorm llviewerregion.cpp parity.
     * 0x4 REGION_HANDSHAKE_SUPPORTS_SELF_APPEARANCE:
     * Phoenix runs its own appearance/bake pipeline
     * (AgentSetAppearance), so this is truthful.
     * 0x2: object cache empty -- Phoenix has NO VO
     * cache at all, so the cache is always empty and
     * the sim need not send cache probes; truthful.
     * 0x1 (VOCache culling / send all cacheable) is
     * deliberately NOT set: Firestorm sets it only
     * when RequestFullRegionCache && ObjectCacheEnabled,
     * neither of which Phoenix has -- setting it would
     * claim a cache/culling behaviour we do not have. */
    public static int regionHandshakeFlags() {
        return 0x4 | 0x2;
    }

    /* BUILD 9.115: send ObjectDeselect for the given
     * localIDs that are still sim-selected (chunked,
     * reliable, AgentID/SessionID -- LLSelectMgr
     * deselect shape). IDs not in the set are skipped,
     * so callers may pass answered/expired lists
     * unfiltered. Returns how many were deselected. */
    private int sendObjectDeselect(
            java.util.Collection<Integer> localIDs) {
        return sendObjectDeselect9186(localIDs, false);
    }

    /* BUILD 9.186: force=true is only the hold
     * release itself; every other caller is
     * blocked from deselecting a held edit prim
     * (counted, so the scan proves the churn
     * existed and was stopped). */
    private int sendObjectDeselect9186(
            java.util.Collection<Integer> localIDs,
            boolean force) {
        java.util.List<Integer> todo =
                new java.util.ArrayList<>();
        for (Integer id : localIDs) {
            if (id == null || id.intValue() == 0) {
                continue;
            }
            if (!force
                    && this.heldSelection9186
                            .contains(id)) {
                com.lumiyaviewer.lumiya.render
                        .Perf9186
                        .deselectBlocked9186++;
                com.lumiyaviewer.lumiya.render
                        .Perf9187.ring9187(
                                "deselectBlocked",
                                id.intValue(), "");
                continue;
            }
            if (this.simSelectedLocalIDs.remove(id)) {
                todo.add(id);
            }
        }
        for (int from = 0; from < todo.size(); from += 32) {
            ObjectDeselect deselect = new ObjectDeselect();
            deselect.AgentData_Field.AgentID =
                    getCircuitInfo().agentID;
            deselect.AgentData_Field.SessionID =
                    getCircuitInfo().sessionID;
            int to = Math.min(from + 32, todo.size());
            for (int k = from; k < to; k++) {
                ObjectDeselect.ObjectData data =
                        new ObjectDeselect.ObjectData();
                data.ObjectLocalID =
                        todo.get(k).intValue();
                deselect.ObjectData_Fields.add(data);
            }
            deselect.setReliable(true);
            SendMessage(deselect);
            com.lumiyaviewer.lumiya.render.Perf9187
                    .deselectSends9187 += to - from;
            com.lumiyaviewer.lumiya.render.Perf9187
                    .ring9187("deselect",
                            todo.get(from).intValue(),
                            "count=" + (to - from)
                            + " force=" + force);
            this.objectDeselects.addAndGet(to - from);
        }
        return todo.size();
    }

    /* BUILD 9.115: end transient (name-batch) selects,
     * never the user's held pick. */
    private void deselectTransient(
            java.util.Collection<Integer> localIDs) {
        java.util.List<Integer> filtered =
                new java.util.ArrayList<>();
        for (Integer id : localIDs) {
            if (id != null
                    && id.intValue() != this.pickedLocalID) {
                filtered.add(id);
            }
        }
        if (!filtered.isEmpty()) {
            sendObjectDeselect(filtered);
        }
    }

    /* BUILD 9.115: the user's pick changed (0 = cleared
     * / avatar). Firestorm deselects the previous
     * selection when a new one replaces it or it is
     * cleared (LLSelectMgr::deselectAll /
     * deselectObjectOnly); Phoenix held every probed
     * pick sim-selected forever. Idempotent: repeat
     * calls with the same ID (per-frame callers) are
     * no-ops. Selecting the new pick stays with the
     * existing name/probe paths. */
    public final void noteUserPickedLocalID(int localID) {
        int previous = this.pickedLocalID;
        if (previous == localID) {
            return;
        }
        this.pickedLocalID = localID;
        if (previous != 0) {
            sendObjectDeselect(java.util.Collections
                    .singletonList(
                            Integer.valueOf(previous)));
        }
    }

    /* BUILD 9.186: hold these prims sim-selected
     * (edit linkset). Idempotent. */
    public final void holdSelection9186(
            java.util.Collection<Integer> localIDs) {
        try {
            if (localIDs == null) {
                return;
            }
            for (Integer id : localIDs) {
                if (id != null && id.intValue() != 0
                        && this.heldSelection9186
                                .add(id)) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9186.holds9186++;
                }
            }
            com.lumiyaviewer.lumiya.render.Perf9186
                    .heldNow9186 =
                    this.heldSelection9186.size();
        } catch (Throwable ignored) {
        }
    }

    /* BUILD 9.186: release the hold and deselect
     * (Done + re-send window elapsed, Firestorm
     * selection-clear shape). */
    public final void releaseSelectionHold9186(
            java.util.Collection<Integer> localIDs) {
        try {
            if (localIDs == null) {
                return;
            }
            java.util.List<Integer> todo =
                    new java.util.ArrayList<>();
            for (Integer id : localIDs) {
                if (id != null
                        && this.heldSelection9186
                                .remove(id)) {
                    todo.add(id);
                }
            }
            com.lumiyaviewer.lumiya.render.Perf9186
                    .heldNow9186 =
                    this.heldSelection9186.size();
            if (!todo.isEmpty()) {
                sendObjectDeselect9186(todo, true);
            }
        } catch (Throwable ignored) {
        }
    }

    /* BUILD 9.158 rezzed-object edit controls:
     * begin editing the linkset root -- send the
     * Firestorm-shaped single-prim ObjectSelect so the
     * sim holds the selection the edit messages act
     * on, and record it as the held pick (Done clears
     * it through the normal deselect path). */
    public final void beginObjectEdit9158(int localID) {
        if (localID == 0) {
            return;
        }
        /* BUILD 9.201: @edit=n / @editworld=n /
         * @editobj enforced at edit start. */
        try {
            if (this.modules != null && !this.modules
                    .getRlvController()
                    .canEdit9201(null, false)) {
                return;
            }
        } catch (Exception ignored) {
        }
        /* BUILD 9.201: @edit=n / @editworld=n /
         * @editobj enforced at edit start. */
        try {
            if (this.modules != null && !this.modules
                    .getRlvController()
                    .canEdit9201(null, false)) {
                return;
            }
        } catch (Exception ignored) {
        }
        noteUserPickedLocalID(localID);
        ObjectSelect select = new ObjectSelect();
        select.AgentData_Field.AgentID =
                getCircuitInfo().agentID;
        select.AgentData_Field.SessionID =
                getCircuitInfo().sessionID;
        ObjectSelect.ObjectData data =
                new ObjectSelect.ObjectData();
        data.ObjectLocalID = localID;
        select.ObjectData_Fields.add(data);
        select.setReliable(true);
        SendMessage(select);
        this.simSelectedLocalIDs.add(
                Integer.valueOf(localID));
        /* BUILD 9.186: hold from Edit open, like
         * Firestorm's selection session. */
        holdSelection9186(java.util.Collections
                .singletonList(
                        Integer.valueOf(localID)));
    }

    /* BUILD 9.159: one edit send, Firestorm shape.
     * LLSelectMgr::sendMultipleUpdate packs ONE
     * MultipleObjectUpdate: AgentData, then per
     * object ObjectLocalID + Type + Data (position
     * LLVector3 then rotation quaternion xyz, both
     * little-endian floats, in that order -- "You
     * MUST pack the data in this order"). Type
     * carries UPD_LINKED_SETS so the root move
     * applies to the whole linkset. This replaces
     * 9.158's separate legacy ObjectPosition /
     * ObjectRotation messages streamed per hold
     * repeat, which disconnected Nessa; the activity
     * now coalesces steps and calls this on release
     * / Done (reliable) and at most twice a second
     * during a long hold (unreliable). The sim
     * confirms with ObjectUpdate; permission failures
     * simply do not move the object sim-side and the
     * next update snaps the local prediction back. */
    public final void sendObjectEdit9158(int localID,
            com.lumiyaviewer.lumiya.slproto.types
                    .LLVector3 position,
            com.lumiyaviewer.lumiya.slproto.types
                    .LLQuaternion rotation,
            boolean reliable) {
        if (localID == 0 || position == null
                || rotation == null
                || !Float.isFinite(position.getX())
                || !Float.isFinite(position.getY())
                || !Float.isFinite(position.getZ())
                || !Float.isFinite(rotation.getX())
                || !Float.isFinite(rotation.getY())
                || !Float.isFinite(rotation.getZ())) {
            return;
        }
        /* BUILD 9.165 flip fix: pack the canonical
         * w >= 0 xyz (Firestorm packToVector3). Raw
         * xyz with w < 0 rebuilt sim-side as a
         * different, flipped orientation. */
        float[] packed9165 = new float[3];
        if (com.lumiyaviewer.lumiya.render
                .ObjectEdit9158.packRotation9165(
                        rotation.getX(),
                        rotation.getY(),
                        rotation.getZ(),
                        rotation.getW(),
                        packed9165)) {
            com.lumiyaviewer.lumiya.render
                    .ObjectEdit9158
                    .canonicalised9165++;
        }
        java.nio.ByteBuffer data =
                java.nio.ByteBuffer.allocate(24);
        data.order(java.nio.ByteOrder.LITTLE_ENDIAN);
        data.putFloat(position.getX());
        data.putFloat(position.getY());
        data.putFloat(position.getZ());
        data.putFloat(packed9165[0]);
        data.putFloat(packed9165[1]);
        data.putFloat(packed9165[2]);
        MultipleObjectUpdate msg =
                new MultipleObjectUpdate();
        msg.AgentData_Field.AgentID =
                getCircuitInfo().agentID;
        msg.AgentData_Field.SessionID =
                getCircuitInfo().sessionID;
        MultipleObjectUpdate.ObjectData objectData =
                new MultipleObjectUpdate.ObjectData();
        objectData.ObjectLocalID = localID;
        objectData.Type = com.lumiyaviewer.lumiya
                .render.ObjectEdit9158.UPD_TYPE9159;
        objectData.Data = data.array();
        msg.ObjectData_Fields.add(objectData);
        msg.setReliable(reliable);
        SendMessage(msg);
        com.lumiyaviewer.lumiya.render.ObjectEdit9158
                .sends9159++;
    }

    /* BUILD 9.188 Size send, Firestorm shape:
     * LLPanelObject::sendScale sends
     * sendMultipleUpdate(UPD_SCALE |
     * UPD_POSITION); LLSelectMgr adds
     * UPD_LINKED_SETS when not editing linked
     * parts, so this root send stretches the
     * whole linkset. Data order is position
     * then scale (packMultipleUpdate order,
     * rotation absent). Coalesced by the
     * activity exactly like move: local
     * prediction per step, at most one
     * unreliable send per hold interval, one
     * reliable flush on release/Done. */
    public final void sendObjectSize9188(int localID,
            com.lumiyaviewer.lumiya.slproto.types
                    .LLVector3 position,
            com.lumiyaviewer.lumiya.slproto.types
                    .LLVector3 scale,
            boolean reliable) {
        if (localID == 0 || position == null
                || scale == null
                || !Float.isFinite(position.getX())
                || !Float.isFinite(position.getY())
                || !Float.isFinite(position.getZ())) {
            return;
        }
        MultipleObjectUpdate msg =
                new MultipleObjectUpdate();
        msg.AgentData_Field.AgentID =
                getCircuitInfo().agentID;
        msg.AgentData_Field.SessionID =
                getCircuitInfo().sessionID;
        MultipleObjectUpdate.ObjectData objectData =
                new MultipleObjectUpdate.ObjectData();
        objectData.ObjectLocalID = localID;
        objectData.Type = com.lumiyaviewer.lumiya
                .render.Perf9188.UPD_TYPE_SIZE9188;
        objectData.Data = com.lumiyaviewer.lumiya
                .render.Perf9188.packSizeData9188(
                        position.getX(),
                        position.getY(),
                        position.getZ(),
                        scale.getX(), scale.getY(),
                        scale.getZ());
        msg.ObjectData_Fields.add(objectData);
        msg.setReliable(reliable);
        SendMessage(msg);
        com.lumiyaviewer.lumiya.render.Perf9188
                .sizeSends9188++;
    }

    /* Dev-scan seams (read-only). */
    public final int simSelectedCount() {
        return this.simSelectedLocalIDs.size();
    }

    public final long objectDeselectCount() {
        return this.objectDeselects.get();
    }

    public static String pbrRecoveryStateName(int state) {
        switch (state) {
            case PBR_STATE_QUEUED: return "queued";
            case PBR_STATE_AWAITING: return "awaiting-reply";
            case PBR_STATE_ANSWERED_NO128:
                return "answered-no-128";
            case PBR_STATE_LANDED: return "landed";
            case PBR_STATE_TERMINAL:
                return "answered-no-128-terminal";
            default: return "none";
        }
    }

    /* Dev-scan seam (read-only). */
    public final String pbrRecoverySummary() {
        /* BUILD 9.113: queued is always 0 (background
         * queue deleted); field kept for scan shape. */
        return "pbrRecovery candidates="
                + this.pbrRecoveryCandidates.get()
                + " queued=0"
                + " sentIDs=" + this.pbrRecoverySentIDs.get()
                + " sentMessages="
                + this.pbrRecoverySentMessages.get()
                + " replies128="
                + this.pbrRecoveryReplies128.get()
                + " repliesNo128="
                + this.pbrRecoveryRepliesNo128.get()
                + " noReplyTimeouts="
                + this.pbrRecoveryNoReplyTimeouts.get()
                + " selectionRequests="
                + this.pbrRecoverySelectionRequests.get()
                + " selectionSent="
                + this.pbrSelectionSent.get()
                + " selectionReplies128="
                + this.pbrSelectionReplies128.get()
                + " selectionRepliesNo128="
                + this.pbrSelectionRepliesNo128.get()
                + " selectionCompressedReplies="
                + this.pbrSelectionCompressedReplies.get()
                + " selectionObjectSelects="
                + this.pbrSelectionObjectSelects.get()
                + " tracked=" + this.pbrRecoveryState.size()
                + " breakerOpen=" + this.pbrBreakerOpen
                + " answeredSinceLanded="
                + this.pbrAnsweredSinceLanded.get()
                + " suppressedByBreaker="
                + this.pbrSuppressedByBreaker.get()
                + " suppressedQueueCap="
                + this.pbrSuppressedQueueCap.get()
                + " prunedTerminal="
                + this.pbrPrunedTerminal.get()
                + " simSelected="
                + this.simSelectedLocalIDs.size()
                + " objectDeselects="
                + this.objectDeselects.get()
                + " pickedLocalID=" + this.pickedLocalID;
    }

    public final String pbrRecoveryStateFor(int localID) {
        Integer state = this.pbrRecoveryState.get(localID);
        Integer attempts =
                this.pbrRecoveryAttempts.get(localID);
        Long sentAt = this.pbrRecoverySentAt.get(localID);
        Long retryAt = this.pbrRecoveryRetryAt.get(localID);
        return "pbrRecovery attempts="
                + (attempts == null ? 0 : attempts.intValue())
                + " sentAt=" + (sentAt == null ? 0L
                        : sentAt.longValue())
                + " state=" + (state == null ? "none"
                        : pbrRecoveryStateName(
                                state.intValue()))
                + " retryAt=" + (retryAt == null ? 0L
                        : retryAt.longValue());
    }

    private void ensurePbrRecoveryTimer() {
        if (this.pbrRecoveryTimer != null) return;
        synchronized (this) {
            if (this.pbrRecoveryTimer != null) return;
            java.util.concurrent.ScheduledExecutorService t =
                    java.util.concurrent.Executors
                            .newSingleThreadScheduledExecutor(
                                    r -> {
                        Thread th = new Thread(r,
                                "pbr-recovery");
                        th.setDaemon(true);
                        return th;
                    });
            this.pbrRecoveryTimer = t;
            t.scheduleAtFixedRate(new Runnable() {
                @Override public void run() {
                    try {
                        pbrRecoveryTimerTick();
                    } catch (Throwable ignored) {
                    }
                }
            }, 5L, 5L, java.util.concurrent.TimeUnit.SECONDS);
        }
    }

    /* Timer (P3: no background drain any more): settle
     * awaited probes past the reply timeout and prune
     * settled tracked state past the cooldown, so a
     * re-pick after the cooldown re-derives candidates
     * from the linkset. Iterates the ConcurrentHashMap
     * directly (weakly consistent). */
    private void pbrRecoveryTimerTick() {
        long now = System.currentTimeMillis();
        for (Map.Entry<Integer, Integer> e
                : this.pbrRecoveryState.entrySet()) {
            int localID = e.getKey().intValue();
            int state = e.getValue().intValue();
            if (state == PBR_STATE_LANDED
                    || state == PBR_STATE_TERMINAL) {
                Long sentAt =
                        this.pbrRecoverySentAt.get(localID);
                if (sentAt != null
                        && now - sentAt.longValue()
                                > PBR_RECOVERY_COOLDOWN_MS) {
                    this.pbrRecoveryState.remove(localID);
                    this.pbrRecoveryAttempts.remove(localID);
                    this.pbrRecoverySentAt.remove(localID);
                    this.pbrRecoveryRetryAt.remove(localID);
                    this.pbrSelectionAwaiting.remove(
                            Integer.valueOf(localID));
                    this.pbrCompressedReplyAt.remove(localID);
                    this.pbrPrunedTerminal.incrementAndGet();
                }
            } else if (state == PBR_STATE_ANSWERED_NO128) {
                /* Legacy state, no longer produced;
                 * settle any straggler. */
                this.pbrRecoveryState.put(localID,
                        PBR_STATE_TERMINAL);
            } else if (state == PBR_STATE_AWAITING) {
                Long sentAt =
                        this.pbrRecoverySentAt.get(localID);
                Long compressedAt =
                        this.pbrCompressedReplyAt.get(localID);
                if (compressedAt != null
                        && pbrCompressedReplySettles(
                                compressedAt.longValue(),
                                now)) {
                    /* BUILD 9.114: the sim answered on
                     * the compressed route without 128
                     * and no full/128 reply followed
                     * inside the grace -- that is an
                     * answered-no-128 verdict, not a
                     * no-reply timeout. */
                    this.pbrCompressedReplyAt.remove(localID);
                    this.pbrRecoveryState.put(localID,
                            PBR_STATE_TERMINAL);
                    if (this.pbrSelectionAwaiting.remove(
                            Integer.valueOf(localID))) {
                        this.pbrSelectionRepliesNo128
                                .incrementAndGet();
                    }
                    this.pbrRecoveryRepliesNo128
                            .incrementAndGet();
                    onPbrAnsweredNo128();
                } else if (sentAt != null
                        && compressedAt == null
                        && now - sentAt.longValue()
                        >= PBR_RECOVERY_REPLY_TIMEOUT_MS) {
                    /* P5: no full reply inside the window
                     * decides as timeout-terminal. No
                     * background retry queue to re-ask
                     * through; a re-pick after the probe
                     * cooldown is the retry. */
                    this.pbrRecoveryNoReplyTimeouts
                            .incrementAndGet();
                    this.pbrRecoveryState.put(localID,
                            PBR_STATE_TERMINAL);
                    this.pbrSelectionAwaiting.remove(
                            Integer.valueOf(localID));
                    this.pbrCompressedReplyAt.remove(localID);
                }
            }
        }
    }

    /* Reply classification only (P3/P5): background
     * admission is deleted, so a delivery for a prim
     * that is not awaiting a selection-probe reply
     * notes nothing -- no predicate call, no queueing,
     * no candidate/suppressed counting. fullRoute is
     * the delivery route: full ObjectUpdate vs
     * ObjectUpdateCompressed. */
    private void noteRenderMaterialRecoveryCandidate(
            SLObjectInfo info, boolean fullRoute) {
        try {
            if (info == null || info.isAvatar()) return;
            int localID = info.getLocalID();
            if (localID == 0) return;
            Integer state = this.pbrRecoveryState.get(localID);
            if (state == null
                    || state.intValue() != PBR_STATE_AWAITING) {
                return;
            }
            boolean has128 = SLObjectInfo.censusHas128(
                    info.lastExtraParamsCensus);
            int next = pbrRecoveryStateAfterReply(
                    has128, fullRoute);
            if (next == PBR_STATE_AWAITING) {
                /* Compressed delivery without 128: stay
                 * awaiting through the grace (a full/128
                 * reply racing behind it still wins), but
                 * record the first such reply -- BUILD
                 * 9.114, the timer settles it as
                 * answered-no-128 after the grace instead
                 * of letting it read as a 30 s no-reply
                 * timeout. Counted once per awaited ID. */
                if (this.pbrCompressedReplyAt.putIfAbsent(
                        Integer.valueOf(localID),
                        Long.valueOf(
                                System.currentTimeMillis()))
                        == null) {
                    this.pbrSelectionCompressedReplies
                            .incrementAndGet();
                }
                return;
            }
            this.pbrCompressedReplyAt.remove(localID);
            this.pbrRecoveryState.put(localID, next);
            this.pbrRecoveryRetryAt.remove(localID);
            boolean selectionReply =
                    this.pbrSelectionAwaiting.remove(
                            Integer.valueOf(localID));
            if (has128) {
                this.pbrRecoveryReplies128
                        .incrementAndGet();
                if (selectionReply) {
                    this.pbrSelectionReplies128
                            .incrementAndGet();
                }
                onPbrLanded();
                return;
            }
            if (selectionReply) {
                this.pbrSelectionRepliesNo128
                        .incrementAndGet();
            }
            this.pbrRecoveryRepliesNo128
                    .incrementAndGet();
            onPbrAnsweredNo128();
        } catch (Throwable t) {
            Debug.Warning(t);
        }
    }

    /* Selection-triggered single-linkset request (P4):
     * the picked prim first, then tree order, cap 32,
     * one small message bypassing any queue (there is
     * none -- background sweep deleted, P3). Terminal/
     * attempt-exhausted prims are re-asked; the 60 s
     * cooldown is the only bound, so re-picking the
     * same cabinet after the cooldown refires the probe
     * (WorldViewRenderer no longer gates on pick
     * change). Predicate is map/census only, so a
     * pure-PBR prim with shiny 0 and no legacy ID is
     * probed. */
    public final void requestRenderMaterialRecoveryForSelection(
            SLObjectInfo root, SLObjectInfo picked) {
        try {
            if (root == null || root.isAvatar()) return;
            long now = System.currentTimeMillis();
            java.util.List<SLObjectInfo> tree =
                    new java.util.ArrayList<>();
            tree.add(root);
            try {
                java.util.Iterator<SLObjectInfo> it =
                        root.getTreeNode().iterator();
                while (it.hasNext() && tree.size() < 300) {
                    tree.add(it.next());
                }
            } catch (Throwable ignored) {
            }
            /* BUILD 9.114: a pick is fresh demand for the
             * linkset's held glTF materials -- clear any
             * terminal (status-exhausted) failure at once,
             * bounded per ID in the store, even when the
             * 128 probe below is cooldown-gated or has
             * nothing to ask (the green-tail case: 128
             * held, glTF fetch failed). Cap the ID list
             * so a huge linkset stays one small pass. */
            try {
                java.util.List<UUID> heldIDs =
                        new java.util.ArrayList<>();
                for (SLObjectInfo info
                        : pbrPickedFirst(picked, tree)) {
                    if (info == null || info.isAvatar()) {
                        continue;
                    }
                    for (UUID id
                            : info.heldRenderMaterialIDs()) {
                        if (heldIDs.size() >= 64) break;
                        if (id != null
                                && !heldIDs.contains(id)) {
                            heldIDs.add(id);
                        }
                    }
                    if (heldIDs.size() >= 64) break;
                }
                if (!heldIDs.isEmpty()) {
                    com.lumiyaviewer.lumiya.slproto.prims
                            .GLTFMaterialStore.INSTANCE
                            .clearFailedBounded(heldIDs);
                }
            } catch (Throwable ignored) {
            }
            if (!pbrSelectionProbeAllowed(
                    this.pbrLastSelectionProbeMs, now)) {
                return;
            }
            java.util.List<Integer> ids =
                    new java.util.ArrayList<>();
            for (SLObjectInfo info
                    : pbrPickedFirst(picked, tree)) {
                if (ids.size() >= PBR_SELECTION_MAX_PRIMS) {
                    break;
                }
                if (info == null || info.isAvatar()) continue;
                int localID = info.getLocalID();
                if (localID == 0
                        || ids.contains(
                                Integer.valueOf(localID))) {
                    continue;
                }
                Integer state =
                        this.pbrRecoveryState.get(localID);
                if (!pbrSelectionStateAllows(state == null
                        ? -1 : state.intValue())) {
                    continue;
                }
                if (!info
                        .needsRenderMaterialRecoveryForSelection()) {
                    continue;
                }
                ids.add(localID);
            }
            if (!ids.isEmpty()) {
                this.pbrRecoverySelectionRequests
                        .incrementAndGet();
                this.pbrLastSelectionProbeMs = now;
                /* BUILD 9.114 Firestorm selection parity:
                 * LLSelectMgr::selectObject sends a
                 * single-prim ObjectSelect (AgentID,
                 * SessionID, ObjectLocalID, reliable) for
                 * the picked prim; Phoenix's pick sent
                 * none (its ObjectSelect traffic is the
                 * name queue only). Sent with the probe,
                 * bounded by the same 60 s cooldown, so
                 * the sim sees the same selection shape
                 * Firestorm presents. The cache-miss
                 * batch below is unchanged -- it already
                 * matched requestObjectUpdate. */
                if (picked != null && !picked.isAvatar()
                        && picked.getLocalID() != 0) {
                    ObjectSelect select = new ObjectSelect();
                    select.AgentData_Field.AgentID =
                            getCircuitInfo().agentID;
                    select.AgentData_Field.SessionID =
                            getCircuitInfo().sessionID;
                    ObjectSelect.ObjectData selectData =
                            new ObjectSelect.ObjectData();
                    selectData.ObjectLocalID =
                            picked.getLocalID();
                    select.ObjectData_Fields.add(selectData);
                    select.setReliable(true);
                    SendMessage(select);
                    this.simSelectedLocalIDs.add(
                            Integer.valueOf(
                                    picked.getLocalID()));
                    this.pbrSelectionObjectSelects
                            .incrementAndGet();
                }
                sendPbrRecoveryBatch(ids, true);
                ensurePbrRecoveryTimer();
            }
        } catch (Throwable t) {
            Debug.Warning(t);
        }
    }

    private void sendPbrRecoveryBatch(
            java.util.List<Integer> batch,
            boolean fromSelection) {
        if (batch == null || batch.isEmpty()) return;
        long now = System.currentTimeMillis();
        RequestMultipleObjects request =
                new RequestMultipleObjects();
        request.AgentData_Field.AgentID =
                getCircuitInfo().agentID;
        request.AgentData_Field.SessionID =
                getCircuitInfo().sessionID;
        for (Integer idBox : batch) {
            int localID = idBox.intValue();
            RequestMultipleObjects.ObjectData data =
                    new RequestMultipleObjects.ObjectData();
            data.CacheMissType = 0;
            data.ID = localID;
            request.ObjectData_Fields.add(data);
            Integer attempts =
                    this.pbrRecoveryAttempts.get(localID);
            this.pbrRecoveryAttempts.put(localID,
                    Integer.valueOf(attempts == null
                            ? 1 : attempts.intValue() + 1));
            this.pbrRecoverySentAt.put(localID,
                    Long.valueOf(now));
            this.pbrRecoveryState.put(localID,
                    PBR_STATE_AWAITING);
            this.pbrRecoveryRetryAt.remove(localID);
            this.pbrCompressedReplyAt.remove(localID);
        }
        /* Attribution before the send: a fast reply on
         * the circuit thread must not race the add. */
        if (fromSelection) {
            this.pbrSelectionAwaiting.addAll(batch);
        }
        request.setReliable(true);
        SendMessage(request);
        if (fromSelection) {
            this.pbrSelectionSent.addAndGet(batch.size());
        }
        this.pbrRecoverySentIDs.addAndGet(batch.size());
        this.pbrRecoverySentMessages.incrementAndGet();
        Debug.Log("PBR recovery: re-requested "
                + batch.size()
                + " prims missing 128 block");
    }

    private void flushRenderMaterialRecovery() {
        /* BUILD 9.113 (P3): no-op. The background queue
         * and its drain are deleted (zero-yield sweep);
         * the selection probe sends directly and the
         * timer only settles/prunes awaited probes. Call
         * sites after full/compressed batches are kept
         * so the deletion stays a one-method revert if a
         * background path is ever reinstated -- which
         * would need an in-flight window (<=32 awaiting)
         * so a breaker can act before the burst. */
    }

    /* BUILD 9.95: live light-prim changes arrive as
     * ObjectExtraParams PARAMS_LIGHT (32). BUILD 9.98:
     * PARAMS_EXTENDED_MESH (112, 0x70) also routes -- the
     * animated flag delivered only on this route was dropped,
     * so the linkset never classified animated. Other param
     * types keep the historical no-op. Guarded: a bad
     * block must never take the circuit down. */
    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleObjectExtraParams(com.lumiyaviewer.lumiya.slproto.messages.ObjectExtraParams objectExtraParams) {
        try {
            for (com.lumiyaviewer.lumiya.slproto.messages.ObjectExtraParams.ObjectData data
                    : objectExtraParams.ObjectData_Fields) {
                /* BUILD 9.103 (D8): PARAMS_RENDER_MATERIAL
                 * (128) also routes (completeness; see
                 * SLObjectInfo.applyRenderMaterialExtraParams). */
                if (data.ParamType != 32 && data.ParamType != 112
                        && data.ParamType != 128) {
                    continue;
                }
                SLObjectInfo info = getGridConn().parcelInfo
                        .getObjectInfo(data.ObjectLocalID);
                if (info != null) {
                    if (data.ParamType == 112) {
                        info.applyExtendedMeshExtraParams(data.ParamData, data.ParamInUse);
                    } else if (data.ParamType == 128) {
                        info.applyRenderMaterialExtraParams(data.ParamData, data.ParamInUse);
                        /* BUILD 9.109: a live 128 push for
                         * an awaited recovery ID lands it. */
                        Integer st = this.pbrRecoveryState
                                .get(data.ObjectLocalID);
                        if (st != null && st.intValue()
                                == PBR_STATE_AWAITING
                                && data.ParamInUse) {
                            this.pbrCompressedReplyAt.remove(
                                    data.ObjectLocalID);
                            this.pbrRecoveryState.put(
                                    data.ObjectLocalID,
                                    PBR_STATE_LANDED);
                            this.pbrRecoveryReplies128
                                    .incrementAndGet();
                            /* BUILD 9.113: attribute a
                             * live-push landing to the
                             * selection probe too, or the
                             * awaiting set leaks the ID. */
                            if (this.pbrSelectionAwaiting
                                    .remove(Integer.valueOf(
                                            data.ObjectLocalID))) {
                                this.pbrSelectionReplies128
                                        .incrementAndGet();
                            }
                            onPbrLanded();
                        }
                    } else {
                        info.applyLightExtraParams(data.ParamData, data.ParamInUse);
                    }
                }
            }
        } catch (Throwable t) {
            Debug.Warning(t);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleObjectUpdateCached(ObjectUpdateCached objectUpdateCached) {
        Intrinsics.checkNotNullParameter(objectUpdateCached, "objectUpdateCached");
        RequestMultipleObjects requestMultipleObjects = new RequestMultipleObjects();
        requestMultipleObjects.AgentData_Field.AgentID = getCircuitInfo().agentID;
        requestMultipleObjects.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        for (ObjectUpdateCached.ObjectData objectData : objectUpdateCached.ObjectData_Fields) {
            RequestMultipleObjects.ObjectData objectData2 = new RequestMultipleObjects.ObjectData();
            objectData2.CacheMissType = 0;
            objectData2.ID = objectData.ID;
            requestMultipleObjects.ObjectData_Fields.add(objectData2);
        }
        requestMultipleObjects.setReliable(true);
        SendMessage(requestMultipleObjects);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleObjectUpdateCompressed(ObjectUpdateCompressed objectUpdateCompressed) {
        UserManager userManager;
        ObjectsManager objectsManager;
        SubscriptionPool<SubscriptionSingleKey, MyAvatarState> subscriptionPoolMyAvatarState;
        Intrinsics.checkNotNullParameter(objectUpdateCompressed, "objectUpdateCompressed");
        SLParcelInfo sLParcelInfo = getGridConn().parcelInfo;
        boolean z2 = false;
        boolean z3 = false;
        for (ObjectUpdateCompressed.ObjectData objectData : objectUpdateCompressed.ObjectData_Fields) {
            // BUILD 9.97: parcel lock vs initSpatialIndex walk;
            // Throwable guard so one object cannot lose the rest.
            try { synchronized (sLParcelInfo) {
                Map<Integer, UUID> map = sLParcelInfo.uuidsNearby;
                SLObjectInfo.Companion companion = SLObjectInfo.INSTANCE;
                Intrinsics.checkNotNull(objectData);
                UUID uuid = map.get(Integer.valueOf(companion.getLocalID(objectData)));
                SLObjectInfo sLObjectInfo = uuid != null ? sLParcelInfo.allObjectsNearby.get(uuid) : null;
                boolean z = false;
                if (sLObjectInfo != null) {
                    int i = sLObjectInfo.getParentID();
                    sLObjectInfo.ApplyObjectUpdate(objectData);
                    sLParcelInfo.updateObjectParent$app_debug(i, sLObjectInfo);
                    z = sLObjectInfo.getParentID() != i;
                    z3 = true;
                } else {
                    sLObjectInfo = SLObjectInfo.INSTANCE.create(objectData);
                    if (sLParcelInfo.addObject$app_debug(sLObjectInfo)) {
                        z3 = true;
                    }
                }
                if ((sLObjectInfo instanceof SLObjectAvatarInfo) && ((SLObjectAvatarInfo) sLObjectInfo).getIsMyAvatarField()) {
                    if (z) {
                        z2 = true;
                    }
                    processMyAvatarUpdate((SLObjectAvatarInfo) sLObjectInfo);
                } else if (sLObjectInfo.isMyAttachment()) {
                    processMyAttachmentUpdate(sLObjectInfo);
                } else {
                    refreshAgentAnchorIfAncestor(sLObjectInfo);
                }
                noteRenderMaterialRecoveryCandidate(sLObjectInfo, false);
            } } catch (UnsupportedObjectTypeException e) {
            } catch (Throwable e2) {
                Debug.Warning(e2);
            }
        }
        flushRenderMaterialRecovery();
        if (z3) {
            ProcessObjectSelection();
            this.objectPropertiesRateLimiter.fire();
        }
        if (!z2 || (userManager = this.userManager) == null || (objectsManager = userManager.getObjectsManager()) == null || (subscriptionPoolMyAvatarState = objectsManager.myAvatarState()) == null) {
            return;
        }
        subscriptionPoolMyAvatarState.requestUpdate(SubscriptionSingleKey.Value);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleOfflineNotification(OfflineNotification offlineNotification) {
        ChatterList chatterList;
        FriendManager friendManager;
        Intrinsics.checkNotNullParameter(offlineNotification, "offlineNotification");
        ArrayList arrayList = new ArrayList(offlineNotification.AgentBlock_Fields.size());
        for (OfflineNotification.AgentBlock agentBlock : offlineNotification.AgentBlock_Fields) {
            UUID uuid = agentBlock.AgentID;
            Intrinsics.checkNotNull(uuid);
            arrayList.add(uuid);
        }
        UserManager userManager = this.userManager;
        if (userManager == null || (chatterList = userManager.getChatterList()) == null || (friendManager = chatterList.getFriendManager()) == null) {
            return;
        }
        announcePresenceTransitions(
                friendManager.setUsersOnline(arrayList, false), false);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleOnlineNotification(OnlineNotification onlineNotification) {
        ChatterList chatterList;
        FriendManager friendManager;
        Intrinsics.checkNotNullParameter(onlineNotification, "onlineNotification");
        ArrayList arrayList = new ArrayList(onlineNotification.AgentBlock_Fields.size());
        for (OnlineNotification.AgentBlock agentBlock : onlineNotification.AgentBlock_Fields) {
            UUID uuid = agentBlock.AgentID;
            Intrinsics.checkNotNull(uuid);
            arrayList.add(uuid);
        }
        UserManager userManager = this.userManager;
        if (userManager == null || (chatterList = userManager.getChatterList()) == null || (friendManager = chatterList.getFriendManager()) == null) {
            return;
        }
        announcePresenceTransitions(
                friendManager.setUsersOnline(arrayList, true), true);
    }

    /* BUILD 9.57: inbound ChangeUserRights (Low 321).
     * AgentID == me is the echo of my GrantUserRights;
     * otherwise it is a friend changing what they grant
     * me. Direction/online-bit handling lives in
     * FriendManager.applyChangeUserRights (Firestorm
     * processChange). Previously dropped to the default
     * handler, so rights only refreshed at next login. */
    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleChangeUserRights(ChangeUserRights changeUserRights) {
        ChatterList chatterList;
        FriendManager friendManager;
        Intrinsics.checkNotNullParameter(changeUserRights, "changeUserRights");
        UserManager userManager = this.userManager;
        if (userManager == null || (chatterList = userManager.getChatterList()) == null || (friendManager = chatterList.getFriendManager()) == null) {
            return;
        }
        for (ChangeUserRights.Rights rights : changeUserRights.Rights_Fields) {
            friendManager.applyChangeUserRights(
                    getCircuitInfo().agentID,
                    changeUserRights.AgentData_Field.AgentID,
                    rights.AgentRelated, rights.RelatedRights);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandlePayPriceReply(PayPriceReply payPriceReply) {
        Intrinsics.checkNotNullParameter(payPriceReply, "payPriceReply");
        UUID payObjectID = payPriceReply.ObjectData_Field.ObjectID;
        SLObjectInfo sLObjectInfo = payObjectID != null ? getGridConn().parcelInfo.allObjectsNearby.get(payObjectID) : null;
        if (sLObjectInfo != null) {
            int i = payPriceReply.ObjectData_Field.DefaultPayPrice;
            int[] iArr = new int[payPriceReply.ButtonData_Fields.size()];
            int length = iArr.length;
            for (int i2 = 0; i2 < length; i2++) {
                iArr[i2] = payPriceReply.ButtonData_Fields.get(i2).PayButton;
            }
            sLObjectInfo.setPayInfo(PayInfo.INSTANCE.create(i, iArr));
            if (this.userManager != null) {
                this.userManager.getObjectsManager().requestObjectProfileUpdate(sLObjectInfo.getLocalID());
            }
            this.eventBus.publish(new SLObjectPayInfoEvent(sLObjectInfo));
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleRegionHandshake(RegionHandshake regionHandshake) {
        Subscribable<UUID, UserName> userNames;
        Intrinsics.checkNotNullParameter(regionHandshake, "regionHandshake");
        if (this.authReply.isTemporary) {
            return;
        }
        RegionHandshakeReply regionHandshakeReply = new RegionHandshakeReply();
        regionHandshakeReply.AgentData_Field.AgentID = getCircuitInfo().agentID;
        regionHandshakeReply.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        regionHandshakeReply.RegionInfo_Field.Flags =
                regionHandshakeFlags();
        if (getGridConn().parcelInfo != null) {
            getGridConn().parcelInfo.terrainData.ApplyRegionInfo(regionHandshake.RegionInfo_Field);
        }
        SendMessage(regionHandshakeReply);
        SLMessage.Companion companion = SLMessage.INSTANCE;
        byte[] bArr = regionHandshake.RegionInfo_Field.SimName;
        Intrinsics.checkNotNull(bArr);
        this.regionName = companion.stringFromVariableOEM(bArr);
        if (regionHandshake.RegionInfo2_Field.RegionID != null) {
            this.regionID = regionHandshake.RegionInfo2_Field.RegionID;
        }
        this.isEstateManager = regionHandshake.RegionInfo_Field.IsEstateManager;
        UserManager userManager = this.userManager;
        this.agentNameSubscription = (userManager == null || (userNames = userManager.getUserNames()) == null) ? null : userNames.subscribe(getCircuitInfo().agentID, new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.SLAgentCircuit$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                SLAgentCircuit.HandleRegionHandshake$lambda$6(SLAgentCircuit.this, (UserName) obj);
            }
        });
        this.eventBus.publish(new SLRegionInfoChangedEvent());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void HandleRegionHandshake$lambda$6(SLAgentCircuit this$0, UserName userName) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(userName, "userName");
        this$0.agentUserName.set(userName);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleScriptDialog(ScriptDialog scriptDialog) {
        String[] strArr;
        Intrinsics.checkNotNullParameter(scriptDialog, "scriptDialog");
        String[] strArr2 = null;
        boolean z = false;
        int i = 0;
        if (scriptDialog.Buttons_Fields.size() > 0) {
            String[] strArr3 = new String[scriptDialog.Buttons_Fields.size()];
            int i2 = 0;
            for (ScriptDialog.Buttons buttons : scriptDialog.Buttons_Fields) {
                SLMessage.Companion companion = SLMessage.INSTANCE;
                byte[] bArr = buttons.ButtonLabel;
                Intrinsics.checkNotNull(bArr);
                strArr3[i2] = companion.stringFromVariableUTF(bArr);
                if (Intrinsics.areEqual(strArr3[i2], "!!llTextBox!!")) {
                    i = i2;
                    z = true;
                    break;
                }
                i2++;
            }
            strArr2 = strArr3;
        }
        if (z) {
            HandleChatEvent(this.localChatterID, new SLChatTextBoxDialog(scriptDialog, this.agentUUID, i), true);
            return;
        }
        ChatterID chatterID = this.localChatterID;
        UUID uuid = this.agentUUID;
        if (strArr2 != null) {
            strArr = strArr2;
        } else {
            strArr = new String[0];
        }
        HandleChatEvent(chatterID, new SLChatScriptDialog(scriptDialog, uuid, strArr), true);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleSimulatorViewerTimeMessage(SimulatorViewerTimeMessage simulatorViewerTimeMessage) {
        Intrinsics.checkNotNullParameter(simulatorViewerTimeMessage, "simulatorViewerTimeMessage");
        if (this.authReply.isTemporary || getGridConn().parcelInfo == null) {
            return;
        }
        float f = (simulatorViewerTimeMessage.TimeInfo_Field.SunPhase / 6.2831855f) + 0.25f;
        getGridConn().parcelInfo.setSunHour$app_debug(f - ((float) Math.floor(f)));
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleTeleportFailed(TeleportFailed teleportFailed) {
        Intrinsics.checkNotNullParameter(teleportFailed, "teleportFailed");
        StringBuilder sbAppend = new StringBuilder().append("TeleportFailed: reason = ");
        SLMessage.Companion companion = SLMessage.INSTANCE;
        byte[] bArr = teleportFailed.Info_Field.Reason;
        Intrinsics.checkNotNull(bArr);
        Debug.Log(sbAppend.append(companion.stringFromVariableOEM(bArr)).toString());
        this.teleportRequestSent = false;
        EventBus eventBus = this.eventBus;
        SLMessage.Companion companion2 = SLMessage.INSTANCE;
        byte[] bArr2 = teleportFailed.Info_Field.Reason;
        Intrinsics.checkNotNull(bArr2);
        eventBus.publish(new SLTeleportResultEvent(false, companion2.stringFromVariableOEM(bArr2)));
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleTeleportLocal(TeleportLocal teleportLocal) {
        Intrinsics.checkNotNullParameter(teleportLocal, "teleportLocal");
        this.teleportRequestSent = false;
        /* BUILD 9.204: same-region (experience/script)
         * teleport. Firestorm sets the agent position
         * from TeleportLocal and forces an agent update
         * so the sim's interest list sends the objects
         * around the landing spot; Phoenix only
         * published success and left position/camera to
         * whatever update happened to arrive. */
        tpLocal9204++;
        try {
            if (this.modules != null
                    && teleportLocal.Info_Field.Position != null) {
                this.modules.getAvatarControl().setAgentPosition(
                        teleportLocal.Info_Field.Position, null);
                this.modules.getAvatarControl()
                        .setEnableAgentUpdates(true);
            }
        } catch (Throwable t) {
            Debug.Warning(t);
        }
        this.eventBus.publish(new SLTeleportResultEvent(true, null));
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleTeleportProgress(TeleportProgress teleportProgress) {
        Intrinsics.checkNotNullParameter(teleportProgress, "teleportProgress");
        StringBuilder sbAppend = new StringBuilder().append("Teleport progress: flags = ").append(teleportProgress.Info_Field.TeleportFlags).append(", progress = ");
        SLMessage.Companion companion = SLMessage.INSTANCE;
        byte[] bArr = teleportProgress.Info_Field.Message;
        Intrinsics.checkNotNull(bArr);
        Debug.Log(sbAppend.append(companion.stringFromVariableOEM(bArr)).toString());
    }

    @Override // com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void HandleTeleportStart(TeleportStart teleportStart) {
        Intrinsics.checkNotNullParameter(teleportStart, "teleportStart");
        Debug.Log("TeleportStart: flags = " + teleportStart.Info_Field.TeleportFlags);
        /* BUILD 9.204: a TeleportStart the viewer did
         * not request is a sim-initiated (experience/
         * script) teleport in flight; mark it so the
         * EstablishAgentCommunication and TeleportFinish
         * that follow are honoured. */
        if (!this.teleportRequestSent) {
            remoteTpStart9204++;
        }
        this.teleportRequestSent = true;
    }

    public final void OfferInventoryItem(final UUID uuid, final SLInventoryEntry sLInventoryEntry) {
        /* BUILD 9.201: @share=n. */
        try {
            if (this.modules != null && !this.modules
                    .getRlvController()
                    .canShare9201(uuid)) {
                return;
            }
        } catch (Exception ignored) {
        }
        InventoryManager inventoryManager;
        Executor executor;
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        UserManager userManager = this.userManager;
        if (userManager == null || (inventoryManager = userManager.getInventoryManager()) == null || (executor = inventoryManager.getExecutor()) == null) {
            return;
        }
        executor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.SLAgentCircuit$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                SLAgentCircuit.OfferInventoryItem$lambda$7(SLAgentCircuit.this, sLInventoryEntry, uuid);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void OfferInventoryItem$lambda$7(SLAgentCircuit this$0, SLInventoryEntry sLInventoryEntry, UUID uuid) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "$sLInventoryEntry");
        Intrinsics.checkNotNullParameter(uuid, "$uuid");
        this$0.offerInventoryItemInternal(sLInventoryEntry, uuid);
    }

    private final void offerInventoryItemInternal(SLInventoryEntry sLInventoryEntry, UUID uuid) {
        ArrayList<SLInventoryEntry> arrayList = new ArrayList();
        arrayList.add(sLInventoryEntry);
        if (sLInventoryEntry.isFolder) {
            SLModules sLModules = this.modules;
            Intrinsics.checkNotNull(sLModules);
            arrayList.addAll(sLModules.getInventory().CollectGiveableItems(sLInventoryEntry));
        }
        ImprovedInstantMessage improvedInstantMessage = new ImprovedInstantMessage();
        improvedInstantMessage.AgentData_Field.AgentID = getCircuitInfo().agentID;
        improvedInstantMessage.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        improvedInstantMessage.MessageBlock_Field.FromGroup = false;
        improvedInstantMessage.MessageBlock_Field.ToAgentID = uuid;
        improvedInstantMessage.MessageBlock_Field.ParentEstateID = 0;
        improvedInstantMessage.MessageBlock_Field.RegionID = new UUID(0L, 0L);
        improvedInstantMessage.MessageBlock_Field.Position = new LLVector3();
        improvedInstantMessage.MessageBlock_Field.Offline = 0;
        improvedInstantMessage.MessageBlock_Field.Dialog = 4;
        improvedInstantMessage.MessageBlock_Field.ID = UUID.randomUUID();
        improvedInstantMessage.MessageBlock_Field.Timestamp = 0;
        improvedInstantMessage.MessageBlock_Field.FromAgentName = SLMessage.INSTANCE.stringToVariableOEM("todo");
        ImprovedInstantMessage.MessageBlock messageBlock = improvedInstantMessage.MessageBlock_Field;
        SLMessage.Companion companion = SLMessage.INSTANCE;
        String str = sLInventoryEntry.name;
        Intrinsics.checkNotNull(str);
        messageBlock.Message = companion.stringToVariableUTF(str);
        ByteBuffer wrap = ByteBuffer.wrap(new byte[arrayList.size() * 17]);
        wrap.order(ByteOrder.BIG_ENDIAN);
        for (SLInventoryEntry entry : arrayList) {
            wrap.put((byte) (entry.isFolder ? SLAssetType.AT_CATEGORY.getTypeCode() : entry.assetType));
            UUID uuid2 = entry.uuid;
            Intrinsics.checkNotNull(uuid2);
            wrap.putLong(uuid2.getMostSignificantBits());
            UUID uuid3 = entry.uuid;
            Intrinsics.checkNotNull(uuid3);
            wrap.putLong(uuid3.getLeastSignificantBits());
        }
        wrap.position(0);
        improvedInstantMessage.MessageBlock_Field.BinaryBucket = wrap.array();
        improvedInstantMessage.setReliable(true);
        SendMessage(improvedInstantMessage);
        ChatterID.ChatterIDUser userChatterID = ChatterID.INSTANCE.getUserChatterID(this.agentUUID, uuid);
        UUID uuid4 = this.agentUUID;
        String str2 = sLInventoryEntry.name;
        Intrinsics.checkNotNull(str2);
        HandleChatEvent(userChatterID, new SLChatInventoryItemOfferedByYouEvent(uuid4, str2), false);
    }

    public final void OfferTeleport(UUID uuid, String str) {
        /* BUILD 9.201: @tprequest=n. */
        try {
            if (this.modules != null && !this.modules
                    .getRlvController()
                    .canTpRequest9201(uuid)) {
                return;
            }
        } catch (Exception ignored) {
        }
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(str, "str");
        StartLure startLure = new StartLure();
        startLure.AgentData_Field.AgentID = getCircuitInfo().agentID;
        startLure.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        startLure.Info_Field.Message = SLMessage.INSTANCE.stringToVariableUTF(str);
        StartLure.TargetData targetData = new StartLure.TargetData();
        targetData.TargetID = uuid;
        startLure.TargetData_Fields.add(targetData);
        startLure.setReliable(true);
        SendMessage(startLure);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.caps.SLCapEventQueue.ICapsEventHandler
    public void OnCapsEvent(SLCapEventQueue.CapsEvent capsEvent) {
        Intrinsics.checkNotNullParameter(capsEvent, "capsEvent");
        try {
            this.capsEventQueue.add(capsEvent);
            getSelector().wakeup();
        } catch (Exception e) {
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLCircuit
    public void ProcessIdle() {
        /* BUILD 9.106: per-batch short timeout (was 15 s
         * stall on any partial reply). */
        if (this.doingObjectSelection && System.currentTimeMillis() > this.lastObjectSelection + NAME_BATCH_TIMEOUT_MS) {
            this.doingObjectSelection = false;
        }
        if (!this.objectNamesRequested.isEmpty()) {
            ProcessObjectSelectionTimeout();
        }
        if (!this.teleportRequestSent && getNeedObjectNames() && !this.doingObjectSelection && System.currentTimeMillis() >= this.lastObjectSelection + ((long) 500)) {
            ProcessObjectSelection();
        }
        if (!this.agentPaused) {
            long currentTimeMillis = System.currentTimeMillis();
            if (GridConnectionService.INSTANCE.hasVisibleActivities()) {
                this.lastVisibleActivities = currentTimeMillis;
            } else if (currentTimeMillis >= this.lastVisibleActivities + ((long) Vr.VREvent.EventType.STREET_VIEW_COLLECTION)) {
                /* BUILD 9.202 @allowidle=n: Firestorm
                 * forces a 30-minute idle timeout.
                 * Phoenix's idle action is the agent
                 * pause when no activity is visible;
                 * while allowidle is restricted the
                 * pause is held off until 30 minutes
                 * instead of the usual short delay. */
                boolean allowIdle9202 = true;
                try {
                    allowIdle9202 = this.modules == null
                            || this.modules
                                    .getRlvController()
                                    .allowIdle9202();
                } catch (Exception ignored) {
                }
                if (allowIdle9202
                        || currentTimeMillis
                                >= this.lastVisibleActivities
                                        + 30L * 60L * 1000L) {
                    DoAgentPause();
                }
            }
        }
        this.objectPropertiesRateLimiter.firePending();
    }

    public final void onNetworkRebound() {
        Debug.Printf("SLAgentCircuit: Network rebound event received.", new Object[0]);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLThreadingCircuit, com.lumiyaviewer.lumiya.slproto.SLCircuit
    public void ProcessNetworkError() {
        super.ProcessNetworkError();
        Debug.Printf("Network: Network error.", new Object[0]);
        if (this.modules != null) {
            this.modules.getAvatarControl().setEnableAgentUpdates(false);
        }
        if (!this.authReply.isTemporary) {
            getGridConn().processDisconnect(false, "Network connection lost.");
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLThreadingCircuit, com.lumiyaviewer.lumiya.slproto.SLCircuit
    public void ProcessTimeout() {
        super.ProcessTimeout();
        if (this.modules != null) {
            this.modules.getAvatarControl().setEnableAgentUpdates(false);
        }
        if (this.authReply.isTemporary) {
            return;
        }
        getGridConn().processDisconnect(false, "Connection has timed out.");
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLCircuit
    public void ProcessWakeup() {
        super.ProcessWakeup();
        /* BUILD 9.96: budget the caps drain (was unbounded
         * while(true) on the selector thread, starving
         * receive/transmit) and do NOT run ProcessIdle
         * here -- idle belongs to the circuit thread
         * (InvokeProcessIdle); running it on both threads
         * raced pause/object-selection state. Leftover
         * events re-wake the selector. */
        for (int budget = 0; budget < 32; budget++) {
            SLCapEventQueue.CapsEvent poll = this.capsEventQueue.poll();
            if (poll == null) {
                return;
            }
            try {
                HandleCapsEvent(poll);
            } catch (Throwable t) {
                Debug.Log("SLAgentCircuit: caps event threw, dropping: " + t);
            }
        }
        if (!this.capsEventQueue.isEmpty()) {
            try {
                getSelector().wakeup();
            } catch (Throwable ignored) {
            }
        }
    }

    /* BUILD 9.57: GrantUserRights (Low 320) construction,
     * Firestorm sendFriendRights shape: AgentData plus one
     * Rights block carrying the COMPLETE replacement
     * rightsGiven mask for the friend, reliable send. */
    public static GrantUserRights buildGrantUserRights(
            UUID agentID, UUID sessionID, UUID friendUUID,
            int rightsGivenMask) {
        GrantUserRights grantUserRights = new GrantUserRights();
        grantUserRights.AgentData_Field.AgentID = agentID;
        grantUserRights.AgentData_Field.SessionID = sessionID;
        GrantUserRights.Rights rights = new GrantUserRights.Rights();
        rights.AgentRelated = friendUUID;
        rights.RelatedRights = rightsGivenMask;
        grantUserRights.Rights_Fields.add(rights);
        grantUserRights.setReliable(true);
        return grantUserRights;
    }

    /* BUILD 9.57: send the new complete rightsGiven mask
     * for a friend and apply it locally at once
     * (optimistic + DB persist via FriendManager, so the
     * state survives a dropped echo; the ChangeUserRights
     * echo and next login's buddy-list reconcile with
     * server truth). Pattern follows RemoveFriend. */
    public final void GrantFriendRights(UUID uuid,
            int rightsGivenMask) {
        ChatterList chatterList;
        FriendManager friendManager;
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        SendMessage(buildGrantUserRights(
                getCircuitInfo().agentID,
                getCircuitInfo().sessionID, uuid,
                rightsGivenMask));
        UserManager userManager = this.userManager;
        if (userManager == null || (chatterList = userManager.getChatterList()) == null || (friendManager = chatterList.getFriendManager()) == null) {
            return;
        }
        friendManager.updateRightsGiven(uuid, rightsGivenMask);
    }

    public final void RemoveFriend(UUID uuid) {
        ChatterList chatterList;
        FriendManager friendManager;
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        TerminateFriendship terminateFriendship = new TerminateFriendship();
        terminateFriendship.AgentData_Field.AgentID = getCircuitInfo().agentID;
        terminateFriendship.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        terminateFriendship.ExBlock_Field.OtherID = uuid;
        terminateFriendship.setReliable(true);
        SendMessage(terminateFriendship);
        UserManager userManager = this.userManager;
        if (userManager == null || (chatterList = userManager.getChatterList()) == null || (friendManager = chatterList.getFriendManager()) == null) {
            return;
        }
        friendManager.removeFriend(uuid);
    }

    public final void RequestObjectName(SLObjectInfo sLObjectInfo) {
        Intrinsics.checkNotNullParameter(sLObjectInfo, "sLObjectInfo");
        UUID id = sLObjectInfo.getId();
        if (id != null && !this.objectNamesRequested.containsKey(id) && !this.forceNeedObjectNames.containsKey(id)) {
            this.forceNeedObjectNames.put(id, sLObjectInfo);
        }
        TryWakeUp();
    }

    public final void RequestTeleport(UUID uuid, String str) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(str, "str");
        SendInstantMessage(uuid, str, 26);
    }

    public final boolean RestartRegion(int i) {
        if (!this.isEstateManager) {
            return false;
        }
        SendEstateOwnerMessage("restart", new String[]{String.valueOf(i)});
        return true;
    }

    public final void RezObject(SLInventoryEntry sLInventoryEntry) {
        /* BUILD 9.201: @rez=n enforced. */
        try {
            if (this.modules != null && !this.modules
                    .getRlvController().canRez9201()) {
                return;
            }
        } catch (Exception ignored) {
        }
        ChatterList chatterList;
        GroupManager groupManager;
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        UUID uuid = null;
        UUID uuid2 = UUIDPool.ZeroUUID;
        UserManager userManager = this.userManager;
        AvatarGroupList avatarGroupList = null;
        CurrentLocationInfo currentLocationInfoSnapshot = userManager != null ? userManager.getCurrentLocationInfoSnapshot() : null;
        ParcelData parcelData = currentLocationInfoSnapshot != null ? currentLocationInfoSnapshot.getParcelDataValue() : null;
        UUID ownerID = (parcelData == null || !parcelData.getIsGroupOwnedField()) ? null : parcelData.getOwnerID();
        if (ownerID != null && !Intrinsics.areEqual(ownerID, UUIDPool.ZeroUUID)) {
            uuid = ownerID;
        }
        if (uuid != null) {
            UserManager userManager2 = this.userManager;
            if (userManager2 != null && (chatterList = userManager2.getChatterList()) != null && (groupManager = chatterList.getGroupManager()) != null) {
                avatarGroupList = groupManager.getAvatarGroupList();
            }
            if (avatarGroupList == null || !avatarGroupList.Groups.containsKey(uuid)) {
                uuid = uuid2;
            }
        } else {
            uuid = getActiveGroupID();
        }
        if (uuid == null) {
            uuid = UUIDPool.ZeroUUID;
        }
        RezObject rezObject = new RezObject();
        rezObject.AgentData_Field.AgentID = getCircuitInfo().agentID;
        rezObject.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        rezObject.AgentData_Field.GroupID = uuid;
        rezObject.RezData_Field.FromTaskID = UUIDPool.ZeroUUID;
        rezObject.RezData_Field.BypassRaycast = 1;
        RezObject.RezData rezData = rezObject.RezData_Field;
        SLModules sLModules = this.modules;
        Intrinsics.checkNotNull(sLModules);
        rezData.RayStart = sLModules.getAvatarControl().getAgentPosition().getPosition();
        RezObject.RezData rezData2 = rezObject.RezData_Field;
        LLVector3 lLVector3 = rezObject.RezData_Field.RayStart;
        Intrinsics.checkNotNull(lLVector3);
        SLModules modules = getModules();
        Intrinsics.checkNotNull(modules);
        rezData2.RayEnd = lLVector3.getRotatedOffset(1.5f, modules.getAvatarControl().getAgentHeading());
        rezObject.RezData_Field.RayEndIsIntersection = true;
        rezObject.RezData_Field.RayTargetID = UUIDPool.ZeroUUID;
        rezObject.RezData_Field.RezSelected = false;
        rezObject.RezData_Field.RemoveItem = false;
        rezObject.RezData_Field.ItemFlags = 0;
        rezObject.RezData_Field.GroupMask = sLInventoryEntry.groupMask;
        rezObject.RezData_Field.EveryoneMask = sLInventoryEntry.everyoneMask;
        rezObject.RezData_Field.NextOwnerMask = sLInventoryEntry.nextOwnerMask;
        rezObject.InventoryData_Field.ItemID = sLInventoryEntry.uuid;
        rezObject.InventoryData_Field.FolderID = sLInventoryEntry.parentUUID;
        rezObject.InventoryData_Field.CreatorID = sLInventoryEntry.creatorUUID;
        rezObject.InventoryData_Field.OwnerID = sLInventoryEntry.ownerUUID;
        rezObject.InventoryData_Field.GroupID = sLInventoryEntry.groupUUID;
        rezObject.InventoryData_Field.BaseMask = sLInventoryEntry.baseMask;
        rezObject.InventoryData_Field.OwnerMask = sLInventoryEntry.ownerMask;
        rezObject.InventoryData_Field.GroupMask = sLInventoryEntry.groupMask;
        rezObject.InventoryData_Field.EveryoneMask = sLInventoryEntry.everyoneMask;
        rezObject.InventoryData_Field.NextOwnerMask = sLInventoryEntry.nextOwnerMask;
        rezObject.InventoryData_Field.GroupOwned = sLInventoryEntry.isGroupOwned;
        rezObject.InventoryData_Field.TransactionID = UUID.randomUUID();
        rezObject.InventoryData_Field.Type = sLInventoryEntry.assetType;
        rezObject.InventoryData_Field.InvType = sLInventoryEntry.invType;
        rezObject.InventoryData_Field.Flags = sLInventoryEntry.flags;
        rezObject.InventoryData_Field.SaleType = sLInventoryEntry.saleType;
        rezObject.InventoryData_Field.SalePrice = sLInventoryEntry.salePrice;
        RezObject.InventoryData inventoryData = rezObject.InventoryData_Field;
        SLMessage.Companion companion = SLMessage.INSTANCE;
        String str = sLInventoryEntry.name;
        Intrinsics.checkNotNull(str);
        inventoryData.Name = companion.stringToVariableOEM(str);
        RezObject.InventoryData inventoryData2 = rezObject.InventoryData_Field;
        SLMessage.Companion companion2 = SLMessage.INSTANCE;
        String str2 = sLInventoryEntry.description;
        Intrinsics.checkNotNull(str2);
        inventoryData2.Description = companion2.stringToVariableOEM(str2);
        rezObject.InventoryData_Field.CreationDate = sLInventoryEntry.creationDate;
        rezObject.InventoryData_Field.CRC = 0;
        rezObject.setReliable(true);
        if ((sLInventoryEntry.ownerMask & 32768) == 0) {
            final UUID uuid3 = sLInventoryEntry.parentUUID;
            rezObject.setEventListener(new SLMessageEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.SLAgentCircuit.RezObject.1
                @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
                public void onMessageAcknowledged(SLMessage sLMessage) {
                    Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                    if (SLAgentCircuit.this.userManager != null) {
                        InventoryManager inventoryManager = SLAgentCircuit.this.userManager.getInventoryManager();
                        UUID uuid4 = uuid3;
                        Intrinsics.checkNotNull(uuid4);
                        inventoryManager.requestFolderUpdate(uuid4);
                    }
                }

                @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
                public void onMessageTimeout(SLMessage sLMessage) {
                    Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                }
            });
        }
        SendMessage(rezObject);
    }

    public final void SendChatMessage(ChatterID chatterID, String str) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        Intrinsics.checkNotNullParameter(str, "str");
        switch (WhenMappings.$EnumSwitchMapping$1[chatterID.getChatterType().ordinal()]) {
            case 1:
                UUID optionalChatterUUID = chatterID.getOptionalChatterUUID();
                Intrinsics.checkNotNull(optionalChatterUUID);
                // BUILD 9.51 (item 1): sending to a group is a
                // user reopen; closure ends before the send.
                if (this.userManager != null
                        && this.userManager.getChatterList() != null
                        && this.userManager.getChatterList()
                                .getActiveChattersManager() != null) {
                    this.userManager.getChatterList()
                            .getActiveChattersManager()
                            .noteGroupChatOpened(chatterID);
                }
                SendGroupInstantMessage(optionalChatterUUID, str);
                break;
            case 2:
                SendLocalChatMessage(str);
                break;
            case 3:
                UUID optionalChatterUUID2 = chatterID.getOptionalChatterUUID();
                Intrinsics.checkNotNull(optionalChatterUUID2);
                SendInstantMessage(optionalChatterUUID2, str);
                break;
            case 4:
                UUID optionalChatterUUID3 = chatterID.getOptionalChatterUUID();
                Intrinsics.checkNotNull(optionalChatterUUID3);
                SendConferenceInstantMessage(optionalChatterUUID3, str);
                break;
        }
    }

    public final void SendGenericMessage(String str, String[] strArr) {
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(strArr, "strArr");
        GenericMessage genericMessage = new GenericMessage();
        genericMessage.AgentData_Field.AgentID = getCircuitInfo().agentID;
        genericMessage.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        genericMessage.AgentData_Field.TransactionID = new UUID(0L, 0L);
        genericMessage.MethodData_Field.Method = SLMessage.INSTANCE.stringToVariableOEM(str);
        genericMessage.MethodData_Field.Invoice = new UUID(0L, 0L);
        for (String str2 : strArr) {
            GenericMessage.ParamList paramList = new GenericMessage.ParamList();
            paramList.Parameter = SLMessage.INSTANCE.stringToVariableOEM(str2);
            genericMessage.ParamList_Fields.add(paramList);
        }
        genericMessage.setReliable(true);
        SendMessage(genericMessage);
    }

    public final void SendGroupInstantMessage(UUID uuid, String str) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(str, "str");
        ImprovedInstantMessage improvedInstantMessage = new ImprovedInstantMessage();
        improvedInstantMessage.AgentData_Field.AgentID = getCircuitInfo().agentID;
        improvedInstantMessage.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        improvedInstantMessage.MessageBlock_Field.FromGroup = false;
        improvedInstantMessage.MessageBlock_Field.ToAgentID = uuid;
        improvedInstantMessage.MessageBlock_Field.ParentEstateID = 0;
        improvedInstantMessage.MessageBlock_Field.RegionID = new UUID(0L, 0L);
        ImprovedInstantMessage.MessageBlock messageBlock = improvedInstantMessage.MessageBlock_Field;
        SLModules sLModules = this.modules;
        Intrinsics.checkNotNull(sLModules);
        messageBlock.Position = sLModules.getAvatarControl().getAgentPosition().getPosition();
        improvedInstantMessage.MessageBlock_Field.Offline = 0;
        improvedInstantMessage.MessageBlock_Field.Dialog = 17;
        improvedInstantMessage.MessageBlock_Field.ID = uuid;
        improvedInstantMessage.MessageBlock_Field.Timestamp = 0;
        improvedInstantMessage.MessageBlock_Field.FromAgentName = SLMessage.INSTANCE.stringToVariableOEM("todo");
        improvedInstantMessage.MessageBlock_Field.Message = SLMessage.INSTANCE.stringToVariableUTF(str);
        improvedInstantMessage.MessageBlock_Field.BinaryBucket = new byte[1];
        improvedInstantMessage.setReliable(true);
        synchronized (this.startedGroupSessions) {
            if (this.startedGroupSessions.contains(uuid)) {
                SendMessage(improvedInstantMessage);
                Unit unit = Unit.INSTANCE;
            } else {
                SendGroupSessionStart(uuid);
                Boolean.valueOf(this.pendingGroupMessages.add(improvedInstantMessage));
            }
        }
    }

    // ==========================================================
    // BUILD 9.8-diag: ad-hoc conference IM.
    //
    // Shapes verified against Firestorm llimview.cpp /
    // llfloaterimsession.cpp (see ConferenceSessions): start /
    // invite / accept / decline are ChatSessionRequest POSTs;
    // messages are dialog 17 keyed by session id (the group
    // send path); leave is dialog 18. The ChatSessionRequest
    // capability URL comes from the same caps table voice uses.
    // ==========================================================

    private final String chatSessionRequestURL() {
        SLCaps caps = getCaps();
        return caps != null ? caps.getCapability(SLCaps.SLCapability.ChatSessionRequest) : null;
    }

    private final void postChatSessionRequest(LLSDMap body, String what,
            LLSDXMLAsyncRequest.LLSDXMLResultListener listener) {
        String url = chatSessionRequestURL();
        if (url == null) {
            if (listener != null) {
                listener.onLLSDXMLResult(null);
            }
            return;
        }
        new LLSDXMLAsyncRequest(url, body, listener != null ? listener
                : new LLSDXMLAsyncRequest.LLSDXMLResultListener() {
                    @Override
                    public void onLLSDXMLResult(LLSDNode result) {
                    }
                });
    }

    /**
     * Start a conference with the given participants (not
     * including ourselves). Returns the temp session id; the
     * real id arrives via ChatterBoxSessionStartReply and the
     * registry re-keys (ConferenceSessions.Listener fires).
     */
    public final UUID startConferenceChat(Collection<UUID> participants) {
        Intrinsics.checkNotNullParameter(participants, "participants");
        UUID tempSessionID = UUID.randomUUID();
        ConferenceSessions.noteCreateRequested(this.agentUUID, tempSessionID, participants);
        postChatSessionRequest(
                ConferenceSessions.startConferenceBody(tempSessionID, participants, "webrtc"),
                "start-conference", null);
        return tempSessionID;
    }

    /** Invite more participants into a joined conference. */
    public final void inviteToConference(UUID sessionID, Collection<UUID> invitees) {
        Intrinsics.checkNotNullParameter(sessionID, "sessionID");
        Intrinsics.checkNotNullParameter(invitees, "invitees");
        ConferenceSessions.noteInviteSent(this.agentUUID, sessionID, invitees);
        postChatSessionRequest(ConferenceSessions.inviteBody(sessionID, invitees),
                "invite", null);
    }

    public final void acceptConferenceInvitation(final UUID sessionID) {
        Intrinsics.checkNotNullParameter(sessionID, "sessionID");
        ConferenceSessions.noteAccepted(this.agentUUID, sessionID);
        postChatSessionRequest(ConferenceSessions.acceptBody(sessionID), "accept",
                new LLSDXMLAsyncRequest.LLSDXMLResultListener() {
                    @Override
                    public void onLLSDXMLResult(LLSDNode result) {
                        // The accept reply carries the roster base
                        // (Firestorm chatterBoxInvitationCoro).
                        if (result != null) {
                            ConferenceSessions.applyRosterBase(
                                    SLAgentCircuit.this.agentUUID, sessionID, result);
                        }
                        synchronized (SLAgentCircuit.this.startedGroupSessions) {
                            SLAgentCircuit.this.startedGroupSessions.add(sessionID);
                            Iterator<ImprovedInstantMessage> it =
                                    SLAgentCircuit.this.pendingGroupMessages.iterator();
                            while (it.hasNext()) {
                                ImprovedInstantMessage next = it.next();
                                if (Intrinsics.areEqual(next.MessageBlock_Field.ID, sessionID)) {
                                    it.remove();
                                    SLAgentCircuit.this.SendMessage(next);
                                }
                            }
                        }
                    }
                });
    }

    public final void declineConferenceInvitation(UUID sessionID) {
        Intrinsics.checkNotNullParameter(sessionID, "sessionID");
        ConferenceSessions.noteDeclined(this.agentUUID, sessionID);
        postChatSessionRequest(ConferenceSessions.declineBody(sessionID), "decline", null);
        UserManager userManager = this.userManager;
        if (userManager != null && userManager.getChatterList() != null) {
            userManager.getChatterList().getActiveChattersManager().markChatterInactive(
                    ChatterID.INSTANCE.getConferenceChatterID(this.agentUUID, sessionID), false);
        }
    }

    /** Leave a conference: dialog 18, ID = session id. */
    public final void leaveConferenceChat(UUID sessionID) {
        Intrinsics.checkNotNullParameter(sessionID, "sessionID");
        ConferenceSessions.noteLeft(this.agentUUID, sessionID);
        ImprovedInstantMessage improvedInstantMessage = new ImprovedInstantMessage();
        improvedInstantMessage.AgentData_Field.AgentID = getCircuitInfo().agentID;
        improvedInstantMessage.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        improvedInstantMessage.MessageBlock_Field.FromGroup = false;
        improvedInstantMessage.MessageBlock_Field.ToAgentID = sessionID;
        improvedInstantMessage.MessageBlock_Field.ParentEstateID = 0;
        improvedInstantMessage.MessageBlock_Field.RegionID = new UUID(0L, 0L);
        improvedInstantMessage.MessageBlock_Field.Position = new LLVector3();
        improvedInstantMessage.MessageBlock_Field.Offline = 0;
        improvedInstantMessage.MessageBlock_Field.Dialog = 18;
        improvedInstantMessage.MessageBlock_Field.ID = sessionID;
        improvedInstantMessage.MessageBlock_Field.Timestamp = 0;
        improvedInstantMessage.MessageBlock_Field.FromAgentName = SLMessage.INSTANCE.stringToVariableOEM("todo");
        improvedInstantMessage.MessageBlock_Field.Message = SLMessage.INSTANCE.stringToVariableUTF("");
        improvedInstantMessage.MessageBlock_Field.BinaryBucket = new byte[1];
        improvedInstantMessage.setReliable(true);
        SendMessage(improvedInstantMessage);
        synchronized (this.startedGroupSessions) {
            this.startedGroupSessions.remove(sessionID);
        }
        UserManager userManager = this.userManager;
        if (userManager != null && userManager.getChatterList() != null) {
            userManager.getChatterList().getActiveChattersManager().markChatterInactive(
                    ChatterID.INSTANCE.getConferenceChatterID(this.agentUUID, sessionID), false);
        }
    }

    /**
     * Send to a conference: dialog 17, ToAgentID = ID = session
     * id, reusing the group pending queue until the session is
     * joined (start reply / accept). Unlike the group path this
     * never sends a dialog-15 session start.
     */
    public final void SendConferenceInstantMessage(UUID sessionID, String str) {
        Intrinsics.checkNotNullParameter(sessionID, "sessionID");
        Intrinsics.checkNotNullParameter(str, "str");
        ImprovedInstantMessage improvedInstantMessage = new ImprovedInstantMessage();
        improvedInstantMessage.AgentData_Field.AgentID = getCircuitInfo().agentID;
        improvedInstantMessage.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        improvedInstantMessage.MessageBlock_Field.FromGroup = false;
        improvedInstantMessage.MessageBlock_Field.ToAgentID = sessionID;
        improvedInstantMessage.MessageBlock_Field.ParentEstateID = 0;
        improvedInstantMessage.MessageBlock_Field.RegionID = new UUID(0L, 0L);
        ImprovedInstantMessage.MessageBlock messageBlock = improvedInstantMessage.MessageBlock_Field;
        SLModules sLModules = this.modules;
        messageBlock.Position = sLModules != null
                ? sLModules.getAvatarControl().getAgentPosition().getPosition()
                : new LLVector3();
        improvedInstantMessage.MessageBlock_Field.Offline = 0;
        improvedInstantMessage.MessageBlock_Field.Dialog = 17;
        improvedInstantMessage.MessageBlock_Field.ID = sessionID;
        improvedInstantMessage.MessageBlock_Field.Timestamp = 0;
        improvedInstantMessage.MessageBlock_Field.FromAgentName = SLMessage.INSTANCE.stringToVariableOEM("todo");
        improvedInstantMessage.MessageBlock_Field.Message = SLMessage.INSTANCE.stringToVariableUTF(str);
        improvedInstantMessage.MessageBlock_Field.BinaryBucket = new byte[1];
        improvedInstantMessage.setReliable(true);
        ConferenceSessions.Session session = ConferenceSessions.get(this.agentUUID, sessionID);
        boolean joined = session != null && session.joined;
        synchronized (this.startedGroupSessions) {
            if (joined || this.startedGroupSessions.contains(sessionID)) {
                SendMessage(improvedInstantMessage);
            } else {
                this.pendingGroupMessages.add(improvedInstantMessage);
            }
        }
        // No local echo: like the group path, the session service
        // echoes our own dialog-17 message back.
    }

    public final boolean SendInstantMessage(UUID uuid, String str) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(str, "str");
        return SendInstantMessage(uuid, str, 0);
    }

    public final void SendLocalChatMessage(String strIn) {
        Intrinsics.checkNotNullParameter(strIn, "strIn");
        SendLocalChatMessage(strIn, true);
    }

    public final void SendLocalChatMessage(String strIn, boolean checkTriggers) {
        Intrinsics.checkNotNullParameter(strIn, "strIn");
        /* BUILD 9.186: Firestorm
         * stripChannelNumber parity. The old
         * digits-only parse sent "/-123 foo"
         * as public chat text on channel 0;
         * negative S32 channels, "/-123foo"
         * and "//foo" repeat now parse like
         * llchatbar.cpp. Normal chat and
         * positive channels unchanged. */
        Object[] parsed9186 = com.lumiyaviewer
                .lumiya.render.Perf9186
                .parseChatChannel9186(strIn,
                        this.lastSpecialChatChannel9186);
        int i = ((Integer) parsed9186[0]).intValue();
        String str = (String) parsed9186[1];
        if (i != 0) {
            this.lastSpecialChatChannel9186 = i;
            com.lumiyaviewer.lumiya.render.Perf9186
                    .lastChatChannel9186 = i;
            if (i < 0) {
                com.lumiyaviewer.lumiya.render
                        .Perf9186.negChannelSends9186++;
            } else {
                com.lumiyaviewer.lumiya.render
                        .Perf9186.posChannelSends9186++;
            }
        }
        if (checkTriggers && i == 0) {
            SLModules modules = getModules();
            Intrinsics.checkNotNull(modules);
            str = modules.getGesturePlayer().triggerAndReviseString(str);
            if (str.length() == 0) {
                return;
            }
        }
        SLModules modules2 = getModules();
        Intrinsics.checkNotNull(modules2);
        /* BUILD 9.202 chat volume: Phoenix had no
         * whisper/shout send path, so @chatwhisper
         * / @chatshout had nothing to gate. Add
         * Firestorm-style prefixes on channel 0:
         * "/whisper <text>" (type 0) and
         * "/shout <text>" (type 2); plain text
         * stays normal (type 1). Each volume is
         * gated by its RLV behaviour. */
        int chatType9202 = 1;
        if (i == 0 && str.startsWith("/whisper ")) {
            chatType9202 = 0;
            str = str.substring(9);
        } else if (i == 0 && str.startsWith("/shout ")) {
            chatType9202 = 2;
            str = str.substring(7);
        }
        if (modules2.getRlvController().onSendLocalChat(i, str)
                && (i != 0 || modules2.getRlvController()
                        .canChatVolume9202(chatType9202))) {
            ChatFromViewer chatFromViewer = new ChatFromViewer();
            chatFromViewer.AgentData_Field.AgentID = getCircuitInfo().agentID;
            chatFromViewer.AgentData_Field.SessionID = getCircuitInfo().sessionID;
            chatFromViewer.ChatData_Field.Channel = i;
            chatFromViewer.ChatData_Field.Type = chatType9202;
            chatFromViewer.ChatData_Field.Message = SLMessage.INSTANCE.stringToVariableUTF(str);
            chatFromViewer.setReliable(true);
            SendMessage(chatFromViewer);
        }
    }

    public final void SendLogoutRequest() {
        Debug.Log("Logout: Sending logout request.");
        SLModules sLModules = this.modules;
        Intrinsics.checkNotNull(sLModules);
        sLModules.getAvatarControl().setEnableAgentUpdates(false);
        LogoutRequest logoutRequest = new LogoutRequest();
        logoutRequest.AgentData_Field.AgentID = getCircuitInfo().agentID;
        logoutRequest.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        logoutRequest.setReliable(true);
        logoutRequest.setEventListener(new SLMessageEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.SLAgentCircuit.SendLogoutRequest.1
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                Debug.Log("Logout: Logout request acknowledged.");
                SLAgentCircuit.this.getGridConn().processDisconnect(true, "Logged out.");
            }

            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageTimeout(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                Debug.Log("Logout: LogoutRequest timed out!");
                SLAgentCircuit.this.getGridConn().processDisconnect(false, "Logout request has timed out.");
            }
        });
        SendMessage(logoutRequest);
    }

    public final void SendScriptDialogReply(UUID uuid, int i, int i2, String str) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(str, "str");
        ScriptDialogReply scriptDialogReply = new ScriptDialogReply();
        scriptDialogReply.AgentData_Field.AgentID = getCircuitInfo().agentID;
        scriptDialogReply.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        scriptDialogReply.setReliable(true);
        scriptDialogReply.Data_Field.ObjectID = uuid;
        scriptDialogReply.Data_Field.ChatChannel = i;
        scriptDialogReply.Data_Field.ButtonIndex = i2;
        scriptDialogReply.Data_Field.ButtonLabel = SLMessage.INSTANCE.stringToVariableUTF(str);
        SendMessage(scriptDialogReply);
    }

    public final void SendUseCode() {
        Debug.Printf("Using circuitCode: %d", Integer.valueOf(getCircuitInfo().circuitCode));
        UseCircuitCode useCircuitCode = new UseCircuitCode();
        useCircuitCode.CircuitCode_Field.Code = getCircuitInfo().circuitCode;
        useCircuitCode.CircuitCode_Field.SessionID = getCircuitInfo().sessionID;
        useCircuitCode.CircuitCode_Field.ID = getCircuitInfo().agentID;
        useCircuitCode.setReliable(true);
        useCircuitCode.setEventListener(new SLMessageEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.SLAgentCircuit.SendUseCode.1
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                Debug.Log("SLAgentCircuit: UseCircuitCode acknowledged.");
                if (SLAgentCircuit.this.authReply.isTemporary) {
                    return;
                }
                if (SLAgentCircuit.this.authReply.fromTeleport) {
                    Debug.Log("SLAgentCircuit: Ack from teleport, sending Teleport success.");
                    SLAgentCircuit.this.eventBus.publish(new SLTeleportResultEvent(true, null));
                } else {
                    SLAgentCircuit.this.getGridConn().notifyLoginSuccess();
                }
                SLAgentCircuit.this.SendCompleteAgentMovement();
                if (SLAgentCircuit.this.modules != null) {
                    SLAgentCircuit.this.modules.HandleCircuitReady();
                }
            }

            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageTimeout(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                if (SLAgentCircuit.this.authReply.fromTeleport) {
                    SLAgentCircuit.this.eventBus.publish(new SLTeleportResultEvent(false, "Timed out while connecting to the simulator."));
                } else {
                    SLAgentCircuit.this.getGridConn().notifyLoginError("Timed out while connecting to the simulator.");
                }
            }
        });
        SendMessage(useCircuitCode);
    }

    public final void StartGroupSessionForVoice(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        boolean z = false;
        synchronized (this.startedGroupSessions) {
            if (!this.startedGroupSessions.contains(uuid)) {
                SendGroupSessionStart(uuid);
                z = true;
            }
            Unit unit = Unit.INSTANCE;
        }
        if (z) {
            return;
        }
        SLModules sLModules = this.modules;
        Intrinsics.checkNotNull(sLModules);
        sLModules.getVoice().onGroupSessionReady(uuid);
    }

    public final void TeleportToGlobalPosition(LLVector3 lLVector3) {
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        int floor = (int) Math.floor(lLVector3.getX());
        int floor2 = (int) Math.floor(lLVector3.getY());
        long j = ((long) (floor2 - (floor2 % 256))) | (((long) (floor - (floor % 256))) << 32);
        LLVector3 lLVector32 = new LLVector3(lLVector3.getX() % 256.0f, lLVector3.getY() % 256.0f, lLVector3.getZ());
        LLVector3 lLVector33 = new LLVector3(lLVector32);
        lLVector33.setX(lLVector33.getX() + 1.0f);
        Debug.Printf("regionHandle = %s, globalPos = %s", Long.toHexString(j), lLVector3);
        this.teleportRequestSent = true;
        TeleportLocationRequest teleportLocationRequest = new TeleportLocationRequest();
        teleportLocationRequest.AgentData_Field.AgentID = getCircuitInfo().agentID;
        teleportLocationRequest.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        teleportLocationRequest.Info_Field.RegionHandle = j;
        teleportLocationRequest.Info_Field.Position = lLVector32;
        teleportLocationRequest.Info_Field.LookAt = lLVector33;
        teleportLocationRequest.setReliable(true);
        teleportLocationRequest.setEventListener(new SLMessageEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.SLAgentCircuit.TeleportToGlobalPosition.1
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
            }

            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageTimeout(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                SLAgentCircuit.this.eventBus.publish(new SLTeleportResultEvent(false, "Teleport request has timed out."));
            }
        });
        SendMessage(teleportLocationRequest);
    }

    public final void TeleportToLandmarkAsset(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        SLModules modules = getModules();
        Intrinsics.checkNotNull(modules);
        if (modules.getRlvController().canTeleportToLandmark()) {
            this.teleportRequestSent = true;
            TeleportLandmarkRequest teleportLandmarkRequest = new TeleportLandmarkRequest();
            teleportLandmarkRequest.Info_Field.AgentID = getCircuitInfo().agentID;
            teleportLandmarkRequest.Info_Field.SessionID = getCircuitInfo().sessionID;
            teleportLandmarkRequest.Info_Field.LandmarkID = uuid;
            teleportLandmarkRequest.setReliable(true);
            teleportLandmarkRequest.setEventListener(new SLMessageEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.SLAgentCircuit.TeleportToLandmarkAsset.1
                @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
                public void onMessageAcknowledged(SLMessage sLMessage) {
                    Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                }

                @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
                public void onMessageTimeout(SLMessage sLMessage) {
                    Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                    SLAgentCircuit.this.eventBus.publish(new SLTeleportResultEvent(false, "Teleport request has timed out."));
                }
            });
            SendMessage(teleportLandmarkRequest);
        }
    }

    public final boolean TeleportToLocalPosition(LLVector3 lLVector3) {
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        if (this.regionID == null) {
            return false;
        }
        /* BUILD 9.201: @tplocal=n. */
        try {
            if (this.modules != null) {
                com.lumiyaviewer.lumiya.slproto.types
                        .LLVector3 ap = this.modules
                        .getAvatarControl()
                        .getAgentPosition().getPosition();
                double dx = ap.getX() - lLVector3.getX();
                double dy = ap.getY() - lLVector3.getY();
                double dz = ap.getZ() - lLVector3.getZ();
                if (!this.modules.getRlvController()
                        .canTpLocal9201(Math.sqrt(
                                dx * dx + dy * dy
                                        + dz * dz))) {
                    return false;
                }
            }
        } catch (Exception ignored) {
        }
        Debug.Printf("Teleport: localPos = %s, regionHandle = %d", lLVector3.toString(), Long.valueOf(this.regionHandle));
        this.teleportRequestSent = true;
        TeleportLocationRequest teleportLocationRequest = new TeleportLocationRequest();
        teleportLocationRequest.AgentData_Field.AgentID = getCircuitInfo().agentID;
        teleportLocationRequest.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        teleportLocationRequest.Info_Field.RegionHandle = this.regionHandle;
        teleportLocationRequest.Info_Field.Position = lLVector3;
        teleportLocationRequest.Info_Field.LookAt = new LLVector3(lLVector3);
        LLVector3 lLVector4 = teleportLocationRequest.Info_Field.LookAt;
        Intrinsics.checkNotNull(lLVector4);
        lLVector4.setX(lLVector4.getX() + 10.0f);
        teleportLocationRequest.setReliable(true);
        teleportLocationRequest.setEventListener(new SLMessageEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.SLAgentCircuit.TeleportToLocalPosition.1
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
            }

            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageTimeout(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                SLAgentCircuit.this.eventBus.publish(new SLTeleportResultEvent(false, "Teleport request has timed out."));
            }
        });
        SendMessage(teleportLocationRequest);
        return true;
    }

    public final void TeleportToLure(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.teleportRequestSent = true;
        TeleportLureRequest teleportLureRequest = new TeleportLureRequest();
        teleportLureRequest.Info_Field.AgentID = getCircuitInfo().agentID;
        teleportLureRequest.Info_Field.SessionID = getCircuitInfo().sessionID;
        teleportLureRequest.Info_Field.LureID = uuid;
        teleportLureRequest.setReliable(true);
        teleportLureRequest.setEventListener(new SLMessageEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.SLAgentCircuit.TeleportToLure.1
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
            }

            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageTimeout(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                SLAgentCircuit.this.eventBus.publish(new SLTeleportResultEvent(false, "Teleport request has timed out."));
            }
        });
        SendMessage(teleportLureRequest);
    }

    public final void TeleportToRegion(long j, int i, int i2, int i3) {
        SLModules modules = getModules();
        Intrinsics.checkNotNull(modules);
        if (modules.getRlvController().canTeleportToLocation()) {
            Debug.Log("TeleportToRegion: regionHandle = " + Long.toHexString(j) + ", pos = (" + i + ", " + i2 + ", " + i3 + ')');
            this.teleportRequestSent = true;
            TeleportLocationRequest teleportLocationRequest = new TeleportLocationRequest();
            teleportLocationRequest.AgentData_Field.AgentID = getCircuitInfo().agentID;
            teleportLocationRequest.AgentData_Field.SessionID = getCircuitInfo().sessionID;
            teleportLocationRequest.Info_Field.RegionHandle = j;
            teleportLocationRequest.Info_Field.Position = new LLVector3(i, i2, i3);
            teleportLocationRequest.Info_Field.LookAt = new LLVector3(0.0f, 1.0f, 0.0f);
            teleportLocationRequest.setReliable(true);
            teleportLocationRequest.setEventListener(new SLMessageEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.SLAgentCircuit.TeleportToRegion.1
                @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
                public void onMessageAcknowledged(SLMessage sLMessage) {
                    Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                }

                @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
                public void onMessageTimeout(SLMessage sLMessage) {
                    Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                    SLAgentCircuit.this.eventBus.publish(new SLTeleportResultEvent(false, "Teleport request has timed out."));
                }
            });
            SendMessage(teleportLocationRequest);
        }
    }

    public final void TouchObject(int i) {
        /* BUILD 9.201 touch gates (world object). */
        try {
            if (this.modules != null && !this.modules
                    .getRlvController().canTouch9201(
                            null, false, false, false,
                            false, 0.0)) {
                return;
            }
        } catch (Exception ignored) {
        }
        ObjectGrab objectGrab = new ObjectGrab();
        objectGrab.AgentData_Field.AgentID = getCircuitInfo().agentID;
        objectGrab.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        objectGrab.ObjectData_Field.LocalID = i;
        objectGrab.ObjectData_Field.GrabOffset = new LLVector3();
        objectGrab.setReliable(true);
        SendMessage(objectGrab);
        ObjectDeGrab objectDeGrab = new ObjectDeGrab();
        objectDeGrab.AgentData_Field.AgentID = getCircuitInfo().agentID;
        objectDeGrab.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        objectDeGrab.ObjectData_Field.LocalID = i;
        objectDeGrab.setReliable(true);
        SendMessage(objectDeGrab);
    }

    /* BUILD 9.32 (games touch): Firestorm parity payload.
     * Position is the pick intersection in region/agent
     * coordinates (not the object origin), Normal/Binormal
     * are world-axis unit directions (not hardcoded),
     * GrabOffset is root-to-prim in the root frame, and
     * ObjectDeGrab carries the same SurfaceInfo as the
     * grab (lltoolgrab.cpp send_ObjectGrab_message /
     * send_ObjectDeGrab_message). ST is the raw surface
     * coordinate, UV is ST through the face texture entry;
     * games like Go place from UV/ST + face. */
    public final void TouchObjectFace(SLObjectInfo sLObjectInfo, int i, float f, float f2, float f3, float f4, float f5, float f6, float f7,
            float nx, float ny, float nz, float bx, float by, float bz,
            float gx, float gy, float gz) {
        Intrinsics.checkNotNullParameter(sLObjectInfo, "sLObjectInfo");
        /* BUILD 9.201: @touchall/@touchworld/
         * @touchhud/@touchattach/@fartouch. */
        try {
            if (this.modules != null) {
                boolean hud9201 = sLObjectInfo
                        .getAttachmentID() >= 31
                        && sLObjectInfo.getAttachmentID()
                                <= 38;
                double dist9201 = 0.0;
                try {
                    com.lumiyaviewer.lumiya.slproto.types
                            .LLVector3 ap = this.modules
                            .getAvatarControl()
                            .getAgentPosition()
                            .getPosition();
                    com.lumiyaviewer.lumiya.slproto.types
                            .LLVector3 op = sLObjectInfo
                            .getAbsolutePosition();
                    double dx = ap.getX() - op.getX();
                    double dy = ap.getY() - op.getY();
                    double dz = ap.getZ() - op.getZ();
                    dist9201 = Math.sqrt(dx * dx + dy * dy
                            + dz * dz);
                } catch (Exception ignored) {
                }
                if (!this.modules.getRlvController()
                        .canTouch9201(sLObjectInfo.getId(),
                                hud9201,
                                sLObjectInfo.isMyAttachment(),
                                sLObjectInfo.getIsAttachment()
                                        && !sLObjectInfo
                                                .isMyAttachment(),
                                false, dist9201)) {
                    return;
                }
            }
        } catch (Exception ignored) {
        }
        Debug.Printf("Touch: Object %d, face %d, pos (%f, %f, %f), uv (%f, %f)", Integer.valueOf(sLObjectInfo.getLocalID()), Integer.valueOf(i), Float.valueOf(f), Float.valueOf(f2), Float.valueOf(f3), Float.valueOf(f4), Float.valueOf(f5));
        ObjectGrab objectGrab = new ObjectGrab();
        objectGrab.AgentData_Field.AgentID = getCircuitInfo().agentID;
        objectGrab.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        objectGrab.ObjectData_Field.LocalID = sLObjectInfo.getLocalID();
        objectGrab.ObjectData_Field.GrabOffset = new LLVector3(gx, gy, gz);
        ObjectGrab.SurfaceInfo surfaceInfo = new ObjectGrab.SurfaceInfo();
        surfaceInfo.FaceIndex = i;
        surfaceInfo.Position = new LLVector3(f, f2, f3);
        surfaceInfo.UVCoord = new LLVector3(f4, f5, 0.0f);
        surfaceInfo.STCoord = new LLVector3(f6, f7, 0.0f);
        surfaceInfo.Normal = new LLVector3(nx, ny, nz);
        surfaceInfo.Binormal = new LLVector3(bx, by, bz);
        objectGrab.SurfaceInfo_Fields.add(surfaceInfo);
        objectGrab.setReliable(true);
        SendMessage(objectGrab);
        ObjectDeGrab objectDeGrab = new ObjectDeGrab();
        objectDeGrab.AgentData_Field.AgentID = getCircuitInfo().agentID;
        objectDeGrab.AgentData_Field.SessionID = getCircuitInfo().sessionID;
        objectDeGrab.ObjectData_Field.LocalID = sLObjectInfo.getLocalID();
        ObjectDeGrab.SurfaceInfo deSurface = new ObjectDeGrab.SurfaceInfo();
        deSurface.FaceIndex = i;
        deSurface.Position = new LLVector3(f, f2, f3);
        deSurface.UVCoord = new LLVector3(f4, f5, 0.0f);
        deSurface.STCoord = new LLVector3(f6, f7, 0.0f);
        deSurface.Normal = new LLVector3(nx, ny, nz);
        deSurface.Binormal = new LLVector3(bx, by, bz);
        objectDeGrab.SurfaceInfo_Fields.add(deSurface);
        objectDeGrab.setReliable(true);
        SendMessage(objectDeGrab);
    }

    public final void TryWakeUp() {
        try {
            getSelector().wakeup();
        } catch (Exception e) {
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLCircuit
    public void setBackgroundState(boolean inBackground) {
        super.setBackgroundState(inBackground);
        if (inBackground) {
            if (!this.agentPaused) {
                DoAgentPause();
                return;
            }
            return;
        }
        UnpauseAgent();
    }

    public final void SynchronizeChatHistory() {
        try {
            RetrieveInstantMessages retrieveIMs = new RetrieveInstantMessages();
            retrieveIMs.AgentData_Field.AgentID = getCircuitInfo().agentID;
            retrieveIMs.AgentData_Field.SessionID = getCircuitInfo().sessionID;
            retrieveIMs.setReliable(true);
            SendMessage(retrieveIMs);
            Debug.Log("SynchronizeChatHistory: Sent RetrieveInstantMessages request on foreground resumption");
        } catch (Exception e) {
            Debug.Warning(e);
        }
    }

    public final void UnpauseAgent() {
        this.lastVisibleActivities = System.currentTimeMillis();
        if (this.agentPaused) {
            DoAgentResume();
        }
        if (getBackgroundStateField()) {
            super.setBackgroundState(false);
            SynchronizeChatHistory();
        }
    }

    public final LLVector3d getAgentGlobalPosition() {
        if (this.modules == null) {
            return null;
        }
        LLVector3 position = this.modules.getAvatarControl().getAgentPosition().getPosition();
        int i = (int) ((this.regionHandle >> 32) & 4294967295L);
        int i2 = (int) (this.regionHandle & 4294967295L);
        LLVector3d lLVector3d = new LLVector3d();
        lLVector3d.x = i + position.getX();
        lLVector3d.y = i2 + position.getY();
        lLVector3d.z = position.getZ();
        return lLVector3d;
    }

    public final String getAgentSLURL() {
        if (this.modules == null || !Objects.equal(this.authReply.loginURL, "https://login.agni.lindenlab.com/cgi-bin/login.cgi") || this.regionName == null) {
            return null;
        }
        LLVector3 position = this.modules.getAvatarControl().getAgentPosition().getPosition();
        try {
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str = String.format("https://maps.secondlife.com/secondlife/%s/%d/%d/%d", Arrays.copyOf(new Object[]{URLEncoder.encode(this.regionName, "UTF-8"), Integer.valueOf((int) position.getX()), Integer.valueOf((int) position.getY()), Integer.valueOf((int) position.getZ())}, 4));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            return str;
        } catch (UnsupportedEncodingException e) {
            return null;
        }
    }

    public final UUID getAgentUUID() {
        return this.agentUUID;
    }

    public final SLCaps getCaps() {
        return this.caps;
    }

    public final boolean getIsEstateManager() {
        return this.isEstateManager;
    }

    public final ChatterID getLocalChatterID() {
        return this.localChatterID;
    }

    public final SLModules getModules() {
        return this.modules;
    }

    public final SLObjectProfileData getObjectProfile(int i) {
        SLObjectInfo objectInfo = getGridConn().parcelInfo.getObjectInfo(i);
        if (objectInfo == null) {
            return null;
        }
        SLObjectProfileData create = SLObjectProfileData.INSTANCE.create(objectInfo);
        if (!create.name().isPresent() && !objectInfo.getIsDead()) {
            RequestObjectName(objectInfo);
        }
        return create;
    }

    public final long getRegionHandle() {
        return this.regionHandle;
    }

    public final String getRegionName() {
        return this.regionName;
    }

    /* Build 8.2-diag (voice parity audit round 2): the region ID
       itself, set from RegionHandshake above. SLVoice's spatial
       channel derivation needs it for the reference's test
       (channel_uri == regionID means the estate channel); until now
       the field had no accessor, which is how the any-bare-UUID-is-
       estate derivation shipped in 7.9. */
    public final UUID getRegionID() {
        return this.regionID;
    }

    public final UUID getSessionID() {
        return getCircuitInfo().sessionID;
    }

    public final boolean isUserTyping(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        /* BUILD 9.171: expiring Typing9171 state is
         * the truth (a lost stop cannot stick the
         * icon); the legacy set is the fallback. */
        try {
            return com.lumiyaviewer.lumiya.slproto.chat
                    .Typing9171.imTyping9171(uuid,
                            System.currentTimeMillis());
        } catch (Throwable t) {
            return this.typingUsers.contains(uuid);
        }
    }

    public final void processMyAttachmentUpdate(SLObjectInfo sLObjectInfo) {
        if (sLObjectInfo != null && !sLObjectInfo.getNameKnown() && !sLObjectInfo.getIsDead()) {
            RequestObjectName(sLObjectInfo);
        }
        SLModules modules = getModules();
        Intrinsics.checkNotNull(modules);
        modules.getAvatarAppearance().UpdateMyAttachments();
    }

    public final void sendTypingNotify(UUID uuid, boolean z) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        SendInstantMessage(uuid, "", z ? 41 : 42);
    }

    /* BUILD 9.171: own nearby-chat typing
     * (Firestorm LLAgent startTyping/stopTyping):
     * ChatFromViewer type 4/5 on channel 0 plus
     * the typing animation request. Fail-open. */
    public final void sendLocalTypingNotify9171(
            boolean start) {
        try {
            ChatFromViewer chatFromViewer =
                    new ChatFromViewer();
            chatFromViewer.AgentData_Field.AgentID =
                    getCircuitInfo().agentID;
            chatFromViewer.AgentData_Field.SessionID =
                    getCircuitInfo().sessionID;
            chatFromViewer.ChatData_Field.Channel = 0;
            chatFromViewer.ChatData_Field.Type =
                    start ? 4 : 5;
            chatFromViewer.ChatData_Field.Message =
                    SLMessage.INSTANCE
                            .stringToVariableUTF("");
            chatFromViewer.setReliable(true);
            SendMessage(chatFromViewer);
            SLModules modules = getModules();
            if (modules != null
                    && modules.getAvatarControl()
                            != null) {
                modules.getAvatarControl()
                        .sendTypingAnimation9171(start);
            }
        } catch (Throwable ignored) {
        }
    }
    /* BUILD 9.182 Create: rez a basic prim in
     * front of the avatar (Firestorm
     * lltoolplacer.cpp addObject: reliable
     * ObjectAdd, PCode volume, wood material,
     * FLAGS_CREATE_SELECTED, 0.5 m scale; sphere/
     * torus/ring rotated 90 degrees about Y).
     * BypassRaycast places it at RayEnd exactly
     * (Firestorm bypasses when the pick hit land;
     * here the point is computed in front of the
     * avatar, so there is nothing to raycast).
     * Fail-open: false on any problem, sim alert
     * explains a no-build refusal. */
    public final boolean createPrim9182(int type,
            float startX, float startY, float startZ,
            float endX, float endY, float endZ) {
        /* BUILD 9.201: @rez=n blocks Create too. */
        try {
            if (this.modules != null && !this.modules
                    .getRlvController().canRez9201()) {
                return false;
            }
        } catch (Exception ignored) {
        }
        try {
            if (type < 0 || type >= com.lumiyaviewer
                    .lumiya.render.Perf9182
                    .PRIM_NAMES9182.length
                    || !com.lumiyaviewer.lumiya.render
                            .Perf9183
                            .finitePoint9183(
                                    startX, startY,
                                    startZ)
                    || !com.lumiyaviewer.lumiya.render
                            .Perf9183
                            .finitePoint9183(
                                    endX, endY,
                                    endZ)) {
                return false;
            }
            endX = com.lumiyaviewer.lumiya.render
                    .Perf9183.clampRezCoord9183(endX);
            endY = com.lumiyaviewer.lumiya.render
                    .Perf9183.clampRezCoord9183(endY);
            endZ = com.lumiyaviewer.lumiya.render
                    .Perf9183.clampRezZ9183(endZ);
            com.lumiyaviewer.lumiya.slproto.messages
                    .ObjectAdd msg =
                    new com.lumiyaviewer.lumiya.slproto
                            .messages.ObjectAdd();
            msg.AgentData_Field.AgentID =
                    getCircuitInfo().agentID;
            msg.AgentData_Field.SessionID =
                    getCircuitInfo().sessionID;
            /* BUILD 9.183: group choice mirrors the
             * working inventory rez (RezObject
             * above), not the active group
             * unconditionally: on group-owned land
             * the prim must be set to the parcel
             * group (when a member) or the sim
             * refuses placement every time -- the
             * 9.182 repeated FailedToPlaceObject. */
            msg.AgentData_Field.GroupID =
                    rezGroupID9183();
            com.lumiyaviewer.lumiya.slproto.messages
                    .ObjectAdd.ObjectData o =
                    msg.ObjectData_Field;
            o.PCode = 9; /* LL_PCODE_VOLUME */
            o.Material = 0; /* LL_MCODE_WOOD */
            o.AddFlags = 2; /* CREATE_SELECTED */
            o.PathCurve = com.lumiyaviewer.lumiya
                    .render.Perf9182
                    .PRIM_PATH9182[type];
            o.ProfileCurve = com.lumiyaviewer.lumiya
                    .render.Perf9182
                    .PRIM_PROFILE9182[type];
            o.PathBegin = 0;
            o.PathEnd = 0;
            o.PathScaleX = com.lumiyaviewer.lumiya
                    .render.Perf9182.pathScaleByte9182(
                            com.lumiyaviewer.lumiya
                                    .render.Perf9182
                                    .PRIM_RATIO_X9182
                                            [type]);
            o.PathScaleY = com.lumiyaviewer.lumiya
                    .render.Perf9182.pathScaleByte9182(
                            com.lumiyaviewer.lumiya
                                    .render.Perf9182
                                    .PRIM_RATIO_Y9182
                                            [type]);
            o.PathShearX = com.lumiyaviewer.lumiya
                    .render.Perf9182.shearByte9182(
                            com.lumiyaviewer.lumiya
                                    .render.Perf9182
                                    .PRIM_SHEAR_X9182
                                            [type]);
            o.PathShearY = 0;
            o.PathTwist = 0;
            o.PathTwistBegin = 0;
            o.PathRadiusOffset = 0;
            o.PathTaperX = 0;
            o.PathTaperY = 0;
            o.PathRevolutions = 0;
            o.PathSkew = 0;
            o.ProfileBegin = 0;
            o.ProfileEnd = 0;
            o.ProfileHollow = com.lumiyaviewer.lumiya
                    .render.Perf9182.hollowShort9182(
                            com.lumiyaviewer.lumiya
                                    .render.Perf9182
                                    .PRIM_HOLLOW9182
                                            [type]);
            o.BypassRaycast = 1;
            /* BUILD 9.185: RayStart == RayEnd ==
             * placement point (Firestorm chatbar
             * rezplat shape). 9.184 started the
             * ray at the avatar centre; that
             * segment passes through the avatar
             * and its worn linksets and can hit
             * skybox furniture/walls, and the
             * sim refused placement (alert len
             * 64 = FailedToPlaceObject, watcher
             * seenNew=0). Firestorm's placer
             * starts at the camera, never inside
             * the avatar. startX/Y/Z are kept in
             * the signature for the caller. */
            o.RayStart = new com.lumiyaviewer.lumiya
                    .slproto.types.LLVector3(
                            endX, endY, endZ);
            o.RayEnd = new com.lumiyaviewer.lumiya
                    .slproto.types.LLVector3(
                            endX, endY, endZ);
            o.RayTargetID = com.lumiyaviewer.lumiya
                    .utils.UUIDPool.ZeroUUID;
            /* BUILD 9.184: Firestorm ObjectAdd
             * parity (lltoolplacer addObject and
             * chatbar rezplat both send
             * RayEndIsIntersection=false even
             * with BypassRaycast=1). 9.183 copied
             * true from the inventory RezObject
             * message, a different handler; the
             * 9.183 scan then showed 4 creates,
             * 4 watcher timeouts and no sim alert
             * at all. */
            o.RayEndIsIntersection =
                    com.lumiyaviewer.lumiya.render
                            .Perf9184
                            .RAY_END_IS_INTERSECTION_9184;
            o.Scale = new com.lumiyaviewer.lumiya
                    .slproto.types.LLVector3(
                            0.5f, 0.5f, 0.5f);
            o.Rotation = com.lumiyaviewer.lumiya
                    .render.Perf9182
                    .PRIM_ROT_Y9182[type]
                    ? new com.lumiyaviewer.lumiya
                            .slproto.types
                            .LLQuaternion(
                                    0f, 0.7071068f, 0f,
                                    0.7071068f)
                    : new com.lumiyaviewer.lumiya
                            .slproto.types
                            .LLQuaternion(
                                    0f, 0f, 0f, 1f);
            o.State = 0;
            msg.setReliable(true);
            SendMessage(msg);
            com.lumiyaviewer.lumiya.render.Perf9185
                    .attempts9185++;
            com.lumiyaviewer.lumiya.render.Perf9185
                    .lastType9185 = type;
            com.lumiyaviewer.lumiya.render.Perf9185
                    .lastEndXMilli9185 =
                    Math.round(endX * 1000f);
            com.lumiyaviewer.lumiya.render.Perf9185
                    .lastEndYMilli9185 =
                    Math.round(endY * 1000f);
            com.lumiyaviewer.lumiya.render.Perf9185
                    .lastEndZMilli9185 =
                    Math.round(endZ * 1000f);
            com.lumiyaviewer.lumiya.render.Perf9185
                    .lastOutcome9185 = 1;
            com.lumiyaviewer.lumiya.render.Perf9182
                    .createRez9182++;
            com.lumiyaviewer.lumiya.render.Perf9183
                    .createSent9183++;
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /* BUILD 9.182: snapshot of known object local
     * IDs before a Create, so the watcher can
     * recognise the newly rezzed prim. */
    public final java.util.Set<Integer>
            objectLocalIDs9182() {
        java.util.Set<Integer> out =
                new java.util.HashSet<>();
        try {
            for (com.lumiyaviewer.lumiya.slproto
                    .objects.SLObjectInfo o
                    : getGridConn().parcelInfo
                            .allObjectsNearby
                            .values()) {
                if (o != null) {
                    out.add(o.getLocalID());
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    /* BUILD 9.182: the prim a Create just rezzed:
     * new since the snapshot, owned by the agent,
     * a rezzed root near the rez point. Null
     * until it arrives (or if the sim refused).
     * BUILD 9.184: owner may still be unknown
     * when the prim is first seen and the sim
     * may snap placement beyond the old 3 m
     * radius, so accept owner me-or-unknown
     * within 5 m and count rejection reasons
     * (Perf9184) -- a watcher timeout alone
     * never proved sim refusal. */
    public final com.lumiyaviewer.lumiya.slproto
            .objects.SLObjectInfo findCreatedPrim9182(
                    java.util.Set<Integer> known,
                    float x, float y, float z) {
        try {
            UUID me = getCircuitInfo().agentID;
            com.lumiyaviewer.lumiya.slproto.objects
                    .SLObjectInfo best = null;
            /* BUILD 9.185: own prim accepted
             * within 10 m (snap/physics push),
             * unknown owner within 5 m;
             * supersedes watcherAccept9184. */
            float bestDist = 100f;
            boolean bestUnknown = false;
            for (com.lumiyaviewer.lumiya.slproto
                    .objects.SLObjectInfo o
                    : getGridConn().parcelInfo
                            .allObjectsNearby
                            .values()) {
                if (o == null || o.isAvatar()
                        || o.getParentID() != 0
                        || o.getIsAttachment()
                        || (known != null && known
                                .contains(
                                        o.getLocalID()))) {
                    continue;
                }
                boolean firstSeen9184 =
                        com.lumiyaviewer.lumiya
                                .render.Perf9184
                                .firstSeen9184(
                                        o.getLocalID());
                if (firstSeen9184) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9184
                            .watcherSeenNew9184++;
                }
                UUID owner = o.getOwnerUUID();
                boolean ownerUnknown = owner == null
                        || owner.equals(
                                UUIDPool.ZeroUUID);
                boolean ownerIsMe = me != null
                        && me.equals(owner);
                com.lumiyaviewer.lumiya.slproto.types
                        .LLVector3 pos =
                        o.getAbsolutePosition();
                if (pos == null) {
                    continue;
                }
                float dx = pos.getX() - x;
                float dy = pos.getY() - y;
                float dz = pos.getZ() - z;
                float d = dx * dx + dy * dy
                        + dz * dz;
                if (!com.lumiyaviewer.lumiya.render
                        .Perf9185.watcherAccept9185(
                                ownerIsMe,
                                ownerUnknown, d)) {
                    if (!firstSeen9184) {
                        continue;
                    }
                    if (!ownerIsMe
                            && !ownerUnknown) {
                        com.lumiyaviewer.lumiya
                                .render.Perf9184
                                .watcherRejectedOwner9184++;
                    } else {
                        com.lumiyaviewer.lumiya
                                .render.Perf9184
                                .watcherRejectedFar9184++;
                    }
                    continue;
                }
                if (d < bestDist) {
                    bestDist = d;
                    best = o;
                    bestUnknown = ownerUnknown;
                }
            }
            if (best != null) {
                com.lumiyaviewer.lumiya.render
                        .Perf9184
                        .watcherAccepted9184++;
                if (bestUnknown) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9184
                            .watcherAcceptedUnknownOwner9184++;
                }
            }
            return best;
        } catch (Throwable t) {
            return null;
        }
    }

    /* BUILD 9.183: group to rez a prim under,
     * same decision as the working inventory
     * rez (RezObject): parcel group on
     * group-owned land when a member, no group
     * when the parcel group is not ours, else
     * the active group. Zero UUID for none. */
    private UUID rezGroupID9183() {
        try {
            CurrentLocationInfo info =
                    this.userManager != null
                    ? this.userManager
                            .getCurrentLocationInfoSnapshot()
                    : null;
            ParcelData parcel = info != null
                    ? info.getParcelDataValue()
                    : null;
            UUID parcelGroup = parcel != null
                    && parcel.getIsGroupOwnedField()
                    ? parcel.getOwnerID() : null;
            boolean parcelKnown = parcelGroup != null
                    && !parcelGroup.equals(
                            UUIDPool.ZeroUUID);
            boolean member = false;
            if (parcelKnown && this.userManager != null
                    && this.userManager.getChatterList()
                            != null
                    && this.userManager.getChatterList()
                            .getGroupManager() != null) {
                AvatarGroupList groups =
                        this.userManager
                                .getChatterList()
                                .getGroupManager()
                                .getAvatarGroupList();
                member = groups != null
                        && groups.Groups
                                .containsKey(
                                        parcelGroup);
            }
            UUID active = getActiveGroupID();
            int choice = com.lumiyaviewer.lumiya
                    .render.Perf9183
                    .rezGroupChoice9183(
                            parcelGroup != null,
                            parcelKnown, member,
                            active != null);
            com.lumiyaviewer.lumiya.render
                    .Perf9184.lastGroupChoice9184 =
                    choice;
            com.lumiyaviewer.lumiya.render
                    .Perf9184
                    .lastParcelGroupOwned9184 =
                    parcelGroup != null ? 1 : 0;
            com.lumiyaviewer.lumiya.render
                    .Perf9184.lastParcelMember9184 =
                    member ? 1 : 0;
            com.lumiyaviewer.lumiya.render
                    .Perf9184.lastActiveGroup9184 =
                    active != null ? 1 : 0;
            if (choice == 1) {
                return parcelGroup;
            }
            if (choice == 2) {
                return active;
            }
        } catch (Throwable ignored) {
        }
        return UUIDPool.ZeroUUID;
    }

    /* BUILD 9.183: (re)select the whole linkset
     * immediately before a colour/texture
     * ObjectImage. The sim acts on the agent's
     * selection (Firestorm holds the selection
     * for the whole Texture-tab session); a pick
     * change since Edit opened could have
     * dropped the root, and the children were
     * never selected at all in 9.182. Root stays
     * the held pick so transient name-batch
     * deselect cannot drop it. */
    public final void selectPrims9183(
            java.util.List<Integer> localIDs,
            int rootLocalID) {
        try {
            if (localIDs == null
                    || localIDs.isEmpty()) {
                return;
            }
            if (rootLocalID != 0) {
                noteUserPickedLocalID(rootLocalID);
            }
            ObjectSelect select = new ObjectSelect();
            select.AgentData_Field.AgentID =
                    getCircuitInfo().agentID;
            select.AgentData_Field.SessionID =
                    getCircuitInfo().sessionID;
            for (Integer id : localIDs) {
                if (id == null
                        || id.intValue() == 0) {
                    continue;
                }
                ObjectSelect.ObjectData data =
                        new ObjectSelect.ObjectData();
                data.ObjectLocalID = id.intValue();
                select.ObjectData_Fields.add(data);
                this.simSelectedLocalIDs.add(id);
            }
            if (select.ObjectData_Fields.isEmpty()) {
                return;
            }
            select.setReliable(true);
            SendMessage(select);
            /* BUILD 9.187 ring. */
            com.lumiyaviewer.lumiya.render.Perf9187
                    .selectSends9187++;
            com.lumiyaviewer.lumiya.render.Perf9187
                    .watchLocalID9187 = rootLocalID;
            com.lumiyaviewer.lumiya.render.Perf9187
                    .ring9187("select", rootLocalID,
                            "ids=" + localIDs);
            /* BUILD 9.186: hold the whole linkset,
             * not just the picked root. */
            holdSelection9186(localIDs);
        } catch (Throwable ignored) {
        }
    }

    /* BUILD 9.182 colour/texture: one reliable
     * ObjectImage for the edit root prim, media
     * URL preserved by the caller. Firestorm
     * llpaneltexture sendTexture parity.
     * BUILD 9.183: MediaURL is the
     * NUL-terminated variable string every
     * other Phoenix sender uses
     * (stringToVariableUTF); 9.182 sent raw
     * bytes, length 0 when empty. */
    public final boolean applyObjectImage9182(
            int localID, String mediaURL,
            byte[] textureEntry) {
        try {
            if (localID == 0 || textureEntry == null
                    || textureEntry.length == 0) {
                return false;
            }
            com.lumiyaviewer.lumiya.slproto.messages
                    .ObjectImage msg =
                    new com.lumiyaviewer.lumiya.slproto
                            .messages.ObjectImage();
            msg.AgentData_Field.AgentID =
                    getCircuitInfo().agentID;
            msg.AgentData_Field.SessionID =
                    getCircuitInfo().sessionID;
            com.lumiyaviewer.lumiya.slproto.messages
                    .ObjectImage.ObjectData o =
                    new com.lumiyaviewer.lumiya.slproto
                            .messages.ObjectImage
                            .ObjectData();
            o.ObjectLocalID = localID;
            /* BUILD 9.186: Firestorm sendTEUpdate
             * packs MediaURL NULL (zero-length
             * variable) when the prim has no
             * media; Phoenix sent a one-byte NUL
             * string. A real URL stays
             * NUL-terminated. */
            o.MediaURL = com.lumiyaviewer.lumiya
                    .render.Perf9186
                    .mediaURLBytes9186(mediaURL);
            o.TextureEntry = textureEntry;
            msg.ObjectData_Fields.add(o);
            msg.setReliable(true);
            /* BUILD 9.187: ack/timeout evidence
             * -- an acked ObjectImage reached
             * and parsed at the sim, so a revert
             * after ack is a semantic reject,
             * not a lost packet. */
            final int imageLocalID9187 = localID;
            final int imageTeLen9187 =
                    textureEntry.length;
            msg.setEventListener(
                    new SLMessageEventListener() {
                @Override
                public void onMessageAcknowledged(
                        SLMessage message) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9187
                            .imageAcks9187++;
                    com.lumiyaviewer.lumiya.render
                            .Perf9187.ring9187(
                                    "imageAck",
                                    imageLocalID9187,
                                    "teLen="
                                    + imageTeLen9187);
                }

                @Override
                public void onMessageTimeout(
                        SLMessage message) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9187
                            .imageTimeouts9187++;
                    com.lumiyaviewer.lumiya.render
                            .Perf9187.ring9187(
                                    "imageTimeout",
                                    imageLocalID9187,
                                    "teLen="
                                    + imageTeLen9187);
                }
            });
            SendMessage(msg);
            com.lumiyaviewer.lumiya.render.Perf9187
                    .watchLocalID9187 = localID;
            com.lumiyaviewer.lumiya.render.Perf9187
                    .ring9187("image", localID,
                            "teLen="
                            + textureEntry.length
                            + " mediaLen="
                            + o.MediaURL.length);
            com.lumiyaviewer.lumiya.render.Perf9186
                    .packets9186++;
            if (o.MediaURL.length == 0) {
                com.lumiyaviewer.lumiya.render
                        .Perf9186.mediaEmpty9186++;
            } else {
                com.lumiyaviewer.lumiya.render
                        .Perf9186.mediaPresent9186++;
            }
            com.lumiyaviewer.lumiya.render.Perf9186
                    .lastLocalID9186 = localID;
            com.lumiyaviewer.lumiya.render.Perf9186
                    .lastTeLen9186 =
                    textureEntry.length;
            com.lumiyaviewer.lumiya.render.Perf9186
                    .lastMediaLen9186 =
                    o.MediaURL.length;
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

}
