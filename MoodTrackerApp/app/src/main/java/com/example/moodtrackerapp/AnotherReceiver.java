package com.example.moodtrackerapp;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.preference.PreferenceManager;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationManagerCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import java.util.Locale;
import java.util.TimeZone;

public class AnotherReceiver extends BroadcastReceiver {
    private NotificationManagerCompat notificationManagerCompat;


    @Override
    public void onReceive(final Context context, Intent intent) {

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference docRef = db.collection("Experiment_Settings").document("Settings");

        final AlarmManager alarmMgr = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        final Intent intent2 = new Intent(context, SendNotifications.class);
        intent2.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);

        docRef.get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {
                        String Synchronize = document.getData().get("Synchronize").toString();

                        //Use Times from shared preferences!
                        if(Synchronize == "false"){

                            if(PreferenceManager.getDefaultSharedPreferences(context).contains("LocalNotificationTimes") == false){
                                savePreferences.saveString(context , "firstNotification", "");
                            }

                            String notificationTimes = context.getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE).getString("LocalNotificationTimes", "");

                            if(notificationTimes != ""){

                                //get the offline notification times
                                String[] offTimes = notificationTimes.split(";");
                                int i = 0;
                                PendingIntent alarmIntent;

                                for( String k: offTimes ){
                                    System.out.println("k = "+k);

                                    //Get a String that can be converted to date with the parser below
                                    String res2 = k.replaceAll(" GMT\\+0000 \\(UTC\\)", "");

                                    Calendar cal = Calendar.getInstance();
                                    //Java dates and Timezones are practically hell
                                    cal.setTimeZone(TimeZone.getTimeZone("GMT" + 2));
                                    DateFormat df6 = new SimpleDateFormat("EEE MMM dd yyyy HH:mm:ss", Locale.ENGLISH);

                                    try {
                                        cal.setTime(df6.parse(res2));
                                    } catch (ParseException e) {
                                        System.out.println("There was a mistake while parsing the date");
                                        e.printStackTrace();
                                    }

                                    Calendar test = Calendar.getInstance();
                                    //Check whether the notification time is in the future or not (or now)
                                    if(cal.after(test)){
                                        //Set the alarm, param i is important because the alarms would overwrite themselves otherwise
                                        alarmIntent = PendingIntent.getBroadcast(context, i, intent2, 0);
                                        alarmMgr.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), alarmIntent);
                                    }

                                    //Some debugging help
                                    boolean alarmUp = (PendingIntent.getBroadcast(context, 0,
                                            new Intent(context, SendNotifications.class),
                                            PendingIntent.FLAG_NO_CREATE) != null);

                                    if (alarmUp) {
                                        Log.d("myTag", "Alarm is already active");
                                    }

                                    i++;
                                }


                            }else{
                                System.out.println("Something went wrong");
                            }
                        }else{
                            String OnlineNotificationTimes = document.getData().get("Notification_Times").toString();

                            String[] oTimes = OnlineNotificationTimes.split(";");
                            int i = 0;
                            PendingIntent alarmIntent;
                            for( String k: oTimes ){
                                String res2 = k.replaceAll(" GMT\\+0000 \\(UTC\\)", "");

                                Calendar cal = Calendar.getInstance();
                                cal.setTimeZone(TimeZone.getTimeZone("GMT" + 2));
                                DateFormat df6 = new SimpleDateFormat("EEE MMM dd yyyy HH:mm:ss", Locale.ENGLISH);

                               try {
                                    cal.setTime(df6.parse(res2));
                                } catch (ParseException e) {
                                    System.out.println("Something went wrong wile parsing the date");
                                    e.printStackTrace();
                                }

                                Calendar test = Calendar.getInstance();
                                if(cal.after(test)){
                                    //set notification if the notification time is in the future
                                    alarmIntent = PendingIntent.getBroadcast(context, i, intent2, 0);
                                    alarmMgr.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), alarmIntent);
                                }

                                //some debugging help
                                boolean alarmUp = (PendingIntent.getBroadcast(context, 0,
                                        new Intent(context, SendNotifications.class),
                                        PendingIntent.FLAG_NO_CREATE) != null);

                                if (alarmUp) {
                                    Log.d("myTag", "Alarm is already active");
                                }
                                i++;
                            }
                        }
                    }
                }else{

                    if(context.getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE).contains("LocalNotificationTimes") == false){
                        savePreferences.saveString(context , "firstNotification", "");
                    }

                    String notificationTimes = context.getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE).getString("LocalNotificationTimes", "");

                    if(notificationTimes != ""){

                        String[] offTimes = notificationTimes.split(";");

                        int i= 0;
                        PendingIntent alarmIntent;

                        //Practically the same as the first part of the class
                        for( String k: offTimes ){
                            String res2 = k.replaceAll(" GMT\\+0000 \\(UTC\\)", "");

                            Calendar cal = Calendar.getInstance();
                            cal.setTimeZone(TimeZone.getTimeZone("GMT" + 2));
                            DateFormat df6 = new SimpleDateFormat("EEE MMM dd yyyy HH:mm:ss", Locale.ENGLISH);

                            try {
                                cal.setTime(df6.parse(res2));
                            } catch (ParseException e) {
                                System.out.println("Something went wrong when parsing the date");
                                e.printStackTrace();
                            }

                            Calendar test = Calendar.getInstance();
                            if(cal.after(test)){
                                alarmIntent = PendingIntent.getBroadcast(context, i, intent2, 0);
                                alarmMgr.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), alarmIntent);
                            }

                            boolean alarmUp = (PendingIntent.getBroadcast(context, 0,
                                    new Intent(context, SendNotifications.class),
                                    PendingIntent.FLAG_NO_CREATE) != null);

                            if (alarmUp) {
                                Log.d("myTag", "Alarm is already active");
                            }
                            i++;
                        }
                    }else{
                        System.out.println("Something went wrong");
                    }
                }
            }
        });
    }
}