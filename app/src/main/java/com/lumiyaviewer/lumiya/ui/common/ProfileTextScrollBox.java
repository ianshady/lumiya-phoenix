package com.lumiyaviewer.lumiya.ui.common;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;
import androidx.core.widget.NestedScrollView;

/* BUILD 9.63: long profile text (About, First Life, notes,
 * pick description, group charter) lives in a scrollable box
 * capped at MAX_VISIBLE_LINES, replacing the 9.61/9.62 Read
 * more/less expander. The box, the page scroller (also a
 * NestedScrollView since 9.63) and SwipeRefreshLayout form
 * one nested-scrolling chain: a drag inside the box scrolls
 * the box first and hands off to the page at the box edge.
 * Short text measures wrap_content -- no empty box.
 *
 * Identical re-delivery (profile refresh) keeps the reader's
 * scroll position; changed text resets to the top. Trailing
 * blank lines are trimmed span-preservingly so there is no
 * scrollable blank tail. Text stays selectable; link clicks
 * stay with ProfileTextLinkifier's movement method. */
public class ProfileTextScrollBox extends NestedScrollView {
    public static final int MAX_VISIBLE_LINES = 10;

    private TextView child;
    private String lastContent;
    private boolean trimming;

    public ProfileTextScrollBox(Context context) {
        super(context);
        init();
    }

    public ProfileTextScrollBox(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ProfileTextScrollBox(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init();
    }

    private void init() {
        setNestedScrollingEnabled(true);
        setVerticalScrollBarEnabled(true);
        setScrollbarFadingEnabled(false);
        setOverScrollMode(OVER_SCROLL_IF_CONTENT_SCROLLS);
        setVerticalFadingEdgeEnabled(true);
        setFadingEdgeLength((int) (24 * getResources().getDisplayMetrics().density));
        setFocusable(true);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        for (int i = 0; i < getChildCount(); i++) {
            View v = getChildAt(i);
            if (v instanceof TextView) {
                attach((TextView) v);
                break;
            }
        }
    }

    @Override
    public void addView(View childView, int index,
            android.view.ViewGroup.LayoutParams params) {
        super.addView(childView, index, params);
        if (childView instanceof TextView && child == null) {
            attach((TextView) childView);
        }
    }

    public TextView textView() {
        return child;
    }

    private void attach(final TextView text) {
        if (child == text) {
            return;
        }
        child = text;
        text.setTextIsSelectable(true);
        text.setSingleLine(false);
        text.setHorizontallyScrolling(false);
        text.setEllipsize(null);
        text.setMaxLines(Integer.MAX_VALUE);
        text.setMaxHeight(Integer.MAX_VALUE);
        int pad = (int) (8 * getResources().getDisplayMetrics().density);
        if (text.getPaddingRight() < pad) {
            text.setPadding(text.getPaddingLeft(), text.getPaddingTop(),
                    pad, text.getPaddingBottom());
        }
        CharSequence current = text.getText();
        lastContent = current == null ? "" : current.toString();
        text.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                if (trimming) {
                    return;
                }
                String content = s == null ? "" : s.toString();
                int end = content.length();
                while (end > 0) {
                    char ch = content.charAt(end - 1);
                    if (ch != '\n' && ch != '\r' && ch != ' ' && ch != '\t') {
                        break;
                    }
                    end--;
                }
                String trimmed = content.substring(0, end);
                if (trimmed.equals(lastContent)) {
                    /* Identical re-delivery (modulo the
                     * trailing blanks we trim): keep
                     * scrollY, just re-trim the display. */
                    if (end > 0 && end < content.length()) {
                        trimming = true;
                        try {
                            text.setText(s.subSequence(0, end));
                        } finally {
                            trimming = false;
                        }
                    }
                    return;
                }
                lastContent = trimmed;
                scrollTo(0, 0);
                if (end > 0 && end < content.length()) {
                    trimming = true;
                    try {
                        text.setText(s.subSequence(0, end));
                    } finally {
                        trimming = false;
                    }
                }
            }
        });
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int cap = Integer.MAX_VALUE;
        if (child != null && child.getLineHeight() > 0) {
            cap = MAX_VISIBLE_LINES * child.getLineHeight()
                    + getPaddingTop() + getPaddingBottom()
                    + child.getPaddingTop() + child.getPaddingBottom();
        }
        int mode = MeasureSpec.getMode(heightMeasureSpec);
        int size = MeasureSpec.getSize(heightMeasureSpec);
        int capped = mode == MeasureSpec.UNSPECIFIED ? cap
                : Math.min(size, cap);
        super.onMeasure(widthMeasureSpec,
                MeasureSpec.makeMeasureSpec(capped, MeasureSpec.AT_MOST));
    }
}
