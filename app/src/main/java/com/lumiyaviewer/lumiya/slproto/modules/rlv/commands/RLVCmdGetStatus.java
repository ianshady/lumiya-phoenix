package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import kotlin.text.KtTextDefaults;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommand;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommands;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;
import java.util.Locale;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: RLVCmdGetStatus.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J2\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\b\u0010\r\u001a\u0004\u0018\u00010\fH\u0016¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/commands/RLVCmdGetStatus;", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVCommand;", "()V", "Handle", "", "controller", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVController;", "objectId", "Ljava/util/UUID;", "commands", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVCommands;", "option", "", "parameter", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class RLVCmdGetStatus implements RLVCommand {
    @Override // com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommand
    public void Handle(RLVController controller, UUID objectId, RLVCommands commands, String option, String parameter) {
        String part2;
        String substring3;
        RLVRestrictionType rlvRestrictionType;
        String str;
        Intrinsics.checkNotNullParameter(controller, "controller");
        Intrinsics.checkNotNullParameter(objectId, "objectId");
        Intrinsics.checkNotNullParameter(commands, "commands");
        Intrinsics.checkNotNullParameter(option, "option");
        try {
            int parseInt = Integer.parseInt(option);
            String str5 = parameter == null ? "" : parameter;
            int indexOf = KtTextDefaults.indexOf$default((CharSequence) str5, ';', 0, false, 6, (Object) null);
            if (indexOf >= 0) {
                String substring = str5.substring(indexOf + 1);
                Intrinsics.checkNotNullExpressionValue(substring, "substring(...)");
                String part = str5.substring(0, indexOf);
                Intrinsics.checkNotNullExpressionValue(part, "substring(...)");
                substring3 = substring;
                part2 = part;
            } else {
                String substring4 = str5;
                part2 = substring4;
                substring3 = "/";
            }
            String lowerCase = part2.toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            String str6 = "";
            for (RLVRestrictionType rlvRestrictionType2 : controller.getRestrictions().getRestrictionsByObject(objectId)) {
                if (Intrinsics.areEqual(lowerCase, "") || KtTextDefaults.indexOf$default((CharSequence) rlvRestrictionType2.toString(), lowerCase, 0, false, 6, (Object) null) >= 0) {
                    str6 = str6 + substring3 + rlvRestrictionType2;
                }
            }
            controller.sayOnChannel(parseInt, str6);
        } catch (NumberFormatException e) {
            Debug.Warning(e);
        }
    }
}
