package com.lumiyaviewer.lumiya.ui.chat;

import kotlin.collections.KtCollectionsDefaults;


import kotlin.text.KtTextDefaults;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.net.Uri;
import android.text.SpannableStringBuilder;
import android.text.style.ClickableSpan;
import android.view.View;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.dao.UserName;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.profiles.GroupProfileFragment;
import com.lumiyaviewer.lumiya.ui.chat.profiles.UserProfileFragment;
import com.lumiyaviewer.lumiya.ui.common.ChatterReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.LinkMovementMethodSafe;
import com.lumiyaviewer.lumiya.ui.login.TeleportSLURLActivity;
import com.lumiyaviewer.lumiya.ui.search.ParcelInfoFragment;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLURLLinkifier.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010 \n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\bÆ\u0002\u0018\u00002\u00020\u0001:\u0004$%&'B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u0006H\u0002J\u0016\u0010\u000e\u001a\u00020\f2\f\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00060\u0010H\u0002J\u0012\u0010\u0011\u001a\u0004\u0018\u00010\u00122\u0006\u0010\u0013\u001a\u00020\u0014H\u0002J$\u0010\u0015\u001a\b\u0012\u0004\u0012\u00020\u00060\u00102\f\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00060\u00102\u0006\u0010\u0017\u001a\u00020\u0018H\u0002J\u0014\u0010\u0019\u001a\u0004\u0018\u00010\u001a2\b\u0010\u001b\u001a\u0004\u0018\u00010\u0006H\u0002J\u001e\u0010\u001c\u001a\u00020\u00062\u0006\u0010\u001d\u001a\u00020\u00062\f\u0010\u001e\u001a\b\u0012\u0004\u0012\u00020\u00060\u0010H\u0002J\u001e\u0010\u001f\u001a\u00020 2\u0006\u0010\u001b\u001a\u00020\u00062\u0006\u0010!\u001a\u00020\u001a2\u0006\u0010\"\u001a\u00020#R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006("}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/SLURLLinkifier;", "", "()V", "CANDIDATE_PATTERN", "Lkotlin/text/Regex;", "TRAILING_PUNCT", "", "movementMethod", "Lcom/lumiyaviewer/lumiya/ui/common/LinkMovementMethodSafe;", "getMovementMethod", "()Lcom/lumiyaviewer/lumiya/ui/common/LinkMovementMethodSafe;", "classify", "Lcom/lumiyaviewer/lumiya/ui/chat/SLURLLinkifier$Parsed;", "rawUrl", "classifyApp", "path", "", "findActivity", "Landroid/app/Activity;", "context", "Landroid/content/Context;", "numericCoords", "segments", TypedValues.TransitionType.S_FROM, "", "parseUUID", "Ljava/util/UUID;", "text", "placeLabel", "region", "coords", "processBody", "Lcom/lumiyaviewer/lumiya/ui/chat/SLURLLinkifier$BodyResult;", "agentUUID", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "BodyResult", "Kind", "Parsed", "SLURLSpan", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLURLLinkifier {
    private static final String TRAILING_PUNCT = ".,;:!?)\"']";
    public static final SLURLLinkifier INSTANCE = new SLURLLinkifier();
    private static final LinkMovementMethodSafe movementMethod = new LinkMovementMethodSafe();
    private static final Regex CANDIDATE_PATTERN = new Regex("(?i)(secondlife://\\S+|https?://(?:maps\\.secondlife\\.com|slurl\\.com|www\\.slurl\\.com)/secondlife/\\S+)");

    /* JADX INFO: compiled from: SLURLLinkifier.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\t\b\u0082\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\t¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/SLURLLinkifier$Kind;", "", "(Ljava/lang/String;I)V", "PROFILE", "GROUP_PROFILE", "PARCEL_INFO", "OPEN_IM", "TELEPORT", "CHAT_SEND", "SKIP", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private enum Kind {
        PROFILE,
        GROUP_PROFILE,
        PARCEL_INFO,
        OPEN_IM,
        TELEPORT,
        CHAT_SEND,
        SKIP;

        private static final /* synthetic */ Kind[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<Kind> getEntries() {
            return $ENTRIES;
        }
    }

    private SLURLLinkifier() {
    }

    public final LinkMovementMethodSafe getMovementMethod() {
        return movementMethod;
    }

    /* JADX INFO: compiled from: SLURLLinkifier.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0006\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/SLURLLinkifier$BodyResult;", "", "body", "Landroid/text/SpannableStringBuilder;", "hasLinks", "", "(Landroid/text/SpannableStringBuilder;Z)V", "getBody", "()Landroid/text/SpannableStringBuilder;", "getHasLinks", "()Z", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class BodyResult {
        private final SpannableStringBuilder body;
        private final boolean hasLinks;

        public BodyResult(SpannableStringBuilder body, boolean hasLinks) {
            Intrinsics.checkNotNullParameter(body, "body");
            this.body = body;
            this.hasLinks = hasLinks;
        }

        public final SpannableStringBuilder getBody() {
            return this.body;
        }

        public final boolean getHasLinks() {
            return this.hasLinks;
        }
    }

    /* JADX INFO: compiled from: SLURLLinkifier.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\f\b\u0002\u0018\u00002\u00020\u0001B9\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\t\u0012\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u000bR\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0013\u0010\n\u001a\u0004\u0018\u00010\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0013\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u000fR\u0013\u0010\u0006\u001a\u0004\u0018\u00010\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/SLURLLinkifier$Parsed;", "", "kind", "Lcom/lumiyaviewer/lumiya/ui/chat/SLURLLinkifier$Kind;", "label", "", "uuid", "Ljava/util/UUID;", "channel", "", "chatText", "(Lcom/lumiyaviewer/lumiya/ui/chat/SLURLLinkifier$Kind;Ljava/lang/String;Ljava/util/UUID;ILjava/lang/String;)V", "getChannel", "()I", "getChatText", "()Ljava/lang/String;", "getKind", "()Lcom/lumiyaviewer/lumiya/ui/chat/SLURLLinkifier$Kind;", "getLabel", "getUuid", "()Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class Parsed {
        private final int channel;
        private final String chatText;
        private final Kind kind;
        private final String label;
        private final UUID uuid;

        public Parsed(Kind kind, String label, UUID uuid, int channel, String chatText) {
            Intrinsics.checkNotNullParameter(kind, "kind");
            this.kind = kind;
            this.label = label;
            this.uuid = uuid;
            this.channel = channel;
            this.chatText = chatText;
        }

        public /* synthetic */ Parsed(Kind kind, String str, UUID uuid, int i, String str2, int i2, DefaultConstructorMarker defaultConstructorMarker) {
            this(kind, str, (i2 & 4) != 0 ? null : uuid, (i2 & 8) != 0 ? 0 : i, (i2 & 16) != 0 ? null : str2);
        }

        public final Kind getKind() {
            return this.kind;
        }

        public final String getLabel() {
            return this.label;
        }

        public final UUID getUuid() {
            return this.uuid;
        }

        public final int getChannel() {
            return this.channel;
        }

        public final String getChatText() {
            return this.chatText;
        }
    }

    public final BodyResult processBody(String text, UUID agentUUID, UserManager userManager) {
        Intrinsics.checkNotNullParameter(text, "text");
        Intrinsics.checkNotNullParameter(agentUUID, "agentUUID");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        SpannableStringBuilder out = new SpannableStringBuilder();
        boolean hasLinks = false;
        int cursor = 0;
        int i = 0;
        for (MatchResult match : SequencesKt.asIterable(CANDIDATE_PATTERN.findAll(text, 0))) {
            String url = match.getValue();
            while (true) {
                if ((url.length() > 0 ? 1 : i) == 0 || KtTextDefaults.indexOf$default((CharSequence) TRAILING_PUNCT, url.charAt(url.length() - 1), 0, false, 6, (Object) null) < 0) {
                    break;
                }
                String strSubstring = url.substring(i, url.length() - 1);
                Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                url = strSubstring;
            }
            if ((url.length() != 0 ? i : 1) == 0) {
                Parsed parsed = classify(url);
                int matchStart = match.getRange().getFirst();
                int matchEnd = matchStart + url.length();
                // BUILD 9.21: bracket form [secondlife:///app/agent/<uuid>/about Name]
                // carries its own label; consume it instead of leaving
                // " Name]" as plain text after a raw-looking link.
                String bracketLabel = null;
                if (matchStart > cursor
                        && text.charAt(matchStart - 1) == '['
                        && matchEnd < text.length() && text.charAt(matchEnd) == ' ') {
                    int close = text.indexOf(']', matchEnd + 1);
                    if (close > matchEnd + 1) {
                        bracketLabel = text.substring(matchEnd + 1, close);
                        matchStart--;
                        matchEnd = close + 1;
                    }
                }
                String strSubstring2 = text.substring(cursor, matchStart);
                Intrinsics.checkNotNullExpressionValue(strSubstring2, "substring(...)");
                out.append((CharSequence) strSubstring2);
                if (parsed.getKind() == Kind.SKIP) {
                    // BUILD 9.104: unhandled app SLURL types
                    // (object/inventory/experience/...) in bracket
                    // form carry their own label; show it instead
                    // of the raw URL. Bare unknown URLs stay raw.
                    out.append((CharSequence) (bracketLabel != null ? bracketLabel : url));
                } else {
                    String label = bracketLabel != null ? bracketLabel : parsed.getLabel();
                    if (label == null) {
                        // BUILD 9.21: agent links (about/mention/inspect/im)
                        // classify with a null label, which used to fall
                        // back to the raw URL -- object greeters showed
                        // "secondlife:///app/agent/<uuid>/about: Hello X".
                        // Firestorm renders the resolved avatar name as
                        // the clickable text; do the same.
                        if ((parsed.getKind() == Kind.PROFILE || parsed.getKind() == Kind.OPEN_IM)
                                && parsed.getUuid() != null) {
                            label = resolveAgentLabel(parsed.getUuid(), userManager);
                        } else if (parsed.getKind() == Kind.GROUP_PROFILE) {
                            // BUILD 9.104: never the raw URL.
                            label = "Group profile";
                        } else if (parsed.getKind() == Kind.PARCEL_INFO) {
                            label = "Parcel info";
                        } else if (parsed.getKind() == Kind.CHAT_SEND) {
                            label = parsed.getChatText() != null ? parsed.getChatText() : url;
                        } else {
                            label = url;
                        }
                    }
                    int start = out.length();
                    out.append((CharSequence) label);
                    out.setSpan(new SLURLSpan(url, parsed, agentUUID, userManager), start, out.length(), 33);
                    hasLinks = true;
                }
                cursor = matchEnd;
                i = 0;
            }
        }
        String strSubstring3 = text.substring(cursor);
        Intrinsics.checkNotNullExpressionValue(strSubstring3, "substring(...)");
        out.append((CharSequence) strSubstring3);
        return new BodyResult(out, hasLinks);
    }

    // BUILD 9.21: display name (or legacy username when that option
    // is on) from the name cache; on a miss, subscribe once to
    // trigger the name fetch and show a placeholder -- the next
    // bind of the message then renders the resolved name. Never
    // the raw secondlife:///app/agent/... URL.
    private final String resolveAgentLabel(UUID uuid, UserManager userManager) {
        try {
            UserName cached = userManager.getDaoSession().getUserNameDao().load(uuid);
            if (cached != null) {
                boolean legacy = GlobalOptions.INSTANCE.getInstance().getLegacyUserNames();
                String first = legacy ? cached.getUserName() : cached.getDisplayName();
                String second = legacy ? cached.getDisplayName() : cached.getUserName();
                if (first != null && first.length() > 0) {
                    return first;
                }
                if (second != null && second.length() > 0) {
                    return second;
                }
            }
            final Subscription[] holder = new Subscription[1];
            holder[0] = userManager.getUserNames().subscribe(uuid, new Subscription.OnData() {
                @Override
                public void onData(Object obj) {
                    if (holder[0] != null) {
                        holder[0].unsubscribe();
                    }
                }
            });
        } catch (Exception e) {
        }
        return "Resident";
    }

    private final UUID parseUUID(String text) {
        if (text == null) {
            return null;
        }
        try {
            return UUID.fromString(text);
        } catch (Exception e) {
            return null;
        }
    }

    private final String placeLabel(String region, List<String> coords) {
        if (coords.isEmpty()) {
            return region;
        }
        return region + " (" + KtCollectionsDefaults.joinToString$default(coords, ",", null, null, 0, null, null, 62, null) + ')';
    }

    private final List<String> numericCoords(List<String> segments, int from) {
        ArrayList coords = new ArrayList();
        for (int i = from; i < segments.size() && coords.size() < 3; i++) {
            String seg = segments.get(i);
            boolean z = false;
            if (seg.length() == 0) {
                break;
            }
            String $this$all$iv = seg;
            int i2 = 0;
            while (true) {
                if (i2 < $this$all$iv.length()) {
                    char element$iv = $this$all$iv.charAt(i2);
                    char it = (Character.isDigit(element$iv) || element$iv == '-') ? (char) 1 : (char) 0;
                    if (it == 0) {
                        break;
                    }
                    i2++;
                } else {
                    z = true;
                    break;
                }
            }
            if (!z) {
                break;
            }
            coords.add(seg);
        }
        return coords;
    }

    private final Parsed classify(String rawUrl) {
        try {
            Uri uri = Uri.parse(rawUrl);
            String scheme = uri.getScheme();
            if (scheme != null) {
                String scheme2 = scheme.toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(scheme2, "toLowerCase(...)");
                if (scheme2 != null) {
                    if (Intrinsics.areEqual(scheme2, "http") || Intrinsics.areEqual(scheme2, "https")) {
                        List<String> pathSegments = uri.getPathSegments();
                        if (pathSegments == null) {
                            return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
                        }
                        if (pathSegments.size() < 2 || !StringsKt.equals(pathSegments.get(0), "secondlife", true)) {
                            return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
                        }
                        String region = pathSegments.get(1);
                        Intrinsics.checkNotNull(region);
                        if (region.length() == 0) {
                            return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
                        }
                        return new Parsed(Kind.TELEPORT, placeLabel(region, numericCoords(pathSegments, 2)), null, 0, null, 28, null);
                    }
                    if (!Intrinsics.areEqual(scheme2, "secondlife")) {
                        return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
                    }
                    List<String> pathSegments2 = uri.getPathSegments();
                    if (pathSegments2 == null) {
                        pathSegments2 = CollectionsKt.emptyList();
                    }
                    String host = uri.getHost();
                    if (host == null) {
                        host = "";
                    }
                    if (!pathSegments2.isEmpty() && StringsKt.equals(pathSegments2.get(0), "app", true)) {
                        return classifyApp(pathSegments2.subList(1, pathSegments2.size()));
                    }
                    if (StringsKt.equals(host, "app", true)) {
                        return classifyApp(pathSegments2);
                    }
                    if (!pathSegments2.isEmpty() && StringsKt.equals(pathSegments2.get(0), "secondlife", true)) {
                        if (pathSegments2.size() >= 2) {
                            String str = pathSegments2.get(1);
                            Intrinsics.checkNotNullExpressionValue(str, "get(...)");
                            if (!(str.length() == 0)) {
                                Kind kind = Kind.TELEPORT;
                                String str2 = pathSegments2.get(1);
                                Intrinsics.checkNotNullExpressionValue(str2, "get(...)");
                                return new Parsed(kind, placeLabel(str2, numericCoords(pathSegments2, 2)), null, 0, null, 28, null);
                            }
                        }
                        return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
                    }
                    if (host.length() == 0) {
                        return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
                    }
                    return new Parsed(Kind.TELEPORT, placeLabel(host, numericCoords(pathSegments2, 0)), null, 0, null, 28, null);
                }
            }
            return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
        } catch (Exception e) {
            return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:29:0x00a8  */
    /* JADX WARN: Code duplicated, block: B:94:0x0226  */
    /* JADX WARN: Code restructure failed: missing block: B:115:?, code lost:
    
        return new com.lumiyaviewer.lumiya.ui.chat.SLURLLinkifier.Parsed(com.lumiyaviewer.lumiya.ui.chat.SLURLLinkifier.Kind.PROFILE, null, r11, 0, null, 24, null);
     */
    /* JADX WARN: Code restructure failed: missing block: B:34:0x00b7, code lost:
    
        if (r2.equals("inspect") == false) goto L47;
     */
    /* JADX WARN: Code restructure failed: missing block: B:37:0x00c0, code lost:
    
        if (r2.equals("mention") != false) goto L42;
     */
    /* JADX WARN: Code restructure failed: missing block: B:40:0x00c7, code lost:
    
        if (r2.equals("about") == false) goto L47;
     */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final Parsed classifyApp(List<String> path) {
        String lowerCase;
        Integer intOrNull;
        String lowerCase2;
        if (path.isEmpty()) {
            return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
        }
        String lowerCase3 = path.get(0).toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase3, "toLowerCase(...)");
        switch (lowerCase3.hashCode()) {
            case -1360201941:
                if (lowerCase3.equals("teleport")) {
                    String region = (String) CollectionsKt.getOrNull(path, 1);
                    String str = region;
                    return str == null || str.length() == 0 ? new Parsed(Kind.SKIP, null, null, 0, null, 28, null) : new Parsed(Kind.TELEPORT, "Teleport to " + placeLabel(region, numericCoords(path, 2)), null, 0, null, 28, null);
                }
                break;
            case -995426295:
                if (lowerCase3.equals("parcel")) {
                    UUID uuid = parseUUID((String) CollectionsKt.getOrNull(path, 1));
                    if (uuid == null) {
                        return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
                    }
                    String str2 = (String) CollectionsKt.getOrNull(path, 2);
                    if (str2 != null) {
                        lowerCase = str2.toLowerCase(Locale.ROOT);
                        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                        if (lowerCase == null) {
                            lowerCase = "about";
                        }
                    } else {
                        lowerCase = "about";
                    }
                    return Intrinsics.areEqual(lowerCase, "about") ? new Parsed(Kind.PARCEL_INFO, null, uuid, 0, null, 24, null) : new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
                }
                break;
            case -934795532:
                if (lowerCase3.equals("region")) {
                    String region2 = (String) CollectionsKt.getOrNull(path, 1);
                    String str3 = region2;
                    return str3 == null || str3.length() == 0 ? new Parsed(Kind.SKIP, null, null, 0, null, 28, null) : new Parsed(Kind.TELEPORT, placeLabel(region2, numericCoords(path, 2)), null, 0, null, 28, null);
                }
                break;
            case 3052376:
                if (lowerCase3.equals("chat")) {
                    String str4 = (String) CollectionsKt.getOrNull(path, 1);
                    if (str4 == null || (intOrNull = StringsKt.toIntOrNull(str4)) == null) {
                        return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
                    }
                    int channel = intOrNull.intValue();
                    if (path.size() < 3) {
                        return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
                    }
                    String text = KtCollectionsDefaults.joinToString$default(path.subList(2, path.size()), "/", null, null, 0, null, null, 62, null);
                    return text.length() == 0 ? new Parsed(Kind.SKIP, null, null, 0, null, 28, null) : new Parsed(Kind.CHAT_SEND, null, null, channel, text, 4, null);
                }
                break;
            case 92750597:
                if (lowerCase3.equals("agent")) {
                    UUID uuid2 = parseUUID((String) CollectionsKt.getOrNull(path, 1));
                    if (uuid2 == null) {
                        return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
                    }
                    String str5 = (String) CollectionsKt.getOrNull(path, 2);
                    if (str5 != null) {
                        lowerCase2 = str5.toLowerCase(Locale.ROOT);
                        Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
                        if (lowerCase2 == null) {
                            lowerCase2 = "about";
                        }
                    } else {
                        lowerCase2 = "about";
                    }
                    // BUILD 52: the about/mention/inspect cases below
                    // are restored per the stock smali (classifyApp
                    // :sswitch_4/:sswitch_3/:sswitch_2 all land on
                    // :cond_8, Parsed(Kind.PROFILE, uuid)). The
                    // decompiler dropped those returns, leaving bare
                    // breaks that fell through to SKIP, so agent
                    // SLURLs rendered as plain raw text
                    // (slurl-rig-hunt.md). No more, no less than the
                    // smali: equals match -> PROFILE, else SKIP.
                    switch (lowerCase2.hashCode()) {
                        case 3364:
                            if (lowerCase2.equals("im")) {
                                return new Parsed(Kind.OPEN_IM, null, uuid2, 0, null, 24, null);
                            }
                            return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
                        case 92611469:
                            if (lowerCase2.equals("about")) {
                                return new Parsed(Kind.PROFILE, null, uuid2, 0, null, 24, null);
                            }
                            return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
                        case 950345194:
                            if (lowerCase2.equals("mention")) {
                                return new Parsed(Kind.PROFILE, null, uuid2, 0, null, 24, null);
                            }
                            return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
                        case 1957454356:
                            if (lowerCase2.equals("inspect")) {
                                return new Parsed(Kind.PROFILE, null, uuid2, 0, null, 24, null);
                            }
                            return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
                        default:
                            return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
                    }
                }
                break;
            case 98629247:
                if (lowerCase3.equals("group")) {
                    UUID uuid3 = parseUUID((String) CollectionsKt.getOrNull(path, 1));
                    return uuid3 == null ? new Parsed(Kind.SKIP, null, null, 0, null, 28, null) : new Parsed(Kind.GROUP_PROFILE, null, uuid3, 0, null, 24, null);
                }
                break;
        }
        return new Parsed(Kind.SKIP, null, null, 0, null, 28, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Activity findActivity(Context context) {
        for (Context ctx = context; ctx instanceof ContextWrapper; ctx = ((ContextWrapper) ctx).getBaseContext()) {
            if (ctx instanceof Activity) {
                return (Activity) ctx;
            }
        }
        return null;
    }

    /* JADX INFO: compiled from: SLURLLinkifier.kt */
    @Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0002\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eH\u0016R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/SLURLLinkifier$SLURLSpan;", "Landroid/text/style/ClickableSpan;", "url", "", "parsed", "Lcom/lumiyaviewer/lumiya/ui/chat/SLURLLinkifier$Parsed;", "agentUUID", "Ljava/util/UUID;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "(Ljava/lang/String;Lcom/lumiyaviewer/lumiya/ui/chat/SLURLLinkifier$Parsed;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "onClick", "", "widget", "Landroid/view/View;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class SLURLSpan extends ClickableSpan {
        private final UUID agentUUID;
        private final Parsed parsed;
        private final String url;
        private final UserManager userManager;

        /* JADX INFO: compiled from: SLURLLinkifier.kt */
        @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
        public /* synthetic */ class WhenMappings {
            public static final /* synthetic */ int[] $EnumSwitchMapping$0;

            static {
                int[] iArr = new int[Kind.values().length];
                try {
                    iArr[Kind.PROFILE.ordinal()] = 1;
                } catch (NoSuchFieldError e) {
                }
                try {
                    iArr[Kind.GROUP_PROFILE.ordinal()] = 2;
                } catch (NoSuchFieldError e2) {
                }
                try {
                    iArr[Kind.PARCEL_INFO.ordinal()] = 3;
                } catch (NoSuchFieldError e3) {
                }
                try {
                    iArr[Kind.TELEPORT.ordinal()] = 4;
                } catch (NoSuchFieldError e4) {
                }
                try {
                    iArr[Kind.CHAT_SEND.ordinal()] = 5;
                } catch (NoSuchFieldError e5) {
                }
                try {
                    iArr[Kind.OPEN_IM.ordinal()] = 6;
                } catch (NoSuchFieldError e6) {
                }
                try {
                    iArr[Kind.SKIP.ordinal()] = 7;
                } catch (NoSuchFieldError e7) {
                }
                $EnumSwitchMapping$0 = iArr;
            }
        }

        public SLURLSpan(String url, Parsed parsed, UUID agentUUID, UserManager userManager) {
            Intrinsics.checkNotNullParameter(url, "url");
            Intrinsics.checkNotNullParameter(parsed, "parsed");
            Intrinsics.checkNotNullParameter(agentUUID, "agentUUID");
            Intrinsics.checkNotNullParameter(userManager, "userManager");
            this.url = url;
            this.parsed = parsed;
            this.agentUUID = agentUUID;
            this.userManager = userManager;
        }

        @Override // android.text.style.ClickableSpan
        public void onClick(View widget) {
            Intrinsics.checkNotNullParameter(widget, "widget");
            try {
                switch (WhenMappings.$EnumSwitchMapping$0[this.parsed.getKind().ordinal()]) {
                    case 1:
                    case 2:
                    case 3:
                    case 6:
                        UUID uuid = this.parsed.getUuid();
                        if (uuid != null) {
                            SLURLLinkifier sLURLLinkifier = SLURLLinkifier.INSTANCE;
                            Context context = widget.getContext();
                            Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
                            Activity activity = sLURLLinkifier.findActivity(context);
                            if (activity != null) {
                                switch (WhenMappings.$EnumSwitchMapping$0[this.parsed.getKind().ordinal()]) {
                                    case 1:
                                        DetailsActivity.INSTANCE.showEmbeddedDetails(activity, UserProfileFragment.class, UserProfileFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getUserChatterID(this.agentUUID, uuid)));
                                        break;
                                    case 2:
                                        DetailsActivity.INSTANCE.showEmbeddedDetails(activity, GroupProfileFragment.class, ChatterReloadableFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getGroupChatterID(this.agentUUID, uuid)));
                                        break;
                                    case 3:
                                        DetailsActivity.INSTANCE.showEmbeddedDetails(activity, ParcelInfoFragment.class, ParcelInfoFragment.INSTANCE.makeSelection(this.agentUUID, uuid));
                                        break;
                                    default:
                                        DetailsActivity.INSTANCE.showEmbeddedDetails(activity, ChatFragment.class, ChatFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getUserChatterID(this.agentUUID, uuid)));
                                        break;
                                }
                            } else {
                                return;
                            }
                        } else {
                            return;
                        }
                        break;
                    case 4:
                        Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(this.url));
                        intent.setClass(widget.getContext(), TeleportSLURLActivity.class);
                        widget.getContext().startActivity(intent);
                        break;
                    case 5:
                        SLAgentCircuit circuit = this.userManager.getActiveAgentCircuit();
                        if (circuit != null) {
                            circuit.SendLocalChatMessage('/' + this.parsed.getChannel() + ' ' + this.parsed.getChatText(), false);
                        }
                        break;
                }
            } catch (Exception e) {
            }
        }
    }
}
