package com.lumiyaviewer.lumiya.slproto.modules;

import kotlin.text.KtTextDefaults;

import androidx.core.view.InputDeviceCompat;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableSet;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.react.AsyncRequestHandler;
import com.lumiyaviewer.lumiya.react.RequestHandler;
import com.lumiyaviewer.lumiya.react.ResultHandler;
import com.lumiyaviewer.lumiya.react.SimpleRequestHandler;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.render.HeadTransformCompat;
import com.lumiyaviewer.lumiya.render.avatar.AvatarVisualState;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.SLParcelInfo;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatPermissionRequestEvent;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.messages.AgentAnimation;
import com.lumiyaviewer.lumiya.slproto.messages.AgentRequestSit;
import com.lumiyaviewer.lumiya.slproto.messages.AgentSit;
import com.lumiyaviewer.lumiya.slproto.messages.AgentUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarAnimation;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarSitResponse;
import com.lumiyaviewer.lumiya.slproto.messages.ScriptAnswerYes;
import com.lumiyaviewer.lumiya.slproto.messages.RevokePermissions;
import com.lumiyaviewer.lumiya.slproto.messages.ScriptQuestion;
import com.lumiyaviewer.lumiya.slproto.messages.SetAlwaysRun;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.types.AgentPosition;
import com.lumiyaviewer.lumiya.slproto.types.CameraParams;
import com.lumiyaviewer.lumiya.slproto.types.ImmutableVector;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.users.manager.MyAvatarState;
import com.lumiyaviewer.lumiya.slproto.users.manager.ObjectsManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLAvatarControl.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000®\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0010\n\u0002\u0018\u0002\n\u0002\b\u001d\b\u0016\u0018\u0000 z2\u00020\u0001:\u0002yzB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0016\u00104\u001a\u0002052\u0006\u00106\u001a\u0002072\u0006\u00108\u001a\u000209J\u0006\u0010:\u001a\u000205J\u0006\u0010;\u001a\u000205J\u0010\u0010<\u001a\u0002052\b\u0010=\u001a\u0004\u0018\u00010>J\u0006\u0010?\u001a\u000205J\u0010\u0010@\u001a\u0002052\u0006\u0010A\u001a\u00020BH\u0007J\b\u0010C\u001a\u000205H\u0016J\u0010\u0010D\u001a\u0002052\u0006\u0010E\u001a\u00020FH\u0007J\u001e\u0010G\u001a\u0002052\u0006\u0010=\u001a\u00020>2\u0006\u0010H\u001a\u00020>2\u0006\u0010I\u001a\u00020\u0006J\b\u0010J\u001a\u000205H\u0002J\u000e\u0010K\u001a\u0002052\u0006\u0010L\u001a\u00020MJ\b\u0010N\u001a\u000205H\u0002J\u0006\u0010O\u001a\u000205J\u0010\u0010P\u001a\u0002052\b\u0010=\u001a\u0004\u0018\u00010>J\u0006\u0010Q\u001a\u000205J\u000e\u0010R\u001a\u0002052\u0006\u0010I\u001a\u00020\u0006J\u0006\u0010S\u001a\u000205J\u0006\u0010T\u001a\u000205J\u0016\u0010U\u001a\u00020\t2\u0006\u0010V\u001a\u00020\u00102\u0006\u0010\u0018\u001a\u00020\u0019J\u0006\u0010W\u001a\u00020\fJ\u0006\u0010X\u001a\u00020\u000eJ\b\u0010Y\u001a\u00020\tH\u0002J\u0006\u0010Z\u001a\u00020\tJ\u0006\u0010[\u001a\u00020%J\u001e\u0010\\\u001a\u0002052\u0006\u0010]\u001a\u00020^2\u0006\u0010V\u001a\u00020\u00102\u0006\u0010\u0018\u001a\u00020\u0019J\u0016\u0010_\u001a\u0002052\u0006\u0010=\u001a\u00020>2\u0006\u0010`\u001a\u00020\tJ\u0016\u0010a\u001a\u0002052\u0006\u0010b\u001a\u00020\f2\u0006\u0010c\u001a\u00020\fJ\u0016\u0010d\u001a\u0002052\u0006\u0010b\u001a\u00020\f2\u0006\u0010c\u001a\u00020\fJ.\u0010e\u001a\u0002052\u0006\u0010b\u001a\u00020\f2\u0006\u0010c\u001a\u00020\f2\u0006\u0010f\u001a\u00020\f2\u0006\u0010g\u001a\u00020\f2\u0006\u0010h\u001a\u00020\fJ\b\u0010i\u001a\u000205H\u0002J\b\u0010j\u001a\u000205H\u0002J\u0006\u0010k\u001a\u00020\u0006J\u0018\u0010l\u001a\u0002052\u0006\u0010I\u001a\u00020\u00062\u0006\u0010m\u001a\u00020\u0006H\u0002J\u000e\u0010n\u001a\u0002052\u0006\u0010b\u001a\u00020\fJ\u0018\u0010o\u001a\u0002052\u0006\u0010V\u001a\u00020\u00102\b\u0010p\u001a\u0004\u0018\u00010\u0010J\u000e\u0010q\u001a\u0002052\u0006\u0010`\u001a\u00020\tJ\u000e\u0010r\u001a\u0002052\u0006\u0010`\u001a\u00020\tJ&\u0010s\u001a\u0002052\u0006\u0010b\u001a\u00020\f2\u0006\u0010c\u001a\u00020\f2\u0006\u0010f\u001a\u00020\f2\u0006\u0010g\u001a\u00020\fJ\u000e\u0010t\u001a\u0002052\u0006\u0010b\u001a\u00020\fJ\u0006\u0010u\u001a\u000205J\u0006\u0010v\u001a\u000205J\u0006\u0010w\u001a\u000205J\u0006\u0010x\u001a\u000205R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0013\u001a\b\u0018\u00010\u0014R\u00020\u0000X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0015\u001a\b\u0012\u0004\u0012\u00020\u00170\u0016X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0019X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010!\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010#\u001a\u0010\u0012\u0004\u0012\u00020\u0017\u0012\u0004\u0012\u00020%\u0018\u00010$X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010&\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010'\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020)X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010*\u001a\u00020+X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010,\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010-\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010.\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010/\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u00100\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00101\u001a\u00020)X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u00102\u001a\u0004\u0018\u000103X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006{"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarControl;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;)V", "ActiveMotionMask", "", "AgentMotionMask", "AgentWantSitOnGround", "", "AgentWantStand", "agentHeading", "", "agentPosition", "Lcom/lumiyaviewer/lumiya/slproto/types/AgentPosition;", "agentUpdateCameraCenter", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "agentUpdateScheduleLock", "", "agentUpdateTask", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarControl$AgentUpdateTimerTask;", "avatarStateRequestHandler", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "cameraParams", "Lcom/lumiyaviewer/lumiya/slproto/types/CameraParams;", "cammingLock", "enableAgentUpdates", "initialAnimCount", "isCamming", "isFlying", "isGroundSitting", "isManualCamming", "isTurning", "lastTurnedAngle", "myAvatarStateResultHandler", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/MyAvatarState;", "needClearAnims", "needFastUpdates", "objectSitSinceMs", "", "parcelInfo", "Lcom/lumiyaviewer/lumiya/slproto/SLParcelInfo;", "sitOnGroundFlagCount", "standAssertRemaining", "standAssertWasGroundSit", "turningLock", "turningSpeed", "turningStartTime", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "ApplyAvatarAnimation", "", "sLObjectAvatarInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectAvatarInfo;", "avatarAnimation", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAnimation;", "DisableFastUpdates", "EnableFastUpdates", "ForceSitOnObject", "uuid", "Ljava/util/UUID;", "ForceStand", "HandleAvatarSitResponse", "avatarSitResponse", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarSitResponse;", "HandleCloseCircuit", "HandleScriptQuestion", "scriptQuestion", "Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptQuestion;", "ScriptAnswerYes", "uuid2", "i", "SendAgentAnimation", "SendAgentUpdate", "sLDrawDistance", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLDrawDistance;", "SendStandStopAnimations", "SitOnGround", "SitOnObject", "Stand", "StartAgentMotion", "StopAgentMotion", "StopAvatarAnimations", "getAgentAndCameraPosition", "lLVector3", "getAgentHeading", "getAgentPosition", "getIsFlying", "getIsManualCamming", "getMyAvatarState", "getVRCamera", "headTransformCompat", "Lcom/lumiyaviewer/lumiya/render/HeadTransformCompat;", "playAnimation", "z", "processCameraFling", "f", "f2", "processCameraRotate", "processCameraZoom", "f3", "f4", "f5", "processStopAvatarAnimations", "rescheduleAgentUpdate", "resyncAnimations", "scheduleAgentUpdate", "i2", "setAgentHeading", "setAgentPosition", "lLVector32", "setCameraManualControl", "setEnableAgentUpdates", "startCameraManualControl", "startTurning", "stopCameraManualControl", "stopCamming", "stopFlying", "stopTurning", "AgentUpdateTimerTask", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLAvatarControl extends SLModule {
    private static final int IDLE_AGENT_UPDATE_INTERVAL = 2000;
    public static final float MANUAL_FLY_SPEED = 1.0f;
    public static final float MANUAL_MOVE_SPEED = 1.0f;
    public static final float MANUAL_STRAFE_SPEED = 1.0f;
    public static final float MANUAL_TURN_SPEED = 45.0f;
    private static final int MIN_AGENT_UPDATE_INTERVAL = 200;
    private static final int STAND_ASSERT_COUNT = 10;
    private static final UUID animUUID_Falldown;
    private static final UUID animUUID_Land;
    private static final UUID animUUID_PreJump;
    private static final UUID animUUID_Run;
    private static final UUID animUUID_Softland;
    private static final UUID animUUID_Stand;
    private static final UUID animUUID_Standup;
    private static final UUID animUUID_Walk;
    private volatile int ActiveMotionMask;
    private volatile int AgentMotionMask;
    private volatile boolean AgentWantSitOnGround;
    private volatile boolean AgentWantStand;
    private volatile float agentHeading;
    private final AgentPosition agentPosition;
    private final LLVector3 agentUpdateCameraCenter;
    private final Object agentUpdateScheduleLock;
    private volatile AgentUpdateTimerTask agentUpdateTask;
    private final RequestHandler<SubscriptionSingleKey> avatarStateRequestHandler;
    private final CameraParams cameraParams;
    private final Object cammingLock;
    private volatile boolean enableAgentUpdates;
    private volatile int initialAnimCount;
    private boolean isCamming;
    private volatile boolean isFlying;
    private volatile boolean isGroundSitting;
    private volatile boolean isAlwaysRun;
    private boolean isManualCamming;
    private boolean isTurning;
    private float lastTurnedAngle;
    private ResultHandler<SubscriptionSingleKey, MyAvatarState> myAvatarStateResultHandler;
    private volatile boolean needClearAnims;
    private volatile int needFastUpdates;
    private volatile long objectSitSinceMs;
    private final SLParcelInfo parcelInfo;
    private volatile int sitOnGroundFlagCount;
    private volatile int standAssertRemaining;
    private volatile boolean standAssertWasGroundSit;
    private final Object turningLock;
    private float turningSpeed;
    private long turningStartTime;
    private final UserManager userManager;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLAvatarControl(SLAgentCircuit agentCircuit) {
        super(agentCircuit);
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        this.AgentWantStand = true;
        this.agentPosition = new AgentPosition();
        this.agentUpdateCameraCenter = new LLVector3();
        this.agentUpdateScheduleLock = new Object();
        this.cameraParams = new CameraParams();
        this.cammingLock = new Object();
        this.initialAnimCount = 5;
        this.needClearAnims = true;
        this.needFastUpdates = 10;
        this.turningLock = new Object();
        this.avatarStateRequestHandler = new AsyncRequestHandler(getAgentCircuit(), new SimpleRequestHandler<SubscriptionSingleKey>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLAvatarControl.1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(SubscriptionSingleKey subscriptionSingleKey) {
                Intrinsics.checkNotNullParameter(subscriptionSingleKey, "subscriptionSingleKey");
                ResultHandler resultHandler = SLAvatarControl.this.myAvatarStateResultHandler;
                if (resultHandler != null) {
                    resultHandler.onResultData(subscriptionSingleKey, SLAvatarControl.this.getMyAvatarState());
                }
            }
        });
        SLGridConnection gridConnection = getAgentCircuit().getGridConnection();
        Intrinsics.checkNotNull(gridConnection);
        this.parcelInfo = gridConnection.parcelInfo;
        this.userManager = UserManager.INSTANCE.getUserManager(getAgentCircuit().getAgentUUID());
        if (this.userManager != null) {
            this.myAvatarStateResultHandler = this.userManager.getObjectsManager().myAvatarState().attachRequestHandler(this.avatarStateRequestHandler);
        } else {
            this.myAvatarStateResultHandler = null;
        }
    }

    static {
        UUID uuidFromString = UUID.fromString("7a4e87fe-de39-6fcb-6223-024b00893244");
        Intrinsics.checkNotNullExpressionValue(uuidFromString, "fromString(...)");
        animUUID_PreJump = uuidFromString;
        UUID uuidFromString2 = UUID.fromString("f4f00d6e-b9fe-9292-f4cb-0ae06ea58d57");
        Intrinsics.checkNotNullExpressionValue(uuidFromString2, "fromString(...)");
        animUUID_Softland = uuidFromString2;
        UUID uuidFromString3 = UUID.fromString("666307d9-a860-572d-6fd4-c3ab8865c094");
        Intrinsics.checkNotNullExpressionValue(uuidFromString3, "fromString(...)");
        animUUID_Falldown = uuidFromString3;
        UUID uuidFromString4 = UUID.fromString("7a17b059-12b2-41b1-570a-186368b6aa6f");
        Intrinsics.checkNotNullExpressionValue(uuidFromString4, "fromString(...)");
        animUUID_Land = uuidFromString4;
        UUID uuidFromString5 = UUID.fromString("05ddbff8-aaa9-92a1-2b74-8fe77a29b445");
        Intrinsics.checkNotNullExpressionValue(uuidFromString5, "fromString(...)");
        animUUID_Run = uuidFromString5;
        UUID uuidFromString6 = UUID.fromString("6ed24bd8-91aa-4b12-ccc7-c97c857ab4e0");
        Intrinsics.checkNotNullExpressionValue(uuidFromString6, "fromString(...)");
        animUUID_Walk = uuidFromString6;
        UUID uuidFromString7 = UUID.fromString("2408fe9e-df1d-1d7d-f4ff-1384fa7b350f");
        Intrinsics.checkNotNullExpressionValue(uuidFromString7, "fromString(...)");
        animUUID_Stand = uuidFromString7;
        UUID uuidFromString8 = UUID.fromString("3da1d753-028a-5446-24f3-9c9b856d9422");
        Intrinsics.checkNotNullExpressionValue(uuidFromString8, "fromString(...)");
        animUUID_Standup = uuidFromString8;
    }

    /* JADX INFO: compiled from: SLAvatarControl.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\b\u0082\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u0005\u001a\u00020\u0003J\b\u0010\u0006\u001a\u00020\u0007H\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarControl$AgentUpdateTimerTask;", "Ljava/util/TimerTask;", "scheduledInterval", "", "(Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarControl;I)V", "getScheduledInterval", "run", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class AgentUpdateTimerTask extends TimerTask {
        private final int scheduledInterval;

        public AgentUpdateTimerTask(int scheduledInterval) {
            this.scheduledInterval = scheduledInterval;
        }

        public final int getScheduledInterval() {
            return this.scheduledInterval;
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            /* BUILD 9.96: a throw here killed the Timer
             * (agent updates stopped for the session);
             * modules can be null before login completes. */
            try {
                if (SLAvatarControl.this.enableAgentUpdates) {
                    SLModules modules = SLAvatarControl.this
                            .getAgentCircuit().getModules();
                    if (modules != null) {
                        SLAvatarControl.this.SendAgentUpdate(
                                modules.getDrawDistance());
                    }
                }
            } catch (Throwable t) {
                com.lumiyaviewer.lumiya.Debug.Log(
                        "AgentUpdateTimerTask threw: " + t);
            }
        }
    }

    private final void SendStandStopAnimations() {
        for (UUID animUUID : AvatarVisualState.INSTANCE.drainStandStopPending(getCircuitInfoField().agentID)) {
            AgentAnimation agentAnimation = new AgentAnimation();
            agentAnimation.AgentData_Field.AgentID = getCircuitInfoField().agentID;
            agentAnimation.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
            AgentAnimation.AnimationList animationList = new AgentAnimation.AnimationList();
            animationList.AnimID = animUUID;
            animationList.StartAnim = false;
            agentAnimation.AnimationList_Fields.add(animationList);
            agentAnimation.setReliable(true);
            SendMessage(agentAnimation);
            Debug.Printf("AnimSelf: stand stop sent for %s (sim still listed it after stand)", animUUID);
        }
    }

    private final void SendAgentAnimation() {
        AgentAnimation agentAnimation = new AgentAnimation();
        agentAnimation.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        agentAnimation.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        AgentAnimation.AnimationList animationList = new AgentAnimation.AnimationList();
        animationList.AnimID = UUIDPool.ZeroUUID;
        animationList.StartAnim = false;
        agentAnimation.AnimationList_Fields.add(animationList);
        agentAnimation.setReliable(true);
        SendMessage(agentAnimation);
        AgentAnimation agentAnimation2 = new AgentAnimation();
        agentAnimation2.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        agentAnimation2.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        AgentAnimation.AnimationList animationList2 = new AgentAnimation.AnimationList();
        animationList2.AnimID = animUUID_Stand;
        animationList2.StartAnim = true;
        agentAnimation2.AnimationList_Fields.add(animationList2);
        agentAnimation2.setReliable(true);
        SendMessage(agentAnimation2);
    }

    public final void SendAgentUpdate(SLDrawDistance sLDrawDistance) {
        UserManager userManager;
        ObjectsManager objectsManager;
        SubscriptionPool<SubscriptionSingleKey, MyAvatarState> subscriptionPoolMyAvatarState;
        boolean standLumpSent;
        Intrinsics.checkNotNullParameter(sLDrawDistance, "sLDrawDistance");
        boolean wasGroundSitting = this.isGroundSitting;
        if (this.agentPosition.getPosition(this.agentUpdateCameraCenter)) {
            SendStandStopAnimations();
            this.ActiveMotionMask = this.AgentMotionMask;
            AgentUpdate agentUpdate = new AgentUpdate();
            agentUpdate.AgentData_Field.AgentID = getCircuitInfoField().agentID;
            agentUpdate.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
            if (!this.isCamming) {
                this.agentHeading = this.cameraParams.getHeading();
            }
            double d = (((double) this.agentHeading) * 3.141592653589793d) / 180.0d;
            Debug.Printf("AgentUpdate: agent heading %.2f", Float.valueOf(this.agentHeading));
            float cos = (float) Math.cos(d);
            float sin = (float) Math.sin(d);
            LLQuaternion mayaQ = LLQuaternion.INSTANCE.mayaQ(0.0f, 0.0f, this.agentHeading, LLQuaternion.Order.YZX);
            agentUpdate.AgentData_Field.BodyRotation = mayaQ;
            agentUpdate.AgentData_Field.HeadRotation = mayaQ;
            agentUpdate.AgentData_Field.CameraCenter = this.agentUpdateCameraCenter;
            if (sLDrawDistance.is3DViewEnabled()) {
                agentUpdate.AgentData_Field.CameraAtAxis = new LLVector3(cos, sin, 0.0f);
                agentUpdate.AgentData_Field.CameraLeftAxis = new LLVector3(-sin, cos, 0.0f);
                agentUpdate.AgentData_Field.CameraUpAxis = new LLVector3(0.0f, 0.0f, 1.0f);
            } else {
                agentUpdate.AgentData_Field.CameraAtAxis = new LLVector3(0.0f, 0.0f, 1.0f);
                agentUpdate.AgentData_Field.CameraLeftAxis = new LLVector3(1.0f, 0.0f, 0.0f);
                agentUpdate.AgentData_Field.CameraUpAxis = new LLVector3(0.0f, 1.0f, 0.0f);
            }
            agentUpdate.AgentData_Field.Far = sLDrawDistance.getDrawDistanceForUpdate();
            if (this.needClearAnims) {
                agentUpdate.AgentData_Field.ControlFlags |= 49152;
            }
            if (this.initialAnimCount > 0) {
                agentUpdate.AgentData_Field.ControlFlags = 49152 | agentUpdate.AgentData_Field.ControlFlags;
                this.initialAnimCount--;
            }
            boolean z = true;
            if (this.AgentWantStand) {
                agentUpdate.AgentData_Field.ControlFlags |= 114688;
                this.AgentWantStand = false;
                this.AgentWantSitOnGround = false;
                this.sitOnGroundFlagCount = 0;
                this.isGroundSitting = false;
                this.needClearAnims = true;
                this.needFastUpdates = 10;
                this.standAssertRemaining = 10;
                this.standAssertWasGroundSit = wasGroundSitting;
                standLumpSent = true;
            } else {
                if (this.AgentWantSitOnGround || this.sitOnGroundFlagCount > 0) {
                    agentUpdate.AgentData_Field.ControlFlags |= 180224;
                    if (this.AgentWantSitOnGround) {
                        this.AgentWantSitOnGround = false;
                        this.isGroundSitting = true;
                        this.sitOnGroundFlagCount = 10;
                        this.needFastUpdates = 10;
                        this.standAssertRemaining = 0;
                        this.standAssertWasGroundSit = false;
                    } else {
                        this.sitOnGroundFlagCount--;
                    }
                } else {
                    if ((this.ActiveMotionMask & 2) != 0) {
                        agentUpdate.AgentData_Field.ControlFlags |= InputDeviceCompat.SOURCE_GAMEPAD;
                    }
                    if ((this.ActiveMotionMask & 4) != 0) {
                        agentUpdate.AgentData_Field.ControlFlags |= 1026;
                    }
                    if ((this.ActiveMotionMask & 32) != 0) {
                        agentUpdate.AgentData_Field.ControlFlags |= 2052;
                    }
                    if ((this.ActiveMotionMask & 64) != 0) {
                        agentUpdate.AgentData_Field.ControlFlags |= 2056;
                    }
                    if ((this.ActiveMotionMask & 8) != 0) {
                        agentUpdate.AgentData_Field.ControlFlags |= 4112;
                    }
                    if ((this.ActiveMotionMask & 16) != 0) {
                        agentUpdate.AgentData_Field.ControlFlags |= 4128;
                    }
                }
                standLumpSent = false;
            }
            boolean standLumpSent2 = this.isFlying;
            if (standLumpSent2) {
                agentUpdate.AgentData_Field.ControlFlags |= 8192;
            }
            if (!standLumpSent && this.standAssertRemaining > 0) {
                try {
                    SLObjectAvatarInfo agentAvatar = this.parcelInfo.getAgentAvatar();
                    if ((agentAvatar != null ? agentAvatar.getParentObject() : null) == null) {
                        z = false;
                    }
                } catch (Exception e) {
                    z = false;
                }
                boolean stillParented = z;
                if (stillParented || this.standAssertWasGroundSit) {
                    agentUpdate.AgentData_Field.ControlFlags = 114688 | agentUpdate.AgentData_Field.ControlFlags;
                    this.standAssertRemaining--;
                    if (this.standAssertRemaining == 0) {
                        this.standAssertWasGroundSit = false;
                    }
                } else {
                    this.standAssertRemaining = 0;
                    this.standAssertWasGroundSit = false;
                }
            }
            agentUpdate.setReliable(false);
            SendMessage(agentUpdate);
            if (this.needClearAnims) {
                SendAgentAnimation();
                this.needClearAnims = false;
            }
            if (this.needFastUpdates > 0) {
                this.needFastUpdates--;
            }
        }
        rescheduleAgentUpdate();
        if (this.isGroundSitting != wasGroundSitting && (userManager = this.userManager) != null && (objectsManager = userManager.getObjectsManager()) != null && (subscriptionPoolMyAvatarState = objectsManager.myAvatarState()) != null) {
            subscriptionPoolMyAvatarState.requestUpdate(SubscriptionSingleKey.Value);
        }
    }

    private final synchronized boolean getIsFlying() {
        return this.isFlying;
    }

    public final MyAvatarState getMyAvatarState() {
        boolean z;
        int i;
        boolean z3;
        boolean z4 = false;
        boolean isFlying = getIsFlying();
        SLObjectAvatarInfo agentAvatar = this.parcelInfo.getAgentAvatar();
        if (agentAvatar != null) {
            SLObjectInfo parentObject = agentAvatar.getParentObject();
            if (parentObject != null) {
                int i2 = parentObject.getLocalID();
                if (this.objectSitSinceMs == 0) {
                    this.objectSitSinceMs = System.currentTimeMillis();
                }
                z = true;
                i = i2;
            } else {
                this.objectSitSinceMs = 0L;
                boolean z2 = this.isGroundSitting;
                z = z2;
                i = 0;
            }
            try {
                Iterator<SLObjectInfo> it = agentAvatar.getTreeNode().iterator();
                while (true) {
                    if (!it.hasNext()) {
                        z3 = false;
                        break;
                    }
                    SLObjectInfo next = it.next();
                    int attachmentID = next.getAttachmentID();
                    SLAttachmentPoint attachmentPoint = (attachmentID < 0 || attachmentID >= 56) ? null : SLAttachmentPoint.attachmentPoints[attachmentID];
                    String strNullToEmpty = Strings.nullToEmpty(next.getName());
                    Intrinsics.checkNotNullExpressionValue(strNullToEmpty, "nullToEmpty(...)");
                    Iterator<SLObjectInfo> it2 = it;
                    if (KtTextDefaults.startsWith$default(strNullToEmpty, "#", false, 2, (Object) null) || attachmentID < 0 || attachmentID >= 56 || attachmentPoint == null || !attachmentPoint.getIsHUD()) {
                        it = it2;
                    } else {
                        z3 = true;
                        break;
                    }
                }
                z4 = z3;
            } catch (NoSuchElementException e) {
                Debug.Warning(e);
            }
        } else {
            this.objectSitSinceMs = 0L;
            z = false;
            i = 0;
        }
        return MyAvatarState.INSTANCE.create(z, i, isFlying, z4);
    }

    /* BUILD 9.108: Stop All Animations, Firestorm parity
     * (llagent.cpp stopCurrentAnimations +
     * sendAnimationStateReset + sendRevokePermissions;
     * RevokePermsOnStopAnimation defaults on). The old
     * path only sent AgentAnimation stops: scripted
     * animations (AO/furniture) kept their trigger +
     * override permissions and restarted instantly, and
     * nothing stopped locally, so the button appeared
     * dead. Now: stop locally, stop on the server,
     * reset animation-state overrides (null anim),
     * revoke trigger+override permissions region-wide,
     * stand if seated (sit permission revoked), and
     * re-assert the default stand. */
    public static int stopAllRevokePermissions() {
        // llscriptruntimeperms.h permbits: trigger
        // animation 1<<4, override animations 1<<15.
        // Only these bits are honoured by the server.
        return (1 << 4) | (1 << 15);
    }

    public static java.util.List<UUID> stopAllAnimIds(
            java.util.Collection<UUID> running) {
        java.util.List<UUID> out =
                new java.util.ArrayList<>();
        if (running != null) {
            for (UUID uuid : running) {
                if (uuid != null
                        && !uuid.equals(animUUID_Stand)
                        && !uuid.equals(UUIDPool.ZeroUUID)
                        && !out.contains(uuid)) {
                    out.add(uuid);
                }
            }
        }
        return out;
    }

    /* BUILD 9.171: own typing animation request
     * (Firestorm ANIM_AGENT_TYPE start/stop).
     * Start honours typing_animation; stop is
     * always sent so the animation cannot stick
     * if the setting flips mid-typing. */
    public final void sendTypingAnimation9171(
            boolean start) {
        try {
            if (start && !com.lumiyaviewer.lumiya
                    .GlobalOptions.INSTANCE
                    .getInstance()
                    .typingAnimationEnabled) {
                return;
            }
            AgentAnimation msg = newAgentAnimation();
            AgentAnimation.AnimationList entry =
                    new AgentAnimation.AnimationList();
            entry.AnimID = com.lumiyaviewer.lumiya
                    .slproto.chat.Typing9171
                    .TYPING_ANIM_UUID;
            entry.StartAnim = start;
            msg.AnimationList_Fields.add(entry);
            SendMessage(msg);
            if (start) {
                com.lumiyaviewer.lumiya.slproto.chat
                        .Typing9171.animStarted9171++;
            } else {
                com.lumiyaviewer.lumiya.slproto.chat
                        .Typing9171.animStopped9171++;
            }
        } catch (Throwable ignored) {
        }
    }

    private AgentAnimation newAgentAnimation() {
        AgentAnimation msg = new AgentAnimation();
        msg.AgentData_Field.AgentID =
                getCircuitInfoField().agentID;
        msg.AgentData_Field.SessionID =
                getCircuitInfoField().sessionID;
        msg.setReliable(true);
        return msg;
    }

    private final void processStopAvatarAnimations() {
        SLObjectAvatarInfo agentAvatar = null;
        SLGridConnection gridConnLocal = getGridConn();
        if (gridConnLocal != null) {
            agentAvatar =
                    gridConnLocal.parcelInfo.getAgentAvatar();
        }
        java.util.List<UUID> stopIds = stopAllAnimIds(
                agentAvatar == null ? null
                        : new java.util.ArrayList<>(
                                agentAvatar
                                        .getAvatarVisualState()
                                        .getRunningAnimations()));
        boolean seated = agentAvatar != null
                && agentAvatar.getParentObject() != null;
        // Local stop first (Firestorm stopMotion), so the
        // avatar visibly stops even before the echo.
        if (agentAvatar != null) {
            try {
                agentAvatar.getAvatarVisualState()
                        .revokeNonBasicAnimations(0L);
            } catch (Exception e) {
                Debug.Warning(e);
            }
        }
        if (!stopIds.isEmpty()) {
            AgentAnimation stop = newAgentAnimation();
            for (UUID uuid : stopIds) {
                AgentAnimation.AnimationList entry =
                        new AgentAnimation.AnimationList();
                entry.AnimID = uuid;
                entry.StartAnim = false;
                stop.AnimationList_Fields.add(entry);
            }
            SendMessage(stop);
        }
        // Animation-state reset: null anim stop clears
        // server animation state overrides.
        AgentAnimation reset = newAgentAnimation();
        AgentAnimation.AnimationList resetEntry =
                new AgentAnimation.AnimationList();
        resetEntry.AnimID = UUIDPool.ZeroUUID;
        resetEntry.StartAnim = false;
        reset.AnimationList_Fields.add(resetEntry);
        SendMessage(reset);
        // Revoke animation permissions region-wide so
        // scripts cannot immediately restart animations.
        UUID regionID = null;
        try {
            regionID = getAgentCircuit().getRegionID();
        } catch (Exception e) {
            Debug.Warning(e);
        }
        if (regionID != null
                && !regionID.equals(UUIDPool.ZeroUUID)) {
            RevokePermissions revoke = new RevokePermissions();
            revoke.AgentData_Field.AgentID =
                    getCircuitInfoField().agentID;
            revoke.AgentData_Field.SessionID =
                    getCircuitInfoField().sessionID;
            revoke.Data_Field.ObjectID = regionID;
            revoke.Data_Field.ObjectPermissions =
                    stopAllRevokePermissions();
            revoke.setReliable(true);
            SendMessage(revoke);
        }
        if (seated) {
            ForceStand();
        }
        // Re-assert default stand (viewers confuse avatars
        // with no associated animations).
        AgentAnimation stand = newAgentAnimation();
        AgentAnimation.AnimationList standEntry =
                new AgentAnimation.AnimationList();
        standEntry.AnimID = animUUID_Stand;
        standEntry.StartAnim = true;
        stand.AnimationList_Fields.add(standEntry);
        SendMessage(stand);
        Debug.Log("StopAllAnimations: stopped "
                + stopIds.size()
                + " animations, revoked region animation"
                + " permissions, seated=" + seated);
    }

    private final void rescheduleAgentUpdate() {
        int i;
        boolean z = true;
        int i2 = 0;
        if (this.enableAgentUpdates && this.agentPosition.isValid()) {
            SLModules modules = getAgentCircuit().getModules();
            Intrinsics.checkNotNull(modules);
            SLDrawDistance sLDrawDistance = modules.getDrawDistance();
            if (this.AgentMotionMask == this.ActiveMotionMask && !sLDrawDistance.needUpdateDrawDistance() && !sLDrawDistance.is3DViewEnabled() && !this.AgentWantStand && !this.AgentWantSitOnGround && this.needFastUpdates <= 0) {
                z = false;
            }
            i = z ? 200 : 2000;
            if (this.AgentMotionMask != this.ActiveMotionMask || this.AgentWantStand || this.AgentWantSitOnGround) {
                i2 = i;
                i = 0;
            } else {
                i2 = i;
            }
        } else {
            i = 0;
        }
        scheduleAgentUpdate(i, i2);
    }

    private final void scheduleAgentUpdate(int i, int i2) {
        Timer timer;
        SLGridConnection gridConnection = getAgentCircuit().getGridConnection();
        if (gridConnection == null || (timer = gridConnection.getTimer()) == null) {
            return;
        }
        synchronized (this.agentUpdateScheduleLock) {
            AgentUpdateTimerTask agentUpdateTimerTask = this.agentUpdateTask;
            if ((agentUpdateTimerTask != null ? agentUpdateTimerTask.getScheduledInterval() : 0) != i2 || i < i2) {
                if (agentUpdateTimerTask != null) {
                    agentUpdateTimerTask.cancel();
                    this.agentUpdateTask = null;
                }
                if (i2 != 0) {
                    AgentUpdateTimerTask newTask = new AgentUpdateTimerTask(i2);
                    this.agentUpdateTask = newTask;
                    timer.schedule(newTask, i, i2);
                }
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void ApplyAvatarAnimation(SLObjectAvatarInfo sLObjectAvatarInfo, AvatarAnimation avatarAnimation) {
        Intrinsics.checkNotNullParameter(sLObjectAvatarInfo, "sLObjectAvatarInfo");
        Intrinsics.checkNotNullParameter(avatarAnimation, "avatarAnimation");
        HashSet hashSet = new HashSet();
        synchronized (this) {
            for (AvatarAnimation.AnimationList animationList : avatarAnimation.AnimationList_Fields) {
                UUID uuid = animationList.AnimID;
                Debug.Log("Own animation: " + uuid + ", sequence ID = " + animationList.AnimSequenceID);
                if (Intrinsics.areEqual(uuid, animUUID_PreJump) || Intrinsics.areEqual(uuid, animUUID_Land) || Intrinsics.areEqual(uuid, animUUID_Softland) || Intrinsics.areEqual(uuid, animUUID_Standup)) {
                    this.needClearAnims = true;
                }
                if (uuid != null) {
                    hashSet.add(uuid);
                }
            }
            Unit unit = Unit.INSTANCE;
        }
        ImmutableSet<UUID> immutableSetCopyOf = ImmutableSet.copyOf((Collection) hashSet);
        if (this.userManager != null) {
            this.userManager.getObjectsManager().runningAnimations().setData(SubscriptionSingleKey.Value, immutableSetCopyOf);
        }
    }

    public final void DisableFastUpdates() {
        Debug.Log("AgentUpdate: Disabling fast updates.");
        rescheduleAgentUpdate();
    }

    public final void EnableFastUpdates() {
        Debug.Log("AgentUpdate: Enabling fast updates.");
        rescheduleAgentUpdate();
    }

    public final void ForceSitOnObject(UUID uuid) {
        /* BUILD 9.202 @standtp: record where she
         * was before a forced sit. */
        try {
            SLModules modules9202 =
                    getAgentCircuit().getModules();
            if (modules9202 != null) {
                modules9202.getRlvController()
                        .noteForceSit9202();
            }
        } catch (Exception ignored) {
        }
        UserManager userManager;
        ObjectsManager objectsManager;
        SubscriptionPool<SubscriptionSingleKey, MyAvatarState> subscriptionPoolMyAvatarState;
        AvatarVisualState avatarVisualState;
        if (uuid != null) {
            try {
                SLObjectAvatarInfo agentAvatar = this.parcelInfo.getAgentAvatar();
                if (agentAvatar != null && (avatarVisualState = agentAvatar.getAvatarVisualState()) != null) {
                    avatarVisualState.clearStandSuppression();
                }
            } catch (Exception e) {
                Debug.Warning(e);
            }
            boolean wasGroundSitting = this.isGroundSitting;
            this.isGroundSitting = false;
            this.AgentWantSitOnGround = false;
            this.sitOnGroundFlagCount = 0;
            this.standAssertRemaining = 0;
            this.standAssertWasGroundSit = false;
            Debug.Log("AvatarSit: Attempting to sit on object " + uuid);
            AgentRequestSit agentRequestSit = new AgentRequestSit();
            agentRequestSit.AgentData_Field.AgentID = getCircuitInfoField().agentID;
            agentRequestSit.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
            agentRequestSit.TargetObject_Field.TargetID = uuid;
            agentRequestSit.TargetObject_Field.Offset = new LLVector3();
            agentRequestSit.setReliable(true);
            SendMessage(agentRequestSit);
            if (wasGroundSitting && (userManager = this.userManager) != null && (objectsManager = userManager.getObjectsManager()) != null && (subscriptionPoolMyAvatarState = objectsManager.myAvatarState()) != null) {
                subscriptionPoolMyAvatarState.requestUpdate(SubscriptionSingleKey.Value);
            }
        }
    }

    public final synchronized void ForceStand() {
        /* BUILD 9.202 @standtp return. */
        try {
            SLModules modules9202 =
                    getAgentCircuit().getModules();
            if (modules9202 != null) {
                modules9202.getRlvController()
                        .noteStand9202();
            }
        } catch (Exception ignored) {
        }
        try {
            SLObjectAvatarInfo agentAvatar = this.parcelInfo.getAgentAvatar();
            if (agentAvatar != null && agentAvatar.getParentObject() != null) {
                agentAvatar.getAvatarVisualState().revokeNonBasicAnimations(this.objectSitSinceMs);
            }
        } catch (Exception e) {
            Debug.Warning(e);
        }
        this.AgentWantStand = true;
        rescheduleAgentUpdate();
    }

    @SLMessageHandler
    public final void HandleAvatarSitResponse(AvatarSitResponse avatarSitResponse) {
        Intrinsics.checkNotNullParameter(avatarSitResponse, "avatarSitResponse");
        UUID uuid = avatarSitResponse.SitObject_Field.ID;
        Intrinsics.checkNotNull(uuid);
        if (uuid.getLeastSignificantBits() == 0 && uuid.getMostSignificantBits() == 0) {
            Debug.Log("AvatarSit: Got null sit response");
            return;
        }
        Debug.Log("AvatarSit: Got sit response for object " + uuid);
        AgentSit agentSit = new AgentSit();
        agentSit.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        agentSit.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        agentSit.setReliable(true);
        SendMessage(agentSit);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        if (this.userManager != null) {
            this.userManager.getObjectsManager().myAvatarState().detachRequestHandler(this.avatarStateRequestHandler);
        }
        scheduleAgentUpdate(0, 0);
    }

    @SLMessageHandler
    public final void HandleScriptQuestion(ScriptQuestion scriptQuestion) {
        Intrinsics.checkNotNullParameter(scriptQuestion, "scriptQuestion");
        StringBuilder sbAppend = new StringBuilder().append("ScriptQuestion: ItemID = ").append(scriptQuestion.Data_Field.ItemID).append(", questions = ");
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("%08x", Arrays.copyOf(new Object[]{Integer.valueOf(scriptQuestion.Data_Field.Questions)}, 1));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        Debug.Log(sbAppend.append(str).toString());
        /* BUILD 9.202 @acceptpermission=n:
         * Firestorm strips TAKE_CONTROLS (and
         * ATTACH for own non-attachment objects)
         * from the request before the dialog, so
         * those permissions cannot be granted.
         * Phoenix cannot tell own-object here
         * without the object tree, so both bits
         * are stripped (notes). If nothing is
         * left, answer 0 at once. */
        try {
            SLModules modules9202 =
                    getAgentCircuit().getModules();
            if (modules9202 != null
                    && !modules9202.getRlvController()
                            .canAcceptPermission9202()) {
                int filtered9202 =
                        scriptQuestion.Data_Field.Questions
                                & ~4 /* TAKE_CONTROLS */
                                & ~32 /* ATTACH */;
                if (filtered9202 != scriptQuestion
                        .Data_Field.Questions) {
                    scriptQuestion.Data_Field.Questions =
                            filtered9202;
                    if (filtered9202 == 0) {
                        ScriptAnswerYes(
                                scriptQuestion.Data_Field
                                        .ItemID,
                                scriptQuestion.Data_Field
                                        .TaskID, 0);
                        return;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        SLChatPermissionRequestEvent sLChatPermissionRequestEvent = new SLChatPermissionRequestEvent(scriptQuestion, getAgentCircuit().getAgentUUID());
        if (sLChatPermissionRequestEvent.getQuestions() != 0) {
            getAgentCircuit().HandleChatEvent(getAgentCircuit().getLocalChatterID(), sLChatPermissionRequestEvent, true);
        }
    }

    public final void ScriptAnswerYes(UUID uuid, UUID uuid2, int i) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        ScriptAnswerYes scriptAnswerYes = new ScriptAnswerYes();
        scriptAnswerYes.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        scriptAnswerYes.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        scriptAnswerYes.Data_Field.TaskID = uuid2;
        scriptAnswerYes.Data_Field.ItemID = uuid;
        scriptAnswerYes.Data_Field.Questions = i;
        scriptAnswerYes.setReliable(true);
        SendMessage(scriptAnswerYes);
    }

    public final void SitOnObject(UUID uuid) {
        SLObjectInfo sLObjectInfo = null;
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        if (modules.getRlvController().canSit()) {
            if (uuid == null) {
                sLObjectInfo = null;
            } else {
                try {
                    sLObjectInfo = this.parcelInfo.allObjectsNearby.get(uuid);
                } catch (Exception e) {
                    Debug.Warning(e);
                }
            }
            ImmutableVector immutablePosition = this.agentPosition.getImmutablePosition();
            if (sLObjectInfo != null && immutablePosition != null) {
                float distanceTo = immutablePosition.getDistanceTo(sLObjectInfo.getAbsolutePosition());
                Debug.Printf("RLV: Distance to object for sitting: %f", Float.valueOf(distanceTo));
                /* BUILD 9.202: @sittp:<dist>=n
                 * script-set sit-teleport distance. */
                float sittpDist9202 = 1.5f;
                try {
                    sittpDist9202 = getAgentCircuit()
                            .getModules()
                            .getRlvController()
                            .sittpDist9202();
                } catch (Exception ignored) {
                }
                if (distanceTo > sittpDist9202) {
                    SLGridConnection gridConn = getGridConn();
                    Intrinsics.checkNotNull(gridConn);
                    boolean canTeleportBySitting;
                    try {
                        canTeleportBySitting = gridConn.getModules().getRlvController().canTeleportBySitting();
                    } catch (SLGridConnection.NotConnectedException e) {
                        return;
                    }
                    if (!canTeleportBySitting) {
                        return;
                    }
                }
            }
            ForceSitOnObject(uuid);
        }
    }

    public final synchronized void Stand() {
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        if (modules.getRlvController().canStandUp()) {
            ForceStand();
        }
    }

    public final synchronized void SitOnGround() {
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        if (modules.getRlvController().canSit()
                && modules.getRlvController()
                        .canSitGround9201()) {
            Debug.Log("AvatarSit: Attempting to sit on ground");
            this.AgentWantSitOnGround = true;
            rescheduleAgentUpdate();
        }
    }

    /* BUILD 9.201 helpers for RLV force/reply. */
    public final synchronized void forceSitGround9201() {
        this.AgentWantSitOnGround = true;
        rescheduleAgentUpdate();
    }
    public final int sittingOnLocalId9201() {
        try {
            return getMyAvatarState().getSittingOn();
        } catch (Exception e) {
            return 0;
        }
    }
    public final java.util.Collection nearbyObjects9201() {
        return this.parcelInfo.allObjectsNearby.values();
    }

    public final void StartAgentMotion(int i) {
        /* BUILD 9.201: @fly=n / @jump=n. Up motion
         * (mask 8) enters fly in Phoenix; when fly
         * is locked it stays a jump, and when jump
         * is locked too the up bit is dropped.
         * Already flying + fly locked: land. */
        try {
            SLModules modules9201 = getAgentCircuit()
                    .getModules();
            if (modules9201 != null
                    && !modules9201.getRlvController()
                            .canFly9201()) {
                if (this.isFlying) {
                    stopFlying();
                }
                if ((i & 8) != 0 && !modules9201
                        .getRlvController()
                        .canJump9201()) {
                    i &= ~8;
                }
                if ((i & 8) != 0) {
                    /* jump only: do not enter fly */
                    synchronized (this) {
                        this.AgentMotionMask = i;
                        rescheduleAgentUpdate();
                    }
                    return;
                }
            } else if (modules9201 != null
                    && (i & 8) != 0 && !this.isFlying
                    && !modules9201.getRlvController()
                            .canJump9201()
                    && !modules9201.getRlvController()
                            .canFly9201()) {
                i &= ~8;
            }
        } catch (Exception ignored) {
        }
        boolean z = false;
        synchronized (this) {
            if ((i & 8) != 0 || (i & 16) != 0) {
                if (!this.isFlying) {
                    this.isFlying = true;
                    z = true;
                }
                if (i != 0 && this.isGroundSitting) {
                    this.isGroundSitting = false;
                    z = true;
                }
                this.AgentMotionMask = i;
                rescheduleAgentUpdate();
                Unit unit = Unit.INSTANCE;
            } else {
                if (i != 0) {
                    this.isGroundSitting = false;
                    z = true;
                }
                this.AgentMotionMask = i;
                rescheduleAgentUpdate();
                Unit unit2 = Unit.INSTANCE;
            }
        }
        if (z) {
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            userManager.getObjectsManager().myAvatarState().requestUpdate(SubscriptionSingleKey.Value);
        }
    }

    public final synchronized void StopAgentMotion() {
        if (this.AgentMotionMask != 0) {
            this.AgentMotionMask = 0;
            this.needClearAnims = true;
        }
        rescheduleAgentUpdate();
    }

    /* Run toggle (Phoenix addition): persistent always-run state, driven
       by the world view's run button. Mirrors the Linden viewer's
       LLAgent::setAlwaysRun/clearAlwaysRun + sendWalkRun(): the state is
       pushed to the simulator with the reliable SetAlwaysRun message;
       the FAST_* control flags that SendAgentUpdate already sends with
       every movement flag then make the avatar run instead of walk. */
    public final boolean getAlwaysRun() {
        return this.isAlwaysRun;
    }

    public final void setAlwaysRun(boolean z) {
        /* BUILD 9.201: @alwaysrun=n / @temprun=n. */
        if (z) {
            try {
                SLModules m9201 = getAgentCircuit()
                        .getModules();
                if (m9201 != null && !m9201
                        .getRlvController()
                        .canAlwaysRun9201()) {
                    return;
                }
            } catch (Exception ignored) {
            }
        }
        if (this.isAlwaysRun != z) {
            this.isAlwaysRun = z;
            SendAlwaysRunMessage();
        }
    }

    private final void SendAlwaysRunMessage() {
        SetAlwaysRun setAlwaysRun = new SetAlwaysRun();
        setAlwaysRun.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        setAlwaysRun.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        setAlwaysRun.AgentData_Field.AlwaysRun = this.isAlwaysRun;
        setAlwaysRun.setReliable(true);
        SendMessage(setAlwaysRun);
        Debug.Printf("AgentUpdate: AlwaysRun set to %b", Boolean.valueOf(this.isAlwaysRun));
    }

    public final void StopAvatarAnimations() {
        processStopAvatarAnimations();
        this.needClearAnims = true;
        this.needFastUpdates = 10;
        this.AgentMotionMask = 0;
        rescheduleAgentUpdate();
    }

    public final int resyncAnimations() {
        int restarted = 0;
        for (SLObjectInfo obj : this.parcelInfo.allObjectsNearby.values()) {
            if (obj instanceof SLObjectAvatarInfo) {
                restarted += ((SLObjectAvatarInfo) obj).getAvatarVisualState().restartAnimations();
            }
        }
        return restarted;
    }

    public final boolean getAgentAndCameraPosition(LLVector3 lLVector3, CameraParams cameraParams) {
        float f;
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        Intrinsics.checkNotNullParameter(cameraParams, "cameraParams");
        this.agentPosition.getInterpolatedPosition(lLVector3);
        synchronized (this.turningLock) {
            if (this.isTurning) {
                float currentTimeMillis = this.turningSpeed * ((System.currentTimeMillis() - this.turningStartTime) / 1000.0f);
                f = currentTimeMillis - this.lastTurnedAngle;
                this.lastTurnedAngle = currentTimeMillis;
            } else {
                f = 0.0f;
            }
            Unit unit = Unit.INSTANCE;
        }
        synchronized (this.cammingLock) {
            if (this.isCamming || this.isManualCamming) {
                this.agentHeading = CameraParams.INSTANCE.wrapAngle(this.agentHeading + f);
            } else {
                if (!(f == 0.0f)) {
                    this.cameraParams.rotate(f, 0.0f);
                }
                this.cameraParams.setPosition(lLVector3);
            }
            Unit unit2 = Unit.INSTANCE;
        }
        cameraParams.copyFrom(this.cameraParams);
        return this.cameraParams.isFlinging();
    }

    public final float getAgentHeading() {
        return this.agentHeading;
    }

    public final AgentPosition getAgentPosition() {
        return this.agentPosition;
    }

    public final boolean getIsManualCamming() {
        boolean z;
        synchronized (this.cammingLock) {
            z = this.isManualCamming;
            Unit unit = Unit.INSTANCE;
        }
        return z;
    }

    public final void getVRCamera(HeadTransformCompat headTransformCompat, LLVector3 lLVector3, CameraParams cameraParams) {
        Intrinsics.checkNotNullParameter(headTransformCompat, "headTransformCompat");
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        Intrinsics.checkNotNullParameter(cameraParams, "cameraParams");
        this.agentPosition.getInterpolatedPosition(lLVector3);
        synchronized (this.cammingLock) {
            if (!this.isManualCamming) {
                this.cameraParams.setPosition(lLVector3);
            }
            Unit unit = Unit.INSTANCE;
        }
        cameraParams.getVRCamera(this.cameraParams, headTransformCompat);
    }

    public final void playAnimation(UUID uuid, boolean z) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        AgentAnimation agentAnimation = new AgentAnimation();
        agentAnimation.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        agentAnimation.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        AgentAnimation.AnimationList animationList = new AgentAnimation.AnimationList();
        animationList.AnimID = uuid;
        animationList.StartAnim = z;
        agentAnimation.AnimationList_Fields.add(animationList);
        agentAnimation.setReliable(true);
        SendMessage(agentAnimation);
    }

    public final void processCameraFling(float f, float f2) {
        /* BUILD 9.202: @setcam=n locks camera. */
        if (com.lumiyaviewer.lumiya.slproto.modules.rlv
                .Perf9199.camLocked9202) {
            com.lumiyaviewer.lumiya.slproto.modules.rlv
                    .Rlv9202.camBlocked9202++;
            return;
        }
        synchronized (this.cammingLock) {
            this.cameraParams.fling(f, f2);
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void processCameraRotate(float f, float f2) {
        if (com.lumiyaviewer.lumiya.slproto.modules.rlv
                .Perf9199.camLocked9202) {
            com.lumiyaviewer.lumiya.slproto.modules.rlv
                    .Rlv9202.camBlocked9202++;
            return;
        }
        synchronized (this.cammingLock) {
            this.cameraParams.rotate(f, f2);
            if (!this.isCamming) {
                this.agentHeading = this.cameraParams.getHeading();
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void processCameraZoom(float f, float f2, float f3, float f4, float f5) {
        if (com.lumiyaviewer.lumiya.slproto.modules.rlv
                .Perf9199.camLocked9202) {
            com.lumiyaviewer.lumiya.slproto.modules.rlv
                    .Rlv9202.camBlocked9202++;
            return;
        }
        synchronized (this.cammingLock) {
            this.isCamming = true;
            this.cameraParams.zoom(f, f2, f3, f4, f5);
            Unit unit = Unit.INSTANCE;
        }
    }

    // BUILD 40 (camera window): follow-offset drive for the world-view
    // camera Save/Reset (beside the camera button since build 43).
    // All go through this control's CameraParams, the
    // same instance processCameraRotate/processCameraZoom drive; the
    // renderer picks the offset up via copyFrom every frame.
    public final float[] getCameraOffset() {
        synchronized (this.cammingLock) {
            LLVector3 o = this.cameraParams.getOffset();
            return new float[]{o.getX(), o.getY(), o.getZ()};
        }
    }

    public final void setCameraOffset(float x, float y, float z) {
        synchronized (this.cammingLock) {
            this.cameraParams.setOffset(x, y, z);
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void nudgeCameraOffset(float dx, float dy, float dz) {
        synchronized (this.cammingLock) {
            this.cameraParams.nudgeOffset(dx, dy, dz);
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void resetCameraOffset() {
        synchronized (this.cammingLock) {
            this.cameraParams.resetOffset();
            Unit unit = Unit.INSTANCE;
        }
    }

    // BUILD 44 (released as build 35): Save for the camera button.
    // Converts the camera's current composed framing (in manual camera
    // mode: the position/heading/tilt the stock controls set) into the
    // follow offset that reproduces it from the agent once camera mode
    // ends, applies it as the live offset, and returns it for
    // persistence via CameraSavedOffset. See CameraParams.
    // captureOffsetFromCurrentFraming for the mechanism.
    public final float[] captureCameraOffset() {
        synchronized (this.cammingLock) {
            return this.cameraParams.captureOffsetFromCurrentFraming(
                    this.agentPosition.getPosition(), this.agentHeading);
        }
    }

    public final void setAgentHeading(float f) {
        synchronized (this.cammingLock) {
            this.cameraParams.setHeading(f);
            this.agentHeading = this.cameraParams.getHeading();
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void setAgentPosition(LLVector3 lLVector3, LLVector3 lLVector32) {
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        synchronized (this.cammingLock) {
            this.agentPosition.set(lLVector3, lLVector32);
            if (!this.cameraParams.isValid() || (!this.isCamming && !this.isManualCamming)) {
                this.cameraParams.setPosition(lLVector3);
            }
            Unit unit = Unit.INSTANCE;
        }
        SLModules modules = getAgentCircuit().getModules();
        if (modules != null) {
            modules.getVoice().updateSpatialVoicePosition();
        }
    }

    public final void setCameraManualControl(boolean z) {
        synchronized (this.cammingLock) {
            this.isManualCamming = z;
            if (!z) {
                this.isCamming = false;
            }
            if (!this.isCamming && !z) {
                this.cameraParams.setPosition(this.agentPosition.getPosition(), this.agentHeading);
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void setEnableAgentUpdates(boolean z) {
        this.enableAgentUpdates = z;
        if (z) {
            scheduleAgentUpdate(0, 1000);
        } else {
            scheduleAgentUpdate(0, 0);
        }
    }

    public final void startCameraManualControl(float f, float f2, float f3, float f4) {
        /* @setcam=n / @setcam_mouselook=n: no
         * manual (mouselook-like) camera. RLV's own
         * setcam_focus/mode force calls pass
         * through the controller flag check below
         * only when neither lock is held by
         * another issuer -- Phoenix cannot tell
         * issuers apart here, so force focus is
         * also blocked while locked (notes). */
        if (com.lumiyaviewer.lumiya.slproto.modules.rlv
                        .Perf9199.camLocked9202
                || com.lumiyaviewer.lumiya.slproto
                        .modules.rlv.Perf9199
                        .camMouselook9202) {
            com.lumiyaviewer.lumiya.slproto.modules.rlv
                    .Rlv9202.camBlocked9202++;
            return;
        }
        synchronized (this.cammingLock) {
            this.isCamming = true;
            this.isManualCamming = true;
            this.cameraParams.startManualControl(f, f2, f3, f4);
            Unit unit = Unit.INSTANCE;
        }
    }

    /* JADX WARN: Code duplicated, block: B:12:0x0014 A[Catch: all -> 0x0026, TryCatch #0 {, blocks: (B:5:0x0004, B:7:0x0009, B:13:0x0021, B:12:0x0014), top: B:19:0x0004 }] */
    public final void startTurning(float f) {
        synchronized (this.turningLock) {
            if (this.isTurning) {
                if (!(this.turningSpeed == f)) {
                    this.isTurning = true;
                    this.turningSpeed = f;
                    this.turningStartTime = System.currentTimeMillis();
                    this.lastTurnedAngle = 0.0f;
                }
            } else {
                this.isTurning = true;
                this.turningSpeed = f;
                this.turningStartTime = System.currentTimeMillis();
                this.lastTurnedAngle = 0.0f;
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void stopCameraManualControl() {
        synchronized (this.cammingLock) {
            this.cameraParams.stopManualControl();
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void stopCamming() {
        synchronized (this.cammingLock) {
            if (this.isCamming) {
                this.isCamming = false;
                if (!this.isManualCamming) {
                    this.cameraParams.setPosition(this.agentPosition.getPosition(), this.agentHeading);
                }
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void stopFlying() {
        boolean z = true;
        synchronized (this) {
            if (this.isFlying) {
                this.isFlying = false;
                this.AgentWantStand = true;
            } else {
                z = false;
            }
            Unit unit = Unit.INSTANCE;
        }
        if (z) {
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            userManager.getObjectsManager().myAvatarState().requestUpdate(SubscriptionSingleKey.Value);
        }
    }

    public final void stopTurning() {
        synchronized (this.turningLock) {
            this.isTurning = false;
            Unit unit = Unit.INSTANCE;
        }
    }
}
