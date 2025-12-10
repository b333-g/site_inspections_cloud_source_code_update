package com.cloud_site_inspection.activity;

import android.Manifest;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toolbar;

import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.cloud_site_inspection.R;
import com.cloud_site_inspection.custom.SoftInputListnerLinearLayout;
import com.cloud_site_inspection.db.LocalDatabase;
import com.cloud_site_inspection.fragment.FragmentIssue;
import com.cloud_site_inspection.fragment.ProjectList;
import com.cloud_site_inspection.fragment.ReportFragment;
import com.cloud_site_inspection.fragment.SettingsFragment;
import com.cloud_site_inspection.model.GeneralCustomization;
import com.cloud_site_inspection.model.ManageStatus;
import com.cloud_site_inspection.model.ManageTag;
import com.cloud_site_inspection.ui.BaseActivity;
import com.cloud_site_inspection.util.Util;
import com.google.android.material.tabs.TabLayout;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import butterknife.ButterKnife;

public class MainActivity extends BaseActivity {
    public static boolean activityVisible; // Variable that will check the
    public ViewPager viewPager;
    public TabLayout tabLayout;
    public Toolbar toolbar;
    public TextView tabTwo;
    SoftInputListnerLinearLayout mainLinearLayout;
    GeneralCustomization obj;
    List<ManageTag> manageTagList;
    List<ManageStatus> manageStatusList;
    TabLayout.OnTabSelectedListener onTabSelectedListener = new TabLayout.OnTabSelectedListener() {
        @Override
        public void onTabSelected(TabLayout.Tab tab) {
            viewPager.setCurrentItem(tab.getPosition());
            //int tabIconColor = ContextCompat.getColor(getApplicationContext(), R.color.white);
            //tab.getIcon().setColorFilter(tabIconColor, PorterDuff.Mode.SRC_IN);

            /*if (tab.getPosition() == 0) {
                // toolbar.setTitle("Projects");
            }*/
            if (tab.getPosition() == 1) {
                for (Fragment fragment : getSupportFragmentManager().getFragments())
                    if (fragment instanceof FragmentIssue) {
                        fragment.setHasOptionsMenu(true);
                        break;
                    }
                // toolbar.setTitle(strLabel);

            }
            /*if (tab.getPosition() == 2) {
                //   toolbar.setTitle("Report");
            }
            if (tab.getPosition() == 3) {
                //toolbar.setTitle("Settings");
            }*/
        }

        @Override
        public void onTabUnselected(TabLayout.Tab tab) {

        }

        @Override
        public void onTabReselected(TabLayout.Tab tab) {

        }
    };

    public static boolean isActivityVisible() {
        return activityVisible; // return true or false
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_activity);
        Util.hideKeyBoard(MainActivity.this);
        ButterKnife.bind(this);
        mainLinearLayout = findViewById(R.id.main_layout);
        viewPager = findViewById(R.id.home_pager);
        tabLayout = findViewById(R.id.home_tab_layout);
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

