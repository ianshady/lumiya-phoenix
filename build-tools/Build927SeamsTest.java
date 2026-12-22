import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import com.lumiyaviewer.lumiya.render.GLTexture;
import com.lumiyaviewer.lumiya.slproto.prims.PrimPathParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimProfileParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolume;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** BUILD 9.27: sculpt selection-highlight seams.
 *  The exploded red triangles on the mega-scale plane-sculpt
 *  trees (and the same shell on torus sculpt hair) were the
 *  selection highlight filling the whole alpha-cut sculpt
 *  shell with no texture bound, so no alpha cut applied.
 *  Geometry generation is Firestorm-faithful and bounded;
 *  the fix binds the face texture in the highlight so the
 *  existing alpha cut shapes the red fill. Fixtures: the
 *  tree class (4x256 plane map, type 3/67) and the hair
 *  class (256x4 torus map, type 2), plus source pins. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build927SeamsTest {

    static class Map implements GLTexture {
        final int w, h, comp;
        final byte[] buf;
        Map(int w, int h, int comp) {
            this.w = w; this.h = h; this.comp = comp;
            this.buf = new byte[w * h * comp];
        }
        public int SetAsTexture() { return 0; }
        public Bitmap getAsBitmap() { return null; }
        public byte getByte(int index) { return buf[index]; }
        public ByteBuffer getExtraComponentsBuffer() { return null; }
        public int getHeight() { return h; }
        public int getNumComponents() { return comp; }
        public int getWidth() { return w; }
        public int getRGB(int index) {
            return ((buf[index] & 255) << 16) | ((buf[index + 1] & 255) << 8) | (buf[index + 2] & 255);
        }
        void set(int x, int y, int r, int g, int b) {
            int i = (y * w + x) * comp;
            buf[i] = (byte) r; buf[i + 1] = (byte) g; buf[i + 2] = (byte) b;
            if (comp > 3) buf[i + 3] = (byte) 255;
        }
    }

    static PrimVolumeParams params(byte type) {
        PrimVolumeParams p = new PrimVolumeParams();
        p.SculptID = UUID.randomUUID();
        p.SculptType = type;
        p.PathParams = new PrimPathParams((byte) 32, 0f, 1f, 1f, 0.5f,
                0f, 0f, 0f, 0f, 0f, 0f, 0f, 1f, 0f);
        p.ProfileParams = new PrimProfileParams((byte) 0, 0f, 1f, 0f);
        return p;
    }

    static void assertBounded(PrimVolume v, int minVerts) {
        assertNotNull(v);
        float[] d = v.getMesh().getData();
        int n = v.getMesh().getLength();
        assertTrue("verts " + n, n >= minVerts);
        for (int i = 0; i < n * 3; i++) {
            assertTrue("finite", Float.isFinite(d[i]));
            assertTrue("bounded " + d[i], d[i] >= -0.501f && d[i] <= 0.501f);
        }
        assertTrue("one sculpt face", v.VolumeFaces.size() == 1);
    }

    @Test public void megaPlaneTreeClassGeometryBounded() {
        // Tree prim class: 4x256 plane map (type 3 and invert 67),
        // strand profile wandering the unit box. At 38x39x26 m
        // scale the shell steps are metres long, but no vertex
        // leaves the prim box -- mega scale amplifies, it does
        // not explode. Grid was 66x5 on device (PrimPath int-division, fixed 9.28); reference 65x5.
        for (byte type : new byte[]{3, 67}) {
            Map m = new Map(4, 256, 3);
            for (int y = 0; y < 256; y++)
                for (int x = 0; x < 4; x++)
                    m.set(x, y, (y * 37) % 256, (y * 91) % 256, (y * 53) % 256);
            PrimVolume v = PrimVolume.create(params(type), 4.0f, false, false, m);
            assertBounded(v, 325); // 9.28: 65x5 reference grid
            assertTrue("grid verts", v.getMesh().getLength() == 325);
        }
    }

    @Test public void torusHairClassGeometryBounded() {
        // Old sculpt hair class: 256x4 torus map (type 2),
        // constant across the short axis (1D strand profile).
        // Grid was 6x65 on device (fixed 9.28); reference 5x65.
        Map m = new Map(256, 4, 4);
        for (int y = 0; y < 4; y++)
            for (int x = 0; x < 256; x++)
                m.set(x, y, (x * 29) % 256, (x * 71) % 256, (x * 43) % 256);
        PrimVolume v = PrimVolume.create(params((byte) 2), 4.0f, false, false, m);
        assertBounded(v, 325); // 9.28: 5x65 reference grid
        assertTrue("grid verts", v.getMesh().getLength() == 325);
    }

    @Test public void highlightBindsFaceTextureForAlphaCut() throws Exception {
        String prim = new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/render/drawable/DrawablePrim.java")));
        int hl = prim.indexOf("BUILD 9.27 (sculpt-tree highlight)");
        assertTrue("highlight fix present", hl >= 0);
        String after = prim.substring(hl, Math.min(prim.length(), hl + 1200));
        assertTrue("highlight binds face texture",
            after.contains("drawableFaceTexture.GLDraw(renderContext)"));
        assertTrue("highlight still red 0.6",
            after.contains("1.0f, 0.0f, 0.0f, 0.6f"));
        String fsh = new String(Files.readAllBytes(Paths.get(
            "../app/src/main/assets/shaders/prim.fsh")));
        // BUILD 9.79 pin update: floor staged via uAlphaFloor (pass 2 = 0.004, pass 3/HUD = 0.1, sentinel 0.1).
        assertTrue("GL20 alpha discard", fsh.contains("uAlphaFloor > 0.0 ? uAlphaFloor : 0.1")); // 9.30 cutoff + 9.79 staged floor
        String wvr = new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/render/WorldViewRenderer.java")));
        assertTrue("basic alpha func", wvr.contains("glAlphaFunc(516, 0.4f)"));
        assertFalse(prim.contains("DiagLog"));
        assertFalse(prim.contains("SculptDiag"));
    }
}
