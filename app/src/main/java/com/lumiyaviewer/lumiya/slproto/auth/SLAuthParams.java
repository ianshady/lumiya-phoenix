package com.lumiyaviewer.lumiya.slproto.auth;

import android.content.Intent;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLAuthParams.kt */
/* JADX INFO: loaded from: classes9.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0006\n\u0002\u0010\b\n\u0002\b\u0005\b\u0016\u0018\u0000 \u001a2\u00020\u0001:\u0001\u001aB\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B9\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\b\u0010\b\u001a\u0004\u0018\u00010\t\u0012\u0006\u0010\n\u001a\u00020\u0006\u0012\u0006\u0010\u000b\u001a\u00020\u0006\u0012\u0006\u0010\f\u001a\u00020\u0006¢\u0006\u0002\u0010\rBK\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\b\u0010\b\u001a\u0004\u0018\u00010\t\u0012\u0006\u0010\n\u001a\u00020\u0006\u0012\u0006\u0010\u000b\u001a\u00020\u0006\u0012\u0006\u0010\f\u001a\u00020\u0006\u0012\u0006\u0010\u000e\u001a\u00020\u000f\u0012\b\u0010\u0010\u001a\u0004\u0018\u00010\u0006¢\u0006\u0002\u0010\u0011J\u0013\u0010\u0013\u001a\u00020\u000f2\b\u0010\u0014\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\b\u0010\u0015\u001a\u00020\u0016H\u0016J\u000e\u0010\u0017\u001a\u00020\u00002\u0006\u0010\u0018\u001a\u00020\u0006J\u0006\u0010\u0019\u001a\u00020\u0000R\u0012\u0010\u000e\u001a\u00020\u000f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0012\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u001b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthParams;", "", "intent", "Landroid/content/Intent;", "(Landroid/content/Intent;)V", "loginName", "", "passwordHash", "uuid", "Ljava/util/UUID;", "startLocation", "loginURL", "gridName", "(Ljava/lang/String;Ljava/lang/String;Ljava/util/UUID;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "allowUntrustedCertificates", "", "mfaToken", "(Ljava/lang/String;Ljava/lang/String;Ljava/util/UUID;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLjava/lang/String;)V", "clientID", "equals", "other", "hashCode", "", "withLocation", "str", "withoutMfaToken", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLAuthParams {
    public static final String EXTRA_ALLOW_UNTRUSTED_CERTIFICATES = "allow_untrusted_certificates";
    public static final String EXTRA_MFA_TOKEN = "mfa_token";
    public boolean allowUntrustedCertificates;
    public UUID clientID;
    public String gridName;
    public String loginName;
    public String loginURL;
    public String mfaToken;
    public String passwordHash;
    public String startLocation;

    public SLAuthParams(Intent intent) {
        Intrinsics.checkNotNullParameter(intent, "intent");
        this.gridName = "";
        this.loginName = "";
        this.loginURL = "";
        this.passwordHash = "";
        this.startLocation = "";
        String stringExtra = intent.getStringExtra("login");
        this.loginName = stringExtra == null ? "" : stringExtra;
        String stringExtra2 = intent.getStringExtra("password");
        this.passwordHash = stringExtra2 == null ? "" : stringExtra2;
        this.clientID = UUIDPool.INSTANCE.getUUID(intent.getStringExtra("client_id"));
        String stringExtra3 = intent.getStringExtra("start_location");
        this.startLocation = stringExtra3 == null ? "" : stringExtra3;
        String stringExtra4 = intent.getStringExtra("login_url");
        this.loginURL = stringExtra4 == null ? "" : stringExtra4;
        String stringExtra5 = intent.getStringExtra("grid_name");
        this.gridName = stringExtra5 != null ? stringExtra5 : "";
        this.allowUntrustedCertificates = intent.getBooleanExtra(EXTRA_ALLOW_UNTRUSTED_CERTIFICATES, false);
        this.mfaToken = intent.getStringExtra(EXTRA_MFA_TOKEN);
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public SLAuthParams(String loginName, String passwordHash, UUID uuid, String startLocation, String loginURL, String gridName) {
        this(loginName, passwordHash, uuid, startLocation, loginURL, gridName, false, null);
        Intrinsics.checkNotNullParameter(loginName, "loginName");
        Intrinsics.checkNotNullParameter(passwordHash, "passwordHash");
        Intrinsics.checkNotNullParameter(startLocation, "startLocation");
        Intrinsics.checkNotNullParameter(loginURL, "loginURL");
        Intrinsics.checkNotNullParameter(gridName, "gridName");
    }

    public SLAuthParams(String loginName, String passwordHash, UUID uuid, String startLocation, String loginURL, String gridName, boolean allowUntrustedCertificates, String mfaToken) {
        Intrinsics.checkNotNullParameter(loginName, "loginName");
        Intrinsics.checkNotNullParameter(passwordHash, "passwordHash");
        Intrinsics.checkNotNullParameter(startLocation, "startLocation");
        Intrinsics.checkNotNullParameter(loginURL, "loginURL");
        Intrinsics.checkNotNullParameter(gridName, "gridName");
        this.gridName = "";
        this.loginName = "";
        this.loginURL = "";
        this.passwordHash = "";
        this.startLocation = "";
        this.loginName = loginName;
        this.passwordHash = passwordHash;
        this.clientID = uuid;
        this.startLocation = startLocation;
        this.loginURL = loginURL;
        this.gridName = gridName;
        this.allowUntrustedCertificates = allowUntrustedCertificates;
        this.mfaToken = mfaToken;
    }

    public boolean equals(Object other) {
        boolean z = true;
        if (this == other) {
            return true;
        }
        if (other == null || !Intrinsics.areEqual(getClass(), other.getClass())) {
            return false;
        }
        SLAuthParams authParams = (SLAuthParams) other;
        if (!Intrinsics.areEqual(this.loginName, authParams.loginName) || !Intrinsics.areEqual(this.passwordHash, authParams.passwordHash)) {
            return false;
        }
        if (this.clientID == null ? authParams.clientID == null : Intrinsics.areEqual(this.clientID, authParams.clientID)) {
            z = false;
        }
        if (z || !Intrinsics.areEqual(this.startLocation, authParams.startLocation) || !Intrinsics.areEqual(this.loginURL, authParams.loginURL)) {
            return false;
        }
        return Intrinsics.areEqual(this.gridName, authParams.gridName);
    }

    public int hashCode() {
        int result = this.loginName.hashCode();
        int result2 = ((result * 31) + this.passwordHash.hashCode()) * 31;
        UUID uuid = this.clientID;
        return ((((((result2 + (uuid != null ? uuid.hashCode() : 0)) * 31) + this.startLocation.hashCode()) * 31) + this.loginURL.hashCode()) * 31) + this.gridName.hashCode();
    }

    public final SLAuthParams withLocation(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        return new SLAuthParams(this.loginName, this.passwordHash, this.clientID, str, this.loginURL, this.gridName, this.allowUntrustedCertificates, this.mfaToken);
    }

    public final SLAuthParams withoutMfaToken() {
        return new SLAuthParams(this.loginName, this.passwordHash, this.clientID, this.startLocation, this.loginURL, this.gridName, this.allowUntrustedCertificates, null);
    }
}
