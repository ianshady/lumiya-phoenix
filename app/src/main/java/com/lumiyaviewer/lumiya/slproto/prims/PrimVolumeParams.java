package com.lumiyaviewer.lumiya.slproto.prims;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdate;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PrimVolumeParams.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000T\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0005\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0006\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u0000 \u001e2\u00020\u0001:\u0001\u001eB\u0005¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0011\u001a\u00020\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\b\u0010\u0014\u001a\u00020\u000bH\u0016J\u0006\u0010\u0015\u001a\u00020\u0012J\u0006\u0010\u0016\u001a\u00020\u0012J\u0006\u0010\u0017\u001a\u00020\u0012J\b\u0010\u0018\u001a\u00020\u0019H\u0016J\u000e\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001dR\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R2\u0010\t\u001a\"\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\f\u0018\u00010\nj\u0010\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\f\u0018\u0001`\r8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;", "", "()V", "FlexiParams", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimFlexibleParams;", "PathParams", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimPathParams;", "ProfileParams", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimProfileParams;", "RenderMaterialIDs", "Ljava/util/HashMap;", "", "Ljava/util/UUID;", "Lkotlin/collections/HashMap;", "SculptID", "SculptType", "", "equals", "", "other", "hashCode", "isFlexible", "isMesh", "isSculpt", "toString", "", "unpackExtraParams", "", "byteBuffer", "Ljava/nio/ByteBuffer;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class PrimVolumeParams {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final byte LL_SCULPT_FLAG_INVERT = 64;
    public static final byte LL_SCULPT_FLAG_MIRROR = -128;
    public static final byte LL_SCULPT_TYPE_CYLINDER = 4;
    public static final byte LL_SCULPT_TYPE_MASK = 7;
    public static final byte LL_SCULPT_TYPE_MESH = 5;
    public static final byte LL_SCULPT_TYPE_NONE = 0;
    public static final byte LL_SCULPT_TYPE_PLANE = 3;
    public static final byte LL_SCULPT_TYPE_SPHERE = 1;
    public static final byte LL_SCULPT_TYPE_TORUS = 2;
    public static final short PARAMS_FLEXIBLE = 16;
    public static final short PARAMS_LIGHT = 32;
    public static final short PARAMS_LIGHT_IMAGE = 64;
    public static final short PARAMS_MESH = 96;
    public static final short PARAMS_RENDER_MATERIAL = 128;
    public static final short PARAMS_RESERVED = 80;
    public static final short PARAMS_SCULPT = 48;
    // ANIMESH (unified4): Linden llprimitive.h LEP_EXTENDED_MESH = 0x70.
    // Payload is a single U32 of LLExtendedMeshParams flags; bit 0
    // (ANIMATED_MESH_ENABLED_FLAG) marks an animated mesh (animesh).
    // Firestorm: LLVOVolume::isAnimatedObject() reads exactly this.
    public static final short PARAMS_EXTENDED_MESH = 112;
    public static final int EXTENDED_MESH_ANIMATED_FLAG = 1;
    public int ExtendedMeshFlags;
    // BUILD 46: parse provenance for ExtendedMeshFlags -- true only
    // when the parse that produced this instance actually carried
    // the extended-mesh block (case 112 below). ExtendedMeshFlags
    // alone cannot distinguish "block present, flags 0" from "block
    // absent" (the field defaults to 0), and the distinction is
    // load-bearing: Firestorm's ANIMATED flag is persistent volume
    // state that changes only on a parameter transition, so an
    // update that does not mention the block must not be read as
    // clearing it (build45-animesh-regression-audit.md SS2.3.1).
    // Deliberately NOT part of equals/hashCode: it is provenance of
    // the parse, not params identity -- two params with the same
    // flag value are the same params however the value arrived.
    // Read by SLObjectInfo.recordAnimatedObjectFlag at parse time,
    // on the fresh instance, before pooling.
    public boolean ExtendedMeshFlagsPresent;
    public PrimFlexibleParams FlexiParams;
    public PrimPathParams PathParams;
    public PrimProfileParams ProfileParams;
    public HashMap<Integer, UUID> RenderMaterialIDs;
    /* BUILD 9.103: extra-params delivery census of the
     * parse that produced this instance, e.g.
     * "[96:17,128:18]" or "absent"/"empty". Provenance
     * only (not equals/hashCode): the Dev scan prints it
     * to separate "sim sent no block 128" from "block
     * 128 delivered but IDs lost" (kitchen cabinets). */
    public String extraParamsCensus;
    /* BUILD 9.95: local light prim params (ExtraParams
     * case 32, PARAMS_LIGHT). LightColor is RGBA with
     * alpha = intensity (Firestorm LLLightParams shape);
     * null = not a light prim. Part of equals/hashCode
     * (pooled identity): a light change must produce
     * unequal params so the drawable refreshes. */
    public float[] LightColor;
    public float LightRadius;
    public float LightFalloff;
    public float LightCutoff;
    public UUID SculptID;
    public byte SculptType;

    public PrimVolumeParams() {
    }

    @JvmStatic
    public static final PrimVolumeParams createFromObjectUpdate(ObjectUpdate.ObjectData objectData) {
        return INSTANCE.createFromObjectUpdate(objectData);
    }

    @JvmStatic
    public static final PrimVolumeParams createFromPackedData(ByteBuffer byteBuffer) {
        return INSTANCE.createFromPackedData(byteBuffer);
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof PrimVolumeParams) || this.SculptType != ((PrimVolumeParams) other).SculptType) {
            return false;
        }
        // ANIMESH (unified4): the extended-mesh flags are part of params
        // identity (instances are pooled via PrimParamsPool): a flag
        // change must produce unequal params so the drawable rebuilds.
        if (this.ExtendedMeshFlags != ((PrimVolumeParams) other).ExtendedMeshFlags) {
            return false;
        }
        UUID sculptID = this.SculptID;
        if ((sculptID == null) != (((PrimVolumeParams) other).SculptID == null)) {
            return false;
        }
        if (sculptID != null && !sculptID.equals(((PrimVolumeParams) other).SculptID)) {
            return false;
        }
        PrimProfileParams profileParams = this.ProfileParams;
        if ((profileParams == null) != (((PrimVolumeParams) other).ProfileParams == null)) {
            return false;
        }
        if (profileParams != null && !profileParams.equals(((PrimVolumeParams) other).ProfileParams)) {
            return false;
        }
        PrimPathParams pathParams = this.PathParams;
        if ((pathParams == null) != (((PrimVolumeParams) other).PathParams == null)) {
            return false;
        }
        if (pathParams != null && !pathParams.equals(((PrimVolumeParams) other).PathParams)) {
            return false;
        }
        PrimFlexibleParams flexiParams = this.FlexiParams;
        if ((flexiParams == null) != (((PrimVolumeParams) other).FlexiParams == null)) {
            return false;
        }
        if (flexiParams != null && !flexiParams.equals(((PrimVolumeParams) other).FlexiParams)) {
            return false;
        }
        if ((this.LightColor == null) != (((PrimVolumeParams) other).LightColor == null)) {
            return false;
        }
        if (this.LightColor != null) {
            for (int li = 0; li < 4; li++) {
                if (this.LightColor[li] != ((PrimVolumeParams) other).LightColor[li]) {
                    return false;
                }
            }
            if (this.LightRadius != ((PrimVolumeParams) other).LightRadius
                    || this.LightFalloff != ((PrimVolumeParams) other).LightFalloff
                    || this.LightCutoff != ((PrimVolumeParams) other).LightCutoff) {
                return false;
            }
        }
        HashMap<Integer, UUID> map = this.RenderMaterialIDs;
        if ((map == null) != (((PrimVolumeParams) other).RenderMaterialIDs == null)) {
            return false;
        }
        return map == null || Intrinsics.areEqual(map, ((PrimVolumeParams) other).RenderMaterialIDs);
    }

    public int hashCode() {
        int result;
        int i = (this.SculptType * 17) + this.ExtendedMeshFlags;
        if (this.SculptID != null) {
            UUID uuid = this.SculptID;
            i += (uuid != null ? uuid.hashCode() : 0) * 3;
        }
        PrimPathParams primPathParams = this.PathParams;
        int iHashCode = ((primPathParams != null ? primPathParams.hashCode() : 0) * 37) + i;
        PrimProfileParams primProfileParams = this.ProfileParams;
        int hashCode = iHashCode + (primProfileParams != null ? primProfileParams.hashCode() : 0);
        if (this.FlexiParams != null) {
            PrimFlexibleParams primFlexibleParams = this.FlexiParams;
            result = (primFlexibleParams != null ? primFlexibleParams.hashCode() : 0) + hashCode;
        } else {
            result = hashCode;
        }
        if (this.LightColor != null) {
            for (int li = 0; li < 4; li++) {
                result = result * 31 + Float.floatToIntBits(this.LightColor[li]);
            }
            result = result * 31 + Float.floatToIntBits(this.LightRadius);
            result = result * 31 + Float.floatToIntBits(this.LightFalloff);
            result = result * 31 + Float.floatToIntBits(this.LightCutoff);
        }
        if (this.RenderMaterialIDs != null) {
            HashMap<Integer, UUID> map = this.RenderMaterialIDs;
            return result + ((map != null ? map.hashCode() : 0) * 13);
        }
        return result;
    }

    public final boolean isFlexible() {
        return this.FlexiParams != null;
    }

    public final boolean isMesh() {
        return this.SculptID != null && (this.SculptType & 7) == 5;
    }

    public final boolean isSculpt() {
        return this.SculptID != null;
    }

    public String toString() {
        return "{Volume: SculptType 0x" + Integer.toHexString(this.SculptType) + ", SculptID " + (this.SculptID != null ? String.valueOf(this.SculptID) : "null") + ", Path = (" + this.PathParams + "), Profile = (" + this.ProfileParams + ")}";
    }

    /* BUILD 9.95: parse a PARAMS_LIGHT payload at the
     * buffer's current position: Color4U RGBA bytes,
     * then little-endian F32 radius, falloff, cutoff
     * (16 bytes total). Radius clamped 0.1..20, falloff
     * 0.01..2 (Firestorm editor ranges); non-finite
     * values reject the block. Returns false without
     * touching state on a short/invalid payload. */
    public final boolean parseLightParams(ByteBuffer byteBuffer) {
        if (byteBuffer.remaining() < 16) {
            return false;
        }
        float[] color = new float[4];
        for (int li = 0; li < 4; li++) {
            color[li] = (byteBuffer.get() & 255) / 255.0f;
        }
        float radius = byteBuffer.getFloat();
        float falloff = byteBuffer.getFloat();
        float cutoff = byteBuffer.getFloat();
        if (!Float.isFinite(radius) || !Float.isFinite(falloff)
                || !Float.isFinite(cutoff)) {
            return false;
        }
        this.LightColor = color;
        this.LightRadius = Math.max(0.1f, Math.min(20.0f, radius));
        this.LightFalloff = Math.max(0.01f, Math.min(2.0f, falloff));
        this.LightCutoff = Math.max(0.0f, Math.min(180.0f, cutoff));
        return true;
    }

    public final void clearLightParams() {
        this.LightColor = null;
        this.LightRadius = 0.0f;
        this.LightFalloff = 0.0f;
        this.LightCutoff = 0.0f;
    }

    /* BUILD 9.95: shallow copy for ObjectExtraParams
     * light updates -- pooled instances are shared and
     * must never be mutated in place. */
    public final PrimVolumeParams copyParams() {
        PrimVolumeParams copy = new PrimVolumeParams();
        copy.FlexiParams = this.FlexiParams;
        copy.PathParams = this.PathParams;
        copy.ProfileParams = this.ProfileParams;
        copy.RenderMaterialIDs = this.RenderMaterialIDs;
        copy.extraParamsCensus = this.extraParamsCensus;
        copy.SculptID = this.SculptID;
        copy.SculptType = this.SculptType;
        copy.ExtendedMeshFlags = this.ExtendedMeshFlags;
        copy.ExtendedMeshFlagsPresent = this.ExtendedMeshFlagsPresent;
        copy.LightColor = this.LightColor == null ? null
                : this.LightColor.clone();
        copy.LightRadius = this.LightRadius;
        copy.LightFalloff = this.LightFalloff;
        copy.LightCutoff = this.LightCutoff;
        return copy;
    }

    /* BUILD 9.103 (D5): robust extra-params unpack.
     * Pre-9.103 assumed little-endian entry (the
     * compressed path can rewind into the blob with
     * big-endian left by a failed TE parse, byte-
     * swapping type/size and throwing an uncaught
     * IllegalArgumentException from position(), losing
     * the whole object update), read case-128 entries
     * unbounded by block end and assigned the map only
     * after the loop (one bad entry lost every ID and
     * every later param), and swallowed underflow for
     * the whole blob. Now: order forced LE at entry,
     * each block bounds-clamped and isolated in its
     * own try/catch (Firestorm unpacks each param from
     * its own bounded sub-buffer), the 128 map is
     * assigned incrementally with only entries that
     * fit inside the block, and a census of delivered
     * block types/sizes is recorded for the Dev scan. */
    public final void unpackExtraParams(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        StringBuilder census = new StringBuilder("[");
        try {
            byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
            if (!byteBuffer.hasRemaining()) {
                this.extraParamsCensus = "empty";
                return;
            }
            int paramCount = byteBuffer.get() & 255;
            for (int i = 0; i < paramCount; i++) {
                if (byteBuffer.remaining() < 6) {
                    break;
                }
                byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
                short type = byteBuffer.getShort();
                int size = byteBuffer.getInt();
                int start = byteBuffer.position();
                long endL = (long) start + (long) size;
                int blockEnd = endL < start ? start
                        : endL > byteBuffer.capacity()
                                ? byteBuffer.capacity()
                                : (int) endL;
                if (census.length() > 1) census.append(',');
                census.append(type).append(':').append(size);
                try {
                    switch (type) {
                        case 16:
                            if (blockEnd - start >= 1) {
                                this.FlexiParams =
                                    new PrimFlexibleParams(
                                            byteBuffer, blockEnd);
                            }
                            break;
                        case 32:
                            if (blockEnd - start >= 16) {
                                parseLightParams(byteBuffer);
                            }
                            break;
                        case 48:
                        case 96:
                            if (blockEnd - start >= 17) {
                                byteBuffer.order(
                                        ByteOrder.BIG_ENDIAN);
                                this.SculptID = UUIDPool.INSTANCE
                                    .getUUID(new UUID(
                                        byteBuffer.getLong(),
                                        byteBuffer.getLong()));
                                byteBuffer.order(
                                        ByteOrder.LITTLE_ENDIAN);
                                this.SculptType = byteBuffer.get();
                            }
                            break;
                        case 112:
                            if (blockEnd - start >= 4) {
                                this.ExtendedMeshFlags =
                                        byteBuffer.getInt();
                                this.ExtendedMeshFlagsPresent =
                                        true;
                            }
                            break;
                        case 128: {
                            HashMap<Integer, UUID> map =
                                    new HashMap<>();
                            // Assigned incrementally: a
                            // truncated tail entry keeps
                            // every complete entry before it.
                            this.RenderMaterialIDs = map;
                            if (blockEnd - start >= 1) {
                                int count = byteBuffer.get() & 255;
                                for (int e = 0; e < count; e++) {
                                    if (blockEnd
                                            - byteBuffer.position()
                                            < 17) {
                                        break;
                                    }
                                    int face = byteBuffer.get()
                                            & 255;
                                    byteBuffer.order(
                                            ByteOrder.BIG_ENDIAN);
                                    UUID materialID =
                                        UUIDPool.INSTANCE.getUUID(
                                            new UUID(
                                                byteBuffer.getLong(),
                                                byteBuffer.getLong()));
                                    byteBuffer.order(
                                            ByteOrder.LITTLE_ENDIAN);
                                    /* BUILD 9.106: zero /
                                     * override-null entry =
                                     * no material (Firestorm
                                     * null UUID clears);
                                     * storing it pinned the
                                     * face to placeholder PBR
                                     * and blocked legacy/
                                     * shiny fallback. */
                                    if (materialID != null
                                            && !(materialID.getMostSignificantBits() == 0
                                                && materialID.getLeastSignificantBits() == 0)
                                            && !(materialID.getMostSignificantBits() == -1L
                                                && materialID.getLeastSignificantBits() == -1L)) {
                                        map.put(Integer.valueOf(face),
                                                materialID);
                                    }
                                }
                            }
                            break;
                        }
                        default:
                            break;
                    }
                } catch (Throwable blockError) {
                    // Per-block isolation: one malformed
                    // block never loses later params.
                    Debug.Warning(blockError instanceof Exception
                            ? (Exception) blockError
                            : new Exception(blockError));
                } finally {
                    byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
                    try {
                        byteBuffer.position(
                                Math.min(blockEnd,
                                        byteBuffer.capacity()));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
                if (endL > byteBuffer.capacity()) {
                    break;
                }
            }
        } catch (BufferUnderflowException e2) {
            Debug.Warning(e2);
        } catch (IllegalArgumentException e3) {
            Debug.Warning(e3);
        } finally {
            byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
            census.append(']');
            this.extraParamsCensus = census.toString();
        }
    }

    /* JADX INFO: compiled from: PrimVolumeParams.kt */
    @Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0005\n\u0002\b\t\n\u0002\u0010\n\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0018H\u0007J\u0010\u0010\u0019\u001a\u00020\u00162\u0006\u0010\u001a\u001a\u00020\u001bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u000eX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u000eX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u000eX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u000eX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u000eX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u000eX\u0086T¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams$Companion;", "", "()V", "LL_SCULPT_FLAG_INVERT", "", "LL_SCULPT_FLAG_MIRROR", "LL_SCULPT_TYPE_CYLINDER", "LL_SCULPT_TYPE_MASK", "LL_SCULPT_TYPE_MESH", "LL_SCULPT_TYPE_NONE", "LL_SCULPT_TYPE_PLANE", "LL_SCULPT_TYPE_SPHERE", "LL_SCULPT_TYPE_TORUS", "PARAMS_FLEXIBLE", "", "PARAMS_LIGHT", "PARAMS_LIGHT_IMAGE", "PARAMS_MESH", "PARAMS_RENDER_MATERIAL", "PARAMS_RESERVED", "PARAMS_SCULPT", "createFromObjectUpdate", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;", "objectData", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectUpdate$ObjectData;", "createFromPackedData", "byteBuffer", "Ljava/nio/ByteBuffer;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final PrimVolumeParams createFromObjectUpdate(ObjectUpdate.ObjectData objectData) {
            Intrinsics.checkNotNullParameter(objectData, "objectData");
            PrimVolumeParams primVolumeParams = new PrimVolumeParams();
            primVolumeParams.PathParams = PrimParamsPool.INSTANCE.get(new PrimPathParams(objectData));
            primVolumeParams.ProfileParams = PrimParamsPool.INSTANCE.get(PrimProfileParams.INSTANCE.createFromObjectUpdate(objectData));
            return primVolumeParams;
        }

        @JvmStatic
        public final PrimVolumeParams createFromPackedData(ByteBuffer byteBuffer) {
            Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
            PrimVolumeParams primVolumeParams = new PrimVolumeParams();
            primVolumeParams.PathParams = PrimParamsPool.INSTANCE.get(new PrimPathParams(byteBuffer));
            primVolumeParams.ProfileParams = PrimParamsPool.INSTANCE.get(PrimProfileParams.INSTANCE.createFromPackedData(byteBuffer));
            return primVolumeParams;
        }
    }
}
