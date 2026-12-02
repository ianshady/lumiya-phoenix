package com.lumiyaviewer.lumiya.slproto.auth;

import kotlin.text.KtTextDefaults;

import android.os.Build;
import android.text.TextUtils;
import com.google.common.net.HttpHeaders;
import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.BuildConfig;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.slproto.https.SLHTTPSConnection;
import com.lumiyaviewer.lumiya.slproto.https.TlsPolicy;
import com.lumiyaviewer.lumiya.utils.HashUtils;
import com.lumiyaviewer.lumiya.utils.StringUtils;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.security.cert.CertificateException;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.UUID;
import javax.net.ssl.SSLPeerUnverifiedException;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

/* JADX INFO: compiled from: SLAuth.kt */
/* JADX INFO: loaded from: classes9.dex */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0003\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0005\b\u0016\u0018\u0000 \u00132\u00020\u0001:\u0003\u0012\u0013\u0014B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u0011\b\u0016\u0012\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004¢\u0006\u0002\u0010\u0005J\u0010\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH\u0016J\u0010\u0010\n\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH\u0002J\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eH\u0002J\u0010\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0010R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuth;", "", "()V", "mfaHashStore", "Lcom/lumiyaviewer/lumiya/slproto/auth/MfaHashStore;", "(Lcom/lumiyaviewer/lumiya/slproto/auth/MfaHashStore;)V", "Login", "Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthReply;", "authParams", "Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthParams;", "SendLoginRequest", "isCertificateFailure", "", "e", "", "normalizeMfaToken", "", "token", "CertificateVerificationException", "Companion", "LoginRequestField", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLAuth {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private MfaHashStore mfaHashStore;

    @JvmStatic
    public static final String getPasswordHash(String str) {
        return INSTANCE.getPasswordHash(str);
    }

    public SLAuth() {
        this.mfaHashStore = LumiyaApp.INSTANCE.getContext() != null ? new MfaHashStore(LumiyaApp.INSTANCE.getContext()) : null;
    }

    public SLAuth(MfaHashStore mfaHashStore) {
        this.mfaHashStore = mfaHashStore;
    }

    /* JADX INFO: compiled from: SLAuth.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0006\b\u0002\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\u0005R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0007R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\u0007¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuth$LoginRequestField;", "", "name", "", VrSettingsProviderContract.SETTING_VALUE_KEY, "(Ljava/lang/String;Ljava/lang/String;)V", "getName", "()Ljava/lang/String;", "getValue", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class LoginRequestField {
        private final String name;
        private final String value;

        public LoginRequestField(String name, String value) {
            Intrinsics.checkNotNullParameter(name, "name");
            Intrinsics.checkNotNullParameter(value, "value");
            this.name = name;
            this.value = value;
        }

        public final String getName() {
            return this.name;
        }

        public final String getValue() {
            return this.value;
        }
    }

    /* JADX WARN: Code duplicated, block: B:10:0x002b  */
    private final SLAuthReply SendLoginRequest(SLAuthParams authParams) throws Throwable {
        String startLocation;
        String lastName;
        String string;
        String version;
        LinkedList fields;
        String loginName;
        Response response;
        SLAuthReply currentReply;
        MfaHashStore mfaHashStore;
        String str;
        String passwordHash = authParams.passwordHash;
        if (authParams.startLocation == null) {
            startLocation = "last";
        } else if (Intrinsics.areEqual(authParams.startLocation, "first")) {
            startLocation = "home";
        } else if (!KtTextDefaults.startsWith$default(authParams.startLocation, "uri:", false, 2, (Object) null)) {
            startLocation = "last";
        } else {
            String startLocation2 = authParams.startLocation;
            startLocation = startLocation2;
        }
        LinkedList fields2 = new LinkedList();
        String loginName2 = StringsKt.trim((CharSequence) authParams.loginName).toString();
        int separatorIndex = loginName2.length();
        int length = " ._".length();
        int separatorIndex2 = separatorIndex;
        for (int separatorIndex3 = 0; separatorIndex3 < length; separatorIndex3++) {
            String strSubstring = " ._".substring(separatorIndex3, separatorIndex3 + 1);
            Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
            int index = KtTextDefaults.indexOf$default((CharSequence) loginName2, strSubstring, 0, false, 6, (Object) null);
            if (index != -1 && index < separatorIndex2) {
                separatorIndex2 = index;
            }
        }
        String strSubstring2 = loginName2.substring(0, separatorIndex2);
        Intrinsics.checkNotNullExpressionValue(strSubstring2, "substring(...)");
        String firstName = StringsKt.trim((CharSequence) strSubstring2).toString();
        String lastName2 = "";
        if (separatorIndex2 < loginName2.length()) {
            String strSubstring3 = loginName2.substring(separatorIndex2 + 1);
            Intrinsics.checkNotNullExpressionValue(strSubstring3, "substring(...)");
            lastName2 = StringsKt.trim((CharSequence) strSubstring3).toString();
        }
        String str2 = "";
        if (!StringsKt.equals(lastName2, "", true)) {
            lastName = lastName2;
        } else {
            lastName = "Resident";
        }
        fields2.add(new LoginRequestField("first", firstName));
        fields2.add(new LoginRequestField("last", lastName));
        fields2.add(new LoginRequestField("passwd", passwordHash));
        fields2.add(new LoginRequestField("start", startLocation));
        String channel = "Lumiya " + (Debug.isDebugBuild() ? "Test" : "Release");
        String appVersion = LumiyaApp.INSTANCE.getAppVersion();
        if (appVersion == null) {
            appVersion = BuildConfig.VERSION_NAME;
        }
        String version2 = appVersion;
        while (StringUtils.countOccurrences(version2, '.') < 3) {
            version2 = version2 + ".0";
        }
        Debug.Printf("Auth: viewer channel '%s', version '%s'", channel, version2);
        fields2.add(new LoginRequestField("channel", channel));
        fields2.add(new LoginRequestField("version", version2));
        fields2.add(new LoginRequestField("platform", "Android"));
        String str3 = Build.VERSION.RELEASE;
        if (str3 == null) {
            str3 = "";
        }
        fields2.add(new LoginRequestField("platform_version", str3));
        fields2.add(new LoginRequestField("mac", HashUtils.MD5_Hash("android_id")));
        fields2.add(new LoginRequestField("user-agent", "Lumiya"));
        UUID uuid = authParams.clientID;
        if (uuid == null || (string = uuid.toString()) == null) {
            string = "";
        }
        fields2.add(new LoginRequestField("id0", string));
        fields2.add(new LoginRequestField("agree_to_tos", "true"));
        fields2.add(new LoginRequestField("viewer_digest", "f50cfcc3-d6ce-4f16-a822-b91271de4c48"));
        MfaHashStore mfaHashStore2 = this.mfaHashStore;
        if (mfaHashStore2 != null && (str = mfaHashStore2.get(authParams.gridName, authParams.loginName)) != null) {
            str2 = str;
        }
        String mfaHash = str2;
        fields2.add(new LoginRequestField("token", normalizeMfaToken(authParams.mfaToken)));
        fields2.add(new LoginRequestField("mfa_hash", mfaHash));
        String loginURL = authParams.loginURL;
        int redirect = 0;
        SLAuthReply reply = null;
        String methodName = "login_to_simulator";
        String loginURL2 = loginURL;
        while (redirect < 5) {
                StringBuilder request = new StringBuilder();
                String mfaHash2 = mfaHash;
                request.append("<?xml version=\"1.0\"?>\n");
                request.append("<methodCall>");
                String channel2 = channel;
                request.append("<methodName>").append(methodName).append("</methodName>");
                request.append("<params>");
                request.append("<param>");
                request.append("<value>");
                request.append("<struct>");
                Iterator it = fields2.iterator();
                while (true) {
                    version = version2;
                    fields = fields2;
                    loginName = loginName2;
                    if (!it.hasNext()) {
                        break;
                    }
                    LoginRequestField field = (LoginRequestField) it.next();
                    request.append("<member>");
                    request.append("<name>");
                    request.append(field.getName());
                    request.append("</name>");
                    request.append("<value>");
                    request.append("<string>");
                    request.append(TextUtils.htmlEncode(field.getValue()));
                    request.append("</string>");
                    request.append("</value>");
                    request.append("</member>");
                    version2 = version;
                    fields2 = fields;
                    loginName2 = loginName;
                }
                request.append("<member>");
                request.append("<name>options</name>");
                request.append("<value>");
                request.append("<array><data>");
                request.append("<value><string>buddy-list</string></value>");
                request.append("<value><string>display_names</string></value>");
                request.append("<value><string>inventory-root</string></value>");
                request.append("<value><string>inventory-lib-root</string></value>");
                request.append("<value><string>max-agent-groups</string></value>");
                request.append("</data></array>");
                request.append("</value>");
                request.append("</member>");
                request.append("</struct>");
                request.append("</value>");
                request.append("</param>");
                request.append("</params>");
                request.append("</methodCall>");
                String requestXML = request.toString();
                Intrinsics.checkNotNullExpressionValue(requestXML, "toString(...)");
                Debug.Log("Start location: " + startLocation);
                String startLocation3 = startLocation;
                response = SLHTTPSConnection.INSTANCE.getOkHttpClient().newCall(new Request.Builder().url(loginURL2).header(HttpHeaders.CONNECTION, "close").post(RequestBody.Companion.create(requestXML, MediaType.parse("text/xml"))).header(HttpHeaders.CONTENT_TYPE, "text/xml").build()).execute();
                if (response == null) {
                    throw new IOException("Null response");
                }
                try {
                    if (!response.isSuccessful()) {
                        throw new IOException("Login error code " + response.code());
                    }
                    ResponseBody responseBody = response.body();
                    if (responseBody == null) {
                        throw new IOException("Null response body");
                    }
                    XmlPullParser parser = XmlPullParserFactory.newInstance().newPullParser();
                    parser.setInput(new BufferedInputStream(responseBody.byteStream(), 65536), null);
                    currentReply = new SLAuthReply(authParams.gridName, authParams.loginURL, parser);
                    reply = currentReply;
                    if (currentReply.isIndeterminate) {
                        String nextMethod = currentReply.nextMethod;
                        String nextURL = currentReply.nextURL;
                        if (nextMethod != null && nextMethod.length() != 0 && nextURL != null && nextURL.length() != 0) {
                            methodName = nextMethod;
                            loginURL2 = nextURL;
                            redirect++;
                            continue;
                        }
                    }
                    if (currentReply.success) {
                        String replyMfaHash = currentReply.mfaHash;
                        if (replyMfaHash != null && replyMfaHash.length() != 0 && this.mfaHashStore != null) {
                            this.mfaHashStore.put(authParams.gridName, authParams.loginName, replyMfaHash);
                        }
                    }
                    return currentReply;
                } catch (XmlPullParserException e) {
                    Debug.Warning(e);
                    throw new IOException("Login reply parse error", e);
                } finally {
                    response.close();
                }
        }
        throw new IOException("Failed to login to simulator");
    }

    public final String normalizeMfaToken(String token) {
        if (token != null) {
            String strReplace = new Regex("\\s+").replace(token, "");
            return strReplace == null ? "" : strReplace;
        }
        return "";
    }

    public SLAuthReply Login(SLAuthParams authParams) throws IOException {
        Intrinsics.checkNotNullParameter(authParams, "authParams");
        TlsPolicy.INSTANCE.setAllowUntrustedCertificates(authParams.allowUntrustedCertificates);
        try {
            return SendLoginRequest(authParams);
        } catch (Throwable e) {
            e.printStackTrace();
            if (isCertificateFailure(e)) {
                throw new CertificateVerificationException(e);
            }
            if (e instanceof IOException) {
                throw (IOException) e;
            }
            throw new IOException("Failed to login to simulator", e);
        }
    }

    private final boolean isCertificateFailure(Throwable e) {
        Throwable t = e;
        while (t != null) {
            if ((t instanceof SSLPeerUnverifiedException) || (t instanceof CertificateException)) {
                return true;
            }
            Throwable cause = t.getCause();
            if (cause != t) {
                t = cause;
            } else {
                return false;
            }
        }
        return false;
    }

    /* JADX INFO: compiled from: SLAuth.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0003\n\u0002\b\u0003\b\u0016\u0018\u0000 \u00052\u00020\u0001:\u0001\u0005B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuth$CertificateVerificationException;", "Ljava/io/IOException;", "cause", "", "(Ljava/lang/Throwable;)V", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class CertificateVerificationException extends IOException {
        private static final long serialVersionUID = 1;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public CertificateVerificationException(Throwable cause) {
            super("The login server's security certificate could not be verified. The connection may be intercepted. For a grid with a self-signed certificate, allow untrusted certificates in Manage Grids.", cause);
            Intrinsics.checkNotNullParameter(cause, "cause");
        }
    }

    /* JADX INFO: compiled from: SLAuth.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0004H\u0007¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuth$Companion;", "", "()V", "getPasswordHash", "", "password", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final String getPasswordHash(String password) {
            Intrinsics.checkNotNullParameter(password, "password");
            String trimmed = StringsKt.trim((CharSequence) password).toString();
            if (trimmed.length() > 16) {
                String strSubstring = trimmed.substring(0, 16);
                Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                trimmed = strSubstring;
            }
            return "$1$" + HashUtils.MD5_Hash(trimmed);
        }
    }
}
