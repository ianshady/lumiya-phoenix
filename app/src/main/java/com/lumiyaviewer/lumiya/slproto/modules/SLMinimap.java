package com.lumiyaviewer.lumiya.slproto.modules;

import android.graphics.Bitmap;
import android.graphics.Color;
import androidx.core.app.NotificationCompat;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.react.RequestHandler;
import com.lumiyaviewer.lumiya.react.ResultHandler;
import com.lumiyaviewer.lumiya.react.SimpleRequestHandler;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleDataPool;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.SLParcelInfo;
import com.lumiyaviewer.lumiya.slproto.auth.SLAuthReply;
import com.lumiyaviewer.lumiya.slproto.caps.SLCapEventQueue;
import com.lumiyaviewer.lumiya.slproto.handler.SLEventQueueMessageHandler;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.messages.CoarseLocationUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.ParcelOverlay;
import com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.types.ImmutableVector;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.media.ParcelMediaState;
import com.lumiyaviewer.lumiya.ui.settings.PrivacyAlarm;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterList;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterListType;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Metadata;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLMinimap.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000¢\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0015\n\u0000\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010#\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\b\f\b\u0016\u0018\u0000 =2\u00020\u0001:\u0005=>?@AB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010!\u001a\u00020\"H\u0016J\u0010\u0010#\u001a\u00020\"2\u0006\u0010$\u001a\u00020%H\u0007J\u0010\u0010&\u001a\u00020\"2\u0006\u0010'\u001a\u00020(H\u0007J\u0010\u0010)\u001a\u00020\"2\u0006\u0010*\u001a\u00020+H\u0007J\u0006\u0010,\u001a\u00020\bJ\u0017\u0010-\u001a\u0004\u0018\u00010.2\b\u0010/\u001a\u0004\u0018\u00010\u001f¢\u0006\u0002\u00100J\u0006\u00101\u001a\u00020.J\u0012\u00102\u001a\u0004\u0018\u0001032\b\u0010/\u001a\u0004\u0018\u00010\u001fJ\f\u00104\u001a\b\u0012\u0004\u0012\u00020605J\u0010\u00107\u001a\u00020\b2\u0006\u00108\u001a\u00020\rH\u0002J\u000e\u00109\u001a\u00020\b2\u0006\u0010:\u001a\u000203J\u0006\u0010;\u001a\u00020\"J\u0006\u0010<\u001a\u00020\"R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0011\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u00130\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\b0\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00180\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u0019\u001a\u0010\u0012\u0004\u0012\u00020\u0018\u0012\u0004\u0012\u00020\u001b\u0018\u00010\u001aX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001c\u001a\u0004\u0018\u00010\u001dX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u001e\u001a\u000e\u0012\u0004\u0012\u00020\u001f\u0012\u0004\u0012\u00020 0\u0012X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006B"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;)V", "afterTeleport", "", "chatRangeUsersCount", "", "minimapBitmap", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$MinimapBitmap;", "myAvatarParcelDataIndex", "myAvatarPosition", "Lcom/lumiyaviewer/lumiya/slproto/types/ImmutableVector;", "nearbyUsersCount", "parcelIDs", "", "parcels", "", "Lcom/lumiyaviewer/lumiya/slproto/users/ParcelData;", "receivedSequences", "", "userLocationRequestHandler", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "userLocationsResultHandler", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$UserLocations;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "userPositions", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$UserLocation;", "HandleCloseCircuit", "", "HandleCoarseLocationUpdate", "coarseLocationUpdate", "Lcom/lumiyaviewer/lumiya/slproto/messages/CoarseLocationUpdate;", "HandleParcelOverlay", "parcelOverlay", "Lcom/lumiyaviewer/lumiya/slproto/messages/ParcelOverlay;", "HandleParcelProperties", NotificationCompat.CATEGORY_EVENT, "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "getAgentParcelID", "getDistanceToUser", "", "uuid", "(Ljava/util/UUID;)Ljava/lang/Float;", "getMyAvatarHeading", "getNearbyAgentLocation", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "getNearbyChatterList", "", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "getParcelDataIndex", "immutableVector", "getParcelIDAt", "position", "requestUpdateAvatarParcelData", "updateAvatarParcelData", "Companion", "MapLoadingProgress", "MinimapBitmap", "UserLocation", "UserLocations", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLMinimap extends SLModule {
    public static final float CHAT_RANGE = 20.0f;
    public static final int PARCEL_OVERLAY_CELLS = 4096;
    public static final int parcelBitmapSize = 256;
    public static final int parcelDataSize = 64;
    private static final byte parcelOverlayFlagBorderSouth = -128;
    private static final byte parcelOverlayFlagBorderWest = 64;
    private static final byte parcelOverlayFlagPrivate = 32;
    private static final byte parcelOverlayTypeAuction = 5;
    private static final byte parcelOverlayTypeForSale = 4;
    private static final byte parcelOverlayTypeMask = 15;
    private static final byte parcelOverlayTypeOwnedByGroup = 2;
    private static final byte parcelOverlayTypeOwnedByOther = 1;
    private static final byte parcelOverlayTypeOwnedBySelf = 3;
    private static final byte parcelOverlayTypePublic = 0;
    private static final int parcelUpsampleFactor = 4;
    private boolean afterTeleport;
    private int chatRangeUsersCount;
    private volatile MinimapBitmap minimapBitmap;
    private int myAvatarParcelDataIndex;
    private volatile ImmutableVector myAvatarPosition;
    private int nearbyUsersCount;
    private final int[] parcelIDs;
    private final Map<Integer, ParcelData> parcels;
    private final Set<Integer> receivedSequences;
    private final RequestHandler<SubscriptionSingleKey> userLocationRequestHandler;
    private ResultHandler<SubscriptionSingleKey, UserLocations> userLocationsResultHandler;
    private final UserManager userManager;
    private final Map<UUID, UserLocation> userPositions;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLMinimap(SLAgentCircuit agentCircuit) {
        super(agentCircuit);
        SubscriptionSingleDataPool<MapLoadingProgress> mapLoadingProgressPool;
        SubscriptionPool<SubscriptionSingleKey, UserLocations> userLocationsPool;
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        this.minimapBitmap = new MinimapBitmap(256, 256);
        this.myAvatarParcelDataIndex = -1;
        this.parcelIDs = new int[4096];
        this.parcels = new ConcurrentHashMap();
        this.userPositions = new ConcurrentHashMap(1, 0.75f, 2);
        ConcurrentHashMap.KeySetView keySetViewNewKeySet = ConcurrentHashMap.newKeySet();
        Intrinsics.checkNotNullExpressionValue(keySetViewNewKeySet, "newKeySet(...)");
        this.receivedSequences = keySetViewNewKeySet;
        this.nearbyUsersCount = 0;
        this.chatRangeUsersCount = 0;
        ResultHandler<SubscriptionSingleKey, UserLocations> resultHandlerAttachRequestHandler = null;
        this.myAvatarPosition = null;
        this.afterTeleport = false;
        this.myAvatarParcelDataIndex = -1;
        this.userLocationRequestHandler = new SimpleRequestHandler<SubscriptionSingleKey>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLMinimap.1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(SubscriptionSingleKey key) {
                Intrinsics.checkNotNullParameter(key, "key");
                ResultHandler resultHandler = SLMinimap.this.userLocationsResultHandler;
                if (resultHandler != null) {
                    resultHandler.onResultData(key, new UserLocations(SLMinimap.this.myAvatarPosition, SLMinimap.this.getMyAvatarHeading(), SLMinimap.this.userPositions));
                }
            }
        };
        this.userManager = UserManager.INSTANCE.getUserManager(agentCircuit.getCircuitInfo().agentID);
        UserManager userManager = this.userManager;
        if (userManager != null && (userLocationsPool = userManager.getUserLocationsPool()) != null) {
            resultHandlerAttachRequestHandler = userLocationsPool.attachRequestHandler(this.userLocationRequestHandler);
        }
        this.userLocationsResultHandler = resultHandlerAttachRequestHandler;
        SLAuthReply authReply = agentCircuit.getAuthReply();
        this.afterTeleport = (authReply == null || !authReply.fromTeleport || authReply.isTemporary) ? false : true;
        UserManager userManager2 = this.userManager;
        if (userManager2 == null || (mapLoadingProgressPool = userManager2.getMapLoadingProgressPool()) == null) {
            return;
        }
        mapLoadingProgressPool.setData(SubscriptionSingleKey.Value, new MapLoadingProgress(0, -1, SetsKt.emptySet(), false, false));
    }

    /* JADX INFO: compiled from: SLMinimap.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\"\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0012\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B=\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0003\u0012\u000e\b\u0002\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00030\u0006\u0012\b\b\u0002\u0010\u0007\u001a\u00020\b\u0012\b\b\u0002\u0010\t\u001a\u00020\b¢\u0006\u0002\u0010\nJ\t\u0010\u0011\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0003HÆ\u0003J\u000f\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00030\u0006HÆ\u0003J\t\u0010\u0014\u001a\u00020\bHÆ\u0003J\t\u0010\u0015\u001a\u00020\bHÆ\u0003JA\u0010\u0016\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\u000e\b\u0002\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00030\u00062\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\bHÆ\u0001J\u0013\u0010\u0017\u001a\u00020\b2\b\u0010\u0018\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0019\u001a\u00020\u0003HÖ\u0001J\t\u0010\u001a\u001a\u00020\u001bHÖ\u0001R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\u000bR\u0011\u0010\t\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\u000bR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0017\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00030\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\r¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$MapLoadingProgress;", "", "sequenceCount", "", "lastSequenceId", "receivedSequences", "", "isComplete", "", "isError", "(IILjava/util/Set;ZZ)V", "()Z", "getLastSequenceId", "()I", "getReceivedSequences", "()Ljava/util/Set;", "getSequenceCount", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "other", "hashCode", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class MapLoadingProgress {
        private final boolean isComplete;
        private final boolean isError;
        private final int lastSequenceId;
        private final Set<Integer> receivedSequences;
        private final int sequenceCount;

        public MapLoadingProgress() {
            this(0, 0, null, false, false, 31, null);
        }

        /* JADX WARN: Multi-variable type inference failed */
        public static /* synthetic */ MapLoadingProgress copy$default(MapLoadingProgress mapLoadingProgress, int i, int i2, Set set, boolean z, boolean z2, int i3, Object obj) {
            if ((i3 & 1) != 0) {
                i = mapLoadingProgress.sequenceCount;
            }
            if ((i3 & 2) != 0) {
                i2 = mapLoadingProgress.lastSequenceId;
            }
            int i4 = i2;
            if ((i3 & 4) != 0) {
                set = mapLoadingProgress.receivedSequences;
            }
            Set set2 = set;
            if ((i3 & 8) != 0) {
                z = mapLoadingProgress.isComplete;
            }
            boolean z3 = z;
            if ((i3 & 16) != 0) {
                z2 = mapLoadingProgress.isError;
            }
            return mapLoadingProgress.copy(i, i4, set2, z3, z2);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final int component1() {
            return this.sequenceCount;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final int component2() {
            return this.lastSequenceId;
        }

        public final Set<Integer> component3() {
            return this.receivedSequences;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final boolean component4() {
            return this.isComplete;
        }

        /* JADX INFO: renamed from: component5, reason: from getter */
        public final boolean component5() {
            return this.isError;
        }

        public final MapLoadingProgress copy(int sequenceCount, int lastSequenceId, Set<Integer> receivedSequences, boolean isComplete, boolean isError) {
            Intrinsics.checkNotNullParameter(receivedSequences, "receivedSequences");
            return new MapLoadingProgress(sequenceCount, lastSequenceId, receivedSequences, isComplete, isError);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof MapLoadingProgress)) {
                return false;
            }
            MapLoadingProgress mapLoadingProgress = (MapLoadingProgress) other;
            return this.sequenceCount == mapLoadingProgress.sequenceCount && this.lastSequenceId == mapLoadingProgress.lastSequenceId && Intrinsics.areEqual(this.receivedSequences, mapLoadingProgress.receivedSequences) && this.isComplete == mapLoadingProgress.isComplete && this.isError == mapLoadingProgress.isError;
        }

        public int hashCode() {
            return (((((((Integer.hashCode(this.sequenceCount) * 31) + Integer.hashCode(this.lastSequenceId)) * 31) + this.receivedSequences.hashCode()) * 31) + Boolean.hashCode(this.isComplete)) * 31) + Boolean.hashCode(this.isError);
        }

        public String toString() {
            return "MapLoadingProgress(sequenceCount=" + this.sequenceCount + ", lastSequenceId=" + this.lastSequenceId + ", receivedSequences=" + this.receivedSequences + ", isComplete=" + this.isComplete + ", isError=" + this.isError + ')';
        }

        public MapLoadingProgress(int sequenceCount, int lastSequenceId, Set<Integer> receivedSequences, boolean isComplete, boolean isError) {
            Intrinsics.checkNotNullParameter(receivedSequences, "receivedSequences");
            this.sequenceCount = sequenceCount;
            this.lastSequenceId = lastSequenceId;
            this.receivedSequences = receivedSequences;
            this.isComplete = isComplete;
            this.isError = isError;
        }

        public /* synthetic */ MapLoadingProgress(int i, int i2, Set set, boolean z, boolean z2, int i3, DefaultConstructorMarker defaultConstructorMarker) {
            this((i3 & 1) != 0 ? 0 : i, (i3 & 2) != 0 ? -1 : i2, (i3 & 4) != 0 ? SetsKt.emptySet() : set, (i3 & 8) != 0 ? false : z, (i3 & 16) != 0 ? false : z2);
        }

        public final int getSequenceCount() {
            return this.sequenceCount;
        }

        public final int getLastSequenceId() {
            return this.lastSequenceId;
        }

        public final Set<Integer> getReceivedSequences() {
            return this.receivedSequences;
        }

        public final boolean isComplete() {
            return this.isComplete;
        }

        public final boolean isError() {
            return this.isError;
        }
    }

    /* JADX INFO: compiled from: SLMinimap.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0010\u0015\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\u0005B'\b\u0016\u0012\u0006\u0010\u0006\u001a\u00020\u0000\u0012\u0006\u0010\u0007\u001a\u00020\u0003\u0012\u0006\u0010\b\u001a\u00020\u0003\u0012\u0006\u0010\t\u001a\u00020\n¢\u0006\u0002\u0010\u000bJ\u0006\u0010\u0012\u001a\u00020\u0013J\u000e\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0013R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\rR\u0011\u0010\u000f\u001a\u00020\n¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$MinimapBitmap;", "", "bitmapWidth", "", "bitmapHeight", "(II)V", "minimapBitmap", "xOffset", "yOffset", "patchColors", "", "(Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$MinimapBitmap;II[I)V", "getBitmapHeight", "()I", "getBitmapWidth", "colors", "getColors", "()[I", "makeBitmap", "Landroid/graphics/Bitmap;", "updateBitmap", "", "bitmap", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class MinimapBitmap {
        private final int bitmapHeight;
        private final int bitmapWidth;
        private final int[] colors;

        public final int getBitmapWidth() {
            return this.bitmapWidth;
        }

        public final int getBitmapHeight() {
            return this.bitmapHeight;
        }

        public final int[] getColors() {
            return this.colors;
        }

        public MinimapBitmap(int bitmapWidth, int bitmapHeight) {
            this.bitmapWidth = bitmapWidth;
            this.bitmapHeight = bitmapHeight;
            this.colors = new int[bitmapWidth * bitmapHeight];
        }

        public MinimapBitmap(MinimapBitmap minimapBitmap, int xOffset, int yOffset, int[] patchColors) {
            Intrinsics.checkNotNullParameter(minimapBitmap, "minimapBitmap");
            Intrinsics.checkNotNullParameter(patchColors, "patchColors");
            this.bitmapWidth = minimapBitmap.bitmapWidth;
            this.bitmapHeight = minimapBitmap.bitmapHeight;
            int[] iArrCopyOf = Arrays.copyOf(minimapBitmap.colors, minimapBitmap.colors.length);
            Intrinsics.checkNotNullExpressionValue(iArrCopyOf, "copyOf(...)");
            this.colors = iArrCopyOf;
            System.arraycopy(patchColors, 0, this.colors, (this.bitmapHeight * yOffset) + xOffset, patchColors.length);
        }

        public final Bitmap makeBitmap() {
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(this.colors, this.bitmapWidth, this.bitmapHeight, Bitmap.Config.ARGB_8888);
            Intrinsics.checkNotNullExpressionValue(bitmapCreateBitmap, "createBitmap(...)");
            return bitmapCreateBitmap;
        }

        public final void updateBitmap(Bitmap bitmap) {
            Intrinsics.checkNotNullParameter(bitmap, "bitmap");
            bitmap.setPixels(this.colors, 0, this.bitmapWidth, 0, 0, this.bitmapWidth, this.bitmapHeight);
        }
    }

    /* JADX INFO: compiled from: SLMinimap.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0007\n\u0002\b\t\b\u0016\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u001a\u0010\t\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000b\u0010\f\"\u0004\b\r\u0010\u000eR\u001a\u0010\u0004\u001a\u00020\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000f\u0010\u0010\"\u0004\b\u0011\u0010\u0012¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$UserLocation;", "", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "location", "Lcom/lumiyaviewer/lumiya/slproto/types/ImmutableVector;", "(Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;Lcom/lumiyaviewer/lumiya/slproto/types/ImmutableVector;)V", "getChatterID", "()Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "distance", "", "getDistance", "()F", "setDistance", "(F)V", "getLocation", "()Lcom/lumiyaviewer/lumiya/slproto/types/ImmutableVector;", "setLocation", "(Lcom/lumiyaviewer/lumiya/slproto/types/ImmutableVector;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class UserLocation {
        private final ChatterID chatterID;
        private volatile float distance;
        private volatile ImmutableVector location;

        public UserLocation(ChatterID chatterID, ImmutableVector location) {
            Intrinsics.checkNotNullParameter(chatterID, "chatterID");
            Intrinsics.checkNotNullParameter(location, "location");
            this.chatterID = chatterID;
            this.location = location;
            this.distance = Float.NaN;
        }

        public final ChatterID getChatterID() {
            return this.chatterID;
        }

        public final ImmutableVector getLocation() {
            return this.location;
        }

        public final void setLocation(ImmutableVector immutableVector) {
            Intrinsics.checkNotNullParameter(immutableVector, "<set-?>");
            this.location = immutableVector;
        }

        public final float getDistance() {
            return this.distance;
        }

        public final void setDistance(float f) {
            this.distance = f;
        }
    }

    /* JADX INFO: compiled from: SLMinimap.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\b\b\u0016\u0018\u00002\u00020\u0001B+\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0012\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\t0\u0007¢\u0006\u0002\u0010\nR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0013\u0010\u0002\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u001d\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\t0\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$UserLocations;", "", "myAvatarPosition", "Lcom/lumiyaviewer/lumiya/slproto/types/ImmutableVector;", "myAvatarHeading", "", "userPositions", "", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$UserLocation;", "(Lcom/lumiyaviewer/lumiya/slproto/types/ImmutableVector;FLjava/util/Map;)V", "getMyAvatarHeading", "()F", "getMyAvatarPosition", "()Lcom/lumiyaviewer/lumiya/slproto/types/ImmutableVector;", "getUserPositions", "()Ljava/util/Map;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class UserLocations {
        private final float myAvatarHeading;
        private final ImmutableVector myAvatarPosition;
        private final Map<UUID, UserLocation> userPositions;

        /* JADX WARN: Multi-variable type inference failed */
        public UserLocations(ImmutableVector myAvatarPosition, float myAvatarHeading, Map<UUID, ? extends UserLocation> userPositions) {
            Intrinsics.checkNotNullParameter(userPositions, "userPositions");
            this.myAvatarPosition = myAvatarPosition;
            this.myAvatarHeading = myAvatarHeading;
            this.userPositions = (Map<UUID, UserLocation>) (Map) userPositions;
        }

        public final ImmutableVector getMyAvatarPosition() {
            return this.myAvatarPosition;
        }

        public final float getMyAvatarHeading() {
            return this.myAvatarHeading;
        }

        public final Map<UUID, UserLocation> getUserPositions() {
            return this.userPositions;
        }
    }

    public final float getMyAvatarHeading() {
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        return (modules.getAvatarControl().getAgentHeading() * 3.1415927f) / 180.0f;
    }

    public final int getParcelIDAt(LLVector3 position) {
        int id;
        Intrinsics.checkNotNullParameter(position, "position");
        int index = getParcelDataIndex(new ImmutableVector(position.getX(), position.getY(), position.getZ()));
        if (index < 0 || index >= this.parcelIDs.length || (id = this.parcelIDs[index]) == 0) {
            return -1;
        }
        return id;
    }

    public final int getAgentParcelID() {
        int id;
        if (this.myAvatarParcelDataIndex < 0 || this.myAvatarParcelDataIndex >= this.parcelIDs.length || (id = this.parcelIDs[this.myAvatarParcelDataIndex]) == 0) {
            return -1;
        }
        return id;
    }

    /* BUILD 9.69: agent parcel data for the parcel
     * environment poll (owner / env version). */
    public final ParcelData getAgentParcelData() {
        if (this.myAvatarParcelDataIndex < 0
                || this.myAvatarParcelDataIndex
                        >= this.parcelIDs.length) {
            return null;
        }
        return this.parcels.get(Integer.valueOf(
                this.parcelIDs[this.myAvatarParcelDataIndex]));
    }

    private final int getParcelDataIndex(ImmutableVector immutableVector) {
        int floorX = (int) Math.floor((((double) immutableVector.x) * 64.0d) / 256.0d);
        int floorY = (int) Math.floor((((double) immutableVector.y) * 64.0d) / 256.0d);
        if (floorX < 0) {
            floorX = 0;
        } else if (floorX >= 64) {
            floorX = 63;
        }
        if (floorY < 0) {
            floorY = 0;
        } else if (floorY >= 64) {
            floorY = 63;
        }
        return (floorY * 64) + floorX;
    }

    public final void updateAvatarParcelData() {
        ParcelData parcelData;
        ChatterList chatterList;
        ActiveChattersManager activeChattersManager;
        if (this.myAvatarParcelDataIndex >= 0 && this.myAvatarParcelDataIndex < this.parcelIDs.length) {
            parcelData = this.parcels.get(Integer.valueOf(this.parcelIDs[this.myAvatarParcelDataIndex]));
        } else {
            parcelData = null;
        }
        if (parcelData != null && this.afterTeleport) {
            this.afterTeleport = false;
            UserManager userManager = this.userManager;
            if (userManager != null && (chatterList = userManager.getChatterList()) != null && (activeChattersManager = chatterList.getActiveChattersManager()) != null) {
                activeChattersManager.notifyTeleportComplete(parcelData.getName());
            }
        }
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        SLVoice voice = modules.getVoice();
        if (parcelData != null) {
            voice.setCurrentParcel(parcelData.getParcelID());
        }
        UserManager userManager2 = this.userManager;
        if (userManager2 != null) {
            userManager2.setCurrentLocationInfo(CurrentLocationInfo.INSTANCE.create(parcelData, this.nearbyUsersCount, this.chatRangeUsersCount, voice.getCurrentParcelVoiceChannel()));
        }
        // BUILD 8.0-diag (web media, Phase 0): the avatar's
        // own parcel data carries the parcel's web media;
        // hand it to the parcel media state (previously the
        // fields were parsed by nobody and dropped).
        if (parcelData != null) {
            ParcelMediaState.setFromParcelData(parcelData);
        } else {
            ParcelMediaState.clear();
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        /* BUILD 9.67: silence/reset the Privacy alarm
         * on sign-out/disconnect. */
        PrivacyAlarm.onDisconnect();
        if (this.userManager != null) {
            this.userManager.getUserLocationsPool().detachRequestHandler(this.userLocationRequestHandler);
        }
        super.HandleCloseCircuit();
    }

    @SLMessageHandler
    public final void HandleCoarseLocationUpdate(CoarseLocationUpdate coarseLocationUpdate) {
        ParcelData initialParcelData;
        UserManager userManager;
        SubscriptionPool<SubscriptionSingleKey, UserLocations> userLocationsPool;
        UUID userID;
        CoarseLocationUpdate coarseLocationUpdate2 = coarseLocationUpdate;
        Intrinsics.checkNotNullParameter(coarseLocationUpdate2, "coarseLocationUpdate");
        boolean myPositionChanged = false;
        boolean userListChanged = false;
        if (this.myAvatarParcelDataIndex >= 0 && this.myAvatarParcelDataIndex < this.parcelIDs.length) {
            initialParcelData = this.parcels.get(Integer.valueOf(this.parcelIDs[this.myAvatarParcelDataIndex]));
        } else {
            initialParcelData = null;
        }
        HashSet seenAgentUUIDs = new HashSet(coarseLocationUpdate2.Location_Fields.size());
        ParcelData currentParcelData = initialParcelData;
        Set<UUID> modifiedAgentUUIDs = null;
        int locSize = coarseLocationUpdate2.Location_Fields.size();
        int agentSize = coarseLocationUpdate2.AgentData_Fields.size();
        int limit = Math.min(locSize, agentSize);
        int i = 0;
        while (i < limit) {
            CoarseLocationUpdate.Location location = coarseLocationUpdate2.Location_Fields.get(i);
            Intrinsics.checkNotNullExpressionValue(location, "get(...)");
            CoarseLocationUpdate.Location location2 = location;
            boolean userListChanged2 = userListChanged;
            int locSize2 = locSize;
            ImmutableVector newPos = new ImmutableVector(location2.X, location2.Y, location2.Z * 4);
            if (i == coarseLocationUpdate2.Index_Field.You) {
                if (Objects.equal(newPos, this.myAvatarPosition)) {
                    agentSize = agentSize;
                    limit = limit;
                } else {
                    this.myAvatarPosition = newPos;
                    ImmutableVector immutableVector = this.myAvatarPosition;
                    Intrinsics.checkNotNull(immutableVector);
                    int newParcelIndex = getParcelDataIndex(immutableVector);
                    if (newParcelIndex != this.myAvatarParcelDataIndex) {
                        this.myAvatarParcelDataIndex = newParcelIndex;
                        if (this.myAvatarParcelDataIndex >= 0 && this.myAvatarParcelDataIndex < this.parcelIDs.length) {
                            ParcelData currentParcelData2 = this.parcels.get(Integer.valueOf(this.parcelIDs[this.myAvatarParcelDataIndex]));
                            currentParcelData = currentParcelData2;
                        }
                        myPositionChanged = true;
                        agentSize = agentSize;
                        limit = limit;
                    } else {
                        myPositionChanged = true;
                        agentSize = agentSize;
                        limit = limit;
                    }
                }
            } else {
                CoarseLocationUpdate.AgentData agentData = coarseLocationUpdate2.AgentData_Fields.get(i);
                Intrinsics.checkNotNullExpressionValue(agentData, "get(...)");
                CoarseLocationUpdate.AgentData agentData2 = agentData;
                UUID agentID = agentData2.AgentID;
                if (agentID == null || UUIDPool.ZeroUUID.equals(agentID)) {
                    agentSize = agentSize;
                    limit = limit;
                } else {
                    UserLocation existingLoc = this.userPositions.get(agentID);
                    boolean posChanged = false;
                    if (existingLoc != null) {
                        if (!newPos.equals(existingLoc.getLocation())) {
                            existingLoc.setLocation(newPos);
                            posChanged = true;
                        }
                    } else {
                        UserManager userManager2 = this.userManager;
                        if (userManager2 == null || (userID = userManager2.getUserID()) == null) {
                            userID = UUIDPool.ZeroUUID;
                        }
                        ChatterID.ChatterIDUser chatterID = ChatterID.INSTANCE.getUserChatterID(userID, agentID);
                        this.userPositions.put(agentID, new UserLocation(chatterID, newPos));
                        posChanged = true;
                        userListChanged2 = true;
                    }
                    if (posChanged) {
                        if (modifiedAgentUUIDs == null) {
                            modifiedAgentUUIDs = new HashSet();
                        }
                        modifiedAgentUUIDs.add(agentID);
                    }
                    seenAgentUUIDs.add(agentID);
                }
            }
            userListChanged = userListChanged2;
            i++;
            coarseLocationUpdate2 = coarseLocationUpdate;
            locSize = locSize2;
            agentSize = agentSize;
            limit = limit;
        }
        Iterator<UUID> it = this.userPositions.keySet().iterator();
        while (it.hasNext()) {
            UUID uuid = it.next();
            if (!seenAgentUUIDs.contains(uuid)) {
                it.remove();
                if (modifiedAgentUUIDs == null) {
                    Set modifiedAgentUUIDs2 = new HashSet();
                    modifiedAgentUUIDs = modifiedAgentUUIDs2;
                }
                modifiedAgentUUIDs.add(uuid);
                userListChanged = true;
            }
        }
        boolean distancesUpdated = false;
        ImmutableVector myPos = this.myAvatarPosition;
        if (myPos != null) {
            if (myPositionChanged) {
                for (UserLocation userLoc : this.userPositions.values()) {
                    userLoc.setDistance(myPos.distanceTo(userLoc.getLocation()));
                }
                distancesUpdated = true;
            } else if (modifiedAgentUUIDs != null) {
                for (UUID uuid2 : modifiedAgentUUIDs) {
                    UserLocation userLoc2 = this.userPositions.get(uuid2);
                    if (userLoc2 != null) {
                        userLoc2.setDistance(myPos.distanceTo(userLoc2.getLocation()));
                    }
                }
                distancesUpdated = true;
            }
        }
        boolean countChanged = false;
        if (distancesUpdated || userListChanged) {
            int chatRangeCount = 0;
            Iterator<UserLocation> it2 = this.userPositions.values().iterator();
            while (it2.hasNext()) {
                if (it2.next().getDistance() <= 20.0f) {
                    chatRangeCount++;
                }
            }
            if (chatRangeCount != this.chatRangeUsersCount) {
                this.chatRangeUsersCount = chatRangeCount;
                countChanged = true;
            }
            if (this.nearbyUsersCount != this.userPositions.size()) {
                this.nearbyUsersCount = this.userPositions.size();
                countChanged = true;
            }
        }
        if (!Intrinsics.areEqual(currentParcelData, initialParcelData) || countChanged) {
            requestUpdateAvatarParcelData();
        }
        UserManager userManager3 = this.userManager;
        ChatterList chatterList = userManager3 != null ? userManager3.getChatterList() : null;
        if (userListChanged && chatterList != null) {
            chatterList.updateList(ChatterListType.Nearby);
        }
        if (myPositionChanged) {
            if (chatterList != null) {
                chatterList.updateDistanceToAllUsers();
            }
        } else if (modifiedAgentUUIDs != null) {
            for (UUID uuid3 : modifiedAgentUUIDs) {
                if (chatterList != null) {
                    chatterList.updateDistanceToUser(uuid3);
                }
            }
        }
        if ((myPositionChanged || modifiedAgentUUIDs != null) && (userManager = this.userManager) != null && (userLocationsPool = userManager.getUserLocationsPool()) != null) {
            userLocationsPool.requestUpdate(SubscriptionSingleKey.Value);
        }
        /* BUILD 9.67: Privacy proximity alarm -- the
         * coarse update lists every other agent in this
         * region; hand the seen set to the alarm's
         * episode logic (once per arrival). */
        PrivacyAlarm.onRegionAgents(seenAgentUUIDs,
                getAgentCircuit());
    }

    @SLMessageHandler
    public final void HandleParcelOverlay(ParcelOverlay parcelOverlay) {
        SubscriptionSingleDataPool<MapLoadingProgress> mapLoadingProgressPool;
        SubscriptionSingleDataPool<MinimapBitmap> minimapBitmapPool;
        int i9;
        Intrinsics.checkNotNullParameter(parcelOverlay, "parcelOverlay");
        Debug.Log("ParcelOverlay: SequenceID = " + parcelOverlay.ParcelData_Field.SequenceID);
        byte[] bArr = parcelOverlay.ParcelData_Field.Data;
        Intrinsics.checkNotNull(bArr);
        int i = 64;
        int length = bArr.length / 64;
        int[] ints = new int[length * 4 * 64 * 4];
        int i2 = 0;
        int j = 0;
        while (true) {
            int i3 = 0;
            if (j < length) {
                int i4 = (parcelOverlay.ParcelData_Field.SequenceID * 16) + j;
                int k = 0;
                while (k < i) {
                    int i5 = i2;
                    int i7 = 0;
                    switch (bArr[i5] & 15) {
                        case 0:
                            i7 = Color.rgb(i3, 192, i3);
                            break;
                        case 1:
                            i7 = Color.rgb(32, 128, 32);
                            break;
                        case 2:
                            i7 = Color.rgb(i3, 128, 128);
                            break;
                        case 3:
                            i7 = Color.rgb(i3, 255, 255);
                            break;
                        case 4:
                            i7 = Color.rgb(128, 128, i3);
                            break;
                        case 5:
                            i7 = Color.rgb(255, 255, i3);
                            break;
                    }
                    if ((32 & bArr[i5]) != 0) {
                        int red = Color.red(i7);
                        int green = Color.green(i7);
                        int blue = Color.blue(i7);
                        int i8 = red + 64;
                        if (i8 < 255) {
                            i9 = blue;
                        } else {
                            int i10 = i8 - 255;
                            i8 -= i10;
                            green -= i10;
                            int blue2 = blue - i10;
                            if (green < 0) {
                                green = 0;
                            }
                            if (blue2 < 0) {
                                blue2 = 0;
                            }
                            i9 = blue2;
                        }
                        i7 = Color.rgb(i8, green, i9);
                    }
                    int pixelY = 0;
                    while (pixelY < 4) {
                        int rowOffset = ((((length * 4) - 1) - ((j * 4) + pixelY)) * 256) + (k * 4);
                        int pixelX = 0;
                        while (pixelX < 4) {
                            boolean hideBorder = (pixelY != 0 || i4 == 0 || (bArr[i5] & 128) == 0) && (pixelX != 0 || k == 0 || (bArr[i5] & 64) == 0);
                            ints[rowOffset + pixelX] = hideBorder ? i7 : -1;
                            pixelX++;
                        }
                        pixelY++;
                    }
                    i2 = i5 + 1;
                    k++;
                    i = 64;
                    i3 = 0;
                }
                j++;
                i = 64;
            } else {
                int sequenceID = parcelOverlay.ParcelData_Field.SequenceID;
                this.minimapBitmap = new MinimapBitmap(this.minimapBitmap, 0, (3 - sequenceID) * 64, ints);
                UserManager userManager = this.userManager;
                if (userManager != null && (minimapBitmapPool = userManager.getMinimapBitmapPool()) != null) {
                    minimapBitmapPool.setData(SubscriptionSingleKey.Value, this.minimapBitmap);
                }
                this.receivedSequences.add(Integer.valueOf(sequenceID));
                MapLoadingProgress progress = new MapLoadingProgress(this.receivedSequences.size(), sequenceID, new HashSet(this.receivedSequences), this.receivedSequences.size() >= 4, false);
                UserManager userManager2 = this.userManager;
                if (userManager2 == null || (mapLoadingProgressPool = userManager2.getMapLoadingProgressPool()) == null) {
                    return;
                }
                mapLoadingProgressPool.setData(SubscriptionSingleKey.Value, progress);
                return;
            }
        }
    }

    @SLEventQueueMessageHandler(eventName = SLCapEventQueue.CapsEventType.ParcelProperties)
    public final void HandleParcelProperties(LLSDNode event) {
        Intrinsics.checkNotNullParameter(event, "event");
        boolean avatarParcelChanged = false;
        try {
            LLSDNode parcelDataArray = event.byKey("ParcelData");
            int count = parcelDataArray.getCount();
            for (int i = 0; i < count; i++) {
                LLSDNode parcelNode = parcelDataArray.byIndex(i);
                try {
                    ParcelData parcelData = new ParcelData(parcelNode);
                    int parcelID = parcelData.getParcelID();
                    this.parcels.put(Integer.valueOf(parcelID), parcelData);
                    boolean[] bitmap = parcelData.getParcelBitmap();
                    if (bitmap != null) {
                        int len = Math.min(bitmap.length, this.parcelIDs.length);
                        for (int cell = 0; cell < len; cell++) {
                            if (bitmap[cell]) {
                                this.parcelIDs[cell] = parcelID;
                                if (cell == this.myAvatarParcelDataIndex) {
                                    avatarParcelChanged = true;
                                }
                            }
                        }
                    }
                } catch (LLSDException e) {
                    Debug.Warning(e);
                }
            }
        } catch (LLSDException e2) {
            Debug.Warning(e2);
        }
        if (avatarParcelChanged) {
            requestUpdateAvatarParcelData();
        }
    }

    public final Float getDistanceToUser(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        UserLocation userLocation = this.userPositions.get(uuid);
        return Float.valueOf(userLocation != null ? userLocation.getDistance() : Float.NaN);
    }

    public final LLVector3 getNearbyAgentLocation(UUID uuid) {
        SLGridConnection gridConn;
        SLParcelInfo sLParcelInfo;
        if (getGridConn() != null) {
            SLGridConnection gridConn2 = getGridConn();
            if ((gridConn2 != null ? gridConn2.parcelInfo : null) != null) {
                SLObjectInfo avatarObject = (uuid == null || (gridConn = getGridConn()) == null || (sLParcelInfo = gridConn.parcelInfo) == null) ? null : sLParcelInfo.getAvatarObject(uuid);
                SLObjectInfo avatarObject2 = avatarObject;
                if (avatarObject2 != null) {
                    return avatarObject2.getAbsolutePosition();
                }
            }
        }
        if (!Objects.equal(uuid, getCircuitInfoField().agentID) || this.myAvatarPosition == null) {
            return null;
        }
        ImmutableVector immutableVector = this.myAvatarPosition;
        Intrinsics.checkNotNull(immutableVector);
        float f = immutableVector.x;
        ImmutableVector immutableVector2 = this.myAvatarPosition;
        Intrinsics.checkNotNull(immutableVector2);
        float f2 = immutableVector2.y;
        ImmutableVector immutableVector3 = this.myAvatarPosition;
        Intrinsics.checkNotNull(immutableVector3);
        return new LLVector3(f, f2, immutableVector3.z);
    }

    public final List<ChatterID> getNearbyChatterList() {
        ArrayList arrayList = new ArrayList(this.userPositions.size());
        for (UserLocation userLocation : this.userPositions.values()) {
            arrayList.add(userLocation.getChatterID());
        }
        return arrayList;
    }

    public final void requestUpdateAvatarParcelData() {
        getAgentCircuit().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLMinimap$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                SLMinimap.requestUpdateAvatarParcelData$lambda$1(SLMinimap.this);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void requestUpdateAvatarParcelData$lambda$1(SLMinimap this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.updateAvatarParcelData();
    }
}
