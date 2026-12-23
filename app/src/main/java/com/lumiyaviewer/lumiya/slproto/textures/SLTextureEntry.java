package com.lumiyaviewer.lumiya.slproto.textures;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.utils.InternPool;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: SLTextureEntry.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\n\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0015\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0006\n\u0002\u0010\u0012\n\u0002\b\u0002\u0018\u0000 $2\u00020\u0001:\u0001$B\u001f\b\u0012\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u000e\u0010\u0004\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00030\u0005¢\u0006\u0002\u0010\u0006B\u0017\b\u0012\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\n¢\u0006\u0002\u0010\u000bJ\u0006\u0010\u0011\u001a\u00020\u0003J\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u00032\u0006\u0010\u0013\u001a\u00020\nJ\u0018\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\u0016\u001a\u00020\u0017H\u0002J\u0018\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\u001a\u001a\u00020\nH\u0002J\u0013\u0010\u001b\u001a\u00020\u001c2\b\u0010\u001d\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\u0006\u0010\u001e\u001a\u00020\nJ\b\u0010\u001f\u001a\u00020\nH\u0002J\b\u0010 \u001a\u00020\nH\u0016J\u0006\u0010!\u001a\u00020\u001cJ\u0006\u0010\"\u001a\u00020#R\u000e\u0010\f\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0018\u0010\r\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00030\u0005X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u000eR\u000e\u0010\u000f\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006%"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntry;", "", "defaultTexture", "Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntryFace;", "faceTextures", "", "(Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntryFace;[Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntryFace;)V", "byteBuffer", "Ljava/nio/ByteBuffer;", "unused", "", "(Ljava/nio/ByteBuffer;I)V", "DefaultTexture", "FaceTextures", "[Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntryFace;", "faceMask", "hashValue", "GetDefaultTexture", "GetFace", "i", "ReadFaceBitfield", "", "bitCount", "", "WriteFaceBitfield", "", "faceBits", "equals", "", "obj", "getFaceMask", "getHashValue", "hashCode", "isSingleFace", "packByteArray", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLTextureEntry {
    // Build 9.18: faces a texture entry can describe: 8 for prims,
    // 45 for avatars (Linden TEX_NUM_INDICES). Phoenix stopped at
    // 32 and read face bitfields into an int, so the Bakes on Mesh
    // slots (faces 40-44: left arm/leg, aux1-3 -- EvoX skin rides
    // AUX1, face 42) were dropped at parse and the placeholder
    // texture was sampled instead of the bake. Bitfields are
    // 64-bit now, mirroring the Redux widening. Strict no-op for
    // prim TEs: hash fold and pack bytes unchanged for faces <32.
    public static final int MAX_FACES = 45;
    private final SLTextureEntryFace DefaultTexture;
    private final SLTextureEntryFace[] FaceTextures;
    private final long faceMask;
    private final int hashValue;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final SLTextureEntryFace[] emptyFaces = new SLTextureEntryFace[0];
    private static final InternPool<SLTextureEntry> pool = new InternPool<>();

    public /* synthetic */ SLTextureEntry(SLTextureEntryFace sLTextureEntryFace, SLTextureEntryFace[] sLTextureEntryFaceArr, DefaultConstructorMarker defaultConstructorMarker) {
        this(sLTextureEntryFace, sLTextureEntryFaceArr);
    }

    public /* synthetic */ SLTextureEntry(ByteBuffer byteBuffer, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(byteBuffer, i);
    }

    @JvmStatic
    public static final SLTextureEntry create(SLTextureEntryFace sLTextureEntryFace, SLTextureEntryFace[] sLTextureEntryFaceArr) {
        return INSTANCE.create(sLTextureEntryFace, sLTextureEntryFaceArr);
    }

    @JvmStatic
    public static final SLTextureEntry create(ByteBuffer byteBuffer, int i) {
        return INSTANCE.create(byteBuffer, i);
    }

    private SLTextureEntry(SLTextureEntryFace defaultTexture, SLTextureEntryFace[] faceTextures) {
        this.DefaultTexture = defaultTexture;
        this.FaceTextures = faceTextures;
        long i = 0;
        int length = faceTextures.length;
        for (int i2 = 0; i2 < length && i2 < MAX_FACES; i2++) {
            if (faceTextures[i2] != null) {
                i |= 1L << i2;
            }
        }
        this.faceMask = i;
        this.hashValue = computeHashValue();
    }

    private SLTextureEntry(ByteBuffer byteBuffer, int length) {
        MutableSLTextureEntryFace mutableSLTextureEntryFaceCreateFace;
        MutableSLTextureEntryFace mutableSLTextureEntryFaceCreateFace2;
        MutableSLTextureEntryFace mutableSLTextureEntryFaceCreateFace3;
        MutableSLTextureEntryFace mutableSLTextureEntryFaceCreateFace4;
        MutableSLTextureEntryFace mutableSLTextureEntryFaceCreateFace5;
        MutableSLTextureEntryFace mutableSLTextureEntryFaceCreateFace6;
        MutableSLTextureEntryFace mutableSLTextureEntryFaceCreateFace7;
        MutableSLTextureEntryFace mutableSLTextureEntryFaceCreateFace8;
        MutableSLTextureEntryFace mutableSLTextureEntryFaceCreateFace9;
        MutableSLTextureEntryFace mutableSLTextureEntryFaceCreateFace10;
        MutableSLTextureEntryFace mutableDefault = new MutableSLTextureEntryFace(-1);
        /* BUILD 9.113 (materials desk P1): bound the parse
         * to the TE blob length. On the compressed route
         * the buffer spans TE + TextureAnim (0x40) and/or
         * particle (0x400) trailing blocks; ignoring the
         * length let field 11 read those blocks as legacy
         * material IDs (the manufactured 00000003-... IDs
         * in scan _21), overwriting real per-face IDs when
         * a real field 11 was present. Full/terse/avatar
         * callers pass exact lengths, so they are
         * unchanged. The original limit is restored
         * before return: the compressed caller rewinds
         * the same buffer for extra params. */
        int originalLimit = byteBuffer.limit();
        if (length > 0) {
            byteBuffer.limit((int) Math.min(
                    (long) originalLimit,
                    (long) byteBuffer.position() + length));
        }
        if (byteBuffer.limit() - byteBuffer.position() < 16) {
            SLTextureEntryFace sLTextureEntryFaceCreate = SLTextureEntryFace.INSTANCE.create(mutableDefault);
            Intrinsics.checkNotNull(sLTextureEntryFaceCreate);
            this.DefaultTexture = sLTextureEntryFaceCreate;
            this.FaceTextures = emptyFaces;
            this.faceMask = 0;
            this.hashValue = computeHashValue();
            byteBuffer.limit(originalLimit);
            return;
        }
        MutableSLTextureEntryFace[] mutableFaces = new MutableSLTextureEntryFace[MAX_FACES];
        long[] faceMaskAcc = new long[1];
        int[] bitCount = new int[1];
        mutableDefault.setTextureID(UUIDPool.INSTANCE.getUUID(INSTANCE.getUUID(byteBuffer)));
        while (true) {
            long faceBits = ReadFaceBitfield(byteBuffer, bitCount);
            if (faceBits == 0) {
                break;
            }
            UUID uuid = UUIDPool.INSTANCE.getUUID(INSTANCE.getUUID(byteBuffer));
            long bit = 1;
            int i3 = 0;
            while (i3 < bitCount[0]) {
                if ((faceBits & bit) != 0 && (mutableSLTextureEntryFaceCreateFace10 = INSTANCE.CreateFace(mutableFaces, i3, faceMaskAcc)) != null) {
                    mutableSLTextureEntryFaceCreateFace10.setTextureID(uuid);
                }
                i3++;
                bit <<= 1;
            }
        }
        mutableDefault.setRGBA(byteBuffer.getInt());
        while (true) {
            long faceBits2 = ReadFaceBitfield(byteBuffer, bitCount);
            if (faceBits2 == 0) {
                break;
            }
            int rgba = byteBuffer.getInt();
            long bit2 = 1;
            int i6 = 0;
            while (i6 < bitCount[0]) {
                if ((faceBits2 & bit2) != 0 && (mutableSLTextureEntryFaceCreateFace9 = INSTANCE.CreateFace(mutableFaces, i6, faceMaskAcc)) != null) {
                    mutableSLTextureEntryFaceCreateFace9.setRGBA(rgba);
                }
                i6++;
                bit2 <<= 1;
            }
        }
        mutableDefault.setRepeatU(byteBuffer.getFloat());
        while (true) {
            long faceBits3 = ReadFaceBitfield(byteBuffer, bitCount);
            if (faceBits3 == 0) {
                break;
            }
            float f = byteBuffer.getFloat();
            long bit3 = 1;
            int i8 = 0;
            while (i8 < bitCount[0]) {
                if ((faceBits3 & bit3) != 0 && (mutableSLTextureEntryFaceCreateFace8 = INSTANCE.CreateFace(mutableFaces, i8, faceMaskAcc)) != null) {
                    mutableSLTextureEntryFaceCreateFace8.setRepeatU(f);
                }
                i8++;
                bit3 <<= 1;
            }
        }
        mutableDefault.setRepeatV(byteBuffer.getFloat());
        while (true) {
            long faceBits4 = ReadFaceBitfield(byteBuffer, bitCount);
            if (faceBits4 == 0) {
                break;
            }
            float f2 = byteBuffer.getFloat();
            long bit4 = 1;
            int i10 = 0;
            while (i10 < bitCount[0]) {
                if ((faceBits4 & bit4) != 0 && (mutableSLTextureEntryFaceCreateFace7 = INSTANCE.CreateFace(mutableFaces, i10, faceMaskAcc)) != null) {
                    mutableSLTextureEntryFaceCreateFace7.setRepeatV(f2);
                }
                i10++;
                bit4 <<= 1;
            }
        }
        mutableDefault.setOffsetU(INSTANCE.getOffset(byteBuffer));
        while (true) {
            long faceBits5 = ReadFaceBitfield(byteBuffer, bitCount);
            if (faceBits5 == 0) {
                break;
            }
            float offset = INSTANCE.getOffset(byteBuffer);
            long bit5 = 1;
            int i12 = 0;
            while (i12 < bitCount[0]) {
                if ((faceBits5 & bit5) != 0 && (mutableSLTextureEntryFaceCreateFace6 = INSTANCE.CreateFace(mutableFaces, i12, faceMaskAcc)) != null) {
                    mutableSLTextureEntryFaceCreateFace6.setOffsetU(offset);
                }
                i12++;
                bit5 <<= 1;
            }
        }
        mutableDefault.setOffsetV(INSTANCE.getOffset(byteBuffer));
        while (true) {
            long faceBits6 = ReadFaceBitfield(byteBuffer, bitCount);
            if (faceBits6 == 0) {
                break;
            }
            float offset2 = INSTANCE.getOffset(byteBuffer);
            long bit6 = 1;
            int i14 = 0;
            while (i14 < bitCount[0]) {
                if ((faceBits6 & bit6) != 0 && (mutableSLTextureEntryFaceCreateFace5 = INSTANCE.CreateFace(mutableFaces, i14, faceMaskAcc)) != null) {
                    mutableSLTextureEntryFaceCreateFace5.setOffsetV(offset2);
                }
                i14++;
                bit6 <<= 1;
            }
        }
        mutableDefault.setRotation(INSTANCE.getRotation(byteBuffer));
        while (true) {
            long faceBits7 = ReadFaceBitfield(byteBuffer, bitCount);
            if (faceBits7 == 0) {
                break;
            }
            float rotation = INSTANCE.getRotation(byteBuffer);
            long bit7 = 1;
            int i16 = 0;
            while (i16 < bitCount[0]) {
                if ((faceBits7 & bit7) != 0 && (mutableSLTextureEntryFaceCreateFace4 = INSTANCE.CreateFace(mutableFaces, i16, faceMaskAcc)) != null) {
                    mutableSLTextureEntryFaceCreateFace4.setRotation(rotation);
                }
                i16++;
                bit7 <<= 1;
            }
        }
        mutableDefault.setMaterial(byteBuffer.get());
        while (true) {
            long faceBits8 = ReadFaceBitfield(byteBuffer, bitCount);
            if (faceBits8 == 0) {
                break;
            }
            byte b = byteBuffer.get();
            long bit8 = 1;
            int i18 = 0;
            while (i18 < bitCount[0]) {
                if ((faceBits8 & bit8) != 0 && (mutableSLTextureEntryFaceCreateFace3 = INSTANCE.CreateFace(mutableFaces, i18, faceMaskAcc)) != null) {
                    mutableSLTextureEntryFaceCreateFace3.setMaterial(b);
                }
                i18++;
                bit8 <<= 1;
            }
        }
        mutableDefault.setMedia(byteBuffer.get());
        while (true) {
            long faceBits9 = ReadFaceBitfield(byteBuffer, bitCount);
            if (faceBits9 == 0) {
                break;
            }
            byte b2 = byteBuffer.get();
            long bit9 = 1;
            int i20 = 0;
            while (i20 < bitCount[0]) {
                if ((faceBits9 & bit9) != 0 && (mutableSLTextureEntryFaceCreateFace2 = INSTANCE.CreateFace(mutableFaces, i20, faceMaskAcc)) != null) {
                    mutableSLTextureEntryFaceCreateFace2.setMedia(b2);
                }
                i20++;
                bit9 <<= 1;
            }
        }
        mutableDefault.setGlow(INSTANCE.getGlow(byteBuffer));
        while (true) {
            long faceBits10 = ReadFaceBitfield(byteBuffer, bitCount);
            if (faceBits10 == 0) {
                break;
            }
            float glow = INSTANCE.getGlow(byteBuffer);
            long bit10 = 1;
            int i22 = 0;
            while (i22 < bitCount[0]) {
                if ((faceBits10 & bit10) != 0 && (mutableSLTextureEntryFaceCreateFace = INSTANCE.CreateFace(mutableFaces, i22, faceMaskAcc)) != null) {
                    mutableSLTextureEntryFaceCreateFace.setGlow(glow);
                }
                i22++;
                bit10 <<= 1;
            }
        }
        // BUILD 7.1 (materials-specular-audit.md S5 step 3a):
        // TE field 11, the per-face legacy material IDs
        // (Linden llprimitive.cpp parseTEMessage: the fields
        // are packed in order and material_data is LAST; the
        // packer writes no terminating zero bitfield for it --
        // Linden appends its own 0x00 before unpacking -- and
        // the field is absent entirely when the blob ends
        // after glow, in which case every ID is zero).
        // BUILD 9.113 (P1): the buffer is now bounded to
        // the TE blob (above), so "remaining" can no longer
        // include TextureAnim/particle trailing blocks.
        // Read the default UUID only when a whole UUID
        // remains inside the bound, and stop the per-face
        // loop on a truncated tail (bitfield with <16 bytes
        // after it) instead of reading past the field --
        // truncated tail = no (further) material field,
        // Firestorm parity. No ID-pattern filter: the IDs
        // were never server materials, the parse bound is
        // the fix.
        if (byteBuffer.remaining() >= 16) {
            mutableDefault.setMaterialID(INSTANCE.getUUID(byteBuffer));
            while (byteBuffer.hasRemaining()) {
                long faceBits11 = ReadFaceBitfield(byteBuffer, bitCount);
                if (faceBits11 == 0
                        || byteBuffer.remaining() < 16) {
                    break;
                }
                UUID materialID = INSTANCE.getUUID(byteBuffer);
                long bit11 = 1;
                int i24 = 0;
                while (i24 < bitCount[0]) {
                    MutableSLTextureEntryFace face11;
                    if ((faceBits11 & bit11) != 0 && (face11 = INSTANCE.CreateFace(mutableFaces, i24, faceMaskAcc)) != null) {
                        face11.setMaterialID(materialID);
                    }
                    i24++;
                    bit11 <<= 1;
                }
            }
        }
        byteBuffer.limit(originalLimit);
        this.faceMask = faceMaskAcc[0];
        int faceCount = 64 - Long.numberOfLeadingZeros(this.faceMask);
        SLTextureEntryFace sLTextureEntryFaceCreate2 = SLTextureEntryFace.INSTANCE.create(mutableDefault);
        Intrinsics.checkNotNull(sLTextureEntryFaceCreate2);
        this.DefaultTexture = sLTextureEntryFaceCreate2;
        if (faceCount == 0) {
            this.FaceTextures = emptyFaces;
        } else {
            SLTextureEntryFace[] faces = new SLTextureEntryFace[faceCount];
            for (int i25 = 0; i25 < faceCount; i25++) {
                faces[i25] = SLTextureEntryFace.INSTANCE.create(mutableFaces[i25]);
            }
            this.FaceTextures = faces;
        }
        this.hashValue = computeHashValue();
    }

    private final long ReadFaceBitfield(ByteBuffer byteBuffer, int[] bitCount) {
        byte b;
        bitCount[0] = 0;
        if (byteBuffer.position() >= byteBuffer.limit()) {
            return 0L;
        }
        long i = 0;
        do {
            b = byteBuffer.get();
            i = (i << 7) | ((long) (b & 127));
            bitCount[0] = bitCount[0] + 7;
        } while ((b & 128) != 0);
        return i;
    }

    private final void WriteFaceBitfield(ByteBuffer byteBuffer, long faceBits) {
        int count = 1;
        for (long rest = faceBits >>> 7; rest != 0; rest >>>= 7) {
            count++;
        }
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("WriteFaceBitfield: faceBits = 0x%08x, count %d", Arrays.copyOf(new Object[]{Long.valueOf(faceBits), Integer.valueOf(count)}, 2));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        Debug.Log(str);
        int shift2 = (count - 1) * 7;
        for (int i6 = 0; i6 < count; i6++) {
            byte b = (byte) ((faceBits >>> shift2) & 127);
            if (i6 != count - 1) {
                b = (byte) (b | 128);
            }
            StringCompanionObject stringCompanionObject2 = StringCompanionObject.INSTANCE;
            String str2 = String.format("WriteFaceBitfield: i = %d, shift = %d, byte 0x%02x", Arrays.copyOf(new Object[]{Integer.valueOf(i6), Integer.valueOf(shift2), Byte.valueOf(b)}, 3));
            Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
            Debug.Log(str2);
            byteBuffer.put(b);
            shift2 -= 7;
        }
    }

    private final int computeHashValue() {
        int length = this.FaceTextures.length + (int) (this.faceMask ^ (this.faceMask >>> 32)) + this.DefaultTexture.hashCode();
        long i = 1;
        int length2 = this.FaceTextures.length;
        for (int i2 = 0; i2 < length2; i2++) {
            if ((this.faceMask & i) != 0) {
                SLTextureEntryFace sLTextureEntryFace = this.FaceTextures[i2];
                Intrinsics.checkNotNull(sLTextureEntryFace);
                length += sLTextureEntryFace.hashCode();
            }
            i <<= 1;
        }
        return length;
    }

    /* JADX INFO: renamed from: GetDefaultTexture, reason: from getter */
    public final SLTextureEntryFace getDefaultTexture() {
        return this.DefaultTexture;
    }

    public final SLTextureEntryFace GetFace(int i) {
        if (i >= MAX_FACES) {
            return null;
        }
        if (i < this.FaceTextures.length && this.FaceTextures[i] != null) {
            return this.FaceTextures[i];
        }
        return this.DefaultTexture;
    }

    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj == null || !(obj instanceof SLTextureEntry) || this.faceMask != ((SLTextureEntry) obj).faceMask || this.FaceTextures.length != ((SLTextureEntry) obj).FaceTextures.length || !Intrinsics.areEqual(this.DefaultTexture, ((SLTextureEntry) obj).DefaultTexture)) {
            return false;
        }
        long i = 1;
        int length = this.FaceTextures.length;
        for (int i2 = 0; i2 < length; i2++) {
            if ((this.faceMask & i) != 0 && !Intrinsics.areEqual(this.FaceTextures[i2], ((SLTextureEntry) obj).FaceTextures[i2])) {
                return false;
            }
            i <<= 1;
        }
        return true;
    }

    public final long getFaceMask() {
        return this.faceMask;
    }

    /* JADX INFO: renamed from: hashCode, reason: from getter */
    public int getHashValue() {
        return this.hashValue;
    }

    public final boolean isSingleFace() {
        return this.faceMask == 0;
    }

    public final byte[] packByteArray() {
        ByteBuffer allocate = ByteBuffer.allocate(65535);
        Companion companion = INSTANCE;
        Intrinsics.checkNotNull(allocate);
        companion.putUUID(allocate, this.DefaultTexture.getTextureIDValue());
        int i = 0;
        int length = this.FaceTextures.length;
        while (true) {
            if (i >= length) {
                break;
            }
            SLTextureEntryFace face = this.FaceTextures[i];
            if (face != null) {
                if (this.DefaultTexture.getTextureIDValue() == null || !Intrinsics.areEqual(face.getTextureID(this.DefaultTexture), this.DefaultTexture.getTextureIDValue())) {
                    WriteFaceBitfield(allocate, 1L << i);
                    INSTANCE.putUUID(allocate, face.getTextureID(this.DefaultTexture));
                }
            }
            i++;
        }
        WriteFaceBitfield(allocate, 0);
        allocate.putInt(this.DefaultTexture.getRgba());
        int length2 = this.FaceTextures.length;
        for (int i2 = 0; i2 < length2; i2++) {
            SLTextureEntryFace face2 = this.FaceTextures[i2];
            if (face2 != null && face2.getRGBA(this.DefaultTexture) != this.DefaultTexture.getRgba()) {
                WriteFaceBitfield(allocate, 1L << i2);
                allocate.putInt(face2.getRGBA(this.DefaultTexture));
            }
        }
        WriteFaceBitfield(allocate, 0);
        allocate.putFloat(this.DefaultTexture.getRepeatU());
        int length3 = this.FaceTextures.length;
        for (int i3 = 0; i3 < length3; i3++) {
            SLTextureEntryFace face3 = this.FaceTextures[i3];
            if (face3 != null) {
                if (!(face3.getRepeatU(this.DefaultTexture) == this.DefaultTexture.getRepeatU())) {
                    WriteFaceBitfield(allocate, 1L << i3);
                    allocate.putFloat(face3.getRepeatU(this.DefaultTexture));
                }
            }
        }
        WriteFaceBitfield(allocate, 0);
        allocate.putFloat(this.DefaultTexture.getRepeatV());
        int length4 = this.FaceTextures.length;
        for (int i4 = 0; i4 < length4; i4++) {
            SLTextureEntryFace face4 = this.FaceTextures[i4];
            if (face4 != null) {
                if (!(face4.getRepeatV(this.DefaultTexture) == this.DefaultTexture.getRepeatV())) {
                    WriteFaceBitfield(allocate, 1L << i4);
                    allocate.putFloat(face4.getRepeatV(this.DefaultTexture));
                }
            }
        }
        WriteFaceBitfield(allocate, 0);
        INSTANCE.putOffset(allocate, this.DefaultTexture.getOffsetU());
        int length5 = this.FaceTextures.length;
        for (int i5 = 0; i5 < length5; i5++) {
            SLTextureEntryFace face5 = this.FaceTextures[i5];
            if (face5 != null) {
                if (!(face5.getOffsetU(this.DefaultTexture) == this.DefaultTexture.getOffsetU())) {
                    WriteFaceBitfield(allocate, 1L << i5);
                    INSTANCE.putOffset(allocate, face5.getOffsetU(this.DefaultTexture));
                }
            }
        }
        WriteFaceBitfield(allocate, 0);
        INSTANCE.putOffset(allocate, this.DefaultTexture.getOffsetV());
        int length6 = this.FaceTextures.length;
        for (int i6 = 0; i6 < length6; i6++) {
            SLTextureEntryFace face6 = this.FaceTextures[i6];
            if (face6 != null) {
                if (!(face6.getOffsetV(this.DefaultTexture) == this.DefaultTexture.getOffsetV())) {
                    WriteFaceBitfield(allocate, 1L << i6);
                    INSTANCE.putOffset(allocate, face6.getOffsetV(this.DefaultTexture));
                }
            }
        }
        WriteFaceBitfield(allocate, 0);
        INSTANCE.putRotation(allocate, this.DefaultTexture.getRotation());
        int length7 = this.FaceTextures.length;
        for (int i7 = 0; i7 < length7; i7++) {
            SLTextureEntryFace face7 = this.FaceTextures[i7];
            if (face7 != null) {
                if (!(face7.getRotation(this.DefaultTexture) == this.DefaultTexture.getRotation())) {
                    WriteFaceBitfield(allocate, 1L << i7);
                    INSTANCE.putRotation(allocate, face7.getRotation(this.DefaultTexture));
                }
            }
        }
        WriteFaceBitfield(allocate, 0);
        allocate.put(this.DefaultTexture.getMaterialb());
        int length8 = this.FaceTextures.length;
        for (int i8 = 0; i8 < length8; i8++) {
            SLTextureEntryFace face8 = this.FaceTextures[i8];
            if (face8 != null && face8.getMaterial(this.DefaultTexture) != this.DefaultTexture.getMaterialb()) {
                WriteFaceBitfield(allocate, 1L << i8);
                allocate.put(face8.getMaterial(this.DefaultTexture));
            }
        }
        WriteFaceBitfield(allocate, 0);
        allocate.put(this.DefaultTexture.getMediab());
        int length9 = this.FaceTextures.length;
        for (int i9 = 0; i9 < length9; i9++) {
            SLTextureEntryFace face9 = this.FaceTextures[i9];
            if (face9 != null && face9.getMedia(this.DefaultTexture) != this.DefaultTexture.getMediab()) {
                WriteFaceBitfield(allocate, 1L << i9);
                allocate.put(face9.getMedia(this.DefaultTexture));
            }
        }
        WriteFaceBitfield(allocate, 0);
        INSTANCE.putGlow(allocate, this.DefaultTexture.getGlow());
        int length10 = this.FaceTextures.length;
        for (int i10 = 0; i10 < length10; i10++) {
            SLTextureEntryFace face10 = this.FaceTextures[i10];
            if (face10 != null) {
                if (!(face10.getGlow(this.DefaultTexture) == this.DefaultTexture.getGlow())) {
                    WriteFaceBitfield(allocate, 1L << i10);
                    INSTANCE.putGlow(allocate, face10.getGlow(this.DefaultTexture));
                }
            }
        }
        WriteFaceBitfield(allocate, 0);
        // BUILD 7.1: TE field 11 (legacy material IDs), the
        // last field, written exactly like the others; the
        // parser above reads it back with or without the
        // terminating zero bitfield (the wire form has none).
        // Written only when some face actually carries an ID,
        // so a material-less TE serialises byte-identically
        // to builds <= 7.0.
        boolean anyMaterialID = this.DefaultTexture.getMaterialIDValue() != null
                && !Intrinsics.areEqual(this.DefaultTexture.getMaterialIDValue(), UUIDPool.ZeroUUID);
        if (!anyMaterialID) {
            int length11 = this.FaceTextures.length;
            for (int i11 = 0; i11 < length11; i11++) {
                SLTextureEntryFace face11 = this.FaceTextures[i11];
                if (face11 != null) {
                    UUID mid = face11.getMaterialID(this.DefaultTexture);
                    if (mid != null && !Intrinsics.areEqual(mid, UUIDPool.ZeroUUID)) {
                        anyMaterialID = true;
                        break;
                    }
                }
            }
        }
        if (anyMaterialID) {
            INSTANCE.putUUID(allocate, this.DefaultTexture.getMaterialIDValue());
            int length11 = this.FaceTextures.length;
            for (int i11 = 0; i11 < length11; i11++) {
                SLTextureEntryFace face11 = this.FaceTextures[i11];
                if (face11 != null && !Intrinsics.areEqual(face11.getMaterialID(this.DefaultTexture), this.DefaultTexture.getMaterialIDValue())) {
                    WriteFaceBitfield(allocate, 1L << i11);
                    INSTANCE.putUUID(allocate, face11.getMaterialID(this.DefaultTexture));
                }
            }
            WriteFaceBitfield(allocate, 0);
        }
        byte[] bArr = new byte[allocate.position()];
        allocate.position(0);
        allocate.get(bArr);
        Debug.DumpBuffer("Baking: TEpacked: ", bArr);
        return bArr;
    }

    /* JADX INFO: compiled from: SLTextureEntry.kt */
    @Metadata(d1 = {"\u0000T\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0015\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0006\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J/\u0010\f\u001a\u0004\u0018\u00010\r2\u000e\u0010\u000e\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\r0\u00062\u0006\u0010\u000f\u001a\u00020\u00042\u0006\u0010\u0010\u001a\u00020\u0011H\u0002¢\u0006\u0002\u0010\u0012J%\u0010\u0013\u001a\u00020\u000b2\u0006\u0010\u0014\u001a\u00020\u00072\u000e\u0010\u0015\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00070\u0006H\u0007¢\u0006\u0002\u0010\u0016J\u0018\u0010\u0013\u001a\u00020\u000b2\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u000f\u001a\u00020\u0004H\u0007J\u0010\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u0017\u001a\u00020\u0018H\u0002J\u0010\u0010\u001b\u001a\u00020\u001a2\u0006\u0010\u0017\u001a\u00020\u0018H\u0002J\u0010\u0010\u001c\u001a\u00020\u001a2\u0006\u0010\u0017\u001a\u00020\u0018H\u0002J\u0010\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u0017\u001a\u00020\u0018H\u0002J\u0018\u0010\u001f\u001a\u00020 2\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010!\u001a\u00020\u001aH\u0002J\u0018\u0010\"\u001a\u00020 2\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010!\u001a\u00020\u001aH\u0002J\u0018\u0010#\u001a\u00020 2\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010!\u001a\u00020\u001aH\u0002J\u001a\u0010$\u001a\u00020 2\u0006\u0010\u0017\u001a\u00020\u00182\b\u0010%\u001a\u0004\u0018\u00010\u001eH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u0018\u0010\u0005\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00070\u0006X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\bR\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006&"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntry$Companion;", "", "()V", "MAX_FACES", "", "emptyFaces", "", "Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntryFace;", "[Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntryFace;", "pool", "Lcom/lumiyaviewer/lumiya/utils/InternPool;", "Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntry;", "CreateFace", "Lcom/lumiyaviewer/lumiya/slproto/textures/MutableSLTextureEntryFace;", "faces", "i", "faceMaskAcc", "", "([Lcom/lumiyaviewer/lumiya/slproto/textures/MutableSLTextureEntryFace;I[I)Lcom/lumiyaviewer/lumiya/slproto/textures/MutableSLTextureEntryFace;", "create", "defaultTexture", "faceTextures", "(Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntryFace;[Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntryFace;)Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntry;", "byteBuffer", "Ljava/nio/ByteBuffer;", "getGlow", "", "getOffset", "getRotation", "getUUID", "Ljava/util/UUID;", "putGlow", "", "f", "putOffset", "putRotation", "putUUID", "uuid", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final MutableSLTextureEntryFace CreateFace(MutableSLTextureEntryFace[] faces, int i, long[] faceMaskAcc) {
            if (i >= MAX_FACES) {
                return null;
            }
            if (faces[i] != null) {
                return faces[i];
            }
            faceMaskAcc[0] = faceMaskAcc[0] | (1L << i);
            faces[i] = new MutableSLTextureEntryFace(0);
            return faces[i];
        }

        @JvmStatic
        public final SLTextureEntry create(SLTextureEntryFace defaultTexture, SLTextureEntryFace[] faceTextures) {
            Intrinsics.checkNotNullParameter(defaultTexture, "defaultTexture");
            Intrinsics.checkNotNullParameter(faceTextures, "faceTextures");
            return (SLTextureEntry) SLTextureEntry.pool.intern(new SLTextureEntry(defaultTexture, faceTextures, (DefaultConstructorMarker) null));
        }

        @JvmStatic
        public final SLTextureEntry create(ByteBuffer byteBuffer, int i) {
            Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
            /* BUILD 9.113 (P1): the constructor clamps the
             * limit to the TE bound and restores it before
             * return; restore here too so a parse throw
             * cannot leave the compressed caller's buffer
             * clamped for its extra-params rewind. */
            int originalLimit = byteBuffer.limit();
            try {
                return (SLTextureEntry) SLTextureEntry.pool.intern(new SLTextureEntry(byteBuffer, i, (DefaultConstructorMarker) null));
            } finally {
                byteBuffer.limit(originalLimit);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final float getGlow(ByteBuffer byteBuffer) {
            /* BUILD 9.71: unsigned wire byte; signed read made
         * glow > 0.5 negative (0xFF -> -1/255). */
        return (byteBuffer.get() & 0xFF) / 255.0f;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final float getOffset(ByteBuffer byteBuffer) {
            return byteBuffer.getShort() / 32767.0f;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final float getRotation(ByteBuffer byteBuffer) {
            return (byteBuffer.getShort() / 32767.0f) * 3.1415927f * 2.0f;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final UUID getUUID(ByteBuffer byteBuffer) {
            byteBuffer.order(ByteOrder.BIG_ENDIAN);
            UUID uuid = new UUID(byteBuffer.getLong(), byteBuffer.getLong());
            byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
            return uuid;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final void putGlow(ByteBuffer byteBuffer, float f) {
            byteBuffer.put((byte) (255.0f * f));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final void putOffset(ByteBuffer byteBuffer, float f) {
            byteBuffer.putShort((short) (32767.0f * f));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final void putRotation(ByteBuffer byteBuffer, float f) {
            byteBuffer.putShort((short) ((f / 6.2831855f) * 32767.0f));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final void putUUID(ByteBuffer byteBuffer, UUID uuid) {
            long j;
            long j2 = 0;
            byteBuffer.order(ByteOrder.BIG_ENDIAN);
            if (uuid != null) {
                j = uuid.getMostSignificantBits();
                j2 = uuid.getLeastSignificantBits();
            } else {
                j = 0;
            }
            byteBuffer.putLong(j);
            byteBuffer.putLong(j2);
            byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
        }
    }
}
