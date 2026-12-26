package com.lumiyaviewer.lumiya.slproto.modules;

import android.opengl.Matrix;
import com.google.android.material.internal.ViewUtils;
import com.google.vr.vrcore.controller.api.AutomatedControllerConstants;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.spatial.SpatialIndex;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.SLParcelInfo;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PartData;
import com.lumiyaviewer.lumiya.slproto.prims.PartSysData;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: SLParticleSim.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\u0082\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\r\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010$\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\"\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\u0018\u0000 @2\u00020\u0001:\u0003@ABB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\u001c\u001a\u00020\u001dH\u0016J\b\u0010\u001e\u001a\u00020\u001dH\u0016J\u0010\u0010\u001f\u001a\u00020\t2\u0006\u0010 \u001a\u00020\fH\u0002J\u0010\u0010!\u001a\u00020\u001d2\u0006\u0010 \u001a\u00020\fH\u0002J\b\u0010\"\u001a\u00020\u001dH\u0002J\b\u0010#\u001a\u00020\fH\u0002J\u0018\u0010$\u001a\u00020\f2\u0006\u0010%\u001a\u00020\f2\u0006\u0010&\u001a\u00020\tH\u0002J\u0010\u0010'\u001a\u00020\u001d2\u0006\u0010(\u001a\u00020\u0006H\u0002J\u0010\u0010)\u001a\u00020\t2\u0006\u0010*\u001a\u00020+H\u0002J\u000e\u0010,\u001a\u00020\u001d2\u0006\u0010-\u001a\u00020\fJ\b\u0010.\u001a\u00020\u001dH\u0002J,\u0010/\u001a\u00020\u001d2\u0006\u00100\u001a\u00020\u001a2\u0006\u0010*\u001a\u00020+2\u0012\u00101\u001a\u000e\u0012\u0004\u0012\u000203\u0012\u0004\u0012\u00020+02H\u0002J\u0010\u00104\u001a\u00020\t2\u0006\u0010 \u001a\u00020\fH\u0002J\u0006\u00105\u001a\u00020\fJ\u0010\u00106\u001a\u00020\u001d2\u0006\u00100\u001a\u00020\u001aH\u0002J,\u00107\u001a\u00020\u001d2\u0006\u00108\u001a\u00020\u00062\f\u00109\u001a\b\u0012\u0004\u0012\u00020\f0:2\u0006\u0010;\u001a\u00020<2\u0006\u0010=\u001a\u00020\u0006J0\u0010>\u001a\u00020\u001d2\u0006\u00100\u001a\u00020\u001a2\u0006\u0010?\u001a\u00020\u00062\u0006\u0010;\u001a\u00020<2\u0006\u0010=\u001a\u00020\u00062\u0006\u0010 \u001a\u00020\fH\u0002R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000f0\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\u0010\u001a\u0012\u0012\u0004\u0012\u00020\u000f0\u0011j\b\u0012\u0004\u0012\u00020\u000f`\u00128\u0006X\u0087\u0004¢\u0006\u0002\n\u0000RN\u0010\u0013\u001aB\u0012\f\u0012\n \u0015*\u0004\u0018\u00010\f0\f\u0012\f\u0012\n \u0015*\u0004\u0018\u00010\t0\t \u0015* \u0012\f\u0012\n \u0015*\u0004\u0018\u00010\f0\f\u0012\f\u0012\n \u0015*\u0004\u0018\u00010\t0\t\u0018\u00010\u00140\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R*\u0010\u0018\u001a\u001e\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\u001a0\u0019j\u000e\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\u001a`\u001bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006C"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLParticleSim;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;)V", "adaptiveRate", "", "burstRateFactor", "clearPending", "", "fpsEstimate", "frameCount", "", "freeList", "Ljava/util/ArrayDeque;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLParticleSim$Particle;", "particles", "Ljava/util/ArrayList;", "Lkotlin/collections/ArrayList;", "pendingKills", "Ljava/util/concurrent/ConcurrentHashMap$KeySetView;", "kotlin.jvm.PlatformType", "random", "Ljava/util/Random;", "sources", "Ljava/util/HashMap;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLParticleSim$SourceState;", "Lkotlin/collections/HashMap;", "HandleCircuitReady", "", "HandleCloseCircuit", "aboveParticleLimit", "cap", "adaptRates", "clearAll", "effectiveCap", "glBlendFactor", "blendFunc", "source", "integrateParticles", "dt", "isHUDAttachment", "obj", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "onObjectKilled", "localID", "reconcile", "refreshSourcePosition", "src", "nearby", "", "Ljava/util/UUID;", "shouldAddPart", "sourceCount", "spawn", "step", "dtRaw", "visibleLocalIDs", "", "cameraPos", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "pixelMeterRatio", "stepSource", "dtFrame", "Companion", "Particle", "SourceState", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLParticleSim extends SLModule {
    public static final int MAX_PART_COUNT = 8192;
    private static final float PART_THROTTLE_RESCALE = 9.0f;
    private static final float PART_THROTTLE_THRESHOLD = 0.9f;
    private static final float PI_F = 3.1415927f;
    private float adaptiveRate;
    private float burstRateFactor;
    private volatile boolean clearPending;
    private float fpsEstimate;
    private int frameCount;
    private final ArrayDeque<Particle> freeList;
    public final ArrayList<Particle> particles;
    private final ConcurrentHashMap.KeySetView<Integer, Boolean> pendingKills;
    private final Random random;
    private final HashMap<Integer, SourceState> sources;
    /* BUILD 9.23: expired-source tombstones, localID ->
     * particleBlockGeneration that already ran to its maxAge.
     * Reconcile runs every frame over objects that still carry
     * particleData; without this, a finite system was removed
     * on expiry and re-created fresh next frame, looping
     * forever (teleport effects running constantly). Firestorm
     * only (re)creates a source when a block is unpacked, so
     * creation here requires a newer delivery generation.
     * Pruned when the object stops carrying particle data, is
     * killed, or the circuit clears. */
    private final HashMap<Integer, Integer> expiredGenerations;
    /* BUILD 9.41: scratch for world-matrix source resolution,
     * lazily allocated once -- no per-frame allocation in the
     * sim (step runs on the render thread). */
    private float[] resolveWorldScratch;
    private float[] resolveBaseScratch;
    private float[] resolveMulScratch;
    private float[] resolveQuatScratch;
    /* BUILD 9.133 allocation hunt scratch (render
     * thread, like the resolve scratch above):
     * reconcile seen-ID primitive set and the
     * shuffled source-order list, reused across
     * frames when gl_gc_reduction is ON. OFF
     * allocates exactly as 9.132. */
    private com.lumiyaviewer.lumiya.utils.IntSet9133
            seen9133;
    private ArrayList<SourceState> order9133;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final UUID NULL_UUID = new UUID(0, 0);

    /* JADX INFO: compiled from: SLParticleSim.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0006\n\u0002\u0010\b\n\u0002\b!\n\u0002\u0018\u0002\n\u0002\b\u0007\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0010\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0012\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0013\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0014\u001a\u00020\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0015\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0016\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0017\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0018\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0019\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001a\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001c\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001d\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001e\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001f\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010 \u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010!\u001a\u00020\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\"\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010#\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010$\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010%\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010&\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010'\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010(\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010)\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010*\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010+\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010,\u001a\u0004\u0018\u00010-8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010.\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010/\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u00100\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u00101\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u00102\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u00103\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u00064"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLParticleSim$Particle;", "", "()V", "a", "", "accX", "accY", "accZ", "age", "b", "blendDstGL", "", "blendSrcGL", "endA", "endB", "endG", "endGlow", "endR", "endScaleX", "endScaleY", "flags", "g", "glow", "maxAge", "offX", "offY", "offZ", "posX", "posY", "posZ", "r", "scaleX", "scaleY", "sourceLocalID", "srcX", "srcY", "srcZ", "startA", "startB", "startG", "startGlow", "startR", "startScaleX", "startScaleY", "textureID", "Ljava/util/UUID;", "tgtX", "tgtY", "tgtZ", "velX", "velY", "velZ", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Particle {
        public float accX;
        public float accY;
        public float accZ;
        public float age;
        public float endGlow;
        public int flags;
        public float glow;
        public float offX;
        public float offY;
        public float offZ;
        public float posX;
        public float posY;
        public float posZ;
        public int sourceLocalID;
        public float srcX;
        public float srcY;
        public float srcZ;
        public float startGlow;
        public UUID textureID;
        public float tgtX;
        public float tgtY;
        public float tgtZ;
        public float velX;
        public float velY;
        public float velZ;
        public float r = 1.0f;
        public float g = 1.0f;
        public float b = 1.0f;
        public float a = 1.0f;
        public float startR = 1.0f;
        public float startG = 1.0f;
        public float startB = 1.0f;
        public float startA = 1.0f;
        public float endR = 1.0f;
        public float endG = 1.0f;
        public float endB = 1.0f;
        public float endA = 1.0f;
        public float scaleX = 1.0f;
        public float scaleY = 1.0f;
        public float startScaleX = 1.0f;
        public float startScaleY = 1.0f;
        public float endScaleX = 1.0f;
        public float endScaleY = 1.0f;
        public float maxAge = 1.0f;
        public int blendSrcGL = 770;
        public int blendDstGL = 771;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLParticleSim(SLAgentCircuit agentCircuit) {
        super(agentCircuit);
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        this.sources = new HashMap<>();
        this.expiredGenerations = new HashMap<>();
        this.pendingKills = ConcurrentHashMap.newKeySet();
        this.freeList = new ArrayDeque<>();
        this.particles = new ArrayList<>();
        this.random = new Random();
        this.adaptiveRate = 0.0625f;
        this.burstRateFactor = 0.5f;
        this.fpsEstimate = 60.0f;
    }

    /* JADX INFO: compiled from: SLParticleSim.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0002\b\r\n\u0002\u0010\u000b\n\u0002\b<\b\u0002\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0003¢\u0006\u0002\u0010\u0007R\u001a\u0010\b\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\n\u0010\u000b\"\u0004\b\f\u0010\rR\u001a\u0010\u0006\u001a\u00020\u0003X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000e\u0010\u000f\"\u0004\b\u0010\u0010\u0011R\u001a\u0010\u0004\u001a\u00020\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0012\u0010\u0013\"\u0004\b\u0014\u0010\u0015R\u001a\u0010\u0016\u001a\u00020\u0017X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0018\u0010\u0019\"\u0004\b\u001a\u0010\u001bR\u001a\u0010\u001c\u001a\u00020\u0003X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001d\u0010\u000f\"\u0004\b\u001e\u0010\u0011R\u001a\u0010\u001f\u001a\u00020\u0017X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b \u0010\u0019\"\u0004\b!\u0010\u001bR\u001a\u0010\"\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b#\u0010\u000b\"\u0004\b$\u0010\rR\u001a\u0010%\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b&\u0010\u000b\"\u0004\b'\u0010\rR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b(\u0010\u000fR\u001a\u0010)\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b*\u0010\u000b\"\u0004\b+\u0010\rR\u001a\u0010,\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b-\u0010\u000b\"\u0004\b.\u0010\rR\u001a\u0010/\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b0\u0010\u000b\"\u0004\b1\u0010\rR\u001a\u00102\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b3\u0010\u000b\"\u0004\b4\u0010\rR\u001a\u00105\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b6\u0010\u000b\"\u0004\b7\u0010\rR\u001a\u00108\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b9\u0010\u000b\"\u0004\b:\u0010\rR\u001a\u0010;\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b<\u0010\u000b\"\u0004\b=\u0010\rR\u001a\u0010>\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b?\u0010\u000b\"\u0004\b@\u0010\rR\u001a\u0010A\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bB\u0010\u000b\"\u0004\bC\u0010\rR\u001a\u0010D\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bE\u0010\u000b\"\u0004\bF\u0010\rR\u001a\u0010G\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bH\u0010\u000b\"\u0004\bI\u0010\rR\u001a\u0010J\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bK\u0010\u000b\"\u0004\bL\u0010\rR\u001a\u0010M\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bN\u0010\u000b\"\u0004\bO\u0010\rR\u001a\u0010P\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bQ\u0010\u000b\"\u0004\bR\u0010\r¨\u0006S"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLParticleSim$SourceState;", "", "localID", "", "data", "Lcom/lumiyaviewer/lumiya/slproto/prims/PartSysData;", "crc", "(ILcom/lumiyaviewer/lumiya/slproto/prims/PartSysData;I)V", "accumDt", "", "getAccumDt", "()F", "setAccumDt", "(F)V", "getCrc", "()I", "setCrc", "(I)V", "getData", "()Lcom/lumiyaviewer/lumiya/slproto/prims/PartSysData;", "setData", "(Lcom/lumiyaviewer/lumiya/slproto/prims/PartSysData;)V", "dead", "", "getDead", "()Z", "setDead", "(Z)V", "frameSkip", "getFrameSkip", "setFrameSkip", "hasObjRot", "getHasObjRot", "setHasObjRot", "lastPartTime", "getLastPartTime", "setLastPartTime", "lastUpdateTime", "getLastUpdateTime", "setLastUpdateTime", "getLocalID", "objRotW", "getObjRotW", "setObjRotW", "objRotX", "getObjRotX", "setObjRotX", "objRotY", "getObjRotY", "setObjRotY", "objRotZ", "getObjRotZ", "setObjRotZ", "posX", "getPosX", "setPosX", "posY", "getPosY", "setPosY", "posZ", "getPosZ", "setPosZ", "rotW", "getRotW", "setRotW", "rotX", "getRotX", "setRotX", "rotY", "getRotY", "setRotY", "rotZ", "getRotZ", "setRotZ", "tgtX", "getTgtX", "setTgtX", "tgtY", "getTgtY", "setTgtY", "tgtZ", "getTgtZ", "setTgtZ", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class SourceState {
        private float accumDt;
        private int crc;
        private PartSysData data;
        private boolean dead;
        private int frameSkip;
        private int generation;
        private boolean hasObjRot;
        private float lastPartTime;
        private float lastUpdateTime;
        private final int localID;
        private float objRotW;
        private float objRotX;
        private float objRotY;
        private float objRotZ;
        private float posX;
        private float posY;
        private float posZ;
        private float rotW;
        private float rotX;
        private float rotY;
        private float rotZ;
        private float tgtX;
        private float tgtY;
        private float tgtZ;

        public SourceState(int localID, PartSysData data, int crc) {
            Intrinsics.checkNotNullParameter(data, "data");
            this.localID = localID;
            this.data = data;
            this.crc = crc;
            this.rotW = 1.0f;
            this.objRotW = 1.0f;
        }

        public final int getLocalID() {
            return this.localID;
        }

        public final PartSysData getData() {
            return this.data;
        }

        public final void setData(PartSysData partSysData) {
            Intrinsics.checkNotNullParameter(partSysData, "<set-?>");
            this.data = partSysData;
        }

        public final int getCrc() {
            return this.crc;
        }

        public final void setCrc(int i) {
            this.crc = i;
        }

        public final float getLastUpdateTime() {
            return this.lastUpdateTime;
        }

        public final void setLastUpdateTime(float f) {
            this.lastUpdateTime = f;
        }

        public final float getLastPartTime() {
            return this.lastPartTime;
        }

        public final void setLastPartTime(float f) {
            this.lastPartTime = f;
        }

        public final float getRotX() {
            return this.rotX;
        }

        public final void setRotX(float f) {
            this.rotX = f;
        }

        public final float getRotY() {
            return this.rotY;
        }

        public final void setRotY(float f) {
            this.rotY = f;
        }

        public final float getRotZ() {
            return this.rotZ;
        }

        public final void setRotZ(float f) {
            this.rotZ = f;
        }

        public final float getRotW() {
            return this.rotW;
        }

        public final void setRotW(float f) {
            this.rotW = f;
        }

        public final float getPosX() {
            return this.posX;
        }

        public final void setPosX(float f) {
            this.posX = f;
        }

        public final float getPosY() {
            return this.posY;
        }

        public final void setPosY(float f) {
            this.posY = f;
        }

        public final float getPosZ() {
            return this.posZ;
        }

        public final void setPosZ(float f) {
            this.posZ = f;
        }

        public final float getTgtX() {
            return this.tgtX;
        }

        public final void setTgtX(float f) {
            this.tgtX = f;
        }

        public final float getTgtY() {
            return this.tgtY;
        }

        public final void setTgtY(float f) {
            this.tgtY = f;
        }

        public final float getTgtZ() {
            return this.tgtZ;
        }

        public final void setTgtZ(float f) {
            this.tgtZ = f;
        }

        public final boolean getHasObjRot() {
            return this.hasObjRot;
        }

        public final void setHasObjRot(boolean z) {
            this.hasObjRot = z;
        }

        public final float getObjRotX() {
            return this.objRotX;
        }

        public final void setObjRotX(float f) {
            this.objRotX = f;
        }

        public final float getObjRotY() {
            return this.objRotY;
        }

        public final void setObjRotY(float f) {
            this.objRotY = f;
        }

        public final float getObjRotZ() {
            return this.objRotZ;
        }

        public final void setObjRotZ(float f) {
            this.objRotZ = f;
        }

        public final float getObjRotW() {
            return this.objRotW;
        }

        public final void setObjRotW(float f) {
            this.objRotW = f;
        }

        public final boolean getDead() {
            return this.dead;
        }

        public final void setDead(boolean z) {
            this.dead = z;
        }

        public final float getAccumDt() {
            return this.accumDt;
        }

        public final void setAccumDt(float f) {
            this.accumDt = f;
        }

        public final int getFrameSkip() {
            return this.frameSkip;
        }

        public final void setFrameSkip(int i) {
            this.frameSkip = i;
        }

        public final int getGeneration() {
            return this.generation;
        }

        public final void setGeneration(int i) {
            this.generation = i;
        }
    }

    public final int sourceCount() {
        return this.sources.size();
    }

    private final int effectiveCap() {
        int user;
        try {
            user = GlobalOptions.INSTANCE.getInstance().maxParticleCount;
        } catch (Throwable th) {
            user = 4096;
        }
        return Math.min(user, 8192);
    }

    public final void onObjectKilled(int localID) {
        this.pendingKills.add(Integer.valueOf(localID));
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCircuitReady() {
        super.HandleCircuitReady();
        this.clearPending = true;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        this.clearPending = true;
        super.HandleCloseCircuit();
    }

    private final void clearAll() {
        this.sources.clear();
        this.expiredGenerations.clear();
        this.pendingKills.clear();
        for (Particle p : this.particles) {
            this.freeList.add(p);
        }
        this.particles.clear();
    }

    public final void step(float dtRaw, Set<Integer> visibleLocalIDs, LLVector3 cameraPos, float pixelMeterRatio) {
        step(dtRaw, visibleLocalIDs, cameraPos, pixelMeterRatio, null);
    }

    /* BUILD 9.133: primitive visible-ID entry point
     * (gl_gc_reduction ON). Same step, same gating
     * answers; the set is only read, never retained. */
    public final void step(float dtRaw,
            com.lumiyaviewer.lumiya.utils.IntSet9133
                    visibleLocalIDs,
            LLVector3 cameraPos, float pixelMeterRatio,
            LLVector3 myAviPosition) {
        Intrinsics.checkNotNullParameter(visibleLocalIDs, "visibleLocalIDs");
        stepImpl9133(dtRaw, null, visibleLocalIDs,
                cameraPos, pixelMeterRatio, myAviPosition);
    }

    /* BUILD 9.41: myAviPosition threaded to source resolution
     * so worn emitters on the own avatar follow the same
     * position the renderer draws them at. */
    public final void step(float dtRaw, Set<Integer> visibleLocalIDs, LLVector3 cameraPos, float pixelMeterRatio, LLVector3 myAviPosition) {
        Intrinsics.checkNotNullParameter(visibleLocalIDs, "visibleLocalIDs");
        stepImpl9133(dtRaw, visibleLocalIDs, null,
                cameraPos, pixelMeterRatio, myAviPosition);
    }

    private final void stepImpl9133(float dtRaw,
            Set<Integer> visibleLocalIDs,
            com.lumiyaviewer.lumiya.utils.IntSet9133
                    visibleIds9133,
            LLVector3 cameraPos, float pixelMeterRatio,
            LLVector3 myAviPosition) {
        Intrinsics.checkNotNullParameter(cameraPos, "cameraPos");
        if (this.clearPending) {
            this.clearPending = false;
            clearAll();
        }
        if (dtRaw > 0.0f) {
            float fps = 1.0f / dtRaw;
            this.fpsEstimate += (fps - this.fpsEstimate) * 0.05f;
        }
        float dt = Math.min(dtRaw, 0.1f);
        reconcile(myAviPosition);
        ConcurrentHashMap.KeySetView<Integer, Boolean> pendingKills = this.pendingKills;
        Intrinsics.checkNotNullExpressionValue(pendingKills, "pendingKills");
        if (!pendingKills.isEmpty()) {
            for (Integer id : this.pendingKills) {
                this.sources.remove(id);
                this.expiredGenerations.remove(id);
            }
            this.pendingKills.clear();
        }
        this.frameCount++;
        int cap = effectiveCap();
        if (this.frameCount % 16 == 0) {
            adaptRates(cap);
        }
        if (!this.sources.isEmpty()) {
            /* BUILD 9.133: reuse the order list (same
             * contents, same shuffle algorithm and
             * random source) instead of copying
             * sources.values() into a fresh list +
             * backing array every frame. */
            ArrayList<SourceState> order;
            if (com.lumiyaviewer.lumiya.render.Perf9131
                    .gcEnabled()) {
                if (this.order9133 == null) {
                    this.order9133 = new ArrayList<>();
                } else {
                    com.lumiyaviewer.lumiya.render
                            .Perf9133.simOrderReused++;
                }
                order = this.order9133;
                order.clear();
                order.addAll(this.sources.values());
            } else {
                order = new ArrayList(this.sources.values());
            }
            Collections.shuffle(order, this.random);
            for (SourceState src : order) {
                if (!src.getDead()) {
                    if (visibleIds9133 != null
                            ? visibleIds9133.contains(
                                    src.getLocalID())
                            : visibleLocalIDs.contains(
                                    Integer.valueOf(
                                            src.getLocalID()))) {
                        src.setAccumDt(0.0f);
                        src.setFrameSkip(0);
                        Intrinsics.checkNotNull(src);
                        stepSource(src, dt, cameraPos, pixelMeterRatio, cap);
                    } else {
                        src.setAccumDt(src.getAccumDt() + dt);
                        src.setFrameSkip(src.getFrameSkip() + 1);
                        if (src.getFrameSkip() >= 8) {
                            float stepDt = src.getAccumDt();
                            src.setAccumDt(0.0f);
                            src.setFrameSkip(0);
                            Intrinsics.checkNotNull(src);
                            stepSource(src, stepDt, cameraPos, pixelMeterRatio, cap);
                        }
                    }
                }
            }
            Iterator<SourceState> it = this.sources.values().iterator();
            while (it.hasNext()) {
                SourceState src = it.next();
                if (src.getDead()) {
                    // BUILD 9.23: expiry is terminal for this
                    // delivery generation (see
                    // expiredGenerations); reconcile must not
                    // re-create it from the still-carried block.
                    this.expiredGenerations.put(
                            Integer.valueOf(src.getLocalID()),
                            Integer.valueOf(src.getGeneration()));
                    it.remove();
                }
            }
        }
        integrateParticles(dt);
    }

    private final void adaptRates(int cap) {
        float newRate;
        int count = this.particles.size();
        if (cap > 0) {
            if (count > cap * 0.875f && this.adaptiveRate < 2.0f) {
                this.adaptiveRate *= 2.0f;
            } else if (count < cap * 0.5f && this.adaptiveRate > 0.03125f) {
                this.adaptiveRate *= 0.5f;
            }
        }
        if (count >= 8192) {
            this.burstRateFactor = 0.0f;
            return;
        }
        if (count <= 0) {
            this.burstRateFactor = Math.min(1.0f, this.burstRateFactor + 0.00125f);
            return;
        }
        if (this.burstRateFactor > 0.0f) {
            newRate = RangesKt.coerceIn((cap * PART_THROTTLE_THRESHOLD) / (count / this.burstRateFactor), 0.0f, 1.0f);
        } else {
            newRate = 0.0f;
        }
        float delta = newRate - this.burstRateFactor;
        float maxDelta = Math.min(Math.max(newRate, this.burstRateFactor) * 0.1f, 0.1f);
        this.burstRateFactor += 0.5f * RangesKt.coerceIn(delta, -maxDelta, maxDelta);
        if (this.burstRateFactor == 0.0f) {
            this.burstRateFactor += 1.0E-7f;
        }
    }

    /* JADX WARN: Code duplicated, block: B:37:0x0096 A[Catch: ConcurrentModificationException -> 0x00d5, TryCatch #0 {ConcurrentModificationException -> 0x00d5, blocks: (B:8:0x0014, B:9:0x001c, B:11:0x0022, B:14:0x002d, B:16:0x0046, B:19:0x004d, B:20:0x0063, B:22:0x006b, B:27:0x007d, B:32:0x008a, B:37:0x0096, B:38:0x009c, B:39:0x00a7), top: B:53:0x0014 }] */
    private final void reconcile(LLVector3 myAviPosition) {
        SLParcelInfo parcelInfo;
        SLGridConnection gridConn = getGridConn();
        if (gridConn == null || (parcelInfo = gridConn.parcelInfo) == null) {
            return;
        }
        Map<UUID, SLObjectInfo> map = parcelInfo.allObjectsNearby;
        /* BUILD 9.133: primitive seen set reused
         * across frames (was a fresh HashSet with a
         * node + boxed Integer per particle-bearing
         * object, every frame). OFF: exact 9.132. */
        final boolean gc9133 = com.lumiyaviewer.lumiya
                .render.Perf9131.gcEnabled();
        HashSet seen = null;
        com.lumiyaviewer.lumiya.utils.IntSet9133
                seenIds = null;
        if (gc9133) {
            if (this.seen9133 == null) {
                this.seen9133 = new com.lumiyaviewer
                        .lumiya.utils.IntSet9133(256);
            }
            seenIds = this.seen9133;
            seenIds.clear();
        } else {
            seen = new HashSet();
        }
        try {
            for (SLObjectInfo obj : map.values()) {
                PartSysData data = obj.particleData;
                if (data != null) {
                    int localID = obj.getLocalID();
                    if (seenIds != null) {
                        if (seenIds.add(localID)) {
                            com.lumiyaviewer.lumiya
                                    .render.Perf9133
                                    .simSeenEntries++;
                        }
                    } else {
                        seen.add(Integer.valueOf(localID));
                    }
                    SourceState existing = this.sources.get(Integer.valueOf(localID));
                    if (existing == null) {
                        // BUILD 9.23: do not resurrect a source
                        // that already expired at this delivery
                        // generation; a re-set system arrives as
                        // a newer generation and creates afresh.
                        Integer expired = this.expiredGenerations.get(Integer.valueOf(localID));
                        if (!isHUDAttachment(obj)
                                && (expired == null
                                    || expired.intValue() != obj.particleBlockGeneration)) {
                            SourceState src = new SourceState(localID, data, obj.particleBlockCRC);
                            src.setGeneration(obj.particleBlockGeneration);
                            refreshSourcePosition(src, obj, map, myAviPosition);
                            this.sources.put(Integer.valueOf(localID), src);
                            this.expiredGenerations.remove(Integer.valueOf(localID));
                        }
                    } else {
                        if (existing.getCrc() != obj.particleBlockCRC) {
                            if (existing.getDead()) {
                                // BUILD 9.23: an expired source
                                // receiving a changed block is a
                                // fresh system (Firestorm drops
                                // the dead source and unpacks a
                                // new one), even when maxAge and
                                // startAge are unchanged.
                                existing.setLastUpdateTime(0.0f);
                                existing.setLastPartTime(0.0f);
                            }
                            PartSysData old = existing.getData();
                            boolean z = true;
                            if (!(data.maxAge == 0.0f)) {
                                if (data.maxAge == old.maxAge) {
                                    if (data.startAge != old.startAge) {
                                        z = false;
                                    }
                                    if (!z) {
                                        existing.setLastUpdateTime(0.0f);
                                        existing.setLastPartTime(0.0f);
                                    }
                                } else {
                                    existing.setLastUpdateTime(0.0f);
                                    existing.setLastPartTime(0.0f);
                                }
                            }
                            existing.setData(data);
                            existing.setCrc(obj.particleBlockCRC);
                            existing.setDead(false);
                        }
                        // BUILD 9.23: a live source consumes every
                        // newer delivery generation without reset
                        // (same-CRC re-delivery is not a restart,
                        // Firestorm unpackPSS parity), so its
                        // eventual expiry tombstones the latest
                        // generation, not a stale one.
                        existing.setGeneration(obj.particleBlockGeneration);
                        refreshSourcePosition(existing, obj, map, myAviPosition);
                    }
                }
            }
            if (!this.sources.isEmpty()) {
                Iterator<Integer> it = this.sources.keySet().iterator();
                while (it.hasNext()) {
                    Integer seenKey = it.next();
                    if (!(seenIds != null
                            ? seenIds.contains(
                                    seenKey.intValue())
                            : seen.contains(seenKey))) {
                        it.remove();
                    }
                }
            }
            if (!this.expiredGenerations.isEmpty()) {
                // BUILD 9.23: tombstones live only while the
                // object still carries the expired block; a
                // cleared system (llParticleSystem([])) or a
                // departed object drops the tombstone so a
                // later re-set plays again.
                Iterator<Integer> it2 = this.expiredGenerations.keySet().iterator();
                while (it2.hasNext()) {
                    Integer seenKey2 = it2.next();
                    if (!(seenIds != null
                            ? seenIds.contains(
                                    seenKey2.intValue())
                            : seen.contains(seenKey2))) {
                        it2.remove();
                    }
                }
            }
        } catch (ConcurrentModificationException e) {
        }
    }

    /* BUILD 9.41 (Nessa 2026-12-14): worn attachment emitter
     * particles did not follow their source. The position read
     * here was getAbsolutePosition() -- the parent chain summed
     * with no rotation at any level, no attachment joint, no
     * avatar turning -- so a worn emitter's spawn point stayed
     * in world axes while the attachment moved, and a child
     * prim of a rotating linkset orbited wrong. Firestorm keys
     * spawn and FOLLOW_SRC off getRenderPosition() every
     * update (llviewerpartsource.cpp); the maintained
     * equivalents here are the object worldMatrix (non-
     * attachment; root prims identical to the legacy read) and
     * the drawable attachment-point world matrix composed with
     * the object's local world matrix (worn). objRot comes
     * from the same matrix, so cone direction follows too.
     * Legacy absolute position remains only when no matrix
     * exists. Visible set, spawn gating, tombstones and
     * parsing are untouched. */
    private final void refreshSourcePosition(SourceState src,
            SLObjectInfo obj, Map<UUID, ? extends SLObjectInfo> nearby,
            LLVector3 myAviPosition) {
        if (this.resolveWorldScratch == null) {
            this.resolveWorldScratch = new float[16];
            this.resolveBaseScratch = new float[16];
            this.resolveMulScratch = new float[16];
            this.resolveQuatScratch = new float[4];
        }
        float[] world = this.resolveWorldScratch;
        if (resolveWorldMatrix(obj, myAviPosition, world,
                this.resolveBaseScratch, this.resolveMulScratch)) {
            src.setPosX(world[12]);
            src.setPosY(world[13]);
            src.setPosZ(world[14]);
            quaternionFromWorldMatrix(world, this.resolveQuatScratch);
            src.setHasObjRot(true);
            src.setObjRotX(this.resolveQuatScratch[0]);
            src.setObjRotY(this.resolveQuatScratch[1]);
            src.setObjRotZ(this.resolveQuatScratch[2]);
            src.setObjRotW(this.resolveQuatScratch[3]);
        } else {
            LLVector3 pos = obj.getAbsolutePosition();
            src.setPosX(pos.getX());
            src.setPosY(pos.getY());
            src.setPosZ(pos.getZ());
            LLQuaternion rot = obj.getRotation();
            if (rot != null) {
                src.setHasObjRot(true);
                src.setObjRotX(rot.getX());
                src.setObjRotY(rot.getY());
                src.setObjRotZ(rot.getZ());
                src.setObjRotW(rot.getW());
            } else {
                src.setHasObjRot(false);
            }
        }
        UUID targetID = src.getData().targetUUID;
        SLObjectInfo target = (targetID == null || Intrinsics.areEqual(targetID, NULL_UUID)) ? null : nearby.get(targetID);
        if (target != null) {
            if (resolveWorldMatrix(target, myAviPosition, world,
                    this.resolveBaseScratch, this.resolveMulScratch)) {
                src.setTgtX(world[12]);
                src.setTgtY(world[13]);
                src.setTgtZ(world[14]);
            } else {
                LLVector3 tp = target.getAbsolutePosition();
                src.setTgtX(tp.getX());
                src.setTgtY(tp.getY());
                src.setTgtZ(tp.getZ());
            }
            return;
        }
        src.setTgtX(src.getPosX());
        src.setTgtY(src.getPosY());
        src.setTgtZ(src.getPosZ());
    }

    private boolean resolveWorldMatrix(SLObjectInfo obj,
            LLVector3 myAviPosition, float[] out, float[] base,
            float[] mul) {
        SLObjectInfo avatar = ancestorAvatar(obj);
        DrawableAvatar drawable = avatar != null
                ? SpatialIndex.INSTANCE.getInstance()
                        .getDrawableAvatar(avatar)
                : null;
        return resolveWorldMatrix(obj, myAviPosition, drawable, out,
                base, mul);
    }

    private static SLObjectInfo ancestorAvatar(SLObjectInfo obj) {
        SLObjectInfo cur = obj;
        int guard = 0;
        while (cur != null && guard < 64) {
            SLObjectInfo parent = cur.getParentObject();
            if (parent == null) {
                return null;
            }
            if (parent.isAvatar()) {
                return parent;
            }
            cur = parent;
            guard++;
        }
        return null;
    }

    /* Compose seam (package-visible for the rig): out =
     * base x local, through scratch so out may alias neither. */
    static void composeWorldMatrix(float[] base, float[] local,
            float[] out, float[] scratch) {
        Matrix.multiplyMM(scratch, 0, base, 0, local, 0);
        System.arraycopy(scratch, 0, out, 0, 16);
    }

    /* Resolve an object's world matrix for particle spawn /
     * follow. Attachment (ancestor avatar): the attachment
     * root's point id selects the joint matrix; HUD points
     * bail (HUD emitters are excluded, a HUD target keeps the
     * legacy read). With a drawable avatar the base is the
     * attachment point world matrix; without one (or before
     * its skeleton is built) the base falls back to the avatar
     * world matrix -- still rotation-correct, just not
     * joint-posed. The object's own worldMatrix is the local
     * chain under the avatar (updateWorldMatrix treats an
     * avatar parent as identity), so base x local is the drawn
     * placement. Non-attachment: the maintained worldMatrix
     * (root prims identical to legacy); an avatar source uses
     * avatarWorldMatrix. False when no matrix exists -- the
     * caller keeps the legacy absolute position. */
    static boolean resolveWorldMatrix(SLObjectInfo obj,
            LLVector3 myAviPosition, DrawableAvatar drawable,
            float[] out, float[] base, float[] mul) {
        SLObjectInfo cur = obj;
        SLObjectInfo root = null;
        SLObjectInfo avatar = null;
        int guard = 0;
        while (cur != null && guard < 64) {
            SLObjectInfo parent = cur.getParentObject();
            if (parent == null) {
                break;
            }
            if (parent.isAvatar()) {
                avatar = parent;
                root = cur;
                break;
            }
            cur = parent;
            guard++;
        }
        if (avatar != null) {
            int pointID = root.getAttachmentID();
            if (isHUDAttachmentPoint(pointID)) {
                return false;
            }
            float[] local = obj.getWorldMatrix();
            if (local == null) {
                return false;
            }
            if (drawable != null && drawable
                    .getAttachmentPointWorldMatrix(pointID,
                            myAviPosition, base)) {
                composeWorldMatrix(base, local, out, mul);
                return true;
            }
            if (avatarWorldMatrix(avatar, myAviPosition, base, mul)) {
                composeWorldMatrix(base, local, out, mul);
                return true;
            }
            return false;
        }
        if (obj.isAvatar()) {
            return avatarWorldMatrix(obj, myAviPosition, out, mul);
        }
        float[] worldMatrix = obj.getWorldMatrix();
        if (worldMatrix == null) {
            return false;
        }
        System.arraycopy(worldMatrix, 0, out, 0, 16);
        return true;
    }

    /* Avatar world matrix, mirroring DrawableAvatarStub
     * .getWorldMatrix without allocating: own avatar unseated
     * is translate(myAviPosition) x rotation-inverse (the
     * position the renderer draws); seated or other avatars
     * copy the maintained worldMatrix (vehicle chain included
     * when seated). */
    static boolean avatarWorldMatrix(SLObjectInfo avatar,
            LLVector3 myAviPosition, float[] out, float[] mul) {
        if (avatar instanceof SLObjectAvatarInfo
                && ((SLObjectAvatarInfo) avatar).getIsMyAvatarField()
                && avatar.getParentID() == 0
                && myAviPosition != null) {
            LLQuaternion rotation = avatar.getRotation();
            if (rotation == null) {
                return false;
            }
            Matrix.setIdentityM(out, 0);
            Matrix.translateM(out, 0, myAviPosition.getX(),
                    myAviPosition.getY(), myAviPosition.getZ());
            Matrix.multiplyMM(mul, 0, out, 0,
                    rotation.getInverseMatrix(), 0);
            System.arraycopy(mul, 0, out, 0, 16);
            return true;
        }
        float[] worldMatrix = avatar.getWorldMatrix();
        if (worldMatrix == null) {
            return false;
        }
        System.arraycopy(worldMatrix, 0, out, 0, 16);
        return true;
    }

    static boolean isHUDAttachmentPoint(int pointID) {
        if (pointID < 1 || pointID >= 56) {
            return false;
        }
        SLAttachmentPoint point =
                SLAttachmentPoint.attachmentPoints[pointID];
        return point != null && point.getIsHUD();
    }

    /* objRot from a world matrix: quaternion of the normalized
     * 3x3, taken as-is. Despite its name, LLQuaternion
     * .getInverseMatrix() -- what calculateWorldMatrix
     * composes -- is the standard R(q) in column-major (its
     * getMatrix() is the transpose), the same rotation
     * quatRotate(dir, q) applies. So the extracted quaternion
     * makes a root prim's cone direction identical to the
     * legacy raw-rotation read, while composed chains rotate
     * correctly. Rig-pinned in ParticleFollowRigTest (the
     * conjugate was tried first and the rig rejected it). */
    static void quaternionFromWorldMatrix(float[] m, float[] q) {
        float l0 = (float) Math.sqrt(m[0] * m[0] + m[1] * m[1]
                + m[2] * m[2]);
        float l1 = (float) Math.sqrt(m[4] * m[4] + m[5] * m[5]
                + m[6] * m[6]);
        float l2 = (float) Math.sqrt(m[8] * m[8] + m[9] * m[9]
                + m[10] * m[10]);
        if (l0 < 1.0E-6f || l1 < 1.0E-6f || l2 < 1.0E-6f) {
            q[0] = 0.0f;
            q[1] = 0.0f;
            q[2] = 0.0f;
            q[3] = 1.0f;
            return;
        }
        // Column-major: r[row][col] = m[col * 4 + row].
        float r00 = m[0] / l0;
        float r10 = m[1] / l0;
        float r20 = m[2] / l0;
        float r01 = m[4] / l1;
        float r11 = m[5] / l1;
        float r21 = m[6] / l1;
        float r02 = m[8] / l2;
        float r12 = m[9] / l2;
        float r22 = m[10] / l2;
        float trace = r00 + r11 + r22;
        float x;
        float y;
        float z;
        float w;
        if (trace > 0.0f) {
            float s = (float) Math.sqrt(trace + 1.0f) * 2.0f;
            w = 0.25f * s;
            x = (r21 - r12) / s;
            y = (r02 - r20) / s;
            z = (r10 - r01) / s;
        } else if (r00 > r11 && r00 > r22) {
            float s = (float) Math.sqrt(1.0f + r00 - r11 - r22) * 2.0f;
            w = (r21 - r12) / s;
            x = 0.25f * s;
            y = (r01 + r10) / s;
            z = (r02 + r20) / s;
        } else if (r11 > r22) {
            float s = (float) Math.sqrt(1.0f + r11 - r00 - r22) * 2.0f;
            w = (r02 - r20) / s;
            x = (r01 + r10) / s;
            y = 0.25f * s;
            z = (r12 + r21) / s;
        } else {
            float s = (float) Math.sqrt(1.0f + r22 - r00 - r11) * 2.0f;
            w = (r10 - r01) / s;
            x = (r02 + r20) / s;
            y = (r12 + r21) / s;
            z = 0.25f * s;
        }
        float len = (float) Math.sqrt(x * x + y * y + z * z + w * w);
        if (len < 1.0E-6f) {
            q[0] = 0.0f;
            q[1] = 0.0f;
            q[2] = 0.0f;
            q[3] = 1.0f;
            return;
        }
        q[0] = x / len;
        q[1] = y / len;
        q[2] = z / len;
        q[3] = w / len;
    }

    private final boolean isHUDAttachment(SLObjectInfo obj) {
        SLObjectInfo parent;
        boolean z;
        SLAttachmentPoint point;
        SLObjectInfo cur = obj;
        int guard = 0;
        while (cur != null) {
            int guard2 = guard + 1;
            if (guard >= 64 || (parent = cur.getParentObject()) == null) {
                return false;
            }
            if (parent.isAvatar()) {
                int pointID = cur.getAttachmentID();
                if (1 > pointID || pointID >= 56) {
                    z = false;
                } else {
                    z = true;
                }
                if (!z || (point = SLAttachmentPoint.attachmentPoints[pointID]) == null || !point.getIsHUD()) {
                    return false;
                }
                return true;
            }
            cur = parent;
            guard = guard2;
        }
        return false;
    }

    private final boolean aboveParticleLimit(int cap) {
        return cap <= 0 || this.particles.size() > cap;
    }

    private final boolean shouldAddPart(int cap) {
        int count = this.particles.size();
        if (count >= 8192 || this.fpsEstimate < 4.0f) {
            return false;
        }
        if (cap > 0 && count > cap * PART_THROTTLE_THRESHOLD) {
            float skip = ((count / cap) - PART_THROTTLE_THRESHOLD) * PART_THROTTLE_RESCALE;
            return this.random.nextFloat() >= skip;
        }
        return true;
    }

    private final void stepSource(SourceState src, float dtFrame, LLVector3 cameraPos, float pixelMeterRatio, int cap) {
        PartSysData data = src.getData();
        PartData pd = data.partData;
        float skipBase = src.getLastUpdateTime();
        src.setLastUpdateTime(src.getLastUpdateTime() + dtFrame);
        float dtUpdate = src.getLastUpdateTime() - src.getLastPartTime();
        float maxDist = Math.max(1.0f, data.burstRate * 10.0f);
        if (dtUpdate > maxDist) {
            dtUpdate = maxDist;
        }
        float limitedRate = 0.0f;
        int i = 0;
        char c = 1;
        if (!(data.maxAge == 0.0f) && data.startAge + src.getLastUpdateTime() + dtUpdate > data.maxAge) {
            src.setDead(true);
            return;
        }
        boolean firstRun = skipBase <= 0.0f;
        while (true) {
            if (dtUpdate > data.burstRate || firstRun) {
                float wx = data.angularVelocity[i];
                float wy = data.angularVelocity[c];
                float wz = data.angularVelocity[2];
                float wLen = (float) Math.sqrt((wx * wx) + (wy * wy) + (wz * wz));
                if (!(wLen == limitedRate)) {
                    float angle = dtFrame * wLen;
                    float s = ((float) Math.sin(angle * 0.5f)) / wLen;
                    float qx = wx * s;
                    float qy = wy * s;
                    float qz = wz * s;
                    float oldLastUpdate = angle * 0.5f;
                    float qw = (float) Math.cos(oldLastUpdate);
                    float nx = (((src.getRotX() * qw) + (src.getRotW() * qx)) + (src.getRotZ() * qy)) - (src.getRotY() * qz);
                    float ny = ((src.getRotY() * qw) - (src.getRotZ() * qx)) + (src.getRotW() * qy) + (src.getRotX() * qz);
                    float nz = (((src.getRotZ() * qw) + (src.getRotY() * qx)) - (src.getRotX() * qy)) + (src.getRotW() * qz);
                    float qw2 = (((src.getRotW() * qw) - (src.getRotX() * qx)) - (src.getRotY() * qy)) - (src.getRotZ() * qz);
                    src.setRotX(nx);
                    src.setRotY(ny);
                    src.setRotZ(nz);
                    src.setRotW(qw2);
                } else {
                    src.setRotX(0.0f);
                    src.setRotY(0.0f);
                    src.setRotZ(0.0f);
                    src.setRotW(1.0f);
                }
                if (aboveParticleLimit(cap)) {
                    src.setLastPartTime(src.getLastUpdateTime());
                    return;
                }
                float maxShortSide = Math.max(Math.max(Math.min(pd.startScale[0], pd.startScale[1]), Math.min(pd.endScale[0], pd.endScale[1])), Math.min((pd.startScale[0] + pd.endScale[0]) * 0.5f, (pd.startScale[1] + pd.endScale[1]) * 0.5f));
                float maxDist2 = maxShortSide * pixelMeterRatio;
                if (maxDist2 < 0.25f) {
                    src.setLastPartTime(src.getLastUpdateTime());
                    return;
                }
                float dx = src.getPosX() - cameraPos.getX();
                float dy = src.getPosY() - cameraPos.getY();
                float dz = src.getPosZ() - cameraPos.getZ();
                float dist = (float) Math.sqrt((dx * dx) + (dy * dy) + (dz * dz));
                float limitedRate2 = 0.0f;
                if (dist - maxDist2 > 0.0f) {
                    float refMin = Math.min(this.adaptiveRate, 1.0f);
                    if ((dist - maxDist2) * refMin > pd.maxAge - 0.2f) {
                        src.setLastPartTime(src.getLastUpdateTime());
                        return;
                    }
                    limitedRate2 = ((dist - maxDist2) * refMin) / pd.maxAge;
                }
                float maxShortSide2 = this.burstRateFactor;
                float skipBase2 = Math.max(1.0f - maxShortSide2, limitedRate2);
                int i2 = 0;
                while (i2 < data.burstPartCount) {
                    i2++;
                    if (this.random.nextFloat() >= skipBase2 && this.shouldAddPart(cap)) {
                        spawn(src);
                        if (this.particles.size() >= 8192) {
                            break;
                        }
                    }
                }
                src.setLastPartTime(src.getLastUpdateTime());
                dtUpdate -= data.burstRate;
                firstRun = false;
                i = 0;
                c = 1;
                limitedRate = 0.0f;
                skipBase = skipBase;
                maxDist = maxDist;
            } else {
                return;
            }
        }
    }

    private final void spawn(SourceState src) {
        float effRadius;
        boolean z;
        boolean z2;
        int i;
        float mx;
        float my;
        float mz;
        PartSysData data = src.getData();
        PartData pd = data.partData;
        Particle p = this.freeList.poll();
        if (p == null) {
            p = new Particle();
        }
        p.sourceLocalID = src.getLocalID();
        p.flags = pd.flags;
        p.maxAge = pd.maxAge;
        p.age = 0.0f;
        p.startR = pd.startColor[0];
        p.startG = pd.startColor[1];
        p.startB = pd.startColor[2];
        p.startA = pd.startColor[3];
        p.endR = pd.endColor[0];
        p.endG = pd.endColor[1];
        p.endB = pd.endColor[2];
        p.endA = pd.endColor[3];
        p.r = p.startR;
        p.g = p.startG;
        p.b = p.startB;
        p.a = p.startA;
        p.startScaleX = pd.startScale[0];
        p.startScaleY = pd.startScale[1];
        p.endScaleX = pd.endScale[0];
        p.endScaleY = pd.endScale[1];
        p.scaleX = p.startScaleX;
        p.scaleY = p.startScaleY;
        p.startGlow = pd.startGlow;
        p.endGlow = pd.endGlow;
        p.glow = pd.startGlow;
        p.accX = data.partAccel[0];
        p.accY = data.partAccel[1];
        p.accZ = data.partAccel[2];
        p.blendSrcGL = glBlendFactor(pd.blendFuncSource, true);
        p.blendDstGL = glBlendFactor(pd.blendFuncDest, false);
        p.textureID = Intrinsics.areEqual(data.partImageID, NULL_UUID) ? null : data.partImageID;
        p.srcX = src.getPosX();
        p.srcY = src.getPosY();
        p.srcZ = src.getPosZ();
        p.tgtX = src.getTgtX();
        p.tgtY = src.getTgtY();
        p.tgtZ = src.getTgtZ();
        p.offX = 0.0f;
        p.offY = 0.0f;
        p.offZ = 0.0f;
        if ((pd.flags & 16) != 0 || (pd.flags & 128) != 0) {
            effRadius = 0.0f;
        } else {
            effRadius = data.burstRadius;
        }
        float speed = data.burstSpeedMin + (this.random.nextFloat() * (data.burstSpeedMax - data.burstSpeedMin));
        float dirX = 0.0f;
        float dirY = 0.0f;
        float dirZ = 0.0f;
        if ((data.pattern & 1) == 0) {
            if ((data.pattern & 2) != 0) {
                while (true) {
                    mx = (this.random.nextFloat() * 2.0f) - 1.0f;
                    my = (this.random.nextFloat() * 2.0f) - 1.0f;
                    mz = (this.random.nextFloat() * 2.0f) - 1.0f;
                    float m2 = (mx * mx) + (my * my) + (mz * mz);
                    if (m2 <= 1.0f && m2 >= 0.01f) {
                        break;
                    }
                }
                dirX = mx;
                dirY = my;
                dirZ = mz;
            } else if ((data.pattern & 4) != 0 || (data.pattern & 8) != 0) {
                float angle = data.innerAngle + (this.random.nextFloat() * (data.outerAngle - data.innerAngle));
                if (this.random.nextFloat() < 0.5f) {
                    angle = -angle;
                }
                float[] t = INSTANCE.rotVecX(0.0f, 0.0f, 1.0f, angle);
                float vx = t[0];
                float vy = t[1];
                float vz = t[2];
                if ((data.pattern & 8) != 0) {
                    float[] t2 = INSTANCE.rotVecZ(vx, vy, vz, this.random.nextFloat() * 4.0f * 3.1415927f);
                    vx = t2[0];
                    vy = t2[1];
                    i = 2;
                    vz = t2[2];
                } else {
                    i = 2;
                }
                if ((data.flags & i) == 0) {
                    float[] t3 = INSTANCE.rotVecX(vx, vy, vz, data.outerAngle);
                    vx = t3[0];
                    vy = t3[1];
                    vz = t3[2];
                }
                dirX = vx;
                dirY = vy;
                dirZ = vz;
            }
        }
        if ((data.pattern & 4) == 0 && (data.pattern & 8) == 0) {
            z = false;
            z2 = true;
        } else {
            if (src.getHasObjRot()) {
                float[] t4 = INSTANCE.quatRotate(dirX, dirY, dirZ, src.getObjRotX(), src.getObjRotY(), src.getObjRotZ(), src.getObjRotW());
                dirX = t4[0];
                dirY = t4[1];
                dirZ = t4[2];
            }
            float[] t5 = INSTANCE.quatRotate(dirX, dirY, dirZ, src.getRotX(), src.getRotY(), src.getRotZ(), src.getRotW());
            z = false;
            dirX = t5[0];
            z2 = true;
            dirY = t5[1];
            dirZ = t5[2];
        }
        p.posX = src.getPosX() + (effRadius * dirX);
        p.posY = src.getPosY() + (effRadius * dirY);
        p.posZ = src.getPosZ() + (effRadius * dirZ);
        if ((data.pattern & 14) == 0) {
            z = z2;
        }
        boolean isDropOrElse = z;
        if (isDropOrElse) {
            p.velX = 0.0f;
            p.velY = 0.0f;
            p.velZ = 0.0f;
        } else {
            p.velX = dirX * speed;
            p.velY = dirY * speed;
            p.velZ = dirZ * speed;
        }
        this.particles.add(p);
    }

    private final void integrateParticles(float dt) {
        int i = this.particles.size() - 1;
        while (i >= 0) {
            Particle particle = this.particles.get(i);
            Intrinsics.checkNotNullExpressionValue(particle, "get(...)");
            Particle p = particle;
            SourceState src = this.sources.get(Integer.valueOf(p.sourceLocalID));
            if (src != null) {
                p.srcX = src.getPosX();
                p.srcY = src.getPosY();
                p.srcZ = src.getPosZ();
                p.tgtX = src.getTgtX();
                p.tgtY = src.getTgtY();
                p.tgtZ = src.getTgtZ();
            }
            float curTime = p.age + dt;
            float frac = p.maxAge > 0.0f ? curTime / p.maxAge : 1.0f;
            if ((p.flags & 16) != 0) {
                p.posX = p.srcX + p.offX;
                p.posY = p.srcY + p.offY;
                p.posZ = p.srcZ + p.offZ;
            }
            if ((p.flags & 8) != 0) {
                float damp = 1.0f - (dt * 0.1f);
                p.velX *= damp;
                p.velY *= damp;
                p.velZ *= damp;
            }
            if ((p.flags & 64) != 0) {
                float remaining = p.maxAge - p.age;
                if (remaining > 0.0f) {
                    float step = RangesKt.coerceIn(dt / remaining, 0.0f, 0.1f) * 5.0f;
                    float dxv = (p.tgtX - p.posX) / remaining;
                    float dyv = (p.tgtY - p.posY) / remaining;
                    float dzv = (p.tgtZ - p.posZ) / remaining;
                    p.velX = (p.velX * (1.0f - step)) + (step * dxv);
                    p.velY = (p.velY * (1.0f - step)) + (step * dyv);
                    p.velZ = (p.velZ * (1.0f - step)) + (step * dzv);
                }
                p.posX += (p.velX * dt) + (dt * 0.5f * dt * p.accX);
                p.posY += (p.velY * dt) + (dt * 0.5f * dt * p.accY);
                p.posZ += (p.velZ * dt) + (0.5f * dt * dt * p.accZ);
                p.velX += p.accX * dt;
                p.velY += p.accY * dt;
                p.velZ += p.accZ * dt;
            } else if ((p.flags & 128) != 0) {
                float dxv2 = p.tgtX - p.srcX;
                float dyv2 = p.tgtY - p.srcY;
                float dzv2 = p.tgtZ - p.srcZ;
                p.posX = p.srcX + (frac * dxv2);
                p.posY = p.srcY + (frac * dyv2);
                p.posZ = p.srcZ + (frac * dzv2);
                p.velX = dxv2;
                p.velY = dyv2;
                p.velZ = dzv2;
            } else {
                p.posX += (p.velX * dt) + (dt * 0.5f * dt * p.accX);
                p.posY += (p.velY * dt) + (dt * 0.5f * dt * p.accY);
                p.posZ += (p.velZ * dt) + (dt * 0.5f * dt * p.accZ);
                p.velX += p.accX * dt;
                p.velY += p.accY * dt;
                p.velZ += p.accZ * dt;
            }
            if ((p.flags & 4) != 0) {
                float dz = p.posZ - p.srcZ;
                if (dz < 0.0f) {
                    p.posZ += (-2.0f) * dz;
                    p.velZ *= -0.75f;
                }
            }
            if ((p.flags & 16) != 0) {
                p.offX = p.posX - p.srcX;
                p.offY = p.posY - p.srcY;
                p.offZ = p.posZ - p.srcZ;
            }
            if ((p.flags & 1) != 0) {
                p.r = p.startR + ((p.endR - p.startR) * frac);
                p.g = p.startG + ((p.endG - p.startG) * frac);
                p.b = p.startB + ((p.endB - p.startB) * frac);
                p.a = p.startA + ((p.endA - p.startA) * frac);
            }
            if ((p.flags & 2) != 0) {
                p.scaleX = p.startScaleX + ((p.endScaleX - p.startScaleX) * frac);
                p.scaleY = p.startScaleY + ((p.endScaleY - p.startScaleY) * frac);
            }
            p.glow = p.startGlow + ((p.endGlow - p.startGlow) * frac);
            p.age = curTime;
            if (curTime > p.maxAge) {
                int lastIndex = this.particles.size() - 1;
                if (i != lastIndex) {
                    this.particles.set(i, this.particles.get(lastIndex));
                    i++;
                }
                this.particles.remove(lastIndex);
                this.freeList.add(p);
            }
            i--;
        }
    }

    private final int glBlendFactor(int blendFunc, boolean source) {
        switch (blendFunc) {
            case 0:
                return 1;
            case 1:
                return 0;
            case 2:
                return 774;
            case 3:
                return ViewUtils.EDGE_TO_EDGE_FLAGS;
            case 4:
                return 775;
            case 5:
                return 769;
            case 6:
            case 8:
            default:
                return source ? 770 : 771;
            case 7:
                return 770;
            case 9:
                return 771;
        }
    }

    /* JADX INFO: compiled from: SLParticleSim.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0010\u0014\n\u0002\b\u000b\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J>\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\b2\u0006\u0010\u000e\u001a\u00020\b2\u0006\u0010\u000f\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\b2\u0006\u0010\u0011\u001a\u00020\b2\u0006\u0010\u0012\u001a\u00020\b2\u0006\u0010\u0013\u001a\u00020\bJ&\u0010\u0014\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\b2\u0006\u0010\u000e\u001a\u00020\b2\u0006\u0010\u000f\u001a\u00020\b2\u0006\u0010\u0015\u001a\u00020\bJ&\u0010\u0016\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\b2\u0006\u0010\u000e\u001a\u00020\b2\u0006\u0010\u000f\u001a\u00020\b2\u0006\u0010\u0015\u001a\u00020\bR\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLParticleSim$Companion;", "", "()V", "MAX_PART_COUNT", "", "NULL_UUID", "Ljava/util/UUID;", "PART_THROTTLE_RESCALE", "", "PART_THROTTLE_THRESHOLD", "PI_F", "quatRotate", "", "x", "y", "z", AutomatedControllerConstants.OrientationEvent.QX_KEY, AutomatedControllerConstants.OrientationEvent.QY_KEY, AutomatedControllerConstants.OrientationEvent.QZ_KEY, AutomatedControllerConstants.OrientationEvent.QW_KEY, "rotVecX", "angle", "rotVecZ", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final float[] rotVecX(float x, float y, float z, float angle) {
            float c = (float) Math.cos(angle);
            float s = (float) Math.sin(angle);
            return new float[]{x, (y * c) - (z * s), (y * s) + (z * c)};
        }

        public final float[] rotVecZ(float x, float y, float z, float angle) {
            float c = (float) Math.cos(angle);
            float s = (float) Math.sin(angle);
            return new float[]{(x * c) - (y * s), (x * s) + (y * c), z};
        }

        public final float[] quatRotate(float x, float y, float z, float qx, float qy, float qz, float qw) {
            float cx1 = (qy * z) - (qz * y);
            float cy1 = (qz * x) - (qx * z);
            float cz1 = (qx * y) - (qy * x);
            float tx = (qw * x) + cx1;
            float ty = (qw * y) + cy1;
            float tz = (qw * z) + cz1;
            float cx2 = (qy * tz) - (qz * ty);
            float cy2 = (qz * tx) - (qx * tz);
            float cz2 = (qx * ty) - (qy * tx);
            return new float[]{(cx2 * 2.0f) + x, y + (cy2 * 2.0f), z + (2.0f * cz2)};
        }
    }
}
