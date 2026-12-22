import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import java.nio.file.*;
import androidx.preference.ListPreference;
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class Build990SeamsTest {
    @Test public void adaptiveRenderScaleSummaryDoesNotCrashListPreference() {
        // Exact 9.89 summary shape: ListPreference.getSummary() runs
        // String.format(summary, entry), so a bare % throws
        // UnknownFormatConversionException when the Performance
        // options page binds (Adaptive on).
        ListPreference p = new ListPreference(RuntimeEnvironment.getApplication());
        p.setEntries(new CharSequence[]{"75%"});
        p.setEntryValues(new CharSequence[]{"75"});
        p.setValue("75");
        p.setSummary("Adaptive level 1 - now 64%% (your setting 75%%)");
        assertEquals("Adaptive level 1 - now 64% (your setting 75%)",
                String.valueOf(p.getSummary()));
    }
    @Test public void settingsFragmentEscapesListPreferenceSummaries() throws Exception {
        String sf = new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/ui/settings/SettingsFragment.java")), "UTF-8");
        // The escape must live in setAdaptiveSummary so no future
        // Adaptive summary can reintroduce a bare-% crash.
        int i = sf.indexOf("private void setAdaptiveSummary");
        assertTrue(i >= 0);
        String body = sf.substring(i, Math.min(sf.length(), i + 900));
        assertTrue(body.contains("instanceof ListPreference"));
        // BUILD 9.94: avatar EditText summary formats too.
        assertTrue(body.contains("instanceof FriendlyEditTextPreference"));
        assertTrue(body.contains("replace(\"%\", \"%%\")"));
    }
}
