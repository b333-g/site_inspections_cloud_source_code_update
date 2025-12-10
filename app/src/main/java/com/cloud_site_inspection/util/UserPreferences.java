package com.cloud_site_inspection.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import com.cloud_site_inspection.model.response.LoginResponse;
import com.google.gson.Gson;


public class UserPreferences {

    private static final String KEY = "site_ins";
    private static final String KEY_LOGINED_USER = "login_user";
    private static final String LAST_SYNC_TIME = "last_sync_time";

    private static SharedPreferences prefs = null;

    public static void init(Context context) {
        if (prefs == null) {
            prefs = context.getSharedPreferences(KEY, Context.MODE_PRIVATE);
        }
    }

    public static void setLoginedUser(LoginResponse userInfo) {
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String details = gson.toJson(userInfo);
        try {
            //String detail = CryptoHelper.encrypt(details);
            editor.putString(KEY_LOGINED_USER, details);
            editor.apply();
        } catch (Exception e) {
            e.printStackTrace();
            editor.putString(KEY_LOGINED_USER, details);
            editor.apply();
        }
    }

    public static LoginResponse getLoginedUser() {
        Gson gson = new Gson();
        String details = prefs.getString(KEY_LOGINED_USER, "");
        try {
            if (!TextUtils.isEmpty(details)) {
               // String detail = CryptoHelper.decrypt(details);
                return gson.fromJson(details, LoginResponse.class);
            } else {
                return gson.fromJson(details, LoginResponse.class);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return gson.fromJson(details, LoginResponse.class);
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

    public static void setLastSyncTime(long millies) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putLong(LAST_SYNC_TIME, millies);
        editor.apply();
    }

    public static long getLastSyncTime(){
        long syncTime=prefs.getLong(LAST_SYNC_TIME, Long.parseLong("1550042107582"));
        return syncTime;
    }

}
