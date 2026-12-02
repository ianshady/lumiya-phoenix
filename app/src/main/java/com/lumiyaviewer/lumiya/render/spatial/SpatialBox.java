package com.lumiyaviewer.lumiya.render.spatial;

import kotlin.Metadata;

/* JADX INFO: compiled from: SpatialBox.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0007\b\u0016\u0018\u00002\u00020\u0001B5\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003\u0012\u0006\u0010\b\u001a\u00020\u0003¢\u0006\u0002\u0010\tR\u0010\u0010\u0005\u001a\u00020\u00038\u0004X\u0085\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0004X\u0085\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00038\u0004X\u0085\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00038\u0004X\u0085\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\u00038\u0004X\u0085\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u00020\u00038\u0004X\u0085\u0004¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/SpatialBox;", "", "x", "", "y", "s", "xs", "ys", "zs", "(FFFFFF)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SpatialBox {
    protected final float s;
    protected final float x;
    protected final float xs;
    protected final float y;
    protected final float ys;
    protected final float zs;

    public SpatialBox(float x, float y, float s, float xs, float ys, float zs) {
        this.x = x;
        this.y = y;
        this.s = s;
        this.xs = xs;
        this.ys = ys;
        this.zs = zs;
    }
}
