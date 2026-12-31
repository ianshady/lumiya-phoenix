package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;
import java.util.Locale;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* BUILD 9.200: @remattach[:<point>]=n|y locks
 * removing attachments (all points, or one);
 * @remattach[:<point>]=force force-detaches
 * unlocked attachments at that point / all points
 * (Firestorm RlvForceRemAttachHandler). Locked
 * attachments are never force-detached. */
public class RLVCmdRemAttach
        extends RLVCmdGenericRestriction {
    public RLVCmdRemAttach() {
        super(RLVRestrictionType.remattach, true);
    }

    @Override
    protected void HandleForce(RLVController rlvController,
            UUID uuid, String str) {
        Intrinsics.checkNotNullParameter(
                rlvController, "rlvController");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        /* BUILD 9.202: @remattach:<shared folder>
         * =force, as @detach above. */
        if (str != null && str.length() > 0
                && rlvController.sharedFolder9202(str)
                        != null
                && !isPointName9202(str)) {
            rlvController.forceWearFolder9202(
                    rlvController.sharedFolder9202(str),
                    false, 3);
            return;
        }
        SLAvatarAppearance avatarAppearance =
                rlvController.getModules()
                        .getAvatarAppearance();
        for (int i = 0; i < 56; i++) {
            if (SLAttachmentPoint.attachmentPoints[i]
                    != null) {
                String lowerCase = SLAttachmentPoint
                        .attachmentPoints[i].getName()
                        .toLowerCase(Locale.ROOT);
                UUID attachmentUUID =
                        avatarAppearance
                                .getAttachmentUUID(i);
                if ((Intrinsics.areEqual(str, "")
                        || StringsKt.equals(
                                lowerCase, str, true))
                        && attachmentUUID != null
                        && rlvController
                                .canDetachItem(i,
                                        attachmentUUID)) {
                    avatarAppearance
                            .DetachItemFromPoint(i);
                }
            }
        }
    }

    private static boolean isPointName9202(String str) {
        for (int i = 1; i < 56; i++) {
            if (SLAttachmentPoint.attachmentPoints[i]
                    != null
                    && SLAttachmentPoint
                            .attachmentPoints[i].getName()
                            .equalsIgnoreCase(str)) {
                return true;
            }
        }
        return false;
    }
}
