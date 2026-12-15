import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.EnumMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.google.common.cache.Cache;

import com.lumiyaviewer.lumiya.render.DrawableStore;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarPart;
import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.render.glres.GLSyncLoadQueue;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.ResourceMemoryCache;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.res.textures.TextureCompressedCache;
import com.lumiyaviewer.lumiya.res.textures.TextureRefresher;
import com.lumiyaviewer.lumiya.slproto.avatar.AvatarTextureFaceIndex;
import com.lumiyaviewer.lumiya.slproto.avatar.MeshIndex;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;

import sun.misc.Unsafe;

/**
 * BUILD 39 (release line): the texture refresh button's invalidation
 * selection logic, pinned against a fixture scene.
 *
 * Fixture: two DrawablePrims built on the real sleeves mesh (8 faces):
 * prim A carries texture X on faces 0-3 and shared texture Z on 4-7;
 * prim B carries Y on 0-3 and Z on 4-7. One full DrawableAvatar (Unsafe
 * fixture, the AnimeshControlAvatarTest idiom) holds one body part
 * whose face texture is baked texture W. A control texture V is seeded
 * everywhere but used by nothing in the scene.
 *
 * The refresh must report exactly 4 distinct textures (X, Y, Z, W) and,
 * for each of them: delete the decoded raw files (both quality
 * variants) and both compressed .jp2 paths, clear the fetch-failure
 * bookkeeping (cooldown / streak / settled-failure), invalidate the
 * decoded-image cache (TextureCache) and the GL texture cache, and
 * reset the face holders (requested flag cleared, loaded texture
 * dropped) so they re-request. BUILD 9.36: the alpha-layer verdict
 * is deliberately NOT cleared -- verdicts are sticky across unload
 * so classification cannot flip opaque mid-reload (the LaraX
 * sheer-layer vanish); only a landing overwrites them. The control
 * texture V must be untouched in every layer. An empty store refreshes
 * 0 textures without throwing, and a second press is a no-op-safe
 * repeat selecting the same set.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class TextureRefreshTest {

    static final String SLEEVES =
            "/home/hatch/workspace/lumiya-rebuild-work/harness/assets-probe/f22e8315-bf35-a90f-398a-7859f40305ac.mesh";
    static final UUID SLEEVES_ID =
            UUID.fromString("f22e8315-bf35-a90f-398a-7859f40305ac");

    static final UUID TEX_X = UUID.fromString("11111111-1111-1111-1111-111111111111");
    static final UUID TEX_Y = UUID.fromString("22222222-2222-2222-2222-222222222222");
    static final UUID TEX_Z = UUID.fromString("33333333-3333-3333-3333-333333333333");
    static final UUID TEX_W = UUID.fromString("44444444-4444-4444-4444-444444444444");
    static final UUID TEX_V = UUID.fromString("55555555-5555-5555-5555-555555555555");
    static final UUID AVATAR_ID = UUID.fromString("66666666-6666-6666-6666-666666666666");

    static Unsafe unsafe() throws Exception {
        Field f = Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (Unsafe) f.get(null);
    }

    static void setField(Object target, Class<?> cls, String name, Object value) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    static Object getField(Object target, Class<?> cls, String name) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    static SLTextureEntryFace face(UUID texID) {
        MutableSLTextureEntryFace m = new MutableSLTextureEntryFace(-1);
        m.setRGBA(0x003A7BC2);
        m.setTextureID(texID);
        m.setRepeatU(1.0f);
        m.setRepeatV(1.0f);
        m.setOffsetU(0.0f);
        m.setOffsetV(0.0f);
        m.setRotation(0.0f);
        m.setGlow(0.0f);
        return SLTextureEntryFace.create(m);
    }

    /** TE whose first 4 faces use texA and the next 4 use texB. */
    static SLTextureEntry textureEntry(UUID texA, UUID texB) {
        SLTextureEntryFace[] faces = new SLTextureEntryFace[32];
        for (int i = 0; i < 8; i++) {
            faces[i] = face(i < 4 ? texA : texB);
        }
        return SLTextureEntry.create(face(texA), faces);
    }

    static PrimDrawParams params(UUID texA, UUID texB) {
        PrimVolumeParams volume = new PrimVolumeParams();
        volume.SculptID = SLEEVES_ID;
        volume.SculptType = PrimVolumeParams.LL_SCULPT_TYPE_MESH;
        return new PrimDrawParams(volume, textureEntry(texA, texB));
    }

    static DrawableStore newStore() {
        return new DrawableStore(new GLSyncLoadQueue(), true, 100, false, 100, new Object());
    }

    static void touch(File f) throws Exception {
        f.getParentFile().mkdirs();
        FileOutputStream out = new FileOutputStream(f);
        out.write(0x42);
        out.close();
        assertTrue("seeded file must exist: " + f, f.exists());
    }

    static void seedTextureFiles(TextureCache tc, DrawableTextureParams p) throws Exception {
        touch(tc.getResourceFile(p, true));
        touch(tc.getResourceFile(p, false));
        touch(tc.getTextureCompressedFile(p));
        touch(tc.getTextureCompressedFileOld(p));
    }

    static void assertTextureFilesGone(TextureCache tc, DrawableTextureParams p, String label) {
        assertFalse(label + " raw hq must be deleted", tc.getResourceFile(p, true).exists());
        assertFalse(label + " raw lq must be deleted", tc.getResourceFile(p, false).exists());
        assertFalse(label + " jp2 must be deleted", tc.getTextureCompressedFile(p).exists());
        assertFalse(label + " jp2 (old path) must be deleted", tc.getTextureCompressedFileOld(p).exists());
    }

    static void assertTextureFilesPresent(TextureCache tc, DrawableTextureParams p, String label) {
        assertTrue(label + " raw hq must survive", tc.getResourceFile(p, true).exists());
        assertTrue(label + " raw lq must survive", tc.getResourceFile(p, false).exists());
        assertTrue(label + " jp2 must survive", tc.getTextureCompressedFile(p).exists());
        assertTrue(label + " jp2 (old path) must survive", tc.getTextureCompressedFileOld(p).exists());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static ConcurrentHashMap<String, Object> fetchMap(TextureCompressedCache cc, String name) throws Exception {
        Field f = TextureCompressedCache.class.getDeclaredField(name);
        f.setAccessible(true);
        return (ConcurrentHashMap) f.get(cc);
    }

    static void seedFetchState(TextureCompressedCache cc, UUID uuid) throws Exception {
        long future = System.currentTimeMillis() + 60000L;
        fetchMap(cc, "fetchCooldownUntil").put(uuid.toString(), future);
        fetchMap(cc, "settledFailed").put(uuid.toString(), future);
        fetchMap(cc, "fetchFailureStreak").put(uuid.toString(), 2);
    }

    static void assertFetchStateCleared(TextureCompressedCache cc, UUID uuid, String label) throws Exception {
        assertNull(label + " cooldown must be cleared", fetchMap(cc, "fetchCooldownUntil").get(uuid.toString()));
        assertNull(label + " settled-failure must be cleared", fetchMap(cc, "settledFailed").get(uuid.toString()));
        assertNull(label + " failure streak must be cleared", fetchMap(cc, "fetchFailureStreak").get(uuid.toString()));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static Cache<Object, Object> finalResults(Object cache) throws Exception {
        Field f = ResourceMemoryCache.class.getDeclaredField("finalResults");
        f.setAccessible(true);
        return (Cache) f.get(cache);
    }

    @Test
    public void refreshSelectsSceneTexturesAndInvalidatesEveryLayer() throws Exception {
        DrawableStore store = newStore();
        DrawableGeometry geometry = new DrawableGeometry(new MeshData(new File(SLEEVES)));

        PrimDrawParams paramsA = params(TEX_X, TEX_Z);
        PrimDrawParams paramsB = params(TEX_Y, TEX_Z);
        DrawablePrim primA = new DrawablePrim(paramsA, geometry);
        DrawablePrim primB = new DrawablePrim(paramsB, geometry);
        store.primCache.CompleteRequest(new com.lumiyaviewer.lumiya.res.geometry.PrimCache.Key(paramsA, 0), primA, Collections.emptySet());
        store.primCache.CompleteRequest(new com.lumiyaviewer.lumiya.res.geometry.PrimCache.Key(paramsB, 0), primB, Collections.emptySet());

        // Avatar fixture: one body part holding baked texture W.
        DrawableTextureParams bakedW = DrawableTextureParams.create(
                TEX_W, AvatarTextureFaceIndex.TEX_HEAD_BAKED, AVATAR_ID);
        DrawableAvatarPart part = (DrawableAvatarPart) unsafe().allocateInstance(DrawableAvatarPart.class);
        setField(part, DrawableAvatarPart.class, "texture", new DrawableFaceTexture(bakedW));
        DrawableAvatar avatar = (DrawableAvatar) unsafe().allocateInstance(DrawableAvatar.class);
        EnumMap<MeshIndex, DrawableAvatarPart> parts = new EnumMap<>(MeshIndex.class);
        parts.put(MeshIndex.MESH_ID_HEAD, part);
        setField(avatar, DrawableAvatar.class, "parts", parts);
        SLObjectAvatarInfo avatarInfo = new SLObjectAvatarInfo(AVATAR_ID, UUID.randomUUID(), false);
        store.drawableAvatarCache.put(avatarInfo, avatar);

        DrawableTextureParams pX = DrawableTextureParams.create(TEX_X, TextureClass.Prim);
        DrawableTextureParams pY = DrawableTextureParams.create(TEX_Y, TextureClass.Prim);
        DrawableTextureParams pZ = DrawableTextureParams.create(TEX_Z, TextureClass.Prim);
        DrawableTextureParams pV = DrawableTextureParams.create(TEX_V, TextureClass.Prim);

        TextureCache textureCache = TextureCache.getInstance();
        TextureCompressedCache compressedCache = textureCache.getTextureCompressedCache();
        assertNotNull(compressedCache);

        // Seed disk state for the scene textures and the control.
        seedTextureFiles(textureCache, pX);
        seedTextureFiles(textureCache, pY);
        seedTextureFiles(textureCache, pZ);
        seedTextureFiles(textureCache, bakedW);
        seedTextureFiles(textureCache, pV);

        // Seed fetch-failure bookkeeping for X (scene) and V (control).
        seedFetchState(compressedCache, TEX_X);
        seedFetchState(compressedCache, TEX_V);

        // Seed cached results at the decoded and GL layers.
        Object sentinel = new Object();
        finalResults(textureCache).put(pX, sentinel);
        finalResults(textureCache).put(pV, sentinel);
        finalResults(store.glTextureCache).put(pX, sentinel);
        finalResults(store.glTextureCache).put(pV, sentinel);

        // Mark prim A's first face as mid-request with an alpha layer.
        DrawableFaceTexture[] facesA =
                (DrawableFaceTexture[]) getField(primA, DrawablePrim.class, "FaceTextures");
        assertNotNull(facesA);
        assertNotNull(facesA[0]);
        setField(facesA[0], DrawableFaceTexture.class, "textureRequested", true);
        Field alphaField = DrawableFaceTexture.class.getDeclaredField("hasAlphaLayer");
        alphaField.setAccessible(true);
        alphaField.setBoolean(facesA[0], true);

        int refreshed = TextureRefresher.refreshSceneTextures(store);
        System.out.println("TEXTURE REFRESH COUNT: " + refreshed);
        assertEquals("distinct scene textures (X, Y, Z, W)", 4, refreshed);

        // Disk state dropped for scene textures, kept for the control.
        assertTextureFilesGone(textureCache, pX, "X");
        assertTextureFilesGone(textureCache, pY, "Y");
        assertTextureFilesGone(textureCache, pZ, "Z");
        assertTextureFilesGone(textureCache, bakedW, "W");
        assertTextureFilesPresent(textureCache, pV, "V (control)");

        // Fetch bookkeeping cleared for the scene, kept for the control.
        assertFetchStateCleared(compressedCache, TEX_X, "X");
        assertNotNull("V cooldown must survive",
                fetchMap(compressedCache, "fetchCooldownUntil").get(TEX_V.toString()));
        assertNotNull("V settled-failure must survive",
                fetchMap(compressedCache, "settledFailed").get(TEX_V.toString()));

        // Both cache layers invalidated for the scene, kept for control.
        assertNull("TextureCache entry for X must be invalidated",
                finalResults(textureCache).getIfPresent(pX));
        assertNull("GLTextureCache entry for X must be invalidated",
                finalResults(store.glTextureCache).getIfPresent(pX));
        assertSame("TextureCache entry for V must survive",
                sentinel, finalResults(textureCache).getIfPresent(pV));
        assertSame("GLTextureCache entry for V must survive",
                sentinel, finalResults(store.glTextureCache).getIfPresent(pV));

        // Face holder reset: re-requestable on the next frame.
        Field reqField = DrawableFaceTexture.class.getDeclaredField("textureRequested");
        reqField.setAccessible(true);
        assertFalse("face must be reset to re-request", reqField.getBoolean(facesA[0]));
        // BUILD 9.36: alpha verdict sticky across the refresh
        // unload (was: reset, which flipped sheer layers to
        // opaque placeholder geometry mid-reload).
        assertTrue("face alpha-layer verdict must be retained (sticky)",
                alphaField.getBoolean(facesA[0]));
        assertNull("face loaded texture must be dropped",
                getField(facesA[0], DrawableFaceTexture.class, "loadedTexture"));

        // A second press selects the same set and does not throw.
        assertEquals(4, TextureRefresher.refreshSceneTextures(store));
    }

    @Test
    public void refreshOnEmptySceneReturnsZero() {
        assertEquals(0, TextureRefresher.refreshSceneTextures(newStore()));
        assertEquals(0, TextureRefresher.refreshSceneTextures(null));
    }
}
