package com.lumiyaviewer.lumiya.ui.common;

import android.text.Editable;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextWatcher;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import com.lumiyaviewer.lumiya.phoenix.R;

/* BUILD 9.61: long profile text (About, First Life, notes,
 * pick description, group charter) is readable: collapsed to
 * a preview with a Read more button when it runs long, tap to
 * expand in place inside the scrolling profile, tap again to
 * collapse. Short text shows no button. Text stays selectable
 * so links/copy keep working.
 *
 * BUILD 9.62: expanded text still cut off on device (Read less
 * showing, text ending early over a blank gap). The 9.61
 * mechanism armed ellipsize=END with maxLines=8 and disarmed
 * it on expand, and every profile-data re-delivery reset the
 * expanded flag even when the text was identical. Now:
 * ellipsize is never armed, the collapsed preview is capped
 * by pixel height as well as line count, expanding re-sets
 * the same text to force a fresh (non-ellipsized) layout,
 * identical re-delivery keeps the reader's expanded state,
 * and trailing blank lines are trimmed so no blank gap sits
 * between the last line and the button. */
public final class ProfileTextExpander {
    public static final int COLLAPSED_LINES = 8;

    private ProfileTextExpander() {
    }

    public static void attach(final TextView text, final Button toggle) {
        if (text == null || toggle == null) {
            return;
        }
        text.setTextIsSelectable(true);
        text.setSingleLine(false);
        text.setHorizontallyScrolling(false);
        text.setEllipsize(null);
        text.setMaxLines(Integer.MAX_VALUE);
        text.setMaxHeight(Integer.MAX_VALUE);
        final boolean[] expanded = {false};
        final String[] lastContent = {null};
        final int[] lastWidth = {0};
        final Handler handler = new Handler(Looper.getMainLooper());
        toggle.setVisibility(View.GONE);
        toggle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                expanded[0] = !expanded[0];
                if (expanded[0]) {
                    /* Force a fresh layout of the full text; the
                     * watcher sees identical content and keeps
                     * the expanded state. */
                    text.setText(text.getText());
                }
                apply(text, toggle, expanded[0]);
            }
        });
        text.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                final String content = s == null ? "" : s.toString();
                if (content.equals(lastContent[0])) {
                    /* Identical re-delivery (profile refresh):
                     * keep expanded/collapsed as the reader
                     * left it. */
                    return;
                }
                lastContent[0] = content;
                expanded[0] = false;
                handler.post(new Runnable() {
                    @Override public void run() {
                        CharSequence current = text.getText();
                        if (current == null
                                || !content.equals(current.toString())) {
                            return;
                        }
                        int end = content.length();
                        while (end > 0) {
                            char ch = content.charAt(end - 1);
                            if (ch != '\n' && ch != '\r'
                                    && ch != ' ' && ch != '\t') {
                                break;
                            }
                            end--;
                        }
                        if (end > 0 && end < content.length()) {
                            lastContent[0] = content.substring(0, end);
                            text.setText(current.subSequence(0, end));
                        }
                        apply(text, toggle, expanded[0]);
                    }
                });
            }
        });
        text.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View view, int left, int top,
                    int right, int bottom, int oldLeft, int oldTop,
                    int oldRight, int oldBottom) {
                int width = right - left;
                if (width != lastWidth[0]) {
                    lastWidth[0] = width;
                    handler.post(new Runnable() {
                        @Override public void run() {
                            apply(text, toggle, expanded[0]);
                        }
                    });
                }
            }
        });
        handler.post(new Runnable() {
            @Override public void run() {
                apply(text, toggle, expanded[0]);
            }
        });
    }

    /* Wrapped layout from the paint, not the (possibly stale)
     * laid-out line count. Null when width is not known yet. */
    static StaticLayout staticLayout(TextView text) {
        CharSequence value = text.getText();
        int width = text.getWidth() - text.getPaddingLeft()
                - text.getPaddingRight();
        if (value == null || value.length() == 0 || width <= 0) {
            return null;
        }
        return new StaticLayout(value, text.getPaint(),
                width, Layout.Alignment.ALIGN_NORMAL,
                text.getLineSpacingMultiplier(),
                text.getLineSpacingExtra(), text.getIncludeFontPadding());
    }

    static int countLines(TextView text) {
        StaticLayout layout = staticLayout(text);
        return layout != null ? layout.getLineCount()
                : text.getLineCount();
    }

    static void apply(TextView text, Button toggle, boolean expanded) {
        StaticLayout layout = staticLayout(text);
        if (layout == null) {
            return;
        }
        boolean longText = layout.getLineCount() > COLLAPSED_LINES;
        text.setEllipsize(null);
        if (!longText) {
            text.setMaxLines(Integer.MAX_VALUE);
            text.setMaxHeight(Integer.MAX_VALUE);
            toggle.setVisibility(View.GONE);
        } else if (expanded) {
            text.setMaxLines(Integer.MAX_VALUE);
            text.setMaxHeight(Integer.MAX_VALUE);
            toggle.setText(R.string.profile_read_less);
            toggle.setVisibility(View.VISIBLE);
        } else {
            text.setMaxLines(COLLAPSED_LINES);
            text.setMaxHeight(text.getPaddingTop()
                    + layout.getLineBottom(COLLAPSED_LINES - 1)
                    + text.getPaddingBottom());
            toggle.setText(R.string.profile_read_more);
            toggle.setVisibility(View.VISIBLE);
        }
        text.requestLayout();
        text.invalidate();
    }
}
