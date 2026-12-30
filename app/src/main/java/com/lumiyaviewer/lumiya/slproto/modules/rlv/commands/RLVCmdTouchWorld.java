package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @touchworld parity. */
public class RLVCmdTouchWorld extends RLVCmdGenericRestriction {
    public RLVCmdTouchWorld() {
        super(RLVRestrictionType.touchworld, true);
    }
}
