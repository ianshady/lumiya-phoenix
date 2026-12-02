package com.lumiyaviewer.lumiya.slproto.auth;

import com.google.common.collect.ImmutableList;
import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/* JADX INFO: compiled from: SLAuthReply.kt */
/* JADX INFO: loaded from: classes9.dex */
@Metadata(d1 = {"\u0000L\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\r\n\u0002\u0010\u0002\n\u0002\b\u0006\n\u0002\u0010 \n\u0002\b\u0007\u0018\u0000 22\u00020\u0001:\u000223BE\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0000\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0004\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u0012\b\u0010\b\u001a\u0004\u0018\u00010\t\u0012\u0006\u0010\n\u001a\u00020\u000b\u0012\b\u0010\f\u001a\u0004\u0018\u00010\t¢\u0006\u0002\u0010\rB\u001f\b\u0016\u0012\u0006\u0010\u000e\u001a\u00020\t\u0012\u0006\u0010\u000f\u001a\u00020\t\u0012\u0006\u0010\u0010\u001a\u00020\u0011¢\u0006\u0002\u0010\u0012J\u0013\u0010#\u001a\u00020\u00042\b\u0010$\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\u0010\u0010%\u001a\u00020&2\u0006\u0010\u0010\u001a\u00020\u0011H\u0002J\u0010\u0010'\u001a\u00020\t2\u0006\u0010\u0010\u001a\u00020\u0011H\u0002J\u0012\u0010(\u001a\u0004\u0018\u00010\u00072\u0006\u0010\u0010\u001a\u00020\u0011H\u0002J\u0010\u0010)\u001a\u00020\t2\u0006\u0010\u0010\u001a\u00020\u0011H\u0002J\b\u0010*\u001a\u00020\u000bH\u0016J\u0006\u0010+\u001a\u00020\u0004J\u0016\u0010,\u001a\b\u0012\u0004\u0012\u00020\u00180-2\u0006\u0010\u0010\u001a\u00020\u0011H\u0002J\u0010\u0010.\u001a\u00020&2\u0006\u0010\u0010\u001a\u00020\u0011H\u0002J\u0018\u0010/\u001a\u00020\u00042\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u00100\u001a\u00020\tH\u0002J\u0018\u00101\u001a\u00020\u0004*\u0004\u0018\u00010\t2\b\u0010$\u001a\u0004\u0018\u00010\tH\u0002R\u0014\u0010\u0013\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0014\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0015\u001a\u00020\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0016\u001a\n\u0012\u0004\u0012\u00020\u0018\u0018\u00010\u00178\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0019\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001a\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001b\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001c\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001d\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001e\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001f\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010 \u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010!\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\"\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u00064"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthReply;", "", "authReply", "fromTeleport", "", "isTemporary", "uuid", "Ljava/util/UUID;", "simAddress", "", "simPort", "", "seedCapability", "(Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthReply;ZZLjava/util/UUID;Ljava/lang/String;ILjava/lang/String;)V", "gridName", "loginURL", "xmlPullParser", "Lorg/xmlpull/v1/XmlPullParser;", "(Ljava/lang/String;Ljava/lang/String;Lorg/xmlpull/v1/XmlPullParser;)V", "agentAppearanceService", "agentID", "circuitCode", "friends", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthReply$Friend;", "inventoryRoot", "isIndeterminate", "message", "mfaHash", "nextMethod", "nextURL", "reason", "secureSessionID", "sessionID", "success", "equals", "other", "finishTag", "", "getInnerText", "getInventoryRootValue", "getSimpleValue", "hashCode", "isMfaChallenge", "parseBuddyList", "", "skipTag", "skipUntilTag", "str", "equalsIgnoreCase", "Companion", "Friend", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLAuthReply {
    public static final String REASON_MFA_CHALLENGE = "mfa_challenge";
    public String agentAppearanceService;
    public UUID agentID;
    public int circuitCode;
    public ImmutableList<Friend> friends;
    public boolean fromTeleport;
    public String gridName;
    public UUID inventoryRoot;
    public boolean isIndeterminate;
    public boolean isTemporary;
    public String loginURL;
    public String message;
    public String mfaHash;
    public String nextMethod;
    public String nextURL;
    public String reason;
    public UUID secureSessionID;
    public String seedCapability;
    public UUID sessionID;
    public String simAddress;
    public int simPort;
    public boolean success;

    /* JADX INFO: compiled from: SLAuthReply.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u001f\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005¢\u0006\u0002\u0010\u0007R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthReply$Friend;", "", "uuid", "Ljava/util/UUID;", "rightsGiven", "", "rightsHas", "(Ljava/util/UUID;II)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Friend {
        public final int rightsGiven;
        public final int rightsHas;
        public final UUID uuid;

        public Friend(UUID uuid, int rightsGiven, int rightsHas) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            this.uuid = uuid;
            this.rightsGiven = rightsGiven;
            this.rightsHas = rightsHas;
        }
    }

    public SLAuthReply(SLAuthReply authReply, boolean fromTeleport, boolean isTemporary, UUID uuid, String simAddress, int simPort, String seedCapability) {
        Intrinsics.checkNotNullParameter(authReply, "authReply");
        this.agentAppearanceService = "";
        this.gridName = "";
        this.loginURL = "";
        this.message = "";
        this.seedCapability = "";
        this.simAddress = "";
        this.gridName = authReply.gridName;
        this.loginURL = authReply.loginURL;
        this.sessionID = authReply.sessionID;
        this.secureSessionID = authReply.secureSessionID;
        this.agentID = uuid == null ? authReply.agentID : uuid;
        this.circuitCode = authReply.circuitCode;
        this.simAddress = simAddress;
        this.simPort = simPort;
        this.seedCapability = seedCapability;
        this.success = authReply.success;
        this.message = authReply.message;
        this.agentAppearanceService = authReply.agentAppearanceService;
        this.inventoryRoot = authReply.inventoryRoot;
        this.friends = authReply.friends;
        this.isIndeterminate = authReply.isIndeterminate;
        this.nextMethod = authReply.nextMethod;
        this.nextURL = authReply.nextURL;
        this.fromTeleport = fromTeleport;
        this.isTemporary = isTemporary;
        this.reason = authReply.reason;
        this.mfaHash = authReply.mfaHash;
    }

    public SLAuthReply(String gridName, String loginURL, XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        Intrinsics.checkNotNullParameter(gridName, "gridName");
        Intrinsics.checkNotNullParameter(loginURL, "loginURL");
        Intrinsics.checkNotNullParameter(xmlPullParser, "xmlPullParser");
        this.agentAppearanceService = "";
        this.gridName = "";
        this.loginURL = "";
        this.message = "";
        this.seedCapability = "";
        this.simAddress = "";
        this.gridName = gridName;
        this.loginURL = loginURL;
        UUID sessionID = null;
        UUID secureSessionID = null;
        UUID agentID = null;
        int circuitCode = 0;
        String simAddress = null;
        int simPort = 0;
        String seedCapability = null;
        boolean success = false;
        String message = "";
        String agentAppearanceService = null;
        UUID inventoryRoot = null;
        List<Friend> buddyList = ImmutableList.of();
        boolean isIndeterminate = false;
        String nextURL = null;
        String nextMethod = null;
        String reason = null;
        String mfaHash = null;
        xmlPullParser.nextTag();
        xmlPullParser.require(2, null, "methodResponse");
        xmlPullParser.nextTag();
        if (skipUntilTag(xmlPullParser, "params")) {
            if (skipUntilTag(xmlPullParser, "param")) {
                if (skipUntilTag(xmlPullParser, "value")) {
                    if (skipUntilTag(xmlPullParser, "struct")) {
                        while (skipUntilTag(xmlPullParser, "member")) {
                            if (skipUntilTag(xmlPullParser, "name")) {
                                String name = getInnerText(xmlPullParser);
                                finishTag(xmlPullParser);
                                if (skipUntilTag(xmlPullParser, "value")) {
                                    if (equalsIgnoreCase(name, "session_id")) {
                                        sessionID = UUIDPool.INSTANCE.getUUID(getSimpleValue(xmlPullParser));
                                    } else if (equalsIgnoreCase(name, "secure_session_id")) {
                                        secureSessionID = UUIDPool.INSTANCE.getUUID(getSimpleValue(xmlPullParser));
                                    } else if (equalsIgnoreCase(name, "agent_id")) {
                                        agentID = UUIDPool.INSTANCE.getUUID(getSimpleValue(xmlPullParser));
                                    } else if (equalsIgnoreCase(name, "circuit_code")) {
                                        Integer decodedCircuitCode = Integer.decode(getSimpleValue(xmlPullParser));
                                        Intrinsics.checkNotNullExpressionValue(decodedCircuitCode, "decode(...)");
                                        circuitCode = decodedCircuitCode.intValue();
                                    } else if (equalsIgnoreCase(name, "sim_ip")) {
                                        simAddress = getSimpleValue(xmlPullParser);
                                    } else if (equalsIgnoreCase(name, "sim_port")) {
                                        Integer decodedSimPort = Integer.decode(getSimpleValue(xmlPullParser));
                                        Intrinsics.checkNotNullExpressionValue(decodedSimPort, "decode(...)");
                                        simPort = decodedSimPort.intValue();
                                    } else if (equalsIgnoreCase(name, "seed_capability")) {
                                        seedCapability = getSimpleValue(xmlPullParser);
                                    } else if (equalsIgnoreCase(name, "login")) {
                                        String loginValue = getSimpleValue(xmlPullParser);
                                        success = equalsIgnoreCase(loginValue, "true");
                                        isIndeterminate = equalsIgnoreCase(loginValue, "indeterminate");
                                    } else if (equalsIgnoreCase(name, "next_url")) {
                                        nextURL = getSimpleValue(xmlPullParser);
                                    } else if (equalsIgnoreCase(name, "next_method")) {
                                        nextMethod = getSimpleValue(xmlPullParser);
                                    } else if (equalsIgnoreCase(name, "reason")) {
                                        reason = getSimpleValue(xmlPullParser);
                                    } else if (equalsIgnoreCase(name, "mfa_hash")) {
                                        mfaHash = getSimpleValue(xmlPullParser);
                                    } else if (equalsIgnoreCase(name, "message")) {
                                        message = getSimpleValue(xmlPullParser);
                                    } else if (equalsIgnoreCase(name, "agent_appearance_service")) {
                                        agentAppearanceService = getSimpleValue(xmlPullParser);
                                    } else if (equalsIgnoreCase(name, "inventory-root")) {
                                        inventoryRoot = getInventoryRootValue(xmlPullParser);
                                    } else if (equalsIgnoreCase(name, "buddy-list")) {
                                        buddyList = parseBuddyList(xmlPullParser);
                                    }
                                    finishTag(xmlPullParser);
                                }
                            } else {
                                throw new XmlPullParserException("Not found name", xmlPullParser, null);
                            }
                            finishTag(xmlPullParser);
                        }
                        finishTag(xmlPullParser);
                    }
                    finishTag(xmlPullParser);
                }
                finishTag(xmlPullParser);
            }
            finishTag(xmlPullParser);
        }
        this.sessionID = sessionID;
        this.secureSessionID = secureSessionID;
        this.agentID = agentID;
        this.circuitCode = circuitCode;
        this.simAddress = simAddress;
        this.simPort = simPort;
        this.seedCapability = seedCapability;
        this.success = success;
        this.message = message;
        this.agentAppearanceService = agentAppearanceService;
        this.inventoryRoot = inventoryRoot;
        this.friends = ImmutableList.copyOf(buddyList);
        this.fromTeleport = false;
        this.isTemporary = false;
        this.isIndeterminate = isIndeterminate;
        this.nextURL = nextURL;
        this.nextMethod = nextMethod;
        this.reason = reason;
        this.mfaHash = mfaHash;
    }

    public final boolean isMfaChallenge() {
        return !this.success && StringsKt.equals(REASON_MFA_CHALLENGE, this.reason, true);
    }

    private final boolean equalsIgnoreCase(String $this$equalsIgnoreCase, String other) {
        return $this$equalsIgnoreCase != null && StringsKt.equals($this$equalsIgnoreCase, other, true);
    }

    private final void finishTag(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        while (xmlPullParser.getEventType() != 1) {
            if (xmlPullParser.getEventType() == 3) {
                xmlPullParser.next();
                return;
            } else if (xmlPullParser.getEventType() == 2) {
                skipTag(xmlPullParser);
            } else {
                xmlPullParser.next();
            }
        }
    }

    private final String getInnerText(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        if (xmlPullParser.getEventType() != 4) {
            return "";
        }
        String text = xmlPullParser.getText();
        xmlPullParser.next();
        return text == null ? "" : text;
    }

    private final UUID getInventoryRootValue(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        UUID uuid = null;
        if (skipUntilTag(xmlPullParser, "array")) {
            if (skipUntilTag(xmlPullParser, "data")) {
                while (skipUntilTag(xmlPullParser, VrSettingsProviderContract.SETTING_VALUE_KEY)) {
                    if (skipUntilTag(xmlPullParser, "struct")) {
                        while (skipUntilTag(xmlPullParser, "member")) {
                            if (skipUntilTag(xmlPullParser, "name")) {
                                String innerText = getInnerText(xmlPullParser);
                                finishTag(xmlPullParser);
                                if (skipUntilTag(xmlPullParser, VrSettingsProviderContract.SETTING_VALUE_KEY)) {
                                    if (equalsIgnoreCase(innerText, "folder_id")) {
                                        uuid = UUID.fromString(getSimpleValue(xmlPullParser));
                                    }
                                    finishTag(xmlPullParser);
                                }
                            }
                            finishTag(xmlPullParser);
                        }
                        finishTag(xmlPullParser);
                    }
                    finishTag(xmlPullParser);
                }
                finishTag(xmlPullParser);
            }
            finishTag(xmlPullParser);
        }
        return uuid;
    }

    private final String getSimpleValue(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        while (xmlPullParser.getEventType() == 4) {
            xmlPullParser.next();
        }
        String nextText = xmlPullParser.nextText();
        xmlPullParser.nextTag();
        Debug.Printf("got value '%s'", nextText);
        Intrinsics.checkNotNull(nextText);
        return nextText;
    }

    private final List<Friend> parseBuddyList(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        LinkedList linkedList = new LinkedList();
        if (skipUntilTag(xmlPullParser, "array")) {
            if (skipUntilTag(xmlPullParser, "data")) {
                while (skipUntilTag(xmlPullParser, VrSettingsProviderContract.SETTING_VALUE_KEY)) {
                    if (skipUntilTag(xmlPullParser, "struct")) {
                        int i = 0;
                        int i2 = 0;
                        UUID uuid = null;
                        while (skipUntilTag(xmlPullParser, "member")) {
                            if (skipUntilTag(xmlPullParser, "name")) {
                                String innerText = getInnerText(xmlPullParser);
                                finishTag(xmlPullParser);
                                if (skipUntilTag(xmlPullParser, VrSettingsProviderContract.SETTING_VALUE_KEY)) {
                                    if (equalsIgnoreCase(innerText, "buddy_id")) {
                                        uuid = UUIDPool.INSTANCE.getUUID(getSimpleValue(xmlPullParser));
                                    } else if (equalsIgnoreCase(innerText, "buddy_rights_given")) {
                                        i2 = Integer.parseInt(getSimpleValue(xmlPullParser));
                                    } else if (equalsIgnoreCase(innerText, "buddy_rights_has")) {
                                        i = Integer.parseInt(getSimpleValue(xmlPullParser));
                                    }
                                    finishTag(xmlPullParser);
                                }
                            }
                            finishTag(xmlPullParser);
                        }
                        if (uuid != null) {
                            linkedList.add(new Friend(uuid, i2, i));
                        }
                        finishTag(xmlPullParser);
                    }
                    finishTag(xmlPullParser);
                }
                finishTag(xmlPullParser);
            }
            finishTag(xmlPullParser);
        }
        return linkedList;
    }

    private final void skipTag(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        int i = 0;
        while (true) {
            switch (xmlPullParser.next()) {
                case 1:
                    return;
                case 2:
                    i++;
                    break;
                case 3:
                    if (i != 0) {
                        i--;
                    } else {
                        xmlPullParser.nextTag();
                        return;
                    }
                    break;
            }
        }
    }

    private final boolean skipUntilTag(XmlPullParser xmlPullParser, String str) throws XmlPullParserException, IOException {
        while (xmlPullParser.getEventType() != 3 && xmlPullParser.getEventType() != 1) {
            if (xmlPullParser.getEventType() == 4) {
                xmlPullParser.next();
            } else {
                if (xmlPullParser.getEventType() == 2 && equalsIgnoreCase(str, xmlPullParser.getName())) {
                    xmlPullParser.next();
                    return true;
                }
                skipTag(xmlPullParser);
            }
        }
        return false;
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof SLAuthReply) {
            return Intrinsics.areEqual(this.simAddress, ((SLAuthReply) other).simAddress) && this.simPort == ((SLAuthReply) other).simPort && Intrinsics.areEqual(this.agentID, ((SLAuthReply) other).agentID) && Intrinsics.areEqual(this.sessionID, ((SLAuthReply) other).sessionID) && this.circuitCode == ((SLAuthReply) other).circuitCode;
        }
        return false;
    }

    public int hashCode() {
        String str = this.simAddress;
        int result = str != null ? str.hashCode() : 0;
        int result2 = ((result * 31) + this.simPort) * 31;
        UUID uuid = this.agentID;
        int result3 = (result2 + (uuid != null ? uuid.hashCode() : 0)) * 31;
        UUID uuid2 = this.sessionID;
        return ((result3 + (uuid2 != null ? uuid2.hashCode() : 0)) * 31) + this.circuitCode;
    }
}
