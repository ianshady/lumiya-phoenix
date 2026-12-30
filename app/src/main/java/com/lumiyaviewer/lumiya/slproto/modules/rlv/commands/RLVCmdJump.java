package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @jump parity. */
public class RLVCmdJump extends RLVCmdGenericRestriction {
    public RLVCmdJump() {
        super(RLVRestrictionType.jump, false);
    }
}
