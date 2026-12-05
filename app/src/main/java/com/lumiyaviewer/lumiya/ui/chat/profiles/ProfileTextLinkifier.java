package com.lumiyaviewer.lumiya.ui.chat.profiles;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.TextView;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.SLURLLinkifier;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Makes links clickable in profile text panes (profile about text, pick
 * descriptions, group charter, role descriptions, parcel descriptions, ...).
 *
 * Two passes, reusing the app's existing machinery:
 * 1. SLURLLinkifier.processBody - the same linkifier chat uses - handles
 *    secondlife:// URLs and http(s) SLURLs (maps.secondlife.com / slurl.com)
 *    with the app's in-world behaviour (teleport offers, profile/group/parcel
 *    opening, IM/chat links).
 * 2. A web pass over whatever the first pass left unspanned: remaining
 *    http/https URLs get a WebUrlSpan that opens them in the browser via
 *    Intent.ACTION_VIEW - the same way the app opens ordinary web links
 *    elsewhere (e.g. HelpActivity).
 *
 * Panes apply it at the text-setting layer via applyTo(...), which also sets
 * the same movement method chat uses (only when the text actually has links,
 * mirroring SLChatEvent), so scrolling and rendering are untouched for
 * link-free text.
 */
public final class ProfileTextLinkifier {

    private static final Pattern WEB_URL_PATTERN = Pattern.compile("https?://[^\\s<>\"']+", Pattern.CASE_INSENSITIVE);
    private static final String TRAILING_PUNCT = ".,;:!?)\"']";

    private ProfileTextLinkifier() {
    }

    public static final class Result {
        public final CharSequence text;
        public final boolean hasLinks;

        public Result(CharSequence text, boolean hasLinks) {
            this.text = text;
            this.hasLinks = hasLinks;
        }
    }

    /** A clickable span that opens an ordinary web URL in the browser. */
    public static final class WebUrlSpan extends ClickableSpan {
        private final String url;

        public WebUrlSpan(String url) {
            this.url = url;
        }

        public String getUrl() {
            return url;
        }

        @Override
        public void onClick(View widget) {
            Context context = widget.getContext();
            try {
                context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(this.url)));
            } catch (Exception e) {
                // No browser/activity available: leave the text as-is, like
                // SLURLLinkifier's own spans do on failure.
            }
        }
    }

    /**
     * Linkifies the given text: SLURLs via the app's SLURLLinkifier, then any
     * remaining bare http/https URLs as browser links. When agentUUID or
     * userManager is null the SLURL pass is skipped and only web URLs are
     * linkified.
     */
    public static Result linkify(CharSequence rawText, UUID agentUUID, UserManager userManager) {
        String text = rawText != null ? rawText.toString() : "";
        SpannableStringBuilder out;
        boolean hasLinks = false;
        if (agentUUID != null && userManager != null) {
            SLURLLinkifier.BodyResult bodyResult = SLURLLinkifier.INSTANCE.processBody(text, agentUUID, userManager);
            out = bodyResult.getBody();
            hasLinks = bodyResult.getHasLinks();
        } else {
            out = new SpannableStringBuilder(text);
        }
        if (linkifyWebUrls(out)) {
            hasLinks = true;
        }
        return new Result(out, hasLinks);
    }

    /**
     * Adds WebUrlSpans for http/https URLs in the text that are not already
     * covered by a ClickableSpan. Returns true if any span was added.
     * Visible for testing.
     */
    public static boolean linkifyWebUrls(SpannableStringBuilder text) {
        boolean added = false;
        Matcher matcher = WEB_URL_PATTERN.matcher(text);
        while (matcher.find()) {
            int start = matcher.start();
            int end = matcher.end();
            while (end > start && TRAILING_PUNCT.indexOf(text.charAt(end - 1)) >= 0) {
                end--;
            }
            if (end <= start) {
                continue;
            }
            if (text.getSpans(start, end, ClickableSpan.class).length > 0) {
                continue;
            }
            text.setSpan(new WebUrlSpan(text.subSequence(start, end).toString()), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            added = true;
        }
        return added;
    }

    /**
     * Sets linkified text on the view and installs the chat movement method
     * when the text contains links (and clears it when it does not), exactly
     * like SLChatEvent does for chat messages.
     */
    public static void applyTo(TextView view, CharSequence rawText, UUID agentUUID, UserManager userManager) {
        Result result = linkify(rawText, agentUUID, userManager);
        view.setText(result.text);
        view.setMovementMethod(result.hasLinks ? SLURLLinkifier.INSTANCE.getMovementMethod() : null);
    }
}
