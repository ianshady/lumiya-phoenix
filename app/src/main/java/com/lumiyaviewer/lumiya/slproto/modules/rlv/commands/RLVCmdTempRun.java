package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @temprun parity. */
public class RLVCmdTempRun extends RLVCmdGenericRestriction {
    public RLVCmdTempRun() {
        super(RLVRestrictionType.temprun, false);
    }
}
