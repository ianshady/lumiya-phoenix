package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @buy parity. */
public class RLVCmdBuy extends RLVCmdGenericRestriction {
    public RLVCmdBuy() {
        super(RLVRestrictionType.buy, false);
    }
}
