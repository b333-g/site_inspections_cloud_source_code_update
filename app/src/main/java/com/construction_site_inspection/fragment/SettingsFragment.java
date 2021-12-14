package com.construction_site_inspection.fragment;


import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListView;
import android.widget.ListView;

import com.construction_site_inspection.R;
import com.construction_site_inspection.activity.MainActivity;
import com.construction_site_inspection.adapter.ExpandableListAdapter;
import com.construction_site_inspection.app.Constant;
import com.construction_site_inspection.custom.ChooseLanguageDialog;
import com.construction_site_inspection.model.Setting;
import com.construction_site_inspection.util.UserPreferences;
import com.construction_site_inspection.util.Util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;

import static com.construction_site_inspection.R.string.General_Customization;

public class SettingsFragment extends BaseFragment {

    @BindView(R.id.listView)
    ListView listView;

    @BindView(R.id.supportlistView)
    ListView supportlistView;


    /*  //a List of type hero for holding list items
      List<Setting> settingList;
      List<Setting> supportSettingList;
  */
    ExpandableListAdapter listAdapter;
    ExpandableListView expListView;
    List<String> listDataHeader;
    HashMap<String, List<Setting>> listDataChild;


    View view;


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
       // Util.hideSoftKeyBoard(getActivity());
        if(UserPreferences.getBooleanValue(Constant.IS_LANGUAGE_CHOOSE,false)){
            Util.setAppLocale(UserPreferences.getKeyLanguageCode(),getActivity());
        }

    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        setHasOptionsMenu(true);
        view = LayoutInflater.from(container.getContext())
                .inflate(R.layout.settings, container, false);
        ButterKnife.bind(this, view);
        Util.hideSoftKeyBoard(getActivity(),view);
        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
       /* android.support.v7.widget.Toolbar toolbar = ((MainActivity) getActivity()).toolbar;
        toolbar.setTitle("Settings");*/
        initAdapter();

        expListView.expandGroup(0);
        expListView.expandGroup(1);



        // Listview on child click listener
        expListView.setOnChildClickListener(new ExpandableListView.OnChildClickListener() {

            @Override
            public boolean onChildClick(ExpandableListView parent, View v,
                                        int groupPosition, int childPosition, long id) {

                if (groupPosition==0) {

                    switch (childPosition) {
                        case 0:
                            SettingGeneralCustomization settingGeneralCustomization = new SettingGeneralCustomization();
                            Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_setting,
                                    settingGeneralCustomization, Constant.TAG_ADD_SETTING_GENERAL_CUSTOMIZATION);
                            break;
                        case 1:
                            SettingConfiguartionFragment settingConfiguartionFragment = new SettingConfiguartionFragment();
                            Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_setting,
                                    settingConfiguartionFragment, Constant.TAG_ADD_SETTING_CONFIGURATION);
                            break;
                        case 2:
                            SettingReportFragment settingReportFragment = new SettingReportFragment();
                            Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_setting,
                                    settingReportFragment, Constant.TAG_ADD_SETTING_REPORT_CONFIGURATION);
                            break;
                        case 3:
                            SettingDefaultValueFragment settingDefaultValueFragment = new SettingDefaultValueFragment();
                            Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_setting,
                                    settingDefaultValueFragment, Constant.TAG_ADD_SETTING_DEFAULT_VALUES);
                            break;

                        case 4:
                            SettingManageTagFragment settingManageTagFragment = new SettingManageTagFragment();
                            Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_setting,
                                    settingManageTagFragment, Constant.TAG_ADD_SETTING_MANAGE_TAG);
                            break;

