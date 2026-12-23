package com.wallerapp.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public final class ThemeUtil {
    private ThemeUtil() {
    }

    private static final String PREFS = "waller_prefs";
    private static final String KEY_NIGHT = "night_mode";

    public static boolean isNight(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_NIGHT, false);
    }

    public static void setNight(Context context, boolean on) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_NIGHT, on).apply();
        AppCompatDelegate.setDefaultNightMode(on ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }

    public static void apply(Context context) {
        AppCompatDelegate.setDefaultNightMode(isNight(context) ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }
}
