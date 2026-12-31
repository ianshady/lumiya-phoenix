package com.lumiyaviewer.lumiya.slproto.modules.rlv.commands;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearableType;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommand;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVCommands;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVRestrictionType;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.Rlv9202;
import java.util.Locale;
import java.util.UUID;

/* BUILD 9.202: remaining Firestorm RLV parity
 * handler. One class, dispatched by command
 * name (the registry instantiates by class).
 * option = param (n/y/add/rem/force/channel),
 * parameter = :option target, matching the
 * 9.199 parse seam. */
public class RLVCmd9202 implements RLVCommand {

    private static boolean isAdd(String param) {
        return "n".equals(param) || "add".equals(param);
    }

    private static boolean isRem(String param) {
        return "y".equals(param) || "rem".equals(param);
    }

    private void generic(RLVController c, UUID id,
            RLVRestrictionType type, String param,
            String target) {
        if (isAdd(param)) {
            c.getRestrictions().addRestriction(type, id,
                    target == null ? "" : target);
        } else if (isRem(param)) {
            c.getRestrictions().removeRestriction(type,
                    id, target == null ? "" : target);
        }
    }

    private static Float parseFloat(String s) {
        try {
            return Float.valueOf(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private static float[] parseVec(String s) {
        if (s == null) {
            return null;
        }
        String[] parts = s.trim().split(";");
        if (parts.length < 3) {
            parts = s.trim().split(",");
        }
        if (parts.length < 3) {
            /* "<x y z>" form */
            String t = s.trim().replace("<", "")
                    .replace(">", "");
            parts = t.split("\\s+");
        }
        if (parts.length < 3) {
            return null;
        }
        try {
            return new float[]{
                    Float.parseFloat(parts[0].trim()),
                    Float.parseFloat(parts[1].trim()),
                    Float.parseFloat(parts[2].trim())};
        } catch (Exception e) {
            return null;
        }
    }

    private void reply(RLVController c, String param,
            String text) {
        try {
            int channel = Integer.parseInt(param.trim());
            if (channel != 0) {
                c.sayOnChannel(channel,
                        text == null ? "" : text);
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    public void Handle(RLVController controller,
            UUID objectId, RLVCommands commands,
            String option, String parameter) {
        String param = option == null ? "" : option;
        String target = parameter == null ? ""
                : parameter;
        String name = commands.name();
        try {
            handle(controller, objectId, name, param,
                    target);
        } catch (Exception e) {
            Debug.Warning(e);
        }
        controller.refreshRenderFlags9201();
    }

    private void handle(RLVController c, UUID id,
            String name, String param, String target) {
        /* ---- shared / unshared wear locks ---- */
        if (name.equals("sharedwear")
                || name.equals("sharedunwear")
                || name.equals("unsharedwear")
                || name.equals("unsharedunwear")) {
            int kind = name.endsWith("unwear") ? 2 : 1;
            RLVRestrictionType type =
                    RLVRestrictionType.valueOf(name);
            generic(c, id, type, param, "");
            if (name.startsWith("shared")) {
                if (isAdd(param)) {
                    Rlv9202.addFolderLock(id, kind, false,
                            true, "shared:");
                } else if (isRem(param)) {
                    Rlv9202.removeFolderLock(id, kind,
                            false, true, "shared:");
                }
            } else {
                if (isAdd(param)) {
                    Rlv9202.addFolderLock(id, kind, false,
                            true, "root");
                    Rlv9202.addFolderLock(id, kind, true,
                            true, "shared:");
                } else if (isRem(param)) {
                    Rlv9202.removeFolderLock(id, kind,
                            false, true, "root");
                    Rlv9202.removeFolderLock(id, kind,
                            true, true, "shared:");
                }
            }
            return;
        }

        /* ---- attachthis / detachthis locks ---- */
        if (name.equals("attachthis")
                || name.equals("attachallthis")
                || name.equals("detachthis")
                || name.equals("detachallthis")) {
            boolean subtree = name.contains("all");
            int kind = name.startsWith("attach") ? 1 : 2;
            if ("force".equals(param)) {
                SLInventoryEntry folder = target.length()
                        > 0
                        ? c.sharedFolder9202(target)
                        : c.issuerFolder9202(id);
                c.forceWearFolder9202(folder, subtree,
                        kind == 1 ? 1 : 3);
                return;
            }
            RLVRestrictionType type = kind == 1
                    ? RLVRestrictionType.attachthis
                    : RLVRestrictionType.detachthis;
            generic(c, id, type, param, target);
            String source = folderLockSource(c, id,
                    target);
            if (source != null) {
                if (isAdd(param)) {
                    Rlv9202.addFolderLock(id, kind, false,
                            subtree, source);
                } else if (isRem(param)) {
                    Rlv9202.removeFolderLock(id, kind,
                            false, subtree, source);
                }
            }
            return;
        }
        if (name.equals("attachthis_except")
                || name.equals("attachallthis_except")
                || name.equals("detachthis_except")
                || name.equals("detachallthis_except")) {
            boolean subtree = name.contains("all");
            int kind = name.startsWith("attach") ? 1 : 2;
            RLVRestrictionType type = kind == 1
                    ? RLVRestrictionType.attachthisexcept
                    : RLVRestrictionType.detachthisexcept;
            generic(c, id, type, param, target);
            String source = "shared:"
                    + Rlv9202.normPath(target);
            if (isAdd(param)) {
                Rlv9202.addFolderLock(id, kind, true,
                        subtree, source);
            } else if (isRem(param)) {
                Rlv9202.removeFolderLock(id, kind, true,
                        subtree, source);
            }
            return;
        }

        /* ---- folder force-wear ---- */
        if (isForceWear(name)) {
            if (!"force".equals(param)) {
                /* addoutfit also carries the layer
                 * restriction (pre-9.202 behaviour). */
                if (name.equals("addoutfit")) {
                    generic(c, id,
                            RLVRestrictionType.addoutfit,
                            param, target);
                }
                return;
            }
            boolean subtree = name.contains("all");
            boolean over = name.contains("over")
                    && !name.contains("overorreplace");
            boolean contextObject = name.contains("this");
            SLInventoryEntry folder = contextObject
                    ? (target.length() > 0
                            ? c.sharedFolder9202(target)
                            : c.issuerFolder9202(id))
                    : c.sharedFolder9202(target);
            c.forceWearFolder9202(folder, subtree,
                    over ? 2 : 1);
            return;
        }
        if (name.equals("detachall")) {
            if ("force".equals(param)) {
                c.forceWearFolder9202(
                        c.sharedFolder9202(target), true,
                        3);
            }
            return;
        }

        /* ---- replies ---- */
        if (name.equals("findfolder")
                || name.equals("findfolders")) {
            reply(c, param, c.findFolders9202(target,
                    name.equals("findfolders")));
            return;
        }
        if (name.equals("getpath")
                || name.equals("getpathnew")) {
            reply(c, param, c.getPath9202(id, target,
                    name.equals("getpathnew")));
            return;
        }
        if (name.equals("getinv")) {
            reply(c, param, c.getInv9202(target));
            return;
        }
        if (name.equals("getinvworn")) {
            reply(c, param, c.getInvWorn9202(target));
            return;
        }
        if (name.equals("getheightoffset")) {
            reply(c, param, c.heightOffsetReply9202());
            return;
        }
        if (name.startsWith("getcam_")) {
            reply(c, param, camReply(c, name));
            return;
        }

        /* ---- camera ---- */
        if (name.equals("setcam")
                || name.equals("setcam_mouselook")
                || name.equals("setcam_unlock")
                || name.equals("camunlock")) {
            RLVRestrictionType type = name.equals("setcam")
                    ? RLVRestrictionType.setcam
                    : name.equals("setcam_mouselook")
                            ? RLVRestrictionType
                                    .setcam_mouselook
                            : RLVRestrictionType
                                    .setcam_unlock;
            generic(c, id, type, param, "");
            if (type == RLVRestrictionType.setcam_unlock
                    && isAdd(param)) {
                /* Firestorm: unlock = camera may be
                 * moved freely / focus released. In
                 * Phoenix that is ending manual
                 * camming back to follow. */
                try {
                    c.getModules().getAvatarControl()
                            .stopCamming();
                    c.getModules().getAvatarControl()
                            .setCameraManualControl(false);
                } catch (Exception ignored) {
                }
            }
            return;
        }
        if (isCamModifier(name)) {
            camModifier(c, id, name, param, target);
            return;
        }
        if (name.equals("setcam_fov")) {
            if ("force".equals(param)) {
                Float fov = target.length() == 0
                        ? Float.valueOf(60.0f)
                        : parseFloat(target);
                if (fov != null) {
                    Rlv9202.fovForce9202 = fov;
                }
            }
            return;
        }
        if (name.equals("setcam_mode")) {
            if ("force".equals(param)) {
                String mode = target.trim()
                        .toLowerCase(Locale.ROOT);
                try {
                    if (mode.equals("thirdperson")
                            || mode.equals("reset")
                            || mode.length() == 0) {
                        c.getModules().getAvatarControl()
                                .stopCamming();
                        c.getModules().getAvatarControl()
                                .setCameraManualControl(
                                        false);
                        Rlv9202.camFocus9202 = null;
                    } else if (mode.equals("mouselook")) {
                        /* No mouselook mode in Phoenix;
                         * closest real state is manual
                         * camera at the avatar. */
                        c.getModules().getAvatarControl()
                                .startCameraManualControl(
                                        0, 0, 0, 0);
                    }
                } catch (Exception ignored) {
                }
            }
            return;
        }
        if (name.equals("setcam_focus")) {
            if ("force".equals(param)) {
                camFocus(c, id, target);
            }
            return;
        }
        if (name.equals("camzoommin")
                || name.equals("camzoommax")) {
            /* Deprecated synonym of setcam_fovmin/max
             * with a multiplier option. */
            Float mult = target.length() == 0
                    ? Float.valueOf(1.0f)
                    : parseFloat(target);
            if (mult == null || mult == 0) {
                return;
            }
            String key = name.equals("camzoommin")
                    ? "setcam_fovmin" : "setcam_fovmax";
            if (isAdd(param)) {
                Rlv9202.setModifier(key, id,
                        60.0f / mult);
                generic(c, id,
                        RLVRestrictionType.valueOf(key),
                        param, target);
            } else if (isRem(param)) {
                Rlv9202.removeModifier(key, id);
                generic(c, id,
                        RLVRestrictionType.valueOf(key),
                        param, target);
            }
            return;
        }

        /* ---- sphere / overlay ---- */
        if (name.equals("setsphere")
                || name.startsWith("setsphere_")) {
            sphere(c, id, name, param, target);
            return;
        }
        if (name.equals("setoverlay")
                || name.startsWith("setoverlay_")) {
            overlay(c, id, name, param, target);
            return;
        }

        /* ---- vision / environment / misc ---- */
        if (name.equals("showself")
                || name.equals("showselfhead")
                || name.equals("showloc")
                || name.equals("shownearby")
                || name.equals("setenv")
                || name.equals("setdebug")
                || name.equals("allowidle")
                || name.equals("acceptpermission")
                || name.equals("permissive")
                || name.equals("standtp")
                || name.equals("chatwhisper")
                || name.equals("chatshout")) {
            generic(c, id,
                    RLVRestrictionType.valueOf(name),
                    param, "");
            if (name.equals("standtp") && isRem(param)) {
                Rlv9202.standTpSource9202 = null;
            }
            return;
        }
        if (name.equals("shownametags")) {
            generic(c, id,
                    RLVRestrictionType.shownametags,
                    param, target);
            if (isRem(param)) {
                Rlv9202.removeModifier("shownametags",
                        id);
            } else if (isAdd(param)
                    && target.length() > 0) {
                Float dist = parseFloat(target);
                if (dist != null) {
                    Rlv9202.setModifier("shownametags",
                            id, dist);
                }
            }
            return;
        }
        if (name.equals("adjustheight")) {
            if ("force".equals(param)) {
                c.adjustHeight9202(target);
            }
            return;
        }
    }

    private boolean isForceWear(String name) {
        return name.startsWith("attach")
                || name.startsWith("addoutfit");
    }

    private String folderLockSource(RLVController c,
            UUID id, String target) {
        String opt = target == null ? ""
                : target.trim();
        if (opt.length() == 0) {
            return "item:" + id.toString();
        }
        for (int i = 1; i < 56; i++) {
            if (SLAttachmentPoint.attachmentPoints[i]
                    != null
                    && SLAttachmentPoint
                            .attachmentPoints[i].getName()
                            .equalsIgnoreCase(opt)) {
                return "point:" + opt.toLowerCase(
                        Locale.ROOT);
            }
        }
        for (SLWearableType type
                : SLWearableType.values()) {
            if (type.getNameValue()
                    .equalsIgnoreCase(opt)) {
                return "layer:" + opt.toLowerCase(
                        Locale.ROOT);
            }
        }
        return "shared:" + Rlv9202.normPath(opt);
    }

    private boolean isCamModifier(String name) {
        return name.equals("setcam_avdist")
                || name.equals("setcam_avdistmin")
                || name.equals("setcam_avdistmax")
                || name.equals("setcam_origindistmin")
                || name.equals("setcam_origindistmax")
                || name.equals("setcam_eyeoffset")
                || name.equals("setcam_eyeoffsetscale")
                || name.equals("setcam_focusoffset")
                || name.equals("setcam_fovmin")
                || name.equals("setcam_fovmax")
                || name.equals("setcam_textures")
                || name.equals("camavdist")
                || name.equals("camdistmin")
                || name.equals("camdistmax")
                || name.equals("camtextures");
    }

    private String camKey(String name) {
        if (name.equals("camavdist")) {
            return "setcam_avdist";
        }
        if (name.equals("camdistmin")) {
            return "setcam_avdistmin";
        }
        if (name.equals("camdistmax")) {
            return "setcam_avdistmax";
        }
        if (name.equals("camtextures")) {
            return "setcam_textures";
        }
        return name;
    }

    private void camModifier(RLVController c, UUID id,
            String name, String param, String target) {
        String key = camKey(name);
        RLVRestrictionType type =
                RLVRestrictionType.valueOf(key);
        if ("force".equals(param)) {
            /* eye/focus offset force forms set the
             * offset directly. */
            float[] vec = parseVec(target);
            if (vec != null) {
                Rlv9202.setVecModifier(key, id, vec);
            } else {
                Float v = parseFloat(target);
                if (v != null) {
                    Rlv9202.setModifier(key, id, v);
                }
            }
            return;
        }
        generic(c, id, type, param, target);
        if (isRem(param)) {
            Rlv9202.removeModifier(key, id);
            Rlv9202.removeVecModifier(key, id);
            if (key.equals("setcam_textures")
                    && id.equals(
                            Rlv9202.camTextureIssuer9202)) {
                Rlv9202.camTexture9202 = null;
                Rlv9202.camTextureIssuer9202 = null;
            }
            return;
        }
        if (!isAdd(param)) {
            return;
        }
        if (key.equals("setcam_textures")) {
            if (target.trim().length() > 0) {
                Rlv9202.camTexture9202 = target.trim();
                Rlv9202.camTextureIssuer9202 = id;
            }
            return;
        }
        float[] vec = parseVec(target);
        if (vec != null && (key.contains("offset"))) {
            Rlv9202.setVecModifier(key, id, vec);
            return;
        }
        Float v = parseFloat(target);
        if (v != null) {
            Rlv9202.setModifier(key, id, v);
        }
    }

    private String camReply(RLVController c,
            String name) {
        if (name.equals("getcam_avdist")) {
            try {
                com.lumiyaviewer.lumiya.slproto.types
                        .ImmutableVector pos = c.getModules()
                        .getAvatarControl()
                        .getAgentPosition()
                        .getImmutablePosition();
                float[] offset = c.getModules()
                        .getAvatarControl()
                        .getCameraOffset();
                double d = Math.sqrt(offset[0] * offset[0]
                        + offset[1] * offset[1]
                        + offset[2] * offset[2]);
                return String.format(Locale.ROOT, "%.3f",
                        d);
            } catch (Exception e) {
                return "";
            }
        }
        if (name.equals("getcam_fov")) {
            float fov = Rlv9202.effectiveFov(60.0f,
                    Rlv9202.fovForce9202,
                    Rlv9202.modifierMax("setcam_fovmin",
                            0.0f),
                    Rlv9202.modifierMin("setcam_fovmax",
                            170.0f));
            return String.format(Locale.ROOT, "%.3f",
                    fov);
        }
        if (name.equals("getcam_textures")) {
            return Rlv9202.camTexture9202 == null ? ""
                    : Rlv9202.camTexture9202;
        }
        String key = "setcam_"
                + name.substring("getcam_".length());
        if (!Rlv9202.hasModifier(key)) {
            return "";
        }
        float v = key.endsWith("max")
                ? Rlv9202.modifierMin(key, 0.0f)
                : Rlv9202.modifierMax(key, 0.0f);
        return String.format(Locale.ROOT, "%.3f", v);
    }

    private void camFocus(RLVController c, UUID id,
            String target) {
        String[] parts = target.split(";", -1);
        if (parts.length == 0) {
            return;
        }
        float[] pos = null;
        String first = parts[0].trim();
        try {
            UUID objectId = UUID.fromString(first);
            for (Object o : c.getModules()
                    .getAvatarControl()
                    .nearbyObjects9201()) {
                com.lumiyaviewer.lumiya.slproto.objects
                        .SLObjectInfo info =
                        (com.lumiyaviewer.lumiya.slproto
                                .objects.SLObjectInfo) o;
                if (objectId.equals(info.getId())) {
                    com.lumiyaviewer.lumiya.slproto.types
                            .LLVector3 p = info
                            .getAbsolutePosition();
                    pos = new float[]{p.getX(), p.getY(),
                            p.getZ()};
                    break;
                }
            }
        } catch (Exception e) {
            pos = parseVec(first);
        }
        if (pos == null) {
            return;
        }
        float dist = 0.0f;
        if (parts.length > 1
                && parts[1].trim().length() > 0) {
            Float d = parseFloat(parts[1]);
            if (d != null) {
                dist = d;
            }
        }
        Rlv9202.camFocus9202 = pos;
        Rlv9202.camFocusDist9202 = dist;
        try {
            c.getModules().getAvatarControl()
                    .startCameraManualControl(0, 0, 0, 0);
        } catch (Exception ignored) {
        }
    }

    private void sphere(RLVController c, UUID id,
            String name, String param, String target) {
        if (name.equals("setsphere")) {
            generic(c, id, RLVRestrictionType.setsphere,
                    param, "");
            if (isAdd(param)) {
                Rlv9202.sphereFor(id, true);
            } else if (isRem(param)) {
                Rlv9202.removeSphere(id);
            }
            return;
        }
        /* Local modifiers arrive as force:
         * @setsphere_mode:1=force etc. */
        Rlv9202.Sphere s = Rlv9202.sphereFor(id, true);
        String mod = name.substring(
                "setsphere_".length());
        Float v = parseFloat(target);
        float[] vec = parseVec(target);
        if (mod.equals("mode") && v != null) {
            s.mode = v.intValue();
        } else if (mod.equals("origin") && v != null) {
            s.origin = v.intValue();
        } else if (mod.equals("color") && vec != null) {
            s.r = vec[0];
            s.g = vec[1];
            s.b = vec[2];
        } else if (mod.equals("distmin") && v != null) {
            s.distMin = v;
        } else if (mod.equals("distmax") && v != null) {
            s.distMax = v;
        } else if (mod.equals("distextend")
                && v != null) {
            s.distExtend = v.intValue();
        } else if (mod.equals("param")) {
            String[] parts = target.split(";");
            for (int i = 0; i < parts.length && i < 4;
                    i++) {
                Float pv = parseFloat(parts[i]);
                if (pv != null) {
                    s.param[i] = pv;
                }
            }
        } else if (mod.equals("tween") && v != null) {
            s.tweenSec = v;
        } else if (mod.equals("valuemin") && v != null) {
            s.valueMin = v;
        } else if (mod.equals("valuemax") && v != null) {
            s.valueMax = v;
        }
    }

    private void overlay(RLVController c, UUID id,
            String name, String param, String target) {
        if (name.equals("setoverlay")) {
            generic(c, id,
                    RLVRestrictionType.setoverlay, param,
                    "");
            if (isAdd(param)) {
                Rlv9202.overlayFor(id, true);
            } else if (isRem(param)) {
                Rlv9202.removeOverlay(id);
            }
            return;
        }
        if (name.equals("setoverlay_touch")) {
            generic(c, id,
                    RLVRestrictionType.setoverlay_touch,
                    param, "");
            Rlv9202.Overlay o = Rlv9202.overlayFor(id,
                    true);
            o.blockTouch = isAdd(param);
            return;
        }
        if (name.equals("setoverlay_tween")) {
            /* @setoverlay_tween:[alpha];[tint];dur=force */
            Rlv9202.Overlay o = Rlv9202.overlayFor(id,
                    false);
            if (o == null) {
                return;
            }
            String[] parts = target.split(";", -1);
            if (parts.length < 3) {
                return;
            }
            Float dur = parseFloat(parts[parts.length - 1]);
            if (dur == null) {
                return;
            }
            float[] now = Rlv9202.overlayColour(o,
                    System.currentTimeMillis());
            o.tweenFromR = now[0];
            o.tweenFromG = now[1];
            o.tweenFromB = now[2];
            o.tweenFromAlpha = now[3];
            o.tweenToAlpha = now[3];
            o.tweenToR = now[0];
            o.tweenToG = now[1];
            o.tweenToB = now[2];
            Float alpha = parseFloat(parts[0]);
            if (alpha != null) {
                o.tweenToAlpha = alpha;
            }
            if (parts.length >= 3) {
                /* tint may itself be r;g;b, making the
                 * middle span longer; handle both. */
                if (parts.length == 5) {
                    Float r = parseFloat(parts[1]);
                    Float g = parseFloat(parts[2]);
                    Float b = parseFloat(parts[3]);
                    if (r != null && g != null
                            && b != null) {
                        o.tweenToR = r;
                        o.tweenToG = g;
                        o.tweenToB = b;
                    }
                } else {
                    float[] tint = parseVec(parts[1]);
                    if (tint != null) {
                        o.tweenToR = tint[0];
                        o.tweenToG = tint[1];
                        o.tweenToB = tint[2];
                    }
                }
            }
            o.tweenStartMs = System.currentTimeMillis();
            o.tweenDurSec = dur;
            o.tweening = dur > 0;
            if (!o.tweening) {
                o.alpha = o.tweenToAlpha;
                o.r = o.tweenToR;
                o.g = o.tweenToG;
                o.b = o.tweenToB;
            }
            return;
        }
        Rlv9202.Overlay o = Rlv9202.overlayFor(id, true);
        String mod = name.substring(
                "setoverlay_".length());
        if (mod.equals("alpha")) {
            Float v = parseFloat(target);
            if (v != null) {
                o.alpha = Math.max(0.0f,
                        Math.min(1.0f, v));
                o.tweening = false;
            }
        } else if (mod.equals("texture")) {
            o.texture = target.trim().length() == 0
                    ? null : target.trim();
        } else if (mod.equals("tint")) {
            float[] vec = parseVec(target);
            if (vec != null) {
                o.r = vec[0];
                o.g = vec[1];
                o.b = vec[2];
                o.tweening = false;
            }
        }
    }
}
