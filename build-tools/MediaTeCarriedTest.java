import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.graphics.Bitmap;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.media.MediaSurface;
import com.lumiyaviewer.lumiya.media.MediaSurfaceManager;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUUID;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdateCompressed;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaDataClient;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaEntry;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 8.9-diag rig proof for the media teCarried fix
 * (web-media-parity-study.md, "Churn round 2"): a delivery
 * carrying NO texture entry is the reference's explicit
 * "no TE change" case (llprimitive.cpp's size==0
 * early-outs on both transports) and must leave all
 * TE-derived state untouched. The pre-8.9 code parsed a
 * zero-length TE block into a synthetic media-less entry,
 * so every steady-state compressed delivery of the
 * rotating thundr screen tore its live surface down (log
 * _43: 5 stops, 7 starts); the 8.6 terse-hold never
 * engaged because the tearing deliveries were compressed,
 * not terse.
 *
 * Tests (a)-(f) are the study's specced set. Fixture
 * idioms mirror MediaPhase1Test (stub surfaces, stub
 * fetcher) and the classification suites'
 * wire blobs (real handlers, real parses).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class MediaTeCarriedTest {

    static final UUID OBJECT_ID = UUID.fromString("aaaaaaaa-1111-2222-3333-444444444444");
    static final UUID TEX_A = UUID.fromString("bbbbbbbb-1111-2222-3333-444444444444");
    static final UUID TEX_B = UUID.fromString("cccccccc-1111-2222-3333-444444444444");
    static final UUID TEX_PLAIN = UUID.fromString("dddddddd-1111-2222-3333-444444444444");

    // BUILD 9.0-diag (churn round 3): the fixture fetcher
    // counts its posts and can be flipped to answer with
    // an all-empty object_media_data (the capability's
    // "this object has no media faces" answer).
    static final AtomicInteger FETCH_COUNT = new AtomicInteger();
    static volatile boolean fetchEmptyFaces;

    // ---------- fixture machinery ----------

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

    static int getIntField(Object target, Class<?> cls, String name) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f.getInt(target);
    }

    static void setUuid(SLObjectInfo obj, UUID uuid) throws Exception {
        Field f = SLObjectInfo.class.getDeclaredField("uuid");
        f.setAccessible(true);
        f.set(obj, uuid);
    }

    static PrimDrawParams applyMaterials(SLObjectInfo obj, PrimDrawParams raw) throws Exception {
        Method m = SLObjectInfo.class.getDeclaredMethod("withMaterials", PrimDrawParams.class);
        m.setAccessible(true);
        return (PrimDrawParams) m.invoke(obj, raw);
    }

    static PrimDrawParams applyMaterials5(SLObjectInfo obj, PrimDrawParams raw,
            boolean terse, boolean teCarried) throws Exception {
        Method m = SLObjectInfo.class.getDeclaredMethod("withMaterials",
                PrimDrawParams.class, boolean.class, boolean.class);
        m.setAccessible(true);
        return (PrimDrawParams) m.invoke(obj, raw, terse, teCarried);
    }

    static SLTextureEntryFace face(UUID texID, boolean media) {
        MutableSLTextureEntryFace m = new MutableSLTextureEntryFace(-1);
        m.setRGBA(0x00FFFFFF);
        m.setTextureID(texID);
        m.setRepeatU(1.0f);
        m.setRepeatV(1.0f);
        m.setOffsetU(0.0f);
        m.setOffsetV(0.0f);
        m.setRotation(0.0f);
        m.setGlow(0.0f);
        m.setMaterial((byte) 0);
        m.setMedia((byte) (media ? 1 : 0));
        return SLTextureEntryFace.create(m);
    }

    /** TE: face 1 -> TEX_A (media), face 3 -> TEX_B (media). */
    static SLTextureEntry mediaTextureEntry() {
        SLTextureEntryFace plain = face(TEX_PLAIN, false);
        SLTextureEntryFace[] faces = new SLTextureEntryFace[32];
        for (int i = 0; i < 32; i++) {
            faces[i] = plain;
        }
        faces[1] = face(TEX_A, true);
        faces[3] = face(TEX_B, true);
        return SLTextureEntry.create(plain, faces);
    }

    static SLTextureEntry plainTextureEntry() {
        SLTextureEntryFace plain = face(TEX_PLAIN, false);
        SLTextureEntryFace[] faces = new SLTextureEntryFace[32];
        for (int i = 0; i < 32; i++) {
            faces[i] = plain;
        }
        return SLTextureEntry.create(plain, faces);
    }

    static PrimDrawParams noMediaParams() {
        return new PrimDrawParams(new PrimVolumeParams(), plainTextureEntry());
    }

    // ---------- stub surfaces (MediaPhase1Test idiom) ----------

    static final class StubSurface implements MediaSurface {
        final UUID textureID;
        final SLMediaEntry entry;
        volatile boolean started;
        volatile boolean destroyed;

        StubSurface(UUID textureID, SLMediaEntry entry) {
            this.textureID = textureID;
            this.entry = entry;
        }

        @Override public void start() { this.started = true; }
        @Override public void play() { }
        @Override public void pause() { }
        @Override public void stop() { this.started = false; }
        @Override public void destroy() { this.destroyed = true; this.started = false; }
        @Override public boolean isStarted() { return this.started; }
        @Override public boolean isPlaying() { return this.started; }
        @Override public boolean hasFrame() { return this.started; }
        @Override public boolean isBlocked() { return false; }
        @Override public Bitmap latestFrame() { return null; }
        @Override public int frameSeq() { return 0; }
        @Override public int getWidth() { return 640; }
        @Override public int getHeight() { return 360; }
        @Override public void setMuted(boolean muted) { }
        @Override public boolean isMuted() { return true; }
        @Override public String getCurrentUrl() { return entry != null ? entry.currentURL : ""; }
        @Override public void dispatchTap(int x, int y) { }
        @Override public void dispatchScrollDelta(float dx, float dy, int ax, int ay) { }
        @Override public void dispatchScrollEnd() { }
        @Override public void goBack() { }
        @Override public void goForward() { }
        @Override public boolean canGoBack() { return false; }
        @Override public boolean canGoForward() { return false; }
        @Override public void goHome() { }
        @Override public void reload() { }
        @Override public void stopLoading() { }
        @Override public void zoomIn() { }
        @Override public void setFocused(boolean focused) { }
        @Override public void dispatchKeyboardKey(int keyCode, int metaState) { }
        @Override public void setNavigationListener(NavigationListener listener) { }
    }

    interface Condition {
        boolean met() throws Exception;
    }

    static void waitFor(String what, Condition c) throws Exception {
        long deadline = System.currentTimeMillis() + 15000;
        while (System.currentTimeMillis() < deadline) {
            if (c.met()) {
                return;
            }
            Thread.sleep(50);
        }
        fail("timed out waiting for: " + what);
    }

    /** An object whose media entries have landed and whose
     *  autoplay face's surface is live (the _43 screen). */
    SLObjectInfo objectWithLiveMediaSurface(final List<StubSurface> made) throws Exception {
        FETCH_COUNT.set(0);
        fetchEmptyFaces = false;
        GlobalOptions.INSTANCE.getInstance().mediaEnabled = true;
        MediaSurfaceManager.INSTANCE.installForTest(
                new MediaSurfaceManager.SurfaceFactory() {
                    @Override
                    public MediaSurface create(UUID textureID, SLMediaEntry entry,
                                               int width, int height, boolean parcel) {
                        StubSurface s = new StubSurface(textureID, entry);
                        made.add(s);
                        return s;
                    }
                });
        SLMediaDataClient.INSTANCE.installForTest(
                new SLMediaDataClient.CapFetcher() {
                    @Override
                    public LLSDNode post(String capURL, LLSDNode request) {
                        FETCH_COUNT.incrementAndGet();
                        return fetchEmptyFaces
                                ? emptyObjectMediaResponse(OBJECT_ID)
                                : MediaPhase1Test.objectMediaResponse(OBJECT_ID);
                    }
                }, null);
        final SLObjectInfo obj = new SLObjectPrimInfo();
        setUuid(obj, OBJECT_ID);
        obj.setLocalID(777);
        applyMaterials(obj, new PrimDrawParams(new PrimVolumeParams(), mediaTextureEntry()));
        waitFor("media entries delivered", new Condition() {
            @Override
            public boolean met() {
                PrimDrawParams p = obj.getPrimDrawParams();
                return p != null && p.faceMedia(1) != null;
            }
        });
        assertNotNull(MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));
        return obj;
    }

    /** The ObjectMedia answer for an object with NO media
     *  faces: object_media_data is 32 empty maps. */
    static LLSDNode emptyObjectMediaResponse(UUID objectID) {
        LLSDNode[] perFace = new LLSDNode[32];
        for (int i = 0; i < 32; i++) {
            perFace[i] = new LLSDMap(new LLSDMap.LLSDMapEntry[0]);
        }
        return new LLSDMap(new LLSDMap.LLSDMapEntry[]{
                new LLSDMap.LLSDMapEntry("object_id", new LLSDUUID(objectID)),
                new LLSDMap.LLSDMapEntry("media_version", new LLSDString("7")),
                new LLSDMap.LLSDMapEntry("object_media_data", new LLSDArray(perFace)),
        });
    }

    // ---------- wire fixtures ----------

    /** Compressed-update Data blob (the classification
     *  suites' layout): teBytes == null writes a ZERO-length
     *  TE block -- the "no TE change" delivery. */
    static byte[] compressedBlob(UUID uuid, int localID, byte[] teBytes) {
        int teLen = teBytes != null ? teBytes.length : 0;
        ByteBuffer b = ByteBuffer.allocate(16 + 4 + 1 + 1 + 6 + 36 + 4 + 16
                + 1 + 2 + 4 + 4 + 23 + 4 + teLen);
        b.order(ByteOrder.BIG_ENDIAN);
        b.putLong(uuid.getMostSignificantBits());
        b.putLong(uuid.getLeastSignificantBits());
        b.order(ByteOrder.LITTLE_ENDIAN);
        b.putInt(localID);
        b.put((byte) 9);
        b.put((byte) 0);
        b.position(b.position() + 6);
        b.position(b.position() + 36); // velocity + position + rotation, zeros
        b.putInt(0); // update flags word: no conditional blocks
        b.order(ByteOrder.BIG_ENDIAN);
        b.putLong(0L);
        b.putLong(0L); // owner: zero uuid
        b.order(ByteOrder.LITTLE_ENDIAN);
        b.put((byte) 1); // one extra-params block
        b.putShort((short) 112);
        b.putInt(4);
        b.putInt(0);
        b.position(b.position() + 23); // packed path + profile, zeros
        b.putInt(teLen);
        if (teBytes != null) {
            b.put(teBytes);
        }
        return b.array();
    }

    static ObjectUpdateCompressed.ObjectData compressedUpdate(byte[] teBytes) {
        ObjectUpdateCompressed.ObjectData d = new ObjectUpdateCompressed.ObjectData();
        d.Data = compressedBlob(OBJECT_ID, 777, teBytes);
        d.UpdateFlags = 0;
        return d;
    }

    static byte[] extraParamsBlob() {
        ByteBuffer blob = ByteBuffer.allocate(1 + 2 + 4 + 4);
        blob.order(ByteOrder.LITTLE_ENDIAN);
        blob.put((byte) 1);
        blob.putShort((short) 112);
        blob.putInt(4);
        blob.putInt(0);
        return blob.array();
    }

    static ObjectUpdate.ObjectData fullUpdate(byte[] textureEntry) {
        ObjectUpdate.ObjectData d = new ObjectUpdate.ObjectData();
        d.ID = 777;
        d.FullID = OBJECT_ID;
        d.ParentID = 0;
        d.UpdateFlags = 0;
        d.State = 0;
        d.Scale = new LLVector3(1.0f, 1.0f, 1.0f);
        d.Text = new byte[0];
        d.TextColor = new byte[4];
        d.NameValue = new byte[0];
        d.ExtraParams = extraParamsBlob();
        d.ObjectData = new byte[60];
        d.TextureEntry = textureEntry;
        return d;
    }

    // ---------- (a) compressed, zero-length TE: full hold ----------

    @Test
    public void compressedNoTeDeliveryHoldsAllMediaState() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        SLObjectInfo obj = objectWithLiveMediaSurface(made);
        Object entriesBefore = getField(obj, SLObjectInfo.class, "mediaEntries");
        int signatureBefore = getIntField(obj, SLObjectInfo.class, "mediaSignature");
        SLTextureEntry storedTe = ((PrimDrawParams) getField(
                obj, SLObjectInfo.class, "rawDrawParams")).getTextures();
        assertNotNull(entriesBefore);
        assertTrue(signatureBefore != 0);

        for (int i = 0; i < 3; i++) {
            obj.ApplyObjectUpdate(compressedUpdate(null));
        }

        assertNotNull("surface survives no-TE compressed deliveries",
                MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));
        assertTrue(MediaSurfaceManager.INSTANCE.hasBindingForTest(TEX_A));
        assertTrue("entries untouched (same array)",
                entriesBefore == getField(obj, SLObjectInfo.class, "mediaEntries"));
        assertEquals("signature untouched", signatureBefore,
                getIntField(obj, SLObjectInfo.class, "mediaSignature"));
        assertTrue("stored TE re-presented, not replaced",
                storedTe == ((PrimDrawParams) getField(
                        obj, SLObjectInfo.class, "rawDrawParams")).getTextures());
        assertEquals("no new surface was created", 1, made.size());
    }

    // ---------- (b) full, zero-length TextureEntry: full hold ----------

    @Test
    public void fullNoTeDeliveryHoldsAllMediaState() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        SLObjectInfo obj = objectWithLiveMediaSurface(made);
        Object entriesBefore = getField(obj, SLObjectInfo.class, "mediaEntries");
        int signatureBefore = getIntField(obj, SLObjectInfo.class, "mediaSignature");

        obj.ApplyObjectUpdate(fullUpdate(new byte[0]));

        assertNotNull("surface survives a no-TE full delivery",
                MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));
        assertTrue(entriesBefore == getField(obj, SLObjectInfo.class, "mediaEntries"));
        assertEquals(signatureBefore,
                getIntField(obj, SLObjectInfo.class, "mediaSignature"));
    }

    // ---------- (c) carried media-less TE via compressed: ----------
    // BUILD 9.0-diag REWORK (churn round 3): through 8.9
    // this case asserted the IMMEDIATE teardown -- the
    // exact behaviour round 3 convicts (the teardown was
    // judged from the delivery itself, the only witness
    // being the delivery). The case is now the genuine-
    // removal twin of (g) on the compressed transport:
    // the reading raises the suspect, the capability is
    // asked, its faces=0 answer confirms, and only then
    // does the teardown run -- exactly once.

    @Test
    public void compressedCarriedMediaLessTeConfirmedRemovalTearsDown() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        final SLObjectInfo obj = objectWithLiveMediaSurface(made);
        FETCH_COUNT.set(0);
        fetchEmptyFaces = true;

        obj.ApplyObjectUpdate(compressedUpdate(plainTextureEntry().packByteArray()));

        waitFor("teardown-confirmed verdict", new Condition() {
            @Override
            public boolean met() throws Exception {
                return MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A) == null
                        && getField(obj, SLObjectInfo.class,
                                "mediaEntries") == null;
            }
        });
        assertNull("the confirmed removal tears the surface down",
                MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));
        assertFalse(MediaSurfaceManager.INSTANCE.hasBindingForTest(TEX_A));
        assertNull(getField(obj, SLObjectInfo.class, "mediaEntries"));
        assertEquals(0, getIntField(obj, SLObjectInfo.class, "mediaSignature"));
        assertEquals("exactly one corroboration fetch", 1, FETCH_COUNT.get());
    }

    // ---------- (d) carried TE, changed media signature: refetch ----------

    @Test
    public void carriedSignatureChangeRefetches() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        SLObjectInfo obj = objectWithLiveMediaSurface(made);

        // Face 1 now names TEX_B: a different media signature.
        SLTextureEntryFace plain = face(TEX_PLAIN, false);
        SLTextureEntryFace[] faces = new SLTextureEntryFace[32];
        for (int i = 0; i < 32; i++) {
            faces[i] = plain;
        }
        faces[1] = face(TEX_B, true);
        faces[3] = face(TEX_B, true);
        PrimDrawParams changed = new PrimDrawParams(new PrimVolumeParams(),
                SLTextureEntry.create(plain, faces));
        final SLObjectInfo changedObj = obj;
        applyMaterials5(obj, changed, false, true);
        waitFor("refetched entries delivered", new Condition() {
            @Override
            public boolean met() {
                PrimDrawParams p = changedObj.getPrimDrawParams();
                return p != null && p.faceMedia(1) != null
                        && TEX_B.equals(p.faceMedia(1).mediaTextureID);
            }
        });
    }

    // ---------- (e) carried media-less TE via terse: the 8.6 hold ----------

    @Test
    public void terseCarriedMediaLessTeKeepsThe86Hold() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        SLObjectInfo obj = objectWithLiveMediaSurface(made);

        applyMaterials5(obj, noMediaParams(), true, true);

        assertNotNull("the terse hold still holds",
                MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));
    }

    // ---------- (f) the log _43 replay, end to end ----------

    @Test
    public void log43ReplayScreenStaysUpThroughEmptyTeStream() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        SLObjectInfo obj = objectWithLiveMediaSurface(made);

        // The _43 steady state: the rotating screen streams
        // compressed deliveries whose TE blocks are empty.
        for (int i = 0; i < 5; i++) {
            obj.ApplyObjectUpdate(compressedUpdate(null));
        }
        assertEquals("the surface was never destroyed and recreated",
                1, made.size());
        assertFalse("the original surface was never destroyed", made.get(0).destroyed);
        assertNotNull("the screen is still up",
                MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));

        // The gate is not wedged (BUILD 9.0-diag rework,
        // churn round 3): a carried media-less TE now
        // raises the suspect, and this fixture's capability
        // answer (faces=2) corroborates the hold -- the
        // surface stays up and no teardown runs. The
        // genuine-removal direction is case (c)/(h).
        obj.ApplyObjectUpdate(compressedUpdate(plainTextureEntry().packByteArray()));
        waitFor("hold-corroborated verdict", new Condition() {
            @Override
            public boolean met() {
                return FETCH_COUNT.get() >= 1
                        && MediaSurfaceManager.INSTANCE
                                .surfaceForTest(TEX_A) != null;
            }
        });
        assertNotNull("the corroborated screen is still up",
                MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));
    }

    // ---------- (g) the log _49 sequence: suspect, corroborated ----------

    @Test
    public void log49SequenceSuspectIsCorroboratedAndHolds() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        final SLObjectInfo obj = objectWithLiveMediaSurface(made);
        Object entriesBefore = getField(obj, SLObjectInfo.class, "mediaEntries");
        int signatureBefore = getIntField(obj, SLObjectInfo.class, "mediaSignature");
        assertNotNull(entriesBefore);
        assertTrue(signatureBefore != 0);
        FETCH_COUNT.set(0);

        // The _49 delivery: a full update carrying a
        // media-less TE (teLen=149 in the log) against live,
        // capability-confirmed media state.
        obj.ApplyObjectUpdate(fullUpdate(plainTextureEntry().packByteArray()));

        waitFor("hold-corroborated verdict", new Condition() {
            @Override
            public boolean met() {
                return FETCH_COUNT.get() >= 1
                        && MediaSurfaceManager.INSTANCE
                                .surfaceForTest(TEX_A) != null;
            }
        });
        assertEquals("exactly one corroboration fetch", 1, FETCH_COUNT.get());
        assertNotNull("surface still registered",
                MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));
        assertTrue(MediaSurfaceManager.INSTANCE.hasBindingForTest(TEX_A));
        assertNotNull("entries still stored",
                getField(obj, SLObjectInfo.class, "mediaEntries"));
        assertEquals("signature intact", signatureBefore,
                getIntField(obj, SLObjectInfo.class, "mediaSignature"));
        assertEquals("no new surface was created", 1, made.size());

        // The latch is closed: the identical delivery again
        // fetches nothing and tears nothing down.
        obj.ApplyObjectUpdate(fullUpdate(plainTextureEntry().packByteArray()));
        Thread.sleep(500);
        assertEquals("no second corroboration fetch", 1, FETCH_COUNT.get());
        assertNotNull(MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));
    }

    // ---------- (h) genuine removal via full: confirmed teardown ----------

    @Test
    public void fullCarriedMediaLessTeConfirmedRemovalTearsDown() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        final SLObjectInfo obj = objectWithLiveMediaSurface(made);
        FETCH_COUNT.set(0);
        fetchEmptyFaces = true;

        obj.ApplyObjectUpdate(fullUpdate(plainTextureEntry().packByteArray()));

        waitFor("teardown-confirmed verdict", new Condition() {
            @Override
            public boolean met() throws Exception {
                return MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A) == null
                        && getField(obj, SLObjectInfo.class,
                                "mediaEntries") == null;
            }
        });
        assertNull("surface torn down on the confirmed verdict only",
                MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));
        assertFalse(MediaSurfaceManager.INSTANCE.hasBindingForTest(TEX_A));
        assertNull("entries nulled (the empty array is not stored)",
                getField(obj, SLObjectInfo.class, "mediaEntries"));
        assertEquals("signature zeroed", 0,
                getIntField(obj, SLObjectInfo.class, "mediaSignature"));
        assertEquals("exactly one corroboration fetch", 1, FETCH_COUNT.get());
    }
}
