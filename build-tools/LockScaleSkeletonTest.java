import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

import com.lumiyaviewer.lumiya.render.avatar.AvatarShapeParams;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAvatarParams;
import com.lumiyaviewer.lumiya.slproto.avatar.SLDefaultSkeleton;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBone;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;

/**
 * BUILD 47 (F1) -- lock-scale at the skeleton deform level
 * (census-vs-build46-audit.md).
 *
 * Firestorm: a joint with an active attachment scale override
 * (registered by a lock_scale_if_joint_position mesh that
 * position-overrides it) deforms at the joint's DEFAULT scale --
 * LLJoint::updateScale replaces the shape-driven scale with the
 * winning override, and the only value ever registered is the
 * default scale. Lumiya had no such channel at all: AvatarSkeleton
 * applied the shape-accumulated scale to every bone.
 *
 * This fixture scans the real shape-param table for a param that
 * scales a joint, drives it to an extreme, and builds three
 * skeletons from the SAME shape bytes:
 *   (a) no overrides        -- the joint takes the shape scale;
 *   (b) flagged override    -- the joint deforms at scale (1,1,1)
 *                              (Lumiya's bones carry no authored
 *                              non-unit default scale) while its
 *                              position override still applies;
 *   (c) unflagged override  -- the joint takes the shape scale
 *                              again: the FLAG, not the override,
 *                              causes the lock.
 *
 * Shape-rig gate: AvatarSkeleton construction needs the real
 * avatar asset set (like ShapeAnimCompositionHarnessTest).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class LockScaleSkeletonTest {

    private static final UUID MESH = UUID.fromString("33333333-3333-3333-3333-333333333333");

    private static int byteForValue(SLAvatarParams.ParamSet ps, float value) {
        SLAvatarParams.AvatarParam p = ps.params.get(0);
        int b = Math.round((value - p.minValue) / (p.maxValue - p.minValue) * 255.0f);
        return Math.max(0, Math.min(255, b));
    }

    private static int[] defaultBytes() {
        int[] bytes = new int[SLAvatarParams.paramDefs.length];
        for (int j = 0; j < bytes.length; j++) {
            SLAvatarParams.ParamSet ps = SLAvatarParams.paramDefs[j];
            if (ps == null || ps.params.isEmpty()) {
                bytes[j] = 0;
            } else {
                bytes[j] = byteForValue(ps, ps.params.get(0).defValue);
            }
        }
        return bytes;
    }

    private static AvatarSkeleton build(int[] bytes, MeshJointTranslations translations) {
        org.robolectric.RuntimeEnvironment.getApplication();
        return new AvatarSkeleton(AvatarShapeParams.create(null, bytes), translations, false);
    }

    private static float[] scaleOf(AvatarSkeleton skel, SLSkeletonBoneID joint) {
        SLSkeletonBone bone = skel.getBones().get(joint);
        assertNotNull("bone present: " + joint, bone);
        return new float[]{bone.getScaleX(), bone.getScaleY(), bone.getScaleZ()};
    }

    private static float scaleDeviation(float[] s) {
        return Math.max(Math.abs(s[0] - 1f), Math.max(Math.abs(s[1] - 1f), Math.abs(s[2] - 1f)));
    }

    @Test
    public void lockedJointDeformsAtDefaultScale() {
        // Scan the production param table for a (param, joint) pair
        // whose skeleton-param definition carries a non-zero scale.
        int paramIndex = -1;
        SLSkeletonBoneID joint = null;
        outer:
        for (int j = 0; j < SLAvatarParams.paramDefs.length; j++) {
            SLAvatarParams.ParamSet ps = SLAvatarParams.paramDefs[j];
            if (ps == null || ps.params.isEmpty()) {
                continue;
            }
            for (SLAvatarParams.AvatarParam p : ps.params) {
                if (p.skeletonParams == null) {
                    continue;
                }
                for (Map.Entry<SLSkeletonBoneID, SLAvatarParams.SkeletonParamDefinition> e
                        : p.skeletonParams.entrySet()) {
                    if (e.getValue().scale != null
                            && (e.getValue().scale.x != 0f
                            || e.getValue().scale.y != 0f
                            || e.getValue().scale.z != 0f)) {
                        paramIndex = j;
                        joint = e.getKey();
                        break outer;
                    }
                }
            }
        }
        assertTrue("fixture: a scale-bearing skeleton param exists", paramIndex >= 0);
        System.out.println("LOCKSCALE skeleton fixture: param " + paramIndex + " scales " + joint);

        // Pick the extreme byte that moves the joint's scale most
        // in an override-free skeleton (fixture must be meaningful).
        int chosenByte = -1;
        float[] unlockedScale = null;
        for (int extreme : new int[]{0, 255}) {
            int[] bytes = defaultBytes();
            bytes[paramIndex] = extreme;
            float[] s = scaleOf(build(bytes, new MeshJointTranslations()), joint);
            if (unlockedScale == null || scaleDeviation(s) > scaleDeviation(unlockedScale)) {
                unlockedScale = s;
                chosenByte = extreme;
            }
        }
        assertTrue("fixture: extreme shape byte moves the joint scale, dev="
                        + scaleDeviation(unlockedScale),
                scaleDeviation(unlockedScale) > 1e-3f);

        int[] bytes = defaultBytes();
        bytes[paramIndex] = chosenByte;

        // The override: the joint's default position + 5 cm on x
        // (comfortably above the 0.1 mm admission threshold).
        LLVector3 def = new SLDefaultSkeleton().getBones().get(joint).getBasePosition();
        float[] override = new float[]{def.getX() + 0.05f, def.getY(), def.getZ()};
        Map<SLSkeletonBoneID, float[]> translations = new EnumMap<>(SLSkeletonBoneID.class);
        translations.put(joint, override);

        // (b) flagged: scale locked to default, position override live.
        MeshJointTranslations flagged = new MeshJointTranslations();
        flagged.addMeshOverrides(MESH, translations, 0f, true);
        AvatarSkeleton skelLocked = build(bytes, flagged);
        float[] lockedScale = scaleOf(skelLocked, joint);
        assertEquals("locked scale x", 1f, lockedScale[0], 1e-6f);
        assertEquals("locked scale y", 1f, lockedScale[1], 1e-6f);
        assertEquals("locked scale z", 1f, lockedScale[2], 1e-6f);
        LLVector3 lockedBase = skelLocked.getBones().get(joint).getBasePosition();
        assertEquals("position override still applies (x)", override[0], lockedBase.getX(), 1e-5f);
        assertEquals("position override still applies (y)", override[1], lockedBase.getY(), 1e-5f);
        assertEquals("position override still applies (z)", override[2], lockedBase.getZ(), 1e-5f);

        // (c) unflagged: same override, no flag -> shape scale rules.
        MeshJointTranslations unflagged = new MeshJointTranslations();
        unflagged.addMeshOverrides(MESH, translations, 0f, false);
        AvatarSkeleton skelUnflagged = build(bytes, unflagged);
        float[] unflaggedScale = scaleOf(skelUnflagged, joint);
        assertEquals("unflagged scale x == shape scale", unlockedScale[0], unflaggedScale[0], 1e-5f);
        assertEquals("unflagged scale y == shape scale", unlockedScale[1], unflaggedScale[1], 1e-5f);
        assertEquals("unflagged scale z == shape scale", unlockedScale[2], unflaggedScale[2], 1e-5f);
        LLVector3 unflaggedBase = skelUnflagged.getBones().get(joint).getBasePosition();
        assertEquals("unflagged position override applies (x)", override[0], unflaggedBase.getX(), 1e-5f);

        System.out.println("LOCKSCALE skeleton: joint " + joint + " shape scale ("
                + unlockedScale[0] + "," + unlockedScale[1] + "," + unlockedScale[2]
                + ") -> locked (1,1,1), position override intact");
    }
}
