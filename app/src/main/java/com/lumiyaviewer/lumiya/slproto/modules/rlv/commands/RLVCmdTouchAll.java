package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @touchall parity. */
public class RLVCmdTouchAll extends RLVCmdGenericRestriction {
    public RLVCmdTouchAll() {
        super(RLVRestrictionType.touchall, false);
    }
}
