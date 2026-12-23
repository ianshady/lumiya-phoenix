import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import android.content.SharedPreferences;
import android.database.MatrixCursor;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.orm.InventoryEntryList;
import com.lumiyaviewer.lumiya.render.LightingPass;
import com.lumiyaviewer.lumiya.res.mesh.MeshCache;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDXMLException;
import com.lumiyaviewer.lumiya.ui.render.RenderSettings;
import com.lumiyaviewer.lumiya.ui.settings.PrivacyAlarm;

/* BUILD 9.96: audit hardening seams. Rig only;
 * device verdict pending, nothing confirmed. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class Build996SeamsTest {
    private static String read(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(p)), "UTF-8");
    }
    private static String src(String p) throws Exception {
        return read("../app/src/main/java/com/lumiyaviewer/lumiya/" + p);
    }
    private static void pin(String p, String needle) throws Exception {
        assertTrue(p + " missing: " + needle, src(p).contains(needle));
    }
    private static void pinAbsent(String p, String needle) throws Exception {
        assertFalse(p + " still has: " + needle, src(p).contains(needle));
    }

    /* ---- 22: privacy higher-alert pre-rights ---- */
    @Test public void privacyRestoreMasks() {
        // bits: 1 online, 2 map, 4 modify
        assertEquals(0, PrivacyAlarm.preEnforcementBits(4));
        assertEquals(3, PrivacyAlarm.preEnforcementBits(2)); // map implies online
        assertEquals(3, PrivacyAlarm.preEnforcementBits(7));
        // off/off: enforcement sent nothing, restore sends nothing
        assertEquals(-1, PrivacyAlarm.restoreMaskIfNeeded(0, 0));
        assertEquals(-1, PrivacyAlarm.restoreMaskIfNeeded(4, 0));
        // on/on: both restored, modify preserved
        assertEquals(3, PrivacyAlarm.restoreMaskIfNeeded(0, 3));
        assertEquals(7, PrivacyAlarm.restoreMaskIfNeeded(4, 3));
        // on/off: online only
        assertEquals(1, PrivacyAlarm.restoreMaskIfNeeded(0, 1));
        assertEquals(5, PrivacyAlarm.restoreMaskIfNeeded(4, 1));
        // already restored / unknown pre-state / non-friend: no send
        assertEquals(-1, PrivacyAlarm.restoreMaskIfNeeded(3, 3));
        assertEquals(-1, PrivacyAlarm.restoreMaskIfNeeded(0, null));
        assertEquals(-1, PrivacyAlarm.restoreMaskIfNeeded(null, 3));
    }
    @Test public void privacyPreRightsPersisted() throws Exception {
        pin("ui/settings/PrivacyAlarm.java", "KEY_HIGHER_PRE_RIGHTS");
        pin("ui/settings/PrivacyAlarm.java", "recordPreRightsIfAbsent");
        pin("ui/settings/PrivacyAlarm.java", "clearPreRights");
    }

    /* ---- 20: avatar limit clamp 1..64 ---- */
    @Test public void avatarLimitClamp() {
        assertEquals(1, RenderSettings.clampAvatarCountLimit(0));
        assertEquals(1, RenderSettings.clampAvatarCountLimit(-5));
        assertEquals(5, RenderSettings.clampAvatarCountLimit(5));
        assertEquals(16, RenderSettings.clampAvatarCountLimit(16));
        assertEquals(64, RenderSettings.clampAvatarCountLimit(64));
        assertEquals(64, RenderSettings.clampAvatarCountLimit(9999));
        // Adaptive grading still 3..16
        assertEquals(3, com.lumiyaviewer.lumiya.ui.render
                .AdaptiveGraphics.avatarLimitFor(64, 4));
    }
    @Test public void avatarCacheCap() throws Exception {
        pin("render/DrawableStore.java", "Math.min(avatarCountLimit + 16L, 80L)");
    }

    /* ---- 2: SLMessage header hardening ---- */
    @Test public void slMessageMalformedHeaderReturnsNull() {
        List<Integer> acks = new ArrayList<>();
        // truncated header
        assertNull(SLMessage.Unpack(ByteBuffer.wrap(new byte[]{0x10, 0}),
                ByteBuffer.allocate(64), acks));
        // extra-header skip beyond packet
        assertNull(SLMessage.Unpack(ByteBuffer.wrap(
                new byte[]{0, 0, 0, 0, 1, 100, 1, 2}),
                ByteBuffer.allocate(64), acks));
        // ack flag with negative ack count (0xFF)
        assertNull(SLMessage.Unpack(ByteBuffer.wrap(
                new byte[]{0x10, 0, 0, 0, 1, 0, 0x01, (byte) 0xFF}),
                ByteBuffer.allocate(64), acks));
        // ack count claiming more ack bytes than packet holds
        assertNull(SLMessage.Unpack(ByteBuffer.wrap(
                new byte[]{0x10, 0, 0, 0, 1, 0, 0x01, 0x05}),
                ByteBuffer.allocate(64), acks));
    }

    /* ---- 4: LLSD depth caps ---- */
    @Test public void llsdBinaryDepthCap() throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);
        for (int i = 0; i < 100; i++) { dos.writeByte('['); dos.writeInt(1); }
        dos.writeByte('1');
        for (int i = 0; i < 100; i++) dos.writeByte(']');
        dos.flush();
        try {
            LLSDNode.fromBinary(new DataInputStream(
                    new ByteArrayInputStream(bos.toByteArray())));
            fail("deep binary LLSD accepted");
        } catch (LLSDXMLException expected) { }
        // negative binary length rejected, not NegativeArraySize
        bos.reset(); dos.writeByte('b'); dos.writeInt(-1); dos.flush();
        try {
            LLSDNode.fromBinary(new DataInputStream(
                    new ByteArrayInputStream(bos.toByteArray())));
            fail("negative length accepted");
        } catch (LLSDXMLException expected) { }
        // shallow still parses
        bos.reset(); dos.writeByte('['); dos.writeInt(1);
        dos.writeByte('1'); dos.writeByte(']'); dos.flush();
        assertEquals(1, LLSDNode.fromBinary(new DataInputStream(
                new ByteArrayInputStream(bos.toByteArray()))).getCount());
    }
    @Test public void llsdNotationDepthCap() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100; i++) sb.append('[');
        sb.append('1');
        for (int i = 0; i < 100; i++) sb.append(']');
        try {
            LLSDNode.fromNotation(sb.toString());
            fail("deep notation LLSD accepted");
        } catch (IllegalStateException expected) { }
        assertEquals(1, LLSDNode.fromNotation("[1]").getCount());
    }
    @Test public void llsdOtherParsersCapped() throws Exception {
        pin("slproto/llsd/LLSDNodeFactory.java", "MAX_DEPTH");
        pin("slproto/llsd/LLSDStreamingParser.java", "depth");
    }

    /* ---- 16: mesh caps ---- */
    @Test public void meshCopyCap() throws Exception {
        byte[] data = new byte[100];
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        assertEquals(100, MeshCache.copyCapped(
                new ByteArrayInputStream(data), out, 100));
        try {
            MeshCache.copyCapped(new ByteArrayInputStream(data),
                    new ByteArrayOutputStream(), 50);
            fail("over-cap copy accepted");
        } catch (IOException expected) { }
        pin("res/mesh/MeshCache.java", "32L * 1024L * 1024L");
        pin("slproto/mesh/MeshData.java", "MAX_MESH_FILE_BYTES");
        pin("slproto/mesh/MeshData.java", "CappedInputStream");
    }

    /* ---- 19: closed inventory cursor ---- */
    @Test public void inventoryClosedCursorSizeZero() {
        MatrixCursor c = new MatrixCursor(new String[]{"_id"});
        c.addRow(new Object[]{1}); c.addRow(new Object[]{2});
        InventoryEntryList list = new InventoryEntryList("t", null, c);
        assertEquals(2, list.size());
        list.close();
        assertEquals(0, list.size());
        assertNull(list.get(0));
    }
    @Test public void inventoryAdapterBlanksNullRow() throws Exception {
        pin("ui/inventory/InventoryFolderAdapter.java", "blankRow996");
    }

    /* ---- 24: safe pref getters ---- */
    @Test public void safePrefGetters() {
        SharedPreferences bad = new SharedPreferences() {
            public Map<String, ?> getAll() { return null; }
            public String getString(String k, String d) {
                throw new ClassCastException("type"); }
            public Set<String> getStringSet(String k, Set<String> d) { return d; }
            public int getInt(String k, int d) { return d; }
            public long getLong(String k, long d) { return d; }
            public float getFloat(String k, float d) { return d; }
            public boolean getBoolean(String k, boolean d) {
                throw new ClassCastException("type"); }
            public boolean contains(String k) { return true; }
            public Editor edit() { return null; }
            public void registerOnSharedPreferenceChangeListener(
                    OnSharedPreferenceChangeListener l) { }
            public void unregisterOnSharedPreferenceChangeListener(
                    OnSharedPreferenceChangeListener l) { }
        };
        assertTrue(GlobalOptions.safePrefBoolean(bad, "x", true));
        assertFalse(GlobalOptions.safePrefBoolean(bad, "x", false));
        assertEquals("def", GlobalOptions.safePrefString(bad, "x", "def"));
    }
    @Test public void eepNonFiniteRejected() throws Exception {
        pin("slproto/windlight/EnvironmentManager.java", "isFinite");
    }

    /* ---- 9/10: shadow unit + precision ---- */
    @Test public void shadowUnitFive() throws Exception {
        assertEquals(5, LightingPass.SHADOW_TEXTURE_UNIT);
        pinAbsent("render/LightingPass.java", "GL_TEXTURE4");
        pin("render/LightingPass.java", "GL_TEXTURE5");
        pin("render/shaders/BasicPrimProgram.java", "SHADOW_TEXTURE_UNIT");
        pinAbsent("render/RenderContext.java", "bound on unit 4");
    }
    @Test public void shadowPrecisionHighp() throws Exception {
        for (String f : new String[]{"prim.fsh", "prim_opaque.fsh"}) {
            String s = read("../app/src/main/assets/shaders/" + f);
            assertTrue(f, s.contains("GL_FRAGMENT_PRECISION_HIGH"));
            assertTrue(f, s.contains("SHADOW_PREC vec4 packShadowDepth"));
            assertTrue(f, s.contains("SHADOW_PREC float unpackShadowDepth"));
            assertTrue(f, s.contains("SHADOW_PREC vec3 coord"));
            assertFalse(f, s.contains("unit 4"));
        }
        for (String f : new String[]{"prim_30.fsh", "prim_opaque_30.fsh"}) {
            String s = read("../app/src/main/assets/shaders/" + f);
            assertTrue(f, s.contains("highp vec4 packShadowDepth(highp float"));
            assertTrue(f, s.contains("highp float unpackShadowDepth(highp vec4"));
            assertTrue(f, s.contains("highp vec3 coord"));
            assertFalse(f, s.contains("unit 4"));
        }
    }

    /* ---- core source pins ---- */
    @Test public void activityVisibleWired() throws Exception {
        pin("LumiyaApp.java", "GridConnectionService.setActivityVisible(a, true)");
        pin("LumiyaApp.java", "GridConnectionService.setActivityVisible(a, false)");
    }
    @Test public void selectorThreadHardened() throws Exception {
        pin("slproto/SLConnection.java", "catch (Throwable");
        pin("slproto/SLConnection.java", "finally");
        pin("slproto/SLCircuit.java", "poison");
    }
    @Test public void idleGuardedAndCapsBudget() throws Exception {
        pin("slproto/SLCircuit.java", "CopyOnWriteArrayList");
        pin("slproto/SLThreadingCircuit.java", "InvokeProcessIdle");
        String agent = src("slproto/SLAgentCircuit.java");
        int w = agent.indexOf("public void ProcessWakeup()");
        String body = agent.substring(w, agent.indexOf("\n    }", w));
        assertFalse(body.contains("ProcessIdle()"));
        assertTrue(body.contains("32"));
        pin("slproto/caps/SLCapEventQueue.java", "catch (Throwable");
    }
    @Test public void httpExecutorCoreThree() throws Exception {
        pin("slproto/https/GenericHTTPExecutor.java", "super(3, 3,");
    }
    @Test public void zeroFgHardened() throws Exception {
        String c = src("ui/render/ZeroFgPresenterController.java");
        int created = c.indexOf("onVulkanSurfaceCreated");
        int nullCheck = c.indexOf("if (p == null)", created);
        int active = c.indexOf("activeGeneration = desiredGeneration", created);
        assertTrue(active > nullCheck);
        // onFirstPresented identity check
        int fp = c.indexOf("onFirstPresented");
        assertTrue(c.substring(fp, fp + 900).contains("presenter != owner"));
        pin("ui/render/ZeroFgPresenterController.java", "finally");
        pin("zerofg/ZeroFgPresenter.java", "ReentrantReadWriteLock");
    }
    @Test public void timersAndExecutorsGuarded() throws Exception {
        pin("slproto/modules/SLAvatarControl.java", "catch (Throwable");
        pin("slproto/modules/SLSoundPlayer.java", "catch (Throwable");
        pin("react/UIThreadExecutor.java", "catch (Throwable");
        pin("render/SynchronousExecutor.java", "catch (Throwable");
    }

    /* ---- rendering source pins ---- */
    @Test public void lightsAndCastersCulled() throws Exception {
        pin("render/LightingPass.java", "getWearerWorldTranslation");
        pin("render/LightingPass.java", "LightRadius + 20");
        pin("render/LightingPass.java", "shadowCasterNear");
        pinAbsent("render/LightingPass.java", "Collections.sort(candidates");
    }
    @Test public void contextReset() throws Exception {
        pin("render/LightingPass.java", "resetForNewContext");
        pin("render/GlowPass.java", "resetForNewContext");
        pin("render/WorldViewRenderer.java", "glowPass.resetForNewContext()");
        pin("render/WorldViewRenderer.java", "lightingPass.resetForNewContext()");
    }
    @Test public void matrixAndTextureGuards() throws Exception {
        pin("render/MatrixStack.java", "glPushAndLoadMatrixf");
        String ms = src("render/MatrixStack.java");
        int p = ms.indexOf("glPushAndLoadMatrixf(float[]");
        assertTrue(ms.substring(p, p + 300).contains("preflightAdjust(1)"));
        int q = ms.indexOf("glPushAndMultMatrixf(float[]");
        assertTrue(ms.substring(q, q + 300).contains("preflightAdjust(1)"));
        pin("render/drawable/DrawableFaceTexture.java",
                "volatile boolean textureRequested");
        pin("render/glres/GLResourceCache.java", "BUILD 9.96");
        pin("res/ResourceRequest.java", "AtomicBoolean");
        String da = src("render/avatar/DrawableAvatar.java");
        assertTrue(da.contains("finally"));
    }

    /* ---- UI source pins ---- */
    @Test public void chatDraftsPerChatter() throws Exception {
        pin("ui/render/ChatPanelView.java", "drafts996");
        pin("ui/render/ChatPanelView.java", "lastChatterID996");
        pin("ui/chat/ChatFragment.java", "drafts996");
        pin("ui/chat/ChatFragment.java", "draftOwner996");
    }
    @Test public void adaptiveReapplyAndGreying() throws Exception {
        pin("GlobalOptions.java", "applyAdaptiveLevel(this.adaptiveLevel)");
        String sf = src("ui/settings/SettingsFragment.java");
        int keys = sf.indexOf("ADAPTIVE_CONTROLLED_KEYS");
        String keyBlock = sf.substring(keys, sf.indexOf("};", keys));
        assertFalse(keyBlock.contains("gl_texture_compression"));
        assertTrue(sf.contains("avatar_physics_strength")
                && sf.contains("physicsOn996"));
    }
    @Test public void cacheClearDialogGuarded() throws Exception {
        pin("ui/settings/SettingsFragment.java", "canShowDialog996");
        pin("ui/settings/SettingsFragment.java", "onDestroyView");
    }
}
