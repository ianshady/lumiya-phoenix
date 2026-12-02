package com.lumiyaviewer.lumiya.slproto;

import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.template.BlockRepeatType;
import com.lumiyaviewer.lumiya.slproto.template.FieldType;
import com.lumiyaviewer.lumiya.slproto.template.MessageTemplateSchema;
import com.lumiyaviewer.lumiya.slproto.template.TemplateBlockSchema;
import com.lumiyaviewer.lumiya.slproto.template.TemplateFieldSchema;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3d;
import com.lumiyaviewer.lumiya.slproto.types.LLVector4;
import java.net.Inet4Address;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.UShort;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DynamicSLMessage.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000T\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0010\u000e\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0002\u0010 \n\u0002\b\n\b\u0016\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u0016J\u0010\u0010\u0014\u001a\u00020\u00112\u0006\u0010\u0015\u001a\u00020\u0016H\u0016J\u0010\u0010\u0017\u001a\u00020\u00112\u0006\u0010\u0015\u001a\u00020\u0016H\u0016J\u001a\u0010\u0018\u001a\u00020\u000f2\u0006\u0010\u0019\u001a\u00020\u001a2\b\u0010\u001b\u001a\u0004\u0018\u00010\u001cH\u0002J\u0014\u0010\n\u001a\b\u0012\u0004\u0012\u00020\t0\u001d2\u0006\u0010\u001e\u001a\u00020\u0007J\u0010\u0010\u001f\u001a\u0004\u0018\u00010\t2\u0006\u0010\u001e\u001a\u00020\u0007J\"\u0010 \u001a\u0004\u0018\u00010\u001c2\u0006\u0010\u001e\u001a\u00020\u00072\u0006\u0010!\u001a\u00020\u00072\b\b\u0002\u0010\"\u001a\u00020\u000fJ\"\u0010#\u001a\u00020\u00112\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0019\u001a\u00020\u001a2\b\u0010\u001b\u001a\u0004\u0018\u00010\u001cH\u0002J*\u0010$\u001a\u00020\u00112\u0006\u0010\u001e\u001a\u00020\u00072\u0006\u0010!\u001a\u00020\u00072\b\u0010%\u001a\u0004\u0018\u00010\u001c2\b\b\u0002\u0010\"\u001a\u00020\u000fJ\u001a\u0010&\u001a\u0004\u0018\u00010\u001c2\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0019\u001a\u00020\u001aH\u0002R#\u0010\u0005\u001a\u0014\u0012\u0004\u0012\u00020\u0007\u0012\n\u0012\b\u0012\u0004\u0012\u00020\t0\b0\u0006¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\r¨\u0006'"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/DynamicSLMessage;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "schema", "Lcom/lumiyaviewer/lumiya/slproto/template/MessageTemplateSchema;", "(Lcom/lumiyaviewer/lumiya/slproto/template/MessageTemplateSchema;)V", "blocks", "", "", "", "Lcom/lumiyaviewer/lumiya/slproto/DynamicBlock;", "getBlocks", "()Ljava/util/Map;", "getSchema", "()Lcom/lumiyaviewer/lumiya/slproto/template/MessageTemplateSchema;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "calculateFieldSize", "fieldSchema", "Lcom/lumiyaviewer/lumiya/slproto/template/TemplateFieldSchema;", VrSettingsProviderContract.SETTING_VALUE_KEY, "", "", "blockName", "getSingleBlock", "getValue", "fieldName", "blockIndex", "packField", "setValue", "fieldValue", "unpackField", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class DynamicSLMessage extends SLMessage {
    private final Map<String, List<DynamicBlock>> blocks;
    private final MessageTemplateSchema schema;

    /* JADX INFO: compiled from: DynamicSLMessage.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;
        public static final /* synthetic */ int[] $EnumSwitchMapping$1;

        static {
            int[] iArr = new int[BlockRepeatType.values().length];
            try {
                iArr[BlockRepeatType.SINGLE.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[BlockRepeatType.MULTIPLE.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[BlockRepeatType.VARIABLE.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            $EnumSwitchMapping$0 = iArr;
            int[] iArr2 = new int[FieldType.values().length];
            try {
                iArr2[FieldType.U8.ordinal()] = 1;
            } catch (NoSuchFieldError e4) {
            }
            try {
                iArr2[FieldType.S8.ordinal()] = 2;
            } catch (NoSuchFieldError e5) {
            }
            try {
                iArr2[FieldType.BOOL.ordinal()] = 3;
            } catch (NoSuchFieldError e6) {
            }
            try {
                iArr2[FieldType.U16.ordinal()] = 4;
            } catch (NoSuchFieldError e7) {
            }
            try {
                iArr2[FieldType.S16.ordinal()] = 5;
            } catch (NoSuchFieldError e8) {
            }
            try {
                iArr2[FieldType.IPPORT.ordinal()] = 6;
            } catch (NoSuchFieldError e9) {
            }
            try {
                iArr2[FieldType.U32.ordinal()] = 7;
            } catch (NoSuchFieldError e10) {
            }
            try {
                iArr2[FieldType.S32.ordinal()] = 8;
            } catch (NoSuchFieldError e11) {
            }
            try {
                iArr2[FieldType.U64.ordinal()] = 9;
            } catch (NoSuchFieldError e12) {
            }
            try {
                iArr2[FieldType.S64.ordinal()] = 10;
            } catch (NoSuchFieldError e13) {
            }
            try {
                iArr2[FieldType.F32.ordinal()] = 11;
            } catch (NoSuchFieldError e14) {
            }
            try {
                iArr2[FieldType.F64.ordinal()] = 12;
            } catch (NoSuchFieldError e15) {
            }
            try {
                iArr2[FieldType.LLUUID.ordinal()] = 13;
            } catch (NoSuchFieldError e16) {
            }
            try {
                iArr2[FieldType.LLVECTOR3.ordinal()] = 14;
            } catch (NoSuchFieldError e17) {
            }
            try {
                iArr2[FieldType.LLQUATERNION.ordinal()] = 15;
            } catch (NoSuchFieldError e18) {
            }
            try {
                iArr2[FieldType.LLVECTOR3D.ordinal()] = 16;
            } catch (NoSuchFieldError e19) {
            }
            try {
                iArr2[FieldType.LLVECTOR4.ordinal()] = 17;
            } catch (NoSuchFieldError e20) {
            }
            try {
                iArr2[FieldType.IPADDR.ordinal()] = 18;
            } catch (NoSuchFieldError e21) {
            }
            try {
                iArr2[FieldType.VARIABLE.ordinal()] = 19;
            } catch (NoSuchFieldError e22) {
            }
            try {
                iArr2[FieldType.FIXED.ordinal()] = 20;
            } catch (NoSuchFieldError e23) {
            }
            $EnumSwitchMapping$1 = iArr2;
        }
    }

    public DynamicSLMessage(MessageTemplateSchema schema) {
        Intrinsics.checkNotNullParameter(schema, "schema");
        this.schema = schema;
        this.blocks = new LinkedHashMap();
        setZeroCoded(this.schema.isZeroCoded());
    }

    public final MessageTemplateSchema getSchema() {
        return this.schema;
    }

    public final Map<String, List<DynamicBlock>> getBlocks() {
        return this.blocks;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        int size = 0;
        for (TemplateBlockSchema blockSchema : this.schema.getBlocks()) {
            List<DynamicBlock> list = this.blocks.get(blockSchema.getName());
            if (list != null) {
                if (blockSchema.getRepeatType() == BlockRepeatType.VARIABLE) {
                    size++;
                }
                for (DynamicBlock block : list) {
                    for (TemplateFieldSchema fieldSchema : blockSchema.getFields()) {
                        Object value = block.getFields().get(fieldSchema.getName());
                        size += calculateFieldSize(fieldSchema, value);
                    }
                }
            }
        }
        return size;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.DefaultMessageHandler(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        for (TemplateBlockSchema blockSchema : this.schema.getBlocks()) {
            List<DynamicBlock> listEmptyList = this.blocks.get(blockSchema.getName());
            if (listEmptyList == null) {
                listEmptyList = CollectionsKt.emptyList();
            }
            if (blockSchema.getRepeatType() == BlockRepeatType.VARIABLE) {
                packByte(byteBuffer, (byte) listEmptyList.size());
            }
            for (DynamicBlock block : listEmptyList) {
                for (TemplateFieldSchema fieldSchema : blockSchema.getFields()) {
                    Object value = block.getFields().get(fieldSchema.getName());
                    packField(byteBuffer, fieldSchema, value);
                }
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        int count;
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.blocks.clear();
        for (TemplateBlockSchema blockSchema : this.schema.getBlocks()) {
            switch (WhenMappings.$EnumSwitchMapping$0[blockSchema.getRepeatType().ordinal()]) {
                case 1:
                    count = 1;
                    break;
                case 2:
                    count = blockSchema.getCount();
                    break;
                case 3:
                    count = unpackByte(byteBuffer) & 255;
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
            List list = new ArrayList();
            for (int i = 0; i < count; i++) {
                DynamicBlock block = new DynamicBlock(blockSchema.getName(), null, 2, null);
                for (TemplateFieldSchema fieldSchema : blockSchema.getFields()) {
                    Object fieldValue = unpackField(byteBuffer, fieldSchema);
                    block.getFields().put(fieldSchema.getName(), fieldValue);
                }
                list.add(block);
            }
            this.blocks.put(blockSchema.getName(), list);
        }
    }

    public final List<DynamicBlock> getBlocks(String blockName) {
        Intrinsics.checkNotNullParameter(blockName, "blockName");
        List<DynamicBlock> list = this.blocks.get(blockName);
        return list == null ? CollectionsKt.emptyList() : list;
    }

    public final DynamicBlock getSingleBlock(String blockName) {
        Intrinsics.checkNotNullParameter(blockName, "blockName");
        List<DynamicBlock> list = this.blocks.get(blockName);
        if (list != null) {
            return (DynamicBlock) CollectionsKt.firstOrNull((List) list);
        }
        return null;
    }

    public static /* synthetic */ Object getValue$default(DynamicSLMessage dynamicSLMessage, String str, String str2, int i, int i2, Object obj) {
        if (obj != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: getValue");
        }
        if ((i2 & 4) != 0) {
            i = 0;
        }
        return dynamicSLMessage.getValue(str, str2, i);
    }

    public final Object getValue(String blockName, String fieldName, int blockIndex) {
        DynamicBlock dynamicBlock;
        Map<String, Object> fields;
        Intrinsics.checkNotNullParameter(blockName, "blockName");
        Intrinsics.checkNotNullParameter(fieldName, "fieldName");
        List<DynamicBlock> list = this.blocks.get(blockName);
        if (list == null || (dynamicBlock = (DynamicBlock) CollectionsKt.getOrNull(list, blockIndex)) == null || (fields = dynamicBlock.getFields()) == null) {
            return null;
        }
        return fields.get(fieldName);
    }

    public static /* synthetic */ void setValue$default(DynamicSLMessage dynamicSLMessage, String str, String str2, Object obj, int i, int i2, Object obj2) {
        if (obj2 != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: setValue");
        }
        if ((i2 & 8) != 0) {
            i = 0;
        }
        dynamicSLMessage.setValue(str, str2, obj, i);
    }

    public final void setValue(String blockName, String fieldName, Object fieldValue, int blockIndex) {
        List<DynamicBlock> arrayList;
        Intrinsics.checkNotNullParameter(blockName, "blockName");
        Intrinsics.checkNotNullParameter(fieldName, "fieldName");
        Map<String, List<DynamicBlock>> map = this.blocks;
        List<DynamicBlock> list = map.get(blockName);
        if (list == null) {
            arrayList = new ArrayList();
            map.put(blockName, arrayList);
        } else {
            arrayList = list;
        }
        List<DynamicBlock> list2 = arrayList;
        while (list2.size() <= blockIndex) {
            list2.add(new DynamicBlock(blockName, null, 2, null));
        }
        list2.get(blockIndex).getFields().put(fieldName, fieldValue);
    }

    private final Object unpackField(ByteBuffer byteBuffer, TemplateFieldSchema fieldSchema) {
        switch (WhenMappings.$EnumSwitchMapping$1[fieldSchema.getType().ordinal()]) {
            case 1:
                return Integer.valueOf(unpackByte(byteBuffer) & 255);
            case 2:
                return Byte.valueOf(unpackByte(byteBuffer));
            case 3:
                return Boolean.valueOf(unpackBoolean(byteBuffer));
            case 4:
                return Integer.valueOf(unpackShort(byteBuffer) & 0xFFFF);
            case 5:
            case 6:
                return Short.valueOf(unpackShort(byteBuffer));
            case 7:
            case 8:
                return Integer.valueOf(unpackInt(byteBuffer));
            case 9:
            case 10:
                return Long.valueOf(unpackLong(byteBuffer));
            case 11:
                return Float.valueOf(unpackFloat(byteBuffer));
            case 12:
                return Double.valueOf(unpackDouble(byteBuffer));
            case 13:
                return unpackUUID(byteBuffer);
            case 14:
                return unpackLLVector3(byteBuffer);
            case 15:
                return unpackLLQuaternion(byteBuffer);
            case 16:
                return unpackLLVector3d(byteBuffer);
            case 17:
                return unpackLLVector4(byteBuffer);
            case 18:
                return unpackIPAddress(byteBuffer);
            case 19:
                return unpackVariable(byteBuffer, fieldSchema.getSize());
            case 20:
                return unpackFixed(byteBuffer, fieldSchema.getSize());
            default:
                throw new NoWhenBranchMatchedException();
        }
    }

    private final void packField(ByteBuffer byteBuffer, TemplateFieldSchema fieldSchema, Object value) {
        switch (WhenMappings.$EnumSwitchMapping$1[fieldSchema.getType().ordinal()]) {
            case 1:
                Number number = value instanceof Number ? (Number) value : null;
                packByte(byteBuffer, (byte) (number != null ? number.intValue() : 0));
                break;
            case 2:
                Number number2 = value instanceof Number ? (Number) value : null;
                packByte(byteBuffer, number2 != null ? number2.byteValue() : (byte) 0);
                break;
            case 3:
                Boolean bool = value instanceof Boolean ? (Boolean) value : null;
                packBoolean(byteBuffer, bool != null ? bool.booleanValue() : false);
                break;
            case 4:
            case 5:
            case 6:
                Number number3 = value instanceof Number ? (Number) value : null;
                packShort(byteBuffer, number3 != null ? number3.shortValue() : (short) 0);
                break;
            case 7:
            case 8:
                Number number4 = value instanceof Number ? (Number) value : null;
                packInt(byteBuffer, number4 != null ? number4.intValue() : 0);
                break;
            case 9:
            case 10:
                Number number5 = value instanceof Number ? (Number) value : null;
                packLong(byteBuffer, number5 != null ? number5.longValue() : 0L);
                break;
            case 11:
                Number number6 = value instanceof Number ? (Number) value : null;
                packFloat(byteBuffer, number6 != null ? number6.floatValue() : 0.0f);
                break;
            case 12:
                Number number7 = value instanceof Number ? (Number) value : null;
                packDouble(byteBuffer, number7 != null ? number7.doubleValue() : 0.0d);
                break;
            case 13:
                packUUID(byteBuffer, value instanceof UUID ? (UUID) value : null);
                break;
            case 14:
                packLLVector3(byteBuffer, value instanceof LLVector3 ? (LLVector3) value : null);
                break;
            case 15:
                packLLQuaternion(byteBuffer, value instanceof LLQuaternion ? (LLQuaternion) value : null);
                break;
            case 16:
                packLLVector3d(byteBuffer, value instanceof LLVector3d ? (LLVector3d) value : null);
                break;
            case 17:
                packLLVector4(byteBuffer, value instanceof LLVector4 ? (LLVector4) value : null);
                break;
            case 18:
                packIPAddress(byteBuffer, value instanceof Inet4Address ? (Inet4Address) value : null);
                break;
            case 19:
                byte[] bArr = value instanceof byte[] ? (byte[]) value : null;
                if (bArr == null) {
                    bArr = new byte[0];
                }
                packVariable(byteBuffer, bArr, fieldSchema.getSize());
                break;
            case 20:
                byte[] bArr2 = value instanceof byte[] ? (byte[]) value : null;
                if (bArr2 == null) {
                    bArr2 = new byte[fieldSchema.getSize()];
                }
                packFixed(byteBuffer, bArr2, fieldSchema.getSize());
                break;
        }
    }

    private final int calculateFieldSize(TemplateFieldSchema fieldSchema, Object value) {
        switch (WhenMappings.$EnumSwitchMapping$1[fieldSchema.getType().ordinal()]) {
            case 1:
            case 2:
            case 3:
                return 1;
            case 4:
            case 5:
            case 6:
                return 2;
            case 7:
            case 8:
            case 11:
            case 18:
                return 4;
            case 9:
            case 10:
            case 12:
                return 8;
            case 13:
            case 17:
                return 16;
            case 14:
            case 15:
                return 12;
            case 16:
                return 24;
            case 19:
                int size = fieldSchema.getSize();
                byte[] bArr = value instanceof byte[] ? (byte[]) value : null;
                return size + (bArr != null ? bArr.length : 0);
            case 20:
                return fieldSchema.getSize();
            default:
                throw new NoWhenBranchMatchedException();
        }
    }
}
