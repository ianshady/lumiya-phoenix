package com.lumiyaviewer.lumiya.ui.common;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.res.TypedArray;
import android.preference.PreferenceManager;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.windlight
        .EnvironmentManager;
import com.lumiyaviewer.lumiya.slproto.windlight
        .WindlightPreset;

/* BUILD 9.65: Windlight secondary menu, opened from
 * the main (drawer) menu. Choices persist as
 * environment_mode and apply live in the renderer:
 * region EEP environment, the shared legacy day
 * cycle, or a fixed preset time of day. */
public final class WindlightDialog {
    public static final String[] LABELS = {
            "Parcel/Region environment (EEP)",
            "Shared day cycle",
            "Sunrise (6 AM)",
            "Morning (9 AM)",
            "Noon (12 PM)",
            "Afternoon (3 PM)",
            "Sunset (6 PM)",
            "Evening (9 PM)",
            "Midnight (12 AM)",
            "Night (3 AM)",
            /* BUILD 9.66: Firestorm sky presets,
             * bundled under assets/windlight/presets/. */
            "[AnaLu] neutral",
            "[AnaLu] AvatarOpt (Caliah)",
            "[AnaLu] AvatarOpt (Caliah) whiter",
            "[AnaLu] studio1",
            "[AnaLu] Studio Light (Gillian)",
            "[AnaLu] outdoor city",
            "[AnaLu] outdoor night",
            "[AnaLu] shadows",
            "[EUPHORIA] sunset 1",
            "[EUPHORIA] Plum sunset",
            "(SS) Atmospheric midday",
            "[TOR] MIDDAY - My noon",
            "Nam's Optimal Skin 1",
            "Nam's Optimal Skin 2",
            "Nam's Optimal Skin and Prim",
            "StrawberrySingh.com - Headshots",
            /* BUILD 9.67: 48 more Firestorm sky
             * presets (64 bundled in total). */
            "[AnaLu] studio2",
            "[AnaLu] studio3",
            "[AnaLu] studio5",
            "[AnaLu] default1",
            "[AnaLu] outdoor city weirdlights",
            "StrawberrySingh.com - Closeups",
            "Annan Adored Optimal Skin (no shadows)",
            "CalWL",
            "AvatarOpt",
            "Studio Light",
            "Blue Midday",
            "Coastal Afternoon",
            "Fine Day",
            "Fluffy Big Clouds",
            "Midday 2",
            "[TOR] MIDDAY - Maldives",
            "[TOR] MIDDAY - Cheery cyan",
            "(SS) Atmospheric 12:00 cloudy",
            "Nacon's Natural Noon",
            "Raymond's Day",
            "Coastal Sunset",
            "Desert Sunset",
            "Magic Hour",
            "[EUPHORIA] sunset 2",
            "[TOR] SUNSET - Bangko 1",
            "[TOR] SUNRISE - Fine Scottish day",
            "Sunrise",
            "Sunset",
            "Sunset Pink (Paulina)",
            "Nacon's Natural Sunset: A",
            "[TOR] NIGHT - Brighter",
            "[TOR] NIGHT - Moony",
            "[TOR] NIGHT - Nocturne",
            "Midnight",
            "Night",
            "[NB] Aftermath 0000",
            "Silent Hill",
            "Jean's Gothic Moon 01",
            "Foggy",
            "[TOR] FOGGY - Golden glow",
            "Alchemy Immortalis - Foggy Morning",
            "Ambient Grey",
            "[EUPHORIA] monochrome",
            "[EUPHORIA] natural high",
            "[CB] Rouge 1",
            "Purple",
            "Synthwave",
            "Anime - 12PM"};
    public static final String[] VALUES = {
            "region", "shared", "0.25", "0.375", "0.5",
            "0.625", "0.75", "0.875", "0.0", "0.125",
            "preset:analu-neutral",
            "preset:analu-caliah",
            "preset:analu-caliah-whiter",
            "preset:analu-studio1",
            "preset:analu-studio-gillian",
            "preset:analu-outdoor-city",
            "preset:analu-outdoor-night",
            "preset:analu-shadows",
            "preset:euphoria-sunset1",
            "preset:euphoria-plum-sunset",
            "preset:ss-midday",
            "preset:tor-my-noon",
            "preset:nams-optimal-skin1",
            "preset:nams-optimal-skin2",
            "preset:nams-optimal-skin-prim",
            "preset:strawberrysingh-headshots",
            "preset:analu-studio2",
            "preset:analu-studio3",
            "preset:analu-studio5",
            "preset:analu-default1",
            "preset:analu-outdoor-city-weirdlights",
            "preset:strawberrysingh-closeups",
            "preset:annan-adored-optimal-skin",
            "preset:calwl",
            "preset:avataropt",
            "preset:studio-light",
            "preset:blue-midday",
            "preset:coastal-afternoon",
            "preset:fine-day",
            "preset:fluffy-big-clouds",
            "preset:midday-2",
            "preset:tor-midday-maldives",
            "preset:tor-midday-cheery-cyan",
            "preset:ss-atmospheric-1200-cloudy",
            "preset:nacons-natural-noon",
            "preset:raymonds-day",
            "preset:coastal-sunset",
            "preset:desert-sunset",
            "preset:magic-hour",
            "preset:euphoria-sunset2",
            "preset:tor-sunset-bangko1",
            "preset:tor-sunrise-fine-scottish-day",
            "preset:sunrise",
            "preset:sunset",
            "preset:sunset-pink-paulina",
            "preset:nacons-natural-sunset-a",
            "preset:tor-night-brighter",
            "preset:tor-night-moony",
            "preset:tor-night-nocturne",
            "preset:midnight",
            "preset:night",
            "preset:nb-aftermath-0000",
            "preset:silent-hill",
            "preset:jeans-gothic-moon-01",
            "preset:foggy",
            "preset:tor-foggy-golden-glow",
            "preset:alchemy-foggy-morning",
            "preset:ambient-grey",
            "preset:euphoria-monochrome",
            "preset:euphoria-natural-high",
            "preset:cb-rouge-1",
            "preset:purple",
            "preset:synthwave",
            "preset:anime-12pm"};

