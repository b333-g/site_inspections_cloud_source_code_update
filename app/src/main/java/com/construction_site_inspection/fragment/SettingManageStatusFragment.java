package com.construction_site_inspection.fragment;

import android.app.Dialog;
import android.os.Bundle;
import androidx.annotation.Nullable;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;


import com.construction_site_inspection.R;
import com.construction_site_inspection.adapter.ManageStatusAdapter;
import com.construction_site_inspection.db.LocalDatabase;
import com.construction_site_inspection.model.ManageStatus;
import com.construction_site_inspection.util.Util;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;


public class SettingManageStatusFragment extends BaseFragment implements View.OnClickListener {
    View view;

    @BindView(R.id.listView)
    ListView listView;

    Button save,cancel;
    TextInputEditText textManageStatus;

    ManageStatus obj;
    ManageStatusAdapter manageStatusAdapter;

    @BindView(R.id.manageStatus)
    FloatingActionButton manageStatus;

    List<ManageStatus> manageStatusList;
    List<ManageStatus> manageStatusNewList;

    private String strStatusSave;

    @BindView(R.id.ll_BackSettingManageTag)
    LinearLayout llBackSettingManageTag;

    TextView errorStatusName;




    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Util.hideSoftKeyBoard(getActivity());

    }


    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
       // setHasOptionsMenu(true);
        view = LayoutInflater.from(container.getContext())
                .inflate(R.layout.settings_manage_status_fragment, container, false);
        ButterKnife.bind(this, view);
        Util.hideSoftKeyBoard(getActivity(),view);
        llBackSettingManageTag.setOnClickListener(this);
        return view;
    }

    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        Util.hideSoftKeyBoard(getActivity());
        /*((MainActivity) getActivity()).setActionBarTitle(getString(R.string.Manage_Tag));
        ((AppCompatActivity) getActivity()).getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        ((AppCompatActivity) getActivity()).getSupportActionBar().setDisplayShowHomeEnabled(true);
       */
    }


    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        initAdapter();

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

            }
        });

        manageStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // custom dialog
                final Dialog dialog = new Dialog(getActivity());
                dialog.setContentView(R.layout.manage_status_dialog);
                dialog.setTitle(getString(R.string.title___));

                // set the custom dialog components - text, image and button
                save = (Button)dialog.findViewById(R.id.save);
                cancel = (Button) dialog.findViewById(R.id.cancel);
                textManageStatus = (TextInputEditText) dialog.findViewById(R.id.textManageStatus);
                errorStatusName=(TextView)dialog.findViewById(R.id.errorStatusName);

                save.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Util.hideKeyBoard(getActivity());
                        strStatusSave=textManageStatus.getText().toString();
                        //manageTagList.add(strTagSave);

                        if(!strStatusSave.isEmpty()){
                            manageStatusList= new ArrayList<ManageStatus>();
                            manageStatusList.add(new ManageStatus(strStatusSave));
                            LocalDatabase.getInstance().addStatusInfo((ArrayList<ManageStatus>) manageStatusList);
                            manageStatusNewList= LocalDatabase.getInstance().getStatus();
                            //creating the adapter
                            manageStatusAdapter = new ManageStatusAdapter(getActivity(), R.layout.manage_status_adapter, manageStatusNewList);
                            //attaching adapter to the listview
                            listView.setAdapter(manageStatusAdapter);
                            manageStatusAdapter.notifyDataSetChanged();
                            dialog.dismiss();
                            updateAddNewIssueStatusList();
                            updateEditIssueStatusList();

                          }else{
                            errorStatusName.setText(R.string.enter_text);

                        }




                    }
                });

                cancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Util.hideKeyBoard(getActivity());
                        dialog.dismiss();

                    }
                });
                dialog.show();
            }
        });
    }

    public void updateAddNewIssueStatusList() {
        FragmentManager fm = getActivity().getSupportFragmentManager();
        if (fm != null) {
            List<Fragment> fragments = fm.getFragments();
            for(int i=0;i<fragments.size() - 1;i++){
                Fragment frag = fragments.get(i);
                if(frag != null) {
                    // found the current fragment
                    // if you want to check for specific fragment class
                    if(frag instanceof AddNewIssueFragment) {
                        // do something
                        ((AddNewIssueFragment) frag).updateItemInIssueTypeSpinner();
                        break;
                    }

                }
            }
        }
    }

    public void updateEditIssueStatusList() {
        FragmentManager fm = getActivity().getSupportFragmentManager();
        if (fm != null) {
            List<Fragment> fragments = fm.getFragments();
            for(int i=0;i<fragments.size() - 1;i++){
                Fragment frag = fragments.get(i);
                if(frag != null) {
                    // found the current fragment
                    // if you want to check for specific fragment class
                    if(frag instanceof EditIssue) {
                        // do something
                        ((EditIssue) frag).setItemInIssueTypeSpinner();
                        break;
                    }

                }
            }
        }
    }



    private void initAdapter() {
        //initializing objects
        manageStatusList = new ArrayList<ManageStatus>();
        listView = (ListView)view.findViewById(R.id.listView);
        manageStatus = (FloatingActionButton) view.findViewById(R.id.manageStatus);
        manageStatusNewList= LocalDatabase.getInstance().getStatus();
        manageStatusAdapter = new ManageStatusAdapter(getActivity(), R.layout.manage_status_adapter, manageStatusNewList);
        //attaching adapter to the listview
        listView.setAdapter(manageStatusAdapter);
        manageStatusAdapter.notifyDataSetChanged();


        /*if(ManageTagAdapter.tagEdit==true){
            FragmentManager fm = getActivity().getSupportFragmentManager();
            if (fm != null) {
                List<Fragment> fragments = fm.getFragments();
                for(int i=0;i<fragments.size() - 1;i++){
                    Fragment frag = fragments.get(i);
                    if(frag != null) {
                        // found the current fragment
                        // if you want to check for specific fragment class
                        if(frag instanceof AddNewIssueFragment) {
                            // do something
                            ((AddNewIssueFragment) frag).updateItemInIssueCategoryTypeSpinner();
                            break;
                        }

                    }
                }
            }
            ManageTagAdapter.tagEdit=false;
        }*/
    }

    @Override
    public void onClick(View view) {
        if(view==llBackSettingManageTag){
            Util.hideKeyBoard(getActivity());
            if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                getActivity().getSupportFragmentManager().popBackStackImmediate();
            }
        }

    }


}
