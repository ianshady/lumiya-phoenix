package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @touchattach parity. */
public class RLVCmdTouchAttach extends RLVCmdGenericRestriction {
    public RLVCmdTouchAttach() {
        super(RLVRestrictionType.touchattach, true);
    }
}
