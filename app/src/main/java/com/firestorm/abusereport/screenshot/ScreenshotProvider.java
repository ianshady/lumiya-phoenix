package com.firestorm.abusereport.screenshot;

import java.io.File;
import kotlin.Metadata;

/* JADX INFO: compiled from: ScreenshotProvider.kt */
/* JADX INFO: loaded from: classes4.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\bf\u0018\u00002\u00020\u0001J\n\u0010\u0002\u001a\u0004\u0018\u00010\u0003H&J\b\u0010\u0004\u001a\u00020\u0005H&J\b\u0010\u0006\u001a\u00020\u0007H\u0016J\n\u0010\b\u001a\u0004\u0018\u00010\u0003H\u0016J$\u0010\t\u001a\u0004\u0018\u00010\n2\u0006\u0010\u000b\u001a\u00020\u00032\u0006\u0010\f\u001a\u00020\n2\b\b\u0002\u0010\r\u001a\u00020\u000eH&¨\u0006\u000f"}, d2 = {"Lcom/firestorm/abusereport/screenshot/ScreenshotProvider;", "", "captureScreenshot", "", "cleanupTemporaryFiles", "", "hasPreviousScreenshot", "", "loadPreviousScreenshot", "saveTemporaryScreenshot", "Ljava/io/File;", "bytes", "workingDir", "filename", "", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface ScreenshotProvider {
    byte[] captureScreenshot();

    void cleanupTemporaryFiles();

    boolean hasPreviousScreenshot();

    byte[] loadPreviousScreenshot();

    File saveTemporaryScreenshot(byte[] bytes, File workingDir, String filename);

    /* JADX INFO: compiled from: ScreenshotProvider.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public static final class DefaultImpls {
        public static boolean hasPreviousScreenshot(ScreenshotProvider $this) {
            return false;
        }

        public static byte[] loadPreviousScreenshot(ScreenshotProvider $this) {
            return null;
        }

        public static /* synthetic */ File saveTemporaryScreenshot$default(ScreenshotProvider screenshotProvider, byte[] bArr, File file, String str, int i, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: saveTemporaryScreenshot");
            }
            if ((i & 4) != 0) {
                str = "screen_report_last.png";
            }
            return screenshotProvider.saveTemporaryScreenshot(bArr, file, str);
        }
    }
}
