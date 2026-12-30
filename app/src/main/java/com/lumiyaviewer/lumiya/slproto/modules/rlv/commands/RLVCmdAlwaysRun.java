package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @alwaysrun parity. */
public class RLVCmdAlwaysRun extends RLVCmdGenericRestriction {
    public RLVCmdAlwaysRun() {
        super(RLVRestrictionType.alwaysrun, false);
    }
}
