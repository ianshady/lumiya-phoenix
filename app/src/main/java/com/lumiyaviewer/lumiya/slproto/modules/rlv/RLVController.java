package com.lumiyaviewer.lumiya.slproto.modules.rlv;

import kotlin.text.KtTextDefaults;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearableType;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.chat.SLEnableRLVOfferEvent;
import com.lumiyaviewer.lumiya.slproto.messages.ChatFromSimulator;
import com.lumiyaviewer.lumiya.slproto.messages.ChatFromViewer;
import com.lumiyaviewer.lumiya.slproto.messages.ImprovedInstantMessage;
import com.lumiyaviewer.lumiya.slproto.modules.SLModule;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdVersion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: RLVController.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000b\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\u000e\u001a\u00020\u000fH\u0016J\u000e\u0010\u0010\u001a\u00020\u00062\u0006\u0010\u0011\u001a\u00020\u000bJ\u0018\u0010\u0012\u001a\u00020\u00062\u0006\u0010\u0013\u001a\u00020\u00142\b\u0010\u0011\u001a\u0004\u0018\u00010\u000bJ\u0016\u0010\u0015\u001a\u00020\u00062\u0006\u0010\u0016\u001a\u00020\b2\u0006\u0010\u0011\u001a\u00020\u000bJ\u000e\u0010\u0017\u001a\u00020\u00062\u0006\u0010\u0011\u001a\u00020\u000bJ\u000e\u0010\u0018\u001a\u00020\u00062\u0006\u0010\u0011\u001a\u00020\u000bJ\u0006\u0010\u0019\u001a\u00020\u0006J\u0006\u0010\u001a\u001a\u00020\u0006J\u0006\u0010\u001b\u001a\u00020\u0006J\u000e\u0010\u001c\u001a\u00020\u00062\u0006\u0010\u001d\u001a\u00020\u001eJ\u0006\u0010\u001f\u001a\u00020\u0006J\u0006\u0010 \u001a\u00020\u0006J\u0006\u0010!\u001a\u00020\u0006J\u000e\u0010\"\u001a\u00020\u00062\u0006\u0010\u0011\u001a\u00020\u000bJ\u0006\u0010#\u001a\u00020\u0006J\u000e\u0010$\u001a\u00020\u00062\u0006\u0010\u001d\u001a\u00020\u001eJ\u0006\u0010%\u001a\u00020&J\u0006\u0010'\u001a\u00020\rJ\u001a\u0010(\u001a\u00020\u000f2\b\u0010\u0011\u001a\u0004\u0018\u00010\u000b2\u0006\u0010)\u001a\u00020\bH\u0002J*\u0010*\u001a\u00020\u000f2\b\u0010\u0011\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\u0016\u001a\u00020\b2\u0006\u0010+\u001a\u00020\b2\u0006\u0010,\u001a\u00020\bH\u0002J\u001a\u0010-\u001a\u00020\u000f2\b\u0010\u0011\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\u0016\u001a\u00020\bH\u0002J\u0010\u0010.\u001a\u00020\u000f2\u0006\u0010/\u001a\u000200H\u0002J\u000e\u00101\u001a\u00020\u00062\u0006\u0010/\u001a\u000200J\u000e\u00102\u001a\u00020\u00062\u0006\u00103\u001a\u000204J\u0016\u00105\u001a\u00020\u00062\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0016\u001a\u00020\bJ\u0016\u00106\u001a\u00020\u000f2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0016\u001a\u00020\bJ\u0016\u00107\u001a\u00020\u000f2\u0006\u0010\u0011\u001a\u00020\u000b2\u0006\u00108\u001a\u000209R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006:"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVController;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;)V", "RLVEnabled", "", "RLVEnablingCommand", "", "RLVEnablingOffered", "RLVEnablingUUID", "Ljava/util/UUID;", "restrictions", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVRestrictions;", "HandleGlobalOptionsChange", "", "autoAcceptTeleport", "uuid", "canDetachItem", "i", "", "canRecvChat", "str", "canRecvIM", "canSendIM", "canShowInventory", "canSit", "canStandUp", "canTakeItemOff", "wearableType", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableType;", "canTeleportBySitting", "canTeleportToLandmark", "canTeleportToLocation", "canTeleportToLure", "canViewNotecard", "canWearItem", "getModules", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModules;", "getRestrictions", "handleRLVCommand", "strIn", "handleRLVCommandParsed", "str2", "str3", "handleRLVCommands", "offerRLVEnable", "chatFromSimulator", "Lcom/lumiyaviewer/lumiya/slproto/messages/ChatFromSimulator;", "onIncomingChat", "onIncomingIM", "improvedInstantMessage", "Lcom/lumiyaviewer/lumiya/slproto/messages/ImprovedInstantMessage;", "onSendLocalChat", "sayOnChannel", "teleportToGlobalPos", "vector3", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class RLVController extends SLModule {
    private boolean RLVEnabled;
    private String RLVEnablingCommand;
    private boolean RLVEnablingOffered;
    private UUID RLVEnablingUUID;
    private final RLVRestrictions restrictions;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public RLVController(SLAgentCircuit agentCircuit) {
        super(agentCircuit);
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        this.restrictions = new RLVRestrictions();
        this.RLVEnabled = false;
        this.RLVEnablingOffered = false;
        this.RLVEnablingCommand = null;
        this.RLVEnablingUUID = null;
        this.RLVEnabled = GlobalOptions.INSTANCE.getInstance().getRLVEnabled();
    }

    /* BUILD 9.199: one parse seam, Firestorm
     * format <behaviour>[:<option>]=<param>.
     * Returns {behaviour, param, option} in the
     * order the handlers already take (option
     * argument = param n/y/add/rem/force/channel,
     * parameter argument = :option target).
     * Behaviour and param are trimmed/lowercased
     * so @Detach:Chest=N parses like @detach:chest=n;
     * the target is trimmed only (restrictions
     * lowercase it where it is a name). */
    public static String[] parse9199(String strIn) {
        String str = strIn == null ? "" : strIn.trim();
        String param = "";
        String option = "";
        int eq = str.indexOf('=');
        if (eq >= 0) {
            param = str.substring(eq + 1).trim()
                    .toLowerCase(Locale.ROOT);
            str = str.substring(0, eq);
        }
        int colon = str.indexOf(':');
        if (colon >= 0) {
            option = str.substring(colon + 1).trim();
            str = str.substring(0, colon);
        }
        return new String[]{
                str.trim().toLowerCase(Locale.ROOT),
                param, option};
    }

    private final void handleRLVCommand(UUID uuid, String strIn) {
        Debug.Printf("RLV command: '%s'", strIn);
        String[] parsed = parse9199(strIn);
        Perf9199.commands9199++;
        handleRLVCommandParsed(uuid, parsed[0],
                parsed[1], parsed[2]);
    }

    private final void handleRLVCommandParsed(UUID uuid, String str, String str2, String str3) {
        RLVCommand handler;
        Debug.Printf("RLV command: '%s' param '%s' option '%s'", str, str2, str3);
        /* BUILD 9.202: _sec strict suffix
         * (Firestorm): @recvchat_sec=n records a
         * strict issuer for @permissive. */
        boolean strict9202 = str.endsWith("_sec");
        String base9202 = strict9202
                ? str.substring(0, str.length() - 4)
                : str;
        RLVCommands command = RLVCommands.INSTANCE.getCommand(base9202);
        if (command == null || (handler = command.getHandler()) == null) {
            return;
        }
        if (strict9202 && ("n".equals(str2)
                || "add".equals(str2))) {
            Rlv9202.noteStrict(base9202, uuid, true);
        } else if (strict9202) {
            Rlv9202.dropStrict(base9202, uuid);
        }
        str = base9202;
        Intrinsics.checkNotNull(uuid);
        /* BUILD 9.202 script-set distance modifiers
         * for pre-existing behaviours:
         * @fartouch:<dist>=n, @tplocal:<dist>=n,
         * @sittp:<dist>=n, @recvim:<min>;<max>=n
         * (either side may be empty), same for
         * sendim/startim. The restriction itself
         * still goes through the normal handler. */
        noteDistanceModifier9202(uuid, str, str2, str3);
        handler.Handle(this, uuid, command, str2, str3);
        refreshRenderFlags9201();
        if (!"notify".equals(str)
                && ("n".equals(str2) || "y".equals(str2)
                        || "add".equals(str2)
                        || "rem".equals(str2))) {
            notify9201(str, str2);
        }
    }

    private final void handleRLVCommands(UUID uuid, String str) {
        for (String str2 : KtTextDefaults.split$default((CharSequence) str, new String[]{","}, false, 0, 6, (Object) null)) {
            handleRLVCommand(uuid, str2);
        }
    }

    private final void offerRLVEnable(ChatFromSimulator chatFromSimulator) {
        getAgentCircuit().HandleChatEvent(getAgentCircuit().getLocalChatterID(), new SLEnableRLVOfferEvent(chatFromSimulator, getAgentCircuit().getAgentUUID()), true);
    }

    /* BUILD 9.199: the Settings > RLV options >
     * "RLV enabled" toggle (rlv_enabled) acts
     * live. Every check re-reads the preference,
     * so no stale cached flag can keep locks on
     * after toggling off (or keep RLV dead after
     * toggling on) even if an options-change
     * event is missed or arrives out of order.
     * Toggling off clears every restriction at
     * once: Firestorm needs a viewer restart to
     * toggle RestrainedLove and restrictions do
     * not survive it, so re-enabling here never
     * resurrects old locks -- objects re-send
     * their commands. Toggling on replays the
     * one command that prompted the enable offer,
     * as before. */
    public final synchronized boolean isEnabled9199() {
        boolean pref = GlobalOptions.INSTANCE
                .getInstance().getRLVEnabled();
        if (pref != this.RLVEnabled) {
            this.RLVEnabled = pref;
            if (!pref) {
                int cleared = this.restrictions
                        .clearAll9199();
                Perf9199.toggleOff9199++;
                Perf9199.showNames9201 = true;
                Perf9199.showHoverWorld9201 = true;
                Perf9199.showHoverHud9201 = true;
                Rlv9202.clearAll();
                Perf9199.showSelf9202 = true;
                Perf9199.showSelfHead9202 = true;
                Perf9199.showLoc9202 = true;
                Perf9199.showNearby9202 = true;
                Perf9199.setEnvLocked9202 = false;
                Perf9199.setDebugLocked9202 = false;
                Perf9199.camLocked9202 = false;
                Perf9199.camMouselook9202 = false;
                Perf9199.overlayTouch9202 = false;
                Perf9199.nameTagDist9202 = -1.0f;
                Perf9199.clearedOnToggleOff9199 += cleared;
                this.RLVEnablingOffered = false;
                this.RLVEnablingCommand = null;
                this.RLVEnablingUUID = null;
            } else {
                Perf9199.toggleOn9199++;
                if (this.RLVEnablingOffered
                        && this.RLVEnablingCommand != null) {
                    this.RLVEnablingOffered = false;
                    Debug.Printf("Enabling accepted, "
                            + "original command: '%s'",
                            this.RLVEnablingCommand);
                    UUID uuid = this.RLVEnablingUUID;
                    String str = this.RLVEnablingCommand;
                    this.RLVEnablingCommand = null;
                    this.RLVEnablingUUID = null;
                    handleRLVCommands(uuid, str);
                }
            }
        }
        Perf9199.lastEnabled9199 = pref ? 1 : 0;
        Perf9199.lastRestrictionCount9199 =
                this.restrictions.restrictionCount9199();
        return pref;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleGlobalOptionsChange() {
        isEnabled9199();
    }

    public final boolean autoAcceptTeleport(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        return isEnabled9199() && (this.restrictions.isAllowed(RLVRestrictionType.accepttp, uuid.toString(), null)
                || this.restrictions.isAllowed(RLVRestrictionType.accepttprequest, uuid.toString(), null));
    }

    public final boolean canDetachItem(int i, UUID uuid) {
        SLAttachmentPoint attachmentPoint;
        String str = null;
        if (!isEnabled9199()) {
            return true;
        }
        if (i >= 0 && i < 56 && (attachmentPoint = SLAttachmentPoint.attachmentPoints[i]) != null) {
            str = attachmentPoint.getName();
        }
        Perf9199.detachChecks9199++;
        boolean allowed = str == null
                || this.restrictions.isAllowed(
                        RLVRestrictionType.detach, str, uuid);
        /* BUILD 9.200: @remattach=n locks removing
         * every attachment (issuer included);
         * @remattach:<point>=n locks that point.
         * Unknown point still honours the global
         * lock. @detach behaviour above unchanged. */
        boolean remAllowed = this.restrictions
                .isAllowed(RLVRestrictionType.remattach,
                        str == null ? "" : str, uuid);
        if (!remAllowed) {
            Perf9199.remattachBlocked9199++;
        }
        if (!allowed || !remAllowed) {
            Perf9199.detachBlocked9199++;
        }
        return allowed && remAllowed;
    }

    /* BUILD 9.201: inventory detach gate. When an
     * item is known worn but its attachment point /
     * object cannot be resolved (stale worn map or
     * tree), the old inventory path failed OPEN and
     * removed RLV-locked items, while the 3D worn
     * panel (point + object known) correctly
     * refused. Fail closed instead: if any detach
     * or remattach restriction is active, an
     * unresolvable worn item may not be detached
     * from inventory. No restriction (or RLV off)
     * keeps exact prior behaviour. */
    public final boolean canDetachUnknown9201() {
        if (!isEnabled9199()) {
            return true;
        }
        java.util.Set<String> detachTargets =
                this.restrictions.getTargetsForRestriction(
                        RLVRestrictionType.detach);
        java.util.Set<String> remTargets =
                this.restrictions.getTargetsForRestriction(
                        RLVRestrictionType.remattach);
        boolean restricted = (detachTargets != null
                && !detachTargets.isEmpty())
                || (remTargets != null
                && !remTargets.isEmpty());
        if (restricted) {
            Perf9199.unknownDetachBlocked9201++;
            Perf9199.detachBlocked9199++;
        }
        return !restricted;
    }

    /* BUILD 9.200: @addattach=n locks adding
     * attachments at every point;
     * @addattach:<point>=n locks that point.
     * Point 0/unknown honours the global lock. */
    public final boolean canAttachItem(int i) {
        if (!isEnabled9199()) {
            return true;
        }
        String str = "";
        if (i > 0 && i < 56
                && SLAttachmentPoint
                        .attachmentPoints[i] != null) {
            str = SLAttachmentPoint
                    .attachmentPoints[i].getName();
        }
        boolean allowed = this.restrictions.isAllowed(
                RLVRestrictionType.addattach, str, null);
        if (!allowed) {
            Perf9199.addattachBlocked9199++;
        }
        return allowed;
    }

    public final boolean canRecvChat(String str, UUID uuid) {
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        if (!isEnabled9199()) {
            return true;
        }
        boolean emote9201 = str.startsWith("/me ")
                || str.equals("/me");
        if (emote9201) {
            /* BUILD 9.201: @recvemote / @recvemotefrom
             * gate emotes; plain @recvchat does not
             * (Firestorm keeps them separate). */
            return this.restrictions.isAllowed(
                    RLVRestrictionType.recvemote,
                    uuid.toString(), null)
                    && this.restrictions.isAllowed(
                    RLVRestrictionType.recvemotefrom,
                    uuid.toString(), null);
        }
        if (str.startsWith("/")) {
            return true;
        }
        return this.restrictions.isAllowed(
                RLVRestrictionType.recvchat,
                uuid.toString(), null)
                && this.restrictions.isAllowed(
                RLVRestrictionType.recvchatfrom,
                uuid.toString(), null);
    }

    public final boolean canRecvIM(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        return !isEnabled9199() || (strictExceptionOk9202(
                        RLVRestrictionType.recvim,
                        uuid.toString())
                && this.restrictions.isAllowed(
                        RLVRestrictionType.recvimfrom,
                        uuid.toString(), null)
                && imDistanceOk9202("recvim", uuid));
    }

    public final boolean canSendIM(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        return !isEnabled9199() || (strictExceptionOk9202(
                        RLVRestrictionType.sendim,
                        uuid.toString())
                && this.restrictions.isAllowed(
                        RLVRestrictionType.sendimto,
                        uuid.toString(), null)
                && strictExceptionOk9202(
                        RLVRestrictionType.startim,
                        uuid.toString())
                && this.restrictions.isAllowed(
                        RLVRestrictionType.startimto,
                        uuid.toString(), null)
                && imDistanceOk9202("sendim", uuid)
                && imDistanceOk9202("startim", uuid));
    }

    public final boolean canShowInventory() {
        return !isEnabled9199() || this.restrictions.isAllowed(RLVRestrictionType.showinv, "", null);
    }

    public final boolean canSit() {
        return !isEnabled9199() || this.restrictions.isAllowed(RLVRestrictionType.sit, "", null);
    }

    public final boolean canStandUp() {
        return !isEnabled9199() || this.restrictions.isAllowed(RLVRestrictionType.unsit, "", null);
    }

    public final boolean canTakeItemOff(SLWearableType wearableType) {
        Intrinsics.checkNotNullParameter(wearableType, "wearableType");
        return !isEnabled9199() || this.restrictions.isAllowed(RLVRestrictionType.remoutfit, wearableType.getNameValue(), null);
    }

    public final boolean canTeleportBySitting() {
        return !isEnabled9199() || this.restrictions.isAllowed(RLVRestrictionType.sittp, "", null);
    }

    public final boolean canTeleportToLandmark() {
        return !isEnabled9199() || this.restrictions.isAllowed(RLVRestrictionType.tplm, "", null);
    }

    public final boolean canTeleportToLocation() {
        return !isEnabled9199() || this.restrictions.isAllowed(RLVRestrictionType.tploc, "", null);
    }

    public final boolean canTeleportToLure(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        return !isEnabled9199() || strictExceptionOk9202(RLVRestrictionType.tplure, uuid.toString());
    }

    public final boolean canViewNotecard() {
        return !isEnabled9199() || this.restrictions.isAllowed(RLVRestrictionType.viewnote, "", null);
    }

    public final boolean canWearItem(SLWearableType wearableType) {
        Intrinsics.checkNotNullParameter(wearableType, "wearableType");
        return !isEnabled9199() || this.restrictions.isAllowed(RLVRestrictionType.addoutfit, wearableType.getNameValue(), null);
    }


    /* BUILD 9.201 Firestorm parity gates. Every
     * gate is exact prior behaviour when RLV is
     * off or the behaviour is unrestricted. */
    private boolean allowed9201(RLVRestrictionType t) {
        boolean ok = !isEnabled9199()
                || this.restrictions.isAllowed(t, "", null);
        if (!ok) {
            Perf9199.parityBlocked9201++;
        }
        return ok;
    }
    private boolean allowed9201(RLVRestrictionType t,
            UUID uuid) {
        boolean ok = !isEnabled9199()
                || strictExceptionOk9202(t,
                        uuid == null ? "" : uuid.toString());
        if (!ok) {
            Perf9199.parityBlocked9201++;
        }
        return ok;
    }
    public final boolean canViewScript9201() {
        return allowed9201(RLVRestrictionType.viewscript);
    }
    public final boolean canViewTexture9201() {
        return allowed9201(RLVRestrictionType.viewtexture);
    }
    public final boolean canBuy9201() {
        return allowed9201(RLVRestrictionType.buy);
    }
    public final boolean canPay9201() {
        return allowed9201(RLVRestrictionType.pay);
    }
    public final boolean canFly9201() {
        return allowed9201(RLVRestrictionType.fly);
    }
    public final boolean canJump9201() {
        return allowed9201(RLVRestrictionType.jump);
    }
    public final boolean canAlwaysRun9201() {
        return allowed9201(RLVRestrictionType.alwaysrun)
                && allowed9201(RLVRestrictionType.temprun);
    }
    public final boolean canSitGround9201() {
        return allowed9201(RLVRestrictionType.sitground);
    }
    public final boolean canShowMinimap9201() {
        return allowed9201(RLVRestrictionType.showminimap)
                && allowed9201(
                        RLVRestrictionType.showworldmap);
    }
    public final boolean canSetGroup9201() {
        return allowed9201(RLVRestrictionType.setgroup);
    }
    public final boolean canSendGesture9201() {
        return allowed9201(RLVRestrictionType.sendgesture);
    }
    public final boolean canShare9201(UUID uuid) {
        return allowed9201(RLVRestrictionType.share, uuid);
    }
    public final boolean canTpRequest9201(UUID uuid) {
        return allowed9201(RLVRestrictionType.tprequest,
                uuid);
    }
    public final boolean canEdit9201(UUID uuid,
            boolean attachment) {
        if (!isEnabled9199()) {
            return true;
        }
        boolean ok = this.restrictions.isAllowed(
                RLVRestrictionType.edit,
                uuid == null ? "" : uuid.toString(), null)
                && this.restrictions.isAllowed(
                        RLVRestrictionType.editobj,
                        uuid == null ? "" : uuid.toString(),
                        null)
                && (attachment
                        ? this.restrictions.isAllowed(
                                RLVRestrictionType.editattach,
                                "", null)
                        : this.restrictions.isAllowed(
                                RLVRestrictionType.editworld,
                                "", null));
        if (!ok) {
            Perf9199.parityBlocked9201++;
        }
        return ok;
    }
    public final boolean canRez9201() {
        return allowed9201(RLVRestrictionType.rez);
    }
    /* Touch classification: hud / own attachment /
     * other attachment / world object. */
    public final boolean canTouch9201(UUID uuid,
            boolean hud, boolean myAttachment,
            boolean otherAttachment, boolean self,
            double distance) {
        if (!isEnabled9199()) {
            return true;
        }
        String target = uuid == null ? ""
                : uuid.toString();
        boolean ok = this.restrictions.isAllowed(
                RLVRestrictionType.touchall, "", null)
                && this.restrictions.isAllowed(
                        RLVRestrictionType.interact, "",
                        null);
        if (ok && hud) {
            ok = this.restrictions.isAllowed(
                    RLVRestrictionType.touchhud, target,
                    null);
        } else if (ok && myAttachment) {
            ok = this.restrictions.isAllowed(
                    RLVRestrictionType.touchattach, target,
                    null)
                    && this.restrictions.isAllowed(
                            RLVRestrictionType
                                    .touchattachself,
                            "", null);
        } else if (ok && otherAttachment) {
            ok = this.restrictions.isAllowed(
                    RLVRestrictionType.touchattach, target,
                    null)
                    && this.restrictions.isAllowed(
                            RLVRestrictionType
                                    .touchattachother,
                            target, null);
        } else if (ok && self) {
            ok = this.restrictions.isAllowed(
                    RLVRestrictionType.touchme, "", null);
        } else if (ok) {
            ok = this.restrictions.isAllowed(
                    RLVRestrictionType.touchworld, target,
                    null);
        }
        if (ok && !hud && distance > fartouchDist9202()
                && !this.restrictions.isAllowed(
                        RLVRestrictionType.fartouch,
                        target, null)) {
            ok = false;
        }
        if (!ok) {
            Perf9199.parityBlocked9201++;
        }
        return ok;
    }
    /* @tplocal=n: no teleport further than 1.5 m
     * inside the region (Firestorm default). */
    public final boolean canTpLocal9201(double dist) {
        if (!isEnabled9199() || dist <= tplocalDist9202()
                || dist > 600.0) {
            return true;
        }
        boolean ok = this.restrictions.isAllowed(
                RLVRestrictionType.tplocal, "", null);
        if (!ok) {
            Perf9199.parityBlocked9201++;
        }
        return ok;
    }
    public final void forceSitGround9201() {
        getModules().getAvatarControl()
                .forceSitGround9201();
    }
    public final String sittingObjectUUID9201() {
        try {
            int localId = getModules().getAvatarControl()
                    .sittingOnLocalId9201();
            if (localId > 0) {
                for (Object o : getModules()
                        .getAvatarControl()
                        .nearbyObjects9201()) {
                    com.lumiyaviewer.lumiya.slproto.objects
                            .SLObjectInfo info =
                            (com.lumiyaviewer.lumiya.slproto
                                    .objects.SLObjectInfo) o;
                    if (info.getLocalID() == localId
                            && info.getId() != null) {
                        return info.getId().toString();
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return "00000000-0000-0000-0000-000000000000";
    }
    /* Render-side flags + @notify dispatch. */
    public final void refreshRenderFlags9201() {
        boolean on = isEnabled9199();
        Perf9199.showNames9201 = !on || this.restrictions
                .isAllowed(RLVRestrictionType.shownames,
                        "", null);
        boolean hoverAll = !on || this.restrictions
                .isAllowed(
                        RLVRestrictionType.showhovertextall,
                        "", null);
        Perf9199.showHoverWorld9201 = hoverAll
                && (!on || this.restrictions.isAllowed(
                        RLVRestrictionType
                                .showhovertextworld,
                        "", null));
        Perf9199.showHoverHud9201 = hoverAll
                && (!on || this.restrictions.isAllowed(
                        RLVRestrictionType
                                .showhovertexthud,
                        "", null));
        /* BUILD 9.202 flags. */
        Perf9199.showSelf9202 = !on
                || this.restrictions.isAllowed(
                        RLVRestrictionType.showself, "",
                        null);
        Perf9199.showSelfHead9202 = !on
                || this.restrictions.isAllowed(
                        RLVRestrictionType.showselfhead,
                        "", null);
        Perf9199.showLoc9202 = !on
                || this.restrictions.isAllowed(
                        RLVRestrictionType.showloc, "",
                        null);
        Perf9199.showNearby9202 = !on
                || this.restrictions.isAllowed(
                        RLVRestrictionType.shownearby, "",
                        null);
        Perf9199.setEnvLocked9202 = on
                && !this.restrictions.isAllowed(
                        RLVRestrictionType.setenv, "",
                        null);
        Perf9199.setDebugLocked9202 = on
                && !this.restrictions.isAllowed(
                        RLVRestrictionType.setdebug, "",
                        null);
        Perf9199.camLocked9202 = on
                && !this.restrictions.isAllowed(
                        RLVRestrictionType.setcam, "",
                        null);
        Perf9199.camMouselook9202 = on
                && !this.restrictions.isAllowed(
                        RLVRestrictionType.setcam_mouselook,
                        "", null);
        Rlv9202.Overlay overlay9202 =
                Rlv9202.activeOverlay();
        Perf9199.overlayTouch9202 = on
                && overlay9202 != null
                && overlay9202.blockTouch;
        Perf9199.nameTagDist9202 = on
                && Rlv9202.hasModifier("shownametags")
                ? Rlv9202.modifierMin("shownametags",
                        -1.0f)
                : -1.0f;
    }
    private void notify9201(String command,
            String param) {
        java.util.Set<String> targets = this.restrictions
                .getTargetsForRestriction(
                        RLVRestrictionType.notify);
        if (targets == null) {
            return;
        }
        for (String target : targets) {
            try {
                String[] parts = target.split(";", 2);
                int channel = Integer.parseInt(
                        parts[0].trim());
                if (parts.length > 1
                        && parts[1].trim().length() > 0
                        && !command.contains(
                                parts[1].trim()
                                        .toLowerCase(
                                                java.util.Locale
                                                        .ROOT))) {
                    continue;
                }
                sayOnChannel(channel,
                        "/" + command + "=" + param);
            } catch (Exception ignored) {
            }
        }
    }

    /* ================= BUILD 9.202 =================
     * Remaining Firestorm RLV parity: #RLV shared
     * folders + folder force-wear + replies,
     * camera/effects/vision, environment/debug/
     * height/idle/permission/permissive/standtp,
     * chat volume, script-set distance modifiers.
     * Firestorm source is the reference; where
     * Phoenix has no underlying system the gate
     * below is the closest real enforcement and
     * the notes say so plainly. */

    /* ---- inventory DB access ---- */
    public final com.lumiyaviewer.lumiya.orm.InventoryDB
            inventoryDb9202() {
        try {
            com.lumiyaviewer.lumiya.slproto.users.manager
                    .UserManager um =
                    com.lumiyaviewer.lumiya.slproto.users
                            .manager.UserManager
                            .getUserManager(
                                    getAgentCircuit()
                                            .getAgentUUID());
            if (um == null
                    || um.getInventoryManager() == null) {
                return null;
            }
            return um.getInventoryManager().getDatabase();
        } catch (Exception e) {
            return null;
        }
    }

    private java.util.List<
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry>
            children9202(
                    com.lumiyaviewer.lumiya.orm.InventoryDB db,
                    com.lumiyaviewer.lumiya.slproto
                            .inventory.SLInventoryEntry parent) {
        java.util.List<com.lumiyaviewer.lumiya.slproto
                .inventory.SLInventoryEntry> out =
                new java.util.ArrayList<>();
        if (db == null || parent == null) {
            return out;
        }
        android.database.Cursor cursor = null;
        try {
            cursor = com.lumiyaviewer.lumiya.slproto
                    .inventory.SLInventoryEntry.INSTANCE
                    .query(db.getDb(), "parent_id = ?",
                            new String[]{String.valueOf(
                                    parent.get_id())},
                            (String) null);
            while (cursor != null && cursor.moveToNext()) {
                out.add(new com.lumiyaviewer.lumiya.slproto
                        .inventory.SLInventoryEntry(cursor));
            }
        } catch (Exception e) {
            Debug.Warning(e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return out;
    }

    /* #RLV root: first folder named exactly #RLV
     * under the inventory root with subfolders,
     * else the last one without (Firestorm
     * getSharedRootID). */
    public final com.lumiyaviewer.lumiya.slproto
            .inventory.SLInventoryEntry sharedRoot9202() {
        try {
            com.lumiyaviewer.lumiya.orm.InventoryDB db =
                    inventoryDb9202();
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry root =
                    getModules().getInventory().rootFolder;
            if (db == null || root == null) {
                return null;
            }
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry found = null;
            for (com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry child
                    : children9202(db, root)) {
                if (child.isFolder
                        && "#RLV".equals(child.name)) {
                    found = child;
                    boolean hasSub = false;
                    for (com.lumiyaviewer.lumiya.slproto
                            .inventory.SLInventoryEntry sub
                            : children9202(db, child)) {
                        if (sub.isFolder) {
                            hasSub = true;
                            break;
                        }
                    }
                    if (hasSub) {
                        break;
                    }
                }
            }
            return found;
        } catch (Exception e) {
            return null;
        }
    }

    /* Resolve a shared path (segments split on /,
     * empty segments dropped, exact case-blind
     * match first, then first non-hidden partial
     * "contains" match -- Firestorm getSharedFolder
     * with fMatchPartial). Empty path = #RLV root. */
    public final com.lumiyaviewer.lumiya.slproto
            .inventory.SLInventoryEntry sharedFolder9202(
                    String path) {
        com.lumiyaviewer.lumiya.orm.InventoryDB db =
                inventoryDb9202();
        com.lumiyaviewer.lumiya.slproto.inventory
                .SLInventoryEntry folder = sharedRoot9202();
        if (db == null || folder == null) {
            return null;
        }
        if (path == null) {
            return folder;
        }
        for (String seg : path.split("/")) {
            String want = seg.trim();
            if (want.length() == 0) {
                continue;
            }
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry partial = null;
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry exact = null;
            for (com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry child
                    : children9202(db, folder)) {
                if (!child.isFolder || child.name == null) {
                    continue;
                }
                if (child.name.equalsIgnoreCase(want)) {
                    exact = child;
                    break;
                }
                if (partial == null
                        && !child.name.startsWith(".")
                        && child.name.toLowerCase(
                                java.util.Locale.ROOT)
                                .contains(want.toLowerCase(
                                        java.util.Locale
                                                .ROOT))) {
                    partial = child;
                }
            }
            folder = exact != null ? exact : partial;
            if (folder == null) {
                return null;
            }
        }
        return folder;
    }

    /* Shared path of an entry ("" directly under
     * #RLV, null when not under #RLV at all).
     * Walks parents by UUID; a folded folder
     * (name starts with '.') reports its parent,
     * as Firestorm getPath does. */
    public final String sharedPathOf9202(
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry entry) {
        try {
            com.lumiyaviewer.lumiya.orm.InventoryDB db =
                    inventoryDb9202();
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry sharedRoot =
                    sharedRoot9202();
            if (db == null || sharedRoot == null
                    || entry == null) {
                return null;
            }
            java.util.List<String> names =
                    new java.util.ArrayList<>();
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry cur = entry;
            for (int depth = 0; depth < 64; depth++) {
                if (cur.uuid != null
                        && cur.uuid.equals(sharedRoot.uuid)) {
                    java.util.Collections.reverse(names);
                    StringBuilder sb = new StringBuilder();
                    for (String n : names) {
                        if (sb.length() > 0) {
                            sb.append('/');
                        }
                        sb.append(n);
                    }
                    return sb.toString();
                }
                if (cur.parentUUID == null) {
                    return null;
                }
                com.lumiyaviewer.lumiya.slproto.inventory
                        .SLInventoryEntry parent =
                        db.findEntry(cur.parentUUID);
                if (parent == null) {
                    return null;
                }
                /* The entry itself is not part of its
                 * folder path; folders above it are,
                 * except a folded ('.') folder. */
                if (cur != entry && cur.isFolder
                        && cur.name != null
                        && !cur.name.startsWith(".")) {
                    names.add(cur.name);
                }
                cur = parent;
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /* Folder path (shared, original case) for a
     * folder entry itself. */
    public final String sharedFolderPath9202(
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry folder) {
        if (folder == null) {
            return "";
        }
        com.lumiyaviewer.lumiya.slproto.inventory
                .SLInventoryEntry sharedRoot =
                sharedRoot9202();
        if (sharedRoot != null && folder.uuid != null
                && folder.uuid.equals(sharedRoot.uuid)) {
            return "";
        }
        String parentPath = sharedPathOf9202(folder);
        if (parentPath == null) {
            return null;
        }
        if (folder.name != null
                && folder.name.startsWith(".")) {
            return parentPath;
        }
        return parentPath.length() == 0
                ? folder.name
                : parentPath + "/" + folder.name;
    }

    /* Wearable items in a folder (node or subtree).
     * Firestorm collector: clothing, bodyparts and
     * objects (incl. links to them); hidden '.'
     * folders are folded into their parent for
     * node scope. */
    private void collectWearable9202(
            com.lumiyaviewer.lumiya.orm.InventoryDB db,
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry folder,
            boolean subtree, boolean folded,
            java.util.List<com.lumiyaviewer.lumiya
                    .slproto.inventory.SLInventoryEntry> out,
            int depth) {
        if (depth > 32) {
            return;
        }
        for (com.lumiyaviewer.lumiya.slproto.inventory
                .SLInventoryEntry child
                : children9202(db, folder)) {
            if (child.isFolder) {
                boolean hidden = child.name != null
                        && child.name.startsWith(".");
                if (subtree || hidden) {
                    collectWearable9202(db, child, subtree,
                            hidden, out, depth + 1);
                }
            } else if (isWearableEntry9202(child)) {
                out.add(child);
            }
        }
    }

    public final boolean isWearableEntry9202(
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry entry) {
        if (entry == null || entry.isFolder) {
            return false;
        }
        int t = entry.assetType;
        return t == 5 /* AT_CLOTHING */
                || t == 13 /* AT_BODYPART */
                || t == 6 /* AT_OBJECT */
                || t == 24 /* AT_LINK */
                || t == 25 /* AT_LINK_FOLDER */;
    }

    private boolean isWornEntry9202(
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry entry) {
        try {
            com.lumiyaviewer.lumiya.orm.InventoryDB db =
                    inventoryDb9202();
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry resolved =
                    db == null ? entry
                            : db.resolveLink(entry);
            UUID itemId = resolved == null ? entry.uuid
                    : resolved.uuid;
            if (itemId == null) {
                itemId = entry.assetUUID;
            }
            for (Object o : getModules()
                    .getAvatarAppearance().getWornItems()) {
                com.lumiyaviewer.lumiya.slproto.modules
                        .SLAvatarAppearance.WornItem worn =
                        (com.lumiyaviewer.lumiya.slproto
                                .modules.SLAvatarAppearance
                                .WornItem) o;
                if (itemId != null
                        && itemId.equals(
                                worn.getItemIDValue())) {
                    return true;
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    /* Folder force-wear/remove. action: 1 wear
     * replace, 2 wear add (over), 3 remove.
     * Replace first removes currently worn items
     * that the folder's items conflict with only
     * in the Firestorm sense approximated here:
     * worn items from the same folder subtree
     * that are not in the wear set, plus same
     * clothing layer / same attachment point
     * handling is left to AttachInventoryItem's
     * append=false / WearItem replace semantics.
     * Folder locks and the 9.199-9.201 locks are
     * honoured through the appearance gates. */
    public final int forceWearFolder9202(
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry folder,
            boolean subtree, int action) {
        if (folder == null) {
            return 0;
        }
        com.lumiyaviewer.lumiya.orm.InventoryDB db =
                inventoryDb9202();
        if (db == null) {
            return 0;
        }
        java.util.List<com.lumiyaviewer.lumiya.slproto
                .inventory.SLInventoryEntry> items =
                new java.util.ArrayList<>();
        collectWearable9202(db, folder, subtree, false,
                items, 0);
        com.lumiyaviewer.lumiya.slproto.modules
                .SLAvatarAppearance appearance =
                getModules().getAvatarAppearance();
        int acted = 0;
        if (action == 3) {
            for (com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry item : items) {
                if (isWornEntry9202(item)
                        && appearance.canDetachItem(item)) {
                    appearance.DetachInventoryItem(item);
                    acted++;
                }
            }
        } else {
            boolean append = action == 2;
            for (com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry item : items) {
                if (!isWornEntry9202(item)
                        && canWearEntry9202(item)) {
                    appearance.AttachInventoryItem(item, 0,
                            append);
                    acted++;
                }
            }
        }
        if (acted > 0) {
            Rlv9202.folderWear9202 += acted;
        }
        return acted;
    }

    /* Issuing object's folder (attachthis context):
     * the worn item whose object UUID issued the
     * command, else the inventory item with that
     * UUID, resolved to its containing folder. */
    public final com.lumiyaviewer.lumiya.slproto
            .inventory.SLInventoryEntry issuerFolder9202(
                    UUID objectId) {
        try {
            com.lumiyaviewer.lumiya.orm.InventoryDB db =
                    inventoryDb9202();
            if (db == null || objectId == null) {
                return null;
            }
            UUID itemId = null;
            for (Object o : getModules()
                    .getAvatarAppearance().getWornItems()) {
                com.lumiyaviewer.lumiya.slproto.modules
                        .SLAvatarAppearance.WornItem worn =
                        (com.lumiyaviewer.lumiya.slproto
                                .modules.SLAvatarAppearance
                                .WornItem) o;
                if (objectId.equals(worn.getItemIDValue())) {
                    itemId = worn.getItemIDValue();
                    break;
                }
            }
            if (itemId == null) {
                /* Attached object UUID -> inventory
                 * item UUID via the object tree:
                 * worn objects carry the item UUID
                 * as attachedTo. */
                try {
                    for (Object o : getModules()
                            .getAvatarControl()
                            .nearbyObjects9201()) {
                        com.lumiyaviewer.lumiya.slproto
                                .objects.SLObjectInfo info =
                                (com.lumiyaviewer.lumiya
                                        .slproto.objects
                                        .SLObjectInfo) o;
                        if (objectId.equals(info.getId())
                                && info.getAttachedToUUID()
                                        != null) {
                            itemId = info
                                    .getAttachedToUUID();
                            break;
                        }
                    }
                } catch (Exception ignored) {
                }
            }
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry entry = db.findEntry(
                    itemId != null ? itemId : objectId);
            if (entry == null) {
                /* Attached object UUID != item UUID:
                 * match by name is unsafe, so fall
                 * back to the shared root only when
                 * the issuer is a worn attachment we
                 * cannot map -- reported in notes. */
                return null;
            }
            if (entry.isFolder) {
                return entry;
            }
            return entry.parentUUID == null ? null
                    : db.findEntry(entry.parentUUID);
        } catch (Exception e) {
            return null;
        }
    }

    /* ---- folder-lock gates for wear/remove ---- */
    private String[] entryLockContext9202(
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry entry) {
        /* {sharedPathLowerOrNull, pointLower, layerLower} */
        String shared = sharedPathOf9202(entry);
        String point = null;
        String layer = null;
        try {
            com.lumiyaviewer.lumiya.orm.InventoryDB db =
                    inventoryDb9202();
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry resolved =
                    db == null ? entry
                            : db.resolveLink(entry);
            if (resolved != null
                    && (resolved.assetType == 5
                            || resolved.assetType == 13)) {
                com.lumiyaviewer.lumiya.slproto.assets
                        .SLWearableType type =
                        com.lumiyaviewer.lumiya.slproto
                                .assets.SLWearableType
                                .INSTANCE.getByCode(
                                        resolved.flags & 255);
                if (type != null) {
                    layer = type.getNameValue()
                            .toLowerCase(
                                    java.util.Locale.ROOT);
                }
            }
            UUID itemId = resolved == null ? entry.uuid
                    : resolved.uuid;
            for (Object o : getModules()
                    .getAvatarAppearance().getWornItems()) {
                com.lumiyaviewer.lumiya.slproto.modules
                        .SLAvatarAppearance.WornItem worn =
                        (com.lumiyaviewer.lumiya.slproto
                                .modules.SLAvatarAppearance
                                .WornItem) o;
                if (itemId != null
                        && itemId.equals(
                                worn.getItemIDValue())
                        && worn.getAttachedToValue() > 0
                        && worn.getAttachedToValue() < 56
                        && com.lumiyaviewer.lumiya.slproto
                                .avatar.SLAttachmentPoint
                                .attachmentPoints[worn
                                        .getAttachedToValue()]
                                != null) {
                    point = com.lumiyaviewer.lumiya.slproto
                            .avatar.SLAttachmentPoint
                            .attachmentPoints[worn
                                    .getAttachedToValue()]
                            .getName().toLowerCase(
                                    java.util.Locale.ROOT);
                }
                if (itemId != null
                        && itemId.equals(
                                worn.getItemIDValue())
                        && worn.getWornOnValue() != null) {
                    layer = worn.getWornOnValue()
                            .getNameValue().toLowerCase(
                                    java.util.Locale.ROOT);
                }
            }
        } catch (Exception ignored) {
        }
        return new String[]{
                shared == null ? null
                        : Rlv9202.normPath(shared),
                point, layer};
    }

    public final boolean canWearEntry9202(
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry entry) {
        if (!isEnabled9199() || entry == null
                || Rlv9202.folderLockCount() == 0) {
            return true;
        }
        String[] ctx = entryLockContext9202(entry);
        UUID itemId = entry.uuid;
        boolean locked = Rlv9202.folderLocked(1, ctx[0],
                ctx[1], ctx[2], itemId);
        if (locked) {
            Rlv9202.folderLockBlocked9202++;
            Perf9199.parityBlocked9201++;
        }
        return !locked;
    }

    public final boolean canRemoveEntry9202(
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry entry) {
        if (!isEnabled9199() || entry == null
                || Rlv9202.folderLockCount() == 0) {
            return true;
        }
        String[] ctx = entryLockContext9202(entry);
        boolean locked = Rlv9202.folderLocked(2, ctx[0],
                ctx[1], ctx[2], entry.uuid);
        if (locked) {
            Rlv9202.folderLockBlocked9202++;
            Perf9199.parityBlocked9201++;
        }
        return !locked;
    }

    /* ---- replies: findfolder/getpath/getinv ---- */
    private void collectFolders9202(
            com.lumiyaviewer.lumiya.orm.InventoryDB db,
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry folder,
            java.util.List<com.lumiyaviewer.lumiya
                    .slproto.inventory.SLInventoryEntry> out,
            int depth) {
        if (depth > 32) {
            return;
        }
        for (com.lumiyaviewer.lumiya.slproto.inventory
                .SLInventoryEntry child
                : children9202(db, folder)) {
            if (child.isFolder) {
                out.add(child);
                collectFolders9202(db, child, out,
                        depth + 1);
            }
        }
    }

    public final String findFolders9202(String criteria,
            boolean all) {
        if (criteria == null
                || criteria.trim().length() == 0) {
            return "";
        }
        com.lumiyaviewer.lumiya.orm.InventoryDB db =
                inventoryDb9202();
        com.lumiyaviewer.lumiya.slproto.inventory
                .SLInventoryEntry root = sharedRoot9202();
        if (db == null || root == null) {
            return "";
        }
        /* Criteria: '+'-joined words, every word must
         * appear in the folder name (Firestorm
         * RlvCriteriaCategoryCollector). */
        String[] words = criteria.trim().toLowerCase(
                java.util.Locale.ROOT).split("\\+");
        java.util.List<com.lumiyaviewer.lumiya.slproto
                .inventory.SLInventoryEntry> folders =
                new java.util.ArrayList<>();
        collectFolders9202(db, root, folders, 0);
        java.util.List<String> matches =
                new java.util.ArrayList<>();
        for (com.lumiyaviewer.lumiya.slproto.inventory
                .SLInventoryEntry folder : folders) {
            if (folder.name == null
                    || folder.name.startsWith(".")) {
                continue;
            }
            String nameLower = folder.name.toLowerCase(
                    java.util.Locale.ROOT);
            boolean ok = true;
            for (String word : words) {
                if (word.length() > 0
                        && !nameLower.contains(word)) {
                    ok = false;
                    break;
                }
            }
            if (ok) {
                String path = sharedFolderPath9202(folder);
                if (path != null) {
                    matches.add(path);
                }
            }
        }
        if (!all) {
            /* Deepest match wins (most '/'). */
            String best = "";
            int bestSlashes = -1;
            for (String match : matches) {
                int slashes = 0;
                for (int i = 0; i < match.length(); i++) {
                    if (match.charAt(i) == '/') {
                        slashes++;
                    }
                }
                if (slashes > bestSlashes) {
                    bestSlashes = slashes;
                    best = match;
                }
            }
            return best;
        }
        StringBuilder sb = new StringBuilder();
        for (String match : matches) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(match);
        }
        return sb.toString();
    }

    public final String getPath9202(UUID objectId,
            String option, boolean all) {
        try {
            com.lumiyaviewer.lumiya.orm.InventoryDB db =
                    inventoryDb9202();
            if (db == null) {
                return "";
            }
            java.util.List<UUID> itemIds =
                    new java.util.ArrayList<>();
            String opt = option == null ? ""
                    : option.trim();
            if (opt.length() == 0) {
                com.lumiyaviewer.lumiya.slproto.inventory
                        .SLInventoryEntry folder =
                        issuerFolder9202(objectId);
                String path = folder == null ? null
                        : sharedFolderPath9202(folder);
                return path == null ? "" : path;
            }
            /* Option: wearable layer, attachment point,
             * or a specific attachment UUID. */
            boolean matched = false;
            for (Object o : getModules()
                    .getAvatarAppearance().getWornItems()) {
                com.lumiyaviewer.lumiya.slproto.modules
                        .SLAvatarAppearance.WornItem worn =
                        (com.lumiyaviewer.lumiya.slproto
                                .modules.SLAvatarAppearance
                                .WornItem) o;
                boolean layerMatch = worn.getWornOnValue()
                        != null
                        && worn.getWornOnValue()
                                .getNameValue()
                                .equalsIgnoreCase(opt);
                boolean pointMatch = false;
                int pt = worn.getAttachedToValue();
                if (pt > 0 && pt < 56
                        && com.lumiyaviewer.lumiya.slproto
                                .avatar.SLAttachmentPoint
                                .attachmentPoints[pt]
                                != null) {
                    pointMatch = com.lumiyaviewer.lumiya
                            .slproto.avatar
                            .SLAttachmentPoint
                            .attachmentPoints[pt].getName()
                            .equalsIgnoreCase(opt);
                }
                if (layerMatch || pointMatch) {
                    matched = true;
                    if (worn.getItemIDValue() != null) {
                        itemIds.add(worn.getItemIDValue());
                    }
                }
            }
            if (!matched) {
                try {
                    itemIds.add(UUID.fromString(opt));
                } catch (Exception e) {
                    return "";
                }
            }
            java.util.List<String> paths =
                    new java.util.ArrayList<>();
            for (UUID itemId : itemIds) {
                com.lumiyaviewer.lumiya.slproto.inventory
                        .SLInventoryEntry entry =
                        db.findEntry(itemId);
                String path = entry == null ? null
                        : sharedPathOf9202(entry);
                if (path != null) {
                    paths.add(path);
                }
            }
            if (paths.isEmpty()) {
                return "";
            }
            if (!all) {
                return paths.get(0);
            }
            StringBuilder sb = new StringBuilder();
            for (String path : paths) {
                if (sb.length() > 0) {
                    sb.append(',');
                }
                sb.append(path);
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    public final String getInv9202(String path) {
        com.lumiyaviewer.lumiya.orm.InventoryDB db =
                inventoryDb9202();
        com.lumiyaviewer.lumiya.slproto.inventory
                .SLInventoryEntry folder =
                sharedFolder9202(path);
        if (db == null || folder == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (com.lumiyaviewer.lumiya.slproto.inventory
                .SLInventoryEntry child
                : children9202(db, folder)) {
            if (!child.isFolder || child.name == null
                    || child.name.length() == 0
                    || child.name.startsWith(".")
                    || child.name.contains("/")
                    || child.name.contains(",")
                    || child.name.contains("|")) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(child.name);
        }
        return sb.toString();
    }

    public final String getInvWorn9202(String path) {
        com.lumiyaviewer.lumiya.orm.InventoryDB db =
                inventoryDb9202();
        com.lumiyaviewer.lumiya.slproto.inventory
                .SLInventoryEntry folder =
                sharedFolder9202(path);
        if (db == null || folder == null) {
            return "";
        }
        int[] rootCounts = wornCounts9202(db, folder,
                false);
        int[] childCounts = wornCounts9202(db, folder,
                true);
        StringBuilder sb = new StringBuilder();
        sb.append('|')
                .append(Rlv9202.wornDigit(rootCounts[0],
                        rootCounts[1]))
                .append(Rlv9202.wornDigit(childCounts[0],
                        childCounts[1]));
        for (com.lumiyaviewer.lumiya.slproto.inventory
                .SLInventoryEntry child
                : children9202(db, folder)) {
            if (!child.isFolder || child.name == null
                    || child.name.startsWith(".")) {
                continue;
            }
            int[] own = wornCounts9202(db, child, false);
            int[] sub = wornCounts9202(db, child, true);
            sb.append(',').append(child.name).append('|')
                    .append(Rlv9202.wornDigit(own[0],
                            own[1]))
                    .append(Rlv9202.wornDigit(sub[0],
                            sub[1]));
        }
        return sb.toString();
    }

    /* {worn,total} for node items, or for all
     * descendant-folder items when children=true. */
    private int[] wornCounts9202(
            com.lumiyaviewer.lumiya.orm.InventoryDB db,
            com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry folder,
            boolean children) {
        java.util.List<com.lumiyaviewer.lumiya.slproto
                .inventory.SLInventoryEntry> items =
                new java.util.ArrayList<>();
        if (children) {
            for (com.lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry child
                    : children9202(db, folder)) {
                if (child.isFolder
                        && (child.name == null
                                || !child.name
                                        .startsWith("."))) {
                    collectWearable9202(db, child, true,
                            false, items, 0);
                }
            }
        } else {
            collectWearable9202(db, folder, false, false,
                    items, 0);
        }
        int worn = 0;
        for (com.lumiyaviewer.lumiya.slproto.inventory
                .SLInventoryEntry item : items) {
            if (isWornEntry9202(item)) {
                worn++;
            }
        }
        return new int[]{worn, items.size()};
    }

    /* ---- distance modifiers ---- */
    public final float fartouchDist9202() {
        return Rlv9202.modifierMin("fartouch", 1.5f);
    }

    public final float tplocalDist9202() {
        return Rlv9202.modifierMin("tplocal", 1.5f);
    }

    public final float sittpDist9202() {
        return Rlv9202.modifierMin("sittp", 1.5f);
    }

    private float distanceToAvatar9202(UUID uuid) {
        try {
            com.lumiyaviewer.lumiya.slproto.types
                    .ImmutableVector pos = getModules()
                    .getAvatarControl().getAgentPosition()
                    .getImmutablePosition();
            if (pos == null || uuid == null) {
                return -1.0f;
            }
            for (Object o : getModules().getAvatarControl()
                    .nearbyObjects9201()) {
                com.lumiyaviewer.lumiya.slproto.objects
                        .SLObjectInfo info =
                        (com.lumiyaviewer.lumiya.slproto
                                .objects.SLObjectInfo) o;
                if (uuid.equals(info.getId())) {
                    return pos.getDistanceTo(
                            info.getAbsolutePosition());
                }
            }
        } catch (Exception ignored) {
        }
        return -1.0f;
    }

    private boolean imDistanceOk9202(String behaviour,
            UUID uuid) {
        float min = Rlv9202.modifierMax(
                behaviour + "distmin", Float.MAX_VALUE);
        float max = Rlv9202.modifierMin(
                behaviour + "distmax", Float.MAX_VALUE);
        if (!Rlv9202.hasModifier(behaviour + "distmin")
                && !Rlv9202.hasModifier(
                        behaviour + "distmax")) {
            return true;
        }
        /* Firestorm defaults are F32_MAX for both;
         * an unset side is unbounded. */
        float effMin = Rlv9202.hasModifier(
                behaviour + "distmin") ? min : 0.0f;
        float effMax = Rlv9202.hasModifier(
                behaviour + "distmax") ? max
                : Float.MAX_VALUE;
        return Rlv9202.imDistanceAllowed(
                distanceToAvatar9202(uuid), effMin, effMax);
    }

    /* ---- vision / environment / misc gates ---- */
    public final boolean canShowSelf9202() {
        return allowed9201(RLVRestrictionType.showself);
    }

    public final boolean canShowLoc9202() {
        return allowed9201(RLVRestrictionType.showloc);
    }

    public final boolean canShowNearby9202() {
        return allowed9201(RLVRestrictionType.shownearby);
    }

    public final boolean canChangeEnv9202() {
        return allowed9201(RLVRestrictionType.setenv);
    }

    public final boolean canSetDebug9202() {
        return allowed9201(RLVRestrictionType.setdebug);
    }

    public final boolean canAcceptPermission9202() {
        return allowed9201(
                RLVRestrictionType.acceptpermission);
    }

    public final boolean allowIdle9202() {
        return allowed9201(RLVRestrictionType.allowidle);
    }

    public final boolean camLocked9202() {
        return isEnabled9199()
                && !this.restrictions.isAllowed(
                        RLVRestrictionType.setcam, "", null);
    }

    public final boolean camMouselookLocked9202() {
        return isEnabled9199()
                && !this.restrictions.isAllowed(
                        RLVRestrictionType.setcam_mouselook,
                        "", null);
    }

    public final boolean standTpActive9202() {
        return isEnabled9199()
                && !this.restrictions.isAllowed(
                        RLVRestrictionType.standtp, "", null);
    }

    /* @permissive=n: exceptions to strict
     * behaviours count only when every issuer who
     * restricted the behaviour also granted the
     * exception. Phoenix stores exception targets
     * per issuer in the restriction map, so for a
     * TargetSpecifiesException behaviour the map
     * is: "" -> restrictors, target -> issuers who
     * named that exception. Strict check: the
     * exception issuer set must cover all
     * restrictors. Returns true when allowed. */
    public final boolean strictExceptionOk9202(
            RLVRestrictionType type, String target) {
        if (!isEnabled9199()) {
            return true;
        }
        String t = target == null ? "" : target
                .toLowerCase(java.util.Locale.ROOT);
        java.util.Set<String> targets = this.restrictions
                .getTargetsForRestriction(type);
        if (targets == null || !targets.contains("")) {
            return this.restrictions.isAllowed(type,
                    t, null);
        }
        if (t.isEmpty()) {
            return false;
        }
        java.util.Set<UUID> restrictors = this
                .restrictions.issuersFor9202(type, "");
        java.util.Set<UUID> granters = this
                .restrictions.issuersFor9202(type, t);
        if (granters.isEmpty()) {
            return false;
        }
        boolean permissiveRestricted =
                !this.restrictions.isAllowed(
                        RLVRestrictionType.permissive, "",
                        null);
        if (!permissiveRestricted
                || !Rlv9202.hasStrict(type.toString())) {
            return true;
        }
        /* Firestorm: under @permissive=n a strict
         * exception counts only if every issuer
         * who restricted the behaviour also
         * granted this exception. */
        return granters.containsAll(restrictors);
    }

    /* ---- chat volume ---- */
    public final boolean canChatVolume9202(int type) {
        if (!isEnabled9199()) {
            return true;
        }
        boolean ok;
        if (type == 0) {
            ok = this.restrictions.isAllowed(
                    RLVRestrictionType.chatwhisper, "",
                    null);
        } else if (type == 2) {
            ok = this.restrictions.isAllowed(
                    RLVRestrictionType.chatshout, "",
                    null);
        } else {
            ok = this.restrictions.isAllowed(
                    RLVRestrictionType.chatnormal, "",
                    null);
        }
        if (!ok) {
            Rlv9202.chatVolumeBlocked9202++;
            Perf9199.parityBlocked9201++;
        }
        return ok && this.restrictions.isAllowed(
                RLVRestrictionType.sendchat, "", null);
    }

    /* ---- adjustheight / getheightoffset ---- */
    public final void adjustHeight9202(String option) {
        try {
            float currentPelvisToFoot = 1.0f;
            try {
                /* Phoenix exposes no pelvisToFoot to
                 * RLV; agent height/2 is the honest
                 * approximation for the multi-token
                 * form (single-token cm form is
                 * exact). */
                java.lang.reflect.Method m = getModules()
                        .getAvatarAppearance().getClass()
                        .getDeclaredMethod("getAgentHeight");
                m.setAccessible(true);
                Object h = m.invoke(getModules()
                        .getAvatarAppearance());
                if (h instanceof Number) {
                    currentPelvisToFoot =
                            ((Number) h).floatValue() / 2.0f;
                }
            } catch (Exception ignored) {
            }
            float offset = Rlv9202.adjustHeightOffset(
                    option, currentPelvisToFoot);
            if (Float.isNaN(offset)) {
                return;
            }
            float clamped = com.lumiyaviewer.lumiya
                    .slproto.avatar.HoverHeight
                    .clampOffset(offset);
            UUID agent = getAgentCircuit().getAgentUUID();
            com.lumiyaviewer.lumiya.slproto.avatar
                    .HoverHeight.setHoverOffset(agent,
                            clamped);
            String key = com.lumiyaviewer.lumiya.slproto
                    .avatar.HoverHeight.prefKey(agent);
            if (key != null) {
                com.lumiyaviewer.lumiya.LumiyaApp.INSTANCE
                        .getDefaultSharedPreferences()
                        .edit().putFloat(key, clamped)
                        .apply();
            }
            Rlv9202.heightAdjust9202++;
        } catch (Exception e) {
            Debug.Warning(e);
        }
    }

    public final String heightOffsetReply9202() {
        float offset = com.lumiyaviewer.lumiya.slproto
                .avatar.HoverHeight.hoverOffset(
                        getAgentCircuit().getAgentUUID());
        return String.format(java.util.Locale.ROOT,
                "%.2f", offset * 100.0f);
    }

    /* ---- standtp ---- */
    public final void noteForceSit9202() {
        if (!standTpActive9202()) {
            return;
        }
        try {
            if (getModules().getAvatarControl()
                    .sittingOnLocalId9201() > 0) {
                return;
            }
            com.lumiyaviewer.lumiya.slproto.types
                    .ImmutableVector pos = getModules()
                    .getAvatarControl().getAgentPosition()
                    .getImmutablePosition();
            if (pos != null) {
                Rlv9202.standTpSource9202 = new float[]{
                        pos.x, pos.y, pos.z};
            }
        } catch (Exception ignored) {
        }
    }

    public final void noteStand9202() {
        float[] source = Rlv9202.standTpSource9202;
        if (source == null || !standTpActive9202()) {
            Rlv9202.standTpSource9202 = null;
            return;
        }
        Rlv9202.standTpSource9202 = null;
        Rlv9202.standTp9202++;
        final LLVector3 dest = new LLVector3(source[0],
                source[1], source[2]);
        /* Postpone past the stand cleanup, as
         * Firestorm does (next idle tick). */
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(500);
                } catch (Exception ignored) {
                }
                try {
                    getAgentCircuit()
                            .TeleportToGlobalPosition(dest);
                } catch (Exception ignored) {
                }
            }
        }).start();
    }

    private void noteDistanceModifier9202(UUID uuid,
            String behaviour, String param,
            String option) {
        try {
            boolean add = "n".equals(param)
                    || "add".equals(param);
            boolean rem = "y".equals(param)
                    || "rem".equals(param);
            if (!add && !rem) {
                return;
            }
            String opt = option == null ? ""
                    : option.trim();
            if ("fartouch".equals(behaviour)
                    || "touchfar".equals(behaviour)
                    || "tplocal".equals(behaviour)
                    || "sittp".equals(behaviour)) {
                String key = "touchfar".equals(behaviour)
                        ? "fartouch" : behaviour;
                if (rem) {
                    Rlv9202.removeModifier(key, uuid);
                } else if (opt.length() > 0) {
                    Rlv9202.setModifier(key, uuid,
                            Float.parseFloat(opt));
                }
            } else if ("recvim".equals(behaviour)
                    || "sendim".equals(behaviour)
                    || "startim".equals(behaviour)) {
                if (rem) {
                    Rlv9202.removeModifier(
                            behaviour + "distmin", uuid);
                    Rlv9202.removeModifier(
                            behaviour + "distmax", uuid);
                } else if (opt.length() > 0) {
                    String[] parts = opt.split(";", -1);
                    if (parts.length >= 1
                            && parts[0].trim().length()
                                    > 0) {
                        Rlv9202.setModifier(behaviour
                                + "distmin", uuid,
                                Float.parseFloat(
                                        parts[0].trim()));
                    }
                    if (parts.length >= 2
                            && parts[1].trim().length()
                                    > 0) {
                        Rlv9202.setModifier(behaviour
                                + "distmax", uuid,
                                Float.parseFloat(
                                        parts[1].trim()));
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    public final SLModules getModules() {
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        return modules;
    }

    public final RLVRestrictions getRestrictions() {
        return this.restrictions;
    }

    public final boolean onIncomingChat(ChatFromSimulator chatFromSimulator) {
        Intrinsics.checkNotNullParameter(chatFromSimulator, "chatFromSimulator");
        if (chatFromSimulator.ChatData_Field.SourceType != 2 || chatFromSimulator.ChatData_Field.ChatType != 8) {
            return false;
        }
        SLMessage.Companion companion = SLMessage.INSTANCE;
        byte[] bArr = chatFromSimulator.ChatData_Field.Message;
        Intrinsics.checkNotNull(bArr);
        String stringFromVariableUTF = companion.stringFromVariableUTF(bArr);
        if (!KtTextDefaults.startsWith$default(stringFromVariableUTF, "@", false, 2, (Object) null)) {
            return false;
        }
        UUID uuid = chatFromSimulator.ChatData_Field.SourceID;
        if (isEnabled9199()) {
            String strSubstring = stringFromVariableUTF.substring(1);
            Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
            handleRLVCommands(uuid, strSubstring);
        } else if (!this.RLVEnablingOffered) {
            this.RLVEnablingOffered = true;
            this.RLVEnablingUUID = uuid;
            String strSubstring2 = stringFromVariableUTF.substring(1);
            Intrinsics.checkNotNullExpressionValue(strSubstring2, "substring(...)");
            this.RLVEnablingCommand = strSubstring2;
            offerRLVEnable(chatFromSimulator);
        }
        return true;
    }

    public final boolean onIncomingIM(ImprovedInstantMessage improvedInstantMessage) {
        Intrinsics.checkNotNullParameter(improvedInstantMessage, "improvedInstantMessage");
        if (!isEnabled9199()) {
            return false;
        }
        int i = improvedInstantMessage.MessageBlock_Field.Dialog;
        SLMessage.Companion companion = SLMessage.INSTANCE;
        byte[] bArr = improvedInstantMessage.MessageBlock_Field.FromAgentName;
        Intrinsics.checkNotNull(bArr);
        String stringFromVariableOEM = companion.stringFromVariableOEM(bArr);
        SLMessage.Companion companion2 = SLMessage.INSTANCE;
        byte[] bArr2 = improvedInstantMessage.MessageBlock_Field.Message;
        Intrinsics.checkNotNull(bArr2);
        String stringFromVariableUTF = companion2.stringFromVariableUTF(bArr2);
        Debug.Printf("IM: type %d from '%s' text '%s'", Integer.valueOf(i), stringFromVariableOEM, stringFromVariableUTF);
        if (i != 0 || !StringsKt.equals(stringFromVariableUTF, "@version", true)) {
            return false;
        }
        SLAgentCircuit agentCircuit = getAgentCircuit();
        UUID uuid = improvedInstantMessage.AgentData_Field.AgentID;
        Intrinsics.checkNotNull(uuid);
        agentCircuit.SendInstantMessage(uuid, RLVCmdVersion.INSTANCE.getManualVersionReply());
        return true;
    }

    public final boolean onSendLocalChat(int i, String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        if (!isEnabled9199()) {
            return true;
        }
        if (i == 0) {
            boolean emote9201 = str.startsWith("/me ")
                    || str.equals("/me");
            if (emote9201) {
                /* BUILD 9.201: @emote=n blocks emotes;
                 * @rediremote:<chan> copies them. */
                java.util.Set<String> redir = this
                        .restrictions
                        .getTargetsForRestriction(
                                RLVRestrictionType
                                        .rediremote);
                if (redir != null) {
                    for (String target : redir) {
                        try {
                            sayOnChannel(Integer.parseInt(
                                    target), str);
                        } catch (NumberFormatException e) {
                            Debug.Warning(e);
                        }
                    }
                }
                return this.restrictions.isAllowed(
                        RLVRestrictionType.emote, "", null);
            }
            if (!KtTextDefaults.startsWith$default(str, "/", false, 2, (Object) null)) {
                Set<String> targetsForRestriction = this.restrictions.getTargetsForRestriction(RLVRestrictionType.redirchat);
                if (targetsForRestriction != null) {
                    for (String target : targetsForRestriction) {
                        try {
                            int parseInt = Integer.parseInt(target);
                            ChatFromViewer chatFromViewer = new ChatFromViewer();
                            chatFromViewer.AgentData_Field.AgentID = getCircuitInfoField().agentID;
                            chatFromViewer.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
                            chatFromViewer.ChatData_Field.Channel = parseInt;
                            chatFromViewer.ChatData_Field.Type = 1;
                            chatFromViewer.ChatData_Field.Message = SLMessage.INSTANCE.stringToVariableUTF(str);
                            chatFromViewer.setReliable(true);
                            SendMessage(chatFromViewer);
                        } catch (NumberFormatException e) {
                            Debug.Warning(e);
                        }
                    }
                }
                /* BUILD 9.201: @chatnormal=n blocks
                 * normal-volume chat (the only volume
                 * Phoenix sends). */
                if (!this.restrictions.isAllowed(RLVRestrictionType.sendchat, "", null)
                        || !this.restrictions.isAllowed(RLVRestrictionType.chatnormal, "", null)) {
                    return false;
                }
            }
        } else if (!this.restrictions.isAllowed(RLVRestrictionType.sendchannel, Integer.toString(i), null)) {
            /* BUILD 9.201: @sendchannel_except:<chan>
             * re-allows one channel. */
            java.util.Set<String> except = this
                    .restrictions.getTargetsForRestriction(
                            RLVRestrictionType
                                    .sendchannelexcept);
            if (except == null || !except.contains(
                    Integer.toString(i))) {
                return false;
            }
        }
        return true;
    }

    public final void sayOnChannel(int i, String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        Debug.Printf("RLV reply (%d): '%s'", Integer.valueOf(i), str);
        ChatFromViewer chatFromViewer = new ChatFromViewer();
        chatFromViewer.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        chatFromViewer.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        chatFromViewer.ChatData_Field.Channel = i;
        chatFromViewer.ChatData_Field.Type = 1;
        chatFromViewer.ChatData_Field.Message = SLMessage.INSTANCE.stringToVariableUTF(str);
        chatFromViewer.setReliable(true);
        SendMessage(chatFromViewer);
    }

    public final void teleportToGlobalPos(UUID uuid, LLVector3 vector3) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        if (isEnabled9199() && this.restrictions.isAllowed(RLVRestrictionType.tploc, "", null, uuid)) {
            getAgentCircuit().TeleportToGlobalPosition(vector3);
        }
    }
}
