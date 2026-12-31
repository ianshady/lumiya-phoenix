package com.lumiyaviewer.lumiya.slproto.modules.rlv;

import com.lumiyaviewer.lumiya.Debug;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: RLVRestrictions.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010!\n\u0000\n\u0002\u0010#\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001:\u0001\u0018B\u0005¢\u0006\u0002\u0010\u0002J \u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\u00052\u0006\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\rJ\u0016\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00050\u000f2\b\u0010\n\u001a\u0004\u0018\u00010\u000bJ\u0016\u0010\u0010\u001a\n\u0012\u0004\u0012\u00020\r\u0018\u00010\u00112\u0006\u0010\t\u001a\u00020\u0005J$\u0010\u0012\u001a\u00020\u00132\b\u0010\t\u001a\u0004\u0018\u00010\u00052\b\u0010\f\u001a\u0004\u0018\u00010\r2\b\u0010\n\u001a\u0004\u0018\u00010\u000bJ.\u0010\u0012\u001a\u00020\u00132\b\u0010\t\u001a\u0004\u0018\u00010\u00052\b\u0010\f\u001a\u0004\u0018\u00010\r2\b\u0010\n\u001a\u0004\u0018\u00010\u000b2\b\u0010\u0014\u001a\u0004\u0018\u00010\u000bJ \u0010\u0015\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\u00052\u0006\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\rJ\u001c\u0010\u0016\u001a\u00020\b2\u0006\u0010\n\u001a\u00020\u000b2\f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\u00050\u0011R\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVRestrictions;", "", "()V", "restrictions", "", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVRestrictionType;", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVRestrictions$RLVRestrictionList;", "addRestriction", "", "rlvRestrictionType", "uuid", "Ljava/util/UUID;", "str", "", "getRestrictionsByObject", "", "getTargetsForRestriction", "", "isAllowed", "", "uuid2", "removeRestriction", "removeRestrictions", "set", "RLVRestrictionList", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class RLVRestrictions {
    private final Map<RLVRestrictionType, RLVRestrictionList> restrictions = new EnumMap(RLVRestrictionType.class);

    /* JADX INFO: compiled from: RLVRestrictions.kt */
    @Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010#\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0002\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0016\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\u00072\u0006\u0010\f\u001a\u00020\u0005J\f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00050\u000eJ\u0010\u0010\u000f\u001a\u00020\u00102\b\u0010\u000b\u001a\u0004\u0018\u00010\u0007J.\u0010\u0011\u001a\u00020\u00102\b\u0010\u0012\u001a\u0004\u0018\u00010\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u00052\b\u0010\u0015\u001a\u0004\u0018\u00010\u00072\b\u0010\u0016\u001a\u0004\u0018\u00010\u0007J\u0006\u0010\u0017\u001a\u00020\u0010J\u000e\u0010\u0018\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\u0007J\u0016\u0010\u0019\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\u00072\u0006\u0010\f\u001a\u00020\u0005R*\u0010\u0003\u001a\u001e\u0012\u0004\u0012\u00020\u0005\u0012\u0014\u0012\u0012\u0012\u0004\u0012\u00020\u00070\u0006j\b\u0012\u0004\u0012\u00020\u0007`\b0\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVRestrictions$RLVRestrictionList;", "", "()V", "restMap", "", "", "Ljava/util/HashSet;", "Ljava/util/UUID;", "Lkotlin/collections/HashSet;", "addRestriction", "", "uuid", "str", "getTargets", "", "hasRestrictionsByObject", "", "isAllowed", "matchType", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVRestrictionType$RLVRuleMatchType;", "option", "objectID", "sourceID", "isEmpty", "removeAllForObject", "removeRestriction", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class RLVRestrictionList {
        private final Map<String, HashSet<UUID>> restMap = new HashMap();

        public final void addRestriction(UUID uuid, String str) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(str, "str");
            HashSet<UUID> hashSet = this.restMap.get(str);
            if (hashSet == null) {
                hashSet = new HashSet<>();
                this.restMap.put(str, hashSet);
            }
            hashSet.add(uuid);
        }

        public final Set<String> getTargets() {
            return this.restMap.keySet();
        }

        /* BUILD 9.202: issuers for one target
         * (@permissive strict-exception check). */
        public final Set<UUID> issuersFor9202(
                String target) {
            HashSet<UUID> set = this.restMap.get(target);
            return set == null
                    ? java.util.Collections.emptySet()
                    : new HashSet<>(set);
        }

        public final boolean hasRestrictionsByObject(UUID uuid) {
            if (uuid == null) {
                return true ^ this.restMap.isEmpty();
            }
            Iterator<Map.Entry<String, HashSet<UUID>>> it = this.restMap.entrySet().iterator();
            while (it.hasNext()) {
                if (it.next().getValue().contains(uuid)) {
                    return true;
                }
            }
            return false;
        }

        public final boolean isAllowed(RLVRestrictionType.RLVRuleMatchType matchType, String option, UUID objectID, UUID sourceID) {
            return RLVRestrictionEvaluator.INSTANCE.evaluate(matchType, this.restMap, option, sourceID, objectID);
        }

        public final boolean isEmpty() {
            return this.restMap.isEmpty();
        }

        public final void removeAllForObject(UUID uuid) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            HashSet<String> toRemove = new HashSet();
            for (Map.Entry<String, HashSet<UUID>> entry : this.restMap.entrySet()) {
                entry.getValue().remove(uuid);
                if (entry.getValue().isEmpty()) {
                    toRemove.add(entry.getKey());
                }
            }
            for (String key : toRemove) {
                this.restMap.remove(key);
            }
        }

        public final void removeRestriction(UUID uuid, String str) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(str, "str");
            HashSet<UUID> hashSet = this.restMap.get(str);
            if (hashSet != null) {
                hashSet.remove(uuid);
                if (hashSet.isEmpty()) {
                    this.restMap.remove(str);
                }
            }
        }
    }

    public final synchronized void addRestriction(RLVRestrictionType rlvRestrictionType, UUID uuid, String str) {
        Intrinsics.checkNotNullParameter(rlvRestrictionType, "rlvRestrictionType");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        String target = str == null ? "" : str;
        Debug.Printf("RLV: adding restriction '%s' for object %s, target '%s'", rlvRestrictionType.toString(), uuid, target);
        RLVRestrictionList rlvRestrictionList = this.restrictions.get(rlvRestrictionType);
        if (rlvRestrictionList == null) {
            rlvRestrictionList = new RLVRestrictionList();
            this.restrictions.put(rlvRestrictionType, rlvRestrictionList);
        }
        String lowerCase = target.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        rlvRestrictionList.addRestriction(uuid, lowerCase);
    }

    /* BUILD 9.199: toggling RLV off clears every
     * restriction (Firestorm needs a restart to
     * toggle, and restrictions do not survive it;
     * live toggle here matches that outcome). */
    public final synchronized int clearAll9199() {
        int cleared = restrictionCount9199();
        this.restrictions.clear();
        return cleared;
    }

    public final synchronized int restrictionCount9199() {
        int count = 0;
        for (RLVRestrictionList list
                : this.restrictions.values()) {
            count += list.getTargets().size();
        }
        return count;
    }

    /* BUILD 9.201: every behaviour currently
     * restricted by anyone (@getstatusall). */
    public final synchronized List<RLVRestrictionType>
            allRestrictionTypes9201() {
        List<RLVRestrictionType> out = new LinkedList<>();
        for (Map.Entry<RLVRestrictionType,
                RLVRestrictionList> e
                : this.restrictions.entrySet()) {
            if (!e.getValue().isEmpty()) {
                out.add(e.getKey());
            }
        }
        return out;
    }

    public final synchronized List<RLVRestrictionType> getRestrictionsByObject(UUID uuid) {
        LinkedList linkedList;
        linkedList = new LinkedList();
        for (Map.Entry<RLVRestrictionType, RLVRestrictionList> entry : this.restrictions.entrySet()) {
            if (entry.getValue().hasRestrictionsByObject(uuid)) {
                linkedList.add(entry.getKey());
            }
        }
        return linkedList;
    }

    public final synchronized Set<String> getTargetsForRestriction(RLVRestrictionType rlvRestrictionType) {
        Intrinsics.checkNotNullParameter(rlvRestrictionType, "rlvRestrictionType");
        RLVRestrictionList rlvRestrictionList = this.restrictions.get(rlvRestrictionType);
        if (rlvRestrictionList == null) {
            return null;
        }
        return rlvRestrictionList.getTargets();
    }

    /* BUILD 9.202 @permissive. */
    public final synchronized Set<UUID> issuersFor9202(
            RLVRestrictionType type, String target) {
        RLVRestrictionList list =
                this.restrictions.get(type);
        if (list == null) {
            return java.util.Collections.emptySet();
        }
        String t = target == null ? "" : target
                .toLowerCase(Locale.ROOT);
        return list.issuersFor9202(t);
    }

    public final synchronized boolean isAllowed(RLVRestrictionType rlvRestrictionType, String str, UUID uuid) {
        return isAllowed(rlvRestrictionType, str, uuid, null);
    }

    public final synchronized boolean isAllowed(RLVRestrictionType rlvRestrictionType, String str, UUID uuid, UUID uuid2) {
        if (rlvRestrictionType == null) {
            return true;
        }
        String target = str == null ? "" : str;
        RLVRestrictionList rlvRestrictionList = this.restrictions.get(rlvRestrictionType);
        if (rlvRestrictionList != null) {
            RLVRestrictionType.RLVRuleMatchType ruleMatchType = rlvRestrictionType.getRuleMatchType();
            String lowerCase = target.toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            return rlvRestrictionList.isAllowed(ruleMatchType, lowerCase, uuid, uuid2);
        }
        RLVRestrictionEvaluator rLVRestrictionEvaluator = RLVRestrictionEvaluator.INSTANCE;
        RLVRestrictionType.RLVRuleMatchType ruleMatchType2 = rlvRestrictionType.getRuleMatchType();
        String lowerCase2 = target.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
        return rLVRestrictionEvaluator.evaluate(ruleMatchType2, null, lowerCase2, uuid, uuid2);
    }

    public final synchronized void removeRestriction(RLVRestrictionType rlvRestrictionType, UUID uuid, String str) {
        Intrinsics.checkNotNullParameter(rlvRestrictionType, "rlvRestrictionType");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        String target = str == null ? "" : str;
        Debug.Printf("RLV: removing restriction '%s' for object %s, target '%s'", rlvRestrictionType.toString(), uuid, target);
        RLVRestrictionList rlvRestrictionList = this.restrictions.get(rlvRestrictionType);
        if (rlvRestrictionList != null) {
            String lowerCase = target.toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            rlvRestrictionList.removeRestriction(uuid, lowerCase);
            if (rlvRestrictionList.isEmpty()) {
                this.restrictions.remove(rlvRestrictionType);
            }
        }
    }

    public final synchronized void removeRestrictions(UUID uuid, Set<RLVRestrictionType> set) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(set, "set");
        Debug.Printf("RLV: removing %d restrictions for object %s", Integer.valueOf(set.size()), uuid);
        for (RLVRestrictionType rlvRestrictionType : set) {
            RLVRestrictionList rlvRestrictionList = this.restrictions.get(rlvRestrictionType);
            if (rlvRestrictionList != null) {
                rlvRestrictionList.removeAllForObject(uuid);
                if (rlvRestrictionList.isEmpty()) {
                    this.restrictions.remove(rlvRestrictionType);
                } else {
                    continue;
                }
            }
        }
    }
}
