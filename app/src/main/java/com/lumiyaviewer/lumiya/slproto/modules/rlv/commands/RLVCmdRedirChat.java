package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommand;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommands;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: RLVCmdRedirChat.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J2\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\b\u0010\r\u001a\u0004\u0018\u00010\fH\u0016¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/commands/RLVCmdRedirChat;", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVCommand;", "()V", "Handle", "", "controller", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVController;", "objectId", "Ljava/util/UUID;", "commands", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVCommands;", "option", "", "parameter", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class RLVCmdRedirChat implements RLVCommand {
    /* JADX WARN: Code duplicated, block: B:21:0x004a A[Catch: NumberFormatException -> 0x006f, TryCatch #0 {NumberFormatException -> 0x006f, blocks: (B:9:0x0023, B:10:0x002b, B:12:0x002f, B:21:0x004a, B:15:0x0038, B:24:0x0060, B:18:0x0041, B:22:0x0058), top: B:31:0x0023 }] */
    /* JADX WARN: Code duplicated, block: B:24:0x0060 A[Catch: NumberFormatException -> 0x006f, TRY_LEAVE, TryCatch #0 {NumberFormatException -> 0x006f, blocks: (B:9:0x0023, B:10:0x002b, B:12:0x002f, B:21:0x004a, B:15:0x0038, B:24:0x0060, B:18:0x0041, B:22:0x0058), top: B:31:0x0023 }] */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    @Override // com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommand
    public void Handle(RLVController controller, UUID objectId, RLVCommands commands, String option, String parameter) {
        Intrinsics.checkNotNullParameter(controller, "controller");
        Intrinsics.checkNotNullParameter(objectId, "objectId");
        Intrinsics.checkNotNullParameter(commands, "commands");
        Intrinsics.checkNotNullParameter(option, "option");
        String str2 = parameter;
        if (str2 == null) {
            str2 = "";
        }
        if (Intrinsics.areEqual(str2, "")) {
            return;
        }
        try {
            int parseInt = Integer.parseInt(str2);
            switch (option.hashCode()) {
                case 110:
                    if (option.equals("n")) {
                        controller.getRestrictions().addRestriction(RLVRestrictionType.redirchat, objectId, String.valueOf(parseInt));
                    }
                    break;
                case 121:
                    if (option.equals("y")) {
                        controller.getRestrictions().removeRestriction(RLVRestrictionType.redirchat, objectId, String.valueOf(parseInt));
                    }
                    break;
                case 96417:
                    if (option.equals("add")) {
                        controller.getRestrictions().addRestriction(RLVRestrictionType.redirchat, objectId, String.valueOf(parseInt));
                    }
                    break;
                case 112794:
                    if (option.equals("rem")) {
                        controller.getRestrictions().removeRestriction(RLVRestrictionType.redirchat, objectId, String.valueOf(parseInt));
                    }
                    break;
            }
        } catch (NumberFormatException e) {
            Debug.Warning(e);
        }
    }
}
