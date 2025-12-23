package com.hamzaaliraza.assignment4.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hamzaaliraza.assignment4.MainActivity;
import com.hamzaaliraza.assignment4.R;
import com.hamzaaliraza.assignment4.utils.PreferenceManager;
import com.hamzaaliraza.assignment4.utils.ThemeManager;

/**
 * LoginActivity - Simple login/welcome screen
 * Section 2: User State and Authentication Flag
 * Section 8: Input Controls and UI Interaction
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etUserName;
    private Button btnLogin;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        preferenceManager = new PreferenceManager(this);

        // Apply saved theme
        ThemeManager.applyTheme(this, preferenceManager.getTheme());

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        etUserName = findViewById(R.id.etUserName);
        btnLogin = findViewById(R.id.btnLogin);
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> handleLogin());
    }

    /**
     * Handle login button click
     * Validates input and saves login state
     */
    private void handleLogin() {
        String userName = etUserName.getText().toString().trim();

        // Input validation
        if (TextUtils.isEmpty(userName)) {
            etUserName.setError("Please enter your name");
            etUserName.requestFocus();
            return;
        }

        if (userName.length() < 3) {
            etUserName.setError("Name must be at least 3 characters");
            etUserName.requestFocus();
            return;
        }

        // Save user data
        preferenceManager.setUserName(userName);
        preferenceManager.setLoggedIn(true);
        preferenceManager.setFirstLaunch(false);

        Toast.makeText(this, "Welcome, " + userName + "!", Toast.LENGTH_SHORT).show();

        // Navigate to MainActivity
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    /**
     * Handle configuration changes
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("userName", etUserName.getText().toString());
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        if (savedInstanceState != null) {
            String userName = savedInstanceState.getString("userName", "");
            etUserName.setText(userName);
        }
    }
}
