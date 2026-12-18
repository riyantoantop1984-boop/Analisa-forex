package id.forex.analisa;

import android.app.*;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import java.io.InputStream;
import java.util.Scanner;

public class MainActivity extends Activity {
    int nomor = 100;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c = new NotificationChannel("sinyal", "Sinyal forex", NotificationManager.IMPORTANCE_HIGH);
            getSystemService(NotificationManager.class).createNotificationChannel(c);
        }
        WebView w = new WebView(this);
        w.getSettings().setJavaScriptEnabled(true);
        w.getSettings().setDomStorageEnabled(true);
        w.addJavascriptInterface(new Object() {
            @JavascriptInterface public void copy(String text) {
                ClipboardManager c = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                c.setPrimaryClip(ClipData.newPlainText("analisa", text));
            }
            @JavascriptInterface public void notify(String judul, String isi) { kirim(judul, isi); }
            @JavascriptInterface public void keepAlive(boolean on) { jaga(on); }
        }, "Android");
        setContentView(w);
        try (InputStream in = getAssets().open("index.html");
             Scanner s = new Scanner(in, "UTF-8").useDelimiter("\\A")) {
            w.loadDataWithBaseURL("https://analisa.local/", s.hasNext() ? s.next() : "", "text/html", "UTF-8", null);
        } catch (Exception e) {
            w.loadData("Gagal memuat aplikasi", "text/plain", "UTF-8");
        }
    }

    // back = sembunyikan app (pemantauan tetap jalan), bukan menutup
    @Override public void onBackPressed() { moveTaskToBack(true); }

    // app benar-benar ditutup: hentikan layanan latar supaya tidak menahan baterai
    @Override protected void onDestroy() {
        if (isFinishing()) jaga(false);
        super.onDestroy();
    }

    void kirim(String judul, String isi) {
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, "sinyal") : new Notification.Builder(this);
        b.setContentTitle(judul).setContentText(isi)
         .setStyle(new Notification.BigTextStyle().bigText(isi))
         .setSmallIcon(android.R.drawable.ic_dialog_info)
         .setAutoCancel(true)
         .setDefaults(Notification.DEFAULT_ALL)
         .setContentIntent(PendingIntent.getActivity(this, 0,
             new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
        getSystemService(NotificationManager.class).notify(nomor++, b.build());
    }

    void jaga(boolean on) {
        Intent i = new Intent(this, KeepService.class);
        if (on) {
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
        } else {
            stopService(i);
        }
    }
}
