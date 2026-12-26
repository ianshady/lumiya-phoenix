package com.lumiyaviewer.lumiya.render;

import android.graphics.Bitmap;
import android.opengl.GLES10;
import android.opengl.GLES20;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.core.view.ViewCompat;
import com.google.vr.cardboard.ConfigUtils;
import com.lumiyaviewer.lumiya.render.backend.LegacyGlesBackend;
import com.lumiyaviewer.lumiya.render.glres.textures.GLLoadedTexture;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.slproto.modules.SLParticleSim;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: ParticleRenderer.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000x\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0015\u0018\u0000 @2\u00020\u0001:\u0003@ABB\u0005¢\u0006\u0002\u0010\u0002J\u0018\u0010\u001b\u001a\u00020\u00042\u0006\u0010\u001c\u001a\u00020\u00042\u0006\u0010\u001d\u001a\u00020\u001eH\u0002J\u0012\u0010\u0007\u001a\u0004\u0018\u00010\b2\u0006\u0010\u001f\u001a\u00020\rH\u0002J\u0016\u0010 \u001a\u00020!2\u0006\u0010\u001f\u001a\u00020\r2\u0006\u0010\"\u001a\u00020#J\b\u0010$\u001a\u00020%H\u0002J\u0010\u0010&\u001a\u00020!2\u0006\u0010\u001f\u001a\u00020\rH\u0002J\u0018\u0010'\u001a\u00020\u00122\u0006\u0010\u001f\u001a\u00020\r2\u0006\u0010(\u001a\u00020\u0011H\u0002JP\u0010)\u001a\u00020!2\u0006\u0010*\u001a\u00020\u00042\u0006\u0010+\u001a\u00020,2\u0006\u0010-\u001a\u00020.2\u0006\u0010/\u001a\u00020.2\u0006\u00100\u001a\u00020.2\u0006\u00101\u001a\u00020.2\u0006\u00102\u001a\u00020.2\u0006\u00103\u001a\u00020.2\u0006\u00104\u001a\u00020.H\u0002J`\u00105\u001a\u00020!2\u0006\u00106\u001a\u00020\u00042\u0006\u0010+\u001a\u00020,2\u0006\u00107\u001a\u00020.2\u0006\u00108\u001a\u00020.2\u0006\u00109\u001a\u00020.2\u0006\u0010:\u001a\u00020.2\u0006\u0010;\u001a\u00020.2\u0006\u0010<\u001a\u00020.2\u0006\u0010=\u001a\u00020.2\u0006\u0010>\u001a\u00020.2\u0006\u0010?\u001a\u00020.H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R*\u0010\u000f\u001a\u001e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u00120\u0010j\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u0012`\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0016\u001a\u0004\u0018\u00010\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u001aX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006C"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/ParticleRenderer;", "", "()V", "attribColor", "", "attribPos", "attribUV", "defaultSprite", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture;", "indexBuffer", "Ljava/nio/ShortBuffer;", "indexBufferId", "ownerContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "program", "slots", "Ljava/util/HashMap;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/render/ParticleRenderer$TextureSlot;", "Lkotlin/collections/HashMap;", "uniformMVP", "uniformTex", "vertexBuffer", "Ljava/nio/FloatBuffer;", "vertexBufferId", "vertexData", "", "compileShader", "type", "source", "", "rc", "draw", "", "sim", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLParticleSim;", "ensureProgram", "", "resetForContext", "slotFor", "textureID", "writeQuad", "quadIndex", ConfigUtils.URI_KEY_PARAMS, "Lcom/lumiyaviewer/lumiya/slproto/modules/SLParticleSim$Particle;", "camX", "", "camY", "camZ", "cr", "cg", "cb", "ca", "writeVertex", TypedValues.CycleType.S_WAVE_OFFSET, "dx", "dy", "dz", "u", "v", "r", "g", "b", "a", "Companion", "GroupKey", "TextureSlot", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ParticleRenderer {
    private static final int FLOATS_PER_VERTEX = 9;
    private static final String FRAGMENT_SHADER = "precision mediump float;\nuniform sampler2D uTex;\nvarying vec2 vUV;\nvarying vec4 vColor;\nvoid main() {\n  gl_FragColor = texture2D(uTex, vUV) * vColor;\n}\n";
    private static final int MAX_QUADS = 8192;
    private static final String VERTEX_SHADER = "attribute vec3 aPos;\nattribute vec2 aUV;\nattribute vec4 aColor;\nuniform mat4 uMVP;\nvarying vec2 vUV;\nvarying vec4 vColor;\nvoid main() {\n  vUV = aUV;\n  vColor = aColor;\n  gl_Position = uMVP * vec4(aPos, 1.0);\n}\n";
    private GLLoadedTexture defaultSprite;
    private ShortBuffer indexBuffer;
    private int indexBufferId;
    private RenderContext ownerContext;
    private int program;
    private FloatBuffer vertexBuffer;
    private int vertexBufferId;
    private int attribPos = -1;
    private int attribUV = -1;
    private int attribColor = -1;
    private int uniformMVP = -1;
    private int uniformTex = -1;
    /* BUILD 9.80: bounded LRU of particle texture slots.
     * Before, every distinct particle texture UUID kept a
     * strong GLLoadedTexture here until a context reset,
     * pinning GL textures outside the bounded GL texture
     * cache for the whole session. Access-order LRU capped
     * at MAX_TEXTURE_SLOTS; slots used by the current draw
     * are protected, so a single frame with more distinct
     * textures than the cap may exceed it until the next
     * frame. Eviction only drops this strong reference --
     * no glDelete here: the texture remains owned by the
     * bounded GL cache, and once that also drops it the
     * phantom-reference GLFree path (GLResourceTexture /
     * GLResourceManager.Cleanup on the render thread)
     * deletes it, exactly as for every other GL texture. */
    public static final int MAX_TEXTURE_SLOTS = 64;
    private final LinkedHashMap<UUID, TextureSlot> slots =
        new LinkedHashMap<>(128, 0.75f, true);
    private final HashSet<UUID> slotsUsedThisDraw = new HashSet<>();
    /* BUILD 9.133 allocation hunt scratch (render
     * thread): grouping used to allocate a GroupKey
     * per particle per frame plus a fresh groups
     * map, per-group lists, range lists/arrays and
     * a group-key list, all discarded at frame end
     * -- at thousands of particles the largest
     * single per-frame garbage source found in the
     * audit. ON (gl_gc_reduction): probe-key lookup
     * (a stored key is created once per group),
     * pooled group lists / range arrays, reused
     * map/range/key lists and MVP scratch. Group
     * insertion order, within-group order, range
     * order and submission order are unchanged.
     * OFF allocates exactly as 9.132. */
    private final LinkedHashMap groups9133 =
            new LinkedHashMap();
    private final ArrayList<ArrayList> groupListPool9133 =
            new ArrayList<>();
    private final ArrayList<int[]> rangePool9133 =
            new ArrayList<>();
    private final ArrayList mainRanges9133 =
            new ArrayList();
    private final ArrayList glowRanges9133 =
            new ArrayList();
    private final ArrayList groupKeys9133 =
            new ArrayList();
    private final HashSet<UUID> frameIds9133 =
            new HashSet<>();
    private final float[] mvp9133 = new float[16];
    private final GroupKey probeKey9133 =
            new GroupKey(null, 0, 0);
    /* BUILD 9.140 allocation scratch (render
     * thread): the 9.133 map still allocated a
     * LinkedHashMap entry node + a fresh stored
     * GroupKey per group per frame, HashSet nodes
     * per used texture slot, and entrySet/keySet/
     * values/per-group iterators. ON
     * (gl_gc_reduction): parallel retained arrays --
     * pooled GroupKey objects (re-keyed via
     * set9133) and pooled particle lists in
     * insertion order, linear group lookup (group
     * counts are small; the particleDraw sample
     * bounds them), index loops throughout, and
     * list-based slot-use tracking. Group insertion
     * order, within-group order, range order,
     * blend/texture submission order and slot
     * eviction protection are unchanged. OFF runs
     * the exact 9.139 map path below. */
    private final ArrayList<GroupKey> groupKeys9140 =
            new ArrayList<>();
    private final ArrayList<ArrayList> groupLists9140 =
            new ArrayList<>();
    private int groupCount9140;
    private final ArrayList<UUID> slotsUsedList9140 =
            new ArrayList<>();
    private final ArrayList<UUID> frameIdsList9140 =
            new ArrayList<>();
    private boolean gc9140;

    /* BUILD 9.140 seam: eldest-first victims with
     * list-based protection (same result as the
     * Set form; linear membership, small lists). */
    public static List<UUID> slotEvictionVictims9140(
            LinkedHashMap<UUID, ?> slots,
            List<UUID> protectedIds, int cap) {
        ArrayList<UUID> victims = new ArrayList<>();
        int excess = slots.size() - cap;
        if (excess <= 0) {
            return victims;
        }
        for (UUID id : slots.keySet()) {
            if (victims.size() >= excess) {
                break;
            }
            if (protectedIds == null
                    || !protectedIds.contains(id)) {
                victims.add(id);
            }
        }
        return victims;
    }

    /* BUILD 9.140: return pooled group lists and
     * reset the parallel group arrays. Keys stay
     * pooled for re-keying next frame. */
    private void releaseGroups9140() {
        for (int i = 0; i < this.groupCount9140; i++) {
            ArrayList list = this.groupLists9140.get(i);
            list.clear();
            this.groupListPool9133.add(list);
        }
        this.groupCount9140 = 0;
        for (int i = 0; i < this.mainRanges9133.size();
                i++) {
            this.rangePool9133.add(
                    (int[]) this.mainRanges9133.get(i));
        }
        for (int i = 0; i < this.glowRanges9133.size();
                i++) {
            this.rangePool9133.add(
                    (int[]) this.glowRanges9133.get(i));
        }
        this.mainRanges9133.clear();
        this.glowRanges9133.clear();
        this.groupKeys9133.clear();
    }

    /* Return pooled group lists / range arrays and
     * clear the scratch map. No-op when OFF (fresh
     * collections are simply dropped, as 9.132). */
    private void releaseGroups9133(boolean gc,
            LinkedHashMap groups, ArrayList mainRanges,
            ArrayList glowRanges) {
        if (!gc) {
            return;
        }
        Iterator git = groups.values().iterator();
        while (git.hasNext()) {
            ArrayList list = (ArrayList) git.next();
            list.clear();
            this.groupListPool9133.add(list);
        }
        groups.clear();
        for (int i = 0; i < mainRanges.size(); i++) {
            this.rangePool9133.add(
                    (int[]) mainRanges.get(i));
        }
        for (int i = 0; i < glowRanges.size(); i++) {
            this.rangePool9133.add(
                    (int[]) glowRanges.get(i));
        }
        mainRanges.clear();
        glowRanges.clear();
        this.groupKeys9133.clear();
    }

    private int[] range9133(boolean gc, int start,
            int count) {
        if (gc && !this.rangePool9133.isEmpty()) {
            int[] range = this.rangePool9133.remove(
                    this.rangePool9133.size() - 1);
            range[0] = start;
            range[1] = count;
            Perf9133.particleRangesPooled++;
            return range;
        }
        return new int[]{start, count};
    }

    /** BUILD 9.80 seam: eldest-first victims needed to
     * bring slots to cap, skipping protected (frame-used)
     * ids. Pure; does not mutate the map. */
    public static List<UUID> slotEvictionVictims(
            LinkedHashMap<UUID, ?> slots,
            Set<UUID> protectedIds, int cap) {
        ArrayList<UUID> victims = new ArrayList<>();
        int excess = slots.size() - cap;
        if (excess <= 0) {
            return victims;
        }
        for (UUID id : slots.keySet()) {
            if (victims.size() >= excess) {
                break;
            }
            if (protectedIds == null
                    || !protectedIds.contains(id)) {
                victims.add(id);
            }
        }
        return victims;
    }
    private final float[] vertexData = new float[294912];

    /* JADX INFO: compiled from: ParticleRenderer.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u001a\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u00122\u0006\u0010\u0013\u001a\u00020\nH\u0016R\u001c\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0005\u0010\u0006\"\u0004\b\u0007\u0010\bR\u001a\u0010\t\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000b\u0010\f\"\u0004\b\r\u0010\u000e¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/ParticleRenderer$TextureSlot;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "()V", "loadedTexture", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture;", "getLoadedTexture", "()Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture;", "setLoadedTexture", "(Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture;)V", "requested", "", "getRequested", "()Z", "setRequested", "(Z)V", "OnResourceReady", "", "resource", "", "success", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class TextureSlot implements ResourceConsumer {
        private volatile GLLoadedTexture loadedTexture;
        private boolean requested;
        /* BUILD 9.105: intermediate-keep + backoff, holder
         * parity (DrawableFaceTexture). */
        private volatile boolean loadedIntermediate;
        private volatile long nextRetryMs;
        private volatile long requestedAtMs;
        private long lastTouchMs;

        public final GLLoadedTexture getLoadedTexture() {
            return this.loadedTexture;
        }

        public final void setLoadedTexture(GLLoadedTexture gLLoadedTexture) {
            this.loadedTexture = gLLoadedTexture;
        }

        public final boolean getRequested() {
            return this.requested;
        }

        public final void setRequested(boolean z) {
            this.requested = z;
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
        public void OnResourceReady(Object resource, boolean success) {
            boolean intermediate = success;
            if (resource instanceof GLLoadedTexture) {
                this.loadedTexture = (GLLoadedTexture) resource;
                this.loadedIntermediate = intermediate;
                if (!intermediate) {
                    this.requested = false;
                    this.requestedAtMs = 0L;
                    this.nextRetryMs = 0L;
                }
            } else {
                if (!(this.loadedTexture != null
                        && this.loadedIntermediate)) {
                    this.loadedTexture = null;
                    this.loadedIntermediate = false;
                }
                this.requested = false;
                this.requestedAtMs = 0L;
                this.nextRetryMs = System.currentTimeMillis()
                        + 5000L;
            }
        }
    }

    /* JADX INFO: compiled from: ParticleRenderer.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\f\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\b\u0082\b\u0018\u00002\u00020\u0001B\u001f\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005¢\u0006\u0002\u0010\u0007J\u000b\u0010\r\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\t\u0010\u000e\u001a\u00020\u0005HÆ\u0003J\t\u0010\u000f\u001a\u00020\u0005HÆ\u0003J)\u0010\u0010\u001a\u00020\u00002\n\b\u0002\u0010\u0002\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\u0011\u001a\u00020\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0014\u001a\u00020\u0005HÖ\u0001J\t\u0010\u0015\u001a\u00020\u0016HÖ\u0001R\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\tR\u0013\u0010\u0002\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\f¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/ParticleRenderer$GroupKey;", "", "textureID", "Ljava/util/UUID;", "blendSrc", "", "blendDst", "(Ljava/util/UUID;II)V", "getBlendDst", "()I", "getBlendSrc", "getTextureID", "()Ljava/util/UUID;", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final /* data */ class GroupKey {
        /* BUILD 9.133: fields non-final only so one
         * probe instance can be re-keyed for map
         * lookups; keys actually stored in the groups
         * map are never mutated after insertion. */
        private int blendDst;
        private int blendSrc;
        private UUID textureID;

        void set9133(UUID textureID, int blendSrc,
                int blendDst) {
            this.textureID = textureID;
            this.blendSrc = blendSrc;
            this.blendDst = blendDst;
        }

        public static /* synthetic */ GroupKey copy$default(GroupKey groupKey, UUID uuid, int i, int i2, int i3, Object obj) {
            if ((i3 & 1) != 0) {
                uuid = groupKey.textureID;
            }
            if ((i3 & 2) != 0) {
                i = groupKey.blendSrc;
            }
            if ((i3 & 4) != 0) {
                i2 = groupKey.blendDst;
            }
            return groupKey.copy(uuid, i, i2);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final UUID component1() {
            return this.textureID;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final int component2() {
            return this.blendSrc;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final int component3() {
            return this.blendDst;
        }

        public final GroupKey copy(UUID textureID, int blendSrc, int blendDst) {
            return new GroupKey(textureID, blendSrc, blendDst);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof GroupKey)) {
                return false;
            }
            GroupKey groupKey = (GroupKey) other;
            return Intrinsics.areEqual(this.textureID, groupKey.textureID) && this.blendSrc == groupKey.blendSrc && this.blendDst == groupKey.blendDst;
        }

        public int hashCode() {
            return ((((this.textureID == null ? 0 : this.textureID.hashCode()) * 31) + Integer.hashCode(this.blendSrc)) * 31) + Integer.hashCode(this.blendDst);
        }

        public String toString() {
            return "GroupKey(textureID=" + this.textureID + ", blendSrc=" + this.blendSrc + ", blendDst=" + this.blendDst + ')';
        }

        public GroupKey(UUID textureID, int blendSrc, int blendDst) {
            this.textureID = textureID;
            this.blendSrc = blendSrc;
            this.blendDst = blendDst;
        }

        public final int getBlendDst() {
            return this.blendDst;
        }

        public final int getBlendSrc() {
            return this.blendSrc;
        }

        public final UUID getTextureID() {
            return this.textureID;
        }
    }

    private final void resetForContext(RenderContext rc) {
        this.ownerContext = rc;
        this.program = 0;
        this.vertexBufferId = 0;
        this.indexBufferId = 0;
        this.defaultSprite = null;
        this.slots.clear();
        this.slotsUsedThisDraw.clear();
        this.slotsUsedList9140.clear();
        this.vertexBuffer = ByteBuffer.allocateDirect(this.vertexData.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        ByteBuffer indexBytes = ByteBuffer.allocateDirect(98304).order(ByteOrder.nativeOrder());
        ShortBuffer ib = indexBytes.asShortBuffer();
        for (int q = 0; q < 8192; q++) {
            int base = q * 4;
            ib.put((short) (base + 0));
            ib.put((short) (base + 1));
            ib.put((short) (base + 2));
            ib.put((short) (base + 0));
            ib.put((short) (base + 2));
            ib.put((short) (base + 3));
        }
        ib.position(0);
        this.indexBuffer = ib;
    }

    private final boolean ensureProgram() {
        int p;
        if (this.program != 0) {
            return true;
        }
        int vs = compileShader(35633, VERTEX_SHADER);
        int fs = compileShader(35632, FRAGMENT_SHADER);
        if (vs == 0 || fs == 0 || (p = GLES20.glCreateProgram()) == 0) {
            return false;
        }
        GLES20.glAttachShader(p, vs);
        GLES20.glAttachShader(p, fs);
        GLES20.glLinkProgram(p);
        int[] linkStatus = new int[1];
        GLES20.glGetProgramiv(p, 35714, linkStatus, 0);
        if (linkStatus[0] == 0) {
            GLES20.glDeleteProgram(p);
            return false;
        }
        this.program = p;
        this.attribPos = GLES20.glGetAttribLocation(p, "aPos");
        this.attribUV = GLES20.glGetAttribLocation(p, "aUV");
        this.attribColor = GLES20.glGetAttribLocation(p, "aColor");
        this.uniformMVP = GLES20.glGetUniformLocation(p, "uMVP");
        this.uniformTex = GLES20.glGetUniformLocation(p, "uTex");
        int[] buffers = new int[2];
        GLES20.glGenBuffers(2, buffers, 0);
        this.vertexBufferId = buffers[0];
        this.indexBufferId = buffers[1];
        GLES20.glBindBuffer(34963, this.indexBufferId);
        GLES20.glBufferData(34963, 98304, this.indexBuffer, 35044);
        GLES20.glBindBuffer(34963, 0);
        return true;
    }

    private final int compileShader(int type, String source) {
        int shader = GLES20.glCreateShader(type);
        if (shader == 0) {
            return 0;
        }
        GLES20.glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        int[] status = new int[1];
        GLES20.glGetShaderiv(shader, 35713, status, 0);
        if (status[0] == 0) {
            GLES20.glDeleteShader(shader);
            return 0;
        }
        return shader;
    }

    private final GLLoadedTexture defaultSprite(RenderContext rc) {
        GLLoadedTexture gLLoadedTexture;
        GLLoadedTexture sprite = this.defaultSprite;
        if (sprite == null) {
            int[] pixels = new int[64 * 64];
            float half = 64 / 2.0f;
            for (int y = 0; y < 64; y++) {
                for (int x = 0; x < 64; x++) {
                    float dx = ((x + 0.5f) - half) / half;
                    float dy = ((y + 0.5f) - half) / half;
                    float d = (float) Math.sqrt((dx * dx) + (dy * dy));
                    float fall = d >= 1.0f ? 0.0f : (1.0f - d) * (1.0f - d);
                    int alpha = RangesKt.coerceIn((int) (255.0f * fall), 0, 255);
                    pixels[(y * 64) + x] = (alpha << 24) | ViewCompat.MEASURED_SIZE_MASK;
                }
            }
            Bitmap bitmap = Bitmap.createBitmap(pixels, 64, 64, Bitmap.Config.ARGB_8888);
            Intrinsics.checkNotNullExpressionValue(bitmap, "createBitmap(...)");
            try {
                gLLoadedTexture = new GLLoadedTexture(rc, bitmap);
            } catch (Throwable th) {
                gLLoadedTexture = null;
            }
            GLLoadedTexture sprite2 = gLLoadedTexture;
            this.defaultSprite = sprite2;
            return sprite2;
        }
        return sprite;
    }

    private final TextureSlot slotFor(RenderContext rc, UUID textureID) {
        // BUILD 9.80: access-order get touches the LRU;
        // record frame use, then evict eldest unused slots
        // beyond the cap (dropping the strong ref only).
        // BUILD 9.140: gated list tracking instead of
        // HashSet nodes (same protection set).
        if (this.gc9140) {
            if (!this.slotsUsedList9140.contains(textureID)) {
                this.slotsUsedList9140.add(textureID);
                com.lumiyaviewer.lumiya.render.Perf9140
                        .particleSlotSetAvoided9140++;
            }
        } else {
            this.slotsUsedThisDraw.add(textureID);
        }
        TextureSlot slot = this.slots.get(textureID);
        if (slot == null) {
            slot = new TextureSlot();
            this.slots.put(textureID, slot);
            if (this.gc9140) {
                for (UUID victim : slotEvictionVictims9140(
                        this.slots, this.slotsUsedList9140,
                        MAX_TEXTURE_SLOTS)) {
                    this.slots.remove(victim);
                }
            } else {
                for (UUID victim : slotEvictionVictims(this.slots,
                        this.slotsUsedThisDraw, MAX_TEXTURE_SLOTS)) {
                    this.slots.remove(victim);
                }
            }
        }
        /* BUILD 9.105: particle textures touch recency and
         * recover stuck/backed-off requests like face
         * holders (were eviction fodder / strandable). */
        long nowMs = System.currentTimeMillis();
        if (slot.getLoadedTexture() != null
                && nowMs - slot.lastTouchMs > 10000L) {
            slot.lastTouchMs = nowMs;
            rc.getDrawableStore().glTextureCache.touch(
                    DrawableTextureParams.INSTANCE.create(
                            textureID, TextureClass.Prim));
        }
        if (slot.getRequested() && slot.requestedAtMs > 0L
                && nowMs - slot.requestedAtMs > 120_000L) {
            slot.setRequested(false);
            slot.requestedAtMs = 0L;
            slot.nextRetryMs = nowMs + 5000L;
            try {
                rc.getDrawableStore().glTextureCache
                        .cancelStuckRequest(slot);
            } catch (Throwable ignored) {
            }
        }
        if ((slot.getLoadedTexture() == null
                || slot.loadedIntermediate)
                && !slot.getRequested()
                && nowMs >= slot.nextRetryMs) {
            slot.setRequested(true);
            slot.requestedAtMs = nowMs;
            rc.getDrawableStore().glTextureCache.RequestResource(DrawableTextureParams.INSTANCE.create(textureID, TextureClass.Prim), slot);
        }
        return slot;
    }

    /* JADX WARN: Code duplicated, block: B:68:0x02eb  */
    /* JADX WARN: Code duplicated, block: B:69:0x02f0  */
    public final void draw(RenderContext rc, SLParticleSim sim) {
        /* BUILD 9.137 sampling: particle draw/sim
         * (nested in renderFrame). */
        int sampleToken9137 = com.lumiyaviewer.lumiya
                .render.Perf9136.begin(
                com.lumiyaviewer.lumiya.render.Perf9136
                        .CAT_PARTICLE_DRAW);
        try {
            draw9137(rc, sim);
        } finally {
            com.lumiyaviewer.lumiya.render.Perf9136
                    .end(sampleToken9137);
        }
    }

    private final void draw9137(RenderContext rc, SLParticleSim sim) {
        FloatBuffer vb;
        int i;
        GLLoadedTexture tex;
        float[] m;
        GLLoadedTexture tex2;
        Intrinsics.checkNotNullParameter(rc, "rc");
        Intrinsics.checkNotNullParameter(sim, "sim");
        // BUILD 9.20: basic (ES1) sessions draw particles
        // fixed-function below; this early return made
        // particles invisible in basic rendering.
        ArrayList<SLParticleSim.Particle> arrayList = sim.particles;
        if (arrayList.isEmpty()) {
            return;
        }
        if (this.ownerContext != rc) {
            resetForContext(rc);
        }
        // BUILD 9.80: new frame -- previous frame's slots
        // become evictable again.
        this.slotsUsedThisDraw.clear();
        this.slotsUsedList9140.clear();
        if (rc.getHasGL20() && !ensureProgram()) {
            return;
        }
        GLLoadedTexture sprite = defaultSprite(rc);
        final boolean gc9133 = Perf9131.gcEnabled();
        this.gc9140 = gc9133;
        if (gc9133) {
            drawGated9140(rc, arrayList, sprite);
            return;
        }
        LinkedHashMap groups;
        if (gc9133) {
            /* Leftover state only if a previous draw
             * threw mid-frame: release before reuse. */
            if (!this.groups9133.isEmpty()
                    || !this.mainRanges9133.isEmpty()
                    || !this.glowRanges9133.isEmpty()) {
                releaseGroups9133(true, this.groups9133,
                        this.mainRanges9133,
                        this.glowRanges9133);
            }
            groups = this.groups9133;
        } else {
            groups = new LinkedHashMap();
        }
        for (int pi9133 = 0; pi9133 < arrayList.size();
                pi9133++) {
            SLParticleSim.Particle p =
                    arrayList.get(pi9133);
            GroupKey key;
            if (gc9133) {
                this.probeKey9133.set9133(p.textureID,
                        p.blendSrcGL, p.blendDstGL);
                key = this.probeKey9133;
            } else {
                key = new GroupKey(p.textureID,
                        p.blendSrcGL, p.blendDstGL);
            }
            ArrayList list = (ArrayList) groups.get(key);
            if (list == null) {
                if (gc9133 && !this.groupListPool9133
                        .isEmpty()) {
                    list = this.groupListPool9133.remove(
                            this.groupListPool9133.size()
                                    - 1);
                    Perf9133.particleListsPooled++;
                } else {
                    list = new ArrayList();
                }
                /* Stored key is a fresh immutable-in-
                 * practice instance, once per group;
                 * the probe is never stored. */
                groups.put(gc9133
                        ? new GroupKey(p.textureID,
                                p.blendSrcGL,
                                p.blendDstGL)
                        : key, list);
            } else if (gc9133) {
                /* Probe hit: the GroupKey 9.132 built
                 * for this particle never existed. */
                Perf9133.particleKeysAvoided++;
            }
            list.add(p);
        }
        // BUILD 9.80: evict eldest slots not used by this
        // frame's groups, so the cap holds even when no new
        // texture arrives to trigger slotFor eviction.
        if (this.slots.size() > MAX_TEXTURE_SLOTS) {
            HashSet<UUID> frameIds;
            if (gc9133) {
                frameIds = this.frameIds9133;
                frameIds.clear();
            } else {
                frameIds = new HashSet<>();
            }
            for (Object k : groups.keySet()) {
                UUID tid = ((GroupKey) k).getTextureID();
                if (tid != null) frameIds.add(tid);
            }
            for (UUID victim : slotEvictionVictims(this.slots,
                    frameIds, MAX_TEXTURE_SLOTS)) {
                this.slots.remove(victim);
            }
        }
        MatrixStack mv = rc.modelViewMatrix;
        float[] m2 = mv.getMMatrix();
        int o = mv.getMTop();
        float camX = rc.frameCamera.getX();
        float camY = rc.frameCamera.getY();
        float camZ = rc.frameCamera.getZ();
        ArrayList mainRanges = gc9133
                ? this.mainRanges9133 : new ArrayList();
        ArrayList glowRanges = gc9133
                ? this.glowRanges9133 : new ArrayList();
        int quad = 0;
        Iterator it = groups.entrySet().iterator();
        while (true) {
            int i2 = 8192;
            if (!it.hasNext()) {
                break;
            }
            ArrayList<SLParticleSim.Particle> list2 = (ArrayList) ((Map.Entry) it.next()).getValue();
            int start = quad;
            int quad2 = quad;
            for (SLParticleSim.Particle p2 : list2) {
                if (quad2 >= i2) {
                    break;
                }
                Intrinsics.checkNotNull(p2);
                writeQuad(quad2, p2, camX, camY, camZ, p2.r, p2.g, p2.b, p2.a);
                quad2++;
                m2 = m2;
                start = start;
                mainRanges = mainRanges;
                o = o;
                mv = mv;
                sprite = sprite;
                arrayList = arrayList;
                glowRanges = glowRanges;
                i2 = 8192;
            }
            int quad3 = quad2;
            int start2 = start;
            ArrayList<SLParticleSim.Particle> arrayList2 = arrayList;
            ArrayList live = mainRanges;
            live.add(range9133(gc9133, start2, quad3 - start2));
            m2 = m2;
            mainRanges = live;
            o = o;
            mv = mv;
            sprite = sprite;
            quad = quad3;
            arrayList = arrayList2;
            glowRanges = glowRanges;
        }
        ArrayList glowRanges2 = glowRanges;
        float[] m3 = m2;
        GLLoadedTexture sprite2 = sprite;
        ArrayList live2 = mainRanges;
        int o2 = o;
        Iterator it2 = groups.entrySet().iterator();
        while (it2.hasNext()) {
            ArrayList<SLParticleSim.Particle> list3 = (ArrayList) ((Map.Entry) it2.next()).getValue();
            int start3 = quad;
            int quad4 = quad;
            for (SLParticleSim.Particle p3 : list3) {
                if (p3.glow > 0.003f) {
                    if (quad4 >= 8192) {
                        break;
                    }
                    Intrinsics.checkNotNull(p3);
                    writeQuad(quad4, p3, camX, camY, camZ, p3.r, p3.g, p3.b, p3.glow);
                    quad4++;
                    start3 = start3;
                    it2 = it2;
                }
            }
            int start4 = start3;
            glowRanges2.add(range9133(gc9133, start4, quad4 - start4));
            it2 = it2;
            quad = quad4;
        }
        ArrayList glowRanges3 = glowRanges2;
        if (quad == 0 || (vb = this.vertexBuffer) == null) {
            releaseGroups9133(gc9133, groups, live2,
                    glowRanges3);
            return;
        }
        vb.position(0);
        vb.put(this.vertexData, 0, quad * 4 * 9);
        vb.position(0);
        if (!rc.getHasGL20()) {
            drawBasic(rc, groups, live2, glowRanges3, sprite2, vb, gc9133);
            releaseGroups9133(gc9133, groups, live2,
                    glowRanges3);
            return;
        }
        float[] mvp = gc9133 ? this.mvp9133
                : new float[16];
        System.arraycopy(m3, o2, mvp, 0, 16);
        GLES20.glUseProgram(this.program);
        char c = 1;
        GLES20.glUniformMatrix4fv(this.uniformMVP, 1, false, mvp, 0);
        GLES20.glUniform1i(this.uniformTex, 0);
        GLES20.glActiveTexture(33984);
        GLES20.glBindBuffer(34962, this.vertexBufferId);
        GLES20.glBufferData(34962, quad * 4 * 9 * 4, vb, 35048);
        GLES20.glBindBuffer(34963, this.indexBufferId);
        GLES20.glEnableVertexAttribArray(this.attribPos);
        GLES20.glVertexAttribPointer(this.attribPos, 3, 5126, false, 36, 0);
        GLES20.glEnableVertexAttribArray(this.attribUV);
        GLES20.glVertexAttribPointer(this.attribUV, 2, 5126, false, 36, 12);
        GLES20.glEnableVertexAttribArray(this.attribColor);
        GLES20.glVertexAttribPointer(this.attribColor, 4, 5126, false, 36, 20);
        GLES20.glEnable(3042);
        GLES20.glDepthMask(false);
        ArrayList groupKeys;
        if (gc9133) {
            groupKeys = this.groupKeys9133;
            groupKeys.clear();
            groupKeys.addAll(groups.keySet());
        } else {
            groupKeys = new ArrayList(groups.keySet());
        }
        int gi = 0;
        Iterator it3 = groupKeys.iterator();
        while (true) {
            boolean zHasNext = it3.hasNext();
            i = LegacyGlesBackend.GL_TEXTURE_2D;
            if (!zHasNext) {
                break;
            }
            GroupKey key2 = (GroupKey) it3.next();
            Object obj = live2.get(gi);
            Intrinsics.checkNotNullExpressionValue(obj, "get(...)");
            int[] range = (int[]) obj;
            gi++;
            if (range[c] == 0) {
                m = m3;
            } else {
                /* BUILD 9.81: textured groups drew twice
                 * (texture, then default sprite over it);
                 * basic path always drew once. One draw:
                 * group texture if loaded, else sprite. */
                m = m3;
                tex2 = null;
                if (key2.getTextureID() != null) {
                    tex2 = slotFor(rc, key2.getTextureID()).getLoadedTexture();
                }
                if (tex2 == null) {
                    tex2 = sprite2;
                }
                if (tex2 != null) {
                    tex2.GLDraw();
                } else {
                    GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
                }
                GLES20.glBlendFunc(key2.getBlendSrc(), key2.getBlendDst());
                GLES20.glDrawElements(4, range[1] * 6, 5123, range[0] * 6 * 2);
            }
            m3 = m;
            quad = quad;
            vb = vb;
            c = 1;
        }
        int gi2 = 0;
        Iterator it4 = groupKeys.iterator();
        while (it4.hasNext()) {
            GroupKey key3 = (GroupKey) it4.next();
            Object obj2 = glowRanges3.get(gi2);
            Intrinsics.checkNotNullExpressionValue(obj2, "get(...)");
            int[] range2 = (int[]) obj2;
            int gi3 = gi2 + 1;
            if (range2[1] == 0) {
                gi3 = gi3;
            } else {
                if (key3.getTextureID() == null || (tex = slotFor(rc, key3.getTextureID()).getLoadedTexture()) == null) {
                    tex = sprite2;
                }
                if (tex != null) {
                    tex.GLDraw();
                } else {
                    GLES20.glBindTexture(i, 0);
                }
                GLES20.glBlendFunc(770, 1);
                GLES20.glDrawElements(4, range2[1] * 6, 5123, range2[0] * 6 * 2);
            }
            gi2 = gi3;
            it4 = it4;
            glowRanges3 = glowRanges3;
            i = LegacyGlesBackend.GL_TEXTURE_2D;
        }
        GLES20.glDepthMask(true);
        GLES20.glBlendFunc(770, 771);
        GLES20.glDisableVertexAttribArray(this.attribPos);
        GLES20.glDisableVertexAttribArray(this.attribUV);
        GLES20.glDisableVertexAttribArray(this.attribColor);
        GLES20.glBindBuffer(34962, 0);
        GLES20.glBindBuffer(34963, 0);
        GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
        releaseGroups9133(gc9133, groups, live2,
                glowRanges3);
    }

    /* BUILD 9.140: gated particle draw. Identical
     * grouping membership, group insertion order,
     * within-group order, quad writing, ranges,
     * blend/texture submission order and slot
     * eviction to the 9.139 map path below, over
     * parallel pooled key/list arrays with linear
     * lookup and index loops -- no map entry nodes,
     * no fresh stored GroupKeys, no set nodes, no
     * iterators. */
    private final void drawGated9140(RenderContext rc,
            ArrayList<SLParticleSim.Particle> arrayList,
            GLLoadedTexture sprite) {
        /* Leftover state only if a previous draw
         * threw mid-frame: release before reuse. */
        if (this.groupCount9140 > 0
                || !this.mainRanges9133.isEmpty()
                || !this.glowRanges9133.isEmpty()) {
            releaseGroups9140();
        }
        for (int pi = 0; pi < arrayList.size(); pi++) {
            SLParticleSim.Particle p = arrayList.get(pi);
            ArrayList list = null;
            for (int gi = 0; gi < this.groupCount9140;
                    gi++) {
                GroupKey key = this.groupKeys9140.get(gi);
                if (key.getBlendSrc() == p.blendSrcGL
                        && key.getBlendDst()
                                == p.blendDstGL
                        && (key.getTextureID()
                                        == p.textureID
                                || (key.getTextureID()
                                                != null
                                        && key.getTextureID()
                                                .equals(
                                                p.textureID)))) {
                    list = this.groupLists9140.get(gi);
                    break;
                }
            }
            if (list == null) {
                if (!this.groupListPool9133.isEmpty()) {
                    list = this.groupListPool9133.remove(
                            this.groupListPool9133.size()
                                    - 1);
                    Perf9133.particleListsPooled++;
                } else {
                    list = new ArrayList();
                }
                int gi = this.groupCount9140;
                GroupKey key;
                if (gi < this.groupKeys9140.size()) {
                    key = this.groupKeys9140.get(gi);
                    key.set9133(p.textureID,
                            p.blendSrcGL, p.blendDstGL);
                    Perf9140.particleGroupReuse9140++;
                } else {
                    key = new GroupKey(p.textureID,
                            p.blendSrcGL, p.blendDstGL);
                    this.groupKeys9140.add(key);
                }
                if (gi < this.groupLists9140.size()) {
                    this.groupLists9140.set(gi, list);
                } else {
                    this.groupLists9140.add(list);
                }
                this.groupCount9140 = gi + 1;
            } else {
                /* Group hit: the GroupKey 9.132 built
                 * for this particle never existed. */
                Perf9133.particleKeysAvoided++;
            }
            list.add(p);
        }
        // BUILD 9.80: evict eldest slots not used by
        // this frame's groups (list form, 9.140).
        if (this.slots.size() > MAX_TEXTURE_SLOTS) {
            ArrayList<UUID> frameIds =
                    this.frameIdsList9140;
            frameIds.clear();
            for (int gi = 0; gi < this.groupCount9140;
                    gi++) {
                UUID tid = this.groupKeys9140.get(gi)
                        .getTextureID();
                if (tid != null
                        && !frameIds.contains(tid)) {
                    frameIds.add(tid);
                }
            }
            for (UUID victim : slotEvictionVictims9140(
                    this.slots, frameIds,
                    MAX_TEXTURE_SLOTS)) {
                this.slots.remove(victim);
            }
        }
        MatrixStack mv = rc.modelViewMatrix;
        float[] m2 = mv.getMMatrix();
        int o = mv.getMTop();
        float camX = rc.frameCamera.getX();
        float camY = rc.frameCamera.getY();
        float camZ = rc.frameCamera.getZ();
        ArrayList mainRanges = this.mainRanges9133;
        ArrayList glowRanges = this.glowRanges9133;
        int quad = 0;
        for (int gi = 0; gi < this.groupCount9140;
                gi++) {
            ArrayList<SLParticleSim.Particle> list2 =
                    this.groupLists9140.get(gi);
            int start = quad;
            for (int li = 0; li < list2.size(); li++) {
                if (quad >= 8192) {
                    break;
                }
                SLParticleSim.Particle p2 = list2.get(li);
                Intrinsics.checkNotNull(p2);
                writeQuad(quad, p2, camX, camY, camZ,
                        p2.r, p2.g, p2.b, p2.a);
                quad++;
            }
            mainRanges.add(range9133(true, start,
                    quad - start));
        }
        for (int gi = 0; gi < this.groupCount9140;
                gi++) {
            ArrayList<SLParticleSim.Particle> list3 =
                    this.groupLists9140.get(gi);
            int start = quad;
            for (int li = 0; li < list3.size(); li++) {
                SLParticleSim.Particle p3 = list3.get(li);
                if (p3.glow > 0.003f) {
                    if (quad >= 8192) {
                        break;
                    }
                    Intrinsics.checkNotNull(p3);
                    writeQuad(quad, p3, camX, camY, camZ,
                            p3.r, p3.g, p3.b, p3.glow);
                    quad++;
                }
            }
            glowRanges.add(range9133(true, start,
                    quad - start));
        }
        FloatBuffer vb = this.vertexBuffer;
        if (quad == 0 || vb == null) {
            releaseGroups9140();
            return;
        }
        vb.position(0);
        vb.put(this.vertexData, 0, quad * 4 * 9);
        vb.position(0);
        if (!rc.getHasGL20()) {
            drawBasic9140(rc, mainRanges, glowRanges,
                    sprite, vb);
            releaseGroups9140();
            return;
        }
        float[] mvp = this.mvp9133;
        System.arraycopy(m2, o, mvp, 0, 16);
        GLES20.glUseProgram(this.program);
        GLES20.glUniformMatrix4fv(this.uniformMVP, 1,
                false, mvp, 0);
        GLES20.glUniform1i(this.uniformTex, 0);
        GLES20.glActiveTexture(33984);
        GLES20.glBindBuffer(34962, this.vertexBufferId);
        GLES20.glBufferData(34962, quad * 4 * 9 * 4, vb,
                35048);
        GLES20.glBindBuffer(34963, this.indexBufferId);
        GLES20.glEnableVertexAttribArray(this.attribPos);
        GLES20.glVertexAttribPointer(this.attribPos, 3,
                5126, false, 36, 0);
        GLES20.glEnableVertexAttribArray(this.attribUV);
        GLES20.glVertexAttribPointer(this.attribUV, 2,
                5126, false, 36, 12);
        GLES20.glEnableVertexAttribArray(this.attribColor);
        GLES20.glVertexAttribPointer(this.attribColor, 4,
                5126, false, 36, 20);
        GLES20.glEnable(3042);
        GLES20.glDepthMask(false);
        for (int gi = 0; gi < this.groupCount9140;
                gi++) {
            GroupKey key2 = this.groupKeys9140.get(gi);
            int[] range = (int[]) mainRanges.get(gi);
            if (range[1] == 0) {
                continue;
            }
            GLLoadedTexture tex2 = null;
            if (key2.getTextureID() != null) {
                tex2 = slotFor(rc, key2.getTextureID())
                        .getLoadedTexture();
            }
            if (tex2 == null) {
                tex2 = sprite;
            }
            if (tex2 != null) {
                tex2.GLDraw();
            } else {
                GLES20.glBindTexture(
                        LegacyGlesBackend.GL_TEXTURE_2D, 0);
            }
            GLES20.glBlendFunc(key2.getBlendSrc(),
                    key2.getBlendDst());
            GLES20.glDrawElements(4, range[1] * 6, 5123,
                    range[0] * 6 * 2);
        }
        for (int gi = 0; gi < this.groupCount9140;
                gi++) {
            GroupKey key3 = this.groupKeys9140.get(gi);
            int[] range2 = (int[]) glowRanges.get(gi);
            if (range2[1] == 0) {
                continue;
            }
            GLLoadedTexture tex = null;
            if (key3.getTextureID() != null) {
                tex = slotFor(rc, key3.getTextureID())
                        .getLoadedTexture();
            }
            if (tex == null) {
                tex = sprite;
            }
            if (tex != null) {
                tex.GLDraw();
            } else {
                GLES20.glBindTexture(
                        LegacyGlesBackend.GL_TEXTURE_2D, 0);
            }
            GLES20.glBlendFunc(770, 1);
            GLES20.glDrawElements(4, range2[1] * 6, 5123,
                    range2[0] * 6 * 2);
        }
        GLES20.glDepthMask(true);
        GLES20.glBlendFunc(770, 771);
        GLES20.glDisableVertexAttribArray(this.attribPos);
        GLES20.glDisableVertexAttribArray(this.attribUV);
        GLES20.glDisableVertexAttribArray(this.attribColor);
        GLES20.glBindBuffer(34962, 0);
        GLES20.glBindBuffer(34963, 0);
        GLES20.glBindTexture(
                LegacyGlesBackend.GL_TEXTURE_2D, 0);
        releaseGroups9140();
    }

    /* BUILD 9.140: gated ES1 particle draw -- the
     * drawBasic body over the parallel group arrays
     * (same order, same state). */
    private final void drawBasic9140(RenderContext rc,
            ArrayList mainRanges, ArrayList glowRanges,
            GLLoadedTexture sprite, FloatBuffer vb) {
        GLES10.glEnable(3553);
        GLES10.glEnable(3042);
        GLES10.glDisable(3008);
        GLES10.glDepthMask(false);
        if (rc.getHasVBO()) {
            rc.glBindArrayBuffer(0);
            rc.glBindElementArrayBuffer(0);
        }
        GLES10.glEnableClientState(32884);
        GLES10.glEnableClientState(32888);
        GLES10.glEnableClientState(32886);
        FloatBuffer pos = vb.duplicate();
        pos.position(0);
        GLES10.glVertexPointer(3, 5126, 36, pos);
        FloatBuffer uv = vb.duplicate();
        uv.position(3);
        GLES10.glTexCoordPointer(2, 5126, 36, uv);
        FloatBuffer col = vb.duplicate();
        col.position(5);
        GLES10.glColorPointer(4, 5126, 36, col);
        for (int pass = 0; pass < 2; pass++) {
            ArrayList ranges = pass == 0 ? mainRanges
                    : glowRanges;
            for (int gi = 0; gi < this.groupCount9140;
                    gi++) {
                GroupKey key = this.groupKeys9140.get(gi);
                int[] range = (int[]) ranges.get(gi);
                if (range[1] == 0) {
                    continue;
                }
                GLLoadedTexture tex = null;
                if (key.getTextureID() != null) {
                    tex = slotFor(rc, key.getTextureID())
                            .getLoadedTexture();
                }
                if (tex == null) {
                    tex = sprite;
                }
                if (tex != null) {
                    tex.GLDraw();
                } else {
                    GLES10.glBindTexture(
                            LegacyGlesBackend.GL_TEXTURE_2D,
                            0);
                }
                if (pass == 0) {
                    GLES10.glBlendFunc(key.getBlendSrc(),
                            key.getBlendDst());
                } else {
                    GLES10.glBlendFunc(770, 1);
                }
                ShortBuffer ib = this.indexBuffer
                        .duplicate();
                ib.position(range[0] * 6);
                GLES10.glDrawElements(4, range[1] * 6,
                        5123, ib);
            }
        }
        GLES10.glDisableClientState(32888);
        GLES10.glDisableClientState(32886);
        GLES10.glDepthMask(true);
        GLES10.glBlendFunc(770, 771);
        GLES10.glEnable(3008);
        GLES10.glBindTexture(
                LegacyGlesBackend.GL_TEXTURE_2D, 0);
        GLES10.glDisable(3553);
    }

    /* BUILD 9.20: ES1 fixed-function particle draw.
     * Same grouped quads/vertex data as the shader path;
     * current basic projection/modelview matrices apply. */
    private final void drawBasic(RenderContext rc, LinkedHashMap groups,
            ArrayList mainRanges, ArrayList glowRanges,
            GLLoadedTexture sprite, FloatBuffer vb,
            boolean gc9133) {
        GLES10.glEnable(3553);
        GLES10.glEnable(3042);
        GLES10.glDisable(3008);
        GLES10.glDepthMask(false);
        if (rc.getHasVBO()) {
            rc.glBindArrayBuffer(0);
            rc.glBindElementArrayBuffer(0);
        }
        GLES10.glEnableClientState(32884);
        GLES10.glEnableClientState(32888);
        GLES10.glEnableClientState(32886);
        FloatBuffer pos = vb.duplicate();
        pos.position(0);
        GLES10.glVertexPointer(3, 5126, 36, pos);
        FloatBuffer uv = vb.duplicate();
        uv.position(3);
        GLES10.glTexCoordPointer(2, 5126, 36, uv);
        FloatBuffer col = vb.duplicate();
        col.position(5);
        GLES10.glColorPointer(4, 5126, 36, col);
        ArrayList groupKeys;
        if (gc9133) {
            groupKeys = this.groupKeys9133;
            groupKeys.clear();
            groupKeys.addAll(groups.keySet());
        } else {
            groupKeys = new ArrayList(groups.keySet());
        }
        for (int pass = 0; pass < 2; pass++) {
            ArrayList ranges = pass == 0 ? mainRanges : glowRanges;
            for (int gi = 0; gi < groupKeys.size(); gi++) {
                GroupKey key = (GroupKey) groupKeys.get(gi);
                int[] range = (int[]) ranges.get(gi);
                if (range[1] == 0) {
                    continue;
                }
                GLLoadedTexture tex = null;
                if (key.getTextureID() != null) {
                    tex = slotFor(rc, key.getTextureID()).getLoadedTexture();
                }
                if (tex == null) {
                    tex = sprite;
                }
                if (tex != null) {
                    tex.GLDraw();
                } else {
                    GLES10.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
                }
                if (pass == 0) {
                    GLES10.glBlendFunc(key.getBlendSrc(), key.getBlendDst());
                } else {
                    GLES10.glBlendFunc(770, 1);
                }
                // Index buffer is CPU-side in basic; draw the
                // quad range as triangles from the index data.
                ShortBuffer ib = this.indexBuffer.duplicate();
                ib.position(range[0] * 6);
                GLES10.glDrawElements(4, range[1] * 6, 5123, ib);
            }
        }
        GLES10.glDisableClientState(32888);
        GLES10.glDisableClientState(32886);
        GLES10.glDepthMask(true);
        GLES10.glBlendFunc(770, 771);
        GLES10.glEnable(3008);
        GLES10.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
        GLES10.glDisable(3553);
    }

    private final void writeQuad(int quadIndex, SLParticleSim.Particle p, float camX, float camY, float camZ, float cr, float cg, float cb, float ca) {
        float rx;
        float ry;
        float rz;
        float ux;
        float speed2;
        float vz;
        float vy;
        float uy;
        float nvy;
        float atX = p.posX - camX;
        float atY = p.posY - camY;
        float atZ = p.posZ - camZ;
        float ry2 = -atX;
        float len = (float) Math.sqrt((atY * atY) + (ry2 * ry2) + (0.0f * 0.0f));
        if (len < 1.0E-6f) {
            rx = 1.0f;
            ry = 0.0f;
            rz = 0.0f;
        } else {
            rx = atY / len;
            ry = ry2 / len;
            rz = 0.0f / len;
        }
        float ux2 = (ry * atZ) - (rz * atY);
        float uy2 = (rz * atX) - (rx * atZ);
        float uz = (rx * atY) - (ry * atX);
        float len2 = (float) Math.sqrt((ux2 * ux2) + (uy2 * uy2) + (uz * uz));
        if (len2 > 1.0E-6f) {
            ux2 /= len2;
            uy2 /= len2;
            uz /= len2;
        }
        if ((p.flags & 32) == 0) {
            ux = ux2;
        } else {
            float vx = p.velX;
            float vy2 = p.velY;
            float vz2 = p.velZ;
            float speed3 = (vx * vx) + (vy2 * vy2) + (vz2 * vz2);
            if (speed3 > 1.0E-6f) {
                ux = ux2;
                float inv = 1.0f / ((float) Math.sqrt(speed3));
                float nvx = vx * inv;
                float nvy2 = vy2 * inv;
                float nvz = vz2 * inv;
                float fx = (nvx * rx) + (nvy2 * ry) + (nvz * rz);
                float fy = (nvx * ux) + (nvy2 * uy2) + (nvz * uz);
                float fl = (float) Math.sqrt((fx * fx) + (fy * fy));
                if (fl > 1.0E-6f) {
                    float fx2 = fx / fl;
                    float fy2 = fy / fl;
                    float nux = (fx2 * rx) + (fy2 * ux);
                    uy = (fx2 * ry) + (fy2 * uy2);
                    float nuz = (fx2 * rz) + (fy2 * uz);
                    float nrx = (fy2 * rx) - (fx2 * ux);
                    float nry = (fy2 * ry) - (fx2 * uy2);
                    float nrz = (fy2 * rz) - (fx2 * uz);
                    ux = nux;
                    speed2 = nrx;
                    vz = nry;
                    vy = nrz;
                    nvy = nuz;
                    float rx2 = p.scaleX;
                    float hx = rx2 * 0.5f;
                    float hy = p.scaleY * 0.5f;
                    int base = quadIndex * 4 * 9;
                    float rz2 = vy;
                    float ry3 = vz;
                    float rx3 = speed2;
                    writeVertex(base + 0, p, ((-speed2) * hx) - (ux * hy), ((-vz) * hx) - (uy * hy), ((-vy) * hx) - (nvy * hy), 0.0f, 0.0f, cr, cg, cb, ca);
                    writeVertex(base + 9, p, (rx3 * hx) - (ux * hy), (ry3 * hx) - (uy * hy), (rz2 * hx) - (nvy * hy), 1.0f, 0.0f, cr, cg, cb, ca);
                    writeVertex(base + 18, p, (rx3 * hx) + (ux * hy), (ry3 * hx) + (uy * hy), (rz2 * hx) + (nvy * hy), 1.0f, 1.0f, cr, cg, cb, ca);
                    writeVertex(base + 27, p, ((-rx3) * hx) + (ux * hy), ((-ry3) * hx) + (uy * hy), ((-rz2) * hx) + (nvy * hy), 0.0f, 1.0f, cr, cg, cb, ca);
                    return;
                }
            }
            ux = ux2;
        }
        speed2 = rx;
        vz = ry;
        vy = rz;
        uy = uy2;
        nvy = uz;
        float rx4 = p.scaleX;
        float hx2 = rx4 * 0.5f;
        float hy2 = p.scaleY * 0.5f;
        int base2 = quadIndex * 4 * 9;
        float rz3 = vy;
        float ry4 = vz;
        float rx5 = speed2;
        writeVertex(base2 + 0, p, ((-speed2) * hx2) - (ux * hy2), ((-vz) * hx2) - (uy * hy2), ((-vy) * hx2) - (nvy * hy2), 0.0f, 0.0f, cr, cg, cb, ca);
        writeVertex(base2 + 9, p, (rx5 * hx2) - (ux * hy2), (ry4 * hx2) - (uy * hy2), (rz3 * hx2) - (nvy * hy2), 1.0f, 0.0f, cr, cg, cb, ca);
        writeVertex(base2 + 18, p, (rx5 * hx2) + (ux * hy2), (ry4 * hx2) + (uy * hy2), (rz3 * hx2) + (nvy * hy2), 1.0f, 1.0f, cr, cg, cb, ca);
        writeVertex(base2 + 27, p, ((-rx5) * hx2) + (ux * hy2), ((-ry4) * hx2) + (uy * hy2), ((-rz3) * hx2) + (nvy * hy2), 0.0f, 1.0f, cr, cg, cb, ca);
    }

    private final void writeVertex(int offset, SLParticleSim.Particle p, float dx, float dy, float dz, float u, float v, float r, float g, float b, float a) {
        this.vertexData[offset + 0] = p.posX + dx;
        this.vertexData[offset + 1] = p.posY + dy;
        this.vertexData[offset + 2] = p.posZ + dz;
        this.vertexData[offset + 3] = u;
        this.vertexData[offset + 4] = v;
        this.vertexData[offset + 5] = r;
        this.vertexData[offset + 6] = g;
        this.vertexData[offset + 7] = b;
        this.vertexData[offset + 8] = a;
    }
}
