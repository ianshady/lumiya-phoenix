package com.lumiyaviewer.lumiya.ui.chat.profiles;

import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarPropertiesReply;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.TextFieldEditFragment;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ProfileTextFieldEditFragment.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\b&\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\u0006H&J\u0012\u0010\n\u001a\u00020\b2\b\u0010\u000b\u001a\u0004\u0018\u00010\fH\u0014R\u001c\u0010\u0003\u001a\u0010\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u0006\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/ProfileTextFieldEditFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/TextFieldEditFragment;", "()V", "avatarProperties", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarPropertiesReply;", "onAvatarProperties", "", "avatarPropertiesReply", "onShowUser", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class ProfileTextFieldEditFragment extends TextFieldEditFragment {
    private Subscription<UUID, AvatarPropertiesReply> avatarProperties;

    public abstract void onAvatarProperties(AvatarPropertiesReply avatarPropertiesReply);

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected void onShowUser(ChatterID chatterID) {
        Subscription<UUID, AvatarPropertiesReply> subscription = this.avatarProperties;
        if (subscription != null) {
            subscription.unsubscribe();
        }
        this.avatarProperties = null;
        UserManager manager = getUserManager();
        if (manager == null || !(chatterID instanceof ChatterID.ChatterIDUser)) {
            return;
        }
        this.avatarProperties = manager.getAvatarProperties().getPool().subscribe(((ChatterID.ChatterIDUser) chatterID).getUuid(), UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.ProfileTextFieldEditFragment$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                ProfileTextFieldEditFragment.onShowUser$lambda$0(ProfileTextFieldEditFragment.this, (AvatarPropertiesReply) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onShowUser$lambda$0(ProfileTextFieldEditFragment this$0, AvatarPropertiesReply data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onAvatarProperties(data);
    }
}
