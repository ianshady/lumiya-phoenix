package com.lumiyaviewer.lumiya.voice.common.model;

import android.os.Bundle;
import com.google.common.collect.Interner;
import com.google.common.collect.Interners;
import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VoiceChatInfo.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0010\n\u0002\u0010\u000e\n\u0002\b\u0003\u0018\u0000 \u001f2\u00020\u0001:\u0002\u001f B\u000f\b\u0012\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B?\b\u0002\u0012\b\b\u0001\u0010\u0005\u001a\u00020\u0006\u0012\b\b\u0001\u0010\u0007\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\t\u0012\n\b\u0001\u0010\n\u001a\u0004\u0018\u00010\u000b\u0012\u0006\u0010\f\u001a\u00020\r\u0012\u0006\u0010\u000e\u001a\u00020\r¢\u0006\u0002\u0010\u000fJ\u0013\u0010\u0019\u001a\u00020\r2\b\u0010\u001a\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\b\u0010\u001b\u001a\u00020\tH\u0016J\u0006\u0010\u001c\u001a\u00020\u0003J\b\u0010\u001d\u001a\u00020\u001eH\u0016R\u0013\u0010\n\u001a\u0004\u0018\u00010\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\f\u001a\u00020\r¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\u0012R\u0011\u0010\u000e\u001a\u00020\r¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0012R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0011\u0010\u0007\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0017¨\u0006!"}, d2 = {"Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChatInfo;", "", "bundle", "Landroid/os/Bundle;", "(Landroid/os/Bundle;)V", "state", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChatInfo$VoiceChatState;", "previousState", "numActiveSpeakers", "", "activeSpeakerID", "Ljava/util/UUID;", "isConference", "", "localMicActive", "(Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChatInfo$VoiceChatState;Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChatInfo$VoiceChatState;ILjava/util/UUID;ZZ)V", "getActiveSpeakerID", "()Ljava/util/UUID;", "()Z", "getLocalMicActive", "getNumActiveSpeakers", "()I", "getPreviousState", "()Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChatInfo$VoiceChatState;", "getState", "equals", "other", "hashCode", "toBundle", "toString", "", "Companion", "VoiceChatState", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class VoiceChatInfo {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final VoiceChatInfo emptyChatState;
    private static final Interner<VoiceChatInfo> interner;
    private final UUID activeSpeakerID;
    private final boolean isConference;
    private final boolean localMicActive;
    private final int numActiveSpeakers;
    private final VoiceChatState previousState;
    private final VoiceChatState state;

    /* JADX INFO: compiled from: VoiceChatInfo.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0006\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChatInfo$VoiceChatState;", "", "(Ljava/lang/String;I)V", "None", "Ringing", "Connecting", "Active", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum VoiceChatState {
        None,
        Ringing,
        Connecting,
        Active;

        private static final /* synthetic */ VoiceChatState[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<VoiceChatState> getEntries() {
            return $ENTRIES;
        }
    }

    public /* synthetic */ VoiceChatInfo(Bundle bundle, DefaultConstructorMarker defaultConstructorMarker) {
        this(bundle);
    }

    public /* synthetic */ VoiceChatInfo(VoiceChatState voiceChatState, VoiceChatState voiceChatState2, int i, UUID uuid, boolean z, boolean z2, DefaultConstructorMarker defaultConstructorMarker) {
        this(voiceChatState, voiceChatState2, i, uuid, z, z2);
    }

    @JvmStatic
    @Nonnull
    public static final VoiceChatInfo create(Bundle bundle) {
        return INSTANCE.create(bundle);
    }

    @JvmStatic
    @Nonnull
    public static final VoiceChatInfo create(@Nonnull VoiceChatState voiceChatState, @Nonnull VoiceChatState voiceChatState2, int i, @Nullable UUID uuid, boolean z, boolean z2) {
        return INSTANCE.create(voiceChatState, voiceChatState2, i, uuid, z, z2);
    }

    @JvmStatic
    @Nonnull
    public static final VoiceChatInfo empty() {
        return INSTANCE.empty();
    }

    private VoiceChatInfo(@Nonnull VoiceChatState state, @Nonnull VoiceChatState previousState, int numActiveSpeakers, @Nullable UUID activeSpeakerID, boolean isConference, boolean localMicActive) {
        this.state = state;
        this.previousState = previousState;
        this.numActiveSpeakers = numActiveSpeakers;
        this.activeSpeakerID = activeSpeakerID;
        this.isConference = isConference;
        this.localMicActive = localMicActive;
    }

    public final VoiceChatState getState() {
        return this.state;
    }

    public final VoiceChatState getPreviousState() {
        return this.previousState;
    }

    public final int getNumActiveSpeakers() {
        return this.numActiveSpeakers;
    }

    public final UUID getActiveSpeakerID() {
        return this.activeSpeakerID;
    }

    /* JADX INFO: renamed from: isConference, reason: from getter */
    public final boolean getIsConference() {
        return this.isConference;
    }

    public final boolean getLocalMicActive() {
        return this.localMicActive;
    }

    /* JADX WARN: Illegal instructions before constructor call */
    private VoiceChatInfo(Bundle bundle) {
        this(VoiceChatState.valueOf(Objects.requireNonNull(bundle.getString("state"))), VoiceChatState.valueOf(Objects.requireNonNull(bundle.getString("previousState"))), bundle.getInt("numActiveSpeakers"), bundle.getString("activeSpeakerID") != null ? UUID.fromString(bundle.getString("activeSpeakerID")) : null, bundle.getBoolean("isConference"), bundle.getBoolean("localMicActive"));
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || !Intrinsics.areEqual(getClass(), other.getClass())) {
            return false;
        }
        if (this.numActiveSpeakers != ((VoiceChatInfo) other).numActiveSpeakers || this.isConference != ((VoiceChatInfo) other).isConference || this.localMicActive != ((VoiceChatInfo) other).localMicActive || this.state != ((VoiceChatInfo) other).state || this.previousState != ((VoiceChatInfo) other).previousState) {
            return false;
        }
        if (this.activeSpeakerID != null) {
            return Intrinsics.areEqual(this.activeSpeakerID, ((VoiceChatInfo) other).activeSpeakerID);
        }
        if (((VoiceChatInfo) other).activeSpeakerID == null) {
            return true;
        }
        return false;
    }

    public int hashCode() {
        boolean z = this.isConference;
        UUID uuid = this.activeSpeakerID;
        return (((z ? 1 : 0) + (((uuid != null ? uuid.hashCode() : 0) + (((((this.state.hashCode() * 31) + this.previousState.hashCode()) * 31) + this.numActiveSpeakers) * 31)) * 31)) * 31) + (this.localMicActive ? 1 : 0);
    }

    public final Bundle toBundle() {
        Bundle $this$toBundle_u24lambda_u241 = new Bundle();
        $this$toBundle_u24lambda_u241.putString("state", this.state.toString());
        $this$toBundle_u24lambda_u241.putString("previousState", this.previousState.toString());
        $this$toBundle_u24lambda_u241.putInt("numActiveSpeakers", this.numActiveSpeakers);
        UUID uuid = this.activeSpeakerID;
        $this$toBundle_u24lambda_u241.putString("activeSpeakerID", uuid != null ? uuid.toString() : null);
        $this$toBundle_u24lambda_u241.putBoolean("isConference", this.isConference);
        $this$toBundle_u24lambda_u241.putBoolean("localMicActive", this.localMicActive);
        return $this$toBundle_u24lambda_u241;
    }

    public String toString() {
        return "VoiceChatInfo{state=" + this.state + ", previousState=" + this.previousState + ", numActiveSpeakers=" + this.numActiveSpeakers + ", activeSpeakerID=" + this.activeSpeakerID + ", isConference=" + this.isConference + ", localMicActive=" + this.localMicActive + '}';
    }

    /* JADX INFO: compiled from: VoiceChatInfo.kt */
    @Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0007\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\tH\u0007J@\u0010\u0007\u001a\u00020\u00042\b\b\u0001\u0010\n\u001a\u00020\u000b2\b\b\u0001\u0010\f\u001a\u00020\u000b2\u0006\u0010\r\u001a\u00020\u000e2\n\b\u0001\u0010\u000f\u001a\u0004\u0018\u00010\u00102\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0012H\u0007J\b\u0010\u0014\u001a\u00020\u0004H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00040\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChatInfo$Companion;", "", "()V", "emptyChatState", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChatInfo;", "interner", "Lcom/google/common/collect/Interner;", "create", "bundle", "Landroid/os/Bundle;", "state", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChatInfo$VoiceChatState;", "previousState", "numActiveSpeakers", "", "activeSpeakerID", "Ljava/util/UUID;", "isConference", "", "localMicActive", "empty", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        @Nonnull
        public final VoiceChatInfo create(Bundle bundle) {
            Intrinsics.checkNotNullParameter(bundle, "bundle");
            Object objIntern = VoiceChatInfo.interner.intern(new VoiceChatInfo(bundle, null));
            Intrinsics.checkNotNullExpressionValue(objIntern, "intern(...)");
            return (VoiceChatInfo) objIntern;
        }

        @JvmStatic
        @Nonnull
        public final VoiceChatInfo create(@Nonnull VoiceChatState state, @Nonnull VoiceChatState previousState, int numActiveSpeakers, @Nullable UUID activeSpeakerID, boolean isConference, boolean localMicActive) {
            Intrinsics.checkNotNullParameter(state, "state");
            Intrinsics.checkNotNullParameter(previousState, "previousState");
            Object objIntern = VoiceChatInfo.interner.intern(new VoiceChatInfo(state, previousState, numActiveSpeakers, activeSpeakerID, isConference, localMicActive, null));
            Intrinsics.checkNotNullExpressionValue(objIntern, "intern(...)");
            return (VoiceChatInfo) objIntern;
        }

        @JvmStatic
        @Nonnull
        public final VoiceChatInfo empty() {
            return VoiceChatInfo.emptyChatState;
        }
    }

    static {
        Interner<VoiceChatInfo> internerNewWeakInterner = Interners.newWeakInterner();
        Intrinsics.checkNotNullExpressionValue(internerNewWeakInterner, "newWeakInterner(...)");
        interner = internerNewWeakInterner;
        VoiceChatInfo voiceChatInfoIntern = interner.intern(new VoiceChatInfo(VoiceChatState.None, VoiceChatState.None, 0, null, false, false));
        Intrinsics.checkNotNullExpressionValue(voiceChatInfoIntern, "intern(...)");
        emptyChatState = voiceChatInfoIntern;
    }
}
