package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @recvemotefrom parity. */
public class RLVCmdRecvEmoteFrom extends RLVCmdGenericRestriction {
    public RLVCmdRecvEmoteFrom() {
        super(RLVRestrictionType.recvemotefrom, true);
    }
}
