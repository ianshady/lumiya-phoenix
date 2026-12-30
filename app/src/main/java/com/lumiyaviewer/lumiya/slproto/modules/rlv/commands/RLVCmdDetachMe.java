package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommand;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommands;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import java.util.UUID;

/* BUILD 9.201: @detachme=force detaches the
 * issuing attachment itself (Firestorm force). */
public class RLVCmdDetachMe implements RLVCommand {
    @Override
    public void Handle(RLVController controller,
            UUID objectId, RLVCommands commands,
            String option, String parameter) {
        if (!"force".equals(option)) {
            return;
        }
        SLAvatarAppearance appearance = controller
                .getModules().getAvatarAppearance();
        for (int i = 0; i < 56; i++) {
            UUID at = appearance.getAttachmentUUID(i);
            if (objectId.equals(at)) {
                appearance.DetachItemFromPoint(i);
                return;
            }
        }
    }
}
