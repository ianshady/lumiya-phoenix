package com.lumiyaviewer.lumiya.ui.search;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.FragmentActivity;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.messages.EventInfoReply;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle;
import com.lumiyaviewer.lumiya.ui.common.ReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.TeleportProgressDialog;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import java.text.DateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * Build 9.58: event detail page, modelled on
 * ParcelInfoFragment. Data via the existing
 * EventInfoRequest/EventInfoReply messages (GlobalPos,
 * SimName, DateUTC, Duration, Cover, Category, Desc,
 * EventFlags already parsed); Teleport reuses the
 * parcel confirm -> TeleportToGlobalPosition pattern;
 * Remind me sends EventNotificationAddRequest through
 * SLSearch. Firestorm legacy events panel parity.
 */
public class EventInfoFragment extends FragmentWithTitle
        implements ReloadableFragment,
        LoadableMonitor.OnLoadableDataChangedListener {

    private static final String EVENT_ID_KEY = "eventID";
    private static final String EVENT_NAME_KEY = "eventName";

    private final SubscriptionData<Integer, EventInfoReply>
            eventInfoReply = new SubscriptionData<>(
                    UIThreadExecutor.INSTANCE.getInstance(),
                    null, null, 6, null);
    private final LoadableMonitor loadableMonitor =
            new LoadableMonitor(this.eventInfoReply)
                    .withDataChangedListener(this);
    private TextView nameView;
    private TextView dateView;
    private TextView metaView;
    private TextView locationView;
    private TextView coverView;
    private TextView descView;
    private Button teleportButton;
    private Button remindButton;

    public static Bundle makeSelection(UUID agentId, int eventId,
            String eventName) {
        Bundle bundle = new Bundle();
        ActivityUtils.setActiveAgentID(bundle, agentId);
        bundle.putInt(EVENT_ID_KEY, eventId);
        bundle.putString(EVENT_NAME_KEY, eventName);
        return bundle;
    }

    /** Event maturity from EventFlags (Firestorm
     * EVENT_FLAG_MATURE / EVENT_FLAG_ADULT bits;
     * neither = General). */
    public static String maturityLabel(int eventFlags) {
        if ((eventFlags & 2) != 0) {
            return "Adult";
        }
        if ((eventFlags & 1) != 0) {
            return "Moderate";
        }
        return "General";
    }

    private int eventId() {
        Bundle arguments = getArguments();
        return arguments != null
                ? arguments.getInt(EVENT_ID_KEY, 0) : 0;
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
            showEventInfo();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        showEventInfo();
    }

    @Override
    public void onStop() {
        this.loadableMonitor.unsubscribeAll();
        super.onStop();
    }

    private void showEventInfo() {
        UserManager userManager =
                ActivityUtils.getUserManager(getArguments());
        int id = eventId();
        if (userManager == null || id == 0) {
            return;
        }
        this.eventInfoReply.subscribe(
                userManager.getSearchManager().eventInfo(),
                Integer.valueOf(id));
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
            ViewGroup container, Bundle savedInstanceState) {
        super.onCreateView(inflater, container,
                savedInstanceState);
        View root = inflater.inflate(R.layout.event_info,
                container, false);
        this.nameView = root.findViewById(
                R.id.event_details_name);
        this.dateView = root.findViewById(
                R.id.event_details_date);
        this.metaView = root.findViewById(
                R.id.event_details_meta);
        this.locationView = root.findViewById(
                R.id.event_details_location);
        this.coverView = root.findViewById(
                R.id.event_details_cover);
        this.descView = root.findViewById(
                R.id.event_details_desc);
        this.teleportButton = root.findViewById(
                R.id.event_teleport_button);
        this.remindButton = root.findViewById(
                R.id.event_remind_button);
        Bundle arguments = getArguments();
        String name = arguments != null
                ? arguments.getString(EVENT_NAME_KEY) : null;
        if (name != null) {
            setTitle(name, null);
            this.nameView.setText(name);
        }
        this.teleportButton.setOnClickListener(
                v -> onTeleportClicked());
        this.remindButton.setOnClickListener(
                v -> onRemindClicked());
        return root;
    }

    @Override
    public void onDestroyView() {
        this.nameView = null;
        this.dateView = null;
        this.metaView = null;
        this.locationView = null;
        this.coverView = null;
        this.descView = null;
        this.teleportButton = null;
        this.remindButton = null;
        super.onDestroyView();
    }

    @Override
    public void onLoadableDataChanged() {
        EventInfoReply data = this.eventInfoReply.getData();
        if (data == null || this.nameView == null) {
            return;
        }
        EventInfoReply.EventData event = data.EventData_Field;
        String name = SLMessage.INSTANCE
                .stringFromVariableOEM(event.Name);
        setTitle(name, null);
        this.nameView.setText(name);
        if (event.DateUTC > 0) {
            String when = DateFormat.getDateTimeInstance(
                    DateFormat.MEDIUM, DateFormat.SHORT)
                    .format(new Date(event.DateUTC * 1000L));
            if (event.Duration > 0) {
                when += " (" + (event.Duration / 60) + ":"
                        + String.format("%02d",
                                event.Duration % 60) + ")";
            }
            this.dateView.setText(when);
        } else {
            this.dateView.setText(SLMessage.INSTANCE
                    .stringFromVariableOEM(event.Date));
        }
        String category = SLMessage.INSTANCE
                .stringFromVariableOEM(event.Category);
        String meta = maturityLabel(event.EventFlags);
        if (category != null && !category.trim().isEmpty()) {
            meta = category.trim() + " · " + meta;
        }
        String creator = SLMessage.INSTANCE
                .stringFromVariableOEM(event.Creator);
        if (creator != null && !creator.trim().isEmpty()) {
            meta += " · " + creator.trim();
        }
        this.metaView.setText(meta);
        String sim = SLMessage.INSTANCE
                .stringFromVariableOEM(event.SimName);
        if (event.GlobalPos != null) {
            long regionX = Math.round(event.GlobalPos.x) % 256;
            long regionY = Math.round(event.GlobalPos.y) % 256;
            long regionZ = Math.round(event.GlobalPos.z);
            this.locationView.setText(sim + " (" + regionX
                    + ", " + regionY + ", " + regionZ + ")");
        } else {
            this.locationView.setText(sim);
        }
        this.coverView.setText(event.Cover > 0
                ? getString(R.string.search_event_cover_format,
                        Integer.valueOf(event.Amount > 0
                                ? event.Amount : event.Cover))
                : getString(R.string.search_event_no_cover));
        String desc = SLMessage.INSTANCE
                .stringFromVariableOEM(event.Desc);
        if (Strings.isNullOrEmpty(desc)) {
            desc = getString(R.string.asset_no_description);
        }
        this.descView.setText(desc.trim());
    }

    private void onTeleportClicked() {
        final UserManager userManager =
                ActivityUtils.getUserManager(getArguments());
        EventInfoReply data = this.eventInfoReply.getData();
        final FragmentActivity activity = getActivity();
        if (data == null || userManager == null
                || activity == null
                || data.EventData_Field.GlobalPos == null) {
            return;
        }
        final LLVector3 pos = new LLVector3(
                (float) data.EventData_Field.GlobalPos.x,
                (float) data.EventData_Field.GlobalPos.y,
                (float) data.EventData_Field.GlobalPos.z);
        new AlertDialog.Builder(activity)
                .setMessage(getString(
                        R.string.search_event_teleport_confirm))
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

    private void onRemindClicked() {
        UserManager userManager =
                ActivityUtils.getUserManager(getArguments());
        int id = eventId();
        if (userManager == null || id == 0) {
            return;
        }
        SLAgentCircuit circuit =
                userManager.getActiveAgentCircuit();
        if (circuit == null || circuit.getModules() == null) {
            return;
        }
        circuit.getModules().getGridSearch()
                .RequestEventReminder(id);
        Toast.makeText(getContext(),
                R.string.search_event_reminder_set,
                Toast.LENGTH_SHORT).show();
        if (this.remindButton != null) {
            this.remindButton.setEnabled(false);
        }
    }
}
