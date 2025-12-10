package com.cloud_site_inspection.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;

import com.cloud_site_inspection.R;
import com.cloud_site_inspection.util.SharedPrefKey;
import com.cloud_site_inspection.util.UserPreferences;

public class Splash extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.splash);

        WindowManager.LayoutParams attrs = getWindow().getAttributes();
        attrs.flags |= WindowManager.LayoutParams.FLAG_FULLSCREEN;
        getWindow().setAttributes(attrs);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                /*if(UserPreferences.getBooleanValue(SharedPrefKey.IS_USER_LOG_IN, false)){
                    startActivity(new Intent(Splash.this, MainActivity.class));
                    finish();
                }*/
                startActivity(new Intent(Splash.this, LoginActivity.class));
                finish();
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }
        }, 3000);
    }
}
