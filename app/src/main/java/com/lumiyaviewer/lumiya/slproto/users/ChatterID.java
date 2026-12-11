package com.lumiyaviewer.lumiya.slproto.users;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.dao.Chatter;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.GridConnectionManager;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarPropertiesReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupProfileReply;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.settings.NotificationType;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.UUID;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatterID.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000r\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000f\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\n\b&\u0018\u0000 22\u00020\u00012\b\u0012\u0004\u0012\u00020\u00000\u0002:\u0007-./0123B\u000f\b\u0014\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005B\u000f\b\u0014\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0011\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u0000H\u0096\u0002J\b\u0010\u000f\u001a\u00020\rH\u0016J\u0013\u0010\u0010\u001a\u00020\u00112\b\u0010\u000e\u001a\u0004\u0018\u00010\u0012H\u0096\u0002J\b\u0010\u0013\u001a\u00020\u0014H&J\n\u0010\u0015\u001a\u0004\u0018\u00010\u0016H\u0016J\n\u0010\u0017\u001a\u0004\u0018\u00010\u0007H\u0016J,\u0010\u0018\u001a\f\u0012\u0002\b\u0003\u0012\u0002\b\u0003\u0018\u00010\u00192\u0006\u0010\u001a\u001a\u00020\u001b2\b\u0010\u001c\u001a\u0004\u0018\u00010\u001d2\u0006\u0010\u001e\u001a\u00020\u001fH\u0016J\n\u0010 \u001a\u0004\u0018\u00010\u001bH\u0016J\b\u0010!\u001a\u00020\rH\u0016J\b\u0010\"\u001a\u00020\u0011H\u0016J\b\u0010#\u001a\u00020$H\u0016J\u000e\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020(J\b\u0010)\u001a\u00020*H\u0016J\u0018\u0010+\u001a\u00020&2\u0006\u0010\u0003\u001a\u00020\u00042\u0006\u0010,\u001a\u00020\rH\u0016R\u0011\u0010\t\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000b¨\u00064"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "Landroid/os/Parcelable;", "", "parcel", "Landroid/os/Parcel;", "(Landroid/os/Parcel;)V", "uuid", "Ljava/util/UUID;", "(Ljava/util/UUID;)V", "agentUUID", "getAgentUUID", "()Ljava/util/UUID;", "compareTo", "", "other", "describeContents", "equals", "", "", "getChatterType", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterType;", "getConnection", "Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;", "getOptionalChatterUUID", "getPictureID", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "executor", "Ljava/util/concurrent/Executor;", "onChatterPictureIDListener", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$OnChatterPictureIDListener;", "getUserManager", "hashCode", "isValidUUID", "toBundle", "Landroid/os/Bundle;", "toDatabaseObject", "", "chatter", "Lcom/lumiyaviewer/lumiya/dao/Chatter;", "toString", "", "writeToParcel", "flags", "ChatterIDGroup", "ChatterIDLocal", "ChatterIDUser", "ChatterIDWithUUID", "ChatterType", "Companion", "OnChatterPictureIDListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class ChatterID implements Parcelable, Comparable<ChatterID> {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final UUID agentUUID;

    /* JADX INFO: compiled from: ChatterID.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bæ\u0080\u0001\u0018\u00002\u00020\u0001J\u0012\u0010\u0002\u001a\u00020\u00032\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$OnChatterPictureIDListener;", "", "onChatterPictureID", "", "uuid", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnChatterPictureIDListener {
        void onChatterPictureID(UUID uuid);
    }

    @JvmStatic
    public static final ChatterID fromBundle(Bundle bundle) {
        return INSTANCE.fromBundle(bundle);
    }

    @JvmStatic
    public static final ChatterID fromDatabaseObject(UUID uuid, Chatter chatter) {
        return INSTANCE.fromDatabaseObject(uuid, chatter);
    }

    @JvmStatic
    public static final ChatterIDGroup getGroupChatterID(UUID uuid, UUID uuid2) {
        return INSTANCE.getGroupChatterID(uuid, uuid2);
    }

    // BUILD 9.8-diag: ad-hoc conference chatter, keyed by session id.
    @JvmStatic
    public static final ChatterIDConference getConferenceChatterID(UUID uuid, UUID uuid2) {
        return INSTANCE.getConferenceChatterID(uuid, uuid2);
    }

    @JvmStatic
    public static final ChatterIDLocal getLocalChatterID(UUID uuid) {
        return INSTANCE.getLocalChatterID(uuid);
    }

    @JvmStatic
    public static final ChatterIDUser getUserChatterID(UUID uuid, UUID uuid2) {
        return INSTANCE.getUserChatterID(uuid, uuid2);
    }

    public abstract ChatterType getChatterType();

    public final UUID getAgentUUID() {
        return this.agentUUID;
    }

    protected ChatterID(Parcel parcel) {
        Intrinsics.checkNotNullParameter(parcel, "parcel");
        this.agentUUID = UUIDPool.INSTANCE.getUUID(parcel.readLong(), parcel.readLong());
    }

    protected ChatterID(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.agentUUID = uuid;
    }

    /* JADX INFO: compiled from: ChatterID.kt */
    @Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u0000 \u00172\u00020\u0001:\u0001\u0017B\u000f\b\u0010\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u0019\b\u0010\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\u0006¢\u0006\u0002\u0010\bJ\u0013\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\fH\u0096\u0002J\b\u0010\r\u001a\u00020\u000eH\u0016J,\u0010\u000f\u001a\f\u0012\u0002\b\u0003\u0012\u0002\b\u0003\u0018\u00010\u00102\u0006\u0010\u0011\u001a\u00020\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0016¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDGroup;", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDWithUUID;", "parcel", "Landroid/os/Parcel;", "(Landroid/os/Parcel;)V", "uuid", "Ljava/util/UUID;", "uuid2", "(Ljava/util/UUID;Ljava/util/UUID;)V", "equals", "", "other", "", "getChatterType", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterType;", "getPictureID", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "executor", "Ljava/util/concurrent/Executor;", "onChatterPictureIDListener", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$OnChatterPictureIDListener;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class ChatterIDGroup extends ChatterIDWithUUID {
        public static final Parcelable.Creator<ChatterIDGroup> CREATOR = new Parcelable.Creator<ChatterIDGroup>() { // from class: com.lumiyaviewer.lumiya.slproto.users.ChatterID$ChatterIDGroup$Companion$CREATOR$1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public ChatterID.ChatterIDGroup createFromParcel(Parcel parcel) {
                Intrinsics.checkNotNullParameter(parcel, "parcel");
                return new ChatterID.ChatterIDGroup(parcel);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public ChatterID.ChatterIDGroup[] newArray(int size) {
                return new ChatterID.ChatterIDGroup[size];
            }
        };

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ChatterIDGroup(Parcel parcel) {
            super(parcel);
            Intrinsics.checkNotNullParameter(parcel, "parcel");
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ChatterIDGroup(UUID uuid, UUID uuid2) {
            super(uuid, uuid2);
            Intrinsics.checkNotNullParameter(uuid, "uuid");
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterID.ChatterIDWithUUID, com.lumiyaviewer.lumiya.slproto.users.ChatterID
        public boolean equals(Object other) {
            if (other instanceof ChatterIDGroup) {
                return super.equals(other);
            }
            return false;
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterID
        public ChatterType getChatterType() {
            return ChatterType.Group;
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterID
        public Subscription<?, ?> getPictureID(UserManager userManager, Executor executor, final OnChatterPictureIDListener onChatterPictureIDListener) {
            Intrinsics.checkNotNullParameter(userManager, "userManager");
            Intrinsics.checkNotNullParameter(onChatterPictureIDListener, "onChatterPictureIDListener");
            return userManager.getCachedGroupProfiles().getPool().subscribe(getUuid(), UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.users.ChatterID$ChatterIDGroup$$ExternalSyntheticLambda0
                @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
                public final void onData(Object obj) {
                    ChatterID.ChatterIDGroup.getPictureID$lambda$0(onChatterPictureIDListener, (GroupProfileReply) obj);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void getPictureID$lambda$0(OnChatterPictureIDListener onChatterPictureIDListener, GroupProfileReply groupProfileReply) {
            Intrinsics.checkNotNullParameter(onChatterPictureIDListener, "$onChatterPictureIDListener");
            Intrinsics.checkNotNullParameter(groupProfileReply, "groupProfileReply");
            onChatterPictureIDListener.onChatterPictureID(groupProfileReply.GroupData_Field.InsigniaID);
        }
    }

    // BUILD 9.8-diag: ad-hoc conference chat. The chatter UUID is
    // the server session id; persisted like a group chat (Chatter
    // row type Conference). No picture: the default (null) stands.
    public static class ChatterIDConference extends ChatterIDWithUUID {
        public static final Parcelable.Creator<ChatterIDConference> CREATOR = new Parcelable.Creator<ChatterIDConference>() {
            @Override
            public ChatterID.ChatterIDConference createFromParcel(Parcel parcel) {
                Intrinsics.checkNotNullParameter(parcel, "parcel");
                return new ChatterID.ChatterIDConference(parcel);
            }

            @Override
            public ChatterID.ChatterIDConference[] newArray(int size) {
                return new ChatterID.ChatterIDConference[size];
            }
        };

        public ChatterIDConference(Parcel parcel) {
            super(parcel);
            Intrinsics.checkNotNullParameter(parcel, "parcel");
        }

        public ChatterIDConference(UUID uuid, UUID uuid2) {
            super(uuid, uuid2);
            Intrinsics.checkNotNullParameter(uuid, "uuid");
        }

        @Override
        public boolean equals(Object other) {
            if (other instanceof ChatterIDConference) {
                return super.equals(other);
            }
            return false;
        }

        @Override
        public ChatterType getChatterType() {
            return ChatterType.Conference;
        }
    }

    /* JADX INFO: compiled from: ChatterID.kt */
    @Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u0000 \u000e2\u00020\u0001:\u0001\u000eB\u000f\b\u0010\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u000f\b\u0010\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\u0013\u0010\b\u001a\u00020\t2\b\u0010\n\u001a\u0004\u0018\u00010\u000bH\u0096\u0002J\b\u0010\f\u001a\u00020\rH\u0016¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDLocal;", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "parcel", "Landroid/os/Parcel;", "(Landroid/os/Parcel;)V", "uuid", "Ljava/util/UUID;", "(Ljava/util/UUID;)V", "equals", "", "other", "", "getChatterType", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterType;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class ChatterIDLocal extends ChatterID {
        public static final Parcelable.Creator<ChatterIDLocal> CREATOR = new Parcelable.Creator<ChatterIDLocal>() { // from class: com.lumiyaviewer.lumiya.slproto.users.ChatterID$ChatterIDLocal$Companion$CREATOR$1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public ChatterID.ChatterIDLocal createFromParcel(Parcel parcel) {
                Intrinsics.checkNotNullParameter(parcel, "parcel");
                return new ChatterID.ChatterIDLocal(parcel);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public ChatterID.ChatterIDLocal[] newArray(int size) {
                return new ChatterID.ChatterIDLocal[size];
            }
        };

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ChatterIDLocal(Parcel parcel) {
            super(parcel);
            Intrinsics.checkNotNullParameter(parcel, "parcel");
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ChatterIDLocal(UUID uuid) {
            super(uuid);
            Intrinsics.checkNotNullParameter(uuid, "uuid");
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterID
        public boolean equals(Object other) {
            if (other instanceof ChatterIDLocal) {
                return super.equals(other);
            }
            return false;
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterID
        public ChatterType getChatterType() {
            return ChatterType.Local;
        }
    }

    /* JADX INFO: compiled from: ChatterID.kt */
    @Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u0000 \u00172\u00020\u0001:\u0001\u0017B\u000f\b\u0010\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u0019\b\u0010\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\u0006¢\u0006\u0002\u0010\bJ\u0013\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\fH\u0096\u0002J\b\u0010\r\u001a\u00020\u000eH\u0016J,\u0010\u000f\u001a\f\u0012\u0002\b\u0003\u0012\u0002\b\u0003\u0018\u00010\u00102\u0006\u0010\u0011\u001a\u00020\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0016¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDUser;", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDWithUUID;", "parcel", "Landroid/os/Parcel;", "(Landroid/os/Parcel;)V", "uuid", "Ljava/util/UUID;", "uuid2", "(Ljava/util/UUID;Ljava/util/UUID;)V", "equals", "", "other", "", "getChatterType", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterType;", "getPictureID", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "executor", "Ljava/util/concurrent/Executor;", "onChatterPictureIDListener", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$OnChatterPictureIDListener;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class ChatterIDUser extends ChatterIDWithUUID {
        public static final Parcelable.Creator<ChatterIDUser> CREATOR = new Parcelable.Creator<ChatterIDUser>() { // from class: com.lumiyaviewer.lumiya.slproto.users.ChatterID$ChatterIDUser$Companion$CREATOR$1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public ChatterID.ChatterIDUser createFromParcel(Parcel parcel) {
                Intrinsics.checkNotNullParameter(parcel, "parcel");
                return new ChatterID.ChatterIDUser(parcel);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public ChatterID.ChatterIDUser[] newArray(int size) {
                return new ChatterID.ChatterIDUser[size];
            }
        };

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ChatterIDUser(Parcel parcel) {
            super(parcel);
            Intrinsics.checkNotNullParameter(parcel, "parcel");
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ChatterIDUser(UUID uuid, UUID uuid2) {
            super(uuid, uuid2);
            Intrinsics.checkNotNullParameter(uuid, "uuid");
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterID.ChatterIDWithUUID, com.lumiyaviewer.lumiya.slproto.users.ChatterID
        public boolean equals(Object other) {
            if (other instanceof ChatterIDUser) {
                return super.equals(other);
            }
            return false;
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterID
        public ChatterType getChatterType() {
            return ChatterType.User;
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterID
        public Subscription<?, ?> getPictureID(UserManager userManager, Executor executor, final OnChatterPictureIDListener onChatterPictureIDListener) {
            Intrinsics.checkNotNullParameter(userManager, "userManager");
            Intrinsics.checkNotNullParameter(onChatterPictureIDListener, "onChatterPictureIDListener");
            return userManager.getAvatarProperties().getPool().subscribe(getUuid(), executor, new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.users.ChatterID$ChatterIDUser$$ExternalSyntheticLambda0
                @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
                public final void onData(Object obj) {
                    ChatterID.ChatterIDUser.getPictureID$lambda$0(onChatterPictureIDListener, (AvatarPropertiesReply) obj);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void getPictureID$lambda$0(OnChatterPictureIDListener onChatterPictureIDListener, AvatarPropertiesReply avatarPropertiesReply) {
            Intrinsics.checkNotNullParameter(onChatterPictureIDListener, "$onChatterPictureIDListener");
            Intrinsics.checkNotNullParameter(avatarPropertiesReply, "avatarPropertiesReply");
            onChatterPictureIDListener.onChatterPictureID(avatarPropertiesReply.PropertiesData_Field.ImageID);
        }
    }

    /* JADX INFO: compiled from: ChatterID.kt */
    @Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\u0010\u0000\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\b&\u0018\u00002\u00020\u0001B\u000f\b\u0010\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u0019\b\u0010\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\u0006¢\u0006\u0002\u0010\bJ\u0011\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u0001H\u0096\u0002J\u0013\u0010\u000e\u001a\u00020\u000f2\b\u0010\r\u001a\u0004\u0018\u00010\u0010H\u0096\u0002J\b\u0010\u0011\u001a\u00020\u0006H\u0016J\b\u0010\u0012\u001a\u00020\u0006H\u0016J\b\u0010\u0013\u001a\u00020\fH\u0016J\b\u0010\u0014\u001a\u00020\u000fH\u0016J\b\u0010\u0015\u001a\u00020\u0016H\u0016J\b\u0010\u0017\u001a\u00020\u0018H\u0016J\u0018\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u001b\u001a\u00020\fH\u0016R\u0014\u0010\u0005\u001a\u00020\u0006X\u0084\u0004¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDWithUUID;", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "parcel", "Landroid/os/Parcel;", "(Landroid/os/Parcel;)V", "uuid", "Ljava/util/UUID;", "uuid2", "(Ljava/util/UUID;Ljava/util/UUID;)V", "getUuid", "()Ljava/util/UUID;", "compareTo", "", "other", "equals", "", "", "getChatterUUID", "getOptionalChatterUUID", "hashCode", "isValidUUID", "toBundle", "Landroid/os/Bundle;", "toString", "", "writeToParcel", "", "flags", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static abstract class ChatterIDWithUUID extends ChatterID {
        private final UUID uuid;


        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ChatterIDWithUUID(Parcel parcel) {
            super(parcel);
            Intrinsics.checkNotNullParameter(parcel, "parcel");
            this.uuid = UUIDPool.INSTANCE.getUUID(parcel.readLong(), parcel.readLong());
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ChatterIDWithUUID(UUID uuid, UUID uuid2) {
            super(uuid);
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            this.uuid = uuid2 == null ? UUIDPool.ZeroUUID : uuid2;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterID, java.lang.Comparable
        public int compareTo(ChatterID other) {
            Intrinsics.checkNotNullParameter(other, "other");
            int compareTo = super.compareTo(other);
            if (compareTo != 0) {
                return compareTo;
            }
            if (other instanceof ChatterIDWithUUID) {
                return this.uuid.compareTo(((ChatterIDWithUUID) other).uuid);
            }
            return 0;
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterID
        public boolean equals(Object other) {
            if (super.equals(other) && (other instanceof ChatterIDWithUUID)) {
                return Objects.equal(this.uuid, ((ChatterIDWithUUID) other).uuid);
            }
            return false;
        }

        /* JADX INFO: renamed from: getChatterUUID, reason: from getter */
        public UUID getUuid() {
            return this.uuid;
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterID
        public UUID getOptionalChatterUUID() {
            return this.uuid;
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterID
        public int hashCode() {
            return this.uuid.hashCode() + super.hashCode();
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterID
        public boolean isValidUUID() {
            return !UUIDPool.ZeroUUID.equals(this.uuid);
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterID
        public Bundle toBundle() {
            Bundle bundle = super.toBundle();
            bundle.putString("chatterUUID", this.uuid.toString());
            return bundle;
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterID
        public String toString() {
            return super.toString() + ':' + this.uuid;
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterID, android.os.Parcelable
        public void writeToParcel(Parcel parcel, int flags) {
            Intrinsics.checkNotNullParameter(parcel, "parcel");
            super.writeToParcel(parcel, flags);
            parcel.writeLong(this.uuid.getMostSignificantBits());
            parcel.writeLong(this.uuid.getLeastSignificantBits());
        }
    }

    /* JADX INFO: compiled from: ChatterID.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0086\u0081\u0002\u0018\u0000 \t2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\tB\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u0005\u001a\u00020\u0003R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\b¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterType;", "", "notificationType", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "(Ljava/lang/String;ILcom/lumiyaviewer/lumiya/ui/settings/NotificationType;)V", "getNotificationType", "Local", "User", "Group", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum ChatterType {
        Local(NotificationType.LocalChat),
        User(NotificationType.Private),
        Group(NotificationType.Group),
        // BUILD 9.8-diag: appended last -- ChatterType ordinals are
        // persisted in the Chatter table and in bundles, so the
        // existing Local/User/Group values must not move.
        // Conference notifications ride the group settings.
        Conference(NotificationType.Group);

        private final NotificationType notificationType;
        private static final /* synthetic */ ChatterType[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);
        public static final ChatterType[] VALUES = INSTANCE.valuesCustom();

        public static EnumEntries<ChatterType> getEntries() {
            return $ENTRIES;
        }

        @JvmStatic
        public static final ChatterType[] valuesCustom() {
            return INSTANCE.valuesCustom();
        }

        ChatterType(NotificationType notificationType) {
            this.notificationType = notificationType;
        }

        public final NotificationType getNotificationType() {
            return this.notificationType;
        }

        /* JADX INFO: compiled from: ChatterID.kt */
        @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\bR\u0018\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0004\n\u0002\u0010\u0006¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterType$Companion;", "", "()V", "VALUES", "", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterType;", "[Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterType;", "valuesCustom", "()[Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterType;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final ChatterType[] valuesCustom() {
                return ChatterType.values();
            }
        }
    }

    @Override // java.lang.Comparable
    public int compareTo(ChatterID other) {
        Intrinsics.checkNotNullParameter(other, "other");
        int compareTo = this.agentUUID.compareTo(other.agentUUID);
        return compareTo != 0 ? compareTo : getChatterType().compareTo(other.getChatterType());
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public boolean equals(Object other) {
        if (other instanceof ChatterID) {
            return ((ChatterID) other).agentUUID.equals(this.agentUUID);
        }
        return false;
    }

    public SLGridConnection getConnection() {
        return GridConnectionManager.INSTANCE.getConnection(this.agentUUID);
    }

    public UUID getOptionalChatterUUID() {
        return null;
    }

    public Subscription<?, ?> getPictureID(UserManager userManager, Executor executor, OnChatterPictureIDListener onChatterPictureIDListener) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(onChatterPictureIDListener, "onChatterPictureIDListener");
        return null;
    }

    public UserManager getUserManager() {
        return UserManager.INSTANCE.getUserManager(this.agentUUID);
    }

    public int hashCode() {
        return this.agentUUID.hashCode() + 1 + getChatterType().ordinal();
    }

    public boolean isValidUUID() {
        return false;
    }

    public Bundle toBundle() {
        Bundle bundle = new Bundle();
        bundle.putInt("chatterType", getChatterType().ordinal());
        bundle.putString("chatterAgentUUID", this.agentUUID.toString());
        return bundle;
    }

    public final void toDatabaseObject(Chatter chatter) {
        Intrinsics.checkNotNullParameter(chatter, "chatter");
        chatter.setType(getChatterType().ordinal());
        chatter.setUuid(getOptionalChatterUUID());
    }

    public String toString() {
        return "Chatter:" + getChatterType();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int flags) {
        Intrinsics.checkNotNullParameter(parcel, "parcel");
        parcel.writeLong(this.agentUUID.getMostSignificantBits());
        parcel.writeLong(this.agentUUID.getLeastSignificantBits());
    }

    /* JADX INFO: compiled from: ChatterID.kt */
    @Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\u0003\u001a\u0004\u0018\u00010\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007J\u001a\u0010\u0007\u001a\u0004\u0018\u00010\u00042\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bH\u0007J\u001a\u0010\f\u001a\u00020\r2\u0006\u0010\b\u001a\u00020\t2\b\u0010\u000e\u001a\u0004\u0018\u00010\tH\u0007J\u0010\u0010\u000f\u001a\u00020\u00102\u0006\u0010\b\u001a\u00020\tH\u0007J\u001a\u0010\u0011\u001a\u00020\u00122\u0006\u0010\b\u001a\u00020\t2\b\u0010\u000e\u001a\u0004\u0018\u00010\tH\u0007¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$Companion;", "", "()V", "fromBundle", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "bundle", "Landroid/os/Bundle;", "fromDatabaseObject", "uuid", "Ljava/util/UUID;", "chatter", "Lcom/lumiyaviewer/lumiya/dao/Chatter;", "getGroupChatterID", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDGroup;", "uuid2", "getLocalChatterID", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDLocal;", "getUserChatterID", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDUser;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {

        /* JADX INFO: compiled from: ChatterID.kt */
        @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
        public /* synthetic */ class WhenMappings {
            public static final /* synthetic */ int[] $EnumSwitchMapping$0;

            static {
                int[] iArr = new int[ChatterType.values().length];
                try {
                    iArr[ChatterType.Group.ordinal()] = 1;
                } catch (NoSuchFieldError e) {
                }
                try {
                    iArr[ChatterType.Local.ordinal()] = 2;
                } catch (NoSuchFieldError e2) {
                }
                try {
                    iArr[ChatterType.User.ordinal()] = 3;
                } catch (NoSuchFieldError e3) {
                }
                try {
                    iArr[ChatterType.Conference.ordinal()] = 4;
                } catch (NoSuchFieldError e4) {
                }
                $EnumSwitchMapping$0 = iArr;
            }
        }

        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final ChatterID fromBundle(Bundle bundle) {
            Intrinsics.checkNotNullParameter(bundle, "bundle");
            UUID fromString = UUID.fromString(bundle.getString("chatterAgentUUID"));
            switch (WhenMappings.$EnumSwitchMapping$0[ChatterType.VALUES[bundle.getInt("chatterType", 0)].ordinal()]) {
                case 1:
                    Intrinsics.checkNotNull(fromString);
                    return getGroupChatterID(fromString, UUID.fromString(bundle.getString("chatterUUID")));
                case 2:
                    Intrinsics.checkNotNull(fromString);
                    return getLocalChatterID(fromString);
                case 3:
                    Intrinsics.checkNotNull(fromString);
                    return getUserChatterID(fromString, UUID.fromString(bundle.getString("chatterUUID")));
                case 4:
                    Intrinsics.checkNotNull(fromString);
                    return getConferenceChatterID(fromString, UUID.fromString(bundle.getString("chatterUUID")));
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }

        @JvmStatic
        public final ChatterID fromDatabaseObject(UUID uuid, Chatter chatter) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(chatter, "chatter");
            switch (WhenMappings.$EnumSwitchMapping$0[ChatterType.VALUES[chatter.getType()].ordinal()]) {
                case 1:
                    return getGroupChatterID(uuid, chatter.getUuid());
                case 2:
                    return getLocalChatterID(uuid);
                case 3:
                    return getUserChatterID(uuid, chatter.getUuid());
                case 4:
                    return getConferenceChatterID(uuid, chatter.getUuid());
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }

        @JvmStatic
        public final ChatterIDGroup getGroupChatterID(UUID uuid, UUID uuid2) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            return new ChatterIDGroup(uuid, uuid2);
        }

        @JvmStatic
        public final ChatterIDConference getConferenceChatterID(UUID uuid, UUID uuid2) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            return new ChatterIDConference(uuid, uuid2);
        }

        @JvmStatic
        public final ChatterIDLocal getLocalChatterID(UUID uuid) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            return new ChatterIDLocal(uuid);
        }

        @JvmStatic
        public final ChatterIDUser getUserChatterID(UUID uuid, UUID uuid2) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            return new ChatterIDUser(uuid, uuid2);
        }
    }
}
