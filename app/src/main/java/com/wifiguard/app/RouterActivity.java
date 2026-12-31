package com.wifiguard.app;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.view.ViewGroup;

public class RouterActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(13,28,48));
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        TextView note = new TextView(this);
        note.setText("Kontrol router ZTE — login hanya di perangkat Anda. Cari menu Access Control, WLAN MAC Filter, atau Blacklist jika tersedia. Nama menu berbeda menurut tipe dan firmware.");
        note.setTextColor(Color.DKGRAY);
        note.setPadding(18,14,18,14);
        page.addView(note);
        WebView web = new WebView(this);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        String gateway = getIntent().getStringExtra("gateway");
        if (gateway == null || gateway.trim().isEmpty()) gateway = "192.168.1.1";
        web.loadUrl("http://" + gateway);
        page.addView(web, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(page);
    }
}
