package com.example.moodtrackerapp;

import android.content.Context;
import android.content.SharedPreferences;

public class savePreferences {

    private Context context;
    public static final String MY_PREFS_NAME = "MyPrefsFile";

    public savePreferences(Context context){
        this.context = context;
    }


    //Method to save a String to the preferences File of the app
    public static void saveString(Context context, String key, String value) {
            SharedPreferences.Editor editor = context.getSharedPreferences(MY_PREFS_NAME, Context.MODE_PRIVATE).edit();
            editor.putString(key, value);
            editor.apply();
        }
        //Method to retrieve a string from the preferences file of the app
    public static String getString(Context context, String key, String defaultval) {
        SharedPreferences prefs = context.getSharedPreferences(MY_PREFS_NAME, Context.MODE_PRIVATE);
        return (prefs.getString(key, defaultval));
    }
}

