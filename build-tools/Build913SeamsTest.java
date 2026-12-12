import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import com.lumiyaviewer.lumiya.render.GLTexture;
import com.lumiyaviewer.lumiya.slproto.prims.PrimPathParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimProfileParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolume;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** BUILD 9.13: sculpt map sampling must use float coordinates.
 *  Integer division collapsed every sculpt onto map column/row 0. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build913SeamsTest {

    /** 64x64 sculpt map: R = x gradient, G = y gradient, B = mid. */
    static final class GradientSculptMap implements GLTexture {
        public int SetAsTexture() { return 0; }
        public Bitmap getAsBitmap() { return null; }
        public byte getByte(int index) { return 0; }
        public ByteBuffer getExtraComponentsBuffer() { return null; }
        public int getHeight() { return 64; }
        public int getNumComponents() { return 3; }
        public int getWidth() { return 64; }
        public int getRGB(int index) {
            int pixel = index / 3;
            int x = pixel % 64;
            int y = pixel / 64;
            return ((x * 4) << 16) | ((y * 4) << 8) | 128;
        }
    }

    static PrimVolume sculptVolume(byte stitching) {
        PrimVolumeParams p = new PrimVolumeParams();
        p.SculptID = UUID.randomUUID();
        p.SculptType = stitching;
        p.PathParams = new PrimPathParams((byte) 32, 0f, 1f, 1f, 1f,
                0f, 0f, 0f, 0f, 0f, 0f, 0f, 1f, 0f);
        p.ProfileParams = new PrimProfileParams((byte) 0, 0f, 1f, 0f);
        return PrimVolume.create(p, 4.0f, false, false, new GradientSculptMap());
    }

    @Test
    public void sculptSamplesWholeMapForEveryStitching() {
        byte[] stitchings = {1, 2, 3, 4}; // sphere, torus, plane, cylinder
        for (byte stitching : stitchings) {
            PrimVolume v = sculptVolume(stitching);
            assertNotNull("stitching " + stitching, v);
            float[] d = v.getMesh().getData();
            int n = v.getMesh().getLength();
            assertTrue("vertex count stitching " + stitching + ": " + n, n >= 256 && n <= 1200);
            // Single shell, no spurious caps (genNGon else restored).
            assertTrue("faces stitching " + stitching + ": " + v.VolumeFaces.size(), v.VolumeFaces.size() == 1);
            Set<Float> xs = new HashSet<>();
            Set<Float> ys = new HashSet<>();
            float minX = 1f, maxX = -1f, minY = 1f, maxY = -1f;
            for (int i = 0; i < n; i++) {
                float x = d[i * 3], y = d[i * 3 + 1];
                xs.add(x); ys.add(y);
                minX = Math.min(minX, x); maxX = Math.max(maxX, x);
                minY = Math.min(minY, y); maxY = Math.max(maxY, y);
            }
            // Pre-fix integer division gave ~2 distinct values per axis.
            assertTrue("distinct X stitching " + stitching + ": " + xs.size(), xs.size() >= 16);
            assertTrue("distinct Y stitching " + stitching + ": " + ys.size(), ys.size() >= 16);
            assertTrue("X bounds stitching " + stitching, maxX - minX > 0.8f);
            assertTrue("Y bounds stitching " + stitching, maxY - minY > 0.8f);
        }
    }

    @Test
    public void sourcePins() throws Exception {
        String pv = new String(Files.readAllBytes(Paths.get(
                "../app/src/main/java/com/lumiyaviewer/lumiya/slproto/prims/PrimVolume.java")),
                StandardCharsets.UTF_8);
        assertTrue(pv.contains("(float) (size2 - 1)"));
        assertTrue(pv.contains("(float) i4 / (float) (size - 1)"));
        assertTrue(pv.contains("float ratio = (i == 0 || i2 == 0) ? 1.0f : (float) i / (float) i2;"));
    }
}
