package com.example.meteo_projet.services;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.example.meteo_projet.R;
import com.example.meteo_projet.activities.AlertDetailsActivity;
import com.example.meteo_projet.models.WeatherAlert;

public class NotificationHelper {

    private static final String CHANNEL_ID = "stormguard_alerts_channel";
    private static final String CHANNEL_NAME = "Alertes Météorologiques StormGuard";
    private static final String CHANNEL_DESC = "Notifications d'alertes météorologiques critiques et sévères.";

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(CHANNEL_DESC);
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static void sendDemoNotification(Context context, WeatherAlert alert) {
        createNotificationChannel(context);

        Intent intent = new Intent(context, AlertDetailsActivity.class);
        intent.putExtra("EXTRA_ALERT_ID", alert.getId());
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0)
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_warning_triangle)
                .setContentTitle("DÉMO: " + alert.getTitle())
                .setContentText(alert.getRegion() + " • " + alert.getDescription())
                .setStyle(new NotificationCompat.BigTextStyle().bigText(alert.getDescription()))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }
}