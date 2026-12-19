package com.lumiyaviewer.lumiya.ui.search;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.util.Linkify;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.messages.ClassifiedInfoReply;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.profiles.UserProfileFragment;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle;
import com.lumiyaviewer.lumiya.ui.common.ImageAssetView;
import com.lumiyaviewer.lumiya.ui.common.ReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.TeleportProgressDialog;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.UUID;

/**
 * Build 9.63: classified detail page, modelled on
 * EventInfoFragment. Data via ClassifiedInfoRequest/
 * Reply (snapshot, category, desc, sim/parcel,
 * PosGlobal, listing price, creator); Teleport
 * confirms naming the classified, Parcel opens the
 * parcel page, creator name opens the profile.
 */
public class ClassifiedInfoFragment extends FragmentWithTitle
        implements ReloadableFragment,
        LoadableMonitor.OnLoadableDataChangedListener,
        ChatterNameRetriever.OnChatterNameUpdated {

    private static final String CLASSIFIED_ID_KEY =
            "classifiedID";
    private static final String CLASSIFIED_NAME_KEY =
            "classifiedName";

    /** Firestorm classified categories, index = id. */
    public static final String[] CATEGORY_NAMES = {
            "Any category", "Shopping", "Land Rental",
            "Property Rental", "Special Attraction",
            "New Products", "Employment", "Wanted",
            "Service", "Personal"};

    public static String categoryName(int category) {
        return category >= 0
                && category < CATEGORY_NAMES.length
                ? CATEGORY_NAMES[category] : "";
    }

    private final SubscriptionData<UUID, ClassifiedInfoReply>
            classifiedInfoReply = new SubscriptionData<>(
                    UIThreadExecutor.INSTANCE.getInstance(),
                    null, null, 6, null);
    private final LoadableMonitor loadableMonitor =
            new LoadableMonitor(this.classifiedInfoReply)
                    .withDataChangedListener(this);
    private ImageAssetView imageView;
    private TextView nameView;
    private TextView metaView;
    private TextView locationView;
    private TextView priceView;
    private TextView creatorView;
    private TextView descView;
    private Button teleportButton;
    private Button parcelButton;
    private ChatterNameRetriever creatorRetriever;

    public static Bundle makeSelection(UUID agentId,
            UUID classifiedId, String classifiedName) {
        Bundle bundle = new Bundle();
        ActivityUtils.setActiveAgentID(bundle, agentId);
        bundle.putSerializable(CLASSIFIED_ID_KEY,
                classifiedId);
        bundle.putString(CLASSIFIED_NAME_KEY,
                classifiedName);
        return bundle;
    }

    private UUID classifiedId() {
        Bundle arguments = getArguments();
        Object value = arguments != null
                ? arguments.getSerializable(CLASSIFIED_ID_KEY)
                : null;
        return value instanceof UUID ? (UUID) value : null;
    }

    @Override
    public void setFragmentArgs(Intent intent, Bundle bundle) {
        if (bundle == null) {
            return;
        }
        Bundle args = getArguments();
        if (args != null) {
            args.putAll(bundle);
        } else {
            setArguments(bundle);
        }
        if (getFragmentStarted()) {
            showClassifiedInfo();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        showClassifiedInfo();
    }

    @Override
    public void onStop() {
        this.loadableMonitor.unsubscribeAll();
        if (this.creatorRetriever != null) {
            this.creatorRetriever.dispose();
            this.creatorRetriever = null;
        }
        super.onStop();
    }

    private void showClassifiedInfo() {
        UserManager userManager =
                ActivityUtils.getUserManager(getArguments());
        UUID id = classifiedId();
        if (userManager == null || id == null) {
            return;
        }
        this.classifiedInfoReply.subscribe(
                userManager.getSearchManager()
                        .classifiedInfo(), id);
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
            ViewGroup container, Bundle savedInstanceState) {
        super.onCreateView(inflater, container,
                savedInstanceState);
        View root = inflater.inflate(
                R.layout.classified_info_fragment,
                container, false);
        this.imageView = root.findViewById(
                R.id.classified_details_image);
        this.nameView = root.findViewById(
                R.id.classified_details_name);
        this.metaView = root.findViewById(
                R.id.classified_details_meta);
        this.locationView = root.findViewById(
                R.id.classified_details_location);
        this.priceView = root.findViewById(
                R.id.classified_details_price);
        this.creatorView = root.findViewById(
                R.id.classified_details_creator);
        this.descView = root.findViewById(
                R.id.classified_details_desc);
        this.teleportButton = root.findViewById(
                R.id.classified_teleport_button);
        this.parcelButton = root.findViewById(
                R.id.classified_parcel_button);
        Bundle arguments = getArguments();
        String name = arguments != null
                ? arguments.getString(CLASSIFIED_NAME_KEY)
                : null;
        if (name != null) {
            setTitle(name, null);
            this.nameView.setText(name);
        }
        this.teleportButton.setEnabled(false);
        this.parcelButton.setEnabled(false);
        this.teleportButton.setOnClickListener(
                v -> onTeleportClicked());
        this.parcelButton.setOnClickListener(
                v -> onParcelClicked());
        this.creatorView.setOnClickListener(
                v -> onCreatorClicked());
        return root;
    }

    @Override
    public void onDestroyView() {
        this.imageView = null;
        this.nameView = null;
        this.metaView = null;
        this.locationView = null;
        this.priceView = null;
        this.creatorView = null;
        this.descView = null;
        this.teleportButton = null;
        this.parcelButton = null;
        super.onDestroyView();
    }

    @Override
    public void onLoadableDataChanged() {
        ClassifiedInfoReply data =
                this.classifiedInfoReply.getData();
        if (data == null || this.nameView == null) {
            return;
        }
        ClassifiedInfoReply.Data info = data.Data_Field;
        String name = SLMessage.INSTANCE
                .stringFromVariableOEM(info.Name);
        setTitle(name, null);
        this.nameView.setText(name);
        if (info.SnapshotID != null
                && !UUIDPool.ZeroUUID.equals(info.SnapshotID)) {
            this.imageView.setVisibility(0);
            this.imageView.setAssetID(info.SnapshotID);
        } else {
            this.imageView.setVisibility(8);
        }
        this.metaView.setText(categoryName(info.Category));
        this.metaView.setVisibility(
                com.lumiyaviewer.lumiya.ui.common
                        .ProfileCards.visibility(
                        !com.lumiyaviewer.lumiya.ui.common
                                .ProfileCards.isBlank(
                                categoryName(
                                        info.Category))));
        String sim = SLMessage.INSTANCE
                .stringFromVariableOEM(info.SimName);
        String parcel = SLMessage.INSTANCE
                .stringFromVariableOEM(info.ParcelName);
        String location = sim != null ? sim.trim() : "";
        if (parcel != null && !parcel.trim().isEmpty()) {
            location = location.isEmpty() ? parcel.trim()
                    : location + " · " + parcel.trim();
        }
        this.locationView.setText(location);
        this.locationView.setVisibility(
                com.lumiyaviewer.lumiya.ui.common
                        .ProfileCards.visibility(
                        !com.lumiyaviewer.lumiya.ui.common
                                .ProfileCards.isBlank(
                                        location)));
        this.priceView.setText(getString(
                R.string.search_classified_price_format,
                Integer.valueOf(info.PriceForListing)));
        String desc = SLMessage.INSTANCE
                .stringFromVariableOEM(info.Desc);
        /* BUILD 9.69: empty description row hides
         * instead of "(No description)". */
        this.descView.setVisibility(
                com.lumiyaviewer.lumiya.ui.common
                        .ProfileCards.visibility(
                        com.lumiyaviewer.lumiya.ui.common
                                .ProfileCards
                                .textCardVisible(desc)));
        this.descView.setText(desc != null
                ? desc.trim() : "");
        Linkify.addLinks(this.descView, Linkify.WEB_URLS);
        boolean hasPos = info.PosGlobal != null
                && (info.PosGlobal.x != 0
                        || info.PosGlobal.y != 0);
        this.teleportButton.setEnabled(hasPos);
        this.parcelButton.setEnabled(info.ParcelID != null
                && !UUIDPool.ZeroUUID.equals(info.ParcelID));
        resolveCreator(info.CreatorID);
    }

    private void resolveCreator(UUID creatorId) {
        if (creatorId == null
                || UUIDPool.ZeroUUID.equals(creatorId)
                || this.creatorView == null) {
            if (this.creatorView != null) {
                this.creatorView.setVisibility(8);
            }
            return;
        }
        this.creatorView.setVisibility(0);
        UUID agentId =
                ActivityUtils.getActiveAgentID(getArguments());
        if (agentId == null) {
            return;
        }
        if (this.creatorRetriever != null) {
            this.creatorRetriever.dispose();
        }
        ChatterID.ChatterIDUser chatterID = ChatterID.INSTANCE
                .getUserChatterID(agentId, creatorId);
        this.creatorRetriever = new ChatterNameRetriever(
                chatterID, this,
                UIThreadExecutor.INSTANCE.getInstance(),
                false);
        this.creatorRetriever.subscribe();
    }

    @Override
    public void onChatterNameUpdated(
            ChatterNameRetriever retriever) {
        if (retriever == this.creatorRetriever
                && this.creatorView != null
                && retriever.getResolvedName() != null) {
            this.creatorView.setText(
                    retriever.getResolvedName());
        }
    }

    private void onCreatorClicked() {
        ClassifiedInfoReply data =
                this.classifiedInfoReply.getData();
        FragmentActivity activity = getActivity();
        UUID agentId =
                ActivityUtils.getActiveAgentID(getArguments());
        if (data == null || activity == null
                || agentId == null
                || data.Data_Field.CreatorID == null
                || UUIDPool.ZeroUUID.equals(
                        data.Data_Field.CreatorID)) {
            return;
        }
        DetailsActivity.INSTANCE.showEmbeddedDetails(activity,
                UserProfileFragment.class,
                UserProfileFragment.INSTANCE.makeSelection(
                        ChatterID.INSTANCE.getUserChatterID(
                                agentId,
                                data.Data_Field.CreatorID)));
    }

    private void onParcelClicked() {
        ClassifiedInfoReply data =
                this.classifiedInfoReply.getData();
        FragmentActivity activity = getActivity();
        UUID agentId =
                ActivityUtils.getActiveAgentID(getArguments());
        if (data == null || activity == null
                || agentId == null
                || data.Data_Field.ParcelID == null
                || UUIDPool.ZeroUUID.equals(
                        data.Data_Field.ParcelID)) {
            return;
        }
        DetailsActivity.INSTANCE.showEmbeddedDetails(activity,
                ParcelInfoFragment.class,
                ParcelInfoFragment.INSTANCE.makeSelection(
                        agentId, data.Data_Field.ParcelID));
    }

    private void onTeleportClicked() {
        final UserManager userManager =
                ActivityUtils.getUserManager(getArguments());
        ClassifiedInfoReply data =
                this.classifiedInfoReply.getData();
        final FragmentActivity activity = getActivity();
        if (data == null || userManager == null
                || activity == null
                || data.Data_Field.PosGlobal == null) {
            return;
        }
        final LLVector3 pos = new LLVector3(
                (float) data.Data_Field.PosGlobal.x,
                (float) data.Data_Field.PosGlobal.y,
                (float) data.Data_Field.PosGlobal.z);
        String name = SLMessage.INSTANCE
                .stringFromVariableOEM(data.Data_Field.Name);
        new AlertDialog.Builder(activity)
                .setMessage(getString(
                        R.string.search_teleport_confirm_format,
                        name != null ? name.trim() : ""))
                .setCancelable(true)
                .setPositiveButton("Yes", (dialog, which) -> {
                    dialog.dismiss();
                    SLAgentCircuit circuit = userManager
                            .getActiveAgentCircuit();
                    if (circuit != null) {
                        new TeleportProgressDialog(activity,
                                userManager,
                                R.string.teleporting_progress_message)
                                .show();
                        circuit.TeleportToGlobalPosition(pos);
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }
}
