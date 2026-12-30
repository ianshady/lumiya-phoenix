package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;
import java.util.UUID;

/* BUILD 9.201: @notify:<channel>[;<filter>]=add|rem
 * (also n|y). Stored as a restriction target so
 * @clear and toggle-off clear it like the rest;
 * the controller reports later restriction
 * changes on that channel. */
public class RLVCmdNotify
        extends RLVCmdGenericRestriction {
    public RLVCmdNotify() {
        super(RLVRestrictionType.notify, true);
    }
}
