package id.forex.analisa;

import android.app.*;
import android.content.Context;
import android.content.Intent;
import android.os.*;

/* Menjaga aplikasi tetap hidup di latar belakang supaya sinyal tetap dipantau. */
public class KeepService extends Service {
    PowerManager.WakeLock wl;

    @Override public int onStartCommand(Intent i, int f, int id) {
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel("jaga", "Pemantauan sinyal", NotificationManager.IMPORTANCE_LOW));
        }
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, "jaga") : new Notification.Builder(this);
        b.setContentTitle("Analisa Forex memantau sinyal")
         .setSmallIcon(android.R.drawable.ic_dialog_info)
         .setContentIntent(PendingIntent.getActivity(this, 0,
             new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
        startForeground(1, b.build());
        if (wl == null) {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "analisa:pantau");
            wl.acquire();
        }
        return START_STICKY;
    }

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onDestroy() {
        if (wl != null && wl.isHeld()) wl.release();
        super.onDestroy();
    }
}
