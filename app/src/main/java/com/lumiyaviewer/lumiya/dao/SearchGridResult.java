package com.lumiyaviewer.lumiya.dao;

import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: SearchGridResult.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u001e\u0018\u00002\u00020\u0001BW\b\u0007\u0012\n\b\u0002\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\n\b\u0002\u0010\b\u001a\u0004\u0018\u00010\u0005\u0012\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\n\u0012\b\b\u0002\u0010\u000b\u001a\u00020\u0007\u0012\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\u0007¢\u0006\u0002\u0010\rR\u001e\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0086\u000e¢\u0006\u0010\n\u0002\u0010\u0012\u001a\u0004\b\u000e\u0010\u000f\"\u0004\b\u0010\u0010\u0011R\u001c\u0010\t\u001a\u0004\u0018\u00010\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0013\u0010\u0014\"\u0004\b\u0015\u0010\u0016R\u001a\u0010\u0006\u001a\u00020\u0007X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0017\u0010\u0018\"\u0004\b\u0019\u0010\u001aR\u001c\u0010\b\u001a\u0004\u0018\u00010\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001b\u0010\u001c\"\u0004\b\u001d\u0010\u001eR\u001a\u0010\u000b\u001a\u00020\u0007X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001f\u0010\u0018\"\u0004\b \u0010\u001aR\u001e\u0010\f\u001a\u0004\u0018\u00010\u0007X\u0086\u000e¢\u0006\u0010\n\u0002\u0010%\u001a\u0004\b!\u0010\"\"\u0004\b#\u0010$R\u001c\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b&\u0010\u001c\"\u0004\b'\u0010\u001e¨\u0006("}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/SearchGridResult;", "", "id", "", "searchUUID", "Ljava/util/UUID;", "itemType", "", "itemUUID", "itemName", "", "levensteinDistance", "memberCount", "(Ljava/lang/Long;Ljava/util/UUID;ILjava/util/UUID;Ljava/lang/String;ILjava/lang/Integer;)V", "getId", "()Ljava/lang/Long;", "setId", "(Ljava/lang/Long;)V", "Ljava/lang/Long;", "getItemName", "()Ljava/lang/String;", "setItemName", "(Ljava/lang/String;)V", "getItemType", "()I", "setItemType", "(I)V", "getItemUUID", "()Ljava/util/UUID;", "setItemUUID", "(Ljava/util/UUID;)V", "getLevensteinDistance", "setLevensteinDistance", "getMemberCount", "()Ljava/lang/Integer;", "setMemberCount", "(Ljava/lang/Integer;)V", "Ljava/lang/Integer;", "getSearchUUID", "setSearchUUID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SearchGridResult {
    private Long id;
    private String itemName;
    private int itemType;
    private UUID itemUUID;
    private int levensteinDistance;
    private Integer memberCount;
    private UUID searchUUID;
    // Build 9.58 transient search-card metadata. These are
    // NOT database columns (no schema change: a greenDAO
    // schema bump drops every table); SLSearch keeps them
    // in an in-memory registry keyed by search and the
    // fragment enriches rows from it. The one value that
    // must survive process death -- event ID / dwell /
    // online -- is also encoded in memberCount by type.
    private boolean online;
    private String subtitle;
    private float dwell;
    private boolean forSale;
    private boolean auction;
    private int eventId;
    private int eventUnixTime;
    private int eventFlags;
    // Build 9.63 transient land/classified meta.
    private int salePrice;
    private int actualArea;
    private int classifiedFlags;
    private int creationDate;
    private int priceForListing;

    public SearchGridResult() {
        this(null, null, 0, null, null, 0, null, 127, null);
    }

    public SearchGridResult(Long l) {
        this(l, null, 0, null, null, 0, null, 126, null);
    }

    public SearchGridResult(Long l, UUID uuid) {
        this(l, uuid, 0, null, null, 0, null, 124, null);
    }

    public SearchGridResult(Long l, UUID uuid, int i) {
        this(l, uuid, i, null, null, 0, null, 120, null);
    }

    public SearchGridResult(Long l, UUID uuid, int i, UUID uuid2) {
        this(l, uuid, i, uuid2, null, 0, null, 112, null);
    }

    public SearchGridResult(Long l, UUID uuid, int i, UUID uuid2, String str) {
        this(l, uuid, i, uuid2, str, 0, null, 96, null);
    }

    public SearchGridResult(Long l, UUID uuid, int i, UUID uuid2, String str, int i2) {
        this(l, uuid, i, uuid2, str, i2, null, 64, null);
    }

    public SearchGridResult(Long id, UUID searchUUID, int itemType, UUID itemUUID, String itemName, int levensteinDistance, Integer memberCount) {
        this.id = id;
        this.searchUUID = searchUUID;
        this.itemType = itemType;
        this.itemUUID = itemUUID;
        this.itemName = itemName;
        this.levensteinDistance = levensteinDistance;
        this.memberCount = memberCount;
    }

    public /* synthetic */ SearchGridResult(Long l, UUID uuid, int i, UUID uuid2, String str, int i2, Integer num, int i3, DefaultConstructorMarker defaultConstructorMarker) {
        this((i3 & 1) != 0 ? null : l, (i3 & 2) != 0 ? null : uuid, (i3 & 4) != 0 ? 0 : i, (i3 & 8) != 0 ? null : uuid2, (i3 & 16) != 0 ? null : str, (i3 & 32) != 0 ? 0 : i2, (i3 & 64) != 0 ? null : num);
    }

    public final Long getId() {
        return this.id;
    }

    public final void setId(Long l) {
        this.id = l;
    }

    public final UUID getSearchUUID() {
        return this.searchUUID;
    }

    public final void setSearchUUID(UUID uuid) {
        this.searchUUID = uuid;
    }

    public final int getItemType() {
        return this.itemType;
    }

    public final void setItemType(int i) {
        this.itemType = i;
    }

    public final UUID getItemUUID() {
        return this.itemUUID;
    }

    public final void setItemUUID(UUID uuid) {
        this.itemUUID = uuid;
    }

    public final String getItemName() {
        return this.itemName;
    }

    public final void setItemName(String str) {
        this.itemName = str;
    }

    public final int getLevensteinDistance() {
        return this.levensteinDistance;
    }

    public final void setLevensteinDistance(int i) {
        this.levensteinDistance = i;
    }

    public final Integer getMemberCount() {
        return this.memberCount;
    }

    public final void setMemberCount(Integer num) {
        this.memberCount = num;
    }

    public final boolean getOnline() {
        return this.online;
    }

    public final void setOnline(boolean online) {
        this.online = online;
    }

    public final String getSubtitle() {
        return this.subtitle;
    }

    public final void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public final float getDwell() {
        return this.dwell;
    }

    public final void setDwell(float dwell) {
        this.dwell = dwell;
    }

    public final boolean getForSale() {
        return this.forSale;
    }

    public final void setForSale(boolean forSale) {
        this.forSale = forSale;
    }

    public final boolean getAuction() {
        return this.auction;
    }

    public final void setAuction(boolean auction) {
        this.auction = auction;
    }

    public final int getEventId() {
        return this.eventId;
    }

    public final void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public final int getEventUnixTime() {
        return this.eventUnixTime;
    }

    public final void setEventUnixTime(int eventUnixTime) {
        this.eventUnixTime = eventUnixTime;
    }

    public final int getEventFlags() {
        return this.eventFlags;
    }

    public final void setEventFlags(int eventFlags) {
        this.eventFlags = eventFlags;
    }

    public final int getSalePrice() {
        return this.salePrice;
    }

    public final void setSalePrice(int salePrice) {
        this.salePrice = salePrice;
    }

    public final int getActualArea() {
        return this.actualArea;
    }

    public final void setActualArea(int actualArea) {
        this.actualArea = actualArea;
    }

    public final int getClassifiedFlags() {
        return this.classifiedFlags;
    }

    public final void setClassifiedFlags(int classifiedFlags) {
        this.classifiedFlags = classifiedFlags;
    }

    public final int getCreationDate() {
        return this.creationDate;
    }

    public final void setCreationDate(int creationDate) {
        this.creationDate = creationDate;
    }

    public final int getPriceForListing() {
        return this.priceForListing;
    }

    public final void setPriceForListing(int priceForListing) {
        this.priceForListing = priceForListing;
    }
}
