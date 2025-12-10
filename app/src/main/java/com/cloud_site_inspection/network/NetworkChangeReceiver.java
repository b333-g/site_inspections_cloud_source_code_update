package com.cloud_site_inspection.network;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.cloud_site_inspection.activity.MainActivity;
import com.cloud_site_inspection.fragment.ProjectList;
import com.cloud_site_inspection.util.LogUtil;

public class NetworkChangeReceiver extends BroadcastReceiver {
   /* @Override
    public void onReceive(Context context, Intent intent)
    {
        try
        {
            if (isOnline(context)) {
                getNetworkChangeReceiver(true);
               Log.e("network", "Online Connect Intenet ");
            } else {
                getNetworkChangeReceiver(false);
               Log.e("network", "Conectivity Failure !!! ");
            }
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
    }


    private boolean isOnline(Context context) {
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo netInfo = cm.getActiveNetworkInfo();
            //should check null because in airplane mode it will be null
            return (netInfo != null && netInfo.isConnected());
        } catch (NullPointerException e) {
            e.printStackTrace();
            return false;
        }
    }*/

    @SuppressLint("UnsafeProtectedBroadcastReceiver")
    @Override
    public void onReceive(Context context, Intent intent) {
        try {

            boolean isVisible = MainActivity.isActivityVisible();
            // Check if activity is visible or not
            LogUtil.printLog("Activity is Visible ", "Is activity visible : " + isVisible);

            // If it is visible then trigger the task else do nothing
            if (isVisible) {
                // Check internet connection and according to state change the
                // text of activity by calling method
                if (NetworkCheck.isInternetAvailable(context)) {
                    new ProjectList().setNetworkStatus(true);
                    // new LoginActivity().setNetworkStatus(true);
                } else {
                    new ProjectList().setNetworkStatus(false);
                    // new LoginActivity().setNetworkStatus(false);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
