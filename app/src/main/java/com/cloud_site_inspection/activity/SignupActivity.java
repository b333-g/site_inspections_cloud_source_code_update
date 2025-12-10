package com.cloud_site_inspection.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cloud_site_inspection.R;
import com.cloud_site_inspection.adapter.RecyclerAdapterforSignUp;
import com.cloud_site_inspection.ui.BaseActivity;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class SignupActivity extends BaseActivity {

    @BindView(R.id.button_SignUp)
    Button buttonSignUp;

    @BindView(R.id.listAudit)
    RecyclerView listAudit;

    @BindView(R.id.layAccountInfo)
    LinearLayout layAccountInfo;

    @BindView(R.id.laychooseplane)
    LinearLayout layChoosePlane;

    @BindView(R.id.imgAccInfo)
    ImageView imgAccInfo;

    @BindView(R.id.imgChoosePlane)
    ImageView imgChoosePlane;

    @BindView(R.id.imgPayment)
    ImageView imgPayment;

    @BindView(R.id.sepAccInfo)
    View sepAccInfo;

    @BindView(R.id.sepChoosePlan)
    View sepChoosePlan;

    @BindView(R.id.sepPayment)
    View sepPayment;

    @BindView(R.id.firstScreenText)
    TextView firstScreenText;

    @BindView(R.id.accountInfo)
    TextView accountInfo;

    @BindView(R.id.secondScreenText)
    TextView secondScreenText;

    @BindView(R.id.planInfo)
    TextView planInfo;

    @BindView(R.id.thirdScreenText)
    TextView thirdScreenText;

    @BindView(R.id.paymentInfo)
    TextView paymentInfo;

    private ArrayList<String> listData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signupcopy);
        ButterKnife.bind(this);
        listData = new ArrayList<>();
        loadSignList();
    }

    private void loadSignList() {
        listData.add(getString(R.string.offline_projects));
        listData.add(getString(R.string.basic_pro_info));
        listData.add(getString(R.string.basic_issue_det));
        listData.add(getString(R.string.innoted_img));
        listData.add(getString(R.string.add_sign));
        listData.add(getString(R.string.default_report_theme));
        listData.add(getString(R.string.online_sync));
        listData.add(getString(R.string.web_access));
        listData.add(getString(R.string.folder_to_org));
        listData.add(getString(R.string.additional_proj_info));
        listData.add(getString(R.string.multiple_photo));
        listData.add(getString(R.string.issue_due));
        listData.add(getString(R.string.mark_issue));
        listData.add(getString(R.string.additional_report));
        listData.add(getString(R.string.customise_repo));
        listData.add(getString(R.string.extra_cloud));
        listData.add(getString(R.string.annual_dis));

        RecyclerAdapterforSignUp adapter = new RecyclerAdapterforSignUp(listData);
        listAudit.setLayoutManager(new LinearLayoutManager(SignupActivity.this));
        listAudit.setAdapter(adapter);
    }

    @OnClick({R.id.button_SignUp, R.id.cardChoosePlane, R.id.cardAccInfo, R.id.cardPayment})
    public void onClick(View view) {
        int id = view.getId();
        switch (id) {

            case R.id.button_SignUp:
                startActivity(new Intent(this, InAppPurchaseActivity.class));
                break;

            case R.id.cardAccInfo:
                sepAccInfo.setBackgroundResource((R.color.colorAccent));
                sepChoosePlan.setBackgroundResource((R.color.white));
                sepPayment.setBackgroundResource(R.color.white);
                imgAccInfo.setImageResource(R.drawable.profile);
                imgChoosePlane.setImageResource(R.drawable.plangrey);
                imgPayment.setImageResource(R.drawable.payment_grey);
                firstScreenText.setTextColor(getResources().getColor(R.color.colorAccent));
                secondScreenText.setTextColor(getResources().getColor(R.color.light_text_color));
                thirdScreenText.setTextColor(getResources().getColor(R.color.light_text_color));
                accountInfo.setTextColor(getResources().getColor(R.color.black_de));
                planInfo.setTextColor(getResources().getColor(R.color.light_text_color));
                paymentInfo.setTextColor(getResources().getColor(R.color.light_text_color));
                layAccountInfo.setVisibility(View.VISIBLE);
                layChoosePlane.setVisibility(View.GONE);
                break;

            case R.id.cardChoosePlane:
                sepAccInfo.setBackgroundResource((R.color.white));
                sepChoosePlan.setBackgroundResource((R.color.colorAccent));
                sepPayment.setBackgroundResource(R.color.white);
                imgAccInfo.setImageResource(R.drawable.profilegrey);
                imgChoosePlane.setImageResource(R.drawable.plan);
                imgPayment.setImageResource(R.drawable.payment_grey);
                firstScreenText.setTextColor(getResources().getColor(R.color.light_text_color));
                secondScreenText.setTextColor(getResources().getColor(R.color.colorAccent));
                thirdScreenText.setTextColor(getResources().getColor(R.color.light_text_color));
                accountInfo.setTextColor(getResources().getColor(R.color.light_text_color));
                planInfo.setTextColor(getResources().getColor(R.color.black_de));
                paymentInfo.setTextColor(getResources().getColor(R.color.light_text_color));
                layAccountInfo.setVisibility(View.GONE);
                layChoosePlane.setVisibility(View.VISIBLE);
                break;

            case R.id.cardPayment:
                sepAccInfo.setBackgroundResource((R.color.white));
                sepChoosePlan.setBackgroundResource((R.color.white));
                sepPayment.setBackgroundResource(R.color.colorAccent);
                imgAccInfo.setImageResource(R.drawable.profilegrey);
                imgChoosePlane.setImageResource(R.drawable.plangrey);
                imgPayment.setImageResource(R.drawable.payment);
                firstScreenText.setTextColor(getResources().getColor(R.color.light_text_color));
                secondScreenText.setTextColor(getResources().getColor(R.color.light_text_color));
                thirdScreenText.setTextColor(getResources().getColor(R.color.colorAccent));
                accountInfo.setTextColor(getResources().getColor(R.color.light_text_color));
                planInfo.setTextColor(getResources().getColor(R.color.light_text_color));
                paymentInfo.setTextColor(getResources().getColor(R.color.black_de));
                layAccountInfo.setVisibility(View.GONE);
                layChoosePlane.setVisibility(View.GONE);
                break;
        }
    }
}
