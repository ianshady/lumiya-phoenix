package com.lumiyaviewer.lumiya.slproto.https;

import kotlin.text.KtTextDefaults;

import androidx.exifinterface.media.ExifInterface;
import com.google.common.net.HttpHeaders;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.lumiyaviewer.lumiya.Debug;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Proxy;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509ExtendedTrustManager;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import okhttp3.ConnectionPool;
import okhttp3.Dns;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/* JADX INFO: compiled from: SLHTTPSConnection.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0006\b\u0016\u0018\u0000 \u00042\u00020\u0001:\u0004\u0003\u0004\u0005\u0006B\u0005¢\u0006\u0002\u0010\u0002¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/https/SLHTTPSConnection;", "", "()V", "CharsetStripInterceptor", "Companion", "DNSforDNS", "SLDNS", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLHTTPSConnection {
    private static final long CONNECT_TIMEOUT = 60;
    private static final long READ_TIMEOUT = 60;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static X509ExtendedTrustManager trustManager = TlsPolicy.INSTANCE.createTrustManager();
    private static OkHttpClient okHttpClient = new OkHttpClient.Builder().proxy(Proxy.NO_PROXY).dns(new SLDNS()).connectionPool(new ConnectionPool(16, 5, TimeUnit.MINUTES) /* BUILD 9.119: idle pool matched to bounded fetch concurrency; 8 forced TLS re-handshake churn under burst */).connectTimeout(60, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).hostnameVerifier(TlsPolicy.INSTANCE.createHostnameVerifier()).addNetworkInterceptor(new CharsetStripInterceptor()).sslSocketFactory(INSTANCE.getSocketFactory(), trustManager).build();

    @JvmStatic
    public static final OkHttpClient getOkHttpClient() {
        return INSTANCE.getOkHttpClient();
    }

    /* JADX INFO: compiled from: SLHTTPSConnection.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0016¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/https/SLHTTPSConnection$CharsetStripInterceptor;", "Lokhttp3/Interceptor;", "()V", "intercept", "Lokhttp3/Response;", "chain", "Lokhttp3/Interceptor$Chain;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class CharsetStripInterceptor implements Interceptor {
        @Override // okhttp3.Interceptor
        public Response intercept(Interceptor.Chain chain) throws IOException {
            Intrinsics.checkNotNullParameter(chain, "chain");
            Request request = chain.request();
            String header = request.header(HttpHeaders.CONTENT_TYPE);
            if (header == null || !KtTextDefaults.contains$default((CharSequence) header, (CharSequence) ";", false, 2, (Object) null)) {
                return chain.proceed(request);
            }
            int indexOf = KtTextDefaults.indexOf$default((CharSequence) header, ";", 0, false, 6, (Object) null);
            if (indexOf != -1) {
                String strSubstring = header.substring(0, indexOf);
                Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                header = strSubstring;
            }
            return chain.proceed(request.newBuilder().header(HttpHeaders.CONTENT_TYPE, header).build());
        }
    }

    /* JADX INFO: compiled from: SLHTTPSConnection.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0016\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u00052\u0006\u0010\u0007\u001a\u00020\bH\u0016R\u000e\u0010\u0003\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/https/SLHTTPSConnection$DNSforDNS;", "Lokhttp3/Dns;", "()V", "systemDns", "lookup", "", "Ljava/net/InetAddress;", "hostname", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class DNSforDNS implements Dns {
        private final Dns systemDns = Dns.SYSTEM;

        @Override // okhttp3.Dns
        public List<InetAddress> lookup(String hostname) throws UnknownHostException {
            Intrinsics.checkNotNullParameter(hostname, "hostname");
            try {
                List<InetAddress> listLookup = this.systemDns.lookup(hostname);
                if (listLookup.isEmpty()) {
                    throw new UnknownHostException(hostname);
                }
                return listLookup;
            } catch (UnknownHostException e) {
                if (!StringsKt.equals(hostname, "dns.google.com", true)) {
                    throw e;
                }
                Debug.Printf("DNS: Falling back to static IP addresses for %s", hostname);
                ArrayList arrayList = new ArrayList();
                arrayList.add(InetAddress.getByName("64.233.164.101"));
                arrayList.add(InetAddress.getByName("64.233.164.113"));
                arrayList.add(InetAddress.getByName("64.233.164.139"));
                arrayList.add(InetAddress.getByName("64.233.164.138"));
                arrayList.add(InetAddress.getByName("64.233.164.100"));
                arrayList.add(InetAddress.getByName("64.233.164.102"));
                return arrayList;
            }
        }
    }

    /* JADX INFO: compiled from: SLHTTPSConnection.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0016\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u00072\u0006\u0010\t\u001a\u00020\nH\u0016J\u0016\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\b0\u00072\u0006\u0010\f\u001a\u00020\nH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/https/SLHTTPSConnection$SLDNS;", "Lokhttp3/Dns;", "()V", "httpResolverClient", "Lokhttp3/OkHttpClient;", "systemDns", "lookup", "", "Ljava/net/InetAddress;", "hostname", "", "tryResolveOverHTTP", "str", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class SLDNS implements Dns {
        private final Dns systemDns = Dns.SYSTEM;
        private final OkHttpClient httpResolverClient = new OkHttpClient.Builder().dns(new DNSforDNS()).connectTimeout(60, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).build();

        private final List<InetAddress> tryResolveOverHTTP(String str) throws UnknownHostException {
            String str2 = "data";
            Debug.Printf("DNS: Trying to resolve over HTTPS: hostname = %s", str);
            try {
                Response execute = this.httpResolverClient.newCall(new Request.Builder().url(new HttpUrl.Builder().scheme("https").host("dns.google.com").addPathSegment("resolve").addQueryParameter("name", str).addQueryParameter("type", ExifInterface.GPS_MEASUREMENT_IN_PROGRESS).build()).get().build()).execute();
                if (!execute.isSuccessful()) {
                    Debug.Printf("DNS: Failed to resolve over HTTPS: error code %d, error message %s", Integer.valueOf(execute.code()), execute.message());
                    throw new UnknownHostException(str);
                }
                ResponseBody responseBodyBody = execute.body();
                Intrinsics.checkNotNull(responseBodyBody);
                JsonObject asJsonObject = JsonParser.parseString(responseBodyBody.string()).getAsJsonObject();
                Intrinsics.checkNotNullExpressionValue(asJsonObject, "getAsJsonObject(...)");
                ArrayList arrayList = new ArrayList();
                JsonArray answers = asJsonObject.getAsJsonArray("Answer");
                if (answers != null) {
                    for (JsonElement jsonElement : answers) {
                        if (jsonElement.isJsonObject()) {
                            JsonObject asJsonObject2 = jsonElement.getAsJsonObject();
                            if (asJsonObject2.has("name") && asJsonObject2.has("type")) {
                                if (asJsonObject2.has(str2)) {
                                    String asString = asJsonObject2.get("name").getAsString();
                                    int asInt = asJsonObject2.get("type").getAsInt();
                                    String asString2 = asJsonObject2.get(str2).getAsString();
                                    String str3 = str2;
                                    boolean z = true;
                                    if (!StringsKt.equals(asString, str + '.', true) || asInt != 1) {
                                        str2 = str3;
                                    } else {
                                        if (asString2 != null) {
                                            if (asString2.length() <= 0) {
                                                z = false;
                                            }
                                            if (z) {
                                                Debug.Printf("DNS: Resolving '%s': found good result '%s'", str, asString2);
                                                InetAddress byName = InetAddress.getByName(asString2);
                                                if (byName == null) {
                                                    str2 = str3;
                                                } else {
                                                    arrayList.add(byName);
                                                    str2 = str3;
                                                }
                                            }
                                        }
                                        str2 = str3;
                                    }
                                }
                            }
                        }
                    }
                }
                if (!arrayList.isEmpty()) {
                    return arrayList;
                }
                Debug.Printf("DNS: Failed to resolve over HTTPS: hostname = %s, no valid answers", str);
                throw new UnknownHostException(str);
            } catch (Exception e) {
                Debug.Printf("DNS: Failed to resolve over HTTPS: hostname = %s, error = %s", str, e.getMessage());
                throw new UnknownHostException(str);
            }
        }

        @Override // okhttp3.Dns
        public List<InetAddress> lookup(String hostname) throws UnknownHostException {
            Intrinsics.checkNotNullParameter(hostname, "hostname");
            try {
                List<InetAddress> listLookup = this.systemDns.lookup(hostname);
                if (listLookup.isEmpty()) {
                    throw new UnknownHostException(hostname);
                }
                return listLookup;
            } catch (UnknownHostException e) {
                try {
                    List<InetAddress> listTryResolveOverHTTP = tryResolveOverHTTP(hostname);
                    if (listTryResolveOverHTTP.isEmpty()) {
                        throw new UnknownHostException(hostname);
                    }
                    return listTryResolveOverHTTP;
                } catch (UnknownHostException e2) {
                    if (!StringsKt.equals(hostname, "login.agni.lindenlab.com", true)) {
                        throw e2;
                    }
                    Debug.Printf("DNS: Falling back to static address for %s", hostname);
                    ArrayList arrayList = new ArrayList();
                    arrayList.add(InetAddress.getByName("216.82.57.58"));
                    return arrayList;
                }
            }
        }
    }

    /* JADX INFO: compiled from: SLHTTPSConnection.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\n\u001a\u00020\u0007H\u0007J\b\u0010\u000b\u001a\u00020\fH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/https/SLHTTPSConnection$Companion;", "", "()V", "CONNECT_TIMEOUT", "", "READ_TIMEOUT", "okHttpClient", "Lokhttp3/OkHttpClient;", "trustManager", "Ljavax/net/ssl/X509ExtendedTrustManager;", "getOkHttpClient", "getSocketFactory", "Ljavax/net/ssl/SSLSocketFactory;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final OkHttpClient getOkHttpClient() {
            return SLHTTPSConnection.okHttpClient;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final SSLSocketFactory getSocketFactory() {
            try {
                SSLContext sslContext = SSLContext.getInstance("TLS");
                sslContext.init(null, new TrustManager[]{SLHTTPSConnection.trustManager}, null);
                SSLSocketFactory socketFactory = sslContext.getSocketFactory();
                Intrinsics.checkNotNullExpressionValue(socketFactory, "getSocketFactory(...)");
                return socketFactory;
            } catch (Exception e) {
                throw new IllegalStateException("Cannot initialise TLS", e);
            }
        }
    }
}
