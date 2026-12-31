package com.lumiyaviewer.lumiya.slproto.modules.rlv;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX INFO: compiled from: RLVRestrictionType.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0011\n\u0002\b\u0017\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u001dB\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u0005\u001a\u00020\u0003J\u0011\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00000\u0007¢\u0006\u0002\u0010\bR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000j\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012j\u0002\b\u0013j\u0002\b\u0014j\u0002\b\u0015j\u0002\b\u0016j\u0002\b\u0017j\u0002\b\u0018j\u0002\b\u0019j\u0002\b\u001aj\u0002\b\u001bj\u0002\b\u001c¨\u0006\u001e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVRestrictionType;", "", "ruleMatchType", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVRestrictionType$RLVRuleMatchType;", "(Ljava/lang/String;ILcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVRestrictionType$RLVRuleMatchType;)V", "getRuleMatchType", "valuesCustom", "", "()[Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVRestrictionType;", "detach", "sendchat", "recvchat", "sendim", "recvim", "tplm", "tploc", "sittp", "tplure", "accepttp", "showinv", "viewnote", "edit", "rez", "unsit", "sit", "remoutfit", "addoutfit", "redirchat", "sendchannel", "RLVRuleMatchType", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum RLVRestrictionType {
    detach(RLVRuleMatchType.DetachSelfOrPoint),
    sendchat(RLVRuleMatchType.TargetNoExceptions),
    recvchat(RLVRuleMatchType.TargetSpecifiesException),
    sendim(RLVRuleMatchType.TargetSpecifiesException),
    recvim(RLVRuleMatchType.TargetSpecifiesException),
    tplm(RLVRuleMatchType.TargetNoExceptions),
    tploc(RLVRuleMatchType.TargetNoExceptions),
    sittp(RLVRuleMatchType.TargetNoExceptions),
    tplure(RLVRuleMatchType.TargetSpecifiesException),
    accepttp(RLVRuleMatchType.TargetSpecifiesAllowance),
    showinv(RLVRuleMatchType.TargetNoExceptions),
    viewnote(RLVRuleMatchType.TargetNoExceptions),
    edit(RLVRuleMatchType.TargetSpecifiesException),
    rez(RLVRuleMatchType.TargetNoExceptions),
    unsit(RLVRuleMatchType.TargetNoExceptions),
    sit(RLVRuleMatchType.TargetNoExceptions),
    remoutfit(RLVRuleMatchType.TargetSpecifiesRestriction),
    addoutfit(RLVRuleMatchType.TargetSpecifiesRestriction),
    redirchat(RLVRuleMatchType.TargetSpecifiesRestriction),
    sendchannel(RLVRuleMatchType.TargetSpecifiesException),
    /* BUILD 9.200: lock-all-attachments pair. */
    remattach(RLVRuleMatchType.AttachPointAllOrNamed),
    addattach(RLVRuleMatchType.AttachPointAllOrNamed),
    /* BUILD 9.201 Firestorm parity batch. */
    recvchatfrom(RLVRuleMatchType.TargetSpecifiesRestriction),
    recvimfrom(RLVRuleMatchType.TargetSpecifiesRestriction),
    sendimto(RLVRuleMatchType.TargetSpecifiesRestriction),
    startim(RLVRuleMatchType.TargetSpecifiesException),
    startimto(RLVRuleMatchType.TargetSpecifiesRestriction),
    emote(RLVRuleMatchType.TargetNoExceptions),
    recvemote(RLVRuleMatchType.TargetSpecifiesException),
    recvemotefrom(RLVRuleMatchType.TargetSpecifiesRestriction),
    rediremote(RLVRuleMatchType.TargetSpecifiesRestriction),
    chatnormal(RLVRuleMatchType.TargetNoExceptions),
    sendchannelexcept(RLVRuleMatchType.TargetSpecifiesRestriction),
    viewscript(RLVRuleMatchType.TargetNoExceptions),
    viewtexture(RLVRuleMatchType.TargetNoExceptions),
    buy(RLVRuleMatchType.TargetNoExceptions),
    pay(RLVRuleMatchType.TargetNoExceptions),
    fly(RLVRuleMatchType.TargetNoExceptions),
    jump(RLVRuleMatchType.TargetNoExceptions),
    alwaysrun(RLVRuleMatchType.TargetNoExceptions),
    temprun(RLVRuleMatchType.TargetNoExceptions),
    sitground(RLVRuleMatchType.TargetNoExceptions),
    tplocal(RLVRuleMatchType.TargetSpecifiesException),
    tprequest(RLVRuleMatchType.TargetSpecifiesException),
    accepttprequest(RLVRuleMatchType.TargetSpecifiesAllowance),
    showminimap(RLVRuleMatchType.TargetNoExceptions),
    showworldmap(RLVRuleMatchType.TargetNoExceptions),
    shownames(RLVRuleMatchType.TargetNoExceptions),
    showhovertextall(RLVRuleMatchType.TargetNoExceptions),
    showhovertextworld(RLVRuleMatchType.TargetNoExceptions),
    showhovertexthud(RLVRuleMatchType.TargetNoExceptions),
    touchall(RLVRuleMatchType.TargetNoExceptions),
    touchworld(RLVRuleMatchType.TargetSpecifiesException),
    touchhud(RLVRuleMatchType.TargetSpecifiesException),
    touchattach(RLVRuleMatchType.TargetSpecifiesException),
    touchattachself(RLVRuleMatchType.TargetNoExceptions),
    touchattachother(RLVRuleMatchType.TargetSpecifiesException),
    touchme(RLVRuleMatchType.TargetNoExceptions),
    interact(RLVRuleMatchType.TargetNoExceptions),
    fartouch(RLVRuleMatchType.TargetSpecifiesException),
    editobj(RLVRuleMatchType.TargetSpecifiesRestriction),
    editattach(RLVRuleMatchType.TargetNoExceptions),
    editworld(RLVRuleMatchType.TargetNoExceptions),
    setgroup(RLVRuleMatchType.TargetNoExceptions),
    share(RLVRuleMatchType.TargetSpecifiesException),
    sendgesture(RLVRuleMatchType.TargetNoExceptions),
    notify(RLVRuleMatchType.TargetSpecifiesRestriction),
    /* BUILD 9.202 remaining Firestorm parity. */
    sharedwear(RLVRuleMatchType.TargetNoExceptions),
    sharedunwear(RLVRuleMatchType.TargetNoExceptions),
    unsharedwear(RLVRuleMatchType.TargetNoExceptions),
    unsharedunwear(RLVRuleMatchType.TargetNoExceptions),
    attachthis(RLVRuleMatchType.TargetSpecifiesRestriction),
    detachthis(RLVRuleMatchType.TargetSpecifiesRestriction),
    attachthisexcept(RLVRuleMatchType.TargetSpecifiesRestriction),
    detachthisexcept(RLVRuleMatchType.TargetSpecifiesRestriction),
    chatwhisper(RLVRuleMatchType.TargetNoExceptions),
    chatshout(RLVRuleMatchType.TargetNoExceptions),
    setcam(RLVRuleMatchType.TargetNoExceptions),
    setcam_avdist(RLVRuleMatchType.TargetSpecifiesRestriction),
    setcam_avdistmin(RLVRuleMatchType.TargetSpecifiesRestriction),
    setcam_avdistmax(RLVRuleMatchType.TargetSpecifiesRestriction),
    setcam_origindistmin(RLVRuleMatchType.TargetSpecifiesRestriction),
    setcam_origindistmax(RLVRuleMatchType.TargetSpecifiesRestriction),
    setcam_eyeoffset(RLVRuleMatchType.TargetSpecifiesRestriction),
    setcam_eyeoffsetscale(RLVRuleMatchType.TargetSpecifiesRestriction),
    setcam_focusoffset(RLVRuleMatchType.TargetSpecifiesRestriction),
    setcam_fovmin(RLVRuleMatchType.TargetSpecifiesRestriction),
    setcam_fovmax(RLVRuleMatchType.TargetSpecifiesRestriction),
    setcam_mouselook(RLVRuleMatchType.TargetNoExceptions),
    setcam_textures(RLVRuleMatchType.TargetSpecifiesRestriction),
    setcam_unlock(RLVRuleMatchType.TargetNoExceptions),
    setsphere(RLVRuleMatchType.TargetNoExceptions),
    setoverlay(RLVRuleMatchType.TargetNoExceptions),
    setoverlay_touch(RLVRuleMatchType.TargetNoExceptions),
    showself(RLVRuleMatchType.TargetNoExceptions),
    showselfhead(RLVRuleMatchType.TargetNoExceptions),
    showloc(RLVRuleMatchType.TargetNoExceptions),
    shownearby(RLVRuleMatchType.TargetNoExceptions),
    shownametags(RLVRuleMatchType.TargetSpecifiesRestriction),
    setenv(RLVRuleMatchType.TargetNoExceptions),
    setdebug(RLVRuleMatchType.TargetNoExceptions),
    allowidle(RLVRuleMatchType.TargetNoExceptions),
    acceptpermission(RLVRuleMatchType.TargetNoExceptions),
    permissive(RLVRuleMatchType.TargetNoExceptions),
    standtp(RLVRuleMatchType.TargetNoExceptions);

    private final RLVRuleMatchType ruleMatchType;
    private static final /* synthetic */ RLVRestrictionType[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    public static EnumEntries<RLVRestrictionType> getEntries() {
        return $ENTRIES;
    }

    RLVRestrictionType(RLVRuleMatchType ruleMatchType) {
        this.ruleMatchType = ruleMatchType;
    }

    /* JADX INFO: compiled from: RLVRestrictionType.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\b\u0006\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0011\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00000\u0004¢\u0006\u0002\u0010\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\t¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVRestrictionType$RLVRuleMatchType;", "", "(Ljava/lang/String;I)V", "valuesCustom", "", "()[Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVRestrictionType$RLVRuleMatchType;", "TargetSpecifiesException", "TargetSpecifiesRestriction", "TargetNoExceptions", "TargetSpecifiesAllowance", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum RLVRuleMatchType {
        TargetSpecifiesException,
        TargetSpecifiesRestriction,
        DetachSelfOrPoint,
        AttachPointAllOrNamed,
        TargetNoExceptions,
        TargetSpecifiesAllowance;

        private static final /* synthetic */ RLVRuleMatchType[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<RLVRuleMatchType> getEntries() {
            return $ENTRIES;
        }

        public final RLVRuleMatchType[] valuesCustom() {
            return values();
        }
    }

    public final RLVRestrictionType[] valuesCustom() {
        return values();
    }

    public final RLVRuleMatchType getRuleMatchType() {
        return this.ruleMatchType;
    }
}
