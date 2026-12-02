package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.assets.SLWearableType;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: RLVCmdRemoveOutfit.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\"\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\nH\u0014¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/commands/RLVCmdRemoveOutfit;", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/commands/RLVCmdGenericRestriction;", "()V", "HandleForce", "", "rlvController", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVController;", "uuid", "Ljava/util/UUID;", "str", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class RLVCmdRemoveOutfit extends RLVCmdGenericRestriction {
    public RLVCmdRemoveOutfit() {
        super(RLVRestrictionType.remoutfit, true);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdGenericRestriction
    protected void HandleForce(RLVController rlvController, UUID uuid, String str) {
        Intrinsics.checkNotNullParameter(rlvController, "rlvController");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        SLAvatarAppearance avatarAppearance = rlvController.getModules().getAvatarAppearance();
        for (SLWearableType wearableType : SLWearableType.values()) {
            if (!wearableType.isBodyPart()) {
                String name = wearableType.getNameValue();
                if (Intrinsics.areEqual(str, "") || StringsKt.equals(name, str, true)) {
                    avatarAppearance.ForceTakeItemOff(wearableType);
                }
            }
        }
    }
}
