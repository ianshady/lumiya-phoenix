package com.lumiyaviewer.lumiya.ui.common;

import android.os.Bundle;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatterFragment.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\t\b&\u0018\u0000 $2\u00020\u00012\u00020\u0002:\u0001$B\u0005¢\u0006\u0002\u0010\u0003J\u0010\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u0019H\u0014J\u0014\u0010\f\u001a\u0004\u0018\u00010\u000b2\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005H\u0002J\u0010\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u000bH\u0016J\u0012\u0010\u001e\u001a\u00020\u001c2\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005H$J\b\u0010\u001f\u001a\u00020\u001cH\u0016J\b\u0010 \u001a\u00020\u001cH\u0016J\u0010\u0010!\u001a\u00020\u001c2\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005J\u0010\u0010\"\u001a\u00020\u001c2\u0006\u0010\u0010\u001a\u00020\u0011H\u0014J\u0012\u0010#\u001a\u00020\u001c2\b\u0010\u001d\u001a\u0004\u0018\u00010\u000bH\u0002R\u001c\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0084\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0006\u0010\u0007\"\u0004\b\b\u0010\tR\u001c\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0084\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\f\u0010\r\"\u0004\b\u000e\u0010\u000fR\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0084\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0014\u0010\u0015\"\u0004\b\u0016\u0010\u0017¨\u0006%"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/ChatterFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentWithTitle;", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;", "()V", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "getChatterID", "()Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "setChatterID", "(Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;)V", "nameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "getNameRetriever", "()Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "setNameRetriever", "(Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;)V", "showChatterTitle", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "getUserManager", "()Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "setUserManager", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "decorateFragmentTitle", "", "str", "onChatterNameUpdated", "", "chatterNameRetriever", "onShowUser", "onStart", "onStop", "setNewUser", "setShowChatterTitle", "updateFragmentTitle", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class ChatterFragment extends FragmentWithTitle implements ChatterNameRetriever.OnChatterNameUpdated {
    public static final String CHATTER_ID_KEY = "chatterID";

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private ChatterID chatterID;
    private ChatterNameRetriever nameRetriever;
    private boolean showChatterTitle = true;
    private UserManager userManager;

    @JvmStatic
    public static Bundle makeSelection(ChatterID chatterID) {
        return INSTANCE.makeSelection(chatterID);
    }

    protected abstract void onShowUser(ChatterID chatterID);

    /* JADX INFO: compiled from: ChatterFragment.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/ChatterFragment$Companion;", "", "()V", "CHATTER_ID_KEY", "", "makeSelection", "Landroid/os/Bundle;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(ChatterID chatterID) {
            Bundle bundle = new Bundle();
            bundle.putParcelable(ChatterFragment.CHATTER_ID_KEY, chatterID);
            return bundle;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final ChatterID getChatterID() {
        return this.chatterID;
    }

    protected final void setChatterID(ChatterID chatterID) {
        this.chatterID = chatterID;
    }

    protected final ChatterNameRetriever getNameRetriever() {
        return this.nameRetriever;
    }

    protected final void setNameRetriever(ChatterNameRetriever chatterNameRetriever) {
        this.nameRetriever = chatterNameRetriever;
    }

    protected final UserManager getUserManager() {
        return this.userManager;
    }

    protected final void setUserManager(UserManager userManager) {
        this.userManager = userManager;
    }

    private final ChatterNameRetriever getNameRetriever(ChatterID chatterID) {
        String string;
        if (chatterID == null || (string = chatterID.toString()) == null) {
            string = "null";
        }
        Debug.Printf("UserFunctionsFragment: ChatterNameRetriever: requesting for %s", string);
        if (chatterID != null) {
            return new ChatterNameRetriever(chatterID, this, UIThreadExecutor.INSTANCE.getInstance(), false, 8, null);
        }
        return null;
    }

    private final void updateFragmentTitle(ChatterNameRetriever chatterNameRetriever) {
        Debug.Printf("updateTitle: updating fragment title: retriever = %s, showChatterTitle %b", chatterNameRetriever, Boolean.valueOf(this.showChatterTitle));
        if (this.showChatterTitle) {
            if (chatterNameRetriever == null) {
                setTitle(null, null);
                return;
            }
            String resolvedName = chatterNameRetriever.getResolvedName();
            if (resolvedName != null) {
                setTitle(decorateFragmentTitle(resolvedName), null);
            } else {
                setTitle(getString(R.string.name_loading_title), null);
            }
        }
    }

    protected String decorateFragmentTitle(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        return str;
    }

    public void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
        String string;
        Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
        ChatterID chatterID = this.chatterID;
        if (chatterID == null || (string = chatterID.toString()) == null) {
            string = "null";
        }
        Debug.Printf("updateTitle: ChatterNameRetriever: retrieved for %s", string);
        if (this.chatterID == null || !Objects.equal(chatterNameRetriever.getChatterID(), this.chatterID)) {
            return;
        }
        Debug.Printf("UserFunctionsFragment: updating fragment title", new Object[0]);
        updateFragmentTitle(chatterNameRetriever);
        FragmentActivity activity = getActivity();
        if (activity != null) {
            ActivityCompat.invalidateOptionsMenu(activity);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        Bundle arguments = getArguments();
        setNewUser(arguments != null ? (ChatterID) arguments.getParcelable(CHATTER_ID_KEY) : null);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStop() {
        setNewUser(null);
        super.onStop();
    }

    public final void setNewUser(ChatterID chatterID) {
        this.chatterID = chatterID;
        this.userManager = chatterID != null ? chatterID.getUserManager() : null;
        ChatterNameRetriever nameRetriever = this.nameRetriever;
        if (nameRetriever == null) {
            this.nameRetriever = getNameRetriever(chatterID);
        } else if (!Objects.equal(nameRetriever.getChatterID(), chatterID)) {
            nameRetriever.dispose();
            this.nameRetriever = getNameRetriever(chatterID);
        }
        updateFragmentTitle(this.nameRetriever);
        onShowUser(chatterID);
    }

    protected void setShowChatterTitle(boolean showChatterTitle) {
        this.showChatterTitle = showChatterTitle;
    }
}
