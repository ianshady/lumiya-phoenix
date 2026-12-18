package com.lumiyaviewer.lumiya.ui.chat.profiles;

import android.content.Context;
import android.os.Bundle;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarPropertiesReply;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.SLUserProfiles;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UserAboutTextEditFragment.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u0000 \u00162\u00020\u0001:\u0001\u0016B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u0006H\u0014J\u0010\u0010\b\u001a\u00020\u00062\u0006\u0010\t\u001a\u00020\nH\u0014J\b\u0010\u000b\u001a\u00020\fH\u0002J\u0010\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0004H\u0016J \u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0006H\u0014R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/UserAboutTextEditFragment;", "Lcom/lumiyaviewer/lumiya/ui/chat/profiles/ProfileTextFieldEditFragment;", "()V", "avatarProperties", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarPropertiesReply;", "decorateFragmentTitle", "", "title", "getFieldHint", "context", "Landroid/content/Context;", UserAboutTextEditFragment.IS_FIRST_LIFE_KEY, "", "onAvatarProperties", "", "avatarPropertiesReply", "saveEditedText", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "text", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class UserAboutTextEditFragment extends ProfileTextFieldEditFragment {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final String IS_FIRST_LIFE_KEY = "isFirstLife";
    private AvatarPropertiesReply avatarProperties;

    @JvmStatic
    public static Bundle makeSelection(ChatterID chatterID, boolean z) {
        return INSTANCE.makeSelection(chatterID, z);
    }

    private final boolean isFirstLife() {
        Bundle arguments = getArguments();
        if (arguments != null) {
            return arguments.getBoolean(IS_FIRST_LIFE_KEY);
        }
        return false;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected String decorateFragmentTitle(String title) {
        Intrinsics.checkNotNullParameter(title, "title");
        String string = getString(R.string.edit_about_title, title);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.TextFieldEditFragment
    protected String getFieldHint(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        String string = getString(R.string.edit_about_hint);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.ui.chat.profiles.ProfileTextFieldEditFragment
    public void onAvatarProperties(AvatarPropertiesReply avatarPropertiesReply) {
        String strStringFromVariableUTF;
        Intrinsics.checkNotNullParameter(avatarPropertiesReply, "avatarPropertiesReply");
        this.avatarProperties = avatarPropertiesReply;
        if (isFirstLife()) {
            strStringFromVariableUTF = SLMessage.INSTANCE.stringFromVariableUTF(avatarPropertiesReply.PropertiesData_Field.FLAboutText);
        } else {
            strStringFromVariableUTF = SLMessage.INSTANCE.stringFromVariableUTF(avatarPropertiesReply.PropertiesData_Field.AboutText);
        }
        setOriginalText(strStringFromVariableUTF);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.TextFieldEditFragment
    protected boolean saveEditedText(SLAgentCircuit agentCircuit, ChatterID chatterID, String text) {
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        Intrinsics.checkNotNullParameter(text, "text");
        AvatarPropertiesReply properties = this.avatarProperties;
        if (properties == null) {
            return false;
        }
        String aboutText = SLMessage.INSTANCE.stringFromVariableUTF(properties.PropertiesData_Field.AboutText);
        String flAboutText = SLMessage.INSTANCE.stringFromVariableUTF(properties.PropertiesData_Field.FLAboutText);
        if (isFirstLife()) {
            flAboutText = text;
        } else {
            aboutText = text;
        }
        SLModules modules = agentCircuit.getModules();
        Intrinsics.checkNotNull(modules);
        SLUserProfiles userProfiles = modules.getUserProfiles();
        /* BUILD 9.63: AgentProfile single-field PUT when the
         * cap is present -- the UDP update below trims long
         * About/FL text server-side. */
        if (userProfiles.PutAvatarAboutText(isFirstLife(), text)) {
            return true;
        }
        UUID uuid = properties.PropertiesData_Field.ImageID;
        Intrinsics.checkNotNull(uuid);
        UUID uuid2 = properties.PropertiesData_Field.FLImageID;
        Intrinsics.checkNotNull(uuid2);
        userProfiles.UpdateAvatarProperties(uuid, uuid2, aboutText, flAboutText, (properties.PropertiesData_Field.Flags & 1) != 0, (properties.PropertiesData_Field.Flags & 2) != 0, SLMessage.INSTANCE.stringFromVariableOEM(properties.PropertiesData_Field.ProfileURL));
        return true;
    }

    /* JADX INFO: compiled from: UserAboutTextEditFragment.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/UserAboutTextEditFragment$Companion;", "", "()V", "IS_FIRST_LIFE_KEY", "", "makeSelection", "Landroid/os/Bundle;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", UserAboutTextEditFragment.IS_FIRST_LIFE_KEY, "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(ChatterID chatterID, boolean isFirstLife) {
            Intrinsics.checkNotNullParameter(chatterID, "chatterID");
            Bundle selection = ChatterFragment.INSTANCE.makeSelection(chatterID);
            selection.putBoolean(UserAboutTextEditFragment.IS_FIRST_LIFE_KEY, isFirstLife);
            return selection;
        }
    }
}
