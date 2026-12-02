package com.lumiyaviewer.lumiya.ui.chat;

import kotlin.text.KtTextDefaults;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Environment;
import androidx.exifinterface.media.ExifInterface;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import de.greenrobot.dao.query.LazyList;
import java.io.File;
import java.io.FileOutputStream;
import java.text.DateFormat;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: ExportChatHistoryTask.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000j\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0010\u0018\u0000 '2\u0016\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u0003\u0012\u0006\u0012\u0004\u0018\u00010\u00040\u00012\u00020\u0005:\u0001'B\r\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ#\u0010\u0016\u001a\u0004\u0018\u00010\u00042\u0012\u0010\u0017\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u00020\u0018\"\u00020\u0002H\u0014¢\u0006\u0002\u0010\u0019J\u0010\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001dH\u0016J\b\u0010\u001e\u001a\u00020\u001bH\u0014J\u0010\u0010\u001f\u001a\u00020\u001b2\u0006\u0010 \u001a\u00020!H\u0002J\u0012\u0010\"\u001a\u00020\u001b2\b\u0010#\u001a\u0004\u0018\u00010\u0004H\u0014J\b\u0010$\u001a\u00020\u001bH\u0014J\u0012\u0010%\u001a\u00020\u000b2\b\u0010&\u001a\u0004\u0018\u00010\u000bH\u0002R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0015X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006("}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ExportChatHistoryTask;", "Landroid/os/AsyncTask;", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "Ljava/lang/Void;", "Lcom/lumiyaviewer/lumiya/ui/chat/ExportResult;", "Landroid/content/DialogInterface$OnCancelListener;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "gotChatterName", "Ljava/util/concurrent/atomic/AtomicReference;", "", "isNameReady", "Ljava/util/concurrent/atomic/AtomicBoolean;", "nameReadyCondition", "Ljava/util/concurrent/locks/Condition;", "nameReadyLock", "Ljava/util/concurrent/locks/Lock;", "onChatterNameUpdated", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;", "progressDialog", "Landroid/app/ProgressDialog;", "doInBackground", "chatterIDArr", "", "([Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;)Lcom/lumiyaviewer/lumiya/ui/chat/ExportResult;", "onCancel", "", "dialogInterface", "Landroid/content/DialogInterface;", "onCancelled", "onChatterNameResolved", "chatterNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "onPostExecute", "exportResult", "onPreExecute", "sanitizeName", "str", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ExportChatHistoryTask extends AsyncTask<ChatterID, Void, ExportResult> implements DialogInterface.OnCancelListener {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String forbiddenChars = "./\\*?:\"'~";
    private final Context context;
    private final AtomicReference<String> gotChatterName;
    private final AtomicBoolean isNameReady;
    private final Condition nameReadyCondition;
    private final Lock nameReadyLock;
    private final ChatterNameRetriever.OnChatterNameUpdated onChatterNameUpdated;
    private ProgressDialog progressDialog;

    public ExportChatHistoryTask(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.nameReadyLock = new ReentrantLock();
        Condition conditionNewCondition = this.nameReadyLock.newCondition();
        Intrinsics.checkNotNullExpressionValue(conditionNewCondition, "newCondition(...)");
        this.nameReadyCondition = conditionNewCondition;
        this.isNameReady = new AtomicBoolean();
        this.gotChatterName = new AtomicReference<>();
        this.onChatterNameUpdated = new ChatterNameRetriever.OnChatterNameUpdated() { // from class: com.lumiyaviewer.lumiya.ui.chat.ExportChatHistoryTask$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
            public final void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
                ExportChatHistoryTask.onChatterNameUpdated$lambda$0(ExportChatHistoryTask.this, chatterNameRetriever);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onChatterNameUpdated$lambda$0(ExportChatHistoryTask this$0, ChatterNameRetriever chatterNameRetriever) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
        this$0.onChatterNameResolved(chatterNameRetriever);
    }

    private final void onChatterNameResolved(ChatterNameRetriever chatterNameRetriever) {
        try {
            this.nameReadyLock.lock();
            this.isNameReady.set(true);
            this.gotChatterName.set(chatterNameRetriever.getResolvedName());
            this.nameReadyCondition.signal();
        } finally {
            this.nameReadyLock.unlock();
        }
    }

    private final String sanitizeName(String str) {
        String name = str;
        if (name == null) {
            name = "";
        }
        StringBuilder sb = new StringBuilder();
        int length = name.length();
        for (int i = 0; i < length; i++) {
            char charAt = name.charAt(i);
            if (Intrinsics.compare((int) charAt, 32) < 0) {
                charAt = ' ';
            }
            if (Intrinsics.compare((int) charAt, 127) > 0) {
                charAt = '_';
            }
            if (KtTextDefaults.indexOf$default((CharSequence) forbiddenChars, charAt, 0, false, 6, (Object) null) < 0) {
                sb.append(charAt);
            }
        }
        String string = sb.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        String trim = StringsKt.trim((CharSequence) string).toString();
        return trim.length() == 0 ? "Chat Log" : trim;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.os.AsyncTask
    public ExportResult doInBackground(ChatterID... chatterIDArr) {
        ChatterID chatterID;
        UserManager userManager;
        ChatterID[] chatterIDArr2;
        File file = null;
        UserManager userManager2 = null;
        FileOutputStream fileOutputStream = null;
        UserManager userManager3 = null;
        ChatterID[] chatterIDArr3 = chatterIDArr;
        String str = "] ";
        Intrinsics.checkNotNullParameter(chatterIDArr3, "chatterIDArr");
        Throwable thShared = null;
        Exception eShared = null;
        if (chatterIDArr3.length != 1 || (userManager = (chatterID = chatterIDArr3[0]).getUserManager()) == null) {
            return null;
        }
        UserManager userManager4 = userManager;
        ChatterNameRetriever chatterNameRetriever = new ChatterNameRetriever(chatterID, this.onChatterNameUpdated, UIThreadExecutor.INSTANCE.getInstance(), false, 8, null);
        {
            try {
                this.nameReadyLock.lock();
                while (!this.isNameReady.get()) {
                    try {
                        if (isCancelled()) {
                            break;
                        }
                        this.nameReadyCondition.await();
                    } catch (InterruptedException th) {
                        this.nameReadyLock.unlock();
                        throw new RuntimeException(th);
                    }
                }
                {
                    this.nameReadyLock.unlock();
                    chatterNameRetriever.dispose();
                    if (isCancelled()) {
                        return null;
                    }
                    File file2 = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "Lumiya");
                    File file3 = new File(file2, "Chat Logs");
                    File file4 = new File(file3, sanitizeName(this.gotChatterName.get()) + ".txt");
                    DateFormat dateTimeInstance = DateFormat.getDateTimeInstance(2, 2);
                    try {
                        file2.mkdirs();
                        file3.mkdirs();
                        FileOutputStream fileOutputStream2 = null;
                        LazyList<ChatMessage> messages = null;
                        try {
                            try {
                                fileOutputStream2 = new FileOutputStream(file4, false);
                                try {
                                    messages = userManager4.getChatterList().getActiveChattersManager().getMessages(chatterID);
                                    if (messages != null) {
                                        Iterator<ChatMessage> it = messages.iterator();
                                        Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
                                        userManager4 = userManager4;
                                        while (true) {
                                            if (!it.hasNext()) {
                                                fileOutputStream = fileOutputStream2;
                                                userManager3 = userManager4;
                                                break;
                                            }
                                            Iterator<ChatMessage> it2 = it;
                                            SLChatEvent sLChatEventLoadFromDatabaseObject = SLChatEvent.INSTANCE.loadFromDatabaseObject(it.next(), userManager4.getUserID());
                                            if (sLChatEventLoadFromDatabaseObject != null) {
                                                UserManager userManager5 = userManager4;
                                                try {
                                                    byte[] bytes = ('[' + dateTimeInstance.format(sLChatEventLoadFromDatabaseObject.getTimestampField()) + "] " + ((Object) sLChatEventLoadFromDatabaseObject.getPlainTextMessage(this.context, userManager5, false)) + '\n').getBytes(Charsets.UTF_8);
                                                    Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
                                                    fileOutputStream = fileOutputStream2;
                                                    try {
                                                        fileOutputStream.write(bytes);
                                                        userManager3 = userManager5;
                                                    } catch (Throwable th2) {
                                                        thShared = th2;
                                                        fileOutputStream2 = fileOutputStream;
                                                        if (messages != null) {
                                                            messages.close();
                                                        }
                                                        if (fileOutputStream2 != null) {
                                                            fileOutputStream2.close();
                                                        }
                                                        throw new RuntimeException(thShared);
                                                    }
                                                } catch (Throwable th3) {
                                                    thShared = th3;
                                                }
                                            } else {
                                                fileOutputStream = fileOutputStream2;
                                                userManager3 = userManager4;
                                            }
                                            if (isCancelled()) {
                                                break;
                                            }
                                            fileOutputStream2 = fileOutputStream;
                                            chatterNameRetriever = chatterNameRetriever;
                                            it = it2;
                                            userManager4 = userManager3;
                                        }
                                    } else {
                                        fileOutputStream = fileOutputStream2;
                                        userManager3 = userManager4;
                                    }
                                    if (messages != null) {
                                        messages.close();
                                    }
                                    fileOutputStream.close();
                                    file = file4;
                                    userManager2 = userManager3;
                                } catch (Throwable th4) {
                                    thShared = th4;
                                }
                            } catch (Throwable th5) {
                                thShared = th5;
                            }
                        } catch (Exception e) {
                            e = e;
                            chatterIDArr2 = chatterIDArr3;
                            Debug.Warning(e);
                            file = null;
                            userManager2 = userManager3;
                        }
                    } catch (Exception e2) {
                        eShared = e2;
                        chatterIDArr2 = chatterIDArr3;
                    }
                    if (isCancelled()) {
                        return null;
                    }
                    if (file != null) {
                        return new ExportResult(file, (String) INSTANCE.nullValue(), (String) INSTANCE.nullValue());
                    }
                    String str2 = sanitizeName(this.gotChatterName.get()) + ".txt";
                    StringBuilder sb = new StringBuilder();
                    LazyList<ChatMessage> messages2 = userManager2.getChatterList().getActiveChattersManager().getMessages(chatterID);
                    if (messages2 != null) {
                        Iterator<ChatMessage> it3 = messages2.iterator();
                        Intrinsics.checkNotNullExpressionValue(it3, "iterator(...)");
                        while (it3.hasNext()) {
                            File file5 = file;
                            SLChatEvent sLChatEventLoadFromDatabaseObject2 = SLChatEvent.INSTANCE.loadFromDatabaseObject(it3.next(), userManager2.getUserID());
                            if (sLChatEventLoadFromDatabaseObject2 != null) {
                                sb.append("[").append(dateTimeInstance.format(sLChatEventLoadFromDatabaseObject2.getTimestampField())).append(str).append(sLChatEventLoadFromDatabaseObject2.getPlainTextMessage(this.context, userManager2, false).toString()).append("\n");
                            }
                            if (isCancelled()) {
                                break;
                            }
                            file = file5;
                            str = str;
                        }
                    }
                    String string = sb.toString();
                    Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
                    if (isCancelled()) {
                        return null;
                    }
                    return new ExportResult((File) INSTANCE.nullValue(), string, str2);
                }
            } catch (Throwable th6) {
                thShared = th6;
            }
        }
        return null;
    }

    @Override // android.content.DialogInterface.OnCancelListener
    public void onCancel(DialogInterface dialogInterface) {
        Intrinsics.checkNotNullParameter(dialogInterface, "dialogInterface");
        cancel(false);
        try {
            this.nameReadyLock.lock();
            this.nameReadyCondition.signal();
        } finally {
            this.nameReadyLock.unlock();
        }
    }

    @Override // android.os.AsyncTask
    protected void onCancelled() {
        ProgressDialog progressDialog = this.progressDialog;
        if (progressDialog != null) {
            progressDialog.dismiss();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    public void onPostExecute(ExportResult exportResult) {
        ProgressDialog progressDialog = this.progressDialog;
        if (progressDialog != null) {
            progressDialog.dismiss();
        }
        if (exportResult != null) {
            Intent intent = new Intent();
            intent.setAction("android.intent.action.SEND");
            intent.setType("text/plain");
            if (exportResult.outputFile != null) {
                Debug.Printf("Export: exported as stream %s", exportResult.outputFile);
                intent.putExtra("android.intent.extra.STREAM", Uri.fromFile(exportResult.outputFile));
            } else {
                Debug.Printf("Export: exported as text, %d bytes", Integer.valueOf(exportResult.rawText.length()));
                intent.putExtra("android.intent.extra.TEXT", exportResult.rawText);
                intent.putExtra("android.intent.extra.SUBJECT", exportResult.rawTextTitle);
            }
            this.context.startActivity(Intent.createChooser(intent, this.context.getText(R.string.export_chat_history_to)));
        }
    }

    @Override // android.os.AsyncTask
    protected void onPreExecute() {
        this.progressDialog = ProgressDialog.show(this.context, this.context.getString(R.string.please_wait_title), this.context.getString(R.string.exporting_chat_history), true, true, this);
    }

    /* JADX INFO: compiled from: ExportChatHistoryTask.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0005\u001a\u0002H\u0006\"\u0004\b\u0000\u0010\u0006H\u0002¢\u0006\u0002\u0010\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ExportChatHistoryTask$Companion;", "", "()V", "forbiddenChars", "", "nullValue", ExifInterface.GPS_DIRECTION_TRUE, "()Ljava/lang/Object;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final <T> T nullValue() {
            return null;
        }
    }
}
