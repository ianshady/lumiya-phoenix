package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @showworldmap parity. */
public class RLVCmdShowWorldmap extends RLVCmdGenericRestriction {
    public RLVCmdShowWorldmap() {
        super(RLVRestrictionType.showworldmap, false);
    }
}
