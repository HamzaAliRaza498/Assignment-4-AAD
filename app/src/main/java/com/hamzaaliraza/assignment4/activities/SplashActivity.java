package com.hamzaaliraza.assignment4.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.hamzaaliraza.assignment4.MainActivity;
import com.hamzaaliraza.assignment4.R;
import com.hamzaaliraza.assignment4.utils.PreferenceManager;

/**
 * SplashActivity - Entry point of the app
 * Checks login status and redirects accordingly
 * Section 2: User State and Authentication Flag
 */
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000; // 2 seconds
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        preferenceManager = new PreferenceManager(this);

        // Delay and check login status
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            checkLoginStatus();
        }, SPLASH_DELAY);
    }

    /**
     * Check if user is logged in and navigate accordingly
     */
    private void checkLoginStatus() {
        Intent intent;

        if (preferenceManager.isLoggedIn()) {
            // User is logged in, go to MainActivity
            intent = new Intent(SplashActivity.this, MainActivity.class);
        } else {
            // User not logged in, go to LoginActivity
            intent = new Intent(SplashActivity.this, LoginActivity.class);
        }

        startActivity(intent);
        finish();
    }
}
