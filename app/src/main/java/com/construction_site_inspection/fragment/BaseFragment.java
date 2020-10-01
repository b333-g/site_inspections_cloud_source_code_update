package com.construction_site_inspection.fragment;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.Window;

import com.construction_site_inspection.R;


public class BaseFragment extends Fragment {

    private ProgressDialog progressDialog;
    private Dialog loadingDialog;

    public void dialog(Context context) {
        try {
            progressDialog = new ProgressDialog(context);

            progressDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            progressDialog.setMessage(getString(R.string.please_wait));
            progressDialog.setCancelable(false);
        } catch (Exception ignore) {}
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dialog(getActivity());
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





}
