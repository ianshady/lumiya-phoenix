import android.content.SharedPreferences;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.ui.render.RenderSettings;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

// BUILD 7.1 -- rig proof for the materials toggle (materials-
// specular-audit.md S5 step 0): key gl_materials, a
// CheckBoxPreference "Materials" in preferences_3d_perf.xml
// beside the build-62 controls, default ON in 7.1 -- flipped
// to default OFF in build 7.6 by Nessa's ruling (the four
// sites are pinned individually by MaterialsDefaultTest).
//
// Proven here against the production classes:
//  - RenderSettings.materialsEnabled: absent key -> false,
//    stored false -> false, stored true -> true.
//  - GlobalOptions.materialsEnabled: field default false (the
//    value RenderContext stages when no preference was ever
//    written; updateFromPreferences reads the same key with
//    the same default -- pinned by source inspection in the
//    build notes).
//  - The preferences XML carries the control with
//    defaultValue false under the gl_materials key.
//
// Main-method harness (GlPerfControlsTest precedent). Arg 0,
// when given, is the tree root used for the XML pin.
public class MaterialsToggleSettingsTest {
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

    public static void main(String[] args) throws Exception {
        check("RenderSettings default (key absent) is OFF",
                !new RenderSettings(new StubPrefs()).materialsEnabled,
                "gl_materials absent -> materialsEnabled false");
        check("RenderSettings stored false is OFF",
                !new RenderSettings(new StubPrefs().with("gl_materials", Boolean.FALSE)).materialsEnabled,
                "gl_materials=false -> materialsEnabled false");
        check("RenderSettings stored true is ON",
                new RenderSettings(new StubPrefs().with("gl_materials", Boolean.TRUE)).materialsEnabled,
                "gl_materials=true -> materialsEnabled true");
        check("GlobalOptions field default is OFF",
                !GlobalOptions.INSTANCE.getInstance().materialsEnabled,
                "materialsEnabled field initialiser false");

        String root = args.length > 0 ? args[0]
                : "/home/hatch/workspace/lumiya-port-line";
        File xml = new File(root, "app/src/main/res/xml/preferences_3d_perf.xml");
        String src = new String(Files.readAllBytes(xml.toPath()), StandardCharsets.UTF_8);
        check("preferences_3d_perf.xml carries the gl_materials control",
                src.contains("gl_materials"), "key present in " + xml.getPath());
        check("the control defaults OFF in XML",
                src.contains("gl_materials") && src.substring(src.indexOf("gl_materials")).contains("defaultValue=\"false\""),
                "defaultValue=false follows the gl_materials key");

        System.out.println(failures == 0 ? "ALL PASS" : ("FAILURES: " + failures));
        if (failures != 0) System.exit(1);
    }
}
