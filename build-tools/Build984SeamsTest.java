import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.render.ZeroFgFrameSink;
import com.lumiyaviewer.lumiya.slproto.prims.*;
import com.lumiyaviewer.lumiya.slproto.types.*;

/* BUILD 9.84: two convicted fixes, one build. Rig-verified only;
 * device verdict pending.
 *
 * 1) Wedge: PrimVolumeFace.createSide inner+flat loop incremented
 *    the profile index twice and reset the write cursor, discarding
 *    the duplicate-vertex advance (9.83-diag PRIMSCAN: vendor glass
 *    face 5, 104 verts, 72 zero, 27 long-edge tris, centre tap picks
 *    the inner face). Fix advances each counter once (Firestorm
 *    LLVolumeFace::createSide). Red census on 9.83 classes matched
 *    the desk exactly; golden hashes below are pre-fix geometry for
 *    every non-inner+flat face/shape and must not change.
 * 2) Presenter FPS: synchronous native FIFO submit on the GL thread
 *    (18.9 ms/frame, 61% of interval in the 9.83-diag timing log)
 *    moved to a dedicated native presenter thread; GL sink blits,
 *    fences, enqueues, returns. Split mutex (atomic slot state, no
 *    lock across blocking Vulkan calls), eglSwapInterval(1)
 *    restored / interval-0 machinery removed, drops are
 *    backpressure with a ~2 s no-present watchdog, acquire timeout
 *    100 ms, callbacks polled on the GL thread. FIFO, min+1 images,
 *    ring 3, default OFF gate and fail-open unchanged. */
