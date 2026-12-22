import android.content.SharedPreferences;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.ui.render.RenderSettings;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

// BUILD 7.6 -- rig proof for F2 (Nessa's ruling, 2026-12-08
// 17:40 MST): the Materials setting (key gl_materials) must
// DEFAULT OFF, so the material shaders never crash a user
// whose device cannot handle them; anyone able to use it can
// turn it on. The default is expressed in exactly four places
// and all four are pinned here so it cannot drift back on at
// one site only:
//
//   1. preferences_3d_perf.xml -- the CheckBoxPreference's
//      android:defaultValue (source pin + the control's own
//      declaration).
//   2. GlobalOptions.updateFromPreferences -- the
//      getBoolean("gl_materials", ...) load default (source
//      pin; the load itself needs a live Context, the
//      MaterialsToggleSettingsTest precedent).
//   3. GlobalOptions.materialsEnabled -- the field initialiser,
//      the pre-load value RenderContext stages (RUNTIME check
//      in this fresh JVM: nothing has loaded preferences).
//   4. RenderSettings -- the settings screen's own
//      getBoolean("gl_materials", ...) read (RUNTIME check:
//      absent key -> false; a STORED true still reads true --
//      defaults govern only installs with no stored value).
//
// Main-method harness (MaterialsToggleSettingsTest precedent).
// Arg 0, when given, is the tree root used for the source pins.
public class MaterialsDefaultTest {
    static int failures = 0;

    static void check(String name, boolean ok, String detail) {
        System.out.println((ok ? "PASS " : "FAIL ") + name + " :: " + detail);
        if (!ok) failures++;
    }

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

    static String read(File f) throws Exception {
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws Exception {
        // Site 4 (runtime): RenderSettings with no stored value.
        check("RenderSettings default (key absent) is OFF",
                !new RenderSettings(new StubPrefs()).materialsEnabled,
                "gl_materials absent -> materialsEnabled false");
        check("RenderSettings stored true still reads ON",
                new RenderSettings(new StubPrefs().with("gl_materials", Boolean.TRUE)).materialsEnabled,
                "a stored choice is unaffected by the default");
        check("RenderSettings stored false reads OFF",
                !new RenderSettings(new StubPrefs().with("gl_materials", Boolean.FALSE)).materialsEnabled,
                "gl_materials=false -> materialsEnabled false");

        // Site 3 (runtime): the GlobalOptions field initialiser.
        check("GlobalOptions field default is OFF",
                !GlobalOptions.INSTANCE.getInstance().materialsEnabled,
                "materialsEnabled field initialiser false");

        // Source pins for sites 1, 2, 4 (and 3's declaration).
        String root = args.length > 0 ? args[0]
                : "/home/hatch/workspace/lumiya-port-line";
        String xml = read(new File(root, "app/src/main/res/xml/preferences_3d_perf.xml"));
        int keyAt = xml.indexOf("gl_materials");
        int elemEnd = keyAt >= 0 ? xml.indexOf("/>", keyAt) : -1;
        String element = (keyAt >= 0 && elemEnd > keyAt) ? xml.substring(keyAt, elemEnd) : "";
        check("site 1: preferences XML defaults gl_materials OFF",
                element.contains("defaultValue=\"false\"")
                        && !element.contains("defaultValue=\"true\""),
                "the gl_materials element itself carries defaultValue=false");

        String globalOptions = read(new File(root,
                "app/src/main/java/com/lumiyaviewer/lumiya/GlobalOptions.java"));
        check("site 2: GlobalOptions load default is OFF",
                // BUILD 9.96: safePrefBoolean read, default OFF.
                globalOptions.contains("\"gl_materials\", false)")
                        && !globalOptions.contains("\"gl_materials\", true)"),
                "updateFromPreferences reads gl_materials with default false");
        check("site 3: GlobalOptions field initialiser is false in source",
                globalOptions.contains("public boolean materialsEnabled = false;")
                        && !globalOptions.contains("public boolean materialsEnabled = true;"),
                "field declaration carries = false");

        String renderSettings = read(new File(root,
                "app/src/main/java/com/lumiyaviewer/lumiya/ui/render/RenderSettings.java"));
        check("site 4: RenderSettings read default is OFF in source",
                renderSettings.contains("getBoolean(\"gl_materials\", false)")
                        && !renderSettings.contains("getBoolean(\"gl_materials\", true)"),
                "RenderSettings reads gl_materials with default false");

        System.out.println(failures == 0 ? "ALL PASS" : ("FAILURES: " + failures));
        if (failures != 0) System.exit(1);
    }
}
