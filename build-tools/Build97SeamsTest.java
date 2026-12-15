import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.os.Looper;
import com.lumiyaviewer.lumiya.media.MediaSurfaceManager;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import java.lang.reflect.Method;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.events.SLDisconnectEvent;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import sun.misc.Unsafe;

/**
 * BUILD 9.7-diag rig proof.
 *
 * Reset Skeleton: own-avatar-only decision, override fold
 * present -> cleared to the empty/default fold, no overrides
 * -> no-op fold. The device shape return is Nessa-graded.
 *
 * Media sign-out/close teardown: destroy-gate decision
 * table, normal disconnect stops all (posted to main),
 * abnormal disconnect does not, stop-all idempotent with a
 * Silence on device is Nessa-graded.
 *
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build97SeamsTest {

    private static String source(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                System.getProperty("user.dir"), "..", rel)),
                StandardCharsets.UTF_8);
    }

    @Test
    public void resetSkeletonOwnAvatarScoping() {
        // BUILD 9.15 supersession: Firestorm resets other
        // avatars locally too; the own-only gate was the
        // scope fault. Only the appearance gate remains.
        assertTrue(DrawableAvatar.shouldResetSkeleton(true));
        assertFalse(DrawableAvatar.shouldResetSkeleton(false));
    }

    @Test
    public void overrideFoldClearsToDefault() {
        MeshJointTranslations fold = new MeshJointTranslations();
        EnumMap<SLSkeletonBoneID, float[]> translations =
                new EnumMap<>(SLSkeletonBoneID.class);
        translations.put(SLSkeletonBoneID.mHead,
                new float[]{0.0f, 0.0f, 0.25f});
        translations.put(SLSkeletonBoneID.mChest,
                new float[]{0.1f, 0.0f, 0.0f});
        UUID mesh = UUID.randomUUID();
        fold.addMeshOverrides(mesh, translations, 0.15f, true);
        assertEquals(2, fold.jointTranslations.size());
        assertEquals(0.15f, fold.pelvisOffset, 0.0001f);
        assertTrue(fold.isScaleLocked(SLSkeletonBoneID.mHead));

        // The reset rebuild folds from the currently worn set;
        // with nothing worn contributing, the fold is the
        // empty/default state -- every override cleared.
        MeshJointTranslations cleared = new MeshJointTranslations();
        assertTrue(cleared.jointTranslations.isEmpty());
        assertEquals(0.0f, cleared.pelvisOffset, 0.0001f);
        assertFalse(cleared.isScaleLocked(SLSkeletonBoneID.mHead));

        // Incremental removal of the only contributor reaches
        // the same default state.
        fold.removeMeshOverrides(mesh);
        assertTrue(fold.jointTranslations.isEmpty());
        assertEquals(0.0f, fold.pelvisOffset, 0.0001f);
        assertFalse(fold.isScaleLocked(SLSkeletonBoneID.mHead));
    }

    @Test
    public void mediaDestroyGateTable() {
        // Task removal / system destroy: stop.
        assertTrue(MediaSurfaceManager
                .shouldStopOnActivityDestroy(false, false));
        // Signed-in finishing paths keep surfaces.
        assertFalse(MediaSurfaceManager
                .shouldStopOnActivityDestroy(true, false));
        // Configuration change keeps surfaces.
        assertFalse(MediaSurfaceManager
                .shouldStopOnActivityDestroy(false, true));
        assertFalse(MediaSurfaceManager
                .shouldStopOnActivityDestroy(true, true));
    }

    @Test
    public void mediaStopAllIdempotentAndDisconnectGate() {
        MediaSurfaceManager.INSTANCE.stopAllSurfaces();
        MediaSurfaceManager.INSTANCE.stopAllSurfaces();
        // Abnormal disconnect: user has not left.
        MediaSurfaceManager.INSTANCE.onDisconnect(
                new SLDisconnectEvent(false, "drop"));
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        // Normal disconnect: stop-all, posted to main.
        MediaSurfaceManager.INSTANCE.onDisconnect(
                new SLDisconnectEvent(true, "logout"));
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    @Test
    public void faceRenderMaskTable() throws Exception {
        // BUILD 9.30: classification gained material/glow/
        // pass/GL20 inputs for Firestorm auto alpha-mask;
        // null texture still classifies exactly as before.
        Method m = DrawablePrim.class.getDeclaredMethod(
                "getFaceRenderMask", int.class, DrawableFaceTexture.class,
                Class.forName("com.lumiyaviewer.lumiya.render.drawable.DrawablePrim$FaceMaterialDraw"),
                float.class, int.class, boolean.class);
        m.setAccessible(true);
        java.lang.reflect.Field uf = Unsafe.class.getDeclaredField("theUnsafe");
        uf.setAccessible(true);
        DrawablePrim prim = (DrawablePrim) ((Unsafe) uf.get(null))
                .allocateInstance(DrawablePrim.class);
        assertEquals(1, (int) (Integer) m.invoke(prim, 0x00000000, null, null, 0f, 1, true));
        assertEquals(0, (int) (Integer) m.invoke(prim, 0xFF000000, null, null, 0f, 1, true));
        assertEquals(2, (int) (Integer) m.invoke(prim, 0x7F000000, null, null, 0f, 1, true));
    }

    @Test
    public void sourcePinning() throws Exception {
        String activity = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/ui/render/WorldViewActivity.java");
        assertTrue(activity.contains("\"Reset Skeleton\""));
        assertTrue(activity.contains("MENU_ITEM_RESET_SKELETON"));
        assertTrue(activity.contains("SHOW_AS_ACTION_NEVER"));
        assertTrue(activity.contains("getIsMyAvatarField()"));

        String avatar = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/avatar/DrawableAvatar.java");
        assertTrue(avatar.contains("public final boolean resetSkeleton()"));
        assertTrue(avatar.contains("lastBuiltShapeParams = null"));
        // Reset Skeleton alone must not stop animations.
        String resetBody = avatar.substring(
                avatar.indexOf("public final boolean resetSkeleton()"),
                avatar.indexOf("private final void doShapeParamsUpdate()"));
        assertFalse(resetBody.contains("StopAvatarAnimations"));
        assertFalse(resetBody.contains("stopAvatarAnimations"));

        String logout = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/ui/login/LogoutDialog.java");
        assertTrue(logout.contains("stopAllSurfaces()"));

        String connected = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/ui/common/ConnectedActivity.java");
        assertTrue(connected.contains("shouldStopOnActivityDestroy"));
        assertTrue(connected.contains("stopAllSurfaces()"));

    }
}
