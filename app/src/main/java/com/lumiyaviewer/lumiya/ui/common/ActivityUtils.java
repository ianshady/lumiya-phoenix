package com.lumiyaviewer.lumiya.ui.common;

import android.content.Intent;
import android.os.Bundle;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ActivityUtils.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0003\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0014\u0010\u0006\u001a\u0004\u0018\u00010\u00072\b\u0010\b\u001a\u0004\u0018\u00010\tH\u0007J\u0014\u0010\u0006\u001a\u0004\u0018\u00010\u00072\b\u0010\n\u001a\u0004\u0018\u00010\u000bH\u0007J\u0014\u0010\f\u001a\u0004\u0018\u00010\u000b2\b\u0010\n\u001a\u0004\u0018\u00010\u000bH\u0007J\u0014\u0010\r\u001a\u0004\u0018\u00010\u000e2\b\u0010\b\u001a\u0004\u0018\u00010\tH\u0007J\u0014\u0010\r\u001a\u0004\u0018\u00010\u000e2\b\u0010\n\u001a\u0004\u0018\u00010\u000bH\u0007J\u001c\u0010\u000f\u001a\u00020\u000b2\b\u0010\u0010\u001a\u0004\u0018\u00010\u00072\b\u0010\n\u001a\u0004\u0018\u00010\u000bH\u0007J\u001a\u0010\u0011\u001a\u00020\u00122\u0006\u0010\b\u001a\u00020\t2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0007H\u0007J\u001a\u0010\u0011\u001a\u00020\u00122\u0006\u0010\n\u001a\u00020\u000b2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0007H\u0007J\u001c\u0010\u0013\u001a\u00020\u00122\b\u0010\n\u001a\u0004\u0018\u00010\u000b2\b\u0010\u0014\u001a\u0004\u0018\u00010\u000bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/ActivityUtils;", "", "()V", "EXTRA_ACTIVE_AGENT_UUID", "", "FRAGMENT_SELECTION_KEY", "getActiveAgentID", "Ljava/util/UUID;", "intent", "Landroid/content/Intent;", "bundle", "Landroid/os/Bundle;", "getFragmentSelection", "getUserManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "makeFragmentArguments", "uuid", "setActiveAgentID", "", "setFragmentSelection", "bundle2", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ActivityUtils {
    public static final String EXTRA_ACTIVE_AGENT_UUID = "activeAgentUUID";
    public static final String FRAGMENT_SELECTION_KEY = "fragmentSelection";
    public static final ActivityUtils INSTANCE = new ActivityUtils();

    private ActivityUtils() {
    }

    @JvmStatic
    public static final UUID getActiveAgentID(Intent intent) {
        String stringExtra;
        if (intent == null || (stringExtra = intent.getStringExtra("activeAgentUUID")) == null) {
            return null;
        }
        return UUIDPool.INSTANCE.getUUID(stringExtra);
    }

    @JvmStatic
    public static final UUID getActiveAgentID(Bundle bundle) {
        String string;
        if (bundle == null || (string = bundle.getString("activeAgentUUID")) == null) {
            return null;
        }
        return UUIDPool.INSTANCE.getUUID(string);
    }

    @JvmStatic
    public static final Bundle getFragmentSelection(Bundle bundle) {
        if (bundle != null) {
            return bundle.getBundle(FRAGMENT_SELECTION_KEY);
        }
        return null;
    }

    @JvmStatic
    public static final UserManager getUserManager(Intent intent) {
        UUID activeAgentID = getActiveAgentID(intent);
        if (activeAgentID != null) {
            return UserManager.INSTANCE.getUserManager(activeAgentID);
        }
        return null;
    }

    @JvmStatic
    public static final UserManager getUserManager(Bundle bundle) {
        UUID activeAgentID = getActiveAgentID(bundle);
        if (activeAgentID != null) {
            return UserManager.INSTANCE.getUserManager(activeAgentID);
        }
        return null;
    }

    @JvmStatic
    public static final Bundle makeFragmentArguments(UUID uuid, Bundle bundle) {
        Bundle bundle2 = new Bundle();
        if (uuid != null) {
            bundle2.putString("activeAgentUUID", uuid.toString());
        }
        if (bundle != null) {
            bundle2.putBundle(FRAGMENT_SELECTION_KEY, bundle);
        }
        return bundle2;
    }

    @JvmStatic
    public static final void setActiveAgentID(Intent intent, UUID uuid) {
        Intrinsics.checkNotNullParameter(intent, "intent");
        if (uuid != null) {
            intent.putExtra("activeAgentUUID", uuid.toString());
        }
    }

    @JvmStatic
    public static final void setActiveAgentID(Bundle bundle, UUID uuid) {
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        if (uuid != null) {
            bundle.putString("activeAgentUUID", uuid.toString());
        }
    }

    @JvmStatic
    public static final void setFragmentSelection(Bundle bundle, Bundle bundle2) {
        if (bundle != null) {
            if (bundle2 != null) {
                bundle.putBundle(FRAGMENT_SELECTION_KEY, bundle2);
            } else {
                bundle.remove(FRAGMENT_SELECTION_KEY);
            }
        }
    }
}
