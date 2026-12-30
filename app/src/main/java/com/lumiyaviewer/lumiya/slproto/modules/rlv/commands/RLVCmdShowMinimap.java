package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @showminimap parity. */
public class RLVCmdShowMinimap extends RLVCmdGenericRestriction {
    public RLVCmdShowMinimap() {
        super(RLVRestrictionType.showminimap, false);
    }
}
