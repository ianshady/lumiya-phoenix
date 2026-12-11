package com.lumiyaviewer.lumiya.ui.chat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;
import com.lumiyaviewer.lumiya.dao.Friend;
import com.lumiyaviewer.lumiya.dao.UserName;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ConferenceSessions;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.contacts.ChatFragmentActivityFactory;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * BUILD 9.8-diag: programmatic conference UI (resources are
 * frozen, so no new layouts/strings). The participant picker is
 * a multi-choice dialog over the friends list -- the same
 * FriendDao/UserNameDao data the contacts friends tab shows.
 */
public final class ConferencePicker {

    public interface OnPicked {
        void onPicked(List<UUID> selected);
    }

    // BUILD 9.9-diag: one retained name request per person.
    // displayName runs for every picker/roster row on every
    // open; subscribing anew each time (and discarding the
    // Subscription) accumulated unbounded pool entries.
    private static final Set<UUID> NAME_REQUESTED =
            Collections.synchronizedSet(new HashSet<UUID>());

    private ConferencePicker() {
    }

    public static String displayName(UserManager userManager, UUID uuid) {
        if (userManager != null) {
            UserName userName = userManager.getDaoSession().getUserNameDao().load(uuid);
            if (userName != null) {
                if (userName.getDisplayName() != null
                        && userName.getDisplayName().length() > 0) {
                    return userName.getDisplayName();
                }
                if (userName.getUserName() != null
                        && userName.getUserName().length() > 0) {
                    return userName.getUserName();
                }
            }
            // Ask for the name once; a later open will show it.
            if (userName == null && NAME_REQUESTED.add(uuid)) {
                userManager.getUserNames().subscribe(uuid,
                        com.lumiyaviewer.lumiya.react.UIThreadExecutor.INSTANCE.getInstance(),
                        new com.lumiyaviewer.lumiya.react.Subscription.OnData() {
                            @Override
                            public void onData(Object obj) {
                            }
                        });
            }
        }
        return uuid.toString().substring(0, 8);
    }

    /** One picker row: a friend, presence, and search text. */
    public static final class PickerRow {
        public final UUID uuid;
        public final String label;
        public final String searchText;
        public final boolean online;

        public PickerRow(UUID uuid, String label, String searchText,
                boolean online) {
            this.uuid = uuid;
            this.label = label;
            this.searchText = searchText != null
                    ? searchText.toLowerCase(Locale.ROOT) : "";
            this.online = online;
        }
    }

    /** Online friends first, alphabetical within each group. */
    public static void sortPickerRows(List<PickerRow> rows) {
        Collections.sort(rows, new Comparator<PickerRow>() {
            @Override
            public int compare(PickerRow a, PickerRow b) {
                if (a.online != b.online) {
                    return a.online ? -1 : 1;
                }
                int byLabel = a.label.compareToIgnoreCase(b.label);
                return byLabel != 0 ? byLabel
                        : a.uuid.toString().compareTo(b.uuid.toString());
            }
        });
    }

    /** Filter-as-you-type over display + user names. */
    public static List<PickerRow> filterPickerRows(
            List<PickerRow> rows, String query) {
        String needle = query != null
                ? query.trim().toLowerCase(Locale.ROOT) : "";
        List<PickerRow> visible = new ArrayList<>();
        for (PickerRow row : rows) {
            if (needle.length() == 0 || row.searchText.contains(needle)) {
                visible.add(row);
            }
        }
        return visible;
    }

    private static String searchText(UserManager userManager, UUID uuid,
            String label) {
        StringBuilder sb = new StringBuilder(label);
        UserName userName =
                userManager.getDaoSession().getUserNameDao().load(uuid);
        if (userName != null) {
            if (userName.getDisplayName() != null) {
                sb.append(' ').append(userName.getDisplayName());
            }
            if (userName.getUserName() != null) {
                sb.append(' ').append(userName.getUserName());
            }
        }
        return sb.toString();
    }

