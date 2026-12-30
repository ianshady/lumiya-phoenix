package com.lumiyaviewer.lumiya;

import kotlin.text.KtTextDefaults;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.TypedValue;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.render.TextureMemoryTracker;
import com.lumiyaviewer.lumiya.res.mesh.MeshCache;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.slproto.users.SLGroupInfo;
import com.lumiyaviewer.lumiya.ui.media.NotificationSounds;
import com.lumiyaviewer.lumiya.ui.render.vr.OpenXrRuntimeCapabilities;
import com.lumiyaviewer.lumiya.ui.settings.NotificationType;
import com.lumiyaviewer.lumiya.ui.settings.ThemeChangedEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: GlobalOptions.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000l\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\r\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0010\u0002\n\u0002\b\b\n\u0002\u0010\u000e\n\u0002\b\u001f\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u0000 a2\u00020\u0001:\u0004abcdB\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0006\u0010-\u001a\u00020.J\u0006\u0010/\u001a\u00020\u0004J\u0006\u00100\u001a\u00020\u0004J\u0006\u00101\u001a\u00020\bJ\u0006\u00102\u001a\u00020\u0004J\f\u00103\u001a\b\u0012\u0004\u0012\u00020\r0\fJ\b\u00104\u001a\u0004\u0018\u00010\rJ\u000e\u00105\u001a\u00020\r2\u0006\u00106\u001a\u000207J\u0006\u00108\u001a\u00020\u0004J\u0006\u00109\u001a\u00020\bJ\u0006\u0010:\u001a\u00020\u0004J\u0006\u0010;\u001a\u00020\u0004J\u0006\u0010<\u001a\u00020\u0004J\u0006\u0010=\u001a\u00020\u0004J\u0006\u0010>\u001a\u00020\u0004J\u0006\u0010?\u001a\u00020\u0004J\u0006\u0010@\u001a\u00020\bJ\u0006\u0010A\u001a\u00020\u001eJ\u0006\u0010B\u001a\u00020\u001eJ\u0006\u0010C\u001a\u00020\u001eJ\u0006\u0010D\u001a\u00020\bJ\u0006\u0010E\u001a\u00020#J\u0006\u0010F\u001a\u00020\u0004J\u0006\u0010G\u001a\u00020\u0004J\u0006\u0010H\u001a\u00020\u0004J\u0006\u0010I\u001a\u00020\u0004J\u0006\u0010J\u001a\u00020\u0004J\u0006\u0010K\u001a\u00020\u001eJ\u0006\u0010L\u001a\u00020\u0004J\u0006\u0010M\u001a\u00020\u0004J\u0006\u0010N\u001a\u00020\u0004J\u0006\u0010O\u001a\u00020\bJ\u0006\u0010P\u001a\u00020.J\u0006\u0010Q\u001a\u00020\u0004J\u0012\u0010R\u001a\u00020\u00042\b\u0010S\u001a\u0004\u0018\u00010\rH\u0002J\u0006\u0010T\u001a\u00020\u0004J\u001a\u0010U\u001a\u00020.2\u0006\u0010V\u001a\u00020W2\b\u00106\u001a\u0004\u0018\u000107H\u0016J\u0012\u0010X\u001a\u00020\b2\b\u0010Y\u001a\u0004\u0018\u000107H\u0002J\u0018\u0010Z\u001a\u00020.2\u0006\u0010[\u001a\u00020\\2\u0006\u0010V\u001a\u00020WH\u0002J\u0016\u0010]\u001a\u00020.2\u0006\u0010[\u001a\u00020\\2\u0006\u0010V\u001a\u00020WJ\u0018\u0010^\u001a\u00020.2\u0006\u0010V\u001a\u00020W2\u0006\u0010_\u001a\u00020`H\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\n\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\r0\f0\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u000e\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\r0\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0012\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0013\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0014\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0015\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0016\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0017\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0018\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0019\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001a\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001c\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001d\u001a\u00020\u001e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001f\u001a\u00020\u001e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010 \u001a\u00020\u001e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010!\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\"\u001a\u00020#8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010$\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010%\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010&\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010'\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010(\u001a\u00020\u001e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010)\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010*\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010+\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010,\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006e"}, d2 = {"Lcom/lumiyaviewer/lumiya/GlobalOptions;", "Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;", "()V", "RLVEnabled", "", "advancedRendering", "ambientSoundEnabled", "ambientSoundVolume", "", "autoReconnect", "availableCacheDirs", "Ljava/util/concurrent/atomic/AtomicReference;", "Lcom/google/common/collect/ImmutableList;", "Ljava/io/File;", "baseCacheDir", "cacheDirUsed", "Ljava/util/concurrent/atomic/AtomicBoolean;", "cloudSyncEnabled", "compressedTextures", "forceDaylightHour", "forceDaylightTime", "highQualityTextures", "hoverTextEnableHUDs", "hoverTextEnableObjects", "interfaceSoundEnabled", "keepWifiOn", "legacyUserNames", "masterSoundEnabled", "masterSoundVolume", "maxParticleCount", "", "maxReconnectAttempts", "maxTextureDownloads", "mediaVolume", "meshRendering", "Lcom/lumiyaviewer/lumiya/GlobalOptions$MeshRendering;", "musicEnabled", "renderClouds", "showTimestamps", "terrainTextures", "themeResourceId", "useFXAA", "voiceEnabled", "worldSoundEnabled", "worldSoundVolume", "enableVoice", "", "getAdvancedRendering", "getAmbientSoundEnabled", "getAmbientSoundVolume", "getAutoReconnect", "getAvailableCacheDirs", "getBaseCacheDir", "getCacheDir", "str", "", "getCompressedTextures", "getForceDaylightHour", "getForceDaylightTime", "getHighQualityTextures", "getHoverTextEnableHUDs", "getHoverTextEnableObjects", "getKeepWifiOn", "getMasterSoundEnabled", "getMasterSoundVolume", "getMaxParticleCount", "getMaxReconnectAttempts", "getMaxTextureDownloads", "getMediaVolume", "getMeshRendering", "getMusicEnabled", "getRLVEnabled", "getRenderClouds", "getShowTimestamps", "getTerrainTextures", "getThemeResourceId", "getUseFXAA", "getVoiceEnabled", "getWorldSoundEnabled", "getWorldSoundVolume", "initialize", "isCacheDirUsed", "isCacheDirectoryWriteable", "file", "isLegacyUserNames", "onSharedPreferenceChanged", "sharedPreferences", "Landroid/content/SharedPreferences;", "parseVolumePercent", VrSettingsProviderContract.SETTING_VALUE_KEY, "updateCacheDir", "context", "Landroid/content/Context;", "updateFromPreferences", "updateNotificationSoundDefault", "notificationType", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "Companion", "GlobalOptionsChangedEvent", "InstanceHolder", "MeshRendering", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GlobalOptions implements SharedPreferences.OnSharedPreferenceChangeListener {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final int TEXTURE_DOWNLOADS_FLOOR = 32;
    /* BUILD 9.122 native pressure: the 2048 floor
     * silently rewrote every lower Texture memory
     * limit choice (384/768/1024) back to 2 GiB --
     * Moore native ~2192 MB / PSS ~4065 MB. Floor
     * is now the lowest offered value; an explicit
     * stored 2048 is respected, unset defaults to
     * 1024. */
    public static final int TEXTURE_MEMORY_FLOOR_MB = 384;
    public static final long TEXTURE_MEMORY_UNLIMITED_BYTES = 68719476736L;
    public boolean RLVEnabled;
    public boolean advancedRendering;
    public boolean ambientSoundEnabled;
    public float ambientSoundVolume;
    public boolean autoReconnect;
    private final AtomicReference<ImmutableList<File>> availableCacheDirs;
    private final AtomicReference<File> baseCacheDir;
    private final AtomicBoolean cacheDirUsed;
    public boolean cloudSyncEnabled;
    public boolean compressedTextures;
    /* BUILD 9.75: texture compression selector (3D
     * performance -> Textures, key gl_texture_compression;
     * "etc2" default = 9.47 behaviour, "astc" = ASTC 6x6
     * where the GPU exposes it, ETC2 fallback otherwise). */
    public boolean textureCompressionAstc = false;
    public float forceDaylightHour;
    public boolean forceDaylightTime;
    /* BUILD 9.65 (Windlight/EEP): environment choice
     * from the main-menu Windlight dialog, key
     * environment_mode: "region" (EEP, default),
     * "shared" (legacy day cycle), or a fixed day
     * fraction ("0.0".."0.875") for a preset time. */
    public String environmentMode = "region";
    public boolean highQualityTextures;
    /* BUILD 62: the texture-size control's tier (3D performance
     * options, key gl_texture_size; 256 / 512 / 1024, default 512),
     * read in updateFromPreferences alongside highQualityTextures.
     * TextureCache's decompress gate reads this field at decode
     * time — the one gate for the whole 3D texture pipeline. */
    public int textureSizeCap;
    /* BUILD 7.1: the materials toggle (key gl_materials,
     * default OFF since build 7.6), read in updateFromPreferences
     * alongside textureSizeCap. SLObjectInfo's application gate
     * and the renderer's material stage read this field. */
    public boolean materialsEnabled = false;
    /* BUILD 9.71: fullbright toggle (Settings -> 3D ->
     * Advanced rendering options, key gl_fullbright,
     * default ON = Firestorm parity: TE fullbright faces
     * render unlit). OFF ignores the TE bit. */
    public boolean fullbrightEnabled = true;
    /* BUILD 9.95: dynamic (local point) lighting and
     * sun shadows (3D performance -> Lighting, keys
     * gl_dynamic_lighting / gl_shadows, both default
     * OFF = exact 9.94 behaviour). Advanced rendering
     * only; live per frame like glow. Adaptive grades
     * both (applyAdaptiveLevel); prefs never written. */
    public boolean dynamicLightingEnabled = false;
    public boolean shadowsEnabled = false;
    /* BUILD 9.166: shadow-pass culling (3D
     * performance -> Lighting, key
     * gl_shadow_culling, default ON): batching
     * admitted in the shadow caster pass + sub-texel
     * small casters culled beyond 10 m (Perf9166).
     * OFF is the exact 9.165 caster submission.
     * Live per frame; only matters with Shadows on. */
    public boolean shadowCullingEnabled = true;
    /* BUILD 9.168: fast avatar draw (3D
     * performance -> Scene detail, key
     * gl_fast_avatar_draw, default ON): dynamic-
     * lighting staged-pair cache, worn pass-2
     * skip for prims with no blended face, and
     * rigged-30 repeat-staging skip (Perf9168).
     * OFF is the exact 9.167 submission. Live
     * per frame. */
    public boolean fastAvatarDrawEnabled = true;
    /* BUILD 9.169: fast opaque draw (Graphics
     * and performance -> Performance
     * optimisations -> Fast draw, key
     * gl_fast_opaque_draw, default OFF since
     * 9.179: ON settled lower twice same scene,
     * no proven gain): masked-caster cheap
     * staging, repeat material-staging skip,
     * batch-verification verdict reuse
     * (Perf9169). OFF is the exact 9.168
     * submission. Live per frame. */
    public boolean fastOpaqueDrawEnabled = false;
    /* BUILD 9.170: fast glow and avatar draw (3D
     * performance -> Scene detail, key
     * gl_fast_glow_avatar_draw, default ON):
     * non-glow faces skip the glow source, glow
     * faces stage cheap, pass-3 glow discards skip,
     * classic-outcome staging skip, rigged pass-2
     * mask reuse, hidden system-body prepare skip
     * (Perf9170). OFF is the exact 9.169
     * submission. Live per frame. */
    public boolean fastGlowAvatarDrawEnabled = true;
    /* BUILD 9.171: Fast avatar and impostor draw
     * (key gl_fast_avatar_impostor_draw, default
     * ON, Graphics and performance -> Performance
     * optimisations). ON skips restaging frame-
     * fixed avatar-program lighting/constants for
     * repeat avatar draws in the same frame/pass
     * (Perf9171); OFF is exact 9.170. Read live. */
    public boolean fastAvatarImpostorDrawEnabled = true;
    /* BUILD 9.171: typing animation (key
     * typing_animation, default ON, Firestorm
     * PlayTypingAnim parity) and typing sound
     * (key typing_sound, default ON, Firestorm
     * PlayModeUISndTyping parity). Read live. */
    public boolean typingAnimationEnabled = true;
    public boolean typingSoundEnabled = true;
    /* BUILD 9.172: Change-gated impostor capture
     * (key gl_impostor_change_gate, default ON,
     * Graphics and performance -> Performance
     * optimisations). ON skips a due impostor
     * recapture only when pose/camera/extents/
     * appearance are provably unchanged since
     * the snapshot (Perf9172); OFF is exact
     * 9.171 capture behaviour. Read live. */
    public boolean impostorChangeGateEnabled = true;
    /* BUILD 9.173: Grouped rigged draw (key
     * gl_rigged_group_draw, default ON, Graphics
     * and performance -> Performance optimisations).
     * ON submits same-state faces of a rigged worn
     * prim as one draw over combined geometry in
     * scene pass 1 (main avatar pass + impostor
     * capture alike; Perf9173); OFF is exact 9.172
     * per-face submission. Read live. */
    public boolean riggedGroupDrawEnabled = true;
    /* BUILD 9.174: Face verdict cache (key
     * gl_face_verdict_cache, default OFF since
     * 9.178 (scan _35: ON cost +1.2-1.4 ms CPU,
     * -6 FPS same scene), Graphics
     * and performance -> Performance optimisations
     * -> Fast draw). ON memoises per-face
     * classification / auto-mask / cutoff / solidity
     * / batch verification keyed by texture epoch +
     * settings epoch, fail-open on unknown
     * (Perf9174); OFF is exact 9.173 classification.
     * Read live. */
    public boolean faceVerdictCacheEnabled = false;
    /* BUILD 9.179: Static merged batches (key
     * gl_static_merged_batches, default OFF,
     * Graphics and performance -> Performance
     * optimisations -> Fast draw). ON groups
     * classic opaque pass-1 faces of static
     * objects by 16 m spatial cell + exact
     * submission state into baked merged draws
     * (StaticCellMerge9179, Perf9179); OFF is
     * the exact prior submission. May cost more
     * than it saves; same-spot A/B decides.
     * Read live. */
    public boolean staticMergedBatchesEnabled = false;
    /* BUILD 9.192 Phase 4/5 measured-safe subsets
     * (all default OFF, live, Graphics and
     * performance -> Performance optimisations ->
     * Avatar detail / Advanced GPU (experimental)).
     * Avatar detail grading: other avatars beyond
     * 20 m grade MID/LOW; LOW draws worn linksets
     * with Materials shading off. Self/picked/
     * inside-20 m always full; never sheds body
     * or clothing. Attachment budget census and
     * Advanced GPU census are counters only in
     * 9.192 (no live shedding/compute path). */
    public boolean avatarDetailGradingEnabled9192 = false;
    public boolean attachmentBudgetCensusEnabled9192 = false;
    public boolean advancedGpuCensusEnabled9192 = false;
    /* Adaptive-graded effective values: shadow map size
     * (0 = off) and local-light cap. Recomputed from the
     * toggles on every pref read; Adaptive lowers them. */
    public int shadowMapSize = 0;
    public int dynamicLightCap = 0;
    /* BUILD 9.71: glow strength selector (key
     * gl_glow_strength; 0 Off / 1 Low / 2 Default /
     * 3 High, Firestorm RenderGlowStrength scale).
     * glowStrength is the mapped additive value. */
    public int glowStrengthLevel = 2;
    public float glowStrength = 0.325f;
    /* BUILD 9.77 glow fix: in-surface gain mapped from
     * the same selector (RenderSettings.glowSurfaceGain);
     * read live per frame by RenderContext. */
    public float glowSurfaceGain = 1.0f;
    /* BUILD 9.77: avatar physics toggle + strength
     * (Settings -> 3D root, keys avatar_physics default ON
     * / avatar_physics_strength 0..3 default 2). Read live
     * by DrawableAvatar per frame; updateFromPreferences
     * reloads on any pref change, so toggling applies
     * immediately (off = exact zero offsets, settled). */
    public boolean avatarPhysicsEnabled = true;
    public int avatarPhysicsStrengthLevel = 2;
    public float avatarPhysicsStrength = 1.0f;
    /* BUILD 9.45: dynamic angular LOD kill switch (3D
     * performance options, key gl_dynamic_lod, default ON).
     * SpatialTreeNode's tier decision and DrawableObject's
     * tier guard read this field at draw-list rebuild /
     * params-request time; OFF pins every prim at FULL
     * detail, the exact pre-9.45 geometry path, so a bad
     * threshold verdict is a setting flip, not a rebuild. */
    public boolean dynamicLodEnabled = true;
    /* BUILD 9.125: draw-call batching kill switch (3D
     * performance options, key gl_draw_batching,
     * default ON). ON groups a prim's same-state
     * classic opaque faces into one draw per group
     * (DrawBatching); OFF is the exact 9.124
     * submission path. Read per prim draw, live. */
    public boolean drawBatchingEnabled = true;
    /* BUILD 9.126: occlusion culling kill switch (3D
     * performance options, key gl_occlusion_culling,
     * default ON). ON skips objects wholly hidden
     * behind nearer opaque prims, recomputed every
     * frame with no retained hidden state -- anything
     * that becomes visible draws on the next frame
     * (OcclusionCull). OFF is the exact 9.125 path.
     * Read per frame, live. */
    public boolean occlusionCullingEnabled = true;
    /* BUILD 9.127: texture streaming kill switch (3D
     * performance options > Textures, key
     * gl_texture_streaming, default ON). ON caps
     * concurrent far/unseen texture decode, reserving
     * slots for picked/near/HUD/baked/sculpt, and
     * uploads highest screen need first
     * (TextureStreaming). Decode size unchanged, so
     * nothing stays blurry. OFF is the exact 9.126
     * texture path. Read live at gate/upload time. */
    public boolean textureStreamingEnabled = true;
    /* BUILD 9.129: incremental spatial rebuild kill
     * switch (3D performance options > Scene detail,
     * key gl_spatial_incremental, default ON). ON:
     * object-cause draw-list rebuilds re-walk only
     * dirty spatial nodes and reuse clean nodes'
     * captured draw segments (full walk + full list
     * at most 1/s and on every frustum/forced
     * rebuild), and object/terrain update tasks
     * coalesce bursts into one drain. OFF is the
     * exact 9.128 spatial path. Read live. */
    public boolean spatialIncrementalEnabled = true;
    /* BUILD 9.129: cross-object instancing kill
     * switch (3D performance options > Scene detail,
     * key gl_cross_object_instancing, default ON).
     * ON: repeated identical prims (same cached
     * DrawablePrim: identical geometry + material
     * state) submit pass 1 as instanced draws on
     * the GL30 tier. OFF isolates instancing for
     * A/B (spatial fix stays); exact 9.128
     * submission. Read live per frame. */
    public boolean crossObjectInstancingEnabled = true;
    /* BUILD 9.130: cache churn guard kill switch (3D
     * performance options > Textures, key
     * gl_cache_churn_guard, default ON). ON: pending
     * fetch/decode stems are eviction-exempt, recently
     * seen textures stay eviction-protected for 5 min
     * (not the 60 s priority-hint TTL), the hint maps
     * prune instead of clear-on-overflow, protected
     * pass-3 deletions need cap+256 MiB (was +128),
     * download inflow brakes to 4/2 while the cache
     * estimate is materially over cap with a deep
     * decode backlog, and non-evictor deletions net
     * out of the cache estimate. OFF is the exact
     * 9.129 cache path. Read live. */
    public boolean cacheChurnGuardEnabled = true;
    /* BUILD 9.131: GC reduction kill switch (3D
     * performance options > Scene detail, key
     * gl_gc_reduction, default ON). ON reuses
     * scratch at the gated allocation sites
     * (opaque-order sort keys per rebuild, face UV
     * matrix per prim build, voice-indicator anchor
     * per avatar frame). OFF is the exact 9.130
     * allocation path at those sites. The renderer
     * iterator-to-indexed loop conversion is
     * order-identical and applies either way.
     * Read live. BUILD 9.133 allocation hunt extends
     * the same toggle (no new setting, one A/B):
     * primitive particle visible/seen ID sets,
     * particle grouping probe-key + pooled lists/
     * ranges, sim order-list reuse, attachment
     * partition-list reuse, instancing list pooling
     * + drawn scratch, world-matrix scratch with
     * copy-on-change, direct coords parsing, and
     * environment lerp/key scratch. OFF is the
     * exact 9.132 allocation path at those gated
     * sites; two order-identical conversions apply
     * either way (instancing primitive index lists,
     * child-tree traversal without iterators, plus
     * inlined occlusion half-extents). */
    public boolean gcReductionEnabled = true;
    /* BUILD 9.131: shader state-cache kill switch
     * (key gl_shader_state_cache, default ON). ON:
     * consecutive prims on the same program skip
     * the redundant glUseProgram + uMVPMatrix +
     * uObjCoordScale uploads (ShaderStateCache9131,
     * model-version keyed; HUD/highlight never
     * consult it). OFF is the exact 9.130
     * bind/uniform path. Read live. */
    public boolean shaderStateCacheEnabled = true;
    /* BUILD 9.131: cache scan backoff kill switch
     * (3D performance options > Textures, key
     * gl_cache_scan_backoff, default ON). ON: a
     * zero-yield eviction pass above target backs
     * the next full cache walk off exponentially
     * (60 s to 5 min) instead of rescanning
     * ~4-5k files every ~30 s deleting nothing;
     * material new writes / crossing cap / force /
     * retry wake it promptly. OFF is the exact
     * 9.130 scan cadence. Read live. */
    public boolean cacheScanBackoffEnabled = true;
    /* BUILD 9.132: cache refetch guard kill switch
     * (3D performance options > Textures, key
     * gl_cache_refetch_guard, default ON). ON: the
     * scaled disk-cache cap may rise to 2048 MiB
     * (Firestorm parity; same free/8 scaling and
     * free-2 GiB reserve, so only devices with
     * >12 GiB free see a larger cap), recently-seen
     * eviction protection lasts 15 min (was 5), and
     * a bundle's only cached form is never deleted
     * while younger than 15 min. Dacham 9.131-dev:
     * 1024 working set 1.875 GB vs 1.611 GB cap,
     * refetch-after-evict 1813 -- not-drawn textures
     * lost protection after 5 min and their only
     * copy was deleted down to 0.90xcap. OFF is the
     * exact 9.131 cache path (already-stamped
     * 15 min protection decays on its own clock).
     * Read live. */
    public boolean cacheRefetchGuardEnabled = true;
    /* BUILD 9.108: Firestorm avatar distance method
     * (3D performance options). Simplified distant
     * avatars (key gl_avatar_simplified, default ON):
     * avatars beyond the full draw limit -- and
     * over-complex avatars beyond conversation range --
     * draw as system body + name, no worn linksets,
     * instead of floating names only. OFF restores
     * names-only stubs exactly. Complexity leg (key
     * gl_avatar_complexity, default ON) is the
     * jellydoll-style demotion inside the limit.
     * Throttle (key gl_avatar_throttle, default ON) is
     * the staggered animation-period grading; OFF
     * restores legacy 16/66 ms. None of these is the
     * LOD setting; Adaptive never writes them. */
    public boolean avatarSimplifiedEnabled = true;
    public boolean avatarComplexityEnabled = true;
    public boolean avatarThrottleEnabled = true;
    /* BUILD 9.142: impostor snapshot quality
     * (3D performance options). Two selectable
     * rules: distance steps (default ON -- close
     * resolution inside the close distance, far
     * resolution beyond the far distance, 32 px
     * increments between) or one fixed resolution
     * at every distance. Defaults close 20 m /
     * 256 px, far 80 m / 64 px, fixed 128 px
     * approximate the old screen-size sizing.
     * Sizes only the clothed snapshot; cap,
     * Adaptive grading and the full-draw fallback
     * never read these. Reloaded on every
     * preference change and read live at capture,
     * so changes apply without relog. */
    public boolean impostorDistanceStepsEnabled = true;
    public int impostorCloseDistance = 20;
    public int impostorCloseResolution = 256;
    public int impostorFarDistance = 80;
    public int impostorFarResolution = 64;
    public int impostorFixedResolution = 128;
    /* BUILD 9.143: optional middle rule (Rule 2
     * since the 9.144 renumber),
     * off by default so existing two-rule users
     * are unchanged; resolutions snap to exactly
     * 32/64/128/256/512 px (Perf9143), stored
     * 9.142 values migrate to the nearest step.
     * Settings live on their own Avatar impostors
     * page (preferences_3d_impostors). */
    public boolean impostorMidEnabled = false;
    public int impostorMidDistance = 40;
    public int impostorMidResolution = 128;
    /* BUILD 9.161: far proxy, one user rule
     * (Perf9161). Objects whose nearest bounds are
     * beyond farProxyDistance draw merged into one
     * geometry submission. Default OFF (opt-in);
     * distance clamped 20-512 m. Read live at
     * draw, applies without relog. */
    public boolean farProxyEnabled = false;
    public int farProxyDistance = 64;
    /* BUILD 9.164: wide draw submission kill switch
     * (3D performance options, key gl_wide_batching,
     * default ON). ON widens 9.125 batching / 9.129
     * instancing to identical-material faces, glow/
     * hover/particle objects and >64k-vertex geometry
     * (GL30 32-bit indices), with per-group fallback
     * (Perf9164). OFF is the exact 9.163 submission.
     * Read live at draw. */
    public boolean wideBatchingEnabled = true;
    /* BUILD 8.0-diag (web media, Nessa's addendum
     * 2026-12-09): the master web-media toggle (key
     * enableMedia), surfaced in BOTH the in-world sound
     * panel and the sound settings page -- the Voice chat
     * toggle's pattern. Default ON (Firestorm parity: the
     * reference's media stack runs unless turned off).
     * Unticked, MediaSurfaceManager never starts a surface
     * and stops any live one; faces keep their placeholder
     * textures. MediaPolicy.masterEnabled() reads this
     * field; updateFromPreferences reloads it on every
     * preference change, so both surfaces take effect live. */
    public boolean mediaEnabled = true;
    /* BUILD 9.0-diag (voice-indicator-spec.md SS3.4/5.5):
     * the Firestorm VoiceVisualizerEnabled mirror -- the
     * overhead voice indicator (dot + speaking waves above
     * channel participants' name tags) draws only while
     * this is on. Default ON, reference parity. Plumbed
     * like the media toggle's pref; no settings UI in v1.
     * WorldViewRenderer reads it once per frame. */
    public boolean voiceIndicatorEnabled = true;
    public boolean hoverTextEnableHUDs;
    public boolean hoverTextEnableObjects;
    public boolean interfaceSoundEnabled;
    public boolean keepWifiOn;
    public boolean legacyUserNames;
    public boolean masterSoundEnabled;
    public float masterSoundVolume;
    public int maxParticleCount;
    public int maxReconnectAttempts;
    public int maxTextureDownloads;
    public float mediaVolume;
    public MeshRendering meshRendering;
    public boolean musicEnabled;
    public boolean renderClouds;
    public boolean showGroupChatBubbles;
    public boolean showGroupTitles;
    public boolean showTimestamps;
    public boolean terrainTextures;
    public int themeResourceId;
    /* BUILD 9.48: chat font size scale (Settings -> Chat,
     * key chat_font_size; 0.85/1.0/1.15/1.30). Read at
     * chat bind time like showTimestamps. */
    public float chatFontScale = 1.0f;
    /* BUILD 9.51 (item 2): show friend login/logout lines in
     * local chat (Settings -> Chat, key
     * online_notifications_in_chat). Default OFF, Firestorm
     * OnlineOfflinetoNearbyChat parity. Read at event time. */
    public boolean onlineNotificationsInChat;
    public boolean useFXAA;
    /* BUILD 9.86 Adaptive graphics (key gl_adaptive_graphics,
     * default OFF). adaptiveFloored is runtime-only: while true
     * the graphics fields below hold minimum values; prefs are
     * never rewritten, restore re-reads them. BUILD 9.94:
     * visible avatars graded 3-16 by the activity; the LOD
     * setting is not controlled by Adaptive. */
    public boolean adaptiveGraphicsEnabled = false;
    public volatile boolean adaptiveFloored = false;
    public volatile int adaptiveLevel = 0; // BUILD 9.88 graded
    public boolean voiceEnabled;
    public boolean worldSoundEnabled;
    public float worldSoundVolume;

    public /* synthetic */ GlobalOptions(DefaultConstructorMarker defaultConstructorMarker) {
        this();
    }

    @JvmStatic
    public static final GlobalOptions getInstance() {
        return INSTANCE.getInstance();
    }

    private GlobalOptions() {
        this.themeResourceId = com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Grey;
        this.showTimestamps = true;
        this.compressedTextures = true;
        this.textureSizeCap = 512;
        this.maxTextureDownloads = 32;
        this.terrainTextures = true;
        this.meshRendering = MeshRendering.medium;
        this.baseCacheDir = new AtomicReference<>();
        this.availableCacheDirs = new AtomicReference<>(ImmutableList.of());
        this.cacheDirUsed = new AtomicBoolean(false);
        this.autoReconnect = true;
        this.maxReconnectAttempts = 10;
        this.hoverTextEnableHUDs = true;
        this.advancedRendering = true;
        this.useFXAA = true;
        this.renderClouds = true;
        this.forceDaylightHour = 0.5f;
        this.worldSoundEnabled = true;
        this.worldSoundVolume = 1.0f;
        this.mediaVolume = 1.0f;
        this.masterSoundEnabled = true;
        this.masterSoundVolume = 1.0f;
        this.musicEnabled = true;
        this.ambientSoundEnabled = true;
        this.ambientSoundVolume = 1.0f;
        this.interfaceSoundEnabled = true;
        this.maxParticleCount = 4096;
    }

    /* JADX INFO: compiled from: GlobalOptions.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/GlobalOptions$GlobalOptionsChangedEvent;", "", "preferences", "Landroid/content/SharedPreferences;", "(Landroid/content/SharedPreferences;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class GlobalOptionsChangedEvent {
        public final SharedPreferences preferences;

        public GlobalOptionsChangedEvent(SharedPreferences preferences) {
            Intrinsics.checkNotNullParameter(preferences, "preferences");
            this.preferences = preferences;
        }
    }

    /* JADX INFO: compiled from: GlobalOptions.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\bÂ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0011\u0010\u0003\u001a\u00020\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/GlobalOptions$InstanceHolder;", "", "()V", "Instance", "Lcom/lumiyaviewer/lumiya/GlobalOptions;", "getInstance", "()Lcom/lumiyaviewer/lumiya/GlobalOptions;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class InstanceHolder {
        public static final InstanceHolder INSTANCE = new InstanceHolder();
        private static final GlobalOptions Instance = new GlobalOptions(null);

        private InstanceHolder() {
        }

        public final GlobalOptions getInstance() {
            return Instance;
        }
    }

    /* JADX INFO: compiled from: GlobalOptions.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u000e\n\u0002\b\t\b\u0086\u0081\u0002\u0018\u0000 \u000b2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u000bB\u0011\b\u0002\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\u0005\u001a\u0004\u0018\u00010\u0003R\u0010\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\n¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/GlobalOptions$MeshRendering;", "", "lodName", "", "(Ljava/lang/String;ILjava/lang/String;)V", "getLODName", "high", "medium", "low", "lowest", OpenXrRuntimeCapabilities.STAGE_DISABLED, "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum MeshRendering {
        high("high_lod"),
        medium("medium_lod"),
        low("low_lod"),
        lowest("lowest_lod"),
        disabled(null);

        private final String lodName;
        private static final /* synthetic */ MeshRendering[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        public static EnumEntries<MeshRendering> getEntries() {
            return $ENTRIES;
        }

        @JvmStatic
        public static final MeshRendering[] valuesCustom() {
            return INSTANCE.valuesCustom();
        }

        MeshRendering(String lodName) {
            this.lodName = lodName;
        }

        /* JADX INFO: renamed from: getLODName, reason: from getter */
        public final String getLodName() {
            return this.lodName;
        }

        /* JADX INFO: compiled from: GlobalOptions.kt */
        @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/GlobalOptions$MeshRendering$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/GlobalOptions$MeshRendering;", "()[Lcom/lumiyaviewer/lumiya/GlobalOptions$MeshRendering;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final MeshRendering[] valuesCustom() {
                Collection $this$toTypedArray$iv = MeshRendering.getEntries();
                return (MeshRendering[]) $this$toTypedArray$iv.toArray(new MeshRendering[0]);
            }
        }
    }

    private final boolean isCacheDirectoryWriteable(File file) {
        if (file == null) {
            return false;
        }
        try {
            file.mkdirs();
            if (!file.exists()) {
                return false;
            }
            File tmp = new File(file, ".tmp");
            if (tmp.exists()) {
                tmp.delete();
                if (tmp.exists()) {
                    return false;
                }
            }
            tmp.createNewFile();
            if (!tmp.exists()) {
                return false;
            }
            tmp.delete();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private final void updateCacheDir(Context context, SharedPreferences sharedPreferences) {
        File selectedDir = null;
        File previousDir = this.baseCacheDir.get();
        String string = safePrefString(sharedPreferences, "cache_location", "");
        String prefLocation = string != null ? string : "";
        if (previousDir != null && isCacheDirectoryWriteable(previousDir)) {
            if (prefLocation.length() == 0) {
                selectedDir = previousDir;
            }
        }
        ArrayList<File> candidates = new ArrayList();
        File[] externalCacheDirs = ContextCompat.getExternalCacheDirs(context);
        Intrinsics.checkNotNullExpressionValue(externalCacheDirs, "getExternalCacheDirs(...)");
        for (File dir : externalCacheDirs) {
            if (dir != null) {
                candidates.add(dir);
            }
        }
        File internalCache = context.getCacheDir();
        if (internalCache != null) {
            candidates.add(internalCache);
        }
        ImmutableList.Builder builder = ImmutableList.builder();
        for (File candidate : candidates) {
            Debug.Printf("Cache: checking cache location %s", candidate);
            if (isCacheDirectoryWriteable(candidate)) {
                builder.add(candidate);
                if (selectedDir == null) {
                    selectedDir = candidate;
                } else if ((prefLocation.length() > 0) && Intrinsics.areEqual(candidate.getAbsolutePath(), prefLocation)) {
                    selectedDir = candidate;
                }
            }
        }
        if (selectedDir == null) {
            selectedDir = context.getCacheDir();
        }
        Intrinsics.checkNotNull(selectedDir);
        Debug.Printf("Cache: cache location set to %s", selectedDir.getAbsolutePath());
        this.availableCacheDirs.set(builder.build());
        this.baseCacheDir.set(selectedDir);
        try {
            selectedDir.mkdirs();
            if (selectedDir.exists()) {
                new File(selectedDir, ".nomedia").createNewFile();
            }
        } catch (Exception e) {
        }
        /* BUILD 9.105: first selection after a cache dir was
         * already used (previousDir null) also invalidates
         * pinned tex2/textures trees, which otherwise stay
         * on the internal base forever and outside the disk
         * cap's roots. */
        if ((previousDir != null || this.cacheDirUsed.get())
                && !Intrinsics.areEqual(previousDir, selectedDir)) {
            Debug.Printf("Cache: Cache location has been changed.", new Object[0]);
            TextureCache.INSTANCE.getInstance().onCacheDirChanged();
            MeshCache.INSTANCE.onCacheDirChanged();
        }
    }

    private final void updateNotificationSoundDefault(SharedPreferences sharedPreferences, NotificationType notificationType) {
        NotificationSounds notificationSounds;
        if (sharedPreferences.contains(notificationType.getRingtoneKey()) || (notificationSounds = NotificationSounds.defaultSounds.get(notificationType)) == null) {
            return;
        }
        Uri uri = notificationSounds.getUri();
        SharedPreferences.Editor edit = sharedPreferences.edit();
        edit.putString(notificationType.getRingtoneKey(), uri.toString());
        edit.apply();
        Debug.Printf("NotificationSounds: Updated %s preference to %s", notificationType.getRingtoneKey(), uri);
    }

    public final void enableVoice() {
        SharedPreferences.Editor edit = LumiyaApp.INSTANCE.getDefaultSharedPreferences().edit();
        edit.putBoolean("enableVoice", true);
        edit.apply();
    }

    public final boolean getAdvancedRendering() {
        return this.advancedRendering;
    }

    public final boolean getAutoReconnect() {
        return this.autoReconnect;
    }

    public final ImmutableList<File> getAvailableCacheDirs() {
        ImmutableList<File> immutableList = this.availableCacheDirs.get();
        Intrinsics.checkNotNullExpressionValue(immutableList, "get(...)");
        return immutableList;
    }

    public final File getBaseCacheDir() {
        return this.baseCacheDir.get();
    }

    public final File getCacheDir(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        this.cacheDirUsed.set(true);
        File file = this.baseCacheDir.get();
        if (file == null) {
            file = LumiyaApp.INSTANCE.getContext().getCacheDir();
        }
        File subDir = new File(file, str);
        try {
            subDir.mkdirs();
        } catch (Exception e) {
        }
        return subDir;
    }

    public final boolean getCompressedTextures() {
        return this.compressedTextures;
    }

    public final float getForceDaylightHour() {
        return this.forceDaylightHour;
    }

    public final boolean getForceDaylightTime() {
        return this.forceDaylightTime;
    }

    public final boolean getHighQualityTextures() {
        return this.highQualityTextures;
    }

    public final boolean getHoverTextEnableHUDs() {
        return this.hoverTextEnableHUDs;
    }

    public final boolean getHoverTextEnableObjects() {
        return this.hoverTextEnableObjects;
    }

    public final boolean getKeepWifiOn() {
        return this.keepWifiOn;
    }

    public final int getMaxReconnectAttempts() {
        return this.maxReconnectAttempts;
    }

    public final int getMaxTextureDownloads() {
        return this.maxTextureDownloads;
    }

    public final MeshRendering getMeshRendering() {
        return this.meshRendering;
    }

    public final boolean getRLVEnabled() {
        return this.RLVEnabled;
    }

    public final boolean getRenderClouds() {
        return this.renderClouds;
    }

    public final boolean getShowTimestamps() {
        return this.showTimestamps;
    }

    public final boolean getTerrainTextures() {
        return this.terrainTextures;
    }

    public final int getThemeResourceId() {
        return this.themeResourceId;
    }

    public final float getChatFontScale() {
        return this.chatFontScale;
    }

    public final boolean getOnlineNotificationsInChat() {
        return this.onlineNotificationsInChat;
    }

    /* BUILD 9.48 GUI overhaul: stored theme key -> style.
     * Existing choices keep their keys (dark = Legacy Blue
     * softened, light = Soft Light, pink = Soft Pink);
     * unset/unknown resolves to Graphite Grey, the new
     * default. No stored value is rewritten. */
    public static int themeResourceIdForName(String themeName) {
        if ("midnight".equals(themeName)) {
            return com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Midnight;
        }
        if ("dark".equals(themeName)) {
            return com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Blue;
        }
        if ("warm".equals(themeName)) {
            return com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Warm;
        }
        if ("teal".equals(themeName)) {
            return com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Teal;
        }
        if ("light".equals(themeName)) {
            return com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_LightSoft;
        }
        if ("pink".equals(themeName)) {
            return com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_PinkSoft;
        }
        return com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Grey;
    }

    /* BUILD 9.48: chat font size percent -> scale, snapped
     * to the four offered sizes; anything else is Default. */
    public static float parseChatFontScale(String value) {
        if ("85".equals(value)) {
            return 0.85f;
        }
        if ("115".equals(value)) {
            return 1.15f;
        }
        if ("130".equals(value)) {
            return 1.30f;
        }
        return 1.0f;
    }

    /* BUILD 9.48: apply the chat font scale to a view whose
     * layout size is baseSp. Called on every bind so
     * recycled holders never keep a stale size. */
    public static void applyChatFontScale(TextView view,
            float baseSp, float scale) {
        if (view != null) {
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP,
                    baseSp * scale);
        }
    }

    public final boolean getUseFXAA() {
        return this.useFXAA;
    }

    public final boolean getVoiceEnabled() {
        return this.voiceEnabled;
    }

    public final boolean getWorldSoundEnabled() {
        return this.worldSoundEnabled;
    }

    public final float getWorldSoundVolume() {
        return this.worldSoundVolume;
    }

    public final float getMediaVolume() {
        return this.mediaVolume;
    }

    public final boolean getMasterSoundEnabled() {
        return this.masterSoundEnabled;
    }

    public final float getMasterSoundVolume() {
        return this.masterSoundVolume;
    }

    public final boolean getMusicEnabled() {
        return this.musicEnabled;
    }

    public final boolean getAmbientSoundEnabled() {
        return this.ambientSoundEnabled;
    }

    public final float getAmbientSoundVolume() {
        return this.ambientSoundVolume;
    }

    public final int getMaxParticleCount() {
        return this.maxParticleCount;
    }

    public final void initialize() {
        SharedPreferences defaultSharedPreferences = LumiyaApp.INSTANCE.getDefaultSharedPreferences();
        updateFromPreferences(LumiyaApp.INSTANCE.getContext(), defaultSharedPreferences);
        defaultSharedPreferences.registerOnSharedPreferenceChangeListener(this);
    }

    public final boolean isCacheDirUsed() {
        return this.cacheDirUsed.get();
    }

    /* JADX INFO: renamed from: isLegacyUserNames, reason: from getter */
    public final boolean getLegacyUserNames() {
        return this.legacyUserNames;
    }

    public final boolean getShowGroupChatBubbles() {
        return this.showGroupChatBubbles;
    }

    public final boolean getShowGroupTitles() {
        return this.showGroupTitles;
    }

    @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String str) {
        Intrinsics.checkNotNullParameter(sharedPreferences, "sharedPreferences");
        // BUILD 9.23: publish in finally -- a throw anywhere in
        // the long updateFromPreferences (pref type mismatch,
        // cache-dir work) used to kill the change event, so
        // live volume/toggle listeners (parcel music, web
        // media, attached sounds) never heard the slider move
        // even though the fields themselves had updated.
        try {
            updateFromPreferences(LumiyaApp.INSTANCE.getContext(), sharedPreferences);
            /* BUILD 9.96: any pref write re-read user
             * values and un-floored Adaptive grading until
             * the next poll (up to 10 s). Reapply the
             * current level at once; prefs never written,
             * LOD still not Adaptive-controlled. */
            if (this.adaptiveGraphicsEnabled
                    && this.adaptiveLevel > 0) {
                applyAdaptiveLevel(this.adaptiveLevel);
            }
        } finally {
            EventBus.INSTANCE.getInstance().publish(new GlobalOptionsChangedEvent(sharedPreferences));
        }
    }

    private final float parseVolumePercent(String value) {
        try {
            return RangesKt.coerceIn(Integer.parseInt(value == null ? "100" : value), 0, 100) / 100.0f;
        } catch (Exception e) {
            return 1.0f;
        }
    }

    /* BUILD 62: parse the texture-size control's stored value and
     * snap it to the control's tiers (256 / 512 / 1024); anything
     * unparseable or off-tier falls back to the 512 default. The
     * same snapping lives in RenderSettings.snapTextureSize for the
     * session-start CONTROL line. */
    private static int parseIntOrDefault(String value, int fallback) {
        try {
            return Integer.parseInt(value == null ? "" : value);
        } catch (Exception e) {
            return fallback;
        }
    }

    private static int parseTextureSizeCap(String value) {
        int v;
        try {
            v = Integer.parseInt(value == null ? "512" : value);
        } catch (Exception e) {
            return 512;
        }
        return (v == 256 || v == 512 || v == 1024) ? v : 512;
    }

    /* BUILD 9.96: type-mismatch-safe pref reads. A
     * stored value of the wrong type (hand-edited or
     * migrated prefs) threw ClassCastException out of
     * updateFromPreferences on every change -- a crash
     * loop. Fall back to the default instead. */
    public static boolean safePrefBoolean(
            SharedPreferences prefs, String key, boolean def) {
        try {
            return prefs.getBoolean(key, def);
        } catch (ClassCastException e) {
            return def;
        }
    }

    public static String safePrefString(
            SharedPreferences prefs, String key, String def) {
        try {
            return prefs.getString(key, def);
        } catch (ClassCastException e) {
            return def;
        }
    }

    public final void updateFromPreferences(Context context, SharedPreferences sharedPreferences) {
        int i;
        int iCoerceIn;
        int v;
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(sharedPreferences, "sharedPreferences");
        Debug.Printf("Updating options from preferences.", new Object[0]);
        updateNotificationSoundDefault(sharedPreferences, NotificationType.Private);
        updateNotificationSoundDefault(sharedPreferences, NotificationType.Group);
        updateNotificationSoundDefault(sharedPreferences, NotificationType.LocalChat);
        if (!safePrefBoolean(sharedPreferences, "system_defaults_set", false)) {
            SharedPreferences.Editor edit = sharedPreferences.edit();
            long totalMemory = INSTANCE.getTotalMemory();
            int availableProcessors = Runtime.getRuntime().availableProcessors();
            if (availableProcessors < 2 || totalMemory <= SLGroupInfo.GP_LAND_SET_LANDING_POINT) {
                edit.putBoolean("high_quality_textures", false);
            } else {
                edit.putBoolean("high_quality_textures", true);
            }
            int memLimit = (1L > totalMemory ? 1 : (1L == totalMemory ? 0 : -1)) <= 0 && (totalMemory > 524289L ? 1 : (totalMemory == 524289L ? 0 : -1)) < 0 ? 768 : 1024;
            edit.putString("texture_memory_limit", String.valueOf(memLimit));
            edit.putString("max_texture_downloads", "32");
            edit.putBoolean("system_defaults_set", true);
            edit.apply();
        }
        int prevTheme = this.themeResourceId;
        String themeName = Strings.nullToEmpty(safePrefString(sharedPreferences, "theme", "grey"));
        i = themeResourceIdForName(themeName);
        this.themeResourceId = i;
        this.legacyUserNames = safePrefBoolean(sharedPreferences, "legacyUserNames", false);
        this.showGroupChatBubbles = safePrefBoolean(sharedPreferences, "show_group_chat_bubbles", false);
        this.showGroupTitles = safePrefBoolean(sharedPreferences, "show_group_titles", true);
        this.showTimestamps = safePrefBoolean(sharedPreferences, "chatTimestamps", true);
        this.chatFontScale = parseChatFontScale(safePrefString(sharedPreferences, "chat_font_size", "100"));
        this.onlineNotificationsInChat = safePrefBoolean(sharedPreferences, "online_notifications_in_chat", false);
        this.highQualityTextures = safePrefBoolean(sharedPreferences, "high_quality_textures", false);
        this.compressedTextures = safePrefBoolean(sharedPreferences, "compressed_textures", true);
        this.textureCompressionAstc = "astc".equals(
                safePrefString(sharedPreferences, "gl_texture_compression", "etc2"));
        this.textureSizeCap = parseTextureSizeCap(safePrefString(sharedPreferences, "gl_texture_size", "512"));
        // BUILD 7.1: the materials toggle (3D performance
        // options, key gl_materials, default OFF since build
        // 7.6). When OFF, SLObjectInfo's application pass
        // returns the raw params untouched and the renderer's
        // material stage stays dark: rendering is builds
        // <= 7.0 exactly.
        this.materialsEnabled = safePrefBoolean(sharedPreferences, "gl_materials", false);
        this.fullbrightEnabled = safePrefBoolean(sharedPreferences, "gl_fullbright", true);
        this.dynamicLightingEnabled = safePrefBoolean(sharedPreferences, "gl_dynamic_lighting", false);
        this.shadowsEnabled = safePrefBoolean(sharedPreferences, "gl_shadows", false);
        this.shadowCullingEnabled = safePrefBoolean(sharedPreferences, "gl_shadow_culling", true);
        this.fastAvatarDrawEnabled = safePrefBoolean(sharedPreferences, "gl_fast_avatar_draw", true);
        /* BUILD 9.179: one-time migration to the
         * new OFF default, same shape as the
         * 9.178 face-verdict-cache migration.
         * Installs that inherited the 9.169 ON
         * default have it stored; flip once, mark
         * it, and a later deliberate ON sticks. */
        if (!safePrefBoolean(sharedPreferences,
                "gl_fast_opaque_draw_off_9179",
                false)) {
            sharedPreferences.edit()
                    .putBoolean("gl_fast_opaque_draw",
                            false)
                    .putBoolean(
                            "gl_fast_opaque_draw_off_9179",
                            true)
                    .apply();
        }
        this.fastOpaqueDrawEnabled = safePrefBoolean(sharedPreferences, "gl_fast_opaque_draw", false);
        this.fastGlowAvatarDrawEnabled = safePrefBoolean(sharedPreferences, "gl_fast_glow_avatar_draw", true);
        this.fastAvatarImpostorDrawEnabled = safePrefBoolean(sharedPreferences, "gl_fast_avatar_impostor_draw", true);
        this.typingAnimationEnabled = safePrefBoolean(sharedPreferences, "typing_animation", true);
        this.typingSoundEnabled = safePrefBoolean(sharedPreferences, "typing_sound", true);
        this.impostorChangeGateEnabled = safePrefBoolean(sharedPreferences, "gl_impostor_change_gate", true);
        this.riggedGroupDrawEnabled = safePrefBoolean(sharedPreferences, "gl_rigged_group_draw", true);
        this.avatarDetailGradingEnabled9192 = safePrefBoolean(sharedPreferences, "gl_avatar_detail_grading", false);
        this.attachmentBudgetCensusEnabled9192 = safePrefBoolean(sharedPreferences, "gl_attachment_budget_census", false);
        this.advancedGpuCensusEnabled9192 = safePrefBoolean(sharedPreferences, "gl_advanced_gpu_census", false);
        /* BUILD 9.178: one-time migration to the
         * new OFF default. Installs that inherited
         * the 9.174 ON default have it stored, so a
         * plain default change would never reach
         * them. Flip once, mark it, and a later
         * deliberate ON in Settings sticks. */
        if (!safePrefBoolean(sharedPreferences,
                "gl_face_verdict_cache_off_9178",
                false)) {
            sharedPreferences.edit()
                    .putBoolean("gl_face_verdict_cache",
                            false)
                    .putBoolean(
                            "gl_face_verdict_cache_off_9178",
                            true)
                    .apply();
        }
        this.faceVerdictCacheEnabled = safePrefBoolean(sharedPreferences, "gl_face_verdict_cache", false);
        this.staticMergedBatchesEnabled = safePrefBoolean(sharedPreferences, "gl_static_merged_batches", false);
        this.dynamicLightCap = this.dynamicLightingEnabled ? 6 : 0;
        this.shadowMapSize = this.shadowsEnabled ? 1024 : 0;
        this.glowStrengthLevel = com.lumiyaviewer.lumiya.ui.render.RenderSettings.snapGlowStrength(
                parseIntOrDefault(safePrefString(sharedPreferences, "gl_glow_strength", "2"), 2));
        this.glowStrength = com.lumiyaviewer.lumiya.ui.render.RenderSettings.glowStrengthValue(this.glowStrengthLevel);
        this.glowSurfaceGain = com.lumiyaviewer.lumiya.ui.render.RenderSettings.glowSurfaceGain(this.glowStrengthLevel);
        this.avatarPhysicsEnabled = safePrefBoolean(sharedPreferences, "avatar_physics", true);
        this.avatarPhysicsStrengthLevel = com.lumiyaviewer.lumiya.ui.render.RenderSettings.snapPhysicsStrength(
                parseIntOrDefault(safePrefString(sharedPreferences, "avatar_physics_strength", "2"), 2));
        this.avatarPhysicsStrength = com.lumiyaviewer.lumiya.ui.render.RenderSettings.physicsStrengthValue(this.avatarPhysicsStrengthLevel);
        // BUILD 9.45: dynamic LOD kill switch (see the
        // field). Default ON.
        this.dynamicLodEnabled = safePrefBoolean(sharedPreferences, "gl_dynamic_lod", true);
        this.drawBatchingEnabled = safePrefBoolean(sharedPreferences, "gl_draw_batching", true);
        this.occlusionCullingEnabled = safePrefBoolean(sharedPreferences, "gl_occlusion_culling", true);
        this.textureStreamingEnabled = safePrefBoolean(sharedPreferences, "gl_texture_streaming", true);
        this.spatialIncrementalEnabled = safePrefBoolean(sharedPreferences, "gl_spatial_incremental", true);
        this.crossObjectInstancingEnabled = safePrefBoolean(sharedPreferences, "gl_cross_object_instancing", true);
        this.cacheChurnGuardEnabled = safePrefBoolean(sharedPreferences, "gl_cache_churn_guard", true);
        this.gcReductionEnabled = safePrefBoolean(sharedPreferences, "gl_gc_reduction", true);
        this.shaderStateCacheEnabled = safePrefBoolean(sharedPreferences, "gl_shader_state_cache", true);
        this.cacheScanBackoffEnabled = safePrefBoolean(sharedPreferences, "gl_cache_scan_backoff", true);
        this.cacheRefetchGuardEnabled = safePrefBoolean(sharedPreferences, "gl_cache_refetch_guard", true);
        // BUILD 9.108: avatar distance tiers (see fields).
        this.avatarSimplifiedEnabled = safePrefBoolean(sharedPreferences, "gl_avatar_simplified", true);
        this.avatarComplexityEnabled = safePrefBoolean(sharedPreferences, "gl_avatar_complexity", true);
        this.avatarThrottleEnabled = safePrefBoolean(sharedPreferences, "gl_avatar_throttle", true);
        // BUILD 9.142/9.143: impostor rules (see
        // fields); distances clamped, resolutions
        // snapped to 32/64/128/256/512 by Perf9143
        // (9.142 stored values migrate nearest-step).
        this.impostorDistanceStepsEnabled = safePrefBoolean(sharedPreferences, "gl_impostor_distance_steps", true);
        this.impostorCloseDistance = com.lumiyaviewer.lumiya.render.Perf9143.clampDistance9143(parseIntOrDefault(safePrefString(sharedPreferences, "gl_impostor_close_distance", "20"), 20));
        this.impostorCloseResolution = com.lumiyaviewer.lumiya.render.Perf9143.snapResolution9143(parseIntOrDefault(safePrefString(sharedPreferences, "gl_impostor_close_resolution", "256"), 256));
        this.impostorFarDistance = com.lumiyaviewer.lumiya.render.Perf9143.clampDistance9143(parseIntOrDefault(safePrefString(sharedPreferences, "gl_impostor_far_distance", "80"), 80));
        this.impostorFarResolution = com.lumiyaviewer.lumiya.render.Perf9143.snapResolution9143(parseIntOrDefault(safePrefString(sharedPreferences, "gl_impostor_far_resolution", "64"), 64));
        this.impostorFixedResolution = com.lumiyaviewer.lumiya.render.Perf9143.snapResolution9143(parseIntOrDefault(safePrefString(sharedPreferences, "gl_impostor_fixed_resolution", "128"), 128));
        this.impostorMidEnabled = safePrefBoolean(sharedPreferences, "gl_impostor_mid_enabled", false);
        this.impostorMidDistance = com.lumiyaviewer.lumiya.render.Perf9143.clampDistance9143(parseIntOrDefault(safePrefString(sharedPreferences, "gl_impostor_mid_distance", "40"), 40));
        this.impostorMidResolution = com.lumiyaviewer.lumiya.render.Perf9143.snapResolution9143(parseIntOrDefault(safePrefString(sharedPreferences, "gl_impostor_mid_resolution", "128"), 128));
        this.farProxyEnabled = safePrefBoolean(sharedPreferences, "gl_far_proxy", false);
        this.farProxyDistance = com.lumiyaviewer.lumiya.render.Perf9161.clampDistance9161(parseIntOrDefault(safePrefString(sharedPreferences, "gl_far_proxy_distance", "64"), 64));
        this.wideBatchingEnabled = safePrefBoolean(sharedPreferences, "gl_wide_batching", true);
        // BUILD 8.0-diag: the master web-media toggle (see
        // the field). Default ON, Firestorm parity.
        this.mediaEnabled = safePrefBoolean(sharedPreferences, "enableMedia", true);
        // BUILD 9.0-diag: the voice indicator pref (see the
        // field). Default ON, Firestorm parity.
        this.voiceIndicatorEnabled = safePrefBoolean(sharedPreferences, "voiceVisualizerEnabled", true);
        this.keepWifiOn = safePrefBoolean(sharedPreferences, "keep_wifi_on", true);
        this.cloudSyncEnabled = safePrefBoolean(sharedPreferences, "sync_to_gdrive", false);
        this.voiceEnabled = safePrefBoolean(sharedPreferences, "enableVoice", false);
        this.worldSoundEnabled = safePrefBoolean(sharedPreferences, "world_sound_enabled", true);
        this.worldSoundVolume = parseVolumePercent(safePrefString(sharedPreferences, "world_sound_volume", "100"));
        this.mediaVolume = parseVolumePercent(safePrefString(sharedPreferences, "media_volume", "100"));
        this.masterSoundEnabled = safePrefBoolean(sharedPreferences, "master_sound_enabled", true);
        this.masterSoundVolume = parseVolumePercent(safePrefString(sharedPreferences, "master_sound_volume", "100"));
        this.musicEnabled = safePrefBoolean(sharedPreferences, "music_enabled", true);
        this.ambientSoundEnabled = safePrefBoolean(sharedPreferences, "ambient_sound_enabled", true);
        this.ambientSoundVolume = parseVolumePercent(safePrefString(sharedPreferences, "ambient_sound_volume", "100"));
        this.interfaceSoundEnabled = safePrefBoolean(sharedPreferences, "soundOnNotify", true);
        try {
            iCoerceIn = RangesKt.coerceIn(Integer.parseInt(safePrefString(sharedPreferences, "max_particle_count", "4096")), 0, 8192);
        } catch (Exception e) {
            iCoerceIn = 4096;
        }
        this.maxParticleCount = iCoerceIn;
        try {
            v = Integer.parseInt(safePrefString(sharedPreferences, "max_texture_downloads", "32"));
            if (v < 1) {
                v = 1;
            }
        } catch (Exception e2) {
            v = 32;
        }
        int newMaxDownloads = v;
        if (newMaxDownloads < 32) {
            try {
                sharedPreferences.edit().putString("max_texture_downloads", "32").apply();
            } catch (Exception e3) {
            }
            newMaxDownloads = 32;
        }
        if (newMaxDownloads != this.maxTextureDownloads) {
            this.maxTextureDownloads = newMaxDownloads;
            TextureCache.INSTANCE.getInstance().setMaxTextureDownloads(this.maxTextureDownloads);
        }
        this.terrainTextures = safePrefBoolean(sharedPreferences, "terrain_textures", true);
        int memLimitMb = 1024;
        try {
            memLimitMb = Integer.parseInt(safePrefString(sharedPreferences, "texture_memory_limit", "1024"));
        } catch (Exception e4) {
        }
        if (memLimitMb != 0 && memLimitMb < TEXTURE_MEMORY_FLOOR_MB) {
            try {
                sharedPreferences.edit().putString("texture_memory_limit", String.valueOf(TEXTURE_MEMORY_FLOOR_MB)).apply();
            } catch (Exception e5) {
            }
            memLimitMb = TEXTURE_MEMORY_FLOOR_MB;
        }
        try {
            String string = safePrefString(sharedPreferences, "mesh_rendering", "high");
            Intrinsics.checkNotNull(string);
            this.meshRendering = MeshRendering.valueOf(string);
        } catch (Exception e6) {
        }
        TextureMemoryTracker.setMemoryLimit(memLimitMb == 0 ? 68719476736L : ((long) memLimitMb) * 1024 * 1024);
        this.RLVEnabled = safePrefBoolean(sharedPreferences, "rlv_enabled", false);
        this.autoReconnect = safePrefBoolean(sharedPreferences, "auto_reconnect", true);
        try {
            this.maxReconnectAttempts = Integer.parseInt(safePrefString(sharedPreferences, "reconnect_attempts", "10"));
        } catch (Exception e7) {
        }
        updateCacheDir(context, sharedPreferences);
        String string2 = safePrefString(sharedPreferences, "hover_text", "huds");
        String hoverText = string2 != null ? string2 : "huds";
        if (Intrinsics.areEqual(hoverText, "all")) {
            this.hoverTextEnableHUDs = true;
            this.hoverTextEnableObjects = true;
        } else if (Intrinsics.areEqual(hoverText, "none")) {
            this.hoverTextEnableHUDs = false;
            this.hoverTextEnableObjects = false;
        } else {
            this.hoverTextEnableHUDs = true;
            this.hoverTextEnableObjects = false;
        }
        this.adaptiveGraphicsEnabled = safePrefBoolean(sharedPreferences, "gl_adaptive_graphics", false);
        this.advancedRendering = safePrefBoolean(sharedPreferences, "advanced_rendering", true);
        this.useFXAA = safePrefBoolean(sharedPreferences, "fxaa_enable", true);
        this.renderClouds = safePrefBoolean(sharedPreferences, "clouds_enable", true);
        String envMode = safePrefString(sharedPreferences, 
                "environment_mode", "region");
        this.environmentMode = envMode == null
                ? "region" : envMode;
        String string3 = safePrefString(sharedPreferences, "render_time_of_day", "sim");
        if (string3 == null) {
            string3 = "sim";
        }
        String timeOfDay = string3;
        if (StringsKt.equals(timeOfDay, "sim", true)) {
            this.forceDaylightTime = false;
            this.forceDaylightHour = 0.5f;
        } else {
            try {
                this.forceDaylightTime = true;
                this.forceDaylightHour = Float.parseFloat(timeOfDay);
            } catch (Exception e8) {
                this.forceDaylightTime = false;
                this.forceDaylightHour = 0.5f;
            }
        }
        if (prevTheme != this.themeResourceId) {
            EventBus.INSTANCE.getInstance().publish(new ThemeChangedEvent(this.themeResourceId));
        }
    }

    /* JADX INFO: compiled from: GlobalOptions.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\b\u001a\u00020\tH\u0007J\b\u0010\n\u001a\u00020\u0007H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/GlobalOptions$Companion;", "", "()V", "TEXTURE_DOWNLOADS_FLOOR", "", "TEXTURE_MEMORY_FLOOR_MB", "TEXTURE_MEMORY_UNLIMITED_BYTES", "", "getInstance", "Lcom/lumiyaviewer/lumiya/GlobalOptions;", "getTotalMemory", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final GlobalOptions getInstance() {
            return InstanceHolder.INSTANCE.getInstance();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final long getTotalMemory() {
            long totalKb = 0;
            try {
                BufferedReader bufferedReader = new BufferedReader(new FileReader("/proc/meminfo"), 8192);
                try {
                    BufferedReader reader = bufferedReader;
                    for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                        if (KtTextDefaults.startsWith$default(line, "MemTotal:", false, 2, (Object) null)) {
                            List<String> listSplit = new Regex("\\s+").split(line, 0);
                            totalKb = listSplit.size() >= 2 ? Long.parseLong(listSplit.get(1)) : 0L;
                            int size = listSplit.size();
                            for (int i = 0; i < size; i++) {
                                Debug.Log("Memory " + i + ':' + listSplit.get(i));
                            }
                        }
                    }
                    Unit unit = Unit.INSTANCE;
                    CloseableKt.closeFinally(bufferedReader, null);
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(bufferedReader, th);
                        throw th2;
                    }
                }
            } catch (Exception e) {
            }
            return totalKb;
        }
    }

    /* BUILD 9.86: apply the Adaptive-graphics minimum profile to
     * the live fields only (prefs untouched, so restore is a plain
     * updateFromPreferences re-read). Idempotent: the activity
     * re-applies each poll while floored in case a pref change
     * reload overwrote the floor. Visible avatars graded by activity (9.94). */
    /** BUILD 9.88 graded level profile. Caller re-reads prefs
     * first so caps apply to user values, never compound.
     * Visible avatars graded 3-16 by activity (9.94); LOD untouched. */
    public final void applyAdaptiveLevel(int level) {
        this.adaptiveLevel = level;
        this.adaptiveFloored = level > 0;
        if (level <= 0) return;
        /* BUILD 9.94: dynamicLodEnabled deliberately NOT forced;
         * prefs were re-read just before this call, so the
         * user's LOD choice governs at every level. */
        this.compressedTextures = true;
        if (level >= 1) {
            /* BUILD 9.95: shadows step to a 512 map at
             * level 1, off from level 2; dynamic lighting
             * caps at 3 lights at level 2, off from 3. */
            if (this.shadowMapSize > 512) this.shadowMapSize = 512;
            this.renderClouds = false;
            this.maxParticleCount = Math.min(this.maxParticleCount, 2048);
            if (this.meshRendering == MeshRendering.high)
                this.meshRendering = MeshRendering.medium;
            if (this.glowStrengthLevel > 1) {
                this.glowStrengthLevel = 1;
                this.glowStrength = 0.16f; this.glowSurfaceGain = 0.5f;
            }
        }
        if (level >= 2) {
            this.shadowMapSize = 0;
            if (this.dynamicLightCap > 3) this.dynamicLightCap = 3;
            this.textureSizeCap = Math.min(this.textureSizeCap, 512);
            this.materialsEnabled = false;
            this.glowStrengthLevel = 0;
            this.glowStrength = 0.0f; this.glowSurfaceGain = 0.0f;
            this.maxParticleCount = Math.min(this.maxParticleCount, 1024);
            if (this.meshRendering == MeshRendering.medium)
                this.meshRendering = MeshRendering.low;
            this.useFXAA = false;
        }
        if (level >= 3) {
            this.dynamicLightCap = 0;
            this.highQualityTextures = false;
            this.textureSizeCap = Math.min(this.textureSizeCap, 256);
            this.avatarPhysicsEnabled = false;
            this.avatarPhysicsStrength = 0.0f;
            this.maxParticleCount = Math.min(this.maxParticleCount, 512);
            this.meshRendering = MeshRendering.lowest;
            this.terrainTextures = false;
        }
        if (level >= 4) {
            this.maxParticleCount = Math.min(this.maxParticleCount, 256);
            this.hoverTextEnableHUDs = false;
            this.hoverTextEnableObjects = false;
        }
    }

    public final void applyAdaptiveFloor() { applyAdaptiveLevel(4); }

    public final void clearAdaptiveFloor() {
        this.adaptiveFloored = false;
        this.adaptiveLevel = 0;
    }
}
