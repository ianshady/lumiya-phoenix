import com.lumiyaviewer.lumiya.render.avatar.AnimationSkeletonData;
import com.lumiyaviewer.lumiya.slproto.avatar.AvatarPhysics;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBone;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.ui.render.RenderSettings;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/* BUILD 9.77 seams: avatar physics (Firestorm six motions).
 * Planted joint motion through the real integrator: bounce
 * lag direction per axis, settle to exact zero, toggle-off
 * (reset) exact zero, strength scaling, wearable MaxEffect
 * gating, CAV/default bone offset zero, and physics offset
 * composing even when a fitted-mesh position override is
 * active on the collision volume. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build977SeamsTest {

    private static final float[] IDENT = {
        1, 0, 0, 0, 1, 0, 0, 0, 1};
    private static final float DT = 1f / 30f;

    private static float[] pos(float x, float y, float z) {
        return new float[]{x, y, z};
    }

    /* Prime (first update stores joint positions, no step),
     * then one frame displaced by (dx,dy,dz) for both joints,
     * then hold still. Returns physics after the displaced
     * frame + holdFrames still frames. */
    private static AvatarPhysics planted(float dx, float dy, float dz,
            float strength, float[] wearable, int holdFrames) {
        AvatarPhysics ph = new AvatarPhysics();
        float[] chest = pos(0, 0, 1.4f);
        float[] pelvis = pos(0, 0, 1.0f);
        ph.update(DT, chest, IDENT, pelvis, IDENT, strength, wearable);
        chest = pos(dx, dy, 1.4f + dz);
        pelvis = pos(dx, dy, 1.0f + dz);
        ph.update(DT, chest, IDENT, pelvis, IDENT, strength, wearable);
        for (int i = 0; i < holdFrames; i++) {
            ph.update(DT, chest, IDENT, pelvis, IDENT, strength, wearable);
        }
        return ph;
    }

    private static void assertAllZero(AvatarPhysics ph) {
        for (int cv = 0; cv < 4; cv++) {
            assertEquals(0f, ph.offsetX(cv), 0f);
            assertEquals(0f, ph.offsetY(cv), 0f);
            assertEquals(0f, ph.offsetZ(cv), 0f);
        }
        assertFalse(ph.hasNonZeroOffsets());
    }

    @Test
    public void restAndStationaryAreExactZero() {
        AvatarPhysics ph = new AvatarPhysics();
        for (int m = 0; m < 6; m++) {
            assertEquals(0.5f, ph.position(m), 0f);
            assertEquals(0f, ph.velocity(m), 0f);
        }
        assertAllZero(ph);
        for (int i = 0; i < 90; i++) {
            ph.update(DT, pos(0, 0, 1.4f), IDENT, pos(0, 0, 1f), IDENT,
                    1f, null);
        }
        assertAllZero(ph);
        assertFalse(ph.isUnsettled());
    }

    @Test
    public void dropLagsUpThenSettlesToZero() {
        // Chest+pelvis drop 5 cm in one frame, then hold.
        AvatarPhysics ph = planted(0, 0, -0.05f, 1f, null, 2);
        // Breast UD: pecs lag up (+Z offset) while chest fell.
        assertTrue("pec z lag up: " + ph.offsetZ(AvatarPhysics.CV_LEFT_PEC),
                ph.offsetZ(AvatarPhysics.CV_LEFT_PEC) > 0.001f);
        assertEquals(ph.offsetZ(AvatarPhysics.CV_LEFT_PEC),
                ph.offsetZ(AvatarPhysics.CV_RIGHT_PEC), 0f);
        // Butt/belly UD: lag up too (+Z).
        assertTrue(ph.offsetZ(AvatarPhysics.CV_BUTT) > 0.001f);
        assertTrue(ph.offsetZ(AvatarPhysics.CV_BELLY) > 0.001f);
        assertTrue(ph.isUnsettled());
        // Hold still ~6 s: settles and snaps to exact zero.
        for (int i = 0; i < 180; i++) {
            ph.update(DT, pos(0, 0, 1.35f), IDENT, pos(0, 0, 0.95f),
                    IDENT, 1f, null);
        }
        assertAllZero(ph);
        assertFalse(ph.isUnsettled());
    }

    @Test
    public void swayAndCleavageDirections() {
        // Move left (+Y local) one frame: breast/butt sway lag
        // right (-Y offset), Firestorm direction (0,-1,0).
        AvatarPhysics sway = planted(0, 0.05f, 0, 1f, null, 2);
        assertTrue(sway.offsetY(AvatarPhysics.CV_LEFT_PEC) < -0.001f);
        assertTrue(sway.offsetY(AvatarPhysics.CV_BUTT) < -0.001f);
        // Move forward (+X local): cleavage axis (-1,0,0) drives
        // pecs outward (left +Y, right -Y), mirrored.
        AvatarPhysics fwd = planted(0.05f, 0, 0, 1f, null, 2);
        assertTrue(fwd.offsetY(AvatarPhysics.CV_LEFT_PEC) > 0.0005f);
        assertTrue(fwd.offsetY(AvatarPhysics.CV_RIGHT_PEC) < -0.0005f);
    }

    @Test
    public void toggleOffResetIsExactZero() {
        AvatarPhysics ph = planted(0, 0, -0.05f, 1f, null, 2);
        assertTrue(ph.hasNonZeroOffsets());
        ph.reset();
        assertAllZero(ph);
        for (int m = 0; m < 6; m++) {
            assertEquals(0.5f, ph.position(m), 0f);
            assertEquals(0f, ph.velocity(m), 0f);
        }
        assertFalse(ph.isUnsettled());
    }

    @Test
    public void strengthScalesSynthesizedEffect() {
        // No wearable: synthesized MaxEffect = 0.5 * scale.
        // Integrator state is MaxEffect-independent, so offsets
        // scale exactly with strength.
        AvatarPhysics low = planted(0, 0, -0.05f, 0.5f, null, 2);
        AvatarPhysics def = planted(0, 0, -0.05f, 1f, null, 2);
        AvatarPhysics high = planted(0, 0, -0.05f, 1.5f, null, 2);
        float z = def.offsetZ(AvatarPhysics.CV_LEFT_PEC);
        assertTrue(z > 0.001f);
        assertEquals(z * 0.5f, low.offsetZ(AvatarPhysics.CV_LEFT_PEC),
                1e-6f);
        assertEquals(z * 1.5f, high.offsetZ(AvatarPhysics.CV_LEFT_PEC),
                1e-6f);
        // Selector mapping: Off/Low/Default/High.
        assertEquals(0f, RenderSettings.physicsStrengthValue(0), 0f);
        assertEquals(0.5f, RenderSettings.physicsStrengthValue(1), 0f);
        assertEquals(1f, RenderSettings.physicsStrengthValue(2), 0f);
        assertEquals(1.5f, RenderSettings.physicsStrengthValue(3), 0f);
        assertEquals(2, RenderSettings.snapPhysicsStrength(99));
        assertEquals(2, RenderSettings.snapPhysicsStrength(-1));
    }

    @Test
    public void wearableMaxEffectGatesPerAxis() {
        // Wearable with only Breast UD Max_Effect (10003) = 2:
        // breast UD moves (scaled by strength), every other
        // axis stays exact zero -- no synthesis once any
        // wearable MaxEffect is non-zero.
        float[] wearable = new float[33];
        Arrays.fill(wearable, Float.NaN);
        wearable[10003 - 10000] = 2f;
        AvatarPhysics ph = planted(0, 0.05f, -0.05f, 1f, wearable, 2);
        assertTrue(ph.offsetZ(AvatarPhysics.CV_LEFT_PEC) > 0.001f);
        assertEquals(0f, ph.offsetY(AvatarPhysics.CV_LEFT_PEC), 0f);
        assertEquals(0f, ph.offsetZ(AvatarPhysics.CV_BUTT), 0f);
        assertEquals(0f, ph.offsetZ(AvatarPhysics.CV_BELLY), 0f);
        // Wearable MaxEffect 2 at strength 1 vs synthesized
        // 0.5: four times the default-strength offset.
        AvatarPhysics synth = planted(0, 0, -0.05f, 1f, null, 2);
        AvatarPhysics worn = planted(0, 0, -0.05f, 1f, wearable, 2);
        assertEquals(synth.offsetZ(AvatarPhysics.CV_LEFT_PEC) * 4f,
                worn.offsetZ(AvatarPhysics.CV_LEFT_PEC), 1e-5f);
    }

    @Test
    public void dtGapSkipsAndDoesNotSpike() {
        AvatarPhysics ph = new AvatarPhysics();
        ph.update(DT, pos(0, 0, 1.4f), IDENT, pos(0, 0, 1f), IDENT,
                1f, null);
        // Teleport-sized jump after a >1 s gap: skipped, zero.
        ph.update(2f, pos(50, 50, 1.4f), IDENT, pos(50, 50, 1f),
                IDENT, 1f, null);
        assertAllZero(ph);
        // Next normal frame at the new place: still zero
        // (kinematics were re-primed, no gap spike).
        ph.update(DT, pos(50, 50, 1.4f), IDENT, pos(50, 50, 1f),
                IDENT, 1f, null);
        assertAllZero(ph);
    }

    @Test
    public void boneOffsetDefaultsZeroAndComposesUnderOverride() {
        // CAV/linkset safety: a fresh bone (control avatars
        // never get an integrator) carries exact-zero physics.
        SLSkeletonBone pec = new SLSkeletonBone(
                SLSkeletonBoneID.LEFT_PEC,
                new LLVector3(0.119f, 0.082f, 0.042f),
                new LLVector3(0, 0, 0), null, null);
        assertEquals(0f, pec.getPhysicsOffsetX(), 0f);
        assertEquals(0f, pec.getPhysicsOffsetY(), 0f);
        assertEquals(0f, pec.getPhysicsOffsetZ(), 0f);

        // Parent mChest with the pec as its collision volume;
        // fitted-mesh override active on the pec; physics
        // offset must still compose (inside parent scale).
        SLSkeletonBone chest = new SLSkeletonBone(
                SLSkeletonBoneID.mChest,
                new LLVector3(0, 0, 0.2f), new LLVector3(0, 0, 0.2f),
                null, new SLSkeletonBone[]{pec});
        pec.setPositionOverride(new LLVector3(0.13f, 0.09f, 0.05f));
        AnimationSkeletonData data = new AnimationSkeletonData();
        float[] joint = new float[159 * 16];
        float[] jointWorld = new float[206 * 16];
        chest.updateGlobalPos(data, joint, jointWorld);
        pec.updateGlobalPos(data, joint, jointWorld);
        int slot = SLSkeletonBoneID.LEFT_PEC.ordinal() * 16;
        float baseY = jointWorld[slot + 13];
        float baseZ = jointWorld[slot + 14];
        pec.setPhysicsOffset(0f, 0.01f, -0.02f);
        pec.updateGlobalPos(data, joint, jointWorld);
        assertEquals(baseY + 0.01f, jointWorld[slot + 13], 1e-6f);
        assertEquals(baseZ - 0.02f, jointWorld[slot + 14], 1e-6f);
        pec.setPhysicsOffset(0f, 0f, 0f);
        pec.updateGlobalPos(data, joint, jointWorld);
        assertEquals(baseY, jointWorld[slot + 13], 0f);
        assertEquals(baseZ, jointWorld[slot + 14], 0f);
    }

    @Test
    public void wiringSourcePins() throws Exception {
        String drawable = read(
                "app/src/main/java/com/lumiyaviewer/lumiya/render/avatar/DrawableAvatar.java");
        // Integrator owned by DrawableAvatar only; animate gate
        // carries the physics-active term.
        assertTrue(drawable.contains("AvatarPhysics"));
        assertTrue(drawable.contains("isUnsettled()"));
        assertTrue(drawable.contains("avatarPhysicsEnabled"));
        String control = read(
                "app/src/main/java/com/lumiyaviewer/lumiya/render/animesh/ControlAvatar.java");
        assertFalse(control.contains("AvatarPhysics"));
        String appearance = read(
                "app/src/main/java/com/lumiyaviewer/lumiya/slproto/modules/SLAvatarAppearance.java");
        assertTrue(appearance.contains("WT_PHYSICS"));
        assertTrue(appearance.contains("publishOwnPhysicsParams"));
        String prefs = read("app/src/main/res/xml/preferences_3d.xml");
        assertTrue(prefs.contains("avatar_physics\""));
        assertTrue(prefs.contains("avatar_physics_strength"));
        assertFalse(prefs.contains("advanced_rendering\" android:dependency"));
    }

    private static String read(String rel) throws Exception {
        File f = new File("../" + rel);
        return new String(Files.readAllBytes(f.toPath()),
                StandardCharsets.UTF_8);
    }
}
