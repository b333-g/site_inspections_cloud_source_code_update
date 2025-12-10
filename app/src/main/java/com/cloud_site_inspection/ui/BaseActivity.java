package com.cloud_site_inspection.ui;

import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Environment;
import android.view.Window;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.cloud_site_inspection.R;
import com.cloud_site_inspection.util.CustomAnimationUtil;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Date;


public class BaseActivity extends AppCompatActivity {
    private ProgressDialog progressDialog;
    private CustomAnimationUtil customAnimationUtil;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Dialog(this);
    }

    public void Dialog(Context context) {
        try {
            progressDialog = new ProgressDialog(context);
            progressDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            progressDialog.setMessage(getString(R.string.please_wait));
            progressDialog.setCancelable(false);
        } catch (Exception ignore) {
        }
    }

    public void showProgressDialog() {
        try {
            if (progressDialog != null) {
                progressDialog.show();
            }
        } catch (Exception ignore) {
        }
    }

    public void dismissProgressDialog() {
        try {
            if (progressDialog != null) {
                progressDialog.dismiss();
            }
        } catch (Exception ignore) {
        }
    }




   /* @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {


    }*/

/*
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == Sell.ACCESS_FINE_LOCATION_INTENT_ID){
            Sell sellAnimal = (Sell) getSupportFragmentManager().getFragments().get(0);
            sellAnimal.onActivityResultGPS(requestCode, resultCode, data);
        }

        if (requestCode == Search.ACCESS_FINE_LOCATION_INTENT_ID_SEARCH){
            Search sellAnimal = (Search) getSupportFragmentManager().getFragments().get(0);
            sellAnimal.onActivityResultGPS(requestCode, resultCode, data);
        }
        else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }*/

    public void setError(TextInputLayout textInputLayout, String error) {
        textInputLayout.setError(error);
        textInputLayout.requestFocus();
        if (customAnimationUtil == null) {
            customAnimationUtil = new CustomAnimationUtil(this);
        }
        customAnimationUtil.showErrorEditTextAnimation(textInputLayout, R.anim.shake);
    }
    public void showSnackBar(String message) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show();
    }
}
