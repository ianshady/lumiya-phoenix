package com.lumiyaviewer.lumiya.ui.chat.profiles;

import android.content.Context;
import android.os.Bundle;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.messages.PickInfoReply;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.SLUserProfiles;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3d;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.AvatarPickKey;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.TextFieldEditFragment;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PickDescriptionEditFragment.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u0000 \u00162\u00020\u0001:\u0001\u0016B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0014J\n\u0010\u000b\u001a\u0004\u0018\u00010\u0005H\u0002J\u0010\u0010\f\u001a\u00020\r2\b\u0010\u000e\u001a\u0004\u0018\u00010\u0006J\u0012\u0010\u000f\u001a\u00020\r2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011H\u0014J \u0010\u0012\u001a\u00020\r2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0015\u001a\u00020\bH\u0014R\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/PickDescriptionEditFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/TextFieldEditFragment;", "()V", "pickInfo", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/AvatarPickKey;", "Lcom/lumiyaviewer/lumiya/slproto/messages/PickInfoReply;", "getFieldHint", "", "context", "Landroid/content/Context;", "getPickKey", "onPickInfoReply", "", "pickInfoReply", "onShowUser", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "saveEditedText", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "str", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PickDescriptionEditFragment extends TextFieldEditFragment {
    private static final String AVATAR_PICK_KEY = "avatarPickKey";

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final SubscriptionData<AvatarPickKey, PickInfoReply> pickInfo = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.PickDescriptionEditFragment$$ExternalSyntheticLambda0
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            PickDescriptionEditFragment.pickInfo$lambda$0(PickDescriptionEditFragment.this, (PickInfoReply) obj);
        }
    }, null, 4, null);

    @JvmStatic
    public static Bundle makeSelection(ChatterID chatterID, AvatarPickKey avatarPickKey) {
        return INSTANCE.makeSelection(chatterID, avatarPickKey);
    }

    /* JADX INFO: compiled from: PickDescriptionEditFragment.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/PickDescriptionEditFragment$Companion;", "", "()V", "AVATAR_PICK_KEY", "", "makeSelection", "Landroid/os/Bundle;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", PickDescriptionEditFragment.AVATAR_PICK_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/manager/AvatarPickKey;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(ChatterID chatterID, AvatarPickKey avatarPickKey) {
            Intrinsics.checkNotNullParameter(chatterID, "chatterID");
            Intrinsics.checkNotNullParameter(avatarPickKey, "avatarPickKey");
            Bundle makeSelection = ChatterFragment.INSTANCE.makeSelection(chatterID);
            makeSelection.putParcelable(PickDescriptionEditFragment.AVATAR_PICK_KEY, avatarPickKey);
            return makeSelection;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void pickInfo$lambda$0(PickDescriptionEditFragment this$0, PickInfoReply obj) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(obj, "obj");
        this$0.onPickInfoReply(obj);
    }

    private final AvatarPickKey getPickKey() {
        Bundle arguments = getArguments();
        if (arguments == null || !arguments.containsKey(AVATAR_PICK_KEY)) {
            return null;
        }
        return (AvatarPickKey) arguments.getParcelable(AVATAR_PICK_KEY);
    }

    public final void onPickInfoReply(PickInfoReply pickInfoReply) {
        if (pickInfoReply != null) {
            setOriginalText(SLMessage.INSTANCE.stringFromVariableUTF(pickInfoReply.Data_Field.Desc));
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.TextFieldEditFragment
    protected String getFieldHint(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        String string = getString(R.string.pick_description_edit_hint);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected void onShowUser(ChatterID chatterID) {
        AvatarPickKey pickKey = getPickKey();
        UserManager userManager = getUserManager();
        if (userManager == null || !(chatterID instanceof ChatterID.ChatterIDUser) || pickKey == null) {
            this.pickInfo.unsubscribe();
        } else {
            this.pickInfo.subscribe(userManager.getAvatarPickInfos().getPool(), pickKey);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.TextFieldEditFragment
    protected boolean saveEditedText(SLAgentCircuit agentCircuit, ChatterID chatterID, String str) {
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        Intrinsics.checkNotNullParameter(str, "str");
        AvatarPickKey pickKey = getPickKey();
        PickInfoReply data = this.pickInfo.getData();
        if (pickKey == null || data == null) {
            return false;
        }
        SLModules modules = agentCircuit.getModules();
        Intrinsics.checkNotNull(modules);
        SLUserProfiles userProfiles = modules.getUserProfiles();
        UUID uuid = pickKey.pickID;
        UUID uuid2 = data.Data_Field.CreatorID;
        Intrinsics.checkNotNull(uuid2);
        UUID uuid3 = data.Data_Field.ParcelID;
        Intrinsics.checkNotNull(uuid3);
        String strStringFromVariableOEM = SLMessage.INSTANCE.stringFromVariableOEM(data.Data_Field.Name);
        UUID uuid4 = data.Data_Field.SnapshotID;
        Intrinsics.checkNotNull(uuid4);
        LLVector3d lLVector3d = data.Data_Field.PosGlobal;
        Intrinsics.checkNotNull(lLVector3d);
        userProfiles.UpdatePickInfo(uuid, uuid2, uuid3, strStringFromVariableOEM, str, uuid4, lLVector3d, data.Data_Field.SortOrder, data.Data_Field.Enabled);
        return true;
    }
}
