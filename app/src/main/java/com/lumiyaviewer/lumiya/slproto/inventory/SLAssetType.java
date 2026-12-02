package com.lumiyaviewer.lumiya.slproto.inventory;

import androidx.core.os.EnvironmentCompat;
import com.lumiyaviewer.lumiya.phoenix.R;
import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: SLAssetType.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b*\b\u0086\u0081\u0002\u0018\u0000 02\b\u0012\u0004\u0012\u00020\u00000\u0001:\u00010B?\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0003\u0012\u0006\u0010\t\u001a\u00020\u0003\u0012\u0006\u0010\n\u001a\u00020\u0003\u0012\u0006\u0010\u000b\u001a\u00020\u0003¢\u0006\u0002\u0010\fJ\u0006\u0010\u0017\u001a\u00020\u0007R\u0011\u0010\u000b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\t\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000eR\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u000eR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u000eR\u0011\u0010\n\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u000ej\u0002\b\u0018j\u0002\b\u0019j\u0002\b\u001aj\u0002\b\u001bj\u0002\b\u001cj\u0002\b\u001dj\u0002\b\u001ej\u0002\b\u001fj\u0002\b j\u0002\b!j\u0002\b\"j\u0002\b#j\u0002\b$j\u0002\b%j\u0002\b&j\u0002\b'j\u0002\b(j\u0002\b)j\u0002\b*j\u0002\b+j\u0002\b,j\u0002\b-j\u0002\b.j\u0002\b/¨\u00061"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAssetType;", "", "typeCode", "", "stringCode", "", "invType", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryType;", "specialFolderType", "drawableResource", "typeDescription", "actionDescription", "(Ljava/lang/String;IILjava/lang/String;Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryType;IIII)V", "getActionDescription", "()I", "getDrawableResource", "getInvType", "()Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryType;", "getSpecialFolderType", "getStringCode", "()Ljava/lang/String;", "getTypeCode", "getTypeDescription", "getInventoryType", "AT_TEXTURE", "AT_SOUND", "AT_CALLINGCARD", "AT_LANDMARK", "AT_SCRIPT", "AT_CLOTHING", "AT_OBJECT", "AT_NOTECARD", "AT_CATEGORY", "AT_LSL_TEXT", "AT_LSL_BYTECODE", "AT_TEXTURE_TGA", "AT_BODYPART", "AT_SOUND_WAV", "AT_IMAGE_TGA", "AT_IMAGE_JPEG", "AT_ANIMATION", "AT_GESTURE", "AT_SIMSTATE", "AT_LINK", "AT_LINK_FOLDER", "AT_MESH", "AT_WIDGET", "AT_UNKNOWN", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum SLAssetType {
    AT_TEXTURE(0, "texture", SLInventoryType.IT_TEXTURE, 0, R.drawable.inv_image, R.string.asset_type_texture, R.string.asset_action_view),
    AT_SOUND(1, "sound", SLInventoryType.IT_SOUND, 1, R.drawable.inv_sound, R.string.asset_type_sound, -1),
    AT_CALLINGCARD(2, "callcard", SLInventoryType.IT_CALLINGCARD, 2, R.drawable.inv_vcard, R.string.asset_type_calling_card, -1),
    AT_LANDMARK(3, "landmark", SLInventoryType.IT_LANDMARK, 3, R.drawable.inv_landmark, R.string.asset_type_landmark, R.string.asset_action_teleport),
    AT_SCRIPT(4, "script", SLInventoryType.IT_LSL, 10, R.drawable.inv_script, R.string.asset_type_script, R.string.asset_action_edit),
    AT_CLOTHING(5, "clothing", SLInventoryType.IT_WEARABLE, 5, R.drawable.inv_clothes, R.string.asset_type_clothing, -1),
    AT_OBJECT(6, "object", SLInventoryType.IT_OBJECT, 6, R.drawable.inv_object, R.string.asset_type_object, R.string.asset_action_rez),
    AT_NOTECARD(7, "notecard", SLInventoryType.IT_NOTECARD, 7, R.drawable.inv_notecard, R.string.asset_type_notecard, R.string.asset_action_edit),
    AT_CATEGORY(8, "category", SLInventoryType.IT_CATEGORY, -1, R.drawable.inv_folder, R.string.asset_type_folder, -1),
    AT_LSL_TEXT(10, "lsltext", SLInventoryType.IT_LSL, 10, R.drawable.inv_script, R.string.asset_type_lsl, R.string.asset_action_edit),
    AT_LSL_BYTECODE(11, "lslbyte", SLInventoryType.IT_LSL, 10, R.drawable.inv_script, R.string.asset_type_lsl_bytecode, -1),
    AT_TEXTURE_TGA(12, "txtr_tga", SLInventoryType.IT_TEXTURE, 0, R.drawable.inv_image, R.string.asset_type_texture_tga, -1),
    AT_BODYPART(13, "bodypart", SLInventoryType.IT_WEARABLE, 13, R.drawable.inv_human, R.string.asset_type_bodypart, -1),
    AT_SOUND_WAV(17, "snd_wav", SLInventoryType.IT_SOUND, 1, R.drawable.inv_sound, R.string.asset_type_sound, -1),
    AT_IMAGE_TGA(18, "img_tga", SLInventoryType.IT_TEXTURE, 0, R.drawable.inv_image, R.string.asset_type_texture_tga, -1),
    AT_IMAGE_JPEG(19, "jpeg", SLInventoryType.IT_TEXTURE, 0, R.drawable.inv_image, R.string.asset_type_texture, -1),
    AT_ANIMATION(20, "animatn", SLInventoryType.IT_ANIMATION, 20, R.drawable.inv_animation, R.string.asset_type_animation, -1),
    AT_GESTURE(21, "gesture", SLInventoryType.IT_GESTURE, 21, R.drawable.inv_smile, R.string.asset_type_gesture, -1),
    AT_SIMSTATE(22, "simstate", SLInventoryType.IT_UNKNOWN, 6, R.drawable.inv_script, R.string.asset_type_sim_state, -1),
    AT_LINK(24, "link", SLInventoryType.IT_UNKNOWN, 6, R.drawable.inv_link, R.string.asset_type_link, -1),
    AT_LINK_FOLDER(25, "link_f", SLInventoryType.IT_UNKNOWN, 6, R.drawable.inv_link, R.string.asset_type_link, -1),
    AT_MESH(49, "mesh", SLInventoryType.IT_MESH, 6, R.drawable.inv_object, R.string.asset_type_object, -1),
    AT_WIDGET(40, "widget", SLInventoryType.IT_WIDGET, 6, R.drawable.inv_object, R.string.asset_type_object, -1),
    AT_UNKNOWN(-1, EnvironmentCompat.MEDIA_UNKNOWN, SLInventoryType.IT_UNKNOWN, -1, -1, -1, -1);

    private static final Map<String, SLAssetType> tagMap;
    private final int actionDescription;
    private final int drawableResource;
    private final SLInventoryType invType;
    private final int specialFolderType;
    private final String stringCode;
    private final int typeCode;
    private final int typeDescription;
    private static final /* synthetic */ SLAssetType[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final SLAssetType getByString(String str) {
        return INSTANCE.getByString(str);
    }

    @JvmStatic
    public static final SLAssetType getByType(int i) {
        return INSTANCE.getByType(i);
    }

    public static EnumEntries<SLAssetType> getEntries() {
        return $ENTRIES;
    }

    @JvmStatic
    public static final SLAssetType[] valuesCustom() {
        return INSTANCE.valuesCustom();
    }

    SLAssetType(int typeCode, String stringCode, SLInventoryType invType, int specialFolderType, int drawableResource, int typeDescription, int actionDescription) {
        this.typeCode = typeCode;
        this.stringCode = stringCode;
        this.invType = invType;
        this.specialFolderType = specialFolderType;
        this.drawableResource = drawableResource;
        this.typeDescription = typeDescription;
        this.actionDescription = actionDescription;
    }

    public final int getTypeCode() {
        return this.typeCode;
    }

    public final String getStringCode() {
        return this.stringCode;
    }

    public final SLInventoryType getInvType() {
        return this.invType;
    }

    public final int getSpecialFolderType() {
        return this.specialFolderType;
    }

    public final int getDrawableResource() {
        return this.drawableResource;
    }

    public final int getTypeDescription() {
        return this.typeDescription;
    }

    public final int getActionDescription() {
        return this.actionDescription;
    }

    static {
        SLAssetType[] sLAssetTypeArrValues = values();
        int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(sLAssetTypeArrValues.length), 16);
        Map destination$iv$iv = new LinkedHashMap(capacity$iv);
        for (SLAssetType sLAssetType : sLAssetTypeArrValues) {
            destination$iv$iv.put(sLAssetType.stringCode, sLAssetType);
        }
        tagMap = destination$iv$iv;
    }

    /* JADX INFO: compiled from: SLAssetType.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0011\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0007\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\u0005H\u0007J\u0010\u0010\t\u001a\u00020\u00062\u0006\u0010\n\u001a\u00020\u000bH\u0007J\u0013\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00060\rH\u0007¢\u0006\u0002\u0010\u000eR\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAssetType$Companion;", "", "()V", "tagMap", "", "", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAssetType;", "getByString", "str", "getByType", "i", "", "valuesCustom", "", "()[Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAssetType;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SLAssetType getByString(String str) {
            Intrinsics.checkNotNullParameter(str, "str");
            SLAssetType sLAssetType = (SLAssetType) SLAssetType.tagMap.get(str);
            return sLAssetType == null ? SLAssetType.AT_UNKNOWN : sLAssetType;
        }

        @JvmStatic
        public final SLAssetType getByType(int i) {
            for (SLAssetType assetType : SLAssetType.values()) {
                if (assetType.getTypeCode() == i) {
                    return assetType;
                }
            }
            return SLAssetType.AT_UNKNOWN;
        }

        @JvmStatic
        public final SLAssetType[] valuesCustom() {
            return SLAssetType.values();
        }
    }

    public final SLInventoryType getInventoryType() {
        return this.invType;
    }
}
