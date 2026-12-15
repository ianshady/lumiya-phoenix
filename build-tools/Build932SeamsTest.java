import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.render.drawable.SelectionOutline;
import com.lumiyaviewer.lumiya.render.picking.TouchSurface;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** BUILD 9.32: in-world games touch (tap actually touches,
 * Firestorm SurfaceInfo parity), selection outline rim,
 * LaraX stale-landing cache fix + worn TE diag. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build932SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get("../" + rel)));
    }

    @Test public void tapTouchGate() {
        // Touchable prim or root, non-avatar, non-media.
        assertTrue(TouchSurface.tapShouldTouch(false, false, true, false));
        assertTrue(TouchSurface.tapShouldTouch(false, false, false, true));
        // Media face never script-touches.
        assertFalse(TouchSurface.tapShouldTouch(false, true, true, true));
        // Avatar hold-to-interact fence.
        assertFalse(TouchSurface.tapShouldTouch(true, false, true, true));
        // Non-touchable selects only.
        assertFalse(TouchSurface.tapShouldTouch(false, false, false, false));
    }

    @Test public void regionPositionIsIntersectionNotOrigin() {
        // Identity rotation, prim at (100,50,20), scale 2x1x0.5,
        // local hit (0.25,-0.5,0.5) -> offset (0.5,-0.5,0.25).
        float[] m = new float[16];
        m[0] = m[5] = m[10] = m[15] = 1.0f;
        m[12] = 100.0f; m[13] = 50.0f; m[14] = 20.0f;
        float[] pos = TouchSurface.regionPosition(m, 2, 1, 0.5f, 0.25f, -0.5f, 0.5f);
        assertEquals(100.5f, pos[0], 1e-6);
        assertEquals(49.5f, pos[1], 1e-6);
        assertEquals(20.25f, pos[2], 1e-6);
        // 90-degree Z rotation: local +x maps to world +y.
        float[] r = new float[16];
        r[1] = 1.0f; r[4] = -1.0f; r[10] = 1.0f; r[15] = 1.0f;
        r[12] = 10.0f; r[13] = 10.0f; r[14] = 0.0f;
        float[] pos2 = TouchSurface.regionPosition(r, 1, 1, 1, 0.5f, 0, 0);
        assertEquals(10.0f, pos2[0], 1e-6);
        assertEquals(10.5f, pos2[1], 1e-6);
        float[] nor = TouchSurface.worldDirection(r, 1, 1, 1, 1, 0, 0);
        assertEquals(0.0f, nor[0], 1e-6);
        assertEquals(1.0f, nor[1], 1e-6);
        // Non-uniform scale skews then normalises.
        float[] skewed = TouchSurface.worldDirection(m, 2, 1, 1, 1, 1, 0);
        float len = (float) Math.sqrt(skewed[0] * skewed[0]
                + skewed[1] * skewed[1] + skewed[2] * skewed[2]);
        assertEquals(1.0f, len, 1e-6);
        assertTrue(skewed[0] > skewed[1]);
    }

    @Test public void grabOffsetParity() {
        // Root itself: zero.
        float[] zero = TouchSurface.grabOffset(10, 10, 5, 10, 10, 5, 0, 0, 0, 1);
        assertEquals(0.0f, zero[0], 1e-6);
        assertEquals(0.0f, zero[1], 1e-6);
        // Child 2m +x of root, identity root rotation: (-2,0,0).
        float[] g = TouchSurface.grabOffset(10, 10, 5, 12, 10, 5, 0, 0, 0, 1);
        assertEquals(-2.0f, g[0], 1e-6);
        // Root rotated 90deg about Z: world -x offset reads
        // as root-frame +y... (root-prim)=(-2,0,0), inverse
        // rotation maps (-2,0,0) -> (0,2,0)? Rz(-90)*(-2,0,0)
        // = (0,2,0). Yes.
        float s = (float) Math.sin(Math.PI / 4);
        float c = (float) Math.cos(Math.PI / 4);
        float[] g2 = TouchSurface.grabOffset(10, 10, 5, 12, 10, 5, 0, 0, s, c);
        assertEquals(0.0f, g2[0], 1e-5);
        assertEquals(2.0f, g2[1], 1e-5);
    }

    @Test public void outlineRim() {
        assertEquals(0.0f, SelectionOutline.rimAlpha(1.0f), 1e-6);
        assertEquals(0.0f, SelectionOutline.rimAlpha(-1.0f), 1e-6);
        assertEquals(SelectionOutline.RIM_ALPHA,
                SelectionOutline.rimAlpha(0.0f), 1e-6);
        assertTrue(SelectionOutline.rimAlpha(0.2f)
                > SelectionOutline.rimAlpha(0.8f));
    }

    @Test public void wiringPins() throws Exception {
        String base = "app/src/main/java/com/lumiyaviewer/lumiya/";
        String activity = read(base + "ui/render/WorldViewActivity.java");
        assertTrue(activity.contains("TouchSurface.tapShouldTouch"));
        assertTrue(activity.contains("touchObject(info.objInfo, info)"));
        String circuit = read(base + "slproto/SLAgentCircuit.java");
        assertTrue(circuit.contains("deSurface.Position"));
        assertFalse(circuit.contains(
                "surfaceInfo.Normal = new LLVector3(1.0f, 0.0f, 0.0f)"));
        String cache = read(base + "res/ResourceMemoryCache.java");
        assertTrue(cache.contains("CancelRequest(consumer);"));
        for (String shader : new String[]{"prim.fsh", "prim_30.fsh",
                "prim_opaque.fsh", "prim_opaque_30.fsh"}) {
            String s = read("app/src/main/assets/shaders/" + shader);
            assertTrue(shader, s.contains("uMatMode == 3"));
            assertTrue(shader, s.contains("texel.a < 0.1"));
        }
        String prim = read(base + "render/drawable/DrawablePrim.java");
        assertTrue(prim.contains("highlight ? 3 : 0"));
    }
}
