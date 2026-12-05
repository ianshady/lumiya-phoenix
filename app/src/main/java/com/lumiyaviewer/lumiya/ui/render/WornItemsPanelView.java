package com.lumiyaviewer.lumiya.ui.render;

import android.app.AlertDialog;
import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;
import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.outfits.CurrentOutfitAdapter;
import com.lumiyaviewer.lumiya.ui.outfits.WornItemRemover;

/**
 * Floating in-world panel listing the agent's currently worn items
 * (wearables + attachments), opened from the object panel's Inventory button
 * after long-pressing your own avatar. Follows the world view's existing
 * panel idiom (Chat/Gesture/Volume panels): a view declared in
 * world_view.xml, hidden by default, toggled by the activity.
 *
 * The list is the app's own COF state: it subscribes to
 * UserManager.wornItems() - the same pool CurrentOutfitFragment uses - and
 * renders rows with the outfit UI's own CurrentOutfitAdapter, so the list
 * refreshes by itself when the worn set changes (including right after a
 * removal round-trips through the simulator).
 *
 * Touching an item asks for confirmation; Yes removes it through
 * WornItemRemover, which dispatches to the same SLAvatarAppearance entry
 * points the regular outfit menus use (DetachItem for attachments,
 * TakeItemOff for wearables). Items with no removable path (body parts,
 * locked/RLV-restricted items) are listed but their dialog explains they
 * can't be removed here. Closing the panel changes nothing.
 */
public class WornItemsPanelView extends FrameLayout {

    private final CurrentOutfitAdapter adapter;
    private final ListView listView;
    private final TextView emptyView;
    private final SubscriptionData<SubscriptionSingleKey, ImmutableList<SLAvatarAppearance.WornItem>> wornItems;
    private UserManager userManager;
    private boolean subscribed;

    public WornItemsPanelView(Context context) {
        this(context, null, 0);
    }

    public WornItemsPanelView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public WornItemsPanelView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        LayoutInflater.from(context).inflate(R.layout.worn_items_panel, this, true);
        this.listView = (ListView) findViewById(R.id.worn_items_list);
        this.emptyView = (TextView) findViewById(R.id.worn_items_empty);
        this.adapter = new CurrentOutfitAdapter(context);
        this.listView.setAdapter(this.adapter);
        this.listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                onWornItemClicked(position);
            }
        });
        findViewById(R.id.worn_items_close_button).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                hidePanel();
            }
        });
        this.wornItems = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData<ImmutableList<SLAvatarAppearance.WornItem>>() {
            @Override
            public void onData(ImmutableList<SLAvatarAppearance.WornItem> data) {
                refresh();
            }
        });
    }

    public void setUserManager(UserManager userManager) {
        if (this.userManager == userManager) {
            return;
        }
        unsubscribeAll();
        this.userManager = userManager;
        if (getVisibility() == VISIBLE) {
            subscribeAll();
            refresh();
        }
    }

    public void showPanel() {
        setVisibility(VISIBLE);
        subscribeAll();
        refresh();
    }

    public void hidePanel() {
        setVisibility(GONE);
        unsubscribeAll();
    }

    private void subscribeAll() {
        if (this.subscribed || this.userManager == null) {
            return;
        }
        this.wornItems.subscribe(this.userManager.wornItems(), SubscriptionSingleKey.Value);
        this.subscribed = true;
    }

    private void unsubscribeAll() {
        if (!this.subscribed) {
            return;
        }
        this.wornItems.unsubscribe();
        this.subscribed = false;
    }

    private SLAvatarAppearance currentAppearance() {
        SLAgentCircuit circuit = this.userManager != null ? this.userManager.getActiveAgentCircuit() : null;
        if (circuit == null || circuit.getModules() == null) {
            return null;
        }
        return circuit.getModules().getAvatarAppearance();
    }

    private void refresh() {
        this.adapter.setAvatarAppearance(currentAppearance());
        ImmutableList<SLAvatarAppearance.WornItem> data = this.wornItems.getData();
        this.adapter.setData(data != null ? data : ImmutableList.<SLAvatarAppearance.WornItem>of());
        boolean empty = data == null || data.isEmpty();
        this.emptyView.setVisibility(empty ? VISIBLE : GONE);
        this.listView.setVisibility(empty ? GONE : VISIBLE);
    }

    private void onWornItemClicked(int position) {
        SLAvatarAppearance.WornItem item = this.adapter.getItem(position);
        if (item == null) {
            return;
        }
        Context context = getContext();
        SLAvatarAppearance appearance = currentAppearance();
        if (appearance == null) {
            new AlertDialog.Builder(context)
                    .setMessage(R.string.worn_not_removable_restricted)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }
        final WornItemRemover.Actions actions = WornItemRemover.forAppearance(appearance);
        WornItemRemover.Decision decision = WornItemRemover.decide(actions, item);
        if (decision == WornItemRemover.Decision.NOT_REMOVABLE_BODY_PART) {
            new AlertDialog.Builder(context)
                    .setMessage(R.string.worn_not_removable_body_part)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }
        if (decision == WornItemRemover.Decision.NOT_REMOVABLE_RESTRICTED) {
            new AlertDialog.Builder(context)
                    .setMessage(R.string.worn_not_removable_restricted)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }
        final SLAvatarAppearance.WornItem target = item;
        new AlertDialog.Builder(context)
                .setMessage(context.getString(R.string.worn_remove_confirm_format, item.getNameValue()))
                .setPositiveButton(android.R.string.yes, (dialog, which) -> {
                    WornItemRemover.remove(actions, target);
                    refresh();
                })
                .setNegativeButton(android.R.string.no, null)
                .show();
    }
}
