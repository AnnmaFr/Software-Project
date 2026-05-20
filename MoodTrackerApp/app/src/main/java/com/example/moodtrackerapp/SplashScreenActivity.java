package com.example.moodtrackerapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class SplashScreenActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final FirebaseAuth mAuth = FirebaseAuth.getInstance();

        // Method run will be executed after the set delay
        new Handler().postDelayed(new Runnable() {

            @Override
            public void run() {
                /* check if the user is still signed into firebase authentication
                    after register or login this only fails if the logout function is
                    explicitly called */

                if (mAuth.getCurrentUser() != null) {
                    Intent intent = new Intent(SplashScreenActivity.this,
                            MainActivity.class);
                    startActivity(intent);

                } else {
                    Intent intent = new Intent(SplashScreenActivity.this,
                            LoginActivity.class);
                    startActivity(intent);
                }
                finish();
            }
        }, 1000);
        //TODO: remove delay as it always waits 1 Second even if the app is ready
    }
}
