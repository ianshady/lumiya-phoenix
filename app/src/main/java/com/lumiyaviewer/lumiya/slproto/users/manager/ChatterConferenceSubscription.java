package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;

/**
 * BUILD 9.8-diag: active-list row for a conference chat,
 * mirroring ChatterGroupSubscription. The display name comes
 * from ChatterNameRetriever's conference branch (session name /
 * roster names from the ConferenceSessions registry).
 */
public class ChatterConferenceSubscription extends ChatterSubscription {
    private ChatterNameRetriever nameRetriever;

    public ChatterConferenceSubscription(SortedChatterList sortedChatterList,
            final ChatterID.ChatterIDConference chatterIDConference,
            UserManager userManager) {
        super(sortedChatterList, chatterIDConference, userManager);
        Intrinsics.checkNotNullParameter(sortedChatterList, "sortedChatterList");
        Intrinsics.checkNotNullParameter(chatterIDConference, "chatterIDConference");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.nameRetriever = new ChatterNameRetriever(chatterIDConference,
                new ChatterNameRetriever.OnChatterNameUpdated() {
                    @Override
                    public void onChatterNameUpdated(ChatterNameRetriever retriever) {
                        String name = retriever.getResolvedName();
                        if (name != null
                                && !name.equals(getDisplayData().displayName)) {
                            setChatterDisplayData(
                                    getDisplayData().withDisplayName(name));
                        }
                    }
                }, UIThreadExecutor.INSTANCE.getInstance(), true);
        // Online dot: a conference we are in counts as present.
        setChatterDisplayData(getDisplayData().withOnlineStatus(true));
    }

    @Override
    public void unsubscribe() {
        if (this.nameRetriever != null) {
            this.nameRetriever.dispose();
            this.nameRetriever = null;
        }
        super.unsubscribe();
    }
}
