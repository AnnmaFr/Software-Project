package com.example.moodtrackerapp;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;


public class SendNotifications extends BroadcastReceiver {
    private NotificationManagerCompat notificationManagerCompat;


    private void showNotification(Context context) {
        PendingIntent contentIntent = PendingIntent.getActivity(context, 0,
                new Intent(context, Questionnaire.class), 0);

        NotificationCompat.Builder mBuilder =
                new NotificationCompat.Builder(context, NotificationApp.CHANNEL_1_ID)
                        .setSmallIcon(R.drawable.ic_android_black_24dp)
                        .setContentTitle("Daily Questionnaire")
                        .setContentText("Your Questionnaire is ready!")
                        .setPriority(NotificationCompat.PRIORITY_HIGH);

        mBuilder.setContentIntent(contentIntent);
        mBuilder.setDefaults(Notification.DEFAULT_SOUND);
        mBuilder.setAutoCancel(true);
        NotificationManager mNotificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        mNotificationManager.notify(1, mBuilder.build());

    }

    private void showNotification2(Context context) {
        PendingIntent contentIntent = PendingIntent.getActivity(context, 0,
                new Intent(context, Questionnaire2.class), 0);

        NotificationCompat.Builder mBuilder =
                new NotificationCompat.Builder(context, NotificationApp.CHANNEL_2_ID)
                        .setSmallIcon(R.drawable.ic_android_black_24dp)
                        .setContentTitle("Daily Questionnaire")
                        .setContentText("Your Questionnaire is ready!");

        mBuilder.setContentIntent(contentIntent);
        mBuilder.setDefaults(Notification.DEFAULT_SOUND);
        mBuilder.setAutoCancel(true);
        NotificationManager mNotificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        mNotificationManager.notify(1, mBuilder.build());

    }


    @Override
    public void onReceive(final Context context, Intent intent) {
        String pref = context.getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE).getString("firstNotification", "");

        //send the right notification according to the current value of firstNotification
        if(pref != ""){

            if(pref == "false"){
                savePreferences.saveString(context , "firstNotification", "true");
                showNotification(context);

            }else{
                showNotification2(context);
            }

        }else{
            savePreferences.saveString(context , "firstNotification", "true");
            showNotification(context);
        }




    }
}