package com.lumiyaviewer.lumiya.slproto.prims;

import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBoolean;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * BUILD 8.0-diag (web-media-parity-study.md, Phase 0): one
 * face's media entry, mirroring the reference's LLMediaEntry
 * (llprimitive.h / llmediaentry.cpp) field for field, with the
 * reference's own wire bounds applied at parse time
 * (checkLLSD: URLs at most 1024 chars, pixel dimensions at
 * most 2048, whitelist at most 64 entries).
 *
 * Instances arrive through the ObjectMedia capability (one
 * entry per prim face) and are held by SLObjectInfo; the
 * parcel-media path synthesises one from the parcel media
 * fields. The whitelist decision is the reference's
 * LLMediaEntry::checkCandidateUrl /
 * checkUrlAgainstWhitelist: an empty whitelist passes
 * everything; otherwise the candidate's scheme, authority and
 * path must each glob-match one filter entry (a filter with
 * no scheme is read under the default "http://" prefix).
 */
public final class SLMediaEntry {
    // LLMediaEntry::EControl: the on-face control set.
    public static final int CONTROLS_STANDARD = 0;
    public static final int CONTROLS_MINI = 1;

    // LSL PERMISSION_* bits, as carried in perms_interact /
    // perms_control.
    public static final int PERM_OWNER = 1;
    public static final int PERM_GROUP = 2;
    public static final int PERM_ANYONE = 4;

    public static final int MAX_URL_LENGTH = 1024;
    public static final int MAX_PIXELS = 2048;
    public static final int MAX_WHITELIST_ENTRIES = 64;

    private static final String DEFAULT_URL_PREFIX = "http://";

    public String homeURL = "";
    public String currentURL = "";
    public boolean altImageEnable = false;
    public int controls = CONTROLS_STANDARD;
    public boolean autoLoop = false;
    public boolean autoPlay = false;
    public boolean autoScale = true;
    public boolean autoZoom = false;
    public boolean firstClickInteract = false;
    public int widthPixels = 0;
    public int heightPixels = 0;
    public boolean whiteListEnable = false;
    public final ArrayList<String> whiteList = new ArrayList<>();
    public int permsInteract = PERM_OWNER | PERM_GROUP;
    public int permsControl = PERM_OWNER | PERM_GROUP;

    private static String clampURL(String url) {
        if (url == null) {
            return "";
        }
        return url.length() > MAX_URL_LENGTH ? url.substring(0, MAX_URL_LENGTH) : url;
    }

    private static int clampPixels(int value) {
        if (value < 0) {
            return 0;
        }
        return Math.min(value, MAX_PIXELS);
    }

    /** Parse one entry from its LLSD map (ObjectMedia response
     *  shape). Missing keys keep the reference defaults above;
     *  the reference overwrites the whole entry per response,
     *  so a fresh instance per parse is the correct shape. */
    public static SLMediaEntry fromLLSD(LLSDNode node) {
        SLMediaEntry entry = new SLMediaEntry();
        if (node == null) {
            return entry;
        }
        if (node.keyExists("home_url")) {
            entry.homeURL = clampURL(node.byKey("home_url").asString());
        }
        if (node.keyExists("current_url")) {
            entry.currentURL = clampURL(node.byKey("current_url").asString());
        }
        if (node.keyExists("alt_image_enable")) {
            entry.altImageEnable = node.byKey("alt_image_enable").asBoolean();
        }
        if (node.keyExists("controls")) {
            entry.controls = node.byKey("controls").asInt();
        }
        if (node.keyExists("auto_loop")) {
            entry.autoLoop = node.byKey("auto_loop").asBoolean();
        }
        if (node.keyExists("auto_play")) {
            entry.autoPlay = node.byKey("auto_play").asBoolean();
        }
        if (node.keyExists("auto_scale")) {
            entry.autoScale = node.byKey("auto_scale").asBoolean();
        }
        if (node.keyExists("auto_zoom")) {
            entry.autoZoom = node.byKey("auto_zoom").asBoolean();
        }
        if (node.keyExists("first_click_interact")) {
            entry.firstClickInteract = node.byKey("first_click_interact").asBoolean();
        }
        if (node.keyExists("width_pixels")) {
            entry.widthPixels = clampPixels(node.byKey("width_pixels").asInt());
        }
        if (node.keyExists("height_pixels")) {
            entry.heightPixels = clampPixels(node.byKey("height_pixels").asInt());
        }
        if (node.keyExists("whitelist_enable")) {
            entry.whiteListEnable = node.byKey("whitelist_enable").asBoolean();
        }
        if (node.keyExists("whitelist")) {
            LLSDNode list = node.byKey("whitelist");
            int count = Math.min(list.getCount(), MAX_WHITELIST_ENTRIES);
            for (int i = 0; i < count; i++) {
                String item = list.byIndex(i).asString();
                if (item != null && !item.isEmpty()) {
                    entry.whiteList.add(clampURL(item));
                }
            }
        }
        if (node.keyExists("perms_interact")) {
            entry.permsInteract = node.byKey("perms_interact").asInt();
        }
        if (node.keyExists("perms_control")) {
            entry.permsControl = node.byKey("perms_control").asInt();
        }
        return entry;
    }

