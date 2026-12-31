package com.lumiyaviewer.lumiya.slproto.modules.rlv;

import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdAcceptTeleport;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdAddAttach;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdRemAttach;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdAddOutfit;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdClear;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdDetach;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdEditObjects;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdGetAttach;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdGetOutfit;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdGetStatus;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdRecvChat;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdRecvIM;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdRedirChat;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdRemoveOutfit;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdRezObjects;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdSendChannel;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdSendChat;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdSendIM;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdShowInventory;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdSit;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdTeleportLandmark;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdTeleportLocation;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdTeleportLure;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdTeleportSit;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdTeleportTo;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdUnsit;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdVersion;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdViewNotecard;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdRecvChatFrom;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdRecvIMFrom;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdSendIMTo;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdStartIM;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdStartIMTo;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdEmote;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdRecvEmote;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdRecvEmoteFrom;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdRedirEmote;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdChatNormal;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdSendChannelExcept;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdViewScript;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdViewTexture;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdBuy;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdPay;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdJump;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdAlwaysRun;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdTempRun;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdTpLocal;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdTpRequest;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdAcceptTpRequest;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdShowMinimap;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdShowWorldmap;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdShowNames;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdShowHoverTextAll;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdShowHoverTextWorld;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdShowHoverTextHud;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdTouchAll;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdTouchWorld;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdTouchHud;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdTouchAttach;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdTouchAttachSelf;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdTouchAttachOther;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdTouchMe;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdInteract;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdFarTouch;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdEditObj;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdEditAttach;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdEditWorld;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdShare;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdSendGesture;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdDetachMe;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdFly;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdSitGround;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdSetGroup;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdNotify;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmdGetNames9201;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.commands.RLVCmd9202;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: RLVCommands.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0011\n\u0002\b\u001f\b\u0086\u0081\u0002\u0018\u0000 &2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001&B\u0017\b\u0002\u0012\u000e\u0010\u0002\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u00040\u0003¢\u0006\u0002\u0010\u0005J\b\u0010\u0006\u001a\u0004\u0018\u00010\u0004J\u0011\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00000\b¢\u0006\u0002\u0010\tR\u0016\u0010\u0002\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u00040\u0003X\u0082\u0004¢\u0006\u0002\n\u0000j\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012j\u0002\b\u0013j\u0002\b\u0014j\u0002\b\u0015j\u0002\b\u0016j\u0002\b\u0017j\u0002\b\u0018j\u0002\b\u0019j\u0002\b\u001aj\u0002\b\u001bj\u0002\b\u001cj\u0002\b\u001dj\u0002\b\u001ej\u0002\b\u001fj\u0002\b j\u0002\b!j\u0002\b\"j\u0002\b#j\u0002\b$j\u0002\b%¨\u0006'"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVCommands;", "", "handler", "Ljava/lang/Class;", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVCommand;", "(Ljava/lang/String;ILjava/lang/Class;)V", "getHandler", "valuesCustom", "", "()[Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVCommands;", "version", "versionnew", "versionnum", "clear", "detach", "sendchat", "recvchat", "sendim", "recvim", "tplm", "tploc", "sittp", "tplure", "tpto", "accepttp", "showinv", "viewnote", "edit", "rez", "unsit", "sit", "remoutfit", "getoutfit", "addoutfit", "getattach", "getstatus", "sendchannel", "redirchat", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum RLVCommands {
    version(RLVCmdVersion.class),
    versionnew(RLVCmdVersion.class),
    versionnum(RLVCmdVersion.class),
    clear(RLVCmdClear.class),
    detach(RLVCmdDetach.class),
    sendchat(RLVCmdSendChat.class),
    recvchat(RLVCmdRecvChat.class),
    sendim(RLVCmdSendIM.class),
    recvim(RLVCmdRecvIM.class),
    tplm(RLVCmdTeleportLandmark.class),
    tploc(RLVCmdTeleportLocation.class),
    sittp(RLVCmdTeleportSit.class),
    tplure(RLVCmdTeleportLure.class),
    tpto(RLVCmdTeleportTo.class),
    accepttp(RLVCmdAcceptTeleport.class),
    showinv(RLVCmdShowInventory.class),
    viewnote(RLVCmdViewNotecard.class),
    edit(RLVCmdEditObjects.class),
    rez(RLVCmdRezObjects.class),
    unsit(RLVCmdUnsit.class),
    sit(RLVCmdSit.class),
    remoutfit(RLVCmdRemoveOutfit.class),
    getoutfit(RLVCmdGetOutfit.class),
    addoutfit(RLVCmd9202.class),
    getattach(RLVCmdGetAttach.class),
    getstatus(RLVCmdGetStatus.class),
    sendchannel(RLVCmdSendChannel.class),
    redirchat(RLVCmdRedirChat.class),
    /* BUILD 9.200: lock all attachments. */
    remattach(RLVCmdRemAttach.class),
    addattach(RLVCmdAddAttach.class),
    /* BUILD 9.201 parity batch. */
    recvchatfrom(RLVCmdRecvChatFrom.class),
    recvimfrom(RLVCmdRecvIMFrom.class),
    sendimto(RLVCmdSendIMTo.class),
    startim(RLVCmdStartIM.class),
    startimto(RLVCmdStartIMTo.class),
    emote(RLVCmdEmote.class),
    recvemote(RLVCmdRecvEmote.class),
    recvemotefrom(RLVCmdRecvEmoteFrom.class),
    rediremote(RLVCmdRedirEmote.class),
    chatnormal(RLVCmdChatNormal.class),
    sendchannelexcept(RLVCmdSendChannelExcept.class),
    viewscript(RLVCmdViewScript.class),
    viewtexture(RLVCmdViewTexture.class),
    buy(RLVCmdBuy.class),
    pay(RLVCmdPay.class),
    jump(RLVCmdJump.class),
    alwaysrun(RLVCmdAlwaysRun.class),
    temprun(RLVCmdTempRun.class),
    tplocal(RLVCmdTpLocal.class),
    tprequest(RLVCmdTpRequest.class),
    accepttprequest(RLVCmdAcceptTpRequest.class),
    showminimap(RLVCmdShowMinimap.class),
    showworldmap(RLVCmdShowWorldmap.class),
    shownames(RLVCmdShowNames.class),
    showhovertextall(RLVCmdShowHoverTextAll.class),
    showhovertextworld(RLVCmdShowHoverTextWorld.class),
    showhovertexthud(RLVCmdShowHoverTextHud.class),
    touchall(RLVCmdTouchAll.class),
    touchworld(RLVCmdTouchWorld.class),
    touchhud(RLVCmdTouchHud.class),
    touchattach(RLVCmdTouchAttach.class),
    touchattachself(RLVCmdTouchAttachSelf.class),
    touchattachother(RLVCmdTouchAttachOther.class),
    touchme(RLVCmdTouchMe.class),
    interact(RLVCmdInteract.class),
    fartouch(RLVCmdFarTouch.class),
    editobj(RLVCmdEditObj.class),
    editattach(RLVCmdEditAttach.class),
    editworld(RLVCmdEditWorld.class),
    share(RLVCmdShare.class),
    sendgesture(RLVCmdSendGesture.class),
    detachme(RLVCmdDetachMe.class),
    fly(RLVCmdFly.class),
    sitground(RLVCmdSitGround.class),
    setgroup(RLVCmdSetGroup.class),
    notify(RLVCmdNotify.class),
    getattachnames(RLVCmdGetNames9201.class),
    getaddattachnames(RLVCmdGetNames9201.class),
    getremattachnames(RLVCmdGetNames9201.class),
    getoutfitnames(RLVCmdGetNames9201.class),
    getaddoutfitnames(RLVCmdGetNames9201.class),
    getremoutfitnames(RLVCmdGetNames9201.class),
    getstatusall(RLVCmdGetNames9201.class),
    getcommand(RLVCmdGetNames9201.class),
    getgroup(RLVCmdGetNames9201.class),
    getsitid(RLVCmdGetNames9201.class),
    touchfar(RLVCmdFarTouch.class),
    sendchannel_except(RLVCmdSendChannelExcept.class),
    /* BUILD 9.202 remaining Firestorm parity:
     * shared folders, camera/effects, vision,
     * environment, chat volume, modifiers. */
    sharedwear(RLVCmd9202.class),
    sharedunwear(RLVCmd9202.class),
    unsharedwear(RLVCmd9202.class),
    unsharedunwear(RLVCmd9202.class),
    attach(RLVCmd9202.class),
    attachall(RLVCmd9202.class),
    attachover(RLVCmd9202.class),
    attachallover(RLVCmd9202.class),
    attachthis(RLVCmd9202.class),
    attachallthis(RLVCmd9202.class),
    attachthisover(RLVCmd9202.class),
    attachallthisover(RLVCmd9202.class),
    detachall(RLVCmd9202.class),
    detachthis(RLVCmd9202.class),
    detachallthis(RLVCmd9202.class),
    attachthis_except(RLVCmd9202.class),
    attachallthis_except(RLVCmd9202.class),
    detachthis_except(RLVCmd9202.class),
    detachallthis_except(RLVCmd9202.class),
    addoutfitall(RLVCmd9202.class),
    addoutfitover(RLVCmd9202.class),
    addoutfitallover(RLVCmd9202.class),
    addoutfitthis(RLVCmd9202.class),
    addoutfitallthis(RLVCmd9202.class),
    addoutfitthisover(RLVCmd9202.class),
    addoutfitallthisover(RLVCmd9202.class),
    attachoverorreplace(RLVCmd9202.class),
    attachalloverorreplace(RLVCmd9202.class),
    attachthisoverorreplace(RLVCmd9202.class),
    attachallthisoverorreplace(RLVCmd9202.class),
    findfolder(RLVCmd9202.class),
    findfolders(RLVCmd9202.class),
    getpath(RLVCmd9202.class),
    getpathnew(RLVCmd9202.class),
    getinv(RLVCmd9202.class),
    getinvworn(RLVCmd9202.class),
    setcam(RLVCmd9202.class),
    setcam_avdist(RLVCmd9202.class),
    setcam_avdistmin(RLVCmd9202.class),
    setcam_avdistmax(RLVCmd9202.class),
    setcam_origindistmin(RLVCmd9202.class),
    setcam_origindistmax(RLVCmd9202.class),
    setcam_eyeoffset(RLVCmd9202.class),
    setcam_eyeoffsetscale(RLVCmd9202.class),
    setcam_focusoffset(RLVCmd9202.class),
    setcam_fovmin(RLVCmd9202.class),
    setcam_fovmax(RLVCmd9202.class),
    setcam_mouselook(RLVCmd9202.class),
    setcam_textures(RLVCmd9202.class),
    setcam_unlock(RLVCmd9202.class),
    setcam_focus(RLVCmd9202.class),
    setcam_fov(RLVCmd9202.class),
    setcam_mode(RLVCmd9202.class),
    camavdist(RLVCmd9202.class),
    camdistmin(RLVCmd9202.class),
    camdistmax(RLVCmd9202.class),
    camtextures(RLVCmd9202.class),
    camzoommin(RLVCmd9202.class),
    camzoommax(RLVCmd9202.class),
    camunlock(RLVCmd9202.class),
    getcam_avdist(RLVCmd9202.class),
    getcam_avdistmin(RLVCmd9202.class),
    getcam_avdistmax(RLVCmd9202.class),
    getcam_fov(RLVCmd9202.class),
    getcam_fovmin(RLVCmd9202.class),
    getcam_fovmax(RLVCmd9202.class),
    getcam_textures(RLVCmd9202.class),
    setsphere(RLVCmd9202.class),
    setsphere_mode(RLVCmd9202.class),
    setsphere_origin(RLVCmd9202.class),
    setsphere_color(RLVCmd9202.class),
    setsphere_distmin(RLVCmd9202.class),
    setsphere_distmax(RLVCmd9202.class),
    setsphere_distextend(RLVCmd9202.class),
    setsphere_param(RLVCmd9202.class),
    setsphere_tween(RLVCmd9202.class),
    setsphere_valuemin(RLVCmd9202.class),
    setsphere_valuemax(RLVCmd9202.class),
    setoverlay(RLVCmd9202.class),
    setoverlay_alpha(RLVCmd9202.class),
    setoverlay_texture(RLVCmd9202.class),
    setoverlay_tint(RLVCmd9202.class),
    setoverlay_touch(RLVCmd9202.class),
    setoverlay_tween(RLVCmd9202.class),
    showself(RLVCmd9202.class),
    showselfhead(RLVCmd9202.class),
    showloc(RLVCmd9202.class),
    shownearby(RLVCmd9202.class),
    shownametags(RLVCmd9202.class),
    setenv(RLVCmd9202.class),
    setdebug(RLVCmd9202.class),
    adjustheight(RLVCmd9202.class),
    getheightoffset(RLVCmd9202.class),
    allowidle(RLVCmd9202.class),
    acceptpermission(RLVCmd9202.class),
    permissive(RLVCmd9202.class),
    standtp(RLVCmd9202.class),
    chatwhisper(RLVCmd9202.class),
    chatshout(RLVCmd9202.class);

    private final Class<? extends RLVCommand> handler;
    private static final /* synthetic */ RLVCommands[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final RLVCommands getCommand(String str) {
        return INSTANCE.getCommand(str);
    }

    public static EnumEntries<RLVCommands> getEntries() {
        return $ENTRIES;
    }

    RLVCommands(Class handler) {
        this.handler = handler;
    }

    public final RLVCommands[] valuesCustom() {
        return values();
    }

    public final RLVCommand getHandler() {
        try {
            return this.handler.newInstance();
        } catch (IllegalAccessException e) {
            return null;
        } catch (IllegalArgumentException e2) {
            return null;
        } catch (InstantiationException e3) {
            return null;
        }
    }

    /* JADX INFO: compiled from: RLVCommands.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\u0003\u001a\u0004\u0018\u00010\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVCommands$Companion;", "", "()V", "getCommand", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVCommands;", "str", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final RLVCommands getCommand(String str) {
            Intrinsics.checkNotNullParameter(str, "str");
            try {
                return RLVCommands.valueOf(str);
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
    }
}
