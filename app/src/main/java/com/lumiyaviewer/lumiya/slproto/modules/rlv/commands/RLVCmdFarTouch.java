package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @fartouch parity. */
public class RLVCmdFarTouch extends RLVCmdGenericRestriction {
    public RLVCmdFarTouch() {
        super(RLVRestrictionType.fartouch, true);
    }
}
