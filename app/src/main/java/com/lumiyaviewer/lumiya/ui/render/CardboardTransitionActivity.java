package com.lumiyaviewer.lumiya.ui.render;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.render.TextureMemoryTracker;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.render.vr.VrRuntimeSelector;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: CardboardTransitionActivity.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u0000 \u000e2\u00020\u0001:\u0001\u000eB\u0005¢\u0006\u0002\u0010\u0002J\u0012\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\nH\u0014J\b\u0010\u000b\u001a\u00020\bH\u0014J\b\u0010\f\u001a\u00020\bH\u0002J\b\u0010\r\u001a\u00020\bH\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/CardboardTransitionActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "handler", "Landroid/os/Handler;", "waitAttempts", "", "onCreate", "", "bundle", "Landroid/os/Bundle;", "onResume", "startCardboardActivity", "tryToStartCardboard", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class CardboardTransitionActivity extends AppCompatActivity {
    private static final int MAX_WAIT_ATTEMPTS = 15;
    private static final long WAIT_INTERVAL = 250;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int waitAttempts;

    public void tryToStartCardboard() {
        if (this.waitAttempts >= 15 || !TextureMemoryTracker.hasActiveRenderer()) {
            this.handler.postDelayed(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardTransitionActivity$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    CardboardTransitionActivity.tryToStartCardboard$lambda$0(CardboardTransitionActivity.this);
                }
            }, WAIT_INTERVAL);
            return;
        }
        Debug.Printf("Cardboard: EGL renderer still active.", new Object[0]);
        this.waitAttempts++;
        this.handler.postDelayed(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardTransitionActivity$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                CardboardTransitionActivity.tryToStartCardboard$lambda$1(CardboardTransitionActivity.this);
            }
        }, WAIT_INTERVAL);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void tryToStartCardboard$lambda$0(CardboardTransitionActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.startCardboardActivity();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void tryToStartCardboard$lambda$1(CardboardTransitionActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.tryToStartCardboard();
    }

    private final void startCardboardActivity() {
        UUID activeAgentID = ActivityUtils.getActiveAgentID(getIntent());
        Intent intent = new Intent(this, (Class<?>) CardboardActivity.class);
        ActivityUtils.setActiveAgentID(intent, activeAgentID);
        String runtimeId = getIntent().getStringExtra(VrRuntimeSelector.EXTRA_RUNTIME_ID);
        if (runtimeId != null) {
            intent.putExtra(VrRuntimeSelector.EXTRA_RUNTIME_ID, runtimeId);
        }
        String vrRuntime = getIntent().getStringExtra(VrIntentContract.EXTRA_VR_RUNTIME);
        if (vrRuntime != null) {
            intent.putExtra(VrIntentContract.EXTRA_VR_RUNTIME, vrRuntime);
        }
        intent.addFlags(16777216);
        startActivity(intent);
        finish();
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        requestWindowFeature(1);
        getWindow().setFlags(1024, 1024);
        setContentView(R.layout.cardboard_transition_layout);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        tryToStartCardboard();
    }
}
