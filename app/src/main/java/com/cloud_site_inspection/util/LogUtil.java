package com.cloud_site_inspection.util;


import android.util.Log;

import com.google.gson.Gson;

public class LogUtil {


    public static boolean isDevelopment = true;

    public static void printLog(String tag, Object object) {
        if (isDevelopment) {
            String json = new Gson().toJson(object);
            Log.d(tag, "" + json);
        }

    }

    public static void printLog(String tag, String object) {
        if (isDevelopment) {
            Log.d(tag, "" + object);
        }
    }

    public static void printLog(String tag, String object, Throwable tr) {
        if (isDevelopment) {
            Log.e(tag, "" + object);
        }
    }


}
