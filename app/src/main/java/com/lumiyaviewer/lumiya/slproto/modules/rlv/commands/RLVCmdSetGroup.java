package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;
import java.util.UUID;

/* BUILD 9.201: @setgroup=n locks group change;
 * @setgroup:<group-uuid>=force activates it. */
public class RLVCmdSetGroup
        extends RLVCmdGenericRestriction {
    public RLVCmdSetGroup() {
        super(RLVRestrictionType.setgroup, true);
    }
    @Override
    protected void HandleForce(RLVController c,
            UUID uuid, String str) {
        try {
            UUID group = (str == null || str.length() == 0)
                    ? new UUID(0L, 0L)
                    : UUID.fromString(str.trim());
            com.lumiyaviewer.lumiya.slproto.modules.rlv
                    .Perf9199.forceGroup9201 = true;
            try {
                c.getModules().getGroupManager()
                        .ActivateGroup(group);
            } finally {
                com.lumiyaviewer.lumiya.slproto.modules
                        .rlv.Perf9199.forceGroup9201 = false;
            }
        } catch (Exception ignored) {
        }
    }
}
