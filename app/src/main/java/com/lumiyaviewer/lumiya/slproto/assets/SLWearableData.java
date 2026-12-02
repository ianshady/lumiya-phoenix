package com.lumiyaviewer.lumiya.slproto.assets;

import kotlin.text.KtTextDefaults;

import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.Debug;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLWearableData.kt */
/* JADX INFO: loaded from: classes15.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001:\u0003\f\r\u000eB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0010\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u000b0\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableData;", "", "bytes", "", "([B)V", "name", "", "params", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableData$WearableParam;", "textures", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableData$WearableTexture;", "WearableFormatException", "WearableParam", "WearableTexture", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLWearableData {
    public final String name;
    public final ImmutableList<WearableParam> params;
    public final ImmutableList<WearableTexture> textures;

    /* JADX WARN: Type inference failed for: r14v1 */
    /* JADX WARN: Type inference failed for: r14v11 */
    /* JADX WARN: Type inference failed for: r14v12 */
    /* JADX WARN: Type inference failed for: r14v2, types: [boolean] */
    /* JADX WARN: Type inference failed for: r14v3 */
    /* JADX WARN: Type inference failed for: r14v4 */
    /* JADX WARN: Type inference failed for: r14v5 */
    /* JADX WARN: Type inference failed for: r14v6 */
    public SLWearableData(byte[] bytes) throws WearableFormatException {
        Intrinsics.checkNotNullParameter(bytes, "bytes");
        try {
            List<String> lines = new Regex("\n+").split(StringsKt.trim((CharSequence) new String(bytes, "ISO-8859-1")).toString(), 0);
            if (lines.size() < 2) {
                throw new WearableFormatException();
            }
            if (!KtTextDefaults.startsWith$default(StringsKt.trim((CharSequence) lines.get(0)).toString(), "LLWearable", false, 2, (Object) null)) {
                throw new WearableFormatException();
            }
            try {
                String wearableName = lines.get(1);
                ImmutableList.Builder<WearableParam> paramBuilder = ImmutableList.<WearableParam>builder();
                ImmutableList.Builder<WearableTexture> textureBuilder = ImmutableList.<WearableTexture>builder();
                int i = 2;
                while (i < lines.size()) {
                    List<String> header = new Regex("\\s+").split(StringsKt.trim((CharSequence) lines.get(i)).toString(), 0);
                    if (header.size() < 1) {
                        i++;
                    } else if (StringsKt.equals(header.get(0), "permissions", true) || StringsKt.equals(header.get(0), "sale_info", true)) {
                        i++;
                        if (i >= lines.size()) {
                            throw new WearableFormatException();
                        }
                        if (!StringsKt.equals(StringsKt.trim((CharSequence) lines.get(i)).toString(), "{", true)) {
                            throw new WearableFormatException();
                        }
                        while (true) {
                            if (i >= lines.size()) {
                                throw new WearableFormatException();
                            }
                            if (StringsKt.equals(StringsKt.trim((CharSequence) lines.get(i)).toString(), "}", true)) {
                                i++;
                                break;
                            }
                            i++;
                        }
                    } else if (StringsKt.equals(header.get(0), "parameters", true)) {
                        int count = Integer.parseInt(header.get(1));
                        int j = i + 1;
                        for (int k = 0; k < count; k++) {
                            if (j >= lines.size()) {
                                throw new WearableFormatException();
                            }
                            try {
                                List<String> tokens = new Regex("\\s+").split(StringsKt.trim((CharSequence) lines.get(j)).toString(), 0);
                                if (tokens.size() < 2) {
                                    throw new WearableFormatException();
                                }
                                paramBuilder.add(new WearableParam(Integer.parseInt(tokens.get(0)), Float.parseFloat(tokens.get(1))));
                            } catch (WearableFormatException e) {
                                Debug.Warning(e);
                            } catch (NumberFormatException e) {
                                Debug.Warning(e);
                            }
                            j++;
                        }
                        i = j;
                    } else if (StringsKt.equals(header.get(0), "textures", true)) {
                        int count = Integer.parseInt(header.get(1));
                        int j = i + 1;
                        for (int k = 0; k < count; k++) {
                            if (j >= lines.size()) {
                                throw new WearableFormatException();
                            }
                            try {
                                List<String> tokens = new Regex("\\s+").split(StringsKt.trim((CharSequence) lines.get(j)).toString(), 0);
                                if (tokens.size() < 2) {
                                    throw new WearableFormatException();
                                }
                                UUID textureID = UUID.fromString(tokens.get(1));
                                Intrinsics.checkNotNullExpressionValue(textureID, "fromString(...)");
                                textureBuilder.add(new WearableTexture(Integer.parseInt(tokens.get(0)), textureID));
                            } catch (WearableFormatException e) {
                                Debug.Warning(e);
                            } catch (NumberFormatException e) {
                                Debug.Warning(e);
                            }
                            j++;
                        }
                        i = j;
                    } else {
                        i++;
                    }
                }
                ImmutableList<WearableParam> paramsBuild = paramBuilder.build();
                Intrinsics.checkNotNullExpressionValue(paramsBuild, "build(...)");
                ImmutableList<WearableTexture> texturesBuild = textureBuilder.build();
                Intrinsics.checkNotNullExpressionValue(texturesBuild, "build(...)");
                this.name = wearableName;
                this.params = paramsBuild;
                this.textures = texturesBuild;
            } catch (NumberFormatException e) {
                throw new WearableFormatException(e);
            }
        } catch (UnsupportedEncodingException e) {
            throw new WearableFormatException(e);
        }
    }

    /* JADX INFO: compiled from: SLWearableData.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0003\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u000f\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableData$WearableFormatException;", "Lcom/lumiyaviewer/lumiya/slproto/assets/AssetFormatException;", "()V", "th", "", "(Ljava/lang/Throwable;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class WearableFormatException extends AssetFormatException {
        public WearableFormatException() {
            super("Unsupported wearable format");
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public WearableFormatException(Throwable th) {
            super("Unsupported wearable format", th);
            Intrinsics.checkNotNullParameter(th, "th");
        }
    }

    /* JADX INFO: compiled from: SLWearableData.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableData$WearableParam;", "", "paramIndex", "", "paramValue", "", "(IF)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class WearableParam {
        public final int paramIndex;
        public final float paramValue;

        public WearableParam(int paramIndex, float paramValue) {
            this.paramIndex = paramIndex;
            this.paramValue = paramValue;
        }
    }

    /* JADX INFO: compiled from: SLWearableData.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableData$WearableTexture;", "", "layer", "", "textureID", "Ljava/util/UUID;", "(ILjava/util/UUID;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class WearableTexture {
        public final int layer;
        public final UUID textureID;

        public WearableTexture(int layer, UUID textureID) {
            Intrinsics.checkNotNullParameter(textureID, "textureID");
            this.layer = layer;
            this.textureID = textureID;
        }
    }
}
