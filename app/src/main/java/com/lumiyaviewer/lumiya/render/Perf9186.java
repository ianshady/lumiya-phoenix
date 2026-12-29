package com.lumiyaviewer.lumiya.render;

/* BUILD 9.186: colour/texture reverted and
 * other users never saw the change (Nessa,
 * 9.185-dev vc445 scan 49, 2026-12-29).
 * Timeline: 12:50:47 plywood/white;
 * 12:51:00 chosen texture present locally;
 * 12:51:16 texture + red tint present
 * locally; 12:51:49 plywood/white again.
 * Exact-byte re-sends fired (8) yet the
 * sim's authoritative state stayed
 * plywood/white: local prediction only.
 *
 * Byte-level audit vs Firestorm (reference
 * of record) and the message template:
 * - ObjectImage Low 96 NotTrusted Zerocoded,
 *   AgentData AgentID/SessionID, ObjectData
 *   Variable {ObjectLocalID U32, MediaURL
 *   Variable 1, TextureEntry Variable 2}:
 *   Phoenix pack matches field for field,
 *   reliable, one prim per message
 *   (llviewerobject.cpp sendTEUpdate).
 * - TE pack (47 bytes for the scan prim):
 *   default UUID big-endian, then RGBA /
 *   repeat / offset / rotation / material /
 *   media / glow little-endian with zero
 *   face bitfields, equal faces collapsed
 *   to the default. The same packer feeds
 *   AgentSetAppearance, which the sim
 *   accepts on device, so TE shape, colour
 *   inversion (stored 0xe4e445 = red) and
 *   collapse are exonerated.
 * - ObjectSelect Low 110 / ObjectDeselect
 *   Low 111 shapes match llselectmgr.cpp.
 *
 * Two divergences remained:
 * (1) MediaURL: Firestorm sendTEUpdate
 *     sends addString("MediaURL", NULL)
 *     when the prim has no media, which
 *     packs a zero-length variable. Phoenix
 *     sent a one-byte NUL string. 9.186
 *     sends zero-length when empty, and
 *     the NUL-terminated string otherwise.
 * (2) Selection hold: Firestorm holds the
 *     edit selection for the whole Texture
 *     session and deselects only when the
 *     selection is cleared. Phoenix
 *     re-selected immediately before each
 *     ObjectImage but let its own machinery
 *     deselect the edit prim in between:
 *     name-batch transient deselects
 *     (answered/timeout), pick changes via
 *     the renderer, and Done. Only the
 *     single pickedLocalID was exempt, and
 *     only from transient deselects; the
 *     linkset children were never exempt.
 *     9.186 holds the whole edit linkset
 *     sim-selected from Edit open / apply
 *     until Done plus the re-send window:
 *     no Phoenix path may deselect a held
 *     prim, and blocked attempts are
 *     counted so the next scan proves it.
 *
 * Plus an echo check, not a blind re-send:
 * 6 s after a final apply (after the 1.5 s
 * and 4.5 s exact re-sends), the prim's
 * current raw TE is compared with the sent
 * entry; only if the authoritative echo
 * reverted it does one exact re-apply fire,
 * with a fresh held selection. Match /
 * mismatch / retry are counted.
 *
 * Pure rules + counters; wiring lives in
 * WorldViewActivity and SLAgentCircuit.
 *
 * NEGATIVE CHANNELS (same build): chat on
 * negative channels was unusable. The old
 * SendLocalChatMessage parser counted
 * digits only after '/', so "/-123 foo"
 * counted zero digits, parseInt("") threw,
 * the catch left channel 0 and the whole
 * "/-123 foo" went out as public chat
 * text. Firestorm llchatbar.cpp
 * stripChannelNumber accepts '/'
 * followed by digits, or '-' then digits
 * (S32 channel), "/20foo" and "/20 foo"
 * alike, plus "//foo" repeating the last
 * special channel; gestures and talk
 * animation only on channel 0. 9.186
 * mirrors that parse exactly (clamping
 * to S32 range like strtol), preserving
 * normal chat, positive channels, IM /
 * group routing and typing (separate
 * paths, untouched). ChatFromViewer
 * Channel is already S32 on the wire,
 * and the SLURL chat path already builds
 * "/-123 text", so this one parser fixes
 * both entry points. */
public final class Perf9186 {
    public static final long
            ECHO_CHECK_DELAY_MS9186 = 6000L;
    public static final long
            HOLD_RELEASE_DELAY_MS9186 = 7000L;

    public static volatile long packets9186;
    public static volatile long mediaEmpty9186;
    public static volatile long mediaPresent9186;
    public static volatile int lastLocalID9186;
    public static volatile int lastTeLen9186;
    public static volatile int lastMediaLen9186;
    public static volatile long holds9186;
    public static volatile long deselectBlocked9186;
    public static volatile long echoMatch9186;
    public static volatile long echoMismatch9186;
    public static volatile long echoRetry9186;
    public static volatile int heldNow9186;
    public static volatile long negChannelSends9186;
    public static volatile long posChannelSends9186;
    public static volatile int lastChatChannel9186;
    public static volatile long memoryClears9186;
    public static volatile long autoMemoryClears9186;
    public static volatile long lastAutoClearMs9186;
    public static volatile long lastHeapBefore9186;
    public static volatile long lastHeapAfter9186;
    private static final java.util.concurrent.atomic
            .AtomicBoolean clearing9186 =
            new java.util.concurrent.atomic
                    .AtomicBoolean(false);

    private Perf9186() {
    }

