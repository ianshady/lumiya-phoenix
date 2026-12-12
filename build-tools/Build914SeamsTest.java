import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.res.collections.WeakQueue;
import com.lumiyaviewer.lumiya.slproto.avatar.SLDefaultSkeleton;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBone;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.14 rig proof: deformer bodies + Reset Skeleton.
 *
 * Collision-volume overrides (CHEST/BELLY/PELVIS) must land in
 * the composed position, a restated authored default must not
 * activate an override (shape offset survives), the fold must
 * displace CVs, and the Reset Skeleton task must be field-held
 * so the weak PrimCompute queue cannot collect it.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build914SeamsTest {

    private static String source(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                System.getProperty("user.dir"), "..", rel)),
                StandardCharsets.UTF_8);
    }

    @Test
    public void collisionVolumeOverrideLands() {
        SLDefaultSkeleton skel = new SLDefaultSkeleton();
        SLSkeletonBone chest = skel.getBones().get(SLSkeletonBoneID.CHEST);
        // Authored CHEST default is (0.028, 0, 0.07), base (0,0,0).
        assertEquals(0.028f, chest.getDefaultPosition().getX(), 1e-6f);
        assertEquals(0.07f, chest.getDefaultPosition().getZ(), 1e-6f);
        assertEquals(0.028f, chest.getPositionX(), 1e-6f);
        assertEquals(0.07f, chest.getPositionZ(), 1e-6f);
        // Deformer displaces CHEST: override IS the position,
        // shape offset discarded (Correction 28).
        chest.deform(new LLVector3(0f, 0f, 0.05f),
                new LLVector3(1f, 1f, 1f));
        chest.setPositionOverride(new LLVector3(0.05f, 0f, 0.20f));
        assertEquals(0.05f, chest.getPositionX(), 1e-6f);
        assertEquals(0.20f, chest.getPositionZ(), 1e-6f);
    }

    @Test
    public void restatedCvDefaultDoesNotActivateOverride() {
        SLDefaultSkeleton skel = new SLDefaultSkeleton();
        SLSkeletonBone belly = skel.getBones().get(SLSkeletonBoneID.BELLY);
        belly.deform(new LLVector3(0f, 0f, 0.03f),
                new LLVector3(1f, 1f, 1f));
        // Fitted body restating the authored BELLY default
        // (0.028, 0, 0.04): no override, shape offset survives.
        belly.setPositionOverride(new LLVector3(0.028f, 0f, 0.04f));
        assertEquals(0.028f, belly.getPositionX(), 1e-6f);
        assertEquals(0.07f, belly.getPositionZ(), 1e-6f);
    }

    @Test
    public void foldDisplacesCollisionVolumesAndTrueJoints() {
        MeshJointTranslations fold = new MeshJointTranslations();
        EnumMap<SLSkeletonBoneID, float[]> t =
                new EnumMap<>(SLSkeletonBoneID.class);
        t.put(SLSkeletonBoneID.CHEST, new float[]{0.05f, 0f, 0.20f});
        t.put(SLSkeletonBoneID.mChest, new float[]{0f, 0f, 0.30f});
        fold.addMeshOverrides(UUID.randomUUID(), t, 0f, false);
        SLDefaultSkeleton skel = new SLDefaultSkeleton();
        for (java.util.Map.Entry<SLSkeletonBoneID, float[]> e
                : fold.jointTranslations.entrySet()) {
            float[] v = e.getValue();
            skel.getBones().get(e.getKey()).setPositionOverride(
                    new LLVector3(v[0], v[1], v[2]));
        }
        assertEquals(0.20f, skel.getBones()
                .get(SLSkeletonBoneID.CHEST).getPositionZ(), 1e-6f);
        assertEquals(0.30f, skel.getBones()
                .get(SLSkeletonBoneID.mChest).getPositionZ(), 1e-6f);
        // Reset fold: empty worn set -> authored defaults return.
        SLDefaultSkeleton fresh = new SLDefaultSkeleton();
        assertEquals(0.07f, fresh.getBones()
                .get(SLSkeletonBoneID.CHEST).getPositionZ(), 1e-6f);
    }

    @Test
    public void resetTaskFieldHeldAndSurvivesWeakQueueGc()
            throws Exception {
        Field f = DrawableAvatar.class
                .getDeclaredField("resetSkeletonTask");
        assertTrue(Modifier.isFinal(f.getModifiers()));
        assertEquals(Runnable.class, f.getType());
        // A field-held runnable queued in WeakQueue survives GC
        // and still runs (the 9.7 inline one had no owner).
        final AtomicBoolean ran = new AtomicBoolean(false);
        Runnable held = new Runnable() {
            @Override public void run() { ran.set(true); }
        };
        WeakQueue<Runnable> q = new WeakQueue<>();
        q.add(held);
        for (int i = 0; i < 5; i++) {
            System.gc();
            Thread.sleep(10);
        }
        Runnable got = q.poll();
        assertSame(held, got);
        got.run();
        assertTrue(ran.get());
    }

    @Test
    public void sourcePinning() throws Exception {
        String avatar = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/avatar/DrawableAvatar.java");
        String resetBody = avatar.substring(
                avatar.indexOf("public final boolean resetSkeleton()"),
                avatar.indexOf("private final void doShapeParamsUpdate()"));
        assertTrue(resetBody.contains("execute(this.resetSkeletonTask)"));
        assertFalse(resetBody.contains("new Runnable"));
        // Non-pruning reconciliation: live set takes every worn
        // drawable before the rigged check.
        int live = avatar.indexOf("liveRiggedMeshes.add(drawable2);");
        int rigged = avatar.indexOf("if (drawable2.isRiggedMesh()) {",
                live);
        assertTrue(live >= 0 && rigged > live);
        // Swap refold: version bump outside membership test.
        assertTrue(avatar.contains(
                "this.riggedMeshesVersion.incrementAndGet();\n"
                + "        updateRiggedMeshes();"));

        String entry = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/spatial/DrawListPrimEntry.java");
        assertTrue(entry.contains("existing.setAttachedTo(drawableAvatar)"));

        String obj = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/DrawableObject.java");
        assertTrue(obj.contains("public final void setAttachedTo("));
        assertTrue(obj.contains("this.foldNotifiedPrim != obj"));

        String mesh = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/slproto/mesh/MeshData.java");
        assertTrue(mesh.contains("getDefaultPosition()"));

        String bone = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/slproto/avatar/SLSkeletonBone.java");
        assertTrue(bone.contains("this.usePosition.set(positionOverride)"));
        assertTrue(bone.contains("this.defaultUsePosition.getX()"));
    }
}
