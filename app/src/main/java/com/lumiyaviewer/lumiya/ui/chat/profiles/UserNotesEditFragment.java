package com.lumiyaviewer.lumiya.ui.chat.profiles;

import android.content.Context;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarNotesReply;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.SLUserProfiles;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.BackButtonHandler;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.TextFieldEditFragment;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: UserNotesEditFragment.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u00012\u00020\u0002B\u0005¢\u0006\u0002\u0010\u0003J\u0010\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\tH\u0014J\u0010\u0010\u000b\u001a\u00020\t2\u0006\u0010\f\u001a\u00020\rH\u0014J\u000e\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0007J\u0012\u0010\u0011\u001a\u00020\u000f2\b\u0010\u0012\u001a\u0004\u0018\u00010\u0013H\u0014J \u0010\u0014\u001a\u00020\u000f2\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0017\u001a\u00020\tH\u0014R\u001c\u0010\u0004\u001a\u0010\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u0007\u0018\u00010\u0005X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/UserNotesEditFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/TextFieldEditFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/BackButtonHandler;", "()V", "avatarNotesSubscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarNotesReply;", "decorateFragmentTitle", "", "title", "getFieldHint", "context", "Landroid/content/Context;", "onAvatarNotes", "", "avatarNotesReply", "onShowUser", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "saveEditedText", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "text", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class UserNotesEditFragment extends TextFieldEditFragment implements BackButtonHandler {
    private Subscription<UUID, AvatarNotesReply> avatarNotesSubscription;

    public final void onAvatarNotes(AvatarNotesReply avatarNotesReply) {
        Intrinsics.checkNotNullParameter(avatarNotesReply, "avatarNotesReply");
        setOriginalText(StringsKt.trim((CharSequence) SLMessage.INSTANCE.stringFromVariableUTF(avatarNotesReply.Data_Field.Notes)).toString());
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected String decorateFragmentTitle(String title) {
        Intrinsics.checkNotNullParameter(title, "title");
        String string = getString(R.string.notes_for_title, title);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.TextFieldEditFragment
    protected String getFieldHint(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        String string = context.getString(R.string.user_notes_hint);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected void onShowUser(ChatterID chatterID) {
        Subscription<UUID, AvatarNotesReply> subscription = this.avatarNotesSubscription;
        if (subscription != null) {
            subscription.unsubscribe();
        }
        this.avatarNotesSubscription = null;
        UserManager userManager = getUserManager();
        if (userManager == null || !(chatterID instanceof ChatterID.ChatterIDUser)) {
            return;
        }
        this.avatarNotesSubscription = userManager.getAvatarNotes().getPool().subscribe(((ChatterID.ChatterIDUser) chatterID).getUuid(), UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserNotesEditFragment$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                UserNotesEditFragment.onShowUser$lambda$0(UserNotesEditFragment.this, (AvatarNotesReply) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onShowUser$lambda$0(UserNotesEditFragment this$0, AvatarNotesReply it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(it, "it");
        this$0.onAvatarNotes(it);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.TextFieldEditFragment
    protected boolean saveEditedText(SLAgentCircuit agentCircuit, ChatterID chatterID, String text) {
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        Intrinsics.checkNotNullParameter(text, "text");
        SLModules modules = agentCircuit.getModules();
        Intrinsics.checkNotNull(modules);
        SLUserProfiles userProfiles = modules.getUserProfiles();
        UUID optionalChatterUUID = chatterID.getOptionalChatterUUID();
        Intrinsics.checkNotNull(optionalChatterUUID);
        userProfiles.SaveUserNotes(optionalChatterUUID, text);
        return true;
    }
}
