package com.example.moodtrackerapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationManagerCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class MyReceiver extends BroadcastReceiver {

    /*THIS CLASS CALCULATES THE NOTIFICATION TIMES LOCALLY. IT'S PRACTICALLY DOING THE SAME
    * AS THE METHOD IN THE CLOUD FUNCTIONS. SO FOR COMMENTS LOOK AT THE CLOUD FUNCTION. IT HAS BEEN
    * COMMENTED PROPERLY - sorry we are rather short on time*/

    private NotificationManagerCompat notificationManagerCompat;

    public int diff_minutes(Date dt2, Date dt1){

        long diff = (dt2.getTime() - dt1.getTime()) / 1000;
        diff /= 60;
        return Math.abs(Math.round(diff));

    }

    public static Calendar toCalendar(Date date){
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return cal;
    }

    public double randomIntFromInterval(int min,int max) { // min and max included
        return Math.floor(Math.random() * (max - min + 1) + min);
    }

    public Calendar randomDate(Date from,Date to) {

        Calendar calendar = Calendar.getInstance(); // creates a new calendar instance
        calendar.add(Calendar.DAY_OF_YEAR, 1);

        calendar.get(Calendar.HOUR_OF_DAY); // gets hour in 24h format


        int hour = (int) randomIntFromInterval(toCalendar(from).get(Calendar.HOUR_OF_DAY), toCalendar(to).get(Calendar.HOUR_OF_DAY));
        int minute;

        if(hour == toCalendar(to).get(Calendar.HOUR_OF_DAY) && hour == toCalendar(from).get(Calendar.HOUR_OF_DAY)){
            minute = (int) randomIntFromInterval(toCalendar(from).get(Calendar.MINUTE), toCalendar(to).get(Calendar.MINUTE));
        }
        else if(hour == toCalendar(to).get(Calendar.HOUR_OF_DAY) ){
            minute = (int) randomIntFromInterval(0, toCalendar(to).get(Calendar.MINUTE));
        }else if(hour == toCalendar(from).get(Calendar.HOUR_OF_DAY) ){
            minute = (int) randomIntFromInterval(toCalendar(from).get(Calendar.MINUTE), 59);
        }else{
            minute = (int) randomIntFromInterval(0, 59);
        }

        calendar.set( Calendar.HOUR_OF_DAY, hour);
        calendar.set( Calendar.MINUTE, minute);
        return calendar;
    }



    @Override
    public void onReceive(final Context context, Intent intent) {

        String pref = context.getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE).getString("firstNotification", "");

        if(pref == ""){
            savePreferences.saveString(context , "firstNotification", "false");
        }


        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference docRef = db.collection("Experiment_Settings").document("Settings");

        docRef.get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {
                        String Notification_Duration_AM_End = document.getData().get("Notification_Duration_AM_End").toString();
                        String Notification_Duration_AM_Start = document.getData().get("Notification_Duration_AM_Start").toString();

                        String Notification_Duration_PM_End = document.getData().get("Notification_Duration_PM_End").toString();
                        String Notification_Duration_PM_Start = document.getData().get("Notification_Duration_PM_Start").toString();

                        String Notification_Frequency_AM = document.getData().get("Notification_Frequency_AM").toString();
                        String Notification_Frequency_PM = document.getData().get("Notification_Frequency_PM").toString();

                        String[] nAMStart = Notification_Duration_AM_Start.split(":");
                        String[] nAMEnd = Notification_Duration_AM_End.split(":");
                        String[] nPMStart = Notification_Duration_PM_Start.split(":");
                        String[] nPMEnd = Notification_Duration_PM_End.split(":");


                        //NOTIFICATION PERIOD 1 constants

                        String res1 = nAMStart[0].replaceAll("0([0-9])", "$1");
                        String res12 = nAMStart[1].replaceAll("0([0-9])", "$1");

                        Calendar calendar = Calendar.getInstance();
                        calendar.add(Calendar.DAY_OF_YEAR, 1);
                        calendar.set( Calendar.HOUR_OF_DAY, Integer.parseInt(res1));
                        calendar.set( Calendar.MINUTE, Integer.parseInt(res12));
                        Date tomorrow = calendar.getTime();

                        String res2 = nAMEnd[0].replaceAll("0([0-9])", "$1");
                        String res22 = nAMEnd[1].replaceAll("0([0-9])", "$1");

                        Calendar calendar2 = Calendar.getInstance();
                        calendar2.add(Calendar.DAY_OF_YEAR, 1);
                        calendar2.set( Calendar.HOUR_OF_DAY, Integer.parseInt(res2));
                        calendar2.set( Calendar.MINUTE, Integer.parseInt(res22));
                        Date tomorrow2 = calendar2.getTime();

                        //NOTIFICATION PERIOD 2 constants

                        String res3 = nPMStart[0].replaceAll("0([0-9])", "$1");
                        String res32 = nPMStart[1].replaceAll("0([0-9])", "$1");

                        Calendar calendar3 = Calendar.getInstance();
                        calendar3.add(Calendar.DAY_OF_YEAR, 1);
                        calendar3.set( Calendar.HOUR_OF_DAY, Integer.parseInt(res3));
                        calendar3.set( Calendar.MINUTE, Integer.parseInt(res32));
                        Date tomorrow3 = calendar3.getTime();

                        String res4 = nPMEnd[0].replaceAll("0([0-9])", "$1");
                        String res42 = nPMEnd[1].replaceAll("0([0-9])", "$1");

                        Calendar calendar4 = Calendar.getInstance();
                        calendar4.add(Calendar.DAY_OF_YEAR, 1);
                        calendar4.set( Calendar.HOUR_OF_DAY, Integer.parseInt(res4));
                        calendar4.set( Calendar.MINUTE, Integer.parseInt(res42));
                        Date tomorrow4 = calendar4.getTime();

                        String TheTimes = "";
                        String TheTimes2 = "";
                        
                        if(diff_minutes(tomorrow, tomorrow2) < (Integer.parseInt(Notification_Frequency_AM)*30 + 120)){
                            TheTimes = tomorrow.toString();
                            Date nextTime = new Date(tomorrow.getTime() + 30*60000);

                            for(int i=0;i<Integer.parseInt(Notification_Frequency_AM);i++){

                                TheTimes += ';' + nextTime.toString();
                                nextTime = new Date(nextTime.getTime() + 30*60000);
                            }
                        }else{
                            ArrayList<Calendar> t = new ArrayList<>();

                            for(int i=0;i<Integer.parseInt(Notification_Frequency_AM);i++){

                                boolean x = true;
                                while(x){
                                    Calendar date = randomDate(tomorrow, tomorrow2);

                                    if(t.size() < 1){
                                       t.add(date);
                                        if(Integer.parseInt(Notification_Frequency_AM) == 1){
                                            x = false;
                                        }

                                    }else{
                                        boolean check = true;
                                        for (i = 0; i < t.size(); i++) {

                                            if(Math.abs(diff_minutes(t.get(i).getTime(), date.getTime())) < 30){
                                                check = false;
                                            }
                                        }
                                        if(check){
                                            //console.log("add next value");
                                            t.add(date);
                                            x = false;
                                        }
                                    }

                                }
                            }

                            for (int i = 0; i < t.size(); i++) {

                                if(i + 2 ==  t.size() ){
                                    TheTimes += t.get(i).toString();
                                }else{
                                    if(TheTimes == ""){
                                        TheTimes += t.get(i).toString();
                                    }
                                    else{
                                        TheTimes += ";" + t.get(i).toString();
                                    }
                                }
                            }
                        }

                        if(diff_minutes(tomorrow3, tomorrow4) < (Integer.parseInt(Notification_Frequency_PM)*30 + 120)){
                            TheTimes2 = tomorrow3.toString();
                            Date nextTime2 = new Date(tomorrow3.getTime() + 30*60000);

                            for(int i=0;i<Integer.parseInt(Notification_Frequency_PM);i++){

                                TheTimes2 += ';' + nextTime2.toString();
                                nextTime2 = new Date(nextTime2.getTime() + 30*60000);
                            }
                        }else{
                            ArrayList<Calendar> t2 = new ArrayList<>();

                            for(int i=0;i<Integer.parseInt(Notification_Frequency_PM);i++){

                                boolean x = true;
                                while(x){
                                    Calendar date = randomDate(tomorrow3, tomorrow4);

                                    if(t2.size() < 1){
                                        t2.add(date);
                                        if(Integer.parseInt(Notification_Frequency_PM) == 1){
                                            x = false;
                                        }

                                    }else{
                                        boolean check = true;
                                        for (i = 0; i < t2.size(); i++) {

                                            if(Math.abs(diff_minutes(t2.get(i).getTime(), date.getTime())) < 30){
                                                check = false;
                                            }
                                        }
                                        if(check){
                                            t2.add(date);
                                            x = false;
                                        }
                                    }

                                }
                            }

                            for (int i = 0; i < t2.size(); i++) {

                                if(i + 2 ==  t2.size() ){
                                    TheTimes2 += t2.get(i).toString();
                                }else{
                                    if(TheTimes2 == ""){
                                        TheTimes2 += t2.get(i).toString();
                                    }
                                    else{
                                        TheTimes2 += ";" + t2.get(i).toString();
                                    }
                                }
                            }
                        }
                        
                        String times = TheTimes + ";" + TheTimes2;
                        savePreferences.saveString(context , "LocalNotificationTimes", times);
                        String dataFBD = savePreferences.getString(context, "LocalNotificationTimes", "");

                        System.out.println(dataFBD);
                    } else {
                    }
                } else {
                }
            }
        });
    }
}