public class Build984SeamsTest {
    private static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(
            Paths.get("../" + rel)), "UTF-8");
    }
    private static final String JAVA =
        "app/src/main/java/com/lumiyaviewer/lumiya/";

    // ---- wedge census helpers ----

    private static PrimVolumeParams params(int profCurve, float pBegin,
            float pEnd, float hollow, int pathCurve, float pathBegin,
            float pathEnd, float scaleX, float scaleY) {
        PrimVolumeParams v = new PrimVolumeParams();
        v.ProfileParams = new PrimProfileParams(
            (byte) profCurve, pBegin, pEnd, hollow);
        v.PathParams = new PrimPathParams((byte) pathCurve, pathBegin,
            pathEnd, scaleX, scaleY, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 1f, 0f);
        return v;
    }

    private static float[] pos(PrimVolumeFace f, int i) {
        LLVector3 v = new LLVector3();
        f.Positions.get(i, v);
        return new float[]{v.getX(), v.getY(), v.getZ()};
    }

    private static int zeroVerts(PrimVolumeFace f) {
        int zero = 0;
        for (int i = 0; i < f.NumVertices; i++) {
            float[] p = pos(f, i);
            if (p[0] == 0 && p[1] == 0 && p[2] == 0) zero++;
        }
        return zero;
    }

    private static int longEdgeTris(PrimVolumeFace f) {
        int count = 0;
        for (int t = 0; t + 2 < f.NumIndices; t += 3) {
            double m = 0;
            for (int e = 0; e < 3; e++) {
                float[] a = pos(f, f.Indices[t + e] & 0xffff);
                float[] b = pos(f, f.Indices[t + (e + 1) % 3] & 0xffff);
                double dx = a[0] - b[0], dy = a[1] - b[1], dz = a[2] - b[2];
                m = Math.max(m, Math.sqrt(dx * dx + dy * dy + dz * dz));
            }
            if (m > 0.75) count++;
        }
        return count;
    }

    private static String hash(PrimVolumeFace f) {
        long h = 1469598103934665603L;
        LLVector3 v = new LLVector3();
        LLVector2 tc = new LLVector2();
        for (int i = 0; i < f.NumVertices; i++) {
            f.Positions.get(i, v);
            h ^= Float.floatToIntBits(v.getX()); h *= 1099511628211L;
            h ^= Float.floatToIntBits(v.getY()); h *= 1099511628211L;
            h ^= Float.floatToIntBits(v.getZ()); h *= 1099511628211L;
            f.Normals.get(i, v);
            h ^= Float.floatToIntBits(v.getX()); h *= 1099511628211L;
            h ^= Float.floatToIntBits(v.getY()); h *= 1099511628211L;
            h ^= Float.floatToIntBits(v.getZ()); h *= 1099511628211L;
            f.TexCoords.get(i, tc);
            h ^= Float.floatToIntBits(tc.getX()); h *= 1099511628211L;
            h ^= Float.floatToIntBits(tc.getY()); h *= 1099511628211L;
        }
        for (int i = 0; i < f.NumIndices; i++) {
            h ^= f.Indices[i] & 0xffff; h *= 1099511628211L;
        }
        return Long.toHexString(h);
    }

    private static boolean rayHit(PrimVolumeFace f, float[] orig,
            float[] dir) {
        for (int t = 0; t + 2 < f.NumIndices; t += 3) {
            float[] a = pos(f, f.Indices[t] & 0xffff);
            float[] b = pos(f, f.Indices[t + 1] & 0xffff);
            float[] c = pos(f, f.Indices[t + 2] & 0xffff);
            float[] e1 = {b[0] - a[0], b[1] - a[1], b[2] - a[2]};
            float[] e2 = {c[0] - a[0], c[1] - a[1], c[2] - a[2]};
            float[] p = {dir[1] * e2[2] - dir[2] * e2[1],
                         dir[2] * e2[0] - dir[0] * e2[2],
                         dir[0] * e2[1] - dir[1] * e2[0]};
            float det = e1[0] * p[0] + e1[1] * p[1] + e1[2] * p[2];
            if (Math.abs(det) < 1e-9f) continue;
            float inv = 1f / det;
            float[] tv = {orig[0] - a[0], orig[1] - a[1], orig[2] - a[2]};
            float u = (tv[0] * p[0] + tv[1] * p[1] + tv[2] * p[2]) * inv;
            if (u < -1e-6f || u > 1 + 1e-6f) continue;
            float[] q = {tv[1] * e1[2] - tv[2] * e1[1],
                         tv[2] * e1[0] - tv[0] * e1[2],
                         tv[0] * e1[1] - tv[1] * e1[0]};
            float v = (dir[0] * q[0] + dir[1] * q[1] + dir[2] * q[2]) * inv;
            if (v < -1e-6f || u + v > 1 + 1e-6f) continue;
            float dist = (e2[0] * q[0] + e2[1] * q[1] + e2[2] * q[2]) * inv;
            if (dist > 1e-6f) return true;
        }
        return false;
    }

    private static PrimVolumeFace innerFace(PrimVolume vol) {
        for (PrimVolumeFace f : vol.VolumeFaces) {
            if ((f.TypeMask & 16) != 0 && (f.TypeMask & 256) != 0) return f;
        }
        return null;
    }

    private static void assertInnerClean(String name, PrimVolume vol,
            int verts, int indices) {
        PrimVolumeFace inner = innerFace(vol);
        assertNotNull(name + " inner+flat face", inner);
        assertEquals(name + " verts", verts, inner.NumVertices);
        assertEquals(name + " indices", indices, inner.NumIndices);
        assertEquals(name + " zeroVerts", 0, zeroVerts(inner));
        assertEquals(name + " longEdgeTris", 0, longEdgeTris(inner));
    }

    @Test public void vendorGlassInnerFaceClean() {
        // Vendor glass parameters from PRIMSCAN: square profile,
        // hollow 0.95, linear path, detail 4. Pre-fix: 72 zero
        // verts, 27 long-edge tris, centre ray hit, border missed.
        PrimVolume vol = PrimVolume.create(
            params(1, 0, 1, 0.95f, 16, 0, 1, 1, 1), 4.0f,
            false, false, null);
        assertEquals(7, vol.VolumeFaces.size());
        assertInnerClean("vendor", vol, 104, 450);
        PrimVolumeFace inner = vol.VolumeFaces.get(5);
        assertSame(inner, innerFace(vol));
        // Centre tap ray must miss the inner wall now; border ray
        // from centre outward must hit it.
        assertFalse(rayHit(inner, new float[]{0, 0, -2},
            new float[]{0, 0, 1}));
        assertTrue(rayHit(inner, new float[]{0, 0, 0},
            new float[]{1, 0, 0}));
        int gridHits = 0;
        for (int gx = -20; gx <= 20; gx++) {
            for (int gy = -20; gy <= 20; gy++) {
                if (rayHit(inner,
                        new float[]{gx * 0.0225f, gy * 0.0225f, -2},
                        new float[]{0, 0, 1})) gridHits++;
            }
        }
        assertEquals("centre grid hits (pre-fix 1525/1681)", 0, gridHits);
    }

    @Test public void otherInnerFlatShapesClean() {
        // Cut box (482 params): pre-fix 20 zero verts.
        assertInnerClean("cutBox", PrimVolume.create(
            params(1, 0.825f, 0.875f, 0.75f, 16, 0, 1, 1, 1), 4.0f,
            false, false, null), 32, 126);
        // Square-hole torus segment (512 params): pre-fix 63 zero.
        assertInnerClean("torusSqHole", PrimVolume.create(
            params(49, 0.66f, 1.0f, 0.8497f, 32, 0.39f, 0.61f, 1, 0.1f),
            4.0f, false, false, null), 98, 468);
        // Hollow triangle prism: pre-fix 56 zero.
        assertInnerClean("hollowTri", PrimVolume.create(
            params(3, 0, 1, 0.5f, 16, 0, 1, 1, 1), 4.0f,
            false, false, null), 80, 342);
        // Lower detail tier: pre-fix 12 zero verts at detail 1.
        // (Long-edge count is not asserted here: NumT=2 makes the
        // legitimate inner-wall diagonal ~1.38 in unit space.)
        PrimVolume low = PrimVolume.create(
            params(1, 0, 1, 0.95f, 16, 0, 1, 1, 1), 1.0f,
            false, false, null);
        PrimVolumeFace lowInner = innerFace(low);
        assertNotNull(lowInner);
        assertEquals(20, lowInner.NumVertices);
        assertEquals(54, lowInner.NumIndices);
        assertEquals("vendorDetail1 zeroVerts", 0, zeroVerts(lowInner));
        assertFalse(rayHit(lowInner, new float[]{0, 0, -2},
            new float[]{0, 0, 1}));
    }

    @Test public void goldenGeometryUnchanged() {
        // Pre-fix hashes (positions+normals+texcoords+indices) for
        // shapes/faces that never enter the inner+flat branch.
        String[][] cases = {
            // solid box, all faces
            {"460bbf591bfdd81c", "7f4ea3e8246cfee4", "935c832405b4ac7b",
             "ba7371dace852f57", "8198d0e08d9fc8a6", "f3e5a96ef5672b96"},
            // hollow circle-hole cylinder (inner, not flat)
            {"c7b3504b03cbf2ed", "7d87b23cbb24811f", "39da5b4ff6071332",
             "6d430d2c5c45026e"},
            // sphere
            {"329a55b1f460a90d"},
            // torus, no hollow
            {"bb7893626ce8d846"},
            // solid cylinder
            {"f3cd7a65dfbf2899", "7d87b23cbb24811f", "47b0b6bfc1a73c35"},
        };
        PrimVolumeParams[] shapes = {
            params(1, 0, 1, 0, 16, 0, 1, 1, 1),
            params(0, 0, 1, 0.95f, 16, 0, 1, 1, 1),
            params(5, 0, 1, 0, 32, 0, 1, 1, 1),
            params(0, 0, 1, 0, 32, 0, 1, 1, 0.25f),
            params(0, 0, 1, 0, 16, 0, 1, 1, 1),
        };
        for (int s = 0; s < shapes.length; s++) {
            PrimVolume vol = PrimVolume.create(shapes[s], 4.0f,
                false, false, null);
            assertEquals("shape " + s + " faces",
                cases[s].length, vol.VolumeFaces.size());
            for (int f = 0; f < cases[s].length; f++) {
                assertEquals("shape " + s + " face " + f,
                    cases[s][f], hash(vol.VolumeFaces.get(f)));
            }
        }
        // Non-inner faces of the vendor glass prim itself.
        PrimVolume vendor = PrimVolume.create(
            params(1, 0, 1, 0.95f, 16, 0, 1, 1, 1), 4.0f,
            false, false, null);
        String[] vendorGolden = {"935164cf92c5a9c6", "7f4ea3e8246cfee4",
            "935c832405b4ac7b", "ba7371dace852f57", "8198d0e08d9fc8a6",
            null, "291e314a75cb2c56"};
        for (int f = 0; f < vendorGolden.length; f++) {
            if (vendorGolden[f] != null) {
                assertEquals("vendor face " + f, vendorGolden[f],
                    hash(vendor.VolumeFaces.get(f)));
            }
        }
    }

    // ---- presenter decoupling seams ----

    @Test public void watchdogSeam() {
        assertFalse(ZeroFgFrameSink.watchdogExpired(0, 1999, 10));
        assertTrue(ZeroFgFrameSink.watchdogExpired(0, 2000, 10));
        assertTrue(ZeroFgFrameSink.watchdogExpired(1000, 5000, 1));
        // No attempts (paused/static): never expires.
        assertFalse(ZeroFgFrameSink.watchdogExpired(0, 100000, 0));
    }

    @Test public void sinkEnqueuesAndPolls() throws Exception {
        String sink = read(JAVA + "render/ZeroFgFrameSink.java");
        // GL thread: blit, fence, enqueue, return. No interval-0,
        // no consecutive-drop fail-open (backpressure + watchdog).
        assertTrue(sink.contains("glBlitFramebuffer"));
        assertTrue(sink.contains("presenter.createFenceFd()"));
        assertTrue(sink.contains("presenter.submitFrame(slot, fenceFd"));
        assertTrue(sink.contains("SUBMIT_TIMEOUT_MS = 100"));
        assertTrue(sink.contains("NO_PRESENT_WATCHDOG_MS = 2000"));
        assertFalse(sink.contains("MAX_CONSECUTIVE_DROPS"));
        assertFalse(sink.contains("EGL14.eglSwapInterval"));
        // Callbacks from GL-thread stats polling, hard-state latch.
        assertTrue(sink.contains("stats.framesPresented"));
        assertTrue(sink.contains("STATE_FAILED"));
        assertTrue(sink.contains("listener.onFirstPresented()"));
        assertTrue(sink.contains("listener.onFailure"));
        // Suspended drops restart the watchdog clock (pause/resume).
        assertTrue(sink.contains("ERR_SUSPENDED"));
    }

    @Test public void nativePresenterThreadDecoupled() throws Exception {
        String cpp = read("app/src/main/cpp/zerofg_presenter.cpp");
        // Dedicated thread owns blocking submit; GL enqueues.
        assertTrue(cpp.contains("std::thread presenterThread"));
        assertTrue(cpp.contains("void presenterLoop(Presenter* p)"));
        assertTrue(cpp.contains("int32_t enqueueFrame("));
        assertTrue(cpp.contains("int32_t presentFrame("));
        assertTrue(cpp.contains("return enqueueFrame(*p, slot, fenceFd"));
        // Split mutex: atomic slot state + CAS, queued/presenting.
        assertTrue(cpp.contains("std::atomic<int32_t> state"));
        assertTrue(cpp.contains("kQueued"));
        assertTrue(cpp.contains("kPresenting"));
        assertTrue(cpp.contains("casState(slot, SlotState::kFree"));
        // Per-frame JNI takes no lifecycle mutex.
        int acquire = cpp.indexOf("nativeAcquireSlot");
        String acquireBody = cpp.substring(acquire, acquire + 400);
        assertFalse(acquireBody.contains("lock(p->mutex)"));
        int submit = cpp.indexOf("nativeSubmitFrame");
        String submitBody = cpp.substring(submit, submit + 900);
        assertFalse(submitBody.contains("lock(p->mutex)"));
        // Lifecycle quiesce + join before teardown.
        assertTrue(cpp.contains("QuiesceGuard quiesce(*p);"));
        assertTrue(cpp.contains("stopPresenterThread(*p);"));
        assertTrue(cpp.contains("presenterThread.join()"));
        assertTrue(cpp.contains("dropQueuedLocked"));
        // FIFO + min+1 + ring unchanged.
        assertTrue(cpp.contains("VK_PRESENT_MODE_FIFO_KHR"));
        assertTrue(cpp.contains("caps.minImageCount + 1"));
        String c = read(JAVA + "ui/render/ZeroFgPresenterController.java");
        assertTrue(c.contains("desiredGeneration ? 6 : 3"));  // BUILD 9.85 generation ring 6 (9.86 x4 prev+phases), presenter-only 3
        // Default OFF gate unchanged.
        assertTrue(ZeroFgFrameSink.gateOpen(true, true, true, true));
        assertFalse(ZeroFgFrameSink.gateOpen(false, true, true, true));
        String perf = read("app/src/main/res/xml/preferences_3d_perf.xml");
        assertTrue(perf.contains("android:defaultValue=\"false\""));
    }
}
