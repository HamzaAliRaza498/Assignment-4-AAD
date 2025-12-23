package com.hamzaaliraza.assignment4.utils;

import android.app.Activity;

import com.hamzaaliraza.assignment4.R;

/**
 * ThemeManager - Handles theme switching and application
 * Supports Light, Dark, and Custom themes
 */
public class ThemeManager {
    public static final int THEME_LIGHT = 0;
    public static final int THEME_DARK = 1;
    public static final int THEME_CUSTOM = 2;

    /**
     * Apply theme to activity
     * Must be called before setContentView()
     */
    public static void applyTheme(Activity activity, int theme) {
        switch (theme) {
            case THEME_LIGHT:
                activity.setTheme(R.style.Theme_Assignment4_Light);
                break;
            case THEME_DARK:
                activity.setTheme(R.style.Theme_Assignment4_Dark);
                break;
            case THEME_CUSTOM:
                activity.setTheme(R.style.Theme_Assignment4_Custom);
                break;
            default:
                activity.setTheme(R.style.Theme_Assignment4_Light);
                break;
        }
    }

    /**
     * Get theme name for display
     */
    public static String getThemeName(int theme) {
        switch (theme) {
            case THEME_LIGHT:
                return "Light Theme";
            case THEME_DARK:
                return "Dark Theme";
            case THEME_CUSTOM:
                return "Custom Theme";
            default:
                return "Light Theme";
        }
    }

    /**
     * Get next theme in cycle
     */
    public static int getNextTheme(int currentTheme) {
        return (currentTheme + 1) % 3;
    }
}
