package com.lumiyaviewer.lumiya.ui.inventory;

import android.graphics.Bitmap;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UploadImageParams.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0007¢\u0006\u0002\u0010\tR\u0010\u0010\u0006\u001a\u00020\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u00020\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/UploadImageParams;", "", "name", "", "bitmap", "Landroid/graphics/Bitmap;", "agentUUID", "Ljava/util/UUID;", "folderID", "(Ljava/lang/String;Landroid/graphics/Bitmap;Ljava/util/UUID;Ljava/util/UUID;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class UploadImageParams {
    public final UUID agentUUID;
    public final Bitmap bitmap;
    public final UUID folderID;
    public final String name;

    public UploadImageParams(String name, Bitmap bitmap, UUID agentUUID, UUID folderID) {
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(bitmap, "bitmap");
        Intrinsics.checkNotNullParameter(agentUUID, "agentUUID");
        Intrinsics.checkNotNullParameter(folderID, "folderID");
        this.name = name;
        this.bitmap = bitmap;
        this.agentUUID = agentUUID;
        this.folderID = folderID;
    }
}
