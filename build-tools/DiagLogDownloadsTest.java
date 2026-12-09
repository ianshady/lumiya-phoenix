import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;

import com.lumiyaviewer.lumiya.DiagLog;
import com.lumiyaviewer.lumiya.LumiyaApp;

import java.io.File;
import java.io.FileNotFoundException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * BUILD 64 -- the missing-log gate: build 63's DiagLog against a
 * fake MediaStore Downloads provider (a real ContentProvider
 * registered for the "media" authority, backed by a temp dir),
 * modelled on the Aurora line's AuroraLogDownloadsTest rig, with
 * the one behaviour that rig's provider did not model and the
 * real MediaProvider has: INSERT UNIQUIFICATION -- an insert
 * whose display name collides with an existing row OR an
 * existing file in Download/ is silently renamed by the
 * provider to "name (1).ext", "name (2).ext", ...
 *
 * Scenarios:
 *  1. fresh insert lands under the canonical name;
 *  2. a STALE canonical row (this app owns the row, its file is
 *     gone -- the post-deletion / post-cleanup state) must not
 *     strand the log in a renamed sibling: the stale row is
 *     deleted and the log lands canonical;
 *  3. a healthy existing canonical file is appended to;
 *  4. a FOREIGN same-named file (exists on disk, no row this app
 *     can see -- e.g. written by an earlier different-package
 *     diag build): the insert is renamed by the provider no
 *     matter what the app does; the log must still land, in the
 *     renamed file, and the sink must honestly report the name
 *     it landed in (diagResolvedName);
 *  5. a REFUSED insert: the failure must be bounded (the file
 *     side latches off after the failure bound instead of
 *     spinning on resolution for the whole session, as build
 *     63's uncounted open failures did), the mirror keeps the
 *     lines, and the next openSession -- the 3D session start --
 *     retries and lands the log once the provider accepts
 *     inserts again (no permanent latch).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class DiagLogDownloadsTest {

    /** A MediaStore-Downloads-shaped provider over a temp dir,
     *  with insert uniquification. */
    public static class FakeDownloadsProvider extends ContentProvider {
        static File root;
        static boolean refuseInsert;
        static final Map<Long, Row> rows = new LinkedHashMap<>();
        static long nextId = 1;

        static class Row {
            final long id;
            final String name;
            final File file;
            boolean stale; // openFile throws, as for a row whose file is gone

            Row(long id, String name, File file) {
                this.id = id;
                this.name = name;
                this.file = file;
            }
        }

        static void reset(File newRoot) {
            root = newRoot;
            refuseInsert = false;
            rows.clear();
            nextId = 1;
        }

        static Row plantStale(String name) {
            Row r = new Row(nextId++, name, new File(root, "Download/" + name));
            r.stale = true; // the file is deliberately never created
            rows.put(r.id, r);
            return r;
        }

        static Row plantHealthy(String name, String content) throws Exception {
            File f = new File(root, "Download/" + name);
            //noinspection ResultOfMethodCallIgnored
            f.getParentFile().mkdirs();
            Files.write(f.toPath(), content.getBytes(StandardCharsets.UTF_8));
            Row r = new Row(nextId++, name, f);
            rows.put(r.id, r);
            return r;
        }

        /** A file on disk with NO row: invisible to this app's
         *  queries, but insert uniquification still sees it. */
        static File plantForeignFile(String name, String content) throws Exception {
            File f = new File(root, "Download/" + name);
            //noinspection ResultOfMethodCallIgnored
            f.getParentFile().mkdirs();
            Files.write(f.toPath(), content.getBytes(StandardCharsets.UTF_8));
            return f;
        }

        @Override
        public boolean onCreate() {
            return true;
        }

        private Row rowFor(Uri uri) {
            try {
                long id = ContentUris.parseId(uri);
                return rows.get(id);
            } catch (Exception e) {
                return null;
            }
        }

        private String uniquify(String name) {
            // The real MediaProvider never lets two entries share
            // a display name inside one directory: a colliding
            // insert is renamed "base (n).ext".
            java.util.function.Predicate<String> taken = candidate -> {
                for (Row r : rows.values()) {
                    if (r.name.equals(candidate)) {
                        return true;
                    }
                }
                return new File(root, "Download/" + candidate).exists();
            };
            if (!taken.test(name)) {
                return name;
            }
            int dot = name.lastIndexOf('.');
            String base = dot > 0 ? name.substring(0, dot) : name;
            String ext = dot > 0 ? name.substring(dot) : "";
            for (int n = 1; ; n++) {
                String candidate = base + " (" + n + ")" + ext;
                if (!taken.test(candidate)) {
                    return candidate;
                }
            }
        }

        @Override
        public Uri insert(Uri uri, ContentValues values) {
            if (refuseInsert) {
                return null;
            }
            String name = uniquify(values.getAsString(MediaStore.Downloads.DISPLAY_NAME));
            File f = new File(root, "Download/" + name);
            try {
                //noinspection ResultOfMethodCallIgnored
                f.getParentFile().mkdirs();
                //noinspection ResultOfMethodCallIgnored
                f.createNewFile();
            } catch (Exception e) {
                return null;
            }
            Row r = new Row(nextId++, name, f);
            rows.put(r.id, r);
            return ContentUris.withAppendedId(uri, r.id);
        }

        @Override
        public Cursor query(Uri uri, String[] projection, String selection,
                            String[] selectionArgs, String sortOrder) {
            if (projection == null) {
                projection = new String[]{MediaStore.Downloads._ID,
                        MediaStore.Downloads.DISPLAY_NAME, MediaStore.Downloads.SIZE,
                        MediaStore.Downloads.RELATIVE_PATH};
            }
            MatrixCursor c = new MatrixCursor(projection);
            Row single = rowFor(uri);
            for (Row r : rows.values()) {
                if (single != null && r != single) {
                    continue;
                }
                if (single == null && selection != null && selectionArgs != null
                        && selection.contains(MediaStore.Downloads.DISPLAY_NAME)
                        && !r.name.equals(selectionArgs[0])) {
                    continue;
                }
                Object[] vals = new Object[projection.length];
                for (int i = 0; i < projection.length; i++) {
                    switch (projection[i]) {
                        case MediaStore.Downloads._ID:
                            vals[i] = r.id;
                            break;
                        case MediaStore.Downloads.DISPLAY_NAME:
                            vals[i] = r.name;
                            break;
                        case MediaStore.Downloads.SIZE:
                            vals[i] = r.file.exists() ? r.file.length() : 0L;
                            break;
                        case MediaStore.Downloads.RELATIVE_PATH:
                            vals[i] = "Download/";
                            break;
                        default:
                            vals[i] = null;
                    }
                }
                c.addRow(vals);
            }
            return c;
        }

        @Override
        public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
            Row r = rowFor(uri);
            if (r == null || r.stale) {
                throw new FileNotFoundException("no such row/file: " + uri);
            }
            return ParcelFileDescriptor.open(r.file, ParcelFileDescriptor.parseMode(mode));
        }

        @Override
        public int delete(Uri uri, String selection, String[] selectionArgs) {
            Row r = rowFor(uri);
            if (r == null) {
                return 0;
            }
            rows.remove(r.id);
            //noinspection ResultOfMethodCallIgnored
            r.file.delete();
            return 1;
        }

        @Override
        public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
            return 1;
        }

        @Override
        public String getType(Uri uri) {
            return "text/plain";
        }
    }

    private File fakeRoot;

    @Before
    public void setUp() throws Exception {
        stopDiagWriter();
        fakeRoot = Files.createTempDirectory("fake-downloads-diag").toFile();
        FakeDownloadsProvider.reset(fakeRoot);
        Robolectric.buildContentProvider(FakeDownloadsProvider.class).create("media");
        // DiagLog starts its writer from LumiyaApp's static
        // context; under Robolectric that is unset, so plant the
        // test application there.
        Field mc = LumiyaApp.class.getDeclaredField("mContext");
        mc.setAccessible(true);
        mc.set(null, RuntimeEnvironment.getApplication());
    }

    /** Stops any writer from a previous test and resets the
     *  sink's process state, using the sink's own rig hooks plus
     *  reflection for the two statics that have no hook. */
    private static void stopDiagWriter() throws Exception {
        DiagLog.diagSetWriterEnabled$app_debug(false);
        long deadline = System.currentTimeMillis() + 8000;
        while (DiagLog.diagWriterRunning$app_debug()
                && System.currentTimeMillis() < deadline) {
            Thread.sleep(20);
        }
        DiagLog.diagQueueClear$app_debug();
        DiagLog.diagMirrorClear$app_debug();
        setStatic("writerStarted", false);
        setStatic("fileLatchedOff", false);
        setStatic("resolvedName", null);
        DiagLog.diagSetWriterEnabled$app_debug(true);
    }

    private static void setStatic(String name, Object value) throws Exception {
        Field f = DiagLog.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(null, value);
    }

    private File downloadsFile(String name) {
        return new File(fakeRoot, "Download/" + name);
    }

    private static String read(File f) throws Exception {
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }

    /** Waits until the named file contains the marker (or the
     *  deadline passes), then returns its content or "". */
    private String awaitContent(File f, String marker, long timeoutMs) throws Exception {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            if (f.exists() && read(f).contains(marker)) {
                return read(f);
            }
            Thread.sleep(50);
        }
        return f.exists() ? read(f) : "";
    }

    @Test
    public void freshInsertLandsCanonical() throws Exception {
        DiagLog.write("MARKER FRESH");
        DiagLog.diagFlush$app_debug(10000);
        File f = downloadsFile("lumiya-debug-log.txt");
        String content = awaitContent(f, "MARKER FRESH", 5000);
        assertTrue("canonical file must hold the line: " + content,
                content.contains("MARKER FRESH"));
        assertTrue("the DIAGLOG header names the canonical file: " + content,
                content.contains("DIAGLOG file=Downloads/lumiya-debug-log.txt"));
        assertEquals("lumiya-debug-log.txt", DiagLog.diagResolvedName$app_debug());
    }

    @Test
    public void staleCanonicalRowDoesNotStrandTheLog() throws Exception {
        FakeDownloadsProvider.plantStale("lumiya-debug-log.txt");
        DiagLog.write("MARKER STALE");
        File canonical = downloadsFile("lumiya-debug-log.txt");
        String content = awaitContent(canonical, "MARKER STALE", 8000);
        assertTrue("the log must land in the canonical file, not a "
                + "renamed sibling; resolved="
                + DiagLog.diagResolvedName$app_debug(), content.contains("MARKER STALE"));
        assertEquals("lumiya-debug-log.txt", DiagLog.diagResolvedName$app_debug());
        assertEquals("the stale row is gone and exactly one live row remains",
                1, FakeDownloadsProvider.rows.size());
    }

    @Test
    public void healthyExistingCanonicalIsAppended() throws Exception {
        FakeDownloadsProvider.plantHealthy("lumiya-debug-log.txt", "PREVIOUS SESSION\n");
        DiagLog.write("MARKER APPEND");
        File f = downloadsFile("lumiya-debug-log.txt");
        String content = awaitContent(f, "MARKER APPEND", 8000);
        assertTrue(content, content.contains("PREVIOUS SESSION"));
        assertTrue(content, content.contains("MARKER APPEND"));
        assertEquals("lumiya-debug-log.txt", DiagLog.diagResolvedName$app_debug());
    }

    @Test
    public void foreignSameNamedFileStillLandsSomewhereNamed() throws Exception {
        FakeDownloadsProvider.plantForeignFile("lumiya-debug-log.txt", "FOREIGN\n");
        DiagLog.write("MARKER FOREIGN");
        // The provider renames our insert; wherever the log
        // lands, the sink must report that name and the header
        // inside the file must agree with it.
        long deadline = System.currentTimeMillis() + 8000;
        String landedName = null;
        while (System.currentTimeMillis() < deadline) {
            landedName = DiagLog.diagResolvedName$app_debug();
            if (landedName != null) {
                File f = downloadsFile(landedName);
                if (f.exists() && read(f).contains("MARKER FOREIGN")) {
                    break;
                }
            }
            Thread.sleep(50);
        }
        assertNotNull("the sink must resolve to some Downloads entry", landedName);
        File landed = downloadsFile(landedName);
        String content = read(landed);
        assertTrue(content, content.contains("MARKER FOREIGN"));
        assertTrue("the header inside the file names the landed file: " + content,
                content.contains("DIAGLOG file=Downloads/" + landedName));
        assertEquals("the foreign file itself is untouched",
                "FOREIGN\n", read(downloadsFile("lumiya-debug-log.txt")));
    }

    @Test
    public void refusedInsertIsBoundedAndRetriedAtSessionStart() throws Exception {
        FakeDownloadsProvider.refuseInsert = true;
        DiagLog.write("MARKER REFUSED");
        // Bounded: the file side must latch off (build 63 spun
        // forever -- its open failures were never counted).
        long deadline = System.currentTimeMillis() + 20000;
        while (DiagLog.diagFileEnabled$app_debug()
                && System.currentTimeMillis() < deadline) {
            Thread.sleep(50);
        }
        assertFalse("the file side must latch off after the failure "
                + "bound instead of spinning", DiagLog.diagFileEnabled$app_debug());
        assertFalse("no file can exist while inserts are refused",
                downloadsFile("lumiya-debug-log.txt").exists());
        boolean mirrored = false;
        for (String l : DiagLog.diagMirror$app_debug()) {
            if (l.contains("MARKER REFUSED")) {
                mirrored = true;
            }
        }
        assertTrue("the mirror keeps the line regardless", mirrored);
        // No permanent latch: the next session start retries,
        // and once the provider accepts inserts the log lands --
        // including the SESSION header the eager open queues.
        FakeDownloadsProvider.refuseInsert = false;
        DiagLog.openSession(RuntimeEnvironment.getApplication());
        File f = downloadsFile("lumiya-debug-log.txt");
        String content = awaitContent(f, "DIAGLOG SESSION", 8000);
        assertTrue("the retried session must land its header: " + content,
                content.contains("DIAGLOG SESSION"));
        assertTrue(content, content.contains("DIAGLOG file=Downloads/lumiya-debug-log.txt"));
        assertEquals("lumiya-debug-log.txt", DiagLog.diagResolvedName$app_debug());
    }

    @Test
    public void eagerOpenLeavesAFileWithNoProbeLines() throws Exception {
        // The build-64 hardening on its own: a 3D session that
        // fires no probe at all still leaves the Downloads file,
        // proving the logger lived.
        DiagLog.openSession(RuntimeEnvironment.getApplication());
        File f = downloadsFile("lumiya-debug-log.txt");
        String content = awaitContent(f, "DIAGLOG SESSION", 8000);
        assertTrue(content, content.contains("DIAGLOG file=Downloads/lumiya-debug-log.txt"));
        assertTrue(content, content.contains("DIAGLOG SESSION"));
        assertEquals("lumiya-debug-log.txt", DiagLog.diagResolvedName$app_debug());
    }
}
