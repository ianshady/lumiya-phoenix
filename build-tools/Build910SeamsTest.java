import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.ui.render.WorldViewActivity;
import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import sun.misc.Unsafe;

/** BUILD 9.11 clean: chat-keyboard IME seam and the
 * unchanged alpha gate. The 9.10 BODYTE/BODYPROBE staging
 * assertions were removed with the diagnostics. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build910SeamsTest {

    @Test
    public void alphaGateSeamUnchanged() throws Exception {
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
        // Stored top byte 0xFF means actual alpha 0: culled.
        assertEquals(0, (int) (Integer) m.invoke(prim, 0xFF000000, null, null, 0f, 1, true));
        // Stored 0 means actual white opaque: opaque pass.
        assertEquals(1, (int) (Integer) m.invoke(prim, 0, null, null, 0f, 1, true));
        // Stored top byte 0x80 means actual alpha 127: transparent pass.
        assertEquals(2, (int) (Integer) m.invoke(prim, 0x80000000, null, null, 0f, 1, true));
    }

    @Test
    public void imePaddingSeam() {
        assertEquals(0, WorldViewActivity.imeBottomPadding(0));
        assertEquals(812, WorldViewActivity.imeBottomPadding(812));
        assertEquals(0, WorldViewActivity.imeBottomPadding(-5));
    }

    @Test
    public void imeSourcePins() throws Exception {
        String wv = new String(Files.readAllBytes(Paths.get(
                "../app/src/main/java/com/lumiyaviewer/lumiya/ui/render/WorldViewActivity.java")),
                StandardCharsets.UTF_8);
        assertTrue(wv.contains("installImeInsets(worldViewBinding)"));
        assertTrue(wv.contains("WindowInsetsCompat.Type.ime()"));
        // Full-screen 9.3 state retained.
        assertTrue(wv.contains("setDecorFitsSystemWindows(false)"));
        assertTrue(wv.contains("neutralizeContentInsets(worldViewBinding.insetsBackground)"));
    }
}