                        case 5:
                            SettingManageStatusFragment settingManageStatusFragment = new SettingManageStatusFragment();
                            Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_setting,
                                    settingManageStatusFragment, Constant.TAG_ADD_SETTING_MANAGE_STATUS);
                             break;


                        case 6:
                            ZipFileFragment zipFileFragment = new ZipFileFragment();
                            Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_setting,
                                    zipFileFragment, Constant.TAG_PROJECT_ZIP);
                            break;
                        case 7:
                            getAllLanguages();
                            break;
                    }
                }else{

                    switch (childPosition) {
                        case 0:
                            /*Intent intent = new Intent(Intent.ACTION_VIEW);
                            Uri data = Uri.parse("mailto:");
                            intent.setData(data);
                            startActivity(intent);*/
                            rateApp();

                            break;

                        case 1:

                            Intent intent = new Intent(Intent.ACTION_VIEW);
                            Uri data = Uri.parse("mailto: auditassistant6@gmail.com");
                            intent.setData(data);
                            startActivity(intent);
                            break;

                    }


                }

                return false;
            }

        });

    }

    private void rateApp() {
        Uri uri = Uri.parse("market://details?id=" + getActivity().getPackageName());
        Intent goToMarket = new Intent(Intent.ACTION_VIEW, uri);
        // To count with Play market backstack, After pressing back button,
        // to taken back to our application, we need to add following flags to intent.
        goToMarket.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY |
                Intent.FLAG_ACTIVITY_NEW_DOCUMENT |
                Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
        try {
            startActivity(goToMarket);
        } catch (ActivityNotFoundException e) {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("http://play.google.com/store/apps/details?id=" + getActivity().getPackageName())));
        }

    }


    private void initAdapter() {
        //initializing objects

        // get the listview
        expListView = (ExpandableListView)view.findViewById(R.id.expandableListView);

        // preparing list data
        prepareListData();

        listAdapter = new ExpandableListAdapter(getActivity(), listDataHeader, listDataChild);

        // setting list adapter
        expListView.setAdapter(listAdapter);

    }


    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        Util.hideSoftKeyBoard(getActivity());
        menu.clear();
        ((MainActivity) getActivity()).setActionBarTitle(getString(R.string.settings));
        ((AppCompatActivity) getActivity()).getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        ((AppCompatActivity) getActivity()).getSupportActionBar().setDisplayShowHomeEnabled(true);

    }


    private void prepareListData() {
        listDataHeader = new ArrayList<String>();
        listDataChild = new HashMap<String, List<Setting>>();

        // Adding child data
//        listDataHeader.add(getString(R.string.feedback_or_support));
        listDataHeader.add(getString(R.string.app_settings));
        listDataHeader.add(getString(R.string.support));

        // Adding child data
        List<Setting> settingList = new ArrayList<>();
        settingList.add(new Setting(R.drawable.customization, getString(General_Customization)));
        settingList.add(new Setting(R.drawable.company_info, getString(R.string.Company_Info)));
        settingList.add(new Setting(R.drawable.report_config, getString(R.string.Report_Config)));
        settingList.add(new Setting(R.drawable.default_values, getString(R.string.Default_values)));
        settingList.add(new Setting(R.drawable.tag, getString(R.string.Manage_Tag)));
        settingList.add(new Setting(R.drawable.status, getString(R.string.Manage_Status)));
        settingList.add(new Setting(R.drawable.zip_icon_light_gray, getString(R.string.project_zip)));
        settingList.add(new Setting(R.drawable.choose_language, getString(R.string.change_language)));

        List<Setting> supportSettingList = new ArrayList<>();
        supportSettingList.add(new Setting(R.drawable.rate, getString(R.string.rate_us)));
        supportSettingList.add(new Setting(R.drawable.tell_us, getString(R.string.feedback_or_support)));

        listDataChild.put(listDataHeader.get(0), settingList); // Header, Child data
        listDataChild.put(listDataHeader.get(1), supportSettingList);
    }

    private void getAllLanguages() {
        ArrayList<String> languageList = new ArrayList<>();
        languageList.add(getString(R.string.arabic));
        languageList.add(getString(R.string.dutch));
        languageList.add(getString(R.string.english));
        languageList.add(getString(R.string.french));
        languageList.add(getString(R.string.german));
        languageList.add(getString(R.string.italian));
        languageList.add(getString(R.string.polish));
        languageList.add(getString(R.string.portuguese));
        languageList.add(getString(R.string.spanish));
        languageList.add(getString(R.string.swedish));

        try {
            ChooseLanguageDialog chooseLanguageDialog = new ChooseLanguageDialog(getContext(), languageList, new ChooseLanguageDialog.OnItemSelectedListener() {
                @Override
                public void onItemSelected(int position ,boolean isFinal) {
                    switch (position) {
                        case 0:
                            UserPreferences.setKeyLanguageCode("ar");   // Arabic
                            break;
                        case 1:
                            UserPreferences.setKeyLanguageCode("nl");   // Dutch
                            break;
                        case 2:
                            UserPreferences.setKeyLanguageCode("en");   // English
                            break;
                        case 3:
                            UserPreferences.setKeyLanguageCode("fr");   // French
                            break;
                        case 4:
                            UserPreferences.setKeyLanguageCode("de");   // German
                            break;
                        case 5:
                            UserPreferences.setKeyLanguageCode("it");   // Italian
                            break;
                        case 6:
                            UserPreferences.setKeyLanguageCode("pl");   // Polish
                            break;
                        case 7:
                            UserPreferences.setKeyLanguageCode("pt");   // Portuguese
                            break;
                        case 8:
                            UserPreferences.setKeyLanguageCode("es");   // Spanish
                            break;
                        case 9:
                            UserPreferences.setKeyLanguageCode("sv");   // Swedish
                            break;
                    }
                    if(isFinal){
                        UserPreferences.setBooleanValue(Constant.IS_LANGUAGE_CHOOSE, true);
                        getActivity().recreate();
                    }
                }
            });
            chooseLanguageDialog.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}