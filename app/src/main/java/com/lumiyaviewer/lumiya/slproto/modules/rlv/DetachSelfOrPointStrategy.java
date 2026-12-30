package com.lumiyaviewer.lumiya.slproto.modules.rlv;

import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;

/* BUILD 9.199: Firestorm @detach semantics
 * (RlvBehaviourHandler<RLV_BHVR_DETACH> in
 * rlvhandler.cpp). @detach=n with no option locks
 * only the issuing attachment object itself;
 * @detach:<point>=n locks that attachment point.
 * The old shared TargetSpecifiesRestriction rule
 * treated the no-option entry ("") as a global
 * lock with the issuer as the sole exception, so
 * one collar locking itself locked every other
 * wearable and stayed detachable itself -- exactly
 * backwards. Here: a named point entry blocks
 * that point; the "" entry blocks only the
 * attachment whose UUID issued it. Clothing
 * layers keep the old rule: @remoutfit=n really
 * is global in Firestorm. */
public final class DetachSelfOrPointStrategy
        implements IRLVRuleStrategy {
    @Override
    public boolean isAllowed(
            Map<String, ? extends HashSet<UUID>> restMap,
            String target, UUID sourceObject,
            UUID targetObject) {
        Intrinsics.checkNotNullParameter(restMap, "restMap");
        Intrinsics.checkNotNullParameter(target, "target");
        if (target.length() > 0
                && restMap.containsKey(target)) {
            return false;
        }
        HashSet<UUID> selfLocks = restMap.get("");
        return selfLocks == null || targetObject == null
                || !selfLocks.contains(targetObject);
    }
}
