package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;

/* BUILD 9.200: @addattach[:<point>]=n|y locks
 * adding attachments (all points, or one) --
 * the add-side pair of @remattach in Firestorm's
 * RlvBehaviourAddRemAttachHandler. */
public class RLVCmdAddAttach
        extends RLVCmdGenericRestriction {
    public RLVCmdAddAttach() {
        super(RLVRestrictionType.addattach, true);
    }
}
