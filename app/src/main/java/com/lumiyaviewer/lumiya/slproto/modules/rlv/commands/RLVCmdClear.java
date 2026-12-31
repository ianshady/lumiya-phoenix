package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import kotlin.text.KtTextDefaults;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommand;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommands;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;
import java.util.HashSet;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: RLVCmdClear.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J2\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\b\u0010\r\u001a\u0004\u0018\u00010\fH\u0016¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/commands/RLVCmdClear;", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVCommand;", "()V", "Handle", "", "controller", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVController;", "objectId", "Ljava/util/UUID;", "commands", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVCommands;", "option", "", "parameter", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class RLVCmdClear implements RLVCommand {
    @Override // com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommand
    public void Handle(RLVController controller, UUID objectId, RLVCommands commands, String option, String parameter) {
        Intrinsics.checkNotNullParameter(controller, "controller");
        Intrinsics.checkNotNullParameter(objectId, "objectId");
        Intrinsics.checkNotNullParameter(commands, "commands");
        Intrinsics.checkNotNullParameter(option, "option");
        /* BUILD 9.199: @clear, @clear:<behaviour>
         * and @clear=<behaviour> all clear only
         * that behaviour for this object; bare
         * @clear clears everything it set. Other
         * objects' restrictions are untouched. */
        String filter = option;
        if ((filter == null || filter.length() == 0)
                && parameter != null) {
            filter = parameter;
        }
        filter = filter == null ? ""
                : filter.trim().toLowerCase(
                        java.util.Locale.ROOT);
        HashSet hashSet = new HashSet();
        for (RLVRestrictionType rlvRestrictionType : RLVRestrictionType.values()) {
            if (Intrinsics.areEqual(filter, "")) {
                hashSet.add(rlvRestrictionType);
            } else if (KtTextDefaults.contains$default((CharSequence) rlvRestrictionType.toString(), (CharSequence) filter, false, 2, (Object) null)) {
                hashSet.add(rlvRestrictionType);
            }
        }
        controller.getRestrictions().removeRestrictions(objectId, hashSet);
        /* BUILD 9.202: @clear also drops this
         * object's modifiers/effects/folder locks. */
        if (Intrinsics.areEqual(filter, "")) {
            com.lumiyaviewer.lumiya.slproto.modules.rlv
                    .Rlv9202.clearIssuer(objectId);
        }
        controller.refreshRenderFlags9201();
    }
}
