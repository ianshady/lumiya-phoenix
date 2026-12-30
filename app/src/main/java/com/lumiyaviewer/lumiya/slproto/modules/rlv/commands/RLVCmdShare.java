package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @share parity. */
public class RLVCmdShare extends RLVCmdGenericRestriction {
    public RLVCmdShare() {
        super(RLVRestrictionType.share, true);
    }
}
