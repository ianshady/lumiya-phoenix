package com.lumiyaviewer.lumiya.slproto.modules.mutelist;

import com.google.common.base.Predicate;
import com.google.common.collect.FluentIterable;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Ordering;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.utils.SimpleStringParser;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Map;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: MuteListData.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000L\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000 \u001d2\u00020\u0001:\u0001\u001dB\u0007\b\u0016¢\u0006\u0002\u0010\u0002B/\b\u0016\u0012\u0012\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004\u0012\u0012\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u00060\u0004¢\u0006\u0002\u0010\tB\u0011\b\u0016\u0012\b\u0010\n\u001a\u0004\u0018\u00010\u000b¢\u0006\u0002\u0010\fJ\u000e\u0010\u0010\u001a\u00020\u00002\u0006\u0010\u0011\u001a\u00020\u0006J\u000e\u0010\u0012\u001a\u00020\u00002\u0006\u0010\u0011\u001a\u00020\u0006J\f\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00060\u0014J\u0018\u0010\u0015\u001a\u00020\u00162\b\u0010\u0017\u001a\u0004\u0018\u00010\u00182\u0006\u0010\u0019\u001a\u00020\u001aJ\u000e\u0010\u001b\u001a\u00020\u00162\u0006\u0010\u001c\u001a\u00020\bR\u001a\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000f\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u00060\u000eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/MuteListData;", "", "()V", "map", "", "Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/MuteListKey;", "Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/MuteListEntry;", "map2", "", "(Ljava/util/Map;Ljava/util/Map;)V", "bArr", "", "([B)V", "muteList", "Lcom/google/common/collect/ImmutableMap;", "muteListNames", "Block", "muteListEntry", "Unblock", "getMuteList", "Lcom/google/common/collect/ImmutableList;", "isMuted", "", "uuid", "Ljava/util/UUID;", "muteType", "Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/MuteType;", "isMutedByName", "str", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class MuteListData {
    private static final Ordering<MuteListEntry> ordering = new Ordering<MuteListEntry>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.mutelist.MuteListData$Companion$ordering$1
        @Override // com.google.common.collect.Ordering, java.util.Comparator
        public int compare(MuteListEntry muteListEntry, MuteListEntry muteListEntry2) {
            Intrinsics.checkNotNullParameter(muteListEntry, "muteListEntry");
            Intrinsics.checkNotNullParameter(muteListEntry2, "muteListEntry2");
            int viewOrder = muteListEntry.type.getViewOrder() - muteListEntry2.type.getViewOrder();
            if (viewOrder != 0) {
                return viewOrder;
            }
            return StringsKt.compareTo(muteListEntry.name, muteListEntry2.name, true);
        }
    };
    private final ImmutableMap<MuteListKey, MuteListEntry> muteList;
    private final ImmutableMap<String, MuteListEntry> muteListNames;

    public MuteListData() {
        ImmutableMap<MuteListKey, MuteListEntry> immutableMapOf = ImmutableMap.of();
        Intrinsics.checkNotNullExpressionValue(immutableMapOf, "of(...)");
        this.muteList = immutableMapOf;
        ImmutableMap<String, MuteListEntry> immutableMapOf2 = ImmutableMap.of();
        Intrinsics.checkNotNullExpressionValue(immutableMapOf2, "of(...)");
        this.muteListNames = immutableMapOf2;
    }

    public MuteListData(Map<MuteListKey, ? extends MuteListEntry> map, Map<String, ? extends MuteListEntry> map2) {
        Intrinsics.checkNotNullParameter(map, "map");
        Intrinsics.checkNotNullParameter(map2, "map2");
        ImmutableMap<MuteListKey, MuteListEntry> immutableMapCopyOf = ImmutableMap.copyOf((Map) map);
        Intrinsics.checkNotNullExpressionValue(immutableMapCopyOf, "copyOf(...)");
        this.muteList = immutableMapCopyOf;
        ImmutableMap<String, MuteListEntry> immutableMapCopyOf2 = ImmutableMap.copyOf((Map) map2);
        Intrinsics.checkNotNullExpressionValue(immutableMapCopyOf2, "copyOf(...)");
        this.muteListNames = immutableMapCopyOf2;
    }

    public MuteListData(byte[] bArr) {
        int i;
        ImmutableMap.Builder builder = ImmutableMap.builder();
        ImmutableMap.Builder builder2 = ImmutableMap.builder();
        if (bArr != null) {
            try {
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(bArr)));
                while (true) {
                    String readLine = bufferedReader.readLine();
                    if (readLine == null) {
                        break;
                    }
                    SimpleStringParser simpleStringParser = new SimpleStringParser(StringsKt.trim((CharSequence) readLine).toString(), " ");
                    try {
                        int intToken = simpleStringParser.getIntToken(" ");
                        String nextToken = simpleStringParser.nextToken(" ");
                        simpleStringParser.skipAllDelimiters(" ");
                        String nextToken2 = simpleStringParser.nextToken("|");
                        simpleStringParser.skipAllDelimiters("|");
                        try {
                            i = simpleStringParser.getIntToken(" ");
                        } catch (SimpleStringParser.StringParsingException e) {
                            i = 0;
                        }
                        Debug.Printf("MuteList: line '%s' type %d idstring '%s' name '%s' flags %d", StringsKt.trim((CharSequence) readLine).toString(), Integer.valueOf(intToken), nextToken, nextToken2, Integer.valueOf(i));
                        if (intToken >= 0 && intToken < MuteType.INSTANCE.valuesCustom().length) {
                            MuteType muteType = MuteType.INSTANCE.valuesCustom()[intToken];
                            UUID uuidFromString = UUID.fromString(nextToken);
                            Intrinsics.checkNotNullExpressionValue(uuidFromString, "fromString(...)");
                            MuteListEntry muteListEntry = new MuteListEntry(muteType, uuidFromString, nextToken2, i);
                            if (muteType == MuteType.BY_NAME) {
                                builder2.put(nextToken2, muteListEntry);
                            } else {
                                builder.put(new MuteListKey(muteListEntry), muteListEntry);
                            }
                        }
                    } catch (SimpleStringParser.StringParsingException e2) {
                        Debug.Warning(e2);
                    }
                }
            } catch (IOException e3) {
                Debug.Warning(e3);
            }
        }
        ImmutableMap<MuteListKey, MuteListEntry> immutableMapBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableMapBuild, "build(...)");
        this.muteList = immutableMapBuild;
        ImmutableMap<String, MuteListEntry> immutableMapBuild2 = builder2.build();
        Intrinsics.checkNotNullExpressionValue(immutableMapBuild2, "build(...)");
        this.muteListNames = immutableMapBuild2;
    }

    public final MuteListData Block(final MuteListEntry muteListEntry) {
        Intrinsics.checkNotNullParameter(muteListEntry, "muteListEntry");
        final MuteListKey muteListKey = new MuteListKey(muteListEntry);
        if (muteListKey.muteType == MuteType.BY_NAME) {
            ImmutableMap.Builder builder = ImmutableMap.builder();
            builder.putAll(FluentIterable.from(this.muteListNames.entrySet()).filter(new Predicate() { // from class: com.lumiyaviewer.lumiya.slproto.modules.mutelist.MuteListData$$ExternalSyntheticLambda2
                @Override // com.google.common.base.Predicate
                public final boolean apply(Object obj) {
                    return MuteListData.Block$lambda$0(muteListEntry, (Map.Entry) obj);
                }
            }));
            builder.put(muteListEntry.name, muteListEntry);
            ImmutableMap<MuteListKey, MuteListEntry> immutableMap = this.muteList;
            ImmutableMap immutableMapBuild = builder.build();
            Intrinsics.checkNotNullExpressionValue(immutableMapBuild, "build(...)");
            return new MuteListData(immutableMap, immutableMapBuild);
        }
        ImmutableMap.Builder builder2 = ImmutableMap.builder();
        builder2.putAll(FluentIterable.from(this.muteList.entrySet()).filter(new Predicate() { // from class: com.lumiyaviewer.lumiya.slproto.modules.mutelist.MuteListData$$ExternalSyntheticLambda3
            @Override // com.google.common.base.Predicate
            public final boolean apply(Object obj) {
                return MuteListData.Block$lambda$1(muteListKey, (Map.Entry) obj);
            }
        }));
        builder2.put(muteListKey, muteListEntry);
        ImmutableMap immutableMapBuild2 = builder2.build();
        Intrinsics.checkNotNullExpressionValue(immutableMapBuild2, "build(...)");
        return new MuteListData(immutableMapBuild2, this.muteListNames);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean Block$lambda$0(MuteListEntry muteListEntry, Map.Entry entry) {
        Intrinsics.checkNotNullParameter(muteListEntry, "$muteListEntry");
        Intrinsics.checkNotNullParameter(entry, "entry");
        return !Intrinsics.areEqual(entry.getKey(), muteListEntry.name);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean Block$lambda$1(MuteListKey muteListKey, Map.Entry entry) {
        Intrinsics.checkNotNullParameter(muteListKey, "$muteListKey");
        Intrinsics.checkNotNullParameter(entry, "entry");
        return !Intrinsics.areEqual(entry.getKey(), muteListKey);
    }

    public final MuteListData Unblock(final MuteListEntry muteListEntry) {
        Intrinsics.checkNotNullParameter(muteListEntry, "muteListEntry");
        final MuteListKey muteListKey = new MuteListKey(muteListEntry);
        if (muteListKey.muteType == MuteType.BY_NAME) {
            ImmutableMap.Builder builder = ImmutableMap.builder();
            builder.putAll(FluentIterable.from(this.muteListNames.entrySet()).filter(new Predicate() { // from class: com.lumiyaviewer.lumiya.slproto.modules.mutelist.MuteListData$$ExternalSyntheticLambda0
                @Override // com.google.common.base.Predicate
                public final boolean apply(Object obj) {
                    return MuteListData.Unblock$lambda$2(muteListEntry, (Map.Entry) obj);
                }
            }));
            ImmutableMap<MuteListKey, MuteListEntry> immutableMap = this.muteList;
            ImmutableMap immutableMapBuild = builder.build();
            Intrinsics.checkNotNullExpressionValue(immutableMapBuild, "build(...)");
            return new MuteListData(immutableMap, immutableMapBuild);
        }
        ImmutableMap.Builder builder2 = ImmutableMap.builder();
        builder2.putAll(FluentIterable.from(this.muteList.entrySet()).filter(new Predicate() { // from class: com.lumiyaviewer.lumiya.slproto.modules.mutelist.MuteListData$$ExternalSyntheticLambda1
            @Override // com.google.common.base.Predicate
            public final boolean apply(Object obj) {
                return MuteListData.Unblock$lambda$3(muteListKey, (Map.Entry) obj);
            }
        }));
        ImmutableMap immutableMapBuild2 = builder2.build();
        Intrinsics.checkNotNullExpressionValue(immutableMapBuild2, "build(...)");
        return new MuteListData(immutableMapBuild2, this.muteListNames);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean Unblock$lambda$2(MuteListEntry muteListEntry, Map.Entry entry) {
        Intrinsics.checkNotNullParameter(muteListEntry, "$muteListEntry");
        Intrinsics.checkNotNullParameter(entry, "entry");
        return !Intrinsics.areEqual(entry.getKey(), muteListEntry.name);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean Unblock$lambda$3(MuteListKey muteListKey, Map.Entry entry) {
        Intrinsics.checkNotNullParameter(muteListKey, "$muteListKey");
        Intrinsics.checkNotNullParameter(entry, "entry");
        return !Intrinsics.areEqual(entry.getKey(), muteListKey);
    }

    public final ImmutableList<MuteListEntry> getMuteList() {
        ImmutableList.Builder builder = ImmutableList.builder();
        builder.addAll((Iterable) this.muteList.values());
        builder.addAll((Iterable) this.muteListNames.values());
        ImmutableList immutableListImmutableSortedCopy = ordering.immutableSortedCopy(builder.build());
        Intrinsics.checkNotNullExpressionValue(immutableListImmutableSortedCopy, "immutableSortedCopy(...)");
        return immutableListImmutableSortedCopy;
    }

    public final boolean isMuted(UUID uuid, MuteType muteType) {
        Intrinsics.checkNotNullParameter(muteType, "muteType");
        return this.muteList.containsKey(new MuteListKey(muteType, uuid));
    }

    public final boolean isMutedByName(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        return this.muteListNames.containsKey(str);
    }
}
