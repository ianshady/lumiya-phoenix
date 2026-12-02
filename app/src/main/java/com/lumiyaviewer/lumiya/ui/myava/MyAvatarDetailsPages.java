package com.lumiyaviewer.lumiya.ui.myava;

import com.lumiyaviewer.lumiya.phoenix.R;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX INFO: compiled from: MyAvatarDetailsPages.kt */
/* JADX INFO: loaded from: classes9.dex */
@Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0002\b\u0007\b\u0080\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u0005\u001a\u00020\u0003R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\t¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/myava/MyAvatarDetailsPages;", "", "titleResource", "", "(Ljava/lang/String;II)V", "getTitleResource", "pageProfile", "pageOutfits", "pageBlockList", "pageBalance", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum MyAvatarDetailsPages {
    pageProfile(R.string.my_profile_fragment_title),
    pageOutfits(R.string.my_outfits_fragment_title),
    pageBlockList(R.string.block_list_fragment_title),
    pageBalance(-1);

    private final int titleResource;
    private static final /* synthetic */ MyAvatarDetailsPages[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    public static EnumEntries<MyAvatarDetailsPages> getEntries() {
        return $ENTRIES;
    }

    MyAvatarDetailsPages(int titleResource) {
        this.titleResource = titleResource;
    }

    public final int getTitleResource() {
        return this.titleResource;
    }
}
