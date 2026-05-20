package com.example.moodtrackerapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class Autostart extends BroadcastReceiver
{
    @Override
    public void onReceive(Context context, Intent intent) {

        //This call is supposed to start the service that will set the alarms for notifications on device startup and date changed

        if (intent.getAction().equalsIgnoreCase(Intent.ACTION_BOOT_COMPLETED)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(new Intent(context, Service2.class));
            } else {
                context.startService(new Intent(context, Service2.class));
            }
        }else if(intent.getAction().equalsIgnoreCase(Intent.ACTION_DATE_CHANGED)){

            //In case our date changes we want to reset the firstNotifications value as well
            if(context.getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE).contains("firstNotification") == false){
                savePreferences.saveString(context , "firstNotification", "false");
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(new Intent(context, Service2.class));
            } else {
                context.startService(new Intent(context, Service2.class));
            }

        }
    }
}