        if (ActivityCompat.checkSelfPermission(MainActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(MainActivity.this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 100);
        }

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


        manageTagList = LocalDatabase.getInstance().getTag();
        if (manageTagList.size() == 0) {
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
        manageStatusList = LocalDatabase.getInstance().getStatus();
        if (manageStatusList.size() == 0) {
            manageStatusList.add(new ManageStatus(getString(R.string.status_open)));
            manageStatusList.add(new ManageStatus(getString(R.string.status_inPro)));
            manageStatusList.add(new ManageStatus(getString(R.string.status_OnHold)));
            manageStatusList.add(new ManageStatus(getString(R.string.status_Close)));
            LocalDatabase.getInstance().addStatusInfo((ArrayList<ManageStatus>) manageStatusList);
        }
    }

    public void getAllSetting() {
        obj = new GeneralCustomization();

        obj = Util.getIssueLable(getApplicationContext());
    }

    private void setupViewPager(ViewPager viewPager) {
        ViewPagerAdapter adapter = new ViewPagerAdapter(getSupportFragmentManager());
        adapter.addFrag(new ProjectList(), getString(R.string.Modulename1));
        adapter.addFrag(new FragmentIssue(), getString(R.string.Modulename2));
        adapter.addFrag(new ReportFragment(), getString(R.string.Modulename3));
        adapter.addFrag(new SettingsFragment(), getString(R.string.Modulename4));
        viewPager.setAdapter(adapter);
        viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tabLayout));
        viewPager.setOffscreenPageLimit(4);
    }

    public void setActionBarTitle(String title) {
        getSupportActionBar().setTitle(title);
    }

    // current activity state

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
        tabTwo.setText(obj.getLabelIssueLabelPlural());
        tabTwo.setCompoundDrawablesWithIntrinsicBounds(0, R.mipmap.issue, 0, 0);
        tabLayout.getTabAt(1).setCustomView(tabTwo);

        TextView tabThree = (TextView) LayoutInflater.from(this).inflate(R.layout.custom_tab_title, null);
        tabThree.setText(getString(R.string.Modulename3));
        tabThree.setEllipsize(TextUtils.TruncateAt.END);
        tabThree.setMaxLines(1);
        tabThree.setCompoundDrawablesWithIntrinsicBounds(0, R.mipmap.report, 0, 0);
        tabLayout.getTabAt(2).setCustomView(tabThree);

        TextView tabFour = (TextView) LayoutInflater.from(this).inflate(R.layout.custom_tab_title, null);
        tabFour.setText(getString(R.string.Modulename4));
        tabFour.setEllipsize(TextUtils.TruncateAt.END);
        tabFour.setMaxLines(1);
        tabFour.setCompoundDrawablesWithIntrinsicBounds(0, R.mipmap.setting, 0, 0);
        tabLayout.getTabAt(3).setCustomView(tabFour);
    }

    @Override
    protected void onResume() {
        super.onResume();
        activityVisible = true;// this will set true when activity resumed
       /* tabTwo = (TextView) LayoutInflater.from(this).inflate(R.layout.custom_tab_title, null);
        tabTwo.setEllipsize(TextUtils.TruncateAt.END);
        tabTwo.setSingleLine(true);
        tabTwo.setText(obj.getLabelIssueLabel());
*/
    }

    @Override
    public void onPause() {
        super.onPause();
        activityVisible = false;// this will set false when activity paused
    }

   /* // show or hide the fab
    private void toggleFab() {
        if (navItemIndex == 0)
            fab.show();
        else
            fab.hide();
    }*/

    //By Neha
    @Override
    public void onBackPressed() {
        try {
            FragmentManager fm = MainActivity.this.getSupportFragmentManager();
            String fragmentTag = fm.getBackStackEntryAt(fm.getBackStackEntryCount() - 1).getName();


            //String fragmentTag = getSupportFragmentManager().getBackStackEntryAt(getSupportFragmentManager().getBackStackEntryCount() - 1).getName();


            if (fragmentTag != null) {
                //if (fragmentTag.equals("book_detail")) {

                //} else {
                // Log.e("book", "backpressed else");
                super.onBackPressed();
                //}
            }

        } catch (Exception e) {
            e.printStackTrace();
            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this);
            alertDialogBuilder.setTitle("Exit Application?");
            alertDialogBuilder
                    .setMessage("Click yes to exit!")
                    .setCancelable(false)
                    .setPositiveButton("Yes",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int id) {
                                    moveTaskToBack(true);
                                    deleteTempFile();

                                    android.os.Process.killProcess(android.os.Process.myPid());
                                    System.exit(1);
                                }
                            })

                    .setNegativeButton("No", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.cancel();
                        }
                    });

            AlertDialog alertDialog = alertDialogBuilder.create();
            alertDialog.show();
        }
    }

    private void deleteTempFile() {
        try {
            String tempUri = getTempUri();
            File dir = new File(tempUri);
            if (dir.isDirectory()) {
                String[] children = dir.list();
                for (String child : children) {
                    new File(dir, child).delete();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String getTempUri() {
        File directory = new File(Environment.getExternalStorageDirectory() + "/temp/");
        return directory.getPath();
    }

    public interface ProgressDisplay {

        void showProgress();

        void hideProgress();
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
}