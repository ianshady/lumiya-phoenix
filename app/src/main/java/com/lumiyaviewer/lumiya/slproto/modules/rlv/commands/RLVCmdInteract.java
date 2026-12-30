package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @interact parity. */
public class RLVCmdInteract extends RLVCmdGenericRestriction {
    public RLVCmdInteract() {
        super(RLVRestrictionType.interact, false);
    }
}
