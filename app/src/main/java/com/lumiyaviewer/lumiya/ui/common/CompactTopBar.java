package com.lumiyaviewer.lumiya.ui.common;

import android.app.Activity;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;

/* BUILD 9.41 (Nessa 2026-12-14): the 75% compact top bar was
 * built for the world view in 9.12, but it was supposed to be
 * 75% across the whole app -- inventory (and chat, settings,
 * ...) still showed the full-size bar. The WorldView code is
 * extracted here verbatim so ThemedActivity can apply the same
 * treatment to every activity's AppCompat action bar; WorldView
 * delegates, so its bar is unchanged. One addition: SearchView
 * subtrees are skipped in the child walk, so an expanded search
 * field in a menu bar keeps its own height and text size
 * instead of being crushed to icon metrics. */
public final class CompactTopBar {

    private CompactTopBar() {
    }

    public static int height(int actionBarSizePx) {
        return Math.max(1, Math.round(actionBarSizePx * 0.75f));
    }

    public static void apply(Activity activity, Toolbar toolbar) {
        if (activity == null || toolbar == null) {
            return;
        }
        TypedValue tv = new TypedValue();
        int actionBarSize = 0;
        if (activity.getTheme().resolveAttribute(
                androidx.appcompat.R.attr.actionBarSize, tv, true)) {
            actionBarSize = TypedValue.complexToDimensionPixelSize(
                    tv.data,
                    activity.getResources().getDisplayMetrics());
        }
        if (actionBarSize <= 0) {
            actionBarSize = (int) TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 56.0f,
                    activity.getResources().getDisplayMetrics());
        }
        int height = height(actionBarSize);
        ViewGroup.LayoutParams lp = toolbar.getLayoutParams();
        if (lp != null && lp.height != height) {
            lp.height = height;
            toolbar.setLayoutParams(lp);
        }
        toolbar.setMinimumHeight(height);
        toolbar.setPadding(0, 0, 0, 0);
        int inset = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 12.0f,
                activity.getResources().getDisplayMetrics());
        toolbar.setContentInsetsRelative(inset, inset);
        int touchWidth = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 48.0f,
                activity.getResources().getDisplayMetrics());
        // 24dp icons at 75% = 18dp of glyph inside the
        // 42dp (portrait) bar: pad to centre the glyph.
        int iconPadV = Math.max(0, (height
                - (int) TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_DIP, 18.0f,
                        activity.getResources()
                                .getDisplayMetrics())) / 2);
        int iconPadH = Math.max(0, (touchWidth
                - (int) TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_DIP, 18.0f,
                        activity.getResources()
                                .getDisplayMetrics())) / 2);
        int iconSize = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 18.0f,
                activity.getResources().getDisplayMetrics());
        compactChildren(toolbar, toolbar, height,
                touchWidth, iconPadH, iconPadV, iconSize);
    }

    private static void compactChildren(Toolbar toolbar, ViewGroup group,
            int height, int touchWidth, int iconPadH, int iconPadV,
            int iconSize) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof SearchView) {
                // Expanded search keeps its own metrics; the bar
                // height still applies around it.
                continue;
            }
            boolean menuItem = "ActionMenuView".equals(
                    group.getClass().getSimpleName());
            if (child instanceof TextView
                    && !(child instanceof Button) && !menuItem) {
                TextView text = (TextView) child;
                CharSequence subtitle = toolbar.getSubtitle();
                boolean isSubtitle = subtitle != null
                        && subtitle.equals(text.getText());
                text.setTextSize(TypedValue.COMPLEX_UNIT_SP,
                        isSubtitle ? 12.0f : 15.0f);
                text.setIncludeFontPadding(false);
            } else if (child instanceof ImageButton || menuItem) {
                if (child instanceof TextView) {
                    // ActionMenuItemView: the icon is a compound
                    // drawable, so padding alone would not shrink
                    // the glyph; bound it to the 75% icon size.
                    TextView item = (TextView) child;
                    android.graphics.drawable.Drawable[] icons =
                            item.getCompoundDrawables();
                    for (android.graphics.drawable.Drawable icon : icons) {
                        if (icon != null) {
                            icon.setBounds(0, 0, iconSize, iconSize);
                        }
                    }
                    item.setCompoundDrawables(icons[0], icons[1],
                            icons[2], icons[3]);
                    item.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
                }
                ViewGroup.LayoutParams lp = child.getLayoutParams();
                if (lp != null) {
                    lp.height = height;
                    if (lp.width > 0 && lp.width < touchWidth) {
                        lp.width = touchWidth;
                    }
                    child.setLayoutParams(lp);
                }
                child.setMinimumWidth(touchWidth);
                child.setMinimumHeight(height);
                child.setPadding(iconPadH, iconPadV,
                        iconPadH, iconPadV);
            } else if (child instanceof ViewGroup) {
                compactChildren(toolbar, (ViewGroup) child,
                        height, touchWidth, iconPadH, iconPadV, iconSize);
            }
        }
    }
}
