package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;
import java.util.UUID;

/* BUILD 9.201: @sitground=n locks ground sit;
 * @sitground=force sits on the ground. */
public class RLVCmdSitGround
        extends RLVCmdGenericRestriction {
    public RLVCmdSitGround() {
        super(RLVRestrictionType.sitground, false);
    }
    @Override
    protected void HandleForce(RLVController c,
            UUID uuid, String str) {
        c.forceSitGround9201();
    }
}
