package com.lumiyaviewer.lumiya.render;

/* BUILD 9.187: colour/texture STILL reverted
 * (Nessa, 9.186-dev vc447 scan 51,
 * 2026-12-29). Same 0.5 m box localID
 * 337783174, WelcomeHubSandbox. Timeline:
 * plywood/white -> red tint ff1313d6 present
 * 13:56:48 -> plywood/white 13:57:04;
 * chosen texture 438b2c7a present 13:57:19
 * and 13:57:24 -> plywood/white 13:58:12.
 * Counters: ObjectImage packets=19, zero
 * MediaURL, holds=3, deselectBlocked=6,
 * exact re-sends fired, echoMatch=3,
 * echoMismatch=0. The echo check only ever
 * saw the local prediction; the sim's
 * authoritative state never changed (other
 * users never saw it), and a later
 * authoritative update (re-select reply)
 * overwrote the prediction with the sim's
 * original entry.
 *
 * The one wire-form divergence left after
 * the 9.182-9.186 audits (packet shape,
 * MediaURL, selection hold all matched
 * Firestorm sendTEUpdate / llselectmgr):
 * the TE blob itself. Phoenix sent the
 * compact default-only form (47 bytes,
 * teFaceMask=0x0, hasAttribute all, no
 * field 11) because packByteArray collapses
 * faces equal to the default and omits the
 * legacy material-ID field when every ID is
 * zero. The sim's own entry for this prim
 * is the explicit form: teFaceMask=0x1f
 * (faces 0-4 explicit, face 5 = default),
 * hasAttribute=0x7ff on every explicit
 * face, materialID = zero UUID present.
 * Firestorm's selection edits set the value
 * on every selected TE (applyToTEs) and
 * packTEMessage serialises the prim's TE
 * list with its material IDs; it never
 * sends a collapsed default-only entry for
 * a multi-face prim, and never drops
 * field 11. 9.187 therefore packs the
 * ObjectImage TE in that explicit form:
 * default value, then grouped bitfield +
 * value entries for every explicit face
 * (even when equal to the default), for
 * all 11 fields, field 11 always present
 * (zero UUID = no legacy material, same
 * meaning as absent) with no terminating
 * zero bitfield, exactly the wire form the
 * sim itself sent for this prim. The
 * avatar AgentSetAppearance packer
 * (packByteArray) is untouched.
 *
 * Plus verify-and-repair, because the
 * 9.186 echo check compared against the
 * prediction and could never see the
 * revert: 10 s and 25 s after a final
 * apply, Phoenix re-selects the linkset
 * (the probe that elicits the sim's
 * authoritative compressed update, as the
 * PBR-recovery selection probe proved on
 * device), waits for the reply, and
 * compares the authoritative entry with
 * the sent one. A mismatch re-sends the
 * exact bytes once per check with a fresh
 * held selection. A newer apply or Cancel
 * cancels pending checks by the existing
 * token. The hold is released after the
 * last check when no edit session is
 * active.
 *
 * Diagnostic ring (dev scan te9187):
 * timestamped ObjectSelect / ObjectImage
 * send + ack/timeout / ObjectDeselect
 * send + blocked / hold release / Done /
 * probe / authoritative match-mismatch-
 * repair, and every incoming TE delivery
 * for the watched prim (full / compressed
 * / terse / local prediction, mask +
 * texture + stored colour), so the next
 * scan names who overwrites the applied
 * entry and when if it still fails.
 *
 * Pure packer + counters + ring; wiring in
 * WorldViewActivity, SLAgentCircuit and
 * SLObjectInfo. No new toggle. */
public final class Perf9187 {
    public static final long
            AUTH_PROBE1_MS9187 = 10000L;
    public static final long
            AUTH_PROBE2_MS9187 = 25000L;
    public static final long
            AUTH_REPLY_WAIT_MS9187 = 2000L;

    public static volatile long explicitTe9187;
    public static volatile int lastTeLen9187;
    public static volatile long imageAcks9187;
    public static volatile long imageTimeouts9187;
    public static volatile long selectSends9187;
    public static volatile long deselectSends9187;
    public static volatile long authProbes9187;
    public static volatile long authMatch9187;
    public static volatile long authMismatch9187;
    public static volatile long authRepairs9187;
    public static volatile int watchLocalID9187;

    private static final int RING_CAP9187 = 64;
    private static final java.util.ArrayDeque<String>
            ring9187 = new java.util.ArrayDeque<>();

    private Perf9187() {
    }

