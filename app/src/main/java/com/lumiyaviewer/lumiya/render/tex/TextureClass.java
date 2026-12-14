package com.lumiyaviewer.lumiya.render.tex;

import java.util.Collection;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: TextureClass.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u000e\n\u0002\b\n\b\u0086\u0081\u0002\u0018\u0000 \f2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\fB\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000b¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/tex/TextureClass;", "", "storePath", "", "(Ljava/lang/String;ILjava/lang/String;)V", "getStorePath", "()Ljava/lang/String;", "Prim", "Sculpt", "Baked", "Asset", "Terrain", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum TextureClass {
    Prim("textures"),
    /* BUILD 9.31: storePath bumped "sculpt" -> "sculpt2".
     * Sculpt maps are geometry input, not GL textures, and
     * 9.31 exempts their decode from the texture-size tier
     * cap (Firestorm discard-0 parity; see TextureCache).
     * The raw cache key carries no tier/version, so without
     * the bump every already-cached map would keep its
     * possibly cap-reduced decode forever; tex2/sculpt2-raw
     * regenerates uncapped on first use. Old sculpt-raw
     * orphans until cache clear. */
    Sculpt("sculpt2"),
    Baked("baked"),
    Asset("asset"),
    Terrain("terrain");

    private final String storePath;
    private static final /* synthetic */ TextureClass[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    public static EnumEntries<TextureClass> getEntries() {
        return $ENTRIES;
    }

    @JvmStatic
    public static final TextureClass[] valuesCustom() {
        return INSTANCE.valuesCustom();
    }

    TextureClass(String storePath) {
        this.storePath = storePath;
    }

    public final String getStorePath() {
        return this.storePath;
    }

    /* JADX INFO: compiled from: TextureClass.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/tex/TextureClass$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/render/tex/TextureClass;", "()[Lcom/lumiyaviewer/lumiya/render/tex/TextureClass;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final TextureClass[] valuesCustom() {
            Collection $this$toTypedArray$iv = TextureClass.getEntries();
            return (TextureClass[]) $this$toTypedArray$iv.toArray(new TextureClass[0]);
        }
    }
}
