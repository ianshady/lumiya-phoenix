package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @tprequest parity. */
public class RLVCmdTpRequest extends RLVCmdGenericRestriction {
    public RLVCmdTpRequest() {
        super(RLVRestrictionType.tprequest, true);
    }
}
