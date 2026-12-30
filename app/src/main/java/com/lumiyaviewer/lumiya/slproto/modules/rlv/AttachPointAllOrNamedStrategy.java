package com.lumiyaviewer.lumiya.slproto.modules.rlv;

import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;

/* BUILD 9.200: Firestorm @remattach / @addattach
 * semantics (RlvBehaviourAddRemAttachHandler in
 * rlvhandler.cpp). No option locks EVERY attachment
 * point (remove-lock for remattach, add-lock for
 * addattach) -- including the issuing item itself;
 * a named option locks only that point. Phoenix
 * had neither command, so "lock all attachments"
 * did nothing. This is deliberately NOT the
 * @detach rule: @detach=n locks only the issuer
 * (9.199, DetachSelfOrPointStrategy, unchanged),
 * while @remattach=n locks all. Here the ""
 * entry blocks every target; a named entry blocks
 * that point. */
public final class AttachPointAllOrNamedStrategy
        implements IRLVRuleStrategy {
    @Override
    public boolean isAllowed(
            Map<String, ? extends HashSet<UUID>> restMap,
            String target, UUID sourceObject,
            UUID targetObject) {
        Intrinsics.checkNotNullParameter(restMap, "restMap");
        Intrinsics.checkNotNullParameter(target, "target");
        if (restMap.containsKey("")) {
            return false;
        }
        return target.length() == 0
                || !restMap.containsKey(target);
    }
}
