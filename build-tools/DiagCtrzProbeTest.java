import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.DiagLog;
import com.lumiyaviewer.lumiya.render.DiagCtrz;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 7.5-DIAG rig proof for the CTRZ centre-Z sampler
 * (centre-z-diag-spec.md, pelvis-anchor-audit.md S20.5). The
 * device-side gathering lives in ControlAvatar's call site and
 * needs a live scene; what the rig can and must prove here is
 * the instrument itself:
 *
 * (1) The fold stash: a recorded mPelvis entry reads back
 *     verbatim for the skeleton it was recorded against, is
 *     isolated from later mutation of the accumulator's array
 *     (the note clones), and a null entry / unknown skeleton
 *     reads as "no override".
 * (2) The rate gate: first sample for a control avatar passes,
 *     an immediate second is refused, a different control
 *     avatar passes, the global per-second cap refuses the
 *     seventh distinct control avatar inside one window, and
 *     a reset re-arms the gate.
 * (3) The emission format: one sample lands in the DiagLog
 *     mirror as exactly the spec's four lines, with the
 *     override rendered as a tuple when present and as "none"
 *     when absent.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class DiagCtrzProbeTest {

    @Before
    public void setUp() {
        DiagLog.diagSetWriterEnabled$app_debug(false);
        DiagLog.diagMirrorClear$app_debug();
        DiagCtrz.diagCtrzReset$app_debug();
    }

    @Test
    public void foldStashRecordsClonesAndAbsence() {
        Object skelA = new Object();
        Object skelB = new Object();
        float[] entry = new float[]{-0.078f, 0.0f, 0.167f};
        DiagCtrz.noteFold$app_debug(skelA, entry);
        entry[2] = 9.0f; // the accumulator's array is reused/mutated later
        float[] read = DiagCtrz.foldPelvis$app_debug(skelA);
        assertEquals(3, read.length);
        assertEquals(-0.078f, read[0], 0.0f);
        assertEquals(0.167f, read[2], 0.0f);
        DiagCtrz.noteFold$app_debug(skelB, null);
        assertNull(DiagCtrz.foldPelvis$app_debug(skelB));
        assertNull(DiagCtrz.foldPelvis$app_debug(new Object()));
        assertNull(DiagCtrz.foldPelvis$app_debug(null));
    }

    @Test
    public void gateCapsPerCavAndGlobally() {
        Object cav1 = new Object();
        Object cav2 = new Object();
        assertTrue(DiagCtrz.gate$app_debug(cav1));
        assertFalse("same CAV inside its second must be refused",
                DiagCtrz.gate$app_debug(cav1));
        assertTrue(DiagCtrz.gate$app_debug(cav2));
        // cav1 + cav2 + four more distinct CAVs = the global cap of 6.
        for (int i = 0; i < 4; i++) {
            assertTrue(DiagCtrz.gate$app_debug(new Object()));
        }
        assertFalse("seventh sample inside one second must be refused",
                DiagCtrz.gate$app_debug(new Object()));
        assertEquals(6, DiagCtrz.diagCtrzEmitted$app_debug());
        DiagCtrz.diagCtrzReset$app_debug();
        assertTrue("reset re-arms the gate", DiagCtrz.gate$app_debug(cav1));
    }

    @Test
    public void emitFormatsTheSpecLines() {
        float[] model = new float[16];
        model[12] = 1.0f;
        model[13] = 2.0f;
        model[14] = 3.0f;
        DiagCtrz.emit$app_debug("host-uuid", "cav-uuid", model,
                new float[]{-0.078f, 0.0f, 0.167f},
                0.167f, 0.467f, 0.3f, 1.0f, 1, 123.5f);
        DiagCtrz.emit$app_debug("host-uuid", "cav-uuid", model, null,
                1.067f, 1.067f, 0.0f, 0.0f, 0, 123.5f);
        List<String> mirror = DiagLog.diagMirror$app_debug();
        assertEquals(8, mirror.size());
        assertEquals("CTRZ host=host-uuid point=40 model_t=(1.0000,2.0000,3.0000)",
                mirror.get(0));
        assertEquals("CTRZ cav=cav-uuid override=(-0.0780,0.0000,0.1670)",
                mirror.get(1));
        assertEquals("CTRZ cav=cav-uuid bind_root_z=0.1670 posed_root_z=0.4670"
                + " anim_offset_z=0.3000 anim_w=1.0000 anim_playing=1",
                mirror.get(2));
        assertEquals("CTRZ wearer_ground_z=123.5000", mirror.get(3));
        assertEquals("CTRZ cav=cav-uuid override=none", mirror.get(5));
        assertEquals("CTRZ cav=cav-uuid bind_root_z=1.0670 posed_root_z=1.0670"
                + " anim_offset_z=0.0000 anim_w=0.0000 anim_playing=0",
                mirror.get(6));
        assertEquals(mirror, DiagCtrz.diagCtrzHistory$app_debug());
    }
}
