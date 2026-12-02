package com.lumiyaviewer.lumiya.ui.common.loadmon;

import androidx.core.app.NotificationCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.react.RefreshableOne;
import com.lumiyaviewer.lumiya.react.UnsubscribableOne;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LoadableMonitor.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010!\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0011\b\u0016\u0018\u00002\u00020\u00012\u00020\u0002:\u0001)B\u0019\u0012\u0012\u0010\u0003\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u00050\u0004\"\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0018\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u0003\u001a\u00020\u00052\u0006\u0010\u0014\u001a\u00020\u0015H\u0016J\b\u0010\u001a\u001a\u00020\u0019H\u0016J\b\u0010\u001b\u001a\u00020\u0019H\u0002J\u000e\u0010\u001c\u001a\u00020\u00192\u0006\u0010\u001d\u001a\u00020\nJ\u0018\u0010\u001e\u001a\u00020\u00192\u0006\u0010\u001f\u001a\u00020\n2\b\u0010\u0007\u001a\u0004\u0018\u00010\bJ\u000e\u0010 \u001a\u00020\u00192\u0006\u0010\t\u001a\u00020\nJ$\u0010!\u001a\u00020\u00192\b\u0010\u000f\u001a\u0004\u0018\u00010\u00102\b\u0010\u000e\u001a\u0004\u0018\u00010\b2\b\u0010\r\u001a\u0004\u0018\u00010\bJ\u0010\u0010\"\u001a\u00020\u00192\b\u0010\u0016\u001a\u0004\u0018\u00010\u0017J\u0006\u0010#\u001a\u00020\u0019J\b\u0010$\u001a\u00020\u0019H\u0002J\u000e\u0010%\u001a\u00020\u00002\u0006\u0010\u0011\u001a\u00020\u0012J\u001f\u0010&\u001a\u00020\u00002\u0012\u0010'\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u00050\u0004\"\u00020\u0005¢\u0006\u0002\u0010(R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00050\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u0004\u0018\u00010\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00050\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0016\u001a\u0004\u0018\u00010\u0017X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006*"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/Loadable$LoadableStatusListener;", "Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout$OnRefreshListener;", "loadable", "", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/Loadable;", "([Lcom/lumiyaviewer/lumiya/ui/common/loadmon/Loadable;)V", "emptyMessage", "", "isExtraLoading", "", "loadables", "", "loadingErrorMessage", "loadingIdleMessage", "loadingLayout", "Lcom/lumiyaviewer/lumiya/ui/common/LoadingLayout;", "onLoadableDataChangedListener", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "optionalLoadables", NotificationCompat.CATEGORY_STATUS, "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/Loadable$Status;", "swipeRefreshLayout", "Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;", "onLoadableStatusChange", "", "onRefresh", "recomputeStatus", "setButteryProgressBar", "butteryProgressBar", "setEmptyMessage", "z", "setExtraLoading", "setLoadingLayout", "setSwipeRefreshLayout", "unsubscribeAll", "updateLoadingIndicator", "withDataChangedListener", "withOptionalLoadables", "loadable2", "([Lcom/lumiyaviewer/lumiya/ui/common/loadmon/Loadable;)Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "OnLoadableDataChangedListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LoadableMonitor implements Loadable.LoadableStatusListener, SwipeRefreshLayout.OnRefreshListener {
    private String emptyMessage;
    private boolean isExtraLoading;
    private final List<Loadable> loadables;
    private String loadingErrorMessage;
    private String loadingIdleMessage;
    private LoadingLayout loadingLayout;
    private OnLoadableDataChangedListener onLoadableDataChangedListener;
    private final List<Loadable> optionalLoadables;
    private Loadable.Status status;
    private SwipeRefreshLayout swipeRefreshLayout;

    /* JADX INFO: compiled from: LoadableMonitor.kt */
    @Metadata(d1 = {"\u0000\u0010\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&¨\u0006\u0004"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "", "onLoadableDataChanged", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnLoadableDataChangedListener {
        void onLoadableDataChanged();
    }

    /* JADX INFO: compiled from: LoadableMonitor.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[Loadable.Status.values().length];
            try {
                iArr[Loadable.Status.Error.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[Loadable.Status.Idle.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[Loadable.Status.Loaded.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                iArr[Loadable.Status.Loading.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    public LoadableMonitor(Loadable... loadable) {
        Intrinsics.checkNotNullParameter(loadable, "loadable");
        this.loadables = new ArrayList();
        this.optionalLoadables = new ArrayList();
        this.status = Loadable.Status.Idle;
        Collections.addAll(this.loadables, Arrays.copyOf(loadable, loadable.length));
        for (Loadable l : this.loadables) {
            l.addLoadableStatusListener(this);
        }
    }

    private final void updateLoadingIndicator() {
        LoadingLayout loadingLayout = this.loadingLayout;
        if (loadingLayout != null) {
            switch (WhenMappings.$EnumSwitchMapping$0[this.status.ordinal()]) {
                case 1:
                    String strNullToEmpty = Strings.nullToEmpty(this.loadingErrorMessage);
                    Intrinsics.checkNotNullExpressionValue(strNullToEmpty, "nullToEmpty(...)");
                    loadingLayout.showMessage(strNullToEmpty);
                    break;
                case 2:
                    String strNullToEmpty2 = Strings.nullToEmpty(this.loadingIdleMessage);
                    Intrinsics.checkNotNullExpressionValue(strNullToEmpty2, "nullToEmpty(...)");
                    loadingLayout.showMessage(strNullToEmpty2);
                    break;
                case 3:
                    loadingLayout.showContent(this.emptyMessage);
                    break;
                case 4:
                    loadingLayout.showLoading();
                    break;
            }
        }
    }

    private final void recomputeStatus() {
        Loadable.Status status2;
        boolean z = false;
        boolean z2 = false;
        boolean z3 = false;
        for (Loadable l : this.loadables) {
            Loadable.Status loadableStatus = l.getLoadableStatus();
            switch (WhenMappings.$EnumSwitchMapping$0[loadableStatus.ordinal()]) {
                case 1:
                    z2 = true;
                    break;
                case 4:
                    z3 = true;
                    break;
            }
            z = loadableStatus != Loadable.Status.Loaded ? true : z;
        }
        if (z3 || this.isExtraLoading) {
            status2 = Loadable.Status.Loading;
        } else if (z2) {
            status2 = Loadable.Status.Error;
        } else {
            status2 = !z ? Loadable.Status.Loaded : Loadable.Status.Idle;
        }
        if (status2 != this.status) {
            this.status = status2;
            updateLoadingIndicator();
        }
        SwipeRefreshLayout swipeRefreshLayout = this.swipeRefreshLayout;
        if (!z3 && swipeRefreshLayout != null) {
            swipeRefreshLayout.setRefreshing(false);
        }
        OnLoadableDataChangedListener onLoadableDataChangedListener = this.onLoadableDataChangedListener;
        if (this.status != Loadable.Status.Loaded || onLoadableDataChangedListener == null) {
            return;
        }
        onLoadableDataChangedListener.onLoadableDataChanged();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.Loadable.LoadableStatusListener
    public void onLoadableStatusChange(Loadable loadable, Loadable.Status status) {
        Intrinsics.checkNotNullParameter(loadable, "loadable");
        Intrinsics.checkNotNullParameter(status, "status");
        recomputeStatus();
    }

    @Override // androidx.swiperefreshlayout.widget.SwipeRefreshLayout.OnRefreshListener
    public void onRefresh() {
        for (Loadable l : this.loadables) {
            if (l instanceof RefreshableOne) {
                ((RefreshableOne) l).requestRefresh();
            }
        }
        for (Loadable l2 : this.optionalLoadables) {
            if (l2 instanceof RefreshableOne) {
                ((RefreshableOne) l2).requestRefresh();
            }
        }
    }

    public final void setButteryProgressBar(boolean butteryProgressBar) {
        LoadingLayout loadingLayout = this.loadingLayout;
        if (loadingLayout != null) {
            loadingLayout.setButteryProgressBar(butteryProgressBar);
        }
    }

    public final void setEmptyMessage(boolean z, String emptyMessage) {
        String emptyMessage2 = emptyMessage;
        if (!z) {
            emptyMessage2 = null;
        }
        this.emptyMessage = emptyMessage2;
        updateLoadingIndicator();
    }

    public final void setExtraLoading(boolean isExtraLoading) {
        this.isExtraLoading = isExtraLoading;
        recomputeStatus();
    }

    public final void setLoadingLayout(LoadingLayout loadingLayout, String loadingIdleMessage, String loadingErrorMessage) {
        this.loadingLayout = loadingLayout;
        this.loadingIdleMessage = loadingIdleMessage;
        this.loadingErrorMessage = loadingErrorMessage;
        updateLoadingIndicator();
    }

    public final void setSwipeRefreshLayout(SwipeRefreshLayout swipeRefreshLayout) {
        this.swipeRefreshLayout = swipeRefreshLayout;
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(this);
        }
    }

    public final void unsubscribeAll() {
        for (Loadable l : this.loadables) {
            if (l instanceof UnsubscribableOne) {
                ((UnsubscribableOne) l).unsubscribe();
            }
        }
        for (Loadable l2 : this.optionalLoadables) {
            if (l2 instanceof UnsubscribableOne) {
                ((UnsubscribableOne) l2).unsubscribe();
            }
        }
    }

    public final LoadableMonitor withDataChangedListener(OnLoadableDataChangedListener onLoadableDataChangedListener) {
        Intrinsics.checkNotNullParameter(onLoadableDataChangedListener, "onLoadableDataChangedListener");
        this.onLoadableDataChangedListener = onLoadableDataChangedListener;
        return this;
    }

    public final LoadableMonitor withOptionalLoadables(Loadable... loadable2) {
        Intrinsics.checkNotNullParameter(loadable2, "loadable2");
        Collections.addAll(this.optionalLoadables, Arrays.copyOf(loadable2, loadable2.length));
        for (Loadable l : loadable2) {
            l.addLoadableStatusListener(this);
        }
        return this;
    }
}
