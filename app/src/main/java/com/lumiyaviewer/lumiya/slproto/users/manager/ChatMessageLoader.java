package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.dao.ChatMessageDao;
import com.lumiyaviewer.lumiya.dao.Chatter;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.utils.wlist.ChunkedListLoader;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatMessageLoader.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000L\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\b\u0016\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B7\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\n\u0012\u0006\u0010\u000b\u001a\u00020\f\u0012\u0006\u0010\r\u001a\u00020\u000e¢\u0006\u0002\u0010\u000fJ&\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00020\u00152\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u000b\u001a\u00020\fH\u0014R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatMessageLoader;", "Lcom/lumiyaviewer/lumiya/utils/wlist/ChunkedListLoader;", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "i", "", "executor", "Ljava/util/concurrent/Executor;", "z", "", "eventListener", "Lcom/lumiyaviewer/lumiya/utils/wlist/ChunkedListLoader$EventListener;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;ILjava/util/concurrent/Executor;ZLcom/lumiyaviewer/lumiya/utils/wlist/ChunkedListLoader$EventListener;)V", "chatMessageDao", "Lcom/lumiyaviewer/lumiya/dao/ChatMessageDao;", "chatter", "Lcom/lumiyaviewer/lumiya/dao/Chatter;", "loadInBackground", "Lcom/lumiyaviewer/lumiya/utils/wlist/ChunkedListLoader$LoadResult;", "j", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ChatMessageLoader extends ChunkedListLoader<ChatMessage> {
    private ChatMessageDao chatMessageDao;
    private Chatter chatter;
    private ChatterID chatterID;
    private UserManager userManager;

    @Override // com.lumiyaviewer.lumiya.utils.wlist.ChunkedListLoader
    public /* bridge */ ChatMessage removeAt(int p0) {
        return (ChatMessage) super.remove(p0);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ChatMessageLoader(UserManager userManager, ChatterID chatterID, int i, Executor executor, boolean z, ChunkedListLoader.EventListener eventListener) {
        super(i, executor, z, eventListener);
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        Intrinsics.checkNotNullParameter(executor, "executor");
        Intrinsics.checkNotNullParameter(eventListener, "eventListener");
        this.chatterID = chatterID;
        this.userManager = userManager;
        this.chatMessageDao = userManager.getDaoSession().getChatMessageDao();
    }

    @Override // com.lumiyaviewer.lumiya.utils.wlist.ChunkedListLoader
    protected ChunkedListLoader.LoadResult<ChatMessage> loadInBackground(int i, long j, boolean z) {
        QueryBuilder<ChatMessage> queryBuilderOrderDesc;
        if (this.chatter == null) {
            this.chatter = this.userManager.getChatterList().getActiveChattersManager().getChatter(this.chatterID, true);
        }
        Chatter currentChatter = this.chatter;
        if (currentChatter == null) {
            return new ChunkedListLoader.LoadResult<>(new ArrayList(), false, j);
        }
        QueryBuilder<ChatMessage> queryBuilderWhere = this.chatMessageDao.queryBuilder().where(ChatMessageDao.Properties.ChatterID.eq(currentChatter.getId()), new WhereCondition[0]);
        if (z) {
            queryBuilderOrderDesc = queryBuilderWhere.where(ChatMessageDao.Properties.Id.gt(Long.valueOf(j)), new WhereCondition[0]).orderAsc(ChatMessageDao.Properties.Id);
        } else {
            queryBuilderOrderDesc = queryBuilderWhere.where(ChatMessageDao.Properties.Id.lt(Long.valueOf(j)), new WhereCondition[0]).orderDesc(ChatMessageDao.Properties.Id);
        }
        queryBuilderOrderDesc.limit(i + 1);
        List<ChatMessage> list = queryBuilderOrderDesc.list();
        boolean z2 = list.size() > i;
        if (z2) {
            list.remove(list.size() - 1);
        }
        Intrinsics.checkNotNull(list);
        return new ChunkedListLoader.LoadResult<>(list, z2, j);
    }
}
