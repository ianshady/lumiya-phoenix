package com.lumiyaviewer.lumiya.slproto.windlight;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: WindlightDay.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\b\u0016\u0018\u0000 \f2\u00020\u0001:\u0001\fB\u0007\b\u0016¢\u0006\u0002\u0010\u0002J\u0016\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\u00052\u0006\u0010\n\u001a\u00020\u000bR\u0018\u0010\u0003\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00050\u0004X\u0082\u000e¢\u0006\u0004\n\u0002\u0010\u0006¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/windlight/WindlightDay;", "", "()V", "presets", "", "Lcom/lumiyaviewer/lumiya/slproto/windlight/WindlightPreset;", "[Lcom/lumiyaviewer/lumiya/slproto/windlight/WindlightPreset;", "InterpolatePreset", "", "windlightPreset", "f", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class WindlightDay {
    private WindlightPreset[] presets = new WindlightPreset[defaultPresets.length];
    private static final float[] hourTable = {0.0f, 0.125f, 0.25f, 0.375f, 0.5f, 0.625f, 0.75f, 0.875f};
    private static final String[] defaultPresets = {"A%2D12AM", "A%2D3AM", "A%2D6AM", "A%2D9AM", "A%2D12PM", "A%2D3PM", "A%2D6PM", "A%2D9PM"};

    public WindlightDay() {
        int length = this.presets.length;
        for (int i = 0; i < length; i++) {
            this.presets[i] = new WindlightPreset("windlight/" + defaultPresets[i] + ".xml");
        }
    }

    /* BUILD 9.66: named Firestorm sky presets bundled
     * under assets/windlight/presets/, loaded once and
     * cached. Returns false for an unknown name so the
     * caller falls back to the shared day. */
    private final java.util.Map<String, WindlightPreset>
            namedPresets =
            new java.util.HashMap<String, WindlightPreset>();

    public final boolean applyNamedPreset(
            WindlightPreset out, String name) {
        if (out == null || name == null
                || !name.matches("[a-z0-9-]+")) {
            return false;
        }
        WindlightPreset preset = this.namedPresets.get(name);
        if (preset == null) {
            /* Unknown name must fall back, never apply
             * a zero (black) preset. */
            try {
                android.content.res.AssetManager assets =
                        com.lumiyaviewer.lumiya.LumiyaApp
                                .INSTANCE.getAssetManager();
                if (assets == null) {
                    return false;
                }
                java.io.InputStream in = assets.open(
                        "windlight/presets/" + name + ".xml");
                in.close();
            } catch (Exception e) {
                return false;
            }
            preset = new WindlightPreset(
                    "windlight/presets/" + name + ".xml");
            this.namedPresets.put(name, preset);
        }
        out.setByInterpolation(preset, preset, 0.0f);
        return true;
    }

    public final void InterpolatePreset(WindlightPreset windlightPreset, float f) {
        int i;
        Intrinsics.checkNotNullParameter(windlightPreset, "windlightPreset");
        int length = hourTable.length - 1;
        while (true) {
            if (length < 0) {
                i = -1;
                break;
            } else {
                if (f >= hourTable[length]) {
                    i = length;
                    break;
                }
                length--;
            }
        }
        if (i == -1) {
            return;
        }
        int i2 = i + 1;
        int i3 = i2 < hourTable.length ? i2 : 0;
        float f2 = hourTable[i];
        float f3 = hourTable[i3];
        if (f3 < f2) {
            f3 += 1.0f;
        }
        WindlightPreset windlightPreset2 = this.presets[i];
        Intrinsics.checkNotNull(windlightPreset2);
        WindlightPreset windlightPreset3 = this.presets[i3];
        Intrinsics.checkNotNull(windlightPreset3);
        windlightPreset.setByInterpolation(windlightPreset2, windlightPreset3, (f - f2) / (f3 - f2));
    }
}
