package com.construction_site_inspection.fragment;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.design.widget.TextInputEditText;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;

import com.construction_site_inspection.R;
import com.construction_site_inspection.activity.MainActivity;
import com.construction_site_inspection.app.Constant;
import com.construction_site_inspection.app.Root;
import com.construction_site_inspection.util.UserPreferences;
import com.construction_site_inspection.util.Util;

import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

/**
 * Created by neha on 9/4/18.
 */

public class SettingGeneralCustomization extends BaseFragment implements
        AdapterView.OnItemSelectedListener {

    View view;

    @BindView(R.id.textPunch)
    TextInputEditText textPunch;


    @BindView(R.id.textPunchPlural)
    TextInputEditText textPunchPlural;


    @BindView(R.id.textPreparedFor)
    TextInputEditText textPreparedFor;

    @BindView(R.id.textAssignTo)
    TextInputEditText textAssignTo;

    @BindView(R.id.textDateRaised)
    TextInputEditText textDateRaised;

    @BindView(R.id.textDueDate)
    TextInputEditText textDueDate;

    @BindView(R.id.ll_AddGenSetting)
    LinearLayout llAddGenSetting;

    @BindView(R.id.ll_BackGenSetting)
    LinearLayout ll_BackGenSetting;


    String selectDate = "";

    String[] date = {"dd-mm-yyyy  eg.(15-04-2018)",
            "mm-dd-yyyy  eg.(04-15-2018)",
            "yyyy-mm-dd  eg.(2018-04-15)",

            "dd-mmm-yyyy  eg.(15-Apr-2018)",
            "mmm-dd-yyyy  eg.(Apr-15-2018)",
            "yyyy-mmm-dd  eg.(2018-Apr-15)",


    };
    public static boolean settingChangeProjectList = false;
    public static boolean settingChangeIssueList = false;
    public static boolean settingChangeReport = false;


    private String strLabel,strLabelPlural, strPreparedFor, strAssignTo, strDateRaised, strDueDate, strDate;


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //Util.hideSoftKeyBoard(getActivity());

    }


    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        view = LayoutInflater.from(container.getContext())
                .inflate(R.layout.setting_general_customization_fragment, container, false);
        ButterKnife.bind(this, view);
        Util.hideSoftKeyBoard(getActivity(),view);
        return view;
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        // inflater.inflate(R.menu.menu_setting_gen_cus, menu);
        //MenuItem item = menu.findItem(R.id.action_search);
        // item.setVisible(false);   //hide it
        super.onCreateOptionsMenu(menu, inflater);
    }


    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        Util.hideSoftKeyBoard(getActivity());
       /* menu.clear();
        getActivity().getMenuInflater().inflate(R.menu.menu_setting_gen_cus, menu);
        ((MainActivity) getActivity()).setActionBarTitle(getString(R.string.General_Customization));
        ((AppCompatActivity) getActivity()).getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        ((AppCompatActivity) getActivity()).getSupportActionBar().setDisplayShowHomeEnabled(true);
*/

    }


    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        textPunch = (TextInputEditText) view.findViewById(R.id.textPunch);
        textPunchPlural = (TextInputEditText) view.findViewById(R.id.textPunchPlural);
        textPreparedFor = (TextInputEditText) view.findViewById(R.id.textPreparedFor);
        textAssignTo = (TextInputEditText) view.findViewById(R.id.textAssignTo);
        textDateRaised = (TextInputEditText) view.findViewById(R.id.textDateRaised);
        textDueDate = (TextInputEditText) view.findViewById(R.id.textDueDate);

        Spinner spin = (Spinner) view.findViewById(R.id.spinner1);
        spin.setOnItemSelectedListener(this);


        //Creating the ArrayAdapter instance having the country list
        ArrayAdapter aa = new ArrayAdapter(getActivity(), android.R.layout.simple_spinner_item, date);
        aa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        //Setting the ArrayAdapter data on the Spinner
        spin.setAdapter(aa);

        /*strLabel = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.GENEARL_LABEL, "Snag");

        strLabelPlural = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.GENEARL_LABEL_PLURAL, "Snags");

        strPreparedFor = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.GENERAL_PREPAREDFOR, "Prepared For");

        strAssignTo = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.GENERAL_ASSIGNTO, "Assign To");

        strDateRaised = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.GENERAL_DATERAISED, "Raised Date");

        strDueDate = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.GENERAL_DUEDATE, "Due Date");

        String strSavedDate = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.GENERAL_DATEFORMAT, "dd-MM-yyyy");


        if (strSavedDate.equalsIgnoreCase("dd-MM-yyyy")) {
            int selectionPosition = aa.getPosition("dd-mm-yyyy  eg.(15-04-2018)");
            spin.setSelection(selectionPosition);
        }
        if (strSavedDate.equalsIgnoreCase("MM-dd-yyyy")) {
            int selectionPosition = aa.getPosition("mm-dd-yyyy  eg.(04-15-2018)");
            spin.setSelection(selectionPosition);
        }

        if (strSavedDate.equalsIgnoreCase("yyyy-MM-dd")) {
            int selectionPosition = aa.getPosition("yyyy-mm-dd  eg.(2018-04-15)");
            spin.setSelection(selectionPosition);
        }
        if (strSavedDate.equalsIgnoreCase("dd-MMM-yyyy")) {
            int selectionPosition = aa.getPosition("dd-mmm-yyyy  eg.(15-Apr-2018)");
            spin.setSelection(selectionPosition);
        }
        if (strSavedDate.equalsIgnoreCase("MMM-dd-yyyy")) {
            int selectionPosition = aa.getPosition("mmm-dd-yyyy  eg.(Apr-15-2018)");
            spin.setSelection(selectionPosition);
        }
        if (strSavedDate.equalsIgnoreCase("yyyy-MMM-dd")) {
            int selectionPosition = aa.getPosition("yyyy-mmm-dd  eg.(2018-Apr-15)");
            spin.setSelection(selectionPosition);
        }


        if (strLabel.equals("")) {
            textPunch.setText("Observation");
        } else {
            textPunch.setText(strLabel);
        }

        if (strLabelPlural.equals("")) {
            textPunchPlural.setText("Observations");
        } else {
            textPunchPlural.setText(strLabelPlural);
        }

        if (strPreparedFor.equals("")) {
            textPreparedFor.setText("Prepared For");
        } else {
            textPreparedFor.setText(strPreparedFor);
        }

        if (strAssignTo.equals("")) {
            textAssignTo.setText("Assign To");
        } else {
            textAssignTo.setText(strAssignTo);
        }

        if (strDateRaised.equals("")) {
            textDateRaised.setText("Raised Date");
        } else {
            textDateRaised.setText(strDateRaised);
        }

        if (strDueDate.equals("")) {
            textDueDate.setText("Due Date");
        } else {
            textDueDate.setText(strDueDate);
        }*/
        if(UserPreferences.getBooleanValue(Constant.IS_UPDATED,false)){
            strLabel = Root.getDefaultAppSharedPreferences(getActivity())
                    .getString(Constant.GENEARL_LABEL, getString(R.string.snag));

            strLabelPlural = Root.getDefaultAppSharedPreferences(getActivity())
                    .getString(Constant.GENEARL_LABEL_PLURAL, getString(R.string.snags));

            strPreparedFor = Root.getDefaultAppSharedPreferences(getActivity())
                    .getString(Constant.GENERAL_PREPAREDFOR, getString(R.string.Prepared_for));

            strAssignTo = Root.getDefaultAppSharedPreferences(getActivity())
                    .getString(Constant.GENERAL_ASSIGNTO, getString(R.string.Assign_to));

            strDateRaised = Root.getDefaultAppSharedPreferences(getActivity())
                    .getString(Constant.GENERAL_DATERAISED, getString(R.string.raised_date));

            strDueDate = Root.getDefaultAppSharedPreferences(getActivity())
                    .getString(Constant.GENERAL_DUEDATE, getString(R.string.due_date));


            if (strLabel.equals("")) {
                textPunch.setText(getString(R.string.observation));
            } else {
                textPunch.setText(strLabel);
            }

            if (strLabelPlural.equals("")) {
                textPunchPlural.setText(getString(R.string.observations));
            } else {
                textPunchPlural.setText(strLabelPlural);
            }

            if (strPreparedFor.equals("")) {
                textPreparedFor.setText(getString(R.string.Prepared_for));
            } else {
                textPreparedFor.setText(strPreparedFor);
            }

            if (strAssignTo.equals("")) {
                textAssignTo.setText(getString(R.string.Assign_to));
            } else {
                textAssignTo.setText(strAssignTo);
            }

            if (strDateRaised.equals("")) {
                textDateRaised.setText(getString(R.string.raised_date));
            } else {
                textDateRaised.setText(strDateRaised);
            }

            if (strDueDate.equals("")) {
                textDueDate.setText(getString(R.string.due_date));
            } else {
                textDueDate.setText(strDueDate);
            }

        }else{
            textPunch.setText(getString(R.string.snag));
            textPunchPlural.setText(getString(R.string.snags));
            textPreparedFor.setText(R.string.Prepared_for);
            textAssignTo.setText(R.string.Assign_to);
            textDateRaised.setText(R.string.raised_date);
            textDueDate.setText(R.string.due_date);
        }

        String strSavedDate = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.GENERAL_DATEFORMAT, "dd-MM-yyyy");

        if (strSavedDate != null) {
            if (strSavedDate.equalsIgnoreCase("dd-MM-yyyy")) {
                int selectionPosition = aa.getPosition("dd-mm-yyyy  eg.(15-04-2018)");
                spin.setSelection(selectionPosition);
            } else if (strSavedDate.equalsIgnoreCase("MM-dd-yyyy")) {
                int selectionPosition = aa.getPosition("mm-dd-yyyy  eg.(04-15-2018)");
                spin.setSelection(selectionPosition);
            } else if (strSavedDate.equalsIgnoreCase("yyyy-MM-dd")) {
                int selectionPosition = aa.getPosition("yyyy-mm-dd  eg.(2018-04-15)");
                spin.setSelection(selectionPosition);
            } else if (strSavedDate.equalsIgnoreCase("dd-MMM-yyyy")) {
                int selectionPosition = aa.getPosition("dd-mmm-yyyy  eg.(15-Apr-2018)");
                spin.setSelection(selectionPosition);
            } else if (strSavedDate.equalsIgnoreCase("MMM-dd-yyyy")) {
                int selectionPosition = aa.getPosition("mmm-dd-yyyy  eg.(Apr-15-2018)");
                spin.setSelection(selectionPosition);
            } else if (strSavedDate.equalsIgnoreCase("yyyy-MMM-dd")) {
                int selectionPosition = aa.getPosition("yyyy-mmm-dd  eg.(2018-Apr-15)");
                spin.setSelection(selectionPosition);
            }
        }

    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // handle item selection
        switch (item.getItemId()) {
            case R.id.menu_add_gen_cus:

                return true;
            default:
                return super.onOptionsItemSelected(item);
        }


    }

    private void applyGenralSetting() {


        strLabel = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.GENEARL_LABEL, "Observation");

        strLabelPlural = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.GENEARL_LABEL_PLURAL, "Observations");

        strPreparedFor = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.GENERAL_PREPAREDFOR, "Prepared For");

        strAssignTo = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.GENERAL_ASSIGNTO, "Assign To");

        strDateRaised = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.GENERAL_DATERAISED, "Raised Date");

        strDueDate = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.GENERAL_DUEDATE, "Due Date");

        String strSavedDate = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.GENERAL_DATEFORMAT, "dd/mm/yyyy");


    }


    private boolean isValidate() {
        boolean hasError = false;
        if (!TextUtils.isEmpty(textPunch.getText().toString().trim())) {
            textPunch.setError(null);
        } else {
            hasError = true;
            textPunch.setError("Please enter Issue Title");
        }

        if (!TextUtils.isEmpty(textPreparedFor.getText().toString().trim())) {
            textPreparedFor.setError(null);
        } else {
            hasError = true;
            textPreparedFor.setError("Prepared For");
        }

        if (!TextUtils.isEmpty(textAssignTo.getText().toString().trim())) {
            textAssignTo.setError(null);
        } else {
            hasError = true;
            textAssignTo.setError("Please Assign Someone");
        }
        return hasError;
    }


    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
        strDate = date[i];
        String[] parts = strDate.split("  ");
        String selectedDateFormat = parts[0]; // 004
        Log.e("data", "selted" + strDate + " " + selectedDateFormat);
        //Toast.makeText(getActivity(),date[i] ,Toast.LENGTH_LONG).show();

        if (selectedDateFormat.equalsIgnoreCase("dd-mm-yyyy")) {
            selectDate = "dd-MM-yyyy";

            String strSavedDate = Root.getDefaultAppSharedPreferences(getActivity())
                    .getString(Constant.GENERAL_DATEFORMAT, "dd-MM-yyyy");

            SharedPreferences.Editor edit = Root.getDefaultAppSharedPreferences(getActivity()).edit();
            edit.putString(Constant.OLD_DATE_FORMAT, strSavedDate);
            edit.apply();
            edit.commit();
        }
        if (selectedDateFormat.equalsIgnoreCase("mm-dd-yyyy")) {
            selectDate = "MM-dd-yyyy";
            String strSavedDate = Root.getDefaultAppSharedPreferences(getActivity())
                    .getString(Constant.GENERAL_DATEFORMAT, "dd-MM-yyyy");

            SharedPreferences.Editor edit = Root.getDefaultAppSharedPreferences(getActivity()).edit();
            edit.putString(Constant.OLD_DATE_FORMAT, strSavedDate);
            edit.apply();
            edit.commit();


        }
        if (selectedDateFormat.equalsIgnoreCase("yyyy-mm-dd")) {
            selectDate = "yyyy-MM-dd";
            String strSavedDate = Root.getDefaultAppSharedPreferences(getActivity())
                    .getString(Constant.GENERAL_DATEFORMAT, "dd-MM-yyyy");

            SharedPreferences.Editor edit = Root.getDefaultAppSharedPreferences(getActivity()).edit();
            edit.putString(Constant.OLD_DATE_FORMAT, strSavedDate);
            edit.apply();
            edit.commit();
        }
        if (selectedDateFormat.equalsIgnoreCase("dd-mmm-yyyy")) {
            selectDate = "dd-MMM-yyyy";
            String strSavedDate = Root.getDefaultAppSharedPreferences(getActivity())
                    .getString(Constant.GENERAL_DATEFORMAT, "dd-MM-yyyy");

            SharedPreferences.Editor edit = Root.getDefaultAppSharedPreferences(getActivity()).edit();
            edit.putString(Constant.OLD_DATE_FORMAT, strSavedDate);
            edit.apply();
            edit.commit();
        }
        if (selectedDateFormat.equalsIgnoreCase("mmm-dd-yyyy")) {
            selectDate = "MMM-dd-yyyy";
            String strSavedDate = Root.getDefaultAppSharedPreferences(getActivity())
                    .getString(Constant.GENERAL_DATEFORMAT, "dd-MM-yyyy");

            SharedPreferences.Editor edit = Root.getDefaultAppSharedPreferences(getActivity()).edit();
            edit.putString(Constant.OLD_DATE_FORMAT, strSavedDate);
            edit.apply();
            edit.commit();
        }
        if (selectedDateFormat.equalsIgnoreCase("yyyy-mmm-dd")) {
            selectDate = "yyyy-MMM-dd";
            String strSavedDate = Root.getDefaultAppSharedPreferences(getActivity())
                    .getString(Constant.GENERAL_DATEFORMAT, "dd-MM-yyyy");

            SharedPreferences.Editor edit = Root.getDefaultAppSharedPreferences(getActivity()).edit();
            edit.putString(Constant.OLD_DATE_FORMAT, strSavedDate);
            edit.apply();
            edit.commit();
        }


    }


    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {

    }


    @OnClick({R.id.ll_BackGenSetting, R.id.ll_AddGenSetting})
    public void onClick(View view) {
        try {

            switch (view.getId()) {

                case R.id.ll_AddGenSetting:
                    Util.hideKeyBoard(getActivity());
                    Log.d("data", "raisd");

                    // if (!isValidate()) {
                   /* SharedPreferences.Editor edit = Root.getDefaultAppSharedPreferences(getActivity()).edit();
                    edit.putString(Constant.GENEARL_LABEL, textPunch.getText().toString());
                    edit.putString(Constant.GENEARL_LABEL_PLURAL, textPunchPlural.getText().toString());
                    edit.putString(Constant.GENERAL_PREPAREDFOR, textPreparedFor.getText().toString());
                    edit.putString(Constant.GENERAL_ASSIGNTO, textAssignTo.getText().toString());
                    edit.putString(Constant.GENERAL_DATERAISED, textDateRaised.getText().toString());
                    edit.putString(Constant.GENERAL_DUEDATE, textDueDate.getText().toString());
                    edit.putString(Constant.GENERAL_DATEFORMAT, selectDate);

                    edit.apply();
                    edit.commit();*/
                    //((MainActivity) getActivity()).getAllSetting();
                    //((MainActivity) getActivity()).setupTabIcons();
//                    ((MainActivity) getActivity()).tabTwo.setText(textPunchPlural.getText().toString());
                    setDataInSharedPref();
                    if(textPunchPlural.getText().toString().isEmpty()){
                        ((MainActivity) getActivity()).tabTwo.setText(getString(R.string.snags));
                    }else{
                        ((MainActivity) getActivity()).tabTwo.setText(textPunchPlural.getEditableText().toString());
                    }


                    FragmentManager fm = getActivity().getSupportFragmentManager();
                    if (fm != null) {
                        List<Fragment> fragments = fm.getFragments();
                        for(int i=0;i<fragments.size() - 1;i++){
                            Fragment fragment = fragments.get(i);
                            if(fragment != null) {
                                // found the current fragment
                                // if you want to check for specific fragment class
                                if(fragment instanceof FragmentIssue) {
                                    // do something
//                                    ((FragmentIssue) fragment).textViewIssueListTitle.setText(textPunchPlural.getText().toString());
                                    if(textPunchPlural.getText().toString().isEmpty()){
                                        ((FragmentIssue) fragment).textViewIssueListTitle.setText(getString(R.string.snags));
                                    }else{
                                        ((FragmentIssue) fragment).textViewIssueListTitle.setText(textPunchPlural.getText().toString());
                                    }
                                    break;
                                }

                            }
                        }
                    }
                  //  Toast.makeText(getActivity(), "Successfully Saved", Toast.LENGTH_SHORT).show();
                    settingChangeProjectList = true;
                    settingChangeIssueList = true;
                    settingChangeReport = true;


                     //AddNewIssueFragment.textViewLableAddnewIssueCreateDate.setText(textDateRaised.getText().toString());
                    //AddNewIssueFragment.textViewLableAddnewIssueDueDate.setText(textDueDate.getText().toString());
                   // AddNewIssueFragment.textViewLableAddnewIssueStatus.setText(textPunch.getText().toString());
                    //AddNewIssueFragment.inputTypeIssueTitleHint.setHint(textPunch.getText().toString());
                    //AddNewIssueFragment.inputTypeIssueAssignHint.setHint(textAssignTo.getText().toString());

                    //MainActivity.tabTwo.setText(textPunch.getText().toString());
                    //applyGenralSetting();


                    Util.hideSoftKeyBoard(getActivity());
                    if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                        getActivity().getSupportFragmentManager().popBackStackImmediate();
                    }

                    //}
                    break;


                case R.id.ll_BackGenSetting:
                    Log.d("data", "raisd");
                    Util.hideSoftKeyBoard(getActivity());
                    if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                        getActivity().getSupportFragmentManager().popBackStackImmediate();
                    }
                    break;


            }
        } catch (Exception e) {

        }
    }
    private void setDataInSharedPref(){
        UserPreferences.setBooleanValue(Constant.IS_UPDATED,true);
        SharedPreferences.Editor edit = Root.getDefaultAppSharedPreferences(getActivity()).edit();
        if(textPunch.getText().toString().isEmpty()){
            edit.putString(Constant.GENEARL_LABEL, getString(R.string.snag));
        }else{
            edit.putString(Constant.GENEARL_LABEL, textPunch.getEditableText().toString());
        }
        if(textPunchPlural.getText().toString().isEmpty()){
            edit.putString(Constant.GENEARL_LABEL_PLURAL, getString(R.string.snags));
        }else{
            edit.putString(Constant.GENEARL_LABEL_PLURAL, textPunchPlural.getEditableText().toString());
        }
        if(textPreparedFor.getText().toString().isEmpty()){
            edit.putString(Constant.GENERAL_PREPAREDFOR, getString(R.string.Prepared_for));
        }else{
            edit.putString(Constant.GENERAL_PREPAREDFOR, textPreparedFor.getEditableText().toString());
        }
        if(textAssignTo.getText().toString().isEmpty()){
            edit.putString(Constant.GENERAL_ASSIGNTO, getString(R.string.Assign_to));
        }else{
            edit.putString(Constant.GENERAL_ASSIGNTO, textAssignTo.getEditableText().toString());
        }

        if(textDateRaised.getText().toString().isEmpty()){
            edit.putString(Constant.GENERAL_DATERAISED, getString(R.string.Date_Raised));
        }else{
            edit.putString(Constant.GENERAL_DATERAISED, textDateRaised.getEditableText().toString());
        }

        if(textDueDate.getText().toString().isEmpty()){
            edit.putString(Constant.GENERAL_DUEDATE, getString(R.string.Due_Date));
        }else{
            edit.putString(Constant.GENERAL_DUEDATE, textDueDate.getEditableText().toString());
        }

        edit.putString(Constant.GENERAL_DATEFORMAT, selectDate);
        edit.apply();
        edit.commit();
    }
}
