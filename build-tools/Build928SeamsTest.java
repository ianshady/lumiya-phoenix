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

/** BUILD 9.28: sculpt deformation in normal view (round 3).
 *  Round 2 fixed only the selection highlight; trees/hair stayed
 *  deformed. Conviction: PrimPath.genNGon integer division
 *  duplicated the begin path point, making every circle-path
 *  sculpt grid one S row taller than the reference viewer
 *  (plane tree 66x5 vs 65x5; torus 6x65 vs 5x65). Sampled
 *  sculpt rows fell off the author's grid (0,3,7,... vs
 *  0,4,8,...), connecting profile points never meant to be
 *  adjacent -- long hanging strands in normal view.
 *  Fixtures encode map row in R so sampled rows are read
 *  back from vertex X. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build928SeamsTest {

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

    static int rowOf(float x) { return Math.round((x + 0.5f) * 255f); }

    @Test public void planeTreeGridMatchesReference() {
        // 4x256 plane (type 3/67): reference grid 65x5 = 325
        // verts, sampled rows 0,4,8,...,252,255.
        for (byte type : new byte[]{3, 67}) {
            Map m = new Map(4, 256, 3);
            for (int y = 0; y < 256; y++)
                for (int x = 0; x < 4; x++)
                    m.set(x, y, y, 128, 128);
            PrimVolume v = PrimVolume.create(params(type), 4.0f, false, false, m);
            assertNotNull(v);
            assertTrue("verts " + v.getMesh().getLength(),
                    v.getMesh().getLength() == 325);
            float[] d = v.getMesh().getData();
            for (int s = 0; s < 65; s++) {
                int expect = (s == 64) ? 255 : s * 4;
                int got = rowOf(d[(s * 5) * 3]);
                assertTrue("type " + type + " s=" + s + " row " + got
                        + " expect " + expect, got == expect);
            }
        }
    }

    @Test public void torusHairGridMatchesReference() {
        // 256x4 torus (type 2): reference grid 5x65 = 325
        // verts, sampled rows 0,1,2,3,wrap0 (no duplicate ring).
        Map m = new Map(256, 4, 4);
        for (int y = 0; y < 4; y++)
            for (int x = 0; x < 256; x++)
                m.set(x, y, y * 64, 128, 128);
        PrimVolume v = PrimVolume.create(params((byte) 2), 4.0f, false, false, m);
        assertNotNull(v);
        assertTrue("verts " + v.getMesh().getLength(),
                v.getMesh().getLength() == 325);
        float[] d = v.getMesh().getData();
        int[] expect = {0, 64, 128, 192, 0};
        for (int s = 0; s < 5; s++) {
            int got = rowOf(d[(s * 65) * 3]);
            assertTrue("s=" + s + " row " + got + " expect " + expect[s],
                    got == expect[s]);
        }
    }

    @Test public void squareSculptGridUnchanged() {
        // 64x64 plane: device grid was 34x33 with the duplicate
        // begin point; reference grid 33x33.
        Map m = new Map(64, 64, 4);
        for (int y = 0; y < 64; y++)
            for (int x = 0; x < 64; x++)
                m.set(x, y, y * 4, 128, 128);
        PrimVolume v = PrimVolume.create(params((byte) 3), 4.0f, false, false, m);
        assertNotNull(v);
        assertTrue("verts " + v.getMesh().getLength(),
                v.getMesh().getLength() == 33 * 33);
    }

    @Test public void sourcePins() throws Exception {
        String path = new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/slproto/prims/PrimPath.java")));
        assertTrue("9.28 fix present", path.contains("BUILD 9.28"));
        assertTrue("no int-division step remains",
            !path.contains(")) / i;"));
        assertTrue("both branches float-divide",
            path.split("/ \\(float\\) i;").length - 1 == 2);
    }
}
