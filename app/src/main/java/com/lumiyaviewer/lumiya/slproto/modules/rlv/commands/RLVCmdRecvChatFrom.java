package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @recvchatfrom parity. */
public class RLVCmdRecvChatFrom extends RLVCmdGenericRestriction {
    public RLVCmdRecvChatFrom() {
        super(RLVRestrictionType.recvchatfrom, true);
    }
}
