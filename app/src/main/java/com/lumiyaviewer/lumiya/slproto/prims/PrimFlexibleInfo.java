package com.lumiyaviewer.lumiya.slproto.prims;

import android.opengl.Matrix;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.nio.ByteBuffer;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PrimFlexibleInfo.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0014\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u0000 !2\u00020\u0001:\u0002!\"B\u0005¢\u0006\u0002\u0010\u0002J6\u0010\u0012\u001a\u00020\b2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\n2\u0006\u0010\u0016\u001a\u00020\u00042\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u00182\u0006\u0010\u001a\u001a\u00020\u0018J6\u0010\u001b\u001a\u00020\b2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\n2\u0006\u0010\u0016\u001a\u00020\u00042\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u00182\u0006\u0010\u001a\u001a\u00020\u0018J\u001e\u0010\u001c\u001a\u00020\u00112\u0006\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020\u00112\u0006\u0010\u0016\u001a\u00020\u0004J\b\u0010 \u001a\u0004\u0018\u00010\nR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0018\u0010\f\u001a\n\u0012\u0004\u0012\u00020\u000e\u0018\u00010\rX\u0082\u000e¢\u0006\u0004\n\u0002\u0010\u000fR\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006#"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimFlexibleInfo;", "", "()V", "NumSections", "", "lastUpdateMillis", "", "needVertexBufferUpdate", "", "sectionData", "", "sectionMatrices", "sections", "", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimFlexibleInfo$FlexibleSection;", "[Lcom/lumiyaviewer/lumiya/slproto/prims/PrimFlexibleInfo$FlexibleSection;", "vertexBuffer", "Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLLoadableBuffer;", "doFlexibleUpdate", "primFlexibleParams", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimFlexibleParams;", "fArr", "i", "f", "", "f2", "f3", "doFlexibleUpdateSlow", "getFlexedVertexBuffer", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "gLLoadableBuffer", "getMatrices", "Companion", "FlexibleSection", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class PrimFlexibleInfo {
    private static final float FLEXIBLE_OBJECT_MAX_INTERNAL_TENSION_FORCE = 0.99f;
    private static final long MIN_UPDATE_INTERVAL = 200;
    private int NumSections;
    private long lastUpdateMillis;
    private volatile boolean needVertexBufferUpdate;
    private float[] sectionData;
    private float[] sectionMatrices;
    private FlexibleSection[] sections;
    private GLLoadableBuffer vertexBuffer;

    /* JADX INFO: compiled from: PrimFlexibleInfo.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\b\b\u0002\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u001a\u0010\u0003\u001a\u00020\u0004X\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b\u0005\u0010\u0006\"\u0004\b\u0007\u0010\bR\u001a\u0010\t\u001a\u00020\u0004X\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b\n\u0010\u0006\"\u0004\b\u000b\u0010\bR\u001a\u0010\f\u001a\u00020\rX\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b\u000e\u0010\u000f\"\u0004\b\u0010\u0010\u0011R\u001a\u0010\u0012\u001a\u00020\u0004X\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b\u0013\u0010\u0006\"\u0004\b\u0014\u0010\b¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimFlexibleInfo$FlexibleSection;", "", "()V", "Direction", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "getDirection", "()Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "setDirection", "(Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;)V", "Position", "getPosition", "setPosition", "Rotation", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "getRotation", "()Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "setRotation", "(Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;)V", "Velocity", "getVelocity", "setVelocity", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class FlexibleSection {
        public LLVector3 Direction;
        public LLVector3 Position;
        public LLQuaternion Rotation;
        public LLVector3 Velocity;

        public final LLVector3 getDirection() {
            LLVector3 lLVector3 = this.Direction;
            if (lLVector3 != null) {
                return lLVector3;
            }
            Intrinsics.throwUninitializedPropertyAccessException("Direction");
            return null;
        }

        public final void setDirection(LLVector3 lLVector3) {
            Intrinsics.checkNotNullParameter(lLVector3, "<set-?>");
            this.Direction = lLVector3;
        }

        public final LLVector3 getPosition() {
            LLVector3 lLVector3 = this.Position;
            if (lLVector3 != null) {
                return lLVector3;
            }
            Intrinsics.throwUninitializedPropertyAccessException("Position");
            return null;
        }

        public final void setPosition(LLVector3 lLVector3) {
            Intrinsics.checkNotNullParameter(lLVector3, "<set-?>");
            this.Position = lLVector3;
        }

        public final LLQuaternion getRotation() {
            LLQuaternion lLQuaternion = this.Rotation;
            if (lLQuaternion != null) {
                return lLQuaternion;
            }
            Intrinsics.throwUninitializedPropertyAccessException("Rotation");
            return null;
        }

        public final void setRotation(LLQuaternion lLQuaternion) {
            Intrinsics.checkNotNullParameter(lLQuaternion, "<set-?>");
            this.Rotation = lLQuaternion;
        }

        public final LLVector3 getVelocity() {
            LLVector3 lLVector3 = this.Velocity;
            if (lLVector3 != null) {
                return lLVector3;
            }
            Intrinsics.throwUninitializedPropertyAccessException("Velocity");
            return null;
        }

        public final void setVelocity(LLVector3 lLVector3) {
            Intrinsics.checkNotNullParameter(lLVector3, "<set-?>");
            this.Velocity = lLVector3;
        }
    }

    public final boolean doFlexibleUpdate(PrimFlexibleParams primFlexibleParams, float[] fArr, int i, float f, float f2, float f3) {
        boolean z;
        Intrinsics.checkNotNullParameter(primFlexibleParams, "primFlexibleParams");
        Intrinsics.checkNotNullParameter(fArr, "fArr");
        long currentTimeMillis = System.currentTimeMillis();
        if (currentTimeMillis < this.lastUpdateMillis + MIN_UPDATE_INTERVAL) {
            return false;
        }
        if (primFlexibleParams.NumFlexiSections != this.NumSections) {
            this.sections = null;
            this.sectionMatrices = null;
            this.sectionData = null;
            this.NumSections = primFlexibleParams.NumFlexiSections;
        }
        if (this.NumSections == 0) {
            return false;
        }
        this.lastUpdateMillis = currentTimeMillis;
        float f4 = ((currentTimeMillis - this.lastUpdateMillis) / 1000.0f) * 5.0f;
        if (this.sectionData != null) {
            z = false;
        } else {
            this.sectionData = new float[OpenJPEG.INSTANCE.getFlexiDataSize(this.NumSections)];
            this.sectionMatrices = new float[this.NumSections * 16];
            z = true;
        }
        OpenJPEG.Companion companion = OpenJPEG.INSTANCE;
        float[] fArr2 = this.sectionData;
        Intrinsics.checkNotNull(fArr2);
        int i2 = this.NumSections;
        float[] fArr3 = this.sectionMatrices;
        Intrinsics.checkNotNull(fArr3);
        companion.calcFlexiSections(fArr2, i2, fArr3, fArr, i, f, f2, f3, f4, primFlexibleParams.Tension, primFlexibleParams.AirFriction, primFlexibleParams.Gravity, primFlexibleParams.UserForce.getX(), primFlexibleParams.UserForce.getY(), primFlexibleParams.UserForce.getZ(), z);
        this.needVertexBufferUpdate = true;
        return true;
    }

    public final boolean doFlexibleUpdateSlow(PrimFlexibleParams primFlexibleParams, float[] fArr, int i, float f, float f2, float f3) {
        FlexibleSection flexibleSection;
        LLQuaternion lLQuaternion4;
        LLQuaternion lLQuaternion5;
        PrimFlexibleParams primFlexibleParams2 = primFlexibleParams;
        Intrinsics.checkNotNullParameter(primFlexibleParams2, "primFlexibleParams");
        Intrinsics.checkNotNullParameter(fArr, "fArr");
        long currentTimeMillis = System.currentTimeMillis();
        if (currentTimeMillis < this.lastUpdateMillis + MIN_UPDATE_INTERVAL) {
            return false;
        }
        LLVector3 lLVector3 = new LLVector3(fArr[i + 12], fArr[i + 13], fArr[i + 14]);
        LLVector3 lLVector32 = new LLVector3(f, f2, f3);
        float[] fArr2 = new float[32];
        Matrix.invertM(fArr2, 0, fArr, i);
        LLQuaternion lLQuaternion = new LLQuaternion(fArr2);
        if (primFlexibleParams2.NumFlexiSections != this.NumSections) {
            this.sections = null;
            this.sectionMatrices = null;
            this.NumSections = primFlexibleParams2.NumFlexiSections;
        }
        if (this.NumSections == 0) {
            return false;
        }
        this.lastUpdateMillis = currentTimeMillis;
        float f4 = ((currentTimeMillis - this.lastUpdateMillis) / 1000.0f) * 5.0f;
        LLQuaternion lLQuaternion6 = new LLQuaternion(lLQuaternion);
        LLVector3 lLVector33 = new LLVector3(LLVector3.z_axis);
        lLVector33.mul(lLQuaternion6);
        float f5 = lLVector32.getZ() / this.NumSections;
        LLVector3 lLVector34 = new LLVector3(lLVector33);
        lLVector34.mul(lLVector32.getZ() / 2.0f);
        LLVector3 lLVector35 = LLVector3.INSTANCE.sub(lLVector3, lLVector34);
        if (this.sections == null) {
            int i2 = this.NumSections;
            FlexibleSection[] flexibleSectionArr = new FlexibleSection[i2];
            for (int i3 = 0; i3 < i2; i3++) {
                flexibleSectionArr[i3] = new FlexibleSection();
            }
            this.sections = flexibleSectionArr;
            int i4 = 0;
            int i5 = this.NumSections;
            while (i4 < i5) {
                FlexibleSection[] flexibleSectionArr2 = this.sections;
                Intrinsics.checkNotNull(flexibleSectionArr2);
                int i6 = i5;
                flexibleSectionArr2[i4].setPosition(new LLVector3(lLVector35));
                FlexibleSection[] flexibleSectionArr3 = this.sections;
                Intrinsics.checkNotNull(flexibleSectionArr3);
                flexibleSectionArr3[i4].getPosition().addMul(lLVector33, i4 * f5);
                FlexibleSection[] flexibleSectionArr4 = this.sections;
                Intrinsics.checkNotNull(flexibleSectionArr4);
                flexibleSectionArr4[i4].setDirection(new LLVector3(lLVector33));
                FlexibleSection[] flexibleSectionArr5 = this.sections;
                Intrinsics.checkNotNull(flexibleSectionArr5);
                flexibleSectionArr5[i4].setRotation(new LLQuaternion(lLQuaternion));
                FlexibleSection[] flexibleSectionArr6 = this.sections;
                Intrinsics.checkNotNull(flexibleSectionArr6);
                flexibleSectionArr6[i4].setVelocity(new LLVector3());
                i4++;
                i5 = i6;
            }
        }
        FlexibleSection[] flexibleSectionArr7 = this.sections;
        Intrinsics.checkNotNull(flexibleSectionArr7);
        flexibleSectionArr7[0].getPosition().set(lLVector35);
        FlexibleSection[] flexibleSectionArr8 = this.sections;
        Intrinsics.checkNotNull(flexibleSectionArr8);
        flexibleSectionArr8[0].getDirection().set(lLVector33);
        FlexibleSection[] flexibleSectionArr9 = this.sections;
        Intrinsics.checkNotNull(flexibleSectionArr9);
        flexibleSectionArr9[0].getRotation().set(lLQuaternion);
        float pow = primFlexibleParams2.Tension * 0.1f * (1.0f - ((float) Math.pow(0.85d, ((double) f4) * 30.0d)));
        if (pow > FLEXIBLE_OBJECT_MAX_INTERNAL_TENSION_FORCE) {
            pow = FLEXIBLE_OBJECT_MAX_INTERNAL_TENSION_FORCE;
        }
        float pow2 = (float) Math.pow(10.0d, ((primFlexibleParams2.AirFriction * 2.0f) + 1.0f) * f4);
        if (pow2 <= 1.0f) {
            pow2 = 1.0f;
        }
        float f6 = 1.0f / pow2;
        float atan = (float) Math.atan(f5 * 2.0f);
        float f7 = f5 * f4;
        LLVector3 lLVector36 = new LLVector3();
        LLVector3 lLVector37 = new LLVector3();
        LLQuaternion lLQuaternion2 = new LLQuaternion();
        LLQuaternion lLQuaternion7 = new LLQuaternion();
        LLQuaternion lLQuaternion8 = new LLQuaternion();
        int i7 = 1;
        while (true) {
            LLVector3 lLVector38 = lLVector33;
            LLVector3 sub = lLVector35;
            if (i7 >= this.NumSections) {
                break;
            }
            FlexibleSection[] flexibleSectionArr10 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr10);
            LLVector3 lLVector39 = lLVector36;
            lLVector39.set(flexibleSectionArr10[i7].getPosition());
            FlexibleSection[] flexibleSectionArr11 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr11);
            LLVector3 position = flexibleSectionArr11[i7].getPosition();
            float f8 = f4;
            position.setZ(position.getZ() - (primFlexibleParams2.Gravity * f7));
            FlexibleSection[] flexibleSectionArr12 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr12);
            flexibleSectionArr12[i7].getPosition().addMul(primFlexibleParams2.UserForce, f7);
            FlexibleSection[] flexibleSectionArr13 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr13);
            LLVector3 lLVector310 = flexibleSectionArr13[i7 - 1].getPosition();
            FlexibleSection[] flexibleSectionArr14 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr14);
            LLVector3 lLVector311 = flexibleSectionArr14[i7 - 1].getDirection();
            if (i7 == 1) {
                FlexibleSection[] flexibleSectionArr15 = this.sections;
                Intrinsics.checkNotNull(flexibleSectionArr15);
                flexibleSection = flexibleSectionArr15[0];
            } else {
                FlexibleSection[] flexibleSectionArr16 = this.sections;
                Intrinsics.checkNotNull(flexibleSectionArr16);
                flexibleSection = flexibleSectionArr16[i7 - 2];
            }
            LLVector3 lLVector312 = flexibleSection.getDirection();
            LLVector3.Companion companion = LLVector3.INSTANCE;
            float pow3 = pow2;
            FlexibleSection[] flexibleSectionArr17 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr17);
            LLVector3 sub2 = companion.sub(flexibleSectionArr17[i7].getPosition(), lLVector310);
            LLVector3 lLVector313 = new LLVector3(lLVector312);
            lLVector313.mul(f5);
            lLVector313.sub(sub2);
            FlexibleSection[] flexibleSectionArr18 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr18);
            flexibleSectionArr18[i7].getPosition().addMul(lLVector313, pow);
            FlexibleSection[] flexibleSectionArr19 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr19);
            LLVector3 position2 = flexibleSectionArr19[i7].getPosition();
            float pow4 = pow;
            FlexibleSection[] flexibleSectionArr20 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr20);
            position2.addMul(flexibleSectionArr20[i7].getVelocity(), f6);
            FlexibleSection[] flexibleSectionArr21 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr21);
            LLVector3 direction = flexibleSectionArr21[i7].getDirection();
            FlexibleSection[] flexibleSectionArr22 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr22);
            direction.setSub(flexibleSectionArr22[i7].getPosition(), lLVector310);
            FlexibleSection[] flexibleSectionArr23 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr23);
            flexibleSectionArr23[i7].getDirection().normVec();
            LLQuaternion.Companion companion2 = LLQuaternion.INSTANCE;
            FlexibleSection[] flexibleSectionArr24 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr24);
            LLQuaternion shortestArc = companion2.shortestArc(lLVector311, flexibleSectionArr24[i7].getDirection());
            LLVector3 lLVector314 = lLVector37;
            float angleAxis = shortestArc.getAngleAxis(lLVector314);
            if (angleAxis > 3.1415927f) {
                angleAxis -= 6.2831855f;
            }
            if (angleAxis < -3.1415927f) {
                angleAxis += 6.2831855f;
            }
            if (angleAxis > atan) {
                shortestArc.setQuat(atan, lLVector314);
            } else if (angleAxis < (-atan)) {
                shortestArc.setQuat(-atan, lLVector314);
            }
            LLQuaternion lLQuaternion3 = lLQuaternion2;
            lLQuaternion3.setMul(lLQuaternion6, shortestArc);
            lLQuaternion6.set(lLQuaternion3);
            LLQuaternion lLQuaternion9 = lLQuaternion6;
            FlexibleSection[] flexibleSectionArr25 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr25);
            flexibleSectionArr25[i7].getDirection().set(lLVector311);
            FlexibleSection[] flexibleSectionArr26 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr26);
            flexibleSectionArr26[i7].getDirection().mul(shortestArc);
            FlexibleSection[] flexibleSectionArr27 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr27);
            flexibleSectionArr27[i7].getPosition().set(lLVector310);
            FlexibleSection[] flexibleSectionArr28 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr28);
            LLVector3 position3 = flexibleSectionArr28[i7].getPosition();
            FlexibleSection[] flexibleSectionArr29 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr29);
            position3.addMul(flexibleSectionArr29[i7].getDirection(), f5);
            FlexibleSection[] flexibleSectionArr30 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr30);
            flexibleSectionArr30[i7].getRotation().set(lLQuaternion3);
            if (i7 <= 1) {
                lLQuaternion4 = lLQuaternion7;
                lLQuaternion5 = lLQuaternion8;
            } else {
                lLQuaternion4 = lLQuaternion7;
                lLQuaternion4.setQuat(angleAxis / 2.0f, lLVector314);
                FlexibleSection[] flexibleSectionArr31 = this.sections;
                Intrinsics.checkNotNull(flexibleSectionArr31);
                lLQuaternion5 = lLQuaternion8;
                lLQuaternion5.setMul(flexibleSectionArr31[i7 - 1].getRotation(), lLQuaternion4);
                FlexibleSection[] flexibleSectionArr32 = this.sections;
                Intrinsics.checkNotNull(flexibleSectionArr32);
                flexibleSectionArr32[i7 - 1].getRotation().set(lLQuaternion5);
            }
            FlexibleSection[] flexibleSectionArr33 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr33);
            LLVector3 velocity = flexibleSectionArr33[i7].getVelocity();
            lLQuaternion8 = lLQuaternion5;
            FlexibleSection[] flexibleSectionArr34 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr34);
            velocity.setSub(flexibleSectionArr34[i7].getPosition(), lLVector39);
            FlexibleSection[] flexibleSectionArr35 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr35);
            if (flexibleSectionArr35[i7].getVelocity().magVecSquared() > 1.0f) {
                FlexibleSection[] flexibleSectionArr36 = this.sections;
                Intrinsics.checkNotNull(flexibleSectionArr36);
                flexibleSectionArr36[i7].getVelocity().normVec();
            }
            i7++;
            primFlexibleParams2 = primFlexibleParams;
            lLVector36 = lLVector39;
            lLVector37 = lLVector314;
            lLQuaternion7 = lLQuaternion4;
            f7 = f7;
            lLVector33 = lLVector38;
            lLQuaternion6 = lLQuaternion9;
            lLVector35 = sub;
            f4 = f8;
            pow = pow4;
            lLQuaternion2 = lLQuaternion3;
            pow2 = pow3;
        }
        LLVector3 lLVector315 = lLVector36;
        LLVector3 lLVector316 = lLVector37;
        float[] fArr3 = new float[32];
        Matrix.setIdentityM(fArr3, 16);
        Matrix.scaleM(fArr3, 16, 1.0f / lLVector32.getX(), 1.0f / lLVector32.getY(), 1.0f / lLVector32.getZ());
        Matrix.multiplyMM(fArr3, 0, fArr3, 16, lLQuaternion.getMatrix(), 0);
        Matrix.translateM(fArr3, 0, -lLVector3.getX(), -lLVector3.getY(), -lLVector3.getZ());
        if (this.sectionMatrices == null) {
            this.sectionMatrices = new float[this.NumSections * 16];
        }
        float[] fArr4 = new float[8];
        int i8 = 0;
        while (true) {
            int i9 = i8;
            if (i9 >= this.NumSections) {
                this.needVertexBufferUpdate = true;
                return true;
            }
            FlexibleSection[] flexibleSectionArr37 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr37);
            fArr4[0] = flexibleSectionArr37[i9].getPosition().getX();
            FlexibleSection[] flexibleSectionArr38 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr38);
            fArr4[1] = flexibleSectionArr38[i9].getPosition().getY();
            FlexibleSection[] flexibleSectionArr39 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr39);
            fArr4[2] = flexibleSectionArr39[i9].getPosition().getZ();
            fArr4[3] = 1.0f;
            Matrix.multiplyMV(fArr4, 4, fArr3, 0, fArr4, 0);
            float f9 = (i9 / this.NumSections) - 0.5f;
            LLVector3 lLVector317 = lLVector315;
            float[] fArr5 = new float[32];
            Matrix.setIdentityM(fArr5, 16);
            float[] fArr6 = fArr4;
            Matrix.translateM(fArr5, 16, fArr4[4], fArr4[5], fArr4[6] - f9);
            Matrix.translateM(fArr5, 16, 0.0f, 0.0f, f9);
            Matrix.scaleM(fArr5, 16, 1.0f / lLVector32.getX(), 1.0f / lLVector32.getY(), 1.0f / lLVector32.getZ());
            Matrix.multiplyMM(fArr5, 0, fArr5, 16, lLQuaternion.getMatrix(), 0);
            FlexibleSection[] flexibleSectionArr40 = this.sections;
            Intrinsics.checkNotNull(flexibleSectionArr40);
            Matrix.multiplyMM(fArr5, 16, fArr5, 0, flexibleSectionArr40[i9].getRotation().getInverseMatrix(), 0);
            Matrix.scaleM(fArr5, 16, lLVector32.getX(), lLVector32.getY(), lLVector32.getZ());
            Matrix.translateM(fArr5, 16, 0.0f, 0.0f, -f9);
            float[] fArr7 = this.sectionMatrices;
            Intrinsics.checkNotNull(fArr7);
            System.arraycopy(fArr5, 16, fArr7, i9 * 16, 16);
            i8 = i9 + 1;
            lLVector315 = lLVector317;
            lLVector316 = lLVector316;
            fArr4 = fArr6;
            lLVector3 = lLVector3;
            fArr3 = fArr3;
        }
    }

    public final GLLoadableBuffer getFlexedVertexBuffer(RenderContext renderContext, GLLoadableBuffer gLLoadableBuffer, int i) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(gLLoadableBuffer, "gLLoadableBuffer");
        if (this.sectionMatrices != null) {
            if (this.needVertexBufferUpdate) {
                DirectByteBuffer rawBuffer = gLLoadableBuffer.getRawBuffer();
                if (this.vertexBuffer == null) {
                    this.vertexBuffer = new GLLoadableBuffer(new DirectByteBuffer(rawBuffer));
                }
                OpenJPEG.Companion companion = OpenJPEG.INSTANCE;
                GLLoadableBuffer gLLoadableBuffer2 = this.vertexBuffer;
                Intrinsics.checkNotNull(gLLoadableBuffer2);
                ByteBuffer byteBufferAsByteBuffer = gLLoadableBuffer2.getRawBuffer().asByteBuffer();
                Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer, "asByteBuffer(...)");
                ByteBuffer byteBufferAsByteBuffer2 = rawBuffer.asByteBuffer();
                Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer2, "asByteBuffer(...)");
                float[] fArr = this.sectionMatrices;
                Intrinsics.checkNotNull(fArr);
                companion.applyFlexibleMorph(byteBufferAsByteBuffer, byteBufferAsByteBuffer2, i, fArr);
                GLLoadableBuffer gLLoadableBuffer3 = this.vertexBuffer;
                Intrinsics.checkNotNull(gLLoadableBuffer3);
                gLLoadableBuffer3.Reload(renderContext);
                this.needVertexBufferUpdate = false;
            }
            if (this.vertexBuffer != null) {
                GLLoadableBuffer gLLoadableBuffer4 = this.vertexBuffer;
                Intrinsics.checkNotNull(gLLoadableBuffer4);
                return gLLoadableBuffer4;
            }
        }
        return gLLoadableBuffer;
    }

    /* JADX INFO: renamed from: getMatrices, reason: from getter */
    public final float[] getSectionMatrices() {
        return this.sectionMatrices;
    }
}
