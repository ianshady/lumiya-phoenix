package com.lumiyaviewer.lumiya.slproto.caps;

import kotlin.text.KtTextDefaults;

import kotlin.text.KtTextDefaults;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLRequest;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import java.io.IOException;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLCaps.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0002\b\n\n\u0002\u0010\u000b\n\u0002\b\u0005\b\u0016\u0018\u0000 \u00152\u00020\u0001:\u0003\u0015\u0016\u0017B\u0005¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\u00062\u0006\u0010\n\u001a\u00020\u0006H\u0016J\u0018\u0010\u000b\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\u00062\u0006\u0010\n\u001a\u00020\u0006H\u0002J\u0012\u0010\f\u001a\u0004\u0018\u00010\u00062\u0006\u0010\r\u001a\u00020\u0005H\u0016J\u0010\u0010\u000e\u001a\u00020\u00062\u0006\u0010\r\u001a\u00020\u0005H\u0016J\n\u0010\u000f\u001a\u0004\u0018\u00010\u0006H\u0016J\n\u0010\u0010\u001a\u0004\u0018\u00010\u0006H\u0016J\u0018\u0010\u0011\u001a\u00020\u00062\u0006\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u0006H\u0002R\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;", "", "()V", "caps", "", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps$SLCapability;", "", "GetCapabilites", "", "seedURL", "capURL", "GetCapabilitesOnce", "getCapability", "capability", "getCapabilityOrThrow", "getMeshFetchURL", "getTextureFetchURL", "repairCapabilityURL", "isAgni", "", "url", "Companion", "NoSuchCapabilityException", "SLCapability", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLCaps {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final Map<SLCapability, String> caps = new EnumMap(SLCapability.class);

    @JvmStatic
    private static final String repairCapabilityURLStatic(boolean z, String str) {
        return INSTANCE.repairCapabilityURLStatic(z, str);
    }

    @JvmStatic
    public static final String repairURL(String str, String str2) {
        return INSTANCE.repairURL(str, str2);
    }

    /* JADX INFO: compiled from: SLCaps.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00060\u0001j\u0002`\u0002B\r\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps$NoSuchCapabilityException;", "Ljava/lang/Exception;", "Lkotlin/Exception;", "capability", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps$SLCapability;", "(Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps$SLCapability;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class NoSuchCapabilityException extends Exception {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public NoSuchCapabilityException(SLCapability capability) {
            super("No such capability: " + capability.name());
            Intrinsics.checkNotNullParameter(capability, "capability");
        }
    }

    /* JADX INFO: compiled from: SLCaps.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\bx\b\u0086\u0081\u0002\u0018\u0000 x2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001xB\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012j\u0002\b\u0013j\u0002\b\u0014j\u0002\b\u0015j\u0002\b\u0016j\u0002\b\u0017j\u0002\b\u0018j\u0002\b\u0019j\u0002\b\u001aj\u0002\b\u001bj\u0002\b\u001cj\u0002\b\u001dj\u0002\b\u001ej\u0002\b\u001fj\u0002\b j\u0002\b!j\u0002\b\"j\u0002\b#j\u0002\b$j\u0002\b%j\u0002\b&j\u0002\b'j\u0002\b(j\u0002\b)j\u0002\b*j\u0002\b+j\u0002\b,j\u0002\b-j\u0002\b.j\u0002\b/j\u0002\b0j\u0002\b1j\u0002\b2j\u0002\b3j\u0002\b4j\u0002\b5j\u0002\b6j\u0002\b7j\u0002\b8j\u0002\b9j\u0002\b:j\u0002\b;j\u0002\b<j\u0002\b=j\u0002\b>j\u0002\b?j\u0002\b@j\u0002\bAj\u0002\bBj\u0002\bCj\u0002\bDj\u0002\bEj\u0002\bFj\u0002\bGj\u0002\bHj\u0002\bIj\u0002\bJj\u0002\bKj\u0002\bLj\u0002\bMj\u0002\bNj\u0002\bOj\u0002\bPj\u0002\bQj\u0002\bRj\u0002\bSj\u0002\bTj\u0002\bUj\u0002\bVj\u0002\bWj\u0002\bXj\u0002\bYj\u0002\bZj\u0002\b[j\u0002\b\\j\u0002\b]j\u0002\b^j\u0002\b_j\u0002\b`j\u0002\baj\u0002\bbj\u0002\bcj\u0002\bdj\u0002\bej\u0002\bfj\u0002\bgj\u0002\bhj\u0002\bij\u0002\bjj\u0002\bkj\u0002\blj\u0002\bmj\u0002\bnj\u0002\boj\u0002\bpj\u0002\bqj\u0002\brj\u0002\bsj\u0002\btj\u0002\buj\u0002\bvj\u0002\bw¨\u0006y"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps$SLCapability;", "", "(Ljava/lang/String;I)V", "EventQueueGet", "GetTexture", "UploadBakedTexture", "FetchInventoryDescendents2", "GetDisplayNames", "UpdateNotecardAgentInventory", "NewFileAgentInventory", "CopyInventoryFromNotecard", "UpdateAvatarAppearance", "GetMesh", "UpdateNotecardTaskInventory", "UpdateScriptTask", "UpdateScriptAgent", "GroupMemberData", "HomeLocation", "ProvisionVoiceAccountRequest", "ParcelVoiceInfoRequest", "ChatSessionRequest", "AbuseCategories", "AcceptFriendship", "AcceptGroupInvite", "AgentExperiences", "AgentPreferences", "AgentProfile", "AgentState", "AttachmentResources", "AvatarPickerSearch", "AvatarRenderInfo", "CharacterProperties", "CreateInventoryCategory", "DeclineFriendship", "DeclineGroupInvite", "DirectDelivery", "DispatchOpenRegionSettings", "DispatchRegionInfo", "EnvironmentSettings", "EstateAccess", "EstateChangeInfo", "ExperiencePreferences", "ExperienceQuery", "ExtEnvironment", "FetchInventory2", "FetchLib2", "FetchLibDescendents2", "FindExperienceByName", "GetAdminExperiences", "GetCreatorExperiences", "GetExperienceInfo", "GetExperiences", "GetMetadata", "GetObjectCost", "GetObjectPhysicsData", "GroupAPIv1", "GroupExperiences", "GroupProposalBallot", "IncrementCOFVersion", "InterestList", "InventoryAPIv3", "InventoryThumbnailUpload", "IsExperienceAdmin", "IsExperienceContributor", "LSLSyntax", "LandResources", "LibraryAPIv3", "MapLayer", "MapLayerGod", "MeshUploadFlag", "ModifyMaterialParams", "ModifyRegion", "NavMeshGenerationStatus", "ObjectAnimation", "ObjectMedia", "ObjectMediaNavigate", "ObjectNavMeshProperties", "ParcelPropertiesUpdate", "ProductInfoRequest", "ReadOfflineMsgs", "RegionExperiences", "RegionObjects", "RegionSchedule", "RemoteParcelRequest", "RenderMaterials", "RequestTaskInventory", "RequestTextureDownload", "ResourceCostSelected", "RetrieveNavMeshSrc", "SearchStatRequest", "SearchStatTracking", "SendPostcard", "SendUserReport", "SendUserReportWithScreenshot", "ServerReleaseNotes", "SetDisplayName", "SimConsoleAsync", "SimulatorFeatures", "StartGroupProposal", "TerrainNavMeshProperties", "TextureStats", "UntrustedSimulatorMessage", "UpdateAgentInformation", "UpdateAgentLanguage", "UpdateExperience", "UpdateGestureAgentInventory", "UpdateGestureTaskInventory", "UpdateMaterialAgentInventory", "UpdateMaterialTaskInventory", "UpdateSettingsAgentInventory", "UpdateSettingsTaskInventory", "UploadAgentProfileImage", "UserInfo", "ViewerAsset", "ViewerBenefits", "ViewerMetrics", "ViewerStartAuction", "ViewerStats", "VoiceSignalingRequest", "GetMesh2", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum SLCapability {
        EventQueueGet,
        GetTexture,
        UploadBakedTexture,
        FetchInventoryDescendents2,
        GetDisplayNames,
        UpdateNotecardAgentInventory,
        NewFileAgentInventory,
        CopyInventoryFromNotecard,
        UpdateAvatarAppearance,
        GetMesh,
        UpdateNotecardTaskInventory,
        UpdateScriptTask,
        UpdateScriptAgent,
        GroupMemberData,
        HomeLocation,
        ProvisionVoiceAccountRequest,
        ParcelVoiceInfoRequest,
        ChatSessionRequest,
        AbuseCategories,
        AcceptFriendship,
        AcceptGroupInvite,
        AgentExperiences,
        AgentPreferences,
        AgentProfile,
        AgentState,
        AttachmentResources,
        AvatarPickerSearch,
        AvatarRenderInfo,
        CharacterProperties,
        CreateInventoryCategory,
        DeclineFriendship,
        DeclineGroupInvite,
        DirectDelivery,
        DispatchOpenRegionSettings,
        DispatchRegionInfo,
        EnvironmentSettings,
        EstateAccess,
        EstateChangeInfo,
        ExperiencePreferences,
        ExperienceQuery,
        ExtEnvironment,
        FetchInventory2,
        FetchLib2,
        FetchLibDescendents2,
        FindExperienceByName,
        GetAdminExperiences,
        GetCreatorExperiences,
        GetExperienceInfo,
        GetExperiences,
        GetMetadata,
        GetObjectCost,
        GetObjectPhysicsData,
        GroupAPIv1,
        GroupExperiences,
        GroupProposalBallot,
        IncrementCOFVersion,
        InterestList,
        InventoryAPIv3,
        InventoryThumbnailUpload,
        IsExperienceAdmin,
        IsExperienceContributor,
        LSLSyntax,
        LandResources,
        LibraryAPIv3,
        MapLayer,
        MapLayerGod,
        MeshUploadFlag,
        ModifyMaterialParams,
        ModifyRegion,
        NavMeshGenerationStatus,
        ObjectAnimation,
        ObjectMedia,
        ObjectMediaNavigate,
        ObjectNavMeshProperties,
        ParcelPropertiesUpdate,
        ProductInfoRequest,
        ReadOfflineMsgs,
        RegionExperiences,
        RegionObjects,
        RegionSchedule,
        RemoteParcelRequest,
        RenderMaterials,
        RequestTaskInventory,
        RequestTextureDownload,
        ResourceCostSelected,
        RetrieveNavMeshSrc,
        SearchStatRequest,
        SearchStatTracking,
        SendPostcard,
        SendUserReport,
        SendUserReportWithScreenshot,
        ServerReleaseNotes,
        SetDisplayName,
        SimConsoleAsync,
        SimulatorFeatures,
        StartGroupProposal,
        TerrainNavMeshProperties,
        TextureStats,
        UntrustedSimulatorMessage,
        UpdateAgentInformation,
        UpdateAgentLanguage,
        UpdateExperience,
        UpdateGestureAgentInventory,
        UpdateGestureTaskInventory,
        UpdateMaterialAgentInventory,
        UpdateMaterialTaskInventory,
        UpdateSettingsAgentInventory,
        UpdateSettingsTaskInventory,
        UploadAgentProfileImage,
        UserInfo,
        ViewerAsset,
        ViewerBenefits,
        ViewerMetrics,
        ViewerStartAuction,
        ViewerStats,
        VoiceSignalingRequest,
        GetMesh2;

        private static final /* synthetic */ SLCapability[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        public static EnumEntries<SLCapability> getEntries() {
            return $ENTRIES;
        }

        @JvmStatic
        public static final SLCapability[] valuesCustom() {
            return INSTANCE.valuesCustom();
        }

        /* JADX INFO: compiled from: SLCaps.kt */
        @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps$SLCapability$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps$SLCapability;", "()[Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps$SLCapability;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final SLCapability[] valuesCustom() {
                return SLCapability.values();
            }
        }
    }

    private final void GetCapabilitesOnce(String seedURL, String capURL) throws IOException, LLSDException {
        boolean isAgni;
        try {
            isAgni = Intrinsics.areEqual(new URL(seedURL).getHost(), "login.agni.lindenlab.com");
        } catch (Exception e) {
            Debug.Warning(e);
            isAgni = false;
        }
        String repairedCapURL = repairCapabilityURL(isAgni, capURL);
        LLSDXMLRequest request = new LLSDXMLRequest();
        LLSDArray capArray = new LLSDArray();
        for (SLCapability sLCapability : SLCapability.values()) {
            capArray.add(new LLSDString(sLCapability.name()));
        }
        LLSDNode response = request.PerformRequest(repairedCapURL, capArray);
        for (SLCapability capability : SLCapability.values()) {
            if (response.keyExists(capability.name())) {
                String repaired = repairCapabilityURL(isAgni, response.byKey(capability.name()).asString());
                this.caps.put(capability, repaired);
                Debug.Log("GetCapabilities: " + capability.name() + " = " + repaired);
            } else {
                Debug.Log("GetCapabilities: " + capability.name() + " not supported");
            }
        }
    }

    private final String repairCapabilityURL(boolean isAgni, String url) {
        if (!isAgni) {
            return url;
        }
        try {
            String host = new URL(url).getHost();
            Intrinsics.checkNotNull(host);
            if (!KtTextDefaults.contains$default((CharSequence) host, (CharSequence) ".", false, 2, (Object) null) && KtTextDefaults.startsWith$default(host, "sim", false, 2, (Object) null)) {
                String repaired = KtTextDefaults.replace$default(url, host, host + ".agni.lindenlab.com", false, 4, (Object) null);
                Debug.Printf("Repaired capability URL to %s", repaired);
                return repaired;
            }
            return url;
        } catch (Exception e) {
            Debug.Warning(e);
            return url;
        }
    }

    public void GetCapabilites(String seedURL, String capURL) {
        Intrinsics.checkNotNullParameter(seedURL, "seedURL");
        Intrinsics.checkNotNullParameter(capURL, "capURL");
        for (int i = 0; i < 1; i++) {
            try {
                GetCapabilitesOnce(seedURL, capURL);
                return;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public String getCapability(SLCapability capability) {
        Intrinsics.checkNotNullParameter(capability, "capability");
        return this.caps.get(capability);
    }

    public String getTextureFetchURL() {
        String url = this.caps.get(SLCapability.ViewerAsset);
        return url == null ? this.caps.get(SLCapability.GetTexture) : url;
    }

    public String getMeshFetchURL() {
        String url = this.caps.get(SLCapability.ViewerAsset);
        if (url == null) {
            url = this.caps.get(SLCapability.GetMesh2);
        }
        return url == null ? this.caps.get(SLCapability.GetMesh) : url;
    }

    public String getCapabilityOrThrow(SLCapability capability) throws NoSuchCapabilityException {
        Intrinsics.checkNotNullParameter(capability, "capability");
        String str = this.caps.get(capability);
        if (str != null) {
            return str;
        }
        throw new NoSuchCapabilityException(capability);
    }

    /* JADX INFO: compiled from: SLCaps.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u0004H\u0003J\u0018\u0010\b\u001a\u00020\u00042\u0006\u0010\t\u001a\u00020\u00042\u0006\u0010\u0007\u001a\u00020\u0004H\u0007¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps$Companion;", "", "()V", "repairCapabilityURLStatic", "", "isAgni", "", "url", "repairURL", "seedURL", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final String repairURL(String seedURL, String url) {
            Intrinsics.checkNotNullParameter(seedURL, "seedURL");
            Intrinsics.checkNotNullParameter(url, "url");
            try {
                String host = new URL(seedURL).getHost();
                Intrinsics.checkNotNullExpressionValue(host, "getHost(...)");
                if (KtTextDefaults.endsWith$default(host, ".lindenlab.com", false, 2, (Object) null)) {
                    return repairCapabilityURLStatic(true, url);
                }
                return url;
            } catch (Exception e) {
                Debug.Warning(e);
                return url;
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        @JvmStatic
        public final String repairCapabilityURLStatic(boolean isAgni, String url) {
            if (!isAgni) {
                return url;
            }
            try {
                String host = new URL(url).getHost();
                Intrinsics.checkNotNull(host);
                if (!KtTextDefaults.contains$default((CharSequence) host, (CharSequence) ".", false, 2, (Object) null) && KtTextDefaults.startsWith$default(host, "sim", false, 2, (Object) null)) {
                    String repaired = KtTextDefaults.replace$default(url, host, host + ".agni.lindenlab.com", false, 4, (Object) null);
                    Debug.Printf("Repaired capability URL to %s", repaired);
                    return repaired;
                }
                return url;
            } catch (Exception e) {
                Debug.Warning(e);
                return url;
            }
        }
    }
}
