package com.lumiyaviewer.lumiya.slproto.https;

import kotlin.text.KtTextDefaults;

import com.lumiyaviewer.lumiya.Debug;
import java.net.Socket;
import java.security.KeyStore;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Locale;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509ExtendedTrustManager;
import javax.net.ssl.X509TrustManager;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import okhttp3.internal.tls.OkHostnameVerifier;

/* JADX INFO: compiled from: TlsPolicy.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0005\u0018\u0000 \u00032\u00020\u0001:\u0003\u0003\u0004\u0005B\u0007\b\u0002¢\u0006\u0002\u0010\u0002¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/https/TlsPolicy;", "", "()V", "Companion", "PolicyHostnameVerifier", "PolicyTrustManager", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class TlsPolicy {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String[] LINDEN_DOMAINS = {"secondlife.com", "secondlife.io", "lindenlab.com"};
    private static volatile boolean allowUntrustedCertificates;

    @JvmStatic
    public static final HostnameVerifier createHostnameVerifier() {
        return INSTANCE.createHostnameVerifier();
    }

    @JvmStatic
    public static final X509ExtendedTrustManager createTrustManager() {
        return INSTANCE.createTrustManager();
    }

    @JvmStatic
    public static final boolean getAllowUntrustedCertificates() {
        return INSTANCE.getAllowUntrustedCertificates();
    }

    @JvmStatic
    public static final boolean isLindenHost(String str) {
        return INSTANCE.isLindenHost(str);
    }

    @JvmStatic
    public static final boolean mayBypass(String str) {
        return INSTANCE.mayBypass(str);
    }

    @JvmStatic
    public static final void setAllowUntrustedCertificates(boolean z) {
        INSTANCE.setAllowUntrustedCertificates(z);
    }

    @JvmStatic
    public static final X509TrustManager systemTrustManager() {
        return INSTANCE.systemTrustManager();
    }

    private TlsPolicy() {
    }

    /* JADX INFO: compiled from: TlsPolicy.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0001¢\u0006\u0002\u0010\u0003J\u0018\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH\u0016R\u000e\u0010\u0002\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/https/TlsPolicy$PolicyHostnameVerifier;", "Ljavax/net/ssl/HostnameVerifier;", "delegate", "(Ljavax/net/ssl/HostnameVerifier;)V", "verify", "", "host", "", "session", "Ljavax/net/ssl/SSLSession;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class PolicyHostnameVerifier implements HostnameVerifier {
        private final HostnameVerifier delegate;

        public PolicyHostnameVerifier(HostnameVerifier delegate) {
            Intrinsics.checkNotNullParameter(delegate, "delegate");
            this.delegate = delegate;
        }

        @Override // javax.net.ssl.HostnameVerifier
        public boolean verify(String host, SSLSession session) {
            Intrinsics.checkNotNullParameter(host, "host");
            Intrinsics.checkNotNullParameter(session, "session");
            if (this.delegate.verify(host, session)) {
                return true;
            }
            if (TlsPolicy.INSTANCE.mayBypass(host)) {
                Debug.AlwaysPrintf("TLS: hostname mismatch for %s accepted (grid allows untrusted certificates)", host);
                return true;
            }
            Debug.AlwaysPrintf("TLS: certificate does not match hostname %s", host);
            return false;
        }
    }

    /* JADX INFO: compiled from: TlsPolicy.kt */
    @Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J#\u0010\u0005\u001a\u00020\u00062\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b2\u0006\u0010\n\u001a\u00020\u000bH\u0016¢\u0006\u0002\u0010\fJ+\u0010\u0005\u001a\u00020\u00062\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\r\u001a\u00020\u000eH\u0016¢\u0006\u0002\u0010\u000fJ+\u0010\u0005\u001a\u00020\u00062\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\u0010\u001a\u00020\u0011H\u0016¢\u0006\u0002\u0010\u0012J#\u0010\u0013\u001a\u00020\u00062\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b2\u0006\u0010\n\u001a\u00020\u000bH\u0016¢\u0006\u0002\u0010\fJ+\u0010\u0013\u001a\u00020\u00062\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\r\u001a\u00020\u000eH\u0016¢\u0006\u0002\u0010\u000fJ+\u0010\u0013\u001a\u00020\u00062\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\u0010\u001a\u00020\u0011H\u0016¢\u0006\u0002\u0010\u0012J\u0013\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\t0\bH\u0016¢\u0006\u0002\u0010\u0015J-\u0010\u0016\u001a\u00020\u00062\b\u0010\u0017\u001a\u0004\u0018\u00010\u000b2\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b2\u0006\u0010\u0018\u001a\u00020\u0019H\u0002¢\u0006\u0002\u0010\u001aJ\u0014\u0010\u001b\u001a\u0004\u0018\u00010\u000b2\b\u0010\r\u001a\u0004\u0018\u00010\u000eH\u0002J\u0014\u0010\u001b\u001a\u0004\u0018\u00010\u000b2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011H\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/https/TlsPolicy$PolicyTrustManager;", "Ljavax/net/ssl/X509ExtendedTrustManager;", "delegate", "Ljavax/net/ssl/X509TrustManager;", "(Ljavax/net/ssl/X509TrustManager;)V", "checkClientTrusted", "", "chain", "", "Ljava/security/cert/X509Certificate;", "authType", "", "([Ljava/security/cert/X509Certificate;Ljava/lang/String;)V", "socket", "Ljava/net/Socket;", "([Ljava/security/cert/X509Certificate;Ljava/lang/String;Ljava/net/Socket;)V", "engine", "Ljavax/net/ssl/SSLEngine;", "([Ljava/security/cert/X509Certificate;Ljava/lang/String;Ljavax/net/ssl/SSLEngine;)V", "checkServerTrusted", "getAcceptedIssuers", "()[Ljava/security/cert/X509Certificate;", "onFailure", "host", "e", "Ljava/security/cert/CertificateException;", "(Ljava/lang/String;[Ljava/security/cert/X509Certificate;Ljava/security/cert/CertificateException;)V", "peerHost", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class PolicyTrustManager extends X509ExtendedTrustManager {
        private final X509TrustManager delegate;

        public PolicyTrustManager(X509TrustManager delegate) {
            Intrinsics.checkNotNullParameter(delegate, "delegate");
            this.delegate = delegate;
        }

        private final String peerHost(Socket socket) {
            SSLSession session;
            if ((socket instanceof SSLSocket) && (session = ((SSLSocket) socket).getHandshakeSession()) != null && session.getPeerHost() != null) {
                return session.getPeerHost();
            }
            if (socket != null && socket.getInetAddress() != null) {
                return socket.getInetAddress().getHostName();
            }
            return null;
        }

        private final String peerHost(SSLEngine engine) {
            if (engine != null) {
                return engine.getPeerHost();
            }
            return null;
        }

        private final void onFailure(String host, X509Certificate[] chain, CertificateException e) throws CertificateException {
            String subject = !(chain.length == 0) ? chain[0].getSubjectX500Principal().getName() : "(none)";
            if (TlsPolicy.INSTANCE.mayBypass(host)) {
                Debug.AlwaysPrintf("TLS: untrusted certificate for %s (%s) accepted (grid allows untrusted certificates): %s", host, subject, e.getMessage());
            } else {
                Debug.AlwaysPrintf("TLS: rejected certificate for %s (%s): %s", host, subject, e.getMessage());
                throw e;
            }
        }

        @Override // javax.net.ssl.X509ExtendedTrustManager
        public void checkServerTrusted(X509Certificate[] chain, String authType, Socket socket) throws CertificateException {
            Intrinsics.checkNotNullParameter(chain, "chain");
            Intrinsics.checkNotNullParameter(authType, "authType");
            Intrinsics.checkNotNullParameter(socket, "socket");
            try {
                X509TrustManager delegateManager = this.delegate;
                if (delegateManager instanceof X509ExtendedTrustManager) {
                    ((X509ExtendedTrustManager) delegateManager).checkServerTrusted(chain, authType, socket);
                } else {
                    delegateManager.checkServerTrusted(chain, authType);
                }
            } catch (CertificateException e) {
                onFailure(peerHost(socket), chain, e);
            }
        }

        @Override // javax.net.ssl.X509ExtendedTrustManager
        public void checkServerTrusted(X509Certificate[] chain, String authType, SSLEngine engine) throws CertificateException {
            Intrinsics.checkNotNullParameter(chain, "chain");
            Intrinsics.checkNotNullParameter(authType, "authType");
            Intrinsics.checkNotNullParameter(engine, "engine");
            try {
                X509TrustManager delegateManager = this.delegate;
                if (delegateManager instanceof X509ExtendedTrustManager) {
                    ((X509ExtendedTrustManager) delegateManager).checkServerTrusted(chain, authType, engine);
                } else {
                    delegateManager.checkServerTrusted(chain, authType);
                }
            } catch (CertificateException e) {
                onFailure(peerHost(engine), chain, e);
            }
        }

        @Override // javax.net.ssl.X509TrustManager
        public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            Intrinsics.checkNotNullParameter(chain, "chain");
            Intrinsics.checkNotNullParameter(authType, "authType");
            try {
                this.delegate.checkServerTrusted(chain, authType);
            } catch (CertificateException e) {
                onFailure(null, chain, e);
            }
        }

        @Override // javax.net.ssl.X509ExtendedTrustManager
        public void checkClientTrusted(X509Certificate[] chain, String authType, Socket socket) throws CertificateException {
            Intrinsics.checkNotNullParameter(chain, "chain");
            Intrinsics.checkNotNullParameter(authType, "authType");
            Intrinsics.checkNotNullParameter(socket, "socket");
            this.delegate.checkClientTrusted(chain, authType);
        }

        @Override // javax.net.ssl.X509ExtendedTrustManager
        public void checkClientTrusted(X509Certificate[] chain, String authType, SSLEngine engine) throws CertificateException {
            Intrinsics.checkNotNullParameter(chain, "chain");
            Intrinsics.checkNotNullParameter(authType, "authType");
            Intrinsics.checkNotNullParameter(engine, "engine");
            this.delegate.checkClientTrusted(chain, authType);
        }

        @Override // javax.net.ssl.X509TrustManager
        public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            Intrinsics.checkNotNullParameter(chain, "chain");
            Intrinsics.checkNotNullParameter(authType, "authType");
            this.delegate.checkClientTrusted(chain, authType);
        }

        @Override // javax.net.ssl.X509TrustManager
        public X509Certificate[] getAcceptedIssuers() {
            X509Certificate[] acceptedIssuers = this.delegate.getAcceptedIssuers();
            Intrinsics.checkNotNullExpressionValue(acceptedIssuers, "getAcceptedIssuers(...)");
            return acceptedIssuers;
        }
    }

    /* JADX INFO: compiled from: TlsPolicy.kt */
    @Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\t\u001a\u00020\nH\u0007J\b\u0010\u000b\u001a\u00020\fH\u0007J\b\u0010\r\u001a\u00020\bH\u0007J\u0012\u0010\u000e\u001a\u00020\b2\b\u0010\u000f\u001a\u0004\u0018\u00010\u0005H\u0007J\u0012\u0010\u0010\u001a\u00020\b2\b\u0010\u000f\u001a\u0004\u0018\u00010\u0005H\u0007J\u0010\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\bH\u0007J\b\u0010\u0014\u001a\u00020\u0015H\u0007R\u0016\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0006R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/https/TlsPolicy$Companion;", "", "()V", "LINDEN_DOMAINS", "", "", "[Ljava/lang/String;", "allowUntrustedCertificates", "", "createHostnameVerifier", "Ljavax/net/ssl/HostnameVerifier;", "createTrustManager", "Ljavax/net/ssl/X509ExtendedTrustManager;", "getAllowUntrustedCertificates", "isLindenHost", "host", "mayBypass", "setAllowUntrustedCertificates", "", "allow", "systemTrustManager", "Ljavax/net/ssl/X509TrustManager;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final void setAllowUntrustedCertificates(boolean allow) {
            if (allow != TlsPolicy.allowUntrustedCertificates) {
                Debug.Printf("TLS: untrusted certificates %s for non-Linden hosts", allow ? "allowed" : "rejected");
            }
            TlsPolicy.allowUntrustedCertificates = allow;
        }

        @JvmStatic
        public final boolean getAllowUntrustedCertificates() {
            return TlsPolicy.allowUntrustedCertificates;
        }

        @JvmStatic
        public final boolean isLindenHost(String host) {
            if (host == null) {
                return false;
            }
            Locale US = Locale.US;
            Intrinsics.checkNotNullExpressionValue(US, "US");
            String h = host.toLowerCase(US);
            Intrinsics.checkNotNullExpressionValue(h, "toLowerCase(...)");
            if (KtTextDefaults.endsWith$default(h, ".", false, 2, (Object) null)) {
                String strSubstring = h.substring(0, h.length() - 1);
                Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                h = strSubstring;
            }
            for (String domain : TlsPolicy.LINDEN_DOMAINS) {
                if (Intrinsics.areEqual(h, domain) || KtTextDefaults.endsWith$default(h, '.' + domain, false, 2, (Object) null)) {
                    return true;
                }
            }
            return false;
        }

        @JvmStatic
        public final boolean mayBypass(String host) {
            return (!TlsPolicy.allowUntrustedCertificates || host == null || isLindenHost(host)) ? false : true;
        }

        @JvmStatic
        public final X509ExtendedTrustManager createTrustManager() {
            return new PolicyTrustManager(systemTrustManager());
        }

        @JvmStatic
        public final HostnameVerifier createHostnameVerifier() {
            return new PolicyHostnameVerifier(OkHostnameVerifier.INSTANCE);
        }

        @JvmStatic
        public final X509TrustManager systemTrustManager() {
            try {
                TrustManagerFactory factory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
                factory.init((KeyStore) null);
                TrustManager[] trustManagers = factory.getTrustManagers();
                Intrinsics.checkNotNullExpressionValue(trustManagers, "getTrustManagers(...)");
                for (TrustManager trustManager : trustManagers) {
                    if (trustManager instanceof X509TrustManager) {
                        return (X509TrustManager) trustManager;
                    }
                }
                throw new IllegalStateException("No system X509TrustManager");
            } catch (Exception e) {
                throw new IllegalStateException("No system X509TrustManager", e);
            }
        }
    }
}
