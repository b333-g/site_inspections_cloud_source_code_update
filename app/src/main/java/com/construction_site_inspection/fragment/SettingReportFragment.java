package com.construction_site_inspection.fragment;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import androidx.annotation.Nullable;
import com.google.android.material.textfield.TextInputEditText;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import com.construction_site_inspection.R;
import com.construction_site_inspection.app.Constant;
import com.construction_site_inspection.app.Root;
import com.construction_site_inspection.util.Util;
//import com.siteinspection.util.SharedPreference;

import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * Created by neha on 5/4/18.
 */

public class SettingReportFragment extends BaseFragment implements View.OnClickListener{
    View view;



  @BindView(R.id.coverPageSwitch)
  Switch coverPageSwitch;

  @BindView(R.id.pageNumberSwitch)
  Switch pageNumberSwitch;

  @BindView(R.id.textCopyWrite)
  TextInputEditText textCopyWrite;

    @BindView(R.id.textPreparedForVal)
    TextInputEditText textPreparedForVal;


    @BindView(R.id.ll_AddSettingReportConfig)
    LinearLayout ll_AddSettingReportConfig;

    @BindView(R.id.ll_BackSettingReportConfig)
    LinearLayout ll_BackSettingReportConfig;

  String reportCoverPage="";
  String reportPageNumber="";
    TextView textViewCountPrepareFor;

 @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
   //  Util.hideSoftKeyBoard(getActivity());


 }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        view = LayoutInflater.from(container.getContext())
                .inflate(R.layout.setting_report_fragment, container, false);
        ButterKnife.bind(this, view);
        Util.hideSoftKeyBoard(getActivity(),view);
        ll_AddSettingReportConfig.setOnClickListener(this);
        ll_BackSettingReportConfig.setOnClickListener(this);


        return view;
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.menu_report, menu);
        //MenuItem item = menu.findItem(R.id.action_search);
        // item.setVisible(false);   //hide it
        super.onCreateOptionsMenu(menu, inflater);
    }


    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        Util.hideSoftKeyBoard(getActivity());
       /*  menu.clear();
         getActivity().getMenuInflater().inflate(R.menu.menu_report, menu);
        ((MainActivity) getActivity()).setActionBarTitle(getString(R.string.Report_Config));
        ((AppCompatActivity) getActivity()).getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        ((AppCompatActivity) getActivity()).getSupportActionBar().setDisplayShowHomeEnabled(true);
*/
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // handle item selection
        switch (item.getItemId()) {
            case R.id.menu_add_report:


                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }





    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        coverPageSwitch = (Switch) view.findViewById(R.id.coverPageSwitch);
        pageNumberSwitch = (Switch) view.findViewById(R.id.pageNumberSwitch);
        textCopyWrite = (TextInputEditText) view.findViewById(R.id.textCopyWrite);
        textPreparedForVal = (TextInputEditText) view.findViewById(R.id.textPreparedForVal);
        textViewCountPrepareFor = (TextView) view.findViewById(R.id.textView_CountPrepareFor);


        String strReportCoverPage = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.REPORT_COVERPAGE, "true");


        String strReportPageNumber = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.REPORT_PAGENUMBER, "true");


        String strReportFooterText = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.REPORT_FOOTER, "");

        String strPrepareForVal = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.PREPARE_FOR_VAL, "");


        textCopyWrite.setText(strReportFooterText);
        textPreparedForVal.setText(strPrepareForVal);

        Log.d("data","switch "+strReportCoverPage+" "+strReportPageNumber);

        if (strReportCoverPage.equalsIgnoreCase("true")) {
            coverPageSwitch.setChecked(true);
            reportCoverPage="true";

        }else{
            coverPageSwitch.setChecked(false);
            reportCoverPage="false";
        }

        if (strReportPageNumber.equalsIgnoreCase("true")) {
            pageNumberSwitch.setChecked(true);
            reportPageNumber="true";
        }else{
            pageNumberSwitch.setChecked(false);
            reportPageNumber="false";
        }

        coverPageSwitch.setOnClickListener(this);
        pageNumberSwitch.setOnClickListener(this);

        //textPreparedForVal.addTextChangedListener(new MyTextWatcher(textPreparedForVal));
        prepareForChCount(textPreparedForVal);

    }

    private void prepareForChCount(final TextInputEditText textPreparedForVal) {

        textPreparedForVal.setFilters(new InputFilter[] {new InputFilter.LengthFilter(Constant.charCountPreparedFor)});
        textPreparedForVal.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                int length = textPreparedForVal.length();
                String charCount = String.valueOf(length);
                Log.e("count",""+charCount);
                textViewCountPrepareFor.setText(charCount);
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = textPreparedForVal.length();
                String charCount = String.valueOf(length);
                Log.e("count",""+charCount);
                textViewCountPrepareFor.setText(charCount);
                if (s.length() > 0){
                    // position the text type in the left top corner
                    textPreparedForVal.setGravity(Gravity.LEFT | Gravity.TOP);
                }else{
                    // no text entered. Center the hint text.
                    textPreparedForVal.setGravity(Gravity.CENTER);
                }
                int c=Integer.parseInt(charCount);
                if(c == Constant.charCount){
                    textViewCountPrepareFor.setTextColor(Color.parseColor("#FF0000"));
                }
                else{
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

    }


    @Override
    public void onClick(View view) {
        if(view==coverPageSwitch){
            if(coverPageSwitch.isChecked()){
                reportCoverPage="true";
            }else {
                reportCoverPage="false";
            }
        }

        if(view==pageNumberSwitch){
            if(pageNumberSwitch.isChecked()){
                reportPageNumber="true";
            }else {
                reportPageNumber="false";
            }
        }

        if(view==ll_AddSettingReportConfig){
            Util.hideKeyBoard(getActivity());
            SharedPreferences.Editor edit = Root.getDefaultAppSharedPreferences(getActivity()).edit();
            edit.putString(Constant.REPORT_COVERPAGE, reportCoverPage);
            edit.putString(Constant.REPORT_PAGENUMBER, reportPageNumber);
            edit.putString(Constant.REPORT_FOOTER, textCopyWrite.getText().toString());
            edit.putString(Constant.PREPARE_FOR_VAL, textPreparedForVal.getText().toString());

            edit.apply();
            edit.commit();

            Log.d("data","on submit "+reportCoverPage+" "+reportPageNumber);
           // Toast.makeText(getActivity(),"Successfully Saved",Toast.LENGTH_SHORT).show();
            Util.hideKeyBoard(getActivity());
            if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                getActivity().getSupportFragmentManager().popBackStackImmediate();

            }
        }

        if(view==ll_BackSettingReportConfig){
            Util.hideKeyBoard(getActivity());
            if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                getActivity().getSupportFragmentManager().popBackStackImmediate();
            }
        }
    }
}