    private WindlightDialog() {
    }

    public static int checkedIndex(String mode) {
        for (int i = 0; i < VALUES.length; i++) {
            if (VALUES[i].equals(mode)) {
                return i;
            }
        }
        return 0;
    }

    /* BUILD 9.67: compact menu at the app's UI text
     * size. The stock AlertDialog single-choice list
     * uses the platform list-item appearance (larger
     * text, 48dp rows, near-full-width window), which
     * read bigger than the rest of the UI. Rows now
     * use 14sp -- the app's body text size (settings
     * summaries, Preference_TextAppearanceMaterialBody2)
     * -- on 40dp rows in a window capped at 320dp,
     * title 16sp. Colours and the radio indicator come
     * from the activity theme, so all seven GUI themes
     * carry. */
    public static final float ROW_TEXT_SP = 14.0f;
    public static final int ROW_MIN_HEIGHT_DP = 40;
    public static final float TITLE_TEXT_SP = 16.0f;
    public static final int MAX_WIDTH_DP = 320;

    private static int dp(Activity activity, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value,
                activity.getResources()
                        .getDisplayMetrics()));
    }

    private static ArrayAdapter<CharSequence> compactAdapter(
            final Activity activity) {
        return new ArrayAdapter<CharSequence>(
                activity, 0, LABELS) {
            @Override public View getView(int position,
                    View convertView, ViewGroup parent) {
                CheckedTextView row;
                if (convertView instanceof CheckedTextView) {
                    row = (CheckedTextView) convertView;
                } else {
                    row = new CheckedTextView(activity);
                    row.setTextSize(TypedValue
                            .COMPLEX_UNIT_SP, ROW_TEXT_SP);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setSingleLine(true);
                    row.setEllipsize(android.text.TextUtils
                            .TruncateAt.END);
                    row.setPadding(dp(activity, 16),
                            dp(activity, 6), dp(activity, 12),
                            dp(activity, 6));
                    TypedArray a = activity.getTheme()
                            .obtainStyledAttributes(
                            new int[] {
                                android.R.attr
                                    .listChoiceIndicatorSingle,
                                android.R.attr
                                    .textColorPrimary,
                                android.R.attr
                                    .selectableItemBackground});
                    row.setCheckMarkDrawable(
                            a.getDrawable(0));
                    row.setTextColor(a.getColorStateList(1));
                    row.setBackground(a.getDrawable(2));
                    a.recycle();
                    /* Last: setSingleLine resets min
                     * height to one line and
                     * setCheckMarkDrawable resets it to
                     * the checkmark's intrinsic height. */
                    row.setMinHeight(dp(activity,
                            ROW_MIN_HEIGHT_DP));
                }
                row.setText(getItem(position));
                return row;
            }
        };
    }

    private static void shrinkTitle(View view) {
        if (view instanceof TextView
                && !(view instanceof Button)
                && !(view instanceof CheckedTextView)
                && "Windlight".equals(
                        ((TextView) view).getText()
                                .toString())) {
            ((TextView) view).setTextSize(
                    TypedValue.COMPLEX_UNIT_SP,
                    TITLE_TEXT_SP);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount();
                    i++) {
                shrinkTitle(group.getChildAt(i));
            }
        }
    }

    public static void show(final Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        final SharedPreferences prefs = PreferenceManager
                .getDefaultSharedPreferences(activity);
        String current = prefs.getString(
                "environment_mode", "region");
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Windlight")
                .setSingleChoiceItems(
                        compactAdapter(activity),
                        checkedIndex(current),
                        new DialogInterface.OnClickListener() {
                    @Override public void onClick(
                            DialogInterface dialog, int which) {
                        String value = VALUES[which];
                        prefs.edit().putString(
                                "environment_mode", value)
                                .apply();
                        GlobalOptions.INSTANCE.getInstance()
                                .environmentMode = value;
                        /* BUILD 9.66: stay open while
                         * trying presets; the Close
                         * button exits. */
                        ((AlertDialog) dialog).getListView()
                                .setItemChecked(which, true);
                    }
                })
                .setNegativeButton("Close", null)
                .setNeutralButton("Environment\u2026",
                        new DialogInterface
                                .OnClickListener() {
                    @Override public void onClick(
                            DialogInterface dialog,
                            int which) {
                        showEnvironmentPanel(activity);
                    }
                })
                .create();
        dialog.show();
        /* BUILD 9.67: smaller window -- at most 320dp
         * wide and at most 88% of the screen. */
        Window window = dialog.getWindow();
        if (window != null) {
            int screen = activity.getResources()
                    .getDisplayMetrics().widthPixels;
            int width = Math.min(dp(activity, MAX_WIDTH_DP),
                    Math.round(screen * 0.88f));
            window.setLayout(width,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            shrinkTitle(window.getDecorView());
        }
        Button close = dialog.getButton(
                AlertDialog.BUTTON_NEGATIVE);
        if (close != null) {
            close.setTextSize(TypedValue.COMPLEX_UNIT_SP,
                    ROW_TEXT_SP);
            close.setMinHeight(dp(activity,
                    ROW_MIN_HEIGHT_DP));
        }
    }

    /* BUILD 9.69: EEP editing panel. Apply the
     * current look to parcel/region (clone of the
     * fetched raw day with sky keys replaced), reset
     * with confirmation, day length/offset, altitude
     * thresholds. Server enforces permissions; its
     * message is toasted verbatim. Full sky/water/
     * day-cycle keyframe editor and the inventory
     * settings picker are deferred (9.70+). */
    public static void showEnvironmentPanel(
            final Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        final EnvironmentManager mgr =
                EnvironmentManager.INSTANCE;
        EnvironmentManager.Day region = mgr.getRegionDay();
        EnvironmentManager.Day parcel = mgr.getParcelDay();
        final int parcelId = mgr.getCurrentParcelId();
        boolean estate = mgr.isEstateManager();
        boolean hasCap = mgr.getCapUrl() != null;
        boolean ownParcel = parcelId >= 0
                && mgr.getAgentId() != null
                && mgr.getAgentId().equals(
                        mgr.getParcelOwnerId())
                && !mgr.isParcelGroupOwned();
        boolean overrideBlocked = Boolean.FALSE.equals(
                mgr.getRegionAllowOverride());

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(activity, 16), dp(activity, 8),
                dp(activity, 16), dp(activity, 8));
        TextView info = new TextView(activity);
        info.setTextSize(TypedValue.COMPLEX_UNIT_SP,
                ROW_TEXT_SP);
        StringBuilder text = new StringBuilder();
        text.append("Parcel: ");
        text.append(parcelId >= 0
                ? (mgr.getParcelName().length() > 0
                        ? mgr.getParcelName()
                        : ("#" + parcelId))
                : "unknown");
        text.append(parcel != null
                ? " (override: " + dayLabel(parcel) + ")"
                : " (no override)");
        text.append("\nRegion: ");
        text.append(region != null ? dayLabel(region)
                : "not loaded");
        if (!hasCap) {
            text.append("\nNo environment capability"
                    + " (sign in, or this region does"
                    + " not support EEP editing).");
        }
        if (overrideBlocked) {
            text.append("\nThis region does not allow"
                    + " parcel environment overrides.");
        }
        info.setText(text.toString());
        layout.addView(info);

        EnvironmentManager.Day source = parcel != null
                ? parcel : region;
        final boolean canApply = hasCap && source != null
                && source.rawEnvironment != null;
        Button applyParcel = panelButton(activity,
                "Apply current Windlight to parcel");
        applyParcel.setEnabled(canApply && parcelId >= 0
                && !overrideBlocked);
        applyParcel.setOnClickListener(
                new View.OnClickListener() {
            @Override public void onClick(View v) {
                confirmApply(activity, parcelId,
                        ownParcel ? null
                                : "You may not own this"
                                        + " parcel; the"
                                        + " server may"
                                        + " refuse.");
            }
        });
        layout.addView(applyParcel);

        Button applyRegion = panelButton(activity,
                estate ? "Apply current Windlight to region"
                        : "Apply to region (estate"
                                + " managers only)");
        applyRegion.setEnabled(canApply && estate);
        applyRegion.setOnClickListener(
                new View.OnClickListener() {
            @Override public void onClick(View v) {
                confirmApply(activity, -1, null);
            }
        });
        layout.addView(applyRegion);

        Button resetParcel = panelButton(activity,
                "Reset parcel environment");
        resetParcel.setEnabled(hasCap && parcelId >= 0);
        resetParcel.setOnClickListener(
                new View.OnClickListener() {
            @Override public void onClick(View v) {
                confirmReset(activity, parcelId);
            }
        });
        layout.addView(resetParcel);

        Button resetRegion = panelButton(activity,
                estate ? "Reset region environment"
                        : "Reset region (estate"
                                + " managers only)");
        resetRegion.setEnabled(hasCap && estate);
        resetRegion.setOnClickListener(
                new View.OnClickListener() {
            @Override public void onClick(View v) {
                confirmReset(activity, -1);
            }
        });
        layout.addView(resetRegion);

        /* Day length / offset (whole-day timing PUT
         * to the parcel if present, else region). */
        final EnvironmentManager.Day timingDay =
                parcel != null ? parcel : region;
        final int timingTarget = parcel != null
                ? parcelId : -1;
        TextView timingLabel = new TextView(activity);
        timingLabel.setText("Day length (seconds) and"
                + " offset (seconds) for "
                + (timingTarget >= 0 ? "parcel" : "region")
                + ":");
        timingLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP,
                ROW_TEXT_SP);
        layout.addView(timingLabel);
        final EditText lengthEdit = new EditText(activity);
        lengthEdit.setInputType(2);
        lengthEdit.setText(timingDay != null
                && timingDay.dayLength > 0
                ? String.valueOf(timingDay.dayLength)
                : "14400");
        layout.addView(lengthEdit);
        final EditText offsetEdit = new EditText(activity);
        offsetEdit.setInputType(2 | 4096);
        offsetEdit.setText(timingDay != null
                ? String.valueOf(timingDay.dayOffset)
                : "0");
        layout.addView(offsetEdit);
        Button timingButton = panelButton(activity,
                "Apply day length / offset");
        timingButton.setEnabled(hasCap
                && (timingTarget < 0 ? estate
                        : parcelId >= 0));
        timingButton.setOnClickListener(
                new View.OnClickListener() {
            @Override public void onClick(View v) {
                int length = parseInt(
                        lengthEdit.getText().toString(),
                        -1);
                int offset = parseInt(
                        offsetEdit.getText().toString(),
                        -1);
                if (length <= 0) {
                    toast(activity, "Day length must be"
                            + " a positive number of"
                            + " seconds");
                    return;
                }
                performEdit(activity, timingTarget,
                        EnvironmentManager.buildTimingBody(
                                length,
                                Math.max(0, offset), null),
                        "Day timing updated");
            }
        });
        layout.addView(timingButton);

        /* Altitude thresholds (region, estate only). */
        TextView altLabel = new TextView(activity);
        altLabel.setText("Altitude track thresholds"
                + " (metres, region):");
        altLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP,
                ROW_TEXT_SP);
        layout.addView(altLabel);
        float[] alts = region != null
                ? region.trackAltitudes : null;
        final EditText[] altEdits = new EditText[3];
        for (int i = 0; i < 3; i++) {
            altEdits[i] = new EditText(activity);
            altEdits[i].setInputType(2);
            altEdits[i].setText(alts != null
                    ? String.valueOf(Math.round(alts[i]))
                    : String.valueOf((i + 1) * 1000));
            layout.addView(altEdits[i]);
        }
        Button altButton = panelButton(activity,
                estate ? "Apply altitude thresholds"
                        : "Altitude thresholds (estate"
                                + " managers only)");
        altButton.setEnabled(hasCap && estate);
        altButton.setOnClickListener(
                new View.OnClickListener() {
            @Override public void onClick(View v) {
                float[] values = new float[3];
                for (int i = 0; i < 3; i++) {
                    values[i] = parseInt(altEdits[i]
                            .getText().toString(), -1);
                    if (values[i] < 0) {
                        toast(activity, "Thresholds must"
                                + " be non-negative"
                                + " numbers");
                        return;
                    }
                }
                performEdit(activity, -1,
                        EnvironmentManager.buildTimingBody(
                                -1, -1, values),
                        "Altitude thresholds updated");
            }
        });
        layout.addView(altButton);
        Button altReset = panelButton(activity,
                "Reset thresholds to 1000/2000/3000");
        altReset.setEnabled(hasCap && estate);
        altReset.setOnClickListener(
                new View.OnClickListener() {
            @Override public void onClick(View v) {
                performEdit(activity, -1,
                        EnvironmentManager.buildTimingBody(
                                -1, -1,
                                new float[]{1000, 2000,
                                        3000}),
                        "Altitude thresholds reset");
            }
        });
        layout.addView(altReset);

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(layout);
        AlertDialog dialog = new AlertDialog.Builder(
                activity)
                .setTitle("Environment")
                .setView(scroll)
                .setNegativeButton("Close", null)
                .create();
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            int screen = activity.getResources()
                    .getDisplayMetrics().widthPixels;
            window.setLayout(Math.min(dp(activity, 360),
                    Math.round(screen * 0.92f)),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private static String dayLabel(
            EnvironmentManager.Day day) {
        String name = day.name != null
                && day.name.length() > 0 ? day.name
                : "unnamed";
        return name + ", day " + day.dayLength
                + "s offset " + day.dayOffset + "s"
                + (day.isDefault ? ", default" : "");
    }

    private static Button panelButton(Activity activity,
            String text) {
        Button button = new Button(activity);
        button.setText(text);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP,
                ROW_TEXT_SP);
        button.setMinHeight(dp(activity, ROW_MIN_HEIGHT_DP));
        button.setAllCaps(false);
        return button;
    }

    private static int parseInt(String text, int fallback) {
        try {
            return Integer.parseInt(text.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private static void toast(final Activity activity,
            final String message) {
        activity.runOnUiThread(new Runnable() {
            @Override public void run() {
                Toast.makeText(activity, message,
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private static void performEdit(
            final Activity activity, int parcelId,
            LLSDNode body, final String successMessage) {
        EnvironmentManager.INSTANCE.performEdit(parcelId,
                body,
                new EnvironmentManager.EditCallback() {
            @Override public void onResult(
                    EnvironmentManager.EditResult result) {
                toast(activity, result.success
                        ? successMessage
                        : "Environment edit refused: "
                                + result.message);
            }
        });
    }

    private static void confirmApply(
            final Activity activity,
            final int parcelId, String warning) {
        final EnvironmentManager mgr =
                EnvironmentManager.INSTANCE;
        EnvironmentManager.Day source =
                mgr.getParcelDay() != null
                        ? mgr.getParcelDay()
                        : mgr.getRegionDay();
        final WindlightPreset look = mgr.getCurrentLook();
        final LLSDNode body = source != null
                ? EnvironmentManager.buildApplyBody(source,
                        look, source.dayLength,
                        source.dayOffset)
                : null;
        if (body == null) {
            toast(activity, "No fetched environment to"
                    + " base the apply on yet; try again"
                    + " in a few seconds");
            return;
        }
        String target = parcelId >= 0
                ? "parcel "
                        + (mgr.getParcelName().length() > 0
                                ? mgr.getParcelName()
                                : "#" + parcelId)
                : "the whole region";
        String message = "Apply the current Windlight"
                + " look to " + target + "? Everyone"
                + " there will see it. Reset restores"
                + " the default.";
        if (warning != null) {
            message += "\n" + warning;
        }
        new AlertDialog.Builder(activity)
                .setTitle("Apply environment")
                .setMessage(message)
                .setPositiveButton("Apply",
                        new DialogInterface
                                .OnClickListener() {
                    @Override public void onClick(
                            DialogInterface dialog,
                            int which) {
                        performEdit(activity, parcelId,
                                body,
                                "Environment applied");
                    }
                })
                .setNegativeButton("Cancel", null)
                .create().show();
    }

    private static void confirmReset(
            final Activity activity,
            final int parcelId) {
        String target = parcelId >= 0 ? "this parcel"
                : "the whole region";
        new AlertDialog.Builder(activity)
                .setTitle("Reset environment")
                .setMessage("Reset " + target
                        + " environment to the default?")
                .setPositiveButton("Reset",
                        new DialogInterface
                                .OnClickListener() {
                    @Override public void onClick(
                            DialogInterface dialog,
                            int which) {
                        performEdit(activity, parcelId,
                                null,
                                "Environment reset");
                    }
                })
                .setNegativeButton("Cancel", null)
                .create().show();
    }
}
