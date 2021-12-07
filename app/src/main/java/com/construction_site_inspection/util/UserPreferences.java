package com.construction_site_inspection.util;

import static android.provider.Contacts.SettingsColumns.KEY;

import android.content.Context;
import android.content.SharedPreferences;

public class UserPreferences {
    private static final String KEY_LANGUAGE_CODE = "language_code";


    private static SharedPreferences prefs = null;

    public static void init(Context context) {
        if (prefs == null) {
            prefs = context.getSharedPreferences(KEY, Context.MODE_PRIVATE);
        }
    }

    public static void setBooleanValue(String key, boolean value) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(key, value);
        editor.apply();
    }

    public static boolean getBooleanValue(String key, boolean defaultValue) {
        return prefs.getBoolean(key, defaultValue);

    }

    public static void setKeyLanguageCode(String languageCode) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_LANGUAGE_CODE, languageCode);
        editor.apply();
    }

    public static String getKeyLanguageCode() {
        String language_code = prefs.getString(KEY_LANGUAGE_CODE, "");
        return language_code;

    }


}
