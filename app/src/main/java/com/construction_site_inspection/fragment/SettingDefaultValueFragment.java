package com.construction_site_inspection.fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.Nullable;
import com.google.android.material.textfield.TextInputEditText;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.construction_site_inspection.R;
import com.construction_site_inspection.app.Constant;
import com.construction_site_inspection.app.Root;
import com.construction_site_inspection.db.LocalDatabase;
import com.construction_site_inspection.model.Issue;
import com.construction_site_inspection.util.Util;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * Created by neha on 9/4/18.
 */

public class SettingDefaultValueFragment extends BaseFragment implements View.OnClickListener {
    View view;

    @BindView(R.id.textDefaultTitle)
    TextInputEditText textDefaultTitle;

    @BindView(R.id.textDefaultDescription)
    TextInputEditText textDefaultDescription;


    @BindView(R.id.textView_AddMultipleImg)
    TextView textViewAddMultipleImg;


    @BindView(R.id.autocompleteTextViewSetting_AssignTo)
    EditText textAssignTo;


    @BindView(R.id.ll_AddSettingDefultVal)
    LinearLayout llAddSettingDefultVal;

    @BindView(R.id.ll_BackSettingDefaultVal)
    LinearLayout ll_BackSettingDefaultVal;

    @BindView(R.id.storageSwitch)
    Switch storageSwitch;

    @BindView(R.id.addMultipleImageSwitch)
    Switch addSingleImageSwitch;

    private String internalPath;
    private String addSingleImage;
    String strLabelPlural;


    private String strDefaultTitle,strDefaultDescription,strAssignTo;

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
                .inflate(R.layout.setting_default_value_fragment, container, false);
        ButterKnife.bind(this, view);
        Util.hideSoftKeyBoard(getActivity(),view);
        llAddSettingDefultVal.setOnClickListener(this);
        ll_BackSettingDefaultVal.setOnClickListener(this);
        storageSwitch.setOnClickListener(this);
        addSingleImageSwitch.setOnClickListener(this);
        return view;
    }


    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.menu_default_value, menu);
        //MenuItem item = menu.findItem(R.id.action_search);
        // item.setVisible(false);   //hide it
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        Util.hideSoftKeyBoard(getActivity());
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        textDefaultTitle = (TextInputEditText) view.findViewById(R.id.textDefaultTitle);
        textDefaultDescription = (TextInputEditText) view.findViewById(R.id.textDefaultDescription);


        strDefaultTitle= Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.DEFAULT_TITLE, "");

        strDefaultDescription= Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.DEFAULT_DESCRIPTION, "");

        strAssignTo= Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.DEFAULT_ASSIGNTO, "");


        String strStorage = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.INTERNAL_PATH, "true");

        String strAddSingleImage = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.ADD_SINGLE_IMAGE, "false");

        strLabelPlural = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.GENEARL_LABEL_PLURAL, getString(R.string.observations));
        addSingleImage = strAddSingleImage;
        // textAssignTo.setThreshold(1);

        textDefaultTitle.setText(strDefaultTitle);
        textDefaultDescription.setText(strDefaultDescription);
        textAssignTo.setText(strAssignTo);
        if(strStorage.equalsIgnoreCase("true")){
            storageSwitch.setChecked(true);
        }else{
            storageSwitch.setChecked(false);
        }
        if(strAddSingleImage.equalsIgnoreCase("false")){
            addSingleImageSwitch.setChecked(false);
        }else{
            addSingleImageSwitch.setChecked(true);
        }

        textViewAddMultipleImg.setText(getString(R.string.want_to_add_multiple_images_for)+" "+strLabelPlural);
