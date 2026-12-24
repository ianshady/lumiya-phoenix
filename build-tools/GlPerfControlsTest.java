import android.content.SharedPreferences;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.ui.render.RenderSettings;


import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

// BUILD 62 -- rig proof for the two FPS-lever controls ported from
// the Aurora line (texture size, key gl_texture_size; render
// scale, key gl_render_scale).
//
// What is host-provable, and proven here against the production
// classes:
//  - RenderSettings' snapping: stored values land on the control's
//    tiers/steps, off-tier or unparseable values fall back to the
//    defaults (512 / 75), and the pre-existing drawDistance /
//    avatarCountLimit parsing is untouched.
//  - GlobalOptions.parseTextureSizeCap (the decode gate's own
//    parser, exercised by reflection): the same tier table.
//  - GlobalOptions' constructor default for textureSizeCap: 512.
//  - RenderSettings.scaledSurfaceSize: the fixed-surface
//    arithmetic, including the PIX cross-check against the Aurora
//    line's staged figure for Nessa's panel (1080x2243 at 75% =
//    810x1682 = 1,362,420 — the PIX her test13 log carried).
//
// What is NOT host-provable and is device-verdict territory (the
// build notes say so): the native decompress() honouring the
// max-dimension arguments (the gate's branch choice is verified
// at bytecode level in the shipped classes instead), and
// SurfaceHolder.setFixedSize's presentation on a real panel.
//
// Main-method harness (OpenJPEGFormatTest / C31InternTest
// precedent).
public class GlPerfControlsTest {
    static int failures = 0;

    static void check(String name, boolean ok, String detail) {
        System.out.println((ok ? "PASS " : "FAIL ") + name + " :: " + detail);
        if (!ok) failures++;
    }

    static void checkEq(String name, int expected, int actual) {
        check(name, expected == actual, "expected " + expected + " got " + actual);
    }

