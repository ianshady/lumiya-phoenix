import org.junit.Test;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.render.StagedMaterialCache;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAttachments;
import com.lumiyaviewer.lumiya.render.spatial.DrawList;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/* BUILD 9.112 draw/materials seams: F1 narrowed staged
 * cache, F3-lite/F4 primitive sorts (output identity vs
 * the pre-9.112 boxed algorithms), glTF re-ask timer
 * seams + diff-register, PBR selection predicate (9.113: background sweep deleted). */
public class Build9112DrawSeamsTest {
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }

    /* ---- F1 staged cache ---- */

    @Test public void stagedRepeatSkipsAndChangeRestages() {
        StagedMaterialCache c = new StagedMaterialCache();
        Object prog = new Object();
        c.begin(prog, 7);
        assertTrue(c.stage1f(StagedMaterialCache.F_ALPHA_CUTOFF, 0.33f));
        assertFalse(c.stage1f(StagedMaterialCache.F_ALPHA_CUTOFF, 0.33f));
        // pass1 -> pass2 cutoff/floor transition restages
        assertTrue(c.stage1f(StagedMaterialCache.F_ALPHA_CUTOFF, -1.0f));
        assertFalse(c.stage1f(StagedMaterialCache.F_ALPHA_CUTOFF, -1.0f));
        assertTrue(c.stage1f(StagedMaterialCache.F_ALPHA_FLOOR, 0.1f));
        assertTrue(c.stage1f(StagedMaterialCache.F_ALPHA_FLOOR, 0.004f));
        assertTrue(c.stage1i(StagedMaterialCache.I_MAT_MODE, 2));
        assertFalse(c.stage1i(StagedMaterialCache.I_MAT_MODE, 2));
        assertTrue(c.stage1i(StagedMaterialCache.I_MAT_MODE, 1));
        assertTrue(c.stage3f(StagedMaterialCache.V3_CAMERA, 1, 2, 3));
        assertFalse(c.stage3f(StagedMaterialCache.V3_CAMERA, 1, 2, 3));
        assertTrue(c.stage3f(StagedMaterialCache.V3_CAMERA, 1, 2, 4));
    }

    @Test public void stagedNaNNeverHits() {
        StagedMaterialCache c = new StagedMaterialCache();
        c.begin(new Object(), 1);
        assertTrue(c.stage1f(StagedMaterialCache.F_GLOW, Float.NaN));
        assertTrue(c.stage1f(StagedMaterialCache.F_GLOW, Float.NaN));
        float[] m = new float[16];
        m[0] = Float.NaN;
        assertTrue(c.stageMatrix(StagedMaterialCache.M_TEX, m, 0));
        assertTrue(c.stageMatrix(StagedMaterialCache.M_TEX, m, 0));
    }

    @Test public void stagedProgramFrameAndInvalidateReset() {
        StagedMaterialCache c = new StagedMaterialCache();
        Object a = new Object(), b = new Object();
        assertTrue(c.beginVColor(a, 5, 1, 0, 0, 1));
        assertFalse(c.beginVColor(a, 5, 1, 0, 0, 1));
        // program switch: same colour must restage
        assertTrue(c.beginVColor(b, 5, 1, 0, 0, 1));
        assertFalse(c.beginVColor(b, 5, 1, 0, 0, 1));
        // frame change restages
        assertTrue(c.beginVColor(b, 6, 1, 0, 0, 1));
        // explicit invalidate (pass3/highlight/terrain/init)
        c.invalidate();
        assertTrue(c.beginVColor(b, 6, 1, 0, 0, 1));
        assertTrue(c.stage1i(StagedMaterialCache.I_MAT_MODE, 2));
        c.begin(a, 6);
        assertTrue(c.stage1i(StagedMaterialCache.I_MAT_MODE, 2));
    }

    @Test public void stagedMatrixCompareWithOffset() {
        StagedMaterialCache c = new StagedMaterialCache();
        c.begin(new Object(), 1);
        float[] buf = new float[32];
        for (int i = 0; i < 16; i++) buf[16 + i] = i;
        assertTrue(c.stageMatrix(StagedMaterialCache.M_MR, buf, 16));
        float[] same = Arrays.copyOfRange(buf, 16, 32);
        assertFalse(c.stageMatrix(StagedMaterialCache.M_MR, same, 0));
        same[15] = 99;
        assertTrue(c.stageMatrix(StagedMaterialCache.M_MR, same, 0));
        // a different slot is independent
        assertTrue(c.stageMatrix(StagedMaterialCache.M_NORMAL, same, 0));
        assertFalse(c.stageMatrix(StagedMaterialCache.M_NORMAL, same, 0));
    }

    @Test public void stagedDynamicOnlyCountZeroCached() {
        StagedMaterialCache c = new StagedMaterialCache();
        c.begin(new Object(), 1);
        assertTrue(c.stageDynamic(0, false));
        assertFalse(c.stageDynamic(0, false));
        // count>0 / shadow always stage and clear the entry
        assertTrue(c.stageDynamic(3, false));
        assertTrue(c.stageDynamic(3, false));
        assertTrue(c.stageDynamic(0, false));
        assertFalse(c.stageDynamic(0, false));
        assertTrue(c.stageDynamic(0, true));
        assertTrue(c.stageDynamic(0, false));
    }

    @Test public void stagedBindSameHolderUnitFrameOnly() {
        StagedMaterialCache c = new StagedMaterialCache();
        Object h1 = new Object(), h2 = new Object();
        c.begin(new Object(), 10);
        assertEquals(-1, c.bindLookup(1, h1, 10));
        c.bindRecord(1, h1, 10, true);
        assertEquals(1, c.bindLookup(1, h1, 10));
        // different holder / unit / frame all miss
        assertEquals(-1, c.bindLookup(1, h2, 10));
        assertEquals(-1, c.bindLookup(2, h1, 10));
        assertEquals(-1, c.bindLookup(1, h1, 11));
        // recorded unbound result is reused too
        c.bindRecord(2, h1, 10, false);
        assertEquals(0, c.bindLookup(2, h1, 10));
        // another holder on the unit overwrites the slot
        c.bindRecord(1, h2, 10, true);
        assertEquals(-1, c.bindLookup(1, h1, 10));
        assertEquals(1, c.bindLookup(1, h2, 10));
        // invalidate drops binds
        c.invalidate();
        assertEquals(-1, c.bindLookup(1, h2, 10));
    }

    /* ---- F3-lite / F4 sort identity ---- */

    private static int[] refPass2OrderByRoot(int[] roots) {
        Integer[] idx = new Integer[roots.length];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) ->
                Integer.compare(roots[b], roots[a]));
        int[] order = new int[idx.length];
        for (int i = 0; i < idx.length; i++) order[i] = idx[i];
        return order;
    }

    @Test public void pass2OrderIdentity() {
        Random r = new Random(9112);
        for (int trial = 0; trial < 200; trial++) {
            int n = r.nextInt(40);
            int[] roots = new int[n];
            for (int i = 0; i < n; i++) roots[i] = r.nextInt(6);
            assertArrayEquals(refPass2OrderByRoot(roots),
                    DrawableAttachments.pass2OrderByRoot(roots));
        }
        assertArrayEquals(new int[0],
                DrawableAttachments.pass2OrderByRoot(new int[0]));
        assertArrayEquals(new int[]{2, 0, 1},
                DrawableAttachments.pass2OrderByRoot(
                        new int[]{1, 1, 5}));
    }

    private static int[] refAlphaOrder(float[] distSq,
            int[] renderPasses) {
        int n = distSq == null ? 0 : distSq.length;
        Integer[] idx = new Integer[n];
        int m = 0;
        for (int i = 0; i < n; i++) {
            if (renderPasses != null && i < renderPasses.length
                    && (renderPasses[i] & 2) != 0) {
                idx[m++] = i;
            }
        }
        Arrays.sort(idx, 0, m, (a, b) -> {
            int c = Float.compare(distSq[b], distSq[a]);
            return c != 0 ? c : Integer.compare(b, a);
        });
        int[] order = new int[m];
        for (int i = 0; i < m; i++) order[i] = idx[i];
        return order;
    }

    @Test public void alphaOrderIdentity() {
        Random r = new Random(112);
        float[] specials = {Float.NaN, -0.0f, 0.0f,
                Float.POSITIVE_INFINITY,
                Float.NEGATIVE_INFINITY, 1.0f, 1.0f, -5.0f};
        for (int trial = 0; trial < 200; trial++) {
            int n = r.nextInt(50);
            float[] d = new float[n];
            int[] p = new int[n];
            for (int i = 0; i < n; i++) {
                d[i] = r.nextBoolean()
                        ? specials[r.nextInt(specials.length)]
                        : r.nextFloat() * 100;
                p[i] = r.nextInt(4);
            }
            assertArrayEquals(refAlphaOrder(d, p),
                    DrawList.alphaOrderFromDistances(d, p));
        }
        assertArrayEquals(new int[0],
                DrawList.alphaOrderFromDistances(null, null));
        assertArrayEquals(new int[0],
                DrawList.alphaOrderFromDistances(
                        new float[]{1, 2}, null));
    }

    /* ---- glTF re-ask ---- */

    @Test public void gltfReaskDelayAndNotifyGate() {
        assertEquals(60000L, GLTFMaterialStore.failedTtlMs(0));
        assertEquals(120000L, GLTFMaterialStore.failedTtlMs(1));
        assertEquals(240000L, GLTFMaterialStore.failedTtlMs(2));
        assertEquals(480000L, GLTFMaterialStore.failedTtlMs(3));
        assertEquals(600000L, GLTFMaterialStore.failedTtlMs(4));
        assertEquals(600000L, GLTFMaterialStore.failedTtlMs(9));
        for (int cycle = 0; cycle < 6; cycle++) {
            // timer never fires before the gate opens
            assertTrue(GLTFMaterialStore.reaskDelayMs(cycle, 0.0)
                    >= GLTFMaterialStore.failedTtlMs(cycle));
            assertTrue(GLTFMaterialStore.reaskDelayMs(cycle, 1.0)
                    >= GLTFMaterialStore.failedTtlMs(cycle));
            assertTrue(GLTFMaterialStore.reaskDelayMs(cycle, -5.0)
                    >= GLTFMaterialStore.failedTtlMs(cycle));
        }
        assertTrue(GLTFMaterialStore.shouldNotifyOnFailure(0));
        assertFalse(GLTFMaterialStore.shouldNotifyOnFailure(1));
        assertFalse(GLTFMaterialStore.shouldNotifyOnFailure(3));
    }

    @Test public void gltfDiffRegisterAndScanFields() {
        GLTFMaterialStore.INSTANCE.installForTest();
        UUID id = UUID.fromString(
                "12345678-1234-1234-1234-123456789abc");
        UUID obj = UUID.fromString(
                "87654321-4321-4321-4321-cba987654321");
        // failed (not due) so ensureFetch is a gate no-op
        GLTFMaterialStore.addFailedMaterial(id, "status-exhausted");
        final List<Integer> pokes = new ArrayList<>();
        GLTFMaterialStore.MaterialListener listener =
                () -> pokes.add(1);
        GLTFMaterialStore.INSTANCE.registerAddedObject(
                4242, obj, listener, Collections.singleton(id));
        assertEquals(obj,
                GLTFMaterialStore.INSTANCE.uuidForLocalID(4242));
        assertEquals(1,
                GLTFMaterialStore.INSTANCE.liveListenerCountFor(id));
        // unchanged-set fetch-only path keeps the listener
        GLTFMaterialStore.INSTANCE.requestMaterials(
                Collections.singleton(id));
        assertEquals(1,
                GLTFMaterialStore.INSTANCE.liveListenerCountFor(id));
        String state = GLTFMaterialStore.INSTANCE.gltfStateFor(id);
        // 9.114: newly registered delivery clearFailedBounded()s the
        // terminal failure and refetches.
        // 9.116 intentional: the clear buys ONE probe attempt
        // (retries seeded at cap), so with no manager installed
        // the probe refusal is terminal at once -- failed=true
        // again, not a fresh 6-attempt cycle.
        assertTrue(state, state.contains("failed=true"));
        assertTrue(state, state.contains(
                "failedReason=no-manager-exhausted"));
        assertTrue(GLTFMaterialStore.INSTANCE.stateSummary()
                .contains("reaskCycleIDs="));
        // removed ID unregisters: re-ask gate sees no listener
        GLTFMaterialStore.INSTANCE.unregisterObject(
                listener, Collections.singleton(id));
        assertEquals(0,
                GLTFMaterialStore.INSTANCE.liveListenerCountFor(id));
        GLTFMaterialStore.INSTANCE.installForTest();
        assertFalse(GLTFMaterialStore.INSTANCE.isFailed(id));
    }

    @Test public void gltfTimerWiringSourceShape() throws Exception {
        String store = src("slproto/prims/GLTFMaterialStore.java");
        assertTrue(store.contains("scheduleFailedReask(assetID)"));
        assertTrue(store.contains("hasLiveListeners(assetID)"));
        assertTrue(store.contains("gen!=circuitGeneration"));
        assertTrue(store.contains("notifyListenersOnFailure"));
        String obj = src("slproto/objects/SLObjectInfo.java");
        assertTrue(obj.contains("registerAddedObject"));
        assertTrue(obj.contains("requestMaterials(set)"));
        assertTrue(obj.contains("unregisterObject(\n                        this, removedIDs)"));
    }

    /* ---- PBR predicate ---- */

    @Test public void pbrBackgroundPredicate() {
        // 9.113 intentional: background sweep deleted (zero
        // yield, ~100% false positives); selection predicate
        // is no held map + no 128 census, legacy/shiny-free.
        assertTrue(SLObjectInfo
                .needsRenderMaterialRecoveryForSelection(
                        null, "[96:17]"));
        assertTrue(SLObjectInfo
                .needsRenderMaterialRecoveryForSelection(
                        new java.util.HashMap<Integer,
                                java.util.UUID>(), "absent"));
        assertFalse(SLObjectInfo
                .needsRenderMaterialRecoveryForSelection(
                        null, "[128:18]"));
    }

    @Test public void pbrSelectionCountersSourceShape()
            throws Exception {
        String circuit = src("slproto/SLAgentCircuit.java");
        assertFalse(circuit.contains(
                "needsRenderMaterialRecoveryBackground()"));
        assertTrue(circuit.contains("selectionSent="));
        assertTrue(circuit.contains("selectionReplies128="));
        assertTrue(circuit.contains("selectionRepliesNo128="));
        assertTrue(circuit.contains("sendPbrRecoveryBatch(ids, true)"));
        // 9.113 selection predicate, no legacy/shiny gate
        assertTrue(circuit.contains(
                ".needsRenderMaterialRecoveryForSelection()"));
    }

    /* ---- F1/F5 wiring fences ---- */

    @Test public void drawWiringSourceShape() throws Exception {
        String prim = src("render/drawable/DrawablePrim.java");
        // pass3/highlight bypass + invalidate
        assertTrue(prim.contains(
                "boolean useCache = passMask != 3 && !highlight;"));
        // F5 lazy bind, pass 3 unconditional at entry
        assertTrue(prim.contains("fastGeometryBound"));
        assertTrue(prim.contains(
                "if (i == 3) {\n            renderContext.stagedMaterialCache.invalidate();"));
        String rc = src("render/RenderContext.java");
        assertTrue(rc.contains("stagedMaterialCache.invalidate()"));
        String att = src("render/avatar/DrawableAttachments.java");
        assertTrue(att.contains("PASS2_SLOT_ORDINARY"));
        assertTrue(att.contains("PASS2_SLOT_CAV"));
        assertTrue(att.contains("PASS2_SLOT_NONRIGGED"));
    }
}
