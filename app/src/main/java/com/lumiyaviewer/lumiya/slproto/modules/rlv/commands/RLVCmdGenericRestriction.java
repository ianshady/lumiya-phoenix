package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommand;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommands;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictions;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: RLVCmdGenericRestriction.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J2\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0010H\u0016J\"\u0010\u0012\u001a\u00020\b2\u0006\u0010\u0013\u001a\u00020\n2\u0006\u0010\u0014\u001a\u00020\f2\b\u0010\u0015\u001a\u0004\u0018\u00010\u0010H\u0014R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/commands/RLVCmdGenericRestriction;", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVCommand;", "restrictionType", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVRestrictionType;", "canHaveExceptions", "", "(Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVRestrictionType;Z)V", "Handle", "", "controller", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVController;", "objectId", "Ljava/util/UUID;", "commands", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVCommands;", "option", "", "parameter", "HandleForce", "rlvController", "uuid", "str", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class RLVCmdGenericRestriction implements RLVCommand {
    private final boolean canHaveExceptions;
    private final RLVRestrictionType restrictionType;

    public RLVCmdGenericRestriction(RLVRestrictionType restrictionType, boolean canHaveExceptions) {
        Intrinsics.checkNotNullParameter(restrictionType, "restrictionType");
        this.restrictionType = restrictionType;
        this.canHaveExceptions = canHaveExceptions;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommand
    public void Handle(RLVController controller, UUID objectId, RLVCommands commands, String option, String parameter) {
        String str3;
        String str4;
        Intrinsics.checkNotNullParameter(controller, "controller");
        Intrinsics.checkNotNullParameter(objectId, "objectId");
        Intrinsics.checkNotNullParameter(commands, "commands");
        Intrinsics.checkNotNullParameter(option, "option");
        String str2 = parameter;
        if (str2 == null) {
            str2 = "";
        }
        if (this.restrictionType.getRuleMatchType() == RLVRestrictionType.RLVRuleMatchType.TargetSpecifiesAllowance) {
            str3 = "y";
            str4 = "n";
        } else {
            str3 = "n";
            str4 = "y";
        }
        if (Intrinsics.areEqual(option, str3) || Intrinsics.areEqual(option, "add")) {
            RLVRestrictions restrictions = controller.getRestrictions();
            RLVRestrictionType restrictionType = this.restrictionType;
            if (!this.canHaveExceptions) {
                str2 = "";
            }
            restrictions.addRestriction(restrictionType, objectId, str2);
            return;
        }
        if (!Intrinsics.areEqual(option, str4) && !Intrinsics.areEqual(option, "rem")) {
            if (Intrinsics.areEqual(option, "force")) {
                HandleForce(controller, objectId, str2);
            }
        } else {
            RLVRestrictions restrictions2 = controller.getRestrictions();
            RLVRestrictionType restrictionType2 = this.restrictionType;
            if (!this.canHaveExceptions) {
                str2 = "";
            }
            restrictions2.removeRestriction(restrictionType2, objectId, str2);
        }
    }

    protected void HandleForce(RLVController rlvController, UUID uuid, String str) {
        Intrinsics.checkNotNullParameter(rlvController, "rlvController");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Debug.Printf("RLV: force option not supported for restriction '%s'", this.restrictionType.toString());
    }
}
