import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import android.widget.TextView;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.login.WhatsNewActivity;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class WhatsNewTest {
    @Test
    public void whatsNewShowsVersion39AndPhoenixNotes() {
        WhatsNewActivity act = Robolectric.buildActivity(WhatsNewActivity.class).create().start().resume().get();
        TextView caption = (TextView) act.findViewById(R.id.whatsnewCaption);
        TextView body = (TextView) act.findViewById(R.id.whatsnewText);
        System.out.println("WHATSNEW CAPTION: " + caption.getText());
        String text = body.getText().toString();
        System.out.println("WHATSNEW BODY CHARS: " + text.length());
        // BUILD 9.48: rig resources are the current base APK
        // (testroot-160), so the caption carries the real
        // versionName instead of build 39's.
        assertTrue("caption should carry the current version",
                caption.getText().toString()
                        .startsWith("What's new in version 9."));
        assertTrue("body should list the transparency restoration (build 38)",
                text.contains("Restored transparent texture handling to the build 32 behaviour"));
        assertTrue("body should list the texture refresh button (build 39)",
                text.contains("Texture refresh button: reloads all textures around you, like the desktop viewer's texture refresh"));
        assertFalse("build 37 scripted-alpha line must be replaced",
                text.contains("Scripted transparency works on material faces again"));
        assertFalse("build 36/37 transparency-ordering line must be replaced",
                text.contains("Fixed transparent items"));
        assertTrue("body should list the recovery note", text.contains("Lumiya Phoenix is back"));
        assertTrue("body should list animesh", text.contains("Animesh"));
        assertTrue("body should list the worn animesh fix (build 37)",
                text.contains("Worn animesh fixed"));
        assertTrue("body should state the own-skeleton behaviour (build 37)",
                text.contains("its own skeleton"));
        assertTrue("body should list the sound fix (build 38, married in 39)",
                text.contains("governed by the Ambient sounds setting"));
        assertTrue("body should list the camera save/reset (build 43, capture fixed in the build 35 release)",
                text.contains("Camera position can now be saved and reset from the camera button"));
        assertTrue("body should state the saved framing is kept on leaving camera mode (build 35 release)",
                text.contains("keeps that position when you leave camera mode"));
        assertFalse("build 42 floating-panel line must be replaced",
                text.contains("Camera window is now a floating panel you can drag"));
        assertFalse("build 40 camera line must be replaced",
                text.contains("Camera window: position the camera with arrow buttons"));
        assertTrue("body should list the facing-flip fix (build 41, married in 42)",
                text.contains("snapping to face the wrong way"));
        assertFalse("build 36 worn line must be replaced",
                text.contains("Animesh can now be worn"));
        assertTrue("body should list the run toggle", text.contains("Run toggle"));
        assertTrue("body should list BOM fix", text.contains("Baked-on-mesh (BOM)"));
        assertFalse("stock 3.4.2 notes must be gone", text.contains("Oreo"));
    }
}
