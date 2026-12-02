package com.lumiyaviewer.lumiya.ui.chat;

import java.io.File;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ExportResult.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\b\u0000\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005¢\u0006\u0002\u0010\u0007R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ExportResult;", "", "outputFile", "Ljava/io/File;", "rawText", "", "rawTextTitle", "(Ljava/io/File;Ljava/lang/String;Ljava/lang/String;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ExportResult {
    public final File outputFile;
    public final String rawText;
    public final String rawTextTitle;

    public ExportResult(File outputFile, String rawText, String rawTextTitle) {
        Intrinsics.checkNotNullParameter(outputFile, "outputFile");
        Intrinsics.checkNotNullParameter(rawText, "rawText");
        Intrinsics.checkNotNullParameter(rawTextTitle, "rawTextTitle");
        this.outputFile = outputFile;
        this.rawText = rawText;
        this.rawTextTitle = rawTextTitle;
    }
}
