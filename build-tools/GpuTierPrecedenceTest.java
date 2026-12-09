import com.lumiyaviewer.lumiya.render.caps.GpuCapabilities;
import com.lumiyaviewer.lumiya.render.caps.GpuCapabilities.CompatibilityTier;

// BUILD 7.2 -- rig proof for the chooseTier precedence fix.
//
// Latent fault (predates 7.1; the tier machinery is the rebuild's
// own caps layer): GpuCapabilities.Companion.chooseTier returned
// the PERSISTED tier before ever looking at requestGl20. The
// persisted tier is written per renderer string on every probe,
// so on any device that had ever been tiered A/B the user's
// Advanced-rendering setting (requestGl20) was dead: turning
// Advanced OFF still took the shader path. That nullified the
// rendererShaderCompileError remedy (which sets
// advanced_rendering=false) -- with 7.1's broken shader link the
// fallback bounced Nessa out of the 3D view on every entry, even
// with Advanced deactivated. The bug also cut the other way: a
// persisted TIER_C kept Advanced OFF forever after one C probe,
// even when the user turned it back ON.
//
// Fix (7.2): requestGl20=false -> TIER_C, always, before the
// persisted check; requestGl20=true honours a persisted A/B as
// before, but a persisted TIER_C falls through to the normal
// capability computation and re-probes. All other tier logic is
// byte-identical.
//
// Main-method harness (GlPerfControlsTest precedent). Exercises
// the production chooseTier directly; it is a pure function.
public class GpuTierPrecedenceTest {
    static int failures = 0;

    static void expect(String name, CompatibilityTier want, CompatibilityTier got) {
        boolean ok = want == got;
        System.out.println((ok ? "PASS " : "FAIL ") + name
                + " :: expected " + want + " got " + got);
        if (!ok) failures++;
    }

    // Capable caps: ES3, UBO, big textures, no quirk -> TIER_A by
    // the capability logic. Incapable: no ES3 -> TIER_C by logic.
    public static void main(String[] args) {
        CompatibilityTier A = CompatibilityTier.TIER_A;
        CompatibilityTier B = CompatibilityTier.TIER_B;
        CompatibilityTier C = CompatibilityTier.TIER_C;

        // Explicit OFF beats any persisted tier (the 7.1 bounce).
        expect("off,persisted=A", C,
                GpuCapabilities.chooseTier(false, true, false, true, 8192, A, false));
        expect("off,persisted=B", C,
                GpuCapabilities.chooseTier(false, true, false, true, 8192, B, false));
        expect("off,persisted=C", C,
                GpuCapabilities.chooseTier(false, true, false, true, 8192, C, false));
        expect("off,persisted=null", C,
                GpuCapabilities.chooseTier(false, true, false, true, 8192, null, false));

        // Explicit ON: persisted A/B honoured exactly as before 7.2.
        expect("on,persisted=A", A,
                GpuCapabilities.chooseTier(true, true, false, true, 8192, A, false));
        expect("on,persisted=B", B,
                GpuCapabilities.chooseTier(true, true, false, true, 8192, B, false));

        // Explicit ON: persisted C must NOT short-circuit; the
        // capability computation decides (never stuck at C).
        expect("on,persisted=C,capable", A,
                GpuCapabilities.chooseTier(true, true, false, true, 8192, C, false));
        expect("on,persisted=C,es3-no-ubo", B,
                GpuCapabilities.chooseTier(true, true, false, false, 8192, C, false));
        expect("on,persisted=C,no-es3", C,
                GpuCapabilities.chooseTier(true, false, false, true, 8192, C, false));

        // No persisted tier: capability logic unchanged from <=7.1.
        expect("on,persisted=null,capable", A,
                GpuCapabilities.chooseTier(true, true, false, true, 8192, null, false));
        expect("on,persisted=null,no-es3", C,
                GpuCapabilities.chooseTier(true, false, false, true, 8192, null, false));

        System.out.println(failures == 0
                ? "GpuTierPrecedenceTest: ALL PASS"
                : "GpuTierPrecedenceTest: FAILURES: " + failures);
        System.exit(failures == 0 ? 0 : 1);
    }
}