//        textViewAddMultipleImg.setText(R.string.snags+" "+getString(R.string.snags));

        // setItemInAutoCompleteTextView(textAssignTo);

    }

    private void setItemInAutoCompleteTextView(AutoCompleteTextView autoCompleteTextViewAssignTo) {
        List<Issue> assignToList=new ArrayList<>();
        assignToList= LocalDatabase.getInstance().getAssignToFromIssueTable();
        if(assignToList!=null && !assignToList.isEmpty()) {
            autoCompleteTextViewAssignTo.setAdapter(new ArrayAdapter<Issue>(getActivity(),android.R.layout.simple_list_item_1, assignToList));
            autoCompleteTextViewAssignTo.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    Issue assignTo = (Issue) parent.getItemAtPosition(position);
                    Log.d("setting",""+assignTo.getIssueAssignTo());
                    //assignToStr=assignTo.getIssueAssignTo();
                    InputMethodManager in = (InputMethodManager)getActivity(). getSystemService(Context.INPUT_METHOD_SERVICE);
                    in.hideSoftInputFromWindow(view.getApplicationWindowToken(), 0);

                }
            });

        }
    }



    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // handle item selection
        switch (item.getItemId()) {
            case R.id.menu_add_default_value:
                if (!isValidate()) {
                    SharedPreferences.Editor edit=Root.getDefaultAppSharedPreferences(getActivity()).edit();
                    edit.putString(Constant.DEFAULT_TITLE, textDefaultTitle.getText().toString());
                    edit.putString(Constant.DEFAULT_DESCRIPTION, textDefaultDescription.getText().toString());
                    edit.putString(Constant.DEFAULT_ASSIGNTO, textAssignTo.getText().toString());
                    edit.apply();
                    edit.commit();
                    // Toast.makeText(getActivity(),"Successfully Saved",Toast.LENGTH_SHORT).show();
                    if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                        getActivity().getSupportFragmentManager().popBackStackImmediate();

                    }
                }
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }


    private boolean isValidate() {
        boolean hasError = false;
        if (!TextUtils.isEmpty(textDefaultTitle.getText().toString().trim())) {
            textDefaultTitle.setError(null);
        } else {
            hasError = true;
            textDefaultTitle.setError(getString(R.string.please_enter_company_name));
        }

        if (!TextUtils.isEmpty(textDefaultDescription.getText().toString().trim())) {
            textDefaultDescription.setError(null);
        } else {
            hasError = true;
            textDefaultDescription.setError(getString(R.string.please_enter_description_of_issue));
        }

        if (!TextUtils.isEmpty(textAssignTo.getText().toString().trim())) {
            textAssignTo.setError(null);
        } else {
            hasError = true;
            textAssignTo.setError(getString(R.string.please_assign_someone));
        }
        return hasError;
    }

    @Override
    public void onClick(View view) {

        if(view==storageSwitch){
            if(storageSwitch.isChecked()){
                internalPath="true";
            }else {
                internalPath="false";
            }

            Log.d("data","internal path "+internalPath);
        }


        if(view==addSingleImageSwitch){
            if(addSingleImageSwitch.isChecked()){
                addSingleImage="true";
            }else {
                addSingleImage="false";
            }

            Log.d("data","internal path "+internalPath);
        }


        if(view==llAddSettingDefultVal){
            Util.hideKeyBoard(getActivity());
            //   if (!isValidate()) {
            SharedPreferences.Editor edit=Root.getDefaultAppSharedPreferences(getActivity()).edit();
            edit.putString(Constant.DEFAULT_TITLE, textDefaultTitle.getText().toString());
            edit.putString(Constant.DEFAULT_DESCRIPTION, textDefaultDescription.getText().toString());
            edit.putString(Constant.DEFAULT_ASSIGNTO, textAssignTo.getText().toString());
            edit.putString(Constant.INTERNAL_PATH, internalPath);
            edit.putString(Constant.ADD_SINGLE_IMAGE, addSingleImage);
            edit.apply();
            edit.commit();
            Toast.makeText(getActivity(),""+getString(R.string.successfully_inserted),Toast.LENGTH_SHORT).show();
            try{
                AddNewIssueFragment.autocompleteTextViewAssignTo.setText(textAssignTo.getText().toString());
                AddNewIssueFragment.editTextIssueTitleDefault.setText(textDefaultTitle.getText().toString());
                AddNewIssueFragment.editTextIssueDesDefault.setText(textDefaultDescription.getText().toString());

            }catch(Exception e){

            }
            Util.hideKeyBoard(getActivity());
            if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                getActivity().getSupportFragmentManager().popBackStackImmediate();
            }
            // }

            Log.d("data",""+textAssignTo.getText().toString());

        }
        if(view==ll_BackSettingDefaultVal){
            Util.hideKeyBoard(getActivity());
            if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                getActivity().getSupportFragmentManager().popBackStackImmediate();
            }
        }
    }
}
