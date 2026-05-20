package com.example.moodtrackerapp;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

public class NotificationApp extends Application  {

    public static final  String CHANNEL_1_ID = "questionnaireNotification";
    public static final String CHANNEL_2_ID = "friendRequestNotification";
    public static final String CHANNEL_3_ID = "companionDataNotification";

    @Override
    public void onCreate() {
        super.onCreate();

        this.createNotificationChannels();
    }

    private void createNotificationChannels()  {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel1 = new NotificationChannel(
                    CHANNEL_1_ID,
                    "Questionnaire available",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel1.setDescription("Questionnaire available");

            NotificationChannel channel2 = new NotificationChannel(
                    CHANNEL_2_ID,
                    "Companion request",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel2.setDescription("Companion Request");

            NotificationChannel channel3 = new NotificationChannel(
                    CHANNEL_3_ID,
                    "Companiondata available",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel3.setDescription("Companiondata available");

            NotificationManager manager = this.getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel1);
            manager.createNotificationChannel(channel2);
            manager.createNotificationChannel(channel3);
        }
    }
}
