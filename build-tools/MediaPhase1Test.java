import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.graphics.Bitmap;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.media.MediaPolicy;
import com.lumiyaviewer.lumiya.media.MediaSurface;
import com.lumiyaviewer.lumiya.media.MediaSurfaceManager;
import com.lumiyaviewer.lumiya.media.ParcelMediaState;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBoolean;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUUID;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.FaceMedia;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaDataClient;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaEntry;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.types.Vector3Array;
import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import com.lumiyaviewer.lumiya.utils.LinkedTreeNode;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import sun.misc.Unsafe;

/**
 * BUILD 8.0-diag rig proof for web media Phase 0 + Phase 1
 * (web-media-parity-study.md SS7 + the toggle addendum):
 *
 *  - SLMediaEntry parses the reference's LLSD shape with
 *    the reference's bounds; the whitelist decision table
 *    matches checkUrlAgainstWhitelist.
 *  - An ObjectMedia GET response lands through the real
 *    client (rate window included) onto the right faces of
 *    a real SLObjectInfo: the delivered PrimDrawParams carry
 *    FaceMedia records keyed by the faces' diffuse texture
 *    IDs, and the manager holds the bindings.
 *  - The autoplay gate matrix, INCLUDING the master toggle:
 *    off means nothing starts even with auto_play set, and
 *    switching off stops a live surface.
 *  - Parcel media: ParcelData's media keys are parsed (and
 *    no longer dropped), the state holder publishes them,
 *    and the parcel binding follows the master toggle.
 *  - The live-surface cap holds at MAX_LIVE_SURFACES.
 *
 * WebView rendering itself is device-graded (the study is
 * explicit); surfaces here are stubs behind the manager's
 * factory seam, and substitution is asserted at the
 * draw-params / manager level -- the GL bind is a 6-line
 * hook over exactly this state.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class MediaPhase1Test {

    static final UUID OBJECT_ID = UUID.fromString("aaaaaaaa-1111-2222-3333-444444444444");
    static final UUID TEX_A = UUID.fromString("bbbbbbbb-1111-2222-3333-444444444444");
    static final UUID TEX_B = UUID.fromString("cccccccc-1111-2222-3333-444444444444");
    static final UUID TEX_PLAIN = UUID.fromString("dddddddd-1111-2222-3333-444444444444");
    static final UUID PARCEL_TEX = UUID.fromString("eeeeeeee-1111-2222-3333-444444444444");

    // ---------- fixture machinery (MaterialDeliveryTest idiom) ----------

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

    static SLObjectInfo bareObject(UUID id) throws Exception {
        SLObjectInfo obj = (SLObjectInfo) unsafe().allocateInstance(
                com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo.class);
        setField(obj, SLObjectInfo.class, "uuid", id);
        Field lf = SLObjectInfo.class.getDeclaredField("localID");
        lf.setAccessible(true);
        lf.setInt(obj, 777);
        setField(obj, SLObjectInfo.class, "registeredMaterialIDs", Collections.emptySet());
        setField(obj, SLObjectInfo.class, "registeredLegacyMaterialIDs", Collections.emptySet());
        setField(obj, SLObjectInfo.class, "objectCoords", new Vector3Array(4));
        setField(obj, SLObjectInfo.class, "treeNode", new LinkedTreeNode<SLObjectInfo>(obj));
        return obj;
    }

    static PrimDrawParams applyMaterials(SLObjectInfo obj, PrimDrawParams raw) throws Exception {
        Method m = SLObjectInfo.class.getDeclaredMethod("withMaterials", PrimDrawParams.class);
        m.setAccessible(true);
        return (PrimDrawParams) m.invoke(obj, raw);
    }

    static PrimDrawParams applyMediaOnly(SLObjectInfo obj, PrimDrawParams effective) throws Exception {
        Method m = SLObjectInfo.class.getDeclaredMethod("withMedia", PrimDrawParams.class);
        m.setAccessible(true);
        return (PrimDrawParams) m.invoke(obj, effective);
    }

    static PrimDrawParams noMediaParams() {
        SLTextureEntryFace[] faces = new SLTextureEntryFace[32];
        for (int i = 0; i < 32; i++) {
            faces[i] = face(TEX_PLAIN, false);
        }
        return new PrimDrawParams(new PrimVolumeParams(),
                SLTextureEntry.create(face(TEX_PLAIN, false), faces));
    }

    // BUILD 9.0-diag (churn round 3): the shared fetcher can
    // be flipped to answer with an all-empty
    // object_media_data -- the capability's verdict that
    // the object has no media faces. Reset per setup.
    static volatile boolean fetchEmptyFaces;

    /** Shared setup for the anti-churn pair: entries landed,
     *  the autoplay face's surface live. */
    SLObjectInfo objectWithLiveMediaSurface(final List<StubSurface> made) throws Exception {
        fetchEmptyFaces = false;
        setMasterToggle(true);
        MediaSurfaceManager.INSTANCE.installForTest(stubFactory(made));
        SLMediaDataClient.INSTANCE.installForTest(
                new SLMediaDataClient.CapFetcher() {
                    @Override
                    public LLSDNode post(String capURL, LLSDNode request) {
                        return fetchEmptyFaces
                                ? MediaTeCarriedTest.emptyObjectMediaResponse(OBJECT_ID)
                                : objectMediaResponse(OBJECT_ID);
                    }
                }, null);
        final SLObjectInfo obj = bareObject(OBJECT_ID);
        PrimDrawParams raw = new PrimDrawParams(new PrimVolumeParams(), mediaTextureEntry());
        applyMaterials(obj, raw);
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

    /** TE: face 1 -> TEX_A (media), face 3 -> TEX_B (media),
     *  everything else plain. */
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

    static LLSDMap entryMap(String url, boolean autoPlay) {
        LLSDArray white = new LLSDArray();
        white.add(new LLSDString("https://*.example.com/*"));
        white.add(new LLSDString("cdn.example.net"));
        return new LLSDMap(new LLSDMap.LLSDMapEntry[]{
                new LLSDMap.LLSDMapEntry("current_url", new LLSDString(url)),
                new LLSDMap.LLSDMapEntry("home_url", new LLSDString(url)),
                new LLSDMap.LLSDMapEntry("auto_play", new LLSDBoolean(autoPlay)),
                new LLSDMap.LLSDMapEntry("auto_loop", new LLSDBoolean(true)),
                new LLSDMap.LLSDMapEntry("auto_scale", new LLSDBoolean(true)),
                new LLSDMap.LLSDMapEntry("auto_zoom", new LLSDBoolean(false)),
                new LLSDMap.LLSDMapEntry("first_click_interact", new LLSDBoolean(true)),
                new LLSDMap.LLSDMapEntry("alt_image_enable", new LLSDBoolean(false)),
                new LLSDMap.LLSDMapEntry("controls", new LLSDInt(1)),
                new LLSDMap.LLSDMapEntry("width_pixels", new LLSDInt(640)),
                new LLSDMap.LLSDMapEntry("height_pixels", new LLSDInt(360)),
                new LLSDMap.LLSDMapEntry("whitelist_enable", new LLSDBoolean(true)),
                new LLSDMap.LLSDMapEntry("whitelist", white),
                new LLSDMap.LLSDMapEntry("perms_interact", new LLSDInt(7)),
                new LLSDMap.LLSDMapEntry("perms_control", new LLSDInt(1)),
        });
    }

    static LLSDNode objectMediaResponse(UUID objectID) {
        LLSDNode[] perFace = new LLSDNode[32];
        for (int i = 0; i < 32; i++) {
            perFace[i] = new LLSDMap(new LLSDMap.LLSDMapEntry[0]);
        }
        perFace[1] = entryMap("https://media.example.com/screen", true);
        perFace[3] = entryMap("https://cdn.example.net/clip", false);
        return new LLSDMap(new LLSDMap.LLSDMapEntry[]{
                new LLSDMap.LLSDMapEntry("object_id", new LLSDUUID(objectID)),
                new LLSDMap.LLSDMapEntry("media_version", new LLSDString("7")),
                new LLSDMap.LLSDMapEntry("object_media_data", new LLSDArray(perFace)),
        });
    }

    // ---------- stub surfaces ----------

    static final class StubSurface implements MediaSurface {
        final UUID textureID;
        final SLMediaEntry entry;
        final boolean parcel;
        volatile boolean started;
        volatile boolean playing;
        volatile boolean destroyed;
        volatile boolean muted = true;
        // Phase 2 interaction record.
        volatile int tapCount;
        volatile int lastTapX = -1;
        volatile int lastTapY = -1;
        volatile float scrollDx;
        volatile float scrollDy;
        volatile int scrollEndCount;
        volatile int backCount;
        volatile int forwardCount;
        volatile int homeCount;
        volatile int reloadCount;
        volatile int stopCount;
        volatile int zoomCount;
        volatile boolean focusedFlag;
        volatile boolean canBack;
        volatile boolean canForward;
        volatile NavigationListener navListener;
        // BUILD 9.1-diag keyboard record.
        volatile int keyCount;
        volatile int lastKeyCode = -1;
        volatile int lastKeyMeta = -1;
        final java.util.List<int[]> keys =
                java.util.Collections.synchronizedList(new java.util.ArrayList<int[]>());

        StubSurface(UUID textureID, SLMediaEntry entry, boolean parcel) {
            this.textureID = textureID;
            this.entry = entry;
            this.parcel = parcel;
        }

        @Override public void start() { this.started = true; this.playing = true; }
        @Override public void play() { this.playing = true; }
        @Override public void pause() { this.playing = false; }
        @Override public void stop() { this.playing = false; this.started = false; }
        @Override public void destroy() { this.destroyed = true; this.started = false; }
        @Override public boolean isStarted() { return this.started; }
        @Override public boolean isPlaying() { return this.playing; }
        @Override public boolean hasFrame() { return this.started; }
        @Override public boolean isBlocked() { return false; }
        @Override public Bitmap latestFrame() { return null; }
        @Override public int frameSeq() { return 0; }
        @Override public int getWidth() { return 640; }
        @Override public int getHeight() { return 360; }
        @Override public void setMuted(boolean muted) { this.muted = muted; }
        @Override public boolean isMuted() { return this.muted; }
        @Override public String getCurrentUrl() { return entry != null ? entry.currentURL : ""; }
        @Override public void dispatchTap(int x, int y) { this.tapCount++; this.lastTapX = x; this.lastTapY = y; }
        @Override public void dispatchScrollDelta(float dx, float dy, int ax, int ay) { this.scrollDx += dx; this.scrollDy += dy; }
        @Override public void dispatchScrollEnd() { this.scrollEndCount++; }
        @Override public void goBack() { this.backCount++; }
        @Override public void goForward() { this.forwardCount++; }
        @Override public boolean canGoBack() { return this.canBack; }
        @Override public boolean canGoForward() { return this.canForward; }
        @Override public void goHome() { this.homeCount++; }
        @Override public void reload() { this.reloadCount++; }
        @Override public void stopLoading() { this.stopCount++; }
        @Override public void zoomIn() { this.zoomCount++; }
        @Override public void setFocused(boolean focused) { this.focusedFlag = focused; }
        @Override public void dispatchKeyboardKey(int keyCode, int metaState) {
            this.keyCount++;
            this.lastKeyCode = keyCode;
            this.lastKeyMeta = metaState;
            this.keys.add(new int[]{keyCode, metaState});
        }
        @Override public void setNavigationListener(NavigationListener listener) { this.navListener = listener; }

        /** Simulate the page navigating (a link click that
         *  completed loading). */
        void fireNavigate(String url) {
            if (this.navListener != null) {
                this.navListener.onNavigated(url);
            }
        }
    }

    static MediaSurfaceManager.SurfaceFactory stubFactory(final List<StubSurface> made) {
        return new MediaSurfaceManager.SurfaceFactory() {
            @Override
            public MediaSurface create(UUID textureID, SLMediaEntry entry, int width,
                                       int height, boolean parcel) {
                StubSurface s = new StubSurface(textureID, entry, parcel);
                made.add(s);
                return s;
            }
        };
    }

    static void setMasterToggle(boolean on) {
        GlobalOptions.INSTANCE.getInstance().mediaEnabled = on;
    }

    // ---------- Phase 0: entry parse + whitelist ----------

    @Test
    public void entryParsesReferenceShapeWithBounds() {
        SLMediaEntry e = SLMediaEntry.fromLLSD(entryMap("https://media.example.com/screen", true));
        assertEquals("https://media.example.com/screen", e.currentURL);
        assertEquals("https://media.example.com/screen", e.homeURL);
        assertTrue(e.autoPlay);
        assertTrue(e.autoLoop);
        assertTrue(e.autoScale);
        assertFalse(e.autoZoom);
        assertTrue(e.firstClickInteract);
        assertEquals(SLMediaEntry.CONTROLS_MINI, e.controls);
        assertEquals(640, e.widthPixels);
        assertEquals(360, e.heightPixels);
        assertTrue(e.whiteListEnable);
        assertEquals(2, e.whiteList.size());
        assertEquals(7, e.permsInteract);
        assertEquals(1, e.permsControl);

        // Bounds: oversized pixel dimensions clamp to 2048.
        LLSDMap big = new LLSDMap(new LLSDMap.LLSDMapEntry[]{
                new LLSDMap.LLSDMapEntry("width_pixels", new LLSDInt(9999)),
                new LLSDMap.LLSDMapEntry("height_pixels", new LLSDInt(-4)),
        });
        SLMediaEntry clamped = SLMediaEntry.fromLLSD(big);
        assertEquals(2048, clamped.widthPixels);
        assertEquals(0, clamped.heightPixels);
    }

    @Test
    public void whitelistDecisionTable() {
        List<String> white = new ArrayList<>();
        white.add("https://*.example.com/*");
        white.add("cdn.example.net");
        assertTrue(SLMediaEntry.checkUrlAgainstWhitelist(
                "https://www.example.com/page", white));
        // The reference's glob is anchored: "*.example.com"
        // does NOT cover the bare domain (a dot is required).
        assertFalse(SLMediaEntry.checkUrlAgainstWhitelist(
                "https://example.com/page", white));
        assertTrue(SLMediaEntry.checkUrlAgainstWhitelist(
                "http://cdn.example.net/movie", white));
        // A scheme-less filter's scheme pattern is empty and
        // always passes (the reference reads authority/path
        // under the default prefix only).
        assertTrue(SLMediaEntry.checkUrlAgainstWhitelist(
                "https://cdn.example.net/movie", white));
        assertFalse(SLMediaEntry.checkUrlAgainstWhitelist(
                "https://evil.example.org/page", white));
        assertFalse(SLMediaEntry.checkUrlAgainstWhitelist(
                "https://www.example.com.evil.org/page", white));
        // Empty whitelist passes everything (the reference rule).
        assertTrue(SLMediaEntry.checkUrlAgainstWhitelist(
                "https://anything.example.org/", new ArrayList<String>()));
        // Whitelist switched off on the entry passes too.
        SLMediaEntry off = SLMediaEntry.fromLLSD(entryMap("https://x.example.com/", false));
        off.whiteListEnable = false;
        assertTrue(off.checkCandidateUrl("https://unlisted.example.org/"));
        SLMediaEntry on = SLMediaEntry.fromLLSD(entryMap("https://x.example.com/", false));
        assertTrue(on.checkCandidateUrl("https://www.example.com/ok"));
        assertFalse(on.checkCandidateUrl("https://unlisted.example.org/"));
    }

    // ---------- Phase 0: ObjectMedia lands on the object ----------

    @Test
    public void objectMediaLandsOnTheRightFaces() throws Exception {
        setMasterToggle(true);
        final List<StubSurface> made = new ArrayList<>();
        MediaSurfaceManager.INSTANCE.installForTest(stubFactory(made));
        final LLSDNode[] seenRequest = new LLSDNode[1];
        SLMediaDataClient.INSTANCE.installForTest(
                new SLMediaDataClient.CapFetcher() {
                    @Override
                    public LLSDNode post(String capURL, LLSDNode request) {
                        // Recorded, not asserted: this runs on
                        // the client's pump thread, where an
                        // AssertionError would escape the
                        // client's Exception handling and
                        // silently kill the request.
                        seenRequest[0] = request;
                        return objectMediaResponse(OBJECT_ID);
                    }
                }, null);

        SLObjectInfo obj = bareObject(OBJECT_ID);
        PrimDrawParams raw = new PrimDrawParams(new PrimVolumeParams(), mediaTextureEntry());
        PrimDrawParams first = applyMaterials(obj, raw);
        // Nothing yet: the fetch is in flight, no records.
        assertNull(first.faceMedia(1));

        waitFor("media entries delivered", new Condition() {
            @Override
            public boolean met() throws Exception {
                // Wait for the DELIVERED params, not just the
                // entries: the delivery poke lands a beat
                // after the entries do, and asserting on the
                // params before it lands is a race (it lost
                // once under full-board load, series 96).
                PrimDrawParams p = obj.getPrimDrawParams();
                return p != null && p.faceMedia(1) != null;
            }
        });
        // The GET payload shape, asserted on the test thread.
        assertNotNull(seenRequest[0]);
        assertEquals("GET", seenRequest[0].byKey("verb").asString());
        assertEquals(OBJECT_ID, seenRequest[0].byKey("object_id").asUUID());

        PrimDrawParams delivered = obj.getPrimDrawParams();
        assertNotNull(delivered);
        FaceMedia faceA = delivered.faceMedia(1);
        FaceMedia faceB = delivered.faceMedia(3);
        assertNotNull(faceA);
        assertNotNull(faceB);
        assertEquals(TEX_A, faceA.mediaTextureID);
        assertEquals(TEX_B, faceB.mediaTextureID);
        assertEquals("https://media.example.com/screen", faceA.entry.currentURL);
        assertTrue(faceA.entry.autoPlay);
        assertFalse(faceB.entry.autoPlay);
        assertNull(delivered.faceMedia(0));
        assertNull(delivered.faceMedia(2));

        // Bindings registered by texture ID; the autoplay
        // face's surface started, the non-autoplay one did not.
        assertTrue(MediaSurfaceManager.INSTANCE.hasBindingForTest(TEX_A));
        assertTrue(MediaSurfaceManager.INSTANCE.hasBindingForTest(TEX_B));
        assertNotNull(MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));
        assertNull(MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_B));

        // A no-media control object is untouched end to end.
        SLObjectInfo control = bareObject(UUID.fromString("99999999-1111-2222-3333-444444444444"));
        SLTextureEntryFace[] controlFaces = new SLTextureEntryFace[32];
        for (int i = 0; i < 32; i++) {
            controlFaces[i] = face(TEX_PLAIN, false);
        }
        PrimDrawParams controlRaw = new PrimDrawParams(new PrimVolumeParams(),
                SLTextureEntry.create(face(TEX_PLAIN, false), controlFaces));
        PrimDrawParams controlOut = applyMaterials(control, controlRaw);
        assertNull(controlOut.getFaceMedia());
    }

    // ---------- Phase 0: the rate window ----------

    @Test
    public void fetchRateLimitIsFivePerFiveSeconds() throws Exception {
        final AtomicLong clock = new AtomicLong(1000000L);
        final AtomicInteger posts = new AtomicInteger(0);
        SLMediaDataClient.INSTANCE.installForTest(
                new SLMediaDataClient.CapFetcher() {
                    @Override
                    public LLSDNode post(String capURL, LLSDNode request) {
                        posts.incrementAndGet();
                        UUID id = request.byKey("object_id").asUUID();
                        return objectMediaResponse(id);
                    }
                },
                new SLMediaDataClient.Clock() {
                    @Override
                    public long nowMillis() {
                        return clock.get();
                    }
                });
        SLMediaDataClient.MediaDataListener noop = new SLMediaDataClient.MediaDataListener() {
            @Override
            public void onObjectMediaData(UUID objectID, SLMediaEntry[] entries, String v) {
            }
        };
        for (int i = 0; i < 7; i++) {
            SLMediaDataClient.INSTANCE.fetchMedia(noop,
                    UUID.fromString(String.format("12345678-0000-0000-0000-%012d", i)));
        }
        waitFor("first window of five", new Condition() {
            @Override
            public boolean met() {
                return posts.get() == 5;
            }
        });
        Thread.sleep(400);
        assertEquals(5, posts.get());
        clock.addAndGet(6000);
        waitFor("second window drains the rest", new Condition() {
            @Override
            public boolean met() {
                return posts.get() == 7;
            }
        });
    }

    // ---------- Phase 1 + addendum: the gate matrix ----------

    @Test
    public void autoplayGateMatrixIncludingMasterToggle() {
        SLMediaEntry auto = new SLMediaEntry();
        auto.currentURL = "https://media.example.com/";
        auto.autoPlay = true;
        SLMediaEntry manual = new SLMediaEntry();
        manual.currentURL = "https://media.example.com/";
        manual.autoPlay = false;

        assertTrue(MediaPolicy.shouldAutoStartMoap(true, auto));
        assertFalse(MediaPolicy.shouldAutoStartMoap(true, manual));
        assertFalse(MediaPolicy.shouldAutoStartMoap(false, auto));
        assertFalse(MediaPolicy.mayStartSurface(false));
        assertTrue(MediaPolicy.mayStartSurface(true));
        assertFalse(MediaPolicy.shouldAutoStartParcel(
                true, MediaPolicy.ParcelAutoplay.ASK, true));
        assertTrue(MediaPolicy.shouldAutoStartParcel(
                true, MediaPolicy.ParcelAutoplay.AUTOPLAY, true));
        assertFalse(MediaPolicy.shouldAutoStartParcel(
                false, MediaPolicy.ParcelAutoplay.AUTOPLAY, true));
        assertFalse(MediaPolicy.shouldAutoStartParcel(
                true, MediaPolicy.ParcelAutoplay.AUTOPLAY, false));
    }

    @Test
    public void toggleOffStopsLiveSurfaceAndBlocksStarts() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        MediaSurfaceManager.INSTANCE.installForTest(stubFactory(made));
        SLObjectInfo obj = bareObject(OBJECT_ID);
        SLMediaEntry auto = new SLMediaEntry();
        auto.currentURL = "https://media.example.com/screen";
        auto.autoPlay = true;
        auto.widthPixels = 640;
        auto.heightPixels = 360;

        // Master OFF: even an autoplay entry starts nothing.
        setMasterToggle(false);
        MediaSurfaceManager.INSTANCE.registerFaceBinding(obj, 1, TEX_A, auto);
        assertEquals(0, MediaSurfaceManager.INSTANCE.surfaceCount());

        // Master ON: autoplay starts the surface.
        setMasterToggle(true);
        MediaSurfaceManager.INSTANCE.onMasterToggleChanged(true);
        assertEquals(1, MediaSurfaceManager.INSTANCE.surfaceCount());
        StubSurface live = made.get(made.size() - 1);
        assertTrue(live.started);

        // Switching OFF stops the live surface immediately.
        setMasterToggle(false);
        MediaSurfaceManager.INSTANCE.onMasterToggleChanged(false);
        assertEquals(0, MediaSurfaceManager.INSTANCE.surfaceCount());
        assertTrue(live.destroyed);
        setMasterToggle(true);
    }

    @Test
    public void tapTogglesPlayPauseAndStartsManually() throws Exception {
        // Retitled by history; BUILD 8.1-diag changed the
        // semantics under test here: a tap starts an unstarted
        // surface, and once playing, taps click THROUGH into
        // the page (Phase 2) instead of toggling pause. The
        // play/pause toggle lives on the controls overlay now
        // (MediaPhase2Test covers it). The master-toggle half
        // of the original test is unchanged.
        final List<StubSurface> made = new ArrayList<>();
        MediaSurfaceManager.INSTANCE.installForTest(stubFactory(made));
        setMasterToggle(true);
        SLObjectInfo obj = bareObject(OBJECT_ID);
        SLMediaEntry manual = new SLMediaEntry();
        manual.currentURL = "https://media.example.com/manual";
        manual.autoPlay = false;
        manual.permsInteract = SLMediaEntry.PERM_ANYONE;
        MediaSurfaceManager.INSTANCE.registerFaceBinding(obj, 2, TEX_B, manual);
        assertEquals(0, MediaSurfaceManager.INSTANCE.surfaceCount());

        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 2, 0.5f, 0.5f));
        assertEquals(1, MediaSurfaceManager.INSTANCE.surfaceCount());
        StubSurface s = made.get(0);
        assertTrue(s.isPlaying());
        assertEquals(TEX_B, MediaSurfaceManager.INSTANCE.focusedTextureID());
        // Playing: the next tap clicks through at the mapped
        // pixel (centre of the 640x360 stub, V flipped).
        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 2, 0.5f, 0.5f));
        assertTrue(s.isPlaying());
        assertEquals(1, s.tapCount);
        assertEquals(320, s.lastTapX);
        assertEquals(180, s.lastTapY);
        // Paused (via the overlay path): a tap resumes.
        s.pause();
        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 2, 0.5f, 0.5f));
        assertTrue(s.isPlaying());
        assertEquals(1, s.tapCount);

        // A non-media face is not the manager's business.
        assertFalse(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 7, 0.5f, 0.5f));

        // Master off: the tap still names a media face, but
        // nothing starts and the live surface is gone via the
        // toggle edge.
        setMasterToggle(false);
        MediaSurfaceManager.INSTANCE.onMasterToggleChanged(false);
        assertEquals(0, MediaSurfaceManager.INSTANCE.surfaceCount());
        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 2, 0.5f, 0.5f));
        assertEquals(0, MediaSurfaceManager.INSTANCE.surfaceCount());
        setMasterToggle(true);
    }

    @Test
    public void liveSurfaceCapHoldsAtFour() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        MediaSurfaceManager.INSTANCE.installForTest(stubFactory(made));
        setMasterToggle(true);
        SLObjectInfo obj = bareObject(OBJECT_ID);
        for (int i = 0; i < 6; i++) {
            SLMediaEntry e = new SLMediaEntry();
            e.currentURL = "https://media.example.com/" + i;
            e.autoPlay = true;
            UUID tex = UUID.fromString(String.format("77777777-0000-0000-0000-%012d", i));
            MediaSurfaceManager.INSTANCE.registerFaceBinding(obj, i, tex, e);
        }
        assertEquals(MediaPolicy.MAX_LIVE_SURFACES,
                MediaSurfaceManager.INSTANCE.surfaceCount());
    }

    // ---------- Phase 0/1: parcel media ----------

    static ParcelData parcelFixture() {
        LLSDNode[] bitmap = new LLSDNode[0];
        LLSDMap map = new LLSDMap(new LLSDMap.LLSDMapEntry[]{
                new LLSDMap.LLSDMapEntry("LocalID", new LLSDInt(42)),
                new LLSDMap.LLSDMapEntry("Name", new LLSDString("Media Parcel")),
                new LLSDMap.LLSDMapEntry("Desc", new LLSDString("")),
                new LLSDMap.LLSDMapEntry("MusicURL", new LLSDString("http://music.example.com/stream")),
                new LLSDMap.LLSDMapEntry("SnapshotID", new LLSDUUID(UUID.fromString("00000000-0000-0000-0000-000000000000"))),
                new LLSDMap.LLSDMapEntry("MediaID", new LLSDUUID(PARCEL_TEX)),
                new LLSDMap.LLSDMapEntry("MediaURL", new LLSDString("https://parcel.example.com/show")),
                new LLSDMap.LLSDMapEntry("MediaAutoScale", new LLSDInt(1)),
                new LLSDMap.LLSDMapEntry("MediaWidth", new LLSDInt(800)),
                new LLSDMap.LLSDMapEntry("MediaHeight", new LLSDInt(450)),
                new LLSDMap.LLSDMapEntry("MediaLoop", new LLSDInt(1)),
                new LLSDMap.LLSDMapEntry("Bitmap", new com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBinary(new byte[512])),
        });
        return new ParcelData(map);
    }

    @Test
    public void parcelMediaIsParsedAndApplied() throws Exception {
        ParcelData data = parcelFixture();
        // The music URL and the web-media URL stay distinct.
        assertEquals("http://music.example.com/stream", data.getMediaURL());
        assertEquals("https://parcel.example.com/show", data.getParcelMediaURL());
        assertEquals(PARCEL_TEX, data.getParcelMediaID());
        assertTrue(data.isParcelMediaAutoScale());
        assertTrue(data.isParcelMediaLoop());
        assertEquals(800, data.getParcelMediaWidth());

        final List<StubSurface> made = new ArrayList<>();
        MediaSurfaceManager.INSTANCE.installForTest(stubFactory(made));
        setMasterToggle(true);
        ParcelMediaState.setFromParcelData(data);
        ParcelMediaState.Snapshot snapshot = ParcelMediaState.get();
        assertNotNull(snapshot);
        assertTrue(snapshot.hasMedia());
        // Bound by texture ID; ASK policy: no surface until a tap.
        assertTrue(MediaSurfaceManager.INSTANCE.hasBindingForTest(PARCEL_TEX));
        assertEquals(0, MediaSurfaceManager.INSTANCE.surfaceCount());

        // Tap a face whose diffuse texture IS the parcel
        // MediaID: the parcel surface starts.
        SLObjectInfo screen = bareObject(UUID.fromString("55555555-1111-2222-3333-444444444444"));
        SLTextureEntryFace[] faces = new SLTextureEntryFace[32];
        SLTextureEntryFace screenFace = face(PARCEL_TEX, false);
        for (int i = 0; i < 32; i++) {
            faces[i] = screenFace;
        }
        SLTextureEntry te = SLTextureEntry.create(screenFace, faces);
        setField(screen, SLObjectInfo.class, "primDrawParams",
                new PrimDrawParams(new PrimVolumeParams(), te));
        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(screen, 0, 0.25f, 0.75f));
        assertEquals(1, MediaSurfaceManager.INSTANCE.surfaceCount());
        assertTrue(made.get(0).parcel);
        ParcelMediaState.clear();
    }

    @Test
    public void parcelMediaNotAppliedWhenToggleOff() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        MediaSurfaceManager.INSTANCE.installForTest(stubFactory(made));
        setMasterToggle(false);
        ParcelMediaState.setFromParcelData(parcelFixture());
        assertFalse(MediaSurfaceManager.INSTANCE.hasBindingForTest(PARCEL_TEX));
        assertEquals(0, MediaSurfaceManager.INSTANCE.surfaceCount());
        setMasterToggle(true);
        ParcelMediaState.clear();
    }

    // ---------- BUILD 8.3-diag: the anti-churn gate ----------

    @Test
    public void redeliveryWithUnchangedRawSignatureKeepsSurface() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        SLObjectInfo obj = objectWithLiveMediaSurface(made);

        // The churn redelivery (conviction SS4): the media
        // pass is handed effective params whose TE computes
        // NO media faces, while the delivery's raw TE -- the
        // object's media configuration, and so its media
        // signature -- is unchanged. The gate must hold: no
        // unregister, no surface destruction, entries kept.
        PrimDrawParams raw = new PrimDrawParams(new PrimVolumeParams(), mediaTextureEntry());
        setField(obj, SLObjectInfo.class, "rawDrawParams", raw);
        applyMediaOnly(obj, noMediaParams());
        assertNotNull("surface survives an unchanged-signature redelivery",
                MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));
        assertTrue(MediaSurfaceManager.INSTANCE.hasBindingForTest(TEX_A));
        assertNotNull(getField(obj, SLObjectInfo.class, "mediaEntries"));

        // The next clean delivery rebuilds the records from
        // the retained entries -- no refetch, no restart.
        PrimDrawParams again = applyMaterials(obj, raw);
        assertNotNull(again.faceMedia(1));
        assertEquals(TEX_A, again.faceMedia(1).mediaTextureID);
    }

    @Test
    public void genuineMediaRemovalUnregisters() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        final SLObjectInfo obj = objectWithLiveMediaSurface(made);

        // The media genuinely goes: the delivery's raw TE
        // loses the media faces too. BUILD 9.0-diag (churn
        // round 3): the media-less reading is a suspect, not
        // a verdict -- the teardown now waits for the
        // ObjectMedia capability's own answer, and this
        // fixture's answer is faces=0 (fetchEmptyFaces), so
        // the removal confirms and the teardown proceeds.
        fetchEmptyFaces = true;
        PrimDrawParams noMedia = noMediaParams();
        setField(obj, SLObjectInfo.class, "rawDrawParams", noMedia);
        applyMediaOnly(obj, noMedia);
        waitFor("teardown-confirmed verdict", new Condition() {
            @Override
            public boolean met() throws Exception {
                return MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A) == null
                        && getField(obj, SLObjectInfo.class, "mediaEntries") == null;
            }
        });
        assertNull(MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));
        assertFalse(MediaSurfaceManager.INSTANCE.hasBindingForTest(TEX_A));
        assertNull(getField(obj, SLObjectInfo.class, "mediaEntries"));
    }

    // ---------- anti-churn gate verdicts ----------

    @Test
    public void gateTeardownWaitsForConfirmedVerdict() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        SLObjectInfo obj = objectWithLiveMediaSurface(made);

        // Churn round 3: suspect -> verdict. Only the
        // capability's faces=0 answer confirms teardown.
        fetchEmptyFaces = true;
        PrimDrawParams noMedia = noMediaParams();
        setField(obj, SLObjectInfo.class, "rawDrawParams", noMedia);
        applyMediaOnly(obj, noMedia);

        final SLObjectInfo gateObj = obj;
        waitFor("teardown-confirmed verdict", new Condition() {
            @Override
            public boolean met() throws Exception {
                return MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A) == null
                        && getField(gateObj, SLObjectInfo.class,
                                "mediaEntries") == null;
            }
        });
        assertNull(MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));
        assertFalse(MediaSurfaceManager.INSTANCE.hasBindingForTest(TEX_A));
    }

    @Test
    public void gateHoldKeepsSurfaceOnRepeatedRedelivery() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        SLObjectInfo obj = objectWithLiveMediaSurface(made);

        PrimDrawParams raw = new PrimDrawParams(new PrimVolumeParams(), mediaTextureEntry());
        setField(obj, SLObjectInfo.class, "rawDrawParams", raw);
        applyMediaOnly(obj, noMediaParams());
        applyMediaOnly(obj, noMediaParams());
        assertTrue(MediaSurfaceManager.INSTANCE.hasBindingForTest(TEX_A));
        assertNotNull(MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));
    }

    // ---------- BUILD 8.6-diag: the terse hold (FAULT 1) ----------

    static PrimDrawParams applyMaterialsTerse(SLObjectInfo obj, PrimDrawParams raw) throws Exception {
        Method m = SLObjectInfo.class.getDeclaredMethod(
                "withMaterials", PrimDrawParams.class, boolean.class);
        m.setAccessible(true);
        return (PrimDrawParams) m.invoke(obj, raw, Boolean.TRUE);
    }

    @Test
    public void terseMediaLessDeliveryHoldsSurfaceAndEntries() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        SLObjectInfo obj = objectWithLiveMediaSurface(made);
        Object entriesBefore = getField(obj, SLObjectInfo.class, "mediaEntries");
        assertNotNull(entriesBefore);

        // The convicted delivery (log _40): a terse update
        // whose pass presents no media faces and whose raw
        // signature computes 0. On 8.4 this tore the surface
        // down (gate teardown -> stop reason=unregister) and
        // the next full delivery restarted the page, burning
        // the thundr session. A terse delivery is not
        // authoritative for TE removal (the reference merges
        // a terse TE per-face and only when the block is
        // non-empty): the pass must HOLD -- entries,
        // signature and surface untouched.
        applyMaterialsTerse(obj, noMediaParams());
        assertNotNull("surface survives a terse media-less delivery",
                MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));
        assertTrue(MediaSurfaceManager.INSTANCE.hasBindingForTest(TEX_A));
        assertTrue("entries record untouched by the terse delivery",
                entriesBefore == getField(obj, SLObjectInfo.class, "mediaEntries"));

        // Terse deliveries stream at movement rates: repeated
        // holds keep the surface.
        applyMaterialsTerse(obj, noMediaParams());
        assertNotNull(MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));

        // The retained entries still serve the next
        // media-carrying delivery -- no refetch, no restart.
        PrimDrawParams raw = new PrimDrawParams(new PrimVolumeParams(), mediaTextureEntry());
        PrimDrawParams again = applyMaterials(obj, raw);
        assertNotNull(again.faceMedia(1));
        assertEquals(TEX_A, again.faceMedia(1).mediaTextureID);
        assertNotNull(MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));
    }

    @Test
    public void fullMediaLessDeliveryAfterTerseHoldStillTearsDown() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        SLObjectInfo obj = objectWithLiveMediaSurface(made);

        applyMaterialsTerse(obj, noMediaParams());
        assertNotNull(MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));

        // The same media-less state from an authoritative
        // (full) delivery is a real removal. BUILD
        // 9.0-diag (churn round 3): it raises the suspect,
        // the capability's faces=0 answer confirms, and
        // the teardown proceeds -- deferred, not immediate.
        fetchEmptyFaces = true;
        applyMaterials(obj, noMediaParams());
        final SLObjectInfo heldObj = obj;
        waitFor("teardown-confirmed verdict", new Condition() {
            @Override
            public boolean met() throws Exception {
                return MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A) == null
                        && getField(heldObj, SLObjectInfo.class,
                                "mediaEntries") == null;
            }
        });
        assertNull(MediaSurfaceManager.INSTANCE.surfaceForTest(TEX_A));
        assertFalse(MediaSurfaceManager.INSTANCE.hasBindingForTest(TEX_A));
        assertNull(getField(obj, SLObjectInfo.class, "mediaEntries"));
    }

    @Test
    public void signatureChangeWithLiveEntriesRefetches() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        SLObjectInfo obj = objectWithLiveMediaSurface(made);

        // A delivery whose media set differs (face 1 now
        // names TEX_B): the pass discards the live entries
        // and re-fetches.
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
        applyMaterials(obj, changed);
        waitFor("refetched entries delivered", new Condition() {
            @Override
            public boolean met() {
                PrimDrawParams p = changedObj.getPrimDrawParams();
                return p != null && p.faceMedia(1) != null
                        && TEX_B.equals(p.faceMedia(1).mediaTextureID);
            }
        });
    }

    @Test
    public void toggleStopStopsAllSurfaces() throws Exception {
        final List<StubSurface> made = new ArrayList<>();
        objectWithLiveMediaSurface(made);
        setMasterToggle(false);
        MediaSurfaceManager.INSTANCE.onMasterToggleChanged(false);
        assertEquals(0, MediaSurfaceManager.INSTANCE.surfaceCount());
        setMasterToggle(true);
    }

    // ---------- draw-params preservation ----------

    @Test
    public void faceMediaSurvivesMaterialAndBakeRewrites() {
        PrimDrawParams base = new PrimDrawParams(new PrimVolumeParams(), mediaTextureEntry());
        FaceMedia[] media = new FaceMedia[32];
        media[1] = new FaceMedia(new SLMediaEntry(), TEX_A);
        PrimDrawParams withMedia = base.withFaceMedia(media);
        assertEquals(TEX_A, withMedia.faceMedia(1).mediaTextureID);
        PrimDrawParams withMaterials = withMedia.withFaceMaterials(new com.lumiyaviewer.lumiya.slproto.prims.FaceMaterial[32]);
        assertEquals(TEX_A, withMaterials.faceMedia(1).mediaTextureID);
        PrimDrawParams backAgain = withMaterials.withFaceMedia(media);
        assertNotNull(backAgain.getFaceMaterials());
        // equals() ignores the media records (the F1 shape):
        // delivery gates on the record comparison instead.
        assertEquals(base, withMedia);
    }
}