    /* Firestorm addString(NULL) shape: no
     * media packs zero-length; a real URL
     * packs NUL-terminated. Returns the
     * variable bytes to send. */
    public static byte[] mediaURLBytes9186(
            String mediaURL) {
        if (mediaURL == null
                || mediaURL.isEmpty()) {
            return new byte[0];
        }
        return com.lumiyaviewer.lumiya.slproto
                .SLMessage.INSTANCE
                .stringToVariableUTF(mediaURL);
    }

    /* Echo comparison: the applied face
     * (face < 0 means all faces, read the
     * default) must carry the sent texture
     * and stored colour. Null-safe. */
    public static boolean teEchoMatches9186(
            java.util.UUID sentTex,
            int sentRgba,
            java.util.UUID currentTex,
            int currentRgba) {
        if (sentRgba != currentRgba) {
            return false;
        }
        if (sentTex == null) {
            return currentTex == null;
        }
        return sentTex.equals(currentTex);
    }

    /* Firestorm stripChannelNumber mirror.
     * Returns {channel, text}; channel is
     * the parsed S32 (negative allowed),
     * lastChannel for "//text" repeat, or
     * 0 with the input unchanged for normal
     * chat. "/-123 foo", "/-123foo",
     * "/20 foo", "/20foo" all parse; "/-",
     * "/-x", "/ hello", "/" stay normal
     * chat. Overflow clamps to S32 range. */
    public static Object[] parseChatChannel9186(
            String mesg, int lastChannel) {
        if (mesg == null) {
            return new Object[]{0, ""};
        }
        if (mesg.startsWith("//")) {
            return new Object[]{lastChannel,
                    mesg.substring(2)};
        }
        if (mesg.length() >= 2
                && mesg.charAt(0) == '/'
                && (Character.isDigit(mesg.charAt(1))
                || (mesg.charAt(1) == '-'
                && mesg.length() >= 3
                && Character.isDigit(
                        mesg.charAt(2))))) {
            int pos = 1;
            if (mesg.charAt(pos) == '-') {
                pos++;
            }
            while (pos < mesg.length()
                    && Character.isDigit(
                            mesg.charAt(pos))) {
                pos++;
            }
            long value;
            try {
                value = Long.parseLong(
                        mesg.substring(1, pos));
            } catch (NumberFormatException e) {
                value = mesg.charAt(1) == '-'
                        ? Integer.MIN_VALUE
                        : Integer.MAX_VALUE;
            }
            if (value > Integer.MAX_VALUE) {
                value = Integer.MAX_VALUE;
            }
            if (value < Integer.MIN_VALUE) {
                value = Integer.MIN_VALUE;
            }
            String rest = mesg.substring(pos)
                    .trim();
            return new Object[]{(int) value, rest};
        }
        return new Object[]{0, mesg};
    }

    /* BUILD 9.186 Clear memory (manual +
     * opt-in auto): RAM only. Drops every
     * registered reclaimable resource cache
     * (decoded textures/bitmaps and other
     * re-fetchable results; holders keep
     * drawing, entries reload on demand),
     * then a GC hint. Never touches disk
     * cache, settings, credentials,
     * inventory, chat backup or account
     * data; no logout/disconnect. Coalesced:
     * a second tap while clearing is a no-op.
     * Fail-open. Returns {heapBefore,
     * heapAfter, cachesCleared} bytes/count,
     * or null if already clearing. Scan 50
     * showed heap used near total with PSS
     * ~3.0 GB tracking texture uploads, so
     * this frees reclaimable RAM; it cannot
     * fix sim/thermal limits and textures
     * may reload briefly afterwards. */
    public static long[] clearMemory9186(
            boolean automatic) {
        if (!clearing9186.compareAndSet(
                false, true)) {
            return null;
        }
        try {
            long before = heapUsed9186();
            int caches = 0;
            try {
                caches = com.lumiyaviewer.lumiya.res
                        .ResourceMemoryCache
                        .clearAllRegistered9186();
            } catch (Throwable t) {
                // Fail-open.
            }
            try {
                System.gc();
            } catch (Throwable t) {
                // Hint only.
            }
            long after = heapUsed9186();
            memoryClears9186++;
            if (automatic) {
                autoMemoryClears9186++;
                lastAutoClearMs9186 =
                        System.currentTimeMillis();
            }
            lastHeapBefore9186 = before;
            lastHeapAfter9186 = after;
            return new long[]{before, after, caches};
        } finally {
            clearing9186.set(false);
        }
    }

    public static long heapUsed9186() {
        Runtime rt = Runtime.getRuntime();
        return rt.totalMemory() - rt.freeMemory();
    }

    public static boolean isClearing9186() {
        return clearing9186.get();
    }

    public static String summary9186() {
        return "packets=" + packets9186
                + " mediaEmpty=" + mediaEmpty9186
                + " mediaPresent="
                + mediaPresent9186
                + " lastLocalID=" + lastLocalID9186
                + " lastTeLen=" + lastTeLen9186
                + " lastMediaLen="
                + lastMediaLen9186
                + " holds=" + holds9186
                + " heldNow=" + heldNow9186
                + " deselectBlocked="
                + deselectBlocked9186
                + " echoMatch=" + echoMatch9186
                + " echoMismatch="
                + echoMismatch9186
                + " echoRetry=" + echoRetry9186
                + " negChannelSends="
                + negChannelSends9186
                + " posChannelSends="
                + posChannelSends9186
                + " lastChatChannel="
                + lastChatChannel9186
                + " memoryClears=" + memoryClears9186
                + " autoMemoryClears="
                + autoMemoryClears9186
                + " lastAutoClearMs="
                + lastAutoClearMs9186
                + " heapBeforeMB="
                + (lastHeapBefore9186 / 1048576L)
                + " heapAfterMB="
                + (lastHeapAfter9186 / 1048576L);
    }
}
