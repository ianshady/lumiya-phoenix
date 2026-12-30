package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @touchhud parity. */
public class RLVCmdTouchHud extends RLVCmdGenericRestriction {
    public RLVCmdTouchHud() {
        super(RLVRestrictionType.touchhud, true);
    }
}