    /**
     * Multi-choice friends picker with search. Online friends
     * first (Friend.isOnline, the presence Phoenix tracks),
     * alphabetical within each group; selections survive
     * filtering. {@code exclude} holds people already in the
     * chat (and ourselves); they are not offered. People
     * search beyond friends is not wired: the AvatarPickerSearch
     * capability name exists in SLCaps but Phoenix has no
     * request/response handling for it.
     */
    public static void pickParticipants(Context context, UserManager userManager,
            String title, Collection<UUID> exclude, final OnPicked onPicked) {
        Set<UUID> excluded = new HashSet<>();
        if (exclude != null) {
            excluded.addAll(exclude);
        }
        excluded.add(userManager.getUserID());
        List<Friend> friends = userManager.getDaoSession().getFriendDao().loadAll();
        final List<PickerRow> rows = new ArrayList<>();
        int onlineCount = 0;
        for (Friend friend : friends) {
            UUID uuid = friend.getUuid();
            if (uuid == null || excluded.contains(uuid)) {
                continue;
            }
            String label = displayName(userManager, uuid);
            rows.add(new PickerRow(uuid, label,
                    searchText(userManager, uuid, label), friend.isOnline));
            if (friend.isOnline) {
                onlineCount++;
            }
        }
        sortPickerRows(rows);
        if (rows.isEmpty()) {
            Toast.makeText(context, "No friends available to add", Toast.LENGTH_SHORT).show();
            return;
        }

        final Set<UUID> selected = new HashSet<>();
        final List<PickerRow> visible = new ArrayList<>(rows);
        final List<String> labels = new ArrayList<>();
        for (PickerRow row : visible) {
            labels.add(row.online ? "\u25CF " + row.label : row.label);
        }
        final ArrayAdapter<String> adapter = new ArrayAdapter<>(context,
                android.R.layout.simple_list_item_multiple_choice, labels);
        final ListView listView = new ListView(context);
        listView.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view,
                    int position, long id) {
                PickerRow row = visible.get(position);
                if (listView.isItemChecked(position)) {
                    selected.add(row.uuid);
                } else {
                    selected.remove(row.uuid);
                }
            }
        });

        EditText search = new EditText(context);
        search.setHint("Search friends");
        search.setSingleLine(true);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                    int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                    int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // Bounded: one pass over the friends list with
                // pre-lowercased search text.
                List<PickerRow> filtered =
                        filterPickerRows(rows, editable.toString());
                visible.clear();
                visible.addAll(filtered);
                labels.clear();
                for (PickerRow row : visible) {
                    labels.add(row.online ? "\u25CF " + row.label : row.label);
                }
                adapter.notifyDataSetChanged();
                for (int i = 0; i < visible.size(); i++) {
                    listView.setItemChecked(i,
                            selected.contains(visible.get(i).uuid));
                }
            }
        });

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.addView(search);
        layout.addView(listView);
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setView(layout)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        List<UUID> picked = new ArrayList<>();
                        for (PickerRow row : rows) {
                            if (selected.contains(row.uuid)) {
                                picked.add(row.uuid);
                            }
                        }
                        onPicked.onPicked(picked);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /** Roster dialog for a conference chat. */
    public static void showParticipants(Context context, UserManager userManager,
            UUID sessionID) {
        List<UUID> roster = ConferenceSessions.roster(userManager.getUserID(), sessionID);
        List<String> labels = new ArrayList<>();
        for (UUID participant : roster) {
            String name = displayName(userManager, participant);
            if (participant.equals(userManager.getUserID())) {
                name = name + " (you)";
            }
            labels.add(name);
        }
        if (labels.isEmpty()) {
            labels.add("Participant list not received yet");
        }
        new AlertDialog.Builder(context)
                .setTitle("Participants (" + roster.size() + ")")
                .setItems(labels.toArray(new CharSequence[0]), null)
                .setPositiveButton("OK", null)
                .show();
    }

    /**
     * Start a conference and open its chat once the server
     * confirms the real session id (ChatterBoxSessionStartReply
     * re-keys the registry and fires the listener). If no reply
     * lands, the chat still appears in the active list when it
     * does; the listener gives up after 30 s.
     */
    public static void startAndOpen(final Activity activity,
            final UserManager userManager, List<UUID> participants) {
        SLAgentCircuit circuit = userManager.getActiveAgentCircuit();
        if (circuit == null) {
            Toast.makeText(activity, "Not connected", Toast.LENGTH_SHORT).show();
            return;
        }
        final UUID agentUUID = userManager.getUserID();
        final UUID tempSessionID = circuit.startConferenceChat(participants);
        Toast.makeText(activity, "Starting group chat…", Toast.LENGTH_SHORT).show();
        final WeakReference<Activity> activityRef = new WeakReference<>(activity);
        final Handler handler = new Handler(Looper.getMainLooper());
        final ConferenceSessions.Listener[] listenerHolder =
                new ConferenceSessions.Listener[1];
        listenerHolder[0] = new ConferenceSessions.Listener() {
            @Override
            public void onConferenceChanged(UUID agent, final UUID session) {
                if (!agentUUID.equals(agent) || session.equals(tempSessionID)) {
                    return;
                }
                ConferenceSessions.Session state = ConferenceSessions.get(agent, session);
                if (state == null || !state.joined) {
                    return;
                }
                ConferenceSessions.removeListener(listenerHolder[0]);
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        Activity act = activityRef.get();
                        if (act == null || act.isFinishing()) {
                            return;
                        }
                        DetailsActivity.INSTANCE.showDetails(act,
                                ChatFragmentActivityFactory.INSTANCE.getInstance(),
                                ChatFragment.INSTANCE.makeSelection(
                                        ChatterID.INSTANCE.getConferenceChatterID(
                                                agentUUID, session)));
                    }
                });
            }
        };
        ConferenceSessions.addListener(listenerHolder[0]);
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                ConferenceSessions.removeListener(listenerHolder[0]);
            }
        }, 30000L);
    }
}
