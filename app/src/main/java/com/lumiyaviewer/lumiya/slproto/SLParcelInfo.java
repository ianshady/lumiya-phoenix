package com.lumiyaviewer.lumiya.slproto;

import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.render.spatial.DrawListObjectEntry;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarAnimation;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectAnimation;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarControl;
import com.lumiyaviewer.lumiya.slproto.objects.SLAvatarObjectDisplayInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectDisplayInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectFilterInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore;
import com.lumiyaviewer.lumiya.slproto.objects.SLPrimObjectDisplayInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLPrimObjectDisplayInfoWithChildren;
import com.lumiyaviewer.lumiya.slproto.terrain.TerrainData;
import com.lumiyaviewer.lumiya.slproto.types.ImmutableVector;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.users.MultipleChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.manager.ObjectsManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.utils.LinkedTreeNode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLParcelInfo.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000Ä\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u001c\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010#\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0006\n\u0002\u0010\u0014\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0011\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u001f\u0010\u001e\u001a\u00020\u001f2\u0006\u0010 \u001a\u00020!2\b\u0010\"\u001a\u0004\u0018\u00010#H\u0000¢\u0006\u0002\b$J\u0015\u0010%\u001a\u00020\u001f2\u0006\u0010&\u001a\u00020'H\u0000¢\u0006\u0002\b(J`\u0010)\u001a\u0016\u0012\u0004\u0012\u00020\u000e\u0018\u00010*j\n\u0012\u0004\u0012\u00020\u000e\u0018\u0001`+2\f\u0010,\u001a\b\u0012\u0004\u0012\u00020\t0-2\u0006\u0010.\u001a\u00020/2\u0006\u00100\u001a\u0002012\u0006\u00102\u001a\u00020\u00172\u0006\u00103\u001a\u0002042\f\u00105\u001a\b\u0012\u0004\u0012\u00020\b062\u0006\u00107\u001a\u00020\u0017H\u0002J\u0015\u00108\u001a\u00020\u00172\u0006\u00109\u001a\u00020\tH\u0000¢\u0006\u0002\b:J\b\u0010;\u001a\u0004\u0018\u00010\u0004J\u0010\u0010<\u001a\u0004\u0018\u00010\t2\u0006\u0010=\u001a\u00020\bJ\u001e\u0010>\u001a\u00020?2\u0006\u00100\u001a\u0002012\u0006\u0010.\u001a\u00020/2\u0006\u00103\u001a\u000204J(\u0010@\u001a\u0004\u0018\u00010A2\u0006\u00109\u001a\u00020\t2\u0006\u00103\u001a\u0002042\f\u00105\u001a\b\u0012\u0004\u0012\u00020\b06H\u0002J\u0010\u0010B\u001a\u0004\u0018\u00010\t2\u0006\u0010C\u001a\u00020\u0012J\u0010\u0010D\u001a\u00020\u00122\b\u0010=\u001a\u0004\u0018\u00010\bJ\u0010\u0010E\u001a\u0004\u0018\u00010\b2\u0006\u0010C\u001a\u00020\u0012J\u0016\u0010F\u001a\u00020\u00172\u0006\u0010G\u001a\u00020H2\u0006\u00102\u001a\u00020\u0017J\u001c\u0010I\u001a\b\u0012\u0004\u0012\u00020\t0J2\u0006\u0010K\u001a\u00020L2\u0006\u0010=\u001a\u00020\bJ\u0006\u0010M\u001a\u00020\u001fJ\u0016\u0010N\u001a\u00020\u00172\u0006\u0010=\u001a\u00020\b2\u0006\u0010O\u001a\u00020\bJ\u001d\u0010P\u001a\u00020\u00172\u0006\u0010Q\u001a\u00020L2\u0006\u0010R\u001a\u00020\u0012H\u0000¢\u0006\u0002\bSJ\u0010\u0010T\u001a\u00020\u001f2\b\u0010\u001b\u001a\u0004\u0018\u00010\u001cJ\u0010\u0010U\u001a\u00020\u001f2\b\u0010V\u001a\u0004\u0018\u00010\u0004J\u000e\u0010W\u001a\u00020\u001f2\u0006\u0010X\u001a\u00020\u000bJ\u0015\u0010Y\u001a\u00020\u001f2\u0006\u0010X\u001a\u00020\u000bH\u0000¢\u0006\u0002\bZJ\u001d\u0010[\u001a\u00020\u00172\u0006\u0010C\u001a\u00020\u00122\u0006\u00109\u001a\u00020\tH\u0000¢\u0006\u0002\b\\R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\t0\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001e\u0010\f\u001a\u0012\u0012\u0004\u0012\u00020\u000e0\rj\b\u0012\u0004\u0012\u00020\u000e`\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\t0\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R \u0010\u0011\u001a\u0014\u0012\u0004\u0012\u00020\u0012\u0012\n\u0012\b\u0012\u0004\u0012\u00020\t0\u00130\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0014\u001a\u000e\u0012\u0004\u0012\u00020\u0012\u0012\u0004\u0012\u00020\t0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0019\u001a\u00020\u001a8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001b\u001a\u0004\u0018\u00010\u001cX\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\u001d\u001a\u000e\u0012\u0004\u0012\u00020\u0012\u0012\u0004\u0012\u00020\b0\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006]"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/SLParcelInfo;", "", "()V", "agentAvatar", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectAvatarInfo;", "agentAvatarLock", "allObjectsNearby", "", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "drawDistance", "", "objectDisplayInfoComparator", "Ljava/util/Comparator;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectDisplayInfo;", "Lkotlin/Comparator;", "objectNamesQueue", "orphanObjects", "", "Ljava/util/LinkedList;", "rootObjects", "simSunHour", "simSunHourDirty", "", "simSunHourLock", "terrainData", "Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainData;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "uuidsNearby", "ApplyAvatarAnimation", "", "avatarAnimation", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAnimation;", "sLAvatarControl", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarControl;", "ApplyAvatarAnimation$app_debug", "ApplyAvatarAppearance", "avatarAppearance", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAppearance;", "ApplyAvatarAppearance$app_debug", "addDisplayObjects", "Ljava/util/ArrayList;", "Lkotlin/collections/ArrayList;", "iterable", "", "sLObjectFilterInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectFilterInfo;", "immutableVector", "Lcom/lumiyaviewer/lumiya/slproto/types/ImmutableVector;", "z", "multipleChatterNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/MultipleChatterNameRetriever;", "set", "", "z2", "addObject", "sLObjectInfo", "addObject$app_debug", "getAgentAvatar", "getAvatarObject", "uuid", "getDisplayObjects", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ObjectsManager$ObjectDisplayList;", "getKnownName", "", "getObjectInfo", "i", "getObjectLocalID", "getObjectUUID", "getSunHour", "fArr", "", "getUserTouchableObjects", "Lcom/google/common/collect/ImmutableList;", "sLAgentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "initSpatialIndex", "isParentOrSame", "uuid2", "killObject", "agentCircuit", "localID", "killObject$app_debug", "reset", "setAgentAvatar", "sLObjectAvatarInfo", "setDrawDistance", "f", "setSunHour", "setSunHour$app_debug", "updateObjectParent", "updateObjectParent$app_debug", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLParcelInfo {
    private SLObjectAvatarInfo agentAvatar;
    private float drawDistance;
    private final Comparator<SLObjectDisplayInfo> objectDisplayInfoComparator;
    public final Map<UUID, SLObjectInfo> objectNamesQueue;
    private volatile UserManager userManager;
    public final TerrainData terrainData = new TerrainData();
    private final Object agentAvatarLock = new Object();
    private final Object simSunHourLock = new Object();
    private float simSunHour = 0.5f;
    private boolean simSunHourDirty = true;
    public final Map<Integer, UUID> uuidsNearby = new HashMap();
    public final Map<UUID, SLObjectInfo> allObjectsNearby = new ConcurrentHashMap(1024, 0.75f, 1);

    /* BUILD 9.107: typed PBR census seam (clean tree).
     * The dev scanner's reflective path (getGridConn is
     * protected, no gridConnection field) never reached
     * allObjectsNearby, so the census never ran and the
     * cabinet hunt stayed blind. Public path:
     * SLCircuit.getGridConnection().parcelInfo
     * .pbrCensusSummary(). Read-only snapshot; weakly
     * consistent iteration; capped null-map list. This
     * is the cabinet discriminator: null-map route/
     * census histogram separates "sim sent no type-128
     * block" from "block delivered, IDs lost". */
    public final String pbrCensusSummary() {
        int objects = 0, avatars = 0, nullMap = 0,
                emptyMap = 0, nonEmptyMap = 0,
                placedWithPbr = 0, attachWithPbr = 0;
        java.util.Set<UUID> pbrIds = new java.util.HashSet<>();
        java.util.Set<UUID> legacyIds =
                new java.util.HashSet<>();
        java.util.TreeMap<String, Integer> nullRoutes =
                new java.util.TreeMap<>();
        java.util.TreeMap<String, Integer> nullCensus =
                new java.util.TreeMap<>();
        StringBuilder nullList = new StringBuilder();
        int nullListed = 0;
        UUID zero = new UUID(0L, 0L);
        for (SLObjectInfo o : this.allObjectsNearby.values()) {
            if (o == null) continue;
            objects++;
            if (o.isAvatar()) { avatars++; continue; }
            com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams
                    dp = null;
            try { dp = o.getPrimDrawParams(); }
            catch (Throwable ignored) {}
            com.lumiyaviewer.lumiya.slproto.prims
                    .PrimVolumeParams vp = dp == null ? null
                    : dp.getVolumeParams();
            java.util.HashMap<Integer, UUID> map =
                    vp == null ? null : vp.RenderMaterialIDs;
            // Legacy IDs from TE faces.
            int legacyHere = 0;
            try {
                if (dp != null && dp.getTextures() != null) {
                    com.lumiyaviewer.lumiya.slproto.textures
                            .SLTextureEntry te =
                            dp.getTextures();
                    com.lumiyaviewer.lumiya.slproto.textures
                            .SLTextureEntryFace def =
                            te.getDefaultTexture();
                    for (int face = 0; face < 45; face++) {
                        com.lumiyaviewer.lumiya.slproto
                                .textures.SLTextureEntryFace f =
                                te.GetFace(face);
                        if (f == null) continue;
                        UUID mid = f.getMaterialID(def);
                        if (mid != null && !zero.equals(mid)
                                && legacyIds.add(mid)) {
                            legacyHere++;
                        }
                    }
                }
            } catch (Throwable ignored) {}
            if (map == null) {
                nullMap++;
                String route = o.lastDeliveryRoute;
                String census = o.lastExtraParamsCensus;
                Integer n = nullRoutes.get(route);
                nullRoutes.put(route, n == null ? 1 : n + 1);
                Integer c = nullCensus.get(census);
                nullCensus.put(census, c == null ? 1 : c + 1);
                if (nullListed < 16) {
                    nullListed++;
                    nullList.append(" localID=")
                            .append(o.getLocalID())
                            .append(" route=").append(route)
                            .append(" census=").append(census)
                            .append(" legacyIDs=")
                            .append(legacyHere)
                            .append(";");
                }
                continue;
            }
            if (map.isEmpty()) { emptyMap++; continue; }
            nonEmptyMap++;
            boolean any = false;
            for (UUID id : map.values()) {
                if (id != null && !zero.equals(id)) {
                    pbrIds.add(id);
                    any = true;
                }
            }
            if (any) {
                if (o.getIsAttachment()) attachWithPbr++;
                else placedWithPbr++;
            }
        }
        int gltfResolved = 0;
        for (UUID id : pbrIds) {
            try {
                if (GLTFMaterialStore.INSTANCE.isResolved(id)) {
                    gltfResolved++;
                }
            } catch (Throwable ignored) {}
        }
        int legacyResolved = 0;
        for (UUID id : legacyIds) {
            try {
                if (com.lumiyaviewer.lumiya.slproto.prims
                        .SLMaterialStore.INSTANCE
                        .isResolved(id)) {
                    legacyResolved++;
                }
            } catch (Throwable ignored) {}
        }
        return "scenePbrCensus objects=" + objects
                + " avatars=" + avatars
                + " nullMap=" + nullMap
                + " emptyMap=" + emptyMap
                + " nonEmptyMap=" + nonEmptyMap
                + " placedWithPbrIDs=" + placedWithPbr
                + " attachmentWithPbrIDs=" + attachWithPbr
                + " distinctPbrIDs=" + pbrIds.size()
                + " gltfResolved=" + gltfResolved
                + " distinctLegacyIDs=" + legacyIds.size()
                + " legacyResolved=" + legacyResolved
                + " nullMapRoutes=" + nullRoutes
                + " nullMapCensus=" + nullCensus
                + " nullMapSample:" + nullList;
    }
    private final Map<Integer, SLObjectInfo> rootObjects = new ConcurrentHashMap(128, 0.75f, 1);
    private final Map<Integer, LinkedList<SLObjectInfo>> orphanObjects = new HashMap();
    // BUILD 9.98: early ObjectAnimation store. Firestorm's
    // process_object_animation writes LLObjectSignaledAnimationMap
    // keyed by sender UUID BEFORE checking the object exists;
    // Lumiya dropped messages for not-yet-known senders, and the
    // sim does not resend an unchanged set -- teleport-in /
    // crowded-streaming ordering lost the animation until the
    // script restarted it. Bounded (oldest evicted), applied
    // when the object appears in addObject, cleared on reset.
    public static final int EARLY_OBJECT_ANIMATION_CAP = 256;
    private final LinkedHashMap<UUID, ObjectAnimation> earlyObjectAnimations = new LinkedHashMap<>();
    /* BUILD 9.141: early AvatarAppearance store,
     * same shape as the 9.98 early ObjectAnimation
     * store. An appearance that beats the avatar
     * object (teleport-in / crowded streaming) was
     * dropped outright; the sim does not resend an
     * unchanged set, so that avatar kept default /
     * stale textures until they changed outfit
     * again. Bounded (oldest evicted), applied when
     * the avatar appears in addObject, cleared on
     * reset. Firestorm keys appearance by avatar id
     * (processAvatarAppearance), never by object
     * existence. */
    public static final int EARLY_AVATAR_APPEARANCE_CAP = 256;
    private final LinkedHashMap<UUID, AvatarAppearance> earlyAvatarAppearances = new LinkedHashMap<>();

    public SLParcelInfo() {
        Map<UUID, SLObjectInfo> mapSynchronizedMap = Collections.synchronizedMap(new LinkedHashMap());
        Intrinsics.checkNotNullExpressionValue(mapSynchronizedMap, "synchronizedMap(...)");
        this.objectNamesQueue = mapSynchronizedMap;
        this.objectDisplayInfoComparator = new Comparator() { // from class: com.lumiyaviewer.lumiya.slproto.SLParcelInfo$$ExternalSyntheticLambda0
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return SLParcelInfo.objectDisplayInfoComparator$lambda$0((SLObjectDisplayInfo) obj, (SLObjectDisplayInfo) obj2);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final int objectDisplayInfoComparator$lambda$0(SLObjectDisplayInfo obj, SLObjectDisplayInfo obj2) {
        return Float.compare(obj.distance, obj2.distance);
    }

    /* JADX WARN: Code duplicated, block: B:33:0x009a  */
    private final ArrayList<SLObjectDisplayInfo> addDisplayObjects(Iterable<? extends SLObjectInfo> iterable, SLObjectFilterInfo sLObjectFilterInfo, ImmutableVector immutableVector, boolean z, MultipleChatterNameRetriever multipleChatterNameRetriever, Set<UUID> set, boolean z2) {
        ArrayList<SLObjectDisplayInfo> arrayListAddDisplayObjects;
        boolean z3;
        ArrayList<SLObjectDisplayInfo> arrayList;
        SLObjectDisplayInfo sLPrimObjectDisplayInfo;
        SLObjectFilterInfo sLObjectFilterInfo2 = sLObjectFilterInfo;
        ArrayList<SLObjectDisplayInfo> arrayList2 = null;
        for (SLObjectInfo next : iterable) {
            LinkedTreeNode<SLObjectInfo> treeNode = next.getTreeNode();
            if (treeNode.hasChildren()) {
                arrayListAddDisplayObjects = addDisplayObjects(treeNode, sLObjectFilterInfo, immutableVector, false, multipleChatterNameRetriever, set, !next.isAvatar() ? z2 : true);
            } else {
                arrayListAddDisplayObjects = null;
            }
            LLVector3 absolutePosition = next.getAbsolutePosition();
            float distanceTo = immutableVector.distanceTo(absolutePosition.getX(), absolutePosition.getY(), absolutePosition.getZ());
            boolean z4 = (arrayListAddDisplayObjects == null || arrayListAddDisplayObjects.isEmpty()) ? false : true;
            boolean objectMatches = sLObjectFilterInfo2.objectMatches(next, distanceTo, z2);
            if (z4 || objectMatches) {
                String knownName = getKnownName(next, multipleChatterNameRetriever, set);
                boolean nameMatches = sLObjectFilterInfo2.nameMatches(knownName);
                if (z4 || nameMatches) {
                    z3 = z4 && !(objectMatches && nameMatches);
                    if (arrayList2 == null) {
                        arrayList2 = new ArrayList<>();
                    }
                    ArrayList<SLObjectDisplayInfo> arrayList3 = arrayList2;
                    if (!z) {
                        if (!next.isAvatar()) {
                            arrayList = arrayList3;
                            sLPrimObjectDisplayInfo = new SLPrimObjectDisplayInfo(next, distanceTo);
                        } else {
                            ImmutableList immutableListOf = ImmutableList.of();
                            Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
                            arrayList = arrayList3;
                            sLPrimObjectDisplayInfo = new SLAvatarObjectDisplayInfo(knownName, next, distanceTo, immutableListOf, z3);
                        }
                        arrayList.add(sLPrimObjectDisplayInfo);
                        if (arrayListAddDisplayObjects != null) {
                            arrayList.addAll(arrayListAddDisplayObjects);
                        }
                    } else if (next.isAvatar()) {
                        ImmutableList immutableListCopyOf = arrayListAddDisplayObjects != null ? ImmutableList.copyOf((Collection) arrayListAddDisplayObjects) : ImmutableList.of();
                        Intrinsics.checkNotNull(immutableListCopyOf);
                        arrayList3.add(new SLAvatarObjectDisplayInfo(knownName, next, distanceTo, immutableListCopyOf, z3));
                    } else if (arrayListAddDisplayObjects == null || arrayListAddDisplayObjects.isEmpty()) {
                        arrayList3.add(new SLPrimObjectDisplayInfo(next, distanceTo));
                    } else {
                        ImmutableList immutableListCopyOf2 = ImmutableList.copyOf((Collection) arrayListAddDisplayObjects);
                        Intrinsics.checkNotNullExpressionValue(immutableListCopyOf2, "copyOf(...)");
                        arrayList3.add(new SLPrimObjectDisplayInfoWithChildren(next, distanceTo, immutableListCopyOf2, z3));
                    }
                    sLObjectFilterInfo2 = sLObjectFilterInfo;
                }
            }
        }
        return arrayList2;
    }

    private final String getKnownName(SLObjectInfo sLObjectInfo, MultipleChatterNameRetriever multipleChatterNameRetriever, Set<UUID> set) {
        if (sLObjectInfo.isAvatar()) {
            UUID id = sLObjectInfo.getId();
            set.add(id);
            return multipleChatterNameRetriever.addChatter(id);
        }
        if (!sLObjectInfo.getNameKnown() && !this.objectNamesQueue.containsKey(sLObjectInfo.getId())) {
            this.objectNamesQueue.put(sLObjectInfo.getId(), sLObjectInfo);
        }
        if (sLObjectInfo.getNameKnown()) {
            return Strings.nullToEmpty(sLObjectInfo.name);
        }
        return null;
    }

    public final synchronized void ApplyAvatarAnimation$app_debug(AvatarAnimation avatarAnimation, SLAvatarControl sLAvatarControl) {
        Intrinsics.checkNotNullParameter(avatarAnimation, "avatarAnimation");
        SLObjectInfo sLObjectInfo = this.allObjectsNearby.get(avatarAnimation.Sender_Field.ID);
        if (sLObjectInfo instanceof SLObjectAvatarInfo) {
            ((SLObjectAvatarInfo) sLObjectInfo).ApplyAvatarAnimation(avatarAnimation);
            if (((SLObjectAvatarInfo) sLObjectInfo).getIsMyAvatarField() && sLAvatarControl != null) {
                sLAvatarControl.ApplyAvatarAnimation((SLObjectAvatarInfo) sLObjectInfo, avatarAnimation);
            }
        }
    }

    // ANIMESH (unified4): ObjectAnimation routing, mirroring
    // ApplyAvatarAnimation above. The Sender ID is the OBJECT's UUID
    // (any prim of the linkset may be the sender; the signaled list is
    // stored on that object and the control avatar unions the linkset,
    // exactly Firestorm's LLObjectSignaledAnimationMap semantics).
    // Messages for objects that are not animated are stored but inert:
    // Firestorm ignores them unless the object isAnimatedObject, and
    // the render side here only reads them for flagged linksets.
    // BUILD 37: no worn-linkset drop. The unified6 code dropped
    // messages for attached roots outright (a worn animesh had no
    // control avatar to consume them); build 37 keeps the control
    // avatar across attach, so a worn animesh's own animation stream
    // is stored and played exactly like a rezzed one's — Firestorm
    // feeds ObjectAnimation to the LLControlAvatar regardless of
    // attachment.
    public final synchronized void ApplyObjectAnimation$app_debug(ObjectAnimation objectAnimation) {
        Intrinsics.checkNotNullParameter(objectAnimation, "objectAnimation");
        UUID sender = objectAnimation.Sender_Field.ID;
        SLObjectInfo sLObjectInfo = sender != null
                ? this.allObjectsNearby.get(sender) : null;
        if (sLObjectInfo != null) {
            if (!sLObjectInfo.isAvatar()) {
                sLObjectInfo.ApplyObjectAnimation(objectAnimation);
            }
            this.earlyObjectAnimations.remove(sender);
        } else if (sender != null) {
            // BUILD 9.98: unknown sender -- store, do not drop.
            this.earlyObjectAnimations.remove(sender);
            this.earlyObjectAnimations.put(sender, objectAnimation);
            while (this.earlyObjectAnimations.size()
                    > EARLY_OBJECT_ANIMATION_CAP) {
                java.util.Iterator<UUID> it =
                        this.earlyObjectAnimations.keySet().iterator();
                it.next();
                it.remove();
            }
        }
    }

    /** BUILD 9.98 rig/dev view of the early store. */
    public final synchronized int earlyObjectAnimationCount() {
        return this.earlyObjectAnimations.size();
    }

    /** BUILD 9.98 rig/dev view of the early store. */
    public final synchronized boolean hasEarlyObjectAnimation(UUID sender) {
        return sender != null
                && this.earlyObjectAnimations.containsKey(sender);
    }

    // BUILD 9.98: apply a stored early ObjectAnimation to a
    // just-appeared object (addObject / adoption). Caller holds
    // the parcel lock (addObject is synchronized).
    private void applyEarlyObjectAnimation(SLObjectInfo obj) {
        if (obj == null || obj.isAvatar() || obj.getId() == null) {
            return;
        }
        ObjectAnimation early =
                this.earlyObjectAnimations.remove(obj.getId());
        if (early != null) {
            obj.ApplyObjectAnimation(early);
        }
    }

    public final synchronized void ApplyAvatarAppearance$app_debug(AvatarAppearance avatarAppearance) {
        Intrinsics.checkNotNullParameter(avatarAppearance, "avatarAppearance");
        UUID sender = avatarAppearance.Sender_Field.ID;
        SLObjectInfo sLObjectInfo = sender != null
                ? this.allObjectsNearby.get(sender) : null;
        if (sLObjectInfo instanceof SLObjectAvatarInfo) {
            this.earlyAvatarAppearances.remove(sender);
            ((SLObjectAvatarInfo) sLObjectInfo).ApplyAvatarAppearance(avatarAppearance);
        } else if (sender != null) {
            /* BUILD 9.141: unknown avatar -- store,
             * do not drop. */
            this.earlyAvatarAppearances.remove(sender);
            this.earlyAvatarAppearances.put(sender, avatarAppearance);
            com.lumiyaviewer.lumiya.render.Perf9141.appearanceEarlyStored9141++;
            while (this.earlyAvatarAppearances.size()
                    > EARLY_AVATAR_APPEARANCE_CAP) {
                java.util.Iterator<UUID> it =
                        this.earlyAvatarAppearances.keySet().iterator();
                it.next();
                it.remove();
            }
        }
    }

    /** BUILD 9.141 rig/dev view of the early store. */
    public final synchronized int earlyAvatarAppearanceCount() {
        return this.earlyAvatarAppearances.size();
    }

    /** BUILD 9.141 rig/dev view of the early store. */
    public final synchronized boolean hasEarlyAvatarAppearance(UUID sender) {
        return sender != null
                && this.earlyAvatarAppearances.containsKey(sender);
    }

    // BUILD 9.141: apply a stored early
    // AvatarAppearance to a just-appeared avatar
    // (addObject / adoption). Caller holds the
    // parcel lock (addObject is synchronized).
    private void applyEarlyAvatarAppearance(SLObjectInfo obj) {
        if (!(obj instanceof SLObjectAvatarInfo)
                || obj.getId() == null) {
            return;
        }
        AvatarAppearance early =
                this.earlyAvatarAppearances.remove(obj.getId());
        if (early != null) {
            com.lumiyaviewer.lumiya.render.Perf9141.appearanceEarlyApplied9141++;
            ((SLObjectAvatarInfo) obj).ApplyAvatarAppearance(early);
        }
    }

    public final synchronized boolean addObject$app_debug(SLObjectInfo sLObjectInfo) {
        Intrinsics.checkNotNullParameter(sLObjectInfo, "sLObjectInfo");
        if (!this.uuidsNearby.containsKey(Integer.valueOf(sLObjectInfo.getLocalID())) && !this.allObjectsNearby.containsKey(sLObjectInfo.getId())) {
            this.uuidsNearby.put(Integer.valueOf(sLObjectInfo.getLocalID()), sLObjectInfo.getId());
            this.allObjectsNearby.put(sLObjectInfo.getId(), sLObjectInfo);
            if (sLObjectInfo.getParentID() != 0) {
                UUID uuid = this.uuidsNearby.get(Integer.valueOf(sLObjectInfo.getParentID()));
                SLObjectInfo sLObjectInfo2 = uuid != null ? this.allObjectsNearby.get(uuid) : null;
                if (sLObjectInfo2 != null) {
                    sLObjectInfo.setHierLevel(sLObjectInfo2.getHierLevel() + 1);
                    sLObjectInfo.setIsAttachmentAll(!sLObjectInfo2.isAvatar() ? sLObjectInfo2.getIsAttachment() : true);
                    sLObjectInfo2.addChild(sLObjectInfo);
                } else {
                    LinkedList<SLObjectInfo> linkedList = this.orphanObjects.get(Integer.valueOf(sLObjectInfo.getParentID()));
                    if (linkedList == null) {
                        linkedList = new LinkedList<>();
                        this.orphanObjects.put(Integer.valueOf(sLObjectInfo.getParentID()), linkedList);
                    }
                    linkedList.add(sLObjectInfo);
                }
            } else {
                this.rootObjects.put(Integer.valueOf(sLObjectInfo.getLocalID()), sLObjectInfo);
            }
            LinkedList<SLObjectInfo> linkedListRemove = this.orphanObjects.remove(Integer.valueOf(sLObjectInfo.getLocalID()));
            if (linkedListRemove != null) {
                for (SLObjectInfo sLObjectInfo3 : linkedListRemove) {
                    sLObjectInfo3.setHierLevel(sLObjectInfo.getHierLevel() + 1);
                    sLObjectInfo3.setIsAttachmentAll(!sLObjectInfo.getIsAttachment() ? sLObjectInfo.getIsAttachment() : true);
                    Intrinsics.checkNotNull(sLObjectInfo3);
                    sLObjectInfo.addChild(sLObjectInfo3);
                    // BUILD 9.98: adoption path -- an adopted
                    // orphan with a stored early message gets it.
                    applyEarlyObjectAnimation(sLObjectInfo3);
                    applyEarlyAvatarAppearance(sLObjectInfo3);
                }
            }
            // BUILD 9.98: message beat the object update; the
            // stored set lands now, before first draw/poll.
            applyEarlyObjectAnimation(sLObjectInfo);
            applyEarlyAvatarAppearance(sLObjectInfo);
            sLObjectInfo.updateSpatialIndex(false);
            return true;
        }
        return false;
    }

    public final SLObjectAvatarInfo getAgentAvatar() {
        SLObjectAvatarInfo sLObjectAvatarInfo;
        synchronized (this.agentAvatarLock) {
            sLObjectAvatarInfo = this.agentAvatar;
        }
        return sLObjectAvatarInfo;
    }

    public final synchronized SLObjectInfo getAvatarObject(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        return this.allObjectsNearby.get(uuid);
    }

    public final ObjectsManager.ObjectDisplayList getDisplayObjects(ImmutableVector immutableVector, SLObjectFilterInfo sLObjectFilterInfo, MultipleChatterNameRetriever multipleChatterNameRetriever) {
        ArrayList<SLObjectDisplayInfo> arrayListAddDisplayObjects;
        int size;
        Intrinsics.checkNotNullParameter(immutableVector, "immutableVector");
        Intrinsics.checkNotNullParameter(sLObjectFilterInfo, "sLObjectFilterInfo");
        Intrinsics.checkNotNullParameter(multipleChatterNameRetriever, "multipleChatterNameRetriever");
        HashSet hashSet = new HashSet();
        synchronized (this) {
            arrayListAddDisplayObjects = addDisplayObjects(this.rootObjects.values(), sLObjectFilterInfo, immutableVector, true, multipleChatterNameRetriever, hashSet, false);
            size = this.objectNamesQueue.size();
            Unit unit = Unit.INSTANCE;
        }
        multipleChatterNameRetriever.retainChatters(hashSet);
        Debug.Printf("getDisplayObjects: objectList is %s, load queue %d", arrayListAddDisplayObjects != null ? Integer.toString(arrayListAddDisplayObjects.size()) : "null", Integer.valueOf(size));
        if (arrayListAddDisplayObjects == null) {
            ImmutableList immutableListOf = ImmutableList.of();
            Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
            return new ObjectsManager.ObjectDisplayList(immutableListOf, size != 0);
        }
        Collections.sort(arrayListAddDisplayObjects, this.objectDisplayInfoComparator);
        ImmutableList immutableListCopyOf = ImmutableList.copyOf((Collection) arrayListAddDisplayObjects);
        Intrinsics.checkNotNullExpressionValue(immutableListCopyOf, "copyOf(...)");
        return new ObjectsManager.ObjectDisplayList(immutableListCopyOf, size != 0);
    }

    public final synchronized SLObjectInfo getObjectInfo(int i) {
        UUID uuid = this.uuidsNearby.get(Integer.valueOf(i));
        if (uuid == null) {
            return null;
        }
        return this.allObjectsNearby.get(uuid);
    }

    public final int getObjectLocalID(UUID uuid) {
        synchronized (this) {
            if (uuid != null) {
                SLObjectInfo sLObjectInfo = this.allObjectsNearby.get(uuid);
                if (sLObjectInfo != null) {
                    return sLObjectInfo.getLocalID();
                }
            }
            return -1;
        }
    }

    public final UUID getObjectUUID(int i) {
        UUID uuid;
        synchronized (this) {
            uuid = this.uuidsNearby.get(Integer.valueOf(i));
        }
        return uuid;
    }

    public final boolean getSunHour(float[] fArr, boolean z) {
        Intrinsics.checkNotNullParameter(fArr, "fArr");
        synchronized (this.simSunHourLock) {
            if (!this.simSunHourDirty && !z) {
                return false;
            }
            fArr[0] = this.simSunHour;
            this.simSunHourDirty = false;
            return true;
        }
    }

    public final ImmutableList<SLObjectInfo> getUserTouchableObjects(SLAgentCircuit sLAgentCircuit, UUID uuid) {
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        ImmutableList.Builder builder = ImmutableList.builder();
        synchronized (this) {
            SLObjectInfo sLObjectInfo = this.allObjectsNearby.get(uuid);
            if (sLObjectInfo != null) {
                try {
                    for (SLObjectInfo sLObjectInfo2 : sLObjectInfo.getTreeNode()) {
                        if (sLObjectInfo2.isTouchable()) {
                            if (!sLObjectInfo2.getNameKnown()) {
                                sLAgentCircuit.RequestObjectName(sLObjectInfo2);
                            }
                            builder.add(sLObjectInfo2);
                        }
                    }
                } catch (NoSuchElementException e) {
                    Debug.Warning(e);
                }
            }
            Unit unit = Unit.INSTANCE;
        }
        ImmutableList<SLObjectInfo> immutableListBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableListBuild, "build(...)");
        return immutableListBuild;
    }

    public final synchronized void initSpatialIndex() {
        try {
            for (SLObjectInfo obj : this.rootObjects.values()) {
                /* BUILD 9.93: per-root isolation -- one
                 * throwing root must not stop the rest of
                 * the world entering the spatial index. */
                try {
                    obj.updateSpatialIndex(true);
                } catch (Throwable t) {
                    Debug.Warning(t);
                }
            }
        } catch (ConcurrentModificationException e) {
            Debug.Warning(e);
        }
    }

    public final synchronized boolean isParentOrSame(UUID uuid, UUID uuid2) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        if (Intrinsics.areEqual(uuid2, uuid)) {
            return true;
        }
        SLObjectInfo sLObjectInfo = this.allObjectsNearby.get(uuid2);
        if (sLObjectInfo != null) {
            for (SLObjectInfo parentObject = sLObjectInfo.getParentObject(); parentObject != null; parentObject = parentObject.getParentObject()) {
                if (Intrinsics.areEqual(parentObject.getId(), uuid)) {
                    return true;
                }
            }
        }
        return false;
    }

    /* JADX WARN: Code duplicated, block: B:57:0x0116  */
    public final boolean killObject$app_debug(SLAgentCircuit agentCircuit, int localID) {
        boolean result;
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        boolean myAvatarDetached = false;
        synchronized (this) {
            UUID uuid = this.uuidsNearby.remove(Integer.valueOf(localID));
            SLObjectInfo obj = null;
            if (uuid != null) {
                this.objectNamesQueue.remove(uuid);
                obj = this.allObjectsNearby.remove(uuid);
            }
            if (obj != null) {
                obj.setDead(true);
                /* BUILD 9.106: drop the localID->UUID
                 * binding on death (unregisterObject had
                 * zero callers); a recycled localID must
                 * not resolve overrides to this dead UUID. */
                GLTFMaterialStore.INSTANCE.unregisterObject(
                        localID, uuid);
                /* BUILD 9.110: legacy twin -- drop the dead
                 * object's legacy-material registrations. */
                obj.unregisterLegacyMaterials();
                /* BUILD 9.114: glTF listener refs too (the
                 * binding drop above never touched them). */
                obj.unregisterGLTFMaterials();
                if (obj.getParentID() == 0) {
                    this.rootObjects.remove(Integer.valueOf(localID));
                } else {
                    UUID parentUUID = this.uuidsNearby.get(Integer.valueOf(obj.getParentID()));
                    SLObjectInfo parent = parentUUID != null ? this.allObjectsNearby.get(parentUUID) : null;
                    if (parent != null) {
                        parent.removeChild(obj);
                        if ((parent instanceof SLObjectAvatarInfo) && ((SLObjectAvatarInfo) parent).getIsMyAvatarField()) {
                            agentCircuit.processMyAttachmentUpdate(parent);
                        }
                    } else {
                        LinkedList<SLObjectInfo> linkedList = this.orphanObjects.get(Integer.valueOf(obj.getParentID()));
                        if (linkedList != null) {
                            linkedList.remove(obj);
                            if (linkedList.isEmpty()) {
                                this.orphanObjects.remove(Integer.valueOf(obj.getParentID()));
                            }
                        }
                    }
                }
                LinkedList<SLObjectInfo> avatarChildren = null;
                boolean detached = false;
                try {
                    for (SLObjectInfo child : obj.getTreeNode()) {
                        if (child.isAvatar()) {
                            if (avatarChildren == null) {
                                avatarChildren = new LinkedList();
                            }
                            avatarChildren.add(child);
                        } else {
                            killObject$app_debug(agentCircuit, child.getLocalID());
                        }
                    }
                    if (avatarChildren != null) {
                        try {
                            for (SLObjectInfo child2 : avatarChildren) {
                                Intrinsics.checkNotNull(child2);
                                obj.removeChild(child2);
                                child2.setParentID(0);
                                if ((child2 instanceof SLObjectAvatarInfo) && ((SLObjectAvatarInfo) child2).getIsMyAvatarField()) {
                                    detached = true;
                                }
                                this.rootObjects.put(Integer.valueOf(child2.getLocalID()), child2);
                            }
                        } catch (NoSuchElementException e) {
                            Debug.Warning(e);
                        }
                    }
                } catch (NoSuchElementException e2) {
                    Debug.Warning(e2);
                    detached = false;
                }
                myAvatarDetached = detached;
                obj.removeFromSpatialIndex();
                result = uuid != null;
                Unit unit = Unit.INSTANCE;
            } else {
                result = uuid != null;
                Unit unit2 = Unit.INSTANCE;
            }
        }
        UserManager manager = this.userManager;
        if (manager != null) {
            manager.getObjectsManager().requestObjectProfileUpdate(localID);
            if (myAvatarDetached) {
                manager.getObjectsManager().myAvatarState().requestUpdate(SubscriptionSingleKey.Value);
            }
        }
        return result;
    }

    public final synchronized void reset(UserManager userManager) {
        if (userManager != this.userManager) {
            if (this.userManager != null) {
                UserManager userManager2 = this.userManager;
                Intrinsics.checkNotNull(userManager2);
                userManager2.getObjectsManager().clearParcelInfo(this);
            }
            this.userManager = userManager;
            if (this.userManager != null) {
                UserManager userManager3 = this.userManager;
                Intrinsics.checkNotNull(userManager3);
                userManager3.getObjectsManager().setParcelInfo(this);
            }
        }
        /* BUILD 9.106: region reset drops localID
         * bindings + parked overrides with the objects. */
        GLTFMaterialStore.INSTANCE.clearLocalBindings();
        this.uuidsNearby.clear();
        for (SLObjectInfo sLObjectInfo : this.allObjectsNearby.values()) {
            DrawListObjectEntry existingDrawListEntry = sLObjectInfo.getExistingDrawListEntry();
            if (existingDrawListEntry != null) {
                existingDrawListEntry.requestEntryRemoval();
            }
            sLObjectInfo.clearDrawListEntry();
            /* BUILD 9.114 degradation hunt (convicted):
             * reset dropped every object without dropping
             * its material-listener registrations; weak
             * refs survived until GC, inflating the
             * session listener census and keeping TTL
             * re-ask liveness alive for dead IDs. */
            sLObjectInfo.unregisterLegacyMaterials();
            sLObjectInfo.unregisterGLTFMaterials();
        }
        this.allObjectsNearby.clear();
        this.rootObjects.clear();
        this.orphanObjects.clear();
        this.earlyObjectAnimations.clear();
        this.earlyAvatarAppearances.clear();
        this.objectNamesQueue.clear();
        this.terrainData.reset();
        this.simSunHour = 0.5f;
        this.simSunHourDirty = false;
    }

    public final void setAgentAvatar(SLObjectAvatarInfo sLObjectAvatarInfo) {
        synchronized (this.agentAvatarLock) {
            this.agentAvatar = sLObjectAvatarInfo;
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void setDrawDistance(float f) {
        synchronized (this) {
            if (!(this.drawDistance == f)) {
                this.drawDistance = f;
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void setSunHour$app_debug(float f) {
        Debug.Printf("Windlight: Simulator sun hour set to %f", Float.valueOf(f));
        synchronized (this.simSunHourLock) {
            this.simSunHour = f;
            this.simSunHourDirty = true;
            Unit unit = Unit.INSTANCE;
        }
    }

    public final synchronized boolean updateObjectParent$app_debug(int i, SLObjectInfo sLObjectInfo) {
        Intrinsics.checkNotNullParameter(sLObjectInfo, "sLObjectInfo");
        if (i == sLObjectInfo.getParentID()) {
            return false;
        }
        if (i != 0) {
            UUID uuid = this.uuidsNearby.get(Integer.valueOf(i));
            SLObjectInfo sLObjectInfo2 = uuid != null ? this.allObjectsNearby.get(uuid) : null;
            if (sLObjectInfo2 != null) {
                sLObjectInfo2.removeChild(sLObjectInfo);
                sLObjectInfo2.updateSpatialIndex(false);
            }
            LinkedList<SLObjectInfo> linkedList = this.orphanObjects.get(Integer.valueOf(i));
            if (linkedList != null) {
                linkedList.remove(sLObjectInfo);
            }
        } else {
            this.rootObjects.remove(Integer.valueOf(sLObjectInfo.getLocalID()));
        }
        if (sLObjectInfo.getParentID() != 0) {
            UUID uuid2 = this.uuidsNearby.get(Integer.valueOf(sLObjectInfo.getParentID()));
            SLObjectInfo sLObjectInfo3 = uuid2 != null ? this.allObjectsNearby.get(uuid2) : null;
            if (sLObjectInfo3 != null) {
                sLObjectInfo.setHierLevel(sLObjectInfo3.getHierLevel() + 1);
                sLObjectInfo.setIsAttachmentAll(!sLObjectInfo3.isAvatar() ? sLObjectInfo3.getIsAttachment() : true);
                sLObjectInfo3.addChild(sLObjectInfo);
            } else {
                LinkedList<SLObjectInfo> linkedList2 = this.orphanObjects.get(Integer.valueOf(sLObjectInfo.getParentID()));
                if (linkedList2 == null) {
                    linkedList2 = new LinkedList<>();
                    this.orphanObjects.put(Integer.valueOf(sLObjectInfo.getParentID()), linkedList2);
                }
                linkedList2.add(sLObjectInfo);
            }
        } else {
            sLObjectInfo.setHierLevel(0);
            sLObjectInfo.setIsAttachmentAll(false);
            this.rootObjects.put(Integer.valueOf(sLObjectInfo.getLocalID()), sLObjectInfo);
        }
        sLObjectInfo.updateSpatialIndex(false);
        return true;
    }
}
