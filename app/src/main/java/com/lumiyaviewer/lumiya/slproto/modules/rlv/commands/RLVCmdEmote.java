package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @emote parity. */
public class RLVCmdEmote extends RLVCmdGenericRestriction {
    public RLVCmdEmote() {
        super(RLVRestrictionType.emote, false);
    }
}
