package com.lumiyaviewer.lumiya.ui.login;

import kotlin.text.KtTextDefaults;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import com.google.common.io.CharStreams;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.ThemedActivity;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: TOSActivity.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u00012\u00020\u0002B\u0005¢\u0006\u0002\u0010\u0003J\u0010\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H\u0016J\u0012\u0010\b\u001a\u00020\u00052\b\u0010\t\u001a\u0004\u0018\u00010\nH\u0014¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/login/TOSActivity;", "Lcom/lumiyaviewer/lumiya/ui/common/ThemedActivity;", "Landroid/view/View$OnClickListener;", "()V", "onClick", "", "view", "Landroid/view/View;", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class TOSActivity extends ThemedActivity implements View.OnClickListener {
    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        switch (view.getId()) {
            case R.id.tos_accept_button /* com.lumiyaviewer.lumiya.R.id.tos_accept_button */:
                setResult(-1);
                finish();
                break;
            case R.id.tos_decline_button /* com.lumiyaviewer.lumiya.R.id.tos_decline_button */:
                setResult(0);
                finish();
                break;
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        String style;
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tos);
        findViewById(R.id.tos_accept_button).setOnClickListener(this);
        findViewById(R.id.tos_decline_button).setOnClickListener(this);
        WebView webView = (WebView) findViewById(R.id.tos_view);
        webView.setBackgroundColor(Color.parseColor(isLightTheme() ? "#FFFFFF" : "#000000"));
        if (isLightTheme()) {
            style = "\tbackground-color: #FFFFFF;\n\tcolor: #000000;\n";
        } else {
            style = "\tbackground-color: #000000;\n\tcolor: #FFFFFF;\n";
        }
        try {
            InputStream open = getAssets().open("tos/index.html");
            Intrinsics.checkNotNullExpressionValue(open, "open(...)");
            String html = CharStreams.toString(new InputStreamReader(open));
            open.close();
            Intrinsics.checkNotNull(html);
            webView.loadData(KtTextDefaults.replace$default(html, "<!-- STYLES -->", style, false, 4, (Object) null), "text/html", "UTF-8");
        } catch (IOException e) {
            Debug.Warning(e);
        }
    }
}
