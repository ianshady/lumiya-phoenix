package com.lumiyaviewer.lumiya.ui.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.FrameLayout;
import androidx.fragment.app.FragmentActivity;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.phoenix.R;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;

/* BUILD 9.67: Privacy proximity alarm seams -- list
 * add/remove/persist, once-per-arrival episode logic
 * with leave re-arm + cooldown, popup buttons, and the
 * Settings -> Privacy hierarchy screenshot. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w384dp-h800dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Build967PrivacyTest {

    private Context context;
    /* BUILD 9.76: privacy storage is per account. */
    private final UUID account = UUID.randomUUID();
    private final UUID alice = UUID.randomUUID();
    private final UUID bob = UUID.randomUUID();

    @Before public void setUp() throws Exception {
        context = RuntimeEnvironment.getApplication();
        PreferenceManager
                .getDefaultSharedPreferences(context)
                .edit().clear().commit();
        PrivacyAlarm.resetStateForTest();
        PrivacyAlarm.stopAlarmSound();
        java.lang.reflect.Field m = LumiyaApp.class
                .getDeclaredField("mContext");
        m.setAccessible(true);
        m.set(null, context);
    }

    @Test public void listAddRemovePersist() {
        assertTrue(PrivacyAlarm.loadList(context, account)
                .isEmpty());
        assertTrue(PrivacyAlarm.addToList(context, account,
                alice, "Alice Example"));
        assertFalse("duplicate rejected",
                PrivacyAlarm.addToList(context, account, alice,
                        "Alice Example"));
        assertTrue(PrivacyAlarm.addToList(context, account,
                bob, "Bob Example"));
        List<PrivacyAlarm.Entry> entries =
                PrivacyAlarm.loadList(context, account);
        assertEquals(2, entries.size());
        assertEquals(alice, entries.get(0).id);
        assertEquals("Alice Example",
                entries.get(0).name);
        /* Persisted form survives a reload. */
        assertEquals(2, PrivacyAlarm.loadList(context, account)
                .size());
        assertTrue(PrivacyAlarm.removeFromList(context,
                account, alice));
        assertFalse(PrivacyAlarm.removeFromList(context,
                account, alice));
        entries = PrivacyAlarm.loadList(context, account);
        assertEquals(1, entries.size());
        assertEquals(bob, entries.get(0).id);
    }

    @Test public void alarmOncePerArrivalEpisode() {
        List<PrivacyAlarm.Entry> entries = Arrays.asList(
                new PrivacyAlarm.Entry(alice,
                        "Alice Example"),
                new PrivacyAlarm.Entry(bob,
                        "Bob Example"));
        long t0 = 1000000L;
        /* Nobody in region: no alarm. */
        assertTrue(PrivacyAlarm.arrivals(entries,
                Collections.<UUID>emptySet(), t0)
                .isEmpty());
        /* Alice arrives: alarm once, naming her. */
        List<PrivacyAlarm.Entry> arrived =
                PrivacyAlarm.arrivals(entries,
                        new HashSet<UUID>(
                                Arrays.asList(alice)), t0);
        assertEquals(1, arrived.size());
        assertEquals("Alice Example", arrived.get(0).name);
        /* Still present on later updates: no repeat. */
        assertTrue(PrivacyAlarm.arrivals(entries,
                new HashSet<UUID>(Arrays.asList(alice)),
                t0 + 5000).isEmpty());
        assertTrue(PrivacyAlarm.arrivals(entries,
                new HashSet<UUID>(Arrays.asList(alice,
                        UUID.randomUUID())), t0 + 10000)
                .isEmpty());
        /* Bob arrives while Alice present: Bob only. */
        arrived = PrivacyAlarm.arrivals(entries,
                new HashSet<UUID>(Arrays.asList(alice,
                        bob)), t0 + 15000);
        assertEquals(1, arrived.size());
        assertEquals("Bob Example", arrived.get(0).name);
        /* Both leave, Alice re-enters inside cooldown:
         * no flap spam. */
        assertTrue(PrivacyAlarm.arrivals(entries,
                Collections.<UUID>emptySet(), t0 + 20000)
                .isEmpty());
        assertTrue(PrivacyAlarm.arrivals(entries,
                new HashSet<UUID>(Arrays.asList(alice)),
                t0 + 30000).isEmpty());
        /* She leaves and returns after the cooldown:
         * re-armed, alarms again. */
        assertTrue(PrivacyAlarm.arrivals(entries,
                Collections.<UUID>emptySet(), t0 + 40000)
                .isEmpty());
        arrived = PrivacyAlarm.arrivals(entries,
                new HashSet<UUID>(Arrays.asList(alice)),
                t0 + PrivacyAlarm.COOLDOWN_MS + 1000);
        assertEquals(1, arrived.size());
        assertEquals("Alice Example", arrived.get(0).name);
    }

    @Test public void popupButtonsWired() {
        Activity activity = Robolectric
                .buildActivity(Activity.class)
                .create().start().resume().get();
        activity.setTheme(
                R.style.Theme_Lumiya_Grey_NoActionBar);
        PrivacyAlarm.startAlarmSound(account);
        AlertDialog dialog = PrivacyAlarm.showPopup(
                activity, Arrays.asList("Alice Example"));
        assertTrue(dialog.isShowing());
        assertEquals("TP home", dialog.getButton(
                AlertDialog.BUTTON_POSITIVE).getText()
                .toString());
        assertEquals("Stop alarm", dialog.getButton(
                AlertDialog.BUTTON_NEUTRAL).getText()
                .toString());
        assertEquals("Sign out", dialog.getButton(
                AlertDialog.BUTTON_NEGATIVE).getText()
                .toString());
        assertEquals("Alice Example is in this "
                + "sim/region.", PrivacyAlarm
                .alarmMessage(Arrays.asList(
                        "Alice Example")));
        /* Stop alarm silences and dismisses, list and
         * session untouched. */
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
                .performClick();
        Shadows.shadowOf(
                android.os.Looper.getMainLooper()).idle();
        assertFalse(dialog.isShowing());
        assertFalse("sound stopped",
                PrivacyAlarm.isSoundingForTest());

        /* TP home and Sign out click paths run without
         * a session (no-op guards) and dismiss. */
        AlertDialog tp = PrivacyAlarm.showPopup(
                activity, Arrays.asList("Bob Example"));
        tp.getButton(AlertDialog.BUTTON_POSITIVE)
                .performClick();
        Shadows.shadowOf(
                android.os.Looper.getMainLooper()).idle();
        assertFalse(tp.isShowing());
        AlertDialog out = PrivacyAlarm.showPopup(
                activity, Arrays.asList("Bob Example"));
        out.getButton(AlertDialog.BUTTON_NEGATIVE)
                .performClick();
        Shadows.shadowOf(
                android.os.Looper.getMainLooper()).idle();
        assertFalse(out.isShowing());
    }

    @Test public void privacySettingsPageScreenshot()
            throws Exception {
        boolean found = false;
        for (SettingsPage page : SettingsPage.values()) {
            if (page == SettingsPage.PagePrivacy) {
                found = true;
                assertEquals(R.xml.preferences_privacy,
                        page.getPageResourceId());
                assertEquals("Privacy", context
                        .getString(page.getPageTitle()));
            }
        }
        assertTrue("Privacy category in Settings", found);

        PrivacyAlarm.addToList(context, account, alice,
                "Alice Example");
        org.robolectric.android.controller
                .ActivityController<FragmentActivity>
                controller = Robolectric
                .buildActivity(FragmentActivity.class);
        FragmentActivity activity = controller.get();
        activity.setTheme(
                R.style.Theme_Lumiya_Grey_NoActionBar);
        /* BUILD 9.76: signed in as account, so the
         * privacy page shows that account's list. */
        activity.getIntent().putExtra(
                "activeAgentUUID", account.toString());
        controller.create().start().resume();
        FrameLayout container = new FrameLayout(activity);
        container.setId(0x7f0f0001);
        activity.setContentView(container);
        SettingsFragment fragment = new SettingsFragment();
        Bundle args = SettingsFragment.INSTANCE
                .makeSelection(
                        R.xml.preferences_privacy);
        fragment.setArguments(args);
        activity.getSupportFragmentManager()
                .beginTransaction()
                .replace(container.getId(), fragment)
                .commitNow();
        Shadows.shadowOf(
                android.os.Looper.getMainLooper()).idle();
        assertNotNull("alarm toggle present",
                fragment.findPreference(
                        "privacy_alarm_enabled"));
        assertNotNull("sound toggle present",
                fragment.findPreference(
                        "privacy_alarm_sound"));
        assertNotNull("add present",
                fragment.findPreference(
                        "privacy_alarm_add"));
        assertNotNull("list present",
                fragment.findPreference(
                        "privacy_alarm_list_pref"));
        assertTrue("alarm toggle checked by default",
                ((androidx.preference.CheckBoxPreference)
                        fragment.findPreference(
                                "privacy_alarm_enabled"))
                        .isChecked());
        assertEquals("1 avatar listed; tap to remove",
                fragment.findPreference(
                        "privacy_alarm_list_pref")
                        .getSummary().toString());

        View view = fragment.getView();
        assertNotNull(view);
        float density = activity.getResources()
                .getDisplayMetrics().density;
        int w = Math.round(384 * density);
        int h = Math.round(800 * density);
        /* Rebind so checkbox states render, then
         * measure/layout twice for the RecyclerView. */
        if (fragment.getListView() != null
                && fragment.getListView().getAdapter()
                        != null) {
            fragment.getListView().getAdapter()
                    .notifyDataSetChanged();
        }
        Shadows.shadowOf(
                android.os.Looper.getMainLooper()).idle();
        for (int pass = 0; pass < 2; pass++) {
            view.measure(
                    View.MeasureSpec.makeMeasureSpec(
                            w, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(
                            h, View.MeasureSpec.EXACTLY));
            view.layout(0, 0, w, h);
            Shadows.shadowOf(android.os.Looper
                    .getMainLooper()).idle();
        }
        Bitmap shot = Bitmap.createBitmap(w, h,
                Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(shot);
        /* The fragment view is transparent over the
         * activity window background; paint that first
         * so theme text reads as on device. */
        android.content.res.TypedArray a = activity
                .getTheme().obtainStyledAttributes(
                        new int[] {android.R.attr
                                .windowBackground});
        android.graphics.drawable.Drawable bg =
                a.getDrawable(0);
        a.recycle();
        if (bg != null) {
            bg.setBounds(0, 0, w, h);
            bg.draw(canvas);
        }
        view.draw(canvas);
        File out = new File(System.getProperty("user.home")
                + "/workspace/build967-screenshots/"
                + "privacy-settings.png");
        out.getParentFile().mkdirs();
        FileOutputStream fos = new FileOutputStream(out);
        shot.compress(Bitmap.CompressFormat.PNG, 100, fos);
        fos.close();
        assertTrue("screenshot written", out.length() > 0);
        System.out.println("screenshot " + out + " "
                + w + "x" + h);
    }
}
