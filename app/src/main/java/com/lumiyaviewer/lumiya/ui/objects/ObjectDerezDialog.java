package com.lumiyaviewer.lumiya.ui.objects;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.types.EDeRezDestination;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ObjectDerezDialog.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001:\u0001\rB\u0007\b\u0002¢\u0006\u0002\u0010\u0002J(\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0007¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objects/ObjectDerezDialog;", "", "()V", "askForObjectDerez", "", "context", "Landroid/content/Context;", "derezAction", "Lcom/lumiyaviewer/lumiya/ui/objects/ObjectDerezDialog$DerezAction;", "uuid", "Ljava/util/UUID;", "localId", "", "DerezAction", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ObjectDerezDialog {
    public static final ObjectDerezDialog INSTANCE = new ObjectDerezDialog();

    private ObjectDerezDialog() {
    }

    /* JADX INFO: compiled from: ObjectDerezDialog.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0017\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\r¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objects/ObjectDerezDialog$DerezAction;", "", "derezQuestionId", "", "deRezDestination", "Lcom/lumiyaviewer/lumiya/slproto/types/EDeRezDestination;", "(Ljava/lang/String;IILcom/lumiyaviewer/lumiya/slproto/types/EDeRezDestination;)V", "getDeRezDestination", "()Lcom/lumiyaviewer/lumiya/slproto/types/EDeRezDestination;", "getDerezQuestionId", "()I", "Take", "TakeCopy", "Delete", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum DerezAction {
        Take(R.string.derez_confirm_take, EDeRezDestination.DRD_TAKE_INTO_AGENT_INVENTORY),
        TakeCopy(R.string.derez_confirm_take_copy, EDeRezDestination.DRD_ACQUIRE_TO_AGENT_INVENTORY),
        Delete(R.string.derez_confirm_delete, EDeRezDestination.DRD_TRASH);

        private final EDeRezDestination deRezDestination;
        private final int derezQuestionId;
        private static final /* synthetic */ DerezAction[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<DerezAction> getEntries() {
            return $ENTRIES;
        }

        DerezAction(int derezQuestionId, EDeRezDestination deRezDestination) {
            this.derezQuestionId = derezQuestionId;
            this.deRezDestination = deRezDestination;
        }

        public final EDeRezDestination getDeRezDestination() {
            return this.deRezDestination;
        }

        public final int getDerezQuestionId() {
            return this.derezQuestionId;
        }
    }

    @JvmStatic
    public static final void askForObjectDerez(Context context, final DerezAction derezAction, final UUID uuid, final int localId) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(derezAction, "derezAction");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setMessage(context.getString(derezAction.getDerezQuestionId())).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectDerezDialog$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ObjectDerezDialog.askForObjectDerez$lambda$0(uuid, localId, derezAction, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectDerezDialog$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void askForObjectDerez$lambda$0(UUID uuid, int $localId, DerezAction derezAction, DialogInterface dialog, int i) {
        Intrinsics.checkNotNullParameter(uuid, "$uuid");
        Intrinsics.checkNotNullParameter(derezAction, "$derezAction");
        dialog.dismiss();
        UserManager userManager = UserManager.INSTANCE.getUserManager(uuid);
        SLAgentCircuit activeAgentCircuit = userManager != null ? userManager.getActiveAgentCircuit() : null;
        if (activeAgentCircuit != null) {
            activeAgentCircuit.DerezObject($localId, derezAction.getDeRezDestination());
        }
    }
}
