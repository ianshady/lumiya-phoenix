package com.lumiyaviewer.lumiya.render;

import java.nio.ByteBuffer;

/* BUILD 9.193: JNI draw-command executor wrapper
 * (see Perf9193). Loads liblumiyadrawexec once;
 * any failure latches native off for the session
 * and every batch falls back to the exact Java
 * packet loop, counted. The native side
 * re-validates the whole command buffer before
 * issuing any draw, so a -1 return always means
 * nothing was drawn and Java may redraw the
 * batch exactly. */
public final class DrawExec9193 {
    private DrawExec9193() {
    }

    private static boolean loadTried9193;
    private static boolean loaded9193;
    private static boolean latchedOff9193;
    private static int probeBits9193;

    public static boolean available9193() {
        if (latchedOff9193) {
            return false;
        }
        if (!loadTried9193) {
            loadTried9193 = true;
            try {
                System.loadLibrary("lumiyadrawexec");
                loaded9193 = true;
                probeBits9193 = probe9193();
            } catch (Throwable t) {
                loaded9193 = false;
                latchedOff9193 = true;
                Perf9193.nativeLoadFail9193++;
            }
        }
        return loaded9193;
    }

    /* Bit 1: glDrawElementsIndirect resolved.
     * Bit 2: glMultiDrawElementsIndirectEXT
     * resolved (absent on Nessa's S24 Ultra). */
    public static int probeBits9193() {
        return available9193() ? probeBits9193 : 0;
    }

    /* Re-resolve entry points after a GL context
     * change; called when the resource manager
     * identity changes. */
    public static void resetForContext9193() {
        if (loaded9193 && !latchedOff9193) {
            try {
                reset9193();
                probeBits9193 = probe9193();
            } catch (Throwable t) {
                latchOff9193();
            }
        }
    }

    public static void latchOff9193() {
        latchedOff9193 = true;
    }

    /* Execute n validated commands from a direct
     * buffer. Mode: Perf9193.MODE_NATIVE_9193
     * (glDrawElements loop), MODE_INDIRECT_9193
     * (upload to indirectBuffer, then
     * glDrawElementsIndirect per command),
     * MODE_MULTI_9193 (one multi-draw call).
     * Returns n on success, -1 when nothing was
     * drawn (caller falls back to Java). */
    public static int execute9193(ByteBuffer cmds,
            int n, int indirectBuffer, int mode) {
        if (!available9193()) {
            return -1;
        }
        try {
            return nativeExecute9193(cmds, n,
                    indirectBuffer, mode);
        } catch (Throwable t) {
            latchOff9193();
            return -1;
        }
    }

    private static native int probe9193();

    private static native void reset9193();

    private static native int nativeExecute9193(
            ByteBuffer cmds, int n,
            int indirectBuffer, int mode);
}
