package com.lumiyaviewer.lumiya.ui.accounts;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Parcel;
import android.os.Parcelable;
import androidx.preference.PreferenceManager;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AccountList.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\b\u0005\u0018\u00002\u00020\u0001:\u0001\u0018B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u000e\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u0007J\u000e\u0010\u000b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u0007J\u0018\u0010\f\u001a\u0004\u0018\u00010\u00072\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0010J\u001e\u0010\u0011\u001a\u00020\u00072\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u0012\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0010J\f\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00070\u0014J\u001a\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00070\u00142\f\u0010\u0015\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006J\u0006\u0010\u0016\u001a\u00020\tJ\u0006\u0010\u0017\u001a\u00020\tR\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/accounts/AccountList;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "accounts", "", "Lcom/lumiyaviewer/lumiya/ui/accounts/AccountList$AccountInfo;", "addNewAccount", "", "accountInfo", "deleteAccount", "findAccount", "loginName", "", "gridUUID", "Ljava/util/UUID;", "findOrAddAccount", "passwordHash", "getAccountList", "", "outList", "loadAccounts", "savePreferences", "AccountInfo", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AccountList {
    private final List<AccountInfo> accounts;
    private final Context context;

    public AccountList(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.accounts = new ArrayList();
        loadAccounts();
    }

    /* JADX INFO: compiled from: AccountList.kt */
    @Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\f\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u0000 !2\u00020\u0001:\u0001!B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B\u000f\b\u0012\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tB!\b\u0016\u0012\u0006\u0010\n\u001a\u00020\u0005\u0012\u0006\u0010\u000b\u001a\u00020\u0005\u0012\b\u0010\f\u001a\u0004\u0018\u00010\r¢\u0006\u0002\u0010\u000eJ\b\u0010\u0019\u001a\u00020\u001aH\u0016J\u0016\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u0004\u001a\u00020\u0005J\u0018\u0010\u001f\u001a\u00020\u001c2\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010 \u001a\u00020\u001aH\u0016R\u001c\u0010\f\u001a\u0004\u0018\u00010\rX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000f\u0010\u0010\"\u0004\b\u0011\u0010\u0012R\u001a\u0010\n\u001a\u00020\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0013\u0010\u0014\"\u0004\b\u0015\u0010\u0016R\u001a\u0010\u000b\u001a\u00020\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0017\u0010\u0014\"\u0004\b\u0018\u0010\u0016¨\u0006\""}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/accounts/AccountList$AccountInfo;", "Landroid/os/Parcelable;", "prefs", "Landroid/content/SharedPreferences;", "prefix", "", "(Landroid/content/SharedPreferences;Ljava/lang/String;)V", "parcel", "Landroid/os/Parcel;", "(Landroid/os/Parcel;)V", "loginName", "passwordHash", "gridUUID", "Ljava/util/UUID;", "(Ljava/lang/String;Ljava/lang/String;Ljava/util/UUID;)V", "getGridUUID", "()Ljava/util/UUID;", "setGridUUID", "(Ljava/util/UUID;)V", "getLoginName", "()Ljava/lang/String;", "setLoginName", "(Ljava/lang/String;)V", "getPasswordHash", "setPasswordHash", "describeContents", "", "saveToPreferences", "", "editor", "Landroid/content/SharedPreferences$Editor;", "writeToParcel", "flags", "CREATOR", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class AccountInfo implements Parcelable {

        /* JADX INFO: renamed from: CREATOR, reason: from kotlin metadata */
        public static final CREATOR CREATOR = new CREATOR(null);
        private UUID gridUUID;
        private String loginName;
        private String passwordHash;

        public /* synthetic */ AccountInfo(Parcel parcel, DefaultConstructorMarker defaultConstructorMarker) {
            this(parcel);
        }

        public final String getLoginName() {
            return this.loginName;
        }

        public final void setLoginName(String str) {
            Intrinsics.checkNotNullParameter(str, "<set-?>");
            this.loginName = str;
        }

        public final String getPasswordHash() {
            return this.passwordHash;
        }

        public final void setPasswordHash(String str) {
            Intrinsics.checkNotNullParameter(str, "<set-?>");
            this.passwordHash = str;
        }

        public final UUID getGridUUID() {
            return this.gridUUID;
        }

        public final void setGridUUID(UUID uuid) {
            this.gridUUID = uuid;
        }

        public AccountInfo(SharedPreferences prefs, String prefix) {
            Intrinsics.checkNotNullParameter(prefs, "prefs");
            Intrinsics.checkNotNullParameter(prefix, "prefix");
            String string = prefs.getString(prefix + "_login_name", "");
            this.loginName = string == null ? "" : string;
            String string2 = prefs.getString(prefix + "_pwd_hash", "");
            this.passwordHash = string2 == null ? "" : string2;
            String string3 = prefs.getString(prefix + "_grid", "");
            this.gridUUID = UUID.fromString(string3 != null ? string3 : "");
        }

        private AccountInfo(Parcel parcel) {
            String string = parcel.readString();
            this.loginName = string == null ? "" : string;
            String string2 = parcel.readString();
            this.passwordHash = string2 == null ? "" : string2;
            String gridStr = parcel.readString();
            gridStr = gridStr == null ? "" : gridStr;
            this.gridUUID = Intrinsics.areEqual(gridStr, "") ? null : UUID.fromString(gridStr);
        }

        public AccountInfo(String loginName, String passwordHash, UUID gridUUID) {
            Intrinsics.checkNotNullParameter(loginName, "loginName");
            Intrinsics.checkNotNullParameter(passwordHash, "passwordHash");
            this.loginName = loginName;
            this.passwordHash = passwordHash;
            this.gridUUID = gridUUID;
        }

        @Override // android.os.Parcelable
        public int describeContents() {
            return 0;
        }

        /* BUILD 9.71: saveToPreferences (plaintext) removed;
         * AccountCredentialStore is the only writer. */

        @Override // android.os.Parcelable
        public void writeToParcel(Parcel parcel, int flags) {
            String string;
            Intrinsics.checkNotNullParameter(parcel, "parcel");
            parcel.writeString(this.loginName);
            parcel.writeString(this.passwordHash);
            UUID uuid = this.gridUUID;
            if (uuid == null || (string = uuid.toString()) == null) {
                string = "";
            }
            parcel.writeString(string);
        }

        /* JADX INFO: renamed from: com.lumiyaviewer.lumiya.ui.accounts.AccountList$AccountInfo$CREATOR, reason: from kotlin metadata */
        /* JADX INFO: compiled from: AccountList.kt */
        @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0011\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0003J\u0010\u0010\u0004\u001a\u00020\u00022\u0006\u0010\u0005\u001a\u00020\u0006H\u0016J\u001d\u0010\u0007\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0016¢\u0006\u0002\u0010\u000b¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/accounts/AccountList$AccountInfo$CREATOR;", "Landroid/os/Parcelable$Creator;", "Lcom/lumiyaviewer/lumiya/ui/accounts/AccountList$AccountInfo;", "()V", "createFromParcel", "parcel", "Landroid/os/Parcel;", "newArray", "", "size", "", "(I)[Lcom/lumiyaviewer/lumiya/ui/accounts/AccountList$AccountInfo;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class CREATOR implements Parcelable.Creator<AccountInfo> {
            public /* synthetic */ CREATOR(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private CREATOR() {
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public AccountInfo createFromParcel(Parcel parcel) {
                Intrinsics.checkNotNullParameter(parcel, "parcel");
                return new AccountInfo(parcel, (DefaultConstructorMarker) null);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public AccountInfo[] newArray(int size) {
                return new AccountInfo[size];
            }
        }
    }

    public final void addNewAccount(AccountInfo accountInfo) {
        Intrinsics.checkNotNullParameter(accountInfo, "accountInfo");
        this.accounts.add(accountInfo);
    }

    public final void deleteAccount(AccountInfo accountInfo) {
        Intrinsics.checkNotNullParameter(accountInfo, "accountInfo");
        this.accounts.remove(accountInfo);
    }

    public final AccountInfo findAccount(String loginName, UUID gridUUID) {
        Object next;
        Intrinsics.checkNotNullParameter(loginName, "loginName");
        Intrinsics.checkNotNullParameter(gridUUID, "gridUUID");
        Iterator<AccountInfo> it = this.accounts.iterator();
        while (it.hasNext()) {
            next = it.next();
            AccountInfo it2 = (AccountInfo) next;
            if (Intrinsics.areEqual(it2.getLoginName(), loginName) && Intrinsics.areEqual(it2.getGridUUID(), gridUUID)) {
                return (AccountInfo) next;
            }
        }
        next = null;
        return (AccountInfo) next;
    }

    public final AccountInfo findOrAddAccount(String loginName, String passwordHash, UUID gridUUID) {
        Object next;
        AccountInfo it;
        Intrinsics.checkNotNullParameter(loginName, "loginName");
        Intrinsics.checkNotNullParameter(passwordHash, "passwordHash");
        Intrinsics.checkNotNullParameter(gridUUID, "gridUUID");
        Iterator<AccountInfo> it2 = this.accounts.iterator();
        do {
            if (!it2.hasNext()) {
                next = null;
                break;
            }
            next = it2.next();
            it = (AccountInfo) next;
        } while (!(Intrinsics.areEqual(it.getLoginName(), loginName) && Intrinsics.areEqual(it.getGridUUID(), gridUUID)));
        AccountInfo existing = (AccountInfo) next;
        if (existing != null) {
            existing.setPasswordHash(passwordHash);
            savePreferences();
            return existing;
        }
        AccountInfo newAccount = new AccountInfo(loginName, passwordHash, gridUUID);
        this.accounts.add(newAccount);
        savePreferences();
        return newAccount;
    }

    public final List<AccountInfo> getAccountList() {
        return this.accounts;
    }

    public final List<AccountInfo> getAccountList(List<AccountInfo> outList) {
        Intrinsics.checkNotNullParameter(outList, "outList");
        outList.clear();
        outList.addAll(this.accounts);
        return outList;
    }

    public final void loadAccounts() {
        this.accounts.clear();
        /* BUILD 9.71: credentials live in the encrypted
         * AccountCredentialStore; migration is
         * commit-then-delete and idempotent. */
        AccountCredentialStore.migrate(this.context);
        AccountCredentialStore store =
                new AccountCredentialStore(this.context);
        java.util.List<AccountCredentialStore.Entry> entries =
                store.load();
        if (entries == null) {
            return; // unreadable blob preserved, not deleted
        }
        if (entries.isEmpty() && !store.hasBlob()) {
            // Migration could not commit (e.g. Keystore
            // unavailable): serve legacy plaintext read
            // this session, retry migration next launch.
            SharedPreferences prefs = PreferenceManager
                    .getDefaultSharedPreferences(
                            this.context.getApplicationContext());
            int count = 0;
            try {
                count = prefs.getInt("accounts_count", 0);
            } catch (ClassCastException ignored) {
            }
            for (int i = 0; i < count; i++) {
                try {
                    this.accounts.add(new AccountInfo(prefs,
                            "account_" + i));
                } catch (Exception ignored) {
                    // corrupt legacy row: skip, never crash
                }
            }
            return;
        }
        for (AccountCredentialStore.Entry e : entries) {
            UUID grid = null;
            try {
                grid = e.grid.isEmpty() ? null
                        : UUID.fromString(e.grid);
            } catch (Exception ignored) {
            }
            this.accounts.add(new AccountInfo(e.login,
                    e.pwdHash, grid));
        }
    }

    public final boolean savePreferences() {
        java.util.List<AccountCredentialStore.Entry> entries =
                new ArrayList<>();
        for (AccountInfo a : this.accounts) {
            entries.add(new AccountCredentialStore.Entry(
                    a.getLoginName(), a.getPasswordHash(),
                    a.getGridUUID() == null ? ""
                            : a.getGridUUID().toString()));
        }
        boolean ok = new AccountCredentialStore(this.context)
                .save(entries);
        if (!ok) {
            com.lumiyaviewer.lumiya.Debug.Log(
                    "Credentials: encrypted save failed");
        }
        return ok;
    }
}
