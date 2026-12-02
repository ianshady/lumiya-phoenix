package com.lumiyaviewer.lumiya.slproto.avatar;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLAvatarParamAlpha.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0010\b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B'\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0007¢\u0006\u0002\u0010\tJ\u0013\u0010\n\u001a\u00020\u00072\b\u0010\u000b\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\b\u0010\f\u001a\u00020\rH\u0016R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u00020\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0004\u001a\u0004\u0018\u00010\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParamAlpha;", "", "domain", "", "tgaFile", "", "skipIfZero", "", "multiplyBlend", "(FLjava/lang/String;ZZ)V", "equals", "obj", "hashCode", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLAvatarParamAlpha {
    public final float domain;
    public final boolean multiplyBlend;
    public final boolean skipIfZero;
    public final String tgaFile;

    public SLAvatarParamAlpha(float domain, String tgaFile, boolean skipIfZero, boolean multiplyBlend) {
        this.domain = domain;
        this.tgaFile = tgaFile;
        this.skipIfZero = skipIfZero;
        this.multiplyBlend = multiplyBlend;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || !Intrinsics.areEqual(getClass(), obj.getClass())) {
            return false;
        }
        SLAvatarParamAlpha other = (SLAvatarParamAlpha) obj;
        if (Float.compare(other.domain, this.domain) != 0 || this.skipIfZero != other.skipIfZero || this.multiplyBlend != other.multiplyBlend) {
            return false;
        }
        if (this.tgaFile != null) {
            return Intrinsics.areEqual(this.tgaFile, other.tgaFile);
        }
        if (other.tgaFile == null) {
            return true;
        }
        return false;
    }

    public int hashCode() {
        return (((this.skipIfZero ? 1 : 0) + (((this.tgaFile != null ? this.tgaFile.hashCode() : 0) + (((this.domain > 0.0f ? 1 : (this.domain == 0.0f ? 0 : -1)) == 0 ? 0 : Float.floatToIntBits(this.domain)) * 31)) * 31)) * 31) + (this.multiplyBlend ? 1 : 0);
    }
}
