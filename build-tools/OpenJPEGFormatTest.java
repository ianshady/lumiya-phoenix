import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;

import java.nio.ByteBuffer;
import java.util.HashSet;
import java.util.Set;

// BUILD 50 -- rig proof for the dome-blackening fix
// (dome-alpha-audit.md candidate 1).
//
// The pre-fix upload switches in OpenJPEG.SetAsTexture /
// SetAsTextureTarget used the raw component count as the GL format
// for every count outside {1,3,4} (format = this.num_components),
// an invalid enum: glTexImage2D failed unchecked, no image was
// allocated, and the texture sampled (0,0,0,1) -- solid black.
// SetAsImmutableTexture delegated those counts into the same hole.
// The fix factors the mutable-path selection into
// OpenJPEG.uploadFormatForComponents (a TOTAL mapping) and repacks
// counts > 4 (whose decoded buffer interleaves ALL components per
// pixel, stride num_components) into a tightly packed RGBA buffer
// via OpenJPEG.repackFirstFourToRGBA.
//
// This harness drives those two production helpers directly:
//  - counts 1..6 all map to valid GL formats, counts 1/3/4 to
//    exactly their pre-fix values, 2 to GL_LUMINANCE_ALPHA, and
//    every count >= 4 to GL_RGBA; no count maps to itself;
//  - the repack of a synthetic 5-component (and 6-component)
//    interleaved buffer yields exactly the first four components
//    of each pixel, ignores the extra-components tail region,
//    returns a direct position-0 buffer of width*height*4 bytes,
//    leaves counts <= 4 untouched (same instance), and zero-pads
//    a truncated source instead of reading past its end.
//
// Main-method harness (FacingFlipHarness / C31InternTest
// precedent): OpenJPEG's static initializer loads the native
// library, so the board runs this with a host-built empty
// libopenjpeg.so on java.library.path; the helpers under test are
// pure Java and call no native method.
public class OpenJPEGFormatTest {
    static int failures = 0;

    static void check(String name, boolean ok, String detail) {
        System.out.println((ok ? "PASS " : "FAIL ") + name + " :: " + detail);
        if (!ok) failures++;
    }

    public static void main(String[] args) {
        // ---- format selection, counts 1..6 ----
        int[] expected = {6406, 6410, 6407, 6408, 6408, 6408}; // ALPHA, LUMINANCE_ALPHA, RGB, RGBA x3
        Set<Integer> valid = new HashSet<>();
        valid.add(6406); valid.add(6410); valid.add(6407); valid.add(6408);
        for (int c = 1; c <= 6; c++) {
            int f = OpenJPEG.uploadFormatForComponents(c);
            check("format count " + c, f == expected[c - 1],
                    "expected " + expected[c - 1] + " got " + f);
            check("format count " + c + " is a valid GL format", valid.contains(f), "got " + f);
            check("format count " + c + " is not the raw count", f != c, "got " + f);
        }

        // ---- repack: synthetic 5-component interleaved image ----
        int w = 3, h = 2, comps = 5;
        int pixels = w * h;
        // Main region (pixels*comps) plus an extra-components tail
        // plane (pixels bytes) that the repack must NOT read.
        ByteBuffer src = ByteBuffer.allocateDirect(pixels * comps + pixels);
        for (int p = 0; p < pixels; p++) {
            for (int k = 0; k < comps; k++) {
                src.put(p * comps + k, (byte) (p * 7 + k + 1));
            }
        }
        for (int i = 0; i < pixels; i++) {
            src.put(pixels * comps + i, (byte) 0xEE);
        }
        ByteBuffer out = OpenJPEG.repackFirstFourToRGBA(src, w, h, comps);
        check("repack 5-comp returns a new buffer", out != null && out != src, "");
        check("repack 5-comp is direct", out != null && out.isDirect(), "");
        check("repack 5-comp size", out != null && out.capacity() == pixels * 4,
                "capacity " + (out == null ? -1 : out.capacity()));
        check("repack 5-comp position 0", out != null && out.position() == 0,
                "position " + (out == null ? -1 : out.position()));
        boolean contentOk = out != null;
        if (contentOk) {
            for (int p = 0; p < pixels && contentOk; p++) {
                for (int k = 0; k < 4; k++) {
                    if (out.get(p * 4 + k) != (byte) (p * 7 + k + 1)) {
                        contentOk = false;
                    }
                }
            }
        }
        check("repack 5-comp takes first four components per pixel", contentOk, "");

        // ---- repack: 6 components ----
        int comps6 = 6;
        ByteBuffer src6 = ByteBuffer.allocateDirect(pixels * comps6);
        for (int p = 0; p < pixels; p++) {
            for (int k = 0; k < comps6; k++) {
                src6.put(p * comps6 + k, (byte) (p * 11 + k + 3));
            }
        }
        ByteBuffer out6 = OpenJPEG.repackFirstFourToRGBA(src6, w, h, comps6);
        boolean ok6 = out6 != null && out6.capacity() == pixels * 4;
        if (ok6) {
            for (int p = 0; p < pixels && ok6; p++) {
                for (int k = 0; k < 4; k++) {
                    if (out6.get(p * 4 + k) != (byte) (p * 11 + k + 3)) {
                        ok6 = false;
                    }
                }
            }
        }
        check("repack 6-comp takes first four components per pixel", ok6, "");

        // ---- repack: counts <= 4 are returned unchanged ----
        ByteBuffer src4 = ByteBuffer.allocateDirect(pixels * 4);
        check("repack 4-comp returns src unchanged",
                OpenJPEG.repackFirstFourToRGBA(src4, w, h, 4) == src4, "");
        check("repack 1-comp returns src unchanged",
                OpenJPEG.repackFirstFourToRGBA(src4, w, h, 1) == src4, "");
        check("repack null returns null",
                OpenJPEG.repackFirstFourToRGBA(null, w, h, 5) == null, "");

        // ---- repack: truncated source zero-pads, never overreads ----
        ByteBuffer shortSrc = ByteBuffer.allocateDirect(7); // < pixels*5 = 30
        for (int i = 0; i < 7; i++) {
            shortSrc.put(i, (byte) (i + 40));
        }
        ByteBuffer shortOut = OpenJPEG.repackFirstFourToRGBA(shortSrc, w, h, comps);
        boolean shortOk = shortOut != null && shortOut.capacity() == pixels * 4
                && shortOut.get(0) == (byte) 40 && shortOut.get(1) == (byte) 41
                && shortOut.get(4) == (byte) 45 && shortOut.get(5) == (byte) 46
                && shortOut.get(6) == (byte) 0 && shortOut.get(20) == (byte) 0;
        check("repack truncated source zero-pads", shortOk, "");

        System.out.println(failures == 0 ? "OpenJPEGFormatTest: ALL PASS" : "OpenJPEGFormatTest: " + failures + " FAILURES");
        System.exit(failures == 0 ? 0 : 1);
    }
}
