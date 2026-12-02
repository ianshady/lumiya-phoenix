package com.lumiyaviewer.lumiya.slproto.modules.rlv;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TargetSpecifiesRestrictionStrategy.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002JH\u0010\u0003\u001a\u00020\u00042\"\u0010\u0005\u001a\u001e\u0012\u0004\u0012\u00020\u0007\u0012\u0014\u0012\u0012\u0012\u0004\u0012\u00020\t0\bj\b\u0012\u0004\u0012\u00020\t`\n0\u00062\u0006\u0010\u000b\u001a\u00020\u00072\b\u0010\f\u001a\u0004\u0018\u00010\t2\b\u0010\r\u001a\u0004\u0018\u00010\tH\u0016¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/TargetSpecifiesRestrictionStrategy;", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/IRLVRuleStrategy;", "()V", "isAllowed", "", "restMap", "", "", "Ljava/util/HashSet;", "Ljava/util/UUID;", "Lkotlin/collections/HashSet;", TypedValues.AttributesType.S_TARGET, "sourceObject", "targetObject", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class TargetSpecifiesRestrictionStrategy implements IRLVRuleStrategy {
    @Override // com.lumiyaviewer.lumiya.slproto.modules.rlv.IRLVRuleStrategy
    public boolean isAllowed(Map<String, ? extends HashSet<UUID>> restMap, String target, UUID sourceObject, UUID targetObject) {
        Intrinsics.checkNotNullParameter(restMap, "restMap");
        Intrinsics.checkNotNullParameter(target, "target");
        if ((target.length() > 0) && restMap.containsKey(target)) {
            return false;
        }
        HashSet<UUID> hashSet = restMap.get("");
        if (hashSet != null) {
            return targetObject != null && hashSet.contains(targetObject);
        }
        return true;
    }
}
