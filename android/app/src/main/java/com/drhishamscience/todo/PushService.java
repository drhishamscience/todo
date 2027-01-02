package com.drhishamscience.todo;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.content.SharedPreferences;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class PushService extends FirebaseMessagingService {
    @Override
    public void onMessageReceived(RemoteMessage msg) {
        String title = "رسالة جديدة";
        String body = "";
        if (msg.getNotification() != null) {
            if (msg.getNotification().getTitle() != null) title = msg.getNotification().getTitle();
            if (msg.getNotification().getBody() != null) body = msg.getNotification().getBody();
        } else {
            if (msg.getData().get("title") != null) title = msg.getData().get("title");
            if (msg.getData().get("body") != null) body = msg.getData().get("body");
        }
        Context ctx = getApplicationContext();
        boolean locked = false;
        try {
            SharedPreferences sp = ctx.getSharedPreferences("loop_prefs", Context.MODE_PRIVATE);
            locked = sp.getBoolean("app_locked", false);
        } catch (Exception e) { }
        if (locked) {
            title = "Loop";
            body = "عندك رسالة جديدة — افتح التطبيق عشان تشوفها";
        }
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        String ch = "messages";
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(ch, "الرسايل", NotificationManager.IMPORTANCE_HIGH));
        }
        Intent i = new Intent(ctx, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder b = new NotificationCompat.Builder(ctx, ch)
            .setSmallIcon(R.drawable.ic_stat_loop)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)
            .setVisibility(locked ? NotificationCompat.VISIBILITY_SECRET : NotificationCompat.VISIBILITY_PRIVATE);
        try { NotificationManagerCompat.from(ctx).notify((int) (System.currentTimeMillis() % 100000), b.build()); } catch (SecurityException e) { }
    }
}
