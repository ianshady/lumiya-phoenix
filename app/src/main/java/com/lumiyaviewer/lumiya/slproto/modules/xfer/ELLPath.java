package com.lumiyaviewer.lumiya.slproto.modules.xfer;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX INFO: compiled from: ELLPath.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0011\n\u0002\b\u0014\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u0005\u001a\u00020\u0003J\u0011\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00000\u0007¢\u0006\u0002\u0010\bR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000j\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012j\u0002\b\u0013j\u0002\b\u0014j\u0002\b\u0015j\u0002\b\u0016j\u0002\b\u0017j\u0002\b\u0018j\u0002\b\u0019j\u0002\b\u001a¨\u0006\u001b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/ELLPath;", "", "code", "", "(Ljava/lang/String;II)V", "getCode", "valuesCustom", "", "()[Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/ELLPath;", "LL_PATH_NONE", "LL_PATH_USER_SETTINGS", "LL_PATH_APP_SETTINGS", "LL_PATH_PER_SL_ACCOUNT", "LL_PATH_CACHE", "LL_PATH_CHARACTER", "LL_PATH_HELP", "LL_PATH_LOGS", "LL_PATH_TEMP", "LL_PATH_SKINS", "LL_PATH_TOP_SKIN", "LL_PATH_CHAT_LOGS", "LL_PATH_PER_ACCOUNT_CHAT_LOGS", "LL_PATH_USER_SKIN", "LL_PATH_LOCAL_ASSETS", "LL_PATH_EXECUTABLE", "LL_PATH_DEFAULT_SKIN", "LL_PATH_FONTS", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum ELLPath {
    LL_PATH_NONE(0),
    LL_PATH_USER_SETTINGS(1),
    LL_PATH_APP_SETTINGS(2),
    LL_PATH_PER_SL_ACCOUNT(3),
    LL_PATH_CACHE(4),
    LL_PATH_CHARACTER(5),
    LL_PATH_HELP(6),
    LL_PATH_LOGS(7),
    LL_PATH_TEMP(8),
    LL_PATH_SKINS(9),
    LL_PATH_TOP_SKIN(10),
    LL_PATH_CHAT_LOGS(11),
    LL_PATH_PER_ACCOUNT_CHAT_LOGS(12),
    LL_PATH_USER_SKIN(14),
    LL_PATH_LOCAL_ASSETS(15),
    LL_PATH_EXECUTABLE(16),
    LL_PATH_DEFAULT_SKIN(17),
    LL_PATH_FONTS(18);

    private final int code;
    private static final /* synthetic */ ELLPath[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    public static EnumEntries<ELLPath> getEntries() {
        return $ENTRIES;
    }

    ELLPath(int code) {
        this.code = code;
    }

    public final ELLPath[] valuesCustom() {
        return values();
    }

    public final int getCode() {
        return this.code;
    }
}
