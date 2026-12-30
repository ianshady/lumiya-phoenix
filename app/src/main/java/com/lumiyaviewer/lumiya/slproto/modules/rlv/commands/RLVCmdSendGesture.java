package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @sendgesture parity. */
public class RLVCmdSendGesture extends RLVCmdGenericRestriction {
    public RLVCmdSendGesture() {
        super(RLVRestrictionType.sendgesture, false);
    }
}
