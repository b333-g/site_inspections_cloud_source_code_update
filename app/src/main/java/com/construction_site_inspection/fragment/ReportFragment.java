package com.construction_site_inspection.fragment;


import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.annotation.RequiresApi;
import android.support.design.widget.FloatingActionButton;
import android.support.v7.app.AlertDialog;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.RelativeLayout;

import com.construction_site_inspection.R;
import com.construction_site_inspection.activity.GenerateReport;
import com.construction_site_inspection.adapter.ReportListAdapter;
import com.construction_site_inspection.app.Constant;
import com.construction_site_inspection.app.Root;
import com.construction_site_inspection.db.LocalDatabase;
import com.construction_site_inspection.model.PdfReportInfo;
import com.construction_site_inspection.util.UserPreferences;
import com.construction_site_inspection.util.Util;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;

public class ReportFragment extends BaseFragment {

    @BindView(R.id.fab_GenerateReport)
    public FloatingActionButton fab_GenerateReport;

    public List<PdfReportInfo> pdfReportList;

    @BindView(R.id.listView)
    public ListView listView;

    public ReportListAdapter reportListAdapter;

    @BindView(R.id.layout_empty)
    RelativeLayout rlEmpty;

    public View view;
    boolean isVisited = false;


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
       // Util.hideSoftKeyBoard(getActivity());

    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        view = LayoutInflater.from(container.getContext())
                .inflate(R.layout.report, container, false);
        ButterKnife.bind(this, view);
        Util.hideSoftKeyBoard(getActivity(),view);
        return view;
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        initAdapter();


//        listView.setOnScrollListener(new AbsListView.OnScrollListener() {
//            @Override
//            public void onScrollStateChanged(AbsListView absListView, int i) {
//
//            }
//
//            @Override
//            public void onScroll(AbsListView absListView, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
//                int lastItem = firstVisibleItem + visibleItemCount;
//                if (lastItem == totalItemCount) {
//
//                    fab_GenerateReport.setVisibility(View.INVISIBLE);
//                }else {
//                    fab_GenerateReport.setVisibility(View.VISIBLE);
//                }
//            }
//        }) ;
        fab_GenerateReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent myIntent = new Intent(getActivity(), GenerateReport.class);
                myIntent.putExtra("from","report_fragment");
                startActivityForResult(myIntent, 100);
                getActivity(). overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);


                /*FragmentManager manager = getFragmentManager();
                Fragment frag = manager.findFragmentByTag(Constant.TAG_REPORT_GENRATION);
                if (frag != null) {
                    //manager.beginTransaction().remove(frag).commit();
                }
                ReportGenerationDialogFragment reportGenerationDialogFragment = new ReportGenerationDialogFragment();
                reportGenerationDialogFragment.show(manager, Constant.TAG_REPORT_GENRATION);
    */
            }
        });


        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                String strReportName = pdfReportList.get(i).getName();
                // getFileFromSDCard(strReportName);
                //Toast.makeText(getActivity(),"RePort Name"+strReportName,Toast.LENGTH_SHORT).show();

            }
        });





    }





    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.main, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        Util.hideSoftKeyBoard(getActivity());

        String strCompanyName = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.COMPANY_NAME, "");

        String strPreparedFor = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.PREPARE_FOR_VAL, "");

        String strLogoName = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.COMPANY_LOGO, "");

        String  strSignatureName = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.COMPANY_PERSON_SIGNATURE, "");

        String  strPersonName = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.AUTHORIZE_PERSON, "");

        if(!strCompanyName.isEmpty() || !strPersonName.isEmpty() || !strLogoName.isEmpty() || !strSignatureName.isEmpty()){

        }else{
            showReporDialog();
        }



    }


    private void showReporDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(), R.style.MyDialogTheme);
        //builder.setTitle(getActivity().getString(R.string.dialog_title));
        builder.setMessage(getActivity().getString(R.string.report_setting_msg));

        String positiveText = getActivity().getString(R.string.Ok);
        builder.setPositiveButton(positiveText,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // positive button logic

                    }
                });

        /*String negativeText = getActivity().getString(R.string.no);
        builder.setNegativeButton(negativeText,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // negative button logic
                        dialog.dismiss();
                        // Util.hideKeyBoard(getActivity());
                    }
                });*/

        AlertDialog dialog = builder.create();
        // display dialog
        dialog.show();


    }

    public void initAdapter() {
        //fab_GenerateReport = (FloatingActionButton) view.findViewById(R.id.fab_GenerateReport);
        pdfReportList = new ArrayList<PdfReportInfo>();
       // listView = (ListView) view.findViewById(R.id.listView);
        pdfReportList = LocalDatabase.getInstance().getPdfReportInfo();
        if (pdfReportList.isEmpty()) {
            rlEmpty.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);

        } else {
            rlEmpty.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
            reportListAdapter = new ReportListAdapter(getActivity(), R.layout.report_list, pdfReportList);
            //attaching adapter to the listview
            listView.setAdapter(reportListAdapter);
            reportListAdapter.notifyDataSetChanged();
        }


    }


    @Override
    public void onResume() {
        super.onResume();

    }


    @Override
    public void onDestroyView() {
        // TODO Auto-generated method stub
        // Toast.makeText(getActivity(), "FRAGMENT: onDestroyView", Toast.LENGTH_SHORT).show();
        super.onDestroyView();
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100) {
          //  Toast.makeText(getActivity(), "hello", Toast.LENGTH_SHORT).show();
            //attaching adapter to the listview
            reloadListView();
            Util.hideSoftKeyBoard(getActivity(),getView());



        }

    }

    public void reloadListView() {
      //  new ReloadListViewTask().execute("reload");
        pdfReportList = LocalDatabase.getInstance().getPdfReportInfo();
        if (pdfReportList != null && !pdfReportList.isEmpty()) {
            rlEmpty.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
            Log.d("data","list size"+pdfReportList.size());
            reportListAdapter = new ReportListAdapter(getActivity(), R.layout.report_list, pdfReportList);
            listView.setAdapter(reportListAdapter);
            reportListAdapter.notifyDataSetChanged();
            //Toast.makeText(getActivity(), "Successfully Generated", Toast.LENGTH_SHORT).show();
         }else{
            rlEmpty.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
        }
    }


    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser && !isVisited) {
            isVisited = true;
            Log.d("data", "setUserVisibleHint" + isVisited);
            if (SettingGeneralCustomization.settingChangeReport == true) {
                // Log.d("data","update my animal list");
                reloadListView();
                SettingGeneralCustomization.settingChangeReport = false;
                //MyAnimalDetail.update="no";
            }
        } else if (isVisited) {
            // this fragment is already in front of user
            // Log.d("data","no call");
            isVisited = false;
            Log.d("data", "setUserVisibleHint" + isVisited);
        }

    }


    private class ReloadListViewTask extends AsyncTask<String, Void,String> {
        ReloadListViewTask() {
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected String doInBackground(String... params) {
            String val = params[0];
            if (val.equals("reload")) {
                pdfReportList = LocalDatabase.getInstance().getPdfReportInfo();
                Log.d("data","list size"+pdfReportList.size());
                reportListAdapter = new ReportListAdapter(getActivity(), R.layout.report_list, pdfReportList);
                listView.setAdapter(reportListAdapter);
                reportListAdapter.notifyDataSetChanged();
               // Toast.makeText(getActivity(), "Successfully Generated", Toast.LENGTH_SHORT).show();

            }
            return "Issue inserted";
        }


        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            dismissProgressDialog();
            //  Util.showSnackBar(rootLayout, getString(R.string.successfully_inserted));

        }
        }

}











