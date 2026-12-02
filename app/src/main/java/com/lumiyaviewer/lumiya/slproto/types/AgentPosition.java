package com.lumiyaviewer.lumiya.slproto.types;

import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AgentPosition.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u000b\u001a\u0004\u0018\u00010\fJ\u000e\u0010\r\u001a\u00020\u00042\u0006\u0010\u000e\u001a\u00020\tJ\u0006\u0010\u000f\u001a\u00020\tJ\u000e\u0010\u000f\u001a\u00020\u00042\u0006\u0010\u000e\u001a\u00020\tJ\u0006\u0010\u0003\u001a\u00020\u0004J\u0018\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u000e\u001a\u00020\t2\b\u0010\u0012\u001a\u0004\u0018\u00010\tR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0001X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/AgentPosition;", "", "()V", "isValid", "", "lastAgentDataMillis", "", "lock", "position", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "velocity", "getImmutablePosition", "Lcom/lumiyaviewer/lumiya/slproto/types/ImmutableVector;", "getInterpolatedPosition", "vector3", "getPosition", "set", "", "vector33", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class AgentPosition {
    private boolean isValid;
    private long lastAgentDataMillis;
    private Object lock = new Object();
    private LLVector3 position = new LLVector3();
    private LLVector3 velocity = new LLVector3();

    public final ImmutableVector getImmutablePosition() {
        ImmutableVector immutableVector;
        synchronized (this.lock) {
            immutableVector = this.isValid ? new ImmutableVector(this.position) : null;
            Unit unit = Unit.INSTANCE;
        }
        return immutableVector;
    }

    /* JADX WARN: Code duplicated, block: B:23:0x0043 A[Catch: all -> 0x0060, TryCatch #0 {, blocks: (B:5:0x000a, B:7:0x000e, B:12:0x0020, B:17:0x002f, B:22:0x003d, B:26:0x005b, B:23:0x0043), top: B:32:0x000a }] */
    public final boolean getInterpolatedPosition(LLVector3 vector3) {
        boolean z;
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        synchronized (this.lock) {
            if (this.isValid) {
                boolean z2 = true;
                if (this.velocity.getX() == 0.0f) {
                    if (this.velocity.getY() == 0.0f) {
                        if (this.velocity.getZ() != 0.0f) {
                            z2 = false;
                        }
                        if (z2) {
                            vector3.set(this.position);
                        } else {
                            vector3.setMul(this.velocity, (System.currentTimeMillis() - this.lastAgentDataMillis) / 1000.0f);
                            vector3.add(this.position);
                        }
                    } else {
                        vector3.setMul(this.velocity, (System.currentTimeMillis() - this.lastAgentDataMillis) / 1000.0f);
                        vector3.add(this.position);
                    }
                } else {
                    vector3.setMul(this.velocity, (System.currentTimeMillis() - this.lastAgentDataMillis) / 1000.0f);
                    vector3.add(this.position);
                }
                z = true;
            } else {
                z = false;
            }
            Unit unit = Unit.INSTANCE;
        }
        return z;
    }

    public final LLVector3 getPosition() {
        LLVector3 lLVector3 = new LLVector3();
        synchronized (this.lock) {
            if (this.isValid) {
                lLVector3.set(this.position);
            }
            Unit unit = Unit.INSTANCE;
        }
        return lLVector3;
    }

    public final boolean getPosition(LLVector3 vector3) {
        boolean z;
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        synchronized (this.lock) {
            if (this.isValid) {
                vector3.set(this.position);
                z = true;
            } else {
                z = false;
            }
            Unit unit = Unit.INSTANCE;
        }
        return z;
    }

    public final boolean isValid() {
        boolean isValid;
        synchronized (this.lock) {
            isValid = this.isValid;
            Unit unit = Unit.INSTANCE;
        }
        return isValid;
    }

    public final void set(LLVector3 vector3, LLVector3 vector33) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        synchronized (this.lock) {
            this.position.set(vector3);
            LLVector3 velocity = this.velocity;
            velocity.set(vector33 == null ? LLVector3.Zero : vector33);
            this.lastAgentDataMillis = System.currentTimeMillis();
            this.isValid = true;
            Unit unit = Unit.INSTANCE;
        }
    }
}
