package com.construction_site_inspection.ui;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.view.Window;

import com.construction_site_inspection.R;


public class BaseActivity extends AppCompatActivity {
    private ProgressDialog progressDialog;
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
        } catch (Exception ignore) {}
    }

    public void showProgressDialog() {
        try {
            if (progressDialog != null) {
                progressDialog.show();
            }
        } catch (Exception ignore) {}
    }

    public void dismissProgressDialog() {
        try {
            if (progressDialog != null) {
                progressDialog.dismiss();
            }
        } catch (Exception ignore) {}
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
}
