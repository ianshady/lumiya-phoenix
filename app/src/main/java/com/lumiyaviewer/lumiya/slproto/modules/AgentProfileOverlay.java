package com.lumiyaviewer.lumiya.slproto.modules;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBinary;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUUID;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarPropertiesReply;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.UUID;

/* BUILD 9.63: AgentProfile capability overlay. The legacy UDP
 * AvatarPropertiesReply truncates about_text/fl_about_text
 * server-side (Firestorm llavatarpropertiesprocessor.h:
 * APT_PROPERTIES_LEGACY "Truncates data!!!"; llpanelprofile
 * discards UDP replies when the AgentProfile cap is present).
 * Phoenix keeps the legacy reply as the base (ProfileURL,
 * CharterMember, flags, partner, images exactly as before)
 * and overlays only sl_about_text/fl_about_text from
 * GET cap/<uuid>. Save is a single-field PUT (Firestorm
 * put_avatar_properties_coro); the UDP update trims long
 * descriptions and remains only the cap-absent fallback.
 *
 * Cache/parcel: full FL text exceeds the variable-1 wire
 * field, so AvatarPropertiesReply is stored as magic "APR1"
 * + LLSD binary map carrying every field. Legacy packed rows
 * (no magic) still load through the old path. */
public final class AgentProfileOverlay {
    public static final byte[] MAGIC = {'A', 'P', 'R', '1'};

    private AgentProfileOverlay() {
    }

    /* Overlay cap texts onto the legacy reply in place.
     * Returns false (reply untouched) on id mismatch or a
     * malformed node. Missing text fields leave legacy text. */
    public static boolean applyCapTexts(AvatarPropertiesReply reply,
            LLSDNode node, UUID expectedId) {
        if (reply == null || node == null || expectedId == null) {
            return false;
        }
        try {
            if (node.keyExists("id")) {
                UUID id = node.byKey("id").asUUID();
                if (id != null && !expectedId.equals(id)) {
                    return false;
                }
            }
            if (node.keyExists("sl_about_text")) {
                String text = node.byKey("sl_about_text").asString();
                if (text != null) {
                    reply.PropertiesData_Field.AboutText =
                            SLMessage.INSTANCE.stringToVariableUTF(text);
                }
            }
            if (node.keyExists("fl_about_text")) {
                String text = node.byKey("fl_about_text").asString();
                if (text != null) {
                    reply.PropertiesData_Field.FLAboutText =
                            SLMessage.INSTANCE.stringToVariableUTF(text);
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static LLSDMap putTextMap(boolean firstLife, String text) {
        return new LLSDMap(new LLSDMap.LLSDMapEntry(
                firstLife ? "fl_about_text" : "sl_about_text",
                new LLSDString(text == null ? "" : text)));
    }

    public static LLSDMap putImageMap(boolean firstLife, UUID imageId) {
        return new LLSDMap(new LLSDMap.LLSDMapEntry(
                firstLife ? "fl_image_id" : "sl_image_id",
                new LLSDUUID(imageId)));
    }

    private static byte[] nz(byte[] b) {
        return b == null ? new byte[0] : b;
    }

    private static UUID nzUuid(UUID u) {
        return u == null ? new UUID(0, 0) : u;
    }

    public static byte[] toCacheBytes(AvatarPropertiesReply r) {
        try {
            LLSDMap map = new LLSDMap(
                new LLSDMap.LLSDMapEntry("agent_id", new LLSDUUID(nzUuid(r.AgentData_Field.AgentID))),
                new LLSDMap.LLSDMapEntry("avatar_id", new LLSDUUID(nzUuid(r.AgentData_Field.AvatarID))),
                new LLSDMap.LLSDMapEntry("image_id", new LLSDUUID(nzUuid(r.PropertiesData_Field.ImageID))),
                new LLSDMap.LLSDMapEntry("fl_image_id", new LLSDUUID(nzUuid(r.PropertiesData_Field.FLImageID))),
                new LLSDMap.LLSDMapEntry("partner_id", new LLSDUUID(nzUuid(r.PropertiesData_Field.PartnerID))),
                new LLSDMap.LLSDMapEntry("about", new LLSDBinary(nz(r.PropertiesData_Field.AboutText))),
                new LLSDMap.LLSDMapEntry("fl_about", new LLSDBinary(nz(r.PropertiesData_Field.FLAboutText))),
                new LLSDMap.LLSDMapEntry("born_on", new LLSDBinary(nz(r.PropertiesData_Field.BornOn))),
                new LLSDMap.LLSDMapEntry("profile_url", new LLSDBinary(nz(r.PropertiesData_Field.ProfileURL))),
                new LLSDMap.LLSDMapEntry("charter_member", new LLSDBinary(nz(r.PropertiesData_Field.CharterMember))),
                new LLSDMap.LLSDMapEntry("flags", new LLSDInt(r.PropertiesData_Field.Flags)));
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            out.write(MAGIC);
            DataOutputStream dos = new DataOutputStream(out);
            map.toBinary(dos);
            dos.flush();
            return out.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean hasMagic(byte[] bytes) {
        if (bytes == null || bytes.length < MAGIC.length) {
            return false;
        }
        for (int i = 0; i < MAGIC.length; i++) {
            if (bytes[i] != MAGIC[i]) {
                return false;
            }
        }
        return true;
    }

    /* Null when the magic is absent (legacy packed row) or the
     * payload is malformed. */
    public static AvatarPropertiesReply fromCacheBytes(byte[] bytes) {
        if (!hasMagic(bytes)) {
            return null;
        }
        try {
            LLSDNode node = LLSDNode.INSTANCE.fromBinary(new DataInputStream(
                    new ByteArrayInputStream(bytes, MAGIC.length,
                            bytes.length - MAGIC.length)));
            AvatarPropertiesReply r = new AvatarPropertiesReply();
            r.AgentData_Field.AgentID = node.byKey("agent_id").asUUID();
            r.AgentData_Field.AvatarID = node.byKey("avatar_id").asUUID();
            r.PropertiesData_Field.ImageID = node.byKey("image_id").asUUID();
            r.PropertiesData_Field.FLImageID = node.byKey("fl_image_id").asUUID();
            r.PropertiesData_Field.PartnerID = node.byKey("partner_id").asUUID();
            r.PropertiesData_Field.AboutText = node.byKey("about").asBinary();
            r.PropertiesData_Field.FLAboutText = node.byKey("fl_about").asBinary();
            r.PropertiesData_Field.BornOn = node.byKey("born_on").asBinary();
            r.PropertiesData_Field.ProfileURL = node.byKey("profile_url").asBinary();
            r.PropertiesData_Field.CharterMember = node.byKey("charter_member").asBinary();
            r.PropertiesData_Field.Flags = node.byKey("flags").asInt();
            return r;
        } catch (Exception e) {
            return null;
        }
    }
}
