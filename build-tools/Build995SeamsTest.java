import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.nio.*;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.LightingPass;
import com.lumiyaviewer.lumiya.ui.render.PayoffGuard;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;

/* BUILD 9.95: dynamic (local point) lighting + sun
 * shadows, both default OFF, Advanced only, Adaptive
 * graded. Rig seams only; device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class Build995SeamsTest {
    private static String read(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(p)), "UTF-8");
    }
    private static String src(String p) throws Exception {
        return read("../app/src/main/java/com/lumiyaviewer/lumiya/" + p);
    }
    private static ByteBuffer extraParams(int type, byte[] payload) {
        ByteBuffer buf = ByteBuffer.allocate(1 + 2 + 4 + payload.length)
                .order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 1);
        buf.putShort((short) type);
        buf.putInt(payload.length);
        buf.put(payload);
        buf.flip();
        return buf;
    }
    private static byte[] lightPayload(int r, int g, int b, int a,
            float radius, float falloff, float cutoff) {
        ByteBuffer buf = ByteBuffer.allocate(16)
                .order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) r); buf.put((byte) g);
        buf.put((byte) b); buf.put((byte) a);
        buf.putFloat(radius); buf.putFloat(falloff); buf.putFloat(cutoff);
        return buf.array();
    }

    @Test public void lightParamsParseFixture() {
        PrimVolumeParams p = new PrimVolumeParams();
        p.unpackExtraParams(extraParams(32,
                lightPayload(255, 128, 0, 128, 10.0f, 0.5f, 0.0f)));
        assertNotNull(p.LightColor);
        assertEquals(1.0f, p.LightColor[0], 0.001f);
        assertEquals(128 / 255.0f, p.LightColor[1], 0.001f);
        assertEquals(0.0f, p.LightColor[2], 0.001f);
        assertEquals(128 / 255.0f, p.LightColor[3], 0.001f);
        assertEquals(10.0f, p.LightRadius, 0.001f);
        assertEquals(0.5f, p.LightFalloff, 0.001f);
        // Clamps: radius 0.1..20, falloff 0.01..2.
        PrimVolumeParams q = new PrimVolumeParams();
        q.unpackExtraParams(extraParams(32,
                lightPayload(1, 2, 3, 4, 100.0f, 5.0f, 0.0f)));
        assertEquals(20.0f, q.LightRadius, 0.001f);
        assertEquals(2.0f, q.LightFalloff, 0.001f);
        // Short payload: no light, no crash.
        PrimVolumeParams r = new PrimVolumeParams();
        r.unpackExtraParams(extraParams(32, new byte[4]));
        assertNull(r.LightColor);
        // Equals/hash carry the light (pooled identity).
        PrimVolumeParams p2 = new PrimVolumeParams();
        p2.unpackExtraParams(extraParams(32,
                lightPayload(255, 128, 0, 128, 10.0f, 0.5f, 0.0f)));
        assertEquals(p, p2);
        assertEquals(p.hashCode(), p2.hashCode());
        assertNotEquals(p, q);
        assertNotEquals(p, new PrimVolumeParams());
        // Copy is independent; clear works.
        PrimVolumeParams copy = p.copyParams();
        copy.clearLightParams();
        assertNull(copy.LightColor);
        assertNotNull(p.LightColor);
    }

    @Test public void settingsDefaultsOff() throws Exception {
        String perf = read("../app/src/main/res/xml/preferences_3d_perf.xml");
        int scene = perf.indexOf("Scene detail");
        int lighting = perf.indexOf("android:title=\"Lighting\"");
        int textures = perf.indexOf("android:title=\"Textures\"");
        assertTrue(scene >= 0 && lighting > scene && textures > lighting);
        assertTrue(perf.contains("android:title=\"Dynamic lighting\""));
        assertTrue(perf.contains("android:key=\"gl_dynamic_lighting\""));
        assertTrue(perf.contains("android:title=\"Shadows\""));
        assertTrue(perf.contains("android:key=\"gl_shadows\""));
        assertTrue(perf.contains("Advanced rendering only"));
        assertTrue(perf.contains("may cost FPS and add heat"));
        String go = src("GlobalOptions.java");
        assertTrue(go.contains("public boolean dynamicLightingEnabled = false;"));
        assertTrue(go.contains("public boolean shadowsEnabled = false;"));
        // BUILD 9.96: safePrefBoolean (type-mismatch-safe),
        // defaults still OFF.
        assertTrue(go.contains(
            "\"gl_dynamic_lighting\", false)"));
        assertTrue(go.contains("safePrefBoolean"));
        assertTrue(go.contains("\"gl_shadows\", false)"));
        // Materials stays default OFF and separate.
        assertTrue(go.contains("public boolean materialsEnabled = false;"));
    }

    @Test public void adaptiveGradingAndGreying() throws Exception {
        assertEquals(1024, LightingPass.shadowMapSizeFor(true, 0));
        assertEquals(512, LightingPass.shadowMapSizeFor(true, 1));
        assertEquals(0, LightingPass.shadowMapSizeFor(true, 2));
        assertEquals(0, LightingPass.shadowMapSizeFor(false, 0));
        assertEquals(6, LightingPass.lightCapFor(true, 0));
        assertEquals(6, LightingPass.lightCapFor(true, 1));
        assertEquals(3, LightingPass.lightCapFor(true, 2));
        assertEquals(0, LightingPass.lightCapFor(true, 3));
        assertEquals(0, LightingPass.lightCapFor(false, 0));
        GlobalOptions go = GlobalOptions.getInstance();
        go.shadowMapSize = 1024;
        go.dynamicLightCap = 6;
        go.applyAdaptiveLevel(1);
        assertEquals(512, go.shadowMapSize);
        assertEquals(6, go.dynamicLightCap);
        go.shadowMapSize = 1024; go.dynamicLightCap = 6;
        go.applyAdaptiveLevel(2);
        assertEquals(0, go.shadowMapSize);
        assertEquals(3, go.dynamicLightCap);
        go.dynamicLightCap = 6;
        go.applyAdaptiveLevel(3);
        assertEquals(0, go.dynamicLightCap);
        go.clearAdaptiveFloor();
        String sf = src("ui/settings/SettingsFragment.java");
        int keys = sf.indexOf("ADAPTIVE_CONTROLLED_KEYS");
        String block = sf.substring(keys, keys + 700);
        assertTrue(block.contains("\"gl_dynamic_lighting\""));
        assertTrue(block.contains("\"gl_shadows\""));
        assertTrue(block.contains("\"avatarCountLimit\""));
        assertFalse(block.contains("\"gl_dynamic_lod\""));
        assertTrue(sf.contains("512 shadow map"));
        assertTrue(sf.contains("max 3 local lights"));
    }

    @Test public void shaderPresenceAllTiers() throws Exception {
        String[] fsh = {"prim.fsh", "prim_opaque.fsh",
                "prim_30.fsh", "prim_opaque_30.fsh"};
        for (String f : fsh) {
            String s = read("../app/src/main/assets/shaders/" + f);
            assertTrue(f, s.contains("uMatMode == 5"));
            assertTrue(f, s.contains("uniform int uLightCount;"));
            assertTrue(f, s.contains("uLightPosRadius[6]"));
            assertTrue(f, s.contains("uLightColorFalloff[6]"));
            assertTrue(f, s.contains("uniform sampler2D uShadowMap;"));
            assertTrue(f, s.contains("float shadowFactor()"));
            assertTrue(f, s.contains("vec3 pointLights("));
            assertTrue(f, s.contains("vSunColor"));
            assertTrue(f, s.contains("vShadowCoord"));
            assertTrue(f, s.contains("classicLit"));
            assertTrue(f, s.contains("shadowF"));
            assertTrue(f, s.contains("pointDiffusePbr"));
            assertTrue(f, s.contains("pointDiffuseLegacy"));
        }
        String[] vsh = {"prim.vsh", "prim_flexible.vsh",
                "rigged_mesh.vsh", "rigged_mesh_30.vsh", "avatar.vsh"};
        for (String f : vsh) {
            String s = read("../app/src/main/assets/shaders/" + f);
            assertTrue(f, s.contains("uniform highp mat4 uShadowMatrix;"));
            assertTrue(f, s.contains("vSunColor"));
            assertTrue(f, s.contains("vShadowCoord = uShadowMatrix * worldPos;"));
        }
    }

    @Test public void eligibilityMatrix() {
        assertTrue(LightingPass.shadowEligible(true, 1024, 0.8f, false, 1.0f));
        assertFalse(LightingPass.shadowEligible(false, 1024, 0.8f, false, 1.0f));
        assertFalse(LightingPass.shadowEligible(true, 0, 0.8f, false, 1.0f));
        assertFalse(LightingPass.shadowEligible(true, 1024, 0.05f, false, 1.0f));
        assertFalse(LightingPass.shadowEligible(true, 1024, -0.5f, false, 1.0f));
        assertFalse(LightingPass.shadowEligible(true, 1024, 0.8f, true, 1.0f));
        assertFalse(LightingPass.shadowEligible(true, 1024, 0.8f, false, 0.0f));
    }

    @Test public void shadowMatrixCentreAndDepthOrder() {
        float[][] mats = LightingPass.shadowMatrices(
                128.0f, 128.0f, 30.0f, 0.3f, -0.2f, 0.93f, 56.0f, 1024);
        float[] recv = mats[1];
        float[] centre = apply(recv, 128, 128, 30);
        assertEquals(0.5f, centre[0] / centre[3], 0.02f);
        assertEquals(0.5f, centre[1] / centre[3], 0.02f);
        // Higher (toward sun) = smaller shadow depth.
        float[] high = apply(recv, 128, 128, 40);
        float[] low = apply(recv, 128, 128, 20);
        assertTrue(high[2] / high[3] < low[2] / low[3]);
        // Overhead sun does not degenerate.
        float[][] over = LightingPass.shadowMatrices(
                10, 10, 10, 0, 0, 1, 56.0f, 512);
        float[] c2 = apply(over[1], 10, 10, 10);
        assertEquals(0.5f, c2[0] / c2[3], 0.02f);
    }
    private static float[] apply(float[] m, float x, float y, float z) {
        return new float[]{
            m[0] * x + m[4] * y + m[8] * z + m[12],
            m[1] * x + m[5] * y + m[9] * z + m[13],
            m[2] * x + m[6] * y + m[10] * z + m[14],
            m[3] * x + m[7] * y + m[11] * z + m[15]};
    }

    @Test public void passDisciplineSeams() throws Exception {
        String lp = src("render/LightingPass.java");
        assertTrue(lp.contains("rc.setCurPrimProgram(null);"));
        assertTrue(lp.contains("rc.clearFaceTexture();"));
        assertTrue(lp.contains("finally"));
        assertTrue(lp.contains("shadowFailed = true;"));
        assertTrue(lp.contains("getAttachmentID() >= 31"));
        // BUILD 9.96: shadow map moved unit 4 -> 5
        // (unit 4 is the sky bloom texture).
        assertTrue(lp.contains("GL_TEXTURE5"));
        assertTrue(!lp.contains("GL_TEXTURE4"));
        assertTrue(lp.contains("drawShadowCaster"));
        String basic = src("render/shaders/BasicPrimProgram.java");
        assertTrue(basic.contains("stageDynamicLighting"));
        assertTrue(basic.contains("SHADOW_TEXTURE_UNIT"));
        String prim = src("render/drawable/DrawablePrim.java");
        assertTrue(prim.contains("passMask != 3 && !highlight"));
        assertTrue(prim.contains("renderContext.shadowCasterPass ? 5 : 0"));
        String circuit = src("slproto/SLAgentCircuit.java");
        assertTrue(circuit.contains("HandleObjectExtraParams"));
        assertTrue(circuit.contains("applyLightExtraParams"));
        String terrain = src("render/terrain/TerrainPatchGeometry.java");
        assertTrue(terrain.contains("water never casts"));
    }

    /* BUILD 9.95 FG payoff guard: sustain/pause/retry
     * with no flap (2 s polls simulated). */
    private static int polls(PayoffGuard g, long[] t, int n, float fps) {
        int action = PayoffGuard.ACTION_NONE;
        for (int i = 0; i < n; i++) {
            t[0] += 2000;
            int a = g.sample(t[0], true, fps);
            if (a != PayoffGuard.ACTION_NONE) action = a;
        }
        return action;
    }

    @Test public void payoffTransientDoesNotPause() {
        PayoffGuard g = new PayoffGuard();
        long[] t = {0};
        g.reset(0);
        // Grace 10 s + old guard would pause at 3 low polls;
        // 9 low polls (18 s sustained) still no pause.
        assertEquals(PayoffGuard.ACTION_NONE, polls(g, t, 4, 10.0f));
        assertEquals(PayoffGuard.ACTION_NONE, polls(g, t, 9, 10.0f));
        assertEquals(0, g.status());
        // Recovery clears the count (>= 18 hysteresis clear).
        polls(g, t, 1, 25.0f);
        assertEquals(PayoffGuard.ACTION_NONE, polls(g, t, 9, 10.0f));
        assertEquals(0, g.status());
    }

    @Test public void payoffSustainedPauseBackoffQuietRetry() {
        PayoffGuard g = new PayoffGuard();
        long[] t = {0};
        g.reset(0);
        polls(g, t, 4, 30.0f); // grace
        int action = polls(g, t, 10, 12.0f); // 20 s sustained low
        assertEquals(PayoffGuard.ACTION_PAUSED, action);
        assertEquals(3, g.status());
        assertTrue(g.toastDue(t[0])); // first pause may toast
        long pause1 = g.pauseUntilMs() - t[0];
        assertEquals(60000, pause1);
        // Still suspended before backoff expires.
        t[0] += 58000;
        assertEquals(PayoffGuard.ACTION_NONE,
                g.sample(t[0], true, 12.0f));
        // Resume at reduced cost, not full.
        t[0] += 2000;
        assertEquals(PayoffGuard.ACTION_RESUMED_REDUCED,
                g.sample(t[0], true, 12.0f));
        assertEquals(2, g.status());
        // Relapse at reduced cost: longer pause, quiet.
        polls(g, t, 4, 12.0f); // retry grace
        action = polls(g, t, 10, 12.0f);
        assertEquals(PayoffGuard.ACTION_PAUSED, action);
        assertEquals(180000, g.pauseUntilMs() - t[0]);
        assertFalse(g.toastDue(t[0])); // quiet within 10 min
        // Third relapse caps at 300 s.
        t[0] = g.pauseUntilMs();
        assertEquals(PayoffGuard.ACTION_RESUMED_REDUCED,
                g.sample(t[0], true, 12.0f));
        polls(g, t, 4, 12.0f);
        assertEquals(PayoffGuard.ACTION_PAUSED, polls(g, t, 10, 12.0f));
        assertEquals(300000, g.pauseUntilMs() - t[0]);
    }

    @Test public void payoffHealthyRetryReturnsFullAndResets() {
        PayoffGuard g = new PayoffGuard();
        long[] t = {0};
        g.reset(0);
        polls(g, t, 4, 30.0f);
        assertEquals(PayoffGuard.ACTION_PAUSED, polls(g, t, 10, 12.0f));
        t[0] = g.pauseUntilMs();
        assertEquals(PayoffGuard.ACTION_RESUMED_REDUCED,
                g.sample(t[0], true, 25.0f));
        polls(g, t, 4, 25.0f); // grace
        // 5 healthy polls -> back to full.
        assertEquals(PayoffGuard.ACTION_BACK_TO_FULL,
                polls(g, t, 5, 25.0f));
        assertEquals(0, g.status());
        // Sustained healthy resets backoff: next pause 60 s.
        polls(g, t, 15, 25.0f);
        assertEquals(PayoffGuard.ACTION_PAUSED, polls(g, t, 10, 12.0f));
        assertEquals(60000, g.pauseUntilMs() - t[0]);
    }

    @Test public void payoffHysteresisBoundary() {
        PayoffGuard g = new PayoffGuard();
        long[] t = {0};
        g.reset(0);
        polls(g, t, 4, 30.0f);
        // Alternating low / borderline (15-18) decays, never pauses.
        for (int i = 0; i < 20; i++) {
            polls(g, t, 1, 14.0f);
            polls(g, t, 1, 16.0f);
        }
        assertEquals(0, g.status());
        // Inactive generation never pauses.
        assertEquals(PayoffGuard.ACTION_NONE,
                g.sample(t[0] + 2000, false, 5.0f));
        assertEquals(0, g.status());
    }
}