    /* Timestamped diagnostic ring. Cheap:
     * only edit-session events and TE
     * deliveries for the watched prim. */
    public static void ring9187(String kind,
            int localID, String detail) {
        try {
            long now = System.currentTimeMillis();
            java.util.Calendar cal =
                    java.util.Calendar.getInstance();
            cal.setTimeInMillis(now);
            String line = String.format(
                    "%02d:%02d:%02d.%03d %s id=%d %s",
                    cal.get(java.util.Calendar
                            .HOUR_OF_DAY),
                    cal.get(java.util.Calendar.MINUTE),
                    cal.get(java.util.Calendar.SECOND),
                    cal.get(java.util.Calendar
                            .MILLISECOND),
                    kind, localID,
                    detail == null ? "" : detail);
            synchronized (ring9187) {
                ring9187.addLast(line);
                while (ring9187.size()
                        > RING_CAP9187) {
                    ring9187.pollFirst();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static String teSummary9187(
            com.lumiyaviewer.lumiya.slproto
                    .textures.SLTextureEntry te) {
        if (te == null) {
            return "te=null";
        }
        try {
            com.lumiyaviewer.lumiya.slproto.textures
                    .SLTextureEntryFace def =
                    te.getDefaultTexture();
            java.util.UUID tex = def == null
                    ? null : def.getTextureIDValue();
            return "mask=0x"
                    + Long.toHexString(
                            te.getFaceMask())
                    + " tex=" + (tex == null ? "null"
                            : tex.toString()
                                    .substring(0, 8))
                    + " rgba=0x" + Integer.toHexString(
                            def == null ? 0
                                    : def.getRgba());
        } catch (Throwable t) {
            return "te=?";
        }
    }

    /* Explicit-form TE pack for ObjectImage.
     * def = default face; faces[i] non-null =
     * explicit face i (values already
     * resolved against def by the caller).
     * Every field: default value, then one
     * bitfield+value group per distinct
     * explicit-face value (faces equal to the
     * default are still written, matching the
     * sim's own entry form), zero terminator
     * -- except field 11 (legacy material
     * IDs), which is always written and has
     * no terminator on the wire. */
    public static byte[] packExplicitTE9187(
            com.lumiyaviewer.lumiya.slproto
                    .textures.SLTextureEntryFace def,
            com.lumiyaviewer.lumiya.slproto
                    .textures.SLTextureEntryFace[]
                    faces) {
        java.nio.ByteBuffer buf =
                java.nio.ByteBuffer.allocate(65535);
        buf.order(java.nio.ByteOrder.LITTLE_ENDIAN);
        int n = faces == null ? 0 : faces.length;
        // Field 1: texture UUID.
        putUUID9187(buf, def.getTextureIDValue());
        java.util.Map<Object, Long> groups =
                groupFaces9187(def, faces, 1);
        for (java.util.Map.Entry<Object, Long> e
                : groups.entrySet()) {
            writeBitfield9187(buf,
                    e.getValue().longValue());
            putUUID9187(buf,
                    (java.util.UUID) e.getKey());
        }
        writeBitfield9187(buf, 0);
        // Field 2: stored RGBA.
        buf.putInt(def.getRgba());
        groups = groupFaces9187(def, faces, 2);
        for (java.util.Map.Entry<Object, Long> e
                : groups.entrySet()) {
            writeBitfield9187(buf,
                    e.getValue().longValue());
            buf.putInt(((Integer) e.getKey())
                    .intValue());
        }
        writeBitfield9187(buf, 0);
        // Fields 3-4: repeat U/V floats.
        for (int field = 3; field <= 4; field++) {
            buf.putFloat(field == 3
                    ? def.getRepeatU()
                    : def.getRepeatV());
            groups = groupFaces9187(def, faces,
                    field);
            for (java.util.Map.Entry<Object, Long> e
                    : groups.entrySet()) {
                writeBitfield9187(buf,
                        e.getValue().longValue());
                buf.putFloat(((Float) e.getKey())
                        .floatValue());
            }
            writeBitfield9187(buf, 0);
        }
        // Fields 5-7: offset U/V, rotation
        // (S16 quantized, packByteArray parity).
        for (int field = 5; field <= 7; field++) {
            putQuantized9187(buf, field,
                    fieldValue9187(def, def, field));
            groups = groupFaces9187(def, faces,
                    field);
            for (java.util.Map.Entry<Object, Long> e
                    : groups.entrySet()) {
                writeBitfield9187(buf,
                        e.getValue().longValue());
                putQuantized9187(buf, field,
                        e.getKey());
            }
            writeBitfield9187(buf, 0);
        }
        // Fields 8-9: material byte, media byte.
        for (int field = 8; field <= 9; field++) {
            buf.put(((Byte) fieldValue9187(
                    def, def, field)).byteValue());
            groups = groupFaces9187(def, faces,
                    field);
            for (java.util.Map.Entry<Object, Long> e
                    : groups.entrySet()) {
                writeBitfield9187(buf,
                        e.getValue().longValue());
                buf.put(((Byte) e.getKey())
                        .byteValue());
            }
            writeBitfield9187(buf, 0);
        }
        // Field 10: glow byte.
        buf.put((byte) (255.0f * def.getGlow()));
        groups = groupFaces9187(def, faces, 10);
        for (java.util.Map.Entry<Object, Long> e
                : groups.entrySet()) {
            writeBitfield9187(buf,
                    e.getValue().longValue());
            buf.put((byte) (255.0f
                    * ((Float) e.getKey())
                            .floatValue()));
        }
        writeBitfield9187(buf, 0);
        // Field 11: legacy material IDs, always
        // present, no terminator.
        java.util.UUID defMid =
                def.getMaterialIDValue();
        putUUID9187(buf, defMid);
        groups = groupFaces9187(def, faces, 11);
        for (java.util.Map.Entry<Object, Long> e
                : groups.entrySet()) {
            writeBitfield9187(buf,
                    e.getValue().longValue());
            putUUID9187(buf,
                    (java.util.UUID) e.getKey());
        }
        byte[] out = new byte[buf.position()];
        buf.position(0);
        buf.get(out);
        explicitTe9187++;
        lastTeLen9187 = out.length;
        return out;
    }

    private static Object fieldValue9187(
            com.lumiyaviewer.lumiya.slproto
                    .textures.SLTextureEntryFace face,
            com.lumiyaviewer.lumiya.slproto
                    .textures.SLTextureEntryFace def,
            int field) {
        switch (field) {
            case 1:
                return face.getTextureID(def);
            case 2:
                return Integer.valueOf(
                        face.getRGBA(def));
            case 3:
                return Float.valueOf(
                        face.getRepeatU(def));
            case 4:
                return Float.valueOf(
                        face.getRepeatV(def));
            case 5:
                return Float.valueOf(
                        face.getOffsetU(def));
            case 6:
                return Float.valueOf(
                        face.getOffsetV(def));
            case 7:
                return Float.valueOf(
                        face.getRotation(def));
            case 8:
                return Byte.valueOf(
                        face.getMaterial(def));
            case 9:
                return Byte.valueOf(
                        face.getMedia(def));
            case 10:
                return Float.valueOf(
                        face.getGlow(def));
            default: {
                java.util.UUID mid =
                        face.getMaterialID(def);
                return mid == null
                        ? new java.util.UUID(0L, 0L)
                        : mid;
            }
        }
    }

    /* Group explicit faces by equal field
     * value, preserving face order. Null
     * texture UUIDs group under the zero
     * UUID so the wire never carries a
     * missing value. */
    private static java.util.Map<Object, Long>
            groupFaces9187(
            com.lumiyaviewer.lumiya.slproto
                    .textures.SLTextureEntryFace def,
            com.lumiyaviewer.lumiya.slproto
                    .textures.SLTextureEntryFace[]
                    faces,
            int field) {
        java.util.Map<Object, Long> groups =
                new java.util.LinkedHashMap<>();
        if (faces == null) {
            return groups;
        }
        for (int i = 0; i < faces.length
                && i < 45; i++) {
            if (faces[i] == null) {
                continue;
            }
            Object value = fieldValue9187(
                    faces[i], def, field);
            if (value == null) {
                value = new java.util.UUID(0L, 0L);
            }
            Long mask = groups.get(value);
            groups.put(value, Long.valueOf(
                    (mask == null ? 0L
                            : mask.longValue())
                            | (1L << i)));
        }
        return groups;
    }

    private static void putQuantized9187(
            java.nio.ByteBuffer buf, int field,
            Object value) {
        float f = ((Float) value).floatValue();
        if (field == 7) {
            buf.putShort((short) ((f / 6.2831855f)
                    * 32767.0f));
        } else {
            buf.putShort((short) (32767.0f * f));
        }
    }

    private static void putUUID9187(
            java.nio.ByteBuffer buf,
            java.util.UUID uuid) {
        buf.order(java.nio.ByteOrder.BIG_ENDIAN);
        buf.putLong(uuid == null ? 0L
                : uuid.getMostSignificantBits());
        buf.putLong(uuid == null ? 0L
                : uuid.getLeastSignificantBits());
        buf.order(java.nio.ByteOrder.LITTLE_ENDIAN);
    }

    /* Face bitfield: 7 bits per byte,
     * high bit = more bytes follow
     * (ReadFaceBitfield inverse). */
    private static void writeBitfield9187(
            java.nio.ByteBuffer buf, long bits) {
        int count = 1;
        for (long rest = bits >>> 7; rest != 0;
                rest >>>= 7) {
            count++;
        }
        int shift = (count - 1) * 7;
        for (int i = 0; i < count; i++) {
            byte b = (byte) ((bits >>> shift)
                    & 127);
            if (i != count - 1) {
                b = (byte) (b | 128);
            }
            buf.put(b);
            shift -= 7;
        }
    }

    public static String summary9187() {
        StringBuilder sb = new StringBuilder();
        sb.append("explicitTe=").append(explicitTe9187)
                .append(" lastTeLen=")
                .append(lastTeLen9187)
                .append(" imageAcks=")
                .append(imageAcks9187)
                .append(" imageTimeouts=")
                .append(imageTimeouts9187)
                .append(" selectSends=")
                .append(selectSends9187)
                .append(" deselectSends=")
                .append(deselectSends9187)
                .append(" authProbes=")
                .append(authProbes9187)
                .append(" authMatch=")
                .append(authMatch9187)
                .append(" authMismatch=")
                .append(authMismatch9187)
                .append(" authRepairs=")
                .append(authRepairs9187)
                .append(" watch=")
                .append(watchLocalID9187)
                .append(" ring=[");
        synchronized (ring9187) {
            boolean first = true;
            for (String line : ring9187) {
                if (!first) {
                    sb.append(" | ");
                }
                first = false;
                sb.append(line);
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
