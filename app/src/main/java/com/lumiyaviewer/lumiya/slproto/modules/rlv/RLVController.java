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
        RLVCommands command = RLVCommands.INSTANCE.getCommand(str);
        if (command == null || (handler = command.getHandler()) == null) {
            return;
        }
        Intrinsics.checkNotNull(uuid);
        handler.Handle(this, uuid, command, str2, str3);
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
        return isEnabled9199() && this.restrictions.isAllowed(RLVRestrictionType.accepttp, uuid.toString(), null);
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
        return !isEnabled9199() || KtTextDefaults.startsWith$default(str, "/", false, 2, (Object) null) || this.restrictions.isAllowed(RLVRestrictionType.recvchat, uuid.toString(), null);
    }

    public final boolean canRecvIM(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        return !isEnabled9199() || this.restrictions.isAllowed(RLVRestrictionType.recvim, uuid.toString(), null);
    }

    public final boolean canSendIM(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        return !isEnabled9199() || this.restrictions.isAllowed(RLVRestrictionType.sendim, uuid.toString(), null);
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
        return !isEnabled9199() || this.restrictions.isAllowed(RLVRestrictionType.tplure, uuid.toString(), null);
    }

    public final boolean canViewNotecard() {
        return !isEnabled9199() || this.restrictions.isAllowed(RLVRestrictionType.viewnote, "", null);
    }

    public final boolean canWearItem(SLWearableType wearableType) {
        Intrinsics.checkNotNullParameter(wearableType, "wearableType");
        return !isEnabled9199() || this.restrictions.isAllowed(RLVRestrictionType.addoutfit, wearableType.getNameValue(), null);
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
                if (!this.restrictions.isAllowed(RLVRestrictionType.sendchat, "", null)) {
                    return false;
                }
            }
        } else if (!this.restrictions.isAllowed(RLVRestrictionType.sendchannel, Integer.toString(i), null)) {
            return false;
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
