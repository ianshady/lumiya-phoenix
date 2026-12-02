package com.lumiyaviewer.lumiya.utils;

import com.lumiyaviewer.lumiya.Debug;
import java.io.File;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: FileUtils.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/FileUtils;", "", "()V", "clearFolder", "", "file", "Ljava/io/File;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class FileUtils {
    public static final FileUtils INSTANCE = new FileUtils();

    private FileUtils() {
    }

    @JvmStatic
    public static final void clearFolder(File file) {
        File[] listFiles;
        Intrinsics.checkNotNullParameter(file, "file");
        try {
            if (file.exists() && (listFiles = file.listFiles()) != null) {
                for (File child : listFiles) {
                    if (child != null && !Intrinsics.areEqual(child.getName(), "..") && !Intrinsics.areEqual(child.getName(), ".")) {
                        if (child.isDirectory()) {
                            clearFolder(child);
                            Debug.Printf("ClearCache: Deleting directory %s", child.getAbsolutePath());
                            child.delete();
                        } else if (child.isFile()) {
                            Debug.Printf("ClearCache: Deleting file %s", child.getAbsolutePath());
                            child.delete();
                        }
                    }
                }
            }
        } catch (Exception e) {
        }
    }
}
