package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.201: Firestorm @pay parity. */
public class RLVCmdPay extends RLVCmdGenericRestriction {
    public RLVCmdPay() {
        super(RLVRestrictionType.pay, false);
    }
}
