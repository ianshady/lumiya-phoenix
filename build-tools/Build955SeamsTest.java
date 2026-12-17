import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.os.Bundle;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import com.lumiyaviewer.lumiya.orm.InventoryEntryList;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFolderAdapter;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** BUILD 9.55: inventory browsing state. Wear/add then back
 * reset the folder view/scroll (normal, filter and search).
 * Scroll is captured per view identity with an anchor entry
 * UUID and restored on return; opening an item detail no
 * longer clears search mode. Red-first against 9.54. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build955SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
                + rel)));
    }

    @Test
    public void scrollKeySeparatesViews() {
        UUID folder = UUID.randomUUID();
        UUID sub = UUID.randomUUID();
        String normal = InventoryFragment.inventoryScrollKey(
            folder.toString(), null, false, "", null);
        String search = InventoryFragment.inventoryScrollKey(
            folder.toString(), "dress", false, "", null);
        String filtered = InventoryFragment.inventoryScrollKey(
            folder.toString(), null, true, "Clothing", null);
        String drilled = InventoryFragment.inventoryScrollKey(
            folder.toString(), null, true, "Clothing",
            Arrays.asList(sub));
        String searchFiltered =
            InventoryFragment.inventoryScrollKey(
                folder.toString(), "dress", true, "Clothing",
                Arrays.asList(sub));
        assertNotEquals(normal, search);
        assertNotEquals(normal, filtered);
        assertNotEquals(filtered, drilled);
        assertNotEquals(drilled, searchFiltered);
        // same view, same key (return restores)
        assertEquals(drilled, InventoryFragment
            .inventoryScrollKey(folder.toString(), null, true,
                "Clothing", Arrays.asList(sub)));
        // blank search is normal browsing
        assertEquals(normal, InventoryFragment
            .inventoryScrollKey(folder.toString(), "  ",
                false, "", null));
    }

    @Test
    public void anchorResolutionSurvivesChanges() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        UUID c = UUID.randomUUID();
        // anchor still present after re-sort/removal above it
        assertEquals(1, InventoryFragment
            .resolveInventoryScrollPosition(b,
                Arrays.asList(a, b, c), 40));
        // anchor worn/filtered out: saved position clamped
        assertEquals(2, InventoryFragment
            .resolveInventoryScrollPosition(UUID.randomUUID(),
                Arrays.asList(a, b, c), 40));
        assertEquals(0, InventoryFragment
            .resolveInventoryScrollPosition(null,
                Arrays.asList(a, b), -3));
        assertEquals(-1, InventoryFragment
            .resolveInventoryScrollPosition(a,
                new ArrayList<UUID>(), 5));
    }

    @Test
    public void detailOpenKeepsSearchAndCaptures()
            throws Exception {
        String frag = read("ui/inventory/InventoryFragment.java");
        int detail = frag.indexOf("preserveScrollForReturn();\n"
            + "            FragmentActivity activity");
        assertTrue("detail open preserves scroll", detail > 0);
        String around = frag.substring(
            Math.max(0, detail - 700), detail + 400);
        assertFalse("detail open must not clear search",
            around.contains("clearSearchMode"));
        // capture/restore hooks on every return path
        // 9.58: retained-state write added between
        // capture and list teardown on stop
        assertTrue(frag.contains("captureScroll();\n"
            + "        writeRetainedBrowsingState"
            + "(currentAgentId());\n"
            + "        showInventoryList(null);"));
        assertTrue(frag.contains("this.scrollRestorePending = true;\n"
            + "        showInventoryList(getInventoryQuery());"));
        assertTrue(frag.contains("restoreScrollIfPending();"));
    }

    static void setField(Object o, String name, Object v)
            throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(o, v);
    }

    static Object getField(Object o, String name)
            throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(o);
    }

    static void call(Object o, String name) throws Exception {
        Method m = o.getClass().getDeclaredMethod(name);
        m.setAccessible(true);
        m.invoke(o);
    }

    /** Real hierarchy: fragment view, 100-entry adapter,
     * scroll deep, capture (leaving for detail/wear), reset
     * list to top (the old return behaviour), restore. */
    @Test
    public void hierarchyScrollSurvivesReturn()
            throws Exception {
        InventoryFragment fragment = new InventoryFragment();
        Bundle args = new Bundle();
        args.putString("folderID", UUID.randomUUID().toString());
        args.putBoolean("isMasterFragment", false);
        fragment.setArguments(args);
        android.content.Context ctx = new ContextThemeWrapper(
            RuntimeEnvironment.getApplication(),
            R.style.Theme_Lumiya_Grey);
        LinearLayout root = new LinearLayout(ctx);
        ListView list = new ListView(ctx);
        root.addView(list, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.MATCH_PARENT));
        InventoryFolderAdapter adapter =
            new InventoryFolderAdapter(
                LayoutInflater.from(ctx), false);
        setField(fragment, "adapter", adapter);
        setField(fragment, "itemListView", list);
        list.setAdapter(adapter);
        List<SLInventoryEntry> entries = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            SLInventoryEntry e = new SLInventoryEntry();
            e.uuid = UUID.randomUUID();
            e.assetUUID = UUID.randomUUID();
            e.name = "Item " + i;
            e.isFolder = false;
            entries.add(e);
        }
        // filtered-data path stands in for the visible list
        adapter.setFilteredData(entries);
        root.measure(
            View.MeasureSpec.makeMeasureSpec(1080,
                View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920,
                View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1080, 1920);

        list.setSelectionFromTop(40, 0);
        root.measure(
            View.MeasureSpec.makeMeasureSpec(1080,
                View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920,
                View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1080, 1920);
        int before = list.getFirstVisiblePosition();
        assertTrue("scrolled deep, was " + before, before >= 35);

        // leaving for item detail / wear-add
        call(fragment, "preserveScrollForReturn");
        // old behaviour on return: list back at top
        list.setSelectionFromTop(0, 0);
        root.measure(
            View.MeasureSpec.makeMeasureSpec(1080,
                View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920,
                View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1080, 1920);
        assertEquals(0, list.getFirstVisiblePosition());

        // data redelivery / apply restores the same place
        // (applyFilterAndSelection tail calls this; pinned
        // in detailOpenKeepsSearchAndCaptures)
        call(fragment, "restoreScrollIfPending");
        root.measure(
            View.MeasureSpec.makeMeasureSpec(1080,
                View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920,
                View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1080, 1920);
        int after = list.getFirstVisiblePosition();
        assertTrue("restored near " + before + ", was " + after,
            Math.abs(after - before) <= 1);
    }

    @Test
    public void transparencyBarHalfLength() throws Exception {
        String chat = read("ui/render/ChatPanelView.java");
        assertTrue(chat.contains(
            "0, dp(28), 0.5f"));
        assertTrue(chat.contains("opacitySpacer"));
    }

    @Test
    public void profileSaveButtonBottomAndPersists()
            throws Exception {
        String edit = read(
            "ui/common/TextFieldEditFragment.java");
        assertTrue(edit.contains("performSave()"));
        assertTrue(edit.contains(
            "saveEditedText(circuit, chatterID, text)"));
        assertTrue(edit.contains(
            "((LinearLayout) inflate).addView(save)"));
        assertTrue(edit.contains(
            "save.setOnClickListener(v -> performSave())"));
        // every editable profile part shares this fragment
        for (String f : new String[] {
                "ui/chat/profiles/UserAboutTextEditFragment.java",
                "ui/chat/profiles/UserNotesEditFragment.java",
                "ui/chat/profiles/PickDescriptionEditFragment.java",
                "ui/chat/profiles/ProfileTextFieldEditFragment.java"}) {
            String src = read(f);
            assertTrue(f, src.contains("TextFieldEditFragment"));
        }
    }

    /** Real hierarchy: shared edit layout + bottom Save. */
    @Test
    public void saveButtonHierarchy() throws Exception {
        android.content.Context ctx = new ContextThemeWrapper(
            RuntimeEnvironment.getApplication(),
            R.style.Theme_Lumiya_Grey);
        com.lumiyaviewer.lumiya.ui.common.TextFieldEditFragment
            fragment = new com.lumiyaviewer.lumiya.ui.common
                .TextFieldEditFragment() {
            @Override
            protected void onShowUser(
                    com.lumiyaviewer.lumiya.slproto.users
                        .ChatterID id) {
            }
            @Override
            protected String getFieldHint(
                    android.content.Context c) {
                return "hint";
            }
            @Override
            protected boolean saveEditedText(
                    com.lumiyaviewer.lumiya.slproto
                        .SLAgentCircuit circuit,
                    com.lumiyaviewer.lumiya.slproto.users
                        .ChatterID id, String text) {
                return true;
            }
        };
        View root = fragment.onCreateView(
            LayoutInflater.from(ctx), null, null);
        assertTrue(root instanceof LinearLayout);
        LinearLayout layout = (LinearLayout) root;
        View last = layout.getChildAt(
            layout.getChildCount() - 1);
        assertTrue("save at bottom", last instanceof Button);
        assertEquals("Save", ((Button) last).getText());
        assertFalse("disabled until changed",
            ((Button) last).isEnabled());
        EditText field = (EditText) root.findViewById(
            R.id.field_edit_text);
        field.setText("new about text");
        assertTrue("enabled after edit",
            ((Button) last).isEnabled());
    }

    @Test
    public void guiFadeDelaySetting() throws Exception {
        assertEquals(7500L, com.lumiyaviewer.lumiya.ui.render
            .WorldViewActivity.guiFadeDelayMillis(null));
        assertEquals(7500L, com.lumiyaviewer.lumiya.ui.render
            .WorldViewActivity.guiFadeDelayMillis("junk"));
        assertEquals(5000L, com.lumiyaviewer.lumiya.ui.render
            .WorldViewActivity.guiFadeDelayMillis("5"));
        assertEquals(600000L, com.lumiyaviewer.lumiya.ui.render
            .WorldViewActivity.guiFadeDelayMillis("600"));
        // capped at 10 minutes, floored at 1 second
        assertEquals(600000L, com.lumiyaviewer.lumiya.ui.render
            .WorldViewActivity.guiFadeDelayMillis("9999"));
        assertEquals(1000L, com.lumiyaviewer.lumiya.ui.render
            .WorldViewActivity.guiFadeDelayMillis("0"));
        String settings = read(
            "ui/settings/SettingsFragment.java");
        assertTrue(settings.contains(
            "gui_fade_delay_seconds"));
        assertTrue(settings.contains("\"10 minutes\""));
    }

    @Test
    public void singleChatFontSizeSetting() throws Exception {
        String xml = new String(Files.readAllBytes(Paths.get(
            "../app/src/main/res/xml/preferences_chat.xml")));
        int count = xml.split("android:key=\"chat_font_size\"",
            -1).length - 1;
        assertEquals("one chat font size setting", 1, count);
    }

    @Test
    public void multiSelectDetachOption() throws Exception {
        String inv = read("ui/inventory/InventoryFragment.java");
        assertTrue(inv.contains("\"Detach\""));
        assertTrue(inv.contains("confirmDetachSelected"));
        assertTrue(inv.contains(
            "appearance.DetachInventoryItem(entry)"));
        assertTrue(inv.contains("wornSelectedEntries"));
    }
}
