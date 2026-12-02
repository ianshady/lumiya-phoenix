package com.firestorm.abusereport.screenshot;

import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ScreenshotProvider.kt */
/* JADX INFO: loaded from: classes4.dex */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0012\n\u0002\b\u0003\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0010\u000e\n\u0000\u0018\u00002\u00020\u0001B-\u0012\u0012\b\u0002\u0010\u0002\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u0004\u0018\u00010\u0003\u0012\u0012\b\u0002\u0010\u0005\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u0004\u0018\u00010\u0003¢\u0006\u0002\u0010\u0006J\n\u0010\n\u001a\u0004\u0018\u00010\u0004H\u0016J\b\u0010\u000b\u001a\u00020\fH\u0016J\b\u0010\r\u001a\u00020\u000eH\u0016J\n\u0010\u000f\u001a\u0004\u0018\u00010\u0004H\u0016J\"\u0010\u0010\u001a\u0004\u0018\u00010\t2\u0006\u0010\u0011\u001a\u00020\u00042\u0006\u0010\u0012\u001a\u00020\t2\u0006\u0010\u0013\u001a\u00020\u0014H\u0016R\u0018\u0010\u0005\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0018\u0010\u0002\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/firestorm/abusereport/screenshot/DefaultScreenshotProvider;", "Lcom/firestorm/abusereport/screenshot/ScreenshotProvider;", "screenshotSupplier", "Lkotlin/Function0;", "", "previousScreenshotSupplier", "(Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;)V", "tempFiles", "", "Ljava/io/File;", "captureScreenshot", "cleanupTemporaryFiles", "", "hasPreviousScreenshot", "", "loadPreviousScreenshot", "saveTemporaryScreenshot", "bytes", "workingDir", "filename", "", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DefaultScreenshotProvider implements ScreenshotProvider {
    private final Function0<byte[]> previousScreenshotSupplier;
    private final Function0<byte[]> screenshotSupplier;
    private final List<File> tempFiles;

    /* JADX WARN: Multi-variable type inference failed */
    public DefaultScreenshotProvider() {
        this(null, null, 3, null);
    }

    public DefaultScreenshotProvider(Function0<byte[]> function0, Function0<byte[]> function1) {
        this.screenshotSupplier = function0;
        this.previousScreenshotSupplier = function1;
        this.tempFiles = new ArrayList();
    }

    public /* synthetic */ DefaultScreenshotProvider(Function0 function0, Function0 function1, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this((i & 1) != 0 ? null : function0, (i & 2) != 0 ? null : function1);
    }

    @Override // com.firestorm.abusereport.screenshot.ScreenshotProvider
    public byte[] captureScreenshot() {
        Function0<byte[]> function0 = this.screenshotSupplier;
        if (function0 != null) {
            return function0.invoke();
        }
        return null;
    }

    @Override // com.firestorm.abusereport.screenshot.ScreenshotProvider
    public boolean hasPreviousScreenshot() {
        Function0<byte[]> function0 = this.previousScreenshotSupplier;
        return (function0 != null ? function0.invoke() : null) != null;
    }

    @Override // com.firestorm.abusereport.screenshot.ScreenshotProvider
    public byte[] loadPreviousScreenshot() {
        Function0<byte[]> function0 = this.previousScreenshotSupplier;
        if (function0 != null) {
            return function0.invoke();
        }
        return null;
    }

    @Override // com.firestorm.abusereport.screenshot.ScreenshotProvider
    public File saveTemporaryScreenshot(byte[] bytes, File workingDir, String filename) {
        Intrinsics.checkNotNullParameter(bytes, "bytes");
        Intrinsics.checkNotNullParameter(workingDir, "workingDir");
        Intrinsics.checkNotNullParameter(filename, "filename");
        try {
            if (!workingDir.exists()) {
                workingDir.mkdirs();
            }
            File tempFile = new File(workingDir, filename);
            FilesKt.writeBytes(tempFile, bytes);
            synchronized (this.tempFiles) {
                this.tempFiles.add(tempFile);
            }
            return tempFile;
        } catch (Exception e) {
            return null;
        }
    }

    @Override // com.firestorm.abusereport.screenshot.ScreenshotProvider
    public void cleanupTemporaryFiles() {
        synchronized (this.tempFiles) {
            Iterator<File> it = this.tempFiles.iterator();
            while (it.hasNext()) {
                File file = it.next();
                try {
                    if (file.exists()) {
                        file.delete();
                    }
                } catch (Exception e) {
                }
                it.remove();
            }
            Unit unit = Unit.INSTANCE;
        }
    }
}
