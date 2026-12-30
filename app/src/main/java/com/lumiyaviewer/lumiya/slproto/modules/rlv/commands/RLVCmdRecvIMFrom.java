package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @recvimfrom parity. */
public class RLVCmdRecvIMFrom extends RLVCmdGenericRestriction {
    public RLVCmdRecvIMFrom() {
        super(RLVRestrictionType.recvimfrom, true);
    }
}
