package com.construction_site_inspection.activity;

import android.content.DialogInterface;
import android.os.Bundle;
import android.os.Environment;
import com.google.android.material.tabs.TabLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import com.construction_site_inspection.R;
import com.construction_site_inspection.app.Constant;
import com.construction_site_inspection.custom.ChooseLanguageDialog;
import com.construction_site_inspection.custom.SoftInputListnerLinearLayout;
import com.construction_site_inspection.db.LocalDatabase;
import com.construction_site_inspection.fragment.FragmentIssue;
import com.construction_site_inspection.fragment.ProjectList;
import com.construction_site_inspection.fragment.ReportFragment;
import com.construction_site_inspection.fragment.SettingsFragment;
import com.construction_site_inspection.model.GeneralCustomization;
import com.construction_site_inspection.model.ManageStatus;
import com.construction_site_inspection.model.ManageTag;
import com.construction_site_inspection.ui.BaseActivity;
import com.construction_site_inspection.util.UserPreferences;
import com.construction_site_inspection.util.Util;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import butterknife.ButterKnife;


public class MainActivity extends BaseActivity {
    SoftInputListnerLinearLayout mainLinearLayout;
    public  ViewPager viewPager;
    public TabLayout tabLayout;
    public Toolbar toolbar;
    GeneralCustomization obj;
    public TextView tabTwo;
    List<ManageTag> manageTagList;
    List<ManageStatus> manageStatusList;

    private boolean is_language_choose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        is_language_choose = UserPreferences.getBooleanValue(Constant.IS_LANGUAGE_CHOOSE,false);
        if(is_language_choose){
            Util.setAppLocale(UserPreferences.getKeyLanguageCode(),this);
        }
        setContentView(R.layout.main_activity);
        Util.hideKeyBoard(MainActivity.this);
        ButterKnife.bind(this);
        mainLinearLayout = (SoftInputListnerLinearLayout) findViewById(R.id.main_layout);
        viewPager = (ViewPager) findViewById(R.id.home_pager);
        tabLayout = (TabLayout) findViewById(R.id.home_tab_layout);
        setupViewPager(viewPager);
        tabLayout.setupWithViewPager(viewPager);
        getAllSetting();
        setupTabIcons();
        tabLayout.addOnTabSelectedListener(onTabSelectedListener);
        if (getSupportActionBar() != null) {
            // getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            //toolbar.setTitle("Project");
        }
        /*toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });*/

        //Keyboard Listener
        mainLinearLayout.addSoftKeyboardLsner(new SoftInputListnerLinearLayout.SoftKeyboardLsner() {
            @Override
            public void onSoftKeyboardShow() {
                tabLayout.setVisibility(View.GONE);
            }

            @Override
            public void onSoftKeyboardHide() {
                tabLayout.setVisibility(View.VISIBLE);
            }
        });


