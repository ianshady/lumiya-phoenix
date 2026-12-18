package com.lumiyaviewer.lumiya.ui.common;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.TextView;
import androidx.core.app.ActivityCompat;
import androidx.core.view.ActionProvider;
import androidx.core.view.MenuItemCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GridConnectionService;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.eventbus.EventHandler;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.events.SLConnectionStateChangedEvent;
import com.lumiyaviewer.lumiya.slproto.events.SLDisconnectEvent;
import com.lumiyaviewer.lumiya.slproto.users.manager.ObjectPopupsManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.login.LoginActivity;
import com.lumiyaviewer.lumiya.ui.objpopup.ObjectPopupsActionProvider;
import com.lumiyaviewer.lumiya.ui.objpopup.ObjectPopupsFragment;
import com.lumiyaviewer.lumiya.ui.objpopup.SingleObjectPopupFragment;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ConnectedActivity.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000~\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\b\b\u0016\u0018\u0000 82\u00020\u00012\u00020\u00022\u00020\u0003:\u00018B\u0005¢\u0006\u0002\u0010\u0004J\u0006\u0010\u000f\u001a\u00020\u0010J\b\u0010\u0011\u001a\u00020\u0010H\u0002J\b\u0010\u0012\u001a\u00020\nH\u0014J\b\u0010\u0013\u001a\u00020\nH\u0014J\u0010\u0010\u0014\u001a\u00020\u00102\u0006\u0010\u0015\u001a\u00020\u0016H\u0007J\u0010\u0010\u0017\u001a\u00020\u00102\u0006\u0010\u0018\u001a\u00020\u0019H\u0007J\b\u0010\u001a\u001a\u00020\u0010H\u0002J\b\u0010\u001b\u001a\u00020\u0010H\u0016J\u0010\u0010\u001c\u001a\u00020\u00102\u0006\u0010\u001d\u001a\u00020\u001eH\u0016J\u0012\u0010\u001f\u001a\u00020\u00102\b\u0010 \u001a\u0004\u0018\u00010!H\u0014J\u0010\u0010\"\u001a\u00020\n2\u0006\u0010#\u001a\u00020$H\u0016J\u0010\u0010%\u001a\u00020\u00102\u0006\u0010&\u001a\u00020'H\u0014J\u0012\u0010(\u001a\u00020\u00102\b\u0010)\u001a\u0004\u0018\u00010*H\u0016J\u0010\u0010+\u001a\u00020\u00102\u0006\u0010,\u001a\u00020-H\u0016J\b\u0010.\u001a\u00020\u0010H\u0016J\u0010\u0010/\u001a\u00020\n2\u0006\u00100\u001a\u000201H\u0016J\b\u00102\u001a\u00020\u0010H\u0014J\u0012\u00103\u001a\u00020\u00102\b\u0010 \u001a\u0004\u0018\u00010!H\u0014J\b\u00104\u001a\u00020\u0010H\u0014J\u0010\u00105\u001a\u00020\u00102\u0006\u0010 \u001a\u00020!H\u0014J\b\u00106\u001a\u00020\nH\u0002J\b\u00107\u001a\u00020\u0010H\u0002R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082.¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u00069"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/ConnectedActivity;", "Lcom/lumiyaviewer/lumiya/ui/common/ThemedActivity;", "Lcom/lumiyaviewer/lumiya/ui/objpopup/ObjectPopupsActionProvider$ObjectPopupsClickListener;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ObjectPopupsManager$ObjectPopupListener;", "()V", "navDrawerHelper", "Lcom/lumiyaviewer/lumiya/ui/common/NavDrawerActivityHelper;", "objectPopupsActionProvider", "Lcom/lumiyaviewer/lumiya/ui/objpopup/ObjectPopupsActionProvider;", "objectPopupsDisplayed", "", "reconnectButtonListener", "Landroid/view/View$OnClickListener;", "singleObjectPopupsDisplayed", "wantedShowObjectPopups", "dismissSingleObjectPopup", "", "displayObjectPopups", "handleBackPressed", "handleConnectionEvents", "handleConnectionStateChangedEvent", "connectionStateChangedEvent", "Lcom/lumiyaviewer/lumiya/slproto/events/SLConnectionStateChangedEvent;", "handleDisconnectEvent", "disconnectEvent", "Lcom/lumiyaviewer/lumiya/slproto/events/SLDisconnectEvent;", "hideSingleObjectPopup", "onBackPressed", "onConfigurationChanged", "configuration", "Landroid/content/res/Configuration;", "onCreate", "bundle", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "onNewIntent", "intent", "Landroid/content/Intent;", "onNewObjectPopup", "chatEvent", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "onObjectPopupCountChanged", "i", "", "onObjectPopupsClicked", "onOptionsItemSelected", "menuItem", "Landroid/view/MenuItem;", "onPause", "onPostCreate", "onResume", "onSaveInstanceState", "removeObjectPopupsFragment", "updateConnectionStatus", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ConnectedActivity extends ThemedActivity implements ObjectPopupsActionProvider.ObjectPopupsClickListener, ObjectPopupsManager.ObjectPopupListener {
    public static final String OBJECT_POPUP_NOTIFICATION = "objectPopupNotification";
    private NavDrawerActivityHelper navDrawerHelper;
    private ObjectPopupsActionProvider objectPopupsActionProvider;
    private boolean objectPopupsDisplayed;
    private final View.OnClickListener reconnectButtonListener = new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.ConnectedActivity$$ExternalSyntheticLambda0
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            ConnectedActivity.reconnectButtonListener$lambda$0(ConnectedActivity.this, view);
        }
    };
    private boolean singleObjectPopupsDisplayed;
    private boolean wantedShowObjectPopups;

    /* JADX INFO: Access modifiers changed from: private */
    public static final void reconnectButtonListener$lambda$0(ConnectedActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        SLGridConnection gridConnection = GridConnectionService.INSTANCE.getGridConnection();
        SLGridConnection.ConnectionState connectionState = gridConnection.getConnectionState();
        if (connectionState == SLGridConnection.ConnectionState.Connecting) {
            gridConnection.Disconnect();
        } else if (connectionState == SLGridConnection.ConnectionState.Idle) {
            EventBus.INSTANCE.getInstance().publish(new SLDisconnectEvent(true, null));
            ActivityCompat.finishAffinity(this$0);
            this$0.startActivity(new Intent(this$0, (Class<?>) LoginActivity.class).setFlags(335577088));
        }
    }

    private final void displayObjectPopups() {
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        Intrinsics.checkNotNullExpressionValue(supportFragmentManager, "getSupportFragmentManager(...)");
        UUID activeAgentID = ActivityUtils.getActiveAgentID(getIntent());
        if (activeAgentID != null) {
            UserManager userManager = UserManager.INSTANCE.getUserManager(activeAgentID);
            if (userManager != null) {
                userManager.getObjectPopupsManager().dismissDisplayedObjectPopup(null);
            }
            this.singleObjectPopupsDisplayed = false;
            this.objectPopupsDisplayed = true;
            View currentFocus = getCurrentFocus();
            if (currentFocus != null) {
                currentFocus.clearFocus();
                Object systemService = getSystemService("input_method");
                Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.view.inputmethod.InputMethodManager");
                ((InputMethodManager) systemService).hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
            }
            FragmentTransaction beginTransaction = supportFragmentManager.beginTransaction();
            Intrinsics.checkNotNullExpressionValue(beginTransaction, "beginTransaction(...)");
            beginTransaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
            beginTransaction.replace(R.id.object_popups_container, ObjectPopupsFragment.INSTANCE.create(activeAgentID));
            beginTransaction.commit();
        }
    }

    private final void hideSingleObjectPopup() {
        if (this.singleObjectPopupsDisplayed) {
            this.singleObjectPopupsDisplayed = false;
            FragmentManager supportFragmentManager = getSupportFragmentManager();
            Intrinsics.checkNotNullExpressionValue(supportFragmentManager, "getSupportFragmentManager(...)");
            Fragment findFragmentById = supportFragmentManager.findFragmentById(R.id.object_popups_container);
            if (findFragmentById instanceof SingleObjectPopupFragment) {
                FragmentTransaction beginTransaction = supportFragmentManager.beginTransaction();
                Intrinsics.checkNotNullExpressionValue(beginTransaction, "beginTransaction(...)");
                beginTransaction.setCustomAnimations(0, R.anim.slide_to_above);
                beginTransaction.remove(findFragmentById);
                beginTransaction.commit();
            }
        }
    }

    private final boolean removeObjectPopupsFragment() {
        if (!this.objectPopupsDisplayed && !this.singleObjectPopupsDisplayed) {
            return false;
        }
        this.objectPopupsDisplayed = false;
        this.singleObjectPopupsDisplayed = false;
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        Intrinsics.checkNotNullExpressionValue(supportFragmentManager, "getSupportFragmentManager(...)");
        Fragment findFragmentById = supportFragmentManager.findFragmentById(R.id.object_popups_container);
        if (findFragmentById == null) {
            return true;
        }
        FragmentTransaction beginTransaction = supportFragmentManager.beginTransaction();
        Intrinsics.checkNotNullExpressionValue(beginTransaction, "beginTransaction(...)");
        beginTransaction.setTransition(8194);
        beginTransaction.remove(findFragmentById);
        beginTransaction.commit();
        return true;
    }

    private final void updateConnectionStatus() {
        if (!handleConnectionEvents() || isFinishing()) {
            return;
        }
        View findViewById = findViewById(R.id.offline_notify_status_layout);
        if (findViewById instanceof ViewGroup) {
            SLGridConnection gridConnection = GridConnectionService.INSTANCE.getGridConnection();
            SLGridConnection.ConnectionState connectionState = gridConnection.getConnectionState();
            if (connectionState == SLGridConnection.ConnectionState.Connected) {
                ((ViewGroup) findViewById).setVisibility(8);
                return;
            }
            if (connectionState != SLGridConnection.ConnectionState.Connecting) {
                if (connectionState == SLGridConnection.ConnectionState.Idle) {
                    ((ViewGroup) findViewById).setVisibility(0);
                    ((TextView) findViewById.findViewById(R.id.offline_notify_message)).setText(R.string.disconnnected_message);
                    ((Button) findViewById.findViewById(R.id.offline_connect_button)).setText(R.string.offline_connect_button);
                    findViewById.findViewById(R.id.offline_notify_reconnect).setVisibility(8);
                    return;
                }
                return;
            }
            ((ViewGroup) findViewById).setVisibility(0);
            if (gridConnection.getIsReconnecting()) {
                ((TextView) findViewById.findViewById(R.id.offline_notify_message)).setText(getString(R.string.reconnecting_offline_message, new Object[]{Integer.valueOf(gridConnection.getReconnectAttempts())}));
            } else {
                ((TextView) findViewById.findViewById(R.id.offline_notify_message)).setText(R.string.connecting_message);
            }
            ((Button) findViewById.findViewById(R.id.offline_connect_button)).setText(R.string.cancel);
            findViewById.findViewById(R.id.offline_notify_reconnect).setVisibility(0);
        }
    }

    public final void dismissSingleObjectPopup() {
        hideSingleObjectPopup();
        UserManager userManager = ActivityUtils.getUserManager(getIntent());
        if (userManager != null) {
            userManager.getObjectPopupsManager().dismissDisplayedObjectPopup(null);
        }
    }

    protected boolean handleBackPressed() {
        return false;
    }

    protected boolean handleConnectionEvents() {
        return true;
    }

    @EventHandler
    public final void handleConnectionStateChangedEvent(SLConnectionStateChangedEvent connectionStateChangedEvent) {
        Intrinsics.checkNotNullParameter(connectionStateChangedEvent, "connectionStateChangedEvent");
        updateConnectionStatus();
    }

    @EventHandler
    public final void handleDisconnectEvent(SLDisconnectEvent disconnectEvent) {
        Intrinsics.checkNotNullParameter(disconnectEvent, "disconnectEvent");
        if (handleConnectionEvents()) {
            Debug.Printf("ConnectedActivity: disconnect event, normalDisconnect %b", Boolean.valueOf(disconnectEvent.normalDisconnect));
            if (!disconnectEvent.normalDisconnect) {
                updateConnectionStatus();
                return;
            }
            Debug.Printf("ConnectedActivity: starting login activity", new Object[0]);
            ActivityCompat.finishAffinity(this);
            startActivity(new Intent(this, (Class<?>) LoginActivity.class).setFlags(335577088));
        }
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        NavDrawerActivityHelper navDrawerActivityHelper = this.navDrawerHelper;
        if (navDrawerActivityHelper == null) {
            Intrinsics.throwUninitializedPropertyAccessException("navDrawerHelper");
            navDrawerActivityHelper = null;
        }
        if (navDrawerActivityHelper.onBackPressed()) {
            return;
        }
        if ((handleConnectionEvents() && removeObjectPopupsFragment()) || handleBackPressed()) {
            return;
        }
        super.onBackPressed();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.activity.ComponentActivity, android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        Intrinsics.checkNotNullParameter(configuration, "configuration");
        super.onConfigurationChanged(configuration);
        NavDrawerActivityHelper navDrawerActivityHelper = this.navDrawerHelper;
        if (navDrawerActivityHelper == null) {
            Intrinsics.throwUninitializedPropertyAccessException("navDrawerHelper");
            navDrawerActivityHelper = null;
        }
        navDrawerActivityHelper.onConfigurationChanged(configuration);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (handleConnectionEvents()) {
            if (bundle == null) {
                this.wantedShowObjectPopups = getIntent().getBooleanExtra(OBJECT_POPUP_NOTIFICATION, false);
                return;
            }
            this.objectPopupsDisplayed = bundle.getBoolean("objectPopupsDisplayed");
            this.singleObjectPopupsDisplayed = bundle.getBoolean("singleObjectPopupsDisplayed");
            this.wantedShowObjectPopups = bundle.getBoolean("wantedShowObjectPopups");
        }
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        Debug.Printf("ObjectPopup: createOptionsMenu", new Object[0]);
        if (!handleConnectionEvents()) {
            return super.onCreateOptionsMenu(menu);
        }
        getMenuInflater().inflate(R.menu.object_popups_action_menu, menu);
        ActionProvider actionProvider = MenuItemCompat.getActionProvider(menu.findItem(R.id.item_object_popups));
        if (!(actionProvider instanceof ObjectPopupsActionProvider)) {
            this.objectPopupsActionProvider = null;
            return true;
        }
        this.objectPopupsActionProvider = (ObjectPopupsActionProvider) actionProvider;
        ((ObjectPopupsActionProvider) actionProvider).setObjectPopupsClickListener(this);
        UserManager userManager = ActivityUtils.getUserManager(getIntent());
        ObjectPopupsActionProvider objectPopupsActionProvider = this.objectPopupsActionProvider;
        if (userManager == null || objectPopupsActionProvider == null) {
            return true;
        }
        onObjectPopupCountChanged(userManager.getObjectPopupsManager().getObjectPopupCount());
        return true;
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    protected void onNewIntent(Intent intent) {
        Intrinsics.checkNotNullParameter(intent, "intent");
        super.onNewIntent(intent);
        if (handleConnectionEvents()) {
            if (intent.getBooleanExtra(OBJECT_POPUP_NOTIFICATION, false)) {
                this.wantedShowObjectPopups = true;
                return;
            }
            UserManager userManager = ActivityUtils.getUserManager(getIntent());
            if (userManager != null) {
                userManager.getObjectPopupsManager().dismissDisplayedObjectPopup(null);
            }
            removeObjectPopupsFragment();
        }
    }

    /* BUILD 9.64: whether an object popup (single card
     * or the popup list, both in object_popups_container)
     * is currently displayed. WorldViewActivity uses it
     * to keep the idle fade from hiding/disabling a
     * script-permission Allow/Deny card. */
    protected final boolean hasObjectPopupDisplayed() {
        return this.singleObjectPopupsDisplayed
            || this.objectPopupsDisplayed;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.ObjectPopupsManager.ObjectPopupListener
    public void onNewObjectPopup(SLChatEvent chatEvent) {
        UUID activeAgentID;
        if (findViewById(R.id.object_popups_container) == null || (activeAgentID = ActivityUtils.getActiveAgentID(getIntent())) == null) {
            return;
        }
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        Intrinsics.checkNotNullExpressionValue(supportFragmentManager, "getSupportFragmentManager(...)");
        if (this.objectPopupsDisplayed) {
            UserManager userManager = UserManager.INSTANCE.getUserManager(activeAgentID);
            if (userManager != null) {
                userManager.getObjectPopupsManager().dismissDisplayedObjectPopup(chatEvent);
                return;
            }
        } else if (this.singleObjectPopupsDisplayed && chatEvent == null) {
            this.singleObjectPopupsDisplayed = false;
            Fragment findFragmentById = supportFragmentManager.findFragmentById(R.id.object_popups_container);
            if (findFragmentById != null) {
                FragmentTransaction beginTransaction = supportFragmentManager.beginTransaction();
                Intrinsics.checkNotNullExpressionValue(beginTransaction, "beginTransaction(...)");
                beginTransaction.setTransition(8194);
                beginTransaction.remove(findFragmentById);
                beginTransaction.commit();
            }
        }
        if (chatEvent != null) {
            this.singleObjectPopupsDisplayed = true;
            this.objectPopupsDisplayed = false;
            FragmentTransaction beginTransaction2 = supportFragmentManager.beginTransaction();
            Intrinsics.checkNotNullExpressionValue(beginTransaction2, "beginTransaction(...)");
            beginTransaction2.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
            beginTransaction2.replace(R.id.object_popups_container, SingleObjectPopupFragment.INSTANCE.create(activeAgentID));
            beginTransaction2.commit();
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.ObjectPopupsManager.ObjectPopupListener
    public void onObjectPopupCountChanged(int i) {
        ObjectPopupsActionProvider objectPopupsActionProvider = this.objectPopupsActionProvider;
        if (objectPopupsActionProvider != null) {
            objectPopupsActionProvider.setObjectPopupCount(i);
        }
        if (i == 0 && this.objectPopupsDisplayed) {
            this.objectPopupsDisplayed = false;
            FragmentManager supportFragmentManager = getSupportFragmentManager();
            Intrinsics.checkNotNullExpressionValue(supportFragmentManager, "getSupportFragmentManager(...)");
            Fragment findFragmentById = supportFragmentManager.findFragmentById(R.id.object_popups_container);
            if (findFragmentById instanceof ObjectPopupsFragment) {
                FragmentTransaction beginTransaction = supportFragmentManager.beginTransaction();
                Intrinsics.checkNotNullExpressionValue(beginTransaction, "beginTransaction(...)");
                beginTransaction.setTransition(8194);
                beginTransaction.remove(findFragmentById);
                beginTransaction.commit();
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.objpopup.ObjectPopupsActionProvider.ObjectPopupsClickListener
    public void onObjectPopupsClicked() {
        if (findViewById(R.id.object_popups_container) != null) {
            FragmentManager supportFragmentManager = getSupportFragmentManager();
            Intrinsics.checkNotNullExpressionValue(supportFragmentManager, "getSupportFragmentManager(...)");
            if (!this.objectPopupsDisplayed) {
                displayObjectPopups();
                return;
            }
            this.objectPopupsDisplayed = false;
            Fragment findFragmentById = supportFragmentManager.findFragmentById(R.id.object_popups_container);
            if (findFragmentById != null) {
                FragmentTransaction beginTransaction = supportFragmentManager.beginTransaction();
                Intrinsics.checkNotNullExpressionValue(beginTransaction, "beginTransaction(...)");
                beginTransaction.setTransition(8194);
                beginTransaction.remove(findFragmentById);
                beginTransaction.commit();
            }
        }
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        NavDrawerActivityHelper navDrawerActivityHelper = this.navDrawerHelper;
        if (navDrawerActivityHelper == null) {
            Intrinsics.throwUninitializedPropertyAccessException("navDrawerHelper");
            navDrawerActivityHelper = null;
        }
        if (navDrawerActivityHelper.onOptionsItemSelected(menuItem)) {
            return true;
        }
        return super.onOptionsItemSelected(menuItem);
    }

    /* BUILD 9.7-diag: app-close media teardown. No activity
       in the hierarchy had onDestroy, and the media manager /
       WebViews / virtual display are decoupled from activity
       lifetime, so swiping the task away (activities destroyed,
       foreground service keeps the process) left media audio
       playing with no app. Destroy without finishing and not
       for a configuration change is the task-removal/system
       shape; every signed-in finishing path keeps surfaces.
       The staging line names the gate inputs so one log
       proves which shape fired. */
    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity
    protected void onDestroy() {
        boolean finishing = isFinishing();
        boolean changing = isChangingConfigurations();
        if (com.lumiyaviewer.lumiya.media.MediaSurfaceManager
                .shouldStopOnActivityDestroy(finishing, changing)) {
            com.lumiyaviewer.lumiya.media.MediaSurfaceManager.INSTANCE
                    .stopAllSurfaces();
        }
        super.onDestroy();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        UserManager userManager = ActivityUtils.getUserManager(getIntent());
        if (userManager != null && handleConnectionEvents()) {
            userManager.getObjectPopupsManager().removeObjectPopupListener(this);
            userManager.getObjectPopupsManager().removePopupWatcher(this);
        }
        super.onPause();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity
    protected void onPostCreate(Bundle bundle) {
        super.onPostCreate(bundle);
        if (handleConnectionEvents()) {
            View findViewById = findViewById(R.id.offline_notify_status_layout);
            if (findViewById instanceof ViewGroup) {
                findViewById.findViewById(R.id.offline_connect_button).setOnClickListener(this.reconnectButtonListener);
            }
        }
        this.navDrawerHelper = new NavDrawerActivityHelper(this);
        NavDrawerActivityHelper navDrawerActivityHelper = this.navDrawerHelper;
        if (navDrawerActivityHelper == null) {
            Intrinsics.throwUninitializedPropertyAccessException("navDrawerHelper");
            navDrawerActivityHelper = null;
        }
        navDrawerActivityHelper.syncState();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        UserManager userManager = ActivityUtils.getUserManager(getIntent());
        if (userManager != null && handleConnectionEvents()) {
            int objectPopupCount = userManager.getObjectPopupsManager().getObjectPopupCount();
            if (this.objectPopupsActionProvider != null) {
                onObjectPopupCountChanged(objectPopupCount);
            }
            userManager.getObjectPopupsManager().addPopupWatcher(this);
            userManager.getObjectPopupsManager().setObjectPopupListener(this, UIThreadExecutor.INSTANCE.getInstance());
            if (this.wantedShowObjectPopups) {
                this.wantedShowObjectPopups = false;
                if (objectPopupCount != 0 && !this.objectPopupsDisplayed) {
                    displayObjectPopups();
                }
            }
        }
        updateConnectionStatus();
    }

    @Override // androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        super.onSaveInstanceState(bundle);
        if (handleConnectionEvents()) {
            bundle.putBoolean("objectPopupsDisplayed", this.objectPopupsDisplayed);
            bundle.putBoolean("singleObjectPopupsDisplayed", this.singleObjectPopupsDisplayed);
            bundle.putBoolean("wantedShowObjectPopups", this.wantedShowObjectPopups);
        }
    }
}
