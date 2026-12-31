package com.wifiguard.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.content.Intent;
import android.net.wifi.WifiManager;
import android.net.Uri;
import android.text.format.Formatter;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Typeface;
import android.graphics.Color;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
    LinearLayout list;
    TextView status, info;
    Button scanButton, routerButton;
    ExecutorService executor = Executors.newSingleThreadExecutor();
    String gateway = null;
    final int navy = Color.rgb(13, 28, 48);
    final int blue = Color.rgb(25, 105, 190);

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(22, 26, 22, 18);
        page.setBackgroundColor(Color.rgb(244,247,251));

        TextView title = new TextView(this);
        title.setText("WiFi Guard");
        title.setTextSize(27); title.setTypeface(null, Typeface.BOLD); title.setTextColor(navy);
        page.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Pemindai jaringan WiFi lokal");
        subtitle.setTextSize(14); subtitle.setTextColor(Color.DKGRAY);
        page.addView(subtitle);

        info = new TextView(this);
        info.setText("Mengambil informasi WiFi…");
        info.setTextColor(navy); info.setPadding(0,18,0,12);
        page.addView(info);

        scanButton = new Button(this);
        scanButton.setText("Pindai perangkat");
        page.addView(scanButton);

        routerButton = new Button(this);
        routerButton.setText("Buka kontrol router di aplikasi");
        page.addView(routerButton);

        status = new TextView(this);
        status.setText("Belum dipindai. Hubungkan HP ke WiFi yang ingin diperiksa.");
        status.setTextColor(navy); status.setPadding(0,14,0,10);
        page.addView(status);

        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        page.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));

        TextView note = new TextView(this);
        note.setText("Catatan: hasil pemindaian bergantung pada perangkat dan pengaturan jaringan. Android dapat membatasi deteksi perangkat; alamat MAC/nama perangkat mungkin tidak tersedia. Pemblokiran dilakukan melalui halaman admin router, bukan dengan memutus perangkat secara paksa.");
        note.setTextSize(12); note.setTextColor(Color.GRAY);
        page.addView(note);

        setContentView(page);
        loadWifiInfo();

        scanButton.setOnClickListener(v -> scan());
        routerButton.setOnClickListener(v -> openRouter());
    }

    void loadWifiInfo() {
        try {
            WifiManager wm = (WifiManager)getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            int ip = wm.getDhcpInfo().ipAddress;
            int gw = wm.getDhcpInfo().gateway;
            String local = Formatter.formatIpAddress(ip);
            gateway = Formatter.formatIpAddress(gw);
            info.setText("IP HP: " + local + "\nRouter/gateway: " + gateway);
        } catch (Exception e) {
            info.setText("Tidak dapat membaca info WiFi. Pastikan WiFi aktif.");
        }
    }

    void scan() {
        loadWifiInfo();
        if (gateway == null || gateway.equals("0.0.0.0")) {
            status.setText("WiFi belum terhubung atau gateway tidak terbaca.");
            return;
        }
        scanButton.setEnabled(false);
        list.removeAllViews();
        status.setText("Memindai jaringan… proses dapat memerlukan waktu.");
        String gw = gateway;
        executor.execute(() -> {
            ArrayList<String> found = new ArrayList<>();
            try {
                String[] p = gw.split("\\.");
                String prefix = p[0]+"."+p[1]+"."+p[2]+".";
                for (int i=1; i<=254; i++) {
                    String host = prefix+i;
                    if (host.equals(gw)) continue;
                    boolean alive = false;
                    try {
                        InetAddress addr = InetAddress.getByName(host);
                        alive = addr.isReachable(250);
                        if (!alive) {
                            int[] ports = {80,443,554,22,8080,8000};
                            for (int port : ports) {
                                try (Socket s = new Socket()) {
                                    s.connect(new InetSocketAddress(host, port), 120);
                                    alive = true; break;
                                } catch (Exception ignored) {}
                            }
                        }
                    } catch (Exception ignored) {}
                    if (alive) found.add(host);
                }
            } catch (Exception ignored) {}
            final ArrayList<String> result = found;
            runOnUiThread(() -> {
                scanButton.setEnabled(true);
                status.setText("Selesai. Terlihat " + result.size() + " perangkat selain router. Ini bukan daftar yang dijamin lengkap.");
                if (result.isEmpty()) addRow("Tidak ada perangkat yang terdeteksi", "Perangkat mungkin memblokir ping/port scan.");
                for (String ip : result) addRow("Perangkat di jaringan", ip);
            });
        });
    }

    void addRow(String name, String detail) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(16,12,16,12);
        card.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,6,0,6);
        card.setLayoutParams(lp);
        TextView a = new TextView(this); a.setText(name); a.setTextColor(navy);
        a.setTypeface(null, Typeface.BOLD); a.setTextSize(15);
        TextView d = new TextView(this); d.setText(detail); d.setTextColor(Color.DKGRAY);
        card.addView(a); card.addView(d); list.addView(card);
    }

    void openRouter() {
        try {
            Intent intent = new Intent(this, RouterActivity.class);
            intent.putExtra("gateway", (gateway == null || gateway.equals("0.0.0.0")) ? "192.168.1.1" : gateway);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Tidak dapat membuka kontrol router", Toast.LENGTH_SHORT).show();
        }
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
