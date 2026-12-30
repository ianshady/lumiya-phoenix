package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;
import java.util.UUID;

/* BUILD 9.201: @fly=n locks flying;
 * @fly=force starts flying. */
public class RLVCmdFly extends RLVCmdGenericRestriction {
    public RLVCmdFly() {
        super(RLVRestrictionType.fly, false);
    }
    @Override
    protected void HandleForce(RLVController c,
            UUID uuid, String str) {
        c.getModules().getAvatarControl()
                .StartAgentMotion(8);
    }
}
