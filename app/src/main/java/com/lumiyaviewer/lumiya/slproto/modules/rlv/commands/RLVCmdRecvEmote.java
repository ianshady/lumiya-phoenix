package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @recvemote parity. */
public class RLVCmdRecvEmote extends RLVCmdGenericRestriction {
    public RLVCmdRecvEmote() {
        super(RLVRestrictionType.recvemote, true);
    }
}
