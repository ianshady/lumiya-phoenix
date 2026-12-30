package com.lumiyaviewer.lumiya.slproto.modules.rlv;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.TuplesKt;
import kotlin.collections.MapsKt;

/* JADX INFO: compiled from: RLVRestrictionEvaluator.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002JT\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\u00052$\u0010\n\u001a \u0012\u0004\u0012\u00020\u000b\u0012\u0014\u0012\u0012\u0012\u0004\u0012\u00020\r0\fj\b\u0012\u0004\u0012\u00020\r`\u000e\u0018\u00010\u00042\b\u0010\u000f\u001a\u0004\u0018\u00010\u000b2\b\u0010\u0010\u001a\u0004\u0018\u00010\r2\b\u0010\u0011\u001a\u0004\u0018\u00010\rJ\u0012\u0010\u0012\u001a\u0004\u0018\u00010\u00062\b\u0010\t\u001a\u0004\u0018\u00010\u0005R\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVRestrictionEvaluator;", "", "()V", "strategies", "", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVRestrictionType$RLVRuleMatchType;", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/IRLVRuleStrategy;", "evaluate", "", "matchType", "restMap", "", "Ljava/util/HashSet;", "Ljava/util/UUID;", "Lkotlin/collections/HashSet;", TypedValues.AttributesType.S_TARGET, "sourceObject", "targetObject", "getStrategy", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class RLVRestrictionEvaluator {
    public static final RLVRestrictionEvaluator INSTANCE = new RLVRestrictionEvaluator();
    private static final Map<RLVRestrictionType.RLVRuleMatchType, IRLVRuleStrategy> strategies = MapsKt.mapOf(TuplesKt.to(RLVRestrictionType.RLVRuleMatchType.TargetSpecifiesAllowance, new TargetSpecifiesAllowanceStrategy()), TuplesKt.to(RLVRestrictionType.RLVRuleMatchType.TargetNoExceptions, new TargetNoExceptionsStrategy()), TuplesKt.to(RLVRestrictionType.RLVRuleMatchType.TargetSpecifiesException, new TargetSpecifiesExceptionStrategy()), TuplesKt.to(RLVRestrictionType.RLVRuleMatchType.TargetSpecifiesRestriction, new TargetSpecifiesRestrictionStrategy()), TuplesKt.to(RLVRestrictionType.RLVRuleMatchType.DetachSelfOrPoint, new DetachSelfOrPointStrategy()), TuplesKt.to(RLVRestrictionType.RLVRuleMatchType.AttachPointAllOrNamed, new AttachPointAllOrNamedStrategy()));

    private RLVRestrictionEvaluator() {
    }

    public final boolean evaluate(RLVRestrictionType.RLVRuleMatchType matchType, Map<String, ? extends HashSet<UUID>> restMap, String target, UUID sourceObject, UUID targetObject) {
        IRLVRuleStrategy strategy;
        if (matchType == null || (strategy = strategies.get(matchType)) == null) {
            return true;
        }
        Map<String, ? extends HashSet<UUID>> mapEmptyMap = restMap == null ? MapsKt.emptyMap() : restMap;
        String safeTarget = target == null ? "" : target;
        return strategy.isAllowed(mapEmptyMap, safeTarget, sourceObject, targetObject);
    }

    public final IRLVRuleStrategy getStrategy(RLVRestrictionType.RLVRuleMatchType matchType) {
        if (matchType == null) {
            return null;
        }
        return strategies.get(matchType);
    }
}
