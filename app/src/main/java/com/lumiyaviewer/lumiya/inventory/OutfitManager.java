package com.lumiyaviewer.lumiya.inventory;

import androidx.core.app.NotificationCompat;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.orm.InventoryDB;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearableType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventory;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryType;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: OutfitManager.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000r\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010!\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0007\u0018\u0000 32\u00020\u0001:\u00042345B\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u000e\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u000fJ \u0010\u0013\u001a\u00020\u00112\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00172\b\b\u0002\u0010\u0018\u001a\u00020\u0019J\u000e\u0010\u001a\u001a\u00020\u00112\u0006\u0010\u0014\u001a\u00020\u0015J\u000e\u0010\u001b\u001a\u00020\u00112\u0006\u0010\u001c\u001a\u00020\u001dJ\"\u0010\u001e\u001a\b\u0012\u0004\u0012\u00020\u001d0\u001f2\f\u0010 \u001a\b\u0012\u0004\u0012\u00020\u001d0\u001f2\u0006\u0010!\u001a\u00020\bJ\f\u0010\"\u001a\b\u0012\u0004\u0012\u00020\u001d0\u001fJ\u000e\u0010#\u001a\u00020\u00112\u0006\u0010$\u001a\u00020%J\u0010\u0010&\u001a\u00020\u00112\b\b\u0002\u0010'\u001a\u00020\u0019J\u000e\u0010(\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u000fJ \u0010)\u001a\u00020\u00112\f\u0010 \u001a\b\u0012\u0004\u0012\u00020\u00150*2\n\b\u0002\u0010+\u001a\u0004\u0018\u00010\u0015J\u0010\u0010,\u001a\u0004\u0018\u00010-2\u0006\u0010.\u001a\u00020/J\u000e\u00100\u001a\u00020\u00112\u0006\u0010!\u001a\u00020\bJ\u0018\u00101\u001a\u00020\u00112\u0006\u0010\u0014\u001a\u00020\u00152\b\b\u0002\u0010\u0018\u001a\u00020\u0019R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082D¢\u0006\u0002\n\u0000R\u001e\u0010\t\u001a\u00020\b2\u0006\u0010\u0007\u001a\u00020\b@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u000e\u0010\f\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000f0\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u00066"}, d2 = {"Lcom/lumiyaviewer/lumiya/inventory/OutfitManager;", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "REBAKE_THROTTLE_MS", "", "<set-?>", "Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$CategoryFilter;", "activeCategoryFilter", "getActiveCategoryFilter", "()Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$CategoryFilter;", "lastRebakeTimeMs", "listeners", "Ljava/util/concurrent/CopyOnWriteArrayList;", "Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeListener;", "addChangeListener", "", "listener", "attachItem", "item", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "attachmentPoint", "", "append", "", "detachItem", "detachWornItem", "wornItem", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarAppearance$WornItem;", "filterWornItems", "", "items", "filter", "getWornItems", "notifyListeners", NotificationCompat.CATEGORY_EVENT, "Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent;", "rebakeTextures", "force", "removeChangeListener", "replaceOutfit", "", "outfitFolder", "saveCurrentOutfit", "Ljava/util/UUID;", "folderName", "", "setCategoryFilter", "wearItem", "CategoryFilter", "Companion", "OutfitChangeEvent", "OutfitChangeListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class OutfitManager {
    private final long REBAKE_THROTTLE_MS;
    private CategoryFilter activeCategoryFilter;
    private long lastRebakeTimeMs;
    private final CopyOnWriteArrayList<OutfitChangeListener> listeners;
    private final UserManager userManager;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final ConcurrentHashMap<UUID, OutfitManager> instances = new ConcurrentHashMap<>();
    private static final Map<Integer, String> ATTACHMENT_POINTS = MapsKt.mapOf(TuplesKt.to(0, "Default"), TuplesKt.to(1, "Chest"), TuplesKt.to(2, "Skull"), TuplesKt.to(3, "Left Shoulder"), TuplesKt.to(4, "Right Shoulder"), TuplesKt.to(5, "Left Hand"), TuplesKt.to(6, "Right Hand"), TuplesKt.to(7, "Left Foot"), TuplesKt.to(8, "Right Foot"), TuplesKt.to(9, "Spine"), TuplesKt.to(10, "Pelvis"), TuplesKt.to(11, "Mouth"), TuplesKt.to(12, "Chin"), TuplesKt.to(13, "Left Ear"), TuplesKt.to(14, "Right Ear"), TuplesKt.to(15, "Left Eye"), TuplesKt.to(16, "Right Eye"), TuplesKt.to(17, "Nose"), TuplesKt.to(18, "Right Upper Arm"), TuplesKt.to(19, "Right Lower Arm"), TuplesKt.to(20, "Left Upper Arm"), TuplesKt.to(21, "Left Lower Arm"), TuplesKt.to(22, "Right Hip"), TuplesKt.to(23, "Right Upper Leg"), TuplesKt.to(24, "Right Lower Leg"), TuplesKt.to(25, "Left Hip"), TuplesKt.to(26, "Left Upper Leg"), TuplesKt.to(27, "Left Lower Leg"), TuplesKt.to(28, "Stomach"), TuplesKt.to(29, "Left Pec"), TuplesKt.to(30, "Right Pec"), TuplesKt.to(31, "HUD Top Left"), TuplesKt.to(32, "HUD Top Center"), TuplesKt.to(33, "HUD Top Right"), TuplesKt.to(34, "HUD Center"), TuplesKt.to(35, "HUD Bottom Left"), TuplesKt.to(36, "HUD Bottom"), TuplesKt.to(37, "HUD Bottom Right"), TuplesKt.to(38, "Neck"), TuplesKt.to(39, "Root"));

    /* JADX INFO: compiled from: OutfitManager.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeListener;", "", "onOutfitChanged", "", NotificationCompat.CATEGORY_EVENT, "Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OutfitChangeListener {
        void onOutfitChanged(OutfitChangeEvent event);
    }

    /* JADX INFO: compiled from: OutfitManager.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[CategoryFilter.values().length];
            try {
                iArr[CategoryFilter.ALL.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[CategoryFilter.CLOTHING.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[CategoryFilter.BODY_PARTS.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                iArr[CategoryFilter.ATTACHMENTS.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            try {
                iArr[CategoryFilter.HUDS.ordinal()] = 5;
            } catch (NoSuchFieldError e5) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    public /* synthetic */ OutfitManager(UserManager userManager, DefaultConstructorMarker defaultConstructorMarker) {
        this(userManager);
    }

    @JvmStatic
    public static final OutfitManager getInstance(UserManager userManager) {
        return INSTANCE.getInstance(userManager);
    }

    private OutfitManager(UserManager userManager) {
        this.userManager = userManager;
        this.listeners = new CopyOnWriteArrayList<>();
        this.REBAKE_THROTTLE_MS = 2000L;
        this.activeCategoryFilter = CategoryFilter.ALL;
    }

    /* JADX INFO: compiled from: OutfitManager.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u000e\n\u0002\b\t\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000b¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$CategoryFilter;", "", "displayName", "", "(Ljava/lang/String;ILjava/lang/String;)V", "getDisplayName", "()Ljava/lang/String;", "ALL", "CLOTHING", "ATTACHMENTS", "BODY_PARTS", "HUDS", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum CategoryFilter {
        ALL("All Items"),
        CLOTHING("Clothing"),
        ATTACHMENTS("Attachments"),
        BODY_PARTS("Body Parts"),
        HUDS("HUDs");

        private final String displayName;
        private static final /* synthetic */ CategoryFilter[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<CategoryFilter> getEntries() {
            return $ENTRIES;
        }

        CategoryFilter(String displayName) {
            this.displayName = displayName;
        }

        public final String getDisplayName() {
            return this.displayName;
        }
    }

    /* JADX INFO: compiled from: OutfitManager.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b6\u0018\u00002\u00020\u0001:\u0006\u0003\u0004\u0005\u0006\u0007\bB\u0007\b\u0004¢\u0006\u0002\u0010\u0002\u0082\u0001\u0006\t\n\u000b\f\r\u000e¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent;", "", "()V", "COFUpdated", "ItemDetached", "ItemWorn", "OutfitReplaced", "OutfitSaved", "RebakeTriggered", "Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent$COFUpdated;", "Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent$ItemDetached;", "Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent$ItemWorn;", "Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent$OutfitReplaced;", "Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent$OutfitSaved;", "Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent$RebakeTriggered;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static abstract class OutfitChangeEvent {
        public /* synthetic */ OutfitChangeEvent(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        /* JADX INFO: compiled from: OutfitManager.kt */
        @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002¨\u0006\u0003"}, d2 = {"Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent$COFUpdated;", "Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent;", "()V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class COFUpdated extends OutfitChangeEvent {
            public static final COFUpdated INSTANCE = new COFUpdated();

            private COFUpdated() {
                super(null);
            }
        }

        private OutfitChangeEvent() {
        }

        /* JADX INFO: compiled from: OutfitManager.kt */
        @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\t\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\t\u0010\n\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000b\u001a\u00020\u0005HÆ\u0003J\u001d\u0010\f\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\r\u001a\u00020\u00052\b\u0010\u000e\u001a\u0004\u0018\u00010\u000fHÖ\u0003J\t\u0010\u0010\u001a\u00020\u0011HÖ\u0001J\t\u0010\u0012\u001a\u00020\u0013HÖ\u0001R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0004\u0010\u0007R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\t¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent$ItemWorn;", "Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent;", "itemUUID", "Ljava/util/UUID;", "isAttachment", "", "(Ljava/util/UUID;Z)V", "()Z", "getItemUUID", "()Ljava/util/UUID;", "component1", "component2", "copy", "equals", "other", "", "hashCode", "", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final /* data */ class ItemWorn extends OutfitChangeEvent {
            private final boolean isAttachment;
            private final UUID itemUUID;

            public static /* synthetic */ ItemWorn copy$default(ItemWorn itemWorn, UUID uuid, boolean z, int i, Object obj) {
                if ((i & 1) != 0) {
                    uuid = itemWorn.itemUUID;
                }
                if ((i & 2) != 0) {
                    z = itemWorn.isAttachment;
                }
                return itemWorn.copy(uuid, z);
            }

            /* JADX INFO: renamed from: component1, reason: from getter */
            public final UUID component1() {
                return this.itemUUID;
            }

            /* JADX INFO: renamed from: component2, reason: from getter */
            public final boolean component2() {
                return this.isAttachment;
            }

            public final ItemWorn copy(UUID itemUUID, boolean isAttachment) {
                Intrinsics.checkNotNullParameter(itemUUID, "itemUUID");
                return new ItemWorn(itemUUID, isAttachment);
            }

            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                }
                if (!(other instanceof ItemWorn)) {
                    return false;
                }
                ItemWorn itemWorn = (ItemWorn) other;
                return Intrinsics.areEqual(this.itemUUID, itemWorn.itemUUID) && this.isAttachment == itemWorn.isAttachment;
            }

            public int hashCode() {
                return (this.itemUUID.hashCode() * 31) + Boolean.hashCode(this.isAttachment);
            }

            public String toString() {
                return "ItemWorn(itemUUID=" + this.itemUUID + ", isAttachment=" + this.isAttachment + ')';
            }

            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            public ItemWorn(UUID itemUUID, boolean isAttachment) {
                super(null);
                Intrinsics.checkNotNullParameter(itemUUID, "itemUUID");
                this.itemUUID = itemUUID;
                this.isAttachment = isAttachment;
            }

            public final UUID getItemUUID() {
                return this.itemUUID;
            }

            public final boolean isAttachment() {
                return this.isAttachment;
            }
        }

        /* JADX INFO: compiled from: OutfitManager.kt */
        @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\t\u0010\u0007\u001a\u00020\u0003HÆ\u0003J\u0013\u0010\b\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\fHÖ\u0003J\t\u0010\r\u001a\u00020\u000eHÖ\u0001J\t\u0010\u000f\u001a\u00020\u0010HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent$ItemDetached;", "Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent;", "itemUUID", "Ljava/util/UUID;", "(Ljava/util/UUID;)V", "getItemUUID", "()Ljava/util/UUID;", "component1", "copy", "equals", "", "other", "", "hashCode", "", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final /* data */ class ItemDetached extends OutfitChangeEvent {
            private final UUID itemUUID;

            public static /* synthetic */ ItemDetached copy$default(ItemDetached itemDetached, UUID uuid, int i, Object obj) {
                if ((i & 1) != 0) {
                    uuid = itemDetached.itemUUID;
                }
                return itemDetached.copy(uuid);
            }

            /* JADX INFO: renamed from: component1, reason: from getter */
            public final UUID component1() {
                return this.itemUUID;
            }

            public final ItemDetached copy(UUID itemUUID) {
                Intrinsics.checkNotNullParameter(itemUUID, "itemUUID");
                return new ItemDetached(itemUUID);
            }

            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                }
                return (other instanceof ItemDetached) && Intrinsics.areEqual(this.itemUUID, ((ItemDetached) other).itemUUID);
            }

            public int hashCode() {
                return this.itemUUID.hashCode();
            }

            public String toString() {
                return "ItemDetached(itemUUID=" + this.itemUUID + ')';
            }

            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            public ItemDetached(UUID itemUUID) {
                super(null);
                Intrinsics.checkNotNullParameter(itemUUID, "itemUUID");
                this.itemUUID = itemUUID;
            }

            public final UUID getItemUUID() {
                return this.itemUUID;
            }
        }

        /* JADX INFO: compiled from: OutfitManager.kt */
        @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\u000f\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003¢\u0006\u0002\u0010\u0004J\u000b\u0010\u0007\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\u0015\u0010\b\u001a\u00020\u00002\n\b\u0002\u0010\u0002\u001a\u0004\u0018\u00010\u0003HÆ\u0001J\u0013\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\fHÖ\u0003J\t\u0010\r\u001a\u00020\u000eHÖ\u0001J\t\u0010\u000f\u001a\u00020\u0010HÖ\u0001R\u0013\u0010\u0002\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent$OutfitReplaced;", "Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent;", "outfitFolderUUID", "Ljava/util/UUID;", "(Ljava/util/UUID;)V", "getOutfitFolderUUID", "()Ljava/util/UUID;", "component1", "copy", "equals", "", "other", "", "hashCode", "", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final /* data */ class OutfitReplaced extends OutfitChangeEvent {
            private final UUID outfitFolderUUID;

            public static /* synthetic */ OutfitReplaced copy$default(OutfitReplaced outfitReplaced, UUID uuid, int i, Object obj) {
                if ((i & 1) != 0) {
                    uuid = outfitReplaced.outfitFolderUUID;
                }
                return outfitReplaced.copy(uuid);
            }

            /* JADX INFO: renamed from: component1, reason: from getter */
            public final UUID component1() {
                return this.outfitFolderUUID;
            }

            public final OutfitReplaced copy(UUID outfitFolderUUID) {
                return new OutfitReplaced(outfitFolderUUID);
            }

            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                }
                return (other instanceof OutfitReplaced) && Intrinsics.areEqual(this.outfitFolderUUID, ((OutfitReplaced) other).outfitFolderUUID);
            }

            public int hashCode() {
                if (this.outfitFolderUUID == null) {
                    return 0;
                }
                return this.outfitFolderUUID.hashCode();
            }

            public String toString() {
                return "OutfitReplaced(outfitFolderUUID=" + this.outfitFolderUUID + ')';
            }

            public OutfitReplaced(UUID outfitFolderUUID) {
                super(null);
                this.outfitFolderUUID = outfitFolderUUID;
            }

            public final UUID getOutfitFolderUUID() {
                return this.outfitFolderUUID;
            }
        }

        /* JADX INFO: compiled from: OutfitManager.kt */
        @Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\t\u0010\u000b\u001a\u00020\u0003HÆ\u0003J\t\u0010\f\u001a\u00020\u0005HÆ\u0003J\u001d\u0010\r\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011HÖ\u0003J\t\u0010\u0012\u001a\u00020\u0013HÖ\u0001J\t\u0010\u0014\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent$OutfitSaved;", "Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent;", "folderName", "", "folderUUID", "Ljava/util/UUID;", "(Ljava/lang/String;Ljava/util/UUID;)V", "getFolderName", "()Ljava/lang/String;", "getFolderUUID", "()Ljava/util/UUID;", "component1", "component2", "copy", "equals", "", "other", "", "hashCode", "", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final /* data */ class OutfitSaved extends OutfitChangeEvent {
            private final String folderName;
            private final UUID folderUUID;

            public static /* synthetic */ OutfitSaved copy$default(OutfitSaved outfitSaved, String str, UUID uuid, int i, Object obj) {
                if ((i & 1) != 0) {
                    str = outfitSaved.folderName;
                }
                if ((i & 2) != 0) {
                    uuid = outfitSaved.folderUUID;
                }
                return outfitSaved.copy(str, uuid);
            }

            /* JADX INFO: renamed from: component1, reason: from getter */
            public final String component1() {
                return this.folderName;
            }

            /* JADX INFO: renamed from: component2, reason: from getter */
            public final UUID component2() {
                return this.folderUUID;
            }

            public final OutfitSaved copy(String folderName, UUID folderUUID) {
                Intrinsics.checkNotNullParameter(folderName, "folderName");
                Intrinsics.checkNotNullParameter(folderUUID, "folderUUID");
                return new OutfitSaved(folderName, folderUUID);
            }

            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                }
                if (!(other instanceof OutfitSaved)) {
                    return false;
                }
                OutfitSaved outfitSaved = (OutfitSaved) other;
                return Intrinsics.areEqual(this.folderName, outfitSaved.folderName) && Intrinsics.areEqual(this.folderUUID, outfitSaved.folderUUID);
            }

            public int hashCode() {
                return (this.folderName.hashCode() * 31) + this.folderUUID.hashCode();
            }

            public String toString() {
                return "OutfitSaved(folderName=" + this.folderName + ", folderUUID=" + this.folderUUID + ')';
            }

            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            public OutfitSaved(String folderName, UUID folderUUID) {
                super(null);
                Intrinsics.checkNotNullParameter(folderName, "folderName");
                Intrinsics.checkNotNullParameter(folderUUID, "folderUUID");
                this.folderName = folderName;
                this.folderUUID = folderUUID;
            }

            public final String getFolderName() {
                return this.folderName;
            }

            public final UUID getFolderUUID() {
                return this.folderUUID;
            }
        }

        /* JADX INFO: compiled from: OutfitManager.kt */
        @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0007\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\t\u0010\u0007\u001a\u00020\u0003HÆ\u0003J\u0013\u0010\b\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\t\u001a\u00020\u00032\b\u0010\n\u001a\u0004\u0018\u00010\u000bHÖ\u0003J\t\u0010\f\u001a\u00020\rHÖ\u0001J\t\u0010\u000e\u001a\u00020\u000fHÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent$RebakeTriggered;", "Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$OutfitChangeEvent;", "throttled", "", "(Z)V", "getThrottled", "()Z", "component1", "copy", "equals", "other", "", "hashCode", "", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final /* data */ class RebakeTriggered extends OutfitChangeEvent {
            private final boolean throttled;

            public static /* synthetic */ RebakeTriggered copy$default(RebakeTriggered rebakeTriggered, boolean z, int i, Object obj) {
                if ((i & 1) != 0) {
                    z = rebakeTriggered.throttled;
                }
                return rebakeTriggered.copy(z);
            }

            /* JADX INFO: renamed from: component1, reason: from getter */
            public final boolean component1() {
                return this.throttled;
            }

            public final RebakeTriggered copy(boolean throttled) {
                return new RebakeTriggered(throttled);
            }

            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                }
                return (other instanceof RebakeTriggered) && this.throttled == ((RebakeTriggered) other).throttled;
            }

            public int hashCode() {
                return Boolean.hashCode(this.throttled);
            }

            public String toString() {
                return "RebakeTriggered(throttled=" + this.throttled + ')';
            }

            public RebakeTriggered(boolean throttled) {
                super(null);
                this.throttled = throttled;
            }

            public final boolean getThrottled() {
                return this.throttled;
            }
        }
    }

    public final CategoryFilter getActiveCategoryFilter() {
        return this.activeCategoryFilter;
    }

    public final void addChangeListener(OutfitChangeListener listener) {
        Intrinsics.checkNotNullParameter(listener, "listener");
        if (!this.listeners.contains(listener)) {
            this.listeners.add(listener);
        }
    }

    public final void removeChangeListener(OutfitChangeListener listener) {
        Intrinsics.checkNotNullParameter(listener, "listener");
        this.listeners.remove(listener);
    }

    public final void notifyListeners(OutfitChangeEvent event) {
        Intrinsics.checkNotNullParameter(event, "event");
        for (OutfitChangeListener listener : this.listeners) {
            try {
                listener.onOutfitChanged(event);
            } catch (Exception e) {
                Debug.Warning(e);
            }
        }
    }

    public final void setCategoryFilter(CategoryFilter filter) {
        Intrinsics.checkNotNullParameter(filter, "filter");
        this.activeCategoryFilter = filter;
        notifyListeners(OutfitChangeEvent.COFUpdated.INSTANCE);
    }

    public final List<SLAvatarAppearance.WornItem> getWornItems() {
        SLAvatarAppearance appearance;
        SLAgentCircuit circuit = this.userManager.getActiveAgentCircuit();
        if (circuit == null) {
            return CollectionsKt.emptyList();
        }
        SLModules modules = circuit.getModules();
        if (modules == null || (appearance = modules.getAvatarAppearance()) == null) {
            return CollectionsKt.emptyList();
        }
        ImmutableList<SLAvatarAppearance.WornItem> wornItems = appearance.getWornItems();
        return wornItems == null ? CollectionsKt.emptyList() : filterWornItems(wornItems, this.activeCategoryFilter);
    }

    /* JADX WARN: Code duplicated, block: B:17:0x005a  */
    /* JADX WARN: Code duplicated, block: B:32:0x0078  */
    public final List<SLAvatarAppearance.WornItem> filterWornItems(List<? extends SLAvatarAppearance.WornItem> items, CategoryFilter filter) {
        Intrinsics.checkNotNullParameter(items, "items");
        Intrinsics.checkNotNullParameter(filter, "filter");
        List<? extends SLAvatarAppearance.WornItem> $this$filter$iv = items;
        Collection destination$iv$iv = new ArrayList();
        for (Object element$iv$iv : $this$filter$iv) {
            SLAvatarAppearance.WornItem item = (SLAvatarAppearance.WornItem) element$iv$iv;
            SLWearableType wornOn = item.getWornOnValue();
            int attachPt = item.getAttachedToValue();
            boolean z = true;
            switch (WhenMappings.$EnumSwitchMapping$0[filter.ordinal()]) {
                case 1:
                    break;
                case 2:
                    if (wornOn == null || wornOn.isBodyPart()) {
                        z = false;
                    }
                    break;
                case 3:
                    if (wornOn == null || !wornOn.isBodyPart()) {
                        z = false;
                    }
                    break;
                case 4:
                    if (wornOn != null) {
                        z = false;
                    } else if (!(1 <= attachPt && attachPt < 31)) {
                        if (!(38 <= attachPt && attachPt < 40)) {
                            z = false;
                        }
                    }
                    break;
                case 5:
                    if (wornOn != null) {
                        z = false;
                    } else if (!(31 <= attachPt && attachPt < 38)) {
                        z = false;
                    }
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
            if (z) {
                destination$iv$iv.add(element$iv$iv);
            }
        }
        return (List) destination$iv$iv;
    }

    public static /* synthetic */ void wearItem$default(OutfitManager outfitManager, SLInventoryEntry sLInventoryEntry, boolean z, int i, Object obj) {
        if ((i & 2) != 0) {
            z = false;
        }
        outfitManager.wearItem(sLInventoryEntry, z);
    }

    public final void wearItem(SLInventoryEntry item, boolean append) {
        SLModules modules;
        SLAvatarAppearance appearance;
        UUID itemUUID;
        Intrinsics.checkNotNullParameter(item, "item");
        SLAgentCircuit circuit = this.userManager.getActiveAgentCircuit();
        if (circuit == null || (modules = circuit.getModules()) == null || (appearance = modules.getAvatarAppearance()) == null || (itemUUID = item.uuid) == null) {
            return;
        }
        if (item.isWearable()) {
            appearance.WearItem(item, append);
            notifyListeners(new OutfitChangeEvent.ItemWorn(itemUUID, false));
        } else {
            attachItem(item, 0, append);
        }
    }

    public static /* synthetic */ void attachItem$default(OutfitManager outfitManager, SLInventoryEntry sLInventoryEntry, int i, boolean z, int i2, Object obj) {
        if ((i2 & 4) != 0) {
            z = false;
        }
        outfitManager.attachItem(sLInventoryEntry, i, z);
    }

    public final void attachItem(SLInventoryEntry item, int attachmentPoint, boolean append) {
        SLModules modules;
        SLAvatarAppearance appearance;
        UUID itemUUID;
        Intrinsics.checkNotNullParameter(item, "item");
        SLAgentCircuit circuit = this.userManager.getActiveAgentCircuit();
        if (circuit == null || (modules = circuit.getModules()) == null || (appearance = modules.getAvatarAppearance()) == null || (itemUUID = item.uuid) == null) {
            return;
        }
        appearance.AttachInventoryItem(item, attachmentPoint, append);
        notifyListeners(new OutfitChangeEvent.ItemWorn(itemUUID, true));
    }

    public final void detachItem(SLInventoryEntry item) {
        SLModules modules;
        SLAvatarAppearance appearance;
        UUID itemUUID;
        Intrinsics.checkNotNullParameter(item, "item");
        SLAgentCircuit circuit = this.userManager.getActiveAgentCircuit();
        if (circuit == null || (modules = circuit.getModules()) == null || (appearance = modules.getAvatarAppearance()) == null || (itemUUID = item.uuid) == null) {
            return;
        }
        if (item.isWearable()) {
            appearance.TakeItemOff(item);
        } else {
            appearance.DetachInventoryItem(item);
        }
        notifyListeners(new OutfitChangeEvent.ItemDetached(itemUUID));
    }

    public final void detachWornItem(SLAvatarAppearance.WornItem wornItem) {
        SLModules modules;
        SLAvatarAppearance appearance;
        UUID itemID;
        Intrinsics.checkNotNullParameter(wornItem, "wornItem");
        SLAgentCircuit circuit = this.userManager.getActiveAgentCircuit();
        if (circuit == null || (modules = circuit.getModules()) == null || (appearance = modules.getAvatarAppearance()) == null || (itemID = wornItem.getItemIDValue()) == null) {
            return;
        }
        if (wornItem.getWornOnValue() != null) {
            appearance.TakeItemOff(itemID);
        } else {
            appearance.DetachItem(wornItem);
        }
        notifyListeners(new OutfitChangeEvent.ItemDetached(itemID));
    }

    public static /* synthetic */ void replaceOutfit$default(OutfitManager outfitManager, List list, SLInventoryEntry sLInventoryEntry, int i, Object obj) {
        if ((i & 2) != 0) {
            sLInventoryEntry = null;
        }
        outfitManager.replaceOutfit(list, sLInventoryEntry);
    }

    public final void replaceOutfit(List<SLInventoryEntry> items, SLInventoryEntry outfitFolder) {
        SLModules modules;
        SLAvatarAppearance appearance;
        Intrinsics.checkNotNullParameter(items, "items");
        SLAgentCircuit circuit = this.userManager.getActiveAgentCircuit();
        if (circuit == null || (modules = circuit.getModules()) == null || (appearance = modules.getAvatarAppearance()) == null) {
            return;
        }
        appearance.ChangeOutfit(items, true, outfitFolder);
        notifyListeners(new OutfitChangeEvent.OutfitReplaced(outfitFolder != null ? outfitFolder.uuid : null));
    }

    public final UUID saveCurrentOutfit(String folderName) {
        SLModules modules;
        SLAvatarAppearance appearance;
        SLModules modules2;
        SLInventory inv;
        InventoryDB db;
        SLInventoryEntry rootFolder;
        UUID rootUUID;
        SLInventoryEntry itemEntry;
        Intrinsics.checkNotNullParameter(folderName, "folderName");
        SLAgentCircuit circuit = this.userManager.getActiveAgentCircuit();
        if (circuit == null || (modules = circuit.getModules()) == null || (appearance = modules.getAvatarAppearance()) == null || (modules2 = circuit.getModules()) == null || (inv = modules2.getInventory()) == null || (db = this.userManager.getInventoryManager().getDatabase()) == null || (rootFolder = inv.rootFolder) == null || (rootUUID = rootFolder.uuid) == null) {
            return null;
        }
        SLInventoryEntry sLInventoryEntryFindSpecialFolder = db.findSpecialFolder(rootUUID, 48);
        if (sLInventoryEntryFindSpecialFolder == null) {
            UUID it = inv.DoCreateNewFolder(rootFolder, "My Outfits", false, null);
            sLInventoryEntryFindSpecialFolder = it != null ? db.findEntry(it) : null;
        }
        SLInventoryEntry myOutfitsFolder = sLInventoryEntryFindSpecialFolder;
        SLInventoryEntry parentEntry = myOutfitsFolder == null ? rootFolder : myOutfitsFolder;
        UUID newFolderUUID = inv.DoCreateNewFolder(parentEntry, folderName, true, null);
        if (newFolderUUID == null) {
            return null;
        }
        SLInventoryEntry newFolderEntry = db.findEntry(newFolderUUID);
        ImmutableList<SLAvatarAppearance.WornItem> wornItems = appearance.getWornItems();
        if (wornItems != null && newFolderEntry != null) {
            UnmodifiableIterator<SLAvatarAppearance.WornItem> it2 = wornItems.iterator();
            while (it2.hasNext()) {
                SLAvatarAppearance.WornItem wornItem = it2.next();
                UUID itemUUID = wornItem.getItemIDValue();
                if (itemUUID != null && (itemEntry = db.findEntry(itemUUID)) != null) {
                    int invType = (wornItem.getWornOnValue() != null ? SLInventoryType.IT_WEARABLE : SLInventoryType.IT_OBJECT).getTypeCode();
                    int assetType = SLAssetType.AT_LINK.getTypeCode();
                    String str = itemEntry.name;
                    if (str == null) {
                        str = "";
                    }
                    inv.LinkInventoryItem(newFolderEntry, itemUUID, invType, assetType, str, "");
                    parentEntry = parentEntry;
                }
            }
        }
        notifyListeners(new OutfitChangeEvent.OutfitSaved(folderName, newFolderUUID));
        return newFolderUUID;
    }

    public static /* synthetic */ void rebakeTextures$default(OutfitManager outfitManager, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            z = false;
        }
        outfitManager.rebakeTextures(z);
    }

    public final void rebakeTextures(boolean force) {
        SLModules modules;
        long now = System.currentTimeMillis();
        if (!force && now - this.lastRebakeTimeMs < this.REBAKE_THROTTLE_MS) {
            Debug.Log("OutfitManager: Rebake request throttled (" + (now - this.lastRebakeTimeMs) + "ms since last rebake)");
            notifyListeners(new OutfitChangeEvent.RebakeTriggered(true));
            return;
        }
        this.lastRebakeTimeMs = now;
        SLAgentCircuit circuit = this.userManager.getActiveAgentCircuit();
        SLAvatarAppearance appearance = (circuit == null || (modules = circuit.getModules()) == null) ? null : modules.getAvatarAppearance();
        if (appearance != null) {
            appearance.ForceUpdateAppearance$app_debug(true);
        }
        notifyListeners(new OutfitChangeEvent.RebakeTriggered(false));
    }

    /* JADX INFO: compiled from: OutfitManager.kt */
    @Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\u0010\b\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\r\u001a\u00020\f2\u0006\u0010\u000e\u001a\u00020\u000fH\u0007R\u001d\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u001a\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\f0\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/inventory/OutfitManager$Companion;", "", "()V", "ATTACHMENT_POINTS", "", "", "", "getATTACHMENT_POINTS", "()Ljava/util/Map;", "instances", "Ljava/util/concurrent/ConcurrentHashMap;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/inventory/OutfitManager;", "getInstance", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final OutfitManager getInstance(final UserManager userManager) {
            Intrinsics.checkNotNullParameter(userManager, "userManager");
            UUID userID = userManager.getUserID();
            if (userID == null) {
                userID = UUID.randomUUID();
            }
            ConcurrentHashMap concurrentHashMap = OutfitManager.instances;
            final Function1<UUID, OutfitManager> function1 = new Function1<UUID, OutfitManager>() { // from class: com.lumiyaviewer.lumiya.inventory.OutfitManager$Companion$getInstance$1
                @Override // kotlin.jvm.functions.Function1
                public final OutfitManager invoke(UUID it) {
                    Intrinsics.checkNotNullParameter(it, "it");
                    return new OutfitManager(userManager, null);
                }
            };
            Object objComputeIfAbsent = concurrentHashMap.computeIfAbsent(userID, new Function() { // from class: com.lumiyaviewer.lumiya.inventory.OutfitManager$Companion$$ExternalSyntheticLambda0
                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return OutfitManager.Companion.getInstance$lambda$0(function1, obj);
                }
            });
            Intrinsics.checkNotNullExpressionValue(objComputeIfAbsent, "computeIfAbsent(...)");
            return (OutfitManager) objComputeIfAbsent;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final OutfitManager getInstance$lambda$0(Function1 tmp0, Object p0) {
            Intrinsics.checkNotNullParameter(tmp0, "$tmp0");
            return (OutfitManager) tmp0.invoke(p0);
        }

        public final Map<Integer, String> getATTACHMENT_POINTS() {
            return OutfitManager.ATTACHMENT_POINTS;
        }
    }
}