        manageTagList= LocalDatabase.getInstance().getTag();
        if (manageTagList.size()==0 || manageTagList.isEmpty()){
            manageTagList.add(new ManageTag(getString(R.string.Electric_work)));
            manageTagList.add(new ManageTag(getString(R.string.Plumbing)));
            manageTagList.add(new ManageTag(getString(R.string.Flouring)));
            manageTagList.add(new ManageTag(getString(R.string.Wall_finishing)));
            manageTagList.add(new ManageTag(getString(R.string.Furniture)));
            manageTagList.add(new ManageTag(getString(R.string.AC_placement)));
            manageTagList.add(new ManageTag(getString(R.string.Decoration)));
            manageTagList.add(new ManageTag(getString(R.string.Painting)));
            manageTagList.add(new ManageTag(getString(R.string.Colouring)));
            LocalDatabase.getInstance().addTagInfo((ArrayList<ManageTag>) manageTagList);
        }
        manageStatusList= LocalDatabase.getInstance().getStatus();
        if (manageStatusList.size()==0 || manageStatusList.isEmpty()){
            manageStatusList.add(new ManageStatus(getString(R.string.status_open)));
            manageStatusList.add(new ManageStatus(getString(R.string.status_inPro)));
            manageStatusList.add(new ManageStatus(getString(R.string.status_OnHold)));
            manageStatusList.add(new ManageStatus(getString(R.string.status_Close)));
            LocalDatabase.getInstance().addStatusInfo((ArrayList<ManageStatus>) manageStatusList);
        }else{


        }
        if(!is_language_choose){
            getAllLanguages();
        }

    }

    public void getAllSetting() {
        obj=new GeneralCustomization();

        obj= Util.getIssueLable(getApplicationContext());
    }


    private void setupViewPager(ViewPager viewPager) {
        try {
            ViewPagerAdapter adapter = new ViewPagerAdapter(getSupportFragmentManager());
            adapter.addFrag(new ProjectList(), getString(R.string.Modulename1));
            adapter.addFrag(new FragmentIssue(), getString(R.string.Modulename2));
            adapter.addFrag(new ReportFragment(), getString(R.string.Modulename3));
            adapter.addFrag(new SettingsFragment(), getString(R.string.Modulename4));
            viewPager.setAdapter(adapter);
            viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tabLayout));
            viewPager.setOffscreenPageLimit(4);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setActionBarTitle(String title) {
        getSupportActionBar().setTitle(title);
    }

    public void setupTabIcons() {

        TextView tabOne = (TextView) LayoutInflater.from(this).inflate(R.layout.custom_tab_title, null);
        tabOne.setText(getString(R.string.Modulename1));
        tabOne.setEllipsize(TextUtils.TruncateAt.END);
        tabOne.setMaxLines(1);
        tabOne.setCompoundDrawablesWithIntrinsicBounds(0, R.mipmap.project, 0, 0);
        tabLayout.getTabAt(0).setCustomView(tabOne);

        tabTwo = (TextView) LayoutInflater.from(this).inflate(R.layout.custom_tab_title, null);
        tabTwo.setEllipsize(TextUtils.TruncateAt.END);
        tabTwo.setMaxLines(1);
//        tabTwo.setText(obj.getLabelIssueLabelPlural());
        if(UserPreferences.getBooleanValue(Constant.IS_UPDATED,false)){
            tabTwo.setText(obj.getLabelIssueLabelPlural());
        }else{
            tabTwo.setText(getString(R.string.snags));
        }
        tabTwo.setCompoundDrawablesWithIntrinsicBounds(0,  R.mipmap.issue, 0, 0);
        tabLayout.getTabAt(1).setCustomView(tabTwo);

        TextView tabThree = (TextView) LayoutInflater.from(this).inflate(R.layout.custom_tab_title, null);
        tabThree.setText(getString(R.string.Modulename3));
        tabThree.setEllipsize(TextUtils.TruncateAt.END);
        tabThree.setMaxLines(1);
        tabThree.setCompoundDrawablesWithIntrinsicBounds(0,  R.mipmap.report, 0, 0);
        tabLayout.getTabAt(2).setCustomView(tabThree);

        TextView tabFour = (TextView) LayoutInflater.from(this).inflate(R.layout.custom_tab_title, null);
        tabFour.setText(getString(R.string.Modulename4));
        tabFour.setEllipsize(TextUtils.TruncateAt.END);
        tabFour.setMaxLines(1);
        tabFour.setCompoundDrawablesWithIntrinsicBounds(0,  R.mipmap.setting, 0, 0);
        tabLayout.getTabAt(3).setCustomView(tabFour);
    }

    @Override
    protected void onResume() {
        // TODO Auto-generated method stub
        //  Toast.makeText(this, "ACTIVITY: onResume", Toast.LENGTH_SHORT).show();
        super.onResume();



       /* tabTwo = (TextView) LayoutInflater.from(this).inflate(R.layout.custom_tab_title, null);
        tabTwo.setEllipsize(TextUtils.TruncateAt.END);
        tabTwo.setSingleLine(true);
        tabTwo.setText(obj.getLabelIssueLabel());
*/
    }


    //By Neha
    @Override
    public void onBackPressed() {
        try {
            FragmentManager fm = MainActivity.this.getSupportFragmentManager();
            String fragmentTag = fm.getBackStackEntryAt(fm.getBackStackEntryCount() - 1).getName();


            //String fragmentTag = getSupportFragmentManager().getBackStackEntryAt(getSupportFragmentManager().getBackStackEntryCount() - 1).getName();


            if (fragmentTag.equals("book_detail")) {


            } else {
                // Log.e("book", "backpressed else");
                super.onBackPressed();
            }

        } catch (Exception e) {
            e.printStackTrace();
            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this);
            alertDialogBuilder.setTitle(getString(R.string.exit_application));
            alertDialogBuilder
                    .setMessage(getString(R.string.click_yes_to_exit))
                    .setCancelable(false)
                    .setPositiveButton(getString(R.string.yes),
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int id) {
                                    moveTaskToBack(true);
                                    deleteTempFile();

                                    android.os.Process.killProcess(android.os.Process.myPid());
                                    System.exit(1);
                                }
                            })

                    .setNegativeButton(getString(R.string.no), new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.cancel();
                        }
                    });

            AlertDialog alertDialog = alertDialogBuilder.create();
            alertDialog.show();
        }

    }

   /* // show or hide the fab
    private void toggleFab() {
        if (navItemIndex == 0)
            fab.show();
        else
            fab.hide();
    }*/

    private void deleteTempFile() {

        try {
            String tempUri=getTempUri(this);
            File dir = new File(tempUri);
            if (dir.isDirectory())
            {
                String[] children = dir.list();
                for (int i = 0; i < children.length; i++)
                {
                    new File(dir, children[i]).delete();
                }
            }
        } catch (Exception e) {

        }
    }
    public  String getTempUri(FragmentActivity activity) {
//        File directory = new File(Environment.getExternalStorageDirectory() + "/temp/");
        File directory = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString() + "/temp/");
        String  tempUri=directory.getPath();
        return tempUri;
    }


    class ViewPagerAdapter extends FragmentPagerAdapter {
        private final List<Fragment> mFragmentList = new ArrayList<>();
        private final List<String> mFragmentTitleList = new ArrayList<>();

        public ViewPagerAdapter(FragmentManager manager) {
            super(manager);
        }

        @Override
        public Fragment getItem(int position) {
            return mFragmentList.get(position);
        }

        @Override
        public int getCount() {
            return mFragmentList.size();
        }

        public void addFrag(Fragment fragment, String title) {
            mFragmentList.add(fragment);
            mFragmentTitleList.add(title);
        }

        @Override
        public CharSequence getPageTitle(int position) {

            return mFragmentTitleList.get(position);
        }
    }

    TabLayout.OnTabSelectedListener onTabSelectedListener = new TabLayout.OnTabSelectedListener() {
        @Override
        public void onTabSelected(TabLayout.Tab tab) {
            viewPager.setCurrentItem(tab.getPosition());
            //int tabIconColor = ContextCompat.getColor(getApplicationContext(), R.color.white);
            //tab.getIcon().setColorFilter(tabIconColor, PorterDuff.Mode.SRC_IN);

            if (tab.getPosition() == 0) {
                // toolbar.setTitle("Projects");
            }
            if (tab.getPosition() == 1) {
                for (Fragment fragment : getSupportFragmentManager().getFragments())
                    if (fragment instanceof FragmentIssue) {
                        ((FragmentIssue) fragment).setHasOptionsMenu(true);
                        break;
                    }
                // toolbar.setTitle(strLabel);

            }
            if (tab.getPosition() == 2) {
                //   toolbar.setTitle("Report");
            }
            if (tab.getPosition() == 3) {
                //toolbar.setTitle("Settings");
            }

        }

        @Override
        public void onTabUnselected(TabLayout.Tab tab) {

        }

        @Override
        public void onTabReselected(TabLayout.Tab tab) {

        }


    };


    public interface ProgressDisplay {

        public void showProgress();

        public void hideProgress();
    }

    //language choose dialog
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

        ChooseLanguageDialog chooseLanguageDialog = new ChooseLanguageDialog(MainActivity.this, languageList, new ChooseLanguageDialog.OnItemSelectedListener() {
            @Override
            public void onItemSelected(int position, boolean isFinal) {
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
                UserPreferences.setBooleanValue(Constant.IS_LANGUAGE_CHOOSE, true);
                if(isFinal){
                    recreate();
                }
            }

        });
        chooseLanguageDialog.show();
    }
}