    /** Minimal SharedPreferences backed by a map (the interface is
     *  all RenderSettings' constructor touches). */
    static final class StubPrefs implements SharedPreferences {
        final Map<String, Object> map = new HashMap<>();
        StubPrefs with(String k, Object v) { map.put(k, v); return this; }
        public String getString(String k, String def) { Object v = map.get(k); return v instanceof String ? (String) v : def; }
        public Set<String> getStringSet(String k, Set<String> def) { return def; }
        public int getInt(String k, int def) { Object v = map.get(k); return v instanceof Integer ? (Integer) v : def; }
        public long getLong(String k, long def) { Object v = map.get(k); return v instanceof Long ? (Long) v : def; }
        public float getFloat(String k, float def) { Object v = map.get(k); return v instanceof Float ? (Float) v : def; }
        public boolean getBoolean(String k, boolean def) { Object v = map.get(k); return v instanceof Boolean ? (Boolean) v : def; }
        public boolean contains(String k) { return map.containsKey(k); }
        public Map<String, ?> getAll() { return map; }
        public Editor edit() { throw new UnsupportedOperationException(); }
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) { }
        public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) { }
    }

    public static void main(String[] args) throws Exception {
        // ---- RenderSettings snapping tables ----
        checkEq("snapTextureSize 256", 256, RenderSettings.snapTextureSize(256));
        checkEq("snapTextureSize 512", 512, RenderSettings.snapTextureSize(512));
        checkEq("snapTextureSize 1024", 1024, RenderSettings.snapTextureSize(1024));
        checkEq("snapTextureSize 300 -> 512", 512, RenderSettings.snapTextureSize(300));
        checkEq("snapTextureSize 2048 -> 512", 512, RenderSettings.snapTextureSize(2048));
        checkEq("snapTextureSize 0 -> 512", 512, RenderSettings.snapTextureSize(0));
        checkEq("snapRenderScale 100", 100, RenderSettings.snapRenderScale(100));
        checkEq("snapRenderScale 85", 85, RenderSettings.snapRenderScale(85));
        checkEq("snapRenderScale 75", 75, RenderSettings.snapRenderScale(75));
        checkEq("snapRenderScale 67", 67, RenderSettings.snapRenderScale(67));
        checkEq("snapRenderScale 50", 50, RenderSettings.snapRenderScale(50));
        checkEq("snapRenderScale 60 -> 75", 75, RenderSettings.snapRenderScale(60));
        checkEq("snapRenderScale 0 -> 75", 75, RenderSettings.snapRenderScale(0));

        // ---- RenderSettings construction from stored prefs ----
        RenderSettings def = new RenderSettings(new StubPrefs());
        checkEq("default textureSize", 512, def.textureSize);
        checkEq("default renderScale", 75, def.renderScale);
        checkEq("default drawDistance (unchanged)", 20, def.drawDistance);
        checkEq("default avatarCountLimit (9.122 Firestorm 12)", 12, def.avatarCountLimit);

        RenderSettings stored = new RenderSettings(new StubPrefs()
                .with("gl_texture_size", "256").with("gl_render_scale", "50")
                .with("drawDistance", "128").with("avatarCountLimit", "10"));
        checkEq("stored textureSize 256", 256, stored.textureSize);
        checkEq("stored renderScale 50", 50, stored.renderScale);
        checkEq("stored drawDistance 128 (unchanged)", 128, stored.drawDistance);
        checkEq("stored avatarCountLimit 10 (unchanged)", 10, stored.avatarCountLimit);

        RenderSettings garbage = new RenderSettings(new StubPrefs()
                .with("gl_texture_size", "abc").with("gl_render_scale", "60"));
        checkEq("garbage textureSize -> 512", 512, garbage.textureSize);
        checkEq("off-step renderScale 60 -> 75", 75, garbage.renderScale);

        // ---- GlobalOptions' gate parser + field default ----
        Method parse = GlobalOptions.class.getDeclaredMethod("parseTextureSizeCap", String.class);
        parse.setAccessible(true);
        checkEq("gate parse 256", 256, (Integer) parse.invoke(null, "256"));
        checkEq("gate parse 512", 512, (Integer) parse.invoke(null, "512"));
        checkEq("gate parse 1024", 1024, (Integer) parse.invoke(null, "1024"));
        checkEq("gate parse null -> 512", 512, (Integer) parse.invoke(null, (String) null));
        checkEq("gate parse abc -> 512", 512, (Integer) parse.invoke(null, "abc"));
        checkEq("gate parse 2048 -> 512", 512, (Integer) parse.invoke(null, "2048"));
        checkEq("GlobalOptions textureSizeCap default", 512,
                GlobalOptions.INSTANCE.getInstance().textureSizeCap);

        // ---- fixed-surface arithmetic ----
        checkEq("scaled 1080 @100", 1080, RenderSettings.scaledSurfaceSize(1080, 100));
        checkEq("scaled 1080 @75", 810, RenderSettings.scaledSurfaceSize(1080, 75));
        checkEq("scaled 2243 @75", 1682, RenderSettings.scaledSurfaceSize(2243, 75));
        checkEq("scaled 1080 @50", 540, RenderSettings.scaledSurfaceSize(1080, 50));
        checkEq("scaled 2243 @50", 1122, RenderSettings.scaledSurfaceSize(2243, 50));
        checkEq("scaled 3 @50 clamps", 2, RenderSettings.scaledSurfaceSize(3, 50));
        checkEq("scaled 1 @50 clamps", 1, RenderSettings.scaledSurfaceSize(1, 50));
        int pix75 = RenderSettings.scaledSurfaceSize(1080, 75)
                * RenderSettings.scaledSurfaceSize(2243, 75);
        checkEq("PIX at 75% on 1080x2243 (Aurora test13 cross-check)", 1362420, pix75);

        System.out.println(failures == 0 ? "GlPerfControlsTest: ALL PASS"
                : "GlPerfControlsTest: " + failures + " FAILURES");
        System.exit(failures == 0 ? 0 : 1);
    }
}
