package com.lumiyaviewer.lumiya.ui.chat.contacts;

import android.content.Context;
import com.google.common.base.Predicate;
import com.google.common.collect.FluentIterable;
import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterDisplayData;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterListType;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.io.Closeable;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatterListSubscriptionAdapter.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0000\u0018\u00002\u00020\u00012\u00020\u0002B/\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0010\b\u0002\u0010\t\u001a\n\u0012\u0004\u0012\u00020\u000b\u0018\u00010\n¢\u0006\u0002\u0010\fJ\b\u0010\u0010\u001a\u00020\u0011H\u0016J\u0016\u0010\u0012\u001a\u00020\u00112\f\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u000b0\u000fH\u0002R\u0016\u0010\t\u001a\n\u0012\u0004\u0012\u00020\u000b\u0018\u00010\nX\u0082\u0004¢\u0006\u0002\n\u0000R\"\u0010\r\u001a\u0016\u0012\u0004\u0012\u00020\b\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000b0\u000f\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ChatterListSubscriptionAdapter;", "Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ChatterListSimpleAdapter;", "Ljava/io/Closeable;", "context", "Landroid/content/Context;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "type", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterListType;", "dataFilter", "Lcom/google/common/base/Predicate;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayData;", "(Landroid/content/Context;Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterListType;Lcom/google/common/base/Predicate;)V", "subscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "Lcom/google/common/collect/ImmutableList;", "close", "", "onData", "data", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ChatterListSubscriptionAdapter extends ChatterListSimpleAdapter implements Closeable {
    private final Predicate<ChatterDisplayData> dataFilter;
    private Subscription<ChatterListType, ImmutableList<ChatterDisplayData>> subscription;

    public /* synthetic */ ChatterListSubscriptionAdapter(Context context, UserManager userManager, ChatterListType chatterListType, Predicate predicate, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, userManager, chatterListType, (i & 8) != 0 ? null : predicate);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ChatterListSubscriptionAdapter(Context context, UserManager userManager, ChatterListType type, Predicate<ChatterDisplayData> predicate) {
        super(context, userManager);
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(type, "type");
        this.dataFilter = predicate;
        this.subscription = userManager.getChatterList().getChatterList().subscribe(type, new UIThreadExecutor(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.contacts.ChatterListSubscriptionAdapter$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                ChatterListSubscriptionAdapter.subscription$lambda$0(ChatterListSubscriptionAdapter.this, (ImmutableList) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void subscription$lambda$0(ChatterListSubscriptionAdapter this$0, ImmutableList data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onData(data);
    }

    private final void onData(ImmutableList<ChatterDisplayData> data) {
        Predicate<ChatterDisplayData> predicate = this.dataFilter;
        if (predicate != null) {
            setData(FluentIterable.from(data).filter(predicate).toList());
        } else {
            setData(data);
        }
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() {
        Subscription<ChatterListType, ImmutableList<ChatterDisplayData>> subscription = this.subscription;
        if (subscription != null) {
            subscription.unsubscribe();
        }
        this.subscription = null;
    }
}
