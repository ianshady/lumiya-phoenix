import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.ByteBuffer;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy;

/* BUILD 9.77 transparency / texture-loading round.
 * Convictions: (1) EGLLoadThread caught only
 * InterruptedException, so one throwing GL load (encode
 * OOM / native decode) killed the sole texture load
 * thread and every later texture never loaded; the
 * request also never completed, leaving holders stuck.
 * (2) A null intermediate delivery left
 * DrawableFaceTexture.textureRequested true forever.
 * (3) Alpha-mask (1-bit alpha: hair/foliage cards)
 * textures took the ASTC 6x6 encode, whose block alpha
 * bleed moves texels across the 0.33 mask cutoff.
 * Fences: LaraX sheer (gradient alpha, not mask
 * qualified, rigged depth-write), Holly emissive,
 * HUD 9.29 classification -- all pinned unchanged. */
public class Build977AlphaSeamsTest {

    private static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(
            Paths.get("../" + rel)), "UTF-8");
    }

    private static ByteBuffer rgba(int w, int h, int[] alphas) {
        ByteBuffer buf = ByteBuffer.allocate(w * h * 4);
        for (int i = 0; i < w * h; i++) {
            buf.put((byte) 200).put((byte) 180).put((byte) 160)
               .put((byte) alphas[i % alphas.length]);
        }
        buf.flip();
        return buf;
    }

    @Test public void alphaVerdictClasses() {
        // Hair-card 1-bit alpha (contiguous strands, not a
        // checkerboard -- Firestorm's 2x2 term rejects
        // pixel-alternating alpha) qualifies as mask.
        int[] strands = new int[64];
        for (int i = 32; i < 64; i++) strands[i] = 255;
        int v = AlphaMaskPolicy.analyzeAlpha(
            rgba(64, 64, strands), 64, 64, 3, 4);
        assertTrue((v & AlphaMaskPolicy.ALPHA_MASK) != 0);
        assertTrue((v & AlphaMaskPolicy.ALPHA_OPAQUE) == 0);
        // Sheer gradient (LaraX stocking class) does not.
        int[] grad = new int[64];
        for (int i = 0; i < 64; i++) grad[i] = i * 4;
        v = AlphaMaskPolicy.analyzeAlpha(rgba(64, 64, grad), 64, 64, 3, 4);
        assertTrue((v & AlphaMaskPolicy.ALPHA_MASK) == 0);
        // All-255 alpha is opaque, not a mask.
        v = AlphaMaskPolicy.analyzeAlpha(
            rgba(64, 64, new int[]{255}), 64, 64, 3, 4);
        assertTrue((v & AlphaMaskPolicy.ALPHA_OPAQUE) != 0);
    }

    @Test public void loadFailureGuards() throws Exception {
        String glrc = read("app/src/main/java/com/lumiyaviewer/lumiya/render/glres/GLResourceCache.java");
        assertTrue(glrc.contains("catch (Throwable t)"));
        assertTrue(glrc.contains("isLoadedFinal || resourcetype == null"));
        String queue = read("app/src/main/java/com/lumiyaviewer/lumiya/render/glres/GLAsyncLoadQueue.java");
        assertTrue(queue.contains("catch (Throwable t)"));
        String face = read("app/src/main/java/com/lumiyaviewer/lumiya/render/drawable/DrawableFaceTexture.java");
        assertTrue(face.contains("requested clears on ANY null"));
        // ASTC exclusion, strengthened in 9.79: mask-only
        // exclusion left sheer makeup/lace exposed, so
        // ASTC now requires alphaOpaque/no-alpha-layer
        // (AlphaMaskPolicy.astcEligible); ETC2 retained.
        String glt = read("app/src/main/java/com/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture.java");
        assertTrue(glt.contains("AlphaMaskPolicy.astcEligible(this.hasAlphaLayer,"));
        assertFalse(glt.contains("!openJPEG.isAlphaMask()"));
        assertTrue(glt.contains("loadOrEncodeEtc2"));
        // Fences: rigged alpha-pool depth-write stays (LaraX),
        // HUD pass classification untouched.
        assertTrue(AlphaMaskPolicy.alphaPoolDepthWrite(2, true));
        assertFalse(AlphaMaskPolicy.alphaPoolDepthWrite(2, false));
        String prim30 = read("app/src/main/assets/shaders/prim_30.fsh");
        assertFalse(prim30.contains("uLegacyEmissive"));
        assertTrue(prim30.contains("max(0.004, uAlphaCutoff)"));
    }
}
