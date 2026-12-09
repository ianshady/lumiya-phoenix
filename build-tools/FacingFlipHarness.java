import com.lumiyaviewer.lumiya.render.avatar.AnimationData;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;

// Build 41 harness for the facing-flip fix (facing-flip-audit.md, candidate A).
// Drives the PRODUCTION sampler path (AnimationRotKeyframe.setInterpolated ->
// LLQuaternion.setLerp -> LLQuaternion.getInverseMatrix) on a pelvis yaw track
// whose adjacent keys straddle the +-180 seam, decoded exactly as the asset
// path decodes them (LLQuaternion.unpackFromVector3, w >= 0 forced).
// On the unmodified sampler the seam checks FAIL (mid-segment sample collapses
// toward identity: facing snaps ~180 away and back). After the hemisphere
// correction in setLerp every check passes, and the non-seam bit-identity
// checks (which pass both before and after) prove dot >= 0 pairs are untouched.
public class FacingFlipHarness {
    static int failures = 0;

    static void check(String name, boolean ok, String detail) {
        System.out.println((ok ? "PASS " : "FAIL ") + name + " :: " + detail);
        if (!ok) failures++;
    }

    static float dot(LLQuaternion a, LLQuaternion b) {
        return a.getX() * b.getX() + a.getY() * b.getY() + a.getZ() * b.getZ() + a.getW() * b.getW();
    }

    // The original setLerp formula, computed inline as the bit-exact reference.
    static float[] plainLerp(LLQuaternion a, float wa, LLQuaternion b, float wb) {
        return new float[]{
            a.getX() * wa + b.getX() * wb,
            a.getY() * wa + b.getY() * wb,
            a.getZ() * wa + b.getZ() * wb,
            a.getW() * wa + b.getW() * wb};
    }

    // Plain lerp against -b (the hemisphere-corrected short way), same shape.
    static float[] flippedLerp(LLQuaternion a, float wa, LLQuaternion b, float wb) {
        return new float[]{
            a.getX() * wa + (-1.0f * b.getX()) * wb,
            a.getY() * wa + (-1.0f * b.getY()) * wb,
            a.getZ() * wa + (-1.0f * b.getZ()) * wb,
            a.getW() * wa + (-1.0f * b.getW()) * wb};
    }

    static boolean bitsEqual(float[] ref, LLQuaternion q) {
        return Float.floatToRawIntBits(ref[0]) == Float.floatToRawIntBits(q.getX())
            && Float.floatToRawIntBits(ref[1]) == Float.floatToRawIntBits(q.getY())
            && Float.floatToRawIntBits(ref[2]) == Float.floatToRawIntBits(q.getZ())
            && Float.floatToRawIntBits(ref[3]) == Float.floatToRawIntBits(q.getW());
    }

    // Yaw of the sampled rotation, measured on the normalized sample (the raw
    // sample is an unnormalized lerp result, as in production).
    static double yawDeg(LLQuaternion q) {
        double n = Math.sqrt((double) q.getX() * q.getX() + (double) q.getY() * q.getY()
            + (double) q.getZ() * q.getZ() + (double) q.getW() * q.getW());
        return Math.toDegrees(2.0 * Math.atan2(q.getY() / n, q.getW() / n));
    }

    static LLQuaternion sample(LLQuaternion a, LLQuaternion b, float t) {
        AnimationData.AnimationRotKeyframe ka = new AnimationData.AnimationRotKeyframe(0.0f, a);
        AnimationData.AnimationRotKeyframe kb = new AnimationData.AnimationRotKeyframe(1.0f, b);
        LLQuaternion out = new LLQuaternion();
        ka.setInterpolated(out, 1.0f - t, kb, t);
        return out;
    }

    static LLQuaternion yawQuat(double deg) {
        double h = Math.toRadians(deg) / 2.0;
        return new LLQuaternion(0f, (float) Math.sin(h), 0f, (float) Math.cos(h));
    }

