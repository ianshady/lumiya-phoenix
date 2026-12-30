package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @sendimto parity. */
public class RLVCmdSendIMTo extends RLVCmdGenericRestriction {
    public RLVCmdSendIMTo() {
        super(RLVRestrictionType.sendimto, true);
    }
}
