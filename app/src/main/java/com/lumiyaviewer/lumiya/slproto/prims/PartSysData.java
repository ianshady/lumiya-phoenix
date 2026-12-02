package com.lumiyaviewer.lumiya.slproto.prims;

import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PartSysData.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0002\b\n\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0005\u0018\u0000 \u001b2\u00020\u0001:\u0004\u001b\u001c\u001d\u001eB\u0005¢\u0006\u0002\u0010\u0002J\u0006\u0010\u0019\u001a\u00020\u001aR\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0010\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u00020\u00138\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0014\u001a\u00020\u00158\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0016\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0017\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0018\u001a\u00020\u00158\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PartSysData;", "", "()V", "angularVelocity", "", "burstPartCount", "", "burstRadius", "", "burstRate", "burstSpeedMax", "burstSpeedMin", "crc", "flags", "innerAngle", "maxAge", "outerAngle", "partAccel", "partData", "Lcom/lumiyaviewer/lumiya/slproto/prims/PartData;", "partImageID", "Ljava/util/UUID;", "pattern", "startAge", "targetUUID", "clampSourceParticleRate", "", "Companion", "ParseOutcome", "Reader", "TruncatedException", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PartSysData {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final UUID NULL_UUID = new UUID(0, 0);
    public static final int PATTERN_ANGLE = 4;
    public static final int PATTERN_ANGLE_CONE = 8;
    public static final int PATTERN_ANGLE_CONE_EMPTY = 16;
    public static final int PATTERN_DROP = 1;
    public static final int PATTERN_EXPLODE = 2;
    public static final int PS_LEGACY_DATA_BLOCK_SIZE = 86;
    public static final int PS_LEGACY_PART_DATA_BLOCK_SIZE = 18;
    public static final int PS_MAX_DATA_BLOCK_SIZE = 98;
    public static final int PS_PART_DATA_BLEND_SIZE = 2;
    public static final int PS_PART_DATA_GLOW_SIZE = 2;
    public static final int PS_SYS_DATA_BLOCK_SIZE = 68;
    public static final int SRC_OBJ_REL = 1;
    public static final int SRC_USE_NEW_ANGLE = 2;
    public float burstRadius;
    public int crc;
    public int flags;
    public float innerAngle;
    public float maxAge;
    public float outerAngle;
    public int pattern;
    public float startAge;
    public float burstRate = 0.1f;
    public float burstSpeedMin = 1.0f;
    public float burstSpeedMax = 1.0f;
    public int burstPartCount = 1;
    public float[] angularVelocity = new float[3];
    public float[] partAccel = new float[3];
    public UUID partImageID = NULL_UUID;
    public UUID targetUUID = NULL_UUID;
    public final PartData partData = new PartData();

    /* JADX INFO: compiled from: PartSysData.kt */
    @Metadata(d1 = {"\u0000\u0010\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0002\u0018\u00002\u00060\u0001j\u0002`\u0002B\u0005¢\u0006\u0002\u0010\u0003¨\u0006\u0004"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PartSysData$TruncatedException;", "Ljava/lang/Exception;", "Lkotlin/Exception;", "()V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class TruncatedException extends Exception {
    }

    @JvmStatic
    public static final int blockCRC(byte[] bArr) {
        return INSTANCE.blockCRC(bArr);
    }

    @JvmStatic
    public static final ParseOutcome parse(byte[] bArr) {
        return INSTANCE.parse(bArr);
    }

    public final void clampSourceParticleRate() {
        float particleRate = this.burstPartCount / this.burstRate;
        if (particleRate > 256.0f) {
            this.burstPartCount = (int) Math.floor(this.burstPartCount * (256.0f / particleRate));
        }
    }

    /* JADX INFO: compiled from: PartSysData.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0019\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u0006R\u0012\u0010\u0002\u001a\u0004\u0018\u00010\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0004\u001a\u0004\u0018\u00010\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PartSysData$ParseOutcome;", "", "data", "Lcom/lumiyaviewer/lumiya/slproto/prims/PartSysData;", "rejectReason", "", "(Lcom/lumiyaviewer/lumiya/slproto/prims/PartSysData;Ljava/lang/String;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class ParseOutcome {
        public final PartSysData data;
        public final String rejectReason;

        public ParseOutcome(PartSysData data, String rejectReason) {
            this.data = data;
            this.rejectReason = rejectReason;
        }
    }

    /* JADX INFO: compiled from: PartSysData.kt */
    @Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u000b\u001a\u00020\fJ\u0006\u0010\r\u001a\u00020\u000eJ\u0006\u0010\u000f\u001a\u00020\u000eJ\u0006\u0010\u0010\u001a\u00020\u000eJ\u0010\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0006H\u0002J\u0006\u0010\u0014\u001a\u00020\u0006J\u0006\u0010\u0015\u001a\u00020\u0006J\u0006\u0010\u0016\u001a\u00020\u0006J\u0006\u0010\u0017\u001a\u00020\u0018R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0005\u001a\u00020\u0006X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0007\u0010\b\"\u0004\b\t\u0010\n¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PartSysData$Reader;", "", "bytes", "", "([B)V", "pos", "", "getPos", "()I", "setPos", "(I)V", "color4u", "", "fixed35", "", "fixed87Signed", "fixed88", "need", "", "count", "u16", "u32", "u8", "uuid", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class Reader {
        private final byte[] bytes;
        private int pos;

        public Reader(byte[] bytes) {
            Intrinsics.checkNotNullParameter(bytes, "bytes");
            this.bytes = bytes;
        }

        public final int getPos() {
            return this.pos;
        }

        public final void setPos(int i) {
            this.pos = i;
        }

        private final void need(int count) throws TruncatedException {
            if (this.pos + count > this.bytes.length) {
                throw new TruncatedException();
            }
        }

        public final int u8() throws TruncatedException {
            need(1);
            byte[] bArr = this.bytes;
            int i = this.pos;
            this.pos = i + 1;
            return bArr[i] & 255;
        }

        public final int u16() throws TruncatedException {
            need(2);
            int v = (this.bytes[this.pos] & 255) | ((this.bytes[this.pos + 1] & 255) << 8);
            this.pos += 2;
            return v;
        }

        public final int u32() throws TruncatedException {
            need(4);
            int v = 0;
            for (int i = 0; i < 4; i++) {
                v |= (this.bytes[this.pos + i] & 255) << (i * 8);
            }
            int i2 = this.pos;
            this.pos = i2 + 4;
            return v;
        }

        public final float fixed88() throws TruncatedException {
            return u16() / 256.0f;
        }

        public final float fixed35() throws TruncatedException {
            return u8() / 32.0f;
        }

        public final float fixed87Signed() throws TruncatedException {
            return (u16() / 128.0f) - 256.0f;
        }

        public final UUID uuid() throws TruncatedException {
            need(16);
            long msb = 0;
            long lsb = 0;
            for (int i = 0; i < 8; i++) {
                msb = (msb << 8) | (255 & ((long) this.bytes[this.pos + i]));
            }
            for (int i2 = 8; i2 < 16; i2++) {
                lsb = (lsb << 8) | (((long) this.bytes[this.pos + i2]) & 255);
            }
            int i3 = this.pos;
            this.pos = i3 + 16;
            return new UUID(msb, lsb);
        }

        public final float[] color4u() throws TruncatedException {
            need(4);
            float[] out = new float[4];
            for (int i = 0; i < 4; i++) {
                out[i] = (this.bytes[this.pos + i] & 255) / 255.0f;
            }
            int i2 = this.pos;
            this.pos = i2 + 4;
            return out;
        }
    }

    /* JADX INFO: compiled from: PartSysData.kt */
    @Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u000e\n\u0002\u0010\u0012\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0013\u001a\u00020\u00062\u0006\u0010\u0014\u001a\u00020\u0015H\u0007J\u0010\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0014\u001a\u00020\u0015H\u0007J\u001a\u0010\u0018\u001a\u0004\u0018\u00010\u00192\u0006\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001dH\u0002J\u0018\u0010\u001e\u001a\u00020\u001f2\u0006\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001dH\u0002J\u0018\u0010 \u001a\u00020\u001f2\u0006\u0010\u001a\u001a\u00020\u001b2\u0006\u0010!\u001a\u00020\"H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000¨\u0006#"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PartSysData$Companion;", "", "()V", "NULL_UUID", "Ljava/util/UUID;", "PATTERN_ANGLE", "", "PATTERN_ANGLE_CONE", "PATTERN_ANGLE_CONE_EMPTY", "PATTERN_DROP", "PATTERN_EXPLODE", "PS_LEGACY_DATA_BLOCK_SIZE", "PS_LEGACY_PART_DATA_BLOCK_SIZE", "PS_MAX_DATA_BLOCK_SIZE", "PS_PART_DATA_BLEND_SIZE", "PS_PART_DATA_GLOW_SIZE", "PS_SYS_DATA_BLOCK_SIZE", "SRC_OBJ_REL", "SRC_USE_NEW_ANGLE", "blockCRC", "block", "", "parse", "Lcom/lumiyaviewer/lumiya/slproto/prims/PartSysData$ParseOutcome;", "unpackPart", "", "reader", "Lcom/lumiyaviewer/lumiya/slproto/prims/PartSysData$Reader;", "part", "Lcom/lumiyaviewer/lumiya/slproto/prims/PartData;", "unpackPartLegacy", "", "unpackSystem", "data", "Lcom/lumiyaviewer/lumiya/slproto/prims/PartSysData;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final int blockCRC(byte[] block) {
            Intrinsics.checkNotNullParameter(block, "block");
            if ((block.length == 0) || block.length > 98) {
                return 0;
            }
            try {
                Reader reader = new Reader(block);
                if (block.length > 86) {
                    int sysSize = reader.u32();
                    if (sysSize > 68) {
                        return 0;
                    }
                }
                return reader.u32();
            } catch (TruncatedException e) {
                return 0;
            }
        }

        @JvmStatic
        public final ParseOutcome parse(byte[] block) {
            Intrinsics.checkNotNullParameter(block, "block");
            if (block.length == 0) {
                return new ParseOutcome(null, null);
            }
            if (block.length > 98) {
                return new ParseOutcome(null, "oversize");
            }
            try {
                if (block.length == 86) {
                    Reader reader = new Reader(block);
                    PartSysData data = new PartSysData();
                    unpackSystem(reader, data);
                    if (data.crc == 0) {
                        return new ParseOutcome(null, null);
                    }
                    unpackPartLegacy(reader, data.partData);
                    data.clampSourceParticleRate();
                    return new ParseOutcome(data, null);
                }
                Reader reader2 = new Reader(block);
                int sysSize = reader2.u32();
                if (sysSize != 68) {
                    return new ParseOutcome(null, "syssize");
                }
                PartSysData data2 = new PartSysData();
                unpackSystem(reader2, data2);
                if (data2.crc == 0) {
                    return new ParseOutcome(null, null);
                }
                String reject = unpackPart(reader2, data2.partData);
                if (reject != null) {
                    return new ParseOutcome(null, reject);
                }
                data2.clampSourceParticleRate();
                return new ParseOutcome(data2, null);
            } catch (TruncatedException e) {
                return new ParseOutcome(null, "truncated");
            }
        }

        private final void unpackSystem(Reader reader, PartSysData data) throws TruncatedException {
            data.crc = reader.u32();
            data.flags = reader.u32();
            data.pattern = reader.u8();
            data.maxAge = reader.fixed88();
            data.startAge = reader.fixed88();
            data.innerAngle = reader.fixed35();
            data.outerAngle = reader.fixed35();
            data.burstRate = Math.max(0.01f, reader.fixed88());
            data.burstRadius = reader.fixed88();
            data.burstSpeedMin = reader.fixed88();
            data.burstSpeedMax = reader.fixed88();
            data.burstPartCount = reader.u8();
            for (int i = 0; i < 3; i++) {
                data.angularVelocity[i] = reader.fixed87Signed();
            }
            for (int i2 = 0; i2 < 3; i2++) {
                data.partAccel[i2] = reader.fixed87Signed();
            }
            data.partImageID = reader.uuid();
            data.targetUUID = reader.uuid();
        }

        private final void unpackPartLegacy(Reader reader, PartData part) throws TruncatedException {
            part.flags = reader.u32();
            part.maxAge = Math.min(reader.fixed88(), 30.0f);
            part.startColor = reader.color4u();
            part.endColor = reader.color4u();
            part.startScale[0] = Math.min(reader.fixed35(), 4.0f);
            part.startScale[1] = Math.min(reader.fixed35(), 4.0f);
            part.endScale[0] = Math.min(reader.fixed35(), 4.0f);
            part.endScale[1] = Math.min(reader.fixed35(), 4.0f);
            part.startGlow = 0.0f;
            part.endGlow = 0.0f;
            part.blendFuncSource = 7;
            part.blendFuncDest = 9;
        }

        private final String unpackPart(Reader reader, PartData part) throws TruncatedException {
            int size = reader.u32();
            unpackPartLegacy(reader, part);
            int size2 = size - 18;
            if ((part.flags & 65536) != 0) {
                if (size2 < 2) {
                    return "leftover";
                }
                part.startGlow = reader.u8() / 255.0f;
                part.endGlow = reader.u8() / 255.0f;
                size2 -= 2;
            }
            if ((part.flags & 131072) != 0) {
                if (size2 < 2) {
                    return "leftover";
                }
                part.blendFuncSource = reader.u8();
                part.blendFuncDest = reader.u8();
                size2 -= 2;
            }
            if (size2 != 0) {
                return "leftover";
            }
            return null;
        }
    }
}