    /** The entry back to LLSD (the ObjectMedia update /
     *  navigate payloads carry entries in this shape). */
    public LLSDNode toLLSD() {
        LLSDArray white = new LLSDArray();
        for (String item : this.whiteList) {
            white.add(new LLSDString(item));
        }
        return new LLSDMap(new LLSDMap.LLSDMapEntry[]{
                new LLSDMap.LLSDMapEntry("alt_image_enable", new LLSDBoolean(this.altImageEnable)),
                new LLSDMap.LLSDMapEntry("auto_loop", new LLSDBoolean(this.autoLoop)),
                new LLSDMap.LLSDMapEntry("auto_play", new LLSDBoolean(this.autoPlay)),
                new LLSDMap.LLSDMapEntry("auto_scale", new LLSDBoolean(this.autoScale)),
                new LLSDMap.LLSDMapEntry("auto_zoom", new LLSDBoolean(this.autoZoom)),
                new LLSDMap.LLSDMapEntry("controls", new LLSDInt(this.controls)),
                new LLSDMap.LLSDMapEntry("current_url", new LLSDString(this.currentURL)),
                new LLSDMap.LLSDMapEntry("first_click_interact", new LLSDBoolean(this.firstClickInteract)),
                new LLSDMap.LLSDMapEntry("height_pixels", new LLSDInt(this.heightPixels)),
                new LLSDMap.LLSDMapEntry("home_url", new LLSDString(this.homeURL)),
                new LLSDMap.LLSDMapEntry("perms_control", new LLSDInt(this.permsControl)),
                new LLSDMap.LLSDMapEntry("perms_interact", new LLSDInt(this.permsInteract)),
                new LLSDMap.LLSDMapEntry("whitelist", white),
                new LLSDMap.LLSDMapEntry("whitelist_enable", new LLSDBoolean(this.whiteListEnable)),
                new LLSDMap.LLSDMapEntry("width_pixels", new LLSDInt(this.widthPixels)),
        });
    }

    /** LLMediaEntry::checkCandidateUrl: no whitelist (or the
     *  whitelist switched off) passes everything. */
    public boolean checkCandidateUrl(String url) {
        if (!this.whiteListEnable || this.whiteList.isEmpty()) {
            return true;
        }
        return checkUrlAgainstWhitelist(url, this.whiteList);
    }

    /** LLMediaEntry::checkUrlAgainstWhitelist. The candidate
     *  is decomposed once; each filter entry is decomposed
     *  (scheme-less filters get the default prefix) and the
     *  scheme, authority and path must all glob-match,
     *  case-insensitively, for one entry to pass the URL. */
    public static boolean checkUrlAgainstWhitelist(String url, List<String> whitelist) {
        if (whitelist == null || whitelist.isEmpty()) {
            return true;
        }
        if (url == null || url.isEmpty()) {
            return false;
        }
        String[] candidate = splitUrl(url);
        if (candidate == null) {
            return false;
        }
        for (String rawFilter : whitelist) {
            if (rawFilter == null || rawFilter.isEmpty()) {
                continue;
            }
            // The reference matches the scheme against the
            // filter AS WRITTEN (a scheme-less filter has an
            // empty scheme pattern, which always passes), and
            // only then reads the filter under the default
            // prefix for authority and path.
            String rawScheme = rawFilter.contains("://")
                    ? rawFilter.substring(0, rawFilter.indexOf("://")) : "";
            String filter = rawFilter.contains("://")
                    ? rawFilter : DEFAULT_URL_PREFIX + rawFilter;
            String[] parts = splitUrl(filter);
            if (parts == null) {
                continue;
            }
            if (globMatch(rawScheme, candidate[0])
                    && globMatch(parts[1], candidate[1])
                    && globMatch(parts[2], candidate[2])) {
                return true;
            }
        }
        return false;
    }

    /** scheme / authority / path split, LLURI-shaped. The
     *  query and fragment are not part of the match (the
     *  reference matches on the escaped path only). */
    private static String[] splitUrl(String url) {
        int schemeEnd = url.indexOf("://");
        if (schemeEnd < 0) {
            return null;
        }
        String scheme = url.substring(0, schemeEnd);
        String rest = url.substring(schemeEnd + 3);
        int pathStart = rest.indexOf('/');
        String authority = pathStart < 0 ? rest : rest.substring(0, pathStart);
        String path = pathStart < 0 ? "" : rest.substring(pathStart);
        int cut = path.indexOf('?');
        if (cut >= 0) {
            path = path.substring(0, cut);
        }
        cut = path.indexOf('#');
        if (cut >= 0) {
            path = path.substring(0, cut);
        }
        return new String[]{scheme, authority, path};
    }

    /** Linden's pattern_match is a glob in which ONLY '*'
     *  is a wildcard (it spans any run of characters); every
     *  other character -- '?' included -- is literal, per the
     *  reference's regex escaping. The match is anchored and
     *  case-insensitive, and an empty pattern matches
     *  everything. */
    static boolean globMatch(String pattern, String value) {
        if (pattern == null || value == null) {
            return false;
        }
        if (pattern.isEmpty()) {
            return true;
        }
        StringBuilder regex = new StringBuilder();
        for (int i = 0; i < pattern.length(); i++) {
            char c = pattern.charAt(i);
            if (c == '*') {
                regex.append(".*");
            } else {
                regex.append(Pattern.quote(String.valueOf(c)));
            }
        }
        return Pattern.compile(regex.toString(),
                        Pattern.CASE_INSENSITIVE | Pattern.DOTALL)
                .matcher(value).matches();
    }

    @Override
    public String toString() {
        return "SLMediaEntry{url=" + this.currentURL
                + ", " + this.widthPixels + "x" + this.heightPixels
                + ", autoPlay=" + this.autoPlay
                + ", controls=" + this.controls
                + ", permsI=" + this.permsInteract
                + ", permsC=" + this.permsControl + "}";
    }
}