    public static void main(String[] args) {
        // Seam-crossing pelvis pair, decoded through the production unpacker:
        // yaw +170 and yaw -170 (= 190) are ~20 apart through the seam.
        double s85 = Math.sin(Math.toRadians(85.0));
        LLQuaternion q1 = LLQuaternion.unpackFromVector3(new LLVector3(0f, (float) s85, 0f));
        LLQuaternion q2 = LLQuaternion.unpackFromVector3(new LLVector3(0f, (float) -s85, 0f));
        float d = dot(q1, q2);
        check("seam pair is antipodal (dot < -0.98)", d < -0.98f, "dot=" + d);
        check("decoded keys carry w >= 0 (asset representation)", q1.getW() >= 0 && q2.getW() >= 0,
            "w1=" + q1.getW() + " w2=" + q2.getW());

        LLQuaternion mid = sample(q1, q2, 0.5f);
        double midYaw = yawDeg(mid);
        check("seam mid-segment |yaw| > 170 (true value 180)", Math.abs(midYaw) > 170.0,
            "yaw=" + midYaw + " raw=" + mid);
        float[] m = mid.getInverseMatrix();
        check("seam mid-segment inverse matrix m[0] < -0.9 (not near-identity)", m[0] < -0.9f,
            "m[0]=" + m[0]);

        boolean sweepOk = true;
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 9; i++) {
            float t = i / 10.0f;
            double y = yawDeg(sample(q1, q2, t));
            sb.append(String.format("t=%.1f yaw=%.1f; ", t, y));
            if (Math.abs(y) < 160.0) sweepOk = false;
        }
        check("seam sweep |yaw| > 160 at every t in (0,1)", sweepOk, sb.toString());

        // Bit-identity guard: dot >= 0 pairs must equal the plain weighted sum
        // bit for bit (passes before AND after the fix; the fix must not move
        // any non-seam animation).
        LLQuaternion[][] pairs = {
            {yawQuat(10), yawQuat(30)},
            {yawQuat(-20), yawQuat(15)},
            {new LLQuaternion(0.1f, 0.2f, 0.3f, 0.9f), new LLQuaternion(-0.2f, 0.25f, 0.1f, 0.93f)},
        };
        float[][] weights = {{0.5f, 0.5f}, {0.25f, 0.75f}, {0.9f, 0.1f}, {1f, 0f}, {0f, 1f}};
        boolean bitOk = true;
        String bitDetail = "";
        for (LLQuaternion[] p : pairs) {
            if (dot(p[0], p[1]) < 0) { bitOk = false; bitDetail = "harness bug: pair has dot<0"; break; }
            for (float[] w : weights) {
                LLQuaternion out = new LLQuaternion();
                out.setLerp(p[0], w[0], p[1], w[1]);
                if (!bitsEqual(plainLerp(p[0], w[0], p[1], w[1]), out)) {
                    bitOk = false;
                    bitDetail = "mismatch at w=" + w[0] + "," + w[1] + " got " + out;
                }
            }
        }
        check("non-seam pairs bit-identical to the original plain lerp", bitOk, bitDetail);

        // The fix's exact semantics on the seam pair: plain lerp against -q2.
        boolean flipOk = true;
        String flipDetail = "";
        float[][] fweights = {{0.5f, 0.5f}, {0.25f, 0.75f}, {0.9f, 0.1f}, {0.1f, 0.9f}};
        for (float[] w : fweights) {
            LLQuaternion out = new LLQuaternion();
            out.setLerp(q1, w[0], q2, w[1]);
            if (!bitsEqual(flippedLerp(q1, w[0], q2, w[1]), out)) {
                flipOk = false;
                flipDetail = "mismatch at w=" + w[0] + "," + w[1] + " got " + out;
            }
        }
        check("seam pair equals plain lerp against -q2 (bit-exact)", flipOk, flipDetail);

        System.out.println(failures == 0 ? "ALL PASS" : ("FAILURES: " + failures));
        System.exit(failures == 0 ? 0 : 1);
    }
}
