package com.lumiyaviewer.lumiya.ui.search;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.lumiyaviewer.lumiya.dao.SearchGridResult;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.modules.search.SLSearch;
import com.lumiyaviewer.lumiya.slproto.modules.search.SearchGridQuery;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;
import de.greenrobot.dao.query.LazyList;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;

/**
 * Build 9.58 search result cards: themed CardView rows
 * with title + subtitle + badge (online dot / members /
 * traffic / for-sale / auction / event date+maturity),
 * People Message quick action, load-more footer.
 * Data is a plain list copy (per-category state in the
 * fragment), server order preserved by the caller.
 */
public class SearchGridAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    public static final int VIEW_TYPE_ITEM = 0;
    public static final int VIEW_TYPE_SKELETON = 1;
    public static final int VIEW_TYPE_LOAD_MORE = 2;
    private final UUID agentUUID;
    private final Context context;
    private List<SearchGridResult> data = new ArrayList<>();
    private final LayoutInflater inflater;
    private boolean isLoading;
    private boolean hasMore;
    private final OnSearchResultClickListener onSearchResultClickListener;
    private int skeletonCount;
    // Build 9.63 row-action state: groups already
    // joined (button reads Joined, disabled) and
    // rows with a join/teleport fetch in flight.
    private final Set<UUID> joinedGroups = new HashSet<>();
    private final Set<UUID> busyRows = new HashSet<>();

    public void setGroupJoined(UUID groupId, boolean joined) {
        if (groupId == null) {
            return;
        }
        if (joined) {
            this.joinedGroups.add(groupId);
        } else {
            this.joinedGroups.remove(groupId);
        }
        notifyDataSetChanged();
    }

    public boolean isGroupJoined(UUID groupId) {
        return groupId != null
                && this.joinedGroups.contains(groupId);
    }

    public void setRowBusy(UUID itemId, boolean busy) {
        if (itemId == null) {
            return;
        }
        if (busy) {
            this.busyRows.add(itemId);
        } else {
            this.busyRows.remove(itemId);
        }
        notifyDataSetChanged();
    }

    public interface OnSearchResultClickListener {
        void onSearchResultClicked(SearchGridResult searchGridResult);

        default void onSearchResultMessageClicked(
                SearchGridResult searchGridResult) {
        }

        default void onSearchResultJoinClicked(
                SearchGridResult searchGridResult) {
        }

        default void onSearchResultTeleportClicked(
                SearchGridResult searchGridResult) {
        }

        default void onLoadMoreClicked() {
        }
    }

    public SearchGridAdapter(Context context, UUID agentUUID, OnSearchResultClickListener onSearchResultClickListener) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(agentUUID, "agentUUID");
        this.context = context;
        this.agentUUID = agentUUID;
        this.onSearchResultClickListener = onSearchResultClickListener;
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(this.context);
        Intrinsics.checkNotNullExpressionValue(layoutInflaterFrom, "from(...)");
        this.inflater = layoutInflaterFrom;
        this.skeletonCount = 6;
        setHasStableIds(true);
    }

    public void setLoading(boolean loading) {
        if (this.isLoading != loading) {
            this.isLoading = loading;
            notifyDataSetChanged();
        }
    }

    public void setHasMore(boolean hasMore) {
        if (this.hasMore != hasMore) {
            this.hasMore = hasMore;
            notifyDataSetChanged();
        }
    }

    public void setData(List<SearchGridResult> results) {
        this.isLoading = false;
        List<SearchGridResult> clean = new ArrayList<>();
        if (results != null) {
            for (SearchGridResult row : results) {
                if (row != null) {
                    clean.add(row);
                }
            }
        }
        this.data = clean;
        notifyDataSetChanged();
    }

    public void setData(LazyList<SearchGridResult> lazyList) {
        Intrinsics.checkNotNullParameter(lazyList, "lazyList");
        // Build 9.59: never new ArrayList<>(lazyList) --
        // toArray() throws on the uncached lists search
        // delivers (see SLSearch.materializeResults).
        setData(SLSearch.materializeResults(lazyList));
    }

    public final class SkeletonViewHolder extends RecyclerView.ViewHolder {
        private final TextView resultItemName;
        private final TextView resultItemSubtitle;
        private final ChatterPicView userPicView;

        public SkeletonViewHolder(View view) {
            super(view);
            Intrinsics.checkNotNullParameter(view, "view");
            this.resultItemName = (TextView) view.findViewById(R.id.result_item_name);
            this.resultItemSubtitle = (TextView) view.findViewById(R.id.result_item_subtitle);
            this.userPicView = (ChatterPicView) view.findViewById(R.id.userPicView);
        }

        public final void bindSkeleton() {
            this.resultItemName.setText("\u2591\u2591\u2591\u2591\u2591\u2591\u2591\u2591\u2591\u2591\u2591\u2591");
            this.resultItemName.setAlpha(0.4f);
            this.resultItemSubtitle.setText("\u2591\u2591\u2591\u2591\u2591\u2591");
            this.resultItemSubtitle.setAlpha(0.4f);
            this.userPicView.setVisibility(0);
            this.userPicView.setAlpha(0.3f);
            View dot = itemView.findViewById(R.id.result_online_dot);
            if (dot != null) {
                dot.setVisibility(8);
            }
            View badge = itemView.findViewById(R.id.result_item_badge);
            if (badge != null) {
                badge.setVisibility(8);
            }
            View message = itemView.findViewById(R.id.result_message_button);
            if (message != null) {
                message.setVisibility(8);
            }
            View glyph = itemView.findViewById(R.id.result_place_glyph);
            if (glyph != null) {
                glyph.setVisibility(8);
            }
        }
    }

    public final class LoadMoreViewHolder extends RecyclerView.ViewHolder {
        public LoadMoreViewHolder(View view) {
            super(view);
            Button button = (Button) view.findViewById(
                    R.id.search_load_more_button);
            if (button != null) {
                button.setOnClickListener(v -> {
                    if (onSearchResultClickListener != null) {
                        onSearchResultClickListener
                                .onLoadMoreClicked();
                    }
                });
            }
        }
    }

    public final class SearchViewHolder extends RecyclerView.ViewHolder implements ChatterNameRetriever.OnChatterNameUpdated, View.OnClickListener {
        private ChatterNameRetriever chatterNameRetriever;
        private final TextView resultItemName;
        private final TextView resultItemSubtitle;
        private final TextView resultItemBadge;
        private final View onlineDot;
        private final TextView placeGlyph;
        private final Button messageButton;
        private SearchGridResult searchGridResult;
        private final ChatterPicView userPicView;

        public SearchViewHolder(View view) {
            super(view);
            Intrinsics.checkNotNullParameter(view, "view");
            this.resultItemName = (TextView) view.findViewById(R.id.result_item_name);
            this.resultItemSubtitle = (TextView) view.findViewById(R.id.result_item_subtitle);
            this.resultItemBadge = (TextView) view.findViewById(R.id.result_item_badge);
            this.onlineDot = view.findViewById(R.id.result_online_dot);
            this.placeGlyph = (TextView) view.findViewById(R.id.result_place_glyph);
            this.messageButton = (Button) view.findViewById(R.id.result_message_button);
            this.userPicView = (ChatterPicView) view.findViewById(R.id.userPicView);
            view.setOnClickListener(this);
            if (this.messageButton != null) {
                this.messageButton.setOnClickListener(v -> {
                    SearchGridResult result = this.searchGridResult;
                    if (result == null
                            || onSearchResultClickListener == null) {
                        return;
                    }
                    int type = result.getItemType();
                    if (type == SearchGridQuery.SearchType
                            .Groups.ordinal()) {
                        onSearchResultClickListener
                                .onSearchResultJoinClicked(result);
                    } else if (type == SearchGridQuery
                            .SearchType.Places.ordinal()
                            || type == SearchGridQuery
                                    .SearchType.Land.ordinal()) {
                        onSearchResultClickListener
                                .onSearchResultTeleportClicked(
                                        result);
                    } else {
                        onSearchResultClickListener
                                .onSearchResultMessageClicked(
                                        result);
                    }
                });
            }
        }

        public final void bindToData$app_debug(SearchGridResult result) {
            Intrinsics.checkNotNullParameter(result, "searchGridResult");
            this.resultItemName.setAlpha(1.0f);
            this.resultItemSubtitle.setAlpha(1.0f);
            this.userPicView.setAlpha(1.0f);
            this.searchGridResult = result;
            String itemName = result.getItemName();
            this.resultItemName.setText(itemName);
            int type = result.getItemType();
            boolean people = type == SearchGridQuery.SearchType.People.ordinal();
            boolean groups = type == SearchGridQuery.SearchType.Groups.ordinal();
            boolean places = type == SearchGridQuery.SearchType.Places.ordinal();
            boolean events = type == SearchGridQuery.SearchType.Events.ordinal();
            boolean land = type == SearchGridQuery.SearchType.Land.ordinal();
            boolean classifieds = type == SearchGridQuery.SearchType.Classifieds.ordinal();
            NumberFormat numbers = NumberFormat.getInstance();

            String subtitle = "";
            String badge = null;
            if (people) {
                subtitle = result.getSubtitle() != null
                        ? result.getSubtitle()
                        : (result.getOnline()
                                ? context.getString(R.string.search_online)
                                : "");
            } else if (groups) {
                int members = result.getMemberCount() != null
                        ? result.getMemberCount() : 0;
                subtitle = context.getString(
                        R.string.search_members_format,
                        numbers.format(members));
            } else if (places) {
                subtitle = context.getString(
                        R.string.search_traffic_format,
                        numbers.format(Math.round(result.getDwell())));
                if (result.getAuction()) {
                    badge = context.getString(R.string.search_auction);
                } else if (result.getForSale()) {
                    badge = context.getString(R.string.search_for_sale);
                }
            } else if (events) {
                if (result.getEventUnixTime() > 0) {
                    subtitle = DateFormat.getDateTimeInstance(
                            DateFormat.MEDIUM, DateFormat.SHORT)
                            .format(new Date(result
                                    .getEventUnixTime() * 1000L));
                }
                badge = EventInfoFragment.maturityLabel(
                        result.getEventFlags());
            } else if (land) {
                if (result.getAuction()) {
                    badge = context.getString(
                            R.string.search_auction);
                } else {
                    int area = result.getActualArea();
                    double perMeter = area > 0
                            ? (double) result.getSalePrice()
                                    / area : 0;
                    subtitle = context.getString(
                            R.string.search_land_subtitle_format,
                            numbers.format(
                                    result.getSalePrice()),
                            numbers.format(area),
                            String.format(
                                    java.util.Locale.US,
                                    "%.1f", perMeter));
                    if (result.getForSale()) {
                        badge = context.getString(
                                R.string.search_for_sale);
                    }
                }
            } else if (classifieds) {
                String date = result.getCreationDate() > 0
                        ? DateFormat.getDateInstance(
                                DateFormat.MEDIUM).format(
                                new Date(result
                                        .getCreationDate()
                                        * 1000L)) : "";
                subtitle = context.getString(
                        R.string.search_classified_subtitle_format,
                        numbers.format(
                                result.getPriceForListing()),
                        date);
                if (SLSearch.classifiedIsMature(
                        result.getClassifiedFlags())) {
                    badge = context.getString(
                            R.string.search_mature_badge);
                }
            }
            this.resultItemSubtitle.setText(subtitle);
            this.resultItemSubtitle.setVisibility(
                    subtitle.isEmpty() ? 8 : 0);
            if (badge != null) {
                this.resultItemBadge.setText(badge);
                this.resultItemBadge.setVisibility(0);
            } else {
                this.resultItemBadge.setVisibility(8);
            }
            this.onlineDot.setVisibility(
                    people && result.getOnline() ? 0 : 8);
            // Build 9.63: one action slot per row --
            // Message (people), Join/Joined (groups),
            // Teleport (places/land).
            boolean action = people || groups || places
                    || land;
            this.messageButton.setVisibility(action ? 0 : 8);
            if (groups) {
                boolean joined = isGroupJoined(
                        result.getItemUUID());
                this.messageButton.setText(joined
                        ? R.string.search_joined
                        : R.string.search_join);
                this.messageButton.setEnabled(!joined
                        && !busyRows.contains(
                                result.getItemUUID()));
            } else if (places || land) {
                this.messageButton.setText(
                        R.string.teleport_button_caption);
                this.messageButton.setEnabled(
                        !busyRows.contains(
                                result.getItemUUID()));
            } else if (people) {
                this.messageButton.setText(
                        R.string.search_message);
                this.messageButton.setEnabled(true);
            }
            this.placeGlyph.setVisibility(
                    places || events || land || classifieds
                            ? 0 : 8);
            this.placeGlyph.setText(events ? "\u2605"
                    : classifieds ? "\u2630" : "\u2316");

            ChatterNameRetriever retriever = this.chatterNameRetriever;
            if (retriever != null) {
                retriever.dispose();
            }
            this.chatterNameRetriever = null;
            UUID itemUUID = result.getItemUUID();
            if (groups && itemUUID != null) {
                this.userPicView.setChatterID(ChatterID.INSTANCE.getGroupChatterID(agentUUID, itemUUID), itemName);
                this.userPicView.setVisibility(0);
            } else if (people && itemUUID != null) {
                ChatterID.ChatterIDUser userChatterID = ChatterID.INSTANCE.getUserChatterID(agentUUID, itemUUID);
                this.userPicView.setChatterID(userChatterID, itemName);
                this.userPicView.setVisibility(0);
                ChatterNameRetriever nameRetriever = new ChatterNameRetriever(userChatterID, this, UIThreadExecutor.INSTANCE.getInstance(), false);
                this.chatterNameRetriever = nameRetriever;
                nameRetriever.subscribe();
            } else {
                // places/events: themed glyph in the pic
                // slot so rows align with people/groups
                this.userPicView.setChatterID(null, null);
                this.userPicView.setVisibility(8);
            }
        }

        @Override
        public void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
            String resolvedName;
            Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
            if (Intrinsics.areEqual(chatterNameRetriever, this.chatterNameRetriever) && (resolvedName = chatterNameRetriever.getResolvedName()) != null) {
                // legacy name moves to the subtitle so the
                // row does not change height on resolve
                String legacy = this.searchGridResult != null
                        ? this.searchGridResult.getItemName() : null;
                this.resultItemName.setText(resolvedName);
                if (legacy != null
                        && !legacy.equals(resolvedName)
                        && this.resultItemSubtitle.getText()
                                .length() == 0) {
                    this.resultItemSubtitle.setText(legacy);
                    this.resultItemSubtitle.setVisibility(0);
                }
            }
        }

        @Override
        public void onClick(View view) {
            Intrinsics.checkNotNullParameter(view, "view");
            SearchGridResult result = this.searchGridResult;
            if (result != null && onSearchResultClickListener != null) {
                onSearchResultClickListener.onSearchResultClicked(result);
            }
        }

        public final void onRecycled$app_debug() {
            this.userPicView.setChatterID(null, null);
            ChatterNameRetriever retriever = this.chatterNameRetriever;
            if (retriever != null) {
                retriever.dispose();
            }
            this.chatterNameRetriever = null;
            this.searchGridResult = null;
        }
    }

    @Override
    public int getItemCount() {
        if (this.isLoading) {
            return this.skeletonCount;
        }
        return this.data.size() + (this.hasMore ? 1 : 0);
    }

    @Override
    public int getItemViewType(int position) {
        if (this.isLoading) {
            return VIEW_TYPE_SKELETON;
        }
        return position >= this.data.size()
                ? VIEW_TYPE_LOAD_MORE : VIEW_TYPE_ITEM;
    }

    @Override
    public long getItemId(int position) {
        if (this.isLoading) {
            return (-100) - ((long) position);
        }
        if (position < 0 || position >= this.data.size()) {
            return -2L;
        }
        SearchGridResult row = this.data.get(position);
        if (row == null) {
            return -1L;
        }
        if (row.getEventId() != 0) {
            return 1000000000L + row.getEventId();
        }
        Long id = row.getId();
        return id != null ? id.longValue()
                : (row.getItemUUID() != null
                        ? row.getItemUUID().hashCode() : -1L);
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        Intrinsics.checkNotNullParameter(holder, "holder");
        if (holder instanceof SkeletonViewHolder) {
            ((SkeletonViewHolder) holder).bindSkeleton();
            return;
        }
        if (holder instanceof LoadMoreViewHolder) {
            return;
        }
        if (position < 0 || position >= this.data.size()) {
            return;
        }
        ((SearchViewHolder) holder).bindToData$app_debug(
                this.data.get(position));
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        if (viewType == VIEW_TYPE_LOAD_MORE) {
            View view = this.inflater.inflate(
                    R.layout.search_load_more_item, parent, false);
            return new LoadMoreViewHolder(view);
        }
        View view = this.inflater.inflate(
                R.layout.search_result_item, parent, false);
        Intrinsics.checkNotNull(view);
        return viewType == VIEW_TYPE_SKELETON
                ? new SkeletonViewHolder(view)
                : new SearchViewHolder(view);
    }

    @Override
    public void onViewRecycled(RecyclerView.ViewHolder holder) {
        Intrinsics.checkNotNullParameter(holder, "holder");
        if (holder instanceof SearchViewHolder) {
            ((SearchViewHolder) holder).onRecycled$app_debug();
        }
    }
}
