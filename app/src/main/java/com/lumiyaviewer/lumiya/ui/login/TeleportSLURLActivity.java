package com.lumiyaviewer.lumiya.ui.login;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.lumiyaviewer.lumiya.GridConnectionService;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.SLURL;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.SLWorldMap;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.TeleportProgressDialog;
import java.util.Arrays;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: TeleportSLURLActivity.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\b\u0016\u0018\u00002\u00020\u00012\u00020\u0002B\u0005¢\u0006\u0002\u0010\u0003J\u0010\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH\u0016J\u0012\u0010\n\u001a\u00020\u00072\b\u0010\u000b\u001a\u0004\u0018\u00010\fH\u0015J\u0018\u0010\r\u001a\u00020\u00072\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0002R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/login/TeleportSLURLActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "Landroid/view/View$OnClickListener;", "()V", "slurl", "Lcom/lumiyaviewer/lumiya/slproto/SLURL;", "onClick", "", "view", "Landroid/view/View;", "onCreate", "bundle", "Landroid/os/Bundle;", "onTeleportUnableOk", "dialogInterface", "Landroid/content/DialogInterface;", "i", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class TeleportSLURLActivity extends AppCompatActivity implements View.OnClickListener {
    private SLURL slurl;

    private final void onTeleportUnableOk(DialogInterface dialogInterface, int i) {
        dialogInterface.cancel();
        finish();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        switch (view.getId()) {
            case R.id.buttonTeleport /* com.lumiyaviewer.lumiya.R.id.buttonTeleport */:
                boolean z = false;
                SLURL currentSlurl = this.slurl;
                if (currentSlurl != null) {
                    SLGridConnection gridConnection = GridConnectionService.INSTANCE.getGridConnection();
                    UUID activeAgentUUID = gridConnection.getActiveAgentUUID();
                    UserManager userManager = activeAgentUUID != null ? UserManager.INSTANCE.getUserManager(activeAgentUUID) : null;
                    SLAgentCircuit activeAgentCircuit = userManager != null ? userManager.getActiveAgentCircuit() : null;
                    if (activeAgentCircuit != null) {
                        SLModules modules = activeAgentCircuit.getModules();
                        Intrinsics.checkNotNull(modules);
                        SLWorldMap worldMap = modules.getWorldMap();
                        String locationName = currentSlurl.getLocationName();
                        Intrinsics.checkNotNull(locationName);
                        if (worldMap.TeleportToRegionByName(locationName, currentSlurl.getLocationX(), currentSlurl.getLocationY(), currentSlurl.getLocationZ())) {
                            new TeleportProgressDialog(this, userManager, R.string.teleporting_progress_message).show();
                            z = true;
                        }
                    }
                }
                if (!z) {
                    new AlertDialog.Builder(this).setMessage(R.string.teleport_unable).setCancelable(true).setPositiveButton("OK", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.login.TeleportSLURLActivity$$ExternalSyntheticLambda0
                        @Override // android.content.DialogInterface.OnClickListener
                        public final void onClick(DialogInterface dialogInterface, int i) {
                            TeleportSLURLActivity.onClick$lambda$0(TeleportSLURLActivity.this, dialogInterface, i);
                        }
                    }).create().show();
                }
                break;
            case R.id.buttonTeleportCancel /* com.lumiyaviewer.lumiya.R.id.buttonTeleportCancel */:
                finish();
                break;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onClick$lambda$0(TeleportSLURLActivity this$0, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(dialogInterface);
        this$0.onTeleportUnableOk(dialogInterface, i);
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        boolean z;
        super.onCreate(bundle);
        setContentView(R.layout.teleport_slurl);
        try {
            Intent intent = getIntent();
            Intrinsics.checkNotNullExpressionValue(intent, "getIntent(...)");
            this.slurl = new SLURL(intent);
        } catch (Exception e) {
        }
        try {
            SLGridConnection gridConnection = GridConnectionService.INSTANCE.getGridConnection();
            if (gridConnection.getConnectionState() != SLGridConnection.ConnectionState.Connected) {
                z = false;
            } else {
                SLAgentCircuit agentCircuit = gridConnection.getAgentCircuit();
                SLModules modules = agentCircuit.getModules();
                Intrinsics.checkNotNull(modules);
                if (!modules.getRlvController().canTeleportToLocation()) {
                    finish();
                    return;
                }
                z = true;
            }
            if (z && this.slurl != null) {
                findViewById(R.id.buttonTeleport).setOnClickListener(this);
                findViewById(R.id.buttonTeleportCancel).setOnClickListener(this);
                View viewFindViewById = findViewById(R.id.teleportTargetName);
                Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.TextView");
                SLURL slurl = this.slurl;
                Intrinsics.checkNotNull(slurl);
                ((TextView) viewFindViewById).setText(slurl.getLocationName());
                View viewFindViewById2 = findViewById(R.id.teleportTargetCoords);
                Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.TextView");
                StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
                SLURL slurl2 = this.slurl;
                Intrinsics.checkNotNull(slurl2);
                Integer numValueOf = Integer.valueOf(slurl2.getLocationX());
                SLURL slurl3 = this.slurl;
                Intrinsics.checkNotNull(slurl3);
                Integer numValueOf2 = Integer.valueOf(slurl3.getLocationY());
                SLURL slurl4 = this.slurl;
                Intrinsics.checkNotNull(slurl4);
                String str = String.format("(%d, %d, %d)", Arrays.copyOf(new Object[]{numValueOf, numValueOf2, Integer.valueOf(slurl4.getLocationZ())}, 3));
                Intrinsics.checkNotNullExpressionValue(str, "format(...)");
                ((TextView) viewFindViewById2).setText(str);
                return;
            }
            Intent newIntent = new Intent(getIntent());
            newIntent.setClass(this, LoginActivity.class);
            startActivity(newIntent);
            finish();
        } catch (Exception e2) {
            finish();
        }
    }
}
