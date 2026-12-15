package com.lumiyaviewer.lumiya.slproto.modules;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.opengl.Matrix;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarStub;
import com.lumiyaviewer.lumiya.render.spatial.SpatialIndex;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.SLParcelInfo;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeleton;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBone;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PartData;
import com.lumiyaviewer.lumiya.slproto.prims.PartSysData;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.41 rig proof: particle sources follow their emitter.
 *
 * refreshSourcePosition used getAbsolutePosition() (unrotated
 * parent-chain sum, no attachment joint), so a worn emitter's
 * spawn point stayed in world axes while the attachment moved
 * with the avatar, and a child prim of a rotating linkset
 * orbited wrong. Firestorm keys spawn/FOLLOW_SRC off
 * getRenderPosition() every update. Fix: resolve the source
 * (and target) world matrix from the maintained transforms --
 * attachment point world matrix x the object's local world
 * matrix for worn emitters, the maintained worldMatrix
 * otherwise (root prims identical, Marcus fence), legacy
 * absolute position only when no matrix exists. objRot is the
 * world matrix rotation as-is (getInverseMatrix is standard
 * R(q) despite the name), so a root prim's spawn direction is
 * the old raw-rotation one.
 * HUD emitters stay excluded; 9.23 tombstones unchanged.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class ParticleFollowRigTest {

    static final float EPS = 0.001f;
    static final float S45 = 0.70710678f;

    static sun.misc.Unsafe unsafe() throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (sun.misc.Unsafe) f.get(null);
    }

    static <T> T allocate(Class<T> cls) throws Exception {
        return (T) unsafe().allocateInstance(cls);
    }

    static void setField(Object target, Class<?> cls, String name,
            Object value) throws Exception {
        Field fld = cls.getDeclaredField(name);
        unsafe().putObject(target, unsafe().objectFieldOffset(fld), value);
    }

    static void setFloat(Object target, Class<?> cls, String name,
            float value) throws Exception {
        Field fld = cls.getDeclaredField(name);
        unsafe().putFloat(target, unsafe().objectFieldOffset(fld), value);
    }

    static LLQuaternion quatZ90() {
        return new LLQuaternion(0.0f, 0.0f, S45, S45);
    }

    static LLQuaternion quatX90() {
        return new LLQuaternion(S45, 0.0f, 0.0f, S45);
    }

    static LLQuaternion identity() {
        return new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f);
    }

    static SLObjectPrimInfo prim(int localID, float x, float y, float z,
            LLQuaternion rot) throws Exception {
        SLObjectPrimInfo obj = new SLObjectPrimInfo();
        obj.setLocalID(localID);
        setField(obj, SLObjectInfo.class, "uuid", UUID.randomUUID());
        obj.getObjectCoords().set(0, x, y, z);
        setField(obj, SLObjectInfo.class, "rotation", rot);
        return obj;
    }

    static SLObjectAvatarInfo avatar(boolean own, float x, float y, float z,
            LLQuaternion rot) throws Exception {
        SLObjectAvatarInfo obj = new SLObjectAvatarInfo(
                UUID.randomUUID(), UUID.randomUUID(), own);
        obj.setLocalID(9000);
        setField(obj, SLObjectInfo.class, "uuid", UUID.randomUUID());
        obj.getObjectCoords().set(0, x, y, z);
        setField(obj, SLObjectInfo.class, "rotation", rot);
        return obj;
    }

    static void setRotation(SLObjectInfo obj, LLQuaternion rot)
            throws Exception {
        setField(obj, SLObjectInfo.class, "rotation", rot);
    }

    static float[] resolve(SLObjectInfo obj, LLVector3 myAvi,
            DrawableAvatar drawable) {
        float[] out = new float[16];
        boolean ok = SLParticleSim.resolveWorldMatrix(obj, myAvi, drawable,
                out, new float[16], new float[16]);
        return ok ? out : null;
    }

    static void assertPos(float[] m, float x, float y, float z) {
        assertTrue("matrix resolved", m != null);
        assertEquals(x, m[12], EPS);
        assertEquals(y, m[13], EPS);
        assertEquals(z, m[14], EPS);
    }

    static PartSysData system(float maxAge, int pattern, int partFlags) {
        PartSysData d = new PartSysData();
        d.pattern = pattern;
        d.maxAge = maxAge;
        d.startAge = 0.0f;
        d.burstRate = 0.05f;
        d.burstPartCount = 2;
        d.burstSpeedMin = 1.0f;
        d.burstSpeedMax = 1.0f;
        d.innerAngle = 0.0f;
        d.outerAngle = 0.0f;
        d.partData.flags = partFlags;
        d.partData.maxAge = 10.0f;
        return d;
    }

    /** Sim over a fixture object map, mirroring Build923SeamsTest. */
    static final class Fixture {
        SLParticleSim sim;
        HashMap<UUID, SLObjectInfo> nearby = new HashMap<>();
        HashSet<Integer> visible = new HashSet<>();

        Fixture(SLObjectInfo... objects) throws Exception {
            // No spatial index: attachment lookup must fall back.
            setField(SpatialIndex.INSTANCE.getInstance(),
                    SpatialIndex.class, "objectIndex", null);
            for (SLObjectInfo obj : objects) {
                nearby.put(obj.getId(), obj);
                visible.add(Integer.valueOf(obj.getLocalID()));
            }
            SLParcelInfo parcel = allocate(SLParcelInfo.class);
            setField(parcel, SLParcelInfo.class, "allObjectsNearby",
                    new ConcurrentHashMap<>(nearby));
            SLGridConnection grid = allocate(SLGridConnection.class);
            setField(grid, SLGridConnection.class, "parcelInfo", parcel);
            sim = allocate(SLParticleSim.class);
            setField(sim, SLModule.class, "gridConn", grid);
            setField(sim, SLParticleSim.class, "sources", new HashMap<>());
            setField(sim, SLParticleSim.class, "expiredGenerations",
                    new HashMap<>());
            setField(sim, SLParticleSim.class, "pendingKills",
                    ConcurrentHashMap.newKeySet());
            setField(sim, SLParticleSim.class, "freeList",
                    new ArrayDeque<>());
            setField(sim, SLParticleSim.class, "particles",
                    new ArrayList<>());
            setField(sim, SLParticleSim.class, "random", new Random(7));
            setFloat(sim, SLParticleSim.class, "adaptiveRate", 0.0625f);
            setFloat(sim, SLParticleSim.class, "burstRateFactor", 0.5f);
            setFloat(sim, SLParticleSim.class, "fpsEstimate", 60.0f);
        }

        void step(float dt, LLVector3 myAvi) {
            sim.step(dt, visible, new LLVector3(0f, 0f, 0f), 1000.0f,
                    myAvi);
        }

        void stepSeconds(float seconds, LLVector3 myAvi) {
            float t = 0.0f;
            while (t < seconds) {
                step(0.05f, myAvi);
                t += 0.05f;
            }
        }
    }

    static void emit(SLObjectInfo obj, PartSysData data, int generation) {
        obj.particleData = data;
        obj.particleBlockCRC = 111;
        obj.particleBlockGeneration = generation;
    }

    @Test
    public void rootPrimIdentityConventionPin() throws Exception {
        // Marcus fence: a root prim resolves exactly where the
        // legacy absolute position put it, and objRot extracted
        // from the world matrix equals the raw rotation the old
        // code fed the cone (conjugate convention).
        SLObjectPrimInfo root = prim(1, 10f, 20f, 30f, quatZ90());
        root.updateWorldMatrix(true);
        float[] m = resolve(root, null, null);
        assertPos(m, 10f, 20f, 30f);
        LLVector3 legacy = root.getAbsolutePosition();
        assertEquals(legacy.getX(), m[12], EPS);
        assertEquals(legacy.getY(), m[13], EPS);
        assertEquals(legacy.getZ(), m[14], EPS);
        float[] q = new float[4];
        SLParticleSim.quaternionFromWorldMatrix(m, q);
        assertEquals(0.0f, q[0], EPS);
        assertEquals(0.0f, q[1], EPS);
        assertEquals(S45, q[2], EPS);
        assertEquals(S45, q[3], EPS);
    }

    @Test
    public void rotatingParentOrbitConeAndFollowSrc() throws Exception {
        SLObjectPrimInfo parent = prim(2, 100f, 100f, 10f, identity());
        SLObjectPrimInfo child = prim(3, 0f, 2f, 0f, identity());
        parent.addChild(child);
        emit(child, system(0f, PartSysData.PATTERN_ANGLE_CONE,
                PartData.FOLLOW_SRC), 1);
        parent.updateWorldMatrix(true);
        Fixture fx = new Fixture(parent, child);
        LLVector3 myAvi = new LLVector3(0f, 0f, 0f);
        fx.step(0.05f, myAvi);
        assertEquals(1, fx.sim.sourceCount());
        assertTrue(fx.sim.particles.size() > 0);
        SLParticleSim.Particle first = fx.sim.particles.get(0);
        assertEquals(100f, first.srcX, EPS);
        assertEquals(102f, first.srcY, EPS);
        assertEquals(10f, first.srcZ, EPS);
        float beforeX = first.posX;
        float beforeY = first.posY;

        // Parent pitches 90 degrees: the rendered child orbits
        // to (100,100,12); the source and its FOLLOW_SRC
        // particles must move by the same delta, and new cone
        // spawns aim along the composed rotation.
        setRotation(parent, quatX90());
        parent.updateWorldMatrix(true);
        assertPos(resolve(child, myAvi, null), 100f, 100f, 12f);
        fx.step(0.05f, myAvi);
        fx.step(0.05f, myAvi);
        assertEquals(100f, first.srcX, EPS);
        assertEquals(100f, first.srcY, EPS);
        assertEquals(12f, first.srcZ, EPS);
        assertEquals(beforeX, first.posX, 0.01f);
        assertEquals(beforeY - 2.0f, first.posY, 0.01f);
        boolean coneAimed = false;
        for (SLParticleSim.Particle p : fx.sim.particles) {
            if (p.velY < -0.9f && Math.abs(p.velZ) < 0.1f) {
                coneAimed = true;
            }
        }
        assertTrue("cone spawns follow parent rotation", coneAimed);
    }

    /** DrawableAvatar fixture: skeleton with one joint matrix. */
    static DrawableAvatar drawableAvatar(SLObjectAvatarInfo avatarObj,
            int pointID, float[] attachMatrix) throws Exception {
        DrawableAvatar drawable = allocate(DrawableAvatar.class);
        setField(drawable, DrawableAvatarStub.class, "avatarObject",
                avatarObj);
        if (attachMatrix == null) {
            return drawable; // skeleton null
        }
        AvatarSkeleton skeleton = allocate(AvatarSkeleton.class);
        Class<?> pointCls = Class.forName(
                "com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton"
                        + "$AttachmentPoint");
        Object points = Array.newInstance(pointCls, 56);
        Object point = allocate(pointCls);
        setField(point, pointCls, "matrix", attachMatrix);
        Array.set(points, pointID, point);
        setField(skeleton, AvatarSkeleton.class, "attachmentPoints",
                points);
        setFloat(skeleton, AvatarSkeleton.class, "bodySize", 1.8f);
        setFloat(skeleton, AvatarSkeleton.class, "pelvisToFoot", 0.9f);
        setFloat(skeleton, AvatarSkeleton.class, "pelvisOffset", 0.0f);
        SLSkeletonBone rootBone = allocate(SLSkeletonBone.class);
        setField(rootBone, SLSkeletonBone.class, "usePosition",
                new LLVector3(0f, 0f, 0.9f));
        setField(rootBone, SLSkeletonBone.class, "offset",
                new LLVector3(0f, 0f, 0f));
        setField(skeleton, SLSkeleton.class, "rootBone", rootBone);
        setField(drawable, DrawableAvatar.class, "skeleton", skeleton);
        return drawable;
    }

    static float[] translation(float x, float y, float z) {
        float[] m = new float[16];
        Matrix.setIdentityM(m, 0);
        Matrix.translateM(m, 0, x, y, z);
        return m;
    }

    @Test
    public void turningWalkingAvatarJointAndChildPrim()
            throws Exception {
        SLObjectAvatarInfo avatar = avatar(true, 0f, 0f, 0f, identity());
        SLObjectPrimInfo root = prim(4, 0.2f, 0f, 0f, identity());
        root.setAttachmentID(1); // Chest
        SLObjectPrimInfo child = prim(5, 0f, 0f, 0.5f, identity());
        avatar.addChild(root);
        root.addChild(child);
        root.updateWorldMatrix(true);
        // Joint 1m above the pelvis origin; pelvis translate
        // (0,0,-0.9) from drawParts' formula.
        DrawableAvatar drawable = drawableAvatar(avatar, 1,
                translation(0f, 0f, 1f));
        LLVector3 myAvi = new LLVector3(50f, 60f, 20f);
        float[] point = new float[16];
        assertTrue(drawable.getAttachmentPointWorldMatrix(1, myAvi,
                point));
        assertPos(point, 50f, 60f, 20.1f);
        assertPos(resolve(child, myAvi, drawable), 50.2f, 60f, 20.6f);

        // Walk +2x and turn 90 degrees: the whole offset chain
        // rotates with the avatar.
        setRotation(avatar, quatZ90());
        myAvi = new LLVector3(52f, 60f, 20f);
        assertPos(resolve(child, myAvi, drawable), 52f, 60.2f, 20.6f);

        // Joint animation moves the attachment matrix: the
        // emitter follows the joint delta too.
        DrawableAvatar moved = drawableAvatar(avatar, 1,
                translation(0f, 0.3f, 1f));
        assertPos(resolve(child, myAvi, moved), 51.7f, 60.2f, 20.6f);

        // Unknown point / no skeleton: accessor declines.
        assertFalse(drawable.getAttachmentPointWorldMatrix(7, myAvi,
                point));
        DrawableAvatar noSkeleton = drawableAvatar(avatar, 1, null);
        assertFalse(noSkeleton.getAttachmentPointWorldMatrix(1, myAvi,
                point));
    }

    @Test
    public void fallbacksAvatarWorldLegacyAndAvatarSource()
            throws Exception {
        // No drawable / no skeleton: avatarWorld x local matrix.
        SLObjectAvatarInfo other = avatar(false, 10f, 10f, 10f,
                identity());
        other.updateWorldMatrix(true);
        SLObjectPrimInfo root = prim(6, 1f, 0f, 0f, identity());
        root.setAttachmentID(1);
        SLObjectPrimInfo child = prim(7, 0f, 1f, 0f, identity());
        other.addChild(root);
        root.addChild(child);
        root.updateWorldMatrix(true);
        assertPos(resolve(child, null, null), 11f, 11f, 10f);
        assertPos(resolve(child, null, drawableAvatar(other, 1, null)),
                11f, 11f, 10f);

        // Null world matrix (no rotation delivered): resolver
        // declines and the sim keeps the legacy absolute sum.
        SLObjectPrimInfo legacyParent = prim(8, 100f, 0f, 0f, identity());
        SLObjectPrimInfo legacyChild = prim(9, 0f, 3f, 0f, null);
        legacyParent.addChild(legacyChild);
        legacyParent.updateWorldMatrix(true);
        assertTrue(legacyChild.getWorldMatrix() == null);
        assertTrue(resolve(legacyChild, null, null) == null);
        emit(legacyChild, system(0f, PartSysData.PATTERN_EXPLODE, 0), 1);
        Fixture fx = new Fixture(legacyParent, legacyChild);
        fx.step(0.05f, new LLVector3(0f, 0f, 0f));
        assertEquals(1, fx.sim.sourceCount());
        assertTrue(fx.sim.particles.size() > 0);
        assertEquals(100f, fx.sim.particles.get(0).srcX, EPS);
        assertEquals(3f, fx.sim.particles.get(0).srcY, EPS);

        // Avatar as its own source, own + unseated: myAvi
        // position with the rotation-inverse convention.
        SLObjectAvatarInfo own = avatar(true, 0f, 0f, 0f, quatZ90());
        float[] m = resolve(own, new LLVector3(5f, 6f, 7f), null);
        assertPos(m, 5f, 6f, 7f);
        float[] q = new float[4];
        SLParticleSim.quaternionFromWorldMatrix(m, q);
        assertEquals(S45, q[2], EPS);
        assertEquals(S45, q[3], EPS);

        // Own but seated: the maintained world matrix (vehicle
        // chain) wins over myAviPosition.
        SLObjectPrimInfo vehicle = prim(10, 100f, 0f, 0f, identity());
        SLObjectAvatarInfo seated = avatar(true, 0f, 0f, 1f, identity());
        seated.setParentID(10);
        vehicle.addChild(seated);
        vehicle.updateWorldMatrix(true);
        assertPos(resolve(seated, new LLVector3(5f, 6f, 7f), null),
                100f, 0f, 1f);
    }

    @Test
    public void targetResolvesThroughAttachment() throws Exception {
        SLObjectAvatarInfo other = avatar(false, 10f, 10f, 10f,
                identity());
        other.updateWorldMatrix(true);
        SLObjectPrimInfo root = prim(11, 1f, 0f, 0f, identity());
        root.setAttachmentID(1);
        SLObjectPrimInfo target = prim(12, 0f, 1f, 0f, identity());
        other.addChild(root);
        root.addChild(target);
        root.updateWorldMatrix(true);
        SLObjectPrimInfo source = prim(13, 0f, 0f, 0f, identity());
        source.updateWorldMatrix(true);
        PartSysData data = system(0f, PartSysData.PATTERN_EXPLODE,
                PartData.TARGET_POS);
        data.targetUUID = target.getId();
        emit(source, data, 1);
        Fixture fx = new Fixture(other, root, target, source);
        fx.step(0.05f, new LLVector3(0f, 0f, 0f));
        assertTrue(fx.sim.particles.size() > 0);
        SLParticleSim.Particle p = fx.sim.particles.get(0);
        assertEquals(11f, p.tgtX, EPS);
        assertEquals(11f, p.tgtY, EPS);
        assertEquals(10f, p.tgtZ, EPS);
    }

    @Test
    public void hudEmitterExcludedAndTombstoneOnAttachment()
            throws Exception {
        // HUD attachment: no source is created (fence), and the
        // resolver bails to legacy for a HUD target.
        SLObjectAvatarInfo avatar = avatar(true, 0f, 0f, 0f, identity());
        SLObjectPrimInfo hudRoot = prim(14, 0f, 0f, 0f, identity());
        hudRoot.setAttachmentID(35); // HUD Center
        SLObjectPrimInfo hudChild = prim(15, 0f, 0f, 0f, identity());
        avatar.addChild(hudRoot);
        hudRoot.addChild(hudChild);
        hudRoot.updateWorldMatrix(true);
        emit(hudChild, system(0f, PartSysData.PATTERN_EXPLODE, 0), 1);
        assertTrue(resolve(hudChild, new LLVector3(1f, 2f, 3f), null)
                == null);
        Fixture hudFx = new Fixture(avatar, hudRoot, hudChild);
        hudFx.step(0.05f, new LLVector3(1f, 2f, 3f));
        assertEquals(0, hudFx.sim.sourceCount());

        // 9.23 tombstone on a worn emitter: finite system
        // expires, does not resurrect from the carried block,
        // and a re-delivery (generation+1) plays again.
        SLObjectAvatarInfo wearer = avatar(false, 10f, 10f, 10f,
                identity());
        wearer.updateWorldMatrix(true);
        SLObjectPrimInfo root = prim(16, 1f, 0f, 0f, identity());
        root.setAttachmentID(1);
        SLObjectPrimInfo emitter = prim(17, 0f, 1f, 0f, identity());
        wearer.addChild(root);
        root.addChild(emitter);
        root.updateWorldMatrix(true);
        emit(emitter, system(1.0f, PartSysData.PATTERN_EXPLODE, 0), 1);
        Fixture fx = new Fixture(wearer, root, emitter);
        LLVector3 myAvi = new LLVector3(0f, 0f, 0f);
        fx.step(0.05f, myAvi);
        assertEquals(1, fx.sim.sourceCount());
        fx.stepSeconds(3.0f, myAvi);
        assertEquals(0, fx.sim.sourceCount());
        fx.stepSeconds(2.0f, myAvi);
        assertEquals("no resurrect", 0, fx.sim.sourceCount());
        emitter.particleBlockGeneration = 2;
        fx.step(0.05f, myAvi);
        assertEquals("gen+1 recreates", 1, fx.sim.sourceCount());
    }
}
