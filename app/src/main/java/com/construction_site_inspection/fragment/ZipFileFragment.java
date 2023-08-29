package com.construction_site_inspection.fragment;


import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.core.content.FileProvider;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.construction_site_inspection.R;
import com.construction_site_inspection.adapter.ZipFileAdapter;
import com.construction_site_inspection.app.Constant;
import com.construction_site_inspection.db.LocalDatabase;
import com.construction_site_inspection.model.GeneralCustomization;
import com.construction_site_inspection.model.Issue;
import com.construction_site_inspection.model.Project;
import com.construction_site_inspection.model.ZipFile;
import com.construction_site_inspection.util.Util;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class ZipFileFragment extends BaseFragment implements View.OnClickListener {
    List<ZipFile> zipFileList;

    LinearLayoutManager layoutManager;

    @BindView(R.id.recyclerView_ZipFile)
    RecyclerView recyclerViewZipFile;

    @BindView(R.id.ll_BackProjectBackupZip)
    LinearLayout llBackProjectBackUpZip;


    @BindView(R.id.ll_msg)
    LinearLayout llmsg;

    @BindView(R.id.layout_empty)
    RelativeLayout rlEmpty;


    ZipFileAdapter zipFileAdapter;
    View view;
    GeneralCustomization obj;
    Point p;
    PopupWindow popup;
    private AlertDialog alert;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        view = LayoutInflater.from(container.getContext())
                .inflate(R.layout.zip_file, container, false);
        ButterKnife.bind(this, view);
        Util.hideSoftKeyBoard(getActivity(), view);
        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        obj = new GeneralCustomization();
        obj = Util.getIssueLable(getActivity());
        llBackProjectBackUpZip.setOnClickListener(this);
        initAdapter();
    }


    public void initAdapter() {
        zipFileList = new ArrayList<>();
        layoutManager = new LinearLayoutManager(getActivity());
        recyclerViewZipFile.setLayoutManager(layoutManager);
        recyclerViewZipFile.setNestedScrollingEnabled(false);
        zipFileAdapter = new ZipFileAdapter(getActivity());
        zipFileAdapter.setZipInfoList(zipFileList, obj);
        recyclerViewZipFile.setAdapter(zipFileAdapter);
        getZipFileListFromDB();
        zipFileAdapter.setListener(new ZipFileAdapter.ZipFileListListener() {
            @Override
            public void bookInfo(Project projectInfo) {

            }

            @Override
            public void itemClick(int position, View view, List<Project> projectInfoList) {

            }

            @Override
            public void zipShareDelete(ZipFile zipFile, LinearLayout llContextMenu, int position) {
                //showContextMenu(zipFile, llContextMenu, position);

                if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.R){
                    // Do something for lollipop and above versions
                    //showdialog(zipFile, llContextMenu, position);
                } else{
                    // do something for phones running an SDK before lollipop
                    showdialog(zipFile, llContextMenu, position);
                }

            }


            @Override
            public void issueDetail(Issue issue) {
                Log.d("data", "click");
                IssueDetailFragment issueDetail = new IssueDetailFragment();
                Bundle bundle = new Bundle();
                bundle.putSerializable(IssueDetailFragment.ISSUE_DETAIL, issue);
                bundle.putString("from", "issue_list");
                issueDetail.setArguments(bundle);

                Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
                        issueDetail, Constant.TAG_ISSUE_DETAIL_ISSUE);
            }
        });


    }


    private void showdialog(final ZipFile zipFile, LinearLayout llConextMenu, final int position) {
        LinearLayout llPopUp1, llPopUp2,removediaolg;
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LinearLayout viewGroup = getActivity().findViewById(R.id.popup);
        LayoutInflater layoutInflater = (LayoutInflater) getActivity()
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View layout = null;
        if (layoutInflater != null) {
            layout = layoutInflater.inflate(R.layout.dialog_zip_delete, viewGroup);
            builder.setView(layout);
            llPopUp1 = layout.findViewById(R.id.llShareZip);
            llPopUp2 = layout.findViewById(R.id.llDeleteZip);
            removediaolg = layout.findViewById(R.id.removediaolg);


            llPopUp1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    File file = new File(zipFile.getZipFilePath());
                    shareFile(file);
                    alert.dismiss();



                }
            });


            llPopUp2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    showConfirmDialog(zipFile, position);
                    alert.dismiss();
                    //Util.hideSoftKeyBoard(getActivity(),view);
                }
            });

            removediaolg.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    alert.dismiss();
                }
            });
        }


        //Creating dialog box
        alert = builder.create();
        alert.show();

    }

    private void getZipFileListFromDB() {
        new ZipInfoListTask().execute();


    }

    @Override
    public void onClick(View view) {
        if (view == llBackProjectBackUpZip) {
            if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                getActivity().getSupportFragmentManager().popBackStackImmediate();
            }
        }

    }

    private class ZipInfoListTask extends AsyncTask<Void, Void, List<ZipFile>> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected List<ZipFile> doInBackground(Void... voids) {
            zipFileList = LocalDatabase.getInstance().getZipFileList();

            return zipFileList;
        }

        protected void onPostExecute(List<ZipFile> zipFileList) {
            Log.d("data", "" + zipFileList.size());
            super.onPostExecute(zipFileList);

            if (zipFileList != null && !zipFileList.isEmpty()) {
                llmsg.setVisibility(View.VISIBLE);
                zipFileAdapter.setZipInfoList(zipFileList, obj);
                zipFileAdapter.notifyDataSetChanged();

                //fabAddNewIssue.setVisibility(View.GONE);
                //fabBackToIssueList.setVisibility(View.VISIBLE);


            } else {
                //   Toast.makeText(getActivity(), "No match found", Toast.LENGTH_SHORT).show();

                rlEmpty.setVisibility(View.VISIBLE);
                recyclerViewZipFile.setVisibility(View.GONE);
            }
            dismissProgressDialog();
        }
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


    }


    private void showContextMenu(final ZipFile zipInfo, LinearLayout llConextMenu, final int position) {
        int[] location = new int[2];
        llConextMenu.getLocationOnScreen(location);
        //Initialize the Point with x, and y positions
        p = new Point();
        p.x = location[0];
        p.y = location[1];

        if (popup == null) {
            showPopup(getActivity(), p, zipInfo, position);

        } else {
            showPopup(getActivity(), p, zipInfo, position);
        }


    }


    private void showPopup(FragmentActivity context, Point p, final ZipFile zipInfo, final int position) {
        int popupWidth = 430;

        LinearLayout llPopUp1, llPopUp2;


        // Inflate the popup_layout.xml
        LinearLayout viewGroup = (LinearLayout) context.findViewById(R.id.popup);
        LayoutInflater layoutInflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View layout = layoutInflater.inflate(R.layout.custom_popup_menu_zip, viewGroup);

        // Creating the PopupWindow
        popup = new PopupWindow(context);
        popup.setContentView(layout);
        popup.setWidth(popupWidth);
        //popup.setHeight(popupHeight);
        //popup.setFocusable(true);
        popup.setOutsideTouchable(true);

        // Some offset to align the popup a bit to the right, and a bit down, relative to button's position.
        int OFFSET_X = 30;
        int OFFSET_Y = 30;

        // Clear the default translucent background
        popup.setBackgroundDrawable(new BitmapDrawable());

        // Displaying the popup at the specified location, + offsets.
        popup.showAtLocation(layout, Gravity.NO_GRAVITY, p.x + OFFSET_X, p.y + OFFSET_Y);
        llPopUp1 = (LinearLayout) layout.findViewById(R.id.llOnePopup);
        llPopUp2 = (LinearLayout) layout.findViewById(R.id.llTwoPopup);

       /* llPopUp1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popup.dismiss();
                EditIssue editProject = new EditIssue();
                Bundle bundle = new Bundle();
                bundle.putSerializable(EditIssue.EDIT_ISSUE, issueInfo);
                editProject.setArguments(bundle);

                Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
                        editProject, Constant.TAG_EDIT_ISSUE);


                *//*EditIssueDetail editProject = new EditIssueDetail();
                Bundle bundle = new Bundle();
                bundle.putSerializable(EditIssueDetail.EDIT_ISSUE, issueInfo);
                editProject.setArguments(bundle);

                Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
                        editProject, Constant.TAG_EDIT_ISSUE);
*//*
         *//*

                AddNewIssueFragment addNewIssue = new AddNewIssueFragment();
                Bundle bundle = new Bundle();
                bundle.putString("issueType","issue_edit");
                bundle.putSerializable(AddNewIssueFragment.EDIT_ISSUE, issueInfo);
                addNewIssue.setArguments(bundle);
                Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
                        addNewIssue, Constant.TAG_ADD_NEW_ISSUE);
*//*

            }
        });*/


        llPopUp1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showConfirmDialog(zipInfo, position);
                popup.dismiss();

            }
        });


        llPopUp2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                File file = new File(zipInfo.getZipFilePath());
                shareFile(file);
                popup.dismiss();

            }
        });


    }

    private void shareFile(File file) {
        Log.d("data", "gmail " + file);
        Intent sharingIntent = new Intent(Intent.ACTION_SEND);
        // File filePath = new File(String.valueOf(file));
        //Uri uri = Uri.fromFile(file).normalizeScheme();
        Uri uri = FileProvider.getUriForFile(getActivity(), getActivity().getPackageName() + ".provider", file);
        sharingIntent.setType("text/html");
        sharingIntent.putExtra(Intent.EXTRA_STREAM, uri);

        StringBuilder sb = new StringBuilder();

        sb.append(getString(R.string.zip_file_point1));
        sb.append('\n');
        sb.append(getString(R.string.zip_file_point2));
        sb.append('\n');
        sb.append(getString(R.string.zip_file_point3));
        sb.append('\n');
        sb.append(getString(R.string.for_more_help));
        sb.append('\n');
        sb.append('\n');
        sb.append("https://sites.google.com/view/siteinspection/help/share-data");

        sharingIntent.putExtra(Intent.EXTRA_TEXT, (CharSequence) sb);
//        startActivity(Intent.createChooser(sharingIntent, getString(R.string.share_with)));

        Intent chooser = Intent.createChooser(sharingIntent,  getString(R.string.share_with));

        List<ResolveInfo> resInfoList = getActivity().getPackageManager().queryIntentActivities(chooser, PackageManager.MATCH_DEFAULT_ONLY);

        for (ResolveInfo resolveInfo : resInfoList) {
            String packageName = resolveInfo.activityInfo.packageName;
            getActivity().grantUriPermission(packageName, uri, Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        try {
            startActivity(chooser);
        } catch (ActivityNotFoundException e) {
            e.printStackTrace();
            if (e.getMessage().contains("No Activity found to handle Intent")){
                Toast.makeText(getActivity(), getContext().getString(R.string.device_have_no_application_to_open_this_file__please_download_from_playstore_), Toast.LENGTH_SHORT).show();
            }
        }
    }


    private void showConfirmDialog(final ZipFile zipInfo, final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(), R.style.AlertDialogTheme);
        builder.setTitle(getString(R.string.dialog_title));
        /*builder.setMessage(getString(R.string.confirm_delete_msg) + " project " + projectInfo.getProjectName() + "?" +
                "\n" + "" + getString(R.string.all_the_issue));
      */
        builder.setMessage(getString(R.string.confirm_delete_msg) + " " + zipInfo.getZipFileName() + "?");

        String positiveText = getString(R.string.yes);
        builder.setPositiveButton(positiveText,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // positive button logic

                        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                        LocalDatabase.getInstance().deleteZipInfo(zipInfo.getZipId());
                        dialog.dismiss();
                        zipFileList.remove(position);
                        recyclerViewZipFile.removeViewAt(position);
                        zipFileAdapter.notifyItemRemoved(position);
                        zipFileAdapter.notifyDataSetChanged();
                        try {
                            if (zipFileList.size() == 0) {
                                llmsg.setVisibility(View.GONE);
                            } else {
                                llmsg.setVisibility(View.VISIBLE);
                            }
                        } catch (Exception e) {

                        }

                        // projectListAdapter.notifyItemRangeChanged(position, projectInfoList.size());
                        String path = zipInfo.getZipFilePath();
                        Log.d("data", "image path " + path);
                        deleteFile(path);

                    }
                });

        String negativeText = getString(R.string.no);
        builder.setNegativeButton(negativeText,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // negative button logic
                        dialog.dismiss();
                        // Util.hideKeyBoard(getActivity());
                    }
                });

        AlertDialog dialog = builder.create();
        // display dialog
        dialog.show();

    }

    private void deleteFile(String deleteFile) {

        try {
            File f = new File(deleteFile);
            if (f.exists()) {
                f.delete();
            }
        } catch (Exception e) {

        }

    }
}
