package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommand;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommands;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import java.util.Locale;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: RLVCmdGetAttach.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\b\u0016\u0018\u0000 \u000e2\u00020\u0001:\u0001\u000eB\u0005¢\u0006\u0002\u0010\u0002J2\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\b\u0010\r\u001a\u0004\u0018\u00010\fH\u0016¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/commands/RLVCmdGetAttach;", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVCommand;", "()V", "Handle", "", "controller", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVController;", "objectId", "Ljava/util/UUID;", "commands", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVCommands;", "option", "", "parameter", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class RLVCmdGetAttach implements RLVCommand {
    private static final int NUM_ATTACHMENT_POINTS_LSL = 41;

    @Override // com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommand
    public void Handle(RLVController controller, UUID objectId, RLVCommands commands, String option, String parameter) {
        String lowerCase;
        Intrinsics.checkNotNullParameter(controller, "controller");
        Intrinsics.checkNotNullParameter(objectId, "objectId");
        Intrinsics.checkNotNullParameter(commands, "commands");
        Intrinsics.checkNotNullParameter(option, "option");
        try {
            int parseInt = Integer.parseInt(option);
            SLAvatarAppearance avatarAppearance = controller.getModules().getAvatarAppearance();
            String str3 = "";
            for (int i = 0; i < 41; i++) {
                if (SLAttachmentPoint.attachmentPoints[i] != null) {
                    SLAttachmentPoint sLAttachmentPoint = SLAttachmentPoint.attachmentPoints[i];
                    Intrinsics.checkNotNull(sLAttachmentPoint);
                    lowerCase = sLAttachmentPoint.getName().toLowerCase(Locale.ROOT);
                    Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                } else {
                    lowerCase = "nonexistent";
                }
                if (Intrinsics.areEqual(parameter, "") || StringsKt.equals(lowerCase, parameter, true)) {
                    str3 = (avatarAppearance.getAttachmentUUID(i) != null ? new StringBuilder().append(str3).append('1') : new StringBuilder().append(str3).append('0')).toString();
                }
            }
            controller.sayOnChannel(parseInt, str3);
        } catch (NumberFormatException e) {
            Debug.Warning(e);
        }
    }
}
