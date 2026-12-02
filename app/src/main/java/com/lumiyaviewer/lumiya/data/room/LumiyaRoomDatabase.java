package com.lumiyaviewer.lumiya.data.room;

import android.content.Context;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import java.io.File;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LumiyaRoomDatabase.kt */
/* JADX INFO: loaded from: classes15.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b'\u0018\u0000 \t2\u00020\u0001:\u0001\tB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\b\u0010\u0005\u001a\u00020\u0006H&J\b\u0010\u0007\u001a\u00020\bH&¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/data/room/LumiyaRoomDatabase;", "Landroidx/room/RoomDatabase;", "()V", "cachedResponseDao", "Lcom/lumiyaviewer/lumiya/data/room/CachedResponseRoomDao;", "searchGridResultDao", "Lcom/lumiyaviewer/lumiya/data/room/SearchGridResultRoomDao;", "userPicDao", "Lcom/lumiyaviewer/lumiya/data/room/UserPicRoomDao;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class LumiyaRoomDatabase extends RoomDatabase {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final LumiyaRoomDatabase open(Context context, File file) {
        return INSTANCE.open(context, file);
    }

    public abstract CachedResponseRoomDao cachedResponseDao();

    public abstract SearchGridResultRoomDao searchGridResultDao();

    public abstract UserPicRoomDao userPicDao();

    /* JADX INFO: compiled from: LumiyaRoomDatabase.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0007¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/data/room/LumiyaRoomDatabase$Companion;", "", "()V", "open", "Lcom/lumiyaviewer/lumiya/data/room/LumiyaRoomDatabase;", "context", "Landroid/content/Context;", "dbFile", "Ljava/io/File;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final LumiyaRoomDatabase open(Context context, File dbFile) {
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(dbFile, "dbFile");
            return (LumiyaRoomDatabase) Room.databaseBuilder(context, LumiyaRoomDatabase.class, dbFile.getName()).fallbackToDestructiveMigration().build();
        }
    }
}
