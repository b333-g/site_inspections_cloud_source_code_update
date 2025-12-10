package com.cloud_site_inspection.fragment;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.cloud_site_inspection.R;
import com.cloud_site_inspection.activity.GenerateReport;
import com.cloud_site_inspection.adapter.ReportListAdapter;
import com.cloud_site_inspection.app.Constant;
import com.cloud_site_inspection.app.Root;
import com.cloud_site_inspection.db.LocalDatabase;
import com.cloud_site_inspection.model.PdfReportInfo;
import com.cloud_site_inspection.util.LogUtil;
import com.cloud_site_inspection.util.Util;
import com.google.android.material.floatingactionbutton.FloatingActionButton;


import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class ReportFragment extends BaseFragment {

    @BindView(R.id.fab_GenerateReport)
    public FloatingActionButton fab_GenerateReport;

    public List<PdfReportInfo> pdfReportList;

    @BindView(R.id.listView)
    public ListView listView;

    public ReportListAdapter reportListAdapter;
    public View view;
    @BindView(R.id.layout_empty)
    RelativeLayout rlEmpty;
    boolean isVisited = false;


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Util.hideSoftKeyBoard(requireActivity());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        if (container != null) {
            view = LayoutInflater.from(container.getContext())
                    .inflate(R.layout.report, container, false);
        }
        ButterKnife.bind(this, view);
        Util.hideSoftKeyBoard(requireActivity(), view);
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


        fab_GenerateReport.setOnClickListener(v -> {

            Intent myIntent = new Intent(requireActivity(), GenerateReport.class);
            myIntent.putExtra("from", "report_fragment");
            startActivityForResult(myIntent, 100);
            requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            
            /*FragmentManager manager = getFragmentManager();
            Fragment frag = manager.findFragmentByTag(Constant.TAG_REPORT_GENERATION);
            if (frag != null) {
                //manager.beginTransaction().remove(frag).commit();
            }
            ReportGenerationDialogFragment reportGenerationDialogFragment = new ReportGenerationDialogFragment();
            reportGenerationDialogFragment.show(manager, Constant.TAG_REPORT_GENERATION);
*/
        });


        listView.setOnItemClickListener((adapterView, view, i, l) -> {
            //String strReportName = pdfReportList.get(i).getName();
            // getFileFromSDCard(strReportName);
            //Toast.makeText(requireActivity(),"RePort Name"+strReportName,Toast.LENGTH_SHORT).show();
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
        Util.hideSoftKeyBoard(requireActivity());

        String strCompanyName = Root.getDefaultAppSharedPreferences(requireActivity())
                .getString(Constant.COMPANY_NAME, "");

       /* String strPreparedFor = Root.getDefaultAppSharedPreferences(requireActivity())
                .getString(Constant.PREPARE_FOR_VAL, "");*/

        String strLogoName = Root.getDefaultAppSharedPreferences(requireActivity())
                .getString(Constant.COMPANY_LOGO, "");

        String strSignatureName = Root.getDefaultAppSharedPreferences(requireActivity())
                .getString(Constant.COMPANY_PERSON_SIGNATURE, "");

        String strPersonName = Root.getDefaultAppSharedPreferences(requireActivity())
                .getString(Constant.AUTHORIZE_PERSON, "");

        if (strSignatureName != null && strLogoName != null && strPersonName != null && strCompanyName != null &&
                strCompanyName.isEmpty() && strPersonName.isEmpty() && strLogoName.isEmpty() && strSignatureName.isEmpty()) {
            showReportDialog();
        }
    }

    private void showReportDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity(), R.style.MyDialogTheme);
        //builder.setTitle(requireActivity().getString(R.string.dialog_title));
        builder.setMessage(requireActivity().getString(R.string.report_setting_msg));

        String positiveText = requireActivity().getString(R.string.Ok);
        builder.setPositiveButton(positiveText,
                (dialog, which) -> {
                    // positive button logic
                });

        /*String negativeText = requireActivity().getString(R.string.no);
        builder.setNegativeButton(negativeText,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // negative button logic
                        dialog.dismiss();
                        // Util.hideKeyBoard(requireActivity());
                    }
                });*/

        AlertDialog dialog = builder.create();
        // display dialog
        dialog.show();
    }

    public void initAdapter() {
        //fab_GenerateReport = (FloatingActionButton) view.findViewById(R.id.fab_GenerateReport);
        pdfReportList = new ArrayList<>();
        // listView = (ListView) view.findViewById(R.id.listView);
        pdfReportList = LocalDatabase.getInstance().getPdfReportInfo();
        if (pdfReportList.isEmpty()) {
            rlEmpty.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);

        } else {
            rlEmpty.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
            reportListAdapter = new ReportListAdapter(requireActivity(), R.layout.report_list, pdfReportList);
            //attaching adapter to the listView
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
        super.onDestroyView();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100) {
            //  Toast.makeText(requireActivity(), "hello", Toast.LENGTH_SHORT).show();
            //attaching adapter to the list view
            reloadListView();
            Util.hideSoftKeyBoard(requireActivity(), getView());
        }
    }

    public void reloadListView() {
        //  new ReloadListViewTask().execute("reload");
        pdfReportList = LocalDatabase.getInstance().getPdfReportInfo();
        if (pdfReportList != null && !pdfReportList.isEmpty()) {
            rlEmpty.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
            LogUtil.printLog("data", "list size" + pdfReportList.size());
            reportListAdapter = new ReportListAdapter(requireActivity(), R.layout.report_list, pdfReportList);
            listView.setAdapter(reportListAdapter);
            reportListAdapter.notifyDataSetChanged();
            //Toast.makeText(requireActivity(), "Successfully Generated", Toast.LENGTH_SHORT).show();
        } else {
            rlEmpty.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
        }
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser && !isVisited) {
            isVisited = true;
            if (SettingGeneralCustomization.settingChangeReport) {
                // LogUtil.printLog("data","update my animal list");
                reloadListView();
                SettingGeneralCustomization.settingChangeReport = false;
                //MyAnimalDetail.update="no";
            }
        } else if (isVisited) {
            // this fragment is already in front of user
            // LogUtil.printLog("data","no call");
            isVisited = false;
        }
    }

    /*@SuppressLint("StaticFieldLeak")
    private class ReloadListViewTask extends AsyncTask<String, Void, String> {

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
                LogUtil.printLog("data", "list size" + pdfReportList.size());
                reportListAdapter = new ReportListAdapter(requireActivity(), R.layout.report_list, pdfReportList);
                listView.setAdapter(reportListAdapter);
                reportListAdapter.notifyDataSetChanged();
                // Toast.makeText(requireActivity(), "Successfully Generated", Toast.LENGTH_SHORT).show();
            }
            return "Issue inserted";
        }

        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            dismissProgressDialog();
            //  Util.showSnackBar(rootLayout, getString(R.string.successfully_inserted));
        }
    }*/
}











