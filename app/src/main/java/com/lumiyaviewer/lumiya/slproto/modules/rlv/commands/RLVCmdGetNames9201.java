package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearableType;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommand;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommands;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import java.util.Locale;
import java.util.UUID;

/* BUILD 9.201 reply commands:
 * getattachnames / getaddattachnames /
 * getremattachnames (attachment point names),
 * getoutfitnames / getaddoutfitnames /
 * getremoutfitnames (clothing layer names),
 * getstatusall, getcommand, getgroup, getsitid.
 * Names are comma-joined, Firestorm style. */
public class RLVCmdGetNames9201 implements RLVCommand {
    @Override
    public void Handle(RLVController controller,
            UUID objectId, RLVCommands commands,
            String option, String parameter) {
        try {
            int channel = Integer.parseInt(option);
            String reply = "";
            SLAvatarAppearance appearance = controller
                    .getModules().getAvatarAppearance();
            switch (commands) {
                case getattachnames:
                case getaddattachnames:
                case getremattachnames:
                    for (int i = 0; i < 41; i++) {
                        if (SLAttachmentPoint
                                .attachmentPoints[i] == null) {
                            continue;
                        }
                        boolean worn = appearance
                                .getAttachmentUUID(i) != null;
                        boolean include;
                        if (commands
                                == RLVCommands.getattachnames) {
                            include = worn;
                        } else if (commands
                                == RLVCommands
                                        .getaddattachnames) {
                            include = controller
                                    .canAttachItem(i);
                        } else {
                            include = worn && controller
                                    .canDetachItem(i,
                                            appearance
                                            .getAttachmentUUID(i));
                        }
                        if (include) {
                            if (reply.length() > 0) {
                                reply += ",";
                            }
                            reply += SLAttachmentPoint
                                    .attachmentPoints[i]
                                    .getName().toLowerCase(
                                            Locale.ROOT);
                        }
                    }
                    break;
                case getoutfitnames:
                case getaddoutfitnames:
                case getremoutfitnames:
                    for (SLWearableType type
                            : SLWearableType.values()) {
                        if (type.isBodyPart()) {
                            continue;
                        }
                        boolean worn = appearance
                                .isWearing9201(type);
                        boolean include;
                        if (commands
                                == RLVCommands.getoutfitnames) {
                            include = worn;
                        } else if (commands
                                == RLVCommands
                                        .getaddoutfitnames) {
                            include = controller
                                    .canWearItem(type);
                        } else {
                            include = worn && controller
                                    .canTakeItemOff(type);
                        }
                        if (include) {
                            if (reply.length() > 0) {
                                reply += ",";
                            }
                            reply += type.getNameValue()
                                    .toLowerCase(Locale.ROOT);
                        }
                    }
                    break;
                case getstatusall: {
                    String filter = parameter == null ? ""
                            : parameter;
                    String sep = "/";
                    int semi = filter.indexOf(';');
                    if (semi >= 0) {
                        sep = filter.substring(semi + 1);
                        filter = filter.substring(0, semi);
                    }
                    for (com.lumiyaviewer.lumiya.slproto
                            .modules.rlv.RLVRestrictionType t
                            : controller.getRestrictions()
                                    .allRestrictionTypes9201()) {
                        if (filter.length() == 0 || t.toString()
                                .contains(filter.toLowerCase(
                                        Locale.ROOT))) {
                            reply += sep + t;
                        }
                    }
                    break;
                }
                case getcommand: {
                    String filter = parameter == null ? ""
                            : parameter.toLowerCase(
                                    Locale.ROOT);
                    int semi = filter.indexOf(';');
                    if (semi >= 0) {
                        filter = filter.substring(0, semi);
                    }
                    for (RLVCommands c : RLVCommands.values()) {
                        if (filter.length() == 0 || c.toString()
                                .contains(filter)) {
                            if (reply.length() > 0) {
                                reply += ",";
                            }
                            reply += c;
                        }
                    }
                    break;
                }
                case getgroup: {
                    UUID group = controller.getModules()
                            .getGroupManager()
                            .getActiveGroupID();
                    reply = group == null
                            ? "00000000-0000-0000-0000-000000000000"
                            : group.toString();
                    break;
                }
                case getsitid:
                    reply = controller.sittingObjectUUID9201();
                    break;
                default:
                    break;
            }
            controller.sayOnChannel(channel, reply);
        } catch (NumberFormatException e) {
            Debug.Warning(e);
        }
    }
}
