package com.construction_site_inspection.adapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.construction_site_inspection.fragment.FragmentIssue;
import com.construction_site_inspection.fragment.ProjectList;
import com.construction_site_inspection.fragment.ReportFragment;
import com.construction_site_inspection.fragment.SettingsFragment;


public class ViewPagerAdapter extends FragmentPagerAdapter {
    public ViewPagerAdapter(FragmentManager fm) {
        super(fm);
    }
    @Override
    public Fragment getItem(int position) {
        switch (position){
            case 0:
                return new ProjectList();
            case 1:
                 return new FragmentIssue();

            case 2:
                return new ReportFragment();
            case 3:
                return new SettingsFragment();
            default:
                return null;

        }
    }

    @Override
    public int getCount() {
        return 4;
    }
}
