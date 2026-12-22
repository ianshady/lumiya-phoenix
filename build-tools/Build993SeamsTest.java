import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.file.*;
/* BUILD 9.93: terrain textures + HQ textures off FPS paradox,
 * plus sky-only return to 3D. Terrain was construction-time
 * only (toggle took effect across a RenderContext recreation
 * cold-start); HQ-off forced serialized low-size
 * re-decode/re-encode; surface recreation kept a stale
 * renderer-lifetime initial-update boolean. */
public class Build993SeamsTest {
    private static String read(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(p)), "UTF-8");
    }
    private static String src(String p) throws Exception {
        return read("../app/src/main/java/com/lumiyaviewer/lumiya/" + p);
    }
    @Test public void terrainSettingIsLive() throws Exception {
        String store = src("render/DrawableStore.java");
        assertTrue(store.contains("always construct the terrain texture"));
        assertFalse(store.contains("gLTerrainTextureCache = null"));
        String patch = src("render/terrain/DrawableTerrainPatch.java");
        assertTrue(patch.contains("ensureTextureRequested"));
        assertTrue(patch.contains("textured ? this.texture : null"));
        assertTrue(patch.contains(
            "GlobalOptions.INSTANCE.getInstance().terrainTextures"));
        String entry = src("render/spatial/DrawListTerrainEntry.java");
        assertFalse(entry.contains("import java.lang.ref.WeakReference;"));
        assertFalse(entry.contains("WeakReference<DrawableTerrainPatch>"));
        assertTrue(entry.contains(
            "private volatile DrawableTerrainPatch drawablePatch"));
        String cap = src("res/terrain/TerrainGeometryCache.java");
        assertTrue(cap.contains(
            "fixedBytes(\"TerrainGeometryCache\", 8, 256,"));
    }
    @Test public void hqOffNoChurn() throws Exception {
        String gl = src("render/glres/textures/GLTextureCache.java");
        assertTrue(gl.contains(
            "Math.max(openJPEG.width, openJPEG.height) > 128"));
        String tc = src("res/textures/TextureCache.java");
        assertTrue(tc.contains("HQ-off must not re-decode"));
        assertTrue(tc.contains("File hqResourceFile = getResourceFile(params, true)"));
        String face = src("render/drawable/DrawableFaceTexture.java");
        assertTrue(face.contains("verdictDimension"));
        assertTrue(face.contains(
            "landedDimension >= this.verdictDimension"));
        assertTrue(face.contains("(this.verdictDimension << 3)"));
    }

    @Test public void returnTo3dReinitializesSpatialIndex()
            throws Exception {
        String renderer = src("render/WorldViewRenderer.java");
        assertFalse(renderer.contains("this.initialUpdateDone"));
        assertTrue(renderer.contains(
            "private volatile SpatialObjectIndex initialUpdateCompletedFor"));
        assertTrue(renderer.contains(
            "private volatile int initialUpdateGeneration"));
        assertTrue(renderer.contains(
            "this.initialUpdateCompletedFor == spatialObjectIndex"));
        assertTrue(renderer.contains(
            "spatialObjectIndex.completeInitialUpdate()"));
        assertTrue(renderer.contains(
            "this.initialUpdateCompletedFor = spatialObjectIndex"));
        int surface = renderer.indexOf(
            "public final void onSurfaceCreated(GL10 gl10, EGLConfig eglConfig, boolean useExternalTextures)");
        int setContext = renderer.indexOf(
            "this.renderContext.set(rc);", surface);
        int invalidate = renderer.indexOf(
            "invalidateInitialSpatialUpdate();", setContext);
        int queue = renderer.indexOf(
            "execute(this.initSpatialIndexRunnable)", setContext);
        assertTrue(surface >= 0 && setContext > surface);
        assertTrue(invalidate > setContext && queue > invalidate);
        String view = src("ui/render/WorldSurfaceView.java");
        assertTrue(view.contains("setPreserveEGLContextOnPause(true)"));
        assertTrue(renderer.contains(
            "exception-isolated initial update"));
        String parcel = src("slproto/SLParcelInfo.java");
        assertTrue(parcel.contains("per-root isolation"));
        String index = src("render/spatial/SpatialObjectIndex.java");
        assertTrue(index.contains(
            "initialUpdateCompleted && !this.indexDisabled"));
    }
}
