import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.DiagLog;
import com.lumiyaviewer.lumiya.render.DiagAnim;
import com.lumiyaviewer.lumiya.render.DiagGeom;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.res.executors.PrimComputeExecutor;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 67 rig proof for the two new staging instruments
 * (pelvis-anchor-audit.md S15):
 *
 * (1) The GEOM palette-content key term. A fixture control
 * avatar whose palette sits at the admitted anchor earns its
 * first GEOM line; an unchanged redraw is gated out; the
 * palette then falls to bind -- branch, attachment, skeleton
 * identity and reconcile version all untouched, ONLY the
 * anchor joint's world translation moves -- and a fresh GEOM
 * line is forced, carrying the fallen anchor. This is the
 * emission build 66's session C could not produce.
 *
 * (2) The ANIM stream census. One control avatar reads three
 * ways across the test: never signalled (a positive baseline
 * line, sig=- run=-), signalled and consumed (sig and run both
 * name the animation; the rig never loads its data, so run
 * states it :nodata -- consumed, not started), and signalled
 * but never consumed (the signal is stored on an unflagged
 * child volume the consumption union never visits: sig names
 * it, run never does).
 *
 * Fixtures reuse GeomProbeTest's and AnimeshControlAvatarTest's
 * builders, as DiagWornProbeTest does.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class DiagPaletteAnimProbeTest {

    @Before
    public void setUp() {
        DiagLog.diagSetWriterEnabled$app_debug(true);
        DiagLog.diagMirrorClear$app_debug();
        DiagGeom.diagGeomReset$app_debug();
        DiagAnim.diagAnimReset$app_debug();
    }

    @After
    public void tearDown() {
        PrimComputeExecutor.getInstance().resume();
        ControlAvatars.clearAll();
    }

    // ---------------- (1) palette-content key term ----------------

    @Test
    public void paletteFallForcesGeomEmission() throws Exception {
        SLObjectPrimInfo root = new SLObjectPrimInfo();
        root.ApplyObjectUpdate(GeomProbeTest.fullUpdate(UUID.randomUUID(), 7101, 0, 1));
        ControlAvatar cav = new ControlAvatar(root);
        AvatarSkeleton skel = cav.getSkeleton();
        assertNotNull("the skeleton exists at creation", skel);
        Method compose = ControlAvatar.class.getDeclaredMethod("composeSkeleton",
                AvatarSkeleton.class,
                com.lumiyaviewer.lumiya.render.avatar.AvatarAnimationList.class);
        compose.setAccessible(true);
        compose.invoke(cav, skel, null);

        float[] model = (float[]) GeomProbeTest.getField(cav, ControlAvatar.class, "modelMatrix");
        android.opengl.Matrix.setIdentityM(model, 0);
        GeomProbeTest.setField(cav, ControlAvatar.class, "diagGeomBranch", "attached");
        GeomProbeTest.setField(cav, ControlAvatar.class, "diagGeomAttachId", Integer.valueOf(10));
        GeomProbeTest.setField(cav, ControlAvatar.class, "diagGeomHostAnchor",
                new float[]{-0.068f, -0.010f, 0.274f});

        MeshData md = GeomProbeTest.geomMeshData(UUID.randomUUID(), 1.067f, false);
        DrawableObject drawable = GeomProbeTest.riggedDrawable(GeomProbeTest.primInfo(7102), md);

        Method draw = ControlAvatar.class.getDeclaredMethod("diagGeomDraw$app_debug",
                AvatarSkeleton.class, DrawableObject.class, boolean.class);
        draw.setAccessible(true);

        float[] jwm = skel.getJointWorldMatrix();
        int pb = SLSkeletonBoneID.mPelvis.ordinal() * 16;

        // The palette at the admitted anchor (Kathryn's winner,
        // (-0.078, 0, 0.167)): the first draw emits, and the line
        // states the quantised palette term that gated it.
        jwm[pb + 12] = -0.078f;
        jwm[pb + 13] = 0.0f;
        jwm[pb + 14] = 0.167f;
        draw.invoke(cav, skel, drawable, true);
        List<String> hist = DiagGeom.diagGeomHistory$app_debug();
        assertEquals("the first sample emits", 1, hist.size());
        String l1 = hist.get(0);
        assertTrue("line 1 carries the palette term: " + l1, l1.contains(" pkey=-8,0,17"));
        GeomProbeTest.assertVecNear("line 1 ajw", GeomProbeTest.vec(l1, "ajw"),
                -0.078f, 0.0f, 0.167f, 0.002f);
        GeomProbeTest.assertVecNear("line 1 vland", GeomProbeTest.vec(l1, "vland"),
                -0.078f, 0.0f, 0.167f, 0.002f);

        // An unchanged redraw is gated out, as before.
        draw.invoke(cav, skel, drawable, true);
        assertEquals("unchanged redraw gated", 1, DiagGeom.diagGeomHistory$app_debug().size());

        // THE BIND FALL: branch, attachment, skeleton identity
        // and reconcile version all stand still; only the anchor
        // joint's world translation moves, to bind (0,0,1.067).
        jwm[pb + 12] = 0.0f;
        jwm[pb + 13] = 0.0f;
        jwm[pb + 14] = 1.067f;
        draw.invoke(cav, skel, drawable, true);
        assertEquals("the fall inside the interval is debounced, not consumed",
                1, DiagGeom.diagGeomHistory$app_debug().size());
        Thread.sleep(1100);
        draw.invoke(cav, skel, drawable, true);
        hist = DiagGeom.diagGeomHistory$app_debug();
        assertEquals("the palette fall forces a fresh GEOM line", 2, hist.size());
        String l2 = hist.get(1);
        assertTrue("line 2 is the same root on the same branch: " + l2,
                l2.contains(" branch=attached") && l2.contains(" root=" + root.getId()));
        assertTrue("line 2 carries the fallen palette term: " + l2, l2.contains(" pkey=0,0,107"));
        GeomProbeTest.assertVecNear("line 2 ajw", GeomProbeTest.vec(l2, "ajw"),
                0.0f, 0.0f, 1.067f, 0.002f);
        GeomProbeTest.assertVecNear("line 2 vland", GeomProbeTest.vec(l2, "vland"),
                0.0f, 0.0f, 1.067f, 0.002f);
        System.out.println("PALETTE (build 67) bind fall forces GEOM emission OK");
    }

    // ---------------- (2) ANIM stream census ----------------

    @Test
    public void animStreamReadings() throws Exception {
        SLObjectPrimInfo root = AnimeshControlAvatarTest.flaggedPrim(7201, 1);
        SLObjectPrimInfo plainChild = AnimeshControlAvatarTest.flaggedPrim(7202, 0);
        root.getTreeNode().addChild(plainChild.getTreeNode());
        ControlAvatar cav = new ControlAvatar(root);

        Method poll = ControlAvatar.class.getDeclaredMethod("maybeUpdateAnimations");
        poll.setAccessible(true);

        // Never signalled: the baseline is a positive line.
        poll.invoke(cav);
        List<String> hist = DiagAnim.diagAnimHistory$app_debug();
        assertEquals("the baseline emits", 1, hist.size());
        String l1 = hist.get(0);
        assertTrue("baseline names the root: " + l1, l1.contains(" root=" + root.getId()));
        assertTrue("baseline is never-signalled: " + l1, l1.contains(" sig=-"));
        assertTrue("baseline consumed nothing: " + l1, l1.contains(" run=-"));
        assertTrue("baseline not playing: " + l1, l1.contains(" playing=0"));

        // An unchanged poll says nothing new.
        poll.invoke(cav);
        assertEquals("unchanged poll silent", 1, DiagAnim.diagAnimHistory$app_debug().size());

        // Signalled and consumed. The rig never loads the
        // animation's data (a random asset ID), so the consumed
        // entry must read :nodata -- consumed, not started.
        UUID animX = UUID.randomUUID();
        root.ApplyObjectAnimation(AnimeshControlAvatarTest.animMsg(
                root.getId(), new UUID[]{animX}, new int[]{7}));
        poll.invoke(cav);
        Thread.sleep(1100);
        poll.invoke(cav);
        hist = DiagAnim.diagAnimHistory$app_debug();
        assertEquals("the consumption transition emits", 2, hist.size());
        String l2 = hist.get(1);
        assertTrue("sig names the delivered animation: " + l2,
                l2.contains(" sig=" + animX + ":7"));
        assertTrue("run names it consumed-but-not-started: " + l2,
                l2.contains(" run=" + animX + ":7:nodata"));
        assertTrue("playing: " + l2, l2.contains(" playing=1"));

        // Signalled, never consumed: the signal is stored on the
        // unflagged child, which the consumption union never
        // visits. sig must name it; run must never gain it.
        UUID animY = UUID.randomUUID();
        plainChild.ApplyObjectAnimation(AnimeshControlAvatarTest.animMsg(
                plainChild.getId(), new UUID[]{animY}, new int[]{3}));
        poll.invoke(cav);
        Thread.sleep(1100);
        poll.invoke(cav);
        hist = DiagAnim.diagAnimHistory$app_debug();
        assertEquals("the stored-but-unconsumed signal emits", 3, hist.size());
        String l3 = hist.get(2);
        assertTrue("sig names the stored signal: " + l3, l3.contains(animY + ":3"));
        String runPart = l3.substring(l3.indexOf(" run=") + 5);
        assertTrue("run never gains the unconsumed signal: " + l3, !runPart.contains(animY.toString()));
        assertTrue("run still carries the consumed one: " + l3, runPart.contains(animX.toString()));
        System.out.println("ANIM (build 67) stream readings OK");
    }
}
