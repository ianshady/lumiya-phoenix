import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.os.Parcel;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.lumiyaviewer.lumiya.dao.SearchGridResult;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUUID;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarPropertiesReply;
import com.lumiyaviewer.lumiya.slproto.modules.AgentProfileOverlay;
import com.lumiyaviewer.lumiya.slproto.modules.search.SLSearch;
import com.lumiyaviewer.lumiya.slproto.modules.search.SearchGridQuery;
import com.lumiyaviewer.lumiya.ui.common.ProfileTextScrollBox;
import com.lumiyaviewer.lumiya.ui.search.ClassifiedInfoFragment;
import com.lumiyaviewer.lumiya.ui.search.SearchCategoryState;
import com.lumiyaviewer.lumiya.ui.search.SearchGridAdapter;
import com.lumiyaviewer.lumiya.ui.search.SearchGridFragment;
import com.lumiyaviewer.lumiya.ui.search.SearchHistoryStore;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;

/** BUILD 9.63: profile scroll box + AgentProfile cap
 * overlay, search deferred (land, classifieds + detail,
 * group Join, place/land teleport, event filters,
 * history), legacy EMISSIVE glow. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w411dp-h891dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Build963SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
                + rel)), StandardCharsets.UTF_8);
    }

    static String readRes(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/res/" + rel)),
            StandardCharsets.UTF_8);
    }

    static String readShader(String name) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/assets/shaders/" + name)),
            StandardCharsets.UTF_8);
    }

    static Context ctx() {
        return new ContextThemeWrapper(
            RuntimeEnvironment.getApplication(),
            R.style.Theme_Lumiya_Grey);
    }

    static void measureLayout(View root) {
        root.measure(View.MeasureSpec.makeMeasureSpec(
                1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(
                2340, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1080, 2340);
        ShadowLooper.idleMainLooper();
    }

    // ---- Emissive glow ----

    @Test
    public void emissiveEligibilityMatrix() {
        // Eligible: legacy EMISSIVE, tint 1, pass 1/3.
        assertTrue(AlphaMaskPolicy.legacyEmissiveEligible(
            true, false, true, 3, true, 1, false));
        assertTrue(AlphaMaskPolicy.legacyEmissiveEligible(
            true, false, true, 3, true, 3, false));
        // Pass 2 never glows; highlight never; tint
        // partial never; PBR/shiny/other modes never.
        assertFalse(AlphaMaskPolicy.legacyEmissiveEligible(
            true, false, true, 3, true, 2, false));
        assertFalse(AlphaMaskPolicy.legacyEmissiveEligible(
            true, false, true, 3, true, 1, true));
        assertFalse(AlphaMaskPolicy.legacyEmissiveEligible(
            true, false, true, 3, false, 1, false));
        assertFalse(AlphaMaskPolicy.legacyEmissiveEligible(
            true, true, false, 3, true, 1, false));
        assertFalse(AlphaMaskPolicy.legacyEmissiveEligible(
            true, false, false, 3, true, 1, false));
        assertFalse(AlphaMaskPolicy.legacyEmissiveEligible(
            false, false, true, 3, true, 1, false));
        for (int mode = 0; mode < 3; mode++) {
            assertFalse(AlphaMaskPolicy
                .legacyEmissiveEligible(
                    true, false, true, mode, true, 1,
                    false));
        }
        // Auto-mask disqualifies EMISSIVE (and BLEND),
        // NONE/MASK unchanged.
        assertTrue(AlphaMaskPolicy.materialDisqualifies(
            false, true, 3));
        assertTrue(AlphaMaskPolicy.materialDisqualifies(
            false, true, 1));
        assertFalse(AlphaMaskPolicy.materialDisqualifies(
            false, true, 0));
        assertFalse(AlphaMaskPolicy.materialDisqualifies(
            false, true, 2));
        // EMISSIVE is opaque-class, never blended pool.
        assertEquals(0, AlphaMaskPolicy.materialAlphaClass(
            false, true, 3));
    }

    @Test
    public void emissiveShaderArms() throws Exception {
        String opaque = readShader("prim_opaque.fsh");
        String opaque30 = readShader("prim_opaque_30.fsh");
        String prim = readShader("prim.fsh");
        String prim30 = readShader("prim_30.fsh");
        assertTrue(opaque.contains("uniform float uLegacyEmissive;"));
        assertTrue(opaque30.contains("uniform float uLegacyEmissive;"));
        assertTrue(prim.contains("uniform float uLegacyEmissive;"));
        // LaraX fence: blended GL30 shader untouched
        // (byte pin lives in ShaderCompileGateTest).
        assertFalse(prim30.contains("uLegacyEmissive"));
        // Mix is texel-alpha weighted, alpha out 1.
        assertTrue(opaque.contains("uLegacyEmissive * texel.a"));
        assertTrue(opaque30.contains("uLegacyEmissive * texel.a"));
        // Staging: every applyFaceMaterial path stages
        // the uniform (no inheritance between faces).
        String drawable = read(
            "render/drawable/DrawablePrim.java");
        assertTrue(drawable.contains("uLegacyEmissive"));
        assertTrue(drawable.contains("legacyEmissive("));
        // Rename landed.
        String material = read(
            "slproto/prims/SLMaterial.java");
        assertTrue(material.contains(
            "DIFFUSE_ALPHA_MODE_EMISSIVE = 3")
            || material.contains("EMISSIVE"));
    }

    // ---- Profile scroll box ----

    @Test
    public void scrollBoxInAllProfileLayouts()
            throws Exception {
        int[][] cases = {
            {R.layout.user_profile_tab_main,
                R.id.user_profile_about_text},
            {R.layout.user_profile_tab_main,
                R.id.text_profile_notes_text},
            {R.layout.user_profile_tab_first,
                R.id.user_profile_about_text},
            {R.layout.user_pick, R.id.pick_description},
            {R.layout.group_profile_tab_main,
                R.id.group_profile_charter_text}};
        for (int[] c : cases) {
            View root = LayoutInflater.from(ctx())
                .inflate(c[0], null, false);
            TextView text = root.findViewById(c[1]);
            assertNotNull(text);
            assertTrue("layout " + c[0] + " parent "
                    + text.getParent(),
                text.getParent()
                    instanceof ProfileTextScrollBox);
        }
        // Expand buttons and strings are gone.
        String main = readRes(
            "layout/user_profile_tab_main.xml");
        assertFalse(main.contains("expand_button"));
        String strings = readRes("values/strings.xml");
        assertFalse(strings.contains("profile_read_more"));
        assertFalse(strings.contains("profile_read_less"));
    }

    @Test
    public void scrollBoxBoundaryAndRedelivery() {
        ProfileTextScrollBox box =
            new ProfileTextScrollBox(ctx());
        TextView text = new TextView(ctx());
        box.addView(text,
            new android.widget.LinearLayout.LayoutParams(
                600, -2));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 30; i++) {
            sb.append("Line ").append(i).append("\n");
        }
        text.setText(sb.toString());
        box.measure(View.MeasureSpec.makeMeasureSpec(
                600, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(
                4000, View.MeasureSpec.AT_MOST));
        box.layout(0, 0, 600, box.getMeasuredHeight());
        ShadowLooper.idleMainLooper();
        int cap = ProfileTextScrollBox.MAX_VISIBLE_LINES
            * text.getLineHeight() + box.getPaddingTop()
            + box.getPaddingBottom() + text.getPaddingTop()
            + text.getPaddingBottom();
        assertTrue(box.getHeight() <= cap + 2);
        assertTrue(text.getHeight() > box.getHeight());
        assertTrue(text.isTextSelectable());
        assertNull(text.getEllipsize());
        box.scrollTo(0, 200);
        text.setText(sb.toString());
        assertEquals(200, box.getScrollY());
        text.setText("different\n" + sb);
        assertEquals(0, box.getScrollY());
    }

    // ---- AgentProfile overlay ----

    static AvatarPropertiesReply legacyReply(UUID id,
            String about, String fl) {
        AvatarPropertiesReply r = new AvatarPropertiesReply();
        r.AgentData_Field.AgentID = UUID.randomUUID();
        r.AgentData_Field.AvatarID = id;
        r.PropertiesData_Field.AboutText =
            SLMessage.INSTANCE.stringToVariableUTF(about);
        r.PropertiesData_Field.FLAboutText =
            SLMessage.INSTANCE.stringToVariableUTF(fl);
        r.PropertiesData_Field.BornOn =
            SLMessage.INSTANCE.stringToVariableUTF(
                "2007-01-01");
        r.PropertiesData_Field.ProfileURL =
            SLMessage.INSTANCE.stringToVariableUTF(
                "https://example.invalid/");
        r.PropertiesData_Field.CharterMember =
            new byte[]{1, 2, 3};
        r.PropertiesData_Field.Flags = 7;
        r.PropertiesData_Field.ImageID = UUID.randomUUID();
        r.PropertiesData_Field.FLImageID =
            UUID.randomUUID();
        r.PropertiesData_Field.PartnerID =
            UUID.randomUUID();
        return r;
    }

    static String utf(byte[] b) {
        return SLMessage.INSTANCE.stringFromVariableUTF(b);
    }

    @Test
    public void capOverlayMergesTextsOnly() {
        UUID id = UUID.randomUUID();
        String longAbout = "Intro\n----\n"
            + "x".repeat(2000) + "END";
        AvatarPropertiesReply reply =
            legacyReply(id, "truncated", "fl short");
        LLSDMap node = new LLSDMap(
            new LLSDMap.LLSDMapEntry("id",
                new LLSDUUID(id)),
            new LLSDMap.LLSDMapEntry("sl_about_text",
                new LLSDString(longAbout)),
            new LLSDMap.LLSDMapEntry("fl_about_text",
                new LLSDString("fl full")));
        assertTrue(AgentProfileOverlay.applyCapTexts(
            reply, node, id));
        assertEquals(longAbout,
            utf(reply.PropertiesData_Field.AboutText));
        assertEquals("fl full",
            utf(reply.PropertiesData_Field.FLAboutText));
        // Legacy fields untouched.
        assertEquals(7, reply.PropertiesData_Field.Flags);
        assertEquals("2007-01-01",
            utf(reply.PropertiesData_Field.BornOn));
        // ID mismatch: untouched.
        AvatarPropertiesReply other =
            legacyReply(id, "keep", "keep fl");
        assertFalse(AgentProfileOverlay.applyCapTexts(
            other, node, UUID.randomUUID()));
        assertEquals("keep",
            utf(other.PropertiesData_Field.AboutText));
        // Missing fields leave legacy text.
        LLSDMap partial = new LLSDMap(
            new LLSDMap.LLSDMapEntry("sl_about_text",
                new LLSDString("only sl")));
        assertTrue(AgentProfileOverlay.applyCapTexts(
            other, partial, id));
        assertEquals("only sl",
            utf(other.PropertiesData_Field.AboutText));
        assertEquals("keep fl",
            utf(other.PropertiesData_Field.FLAboutText));
    }

    @Test
    public void apr1CacheAndParcelRoundTrip() {
        UUID id = UUID.randomUUID();
        String longFl = "y".repeat(1500) + "FL-END";
        AvatarPropertiesReply reply = legacyReply(
            id, "about", longFl);
        byte[] bytes =
            AgentProfileOverlay.toCacheBytes(reply);
        assertNotNull(bytes);
        assertTrue(AgentProfileOverlay.hasMagic(bytes));
        AvatarPropertiesReply back =
            AgentProfileOverlay.fromCacheBytes(bytes);
        assertNotNull(back);
        assertEquals(longFl,
            utf(back.PropertiesData_Field.FLAboutText));
        assertEquals(id, back.AgentData_Field.AvatarID);
        assertEquals(7, back.PropertiesData_Field.Flags);
        assertEquals(3,
            back.PropertiesData_Field.CharterMember.length);
        // Legacy packed row: no magic, null here (old
        // path loads it).
        assertFalse(AgentProfileOverlay.hasMagic(
            new byte[]{0, 1, 2, 3, 4}));
        assertNull(AgentProfileOverlay.fromCacheBytes(
            new byte[]{0, 1, 2, 3, 4}));
        assertNull(AgentProfileOverlay.fromCacheBytes(null));
        // Parcel round-trip keeps >255-byte FL text.
        Parcel parcel = Parcel.obtain();
        try {
            reply.writeToParcel(parcel, 0);
            parcel.setDataPosition(0);
            SLMessage restored = SLMessage.CREATOR
                .createFromParcel(parcel);
            assertTrue(restored
                instanceof AvatarPropertiesReply);
            assertEquals(longFl, utf(
                ((AvatarPropertiesReply) restored)
                    .PropertiesData_Field.FLAboutText));
        } finally {
            parcel.recycle();
        }
    }

    @Test
    public void putMapsAreSingleField() {
        LLSDMap text = AgentProfileOverlay.putTextMap(
            false, "hello");
        assertTrue(text.keyExists("sl_about_text"));
        assertFalse(text.keyExists("fl_about_text"));
        assertEquals("hello",
            text.byKey("sl_about_text").asString());
        LLSDMap fl = AgentProfileOverlay.putTextMap(
            true, "fl hello");
        assertTrue(fl.keyExists("fl_about_text"));
        assertFalse(fl.keyExists("sl_about_text"));
        UUID image = UUID.randomUUID();
        LLSDMap img = AgentProfileOverlay.putImageMap(
            true, image);
        assertTrue(img.keyExists("fl_image_id"));
        assertFalse(img.keyExists("sl_image_id"));
        assertEquals(image,
            img.byKey("fl_image_id").asUUID());
    }

    // ---- Search constants + flags ----

    @Test
    public void searchTypeOrdinalsAppended() {
        assertEquals(0, SearchGridQuery.SearchType
            .People.ordinal());
        assertEquals(1, SearchGridQuery.SearchType
            .Groups.ordinal());
        assertEquals(2, SearchGridQuery.SearchType
            .Places.ordinal());
        assertEquals(3, SearchGridQuery.SearchType
            .Events.ordinal());
        assertEquals(4, SearchGridQuery.SearchType
            .Land.ordinal());
        assertEquals(5, SearchGridQuery.SearchType
            .Classifieds.ordinal());
        // Query filter fields participate in equality.
        UUID q = UUID.randomUUID();
        SearchGridQuery a = SearchGridQuery.create(q, "",
            SearchGridQuery.SearchType.Land, 0, 2, false,
            0, SLSearch.ST_ALL, -1, -1, 0, true, 0, true);
        SearchGridQuery b = SearchGridQuery.create(q, "",
            SearchGridQuery.SearchType.Land, 0, 2, false,
            0, SLSearch.ST_MAINLAND, -1, -1, 0, true, 0,
            true);
        assertFalse(a.equals(b));
        assertTrue(a.equals(SearchGridQuery.create(q, "",
            SearchGridQuery.SearchType.Land, 0, 2, false,
            0, SLSearch.ST_ALL, -1, -1, 0, true, 0,
            true)));
    }

    @Test
    public void landAndClassifiedFlags() {
        // ST_* verified values.
        assertEquals(-1, SLSearch.ST_ALL);
        assertEquals(2, SLSearch.ST_AUCTION);
        assertEquals(8, SLSearch.ST_MAINLAND);
        assertEquals(16, SLSearch.ST_ESTATE);
        int incPg = 1 << 24, incMature = 1 << 25,
            incAdult = 1 << 26, pgSims = 2048;
        int perMeter = 131072, price = 65536,
            area = 262144, name = 524288, asc = 32768;
        int limitPrice = 1048576, limitArea = 2097152;
        // General, per-meter asc, no limits.
        assertEquals(incPg | pgSims | perMeter | asc,
            SLSearch.landQueryFlagsFor(0, 0, true, -1, -1));
        // Moderate: PG+mature, no sim-only narrowing.
        assertEquals(incPg | incMature | price,
            SLSearch.landQueryFlagsFor(1, 1, false, -1, -1));
        // Adult + limits + area sort desc.
        assertEquals(incPg | incMature | incAdult | area
                | limitPrice | limitArea,
            SLSearch.landQueryFlagsFor(2, 2, false, 5000,
                512));
        assertEquals(incPg | incMature | incAdult | name
                | asc,
            SLSearch.landQueryFlagsFor(2, 3, true, -1, -1));
        // Classified packing: 6 / 12 / 76.
        assertEquals(6, SLSearch.classifiedQueryFlagsFor(0));
        assertEquals(12, SLSearch.classifiedQueryFlagsFor(1));
        assertEquals(76, SLSearch.classifiedQueryFlagsFor(2));
        assertTrue(SLSearch.classifiedIsMature(1 << 1));
        assertTrue(SLSearch.classifiedIsMature(1 << 3));
        assertFalse(SLSearch.classifiedIsMature(1 << 2));
        // Short-word filter.
        assertEquals("land for sale",
            SLSearch.classifiedQueryText("a land for sale"));
        assertEquals("",
            SLSearch.classifiedQueryText("a to be"));
        assertEquals("",
            SLSearch.classifiedQueryText(null));
    }

    @Test
    public void eventQueryTextAndDateLabel() {
        assertEquals("u|0|jazz",
            SLSearch.eventsQueryText("jazz"));
        assertEquals("u|20|jazz",
            SLSearch.eventsQueryText(true, 5, 20, "jazz"));
        assertEquals("2|30|",
            SLSearch.eventsQueryText(false, 2, 30, ""));
        assertEquals("-1|0|x",
            SLSearch.eventsQueryText(false, -1, 0, "x"));
        // 2026-12-17T12:00Z is Thu Dec 17 in Los Angeles.
        long noon = java.time.Instant.parse(
            "2026-12-17T12:00:00Z").toEpochMilli();
        assertEquals("Thu Dec 17",
            SearchGridFragment.eventDateLabel(0, noon));
        assertEquals("Fri Dec 18",
            SearchGridFragment.eventDateLabel(1, noon));
        assertEquals("Wed Dec 16",
            SearchGridFragment.eventDateLabel(-1, noon));
        // Category ids exact.
        assertEquals(13,
            SearchGridFragment.EVENT_CATEGORY_IDS.length);
        assertEquals(30,
            SearchGridFragment.EVENT_CATEGORY_IDS[4]);
        assertEquals(10,
            ClassifiedInfoFragment.CATEGORY_NAMES.length);
        assertEquals("Shopping",
            ClassifiedInfoFragment.categoryName(1));
        assertEquals("",
            ClassifiedInfoFragment.categoryName(99));
    }

    @Test
    public void landPaginationAuctionsDontCount() {
        SearchCategoryState state = new SearchCategoryState();
        state.beginQuery("");
        List<SearchGridResult> rows = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            rows.add(landRow(true));
        }
        for (int i = 0; i < 101; i++) {
            rows.add(landRow(false));
        }
        state.acceptCumulativeLand(rows, false, 0);
        assertTrue(state.hasMore());
        assertEquals(130, state.results().size());
        assertEquals(100, state.nextStart());
        // 150 auctions + 50 normal: no more pages.
        SearchCategoryState state2 =
            new SearchCategoryState();
        state2.beginQuery("");
        List<SearchGridResult> rows2 = new ArrayList<>();
        for (int i = 0; i < 150; i++) {
            rows2.add(landRow(true));
        }
        for (int i = 0; i < 50; i++) {
            rows2.add(landRow(false));
        }
        state2.acceptCumulativeLand(rows2, false, 0);
        assertFalse(state2.hasMore());
        assertEquals(200, state2.results().size());
    }

    static SearchGridResult landRow(boolean auction) {
        SearchGridResult row = new SearchGridResult(null,
            UUID.randomUUID(),
            SearchGridQuery.SearchType.Land.ordinal(),
            UUID.randomUUID(), "Parcel", 0,
            Integer.valueOf(1000));
        row.setAuction(auction);
        row.setSalePrice(1000);
        row.setActualArea(512);
        return row;
    }

    @Test
    public void historyStoreRules() {
        List<SearchHistoryStore.Entry> history =
            new ArrayList<>();
        history = SearchHistoryStore.record(history,
            "  Jazz  ", SearchGridQuery.SearchType.Events);
        history = SearchHistoryStore.record(history,
            "land", SearchGridQuery.SearchType.Classifieds);
        // Case-insensitive dedupe moves to front.
        history = SearchHistoryStore.record(history,
            "JAZZ", SearchGridQuery.SearchType.Events);
        assertEquals(2, history.size());
        assertEquals("JAZZ", history.get(0).text);
        // Same text, other category is distinct.
        history = SearchHistoryStore.record(history,
            "jazz", SearchGridQuery.SearchType.Places);
        assertEquals(3, history.size());
        // Empty ignored.
        history = SearchHistoryStore.record(history,
            "   ", SearchGridQuery.SearchType.People);
        assertEquals(3, history.size());
        // Cap 20.
        for (int i = 0; i < 30; i++) {
            history = SearchHistoryStore.record(history,
                "term" + i,
                SearchGridQuery.SearchType.People);
        }
        assertEquals(20, history.size());
        assertEquals("term29", history.get(0).text);
        // Codec round-trip + corrupt tolerance.
        List<SearchHistoryStore.Entry> back =
            SearchHistoryStore.decode(
                SearchHistoryStore.encode(history));
        assertEquals(20, back.size());
        assertEquals("term29", back.get(0).text);
        assertEquals(SearchGridQuery.SearchType.People,
            back.get(0).type);
        assertTrue(SearchHistoryStore.decode(
            "not json").isEmpty());
        assertTrue(SearchHistoryStore.decode(null).isEmpty());
        assertTrue(SearchHistoryStore.decode(
            "[{\"t\":\"x\",\"c\":\"Nope\"}]").isEmpty());
    }

    @Test
    public void searchLayoutChipsAndFilters()
            throws Exception {
        View root = LayoutInflater.from(ctx()).inflate(
            R.layout.search_fragment, null, false);
        assertNotNull(root.findViewById(R.id.radio_land));
        assertNotNull(root.findViewById(
            R.id.radio_classifieds));
        assertNotNull(root.findViewById(
            R.id.search_land_filters));
        assertNotNull(root.findViewById(
            R.id.search_classified_filters));
        assertNotNull(root.findViewById(
            R.id.search_event_filters));
        assertNotNull(root.findViewById(
            R.id.search_history_row));
        View detail = LayoutInflater.from(ctx()).inflate(
            R.layout.classified_info_fragment, null,
            false);
        assertNotNull(detail.findViewById(
            R.id.classified_teleport_button));
        assertNotNull(detail.findViewById(
            R.id.classified_parcel_button));
        // Dispatch covers all six types, no WhenMappings.
        String slSearch = read(
            "slproto/modules/search/SLSearch.java");
        for (String type : new String[]{"Groups",
                "People", "Places", "Events", "Land",
                "Classifieds"}) {
            assertTrue(type, slSearch.contains(
                "SearchType." + type));
        }
        assertFalse(slSearch.contains(
            "$EnumSwitchMapping"));
        assertTrue(slSearch.contains("DirLandReply"));
        assertTrue(slSearch.contains("DirClassifiedReply"));
        assertTrue(slSearch.contains("ClassifiedInfoReply"));
        // Join never blind: profile fetch + confirm.
        String fragment = read(
            "ui/search/SearchGridFragment.java");
        assertTrue(fragment.contains(
            "getCachedGroupProfiles"));
        assertTrue(fragment.contains("RequestJoinGroup"));
        assertTrue(fragment.contains("OpenEnrollment"));
        assertTrue(fragment.contains(
            "search_teleport_confirm_format"));
    }

    @Test
    public void adapterRowActions() {
        SearchGridAdapter adapter = new SearchGridAdapter(
            ctx(), UUID.randomUUID(),
            new SearchGridAdapter
                .OnSearchResultClickListener() {
                @Override
                public void onSearchResultClicked(
                        SearchGridResult r) {
                }
            });
        List<SearchGridResult> rows = new ArrayList<>();
        rows.add(row(SearchGridQuery.SearchType.Groups,
            "Group A"));
        rows.add(row(SearchGridQuery.SearchType.Places,
            "Place A"));
        rows.add(row(SearchGridQuery.SearchType.Land,
            "Land A"));
        SearchGridResult classified = row(
            SearchGridQuery.SearchType.Classifieds,
            "Ad A");
        classified.setPriceForListing(50);
        classified.setClassifiedFlags(1 << 1);
        classified.setCreationDate(1700000000);
        rows.add(classified);
        adapter.setData(rows);
        String[] expectedActions = {"Join", "Teleport",
            "Teleport", null};
        for (int i = 0; i < rows.size(); i++) {
            RecyclerView.ViewHolder holder = adapter
                .onCreateViewHolder(
                    new android.widget.FrameLayout(ctx()),
                    SearchGridAdapter.VIEW_TYPE_ITEM);
            adapter.onBindViewHolder(holder, i);
            Button action = holder.itemView.findViewById(
                R.id.result_message_button);
            if (expectedActions[i] == null) {
                assertEquals(View.GONE,
                    action.getVisibility());
            } else {
                assertEquals(View.VISIBLE,
                    action.getVisibility());
                assertEquals(expectedActions[i],
                    action.getText().toString());
            }
        }
        // Joined state flips label + disables.
        UUID groupId = rows.get(0).getItemUUID();
        adapter.setGroupJoined(groupId, true);
        RecyclerView.ViewHolder holder = adapter
            .onCreateViewHolder(
                new android.widget.FrameLayout(ctx()),
                SearchGridAdapter.VIEW_TYPE_ITEM);
        adapter.onBindViewHolder(holder, 0);
        Button action = holder.itemView.findViewById(
            R.id.result_message_button);
        assertEquals("Joined", action.getText().toString());
        assertFalse(action.isEnabled());
    }

    static SearchGridResult row(
            SearchGridQuery.SearchType type, String name) {
        SearchGridResult row = new SearchGridResult(null,
            UUID.randomUUID(), type.ordinal(),
            UUID.randomUUID(), name, 0, Integer.valueOf(3));
        row.setSalePrice(2048);
        row.setActualArea(1024);
        return row;
    }
}
