package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @sendchannelexcept parity. */
public class RLVCmdSendChannelExcept extends RLVCmdGenericRestriction {
    public RLVCmdSendChannelExcept() {
        super(RLVRestrictionType.sendchannelexcept, true);
    }
}
