package com.lumiyaviewer.lumiya.orm;

import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryOpenHelper;
import java.io.File;
import java.util.HashMap;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: InventoryDBManager.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0014\u0010\t\u001a\u0004\u0018\u00010\u00072\b\u0010\n\u001a\u0004\u0018\u00010\u0006H\u0007R\u000e\u0010\u0003\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R*\u0010\u0004\u001a\u001e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u0005j\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u0007`\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/orm/InventoryDBManager;", "", "()V", "lock", "userDBs", "Ljava/util/HashMap;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/orm/InventoryDB;", "Lkotlin/collections/HashMap;", "getUserInventoryDB", "uuid", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class InventoryDBManager {
    public static final InventoryDBManager INSTANCE = new InventoryDBManager();
    private static final Object lock = new Object();
    private static final HashMap<UUID, InventoryDB> userDBs = new HashMap<>();

    private InventoryDBManager() {
    }

    @JvmStatic
    public static final InventoryDB getUserInventoryDB(UUID uuid) {
        InventoryDB inventoryDB;
        if (uuid == null) {
            return null;
        }
        synchronized (lock) {
            inventoryDB = userDBs.get(uuid);
            if (inventoryDB == null) {
                SLInventoryOpenHelper companion = SLInventoryOpenHelper.INSTANCE.getInstance();
                String absolutePath = new File(GlobalOptions.INSTANCE.getInstance().getCacheDir("database"), "inventory-" + uuid + ".db").getAbsolutePath();
                Intrinsics.checkNotNullExpressionValue(absolutePath, "getAbsolutePath(...)");
                inventoryDB = new InventoryDB(companion.openOrCreateDatabase(absolutePath));
                userDBs.put(uuid, inventoryDB);
            }
        }
        return inventoryDB;
    }
}
