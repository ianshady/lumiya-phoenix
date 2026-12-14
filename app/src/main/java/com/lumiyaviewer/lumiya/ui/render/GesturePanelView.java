package com.lumiyaviewer.lumiya.ui.render;

import android.content.Context;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import com.lumiyaviewer.lumiya.databinding.GesturePanelBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GesturePanelView.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\u0018\u0000 \u00192\u00020\u0001:\u0001\u0019B/\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\u0007¢\u0006\u0002\u0010\tJ\n\u0010\u000e\u001a\u0004\u0018\u00010\u000fH\u0002J\u0018\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u0015H\u0002J\u0006\u0010\u0016\u001a\u00020\u0017J\u0010\u0010\u0018\u001a\u00020\u00172\b\u0010\f\u001a\u0004\u0018\u00010\rR\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/GesturePanelView;", "Landroid/widget/FrameLayout;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttr", "", "defStyleRes", "(Landroid/content/Context;Landroid/util/AttributeSet;II)V", "binding", "Lcom/lumiyaviewer/lumiya/databinding/GesturePanelBinding;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "gesturePlayer", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLGesturePlayer;", "makeRow", "Landroid/widget/TextView;", "name", "", "assetID", "Ljava/util/UUID;", "refreshGestures", "", "setUserManager", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GesturePanelView extends FrameLayout {
    private static final int MAX_VISIBLE_ROWS = 6;
    private static final float ROW_HEIGHT_DIP = 48.0f;
    private final GesturePanelBinding binding;
    private UserManager userManager;
    // Build 9.26: search bar at the top of the gesture window;
    // deactivated gestures render below active ones (ordering from
    // SLGesturePlayer.getArmedGestures), dimmed, switch to reactivate.
    private EditText searchBox;
    private List<SLGesturePlayer.ArmedGestureInfo> allGestures = new ArrayList<>();

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public GesturePanelView(Context context) {
        this(context, null, 0, 0, 14, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public GesturePanelView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 0, 12, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public GesturePanelView(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0, 8, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public /* synthetic */ GesturePanelView(Context context, AttributeSet attributeSet, int i, int i2, int i3, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i3 & 2) != 0 ? null : attributeSet, (i3 & 4) != 0 ? 0 : i, (i3 & 8) != 0 ? 0 : i2);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public GesturePanelView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        Intrinsics.checkNotNullParameter(context, "context");
        LayoutInflater.from(context).inflate(R.layout.gesture_panel, (ViewGroup) this, true);
        GesturePanelBinding gesturePanelBindingBind = GesturePanelBinding.bind(getChildAt(0));
        Intrinsics.checkNotNullExpressionValue(gesturePanelBindingBind, "bind(...)");
        this.binding = gesturePanelBindingBind;
        // Build 9.26: search bar inserted above the gesture list.
        this.searchBox = new EditText(context);
        this.searchBox.setHint("Search gestures");
        this.searchBox.setSingleLine(true);
        this.searchBox.setContentDescription("Search gestures");
        int pad = (int) TypedValue.applyDimension(1, 16.0f, getResources().getDisplayMetrics());
        this.searchBox.setPadding(pad, pad / 2, pad, pad / 2);
        this.searchBox.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { renderGestures(); }
        });
        ViewGroup cardContent = (ViewGroup) this.binding.gestureScroll.getParent();
        cardContent.addView(this.searchBox, 0);
    }

    public final void setUserManager(UserManager userManager) {
        this.userManager = userManager;
    }

    private final SLGesturePlayer gesturePlayer() {
        SLAgentCircuit activeAgentCircuit;
        SLModules modules;
        UserManager userManager = this.userManager;
        if (userManager == null || (activeAgentCircuit = userManager.getActiveAgentCircuit()) == null || (modules = activeAgentCircuit.getModules()) == null) {
            return null;
        }
        return modules.getGesturePlayer();
    }

    public final void refreshGestures() {
        SLGesturePlayer player = gesturePlayer();
        List<SLGesturePlayer.ArmedGestureInfo> list = null;
        if (player != null) {
            list = player.getArmedGestures();
        }
        this.allGestures = list != null ? list : new ArrayList<SLGesturePlayer.ArmedGestureInfo>();
        renderGestures();
    }

    // Build 9.26: render active-first (deactivated below, dimmed),
    // filtered by the search box text.
    private final void renderGestures() {
        String query = this.searchBox != null && this.searchBox.getText() != null
                ? this.searchBox.getText().toString() : "";
        List<SLGesturePlayer.ArmedGestureInfo> shown =
                SLGesturePlayer.filterGestures(this.allGestures, query);
        LinearLayout gestureList = this.binding.gestureList;
        gestureList.removeAllViews();
        if (shown.isEmpty()) {
            this.binding.gestureScroll.setVisibility(8);
            this.binding.gestureEmpty.setVisibility(0);
            this.binding.gestureEmpty.setText(this.allGestures.isEmpty()
                    ? "No gestures" : "No gestures match your search");
            return;
        }
        this.binding.gestureEmpty.setVisibility(8);
        this.binding.gestureScroll.setVisibility(0);
        for (SLGesturePlayer.ArmedGestureInfo info : shown) {
            gestureList.addView(makeRow(info.getName(), info.getAssetID(), info.isActive()));
        }
        ViewGroup.LayoutParams params = this.binding.gestureScroll.getLayoutParams();
        params.height = shown.size() > 6
                ? (int) TypedValue.applyDimension(1, 288.0f, getResources().getDisplayMetrics())
                : -2;
        this.binding.gestureScroll.setLayoutParams(params);
    }

    // Build 9.25: each row carries an activate/deactivate switch
    // (Issue #5). Tapping the name still plays the gesture manually;
    // the switch controls whether its chat keyword triggers it.
    private final View makeRow(String name, final UUID assetID, boolean active) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(16);
        final TextView label = new TextView(getContext());
        label.setText(name);
        label.setTextAppearance(R.style.CardLargeDetails);
        label.setAlpha(active ? 1.0f : 0.45f);
        int horizontal = (int) TypedValue.applyDimension(1, 16.0f, getResources().getDisplayMetrics());
        int vertical = (int) TypedValue.applyDimension(1, 14.0f, getResources().getDisplayMetrics());
        label.setPadding(horizontal, vertical, horizontal, vertical);
        TypedValue background = new TypedValue();
        if (getContext().getTheme().resolveAttribute(android.R.attr.selectableItemBackground, background, true)) {
            label.setBackgroundResource(background.resourceId);
        }
        label.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        label.setOnClickListener(new View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GesturePanelView.makeRow$lambda$0(GesturePanelView.this, assetID, view);
            }
        });
        Switch toggle = new Switch(getContext());
        toggle.setChecked(active);
        toggle.setContentDescription("Gesture active");
        toggle.setPadding(0, 0, horizontal, 0);
        toggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                SLGesturePlayer.setGestureActive(assetID, isChecked);
                label.setAlpha(isChecked ? 1.0f : 0.45f);
            }
        });
        row.addView(label);
        row.addView(toggle);
        row.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        return row;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void makeRow$lambda$0(GesturePanelView this$0, UUID assetID, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(assetID, "$assetID");
        SLGesturePlayer sLGesturePlayerGesturePlayer = this$0.gesturePlayer();
        if (sLGesturePlayerGesturePlayer != null) {
            sLGesturePlayerGesturePlayer.playArmedGesture(assetID);
        }
    }
}
