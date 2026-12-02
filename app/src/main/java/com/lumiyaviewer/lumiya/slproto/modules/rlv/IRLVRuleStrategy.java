package com.lumiyaviewer.lumiya.slproto.modules.rlv;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import kotlin.Metadata;

/* JADX INFO: compiled from: IRLVRuleStrategy.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\bf\u0018\u00002\u00020\u0001JH\u0010\u0002\u001a\u00020\u00032\"\u0010\u0004\u001a\u001e\u0012\u0004\u0012\u00020\u0006\u0012\u0014\u0012\u0012\u0012\u0004\u0012\u00020\b0\u0007j\b\u0012\u0004\u0012\u00020\b`\t0\u00052\u0006\u0010\n\u001a\u00020\u00062\b\u0010\u000b\u001a\u0004\u0018\u00010\b2\b\u0010\f\u001a\u0004\u0018\u00010\bH&¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/IRLVRuleStrategy;", "", "isAllowed", "", "restMap", "", "", "Ljava/util/HashSet;", "Ljava/util/UUID;", "Lkotlin/collections/HashSet;", TypedValues.AttributesType.S_TARGET, "sourceObject", "targetObject", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface IRLVRuleStrategy {
    boolean isAllowed(Map<String, ? extends HashSet<UUID>> restMap, String target, UUID sourceObject, UUID targetObject);
}
