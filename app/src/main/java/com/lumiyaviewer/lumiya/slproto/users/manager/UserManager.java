package com.lumiyaviewer.lumiya.slproto.users.manager;

import kotlin.text.KtTextDefaults;

import android.database.Cursor;
import androidx.preference.PreferenceManager;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Table;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.dao.ChatMessageDao;
import com.lumiyaviewer.lumiya.dao.Chatter;
import com.lumiyaviewer.lumiya.dao.ChatterDao;
import com.lumiyaviewer.lumiya.dao.DaoManager;
import com.lumiyaviewer.lumiya.dao.DaoSession;
import com.lumiyaviewer.lumiya.dao.User;
import com.lumiyaviewer.lumiya.dao.UserDao;
import com.lumiyaviewer.lumiya.dao.UserName;
import com.lumiyaviewer.lumiya.dao.UserPic;
import com.lumiyaviewer.lumiya.dao.UserPicDao;
import com.lumiyaviewer.lumiya.data.repository.UserPicRepositoryAdapter;
import com.lumiyaviewer.lumiya.data.room.LumiyaRoomDatabase;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.react.OpportunisticExecutor;
import com.lumiyaviewer.lumiya.react.RateLimitRequestHandler;
import com.lumiyaviewer.lumiya.react.RequestProcessor;
import com.lumiyaviewer.lumiya.react.RequestQueue;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.SubscriptionDataPool;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleDataPool;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearable;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearableType;
import com.lumiyaviewer.lumiya.slproto.messages.AgentDataUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarNotesReply;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarPicksReply;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarPropertiesReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupProfileReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupRoleDataReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupTitlesReply;
import com.lumiyaviewer.lumiya.slproto.messages.ParcelInfoReply;
import com.lumiyaviewer.lumiya.slproto.messages.PickInfoReply;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.modules.SLMinimap;
import com.lumiyaviewer.lumiya.slproto.modules.groups.AvatarGroupList;
import com.lumiyaviewer.lumiya.slproto.modules.mutelist.MuteListEntry;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.SLMessageResponseCacher;
import com.lumiyaviewer.lumiya.slproto.users.SerializableResponseCacher;
import com.lumiyaviewer.lumiya.slproto.users.events.EventUserInfoChanged;
import com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetResponseCacher;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.utils.StringUtils;
import com.lumiyaviewer.lumiya.utils.reqset.WeakPriorityRequestSet;
import com.lumiyaviewer.lumiya.voice.common.messages.VoiceAudioProperties;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChatInfo;
import de.greenrobot.dao.query.Query;
import de.greenrobot.dao.query.WhereCondition;
import java.io.File;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: UserManager.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000ª\u0003\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u000f\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0013\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0012\n\u0002\b\u001e\b\u0016\u0018\u0000 Ë\u00012\u00020\u0001:\u0002Ë\u0001B\u000f\b\u0012\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u000e\u0010y\u001a\u00020z2\u0006\u0010{\u001a\u00020=J\u0010\u0010|\u001a\u00020z2\b\u0010}\u001a\u0004\u0018\u00010\u0007J\b\u0010~\u001a\u0004\u0018\u00010\u0007J\u0012\u0010\u007f\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\r0\fJ\u0007\u0010\u0080\u0001\u001a\u00020\u000fJ\u0013\u0010\u0081\u0001\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00120\u0011J\u0013\u0010\u0082\u0001\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00140\fJ\u0013\u0010\u0083\u0001\u001a\u000e\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020\u00170\fJ\u0013\u0010\u0084\u0001\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00190\fJ\u0013\u0010\u0085\u0001\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u001b0\fJ\u0007\u0010\u0086\u0001\u001a\u00020\u001dJ\u0013\u0010\u0087\u0001\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u0002050\fJ\u0013\u0010\u0088\u0001\u001a\u0004\u0018\u00010=2\b\u0010\u0089\u0001\u001a\u00030\u008a\u0001J\u0007\u0010\u008b\u0001\u001a\u00020\u001fJ\u0011\u0010\u008c\u0001\u001a\u00020\n2\b\u0010\u008d\u0001\u001a\u00030\u008e\u0001J\u0007\u0010\u008f\u0001\u001a\u00020!J\u0007\u0010\u0090\u0001\u001a\u00020#J\u0014\u0010\u0091\u0001\u001a\u000f\u0012\u0004\u0012\u00020D\u0012\u0004\u0012\u00020'0\u0092\u0001J\t\u0010\u0093\u0001\u001a\u0004\u0018\u00010'J\u0007\u0010\u0094\u0001\u001a\u00020)J\b\u0010\u0095\u0001\u001a\u00030\u0096\u0001J\b\u0010\u0097\u0001\u001a\u00030\u0096\u0001J\u0007\u0010\u0098\u0001\u001a\u00020-J\u0013\u0010\u0099\u0001\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u0002070\fJ\u0013\u0010\u009a\u0001\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u0002090\fJ\u0007\u0010\u009b\u0001\u001a\u00020;J\r\u0010\u009c\u0001\u001a\b\u0012\u0004\u0012\u00020?0&J\r\u0010\u009d\u0001\u001a\b\u0012\u0004\u0012\u00020A0&J\u0007\u0010\u009e\u0001\u001a\u00020JJ\u0007\u0010\u009f\u0001\u001a\u00020LJ\u0007\u0010 \u0001\u001a\u00020PJ\u0007\u0010¡\u0001\u001a\u00020RJ\u0007\u0010¢\u0001\u001a\u00020HJ\u0011\u0010£\u0001\u001a\u0002022\b\u0010\u008d\u0001\u001a\u00030\u008e\u0001J%\u0010£\u0001\u001a\u0002022\u0006\u0010\u0002\u001a\u00020\u00032\t\u0010¤\u0001\u001a\u0004\u0018\u00010q2\t\u0010¥\u0001\u001a\u0004\u0018\u00010qJ\u0007\u0010¦\u0001\u001a\u00020TJ\u0007\u0010§\u0001\u001a\u00020\u0003J\u0013\u0010¨\u0001\u001a\u000e\u0012\u0004\u0012\u00020D\u0012\u0004\u0012\u00020W0CJ\u0014\u0010©\u0001\u001a\u000f\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\\0ª\u0001J\r\u0010«\u0001\u001a\b\u0012\u0004\u0012\u00020\u00030YJ\u0014\u0010¬\u0001\u001a\u000f\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\\0\u0092\u0001J\u0014\u0010\u00ad\u0001\u001a\u0005\u0018\u00010®\u00012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003J\u0007\u0010¯\u0001\u001a\u00020_J\u0014\u0010°\u0001\u001a\u000f\u0012\u0004\u0012\u00020D\u0012\u0004\u0012\u00020g0\u0092\u0001J\u0014\u0010±\u0001\u001a\u000f\u0012\u0004\u0012\u00020D\u0012\u0004\u0012\u00020i0\u0092\u0001J\u0014\u0010²\u0001\u001a\u000f\u0012\u0004\u0012\u00020g\u0012\u0004\u0012\u00020l0\u0092\u0001J\u0014\u0010³\u0001\u001a\u000f\u0012\u0004\u0012\u00020D\u0012\u0004\u0012\u00020n0\u0092\u0001J\u0019\u0010´\u0001\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020q0p0&J\u001f\u0010µ\u0001\u001a\u001a\u0012\u0016\u0012\u0014\u0012\u0004\u0012\u00020w\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020x0v0&J\u0010\u0010¶\u0001\u001a\u00020n2\u0007\u0010·\u0001\u001a\u00020gJ\u0010\u0010¸\u0001\u001a\u00020n2\u0007\u0010·\u0001\u001a\u00020gJ\u0018\u0010B\u001a\u0014\u0012\u0004\u0012\u00020D\u0012\n\u0012\b\u0012\u0004\u0012\u00020F0E0CJ\u0012\u0010M\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020N0\fJ\u0011\u0010¹\u0001\u001a\u00020z2\b\u0010}\u001a\u0004\u0018\u00010\u0007J\u0019\u0010º\u0001\u001a\u00020z2\u0007\u0010·\u0001\u001a\u00020g2\u0007\u0010»\u0001\u001a\u00020nJ\u0010\u0010¼\u0001\u001a\u00020z2\u0007\u0010½\u0001\u001a\u00020'J\u000f\u0010¾\u0001\u001a\u00020z2\u0006\u0010\u0002\u001a\u00020\u0003J\u001b\u0010¿\u0001\u001a\u00020z2\b\u0010\u0002\u001a\u0004\u0018\u00010\u00032\b\u0010À\u0001\u001a\u00030®\u0001J\u0010\u0010Á\u0001\u001a\u00020z2\u0007\u0010·\u0001\u001a\u00020gJ\u0010\u0010Â\u0001\u001a\u00020z2\u0007\u0010Ã\u0001\u001a\u00020iJ\u0019\u0010Ä\u0001\u001a\u00020z2\u0007\u0010·\u0001\u001a\u00020g2\u0007\u0010Å\u0001\u001a\u00020lJ\u0010\u0010Æ\u0001\u001a\u00020z2\u0007\u0010Ç\u0001\u001a\u00020nJ%\u0010È\u0001\u001a\u00020z2\u0006\u0010\u0002\u001a\u00020\u00032\t\u0010¤\u0001\u001a\u0004\u0018\u00010q2\t\u0010¥\u0001\u001a\u0004\u0018\u00010qJ.\u0010È\u0001\u001a\u00020z2\u0006\u0010\u0002\u001a\u00020\u00032\t\u0010¤\u0001\u001a\u0004\u0018\u00010q2\t\u0010¥\u0001\u001a\u0004\u0018\u00010q2\u0007\u0010»\u0001\u001a\u00020nJ\u0019\u0010É\u0001\u001a\u0014\u0012\u0004\u0012\u00020D\u0012\n\u0012\b\u0012\u0004\u0012\u00020s0E0CJ\r\u0010Ê\u0001\u001a\b\u0012\u0004\u0012\u00020\u00030&R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\r0\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00120\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0013\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00140\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0015\u001a\u000e\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020\u00170\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0018\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00190\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u001a\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u001b0\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u001dX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\u001fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020!X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020#X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020\u0001X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010%\u001a\b\u0012\u0004\u0012\u00020'0&X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020)X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010*\u001a\u00020+X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010,\u001a\u00020-X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010.\u001a\b\u0012\u0004\u0012\u00020\n0\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010/\u001a\b\u0012\u0004\u0012\u0002000\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u00101\u001a\b\u0012\u0004\u0012\u0002020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u00103\u001a\b\u0012\u0004\u0012\u0002020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u00104\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u0002050\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u00106\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u0002070\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u00108\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u0002090\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010:\u001a\u00020;X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010<\u001a\b\u0012\u0004\u0012\u00020=0\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010>\u001a\b\u0012\u0004\u0012\u00020?0&X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010@\u001a\b\u0012\u0004\u0012\u00020A0&X\u0082\u000e¢\u0006\u0002\n\u0000R \u0010B\u001a\u0014\u0012\u0004\u0012\u00020D\u0012\n\u0012\b\u0012\u0004\u0012\u00020F0E0CX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010G\u001a\u00020HX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010I\u001a\u00020JX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010K\u001a\u00020LX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010M\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020N0\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010O\u001a\u00020PX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010Q\u001a\u00020RX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010S\u001a\u00020TX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010U\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010V\u001a\u000e\u0012\u0004\u0012\u00020D\u0012\u0004\u0012\u00020W0CX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010X\u001a\b\u0012\u0004\u0012\u00020\u00030YX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010Z\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\\0[X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010]\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\\0CX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010^\u001a\u00020_X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010`\u001a\u00020aX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010b\u001a\u00020cX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010d\u001a\u00020\u0001X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010e\u001a\u00020\u0001X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010f\u001a\b\u0012\u0004\u0012\u00020g0&X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010h\u001a\b\u0012\u0004\u0012\u00020i0&X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010j\u001a\u000e\u0012\u0004\u0012\u00020g\u0012\u0004\u0012\u00020l0kX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010m\u001a\b\u0012\u0004\u0012\u00020n0&X\u0082\u000e¢\u0006\u0002\n\u0000R \u0010o\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020q0p0&X\u0082\u000e¢\u0006\u0002\n\u0000R \u0010r\u001a\u0014\u0012\u0004\u0012\u00020D\u0012\n\u0012\b\u0012\u0004\u0012\u00020s0E0CX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010t\u001a\b\u0012\u0004\u0012\u00020\u00030&X\u0082\u000e¢\u0006\u0002\n\u0000R&\u0010u\u001a\u001a\u0012\u0016\u0012\u0014\u0012\u0004\u0012\u00020w\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020x0v0&X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006Ì\u0001"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "", "uuid", "Ljava/util/UUID;", "(Ljava/util/UUID;)V", "activeAgentCircuit", "Ljava/util/concurrent/atomic/AtomicReference;", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "activeChattersQuery", "Lde/greenrobot/dao/query/Query;", "Lcom/lumiyaviewer/lumiya/dao/Chatter;", "agentDataUpdates", "Lcom/lumiyaviewer/lumiya/slproto/users/SLMessageResponseCacher;", "Lcom/lumiyaviewer/lumiya/slproto/messages/AgentDataUpdate;", "assetResponseCacher", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetResponseCacher;", "avatarGroupLists", "Lcom/lumiyaviewer/lumiya/slproto/users/SerializableResponseCacher;", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList;", "avatarNotes", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarNotesReply;", "avatarPickInfos", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/AvatarPickKey;", "Lcom/lumiyaviewer/lumiya/slproto/messages/PickInfoReply;", "avatarPicks", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarPicksReply;", "avatarProperties", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarPropertiesReply;", "balanceManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/BalanceManager;", "chatMessageDao", "Lcom/lumiyaviewer/lumiya/dao/ChatMessageDao;", "chatterDao", "Lcom/lumiyaviewer/lumiya/dao/ChatterDao;", "chatterList", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterList;", "chatterUpdateLock", "currentLocationInfoPool", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleDataPool;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo;", "daoSession", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "dbExecutor", "Lcom/lumiyaviewer/lumiya/react/OpportunisticExecutor;", "eventBus", "Lcom/lumiyaviewer/lumiya/eventbus/EventBus;", "findChatterQuery", "findUserPicQuery", "Lcom/lumiyaviewer/lumiya/dao/UserPic;", "findUserQuery", "Lcom/lumiyaviewer/lumiya/dao/User;", "friendsQuery", "groupProfiles", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupProfileReply;", "groupRoles", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply;", "groupTitles", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupTitlesReply;", "inventoryManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/InventoryManager;", "loadMessageQuery", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "mapLoadingProgressPool", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$MapLoadingProgress;", "minimapBitmapPool", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$MinimapBitmap;", "muteListPool", "Lcom/lumiyaviewer/lumiya/react/SubscriptionPool;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/MuteListEntry;", "notificationManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationManager;", "objectPopupsManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ObjectPopupsManager;", "objectsManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ObjectsManager;", "parcelInfoData", "Lcom/lumiyaviewer/lumiya/slproto/messages/ParcelInfoReply;", "searchManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/SearchManager;", "syncManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/SyncManager;", "userDao", "Lcom/lumiyaviewer/lumiya/dao/UserDao;", "userID", "userLocationsPool", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$UserLocations;", "userNameRequests", "Lcom/lumiyaviewer/lumiya/utils/reqset/WeakPriorityRequestSet;", "userNamesHandler", "Lcom/lumiyaviewer/lumiya/react/RateLimitRequestHandler;", "Lcom/lumiyaviewer/lumiya/dao/UserName;", "userNamesPool", "userPicBitmapCache", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserPicBitmapCache;", "userPicDao", "Lcom/lumiyaviewer/lumiya/dao/UserPicDao;", "userPicRepository", "Lcom/lumiyaviewer/lumiya/data/repository/UserPicRepositoryAdapter;", "userPicUpdateLock", "userUpdateLock", "voiceActiveChatterPool", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "voiceAudioPropertiesPool", "Lcom/lumiyaviewer/lumiya/voice/common/messages/VoiceAudioProperties;", "voiceChatInfoPool", "Lcom/lumiyaviewer/lumiya/react/SubscriptionDataPool;", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChatInfo;", "voiceLoggedInPool", "", "wornAttachmentsPool", "Lcom/google/common/collect/ImmutableMap;", "", "wornItemsPool", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarAppearance$WornItem;", "wornOutfitLinkPool", "wornWearablesPool", "Lcom/google/common/collect/Table;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableType;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearable;", "addChatMessage", "", "chatMessage", "clearActiveAgentCircuit", "agentCircuit", "getActiveAgentCircuit", "getAgentDataUpdates", "getAssetResponseCacher", "getAvatarGroupLists", "getAvatarNotes", "getAvatarPickInfos", "getAvatarPicks", "getAvatarProperties", "getBalanceManager", "getCachedGroupProfiles", "getChatMessage", "j", "", "getChatMessageDao", "getChatter", "cursor", "Landroid/database/Cursor;", "getChatterDao", "getChatterList", "getCurrentLocationInfo", "Lcom/lumiyaviewer/lumiya/react/Subscribable;", "getCurrentLocationInfoSnapshot", "getDaoSession", "getDatabaseExecutor", "Ljava/util/concurrent/Executor;", "getDatabaseRunOnceExecutor", "getEventBus", "getGroupRoles", "getGroupTitles", "getInventoryManager", "getMapLoadingProgressPool", "getMinimapBitmapPool", "getObjectPopupsManager", "getObjectsManager", "getSearchManager", "getSyncManager", "getUnreadNotificationManager", "getUser", "str", "str2", "getUserDao", "getUserID", "getUserLocationsPool", "getUserNameRequestQueue", "Lcom/lumiyaviewer/lumiya/react/RequestQueue;", "getUserNameRequests", "getUserNames", "getUserPic", "", "getUserPicBitmapCache", "getVoiceActiveChatter", "getVoiceAudioProperties", "getVoiceChatInfo", "getVoiceLoggedIn", "getWornAttachmentsPool", "getWornWearablesPool", "isChatterActive", ChatterFragment.CHATTER_ID_KEY, "isChatterMuted", "setActiveAgentCircuit", "setChatterMuted", "z", "setCurrentLocationInfo", "currentLocationInfo", "setUserBadUUID", "setUserPic", "bytes", "setVoiceActiveChatter", "setVoiceAudioProperties", "voiceAudioProperties", "setVoiceChatInfo", "voiceChatInfo", "setVoiceLoggedIn", "voiceLoggedIn", "updateUserNames", "wornItems", "wornOutfitLink", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class UserManager {
    private AtomicReference<SLAgentCircuit> activeAgentCircuit;
    private Query<Chatter> activeChattersQuery;
    private SLMessageResponseCacher<UUID, AgentDataUpdate> agentDataUpdates;
    private AssetResponseCacher assetResponseCacher;
    private SerializableResponseCacher<UUID, AvatarGroupList> avatarGroupLists;
    private SLMessageResponseCacher<UUID, AvatarNotesReply> avatarNotes;
    private SLMessageResponseCacher<AvatarPickKey, PickInfoReply> avatarPickInfos;
    private SLMessageResponseCacher<UUID, AvatarPicksReply> avatarPicks;
    private SLMessageResponseCacher<UUID, AvatarPropertiesReply> avatarProperties;
    private BalanceManager balanceManager;
    private ChatMessageDao chatMessageDao;
    private ChatterDao chatterDao;
    private ChatterList chatterList;
    private Object chatterUpdateLock;
    private SubscriptionSingleDataPool<CurrentLocationInfo> currentLocationInfoPool;
    private DaoSession daoSession;
    private OpportunisticExecutor dbExecutor;
    private EventBus eventBus;
    private Query<Chatter> findChatterQuery;
    private Query<UserPic> findUserPicQuery;
    private Query<User> findUserQuery;
    private Query<User> friendsQuery;
    private SLMessageResponseCacher<UUID, GroupProfileReply> groupProfiles;
    private SLMessageResponseCacher<UUID, GroupRoleDataReply> groupRoles;
    private SLMessageResponseCacher<UUID, GroupTitlesReply> groupTitles;
    private InventoryManager inventoryManager;
    private Query<ChatMessage> loadMessageQuery;
    private SubscriptionSingleDataPool<SLMinimap.MapLoadingProgress> mapLoadingProgressPool;
    private SubscriptionSingleDataPool<SLMinimap.MinimapBitmap> minimapBitmapPool;
    private SubscriptionPool<SubscriptionSingleKey, ImmutableList<MuteListEntry>> muteListPool;
    private UnreadNotificationManager notificationManager;
    private ObjectPopupsManager objectPopupsManager;
    private ObjectsManager objectsManager;
    private SLMessageResponseCacher<UUID, ParcelInfoReply> parcelInfoData;
    private SearchManager searchManager;
    private SyncManager syncManager;
    private UserDao userDao;
    private UUID userID;
    private SubscriptionPool<SubscriptionSingleKey, SLMinimap.UserLocations> userLocationsPool;
    private WeakPriorityRequestSet<UUID> userNameRequests;
    private RateLimitRequestHandler<UUID, UserName> userNamesHandler;
    private SubscriptionPool<UUID, UserName> userNamesPool;
    private UserPicBitmapCache userPicBitmapCache;
    private UserPicDao userPicDao;
    private UserPicRepositoryAdapter userPicRepository;
    private Object userPicUpdateLock;
    private Object userUpdateLock;
    private SubscriptionSingleDataPool<ChatterID> voiceActiveChatterPool;
    private SubscriptionSingleDataPool<VoiceAudioProperties> voiceAudioPropertiesPool;
    private SubscriptionDataPool<ChatterID, VoiceChatInfo> voiceChatInfoPool;
    private SubscriptionSingleDataPool<Boolean> voiceLoggedInPool;
    private SubscriptionSingleDataPool<ImmutableMap<UUID, String>> wornAttachmentsPool;
    private SubscriptionPool<SubscriptionSingleKey, ImmutableList<SLAvatarAppearance.WornItem>> wornItemsPool;
    private SubscriptionSingleDataPool<UUID> wornOutfitLinkPool;
    private SubscriptionSingleDataPool<Table<SLWearableType, UUID, SLWearable>> wornWearablesPool;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final Object lock = new Object();
    private static final Map<UUID, UserManager> userManagers = new WeakHashMap();
    private static final SubscriptionDataPool<UUID, SLAgentCircuit> activeAgentCircuitsPool = new SubscriptionDataPool().setCanContainNulls(true);

    public /* synthetic */ UserManager(UUID uuid, DefaultConstructorMarker defaultConstructorMarker) {
        this(uuid);
    }

    @JvmStatic
    public static final Subscribable<UUID, SLAgentCircuit> agentCircuits() {
        return INSTANCE.agentCircuits();
    }

    @JvmStatic
    public static final SLAgentCircuit getActiveAgentCircuit(UUID uuid) {
        return INSTANCE.getActiveAgentCircuit(uuid);
    }

    @JvmStatic
    public static final SLAgentCircuit getConnectedAgentCircuit(UUID uuid) throws SLGridConnection.NotConnectedException {
        return INSTANCE.getConnectedAgentCircuit(uuid);
    }

    @JvmStatic
    public static final UserManager getUserManager(UUID uuid) {
        return INSTANCE.getUserManager(uuid);
    }

    /* JADX WARN: Multi-variable type inference failed */
    private UserManager(UUID uuid) {
        this.eventBus = EventBus.INSTANCE.getInstance();
        this.dbExecutor = new OpportunisticExecutor("Database");
        this.userUpdateLock = new Object();
        this.userPicUpdateLock = new Object();
        this.chatterUpdateLock = new Object();
        this.userNameRequests = new WeakPriorityRequestSet<>();
        this.activeAgentCircuit = new AtomicReference<>();
        this.minimapBitmapPool = new SubscriptionSingleDataPool<>();
        this.mapLoadingProgressPool = new SubscriptionSingleDataPool<>();
        int i = 1;
        this.userLocationsPool = new SubscriptionPool<>(null, i, null);
        this.wornAttachmentsPool = new SubscriptionSingleDataPool<>();
        this.wornWearablesPool = new SubscriptionSingleDataPool<>();
        this.wornItemsPool = new SubscriptionPool<>(null, i, null);
        this.wornOutfitLinkPool = new SubscriptionSingleDataPool<>();
        this.muteListPool = new SubscriptionPool<>(null, i, null);
        this.currentLocationInfoPool = new SubscriptionSingleDataPool<>();
        this.voiceLoggedInPool = new SubscriptionSingleDataPool<>();
        this.voiceChatInfoPool = new SubscriptionDataPool().setCanContainNulls(true);
        this.voiceActiveChatterPool = new SubscriptionSingleDataPool<>();
        this.voiceAudioPropertiesPool = new SubscriptionSingleDataPool<>();
        this.userNamesPool = new SubscriptionPool<>(null, i, null);
        final SubscriptionPool<UUID, UserName> subscriptionPool = this.userNamesPool;
        final OpportunisticExecutor opportunisticExecutor = this.dbExecutor;
        this.userNamesHandler = new RateLimitRequestHandler<>(new RequestProcessor<UUID, UserName, UserName>(subscriptionPool, opportunisticExecutor) { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.UserManager$userNamesHandler$1
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestProcessor
            public boolean isRequestComplete(UUID key, UserName result) {
                Intrinsics.checkNotNullParameter(key, "key");
                if (result != null) {
                    if (result.isBadUUID) {
                        return true;
                    }
                    return (result.getDisplayName() == null || result.getUserName() == null) ? false : true;
                }
                return false;
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestProcessor
            public UserName processRequest(UUID key) {
                Intrinsics.checkNotNullParameter(key, "key");
                DaoSession daoSession = UserManager.this.daoSession;
                if (daoSession == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("daoSession");
                    daoSession = null;
                }
                return daoSession.getUserNameDao().load(key);
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestProcessor
            public UserName processResult(UUID key, UserName data) {
                Intrinsics.checkNotNullParameter(key, "key");
                Intrinsics.checkNotNullParameter(data, "data");
                DaoSession daoSession = UserManager.this.daoSession;
                DaoSession daoSession2 = null;
                if (daoSession == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("daoSession");
                    daoSession = null;
                }
                UserName load = daoSession.getUserNameDao().load(key);
                if (load == null) {
                    DaoSession daoSession3 = UserManager.this.daoSession;
                    if (daoSession3 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("daoSession");
                    } else {
                        daoSession2 = daoSession3;
                    }
                    daoSession2.getUserNameDao().insertOrReplace(data);
                    return data;
                }
                if (load.mergeWith(data)) {
                    DaoSession daoSession4 = UserManager.this.daoSession;
                    if (daoSession4 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("daoSession");
                    } else {
                        daoSession2 = daoSession4;
                    }
                    daoSession2.getUserNameDao().update(load);
                }
                return load;
            }
        });
        this.userID = uuid;
        DaoSession userDaoSession = DaoManager.getUserDaoSession(uuid);
        if (userDaoSession == null) {
            throw new IllegalArgumentException("Null DAO session");
        }
        this.daoSession = userDaoSession;
        this.userDao = userDaoSession.getUserDao();
        this.userPicDao = userDaoSession.getUserPicDao();
        this.chatMessageDao = userDaoSession.getChatMessageDao();
        LumiyaRoomDatabase roomDatabase = DaoManager.getRoomDatabase(userDaoSession);
        this.userPicRepository = new UserPicRepositoryAdapter(this.userPicDao, roomDatabase != null ? roomDatabase.userPicDao() : null);
        this.chatterDao = userDaoSession.getChatterDao();
        this.avatarPicks = new SLMessageResponseCacher<>(userDaoSession, this.dbExecutor, "AvatarPicks");
        this.avatarPickInfos = new SLMessageResponseCacher<>(userDaoSession, this.dbExecutor, "AvatarPickInfos");
        this.avatarGroupLists = new SerializableResponseCacher<>(userDaoSession, this.dbExecutor, "AvatarGroupLists");
        this.groupProfiles = new SLMessageResponseCacher<>(userDaoSession, this.dbExecutor, "GroupProfiles");
        this.groupTitles = new SLMessageResponseCacher<>(userDaoSession, this.dbExecutor, "GroupTitles");
        this.agentDataUpdates = new SLMessageResponseCacher<>(userDaoSession, this.dbExecutor, "AgentDataUpdates");
        this.groupRoles = new SLMessageResponseCacher<>(userDaoSession, this.dbExecutor, "GroupRoles");
        this.avatarNotes = new SLMessageResponseCacher<>(userDaoSession, this.dbExecutor, "AvatarNotes");
        this.avatarProperties = new SLMessageResponseCacher<>(userDaoSession, this.dbExecutor, "AvatarProperties");
        this.parcelInfoData = new SLMessageResponseCacher<>(userDaoSession, this.dbExecutor, "ParcelInfoReply");
        this.assetResponseCacher = new AssetResponseCacher(userDaoSession, this.dbExecutor);
        Query<User> queryBuild = this.userDao.queryBuilder().where(UserDao.Properties.Uuid.eq(""), new WhereCondition[0]).build();
        Intrinsics.checkNotNullExpressionValue(queryBuild, "build(...)");
        this.findUserQuery = queryBuild;
        Query<User> queryBuild2 = this.userDao.queryBuilder().where(UserDao.Properties.IsFriend.eq(true), new WhereCondition[0]).build();
        Intrinsics.checkNotNullExpressionValue(queryBuild2, "build(...)");
        this.friendsQuery = queryBuild2;
        Query<UserPic> queryBuild3 = this.userPicDao.queryBuilder().where(UserPicDao.Properties.Uuid.eq(""), new WhereCondition[0]).build();
        Intrinsics.checkNotNullExpressionValue(queryBuild3, "build(...)");
        this.findUserPicQuery = queryBuild3;
        Query<ChatMessage> queryBuild4 = this.chatMessageDao.queryBuilder().where(ChatMessageDao.Properties.Id.eq(""), new WhereCondition[0]).build();
        Intrinsics.checkNotNullExpressionValue(queryBuild4, "build(...)");
        this.loadMessageQuery = queryBuild4;
        Query<Chatter> queryBuild5 = this.chatterDao.queryBuilder().where(ChatterDao.Properties.Type.eq(null), ChatterDao.Properties.Uuid.eq("")).build();
        Intrinsics.checkNotNullExpressionValue(queryBuild5, "build(...)");
        this.findChatterQuery = queryBuild5;
        Query<Chatter> queryBuild6 = this.chatterDao.queryBuilder().where(ChatterDao.Properties.Active.eq(true), new WhereCondition[0]).build();
        Intrinsics.checkNotNullExpressionValue(queryBuild6, "build(...)");
        this.activeChattersQuery = queryBuild6;
        this.inventoryManager = new InventoryManager(uuid);
        this.notificationManager = new UnreadNotificationManager(this, userDaoSession);
        this.objectPopupsManager = new ObjectPopupsManager(this);
        this.objectsManager = new ObjectsManager(this);
        this.balanceManager = new BalanceManager(this);
        this.searchManager = new SearchManager(this, userDaoSession);
        this.chatterList = new ChatterList(this);
        this.userPicBitmapCache = new UserPicBitmapCache(this);
        this.syncManager = new SyncManager(this);
    }

    public final void addChatMessage(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        this.chatMessageDao.insert(chatMessage);
    }

    public final void clearActiveAgentCircuit(SLAgentCircuit agentCircuit) {
        if (BalanceManager$$ExternalSyntheticBackportWithForwarding0.m(this.activeAgentCircuit, agentCircuit, null)) {
            Debug.Printf("Active agent circuit cleared.", new Object[0]);
            this.objectPopupsManager.clearObjectPopups();
            this.objectsManager.requestObjectListUpdate();
            activeAgentCircuitsPool.setData(this.userID, null);
        }
    }

    public final SLAgentCircuit getActiveAgentCircuit() {
        return this.activeAgentCircuit.get();
    }

    public final SLMessageResponseCacher<UUID, AgentDataUpdate> getAgentDataUpdates() {
        return this.agentDataUpdates;
    }

    public final AssetResponseCacher getAssetResponseCacher() {
        return this.assetResponseCacher;
    }

    public final SerializableResponseCacher<UUID, AvatarGroupList> getAvatarGroupLists() {
        return this.avatarGroupLists;
    }

    public final SLMessageResponseCacher<UUID, AvatarNotesReply> getAvatarNotes() {
        return this.avatarNotes;
    }

    public final SLMessageResponseCacher<AvatarPickKey, PickInfoReply> getAvatarPickInfos() {
        return this.avatarPickInfos;
    }

    public final SLMessageResponseCacher<UUID, AvatarPicksReply> getAvatarPicks() {
        return this.avatarPicks;
    }

    public final SLMessageResponseCacher<UUID, AvatarPropertiesReply> getAvatarProperties() {
        return this.avatarProperties;
    }

    public final BalanceManager getBalanceManager() {
        return this.balanceManager;
    }

    public final SLMessageResponseCacher<UUID, GroupProfileReply> getCachedGroupProfiles() {
        return this.groupProfiles;
    }

    public final ChatMessage getChatMessage(long j) {
        Query<ChatMessage> queryForCurrentThread = this.loadMessageQuery.forCurrentThread();
        queryForCurrentThread.setParameter(0, Long.valueOf(j));
        return queryForCurrentThread.unique();
    }

    public final ChatMessageDao getChatMessageDao() {
        return this.chatMessageDao;
    }

    public final Chatter getChatter(Cursor cursor) {
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        return this.chatterDao.readEntity(cursor, 0);
    }

    public final ChatterDao getChatterDao() {
        return this.chatterDao;
    }

    public final ChatterList getChatterList() {
        return this.chatterList;
    }

    public final Subscribable<SubscriptionSingleKey, CurrentLocationInfo> getCurrentLocationInfo() {
        return this.currentLocationInfoPool;
    }

    public final CurrentLocationInfo getCurrentLocationInfoSnapshot() {
        return this.currentLocationInfoPool.getData();
    }

    public final DaoSession getDaoSession() {
        DaoSession daoSession = this.daoSession;
        if (daoSession != null) {
            return daoSession;
        }
        Intrinsics.throwUninitializedPropertyAccessException("daoSession");
        return null;
    }

    public final Executor getDatabaseExecutor() {
        return this.dbExecutor;
    }

    public final Executor getDatabaseRunOnceExecutor() {
        return this.dbExecutor.getRunOnceExecutor();
    }

    public final EventBus getEventBus() {
        return this.eventBus;
    }

    public final SLMessageResponseCacher<UUID, GroupRoleDataReply> getGroupRoles() {
        return this.groupRoles;
    }

    public final SLMessageResponseCacher<UUID, GroupTitlesReply> getGroupTitles() {
        return this.groupTitles;
    }

    public final InventoryManager getInventoryManager() {
        return this.inventoryManager;
    }

    public final SubscriptionSingleDataPool<SLMinimap.MinimapBitmap> getMinimapBitmapPool() {
        return this.minimapBitmapPool;
    }

    public final SubscriptionSingleDataPool<SLMinimap.MapLoadingProgress> getMapLoadingProgressPool() {
        return this.mapLoadingProgressPool;
    }

    public final ObjectPopupsManager getObjectPopupsManager() {
        return this.objectPopupsManager;
    }

    public final ObjectsManager getObjectsManager() {
        return this.objectsManager;
    }

    public final SearchManager getSearchManager() {
        return this.searchManager;
    }

    public final SyncManager getSyncManager() {
        return this.syncManager;
    }

    /* JADX INFO: renamed from: getUnreadNotificationManager, reason: from getter */
    public final UnreadNotificationManager getNotificationManager() {
        return this.notificationManager;
    }

    public final User getUser(Cursor cursor) {
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        return this.userDao.readEntity(cursor, 0);
    }

    public final User getUser(UUID uuid, String str, String str2) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Query<User> queryForCurrentThread = this.findUserQuery.forCurrentThread();
        queryForCurrentThread.setParameter(0, uuid.toString());
        User userUnique = queryForCurrentThread.unique();
        if (userUnique == null) {
            synchronized (this.userUpdateLock) {
                userUnique = queryForCurrentThread.unique();
                if (userUnique == null) {
                    userUnique = new User();
                    userUnique.setUuid(uuid);
                    if (str != null) {
                        userUnique.setUserName(str);
                    }
                    if (str2 != null) {
                        userUnique.setDisplayName(str2);
                    }
                    this.userDao.insert(userUnique);
                }
                Unit unit = Unit.INSTANCE;
            }
        }
        return userUnique;
    }

    public final UserDao getUserDao() {
        return this.userDao;
    }

    public final UUID getUserID() {
        return this.userID;
    }

    public final SubscriptionPool<SubscriptionSingleKey, SLMinimap.UserLocations> getUserLocationsPool() {
        return this.userLocationsPool;
    }

    public final RequestQueue<UUID, UserName> getUserNameRequestQueue() {
        return this.userNamesHandler;
    }

    public final WeakPriorityRequestSet<UUID> getUserNameRequests() {
        return this.userNameRequests;
    }

    public final Subscribable<UUID, UserName> getUserNames() {
        return this.userNamesPool;
    }

    public final byte[] getUserPic(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        Query<UserPic> queryForCurrentThread = this.findUserPicQuery.forCurrentThread();
        queryForCurrentThread.setParameter(0, uuid.toString());
        UserPic unique = queryForCurrentThread.unique();
        if (unique == null) {
            return null;
        }
        byte[] bitmap = unique.getBitmap();
        /* BUILD 9.99: an empty stored bitmap is a deleted
         * entry (deleteUserPic), i.e. a miss. */
        return bitmap == null || bitmap.length == 0 ? null : bitmap;
    }

    /* BUILD 9.99: drop a stored profile picture (corrupt
     * PNG bytes decoded to null on every login and were
     * never re-fetched). Overwrites both stores with an
     * empty bitmap through the existing insertOrReplace
     * path; getUserPic treats empty as a miss. */
    public final void deleteUserPic(UUID uuid) {
        if (uuid != null) {
            setUserPic(uuid, new byte[0]);
        }
    }

    public final UserPicBitmapCache getUserPicBitmapCache() {
        return this.userPicBitmapCache;
    }

    public final Subscribable<SubscriptionSingleKey, ChatterID> getVoiceActiveChatter() {
        return this.voiceActiveChatterPool;
    }

    public final Subscribable<SubscriptionSingleKey, VoiceAudioProperties> getVoiceAudioProperties() {
        return this.voiceAudioPropertiesPool;
    }

    public final Subscribable<ChatterID, VoiceChatInfo> getVoiceChatInfo() {
        return this.voiceChatInfoPool;
    }

    public final Subscribable<SubscriptionSingleKey, Boolean> getVoiceLoggedIn() {
        return this.voiceLoggedInPool;
    }

    public final SubscriptionSingleDataPool<ImmutableMap<UUID, String>> getWornAttachmentsPool() {
        return this.wornAttachmentsPool;
    }

    public final SubscriptionSingleDataPool<Table<SLWearableType, UUID, SLWearable>> getWornWearablesPool() {
        return this.wornWearablesPool;
    }

    public final boolean isChatterActive(ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        if (chatterID.getChatterType() == ChatterID.ChatterType.Local) {
            return true;
        }
        synchronized (this.chatterUpdateLock) {
            Query<Chatter> queryForCurrentThread = this.findChatterQuery.forCurrentThread();
            queryForCurrentThread.setParameter(0, Integer.valueOf(chatterID.getChatterType().ordinal()));
            queryForCurrentThread.setParameter(1, StringUtils.toString(chatterID.getOptionalChatterUUID()));
            Chatter unique = queryForCurrentThread.unique();
            if (unique == null) {
                return false;
            }
            Intrinsics.checkNotNull(unique);
            return unique.getActive();
        }
    }

    public final boolean isChatterMuted(ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        if (chatterID.getChatterType() == ChatterID.ChatterType.Local) {
            return false;
        }
        synchronized (this.chatterUpdateLock) {
            Query<Chatter> queryForCurrentThread = this.findChatterQuery.forCurrentThread();
            queryForCurrentThread.setParameter(0, Integer.valueOf(chatterID.getChatterType().ordinal()));
            queryForCurrentThread.setParameter(1, StringUtils.toString(chatterID.getOptionalChatterUUID()));
            Chatter unique = queryForCurrentThread.unique();
            if (unique == null) {
                return false;
            }
            Intrinsics.checkNotNull(unique);
            return unique.getMuted();
        }
    }

    public final SubscriptionPool<SubscriptionSingleKey, ImmutableList<MuteListEntry>> muteListPool() {
        return this.muteListPool;
    }

    public final SLMessageResponseCacher<UUID, ParcelInfoReply> parcelInfoData() {
        return this.parcelInfoData;
    }

    public final void setActiveAgentCircuit(SLAgentCircuit agentCircuit) {
        this.activeAgentCircuit.set(agentCircuit);
        if (agentCircuit == null) {
            this.objectPopupsManager.clearObjectPopups();
        }
        this.objectsManager.requestObjectListUpdate();
        activeAgentCircuitsPool.setData(this.userID, agentCircuit);
    }

    public final void setChatterMuted(ChatterID chatterID, boolean z) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        if (chatterID.getChatterType() == ChatterID.ChatterType.Local) {
            return;
        }
        synchronized (this.chatterUpdateLock) {
            Query<Chatter> queryForCurrentThread = this.findChatterQuery.forCurrentThread();
            queryForCurrentThread.setParameter(0, Integer.valueOf(chatterID.getChatterType().ordinal()));
            queryForCurrentThread.setParameter(1, StringUtils.toString(chatterID.getOptionalChatterUUID()));
            Chatter unique = queryForCurrentThread.unique();
            if (unique != null) {
                if (unique.getMuted() != z) {
                    unique.setMuted(z);
                    if (z || unique.getActive()) {
                        this.chatterDao.update(unique);
                    } else {
                        this.chatterDao.delete(unique);
                    }
                }
            } else if (z) {
                this.chatterDao.insert(new Chatter(null, chatterID.getChatterType().ordinal(), chatterID.getOptionalChatterUUID(), false, true, 0, null, null));
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void setCurrentLocationInfo(CurrentLocationInfo currentLocationInfo) {
        Intrinsics.checkNotNullParameter(currentLocationInfo, "currentLocationInfo");
        this.currentLocationInfoPool.setData(this.currentLocationInfoPool.getKey(), currentLocationInfo);
    }

    public final void setUserBadUUID(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        updateUserNames(uuid, null, null, true);
    }

    public final void setUserPic(UUID uuid, byte[] bytes) {
        Intrinsics.checkNotNullParameter(bytes, "bytes");
        if (uuid != null) {
            Query<UserPic> queryForCurrentThread = this.findUserPicQuery.forCurrentThread();
            queryForCurrentThread.setParameter(0, uuid.toString());
            synchronized (this.userPicUpdateLock) {
                UserPic unique = queryForCurrentThread.unique();
                if (unique == null) {
                    unique = new UserPic(null, null, null, 7, null);
                    unique.setUuid(uuid.toString());
                }
                unique.setBitmap(bytes);
                this.userPicRepository.insertOrReplace(unique);
                Unit unit = Unit.INSTANCE;
            }
        }
    }

    public final void setVoiceActiveChatter(ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        this.voiceActiveChatterPool.setData(SubscriptionSingleKey.Value, chatterID);
    }

    public final void setVoiceAudioProperties(VoiceAudioProperties voiceAudioProperties) {
        Intrinsics.checkNotNullParameter(voiceAudioProperties, "voiceAudioProperties");
        this.voiceAudioPropertiesPool.setData(SubscriptionSingleKey.Value, voiceAudioProperties);
    }

    public final void setVoiceChatInfo(ChatterID chatterID, VoiceChatInfo voiceChatInfo) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        Intrinsics.checkNotNullParameter(voiceChatInfo, "voiceChatInfo");
        this.voiceChatInfoPool.setData(chatterID, voiceChatInfo);
    }

    public final void setVoiceLoggedIn(boolean voiceLoggedIn) {
        this.voiceLoggedInPool.setData(SubscriptionSingleKey.Value, Boolean.valueOf(voiceLoggedIn));
    }

    public final void updateUserNames(UUID uuid, String str, String str2) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        updateUserNames(uuid, str, str2, false);
    }

    public final void updateUserNames(UUID uuid, String str, String str2, boolean z) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Query<User> queryForCurrentThread = this.findUserQuery.forCurrentThread();
        queryForCurrentThread.setParameter(0, uuid.toString());
        synchronized (this.userUpdateLock) {
            User unique = queryForCurrentThread.unique();
            if (unique != null) {
                if (unique.getUserName() == null && str != null) {
                    unique.setUserName(str);
                }
                if (unique.getDisplayName() == null && str2 != null) {
                    unique.setDisplayName(str2);
                }
                unique.setBadUUID(z);
                this.userDao.update(unique);
                Unit unit = Unit.INSTANCE;
            } else {
                User user = new User();
                user.setUuid(uuid);
                if (str != null) {
                    user.setUserName(str);
                }
                if (str2 != null) {
                    user.setDisplayName(str2);
                }
                user.setBadUUID(z);
                Long.valueOf(this.userDao.insert(user));
            }
        }
        this.eventBus.publish(new EventUserInfoChanged(this.userID, uuid, 2));
    }

    public final SubscriptionPool<SubscriptionSingleKey, ImmutableList<SLAvatarAppearance.WornItem>> wornItems() {
        return this.wornItemsPool;
    }

    public final SubscriptionSingleDataPool<UUID> wornOutfitLink() {
        return this.wornOutfitLinkPool;
    }

    /* JADX INFO: compiled from: UserManager.kt */
    @Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0014\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\fH\u0007J\u0014\u0010\r\u001a\u0004\u0018\u00010\u00062\b\u0010\u000e\u001a\u0004\u0018\u00010\u0005H\u0007J\u0012\u0010\u000f\u001a\u00020\u00062\b\u0010\u000e\u001a\u0004\u0018\u00010\u0005H\u0007J\u0010\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u0002J\u0014\u0010\u0014\u001a\u0004\u0018\u00010\n2\b\u0010\u000e\u001a\u0004\u0018\u00010\u0005H\u0007R\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\n0\tX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager$Companion;", "", "()V", "activeAgentCircuitsPool", "Lcom/lumiyaviewer/lumiya/react/SubscriptionDataPool;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "lock", "userManagers", "", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "agentCircuits", "Lcom/lumiyaviewer/lumiya/react/Subscribable;", "getActiveAgentCircuit", "uuid", "getConnectedAgentCircuit", "getInventoryDatabasePath", "Ljava/io/File;", "str", "", "getUserManager", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Subscribable<UUID, SLAgentCircuit> agentCircuits() {
            return UserManager.activeAgentCircuitsPool;
        }

        @JvmStatic
        public final SLAgentCircuit getActiveAgentCircuit(UUID uuid) {
            UserManager userManager;
            if (uuid == null || (userManager = getUserManager(uuid)) == null) {
                return null;
            }
            return userManager.getActiveAgentCircuit();
        }

        @JvmStatic
        public final SLAgentCircuit getConnectedAgentCircuit(UUID uuid) throws SLGridConnection.NotConnectedException {
            SLAgentCircuit activeAgentCircuit = getActiveAgentCircuit(uuid);
            if (activeAgentCircuit != null) {
                return activeAgentCircuit;
            }
            throw new SLGridConnection.NotConnectedException();
        }

        private final File getInventoryDatabasePath(String str) {
            if (KtTextDefaults.equals$default(PreferenceManager.getDefaultSharedPreferences(LumiyaApp.INSTANCE.getContext()).getString("db_location", "internal"), "sd", false, 2, null)) {
                File file = new File(LumiyaApp.INSTANCE.getContext().getExternalFilesDir(null), "cache/database");
                file.mkdirs();
                return new File(file, str);
            }
            File databasePath = LumiyaApp.INSTANCE.getContext().getDatabasePath(str);
            File parentFile = databasePath.getParentFile();
            if (parentFile != null) {
                parentFile.mkdirs();
            }
            Intrinsics.checkNotNull(databasePath);
            return databasePath;
        }

        @JvmStatic
        public final UserManager getUserManager(UUID uuid) {
            UserManager userManager;
            DefaultConstructorMarker defaultConstructorMarker = null;
            if (uuid != null) {
                synchronized (UserManager.lock) {
                    userManager = (UserManager) UserManager.userManagers.get(uuid);
                    if (userManager == null) {
                        try {
                            userManager = new UserManager(uuid, defaultConstructorMarker);
                            UserManager.userManagers.put(uuid, userManager);
                        } catch (IllegalArgumentException e) {
                            Debug.Warning(e);
                            return null;
                        }
                    }
                }
                return userManager;
            }
            return null;
        }
    }
}
