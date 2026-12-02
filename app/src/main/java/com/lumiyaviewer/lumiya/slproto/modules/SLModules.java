package com.lumiyaviewer.lumiya.slproto.modules;

import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.auth.SLAuthReply;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.dispnames.SLDisplayNameFetcher;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventory;
import com.lumiyaviewer.lumiya.slproto.modules.finance.SLFinancialInfo;
import com.lumiyaviewer.lumiya.slproto.modules.groups.SLGroupManager;
import com.lumiyaviewer.lumiya.slproto.modules.mutelist.SLMuteList;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import com.lumiyaviewer.lumiya.slproto.modules.search.SLSearch;
import com.lumiyaviewer.lumiya.slproto.modules.texfetcher.SLTextureFetcher;
import com.lumiyaviewer.lumiya.slproto.modules.texuploader.SLTextureUploader;
import com.lumiyaviewer.lumiya.slproto.modules.transfer.SLTransferManager;
import com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice;
import com.lumiyaviewer.lumiya.slproto.modules.xfer.SLXferManager;
import java.util.ArrayList;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLModules.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000è\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0006\u0010h\u001a\u00020iJ\u0006\u0010j\u001a\u00020iJ\u0006\u0010k\u001a\u00020iR\u0011\u0010\t\u001a\u00020\n¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\r\u001a\u00020\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\u0011\u001a\u00020\u0012¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u0011\u0010\u0015\u001a\u00020\u0016¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0011\u0010\u0019\u001a\u00020\u001a¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001cR\u0011\u0010\u001d\u001a\u00020\u001e¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010 R\u0011\u0010!\u001a\u00020\"¢\u0006\b\n\u0000\u001a\u0004\b#\u0010$R\u0011\u0010%\u001a\u00020&¢\u0006\b\n\u0000\u001a\u0004\b'\u0010(R\u0011\u0010)\u001a\u00020*¢\u0006\b\n\u0000\u001a\u0004\b+\u0010,R\u0011\u0010-\u001a\u00020.¢\u0006\b\n\u0000\u001a\u0004\b/\u00100R\u0014\u00101\u001a\b\u0012\u0004\u0012\u00020302X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u00104\u001a\u000205¢\u0006\b\n\u0000\u001a\u0004\b6\u00107R\u0011\u00108\u001a\u000209¢\u0006\b\n\u0000\u001a\u0004\b:\u0010;R\u0011\u0010<\u001a\u00020=¢\u0006\b\n\u0000\u001a\u0004\b>\u0010?R\u0011\u0010@\u001a\u00020A¢\u0006\b\n\u0000\u001a\u0004\bB\u0010CR\u0011\u0010D\u001a\u00020E¢\u0006\b\n\u0000\u001a\u0004\bF\u0010GR\u0011\u0010H\u001a\u00020I¢\u0006\b\n\u0000\u001a\u0004\bJ\u0010KR\u0011\u0010L\u001a\u00020M¢\u0006\b\n\u0000\u001a\u0004\bN\u0010OR\u0011\u0010P\u001a\u00020Q¢\u0006\b\n\u0000\u001a\u0004\bR\u0010SR\u0011\u0010T\u001a\u00020U¢\u0006\b\n\u0000\u001a\u0004\bV\u0010WR\u0011\u0010X\u001a\u00020Y¢\u0006\b\n\u0000\u001a\u0004\bZ\u0010[R\u0011\u0010\\\u001a\u00020]¢\u0006\b\n\u0000\u001a\u0004\b^\u0010_R\u0011\u0010`\u001a\u00020a¢\u0006\b\n\u0000\u001a\u0004\bb\u0010cR\u0011\u0010d\u001a\u00020e¢\u0006\b\n\u0000\u001a\u0004\bf\u0010g¨\u0006l"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLModules;", "", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "caps", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;", "gridConnection", "Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;)V", "avatarAppearance", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarAppearance;", "getAvatarAppearance", "()Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarAppearance;", "avatarControl", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarControl;", "getAvatarControl", "()Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarControl;", "displayNameFetcher", "Lcom/lumiyaviewer/lumiya/slproto/dispnames/SLDisplayNameFetcher;", "getDisplayNameFetcher", "()Lcom/lumiyaviewer/lumiya/slproto/dispnames/SLDisplayNameFetcher;", "drawDistance", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLDrawDistance;", "getDrawDistance", "()Lcom/lumiyaviewer/lumiya/slproto/modules/SLDrawDistance;", "financialInfo", "Lcom/lumiyaviewer/lumiya/slproto/modules/finance/SLFinancialInfo;", "getFinancialInfo", "()Lcom/lumiyaviewer/lumiya/slproto/modules/finance/SLFinancialInfo;", "gesturePlayer", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLGesturePlayer;", "getGesturePlayer", "()Lcom/lumiyaviewer/lumiya/slproto/modules/SLGesturePlayer;", "gridSearch", "Lcom/lumiyaviewer/lumiya/slproto/modules/search/SLSearch;", "getGridSearch", "()Lcom/lumiyaviewer/lumiya/slproto/modules/search/SLSearch;", "groupManager", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/SLGroupManager;", "getGroupManager", "()Lcom/lumiyaviewer/lumiya/slproto/modules/groups/SLGroupManager;", "inventory", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory;", "getInventory", "()Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory;", "minimap", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap;", "getMinimap", "()Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap;", "modules", "", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "muteList", "Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/SLMuteList;", "getMuteList", "()Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/SLMuteList;", "particleSim", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLParticleSim;", "getParticleSim", "()Lcom/lumiyaviewer/lumiya/slproto/modules/SLParticleSim;", "rlvController", "Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVController;", "getRlvController", "()Lcom/lumiyaviewer/lumiya/slproto/modules/rlv/RLVController;", "soundPlayer", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer;", "getSoundPlayer", "()Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer;", "taskInventories", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLTaskInventories;", "getTaskInventories", "()Lcom/lumiyaviewer/lumiya/slproto/modules/SLTaskInventories;", "textureFetcher", "Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetcher;", "getTextureFetcher", "()Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetcher;", "textureUploader", "Lcom/lumiyaviewer/lumiya/slproto/modules/texuploader/SLTextureUploader;", "getTextureUploader", "()Lcom/lumiyaviewer/lumiya/slproto/modules/texuploader/SLTextureUploader;", "transferManager", "Lcom/lumiyaviewer/lumiya/slproto/modules/transfer/SLTransferManager;", "getTransferManager", "()Lcom/lumiyaviewer/lumiya/slproto/modules/transfer/SLTransferManager;", "userNameFetcher", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLUserNameFetcher;", "getUserNameFetcher", "()Lcom/lumiyaviewer/lumiya/slproto/modules/SLUserNameFetcher;", "userProfiles", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLUserProfiles;", "getUserProfiles", "()Lcom/lumiyaviewer/lumiya/slproto/modules/SLUserProfiles;", "voice", "Lcom/lumiyaviewer/lumiya/slproto/modules/voice/SLVoice;", "getVoice", "()Lcom/lumiyaviewer/lumiya/slproto/modules/voice/SLVoice;", "worldMap", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLWorldMap;", "getWorldMap", "()Lcom/lumiyaviewer/lumiya/slproto/modules/SLWorldMap;", "xferManager", "Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/SLXferManager;", "getXferManager", "()Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/SLXferManager;", "HandleCircuitReady", "", "HandleCloseCircuit", "HandleGlobalOptionsChange", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLModules {
    private final SLAvatarAppearance avatarAppearance;
    private final SLAvatarControl avatarControl;
    private final SLDisplayNameFetcher displayNameFetcher;
    private final SLDrawDistance drawDistance;
    private final SLFinancialInfo financialInfo;
    private final SLGesturePlayer gesturePlayer;
    private final SLSearch gridSearch;
    private final SLGroupManager groupManager;
    private final SLInventory inventory;
    private final SLMinimap minimap;
    private final List<SLModule> modules;
    private final SLMuteList muteList;
    private final SLParticleSim particleSim;
    private final RLVController rlvController;
    private final SLSoundPlayer soundPlayer;
    private final SLTaskInventories taskInventories;
    private final SLTextureFetcher textureFetcher;
    private final SLTextureUploader textureUploader;
    private final SLTransferManager transferManager;
    private final SLUserNameFetcher userNameFetcher;
    private final SLUserProfiles userProfiles;
    private final SLVoice voice;
    private final SLWorldMap worldMap;
    private final SLXferManager xferManager;

    public SLModules(SLAgentCircuit agentCircuit, SLCaps caps, SLGridConnection gridConnection) {
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        Intrinsics.checkNotNullParameter(caps, "caps");
        Intrinsics.checkNotNullParameter(gridConnection, "gridConnection");
        this.modules = new ArrayList();
        this.userNameFetcher = new SLUserNameFetcher(agentCircuit, caps);
        this.modules.add(this.userNameFetcher);
        this.gridSearch = new SLSearch(agentCircuit);
        this.modules.add(this.gridSearch);
        this.minimap = new SLMinimap(agentCircuit);
        this.modules.add(this.minimap);
        this.avatarControl = new SLAvatarControl(agentCircuit);
        this.modules.add(this.avatarControl);
        this.drawDistance = new SLDrawDistance(agentCircuit);
        this.modules.add(this.drawDistance);
        this.inventory = new SLInventory(agentCircuit, caps);
        this.modules.add(this.inventory);
        this.worldMap = new SLWorldMap(agentCircuit);
        this.modules.add(this.worldMap);
        this.transferManager = new SLTransferManager(agentCircuit);
        this.modules.add(this.transferManager);
        SLAuthReply sLAuthReply = gridConnection.authReply;
        Intrinsics.checkNotNull(sLAuthReply);
        this.textureFetcher = new SLTextureFetcher(agentCircuit, caps, sLAuthReply.agentAppearanceService);
        this.modules.add(this.textureFetcher);
        this.textureUploader = new SLTextureUploader(agentCircuit, caps);
        this.modules.add(this.textureUploader);
        this.avatarAppearance = new SLAvatarAppearance(agentCircuit, this.inventory, caps);
        this.modules.add(this.avatarAppearance);
        this.rlvController = new RLVController(agentCircuit);
        this.modules.add(this.rlvController);
        this.xferManager = new SLXferManager(agentCircuit);
        this.modules.add(this.xferManager);
        this.taskInventories = new SLTaskInventories(agentCircuit);
        this.modules.add(this.taskInventories);
        this.muteList = new SLMuteList(agentCircuit);
        this.modules.add(this.muteList);
        this.financialInfo = new SLFinancialInfo(agentCircuit);
        this.modules.add(this.financialInfo);
        this.groupManager = new SLGroupManager(agentCircuit);
        this.modules.add(this.groupManager);
        this.userProfiles = new SLUserProfiles(agentCircuit, caps);
        this.modules.add(this.userProfiles);
        this.displayNameFetcher = new SLDisplayNameFetcher(agentCircuit, caps);
        this.modules.add(this.displayNameFetcher);
        this.voice = new SLVoice(agentCircuit, caps);
        this.modules.add(this.voice);
        this.soundPlayer = new SLSoundPlayer(agentCircuit, this.avatarControl);
        this.modules.add(this.soundPlayer);
        this.gesturePlayer = new SLGesturePlayer(agentCircuit, this.avatarControl, this.soundPlayer);
        this.modules.add(this.gesturePlayer);
        this.particleSim = new SLParticleSim(agentCircuit);
        this.modules.add(this.particleSim);
    }

    public final SLUserNameFetcher getUserNameFetcher() {
        return this.userNameFetcher;
    }

    public final SLSearch getGridSearch() {
        return this.gridSearch;
    }

    public final SLMinimap getMinimap() {
        return this.minimap;
    }

    public final SLAvatarControl getAvatarControl() {
        return this.avatarControl;
    }

    public final SLDrawDistance getDrawDistance() {
        return this.drawDistance;
    }

    public final SLInventory getInventory() {
        return this.inventory;
    }

    public final SLWorldMap getWorldMap() {
        return this.worldMap;
    }

    public final SLTransferManager getTransferManager() {
        return this.transferManager;
    }

    public final SLTextureFetcher getTextureFetcher() {
        return this.textureFetcher;
    }

    public final SLTextureUploader getTextureUploader() {
        return this.textureUploader;
    }

    public final SLAvatarAppearance getAvatarAppearance() {
        return this.avatarAppearance;
    }

    public final RLVController getRlvController() {
        return this.rlvController;
    }

    public final SLXferManager getXferManager() {
        return this.xferManager;
    }

    public final SLTaskInventories getTaskInventories() {
        return this.taskInventories;
    }

    public final SLMuteList getMuteList() {
        return this.muteList;
    }

    public final SLFinancialInfo getFinancialInfo() {
        return this.financialInfo;
    }

    public final SLGroupManager getGroupManager() {
        return this.groupManager;
    }

    public final SLUserProfiles getUserProfiles() {
        return this.userProfiles;
    }

    public final SLDisplayNameFetcher getDisplayNameFetcher() {
        return this.displayNameFetcher;
    }

    public final SLVoice getVoice() {
        return this.voice;
    }

    public final SLSoundPlayer getSoundPlayer() {
        return this.soundPlayer;
    }

    public final SLGesturePlayer getGesturePlayer() {
        return this.gesturePlayer;
    }

    public final SLParticleSim getParticleSim() {
        return this.particleSim;
    }

    public final void HandleCircuitReady() {
        for (SLModule module : this.modules) {
            module.HandleCircuitReady();
        }
    }

    public final void HandleCloseCircuit() {
        for (SLModule module : this.modules) {
            module.HandleCloseCircuit();
        }
    }

    public final void HandleGlobalOptionsChange() {
        for (SLModule module : this.modules) {
            module.HandleGlobalOptionsChange();
        }
    }
}
