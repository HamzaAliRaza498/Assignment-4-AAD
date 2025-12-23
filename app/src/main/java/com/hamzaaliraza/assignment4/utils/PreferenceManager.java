package com.hamzaaliraza.assignment4.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * PreferenceManager - Handles SharedPreferences operations
 * Manages user authentication state and app settings
 */
public class PreferenceManager {
    private static final String PREF_NAME = "ProductBrowserPrefs";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_THEME = "selectedTheme";
    private static final String KEY_FIRST_LAUNCH = "isFirstLaunch";

    private final SharedPreferences sharedPreferences;
    private final SharedPreferences.Editor editor;

    public PreferenceManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    // Authentication methods
    public void setLoggedIn(boolean isLoggedIn) {
        editor.putBoolean(KEY_IS_LOGGED_IN, isLoggedIn);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void setUserName(String userName) {
        editor.putString(KEY_USER_NAME, userName);
        editor.apply();
    }

    public String getUserName() {
        return sharedPreferences.getString(KEY_USER_NAME, "Guest");
    }

    // Theme management
    public void setTheme(int theme) {
        editor.putInt(KEY_THEME, theme);
        editor.apply();
    }

    public int getTheme() {
        return sharedPreferences.getInt(KEY_THEME, ThemeManager.THEME_LIGHT);
    }

    // First launch check
    public boolean isFirstLaunch() {
        return sharedPreferences.getBoolean(KEY_FIRST_LAUNCH, true);
    }

    public void setFirstLaunch(boolean isFirstLaunch) {
        editor.putBoolean(KEY_FIRST_LAUNCH, isFirstLaunch);
        editor.apply();
    }

    // Logout - clear all user data
    public void logout() {
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.putString(KEY_USER_NAME, "");
        editor.apply();
    }

    // Clear all preferences
    public void clearAll() {
        editor.clear();
        editor.apply();
    }
}
