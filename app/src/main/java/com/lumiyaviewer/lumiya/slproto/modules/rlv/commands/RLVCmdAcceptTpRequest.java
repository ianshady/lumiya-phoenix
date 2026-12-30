package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @accepttprequest parity. */
public class RLVCmdAcceptTpRequest extends RLVCmdGenericRestriction {
    public RLVCmdAcceptTpRequest() {
        super(RLVRestrictionType.accepttprequest, true);
    }
}
