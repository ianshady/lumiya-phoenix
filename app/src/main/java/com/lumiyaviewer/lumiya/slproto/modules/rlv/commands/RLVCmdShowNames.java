package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @shownames parity. */
public class RLVCmdShowNames extends RLVCmdGenericRestriction {
    public RLVCmdShowNames() {
        super(RLVRestrictionType.shownames, false);
    }
}
